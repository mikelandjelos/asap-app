"""Open-source EAN/UPC decoders on crops, as in BarBeR's reader (padding 20 px, scales low-to-high, stop at a read)."""
import time

import cv2
import numpy as np
import zxingcpp
from pyzbar import pyzbar
from pyzbar.pyzbar import ZBarSymbol

from .data import normalize, check_digit_ok

PADDING = 20
SCALES = (0.25, 1.0)
_ZBAR = [ZBarSymbol.EAN13, ZBarSymbol.EAN8, ZBarSymbol.UPCA, ZBarSymbol.UPCE]


def zxing(gray):
    return [normalize(r.text) for r in zxingcpp.read_barcodes(gray, formats=zxingcpp.EANUPC)]


def zbar(gray):
    return [normalize(r.data.decode("ascii", "ignore")) for r in pyzbar.decode(gray, symbols=_ZBAR)]


DECODERS = {"zxing": zxing, "zbar": zbar}


def multiscale(fn, gray):
    """Lowest scale first; stop at the first scale that reads anything. Returns (values, ms)."""
    t = time.perf_counter()
    vals = []
    for s in SCALES:
        img = gray if s == 1.0 else cv2.resize(gray, None, fx=s, fy=s, interpolation=cv2.INTER_AREA)
        if min(img.shape[:2]) < 8:
            continue
        vals = [v for v in fn(img) if check_digit_ok(v)]
        if vals:
            break
    return sorted(set(vals)), (time.perf_counter() - t) * 1000


def crops(gray, det):
    """Axis-aligned padded crop; plus a deskewed crop when a segmentation rect is tilted by more than 10 degrees."""
    H, W = gray.shape[:2]
    x0, y0, x1, y1 = det["box"]
    x0, y0 = int(max(0, x0 - PADDING)), int(max(0, y0 - PADDING))
    x1, y1 = int(min(W, x1 + PADDING)), int(min(H, y1 + PADDING))
    out = []
    if x1 - x0 > PADDING and y1 - y0 > PADDING:
        out.append(("aligned", (x0, y0, x1, y1), gray[y0:y1, x0:x1]))
    r = det.get("rect")
    if r is not None:
        cx, cy, rw, rh, ang = r
        tilt = min(abs(ang) % 90, 90 - abs(ang) % 90)
        if tilt > 10 and rw > 4 and rh > 4:
            M = cv2.getRotationMatrix2D((cx, cy), ang, 1.0)
            rot = cv2.warpAffine(gray, M, (W, H), flags=cv2.INTER_LINEAR, borderMode=cv2.BORDER_REPLICATE)
            a0, b0 = int(max(0, cx - rw / 2 - PADDING)), int(max(0, cy - rh / 2 - PADDING))
            a1, b1 = int(min(W, cx + rw / 2 + PADDING)), int(min(H, cy + rh / 2 + PADDING))
            if a1 - a0 > PADDING and b1 - b0 > PADDING:
                out.append(("deskewed", (a0, b0, a1, b1, round(ang, 1)), rot[b0:b1, a0:a1]))
    return out
