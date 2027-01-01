package vn.aphongvn.phong.core;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.plugin.EventExecutor;

import java.lang.reflect.Method;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * AuthWelcomeService — gắn thông báo chào mừng của TNTD sau khi AuthMe xác thực (hoặc ngay nếu không có AuthMe),
 * tránh chào mừng/đăng nhập trùng lặp trước khi xác thực.
 */
public final class AuthWelcomeService {

    private final PhongCore plugin;
    private final java.util.Set<UUID> welcomed = ConcurrentHashMap.newKeySet();
    private final java.util.Map<UUID, Integer> failedLoginCount = new ConcurrentHashMap<>();
    private static final int MAX_FAILED_BEFORE_KICK = 3;

    public AuthWelcomeService(PhongCore plugin) {
        this.plugin = plugin;
    }

    public void register() {
        if (Bukkit.getPluginManager().getPlugin("AuthMe") == null) return;
        for (String clsName : new String[]{"fr.xephi.authme.events.LoginEvent", "fr.xephi.authme.events.RegisterEvent"}) {
            try {
                @SuppressWarnings("unchecked")
                Class<? extends Event> cls = (Class<? extends Event>) Class.forName(clsName);
                Listener listener = new Listener() { };
                EventExecutor exec = (l, event) -> {
                    try {
                        Method m = event.getClass().getMethod("getPlayer");
                        Object p = m.invoke(event);
                        if (p instanceof Player player) {
                            failedLoginCount.remove(player.getUniqueId());
                            onAuthenticated(player);
                        }
                    } catch (Throwable ignored) { }
                };
                Bukkit.getPluginManager().registerEvent(cls, listener, EventPriority.MONITOR, exec, plugin);
                plugin.getLogger().info("Đã đăng ký chào mừng sau xác thực AuthMe: " + clsName.substring(clsName.lastIndexOf('.') + 1));
            } catch (Throwable t) {
                plugin.getLogger().fine("Không đăng ký được AuthMe event " + clsName + ": " + t.getMessage());
            }
        }
        // P47 (M0-15): đếm số lần nhập sai mật khẩu — lần thứ 3 thì kick kèm thông báo rõ ràng
        try {
            @SuppressWarnings("unchecked")
            Class<? extends Event> failCls = (Class<? extends Event>) Class.forName("fr.xephi.authme.events.FailedLoginEvent");
            Listener listener = new Listener() { };
            EventExecutor exec = (l, event) -> {
                try {
                    Method m = event.getClass().getMethod("getPlayer");
                    Object p = m.invoke(event);
                    if (p instanceof Player player) {
                        int n = failedLoginCount.merge(player.getUniqueId(), 1, Integer::sum);
                        if (n >= MAX_FAILED_BEFORE_KICK) {
                            failedLoginCount.remove(player.getUniqueId());
                            Bukkit.getScheduler().runTask(plugin, () -> {
                                if (player.isOnline()) {
                                    player.kickPlayer("§c✖ Bạn đã nhập sai mật khẩu 3 lần liên tiếp.\n§fVui lòng đăng nhập lại bằng /login <mật khẩu>.");
                                }
                            });
                        } else {
                            player.sendMessage(vn.aphongvn.phong.api.TextStyle.legacy(
                                    "§c✖ Sai mật khẩu lần " + n + "/" + MAX_FAILED_BEFORE_KICK + " — còn " + (MAX_FAILED_BEFORE_KICK - n) + " lần thử."));
                        }
                    }
                } catch (Throwable ignored) { }
            };
            Bukkit.getPluginManager().registerEvent(failCls, listener, EventPriority.MONITOR, exec, plugin);
            plugin.getLogger().info("Đã đăng ký đếm sai mật khẩu AuthMe (kick sau 3 lần).");
        } catch (Throwable t) {
            plugin.getLogger().fine("Không đăng ký được AuthMe FailedLoginEvent: " + t.getMessage());
        }
    }

    public boolean isAuthMeAuthenticated(Player p) {
        if (p == null) return false;
        boolean provider = Bukkit.getPluginManager().getPlugin("AuthMe") != null;
        Boolean apiResult = null;
        try {
            if (provider) {
                Class<?> api = Class.forName("fr.xephi.authme.api.v3.AuthMeApi");
                Object inst = api.getMethod("getInstance").invoke(null);
                Object ok = api.getMethod("isAuthenticated", Player.class).invoke(inst, p);
                apiResult = Boolean.TRUE.equals(ok);
            }
        } catch (Throwable ignored) { }
        return AuthGateDecision.authenticated(true, provider, apiResult);
    }

    public void onAuthenticated(Player p) {
        if (p == null || !p.isOnline()) return;
        if (Bukkit.isPrimaryThread()) welcomeOnce(p);
        else Bukkit.getScheduler().runTask(plugin, () -> { if (p.isOnline()) welcomeOnce(p); });
        // P48: đưa người chơi về khu Đại Sảnh chính sau khi đăng nhập/đăng ký (rời sảnh xác thực barrier)
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!p.isOnline()) return;
            if (isInAuthLobby(p)) {
                World hub = Bukkit.getWorld("world_hub");
                if (hub != null) p.teleport(hub.getSpawnLocation().clone().add(0.5, 0.5, 0.5));
            }
        }, 5L);
    }

    /** P48: kiểm tra người chơi đang đứng trong sảnh xác thực barrier (world_auth hoặc vùng auth của world_hub). */
    public boolean isInAuthLobby(Player p) {
        if (p == null || p.getWorld() == null) return false;
        if (p.getWorld().getName().equalsIgnoreCase("world_auth")) return true;
        Location l = p.getLocation();
        return "world_hub".equals(p.getWorld().getName()) && l.getY() >= 180 && Math.abs(l.getX()) <= 12 && Math.abs(l.getZ()) <= 12;
    }

    /** P48: đưa người chơi chưa đăng nhập vào sảnh xác thực barrier (trên trời, chỉ có nền barrier, không block nào). */
    public void teleportToAuthLobby(Player p) {
        if (p == null || !p.isOnline()) return;
        World hub = Bukkit.getWorld("world_hub");
        if (hub == null) return;
        Location auth = new Location(hub, 0.5, 190.0, 0.5);
        try { ensureAuthPad(hub, auth); } catch (Throwable ignored) { }
        p.teleport(auth);
    }

    /** Dựng nền barrier 5x5 tại y-1 (chỉ 1 lần) và rào barrier xung quanh để người chơi không đi ra ngoài. */
    public void ensureAuthPad(World hub, Location auth) {
        if (hub == null || auth == null) return;
        int bx = auth.getBlockX(), by = auth.getBlockY() - 1, bz = auth.getBlockZ();
        for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) {
            var b = hub.getBlockAt(bx + x, by, bz + z);
            if (b.getType() != org.bukkit.Material.BARRIER) b.setType(org.bukkit.Material.BARRIER, false);
        }
    }

    public void scheduleAfterJoin(Player p) {
        if (p == null) return;
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (p.isOnline() && isAuthMeAuthenticated(p)) welcomeOnce(p);
        }, 15L);
    }

    public void clear(UUID id) {
        welcomed.remove(id);
        failedLoginCount.remove(id);
    }

    private void welcomeOnce(Player p) {
        if (!welcomed.add(p.getUniqueId())) return;
        plugin.sendWelcome(p);
    }
}
