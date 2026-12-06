"""Title-page art: the ASAP logo and the barcode-to-meaning picture (teal palette).

Usage: .venv/bin/python ml/report_title.py  ->  report/slike/{asap-logo,naslovna-slika}.png
The barcode is GS1's example code 5901234123457; the map is the real category map of the current bundle, and the
highlighted product's neighbours come from the language model with MMR (illustration, not the exact runtime ranking).
"""
import json, sys
from pathlib import Path
import numpy as np, matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt, matplotlib.patches as mp, matplotlib.image as mpimg
ROOT = Path("/home/mih/cs/elfak/master/is/asap-app")
BR = ROOT / "data/processed/bundle"; B = BR / (BR / "CURRENT").read_text().strip()
OUT = ROOT / "report/slike"
man = json.loads((B / "manifest.json").read_text()); n, d = man["products"], man["dim"]
E = np.fromfile(B / "embeddings.f32", "<f4").reshape(n, d)
T = np.fromfile(B / "type_embeddings.f32", "<f4").reshape(n, d)
mean = np.fromfile(B / "pca_mean.f32", "<f4"); comp = np.fromfile(B / "pca_components.f32", "<f4").reshape(2, d)
cat = [json.loads(l) for l in (B / "catalog.jsonl").read_text().splitlines()]
themes = json.loads((B / "themes.json").read_text()); sample = json.loads((B / "map_sample.json").read_text())
clusters = np.load(ROOT / "data/processed/cluster_labels.npy")
GREEN, ORANGE, INK, GREY = "#2e7d32", "#d9480f", "#1f2328", "#c9ced4"
PAL = ["#2e7d32", "#1565c0", "#d9480f", "#7b1fa2", "#00838f", "#c2185b", "#5d4037", "#f9a825"]
Q = 4616  # Plazma, Bambi
sims = E @ E[Q]
seen, recs = {(cat[Q]["name"].lower(), cat[Q]["brand"].lower())}, []
pool = []
for i in np.argsort(-sims):
    k = (cat[i]["name"].lower(), (cat[i]["brand"] or "").lower())
    if i == Q or k in seen or "plazma" in k[0]: continue
    seen.add(k); pool.append(int(i))
    if len(pool) == 50: break
while len(recs) < 10:  # MMR, lambda 0.6, as in the app
    best = max((p for p in pool if p not in recs), key=lambda p: 0.6 * sims[p] - 0.4 * max([float(E[p] @ E[r]) for r in recs] or [0]))
    recs.append(best)
Z = (T - mean) @ comp.T

def ean13_bars(code):
    L = ["0001101","0011001","0010011","0111101","0100011","0110001","0101111","0111011","0110111","0001011"]
    G = ["0100111","0110011","0011011","0100001","0011101","0111001","0000101","0010001","0001001","0010111"]
    R = ["1110010","1100110","1101100","1000010","1011100","1001110","1010000","1000100","1001000","1110100"]
    P = ["LLLLLL","LLGLGG","LLGGLG","LLGGGL","LGLLGG","LGGLLG","LGGGLL","LGLGLG","LGLGGL","LGGLGL"]
    dg = [int(c) for c in code]; bits = "101"
    for j, c in enumerate(dg[1:7]): bits += (L if P[dg[0]][j] == "L" else G)[c]
    bits += "01010"
    for c in dg[7:]: bits += R[c]
    return bits + "101"

def barcode_to_graph(ax, x0=0.0, w=3.2, h=2.2, dissolve=True):
    bits = ean13_bars(cat[Q]["barcode"]["value"]); m = len(bits); rng = np.random.default_rng(3)
    for j, b in enumerate(bits):
        if b != "1": continue
        x = x0 + j / m * w; t = j / m
        if not dissolve or t < 0.55:
            ax.add_patch(mp.Rectangle((x, 0), w / m * 0.95, h, color=INK, lw=0))
        else:  # bar breaks into dots drifting right
            fade = (t - 0.55) / 0.45
            ys = np.linspace(0, h, int(14 - 10 * fade))
            ax.scatter(x + rng.normal(0, 0.05 + 0.25 * fade, len(ys)) + fade * 0.6, ys + rng.normal(0, 0.05, len(ys)),
                       s=6 + 4 * fade, color=GREEN if fade > 0.5 else INK, alpha=1 - 0.4 * fade, lw=0)
    ax.text(x0 + w / 2, -0.35, cat[Q]["barcode"]["value"], ha="center", fontsize=9, family="monospace", color=INK)

