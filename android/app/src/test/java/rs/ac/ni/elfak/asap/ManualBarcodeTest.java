package rs.ac.ni.elfak.asap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Vectors shared with the backend's BarcodeRulesTest where possible. */
public final class ManualBarcodeTest {

    private static void assertValid(String input, String value, String format) {
        ManualBarcode.Result r = ManualBarcode.parse(input);
        assertTrue(input, r.isValid());
        assertEquals(value, r.value);
        assertEquals(format, r.format);
    }

    private static void assertError(String input, ManualBarcode.Error error) {
        ManualBarcode.Result r = ManualBarcode.parse(input);
        assertFalse(input, r.isValid());
        assertEquals(error, r.error);
        assertNull(r.value);
        assertNull(r.format);
    }

    @Test
    public void infersFormatFromLength() {
        assertValid("3560070737048", "3560070737048", "EAN_13");
        assertValid("036000291452", "036000291452", "UPC_A");
        assertValid("73513537", "73513537", "EAN_8");
        assertValid("04963406", "04963406", "UPC_E"); // invalid as EAN-8, valid as UPC-E
    }

    @Test
    public void eightDigitsValidAsBothFormatsAreEan8() {
        assertValid("01234558", "01234558", "EAN_8"); // the backend's UPC-E vector is also a valid EAN-8
    }

    @Test
    public void stripsSpacesAndDashes() {
        assertValid(" 356 0070-737048 ", "3560070737048", "EAN_13");
    }

    @Test
    public void classifiesBarcodeLikeInputForTheCombinedField() {
        assertTrue(ManualBarcode.looksLikeBarcode("3560070737048"));
        assertTrue(ManualBarcode.looksLikeBarcode(" 356 0070-737048 "));
        assertTrue(ManualBarcode.looksLikeBarcode("123")); // goes to barcode validation: "enter 8, 12 or 13 digits"
        assertFalse(ManualBarcode.looksLikeBarcode("olive oil"));
        assertFalse(ManualBarcode.looksLikeBarcode("7up"));
        assertFalse(ManualBarcode.looksLikeBarcode(" - "));
        assertFalse(ManualBarcode.looksLikeBarcode(null));
    }

    @Test
    public void rejectsEmptyInput() {
        assertError(null, ManualBarcode.Error.EMPTY);
        assertError("  - ", ManualBarcode.Error.EMPTY);
    }

    @Test
    public void rejectsNonDigits() {
        assertError("35600707370A8", ManualBarcode.Error.NOT_DIGITS);
    }

    @Test
    public void rejectsUnsupportedLengths() {
        assertError("1234567", ManualBarcode.Error.INVALID_LENGTH);
        assertError("12345678901", ManualBarcode.Error.INVALID_LENGTH);
        assertError("12345678901234", ManualBarcode.Error.INVALID_LENGTH);
    }

    @Test
    public void rejectsWrongCheckDigits() {
        assertError("3560070737049", ManualBarcode.Error.INVALID_CHECK_DIGIT);
        assertError("036000291453", ManualBarcode.Error.INVALID_CHECK_DIGIT);
        assertError("73513538", ManualBarcode.Error.INVALID_CHECK_DIGIT); // neither EAN-8 nor UPC-E
        assertError("24963406", ManualBarcode.Error.INVALID_CHECK_DIGIT); // UPC-E number system must be 0 or 1
    }
}
