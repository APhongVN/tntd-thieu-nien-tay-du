package vn.tntd.skills;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;
import vn.aphongvn.phong.api.ItemModelUtil;
import vn.aphongvn.phong.api.PlatformAdapter;
import vn.aphongvn.phong.api.TextStyle;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * VfxService — ENGINE 5 TẦNG Gate C (21_ §1.2, §1.3, §2) thay hoàn toàn 22 hạt DUST phẳng cũ:
 *   Lớp 1 Wind-up / Sigil : vòng pháp trận + âm mồi (ItemDisplay xoay nếu còn ngân sách display).
 *   Lớp 2 Core Shape      : hình chiêu riêng cho từng chiêu (cung chém 3D, tia xoắn kép, cột lửa,
 *                           vệt mây lướt, vòng hoa, bão xương, mưa thiên thạch, tượng Phật...).
 *   Lớp 3 Impact + Sound  : vòng sóng mở rộng 2 lớp + tia lửa + âm thanh theo hệ + hitstop nhẹ cho Ult.
 *   Lớp 4 Feedback        : số sát thương / hồi máu bay lên (TextDisplay màu cam/đỏ/xanh/tím) + nhãn trạng thái.
 *   Lớp 5 Aftermath       : vệt khói/tro/hơi lửa/pháp ấn còn lại 10–80 ticks.
 * Ngân sách bắt buộc: ≤ 120 hạt/lần cast, ≤ 2 display/lần cast (pool display tái sử dụng, tự thu hồi 0.6–2.5s).
 * Chỉ 1 VfxTicker chung chạy 2 tick/lần cho toàn server; tôn trọng /settings VFX: LOW = TẮT.
 */
public final class VfxService {

    private static final String TAG_VFX = "phong_vfx";
    private static final String TAG_PHAPTUONG = "phong_phaptuong";
    private static final int MAX_POOL_PER_WORLD = 16;
    /** Boost VFX mạnh hơn theo yêu cầu P46: nâng trần hạt/cast từ 120 → 220 & server 600 → 1200. */
    private static final int MAX_PARTICLES_PER_CAST = 320;
    private static final int MAX_DISPLAYS_PER_CAST = 3;

    private final PhongSkillsPlugin plugin;
    private final PlatformAdapter adapter;
    private final Map<UUID, List<Entity>> phapTuong = new ConcurrentHashMap<>();
    private final Map<UUID, TaskLite> phapTuongTasks = new ConcurrentHashMap<>();
    private final AtomicInteger serverTickBudget = new AtomicInteger(0);
    private int lastBudgetTick = -1;
    private int tickerTick = 0;

    private BukkitTask ticker;
    private final List<Deferred> queue = new ArrayList<>();
    private final List<AnimDisplay> animating = new ArrayList<>();
    private final Map<UUID, Long> activeDisplays = new HashMap<>();
    private final Map<UUID, Deque<Entity>> displayPool = new HashMap<>();

    private static final class TaskLite {
        final BukkitTask task;
        TaskLite(BukkitTask task) { this.task = task; }
    }

    private static final class Deferred {
        final int dueTick;
        final Runnable action;
        Deferred(int dueTick, Runnable action) { this.dueTick = dueTick; this.action = action; }
    }

    private static final class AnimDisplay {
        final Entity entity;
        final int startTick;
        final int ttlTicks;
        final float scale;
        final boolean spin;
        final float spinSpeed;
        final boolean bob;
        AnimDisplay(Entity e, int startTick, int ttlTicks, float scale, boolean spin, float spinSpeed, boolean bob) {
            this.entity = e; this.startTick = startTick; this.ttlTicks = ttlTicks;
            this.scale = scale; this.spin = spin; this.spinSpeed = spinSpeed; this.bob = bob;
        }
    }

    /** Ngân sách 1 lần cast: ≤120 hạt, ≤2 display (1 dành cho số bay nếu có). */
    static final class Budget {
        int particles;
        int displays;
        int reserveText;
        Budget(int particles, int displays, int reserveText) {
            this.particles = particles; this.displays = displays; this.reserveText = reserveText;
        }
        int takeParticles(int want) {
            int allow = Math.min(Math.max(0, want), Math.max(0, particles));
            particles -= allow;
            return allow;
        }
        boolean takeDisplay(boolean forText) {
            int available = displays - (forText ? 0 : reserveText);
            if (available <= 0 || displays <= 0) return false;
            displays--;
            if (forText) reserveText = Math.max(0, reserveText - 1);
            return true;
        }
        int visualDisplaysLeft() { return Math.max(0, displays - reserveText); }
    }

    // Particle dust (1.20.5+ DUST; 1.16.5–1.20.4 REDSTONE) — nạp lười qua reflection
    private Particle dustParticle;
    private boolean dustResolved = false;
    private Constructor<?> dustOptionsCtor;
    private boolean dustOptionsResolved = false;

    public VfxService(PhongSkillsPlugin plugin, PlatformAdapter adapter) {
        this.plugin = plugin;
        this.adapter = adapter;
    }

    public int maxPerCast() { return plugin.getConfig().getInt("vfx.max-particles-per-cast", MAX_PARTICLES_PER_CAST); }
    public int maxPerTickPerCast() { return plugin.getConfig().getInt("vfx.max-particles-per-tick-per-cast", 240); }
    public int maxServer() { return plugin.getConfig().getInt("vfx.max-particles-per-tick-server", 1200); }
    public double viewDistance() { return plugin.getConfig().getDouble("vfx.view-distance", 32.0); }

    /** Bắt đầu 1 VfxTicker chung duy nhất (2 tick/lần) — gọi 1 lần từ PhongSkillsPlugin.onEnable. */
    public void start() {
        if (ticker != null) return;
        ticker = Bukkit.getScheduler().runTaskTimer(plugin, this::tickAll, 2L, 2L);
    }

    /** Dừng ticker + thu hồi mọi display/entity VFX (gọi onDisable). */
    public void shutdown() {
        if (ticker != null) { try { ticker.cancel(); } catch (Throwable ignored) { } ticker = null; }
        queue.clear();
        for (AnimDisplay ad : new ArrayList<>(animating)) releaseDisplay(ad.entity);
        animating.clear();
        for (Deque<Entity> q : displayPool.values()) {
            for (Entity e : q) { try { if (e != null) e.remove(); } catch (Throwable ignored) { } }
        }
        displayPool.clear();
        activeDisplays.clear();
        removeAllPhapTuong();
    }

    /** Ngân sách hạt toàn server theo tick (giữ giới hạn 600 hạt/tick để TPS ổn định). */
    private synchronized int takeServerBudget(int want) {
        int allow = Math.max(0, Math.min(want, maxServer() - serverTickBudget.get()));
        serverTickBudget.addAndGet(allow);
        return allow;
    }

    private void resetServerBudgetIfNewTick() {
        int tick = tickerTick;
        if (tick != lastBudgetTick) {
            lastBudgetTick = tick;
            serverTickBudget.set(0);
        }
    }

    // ===================== TICKER CHUNG =====================

    private void tickAll() {
        tickerTick += 2;
        resetServerBudgetIfNewTick();
        // 1. Chạy các hiệu ứng đã lên lịch
        if (!queue.isEmpty()) {
            Iterator<Deferred> it = queue.iterator();
            List<Runnable> runNow = new ArrayList<>();
            while (it.hasNext()) {
                Deferred d = it.next();
                if (d.dueTick <= tickerTick) {
                    runNow.add(d.action);
                    it.remove();
                }
            }
            for (Runnable r : runNow) {
                try { r.run(); } catch (Throwable t) { vn.aphongvn.phong.api.Diag.debug("PhongSkills/VfxTicker", t); }
            }
        }
        // 2. Cập nhật animation display (xoay / nhấp nhô) và thu hồi khi hết TTL
        if (!animating.isEmpty()) {
            Iterator<AnimDisplay> it = animating.iterator();
            while (it.hasNext()) {
                AnimDisplay ad = it.next();
                try {
                    if (ad.entity == null || !ad.entity.isValid() || ad.entity.isDead()) {
                        activeDisplays.remove(ad.entity == null ? null : ad.entity.getUniqueId());
                        it.remove();
                        continue;
                    }
                    int age = tickerTick - ad.startTick;
                    if (age >= ad.ttlTicks) {
                        it.remove();
                        releaseDisplay(ad.entity);
                        continue;
                    }
                    double angle = ad.spin ? (age * ad.spinSpeed) % 360.0 : 0.0;
                    Location loc = ad.entity.getLocation();
                    if (ad.bob) {
                        double bobY = Math.sin(age * 0.35) * 0.08;
                        // Chỉ nhấp nhô nếu display không cố định trên đất
                        Location newLoc = loc.clone().add(0, bobY * 0.2, 0);
                        try { ad.entity.teleport(newLoc); } catch (Throwable ignored) { }
                    }
                    applyTransform(ad.entity, ad.scale, angle);
                } catch (Throwable t) {
                    it.remove();
                }
            }
        }
    }

    private void defer(int delayTicks, Runnable action) {
        if (delayTicks <= 0) {
            try { action.run(); } catch (Throwable t) { vn.aphongvn.phong.api.Diag.debug("PhongSkills/VfxDeferred", t); }
            return;
        }
        queue.add(new Deferred(tickerTick + delayTicks, action));
    }

    // ===================== VIEWERS / SETTINGS =====================

    private String vfxLevel(Player p) {
        try {
            if (plugin.core() != null && plugin.core().settingsService() != null) {
                return plugin.core().settingsService().vfxLevel(p.getUniqueId());
            }
        } catch (Throwable ignored) { }
        return "MEDIUM";
    }

    /** VFX: LOW = TẮT (theo /settings). */
    private boolean vfxEnabled(Player p) {
        return !"LOW".equalsIgnoreCase(vfxLevel(p));
    }

