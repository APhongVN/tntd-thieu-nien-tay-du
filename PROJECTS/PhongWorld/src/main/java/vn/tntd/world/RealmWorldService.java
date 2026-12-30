package vn.tntd.world;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.scheduler.BukkitTask;
import vn.aphongvn.phong.api.TextStyle;
import vn.aphongvn.phong.core.PhongCore;
import org.bukkit.World;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Thế giới sống cho 5 cõi:
 * - Điểm nguyên liệu vật lý (ItemDisplay / ArmorStand) quanh mỗi cõi, hồi sinh 5–15 phút lưu DB.
 * - Bảng quái theo cõi (chỉ spawn khi có người chơi trong cõi, có trần số lượng, gắn thẻ dọn sạch khi tắt).
 * - Âm thanh môi trường theo cõi, định kỳ nhẹ nhàng.
 * - Tự tạo WorldGuard region cho từng cõi qua reflection (không phụ thuộc cứng).
 */
public final class RealmWorldService implements Listener {

    private final PhongWorldPlugin plugin;
    private final PhongCore core;
    private final RealmService realms;

    private static final class NodeDef {
        final String key;
        final String realmId;
        final String materialId;
        final int offsetX;
        final int offsetZ;
        NodeDef(String key, String realmId, String materialId, int offsetX, int offsetZ) {
            this.key = key; this.realmId = realmId; this.materialId = materialId;
            this.offsetX = offsetX; this.offsetZ = offsetZ;
        }
    }

    private final List<NodeDef> nodes = new ArrayList<>();
    private final Map<String, Entity> nodeEntities = new ConcurrentHashMap<>();
    private final Map<UUID, Long> ambientLast = new ConcurrentHashMap<>();
    private final Map<UUID, String> ambientRealm = new ConcurrentHashMap<>();
    private volatile int regionsCreated = 0;
    private volatile String regionError = "";
    private BukkitTask tickTask;
    private int tickCounter = 0;
    private long lastMobSpawn = 0L;

    public RealmWorldService(PhongWorldPlugin plugin, PhongCore core, RealmService realms) {
        this.plugin = plugin;
        this.core = core;
        this.realms = realms;
    }

