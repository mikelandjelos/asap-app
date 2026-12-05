# Architecture

The target architecture is drawn in `diagrams/` (final state, `diagrams/README.md`): components, deployment, use cases, the query flow, the recommendation pipeline, data lineage and the domain model. This page lists only the rules those diagrams rely on and the open choices.

## Topology

- **Android app** (Java/XML) owns the UI, barcode reading and the bounded local history (views + ratings). It sends the newest events with each request; the server keeps no user data.
- **Backend** is one Spring Boot modular monolith: API, product source router, recommendation pipeline (`V2_CONTRACT.md`).
- **Offline ML pipeline** (`ml/`, `notebooks/`) builds the versioned runtime bundle (D-034); `ml/load_pgvector.py` loads its vectors into the vector database.
- **Vector database** (PostgreSQL + pgvector, HNSW, Docker) is the first retrieval stage: it returns nearest-neighbour candidates, which the backend reranks exactly with the hybrid score, personalization and MMR (D-051). The in-memory exact search remains the reference and the default.
- **External services:** Open Facts APIs and UPCitemdb for lookups (D-037); Open Facts image servers, loaded directly by the phone (D-042).

## Rules

- Product and recommendation outcomes fail independently: a known product stays visible when recommendations are empty or unavailable.
- `UNKNOWN` (no source has it) is distinct from `UNAVAILABLE` (a source failed); neither invents data.
- AI-derived artifacts (vectors, themes, profiles, scores, explanations) never overwrite product facts; every fact carries its source (`DOMAIN_MODEL.md`).
- Barcode values, history and external metadata are untrusted input and are validated or normalized at the boundary.
- History is anonymous and stays on the phone (50 items / 90 days, clearable); there are no accounts.

## Open choices

- CNN scanner dataset and model, and the decoder: classic (e.g. ZXing) or learned end to end (D-024).
- Hosting provider, HTTPS setup and release configuration.
- Drift monitoring and the refit trigger (`POST_MVP_ARCHITECTURE.md`).
