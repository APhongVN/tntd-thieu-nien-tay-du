package vn.tntd.world;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.plugin.Plugin;
import vn.aphongvn.phong.api.Diag;

import java.util.ArrayList;
import java.util.List;

/**
 * WorldIntegrityCheck — kiểm định bất thường thế giới lúc khởi động (IDEA-0989, ISSUE-012):
 *  - difficulty phải khác Peaceful (0) → log SEVERE nếu Peaceful.
 *  - world `tntd_spawn` phải có đủ cờ WorldGuard (pvp, mob-spawning, block-break, block-place, item-drop, invincible)
 *    → log WARNING/ERROR nếu thiếu.
 * Chỉ đọc, không tự sửa thế giới; kết quả lưu để `/phongadmin world integrity` xem.
 */
public final class WorldIntegrityCheck implements Runnable {

    private final PhongWorldPlugin plugin;
    private volatile List<String> lastReport = new ArrayList<>();

    public WorldIntegrityCheck(PhongWorldPlugin plugin) {
        this.plugin = plugin;
    }

    public List<String> lastReport() { return new ArrayList<>(lastReport); }

    public boolean allOk() {
        for (String l : lastReport) if (l.startsWith("ERR") || l.startsWith("WARN")) return false;
        return !lastReport.isEmpty();
    }

    /** Chạy kiểm tra trên main thread (gọi lúc khởi động sau 100 tick để WG đã nạp). */
    @Override
    public void run() {
        List<String> out = new ArrayList<>();
        try {
            World world = Bukkit.getWorlds().isEmpty() ? null : Bukkit.getWorlds().get(0);
            int difficultyByte = world == null ? WorldIntegrityLogic.DIFFICULTY_PEACEFUL : difficultyByteOf(world);
            String flagsText = readSpawnFlags();
            List<String> lines = WorldIntegrityLogic.check(difficultyByte, flagsText);
            out.addAll(lines);
            for (String line : lines) {
                if (line.startsWith("ERR")) plugin.getLogger().severe("[WorldIntegrity] " + line);
                else if (line.startsWith("WARN")) plugin.getLogger().warning("[WorldIntegrity] " + line);
                else plugin.getLogger().info("[WorldIntegrity] " + line);
            }
        } catch (Throwable t) {
            Diag.warn("WorldIntegrityCheck.run", t);
            out.add("WARN: không kiểm tra được thế giới: " + t.getMessage());
        }
        lastReport = out;
    }

    private int difficultyByteOf(World w) {
        try {
            Object diff = w.getDifficulty();
            return Integer.parseInt(String.valueOf(diff.getClass().getMethod("getValue").invoke(diff)));
        } catch (Throwable t) {
            return WorldIntegrityLogic.DIFFICULTY_NORMAL;
        }
    }

    /** Đọc cờ WorldGuard vùng tntd_spawn qua API reflection (nếu WorldGuard có); không có → chuỗi rỗng. */
    @SuppressWarnings("unchecked")
    private String readSpawnFlags() {
        try {
            Plugin wg = Bukkit.getPluginManager().getPlugin("WorldGuard");
            if (wg == null) return "";
            World world = Bukkit.getWorlds().isEmpty() ? null : Bukkit.getWorlds().get(0);
            if (world == null) return "";
            Class<?> wgCls = Class.forName("com.sk89q.worldguard.WorldGuard");
            Object inst = wgCls.getMethod("getInstance").invoke(null);
            Object platform = inst.getClass().getMethod("getPlatform").invoke(inst);
            Object container = platform.getClass().getMethod("getRegionContainer").invoke(platform);
            // BukkitAdapter.adapt(org.bukkit.World) → com.sk89q.worldedit.world.World
            Class<?> bukkitAdapter = Class.forName("com.sk89q.worldedit.bukkit.BukkitAdapter");
            Object weWorld = bukkitAdapter.getMethod("adapt", World.class).invoke(null, world);
            Object regionManager = container.getClass()
                    .getMethod("get", Class.forName("com.sk89q.worldedit.world.World"))
                    .invoke(container, weWorld);
            if (regionManager == null) return "";
            Object region = regionManager.getClass().getMethod("getRegion", String.class).invoke(regionManager, "tntd_spawn");
            if (region == null) return "";
            Object flags = region.getClass().getMethod("getFlags").invoke(region);
            StringBuilder sb = new StringBuilder();
            if (flags instanceof java.util.Map<?, ?> map) {
                Class<?> flagCls = Class.forName("com.sk89q.worldguard.protection.flags.Flag");
                for (Object k : map.keySet()) {
                    String ks;
                    try { ks = String.valueOf(flagCls.getMethod("getName").invoke(k)); }
                    catch (Throwable t) { ks = String.valueOf(k); }
                    if (ks.contains(":")) ks = ks.substring(ks.indexOf(':') + 1);
                    if (ks.startsWith("allow-")) ks = ks.substring("allow-".length());
                    if (ks.startsWith("deny-")) ks = ks.substring("deny-".length());
                    sb.append(ks).append(' ');
                }
            }
            return sb.toString();
        } catch (Throwable t) {
            Diag.debug("WorldIntegrityCheck.readSpawnFlags", t);
            return "";
        }
    }
}
