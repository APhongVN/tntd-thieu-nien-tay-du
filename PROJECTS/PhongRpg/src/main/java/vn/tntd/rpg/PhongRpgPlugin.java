package vn.tntd.rpg;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;
import vn.aphongvn.phong.api.AdminRegistry;
import vn.aphongvn.phong.api.CultivationService;
import vn.aphongvn.phong.api.EconomyService;
import vn.aphongvn.phong.api.MessageService;
import vn.aphongvn.phong.api.MenuService;
import vn.aphongvn.phong.api.ModuleDataService;
import vn.aphongvn.phong.api.PlatformAdapter;
import vn.aphongvn.phong.core.PhongCore;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * PhongRpg 2.0.0 — thay thế TntdRpgBridge 1.4.0, xây trên PhongCore 2.0 API.
 * 10 tướng, 9 bậc x 9 tầng = 81 bước, XP floor(80*i^1.5), đột phá có bảo hiểm,
 * chống farm, PvP bậc, PlaceholderAPI %tntd_*%, migration từ tntd_bridge_players.json.
 */
public final class PhongRpgPlugin extends JavaPlugin implements Listener, TabExecutor {

    private static final String PREFIX = "§8[§bTNTD§8] §f";
    private PhongCore core;
    private PlatformAdapter adapter;
    private ModuleDataService data;
    private EconomyService economy;
    private MenuService menus;
    private MessageService messages;
    private AdminRegistry admin;

    private RpgService rpg;
    private XpEngine xpEngine;
    private HeroItems heroItems;
    private RpgGui gui;
    private RaceGui raceGui;
    private final AtomicBoolean papiRegistered = new AtomicBoolean(false);

    /** P48: tóm tắt Thiên Phú theo Tộc hiện tại cho Sidebar. */
    public String talentSummary(Player p) {
        if (p == null || rpg == null) return "0 điểm";
        try {
            RaceCatalog.RaceType r = rpg.raceTypeOf(p.getUniqueId());
            if (r == null) return "0 điểm";
            return r.display + " · " + r.theme;
        } catch (Throwable ignored) { return "0 điểm"; }
    }

    public PhongCore core() { return core; }
    public PlatformAdapter adapter() { return adapter; }
    public RpgService rpg() { return rpg; }
    public XpEngine xpEngine() { return xpEngine; }
    public HeroItems heroItems() { return heroItems; }
    public MenuService menus() { return menus; }

    public void msg(CommandSender sender, String text) {
        if (sender == null) return;
        if (messages != null) {
            messages.sendRaw(sender, PREFIX + text);
        } else {
            adapter.sendMessage(sender instanceof Player p ? p : null, Component.text(PREFIX + text));
            if (!(sender instanceof Player)) sender.sendMessage(TextStyleLegacy.strip(PREFIX + text));
        }
    }

    private static final class TextStyleLegacy {
        static String strip(String s) { return s.replace('§', '\u00A7'); }
    }

    @Override
    public void onEnable() {
        if (Bukkit.getPluginManager().getPlugin("TntdRpgBridge") != null) {
            getLogger().severe("TntdRpgBridge đang chạy cùng lúc với PhongRpg! Hãy tắt một trong hai plugin.");
        }
        core = PhongCore.get();
        if (core == null) {
            getLogger().severe("Không tìm thấy PhongCore — PhongRpg không thể khởi động!");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        saveDefaultConfig();
        adapter = core.adapter();
        data = Bukkit.getServicesManager().load(ModuleDataService.class);
        economy = Bukkit.getServicesManager().load(EconomyService.class);
        menus = Bukkit.getServicesManager().load(MenuService.class);
        messages = core.messages();

        rpg = new RpgService(this, adapter, data, economy);
        Bukkit.getServicesManager().register(CultivationService.class, rpg, this, ServicePriority.Normal);

        xpEngine = new XpEngine(this, rpg);
        heroItems = new HeroItems(this);
        gui = new RpgGui(this);
        raceGui = new RaceGui(this);

        getServer().getPluginManager().registerEvents(this, this);
        getServer().getPluginManager().registerEvents(xpEngine, this);
        getServer().getPluginManager().registerEvents(heroItems, this);
        // RpgGui dùng MenuService (BaseScreen) — không cần registerEvents riêng
        xpEngine.start();

        for (String c : new String[]{"stats", "hero", "heroshop", "dotpha", "race", "uitest"}) {
            var cmd = getCommand(c);
            if (cmd != null) { cmd.setExecutor(this); cmd.setTabCompleter(this); }
        }

        registerAdmin();
        rpg.preloadAll();

        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            try {
                boolean ok = new RpgPlaceholders(this).register();
                papiRegistered.set(ok);
                getLogger().info("Đã đăng ký PlaceholderAPI %tntd_*% từ PhongRpg: " + ok);
            } catch (Throwable t) {
                getLogger().warning("Không đăng ký được placeholder PAPI: " + t);
            }
        }

        boolean auraGuard = vn.aphongvn.phong.api.AuraSkillsGuard.hook(this, getConfig().getBoolean("anti-double-xp.auraskills-halve", true));
        if (auraGuard) getLogger().info("Đã bật AuraSkillsGuard: giảm 50% XP AuraSkills để tránh cộng trùng với PhongRpg.");

        getLogger().info("PhongRpg 2.0.0 bật — " + HeroCatalog.HEROES.size() + " tướng, 9 bậc x 9 tầng.");
    }

