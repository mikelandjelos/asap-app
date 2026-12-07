# Project status

Last updated: 2026-11-29. Implemented reality only; details live in the linked documents.

## Phase

The AI MVP (T-011) is complete. T-012 (post-MVP follow-ups: manual entry, search, explanations, like/dislike, OFF link) is complete. Next: lean vector database + larger catalog, then the report (D-048).

## What exists

- **Android app** (Java/XML, Material 3): scan (own CNN reader on the phone, D-054, with Google Code Scanner only as fallback; typed barcode or name search), product, recommendations with a reason and 👍/👎 each, analytics, history; unknown products invite adding them to Open Food Facts; 73 unit tests, 11 on-device UI tests, lint 0 errors. → `DECISIONS.md` D-038/D-039/D-042
- **Backend** (Spring Boot): `/api/v2` AI pipeline, search by name and live product sources; `/api/v1` deterministic fixture kept; 71 tests (2 need the pgvector container). → `V2_CONTRACT.md`, `I1_CONTRACT.md`
- **Vector database:** PostgreSQL + pgvector (HNSW) in Docker as an optional first retrieval stage (`asap.vector.store=pgvector`, K = 100). → D-051
- **Catalog:** 40,000 products from the Open Food/Beauty/Pet Food/Products Facts exports; 150 themes (T-013/S1). → D-029, D-050, `data/catalog_manifest.json`
- **AI components:** hybrid retrieval, k-means themes, multi-interest personalization, MMR, PCA map (readable with 150 themes: the user's and the 10 largest as bubbles, "Show all" as dots; T-013/S4). → `AI_MVP_DESIGN.md`, D-030–D-036
- **Notebooks** 00–08 (04: text search; 05: explanations; 06: like/dislike; 07: vector database; 08: dataset profile), executed and reproducible; runtime bundle `20261205-b3438028` (40k catalog with real product types as categories, k = 150, D-053). → `NOTEBOOK_VALIDATION.md`
- **End-to-end phone verification.** → `MVP_VERIFICATION.md`
- **Success criteria** with current values. → `SUCCESS_CRITERIA.md`
- **Overview of what remains.** → `SNAPSHOT_2026-11-29.md`

## Not yet

CNN reader measurement on the phone and its report section (T-015/C3–C4), vector database and bigger catalog, T-012 features, deployment, user testing, report and presentation. → `TODO.md`

## Environment

Ubuntu 24.04, OpenJDK 21, Android SDK at `/home/mih/Android/Sdk`, Python 3.13 `.venv`; Samsung SM-A566B (Android 16) over USB, no emulator. → `WORKFLOW.md`
