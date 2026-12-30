package vn.tntd.rpg;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * XpEngine 2.0 — nguồn XP + chống farm + PvP rank gate + kiểm tra vùng an toàn AuthMe/WorldGuard.
 */
public final class XpEngine implements Listener {

    private final PhongRpgPlugin plugin;
    private final RpgService rpg;

    // Bảng sát thương gần nhất theo entity để tính tỉ lệ đóng góp
    private final Map<UUID, Map<UUID, Double>> damageByEntity = new ConcurrentHashMap<>();
    // Theo dõi giết quái theo chunk: key "world:x:z" -> danh sách mốc thời gian
    private final Map<String, ArrayList<Long>> chunkKillTimes = new ConcurrentHashMap<>();
    // Theo dõi vận động: mẫu trước (x, z, yaw, pitch, time)
    private final Map<UUID, ActivitySample> activity = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastActivityTime = new ConcurrentHashMap<>();
    // Lần cuối đứng trên mặt đất để phát hiện nước đẩy
    private BukkitTask activityTask;
    private BukkitTask cleanupTask;

    private static final class ActivitySample {
        double x, z;
        float yaw, pitch;
        long time;
    }

    public XpEngine(PhongRpgPlugin plugin, RpgService rpg) {
        this.plugin = plugin;
        this.rpg = rpg;
    }

    public void start() {
        int intervalSec = Math.max(5, plugin.getConfig().getInt("xp.activity-interval-seconds", 30));
        long period = intervalSec * 20L;
        activityTask = Bukkit.getScheduler().runTaskTimer(plugin, this::tickActivity, period, period);
        cleanupTask = Bukkit.getScheduler().runTaskTimer(plugin, this::cleanup, 600L, 600L);
    }

    public void stop() {
        if (activityTask != null) activityTask.cancel();
        if (cleanupTask != null) cleanupTask.cancel();
        damageByEntity.clear();
        chunkKillTimes.clear();
        activity.clear();
        lastActivityTime.clear();
    }

    // ===================== SAFE ZONE / AUTH =====================

    /** Vùng an toàn WorldGuard (region tntd_spawn) — giữ hàm isInSafeZone như bản cũ. */
    public boolean isInSafeZone(Player p) {
        try {
            Class<?> wgClass = Class.forName("com.sk89q.worldguard.WorldGuard");
            Object wgInstance = wgClass.getMethod("getInstance").invoke(null);
            Object platform = wgClass.getMethod("getPlatform").invoke(wgInstance);
            Object container = platform.getClass().getMethod("getRegionContainer").invoke(platform);
            Object query = container.getClass().getMethod("createQuery").invoke(container);
            Class<?> adapter = Class.forName("com.sk89q.worldedit.bukkit.BukkitAdapter");
            Object wgLoc = adapter.getMethod("adapt", org.bukkit.Location.class).invoke(null, p.getLocation());
            Object set = query.getClass().getMethod("getApplicableRegions",
                    Class.forName("com.sk89q.worldedit.util.Location")).invoke(query, wgLoc);
            for (Object r : (Iterable<?>) set.getClass().getMethod("getRegions").invoke(set)) {
                String id = String.valueOf(r.getClass().getMethod("getId").invoke(r));
                if ("tntd_spawn".equalsIgnoreCase(id)) return true;
            }
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongRpg/src/main/java/vn/tntd/rpg/XpEngine.java", ignored); }
        return false;
    }

    public boolean isLoggedIn(Player p) {
        try {
            var authMe = Bukkit.getPluginManager().getPlugin("AuthMe");
            if (authMe == null) return true;
            Class<?> api = Class.forName("fr.xephi.authme.api.v3.AuthMeApi");
            Object inst = api.getMethod("getInstance").invoke(null);
            Object ok = api.getMethod("isAuthenticated", Player.class).invoke(inst, p);
            return Boolean.TRUE.equals(ok);
        } catch (Throwable t) {
            return true; // không có AuthMe → coi như đã đăng nhập
        }
    }

    public boolean canEarnXp(Player p) {
        return p != null && isLoggedIn(p) && !plugin.isNpc(p);
    }

    // ===================== DAMAGE TRACKING =====================

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent e) {
        if (!(e.getEntity() instanceof LivingEntity)) return;
        Player attacker = resolvePlayer(e.getDamager());
        if (attacker == null) return;
        damageByEntity.computeIfAbsent(e.getEntity().getUniqueId(), k -> new ConcurrentHashMap<>())
                .merge(attacker.getUniqueId(), e.getFinalDamage(), Double::sum);
    }

