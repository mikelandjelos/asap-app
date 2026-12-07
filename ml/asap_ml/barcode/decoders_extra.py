"""Notebook 09b: more open-source decoders and decoder settings behind the chosen localizer (Zharkov 480, min area 30).

Records keep, for every crop and decoder variant, the reads of each scale tried in order (0.25, 1.0, 1.5, 2.0; a
variant stops at the first scale that reads a check-digit-valid EAN/UPC), so the scale sets (0.25, 1.0) and
(0.25, 1.0, 1.5, 2.0) are both computed exactly from one pass. The full frame is decoded once per variant (no scaling).
Crops and the localizer are those of notebook 09 (decoders.crops, experts.Zharkov), and every image is run by the fold
model that never trained on it. The existing modules are only imported, never changed.
"""
import os

for _v in ("OMP_NUM_THREADS", "MKL_NUM_THREADS", "OPENBLAS_NUM_THREADS"):
    os.environ.setdefault(_v, "1")

import json
import time
from multiprocessing import Pool
from pathlib import Path

import cv2
import numpy as np
import zxingcpp

from .data import K_FOLDS, check_digit_ok, held_out_fold, normalize, split_of
from . import decoders as D
from .experts import Zharkov, to_frame

EXPERT = ("zharkov_480", 480, 30)  # model stem, input edge, min area: notebook 09's choice
ALL_SCALES = (0.25, 1.0, 1.5, 2.0)
BASE_SCALES = (0.25, 1.0)
_CV_TYPES = {"EAN_13", "EAN_8", "UPC_A", "UPC_E"}


def zxing_dn(gray):
    return [normalize(r.text) for r in zxingcpp.read_barcodes(gray, formats=zxingcpp.EANUPC, try_denoise=True)]


def zxing_gh(gray):
    return [normalize(r.text) for r in zxingcpp.read_barcodes(gray, formats=zxingcpp.EANUPC,
                                                               binarizer=zxingcpp.Binarizer.GlobalHistogram)]


_CV = {}


def opencv(gray):
    """OpenCV's BarcodeDetector (detect + decode, no super-resolution: that needs downloaded Caffe model files)."""
    if "det" not in _CV:
        _CV["det"] = cv2.barcode.BarcodeDetector()
    ok, infos, types, _ = _CV["det"].detectAndDecodeWithType(gray)
    if not ok:
        return []
    return [normalize(v) for v, t in zip(infos, types) if v and t in _CV_TYPES]


VARIANTS = {"zxing": D.zxing, "zbar": D.zbar, "opencv": opencv, "zxing_dn": zxing_dn, "zxing_gh": zxing_gh}


def scale_steps(fn, gray) -> list:
    """[[vals, ms], ...] per scale in ALL_SCALES order, stopping after the first scale that reads anything."""
    steps = []
    for s in ALL_SCALES:
        t = time.perf_counter()
        if s == 1.0:
            img = gray
        else:
            img = cv2.resize(gray, None, fx=s, fy=s, interpolation=cv2.INTER_AREA if s < 1 else cv2.INTER_CUBIC)
        if min(img.shape[:2]) < 8:
            steps.append([[], 0.0])
            continue
        vals = sorted({v for v in fn(img) if check_digit_ok(v)})
        steps.append([vals, round((time.perf_counter() - t) * 1000, 3)])
        if vals:
            break
    return steps


# ---------------------------------------------------------------- record pass (workers)
_W = {}


def _init(models_dir: str, images_dir: str, fold: int):
    import torch
    torch.set_num_threads(1)
    cv2.setNumThreads(1)
    stem, edge, _ = EXPERT
    _W["images"] = Path(images_dir)
    _W["zh"] = Zharkov(Path(models_dir) / f"{stem}_{fold}.pt", edge)
    warm = np.full((720, 1280), 128, np.uint8)
    _W["zh"].detect(cv2.cvtColor(warm, cv2.COLOR_GRAY2BGR))
    for fn in VARIANTS.values():  # first calls allocate; keep them out of the timings
        fn(warm)
    torch.set_num_threads(1)
    cv2.setNumThreads(1)


def _one(task):
    im, part, fold = task
    img = cv2.imread(str(_W["images"] / im["file"]))
    if img is None:
        return {"file": im["file"], "part": part, "error": "unreadable"}
    frame, _ = to_frame(img)
    gray = cv2.cvtColor(frame, cv2.COLOR_BGR2GRAY)
    rec = {"file": im["file"], "dataset": im["dataset"], "part": part, "fold": fold, "targets": im["targets"],
           "all_strings": sorted({normalize(r["string"]) for r in im["regions"]}), "full": {}, "crops": []}
    for n, fn in VARIANTS.items():  # full frame, as notebook 09's full-frame stage (no scaling)
        t = time.perf_counter()
        vals = sorted({v for v in fn(gray) if check_digit_ok(v)})
        rec["full"][n] = {"vals": vals, "ms": round((time.perf_counter() - t) * 1000, 3)}
    zh = _W["zh"]
    t = time.perf_counter()
    det, cls, scale = zh.heatmap(frame)
    dets = zh.boxes_from_heatmap(det, cls, scale, min_area=EXPERT[2])
    rec["zh_ms"] = round((time.perf_counter() - t) * 1000, 3)
    rec["n"] = len(dets)
    for d in dets:
        for kind, _, crop in D.crops(gray, d):
            rec["crops"].append({"kind": kind, "conf": d["conf"],
                                 **{n: scale_steps(fn, crop) for n, fn in VARIANTS.items()}})
    return rec


