"""History profile, personalized scoring and MMR shared by notebook 03 and the backend spec (T-011/S5)."""
import numpy as np

from .retrieval import normalize

MIN_DISTINCT = 3  # readiness threshold: fewer distinct known products -> COLD_START


def recency_weights(n, half_life):
    """w_i = 0.5^(i/H), i = 0 for the newest event; H = inf gives uniform weights."""
    i = np.arange(n, dtype=np.float32)
    return np.ones(n, np.float32) if np.isinf(half_life) else 0.5 ** (i / half_life)


def readiness(history_idx):
    return "SUFFICIENT" if len(set(history_idx)) >= MIN_DISTINCT else "COLD_START"


def centroid_profile(E, history_idx, half_life):
    w = recency_weights(len(history_idx), half_life)
    return normalize((w[:, None] * E[history_idx]).sum(0, keepdims=True))[0]


def multi_interest_profile(E, history_idx, half_life, clusters, query_vec):
    """Group history by type cluster; return the interest centroid closest to the query."""
    w = recency_weights(len(history_idx), half_life)
    labels = clusters[history_idx]
    cents = [normalize((w[labels == c, None] * E[np.asarray(history_idx)[labels == c]]).sum(0, keepdims=True))[0]
             for c in np.unique(labels)]
    cents = np.stack(cents)
    return cents[np.argmax(cents @ query_vec)]


def personalized_scores(relevance, E, profile, beta):
    """s(x) = (1-beta) * r(q, x) + beta * cos(p, x)."""
    return (1 - beta) * relevance + beta * (E @ profile)


def candidates(scores, exclude, pool=50):
    s = scores.copy()
    s[list(exclude)] = -np.inf
    pool = min(pool, int(np.isfinite(s).sum()))
    idx = np.argpartition(-s, pool - 1)[:pool] if pool < len(s) else np.arange(len(s))
    idx = idx[np.isfinite(s[idx])]
    return idx[np.lexsort((idx, -s[idx]))]


def mmr(cand, scores, E, lam, n=10):
    """Greedy MMR: argmax lam*s(x) - (1-lam)*max_{y in S} cos(x, y). lam = 1 reproduces relevance order."""
    cand = list(cand)
    chosen = []
    sim = E[cand] @ E[cand].T
    max_sim = np.full(len(cand), -np.inf)
    rel = scores[cand]
    remaining = np.ones(len(cand), bool)
    for _ in range(min(n, len(cand))):
        penalty = np.where(np.isfinite(max_sim), max_sim, 0.0)
        val = np.where(remaining, lam * rel - (1 - lam) * penalty, -np.inf)
        j = int(np.argmax(val))  # ties -> lowest position = higher relevance rank
        chosen.append(cand[j])
        remaining[j] = False
        max_sim = np.maximum(max_sim, sim[j])
    return np.array(chosen)


def ild(items, E):
    """Intra-list diversity: 1 - mean pairwise cosine."""
    if len(items) < 2:
        return 0.0
    s = E[items] @ E[items].T
    m = len(items)
    return float(1 - (s.sum() - np.trace(s)) / (m * (m - 1)))


def graded_ndcg(ranked, grades, k=10):
    """Graded nDCG@k with gain 2^g - 1; `grades` is an int array over the whole catalog."""
    g = grades[np.asarray(ranked[:k], int)].astype(float)
    dcg = ((2 ** g - 1) / np.log2(np.arange(2, len(g) + 2))).sum()
    ideal = np.sort(grades[grades > 0])[::-1][:k].astype(float)
    idcg = ((2 ** ideal - 1) / np.log2(np.arange(2, len(ideal) + 2))).sum()
    return float(dcg / idcg) if idcg else 0.0


VARIANT_POOL = 200  # candidates inspected before collapsing variants down to the MMR pool


def variant_key(product):
    """Normalized (name, brand): products sharing it are package/size variants of one item (S6c.1)."""
    import re
    norm = lambda s: re.sub(r"\s+", " ", (s or "").lower()).strip()  # noqa: E731
    return norm(product["name"]) + "␟" + norm(product.get("brand"))


def collapsed_candidates(scores, exclude, keys, query_key, pool=50):
    """Top candidates with one item per variant key (best score wins) and the query's own variants removed."""
    seen, out = {query_key}, []
    for i in candidates(scores, exclude, VARIANT_POOL):
        if keys[i] not in seen:
            seen.add(keys[i])
            out.append(i)
            if len(out) == pool:
                break
    return np.array(out, dtype=int)


EXPLANATION_KINDS = ("BECAUSE_YOU_VIEWED", "FOR_VARIETY", "SAME_THEME", "SIMILAR_TO_QUERY")


def explain(top, scores, relevance, exclude, keys, query_key, E, clusters, query_cluster, history_idx, personal, lam,
            n=10, pool=50):
    """One reason per recommended item, from what the pipeline did (T-012/S6, D-046); first matching rule wins.

    1. BECAUSE_YOU_VIEWED: personalized, and the item is not in the counterfactual list without the history profile
       (same exclusions, relevance only, same collapse and MMR). Related = the viewed product most similar to the item
       (cosine of embeddings; ties -> the newest event).
    2. FOR_VARIETY: MMR brought it in; it is not in the top n of the same scores by relevance alone.
    3. SAME_THEME: same type cluster as the query.
    4. SIMILAR_TO_QUERY: otherwise.
    Returns a list of (kind, related_index or None) aligned with `top`.
    """
    without_history = set()
    if personal:
        without_history = set(mmr(collapsed_candidates(relevance, exclude, keys, query_key, pool), relevance, E, lam, n).tolist())
    relevance_only = set(collapsed_candidates(scores, exclude, keys, query_key, pool)[:n].tolist())
    hist = list(dict.fromkeys(int(h) for h in history_idx))  # distinct, newest first
    out = []
    for i in top:
        i = int(i)
        if personal and i not in without_history:
            sims = E[hist] @ E[i]
            out.append(("BECAUSE_YOU_VIEWED", hist[int(np.argmax(sims))]))
        elif i not in relevance_only:
            out.append(("FOR_VARIETY", None))
        elif clusters[i] == query_cluster:
            out.append(("SAME_THEME", None))
        else:
            out.append(("SIMILAR_TO_QUERY", None))
    return out


def readiness_with_likes(view_idx, like_idx):
    """Feedback (T-012/S7): a like counts toward the distinct-product threshold, a dislike does not."""
    return readiness(list(view_idx) + list(like_idx))


def feedback_profile(E, view_idx, like_idx, w_like, clusters, query_vec, half_life=np.inf):
    """Multi-interest profile over views and likes (each newest first); equals the S5 profile without likes.

    A view at position i weighs 0.5^(i/H); a like at position j among likes weighs w_like * 0.5^(j/H) (T-013, D-052).
    """
    idx = np.asarray(list(view_idx) + list(like_idx), int)
    w = np.concatenate([recency_weights(len(view_idx), half_life), w_like * recency_weights(len(like_idx), half_life)])
    labels = clusters[idx]
    cents = np.stack([normalize((w[labels == c, None] * E[idx[labels == c]]).sum(0, keepdims=True))[0] for c in np.unique(labels)])
    return cents[np.argmax(cents @ query_vec)]


def dislike_penalty(E, dislike_idx, gamma):
    """gamma * max over disliked products of cos(d, x), for every catalog product x (0 without dislikes)."""
    if not len(dislike_idx) or gamma == 0:
        return np.zeros(E.shape[0], np.float32)
    return gamma * (E @ E[list(dislike_idx)].T).max(1)
