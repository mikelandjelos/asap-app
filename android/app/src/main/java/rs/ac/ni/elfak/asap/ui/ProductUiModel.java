package rs.ac.ni.elfak.asap.ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import rs.ac.ni.elfak.asap.ScanSession;
import rs.ac.ni.elfak.asap.network.I1ApiModels;
import rs.ac.ni.elfak.asap.network.ScanQueryClient;
import rs.ac.ni.elfak.asap.network.V2ApiModels;

/** Pure mapping from a {@link ScanSession.State} to what the Product screen shows (unit-tested, no Android types). */
public final class ProductUiModel {

    public enum Screen {
        NONE, LOADING, PRODUCT, NOT_FOUND, UNAVAILABLE, OFFLINE, SERVER_ERROR, INVALID_RESPONSE,
        /** Text search (T-012/S5c): ranked catalog products, or no close matches. */
        SEARCH_RESULTS, SEARCH_EMPTY
    }

    public enum ResultsKind { PERSONAL, SIMILAR, EMPTY }

    /** The reason line under a result (D-046); null on search results. */
    public enum Reason { BECAUSE_YOU_VIEWED, FOR_VARIETY, SAME_THEME, SIMILAR_TO_QUERY }

    public static final class Row {
        public final int rank;
        public final String title;
        public final String subtitle;
        public final String theme;
        public final String barcodeValue;
        public final String barcodeFormat;
        public final String imageUrl;
        public final Reason reason;
        /** The viewed product's name for BECAUSE_YOU_VIEWED. */
        public final String reasonProduct;
        /** Catalog product id, for rating it. */
        public final String productId;

        Row(int rank, String title, String subtitle, String theme, String barcodeValue, String barcodeFormat,
                String imageUrl, Reason reason, String reasonProduct, String productId) {
            this.productId = productId;
            this.reason = reason;
            this.reasonProduct = reasonProduct;
            this.rank = rank;
            this.title = title;
            this.subtitle = subtitle;
            this.theme = theme;
            this.barcodeValue = barcodeValue;
            this.barcodeFormat = barcodeFormat;
            this.imageUrl = imageUrl;
        }
    }

    public final Screen screen;
    public final String barcode;
    public final boolean retry;
    public final Integer httpStatus;
    public final String name;
    public final String details;
    public final String description;
    public final String theme;
    public final String source;
    public final ResultsKind resultsKind;
    public final int historyUsed;
    public final List<Row> rows;
    public final String attribution;
    public final String imageUrl;
    /** The search text for search screens and search loading/failure; null for barcode screens. */
    public final String query;
    /** The shown product's id (PRODUCT screen), for rating it. */
    public final String productId;

    private ProductUiModel(Screen screen, String barcode, boolean retry, Integer httpStatus, String name, String details,
            String description, String theme, String source, ResultsKind resultsKind, int historyUsed, List<Row> rows,
            String attribution, String imageUrl) {
        this(screen, barcode, retry, httpStatus, name, details, description, theme, source, resultsKind, historyUsed, rows,
                attribution, imageUrl, null, null);
    }

    private ProductUiModel(Screen screen, String barcode, boolean retry, Integer httpStatus, String name, String details,
            String description, String theme, String source, ResultsKind resultsKind, int historyUsed, List<Row> rows,
            String attribution, String imageUrl, String query, String productId) {
        this.query = query;
        this.productId = productId;
        this.screen = screen;
        this.barcode = barcode;
        this.retry = retry;
        this.httpStatus = httpStatus;
        this.name = name;
        this.details = details;
        this.description = description;
        this.theme = theme;
        this.source = source;
        this.resultsKind = resultsKind;
        this.historyUsed = historyUsed;
        this.rows = rows;
        this.attribution = attribution;
        this.imageUrl = imageUrl;
    }

    private static ProductUiModel simple(Screen screen, String barcode, boolean retry, Integer status) {
        return new ProductUiModel(screen, barcode, retry, status, null, null, null, null, null, null, 0,
                Collections.<Row>emptyList(), null, null);
    }

    public static ProductUiModel from(ScanSession.State state) {
        if (state.query != null) {
            return fromSearch(state);
        }
        switch (state.phase) {
            case LOADING:
                return simple(Screen.LOADING, state.barcode, false, null);
            case FAILED:
                return failure(state.barcode, state.failure);
            case LOADED:
                return loaded(state.barcode, state.response);
            default:
                return simple(Screen.NONE, null, false, null);
        }
    }

