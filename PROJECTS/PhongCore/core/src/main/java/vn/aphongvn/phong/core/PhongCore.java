package vn.aphongvn.phong.core;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;
import vn.aphongvn.phong.api.AdminRegistry;
import vn.aphongvn.phong.api.CultivationService;
import vn.aphongvn.phong.api.EconomyService;
import vn.aphongvn.phong.api.MenuService;
import vn.aphongvn.phong.api.MessageService;
import vn.aphongvn.phong.api.ModuleDataService;
import vn.aphongvn.phong.api.PlatformAdapter;
import vn.aphongvn.phong.api.PlayerProfile;
import vn.aphongvn.phong.api.ProfileService;
import vn.aphongvn.phong.api.SidebarService;
import vn.aphongvn.phong.api.TextStyle;
import vn.aphongvn.phong.core.gui.EnchantGuideGui;
import vn.aphongvn.phong.core.gui.NicknameGui;
import vn.aphongvn.phong.core.gui.ProfileGui;
import vn.aphongvn.phong.core.gui.RankGui;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

/**
 * PhongCore 2.0.0 — module lõi THIẾU NIÊN TÂY DU (A_PhongVN).
 * Giữ nguyên tính năng cũ (sidebar chia mục, tab, /menu, /tntd, /hoso) và bổ sung:
 * SQLite phong.db (WAL, writer đơn), các service qua ServicesManager, PlatformAdapter đa phiên bản,
 * TextStyle small-caps tiếng Việt, /phongadmin.
 */
public final class PhongCore extends JavaPlugin implements Listener {

    public static final String PREFIX = "§8[§bTNTD§8] §f";
    public static final String BRAND = "Thiếu Niên Tây Du";
    public static final String AUTHOR = "A_PhongVN";

    private static PhongCore instance;

    private PlatformAdapter adapter;
    private Database database;
    private EconomyServiceImpl economy;
    private MenuServiceImpl menuService;
    private MessageServiceImpl messageService;
    private SidebarServiceImpl sidebarService;
    private AdminRegistryImpl adminRegistry;
    private ActionRegistry actionRegistry;
    private CoreMenu coreMenu;
    private vn.aphongvn.phong.core.gui.SettingsService settingsService;
    private NotifyService notifyService;
    private CombatHudTask combatHudTask;
    private ClearLagTask clearLagTask;
    private SectService sectService;
    private NicknameService nicknameService;
    private AuthWelcomeService authWelcomeService;
    private EnchantLoreListener enchantLoreListener;
    private org.bukkit.boss.BossBar l2BossBarResume;
    private final java.util.Map<UUID, Long> nicknameInputUntil = new java.util.concurrent.ConcurrentHashMap<>();
    private final java.util.Map<UUID, Long> skillInputUntil = new java.util.concurrent.ConcurrentHashMap<>();
    private final java.util.Map<UUID, Integer> skillInputSlot = new java.util.concurrent.ConcurrentHashMap<>();
    private final java.util.Map<UUID, long[]> reportWindow = new java.util.concurrent.ConcurrentHashMap<>();

    private final AtomicLong lastBackup = new AtomicLong(0L);
    private boolean vaultHooked = false;
    private boolean luckPermsHooked = false;
    private boolean papiHooked = false;

    public static PhongCore get() { return instance; }

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        // 1. PlatformAdapter theo phiên bản server
        this.adapter = loadPlatformAdapter();
        getLogger().info("PlatformAdapter: " + adapter.name() + " | server=" + adapter.serverVersion()
                + " | ItemDisplay=" + adapter.hasItemDisplay());

        // 2. TextStyle từ config (V2: mặc định giữ nguyên tiếng Việt có dấu)
        TextStyle.setKeepAccentedUnchanged(getConfig().getBoolean("text.keep-accented-unchanged", true));
        TextStyle.setForcePlain(getConfig().getBoolean("text.force-plain", false));

        // 3. Database SQLite (WAL, writer đơn)
        this.database = new Database(getDataFolder(), getLogger());

        // 4. Services đăng ký qua ServicesManager
        this.messageService = new MessageServiceImpl(this, adapter, getDataFolder());
        this.economy = new EconomyServiceImpl(database, getLogger());
        this.sidebarService = new SidebarServiceImpl(this, adapter);
        this.adminRegistry = new AdminRegistryImpl();
        this.menuService = new MenuServiceImpl(this, adapter);
        this.actionRegistry = new ActionRegistry();
        this.actionRegistry.registerBuiltins(this);

        var sm = Bukkit.getServicesManager();
        sm.register(ProfileService.class, database, this, ServicePriority.Normal);
        sm.register(ModuleDataService.class, database, this, ServicePriority.Normal);
        sm.register(EconomyService.class, economy, this, ServicePriority.Normal);
        sm.register(MenuService.class, menuService, this, ServicePriority.Normal);
        sm.register(MessageService.class, messageService, this, ServicePriority.Normal);
        sm.register(SidebarService.class, sidebarService, this, ServicePriority.Normal);
        sm.register(AdminRegistry.class, adminRegistry, this, ServicePriority.Normal);
        sm.register(PlatformAdapter.class, adapter, this, ServicePriority.Normal);

        // 5. Sidebar mục mặc định của core
        registerCoreSidebar();

        // 6. Menu chính + sự kiện
        this.settingsService = new vn.aphongvn.phong.core.gui.SettingsService(database);
        this.nicknameService = new NicknameService(this);
        this.authWelcomeService = new AuthWelcomeService(this);
        this.authWelcomeService.register();
        this.notifyService = new NotifyService(this);
        this.coreMenu = new CoreMenu(this);
        this.combatHudTask = new CombatHudTask(this);
        this.clearLagTask = new ClearLagTask(this);
        getServer().getPluginManager().registerEvents(new UtilityCombatListener(this), this);
        this.clearLagTask.start();
        this.sectService = new SectService(this);
        this.sectService.start();
        this.enchantLoreListener = new EnchantLoreListener(this);
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getPluginManager().registerEvents(this.enchantLoreListener, this);
        registerChatListener();
        combatHudTask.start();

        // 7. Hook mềm
        vaultHooked = Bukkit.getPluginManager().getPlugin("Vault") != null;
        luckPermsHooked = Bukkit.getPluginManager().getPlugin("LuckPerms") != null;
        papiHooked = Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null;

