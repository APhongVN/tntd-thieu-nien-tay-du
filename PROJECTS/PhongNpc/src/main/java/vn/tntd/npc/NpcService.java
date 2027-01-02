package vn.tntd.npc;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityCombustEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

/**
 * Quản lý NPC Thiếu Niên Tây Du:
 * - Sinh NPC (Villager bất tử, im lặng, không di chuyển) kèm TextDisplay (tên + danh hiệu) và ItemDisplay (biểu tượng) ở 1.19.4+.
 * - Bấm chuột phải mở hội thoại GUI tiếng Việt; NPC có thể mở shop/chế tạo/dịch chuyển/nhiệm vụ/boss/liên kết.
 * - Bảo vệ NPC khỏi sát thương, đẩy, thiêu đốt, mục tiêu mob; chống nhân bản; tự dọn phần sót sau restart.
 */
public final class NpcService implements Listener {

    public static final class NpcDef {
        public String id;
        public String name;
        public String title;
        public String action;
        public String realm;
        public String world;
        public double x, y, z;
        public String profession;
        public String color;
    }

    private final PhongNpcPlugin plugin;
    private final Map<String, NpcDef> defs = new LinkedHashMap<>();
    private final Map<String, Entity> npcEntities = new ConcurrentHashMap<>();
    private final Map<String, List<Entity>> decorations = new ConcurrentHashMap<>();
    private final Map<UUID, String> openNpc = new ConcurrentHashMap<>();
    private BukkitTask tickTask;
    private int tickCounter = 0;
    private int spawnedCount = 0;
    private volatile boolean mannequinActive = false;
    private volatile String profileErr = "";
    // Hồ sơ Mojang chính chủ A_PhongVN (uuid + property textures có chữ ký — tải sẵn trong jar)
    private String profileUuid = "";
    private String profileName = "A_PhongVN";
    private String textureValue = "";
    private String textureSignature = "";
    private final Map<UUID, Long> lastInteract = new ConcurrentHashMap<>();
    private final Map<String, SkinProfile> skinProfiles = new ConcurrentHashMap<>();

    /** Hồ sơ skin riêng cho từng NPC (13 NPC khác skin, không còn 13 bản sao A_PhongVN). */
    public static final class SkinProfile {
        public String name;
        public String id;
        public String value;
        public String signature;
    }

    /** Đọc npc_skins.json ưu tiên từ dataFolder (ngoài jar) rồi fallback resource jar. */
    private void loadSkinProfiles() {
        skinProfiles.clear();
        try {
            java.io.File ext = new java.io.File(plugin.getDataFolder(), "npc_skins.json");
            String json = null;
            if (ext.isFile()) {
                json = java.nio.file.Files.readString(ext.toPath(), java.nio.charset.StandardCharsets.UTF_8);
            } else {
                var in = plugin.getResource("npc_skins.json");
                if (in != null) {
                    json = new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
                    in.close();
                }
            }
            if (json == null || json.isBlank()) return;
            Map<String, SkinProfile> map = new Gson().fromJson(json, new TypeToken<Map<String, SkinProfile>>() {}.getType());
            if (map != null) skinProfiles.putAll(map);
            plugin.getLogger().info("Đã nạp " + skinProfiles.size() + " hồ sơ skin NPC.");
        } catch (Throwable t) {
            plugin.getLogger().warning("Không đọc được npc_skins.json: " + t.getMessage());
        }
    }

    /** Đọc profile A_PhongVN từ resource npc_profile.json (không gọi mạng). */
    private void loadProfileAsset() {
        try {
            var in = plugin.getResource("npc_profile.json");
            if (in == null) { profileErr = "thiếu npc_profile.json"; return; }
            String json = new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            in.close();
            profileUuid = extract(json, "\"id\"");
            String nm = extract(json, "\"name\"");
            if (!nm.isEmpty()) profileName = nm;
            textureValue = extract(json, "\"value\"");
            textureSignature = extract(json, "\"signature\"");
            if (profileUuid.length() == 32) {
                profileUuid = profileUuid.substring(0, 8) + "-" + profileUuid.substring(8, 12) + "-"
                        + profileUuid.substring(12, 16) + "-" + profileUuid.substring(16, 20) + "-" + profileUuid.substring(20);
            }
        } catch (Throwable t) {
            profileErr = "lỗi đọc profile: " + t.getMessage();
        }
    }

    private static String extract(String json, String key) {
        int i = json.indexOf(key);
        if (i < 0) return "";
        // Tìm dấu ':' rồi tới dấu mở chuỗi giá trị
        int colon = json.indexOf(':', i + key.length());
        if (colon < 0) return "";
        int open = json.indexOf('"', colon + 1);
        if (open < 0) return "";
        int close = json.indexOf('"', open + 1);
        if (close < 0) return "";
        return json.substring(open + 1, close);
    }

