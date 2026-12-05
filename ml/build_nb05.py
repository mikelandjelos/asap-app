"""Generate notebooks/05_explanations.ipynb (executed separately with nbconvert)."""
import nbformat as nbf

md, code = nbf.v4.new_markdown_cell, nbf.v4.new_code_cell
nb = nbf.v4.new_notebook()
nb.cells = [
    md("# 05 — Recommendation explanations (T-012/S6a)\n\n"
       "Component verified: one short reason per recommended product, derived from what the pipeline did (D-046). The rule "
       "(`ml/asap_ml/ranking.py::explain`, first match wins):\n"
       "1. **BECAUSE_YOU_VIEWED** + related product — personalized, and the item is *not* in the counterfactual list without the "
       "history profile (same exclusions, relevance only, same collapse and MMR). Related = the viewed product most similar to the item.\n"
       "2. **FOR_VARIETY** — MMR brought it in: it is not in the top 10 of the same scores by relevance alone.\n"
       "3. **SAME_THEME** — same type cluster as the scanned product.\n"
       "4. **SIMILAR_TO_QUERY** — otherwise.\n\n"
       "Rules 1 and 2 are counterfactual, so they hold by construction for the whole history and for MMR. What needs evidence is "
       "the *named* product in rule 1.\n\n"
       "**Faithfulness rule (declared before the run).** For every BECAUSE_YOU_VIEWED item, remove the named product (all its "
       "events) from the history and re-rank; as a control, remove one other viewed product drawn at random (seeded). The named "
       "product is a faithful reason if its removal drops the item from the top 10 more often than the control, with the paired "
       "bootstrap 95 % CI of the difference above 0. Users are notebook 03's synthetic test users (same generator and seed), so "
       "no real data is used. Search results get no reason (user decision)."),
    code("import json, hashlib, platform, time\nfrom pathlib import Path\n"
         "import numpy as np, pandas as pd, matplotlib\nmatplotlib.use('Agg')\nimport matplotlib.pyplot as plt\n"
         "from sklearn.feature_extraction.text import TfidfVectorizer\n"
         "ROOT = Path.cwd().parent if Path.cwd().name == 'notebooks' else Path.cwd()\nimport os, sys; os.chdir(ROOT); sys.path.insert(0, str(ROOT))\n"
         "from ml.asap_ml import retrieval as R, ranking as K\n"
         "OUT = ROOT / 'notebooks/results/05_explanations'; OUT.mkdir(parents=True, exist_ok=True)\nSEED = 20261006\n"
         "cat = R.load_catalog(); N = len(cat); E = np.load('data/processed/embeddings_e5-small.npy'); clusters = np.load('data/processed/cluster_labels.npy')\n"
         "nb01 = json.loads(Path('notebooks/results/01_data_embeddings_retrieval/summary.json').read_text())\n"
         "nb02 = json.loads(Path('notebooks/results/02_clustering_pca/summary.json').read_text())\n"
         "nb03 = json.loads(Path('notebooks/results/03_personalization_mmr/summary.json').read_text())\n"
         "assert hashlib.sha256(E.tobytes()).hexdigest() == nb01['embeddings_sha256']\n"
         "assert hashlib.sha256(Path('data/processed/cluster_labels.npy').read_bytes()).hexdigest() == nb02['artifact_sha256']['cluster_labels.npy']\n"
         "ALPHA = nb01['hybrid']['alpha']['no_category']; BETA = nb03['chosen']['beta']; LAM = nb03['chosen']['mmr_lambda']\n"
         "assert nb03['chosen']['method'] == 'multi_interest'; H = float(nb03['chosen']['half_life'] or 'inf')  # recency half-life (D-052)\n"
         "T = TfidfVectorizer(analyzer='char_wb', ngram_range=(3, 5), min_df=2, sublinear_tf=True).fit_transform([R.product_text(p) for p in cat]).tocsr()\n"
         "def relevance(q): return ALPHA * (E @ E[q]) + (1 - ALPHA) * (T @ T[q].T).toarray().ravel()\n"
         "keys = np.array([K.variant_key(p) for p in cat])\n"
         "env = {'python': platform.python_version(), 'numpy': np.__version__, 'run_utc': time.strftime('%Y-%m-%dT%H:%M:%SZ', time.gmtime()),\n"
         "       'alpha': ALPHA, 'beta': BETA, 'mmr_lambda': LAM, 'half_life': H}; env"),
    md("## 1. Synthetic users (notebook 03's generator, test seed)\nPlus cold-start variants: the same queries with only the newest 2 events."),
    code("top = np.array([p['top_category'] for p in cat]); leaf = np.array([p['category'] for p in cat])\n"
         "by_top = {t: np.flatnonzero(top == t) for t in np.unique(top)}; tops = sorted(t for t, ix in by_top.items() if len(ix) >= 30)\n"
         "leaf_size = pd.Series(leaf).value_counts()\n"
         "def make_users(n, seed):  # identical to notebook 03\n    rng = np.random.default_rng(seed); users = []\n    while len(users) < n:\n"
         "        interests = list(rng.choice(tops, rng.integers(1, 4), replace=False)); current = interests[0]\n"
         "        hist = [int(rng.choice(by_top[current if (i < 5 and rng.random() < 0.8) else rng.choice(interests)])) for i in range(20)]\n"
         "        outside = rng.random() < 0.2\n        qtop = rng.choice([t for t in tops if t not in interests]) if outside else current\n"
         "        pool = [i for i in by_top[qtop] if i not in hist and leaf_size[leaf[i]] >= 2]\n        if not pool: continue\n"
         "        q = int(rng.choice(pool))\n        users.append({'hist': hist, 'q': q, 'outside': bool(outside)})\n    return users\n"
         "test = make_users(1000, SEED + 1)\ncold = [{'hist': u['hist'][:2], 'q': u['q'], 'outside': u['outside']} for u in test[:300]]\n"
         "def pipeline(q, hist):\n    \"\"\"The production pipeline (backend RecommendationEngine) plus the explanation rule.\"\"\"\n"
         "    r = relevance(q); personal = K.readiness(hist) == 'SUFFICIENT'\n"
         "    s = K.personalized_scores(r, E, K.multi_interest_profile(E, hist, H, clusters, E[q]), BETA) if personal else r\n"
         "    ex = {q, *hist}; cand = K.collapsed_candidates(s, ex, keys, keys[q]); topn = K.mmr(cand, s, E, LAM)\n"
         "    reasons = K.explain(topn, s, r, ex, keys, keys[q], E, clusters, clusters[q], hist, personal, LAM)\n"
         "    return topn, reasons, personal\n"
         "for u in test + cold: u['top'], u['reasons'], u['personal'] = pipeline(u['q'], u['hist'])\n"
         "pd.Series({'personalized_users': sum(u['personal'] for u in test), 'cold_start_users': sum(not u['personal'] for u in cold)})"),
    md("## 2. How often each reason appears"),
    code("def shares(users):\n    k = pd.Series([kind for u in users for kind, _ in u['reasons']]).value_counts(normalize=True)\n"
         "    return k.reindex(list(K.EXPLANATION_KINDS)).fillna(0.0)\n"
         "dist = pd.DataFrame({'personalized (1,000 users)': shares(test), 'cold start (300 users)': shares(cold)})\n"
         "by_pos = pd.DataFrame([{'position': p + 1, **dict(pd.Series([u['reasons'][p][0] for u in test if len(u['reasons']) > p]).value_counts(normalize=True))}\n"
         "                       for p in range(10)]).set_index('position').reindex(columns=list(K.EXPLANATION_KINDS)).fillna(0)\n"
         "ax = by_pos.plot.bar(stacked=True, figsize=(8, 3.5), rot=0); ax.set_ylabel('share'); ax.set_title('Reason by result position (personalized users)')\n"
         "ax.legend(fontsize=8); plt.tight_layout(); plt.savefig(OUT / 'reasons_by_position.png', dpi=120); plt.show()\n"
         "dist.round(4)"),
    md("## 3. Faithfulness of the named product (rule declared above)"),
    code("rng = np.random.default_rng(SEED + 5); named, control, rows = [], [], []\n"
         "for ui, u in enumerate(test):\n    distinct = list(dict.fromkeys(u['hist']))\n"
         "    for item, (kind, rel) in zip(u['top'], u['reasons']):\n        if kind != 'BECAUSE_YOU_VIEWED':\n            continue\n"
         "        others = [h for h in distinct if h != rel]\n        if not others:\n            continue\n"
         "        other = int(rng.choice(others))\n"
         "        d_named = int(item) not in set(pipeline(u['q'], [h for h in u['hist'] if h != rel])[0].tolist())\n"
         "        d_other = int(item) not in set(pipeline(u['q'], [h for h in u['hist'] if h != other])[0].tolist())\n"
         "        named.append(d_named); control.append(d_other); rows.append(ui)\n"
         "named, control = np.array(named, float), np.array(control, float)\n"
         "def boot(d, n=1000, seed=SEED):\n    r = np.random.default_rng(seed); bs = [d[r.integers(0, len(d), len(d))].mean() for _ in range(n)]\n"
         "    return [round(float(d.mean()), 4), round(float(np.percentile(bs, 2.5)), 4), round(float(np.percentile(bs, 97.5)), 4)]\n"
         "faith = {'byv_items': int(len(named)), 'drop_rate_named': round(float(named.mean()), 4), 'drop_rate_random_other': round(float(control.mean()), 4),\n"
         "         'difference_ci': boot(named - control)}\nfaith['faithful'] = bool(faith['difference_ci'][1] > 0); faith"),
    md("## 4. Examples"),
    code("def name(i): p = cat[int(i)]; return f\"{p['name'][:30]} ({p['category'][:20]})\"\n"
         "ex_rows = []\nfor u in [test[0], test[7], cold[0]]:\n    for item, (kind, rel) in list(zip(u['top'], u['reasons']))[:5]:\n"
         "        ex_rows.append({'scanned': name(u['q']), 'recommended': name(item), 'reason': kind, 'related': name(rel) if rel is not None else ''})\n"
         "pd.set_option('display.max_colwidth', 45); pd.DataFrame(ex_rows)"),
    md("## 5. Runtime of the explanation step (desktop CPU)"),
    code("u = test[1]; r = relevance(u['q']); s = K.personalized_scores(r, E, K.multi_interest_profile(E, u['hist'], H, clusters, E[u['q']]), BETA)\n"
         "ex = {u['q'], *u['hist']}; topn = K.mmr(K.collapsed_candidates(s, ex, keys, keys[u['q']]), s, E, LAM)\n"
         "rt = {'explain_ms': R.timed(lambda: K.explain(topn, s, r, ex, keys, keys[u['q']], E, clusters, clusters[u['q']], u['hist'], True, LAM), 100)}; rt"),
    md("## 6. Parity fixture for the Java backend\nThirty personalized and ten cold-start cases: history and query catalog indices, the expected top 10, "
       "reasons and related indices. The backend must reproduce them exactly (D-046)."),
    code("def case(u):\n    return {'historyIndices': [int(h) for h in u['hist']], 'queryIndex': int(u['q']), 'personal': bool(u['personal']),\n"
         "            'top': [int(i) for i in u['top']], 'kinds': [k for k, _ in u['reasons']], 'related': [None if r is None else int(r) for _, r in u['reasons']]}\n"
         "fixture = {'mmrLambda': LAM, 'beta': BETA, 'alpha': ALPHA, 'cases': [case(u) for u in test[:30]] + [case(u) for u in cold[:10]]}\n"
         "(OUT / 'explanations_parity.json').write_text(json.dumps(fixture)); len(fixture['cases'])"),
    md("## 7. Export"),
    code("summary = {'env': env, 'users': {'personalized': len(test), 'cold_start': len(cold)}, 'kinds': list(K.EXPLANATION_KINDS),\n"
         "  'shares': {c: {k: round(float(v), 4) for k, v in dist[c].items()} for c in dist.columns},\n"
         "  'by_position': {str(p): {k: round(float(v), 4) for k, v in r.items()} for p, r in by_pos.iterrows()},\n"
         "  'faithfulness': faith, 'runtime_ms': rt}\n"
         "(OUT / 'summary.json').write_text(json.dumps(summary, indent=2)); dist.round(4).to_csv(OUT / 'reason_shares.csv')\n"
         "print(json.dumps({k: summary[k] for k in ('shares', 'faithfulness')}, indent=1))"),
    md("## Limitations\n- Users and their histories are synthetic (notebook 03); the shares show how the rule behaves, not what real users see.\n"
       "- The named product is the single most similar viewed product; the profile is built from several, so the reason simplifies "
       "a combined effect. The faithfulness test measures how well that simplification holds.\n"
       "- Whether people find the reasons helpful needs the user test."),
]
nb.metadata["kernelspec"] = {"name": "python3", "display_name": "Python 3", "language": "python"}
nbf.write(nb, "notebooks/05_explanations.ipynb")
