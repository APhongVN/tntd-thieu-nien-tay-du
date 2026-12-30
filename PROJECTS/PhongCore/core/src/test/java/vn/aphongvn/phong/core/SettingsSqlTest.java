package vn.aphongvn.phong.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vn.aphongvn.phong.core.gui.SettingsService;

import java.nio.file.Path;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;

/** Chặng 7.3 — SettingsService + bảng SQL `player_settings` (/caidat): lưu bền, nạp lại, công tắc mặc định an toàn. */
class SettingsSqlTest {

    @Test
    void settingsPersistInSqlPlayerSettingsTable(@TempDir Path dir) throws Exception {
        Database db = new Database(dir.toFile(), Logger.getLogger("SettingsSqlTest"));
        assertTrue(db.isConnectionOk());
        db.loadAsync(UUID.randomUUID(), "T").get(5, TimeUnit.SECONDS);

        UUID u = UUID.randomUUID();
        SettingsService svc = new SettingsService(db);
        assertTrue(svc.isEnabled(u, "scoreboard"), "mặc định bật");
        assertTrue(svc.isEnabled(u, "damageCard"));
        assertTrue(svc.toggle(u, "scoreboard"));
        assertFalse(svc.isEnabled(u, "scoreboard"), "đã tắt");
        assertTrue(svc.toggle(u, "damageCard"));
        assertFalse(svc.isEnabled(u, "damageCard"));
        assertTrue(svc.toggle(u, "music"));
        assertFalse(svc.isEnabled(u, "music"));
        // vfx MEDIUM -> LOW -> HIGH
        svc.toggle(u, "vfx");
        assertEquals("LOW", svc.get(u).vfx);
        // Gate C: toggle phím chiêu 1-4
        assertFalse(svc.get(u).comboHotbar, "mặc định tắt phím 1-4");
        assertTrue(svc.toggle(u, "comboHotbar"));
        assertTrue(svc.get(u).comboHotbar);
        assertEquals("LOW", svc.vfxLevel(u));
        Thread.sleep(250);

        String raw = db.loadPlayerSettings(u);
        assertNotNull(raw, "đã ghi bảng player_settings");
        assertTrue(raw.contains("false"), "json lưu trạng thái tắt");
        SettingsService reloaded = new SettingsService(db);
        assertFalse(reloaded.isEnabled(u, "scoreboard"), "nạp lại từ SQL giữ nguyên cài đặt");
        assertEquals("LOW", reloaded.get(u).vfx);

        // Người chơi khác độc lập
        vn.aphongvn.phong.core.gui.PlayerSettings.Data other = svc.get(UUID.randomUUID());
        assertTrue(other.scoreboard);
        db.shutdown();
    }
}
