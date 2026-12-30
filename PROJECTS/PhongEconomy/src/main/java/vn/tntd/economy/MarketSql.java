package vn.tntd.economy;

import vn.aphongvn.phong.core.Database;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Truy cập SQL chuyên dụng cho chợ (bảng `market_listings`) và hạn mức bán NPC theo ngày
 * (`daily_eco_caps`) — Chặng 7.2 (thay blob JSON NIL_UUID, IDEA-0705).
 * Mọi lệnh ghi chạy qua writer thread của Database (một writer duy nhất, WAL).
 */
public final class MarketSql {

    private MarketSql() {}

    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_SOLD = "SOLD";
    public static final String STATUS_EXPIRED = "EXPIRED";
    public static final String STATUS_CANCELLED = "CANCELLED";

    public static void insertListing(Database db, EconomyStore.Listing l, long expiresAt, long listingFee) {
        if (db == null || l == null) return;
        db.runSync(() -> {
            try {
                if (db.rawConnection() == null || db.isOpenFailed()) return;
                try (PreparedStatement ps = db.rawConnection().prepareStatement(
                        "INSERT OR REPLACE INTO market_listings(id, seller, item_bytes, price, tax_rate, listing_fee, created_at, expires_at, status, buyer) VALUES(?,?,?,?,?,?,?,?,?,?)")) {
                    ps.setString(1, l.id);
                    ps.setString(2, l.seller.toString());
                    ps.setString(3, l.itemBase64 == null ? "" : l.itemBase64);
                    ps.setInt(4, l.price);
                    ps.setDouble(5, 5.0);
                    ps.setLong(6, listingFee);
                    ps.setLong(7, l.createdAt);
                    ps.setLong(8, expiresAt);
                    ps.setString(9, STATUS_ACTIVE);
                    ps.setString(10, null);
                    ps.executeUpdate();
                }
            } catch (Throwable t) {
                db.getClass();
                vn.aphongvn.phong.api.Diag.warn("MarketSql.insertListing", t);
            }
        });
    }

