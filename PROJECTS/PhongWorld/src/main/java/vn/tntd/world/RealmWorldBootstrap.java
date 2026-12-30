package vn.tntd.world;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

/**
 * RealmWorldBootstrap (P44): Đảm bảo 5 Cõi Tây Du là 5 MINECRAFT WORLD ĐỘC LẬP,
 * tuyệt đối không gộp chung vào 1 world bằng tọa độ:
 *   1. Hoa Quả Sơn  -> world_hoa_qua_son (NORMAL)
 *   2. Long Cung    -> world_long_cung   (NORMAL)
 *   3. Địa Phủ      -> world_dia_phu     (NETHER)
 *   4. Thiên Đình   -> world_thien_dinh  (THE_END)
 *   5. Tây Thiên    -> world_tay_thien   (NORMAL)
 */
public final class RealmWorldBootstrap {

    public static final class Spec {
        public final String id;
        public final String worldName;
        public final String display;
        public final World.Environment env;
        public final long seed;

        Spec(String id, String worldName, String display, World.Environment env, long seed) {
            this.id = id;
            this.worldName = worldName;
            this.display = display;
            this.env = env;
            this.seed = seed;
        }
    }

    public static final Spec[] FIVE_REALMS = {
            new Spec("hoaquason", "world_hoa_qua_son", "Hoa Quả Sơn", World.Environment.NORMAL, 10810801L),
            new Spec("longcung", "world_long_cung", "Long Cung", World.Environment.NORMAL, 10810802L),
            new Spec("diaphu", "world_dia_phu", "Địa Phủ", World.Environment.NETHER, 10810803L),
            new Spec("thiendinh", "world_thien_dinh", "Thiên Đình", World.Environment.THE_END, 10810804L),
            new Spec("taythien", "world_tay_thien", "Tây Thiên", World.Environment.NORMAL, 10810805L)
    };

    private RealmWorldBootstrap() {}

    /** Nạp hoặc tạo mới đủ 5 Minecraft World độc lập, chuẩn bị spawn an toàn 5x5 nếu cần. */
    public static void ensureFiveRealms(PhongWorldPlugin plugin) {
        for (Spec s : FIVE_REALMS) {
            try {
                World w = Bukkit.getWorld(s.worldName);
                if (w == null) {
                    plugin.getLogger().info("[5 Cõi] Đang tạo/nạp world độc lập: " + s.worldName + " (" + s.display + ", " + s.env + ")");
                    WorldCreator wc = new WorldCreator(s.worldName).environment(s.env).seed(s.seed);
                    w = Bukkit.createWorld(wc);
                }
                if (w != null) {
                    int y = Math.max(64, Math.min(200, w.getHighestBlockYAt(0, 0) + 1));
                    if (s.env == World.Environment.NETHER) y = 72;
                    if (s.env == World.Environment.THE_END) y = 80;
                    // Đặt nền an toàn 5x5 tránh người chơi rơi void hoặc mắc trong block
                    Block under = w.getBlockAt(0, y - 1, 0);
                    if (under.getType().isAir() || under.isLiquid()) {
                        Material floor = switch (s.id) {
                            case "longcung" -> Material.PRISMARINE_BRICKS;
                            case "diaphu" -> Material.POLISHED_BLACKSTONE_BRICKS;
                            case "thiendinh" -> Material.QUARTZ_BRICKS;
                            case "taythien" -> Material.SMOOTH_SANDSTONE;
                            default -> Material.GRASS_BLOCK;
                        };
                        for (int dx = -2; dx <= 2; dx++) {
                            for (int dz = -2; dz <= 2; dz++) {
                                w.getBlockAt(dx, y - 1, dz).setType(floor, false);
                                w.getBlockAt(dx, y, dz).setType(Material.AIR, false);
                                w.getBlockAt(dx, y + 1, dz).setType(Material.AIR, false);
                            }
                        }
                    }
                    w.setSpawnLocation(new Location(w, 0.5, y, 0.5));
                    w.setPVP(false);
                    plugin.getLogger().info("[5 Cõi] OK: " + s.display + " -> " + s.worldName + " @ (0, " + y + ", 0)");
                }
            } catch (Throwable t) {
                plugin.getLogger().warning("[5 Cõi] Lỗi nạp/tạo " + s.worldName + ": " + t.getMessage());
            }
        }
    }

