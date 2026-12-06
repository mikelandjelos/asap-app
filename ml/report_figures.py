"""Figures for the report, built from the current runtime bundle (not from notebook plots).

Usage: .venv/bin/python ml/report_figures.py  ->  report/slike/{pca-mapa,hnsw,e5-vektor,podaci,eksperimenti,transformer,k-izbor,razvoj}.png
HNSW is a schematic redrawn after Malkov & Yashunin (2020, Fig. 1); the report credits the source.
"""
import json
from pathlib import Path

import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
import matplotlib.patches
import matplotlib.ticker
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


SERIES = ["#2e7d32", "#1565c0", "#d9480f", "#7b1fa2"]  # validated categorical order (dataviz validator, light)
NB = ROOT / "notebooks/results"


def _axes(ax):
    ax.tick_params(colors=MUTED, labelsize=7)
    for side in ("top", "right"):
        ax.spines[side].set_visible(False)
    for side in ("left", "bottom"):
        ax.spines[side].set_color(POINT)
    ax.grid(axis="y", color="#eef0f2", lw=0.6)
    ax.set_axisbelow(True)
    comma = matplotlib.ticker.FuncFormatter(lambda v, _: f"{v:g}".replace(".", ","))
    ax.xaxis.set_major_formatter(comma)
    ax.yaxis.set_major_formatter(comma)


def hnsw():
    """Schematic of HNSW layers and a greedy search path (redrawn after Malkov & Yashunin, 2020)."""
    rng = np.random.default_rng(7)
    pts = rng.uniform(0, 1, (40, 2))
    layers = [np.arange(40), np.arange(0, 40, 4), np.arange(0, 40, 12)]  # nested: every upper layer is a subset
    query = np.array([0.82, 0.25])
    to_xy = lambda li, i: pts[i] * [1, 0.55] + [li * 0.18, li * 1.25]
    fig, ax = plt.subplots(figsize=(7.6, 4.4), dpi=200)
    ax.set_axis_off()
    for li, idx in enumerate(layers):
        x0, dy = li * 0.18, li * 1.25
        ax.fill([x0 - 0.04, x0 + 1.04, x0 + 1.04, x0 - 0.04], [dy - 0.06, dy - 0.06, dy + 0.61, dy + 0.61],
                color="#f3f6f8", zorder=0)
        for a in idx:  # edges to the 3 nearest neighbours inside the layer
            d = np.linalg.norm(pts[idx] - pts[a], axis=1)
            for b in idx[np.argsort(d)[1:4]]:
                ax.plot(*zip(to_xy(li, a), to_xy(li, b)), color=POINT, lw=0.6, zorder=1)
        P = np.array([to_xy(li, i) for i in idx])
        ax.scatter(P[:, 0], P[:, 1], s=12, color=MUTED, zorder=2)
        ax.text(x0 + 1.08, dy + 0.27, f"sloj {li}" + (" (svi proizvodi)" if li == 0 else ""), fontsize=7.5,
                color=INK, va="center")
    cur, prev = layers[-1][0], None
    for li in range(len(layers) - 1, -1, -1):  # greedy descent from the top layer
        idx = layers[li]
        walk = [cur]
        while True:
            d = np.linalg.norm(pts[idx] - pts[cur], axis=1)
            nb = idx[np.argsort(d)[1:4]]
            best = nb[np.argmin(np.linalg.norm(pts[nb] - query, axis=1))]
            if np.linalg.norm(pts[best] - query) >= np.linalg.norm(pts[cur] - query):
                break
            cur = best
            walk.append(cur)
        W = np.array([to_xy(li, i) for i in walk])
        if prev is not None:
            ax.annotate("", xy=W[0], xytext=prev, arrowprops=dict(arrowstyle="->", color=ACCENT, lw=1, ls="--"))
        ax.plot(W[:, 0], W[:, 1], color=ACCENT, lw=1.6, zorder=3)
        ax.scatter(W[:, 0], W[:, 1], s=20, color=ACCENT, zorder=4)
        prev = W[-1]
    q0 = query * [1, 0.55]
    ax.scatter([q0[0]], [q0[1]], s=90, marker="*", color=SERIES[1], zorder=5)
    ax.annotate("upit", q0, xytext=(6, -10), textcoords="offset points", fontsize=7.5, color=INK)
    ax.set_xlim(-0.1, 1.75)
    fig.tight_layout()
    fig.savefig(OUT / "hnsw.png")


