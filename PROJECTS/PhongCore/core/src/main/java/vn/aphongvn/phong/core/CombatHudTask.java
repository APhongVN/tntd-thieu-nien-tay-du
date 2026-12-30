package vn.aphongvn.phong.core;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import vn.aphongvn.phong.api.TextStyle;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * CombatHudTask — ActionBar HUD chiến đấu cố định độ rộng (40 ký tự), tự ẩn sau 6 giây không đánh,
 * tôn trọng công tắc `/caidat` (damageCard) — Chặng 7.3 (IDEA-0742).
 */
public final class CombatHudTask {

    public static final long HIDE_MS = 6000L;
    public static final int WIDTH = 40;

    private final PhongCore plugin;
    private final ConcurrentHashMap<UUID, long[]> lastCombat = new ConcurrentHashMap<>(); // {lastHitAt, lastHp}
    private final ConcurrentHashMap<UUID, Boolean> showing = new ConcurrentHashMap<>();
    /** Gate C: khoảng thời gian nhường ActionBar cho ComboHudTask của PhongSkills. */
    private final ConcurrentHashMap<UUID, Long> comboUntil = new ConcurrentHashMap<>();

    public CombatHudTask(PhongCore plugin) {
        this.plugin = plugin;
    }

    /** Gọi từ PhongSkills mỗi khi combo/HUD kỹ năng đang hiển thị để không bị ActionBar chiến đấu ghi đè. */
    public void markCombo(Player p, long holdMs) {
        if (p == null) return;
        comboUntil.put(p.getUniqueId(), System.currentTimeMillis() + Math.max(0L, holdMs));
    }

    public boolean isComboHeld(UUID id, long now) {
        Long until = comboUntil.get(id);
        if (until == null) return false;
        if (now >= until) { comboUntil.remove(id); return false; }
        return true;
    }

    public void start() {
        Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 20L, 10L);
    }

    /** Ghi nhận vừa đánh trúng kẻ địch (gọi từ listener PhongSkills/PhongRpg nếu nối). */
    public void markCombat(Player p, double lastDamage) {
        if (p == null) return;
        lastCombat.put(p.getUniqueId(), new long[]{System.currentTimeMillis(), Math.round(lastDamage)});
    }

    /** Dựng dòng ActionBar cố định độ rộng: nội dung được cắt/căn phải bằng khoảng trắng để không giật layout. */
    public static String buildLine(String content, int width) {
        String c = content == null ? "" : content;
        if (c.length() > width) return c.substring(0, width);
        StringBuilder sb = new StringBuilder(c);
        while (sb.length() < width) sb.append(' ');
        return sb.toString();
    }

    public static boolean shouldShow(long lastCombatAt, long now, boolean settingOn) {
        return settingOn && (now - lastCombatAt) <= HIDE_MS;
    }

    public void tick() {
        // P47: ActionBar không còn hiện số máu/mana — thanh máu/mana/tu vi hình chữ nhật
        // được vẽ tập trung bởi PhongSkills.ComboHudTask.
    }

    /** P47: dựng thanh hình chữ nhật 10 ô cho vòng lặp ngoài (màu hex legacy). */
    public static String bar10(double ratio, String fillHex, String emptyHex) {
        double r = Math.max(0.0, Math.min(1.0, ratio));
        int filled = (int) Math.round(r * 10.0);
        String fc = vn.aphongvn.phong.api.TextStyle.hexTag(fillHex);
        String ec = vn.aphongvn.phong.api.TextStyle.hexTag(emptyHex);
        return fc + "█".repeat(filled) + ec + "█".repeat(10 - filled);
    }

    private static void sendActionBar(Player p, Component comp) {
        try {
            p.getClass().getMethod("sendActionBar", Component.class).invoke(p, comp);
        } catch (Throwable t) {
            vn.aphongvn.phong.api.Diag.debug("CombatHudTask.actionBar", t);
        }
    }
}
