"""Golden fixture for the Android localizer (BarcodeLocalizerParityTest): real val heatmaps of the shipped ONNX model
and the boxes notebook 09's post-processing (cv2 contours) finds in them, in heatmap pixels."""
import json
import sys
from pathlib import Path

import cv2
import numpy as np
import onnxruntime as ort

sys.path.insert(0, str(Path(__file__).parent))
from asap_ml.barcode.data import load_retail_images, split_of  # noqa: E402
from asap_ml.barcode.experts import to_frame  # noqa: E402

ROOT = Path(__file__).resolve().parent.parent
TH, MIN_AREA = 0.4, 30 * (480 / 320) ** 2  # notebook 09 choice: zharkov480, min area 30 at edge 320
sess = ort.InferenceSession(str(ROOT / "android/app/src/main/assets/zharkov480.onnx"))
images = [i for i in load_retail_images(ROOT / "data/raw/barber/BarBeR - Dataset") if split_of(i["file"], 1) == "val"]
cases = []
for im in images[::25]:
    if len(cases) >= 4:
        break
    frame, _ = to_frame(cv2.imread(str(ROOT / "data/raw/barber/BarBeR - Dataset/dataset/images" / im["file"])))
    h, w = frame.shape[:2]
    s = 480 / max(h, w)
    small = cv2.resize(frame, (round(w * s), round(h * s)), interpolation=cv2.INTER_AREA)
    heat = sess.run(None, {"image": small.transpose(2, 0, 1)[None].astype(np.float32) / 255})[0][0]
    det, cls = np.round(heat[0] * 1000) / 1000, np.round(heat[1] * 1000) / 1000  # stored as permille
    binar = (det > TH).astype(np.uint8)
    contours, _ = cv2.findContours(binar, cv2.RETR_EXTERNAL, cv2.CHAIN_APPROX_SIMPLE)
    boxes = []
    for c in contours:
        if cv2.contourArea(c) <= MIN_AREA:
            continue
        mask = np.zeros_like(binar)
        cv2.fillPoly(mask, [c], 1)
        if cv2.mean(cls, mask=mask)[0] < 0.5:
            continue
        x, y, bw, bh = cv2.boundingRect(c)
        boxes.append([x, y, x + bw, y + bh])
    n_comp = len(contours)
    if n_comp < 2 and len(cases) < 3:  # prefer frames with several components (incl. rejected small ones)
        continue
    cases.append({"file": im["file"], "w": int(det.shape[1]), "h": int(det.shape[0]),
                  "det": np.rint(det * 1000).astype(int).flatten().tolist(), "cls": np.rint(cls * 1000).astype(int).flatten().tolist(), "boxes": sorted(boxes)})
    print(im["file"], det.shape, "components", n_comp, "boxes", len(boxes))
out = ROOT / "android/app/src/test/resources/cnn_localizer_fixture.json"
out.write_text(json.dumps({"threshold": TH, "min_area": MIN_AREA, "cases": cases}, separators=(",", ":")))
print(out, out.stat().st_size)
