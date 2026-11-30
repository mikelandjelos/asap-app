package rs.ac.ni.elfak.asap.backend.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.condition.EnabledIf;
import tools.jackson.databind.json.JsonMapper;

/** Text search against notebook 04's fixture (D-045): same settings, gate decisions, top-10 and scores. */
@EnabledIf("rs.ac.ni.elfak.asap.backend.ai.BundleParityTest#bundleAvailable")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class SearchParityTest {

    private RuntimeBundle bundle;
    private RecommendationEngine engine;
    private OnnxTextEncoder encoder;
    private Fixture fx;

    @BeforeAll
    void load() throws IOException {
        bundle = RuntimeBundle.load(RuntimeBundle.current(BundleParityTest.root()));
        engine = new RecommendationEngine(bundle, HybridRetriever.of(bundle));
        encoder = OnnxTextEncoder.of(bundle);
        fx = JsonMapper.builder().build().readValue(bundle.dir().resolve("fixtures/search_parity.json").toFile(), Fixture.class);
    }

    @AfterAll
    void close() throws Exception {
        if (encoder != null) {
            encoder.close();
        }
    }

    @Test
    void settingsMatchTheNotebook() {
        BundleModel.Search s = bundle.manifest().params().search();
        assertEquals(fx.alpha(), s.alpha());
        assertEquals(fx.gate().signal(), s.gateSignal());
        assertEquals(fx.gate().threshold(), s.gateThreshold());
        assertEquals(fx.mmrLambda(), s.mmrLambda());
    }

    @Test
    void gateDecisionsTopTenAndScoresMatchPython() {
        double tol = fx.tolerances().scoreAbs();
        for (Case c : fx.cases()) {
            RecommendationEngine.SearchResult r = engine.search(encoder.encode(c.text()), c.text());
            assertEquals(c.gateSignal(), r.gateScore(), tol, "gate score for '" + c.text() + "'");
            assertEquals(c.accepted(), r.accepted(), "gate decision for '" + c.text() + "'");
            if (!c.accepted()) {
                assertEquals(0, r.items().size());
                continue;
            }
            assertEquals(c.ids().size(), r.items().size(), c.text());
            for (int i = 0; i < c.ids().size(); i++) {
                RecommendationEngine.Ranked got = r.items().get(i);
                assertEquals(c.scores().get(i), got.score(), tol, "score " + i + " for '" + c.text() + "'");
                String gotId = bundle.catalog().get(got.index()).id();
                if (!c.ids().get(i).equals(gotId)) {
                    // only acceptable for a near-tie, where float rounding may swap neighbours
                    double other = i + 1 < c.scores().size() ? c.scores().get(i + 1) : c.scores().get(i - 1);
                    assertEquals(c.scores().get(i), other, tol, "rank " + i + " for '" + c.text() + "'");
                }
            }
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Fixture(double alpha, Gate gate, double mmrLambda, Tolerances tolerances, List<Case> cases) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Gate(String signal, double threshold) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Tolerances(double scoreAbs) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Case(String text, double gateSignal, boolean accepted, List<String> ids, List<Double> scores) {
    }
}
