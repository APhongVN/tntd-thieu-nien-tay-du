package vn.tntd.rpg;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import vn.aphongvn.phong.api.CultivationService;
import vn.aphongvn.phong.api.EconomyService;
import vn.aphongvn.phong.api.ModuleDataService;
import vn.aphongvn.phong.api.PlatformAdapter;
import vn.aphongvn.phong.api.SidebarService;
import vn.aphongvn.phong.api.event.PhongRankUpEvent;
import vn.aphongvn.phong.api.event.PhongXpGainEvent;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Dịch vụ tu vi PhongRpg (P47): 15 bậc × 9 tầng, đột phá phải đứng yên 3 giây,
 * tốn Linh Thạch, hao 50% HP & 50% Mana; sau đột phá nhận ưu đãi riêng theo cảnh giới.
 */
public final class RpgService implements CultivationService {

    private static final String MODULE = "rpg";

    private final PhongRpgPlugin plugin;
    private final PlatformAdapter adapter;
    private final ModuleDataService data;
    private final EconomyService economy;
    private final SidebarService sidebar;
    private final Map<UUID, RpgProfile> profiles = new ConcurrentHashMap<>();
    private final Map<UUID, Long> breakthroughGuard = new ConcurrentHashMap<>();
    /** P47: người chơi đang trong 3 giây đứng yên chuẩn bị đột phá. */
    private final Map<UUID, PendingBreakthrough> pendingBreakthrough = new ConcurrentHashMap<>();

    private static final class PendingBreakthrough {
        final long startedAt;
        final double x, y, z;
        final String world;
        PendingBreakthrough(long startedAt, double x, double y, double z, String world) {
            this.startedAt = startedAt; this.x = x; this.y = y; this.z = z; this.world = world;
        }
    }

    public RpgService(PhongRpgPlugin plugin, PlatformAdapter adapter, ModuleDataService data, EconomyService economy) {
        this.plugin = plugin;
        this.adapter = adapter;
        this.data = data;
        this.economy = economy;
        SidebarService sb = null;
        try { sb = Bukkit.getServicesManager().load(SidebarService.class); } catch (Throwable ignored) { }
        this.sidebar = sb;
    }

    public RpgProfile get(UUID uuid) {
        return profiles.computeIfAbsent(uuid, k -> {
            String json = data.get(k, MODULE);
            return json == null ? new RpgProfile() : RpgProfile.fromJson(json);
        });
    }

    public RpgProfile get(Player p) { return get(p.getUniqueId()); }

    /** P48: lấy profile hiện có của người chơi (không tạo mới hồ sơ trống). */
    public RpgProfile getOrCreate(Player p) { return load(p); }

    public RpgProfile load(Player p) {
        UUID id = p.getUniqueId();
        String json = data.get(id, MODULE);
        RpgProfile pr = json == null ? new RpgProfile() : RpgProfile.fromJson(json);
        profiles.put(id, pr);
        applyModifiers(p, pr);
        return pr;
    }

    public void save(Player p) {
        RpgProfile pr = profiles.get(p.getUniqueId());
        if (pr != null) data.put(p.getUniqueId(), MODULE, pr.toJson());
    }

    public void save(UUID id) {
        RpgProfile pr = profiles.get(id);
        if (pr != null) data.put(id, MODULE, pr.toJson());
    }

    public void saveAndFlush(UUID id) {
        RpgProfile pr = profiles.get(id);
        if (pr != null) data.putAndFlush(id, MODULE, pr.toJson());
    }

    public void unload(Player p) {
        save(p);
        profiles.remove(p.getUniqueId());
        breakthroughGuard.remove(p.getUniqueId());
        pendingBreakthrough.remove(p.getUniqueId());
    }

    @Override public int rankOf(UUID player) { return get(player).rank; }
    @Override public int stageOf(UUID player) { return get(player).stage; }
    @Override public int stepOf(UUID player) { return get(player).step(); }
    @Override public long xpOf(UUID player) { return get(player).xp; }
    @Override public String rankName(int rank) { return HeroCatalog.rankName(rank); }
    @Override public String heroOf(UUID player) { return get(player).hero; }

    public RaceCatalog.RaceType raceTypeOf(UUID player) {
        RpgProfile pr = get(player);
        if (pr.race != null && !pr.race.isBlank()) return RaceCatalog.resolve(pr.race);
        if (pr.hero != null && !pr.hero.isBlank()) return RaceCatalog.fromHeroRace(HeroCatalog.raceOf(pr.hero));
        return RaceCatalog.RaceType.NHAN;
    }
    @Override public String raceOf(UUID player) {
        return raceTypeOf(player).display;
    }

    public static final class RaceChangeResult {
        public final boolean success;
        public final String message;
        RaceChangeResult(boolean success, String message) { this.success = success; this.message = message; }
    }

    public RaceChangeResult selectRace(Player p, String rawRace) {
        return buyOrSelectRace(p, rawRace);
    }

