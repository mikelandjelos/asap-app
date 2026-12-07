# Task plans and approval state

This file records the active and recent task plans. The approval protocol is mandatory and defined in `AGENTS.md` and `docs/WORKFLOW.md`. Every subtask plan must name its affected documentation; synchronizing those files is part of that subtask, never deferred to task closure.

Completed T-001…T-010 plans are archived locally in `.archive/docs/PLANS_HISTORY.md` (and in git history before T-012/S0).

## T-011 — AI MVP delivery (revised plan, D-026)

- **Status:** Plan approved 2026-10-06 (“I accept the revised plan for now”). T-010/S1 accepted as a draft; T-010/S2–S3 deferred until after the MVP (D-026). T-009/S1 accepted 2026-10-06; its S2 is folded into T-011/S2.
- **S1:** Approved 2026-10-06 (“I approve t-011/s1”); complete, awaiting acceptance. The user proposed multiple APIs behind an adapter + router; this is incorporated (AI_MVP_DESIGN §2).
  - **Evidence:** `docs/AI_MVP_DESIGN.md` covers every open choice with a recommendation, alternatives, rationale and the notebook matrix; D-027 is recorded.
  - **Diagrams:** `component-architecture.puml` revised and `recommendation-pipeline.puml` added. Both pass syntax checks in the default and Serbian variants; their renders were regenerated and visually checked. Presentation renders were not regenerated.
  - **Report:** new §3.6 and pipeline figure; caption updated. pdfLaTeX and LuaLaTeX each built twice to 22 pages with clean final logs; pages 16–17 inspected; copied to `report/report.pdf`.
  - **Docs synced:** architecture, requirements, domain note, evaluation, hub, audit, TODO, status, handoff. `git diff --check` passes.
  - No code, downloads or provider calls.
- **S1 accepted** 2026-10-06 with amendments (D-028): English app text, vector DB after the MVP.
- **S1a (explicit user instruction “correct all the serbian text before you continue”):** translate `strings.xml`, the I1 fixture JSON, Android test literals and I1 contract examples to English; update label references in report/status. Verification: 32/32 Android tests, 0 lint issues, debug APK; 23/23 backend tests. Report rebuilt. Presentation (deferred) still quotes the old label.
- **S2:** Approved 2026-10-06 (“I agree with everything else”); complete and accepted 2026-10-06 (“I accept”).
- **S3:** approved 2026-11-30 ("we can proceed"), accepted 2026-11-30: 5 Espresso tests on the phone against MockWebServer (known, unknown, backend down → Try again, clear history, Analytics), all pass; D-044. Found and fixed a bug: the Scan tab did not refresh Recent after History was cleared (`ScanFragment.onHiddenChanged`). Gradle uninstalled the app after the first run (history lost); `leaveApksInstalledAfterRun` now prevents that.
- **S4:** approved 2026-11-30 (inline field; 8 digits valid as both formats → EAN-8), accepted 2026-11-30: `ManualBarcode` (format from length, check digit and UPC-E rules mirroring backend `BarcodeRules`; spaces/dashes stripped), inline field + Look up on the Scan card, sent through `ScanSession.open`. The bottom bar hides while the keyboard is open (it covered the field's messages). 48 unit tests (+7), 7/7 on-device tests (+2), lint 0, phone check with the real backend.
- **S5:** approved 2026-11-30 in three parts, each reviewed: S5a notebook 04, S5b backend `POST /api/v2/search-queries`, S5c app (one field: digits → barcode, otherwise search). Search is not personalized (user).
  - **S5a:** accepted 2026-11-30. Empty search state: keep the gate and show a helpful message ("try the brand or the English name"), user choice for S5c. Rules declared before the run; results: α = 0.8 (MRR 0.787 vs TF-IDF 0.729 / e5 0.766; category nDCG@10 tied with TF-IDF), gate = hybrid top-1 ≥ 0.756 (test: 0 % nonsense accepted, 6.8 % real rejected; it also rejects some Serbian queries), MMR λ = 0.7 kept (−1.1 %). 56 ms per search on desktop CPU. Parity fixture `notebooks/results/04_text_search/search_parity.json` for S5b; D-045.
  - **S5b:** approved and accepted 2026-11-30: bundle `20261130-933b4ef0` = previous files unchanged + `params.search` + `fixtures/search_parity.json` (verifier OK); `POST /api/v2/search-queries` (NFC/trim/collapse, 2–100 chars, `REQUIRED`/`TOO_SHORT`/`TOO_LONG`, no history), `RecommendationEngine.search` (search α, top-1 gate, variant collapse, MMR); backend 61/61 (`SearchParityTest` matches all 20 notebook cases; 4 new HTTP tests). Smoke test 25–96 ms per search.
  - **S5c:** approved and accepted 2026-11-30: the Scan field takes a barcode or a name (only digits/spaces/dashes → barcode path, else search, ≥ 2 characters); `ScanSession.search` (same phases, records no history, retry repeats the search); Product tab shows "Results for “…”" with the result cards (no product card), "No close matches for “…”" + "Try the brand or the English product name.", searching and offline states; `V2Client.search` + strict validation (generic, `NOT_USED`). Android 55 unit tests (+7), 9/9 on-device (+2), lint 0; phone check against the real backend ("dog food" results, "kafa" empty).
- **S6:** approved 2026-11-30 in two parts (S6a notebook 05 + backend, S6b app); wording and "no reason on search" accepted.
  - **S6a:** accepted 2026-11-30. Rule in `ml/asap_ml/ranking.py::explain` (BECAUSE_YOU_VIEWED → FOR_VARIETY → SAME_THEME → SIMILAR_TO_QUERY, counterfactual first two). Notebook 05: personalized shares 24.3 / 14.2 / 53.1 / 8.4 %; faithfulness 39.6 % vs 7.5 % control (+0.32, CI [0.30, 0.34]). Backend: `explanation` on scan items (none on search), `ExplanationParityTest` (40 cases exact), backend 63/63. D-046.
  - **S6b:** approved and accepted 2026-11-30: reason line with a lightbulb icon under each scan result card (hidden on search results and in History), read by the screen reader with the card; strict validation (known kinds; a named product exactly for BECAUSE_YOU_VIEWED; none on search). Android 57 unit tests (+2), 9/9 on-device (reason assertions added; known-product fixture re-captured with reasons), lint 0; phone check with the real backend.
- **Remaining order (D-048):** lean item 2 (pgvector in Docker, 30–50k products); it may be widened after the report and deck if time allows.
- **S7:** approved 2026-12-05 in three parts (S7a notebook 06, S7b backend + bundle, S7c app). User choices: a separate notebook 06 (notebook 03 and its outputs stay unchanged); a dislike hides the product and pushes similar ones down; rating buttons also on search results; a like counts toward the 3-product threshold, a dislike does not.
  - **S7a:** accepted 2026-12-05. Notebook 06 (416 tuning / 854 test synthetic users): chosen w_like = 2, γ = 0; test nDCG@10 0.663 → 0.676 (+0.012, CI [0.009, 0.016]), disliked kind in top 10 4.6 → 4.2 %, disliked products shown 5.9 → 0 %. γ > 0 lowers the disliked share (to 2.2 % at 0.5) but costs nDCG, so the declared rule picks 0; the user kept the result as declared (D-047). Parity fixture `feedback_parity.json` (35 cases) for S7b.
  - **S7b:** accepted 2026-12-05. Bundle `20261205-86f6aa95` (data unchanged; `params.feedback` w_like 2, γ 0, rating window 20). History kinds `PRODUCT_VIEWED`/`LIKED`/`DISLIKED`; newest rating per product wins; weighted multi-interest profile; likes count toward the threshold; rated products excluded; explanations name viewed or liked products. Backend 66/66 (`FeedbackParityTest` 35 cases exact; HTTP test for ratings).
  - **S7c:** accepted 2026-12-05. 👍/👎 icon buttons on every result card (scan and search) and on the shown product's own card (added after review), toggle off on a second tap, screen-reader labels; ratings in a separate `ratings.json` next to `history.json` (newest per product, 50 / 90 days, cleared with history); requests merge the newest 20 views and 20 ratings, strictly newest first. Android 58 unit tests (+1), 10/10 on-device (+1: rate the shown product, switch like→dislike, and a result's like is sent with the next request), lint 0; phone check. The UI test also backs up and restores `ratings.json`.
