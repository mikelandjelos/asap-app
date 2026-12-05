package rs.ac.ni.elfak.asap.backend.ai;

import java.util.Arrays;
import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * Hybrid relevance {@code r(x) = α·cos_e5(q, x) + (1−α)·cos_tfidf(q, x)} (D-030).
 *
 * <p>Without a {@link VectorIndex} every product is scored exactly (the reference). With one (D-051), only the union of
 * its {@code candidates} nearest products and the {@code candidates} best lexical matches is scored, exactly; every
 * other product gets {@code -∞} and is never recommended.
 */
public final class HybridRetriever implements AutoCloseable {

    private final FloatMatrix embeddings;
    private final CharTfidf tfidf;
    private final LexicalIndex lexical;
    private final double alpha;
    private final VectorIndex ann;
    private final int candidates;

    public HybridRetriever(FloatMatrix embeddings, CharTfidf tfidf, LexicalIndex lexical, double alpha) {
        this(embeddings, tfidf, lexical, alpha, null, 0);
    }

    public HybridRetriever(FloatMatrix embeddings, CharTfidf tfidf, LexicalIndex lexical, double alpha, VectorIndex ann,
            int candidates) {
        this.embeddings = embeddings;
        this.tfidf = tfidf;
        this.lexical = lexical;
        this.alpha = alpha;
        this.ann = ann;
        this.candidates = candidates;
    }

    public static HybridRetriever of(RuntimeBundle bundle) {
        return of(bundle, null, 0);
    }

    public static HybridRetriever of(RuntimeBundle bundle, VectorIndex ann, int candidates) {
        CharTfidf tfidf = CharTfidf.of(bundle.tfidf());
        LexicalIndex lexical = new LexicalIndex(tfidf,
                bundle.catalog().stream().map(BundleModel.CatalogEntry::fullText).toList(), bundle.tfidf().vocabulary().size());
        return new HybridRetriever(bundle.embeddings(), tfidf, lexical, bundle.manifest().params().alpha(), ann, candidates);
    }

    /** Whether a vector database supplies the candidates ({@code false}: exact scoring of the whole catalog). */
    public boolean approximate() {
        return ann != null;
    }

    /** Relevance of a catalog product against all products. */
    public double[] relevance(int catalogIndex) {
        return hybrid(embeddings.row(catalogIndex), lexical.scores(lexical.row(catalogIndex)), alpha);
    }

    /** Relevance of an uncatalogued product, given its encoded vector and full text. */
    public double[] relevance(float[] queryVector, String fullText) {
        return hybrid(queryVector, lexical.scores(tfidf.transform(fullText)), alpha);
    }

    /** Relevance of a typed search text with its own weight (D-045). */
    public double[] relevance(float[] queryVector, String text, double searchAlpha) {
        return hybrid(queryVector, lexical.scores(tfidf.transform(text)), searchAlpha);
    }

    private double[] hybrid(float[] query, double[] lexicalScores, double weight) {
        double[] out = new double[lexicalScores.length];
        if (ann == null) {
            double[] semantic = embeddings.times(query);
            for (int i = 0; i < out.length; i++) {
                out[i] = weight * semantic[i] + (1 - weight) * lexicalScores[i];
            }
            return out;
        }
        Arrays.fill(out, Double.NEGATIVE_INFINITY);
        int[] lexicalTop = candidates(lexicalScores, Set.of(), candidates);
        for (int[] part : new int[][] {ann.nearest(query, candidates), lexicalTop}) {
            for (int i : part) {
                out[i] = weight * embeddings.dot(i, query) + (1 - weight) * lexicalScores[i];
            }
        }
        return out;
    }

    @Override
    public void close() throws Exception {
        if (ann != null) {
            ann.close();
        }
    }

    /** Top {@code pool} indices by descending score, ties broken by lower index; excluded indices are skipped. */
    public static int[] candidates(double[] scores, Set<Integer> exclude, int pool) {
        Comparator<Integer> worstFirst = Comparator.<Integer>comparingDouble(i -> scores[i]).thenComparing(Comparator.reverseOrder());
        PriorityQueue<Integer> heap = new PriorityQueue<>(pool + 1, worstFirst);
        for (int i = 0; i < scores.length; i++) {
            if (exclude.contains(i) || !Double.isFinite(scores[i])) {
                continue;
            }
            heap.add(i);
            if (heap.size() > pool) {
                heap.poll();
            }
        }
        Integer[] top = heap.toArray(new Integer[0]);
        Arrays.sort(top, worstFirst.reversed());
        return Arrays.stream(top).mapToInt(Integer::intValue).toArray();
    }

    public CharTfidf tfidf() {
        return tfidf;
    }
}
