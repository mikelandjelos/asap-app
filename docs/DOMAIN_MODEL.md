# Domain model

Diagram: `diagrams/domain-model.puml` (final state). Wire format: `V2_CONTRACT.md`. The T-008 text with full field limits is archived (`ARCHIVE.md`). ⏳ marks parts planned in T-012.

## Facts (source-backed)

- **Product:** `id` (opaque, stable), `barcode`, `name` are required; `brand`, `category`, `description`, `tags` (≤ 32) and `imageUrl` are optional. Missing data stays missing and is never generated.
- **Barcode:** `value` (digits) + `format` (`EAN_13`, `EAN_8`, `UPC_A`, `UPC_E`). Equality uses both. No barcode image is stored.
- **Provenance:** a non-empty list of sources (catalog, Open Facts, UPCitemdb), the source of each field, and the licence attribution (D-037).
- **Normalization:** Unicode NFC, trimmed text, blanks dropped, source language preserved.

## Outcomes (independent)

- **Product resolution:** `KNOWN` (with product), `UNKNOWN` (no source has it), `UNAVAILABLE` (a source failed).
- **Recommendations:** `status` `RESULTS` / `EMPTY` / `UNAVAILABLE` / `NOT_APPLICABLE`.
  - `mode` is `GENERIC_SEMANTIC` (cold start) or `PERSONALIZED_HISTORY` (≥ 3 distinct catalog products).
  - `historyState` is `NOT_USED` / `COLD_START` / `APPLIED`.
  - Also carries the pipeline version and MMR λ.
- **Ranked product:** contiguous one-based rank, a product, its theme, and evidence (raw score, score type, model version). Scores are never shown as percentages. An explanation (scan results only): `BECAUSE_YOU_VIEWED` + related product, `FOR_VARIETY`, `SAME_THEME` or `SIMILAR_TO_QUERY` (D-046), shown under each result card.
- **Request:** a barcode plus optional history, or a text query (search, never personalized).

## Device context (anonymous, on the phone)

- **Interaction:** `id`, `productId`, `kind`, `occurredAt`. Kind is `PRODUCT_VIEWED`, `LIKED` or `DISLIKED` (D-047). Ratings live in a separate on-device file, one per product (newest wins), with the same bounds; the History screen lists views only.
- **History:** newest first, at most 50 events and 90 days, clearable. The newest 20 are sent with each request; the server keeps nothing (D-038).
- **Validation:** the backend rejects malformed, duplicate or out-of-order history rather than reinterpreting it.

## AI-derived artifacts

- Product embeddings, themes (k-means clusters with labels and PCA position), request-scoped history profiles, ranking evidence and explanations.
- **Rule:** AI-derived data never overwrites or masquerades as product facts.
