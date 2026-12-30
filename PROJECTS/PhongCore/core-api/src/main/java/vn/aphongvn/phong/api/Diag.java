package vn.aphongvn.phong.api;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Chẩn đoán lỗi bị nuốt trước đây (catch ignored) — IDEA-0302.
 * Thay vì bỏ im lặng, ghi log WARNING có ngữ cảnh (file/lớp) + chống spam theo khóa.
 * Không phụ thuộc Bukkit để dùng được từ mọi module (core-api, core, adapter, Phong*).
 */
public final class Diag {

    private static final Logger LOG = Logger.getLogger("TNTD.Diag");
    private static final ConcurrentHashMap<String, AtomicLong> LAST = new ConcurrentHashMap<>();
    private static final long THROTTLE_MS = 10_000L;

    private Diag() {}

    /** Ghi log lỗi có ngữ cảnh, tối đa 1 lần / 10 giây / khóa để không ngập log khi lỗi lặp. */
    public static void warn(String context, Throwable t) {
        String key = context == null ? "unknown" : context;
        AtomicLong last = LAST.computeIfAbsent(key, k -> new AtomicLong(0L));
        long now = System.currentTimeMillis();
        long prev = last.get();
        if (now - prev < THROTTLE_MS && last.compareAndSet(prev, now)) return;
        String detail = t == null ? "unknown" : (t.getClass().getSimpleName() + ": " + t.getMessage());
        try {
            LOG.log(Level.WARNING, "[Diag] " + key + " — " + detail);
        } catch (Throwable ignored) {
            // logger có thể chưa cấu hình trong môi trường test thuần
        }
    }

    /** Ghi log mức FINE cho nhánh fallback bình thường (vẫn giữ ngữ cảnh, không làm ồn console). */
    public static void debug(String context, Throwable t) {
        String detail = t == null ? "unknown" : (t.getClass().getSimpleName() + ": " + t.getMessage());
        try {
            LOG.log(Level.FINE, "[Diag] " + context + " — " + detail);
        } catch (Throwable ignored) {
            // bỏ qua khi logger đóng
        }
    }

    /** Đếm số lần đã ghi nhận lỗi theo khóa (dùng cho báo cáo/bài kiểm tra). */
    public static long lastSeen(String context) {
        AtomicLong l = LAST.get(context);
        return l == null ? 0L : l.get();
    }
}
