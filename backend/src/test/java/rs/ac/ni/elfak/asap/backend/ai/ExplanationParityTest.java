package rs.ac.ni.elfak.asap.backend.ai;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.condition.EnabledIf;
import tools.jackson.databind.json.JsonMapper;

/** Explanation reasons against notebook 05's fixture (D-046): same top 10, kinds and related products as Python. */
@EnabledIf("rs.ac.ni.elfak.asap.backend.ai.BundleParityTest#bundleAvailable")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ExplanationParityTest {

    private static final Path FIXTURE = Path.of("../notebooks/results/05_explanations/explanations_parity.json");

    private RecommendationEngine engine;
    private Fixture fx;

    @BeforeAll
    void load() throws IOException {
        RuntimeBundle bundle = RuntimeBundle.load(RuntimeBundle.current(BundleParityTest.root()));
        engine = new RecommendationEngine(bundle, HybridRetriever.of(bundle));
        fx = JsonMapper.builder().build().readValue(FIXTURE.toFile(), Fixture.class);
        assertEquals(bundle.manifest().params().mmrLambda(), fx.mmrLambda());
        assertEquals(bundle.manifest().params().beta(), fx.beta());
    }

    @Test
    void reasonsAndRelatedProductsMatchPython() {
        for (Case c : fx.cases()) {
            List<Integer> history = Arrays.stream(c.historyIndices()).boxed().toList();
            RecommendationEngine.Result r = engine.recommend(c.queryIndex(), history);
            assertEquals(c.personal(), r.mode() == RecommendationEngine.Mode.PERSONALIZED_HISTORY);
            assertArrayEquals(c.top(), r.items().stream().mapToInt(RecommendationEngine.Ranked::index).toArray(),
                    "top 10 for query " + c.queryIndex());
            for (int i = 0; i < c.top().length; i++) {
                RecommendationEngine.Explanation e = r.items().get(i).explanation();
                assertEquals(c.kinds().get(i), e.kind(), "kind " + i + " for query " + c.queryIndex());
                assertEquals(c.related().get(i), e.relatedIndex(), "related " + i + " for query " + c.queryIndex());
            }
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Fixture(double mmrLambda, double beta, List<Case> cases) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Case(int[] historyIndices, int queryIndex, boolean personal, int[] top, List<String> kinds, List<Integer> related) {
    }
}
