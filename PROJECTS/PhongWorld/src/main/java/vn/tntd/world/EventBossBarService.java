package vn.tntd.world;

import net.kyori.adventure.bossbar.BossBar;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * EventBossBarService — BossBar sự kiện động cho mọi người chơi:
 *  - Tên sự kiện, đếm ngược chính xác, thanh tiến độ, đổi màu cảnh báo khi ≤10 phút còn lại.
 *  - Hỗ trợ đếm ngược trước sự kiện (30 phút), tự xóa khi kết thúc, không trùng/cũ.
 *  - Người chơi vào sau nhận ngay bar hiện tại; đăng xuất gỡ sạch.
 */
public final class EventBossBarService implements Listener {

    private final Plugin plugin;
    private final EventCalendarService calendar;
    private final Map<UUID, BossBar> bars = new ConcurrentHashMap<>();
    private final Map<UUID, String> lastState = new ConcurrentHashMap<>();
    private int taskId = -1;
    private volatile EventBossBarLogic.Snapshot current = null;

    public EventBossBarService(Plugin plugin, EventCalendarService calendar) {
        this.plugin = plugin;
        this.calendar = calendar;
    }

    public void start() {
        if (taskId != -1L) return;
        taskId = Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 20L, 20L).getTaskId();
    }

    public void stop() {
        if (taskId != -1L) {
            Bukkit.getScheduler().cancelTask((int) taskId);
            taskId = -1;
        }
        for (Player p : Bukkit.getOnlinePlayers()) hide(p);
        bars.clear();
        lastState.clear();
    }

    public EventBossBarLogic.Snapshot current() { return current; }

    private EventBossBarLogic.Snapshot nextSnapshot() {
        try {
            LocalDateTime now = LocalDateTime.now(EventBossBarLogic.ZONE_VN);
            // Ưu tiên sự kiện đang diễn ra; nếu không có, xét sự kiện sắp tới hôm nay/ngày mai
            for (EventCalendar.EventDef d : calendar.activeOrDefaultEvents(now.toLocalDate())) {
                EventBossBarLogic.Snapshot s = EventBossBarLogic.compute(d, now, EventBossBarLogic.DEFAULT_DURATION_MIN);
                if (!"NONE".equals(s.phase)) return s;
            }
            // Sự kiện ngày mai (chỉ khi sắp tới trong 30 phút — chạy gần nửa đêm)
            LocalDateTime tomorrow = now.plusDays(1);
            for (EventCalendar.EventDef d : calendar.activeOrDefaultEvents(tomorrow.toLocalDate())) {
                LocalDateTime start = LocalDateTime.of(tomorrow.getYear(), tomorrow.getMonthValue(), tomorrow.getDayOfMonth(),
                        Math.max(0, Math.min(23, d.hour)), Math.max(0, Math.min(59, d.minute)));
                long preSec = java.time.Duration.between(now, start).getSeconds();
                if (preSec >= 0 && preSec <= EventBossBarLogic.PRE_MINUTES * 60L) {
                    String text = "✦ Sự kiện sắp tới: " + d.label + " · bắt đầu sau " + EventBossBarLogic.formatRemaining(preSec);
                    return new EventBossBarLogic.Snapshot(d.id, d.label, "PRE", preSec, 1f, false, "BLUE", text);
                }
            }
        } catch (Throwable ignored) { }
        return null;
    }

    private void tick() {
        EventBossBarLogic.Snapshot snap = nextSnapshot();
        current = snap;
        for (Player p : Bukkit.getOnlinePlayers()) apply(p, snap);
    }

    private void apply(Player p, EventBossBarLogic.Snapshot snap) {
        if (p == null || !p.isOnline()) return;
        if (snap == null) { hide(p); return; }
        UUID id = p.getUniqueId();
        String stateKey = snap.phase + "|" + snap.eventId + "|" + snap.color + "|" + snap.text + "|" + Math.round(snap.progress * 200);
        if (stateKey.equals(lastState.get(id)) && bars.containsKey(id)) return;
        BossBar bar = bars.get(id);
        BossBar.Color color;
        switch (snap.color) {
            case "RED": color = BossBar.Color.RED; break;
            case "YELLOW": color = BossBar.Color.YELLOW; break;
            case "GREEN": color = BossBar.Color.GREEN; break;
            default: color = BossBar.Color.BLUE; break;
        }
        BossBar.Overlay overlay = snap.highlight ? BossBar.Overlay.NOTCHED_10 : BossBar.Overlay.PROGRESS;
        if (bar == null) {
            bar = BossBar.bossBar(net.kyori.adventure.text.Component.text(snap.text), snap.progress, color, overlay);
            bars.put(id, bar);
            // p là Player (implements BossBarViewer trên Paper/Spigot hiện đại)
            try { p.showBossBar(bar); } catch (Throwable ignored) { }
        } else {
            try {
                bar.name(net.kyori.adventure.text.Component.text(snap.text));
                bar.progress(snap.progress);
                bar.color(color);
                bar.overlay(overlay);
            } catch (Throwable ignored) { }
        }
        lastState.put(id, stateKey);
    }

    private void hide(Player p) {
        if (p == null) return;
        BossBar bar = bars.remove(p.getUniqueId());
        lastState.remove(p.getUniqueId());
        if (bar != null) {
            try { p.hideBossBar(bar); } catch (Throwable ignored) { }
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!p.isOnline()) return;
            EventBossBarLogic.Snapshot snap = current != null ? current : nextSnapshot();
            if (snap != null) apply(p, snap);
        }, 5L);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        hide(e.getPlayer());
    }
}
