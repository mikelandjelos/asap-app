"""Carry user-approved theme labels to a re-run clustering (D-053).

Usage: python ml/carry_theme_labels.py OLD_cluster_labels.npy OLD_theme_labels.json
Both clusterings must cover the same catalog in the same order. Each new cluster takes the label of the old cluster
that shares most of its products; a new cluster whose best old match covers < 80 % of its members (or whose old
match is claimed by a larger overlap elsewhere) is listed for user review and keeps the best label provisionally.
Writes ml/theme_labels.json (new ids) and prints a JSON summary.
"""
import json
import sys
from pathlib import Path

import numpy as np

ROOT = Path(__file__).resolve().parents[1]
MIN_SHARE = 0.8

old = np.load(sys.argv[1])
old_labels = json.loads(Path(sys.argv[2]).read_text())
new = np.load(ROOT / "data/processed/cluster_labels.npy")
assert old.shape == new.shape, (old.shape, new.shape)
k = int(new.max()) + 1
assert k == len(old_labels["labels"]), f"k changed: {len(old_labels['labels'])} -> {k}"

matches = []
for c in range(k):
    members = old[new == c]
    counts = np.bincount(members, minlength=k)
    best = int(counts.argmax())
    matches.append((c, best, float(counts[best] / len(members)), len(members)))

claimed, review, labels = {}, [], {}
for c, best, share, size in sorted(matches, key=lambda m: -m[2]):
    labels[str(c)] = old_labels["labels"][str(best)]
    if share < MIN_SHARE or best in claimed:
        review.append({"new": c, "old": best, "share": round(share, 3), "size": size, "label": labels[str(c)],
                       "also_matched_by": claimed.get(best)})
    claimed.setdefault(best, c)

out = dict(old_labels)
out["labels"] = {str(c): labels[str(c)] for c in range(k)}
out["status"] = (old_labels.get("status", "") + "; carried to the re-run clustering by member overlap (D-053)"
                 + (f", {len(review)} to review" if review else ", all matches >= 80 %"))
(ROOT / "ml/theme_labels.json").write_text(json.dumps(out, indent=1, ensure_ascii=False) + "\n")
shares = sorted(m[2] for m in matches)
print(json.dumps({"k": k, "min_share": round(shares[0], 3), "median_share": round(shares[k // 2], 3),
                  "identical_assignment": float((old == new).mean()), "review": review}, indent=1, ensure_ascii=False))