    private List<Player> viewers(Location loc) {
        List<Player> out = new ArrayList<>();
        if (loc == null || loc.getWorld() == null) return out;
        double r2 = viewDistance() * viewDistance();
        for (Player p : loc.getWorld().getPlayers()) {
            try {
                if (!p.isOnline()) continue;
                if (!vfxEnabled(p)) continue;
                if (p.getLocation().distanceSquared(loc) <= r2) out.add(p);
            } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongSkills/VfxService.viewers", ignored); }
        }
        return out;
    }

    private int viewerCountFactor(Player v) {
        // MEDIUM giảm 30% hạt để nhẹ máy khách yếu; HIGH đầy đủ
        return "MEDIUM".equalsIgnoreCase(vfxLevel(v)) ? 7 : 10;
    }

    // ===================== PARTICLE PRIMITIVES =====================

    private Particle dust() {
        if (!dustResolved) {
            dustResolved = true;
            for (String name : new String[]{"DUST", "REDSTONE"}) {
                try { dustParticle = Particle.valueOf(name); break; } catch (Throwable ignored) { }
            }
        }
        return dustParticle;
    }

    private Object dustOptions(int rgb, float size) {
        try {
            if (!dustOptionsResolved) {
                dustOptionsResolved = true;
                Class<?> cls = Class.forName("org.bukkit.Particle$DustOptions");
                dustOptionsCtor = cls.getConstructor(org.bukkit.Color.class, float.class);
            }
            if (dustOptionsCtor != null) return dustOptionsCtor.newInstance(Color.fromRGB(rgb & 0xFFFFFF), size);
        } catch (Throwable ignored) { }
        return null;
    }

    private void spawnDust(Player v, Location pt, int count, int rgb, float size) {
        Particle p = dust();
        if (p == null) {
            adapter.spawnParticle(v, pt, "FLAME", Math.min(count, 4), 0.05, 0.05, 0.05, 0.005);
            return;
        }
        Object opts = dustOptions(rgb, size);
        try {
            if (opts != null) v.spawnParticle(p, pt, Math.max(1, count), 0, 0, 0, 0, opts);
            else v.spawnParticle(p, pt, Math.max(1, count), 0.05, 0.05, 0.05, 0.005);
        } catch (Throwable ignored) { }
    }

    /** Bắn hạt có ngân sách: trừ ngân sách 1 lần, gửi tới viewer trong tầm theo mức /settings. */
    private void emit(Location loc, String particleKey, int want, int rgb, double spread, double speed, Budget b) {
        if (loc == null || loc.getWorld() == null || b == null) return;
        int allow = b.takeParticles(want);
        if (allow <= 0) return;
        int allowTick = takeServerBudget(allow);
        if (allowTick <= 0) { b.particles += allow; return; }
        boolean dustKey = "DUST".equalsIgnoreCase(particleKey);
        for (Player v : viewers(loc)) {
            int n = Math.max(1, (allowTick * viewerCountFactor(v)) / 10);
            if (dustKey) spawnDust(v, loc, n, rgb, 1.1f);
            else adapter.spawnParticle(v, loc, particleKey, n, spread, spread * 0.5, spread, speed);
        }
    }

    private void emitOne(Location loc, int rgb, double yOff, Budget b, String extra, double extraChance) {
        if (loc == null || b == null) return;
        if (b.takeParticles(1) <= 0) return;
        if (takeServerBudget(1) <= 0) { b.particles++; return; }
        int rnd = (int) (Math.abs(loc.getX() * 31 + loc.getY() * 17 + loc.getZ() * 13)) % 100;
        String key = (extra != null && rnd < extraChance * 100) ? extra : "DUST";
        for (Player v : viewers(loc)) {
            if (b.particles < 0) return;
            if ("DUST".equals(key)) spawnDust(v, loc, 1, rgb, 1.0f);
            else adapter.spawnParticle(v, loc, key, 1, 0, 0, 0, 0);
        }
    }