def graph(ax, cx, cy, scale, labels=True):
    dist = np.array([1 - sims[i] for i in recs]); r = 0.45 + (dist - dist.min()) / (np.ptp(dist) + 1e-9) * 0.55
    ang = np.linspace(np.pi / 2, np.pi / 2 + 2 * np.pi, len(recs), endpoint=False)
    P = np.vstack([[cx, cy], np.c_[cx + scale * r * np.cos(ang), cy + scale * r * np.sin(ang)]])
    cl = {k: PAL[i % len(PAL)] for i, k in enumerate(dict.fromkeys(clusters[[Q] + recs]))}
    for j, i in enumerate(recs, 1):
        ax.plot(*zip(P[0], P[j]), color=GREY, lw=1, zorder=1)
    for j, i in enumerate([Q] + recs):
        ax.scatter(*P[j], s=900 if j == 0 else 90, color=ORANGE if j == 0 else cl[clusters[i]], edgecolor="white",
                   lw=1.2, zorder=3)
        if labels and j:
            dx = P[j, 0] - P[0, 0]
            ax.annotate(cat[i]["name"][:20], P[j], xytext=(8 if dx >= 0 else -8, 0), textcoords="offset points",
                        fontsize=6.5, color=INK, ha="left" if dx >= 0 else "right", va="center")
    if labels:
        ax.annotate("Plazma", P[0], ha="center", va="center", fontsize=6.5, color="white", weight="bold", zorder=5)

def save(fig, name):
    fig.savefig(OUT / name, dpi=200, bbox_inches="tight", pad_inches=0.05); plt.close(fig)


from scipy.ndimage import gaussian_filter
from matplotlib.colors import LinearSegmentedColormap, to_rgb
rng = np.random.default_rng(11)
INK, GREEN, ORANGE, GLOW_LIGHT = "#1b2a41", "#0f8b8d", "#f2a541", "#a8dadc"
CODE = "5901234123457"
W_BAR, H = 2.6, 2.3            # barcode block
CX, CY, S = 6.3, 1.15, 1.9     # map centre and scale (figure units)
mz = np.array([[p["x"], p["y"]] for p in sample])
c0 = Z[Q]; span = 0.16
to_fig = lambda xy: (xy - c0) / span * S + [CX, CY]
M = to_fig(mz)
keep = (np.abs(M[:, 0] - CX) < 2.4) & (np.abs(M[:, 1] - CY) < 1.35)
M = M[keep]

fig, ax = plt.subplots(figsize=(8, 2.9), dpi=250); ax.set_axis_off()
# density glow of the map
xs, ys = np.linspace(3.6, 9.0, 400), np.linspace(-0.3, 2.6, 220)
Hh, _, _ = np.histogram2d(M[:, 1], M[:, 0], bins=[ys, xs]); Hh = gaussian_filter(Hh, 6)
glow = LinearSegmentedColormap.from_list("g", [(*to_rgb(GLOW_LIGHT), 0), (*to_rgb(GLOW_LIGHT), 0.55), (*to_rgb(GREEN), 0.40)])
ax.imshow(np.clip(Hh / Hh.max() - 0.04, 0, None) / 0.96, extent=(xs[0], xs[-1], ys[0], ys[-1]), origin="lower", cmap=glow, interpolation="bicubic", zorder=0)
# barcode: solid on the left, then pixels that travel to real map positions
bits = ean13_bars(CODE); m = len(bits)
bars = [j for j, b in enumerate(bits) if b == "1"]
ink, green = np.array(to_rgb(INK)), np.array(to_rgb(GREEN))
start = 0.42
for j in bars:
    x = 0.2 + j / m * W_BAR; t = j / m
    if t < start:
        ax.add_patch(mp.Rectangle((x, 0.0), W_BAR / m * 0.95, H, color=INK, lw=0, zorder=2)); continue
    k = 26
    src = np.c_[np.full(k, x + W_BAR / m / 2), np.linspace(0.02, H - 0.02, k)]
    dst = M[rng.choice(len(M), k)]
    p = np.clip((t - start) / (1 - start) + rng.normal(0, 0.12, k), 0, 1) ** 1.4
    e = p * p * (3 - 2 * p)  # smoothstep
    pos = src * (1 - e[:, None]) + dst * e[:, None]
    cp = np.clip(p * 1.6, 0, 1)[:, None]
    col = ink * (1 - cp) + green * cp
    ax.scatter(pos[:, 0], pos[:, 1], s=4.2 - 3.0 * e, c=col, alpha=0.95 - 0.35 * e, lw=0, marker="s", zorder=3)
