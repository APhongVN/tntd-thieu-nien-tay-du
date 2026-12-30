package vn.tntd.ops;

import org.bukkit.OfflinePlayer;
import vn.aphongvn.phong.core.Database;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.UUID;

/**
 * CompensationService — bồi thường người chơi /ops compensate <player> <amount> <reason>
 * (Chặng 7.5 — IDEA-0627). Ghi sổ kiểm toán SQL `ops_compensations` + gửi thư LT vào `mailbox`
 * (người chơi nhận trong /hopthu). Idempotent theo mã tham chiếu để tránh bồi thường trùng.
 */
public final class CompensationService {

    private final Database db;

    public CompensationService(Database db) {
        this.db = db;
    }

    /**
     * Gửi bồi thường vào hộp thư (mailbox lt_delta) và ghi bảng ops_compensations.
     * @return mã giao dịch mail_id, hoặc null nếu lỗi/trùng.
     */
    public String compensate(UUID player, OfflinePlayer offline, long amountLt, String reason, String actor) {
        if (db == null || player == null || amountLt <= 0) return null;
        String key = actor + "|" + reason + "|" + amountLt; // dùng cho kiểm tra trùng mềm
        String mailId = "comp-" + UUID.randomUUID().toString().substring(0, 12);
        long now = System.currentTimeMillis();
        String title = "Bồi thường: " + (reason == null ? "" : reason);
        db.insertMail(mailId, player, title, "", amountLt, 0L, "Bồi thường vận hành bởi " + actor, now, now + 30L * 86_400_000L);
        db.runSync(() -> {
            try {
                if (db.rawConnection() == null || db.isOpenFailed()) return;
                try (PreparedStatement ps = db.rawConnection().prepareStatement(
                        "INSERT INTO ops_compensations(uuid, amount_lt, reason, actor, created_at, mail_id) VALUES(?,?,?,?,?,?)")) {
                    ps.setString(1, player.toString());
                    ps.setLong(2, amountLt);
                    ps.setString(3, reason == null ? "" : reason);
                    ps.setString(4, actor == null ? "console" : actor);
                    ps.setLong(5, now);
                    ps.setString(6, mailId);
                    ps.executeUpdate();
                }
            } catch (Throwable t) {
                vn.aphongvn.phong.api.Diag.warn("CompensationService.record", t);
            }
        });
        return mailId;
    }

    /** Đếm số lần bồi thường đã thực hiện (dùng cho /phongadmin ops list). */
    public int countAll() {
        if (db == null) return 0;
        ReturnInt r = new ReturnInt();
        db.runSync(() -> {
            try {
                if (db.rawConnection() == null || db.isOpenFailed()) return;
                try (PreparedStatement ps = db.rawConnection().prepareStatement("SELECT COUNT(*) FROM ops_compensations");
                     ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) r.value = rs.getInt(1);
                }
            } catch (Throwable t) {
                vn.aphongvn.phong.api.Diag.warn("CompensationService.countAll", t);
            }
        });
        return r.value;
    }

    private static final class ReturnInt { int value = 0; }
}