    public void start() {
        loadNodeDefs();
        cleanupOrphans();
        ensureRegions();
        tickTask = Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 40L, 20L);
    }

    public void stop() {
        if (tickTask != null) tickTask.cancel();
        for (Entity e : new ArrayList<>(nodeEntities.values())) {
            try { if (e != null) e.remove(); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongWorld/src/main/java/vn/tntd/world/RealmWorldService.java", ignored); }
        }
        nodeEntities.clear();
        cleanupRealmMobs(false);
        ambientLast.clear();
        ambientRealm.clear();
    }

    /** Dọn entity node/boss/npc sót lại từ lần chạy trước (restart sạch). */
    public void cleanupOrphans() {
        try {
            for (World w : Bukkit.getWorlds()) {
                for (Entity e : new ArrayList<>(w.getEntities())) {
                    if (e.getScoreboardTags().contains("PhongRealmMob") || e.hasMetadata("phong_node")
                            || e.getScoreboardTags().contains("phong_node")) {
                        try { e.remove(); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongWorld/src/main/java/vn/tntd/world/RealmWorldService.java", ignored); }
                    }
                }
            }
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongWorld/src/main/java/vn/tntd/world/RealmWorldService.java", ignored); }
    }

    // ===================== NODE ĐỊNH NGHĨA & HIỂN THỊ =====================

    private void loadNodeDefs() {
        nodes.clear();
        int count = plugin.getConfig().getInt("nodes.points-per-realm", 5);
        int radius = plugin.getConfig().getInt("nodes.radius", 14);
        for (RealmService.Realm r : realms.realms().values()) {
            if ("hub".equals(r.id)) continue;
            List<String> mats = plugin.getConfig().getStringList("nodes.items-per-coi." + r.id);
            if (mats == null || mats.isEmpty()) continue;
            int n = Math.max(1, Math.min(count, mats.size()));
            for (int i = 0; i < n; i++) {
                double angle = Math.PI * 2 * i / n + 0.4;
                int dx = (int) Math.round(Math.cos(angle) * radius);
                int dz = (int) Math.round(Math.sin(angle) * radius);
                String key = r.id + ":" + i;
                nodes.add(new NodeDef(key, r.id, mats.get(i), dx, dz));
            }
        }
    }

    public List<String> nodeSummary() {
        List<String> out = new ArrayList<>();
        for (NodeDef n : nodes) {
            out.add(n.key + "=" + n.materialId + (realms.isNodeReady(n.key) ? " (sẵn sàng)" : " (hồi sinh)"));
        }
        return out;
    }

    public int nodeCount() { return nodes.size(); }

    private Location nodeLocation(NodeDef def) {
        RealmService.Realm r = realms.realms().get(def.realmId);
        if (r == null) return null;
        World w = Bukkit.getWorld(r.world);
        if (w == null) return null;
        int x = (int) Math.round(r.x) + def.offsetX;
        int z = (int) Math.round(r.z) + def.offsetZ;
        // Chống lag TPS: tuyệt đối không gọi getHighestBlockYAt trên chunk chưa nạp
        if (!w.isChunkLoaded(x >> 4, z >> 4)) return null;
        int y;
        try { y = w.getHighestBlockYAt(x, z) + 1; } catch (Throwable t) { y = (int) Math.round(r.y); }
        return new Location(w, x + 0.5, y + 0.6, z + 0.5);
    }

    private Entity spawnNodeEntity(NodeDef def, Location loc) {
        ItemStack item = plugin.makeMaterial(def.materialId, 1);
        if (item == null) item = new ItemStack(Material.GLOWSTONE_DUST);
        Entity spawned = null;
        if (plugin.adapter().hasItemDisplay()) {
            try {
                Class<?> itemDisplayCls = Class.forName("org.bukkit.entity.ItemDisplay");
                EntityType type = EntityType.valueOf("ITEM_DISPLAY");
                Entity e = loc.getWorld().spawnEntity(loc, type);
                if (itemDisplayCls.isInstance(e)) {
                    itemDisplayCls.getMethod("setItemStack", ItemStack.class).invoke(e, item);
                    try {
                        Class<?> billboardCls = Class.forName("org.bukkit.entity.Display$Billboard");
                        Object center = null;
                        for (Object c : billboardCls.getEnumConstants()) if (String.valueOf(c).equals("CENTER")) center = c;
                        if (center != null) itemDisplayCls.getMethod("setBillboard", billboardCls).invoke(e, center);
                    } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongWorld/src/main/java/vn/tntd/world/RealmWorldService.java", ignored); }
                    // ISSUE-007 / IDEA-0045: setTransformation thay setScale(float) (API 1.20.6+/1.21.11)
                    try {
                        Class<?> transformCls = Class.forName("org.bukkit.util.Transformation");
                        Class<?> vecCls = Class.forName("org.joml.Vector3f");
                        Class<?> quatCls = Class.forName("org.joml.Quaternionf");
                        Object vec0 = vecCls.getConstructor(float.class, float.class, float.class).newInstance(0f, 0f, 0f);
                        Object scale = vecCls.getConstructor(float.class, float.class, float.class).newInstance(0.9f, 0.9f, 0.9f);
                        Object quat = quatCls.getConstructor().newInstance();
                        Object tr = transformCls.getConstructor(vecCls, quatCls, vecCls, quatCls).newInstance(vec0, quat, scale, quat);
                        itemDisplayCls.getMethod("setTransformation", transformCls).invoke(e, tr);
                    } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongWorld/src/main/java/vn/tntd/world/RealmWorldService.java", ignored); }
                    e.setInvulnerable(true);
                    e.setGravity(false);
                    e.setCustomNameVisible(false);
                    spawned = e;
                } else {
                    e.remove();
                }
            } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongWorld/src/main/java/vn/tntd/world/RealmWorldService.java", ignored); }
        }
        if (spawned == null) {
            try {
                ArmorStand as = loc.getWorld().spawn(loc, ArmorStand.class);
                as.setVisible(false);
                as.setMarker(true);
                as.setGravity(false);
                as.setInvulnerable(true);
                as.setSilent(true);
                as.setCustomName("§6✦ §f" + plugin.materialName(def.materialId));
                as.setCustomNameVisible(true);
                spawned = as;
            } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongWorld/src/main/java/vn/tntd/world/RealmWorldService.java", ignored); }
        }
        if (spawned != null) {
            spawned.setMetadata("phong_node", new FixedMetadataValue(plugin, def.key));
            spawned.addScoreboardTag("phong_node");
        }
        // ISSUE-007 / IDEA-0322: ghép thực thể Interaction có hitbox để click được trên 1.21.11
        spawnInteractionHitbox(def, loc);
        return spawned;
    }

    private void spawnInteractionHitbox(NodeDef def, Location loc) {
        try {
            EntityType itype = EntityType.valueOf("INTERACTION");
            Entity hit = loc.getWorld().spawnEntity(loc, itype);
            Class<?> icls = Class.forName("org.bukkit.entity.Interaction");
            if (icls.isInstance(hit)) {
                icls.getMethod("setInteractionWidth", float.class).invoke(hit, 1.2f);
                icls.getMethod("setInteractionHeight", float.class).invoke(hit, 1.6f);
                try { icls.getMethod("setResponsive", boolean.class).invoke(hit, true); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongWorld/src/main/java/vn/tntd/world/RealmWorldService.java", ignored); }
                hit.setInvulnerable(true);
                hit.setGravity(false);
                hit.setMetadata("phong_node", new FixedMetadataValue(plugin, def.key));
                hit.addScoreboardTag("phong_node");
                // Đăng ký cả hitbox để khi hết hồi sinh/harvest đều bỏ cả hai
                Entity disp = nodeEntities.get(def.key);
                if (disp != null) {
                    hit.setMetadata("phong_node_display", new FixedMetadataValue(plugin, disp.getUniqueId().toString()));
                }
                nodeEntities.put(NodeHitboxLogic.hitKey(def.key), hit);
            } else {
                hit.remove();
            }
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongWorld/src/main/java/vn/tntd/world/RealmWorldService.java", ignored); }
    }

    private boolean hasPlayerNearRealm(RealmService.Realm r, double margin) {
        if (r == null) return false;
        World w = Bukkit.getWorld(r.world);
        if (w == null || w.getPlayers().isEmpty()) return false;
        double rad = r.arenaRadius + margin;
        double radSq = rad * rad;
        for (Player p : w.getPlayers()) {
            double dx = p.getLocation().getX() - r.x;
            double dz = p.getLocation().getZ() - r.z;
            if (dx * dx + dz * dz <= radSq) return true;
        }
        return false;
    }

    private void refreshNodes() {
        if (Bukkit.getOnlinePlayers().isEmpty()) return;
        for (NodeDef def : nodes) {
            RealmService.Realm r = realms.realms().get(def.realmId);
            if (!hasPlayerNearRealm(r, 64.0)) continue;
            Location loc = nodeLocation(def);
            if (loc == null) continue;
            long readyAt = realms.nodeReadyAt(def.key);
            boolean ready = System.currentTimeMillis() >= readyAt;
            Entity existing = nodeEntities.get(def.key);
            if (existing != null && (existing.isDead() || !existing.isValid())) {
                nodeEntities.remove(def.key);
                existing = null;
            }
            if (ready && existing == null) {
                Entity e = spawnNodeEntity(def, loc);
                if (e != null) nodeEntities.put(def.key, e);
            } else if (!ready && existing != null) {
                try { existing.remove(); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongWorld/src/main/java/vn/tntd/world/RealmWorldService.java", ignored); }
                nodeEntities.remove(def.key);
                Entity hit = nodeEntities.remove(NodeHitboxLogic.hitKey(def.key));
                if (hit != null) { try { hit.remove(); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongWorld/src/main/java/vn/tntd/world/RealmWorldService.java", ignored); } }
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInteractNode(PlayerInteractEntityEvent e) {
        Entity clicked = e.getRightClicked();
        if (clicked == null) return;
        if (!clicked.hasMetadata("phong_node") && !clicked.getScoreboardTags().contains("phong_node")) return;
        e.setCancelled(true);
        Player p = e.getPlayer();
        String key = null;
        try {
            if (clicked.hasMetadata("phong_node")) key = clicked.getMetadata("phong_node").get(0).asString();
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongWorld/src/main/java/vn/tntd/world/RealmWorldService.java", ignored); }
        if (key == null) return;
        NodeDef def = null;
        String base = NodeHitboxLogic.baseKey(key);
        for (NodeDef n : nodes) if (n.key.equals(base)) { def = n; break; }
        if (def == null) return;
        int sec = realms.harvestNode(p, def.key, def.materialId);
        if (sec > 0) {
            Entity ent = nodeEntities.remove(def.key);
            if (ent != null) { try { ent.remove(); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongWorld/src/main/java/vn/tntd/world/RealmWorldService.java", ignored); } }
            Entity hit = nodeEntities.remove(NodeHitboxLogic.hitKey(def.key));
            if (hit != null) { try { hit.remove(); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongWorld/src/main/java/vn/tntd/world/RealmWorldService.java", ignored); } }
            // Nếu click trúng hitbox, dọn luôn display cùng key
            String dispId = null;
            try { if (clicked.hasMetadata("phong_node_display")) dispId = clicked.getMetadata("phong_node_display").get(0).asString(); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongWorld/src/main/java/vn/tntd/world/RealmWorldService.java", ignored); }
            if (dispId != null && ent == null) {
                Entity d = nodeEntities.remove(def.key);
                if (d != null) { try { d.remove(); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongWorld/src/main/java/vn/tntd/world/RealmWorldService.java", ignored); } }
            }
            plugin.quests().onHarvest(p, def.realmId, def.materialId);
        }
    }

    // ===================== BẢNG QUÁI THEO CÕI =====================

    private List<String> mobTypesFor(String realmId) {
        return plugin.getConfig().getStringList("mobs." + realmId + ".types");
    }

    private int mobMaxFor(String realmId) {
        return Math.max(0, plugin.getConfig().getInt("mobs." + realmId + ".max", 6));
    }

    private int countRealmMobs(String realmId) {
        int n = 0;
        for (World w : Bukkit.getWorlds()) {
            for (Entity e : w.getEntities()) {
                try {
                    if (e.getScoreboardTags().contains("PhongRealmMob") && e.hasMetadata("phong_realm")
                            && realmId.equals(e.getMetadata("phong_realm").get(0).asString())) n++;
                } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongWorld/src/main/java/vn/tntd/world/RealmWorldService.java", ignored); }
            }
        }
        return n;
    }

    private void tickMobs() {
        if (!plugin.getConfig().getBoolean("mobs.enabled", true)) return;
        long now = System.currentTimeMillis();
        long interval = Math.max(5, plugin.getConfig().getInt("mobs.interval-seconds", 20)) * 1000L;
        if (now - lastMobSpawn < interval) return;
        lastMobSpawn = now;
        for (RealmService.Realm r : realms.realms().values()) {
            if ("hub".equals(r.id)) continue;
            List<String> types = mobTypesFor(r.id);
            if (types == null || types.isEmpty()) continue;
            int max = mobMaxFor(r.id);
            if (max <= 0) continue;
            World w = Bukkit.getWorld(r.world);
            if (w == null) continue;
            List<Player> inRealm = new ArrayList<>();
            double checkR = r.arenaRadius + 30;
            for (Player p : w.getPlayers()) {
                double dx = p.getLocation().getX() - r.x;
                double dz = p.getLocation().getZ() - r.z;
                if (dx * dx + dz * dz <= checkR * checkR) inRealm.add(p);
            }
            if (inRealm.isEmpty()) continue;
            int cap = Math.min(max, plugin.getConfig().getInt("mobs.max-per-player", 4) * inRealm.size());
            int have = countRealmMobs(r.id);
            int spawnNow = Math.min(2, cap - have);
            if (spawnNow <= 0) continue;
            for (int i = 0; i < spawnNow; i++) {
                Player anchor = inRealm.get((int) (Math.random() * inRealm.size()));
                double angle = Math.random() * Math.PI * 2;
                double dist = 8 + Math.random() * 18;
                double x = anchor.getLocation().getX() + Math.cos(angle) * dist;
                double z = anchor.getLocation().getZ() + Math.sin(angle) * dist;
                // Không spawn trong bán kính arena quá xa hoặc quá gần người chơi (<6 khối)
                double rdx = x - r.x, rdz = z - r.z;
                if (rdx * rdx + rdz * rdz > (r.arenaRadius + 28.0) * (r.arenaRadius + 28.0)) continue;
                if (anchor.getLocation().distanceSquared(new Location(w, x, anchor.getLocation().getY(), z)) < 36) continue;
                if (x * x + z * z < 100 * 100) continue; // tránh hub
                // Chống lag TPS: kiểm tra chunk đã nạp TRƯỚC khi gọi getHighestBlockYAt (tránh sync chunk load)
                int bx = (int) Math.floor(x);
                int bz = (int) Math.floor(z);
                if (!w.isChunkLoaded(bx >> 4, bz >> 4)) continue;
                // Spawn ở vùng tự nhiên: không spawn trong công trình/nền nhân tạo (y 138–144)
                int natY = w.getHighestBlockYAt(bx, bz);
                if (natY >= 138 && natY <= 144) continue;
                String typeName = types.get((int) (Math.random() * types.size()));
                EntityType type;
                try { type = EntityType.valueOf(typeName.toUpperCase()); } catch (Throwable t) { continue; }
                Location loc = new Location(w, x, natY + 1, z);
                try {
                    Entity e = w.spawnEntity(loc, type);
                    if (!(e instanceof LivingEntity le)) { e.remove(); continue; }
                    le.setMetadata("phong_realm", new FixedMetadataValue(plugin, r.id));
                    le.addScoreboardTag("PhongRealmMob");
                    le.setPersistent(false);
                    le.setRemoveWhenFarAway(true);
                    String disp = plugin.materialName(typeName);
                    try {
                        le.setCustomName("§c" + typeName.substring(0, 1)
                                + typeName.substring(1).toLowerCase() + " §7· §f" + r.display);
                        le.setCustomNameVisible(false);
                    } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongWorld/src/main/java/vn/tntd/world/RealmWorldService.java", ignored); }
                } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongWorld/src/main/java/vn/tntd/world/RealmWorldService.java", ignored); }
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onRealmMobDeath(EntityDeathEvent e) {
        LivingEntity dead = e.getEntity();
        if (!dead.getScoreboardTags().contains("PhongRealmMob")) return;
        String realmId = null;
        try {
            if (dead.hasMetadata("phong_realm")) realmId = dead.getMetadata("phong_realm").get(0).asString();
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongWorld/src/main/java/vn/tntd/world/RealmWorldService.java", ignored); }
        Player killer = dead.getKiller();
        if (killer != null && realmId != null) {
            plugin.quests().onMobKill(killer, realmId, dead.getType().name());
        }
    }

    public void cleanupRealmMobs(boolean broadcast) {
        int n = 0;
        try {
            for (World w : Bukkit.getWorlds()) {
                for (Entity e : new ArrayList<>(w.getEntities())) {
                    if (e.getScoreboardTags().contains("PhongRealmMob")) {
                        try { e.remove(); n++; } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongWorld/src/main/java/vn/tntd/world/RealmWorldService.java", ignored); }
                    }
                }
            }
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongWorld/src/main/java/vn/tntd/world/RealmWorldService.java", ignored); }
        if (broadcast && n > 0) plugin.getLogger().info("Đã dọn " + n + " quái cõi.");
    }

    // ===================== ÂM THANH MÔI TRƯỜNG =====================

    private String ambientSoundFor(String realmId) {
        switch (realmId) {
            case "hoaquason": return "ENTITY_PARROT_AMBIENT";
            case "longcung": return "AMBIENT_UNDERWATER_LOOP";
            case "diaphu": return "AMBIENT_CAVE";
            case "thiendinh": return "BLOCK_BEACON_AMBIENT";
            case "taythien": return "BLOCK_NOTE_BLOCK_CHIME";
            default: return "BLOCK_NOTE_BLOCK_HARP";
        }
    }

    private String realmAt(String realmId, Location loc) {
        if (loc == null) return null;
        for (RealmService.Realm r : realms.realms().values()) {
            if (!r.world.equals(loc.getWorld().getName())) continue;
            double dx = loc.getX() - r.x;
            double dz = loc.getZ() - r.z;
            double limit = "hub".equals(r.id) ? 60 : r.arenaRadius + 30;
            if (dx * dx + dz * dz <= limit * limit) return r.id;
        }
        return null;
    }

    private void tickAmbient() {
        if (!plugin.getConfig().getBoolean("ambient.enabled", true)) return;
        long interval = Math.max(10, plugin.getConfig().getInt("ambient.interval-seconds", 45)) * 1000L;
        long now = System.currentTimeMillis();
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (!realms.isAuthOk(p)) continue;
            String r = realmAt(null, p.getLocation());
            if (r == null) { ambientRealm.remove(p.getUniqueId()); continue; }
            String prev = ambientRealm.put(p.getUniqueId(), r);
            Long last = ambientLast.get(p.getUniqueId());
            if (last != null && now - last < interval && r.equals(prev)) continue;
            ambientLast.put(p.getUniqueId(), now);
            plugin.adapter().playSound(p, ambientSoundFor(r), 0.35f, 1.0f);
        }
    }

    // ===================== WORLDGUARD REGION (reflection) =====================

    public String ensureRegions() {
        int created = 0;
        StringBuilder errors = new StringBuilder();
        try {
            Class<?> wgCls = Class.forName("com.sk89q.worldguard.WorldGuard");
            Object wg = wgCls.getMethod("getInstance").invoke(null);
            Object platform = wgCls.getMethod("getPlatform").invoke(wg);
            Object container = platform.getClass().getMethod("getRegionContainer").invoke(platform);
            Class<?> bvCls = Class.forName("com.sk89q.worldedit.math.BlockVector3");
            Method bvAt = bvCls.getMethod("at", int.class, int.class, int.class);
            Class<?> prCls = Class.forName("com.sk89q.worldguard.protection.regions.ProtectedRegion");
            Class<?> cuboidCls = Class.forName("com.sk89q.worldguard.protection.regions.ProtectedCuboidRegion");
            Class<?> flagCls = Class.forName("com.sk89q.worldguard.protection.flags.Flag");
            Class<?> flagsCls = Class.forName("com.sk89q.worldguard.protection.flags.Flags");
            Class<?> weWorldCls = Class.forName("com.sk89q.worldedit.world.World");
            Class<?> bukkitAdapter = Class.forName("com.sk89q.worldedit.bukkit.BukkitAdapter");
            Method adaptWorld = bukkitAdapter.getMethod("adapt", World.class);
            Object greetFlag = null, farewellFlag = null;
            try { greetFlag = flagsCls.getField("GREET_MESSAGE").get(null); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongWorld/src/main/java/vn/tntd/world/RealmWorldService.java", ignored); }
            try { farewellFlag = flagsCls.getField("FAREWELL_MESSAGE").get(null); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongWorld/src/main/java/vn/tntd/world/RealmWorldService.java", ignored); }

            Map<String, World> worlds = new LinkedHashMap<>();
            for (RealmService.Realm r : realms.realms().values()) {
                if ("hub".equals(r.id)) continue;
                World w = Bukkit.getWorld(r.world);
                if (w != null) worlds.put(r.world, w);
            }
            for (World w : worlds.values()) {
                Object wgWorld = adaptWorld.invoke(null, w);
                Method containerGet = container.getClass().getMethod("get", weWorldCls);
                Object rm = containerGet.invoke(container, wgWorld);
                if (rm == null) continue;
                Method hasRegion = rm.getClass().getMethod("hasRegion", String.class);
                Method addRegion = rm.getClass().getMethod("addRegion", prCls);
                for (RealmService.Realm r : realms.realms().values()) {
                    if ("hub".equals(r.id)) continue;
                    if (!r.world.equals(w.getName())) continue;
                    String regionId = "tntd_" + r.id.toLowerCase();
                    if (Boolean.TRUE.equals(hasRegion.invoke(rm, regionId))) { created++; continue; }
                    int rad = r.arenaRadius + 40;
                    int x1 = (int) Math.round(r.x) - rad, z1 = (int) Math.round(r.z) - rad;
                    int x2 = (int) Math.round(r.x) + rad, z2 = (int) Math.round(r.z) + rad;
                    Object min = bvAt.invoke(null, x1, 30, z1);
                    Object max = bvAt.invoke(null, x2, 260, z2);
                    Object region = cuboidCls.getConstructor(String.class, bvCls, bvCls).newInstance(regionId, min, max);
                    try { prCls.getMethod("setPriority", int.class).invoke(region, 10); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongWorld/src/main/java/vn/tntd/world/RealmWorldService.java", ignored); }
                    try {
                        if (greetFlag != null) region.getClass().getMethod("setFlag", flagCls, Object.class)
                                .invoke(region, greetFlag, "§6✦ " + r.display + " §7— vùng đất cõi giới");
                    } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongWorld/src/main/java/vn/tntd/world/RealmWorldService.java", ignored); }
                    try {
                        if (farewellFlag != null) region.getClass().getMethod("setFlag", flagCls, Object.class)
                                .invoke(region, farewellFlag, "§7Tạm biệt cõi §f" + r.display + "§7.");
                    } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongWorld/src/main/java/vn/tntd/world/RealmWorldService.java", ignored); }
                    addRegion.invoke(rm, region);
                    created++;
                }
                try { rm.getClass().getMethod("save").invoke(rm); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongWorld/src/main/java/vn/tntd/world/RealmWorldService.java", ignored); }
            }
            regionsCreated += created;
            regionError = "";
        } catch (Throwable t) {
            regionError = String.valueOf(t.getMessage());
            plugin.getLogger().warning("Không tạo được WorldGuard region (có thể chưa cài WorldGuard): " + t);
        }
        return "Đã tạo mới " + created + " vùng WorldGuard cho các cõi" + (regionError.isEmpty() ? "." : " (lỗi: " + regionError + ").");
    }

    public int regionsCreated() { return regionsCreated; }
    public String regionError() { return regionError; }

    public String summary() {
        return "Điểm nguyên liệu: " + nodes.size() + " | Quái cõi đang sống: " + countRealmMobsAll()
                + " | Vùng WorldGuard đã tạo: " + regionsCreated
                + (regionError.isEmpty() ? "" : " | Lỗi WG: " + regionError);
    }

    private int countRealmMobsAll() {
        int n = 0;
        try {
            for (World w : Bukkit.getWorlds()) for (Entity e : w.getEntities()) {
                if (e.getScoreboardTags().contains("PhongRealmMob")) n++;
            }
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongWorld/src/main/java/vn/tntd/world/RealmWorldService.java", ignored); }
        return n;
    }

    // ===================== VÒNG LẶP =====================

    private void tick() {
        tickCounter++;
        if (tickCounter % 5 == 0) {
            refreshNodes();
            tickAmbient();
        }
        if (tickCounter % 10 == 0) {
            tickMobs();
        }
    }
}
