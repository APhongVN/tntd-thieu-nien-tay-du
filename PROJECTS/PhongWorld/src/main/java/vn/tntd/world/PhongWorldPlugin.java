package vn.tntd.world;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import vn.aphongvn.phong.api.AdminRegistry;
import vn.aphongvn.phong.api.PlatformAdapter;
import vn.aphongvn.phong.api.TextStyle;
import vn.aphongvn.phong.core.PhongCore;
import vn.tntd.rpg.PhongRpgPlugin;
import vn.tntd.rpg.RpgService;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * PhongWorld 1.0.0 — 5 cõi, cổng khóa bậc, dịch chuyển 3 giây, node nguyên liệu, nhiệm vụ.
 * Lưu ý: việc dựng địa hình bằng template/schematic/screenshot cần chủ server duyệt nên plugin
 * KHÔNG tự đặt block lên world; phần này nằm ở kịch bản triển khai riêng.
 */
public final class PhongWorldPlugin extends JavaPlugin implements org.bukkit.command.TabCompleter {

    private static final String PREFIX = "§8[§bTNTD§8] §f";

    private PhongCore core;
    private PlatformAdapter adapter;
    private PhongRpgPlugin rpgPlugin;
    private RealmService realms;
    private QuestService quests;
    private RealmWorldService worldService;
    private FeatureFlagService flags;
    private EventCalendarService calendar;
    private EventBossBarService eventBossBar;
    private WorldIntegrityCheck integrity;
    private KyNgoService kyNgo;
    private WorldExtraService extra;
    private MobHealthTagTask mobHealthTag;

    private static final java.util.Map<String, String> MATERIAL_NAMES = new java.util.LinkedHashMap<>();
    static {
        String[][] m = {
                {"DaoTien", "Đào Tiên"}, {"LinhMoc", "Linh Mộc"}, {"HauMao", "Hầu Mao"}, {"ThachNhu", "Thạch Nhũ"}, {"LinhTuyen", "Linh Tuyền"},
                {"LongLan", "Long Lân"}, {"TranChau", "Trân Châu"}, {"SanHoHuyet", "San Hô Huyết"}, {"HaiTamThiet", "Hải Tâm Thiết"}, {"GiaoTieu", "Giao Tiêu"},
                {"MinhThiet", "Minh Thiết"}, {"HonHoa", "Hồn Hỏa"}, {"BiNganHoa", "Bỉ Ngạn Hoa"}, {"UMinhThach", "U Minh Thạch"}, {"VongXuyenThuy", "Vong Xuyên Thủy"},
                {"TinhThanSa", "Tinh Thần Sa"}, {"VanCam", "Vân Cẩm"}, {"LoiTinh", "Lôi Tinh"}, {"TienNgoc", "Tiên Ngọc"}, {"CuuThienThiet", "Cửu Thiên Thiết"},
                {"BoDeTu", "Bồ Đề Tử"}, {"KimLienTu", "Kim Liên Tử"}, {"XaLoi", "Xá Lợi"}, {"PhanDiep", "Phạn Diệp"}, {"PhatQuangSa", "Phật Quang Sa"},
                {"YeuDan", "Yêu Đan"}, {"ChanKinhTanPhien", "Chân Kinh Tàn Phiến"}
        };
        for (String[] p : m) MATERIAL_NAMES.put(p[0], p[1]);
    }

    public String materialName(String id) {
        if (id == null) return "";
        String n = MATERIAL_NAMES.get(id);
        return n != null ? n : id;
    }

    public PhongCore core() { return core; }
    public WorldExtraService extra() { return extra; }
    public PlatformAdapter adapter() { return adapter; }
    public RpgService rpg() { return rpgPlugin.rpg(); }
    public RealmService realms() { return realms; }
    public QuestService quests() { return quests; }
    public RealmWorldService worldService() { return worldService; }
    public FeatureFlagService flags() { return flags; }
    public EventCalendarService calendar() { return calendar; }
    public EventBossBarService eventBossBar() { return eventBossBar; }
    public WorldIntegrityCheck integrity() { return integrity; }

    public void msg(CommandSender sender, String text) {
        if (sender == null) return;
        if (core != null && core.messages() != null) core.messages().sendRaw(sender, PREFIX + text);
        else if (sender instanceof Player p) adapter.sendMessage(p, net.kyori.adventure.text.Component.text(PREFIX + text));
    }

