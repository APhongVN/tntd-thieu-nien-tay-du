package vn.aphongvn.phong.core.gui;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import vn.aphongvn.phong.api.ItemModelUtil;
import vn.aphongvn.phong.api.LoreComposer;
import vn.aphongvn.phong.api.MenuService;
import vn.aphongvn.phong.api.ScreenLayout;
import vn.aphongvn.phong.api.TextStyle;
import vn.aphongvn.phong.core.PhongCore;
import vn.aphongvn.phong.core.RankCatalog;

import java.util.ArrayList;
import java.util.List;

/**
 * RankGui (/rank) — Bảng Hạng & 15 Cảnh Giới Tu Luyện (Phàm Nhân → Sáng Thế), phân trang 2 trang.
 */
public final class RankGui {

    public static final int SIZE = 54;
    public static final int HEADER_SLOT = 4;
    public static final int BACK_SLOT = ScreenLayout.SLOT_PREV;
    public static final int LOBBY_SLOT = ScreenLayout.SLOT_LOBBY;
    public static final int STATS_SLOT = ScreenLayout.SLOT_ACTION;
    public static final int CLOSE_SLOT = ScreenLayout.SLOT_CLOSE;
    public static final int PREV_SLOT = 45;
    public static final int NEXT_SLOT = 46;

    private static final String[] REALM_NAMES = RankCatalog.REALM_NAMES;
    private static final String[] REALM_DESCS = {
            "Khởi đầu bước vào con đường tu tiên Tây Du.",
            "Hấp thu linh khí trời đất, khai mở kinh mạch.",
            "Khai mở đan điền nguyên khí, linh lực cuồn cuộn.",
            "Âm dương ly hợp, thần hồn hòa quyện cùng trời đất.",
            "Chân nguyên bất diệt, tu vi tinh thuần vững chắc.",
            "Thần du vạn dặm, bước đầu thông hiểu không gian — mở khóa /fly.",
            "Siêu phàm thoát tục, thân tâm vượt ngoài giới hạn phàm trần.",
            "Nhập thánh lưu danh, thánh lực hộ thân — mở khóa /heal.",
            "Thánh vương trấn cõi, uy danh chấn động ngũ đại châu — mở khóa /feed.",
            "Hư vương nắm giữ hư không, pháp tắc đại thành.",
            "Đạo nguyên viên mãn, ngộ sâu đạo pháp — mở khóa bản đồ Địa Phủ.",
            "Đế tôn chí cao, chúng tiên cúi đầu — mở khóa /repair.",
            "Khai thiên lập địa, mỗi tầng cách biệt một trời — mở khóa /buff.",
            "Tạo vật chi chủ, nắm giữ quy luật sáng tạo vạn vật.",
            "Sáng Thế — đỉnh cao tối thượng, gần như đấng sáng tạo."
    };
    private static final String[][] REALM_PERK_LINES = {
            {"Kho chứa /kho: 1 túi", "Quyền cơ bản người chơi"},
            {"Kho chứa /kho: 2 túi", "Chỉ số: +2 Máu · +2% Sát thương"},
            {"Kho chứa /kho: 3 túi", "Chỉ số: +4 Máu · +4% Sát thương"},
            {"Kho chứa /kho: 4 túi", "Chỉ số: +6 Máu · +6% Sát thương"},
            {"Kho chứa /kho: 5 túi", "Chỉ số: +8 Máu · +8% Sát thương"},
            {"Lệnh /fly (trừ khu PvP)", "Kho chứa /kho: 7 túi", "Chỉ số: +10 Máu · +10% ST"},
            {"Kho chứa /kho: 10 túi", "Kit hằng ngày: /kit bậc 7"},
            {"Lệnh /heal (hồi đầy máu)", "Kho chứa /kho: 12 túi", "Chỉ số: +14 Máu · +14% ST"},
            {"Lệnh /feed (hồi đầy no)", "Kho chứa /kho: 14 túi", "Kit hằng ngày: /kit bậc 9"},
            {"Kho chứa /kho: 16 túi", "Chỉ số: +18 Máu · +18% ST"},
            {"Kho chứa /kho: 20 túi", "Chỉ số: +20 Máu · +20% ST"},
            {"Lệnh /repair (sửa đồ)", "Kho chứa /kho: 24 túi", "Kit hằng ngày: /kit bậc 12"},
            {"Lệnh /buff · /fly cả PvP", "Kho chứa /kho: 30 túi", "Chỉ số: +24 Máu · +24% ST"},
            {"Kho chứa /kho: 40 túi", "Kit hằng ngày: /kit bậc 14"},
            {"Cảnh giới tối thượng Sáng Thế", "Kho chứa /kho: 50 túi", "Kit hằng ngày: /kit bậc 15"}
    };
    private static final String[] REALM_MAT_NAMES = {
            "IRON_NUGGET", "LAPIS_LAZULI", "PRISMARINE_SHARD", "EMERALD", "AMETHYST_SHARD",
            "FEATHER", "PHANTOM_MEMBRANE", "GOLDEN_APPLE", "GOLD_BLOCK", "CRYING_OBSIDIAN",
            "END_CRYSTAL", "TOTEM_OF_UNDYING", "NETHER_STAR", "BEACON", "DRAGON_EGG"
    };
    private static final Material[] REALM_FALLBACKS = {
            Material.IRON_NUGGET, Material.LAPIS_LAZULI, Material.PRISMARINE_SHARD, Material.EMERALD, Material.PRISMARINE_CRYSTALS,
            Material.FEATHER, Material.PHANTOM_MEMBRANE, Material.GOLDEN_APPLE, Material.GOLD_BLOCK, Material.CRYING_OBSIDIAN,
            Material.END_CRYSTAL, Material.TOTEM_OF_UNDYING, Material.NETHER_STAR, Material.BEACON, Material.DRAGON_EGG
    };
    private static final int RULE_W = 30;

