"""Pretrained BarBeR localizers ("experts"), run as in BarBeR's reading pipeline: the frame is resized to a longest
edge of 1280 px and the localizer sees a smaller copy; boxes are mapped back to the 1280 frame."""
import sys
import types
import time

import cv2
import numpy as np
import torch
from torch import nn

FRAME_EDGE = 1280


class _DilatedNetStub(nn.Module):
    """Unpickling restores the saved `net` (nn.Sequential); no BarBeR code is needed to run it."""

    def forward(self, x):
        return self.net(x)


def _install_stub():
    if "models" not in sys.modules:
        m = types.ModuleType("models")
        m.ZharkovDilatedNet = m.BaseDilatedNet = _DilatedNetStub
        sys.modules["models"] = m


def to_frame(img: np.ndarray) -> tuple[np.ndarray, float]:
    """Resize so the longest edge is FRAME_EDGE; returns the frame and the scale applied to the original."""
    h, w = img.shape[:2]
    s = FRAME_EDGE / max(h, w)
    interp = cv2.INTER_AREA if s < 1 else cv2.INTER_CUBIC
    return cv2.resize(img, (round(w * s), round(h * s)), interpolation=interp), s


class Zharkov:
    """Zharkov & Zagaynov (2019) dilated-convolution segmentation net: barcode heatmap at 1/4 of its input."""
    kind = "segmentation"

    def __init__(self, path, edge: int, th: float = 0.4, min_area: float = 300):
        _install_stub()
        self.net = torch.load(path, weights_only=False, map_location="cpu").eval()
        self.edge, self.th, self.min_area = edge, th, min_area  # min_area in heatmap px at edge 320 (BarBeR default)

    def heatmap(self, frame: np.ndarray) -> tuple[np.ndarray, np.ndarray, float]:
        """Returns (detection prob, 1D-vs-2D prob, input/heatmap scale) for a BGR frame."""
        h, w = frame.shape[:2]
        s = self.edge / max(h, w)
        small = cv2.resize(frame, (round(w * s), round(h * s)), interpolation=cv2.INTER_AREA)
        x = torch.from_numpy(small.transpose(2, 0, 1)[None].astype(np.float32) / 255.0)
        with torch.no_grad():
            out = self.net(x)[0]
        det = torch.sigmoid(out[0]).numpy()
        cls = torch.softmax(out[1:], 0)[0].numpy()  # probability of 1D
        return det, cls, (out.shape[-1] / small.shape[1]) * s  # heatmap px per frame px

    def boxes_from_heatmap(self, det, cls, scale, th=None, min_area=None):
        th = self.th if th is None else th
        min_area = self.min_area if min_area is None else min_area
        area_scale = (self.edge / 320) ** 2  # min_area is defined at edge 320; same frame share at 480/640
        binar = (det > th).astype(np.uint8)
        contours, _ = cv2.findContours(binar, cv2.RETR_EXTERNAL, cv2.CHAIN_APPROX_SIMPLE)
        out = []
        for c in contours:
            if cv2.contourArea(c) <= min_area * area_scale:
                continue
            mask = np.zeros_like(binar)
            cv2.fillPoly(mask, [c], 1)
            if cv2.mean(cls, mask=mask)[0] < 0.5:  # mostly 2D -> not a retail barcode
                continue
            x, y, w, h = cv2.boundingRect(c)
            (cx, cy), (rw, rh), ang = cv2.minAreaRect(c)
            out.append({"box": [x / scale, y / scale, (x + w) / scale, (y + h) / scale],
                        "rect": [cx / scale, cy / scale, rw / scale, rh / scale, ang],
                        "conf": float(cv2.mean(det, mask=mask)[0])})
        return sorted(out, key=lambda b: -b["conf"])

    def detect(self, frame):
        t = time.perf_counter()
        det, cls, scale = self.heatmap(frame)
        boxes = self.boxes_from_heatmap(det, cls, scale)
        return boxes, (time.perf_counter() - t) * 1000


class Ultra:
    """Ultralytics detector (YOLOv8 nano/medium or RT-DETR) trained by BarBeR; class 0 is '1D'."""
    kind = "detection"

    def __init__(self, path, edge: int, conf: float = 0.25):
        from ultralytics import RTDETR, YOLO
        self.model = (RTDETR if "rtdetr" in str(path) else YOLO)(str(path))
        self.edge, self.conf = edge, conf

    def detect(self, frame):
        t = time.perf_counter()
        r = self.model(frame, imgsz=self.edge, conf=self.conf, verbose=False, device="cpu")[0]
        out = []
        for x0, y0, x1, y1, conf, c in r.boxes.data.cpu().numpy():
            if int(c) == 0:
                out.append({"box": [float(x0), float(y0), float(x1), float(y1)], "rect": None, "conf": float(conf)})
        return sorted(out, key=lambda b: -b["conf"]), (time.perf_counter() - t) * 1000
