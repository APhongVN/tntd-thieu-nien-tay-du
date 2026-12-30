package vn.tntd.economy;

import vn.aphongvn.phong.api.Diag;
import vn.aphongvn.phong.core.Database;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * EcoMetricsJob — tính chỉ số kinh tế hằng ngày (M1, faucet, sink, Gini, top10_share) và ghi
 * `eco_daily_metrics` (IDEA-0695, 0696, 0707) + đối soát `balances` với sổ cái `ledger` (reconcile).
 * Chạy 00:00 giờ Việt Nam (Asia/Ho_Chi_Minh); phần tính toán thuần tách riêng để test cô lập.
 */
public final class EcoMetricsJob {

    private EcoMetricsJob() {}

    public static final String ZONE = "Asia/Ho_Chi_Minh";

    /** Kết quả tính 1 ngày. */
    public static final class DayMetrics {
        public long m1;
        public long faucet;
        public long sink;
        public double gini;
        public double top10Share;
    }

    /**
     * Tính từ các dòng sổ cái: mỗi phần tử {tx_id, uuid, delta, reason, time}.
     * - faucet = tổng delta > 0 trong khoảng [dayStart, dayEnd)
     * - sink = tổng |delta| của delta < 0 trong khoảng đó
     * - m1 = tổng số dư ròng theo uuid tính đến hết khoảng (chỉ >= 0)
     * - gini/top10_share trên phân bố số dư ròng theo uuid.
     */
    public static DayMetrics compute(List<String[]> rows, long dayStart, long dayEnd) {
        DayMetrics m = new DayMetrics();
        if (rows == null) return m;
        Map<UUID, Long> net = new HashMap<>();
        long faucet = 0, sink = 0;
        for (String[] r : rows) {
            if (r == null || r.length < 5) continue;
            long time;
            double delta;
            UUID id;
            try {
                time = Long.parseLong(r[4]);
                delta = Double.parseDouble(r[2]);
                id = UUID.fromString(r[1]);
            } catch (Throwable t) {
                continue;
            }
            long d = Math.round(delta);
            net.merge(id, d, Long::sum);
            if (time >= dayStart && time < dayEnd) {
                if (d > 0) faucet += d;
                else if (d < 0) sink += -d;
            }
        }
        long[] balances = new long[net.size()];
        int i = 0;
        for (long v : net.values()) balances[i++] = Math.max(0L, v);
        m.faucet = faucet;
        m.sink = sink;
        m.m1 = EcoMetrics.totalSupply(balances);
        m.gini = EcoMetrics.gini(balances);
        m.top10Share = top10Share(balances);
        return m;
    }

    /** Phần trăm tổng cung nằm trong 10% ví giàu nhất (0..1). */
    public static double top10Share(long[] balances) {
        if (balances == null || balances.length == 0) return 0.0;
        long[] sorted = balances.clone();
        java.util.Arrays.sort(sorted);
        long total = 0;
        for (long v : sorted) total += Math.max(0L, v);
        if (total <= 0) return 0.0;
        int n = sorted.length;
        int top = Math.max(1, (int) Math.ceil(n * 0.10));
        long sumTop = 0;
        for (int i = n - top; i < n; i++) sumTop += Math.max(0L, sorted[i]);
        return Math.min(1.0, Math.max(0.0, sumTop / (double) total));
    }

    /** Đọc toàn bộ sổ cái (không giới hạn thời gian) cho tính toán metrics/reconcile. */
    public static List<String[]> allLedgerRows(Database db) {
        return db == null ? new ArrayList<>() : db.ledgerSince(0L);
    }

    /** Chạy tính metrics cho 1 ngày và ghi/ghi đè `eco_daily_metrics`. */
    public static DayMetrics runDaily(Database db, String dayKey, long dayStart, long dayEnd) {
        DayMetrics m = compute(allLedgerRows(db), dayStart, dayEnd);
        if (db != null) {
            db.runSync(() -> {
                try {
                    if (db.rawConnection() == null || db.isOpenFailed()) return;
                    try (PreparedStatement ps = db.rawConnection().prepareStatement(
                            "INSERT OR REPLACE INTO eco_daily_metrics(day_key, m1, faucet, sink, gini, top10_share, created_at) VALUES(?,?,?,?,?,?,?)")) {
                        ps.setString(1, dayKey);
                        ps.setLong(2, m.m1);
                        ps.setLong(3, m.faucet);
                        ps.setLong(4, m.sink);
                        ps.setDouble(5, m.gini);
                        ps.setDouble(6, m.top10Share);
                        ps.setLong(7, System.currentTimeMillis());
                        ps.executeUpdate();
                    }
                } catch (Throwable t) {
                    Diag.warn("EcoMetricsJob.runDaily", t);
                }
            });
        }
        return m;
    }