# faint map points
ax.scatter(M[:, 0], M[:, 1], s=1.4, color=GREEN, alpha=0.18, lw=0, zorder=1)
# Plazma and its recommendations at real map positions, curved links
P = to_fig(Z[[Q] + recs])
for j in range(1, len(P)):
    ax.annotate("", xy=P[j], xytext=P[0], arrowprops=dict(arrowstyle="-", color=GREEN, lw=0.7, alpha=0.8,
                connectionstyle=f"arc3,rad={0.25 if j % 2 else -0.25}"), zorder=4)
ax.scatter(P[1:, 0], P[1:, 1], s=26, color=GREEN, edgecolor="white", lw=0.8, zorder=5)
for r, a in ((0.36, 0.08), (0.24, 0.14), (0.15, 0.22)):
    ax.add_patch(mp.Circle(P[0], r, color=ORANGE, alpha=a, lw=0, zorder=5))
ax.scatter(*P[0], s=70, color=ORANGE, edgecolor="white", lw=1.2, zorder=6)
ax.text(0.2 + W_BAR * start / 2, -0.22, CODE, ha="center", fontsize=7.5, family="monospace", color=INK)
ax.set_xlim(0, 8.9); ax.set_ylim(-0.45, 2.55); ax.set_aspect("equal")
fig.savefig(OUT / "naslovna-slika.png", dpi=250, bbox_inches="tight", pad_inches=0.05)

NAVY, TEAL, AMBER, LIGHT = "#1b2a41", "#0f8b8d", "#f2a541", "#a8dadc"
def logo(ax, x0=0, y0=0, s=1.0):
    ax.add_patch(mp.FancyBboxPatch((x0, y0), s, s, boxstyle=f"round,pad=0,rounding_size={0.22*s}", fc=NAVY, ec="none"))
    for x, w in ((0.17, 0.06), (0.27, 0.035), (0.335, 0.08)):   # solid bars
        ax.add_patch(mp.Rectangle((x0 + x*s, y0 + 0.2*s), w*s, 0.6*s, color="white", lw=0))
    rng = np.random.default_rng(4)                               # bars breaking into pixels, white -> teal
    cols = [(0.45, 9, "white"), (0.52, 7, "white"), (0.585, 5, TEAL), (0.645, 3, TEAL)]
    for x, k, col in cols:
        q = 0.05 if col == "white" else 0.042
        for y in np.linspace(0.22, 0.78 - q, k):
            ax.add_patch(mp.Rectangle((x0 + (x + rng.normal(0, 0.006))*s, y0 + (y + rng.normal(0, 0.012))*s), q*s, q*s,
                                      color=col, lw=0))
    c = np.array([x0 + 0.79*s, y0 + 0.5*s])                      # the product and its neighbours
    nb = c + np.array([[0.07, 0.19], [0.11, -0.04], [0.03, -0.2], [-0.05, 0.17]]) * s
    for p in nb:
        ax.plot(*zip(c, p), color=LIGHT, lw=1.1*s)
        ax.scatter(*p, s=22*s**2, color=LIGHT, lw=0, zorder=3)
    ax.scatter(*c, s=70*s**2, color=AMBER, lw=0, zorder=4)
fig, ax = plt.subplots(figsize=(1.2, 1.2), dpi=300); ax.set_axis_off(); ax.set_aspect("equal")
logo(ax, 0, 0, 1.0); ax.set_xlim(-0.01, 1.01); ax.set_ylim(-0.01, 1.01)
fig.savefig(OUT / "asap-logo.png", bbox_inches="tight", pad_inches=0, transparent=True)

# pdflatex renders an RGBA PNG with a faint box (alpha soft mask); flatten the picture onto white
from PIL import Image
_p = OUT / "naslovna-slika.png"
Image.open(_p).convert("RGB").save(_p)
