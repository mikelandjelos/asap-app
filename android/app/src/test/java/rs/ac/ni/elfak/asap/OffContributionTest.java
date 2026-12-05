package rs.ac.ni.elfak.asap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public final class OffContributionTest {

    @Test
    public void realProductsGetTheAddFormLink() {
        assertEquals("https://world.openfoodfacts.org/cgi/product.pl?type=add&code=5060466511552",
                OffContribution.addUrl("5060466511552", "EAN_13"));
        assertEquals(OffContribution.ADD_URL + "036000291452", OffContribution.addUrl("036000291452", "UPC_A"));
        assertEquals(OffContribution.ADD_URL + "80053835", OffContribution.addUrl("80053835", "EAN_8"));
        assertEquals(OffContribution.ADD_URL + "04963406", OffContribution.addUrl("04963406", "UPC_E"));
    }

    @Test
    public void inStoreAndMalformedCodesGetNoLink() {
        assertNull(OffContribution.addUrl("2000000000008", "EAN_13")); // in-store code
        assertNull(OffContribution.addUrl("0412345678903", "EAN_13"));
        assertNull(OffContribution.addUrl("212345678906", "UPC_A"));
        assertNull(OffContribution.addUrl("01234565", "EAN_8"));
        assertNull(OffContribution.addUrl("12a4", "EAN_13"));
        assertNull(OffContribution.addUrl("5060466511552", null));
        assertNull(OffContribution.addUrl("5060466511552", "QR_CODE"));
    }
}