- **S8:** approved and accepted 2026-12-05: "Add it to Open Food Facts" button + note on the not-found screen; opens `https://world.openfoodfacts.org/cgi/product.pl?type=add&code=<barcode>` (checked live: redirects to OFF sign-in, then the add form); no button for in-store codes (mirrors the backend's restricted rule); Snackbar when no browser. Android 60 unit tests (+2), 11/11 on-device (+1), lint 0; phone check with a real unknown barcode. D-049.
- **T-012 closed** 2026-12-05 by the user. Totals: backend 66 tests, Android 60 unit + 11 on-device, lint 0, notebooks 00–06, bundle `20261205-86f6aa95`.
  - **Probes:** terms rechecked; 26 probe calls run (`ml/probes/run_probes.py`); `notebooks/00_source_probes.ipynb` executed clean with results in `notebooks/results/00_source_probes/`.
  - **Catalog:** OFF, OBF and OPFF exports downloaded and checksummed; `ml/asap_ml/catalog.py` built a 10,000-product catalog plus manifest. The first selection run produced 25k junk strata; this was fixed with taxonomy, script and meta-tag filters.
  - **Records:** D-029, the evaluation S2 section and design §2/§3 updated; T-009 closed.
  - **Report facts for the end:** the router-merge completeness table, provider latencies and catalog stats.
- **S3:** Approved 2026-10-06 (“yes, continue”); complete, awaiting acceptance.
  - **Run:** ML stack pinned in `ml/requirements.txt`; model licences checked (MIT/Apache-2.0) and revisions pinned. Shared code is in `ml/asap_ml/retrieval.py`. `notebooks/01_data_embeddings_retrieval.ipynb` was executed clean with results in `notebooks/results/01_data_embeddings_retrieval/`.
  - **Gate failure:** the provisional gate "embedding beats TF-IDF" failed for e5 alone. A hybrid tuned on disjoint queries passes with significance (D-030).
  - **Issues fixed during the run:** `optimum` was incompatible with transformers 5.x, so export is now done with `torch.onnx` (wrapper module).
  - **Report facts for the end:** the leak-free methodology, the results table with CIs, the α sweep, ONNX parity and the latency table.
- **S3:** accepted 2026-10-06 (“I accept S3”).
- **S4:** Approved 2026-10-06 (“continue with S4”); complete, awaiting acceptance.
  - **Run:** `ml/asap_ml/structure.py` added; `notebooks/02_clustering_pca.ipynb` executed clean with results in `notebooks/results/02_clustering_pca/`.
  - **Rule revision:** the first run gave language clusters. A representation comparison (full / type / debiased) followed, and the user approved a revised selection rule (“yeah”, D-031) on UX grounds.
  - **Report facts for the end:** the representation table, k sweep, rule revision, themes, PCA variance and reduction tables, and the map.
- **S4:** accepted 2026-10-06 (“good, I accept it”).
- **S5:** Approved 2026-10-06 (“you can continue”); complete, accepted 2026-10-06 (“very cool”). The user added D-033 (map views and personal analytics dashboard).
  - **Run:** `ml/asap_ml/ranking.py` added; `notebooks/03_personalization_mmr.ipynb` executed clean with results in `notebooks/results/03_personalization_mmr/`.
  - **Bug fixed during the run:** bootstrap index sizing for subgroup CIs.
  - **User note recorded:** post-MVP drift monitoring and refit of PCA, clusters and TF-IDF (TODO).
  - **Report facts for the end:** the synthetic-user protocol, personalization table with CIs, cold-start table, MMR trade-off and runtime.
- **S6 split** into S6a–S6d, each approved separately (proposed 2026-10-06).
- **S6a:** Approved 2026-10-06 (“cool, let's go”); complete, awaiting acceptance.
  - **Export:** `ml/export_bundle.py` exports bundle `20261006-d7293828` (12 files, 526 MB), asserting the notebook hashes and parameters.
  - **Verification:** `ml/verify_bundle.py` passes all 10 checks from bundle files only, with a pure-Python TF-IDF max error of 5e-9.
- **S6a:** accepted 2026-10-06 (“good, continue”).
- **S6b:** Approved 2026-10-06 (“good, continue”); complete, awaiting acceptance.
  - **Dependencies:** versions checked on Maven Central; the DJL natives are bundled (no runtime download).
  - **Code:** 9 new main classes in `backend/.../ai/`, plus `CharTfidfTest` and `BundleParityTest`.
  - **Verification:** `./mvnw verify` passes 32/32 (23 existing + 4 unit + 5 parity, none skipped). v1 still starts and serves without a bundle. The JAR is ~101 MB.
  - **Report facts for the end:** Java parity and Java latency.
- **S6b:** accepted 2026-10-06 (“I think this is good”).
- **S6c:** Approved 2026-10-06 (“you can continue”); complete, awaiting acceptance.
  - **Code:** `PersonalRanker`, `RecommendationEngine`, `AiConfiguration` and the `api/v2` package (`V2Contract`, `HistoryValidator`, `V2Controller`), plus `InvalidRequestException`. The size filter was generalized to per-path limits; v1 is unchanged.
  - **Pre-existing bug fixed:** unknown routes returned 500 through the catch-all handler and now return a 404 problem.
  - **Tests:** 46/46 (+5 ranking parity, +8 v2 HTTP, +1 no-bundle 404).
  - **Smoke test:** packaged-JAR startup 5.4 s, about 9 ms per request over HTTP.
  - **Issue found:** same name+brand variants flood results; S6c.1 is proposed.
- **S6c:** accepted 2026-10-06 (“do as per you recommended”); S6c.1 approved in the same message.
- **S6c.1:** complete, awaiting acceptance.
  - **Changes:** `ranking.variant_key/collapsed_candidates`; notebook 03 re-executed with a new before/after section; exporter/verifier/Java updated (`variantKey` exported per product; `ProductText.variantKey` and `recommendUncatalogued` for S6d).
  - **Versioning bug fixed:** bundle versions now hash the params and notebook summaries, since the first re-export kept the old version id. New bundle `20261006-ee94fdb0`.
  - **Verification:** verifier 10/10; Java 46/46. The smoke query now returns 10 distinct products.
- **S6c.1:** accepted 2026-10-06 (“yes, go on, great”); S6d approved in the same message.
- **S6d:** complete, awaiting acceptance.
  - **Code:** `sources` package (types, OFF, UPCitemdb, router, fetcher), AI configuration properties, and the v2 uncatalogued path (`gtin:` ids, `fieldSources`, UPC attribution).
  - **Tests:** 54/54 (+6 source/router unit, +2 HTTP with a scripted fetcher; the tests never use the network).
  - **Live check:** about 5 OFF and 2 UPCitemdb calls; results in V2_CONTRACT.
  - **Fix:** UPCitemdb spacing is now configurable (tests use 0 s).
- **S6d:** accepted 2026-10-06 (“yes I accept”).
- **Theme label pass:** approved 2026-10-06 (“do the label pass”); done.
  - **Labels:** 60 short English labels in `ml/theme_labels.json`, based on each cluster's top categories, shares and sample names; status "proposed, user review pending". The exporter applies them and keeps `autoLabel`; the label file is part of the bundle version hash.
  - **Verification:** bundle `20261006-07904a7f`, verifier 10/10, Java 54/54.
  - **Remaining limitation:** external products whose OFF categories are non-English (e.g. "Pâtes à tartiner") can still land in mixed themes.
- **Post-MVP note:** `docs/POST_MVP_ARCHITECTURE.md` written on request (2026-10-06).
- **S7 — Android v2 + polished UI.** Plan written 2026-10-06 after “then continue to the 7”. Five sub-steps, committed one at a time:

| Sub-step | Scope | Acceptance evidence |
| --- | --- | --- |
| S7a | Data layer: strict v2 Retrofit client + validator; device history store (app-private JSON, newest 50, 90-day max age, clear); `PRODUCT_VIEWED` recorded after a known product is shown; newest 20 sent | unit tests (client, validator, store ordering/limits/expiry), lint |
| S7b | Material 3 shell: Material Components, light/dark theme, single Activity + bottom navigation (Scan, Product, Map, History), scanner flow moved over, English strings | build, lint, tests, phone launch |
| S7c | Product screen: product card (theme chip, source/attribution), results list with mode label, tap a result to open it, all states (loading/empty/unknown/unavailable/error + retry) | tests for UI models, phone check of each state |
| S7d | **Analytics** tab (chart icon, D-039): PCA "you vs themes" as the main chart plus further personal analytics, and the History screen (list, clear, privacy notice) | phone check, screenshots |
| S7e | Accessibility and end-to-end verification on the phone: TalkBack labels, 48 dp targets, contrast, 200 % font, dark mode | checklist + screenshots; Android/backend test counts |

  The UI decisions (visual style, navigation, results layout, map content) are asked of the user before S7b. S7a needs none of them.
- **UI decisions (user, 2026-10-06, D-038):** fresh grocery green; bottom tabs; one labelled results list; map with themes, you and scans.
- **S7a:** approved by “then continue to the 7”; complete, awaiting acceptance.
  - **Code:** `V2ApiModels`, `V2ApiService`, `V2ResponseValidator`, `V2Client` and `ApiClientFactory.createV2`; `history/HistoryStore`. API 23-safe (no `java.time`/`List.of`).
  - **Tests:** 41/41 (+9: request serialization, validator accept/reject cases, client failure classes, store order/window/limits/expiry/clear/corrupt file). Lint 0.
  - **Visible change:** none on the phone yet (UI in S7b–c).
- **S7a:** accepted 2026-10-06 (“good, you can continue”); S7b approved in the same message.
- **S7b:** complete in code, awaiting acceptance.
  - **Dependency:** Material Components 1.14.0.
  - **Theme and shell:** grocery-green Material 3 light/dark palette (`values[-night]/colors.xml`); single Activity with toolbar + `BottomNavigationView` (Scan, Product, Map, History) and kept-alive fragments; edge-to-edge insets.
  - **Scan screen:** scan card and the 5 most recent distinct products (tap to reopen).
  - **Session:** `ScanSession` (v2 successor of the v1 coordinator: cancellation, stale-drop, history recorded only for KNOWN) held in `SessionViewModel`.
  - **Product screen:** state summary (full card and list in S7c). Map/History are placeholders until S7d.
  - **Removed:** v1-only UI classes `ScanQueryCoordinator` and `I1OutcomeUiModel`, with their tests; v1 strings replaced by English UI strings.
  - **Verification:** tests 34/34 (+5 `ScanSessionTest`, −7 removed v1 UI tests); lint 0 after fixing 4 findings; debug APK 9.2 MB installed on the phone. The visual check is pending because the phone was locked.
- **S7b phone check (2026-10-06):** "Quattro Plazma" resolved in dark mode with theme "Biscuits & crackers" and 10 results.
  - **Bug reported by the user:** every later scan showed "temporarily unavailable". Cause: UPCitemdb's 11 s spacing guard. Fix: a 5/min rolling burst window.
  - **Test-run OOM:** the backend test JVM was OOM-killed while the phone-test backend held a second copy of the model; it was rerun with the backend stopped and passed 54/54.
  - **Second root cause:** after the burst fix, scans still showed "unavailable". The new per-lookup logging showed `transport` failures at exactly the 1.5 s per-source timeout.
    - Diagnosis: `curl` took 0.8–1.0 s, a Java client 1.0–4.8 s; IPv6 was ruled out (IPv4-only DNS).
    - Fix: configurable timeouts (8 s per source, 12 s total, 4 s connect). The failing barcode now resolves to an honest `UNKNOWN` in 2.0 s.
  - **Pending:** dark-mode status-bar icon contrast, to fix in S7c.
- **Order after the MVP (user, 2026-10-06, D-040):**
  1. Finish S7c–S7e and S8.
  2. CNN/TFLite scanner replacement, before the report, because deep learning for barcodes is a promised component.
  3. A new report written from scratch, following the user's instructions.
  4. Then: user-perspective testing, demo preparation, presentation, deployment, and the post-MVP refit pipeline (Airflow-style orchestration, `POST_MVP_ARCHITECTURE.md`).
- **S7c:** approved 2026-10-06 (“let's go legend!”). The S7d Analytics content proposal (PCA main chart, top themes, personalization status, 14-day activity, data sources) still needs explicit confirmation before S7d.
- **S7c:** implemented, awaiting the phone visual check and acceptance.
  - **Rendering model:** `ProductUiModel` (pure, tested) maps every session state to a screen: none, loading, product, not found, unavailable, offline, server error, invalid response. Retry appears only where it can help: not on "not found".
  - **Product screen:** elevated product card (name, brand · category, theme chip, description, barcode and data-source line such as "ASAP catalog · Open Food Facts" or "… (live lookup)"); "For you" / "Similar products" / "No recommendations" header with an explanatory subtitle; ranked result cards (rank badge, name, brand · category, theme tag) that open the tapped product; ODbL attribution; scroll to top on a new product.
  - **Other:** dark-mode status-bar icon contrast fixed; plural-correct strings.
  - **Verification:** tests 38/38 (+4 `ProductUiModelTest`), lint 0, APK installed. Screenshot pending: the phone was locked.
- **S7c:** accepted 2026-10-06 (“the product page looks POPPING! I accept it”). S7d is approved to build the proposed Analytics + History and review it on the phone.
- **User questions (2026-10-06):**
  - Product pictures: answered, proposed as S7c.1, awaiting approval.
  - Vector DB before the report: recorded as D-041.
  - Larger catalog in the vector DB: recorded as D-041.
- **S7c.1 (pictures):** approved 2026-10-06 (“do the s7c.1, direct pictures”); implemented, awaiting the phone visual check.
  - **Catalog images:** `ml/asap_ml/images.py` extracts the small front-image URLs from the exports into a separate `images.json` (9,744/10,000 = 97.4 %), so the catalog and notebooks are unchanged. Bundle `20261006-1f6d112c` (images included in the version hash); verifier 10/10.
  - **Backend:** `imageUrl` on the product and on result summaries; OFF live lookups map `image_front_small_url`; an HTTPS OFF-family host allow-list; image attribution. Tests 55/55.
  - **Android:** `imageUrl` on the models; the validator rejects disallowed image URLs; `ImageLoader` (OkHttp + 8 MB LRU, no new dependency, stale-view guard, 512 KB cap); a 180 dp product image and 56 dp result thumbnails on white rounded tiles with a placeholder. Tests 38/38, lint 0.
- **S7d:** approved 2026-10-06 (“let's see how it looks, and then see if it needs changing” / “go”); implemented, awaiting the phone review.
  - **Analytics tab** (chart icon, D-039):
    1. "You vs product themes" PCA chart (`ThemeMapView`): 60 bubbles sized by theme, the 8 largest labelled, tap to select and name, history dots, latest-scan ring, ★ you. The exact server "you" is used when available, otherwise the mean of history points, marked as an estimate.
    2. Personalization status (progress to 3 distinct products).
    3. Top 5 themes.
    4. 14-day activity bars (`DailyBarsView`).
    5. Data-source mix.
    - All values come from the pure `AnalyticsModel`, computed on the device from local history.
  - **History tab:** privacy notice, "Clear history" with confirmation, newest-first list with picture, brand, relative time and theme; tap to reopen.
  - **History entries** now also store source and image URL (display only).
  - **Verification:** tests 41/41 (+3 `AnalyticsModelTest`), lint 0 after fixing 4 findings (plurals, no allocation in `onDraw`).
- **S7d review (user):** "everything is pretty cool", but the PCA chart was too crowded.
  - **Fix: focus mode.** Only the user's top themes are drawn as bubbles, the other themes are faint dots, the view zooms to the user's themes, scans and ★, the top 3 themes are labelled with full names, and a "Show all 60 themes" switch keeps the old view. Checked on the phone.
  - **Alternative raised:** t-SNE. Analysed in theory; a notebook evaluation is proposed in TODO.
- **S7d:** accepted 2026-10-06 (“yeah”); the t-SNE/UMAP evaluation moved to post-MVP.
- **S7e (accessibility and phone verification):** complete, awaiting acceptance.
  - **Contrast** (computed WCAG from `colors.xml`): every text pair ≥ 4.5:1. Worst 6.5:1 in light and 5.5:1 in dark; body text 13–17:1.
  - **Automated device audit:** uiautomator dump of all 4 tabs plus a loaded product. Zero clickable elements without a label or under 48 dp; the one flag was a card clipped at the screen edge (false positive).
  - **Screenshots:** dark, light (system night mode toggled and restored) and 200 % font scale (set and restored to 1.0). No clipping or overlap.
  - **Fixed:** Analytics showed a different "recent products" count than the Product screen; it now uses the server's `you.historyUsed`.
  - **Headings and labels:** accessibility headings on every section title; content descriptions on results, history, chart and activity bars.
  - **Not done:** a live TalkBack walkthrough (manual; part of the post-report user testing).
  - **Totals:** Android 41/41, lint 0; backend 55/55.
- **S7e:** accepted 2026-10-06 (“do it”); S8 approved in the same message.
- **S8:** complete. Evidence is in `docs/MVP_VERIFICATION.md`.
  - **Suites:** backend 55/55, Android 41/41, lint 0, bundle 10/10.
  - **Notebooks:** 00–03 reproduce; centroid float noise 1.5e-8.
  - **Phone latency:** catalog median ≈ 56 ms; live lookups 0.36–2.0 s; offline and retry paths work.
  - **Instrumentation:** `AsapTiming` log in `SessionViewModel`.
  - **Finding:** 3 of 4 real scans were unknown, so coverage is the main gap.
  - **The MVP (T-011 S1–S8) is complete.** Next per D-040/D-041: the user's "missing features" discussion, then the CNN/TFLite scanner, the vector DB with a larger catalog, and the new report.
- **Commit rule (user, 2026-10-06):** commit at the end of every subtask before proceeding.
- **Rule:** One explicitly approved subtask at a time; each updates affected docs atomically. Optional expansion/polish only after MVP, report and slides are done.

| Subtask | Scope | Acceptance evidence |
| --- | --- | --- |
| S1 | Design decisions, docs only: offline dataset (Open Food Facts subset candidate), embedding model, vector storage, roles of clustering/PCA/MMR, history/profile method, notebook decomposition and metrics, UI direction. | Each open choice from `CURRENT_REQUIREMENTS.md` with recommendation, alternatives, rationale; notebook-component matrix; updated PlantUML sources/renders; TODO/PLANS/DECISIONS/handoff synchronized; report build if changed. No code, downloads or provider calls. |
| S2 | Data source: bounded T-009/S2 read-only probes (≤26 calls), then select primary API and offline dataset. | Observation rows, selection decision, license notes. |
| S3 | Notebook 01: dataset preparation, embeddings, top-N retrieval quality and latency. | Clean run-all, exported tables/plots, result summary. |
| S4 | Notebook 02: clustering and PCA with plots. | As S3. |
| S5 | Notebook 03: history personalization vs generic baseline; MMR parameter sweep. | As S3. |
| S6 | Backend semantic/clustering/MMR pipeline behind a v2 API contract; notebook parity checks. | Contract, tests, parity evidence. |
| S7 | Android local history and polished Java/XML UI. | Tests, lint, phone screenshots/checks. |
| S8 | End-to-end phone verification; report updated with real results. | Device evidence, rebuilt report. |
| Later | CNN/TFLite scanner replacement with notebook; presentation last. | Per `NOTEBOOK_VALIDATION.md`. |

## T-012 — Post-MVP review follow-ups (D-043)

- **Status:** plan approved 2026-11-29. Every subtask needs separate approval, stops for user review, then commits. Full plan: S0 cleanup → S1 docs/diagrams in final state (+ use cases, deployment) → S2 success criteria → S3 on-device UI tests → S4 manual entry → S5 text search (+ notebook 04) → S6 recommendation explanations → S7 like/dislike (+ notebook 03 extension) → S8 "Add to Open Food Facts". Then the D-040/D-041 order.
- **S0:** approved 2026-11-29 with the user's archive selection (v1 kept). Accepted 2026-11-29 (`PRODUCT_DATA_API_EVALUATION.md` kept tracked, user choice). `docs/ARCHIVE.md` lists the moved items; top-level docs (README, PROJECT_STATUS, SESSION_HANDOFF, hub) were shortened to pointers.
- **S1:** approved and accepted 2026-11-29: 7 final-state diagrams (2 new: use cases, deployment) rendered in English, Serbian and Serbian-presentation variants; `USE_CASES.md` added; `ARCHITECTURE.md`, `DOMAIN_MODEL.md`, `CURRENT_REQUIREMENTS.md` and `diagrams/README.md` rewritten short (old text archived). The scan flow records a view only when a product is opened.
- **S2:** approved 2026-11-29 ("continue to s2"), accepted 2026-11-30: `SUCCESS_CRITERIA.md` (16 criteria, current values from notebooks 00–03 and the S8 phone pass); stale "no measured results" text in `NOTEBOOK_VALIDATION.md` corrected; pointers in hub and PROJECT_STATUS.

## T-013 — Lean vector database and larger catalog (D-041, D-048 item 2)

- **Closed 2026-12-05** (user: "you can commit and close then"): lean scope S1–S4 done. S4 evidence: phone screenshots of both map views on the final build; Android 64 unit + lint + 11 on-device UI tests, backend 71/71 (incl. pgvector), bundle checker 10/10. Widening items stay open in `TODO.md` (second vector DB only after the report).
- **Status:** S1 approved 2026-12-05 ("add it and go ahead with S1"), with **Open Products Facts** (general non-food products) as a fourth source; it is part of the lean scope. Lean first; if it goes fast, widen right after (user, 2026-12-05).
- **Widening candidates (not approved):** catalog up to ~100k; pgvector vs Qdrant and an index-tuning notebook; research further barcode sources, including scraping local Serbian retailers (needs a terms-of-use/robots and image-licence check first).
- **Pool check:** OFF has 1.38 M eligible products, OBF 11.4 k, OPF 2.8 k, so 40 k is feasible with the existing selection code.

- **S1 result (2026-12-05, awaiting user review):** catalog 40,000 (OFF 31,000 / OBF 4,500 / OPF 2,500 / OPrF 2,000; images 95.8 %). Notebooks 00–06 re-run with their rules unchanged, except notebook 02's k range extended to 150 (D-052, user: "some new clusters should be formed"), which chose k = 150 (range edge; seed ARI 0.705). New settings: search α 0.7, gate 0.724; β 0.2, recency half-life 5 (now supported in Java and Python), MMR λ 0.6; w_like 3, γ 0.1. All criteria pass except: text-search category nDCG slightly below TF-IDF (reported) and the Python per-request time (92 ms vs 50 ms; Java timed in S3). Bundle `20261205-ed566a4c`, verifier 10/10 (verifier gained recency), backend 71 tests, 0 failures (2 pgvector tests skipped until reload). Theme labels: 150 drafts in `ml/theme_labels.json` + `ml/theme_labels_review.md` for S2.
- **S1 accepted and committed** (`12a73a0`, user: "you can commit and continue").
- **S3 accepted 2026-12-05** (user tested on the phone: "everything else is cool"): notebook 07 rules pass with K = 100 (overlap 0.994, recall 0.964, p95 2 ms); Java backend personalized p95 24 ms with pgvector vs 37 ms exact; backend 71/71 incl. pgvector tests; D-051. Phone check: Open Products Facts products, books, food, search and ratings work.
- **S4 (new, from the S3 phone check):** the Analytics screen is cluttered with 150 categories; to be planned and approved. Direction the user likes (2026-12-05, "we will see if it suffices"): show only the user's own categories plus the largest few on the map, drop the rest. Plan (approved 2026-12-05, "yes, go ahead with S4"; user also asked for every test suite to run at the end):
  - Cause: the map was tuned for 60 categories; now 150 bubbles (sizes 43–745) overlap in "Show all", and the focused view still scatters 145 faint dots.
  - Default view: bubbles only for the user's categories (top 5) plus the 10 largest; the rest are dropped; labels only for the user's top 3 (cold start: the 5 largest). Bubble radius scaled down for 150 categories.
  - "Show all": all 150 as small uniform dots, labels for the 8 largest, the user's categories highlighted; tapping still selects the nearest category.
  - No backend/contract change (the app does not draw the 3,750 sample points); fix the stale "60" in `V2_CONTRACT.md` and the `ThemeMapView` comment.
  - Verification: app build + unit tests; screenshots of both views via adb; user phone check. Docs: TODO, PLANS, handoff, status if needed.
- **Second vector database: not before the report is finished** (user, 2026-12-05: "it's determined"); pgvector stays.
- **Category-text fix + re-run (user: "Both, in that order", 2026-12-05), accepted 2026-12-06 (user: "definitely keep the fix"; names fine on a sample check) → D-053:**
  - `catalog.py`: a `main_category_en` that is a source/meta name falls back to the most specific taxonomy tag; meta-tag match ignores spaces; `en:non-food-product` added. Same 40,000 products; 336 category texts changed; 0 leaks left.
  - Notebooks 01–07 re-run: k = 150 again but a different partition (1.4 % identical ids); 83 names carried (>= 80 % overlap), 67 re-drafted → `ml/theme_labels_review.md` for review. Changed parameters: half-life 5 → 3, w_like 3 → 5, gamma 0.1 → 0.
  - Rules: retrieval hybrid 0.366 vs 0.354 / 0.339 ✅; explanations ✅; feedback +0.008 CI [0.004, 0.011] ✅; MMR, gate ✅; notebook 07 ✅ (K 100, overlap 0.993); **personalization +0.0023, CI [−0.0002, 0.0048] ❌ (was [0.0002, 0.0052])**.
  - Bundle `20261205-b3438028` (verifier 10/10), pgvector reloaded. Notebook 08 (dataset profile) added. Previous state is in git (bundle `20261205-65f6b0dd`, still on disk).
- **Logged for widening:** 333 products whose category is a source-database name (export data issue).
- **S2 accepted 2026-12-05** (user: "150 is ok, and enough"): 150 names approved as drafted (`ml/theme_labels_review.md`); bundle `20261205-65f6b0dd`, verifier 10/10.

| Subtask | Scope | Acceptance evidence |
| --- | --- | --- |
| S1 | Catalog 10 k → 40 k (quotas OFF 31 000, OBF 4 500, OPF 2 500, Open Products Facts 2 000; same seed and stratified selection; tobacco excluded; OPrF image host allow-listed). Re-run notebooks 00–06 unchanged (rules stay as declared); new bundle; re-export parity fixtures. | Manifest stats; all notebook rules re-evaluated and reported honestly (pass or fail); backend parity tests green on the new bundle; SUCCESS_CRITERIA values updated. |
| S2 | Theme label review with the user (k may change by the notebook 02 rule). | User-approved `theme_labels.json`; bundle rebuilt. |
| S3 | pgvector in Docker (`docker-compose.yml`, `pgvector/pgvector:pg17`); `ml/load_pgvector.py` loads products + e5 vectors from the bundle with an HNSW cosine index. Backend: `VectorIndex` interface, in-memory exact (reference, used by unit tests) and pgvector (JDBC, `asap.vector.store=pgvector`). Hybrid scoring re-scores the union of ANN top-200 and lexical top-200 candidates. Declared rule: ANN top-10 overlap with exact ≥ 0.95 and p95 backend latency < 50 ms. | Rule check on the notebook query sets; integration test against the container; phone smoke test; D-050 decision, ARCHITECTURE/deployment diagram, WORKFLOW commands. |

## T-014 — New Serbian report in LaTeX (D-048 item 3)

- **Status:** structure agreed 2026-12-05; writing starts after T-013 (skeleton may be prepared during the S2 label review). Each subtask needs approval.
- **Form:** follows the course template `AI_MVP dokumentacija.docx` (title block; Izveštaj 1 predlog projekta, 2 definisanje problema, 3 tehnologije i podaci, 4 razvoj MVP, 5 testiranje kod korisnika), in LaTeX (pdflatex, Serbian Latin), with changes where needed.
- **User decisions (2026-12-05):**
  1. There were and will be no MVP presentations: Izveštaj 4 states that instead of listing dates/comments.
  2. **Two versions**, fuller (~15–25 pages, pipeline, formulas, result tables) and compact (~10 pages); the user picks one.
  3. Izveštaj 1 keeps the original proposal wording and the original simplified architecture sketch. No "what changed" notes anywhere (user, 2026-12-05: the project has not diverged from the proposal in principle).
  5. **Version chosen (user, 2026-12-05): the fuller one**, and it should get even longer; details after T-013. The compact build was dropped in S2 (single document `report/mihajlo-madic-2119-is-izvestaj-asap.tex`).
  6. **Chapter structure from the user's handwritten notes (2026-12-05), approved 2026-12-05 ("I agree with your plan … go"); S2 started:**
     - Izveštaj 1: done (short, concise).
     - Izveštaj 2: the problem(s) first; a short but complete solution summary referring to them; target groups and competitive advantages as paragraphs (no lists); a much deeper "Detaljan opis rešenja" explaining every process, HOW and WHY, technologies only named; the CNN described here as part of the solution.
     - Izveštaj 3: each technology introduced in prose with diagrams (own or properly licensed); datasets in depth (the data, how it was obtained, quantities, quality, processing and experiments); the CNN as a technology.
     - Izveštaj 4 (Razvoj): development over time, changed decisions with rationale; no CNN section.
     - Izveštaj 5 (Prezentacija, replaces user testing): demo flows with many screenshots, explained at technical, business and salesperson level.
     - User answers: measured results probably in Izveštaj 3 (decide when writing it); figures from the internet/referenced literature are fine with the source credited, redrawn if ugly but still credited; the compact version is dropped and the single document is `mihajlo-madic-2119-is-izvestaj-asap.tex/pdf` (no puni/kratki naming).
     - Added at the user's request (2026-12-06, approved "yes, do it"): equations in Izveštaj 2 for the hybrid similarity, MMR, the vector-database candidate set, the PCA projection, the personal profile with like weights and the dislike rule, and the text search with its gate; parameters stay symbolic there, values and experiments go to Izveštaj 3. Figures: PCA map from the current bundle (`ml/report_figures.py` → `report/slike/pca-mapa.png`, illustrative user marked as such) and the new artifact-bundle diagram (`docs/diagrams/artifact-bundle.puml`). Bibliography is BibTeX `unsrt` (`report/literatura.bib`).
     - S3 scope (user, 2026-12-06): whole report ≤ 35 pages; classical software (Android, Java, Spring Boot) compressed into one short subsection; AI technologies, pgvector, dataset and experiments get the space; no notebooks/LaTeX/tooling. Page budget agreed: Izveštaj 3 ≈ 9, Izveštaj 4 ≈ 2.5, Izveštaj 5 ≈ 4, literature ≈ 1.5. S3 draft written (≈ 7 pages): technologies, dataset (notebook 08), methodology and a results table (notebooks 01–07); new figures `hnsw`, `e5-vektor`, `podaci`, `eksperimenti` from `ml/report_figures.py` (HNSW redrawn after Malkov & Yashunin, credited); 11 new BibTeX entries.
     - S3 revision (user, 2026-12-06): fixed terms *export*, *online* servisi, "TF-IDF na nivou slogova" (retroactive, also Serbian diagrams); CNN headings highlighted until written; added the attention and mean-pooling equations with a transformer-block figure (after Vaswani et al., credited), the TF-IDF weighting equation with a slogovi example, the spherical k-means objective, the silhouette equation and the k-selection figure. Izveštaj 3 ≈ 8 pages. Next (user): review, then a title-page picture signature of the app.
     - S4 plan (agreed 2026-12-06, to start after compaction): Izveštaj 4 ≈ 2.5 pages of prose, no CNN. Own timeline figure (teal palette, dates from git history); phases: proposal and deterministic slice → data sources (probes, field merge, 10k offline catalog) → first AI components and the decisions measurements changed (hybrid instead of e5 alone, product-type space for clustering, no PCA reduction, multi-interest profile) → features from practice (variant collapse, search gate, faithful explanations, ratings; dislike penalty rejected) → scaling (40k + Open Products Facts, k 60 → 150, recency, pgvector, category fix and its effect on personalization) → closing principles. Numbers only as already in Izveštaj 3. Keep subsection 4.2 "Prezentacije MVP-a" (user: decide after seeing it). Sources: DECISIONS, git log, archived plans/handoffs.
     - S4 draft (2026-12-06, user: "go ahead with S4; maybe include some screenshots"): Izveštaj 4 written per the plan, ≈ 3 pages: timeline figure in TikZ (`report/sadrzaj/slika-razvoj.tex`, title-page teal palette, chevron phases with outcome cards, no dates (user); user found the matplotlib version "cheap"), subsections for the five phases plus "Principi rada", one row of three app screenshots (recommendations, search, map; copies of `docs/screenshots/3–5` as `report/slike/app-*.png`, `subcaption` package added); 4.2 kept. Report 32 pages. Waiting for the user's review; Izveštaj 5 can use the other screenshots (scan, product, analytics).
     - S4 revision (user, 2026-12-07): phase figure without dates ("Faze razvoja sistema"); TikZ figure of the first AI MVP in 4.1.3 (`slika-ai-mvp.tex`, offline band → bundle → server band, amber tags for the decisions experiments changed); 4.1.4 explains the search threshold τ = 0.724 with measured examples (backend, bundle 20261205-b3438028: "tamna čokolada" top-1 0.787 accepted; "xkqzvtrm", "plavi traktor sa krilima" rejected; "šampon za kosu" rejected as an example of the 7.8 % real-query cost); 4.1.6 "Principi izrade" describes the AI development cycle with a TikZ figure (`slika-ciklus.tex`: rule → tuning → test → decision | export → Java + parity → phone → new data). Personalization-result passages (4.1.5 sentence, 3.4.2 paragraph, its table row and the "two results need explanation" sentence) highlighted yellow for the user to revisit (`\upitnohl`, `\upitnoblok`, `\rowcolor`; remove with `\cnnhl` in the final pass). TikZ colours moved to the preamble. Report 33 pages, so Izveštaj 5 + literature must fit in ≈ 2 pages to stay ≤ 35, or something has to shrink.
     - S5 (approved 2026-12-07; user: bibliography excluded from the 35-page limit, use the planned ≈ 4 pages and leave nothing out; add a scanning screen with Google Code Scanner marked for replacement by the CNN; no "no user test" narrative): Izveštaj 5 written, ≈ 2.5 pages: four demo flows (local product, foreign label, name search incl. the no-match answer, personalization and analytics), a row of four portrait phone screenshots (home, Google Code Scanner with a `\cnnhl` caption, product outside the catalog via live lookup, analytics; `report/slike/app-{skeniranje,skener,proizvod,analitika}.png`; scanner and product shots of a Pulmoll can taken 2026-12-07 and approved by the user), one "Upotrebljivost i vrednost aplikacije" section (user dropped the sales level and merged technical + business, 2026-12-07), and "Provera funkcionalnosti" (71 backend tests incl. parity, bundle checksums, 64 Android unit + 11 on-device UI tests, pre-declared experiment rules, phone check; limitations). Report 35 pages incl. ≈ 2 pages of bibliography.
     - S5 revision (user, 2026-12-07): every demo flow has its own screenshot row captioned "Demonstracija toka …" (repetition with Izveštaj 4 accepted): 1 foreign product scanned (Pulmoll, live lookup, recommendations), 2 local product by typed barcode (Plazma, catalog, reasons), 3 product no source knows (Rubin "Medveđa krv" wine → Add to Open Food Facts), 4 name search ("dark chocolate", meaningless "xkqzvtrm"), 5 personalization (reasons, analytics, map). Scanner captions highlighted for the CNN. Screens captured from the phone with the user's approval; all screenshots 540×1120 with 24 px rounded corners. Report 36 pages incl. ≈ 2 pages of bibliography.
  4. Wording (user): italic *pipeline*, never "cevovod"; clusters are "kategorije"; the report is self-contained (no repo paths, decision/task IDs or template references); the title page keeps the GitHub link.
- **Fixed content rules:** one CNN/TFLite section only, as a placeholder (D-048); no user test, stated honestly in Izveštaj 5 with the technical verification and limitations; final diagrams from `docs/diagrams/rendered` (Serbian); faculty logo from `presentation/theme/`.

| Subtask | Scope | Acceptance evidence |
| --- | --- | --- |
| S1 | LaTeX skeleton (shared content files, two top-level documents), title page, Izveštaj 1–3 | Both PDFs build; user review |
| S2 | Izveštaj 4 (decisions, architecture, evaluation of notebooks 01–07, CNN placeholder) and 5 | Both PDFs build; numbers match the notebook summaries; user review |
| S3 | Literature, final pass, user picks the version | Chosen PDF committed as the deliverable |

## T-015 — CNN barcode reader from pretrained BarBeR experts (D-048 item 6)

- **Status:** plan approved by the user (2026-12-07, plan mode). C1–C4 done (D-054); awaiting the user's acceptance of T-015.
- **C3 result (phone, 2026-12-07 21:17–21:21, CNN-only build, no Google fallback):** 18 scan sessions (17 distinct products, one scanned twice), **18/18 confirmed**, all `source=CNN`; 17 by the CNN-crop stage, 1 by the full-frame stage. Time to value: median 0.73 s, 16/18 under 3 s; the two slow ones were 11.2 s (8606108584132, the product that the 2-of-5 confirmer was made for) and 25.7 s (6936805458590, full frame after 216 frames). p95 (nearest rank, n = 18) is therefore the 25.7 s outlier. Per frame (250 logged): model 38 ms, decoders 58 ms median. The user reports that every product tried was read; no wrong value was noticed.
- **Notebook 09b (0d8b1e2), measured, not shipped (user: "only our CNN + decoder"):** same pipeline, more decoders on val (all folds), test once for the rule's choice. Current vote(zxing, ZBar) val 87.36 / wrong 0.60 (reproduced exactly). zxing-cpp denoise and GlobalHistogram change no EAN/UPC result. Upscaled crops 1.5×/2× (E): 89.57 / 0.69, p95 129 ms. OpenCV as 3rd voter + scales (I, chosen on read rate): val 91.49, **test 91.17 % vs 87.29 %, but wrong 1.16 % vs 0.47 %**, p95 168 ms, +34 MB APK (OpenCV Android). Recovered misses come mostly from upscaled crops. The 09b rules lacked a wrong-read limit (our omission). An ML Kit reference mode for C3 was built and then removed at the user's request (C3 measures our reader only).
- **C2 result:**
  - Zharkov fold 1 exported to ONNX (175 KB; matches PyTorch to 1e-6).
  - `android/.../cnn/`: `BarcodeLocalizer` (parity with notebook 09 on 4 real heatmaps), `ReadVote` (vote and confirmer), `CnnBarcodeReader` (ONNX Runtime, zxing-cpp 3.2.1, ZBar), `CnnScannerActivity` (CameraX, overlay box); `MainActivity` falls back to GCS only if the model fails to load, and logs are tagged `ASAP_CNN source=CNN|GCS`.
  - compileSdk 37, minSdk 24, arm64 only.
  - First phone scans (user, 2026-12-07):
    - 11 of 13 sessions confirmed, typically 0.3–2.4 s, at about 8 frames/s (model 51 ms, decoders 69 ms median);
    - one product never read in any frame;
    - one product read twice but never in consecutive frames, so the confirmer became "2 of the last 5 frames, no conflicting value";
    - stray single-frame reads (an ISBN and ghosts) were never confirmed.
  - The user noted "the one big problem is the catalog", to be discussed later.
  - Verification: unit 73/73, lint 0 errors, MainFlowTest 11/11 (run with `adb reverse` removed, because it holds port 8080).
  - Side fix: HTML in live descriptions (backend, c2a3ac5).
  - Export: `Zharkov(path_480_1, 480).net` wrapped to output `[sigmoid(ch0), softmax(ch1:3)[0]]`, `torch.onnx.export(..., opset_version=17, dynamic_axes on H/W, dynamo=False)`. Input is 1×3×H×W BGR in [0, 1], and the output is 1×2×H/4×W/4.
- **C1 result (notebook 09):**
  - Chosen on val: Zharkov at edge 480, min area 30 → full-frame fallback, decoder mode `vote`. Val read 87.4 %.
  - Simplest within 1 point of the best fitting pipeline (Zharkov 640 → YOLO nano 320 → full, 88.2 %, 98 ms). YOLO is not needed on the phone.
  - Test (5 333 images, once): read 87.3 % (fold sd 0.7), wrong 0.47 %, none 12.2 %, mean 66 ms, p95 126 ms on one laptop core.
  - Baselines: full frame zxing 77.2 %; vote 84.7 %.
  - References on the same third of the test images: YOLOv8m 83.9 %, RT-DETR 84.1 %, chosen 88.2 %.
  - Rules: wrong ≤ 0.5 % and above the baseline pass. Read ≥ 95 % fails: the gap is decoding, not localization (RT-DETR finds 99.8 % of barcodes).
  - Deviation: the first run (4 modes) showed ≈ 5 % wrong reads from check-digit-valid ghost values, so `vote` was added, val selection re-run and test run again. This is documented in the notebook (4a).
  - Zharkov's IoU recall is low (38 %) because its mask covers only the bars, not the annotated polygon; decoding is unaffected.
- **Context:** ≈ 5 h remain for the CNN and the final report, so the CNN gets ≈ 3 h with a hard stop. The user downloaded BarBeR (Vezzali et al., ICPR 2024 / EAAI 2025; data and models CC BY-NC-SA 4.0, code AGPL-3.0, none of which is copied) into `data/raw/barber/` and `models/barber/` (both gitignored).
- **User answers (2026-12-07):**
  - real test data: BarBeR, plus ≈ 20 photos of the user's own products;
  - ONNX or the easiest runtime is fine, documented as a change;
  - the CNN reader is the default, and Google Code Scanner (GCS) is a fallback only if the model fails to load; no GCS read may count as a CNN read;
  - decoder voting if a single decoder is weak;
  - "the best approach, even MoE".
- **Approach:** no training from scratch.
  - Experts: BarBeR's fold models (Zharkov segmentation 42 k params; YOLOv8 nano; YOLOv8 medium and RT-DETR as references), each image evaluated only by the fold model that never trained on it.
  - Decoders: zxing-cpp and ZBar on crops, with full-frame decoding as the baseline.
  - Pipelines are cascades with a hard gate (the first stage that reads a check-digit-valid EAN/UPC ends the read) in four decoder modes (zxing, zbar, either, both agree).
  - The pipeline is chosen on val by rules fixed in notebook 09, and test is run once.

| Subtask | Scope | Acceptance evidence |
| --- | --- | --- |
| C1 | `ml/asap_ml/barcode/` (split, experts, decoders, evaluation, combination), notebook 09 | Split identical to BarBeR's script (fold 2, 8 748 images, 0 mismatches); fold-leak assert; nbconvert exit 0; rules and chosen pipeline printed |
| C2 | ONNX export, Android reader (CameraX, ONNX Runtime, zxing-cpp 3.2.1 = Python version), GCS fallback, source tags | Java parity test; unit, lint, assemble; MainFlowTest |
| C3 | Phone measurement, our reader only (no Google comparison, user decision) | Phone log `source=CNN` only; success and time to value (median, p95) |
| C4 | Report `sec:cnn`, table row, screenshots, bibliography; decision and docs | LaTeX build; docs synced |
