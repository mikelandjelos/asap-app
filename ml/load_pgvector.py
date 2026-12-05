"""Load the current runtime bundle's e5 embeddings into pgvector with an HNSW index (T-013/S3, D-051).

The database is the backend's first retrieval stage (approximate nearest neighbours); the exact in-memory hybrid
scoring reranks its candidates. The table is tagged with the bundle version so the backend refuses a stale load.
Usage: .venv/bin/python ml/load_pgvector.py [--dsn postgresql://asap:asap-local@127.0.0.1:5433/asap] [--bundle DIR]
"""
import argparse
import json
import time
from pathlib import Path

import numpy as np
import psycopg

ROOT = Path(__file__).resolve().parents[1]
HNSW = {"m": 16, "ef_construction": 64}  # pgvector defaults, kept unless notebook 07's rule fails


def bundle_dir(arg):
    if arg:
        return Path(arg)
    root = ROOT / "data/processed/bundle"
    return root / (root / "CURRENT").read_text().strip()


def load(dsn, bundle):
    manifest = json.loads((bundle / "manifest.json").read_text())
    n, dim = manifest["products"], manifest["dim"]
    E = np.fromfile(bundle / "embeddings.f32", dtype="<f4").reshape(n, dim)
    ids = [json.loads(line)["id"] for line in (bundle / "catalog.jsonl").read_text(encoding="utf-8").splitlines()]
    assert len(ids) == n
    t0 = time.perf_counter()
    with psycopg.connect(dsn, autocommit=True) as conn:
        conn.execute("CREATE EXTENSION IF NOT EXISTS vector")
        conn.execute("DROP TABLE IF EXISTS product_vectors")
        conn.execute(f"CREATE TABLE product_vectors (idx integer PRIMARY KEY, id text NOT NULL, embedding vector({dim}) NOT NULL)")
        with conn.cursor().copy("COPY product_vectors (idx, id, embedding) FROM STDIN") as copy:
            for i in range(n):
                copy.write_row((i, ids[i], "[" + ",".join(f"{x:.7g}" for x in E[i]) + "]"))
        # Vectors are L2-normalized, so inner product = cosine; <#> is the negated inner product.
        conn.execute(f"CREATE INDEX product_vectors_hnsw ON product_vectors USING hnsw (embedding vector_ip_ops) "
                     f"WITH (m = {HNSW['m']}, ef_construction = {HNSW['ef_construction']})")
        conn.execute("CREATE TABLE IF NOT EXISTS bundle_info (key text PRIMARY KEY, value text NOT NULL)")
        conn.execute("INSERT INTO bundle_info VALUES ('version', %s), ('products', %s) "
                     "ON CONFLICT (key) DO UPDATE SET value = EXCLUDED.value", (manifest["version"], str(n)))
        conn.execute("ANALYZE product_vectors")
    print(json.dumps({"version": manifest["version"], "products": n, "dim": dim, "hnsw": HNSW,
                      "load_s": round(time.perf_counter() - t0, 1)}))


if __name__ == "__main__":
    ap = argparse.ArgumentParser()
    ap.add_argument("--dsn", default="postgresql://asap:asap-local@127.0.0.1:5433/asap")
    ap.add_argument("--bundle")
    a = ap.parse_args()
    load(a.dsn, bundle_dir(a.bundle))
