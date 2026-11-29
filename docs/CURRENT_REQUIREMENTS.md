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

1. T-012 follow-ups (`PLANS.md`).
2. Vector database + larger catalog; re-run notebooks 01–03, re-review theme labels (D-041).
3. CNN/TFLite scanner replacing Google Code Scanner; only scanner parts change, with a notebook plus a phone test (D-024, D-040).
4. New report from scratch, then testing, demo, presentation and deployment (D-040).

Status of each item: `PROJECT_STATUS.md`. Diagrams show the final state: `diagrams/README.md`.

## Process

- One explicitly approved subtask at a time; the user reviews it before the commit (AGENTS.md).
- Implementation, verification and affected docs change together.
- Top-level docs stay short; details go in leaf docs (D-043).
- No new dependency, external service or download without an approved plan.
- App text is English (D-028); the report and presentation are Serbian Latin.