    /** Dịch chuyển ngẫu nhiên an toàn (/rtp) trong thế giới sinh tồn "world" kèm hiệu ứng bay lên trời. */
    public static void randomTeleport(PhongWorldPlugin plugin, Player p) {
        World w = Bukkit.getWorld("world");
        if (w == null) {
            plugin.msg(p, "§cKhông tìm thấy thế giới sinh tồn.");
            return;
        }
        int rx = (int) (Math.random() * 1200) - 600;
        int rz = (int) (Math.random() * 1200) - 600;
        int y = Math.max(64, w.getHighestBlockYAt(rx, rz) + 1);
        Location dest = new Location(w, rx + 0.5, y, rz + 0.5);
        plugin.msg(p, "§eĐang bay lên trời để dịch chuyển ngẫu nhiên tới Thế Giới Sinh Tồn...");
        Location start = p.getLocation().clone();
        org.bukkit.World sw = start.getWorld();
        if (sw != null) {
            sw.strikeLightningEffect(start);
            for (int i = 0; i < 2; i++) {
                final int k = i;
                Location extra = start.clone().add((k == 0 ? 1.6 : -1.6), 0, (k == 0 ? -1.2 : 1.2));
                org.bukkit.Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    try { sw.strikeLightningEffect(extra); } catch (Throwable ignored) { }
                }, 8L + k * 6L);
            }
        }
        int totalTicks = 40;
        for (int step = 0; step < totalTicks; step += 4) {
            final int s = step;
            org.bukkit.Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (!p.isOnline()) return;
                double frac = (double) s / totalTicks;
                try {
                    Location cur = p.getLocation();
                    double targetY = start.getY() + frac * 3.5;
                    if (cur.getY() < targetY) {
                        p.setVelocity(new org.bukkit.util.Vector(0, 0.18, 0));
                    }
                    for (int i = 0; i < 10; i++) {
                        double a = Math.PI * 2 * i / 10.0 + s * 0.2;
                        Location ring = cur.clone().add(Math.cos(a) * (0.8 + frac * 0.8), 0.1 + frac, Math.sin(a) * (0.8 + frac * 0.8));
                        try { cur.getWorld().spawnParticle(org.bukkit.Particle.END_ROD, ring, 2, 0, 0, 0, 0.02); } catch (Throwable ignored) { }
                    }
                    try { cur.getWorld().spawnParticle(org.bukkit.Particle.FLASH, cur.clone().add(0, 1, 0), 1, 0, 0, 0, 0); } catch (Throwable ignored) { }
                } catch (Throwable ignored) { }
            }, step);
        }
        org.bukkit.Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!p.isOnline()) return;
            p.setFallDistance(0f);
            p.teleport(dest);
            try {
                w.strikeLightningEffect(dest);
                for (int i = 0; i < 16; i++) {
                    double a = Math.PI * 2 * i / 16.0;
                    w.spawnParticle(org.bukkit.Particle.END_ROD, dest.clone().add(Math.cos(a) * 1.6, 0.4, Math.sin(a) * 1.6), 2, 0.08, 0.25, 0.08, 0.03);
                }
            } catch (Throwable ignored) { }
            plugin.adapter().playSound(p, "ENTITY_LIGHTNING_BOLT_THUNDER", 0.8f, 1.15f);
            plugin.adapter().playSound(p, "ENTITY_ENDERMAN_TELEPORT", 1f, 1f);
            plugin.msg(p, "§a✔ Đã dịch chuyển ngẫu nhiên tới Thế Giới Sinh Tồn (§e" + rx + ", " + y + ", " + rz + "§a)!");
        }, totalTicks);
    }
}
