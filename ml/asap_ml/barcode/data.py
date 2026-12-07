"""BarBeR annotations and its deterministic k-fold split (reimplemented from the paper's protocol)."""
import hashlib
import json
from pathlib import Path

RETAIL_TYPES = {"EAN13", "EAN8", "UPCA", "UPCS", "UPCE"}  # EAN/UPC as annotated in BarBeR
K_FOLDS = 5


def split_of(file_name: str, fold: int, k_folds: int = K_FOLDS, salt: str = "") -> str:
    """BarBeR's rule: sha256(name+salt) mod 1e4, shifted by fold/k; train/val/test = (k-2)/k, 1/k, 1/k."""
    h = int(hashlib.sha256((file_name + salt).encode("utf-8")).hexdigest(), 16)
    h = int((int(h % 10 ** 4) + (10 ** 4) * (fold / k_folds)) % 10 ** 4)
    th1 = (k_folds - 2) / k_folds
    th2 = th1 + 1 / k_folds
    if h < th1 * 10 ** 4:
        return "train"
    if h < th2 * 10 ** 4:
        return "val"
    return "test"


def held_out_fold(file_name: str, part: str) -> int:
    """The single fold whose model never trained on this image and has it in `part` ('val' or 'test')."""
    folds = [k for k in range(K_FOLDS) if split_of(file_name, k) == part]
    assert len(folds) == 1, (file_name, part, folds)
    return folds[0]


def normalize(value: str) -> str:
    """Compare EAN/UPC values as GTIN-13 (UPC-A '0xxxxxxxxxxx' == EAN-13 '00xxxxxxxxxxx')."""
    v = value.strip()
    return v.zfill(13) if v.isdigit() and len(v) == 12 else v


def check_digit_ok(value: str) -> bool:
    if not value.isdigit() or len(value) not in (8, 12, 13):
        return False
    digits = [int(c) for c in value]
    body, check = digits[:-1], digits[-1]
    weights = [3 if i % 2 == 0 else 1 for i in range(len(body))][::-1][::-1]
    # weight 3 for the digit nearest the check digit, alternating leftwards
    s = sum(d * (3 if (len(body) - 1 - i) % 2 == 0 else 1) for i, d in enumerate(body))
    return (10 - s % 10) % 10 == check


def load_retail_images(root: Path) -> list[dict]:
    """Images with at least one decodable EAN/UPC barcode; every barcode in the image is kept for wrong-read checks."""
    images = []
    for jf in sorted((root / "Annotations/VIA").glob("*.json")):
        meta = json.loads(jf.read_text())["_via_img_metadata"]
        for v in meta.values():
            regions = []
            for r in v["regions"]:
                a, s = r["region_attributes"], r["shape_attributes"]
                if s.get("name") != "polygon":
                    continue
                regions.append({"type": a.get("Type"), "string": str(a.get("String")),
                                "poly": list(zip(s["all_points_x"], s["all_points_y"]))})
            targets = [r for r in regions if r["type"] in RETAIL_TYPES and r["string"] not in ("-1", "", "None")]
            if targets:
                images.append({"file": v["filename"], "dataset": jf.stem, "regions": regions,
                               "targets": [normalize(t["string"]) for t in targets]})
    return images
