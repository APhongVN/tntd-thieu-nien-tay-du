package vn.tntd.bot;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/**
 * AnswerCache — LRU 500 mục, TTL 6 giờ cho câu trả lời AI/FAQ (IDEA-0848).
 * Key là câu hỏi đã chuẩn hóa (AiSafetyLogic.normalizeQuestionKey). Không lưu gì vượt giới hạn.
 */
public final class AnswerCache {

    public static final int DEFAULT_MAX = 500;
    public static final long DEFAULT_TTL_MS = 6L * 3600_000L;

    private static final class CacheEntry {
        final String value;
        final long expiresAt;
        CacheEntry(String value, long expiresAt) { this.value = value; this.expiresAt = expiresAt; }
    }

    private final int max;
    private final long ttlMs;
    private final LinkedHashMap<String, CacheEntry> map;

    public AnswerCache() {
        this(DEFAULT_MAX, DEFAULT_TTL_MS);
    }

    public AnswerCache(int max, long ttlMs) {
        this.max = Math.max(1, max);
        this.ttlMs = Math.max(1L, ttlMs);
        this.map = new LinkedHashMap<>(64, 0.75f, true) {
            @Override protected boolean removeEldestEntry(Map.Entry<String, CacheEntry> eldest) {
                return size() > AnswerCache.this.max;
            }
        };
    }

    public synchronized String get(String key, long nowMs) {
        if (key == null) return null;
        CacheEntry e = map.get(key);
        if (e == null) return null;
        if (nowMs >= e.expiresAt) { map.remove(key); return null; }
        return e.value;
    }

    public synchronized void put(String key, String value, long nowMs) {
        if (key == null || value == null) return;
        map.put(key, new CacheEntry(value, nowMs + ttlMs));
    }

    public synchronized int size() { return map.size(); }

    public synchronized void clear() { map.clear(); }
}
