package rs.ac.ni.elfak.asap.backend.api.v2;

import jakarta.validation.Valid;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rs.ac.ni.elfak.asap.backend.ai.BundleModel.CatalogEntry;
import rs.ac.ni.elfak.asap.backend.ai.BundleModel.Theme;
import rs.ac.ni.elfak.asap.backend.ai.OnnxTextEncoder;
import rs.ac.ni.elfak.asap.backend.ai.PersonalRanker;
import rs.ac.ni.elfak.asap.backend.ai.ProductText;
import rs.ac.ni.elfak.asap.backend.ai.RecommendationEngine;
import rs.ac.ni.elfak.asap.backend.api.ApiContract.BarcodeData;
import rs.ac.ni.elfak.asap.backend.api.ApiContract.FieldError;
import rs.ac.ni.elfak.asap.backend.api.InvalidRequestException;
import rs.ac.ni.elfak.asap.backend.api.ApiContract.Provenance;
import rs.ac.ni.elfak.asap.backend.api.v2.V2Contract.CatalogMapResponse;
import rs.ac.ni.elfak.asap.backend.api.v2.V2Contract.Diversification;
import rs.ac.ni.elfak.asap.backend.api.v2.V2Contract.Evidence;
import rs.ac.ni.elfak.asap.backend.api.v2.V2Contract.ExplanationData;
import rs.ac.ni.elfak.asap.backend.api.v2.V2Contract.MapPoint;
import rs.ac.ni.elfak.asap.backend.api.v2.V2Contract.ProductData;
import rs.ac.ni.elfak.asap.backend.api.v2.V2Contract.ProductPoint;
import rs.ac.ni.elfak.asap.backend.api.v2.V2Contract.ProductRef;
import rs.ac.ni.elfak.asap.backend.api.v2.V2Contract.ProductResponse;
import rs.ac.ni.elfak.asap.backend.api.v2.V2Contract.ProductSummary;
import rs.ac.ni.elfak.asap.backend.api.v2.V2Contract.RecommendationItem;
import rs.ac.ni.elfak.asap.backend.api.v2.V2Contract.RecommendationResponse;
import rs.ac.ni.elfak.asap.backend.api.v2.V2Contract.ScanQueryRequest;
import rs.ac.ni.elfak.asap.backend.api.v2.V2Contract.ScanQueryResponse;
import rs.ac.ni.elfak.asap.backend.api.v2.V2Contract.SearchQueryRequest;
import rs.ac.ni.elfak.asap.backend.api.v2.V2Contract.SearchQueryResponse;
import rs.ac.ni.elfak.asap.backend.api.v2.V2Contract.ThemePoint;
import rs.ac.ni.elfak.asap.backend.api.v2.V2Contract.ThemeRef;
import rs.ac.ni.elfak.asap.backend.api.v2.V2Contract.You;
import rs.ac.ni.elfak.asap.backend.barcode.BarcodeRules;
import rs.ac.ni.elfak.asap.backend.sources.ProductRouter;
import rs.ac.ni.elfak.asap.backend.sources.SourceTypes.SourceRecord;

/** AI-backed v2 scan query and catalog map (docs/V2_CONTRACT.md). Registered only when a bundle is configured. */
@RestController
@RequestMapping("/api/v2")
@ConditionalOnProperty(name = "asap.bundle.dir")
public class V2Controller {

    private static final String UPC_ATTRIBUTION = " Some product data from UPCitemdb.";
    static final int SEARCH_MIN_LENGTH = 2;
    static final int SEARCH_MAX_LENGTH = 100;
    private static final String IMAGE_ATTRIBUTION = " Images: Open Food Facts contributors (CC BY-SA).";

    private final RecommendationEngine engine;
    private final ProductRouter router;
    private final OnnxTextEncoder encoder;
    private final Map<Integer, Theme> themes;
    private final String modelVersion;
    private final String pipelineVersion;
    private final String attribution;

