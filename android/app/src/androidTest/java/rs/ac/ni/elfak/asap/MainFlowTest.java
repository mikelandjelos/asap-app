package rs.ac.ni.elfak.asap;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.hasSibling;
import static androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withContentDescription;
import static androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.startsWith;
import static androidx.test.espresso.matcher.ViewMatchers.isChecked;
import static androidx.test.espresso.matcher.ViewMatchers.isNotChecked;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static org.junit.Assert.assertEquals;

import android.content.Context;
import android.view.View;
import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.matcher.ViewMatchers.Visibility;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import mockwebserver3.Dispatcher;
import mockwebserver3.MockResponse;
import mockwebserver3.MockWebServer;
import mockwebserver3.RecordedRequest;
import org.hamcrest.Matcher;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Drives the real screens against a fake backend on the device loopback port the debug build calls
 * (127.0.0.1:8080). Fixtures are real /api/v2 responses captured from the backend, without image URLs.
 * The user's history file is backed up before each test and restored afterwards.
 */
@RunWith(AndroidJUnit4.class)
public final class MainFlowTest {

    private static final int PORT = 8080;
    private static final long TIMEOUT_MS = 10_000;
    private static final String NAME = "Petits pains grilles";
    private static final String FIRST_RESULT = "Biscottes Blé complet";
    private static final String THEME = "Cereals, oats & grains";
    private static final String RECENT_LABEL = NAME + " · Carrefour"; // Recent button: name · brand

    private MockWebServer server;
    private volatile String scanFixture = "scan_known.json";
    private volatile String searchFixture = "search_results.json";
    private File history;
    private File backup;
    private File ratings;
    private File ratingsBackup;
    private volatile String lastScanBody = "";

    @Before
    public void setUp() throws IOException {
        Context app = InstrumentationRegistry.getInstrumentation().getTargetContext();
        history = new File(app.getFilesDir(), "history.json");
        backup = new File(app.getFilesDir(), "history.json.uitest-backup");
        if (history.exists()) {
            move(history, backup);
        }
        ratings = new File(app.getFilesDir(), "ratings.json");
        ratingsBackup = new File(app.getFilesDir(), "ratings.json.uitest-backup");
        if (ratings.exists()) {
            move(ratings, ratingsBackup);
        }
        server = new MockWebServer();
        server.setDispatcher(new Dispatcher() {
            @Override
            public MockResponse dispatch(RecordedRequest request) {
                String path = request.getUrl().encodedPath();
                if (path.equals("/api/v2/catalog-map")) {
                    return json(fixture("catalog_map.json"));
                }
                if (path.equals("/api/v2/scan-queries")) {
                    lastScanBody = request.getBody() == null ? "" : request.getBody().utf8();
                    return json(fixture(scanFixture));
                }
                if (path.equals("/api/v2/search-queries")) {
                    return json(fixture(searchFixture));
                }
                return new MockResponse.Builder().code(404).build();
            }
        });
    }

    @After
    public void tearDown() throws IOException {
        server.close();
        if (history.exists() && !history.delete()) {
            throw new IOException("Cannot delete test history");
        }
        if (backup.exists()) {
            move(backup, history);
        }
        if (ratings.exists() && !ratings.delete()) {
            throw new IOException("Cannot delete test ratings");
        }
        if (ratingsBackup.exists()) {
            move(ratingsBackup, ratings);
        }
    }

    @Test
    public void knownProductShowsDetailsAndRecommendations() throws IOException {
        server.start(PORT);
        seedHistory();
        try (ActivityScenario<MainActivity> ignored = ActivityScenario.launch(MainActivity.class)) {
            openRecent();
            waitFor(allOf(withId(R.id.product_name), withText(NAME)));
            onView(withId(R.id.product_theme)).check(matches(withText(THEME)));
            onView(withId(R.id.results_title)).check(matches(withText(R.string.mode_similar)));
            onView(allOf(withText(FIRST_RESULT), isDescendantOfA(withId(R.id.results_list))))
                    .check(matches(withEffectiveVisibility(Visibility.VISIBLE)));
            // the reason line (D-046) is shown and read out with the card
            onView(withContentDescription("Rank 1: " + FIRST_RESULT + ", Ready meals. Similar to the scanned product. Double tap to open."))
                    .check(matches(isDisplayed()));
            onView(allOf(withId(R.id.result_reason), hasSibling(withText(FIRST_RESULT))))
                    .check(matches(withText(R.string.reason_similar_to_query)));
        }
    }

