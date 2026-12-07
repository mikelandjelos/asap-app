# AI/statistical notebook verification contract

Status: Required by D-025 (2026-10-06). Executed so far: `00_source_probes` (T-011/S2, provider statistics) and `01_data_embeddings_retrieval` (T-011/S3: dataset, embedding, TF-IDF, hybrid retrieval, ONNX parity, latency). `02_clustering_pca` (T-011/S4: representation comparison, k sweep, stability, HDBSCAN comparator, themes, PCA variance/reduction/map). `03_personalization_mmr` (T-011/S5: profiles, β/H tuning, test vs generic with CIs, cold start, MMR λ sweep, edge cases, runtime). `04_text_search` (T-012/S5a: typed-query search α, "no results" gate, MMR on search, Java parity fixture). `05_explanations` (T-012/S6a: reason shares and faithfulness of the named product, Java parity fixture). `06_feedback` (T-012/S7a: like weight and dislike penalty sweep, test vs no feedback, Java parity fixture). `07_vector_database` (T-013/S3: pgvector candidate count, HNSW recall, query latency vs the exact pipeline). Notebooks 00–06 were re-run on the 40k catalog in T-013/S1, and 01–07 again after the category fix (D-053). `08_dataset_profile` describes the catalog (sources, completeness, label languages, category sizes, freshness); it is descriptive and chooses nothing. All MVP AI/statistical components have notebook evidence. `09_cnn_scanner` (T-015/C1) selects the barcode reader from pretrained BarBeR localizers and two decoders on held-out folds (val selection, test once; the documented `vote` mode was added after the first run); `09b_decoders` (T-015) measures extra decoders and settings for that reader (OpenCV as a third voter, zxing-cpp denoise/binarizer, upscaled crops); its rule-chosen combination is not shipped because it misses the 0.5 % wrong-read target, and no model/algorithm selected by this document.

Every AI/statistical component must have reproducible notebook evidence before its performance is described as verified in the report. Cover existing candidate ideas and any component added later. A component may share a notebook with related stages if its tests and results are separately identifiable.

## Evidence matrix

Minimum evidence per component. Targets and current values: `SUCCESS_CRITERIA.md`.

| Component | Minimum experiment questions and evidence to plan |
| --- | --- |
| CNN detector and TFLite export | Dataset source/license, annotations and leakage-safe train/validation/test split; held-out detection precision/recall and suitable localization metric; difficult EAN/UPC cases; training versus exported-model agreement, model size and inference latency. |
| Decoder / end-to-end scanner | Exact barcode value and format correctness, decode success/failure rate, invalid/check-digit cases; isolate localization and decoding errors; phone timing separately from notebook timing. |
| Embedding model | Model/version, text preparation and missing-field handling, dimensions/finite vectors, labelled retrieval examples and baseline, retrieval quality and embedding time. |
| Similarity retrieval/ranking | Known-answer tests, top-N relevance against judgements, exclusions/ties/empty cases and query latency with corpus size. |
| Clustering | Chosen representation and rationale, cluster count/parameters, a suitable quality/stability assessment, visual/qualitative checks, degenerate cases and runtime. Do not infer semantic truth from a single internal score. |
| Personalization / history aggregation | Generic versus personalized baseline, cold-start cases, controlled histories that change ranking, quality where relevance judgements exist, privacy-safe/synthetic history provenance and runtime. |
| PCA | Scaling/centering choices, explained variance versus dimensions, reconstruction or task-preservation checks, projection plots and runtime. A plot alone is not a quality benchmark. |
| MMR | Relevance-only baseline versus diversified ranking, parameter sweep, relevance/diversity trade-off, duplicate/short-list/edge cases and runtime. |
| Any additional AI/statistical stage | Register its purpose, inputs/outputs, baseline, correctness/quality checks, timing and limitations before claiming completion. |

## Reproducibility and report linkage

- Future notebooks belong in `notebooks/`; create actual experiments only in approved implementation work, not empty files presented as completed experiments.
- Record environment/package versions, seeds, dataset version/checksum and lawful acquisition steps, split construction, configuration, hardware, sample sizes and run date. Separate training/tuning data from evaluation; fit preprocessing on the proper training split.
- Clean-kernel run-all must succeed. Preserve meaningful outputs plus portable tables/plots and a machine-readable result summary where appropriate. Do not commit secrets, private histories or unlicensed datasets.
- Distinguish correctness, quality, runtime and resource use. Give units, repetition count and cold/warm conditions; report uncertainty/limitations where warranted. Never equate desktop timing to phone timing.
- Map every report figure/table/claim to notebook path, component, configuration, dataset and run. Record unsuccessful runs and limitations; no invented measurements or user feedback.
- Production implementations must match the tested method/configuration, with parity checks where notebook and runtime languages differ. Automated API tests and device tests remain required alongside notebooks.
- New notebooks and changed thresholds require an approved plan. Measured results for notebooks 00–07 are summarized in `SUCCESS_CRITERIA.md`.