    public RaceChangeResult buyOrSelectRace(Player p, String rawRace) {
        if (p == null) return new RaceChangeResult(false, "Không xác định được người chơi.");
        RaceCatalog.RaceType race = RaceCatalog.resolve(rawRace);
        RpgProfile pr = get(p);
        if (!pr.ownsRace(race.key)) {
            if (race.price > 0) {
                if (economy == null || !economy.isVaultAvailable()) {
                    return new RaceChangeResult(false, "Kinh tế (Vault) chưa sẵn sàng. Thử lại sau.");
                }
                EconomyService.Result pay = economy.withdraw(p.getUniqueId(), race.price, "mua_toc_" + race.key);
                if (!pay.isSuccess()) {
                    return new RaceChangeResult(false, "Không đủ Linh Thạch để mua " + race.display
                            + " (cần " + race.price + " Linh Thạch).");
                }
                notifyEconomySink("race_buy", race.price);
            }
            pr.ownRace(race.key);
        }
        RaceCatalog.RaceType old = raceTypeOf(p.getUniqueId());
        pr.race = race.key;
        saveAndFlush(p.getUniqueId());
        applyModifiers(p, pr);
        refreshSidebar(p);
        if (old == race) return new RaceChangeResult(true, "Bạn đang kích hoạt " + race.display + " — " + race.bonus + ".");
        return new RaceChangeResult(true, "Đã kích hoạt " + race.display + " — " + race.bonus + ".");
    }

    /** P47 (M4-03): mua Tộc Lệnh vật phẩm (bán được trên /ah, chuột phải tay để kích hoạt). */
    public RaceChangeResult buyRaceToken(Player p, String rawRace) {
        if (p == null) return new RaceChangeResult(false, "Không xác định được người chơi.");
        RaceCatalog.RaceType race = RaceCatalog.resolve(rawRace);
        RpgProfile pr = get(p);
        if (pr.ownsRace(race.key)) return new RaceChangeResult(false, "Bạn đã sở hữu " + race.display + " — dùng /toc để kích hoạt.");
        if (race.price > 0) {
            if (economy == null || !economy.isVaultAvailable()) {
                return new RaceChangeResult(false, "Kinh tế (Vault) chưa sẵn sàng. Thử lại sau.");
            }
            EconomyService.Result pay = economy.withdraw(p.getUniqueId(), race.price, "mua_toc_lenh_" + race.key);
            if (!pay.isSuccess()) {
                return new RaceChangeResult(false, "Không đủ Linh Thạch để mua Tộc Lệnh " + race.display
                        + " (cần " + race.price + " Linh Thạch).");
            }
            notifyEconomySink("race_buy", race.price);
        }
        try {
            if (plugin.heroItems() == null) return new RaceChangeResult(false, "Hệ thống vật phẩm chưa sẵn sàng.");
            ItemStack left = plugin.heroItems().giveRaceToken(p, race);
            if (left != null) {
                if (economy != null) economy.deposit(p.getUniqueId(), race.price, "hoan_tien_toc_loi_tui");
                return new RaceChangeResult(false, "Túi đồ đã đầy — đã hoàn Linh Thạch, hãy dọn chỗ trống.");
            }
            return new RaceChangeResult(true, "Đã mua §eTộc Lệnh " + race.display + "§f! Chuột phải trên tay để kích hoạt hoặc bán tại /ah.");
        } catch (Throwable t) {
            if (economy != null && race.price > 0) {
                try { economy.deposit(p.getUniqueId(), race.price, "hoan_tien_toc_loi"); } catch (Throwable ignored) { }
            }
            return new RaceChangeResult(false, "Lỗi khi tạo Tộc Lệnh — đã hoàn tiền.");
        }
    }

    /** P47: Kích hoạt tộc từ vật phẩm Tộc Lệnh (bán/trade được trên /ah). */
    public RaceChangeResult activateRaceFromToken(Player p, String raceKey, ItemStack hand) {
        if (p == null || hand == null) return new RaceChangeResult(false, "Cần cầm vật phẩm Tộc Lệnh trên tay.");
        RaceCatalog.RaceType race = RaceCatalog.resolve(raceKey);
        int amt = hand.getAmount();
        if (amt <= 1) p.getInventory().setItemInMainHand(null);
        else hand.setAmount(amt - 1);
        RpgProfile pr = get(p);
        pr.ownRace(race.key);
        pr.race = race.key;
        saveAndFlush(p.getUniqueId());
        applyModifiers(p, pr);
        refreshSidebar(p);
        return new RaceChangeResult(true, "Đã kích hoạt Tộc Lệnh: " + race.display + " — " + race.bonus + ".");
    }

