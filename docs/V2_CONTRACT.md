# V2 HTTP contract — AI scan query and catalog map

Status: implemented in T-011/S6c (2026-10-06), awaiting acceptance. Frozen v1 (`I1_CONTRACT.md`) is unchanged.

Registration: the v2 endpoints exist only when the backend runs with `asap.bundle.dir`. Without it, they return 404 problem responses. The value is a runtime bundle directory (D-034), or a bundle root containing `CURRENT`.

Errors: RFC 9457 `application/problem+json` with `errors[{field, code}]`, as in v1. The request body limit is 16 KiB (413 `BODY_TOO_LARGE`).

## `POST /api/v2/scan-queries`

### Request

```json
{
  "barcode": {"value": "3560070737048", "format": "EAN_13"},
  "history": [
    {"id": "e2", "productId": "off:5900259128591", "kind": "PRODUCT_VIEWED", "occurredAt": "2026-10-06T12:00:00Z"},
    {"id": "e1", "productId": "off:8000500310427", "kind": "PRODUCT_VIEWED", "occurredAt": "2026-10-06T11:58:00Z"}
  ]
}
```

- `barcode`: same validation rules and error codes as v1.
- `history`: optional, at most 50 events, newest first: descending `occurredAt`, ties broken by ascending `id`.
  - Error codes: `HISTORY_TOO_LONG`, `INVALID_EVENT_ID`, `DUPLICATE_EVENT_ID`, `INVALID_PRODUCT_ID`, `UNSUPPORTED_KIND` (allowed: `PRODUCT_VIEWED`, `LIKED`, `DISLIKED`), `INVALID_TIMESTAMP` (ISO-8601 instant), `OUT_OF_ORDER`, and `UNKNOWN_FIELD`. Malformed context is rejected, never reordered.
  - Product IDs missing from the catalog are ignored. The newest 20 catalogued views are used, plus the newest rating of up to 20 rated products (T-012/S7b, D-047).
  - A like joins the profile with weight `params.feedback.w_like` and counts toward the 3-product threshold; a dislike does not count, and rated products are never recommended. `you.historyUsed` counts views + likes.
  - The backend stores nothing.

### Response (200)

- `product.status`:
  - `KNOWN`: `data` holds the normalized product with `provenance`, `theme {id, label}` (type cluster, D-031) and `mapPosition {x, y}` (PCA(2), D-033).
  - Products outside the catalog are resolved by the router (S6d, D-037): Open Food Facts v3 then UPCitemdb, field-level merge.
    - `KNOWN` external products get `id: "gtin:<value>"`, `provenance {type: EXTERNAL_PROVIDER, source: "open_food_facts[+upcitemdb]"}`, `fieldSources {field: source}`, a theme and a map position (from their type text), and recommendations. If UPCitemdb contributed, `attribution` adds a UPCitemdb notice.
  - `UNKNOWN`: every reachable source reports not found, or the code is a restricted in-store code (never sent out).
  - `UNAVAILABLE`: nothing was found and at least one source failed (transport, 5xx/HTML, rate limit, local quota/spacing, open circuit). The product is not declared unknown.
- `recommendations`:
  - `status`: `RESULTS`, `EMPTY` or `NOT_APPLICABLE`. `NOT_APPLICABLE` is returned when the product is unknown; it has no `mode` and `historyState` is `NOT_USED`.
  - `mode`: `GENERIC_SEMANTIC` (`historyState: COLD_START`; fewer than 3 distinct catalogued products in history) or `PERSONALIZED_HISTORY` (`APPLIED`).
  - `pipelineVersion` is the bundle version. `diversification` is `{method: "MMR", lambda}`.
  - `items` holds up to 10 results; the query and history products are never included, and neither are variants sharing the query's or another result's normalized name + brand (S6c.1). Each item has:
    - `rank` (1-based);
    - `product {id, barcode, name, brand, category}` and `theme`;
    - `evidence {score, scoreType, modelVersion}`, where `scoreType` is `HYBRID_RELEVANCE` or `PERSONALIZED_HYBRID_RELEVANCE`. The score is raw, comparable only within one response, and is not a percentage (DOMAIN_MODEL rule);
    - `explanation {kind, relatedProduct?}` (T-012/S6, D-046): `BECAUSE_YOU_VIEWED` with `relatedProduct {id, name}` (a viewed catalog product), `FOR_VARIETY`, `SAME_THEME` or `SIMILAR_TO_QUERY`. Always present on scan results, never on search results.
