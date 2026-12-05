package rs.ac.ni.elfak.asap.backend.ai;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import rs.ac.ni.elfak.asap.backend.ai.BundleModel.CatalogEntry;
import rs.ac.ni.elfak.asap.backend.ai.BundleModel.Params;

/** Catalog lookup plus the full hybrid → personalization → MMR pipeline over one runtime bundle. */
public final class RecommendationEngine {

    public enum Mode { GENERIC_SEMANTIC, PERSONALIZED_HISTORY }

    public enum HistoryState { COLD_START, APPLIED }

    /** One recommended product; {@code explanation} is set for scan results and null for search results. */
    public record Ranked(int index, double score, Explanation explanation) {
        public Ranked(int index, double score) {
            this(index, score, null);
        }
    }

    /** One request history event (validated): a product view or an on-device rating. */
    public record Event(String productId, String kind) {
    }

    /**
     * Catalog indices from the request history (T-012/S7b, D-047), newest first: up to {@code history_window} views, and
     * the newest rating per product for up to {@code rating_window} rated products. {@code positive} lists viewed and liked
     * products in event order, for naming the related product of an explanation.
     */
    public record Feedback(List<Integer> views, List<Integer> likes, List<Integer> dislikes, List<Integer> positive) {
        public static Feedback ofViews(List<Integer> views) {
            return new Feedback(views, List.of(), List.of(), views);
        }

        List<Integer> viewsAndLikes() {
            List<Integer> all = new ArrayList<>(views);
            all.addAll(likes);
            return all;
        }
    }

    /** Why an item is recommended (T-012/S6, D-046); {@code relatedIndex} only for BECAUSE_YOU_VIEWED. */
    public record Explanation(String kind, Integer relatedIndex) {
    }

    /** Search outcome: {@code accepted} is false when the top-1 score is below the gate (no close matches). */
    public record SearchResult(boolean accepted, double gateScore, List<Ranked> items) {
    }

    public record Result(Mode mode, HistoryState historyState, List<Ranked> items, double[] you) {
    }

    private final RuntimeBundle bundle;
    private final HybridRetriever retriever;
    private final Params params;
    private final int[] clusters;
    private final String[] variantKeys;
    private final Map<String, Integer> byBarcode = new HashMap<>();
    private final Map<String, Integer> byId = new HashMap<>();

    public RecommendationEngine(RuntimeBundle bundle, HybridRetriever retriever) {
        this.bundle = bundle;
        this.retriever = retriever;
        this.params = bundle.manifest().params();
        List<CatalogEntry> catalog = bundle.catalog();
        this.clusters = new int[catalog.size()];
        this.variantKeys = new String[catalog.size()];
        for (CatalogEntry entry : catalog) {
            clusters[entry.index()] = entry.cluster();
            variantKeys[entry.index()] = entry.variantKey();
            byBarcode.put(key(entry.barcode().value(), entry.barcode().format()), entry.index());
            byId.put(entry.id(), entry.index());
        }
    }

    private static String key(String value, String format) {
        return format + ":" + value;
    }

    public Optional<CatalogEntry> findByBarcode(String value, String format) {
        Integer index = byBarcode.get(key(value, format));
        return index == null ? Optional.empty() : Optional.of(bundle.catalog().get(index));
    }

    /** Maps newest-first history product IDs to catalog indices, dropping unknown IDs, within the window. */
    public List<Integer> historyIndices(List<String> productIds) {
        List<Integer> out = new ArrayList<>();
        for (String id : productIds) {
            if (out.size() == params.historyWindow()) {
                break;
            }
            Integer index = byId.get(id);
            if (index != null) {
                out.add(index);
            }
        }
        return out;
    }

    /** Builds the request's {@link Feedback}; products outside the catalog are ignored. */
    public Feedback feedback(List<Event> events) {
        List<Integer> views = new ArrayList<>();
        Map<Integer, String> rating = new java.util.LinkedHashMap<>();
        List<Integer> order = new ArrayList<>();
        List<String> kinds = new ArrayList<>();
        for (Event e : events) {
            Integer index = byId.get(e.productId());
            if (index == null) {
                continue;
            }
            if ("PRODUCT_VIEWED".equals(e.kind())) {
                if (views.size() < params.historyWindow()) {
                    views.add(index);
                    order.add(index);
                    kinds.add(e.kind());
                }
            } else if (!rating.containsKey(index) && rating.size() < params.feedback().ratingWindow()) {
                rating.put(index, e.kind()); // newest rating per product wins
                order.add(index);
                kinds.add(e.kind());
            }
        }
        List<Integer> likes = new ArrayList<>();
        List<Integer> dislikes = new ArrayList<>();
        rating.forEach((index, kind) -> ("LIKED".equals(kind) ? likes : dislikes).add(index));
        List<Integer> positive = new ArrayList<>();
        for (int i = 0; i < order.size(); i++) {
            if ("PRODUCT_VIEWED".equals(kinds.get(i)) || "LIKED".equals(kinds.get(i))) {
                positive.add(order.get(i));
            }
        }
        return new Feedback(List.copyOf(views), List.copyOf(likes), List.copyOf(dislikes), List.copyOf(positive));
    }

