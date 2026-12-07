"""Per-image evaluation records: every expert's boxes and every decoder's reads per crop, with timings.
Combinations (cascades, voting) are computed afterwards from these records without re-running anything."""
import os

for _v in ("OMP_NUM_THREADS", "MKL_NUM_THREADS", "OPENBLAS_NUM_THREADS"):
    os.environ.setdefault(_v, "1")  # one thread per worker, so per-image timings mean "one core"

import json
import time
from multiprocessing import Pool
from pathlib import Path

import cv2
import numpy as np

from .data import held_out_fold, normalize, split_of, K_FOLDS
from . import decoders as D
from .experts import Zharkov, Ultra, to_frame

# name -> (family, model file stem, input edge, kwargs, parts it runs on)
EXPERTS = {
    "zharkov320": ("zharkov", "zharkov_320", 320, {}, ("val", "test")),
    "zharkov480": ("zharkov", "zharkov_480", 480, {}, ("val", "test")),
    "zharkov640": ("zharkov", "zharkov_640", 640, {}, ("val", "test")),
    "yolon320": ("ultra", "yolon_320", 320, {}, ("val", "test")),
    "yolon480": ("ultra", "yolon_480", 480, {}, ("val", "test")),
    "yolon640": ("ultra", "yolon_640", 640, {}, ("val", "test")),
    "yolom640": ("ultra", "yolom_640", 640, {}, ("test",)),  # reference only, too large for the phone
    "rtdetr640": ("ultra", "rtdetr_640", 640, {}, ("test",)),  # reference only
}
ZHARKOV_MIN_AREAS = (300, 30)  # BarBeR default and a 10x smaller one (small/far barcodes); chosen on val

_W = {}


def _init(models_dir: str, images_dir: str, fold: int, names: tuple):
    import torch
    torch.set_num_threads(1)
    cv2.setNumThreads(1)
    _W["images"] = Path(images_dir)
    _W["experts"] = {}
    for name in names:
        fam, stem, edge, kw, _ = EXPERTS[name]
        p = Path(models_dir) / f"{stem}_{fold}.pt"
        _W["experts"][name] = Zharkov(p, edge, **kw) if fam == "zharkov" else Ultra(p, edge, **kw)
    warm = np.full((720, 1280, 3), 128, np.uint8)
    for ex in _W["experts"].values():  # first calls allocate/compile; keep them out of the timings
        ex.detect(warm)
        ex.detect(warm)
    torch.set_num_threads(1)  # after warm-up: Ultralytics' first predict resets torch to all cores
    cv2.setNumThreads(1)


def _iou(a, b):
    ix = max(0, min(a[2], b[2]) - max(a[0], b[0]))
    iy = max(0, min(a[3], b[3]) - max(a[1], b[1]))
    inter = ix * iy
    u = (a[2] - a[0]) * (a[3] - a[1]) + (b[2] - b[0]) * (b[3] - b[1]) - inter
    return inter / u if u > 0 else 0.0


def _decode_dets(gray, dets, cache):
    out = []
    for det in dets:
        for kind, key, crop in D.crops(gray, det):
            if key not in cache:
                cache[key] = {"kind": kind, **{n: D.multiscale(fn, crop) for n, fn in D.DECODERS.items()}}
            c = cache[key]
            out.append({"kind": kind, "conf": det["conf"], **{n: {"vals": c[n][0], "ms": round(c[n][1], 2)} for n in D.DECODERS}})
    return out


def _one(task):
    im, part, fold = task
    img = cv2.imread(str(_W["images"] / im["file"]))
    if img is None:
        return {"file": im["file"], "error": "unreadable"}
    frame, s = to_frame(img)
    gray = cv2.cvtColor(frame, cv2.COLOR_BGR2GRAY)
    gt_boxes = []
    for r in im["regions"]:
        xs, ys = [p[0] * s for p in r["poly"]], [p[1] * s for p in r["poly"]]
        gt_boxes.append({"box": [min(xs), min(ys), max(xs), max(ys)], "retail": normalize(r["string"]) in im["targets"]})
    rec = {"file": im["file"], "dataset": im["dataset"], "part": part, "fold": fold, "targets": im["targets"],
           "all_strings": sorted({normalize(r["string"]) for r in im["regions"]}), "frame": list(frame.shape[:2]),
           "baseline": {}, "experts": {}}
    for n, fn in D.DECODERS.items():  # full frame, no localizer
        t = time.perf_counter()
        vals = [v for v in fn(gray) if D.check_digit_ok(v)]
        rec["baseline"][n] = {"vals": sorted(set(vals)), "ms": round((time.perf_counter() - t) * 1000, 2)}
    cache = {}
    for name, ex in _W["experts"].items():
        if part not in EXPERTS[name][4]:
            continue
        variants = {}
        if isinstance(ex, Zharkov):
            t = time.perf_counter()
            det, cls, scale = ex.heatmap(frame)
            base_ms = (time.perf_counter() - t) * 1000
            for ma in ZHARKOV_MIN_AREAS:
                t = time.perf_counter()
                dets = ex.boxes_from_heatmap(det, cls, scale, min_area=ma)
                variants[f"{name}_a{ma}"] = (dets, base_ms + (time.perf_counter() - t) * 1000)
        else:
            dets, ms = ex.detect(frame)
            variants[name] = (dets, ms)
        for vname, (dets, ms) in variants.items():
            retail_gt = [g["box"] for g in gt_boxes if g["retail"]]
            hit = sum(any(_iou(g, d["box"]) >= 0.5 for d in dets) for g in retail_gt)
            rec["experts"][vname] = {"ms": round(ms, 2), "n": len(dets), "loc_hit": hit, "loc_total": len(retail_gt),
                                     "crops": _decode_dets(gray, dets, cache)}
    return rec


def run(images: list[dict], models_dir: Path, images_dir: Path, out: Path, experts: tuple, parts=("val", "test"),
        workers: int = 8, limit: int | None = None):
    """Evaluate every image on the val and test part of the one fold whose model never trained on it."""
    out.parent.mkdir(parents=True, exist_ok=True)
    done = set()
    if out.exists():
        done = {(r["file"], r["part"]) for r in map(json.loads, out.read_text().splitlines())}
    t0 = time.time()
    with out.open("a") as f:
        for fold in range(K_FOLDS):
            tasks = []
            for im in images:
                part = split_of(im["file"], fold)
                if part in parts and (im["file"], part) not in done:
                    assert held_out_fold(im["file"], part) == fold  # never evaluated by a model that trained on it
                    tasks.append((im, part, fold))
            tasks = tasks[:limit] if limit else tasks
            if not tasks:
                continue
            with Pool(workers, initializer=_init, initargs=(str(models_dir), str(images_dir), fold, tuple(experts))) as pool:
                for i, rec in enumerate(pool.imap_unordered(_one, tasks, chunksize=4)):
                    f.write(json.dumps(rec) + "\n")
                    if i % 200 == 0:
                        f.flush()
                        print(f"fold {fold}: {i}/{len(tasks)}  {time.time() - t0:.0f}s", flush=True)
    return out