- `imageUrl` (optional) on `product.data` and on each item's `product`: a small front image, served only from HTTPS Open Food Facts-family image servers. Catalog images come from the exports (97.4 % of the catalog); live lookups use OFF's `image_front_small_url`. UPCitemdb images are never used (third-party rights). When any image is present, `attribution` adds "Images: Open Food Facts contributors (CC BY-SA)." Clients load images directly from those servers (S7c.1).
- `you`: present when history contains catalogued products. `{historyUsed, mapPosition}` is the user's type-space centroid for the "you vs themes" map.
- `attribution`: the ODbL notice. Clients must display it.

**Router configuration:**
- `asap.sources.enabled` (default `true`);
- `asap.sources.off.base-url` and `asap.sources.upcitemdb.base-url`;
- `asap.sources.upcitemdb.daily-quota` (default 90, below the provider's 100);
- `asap.sources.upcitemdb.burst` (default 5 lookups per rolling minute, below the provider's documented 6/min; replaced the original 11 s fixed spacing, which made quick consecutive scans `UNAVAILABLE`);
- `asap.sources.user-agent`.

Timeouts: `asap.sources.per-source-timeout` (default 8 s) and `asap.sources.total-budget` (default 12 s), with a 4 s connect timeout.
- The first 1.5 s / 3 s limits turned every UPCitemdb-dependent scan into `UNAVAILABLE`: the provider's latency varies from about 0.8 s to more than 4 s.
- Each source lookup is logged as `source=… barcode=… outcome=… ms=…`. OFF results are cached (found 24 h, not found 1 h); UPCitemdb results are never cached. A source's circuit opens for 60 s after 3 consecutive failures.

## `POST /api/v2/search-queries`

Text search by product name (T-012/S5b, D-045). Not personalized: the request has no history.

- **Request:** `{"text": "olive oil"}`. The text is normalized (Unicode NFC, trimmed, inner whitespace collapsed) and must then have 2–100 characters.
  - Errors (`400`, field `text`): `REQUIRED` (missing or blank), `TOO_SHORT`, `TOO_LONG`; any other field, including `history`, is `UNKNOWN_FIELD`.
- **Response (200):** `{query, recommendations, attribution}`.
  - `query`: the normalized text.
  - `recommendations`: the same shape as for a scan, with `mode: GENERIC_SEMANTIC`, `historyState: NOT_USED`, `diversification {MMR, lambda}` and items with `evidence.scoreType: SEARCH_HYBRID_RELEVANCE`.
  - `status: RESULTS` (10 items) or `EMPTY` when the best hybrid score is below the gate (no close matches). `EMPTY` is not an error.
- **Ranking:** hybrid score with the search α, gate on the top-1 score, one item per name + brand variant, MMR. The settings come from `manifest.json` → `params.search` (notebook 04).

## `GET /api/v2/catalog-map`

`{pipelineVersion, attribution, themes[{id, label, size, x, y}], points[{id, theme, x, y}]}`: the k theme centroids (150 since T-013) and a sample of 25 products per theme (3,750) in PCA(2) coordinates.

## Verification

`SearchParityTest` reproduces notebook 04's gate decisions, top 10 and scores for 20 fixture queries. `V2ControllerTest` (14 HTTP tests, with a scripted fetcher and no network) covers:
- generic results;
- personalized results with the "you" map position;
- cold start with repeats;
- an unknown product;
- every history error class plus an unknown field;
- barcode rules;
- the catalog map;
- v1 coexistence;
- router resolution of an external product, and unavailable providers;
- search results, an empty search, invalid search text, and rejected history on search;
- explanation kinds on cold-start and personalized results, and none on search. `ExplanationParityTest` reproduces notebook 05's reasons for 40 cases.

`SourcesTest` (6) covers UPC-E expansion, restricted codes, OFF/UPCitemdb mapping and failure classes, quota/spacing, early stop, caching, field merge with provenance, and the circuit breaker.

Live check (2026-10-06): Braun via UPCitemdb in 1.16 s (OFF miss first), Nutella via OFF in 0.17 s (0.07 s cached), Mlinci via OFF in 0.24 s (sparse: no category), Coke UPC-E via OFF in 0.13 s.

`RankingParityTest` matches the Python fixtures for users, MMR, clusters and map positions. Packaged-JAR smoke test: 5.4 s startup and about 9 ms per request over HTTP on the desktop.
