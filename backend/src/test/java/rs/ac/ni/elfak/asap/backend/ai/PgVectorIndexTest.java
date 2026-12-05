package rs.ac.ni.elfak.asap.backend.ai;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.sql.DriverManager;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.condition.EnabledIf;

/**
 * Against the running pgvector container (D-051), loaded with the current bundle; skipped when it is not reachable
 * or holds another bundle version.
 * Start: {@code docker compose up -d vectordb && .venv/bin/python ml/load_pgvector.py}.
 */
@EnabledIf("rs.ac.ni.elfak.asap.backend.ai.PgVectorIndexTest#databaseAvailable")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class PgVectorIndexTest {

    static final String URL = System.getProperty("asap.vector.url", "jdbc:postgresql://127.0.0.1:5433/asap");

    static boolean databaseAvailable() {
        if (!BundleParityTest.bundleAvailable()) {
            return false;
        }
        try (var c = DriverManager.getConnection(URL, "asap", "asap-local");
                var r = c.createStatement().executeQuery("SELECT value FROM bundle_info WHERE key = 'version'")) {
            // Skipped, not failed, when the database still holds another bundle: reload it with ml/load_pgvector.py.
            String current = RuntimeBundle.load(RuntimeBundle.current(BundleParityTest.root())).manifest().version();
            return r.next() && current.equals(r.getString(1));
        } catch (Exception e) {
            return false;
        }
    }

    private RuntimeBundle bundle;
    private PgVectorIndex index;

    @BeforeAll
    void load() throws IOException {
        bundle = RuntimeBundle.load(RuntimeBundle.current(BundleParityTest.root()));
        index = new PgVectorIndex(URL, "asap", "asap-local", 100, bundle.manifest().version(), bundle.manifest().products());
    }

    @AfterAll
    void close() {
        if (index != null) {
            index.close();
        }
    }

    @Test
    void nearestNeighboursAgreeWithExactSearch() {
        int n = bundle.manifest().products();
        double recall = 0;
        int queries = 0;
        for (int q = 0; q < n; q += n / 100) {
            float[] v = bundle.embeddings().row(q);
            Set<Integer> truth = new HashSet<>();
            for (int i : HybridRetriever.candidates(bundle.embeddings().times(v), Set.of(), 100)) {
                truth.add(i);
            }
            int hit = 0;
            for (int i : index.nearest(v, 100)) {
                hit += truth.contains(i) ? 1 : 0;
            }
            recall += hit / 100.0;
            queries++;
        }
        recall /= queries;
        assertTrue(recall >= 0.95, "HNSW recall@100 " + recall);
    }

    @Test
    void recommendationsOverlapTheExactOnes() {
        RecommendationEngine reference = new RecommendationEngine(bundle, HybridRetriever.of(bundle));
        RecommendationEngine staged = new RecommendationEngine(bundle, HybridRetriever.of(bundle, index, 100));
        int n = bundle.manifest().products();
        double overlap = 0;
        int queries = 0;
        for (int q = 0; q < n; q += n / 100) {
            List<Integer> a = VectorIndexTest.ids(reference.recommend(q, List.of()));
            Set<Integer> b = new HashSet<>(VectorIndexTest.ids(staged.recommend(q, List.of())));
            overlap += a.stream().filter(b::contains).count() / (double) Math.max(1, a.size());
            queries++;
        }
        overlap /= queries;
        assertTrue(overlap >= 0.95, "top-10 overlap " + overlap);
    }
}
