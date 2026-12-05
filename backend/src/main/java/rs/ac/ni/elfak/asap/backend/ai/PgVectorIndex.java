package rs.ac.ni.elfak.asap.backend.ai;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * pgvector HNSW search (D-051). The table is loaded by {@code ml/load_pgvector.py} and tagged with the bundle version;
 * a load from another bundle is refused at startup, because indices would point at the wrong products.
 */
public final class PgVectorIndex implements VectorIndex {

    private static final String QUERY = "SELECT idx FROM product_vectors ORDER BY embedding <#> ?::vector LIMIT ?";

    private final HikariDataSource pool;

    public PgVectorIndex(String url, String user, String password, int efSearch, String bundleVersion, int products) {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(url);
        config.setUsername(user);
        config.setPassword(password);
        config.setMaximumPoolSize(4);
        config.setPoolName("asap-vectordb");
        // HNSW returns at most ef_search rows, so it must be at least the candidate count.
        config.setConnectionInitSql("SET hnsw.ef_search = " + efSearch);
        this.pool = new HikariDataSource(config);
        Map<String, String> info = info();
        if (!bundleVersion.equals(info.get("version")) || !String.valueOf(products).equals(info.get("products"))) {
            pool.close();
            throw new IllegalStateException("Vector database holds bundle " + info.get("version") + " (" + info.get("products")
                    + " products), backend loaded " + bundleVersion + " (" + products + "); run ml/load_pgvector.py");
        }
    }

    private Map<String, String> info() {
        Map<String, String> out = new HashMap<>();
        try (Connection c = pool.getConnection();
                PreparedStatement s = c.prepareStatement("SELECT key, value FROM bundle_info");
                ResultSet r = s.executeQuery()) {
            while (r.next()) {
                out.put(r.getString(1), r.getString(2));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Vector database not ready; run ml/load_pgvector.py", e);
        }
        return out;
    }

    @Override
    public int[] nearest(float[] query, int k) {
        try (Connection c = pool.getConnection(); PreparedStatement s = c.prepareStatement(QUERY)) {
            s.setString(1, literal(query));
            s.setInt(2, k);
            int[] out = new int[k];
            int n = 0;
            try (ResultSet r = s.executeQuery()) {
                while (r.next()) {
                    out[n++] = r.getInt(1);
                }
            }
            return java.util.Arrays.copyOf(out, n);
        } catch (SQLException e) {
            throw new IllegalStateException("Vector database query failed", e);
        }
    }

    static String literal(float[] v) {
        StringBuilder sb = new StringBuilder(v.length * 12).append('[');
        for (int i = 0; i < v.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(v[i]);
        }
        return sb.append(']').toString();
    }

    @Override
    public void close() {
        pool.close();
    }
}
