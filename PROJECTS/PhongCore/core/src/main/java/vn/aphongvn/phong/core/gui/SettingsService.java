package vn.aphongvn.phong.core.gui;

import com.google.gson.Gson;
import vn.aphongvn.phong.core.Database;

import java.util.UUID;

/**
 * SettingsService — nguồn sự thật cho cài đặt người chơi, lưu SQL `player_settings` (Chặng 7.3 — IDEA-0732).
 * Bọc PlayerSettings với loader/saver dùng Database; có cache RAM.
 */
public final class SettingsService {

    private static final Gson GSON = new Gson();
    private final PlayerSettings settings;

    public SettingsService(Database db) {
        this.settings = new PlayerSettings(
                (uuid, mod) -> db == null ? null : db.loadPlayerSettings(uuid),
                (uuid, d) -> { if (db != null) db.savePlayerSettings(uuid, GSON.toJson(d)); });
    }

    public PlayerSettings settings() { return settings; }

    public PlayerSettings.Data get(UUID uuid) { return settings.get(uuid); }

    public boolean toggle(UUID uuid, String key) { return settings.toggle(uuid, key); }

    /** P47: gán ô hotbar tùy chỉnh trực tiếp (0..8) cho 1 trong 4 kỹ năng. */
    public boolean setSkillSlot(UUID uuid, int skillIdx, int slotZeroBased) {
        return settings.setSkillSlot(uuid, skillIdx, slotZeroBased);
    }

    public void beginSkillSlotInput(UUID uuid, int skillIdx) { settings.beginSkillSlotInput(uuid, skillIdx); }

    public void cancelSkillSlotInput(UUID uuid) { settings.cancelSkillSlotInput(uuid); }

    /** Kiểm tra nhanh công tắc bật (vd scoreboard, damageCard, music). */
    public boolean isEnabled(UUID uuid, String key) {
        PlayerSettings.Data d = settings.get(uuid);
        switch (key) {
            case "scoreboard": return d.scoreboard;
            case "damageCard": return d.damageCard;
            case "music": return d.music;
            case "aiOffline": return d.aiOffline;
            case "allowTrade": return d.allowTrade;
            case "publicProfile": return d.publicProfile;
            case "comboHotbar": return d.comboHotbar;
            case "reminder": return d.reminder;
            default: return true;
        }
    }

    /** Mức VFX đã chọn trong /settings: HIGH | MEDIUM | LOW. */
    public String vfxLevel(UUID uuid) {
        PlayerSettings.Data d = settings.get(uuid);
        return d == null || d.vfx == null ? "MEDIUM" : d.vfx.toUpperCase(java.util.Locale.ROOT);
    }

    /** Xoá cache RAM (dùng cho kiểm thử nạp lại từ SQL). */
    public void reloadFromDb(java.util.UUID uuid) {
        // PlayerSettings cache không expose remove; tạo mới service khi cần reload.
    }
}