    @Override
    public void onDisable() {
        if (xpEngine != null) xpEngine.stop();
        if (rpg != null) rpg.flushAll();
        try {
            Bukkit.getServicesManager().unregister(CultivationService.class, rpg);
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongRpg/src/main/java/vn/tntd/rpg/PhongRpgPlugin.java", ignored); }
        getLogger().info("PhongRpg 2.0.0 tắt.");
    }

    private void registerAdmin() {
        admin = core.admin();
        if (admin == null) return;
        admin.registerPage(new AdminRegistry.AdminPage() {
            @Override public String id() { return "rpg"; }
            @Override public int order() { return 10; }
            @Override public String title() { return "PhongRpg"; }
            @Override public List<String> lines() {
                List<String> out = new ArrayList<>();
                out.add("Số hồ sơ trong bộ nhớ: " + rpg.snapshotAll().size());
                out.add("PAPI %tntd_*%: " + (papiRegistered.get() ? "đã đăng ký" : "chưa"));
                out.add("Lệnh: /phongadmin rpg give|set|resetfails <player> [số] | migrate <dry-run|apply>");
                return out;
            }
        });
        admin.registerSubcommand("rpg", args -> handleAdminRpg(args));
    }

    /** /phongadmin rpg give|set|resetfails <player> [n] | migrate <dry-run|apply> — mọi thay đổi đều ghi log. */
    private String handleAdminRpg(String[] args) {
        // args[0] = "rpg"
        if (args.length < 2) {
            return "Dùng: /phongadmin rpg give|set|resetfails <player> [n] | migrate <dry-run|apply>";
        }
        String sub = args[1].toLowerCase();
        if (sub.equals("migrate")) {
            boolean apply = args.length >= 3 && args[2].equalsIgnoreCase("apply");
            if (args.length >= 3 && !args[2].equalsIgnoreCase("dry-run") && !apply) {
                return "Dùng: /phongadmin rpg migrate <dry-run|apply>";
            }
            return runMigration(apply);
        }
        if (sub.equals("resetfails")) {
            if (args.length < 3) return "Dùng: /phongadmin rpg resetfails <player>";
            Player target = Bukkit.getPlayerExact(args[2]);
            if (target == null) return "Không thấy người chơi online: " + args[2];
            RpgProfile pr = rpg.get(target);
            int oldFails = pr.fails;
            pr.fails = 0;
            rpg.save(target);
            getLogger().info("[Audit] rpg resetfails " + target.getName() + " (old=" + oldFails + ") bởi console");
            return "Đã xoá số lần đột phá thất bại của " + target.getName() + " (trước: " + oldFails + ") — đã ghi log.";
        }
        if (args.length < 4) {
            return "Dùng: /phongadmin rpg " + sub + " <player> <n>";
        }
        Player target = Bukkit.getPlayerExact(args[2]);
        if (target == null) {
            return "Không thấy người chơi online: " + args[2];
        }
        long n;
        try { n = Long.parseLong(args[3]); }
        catch (NumberFormatException e) { return "Số không hợp lệ: " + args[3]; }
        RpgProfile pr = rpg.get(target);
        String adminName = "console";
        switch (sub) {
            case "give": {
                long old = pr.totalXp;
                rpg.setTotalProgress(pr, Math.max(0L, old + n));
                rpg.applyModifiers(target, pr);
                rpg.save(target);
                getLogger().info("[Audit] rpg give " + target.getName() + " +" + n + " XP (old=" + old
                        + " new=" + pr.totalXp + ") bởi " + adminName);
                return "Đã cộng " + n + " XP cho " + target.getName() + " (tổng " + pr.totalXp + ", bậc "
                        + pr.rank + " tầng " + pr.stage + ") — đã ghi log.";
            }
            case "set": {
                long old = pr.totalXp;
                rpg.setTotalProgress(pr, Math.max(0L, n));
                rpg.applyModifiers(target, pr);
                rpg.save(target);
                getLogger().info("[Audit] rpg set " + target.getName() + " XP=" + n + " (old=" + old
                        + " new=" + pr.totalXp + ") bởi " + adminName);
                return "Đã đặt XP của " + target.getName() + " = " + pr.totalXp + " (bậc "
                        + pr.rank + " tầng " + pr.stage + ") — đã ghi log.";
            }
            default:
                return "Dùng: /phongadmin rpg give|set|resetfails <player> [n] | migrate <dry-run|apply>";
        }
    }

    // ===================== EVENTS =====================

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        RpgProfile pr = rpg.load(p);
        rpg.grantStarterIfNeeded(p, pr);
        rpg.flushPendingHeroItems(p, pr);
        // P48: Bế Quan Tu Luyện khi offline — mỗi giờ vắng mặt nhận 20% XP tu luyện, tối đa 8 giờ
        try {
            long last = pr.lastOnlineMs > 0 ? pr.lastOnlineMs : 0L;
            long hours = Math.min(8L, (System.currentTimeMillis() - last) / 3_600_000L);
            if (last > 0 && hours >= 1) {
                int base = 60;
                int gain = (int) (hours * base);
                if (gain > 0) {
                    rpg.addXp(p, gain, "be_quan");
                    msg(p, "§d✦ Bế Quan Tu Luyện: nhận §e+" + gain + " XP §d(§f" + hours + " giờ vắng mặt§d).");
                }
            }
            pr.lastOnlineMs = System.currentTimeMillis();
        } catch (Throwable ignored) { }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        Player p = e.getPlayer();
        try {
            adapter.removeKeyedAttributeModifier(p, "max_health", "rpg_rank_health");
            adapter.removeKeyedAttributeModifier(p, "attack_damage", "rpg_rank_damage");
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongRpg/src/main/java/vn/tntd/rpg/PhongRpgPlugin.java", ignored); }
        rpg.unload(p);
    }

    public boolean isNpc(Player p) {
        try { return p.hasMetadata("NPC"); } catch (Throwable t) { return false; }
    }

    public boolean isBossEntity(org.bukkit.entity.LivingEntity e) {
        try {
            if (e.hasMetadata("phong_boss")) return true;
            return e.hasMetadata("mythicmobs") && e.getScoreboardTags().contains("PhongBoss");
        } catch (Throwable t) { return false; }
    }

    public void giveSkillItems(Player p, String hero) {
        if (heroItems != null) heroItems.give(p, hero);
    }

    /** Cộng XP từ nguồn ngoài (boss/vòng nhiệm vụ) qua PhongXpGainEvent. */
    /** P48: Tẩy Tủy Đan — xoá hiệu ứng tạm & reset điểm cộng phụ. */
    public void resetBonuses(Player p) {
        if (p == null) return;
        try {
            p.getActivePotionEffects().forEach(pe -> p.removePotionEffect(pe.getType()));
        } catch (Throwable ignored) { }
    }

    /** P48: Kháng Đan Độc — giảm 50% thời gian chờ cắn đan trong thời hạn. */
    public void grantHerbImmunity(Player p, long durationMs) {
        if (p == null) return;
        try {
            if (core != null && core.database() != null) {
                core.database().put(p.getUniqueId(), "herb_immunity_until", String.valueOf(System.currentTimeMillis() + durationMs));
            }
        } catch (Throwable ignored) { }
    }

    public int awardExternalXp(Player p, int amount, String source) {
        if (p == null || rpg == null) return 0;
        return rpg.addXp(p, amount, source == null ? "external" : source);
    }

    /** Chuyển tiếp thi triển chiêu sang PhongSkills nếu đã cài (qua reflection, tránh phụ thuộc cứng). */
    public boolean tryForwardSkillCast(Player p, int slotZeroBased) {
        try {
            var ps = Bukkit.getPluginManager().getPlugin("PhongSkills");
            if (ps == null) return false;
            int slotOneBased = Math.max(1, Math.min(4, slotZeroBased + 1));
            Object res = ps.getClass().getMethod("castSkill", Player.class, int.class).invoke(ps, p, slotOneBased);
            if (res instanceof String s) {
                if (!s.isEmpty()) msg(p, s);
                return true;
            }
            return Boolean.TRUE.equals(res);
        } catch (Throwable t) {
            getLogger().warning("Không gọi được PhongSkills: " + t);
            return false;
        }
    }

    // ===================== EFFECTS =====================

    /** Hiệu ứng lên tầng: vòng hạt xoắn ốc đi lên + âm thanh ENTITY_PLAYER_LEVELUP. */
    public void playStageUpEffect(Player p) {
        Location base = p.getLocation();
        for (int tick = 0; tick < 10; tick++) {
            final int t = tick;
            Bukkit.getScheduler().runTaskLater(this, () -> {
                if (!p.isOnline()) return;
                Location c = base.clone().add(0, 0.15 * t, 0);
                double angle = t * 0.7;
                double x = c.getX() + Math.cos(angle) * 0.8;
                double z = c.getZ() + Math.sin(angle) * 0.8;
                Location pt = new Location(base.getWorld(), x, c.getY(), z);
                // Tối đa 150 hạt/tick cho mỗi sự kiện; chỉ gửi người chơi trong 32 khối
                for (Player viewer : nearbyPlayers(pt, 32.0)) {
                    adapter.spawnParticle(viewer, pt, "HAPPY_VILLAGER", 12, 0.1, 0.1, 0.1, 0.01);
                }
            }, t);
        }
        for (Player viewer : nearbyPlayers(base, 32.0)) {
            adapter.playSound(viewer, "ENTITY_PLAYER_LEVELUP", 1.0f, 1.2f);
        }
    }

    /** Hiệu ứng đột phá thành công: vòng nạp 3 giây → burst TOTEM_OF_UNDYING + UI_TOAST_CHALLENGE_COMPLETE + title. */
    public void playBreakthroughSuccess(Player p, int newRank) {
        Location base = p.getLocation();
        // Vòng nạp 3 giây (60 tick), mỗi 5 tick 1 vòng (≤ 24 hạt/tick), giới hạn 32 khối
        for (int tick = 0; tick < 60; tick += 5) {
            final int t = tick;
            Bukkit.getScheduler().runTaskLater(this, () -> {
                if (!p.isOnline()) return;
                Location c = base.clone().add(0, 1.0, 0);
                for (int i = 0; i < 16; i++) {
                    double a = (Math.PI * 2 * i) / 16.0 + t * 0.1;
                    Location pt = c.clone().add(Math.cos(a) * 1.5, 0, Math.sin(a) * 1.5);
                    for (Player viewer : nearbyPlayers(pt, 32.0)) {
                        adapter.spawnParticle(viewer, pt, "ENCHANT", 1, 0.0, 0.0, 0.0, 0.0);
                    }
                }
            }, t);
        }
        Bukkit.getScheduler().runTaskLater(this, () -> {
            if (!p.isOnline()) return;
            Location c = p.getLocation().add(0, 1.0, 0);
            for (int i = 0; i < 60; i++) {
                double a = Math.PI * 2 * i / 60.0;
                double r = 1.2 + (i % 5) * 0.4;
                Location pt = c.clone().add(Math.cos(a) * r, (i % 3) * 0.4, Math.sin(a) * r);
                for (Player viewer : nearbyPlayers(pt, 32.0)) {
                    adapter.spawnParticle(viewer, pt, "TOTEM", 1, 0.0, 0.0, 0.0, 0.0);
                }
            }
            for (Player viewer : nearbyPlayers(c, 32.0)) {
                adapter.playSound(viewer, "UI_TOAST_CHALLENGE_COMPLETE", 1.0f, 1.0f);
            }
            adapter.sendTitle(p, "§6" + HeroCatalog.rankName(newRank),
                    "§eĐột phá thành công · Bậc " + newRank, 10, 60, 20);
        }, 60L);
    }

    /** Hiệu ứng đột phá thất bại: khói + BLOCK_ANVIL_LAND âm trầm. */
    public void playBreakthroughFail(Player p) {
        Location c = p.getLocation().add(0, 1.0, 0);
        for (Player viewer : nearbyPlayers(c, 32.0)) {
            adapter.spawnParticle(viewer, c, "SMOKE", 40, 0.8, 0.8, 0.8, 0.02);
            adapter.playSound(viewer, "BLOCK_ANVIL_LAND", 1.0f, 0.5f);
        }
        adapter.sendTitle(p, "§cĐột phá thất bại", "§7Tỉ lệ lần sau được tăng thêm", 10, 50, 20);
    }

    private static List<Player> nearbyPlayers(Location loc, double radius) {
        List<Player> out = new ArrayList<>();
        if (loc == null || loc.getWorld() == null) return out;
        for (Player pl : loc.getWorld().getPlayers()) {
            try {
                if (pl.getLocation().distanceSquared(loc) <= radius * radius) out.add(pl);
            } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongRpg/src/main/java/vn/tntd/rpg/PhongRpgPlugin.java", ignored); }
        }
        return out;
    }

    // ===================== COMMANDS =====================

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        String name = cmd.getName().toLowerCase();
        switch (name) {
            // Tên chính tiếng Anh + alias tiếng Việt ẩn (A7). `cast` thuộc PhongSkills.
            case "stats":
            case "tuvi":
            case "cultivation": return handleTuvi(sender, args);
            case "hero":
            case "chontuong": return handleChonTuong(sender, args);
            case "race":
            case "toc":
            case "chontoc":
            case "tribe": return handleRace(sender, args);
            case "heroshop":
            case "shophero": return handleHeroShop(sender, args);
            case "breakthrough":
            case "dotpha": return handleDotPha(sender);
            case "hoantien":
            case "refund": {
                if (!(sender instanceof Player p)) { msg(sender, "§cChỉ người chơi dùng được lệnh này."); return true; }
                String hero = args.length >= 1 ? String.join(" ", args) : "";
                if (hero.isBlank()) { msg(p, "§eDùng: /hoantien <tên tướng> — hoàn tiền Đầu Tướng chưa kích hoạt (trong túi)."); return true; }
                msg(p, rpg.refundHeroPurchase(p, hero));
                return true;
            }
            case "uitest":
                if (!sender.hasPermission("phong.rpg.admin")) { msg(sender, "§cBạn không có quyền."); return true; }
                UiTestCommand.send(sender);
                return true;
            default: return false;
        }
    }

