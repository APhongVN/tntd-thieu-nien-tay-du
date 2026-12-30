package vn.aphongvn.phong.core.gui;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import vn.aphongvn.phong.api.CultivationService;
import vn.aphongvn.phong.api.EconomyService;
import vn.aphongvn.phong.api.MenuService;
import vn.aphongvn.phong.api.ScreenLayout;
import vn.aphongvn.phong.api.TextStyle;
import vn.aphongvn.phong.core.PhongCore;
import vn.aphongvn.phong.core.RankCatalog;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * ProfileGui (/profile /hoso) — Hồ sơ nhân vật 54 ô (L4.2):
 * Thẻ Hồ Sơ ở trung tâm (ô 13) toả các ô tính năng đối xứng:
 *  - Hàng 2: Rank(11) · Biệt danh(12) · [Thẻ Hồ Sơ 13] · Tướng(14) · Tộc(15)
 *  - Hàng 3: Tu vi(19) · Tài sản(20) · Tiến trình(21) · Chỉ số(22) · Thời gian(23)
 *  - Hàng 4: Trang bị(29) · Thành tựu(31)
 *  - Hàng đáy: Về Đại Sảnh(48) · Cài đặt(47, chỉ bản thân) · Đóng(53)
 * Toàn bộ dữ liệu thật từ PhongCore/PhongRpg/PhongEconomy; tag [Hồ Sơ] màu lam.
 */
public final class ProfileGui {

    public static final int SIZE = 54;
    public static final int CARD_SLOT = 13;
    public static final int HEADER_SLOT = 4;
    public static final int RANK_SLOT = 11;
    public static final int NICK_SLOT = 12;
    public static final int HERO_SLOT = 14;
    public static final int RACE_SLOT = 15;
    public static final int CULTIVATION_SLOT = 19;
    public static final int ASSET_SLOT = 20;
    public static final int PROGRESS_SLOT = 21;
    public static final int STATS_SLOT = 22;
    public static final int TIME_SLOT = 23;
    public static final int GEAR_SLOT = 29;
    public static final int ACHIEVEMENT_SLOT = 31;
    public static final int BACK_SLOT = ScreenLayout.SLOT_LOBBY;
    public static final int SETTINGS_SLOT = 47;
    public static final int CLOSE_SLOT = ScreenLayout.SLOT_CLOSE;

    private final PhongCore plugin;
    private final BaseScreen base;

    public ProfileGui(PhongCore plugin) {
        this.plugin = plugin;
        this.base = new BaseScreen(plugin.menus());
    }

