package vn.tntd.economy;

import com.google.gson.Gson;
import vn.aphongvn.phong.core.Database;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Kho Công Đức (soulbound) — IDEA-0688. Lưu SQL bảng `balances(uuid, currency_code='CD')`, có cache RAM.
 * API cố ý KHÔNG có transfer/pay/market — Công Đức chỉ cộng (hoàn thành nội dung) và tiêu (nội dung xa xỉ).
 * Mọi hàm ở đây là nguồn sự thật duy nhất cho quy tắc này (xem thêm CurrencyRules).
 */
public final class MeritStore {

    public static final String CURRENCY_CODE = "CD";
    private static final String LEGACY_MODULE = "merit";
    private static final Gson GSON = new Gson();

    public static final class MeritData {
        public long merit = 0L;
    }

    private final Database db;
    private final ConcurrentHashMap<UUID, Long> cache = new ConcurrentHashMap<>();

    public MeritStore(Database db) {
        this.db = db;
    }

    public long get(UUID uuid) {
        if (uuid == null) return 0L;
        Long cached = cache.get(uuid);
        if (cached != null) return cached;
        long v = 0L;
        if (db != null) {
            try { v = Math.max(0L, db.getBalanceSql(uuid, CURRENCY_CODE)); } catch (Throwable ignored) { v = 0L; }
            // Tương thích 1 lần với dữ liệu cũ module_data "merit" (nếu bảng balances chưa có)
            if (v == 0L) {
                try {
                    String json = db.get(uuid, LEGACY_MODULE);
                    if (json != null && !json.isEmpty()) {
                        MeritData d = GSON.fromJson(json, MeritData.class);
                        if (d != null && d.merit > 0L) {
                            v = Math.min(CurrencyRules.MAX_MERIT, d.merit);
                            db.upsertBalance(uuid, CURRENCY_CODE, v, System.currentTimeMillis());
                        }
                    }
                } catch (Throwable ignored) { /* legacy không bắt buộc */ }
            }
        }
        cache.put(uuid, v);
        return v;
    }

    /** Cộng Công Đức (chỉ hệ thống/nội dung gọi — không bao giờ chuyển từ người chơi khác). */
    public long add(UUID uuid, long delta) {
        if (uuid == null) return 0L;
        long next = CurrencyRules.addMerit(get(uuid), delta);
        cache.put(uuid, next);
        if (db != null) db.upsertBalance(uuid, CURRENCY_CODE, next, System.currentTimeMillis());
        return next;
    }

    /** Tiêu Công Đức vào nội dung xa xỉ; nguyên tử theo writer thread. Không đủ → false. */
    public boolean spend(UUID uuid, long cost) {
        if (uuid == null) return false;
        long next = CurrencyRules.spendMerit(get(uuid), cost);
        if (next < 0) return false;
        cache.put(uuid, next);
        if (db != null) db.upsertBalance(uuid, CURRENCY_CODE, next, System.currentTimeMillis());
        return true;
    }

    /** Số dư Công Đức hiển thị dạng chuỗi ("1.200 CĐ"). */
    public String formatted(UUID uuid) {
        return CurrencyFormat.formatMerit(get(uuid));
    }

    public void unload(UUID uuid) { cache.remove(uuid); }

    public void clearCache() { cache.clear(); }
}
