"""Reading pipelines built from the evaluation records, without re-running models.

A pipeline is a list of stages tried in order; the first stage whose crops yield an accepted value ends the read
(a hard gate: "did a decoder read a check-digit-valid EAN/UPC?"). A stage is an expert variant (decode its crops in
confidence order) or "full" (decode the whole frame, no CNN). The decoder mode decides what is accepted per crop:
zxing or zbar alone, "or" (either decoder), "and" (both decoders agree) or "vote": a value both decoders agree on
wins; otherwise a single unambiguous value is accepted; conflicting values are rejected and the next stage (or the
next camera frame, in the app) is tried. "vote" was added after the first run showed that a decoder sometimes returns
the right value together with a check-digit-valid ghost from another scan line (see notebook 09, section 4a).
"""
import json
from pathlib import Path

import numpy as np

MODES = ("zxing", "zbar", "or", "and", "vote")


def load(paths) -> list[dict]:
    """Merge records of several passes (e.g. phone candidates + reference models) by (file, part)."""
    merged = {}
    for p in paths:
        for line in Path(p).read_text().splitlines():
            r = json.loads(line)
            if "error" in r:
                continue
            key = (r["file"], r["part"])
            if key in merged:
                merged[key]["experts"].update(r["experts"])
            else:
                merged[key] = r
    return list(merged.values())


def _accept(reads: dict, mode: str) -> tuple[set, float]:
    """Accepted values and decode ms of one crop (or the full frame) under a decoder mode."""
    zx, zb = set(reads["zxing"]["vals"]), set(reads["zbar"]["vals"])
    if mode == "zxing":
        return zx, reads["zxing"]["ms"]
    if mode == "zbar":
        return zb, reads["zbar"]["ms"]
    ms = reads["zxing"]["ms"] + reads["zbar"]["ms"]
    if mode == "or":
        return zx | zb, ms
    if mode == "and":
        return zx & zb, ms
    agreed = zx & zb  # vote
    if len(agreed) == 1:
        return agreed, ms
    both = zx | zb
    return (both if len(both) == 1 else set()), ms


def run_pipeline(rec: dict, stages: list[str], mode: str) -> dict:
    ms, vals, by = 0.0, set(), None
    for st in stages:
        if st == "full":
            vals, t = _accept(rec["baseline"], mode)
            ms += t
        else:
            ex = rec["experts"][st]
            ms += ex["ms"]
            for c in ex["crops"]:
                vals, t = _accept(c, mode)
                ms += t
                if vals:
                    break
        if vals:
            by = st
            break
    targets, known = set(rec["targets"]), set(rec["all_strings"])
    correct = bool(vals & targets) and vals <= known
    wrong = bool(vals - known)
    return {"correct": correct, "wrong": wrong, "none": not vals, "ms": ms, "by": by}


def evaluate(records: list[dict], stages: list[str], mode: str) -> dict:
    outs = [run_pipeline(r, stages, mode) for r in records]
    ms = np.array([o["ms"] for o in outs])
    folds = {}
    for r, o in zip(records, outs):
        folds.setdefault(r["fold"], []).append(o["correct"])
    per_fold = [100 * np.mean(v) for _, v in sorted(folds.items())]
    by = {}
    for o in outs:
        if o["correct"]:
            by[o["by"]] = by.get(o["by"], 0) + 1
    n = len(outs)
    return {"pipeline": " → ".join(stages), "mode": mode, "stages": len(stages), "n": n,
            "read_%": 100 * sum(o["correct"] for o in outs) / n,
            "read_fold_sd": float(np.std(per_fold)),
            "wrong_%": 100 * sum(o["wrong"] for o in outs) / n,
            "none_%": 100 * sum(o["none"] for o in outs) / n,
            "ms_mean": float(ms.mean()), "ms_p95": float(np.percentile(ms, 95)),
            "reads_by_stage_%": {k: round(100 * v / n, 2) for k, v in by.items()}}


def localization(records: list[dict], expert: str) -> dict:
    rs = [r["experts"][expert] for r in records if expert in r["experts"]]
    hit, tot = sum(r["loc_hit"] for r in rs), sum(r["loc_total"] for r in rs)
    return {"expert": expert, "images": len(rs), "recall@IoU0.5_%": 100 * hit / tot if tot else float("nan"),
            "boxes_per_image": float(np.mean([r["n"] for r in rs])), "ms_mean": float(np.mean([r["ms"] for r in rs])),
            "ms_p95": float(np.percentile([r["ms"] for r in rs], 95))}