    private static Player resolvePlayer(org.bukkit.entity.Entity e) {
        if (e instanceof Player p) return p;
        if (e instanceof org.bukkit.entity.Projectile pr && pr.getShooter() instanceof Player p) return p;
        return null;
    }

    // ===================== PVP RULE =====================

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPvp(EntityDamageByEntityEvent e) {
        if (!(e.getEntity() instanceof Player victim)) return;
        Player attacker = resolvePlayer(e.getDamager());
        if (attacker == null || attacker.equals(victim)) return;
        if (!plugin.getConfig().getBoolean("pvp.safe-zone-blocks-pvp", true)) return;
        if (isInSafeZone(victim) || isInSafeZone(attacker)) {
            e.setCancelled(true);
            plugin.msg(attacker, "Không thể PvP trong vùng an toàn.");
            return;
        }
        int diff = Math.abs(rpg.get(attacker).rank - rpg.get(victim).rank);
        int maxDiff = plugin.getConfig().getInt("pvp.max-rank-diff", 2);
        if (diff > maxDiff) {
            e.setCancelled(true);
            plugin.msg(attacker, "Chênh lệch cảnh giới quá lớn (tối đa " + maxDiff + " bậc) — không thể PvP.");
        }
    }

    // ===================== KILL XP =====================

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDeath(EntityDeathEvent e) {
        LivingEntity dead = e.getEntity();
        if (dead instanceof Player) {
            damageByEntity.remove(dead.getUniqueId());
            return;
        }
        Map<UUID, Double> dmgMap = damageByEntity.remove(dead.getUniqueId());
        Player killer = dead.getKiller();
        if (killer == null && dmgMap != null && !dmgMap.isEmpty()) {
            UUID top = null;
            double best = -1;
            for (Map.Entry<UUID, Double> en : dmgMap.entrySet()) {
                if (en.getValue() > best) { best = en.getValue(); top = en.getKey(); }
            }
            if (top != null) killer = Bukkit.getPlayer(top);
        }
        if (killer == null || killer.hasMetadata("NPC")) return;
        if (!canEarnXp(killer)) return;
        if (isInSafeZone(killer)) return;
        if (isNpcEntity(dead)) return;
        if (plugin.isBossEntity(dead)) return; // PhongBoss/plugin tự thưởng boss pool

        boolean hostile = dead instanceof org.bukkit.entity.Monster
                || dead instanceof org.bukkit.entity.Slime
                || dead instanceof org.bukkit.entity.Phantom
                || dead instanceof org.bukkit.entity.Ghast;
        boolean animal = dead instanceof org.bukkit.entity.Animals;
        if (!hostile && !animal) return;

        int base = hostile
                ? plugin.getConfig().getInt("xp.hostile-mob", 3)
                : plugin.getConfig().getInt("xp.animal", 1);

        // Yêu cầu tối thiểu 30% sát thương từ người chơi (nếu có bảng sát thương)
        if (dmgMap != null && !dmgMap.isEmpty()) {
            double total = 0;
            for (double v : dmgMap.values()) total += v;
            double mine = dmgMap.getOrDefault(killer.getUniqueId(), 0.0);
            if (!AntiAutofarmLogic.hasEnoughDamageShare(mine, total)) return;
        }

        // Nguồn quái: bể triệu hồi 25%
        boolean fromSpawner = false;
        try { fromSpawner = dead.fromMobSpawner(); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongRpg/src/main/java/vn/tntd/rpg/XpEngine.java", ignored); }

        // Theo dõi farm cùng chunk trong 10 phút
        int killsInChunk = recordChunkKill(dead.getLocation());
        double mult = AntiAutofarmLogic.spawnerAndChunkMultiplier(fromSpawner, killsInChunk);
        int afterMultipliers = (int) Math.floor(base * mult);
        if (afterMultipliers <= 0) return;

        // Trần hằng ngày (không áp cho boss)
        RpgProfile pr = rpg.get(killer);
        String today = AntiAutofarmLogic.today();
        if (!today.equals(pr.dailyDate)) {
            pr.dailyDate = today;
            pr.dailyMobXp = 0L;
        }
        int afterDaily = ProgressionMath.applyDailyCap(afterMultipliers, pr.dailyMobXp);
        pr.dailyMobXp += afterMultipliers;
        if (afterDaily <= 0) return;

        rpg.addXp(killer, afterDaily, "kill " + dead.getType().name());
    }

    private boolean isNpcEntity(LivingEntity e) {
        try {
            return e.hasMetadata("NPC") || e.hasMetadata("mythicmobs");
        } catch (Throwable t) {
            return false;
        }
    }

    private int recordChunkKill(Location loc) {
        if (loc == null || loc.getWorld() == null) return 0;
        String key = loc.getWorld().getName() + ":" + (loc.getBlockX() >> 4) + ":" + (loc.getBlockZ() >> 4);
        long now = System.currentTimeMillis();
        long window = plugin.getConfig().getInt("anti-autofarm.chunk-window-minutes", 10) * 60_000L;
        ArrayList<Long> list = chunkKillTimes.computeIfAbsent(key, k -> new ArrayList<>());
        synchronized (list) {
            list.removeIf(ts -> now - ts > window);
            list.add(now);
            return list.size();
        }
    }

    // ===================== ACTIVITY XP =====================

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMove(org.bukkit.event.player.PlayerMoveEvent e) {
        Player p = e.getPlayer();
        Location to = e.getTo();
        if (to == null) return;
        ActivitySample s = activity.get(p.getUniqueId());
        if (s == null) {
            s = new ActivitySample();
            s.x = e.getFrom().getX();
            s.z = e.getFrom().getZ();
            s.yaw = e.getFrom().getYaw();
            s.pitch = e.getFrom().getPitch();
            s.time = System.currentTimeMillis();
            activity.put(p.getUniqueId(), s);
        }
    }

    private void tickActivity() {
        long now = System.currentTimeMillis();
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (!canEarnXp(p) || isInSafeZone(p)) continue;
            ActivitySample prev = activity.get(p.getUniqueId());
            if (prev == null) {
                prev = new ActivitySample();
                Location l = p.getLocation();
                prev.x = l.getX(); prev.z = l.getZ(); prev.yaw = l.getYaw(); prev.pitch = l.getPitch();
                prev.time = now;
                activity.put(p.getUniqueId(), prev);
                continue;
            }
            Location cur = p.getLocation();
            double dx = cur.getX() - prev.x;
            double dz = cur.getZ() - prev.z;
            double dist = Math.sqrt(dx * dx + dz * dz);
            boolean inWater = p.isInWater() || isPushedByWater(p);
            boolean ok = AntiAutofarmLogic.isActivityQualified(dist, prev.yaw, prev.pitch,
                    cur.getYaw(), cur.getPitch(), p.isInsideVehicle(), p.isGliding(), p.isFlying(), inWater);
            prev.x = cur.getX(); prev.z = cur.getZ(); prev.yaw = cur.getYaw(); prev.pitch = cur.getPitch();
            prev.time = now;
            if (!ok) continue;
            int amount = plugin.getConfig().getInt("xp.activity", 1);
            int gained = rpg.addXp(p, amount, "activity");
            if (gained > 0) {
                lastActivityTime.put(p.getUniqueId(), now);
            }
        }
    }

    private static boolean isPushedByWater(Player p) {
        try {
            org.bukkit.util.Vector v = p.getVelocity();
            // Nước đẩy: vận tốc ngang khá lớn nhưng người chơi không chủ động (đơn giản hoá: đang ở trong block nước)
            return p.getLocation().getBlock().isLiquid() || p.getEyeLocation().getBlock().isLiquid();
        } catch (Throwable t) {
            return false;
        }
    }

    private void cleanup() {
        long cutoff = System.currentTimeMillis() - 10 * 60_000L;
        chunkKillTimes.entrySet().removeIf(en -> {
            ArrayList<Long> l = en.getValue();
            synchronized (l) {
                l.removeIf(ts -> ts < cutoff);
                return l.isEmpty();
            }
        });
    }

    /** Cho phép PhongBoss/plugin khác chủ động cộng XP (qua sự kiện). */
    public int awardDirect(Player p, int amount, String source) {
        return rpg.addXp(p, amount, source);
    }
}