    @Override
    public void onEnable() {
        core = PhongCore.get();
        rpgPlugin = (PhongRpgPlugin) Bukkit.getPluginManager().getPlugin("PhongRpg");
        if (core == null || rpgPlugin == null) {
            getLogger().severe("Thiếu PhongCore/PhongRpg — PhongWorld không thể khởi động!");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        saveDefaultConfig();
        adapter = core.adapter();
        realms = new RealmService(this, core);
        // P44: Đảm bảo 5 Cõi là 5 Minecraft World độc lập trước khi load node & NPC
        RealmWorldBootstrap.ensureFiveRealms(this);
        realms.loadRealms();
        realms.loadNodeCooldowns();
        quests = new QuestService(this, core);
        getServer().getPluginManager().registerEvents(realms, this);
        worldService = new RealmWorldService(this, core, realms);
        getServer().getPluginManager().registerEvents(worldService, this);
        worldService.start();

        // Chặng 7.5: nối runtime FeatureFlagService (/flag), EventCalendarService (SQLite VN), WorldIntegrityCheck
        flags = new FeatureFlagService(core.database());
        calendar = new EventCalendarService(core.database());
        eventBossBar = new EventBossBarService(this, calendar);
        getServer().getPluginManager().registerEvents(eventBossBar, this);
        eventBossBar.start();
        integrity = new WorldIntegrityCheck(this);
        kyNgo = new KyNgoService(this);
        getServer().getPluginManager().registerEvents(kyNgo, this);
        extra = new WorldExtraService(this);
        getServer().getPluginManager().registerEvents(extra, this);
        mobHealthTag = new MobHealthTagTask(this);
        mobHealthTag.start();
        extra.startDynamicScheduler();
        Bukkit.getScheduler().runTaskLater(this, integrity, 100L);
        // Mỗi 30 giây kiểm tra sự kiện tới giờ (giờ VN) + cảnh báo tellraw trước 10 phút / 3 phút
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (String[] warn : calendar.upcomingAlertsNow()) {
                net.kyori.adventure.text.Component c = net.kyori.adventure.text.Component.text(
                        "§6[TNTD] §eSự kiện §f" + warn[0] + " §esẽ bắt đầu sau §c" + warn[1] + " phút§e! Thưởng: §a" + warn[2])
                        .clickEvent(net.kyori.adventure.text.event.ClickEvent.runCommand("/events"));
                for (Player online : Bukkit.getOnlinePlayers()) {
                    online.sendMessage(TextStyle.plainStyle(c));
                }
            }
            for (EventCalendar.EventDef d : calendar.dueEventsNow()) {
                core.broadcast("§6[TNTD] §eSự kiện §f" + d.label + " §ebắt đầu — §a" + d.reward);
            }
        }, 200L, 600L);

