package rs.ac.ni.elfak.asap.backend.ai;

/**
 * First retrieval stage over the catalog embeddings (T-013/S3, D-051): the approximately {@code k} nearest products by
 * inner product (= cosine, vectors are L2-normalized). The exact hybrid scoring then reranks these candidates.
 */
public interface VectorIndex extends AutoCloseable {

    /** Catalog indices of up to {@code k} nearest products, nearest first. */
    int[] nearest(float[] query, int k);

    @Override
    default void close() {
    }
}