    public Result recommend(int queryIndex, Feedback feedback) {
        double[] relevance = retriever.relevance(queryIndex);
        return rank(queryIndex, variantKeys[queryIndex], clusters[queryIndex], bundle.embeddings().row(queryIndex), relevance,
                feedback);
    }

    public Result recommend(int queryIndex, List<Integer> history) {
        double[] relevance = retriever.relevance(queryIndex);
        return rank(queryIndex, bundle.embeddings().row(queryIndex), relevance, history);
    }

    /** Pipeline for a product outside the catalog, given its encoded vector, full text and variant key. */
    public Result recommendUncatalogued(float[] queryVector, String fullText, String variantKey, List<Integer> history) {
        return recommendUncatalogued(queryVector, fullText, variantKey, -1, history);
    }

    /** As above, with the product's type cluster so SAME_THEME reasons can be given. */
    public Result recommendUncatalogued(float[] queryVector, String fullText, String variantKey, int queryCluster,
            List<Integer> history) {
        return recommendUncatalogued(queryVector, fullText, variantKey, queryCluster, Feedback.ofViews(history));
    }

    public Result recommendUncatalogued(float[] queryVector, String fullText, String variantKey, int queryCluster,
            Feedback feedback) {
        return rank(-1, variantKey, queryCluster, queryVector, retriever.relevance(queryVector, fullText), feedback);
    }

    /**
     * Text search (T-012/S5b, D-045): hybrid relevance with the search α, a gate on the top-1 score, variant collapse and
     * MMR. Not personalized. {@code text} is used exactly as given; callers normalize it.
     */
    public SearchResult search(float[] queryVector, String text) {
        BundleModel.Search s = params.search();
        double[] scores = retriever.relevance(queryVector, text, s.alpha());
        double best = Double.NEGATIVE_INFINITY;
        for (double v : scores) {
            best = Math.max(best, v);
        }
        if (best < s.gateThreshold()) {
            return new SearchResult(false, best, List.of());
        }
        int[] candidates = collapseVariants(HybridRetriever.candidates(scores, Set.of(), params.variantPool()), null);
        int[] top = PersonalRanker.mmr(candidates, scores, bundle.embeddings(), s.mmrLambda(), params.results());
        List<Ranked> items = new ArrayList<>(top.length);
        for (int index : top) {
            items.add(new Ranked(index, scores[index]));
        }
        return new SearchResult(true, best, List.copyOf(items));
    }

    private Result rank(int queryIndex, float[] queryVector, double[] relevance, List<Integer> history) {
        return rank(queryIndex, variantKeys[queryIndex], clusters[queryIndex], queryVector, relevance, Feedback.ofViews(history));
    }