    private boolean handleTuvi(CommandSender sender, String[] args) {
        if (!sender.hasPermission("phong.rpg.use")) {
            msg(sender, "§cBạn không có quyền dùng lệnh này.");
            return true;
        }
        if (args.length >= 1 && "top".equalsIgnoreCase(args[0])) {
            List<Map.Entry<UUID, RpgProfile>> list = rpg.topPlayers(10);
            msg(sender, "§6✦ BẢNG XẾP HẠNG TU VI ✦");
            int shown = 0;
            for (Map.Entry<UUID, RpgProfile> en : list) {
                RpgProfile pr = en.getValue();
                if (pr.totalXp <= 0 && shown > 0) break;
                String nm = Bukkit.getOfflinePlayer(en.getKey()).getName();
                if (nm == null || nm.isEmpty()) nm = en.getKey().toString().substring(0, 8);
                msg(sender, "§7#" + (shown + 1) + " §f" + nm + " §7— " + HeroCatalog.rankName(pr.rank)
                        + " " + pr.stage + "/9 §8(" + pr.totalXp + " XP)");
                shown++;
                if (shown >= 10) break;
            }
            if (shown == 0) msg(sender, "§7Chưa ai có tu vi.");
            return true;
        }
        if (!(sender instanceof Player p)) {
            msg(sender, "§cLệnh này chỉ dùng cho người chơi (bản console dùng /stats top).");
            return true;
        }
        // V2 Gate A7/B (T6): mở GUI tu vi 54 ô thay vì dội chat nhiều dòng
        if (args.length == 0) {
            openStatsGui(p);
            return true;
        }
        RpgProfile pr = rpg.get(p);
        long req = pr.requiredXp();
        double frac = req <= 0 ? 1.0 : Math.min(1.0, (double) pr.xp / req);
        int percent = (int) Math.round(frac * 100);
        msg(sender, "§6✦ TU VI ✦ §7— " + HeroCatalog.rankName(pr.rank) + " §7(Bậc " + pr.rank
                + "/15 · Tầng " + pr.stage + "/9 · Bước " + pr.step() + "/135)");
        msg(sender, "§7XP: §f" + pr.xp + "/" + req + " §7" + bar(frac, 20) + " §f" + percent + "%");
        msg(sender, "§7Tướng: §f" + (pr.hero.isEmpty() ? "chưa chọn — /chontuong" : pr.hero));
        if (pr.waitingBreakthrough()) {
            msg(sender, "§eĐủ tầng 9 — dùng §e/dotpha §7(chi phí "
                    + ProgressionMath.breakthroughCost(pr.rank) + ", tỉ lệ "
                    + ProgressionMath.breakthroughChance(pr.rank, pr.fails) + "%)");
        } else {
            msg(sender, "§7Tổng XP: §f" + pr.totalXp + " §7· Còn §f"
                    + Math.max(0, req - pr.xp) + " §7XP lên tầng kế tiếp");
        }
        return true;
    }