    public void open(Player viewer, Player target) {
        if (viewer == null) return;
        Player t = target == null ? viewer : target;
        String plainNick = plugin.nicknamePlain(t.getUniqueId(), t.getName());
        String displayNick = plugin.nicknameDisplay(t);
        String group = plugin.groupOf(t);
        RankCatalog.RankDef rankDef = RankCatalog.resolve(group);
        String race = plugin.raceOf(t);
        String hero = plugin.heroOf(t);
        int rank = plugin.rankOf(t);
        int stage = plugin.stageOf(t);
        int step = plugin.stepOf(t);
        long xp = plugin.tuviXp(t);
        double bal = plugin.economy() == null ? 0.0 : plugin.economy().getBalance(t.getUniqueId());
        String merit = meritOf(t.getUniqueId());
        String quest = plugin.questOf(t);
        String event = plugin.eventOf(t);
        int streak = plugin.dailyStreak(t);

        MenuService.Menu menu = base.create("Hồ sơ · " + t.getName(), SIZE);

        // --- Thẻ Hồ Sơ trung tâm (ô 13) ---
        String cardBar = vn.aphongvn.phong.api.LoreComposer.progressBar(step, 81.0, 10, "§d", "§8");
        ItemStack card = headOf(t, "§6✦ " + plainNick, List.of(
                vn.aphongvn.phong.api.LoreComposer.typeTag("Hồ Sơ", rankDef.hex),
                vn.aphongvn.phong.api.LoreComposer.divider("§8", 30),
                "  " + vn.aphongvn.phong.api.LoreComposer.kv("Hạng", rankDef.legacy + rankDef.display, "§f", rankDef.legacy),
                "  " + vn.aphongvn.phong.api.LoreComposer.kv("Biệt danh", displayNick, "§f", "§f"),
                "  " + vn.aphongvn.phong.api.LoreComposer.kv("Tộc", race, "§f", "§d"),
                "  " + vn.aphongvn.phong.api.LoreComposer.kv("Tướng", hero.isEmpty() ? "Chưa chọn" : hero, "§f", "§f"),
                "  §fTu vi: " + cardBar + " §e" + step + "§8/§f81",
                "  " + vn.aphongvn.phong.api.LoreComposer.kv("Chuỗi ngày", streak + " ngày", "§f", "§e"),
                vn.aphongvn.phong.api.LoreComposer.divider("§8", 30),
                vn.aphongvn.phong.api.LoreComposer.hint("Bấm để mở", "/hero")));
        base.buttonNoDebounce(menu, CARD_SLOT, card, p -> {
            p.closeInventory(); p.performCommand("hero");
        });

        // --- Hàng 2: Rank(11), Biệt danh(12), [13], Tướng(14), Tộc(15) ---
        base.buttonNoDebounce(menu, RANK_SLOT, icon(Material.NAME_TAG, "§6✦ Rank · " + rankDef.display, List.of(
                vn.aphongvn.phong.api.LoreComposer.typeTag("Hồ Sơ", rankDef.hex),
                "  §fNhóm: §e" + group + " §8· §fThứ bậc: §e" + rankDef.weight,
                "  §fHuy hiệu: " + rankDef.legacy + rankDef.badge,
                "  §fMô tả: §f" + rankDef.description,
                vn.aphongvn.phong.api.LoreComposer.divider("§8", 30),
                vn.aphongvn.phong.api.LoreComposer.hint("Bấm để mở bảng Rank", "/rank"))), p -> {
            p.closeInventory(); p.performCommand("rank");
        });

        base.buttonNoDebounce(menu, NICK_SLOT, icon(Material.OAK_SIGN, "§6✦ Biệt danh · " + displayNick, List.of(
                vn.aphongvn.phong.api.LoreComposer.typeTag("Hồ Sơ", "#F59E0B"),
                "  §fBiệt hiệu: " + displayNick,
                "  §fTên gốc: §f" + plainNick,
                vn.aphongvn.phong.api.LoreComposer.divider("§8", 30),
                vn.aphongvn.phong.api.LoreComposer.hint("Bấm để mở Biệt hiệu", "/nickname"))), p -> {
            p.closeInventory(); p.performCommand("nickname");
        });

        base.buttonNoDebounce(menu, HERO_SLOT, icon(Material.GOLDEN_HOE, "§6✦ Tướng · " + (hero.isEmpty() ? "Chưa chọn" : hero), List.of(
                vn.aphongvn.phong.api.LoreComposer.typeTag("Hồ Sơ", "#FB923C"),
                "  §fTướng hiện tại: §e" + (hero.isEmpty() ? "Chưa chọn" : hero),
                "  §fSở hữu: §a" + ownedCount(t) + "§f/30 tướng",
                "  §fMỗi tướng mở khóa 4 kỹ năng riêng",
                vn.aphongvn.phong.api.LoreComposer.divider("§8", 30),
                vn.aphongvn.phong.api.LoreComposer.hint("Bấm để xem tướng", "/hero"))), p -> {
            p.closeInventory(); p.performCommand("hero");
        });

        base.buttonNoDebounce(menu, RACE_SLOT, icon(Material.DRAGON_BREATH, "§d✦ Tộc · " + race, List.of(
                vn.aphongvn.phong.api.LoreComposer.typeTag("Hồ Sơ", "#C084FC"),
                "  §fTộc hiện tại: §d" + race,
                "  §fTộc độc lập với tướng (lưu vĩnh viễn)",
                "  §fMở khóa và kích hoạt tại /toc",
                vn.aphongvn.phong.api.LoreComposer.divider("§8", 30),
                vn.aphongvn.phong.api.LoreComposer.hint("Bấm để mở bảng Tộc", "/toc"))), p -> {
            p.closeInventory(); p.performCommand("toc");
        });

        // --- Hàng 3: Tu vi(19), Tài sản(20), Tiến trình(21), Chỉ số(22), Thời gian(23) ---
        String progBar = vn.aphongvn.phong.api.LoreComposer.progressBar(step, 135.0, 10, "§d", "§8");
        base.buttonNoDebounce(menu, CULTIVATION_SLOT, icon(Material.EXPERIENCE_BOTTLE,
                "§6✦ Tu vi · " + plugin.rankName(rank) + " " + stage + "/9", List.of(
                        vn.aphongvn.phong.api.LoreComposer.typeTag("Tu Vi", RankCatalog.realmHex(rank)),
                        "  " + vn.aphongvn.phong.api.LoreComposer.kv("Cảnh giới", plugin.rankName(rank) + " §8(§eBậc " + rank + "/15§8 · §eTầng " + stage + "/9§8)", "§f", TextStyle.hexTag(RankCatalog.realmHex(rank))),
                        "  §fTiến độ: " + progBar + " §e" + step + "§8/§f135",
                        "  " + vn.aphongvn.phong.api.LoreComposer.kv("Tổng XP", String.format(Locale.ROOT, "%,d", xp), "§f", "§b"),
                        "  " + vn.aphongvn.phong.api.LoreComposer.kv("Nhiệm vụ", quest, "§f", "§f"),
                        vn.aphongvn.phong.api.LoreComposer.divider("§8", 30),
                        vn.aphongvn.phong.api.LoreComposer.hint("Bấm để mở", "/stats"))), p -> {
            p.closeInventory(); p.performCommand("stats");
        });

        double totalWealth = bal + parseMerit(merit);
        base.buttonNoDebounce(menu, ASSET_SLOT, icon(Material.GOLD_INGOT, "§6✦ Tài sản", List.of(
                vn.aphongvn.phong.api.LoreComposer.typeTag("Hồ Sơ", "#FBBF24"),
                "  §fLinh Thạch: §e" + String.format(Locale.ROOT, "%,.0f", bal) + " Linh Thạch",
                "  §fCông Đức: §b" + merit,
                "  §fTổng tài sản: §a" + String.format(Locale.ROOT, "%,.0f", totalWealth) + " Linh Thạch",
                "  §fChuỗi ngày chơi: §e" + streak + " ngày",
                vn.aphongvn.phong.api.LoreComposer.divider("§8", 30),
                vn.aphongvn.phong.api.LoreComposer.hint("Bấm để mở Hộp thư", "/mail"))), p -> {
            p.closeInventory(); p.performCommand("mail");
        });

        List<String> prog = new ArrayList<>();
        prog.add(vn.aphongvn.phong.api.LoreComposer.typeTag("Hồ Sơ", "#38BDF8"));
        prog.add("  §fHành trình: §e" + step + "§8/§f81 bước");
        prog.add("  §fCảnh giới: §f" + plugin.rankName(rank) + " §8(Bậc §e" + rank + "§8)");
        prog.add("  §fSự kiện hôm nay: §e" + event);
        prog.add(vn.aphongvn.phong.api.LoreComposer.divider("§8", 30));
        prog.add(vn.aphongvn.phong.api.LoreComposer.hint("Bấm để mở Nhiệm vụ", "/nhiemvu"));
        base.buttonNoDebounce(menu, PROGRESS_SLOT, icon(Material.COMPASS, "§6✦ Tiến trình chơi", prog), p -> {
            p.closeInventory(); p.performCommand("nhiemvu");
        });

        double maxHp = maxHealthOf(t);
        List<String> stats = new ArrayList<>();
        stats.add(vn.aphongvn.phong.api.LoreComposer.typeTag("Hồ Sơ", "#F43F5E"));
        stats.add("  §fMáu: §c" + String.format(Locale.ROOT, "%.1f", t.getHealth()) + "§f/§c" + String.format(Locale.ROOT, "%.1f", maxHp));
        stats.add("  §fCấp Minecraft: §e" + t.getLevel());
        stats.add("  §fKhu vực: §b" + (t.getWorld() == null ? "—" : PhongCore.friendlyWorldName(t.getWorld().getName())));
        stats.add("  §fThời gian chơi: §f" + playTimeOf(t));
        stats.add(vn.aphongvn.phong.api.LoreComposer.divider("§8", 30));
        stats.add(vn.aphongvn.phong.api.LoreComposer.hint("Bấm để xem Tu vi", "/stats"));
        base.buttonNoDebounce(menu, STATS_SLOT, icon(Material.IRON_SWORD, "§6✦ Chỉ số", stats), p -> {
            p.closeInventory(); p.performCommand("stats");
        });

        List<String> timeLore = new ArrayList<>();
        timeLore.add(vn.aphongvn.phong.api.LoreComposer.typeTag("Hồ Sơ", "#94A3B8"));
        timeLore.add("  §fTham gia: §e" + dateOf(t.getFirstPlayed()));
        timeLore.add("  §fLần cuối: §e" + dateOf(t.getLastSeen() == 0 ? t.getLastPlayed() : t.getLastSeen()));
        timeLore.add("  §fTên tài khoản: §f" + t.getName());
        timeLore.add("  §fChuỗi ngày chơi: §e" + streak + " ngày");
        base.buttonNoDebounce(menu, TIME_SLOT, icon(Material.CLOCK, "§6✦ Thời gian", timeLore), p -> { });

        // --- Hàng 4: Trang bị(29), Thành tựu(31) ---
        List<String> gearLore = new ArrayList<>();
        gearLore.add(vn.aphongvn.phong.api.LoreComposer.typeTag("Hồ Sơ", "#34D399"));
        gearLore.add("  §fTrang bị đang mặc:");
        ItemStack helmet = t.getInventory().getHelmet();
        ItemStack chest = t.getInventory().getChestplate();
        ItemStack legs = t.getInventory().getLeggings();
        ItemStack boots = t.getInventory().getBoots();
        ItemStack hand = t.getInventory().getItemInMainHand();
        gearLore.add("   §e• §fMũ: §f" + itemName(helmet));
        gearLore.add("   §e• §fGiáp: §f" + itemName(chest));
        gearLore.add("   §e• §fQuần: §f" + itemName(legs));
        gearLore.add("   §e• §fGiày: §f" + itemName(boots));
        gearLore.add("   §e• §fVũ khí: §f" + itemName(hand));
        gearLore.add(vn.aphongvn.phong.api.LoreComposer.divider("§8", 30));
        gearLore.add(vn.aphongvn.phong.api.LoreComposer.hint("Bấm để mở Xưởng Chế Tạo", "/chetao"));
        base.buttonNoDebounce(menu, GEAR_SLOT, icon(Material.IRON_CHESTPLATE, "§6✦ Trang bị", gearLore), p -> {
            p.closeInventory(); p.performCommand("chetao");
        });

        List<String> achLore = new ArrayList<>();
        achLore.add(vn.aphongvn.phong.api.LoreComposer.typeTag("Hồ Sơ", "#FDE047"));
        achLore.add("  §fTướng sở hữu: §a" + ownedCount(t) + "§f/30");
        achLore.add("  §fCảnh giới: §f" + plugin.rankName(rank) + " §8(Bậc §e" + rank + "/15§8 · Bước §e" + step + "/135§8)");
        achLore.add("  §fTổng XP tu vi: §b" + xp);
        achLore.add("  §fThời gian chơi: §f" + playTimeOf(t));
        achLore.add("  §fChuỗi ngày chơi: §e" + streak + " ngày");
        achLore.add(vn.aphongvn.phong.api.LoreComposer.divider("§8", 30));
        achLore.add(vn.aphongvn.phong.api.LoreComposer.hint("Bấm để mở Cửa Hàng Tướng", "/heroshop"));
        base.buttonNoDebounce(menu, ACHIEVEMENT_SLOT, icon(Material.NETHER_STAR, "§6✦ Thành tựu", achLore), p -> {
            p.closeInventory(); p.performCommand("heroshop");
        });

        // --- Hàng đáy ---
        base.buttonNoDebounce(menu, BACK_SLOT, icon(Material.COMPASS, "§6Về Đại Sảnh",
                List.of("  §fMở /tntd — Đại Sảnh Menu 54 ô")), p -> {
            p.closeInventory(); p.performCommand("tntd");
        });
        if (viewer.equals(t)) {
            base.buttonNoDebounce(menu, SETTINGS_SLOT, icon(Material.REDSTONE_TORCH, "§6Cài đặt cá nhân",
                    List.of("  §fBảng điểm, hiệu ứng, phím chiêu, La Bàn", vn.aphongvn.phong.api.LoreComposer.hint("Bấm để mở", "/settings"))), p -> {
                p.closeInventory(); p.performCommand("settings");
            });
        }
        base.setCloseAt(menu, CLOSE_SLOT);
        plugin.menus().open(viewer, menu);
    }

