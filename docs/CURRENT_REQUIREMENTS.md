# Current requirements

Updated 2026-11-29. User directions D-024/D-025, D-040/D-041 and D-043 apply; earlier scope exclusions do not. Scope approval is not permission to implement an unapproved subtask.

## Required outcome

- EAN/UPC scanning, product metadata, semantic embeddings and similarity retrieval.
- History personalization with a real effect on ranking and an explicit cold start.
- Clustering, PCA and MMR as working components.
- A polished Java/XML UI: readable, accessible, every loading/empty/error state, usable on the phone.
- Reproducible notebook evidence for **every** AI/statistical component (`NOTEBOOK_VALIDATION.md`), with real results for the report.
- T-012 features: manual entry, text search, recommendation explanations, like/dislike, "Add to Open Food Facts" (`USE_CASES.md`).

## Delivery order

Revised by D-048 (2026-12-05):

1. Finish T-012: S7b, S7c, S8 (`PLANS.md`).
2. Vector database + larger catalog; re-run the notebooks, re-review theme labels (D-041).
3. New Serbian report from scratch. The CNN scanner gets one dedicated section, left as a placeholder until item 6.
4. Presentation and demo.
5. Deployment (lowest priority of the required items).
6. CNN/TFLite scanner only if time remains (D-024, D-040); then fill its report section.

No user test (D-048).

Status of each item: `PROJECT_STATUS.md`. Diagrams show the final state: `diagrams/README.md`.

## Process

- One explicitly approved subtask at a time; the user reviews it before the commit (AGENTS.md).
- Implementation, verification and affected docs change together.
- Top-level docs stay short; details go in leaf docs (D-043).
- No new dependency, external service or download without an approved plan.
- App text is English (D-028); the report and presentation are Serbian Latin.
