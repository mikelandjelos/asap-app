"""Figures for the report, built from the current runtime bundle (not from notebook plots).

Usage: .venv/bin/python ml/report_figures.py  ->  report/slike/pca-mapa.png
"""
import json
from pathlib import Path

import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
import numpy as np

ROOT = Path(__file__).resolve().parents[1]
BROOT = ROOT / "data/processed/bundle"
B = BROOT / (BROOT / "CURRENT").read_text().strip()
OUT = ROOT / "report/slike"

INK, MUTED, POINT, BUBBLE, ACCENT = "#1f2328", "#59636e", "#c9ced4", "#2e7d32", "#d9480f"
SEED = 20261006


def pca_map():
    man = json.loads((B / "manifest.json").read_text())
    n, d = man["products"], man["dim"]
    T = np.fromfile(B / "type_embeddings.f32", dtype="<f4").reshape(n, d)
    mean = np.fromfile(B / "pca_mean.f32", dtype="<f4")
    comp = np.fromfile(B / "pca_components.f32", dtype="<f4").reshape(2, d)
    themes = json.loads((B / "themes.json").read_text())
    sample = json.loads((B / "map_sample.json").read_text())

    Z = (T - mean) @ comp.T
    explained = Z.var(0) / ((T - mean) ** 2).sum(1).mean()

    # Illustrative user (not real data): newest-first history of 8 products from two categories.
    by_label = {t["label"]: t["cluster"] for t in themes}
    clusters = np.load(ROOT / "data/processed/cluster_labels.npy")
    rng = np.random.default_rng(SEED)
    hist = np.concatenate([rng.choice(np.flatnonzero(clusters == by_label[l]), k, replace=False)
                           for l, k in (("Wet pet food", 5), ("Shampoos & conditioners", 3))])
    you = T[hist].mean(0)
    you = (you / np.linalg.norm(you) - mean) @ comp.T

    fig, ax = plt.subplots(figsize=(8.2, 5.6), dpi=200)
    sx, sy = [p["x"] for p in sample], [p["y"] for p in sample]
    ax.scatter(sx, sy, s=3, color=POINT, lw=0, zorder=1, label="proizvodi (uzorak)")
    sizes = np.array([t["size"] for t in themes])
    ax.scatter([t["x"] for t in themes], [t["y"] for t in themes], s=8 + sizes * 0.22, color=BUBBLE, alpha=0.35,
               edgecolor="white", linewidth=0.8, zorder=2, label="kategorije (veličina = broj proizvoda)")
    ax.scatter(Z[hist, 0], Z[hist, 1], s=14, color=ACCENT, alpha=0.55, lw=0, zorder=3, label="istorija primera korisnika")
    ax.scatter([you[0]], [you[1]], s=170, marker="*", color=ACCENT, edgecolor="white", linewidth=0.8, zorder=4,
               label="„You“ (primer korisnika)")

    # Direct labels for the largest categories, skipping any that would collide with an earlier one.
    fig.canvas.draw()
    placed = []
    for t in sorted(themes, key=lambda t: -t["size"])[:22]:
        for ha, dx in (("center", 0), ("left", -4), ("right", 4)):
            txt = ax.annotate(t["label"], (t["x"], t["y"]), xytext=(dx, 7), textcoords="offset points", ha=ha,
                              fontsize=6.5, color=INK, zorder=5)
            bb = txt.get_window_extent(renderer=fig.canvas.get_renderer()).expanded(1.05, 1.15)
            frame = ax.get_window_extent()
            inside = frame.contains(bb.x0, bb.y0) and frame.contains(bb.x1, bb.y1)
            if inside and not any(bb.overlaps(o) for o in placed):
                placed.append(bb)
                break
            txt.remove()

    ax.set_xlabel(f"PC1 ({explained[0]:.1%} varijanse)".replace(".", ","), color=MUTED, fontsize=8)
    ax.set_ylabel(f"PC2 ({explained[1]:.1%} varijanse)".replace(".", ","), color=MUTED, fontsize=8)
    ax.tick_params(colors=MUTED, labelsize=7)
    for side in ("top", "right"):
        ax.spines[side].set_visible(False)
    for side in ("left", "bottom"):
        ax.spines[side].set_color(POINT)
    ax.legend(loc="lower left", fontsize=7, frameon=False, markerscale=0.8)
    fig.tight_layout()
    OUT.mkdir(parents=True, exist_ok=True)
    fig.savefig(OUT / "pca-mapa.png")
    print("pca-mapa.png", [round(float(e), 4) for e in explained], "labels", len(placed))


if __name__ == "__main__":
    pca_map()
