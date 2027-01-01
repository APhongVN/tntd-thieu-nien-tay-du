package vn.tntd.boss;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitTask;
import vn.aphongvn.phong.api.TextStyle;
import vn.aphongvn.phong.core.PhongCore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Điều phối boss: lịch cố định 20:00 (thứ 2–CN theo config), cảnh báo 10/5/1 phút,
 * despawn sau 20 phút, HP scaling chốt ở 60 s, pha 70%/35% với cảnh báo mặt đất >=1.5 s,
 * leash arena + reset nếu trống 60 s, thưởng 1 lần/người/spawn lưu DB, người offline nhận qua hộp thư.
 */
public final class BossService implements Listener {

    public static final class BossDef {
        public String id;
        public String display;
        public String realm;
        public String day;
        public double baseHp;
        public String arena;
        public String mob;
        public String color;
        public String mythicId; // Gate D: MythicMobs mob id (rỗng = dùng entity vanilla)
        public String modelId;  // Gate D: BetterModel .bbmodel id
        public double telegraphPercent = 0.12;
        public double telegraphRadius = 5.0;
        public int telegraphIntervalSec = 12;
    }

    public static final class ActiveBoss {
        public String defId;
        public String spawnId;
        public LivingEntity entity;
        public Location spawnLoc;
        /** Max HP ảo (hiển thị), có thể > 1024. */
        public double maxHp;
        /** Trần thuộc tính thật của Minecraft (<= 1024). */
        public double attrMax;
        /** Tỉ lệ damage vào thuộc tính = attrMax / maxHp. */
        public double damageScale = 1.0;
        public int hpFixedAtSec;
        public double lastHp;
        public double hpAtFix;
        public int phase = 1;
        public int secondsAlive;
        public int emptySeconds;
        public int nextTelegraphSec = 12;
        public boolean hpFixed;
        public boolean dead;
        public BossBar bar;
        public String modelId = "";
        public boolean modelAttached = false;
        public final Map<UUID, Double> damage = new LinkedHashMap<>();
        public final Map<UUID, Double> healing = new LinkedHashMap<>();
    }

    private final PhongBossPlugin plugin;
    private final PhongCore core;
    private final Map<String, BossDef> defs = new LinkedHashMap<>();
    private final Map<String, ActiveBoss> active = new ConcurrentHashMap<>();
    private final Map<String, Integer> pityKills = new ConcurrentHashMap<>(); // uuid -> kills since last chan kinh
    /** Gate D: First-Kill lưu bền SQL v10 (boss_id -> [uuid, name, time, spawnId]). */
    private final Map<String, String[]> firstKills = new ConcurrentHashMap<>();
    /** Gate D: Top DPS gần nhất theo boss (lưu SQL v10, dùng cho /boss GUI). */
    private final Map<String, List<String[]>> topDpsHistory = new ConcurrentHashMap<>();
    private final Map<String, String> mythicMobId = new ConcurrentHashMap<>(); // defId -> MythicMobs mob id
    private final NamespacedKey keyBoss = new NamespacedKey("phongboss", "boss_id");
    private BukkitTask ticker;
    private int lastScheduleDay = -1;
    private String lastAlertHourKey = "";
    private int lastAlertMinute = -1;
    private int lastActiveMinute = -1;
    private final Map<String, java.util.Set<UUID>> rewardedCache = new ConcurrentHashMap<>();
    private final SimpleDateFormat clock = new SimpleDateFormat("HH:mm");

    public BossService(PhongBossPlugin plugin, PhongCore core) {
        this.plugin = plugin;
        this.core = core;
    }

    public void loadDefs() {
        defs.clear();
        var sec = plugin.getConfig().getConfigurationSection("bosses");
        if (sec == null) return;
        for (String id : sec.getKeys(false)) {
            BossDef d = new BossDef();
            d.id = id;
            d.display = sec.getString(id + ".display", id);
            d.realm = sec.getString(id + ".realm", "?");
            d.day = sec.getString(id + ".day", "MON");
            d.baseHp = sec.getDouble(id + ".base-hp", 4000);
            d.arena = sec.getString(id + ".arena", "world,0,142,0");
            d.mob = sec.getString(id + ".mob", "ZOMBIE");
            d.color = sec.getString(id + ".color", "RED");
            d.mythicId = sec.getString(id + ".mythic-id", d.id + "_Boss");
            d.modelId = sec.getString(id + ".model-id", vn.aphongvn.phong.api.ItemModelUtil.bossModel(id));
            d.telegraphPercent = sec.getDouble(id + ".telegraph-percent", 0.12);
            d.telegraphRadius = sec.getDouble(id + ".telegraph-radius", 5.0);
            d.telegraphIntervalSec = Math.max(4, sec.getInt(id + ".telegraph-interval-sec", 12));
            defs.put(id, d);
        }
    }

    public Map<String, BossDef> defs() { return defs; }