def e5_flow():
    steps = ["tekst proizvoda\n(naziv, brend, ...)", "tokenizacija\n(podreči)", "transformer\nenkoder (12 slojeva)",
             "usrednjavanje\nvektora tokena", "normalizacija\n(dužina 1)", "semantički vektor\n(384 dimenzije)"]
    fig, ax = plt.subplots(figsize=(8.6, 0.95), dpi=200)
    ax.set_axis_off()
    w, gap = 1.0, 0.32
    for i, t in enumerate(steps):
        x = i * (w + gap)
        last = i in (0, len(steps) - 1)
        ax.add_patch(matplotlib.patches.FancyBboxPatch((x, 0), w, 0.62, boxstyle="round,pad=0.02,rounding_size=0.06",
                     fc="#e8f2e9" if last else "#f3f6f8", ec=BUBBLE if last else "#8b949e", lw=0.8))
        ax.text(x + w / 2, 0.31, t, ha="center", va="center", fontsize=6.6, color=INK)
        if i < len(steps) - 1:
            ax.annotate("", xy=(x + w + gap - 0.03, 0.31), xytext=(x + w + 0.03, 0.31),
                        arrowprops=dict(arrowstyle="->", color=MUTED, lw=0.9))
    ax.set_xlim(-0.05, len(steps) * (w + gap) - gap + 0.05)
    ax.set_ylim(-0.05, 0.67)
    fig.tight_layout(pad=0.2)
    fig.savefig(OUT / "e5-vektor.png")


def podaci():
    s = json.loads((NB / "08_dataset_profile/summary.json").read_text())
    comp = [r for r in s["completeness_%"] if r["src"] != "All"]
    order = ["Open Food Facts", "Open Beauty Facts", "Open Pet Food Facts", "Open Products Facts"]
    comp.sort(key=lambda r: order.index(r["src"]))
    fields = [("has_brand", "brend"), ("has_labels", "oznake kvaliteta"), ("has_description", "opis"), ("has_image", "slika")]
    fig, (a1, a2) = plt.subplots(1, 2, figsize=(8.6, 3.0), dpi=200, gridspec_kw={"width_ratios": [1.35, 1]})
    x = np.arange(len(fields))
    bw = 0.19
    for i, r in enumerate(comp):
        a1.bar(x + (i - 1.5) * (bw + 0.015), [r[f] for f, _ in fields], bw, color=SERIES[i], label=r["src"])
    a1.set_xticks(x, [l for _, l in fields])
    a1.set_ylabel("% proizvoda", color=MUTED, fontsize=7.5)
    a1.set_ylim(0, 105)
    a1.set_title("Popunjenost polja po izvoru", fontsize=8.5, color=INK)
    a1.legend(fontsize=6.3, frameon=False, ncol=2, loc="upper center", bbox_to_anchor=(0.5, -0.12))
    _axes(a1)
    a1.set_xticks(x, [l for _, l in fields])
    langs = s["front_label_language"]["top"]
    top = list(langs.items())[:10]
    a2.barh([k for k, _ in top][::-1], [v for _, v in top][::-1], color=SERIES[0], height=0.62)
    for i, (k, v) in enumerate(top[::-1]):
        a2.text(v + 0.6, i, f"{v:.1f}".replace(".", ","), va="center", fontsize=6.3, color=MUTED)
    a2.set_xlabel("% proizvoda sa slikom", color=MUTED, fontsize=7.5)
    a2.set_title("Jezik prednje etikete", fontsize=8.5, color=INK)
    _axes(a2)
    a2.set_yticks(range(len(top)), [k for k, _ in top][::-1])
    a2.grid(axis="y", visible=False)
    a2.grid(axis="x", color="#eef0f2", lw=0.6)
    fig.tight_layout()
    fig.savefig(OUT / "podaci.png")


