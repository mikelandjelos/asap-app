package rs.ac.ni.elfak.asap;

/**
 * Link for adding an unknown product to Open Food Facts (T-012/S8). OFF's add form asks the person to sign in with a
 * free OFF account, then opens for this barcode. In-store / restricted-circulation codes get no link: they are not
 * real products and the backend never sends them out (mirrors the backend's {@code SourceTypes.restricted}).
 */
public final class OffContribution {

    static final String ADD_URL = "https://world.openfoodfacts.org/cgi/product.pl?type=add&code=";

    private OffContribution() {
    }

    /** The add-product URL, or null when the code is restricted, malformed or its format unknown. */
    public static String addUrl(String value, String format) {
        if (value == null || format == null || value.isEmpty()) {
            return null;
        }
        for (int i = 0; i < value.length(); i++) {
            if (value.charAt(i) < '0' || value.charAt(i) > '9') {
                return null;
            }
        }
        return restricted(value, format) ? null : ADD_URL + value;
    }

    static boolean restricted(String v, String format) {
        switch (format) {
            case "EAN_13":
                return v.charAt(0) == '2' || v.startsWith("02") || v.startsWith("04");
            case "UPC_A":
                return v.charAt(0) == '2' || v.charAt(0) == '4';
            case "EAN_8":
                return v.charAt(0) == '0' || v.charAt(0) == '2';
            case "UPC_E":
                return false;
            default:
                return true;
        }
    }
}
