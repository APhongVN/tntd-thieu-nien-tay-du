package vn.tntd.bot;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import vn.aphongvn.phong.api.TextStyle;
import vn.aphongvn.phong.core.PhongCore;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * PlayerSupportService — Trợ lý theo dõi tiến trình & bảo vệ người chơi (ĐẠI TU 100 ĐIỂM §11):
 *  - Gợi ý chủ động theo trạng thái (chưa chọn tướng, thiếu kỹ năng, ở hub lâu, chưa có XP, sự kiện).
 *  - Chống làm phiền: cooldown chủ đề, tối đa 3 gợi ý/10 phút, tôn trọng cài đặt `reminder`.
 *  - Giám sát bất thường (chat spam, lặp lệnh): ghi log + cảnh báo admin qua PhongOps/PhongBot, KHÔNG tự trừng phạt.
 *  - Không lưu IP/PII; chỉ dùng tên hiển thị trong game.
 */
public final class PlayerSupportService implements Listener {

    private static final class PlayerState {
        final long joinedAt = System.currentTimeMillis();
        final SupportLogic.Tracker tracker = new SupportLogic.Tracker();
        final Deque<Long> chatTimes = new ArrayDeque<>();
        final Deque<Long> cmdTimes = new ArrayDeque<>();
        final Map<String, Deque<Long>> cmdByKey = new ConcurrentHashMap<>();
        long lastRiskAlert = 0L;
    }

    private final PhongBotPlugin plugin;
    private final Map<UUID, PlayerState> states = new ConcurrentHashMap<>();
    private final Map<String, Integer> commandCount = new ConcurrentHashMap<>();
    private int taskId = -1;
    private int tipTaskId = -1;
    private int tipCursor = 0;
    private static final String[] TIPS = {
            "Gõ §e/tntd §fđể mở Đại Sảnh, hoặc chuột phải §eLa Bàn Tây Du §ftrong túi đồ!",
            "Đủ tầng 9/9 và đủ XP tu vi? Dùng §e/dotpha §fđể đột phá lên cảnh giới mới!",
            "Mỗi ngày vào §e/thebai §fnhận §a1 lượt rút miễn phí §f(reset 00:00 giờ VN)!",
            "Đổi phím 4 kỹ năng tùy ý tại §e/settings §f— vũ khí cờ độc lập hoàn toàn với tướng!",
            "Đạt cảnh giới §dHóa Thần §f(6/9) mở lệnh §e/fly§f và §a5 kho chứa §f(/kho)!",
            "Tham gia §e/nhiemvu §fvà §e/boss §f20:00 hàng tuần để kiếm hàng nghìn §eLinh Thạch§f!"
    };

    public PlayerSupportService(PhongBotPlugin plugin) {
        this.plugin = plugin;
    }

