package vn.aphongvn.phong.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;

/** V2 Gate A7 — /report (ReportRules + SQL bảng reports schema v9). */
class ReportRulesTest {

    @Test
    void sanitizeReasonStripsColorsTagsAndTruncates() {
        assertEquals("spam quảng cáo", ReportRules.sanitizeReason("  §c spam   quảng cáo  "));
        assertEquals("hack click:/op", ReportRules.sanitizeReason("hack <click:/op> &l"), "< > đổi thành khoảng trắng, giữ nội dung click:/op");
        assertEquals("", ReportRules.sanitizeReason(null));
        assertEquals("", ReportRules.sanitizeReason("   "));
        String longText = "a".repeat(500);
        assertEquals(200, ReportRules.sanitizeReason(longText).length(), "cắt tối đa 200 ký tự");
    }

    @Test
    void rateLimitThreePerFiveMinutes() {
        long t0 = 1_000_000L;
        assertTrue(ReportRules.allowSubmit(t0, 0, t0 + 1000));
        assertTrue(ReportRules.allowSubmit(t0, 2, t0 + 1000));
        assertFalse(ReportRules.allowSubmit(t0, 3, t0 + 1000), "chặn gửi thứ 4 trong 5 phút");
        assertFalse(ReportRules.allowSubmit(t0, 3, t0 + 300_000), "đúng mốc 5 phút chưa mở cửa sổ mới");
        assertTrue(ReportRules.allowSubmit(t0, 3, t0 + 300_001), "quá 5 phút mở lại");
        assertTrue(ReportRules.isNewWindow(t0, t0 + 300_001));
        assertFalse(ReportRules.isNewWindow(t0, t0 + 300_000));
    }

    @Test
    void databaseSchemaV9PersistsReports(@TempDir Path dir) throws Exception {
        Database db = new Database(dir.toFile(), Logger.getLogger("ReportSqlTest"));
        try {
            assertEquals(10, Database.SCHEMA_VERSION);
            UUID rep = UUID.randomUUID();
            db.insertReport(rep.toString(), "thử báo cáo", "world", 12.5, 142.0, -3.5, 1_700_000_000_000L);
            db.runSync(() -> {});
            List<String[]> rows = db.recentReports(5);
            assertEquals(1, rows.size(), "bảng reports phải lưu bản ghi");
            assertEquals(rep.toString(), rows.get(0)[0]);
            assertEquals("thử báo cáo", rows.get(0)[1]);
            assertEquals("world", rows.get(0)[2]);
            assertEquals("13", rows.get(0)[3]);
            assertEquals("142", rows.get(0)[4]);
            assertEquals("-3", rows.get(0)[5], "Math.round(-3.5) = -3");
        } finally {
            db.shutdown();
        }
    }
}