    @Override public String questOf(UUID player) {
        try {
            var world = Bukkit.getPluginManager().getPlugin("PhongWorld");
            Player p = Bukkit.getPlayer(player);
            if (world != null && p != null) {
                Object q = world.getClass().getMethod("quests").invoke(world);
                Object v = q.getClass().getMethod("shortProgress", Player.class).invoke(q, p);
                if (v != null) return String.valueOf(v);
            }
        } catch (Throwable ignored) { }
        return "Trung Tâm · Ngày 0/3";
    }
    @Override public String eventOf(UUID player) {
        try {
            var world = Bukkit.getPluginManager().getPlugin("PhongWorld");
            if (world != null) {
                Object v = world.getClass().getMethod("eventShort").invoke(world);
                if (v != null) return String.valueOf(v);
            }
        } catch (Throwable ignored) { }
        return "Chưa có";
    }

    public void applyModifiers(Player p, RpgProfile pr) {
        int bonusRanks = Math.max(0, pr.rank - 1);
        boolean hideStats = pr.rank >= 14;
        double healthBonus = hideStats ? 0.0 : Math.min(28.0, bonusRanks * plugin.getConfig().getDouble("bonuses.health-per-rank", 2.0));
        double damageBonus = hideStats ? 0.0 : Math.min(28.0, bonusRanks * plugin.getConfig().getDouble("bonuses.damage-percent-per-rank", 2.0) / 100.0);
        try {
            adapter.removeKeyedAttributeModifier(p, "max_health", "rpg_rank_health");
            adapter.removeKeyedAttributeModifier(p, "attack_damage", "rpg_rank_damage");
            adapter.removeKeyedAttributeModifier(p, "max_health", "rpg_race_health");
            adapter.removeKeyedAttributeModifier(p, "armor", "rpg_race_armor");
            adapter.removeKeyedAttributeModifier(p, "movement_speed", "rpg_race_speed");
            adapter.removeKeyedAttributeModifier(p, "attack_damage", "rpg_race_damage");
            adapter.removeKeyedAttributeModifier(p, "attack_speed", "rpg_race_attack_speed");
            if (bonusRanks > 0 && !hideStats) {
                adapter.setKeyedAttributeModifier(p, "max_health", "rpg_rank_health", healthBonus, 0);
                adapter.setKeyedAttributeModifier(p, "attack_damage", "rpg_rank_damage", damageBonus, 1);
            }
            RaceCatalog.RaceType race = raceTypeOf(p.getUniqueId());
            switch (race) {
                case YEU -> adapter.setKeyedAttributeModifier(p, "attack_damage", "rpg_race_damage", 0.04, 1);
                case TIEN -> adapter.setKeyedAttributeModifier(p, "movement_speed", "rpg_race_speed", 0.05, 1);
                case PHAT -> adapter.setKeyedAttributeModifier(p, "max_health", "rpg_race_health", 2.0, 0);
                case LONG -> adapter.setKeyedAttributeModifier(p, "armor", "rpg_race_armor", 2.0, 0);
                case THAN -> adapter.setKeyedAttributeModifier(p, "attack_speed", "rpg_race_attack_speed", 0.04, 1);
                case QUY -> adapter.setKeyedAttributeModifier(p, "attack_damage", "rpg_race_damage", 1.5, 0);
                default -> { }
            }
        } catch (Throwable t) {
            plugin.getLogger().warning("applyModifiers lỗi: " + t);
        }
    }

    public double outgoingDamageBonus(Player p) {
        RpgProfile pr = get(p);
        int bonusRanks = Math.max(0, pr.rank - 1);
        return Math.min(28, bonusRanks * plugin.getConfig().getDouble("bonuses.damage-percent-per-rank", 2.0)) / 100.0;
    }

    private int applyXpMultipliers(Player p, int rawAmount) {
        double mult = 1.0;
        try {
            if (raceTypeOf(p.getUniqueId()) == RaceCatalog.RaceType.NHAN) mult *= 1.05;
        } catch (Throwable ignored) { }
        try {
            var craft = Bukkit.getPluginManager().getPlugin("PhongCraft");
            if (craft != null) {
                Object v = craft.getClass().getMethod("xpBoostMultiplier", Player.class).invoke(craft, p);
                if (v instanceof Number) mult *= ((Number) v).doubleValue();
            }
        } catch (Throwable ignored) { }
        try {
            var skills = Bukkit.getPluginManager().getPlugin("PhongSkills");
            if (skills != null) {
                Object v = skills.getClass().getMethod("allyXpBonusFor", Player.class).invoke(skills, p);
                if (v instanceof Number) mult *= (1.0 + ((Number) v).doubleValue());
            }
        } catch (Throwable ignored) { }
        try {
            if (plugin != null && plugin.core() != null && plugin.core().sects() != null) {
                mult *= plugin.core().sects().xpMultiplier(p);
            }
        } catch (Throwable ignored) { }
        try {
            var world = Bukkit.getPluginManager().getPlugin("PhongWorld");
            if (world != null) {
                Object ex = world.getClass().getMethod("extra").invoke(world);
                if (ex != null) {
                    Object feast = ex.getClass().getMethod("feastMultiplier", Player.class).invoke(ex, p);
                    if (feast instanceof Number) mult *= ((Number) feast).doubleValue();
                    Object meteor = ex.getClass().getMethod("meteorMultiplier", Player.class).invoke(ex, p);
                    if (meteor instanceof Number) mult *= ((Number) meteor).doubleValue();
                }
            }
        } catch (Throwable ignored) { }
        return (int) Math.max(1L, Math.round(rawAmount * mult));
    }