    private static String itemName(ItemStack it) {
        if (it == null || it.getType().isAir()) return "§8trống";
        if (it.getItemMeta() != null && it.getItemMeta().hasDisplayName()) {
            return TextStyle.rawLegacy(it.getItemMeta().displayName());
        }
        return it.getType().name().toLowerCase(Locale.ROOT).replace('_', ' ');
    }

    private static double parseMerit(String merit) {
        if (merit == null) return 0.0;
        try {
            return Double.parseDouble(merit.replaceAll("[^0-9.]", ""));
        } catch (Throwable ignored) { return 0.0; }
    }

    private static String meritOf(UUID id) {
        try {
            var eco = org.bukkit.Bukkit.getPluginManager().getPlugin("PhongEconomy");
            if (eco == null) return "0 CĐ";
            Object v = eco.getClass().getMethod("meritPlain", UUID.class).invoke(eco, id);
            return v == null ? "0 CĐ" : String.valueOf(v);
        } catch (Throwable ignored) { return "0 CĐ"; }
    }

    private static int ownedCount(Player t) {
        try {
            var rpg = org.bukkit.Bukkit.getPluginManager().getPlugin("PhongRpg");
            if (rpg == null) return 0;
            Object svc = rpg.getClass().getMethod("rpg").invoke(rpg);
            Object pr = svc.getClass().getMethod("get", Player.class).invoke(svc, t);
            @SuppressWarnings("unchecked")
            List<String> owned = (List<String>) pr.getClass().getField("ownedHeroes").get(pr);
            return owned == null ? 0 : owned.size();
        } catch (Throwable ignored) { return 0; }
    }