def run(images: list[dict], models_dir: Path, images_dir: Path, out: Path, parts=("val", "test"), workers: int = 6):
    """Resumable: records already in `out` are skipped."""
    out.parent.mkdir(parents=True, exist_ok=True)
    done = set()
    if out.exists():
        for line in out.read_text().splitlines():
            r = json.loads(line)
            if "error" not in r:
                done.add((r["file"], r["part"]))
    t0 = time.time()
    with out.open("a") as f:
        for fold in range(K_FOLDS):
            tasks = []
            for im in images:
                part = split_of(im["file"], fold)
                if part in parts and (im["file"], part) not in done:
                    assert held_out_fold(im["file"], part) == fold  # never run by a model that trained on it
                    tasks.append((im, part, fold))
            if not tasks:
                continue
            with Pool(workers, initializer=_init, initargs=(str(models_dir), str(images_dir), fold)) as pool:
                for i, rec in enumerate(pool.imap_unordered(_one, tasks, chunksize=4)):
                    f.write(json.dumps(rec) + "\n")
                    if i % 200 == 0:
                        f.flush()
                        print(f"fold {fold}: {i}/{len(tasks)}  {time.time() - t0:.0f}s", flush=True)
    return out


def load(path: Path) -> list[dict]:
    recs = {}
    for line in Path(path).read_text().splitlines():
        r = json.loads(line)
        if "error" not in r:
            recs[(r["file"], r["part"])] = r
    return list(recs.values())


# ---------------------------------------------------------------- combinations (no re-running)
def voter_read(steps_by_variant: dict, voter: tuple, scales: tuple) -> tuple[set, float, dict]:
    """A voter is a union of decoder variants, each tried over `scales` (a prefix of ALL_SCALES) until it reads.
    Returns (values, ms, {variant: (index of the scale that read, its values)})."""
    vals, ms, at = set(), 0.0, {}
    for v in voter:
        for i, (vs, t) in enumerate(steps_by_variant[v][:len(scales)]):
            ms += t
            if vs:
                vals |= set(vs)
                at[v] = (i, set(vs))
                break
    return vals, ms, at


def vote(reads: list[set]) -> set:
    """A value read by >= 2 voters wins if it is the only such value; else a single unambiguous value across all
    voters is accepted; else nothing. With two voters this is combine._accept(..., 'vote')."""
    counts = {}
    for r in reads:
        for v in r:
            counts[v] = counts.get(v, 0) + 1
    agreed = {v for v, c in counts.items() if c >= 2}
    if len(agreed) == 1:
        return agreed
    union = set(counts)
    return union if len(union) == 1 else set()


def run_combo(rec: dict, voters: tuple, scales: tuple, kinds=("aligned", "deskewed")) -> dict:
    ms, vals, by, detail = rec["zh_ms"], set(), None, None
    for c in rec["crops"]:
        if c["kind"] not in kinds:
            continue
        rs = [voter_read(c, vt, scales) for vt in voters]
        ms += sum(r[1] for r in rs)
        vals = vote([r[0] for r in rs])
        if vals:
            by, detail = "crop", rs
            break
    if not vals:
        rs = [(set().union(*(rec["full"][v]["vals"] for v in vt)), sum(rec["full"][v]["ms"] for v in vt),
               {v: (1, set(rec["full"][v]["vals"])) for v in vt if rec["full"][v]["vals"]}) for vt in voters]
        ms += sum(r[1] for r in rs)
        vals = vote([r[0] for r in rs])
        if vals:
            by, detail = "full", rs
    targets, known = set(rec["targets"]), set(rec["all_strings"])
    out = {"correct": bool(vals & targets) and vals <= known, "wrong": bool(vals - known), "none": not vals,
           "ms": ms, "by": by}
    if out["correct"]:  # which variants read the accepted value, and at which scale
        val = next(iter(vals))
        hits = [(v, i) for r in detail for v, (i, vs) in r[2].items() if val in vs]
        out["contrib"] = sorted({v for v, _ in hits})
        out["scale"] = ALL_SCALES[max(i for _, i in hits)] if by == "crop" else "frame"
    return out


def evaluate(records: list[dict], voters: tuple, scales: tuple, kinds=("aligned", "deskewed")) -> dict:
    outs = [run_combo(r, voters, scales, kinds) for r in records]
    ms = np.array([o["ms"] for o in outs])
    folds = {}
    for r, o in zip(records, outs):
        folds.setdefault(r["fold"], []).append(o["correct"])
    per_fold = [100 * np.mean(v) for _, v in sorted(folds.items())]
    n = len(outs)
    return {"n": n, "read_%": 100 * sum(o["correct"] for o in outs) / n, "read_fold_sd": float(np.std(per_fold)),
            "read_per_fold_%": [round(x, 2) for x in per_fold],
            "wrong_%": 100 * sum(o["wrong"] for o in outs) / n, "none_%": 100 * sum(o["none"] for o in outs) / n,
            "ms_mean": float(ms.mean()), "ms_p95": float(np.percentile(ms, 95)),
            "full_stage_reads_%": 100 * sum(o["correct"] and o["by"] == "full" for o in outs) / n}, outs


def as_nb09_record(rec: dict, kinds=("aligned", "deskewed")) -> dict:
    """The record in notebook 09's format (zxing and zbar, scales 0.25 and 1.0), for combine.run_pipeline."""
    crops = []
    for c in rec["crops"]:
        if c["kind"] in kinds:
            e = {"kind": c["kind"], "conf": c["conf"]}
            for v in ("zxing", "zbar"):
                vals, ms, _ = voter_read(c, (v,), BASE_SCALES)
                e[v] = {"vals": sorted(vals), "ms": ms}
            crops.append(e)
    return {**{k: rec[k] for k in ("file", "part", "fold", "targets", "all_strings")},
            "baseline": {v: rec["full"][v] for v in ("zxing", "zbar")},
            "experts": {"zh": {"ms": rec["zh_ms"], "crops": crops}}}
