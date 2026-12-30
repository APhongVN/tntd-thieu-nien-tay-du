package vn.tntd.world;

import vn.aphongvn.phong.core.Database;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * FeatureFlagService — bật/tắt tính năng theo khóa, lưu bền SQL `feature_flags` (IDEA-0803).
 * Mặc định an toàn lấy từ FeatureFlags.defaultOn(flag); cờ lạ luôn false.
 */
public final class FeatureFlagService {

    private final Database db;
    private final Map<String, Boolean> cache = new LinkedHashMap<>();

    public FeatureFlagService(Database db) {
        this.db = db;
        reload();
        // Đảm bảo các cờ đã biết có dòng trong DB (lần đầu chạy)
        for (String f : knownFlags()) {
            if (!cache.containsKey(f)) {
                cache.put(f, FeatureFlags.defaultOn(f));
                if (db != null) db.saveFeatureFlag(f, FeatureFlags.defaultOn(f));
            }
        }
    }

    public static String[] knownFlags() {
        return new String[]{FeatureFlags.TRADE, FeatureFlags.MARKET, FeatureFlags.CRAFT,
                FeatureFlags.BOSS, FeatureFlags.QUEST, FeatureFlags.RESOURCE_NODES};
    }

    public synchronized void reload() {
        cache.clear();
        if (db != null) {
            try { cache.putAll(db.loadFeatureFlags()); } catch (Throwable t) {
                vn.aphongvn.phong.api.Diag.warn("FeatureFlagService.reload", t);
            }
        }
    }

    /** Cờ có đang bật không (cờ lạ → false). */
    public synchronized boolean isOn(String flag) {
        if (flag == null) return false;
        String f = flag.toLowerCase();
        if (!FeatureFlags.isKnown(f)) return false;
        Boolean v = cache.get(f);
        return v != null ? v : FeatureFlags.defaultOn(f);
    }

    /** Bật/tắt cờ hợp lệ; trả false nếu cờ không tồn tại. */
    public synchronized boolean set(String flag, boolean on) {
        if (flag == null) return false;
        String f = flag.toLowerCase();
        if (!FeatureFlags.isKnown(f)) return false;
        cache.put(f, on);
        if (db != null) db.saveFeatureFlag(f, on);
        return true;
    }

    public synchronized Map<String, Boolean> snapshot() {
        Map<String, Boolean> out = new LinkedHashMap<>();
        for (String f : knownFlags()) out.put(f, isOn(f));
        return out;
    }
}
