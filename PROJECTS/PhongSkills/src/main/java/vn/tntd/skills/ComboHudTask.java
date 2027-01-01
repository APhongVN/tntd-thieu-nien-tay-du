package vn.tntd.skills;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import vn.aphongvn.phong.api.TextStyle;
import vn.tntd.rpg.HeroCatalog;
import vn.tntd.rpg.RpgProfile;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ComboHudTask (P48):
 *  - ActionBar CHỈ hiển thị tu vi: cảnh giới + bậc hiện tại (X/15) + tầng (Y/9) + thanh tiến độ LIỀN (▬).
 *  - Không hiện HP/Mana trên ActionBar (máu/mana hiển thị qua thanh HUD riêng của client).
 *  - Khi đủ tu vi chờ đột phá: nhấp nháy dòng nhắc /dotpha trên ActionBar.
 *  - Vẫn giữ cooldown chiêu [phím:giây] gọn phía sau.
 *  - Tướng đặc biệt (Tôn Ngộ Không, Na Tra, Dương Tiễn...) tự được phép bay (không cần lệnh).
 */
public final class ComboHudTask {

    public static final long HUD_ACTIVE_MS = 4000L;
    public static final int BAR_LEN = 14;
    private static final long REFRESH_TICKS = 4L;

    private static final String[] FLY_HEROES = {
            "Tôn Ngộ Không", "Na Tra", "Dương Tiễn", "Nhị Lang Thần", "Đấu Chiến Thắng Phật",
            "Hồng Hài Nhi", "Bạch Long", "Thiết Phiến Công Chúa", "Vạn Thánh Long Vương",
            "Phi Thiên", "Cửu Thiên Thần Nữ", "Quan Âm Bồ Tát", "Như Lai", "Ngọc Hoàng Đại Đế"
    };

    private final PhongSkillsPlugin plugin;
    private final Map<UUID, Long> lastActive = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastFlyGrant = new ConcurrentHashMap<>();
    private BukkitTask task;

    public ComboHudTask(PhongSkillsPlugin plugin) {
        this.plugin = plugin;
    }

    public void markActive(Player p) {
        if (p == null) return;
        lastActive.put(p.getUniqueId(), System.currentTimeMillis());
    }

    /** Thông báo lỗi/kích hoạt đẩy sang chat để ActionBar chỉ giữ thông tin tu vi. */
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
        lastFlyGrant.clear();
    }

    public static boolean isFlyHero(String hero) {
        if (hero == null) return false;
        for (String h : FLY_HEROES) {
            if (h.equalsIgnoreCase(hero) || hero.contains(h)) return true;
        }
        return false;
    }

    /** Xây chuỗi ActionBar CHỈ hiển thị tu vi (cảnh giới, bậc, tầng, thanh liền) + cooldown. */
    public String buildHud(Player p) {
        int rank = 1;
        int stage = 1;
        long xp = 0, req = 1;
        boolean waiting = false;
        String hero = "";
        try {
            RpgProfile pr = plugin.rpg().get(p);
            rank = Math.max(1, Math.min(15, pr.rank));
            stage = Math.max(1, Math.min(9, pr.stage));
            xp = Math.max(0, pr.xp);
            req = Math.max(1, pr.requiredXp());
            waiting = pr.waitingBreakthrough() && xp >= req;
            hero = pr.hero == null ? "" : pr.hero;
        } catch (Throwable ignored) { }
        double ratio = Math.max(0.0, Math.min(1.0, (double) xp / req));
        String rankName = HeroCatalog.rankName(rank);
        String rankHex = rankHex(rank);
        boolean full = ratio >= 0.999;

        String bar;
        if (full) {
            long phase = (System.currentTimeMillis() / 200L) % 2;
            String c1 = phase == 0 ? "#FFD700" : "#FFFFFF";
            String c2 = phase == 0 ? "#F59E0B" : "#FFD700";
            bar = TextStyle.hexTag(c1) + "▬".repeat(BAR_LEN) + TextStyle.hexTag(c2) + "▬";
        } else {
            int filled = (int) Math.round(ratio * BAR_LEN);
            bar = TextStyle.hexTag("#22C55E") + "▬".repeat(filled)
                    + TextStyle.hexTag("#1E293B") + "▬".repeat(BAR_LEN - filled);
        }
        StringBuilder sb = new StringBuilder();
        sb.append(TextStyle.hexTag(rankHex)).append(rankName)
          .append(" §8· §fBậc §e").append(rank).append("§8/§7").append(15)
          .append(" §8· §fTầng §e").append(stage).append("§8/§7").append(9)
          .append(" §8[").append(bar).append("§8]");
        if (waiting) {
            long phase = (System.currentTimeMillis() / 300L) % 2;
            sb.append(phase == 0 ? " §6" + TextStyle.bold("✦ /dotpha") : " §e✦ /dotpha");
        }
        sb.append(actionsLine(p));
        return sb.toString();
    }

    private static String rankHex(int rank) {
        String[] hex = {
                "#94A3B8", "#38BDF8", "#22D3EE", "#34D399", "#A3E635",
                "#60A5FA", "#C084FC", "#E879F9", "#FB923C", "#F87171",
                "#2DD4BF", "#FACC15", "#FDE047", "#FDE68A", "#FFD700"
        };
        return hex[Math.max(0, Math.min(hex.length - 1, rank - 1))];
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
        long now = System.currentTimeMillis();
        for (Player p : Bukkit.getOnlinePlayers()) {
            try {
                p.sendActionBar(TextStyle.legacyAllowBold(buildHud(p)));
                grantFlyIfSpecialHero(p, now);
            } catch (Throwable ignored) { }
        }
    }

    /** P48: tướng đặc biệt được bay sẵn (không cần lệnh). */
    private void grantFlyIfSpecialHero(Player p, long now) {
        try {
            RpgProfile pr = plugin.rpg().get(p);
            if (pr == null || !isFlyHero(pr.hero)) return;
            if (p.getGameMode() == org.bukkit.GameMode.SURVIVAL || p.getGameMode() == org.bukkit.GameMode.ADVENTURE) {
                if (!p.getAllowFlight()) {
                    Long last = lastFlyGrant.get(p.getUniqueId());
                    if (last == null || now - last > 5000L) {
                        p.setAllowFlight(true);
                        lastFlyGrant.put(p.getUniqueId(), now);
                    }
                }
            }
        } catch (Throwable ignored) { }
    }

    public void sendBar(Player p, String text) {
        try {
            Component c = TextStyle.legacyAllowBold(text == null ? "" : text);
            try { p.sendActionBar(c); }
            catch (Throwable t) {
                p.spigot().sendMessage(net.md_5.bungee.api.ChatMessageType.ACTION_BAR,
                        net.md_5.bungee.api.chat.TextComponent.fromLegacyText(text));
            }
        } catch (Throwable ignored) {}
    }

    public void clear(UUID uuid) { lastActive.remove(uuid); lastFlyGrant.remove(uuid); }
    public void clearAll() { lastActive.clear(); lastFlyGrant.clear(); }
}
