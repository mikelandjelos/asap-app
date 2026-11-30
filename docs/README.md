# ASAP documentation hub

This directory contains the operational documentation needed to continue the project across independent work sessions.

| Document | Purpose |
| --- | --- |
| [`CURRENT_REQUIREMENTS.md`](CURRENT_REQUIREMENTS.md) | Authoritative D-024/D-025 mandatory scope, delivery order and approval boundaries |
| [`NOTEBOOK_VALIDATION.md`](NOTEBOOK_VALIDATION.md) | Required reproducible evidence for every AI/statistical component and report results |
| [`PROJECT_STATUS.md`](PROJECT_STATUS.md) | Current, evidence-based repository state |
| [`SNAPSHOT_2026-11-29.md`](SNAPSHOT_2026-11-29.md) | Dated summary of what exists and what remains, after the post-MVP review |
| [`WORKFLOW.md`](WORKFLOW.md) | Session workflow, definition of done, and build commands |
| [`PLANS.md`](PLANS.md) | Proposed/approved task plans and subtask approval state |
| [`DECISIONS.md`](DECISIONS.md) | Lightweight decision log |
| [`ARCHITECTURE.md`](ARCHITECTURE.md) | Architecture rules and open choices; the views are in `diagrams/` |
| [`USE_CASES.md`](USE_CASES.md) | Use cases with their implementation status |
| [`I1_CONTRACT.md`](I1_CONTRACT.md) | Accepted T-007/S2 HTTP/JSON contract, fixture scenarios, and acceptance cases |
| [`DOMAIN_MODEL.md`](DOMAIN_MODEL.md) | Products, outcomes, device history and AI-derived artifacts |
| [`PRODUCT_DATA_API_EVALUATION.md`](PRODUCT_DATA_API_EVALUATION.md) | T-009 provider research and the probe protocol behind notebook 00 |
| [`SUCCESS_CRITERIA.md`](SUCCESS_CRITERIA.md) | Measurable targets per component and the user test, with current values |
| [`MVP_VERIFICATION.md`](MVP_VERIFICATION.md) | S8 end-to-end verification: suites, notebook reproducibility, phone latency and outcomes |
| [`POST_MVP_ARCHITECTURE.md`](POST_MVP_ARCHITECTURE.md) | Post-MVP vision: scraper adapters, consolidator, drift/refit pipeline (not scheduled) |
| [`V2_CONTRACT.md`](V2_CONTRACT.md) | Implemented AI v2 scan-query and catalog-map HTTP contract |
| [`AI_MVP_DESIGN.md`](AI_MVP_DESIGN.md) | T-011/S1 proposed AI MVP design: source router, dataset, embeddings, clustering, PCA, personalization, MMR, notebooks, UI |
| [`diagrams/README.md`](diagrams/README.md) | Final-state PlantUML diagrams and how to render them |
| [`SESSION_HANDOFF.md`](SESSION_HANDOFF.md) | Latest handoff for the next session |
| [`ARCHIVE.md`](ARCHIVE.md) | Material moved to the local `.archive/` and how to restore it |

Repository-level agent behavior is defined in [`../AGENTS.md`](../AGENTS.md). Product milestones live in [`../TODO.md`](../TODO.md). The formal deliverables are a Serbian LaTeX report and Beamer presentation, written at the end (D-040).

## Maintenance rule

Documentation changes are part of implementation, not a later cleanup task. Implementation, verification, and affected documentation form one atomic subtask. Update the relevant files in the same change that alters code, architecture, technology choices, data sources, results, or priorities. If documented state is stale, reconcile it before starting new implementation.
