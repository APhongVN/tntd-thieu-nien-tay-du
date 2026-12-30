package vn.tntd.world;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import vn.aphongvn.phong.api.TextStyle;
import vn.aphongvn.phong.core.PhongCore;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Hệ thống 5 cõi:
 * - /dichchuyen GUI (coi khoa hien xam); 3 giay dung yen, huy neu bi danh hoac di chuyen.
 * - Khóa cổng: chặn dịch chuyển/teleport/đi bộ vào cõi khi chưa đủ bậc (kể cả /tpa, /home, portal).
 * - Node nguyên liệu hồi sinh 5–15 phút, lưu cooldown vào DB.
 * - Bảng quái cơ bản theo cõi + tiêu đề/âm thanh khi vào cõi.
 */
public final class RealmService implements Listener {

    public static final class Realm {
        public String id;
        public String display;
        public double x, y, z;
        public int minRank;
        public String world;
        public int arenaRadius = 40;
        public boolean safe;
    }

    private static final class TravelHolder implements InventoryHolder {
        Inventory inv;
        @Override public Inventory getInventory() { return inv; }
    }

    private static final class PendingTravel {
        final String realmId;
        final Location start;
        long startedAt;
        PendingTravel(String realmId, Location start, long startedAt) {
            this.realmId = realmId; this.start = start; this.startedAt = startedAt;
        }
    }

    private final PhongWorldPlugin plugin;
    private final PhongCore core;
    private final Map<String, Realm> realms = new LinkedHashMap<>();
    private final Map<UUID, PendingTravel> pending = new ConcurrentHashMap<>();
    private final Map<String, Long> nodeCooldowns = new ConcurrentHashMap<>();

    public RealmService(PhongWorldPlugin plugin, PhongCore core) {
        this.plugin = plugin;
        this.core = core;
    }

    public void loadRealms() {
        realms.clear();
        var sec = plugin.getConfig().getConfigurationSection("realms");
        if (sec == null) return;
        for (String id : sec.getKeys(false)) {
            Realm r = new Realm();
            r.id = id;
            r.display = sec.getString(id + ".display", id);
            r.x = sec.getDouble(id + ".x", 0);
            r.y = sec.getDouble(id + ".y", 142);
            r.z = sec.getDouble(id + ".z", 0);
            r.minRank = sec.getInt(id + ".min-rank", 1);
            r.world = sec.getString(id + ".world", "world");
            r.arenaRadius = sec.getInt(id + ".arena-radius", 40);
            r.safe = sec.getBoolean(id + ".safe", false);
            realms.put(id, r);
        }
    }

    public Map<String, Realm> realms() { return realms; }

    public boolean isAuthOk(Player p) {
        boolean required = plugin.getConfig().getBoolean("travel.require-auth", true);
        Boolean apiResult = null;
        boolean provider = false;
        try {
            var authMe = Bukkit.getPluginManager().getPlugin("AuthMe");
            provider = authMe != null;
            if (provider) {
                Class<?> api = Class.forName("fr.xephi.authme.api.v3.AuthMeApi");
                Object inst = api.getMethod("getInstance").invoke(null);
                Object ok = api.getMethod("isAuthenticated", Player.class).invoke(inst, p);
                apiResult = Boolean.TRUE.equals(ok);
            }
        } catch (Throwable ignored) { }
        return AuthGateDecision.authenticated(required, provider, apiResult);
    }

    /** Cõi yêu cầu bậc hiện tại nếu vị trí nằm trong bán kính cõi nào đó (bỏ hub). */
    public Realm realmAt(Location loc) {
        if (loc == null) return null;
        for (Realm r : realms.values()) {
            if ("hub".equals(r.id)) continue;
            if (loc.getWorld() != null && !loc.getWorld().getName().equals(r.world)) continue;
            double dx = loc.getX() - r.x;
            double dz = loc.getZ() - r.z;
            if (Math.sqrt(dx * dx + dz * dz) <= r.arenaRadius + 30) return r;
        }
        return null;
    }

