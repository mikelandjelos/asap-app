package rs.ac.ni.elfak.asap;

/**
 * Validates a typed barcode and infers its format from the length (T-012/S4). Check-digit and UPC-E rules
 * mirror the backend's {@code BarcodeRules}; the backend still re-validates every request.
 * 13 digits → EAN-13, 12 → UPC-A, 8 → EAN-8 if its check digit is valid, otherwise UPC-E.
 */
public final class ManualBarcode {

    public enum Error { EMPTY, NOT_DIGITS, INVALID_LENGTH, INVALID_CHECK_DIGIT }

    /** Either a value with its contract format, or an error. */
    public static final class Result {
        public final String value;
        public final String format;
        public final Error error;

        private Result(String value, String format, Error error) {
            this.value = value;
            this.format = format;
            this.error = error;
        }

        public boolean isValid() {
            return error == null;
        }
    }

    private ManualBarcode() {
    }

    /** True when the input has a digit and only digits, spaces and dashes: the Scan field treats it as a barcode. */
    public static boolean looksLikeBarcode(String input) {
        if (input == null) {
            return false;
        }
        boolean digit = false;
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (c >= '0' && c <= '9') {
                digit = true;
            } else if (c != '-' && !Character.isWhitespace(c)) {
                return false;
            }
        }
        return digit;
    }

    public static Result parse(String input) {
        String value = input == null ? "" : input.replaceAll("[\\s-]", "");
        if (value.isEmpty()) {
            return error(Error.EMPTY);
        }
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c < '0' || c > '9') {
                return error(Error.NOT_DIGITS);
            }
        }
        switch (value.length()) {
            case 13:
                return moduloTen(value) ? ok(value, "EAN_13") : error(Error.INVALID_CHECK_DIGIT);
            case 12:
                return moduloTen(value) ? ok(value, "UPC_A") : error(Error.INVALID_CHECK_DIGIT);
            case 8:
                if (moduloTen(value)) {
                    return ok(value, "EAN_8");
                }
                return validUpcE(value) ? ok(value, "UPC_E") : error(Error.INVALID_CHECK_DIGIT);
            default:
                return error(Error.INVALID_LENGTH);
        }
    }

    private static boolean validUpcE(String value) {
        char numberSystem = value.charAt(0);
        if (numberSystem != '0' && numberSystem != '1') {
            return false;
        }
        String d = value.substring(1, 7);
        char compression = d.charAt(5);
        String body;
        switch (compression) {
            case '0':
            case '1':
            case '2':
                body = "" + numberSystem + d.substring(0, 2) + compression + "0000" + d.substring(2, 5);
                break;
            case '3':
                body = "" + numberSystem + d.substring(0, 3) + "00000" + d.substring(3, 5);
                break;
            case '4':
                body = "" + numberSystem + d.substring(0, 4) + "00000" + d.charAt(4);
                break;
            default:
                body = "" + numberSystem + d.substring(0, 5) + "0000" + compression;
                break;
        }
        return moduloTen(body + value.charAt(7));
    }

    private static boolean moduloTen(String value) {
        int sum = 0;
        int positionFromRight = 1;
        for (int i = value.length() - 2; i >= 0; i--, positionFromRight++) {
            sum += (value.charAt(i) - '0') * (positionFromRight % 2 == 1 ? 3 : 1);
        }
        return (10 - sum % 10) % 10 == value.charAt(value.length() - 1) - '0';
    }

    private static Result ok(String value, String format) {
        return new Result(value, format, null);
    }

    private static Result error(Error error) {
        return new Result(null, null, error);
    }
}