def eksperimenti():
    n1 = json.loads((NB / "01_data_embeddings_retrieval/summary.json").read_text())
    n3 = json.loads((NB / "03_personalization_mmr/summary.json").read_text())
    fig, (a1, a2) = plt.subplots(1, 2, figsize=(8.6, 2.9), dpi=200)
    sw = n1["hybrid_alpha_sweep"]["no_category"]
    al = [float(k) for k in sw]
    a1.plot(al, list(sw.values()), color=SERIES[0], lw=2, marker="o", ms=3.5)
    best = max(sw, key=sw.get)
    a1.scatter([float(best)], [sw[best]], s=60, facecolor="none", edgecolor=ACCENT, lw=1.4, zorder=3)
    a1.annotate(f"izabrano α = {best.replace('.', ',')}", (float(best), sw[best]), xytext=(-105, 2),
                textcoords="offset points", fontsize=7, color=INK)
    a1.annotate("samo TF-IDF", (0, sw["0.0"]), xytext=(8, -3), textcoords="offset points", fontsize=6.5, color=MUTED)
    a1.annotate("samo e5", (1, sw["1.0"]), xytext=(-30, -12), textcoords="offset points", fontsize=6.5, color=MUTED)
    a1.set_xlabel("α (udeo semantičke sličnosti)", color=MUTED, fontsize=7.5)
    a1.set_ylabel("nDCG@10 (skup za podešavanje)", color=MUTED, fontsize=7.5)
    a1.set_title("Hibridna sličnost", fontsize=8.5, color=INK)
    _axes(a1)
    m = n3["mmr_sweep_tune"]
    lam = [float(k) for k in m]
    nd = [v["ndcg@10"] for v in m.values()]
    cov = [v["cluster_coverage@10"] for v in m.values()]
    a2.plot(cov, nd, color=SERIES[1], lw=2, marker="o", ms=3.5)
    for l, c, n in zip(lam, cov, nd):
        if l in (0.0, 0.6, 1.0):
            a2.annotate(f"λ = {str(l).replace('.', ',')}", (c, n), xytext=(5, 5) if l != 1.0 else (2, -12), textcoords="offset points", fontsize=6.8,
                        color=INK if l == 0.6 else MUTED)
    i6 = lam.index(0.6)
    a2.scatter([cov[i6]], [nd[i6]], s=60, facecolor="none", edgecolor=ACCENT, lw=1.4, zorder=3)
    a2.set_xlabel("broj kategorija među 10 preporuka", color=MUTED, fontsize=7.5)
    a2.set_ylabel("nDCG@10 (skup za podešavanje)", color=MUTED, fontsize=7.5)
    a2.set_title("Diversifikacija (MMR)", fontsize=8.5, color=INK)
    _axes(a2)
    fig.tight_layout()
    fig.savefig(OUT / "eksperimenti.png")


def transformer():
    """One encoder block of the transformer, simplified (after Vaswani et al., 2017, Fig. 1, encoder side)."""
    fig, ax = plt.subplots(figsize=(4.2, 4.6), dpi=200)
    ax.set_axis_off()
    box = lambda y, t, fc: (ax.add_patch(matplotlib.patches.FancyBboxPatch((0.5, y), 2.6, 0.48,
                            boxstyle="round,pad=0.02,rounding_size=0.08", fc=fc, ec="#8b949e", lw=0.8)),
                            ax.text(1.8, y + 0.24, t, ha="center", va="center", fontsize=7.5, color=INK))
    arrow = lambda y0, y1: ax.annotate("", xy=(1.8, y1), xytext=(1.8, y0), arrowprops=dict(arrowstyle="->", color=MUTED, lw=0.9))
    ax.add_patch(matplotlib.patches.FancyBboxPatch((0.15, 1.0), 3.2, 3.4, boxstyle="round,pad=0.02,rounding_size=0.12",
                 fc="none", ec=BUBBLE, lw=1.1, ls="--"))
    ax.text(3.45, 2.7, "\u00d7 12", fontsize=9, color=BUBBLE, va="center")
    box(0.15, "token embeddings + positional encoding", "#e8f2e9")
    box(1.3, "multi-head self-attention", "#f3f6f8")
    box(2.05, "add & norm", "#f3f6f8")
    box(2.8, "feed-forward network", "#f3f6f8")
    box(3.55, "add & norm", "#f3f6f8")
    box(4.65, "contextual token vectors", "#e8f2e9")
    for y0, y1 in ((0.63, 1.3), (1.78, 2.05), (2.53, 2.8), (3.28, 3.55), (4.03, 4.65)):
        arrow(y0, y1)
    # residual connections: branch off the stream before each sub-layer, rejoin at its "add & norm" box
    for y0, y1 in ((1.15, 2.29), (2.67, 3.79)):
        ax.plot([1.8, 0.33, 0.33], [y0, y0, y1], color=ACCENT, lw=0.9)
        ax.annotate("", xy=(0.5, y1), xytext=(0.33, y1), arrowprops=dict(arrowstyle="->", color=ACCENT, lw=0.9))
        ax.scatter([1.8], [y0], s=8, color=ACCENT, zorder=4)
    ax.text(0.08, 1.72, "residual\nconnection", fontsize=6.3, color=ACCENT, ha="right", va="center")
    ax.set_xlim(-0.55, 3.9)
    ax.set_ylim(0.05, 5.2)
    fig.tight_layout(pad=0.2)
    fig.savefig(OUT / "transformer.png")


