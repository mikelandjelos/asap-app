"""Generate notebooks/07_vector_database.ipynb (executed separately with nbconvert; needs the pgvector container)."""
import nbformat as nbf

md, code = nbf.v4.new_markdown_cell, nbf.v4.new_code_cell
nb = nbf.v4.new_notebook()
nb.cells = [
    md("# 07 — Vector database as the first retrieval stage (T-013/S3)\n\n"
       "Component verified: pgvector (HNSW, inner product on L2-normalized e5 vectors) supplies candidates, and the exact hybrid "
       "scoring, personalization, variant collapse and MMR rerank only those (D-051). The candidate set is the union of the "
       "`K` nearest products from the database and the `K` best char TF-IDF matches, so purely lexical matches are not lost. "
       "The in-memory exact pipeline over the whole catalog is the reference (D-041).\n\n"
       "**Queries (seeded).** 1,500 catalog products as queries (500 tuning, 1,000 test). Each is run twice: generic (no history) "
       "and personalized, with a synthetic history of 5 products from the query's own theme (enough for the multi-interest "
       "profile, D-035). Settings come from the production bundle.\n\n"
       "**Rules (declared before the run).**\n"
       "1. **Candidate count K:** from {100, 200, 400, 800}, with `ef_search = K`, choose the smallest K whose final top-10 overlap "
       "with the exact pipeline is ≥ 0.95 on the tuning queries (mean of generic and personalized). Report the test overlap once, "
       "with a bootstrap 95 % CI.\n"
       "2. **Index quality:** at the chosen K, HNSW recall@K against exact e5 search must be ≥ 0.95 on the test queries. If not, "
       "`ef_search` doubles (up to 4K) until it is, and production uses that value.\n"
       "3. **Latency:** the database query p95 at the chosen K is reported against the < 50 ms backend budget "
       "(`SUCCESS_CRITERIA.md`); the exact NumPy scoring time is reported alongside, for context only (different runtime).\n\n"
       "HNSW build settings stay at the pgvector defaults (m = 16, ef_construction = 64); tuning them is a widening item."),
    code("import json, hashlib, platform, random, time\nfrom pathlib import Path\n"
         "import numpy as np, pandas as pd, matplotlib\nmatplotlib.use('Agg')\nimport matplotlib.pyplot as plt\n"
         "import psycopg\nfrom sklearn.feature_extraction.text import TfidfVectorizer\n"
         "ROOT = Path.cwd().parent if Path.cwd().name == 'notebooks' else Path.cwd()\nimport os, sys; os.chdir(ROOT); sys.path.insert(0, str(ROOT))\n"
         "from ml.asap_ml import retrieval as R, ranking as K\n"
         "OUT = ROOT / 'notebooks/results/07_vector_database'; OUT.mkdir(parents=True, exist_ok=True)\nSEED = 20261006\n"
         "BROOT = ROOT / 'data/processed/bundle'; B = BROOT / (BROOT / 'CURRENT').read_text().strip()\n"
         "man = json.loads((B / 'manifest.json').read_text()); P = man['params']; N, D = man['products'], man['dim']\n"
         "E = np.fromfile(B / 'embeddings.f32', dtype='<f4').reshape(N, D)\n"
         "cat = [json.loads(l) for l in (B / 'catalog.jsonl').read_text(encoding='utf-8').splitlines()]\n"
         "cat_src = R.load_catalog(); assert [p['id'] for p in cat_src] == [p['id'] for p in cat]\n"
         "V = TfidfVectorizer(analyzer='char_wb', ngram_range=(3, 5), min_df=2, sublinear_tf=True).fit([R.product_text(p) for p in cat_src])\n"
         "T = V.transform([R.product_text(p) for p in cat_src]).tocsr()\n"
         "clusters = np.load('data/processed/cluster_labels.npy'); keys = np.array([K.variant_key(p) for p in cat_src])\n"
         "DSN = 'postgresql://asap:asap-local@127.0.0.1:5433/asap'\nconn = psycopg.connect(DSN, autocommit=True)\n"
         "info = dict(conn.execute('SELECT key, value FROM bundle_info').fetchall())\n"
         "assert info['version'] == man['version'] and int(info['products']) == N, (info, man['version'])\n"
         "pgv = conn.execute(\"SELECT extversion FROM pg_extension WHERE extname = 'vector'\").fetchone()[0]\n"
         "env = {'python': platform.python_version(), 'numpy': np.__version__, 'pgvector': pgv, 'bundle': man['version'], 'products': N,\n"
         "       'run_utc': time.strftime('%Y-%m-%dT%H:%M:%SZ', time.gmtime())}; env"),
    md("## 1. Queries and the two pipelines"),
    code("rng = random.Random(SEED); idx = rng.sample(range(N), 1500); tune, test = idx[:500], idx[500:]\n"
         "def history(i):\n    same = np.flatnonzero(clusters == clusters[i]); same = same[same != i]\n"
         "    return [int(x) for x in random.Random(SEED + i).sample(list(same), min(5, len(same)))]\n"
         "HIST = {i: history(i) for i in idx}\n"
         "def ann(q, k, ef):\n    conn.execute(f'SET hnsw.ef_search = {int(ef)}')\n"
         "    lit = '[' + ','.join(f'{x:.7g}' for x in q) + ']'\n"
         "    return np.array([r[0] for r in conn.execute('SELECT idx FROM product_vectors ORDER BY embedding <#> %s::vector LIMIT %s', (lit, k))], int)\n"
         "def relevance(i):\n    return P['alpha'] * (E @ E[i]) + (1 - P['alpha']) * (T @ T[i].T).toarray().ravel()\n"
         "def staged(rel, i, k, ef):\n    lex = (T @ T[i].T).toarray().ravel(); out = np.full(N, -np.inf)\n"
         "    keep = np.union1d(ann(E[i], k, ef), np.argpartition(-lex, k)[:k]); out[keep] = rel[keep]; return out\n"
         "def rank(rel, i, hist):\n    s = rel\n"
         "    if hist and K.readiness(hist) == 'SUFFICIENT':\n"
         "        prof = K.multi_interest_profile(E, hist, np.inf, clusters, E[i]); s = K.personalized_scores(rel, E, prof, P['beta'])\n"
         "    cand = K.collapsed_candidates(s, set(hist) | {i}, keys, keys[i], P['candidate_pool'])\n"
         "    return [int(x) for x in K.mmr(cand, s, E, P['mmr_lambda'], P['results'])]\n"
         "REL = {i: relevance(i) for i in idx}\n"
         "EXACT = {(i, m): rank(REL[i], i, HIST[i] if m == 'personal' else []) for i in idx for m in ('generic', 'personal')}\n"
         "len(EXACT)"),
    md("## 2. Rule 1 — candidate count K"),
    code("def overlap(a, b):\n    return len(set(a) & set(b)) / max(1, len(a))\n"
         "rows = []\nfor k in (100, 200, 400, 800):\n    for i in idx:\n        rel = staged(REL[i], i, k, k)\n"
         "        for m in ('generic', 'personal'):\n            got = rank(rel, i, HIST[i] if m == 'personal' else [])\n"
         "            rows.append({'K': k, 'query': i, 'mode': m, 'split': 'tune' if i in set(tune) else 'test', 'overlap': overlap(EXACT[(i, m)], got)})\n"
         "ov = pd.DataFrame(rows)\nsweep = ov.groupby(['K', 'split', 'mode']).overlap.mean().unstack(['split', 'mode']).round(4); sweep"),
    code("tune_mean = ov[ov.split == 'tune'].groupby('K').overlap.mean()\n"
         "passing = [k for k in tune_mean.index if tune_mean[k] >= 0.95]\nK_CHOSEN = int(min(passing)) if passing else 800\n"
         "t = ov[(ov.split == 'test') & (ov.K == K_CHOSEN)].groupby('query').overlap.mean().to_numpy()\n"
         "boot = np.random.default_rng(SEED); bs = [t[boot.integers(0, len(t), len(t))].mean() for _ in range(2000)]\n"
         "rule1 = {'K': K_CHOSEN, 'passed': bool(passing), 'tune_overlap': round(float(tune_mean[K_CHOSEN]), 4),\n"
         "         'test_overlap': round(float(t.mean()), 4), 'test_ci95': [round(float(np.percentile(bs, 2.5)), 4), round(float(np.percentile(bs, 97.5)), 4)],\n"
         "         'test_by_mode': ov[(ov.split == 'test') & (ov.K == K_CHOSEN)].groupby('mode').overlap.mean().round(4).to_dict()}; rule1"),
    md("## 3. Rule 2 — HNSW recall at the chosen K"),
    code("def recall(k, ef):\n    r = []\n    for i in test:\n        truth = set(np.argpartition(-(E @ E[i]), k)[:k].tolist())\n"
         "        r.append(len(truth & set(ann(E[i], k, ef).tolist())) / k)\n    return float(np.mean(r))\n"
         "EF, recalls = K_CHOSEN, {}\nwhile True:\n    recalls[EF] = round(recall(K_CHOSEN, EF), 4)\n"
         "    if recalls[EF] >= 0.95 or EF >= 4 * K_CHOSEN:\n        break\n    EF *= 2\n"
         "rule2 = {'ef_search': EF, 'recall_at_K': recalls[EF], 'passed': recalls[EF] >= 0.95, 'tried': recalls}; rule2"),
    md("## 4. Rule 3 — latency"),
    code("def timing(fn, qs):\n    ms = []\n    for i in qs:\n        t0 = time.perf_counter(); fn(i); ms.append((time.perf_counter() - t0) * 1000)\n"
         "    return {'p50_ms': round(float(np.percentile(ms, 50)), 2), 'p95_ms': round(float(np.percentile(ms, 95)), 2)}\n"
         "for i in test[:20]:\n    ann(E[i], K_CHOSEN, EF)  # warm-up\n"
         "lat = {f'db_K{k}': timing(lambda i, k=k: ann(E[i], k, max(k, EF if k == K_CHOSEN else k)), test[:300]) for k in (100, 200, 400, 800)}\n"
         "lat['numpy_exact_e5'] = timing(lambda i: np.argpartition(-(E @ E[i]), K_CHOSEN)[:K_CHOSEN], test[:300])\n"
         "rule3 = {'db_p95_ms': lat[f'db_K{K_CHOSEN}']['p95_ms'], 'passed': lat[f'db_K{K_CHOSEN}']['p95_ms'] < 50}; lat, rule3"),
    code("fig, ax = plt.subplots(1, 2, figsize=(10, 3.6))\nks = [100, 200, 400, 800]\n"
         "for (split, mode), s in ov.groupby(['split', 'mode']):\n    m = s.groupby('K').overlap.mean(); ax[0].plot(m.index, m.values, marker='o', label=f'{split} · {mode}')\n"
         "ax[0].axhline(0.95, ls='--', c='grey'); ax[0].set_xscale('log', base=2); ax[0].set_xticks(ks, ks); ax[0].set_xlabel('K (candidates per source)')\n"
         "ax[0].set_ylabel('top-10 overlap with exact'); ax[0].legend(fontsize=8)\n"
         "ax[1].bar([str(k) for k in ks], [lat[f'db_K{k}']['p95_ms'] for k in ks], color='#2e7d32'); ax[1].set_xlabel('K'); ax[1].set_ylabel('pgvector query p95 (ms)')\n"
         "fig.tight_layout(); fig.savefig(OUT / 'candidates_latency.png', dpi=130)"),
    md("## 5. Summary"),
    code("sweep.to_csv(OUT / 'overlap_sweep.csv')\n"
         "summary = {'env': env, 'hnsw': {'m': 16, 'ef_construction': 64, 'metric': 'inner product'}, 'queries': {'tune': len(tune), 'test': len(test)},\n"
         "           'rule1_candidates': rule1, 'rule2_recall': rule2, 'rule3_latency': rule3, 'latency': lat,\n"
         "           'all_rules_passed': bool(rule1['passed'] and rule2['passed'] and rule3['passed'])}\n"
         "(OUT / 'summary.json').write_text(json.dumps(summary, indent=1) + '\\n'); summary"),
]
nb.metadata["kernelspec"] = {"name": "python3", "display_name": "Python 3", "language": "python"}
nbf.write(nb, "notebooks/07_vector_database.ipynb")
