package rs.ac.ni.elfak.asap.history;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import com.squareup.moshi.Types;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.UUID;
import okio.BufferedSource;
import okio.Okio;
import rs.ac.ni.elfak.asap.network.V2ApiModels;

/**
 * Device-owned bounded history of {@code PRODUCT_VIEWED} events (DOMAIN_MODEL.md, D-038), plus on-device ratings
 * ({@code LIKED} / {@code DISLIKED}, one per product, T-012/S7c, D-047) kept in a separate sibling file
 * {@code ratings.json} with the same bounds.
 * Stored only in app-private storage; newest first; at most {@value #MAX_ENTRIES} entries and
 * {@value #MAX_AGE_DAYS} days. Display fields (name, theme, map position) never leave the device; requests carry
 * only event id, product id, kind and time.
 */
public final class HistoryStore {

    public static final int MAX_ENTRIES = 50;
    public static final int MAX_AGE_DAYS = 90;
    public static final int REQUEST_WINDOW = 20;
    private static final long DAY_MS = 24L * 60 * 60 * 1000;

    /** One viewed known product with local display fields. */
    public static final class Entry {
        public String id;
        public String productId;
        public long occurredAtMs;
        public String barcodeValue;
        public String barcodeFormat;
        public String name;
        public String brand;
        public String themeLabel;
        public int themeId;
        public double x;
        public double y;
        /** "catalog", "open_food_facts", "upcitemdb", ... (display only). */
        public String source;
        public String imageUrl;
    }

    /** The current rating of one product. */
    public static final class Rating {
        public String id;
        public String productId;
        public String kind;
        public long occurredAtMs;
    }

    public interface Clock {
        long nowMs();
    }

    public interface IdSource {
        String next();
    }

    private final File file;
    private final Clock clock;
    private final IdSource ids;
    private final JsonAdapter<List<Entry>> adapter;
    private List<Entry> entries;
    private final File ratingsFile;
    private final JsonAdapter<List<Rating>> ratingsAdapter;
    private List<Rating> ratings;

    public HistoryStore(File file, Clock clock, IdSource ids) {
        this.file = file;
        this.clock = clock;
        this.ids = ids;
        this.adapter = new Moshi.Builder().build().adapter(Types.newParameterizedType(List.class, Entry.class));
        this.entries = load();
        this.ratingsFile = new File(file.getParentFile(), "ratings.json");
        this.ratingsAdapter = new Moshi.Builder().build().adapter(Types.newParameterizedType(List.class, Rating.class));
        this.ratings = loadRatings();
    }

    private List<Rating> loadRatings() {
        if (!ratingsFile.exists()) {
            return new ArrayList<>();
        }
        try (BufferedSource source = Okio.buffer(Okio.source(ratingsFile))) {
            List<Rating> loaded = ratingsAdapter.fromJson(source);
            return pruneRatings(loaded == null ? new ArrayList<Rating>() : new ArrayList<>(loaded));
        } catch (IOException | RuntimeException e) {
            return new ArrayList<>(); // unreadable ratings are discarded, never guessed
        }
    }

    private List<Rating> pruneRatings(List<Rating> list) {
        long cutoff = clock.nowMs() - MAX_AGE_DAYS * DAY_MS;
        List<Rating> kept = new ArrayList<>();
        for (Rating r : list) {
            if (r != null && r.productId != null && ("LIKED".equals(r.kind) || "DISLIKED".equals(r.kind))
                    && r.occurredAtMs >= cutoff && kept.size() < MAX_ENTRIES) {
                kept.add(r);
            }
        }
        return kept;
    }

    /** A new event time, strictly after every stored view and rating (requests need strictly descending times). */
    private long nextTime() {
        long t = clock.nowMs();
        if (!entries.isEmpty()) {
            t = Math.max(t, entries.get(0).occurredAtMs + 1);
        }
        if (ratings != null && !ratings.isEmpty()) {
            t = Math.max(t, ratings.get(0).occurredAtMs + 1);
        }
        return t;
    }

    /** "LIKED", "DISLIKED" or null. */
    public synchronized String rating(String productId) {
        for (Rating r : ratings) {
            if (r.productId.equals(productId)) {
                return r.kind;
            }
        }
        return null;
    }

    /** Sets ({@code LIKED} / {@code DISLIKED}) or removes ({@code null}) the product's rating; the newest replaces any older. */
    public synchronized void rate(String productId, String kind) {
        List<Rating> next = new ArrayList<>();
        if (kind != null) {
            Rating r = new Rating();
            r.id = ids.next();
            r.productId = productId;
            r.kind = kind;
            r.occurredAtMs = nextTime();
            next.add(r);
        }
        for (Rating r : ratings) {
            if (!r.productId.equals(productId)) {
                next.add(r);
            }
        }
        ratings = pruneRatings(next);
        write(ratingsFile, ratingsAdapter.toJson(ratings));
    }