    private void ring(Location center, double radius, int points, String extra, int rgb, Budget b, double yOff) {
        if (center == null || b == null) return;
        int n = Math.max(4, Math.min(points, b.particles));
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n;
            Location pt = center.clone().add(Math.cos(a) * radius, yOff, Math.sin(a) * radius);
            emit(pt, "DUST", 1, rgb, 0, 0, b);
            if (extra != null && i % 4 == 0) emit(pt, extra, 1, rgb, 0, 0, b);
        }
    }

    private void arc(Location center, Vector dir, Vector side, double radius, double spanRad, int points,
                     String extra, int rgb, Budget b, double yOff) {
        int n = Math.max(5, Math.min(points, b.particles));
        for (int i = 0; i < n; i++) {
            double t = (i / (double) Math.max(1, n - 1)) * 2.0 - 1.0;
            double ang = t * spanRad;
            Location pt = center.clone()
                    .add(dir.clone().multiply(Math.cos(ang) * radius))
                    .add(side.clone().multiply(Math.sin(ang) * radius))
                    .add(0, yOff + Math.abs(t) * 0.2, 0);
            emit(pt, "DUST", 1, rgb, 0, 0, b);
            if (extra != null && i % 3 == 0) emit(pt, extra, 1, rgb, 0, 0, b);
        }
    }

    private void line(Location from, Vector dir, double dist, int steps, String extra, int rgb, Budget b, double jitter) {
        Vector d = dir.clone().normalize();
        int n = Math.max(4, Math.min(steps, b.particles));
        for (int i = 0; i < n; i++) {
            double f = dist * (i + 0.5) / n;
            Location pt = from.clone().add(d.clone().multiply(f));
            if (jitter > 0) {
                pt.add(Math.sin(i * 1.7) * jitter, Math.cos(i * 1.3) * jitter * 0.5, Math.cos(i * 1.9) * jitter);
            }
            emit(pt, "DUST", 1, rgb, 0, 0, b);
            if (extra != null && i % 2 == 0) emit(pt, extra, 1, rgb, 0, 0, b);
        }
    }

    private void helix(Location from, Vector dir, Vector side, Vector up, double dist, int steps,
                       double radius, String extra, int rgb, Budget b, boolean triple) {
        Vector d = dir.clone().normalize();
        int n = Math.max(8, Math.min(steps, b.particles / (triple ? 2 : 1)));
        for (int i = 0; i < n; i++) {
            double t = i / (double) n;
            double a = t * Math.PI * 4;
            Location base = from.clone().add(d.clone().multiply(dist * t));
            Location p1 = base.clone().add(side.clone().multiply(Math.cos(a) * radius)).add(up.clone().multiply(Math.sin(a) * radius));
            emit(p1, "DUST", 1, rgb, 0, 0, b);
            if (extra != null && i % 3 == 0) emit(p1, extra, 1, rgb, 0, 0, b);
            if (triple) {
                Location p2 = base.clone().add(side.clone().multiply(Math.cos(a + 2.094) * radius)).add(up.clone().multiply(Math.sin(a + 2.094) * radius));
                emit(p2, "DUST", 1, rgb, 0, 0, b);
                Location p3 = base.clone().add(side.clone().multiply(Math.cos(a + 4.189) * radius)).add(up.clone().multiply(Math.sin(a + 4.189) * radius));
                emit(p3, "DUST", 1, rgb, 0, 0, b);
            }
        }
    }

    private void sphere(Location center, double radius, int points, String extra, int rgb, Budget b) {
        int n = Math.max(6, Math.min(points, b.particles));
        for (int i = 0; i < n; i++) {
            double a = i * 2.399963;
            double y = 1.0 - (i / (double) Math.max(1, n - 1)) * 2.0;
            double r = Math.sqrt(Math.max(0, 1 - y * y)) * radius;
            Location pt = center.clone().add(Math.cos(a) * r, y * radius, Math.sin(a) * r);
            emit(pt, "DUST", 1, rgb, 0, 0, b);
            if (extra != null && i % 3 == 0) emit(pt, extra, 1, rgb, 0, 0, b);
        }
    }

    private void column(Location base, double height, int points, String extra, int rgb, Budget b) {
        int n = Math.max(4, Math.min(points, b.particles));
        for (int i = 0; i < n; i++) {
            double y = height * i / Math.max(1, n - 1);
            Location pt = base.clone().add(Math.sin(i * 0.8) * 0.15, y, Math.cos(i * 0.7) * 0.15);
            emit(pt, "DUST", 1, rgb, 0, 0, b);
            if (extra != null && i % 2 == 0) emit(pt, extra, 1, rgb, 0, 0, b);
        }
    }

    private void scatter(Location center, double radius, int count, String particle, int rgb, Budget b) {
        int n = Math.max(4, Math.min(count, b.particles));
        for (int i = 0; i < n; i++) {
            double a = i * 2.1;
            double rr = radius * (0.25 + (i % 5) * 0.18);
            Location pt = center.clone().add(Math.cos(a) * rr, 0.2 + (i % 3) * 0.45, Math.sin(a) * rr);
            emitOne(pt, rgb, 0, b, particle, 0.45);
        }
    }

    // ===================== DISPLAY POOL (ItemDisplay / TextDisplay, reflection) =====================

    private boolean isItemDisplayAvailable() {
        return adapter != null && adapter.hasItemDisplay();
    }

    private Entity acquireVisualDisplay(Player caster, Location loc, ItemStack item, float scale,
                                        boolean facePlayer, int ttlTicks, Budget b) {
        if (!isItemDisplayAvailable() || caster == null || loc == null || loc.getWorld() == null) return null;
        if (!vfxEnabled(caster) || b == null || b.visualDisplaysLeft() <= 0) return null;
        if (!b.takeDisplay(false)) return null;
        return spawnReusedItemDisplay(loc, item, scale, facePlayer, ttlTicks, 0.0f, false);
    }

    private Entity acquireTextDisplay(Player caster, Location loc, String legacyText, float scale,
                                      int ttlTicks, Budget b) {
        if (caster == null || loc == null || loc.getWorld() == null) return null;
        if (!vfxEnabled(caster) || b == null) return null;
        if (!b.takeDisplay(true)) return null;
        return spawnTextDisplay(loc, legacyText, scale, ttlTicks);
    }

    private Entity spawnReusedItemDisplay(Location loc, ItemStack item, float scale, boolean facePlayer,
                                          int ttlTicks, float spinSpeed, boolean spin) {
        Entity e = pollPooled(loc.getWorld(), true);
        if (e == null) {
            try {
                EntityType type = EntityType.valueOf("ITEM_DISPLAY");
                e = loc.getWorld().spawnEntity(loc, type);
                e.addScoreboardTag(TAG_VFX);
                try { e.getClass().getMethod("setPersistent", boolean.class).invoke(e, false); } catch (Throwable ignored) { }
            } catch (Throwable t) {
                return null;
            }
        }
        if (e == null) return null;
        try {
            setVisible(e, true);
            e.teleport(loc);
            e.setGravity(false);
            try { e.setInvulnerable(true); } catch (Throwable ignored) { }
            Class<?> cls = Class.forName("org.bukkit.entity.ItemDisplay");
            if (!cls.isInstance(e)) { e.remove(); return null; }
            cls.getMethod("setItemStack", ItemStack.class).invoke(e, item);
            setBillboard(cls, e, facePlayer ? "CENTER" : "FIXED");
            applyTransform(e, scale, 0f);
            activeDisplays.put(e.getUniqueId(), (long) ttlTicks);
            animating.add(new AnimDisplay(e, tickerTick, ttlTicks, scale, spin || spinSpeed != 0f, spinSpeed, false));
            return e;
        } catch (Throwable t) {
            try { e.remove(); } catch (Throwable ignored) { }
            return null;
        }
    }

    private Entity spawnTextDisplay(Location loc, String legacyText, float scale, int ttlTicks) {
        try {
            EntityType type = EntityType.valueOf("TEXT_DISPLAY");
            Entity e = loc.getWorld().spawnEntity(loc.clone().add(0, 0.6, 0), type);
            e.addScoreboardTag(TAG_VFX);
            try { e.getClass().getMethod("setPersistent", boolean.class).invoke(e, false); } catch (Throwable ignored) { }
            e.setGravity(false);
            Class<?> cls = Class.forName("org.bukkit.entity.TextDisplay");
            if (!cls.isInstance(e)) { e.remove(); return null; }
            Component comp = TextStyle.plainStyle(TextStyle.legacy(legacyText == null ? "" : legacyText));
            try { cls.getMethod("text", Component.class).invoke(e, comp); }
            catch (NoSuchMethodException ex) { try { cls.getMethod("setText", Component.class).invoke(e, comp); } catch (Throwable ignored) { } }
            try { cls.getMethod("setDefaultBackground", boolean.class).invoke(e, false); } catch (Throwable ignored) { }
            try { cls.getMethod("setShadowed", boolean.class).invoke(e, false); } catch (Throwable ignored) { }
            try { cls.getMethod("setSeeThrough", boolean.class).invoke(e, true); } catch (Throwable ignored) { }
            setBillboard(cls, e, "CENTER");
            applyTransform(e, scale, 0f);
            activeDisplays.put(e.getUniqueId(), (long) ttlTicks);
            if (animating.size() < 64) {
                animating.add(new AnimDisplay(e, tickerTick, Math.max(10, ttlTicks), scale, false, 0f, false));
            } else {
                try { e.remove(); } catch (Throwable ignored) { }
                return null;
            }
            return e;
        } catch (Throwable t) {
            return null;
        }
    }

    private Entity pollPooled(World world, boolean itemDisplay) {
        if (world == null) return null;
        Deque<Entity> q = displayPool.get(world.getUID());
        // Pool theo world tách trong map riêng để tránh nhầm thế giới
        Deque<Entity> key = poolFor(world);
        while (key != null && !key.isEmpty()) {
            Entity e = key.pollFirst();
            if (e != null && e.isValid() && !e.isDead()) return e;
        }
        return null;
    }

    private Deque<Entity> poolFor(World world) {
        return displayPool.computeIfAbsent(world.getUID(), k -> new ArrayDeque<>());
    }

    private void releaseDisplay(Entity e) {
        if (e == null) return;
        activeDisplays.remove(e.getUniqueId());
        try {
            if (!e.isValid() || e.isDead()) { try { e.remove(); } catch (Throwable ignored) { } return; }
            World w = e.getWorld();
            Deque<Entity> pool = w == null ? null : poolFor(w);
            // Chỉ pool ItemDisplay (không bao giờ pool TextDisplay); giới hạn chặt 8/world
            if (pool != null && pool.size() < 8 && e.getScoreboardTags().contains(TAG_VFX) && isItemDisplayEntity(e)) {
                if (setVisible(e, false)) {
                    try { e.teleport(w.getSpawnLocation().clone().add(0, 320, 0)); } catch (Throwable ignored) { }
                    pool.addLast(e);
                    return;
                }
            }
            e.remove();
        } catch (Throwable t) {
            try { e.remove(); } catch (Throwable ignored) { }
        }
    }

    private static boolean isItemDisplayEntity(Entity e) {
        try { return Class.forName("org.bukkit.entity.ItemDisplay").isInstance(e); }
        catch (Throwable t) { return false; }
    }

    private static boolean setVisible(Entity e, boolean visible) {
        try {
            e.getClass().getMethod("setVisibleByDefault", boolean.class).invoke(e, visible);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void setBillboard(Class<?> displayCls, Entity e, String wanted) {
        try {
            Class<?> bb = Class.forName("org.bukkit.entity.Display$Billboard");
            Object val = null;
            for (Object c : bb.getEnumConstants()) {
                if (String.valueOf(c).equals(wanted)) val = c;
            }
            if (val != null) displayCls.getMethod("setBillboard", bb).invoke(e, val);
        } catch (Throwable ignored) { }
    }

    /** Transformation 1.20.6+/1.21: Vector3f + Quaternionf, có xoay trục Y (độ). */
    private static void applyTransform(Entity e, float scale, double rotYDeg) {
        if (e == null) return;
        try {
            Class<?> displayCls = Class.forName("org.bukkit.entity.Display");
            if (!displayCls.isInstance(e)) return;
            Class<?> trCls = Class.forName("org.bukkit.util.Transformation");
            Class<?> vecCls = Class.forName("org.joml.Vector3f");
            Class<?> quatCls = Class.forName("org.joml.Quaternionf");
            Object zero = vecCls.getConstructor(float.class, float.class, float.class).newInstance(0f, 0f, 0f);
            Object sc = vecCls.getConstructor(float.class, float.class, float.class).newInstance(scale, scale, scale);
            Object q = quatCls.getConstructor().newInstance();
            if (rotYDeg != 0.0) {
                try { q = quatCls.getMethod("rotationY", float.class).invoke(q, (float) Math.toRadians(rotYDeg)); }
                catch (Throwable ignored) { }
            }
            Object tr = trCls.getConstructor(vecCls, quatCls, vecCls, quatCls).newInstance(zero, q, sc, q);
            displayCls.getMethod("setTransformation", trCls).invoke(e, tr);
        } catch (Throwable ignored) { }
    }

    // ===================== 5-LAYER ENGINE =====================

    /** Hàm chính: phát trọn 5 tầng VFX cho 1 chiêu (gọi từ SkillService). */
    public void playSkill5Layers(Player caster, SkillSpecs.Spec spec, Location impactLoc,
                                 double dmgNumber, double healNumber, String statusText, boolean crit, boolean dot) {
        if (caster == null || spec == null || !vfxEnabled(caster)) return;
        Location origin = caster.getLocation().clone();
        Location target = impactLoc == null ? origin.clone() : impactLoc.clone();
        Vector dir = caster.getLocation().getDirection();
        if (dir.lengthSquared() < 0.001) dir = new Vector(0, 0, 1);
        dir.setY(0);
        if (dir.lengthSquared() < 0.001) dir = new Vector(0, 0, 1);
        dir.normalize();
        Vector side = new Vector(-dir.getZ(), 0, dir.getX());
        Vector up = new Vector(0, 1, 0);
        int rgb = heroColor(spec.hero);
        boolean hasNumber = dmgNumber > 0 || healNumber > 0 || (statusText != null && !statusText.isEmpty());
        Budget b = new Budget(Math.min(maxPerCast(), MAX_PARTICLES_PER_CAST), MAX_DISPLAYS_PER_CAST, hasNumber ? 1 : 0);

        // ===== LỚP 1: WIND-UP / SIGIL =====
        playSigil(caster, spec, origin, rgb, b);

        // ===== LỚP 2: CORE SHAPE =====
        playCoreShape(caster, spec, origin, target, dir, side, up, rgb, b);

        // ===== LỚP 3: IMPACT + SOUND + HITSTOP =====
        playImpactRing(caster, spec, target, rgb, b);

        // P47: không hiện tiếng/thanh máu item nữa — các tầng còn lại đã nâng hạt mạnh hơn và kéo dài +2s
        // ===== LỚP 4: FLOATING DAMAGE / HEAL / STATUS =====
        if (dmgNumber > 0 || healNumber > 0 || (statusText != null && !statusText.isEmpty())) {
            playFloatingFeedback(caster, spec, target, rgb, b, dmgNumber, healNumber, statusText, crit, dot);
        }

        // ===== LỚP 5: AFTERMATH =====
        playAftermath(caster, spec, target, origin, rgb, b);

        // P47: một số tướng mạnh/xịn có khả năng bay lượn nhẹ sau khi dùng Tuyệt Kỹ (bậc cao ≥ 5)
        if (spec.ult) {
            try {
                int rank = plugin.rpg().get(caster).rank;
                String heroName = spec.hero == null ? "" : spec.hero;
                boolean canFlyHero = heroName.contains("Tôn Ngộ Không") || heroName.contains("Na Tra")
                        || heroName.contains("Nhị Lang Thần") || heroName.contains("Đấu Chiến Thắng Phật")
                        || heroName.contains("Hồng Hài Nhi") || heroName.contains("Bạch Long Mã")
                        || heroName.contains("Thiết Phiến Công Chúa") || heroName.contains("Vạn Thánh Long Vương")
                        || heroName.contains("Đại Bằng") || heroName.contains("Phi Thiên");
                if (rank >= 5 && canFlyHero) {
                    caster.setVelocity(new Vector(caster.getVelocity().getX(), 0.55, caster.getVelocity().getZ()));
                    caster.setFallDistance(0f);
                    caster.sendMessage(vn.aphongvn.phong.api.TextStyle.legacy(
                            "§b✦ " + heroName + " §fngự phong phi thân!"));
                                }
            } catch (Throwable ignored) { }
        }
    }

    private int heroColor(String hero) {
        try { return SkillCatalog.colorOf(hero); } catch (Throwable t) { return 0xFFD76A; }
    }

    /** P47: các hạt màu theo tướng (bỏ hệ cố định Hỏa/Băng/Lôi/Thánh) — hiệu ứng đậm nét hơn và kéo dài +2s. */
    private void playSigil(Player caster, SkillSpecs.Spec spec, Location origin, int rgb, Budget b) {
        Location foot = origin.clone().add(0, 0.12, 0);
        String accent = accentParticleForHero(spec.hero);
        int outer = Math.min(28, Math.max(12, b.particles / 2));
        for (int i = 0; i < outer; i++) {
            double a = Math.PI * 2 * i / outer;
            Location pt = foot.clone().add(Math.cos(a) * 1.4, 0, Math.sin(a) * 1.4);
            emitOne(pt, rgb, 0, b, accent, 0.35);
        }
        for (int i = 0; i < 12; i++) {
            double a = -Math.PI * 2 * i / 12.0 + 0.4;
            emitOne(foot.clone().add(Math.cos(a) * 0.6, 0.06, Math.sin(a) * 0.6), rgb, 0, b, "END_ROD", 0.2);
        }
        try { adapter.playSound(caster, spec.castSound, 0.9f, 1.2f + (spec.slot * 0.06f)); } catch (Throwable ignored) { }
        try { caster.playSound(caster.getLocation(), "tntd.skill.cast", 0.95f, 1.0f + spec.slot * 0.04f); } catch (Throwable ignored) { }
        // Vòng hạt thứ 2 (thay cho ItemDisplay đã bỏ)
        for (int i = 0; i < 16; i++) {
            double a = Math.PI * 2 * i / 16.0 + 0.3;
            emitOne(foot.clone().add(Math.cos(a) * 2.0, 0.08, Math.sin(a) * 2.0), rgb, 0, b, "CRIT", 0.4);
        }
        // Vệt dư chấn kéo dài thêm 2s (cột xoắn ốc mờ liên tục)
        final Location center = foot.clone();
        final int finalRgb = rgb;
        for (int step = 1; step <= 8; step++) {
            final int k = step;
            defer(20 + k * 5, () -> {
                if (center.getWorld() == null) return;
                Budget mini = new Budget(10, 0, 0);
                for (int i = 0; i < 10; i++) {
                    double a = Math.PI * 2 * i / 10.0 + k * 0.5;
                    emitOne(center.clone().add(Math.cos(a) * (1.0 + k * 0.12), (k % 3) * 0.15, Math.sin(a) * (1.0 + k * 0.12)), finalRgb, 0, mini, accent, 0.5);
                }
            });
        }
    }

    private static String accentParticleForHero(String hero) {
        if (hero == null) return "FLAME";
        if (hero.contains("Long") || hero.contains("Tiểu Bạch")) return "BUBBLE_POP";
        if (hero.contains("Phật") || hero.contains("Lai") || hero.contains("Quan Thế Âm") || hero.contains("Đường Tam Tạng") || hero.contains("Địa Tạng")) return "END_ROD";
        if (hero.contains("Ngộ Không") || hero.contains("Na Tra") || hero.contains("Hồng Hài Nhi")) return "FLAME";
        if (hero.contains("Bạch Cốt") || hero.contains("Quỷ") || hero.contains("Diêm La") || hero.contains("Hắc Bạch")) return "SOUL_FIRE_FLAME";
        if (hero.contains("Ngọc") || hero.contains("Thiên") || hero.contains("Thái Thượng")) return "ENCHANT";
        return "CRIT";
    }

    private void playCoreShape(Player caster, SkillSpecs.Spec spec, Location origin, Location target,
                               Vector dir, Vector side, Vector up, int rgb, Budget b) {
        Location eye = origin.clone().add(0, 1.2, 0);
        Location t = target.clone().add(0, 0.6, 0);
        String shape = spec.shape == null ? "" : spec.shape;
        switch (shape) {
            case "slash":
            case "sound_arc":
                arc(eye.clone().add(dir.clone().multiply(0.5)), dir, side, 2.4, Math.PI / 2.2, 18, "SWEEP", rgb, b, 0.2);
                arc(eye.clone().add(dir.clone().multiply(0.5)), dir, side, 2.9, Math.PI / 2.6, 12, "CRIT", rgb, b, 0.0);
                spawnCoreWeaponDisplay(caster, spec, eye.clone().add(dir.clone().multiply(1.2)), 1.5f, 12, b, 24f);
                break;
            case "bone_fan":
                arc(eye.clone().add(dir.clone().multiply(0.5)), dir, side, 2.6, Math.PI / 3, 16, "CRIT", rgb, b, 0.1);
                arc(eye.clone().add(dir.clone().multiply(0.5)).add(0, 0.4, 0), dir, side, 2.2, Math.PI / 4, 10, "END_ROD", rgb, b, 0.2);
                break;
            case "beam":
                line(eye, dir, Math.max(8, Math.min(18, spec.range)), 24, "END_ROD", rgb, b, 0.05);
                helix(eye, dir, side, up, Math.max(8, Math.min(18, spec.range)), 26, 0.35, "FLAME", rgb, b, false);
                spawnCoreWeaponDisplay(caster, spec, eye.clone().add(dir.clone().multiply(1.5)), 1.3f, 12, b, 30f);
                break;
            case "volley":
                for (int k = -1; k <= 1; k++) {
                    line(eye.clone().add(side.clone().multiply(k * 0.35)), dir, Math.min(16, spec.range), 8, "END_ROD", rgb, b, 0.05);
                }
                spawnCoreWeaponDisplay(caster, spec, eye.clone().add(dir.clone().multiply(1.2)), 1.2f, 10, b, 20f);
                break;
            case "fire_arrow":
                line(eye, dir, Math.min(20, spec.range), 26, "FLAME", rgb, b, 0.08);
                helix(eye, dir, side, up, Math.min(20, spec.range), 24, 0.25, "CRIT", 0xFF8A2A, b, false);
                spawnCoreWeaponDisplay(caster, spec, eye.clone().add(dir.clone().multiply(1.5)), 1.4f, 14, b, 25f);
                break;
            case "fireball":
                helix(eye, dir, side, up, Math.max(6, Math.min(14, spec.range)), 26, 0.55, "FLAME", rgb, b, true);
                emit(t.clone().add(0, 0.8, 0), "FLAME", 14, 0xFF9A3C, 0.4, 0.02, b);
                break;
            case "flame_palm":
                line(eye, dir, Math.min(12, spec.range), 16, "FLAME", rgb, b, 0.1);
                for (int k = -1; k <= 1; k++) line(eye.clone().add(side.clone().multiply(k * 0.3)), dir, 8 + Math.abs(k) * 1.2, 6, "CRIT", rgb, b, 0.12);
                spawnCoreWeaponDisplay(caster, spec, eye.clone().add(dir.clone().multiply(1.2)), 1.3f, 12, b, 20f);
                break;
            case "cloud":
                for (int i = 0; i < 6; i++) {
                    Location pt = origin.clone().add(dir.clone().multiply(0.4 + i * 0.9)).add(0, 0.25 + i * 0.08, 0);
                    emit(pt, "CLOUD", 3, rgb, 0.15, 0.01, b);
                    emit(pt, "DUST", 1, rgb, 0, 0, b);
                }
                spawnCoreWeaponDisplay(caster, spec, origin.clone().add(dir.clone().multiply(2.0)).add(0, 0.8, 0), 1.2f, 14, b, 18f);
                break;
            case "dash_back":
                for (int i = 0; i < 6; i++) {
                    Location pt = origin.clone().add(dir.clone().multiply(-0.4 - i * 0.65)).add(0, 0.3 + i * 0.05, 0);
                    emit(pt, "CLOUD", 2, rgb, 0.1, 0.01, b);
                    emit(pt, "CRIT", 1, rgb, 0, 0, b);
                }
                break;
            case "earthquake":
                ring(t, Math.max(2.5, spec.radius * 0.6), 18, "EXPLOSION", rgb, b, 0.05);
                ring(t, Math.max(1.5, spec.radius * 0.35), 10, "CLOUD", rgb, b, 0.1);
                scatter(t, spec.radius, 10, "CRIT", rgb, b);
                break;
            case "roar":
                ring(eye, Math.max(3, spec.radius * 0.5), 20, "FLAME", rgb, b, -0.6);
                ring(eye, Math.max(4.5, spec.radius * 0.75), 14, "DUST", rgb, b, -0.5);
                break;
            case "heal_aura":
                ring(origin.clone().add(0, 0.1, 0), 2.2, 18, "HEART", 0x7ED957, b, 0);
                sphere(eye, 1.1, 14, "HAPPY_VILLAGER", 0x7ED957, b);
                break;
            case "giant_transform":
                column(origin.clone().add(0, 0.2, 0), 5.0, 16, "FLAME", rgb, b);
                sphere(eye, 1.8, 16, "END_ROD", rgb, b);
                spawnCoreWeaponDisplay(caster, spec, origin.clone().add(0, 2.2, 0), 2.0f, 20, b, 40f);
                break;
            case "bagua":
                for (int i = 0; i < 8; i++) {
                    double a = Math.PI * 2 * i / 8;
                    Location pt = t.clone().add(Math.cos(a) * 2.8, 0.2, Math.sin(a) * 2.8);
                    line(pt, new Vector(Math.cos(a), 0, Math.sin(a)), 2.0, 4, "END_ROD", rgb, b, 0);
                }
                ring(t, 2.8, 20, "FLAME", rgb, b, 0.1);
                break;
            case "shield_orb":
            case "gold_body":
            case "kasaya":
                ring(origin.clone().add(0, 0.2, 0), 1.2, 16, "END_ROD", rgb, b, 0.5);
                sphere(eye, 1.2, 18, "ENCHANT", rgb, b);
                spawnCoreWeaponDisplay(caster, spec, origin.clone().add(0, 2.1, 0), 1.2f, 18, b, 25f);
                break;
            case "fire_storm":
            case "fire_sea":
                ring(t, Math.max(3, Math.min(spec.radius, 8) * 0.8), 22, "FLAME", rgb, b, 0.1);
                for (int i = 0; i < 8; i++) {
                    double a = Math.PI * 2 * i / 8;
                    Location base = t.clone().add(Math.cos(a) * 2.4, 0.1, Math.sin(a) * 2.4);
                    column(base, 3.4, 6, "FLAME", 0xFF6A1A, b);
                }
                break;
            case "petal":
                ring(t, 2.6, 18, "HEART", rgb, b, 0.4);
                scatter(t, 3.0, 12, "HAPPY_VILLAGER", rgb, b);
                break;
            case "melody":
                ring(origin.clone().add(0, 0.5, 0), 1.6, 10, "NOTE", rgb, b, 0.5);
                break;
            case "flower_ring":
                ring(t, 2.8, 18, "HAPPY_VILLAGER", rgb, b, 0.3);
                ring(t, 4.0, 14, "HEART", rgb, b, 0.5);
                break;
            case "celestial_col":
                column(origin.clone().add(0, 0.1, 0), 8.0, 24, "END_ROD", rgb, b);
                ring(origin.clone().add(0, 0.1, 0), 4.2, 22, "HEART", rgb, b, 0.2);
                break;
            case "halo":
                ring(eye, Math.max(2.5, spec.radius * 0.5), 20, "END_ROD", rgb, b, -0.2);
                ring(origin.clone().add(0, 0.1, 0), Math.max(2.5, spec.radius * 0.4), 14, "HAPPY_VILLAGER", rgb, b, 0);
                break;
            case "palm_mountain":
                for (int i = 0; i < 8; i++) {
                    double a = Math.PI * 2 * i / 8;
                    Location top = t.clone().add(Math.cos(a) * 1.5, 5.5, Math.sin(a) * 1.5);
                    line(top, new Vector(0, -1, 0), 4.6, 8, "END_ROD", rgb, b, 0.05);
                }
                ring(t, 2.8, 18, "CLOUD", rgb, b, 0.1);
                break;
            case "buddha_statues":
            case "buddha_light":
                for (int i = 0; i < 3; i++) {
                    double a = Math.PI * 2 * i / 3;
                    Location base = t.clone().add(Math.cos(a) * 2.6, 0.1, Math.sin(a) * 2.6);
                    column(base, 7.0, 12, "END_ROD", rgb, b);
                }
                ring(t, 4.5, 24, "HAPPY_VILLAGER", rgb, b, 0.2);
                break;
            case "soul_chain":
                helix(eye, dir, side, up, Math.max(3, target.distance(origin)), 20, 0.3, "SOUL", rgb, b, false);
                ring(t, 1.2, 10, "SOUL", rgb, b, 0.5);
                break;
            case "miasma":
                sphere(eye, Math.max(2.2, spec.radius * 0.55), 24, "SOUL", rgb, b);
                ring(origin.clone().add(0, 0.15, 0), Math.max(3, spec.radius * 0.7), 20, "SMOKE", rgb, b, 0);
                break;
            case "bone_storm":
                ring(t, 4.2, 22, "CRIT", rgb, b, 0.2);
                for (int i = 0; i < 10; i++) {
                    double a = i * 0.9;
                    Location pt = t.clone().add(Math.cos(a) * (1.5 + i * 0.2), 0.3 + i * 0.22, Math.sin(a) * (1.5 + i * 0.2));
                    emit(pt, "END_ROD", 1, rgb, 0, 0, b);
                }
                break;
            case "clone":
                for (int k = -1; k <= 1; k += 2) {
                    Location pt = origin.clone().add(side.clone().multiply(k * 1.1));
                    column(pt, 2.2, 8, "END_ROD", rgb, b);
                }
                ring(origin.clone().add(0, 0.1, 0), 1.5, 12, "ENCHANT", rgb, b, 0);
                break;
            case "punch_flurry":
                for (int k = 0; k < 4; k++) {
                    Location pt = eye.clone().add(dir.clone().multiply(1.0 + k * 0.45)).add(side.clone().multiply((k % 2 == 0 ? 0.35 : -0.35)));
                    emit(pt, "SWEEP", 3, rgb, 0.15, 0.02, b);
                    emit(pt, "CRIT", 2, rgb, 0.1, 0.01, b);
                }
                break;
            case "hex_shockwave":
                for (int i = 0; i < 6; i++) {
                    double a = Math.PI * 2 * i / 6;
                    Location base = origin.clone().add(Math.cos(a) * 3.2, 0.2, Math.sin(a) * 3.2);
                    column(base, 4.0, 8, "END_ROD", rgb, b);
                }
                ring(origin.clone().add(0, 0.15, 0), 4.2, 22, "FLAME", rgb, b, 0);
                break;
            case "golden_ring":
                for (int r = 0; r < 3; r++) ring(t, 2.2 - r * 0.55, 16, "END_ROD", rgb, b, 0.3 + r * 0.4);
                break;
            case "healing_script":
                helix(eye, dir, side, up, Math.max(2.5, target.distance(origin)), 18, 0.35, "HAPPY_VILLAGER", rgb, b, true);
                ring(origin.clone().add(0, 0.15, 0), 1.6, 12, "HEART", 0x7ED957, b, 0);
                break;
            case "lava_erupt":
                ring(t, 3.2, 20, "FLAME", rgb, b, 0.1);
                for (int i = 0; i < 6; i++) {
                    double a = Math.PI * 2 * i / 6;
                    column(t.clone().add(Math.cos(a) * 2.0, 0.1, Math.sin(a) * 2.0), 2.5, 6, "FLAME", 0xFF7A1A, b);
                }
                break;
            case "burn_mark":
                ring(t, 1.1, 12, "FLAME", rgb, b, 0.9);
                column(t.clone().add(0, 0.4, 0), 2.2, 8, "FLAME", 0xFF3B2A, b);
                break;
            case "melody_single":
                ring(t, 1.6, 12, "NOTE", rgb, b, 0.5);
                break;
            case "meteor_storm":
            case "meteor_rain":
                ring(t, Math.max(4, Math.min(spec.radius, 8)), 24, "FLAME", rgb, b, 0.1);
                for (int i = 0; i < 5; i++) {
                    double a = Math.PI * 2 * i / 5;
                    Location base = t.clone().add(Math.cos(a) * 2.8, 0.1, Math.sin(a) * 2.8);
                    column(base, 5.0, 9, "END_ROD", 0xFF8A2A, b);
                }
                spawnCoreWeaponDisplay(caster, spec, t.clone().add(0, 2.2, 0), 2.0f, 22, b, 36f);
                break;
            case "hundred_fists": {
                // Đấu Chiến Thắng Phật: vạn quyền quang bùng nổ — vòng rộng + cột vàng tung tóe (≤120 hạt)
                double viewR = Math.max(5.0, Math.min(14.0, spec.radius));
                ring(t, viewR, 28, "END_ROD", 0xFFD76A, b, 0.35);
                column(t, 6.0, 10, "FLAME", 0xFFA33C, b);
                spawnCoreWeaponDisplay(caster, spec, t.clone().add(0, 2.4, 0), 2.4f, 26, b, 40f);
                break;
            }
            case "victory_fist":
            case "war_step":
            case "fire_spear":
            case "flame_wheels":
            case "chakram_ring":
            case "third_eye_slash":
            case "hound_fang":
            case "triple_blade":
            case "white_dragon_dash":
            case "staff_arc":
                // Nhóm võ kỹ cận chiến/xung phong: tia chớp ở điểm va chạm + cực quang vòng
                ring(t, Math.max(2.4, Math.min(5.0, spec.radius)), 18, "CRIT", rgb, b, 0.25);
                scatter(t, Math.max(2.2, Math.min(4.5, spec.radius)), 10, "ENCHANTED_HIT", rgb, b);
                spawnCoreWeaponDisplay(caster, spec, t.clone().add(0, 1.0, 0), 1.35f, 12, b, 28f);
                break;
            case "empress_bloom":
            case "lotus_dew":
            case "peach_aura":
            case "yin_yang_swap":
            case "willow_dew":
            case "vase_shield":
            case "lotus_seal":
            case "thousand_hands":
            case "moon_veil":
            case "royal_grace":
            case "banner_command":
            case "escort_light":
            case "dragon_rain":
            case "guiding_light":
            case "jade_harmony":
            case "star_decree":
            case "royal_seal":
            case "celestial_edict":
            case "lantern_glow":
            case "salvation_chain":
            case "vow_shield":
                // Nhóm tiên thuật / Phật quang / hộ trợ: vòng hoa sen + quầng sáng
                ring(t, Math.max(2.6, Math.min(6.0, spec.radius)), 22, "END_ROD", rgb, b, 0.4);
                scatter(t, Math.max(2.0, Math.min(5.0, spec.radius)), 10, "HEART", 0xFFD6E8, b);
                spawnCoreWeaponDisplay(caster, spec, t.clone().add(0, 1.2, 0), 1.25f, 14, b, 34f);
                break;
            case "tide_wave":
            case "scale_guard":
            case "thunder_pearl":
            case "dragon_tsunami":
            case "white_dragon_sky":
                // Nhóm Long tộc / thủy hệ: vòng nước xanh + điện quang
                ring(t, Math.max(3.0, Math.min(7.0, spec.radius)), 22, "BUBBLE", rgb, b, 0.5);
                scatter(t, Math.max(2.4, Math.min(5.5, spec.radius)), 10, "ELECTRIC_SPARK", 0x9BE7FF, b);
                column(t, 3.6, 8, "END_ROD", rgb, b);
                break;
            case "fan_flame":
            case "gale_fan":
            case "flame_mountain_curse":
            case "hurricane_fire":
            case "child_fireball":
            case "fire_cart":
            case "inferno_seal":
            case "fire_prison":
            case "hell_flame_palm":
            case "death_ledger":
            case "soul_net":
            case "underworld_trial":
                // Nhóm hỏa phong / u minh: vòng lửa + khói tím
                ring(t, Math.max(2.6, Math.min(6.5, spec.radius)), 22, "FLAME", rgb, b, 0.2);
                scatter(t, Math.max(2.4, Math.min(5.0, spec.radius)), 10, "SOUL_FIRE_FLAME", 0xB56CFF, b);
                spawnCoreWeaponDisplay(caster, spec, t.clone().add(0, 1.2, 0), 1.3f, 14, b, 30f);
                break;
            case "bull_stomp":
            case "bull_roar":
            case "iron_hide":
            case "bull_quake":
            case "earth_palm":
            case "sleeve_gourd":
            case "ginseng_bless":
            case "mountain_press":
            case "sand_trap":
            case "river_guard":
            case "arhat_guard":
            case "pagoda_slam":
            case "golden_pagoda":
            case "seven_treasure":
            case "heavenly_king":
            case "jade_throne":
            case "emperor_avatar":
            case "sovereign_palm":
            case "heavenly_decree":
                // Nhóm đất/núi/tháp trấn: vòng địa chấn + khối phòng thủ
                ring(t, Math.max(3.0, Math.min(7.0, spec.radius)), 22, "CRIT", rgb, b, 0.25);
                column(t, 3.0, 8, "CLOUD", 0xC9B48A, b);
                scatter(t, Math.max(2.4, Math.min(5.0, spec.radius)), 8, "BLOCK", 0xD4C4A8, b);
                break;
            case "hound_bite":
                arc(t.clone().add(dir.clone().multiply(-0.5)), dir, side, 2.2, Math.PI / 3.0, 16, "CRIT", rgb, b, 0.15);
                scatter(t, 2.2, 8, "SMOKE", 0xD8C08A, b);
                spawnCoreWeaponDisplay(caster, spec, t.clone().add(0, 1.0, 0), 1.3f, 12, b, 24f);
                break;
            case "hound_pounce":
                line(t, dir, 3.0, 12, "SWEEP", rgb, b, 0.1);
                ring(t, 2.0, 16, "ENCHANT", rgb, b, 0.3);
                scatter(t, 2.4, 10, "FLAME", 0xFFD27A, b);
                spawnCoreWeaponDisplay(caster, spec, t.clone().add(0, 1.1, 0), 1.35f, 14, b, 32f);
                break;
            case "hound_whirlwind":
                ring(t, Math.max(3.0, Math.min(5.0, spec.radius)), 22, "CRIT", rgb, b, 0.5);
                helix(t, dir, side, up, 6.0, 24, 1.8, "SWEEP", rgb, b, true);
                scatter(t, Math.max(2.4, Math.min(4.5, spec.radius)), 10, "DUST", 0xD8C08A, b);
                spawnCoreWeaponDisplay(caster, spec, t.clone().add(0, 1.3, 0), 1.5f, 16, b, 36f);
                break;
            case "celestial_hound":
                ring(t, Math.max(4.5, Math.min(8.0, spec.radius)), 26, "END_ROD", rgb, b, 0.4);
                column(t, 6.5, 14, "FLAME", 0xFFB84B, b);
                scatter(t, Math.max(3.2, Math.min(6.0, spec.radius)), 14, "SOUL_FIRE_FLAME", rgb, b);
                spawnCoreWeaponDisplay(caster, spec, t.clone().add(0, 2.0, 0), 2.0f, 24, b, 40f);
                break;
            case "nine_string":
            case "star_array":
            case "nine_heavens":
            case "celestial_general":
            case "princess_domain":
            case "three_head_fire":
            case "ksitigarbha_vow":
                // Nhóm pháp trận / thần thông: vòng sao + vệt quầng
                ring(t, Math.max(3.0, Math.min(7.0, spec.radius)), 24, "ENCHANT", rgb, b, 0.45);
                scatter(t, Math.max(2.4, Math.min(5.5, spec.radius)), 10, "END_ROD", rgb, b);
                spawnCoreWeaponDisplay(caster, spec, t.clone().add(0, 1.6, 0), 1.5f, 18, b, 36f);
                break;
            default:
                // Mặc định: vòng tròn + quầng sáng + hạt đặc trưng để không chiêu nào bị rỗng
                ring(t, Math.max(2.2, spec.radius > 0 ? Math.min(spec.radius, 6) * 0.6 : 2.2),
                        18, "ENCHANT", rgb, b, 0.2);
                scatter(t, Math.max(2.5, spec.radius * 0.5), 10, "CRIT", rgb, b);
                break;
        }
        // Nếu chưa dùng display nào ở trên → đặt 1 core display ngay điểm va chạm (trừ khi đã có số bay chiếm chỗ)
        if (b.visualDisplaysLeft() > 0 && !"cloud".equals(shape) && !"dash_back".equals(shape)) {
            spawnCoreWeaponDisplay(caster, spec, t.clone().add(0, 1.0, 0), 1.25f, 12, b, 26f);
        }
    }

    /** P47: bỏ hoàn toàn ItemDisplay vũ khí — chỉ phát hạt (không dùng item hiển thị). */
    private void spawnCoreWeaponDisplay(Player caster, SkillSpecs.Spec spec, Location loc, float scale,
                                        int ttlTicks, Budget b, float spin) {
        // Giữ method để tương thích các nhánh gọi cũ, nhưng không tạo ItemDisplay nữa.
    }

    /** P46: Cột xoắn ốc năng lượng + tia sét trời đánh cho Ult / kỹ năng mạnh. */
    private void risingSpiralPillar(Location base, int rgb, String extra, double radius, double height, int turns, Budget b) {
        if (base == null || base.getWorld() == null) return;
        int steps = Math.min(28, Math.max(12, b.particles / 2));
        for (int i = 0; i < steps; i++) {
            double t = (double) i / Math.max(1, steps - 1);
            double a = t * Math.PI * 2.0 * turns;
            double y = t * height;
            double r = radius * (1.0 - t * 0.45);
            Location p1 = base.clone().add(Math.cos(a) * r, y, Math.sin(a) * r);
            Location p2 = base.clone().add(Math.cos(a + Math.PI) * r, y, Math.sin(a + Math.PI) * r);
            emit(p1, "DUST", 1, rgb, 0.02, 0.0, b);
            if (i % 2 == 0) emit(p2, extra, 1, rgb, 0.04, 0.01, b);
        }
    }

    private void playImpactRing(Player caster, SkillSpecs.Spec spec, Location target, int rgb, Budget b) {
        Location t = target.clone().add(0, 0.25, 0);
        boolean ult = spec.ult;
        // P48: bán kính rộng hơn + mật độ hạt dày hơn rõ rệt
        int outerPts = ult ? 48 : 32;
        double outerR = ult ? 6.0 : 3.6;
        int innerPts = ult ? 30 : 20;
        String elemExtra = accentParticleForHero(spec.hero);
        // 3 lớp sóng đồng tâm: đỏ son (rgb) + vàng nhạt (CRIT) + lớp ngoài END_ROD
        for (int i = 0; i < outerPts; i++) {
            double a = Math.PI * 2 * i / outerPts;
            Location pt = t.clone().add(Math.cos(a) * outerR, 0, Math.sin(a) * outerR);
            emitOne(pt, rgb, 0, b, elemExtra, 0.85);
        }
        for (int i = 0; i < innerPts; i++) {
            double a = -Math.PI * 2 * i / innerPts + 0.3;
            Location pt = t.clone().add(Math.cos(a) * outerR * 0.58, 0.3, Math.sin(a) * outerR * 0.58);
            emitOne(pt, rgb, 0, b, "CRIT", 0.7);
        }
        for (int i = 0; i < innerPts; i++) {
            double a = Math.PI * 2 * i / innerPts + 0.8;
            Location pt = t.clone().add(Math.cos(a) * outerR * 0.28, 0.55, Math.sin(a) * outerR * 0.28);
            emitOne(pt, 0xFFFFFF, 0, b, "END_ROD", 0.45);
        }
        // P48: Tuyệt kỹ theo từng nhóm tướng (không còn mọi tướng đều sét đánh)
        if (ult) {
            playHeroUltSignature(caster, spec, t, rgb, outerR, b);
        } else if (spec.slot == 3) {
            // P49: thay sét đánh mặc định lặp lại bằng vòng xung kích năng lượng theo màu nguyên tố tướng
            for (int i = 0; i < 16; i++) {
                double ang = Math.PI * 2 * i / 16;
                Location ringPt = t.clone().add(Math.cos(ang) * 2.4, 0.35 + (i % 3) * 0.45, Math.sin(ang) * 2.4);
                emitOne(ringPt, rgb, 0, b, "END_ROD", 0.18);
            }
            emit(t.clone().add(0, 1.0, 0), elemExtra, 14, rgb, 0.85, 0.08, b);
        }
        risingSpiralPillar(t, rgb, elemExtra, ult ? 3.2 : 2.0, ult ? 8.0 : 4.2, ult ? 3 : 2, b);
        emit(t.clone().add(0, 0.8, 0), "FLASH", ult ? 6 : 2, rgb, 0.0, 0.0, b);
        emit(t.clone().add(0, 0.5, 0), elemExtra, ult ? 26 : 12, rgb, 1.5, 0.09, b);
        scatter(t, ult ? 6.8 : 4.0, ult ? 32 : 16, "CRIT", rgb, b);
        // 3 đợt sóng mở rộng dần theo thời gian
        final Location waveLoc = t.clone();
        final int waveRgb = rgb;
        final boolean waveUlt = ult;
        final String waveExtra = elemExtra;
        Budget waveBudget = new Budget(Math.min(48, Math.max(16, b.particles)), 0, 0);
        defer(4, () -> {
            int n = waveUlt ? 32 : 20;
            double r = waveUlt ? 7.2 : 4.6;
            for (int i = 0; i < n; i++) {
                double a = Math.PI * 2 * i / n;
                Location pt = waveLoc.clone().add(Math.cos(a) * r, 0.15, Math.sin(a) * r);
                emit(pt, waveExtra, 1, waveRgb, 0.05, 0.02, waveBudget);
            }
        });
        Budget wave3 = new Budget(36, 0, 0);
        defer(9, () -> {
            int n = waveUlt ? 36 : 22;
            double r = waveUlt ? 8.6 : 5.4;
            for (int i = 0; i < n; i++) {
                double a = Math.PI * 2 * i / n + 0.4;
                Location pt = waveLoc.clone().add(Math.cos(a) * r, 0.4, Math.sin(a) * r);
                emit(pt, "DUST", 1, waveRgb, 0, 0, wave3);
            }
        });
        // Âm thanh va chạm + hitstop cho Ult
        try {
            adapter.playSound(caster, spec.impactSound, ult ? 1.0f : 0.85f, ult ? 1.35f : 1.15f + spec.slot * 0.05f);
            caster.playSound(caster.getLocation(), "tntd.skill.impact", ult ? 1.0f : 0.85f, 1.0f);
            if (ult) {
                adapter.playSound(caster, "BLOCK_ANVIL_LAND", 0.45f, 0.8f);
                adapter.playSound(caster, "ENTITY_ENDER_DRAGON_GROWL", 0.35f, 1.3f);
                caster.playSound(caster.getLocation(), "tntd.skill.ult", 1.0f, 1.0f);
                try { caster.setVelocity(caster.getVelocity().multiply(0.15)); } catch (Throwable ignored) { }
            } else if (spec.heal) {
                caster.playSound(caster.getLocation(), "tntd.skill.heal", 0.9f, 1.0f);
            } else if (spec.dash) {
                caster.playSound(caster.getLocation(), "tntd.skill.dash", 0.9f, 1.0f);
            }
        } catch (Throwable ignored) { }
    }

    /** P48: hiệu ứng Tuyệt Kỹ đặc trưng theo từng nhóm tướng — tránh mọi tướng đều gọi sét đánh. */
    private void playHeroUltSignature(Player caster, SkillSpecs.Spec spec, Location t, int rgb, double outerR, Budget b) {
        String hero = spec.hero == null ? "" : spec.hero;
        World w = t.getWorld();
        if (w == null) return;
        try {
            if (hero.contains("Tôn Ngộ Không") || hero.contains("Lục Nhĩ") || hero.contains("Hạo Thiên")) {
                // Côn Vàng đập đất: 3 tia sét + cột vàng + lắc màn hình
                for (int k = 0; k < 3; k++) {
                    Location lp = t.clone().add((k - 1) * 2.0, 0, (k % 2 == 0 ? 1.2 : -1.2));
                    w.strikeLightningEffect(lp);
                }
                for (int i = 0; i < 40; i++) {
                    double a = Math.PI * 2 * i / 40;
                    emitOne(t.clone().add(Math.cos(a) * outerR * 0.9, 1.2 + (i % 6) * 0.6, Math.sin(a) * outerR * 0.9), 0xFFD700, 0, b, "END_ROD", 0.5);
                }
            } else if (hero.contains("Na Tra") || hero.contains("Hồng Hài Nhi") || hero.contains("Phi Thiên") || hero.contains("Hàng Ma") || hero.contains("Thái Thượng")) {
                // Hỏa Long: vòng lửa + vòi rồng lửa cuộn lên trời
                for (int ring = 0; ring < 4; ring++) {
                    double r = outerR * (0.35 + ring * 0.22);
                    int n = 24;
                    for (int i = 0; i < n; i++) {
                        double a = Math.PI * 2 * i / n + ring * 0.5;
                        emit(t.clone().add(Math.cos(a) * r, 0.5 + ring * 0.8, Math.sin(a) * r), "FLAME", 1, 0xFF6A00, 0.05, 0.03, b);
                    }
                }
                emit(t.clone().add(0, 2.5, 0), "LAVA", 8, 0xFF4500, 0.4, 0.05, b);
            } else if (hero.contains("Phật") || hero.contains("Lai") || hero.contains("Quan Âm") || hero.contains("Đường Tam Tạng") || hero.contains("Địa Tạng") || hero.contains("Dao Trì") || hero.contains("Dương Ngọc Hoàn") || hero.contains("Cửu Thiên")) {
                // Kim Liên: cánh sen + ánh phật quang vòng tròn trên cao
                for (int petal = 0; petal < 8; petal++) {
                    double base = petal * Math.PI / 4;
                    for (int k = 1; k <= 6; k++) {
                        double r = outerR * 0.25 + k * outerR * 0.12;
                        double spread = (k / 6.0) * 0.35;
                        emit(t.clone().add(Math.cos(base) * r, 0.2 + k * 0.25, Math.sin(base) * r), "HEART", 1, 0xFFD700, 0.02, 0.01, b);
                        emit(t.clone().add(Math.cos(base + spread) * r, 0.4 + k * 0.2, Math.sin(base + spread) * r), "END_ROD", 1, 0xFEF3C7, 0.02, 0.01, b);
                    }
                }
                for (int i = 0; i < 36; i++) {
                    double a = Math.PI * 2 * i / 36;
                    emit(t.clone().add(Math.cos(a) * outerR * 0.6, 3.5, Math.sin(a) * outerR * 0.6), "END_ROD", 1, 0xFFD700, 0, 0, b);
                }
            } else if (hero.contains("Long") || hero.contains("Tiểu Bạch") || hero.contains("Bạch Long")) {
                // Thủy Long: xoáy nước + sét xanh
                for (int k = 0; k < 2; k++) w.strikeLightningEffect(t.clone().add((k == 0 ? 1.5 : -1.5), 0, 0));
                for (int i = 0; i < 48; i++) {
                    double a = i * 0.5;
                    double r = outerR * 0.2 + (i / 48.0) * outerR * 0.8;
                    emit(t.clone().add(Math.cos(a) * r, 0.3 + i * 0.09, Math.sin(a) * r), "WATER_SPLASH", 1, 0x38BDF8, 0.05, 0.03, b);
                    emit(t.clone().add(Math.cos(a + 2.1) * r, 0.5 + i * 0.07, Math.sin(a + 2.1) * r), "BUBBLE_POP", 1, 0x7DD3FC, 0.04, 0.02, b);
                }
            } else if (hero.contains("Bạch Cốt") || hero.contains("Diêm La") || hero.contains("Quỷ") || hero.contains("Hắc Bạch") || hero.contains("Thiết Phiến")) {
                // U Minh: linh hồn xoáy + vòng âm khí
                for (int i = 0; i < 40; i++) {
                    double a = i * 0.42;
                    double r = outerR * 0.15 + (i / 40.0) * outerR * 0.75;
                    emit(t.clone().add(Math.cos(a) * r, 0.2 + i * 0.08, Math.sin(a) * r), "SOUL", 1, 0x94A3B8, 0.06, 0.02, b);
                    if (i % 2 == 0) emit(t.clone().add(Math.cos(a + 1.5) * r, 0.4 + i * 0.06, Math.sin(a + 1.5) * r), "SCULK_SOUL", 1, 0x6D28D9, 0.05, 0.01, b);
                }
            } else if (hero.contains("Ưng") || hero.contains("Đại Bằng") || hero.contains("Thái Bạch")) {
                // Phi Ưng: lốc xoáy gió + lông vũ xoay
                for (int i = 0; i < 44; i++) {
                    double a = i * 0.4;
                    double r = outerR * 0.9 * (1 - (i / 60.0));
                    emit(t.clone().add(Math.cos(a) * r, 0.2 + i * 0.08, Math.sin(a) * r), "CLOUD", 1, 0xE0F2FE, 0.04, 0.02, b);
                    if (i % 3 == 0) emit(t.clone().add(Math.cos(a + 1.2) * r, 0.6 + i * 0.06, Math.sin(a + 1.2) * r), "SWEEP_ATTACK", 1, 0x38BDF8, 0, 0, b);
                }
            } else if (hero.contains("Dương Tiễn") || hero.contains("Dương Ngọc Hải") || hero.contains("Ngọc Hoàng") || hero.contains("Vạn Thánh") || hero.contains("Ngưu Ma") || hero.contains("Trư Bát Giới") || hero.contains("Sa Ngộ Tịnh") || hero.contains("Đấu Chiến") || hero.contains("Như Lai")) {
                // Thần Quang: vòng thần lực + 2 sét trời
                for (int k = 0; k < 2; k++) w.strikeLightningEffect(t.clone().add((k == 0 ? 2.0 : -2.0), 0, 1.0));
                for (int i = 0; i < 36; i++) {
                    double a = Math.PI * 2 * i / 36;
                    emitOne(t.clone().add(Math.cos(a) * outerR * 0.85, 1.6, Math.sin(a) * outerR * 0.85), 0xFDE68A, 0, b, "END_ROD", 0.5);
                }
            } else {
                // Mặc định: vòng cầu vồng + sao băng
                for (int i = 0; i < 32; i++) {
                    double a = Math.PI * 2 * i / 32;
                    emit(t.clone().add(Math.cos(a) * outerR, 0.6, Math.sin(a) * outerR), "CRIT", 2, rgb, 0.1, 0.05, b);
                }
            }
        } catch (Throwable ignored) { }
    }

    private void playFloatingFeedback(Player caster, SkillSpecs.Spec spec, Location target, int rgb, Budget b,
                                      double dmgNumber, double healNumber, String statusText, boolean crit, boolean dot) {
        // P47: bỏ dòng chữ hiện (TextDisplay) — đẩy phản hồi gọn vào chat ActionBar/combat layout
        if (caster == null) return;
        StringBuilder sb = new StringBuilder();
        if (dmgNumber > 0) sb.append(crit ? "§cChí mạng §f-" : "§6Sát thương §f-").append(fmt(dmgNumber));
        if (healNumber > 0) { if (sb.length() > 0) sb.append(" §8· "); sb.append("§aHồi +").append(fmt(healNumber)).append(" HP"); }
        if (statusText != null && !statusText.isEmpty()) { if (sb.length() > 0) sb.append(" §8· "); sb.append("§b").append(TextStyle.stripBold(statusText)); }
        if (sb.length() == 0) return;
        try { caster.sendActionBar(TextStyle.legacy("§8[§b" + spec.label + "§8] §f" + sb)); } catch (Throwable ignored) { }
    }

    /** P47: kéo dài hiệu ứng thêm +2s (40 ticks) theo yêu cầu chủ dự án. */
    private void playAftermath(Player caster, SkillSpecs.Spec spec, Location target, Location origin, int rgb, Budget b) {
        int duration = Math.max(40, Math.min(140, spec.aftermathTicks + 40));
        int pulses = Math.max(4, Math.min(12, duration / 8));
        int perPulse = Math.max(3, Math.min(12, Math.max(0, b.particles) / Math.max(1, pulses)));
        String key = aftermathKey(spec);
        final Location center = target.clone().add(0, 0.4, 0);
        final int finalRgb = rgb;
        final int finalPer = perPulse;
        for (int p = 1; p <= pulses; p++) {
            final int step = p;
            defer(p * (duration / pulses), () -> {
                Budget mini = new Budget(finalPer, 0, 0);
                double radius = 0.8 + step * 0.35;
                for (int i = 0; i < finalPer; i++) {
                    double a = (Math.PI * 2 * i / Math.max(1, finalPer)) + step * 0.6;
                    Location pt = center.clone().add(Math.cos(a) * radius, (i % 3) * 0.12, Math.sin(a) * radius);
                    emitOne(pt, finalRgb, 0, mini, key, 0.6);
                }
            });
        }
    }

    private static String aftermathKey(SkillSpecs.Spec spec) {
        String s = spec.shape == null ? "" : spec.shape;
        if (s.contains("fire") || s.contains("flame") || s.contains("lava") || s.contains("burn") || s.contains("meteor")) return "FLAME";
        if (s.contains("bone") || s.contains("miasma") || s.contains("soul") || s.contains("underworld") || s.contains("hell") || s.contains("death") || s.contains("vow")) return "SOUL";
        if (s.contains("heal") || s.contains("petal") || s.contains("flower") || s.contains("celestial") || s.contains("buddha") || s.contains("halo") || s.contains("kasaya") || s.contains("lotus") || s.contains("peach") || s.contains("royal") || s.contains("empress") || s.contains("jade") || s.contains("lantern") || s.contains("star") || s.contains("salvation") || s.contains("escort") || s.contains("guiding")) return "HEART";
        if (s.contains("cloud") || s.contains("dash") || s.contains("tide") || s.contains("dragon") || s.contains("white_dragon")) return "CLOUD";
        return "SMOKE";
    }

    private static String fmt(double v) {
        if (!Double.isFinite(v)) return "0";
        if (Math.abs(v - Math.rint(v)) < 0.05) return String.valueOf((long) Math.rint(v));
        return String.format(Locale.ROOT, "%.1f", v);
    }

    /** P47: bỏ hoàn toàn dòng chữ bay (TextDisplay). */
    public void floatingText(Player caster, Location loc, String legacyText) {
        // Không tạo TextDisplay nữa theo yêu cầu P47 (hiệu ứng chỉ dùng hạt).
    }

    /** Telegraph đỏ trên mặt đất 0.6–0.9s cho mọi Tuyệt Kỹ (21_ §1.4). */
    public void playTelegraph(Player caster, SkillSpecs.Spec spec, Location center) {
        if (caster == null || spec == null || center == null || !vfxEnabled(caster)) return;
        int ticks = Math.max(SkillSpecs.ULT_TELEGRAPH_MIN_TICKS, Math.min(SkillSpecs.ULT_TELEGRAPH_MAX_TICKS, spec.telegraphTicks));
        float radius = (float) Math.max(2.0, Math.min(8.0, spec.radius > 0 ? spec.radius : 4.0));
        int steps = Math.max(2, ticks / 3);
        for (int s = 0; s < steps; s++) {
            final int step = s;
            defer(s * 3, () -> {
                Location loc = center.clone().add(0, 0.1, 0);
                Budget mini = new Budget(18, 0, 0);
                int pts = 16;
                double r = radius * (0.35 + 0.65 * step / Math.max(1, steps - 1));
                for (int i = 0; i < pts; i++) {
                    double a = Math.PI * 2 * i / pts + step * 0.15;
                    Location pt = loc.clone().add(Math.cos(a) * r, 0, Math.sin(a) * r);
                    emit(pt, "DUST", 1, 0xFF2D2D, 0, 0, mini);
                }
                // Bán kính thực (tới 20m cho Đấu Chiến Thắng Phật) hiển thị bằng vòng chỉ dẫn ngoài
                if (spec.maxRadius > 0) {
                    double outer = Math.max(6.0, Math.min(spec.maxRadius, 10.0));
                    if (outer > 8.0) {
                        int outerPts = 20;
                        for (int i = 0; i < outerPts; i++) {
                            double a = Math.PI * 2 * i / outerPts;
                            Location pt = loc.clone().add(Math.cos(a) * outer, 0, Math.sin(a) * outer);
                            emit(pt, "REDSTONE", 1, 0xFF5A2A, 0, 0, mini);
                        }
                    }
                }
            });
        }
        try {
            adapter.playSound(caster, "BLOCK_BELL_USE", 0.9f, 0.8f);
            adapter.sendTitle(caster, "§c⚠ " + spec.label, "§7Báo trước " + String.format(Locale.ROOT, "%.1f", ticks / 20.0) + "s — tránh vùng đỏ!", 0, ticks, 6);
        } catch (Throwable ignored) { }
    }

    // ===================== COMPAT WRAPPER CHO CODE CŨ =====================

    /** @deprecated giữ tương thích; engine mới gọi playSkill5Layers(). */
    @Deprecated
    public void windup(Player caster, int rgb) {
        // Không phát trùng lặp khi SkillService đã gọi playSkill5Layers; giữ no-op an toàn.
    }

    /** @deprecated giữ tương thích; engine mới gọi playSkill5Layers(). */
    @Deprecated
    public void cast(Player caster, String hero, int slotOneBased) {
        if (caster == null) return;
        SkillSpecs.Spec spec = SkillSpecs.byHeroSlot(hero, slotOneBased);
        if (spec == null) return;
        Budget b = new Budget(40, 1, 0);
        playSigil(caster, spec, caster.getLocation(), heroColor(hero), b);
    }

    /** @deprecated giữ tương thích; engine mới gọi playSkill5Layers(). */
    @Deprecated
    public void impact(Player caster, String hero, int slotOneBased, Location target) {
        if (caster == null) return;
        SkillSpecs.Spec spec = SkillSpecs.byHeroSlot(hero, slotOneBased);
        if (spec == null) return;
        Budget b = new Budget(48, 1, 0);
        Location loc = target == null ? caster.getLocation() : target;
        playImpactRing(caster, spec, loc, heroColor(hero), b);
    }

    // ===================== PHÁP TƯỚNG (ItemDisplay, bậc 7+) =====================

    private Entity spawnDisplayPart(Player p, Location loc, ItemStack itemStack, float scale) {
        return null;
    }

    /** P47: bỏ hoàn toàn Pháp Tướng ItemDisplay — chỉ giữ hạt hiệu ứng bao quanh theo cảnh giới. */
    public void showPhapTuong(Player p, String hero) {
        if (p == null) return;
        int curRank = plugin.rpg().get(p).rank;
        if (curRank < 8) return;
        int rgb = heroColor(hero);
        try {
            Budget mini = new Budget(18, 0, 0);
            Location center = p.getLocation().add(0, 1.2, 0);
            for (int i = 0; i < 12; i++) {
                double a = Math.PI * 2 * i / 12.0 + (System.currentTimeMillis() % 2000) / 320.0;
                emitOne(center.clone().add(Math.cos(a) * 1.1, Math.sin(a * 2) * 0.4, Math.sin(a) * 1.1), rgb, 0, mini, "END_ROD", 0.3);
            }
        } catch (Throwable ignored) { }
    }

    public void removePhapTuong(UUID uuid) {
        TaskLite task = phapTuongTasks.remove(uuid);
        if (task != null) { try { task.task.cancel(); } catch (Throwable ignored) { } }
        List<Entity> parts = phapTuong.remove(uuid);
        if (parts != null) {
            for (Entity d : parts) { try { if (d != null) d.remove(); } catch (Throwable ignored) { } }
        }
    }

    public void removeAllPhapTuong() {
        for (TaskLite task : phapTuongTasks.values()) {
            try { task.task.cancel(); } catch (Throwable ignored) { }
        }
        phapTuongTasks.clear();
        for (List<Entity> parts : phapTuong.values()) {
            for (Entity d : parts) { try { if (d != null) d.remove(); } catch (Throwable ignored) { } }
        }
        phapTuong.clear();
    }

    public int phapTuongCount() {
        int n = 0;
        for (List<Entity> parts : phapTuong.values()) if (parts != null) n += parts.size();
        return n;
    }

    /** Dọn mọi entity VFX/Pháp Tướng còn sót (gọi lúc enable để restart sạch). */
    public void cleanupLeftovers() {
        try {
            for (World w : Bukkit.getWorlds()) {
                for (Entity e : new ArrayList<>(w.getEntities())) {
                    if (e.getScoreboardTags().contains(TAG_PHAPTUONG) || e.getScoreboardTags().contains(TAG_VFX)) {
                        e.remove();
                        continue;
                    }
                    // Dọn TextDisplay rỗng bị kẹt do lỗi cũ (không có text) nếu không phải decor NPC
                    if (e.getType().name().equals("TEXT_DISPLAY") && !e.getScoreboardTags().contains("phong_npc_deco")) {
                        try {
                            Object txt = e.getClass().getMethod("getText").invoke(e);
                            String plain = String.valueOf(txt).replaceAll("§.", "").trim();
                            if (plain.isEmpty() && e.getLocation().getY() < 145.0) e.remove();
                        } catch (Throwable ignored) { }
                    }
                }
            }
        } catch (Throwable ignored) { }
    }
}
