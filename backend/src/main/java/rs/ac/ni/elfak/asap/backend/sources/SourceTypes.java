package rs.ac.ni.elfak.asap.backend.sources;

import java.time.Duration;
import java.util.List;
import rs.ac.ni.elfak.asap.backend.barcode.Barcode;

/** Shared types of the product source router (AI_MVP_DESIGN §2, D-029). */
public final class SourceTypes {

    private SourceTypes() {
    }

    /** Minimal HTTP seam so adapters are testable without the network. */
    public interface HttpFetcher {
        Response get(String url, Duration timeout) throws java.io.IOException, InterruptedException;
    }

    public record Response(int status, String contentType, String body) {
    }

    /** One external or local product source. Adapters never invent fields. */
    public interface ProductSource {
        String id();

        /** Whether normalized results may be cached (licence/terms, D-029). */
        boolean cacheable();

        Lookup lookup(Barcode barcode, Duration timeout);
    }

    /** Partial normalized record from one source; blank fields are absent ({@code null}). */
    public record SourceRecord(
            String source,
            String name,
            String brand,
            String category,
            List<String> categoryTags,
            String labels,
            String description,
            String imageUrl) {

        public SourceRecord {
            categoryTags = categoryTags == null ? List.of() : List.copyOf(categoryTags);
        }
    }

    public sealed interface Lookup permits Found, NotFound, Unavailable {
    }

    public record Found(SourceRecord record) implements Lookup {
    }

    public record NotFound() implements Lookup {
    }

    /** Transport failure, 5xx, unexpected body, rate limit, quota or open circuit; never treated as "unknown". */
    public record Unavailable(String reason) implements Lookup {
    }

    private static final List<String> IMAGE_HOSTS = List.of("https://images.openfoodfacts.org/",
            "https://images.openbeautyfacts.org/", "https://images.openpetfoodfacts.org/", "https://images.openproductsfacts.org/",
            "https://static.openfoodfacts.org/");

    /** Only HTTPS images from the Open Food Facts family (CC BY-SA) are passed to clients. */
    public static String allowedImage(String url) {
        if (url == null) {
            return null;
        }
        for (String host : IMAGE_HOSTS) {
            if (url.startsWith(host)) {
                return url;
            }
        }
        return null;
    }

    static String blankToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = java.text.Normalizer.normalize(value.strip(), java.text.Normalizer.Form.NFC);
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static final java.util.regex.Pattern HIDDEN_ELEMENTS =
            java.util.regex.Pattern.compile("(?is)<(script|style)\\b[^>]*>.*?</\\1\\s*>");
    private static final java.util.regex.Pattern COMMENTS = java.util.regex.Pattern.compile("(?s)<!--.*?-->");
    private static final java.util.regex.Pattern TAGS = java.util.regex.Pattern.compile("<[a-zA-Z/!][^>]*>");
    private static final java.util.regex.Pattern ENTITIES =
            java.util.regex.Pattern.compile("&(#[0-9]{1,7}|#[xX][0-9a-fA-F]{1,6}|amp|lt|gt|quot|apos|nbsp);");
    private static final java.util.regex.Pattern WHITESPACE = java.util.regex.Pattern.compile("[\\s\\u00A0]+");

    /**
     * Provider free text (e.g. UPCitemdb descriptions) can be raw HTML: drops tags, script/style contents
     * and comments, decodes common entities and collapses whitespace. Blank results are {@code null}.
     */
    public static String plainText(String value) {
        if (value == null) {
            return null;
        }
        String s = value;
        if (s.indexOf('<') >= 0) {
            s = HIDDEN_ELEMENTS.matcher(s).replaceAll(" ");
            s = COMMENTS.matcher(s).replaceAll(" ");
            s = TAGS.matcher(s).replaceAll(" ");
        }
        if (s.indexOf('&') >= 0) {
            s = ENTITIES.matcher(s).replaceAll(m -> java.util.regex.Matcher.quoteReplacement(decodeEntity(m.group(1))));
        }
        return blankToNull(WHITESPACE.matcher(s).replaceAll(" "));
    }

    private static String decodeEntity(String entity) {
        switch (entity) {
            case "amp": return "&";
            case "lt": return "<";
            case "gt": return ">";
            case "quot": return "\"";
            case "apos": return "'";
            case "nbsp": return " ";
            default:
                break;
        }
        boolean hex = entity.charAt(1) == 'x' || entity.charAt(1) == 'X';
        int cp = Integer.parseInt(entity.substring(hex ? 2 : 1), hex ? 16 : 10);
        if (cp == 0xA0) {
            return " ";
        }
        return Character.isValidCodePoint(cp) && cp != 0 ? new String(Character.toChars(cp)) : "&" + entity + ";";
    }

    /** UPC-E (8 digits, number system 0/1) to UPC-A, keeping the check digit. */
    public static String upcEToUpcA(String upcE) {
        char ns = upcE.charAt(0);
        String d = upcE.substring(1, 7);
        char check = upcE.charAt(7);
        String body = switch (d.charAt(5)) {
            case '0', '1', '2' -> d.substring(0, 2) + d.charAt(5) + "0000" + d.substring(2, 5);
            case '3' -> d.substring(0, 3) + "00000" + d.substring(3, 5);
            case '4' -> d.substring(0, 4) + "00000" + d.charAt(4);
            default -> d.substring(0, 5) + "0000" + d.charAt(5);
        };
        return ns + body + check;
    }

    /** In-store / restricted-circulation codes are never sent to external providers (I1/T-009 rule). */
    public static boolean restricted(Barcode barcode) {
        String v = barcode.value();
        return switch (barcode.format()) {
            case EAN_13 -> v.charAt(0) == '2' || v.startsWith("02") || v.startsWith("04");
            case UPC_A -> v.charAt(0) == '2' || v.charAt(0) == '4';
            case EAN_8 -> v.charAt(0) == '0' || v.charAt(0) == '2';
            case UPC_E -> false;
        };
    }
}
