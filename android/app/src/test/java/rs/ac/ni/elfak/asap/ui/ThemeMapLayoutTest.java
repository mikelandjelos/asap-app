package rs.ac.ni.elfak.asap.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Test;
import rs.ac.ni.elfak.asap.network.V2ApiModels.ThemePoint;

public class ThemeMapLayoutTest {

    /** 150 themes; theme i has size i + 1, so the largest are 149, 148, ... */
    private static List<ThemePoint> themes() {
        List<ThemePoint> out = new ArrayList<>();
        for (int i = 0; i < 150; i++) {
            ThemePoint t = new ThemePoint();
            t.id = i;
            t.label = "T" + i;
            t.size = i + 1;
            out.add(t);
        }
        return out;
    }

    @Test
    public void coldStartShowsTheLargestThemesAndLabelsFive() {
        ThemeMapLayout l = ThemeMapLayout.of(themes(), Collections.<String>emptyList(), false);
        assertEquals(ThemeMapLayout.LARGEST, l.bubbles.size());
        assertEquals(149, l.bubbles.get(0).id);
        assertEquals(ThemeMapLayout.LABELS_COLD, l.labelled.size());
        assertTrue(l.dots.isEmpty());
        assertTrue(l.mine.isEmpty());
    }

    @Test
    public void userThemesComeFirstWithoutDuplicates() {
        List<String> mine = Arrays.asList("T3", "T149", "T7", "T20", "T30", "T40", "T50");
        ThemeMapLayout l = ThemeMapLayout.of(themes(), mine, false);
        assertEquals(ThemeMapLayout.MINE, l.mine.size());
        assertEquals("T3", l.bubbles.get(0).label);
        // 5 own themes (one of them among the 10 largest) + 10 largest = 14 distinct bubbles
        assertEquals(14, l.bubbles.size());
        assertEquals(Arrays.asList("T3", "T149", "T7"), labels(l.labelled));
    }

    @Test
    public void showAllDrawsEveryThemeAsADotAndLabelsTheLargest() {
        ThemeMapLayout l = ThemeMapLayout.of(themes(), Arrays.asList("T3"), true);
        assertEquals(150, l.dots.size());
        assertTrue(l.bubbles.isEmpty());
        assertEquals(150, l.visible().size());
        assertEquals(ThemeMapLayout.LABELS_ALL, l.labelled.size());
        assertEquals("T149", l.labelled.get(0).label);
        assertEquals("T3", l.mine.get(0).label);
    }

    @Test
    public void unknownLabelsAndMissingThemesAreSafe() {
        assertTrue(ThemeMapLayout.of(null, Arrays.asList("x"), false).visible().isEmpty());
        assertTrue(ThemeMapLayout.of(themes(), Arrays.asList("nope"), false).mine.isEmpty());
    }

    private static List<String> labels(List<ThemePoint> ts) {
        List<String> out = new ArrayList<>();
        for (ThemePoint t : ts) {
            out.add(t.label);
        }
        return out;
    }
}
