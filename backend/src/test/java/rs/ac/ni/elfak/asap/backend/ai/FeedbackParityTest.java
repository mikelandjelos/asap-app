package rs.ac.ni.elfak.asap.backend.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.condition.EnabledIf;
import tools.jackson.databind.json.JsonMapper;

/** Like/dislike ranking against notebook 06's fixture (D-047): mode, top 10, scores, reasons and related products. */
@EnabledIf("rs.ac.ni.elfak.asap.backend.ai.BundleParityTest#bundleAvailable")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class FeedbackParityTest {

    private static final Path FIXTURE = Path.of("../notebooks/results/06_feedback/feedback_parity.json");

    private RuntimeBundle bundle;
    private RecommendationEngine engine;
    private Fixture fx;

    @BeforeAll
    void load() throws IOException {
        bundle = RuntimeBundle.load(RuntimeBundle.current(BundleParityTest.root()));
        engine = new RecommendationEngine(bundle, HybridRetriever.of(bundle));
        fx = JsonMapper.builder().build().readValue(FIXTURE.toFile(), Fixture.class);
    }

    @Test
    void settingsMatchTheNotebook() {
        assertEquals(fx.wLike(), bundle.manifest().params().feedback().wLike());
        assertEquals(fx.gamma(), bundle.manifest().params().feedback().gamma());
        assertEquals(fx.beta(), bundle.manifest().params().beta());
        assertEquals(fx.mmrLambda(), bundle.manifest().params().mmrLambda());
    }

    @Test
    void rankingsReasonsAndRelatedProductsMatchPython() {
        for (Case c : fx.cases()) {
            // events newest first, as the app sends them: ratings (newer) before views
            List<RecommendationEngine.Event> events = new ArrayList<>();
            c.likeIndices().forEach(i -> events.add(new RecommendationEngine.Event(id(i), "LIKED")));
            c.dislikeIndices().forEach(i -> events.add(new RecommendationEngine.Event(id(i), "DISLIKED")));
            c.viewIndices().forEach(i -> events.add(new RecommendationEngine.Event(id(i), "PRODUCT_VIEWED")));
            RecommendationEngine.Result r = engine.recommend(c.queryIndex(), engine.feedback(events));
            String where = "query " + c.queryIndex();
            assertEquals(c.personal(), r.mode() == RecommendationEngine.Mode.PERSONALIZED_HISTORY, where);
            assertEquals(c.top().size(), r.items().size(), where);
            for (int i = 0; i < c.top().size(); i++) {
                RecommendationEngine.Ranked got = r.items().get(i);
                assertEquals(c.top().get(i), got.index(), "rank " + i + " for " + where);
                assertEquals(c.scores().get(i), got.score(), fx.tolerances().scoreAbs(), "score " + i + " for " + where);
                assertEquals(c.kinds().get(i), got.explanation().kind(), "kind " + i + " for " + where);
                assertEquals(c.related().get(i), got.explanation().relatedIndex(), "related " + i + " for " + where);
            }
        }
    }

    private String id(int index) {
        return bundle.catalog().get(index).id();
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Fixture(double wLike, double gamma, double beta, double mmrLambda, Tolerances tolerances, List<Case> cases) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Tolerances(double scoreAbs) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Case(int queryIndex, List<Integer> viewIndices, List<Integer> likeIndices, List<Integer> dislikeIndices,
            boolean personal, List<Integer> top, List<Double> scores, List<String> kinds, List<Integer> related) {
    }
}