def k_izbor():
    sw = json.loads((NB / "02_clustering_pca/summary.json").read_text())["k_sweep"]
    ks = sorted(int(k) for k in sw)
    ks = [k for k in ks if k >= 20]
    metrics = [("silhouette", "silueta (\u2191)"), ("davies_bouldin", "Davies\u2013Bouldin (\u2193)"),
               ("nmi_top", "NMI sa taksonomijom (\u2191)"), ("stability_ari", "stabilnost, ARI (\u2191)")]
    fig, axes = plt.subplots(1, 4, figsize=(8.6, 2.1), dpi=200)
    for ax, (key, title) in zip(axes, metrics):
        v = [sw[str(k)][key] for k in ks]
        ax.plot(ks, v, color=SERIES[1], lw=1.8, marker="o", ms=2.5)
        ax.scatter([150], [sw["150"][key]], s=45, facecolor="none", edgecolor=ACCENT, lw=1.3, zorder=3)
        ax.set_title(title, fontsize=7.8, color=INK)
        ax.set_xlabel("k", color=MUTED, fontsize=7.5)
        _axes(ax)
    fig.tight_layout()
    fig.savefig(OUT / "k-izbor.png")


def razvoj():
    """Development timeline (dates from git history), teal palette of the title page."""
    TINK, TEAL, TACC, TGLOW = "#1b2a41", "#0f8b8d", "#f2a541", "#a8dadc"
    phases = [
        ("3.\u20138. sep.", "Predlog i prvi presek", ["skener na telefonu", "deterministi\u010dke preporuke",
                                                       "Android i Spring Boot"]),
        ("sep.\u2013okt.", "Izvori podataka", ["probe izvora", "spajanje po poljima", "katalog od 10\u202f000"]),
        ("do 6. okt.", "AI komponente i MVP", ["hibridna sli\u010dnost", "kategorije, PCA, MMR",
                                               "sa\u017eimanje varijanti"]),
        ("29. nov.\u20135. dec.", "Dorade iz upotrebe", ["ru\u010dni unos i pretraga", "obja\u0161njenja",
                                                         "ocene"]),
        ("5.\u20136. dec.", "Skaliranje", ["katalog od 40\u202f000", "150 kategorija", "pgvector"]),
    ]
    fig, ax = plt.subplots(figsize=(8.6, 1.95), dpi=200)
    xs = np.arange(len(phases))
    ax.plot([-0.45, len(phases) - 0.55], [0, 0], color=TGLOW, lw=3, solid_capstyle="round", zorder=1)
    for x, (date, title, items) in zip(xs, phases):
        last = x == xs[-1]
        ax.scatter([x], [0], s=150, color=TACC if last else TEAL, edgecolor="white", lw=1.5, zorder=3)
        ax.text(x, 0.55, title, ha="center", va="bottom", fontsize=8.6, color=TINK, weight="bold")
        ax.text(x, 0.28, date, ha="center", va="bottom", fontsize=7.6, color=TEAL)
        ax.text(x, -0.32, "\n".join(items), ha="center", va="top", fontsize=7.4, color=TINK, linespacing=1.45)
    ax.set_xlim(-0.55, len(phases) - 0.45)
    ax.set_ylim(-1.12, 0.86)
    ax.axis("off")
    fig.tight_layout(pad=0.2)
    fig.savefig(OUT / "razvoj.png")


if __name__ == "__main__":
    pca_map()
    hnsw()
    e5_flow()
    podaci()
    eksperimenti()
    transformer()
    k_izbor()
    razvoj()