    private static double maxHealthOf(Player t) {
        try {
            var core = PhongCore.get();
            return core == null || core.adapter() == null ? 20.0 : core.adapter().getMaxHealthBase(t);
        } catch (Throwable ignored) { return 20.0; }
    }

    private static String playTimeOf(Player t) {
        try {
            long ticks = t.getStatistic(org.bukkit.Statistic.PLAY_ONE_MINUTE);
            long sec = ticks / 20L;
            long h = sec / 3600, m = (sec % 3600) / 60;
            return h + " giờ " + m + " phút";
        } catch (Throwable ignored) { return "0 giờ 0 phút"; }
    }

    private static String dateOf(long ms) {
        if (ms <= 0) return "chưa có";
        return new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format(new java.util.Date(ms));
    }

    private static ItemStack headOf(Player t, String name, List<String> loreLines) {
        ItemStack it = new ItemStack(Material.PLAYER_HEAD);
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            if (meta instanceof SkullMeta skull) {
                try { skull.setOwningPlayer(t); } catch (Throwable ignored) { }
            }
            meta.displayName(TextStyle.legacy(name));
            List<Component> lore = new ArrayList<>();
            for (String s : loreLines) lore.add(TextStyle.legacy(s));
            TextStyle.setWrappedLore(meta, lore);
            it.setItemMeta(meta);
        }
        return it;
    }

    private static ItemStack icon(Material mat, String name, List<String> loreLines) {
        ItemStack it = new ItemStack(mat);
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            meta.displayName(TextStyle.legacy(name));
            List<Component> lore = new ArrayList<>();
            for (String s : loreLines) lore.add(TextStyle.legacy(s));
            TextStyle.setWrappedLore(meta, lore);
            it.setItemMeta(meta);
        }
        return it;
    }

    private static final class NicknameServiceLabel {
        static String of(PhongCore core, UUID id) {
            var c = vn.aphongvn.phong.core.NicknameService.colorOf(core.nicknameColorKey(id));
            return c.label;
        }
    }
}
