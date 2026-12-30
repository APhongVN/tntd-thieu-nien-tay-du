package vn.tntd.skills;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitTask;
import vn.aphongvn.phong.api.ItemModelUtil;
import vn.aphongvn.phong.api.TextStyle;
import vn.tntd.rpg.HeroCatalog;
import vn.tntd.rpg.RpgProfile;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ComboHudTask (P47): ActionBar dạng 3 thanh chữ nhật:
 *  - Thanh Máu [█] đỏ, Thanh Mana [█] xanh lam, Thanh Tu Vi [█] xanh lá.
 *  - Không hiện số máu/mana.
 *  - Thanh Tu Vi đầy: nhấp nháy vàng-trắng chạy liên tục.
 *  - Hiện cooldown chiêu [1:3s] gọn phía sau; flash thông báo đẩy sang chat/tellraw.
 */
public final class ComboHudTask {

    public static final long HUD_ACTIVE_MS = 4000L;
    public static final int BAR_LEN = 10;
    private static final long REFRESH_TICKS = 2L;

    private final PhongSkillsPlugin plugin;
    private final Map<UUID, Long> lastActive = new ConcurrentHashMap<>();
    private final Map<UUID, String> flash = new ConcurrentHashMap<>();
    private final Map<UUID, Long> flashUntil = new ConcurrentHashMap<>();
    private BukkitTask task;

    public ComboHudTask(PhongSkillsPlugin plugin) {
        this.plugin = plugin;
    }

    public void markActive(Player p) {
        if (p == null) return;
        lastActive.put(p.getUniqueId(), System.currentTimeMillis());
    }

    /** P47: thông báo lỗi/kích hoạt chuyển sang chat để ActionBar chỉ giữ 3 thanh HUD. */
    public void flashMessage(Player p, String message, long holdMs) {
        if (p == null || message == null || message.isEmpty()) return;
        try {
            p.sendMessage(TextStyle.legacy((message.startsWith("§a") ? "" : "§c") + message));
        } catch (Throwable ignored) { }
        lastActive.put(p.getUniqueId(), System.currentTimeMillis());
    }

    public String sequenceOf(UUID id) {
        ComboCastListener c = plugin.comboCast();
        return c == null ? "" : c.sequenceOf(id);
    }

    public long lastBeatOf(UUID id) {
        ComboCastListener c = plugin.comboCast();
        return c == null ? 0L : c.lastBeatOf(id);
    }

    public void start() {
        if (task != null) return;
        task = Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 10L, REFRESH_TICKS);
    }

    public void stop() {
        if (task != null) { try { task.cancel(); } catch (Throwable ignored) { } task = null; }
        lastActive.clear();
        flash.clear();
        flashUntil.clear();
    }

    /** Xây chuỗi ActionBar 3 thanh hình chữ nhật cho mỗi người chơi. */
    public String buildHud(Player p) {
        double hp = Math.max(0.0, p.getHealth());
        double maxHp = 20.0;
        try {
            if (p.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH) != null) {
                maxHp = Math.max(1.0, p.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH).getValue());
            }
        } catch (Throwable ignored) { }
        double mana = 0, maxMana = 1;
        if (plugin.mana() != null) {
            mana = plugin.mana().current(p);
            maxMana = Math.max(1, plugin.mana().maxMana(p));
        }
        double xpRatio = 0.0;
        try {
            RpgProfile pr = plugin.rpg().get(p);
            long req = pr.requiredXp();
            xpRatio = req <= 0 ? 1.0 : Math.max(0.0, Math.min(1.0, (double) pr.xp / req));
            if (pr.atMaxStep()) xpRatio = 1.0;
        } catch (Throwable ignored) { }

        String hpBar = bar(hp / maxHp, "#EF4444", "#3F1D1D");
        String manaBar = bar(mana / maxMana, "#38BDF8", "#1E293B");
        boolean full = xpRatio >= 0.999;
        String xpBar;
        if (full) {
            long phase = (System.currentTimeMillis() / 150L) % 2;
            String c1 = phase == 0 ? "#FFD700" : "#FFFFFF";
            String c2 = phase == 0 ? "#F59E0B" : "#FFD700";
            xpBar = TextStyle.hexTag(c1) + "█".repeat(BAR_LEN) + TextStyle.hexTag(c2) + "▌";
        } else {
            xpBar = bar(xpRatio, "#22C55E", "#0F2E1B");
        }
        String actions = actionsLine(p);
        return "§c❤ " + hpBar + " §b✦ " + manaBar + " §a❈ " + xpBar + actions;
    }

    private static String bar(double ratio, String fillHex, String emptyHex) {
        int filled = (int) Math.round(Math.max(0.0, Math.min(1.0, ratio)) * BAR_LEN);
        return TextStyle.hexTag(fillHex) + "█".repeat(filled)
                + TextStyle.hexTag(emptyHex) + "█".repeat(BAR_LEN - filled);
    }

    private String actionsLine(Player p) {
        try {
            if (plugin.skills() == null) return "";
            StringBuilder sb = new StringBuilder();
            int[] custom = null;
            try {
                if (vn.aphongvn.phong.core.PhongCore.get() != null
                        && vn.aphongvn.phong.core.PhongCore.get().settingsService() != null) {
                    custom = vn.aphongvn.phong.core.PhongCore.get().settingsService()
                            .settings().get(p.getUniqueId()).skillHotbar;
                }
            } catch (Throwable ignored) { }
            for (int i = 0; i < 4; i++) {
                long remMs = plugin.skills().cooldownRemainingMs(p, i + 1);
                if (remMs > 0) {
                    int key = (custom != null && custom.length == 4) ? custom[i] + 1 : i + 1;
                    sb.append(" §8[§e").append(key).append("§8:§c").append((remMs + 999) / 1000).append("s§8]");
                }
            }
            return sb.toString();
        } catch (Throwable ignored) { return ""; }
    }

    private void tick() {
        for (Player p : Bukkit.getOnlinePlayers()) {
            try {
                String line = buildHud(p);
                sendBar(p, line);
            } catch (Throwable ignored) { }
        }
    }

    public void sendBar(Player p, String text) {
        try {
            Component c = TextStyle.legacyAllowBold(text == null ? "" : text);
            try { p.getClass().getMethod("sendActionBar", Component.class).invoke(p, c); }
            catch (Throwable t) {
                p.spigot().sendMessage(net.md_5.bungee.api.ChatMessageType.ACTION_BAR,
                        net.md_5.bungee.api.chat.TextComponent.fromLegacyText(text));
            }
        } catch (Throwable ignored) {}
    }

    public void clear(UUID uuid) { statesRemove(uuid); }
    public void clearAll() { lastActive.clear(); flash.clear(); flashUntil.clear(); }
    private void statesRemove(UUID uuid) { lastActive.remove(uuid); flash.remove(uuid); flashUntil.remove(uuid); }
}
