package vn.aphongvn.phong.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vn.aphongvn.phong.api.ChatFormatter;
import vn.aphongvn.phong.api.TextStyle;

import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;

/** Chặng 7.3 — HelpVisibility + CombatHudTask (ActionBar cố định độ rộng, tự ẩn 6s) + NotifyService 4 mức. */
class HelpVisibilityTest {

    @Test
    void helpVisibilityDistinguishesAdminVsPlayer() {
        List<String> player = ChatFormatter.helpLines(false);
        List<String> admin = ChatFormatter.helpLines(true);
        long adminOnlyInPlayer = player.stream().filter(l -> l.contains("phongadmin") || l.contains("ecoadmin") || l.contains("flag") || l.contains("compensate") || l.contains("tntd reward")).count();
        assertEquals(0, adminOnlyInPlayer, "người thường không được thấy lệnh admin");
        long adminOnlyInAdmin = admin.stream().filter(l -> l.contains("phongadmin") || l.contains("ecoadmin") || l.contains("flag") || l.contains("compensate") || l.contains("tntd reward")).count();
        assertEquals(5, adminOnlyInAdmin, "admin thấy đủ 5 lệnh admin");
        for (String l : admin) assertFalse(l.contains("§l"));
    }

    @Test
    void combatHudFixedWidthAndAutoHide() {
        String line = CombatHudTask.buildLine("abc", 40);
        assertEquals(40, line.length(), "độ rộng cố định");
        assertTrue(line.startsWith("abc"));
        assertEquals(40, CombatHudTask.buildLine("x".repeat(60), 40).length(), "cắt nếu quá dài");
        long now = 1_000_000L;
        assertTrue(CombatHudTask.shouldShow(now - 1000, now, true));
        assertFalse(CombatHudTask.shouldShow(now - 6001, now, true), "tự ẩn sau 6 giây");
        assertFalse(CombatHudTask.shouldShow(now, now, false), "tôn trọng /caidat tắt damageCard");
        assertEquals(6000L, CombatHudTask.HIDE_MS);
        // P47: thanh hình chữ nhật 10 ô (máu/mana/tu vi) thay cho chữ HP thô
        String bar = CombatHudTask.bar10(0.5, "#EF4444", "#3F1D1D");
        assertTrue(bar.contains("█████"), "nửa thanh fill: " + bar);
    }

    @Test
    void notifyServiceHasFourLevelsAndColorCoding() {
        assertEquals(4, NotifyService.Level.values().length);
        assertEquals("§b", NotifyService.colorOf(NotifyService.Level.INFO));
        assertEquals("§a", NotifyService.colorOf(NotifyService.Level.SUCCESS));
        assertEquals("§e", NotifyService.colorOf(NotifyService.Level.WARN));
        assertEquals("§c", NotifyService.colorOf(NotifyService.Level.ERROR));
        for (NotifyService.Level lvl : NotifyService.Level.values()) {
            String f = NotifyService.format(lvl, "xin chào");
            assertTrue(f.contains("xin chào"));
            assertFalse(f.contains("§l"), "không bold");
        }
    }

    @Test
    void settingsServiceTopLevelPersistsDefaults(@TempDir Path dir) throws Exception {
        Database db = new Database(dir.toFile(), Logger.getLogger("HelpVisTest"));
        db.loadAsync(UUID.randomUUID(), "T").get(5, TimeUnit.SECONDS);
        vn.aphongvn.phong.core.gui.SettingsService svc = new vn.aphongvn.phong.core.gui.SettingsService(db);
        UUID u = UUID.randomUUID();
        assertTrue(svc.isEnabled(u, "publicProfile"));
        svc.toggle(u, "publicProfile");
        assertFalse(svc.isEnabled(u, "publicProfile"));
        assertNotNull(TextStyle.smallCaps("Cài đặt"));
        db.shutdown();
    }
}
