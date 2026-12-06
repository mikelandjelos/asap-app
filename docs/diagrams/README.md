# Diagrams

Canonical PlantUML sources for ASAP. They show the **planned final state** of the system (D-043): no status tags such as `[planned]`, and undecided choices get neutral names (e.g. "Vector database", "Barcode decoder"). Notes inside a diagram are allowed. What already exists is tracked in `../PROJECT_STATUS.md` and `../USE_CASES.md`, not in the diagrams.

| Source | View |
| --- | --- |
| `component-architecture.puml` | Components of the phone app, backend server, offline ML pipeline and external services |
| `deployment.puml` | Abstract deployment: phone, cloud VM, ML workstation, external services |
| `use-cases.puml` | User-facing use cases (details in `../USE_CASES.md`) |
| `scan-to-recommendation-flow.puml` | Sequence from scan / manual entry / search to displayed recommendations and ratings |
| `recommendation-pipeline.puml` | Backend ranking stages: retrieval, personalization, MMR, explanations |
| `ai-enrichment-flow.puml` | Data lineage: facts vs AI-derived artifacts |
| `domain-model.puml` | Domain classes, ownership and the AI-derivation boundary |
| `artifact-bundle.puml` | Versioned artifact bundle: what it contains, how the offline pipeline produces it, who loads and checks it |

## Rules

- `.puml` files are the source of truth; PNG renders are committed for documents.
- One source per view; English is the default, `-DSERBIAN` gives Serbian Latin labels, and `-DPRESENTATION` hides notes and legends for slides.
- Shared styling lives only in `includes/theme.puml`.
- Regenerate every render when a source or the theme changes.

## Render

From the repository root (headless, so `DISPLAY` is unset):

```sh
env -u DISPLAY plantuml -checkonly docs/diagrams/*.puml
env -u DISPLAY plantuml -charset UTF-8 -tpng -o rendered docs/diagrams/*.puml
env -u DISPLAY plantuml -DSERBIAN -charset UTF-8 -tpng -o rendered/sr docs/diagrams/*.puml
env -u DISPLAY plantuml -DSERBIAN -DPRESENTATION -charset UTF-8 -tpng -o rendered/sr/presentation docs/diagrams/*.puml
```

Tested with PlantUML 1.2020.02, Java 21 and Graphviz 2.43.0.