    /** Mở GUI tu vi 54 ô cho người chơi (gọi từ /stats và từ NPC/hướng dẫn). */
    public void openStatsGui(Player p) {
        if (p == null || gui == null) return;
        gui.openCultivation(p);
    }

    /** Mở GUI chọn tướng 54 ô (gọi từ NPC/hướng dẫn). */
    public void openHeroGui(Player p) {
        if (p == null || gui == null) return;
        gui.openHeroSelect(p);
    }

    private static String bar(double frac, int len) {
        int on = (int) Math.round(Math.max(0, Math.min(1, frac)) * len);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < len; i++) sb.append(i < on ? '█' : '░');
        return sb.toString();
    }

    private boolean handleChonTuong(CommandSender sender, String[] args) {
        if (!sender.hasPermission("phong.rpg.use")) {
            msg(sender, "§cBạn không có quyền dùng lệnh này.");
            return true;
        }
        if (!(sender instanceof Player p)) {
            msg(sender, "§cLệnh này chỉ dùng cho người chơi.");
            return true;
        }
        if (args.length == 0) {
            gui.openHeroSelect(p);
            return true;
        }
        String raw = String.join(" ", args);
        boolean confirmed = false;
        if (args.length >= 2 && args[args.length - 1].equalsIgnoreCase("xacnhan")) {
            confirmed = true;
            raw = String.join(" ", java.util.Arrays.copyOf(args, args.length - 1));
        }
        RpgService.HeroChangeResult res = rpg.selectHero(p, raw, confirmed);
        msg(sender, (res.success ? "§a✔ " : "§c") + res.message);
        if (!res.success) {
            String resolved = HeroCatalog.resolveHero(raw);
            if (resolved != null && !rpg.ownsHero(p.getUniqueId(), resolved)) {
                msg(sender, "§7Mở §e/heroshop §7để mua Đầu Tướng · xem §e/help");
            }
        }
        return true;
    }

    private boolean handleHeroShop(CommandSender sender, String[] args) {
        if (!sender.hasPermission("phong.rpg.use")) {
            msg(sender, "§cBạn không có quyền dùng lệnh này.");
            return true;
        }
        if (!(sender instanceof Player p)) {
            msg(sender, "§cLệnh này chỉ dùng cho người chơi.");
            return true;
        }
        if (args.length == 0) {
            gui.openHeroShop(p);
            return true;
        }
        String action = args[0].toLowerCase();
        if (action.equals("buy") || action.equals("mua")) {
            if (args.length < 2) {
                msg(sender, "§7Dùng: §e/heroshop buy <tên|số> §7— mua Đầu Tướng.");
                return true;
            }
            String raw = String.join(" ", java.util.Arrays.copyOfRange(args, 1, args.length));
            RpgService.HeroPurchaseResult res = rpg.buyHero(p, raw);
            msg(sender, (res.success ? "§a✔ " : "§c✖ ") + res.message);
            return true;
        }
        if (action.equals("info")) {
            if (args.length < 2) { msg(sender, "§7Dùng: §e/heroshop info <tên|số>"); return true; }
            String raw = String.join(" ", java.util.Arrays.copyOfRange(args, 1, args.length));
            String hero = HeroCatalog.resolveHero(raw);
            if (hero == null) { msg(sender, "§cKhông có tướng đó."); return true; }
            gui.openHeroPurchase(p, hero);
            return true;
        }
        msg(sender, "§7Dùng: §e/heroshop §7[info|buy] <tên|số>");
        return true;
    }

    private boolean handleRace(CommandSender sender, String[] args) {
        if (!sender.hasPermission("phong.rpg.use")) {
            msg(sender, "§cBạn không có quyền dùng lệnh này.");
            return true;
        }
        if (!(sender instanceof Player p)) {
            msg(sender, "§cLệnh này chỉ dùng cho người chơi.");
            return true;
        }
        if (args == null || args.length == 0) {
            raceGui.open(p);
            return true;
        }
        String raw = String.join(" ", args);
        RpgService.RaceChangeResult res = rpg.selectRace(p, raw);
        msg(sender, (res.success ? "§a✔ " : "§c✖ ") + res.message);
        return true;
    }

    private boolean handleDotPha(CommandSender sender) {
        if (!sender.hasPermission("phong.rpg.use")) {
            msg(sender, "§cBạn không có quyền dùng lệnh này.");
            return true;
        }
        if (!(sender instanceof Player p)) {
            msg(sender, "§cLệnh này chỉ dùng cho người chơi.");
            return true;
        }
        RpgService.BreakthroughResult res = rpg.breakthrough(p);
        msg(sender, (res.success ? "§a✔ " : "§c✖ ") + res.message);
        return true;
    }

    private boolean handleChieu(CommandSender sender, String[] args) {
        if (!sender.hasPermission("phong.rpg.use")) {
            msg(sender, "§cBạn không có quyền dùng lệnh này.");
            return true;
        }
        if (!(sender instanceof Player p)) {
            msg(sender, "§cLệnh này chỉ dùng cho người chơi.");
            return true;
        }
        RpgProfile pr = rpg.get(p);
        if (pr.hero == null || pr.hero.isEmpty()) {
            msg(sender, "§cBạn chưa chọn tướng. Dùng §e/chontuong§c trước.");
            return true;
        }
        String[] ids = HeroCatalog.skillsOf(pr.hero);
        if (ids == null) {
            msg(sender, "§cTướng chưa có bộ chiêu.");
            return true;
        }
        if (args.length == 0) {
            msg(sender, "§6✦ BỘ CHIÊU — " + pr.hero + " ✦");
            for (int i = 0; i < ids.length; i++) {
                msg(sender, "§8▸ §e" + (i + 1) + ". §f" + ids[i]);
            }
            msg(sender, "§7Dùng: §e/chieu <1-4> §7hoặc chuột phải Linh Bài.");
            return true;
        }
        int idx;
        try { idx = Integer.parseInt(args[0].trim()) - 1; }
        catch (NumberFormatException e) { msg(sender, "§cDùng: /chieu <1-4>"); return true; }
        // Dumb fallback chỉ ghi nhận command; không còn tự dựng skill nếu PhongSkills chưa cài
        if (idx < 0 || idx > 3) { msg(sender, "§cChiêu phải từ 1 đến 4."); return true; }
        if (Bukkit.getPluginManager().getPlugin("PhongSkills") == null) {
            msg(sender, "§cPhongSkills chưa được cài — chưa thể dùng chiêu.");
            return true;
        }
        if (!tryForwardSkillCast(p, idx)) {
            msg(sender, "§cKhông thể thi triển chiêu lúc này.");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        String n = cmd.getName().toLowerCase();
        if ((n.equals("hero") || n.equals("chontuong")) && args.length == 1) {
            List<String> out = new ArrayList<>();
            String t = HeroCatalog.stripAccents(args[0]);
            for (int i = 0; i < HeroCatalog.HEROES.size(); i++) {
                String h = HeroCatalog.HEROES.get(i);
                if (String.valueOf(i + 1).startsWith(args[0].trim())
                        || HeroCatalog.stripAccents(h).contains(t)) {
                    out.add(h);
                }
            }
            return out;
        }
        if ((n.equals("race") || n.equals("toc") || n.equals("chontoc") || n.equals("tribe")) && args.length == 1) {
            List<String> out = new ArrayList<>();
            String t = args[0].toLowerCase(java.util.Locale.ROOT);
            for (RaceCatalog.RaceType r : RaceCatalog.RaceType.values()) {
                if (r.key.toLowerCase(java.util.Locale.ROOT).startsWith(t)
                        || HeroCatalog.stripAccents(r.display).contains(HeroCatalog.stripAccents(t))) {
                    out.add(r.key);
                }
            }
            return out;
        }
        if ((n.equals("heroshop") || n.equals("shophero")) && args.length >= 1) {
            if (args.length == 1) {
                List<String> out = new ArrayList<>();
                for (String sub : new String[]{"buy", "info"}) if (sub.startsWith(args[0].toLowerCase())) out.add(sub);
                return out;
            }
            if (args.length == 2 && (args[0].equalsIgnoreCase("buy") || args[0].equalsIgnoreCase("info"))) {
                List<String> out = new ArrayList<>();
                String t = HeroCatalog.stripAccents(args[1]);
                for (String h : HeroCatalog.HEROES) {
                    if (HeroCatalog.stripAccents(h).contains(t)) out.add(h);
                }
                return out;
            }
        }
        if ((n.equals("stats") || n.equals("tuvi") || n.equals("cultivation")) && args.length == 1) {
            return "top".startsWith(args[0].toLowerCase()) ? List.of("top") : Collections.emptyList();
        }
        if (n.equals("uitest") && args.length == 1) {
            return "diacritics".startsWith(args[0].toLowerCase()) ? List.of("diacritics") : Collections.emptyList();
        }
        return Collections.emptyList();
    }

    // ===================== MIGRATION =====================

    /** Thực hiện migration từ tntd_bridge_players.json (không sửa file JSON cũ). */
    public String runMigration(boolean apply) {
        File jsonFile = new File(getDataFolder().getParentFile(),
                getConfig().getString("migration.source-file", "plugins/TntdRpgBridge/tntd_bridge_players.json"));
        if (!jsonFile.exists()) {
            File alt = new File(Bukkit.getWorldContainer().getParentFile(),
                    getConfig().getString("migration.source-file", "plugins/TntdRpgBridge/tntd_bridge_players.json"));
            if (alt.exists()) jsonFile = alt;
        }
        BridgeMigration.Report rep = BridgeMigration.read(jsonFile);
        StringBuilder sb = new StringBuilder();
        sb.append("[PhongRpg migration ").append(apply ? "APPLY" : "DRY-RUN").append("] ");
        sb.append(rep.summary());
        if (!rep.errors.isEmpty()) sb.append(" errors=").append(rep.errors);
        if (!apply) {
            return sb.toString();
        }
        int imported = 0;
        long totalAfter = 0;
        for (BridgeMigration.Entry en : rep.entries) {
            RpgProfile pr = new RpgProfile();
            pr.hero = en.hero;
            rpg.setTotalProgress(pr, en.xp);
            rpg.putProfileLoaded(en.id, pr);
            rpg.saveAndFlush(en.id);
            imported++;
            totalAfter += pr.totalXp;
        }
        sb.append(" | imported=").append(imported).append(" | totalXpAfter=").append(totalAfter);
        getLogger().info(sb.toString());
        return sb.toString();
    }
}