    public V2Controller(RecommendationEngine engine, ProductRouter router, OnnxTextEncoder encoder) {
        this.engine = engine;
        this.router = router;
        this.encoder = encoder;
        var bundle = engine.bundle();
        this.themes = bundle.themes().stream().collect(Collectors.toMap(Theme::cluster, Function.identity()));
        this.modelVersion = bundle.manifest().model().id() + "@" + bundle.manifest().model().revision().substring(0, 7);
        this.pipelineVersion = bundle.manifest().version();
        this.attribution = bundle.manifest().attribution();
    }

    @PostMapping(path = "/scan-queries", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ScanQueryResponse query(@Valid @RequestBody ScanQueryRequest request) {
        var barcode = BarcodeRules.validatedBarcode(request.barcode().value(), request.barcode().format());
        RecommendationEngine.Feedback feedback = engine.feedback(HistoryValidator.validatedEvents(request.history()));
        List<Integer> history = new ArrayList<>(feedback.views());
        history.addAll(feedback.likes()); // products that shape the profile and the "you" position
        var entry = engine.findByBarcode(barcode.value(), barcode.format().name());
        ProductData productData;
        RecommendationEngine.Result result;
        String responseAttribution = attribution;
        if (entry.isPresent()) {
            CatalogEntry product = entry.get();
            productData = productData(product);
            result = engine.recommend(product.index(), feedback);
        } else {
            ProductRouter.Resolution resolution = router.resolve(barcode);
            if (resolution.status() != ProductRouter.Status.KNOWN) {
                You you = history.isEmpty() ? null : new You(history.size(), point(engine.mapPosition(
                        PersonalRanker.youVector(engine.bundle().typeEmbeddings(), history))));
                return new ScanQueryResponse(new ProductResponse(resolution.status().name(), null),
                        new RecommendationResponse("NOT_APPLICABLE", null, "NOT_USED", pipelineVersion, null, null), you, attribution);
            }
            SourceRecord r = resolution.merged();
            String fullText = ProductText.full(r.name(), r.brand(), r.category(), r.categoryTags(), r.labels(), r.description());
            float[] typeVector = encoder.encode(ProductText.type(r.name(), r.category(), r.categoryTags()));
            int cluster = PersonalRanker.nearestCluster(engine.bundle().clusterCentroids(), typeVector);
            productData = new ProductData("gtin:" + barcode.value(), new BarcodeData(barcode.value(), barcode.format().name()),
                    r.name(), r.brand(), r.category(), r.description(),
                    r.categoryTags().stream().map(ProductText::tagLabel).toList(),
                    new Provenance("EXTERNAL_PROVIDER", r.source()), resolution.fieldSources(), theme(cluster),
                    point(engine.mapPosition(typeVector)), r.imageUrl());
            result = engine.recommendUncatalogued(encoder.encode(fullText), fullText,
                    ProductText.variantKey(r.name(), r.brand()), cluster, feedback);
            if (resolution.sources().contains("upcitemdb")) {
                responseAttribution = attribution + UPC_ATTRIBUTION;
            }
        }
        String scoreType = result.mode() == RecommendationEngine.Mode.PERSONALIZED_HISTORY
                ? "PERSONALIZED_HYBRID_RELEVANCE" : "HYBRID_RELEVANCE";
        List<RecommendationItem> items = new ArrayList<>();
        for (int i = 0; i < result.items().size(); i++) {
            RecommendationEngine.Ranked ranked = result.items().get(i);
            items.add(item(i + 1, engine.bundle().catalog().get(ranked.index()), ranked.score(), scoreType,
                    explanation(ranked.explanation())));
        }
        String status = items.isEmpty() ? "EMPTY" : "RESULTS";
        if (productData.imageUrl() != null || items.stream().anyMatch(i -> i.product().imageUrl() != null)) {
            responseAttribution = responseAttribution + IMAGE_ATTRIBUTION;
        }
        return new ScanQueryResponse(
                new ProductResponse("KNOWN", productData),
                new RecommendationResponse(status, result.mode().name(), result.historyState().name(), pipelineVersion,
                        new Diversification("MMR", engine.bundle().manifest().params().mmrLambda()), items),
                result.you() == null ? null : new You(history.size(), point(result.you())),
                responseAttribution);
    }

    /** Text search by product name (T-012/S5b, D-045): generic hybrid ranking, gate, variant collapse, MMR. */
    @PostMapping(path = "/search-queries", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public SearchQueryResponse search(@RequestBody SearchQueryRequest request) {
        String text = normalizedSearchText(request.text());
        RecommendationEngine.SearchResult result = engine.search(encoder.encode(text), text);
        List<RecommendationItem> items = new ArrayList<>();
        for (int i = 0; i < result.items().size(); i++) {
            RecommendationEngine.Ranked ranked = result.items().get(i);
            items.add(item(i + 1, engine.bundle().catalog().get(ranked.index()), ranked.score(), "SEARCH_HYBRID_RELEVANCE", null));
        }
        String responseAttribution = items.stream().anyMatch(i -> i.product().imageUrl() != null)
                ? attribution + IMAGE_ATTRIBUTION : attribution;
        return new SearchQueryResponse(text,
                new RecommendationResponse(items.isEmpty() ? "EMPTY" : "RESULTS", "GENERIC_SEMANTIC", "NOT_USED", pipelineVersion,
                        new Diversification("MMR", engine.bundle().manifest().params().search().mmrLambda()), items),
                responseAttribution);
    }

    /** NFC, trimmed, inner whitespace collapsed; 2-100 characters. */
    static String normalizedSearchText(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new InvalidRequestException(List.of(new FieldError("text", "REQUIRED")));
        }
        String text = Normalizer.normalize(raw, Normalizer.Form.NFC).strip().replaceAll("\\s+", " ");
        if (text.codePointCount(0, text.length()) < SEARCH_MIN_LENGTH) {
            throw new InvalidRequestException(List.of(new FieldError("text", "TOO_SHORT")));
        }
        if (text.codePointCount(0, text.length()) > SEARCH_MAX_LENGTH) {
            throw new InvalidRequestException(List.of(new FieldError("text", "TOO_LONG")));
        }
        return text;
    }

    private RecommendationItem item(int rank, CatalogEntry item, double score, String scoreType, ExplanationData explanation) {
        return new RecommendationItem(rank,
                new ProductSummary(item.id(), barcode(item), item.name(), item.brand(), item.category(),
                        engine.bundle().imageUrl(item.id())),
                theme(item.cluster()), new Evidence(round(score), scoreType, modelVersion), explanation);
    }

    private ExplanationData explanation(RecommendationEngine.Explanation e) {
        if (e == null) {
            return null;
        }
        if (e.relatedIndex() == null) {
            return new ExplanationData(e.kind(), null);
        }
        CatalogEntry related = engine.bundle().catalog().get(e.relatedIndex());
        return new ExplanationData(e.kind(), new ProductRef(related.id(), related.name()));
    }

    @GetMapping(path = "/catalog-map", produces = MediaType.APPLICATION_JSON_VALUE)
    public CatalogMapResponse catalogMap() {
        var bundle = engine.bundle();
        return new CatalogMapResponse(pipelineVersion, attribution,
                bundle.themes().stream().map(t -> new ThemePoint(t.cluster(), t.label(), t.size(), t.x(), t.y())).toList(),
                bundle.mapSample().stream().map(p -> new ProductPoint(p.id(), p.cluster(), p.x(), p.y())).toList());
    }

    private ProductData productData(CatalogEntry p) {
        return new ProductData(p.id(), barcode(p), p.name(), p.brand(), p.category(), p.description(), p.tags(),
                new Provenance(p.provenance().type(), p.provenance().source()), null, theme(p.cluster()),
                point(engine.catalogMapPosition(p.index())), engine.bundle().imageUrl(p.id()));
    }

    private static BarcodeData barcode(CatalogEntry p) {
        return new BarcodeData(p.barcode().value(), p.barcode().format());
    }

    private ThemeRef theme(int cluster) {
        return new ThemeRef(cluster, themes.get(cluster).label());
    }

    private static MapPoint point(double[] xy) {
        return new MapPoint(round(xy[0]), round(xy[1]));
    }

    private static double round(double v) {
        return Math.round(v * 1e6) / 1e6;
    }
}