    @Test
    public void typedBarcodeOpensProduct() throws IOException {
        server.start(PORT);
        try (ActivityScenario<MainActivity> ignored = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.manual_input)).perform(typeText("3560070737048"), closeSoftKeyboard());
            onView(withId(R.id.manual_button)).perform(click());
            waitFor(allOf(withId(R.id.product_name), withText(NAME)));
        }
    }

    @Test
    public void typedBarcodeWithWrongCheckDigitShowsErrorAndSendsNothing() throws IOException {
        server.start(PORT);
        try (ActivityScenario<MainActivity> ignored = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.manual_input)).perform(typeText("3560070737049"), closeSoftKeyboard());
            onView(withId(R.id.manual_button)).perform(click());
            waitFor(withText(R.string.manual_error_check));
            assertEquals(0, server.getRequestCount());
        }
    }

    @Test
    public void searchByNameShowsResultsAndOpensOne() throws IOException {
        server.start(PORT);
        try (ActivityScenario<MainActivity> ignored = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.manual_input)).perform(typeText("energy drink"), closeSoftKeyboard());
            onView(withId(R.id.manual_button)).perform(click());
            waitFor(allOf(withId(R.id.results_title), withText("Results for “energy drink”")));
            onView(withId(R.id.product_card)).check(matches(withEffectiveVisibility(Visibility.GONE)));
            Matcher<View> first = allOf(withText("Red bull"), isDescendantOfA(withId(R.id.results_list)));
            onView(first).check(matches(isDisplayed()));
            onView(allOf(withId(R.id.result_reason), isDescendantOfA(withId(R.id.results_list)), isDisplayed()))
                    .check(doesNotExist()); // search results carry no reason
            onView(first).perform(click()); // the fake backend answers any barcode with the known fixture
            waitFor(allOf(withId(R.id.product_name), withText(NAME)));
            onView(withId(R.id.product_card)).check(matches(isDisplayed()));
        }
    }

    @Test
    public void searchWithoutCloseMatchesShowsAHelpfulMessage() throws IOException {
        searchFixture = "search_empty.json";
        server.start(PORT);
        try (ActivityScenario<MainActivity> ignored = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.manual_input)).perform(typeText("kafa"), closeSoftKeyboard());
            onView(withId(R.id.manual_button)).perform(click());
            waitFor(allOf(withId(R.id.state_title), withText("No close matches for “kafa”")));
            onView(withId(R.id.state_message)).check(matches(withText(R.string.search_empty_message)));
            onView(withId(R.id.state_retry)).check(matches(withEffectiveVisibility(Visibility.GONE)));
        }
    }

    @Test
    public void likeIsStoredOnTheDeviceAndSentWithTheNextRequest() throws IOException {
        server.start(PORT);
        seedHistory();
        try (ActivityScenario<MainActivity> ignored = ActivityScenario.launch(MainActivity.class)) {
            openRecent();
            waitFor(allOf(withId(R.id.product_name), withText(NAME)));
            onView(withId(R.id.product_like)).perform(click()); // the shown product itself
            onView(withId(R.id.product_like)).check(matches(isChecked()));
            onView(withId(R.id.product_dislike)).perform(click()); // switching to dislike replaces the like
            onView(withId(R.id.product_like)).check(matches(isNotChecked()));
            onView(withId(R.id.product_dislike)).check(matches(withContentDescription(startsWith("Disliked " + NAME))));
            Matcher<View> like = allOf(withId(R.id.result_like), isDescendantOfA(withContentDescription(startsWith("Rank 1: "))));
            onView(like).perform(scrollTo(), click());
            onView(like).check(matches(isChecked()));
            onView(like).check(matches(withContentDescription(startsWith("Liked " + FIRST_RESULT))));
            onView(allOf(withText(FIRST_RESULT), isDescendantOfA(withId(R.id.results_list)))).perform(scrollTo(), click());
            long deadline = System.currentTimeMillis() + TIMEOUT_MS;
            while (!lastScanBody.contains("LIKED") && System.currentTimeMillis() < deadline) {
                Thread.yield();
            }
            org.junit.Assert.assertTrue(lastScanBody, lastScanBody.contains("\"kind\":\"LIKED\""));
            org.junit.Assert.assertTrue(lastScanBody, lastScanBody.contains("off:3560070823291")); // the liked result's id
        }
    }

    @Test
    public void unknownProductShowsNotFoundState() throws IOException {
        scanFixture = "scan_unknown.json";
        server.start(PORT);
        seedHistory();
        try (ActivityScenario<MainActivity> ignored = ActivityScenario.launch(MainActivity.class)) {
            openRecent();
            waitFor(allOf(withId(R.id.state_title), withText(R.string.state_not_found_title)));
            onView(withId(R.id.product_block)).check(matches(withEffectiveVisibility(Visibility.GONE)));
            onView(withId(R.id.state_contribute)).check(matches(isDisplayed())); // invite to add it to OFF (S8)
            onView(withId(R.id.state_contribute_note)).check(matches(isDisplayed()));
        }
    }

    @Test
    public void inStoreCodeGetsNoOpenFoodFactsInvitation() throws IOException {
        scanFixture = "scan_unknown.json";
        server.start(PORT);
        try (ActivityScenario<MainActivity> ignored = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.manual_input)).perform(typeText("2000000000008"), closeSoftKeyboard());
            onView(withId(R.id.manual_button)).perform(click());
            waitFor(allOf(withId(R.id.state_title), withText(R.string.state_not_found_title)));
            onView(withId(R.id.state_contribute)).check(matches(withEffectiveVisibility(Visibility.GONE)));
        }
    }

    @Test
    public void backendDownThenTryAgainRecovers() throws IOException {
        seedHistory(); // server not started yet: the connection is refused
        try (ActivityScenario<MainActivity> ignored = ActivityScenario.launch(MainActivity.class)) {
            openRecent();
            waitFor(allOf(withId(R.id.state_title), withText(R.string.state_offline_title)));
            server.start(PORT);
            onView(withId(R.id.state_retry)).perform(click());
            waitFor(allOf(withId(R.id.product_name), withText(NAME)));
        }
    }

    @Test
    public void clearingHistoryEmptiesRecentAndHistory() throws IOException {
        server.start(PORT);
        seedHistory();
        try (ActivityScenario<MainActivity> ignored = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.nav_history)).perform(click());
            waitFor(allOf(withText(NAME), isDescendantOfA(withId(R.id.history_list))));
            onView(withId(R.id.history_clear)).perform(click());
            onView(withText(R.string.history_clear_confirm)).inRoot(isDialog()).perform(click());
            waitFor(withId(R.id.history_empty));
            onView(withId(R.id.nav_scan)).perform(click());
            waitFor(withId(R.id.recent_empty));
        }
    }

    @Test
    public void analyticsShowsMapAndThemes() throws IOException {
        server.start(PORT);
        seedHistory();
        try (ActivityScenario<MainActivity> ignored = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.nav_analytics)).perform(click());
            waitFor(withId(R.id.theme_map));
            onView(withId(R.id.map_title)).check(matches(isDisplayed()));
            onView(allOf(withText(THEME + " · 1"), isDescendantOfA(withId(R.id.themes_list)))) // theme · views
                    .check(matches(withEffectiveVisibility(Visibility.VISIBLE)));
        }
    }

    // --- helpers ---

    /** One catalog product viewed a minute ago, in the shape HistoryStore persists. */
    private void seedHistory() throws IOException {
        long at = System.currentTimeMillis() - 60_000;
        String json = "[{\"id\":\"uitest-1\",\"productId\":\"off:3560070737048\",\"occurredAtMs\":" + at
                + ",\"barcodeValue\":\"3560070737048\",\"barcodeFormat\":\"EAN_13\",\"name\":\"" + NAME
                + "\",\"brand\":\"Carrefour\",\"themeLabel\":\"" + THEME + "\",\"themeId\":25"
                + ",\"x\":0.016781,\"y\":0.063992,\"source\":\"catalog\"}]";
        try (FileOutputStream out = new FileOutputStream(history)) {
            out.write(json.getBytes(StandardCharsets.UTF_8));
        }
    }

    private static void move(File from, File to) throws IOException {
        if (to.exists() && !to.delete() || !from.renameTo(to)) {
            throw new IOException("Cannot move " + from + " to " + to);
        }
    }

    private void openRecent() {
        Matcher<View> item = allOf(withText(RECENT_LABEL), isDescendantOfA(withId(R.id.recent_list)));
        waitFor(item);
        onView(item).perform(click());
    }

    /** Polls until the view is displayed: network callbacks are not tracked by Espresso's idling. */
    private static void waitFor(Matcher<View> matcher) {
        long deadline = System.currentTimeMillis() + TIMEOUT_MS;
        while (true) {
            try {
                onView(matcher).check(matches(isDisplayed()));
                return;
            } catch (RuntimeException | AssertionError e) {
                if (System.currentTimeMillis() > deadline) {
                    throw e;
                }
                try {
                    Thread.sleep(100);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw e;
                }
            }
        }
    }

    private static MockResponse json(String body) {
        return new MockResponse.Builder().code(200).addHeader("Content-Type", "application/json").body(body).build();
    }

    private static String fixture(String name) {
        try (InputStream in = InstrumentationRegistry.getInstrumentation().getContext().getAssets()
                .open("fixtures/" + name)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            for (int n; (n = in.read(buf)) > 0; ) {
                out.write(buf, 0, n);
            }
            return out.toString("UTF-8");
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