    public void start() {
        cleanupOrphans();
        loadPity();
        loadPersistentBossStats();
        ticker = Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 20L, 20L);
    }

    /** Nạp lại First-Kill + Top DPS từ SQL (schema v10). */
    private void loadPersistentBossStats() {
        try {
            firstKills.clear();
            firstKills.putAll(core.database().firstKills());
            topDpsHistory.clear();
            topDpsHistory.putAll(core.database().bossTopDps());
        } catch (Throwable ignored) { }
    }

    /** Đánh dấu First-Kill nếu boss chưa từng bị hạ; trả về bản ghi first-kill hoặc null. */
    public String[] recordFirstKillInternal(String bossId, UUID killerUuid, String killerName, String spawnId) {
        if (bossId == null || killerUuid == null) return null;
        if (firstKills.containsKey(bossId)) return null;
        boolean inserted = false;
        try {
            inserted = core.database().recordFirstKill(bossId, killerUuid, killerName, System.currentTimeMillis(), spawnId);
        } catch (Throwable ignored) { }
        if (!inserted) return null;
        String[] rec = new String[]{bossId, killerUuid.toString(), killerName == null ? "?" : killerName,
                String.valueOf(System.currentTimeMillis()), spawnId == null ? "" : spawnId};
        firstKills.put(bossId, rec);
        return rec;
    }

    public Map<String, String[]> firstKills() { return firstKills; }
    public Map<String, List<String[]>> topDpsHistory() { return topDpsHistory; }

    /** Dọn entity boss còn sót sau crash/restart (tag PhongBoss hoặc metadata phong_boss). */
    private void cleanupOrphans() {
        int removed = 0;
        try {
            for (org.bukkit.World w : Bukkit.getWorlds()) {
                for (Entity e : new ArrayList<>(w.getEntities())) {
                    if (!(e instanceof LivingEntity)) continue;
                    boolean orphan = false;
                    try {
                        orphan = e.hasMetadata("phong_boss") || e.getScoreboardTags().contains("PhongBoss");
                    } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongBoss/src/main/java/vn/tntd/boss/BossService.java", ignored); }
                    if (orphan) {
                        try { e.remove(); removed++; } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongBoss/src/main/java/vn/tntd/boss/BossService.java", ignored); }
                    }
                }
            }
        } catch (Throwable t) {
            plugin.getLogger().warning("Dọn boss sót lỗi: " + t);
        }
        if (removed > 0) plugin.getLogger().info("Đã dọn " + removed + " entity boss còn sót từ lần chạy trước.");
    }

    private void loadPity() {
        try {
            String json = core.database().get(new UUID(0L, 0L), "boss_pity");
            if (json != null && json.length() > 2) {
                Map<String, Double> raw = new com.google.gson.Gson().fromJson(json,
                        new com.google.gson.reflect.TypeToken<Map<String, Double>>() {}.getType());
                if (raw != null) for (Map.Entry<String, Double> en : raw.entrySet()) {
                    pityKills.put(en.getKey(), en.getValue().intValue());
                }
            }
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongBoss/src/main/java/vn/tntd/boss/BossService.java", ignored); }
    }

    private void savePity() {
        try {
            core.database().put(new UUID(0L, 0L), "boss_pity", new com.google.gson.Gson().toJson(pityKills));
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongBoss/src/main/java/vn/tntd/boss/BossService.java", ignored); }
    }

    public void stop() {
        if (ticker != null) ticker.cancel();
        for (ActiveBoss ab : new ArrayList<>(active.values())) {
            despawn(ab, "Máy chủ dừng");
        }
        active.clear();
    }

    // ===================== SCHEDULE =====================

    private String dayCode() {
        switch (java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_WEEK)) {
            case java.util.Calendar.MONDAY: return "MON";
            case java.util.Calendar.TUESDAY: return "TUE";
            case java.util.Calendar.WEDNESDAY: return "WED";
            case java.util.Calendar.THURSDAY: return "THU";
            case java.util.Calendar.FRIDAY: return "FRI";
            case java.util.Calendar.SATURDAY: return "SAT";
            default: return "SUN";
        }
    }

    private boolean anyScheduledToday() {
        String today = dayCode();
        for (BossDef d : defs.values()) if (d.day.equals(today)) return true;
        return false;
    }

    private void tick() {
        long now = System.currentTimeMillis();
        java.util.Calendar cal = java.util.Calendar.getInstance();
        int hour = cal.get(java.util.Calendar.HOUR_OF_DAY);
        int min = cal.get(java.util.Calendar.MINUTE);
        int dayOfYear = cal.get(java.util.Calendar.DAY_OF_YEAR);
        int schedHour = plugin.getConfig().getInt("schedule.hour", 20);
        int schedMin = plugin.getConfig().getInt("schedule.minute", 0);
        String today = dayCode();

        // Cảnh báo trước 10/5/1 phút — gộp 1 thông báo/phút, không spam (IDEA-0060..0063)
        for (int warn : plugin.getConfig().getIntegerList("schedule.warnings")) {
            int targetMin = schedHour * 60 + schedMin - warn;
            if (targetMin >= 0 && hour * 60 + min == targetMin) {
                String hourKey = today + "-" + targetMin;
                if (hourKey.equals(lastAlertHourKey)) continue;
                lastAlertHourKey = hourKey;
                List<String> names = new ArrayList<>();
                for (BossDef d : defs.values()) if (d.day.equals(today)) names.add(d.display + " (" + d.realm + ")");
                if (!names.isEmpty()) core.broadcast("§eBoss §f" + String.join(", ", names) + "§e xuất hiện sau §f" + warn + " phút!");
            }
        }
        // Đến giờ spawn
        if (hour == schedHour && min == schedMin && lastScheduleDay != dayOfYear) {
            lastScheduleDay = dayOfYear;
            for (BossDef d : defs.values()) {
                if (d.day.equals(today)) spawn(d.id, true);
            }
        }

        // Cập nhật boss đang sống
        int fixSec = plugin.getConfig().getInt("schedule.hp-fix-seconds", 60);
        int despawnSec = plugin.getConfig().getInt("schedule.despawn-minutes", 20) * 60;
        int emptyReset = plugin.getConfig().getInt("schedule.empty-reset-seconds", 60);
        double arenaRadius = plugin.getConfig().getDouble("combat.arena-radius", 40);
        // Gate E: sau lịch 20:00, mỗi phút cảnh báo boss đang spawn / chưa người tới (/warp dungeon)
        int minuteKey = cal.get(java.util.Calendar.DAY_OF_YEAR) * 24 * 60 + hour * 60 + min;
        if (minuteKey != lastAlertMinute && hour == schedHour && min > schedMin && active.isEmpty()) {
            boolean anyScheduledToday = false;
            for (BossDef d : defs.values()) if (d.day.equals(today)) { anyScheduledToday = true; break; }
            if (anyScheduledToday && min - schedMin <= 30) {
                lastAlertMinute = minuteKey;
                core.broadcast("§8[§6ᴛɴᴛᴅ§8] §eʙᴏss hôm nay đã sẵn sàng tại đấu trường — dùng §b/dichchuyen bicanh §ehoặc §b/boss §eđể tới ngay!");
            }
        }
        for (ActiveBoss ab : new ArrayList<>(active.values())) {
            if (ab.dead || ab.entity == null || ab.entity.isDead()) {
                finishDeath(ab);
                continue;
            }
            ab.secondsAlive++;
            if (!ab.hpFixed && ab.secondsAlive >= fixSec) {
                fixHp(ab);
            }
            // Leash arena
            if (ab.spawnLoc != null && ab.entity.getWorld() != null
                    && ab.entity.getLocation().distance(ab.spawnLoc) > arenaRadius) {
                ab.entity.teleport(ab.spawnLoc);
                core.broadcast("§c" + displayOf(ab.defId) + " bị kéo về đấu trường!");
            }
            // Reset nếu không còn người chơi gần
            boolean any = false;
            if (ab.spawnLoc != null && ab.spawnLoc.getWorld() != null) {
                for (Player p : ab.spawnLoc.getWorld().getPlayers()) {
                    if (p.getLocation().distance(ab.spawnLoc) <= arenaRadius) { any = true; break; }
                }
            }
            if (!any) {
                ab.emptySeconds++;
                if (ab.emptySeconds >= emptyReset) {
                    despawn(ab, "Không còn người chơi — reset");
                    continue;
                }
            } else {
                ab.emptySeconds = 0;
            }
            if (ab.secondsAlive >= despawnSec) {
                despawn(ab, "Hết thời gian");
                continue;
            }
            // Gate E: cứ mỗi 60 giây nhắc boss đang hoạt động (riêng từng boss theo cấp độ)
        int activeMin = cal.get(java.util.Calendar.MINUTE);
        if (activeMin != lastActiveMinute) {
            lastActiveMinute = activeMin;
            for (ActiveBoss alertAb : active.values()) {
                if (alertAb == null || alertAb.dead) continue;
                BossDef d = defs.get(alertAb.defId);
                String nm = BossGui.bossDisplayName(alertAb.defId, d);
                String place = d == null || d.arena == null ? "đấu trường" : d.arena;
                if (alertAb.secondsAlive % 60 < 5) {
                    core.broadcast("§8[§6ᴛɴᴛᴅ§8] §e" + nm + " §fđang xuất hiện tại §e" + place + " §f— dùng §b/dichchuyen bicanh §fhoặc mở §e/boss§f!");
                }
            }
        }
            // Bổ sung hiệu ứng hạt đặc trưng cho từng boss (mạnh dần theo bậc)
            String bossKey = ab.defId == null ? "" : ab.defId.toLowerCase();
            try {
                if (ab.entity.getWorld() != null && ab.secondsAlive % 4 == 0) {
                    Location bl = ab.entity.getLocation().add(0, 1.0, 0);
                    if (bossKey.contains("honthe")) {
                        ab.entity.getWorld().spawnParticle(org.bukkit.Particle.FLAME, bl, 4, 0.6, 0.4, 0.6, 0.02);
                        ab.entity.getWorld().spawnParticle(org.bukkit.Particle.LAVA, bl, 2, 0.4, 0.3, 0.4);
                    } else if (bossKey.contains("dalong")) {
                        ab.entity.getWorld().spawnParticle(org.bukkit.Particle.WATER_BUBBLE, bl, 4, 0.6, 0.4, 0.6, 0.02);
                        ab.entity.getWorld().spawnParticle(org.bukkit.Particle.WATER_SPLASH, bl, 3, 0.4, 0.2, 0.4);
                    } else if (bossKey.contains("hacbach")) {
                        ab.entity.getWorld().spawnParticle(org.bukkit.Particle.SOUL, bl, 4, 0.5, 0.4, 0.5, 0.02);
                    } else if (bossKey.contains("culinh")) {
                        ab.entity.getWorld().spawnParticle(org.bukkit.Particle.CRIT, bl, 4, 0.6, 0.4, 0.6, 0.02);
                        ab.entity.getWorld().spawnParticle(org.bukkit.Particle.END_ROD, bl, 2, 0.4, 0.3, 0.4, 0.01);
                    } else if (bossKey.contains("daibang")) {
                        ab.entity.getWorld().spawnParticle(org.bukkit.Particle.CLOUD, bl, 4, 0.5, 0.3, 0.5, 0.02);
                        ab.entity.getWorld().spawnParticle(org.bukkit.Particle.CRIT, bl, 3, 0.4, 0.3, 0.4, 0.01);
                    }
                }
            } catch (Throwable ignored) { }
            // Pha 70%/35% — tính theo HP ảo
            double max = ab.maxHp;
            double virtualHp = virtualHpOf(ab);
            double pct = max <= 0 ? 0 : (virtualHp / max) * 100.0;
            int newPhase = BossMath.phaseOf(pct);
            if (newPhase > ab.phase) {
                ab.phase = newPhase;
                onPhaseChange(ab, newPhase);
            }
            // Gate D: đòn nặng có telegraph mặt đất định kỳ (0.6–1.5s cảnh báo thật rồi mới gây damage)
            BossDef def = defs.get(ab.defId);
            int interval = def == null ? 12 : Math.max(4, def.telegraphIntervalSec);
            if (ab.secondsAlive >= ab.nextTelegraphSec && any) {
                ab.nextTelegraphSec = ab.secondsAlive + interval;
                triggerGroundTelegraph(ab, def);
            }
            // Gắn model 3D BetterModel (nếu có) — thử lại đến khi thành công hoặc boss chết
            if (!ab.modelAttached && ab.modelId != null && !ab.modelId.isEmpty() && ab.secondsAlive >= 1) {
                ab.modelAttached = tryAttachBetterModel(ab.entity, ab.modelId);
            }
            updateBar(ab);
        }
    }

    /** Spawn qua MythicMobs BukkitAPIHelper (reflection, an toàn nếu chưa cài MythicMobs). */
    private Entity spawnMythicMob(String mythicId, Location loc) {
        try {
            Class<?> mb = Class.forName("io.lumine.mythic.bukkit.MythicBukkit");
            Object inst = mb.getMethod("inst").invoke(null);
            Object helper = mb.getMethod("getAPIHelper").invoke(inst);
            Object ent = helper.getClass().getMethod("spawnMythicMob", String.class, Location.class).invoke(helper, mythicId, loc);
            return ent instanceof Entity e ? e : null;
        } catch (Throwable t) {
            return null;
        }
    }

    /** Gắn model 3D BetterModel vào entity boss (reflection) — trả true nếu đã tạo tracker. */
    private boolean tryAttachBetterModel(Entity entity, String modelId) {
        if (entity == null || modelId == null || modelId.isEmpty()) return false;
        if (Bukkit.getPluginManager().getPlugin("BetterModel") == null) return false;
        try {
            Class<?> bmCls = Class.forName("kr.toxicity.model.api.BetterModel");
            Object renderer = bmCls.getMethod("modelOrNull", String.class).invoke(null, modelId);
            if (renderer == null) {
                plugin.getLogger().warning("BetterModel không có model id '" + modelId + "' — kiểm tra plugins/BetterModel/models/" + modelId + ".bbmodel");
                return false;
            }
            Object platformEntity = Class.forName("kr.toxicity.model.api.bukkit.platform.BukkitAdapter")
                    .getMethod("adapt", Class.forName("org.bukkit.entity.Entity")).invoke(null, entity);
            if (platformEntity == null) return false;
            Class<?> beCls = Class.forName("kr.toxicity.model.api.entity.BaseEntity");
            Object baseEntity = beCls.getMethod("of", Class.forName("kr.toxicity.model.api.platform.PlatformEntity"))
                    .invoke(null, platformEntity);
            if (baseEntity == null) return false;
            // getOrCreate trả về tracker đã gắn vào entity (không tạo entity mới)
            Object tracker = renderer.getClass().getMethod("getOrCreate", beCls).invoke(renderer, baseEntity);
            return tracker != null;
        } catch (Throwable t) {
            plugin.getLogger().warning("Không gắn được BetterModel '" + modelId + "': " + t);
            return false;
        }
    }

    /** Đòn nặng telegraph thật: cảnh báo mặt đất 0.8–1.5s (hạt đỏ + âm thanh + title), sau đó gây damage vùng đỏ. */
    private void triggerGroundTelegraph(ActiveBoss ab, BossDef def) {
        if (ab == null || ab.entity == null || ab.dead || ab.entity.isDead()) return;
        double warnSec = Math.max(0.8, plugin.getConfig().getDouble("combat.ground-warning-seconds", 1.5));
        int warnTicks = (int) Math.round(warnSec * 20.0);
        double radius = BossMath.telegraphRadius(ab.phase, def == null ? 5.0 : def.telegraphRadius);
        double pct = (def == null ? 0.12 : def.telegraphPercent) * (ab.phase == 3 ? 1.35 : ab.phase == 2 ? 1.15 : 1.0);
        Location center = ab.entity.getLocation().clone();
        // Cảnh báo liên tục mỗi 3 tick (vòng đỏ bán kính vùng nổ + âm cảnh báo)
        int steps = Math.max(2, warnTicks / 3);
        for (int s = 0; s < steps; s++) {
            final int step = s;
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (ab.dead || ab.entity == null || ab.entity.isDead()) return;
                Location c = center.clone();
                for (Player p : c.getWorld().getPlayers()) {
                    if (p.getLocation().distance(c) > 36) continue;
                    try { core.adapter().sendTitle(p, "§c⚠ " + displayOf(ab.defId) + " — " + String.format(java.util.Locale.ROOT, "%.1fs", warnSec),
                            "§7Tránh vùng đỏ bán kính " + (int) radius + "m!", 0, 8, 4); } catch (Throwable ignored) { }
                    for (int i = 0; i < 24; i++) {
                        double a = Math.PI * 2 * i / 24 + step * 0.1;
                        Location pt = c.clone().add(Math.cos(a) * radius, 0.15, Math.sin(a) * radius);
                        core.adapter().spawnParticle(p, pt, "FLAME", 1, 0, 0, 0, 0);
                        if (i % 3 == 0) core.adapter().spawnParticle(p, pt.clone().add(0, 0.4, 0), "DUST", 1, 0, 0, 0, 0);
                    }
                    double r2 = radius * radius * 0.09;
                    for (int i = 0; i < 6; i++) {
                        double a = Math.PI * 2 * i / 6;
                        core.adapter().spawnParticle(p, c.clone().add(Math.cos(a) * radius * 0.5, 0.2, Math.sin(a) * radius * 0.5), "CRIT", 1, 0, 0, 0, 0);
                    }
                }
                if (step == 0) {
                    playForNearby(c, "ENTITY_WITHER_SPAWN", 0.7f, 0.8f);
                    playForNearby(c, "BLOCK_BELL_USE", 0.9f, 0.7f);
                }
            }, s * 3L);
        }
        // Nổ sau warnTicks: gây damage đúng cho người chơi còn đứng trong vùng đỏ (0 damage cho người ngoài)
        final double finalRadius = radius;
        final double finalPct = pct;
        final double maxCap = 0.35;
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (ab.dead || ab.entity == null || ab.entity.isDead()) return;
            Location c = center.clone();
            for (Player p : c.getWorld().getPlayers()) {
                if (p.isDead() || p.getGameMode() == org.bukkit.GameMode.SPECTATOR) continue;
                double d2 = p.getLocation().distanceSquared(c);
                if (d2 > finalRadius * finalRadius) continue;
                double dmg = BossMath.telegraphDamage(Compat.maxHealth(p), finalPct, maxCap);
                if (!Double.isFinite(dmg) || dmg <= 0) continue;
                p.damage(dmg, ab.entity);
                try { core.adapter().spawnParticle(p, p.getLocation().add(0, 1, 0), "FLAME", 8, 0.3, 0.3, 0.3, 0.02); } catch (Throwable ignored) { }
            }
            for (Player p : c.getWorld().getPlayers()) {
                if (p.getLocation().distance(c) > 32) continue;
                try { core.adapter().spawnParticle(p, c.clone().add(0, 0.3, 0), "EXPLOSION", 1, 0, 0, 0, 0); } catch (Throwable ignored) { }
            }
            playForNearby(c, "ENTITY_GENERIC_EXPLODE", 0.9f, 1.0f);
        }, warnTicks + 1L);
    }

    private void playForNearby(Location c, String sound, float volume, float pitch) {
        if (c == null || c.getWorld() == null) return;
        try {
            for (Player p : c.getWorld().getPlayers()) {
                if (p.getLocation().distanceSquared(c) <= 40 * 40) core.adapter().playSound(p, sound, volume, pitch);
            }
        } catch (Throwable ignored) { }
    }

    private String displayOf(String defId) {
        BossDef d = defs.get(defId);
        return d == null ? defId : d.display;
    }

    // ===================== SPAWN / DESPAWN =====================

    public String spawn(String id, boolean scheduled) {
        BossDef d = defs.get(id);
        if (d == null) return "Không có boss id: " + id;
        if (active.containsKey(id)) return "Boss " + d.display + " đang sống.";
        Location loc = parseLoc(d.arena);
        if (loc == null || loc.getWorld() == null) return "Không tìm thấy world cho arena của " + d.display;
        // Bỏ qua cao độ cấu hình nếu nằm giữa không trung (chưa build arena — PhongWorld sẽ dựng)
        try {
            if (loc.getWorld().isChunkLoaded(loc.getBlockX() >> 4, loc.getBlockZ() >> 4)) {
                int highest = loc.getWorld().getHighestBlockYAt(loc);
                if (loc.getBlock().isEmpty() && loc.getY() > highest + 1) {
                    loc = loc.clone();
                    loc.setY(highest + 1);
                }
            }
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongBoss/src/main/java/vn/tntd/boss/BossService.java", ignored); }
        Entity spawned = null;
        // Gate D: ưu tiên spawn qua MythicMobs (nếu có mob id) để chạy kỹ năng/Model Mechanic
        if (d.mythicId != null && !d.mythicId.isEmpty() && Bukkit.getPluginManager().getPlugin("MythicMobs") != null) {
            try {
                spawned = spawnMythicMob(d.mythicId, loc);
                if (spawned != null) plugin.getLogger().info("Đã spawn boss qua MythicMobs: " + d.mythicId);
            } catch (Throwable ignored) { }
        }
        if (spawned == null) {
            EntityType type;
            try { type = EntityType.valueOf(d.mob); } catch (Throwable t) { type = EntityType.ZOMBIE; }
            spawned = loc.getWorld().spawnEntity(loc, type);
            plugin.getLogger().info("Đã spawn boss kiểu vanilla (fallback): " + d.id);
        }
        if (!(spawned instanceof LivingEntity le)) { spawned.remove(); return "Không tạo được boss."; }
        le.setMetadata("phong_boss", new FixedMetadataValue(plugin, d.id));
        le.getScoreboardTags().add("PhongBoss");
        double attrMax = Math.min(1000.0, d.baseHp);
        setBossMaxHp(le, attrMax);
        try { le.setHealth(attrMax); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongBoss/src/main/java/vn/tntd/boss/BossService.java", ignored); }
        try { le.setCustomName("§c" + d.display); le.setCustomNameVisible(true); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongBoss/src/main/java/vn/tntd/boss/BossService.java", ignored); }
        ActiveBoss ab = new ActiveBoss();
        ab.defId = id;
        ab.spawnId = UUID.randomUUID().toString();
        ab.entity = le;
        ab.spawnLoc = loc.clone();
        ab.maxHp = d.baseHp;
        ab.attrMax = attrMax;
        ab.damageScale = d.baseHp <= 0 ? 1.0 : attrMax / d.baseHp;
        ab.hpFixedAtSec = plugin.getConfig().getInt("schedule.hp-fix-seconds", 60);
        ab.lastHp = d.baseHp;
        ab.modelId = d.modelId == null ? "" : d.modelId;
        ab.nextTelegraphSec = Math.max(4, d.telegraphIntervalSec);
        ab.modelAttached = tryAttachBetterModel(le, ab.modelId);
        BossBar bar = Bukkit.createBossBar("§c" + d.display + " §7- " + d.realm, safeColor(d.color), BarStyle.SOLID);
        ab.bar = bar;
        for (Player p : loc.getWorld().getPlayers()) {
            if (p.getLocation().distance(loc) <= 80) bar.addPlayer(p);
        }
        active.put(id, ab);
        core.broadcast("§6⚔ BOSS ⚔ §e" + d.display + " §7đã xuất hiện tại §f" + d.realm + " §7(HP " + (int) d.baseHp + ")!");
        return "Đã spawn " + d.display + " tại " + d.realm;
    }

    /** Cố định hệ số HP ở giây thứ 60 theo số người chơi THAM CHIẾN CHỦ ĐỘNG (có damage — loại AFK, IDEA-0192). */
    private void fixHp(ActiveBoss ab) {
        int players = 0;
        if (ab.spawnLoc != null && ab.spawnLoc.getWorld() != null) {
            for (Player p : ab.spawnLoc.getWorld().getPlayers()) {
                if (p.getLocation().distance(ab.spawnLoc) <= 80) players++;
            }
        }
        int active = ab.damage.isEmpty() ? players : ab.damage.size();
        BossDef d = defs.get(ab.defId);
        double base = d == null ? ab.maxHp : d.baseHp;
        double scaled = BossMath.scaledHp(base, Math.max(1, active));
        // Giữ nguyên tỉ lệ HP hiện tại (theo HP ảo)
        double ratio = BossMath.hpRatioAfterFix(virtualHpOf(ab), ab.maxHp, scaled);
        double newAttrMax = Math.min(BossMath.attrCap(), scaled);
        setBossMaxHp(ab.entity, newAttrMax);
        double newHealth = Math.max(1.0, newAttrMax * ratio);
        try { ab.entity.setHealth(Math.min(newHealth, newAttrMax)); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongBoss/src/main/java/vn/tntd/boss/BossService.java", ignored); }
        ab.maxHp = scaled;
        ab.attrMax = newAttrMax;
        ab.damageScale = BossMath.damageScale(scaled, newAttrMax);
        ab.hpFixed = true;
        core.broadcast("§7Boss §f" + displayOf(ab.defId) + "§7 chốt máu theo §f" + active + " §7người tham chiến: §f" + (int) scaled + " HP");
    }

    /** HP ảo hiện tại = health thuộc tính * (maxHp / attrMax). */
    private double virtualHpOf(ActiveBoss ab) {
        if (ab.entity == null) return 0;
        double scale = ab.attrMax <= 0 ? 1.0 : ab.maxHp / ab.attrMax;
        return ab.entity.getHealth() * scale;
    }

    private void despawn(ActiveBoss ab, String reason) {
        if (ab.dead) return;
        ab.dead = true;
        active.remove(ab.defId);
        rewardedCache.remove(ab.spawnId);
        if (ab.bar != null) { ab.bar.removeAll(); }
        if (ab.entity != null) {
            try { ab.entity.remove(); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongBoss/src/main/java/vn/tntd/boss/BossService.java", ignored); }
        }
        core.broadcast("§7Boss §f" + displayOf(ab.defId) + "§7 biến mất (" + reason + ").");
    }

    private void onPhaseChange(ActiveBoss ab, int phase) {
        String msg = phase == 2 ? "§ePHA 2 §f— " + displayOf(ab.defId) + " nổi giận!"
                : "§cPHA 3 §f— " + displayOf(ab.defId) + " cuồng nộ!";
        core.broadcast(msg);
        if (ab.bar != null) ab.bar.setProgress(Math.max(0, Math.min(1, ab.entity.getHealth() / maxHpOf(ab))));
        // Cảnh báo mặt đất >= 1.5 s trước đòn mạnh
        double warnSec = plugin.getConfig().getDouble("combat.ground-warning-seconds", 1.5);
        Location center = ab.spawnLoc == null ? ab.entity.getLocation() : ab.spawnLoc;
        for (Player p : center.getWorld().getPlayers()) {
            if (p.getLocation().distance(center) <= 40) {
                core.adapter().sendTitle(p, msg, "§7Tránh vùng đỏ!", 5, 30, 10);
            }
        }
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (ab.dead || ab.entity == null || ab.entity.isDead()) return;
            // Vòng cảnh báo hạt mặt đất (không lửa, không đổi block)
            for (Player p : center.getWorld().getPlayers()) {
                if (p.getLocation().distance(center) <= 32) {
                    for (int i = 0; i < 24; i++) {
                        double a = Math.PI * 2 * i / 24;
                        Location pt = center.clone().add(Math.cos(a) * 6, 0.2, Math.sin(a) * 6);
                        core.adapter().spawnParticle(p, pt, "FLAME", 1, 0, 0, 0, 0);
                    }
                }
            }
        }, (long) (warnSec * 20L));
    }

    private double maxHpOf(ActiveBoss ab) {
        if (ab.maxHp > 0) return ab.maxHp;
        return Compat.maxHealth(ab.entity);
    }

    // ===================== DAMAGE / HEAL TRACKING =====================

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDamageScale(EntityDamageEvent e) {
        ActiveBoss ab = findActive(e.getEntity());
        if (ab == null) return;
        // Boss không chết vì rơi/ngạt khi chưa có đấu trường được dựng
        if (e.getCause() == EntityDamageEvent.DamageCause.FALL
                || e.getCause() == EntityDamageEvent.DamageCause.SUFFOCATION
                || e.getCause() == EntityDamageEvent.DamageCause.VOID) {
            e.setCancelled(true);
            return;
        }
        if (ab.damageScale >= 1.0) return;
        // Boss HP ảo > 1024: giảm damage vào thuộc tính theo tỉ lệ để tổng damage cần đúng bằng HP ảo
        e.setDamage(e.getDamage() * ab.damageScale);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent e) {
        ActiveBoss ab = findActive(e.getEntity());
        if (ab == null) return;
        Player attacker = resolvePlayer(e.getDamager());
        if (attacker != null) {
            double scale = ab.attrMax <= 0 ? 1.0 : ab.maxHp / ab.attrMax;
            ab.damage.merge(attacker.getUniqueId(), e.getFinalDamage() * scale, Double::sum);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onHeal(EntityRegainHealthEvent e) {
        if (!(e.getEntity() instanceof LivingEntity le)) return;
        ActiveBoss ab = findActive(le);
        if (ab == null) return;
        // Chỉ tính heal khi người chơi gây ra (không tính regen tự nhiên của boss — tránh phá DPS, IDEA-0061)
        if (e.getRegainReason() != EntityRegainHealthEvent.RegainReason.SATIATED
                && e.getRegainReason() != EntityRegainHealthEvent.RegainReason.CUSTOM) return;
        // Không cộng heal thành damage DPS: ghi riêng để tránh lệch bảng sát thương
        if (!ab.damage.isEmpty()) {
            UUID top = null; double best = -1;
            for (Map.Entry<UUID, Double> en : ab.damage.entrySet()) {
                if (en.getValue() > best) { best = en.getValue(); top = en.getKey(); }
            }
            if (top != null) ab.healing.merge(top, e.getAmount(), Double::sum);
        }
    }

    @EventHandler
    public void onDeath(EntityDeathEvent e) {
        ActiveBoss ab = findActive(e.getEntity());
        if (ab == null) return;
        // Không rơi đồ vanilla từ boss
        e.getDrops().clear();
        finishDeath(ab);
    }

    private ActiveBoss findActive(Entity e) {
        if (e == null || !e.hasMetadata("phong_boss")) return null;
        try {
            String id = e.getMetadata("phong_boss").get(0).asString();
            ActiveBoss ab = active.get(id);
            if (ab != null && ab.entity != null && ab.entity.getUniqueId().equals(e.getUniqueId())) return ab;
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongBoss/src/main/java/vn/tntd/boss/BossService.java", ignored); }
        return null;
    }

    private static Player resolvePlayer(Entity e) {
        if (e instanceof Player p) return p;
        if (e instanceof org.bukkit.entity.Projectile pr && pr.getShooter() instanceof Player p) return p;
        return null;
    }

    // ===================== REWARDS =====================

    private void finishDeath(ActiveBoss ab) {
        if (ab.dead) return;
        ab.dead = true;
        active.remove(ab.defId);
        if (ab.bar != null) ab.bar.removeAll();

        // Bảng tổng đóng góp (sát thương + chữa lành)
        Map<UUID, Double> total = new LinkedHashMap<>();
        for (Map.Entry<UUID, Double> en : ab.damage.entrySet()) total.merge(en.getKey(), en.getValue(), Double::sum);
        for (Map.Entry<UUID, Double> en : ab.healing.entrySet()) total.merge(en.getKey(), en.getValue(), Double::sum);
        double sum = 0;
        for (double v : total.values()) sum += Math.max(0, v);
        double minShare = plugin.getConfig().getDouble("rewards.min-damage-share", 0.05);

        // Top 5 damage in chat + lưu Top DPS + First-Kill SQL bền vững (Gate D)
        List<Map.Entry<UUID, Double>> sorted = new ArrayList<>(ab.damage.entrySet());
        sorted.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
        try {
            List<String[]> rows = new ArrayList<>();
            for (Map.Entry<UUID, Double> en : sorted) {
                String nm = Bukkit.getOfflinePlayer(en.getKey()).getName();
                rows.add(new String[]{en.getKey().toString(), nm == null ? "?" : nm,
                        String.valueOf(en.getValue() == null ? 0.0 : en.getValue())});
            }
            topDpsHistory.put(ab.defId, rows);
            core.database().saveBossTopDps(ab.defId, ab.spawnId, rows, System.currentTimeMillis());
        } catch (Throwable ignored) { }
        if (!sorted.isEmpty()) {
            UUID topUuid = sorted.get(0).getKey();
            String topName = Bukkit.getOfflinePlayer(topUuid).getName();
            String[] fk = recordFirstKillInternal(ab.defId, topUuid, topName == null ? topUuid.toString().substring(0, 8) : topName, ab.spawnId);
            if (fk != null) {
                core.broadcast("§6✦ FIRST-KILL ✦ §f" + (topName == null ? "?" : topName) + " §7lần đầu hạ §c" + displayOf(ab.defId) + "§7!");
            }
        }
        core.broadcast("§6✦ TOP 5 SÁT THƯƠNG — " + displayOf(ab.defId) + " ✦");
        int rank = 1;
        for (Map.Entry<UUID, Double> en : sorted) {
            if (rank > 5) break;
            String name = Bukkit.getOfflinePlayer(en.getKey()).getName();
            core.broadcast("§7#" + rank + " §f" + (name == null ? en.getKey().toString().substring(0, 8) : name)
                    + " §7— §c" + String.format(java.util.Locale.ROOT, "%.1f", en.getValue()));
            rank++;
        }

        // Chia thưởng: mỗi người >= 5% (tổng sát thương + chữa lành)
        int xpPool = plugin.getConfig().getInt("rewards.xp-pool", 100);
        int moneyMin = plugin.getConfig().getInt("rewards.money-min", 2000);
        int moneyMax = plugin.getConfig().getInt("rewards.money-max", 5000);
        int totalMoneyPool = moneyMin + (int) (Math.random() * Math.max(1, moneyMax - moneyMin + 1));
        int yeuMin = plugin.getConfig().getInt("rewards.yeu-dan-min", 1);
        int yeuMax = plugin.getConfig().getInt("rewards.yeu-dan-max", 2);
        double ckChance = plugin.getConfig().getDouble("rewards.chan-kinh-chance", 0.05);
        int ckPity = plugin.getConfig().getInt("rewards.chan-kinh-pity", 20);

        if (sum <= 0) {
            core.broadcast("§7Không có ai đủ đóng góp để nhận thưởng boss.");
            return;
        }
        int rewarded = 0;
        for (Map.Entry<UUID, Double> en : total.entrySet()) {
            UUID uuid = en.getKey();
            double share = Math.max(0, en.getValue()) / sum;
            if (!BossMath.eligible(share, minShare)) continue;
            if (hasRewarded(ab.defId, ab.spawnId, uuid)) continue;
            if (markRewarded(ab.defId, ab.spawnId, uuid)) {
                rewarded++;
                int xp = BossMath.xpShare(xpPool, share, 1);
                int money = BossMath.moneyShare(totalMoneyPool, share);
                int yeu = yeuMin + (int) (Math.random() * Math.max(1, yeuMax - yeuMin + 1));
                int pity = pityKills.getOrDefault(uuid.toString(), 0);
                boolean gotCk = BossMath.rollChanKinh(Math.random(), pity, (int) (ckChance * 100), ckPity);
                pityKills.put(uuid.toString(), gotCk ? 0 : pity + 1);
                savePity();

                Player online = Bukkit.getPlayer(uuid);
                if (online != null && online.isOnline()) {
                    // XP qua PhongRpg (PhongXpGainEvent)
                    try {
                        var rpg = Bukkit.getPluginManager().getPlugin("PhongRpg");
                        if (rpg != null) rpg.getClass().getMethod("awardExternalXp", Player.class, int.class, String.class)
                                .invoke(rpg, online, xp, "boss_" + ab.defId);
                    } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongBoss/src/main/java/vn/tntd/boss/BossService.java", ignored); }
                    if (money > 0 && core.economy() != null) {
                        core.economy().deposit(uuid, money, "boss_reward_" + ab.defId);
                    }
                    online.sendMessage(TextStyle.plainStyle(vn.aphongvn.phong.api.TextStyle.legacy("§6[TNTD] ✦ Thưởng boss: §f+" + xp
                            + " XP, §e+" + money + " Linh Thạch§f, §6" + yeu + " Yêu Đan"
                            + (gotCk ? ", §dChân Kinh Tàn Phiến!" : ""))));
                    plugin.giveBossLoot(online, yeu, gotCk);
                } else {
                    // Offline: gửi qua hộp thư PhongEconomy
                    if (money > 0 && core.economy() != null) {
                        core.economy().deposit(uuid, money, "boss_reward_offline_" + ab.defId);
                    }
                    plugin.mailLoot(uuid, yeu, gotCk, "Thưởng boss " + displayOf(ab.defId));
                }
            }
        }
        core.broadcast("§7Đã chia thưởng boss §f" + displayOf(ab.defId) + "§7 cho §f" + rewarded + " §7người chơi.");
        // Ghi nhận faucet boss vào thống kê PhongEconomy (nếu có) — không cộng tiền lần 2
        try {
            var ecoPlugin = Bukkit.getPluginManager().getPlugin("PhongEconomy");
            if (ecoPlugin != null) {
                Object f = ecoPlugin.getClass().getMethod("faucet").invoke(ecoPlugin);
                f.getClass().getMethod("recordBossPool", int.class).invoke(f, rewarded > 0 ? totalMoneyPool : 0);
            }
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongBoss/src/main/java/vn/tntd/boss/BossService.java", ignored); }
    }

    // ===================== PERSISTENT REWARD LEDGER =====================

    private String rewardedKey(String bossId, String spawnId, UUID uuid) {
        return "b_" + bossId + "|" + spawnId + "|" + uuid;
    }

    /** Kiểm tra đã thưởng chưa: lưu JSON trong module_data "boss_rewards" cho từng người chơi. */
    private boolean hasRewarded(String bossId, String spawnId, UUID uuid) {
        java.util.Set<UUID> set = rewardedCache.computeIfAbsent(spawnId, k -> ConcurrentHashMap.newKeySet());
        if (set.contains(uuid)) return true;
        String json = core.database().get(uuid, "boss_rewards");
        if (json == null) return false;
        return json.contains(rewardedKey(bossId, spawnId, uuid));
    }

    private boolean markRewarded(String bossId, String spawnId, UUID uuid) {
        // Đồng bộ trong bộ nhớ để chống đúp trong cùng tick và dọn bộ nhớ sau khi spawn kết thúc
        java.util.Set<UUID> set = rewardedCache.computeIfAbsent(spawnId, k -> ConcurrentHashMap.newKeySet());
        if (!set.add(uuid)) return false;
        String json = core.database().get(uuid, "boss_rewards");
        String key = rewardedKey(bossId, spawnId, uuid);
        if (json == null || json.isEmpty()) json = "[]";
        if (json.contains(key)) { set.remove(uuid); return false; }
        String newJson = json.endsWith("]") ? json.substring(0, json.length() - 1) + (json.equals("[]") ? "" : ",")
                + "\"" + key + "\"]" : "[\"" + key + "\"]";
        core.database().putAndFlush(uuid, "boss_rewards", newJson);
        return true;
    }

    // ===================== BOSS BAR =====================

    private void updateBar(ActiveBoss ab) {
        if (ab.bar == null || ab.entity == null) return;
        double max = ab.maxHp;
        double vhp = virtualHpOf(ab);
        double progress = max <= 0 ? 0 : Math.max(0, Math.min(1, vhp / max));
        ab.bar.setProgress(progress);
        ab.bar.setTitle("§c" + displayOf(ab.defId) + " §7- §f" + (int) vhp + "/" + (int) max + " HP §7(Pha " + ab.phase + ")");
        if (ab.spawnLoc != null && ab.spawnLoc.getWorld() != null) {
            for (Player p : ab.spawnLoc.getWorld().getPlayers()) {
                if (p.getLocation().distance(ab.spawnLoc) <= 80) {
                    if (!ab.bar.getPlayers().contains(p)) ab.bar.addPlayer(p);
                } else {
                    ab.bar.removePlayer(p);
                }
            }
        }
    }

    public ActiveBoss activeOf(String id) { return active.get(id); }
    public List<ActiveBoss> activeList() { return new ArrayList<>(active.values()); }

    // ===================== HELPERS =====================

    private static void setBossMaxHp(LivingEntity e, double hp) {
        try {
            AttributeInstance inst = Compat.healthAttribute(e);
            if (inst != null) inst.setBaseValue(hp);
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongBoss/src/main/java/vn/tntd/boss/BossService.java", ignored); }
    }

    private static BarColor safeColor(String c) {
        try { return BarColor.valueOf(c.toUpperCase()); } catch (Throwable t) { return BarColor.RED; }
    }

    private static Location parseLoc(String s) {
        try {
            String[] p = s.split(",");
            if (p.length < 4) return null;
            org.bukkit.World w = Bukkit.getWorld(p[0]);
            if (w == null) return null;
            return new Location(w, Double.parseDouble(p[1]), Double.parseDouble(p[2]), Double.parseDouble(p[3]));
        } catch (Throwable t) {
            return null;
        }
    }

    /** Tóm tắt lịch boss cho /boss. */
    public List<String> scheduleLines() {
        List<String> out = new ArrayList<>();
        String[] days = {"MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN"};
        String[] vn = {"Thứ 2", "Thứ 3", "Thứ 4", "Thứ 5", "Thứ 6", "Thứ 7", "Chủ Nhật"};
        String time = String.format("%02d:%02d", plugin.getConfig().getInt("schedule.hour", 20),
                plugin.getConfig().getInt("schedule.minute", 0));
        for (int i = 0; i < days.length; i++) {
            List<String> names = new ArrayList<>();
            for (BossDef d : defs.values()) if (d.day.equals(days[i])) names.add(d.display + " (" + d.realm + ")");
            if (!names.isEmpty()) out.add("§e" + vn[i] + " §7" + time + " §f" + String.join(", ", names));
        }
        return out;
    }
}