    /** Sinh NPC dạng Mannequin mang skin A_PhongVN (Paper 1.21.9+) qua reflection; null nếu không hỗ trợ. */
    private Entity spawnMannequin(NpcDef d, Location loc) {
        try {
            EntityType type = EntityType.valueOf("MANNEQUIN");
            Entity ent;
            try {
                NPC_SPAWNING.set(true);
                ent = loc.getWorld().spawnEntity(loc, type);
            } finally {
                NPC_SPAWNING.set(false);
            }
            Class<?> mannequinCls = Class.forName("org.bukkit.entity.Mannequin");
            if (!mannequinCls.isInstance(ent)) { ent.remove(); return null; }
            if (textureValue.isEmpty()) loadProfileAsset();
            SkinProfile sp = skinProfiles.get(d.id);
            String useUuid = (sp != null && sp.id != null && !sp.id.isEmpty()) ? sp.id : profileUuid;
            String useName = (sp != null && sp.name != null && !sp.name.isEmpty()) ? sp.name : profileName;
            String useValue = (sp != null && sp.value != null && !sp.value.isEmpty()) ? sp.value : textureValue;
            String useSig = (sp != null && sp.signature != null) ? sp.signature : textureSignature;
            if (useUuid.length() == 32) {
                useUuid = useUuid.substring(0, 8) + "-" + useUuid.substring(8, 12) + "-"
                        + useUuid.substring(12, 16) + "-" + useUuid.substring(16, 20) + "-" + useUuid.substring(20);
            }
            if (!useValue.isEmpty()) {
                UUID id = UUID.fromString(useUuid);
                Class<?> propCls = Class.forName("com.destroystokyo.paper.profile.ProfileProperty");
                Object prop = useSig.isEmpty()
                        ? propCls.getConstructor(String.class, String.class).newInstance("textures", useValue)
                        : propCls.getConstructor(String.class, String.class, String.class)
                                .newInstance("textures", useValue, useSig);
                boolean applied = false;
                // Ưu tiên: profile đã signed classic từ npc_skins.json (giữ nguyên dáng CLASSIC, 13 skin riêng)
                try {
                    Object pp = Bukkit.class.getMethod("createProfile", UUID.class, String.class).invoke(null, id, useName);
                    pp.getClass().getMethod("setProperty", propCls).invoke(pp, prop);
                    Class<?> rpCls = Class.forName("io.papermc.paper.datacomponent.item.ResolvableProfile");
                    Object rp = rpCls.getMethod("resolvableProfile", Class.forName("com.destroystokyo.paper.profile.PlayerProfile"))
                            .invoke(null, pp);
                    mannequinCls.getMethod("setProfile", rpCls).invoke(ent, rp);
                    applied = true;
                } catch (Throwable t) {
                    vn.aphongvn.phong.api.Diag.debug("NpcService.setProfile", t);
                }
                // V2 T2: profile gốc có "model":"slim" (Alex) trong texture → ép SkinModel.CLASSIC
                // bằng ResolvableProfile builder skinPatch (reflect an toàn; fallback về setProfile cũ).
                try {
                    Class<?> rpCls = Class.forName("io.papermc.paper.datacomponent.item.ResolvableProfile");
                    Class<?> patchBuilderCls = Class.forName("io.papermc.paper.datacomponent.item.ResolvableProfile$SkinPatchBuilder");
                    Class<?> skinModelCls = Class.forName("org.bukkit.profile.PlayerTextures$SkinModel");
                    Object classic = skinModelCls.getField("CLASSIC").get(null);
                    Object builder = rpCls.getMethod("resolvableProfile").invoke(null);
                    builder.getClass().getMethod("uuid", UUID.class).invoke(builder, id);
                    builder.getClass().getMethod("name", String.class).invoke(builder, useName);
                    builder.getClass().getMethod("addProperty", propCls).invoke(builder, prop);
                    Class<?> consumerCls = java.util.function.Consumer.class;
                    ClassLoader cl = patchBuilderCls.getClassLoader();
                    Object patcherProxy = java.lang.reflect.Proxy.newProxyInstance(cl, new Class<?>[]{consumerCls},
                            (px, m, a) -> {
                                if (m.getName().equals("accept") && a != null && a.length == 1) {
                                    try { a[0].getClass().getMethod("model", skinModelCls).invoke(a[0], classic); } catch (Throwable ignored) {}
                                }
                                return null;
                            });
                    builder.getClass().getMethod("skinPatch", consumerCls).invoke(builder, patcherProxy);
                    Object rp = builder.getClass().getMethod("build").invoke(builder);
                    mannequinCls.getMethod("setProfile", rpCls).invoke(ent, rp);
                    applied = true;
                } catch (Throwable t) {
                    vn.aphongvn.phong.api.Diag.debug("NpcService.skinPatchClassic", t);
                }
                if (!applied) {
                    Object pp = Bukkit.class.getMethod("createProfile", UUID.class, String.class).invoke(null, id, useName);
                    pp.getClass().getMethod("setProperty", propCls).invoke(pp, prop);
                    Class<?> rpCls = Class.forName("io.papermc.paper.datacomponent.item.ResolvableProfile");
                    Object rp = rpCls.getMethod("resolvableProfile", Class.forName("com.destroystokyo.paper.profile.PlayerProfile"))
                            .invoke(null, pp);
                    mannequinCls.getMethod("setProfile", rpCls).invoke(ent, rp);
                }
            }
            mannequinCls.getMethod("setImmovable", boolean.class).invoke(ent, true);
            try {
                // V2 T2: mô tả Mannequin phải là tên NPC thật, không hardcode "NPC A_PhongVN"
                mannequinCls.getMethod("setDescription", Component.class)
                        .invoke(ent, Component.text(d.name == null ? d.id : d.name));
            } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongNpc/src/main/java/vn/tntd/npc/NpcService.java", ignored); }
            try {
                Class<?> partsCls = Class.forName("com.destroystokyo.paper.SkinParts");
                Object parts = partsCls.getMethod("allParts").invoke(null);
                mannequinCls.getMethod("setSkinParts", partsCls).invoke(ent, parts);
            } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongNpc/src/main/java/vn/tntd/npc/NpcService.java", ignored); }
            try {
                Class<?> handCls = Class.forName("org.bukkit.inventory.MainHand");
                Object right = handCls.getField("RIGHT").get(null);
                mannequinCls.getMethod("setMainHand", handCls).invoke(ent, right);
            } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongNpc/src/main/java/vn/tntd/npc/NpcService.java", ignored); }
            ent.setInvulnerable(true);
            ent.setSilent(true);
            ent.setPersistent(true);
            ent.setGravity(false);
            // P44: KHÔNG bật setCustomNameVisible(true) trên entity (tránh 2 dòng tên trùng với TextDisplay)
            try {
                ent.setCustomName(null);
                ent.setCustomNameVisible(false);
            } catch (Throwable ignored) { }
            if (ent instanceof LivingEntity le) {
                le.setRemoveWhenFarAway(false);
                le.setCollidable(false);
                le.setCanPickupItems(false);
                try { le.getClass().getMethod("setPose", org.bukkit.entity.Pose.class).invoke(le, org.bukkit.entity.Pose.STANDING); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongNpc/src/main/java/vn/tntd/npc/NpcService.java", ignored); }
            }
            mannequinActive = true;
            profileErr = "";
            return ent;
        } catch (Throwable t) {
            profileErr = t.getClass().getSimpleName() + (t.getMessage() == null ? "" : ": " + t.getMessage());
            plugin.getLogger().warning("Không dùng được Mannequin cho NPC " + d.id + ": " + profileErr);
            return null;
        }
    }
    /** Cờ tạm cho phép NPC spawn bất chấp WorldGuard mob-spawning deny tại hub. */
    private static final ThreadLocal<Boolean> NPC_SPAWNING = ThreadLocal.withInitial(() -> false);

    /** Bỏ qua chặn mob-spawning của WorldGuard khi plugin đang chủ động sinh NPC (không mở cờ cho mob tự nhiên).
     *  Đồng thời chặn quái thù tự nhiên sinh ra trong bán kính 40 khối quanh hub (0,0) thay cho region flag. */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onCreatureSpawn(CreatureSpawnEvent e) {
        if (Boolean.TRUE.equals(NPC_SPAWNING.get())) {
            e.setCancelled(false);
            return;
        }
        try {
            Location l = e.getLocation();
            if (l.getWorld() != null && "world".equals(l.getWorld().getName())) {
                double dx = l.getX(), dz = l.getZ();
                if (dx * dx + dz * dz <= 40.0 * 40.0) {
                    org.bukkit.entity.Entity ent = e.getEntity();
                    if (ent instanceof org.bukkit.entity.Monster || ent instanceof org.bukkit.entity.Slime
                            || ent instanceof org.bukkit.entity.Phantom || ent instanceof org.bukkit.entity.Ghast) {
                        e.setCancelled(true);
                    }
                }
            }
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongNpc/src/main/java/vn/tntd/npc/NpcService.java", ignored); }
    }

    public NpcService(PhongNpcPlugin plugin) {
        this.plugin = plugin;
    }

    public Map<String, NpcDef> defs() { return defs; }
    public int spawnedCount() { return spawnedCount; }
    public boolean isDefAlive(String id) { return isAlive(npcEntities.get(id)); }

    public void loadDefs() {
        defs.clear();
        List<Map<?, ?>> raw = plugin.getConfig().getMapList("npcs");
        for (Map<?, ?> m : raw) {
            NpcDef d = new NpcDef();
            d.id = str(m.get("id"), "");
            if (d.id.isEmpty()) continue;
            d.name = str(m.get("name"), d.id);
            d.title = str(m.get("title"), "");
            d.action = str(m.get("action"), "huongdan");
            d.realm = str(m.get("realm"), "");
            d.world = str(m.get("world"), "world");
            d.x = num(m.get("x"), 0);
            d.y = num(m.get("y"), 0);
            d.z = num(m.get("z"), 0);
            d.profession = str(m.get("profession"), "NITWIT");
            d.color = str(m.get("color"), "YELLOW");
            defs.put(d.id, d);
        }
    }

    private static String str(Object o, String def) { return o == null ? def : String.valueOf(o); }
    private static double num(Object o, double def) {
        if (o instanceof Number n) return n.doubleValue();
        try { return Double.parseDouble(String.valueOf(o)); } catch (Throwable t) { return def; }
    }

    public void start() {
        loadDefs();
        loadProfileAsset();
        loadSkinProfiles();
        cleanupOrphans();
        ensureAll();
        tickTask = Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 60L, 40L);
    }

    public void stop() {
        if (tickTask != null) tickTask.cancel();
        for (Entity e : new ArrayList<>(npcEntities.values())) {
            try { if (e != null) e.remove(); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongNpc/src/main/java/vn/tntd/npc/NpcService.java", ignored); }
        }
        npcEntities.clear();
        for (List<Entity> list : decorations.values()) {
            for (Entity d : list) { try { if (d != null) d.remove(); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongNpc/src/main/java/vn/tntd/npc/NpcService.java", ignored); } }
        }
        decorations.clear();
        openNpc.clear();
    }

    public void cleanupOrphans() {
        try {
            for (World w : Bukkit.getWorlds()) {
                for (Entity e : new ArrayList<>(w.getEntities())) {
                    if (e.hasMetadata("phong_npc") || e.getScoreboardTags().contains("PhongNpc")
                            || e.getScoreboardTags().contains("phong_npc_deco")) {
                        try { e.remove(); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongNpc/src/main/java/vn/tntd/npc/NpcService.java", ignored); }
                    }
                }
            }
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongNpc/src/main/java/vn/tntd/npc/NpcService.java", ignored); }
    }

    /** Dọn TOÀN BỘ entity trùng mang metadata/tag NPC trong bán kính quanh vị trí (kể cả Mannequin/Display mồ côi). */
    private int purgeDuplicatesNear(NpcDef d, Location center, double radius) {
        int removed = 0;
        if (center == null || center.getWorld() == null) return 0;
        try {
            for (Entity e : new ArrayList<>(center.getWorld().getNearbyEntities(center, radius, radius, radius))) {
                boolean isNpc = e.hasMetadata("phong_npc") || e.getScoreboardTags().contains("PhongNpc");
                boolean isDeco = e.getScoreboardTags().contains("phong_npc_deco");
                if (!isNpc && !isDeco) continue;
                // P46 FIX: chỉ xóa bản trùng của chính NPC này (hoặc deco mồ côi không có tag id);
                // KHÔNG xóa TextDisplay/ItemDisplay của NPC khác đứng gần (hub cách nhau 4 khối < bán kính 8).
                String eid = "";
                if (isNpc) {
                    try { eid = e.getMetadata("phong_npc").get(0).asString(); } catch (Throwable ignored) { }
                }
                if (eid.isEmpty() && isDeco) {
                    for (String tg : e.getScoreboardTags()) {
                        if (tg.startsWith("phong_npc_id_")) {
                            eid = tg.substring("phong_npc_id_".length());
                            break;
                        }
                    }
                }
                if (!eid.isEmpty() && !eid.equals(d.id)) continue;
                try { e.remove(); removed++; } catch (Throwable ignored) { }
            }
        } catch (Throwable ignored) { }
        return removed;
    }

    /** Dọn entity mồ côi trong một chunk cụ thể khi chunk đó nạp lại. */
    private int purgeChunkOrphans(NpcDef d, Location center) {
        return purgeDuplicatesNear(d, center, 8.0);
    }

    private Location resolveLocation(NpcDef d) {
        World w = Bukkit.getWorld(d.world);
        if (w == null) w = Bukkit.getWorlds().isEmpty() ? null : Bukkit.getWorlds().get(0);
        if (w == null) return null;
        double y = d.y;
        if (y <= 0 && plugin.getConfig().getBoolean("settings.auto-ground", true)) {
            int bx = (int) Math.floor(d.x), bz = (int) Math.floor(d.z);
            if (w.isChunkLoaded(bx >> 4, bz >> 4)) {
                try { y = w.getHighestBlockYAt(bx, bz) + 1.0; }
                catch (Throwable t) { y = 142.0; }
            } else {
                y = 142.0;
            }
        } else if (y <= 0) {
            y = 142.0;
        }
        return new Location(w, d.x + 0.5, y, d.z + 0.5);
    }

    public void ensureAll() {
        for (NpcDef d : defs.values()) {
            Location loc = resolveLocation(d);
            if (loc != null && loc.getWorld() != null && "world_hub".equals(loc.getWorld().getName())) {
                try {
                    int cx = loc.getBlockX() >> 4, cz = loc.getBlockZ() >> 4;
                    if (!loc.getWorld().isChunkLoaded(cx, cz)) loc.getWorld().loadChunk(cx, cz);
                } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongNpc/src/main/java/vn/tntd/npc/NpcService.java", ignored); }
            }
            ensureOne(d);
        }
    }

    /** Chỉ sinh NPC khi chunk đích đang nạp; NPC lưu bền; luôn dọn bản trùng & deco cũ trước khi nhận lại. */
    public void ensureIfLoaded() {
        for (NpcDef d : defs.values()) {
            Entity cur = npcEntities.get(d.id);
            Location loc = resolveLocation(d);
            if (loc == null || loc.getWorld() == null) continue;
            try {
                if (!loc.getWorld().isChunkLoaded(loc.getBlockX() >> 4, loc.getBlockZ() >> 4)) continue;
            } catch (Throwable t) { continue; }
            if (isAlive(cur)) {
                // NPC đang sống: chỉ dọn bản sao NPC cùng id (không đụng decor đang hiển thị)
                purgeSameNpcExcept(d, cur.getLocation(), cur);
                if (!decorations.containsKey(d.id) || decorations.get(d.id).stream().noneMatch(this::isAlive)) {
                    for (Entity old : decorations.getOrDefault(d.id, java.util.Collections.emptyList())) {
                        try { if (old != null) old.remove(); } catch (Throwable ignored) { }
                    }
                    decorations.remove(d.id);
                    spawnDecorations(d, cur.getLocation(), cur);
                }
                continue;
            }
            // thử nhận lại entity đã lưu trong chunk (sau khi chunk nạp lại) — xóa mọi bản trùng và deco mồ côi
            Entity adopted = findNpcInChunk(d.id, loc);
            if (adopted != null) {
                purgeDuplicatesNear(d, loc, 8.0);
                Entity fresh = findNpcInChunk(d.id, loc);
                if (fresh != null) adopted = fresh;
                // Gắn lại metadata/tag nếu thiếu (đề phòng chunk lưu kiểu cũ)
                try {
                    adopted.setMetadata("phong_npc", new FixedMetadataValue(plugin, d.id));
                    adopted.addScoreboardTag("PhongNpc");
                    adopted.addScoreboardTag("phong_npc_" + d.id);
                    adopted.setPersistent(true);
                } catch (Throwable ignored) { }
                npcEntities.put(d.id, adopted);
                List<Entity> old = decorations.remove(d.id);
                if (old != null) for (Entity de : old) { try { if (de != null) de.remove(); } catch (Throwable ignored) { } }
                spawnDecorations(d, adopted.getLocation(), adopted);
                continue;
            }
            ensureOne(d);
        }
    }

    /** Xóa bản sao NPC cùng id quanh vị trí (trừ `keep`), chỉ trên entity loại Mannequin/Villager. */
    private void purgeSameNpcExcept(NpcDef d, Location center, Entity keep) {
        if (center == null || center.getWorld() == null) return;
        try {
            for (Entity e : new ArrayList<>(center.getWorld().getNearbyEntities(center, 10, 10, 10))) {
                if (e == null || e.getUniqueId().equals(keep.getUniqueId())) continue;
                if (!e.hasMetadata("phong_npc")) continue;
                String eid = "";
                try { eid = e.getMetadata("phong_npc").get(0).asString(); } catch (Throwable ignored) { }
                if (!d.id.equals(eid)) continue;
                e.remove();
            }
        } catch (Throwable ignored) { }
    }

    private Entity findNpcInChunk(String id, Location loc) {
        Entity found = null;
        try {
            for (Entity e : loc.getWorld().getNearbyEntities(loc, 5, 5, 5)) {
                boolean tag = e.getScoreboardTags().contains("phong_npc_" + id) || e.getScoreboardTags().contains("PhongNpc");
                if (!tag && !e.hasMetadata("phong_npc")) continue;
                String eid = "";
                if (e.hasMetadata("phong_npc")) {
                    try { eid = e.getMetadata("phong_npc").get(0).asString(); } catch (Throwable ignored) { }
                }
                if (eid.isEmpty() && e.getScoreboardTags().contains("phong_npc_" + id)) eid = id;
                if (!id.equals(eid)) continue;
                if (!(e instanceof Villager) && !e.getType().name().equals("MANNEQUIN")) continue;
                if (found == null) found = e;
            }
        } catch (Throwable ignored) { }
        return found;
    }

    private boolean isAlive(Entity e) {
        try { return e != null && !e.isDead() && e.isValid(); } catch (Throwable t) { return false; }
    }

    private void ensureOne(NpcDef d) {
        Entity cur = npcEntities.get(d.id);
        if (isAlive(cur)) return;
        if (cur != null) {
            List<Entity> old = decorations.remove(d.id);
            if (old != null) for (Entity e : old) { try { if (e != null) e.remove(); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongNpc/src/main/java/vn/tntd/npc/NpcService.java", ignored); } }
        }
        Location loc = resolveLocation(d);
        if (loc == null || loc.getWorld() == null) return;
        // Chuẩn hóa cao độ chỉ khi chunk đã nạp (không gây sync chunk load)
        int floorY = 142;
        if (loc.getWorld().isChunkLoaded(loc.getBlockX() >> 4, loc.getBlockZ() >> 4)) {
            try { floorY = loc.getWorld().getHighestBlockYAt(loc.getBlockX(), loc.getBlockZ()) + 1; } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongNpc/src/main/java/vn/tntd/npc/NpcService.java", ignored); }
        }
        if (loc.getY() < floorY) loc = loc.clone().add(0, floorY - loc.getY(), 0);
        try {
            int cx = loc.getBlockX() >> 4, cz = loc.getBlockZ() >> 4;
            if (!loc.getWorld().isChunkLoaded(cx, cz)) return; // chỉ sinh khi chunk đã nạp
            // ROOT-CAUSE FIX: dọn mọi bản trùng/decor mồ côi trong bán kính trước khi sinh mới
            purgeDuplicatesNear(d, loc, 8.0);
            // Hướng mặt ban đầu: NPC quay về tâm spawn/cõi tương ứng
            loc = applyBaseYaw(d, loc);
            Entity npc = null;
            boolean useModel = plugin.getConfig().getBoolean("settings.player-model", true);
            if (useModel) npc = spawnMannequin(d, loc);
            if (npc == null && !mannequinActive) {
                // Tương thích phiên bản cũ (không có Mannequin): dùng dân làng làm phương án dự phòng
                Villager v;
                try {
                    NPC_SPAWNING.set(true);
                    v = loc.getWorld().spawn(loc, Villager.class);
                } finally {
                    NPC_SPAWNING.set(false);
                }
                v.setAI(false);
                v.setInvulnerable(true);
                v.setSilent(true);
                v.setPersistent(true);
                v.setRemoveWhenFarAway(false);
                v.setCollidable(false);
                v.setCanPickupItems(false);
                // P44: KHÔNG hiện 2 dòng tên trùng nhau (chỉ dùng 1 TextDisplay phía trên NPC)
                try {
                    v.setCustomName(null);
                    v.setCustomNameVisible(false);
                } catch (Throwable ignored) { }
                v.setProfession(safeProfession(d.profession));
                v.setVillagerLevel(2);
                npc = v;
            }
            try {
                npc.setMetadata("phong_npc", new FixedMetadataValue(plugin, d.id));
                npc.addScoreboardTag("PhongNpc");
                npc.addScoreboardTag("phong_npc_" + d.id);
                if (mannequinActive) npc.addScoreboardTag("phong_npc_model");
                // P44: tắt glowing trắng trên NPC theo yêu cầu chủ dự án
                try { npc.setGlowing(false); } catch (Throwable ignored) { }
            } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongNpc/src/main/java/vn/tntd/npc/NpcService.java", ignored); }
            npcEntities.put(d.id, npc);
            spawnedCount++;
            // Xóa decor cũ của chính NPC này trước khi tạo decor mới
            List<Entity> oldDeco = decorations.remove(d.id);
            if (oldDeco != null) for (Entity de : oldDeco) { try { if (de != null) de.remove(); } catch (Throwable ignored) { } }
            spawnDecorations(d, loc, npc);
        } catch (Throwable t) {
            plugin.getLogger().warning("Không tạo được NPC " + d.id + ": " + t);
        }
    }

    @SuppressWarnings("deprecation")
    private Villager.Profession safeProfession(String name) {
        try { return Villager.Profession.valueOf(name.toUpperCase()); }
        catch (Throwable t) { return Villager.Profession.NITWIT; }
    }

    private void applyGlow(Entity v, String color) {
        try {
            Scoreboard sb = Bukkit.getScoreboardManager().getMainScoreboard();
            String teamName = ("pnpc_" + color).toLowerCase();
            if (teamName.length() > 16) teamName = teamName.substring(0, 16);
            Team team = sb.getTeam(teamName);
            if (team == null) team = sb.registerNewTeam(teamName);
            try {
                team.setColor(org.bukkit.ChatColor.valueOf(color.toUpperCase()));
            } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongNpc/src/main/java/vn/tntd/npc/NpcService.java", ignored); }
            if (!team.hasEntry(v.getUniqueId().toString())) team.addEntry(v.getUniqueId().toString());
            v.setGlowing(false);
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongNpc/src/main/java/vn/tntd/npc/NpcService.java", ignored); }
    }

    private final Map<String, Long> lastDecoAt = new ConcurrentHashMap<>();

    /** TextDisplay (tên + danh hiệu) và ItemDisplay (biểu tượng) trên đầu NPC nếu server 1.19.4+. */
    private void spawnDecorations(NpcDef d, Location base, Entity npc) {
        // Chống rò rỉ: mỗi NPC tối đa 1 lần tạo decor trong 2 giây; dọn mọi decor cũ trùng vị trí cùng id
        long nowMs = System.currentTimeMillis();
        Long prevAt = lastDecoAt.get(d.id);
        if (prevAt != null && nowMs - prevAt < 2000L) return;
        lastDecoAt.put(d.id, nowMs);
        try {
            if (d != null && d.id != null && base != null && base.getWorld() != null) {
                for (Entity old : new ArrayList<>(base.getWorld().getNearbyEntities(base.clone().add(0, 2.5, 0), 3.5, 3.5, 3.5))) {
                    if (old == null || !old.getScoreboardTags().contains("phong_npc_deco")) continue;
                    String tagId = null;
                    for (String tg : old.getScoreboardTags()) {
                        if (tg.startsWith("phong_npc_id_")) tagId = tg.substring("phong_npc_id_".length());
                    }
                    if (tagId == null || tagId.equals(d.id)) {
                        try { old.remove(); } catch (Throwable ignored) { }
                    }
                }
            }
        } catch (Throwable ignored) { }
        List<Entity> list = new ArrayList<>();
        try {
            Class<?> textDisplayCls = Class.forName("org.bukkit.entity.TextDisplay");
            EntityType textType = EntityType.valueOf("TEXT_DISPLAY");
            Entity nameTag = base.getWorld().spawnEntity(base.clone().add(0, 2.45, 0), textType);
            if (textDisplayCls.isInstance(nameTag)) {
                textDisplayCls.getMethod("setBillboard", Class.forName("org.bukkit.entity.Display$Billboard"))
                        .invoke(nameTag, enumValue("org.bukkit.entity.Display$Billboard", "CENTER"));
                try { textDisplayCls.getMethod("setLineWidth", int.class).invoke(nameTag, 160); } catch (Throwable ignored) { }
                try { textDisplayCls.getMethod("setAlignment", Class.forName("org.bukkit.entity.TextDisplay$TextAlignment"))
                        .invoke(nameTag, enumValue("org.bukkit.entity.TextDisplay$TextAlignment", "CENTER")); } catch (Throwable ignored) { }
                try { textDisplayCls.getMethod("setDefaultBackground", boolean.class).invoke(nameTag, false); } catch (Throwable ignored) { }
                // P46 FIX: Paper 1.21.11 dùng TextDisplay.text(Component) (KHÔNG có setText(Component)!)
                // P48 (M1-13): chỉ hiện tên NPC phía trên đầu (không kèm danh hiệu/lệnh)
                String displayStr = "§e" + (d.name == null || d.name.isBlank() ? d.id : d.name);
                Component styled = vn.aphongvn.phong.api.TextStyle.plainStyle(vn.aphongvn.phong.api.TextStyle.legacy(displayStr));
                boolean setOk = false;
                try {
                    textDisplayCls.getMethod("text", net.kyori.adventure.text.Component.class).invoke(nameTag, styled);
                    setOk = true;
                } catch (NoSuchMethodException ignored) { }
                if (!setOk) {
                    try {
                        textDisplayCls.getMethod("setText", String.class).invoke(nameTag, displayStr);
                        setOk = true;
                    } catch (Throwable t2) {
                        plugin.getLogger().warning("TextDisplay không hỗ trợ text/setText cho NPC " + d.id + ": " + t2.getMessage());
                    }
                }
                try {
                    Object bg = Class.forName("org.bukkit.Color").getMethod("fromARGB", int.class)
                            .invoke(null, 0x55000000);
                    nameTag.getClass().getMethod("setBackgroundColor", org.bukkit.Color.class).invoke(nameTag, bg);
                } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongNpc/src/main/java/vn/tntd/npc/NpcService.java", ignored); }
                try { nameTag.getClass().getMethod("setShadowed", boolean.class).invoke(nameTag, true); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongNpc/src/main/java/vn/tntd/npc/NpcService.java", ignored); }
                try { nameTag.getClass().getMethod("setSeeThrough", boolean.class).invoke(nameTag, false); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongNpc/src/main/java/vn/tntd/npc/NpcService.java", ignored); }
                nameTag.addScoreboardTag("phong_npc_deco");
                nameTag.addScoreboardTag("phong_npc_id_" + d.id);
                nameTag.setPersistent(false);
                try { nameTag.setGravity(false); nameTag.setInvulnerable(true); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongNpc/src/main/java/vn/tntd/npc/NpcService.java", ignored); }
                list.add(nameTag);
            } else {
                nameTag.remove();
            }
        } catch (Throwable err) { plugin.getLogger().warning("Lỗi tạo TextDisplay NPC " + d.id + ": " + err.getMessage()); }
        try {
            Class<?> itemDisplayCls = Class.forName("org.bukkit.entity.ItemDisplay");
            EntityType itemType = EntityType.valueOf("ITEM_DISPLAY");
            Entity icon = base.getWorld().spawnEntity(base.clone().add(0, 2.05, 0), itemType);
            if (itemDisplayCls.isInstance(icon)) {
                itemDisplayCls.getMethod("setItemStack", ItemStack.class).invoke(icon, iconForAction(d.action));
                try {
                    itemDisplayCls.getMethod("setBillboard", Class.forName("org.bukkit.entity.Display$Billboard"))
                            .invoke(icon, enumValue("org.bukkit.entity.Display$Billboard", "CENTER"));
                } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongNpc/src/main/java/vn/tntd/npc/NpcService.java", ignored); }
                try { setDisplayTransform(itemDisplayCls, icon, 0.5f); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongNpc/src/main/java/vn/tntd/npc/NpcService.java", ignored); }
                try { itemDisplayCls.getMethod("setPersistent", boolean.class).invoke(icon, false); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongNpc/src/main/java/vn/tntd/npc/NpcService.java", ignored); }
                icon.addScoreboardTag("phong_npc_deco");
                icon.addScoreboardTag("phong_npc_id_" + d.id);
                icon.setGravity(false);
                icon.setInvulnerable(true);
                list.add(icon);
            } else {
                icon.remove();
            }
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongNpc/src/main/java/vn/tntd/npc/NpcService.java", ignored); }
        if (!list.isEmpty()) decorations.put(d.id, list);
        // Đảm bảo NPC không bao giờ bị nhân bản trong cùng chunk
        try {
            if (npc != null && npc.getWorld().isChunkLoaded(npc.getLocation().getBlockX() >> 4, npc.getLocation().getBlockZ() >> 4)) {
                // Chỉ dọn bản trùng NPC cùng id (KHÔNG xóa decor là TextDisplay/ItemDisplay vừa tạo)
                int dedup = 0;
                for (Entity e : new ArrayList<>(npc.getWorld().getNearbyEntities(npc.getLocation(), 10, 10, 10))) {
                    if (e == null || e.getUniqueId().equals(npc.getUniqueId())) continue;
                    if (!e.hasMetadata("phong_npc")) continue;
                    String eid = "";
                    try { eid = e.getMetadata("phong_npc").get(0).asString(); } catch (Throwable ignored) { }
                    if (!d.id.equals(eid)) continue;
                    if (e instanceof Villager || e.getType().name().equals("MANNEQUIN") || e.getType() == EntityType.VILLAGER || "MANNEQUIN".equals(e.getType().name())) {
                        try { e.remove(); dedup++; } catch (Throwable ignored) { }
                    }
                }
                if (dedup > 0) plugin.getLogger().fine("Đã dọn " + dedup + " NPC trùng quanh " + d.id);
            }
        } catch (Throwable ignored) { }
    }

    private int purgeExtrasExceptCount(NpcDef d, Location center, Entity keep) {
        int n = 0;
        try {
            for (Entity e : new ArrayList<>(center.getWorld().getNearbyEntities(center, 10, 10, 10))) {
                if (e == null || e.getUniqueId().equals(keep.getUniqueId())) continue;
                boolean isDeco = e.getScoreboardTags().contains("phong_npc_deco");
                boolean isSameNpc = false;
                if (e.hasMetadata("phong_npc")) {
                    try { isSameNpc = d.id.equals(e.getMetadata("phong_npc").get(0).asString()); } catch (Throwable ignored) { }
                }
                if (!isDeco && !isSameNpc) continue;
                if (isDeco && e.getLocation().distanceSquared(center) > 4.0) continue;
                e.remove(); n++;
            }
        } catch (Throwable ignored) { }
        return n;
    }

    private void purgeExtrasExcept(NpcDef d, Location center, Entity keep) {
        if (center == null || center.getWorld() == null) return;
        try {
            for (Entity e : new ArrayList<>(center.getWorld().getNearbyEntities(center, 10, 10, 10))) {
                if (e == null || e.getUniqueId().equals(keep.getUniqueId())) continue;
                if (!e.hasMetadata("phong_npc")) continue;
                String eid = "";
                try { eid = e.getMetadata("phong_npc").get(0).asString(); } catch (Throwable ignored) { }
                if (!d.id.equals(eid)) continue;
                e.remove();
            }
        } catch (Throwable ignored) { }
    }

    private static Object enumValue(String className, String name) throws Exception {
        Class<?> cls = Class.forName(className);
        for (Object c : cls.getEnumConstants()) if (String.valueOf(c).equals(name)) return c;
        return cls.getEnumConstants()[0];
    }

    private static ItemStack iconForAction(String action) {
        switch (action == null ? "" : action) {
            case "huongdan": return new ItemStack(org.bukkit.Material.BOOK);
            case "tudao": return new ItemStack(org.bukkit.Material.EXPERIENCE_BOTTLE);
            case "thuongnhan": return new ItemStack(org.bukkit.Material.GOLD_INGOT);
            case "renluyen": return new ItemStack(org.bukkit.Material.ANVIL);
            case "sukien": return new ItemStack(org.bukkit.Material.DRAGON_EGG);
            case "dichchuyen": return new ItemStack(org.bukkit.Material.COMPASS);
            case "kynang": return new ItemStack(org.bukkit.Material.NETHER_STAR);
            case "cholink": return new ItemStack(org.bukkit.Material.ENDER_PEARL);
            default: return new ItemStack(org.bukkit.Material.BELL);
        }
    }

    /** Gán yaw theo vị trí: hub quay về tâm Trung Tâm (0,0); 5 đảo quay về tâm đảo; không thuộc đảo thì giữ mặc định. */
    private Location applyBaseYaw(NpcDef d, Location loc) {
        if (loc == null || loc.getWorld() == null) return loc;
        try {
            double cx = 0.0, cz = 0.0;
            if (!"world_hub".equals(loc.getWorld().getName())) {
                double[][] centers = {{-600, -600}, {600, -600}, {-600, 600}, {600, 600}, {0, -1400}};
                double best = 1e18;
                for (double[] c : centers) {
                    double dist = Math.hypot(loc.getX() - c[0], loc.getZ() - c[1]);
                    if (dist < best && dist < 120) { best = dist; cx = c[0]; cz = c[1]; }
                }
                if (best >= 1e18) return loc;
            }
            double dx = cx - loc.getX(), dz = cz - loc.getZ();
            if (dx * dx + dz * dz > 0.0001) {
                loc = loc.clone();
                loc.setYaw((float) Math.toDegrees(Math.atan2(-dx, dz)));
                loc.setPitch(0f);
            }
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongNpc/src/main/java/vn/tntd/npc/NpcService.java", ignored); }
        return loc;
    }

    /** Lớp 5: NPC quay mặt về phía người chơi gần nhất trong bán kính cấu hình (mặc định 8 ô); không có người thì quay về hướng tâm gốc. */
    private void updateNpcFacing() {
        double radius = plugin.getConfig().getDouble("settings.face-radius", 15.0);
        for (Map.Entry<String, Entity> en : npcEntities.entrySet()) {
            Entity npc = en.getValue();
            if (!isAlive(npc) || npc.getWorld() == null) continue;
            Location cur = npc.getLocation();
            Player nearest = null;
            double best = radius * radius;
            try {
                for (Player p : cur.getWorld().getPlayers()) {
                    if (p.isDead() || !p.isOnline()) continue;
                    double d2 = p.getLocation().distanceSquared(cur);
                    if (d2 <= best) { best = d2; nearest = p; }
                }
            } catch (Throwable ignored) { }
            float yaw, pitch = 0f;
            if (nearest != null) {
                Location eye = nearest.getEyeLocation();
                double dx = eye.getX() - cur.getX();
                double dz = eye.getZ() - cur.getZ();
                yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
                double dy = eye.getY() - (cur.getY() + 1.6);
                double horiz = Math.sqrt(dx * dx + dz * dz);
                if (horiz > 0.01) pitch = (float) -Math.toDegrees(Math.atan2(dy, horiz));
                pitch = Math.max(-30f, Math.min(30f, pitch));
            } else {
                Location base = applyBaseYaw(defs.get(en.getKey()), cur.clone());
                yaw = base.getYaw();
                pitch = base.getPitch();
            }
            try {
                float yawDiff = ((yaw - cur.getYaw() + 540f) % 360f) - 180f;
                if (Math.abs(yawDiff) > 0.5f || Math.abs(cur.getPitch() - pitch) > 0.5f) {
                    npc.setRotation(yaw, pitch);
                }
            } catch (Throwable ignored) { }
        }
    }

    private void refreshDecorationsPositions() {
        for (Map.Entry<String, Entity> en : npcEntities.entrySet()) {
            NpcDef d = defs.get(en.getKey());
            Entity npc = en.getValue();
            List<Entity> list = decorations.get(en.getKey());
            if (d == null || !isAlive(npc) || list == null) continue;
            Location loc = npc.getLocation();
            for (Entity deco : list) {
                if (!isAlive(deco)) continue;
                try {
                    String type = deco.getType().name();
                    if (type.equals("TEXT_DISPLAY")) {
                        Location target = loc.clone().add(0, 2.45, 0);
                        if (deco.getLocation().distanceSquared(target) > 0.04) deco.teleport(target);
                    } else if (type.equals("ITEM_DISPLAY")) {
                        double bob = Math.sin(System.currentTimeMillis() / 600.0) * 0.08;
                        Location target = loc.clone().add(0, 2.05 + bob, 0);
                        if (deco.getLocation().distanceSquared(target) > 0.04) deco.teleport(target);
                    }
                } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongNpc/src/main/java/vn/tntd/npc/NpcService.java", ignored); }
            }
        }
    }

    // ===================== TƯƠNG TÁC =====================

    @EventHandler(priority = EventPriority.HIGH)
    public void onInteract(PlayerInteractEntityEvent e) {
        handleInteract(e.getPlayer(), e.getRightClicked(), e);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInteractAt(PlayerInteractAtEntityEvent e) {
        handleInteract(e.getPlayer(), e.getRightClicked(), e);
    }

    private void handleInteract(Player p, Entity clicked, org.bukkit.event.Cancellable event) {
        if (clicked == null) return;
        String npcId = null;
        if (clicked.hasMetadata("phong_npc")) {
            try { npcId = clicked.getMetadata("phong_npc").get(0).asString(); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongNpc/src/main/java/vn/tntd/npc/NpcService.java", ignored); }
        }
        if (npcId == null) {
            for (String tag : clicked.getScoreboardTags()) {
                if (tag.startsWith("phong_npc_")) { npcId = tag.substring("phong_npc_".length()); break; }
            }
        }
        if (npcId == null) return;
        event.setCancelled(true);
        long now = System.currentTimeMillis();
        Long last = lastInteract.put(p.getUniqueId(), now);
        if (last != null && now - last < 250L) return;
        NpcDef d = defs.get(npcId);
        if (d == null) return;
        openDialogue(p, d);
    }

    public void openDialogue(Player p, NpcDef d) {
        openNpc.put(p.getUniqueId(), d.id);
        // Giao diện GUI riêng cho từng NPC (plugins/PhongNpc/gui.yml) — bấm nút trong GUI để chạy chức năng.
        NpcGuiLayout layout = NpcGuiLayout.forNpc(plugin, d);
        if (layout == null || layout.openOnClick) {
            new NpcGui(plugin, this).openGui(p, d);
        } else {
            runAction(p, d.action);
        }
        try {
            p.getWorld().playSound(p.getLocation(), "ENTITY_VILLAGER_YES", 0.8f, 1.2f);
        } catch (Throwable err) { vn.aphongvn.phong.api.Diag.debug("PhongNpc/src/main/java/vn/tntd/npc/NpcService.java", err); }
    }

    /** Thực thi hành động khi người chơi chọn trong GUI hội thoại (đóng GUI trước khi mở lệnh/GUI khác). */
    public void runAction(Player p, String action) {
        if (p == null) return;
        if (action != null && action.startsWith("/")) {
            p.closeInventory();
            p.performCommand(action.substring(1).trim());
            return;
        }
        switch (action == null ? "" : action) {
            case "huongdan":
                // V2 Gate A2/A7: KHÔNG bắn tường chat tellraw — mở GUI hướng dẫn 54 ô ngay
                p.closeInventory();
                if (plugin.core() != null) {
                    plugin.core().openHelpGui(p, p.hasPermission("phong.admin") || p.isOp());
                } else {
                    plugin.msg(p, "§7Gõ §e/tntd §7để mở Đại Sảnh Menu · §e/help §7xem hướng dẫn");
                }
                break;
            case "tudao":
                p.closeInventory();
                try {
                    var rpg = Bukkit.getPluginManager().getPlugin("PhongRpg");
                    if (rpg != null) {
                        try {
                            rpg.getClass().getMethod("openStatsGui", Player.class).invoke(rpg, p);
                        } catch (NoSuchMethodException nsme) {
                            rpg.getClass().getMethod("openHeroGui", Player.class).invoke(rpg, p);
                        }
                        return;
                    }
                } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongNpc/src/main/java/vn/tntd/npc/NpcService.java", ignored); }
                dispatch(p, "stats");
                break;
            case "thuongnhan":
                p.closeInventory();
                dispatch(p, "shop");
                break;
            case "renluyen":
                p.closeInventory();
                dispatch(p, "craft");
                break;
            case "sukien":
                p.closeInventory();
                dispatch(p, "boss");
                plugin.msg(p, "§7Nhiệm vụ ngày: §e/quests");
                break;
            case "dichchuyen":
                p.closeInventory();
                dispatch(p, "warps");
                break;
            case "kynang":
                p.closeInventory();
                if (!dispatch(p, "skills")) dispatch(p, "cast");
                break;
            case "cholink":
                p.closeInventory();
                plugin.msg(p, "§9Liên kết Discord: §egõ /link §7(nhận mã 6 số) rồi dùng lệnh liên kết trên Discord.");
                plugin.msg(p, "§7Hỏi đáp trong game: §e/ask <câu hỏi>");
                break;
            case "coi":
                p.closeInventory();
                dispatch(p, "quests");
                dispatch(p, "warps");
                break;
            case "heroshop":
            case "events":
            case "boss":
            case "quests":
            case "nhiemvu":
            case "warps":
            case "craft":
            case "chetao":
            case "enhance":
            case "ah":
            case "shop":
            case "skills":
            case "hero":
            case "hoso":
            case "profile":
            case "toc":
            case "rank":
            case "thebai":
            case "kho":
            case "nickname":
            case "enchants":
            case "ce":
            case "mail":
            case "ask":
            case "help":
            case "stats":
            case "settings":
                p.closeInventory();
                dispatch(p, action);
                break;
            case "market":
                p.closeInventory();
                dispatch(p, "ah");
                break;
            default:
                p.closeInventory();
                dispatch(p, "tntd");
        }
    }

    private boolean dispatch(Player p, String cmd) {
        try {
            p.performCommand(cmd);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    // ===================== BẢO VỆ NPC =====================

    private boolean isNpc(Entity e) {
        try { return e != null && (e.hasMetadata("phong_npc") || e.getScoreboardTags().contains("PhongNpc")); }
        catch (Throwable t) { return false; }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent e) {
        if (isNpc(e.getEntity())) e.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDamageBy(EntityDamageByEntityEvent e) {
        if (isNpc(e.getEntity())) {
            e.setCancelled(true);
            if (e.getDamager() instanceof Player p && p.hasPermission("phong.npc.bypass")) {
                return;
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onTarget(EntityTargetEvent e) {
        if (isNpc(e.getEntity()) || isNpc(e.getTarget())) e.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onCombust(EntityCombustEvent e) {
        if (isNpc(e.getEntity())) e.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDeath(EntityDeathEvent e) {
        if (isNpc(e.getEntity())) {
            e.getDrops().clear();
            e.setDroppedExp(0);
        }
    }

    // ===================== VFX NHẸ =====================

    private void tick() {
        tickCounter++;
        if (tickCounter % 4 == 0 && plugin.getConfig().getBoolean("settings.auto-respawn", true)) ensureIfLoaded();
        if (tickCounter % 2 == 0) refreshDecorationsPositions();
        if (tickCounter % 2 == 0 && plugin.getConfig().getBoolean("settings.face-player", true)) updateNpcFacing();
        int interval = plugin.getConfig().getInt("settings.vfx-interval-ticks", 80);
        if (interval <= 0 || tickCounter % Math.max(1, interval / 40) != 0) return;
        double radius = plugin.getConfig().getDouble("settings.vfx-radius", 32.0);
        for (Map.Entry<String, Entity> en : npcEntities.entrySet()) {
            NpcDef d = defs.get(en.getKey());
            Entity npc = en.getValue();
            if (d == null || !isAlive(npc)) continue;
            Location loc = npc.getLocation().add(0, 1.4, 0);
            for (Player p : loc.getWorld().getPlayers()) {
                try {
                    if (p.getLocation().distanceSquared(loc) > radius * radius) continue;
                    double a = Math.random() * Math.PI * 2;
                    Location pt = loc.clone().add(Math.cos(a) * 0.8, Math.random() * 0.9 - 0.2, Math.sin(a) * 0.8);
                    plugin.adapter().spawnParticle(p, pt, "ENCHANT", 1, 0, 0, 0, 0);
                } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongNpc/src/main/java/vn/tntd/npc/NpcService.java", ignored); }
            }
        }
    }

    /** P48: admin đổi tọa độ NPC về chỗ người chơi đang đứng (lưu vào config npcs.<id>). */
    public boolean adminTeleportToPlayer(String id, Player p) {
        NpcDef d = defs.get(id);
        if (d == null || p == null) return false;
        d.world = p.getWorld().getName();
        d.x = p.getLocation().getX();
        d.y = p.getLocation().getY();
        d.z = p.getLocation().getZ();
        saveDefsToConfig();
        return true;
    }

    /** P48: admin đổi tên NPC. */
    public boolean adminRename(String id, String newName) {
        NpcDef d = defs.get(id);
        if (d == null || newName == null || newName.isBlank()) return false;
        d.name = newName;
        saveDefsToConfig();
        return true;
    }

    /** P48: admin đổi skin NPC (lưu vào relic skins trong npc_skins.json). */
    public boolean adminSetSkin(String id, String playerName) {
        NpcDef d = defs.get(id);
        if (d == null || playerName == null || playerName.isBlank()) return false;
        try {
            java.io.File f = new java.io.File(plugin.getDataFolder(), "npc_skins.json");
            Map<String, SkinProfile> map = new java.util.LinkedHashMap<>();
            if (f.isFile()) {
                String json = java.nio.file.Files.readString(f.toPath(), java.nio.charset.StandardCharsets.UTF_8);
                Map<String, SkinProfile> loaded = new Gson().fromJson(json, new TypeToken<Map<String, SkinProfile>>() {}.getType());
                if (loaded != null) map.putAll(loaded);
            }
            SkinProfile sp = map.getOrDefault(id, new SkinProfile());
            sp.name = playerName;
            map.put(id, sp);
            skinProfiles.put(id, sp);
            String out = new Gson().toJson(map);
            java.nio.file.Files.write(f.toPath(), out.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return true;
        } catch (Throwable t) {
            plugin.getLogger().warning("adminSetSkin lỗi: " + t.getMessage());
            return false;
        }
    }

    /** P48: admin lưu vị trí/tên NPC vào config làm mặc định. */
    public void saveDefsToConfig() {
        try {
            List<java.util.Map<String, Object>> out = new ArrayList<>();
            for (NpcDef d : defs.values()) {
                java.util.Map<String, Object> m = new java.util.LinkedHashMap<>();
                m.put("id", d.id);
                m.put("name", d.name);
                m.put("title", d.title);
                m.put("action", d.action);
                m.put("realm", d.realm);
                m.put("world", d.world);
                m.put("x", d.x);
                m.put("y", d.y);
                m.put("z", d.z);
                m.put("profession", d.profession);
                m.put("color", d.color);
                out.add(m);
            }
            plugin.getConfig().set("npcs", out);
            plugin.saveConfig();
        } catch (Throwable t) {
            plugin.getLogger().warning("saveDefsToConfig lỗi: " + t.getMessage());
        }
    }

    public void classicReloadAndRespawn() {
        cleanupOrphans();
        loadDefs();
        ensureAll();
    }

    public String statusLine() {
        String model = mannequinActive ? "Mannequin TNTD" : ("dân làng dự phòng" + (profileErr.isEmpty() ? "" : " [" + profileErr + "]"));
        return "NPC định nghĩa: " + defs.size() + " | Đang sống: " + countAlive()
                + " | Model: " + model
                + " | ItemDisplay/TextDisplay: " + (plugin.adapter().hasItemDisplay() ? "bật" : "giản lược (1.16–1.19.3)");
    }

    public int countAlive() {
        int n = 0;
        for (Entity e : npcEntities.values()) if (isAlive(e)) n++;
        return n;
    }

    public List<String> listLines() {
        List<String> out = new ArrayList<>();
        for (NpcDef d : defs.values()) {
            Entity e = npcEntities.get(d.id);
            out.add(d.id + " — " + d.name + " (" + d.action + ") " + (isAlive(e) ? "§a[đang sống]" : "§c[chưa spawn]"));
        }
        return out;
    }

    /** API 1.20.6+/1.21: dùng Transformation thay setScale(float) (IDEA-0045). */
    private static void setDisplayTransform(Class<?> displayCls, Entity e, float scale) {
        try {
            Class<?> trCls = Class.forName("org.bukkit.util.Transformation");
            Class<?> vecCls = Class.forName("org.joml.Vector3f");
            Class<?> quatCls = Class.forName("org.joml.Quaternionf");
            Object zero = vecCls.getConstructor(float.class, float.class, float.class).newInstance(0f, 0f, 0f);
            Object sc = vecCls.getConstructor(float.class, float.class, float.class).newInstance(scale, scale, scale);
            Object q = quatCls.getConstructor().newInstance();
            Object tr = trCls.getConstructor(vecCls, quatCls, vecCls, quatCls).newInstance(zero, q, sc, q);
            displayCls.getMethod("setTransformation", trCls).invoke(e, tr);
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongNpc/src/main/java/vn/tntd/npc/NpcService.java", ignored); }
    }
}
