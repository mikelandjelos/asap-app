package rs.ac.ni.elfak.asap.cnn;

import static org.junit.Assert.assertEquals;

import com.squareup.moshi.Moshi;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.Test;

/** Real val heatmaps of the shipped model; expected boxes from notebook 09's post-processing (ml/export_cnn_fixture.py). */
public final class BarcodeLocalizerParityTest {

    @Test
    @SuppressWarnings("unchecked")
    public void boxesMatchTheNotebook() throws Exception {
        String json;
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("cnn_localizer_fixture.json")) {
            json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        Map<String, Object> root = (Map<String, Object>) new Moshi.Builder().build().adapter(Object.class).fromJson(json);
        List<Map<String, Object>> cases = (List<Map<String, Object>>) root.get("cases");
        assertEquals(4, cases.size());
        for (Map<String, Object> k : cases) {
            int w = ((Number) k.get("w")).intValue(), h = ((Number) k.get("h")).intValue();
            float[] det = permille((List<Number>) k.get("det")), oneD = permille((List<Number>) k.get("cls"));
            List<String> got = new ArrayList<>();
            for (BarcodeLocalizer.Box b : BarcodeLocalizer.locate(det, oneD, w, h)) {
                got.add(b.x0 + "," + b.y0 + "," + b.x1 + "," + b.y1);
            }
            got.sort(null);
            List<String> want = new ArrayList<>();
            for (List<Number> b : (List<List<Number>>) k.get("boxes")) {
                want.add(b.get(0).intValue() + "," + b.get(1).intValue() + "," + b.get(2).intValue() + "," + b.get(3).intValue());
            }
            want.sort(null);
            assertEquals((String) k.get("file"), want, got);
        }
    }

    private static float[] permille(List<Number> a) {
        float[] out = new float[a.size()];
        for (int i = 0; i < out.length; i++) {
            out[i] = a.get(i).intValue() / 1000f;
        }
        return out;
    }
}