    public static HistoryStore create(File dir) {
        return new HistoryStore(new File(dir, "history.json"), System::currentTimeMillis, () -> UUID.randomUUID().toString());
    }

    private List<Entry> load() {
        if (!file.exists()) {
            return new ArrayList<>();
        }
        try (BufferedSource source = Okio.buffer(Okio.source(file))) {
            List<Entry> loaded = adapter.fromJson(source);
            return prune(loaded == null ? new ArrayList<Entry>() : new ArrayList<>(loaded));
        } catch (IOException | RuntimeException e) {
            return new ArrayList<>(); // unreadable history is discarded, never guessed
        }
    }

    private List<Entry> prune(List<Entry> list) {
        long cutoff = clock.nowMs() - MAX_AGE_DAYS * DAY_MS;
        List<Entry> kept = new ArrayList<>();
        for (Entry e : list) {
            if (e != null && e.productId != null && e.occurredAtMs >= cutoff && kept.size() < MAX_ENTRIES) {
                kept.add(e);
            }
        }
        return kept;
    }

    /** Records that a known product was displayed; returns the stored entry. */
    public synchronized Entry recordView(V2ApiModels.ProductData product) {
        Entry e = new Entry();
        e.id = ids.next();
        e.productId = product.id;
        e.occurredAtMs = nextTime();
        e.barcodeValue = product.barcode.value;
        e.barcodeFormat = product.barcode.format;
        e.name = product.name;
        e.brand = product.brand;
        e.themeLabel = product.theme.label;
        e.themeId = product.theme.id;
        e.x = product.mapPosition.x;
        e.y = product.mapPosition.y;
        e.source = product.provenance == null ? null
                : "EXTERNAL_PROVIDER".equals(product.provenance.type) ? product.provenance.source : "catalog";
        e.imageUrl = product.imageUrl;
        List<Entry> next = new ArrayList<>();
        next.add(e);
        next.addAll(entries);
        entries = prune(next);
        save();
        return e;
    }

    /** Newest-first entries for display. */
    public synchronized List<Entry> entries() {
        entries = prune(entries);
        return Collections.unmodifiableList(new ArrayList<>(entries));
    }

    /**
     * The newest {@value #REQUEST_WINDOW} views plus the newest {@value #REQUEST_WINDOW} ratings in the v2 request shape,
     * merged newest first (strictly descending times).
     */
    public synchronized List<V2ApiModels.HistoryEvent> requestContext() {
        List<Entry> views = entries();
        ratings = pruneRatings(ratings);
        List<V2ApiModels.HistoryEvent> out = new ArrayList<>();
        int v = 0;
        int r = 0;
        int vMax = Math.min(REQUEST_WINDOW, views.size());
        int rMax = Math.min(REQUEST_WINDOW, ratings.size());
        while (v < vMax || r < rMax) {
            boolean takeRating = v == vMax || (r < rMax && ratings.get(r).occurredAtMs > views.get(v).occurredAtMs);
            if (takeRating) {
                Rating x = ratings.get(r++);
                out.add(new V2ApiModels.HistoryEvent(x.id, x.productId, x.kind, iso(x.occurredAtMs)));
            } else {
                Entry e = views.get(v++);
                out.add(new V2ApiModels.HistoryEvent(e.id, e.productId, iso(e.occurredAtMs)));
            }
        }
        return out;
    }

    /** Clears views and ratings. */
    public synchronized void clear() {
        entries = new ArrayList<>();
        if (file.exists() && !file.delete()) {
            save();
        }
        ratings = new ArrayList<>();
        if (ratingsFile.exists() && !ratingsFile.delete()) {
            write(ratingsFile, ratingsAdapter.toJson(ratings));
        }
    }

    private void save() {
        write(file, adapter.toJson(entries));
    }

    private static void write(File target, String json) {
        File tmp = new File(target.getPath() + ".tmp");
        try (FileOutputStream out = new FileOutputStream(tmp)) {
            out.write(json.getBytes(Charset.forName("UTF-8")));
        } catch (IOException e) {
            return;
        }
        if (!tmp.renameTo(target)) {
            tmp.delete();
        }
    }

    static String iso(long ms) {
        SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.ROOT);
        f.setTimeZone(TimeZone.getTimeZone("UTC"));
        return f.format(new Date(ms));
    }
}