    private Result rank(int queryIndex, String queryKey, int queryCluster, float[] queryVector, double[] relevance,
            Feedback fb) {
        List<Integer> profileItems = fb.viewsAndLikes(); // a like counts toward the threshold, a dislike does not
        boolean personal = PersonalRanker.sufficient(profileItems, params.minDistinctHistory());
        double[] scores = relevance;
        if (personal) {
            // Views and likes are each newest first: weight 0.5^(i/H) by position, likes times w_like (D-047, D-052).
            int nViews = fb.views().size();
            double[] weights = new double[profileItems.size()];
            for (int i = 0; i < weights.length; i++) {
                weights[i] = i < nViews ? PersonalRanker.recency(i, params.halfLife())
                        : params.feedback().wLike() * PersonalRanker.recency(i - nViews, params.halfLife());
            }
            float[] profile = PersonalRanker.multiInterestProfile(bundle.embeddings(), profileItems, weights, clusters, queryVector);
            scores = PersonalRanker.personalize(relevance, bundle.embeddings(), profile, params.beta());
        }
        double gamma = params.feedback().gamma();
        if (gamma > 0 && !fb.dislikes().isEmpty()) {
            scores = scores.clone();
            for (int x = 0; x < scores.length; x++) {
                double worst = Double.NEGATIVE_INFINITY;
                for (int d : fb.dislikes()) {
                    worst = Math.max(worst, bundle.embeddings().dot(d, bundle.embeddings().row(x)));
                }
                scores[x] -= gamma * worst;
            }
        }
        Set<Integer> exclude = new HashSet<>(profileItems);
        exclude.addAll(fb.dislikes());
        if (queryIndex >= 0) {
            exclude.add(queryIndex);
        }
        int[] candidates = collapseVariants(HybridRetriever.candidates(scores, exclude, params.variantPool()), queryKey);
        int[] top = PersonalRanker.mmr(candidates, scores, bundle.embeddings(), params.mmrLambda(), params.results());
        List<Explanation> reasons = explain(top, candidates, relevance, exclude, queryKey, queryCluster, fb.positive(), personal);
        List<Ranked> items = new ArrayList<>(top.length);
        for (int i = 0; i < top.length; i++) {
            items.add(new Ranked(top[i], scores[top[i]], reasons.get(i)));
        }
        double[] you = profileItems.isEmpty() ? null
                : mapPosition(PersonalRanker.youVector(bundle.typeEmbeddings(), profileItems));
        return new Result(personal ? Mode.PERSONALIZED_HISTORY : Mode.GENERIC_SEMANTIC,
                personal ? HistoryState.APPLIED : HistoryState.COLD_START, List.copyOf(items), you);
    }

    /**
     * One reason per item, first matching rule wins (mirrors {@code ml/asap_ml/ranking.py::explain}, notebook 05):
     * BECAUSE_YOU_VIEWED when personalized and the item is missing from the same pipeline without the profile (related =
     * most similar viewed product, ties to the newest); FOR_VARIETY when it is not in the top results by score alone (MMR
     * brought it in); SAME_THEME for the query's cluster; otherwise SIMILAR_TO_QUERY.
     */
    private List<Explanation> explain(int[] top, int[] candidates, double[] relevance, Set<Integer> exclude, String queryKey,
            int queryCluster, List<Integer> history, boolean personal) {
        Set<Integer> withoutHistory = new HashSet<>();
        if (personal) {
            int[] plain = collapseVariants(HybridRetriever.candidates(relevance, exclude, params.variantPool()), queryKey);
            for (int index : PersonalRanker.mmr(plain, relevance, bundle.embeddings(), params.mmrLambda(), params.results())) {
                withoutHistory.add(index);
            }
        }
        Set<Integer> byScoreOnly = new HashSet<>();
        for (int i = 0; i < Math.min(params.results(), candidates.length); i++) {
            byScoreOnly.add(candidates[i]);
        }
        List<Integer> viewed = new ArrayList<>(new LinkedHashSet<>(history));
        List<Explanation> out = new ArrayList<>(top.length);
        for (int item : top) {
            if (personal && !withoutHistory.contains(item)) {
                float[] v = bundle.embeddings().row(item);
                int related = viewed.get(0);
                double best = Double.NEGATIVE_INFINITY;
                for (int h : viewed) {
                    double sim = bundle.embeddings().dot(h, v);
                    if (sim > best) {
                        best = sim;
                        related = h;
                    }
                }
                out.add(new Explanation("BECAUSE_YOU_VIEWED", related));
            } else if (!byScoreOnly.contains(item)) {
                out.add(new Explanation("FOR_VARIETY", null));
            } else if (clusters[item] == queryCluster) {
                out.add(new Explanation("SAME_THEME", null));
            } else {
                out.add(new Explanation("SIMILAR_TO_QUERY", null));
            }
        }
        return out;
    }

    /** One candidate per (name, brand) variant group, best score first; the query's own variants are dropped (S6c.1). */
    private int[] collapseVariants(int[] ranked, String queryKey) {
        Set<String> seen = new HashSet<>();
        if (queryKey != null) {
            seen.add(queryKey);
        }
        List<Integer> out = new ArrayList<>(params.candidatePool());
        for (int index : ranked) {
            if (seen.add(variantKeys[index])) {
                out.add(index);
                if (out.size() == params.candidatePool()) {
                    break;
                }
            }
        }
        return out.stream().mapToInt(Integer::intValue).toArray();
    }

    public double[] catalogMapPosition(int index) {
        return mapPosition(bundle.typeEmbeddings().row(index));
    }

    public double[] mapPosition(float[] typeVector) {
        return PersonalRanker.project(bundle.pcaMean(), bundle.pcaComponents(), typeVector);
    }

    public int clusterOf(int index) {
        return clusters[index];
    }

    public RuntimeBundle bundle() {
        return bundle;
    }
}
