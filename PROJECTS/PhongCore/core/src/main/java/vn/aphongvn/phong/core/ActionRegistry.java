package vn.aphongvn.phong.core;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Action Registry (P22) - nen cho BotAdmin AI (chua bat AI).
 * Chi action da dang ky moi duoc goi; moi action co id, mo ta, quyen, muc rui ro.
 * Khong exec shell, khong chay lenh tuy y.
 */
public final class ActionRegistry {

    public enum Risk { LOW, MEDIUM, HIGH }

    public interface Action {
        String id();
        String description();
        String permission();
        Risk risk();
        String run(PhongCore plugin, String[] args);
    }

    private final Map<String, Action> actions = new ConcurrentHashMap<>();

    public void register(Action a) {
        actions.put(a.id(), a);
    }

    public Set<String> ids() {
        return Collections.unmodifiableSet(new LinkedHashMap<>(actions).keySet());
    }

    public Action get(String id) {
        return actions.get(id);
    }

    /** Goi action sau khi kiem tra quyen (nguoi goi phai co permission).
     */
    public String invoke(Player caller, String id, String[] args) {
        Action a = actions.get(id);
        if (a == null) {
            return "Action khong ton tai: " + id;
        }
        if (caller == null || !caller.hasPermission(a.permission())) {
            return "Khong du quyen cho action " + id;
        }
        try {
            return a.run(PhongCore.get(), args);
        } catch (Throwable t) {
            return "Loi action " + id + ": " + t.getMessage();
        }
    }

    /** Dang ky cac action an toan co ban (chi doc trang thai). */
    public void registerBuiltins(PhongCore plugin) {
        register(new Action() {
            public String id() { return "server.status"; }
            public String description() { return "Xem TPS/RAM/nguoi online"; }
            public String permission() { return "tntd.admin"; }
            public Risk risk() { return Risk.LOW; }
            public String run(PhongCore p, String[] args) {
                return "online=" + Bukkit.getOnlinePlayers().size()
                        + " max=" + Bukkit.getMaxPlayers()
                        + " ramUsedMB=" + (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / 1048576;
            }
        });
        register(new Action() {
            public String id() { return "world.list"; }
            public String description() { return "Liet ke world da nap"; }
            public String permission() { return "tntd.admin"; }
            public Risk risk() { return Risk.LOW; }
            public String run(PhongCore p, String[] args) {
                StringBuilder sb = new StringBuilder();
                Bukkit.getWorlds().forEach(w -> sb.append(w.getName()).append(" "));
                return sb.toString().trim();
            }
        });
    }
}
