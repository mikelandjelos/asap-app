package rs.ac.ni.elfak.asap.ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import rs.ac.ni.elfak.asap.network.V2ApiModels.ThemePoint;

/**
 * Which themes the "You vs themes" map draws, and how (T-013/S4). With 150 themes every theme as a labelled bubble is
 * unreadable, so the default view shows only the user's themes and the largest ones as bubbles; "Show all" draws every
 * theme as a small dot. Pure Java so it can be unit-tested.
 */
public final class ThemeMapLayout {

    static final int MINE = 5;
    static final int LARGEST = 10;
    static final int LABELS_MINE = 3;
    static final int LABELS_COLD = 5;
    static final int LABELS_ALL = 8;

    /** Drawn as size-scaled bubbles (default view); empty in "Show all". */
    public final List<ThemePoint> bubbles;
    /** Drawn as small uniform dots ("Show all"); empty in the default view. */
    public final List<ThemePoint> dots;
    /** The user's themes, most scanned first; highlighted in both views. */
    public final List<ThemePoint> mine;
    public final List<ThemePoint> labelled;
    public final boolean showAll;

    private ThemeMapLayout(List<ThemePoint> bubbles, List<ThemePoint> dots, List<ThemePoint> mine,
            List<ThemePoint> labelled, boolean showAll) {
        this.bubbles = bubbles;
        this.dots = dots;
        this.mine = mine;
        this.labelled = labelled;
        this.showAll = showAll;
    }

    public static ThemeMapLayout of(List<ThemePoint> themes, List<String> myLabels, boolean showAll) {
        List<ThemePoint> all = themes == null ? Collections.<ThemePoint>emptyList() : themes;
        List<ThemePoint> mine = new ArrayList<>();
        for (String l : myLabels) {
            for (ThemePoint t : all) {
                if (t.label.equals(l) && !mine.contains(t) && mine.size() < MINE) {
                    mine.add(t);
                }
            }
        }
        List<ThemePoint> largest = new ArrayList<>(all);
        Collections.sort(largest, (a, b) -> a.size != b.size ? Integer.compare(b.size, a.size) : Integer.compare(a.id, b.id));
        if (showAll) {
            return new ThemeMapLayout(Collections.<ThemePoint>emptyList(), all, mine,
                    largest.subList(0, Math.min(LABELS_ALL, largest.size())), true);
        }
        Set<ThemePoint> bubbles = new LinkedHashSet<>(mine);
        bubbles.addAll(largest.subList(0, Math.min(LARGEST, largest.size())));
        List<ThemePoint> labelled = mine.isEmpty() ? largest.subList(0, Math.min(LABELS_COLD, largest.size()))
                : mine.subList(0, Math.min(LABELS_MINE, mine.size()));
        return new ThemeMapLayout(new ArrayList<>(bubbles), Collections.<ThemePoint>emptyList(), mine, labelled, false);
    }

    /** Themes that can be tapped. */
    public List<ThemePoint> visible() {
        return showAll ? dots : bubbles;
    }
}