        for (String c : new String[]{"warps", "quests", "flag", "events", "rtp", "code", "lichsu", "dogiam", "bp", "bounty", "phongthuy", "baoquan", "baisu", "daolu", "tieco", "thiendao", "daugia"}) {
            var cmd = getCommand(c);
            if (cmd != null) { cmd.setExecutor(this); cmd.setTabCompleter(this); }
        }
        registerAdmin();
        getLogger().info("PhongWorld 1.0.0 bật — " + realms.realms().size() + " cõi, cổng khóa bậc bật, "
                + worldService.nodeCount() + " điểm nguyên liệu.");
    }

    @Override
    public void onDisable() {
        if (eventBossBar != null) eventBossBar.stop();
        if (mobHealthTag != null) mobHealthTag.stop();
        if (worldService != null) worldService.stop();
        getLogger().info("PhongWorld 1.0.0 tắt.");
    }

    private void registerAdmin() {
        AdminRegistry admin = core.admin();
        if (admin == null) return;
        admin.registerPage(new AdminRegistry.AdminPage() {
            @Override public String id() { return "world"; }
            @Override public int order() { return 35; }
            @Override public String title() { return "PhongWorld"; }
            @Override public List<String> lines() {
                List<String> out = new ArrayList<>();
                out.add("Cõi: " + realms.realms().size() + " | Cổng khóa bậc: bật");
                out.add(worldService == null ? "Thế giới sống: chưa khởi động" : worldService.summary());
                out.add("Feature flags: " + flags.snapshot());
                out.add("Sự kiện hôm nay: " + calendar.todayEvents().size() + " | Integrity: " + (integrity.lastReport().isEmpty() ? "chưa chạy" : integrity.lastReport().get(0)));
                out.add("Lệnh: /phongadmin world status|regions|nodes|resetnodes|mobs|cleanupmobs|advance <player> <realm>|integrity");
                return out;
            }
        });
        admin.registerSubcommand("world", args -> handleAdminWorld(args));
    }

    /** /phongadmin world status|regions|nodes|resetnodes|mobs|cleanupmobs|advance <player> <realm>. */
    private String handleAdminWorld(String[] args) {
        if (args.length < 2) return "Dùng: /phongadmin world status|regions|nodes|resetnodes|mobs|cleanupmobs|advance <player> <realm>";
        String sub = args[1].toLowerCase();
        if (worldService == null) return "RealmWorldService chưa khởi động.";
        switch (sub) {
            case "status":
                return worldService.summary();
            case "regions":
                return worldService.ensureRegions() + " | Tổng đã tạo: " + worldService.regionsCreated();
            case "nodes": {
                List<String> list = worldService.nodeSummary();
                if (list.isEmpty()) return "Chưa có điểm nguyên liệu nào.";
                StringBuilder sb = new StringBuilder("Điểm nguyên liệu (" + list.size() + "): ");
                int i = 0;
                for (String s : list) {
                    sb.append(s);
                    if (++i < list.size() && i < 30) sb.append(" | ");
                    if (i >= 30) { sb.append(" ..."); break; }
                }
                return sb.toString();
            }
            case "resetnodes":
                realms.resetNodeCooldowns();
                return "Đã đặt lại toàn bộ thời gian hồi sinh điểm nguyên liệu.";
            case "mobs":
                return "Quái cõi: " + worldService.summary();
            case "cleanupmobs":
                worldService.cleanupRealmMobs(true);
                return "Đã dọn toàn bộ quái cõi đang sống.";
            case "advance":
                if (args.length < 4) return "Dùng: /phongadmin world advance <player> <realm>";
                Player target = Bukkit.getPlayerExact(args[2]);
                if (target == null) return "Không thấy người chơi online: " + args[2];
                boolean ok = quests.advanceChain(target, args[3].toLowerCase());
                return ok ? "Đã tiến chuỗi " + args[3] + " cho " + target.getName() + "."
                        : "Không thể tiến chuỗi (đã xong hoặc sai cõi).";
            case "integrity":
                if (integrity == null) return "WorldIntegrityCheck chưa khởi động.";
                return String.join("\n", integrity.lastReport().isEmpty() ? List.of("Chưa có báo cáo.") : integrity.lastReport());
            case "flags":
                return "Cờ: " + flags.snapshot();
            default:
                return "Dùng: /phongadmin world status|regions|nodes|resetnodes|mobs|cleanupmobs|advance <player> <realm>|integrity";
        }
    }

    /** Dòng sự kiện ngắn cho scoreboard: đang diễn ra / sắp tới / chưa có. */
    public String eventShort() {
        try {
            if (eventBossBar != null && eventBossBar.current() != null) {
                EventBossBarLogic.Snapshot snap = eventBossBar.current();
                if ("ACTIVE".equals(snap.phase)) return "Đang diễn ra · " + EventBossBarLogic.formatRemaining(snap.remainingSec);
                if ("PRE".equals(snap.phase)) return "Sắp tới · " + EventBossBarLogic.formatRemaining(snap.remainingSec);
            }
            java.time.LocalDateTime now = java.time.LocalDateTime.now(EventBossBarLogic.ZONE_VN);
            var list = calendar.activeOrDefaultEvents(now.toLocalDate());
            if (!list.isEmpty()) {
                EventCalendar.EventDef d = list.get(0);
                String hh = String.format("%02d:%02d", d.hour, d.minute);
                return d.label + " " + hh;
            }
        } catch (Throwable ignored) { }
        return "Chưa có";
    }

    public ItemStack makeMaterial(String id, int amount) {
        Plugin craft = Bukkit.getPluginManager().getPlugin("PhongCraft");
        if (craft != null) {
            try {
                Object res = craft.getClass().getMethod("makeMaterialItem", String.class, int.class).invoke(craft, id, amount);
                if (res instanceof ItemStack it) return it;
            } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongWorld/src/main/java/vn/tntd/world/PhongWorldPlugin.java", ignored); }
        }
        ItemStack it = new ItemStack(Material.PAPER, Math.max(1, amount));
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            meta.displayName(TextStyle.plainStyle(vn.aphongvn.phong.api.TextStyle.legacy("§6✦ §f" + id)));
            it.setItemMeta(meta);
        }
        return it;
    }

    public void mailTo(UUID owner, ItemStack item, String note) {
        Plugin eco = Bukkit.getPluginManager().getPlugin("PhongEconomy");
        if (eco == null) return;
        try {
            Object store = eco.getClass().getMethod("store").invoke(eco);
            if (store != null) {
                store.getClass().getMethod("addMail", UUID.class, ItemStack.class, int.class, String.class)
                        .invoke(store, owner, item, 0, note);
            }
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongWorld/src/main/java/vn/tntd/world/PhongWorldPlugin.java", ignored); }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("phong.world.travel")) {
            msg(sender, "§cBạn không có quyền dùng lệnh này.");
            return true;
        }
        if (!(sender instanceof Player p)) {
            msg(sender, "§cLệnh này chỉ dùng cho người chơi.");
            return true;
        }
        String name = cmd.getName().toLowerCase();
        if (name.equals("warps") || name.equals("dichchuyen") || name.equals("islands") || name.equals("realms")) {
            WorldHubGui.openTravel(this, p);
            return true;
        }
        if (name.equals("rtp")) {
            RealmWorldBootstrap.randomTeleport(this, p);
            return true;
        }
        if (name.equals("flag")) {
            if (!p.hasPermission("phong.world.admin")) {
                msg(sender, "§cBạn không có quyền dùng lệnh này.");
                return true;
            }
            if (args.length == 0 || args[0].equalsIgnoreCase("list")) {
                StringBuilder sb = new StringBuilder("§6Cờ tính năng: ");
                for (var e : flags.snapshot().entrySet()) sb.append(e.getValue() ? "§a" : "§c").append(e.getKey()).append("§7 ");
                msg(sender, sb.toString());
                msg(sender, "§7Dùng: §e/flag enable <tên>§7 | §e/flag disable <tên>");
                return true;
            }
            if (args[0].equalsIgnoreCase("enable") || args[0].equalsIgnoreCase("disable")) {
                if (args.length < 2) { msg(sender, "§cThiếu tên cờ. Dùng /flag list"); return true; }
                boolean on = args[0].equalsIgnoreCase("enable");
                boolean ok = flags.set(args[1], on);
                msg(sender, ok ? "§aĐã " + (on ? "BẬT" : "TẮT") + " cờ " + args[1] + "." : "§cCờ không tồn tại: " + args[1]);
                core.broadcast("§e[TNTD] Cờ tính năng §f" + args[1] + "§e → " + (on ? "§aBẬT" : "§cTẮT"));
                return true;
            }
            msg(sender, "§7Dùng: §e/flag list | /flag enable <tên> | /flag disable <tên>");
            return true;
        }
        if (name.equals("events") || name.equals("sukien")) {
            WorldHubGui.openEvents(this, p);
            return true;
        }
        if (name.equals("quests") || name.equals("nhiemvu") || name.equals("journal")) {
            if (args.length == 0) {
                WorldHubGui.openJournal(this, p);
                return true;
            }
            if (args[0].equalsIgnoreCase("claim") && args.length >= 2) {
                try {
                    int idx = Integer.parseInt(args[1]) - 1;
                    if (!quests.claimDaily(p, idx)) msg(sender, "§cNhiệm vụ ngày này đã nhận hoặc không hợp lệ.");
                } catch (NumberFormatException e) {
                    msg(sender, "§cDùng: /quests claim <1-3>");
                }
                return true;
            }
            if (args[0].equalsIgnoreCase("advance") && args.length >= 2 && p.hasPermission("phong.world.admin")) {
                boolean ok = quests.advanceChain(p, args[1]);
                msg(sender, ok ? "§aĐã tiến chuỗi " + args[1] + "." : "§cKhông thể tiến chuỗi (đã xong hoặc sai tên cõi).");
                return true;
            }
            if (args[0].equalsIgnoreCase("advance") && args.length >= 2) {
                msg(sender, "§cBạn không có quyền dùng lệnh này.");
                return true;
            }
            msg(sender, "§7Dùng: §e/quests §7| §e/quests claim <1-3>");
            return true;
        }
        return false;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        String n = cmd.getName().toLowerCase();
        if (n.equals("quests") || n.equals("nhiemvu") || n.equals("journal")) {
            if (args.length == 1) {
                List<String> out = new ArrayList<>();
                if ("claim".startsWith(args[0].toLowerCase())) out.add("claim");
                if (sender.hasPermission("phong.world.admin") && "advance".startsWith(args[0].toLowerCase())) out.add("advance");
                return out;
            }
            if (args.length == 2 && "claim".equalsIgnoreCase(args[0])) return List.of("1", "2", "3");
            if (args.length == 2 && "advance".equalsIgnoreCase(args[0]) && sender.hasPermission("phong.world.admin")) {
                return List.of("hoaquason", "longcung", "diaphu", "thiendinh", "taythien");
            }
        }
        if (n.equals("flag") && sender.hasPermission("phong.world.admin")) {
            if (args.length == 1) return List.of("list", "enable", "disable");
            if (args.length == 2 && !args[0].equalsIgnoreCase("list") && flags != null) {
                List<String> out = new ArrayList<>();
                for (String k : flags.snapshot().keySet()) if (k.toLowerCase().startsWith(args[1].toLowerCase())) out.add(k);
                return out;
            }
        }
        return List.of();
    }
}