    private static ProductUiModel fromSearch(ScanSession.State state) {
        String q = state.query.trim().replaceAll("\\s+", " ");
        switch (state.phase) {
            case LOADING:
                return searchState(Screen.LOADING, q, false, null);
            case FAILED:
                ProductUiModel f = failure(null, state.failure);
                return searchState(f.screen, q, f.retry, f.httpStatus);
            default:
                V2ApiModels.SearchQueryResponse r = state.search;
                List<Row> rows = rows(r.recommendations);
                if (rows.isEmpty()) {
                    return searchState(Screen.SEARCH_EMPTY, r.query, false, null);
                }
                return new ProductUiModel(Screen.SEARCH_RESULTS, null, false, null, null, null, null, null, null,
                        ResultsKind.SIMILAR, 0, Collections.unmodifiableList(rows), r.attribution, null, r.query, null);
        }
    }

    private static ProductUiModel searchState(Screen screen, String query, boolean retry, Integer status) {
        return new ProductUiModel(screen, null, retry, status, null, null, null, null, null, null, 0,
                Collections.<Row>emptyList(), null, null, query, null);
    }

    private static List<Row> rows(V2ApiModels.RecommendationOutcome rec) {
        List<Row> rows = new ArrayList<>();
        if (rec.items != null) {
            for (V2ApiModels.Item item : rec.items) {
                V2ApiModels.Summary s = item.product;
                V2ApiModels.Explanation e = item.explanation;
                rows.add(new Row(item.rank, s.name, join(s.brand, s.category), item.theme.label,
                        s.barcode == null ? null : s.barcode.value, s.barcode == null ? null : s.barcode.format, s.imageUrl,
                        e == null ? null : Reason.valueOf(e.kind), e == null || e.relatedProduct == null ? null : e.relatedProduct.name,
                        s.id));
            }
        }
        return rows;
    }

    private static ProductUiModel failure(String barcode, ScanQueryClient.Failure failure) {
        switch (failure.kind()) {
            case TRANSPORT:
                return simple(Screen.OFFLINE, barcode, true, null);
            case HTTP:
                return simple(Screen.SERVER_ERROR, barcode, true, failure.httpStatus());
            default:
                return simple(Screen.INVALID_RESPONSE, barcode, true, null);
        }
    }

    private static ProductUiModel loaded(String barcode, V2ApiModels.ScanQueryResponse r) {
        if ("UNKNOWN".equals(r.product.status)) {
            return simple(Screen.NOT_FOUND, barcode, false, null);
        }
        if ("UNAVAILABLE".equals(r.product.status)) {
            return simple(Screen.UNAVAILABLE, barcode, true, null);
        }
        V2ApiModels.ProductData p = r.product.data;
        List<Row> rows = rows(r.recommendations);
        ResultsKind kind = rows.isEmpty() ? ResultsKind.EMPTY
                : "PERSONALIZED_HISTORY".equals(r.recommendations.mode) ? ResultsKind.PERSONAL : ResultsKind.SIMILAR;
        return new ProductUiModel(Screen.PRODUCT, barcode, false, null, p.name, join(p.brand, p.category), p.description,
                p.theme.label, sourceLabel(p.provenance), kind, r.you == null ? 0 : r.you.historyUsed,
                Collections.unmodifiableList(rows), r.attribution, p.imageUrl, null, p.id);
    }

    /** Human-readable data origin: catalog vs live provider(s). */
    static String sourceLabel(I1ApiModels.Provenance provenance) {
        List<String> names = new ArrayList<>();
        for (String part : provenance.source.split("\\+")) {
            names.add(providerName(part));
        }
        String joined = joinAll(" + ", names);
        return "EXTERNAL_PROVIDER".equals(provenance.type) ? joined + " (live lookup)" : "ASAP catalog · " + joined;
    }

    private static String providerName(String id) {
        switch (id) {
            case "open_food_facts":
                return "Open Food Facts";
            case "open_beauty_facts":
                return "Open Beauty Facts";
            case "open_pet_food_facts":
                return "Open Pet Food Facts";
            case "open_products_facts":
                return "Open Products Facts";
            case "upcitemdb":
                return "UPCitemdb";
            default:
                return id;
        }
    }

    private static String join(String a, String b) {
        boolean hasA = a != null && !a.trim().isEmpty();
        boolean hasB = b != null && !b.trim().isEmpty();
        if (hasA && hasB) {
            return a + " · " + b;
        }
        return hasA ? a : hasB ? b : null;
    }

    private static String joinAll(String sep, List<String> parts) {
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (sb.length() > 0) {
                sb.append(sep);
            }
            sb.append(p);
        }
        return sb.toString();
    }
}
