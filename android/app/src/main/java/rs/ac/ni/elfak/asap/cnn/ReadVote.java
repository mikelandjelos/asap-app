package rs.ac.ni.elfak.asap.cnn;

import java.util.LinkedHashSet;
import java.util.Set;
import rs.ac.ni.elfak.asap.ManualBarcode;

/**
 * Notebook 09's "vote" rule for two decoders on one crop: a value both agree on wins; otherwise a single
 * unambiguous value is accepted; conflicting values are rejected. Values are compared as GTIN-13, so UPC-A
 * "036000291452" and EAN-13 "0036000291452" agree. Only check-digit-valid EAN/UPC values take part.
 */
public final class ReadVote {

    private ReadVote() {
    }

    public static String normalize(String value) {
        return value != null && value.length() == 12 ? "0" + value : value;
    }

    /** @return the accepted value (as the first decoder that read it reported it), or null */
    public static String vote(Iterable<String> first, Iterable<String> second) {
        Set<String> a = valid(first), b = valid(second);
        Set<String> agreed = new LinkedHashSet<>(a);
        agreed.retainAll(b);
        if (agreed.size() == 1) {
            return original(agreed.iterator().next(), first, second);
        }
        Set<String> all = new LinkedHashSet<>(a);
        all.addAll(b);
        return all.size() == 1 ? original(all.iterator().next(), first, second) : null;
    }

    private static Set<String> valid(Iterable<String> values) {
        Set<String> out = new LinkedHashSet<>();
        for (String v : values) {
            if (v != null && ManualBarcode.parse(v).isValid()) {
                out.add(normalize(v));
            }
        }
        return out;
    }

    private static String original(String normalized, Iterable<String> first, Iterable<String> second) {
        for (Iterable<String> list : java.util.Arrays.asList(first, second)) {
            for (String v : list) {
                if (normalized.equals(normalize(v))) {
                    return v;
                }
            }
        }
        return normalized;
    }

    /**
     * Accepts a value read in at least 2 of the last {@link #WINDOW} frames when no other value was read in that window.
     * Phone logs (T-015/C2) showed correct reads separated by empty frames at ≈ 8 frames/s, while ghost reads did not
     * repeat; "two consecutive frames" rejected such products.
     */
    public static final class Confirmer {
        static final int WINDOW = 5;
        private final java.util.ArrayDeque<String> recent = new java.util.ArrayDeque<>();

        /** @param value this frame's accepted value, or null; @return the confirmed value, or null */
        public String offer(String value) {
            recent.addLast(value == null ? "" : normalize(value));
            if (recent.size() > WINDOW) {
                recent.removeFirst();
            }
            if (value == null) {
                return null;
            }
            String v = normalize(value);
            int same = 0;
            for (String r : recent) {
                if (r.isEmpty()) {
                    continue;
                }
                if (!r.equals(v)) {
                    return null;  // conflicting read in the window
                }
                same++;
            }
            return same >= 2 ? value : null;
        }
    }
}