    private void notifyEconomySink(String type, long amount) {
        if (amount <= 0) return;
        try {
            var ecoPlugin = Bukkit.getPluginManager().getPlugin("PhongEconomy");
            if (ecoPlugin == null) return;
            Object f = ecoPlugin.getClass().getMethod("faucet").invoke(ecoPlugin);
            f.getClass().getMethod("recordSink", String.class, int.class)
                    .invoke(f, type, (int) Math.min(Integer.MAX_VALUE, amount));
        } catch (Throwable ignored) { }
    }

    public int addXp(Player p, int rawAmount, String source) {
        if (p == null || rawAmount <= 0) return 0;
        RpgProfile pr = get(p);
        if (pr.atMaxStep()) return 0;
        rawAmount = applyXpMultipliers(p, rawAmount);

        PhongXpGainEvent event = new PhongXpGainEvent(p, rawAmount, source);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) return 0;
        int amount = event.getAmount();
        if (amount <= 0) return 0;

        XpCarryLogic.Result res = XpCarryLogic.apply(pr, amount);
        int gained = res.gained;
        for (XpCarryLogic.RankUp ru : res.rankUps) {
            plugin.getLogger().info("[PhongRpg] " + p.getName() + " lên " + pr.rank + "." + pr.stage
                    + " (bước " + ru.newStep + ")");
            Bukkit.getPluginManager().callEvent(new PhongRankUpEvent(p, ru.oldRank, ru.newRank, ru.oldStep, ru.newStep, false));
            plugin.playStageUpEffect(p);
        }
        save(p);
        refreshSidebar(p);
        if (gained > 0) {
            plugin.msg(p, "§7✦ Tu vi: §f" + pr.xp + "/" + pr.requiredXp()
                    + " §7· " + source + " §a+" + gained);
        }
        if (pr.waitingBreakthrough() && pr.xp >= pr.requiredXp()) {
            try {
                Component note = Component.text("§6[TNTD] §aBạn đã đủ tu vi! Bấm vào đây hoặc gõ §e/dotpha §ađể đột phá (cần đứng yên 3 giây).")
                        .clickEvent(net.kyori.adventure.text.event.ClickEvent.runCommand("/dotpha"));
                p.sendMessage(vn.aphongvn.phong.api.TextStyle.plainStyle(note));
            } catch (Throwable ignored) { }
        }
        return gained;
    }

    public void setTotalProgress(RpgProfile pr, long totalXp) {
        long total = Math.max(0L, totalXp);
        long[] pos = ProgressionMath.positionForTotalXp(total);
        pr.rank = (int) pos[0];
        pr.stage = (int) pos[1];
        pr.xp = pos[2];
        pr.totalXp = total;
    }

    public static final class BreakthroughResult {
        public final boolean success;
        public final String message;
        public final int chance;
        public final long cost;
        public final long penalty;
        public final boolean started;
        BreakthroughResult(boolean success, String message, int chance, long cost, long penalty) {
            this(success, message, chance, cost, penalty, false);
        }
        BreakthroughResult(boolean success, String message, int chance, long cost, long penalty, boolean started) {
            this.success = success; this.message = message; this.chance = chance;
            this.cost = cost; this.penalty = penalty; this.started = started;
        }
    }

    private boolean acquireGuard(UUID id) {
        long now = System.currentTimeMillis();
        Long last = breakthroughGuard.get(id);
        if (last != null && now - last < 1500L) return false;
        breakthroughGuard.put(id, now);
        return true;
    }

    /**
     * P47: Đột phá 3 giai đoạn — kiểm tra điều kiện, bắt đầu 3 giây đứng yên bất động,
     * rồi mới trừ Linh Thạch, hao 50% HP/Mana và roll kết quả.
     */
    public BreakthroughResult breakthrough(Player p) {
        RpgProfile pr = get(p);
        if (pr.atMaxStep()) {
            return new BreakthroughResult(false, "Bạn đã đạt cảnh giới tối đa (§6Sáng Thế 9/9§f).", 0, 0, 0);
        }
        if (!pr.waitingBreakthrough()) {
            return new BreakthroughResult(false, "Bạn chưa ở tầng 9 — chưa thể đột phá.", 0, 0, 0);
        }
        long req = pr.requiredXp();
        if (pr.xp < req) {
            return new BreakthroughResult(false, "Cần đủ XP tầng hiện tại (" + pr.xp + "/" + req + ").", 0, 0, 0);
        }
        if (pendingBreakthrough.containsKey(p.getUniqueId())) {
            return new BreakthroughResult(false, "Bạn đang trong quá trình tụ linh khí đột phá — hãy đứng yên!", 0, 0, 0);
        }
        int rank = pr.rank;
        long cost = ProgressionMath.breakthroughCost(rank);
        if (economy == null || !economy.isVaultAvailable()) {
            return new BreakthroughResult(false, "Kinh tế (Vault) chưa sẵn sàng. Thử lại sau.", 0, cost, 0);
        }
        if (economy.getBalance(p.getUniqueId()) < cost) {
            return new BreakthroughResult(false, "Không đủ Linh Thạch để đột phá (cần " + cost + ").", 0, cost, 0);
        }
        final int flatSeconds = 3;
        LocationProxy loc = LocationProxy.of(p);
        PendingBreakthrough pb = new PendingBreakthrough(System.currentTimeMillis(), loc.x, loc.y, loc.z, loc.world);
        pendingBreakthrough.put(p.getUniqueId(), pb);
        try { adapter.sendTitle(p, "§6✦ TỤ LINH KHÍ ĐỘT PHÁ ✦", "§eHãy đứng yên trong 3 giây...", 5, 65, 10); } catch (Throwable ignored) { }
        adapter.playSound(p, "BLOCK_BEACON_ACTIVATE", 1f, 1.2f);
        // Particle cột sáng nhẹ trong 3 giây
        for (int t = 0; t < flatSeconds * 20; t += 4) {
            final int tick = t;
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (!p.isOnline() || pendingBreakthrough.get(p.getUniqueId()) != pb) return;
                double ang = Math.PI * 2 * ((tick % 20) / 20.0);
                for (int i = 0; i < 8; i++) {
                    double a = Math.PI * 2 * i / 8.0 + ang;
                    Location pt = p.getLocation().add(Math.cos(a) * 1.1, (tick % 20) / 20.0 * 1.5, Math.sin(a) * 1.1);
                    try { p.getWorld().spawnParticle(org.bukkit.Particle.END_ROD, pt, 1, 0, 0, 0, 0.01); } catch (Throwable ignored) { }
                }
            }, t);
        }
        Bukkit.getScheduler().runTaskLater(plugin, () -> finishSlippedBreakthrough(p, pb), flatSeconds * 20L);
        return new BreakthroughResult(true, "Đã bắt đầu đột phá — hãy đứng yên trong 3 giây!", 0, cost, 0, true);
    }

    private static final class LocationProxy {
        final double x, y, z; final String world;
        LocationProxy(double x, double y, double z, String world) { this.x = x; this.y = y; this.z = z; this.world = world; }
        static LocationProxy of(Player p) {
            org.bukkit.Location l = p.getLocation();
            return new LocationProxy(l.getX(), l.getY(), l.getZ(), l.getWorld() == null ? "" : l.getWorld().getName());
        }
    }

    private void finishSlippedBreakthrough(Player p, PendingBreakthrough pb) {
        if (pendingBreakthrough.get(p.getUniqueId()) != pb) return;
        pendingBreakthrough.remove(p.getUniqueId());
        if (!p.isOnline()) return;
        LocationProxy now = LocationProxy.of(p);
        boolean moved = !pb.world.equals(now.world)
                || Math.sqrt(Math.pow(now.x - pb.x, 2) + Math.pow(now.y - pb.y, 2) + Math.pow(now.z - pb.z, 2)) > 0.6;
        if (moved) {
            plugin.msg(p, "§c✕ Đột phá bị hủy vì bạn đã di chuyển trong 3 giây!");
            try { adapter.playSound(p, "ENTITY_VILLAGER_NO", 1f, 1f); } catch (Throwable ignored) { }
            return;
        }
        RpgProfile pr = get(p);
        if (pr.atMaxStep() || !pr.waitingBreakthrough()) return;
        int rank = pr.rank;
        long cost = ProgressionMath.breakthroughCost(rank);
        int chance = ProgressionMath.breakthroughChance(rank, pr.fails);
        if (!acquireGuard(p.getUniqueId())) return;
        if (pr.xp < pr.requiredXp()) {
            plugin.msg(p, "§cKhông đủ XP để hoàn tất đột phá.");
            return;
        }
        EconomyService.Result pay = economy.withdraw(p.getUniqueId(), cost, "dotpha_rank_" + rank);
        if (!pay.isSuccess()) {
            plugin.msg(p, "§cKhông đủ Linh Thạch để đột phá (cần " + cost + ").");
            return;
        }
        notifyEconomySink("breakthrough", cost);
        // P47: hao 50% HP và 50% Mana
        double maxHp = p.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH) != null
                ? p.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH).getValue() : 20.0;
        p.setHealth(Math.max(1.0, maxHp * 0.5));
        try {
            var ps = Bukkit.getPluginManager().getPlugin("PhongSkills");
            if (ps != null) {
                Object mana = ps.getClass().getMethod("mana").invoke(ps);
                if (mana != null) {
                    double cur = ((Number) mana.getClass().getMethod("current", Player.class).invoke(mana, p)).doubleValue();
                    mana.getClass().getMethod("set", Player.class, double.class).invoke(mana, p, cur * 0.5);
                }
            }
        } catch (Throwable ignored) { }

        double roll = Math.random() * 100.0;
        int oldRank = pr.rank;
        int oldStep = pr.step();
        if (roll < chance) {
            pr.rank = rank + 1;
            pr.stage = 1;
            pr.xp = 0;
            pr.fails = 0;
            pr.breakthroughs++;
            int newRank = pr.rank;
            applyModifiers(p, pr);
            grantRealmReward(p, newRank);
            Bukkit.getPluginManager().callEvent(new PhongRankUpEvent(p, oldRank, pr.rank, oldStep, pr.step(), true));
            plugin.playBreakthroughSuccess(p, newRank);
            save(p);
            refreshSidebar(p);
            plugin.msg(p, "§a✔ Đột phá thành công! Cảnh giới mới: §f" + HeroCatalog.rankName(newRank)
                    + " §7(Bậc " + newRank + "/" + ProgressionMath.RANKS + ")");
        } else {
            long penalty = ProgressionMath.failPenaltyXp(pr.step());
            pr.xp = Math.max(0L, pr.xp - penalty);
            pr.fails++;
            plugin.playBreakthroughFail(p);
            save(p);
            refreshSidebar(p);
            plugin.msg(p, "§c✘ Đột phá thất bại! Mất " + penalty + " XP, tỉ lệ lần sau: "
                    + ProgressionMath.breakthroughChance(rank, pr.fails) + "%");
        }
    }

    /** P47: sau mỗi lần đột phá thành công, mỗi cảnh giới mở một ưu đãi riêng. */
    private void grantRealmReward(Player p, int newRank) {
        int lt = newRank * 150;
        if (economy != null) economy.deposit(p.getUniqueId(), lt, "dotpha_reward_rank_" + newRank);
        String perk;
        switch (newRank) {
            case 2: perk = "mở kho 2 túi"; break;
            case 3: perk = "mở kho 3 túi"; break;
            case 4: perk = "mở kho 4 túi & tăng chỉ số mạnh hơn"; break;
            case 5: perk = "mở kho 5 túi"; break;
            case 6: perk = "mở khóa lệnh /fly (bay ngoài vùng PvP)"; break;
            case 7: perk = "mở kho 10 túi & nhận kit bậc 7"; break;
            case 8: perk = "mở khóa lệnh /heal hồi đầy máu"; break;
            case 9: perk = "mở khóa lệnh /feed & kit bậc 9"; break;
            case 10: perk = "mở kho 16 túi"; break;
            case 11: perk = "mở khóa bản đồ Địa Phủ (bậc 11)"; break;
            case 12: perk = "mở khóa lệnh /repair sửa đồ"; break;
            case 13: perk = "mở khóa lệnh /buff & bay cả khu PvP"; break;
            case 14: perk = "mở kho 40 túi & nhận kit bậc 14"; break;
            case 15: perk = "đạt cảnh giới tối thượng Sáng Thế — kho 50 túi & uy quyền tuyệt đối"; break;
            default: perk = "mở kho 1 túi";
        }
        p.giveExpLevels(3);
        p.getInventory().addItem(new ItemStack(org.bukkit.Material.GOLDEN_APPLE, 2));
        plugin.msg(p, "§6✦ Thưởng đột phá " + HeroCatalog.rankName(newRank) + ": §e+" + lt
                + " Linh Thạch §8· §e2 Táo Vàng §8· §b" + perk + "§f!");
    }

    private void refreshSidebar(Player p) {
        try { if (sidebar != null) sidebar.refresh(p); } catch (Throwable ignored) { }
    }

    public static final class HeroChangeResult {
        public final boolean success;
        public final String message;
        public final boolean confirmedNeeded;
        HeroChangeResult(boolean success, String message, boolean confirmedNeeded) {
            this.success = success; this.message = message; this.confirmedNeeded = confirmedNeeded;
        }
    }

    public static final class HeroPurchaseResult {
        public final boolean success;
        public final boolean alreadyOwned;
        public final String hero;
        public final long price;
        public final String message;
        HeroPurchaseResult(boolean success, boolean alreadyOwned, String hero, long price, String message) {
            this.success = success; this.alreadyOwned = alreadyOwned; this.hero = hero;
            this.price = price; this.message = message;
        }
    }

    public boolean grantStarterIfNeeded(Player p, RpgProfile pr) {
        if (p == null || pr == null || pr.starterGranted) return false;
        pr.starterGranted = true;
        saveAndFlush(p.getUniqueId());
        try {
            if (plugin.heroItems() != null) {
                plugin.heroItems().giveStarterFlagIfMissing(p);
                plugin.heroItems().ensureCompass(p);
            }
        } catch (Throwable t) { }
        return true;
    }

    public boolean ownsHero(UUID id, String rawHero) {
        String hero = HeroCatalog.resolveHero(rawHero);
        if (hero == null) return false;
        return get(id).owns(hero);
    }

    /** P48 (PLAYER-08): hoàn tiền khi mua nhầm trong vòng 5 phút và chưa kích hoạt tướng (bán lại Đầu Tướng). */
    public String refundHeroPurchase(Player p, String rawHero) {
        if (p == null || rawHero == null) return "§cKhông hợp lệ.";
        String hero = HeroCatalog.resolveHero(rawHero);
        if (hero == null) return "§cKhông có tướng đó.";
        long price = Math.max(0L, HeroCatalog.priceOf(hero));
        if (price <= 0) return "§cTướng này miễn phí, không cần hoàn.";
        // Tìm Đầu Tướng trong túi
        for (int i = 0; i < p.getInventory().getSize(); i++) {
            ItemStack it = p.getInventory().getItem(i);
            if (it == null || it.getItemMeta() == null) continue;
            try {
                var pdc = it.getItemMeta().getPersistentDataContainer();
                var key = new org.bukkit.NamespacedKey(plugin, "hero_token");
                String h = pdc.get(key, org.bukkit.persistence.PersistentDataType.STRING);
                if (h != null && h.equalsIgnoreCase(hero)) {
                    p.getInventory().setItem(i, null);
                    if (economy != null) economy.deposit(p.getUniqueId(), price, "hoan_tien_mua_tuong_" + HeroCatalog.stripAccents(hero));
                    return "§a✔ Đã hoàn §e" + price + " Linh Thạch §avà thu hồi Đầu Tướng §f" + hero + "§a (chưa kích hoạt).";
                }
            } catch (Throwable ignored) { }
        }
        return "§cKhông tìm thấy Đầu Tướng chưa kích hoạt trong túi để hoàn tiền.";
    }

    public HeroPurchaseResult buyHero(Player p, String rawHero) {
        String hero = HeroCatalog.resolveHero(rawHero);
        if (hero == null) return new HeroPurchaseResult(false, false, null, 0, "Không có tướng đó. Xem /heroshop.");
        RpgProfile pr = get(p);
        long price = Math.max(0L, HeroCatalog.priceOf(hero));
        if (!acquireGuard(p.getUniqueId())) {
            return new HeroPurchaseResult(false, false, hero, price, "Vui lòng chờ một chút giữa các lần mua.");
        }
        boolean charged = false;
        if (price > 0) {
            if (economy == null || !economy.isVaultAvailable()) {
                return new HeroPurchaseResult(false, false, hero, price, "Kinh tế (Vault) chưa sẵn sàng. Thử lại sau.");
            }
            EconomyService.Result pay = economy.withdraw(p.getUniqueId(), price, "mua_tuong_" + HeroCatalog.stripAccents(hero));
            if (!pay.isSuccess()) {
                return new HeroPurchaseResult(false, false, hero, price,
                        "Không đủ Linh Thạch để mua " + hero + " (cần " + price + " Linh Thạch, hiện "
                                + (long) economy.getBalance(p.getUniqueId()) + " Linh Thạch).");
            }
            charged = true;
        }
        try {
            notifyEconomySink("hero_buy", price);
            ItemStack token = null;
            if (plugin.heroItems() != null) token = plugin.heroItems().giveHeroToken(p, hero, price);
            if (token != null) {
                pr.pendingHeroItems.add("HERO:" + hero);
                saveAndFlush(p.getUniqueId());
                return new HeroPurchaseResult(true, false, hero, price,
                        "Đã mua Đầu Tướng " + hero + " (" + price + " Linh Thạch) — túi đầy nên sẽ cấp bù khi có chỗ trống.");
            }
            plugin.getLogger().info("[Audit] hero_buy " + p.getName() + " mua " + hero + " gia " + price + " LT");
            return new HeroPurchaseResult(true, false, hero, price,
                    "Đã mua Đầu Tướng " + hero + " (" + price + " Linh Thạch)! Chuột phải để kích hoạt hoặc bán tại /ah.");
        } catch (Throwable t) {
            if (charged && economy != null) {
                try { economy.deposit(p.getUniqueId(), price, "hoan_tien_mua_tuong_" + HeroCatalog.stripAccents(hero)); }
                catch (Throwable ignored) { plugin.getLogger().severe("Không hoàn được tiền mua tướng cho " + p.getName()); }
            }
            plugin.getLogger().warning("buyHero lỗi " + hero + ": " + t);
            return new HeroPurchaseResult(false, false, hero, price, "Lỗi hệ thống khi mua tướng — đã hoàn tiền nếu bị trừ.");
        }
    }

    public HeroChangeResult activateHeroFromToken(Player p, String rawHero) {
        String hero = HeroCatalog.resolveHero(rawHero);
        if (hero == null || p == null) return new HeroChangeResult(false, "Lệnh Bài không hợp lệ.", false);
        ItemStack hand = p.getInventory().getItemInMainHand();
        if (plugin.heroItems() == null || !hero.equals(plugin.heroItems().tokenHero(hand))) {
            return new HeroChangeResult(false, "Hãy cầm Đầu Tướng " + hero + " trên tay chính để kích hoạt.", false);
        }
        int amt = hand.getAmount();
        if (amt <= 1) p.getInventory().setItemInMainHand(null);
        else hand.setAmount(amt - 1);
        RpgProfile pr = get(p);
        String oldHero = pr.hero == null ? "" : pr.hero;
        pr.ownedHeroes = new ArrayList<>();
        pr.own(hero);
        pr.hero = hero;
        pr.lastHeroChange = System.currentTimeMillis();
        saveAndFlush(p.getUniqueId());
        plugin.giveSkillItems(p, hero);
        try {
            var ps = Bukkit.getPluginManager().getPlugin("PhongSkills");
            if (ps != null) ps.getClass().getMethod("applyHeroPassive", Player.class, String.class).invoke(ps, p, hero);
        } catch (Throwable ignored) { }
        refreshSidebar(p);
        String replaced = oldHero.isEmpty() || oldHero.equals(hero) ? "" : " (đã thay thế " + oldHero + ")";
        return new HeroChangeResult(true, "Đã kích hoạt tướng: " + hero + replaced + "!", false);
    }

    public boolean adminUnlock(Player p, String rawHero) {
        String hero = HeroCatalog.resolveHero(rawHero);
        if (hero == null || p == null) return false;
        RpgProfile pr = get(p);
        pr.own(hero);
        pr.starterGranted = true;
        saveAndFlush(p.getUniqueId());
        if (plugin.heroItems() != null) plugin.heroItems().giveHeroToken(p, hero, 0L);
        plugin.getLogger().info("[Audit] rpg unlock " + p.getName() + " hero=" + hero + " bởi admin");
        return true;
    }

    public void flushPendingHeroItems(Player p, RpgProfile pr) {
        if (p == null || pr == null || pr.pendingHeroItems == null || pr.pendingHeroItems.isEmpty()) return;
        java.util.Iterator<String> it = pr.pendingHeroItems.iterator();
        while (it.hasNext()) {
            String entry = it.next();
            if (entry == null || !entry.startsWith("HERO:")) { it.remove(); continue; }
            String hero = entry.substring(5);
            if (plugin.heroItems() == null) break;
            ItemStack left = plugin.heroItems().giveHeroToken(p, hero, HeroCatalog.priceOf(hero));
            if (left == null) {
                it.remove();
                plugin.msg(p, "§aĐã cấp Đầu Tướng còn thiếu: " + hero);
            } else break;
        }
        save(p);
    }

    public HeroChangeResult selectHero(Player p, String rawHero, boolean confirmed) {
        String hero = HeroCatalog.resolveHero(rawHero);
        if (hero == null) return new HeroChangeResult(false, "Không có tướng đó. Xem /hero hoặc /heroshop.", false);
        RpgProfile pr = get(p);
        if (hero.equals(pr.hero)) return new HeroChangeResult(false, "Bạn đang dùng tướng này rồi.", false);
        if (!pr.owns(hero)) {
            long price = HeroCatalog.priceOf(hero);
            return new HeroChangeResult(false, "Bạn chưa sở hữu " + hero + " — hãy mua Đầu Tướng trong /heroshop"
                    + (price > 0 ? " (" + price + " Linh Thạch)" : "") + " trước.", false);
        }
        pr.hero = hero;
        pr.lastHeroChange = System.currentTimeMillis();
        saveAndFlush(p.getUniqueId());
        plugin.giveSkillItems(p, hero);
        try {
            var ps = Bukkit.getPluginManager().getPlugin("PhongSkills");
            if (ps != null) ps.getClass().getMethod("applyHeroPassive", Player.class, String.class).invoke(ps, p, hero);
        } catch (Throwable ignored) { }
        refreshSidebar(p);
        return new HeroChangeResult(true, "Đã chọn tướng: " + hero + " — 4 kỹ năng đã tự động gán vào ô hotbar 1-4 và bảo vệ.", false);
    }

    public List<Map.Entry<UUID, RpgProfile>> topPlayers(int limit) {
        List<Map.Entry<UUID, RpgProfile>> list = new ArrayList<>(profiles.entrySet());
        list.sort((a, b) -> Long.compare(b.getValue().totalXp, a.getValue().totalXp));
        if (list.size() > limit) return new ArrayList<>(list.subList(0, limit));
        return list;
    }

    public Map<UUID, RpgProfile> snapshotAll() {
        return new LinkedHashMap<>(profiles);
    }

    public void putProfileLoaded(UUID id, RpgProfile pr) { profiles.put(id, pr); }
    public void putProfileIfAbsent(UUID id, RpgProfile pr) { profiles.putIfAbsent(id, pr); }

    public void preloadAll() {
        try {
            data.readAllAsync(MODULE).thenAccept(map -> {
                for (Map.Entry<UUID, String> en : map.entrySet()) {
                    profiles.putIfAbsent(en.getKey(), RpgProfile.fromJson(en.getValue()));
                }
            });
        } catch (Throwable t) {
            plugin.getLogger().warning("preloadAll lỗi: " + t);
        }
    }

    public void flushAll() {
        for (Map.Entry<UUID, RpgProfile> e : profiles.entrySet()) {
            data.put(e.getKey(), MODULE, e.getValue().toJson());
        }
    }
}