    private final PhongCore plugin;
    private final BaseScreen base;

    public RankGui(PhongCore plugin) {
        this.plugin = plugin;
        this.base = new BaseScreen(plugin.menus());
    }

    public void open(Player p) {
        open(p, 0);
    }

    public void open(Player p, int page) {
        String currentGroup = plugin.groupOf(p);
        String curLow = currentGroup == null ? "default" : currentGroup.toLowerCase(java.util.Locale.ROOT);
        RankCatalog.RankDef current = RankCatalog.resolve(currentGroup);
        int myRealm = Math.max(1, Math.min(RankCatalog.RANK_COUNT, plugin.rankOf(p)));
        String myRealmName = REALM_NAMES[myRealm - 1];
        int vaultLim = RankCatalog.vaultLimit(myRealm);
        int curPage = page == 0 ? 0 : 1;

        MenuService.Menu menu = base.create(curPage == 0 ? "Hạng Thành Viên · 15 Cảnh Giới (1/2)" : "Hạng Thành Viên · 15 Cảnh Giới (2/2)", SIZE);

        List<String> hLore = new ArrayList<>();
        hLore.add("§8[" + TextStyle.hexTag(current.hex) + TextStyle.smallCapsVi("Hồ sơ hạng") + "§8]");
        hLore.add(LoreComposer.section("Hiện Tại", "§8", "§6", RULE_W));
        hLore.add(LoreComposer.indent("§f" + TextStyle.smallCapsVi("Nhóm máy chủ") + ": " + TextStyle.hexTag(current.hex) + current.display, 1));
        hLore.add(LoreComposer.indent("§f" + TextStyle.smallCapsVi("Cảnh giới") + ": " + TextStyle.hexTag(RankCatalog.realmHex(myRealm)) + myRealmName + " §8(§e" + myRealm + "§f/§e" + RankCatalog.RANK_COUNT + "§8)", 1));
        hLore.add(LoreComposer.indent("§f" + TextStyle.smallCapsVi("Kho chứa /kho") + ": §e" + vaultLim + " §ftúi", 1));
        hLore.add(LoreComposer.divider("§8", RULE_W));
        hLore.add("§a✔ Công bằng PvP · Không bán quyền quản trị");
        ItemStack header = icon(Material.NETHER_STAR,
                TextStyle.hexTag(current.hex) + current.glyph + " " + current.display + " §8· §f" + p.getName(), hLore);
        ItemModelUtil.apply(header, current.modelId);
        menu.getInventory().setItem(HEADER_SLOT, header);

        // 3 nhóm chuẩn: ADMIN, HELPER, PHÀM NHÂN
        RankCatalog.RankDef[] shownStaff = {
                RankCatalog.resolve("admin"),
                RankCatalog.resolve("helper"),
                RankCatalog.resolve("default")
        };
        int[] staffSlots = {11, 13, 15};
        for (int i = 0; i < shownStaff.length; i++) {
            RankCatalog.RankDef d = shownStaff[i];
            boolean isCurrent = (i == 0 && ("owner".equals(curLow) || "admin".equals(curLow)))
                    || (i == 1 && ("moderator".equals(curLow) || "helper".equals(curLow)))
                    || (i == 2 && !("owner".equals(curLow) || "admin".equals(curLow) || "moderator".equals(curLow) || "helper".equals(curLow)));
            String hCol = TextStyle.hexTag(d.hex);
            List<String> lore = new ArrayList<>();
            lore.add("§8[" + hCol + TextStyle.smallCapsVi("Hạng") + "§8] · " + hCol + d.badge);
            lore.add(LoreComposer.section("Mở Khóa Các Quyền ▼", "§8", "§a", RULE_W));
            lore.add(LoreComposer.indent("§8→ §f" + d.perkNote, 1));
            lore.add(LoreComposer.section("Hiển Thị Tin Nhắn ▼", "§8", "§b", RULE_W));
            lore.add(LoreComposer.indent(hCol + "§f" + p.getName() + " §8: §fXin chào!", 1));
            lore.add(LoreComposer.section("Trạng Thái Hiện Tại ▼", "§8", "§e", RULE_W));
            lore.add(LoreComposer.indent(isCurrent ? "§a✔ Đang sở hữu hạng này" : "§c✖ Chưa sở hữu", 1));
            lore.add(LoreComposer.divider("§8", RULE_W));
            lore.add("§f" + d.description);
            ItemStack it = icon(isCurrent ? Material.NETHER_STAR : Material.PAPER,
                    hCol + d.glyph + " " + d.display + (isCurrent ? " §a(Hiện tại)" : ""), lore);
            ItemModelUtil.apply(it, d.modelId);
            menu.getInventory().setItem(staffSlots[i], it);
        }

        // Mỗi trang hiển thị 8 cảnh giới ở 2 hàng giữa (28..34 + 37..43); cộng thêm 1 ô tổng quan
        int startRealm = curPage * 8;
        int[] slots = {28, 29, 30, 31, 32, 33, 34, 37, 38, 39, 40, 41, 42, 43};
        for (int k = 0; k < 8; k++) {
            int i = startRealm + k;
            if (i >= REALM_NAMES.length) break;
            int realm = i + 1;
            String rHex = RankCatalog.realmHex(realm);
            String rCol = TextStyle.hexTag(rHex);
            String rGlyph = RankCatalog.realmGlyph(realm);
            boolean reached = myRealm >= realm;
            boolean isNow = myRealm == realm;
            List<String> lore = new ArrayList<>();
            lore.add("§8[" + rCol + TextStyle.smallCapsVi("Cảnh giới") + "§8] · §fBậc §e" + realm + "§f/§e" + RankCatalog.RANK_COUNT);
            lore.add(LoreComposer.section("Mở Khóa Các Quyền ▼", "§8", "§a", RULE_W));
            for (String pl : REALM_PERK_LINES[i]) lore.add(LoreComposer.indent("§8→ §f" + pl, 1));
            lore.add(LoreComposer.section("Hiển Thị Tin Nhắn ▼", "§8", "§b", RULE_W));
            lore.add(LoreComposer.indent(rCol + rGlyph + " " + rCol + REALM_NAMES[i] + " §8· §f" + p.getName(), 1));
            lore.add(LoreComposer.section("Trạng Thái Hiện Tại ▼", "§8", "§e", RULE_W));
            lore.add(LoreComposer.indent(isNow ? "§e★ Đang ở cảnh giới này" : reached ? "§a✔ Đã đạt được" : "§c✖ Chưa mở khóa", 1));
            lore.add(LoreComposer.divider("§8", RULE_W));
            lore.add("§f" + REALM_DESCS[i]);
            Material mat = resolveMat(REALM_MAT_NAMES[i], REALM_FALLBACKS[i]);
            ItemStack rItem = icon(mat, rCol + rGlyph + " " + rCol + REALM_NAMES[i], lore);
            menu.getInventory().setItem(slots[k], rItem);
        }

        menu.getInventory().setItem(40, icon(Material.EXPERIENCE_BOTTLE,
                "§d✦ Hành Trình Tu Luyện",
                List.of(
                        LoreComposer.section("Tiến Độ", "§8", "§d", RULE_W),
                        LoreComposer.indent("§f" + TextStyle.smallCapsVi("Cảnh giới") + ": " + TextStyle.hexTag(RankCatalog.realmHex(myRealm)) + myRealmName + " §8(§e" + myRealm + "§f/§e" + RankCatalog.RANK_COUNT + "§8)", 1),
                        LoreComposer.indent("§f" + TextStyle.smallCapsVi("Kho chứa /kho") + ": §e" + vaultLim + " §ftúi", 1),
                        LoreComposer.divider("§8", RULE_W),
                        "§fĐột phá khi đủ tu vi: §e/dotpha"
                )));

        if (curPage > 0) {
            base.buttonNoDebounce(menu, PREV_SLOT, icon(Material.ARROW, "§e◀ Bậc 1 - 8", List.of()), player -> open(player, 0));
        } else {
            base.buttonNoDebounce(menu, NEXT_SLOT, icon(Material.ARROW, "§eBậc 9 - 15 ▶",
                    List.of("§fBấm để xem các cảnh giới cao hơn")), player -> open(player, 1));
        }
        base.buttonNoDebounce(menu, LOBBY_SLOT, icon(Material.COMPASS, "§6Về Đại Sảnh",
                List.of("§fMở menu chính §e/tntd")), player -> { player.closeInventory(); player.performCommand("tntd"); });
        base.buttonNoDebounce(menu, STATS_SLOT, icon(Material.BLAZE_POWDER, "§dXem Tu Vi & Đột Phá",
                List.of("§fMở bảng tiến độ §e/stats §f· §e/dotpha")), player -> { player.closeInventory(); player.performCommand("stats"); });
        base.setCloseAt(menu, CLOSE_SLOT);
        plugin.menus().open(p, menu);
    }

    private static Material resolveMat(String name, Material fallback) {
        try {
            Material m = Material.matchMaterial(name);
            return m == null ? fallback : m;
        } catch (Throwable ignored) { return fallback; }
    }

    private static ItemStack icon(Material mat, String name, List<String> loreLines) {
        ItemStack it = new ItemStack(mat);
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            meta.displayName(TextStyle.legacyAllowBold(name));
            LoreComposer.apply(meta, loreLines, true);
            it.setItemMeta(meta);
        }
        return it;
    }
}