    public void start() {
        if (taskId != -1) return;
        taskId = Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 100L, 80L).getTaskId();
        // P46: Phát lời nhắc định kỳ mỗi 10 phút có khoảng trắng trên & dưới
        tipTaskId = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (Bukkit.getOnlinePlayers().isEmpty()) return;
            String tip = TIPS[tipCursor++ % TIPS.length];
            String msg = "\n§8§m────────────────────────────────\n"
                    + "§8[§bTNTD§8] §f" + tip
                    + "\n§8§m────────────────────────────────\n";
            for (Player online : Bukkit.getOnlinePlayers()) {
                if (remindersEnabled(online)) online.sendMessage(TextStyle.plainStyle(TextStyle.legacy(msg)));
            }
        }, 6000L, 12000L).getTaskId();
    }

    public void stop() {
        if (taskId != -1) {
            Bukkit.getScheduler().cancelTask(taskId);
            taskId = -1;
        }
        if (tipTaskId != -1) {
            Bukkit.getScheduler().cancelTask(tipTaskId);
            tipTaskId = -1;
        }
        states.clear();
        commandCount.clear();
    }

    public int commandCountOf(String cmd) {
        return commandCount.getOrDefault(cmd.toLowerCase(), 0);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        states.put(e.getPlayer().getUniqueId(), new PlayerState());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        states.remove(e.getPlayer().getUniqueId());
    }

    /** Đếm chat để phát hiện spam (chỉ cảnh báo admin, không tự động mute). */
    @SuppressWarnings("deprecation")
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent e) {
        Player p = e.getPlayer();
        PlayerState st = states.computeIfAbsent(p.getUniqueId(), k -> new PlayerState());
        long now = System.currentTimeMillis();
        synchronized (st.chatTimes) {
            st.chatTimes.addLast(now);
            while (!st.chatTimes.isEmpty() && now - st.chatTimes.peekFirst() > 10_000L) st.chatTimes.pollFirst();
            int n = st.chatTimes.size();
            if (SupportLogic.isChatSpam(n, 10_000L) && now - st.lastRiskAlert > 120_000L) {
                st.lastRiskAlert = now;
                alertRisk(SupportLogic.riskAlert(p.getName(), "chat liên tục", n, 10_000L));
            }
        }
    }

    /** Đếm lệnh để phát hiện vòng lặp tự động hóa bất thường (chỉ cảnh báo admin). */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCommand(PlayerCommandPreprocessEvent e) {
        Player p = e.getPlayer();
        String raw = e.getMessage() == null ? "" : e.getMessage().trim();
        if (!raw.startsWith("/")) return;
        String key = raw.substring(1).toLowerCase().split("\\s+")[0];
        if (key.isEmpty() || key.equals("call") || key.equals("c")) return;
        long now = System.currentTimeMillis();
        PlayerState st = states.computeIfAbsent(p.getUniqueId(), k -> new PlayerState());
        Deque<Long> q = st.cmdByKey.computeIfAbsent(key, k -> new ArrayDeque<>());
        synchronized (q) {
            q.addLast(now);
            while (!q.isEmpty() && now - q.peekFirst() > 10_000L) q.pollFirst();
            if (SupportLogic.isCommandLoop(q.size(), 10_000L) && now - st.lastRiskAlert > 120_000L) {
                st.lastRiskAlert = now;
                alertRisk(SupportLogic.riskAlert(p.getName(), "lặp lệnh /" + key, q.size(), 10_000L));
            }
        }
        synchronized (st.cmdTimes) {
            st.cmdTimes.addLast(now);
            while (!st.cmdTimes.isEmpty() && now - st.cmdTimes.peekFirst() > 60_000L) st.cmdTimes.pollFirst();
            if (st.cmdTimes.size() > 90 && now - st.lastRiskAlert > 120_000L) {
                st.lastRiskAlert = now;
                alertRisk(SupportLogic.riskAlert(p.getName(), "mật độ lệnh cao", st.cmdTimes.size(), 60_000L));
            }
        }
        commandCount.merge(key, 1, Integer::sum);
    }

    private void alertRisk(String text) {
        plugin.getLogger().warning(text);
        try {
            // Ghi log qua PhongOps/PhongBot sink và thông báo admin đang online (mềm, không xử phạt)
            for (Player admin : Bukkit.getOnlinePlayers()) {
                if (admin.hasPermission("phong.bot.admin") || admin.hasPermission("phong.admin") || admin.isOp()) {
                    admin.sendMessage(TextStyle.plainStyle(TextStyle.legacy("§e[TNTD] §7" + text)));
                }
            }
        } catch (Throwable ignored) { }
    }

    private void tick() {
        for (Player p : Bukkit.getOnlinePlayers()) {
            try {
                PlayerState st = states.computeIfAbsent(p.getUniqueId(), k -> new PlayerState());
                long now = System.currentTimeMillis();
                long onlineSec = Math.max(0L, (now - st.joinedAt) / 1000L);
                if (onlineSec < 15L) continue;
                if (!remindersEnabled(p)) continue;
                String hero = heroOf(p);
                int rank = rankOf(p);
                boolean hasSkills = hasAllFourSkills(p);
                boolean inHub = p.getWorld() != null && "world_hub".equals(p.getWorld().getName());
                boolean eventActive = isEventActive();
                String hint = SupportLogic.pickHint(hero, rank, hasSkills, inHub, onlineSec, eventActive);
                if (hint == null || hint.isEmpty()) continue;
                String topic = hero.isEmpty() ? "no_hero" : !hasSkills ? "skills" : eventActive ? "event" : inHub ? "hub" : "xp";
                if (!st.tracker.canSend(topic, now)) continue;
                st.tracker.markSent(topic, now);
                sendHint(p, hero, hint);
            } catch (Throwable t) {
                vn.aphongvn.phong.api.Diag.debug("PlayerSupportService.tick", t);
            }
        }
    }

    private boolean remindersEnabled(Player p) {
        try {
            PhongCore core = PhongCore.get();
            if (core != null && core.settingsService() != null) return core.settingsService().isEnabled(p.getUniqueId(), "reminder");
        } catch (Throwable ignored) { }
        return true;
    }

    private void sendHint(Player p, String hero, String hint) {
        try {
            String text = "§b[TNTD] §7" + hint;
            p.sendMessage(TextStyle.plainStyle(TextStyle.legacy(text)));
            try {
                net.kyori.adventure.text.Component comp = TextStyle.plainStyle(TextStyle.legacy("§b✦ §7" + hint));
                p.getClass().getMethod("sendActionBar", net.kyori.adventure.text.Component.class).invoke(p, comp);
            } catch (Throwable ignored) { }
            String heroTopic = hero == null || hero.isEmpty() ? "hero" : "skill";
            String cmd = hero == null || hero.isEmpty() ? "hero" : "skills";
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                if (!p.isOnline()) return;
                try {
                    net.md_5.bungee.api.chat.TextComponent btn = new net.md_5.bungee.api.chat.TextComponent(" §e[ Mở /" + cmd + " ]");
                    btn.setClickEvent(new net.md_5.bungee.api.chat.ClickEvent(
                            net.md_5.bungee.api.chat.ClickEvent.Action.RUN_COMMAND, "/" + cmd));
                    p.spigot().sendMessage(btn);
                } catch (Throwable ignored) { }
            }, 1L);
            try { p.playSound(p.getLocation(), "ENTITY_EXPERIENCE_ORB_PICKUP", 0.5f, 1.4f); } catch (Throwable ignored) { }
        } catch (Throwable ignored) { }
    }

    private String heroOf(Player p) {
        try {
            var rpg = Bukkit.getPluginManager().getPlugin("PhongRpg");
            if (rpg != null) {
                Object r = rpg.getClass().getMethod("rpg").invoke(rpg);
                Object pr = r.getClass().getMethod("get", Player.class).invoke(r, p);
                Object h = pr.getClass().getField("hero").get(pr);
                return h == null ? "" : String.valueOf(h);
            }
        } catch (Throwable ignored) { }
        return "";
    }

    private int rankOf(Player p) {
        try {
            var rpg = Bukkit.getPluginManager().getPlugin("PhongRpg");
            if (rpg != null) {
                Object r = rpg.getClass().getMethod("rpg").invoke(rpg);
                Object pr = r.getClass().getMethod("get", Player.class).invoke(r, p);
                Object v = pr.getClass().getField("rank").get(pr);
                if (v instanceof Number n) return n.intValue();
            }
        } catch (Throwable ignored) { }
        return 1;
    }

    private boolean hasAllFourSkills(Player p) {
        try {
            for (int i = 0; i <= 3; i++) {
                var it = p.getInventory().getItem(i);
                if (it == null || it.getItemMeta() == null) return false;
                var pdc = it.getItemMeta().getPersistentDataContainer();
                Integer s = pdc.get(new org.bukkit.NamespacedKey("phongrpg", "linhbai_slot"), org.bukkit.persistence.PersistentDataType.INTEGER);
                if (s == null || s != i + 1) return false;
            }
            return true;
        } catch (Throwable t) { return false; }
    }

    private boolean isEventActive() {
        try {
            var world = Bukkit.getPluginManager().getPlugin("PhongWorld");
            if (world != null) {
                Object bb = world.getClass().getMethod("eventBossBar").invoke(world);
                if (bb != null) {
                    Object snap = bb.getClass().getMethod("current").invoke(bb);
                    if (snap != null) {
                        Object phase = snap.getClass().getField("phase").get(snap);
                        if ("ACTIVE".equals(String.valueOf(phase))) return true;
                    }
                }
            }
        } catch (Throwable ignored) { }
        return false;
    }
}
