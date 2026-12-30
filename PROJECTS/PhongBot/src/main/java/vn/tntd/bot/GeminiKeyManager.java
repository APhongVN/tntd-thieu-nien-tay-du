package vn.tntd.bot;

import java.util.ArrayList;
import java.util.List;

/**
 * Quản lý nhiều key Gemini + xoay vòng/backoff 429 — IDEA-0845, 0872.
 * Không log raw key; health chỉ hiện fingerprint ngắn (4 ký tự cuối).
 * Key đọc từ biến môi trường (hoặc file ngoài Git do caller nạp vào) — không lưu cứng.
 */
public final class GeminiKeyManager {

    public static final class KeySlot {
        public final String key;
        public volatile long cooldownUntil = 0L;
        public volatile int failures = 0;
        public KeySlot(String key) { this.key = key; }
    }

    private final List<KeySlot> slots = new ArrayList<>();
    private int cursor = 0;

    public GeminiKeyManager(List<String> keys) {
        if (keys != null) for (String k : keys) if (k != null && !k.isBlank()) slots.add(new KeySlot(k.trim()));
    }

    public synchronized int size() { return slots.size(); }

    /** Có key nào khả dụng không — KHÔNG tiến con trỏ round-robin (dùng cho pre-check). */
    public synchronized boolean hasUsable(long nowMs) {
        for (KeySlot s : slots) if (nowMs >= s.cooldownUntil) return true;
        return false;
    }

    /** Chọn key khả dụng tiếp theo (round-robin, bỏ qua key đang cooldown). Trả null nếu hết key. */
    public synchronized String nextUsable(long nowMs) {
        int n = slots.size();
        for (int i = 0; i < n; i++) {
            int idx = (cursor + i) % n;
            KeySlot s = slots.get(idx);
            if (nowMs >= s.cooldownUntil) {
                cursor = (idx + 1) % n;
                return s.key;
            }
        }
        return null;
    }

    /** Ghi nhận 429 cho key vừa dùng: backoff tăng dần (10s, 20s, 40s... tối đa 120s). */
    public synchronized void markRateLimited(String key, long nowMs) {
        for (KeySlot s : slots) {
            if (s.key.equals(key)) {
                s.failures++;
                long backoff = Math.min(120_000L, 10_000L * (1L << Math.min(4, s.failures - 1)));
                s.cooldownUntil = nowMs + backoff;
                return;
            }
        }
    }

    public synchronized void markSuccess(String key) {
        for (KeySlot s : slots) if (s.key.equals(key)) { s.failures = 0; s.cooldownUntil = 0L; }
    }

    /** Fingerprint an toàn: chỉ 4 ký tự cuối, không bao giờ lộ key đầy đủ. */
    public static String fingerprint(String key) {
        if (key == null || key.isBlank()) return "none";
        String k = key.trim();
        String tail = k.length() <= 4 ? k : k.substring(k.length() - 4);
        return "***" + tail + " (len=" + k.length() + ")";
    }

    /** Trạng thái health (không chứa raw key). */
    public synchronized List<String> healthLines(long nowMs) {
        List<String> out = new ArrayList<>();
        for (int i = 0; i < slots.size(); i++) {
            KeySlot s = slots.get(i);
            long left = Math.max(0L, (s.cooldownUntil - nowMs) / 1000L);
            out.add("key#" + i + " " + fingerprint(s.key) + (left > 0 ? " [cooldown " + left + "s]" : " [ready]"));
        }
        return out;
    }
}
