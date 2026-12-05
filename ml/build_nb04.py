"""Generate notebooks/04_text_search.ipynb (executed separately with nbconvert)."""
import nbformat as nbf

md, code = nbf.v4.new_markdown_cell, nbf.v4.new_code_cell
nb = nbf.v4.new_notebook()
nb.cells = [
    md("# 04 — Text search by product name (T-012/S5a)\n\n"
       "Component verified: typed-query search over the production index. The typed text is encoded exactly like a catalog "
       "product (e5-small through ONNX, `query: ` prefix, mean pooling, L2) and scored with the hybrid "
       "`s = α·cos_e5 + (1−α)·cos_tfidf_char` against the production full-text vectors (D-030). Typed queries are short and unlike "
       "the full product texts that α = 0.9 was tuned on in notebook 01, so α, a \"no results\" gate and MMR are re-decided here. "
       "Search is not personalized (user decision, T-012/S5).\n\n"
       "**Query sets (seeded, derived from the catalog).**\n"
       "- **A — category queries:** the lowercased English leaf category label (leaves with ≥ 5 products, Latin script). "
       "Relevant = products in that leaf. Leaves are split 50/50 into tuning and test. Metrics: nDCG@10, P@10.\n"
       "- **C — known-item queries:** the first 1–3 words of a product name (lowercased), with the brand appended for half of them. "
       "Relevant = the product and its package variants (same name + brand). 500 tuning, 1,000 test products. Metrics: MRR, hit@10.\n"
       "- **N — nonsense queries:** random lowercase strings of 6–12 letters (300 tuning, 1,000 test), for the gate only.\n\n"
       "**Rules (declared before the run).**\n"
       "1. **α:** sweep α ∈ {0, 0.1, …, 1} (α = 0 is char TF-IDF only, α = 1 is e5 only) on the tuning sets and choose the α that "
       "maximizes the mean of nDCG@10 (A) and MRR (C). Report the test values once, with paired bootstrap 95 % CIs against both "
       "single methods.\n"
       "2. **Gate:** two candidate signals, the top-1 hybrid score and the top-1 char TF-IDF score. Each threshold keeps 95 % of the "
       "real tuning queries (A + C). The signal that lets fewer tuning nonsense queries through is used; test rates are reported once.\n"
       "3. **MMR:** keep λ = 0.7 (D-036) if the tuning relevance (same mean as rule 1) loses at most 5 % against λ = 1; otherwise "
       "search uses λ = 1.\n\n"
       "Results are top-10 after variant collapse (one item per name + brand), from a 50-item candidate pool, as in production."),
    code("import json, hashlib, platform, random, string, time\nfrom pathlib import Path\n"
         "import numpy as np, pandas as pd, matplotlib\nmatplotlib.use('Agg')\nimport matplotlib.pyplot as plt\n"
         "from sklearn.feature_extraction.text import TfidfVectorizer\n"
         "ROOT = Path.cwd().parent if Path.cwd().name == 'notebooks' else Path.cwd()\nimport os, sys; os.chdir(ROOT); sys.path.insert(0, str(ROOT))\n"
         "from ml.asap_ml import retrieval as R, ranking as K\n"
         "OUT = ROOT / 'notebooks/results/04_text_search'; OUT.mkdir(parents=True, exist_ok=True)\nSEED = 20261006\n"
         "cat = R.load_catalog(); N = len(cat); E = np.load('data/processed/embeddings_e5-small.npy')\n"
         "nb01 = json.loads(Path('notebooks/results/01_data_embeddings_retrieval/summary.json').read_text())\n"
         "assert hashlib.sha256(E.tobytes()).hexdigest() == nb01['embeddings_sha256']\n"
         "V = TfidfVectorizer(analyzer='char_wb', ngram_range=(3, 5), min_df=2, sublinear_tf=True).fit([R.product_text(p) for p in cat])\n"
         "T = V.transform([R.product_text(p) for p in cat]).tocsr()\n"
         "MODEL_DIR = ROOT / 'data/processed/models/e5-small'; assert (MODEL_DIR / 'model.onnx').exists()\n"
         "enc = R.OnnxEncoder(MODEL_DIR, R.MODELS['e5-small'][2])  # the inference path the Java backend uses\n"
         "keys = np.array([K.variant_key(p) for p in cat]); LAM_DEFAULT = 0.7; POOL = 50\n"
         "import onnxruntime, sklearn\n"
         "env = {'python': platform.python_version(), 'numpy': np.__version__, 'sklearn': sklearn.__version__, 'onnxruntime': onnxruntime.__version__,\n"
         "       'run_utc': time.strftime('%Y-%m-%dT%H:%M:%SZ', time.gmtime())}; env"),
    md("## 1. Query sets"),
    code("leaf = np.array([p['category'] for p in cat])\nsizes = pd.Series(leaf).value_counts()\n"
         "latin = lambda s: all(ord(c) < 0x250 for c in s)  # noqa: E731\n"
         "leaves = sorted(l for l, n in sizes.items() if n >= 5 and l and latin(l))\n"
         "rng = random.Random(SEED); shuffled = leaves[:]; rng.shuffle(shuffled)\n"
         "A = {'tune': shuffled[: len(shuffled) // 2], 'test': shuffled[len(shuffled) // 2:]}\n"
         "A = {s: [{'text': l.lower().replace('-', ' '), 'relevant': set(np.flatnonzero(leaf == l).tolist())} for l in ls] for s, ls in A.items()}\n"
         "def known_item(i, r):\n    words = cat[i]['name'].lower().split(); q = ' '.join(words[: r.randint(1, 3)])\n"
         "    if cat[i].get('brand') and r.random() < 0.5: q += ' ' + cat[i]['brand'].lower()\n"
         "    return {'text': q, 'relevant': set(np.flatnonzero(keys == keys[i]).tolist()), 'target': i}\n"
         "eligible = [i for i, p in enumerate(cat) if latin(p['name']) and len(p['name']) >= 4]\n"
         "picked = random.Random(SEED + 1).sample(eligible, 1500)\n"
         "C = {'tune': [known_item(i, random.Random(SEED + 10 + i)) for i in picked[:500]],\n"
         "     'test': [known_item(i, random.Random(SEED + 10 + i)) for i in picked[500:]]}\n"
         "nr = random.Random(SEED + 2)\nNS = {s: [{'text': ''.join(nr.choice(string.ascii_lowercase) for _ in range(nr.randint(6, 12)))} for _ in range(n)]\n"
         "      for s, n in (('tune', 300), ('test', 1000))}\n"
         "pd.DataFrame({s: {'A_category': len(A[s]), 'C_known_item': len(C[s]), 'N_nonsense': len(NS[s])} for s in ('tune', 'test')}).T"),
    code("pd.DataFrame({'A (category)': [q['text'] for q in A['test'][:8]], 'C (known item)': [q['text'] for q in C['test'][:8]],\n"
         "              'N (nonsense)': [q['text'] for q in NS['test'][:8]]})"),
    md("## 2. Scores per query\nBoth component similarities are computed once per query; any α is then a weighted sum."),
    code("t0 = time.time()\nfor qs in [*A.values(), *C.values(), *NS.values()]:\n"
         "    vecs = enc.encode([q['text'] for q in qs]); lex = (T @ V.transform([q['text'] for q in qs]).T).T.toarray()\n"
         "    for q, v, l in zip(qs, vecs, lex): q['sem'] = E @ v; q['lex'] = l.astype(np.float32)\n"
         "print(f'encoded and scored {sum(len(x) for x in [*A.values(), *C.values(), *NS.values()])} queries in {time.time() - t0:.0f} s')\n"
         "def ranked(q, alpha, lam=1.0):\n    s = alpha * q['sem'] + (1 - alpha) * q['lex']\n"
         "    cand = K.collapsed_candidates(s, set(), keys, None, POOL)\n    return (cand[:10] if lam == 1.0 else K.mmr(cand, s, E, lam)), s\n"
         "def per_query(qs, alpha, lam=1.0):\n    out = []\n    for q in qs:\n        top, _ = ranked(q, alpha, lam); m = R.metrics(top, q['relevant'], 10, 10)\n"
         "        out.append({'ndcg@10': m['ndcg@10'], 'p@10': m['p@10'], 'mrr': m['mrr'], 'hit@10': float(m['mrr'] > 0)})\n    return pd.DataFrame(out)\n"
         "def objective(split, alpha, lam=1.0):\n    return 0.5 * (per_query(A[split], alpha, lam)['ndcg@10'].mean() + per_query(C[split], alpha, lam)['mrr'].mean())"),
    md("## 3. Rule 1 — α sweep (tuning queries only)"),
    code("alphas = [round(a, 1) for a in np.arange(0, 1.01, 0.1)]\nsweep = []\n"
         "for a in alphas:\n    pa, pc = per_query(A['tune'], a), per_query(C['tune'], a)\n"
         "    sweep.append({'alpha': a, 'A_ndcg@10': pa['ndcg@10'].mean(), 'A_p@10': pa['p@10'].mean(), 'C_mrr': pc['mrr'].mean(), 'C_hit@10': pc['hit@10'].mean()})\n"
         "sweep = pd.DataFrame(sweep).set_index('alpha'); sweep['objective'] = 0.5 * (sweep['A_ndcg@10'] + sweep['C_mrr'])\n"
         "ALPHA = float(sweep['objective'].idxmax())\n"
         "ax = sweep[['A_ndcg@10', 'C_mrr', 'objective']].plot(marker='o', figsize=(7, 3.5)); ax.axvline(ALPHA, ls='--', c='grey')\n"
         "ax.set_title(f'Search α sweep (tuning) — chosen α = {ALPHA}'); plt.tight_layout(); plt.savefig(OUT / 'alpha_sweep.png', dpi=120); plt.show()\n"
         "print('chosen α =', ALPHA); sweep.round(4)"),
    md("## 4. Test results, once\nPaired bootstrap (1,000 resamples of queries) of the per-query difference between the chosen α and each single method."),
    code("def boot_diff(x, y, seed=SEED, n=1000):\n    d = np.asarray(x) - np.asarray(y); r = np.random.default_rng(seed)\n"
         "    bs = [d[r.integers(0, len(d), len(d))].mean() for _ in range(n)]\n    return [round(float(d.mean()), 4), round(float(np.percentile(bs, 2.5)), 4), round(float(np.percentile(bs, 97.5)), 4)]\n"
         "methods = {'tfidf-char (α=0)': 0.0, 'e5 (α=1)': 1.0, f'hybrid (α={ALPHA})': ALPHA}\n"
         "pqA = {m: per_query(A['test'], a) for m, a in methods.items()}; pqC = {m: per_query(C['test'], a) for m, a in methods.items()}\n"
         "test = pd.DataFrame({m: {'A_ndcg@10': pqA[m]['ndcg@10'].mean(), 'A_p@10': pqA[m]['p@10'].mean(), 'C_mrr': pqC[m]['mrr'].mean(),\n"
         "                         'C_hit@10': pqC[m]['hit@10'].mean()} for m in methods}).T.round(4)\n"
         "H = f'hybrid (α={ALPHA})'\n"
         "diffs = {f'{H} − {m}': {'A_ndcg@10': boot_diff(pqA[H]['ndcg@10'], pqA[m]['ndcg@10']), 'C_mrr': boot_diff(pqC[H]['mrr'], pqC[m]['mrr'])}\n"
         "         for m in methods if m != H}\nprint(json.dumps(diffs, indent=1)); test"),
    md("## 5. Rule 2 — \"no results\" gate"),
    code("def top1(q, alpha):\n    _, s = ranked(q, alpha); return float(np.max(s))\n"
         "def top1_lex(q):\n    return float(np.max(q['lex']))\n"
         "signals = {'hybrid_top1': lambda q: top1(q, ALPHA), 'tfidf_top1': top1_lex}\ngate = {}\n"
         "for name, f in signals.items():\n    real_tune = np.array([f(q) for q in A['tune'] + C['tune']]); tau = float(np.percentile(real_tune, 5))\n"
         "    gate[name] = {'threshold': round(tau, 4), 'tune_nonsense_accepted': float(np.mean([f(q) >= tau for q in NS['tune']]))}\n"
         "GATE = min(gate, key=lambda g: gate[g]['tune_nonsense_accepted']); f, tau = signals[GATE], gate[GATE]['threshold']\n"
         "gate_test = {'signal': GATE, 'threshold': tau,\n"
         "             'real_rejected': float(np.mean([f(q) < tau for q in A['test'] + C['test']])),\n"
         "             'nonsense_accepted': float(np.mean([f(q) >= tau for q in NS['test']]))}\n"
         "fig, ax = plt.subplots(1, 2, figsize=(11, 3.2))\nfor a, (name, g) in zip(ax, signals.items()):\n"
         "    a.hist([g(q) for q in A['test'] + C['test']], bins=40, alpha=0.6, label='real (test)', density=True)\n"
         "    a.hist([g(q) for q in NS['test']], bins=40, alpha=0.6, label='nonsense (test)', density=True)\n"
         "    a.axvline(gate[name]['threshold'], c='k', ls='--'); a.set_title(name); a.legend()\n"
         "plt.tight_layout(); plt.savefig(OUT / 'gate.png', dpi=120); plt.show()\nprint(json.dumps(gate, indent=1)); gate_test"),
    md("## 6. Rule 3 — MMR on search"),
    code("obj1, obj07 = objective('tune', ALPHA, 1.0), objective('tune', ALPHA, LAM_DEFAULT)\n"
         "loss = 1 - obj07 / obj1; LAM = LAM_DEFAULT if loss <= 0.05 else 1.0\n"
         "def ild_mean(qs, lam):\n    return float(np.mean([K.ild(ranked(q, ALPHA, lam)[0], E) for q in qs]))\n"
         "mmr = {'tune_objective_lambda1': round(obj1, 4), 'tune_objective_lambda07': round(obj07, 4), 'tune_relative_loss': round(float(loss), 4), 'chosen_lambda': LAM,\n"
         "       'test_objective_chosen': round(objective('test', ALPHA, LAM), 4),\n"
         "       'test_ild@10': {'lambda1': round(ild_mean(A['test'], 1.0), 4), 'lambda07': round(ild_mean(A['test'], LAM_DEFAULT), 4)}}; mmr"),
    md("## 7. Qualitative examples\nHand-picked everyday queries, written before the run, including Serbian ones (cross-lingual, shown as examples only: "
       "there are no relevance labels for them). Production settings: chosen α, gate, λ."),
    code("EXAMPLES = ['olive oil', 'dark chocolate', 'dog food', 'shampoo', 'energy drink', 'tuna', 'nutella', 'coffee capsules',\n"
         "            'maslinovo ulje', 'čokolada', 'hrana za pse', 'kafa', 'xqzvbt']\n"
         "def search(text):\n    v = enc.encode([text])[0]; q = {'sem': E @ v, 'lex': (T @ V.transform([text]).T).toarray().ravel()}\n"
         "    if signals[GATE](q) < tau: return []\n    top, s = ranked(q, ALPHA, LAM); return [(int(i), float(s[i])) for i in top]\n"
         "pd.set_option('display.max_colwidth', 60)\n"
         "pd.DataFrame([{'query': t, 'top 3': ' · '.join(f\"{cat[i]['name'][:28]} ({cat[i]['category'][:18]})\" for i, _ in search(t)[:3]) or '— no results —'}\n"
         "              for t in EXAMPLES])"),
    md("## 8. Latency (desktop CPU; not phone timing)\nOne search: ONNX encoding of the typed text + TF-IDF transform + scoring the whole catalog + collapse + MMR."),
    code("rt = {'search_total': R.timed(lambda: search('dark chocolate'), 100), 'encode_only': R.timed(lambda: enc.encode(['dark chocolate']), 100)}; rt"),
    md("## 9. Parity fixture for the Java backend\nTwenty test queries with the exact top-10 product IDs and hybrid scores, plus the gate decision; the backend "
       "must reproduce them (S5b)."),
    code("fx_queries = [q['text'] for q in A['test'][:7]] + [q['text'] for q in C['test'][:7]] + [q['text'] for q in NS['test'][:3]] + ['maslinovo ulje', 'Olive Oil', '  dog   food ']\n"
         "def fixture(text):\n    v = enc.encode([text])[0]; q = {'sem': E @ v, 'lex': (T @ V.transform([text]).T).toarray().ravel()}\n"
         "    top, s = ranked(q, ALPHA, LAM)\n    return {'text': text, 'gateSignal': round(signals[GATE](q), 6), 'accepted': bool(signals[GATE](q) >= tau),\n"
         "            'ids': [cat[i]['id'] for i in top], 'scores': [round(float(s[i]), 6) for i in top]}\n"
         "parity = {'alpha': ALPHA, 'gate': {'signal': GATE, 'threshold': tau}, 'mmrLambda': LAM, 'pool': POOL, 'results': 10,\n"
         "          'tolerances': {'scoreAbs': 1e-4}, 'cases': [fixture(t) for t in fx_queries]}\n"
         "(OUT / 'search_parity.json').write_text(json.dumps(parity, indent=1, ensure_ascii=False)); len(parity['cases'])"),
    md("## 10. Export"),
    code("summary = {'env': env, 'queries': {s: {'A': len(A[s]), 'C': len(C[s]), 'N': len(NS[s])} for s in ('tune', 'test')},\n"
         "  'chosen': {'alpha': ALPHA, 'gate_signal': GATE, 'gate_threshold': tau, 'mmr_lambda': LAM, 'pool': POOL, 'results': 10, 'personalized': False},\n"
         "  'alpha_sweep_tune': {str(a): {c: round(float(v), 4) for c, v in r.items()} for a, r in sweep.iterrows()},\n"
         "  'test': test.to_dict(orient='index'), 'test_diffs': diffs, 'gate_tune': gate, 'gate_test': gate_test, 'mmr': mmr, 'runtime_ms': rt}\n"
         "(OUT / 'summary.json').write_text(json.dumps(summary, indent=2, ensure_ascii=False))\n"
         "sweep.round(4).to_csv(OUT / 'alpha_sweep.csv'); test.to_csv(OUT / 'test.csv')\n"
         "print(json.dumps({k: summary[k] for k in ('chosen', 'test_diffs', 'gate_test')}, indent=1, ensure_ascii=False))"),
    md("## Limitations\n- Relevance comes from the catalog itself: category queries reuse the leaf label that is also part of the product text, "
       "and known-item queries reuse words of the name. Both favour lexical matching; they test that search finds what the catalog says, "
       "not real users' phrasing. The user test and like/dislike feedback (S7) give real signals.\n"
       "- Serbian and other cross-lingual queries are shown only as examples; there are no labels for them.\n"
       "- Random letter strings are an easy negative set; plausible but absent products (e.g. a brand not in the catalog) can still pass the gate.\n"
       "- Timings are desktop CPU; phone/network latency is measured on the phone."),
]
nb.metadata["kernelspec"] = {"name": "python3", "display_name": "Python 3", "language": "python"}
nbf.write(nb, "notebooks/04_text_search.ipynb")