    /** Đọc bản ghi metrics đã lưu của 1 ngày (dòng: day_key, m1, faucet, sink, gini, top10_share). */
    public static String[] storedMetrics(Database db, String dayKey) {
        if (db == null || dayKey == null) return null;
        return db.runSyncGet(() -> {
            try {
                if (db.rawConnection() == null || db.isOpenFailed()) return null;
                try (PreparedStatement ps = db.rawConnection().prepareStatement(
                        "SELECT day_key, m1, faucet, sink, gini, top10_share FROM eco_daily_metrics WHERE day_key=?")) {
                    ps.setString(1, dayKey);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) return null;
                        return new String[]{rs.getString(1), String.valueOf(rs.getLong(2)), String.valueOf(rs.getLong(3)),
                                String.valueOf(rs.getLong(4)), String.valueOf(rs.getDouble(5)), String.valueOf(rs.getDouble(6))};
                    }
                }
            } catch (Throwable t) {
                Diag.warn("EcoMetricsJob.storedMetrics", t);
                return null;
            }
        });
    }

    /**
     * Đối soát bảng `balances` (LT) với tổng ròng sổ cái `ledger` theo từng uuid.
     * Trả về dòng báo cáo: "OK ..." nếu khớp tất cả, hoặc liệt kê ví lệch (tối đa 20).
     */
    public static List<String> reconcile(Database db) {
        List<String> out = new ArrayList<>();
        if (db == null) { out.add("DB chưa sẵn sàng."); return out; }
        Map<UUID, Long> ledgerNet = new HashMap<>();
        for (String[] r : db.ledgerSince(0L)) {
            try {
                UUID id = UUID.fromString(r[1]);
                ledgerNet.merge(id, Math.round(Double.parseDouble(r[2])), Long::sum);
            } catch (Throwable t) {
                Diag.warn("EcoMetricsJob.reconcile.row", t);
            }
        }
        Map<UUID, Long> stored = db.allBalances("LT");
        int checked = 0, mismatch = 0;
        for (Map.Entry<UUID, Long> e : ledgerNet.entrySet()) {
            // Số dư khả dụng không bao giờ âm: net âm từ dữ liệu cũ (ví mở trước khi có sổ cái) được kẹp về 0
            long expect = Math.max(0L, e.getValue());
            long have = Math.max(0L, stored.getOrDefault(e.getKey(), 0L));
            checked++;
            if (expect != have) {
                mismatch++;
                if (mismatch <= 20) out.add("LỆCH " + e.getKey() + ": ledger=" + expect + " balances=" + have);
            }
        }
        for (Map.Entry<UUID, Long> e : stored.entrySet()) {
            if (!ledgerNet.containsKey(e.getKey()) && e.getValue() != 0L) {
                mismatch++;
                if (mismatch <= 20) out.add("LỆCH " + e.getKey() + ": ledger=0 balances=" + e.getValue());
            }
        }
        if (mismatch == 0) out.add("OK: đối soát " + checked + " ví LT khớp 100% giữa balances và sổ cái ledger.");
        else out.add("TỔNG LỆCH: " + mismatch + " ví (đã kiểm " + checked + " ví từ sổ cái). Dùng /ecoadmin reconcile sync để đồng bộ lại bảng balances từ ledger.");
        return out;
    }

    /**
     * Backfill/đồng bộ bảng `balances` (LT) = tổng ròng sổ cái `ledger` theo từng uuid (cho dữ liệu
     * cũ trước Chặng 7 chỉ có ledger). Chỉ ghi bảng cache `balances`, KHÔNG chạm ví Vault.
     */
    public static int syncBalancesFromLedger(Database db) {
        if (db == null) return 0;
        Map<UUID, Long> ledgerNet = new HashMap<>();
        for (String[] r : db.ledgerSince(0L)) {
            try {
                UUID id = UUID.fromString(r[1]);
                ledgerNet.merge(id, Math.round(Double.parseDouble(r[2])), Long::sum);
            } catch (Throwable t) {
                Diag.warn("EcoMetricsJob.syncBalances.row", t);
            }
        }
        long now = System.currentTimeMillis();
        int n = 0;
        for (Map.Entry<UUID, Long> e : ledgerNet.entrySet()) {
            db.upsertBalance(e.getKey(), "LT", Math.max(0L, e.getValue()), now);
            n++;
        }
        return n;
    }
}
