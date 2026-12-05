package rs.ac.ni.elfak.asap.backend.ai;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.condition.EnabledIf;

/** Candidate-stage retrieval (D-051) with an exact in-memory {@link VectorIndex}: same arithmetic, no database. */
@EnabledIf("rs.ac.ni.elfak.asap.backend.ai.BundleParityTest#bundleAvailable")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class VectorIndexTest {

    private RuntimeBundle bundle;
    private HybridRetriever exact;

    /** Brute-force nearest neighbours: what an ideal approximate index would return. */
    static VectorIndex bruteForce(FloatMatrix embeddings) {
        return (query, k) -> HybridRetriever.candidates(embeddings.times(query), Set.of(), k);
    }

    @BeforeAll
    void load() throws IOException {
        bundle = RuntimeBundle.load(RuntimeBundle.current(BundleParityTest.root()));
        exact = HybridRetriever.of(bundle);
    }

    @Test
    void candidatesCoveringTheCatalogGiveTheExactScores() {
        int n = bundle.manifest().products();
        HybridRetriever all = HybridRetriever.of(bundle, bruteForce(bundle.embeddings()), n);
        for (int q : new int[] {0, n / 3, n - 1}) {
            assertArrayEquals(exact.relevance(q), all.relevance(q), 1e-12);
        }
    }

    @Test
    void onlyCandidatesAreScoredAndTheyKeepTheirExactScore() {
        int k = 50;
        HybridRetriever approx = HybridRetriever.of(bundle, bruteForce(bundle.embeddings()), k);
        double[] full = exact.relevance(7);
        double[] part = approx.relevance(7);
        long scored = Arrays.stream(part).filter(Double::isFinite).count();
        assertTrue(scored >= k && scored <= 2L * k, "scored " + scored);
        for (int i = 0; i < part.length; i++) {
            if (Double.isFinite(part[i])) {
                assertEquals(full[i], part[i], 1e-12);
            }
        }
        assertEquals(7, HybridRetriever.candidates(part, Set.of(), 1)[0], "a product is its own best match");
    }

    @Test
    void recommendationsMatchTheExactOnesWithAnIdealIndex() {
        RecommendationEngine reference = new RecommendationEngine(bundle, exact);
        RecommendationEngine staged = new RecommendationEngine(bundle, HybridRetriever.of(bundle, bruteForce(bundle.embeddings()), 400));
        int n = bundle.manifest().products();
        for (int q = 0; q < n; q += n / 25) {
            assertEquals(ids(reference.recommend(q, List.of())), ids(staged.recommend(q, List.of())), "query " + q);
        }
    }

    static List<Integer> ids(RecommendationEngine.Result r) {
        return r.items().stream().map(RecommendationEngine.Ranked::index).toList();
    }
}
