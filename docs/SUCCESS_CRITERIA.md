# Measurable success criteria

Targets the project is judged against (T-012/S2, D-043). Notebook rules were declared before each run and are only referenced here; current values come from the committed notebook summaries (`notebooks/results/*/summary.json`) and the S8 phone pass (`MVP_VERIFICATION.md`). Values below are from the 40k catalog (T-013/S1, D-050/D-052); 10k values are kept in brackets where a result changed in kind.

| Area | Metric | Target | Measured in | Current (40k catalog, 2026-12-05) |
| --- | --- | --- | --- | --- |
| Scanning | Decode success on real EAN/UPC codes; correct value and format | ≥ 95 % | CNN scanner notebook + phone log | Not measured (Google Code Scanner is temporary) |
| Scanning | Time from code in view to decoded value | p95 < 1 s | Phone log | Not measured |
| Coverage | Real scans that resolve to a known product | Reported honestly; target set after the larger catalog | Phone log, notebook 00 | 1 of 4 real scans (S8); notebook 00 router merge 12/12 on the probe set |
| Retrieval | nDCG@10, hybrid vs e5 and vs char TF-IDF, leak-free queries | Hybrid better than both, paired bootstrap 95 % CI > 0 (notebook 01 rule) | Notebook 01 | ✅ 0.366 vs 0.354 (e5) / 0.339 (TF-IDF); diff CIs [0.004, 0.021] and [0.018, 0.037] (after D-053) |
| Clustering | Pre-declared k rule (revised, D-031): average rank of silhouette, Davies–Bouldin, NMI, stability | Rule satisfied; stability reported as a limitation | Notebook 02 | ✅ k = 150 on the product-type space (range edge, D-052: metrics keep improving with k); seed ARI 0.704 (after D-053) |
| PCA | Reduced dimension adopted only if neighbour overlap ≥ 0.95 and nDCG@10 loss ≤ 0.01 | Rule applied; PCA(2) used for the map only | Notebook 02 | ✅ No reduction adopted (d = 128: overlap 0.71) |
| Personalization | nDCG@10 lift of personalized over generic ranking, synthetic users | > 0 with paired bootstrap 95 % CI > 0 | Notebook 03 | ❌ +0.002, CI [−0.0002, 0.005]: not significant after the category fix (D-053; before: +0.003, CI [0.0002, 0.005]); 1,000 test users, β 0.2, recency half-life 3 [10k: +0.007] |
| Cold start | Fewer than 3 distinct products gives exactly the generic ranking | All cases | Notebook 03, backend tests | ✅ 5/5 cases |
| MMR | Relevance loss vs λ = 1 (rule: smallest λ keeping ≥ 95 % tuning nDCG@10); diversity gain | ≤ 5 % loss, higher diversity | Notebook 03 | ✅ λ = 0.6: −1.9 % nDCG@10; ILD 0.094 → 0.114, themes in top 10 1.9 → 2.4 |
| Latency | Phone request → validated response | p95 < 1 s for catalog products, < 3 s with live lookup | Phone log (`AsapTiming`) | Re-measure on the phone in T-013/S3 [10k: catalog 45–170 ms, live 0.4–2.0 s] |
| Latency | Backend AI pipeline per request | p95 < 50 ms | Notebook 03, backend timing | ✅ Java backend, personalized: p95 24 ms with pgvector, 37 ms exact (localhost, 40k); Python reference 92 ms |
| Text search | nDCG@10 (category queries) and MRR (known-item queries), hybrid vs single methods | α chosen on tuning; reported with paired bootstrap CIs (notebook 04 rule) | Notebook 04 | ✅ α = 0.7: MRR 0.667, better than TF-IDF (+0.056, CI [0.045, 0.067]); vs e5 +0.013, CI [−0.005, 0.030] (not significant); category nDCG@10 0.783, slightly below TF-IDF (−0.006, CI [−0.012, −0.001]) |
| Text search | "No results" gate keeps real queries, rejects nonsense | ≥ 95 % real kept on tuning; nonsense rate reported | Notebook 04 | ✅ Test: 0 % nonsense accepted, 7.8 % real queries rejected |
| Explanations | "Because you viewed X": removing X drops the item more often than removing a random other viewed product | Paired bootstrap 95 % CI > 0 (notebook 05 rule) | Notebook 05 | ✅ 27.8 % vs 6.8 % (+0.21, CI [0.19, 0.23]; 1,656 items) |
| Feedback | nDCG@10 with ratings vs without; disliked kind in the top 10 | CI > 0 and a lower disliked share (notebook 06 rule) | Notebook 06 | ✅ w_like 5, γ 0 (disliked products hidden, no penalty on similar ones): +0.008, CI [0.004, 0.011]; disliked kind 3.6 % → 3.3 %; disliked products shown 2.1 % → 0 % |
| Vector database | pgvector candidates vs exact: top-10 overlap, HNSW recall, query p95 | ≥ 0.95, ≥ 0.95, < 50 ms (notebook 07 rule) | Notebook 07 | ✅ K = 100: overlap 0.993 (CI [0.992, 0.995]), recall@100 0.964, p95 1.8 ms |

Notes:
- e5 alone only ties char TF-IDF (notebook 01); the hybrid is what passes the retrieval rule.
- Personalization, MMR, explanation and feedback quality use synthetic users. There is no user test (D-048), so real-user relevance, task success and usability (SUS) are not measured; the report states this as a limitation.