        // 8. Tác vụ sidebar mỗi 20 ticks (không vòng lặp toàn bộ mỗi tick)
        long period = Math.max(20L, getConfig().getLong("scoreboard.refresh-ticks", 20L));
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (Player p : Bukkit.getOnlinePlayers()) sidebarService.refresh(p);
        }, 40L, period);
        Bukkit.getScheduler().runTaskTimer(this, () -> sidebarService.tick(), 20L, 10L);

        // 8a. Cập nhật tên tướng nhấp nháy theo chu kỳ 3 giây trên Sidebar
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (Player p : Bukkit.getOnlinePlayers()) sidebarService.refresh(p);
        }, 60L, 60L);

        // 8b. L2.5: BossBar gọn gàng (tím tiên) hiển thị Online + TPS
        if (getConfig().getBoolean("l2-bossbar.enabled", true)) {
            String bbTitle = getConfig().getString("l2-bossbar.title", "Tây Du");
            l2BossBarResume = Bukkit.createBossBar(
                    "§d✦ §f" + bbTitle + " §8· §a" + Bukkit.getOnlinePlayers().size()
                            + " §7người §8· §bTPS " + tpsColored(),
                    org.bukkit.boss.BarColor.PURPLE, org.bukkit.boss.BarStyle.SOLID);
            for (Player p : Bukkit.getOnlinePlayers()) l2BossBarResume.addPlayer(p);
            Bukkit.getScheduler().runTaskTimer(this, () -> {
                if (l2BossBarResume == null) return;
                String t = "§d✦ §f" + bbTitle + " §8· §a" + Bukkit.getOnlinePlayers().size()
                        + " §7người §8· §bTPS " + tpsColored();
                l2BossBarResume.setTitle(t);
                for (Player p : Bukkit.getOnlinePlayers()) {
                    if (!l2BossBarResume.getPlayers().contains(p)) l2BossBarResume.addPlayer(p);
                }
            }, 40L, 60L);
        }

        // 9. Flush dữ liệu bẩn định kỳ (async, mặc định 60 giây)
        long flushTicks = Math.max(100L, getConfig().getLong("database.flush-seconds", 60L) * 20L);
        Bukkit.getScheduler().runTaskTimerAsynchronously(this, () -> database.flushDirty(false), flushTicks, flushTicks);

        // P44: Khởi tạo & đăng ký quyền lợi rank + /thongbao, /pv, /kit, /fly, /heal, /feed, /thebai, /giatoc
        rankPerks = new RankPerksHandler(this);
        getServer().getPluginManager().registerEvents(rankPerks, this);

        // 10. Phản hồi cho /phongadmin
        adminRegistry.registerPage(new AdminRegistry.AdminPage() {
            @Override public String id() { return "core"; }
            @Override public int order() { return 0; }
            @Override public String title() { return "PhongCore"; }
            @Override public List<String> lines() { return coreStatusLines(); }
        });

        if (getConfig().getBoolean("announce-on-start", true)) {
            Bukkit.broadcast(TextStyle.plainStyle(Component.text(PREFIX + BRAND + " §7- §f" + AUTHOR
                    + " | PhongCore 2.0.0 sẵn sàng.").color(NamedTextColor.AQUA)));
        }
        getLogger().info("PhongCore 2.0.0 enabled — tác giả " + AUTHOR
                + " | Vault=" + vaultHooked + " LuckPerms=" + luckPermsHooked + " PAPI=" + papiHooked);
    }

    @Override
    public void onDisable() {
        if (l2BossBarResume != null) {
            try { l2BossBarResume.removeAll(); } catch (Throwable ignored) { }
            l2BossBarResume = null;
        }
        for (Player p : Bukkit.getOnlinePlayers()) {
            try {
                sidebarService.removePlayer(p.getUniqueId());
                p.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
            } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongCore/core/src/main/java/vn/aphongvn/phong/core/PhongCore.java", ignored); }
        }
        if (database != null) {
            database.shutdown();
        }
        try { Bukkit.getServicesManager().unregisterAll(this); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongCore/core/src/main/java/vn/aphongvn/phong/core/PhongCore.java", ignored); }
        getLogger().info("PhongCore disabled.");
    }

    private PlatformAdapter loadPlatformAdapter() {
        String ver = safeBukkitVersion();
        boolean modern = isModernVersion(ver);
        String[] candidates = modern
                ? new String[]{"vn.aphongvn.phong.adapter.modern.ModernPlatformAdapter",
                               "vn.aphongvn.phong.adapter.legacy.LegacyPlatformAdapter"}
                : new String[]{"vn.aphongvn.phong.adapter.legacy.LegacyPlatformAdapter",
                               "vn.aphongvn.phong.adapter.modern.ModernPlatformAdapter"};
        for (String cls : candidates) {
            try {
                Class<?> c = Class.forName(cls);
                Object obj = c.getDeclaredConstructor().newInstance();
                if (obj instanceof PlatformAdapter pa) return pa;
            } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongCore/core/src/main/java/vn/aphongvn/phong/core/PhongCore.java", ignored); }
        }
        // Fallback tối thiểu (không nên xảy ra)
        throw new IllegalStateException("Không nạp được PlatformAdapter nào!");
    }

    private static String safeBukkitVersion() {
        try { return String.valueOf(Bukkit.getBukkitVersion()); } catch (Throwable t) { return "unknown"; }
    }

    static boolean isModernVersion(String ver) {
        if (ver == null) return false;
        int[] v = parseVersion(ver);
        int minor = v[1];
        return minor >= 21;
    }

    static int[] parseVersion(String ver) {
        try {
            String clean = ver.replaceAll("[^0-9.].*$", "");
            String[] p = clean.split("\\.");
            int major = p.length > 0 ? Integer.parseInt(p[0]) : 0;
            int minor = p.length > 1 ? Integer.parseInt(p[1]) : 0;
            return new int[]{major, minor};
        } catch (Throwable t) {
            return new int[]{1, 16};
        }
    }

    // ===================== SIDEBAR CORE =====================

    private void registerCoreSidebar() {
        sidebarService.registerSection(new SidebarService.Section() {
            @Override public String id() { return "player"; }
            @Override public int order() { return 10; }
            @Override public String title() { return TextStyle.smallCapsVi("PLAYER"); }
            @Override public List<String> lines(Player p) {
                List<String> out = new ArrayList<>();
                String hero = heroOf(p);
                int rank = rankOf(p);
                String rHex = TextStyle.hexTag(RankCatalog.realmHex(rank));
                out.add(TextStyle.bold("§e▸ §b" + TextStyle.smallCapsVi("PLAYER")));
                out.add("§9│ §f" + TextStyle.smallCapsVi("Tên") + ": §a" + p.getName());
                out.add("§9│ §f" + TextStyle.smallCapsVi("Tướng") + ": " + styledSidebarHero(hero));
                out.add("§9│ §f" + TextStyle.smallCapsVi("Cảnh giới") + ": " + rHex + TextStyle.bold(RankCatalog.realmName(rank)));
                out.add("§9│ §f" + TextStyle.smallCapsVi("Linh Thạch") + ": §6" + balanceOf(p));
                out.add("§9│ §f" + TextStyle.smallCapsVi("Tộc") + ": §d" + raceOf(p));
                out.add("§9│ §f" + TextStyle.smallCapsVi("Thẻ bài") + ": §e" + cardCountOf(p) + "§8/§e21");
                out.add("§9│ §f" + TextStyle.smallCapsVi("Tông môn") + ": §b" + clanOf(p));
                out.add("§9│ §f" + TextStyle.smallCapsVi("Thiên phú") + ": §d" + talentOf(p));
                out.add("§9│ §f" + TextStyle.smallCapsVi("Linh Thạch Thượng Cổ") + ": §6" + lttcOf(p));
                return out;
            }
        });
        sidebarService.registerSection(new SidebarService.Section() {
            @Override public String id() { return "world"; }
            @Override public int order() { return 20; }
            @Override public String title() { return TextStyle.smallCapsVi("SERVER"); }
            @Override public List<String> lines(Player p) {
                List<String> out = new ArrayList<>();
                String nowStr = java.time.LocalDateTime.now(java.time.ZoneId.of("Asia/Ho_Chi_Minh"))
                        .format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss dd/MM"));
                String dateStr = java.time.LocalDate.now(java.time.ZoneId.of("Asia/Ho_Chi_Minh"))
                        .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                out.add(TextStyle.bold("§e▸ §b" + TextStyle.smallCapsVi("SERVER")));
                out.add("§9│ §f" + TextStyle.smallCapsVi("Ngày") + ": §a" + dateStr);
                out.add("§9│ §f" + TextStyle.smallCapsVi("Giờ thực") + ": §d" + nowStr);
                double tps = Math.min(20.0, Bukkit.getTPS()[0]);
                out.add("§9│ §f" + TextStyle.smallCapsVi("TPS") + ": " + (tps >= 18.0 ? "§a" : "§c") + String.format(Locale.ROOT, "%.1f", tps));
                return out;
            }
        });
    }

    /** P48: dòng Thiên Phú trên Sidebar (lấy theo Tộc hiện tại, mặc định 0 điểm). */
    private String talentOf(Player p) {
        if (p == null) return "0 điểm";
        try {
            var rpg = Bukkit.getPluginManager().getPlugin("PhongRpg");
            if (rpg != null) {
                Object v = rpg.getClass().getMethod("talentSummary", Player.class).invoke(rpg, p);
                if (v != null && !String.valueOf(v).isBlank()) return String.valueOf(v);
            }
        } catch (Throwable ignored) { }
        return "0 điểm";
    }

    /** P48: số dư Linh Thạch Thượng Cổ (PX Donate) — lưu config donate.balance.<uuid>. */
    public long lttcOf(Player p) {
        if (p == null) return 0L;
        return getConfig().getLong("donate.balance." + p.getUniqueId(), 0L);
    }

    public long addLttc(Player p, long amount) {
        if (p == null || amount == 0) return 0L;
        long next = Math.max(0L, lttcOf(p) + amount);
        getConfig().set("donate.balance." + p.getUniqueId(), next);
        saveConfig();
        return next;
    }

    /** Tên tướng trên Sidebar: màu theo phẩm chất + hiệu ứng nhấp nháy 2 trạng thái như lúc mua mới. */
    private static String styledSidebarHero(String hero) {
        if (hero == null || hero.isEmpty()) return "§7Chưa chọn";
        try {
            var rpg = Bukkit.getPluginManager().getPlugin("PhongRpg");
            if (rpg != null) {
                Class<?> hc = rpg.getClass().getClassLoader().loadClass("vn.tntd.rpg.HeroCatalog");
                String rar = String.valueOf(hc.getMethod("rarityOf", String.class).invoke(null, hero)).toUpperCase(Locale.ROOT);
                boolean blink = (System.currentTimeMillis() / 600L) % 2 == 0;
                String hexStart, hexEnd;
                switch (rar) {
                    case "HUYEN": hexStart = "#FFD700"; hexEnd = "#FF6A00"; break;
                    case "TUYET": hexStart = "#C084FC"; hexEnd = "#F472B6"; break;
                    case "HIEM": hexStart = "#38BDF8"; hexEnd = "#818CF8"; break;
                    case "MIEN_PHI": hexStart = "#34D399"; hexEnd = "#A7F3D0"; break;
                    default: hexStart = "#E2E8F0"; hexEnd = "#94A3B8"; break;
                }
                String col = TextStyle.hexTag(blink ? hexEnd : hexStart);
                return col + (blink ? "✦ " : "✧ ") + TextStyle.bold(hero);
            }
        } catch (Throwable ignored) { }
        return "§6" + TextStyle.bold(hero);
    }

    private int cardCountOf(Player p) {
        try {
            if (p == null || database == null) return 0;
            String raw = database.get(p.getUniqueId(), "thebai_cards");
            if (raw == null || raw.isBlank()) return 0;
            return raw.split(",").length;
        } catch (Throwable ignored) { return 0; }
    }

    private String clanOf(Player p) {
        if (p == null) return "Chưa có";
        String c = getConfig().getString("clans.members." + p.getUniqueId(), "");
        return (c == null || c.isBlank()) ? "Chưa có" : c;
    }

    /** Chủng tộc hiện tại lấy từ PhongRpg (mặc định Phàm nhân). */
    public String raceOf(Player p) {
        try {
            if (p == null) return "Phàm nhân";
            CultivationService c = cultivation();
            if (c != null) return c.raceOf(p.getUniqueId());
        } catch (Throwable ignored) { }
        return "Phàm nhân";
    }

    /** Vùng/cõi hiện tại lấy từ PhongWorld (mặc định Trung Tâm). */
    public String zoneOf(Player p) {
        if (p == null) return "Trung Tâm";
        if (p.getWorld() == null) return "Trung Tâm";
        if ("world_hub".equals(p.getWorld().getName())) return "Đại Sảnh";
        try {
            var world = Bukkit.getPluginManager().getPlugin("PhongWorld");
            if (world != null) {
                Object realms = world.getClass().getMethod("realms").invoke(world);
                Object realm = realms.getClass().getMethod("realmAt", org.bukkit.Location.class).invoke(realms, p.getLocation());
                if (realm != null) {
                    Object display = realm.getClass().getField("display").get(realm);
                    if (display != null) return String.valueOf(display);
                }
            }
        } catch (Throwable ignored) { }
        return friendlyWorldName(p.getWorld().getName());
    }

    /** Tên bản đồ thân thiện cho sidebar/chat/GUI (5 Cõi = 5 Minecraft World độc lập). */
    public static String friendlyWorldName(String worldName) {
        if (worldName == null) return "Đại Sảnh Tây Du";
        switch (worldName.toLowerCase(Locale.ROOT)) {
            case "world_hub": return "Đại Sảnh Tây Du";
            case "world_hoa_qua_son": return "Hoa Quả Sơn";
            case "world_long_cung": return "Long Cung";
            case "world_dia_phu": return "Địa Phủ";
            case "world_thien_dinh": return "Thiên Đình";
            case "world_tay_thien": return "Tây Thiên";
            case "world": return "Thế Giới Sinh Tồn";
            case "world_nether": return "U Minh Địa Phủ";
            case "world_the_end": return "Hỗn Độn Thiên Vực";
            default: return worldName;
        }
    }

    public String questOf(Player p) {
        try {
            CultivationService c = cultivation();
            if (c != null && p != null) return c.questOf(p.getUniqueId());
        } catch (Throwable ignored) { }
        return "Chưa nhận";
    }

    public String eventOf(Player p) {
        try {
            CultivationService c = cultivation();
            if (c != null && p != null) return c.eventOf(p.getUniqueId());
        } catch (Throwable ignored) { }
        return "Chưa có";
    }

    private final long startedAt = System.currentTimeMillis();

    public String uptimeStr() {
        long s = Math.max(0L, (System.currentTimeMillis() - startedAt) / 1000L);
        long h = s / 3600, m = (s % 3600) / 60;
        return String.format("%02d:%02d", h, m);
    }

    public int maxPlayers() {
        try {
            int n = Bukkit.getMaxPlayers();
            return n > 0 ? n : 50;
        } catch (Throwable t) { return 50; }
    }

    public String tpsColored() {
        try {
            double tps = Math.min(20.0, Bukkit.getTPS()[0]);
            String col = tps >= 18.0 ? "§a" : tps >= 15.0 ? "§e" : "§c";
            return col + String.format(java.util.Locale.ROOT, "%.1f", tps);
        } catch (Throwable t) { return "§a20.0"; }
    }
    public String sidebarTitleComponent() {
        return "Thiếu Niên Tây Du";
    }

    private long playSecondsOf(Player p) {
        try {
            return p.getStatistic(org.bukkit.Statistic.PLAY_ONE_MINUTE) / 20L;
        } catch (Throwable t) {
            return 0L;
        }
    }

    private static String formatDuration(long seconds) {
        long s = Math.max(0, seconds);
        long h = s / 3600;
        long m = (s % 3600) / 60;
        long sec = s % 60;
        if (h > 0) return h + "g " + m + "p " + sec + "s";
        if (m > 0) return m + "p " + sec + "s";
        return sec + "s";
    }

    // ===================== EVENTS =====================

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPreLogin(AsyncPlayerPreLoginEvent e) {
        try {
            database.loadAsync(e.getUniqueId(), e.getName()).get();
        } catch (Throwable t) {
            getLogger().severe("Lỗi prelogin loadAsync: " + t);
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        e.joinMessage(TextStyle.plainStyle(Component.text("§8[§bTNTD§8] §a" + p.getName() + " §fđã tham gia máy chủ.")));
        PlayerProfile pr = database.getCached(p.getUniqueId());
        if (pr.isSaveBlocked()) {
            messageService.send(p, "admin.db-fail");
        }
        // P48: sảnh xác thực barrier — người chơi chưa đăng nhập đứng trên nền barrier, không block nào quanh người
        try {
            if (authWelcomeService != null && !authWelcomeService.isAuthMeAuthenticated(p)) {
                Bukkit.getScheduler().runTaskLater(this, () -> {
                    if (p.isOnline() && authWelcomeService != null && !authWelcomeService.isAuthMeAuthenticated(p)) {
                        authWelcomeService.teleportToAuthLobby(p);
                    }
                }, 5L);
            }
        } catch (Throwable ignored) { }
        // Chào mừng sau khi AuthMe xác thực (tránh trùng lặp thông báo login/register); không có AuthMe thì chào ngay.
        if (authWelcomeService != null) authWelcomeService.scheduleAfterJoin(p);
        else Bukkit.getScheduler().runTaskLater(this, () -> { if (p.isOnline()) sendWelcome(p); }, 10L);
        sidebarService.refresh(p);
        // L4.2: cập nhật chuỗi ngày chơi liên tiếp (daily streak) lưu module_data "streak"
        try {
            UUID uid = p.getUniqueId();
            String raw = database.get(uid, "core_streak");
            long today = java.time.LocalDate.now().toEpochDay();
            long last = -1, count = 0;
            if (raw != null && raw.contains(":")) {
                String[] kv = raw.split(":", 2);
                last = Long.parseLong(kv[0].trim());
                count = Long.parseLong(kv[1].trim());
            }
            if (last != today) {
                long nextCount = (last == today - 1) ? count + 1 : 1;
                database.put(uid, "core_streak", today + ":" + nextCount);
            }
        } catch (Throwable ignored) { }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        Player p = e.getPlayer();
        e.quitMessage(TextStyle.plainStyle(Component.text(PREFIX + p.getName() + " đã rời đi.")
                .color(NamedTextColor.GRAY)));
        UUID id = p.getUniqueId();
        nicknameInputUntil.remove(id);
        if (authWelcomeService != null) authWelcomeService.clear(id);
        sidebarService.removePlayer(id);
        // Flush trực tiếp (đồng bộ) cho người chơi rời đi — không đợi chu kỳ 60s
        database.flushPlayerSync(id);
    }

    // ===================== HELPERS CHO MODULE =====================

    public PlatformAdapter adapter() { return adapter; }
    public SectService sects() { return sectService; }
    public Database database() { return database; }
    public EconomyService economy() { return economy; }
    public NicknameService nicknameService() { return nicknameService; }

    public String nicknamePlain(UUID id, String fallback) {
        return nicknameService == null ? fallback : nicknameService.plainOrDefault(id, fallback);
    }

    public String nicknameDisplay(Player p) {
        if (p == null) return "";
        return nicknameService == null ? p.getName() : nicknameService.displayOf(p.getUniqueId(), p.getName());
    }

    public String nicknameColorKey(UUID id) {
        return nicknameService == null ? "TRANG" : nicknameService.colorKeyOf(id);
    }

    /** P47: mở khung chat chờ người chơi gõ phím/số ô muốn gán cho 1 chiêu (mặc định 1-4). */
    public void beginSkillInput(Player p, int[] currentHotbar) {
        if (p == null) return;
        skillInputUntil.put(p.getUniqueId(), System.currentTimeMillis() + 60_000L);
        skillInputSlot.put(p.getUniqueId(), 0);
        msg(p, "§eGõ số phím ô muốn gán cho Chiêu 1 (1-9), rồi Chiêu 2, 3, 4 — cách nhau dấu cách hoặc gửi lần lượt.");
        msg(p, "§7Hiện tại: " + (currentHotbar == null ? "1 2 3 4" : (currentHotbar[0] + 1) + " " + (currentHotbar[1] + 1) + " " + (currentHotbar[2] + 1) + " " + (currentHotbar[3] + 1)) + " §8· §7Gõ §ccancel §7để hủy.");
    }

    public void cancelSkillInput(Player p) {
        if (p != null) { skillInputUntil.remove(p.getUniqueId()); skillInputSlot.remove(p.getUniqueId()); }
    }

    private void finishSkillInput(Player p, String input) {
        Long until = skillInputUntil.get(p.getUniqueId());
        if (until == null) return;
        if (System.currentTimeMillis() > until) { skillInputUntil.remove(p.getUniqueId()); skillInputSlot.remove(p.getUniqueId()); return; }
        if (input == null) return;
        String trimmed = input.trim();
        if (trimmed.equalsIgnoreCase("cancel") || trimmed.equalsIgnoreCase("huy")) {
            cancelSkillInput(p);
            msg(p, "§7Đã hủy nhập phím chiêu.");
            return;
        }
        String[] parts = trimmed.split("[\\s,]+");
        int idx = skillInputSlot.getOrDefault(p.getUniqueId(), 0);
        for (String part : parts) {
            try {
                int num = Integer.parseInt(part.trim());
                if (num < 1 || num > 9) { msg(p, "§cPhím phải nằm trong khoảng 1-9."); return; }
                if (idx < 4) {
                    boolean ok = settingsService != null && settingsService.setSkillSlot(p.getUniqueId(), idx, num - 1);
                    if (!ok) { msg(p, "§cPhím §e" + num + " §cđã được gán cho chiêu khác, hãy chọn số khác."); return; }
                    idx++;
                }
            } catch (NumberFormatException ex) {
                msg(p, "§cHãy gõ số ô phím từ 1 đến 9 (ví dụ: 1 2 3 4).");
                return;
            }
        }
        skillInputSlot.put(p.getUniqueId(), idx);
        if (idx >= 4) {
            skillInputUntil.remove(p.getUniqueId());
            skillInputSlot.remove(p.getUniqueId());
            msg(p, "§a✔ Đã lưu phím chiêu mới! Đang áp dụng lại 4 ô kỹ năng...");
            syncHeroSkillItems(p);
        } else {
            msg(p, "§eĐã nhận Chiêu " + idx + " — tiếp tục gõ phím ô cho Chiêu " + (idx + 1) + " (1-9):");
        }
    }

    private void syncHeroSkillItems(Player p) {
        try {
            var rpg = Bukkit.getPluginManager().getPlugin("PhongRpg");
            if (rpg == null) return;
            Object hi = rpg.getClass().getMethod("heroItems").invoke(rpg);
            Object svc = rpg.getClass().getMethod("rpg").invoke(rpg);
            Object pr = svc.getClass().getMethod("get", Player.class).invoke(svc, p);
            String hero = String.valueOf(pr.getClass().getField("hero").get(pr));
            if (hero != null && !hero.isEmpty() && hi != null) {
                hi.getClass().getMethod("give", Player.class, String.class).invoke(hi, p, hero);
            }
        } catch (Throwable ignored) { }
    }

    /** Bật chế độ nhập biệt danh trong chat (tối đa 60 giây) cho /nickname và GUI. */
    public void beginNicknameInput(Player p) {
        if (p == null) return;
        nicknameInputUntil.put(p.getUniqueId(), System.currentTimeMillis() + 60_000L);
        msg(p, "§eHãy gõ biệt danh mới trong chat (3–16 ký tự) trong 60 giây, hoặc gõ §f/nickname cancel §eđể hủy.");
    }

    public void cancelNicknameInput(Player p) {
        if (p != null) nicknameInputUntil.remove(p.getUniqueId());
    }

    /** Gửi thông báo chào mừng sau xác thực (không lộ mật khẩu, không gửi trước đăng nhập). */
    public void sendWelcome(Player p) {
        if (p == null || !p.isOnline()) return;
        try { adapter.sendTitle(p, "§6✦ Thiếu Niên Tây Du ✦", "§7Chào mừng, §f" + p.getName() + " §8· §e/tntd §7mở Đại Sảnh", 10, 50, 15); }
        catch (Throwable ignored) { }
        try { if (notifyService != null) notifyService.send(p, NotifyService.Level.INFO, "Chào mừng " + p.getName() + " — /tntd mở Menu · /help hướng dẫn", 4500L); }
        catch (Throwable ignored) { }
        p.sendMessage(TextStyle.plainStyle(TextStyle.legacy("§8§m────────────────────────────────")));
        p.sendMessage(TextStyle.plainStyle(TextStyle.legacy("§6✦ §fThiếu Niên Tây Du §7— Chào " + p.getName() + "!")));
        p.sendMessage(TextStyle.plainStyle(TextStyle.legacy("§7Tướng: §f" + (heroOf(p).isEmpty() ? "chưa chọn (bấm /hero)" : heroOf(p))
                + " §8· §7Trực tuyến: §a" + Bukkit.getOnlinePlayers().size() + "§7/§f" + maxPlayers())));
        String loginTime = java.time.LocalDateTime.now(java.time.ZoneId.of("Asia/Ho_Chi_Minh"))
                .format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss dd/MM/yyyy"));
        p.sendMessage(TextStyle.plainStyle(TextStyle.legacy("§7Giờ đăng nhập: §f" + loginTime + " §8· §7Chơi liên tiếp: §a" + streakDaysOf(p) + " §7ngày")));
        p.sendMessage(TextStyle.plainStyle(TextStyle.legacy("§e▸ /tntd §7Menu · §e/hero §7Tướng · §e/heroshop §7Mua tướng · §e/help §7Hướng dẫn")));
        p.sendMessage(TextStyle.plainStyle(TextStyle.legacy("§8§m────────────────────────────────")));
    }
    private int streakDaysOf(Player p) {
        try {
            String raw = database.get(p.getUniqueId(), "core_streak");
            if (raw != null && raw.contains(":")) {
                String[] kv = raw.split(":", 2);
                return (int) Long.parseLong(kv[1].trim());
            }
        } catch (Throwable ignored) { }
        return 1;
    }

    public MessageService messages() { return messageService; }
    public MenuService menus() { return menuService; }
    public SidebarService sidebar() { return sidebarService; }
    public AdminRegistry admin() { return adminRegistry; }
    public ActionRegistry actions() { return actionRegistry; }
    public CoreMenu coreMenu() { return coreMenu; }
    public CombatHudTask combatHud() { return combatHudTask; }
    public vn.aphongvn.phong.core.gui.SettingsService settingsService() { return settingsService; }
    public NotifyService notifyService() { return notifyService; }

    /** Mở HelpGui 54 ô cho người chơi (dùng chung cho /help, /guide, NPC hướng dẫn). */
    public void openHelpGui(Player p, boolean isAdmin) {
        if (p == null) return;
        new vn.aphongvn.phong.core.gui.HelpGui(menuService).open(p, isAdmin);
    }

    // ===================== CHAT LISTENER (Chặng 7.3 — escape MiniMessage, hover card, 0 bold) =====================

    private RankPerksHandler rankPerks;
    private final java.util.Map<UUID, String> lastChatMsg = new java.util.concurrent.ConcurrentHashMap<>();
    private final java.util.Map<UUID, Integer> lastChatRepeat = new java.util.concurrent.ConcurrentHashMap<>();

    /** Listener chat toàn cục (P44): chặn mã màu/in đậm (không còn sót chữ c khi nhập mã màu), chống spam lặp >3 lần,
     *  phát Adventure Component có badge pixel + vế trước dấu : thụt lùi smallcap trắng + hover/click /profile. */
    @SuppressWarnings("deprecation")
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onChat(org.bukkit.event.player.AsyncPlayerChatEvent e) {
        try {
            Player p = e.getPlayer();
            // P47: xử lý nhập phím chiêu từ chat (tùy chọn thay vì bấm nút xoay vòng)
            if (skillInputUntil.containsKey(p.getUniqueId())) {
                e.setCancelled(true);
                final String input = e.getMessage() == null ? "" : e.getMessage();
                Bukkit.getScheduler().runTask(this, () -> { if (p.isOnline()) finishSkillInput(p, input); });
                return;
            }
            Long until = nicknameInputUntil.get(p.getUniqueId());
            if (until != null) {
                if (System.currentTimeMillis() <= until) {
                    e.setCancelled(true);
                    final String input = e.getMessage() == null ? "" : e.getMessage();
                    Bukkit.getScheduler().runTask(this, () -> { if (p.isOnline()) finishNicknameInput(p, input); });
                    return;
                }
                nicknameInputUntil.remove(p.getUniqueId());
            }
            String raw = e.getMessage() == null ? "" : e.getMessage();
            // P47 (M1-11): cho phép người chơi dùng mã màu &a / &c / &#RRGGBB (tự động gỡ mã in đậm,
            // chuẩn hoá sang legacy §; loại bỏ thẻ MiniMessage để không thể giả mạo thông báo hệ thống).
            String safe = raw.replace("<", "").replace(">", "");
            safe = TextStyle.normalizeColors(safe).trim();
            if (safe.isEmpty()) {
                e.setCancelled(true);
                return;
            }
            // Cắt độ dài theo ký tự hiển thị (không đếm mã màu)
            if (vn.aphongvn.phong.api.LoreComposer.visibleLength(safe) > 180) {
                safe = safe.substring(0, Math.min(safe.length(), 240));
            }

            // Chống spam lặp: ẩn/chặn nếu gửi giống hệt >3 lần liên tiếp
            UUID uid = p.getUniqueId();
            String norm = safe.toLowerCase(Locale.ROOT);
            String prev = lastChatMsg.put(uid, norm);
            int rep = norm.equals(prev) ? lastChatRepeat.merge(uid, 1, Integer::sum) : 1;
            if (!norm.equals(prev)) lastChatRepeat.put(uid, 1);
            if (rep > 3) {
                e.setCancelled(true);
                Bukkit.getScheduler().runTask(this, () -> {
                    if (p.isOnline()) msg(p, "§c✕ Bạn đã nhắn lặp lại tin nhắn này quá nhiều lần - vui lòng thử lại sau!");
                });
                return;
            }

            final String finalSafe = safe;
            final java.util.Set<Player> recipients = new java.util.HashSet<>(e.getRecipients());
            e.setCancelled(true);
            Bukkit.getScheduler().runTask(this, () -> broadcastRichChat(p, finalSafe, recipients));
        } catch (Throwable t) {
            vn.aphongvn.phong.api.Diag.warn("PhongCore.onChat", t);
        }
    }

    private void broadcastRichChat(Player p, String safeMsg, java.util.Set<Player> recipients) {
        if (p == null) return;
        String group = groupOf(p);
        RankCatalog.RankDef rk = RankCatalog.resolve(group);
        int realm = rankOf(p);
        int stage = stageOf(p);
        String realmName = RankCatalog.realmName(realm);
        String realmHex = RankCatalog.realmHex(realm);
        String hero = heroOf(p);
        String race = raceOf(p);
        String nick = nicknameDisplay(p);
        double lt = economy() == null ? 0.0 : economy().getBalance(p.getUniqueId());

        String hoverText = "§6✦ §f" + p.getName()
                + "\n  §f" + TextStyle.smallCapsVi("Hạng") + ": " + rk.legacy + rk.display
                + "\n  §f" + TextStyle.smallCapsVi("Cảnh giới") + ": " + TextStyle.hexTag(realmHex) + realmName + " §8(§e" + realm + "/" + RankCatalog.RANK_COUNT + " · Tầng " + stage + "/9§8)"
                + "\n  §f" + TextStyle.smallCapsVi("Tướng") + ": §e" + (hero.isEmpty() ? "Chưa chọn" : hero)
                + "\n  §f" + TextStyle.smallCapsVi("Tộc") + ": §d" + race
                + "\n  §f" + TextStyle.smallCapsVi("Linh Thạch") + ": §a" + String.format(java.util.Locale.ROOT, "%,.0f", lt)
                + "\n§8" + "─".repeat(28)
                + "\n  §b▸ Bấm để xem hồ sơ /hoso " + p.getName();

        // P47 (M1-03): hiện huy hiệu cảnh giới tiếng Việt có dấu đầy đủ: [Phàm Nhân] ... [Sáng Thế]
        boolean isStaff = RankCatalog.isAdminGroup(group) || "helper".equalsIgnoreCase(group);
        Component badgeComp = isStaff ? RankCatalog.badgeGlyphComponent(group) : Component.empty();
        Component realmComp = TextStyle.plainStyle(TextStyle.legacy(
                (isStaff ? " " : "") + RankCatalog.realmBadgeLegacy(realm) + " "));
        String tagSuffix = nicknameService() == null ? "" : nicknameService().activeTagSuffix(p.getUniqueId());
        // P46: Tên người chơi trong khung chat dùng chữ bình thường (KHÔNG smallCaps)
        String cleanNick = vn.aphongvn.phong.api.LoreComposer.stripColors(nick);
        Component nameComp = TextStyle.plainStyle(TextStyle.legacy("§f" + cleanNick + tagSuffix))
                .hoverEvent(net.kyori.adventure.text.event.HoverEvent.showText(TextStyle.plainStyle(TextStyle.legacy(hoverText))))
                .clickEvent(net.kyori.adventure.text.event.ClickEvent.runCommand("/hoso " + p.getName()));
        Component msgComp = TextStyle.plainStyle(TextStyle.legacy("§8: §f" + safeMsg));
        Component line = Component.empty().append(badgeComp).append(realmComp).append(nameComp).append(msgComp);

        if (recipients.isEmpty()) {
            for (Player r : Bukkit.getOnlinePlayers()) r.sendMessage(line);
        } else {
            for (Player r : recipients) {
                if (r != null && r.isOnline()) r.sendMessage(line);
            }
        }
        getLogger().info("[TNTD] [CHAT] " + (isStaff ? "[" + rk.display + "] " : "") + "[" + realmName + "] " + p.getName() + ": " + safeMsg);
    }

    private void registerChatListener() {
        // Listener chính là onChat ở trên; chuẩn bị hook modern ChatEvent nếu cần ở tương lai.
    }

    public List<String> registeredActions() {
        return new ArrayList<>(actionRegistry.ids());
    }

    public boolean isVaultHooked() { return vaultHooked; }
    public boolean isLuckPermsHooked() { return luckPermsHooked; }
    public boolean isPapiHooked() { return papiHooked; }

    public void msg(CommandSender to, String text) {
        if (to == null) return;
        if (messageService != null) {
            messageService.sendRaw(to, messageService.prefix() + text);
        } else {
            to.sendMessage(TextStyle.plainStyle(Component.text(PREFIX + text)));
        }
    }

    public void broadcast(String text) {
        Bukkit.broadcast(TextStyle.plainStyle(Component.text(PREFIX + text).color(NamedTextColor.AQUA)));
    }

    public PlayerProfile profile(UUID id) {
        return database.getCached(id);
    }

    /** Lấy CultivationService nếu PhongRpg đã đăng ký. */
    public CultivationService cultivation() {
        try {
            var reg = Bukkit.getServicesManager().getRegistration(CultivationService.class);
            if (reg != null) return reg.getProvider();
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongCore/core/src/main/java/vn/aphongvn/phong/core/PhongCore.java", ignored); }
        return null;
    }

    public int rankOf(Player p) {
        CultivationService c = cultivation();
        if (c != null) return c.rankOf(p.getUniqueId());
        return 1 + tuviLevel(tuviXp(p)) - 1;
    }

    public int stageOf(Player p) {
        CultivationService c = cultivation();
        if (c != null) return c.stageOf(p.getUniqueId());
        return 1;
    }

    public int stepOf(Player p) {
        CultivationService c = cultivation();
        if (c != null) return c.stepOf(p.getUniqueId());
        return 1;
    }

    public String rankName(int rank) {
        CultivationService c = cultivation();
        if (c != null) return c.rankName(rank);
        return legacyRankNames()[Math.max(0, Math.min(RankCatalog.RANK_COUNT - 1, rank - 1))];
    }

    public String heroOf(Player p) {
        CultivationService c = cultivation();
        if (c != null) {
            String h = c.heroOf(p.getUniqueId());
            return h == null ? "" : h;
        }
        return legacyHeroOf(p);
    }

    public int tuviXp(Player p) {
        CultivationService c = cultivation();
        if (c != null) return (int) c.xpOf(p.getUniqueId());
        return legacyXpOf(p);
    }

    public int tuviLevel(int xp) {
        if (xp >= 100000) return 9;
        if (xp >= 50000) return 8;
        if (xp >= 25000) return 7;
        if (xp >= 10000) return 6;
        if (xp >= 4000) return 5;
        if (xp >= 1500) return 4;
        if (xp >= 500) return 3;
        if (xp >= 100) return 2;
        return 1;
    }

    public String tuviRankName(int level) {
        return legacyRankNames()[Math.max(0, Math.min(RankCatalog.RANK_COUNT - 1, level - 1))];
    }

    private static String[] legacyRankNames() {
        return RankCatalog.REALM_NAMES;
    }

    // Đọc dữ liệu cũ từ TntdRpgBridge nếu PhongRpg chưa cài (tương thích chuyển tiếp)
    private int legacyXpOf(Player p) {
        try {
            var bridge = Bukkit.getPluginManager().getPlugin("TntdRpgBridge");
            if (bridge == null) return 0;
            Object pr = bridge.getClass().getMethod("profile", Player.class).invoke(bridge, p);
            if (pr == null) return 0;
            Object v = pr.getClass().getField("xp").get(pr);
            return v instanceof Integer ? (Integer) v : 0;
        } catch (Throwable t) { return 0; }
    }

    private String legacyHeroOf(Player p) {
        try {
            var bridge = Bukkit.getPluginManager().getPlugin("TntdRpgBridge");
            if (bridge == null) return "";
            Object pr = bridge.getClass().getMethod("profile", Player.class).invoke(bridge, p);
            if (pr == null) return "";
            Object v = pr.getClass().getField("hero").get(pr);
            return v == null ? "" : String.valueOf(v);
        } catch (Throwable t) { return ""; }
    }

    /** Primary group từ LuckPerms qua reflection. */
    public String groupOf(Player p) {
        try {
            Class<?> lp = Class.forName("net.luckperms.api.LuckPermsProvider");
            Object provider = lp.getMethod("get").invoke(null);
            Object um = provider.getClass().getMethod("getUserManager").invoke(provider);
            Object user = um.getClass().getMethod("getUser", UUID.class).invoke(um, p.getUniqueId());
            if (user == null) return "player";
            Object g = user.getClass().getMethod("getPrimaryGroup").invoke(user);
            return g == null ? "player" : String.valueOf(g);
        } catch (Throwable t) {
            return "player";
        }
    }

    /** Chuỗi ngày chơi liên tiếp (L4.2) đọc từ module_data core_streak. */
    public int dailyStreak(Player p) {
        if (p == null) return 0;
        try {
            String raw = database.get(p.getUniqueId(), "core_streak");
            if (raw == null || !raw.contains(":")) return 0;
            long last = Long.parseLong(raw.split(":", 2)[0].trim());
            long count = Long.parseLong(raw.split(":", 2)[1].trim());
            long today = java.time.LocalDate.now().toEpochDay();
            if (last == today || last == today - 1) return (int) Math.max(0, count);
            return 0;
        } catch (Throwable ignored) { return 0; }
    }

    public String balanceOf(Player p) {
        if (economy == null) return "0";
        try {
            return String.format("%,.0f", economy.getBalance(p.getUniqueId()));
        } catch (Throwable t) {
            return "0";
        }
    }

    /** Công Đức soulbound của người chơi (qua PhongEconomy.meritPlain). */
    public String meritOf(Player p) {
        if (p == null) return "0 CĐ";
        try {
            var eco = Bukkit.getPluginManager().getPlugin("PhongEconomy");
            if (eco == null) return "0 CĐ";
            Object v = eco.getClass().getMethod("meritPlain", java.util.UUID.class).invoke(eco, p.getUniqueId());
            return v == null ? "0 CĐ" : String.valueOf(v);
        } catch (Throwable t) { return "0 CĐ"; }
    }

    public String formatBalance(OfflinePlayer p) {
        if (economy == null || p == null) return "0";
        return String.format("%,.0f", economy.getBalance(p.getUniqueId()));
    }

    // ===================== ADMIN STATUS =====================

    private String tpsString() {
        try {
            double[] tps = Bukkit.getTPS();
            return String.format("%.2f, %.2f, %.2f", tps[0], tps[1], tps[2]);
        } catch (Throwable t) {
            return "n/a";
        }
    }

    private String msptString() {
        try {
            return String.format("%.2f", Bukkit.getAverageTickTime());
        } catch (Throwable t) {
            return "n/a";
        }
    }

    private List<String> coreStatusLines() {
        List<String> out = new ArrayList<>();
        Runtime rt = Runtime.getRuntime();
        long usedMb = (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024);
        long maxMb = rt.maxMemory() / (1024 * 1024);
        out.add(database != null && database.isConnectionOk()
                ? messageService.format("admin.db-ok", "file", database.file().getName())
                : messageService.raw("admin.db-fail"));
        out.add(messageService.format("admin.tps", "tps", tpsString()));
        out.add(messageService.format("admin.mspt", "mspt", msptString()));
        out.add(messageService.format("admin.heap", "used", usedMb, "max", maxMb));
        out.add(messageService.format("admin.pending", "pending", database == null ? 0 : database.pendingWrites()));
        long last = lastBackup.get();
        out.add(messageService.format("admin.backup-last", "time",
                last <= 0 ? messageService.raw("admin.backup-never")
                        : new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(last))));
        out.add("Platform: " + (adapter == null ? "?" : adapter.name())
                + " | ItemDisplay=" + (adapter != null && adapter.hasItemDisplay()));
        List<String> mods = new ArrayList<>();
        for (String m : new String[]{"PhongCore", "PhongRpg", "PhongSkills", "PhongEconomy", "PhongCraft",
                "PhongBoss", "PhongWorld", "PhongGuard", "PhongBot", "PhongOps"}) {
            if (Bukkit.getPluginManager().getPlugin(m) != null) mods.add(m);
        }
        out.add("Module hoạt động: " + String.join(", ", mods));
        return out;
    }

    // ===================== COMMANDS =====================

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        String name = cmd.getName().toLowerCase();
        switch (name) {
            case "tntd": return handleTntd(sender, args);
            case "menu": return handleMenu(sender);
            case "top": return handleTopCmd(sender, args);
            case "hoso":
            case "profile": return handleHoso(sender, args);
            case "rank": return handleRank(sender);
            case "nickname": return handleNickname(sender, args);
            case "enchants": return handleEnchants(sender);
            case "phongadmin": return handleAdmin(sender, args);
            case "settings": return handleSettings(sender);
            case "help":
            case "guide":
            case "commands": return handleHelp(sender);
            case "report": return handleReport(sender, args);
            case "thongbao": return rankPerks.handleThongBao(sender, args);
            case "kho": return rankPerks.handlePv(sender, args);
            case "kit": return rankPerks.handleKit(sender);
            case "fly": return rankPerks.handleFly(sender);
            case "heal": return rankPerks.handleHeal(sender);
            case "feed": return rankPerks.handleFeed(sender);
            case "repair": return rankPerks.handleRepair(sender);
            case "buff": return rankPerks.handleBuff(sender);
            case "thebai": return rankPerks.handleTheBai(sender, args);
            case "tyvo":
            case "lydau": return handleTyVo(sender, args);
            case "donate":
            case "napcode":
            case "napthe": return handleDonate(sender, args);
            case "donateshop": return handleDonateShop(sender);
            case "tongmon":
            case "giatoc": return handleTongMon(sender, args);
            case "nick": {
                if (!sender.hasPermission("phong.admin") && !sender.isOp()) {
                    messageService.send(sender, "no-permission");
                    return true;
                }
                return handleNickname(sender, args);
            }
            default: return false;
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        String name = cmd.getName().toLowerCase(Locale.ROOT);
        String prefix = args.length == 0 ? "" : args[args.length - 1].toLowerCase(Locale.ROOT);
        List<String> out = new ArrayList<>();
        switch (name) {
            case "tongmon", "giatoc" -> {
                if (args.length == 1) {
                    for (String s : List.of("create", "join", "leave", "info", "list", "linhmach", "congnap", "top", "taodao", "daolanh", "nangcapdao", "chucvu")) if (s.startsWith(prefix)) out.add(s);
                } else if (args.length == 2 && "join".equalsIgnoreCase(args[0])) {
                    var sec = getConfig().getConfigurationSection("clans.list");
                    if (sec != null) for (String k : sec.getKeys(false)) if (k.startsWith(prefix)) out.add(sec.getString(k, k));
                }
            }
            case "kho" -> {
                if (args.length == 1 && sender instanceof Player p) {
                    int max = RankCatalog.vaultLimit(Math.max(1, Math.min(RankCatalog.RANK_COUNT, rankOf(p))));
                    for (int i = 1; i <= max; i++) { String s = String.valueOf(i); if (s.startsWith(prefix)) out.add(s); }
                }
            }
            case "thebai" -> {
                if (args.length == 1) {
                    for (String s : List.of("draw", "free", "info")) if (s.startsWith(prefix)) out.add(s);
                }
            }
            case "nickname" -> {
                if (args.length == 1) {
                    if (sender.isOp() || sender.hasPermission("phong.admin")) {
                        for (String s : List.of("set", "clear", "cancel")) if (s.startsWith(prefix)) out.add(s);
                    }
                }
            }
            case "tntd" -> {
                if (args.length == 1) {
                    for (String s : List.of("help", "status", "actions", "reload", "reward")) if (s.startsWith(prefix)) out.add(s);
                } else if (args.length == 2 && "reward".equalsIgnoreCase(args[0])) {
                    for (Player pl : Bukkit.getOnlinePlayers()) if (pl.getName().toLowerCase(Locale.ROOT).startsWith(prefix)) out.add(pl.getName());
                }
            }
            case "hoso", "profile" -> {
                if (args.length == 1 && sender.hasPermission("phong.profile.others")) {
                    for (Player pl : Bukkit.getOnlinePlayers()) if (pl.getName().toLowerCase(Locale.ROOT).startsWith(prefix)) out.add(pl.getName());
                }
            }
            case "top" -> {
                for (String s : List.of("tien", "tuvi", "dps", "toc", "boss", "shop")) if (s.startsWith(prefix)) out.add(s);
            }
            case "phongadmin" -> {
                if (args.length == 1) {
                    List<String> subs = new ArrayList<>(List.of("status", "reload", "backup", "migrate", "reports", "help", "core", "rpg", "craft", "economy", "world", "boss", "bot", "ops"));
                    for (String s : subs) if (s.startsWith(prefix)) out.add(s);
                } else if (args.length == 2 && "boss".equalsIgnoreCase(args[0])) {
                    for (String s : List.of("list", "spawn", "despawn")) if (s.startsWith(prefix)) out.add(s);
                } else if (args.length == 2 && "rpg".equalsIgnoreCase(args[0])) {
                    for (String s : List.of("give", "set", "resetfails", "migrate")) if (s.startsWith(prefix)) out.add(s);
                } else if (args.length == 2 && "world".equalsIgnoreCase(args[0])) {
                    for (String s : List.of("status", "regions", "nodes", "resetnodes", "mobs", "cleanupmobs", "advance", "integrity")) if (s.startsWith(prefix)) out.add(s);
                } else if (args.length == 2 && "economy".equalsIgnoreCase(args[0])) {
                    for (String s : List.of("report", "rollback", "reconcile")) if (s.startsWith(prefix)) out.add(s);
                } else if (args.length == 2 && "migrate".equalsIgnoreCase(args[0])) {
                    for (String s : List.of("dry-run", "apply")) if (s.startsWith(prefix)) out.add(s);
                } else if (args.length == 2 && "bot".equalsIgnoreCase(args[0])) {
                    for (String s : List.of("keys", "status", "reload")) if (s.startsWith(prefix)) out.add(s);
                }
            }
            default -> { }
        }
        return out;
    }

    /** /report <lý do> — lưu SQL reports (schema v9), giới hạn 3 báo cáo/5 phút, thông báo quản trị viên đang online. */
    private boolean handleReport(CommandSender sender, String[] args) {
        if (!(sender instanceof Player p)) {
            messageService.send(sender, "no-player");
            return true;
        }
        if (!p.hasPermission("phong.report")) {
            messageService.send(sender, "no-permission");
            return true;
        }
        String raw = args == null || args.length == 0 ? "" : String.join(" ", args);
        String reason = vn.aphongvn.phong.core.ReportRules.sanitizeReason(raw);
        if (reason.isEmpty() || reason.length() < 3) {
            messageService.sendRaw(p, "§cDùng: /report <lý do> §7(ít nhất 3 ký tự, tối đa 200).");
            return true;
        }
        long now = System.currentTimeMillis();
        long[] w = reportWindow.computeIfAbsent(p.getUniqueId(), k -> new long[]{now, 0});
        if (vn.aphongvn.phong.core.ReportRules.isNewWindow(w[0], now)) { w[0] = now; w[1] = 0; }
        if (!vn.aphongvn.phong.core.ReportRules.allowSubmit(w[0], (int) w[1], now)) {
            messageService.sendRaw(p, "§cBạn đã gửi quá nhiều báo cáo (tối đa 3 trong 5 phút). Vui lòng thử lại sau.");
            return true;
        }
        w[1]++;
        var loc = p.getLocation();
        database.insertReport(p.getUniqueId().toString(), reason, loc.getWorld() == null ? "?" : loc.getWorld().getName(),
                loc.getX(), loc.getY(), loc.getZ(), now);
        getLogger().info("[Audit] report " + p.getName() + ": " + reason
                + " @" + (loc.getWorld() == null ? "?" : loc.getWorld().getName())
                + " " + Math.round(loc.getX()) + "," + Math.round(loc.getY()) + "," + Math.round(loc.getZ()));
        int notified = 0;
        for (Player admin : Bukkit.getOnlinePlayers()) {
            if (admin.hasPermission("phong.admin") || admin.isOp()) {
                messageService.sendRaw(admin, "§c[REPORT] §f" + p.getName() + "§7: §f" + reason
                        + " §8(@" + (loc.getWorld() == null ? "?" : loc.getWorld().getName())
                        + " " + Math.round(loc.getX()) + ", " + Math.round(loc.getY()) + ", " + Math.round(loc.getZ()) + ")");
                notified++;
            }
        }
        messageService.sendRaw(p, "§aĐã gửi báo cáo tới quản trị viên"
                + (notified == 0 ? " (sẽ được lưu lại để xem xét)" : "") + ".");
        return true;
    }

    /** /caidat — mở SettingsGui (bảng điểm, hiệu ứng, nhạc, AI offline, giao dịch, hồ sơ). */
    private boolean handleSettings(CommandSender sender) {
        if (!(sender instanceof Player p)) {
            messageService.send(sender, "no-player");
            return true;
        }
        if (!p.hasPermission("phong.menu")) {
            messageService.send(sender, "no-permission");
            return true;
        }
        new vn.aphongvn.phong.core.gui.SettingsGui(menuService, settingsService.settings()).open(p);
        return true;
    }

    /** /trogiup + /guide: mở HelpGui 54 ô cho người chơi (ẩn lệnh admin), console nhận dòng rút gọn. */
    private boolean handleHelp(CommandSender sender) {
        boolean isAdmin = sender.hasPermission("phong.admin") || sender.isOp()
                || sender instanceof org.bukkit.command.ConsoleCommandSender;
        if (sender instanceof Player p) {
            if (!p.hasPermission("phong.info")) {
                messageService.send(sender, "no-permission");
                return true;
            }
            new vn.aphongvn.phong.core.gui.HelpGui(menuService).open(p, isAdmin);
            return true;
        }
        messageService.sendRaw(sender, "§6▸ Trợ giúp");
        for (String line : vn.aphongvn.phong.api.ChatFormatter.helpLines(isAdmin)) {
            messageService.sendRaw(sender, " " + line);
        }
        return true;
    }

    private boolean handleTntd(CommandSender sender, String[] args) {
        if (!sender.hasPermission("phong.info")) {
            messageService.send(sender, "no-permission");
            return true;
        }
        if (args.length == 0) {
            if (sender instanceof Player p) {
                // /tntd không tham số → mở MainMenu (CoreMenu) — Chặng 7.3
                coreMenu.open(p);
                return true;
            }
            msg(sender, BRAND + " - tác giả " + AUTHOR);
            msg(sender, "Lệnh: /tntd help | /tntd status | /tntd actions | /tntd reward <player> <money> <xp> <reason> | /tntd reload");
            return true;
        }
        switch (args[0].toLowerCase()) {
            case "help":
                return handleHelp(sender);
            case "reward":
                return handleReward(sender, args);
            case "status":
                msg(sender, "Vault=" + vaultHooked + " | LuckPerms=" + luckPermsHooked
                        + " | PAPI=" + papiHooked + " | Người chơi: " + Bukkit.getOnlinePlayers().size());
                msg(sender, "Platform=" + adapter.name() + " | DB=" + (database.isConnectionOk() ? "OK" : "LỖI"));
                break;
            case "actions":
                msg(sender, "Action đã đăng ký: " + String.join(", ", registeredActions()));
                break;
            case "admin":
                if (!(sender instanceof Player p)) { msg(sender, "§cChỉ người chơi mở được bảng Admin."); return true; }
                if (!p.hasPermission("phong.admin") && !p.isOp()) { messageService.send(sender, "no-permission"); return true; }
                new vn.aphongvn.phong.core.gui.AdminPanelGui(this).open(p);
                return true;
            case "whitelistip":
                if (!sender.hasPermission("phong.admin") && !sender.isOp()) { messageService.send(sender, "no-permission"); return true; }
                return handleWhitelistIp(sender, args);
            case "reload":
                if (!sender.hasPermission("phong.admin")) {
                    messageService.send(sender, "no-permission");
                    break;
                }
                reloadConfig();
                TextStyle.setKeepAccentedUnchanged(getConfig().getBoolean("text.keep-accented-unchanged", true));
                TextStyle.setForcePlain(getConfig().getBoolean("text.force-plain", false));
                if (enchantLoreListener != null) enchantLoreListener.reloadCache();
                messageService.reload();
                messageService.send(sender, "reload-done");
                break;
            default:
                msg(sender, "Lệnh: /tntd help | /tntd status | /tntd actions | /tntd reward <player> <money> <xp> <reason> | /tntd reload");
        }
        return true;
    }

    /** /tntd reward <player> <money> <xp> <reason...> — trao thưởng qua EconomyService + PhongRpg (ghi sổ cái, audit). */
    private boolean handleReward(CommandSender sender, String[] args) {
        if (!sender.hasPermission("phong.admin") && !sender.isOp()
                && !(sender instanceof org.bukkit.command.ConsoleCommandSender)) {
            messageService.send(sender, "no-permission");
            return true;
        }
        if (args.length < 5) {
            msg(sender, "Dùng: /tntd reward <player> <money> <xp> <reason>");
            return true;
        }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            msg(sender, "Không thấy người chơi online: " + args[1]);
            return true;
        }
        double money;
        int xp;
        try {
            money = Double.parseDouble(args[2]);
            xp = Integer.parseInt(args[3]);
        } catch (NumberFormatException ex) {
            msg(sender, "Số không hợp lệ: /tntd reward <player> <money> <xp> <reason>");
            return true;
        }
        if (!Double.isFinite(money) || money < 0 || xp < 0 || money > 1_000_000 || xp > 100_000) {
            msg(sender, "Giá trị thưởng vượt giới hạn.");
            return true;
        }
        String reason = args[4];
        for (int i = 5; i < args.length; i++) reason += " " + args[i];
        String txId = "-";
        if (money > 0 && economy != null) {
            EconomyService.Result res = economy.deposit(target.getUniqueId(), money, reason);
            txId = res.txId == null ? "-" : res.txId;
            if (!res.isSuccess()) {
                msg(sender, "Không cộng được tiền: " + res.message);
                return true;
            }
        }
        int gained = 0;
        if (xp > 0) {
            try {
                var rpg = Bukkit.getPluginManager().getPlugin("PhongRpg");
                if (rpg != null) {
                    Object v = rpg.getClass().getMethod("awardExternalXp", Player.class, int.class, String.class)
                            .invoke(rpg, target, xp, reason);
                    if (v instanceof Number n) gained = n.intValue();
                }
            } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongCore/core/src/main/java/vn/aphongvn/phong/core/PhongCore.java", ignored); }
        }
        getLogger().info("[Audit] reward " + target.getName() + " money=" + money + " xp=" + xp
                + " (" + gained + ") reason=" + reason + " tx=" + txId + " bởi " + sender.getName());
        if (money > 0) {
            try {
                var ecoPlugin = Bukkit.getPluginManager().getPlugin("PhongEconomy");
                if (ecoPlugin != null) {
                    Object f = ecoPlugin.getClass().getMethod("faucet").invoke(ecoPlugin);
                    String rl = reason.toLowerCase();
                    if (rl.contains("quest") || rl.contains("nhiemvu")) {
                        f.getClass().getMethod("recordQuestFaucet", int.class).invoke(f, (int) money);
                    } else if (rl.contains("boss")) {
                        f.getClass().getMethod("recordBossPool", int.class).invoke(f, (int) money);
                    } else {
                        f.getClass().getMethod("recordQuestFaucet", int.class).invoke(f, (int) money);
                    }
                }
            } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongCore/core/src/main/java/vn/aphongvn/phong/core/PhongCore.java", ignored); }
        }
        msg(sender, "Đã thưởng " + target.getName() + ": +" + (long) money + " Linh Thạch, +" + gained
                + " XP (lý do: " + reason + ", tx=" + txId + ")");
        if (sender != target) target.sendMessage(TextStyle.plainStyle(vn.aphongvn.phong.api.TextStyle.legacy("§6[TNTD] §ePhần thưởng: §f+" + (long) money + " Linh Thạch, +" + gained + " XP §7(" + reason + ")")));
        return true;
    }

    /** P47: /top — gợi ý trực tiếp và mở bảng xếp hạng tu vi (/stats top) không lỗi. */
    private boolean handleTopCmd(CommandSender sender, String[] args) {
        if (sender instanceof Player p) {
            p.performCommand("stats top");
            return true;
        }
        msg(sender, "§eDùng: §f/stats top §7(xem bảng xếp hạng tu vi 15 cảnh giới)");
        return true;
    }

    private boolean handleMenu(CommandSender sender) {
        if (!sender.hasPermission("phong.menu")) {
            messageService.send(sender, "no-permission");
            return true;
        }
        if (!(sender instanceof Player p)) {
            messageService.send(sender, "no-player");
            return true;
        }
        coreMenu.open(p);
        return true;
    }

    private boolean handleHoso(CommandSender sender, String[] args) {
        if (!sender.hasPermission("phong.profile")) {
            messageService.send(sender, "no-permission");
            return true;
        }
        if (!(sender instanceof Player p)) {
            messageService.send(sender, "no-player");
            return true;
        }
        String targetName = null;
        UUID targetId = p.getUniqueId();
        String display = p.getName();
        if (args.length >= 1) {
            if (!sender.hasPermission("phong.profile.others")) {
                messageService.send(sender, "no-permission");
                return true;
            }
            targetName = args[0];
            OfflinePlayer op = Bukkit.getOfflinePlayer(targetName);
            if (op == null || (!op.hasPlayedBefore() && op.getUniqueId() == null)) {
                messageService.send(sender, "hoso.not-found", "player", targetName);
                return true;
            }
            targetId = op.getUniqueId();
            display = op.getName() == null ? targetName : op.getName();
        }
        Player online = Bukkit.getPlayer(targetId);
        if (online != null) {
            new ProfileGui(this).open(p, online);
            return true;
        }
        int rank = 1;
        int stage = 1;
        String hero = "";
        long xp = 0L;
        try {
            CultivationService cs = cultivation();
            if (cs != null) {
                rank = cs.rankOf(targetId);
                stage = cs.stageOf(targetId);
                hero = cs.heroOf(targetId);
                xp = cs.xpOf(targetId);
            }
        } catch (Throwable ignored) { }
        String group = "?";
        String money = formatBalance(Bukkit.getOfflinePlayer(targetId));
        messageService.send(sender, "hoso.header");
        messageService.send(sender, "hoso.line-name", "player", display, "group", group, "money", money);
        messageService.send(sender, "hoso.line-cultivation", "rank", rankName(rank) + " (" + stage + "/9)",
                "hero", hero == null || hero.isEmpty() ? "chưa chọn" : hero);
        messageService.send(sender, "hoso.line-xp", "xp", xp);
        return true;
    }

    private boolean handleRank(CommandSender sender) {
        if (!(sender instanceof Player p)) { messageService.send(sender, "no-player"); return true; }
        if (!p.hasPermission("phong.profile")) { messageService.send(sender, "no-permission"); return true; }
        new RankGui(this).open(p);
        return true;
    }

    private boolean handleEnchants(CommandSender sender) {
        if (!(sender instanceof Player p)) { messageService.send(sender, "no-player"); return true; }
        if (!p.hasPermission("phong.info")) { messageService.send(sender, "no-permission"); return true; }
        new EnchantGuideGui(this).open(p);
        return true;
    }

    private boolean handleTongMon(CommandSender sender, String[] args) {
        if (!(sender instanceof Player p)) return rankPerks.handleGiaToc(sender, args);
        String sub = (args != null && args.length > 0) ? args[0].toLowerCase(Locale.ROOT) : "info";
        if (sub.equals("linhmach") || sub.equals("lm") || sub.equals("gui")) {
            if (sectService != null) sectService.openGui(p);
            return true;
        }
        if (sub.equals("congnap") || sub.equals("cn") || sub.equals("nop")) {
            if (sectService != null) sectService.patronize(p, args != null && args.length > 1 && args[1].equalsIgnoreCase("all"));
            return true;
        }
        if (sub.equals("top") || sub.equals("bxh")) {
            if (sectService != null) sectService.showTop(p);
            return true;
        }
        if (sub.equals("taodao") || sub.equals("createdao") || sub.equals("daotongmon")) {
            if (sectService != null) sectService.createIsland(p);
            return true;
        }
        if (sub.equals("daolanh") || sub.equals("daotm") || sub.equals("island")) {
            if (sectService != null) sectService.teleportIsland(p);
            return true;
        }
        if (sub.equals("nangcapdao") || sub.equals("updao")) {
            if (sectService != null) sectService.upgradeIsland(p);
            return true;
        }
        if (sub.equals("chucvu") || sub.equals("role")) {
            if (args != null && args.length >= 3 && sectService != null) {
                String role = args[2].equalsIgnoreCase("truonglao") ? "TruongLao" : (args[2].equalsIgnoreCase("noimon") ? "NoiMon" : "NgoaiMon");
                if (sectService.assignRole(p, args[1], role)) msg(p, "§aĐã đặt chức vụ §e" + role + " §acho §f" + args[1]);
                else msg(p, "§cChỉ Tông Chủ mới đổi được chức vụ thành viên.");
            } else msg(p, "§eDùng: /tongmon chucvu <người chơi> <truonglao|noimon|ngoaimon>");
            return true;
        }
        return rankPerks.handleGiaToc(sender, args);
    }

    /** P48: Lôi Đài Tỷ Võ — đấu giao hữu 1v1: lưu đấu trường hiện tại, không rớt đồ, không mất độ bền. */
    private final java.util.Map<UUID, String> tyvoChallenge = new java.util.concurrent.ConcurrentHashMap<>();

    private boolean handleTyVo(CommandSender sender, String[] args) {
        if (!(sender instanceof Player p)) { msg(sender, "§cChỉ người chơi dùng được /tyvo."); return true; }
        if (args == null || args.length == 0) {
            msg(p, "§6✦ Lôi Đài Tỷ Võ ✦ §fĐấu giao hữu 1v1 an toàn (không rớt đồ, không mất độ bền).");
            msg(p, "§fDùng: §e/tyvo <người chơi> §fđể thách đấu · §e/tyvo accept §fđể đồng ý · §e/tyvo deny §fđể từ chối.");
            return true;
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        if (sub.equals("accept") || sub.equals("deny") || sub.equals("huy")) {
            String challengerName = tyvoChallenge.remove(p.getUniqueId());
            if (challengerName == null) { msg(p, "§cBạn không có lời thách đấu nào."); return true; }
            Player c = Bukkit.getPlayerExact(challengerName);
            if (c == null || !c.isOnline()) { msg(p, "§cNgười thách đấu đã offline."); return true; }
            if (sub.equals("deny") || sub.equals("huy")) {
                msg(p, "§7Đã từ chối lời thách đấu của §f" + c.getName());
                msg(c, "§7" + p.getName() + " §cđã từ chối lời thách đấu của bạn.");
                return true;
            }
            org.bukkit.World hub = Bukkit.getWorld("world_hub");
            if (hub == null) { msg(p, "§cKhông tìm thấy khu Đại Sảnh."); return true; }
            org.bukkit.Location arena = hub.getSpawnLocation();
            try {
                p.teleport(arena.clone().add(3, 0, 0));
                c.teleport(arena.clone().add(-3, 0, 0));
            } catch (Throwable ignored) { }
            msg(p, "§a✔ Bắt đầu trận đấu giao hữu với §e" + c.getName() + "§a! Không rớt đồ, không mất độ bền.");
            msg(c, "§a✔ Bắt đầu trận đấu giao hữu với §e" + p.getName() + "§a!");
            c.setMetadata("tyvo_duel", new org.bukkit.metadata.FixedMetadataValue(this, p.getName()));
            p.setMetadata("tyvo_duel", new org.bukkit.metadata.FixedMetadataValue(this, c.getName()));
            return true;
        }
        Player target = Bukkit.getPlayerExact(args[0]);
        if (target == null || target.equals(p)) { msg(p, "§cKhông tìm thấy người chơi: " + args[0]); return true; }
        tyvoChallenge.put(target.getUniqueId(), p.getName());
        msg(p, "§eĐã gửi lời thách đấu tới §f" + target.getName() + "§e. Họ cần gõ §a/tyvo accept §eđể đồng ý.");
        msg(target, "§e⚔ " + p.getName() + " §fthách đấu bạn tại Lôi Đài! Gõ §a/tyvo accept §fhoặc §c/tyvo deny");
        return true;
    }

    /** P48: Donate / nạp mã — quy đổi 1đ = 2 Linh Thạch Thượng Cổ (quy đổi hiện bằng mã code). */
    private boolean handleDonate(CommandSender sender, String[] args) {
        if (!(sender instanceof Player p)) { msg(sender, "§cChỉ người chơi dùng được /donate."); return true; }
        if (args == null || args.length == 0) {
            msg(p, "§6✦ Donate Thiếu Niên Tây Du ✦");
            msg(p, "§fNạp qua mã: §e/donate <mã> §f— 1đ = §e2 Linh Thạch Thượng Cổ§f.");
            msg(p, "§fLiên hệ Admin để nhận mã · Shop donate: §e/donateshop §f(sắp mở).");
            return true;
        }
        String code = args[0].trim().toUpperCase(Locale.ROOT);
        var sec = getConfig().getConfigurationSection("donate.codes." + code);
        if (sec == null) {
            msg(p, "§cMã nạp không hợp lệ hoặc đã hết hạn.");
            return true;
        }
        if (sec.getBoolean("used", false)) {
            msg(p, "§cMã này đã được sử dụng.");
            return true;
        }
        long value = sec.getLong("value", 0L);
        long lingThach = value * 2L;
        if (economy() != null && lingThach > 0) economy().deposit(p.getUniqueId(), lingThach, "donate_" + code);
        if (sec.getBoolean("vip", false)) {
            try { Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "lp user " + p.getName() + " parent addtemp vip 30d"); } catch (Throwable ignored) { }
        }
        getConfig().set("donate.codes." + code + ".used", true);
        getConfig().set("donate.codes." + code + ".usedBy", p.getName());
        saveConfig();
        broadcast("§e✦ " + p.getName() + " §fđã nạp ủng hộ máy chủ §6" + value + "đ §f— nhận §e" + lingThach + " Linh Thạch Thượng Cổ§f! Cảm ơn!");
        return true;
    }

    /** P48: /donateshop — cửa hàng Linh Thạch Thượng Cổ đổi vật phẩm quý bằng LTTC. */
    private boolean handleDonateShop(CommandSender sender) {
        if (!(sender instanceof Player p)) { msg(sender, "§cChỉ người chơi dùng được /donateshop."); return true; }
        var menus = menus();
        if (menus == null) { msg(sender, "§cMenuService chưa sẵn sàng."); return true; }
        var base = new vn.aphongvn.phong.core.gui.BaseScreen(menus);
        var menu = base.create("Cửa Hàng Donate · LTTC", 54);
        String[] names = {"§bTúi Linh Thạch Nhỏ", "§eTúi Linh Thạch Lớn", "§dRương Đan Dược Cao Cấp", "§6Túi Đan Đột Phá", "§cThú Cưỡi Hỏa Kỳ Lân"};
        long[] costs = {50L, 200L, 150L, 500L, 800L};
        String[] descs = {"Nhận 8.000 Linh Thạch", "Nhận 20.000 Linh Thạch", "Nhận 3 Tụ Linh Đan", "Nhận 3 Đan Đột Phá", "Nhận Yên Ngựa vĩnh viễn"};
        int[] slots = {19, 21, 23, 25, 31};
        for (int i = 0; i < names.length; i++) {
            final int idxOffer = i;
            final long cost = costs[i];
            final String name = names[i];
            ItemStack icon = new ItemStack(i <= 1 ? Material.EMERALD : (i <= 3 ? Material.EXPERIENCE_BOTTLE : Material.SADDLE));
            var meta = icon.getItemMeta();
            if (meta != null) {
                meta.displayName(TextStyle.legacyAllowBold(name));
                meta.setLore(java.util.Arrays.asList("§7Giá: §6" + cost + " LTTC", "§7" + descs[i], "", "§e▸ Bấm để mua"));
                icon.setItemMeta(meta);
            }
            base.buttonNoDebounce(menu, slots[i], icon, pl -> {
                if (lttcOf(pl) < cost) { pl.closeInventory(); msg(pl, "§cKhông đủ Linh Thạch Thượng Cổ (cần §e" + cost + " LTTC§c)."); return; }
                addLttc(pl, -cost);
                if (idxOffer <= 1) {
                    long gems = idxOffer == 1 ? 20000L : 8000L;
                    if (economy() != null) economy().deposit(pl.getUniqueId(), gems, "donateshop");
                    msg(pl, "§aĐã mua " + name + " §7— nhận §e" + gems + " Linh Thạch.");
                } else if (idxOffer == 2 || idxOffer == 3) {
                    String itemId = idxOffer == 2 ? "gen_tu_linh_dan" : "gen_dot_pha_dan";
                    int given = 0;
                    try {
                        var craft = Bukkit.getPluginManager().getPlugin("PhongCraft");
                        if (craft != null) {
                            Object it = craft.getClass().getMethod("makeMaterialItem", String.class, int.class).invoke(craft, itemId, 3);
                            if (it instanceof ItemStack is) { pl.getInventory().addItem(is); given = 3; }
                        }
                    } catch (Throwable ignored) { }
                    if (given == 0 && economy() != null) economy().deposit(pl.getUniqueId(), 5000, "donateshop_fallback");
                    msg(pl, "§aĐã mua " + name + " §7— nhận " + (given > 0 ? given + " đan" : "5.000 Linh Thạch hoàn tạm") + ".");
                } else {
                    pl.getInventory().addItem(new ItemStack(Material.SADDLE));
                    msg(pl, "§aĐã mua " + name + " §7— nhận Yên Ngựa.");
                }
                msg(pl, "§7Số dư LTTC còn lại: §6" + lttcOf(pl));
            });
        }
        // Thông tin số dư
        ItemStack info = new ItemStack(Material.GOLD_INGOT);
        var im = info.getItemMeta();
        if (im != null) {
            im.displayName(TextStyle.legacyAllowBold("§6✦ Ví Linh Thạch Thượng Cổ ✦"));
            im.setLore(java.util.Arrays.asList("§fSố dư: §6" + lttcOf(p) + " LTTC", "§7Nạp mã: §e/donate <mã>", "§71đ = 2 LTTC"));
            info.setItemMeta(im);
        }
        menu.getInventory().setItem(13, info);
        base.setCloseAt(menu, 53);
        menus.open(p, menu);
        return true;
    }

    private boolean handleNickname(CommandSender sender, String[] args) {
        if (!(sender instanceof Player p)) { messageService.send(sender, "no-player"); return true; }
        // P45: Mọi người chơi mở được GUI để mua/đeo 12 Biệt Hiệu Tây Du (NAME_TAG);
        // riêng lệnh đổi tên tự do / màu tên vẫn khóa cho ADMIN hoặc cảnh giới THẦN CẢNH (9/9).
        if (args == null || args.length == 0) {
            new NicknameGui(this).open(p);
            return true;
        }
        // P47: Chỉ Admin mới được tự ý đổi biệt danh /nickname set; mọi người chơi mở GUI /nickname để mua 14 Biệt Hiệu
        boolean allowed = p.hasPermission("phong.admin") || p.isOp();
        if (!allowed) {
            msg(p, "§c✕ Chỉ §fQuản Trị Viên §cmới được tự ý đổi tên! §f(Dùng §e/nickname §fđể mua 14 Biệt Hiệu)");
            return true;
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        if (sub.equals("cancel") || sub.equals("huy")) {
            cancelNicknameInput(p);
            msg(p, "§fĐã hủy nhập biệt danh.");
            return true;
        }
        if (sub.equals("clear") || sub.equals("xoa")) {
            if (nicknameService != null) nicknameService.clear(p.getUniqueId());
            msg(p, "§aĐã xóa biệt danh — dùng lại tên tài khoản.");
            return true;
        }
        if (sub.equals("set") || sub.equals("dat") || sub.equals("doi")) {
            if (args.length < 2) { msg(p, "§fDùng: /nickname set <biệt danh> hoặc /nickname để mở GUI."); return true; }
            String raw = String.join(" ", java.util.Arrays.copyOfRange(args, 1, args.length));
            applyNickname(p, raw);
            return true;
        }
        // Dạng tắt /nickname <tên>
        String raw = String.join(" ", args);
        applyNickname(p, raw);
        return true;
    }

    private void finishNicknameInput(Player p, String input) {
        if (!nicknameInputUntil.containsKey(p.getUniqueId())) return;
        nicknameInputUntil.remove(p.getUniqueId());
        if (input != null && (input.trim().equalsIgnoreCase("cancel") || input.trim().equalsIgnoreCase("huy"))) {
            msg(p, "§7Đã hủy nhập biệt danh.");
            return;
        }
        applyNickname(p, input);
    }

    private void applyNickname(Player p, String raw) {
        NicknameRules.Result r = NicknameRules.validate(raw);
        if (!r.ok) { msg(p, "§c✖ " + r.message); return; }
        if (nicknameService != null) nicknameService.set(p.getUniqueId(), r.clean, nicknameColorKey(p.getUniqueId()));
        msg(p, "§a✔ Đã đặt biệt danh: " + nicknameDisplay(p) + " §7(hiển thị ở chat, TAB và hồ sơ)");
    }

    /** /tntd whitelistip <add|remove|list> [ip] — quản lý danh sách IP được miễn giới hạn IP. */
    private boolean handleWhitelistIp(CommandSender sender, String[] args) {
        var list = new ArrayList<>(getConfig().getStringList("guard.ip-limit.whitelist-ips"));
        String sub = args.length > 1 ? args[1].toLowerCase(Locale.ROOT) : "list";
        if (sub.equals("add") && args.length > 2) {
            String ip = args[2].trim();
            if (!list.contains(ip)) list.add(ip);
            getConfig().set("guard.ip-limit.whitelist-ips", list);
            saveConfig();
            msg(sender, "§aĐã thêm IP vào whitelist: §e" + ip);
        } else if (sub.equals("remove") || sub.equals("del")) {
            if (args.length > 2) {
                String ip = args[2].trim();
                list.remove(ip);
                getConfig().set("guard.ip-limit.whitelist-ips", list);
                saveConfig();
                msg(sender, "§eĐã xoá IP khỏi whitelist: §f" + ip);
            }
        } else {
            msg(sender, "§6Whitelist IP (" + list.size() + "): §f" + (list.isEmpty() ? "trống" : String.join(", ", list)));
            msg(sender, "§7Dùng: §e/tntd whitelistip add|remove <ip> §8| §e/tntd whitelistip list");
        }
        return true;
    }

    private boolean handleAdmin(CommandSender sender, String[] args) {
        if (!sender.hasPermission("phong.admin")) {
            messageService.send(sender, "no-permission");
            return true;
        }
        if (args.length == 0) {
            messageService.send(sender, "admin.status-header");
            for (String line : coreStatusLines()) {
                messageService.sendRaw(sender, "  " + line);
            }
            if (!adminRegistry.pages().isEmpty()) {
                messageService.send(sender, "admin.pages-header");
                for (AdminRegistry.AdminPage page : adminRegistry.pages()) {
                    messageService.sendRaw(sender, "  §e" + page.id() + "§7 — " + page.title());
                    for (String line : page.lines()) {
                        messageService.sendRaw(sender, "    §7" + line);
                    }
                }
            }
            messageService.sendRaw(sender, "  §7Lệnh: /phongadmin status|reload|backup|migrate <dry-run|apply> | <trang>");
            return true;
        }
        String sub = args[0].toLowerCase();
        // Ưu tiên lệnh con có tham số do module đăng ký (vd "rpg migrate dry-run")
        var custom = adminRegistry.subcommand(sub);
        if (custom != null) {
            String out = custom.apply(args);
            if (out != null) {
                for (String line : out.split("\n")) messageService.sendRaw(sender, line);
            }
            return true;
        }
        // Trang quản trị do module đăng ký
        for (AdminRegistry.AdminPage page : adminRegistry.pages()) {
            if (page.id().equalsIgnoreCase(sub)) {
                messageService.sendRaw(sender, "§6▸ " + page.title());
                for (String line : page.lines()) {
                    messageService.sendRaw(sender, "  §7" + line);
                }
                return true;
            }
        }
        switch (sub) {
            case "reports": {
                var rows = database.recentReports(15);
                if (rows.isEmpty()) {
                    messageService.sendRaw(sender, "§7Chưa có báo cáo /report nào.");
                    return true;
                }
                messageService.sendRaw(sender, "§6▸ Báo cáo gần nhất (" + rows.size() + "):");
                for (String[] r : rows) {
                    messageService.sendRaw(sender, " §f" + r[0] + " §8@" + r[2] + " (" + r[3] + "," + r[4] + "," + r[5]
                            + ") §7— " + r[1] + " §8#" + r[6]);
                }
                return true;
            }
            case "help": {
                messageService.sendRaw(sender, "§6▸ PhongAdmin — lệnh quản trị");
                messageService.sendRaw(sender, " §e/phongadmin status §7— trạng thái lõi (DB/TPS/heap/module)");
                messageService.sendRaw(sender, " §e/phongadmin reload §7— nạp lại config/messages PhongCore");
                messageService.sendRaw(sender, " §e/phongadmin backup §7— sao lưu phong.db (VACUUM INTO)");
                messageService.sendRaw(sender, " §e/phongadmin migrate <dry-run|apply> §7— kiểm tra/áp dụng migration");
                messageService.sendRaw(sender, " §e/phongadmin <trang> §7— xem trang module: core, rpg, craft, economy, world, bot, ops");
                messageService.sendRaw(sender, " §e/phongadmin economy report|rollback|reconcile | world status|integrity | ops compensate §7…");
                messageService.sendRaw(sender, " §e/phongadmin reports §7— 15 báo cáo /report gần nhất");
                return true;
            }
            case "status": {
                messageService.send(sender, "admin.status-header");
                for (String line : coreStatusLines()) {
                    messageService.sendRaw(sender, "  " + line);
                }
                return true;
            }
            case "reload": {
                reloadConfig();
                TextStyle.setKeepAccentedUnchanged(getConfig().getBoolean("text.keep-accented-unchanged", true));
                TextStyle.setForcePlain(getConfig().getBoolean("text.force-plain", false));
                if (enchantLoreListener != null) enchantLoreListener.reloadCache();
                messageService.reload();
                messageService.send(sender, "reload-done");
                return true;
            }
            case "backup": {
                messageService.send(sender, "admin.backup-started");
                File dir = new File(getDataFolder(), getConfig().getString("backup.folder", "backups"));
                String stamp = new SimpleDateFormat("yyyyMMdd-HHmmss").format(new Date());
                File target = new File(dir, "phong-" + stamp + ".db");
                database.backupTo(target, () -> {
                    if (target.exists()) {
                        lastBackup.set(System.currentTimeMillis());
                        messageService.send(sender, "admin.backup-done", "file", target.getAbsolutePath());
                    } else {
                        messageService.send(sender, "admin.backup-failed");
                    }
                });
                return true;
            }
            case "migrate": {
                if (args.length < 2) {
                    messageService.send(sender, "admin.migrate-usage");
                    return true;
                }
                String mode = args[1].toLowerCase();
                if (!mode.equals("dry-run") && !mode.equals("apply")) {
                    messageService.send(sender, "admin.migrate-usage");
                    return true;
                }
                if (mode.equals("dry-run")) {
                    database.runSync(() -> {});
                    List<String[]> players = database.allPlayersForMigration();
                    messageService.send(sender, "admin.migrate-dry", "players", players.size(),
                            "modules", countModulesApprox(), "xp", 0);
                } else {
                    database.flushDirty(true);
                    messageService.send(sender, "admin.migrate-applied", "players",
                            database.allPlayersForMigration().size(), "modules", countModulesApprox());
                }
                return true;
            }
            default: {
                messageService.send(sender, "admin.unknown");
                return true;
            }
        }
    }

    private int countModulesApprox() {
        return adminRegistry.pages().size();
    }
}
