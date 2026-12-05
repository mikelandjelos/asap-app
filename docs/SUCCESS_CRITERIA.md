# Measurable success criteria

Targets the project is judged against (T-012/S2, D-043). Notebook rules were declared before each run and are only referenced here; current values come from the committed notebook summaries (`notebooks/results/*/summary.json`) and the S8 phone pass (`MVP_VERIFICATION.md`). Values must be re-measured after the larger catalog (D-041).

| Area | Metric | Target | Measured in | Current (2026-10-06) |
| --- | --- | --- | --- | --- |
| Scanning | Decode success on real EAN/UPC codes; correct value and format | ≥ 95 % | CNN scanner notebook + phone log | Not measured (Google Code Scanner is temporary) |
| Scanning | Time from code in view to decoded value | p95 < 1 s | Phone log | Not measured |
| Coverage | Real scans that resolve to a known product | Reported honestly; target set after the larger catalog | Phone log, notebook 00 | 1 of 4 real scans (S8); notebook 00 router merge 12/12 on the probe set |
| Retrieval | nDCG@10, hybrid vs e5 and vs char TF-IDF, leak-free queries | Hybrid better than both, paired bootstrap 95 % CI > 0 (notebook 01 rule) | Notebook 01 | ✅ 0.307 vs 0.288 / 0.291; diff CIs [0.012, 0.025] and [0.008, 0.025] |
| Clustering | Pre-declared k rule (revised, D-031): average rank of silhouette, Davies–Bouldin, NMI, stability | Rule satisfied; stability reported as a limitation | Notebook 02 | ✅ k = 60 on the product-type space; seed ARI 0.62 (< 0.7, limitation) |
| PCA | Reduced dimension adopted only if neighbour overlap ≥ 0.95 and nDCG@10 loss ≤ 0.01 | Rule applied; PCA(2) used for the map only | Notebook 02 | ✅ No reduction adopted (d = 128: overlap 0.74) |
| Personalization | nDCG@10 lift of personalized over generic ranking, synthetic users | > 0 with paired bootstrap 95 % CI > 0 | Notebook 03 | ✅ +0.007, CI [0.002, 0.012] (1,000 test users) |
| Cold start | Fewer than 3 distinct products gives exactly the generic ranking | All cases | Notebook 03, backend tests | ✅ 5/5 cases |
| MMR | Relevance loss vs λ = 1 (rule: smallest λ keeping ≥ 95 % tuning nDCG@10); diversity gain | ≤ 5 % loss, higher diversity | Notebook 03 | ✅ λ = 0.7: −1.3 % nDCG@10; ILD 0.105 → 0.119, clusters in top 10 1.9 → 2.3 |
| Latency | Phone request → validated response | p95 < 1 s for catalog products, < 3 s with live lookup | Phone log (`AsapTiming`) | ✅ Catalog 45–170 ms (n = 10); live 0.4–2.0 s (n = 4) |
| Latency | Backend AI pipeline per request | p95 < 50 ms | Notebook 03 | ✅ p95 15 ms |
| Text search | nDCG@10 (category queries) and MRR (known-item queries), hybrid vs single methods | α chosen on tuning; reported with paired bootstrap CIs (notebook 04 rule) | Notebook 04 | ✅ α = 0.8: MRR 0.787, better than TF-IDF (+0.058, CI [0.047, 0.071]) and e5 (+0.022); category nDCG@10 0.789, tied with TF-IDF (CI [−0.025, 0.006]) |
| Text search | "No results" gate keeps real queries, rejects nonsense | ≥ 95 % real kept on tuning; nonsense rate reported | Notebook 04 | ✅ Test: 0 % nonsense accepted, 6.8 % real queries rejected |
| Explanations | "Because you viewed X": removing X drops the item more often than removing a random other viewed product | Paired bootstrap 95 % CI > 0 (notebook 05 rule) | Notebook 05 | ✅ 39.6 % vs 7.5 % (+0.32, CI [0.30, 0.34]; 2,430 items) |
| Feedback | nDCG@10 with ratings vs without; disliked kind in the top 10 | CI > 0 and a lower disliked share (notebook 06 rule) | Notebook 06 | ✅ +0.012, CI [0.009, 0.016]; disliked kind 4.6 % → 4.2 %; disliked products shown 5.9 % → 0 % |
| User test | Task success (scan, open, search, rate) | ≥ 80 % of tasks without help | User test | Not run (after the report, D-040) |
| User test | Usability (SUS) | ≥ 68 (average usability) | User test | Not run |
| User test | Mean relevance rating of the top 5 recommendations, 1–5 | ≥ 3.5 | User test | Not run |

Notes:
- e5 alone only ties char TF-IDF (notebook 01); the hybrid is what passes the retrieval rule.
- Personalization and MMR quality use synthetic users; the like/dislike feedback (S7) and the user test give real relevance data.
