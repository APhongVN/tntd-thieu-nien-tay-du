package vn.tntd.ops;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OpsMathTest {

    @Test
    void diskThreshold5Gb() {
        assertTrue(OpsMath.hasEnoughDisk(6L * 1024 * 1024 * 1024, 5.0));
        assertFalse(OpsMath.hasEnoughDisk(4L * 1024 * 1024 * 1024, 5.0));
        assertTrue(OpsMath.hasEnoughDisk(5L * 1024 * 1024 * 1024, 5.0));
    }

    @Test
    void retentionPolicyKeepsRecentDailyWeekly() {
        long day = 86_400_000L;
        long base = 1_700_000_000_000L;
        java.util.List<OpsMath.BackupEntry> list = new java.util.ArrayList<>();
        // 30 bản: mỗi ngày 1 bản trong 30 ngày + 2 bản thêm cùng ngày mới nhất
        for (int i = 0; i < 30; i++) {
            list.add(new OpsMath.BackupEntry("b" + i + ".zip", base + i * day, 100));
        }
        list.add(new OpsMath.BackupEntry("extra1.zip", base + 29 * day + 1000, 100));
        list.add(new OpsMath.BackupEntry("extra2.zip", base + 29 * day + 2000, 100));
        List<String> del = OpsMath.selectDeletions(list, 4, 7, 4);
        // Giữ tối đa recent 4 + daily 7 + weekly 4 (có trùng lặp ngày/tuần nên nhỏ hơn tổng)
        int kept = list.size() - del.size();
        assertTrue(kept >= 4, "kept=" + kept);
        assertTrue(kept <= 4 + 7 + 4, "kept=" + kept);
        // Bản mới nhất chắc chắn được giữ
        assertFalse(del.contains("extra2.zip"));
        // Bản cũ 20+ ngày trước bị xóa (không nằm trong 4 tuần gần nhất)
        assertTrue(del.contains("b0.zip"));
    }

    @Test
    void healthWarnings() {
        assertTrue(OpsMath.tpsWarn(17.5, 18.0));
        assertFalse(OpsMath.tpsWarn(19.9, 18.0));
        assertTrue(OpsMath.msptWarn(45.0, 40.0));
        assertFalse(OpsMath.msptWarn(20.0, 40.0));
        assertTrue(OpsMath.heapWarn(900, 1000, 0.85));
        assertFalse(OpsMath.heapWarn(800, 1000, 0.85));
    }
}