    /** Chặn mọi đường vào cõi chưa mở: /tpa, /home, portal, plugin khác... */
    @EventHandler(priority = org.bukkit.event.EventPriority.HIGH, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent e) {
        if (!plugin.getConfig().getBoolean("gate.block-unauthorized-entry", true)) return;
        Player p = e.getPlayer();
        if (p.hasPermission("phong.world.admin")) return;
        Realm r = realmAt(e.getTo());
        if (r == null) return;
        int rank = plugin.rpg().get(p).rank;
        if (!WorldMath.canEnter(r.minRank, rank)) {
            e.setCancelled(true);
            plugin.msg(p, "§cCõi §f" + r.display + "§c yêu cầu bậc §f" + r.minRank
                    + "§c (bạn đang bậc " + rank + ").");
            plugin.adapter().playSound(p, "ENTITY_VILLAGER_NO", 1f, 1f);
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        Player p = e.getPlayer();
        Location from = e.getFrom();
        Location to = e.getTo();
        if (to == null) return;

        // Bảo vệ rơi khỏi đảo tại Đại Sảnh (M070): Y < 0 tự đưa về spawn an toàn không mất đồ
        if (to.getWorld() != null && "world_hub".equals(to.getWorld().getName()) && to.getY() < 0.0) {
            Location safe = to.getWorld().getSpawnLocation().clone().add(0.5, 0.5, 0.5);
            p.setFallDistance(0f);
            p.teleport(safe);
            plugin.adapter().playSound(p, "ENTITY_ENDERMAN_TELEPORT", 0.8f, 1.2f);
            plugin.msg(p, "§aBạn đã được đưa về Đại Sảnh an toàn.");
            return;
        }

        // Khóa di chuyển khi đang trong thời gian chờ dịch chuyển (P46: bay lên + tia sáng + tia sét)
        PendingTravel pt = pending.get(p.getUniqueId());
        if (pt != null) {
            if (from.getX() != to.getX() || from.getZ() != to.getZ()) {
                Location lock = from.clone();
                lock.setYaw(to.getYaw());
                lock.setPitch(to.getPitch());
                e.setTo(lock);
                return;
            }
        }

        // Chặn đi bộ / portal vào cõi chưa mở (chỉ kiểm khi đổi block để tối ưu)
        if (plugin.getConfig().getBoolean("gate.block-unauthorized-entry", true)
                && (from.getBlockX() != to.getBlockX() || from.getBlockZ() != to.getBlockZ())
                && !p.hasPermission("phong.world.admin")) {
            Realm r = realmAt(to);
            if (r != null) {
                int rank = plugin.rpg().get(p).rank;
                if (!WorldMath.canEnter(r.minRank, rank)) {
                    e.setTo(from);
                    plugin.msg(p, "§cCõi §f" + r.display + "§c yêu cầu bậc §f" + r.minRank + "§c.");
                    plugin.adapter().playSound(p, "ENTITY_VILLAGER_NO", 1f, 1f);
                    return;
                }
            }
            // Tiêu đề khi bước vào đúng vùng cõi
            if (r != null && !r.id.equals(lastRealm.get(p.getUniqueId()))) {
                lastRealm.put(p.getUniqueId(), r.id);
                onEnterRealm(p, r);
            }
        }
    }
    private final Map<UUID, String> lastRealm = new ConcurrentHashMap<>();

    private void onEnterRealm(Player p, Realm r) {
        core.adapter().sendTitle(p, "§6" + r.display,
                "§7Chào mừng đến " + r.display, 10, 50, 10);
        core.adapter().playSound(p, "BLOCK_NOTE_BLOCK_CHIME", 0.8f, 1.0f);
        // Nhiệm vụ mở theo cõi
        plugin.quests().onRealmEnter(p, r.id);
        // Gate D: có BetonQuest thì thử bắt đầu Hồi 1 (idempotent theo tag hoi1_started)
        if (!QuestService.hasBqTag(p, "hoi1_started")) {
            QuestService.runBqAction(p, "hoi1_start");
        }
    }

    // ===================== TRAVEL GUI (Chặng 7.3: MenuService/BaseScreen) =====================

    public void openTravelGui(Player p) {
        // Gate B: nâng cấp toàn bộ GUI chính lên 54 ô — dùng chung WorldHubGui.openTravel
        WorldHubGui.openTravel(plugin, p);
    }

    private List<String> realmOrder() {
        return new ArrayList<>(realms.keySet());
    }

    @EventHandler
    public void onGuiClick(InventoryClickEvent e) {
        // Chặng 7.3: GUI dịch chuyển đã chuyển sang MenuService (MenuServiceImpl tự chặn click)
    }

    // ===================== TRAVEL WITH 3s WARM-UP =====================

    public void beginTravel(Player p, Realm r) {
        if (r == null) return;
        if (!isAuthOk(p)) {
            plugin.msg(p, "§cBạn cần đăng nhập trước khi dịch chuyển.");
            return;
        }
        int rank = plugin.rpg().get(p).rank;
        if (!WorldMath.canEnter(r.minRank, rank)) {
            plugin.adapter().playSound(p, "ENTITY_VILLAGER_NO", 1f, 1f);
            plugin.msg(p, "§cCõi §f" + r.display + "§c yêu cầu bậc §f" + r.minRank + "§c.");
            return;
        }
        if (pending.containsKey(p.getUniqueId())) {
            plugin.msg(p, "§eĐang chuẩn bị dịch chuyển...");
            return;
        }
        org.bukkit.World w = Bukkit.getWorld(r.world);
        if (w == null) {
            plugin.msg(p, "§cWorld §f" + r.world + "§c chưa sẵn sàng.");
            return;
        }
        int warmup = plugin.getConfig().getInt("travel.warmup-seconds", 3);
        Location start = p.getLocation().clone();
        PendingTravel pt = new PendingTravel(r.id, start, System.currentTimeMillis());
        pending.put(p.getUniqueId(), pt);
        plugin.msg(p, "§eĐang truyền tống tới §f" + r.display + " §etrong §c" + warmup + " giây §e— khóa di chuyển & tụ linh khí!");
        // P47: bay lên trời mượt mà (khóa vận tốc ngang, nhấc đều), sét đánh nhiều tia ở điểm đi VÀ điểm đến
        int totalTicks = Math.max(20, warmup * 20);
        try {
            p.setVelocity(new org.bukkit.util.Vector(0, 0.25, 0));
            start.getWorld().strikeLightningEffect(start);
            for (int i = 0; i < 3; i++) {
                final int k = i;
                Location bolt = start.clone().add((k == 0 ? 2.0 : (k == 1 ? -2.0 : 0.0)), 0, (k == 0 ? 1.5 : (k == 1 ? -1.5 : 2.2)));
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    if (p.isOnline() && pending.get(p.getUniqueId()) == pt) {
                        try { start.getWorld().strikeLightningEffect(bolt); } catch (Throwable ignored) { }
                    }
                }, 8L + k * 7L);
            }
        } catch (Throwable ignored) { }
        for (int step = 0; step < totalTicks; step += 2) {
            final int s = step;
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                PendingTravel cur = pending.get(p.getUniqueId());
                if (cur != pt || !p.isOnline()) return;
                double frac = (double) s / totalTicks;
                try {
                    Location curLoc = p.getLocation();
                    double liftY = start.getY() + frac * 4.2;
                    if (curLoc.getY() < liftY) {
                        // Vận tốc nhấc đều mượt theo khoảng cách còn thiếu, không khóa/kéo giật ngang
                        p.setVelocity(new org.bukkit.util.Vector(curLoc.getX() - start.getX(), 0.14 + (liftY - curLoc.getY()) * 0.06, curLoc.getZ() - start.getZ()));
                    }
                    org.bukkit.World sw = curLoc.getWorld();
                    if (sw != null) {
                        for (int i = 0; i < 18; i++) {
                            double a = Math.PI * 2 * i / 18.0 + s * 0.18;
                            double ringR = 0.8 + frac * 1.4;
                            Location ring = curLoc.clone().add(Math.cos(a) * ringR, 0.1 + frac * 1.2, Math.sin(a) * ringR);
                            plugin.adapter().spawnParticle(p, ring, "END_ROD", 1, 0, 0, 0, 0.015);
                        }
                        for (int i = 0; i < 10; i++) {
                            double a = -Math.PI * 2 * i / 10.0 - s * 0.22;
                            Location spiral = curLoc.clone().add(Math.cos(a) * (0.5 + frac), frac * 1.5, Math.sin(a) * (0.5 + frac));
                            plugin.adapter().spawnParticle(p, spiral, "ENCHANT", 1, 0, 0, 0, 0.0);
                        }
                        if (s % 8 == 0) plugin.adapter().spawnParticle(p, curLoc.clone().add(0, 0.8, 0), "FLASH", 1, 0.05, 0.2, 0.05, 0);
                    }
                } catch (Throwable ignored) { }
            }, step);
        }
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            PendingTravel cur = pending.get(p.getUniqueId());
            if (cur != pt || !p.isOnline()) return;
            pending.remove(p.getUniqueId());
            double destY = findSafeY(w, r.x, r.z);
            Location dest = new Location(w, r.x + 0.5, destY, r.z + 0.5);
            p.setFallDistance(0f);
            p.teleport(dest);
            try {
                w.strikeLightningEffect(dest);
                for (int i = 0; i < 3; i++) {
                    final int k = i;
                    Location bolt = dest.clone().add((k == 0 ? 1.8 : (k == 1 ? -1.8 : 0.0)), 0, (k == 0 ? -1.4 : (k == 1 ? 1.4 : -2.0)));
                    Bukkit.getScheduler().runTaskLater(plugin, () -> {
                        if (p.isOnline()) { try { w.strikeLightningEffect(bolt); } catch (Throwable ignored) { } }
                    }, 5L + k * 6L);
                }
                for (int i = 0; i < 24; i++) {
                    double a = Math.PI * 2 * i / 24.0;
                    plugin.adapter().spawnParticle(p, dest.clone().add(Math.cos(a) * 1.8, 0.4, Math.sin(a) * 1.8), "END_ROD", 2, 0.1, 0.3, 0.1, 0.04);
                }
                for (int i = 0; i < 16; i++) {
                    double a = Math.PI * 2 * i / 16.0;
                    plugin.adapter().spawnParticle(p, dest.clone().add(Math.cos(a) * 0.9, 1.2, Math.sin(a) * 0.9), "ENCHANT", 1, 0, 0, 0, 0.02);
                }
            } catch (Throwable ignored) { }
            plugin.adapter().playSound(p, "ENTITY_LIGHTNING_BOLT_THUNDER", 0.8f, 1.1f);
            plugin.adapter().playSound(p, "ENTITY_ENDERMAN_TELEPORT", 1f, 1f);
            plugin.msg(p, "§aĐã dịch chuyển đến §f" + r.display + "§a.");
        }, totalTicks);
    }

    private double findSafeY(org.bukkit.World w, double x, double z) {
        try {
            int bx = (int) Math.floor(x);
            int bz = (int) Math.floor(z);
            if (w.getName() != null && w.isChunkLoaded(bx >> 4, bz >> 4)) {
                int y = w.getHighestBlockYAt(bx, bz);
                return y + 1.0;
            }
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongWorld/src/main/java/vn/tntd/world/RealmService.java", ignored); }
        return 142.0;
    }

    /** Hủy warm-up khi bị đánh. */
    @EventHandler(priority = org.bukkit.event.EventPriority.MONITOR, ignoreCancelled = true)
    public void onDamage(org.bukkit.event.entity.EntityDamageEvent e) {
        if (e.getEntity() instanceof Player p) {
            if (pending.remove(p.getUniqueId()) != null) {
                plugin.msg(p, "§cĐã hủy dịch chuyển vì bạn bị tấn công.");
            }
        }
    }

    public void clearPlayer(UUID uuid) {
        pending.remove(uuid);
        lastRealm.remove(uuid);
    }

    // ===================== NODE COOLDOWN (lưu DB) =====================

    public boolean isNodeReady(String nodeKey) {
        Long next = nodeCooldowns.get(nodeKey);
        return next == null || System.currentTimeMillis() >= next;
    }

    /** Mốc thời gian hồi sinh (ms) của node (0 nếu sẵn sàng). */
    public long nodeReadyAt(String nodeKey) {
        Long next = nodeCooldowns.get(nodeKey);
        return next == null ? 0L : next;
    }

    public void resetNodeCooldowns() {
        nodeCooldowns.clear();
        saveNodeCooldowns();
    }

    public int harvestNode(Player p, String nodeKey, String materialId) {
        if (pendingNodeGuard(p)) return -1;
        if (!isNodeReady(nodeKey)) {
            plugin.msg(p, "§cĐiểm nguyên liệu đang hồi sinh.");
            return -1;
        }
        int min = plugin.getConfig().getInt("nodes.respawn-min-seconds", 300);
        int max = plugin.getConfig().getInt("nodes.respawn-max-seconds", 900);
        int sec = WorldMath.clampRespawnSeconds(min, max, System.nanoTime());
        long until = System.currentTimeMillis() + sec * 1000L;
        nodeCooldowns.put(nodeKey, until);
        // Lưu xuống module_data "world_nodes" (UUID rỗng)
        saveNodeCooldowns();
        ItemStack item = plugin.makeMaterial(materialId, 1);
        if (item != null) {
            var left = p.getInventory().addItem(item);
            if (!left.isEmpty()) {
                for (ItemStack rest : left.values()) plugin.mailTo(p.getUniqueId(), rest, "Nguyên liệu tràn túi");
            }
        }
        plugin.adapter().playSound(p, "BLOCK_GRASS_BREAK", 1f, 1.2f);
        plugin.msg(p, "§aĐã hái §f" + plugin.materialName(materialId) + "§a (hồi sinh sau " + (sec / 60) + " phút).");
        return sec;
    }

    private boolean pendingNodeGuard(Player p) {
        long now = System.currentTimeMillis();
        Long last = lastHarv.put(p.getUniqueId(), now);
        return last != null && now - last < 500L;
    }
    private final Map<UUID, Long> lastHarv = new ConcurrentHashMap<>();

    private void saveNodeCooldowns() {
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, Long> en : nodeCooldowns.entrySet()) {
            if (!first) sb.append(",");
            first = false;
            sb.append('"').append(en.getKey()).append("\":").append(en.getValue());
        }
        sb.append("}");
        core.database().put(new UUID(0L, 0L), "world_nodes", sb.toString());
    }

    public void loadNodeCooldowns() {
        try {
            core.database().readBlockingAsync(new UUID(0L, 0L), "world_nodes").thenAccept(json -> {
                if (json == null || json.length() < 3) return;
                try {
                    String inner = json.trim();
                    if (inner.startsWith("{") && inner.endsWith("}")) inner = inner.substring(1, inner.length() - 1);
                    if (inner.isEmpty()) return;
                    for (String pair : inner.split(",")) {
                        String[] kv = pair.split(":", 2);
                        if (kv.length == 2) {
                            String k = kv[0].trim().replace("\"", "");
                            nodeCooldowns.put(k, Long.parseLong(kv[1].trim()));
                        }
                    }
                } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongWorld/src/main/java/vn/tntd/world/RealmService.java", ignored); }
            });
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongWorld/src/main/java/vn/tntd/world/RealmService.java", ignored); }
    }

    /** Utility nhỏ dùng chung cho icon GUI (tránh phụ thuộc class của PhongEconomy). */
    public static final class EcoIcon {
        static Material material(String... names) {
            for (String n : names) { try { return Material.valueOf(n); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongWorld/src/main/java/vn/tntd/world/RealmService.java", ignored); } }
            return Material.STONE;
        }
        static ItemStack pane() { return icon(Material.GRAY_STAINED_GLASS_PANE, " ", List.of()); }
        static ItemStack icon(Material mat, String name, List<String> loreLines) {
            ItemStack it = new ItemStack(mat);
            ItemMeta meta = it.getItemMeta();
            if (meta != null) {
                meta.displayName(TextStyle.plainStyle(Component.text(name)));
                List<Component> lore = new ArrayList<>();
                if (loreLines != null) for (String s : loreLines) lore.add(TextStyle.plainStyle(Component.text(s)));
                vn.aphongvn.phong.api.TextStyle.setWrappedLore(meta, lore);
                it.setItemMeta(meta);
            }
            return it;
        }
    }
}