    public static List<EconomyStore.Listing> activeListings(Database db) {
        List<EconomyStore.Listing> out = new ArrayList<>();
        if (db == null) return out;
        db.runSync(() -> {
            try {
                if (db.rawConnection() == null || db.isOpenFailed()) return;
                try (PreparedStatement ps = db.rawConnection().prepareStatement(
                        "SELECT id, seller, item_bytes, price, created_at, status, buyer FROM market_listings WHERE status=? ORDER BY created_at ASC")) {
                    ps.setString(1, STATUS_ACTIVE);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) out.add(map(rs));
                    }
                }
            } catch (Throwable t) {
                vn.aphongvn.phong.api.Diag.warn("MarketSql.activeListings", t);
            }
        });
        return out;
    }

    public static int countActiveBySeller(Database db, UUID seller) {
        if (db == null || seller == null) return 0;
        final int[] n = new int[1];
        db.runSync(() -> {
            try {
                if (db.rawConnection() == null || db.isOpenFailed()) return;
                try (PreparedStatement ps = db.rawConnection().prepareStatement(
                        "SELECT COUNT(*) FROM market_listings WHERE status=? AND seller=?")) {
                    ps.setString(1, STATUS_ACTIVE);
                    ps.setString(2, seller.toString());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) n[0] = rs.getInt(1);
                    }
                }
            } catch (Throwable t) {
                vn.aphongvn.phong.api.Diag.warn("MarketSql.countActiveBySeller", t);
            }
        });
        return n[0];
    }

    public static EconomyStore.Listing getListing(Database db, String id) {
        if (db == null || id == null) return null;
        final EconomyStore.Listing[] holder = new EconomyStore.Listing[1];
        db.runSync(() -> {
            try {
                if (db.rawConnection() == null || db.isOpenFailed()) return;
                try (PreparedStatement ps = db.rawConnection().prepareStatement(
                        "SELECT id, seller, item_bytes, price, created_at, status, buyer FROM market_listings WHERE id=?")) {
                    ps.setString(1, id);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) holder[0] = map(rs);
                    }
                }
            } catch (Throwable t) {
                vn.aphongvn.phong.api.Diag.warn("MarketSql.getListing", t);
            }
        });
        return holder[0];
    }

    /** Nguyên tử: chỉ 1 người mua đổi được ACTIVE -> SOLD (WHERE status='ACTIVE'). */
    public static boolean markSoldAtomic(Database db, String id, UUID buyer) {
        if (db == null || id == null || buyer == null) return false;
        return db.runSyncGet(() -> {
            try {
                if (db.rawConnection() == null || db.isOpenFailed()) return false;
                try (PreparedStatement ps = db.rawConnection().prepareStatement(
                        "UPDATE market_listings SET status=?, buyer=? WHERE id=? AND status=?")) {
                    ps.setString(1, STATUS_SOLD);
                    ps.setString(2, buyer.toString());
                    ps.setString(3, id);
                    ps.setString(4, STATUS_ACTIVE);
                    return ps.executeUpdate() == 1;
                }
            } catch (Throwable t) {
                vn.aphongvn.phong.api.Diag.warn("MarketSql.markSoldAtomic", t);
                return false;
            }
        });
    }

    /** Hoàn trạng thái về ACTIVE khi bước trừ tiền thất bại (chỉ khi đang SOLD bởi đúng buyer). */
    public static boolean revertSold(Database db, String id, UUID buyer) {
        if (db == null || id == null || buyer == null) return false;
        return db.runSyncGet(() -> {
            try {
                if (db.rawConnection() == null || db.isOpenFailed()) return false;
                try (PreparedStatement ps = db.rawConnection().prepareStatement(
                        "UPDATE market_listings SET status=?, buyer=NULL WHERE id=? AND status=? AND buyer=?")) {
                    ps.setString(1, STATUS_ACTIVE);
                    ps.setString(2, id);
                    ps.setString(3, STATUS_SOLD);
                    ps.setString(4, buyer.toString());
                    return ps.executeUpdate() == 1;
                }
            } catch (Throwable t) {
                vn.aphongvn.phong.api.Diag.warn("MarketSql.revertSold", t);
                return false;
            }
        });
    }

    /** Hủy tin đang ACTIVE (chỉ 1 lần thành công). */
    public static boolean cancelListing(Database db, String id) {
        if (db == null || id == null) return false;
        return db.runSyncGet(() -> {
            try {
                if (db.rawConnection() == null || db.isOpenFailed()) return false;
                try (PreparedStatement ps = db.rawConnection().prepareStatement(
                        "UPDATE market_listings SET status=? WHERE id=? AND status=?")) {
                    ps.setString(1, STATUS_CANCELLED);
                    ps.setString(2, id);
                    ps.setString(3, STATUS_ACTIVE);
                    return ps.executeUpdate() == 1;
                }
            } catch (Throwable t) {
                vn.aphongvn.phong.api.Diag.warn("MarketSql.cancelListing", t);
                return false;
            }
        });
    }

    /**
     * Tìm & đánh dấu EXPIRED nguyên tử các tin quá hạn; trả về danh sách tin vừa hết hạn
     * để caller gửi thư trả đồ cho người bán.
     */
    public static List<EconomyStore.Listing> expireOldListings(Database db, long now) {
        List<EconomyStore.Listing> expired = new ArrayList<>();
        if (db == null) return expired;
        db.runSync(() -> {
            try {
                if (db.rawConnection() == null || db.isOpenFailed()) return;
                List<EconomyStore.Listing> candidates = new ArrayList<>();
                try (PreparedStatement ps = db.rawConnection().prepareStatement(
                        "SELECT id, seller, item_bytes, price, created_at, status, buyer FROM market_listings WHERE status=? AND expires_at < ?")) {
                    ps.setString(1, STATUS_ACTIVE);
                    ps.setLong(2, now);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) candidates.add(map(rs));
                    }
                }
                try (PreparedStatement upd = db.rawConnection().prepareStatement(
                        "UPDATE market_listings SET status=? WHERE id=? AND status=?")) {
                    for (EconomyStore.Listing l : candidates) {
                        upd.setString(1, STATUS_EXPIRED);
                        upd.setString(2, l.id);
                        upd.setString(3, STATUS_ACTIVE);
                        if (upd.executeUpdate() == 1) expired.add(l);
                    }
                }
            } catch (Throwable t) {
                vn.aphongvn.phong.api.Diag.warn("MarketSql.expireOldListings", t);
            }
        });
        return expired;
    }

    private static EconomyStore.Listing map(ResultSet rs) throws java.sql.SQLException {
        EconomyStore.Listing l = new EconomyStore.Listing();
        l.id = rs.getString(1);
        l.seller = UUID.fromString(rs.getString(2));
        l.itemBase64 = rs.getString(3);
        l.price = rs.getInt(4);
        l.createdAt = rs.getLong(5);
        l.status = rs.getString(6);
        String b = rs.getString(7);
        l.buyer = b == null ? null : UUID.fromString(b);
        return l;
    }

    // ===================== DAILY ECO CAPS (npc sell) =====================

    public static long getDailySold(Database db, UUID uuid, String dayKey) {
        if (db == null || uuid == null || dayKey == null) return 0L;
        return db.runSyncGet(() -> {
            try {
                if (db.rawConnection() == null || db.isOpenFailed()) return 0L;
                try (PreparedStatement ps = db.rawConnection().prepareStatement(
                        "SELECT sold_lt FROM daily_eco_caps WHERE uuid=? AND day_key=?")) {
                    ps.setString(1, uuid.toString());
                    ps.setString(2, dayKey);
                    try (ResultSet rs = ps.executeQuery()) {
                        return rs.next() ? rs.getLong(1) : 0L;
                    }
                }
            } catch (Throwable t) {
                vn.aphongvn.phong.api.Diag.warn("MarketSql.getDailySold", t);
                return 0L;
            }
        });
    }

    public static long addDailySold(Database db, UUID uuid, String dayKey, long delta) {
        if (db == null || uuid == null || dayKey == null || delta <= 0) return getDailySold(db, uuid, dayKey);
        return db.runSyncGet(() -> {
            try {
                if (db.rawConnection() == null || db.isOpenFailed()) return 0L;
                try (PreparedStatement ps = db.rawConnection().prepareStatement(
                        "INSERT INTO daily_eco_caps(uuid, day_key, sold_lt) VALUES(?,?,?) " +
                                "ON CONFLICT(uuid, day_key) DO UPDATE SET sold_lt = sold_lt + excluded.sold_lt")) {
                    ps.setString(1, uuid.toString());
                    ps.setString(2, dayKey);
                    ps.setLong(3, delta);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = db.rawConnection().prepareStatement(
                        "SELECT sold_lt FROM daily_eco_caps WHERE uuid=? AND day_key=?")) {
                    ps.setString(1, uuid.toString());
                    ps.setString(2, dayKey);
                    try (ResultSet rs = ps.executeQuery()) {
                        return rs.next() ? rs.getLong(1) : 0L;
                    }
                }
            } catch (Throwable t) {
                vn.aphongvn.phong.api.Diag.warn("MarketSql.addDailySold", t);
                return 0L;
            }
        });
    }
}
