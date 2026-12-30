package vn.aphongvn.phong.core.gui;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * PlayerSettings — lưu trong module_data "settings" (SQLite) — IDEA-0732.
 * Toggle: scoreboard, vfx, damage card, music, ai offline, trade/party, profile public.
 */
public final class PlayerSettings {

    public static final class Data {
        public boolean scoreboard = true;
        public boolean damageCard = true;
        public boolean music = true;
        public boolean aiOffline = true;
        public boolean allowTrade = true;
        public boolean publicProfile = true;
        public boolean comboHotbar = false; // Gate C: phím 1-4 trên vũ khí khi bật chế độ chiến đấu (Shift+F)
        public boolean reminder = true; // Gợi ý chủ động từ AI theo dõi tiến trình
        public boolean showCompass = true; // P45: bật/tắt La Bàn Tây Du trong kho đồ
        public boolean hideArmor = false; // P45: ẩn hiển thị giáp trên người (chỉ về mặt hình ảnh)
        public int[] skillHotbar = {0, 1, 2, 3}; // P45: vị trí ô hotbar (0..8) cho 4 kỹ năng
        /** P47: người chơi có thể tự nhập phím/số ô tùy chỉnh đang chờ gán hay không. */
        public int pendingSkillSlot = -1;
        public String vfx = "MEDIUM"; // HIGH | MEDIUM | LOW
    }

    private final java.util.Map<UUID, Data> cache = new ConcurrentHashMap<>();
    private final java.util.function.BiFunction<UUID, String, String> loader;
    private final java.util.function.BiConsumer<UUID, Data> saver;

    public PlayerSettings(java.util.function.BiFunction<UUID, String, String> loader,
                          java.util.function.BiConsumer<UUID, Data> saver) {
        this.loader = loader;
        this.saver = saver;
    }

    public Data get(UUID uuid) {
        return cache.computeIfAbsent(uuid, k -> {
            Data d = new Data();
            try {
                String json = loader.apply(k, "settings");
                if (json != null && !json.isEmpty()) {
                    Data parsed = new com.google.gson.Gson().fromJson(json, Data.class);
                    if (parsed != null) d = parsed;
                }
            } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongCore/core/src/main/java/vn/aphongvn/phong/core/gui/PlayerSettings.java", ignored); }
            return d;
        });
    }

    public boolean toggle(UUID uuid, String key) {
        Data d = get(uuid);
        switch (key) {
            case "scoreboard": d.scoreboard = !d.scoreboard; break;
            case "damageCard": d.damageCard = !d.damageCard; break;
            case "music": d.music = !d.music; break;
            case "aiOffline": d.aiOffline = !d.aiOffline; break;
            case "allowTrade": d.allowTrade = !d.allowTrade; break;
            case "publicProfile": d.publicProfile = !d.publicProfile; break;
            case "comboHotbar": d.comboHotbar = !d.comboHotbar; break;
            case "reminder": d.reminder = !d.reminder; break;
            case "showCompass": d.showCompass = !d.showCompass; break;
            case "hideArmor": d.hideArmor = !d.hideArmor; break;
            case "skillPreset":
                cycleSkillSlot(d, 0);
                break;
            case "skillSlot1": cycleSkillSlot(d, 0); break;
            case "skillSlot2": cycleSkillSlot(d, 1); break;
            case "skillSlot3": cycleSkillSlot(d, 2); break;
            case "skillSlot4": cycleSkillSlot(d, 3); break;
            case "vfx":
                d.vfx = d.vfx.equals("HIGH") ? "MEDIUM" : d.vfx.equals("MEDIUM") ? "LOW" : "HIGH";
                break;
            default: return false;
        }
        save(uuid, d);
        return true;
    }

    /** P46: Đổi tùy ý phím hotbar (ô 1..9) cho từng kỹ năng 1..4 — không trùng nhau! */
    public static void cycleSkillSlot(Data d, int skillIdx) {
        if (d.skillHotbar == null || d.skillHotbar.length != 4) d.skillHotbar = new int[]{0, 1, 2, 3};
        int cur = d.skillHotbar[skillIdx];
        for (int step = 1; step <= 9; step++) {
            int cand = (cur + step) % 9;
            boolean used = false;
            for (int k = 0; k < 4; k++) {
                if (k != skillIdx && d.skillHotbar[k] == cand) { used = true; break; }
            }
            if (!used) {
                d.skillHotbar[skillIdx] = cand;
                return;
            }
        }
    }

    /** P47: gán trực tiếp ô hotbar (0..8) cho kỹ năng skillIdx (0..3), kiểm tra không trùng; lưu DB. */
    public boolean setSkillSlot(UUID uuid, int skillIdx, int slotZeroBased) {
        if (uuid == null || skillIdx < 0 || skillIdx > 3 || slotZeroBased < 0 || slotZeroBased > 8) return false;
        Data d = get(uuid);
        if (d.skillHotbar == null || d.skillHotbar.length != 4) d.skillHotbar = new int[]{0, 1, 2, 3};
        for (int k = 0; k < 4; k++) {
            if (k != skillIdx && d.skillHotbar[k] == slotZeroBased) return false;
        }
        d.skillHotbar[skillIdx] = slotZeroBased;
        d.pendingSkillSlot = -1;
        save(uuid, d);
        return true;
    }

    public void beginSkillSlotInput(UUID uuid, int skillIdx) {
        if (uuid == null || skillIdx < 0 || skillIdx > 3) return;
        Data d = get(uuid);
        d.pendingSkillSlot = skillIdx;
        save(uuid, d);
    }

    public void cancelSkillSlotInput(UUID uuid) {
        if (uuid == null) return;
        Data d = get(uuid);
        d.pendingSkillSlot = -1;
        save(uuid, d);
    }

    private void save(UUID uuid, Data d) {
        try { saver.accept(uuid, d); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongCore/core/src/main/java/vn/aphongvn/phong/core/gui/PlayerSettings.java", ignored); }
    }
}
