package rs.ac.ni.elfak.asap.network;

import java.util.List;
import java.util.Map;

/** Moshi shapes of the AI v2 API ({@code docs/V2_CONTRACT.md}). */
public final class V2ApiModels {

    private V2ApiModels() {
    }

    private static final String[] IMAGE_HOSTS = {"https://images.openfoodfacts.org/",
        "https://images.openbeautyfacts.org/", "https://images.openpetfoodfacts.org/", "https://images.openproductsfacts.org/",
        "https://static.openfoodfacts.org/"};

    /** Product images may only be HTTPS URLs on the Open Food Facts family image servers (CC BY-SA). */
    public static boolean isAllowedImage(String url) {
        if (url == null) {
            return false;
        }
        for (String host : IMAGE_HOSTS) {
            if (url.startsWith(host)) {
                return true;
            }
        }
        return false;
    }

    public static final class ScanQueryRequest {
        public I1ApiModels.BarcodeData barcode;
        public List<HistoryEvent> history;

        public ScanQueryRequest(String value, String format, List<HistoryEvent> history) {
            this.barcode = new I1ApiModels.BarcodeData(value, format);
            this.history = history == null || history.isEmpty() ? null : history;
        }
    }

    /** Text search by name (T-012/S5c); not personalized, so no history. */
    public static final class SearchQueryRequest {
        public final String text;

        public SearchQueryRequest(String text) {
            this.text = text;
        }
    }

    public static final class SearchQueryResponse {
        public String query;
        public RecommendationOutcome recommendations;
        public String attribution;
    }

    public static final class HistoryEvent {
        public String id;
        public String productId;
        public String kind;
        public String occurredAt;

        public HistoryEvent() {
        }

        public HistoryEvent(String id, String productId, String occurredAt) {
            this(id, productId, "PRODUCT_VIEWED", occurredAt);
        }

        /** {@code kind}: PRODUCT_VIEWED, LIKED or DISLIKED (T-012/S7c, D-047). */
        public HistoryEvent(String id, String productId, String kind, String occurredAt) {
            this.id = id;
            this.productId = productId;
            this.kind = kind;
            this.occurredAt = occurredAt;
        }
    }

    public static final class ScanQueryResponse {
        public ProductOutcome product;
        public RecommendationOutcome recommendations;
        public You you;
        public String attribution;
    }

    public static final class ProductOutcome {
        public String status;
        public ProductData data;
    }

    public static final class ProductData {
        public String id;
        public I1ApiModels.BarcodeData barcode;
        public String name;
        public String brand;
        public String category;
        public String description;
        public List<String> tags;
        public I1ApiModels.Provenance provenance;
        public Map<String, String> fieldSources;
        public ThemeRef theme;
        public MapPoint mapPosition;
        public String imageUrl;
    }

    public static final class ThemeRef {
        public int id;
        public String label;
    }

    public static final class MapPoint {
        public double x;
        public double y;
    }

    public static final class RecommendationOutcome {
        public String status;
        public String mode;
        public String historyState;
        public String pipelineVersion;
        public Diversification diversification;
        public List<Item> items;
    }

    public static final class Diversification {
        public String method;
        public double lambda;
    }

    public static final class Item {
        public int rank;
        public Summary product;
        public ThemeRef theme;
        public Evidence evidence;
        /** Why it is recommended (D-046); scan results only. */
        public Explanation explanation;
    }

    public static final class Explanation {
        public String kind;
        public ProductRef relatedProduct;
    }

    public static final class ProductRef {
        public String id;
        public String name;
    }

    public static final class Summary {
        public String id;
        public I1ApiModels.BarcodeData barcode;
        public String name;
        public String brand;
        public String category;
        public String imageUrl;
    }

    public static final class Evidence {
        public double score;
        public String scoreType;
        public String modelVersion;
    }

    public static final class You {
        public int historyUsed;
        public MapPoint mapPosition;
    }

    public static final class CatalogMap {
        public String pipelineVersion;
        public String attribution;
        public List<ThemePoint> themes;
        public List<ProductPoint> points;
    }

    public static final class ThemePoint {
        public int id;
        public String label;
        public int size;
        public double x;
        public double y;
    }

    public static final class ProductPoint {
        public String id;
        public int theme;
        public double x;
        public double y;
    }
}
