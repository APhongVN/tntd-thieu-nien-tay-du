package vn.aphongvn.phong.core;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import vn.aphongvn.phong.api.PlatformAdapter;
import vn.aphongvn.phong.api.TextStyle;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * NotifyService — 4 mức thông báo (INFO / SUCCESS / WARN / ERROR) hiển thị ActionBar chuẩn hóa,
 * tự ẩn sau thời gian cấu hình; tôn trọng công tắc cài đặt người chơi (`/caidat`, Chặng 7.3).
 */
public final class NotifyService {

    public enum Level { INFO, SUCCESS, WARN, ERROR }

    public static final long DEFAULT_HIDE_MS = 3000L;
    private final PhongCore plugin;

    private static final class PendingHide {
        final long hideAt;
        final long seq;
        PendingHide(long hideAt, long seq) { this.hideAt = hideAt; this.seq = seq; }
    }

    private final ConcurrentHashMap<UUID, PendingHide> pending = new ConcurrentHashMap<>();
    private long seq = 0L;

    public NotifyService(PhongCore plugin) {
        this.plugin = plugin;
    }

    public static String colorOf(Level level) {
        switch (level) {
            case SUCCESS: return "§a";
            case WARN: return "§e";
            case ERROR: return "§c";
            default: return "§b";
        }
    }

    public static String prefixOf(Level level) {
        return "§d✦ " + colorOf(level) + "[TNTD] §8· §7";
    }

    public static String format(Level level, String text) {
        return prefixOf(level) + (text == null ? "" : text);
    }

    /** Gửi ActionBar cho người chơi (mặc định tự ẩn sau 3s). Tôn trọng công tắc `damageCard` của /caidat. */
    public void send(Player p, Level level, String text) {
        send(p, level, text, DEFAULT_HIDE_MS);
    }

    public void send(Player p, Level level, String text, long hideMs) {
        if (p == null) return;
        try {
            if (plugin != null && plugin.settingsService() != null
                    && !plugin.settingsService().isEnabled(p.getUniqueId(), "scoreboard")) {
                // Người chơi đã tắt bảng điểm/HUD phụ → chỉ gửi chat thường, không vẽ ActionBar
                p.sendMessage(TextStyle.plainStyle(Component.text(format(level, text))));
                return;
            }
            PlatformAdapter ad = plugin == null ? null : plugin.adapter();
            Component comp = TextStyle.plainStyle(Component.text(format(level, text)));
            sendActionBar(p, comp);
            long hideAt = System.currentTimeMillis() + Math.max(500L, hideMs);
            long mySeq = ++seq;
            pending.put(p.getUniqueId(), new PendingHide(hideAt, mySeq));
            if (plugin != null && plugin.isEnabled()) {
                org.bukkit.Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    PendingHide ph = pending.get(p.getUniqueId());
                    if (ph != null && ph.seq == mySeq && System.currentTimeMillis() >= ph.hideAt) {
                        pending.remove(p.getUniqueId(), ph);
                        sendActionBar(p, Component.empty());
                    }
                }, Math.max(10L, hideMs / 50L));
            }
        } catch (Throwable t) {
            vn.aphongvn.phong.api.Diag.warn("NotifyService.send", t);
        }
    }

    private static void sendActionBar(Player p, Component comp) {
        try {
            p.getClass().getMethod("sendActionBar", Component.class).invoke(p, comp);
        } catch (Throwable t) {
            try { p.spigot().sendMessage(net.md_5.bungee.api.ChatMessageType.ACTION_BAR,
                    net.md_5.bungee.api.chat.TextComponent.fromLegacyText("")); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongCore/core/src/main/java/vn/aphongvn/phong/core/NotifyService.java", ignored); }
        }
    }

    public int pendingCount() { return pending.size(); }
}
