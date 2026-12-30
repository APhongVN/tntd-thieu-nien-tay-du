package vn.tntd.ops;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * OpsAuditLogic — kiểm tra thật trạng thái hệ thống cho BotAdmin (thuần logic, không Bukkit).
 * Mỗi cảnh báo có thời điểm, mức độ (CRITICAL/WARN/INFO/OK), hướng xử lý — không báo "tất cả bình thường"
 * nếu một hệ thống quan trọng đang tắt/chưa cài/sao lưu thất bại.
 */
public final class OpsAuditLogic {

    private OpsAuditLogic() {}

    public static final class Check {
        public final String system;
        public final String status;   // OK | WARN | CRITICAL
        public final String detail;
        public final String guidance;
        public final String at;
        public Check(String system, String status, String detail, String guidance, long nowMs) {
            this.system = system; this.status = status; this.detail = detail; this.guidance = guidance;
            this.at = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(nowMs));
        }
        public String line() {
            String tag = "OK".equals(status) ? "§a✔" : ("CRITICAL".equals(status) ? "§c✖" : "§e⚠");
            String s = tag + " §f" + system + " §8[" + status + " §8· " + at + "] §7" + detail;
            if (guidance != null && !guidance.isEmpty()) s += " §8→ " + guidance;
            return s;
        }
        public String plain() {
            return "[" + status + "] " + system + " @ " + at + ": " + detail + (guidance == null || guidance.isEmpty() ? "" : " -> " + guidance);
        }
    }

    /** Tạo check từ dữ liệu thô. present=false → plugin chưa cài; enabled=false → đang tắt. */
    public static Check pluginCheck(String label, boolean present, boolean enabled, String version, long nowMs) {
        if (!present) return new Check(label, "WARN", "chưa cài trên server", "Cài plugin/mod tương ứng hoặc xác nhận không dùng.", nowMs);
        if (!enabled) return new Check(label, "CRITICAL", "đã cài nhưng đang TẮT/disable", "Kiểm tra config/plugin list và bật lại nếu server cần bảo vệ này.", nowMs);
        return new Check(label, "OK", "đang bật" + (version == null || version.isBlank() ? "" : " v" + version), "", nowMs);
    }

    public static Check clearanceCheck(boolean present, boolean autoConfigured, int intervalSec, boolean warnEnabled, long nowMs) {
        if (!present) return new Check("ClearLag", "WARN", "chưa cài", "Cài plugin ClearLAGGG (MIT/compatible) hoặc tự cấu hình dọn entity; nếu không thì BotAdmin tiếp tục cảnh báo.", nowMs);
        if (!autoConfigured) return new Check("ClearLag", "WARN", "đã cài nhưng auto-clear CHƯA được cấu hình (interval=0)", "Đặt entity-clear.auto-clear-interval > 0 (ví dụ 600s) và bật warn-before-clear.", nowMs);
        return new Check("ClearLag", "OK", "auto-clear mỗi " + intervalSec + "s" + (warnEnabled ? " · có cảnh báo trước" : ""), "", nowMs);
    }

    public static Check backupCheck(boolean hasLatest, long latestAgeMs, long maxAgeMs, boolean lastFailed, long latestSizeBytes, long nowMs) {
        if (lastFailed) return new Check("Backup", "CRITICAL", "lần sao lưu gần nhất THẤT BẠI", "Chạy `/phongadmin ops backup` và xem log để kiểm tra ổ đĩa/quyền ghi.", nowMs);
        if (!hasLatest) return new Check("Backup", "WARN", "chưa có bản sao lưu nào", "Chạy `/phongadmin ops backup` để tạo bản sao lưu đầu tiên.", nowMs);
        if (latestSizeBytes < 1024L * 1024L) return new Check("Backup", "WARN", "file backup gần nhất quá nhỏ (" + (latestSizeBytes / 1024) + " KB)", "Kiểm tra nội dung zip; chạy lại backup nếu cần.", nowMs);
        if (maxAgeMs > 0 && latestAgeMs > maxAgeMs) {
            long hours = latestAgeMs / 3_600_000L;
            return new Check("Backup", "WARN", "bản gần nhất đã " + hours + "h tuổi (> " + (maxAgeMs / 3_600_000L) + "h)", "Kiểm tra tác vụ sao lưu định kỳ hoặc chạy tay `/phongadmin ops backup`.", nowMs);
        }
        return new Check("Backup", "OK", "gần nhất " + (latestAgeMs / 60_000L) + " phút trước (" + (latestSizeBytes / 1048576L) + " MB)", "", nowMs);
    }

    public static Check authMeCheck(boolean present, boolean forceSingleSession, boolean displayOtherAccounts, int forceSingleSessionHits, long nowMs) {
        if (!present) return new Check("AuthMe", "CRITICAL", "chưa cài", "Cài AuthMe để bảo vệ đăng nhập nếu server mở offline-mode.", nowMs);
        if (!forceSingleSession) return new Check("AuthMe", "WARN", "ForceSingleSession=false", "Bật ForceSingleSession=true để chặn đăng nhập trùng tài khoản.", nowMs);
        if (displayOtherAccounts) return new Check("AuthMe", "WARN", "displayOtherAccounts=true (lộ tài khoản khác)", "Đặt displayOtherAccounts=false trong AuthMe/config.yml.", nowMs);
        return new Check("AuthMe", "OK", "đang bật · ForceSingleSession=true · không lộ tài khoản khác · chặn trùng phiên: " + forceSingleSessionHits, "", nowMs);
    }

    /** Gộp thành 1 báo cáo dạng văn bản đầy đủ cho /phongadmin ops audit hoặc /bot status. */
    public static String render(List<Check> checks) {
        if (checks == null || checks.isEmpty()) return "§7Chưa có kiểm tra nào.";
        int warn = 0, crit = 0;
        StringBuilder sb = new StringBuilder("§b✦ KIỂM TRA HỆ THỐNG TNTD (BotAdmin) §7· " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        for (Check c : checks) {
            if ("WARN".equals(c.status)) warn++;
            if ("CRITICAL".equals(c.status)) crit++;
            sb.append("\n").append(c.line());
        }
        sb.append("\n§7Tổng: §f").append(checks.size()).append(" mục · §e").append(warn).append(" cảnh báo · §c").append(crit).append(" nghiêm trọng");
        if (warn == 0 && crit == 0) sb.append(" §a(đã kiểm tra thật, không phải chỉ vì server đang chạy)");
        return sb.toString();
    }
}
