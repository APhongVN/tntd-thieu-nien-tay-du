package vn.aphongvn.phong.core;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import vn.aphongvn.phong.api.MenuService;
import vn.aphongvn.phong.api.TextStyle;
import vn.aphongvn.phong.core.gui.BaseScreen;

import java.util.ArrayList;
import java.util.List;

/**
 * /tntd và /menu — ĐẠI SẢNH MENU 54 Ô (6×9) theo ĐẠI TU V2 §5.1.
 * Bố cục thoáng, KHÔNG phủ kín kính: khoảng trống giữa các nhóm item; chức năng rõ ràng.
 *  - Hàng 1: ô 4 = Thẻ Hồ Sơ Nhân Vật.
 *  - Hàng 2–4: Tướng · Cửa Hàng Tướng · Bản Đồ 5 Cõi · Xưởng Chế Tạo · Nhiệm Vụ · Chợ · Kỹ Năng ·
 *              Sự Kiện · Cường Hóa · Hộp Thư · Boss.
 *  - Hàng 5: Rank · Tộc · Biệt danh · Phù chú.
 *  - Hàng 6: Cài Đặt · Hướng Dẫn · Đóng · Trợ Lý AI · Thông Tin Server.
 * Chỉ tạo inventory qua MenuService/BaseScreen.
 */
public final class CoreMenu {

    public static final int SIZE = 54;
    public static final int SLOT_PROFILE = 4;
    public static final int SLOT_HERO = 10;
    public static final int SLOT_HEROSHOP = 12;
    public static final int SLOT_ISLANDS = 14;
    public static final int SLOT_CRAFT = 16;
    public static final int SLOT_QUESTS = 20;
    public static final int SLOT_MARKET = 22;
    public static final int SLOT_SKILLS = 24;
    public static final int SLOT_EVENTS = 28;
    public static final int SLOT_ENHANCE = 30;
    public static final int SLOT_MAIL = 32;
    public static final int SLOT_BOSS = 34;
    public static final int SLOT_RANK = 37;
    public static final int SLOT_RACE = 38;
    public static final int SLOT_NICK = 40;
    public static final int SLOT_ENCHANTS = 42;
    public static final int SLOT_SETTINGS = 45;
    public static final int SLOT_GUIDE = 46;
    public static final int SLOT_ASK = 48;
    public static final int SLOT_INFO = 49;
    public static final int SLOT_CLOSE = 53;

    private final PhongCore plugin;
    private final BaseScreen base;

    public CoreMenu(PhongCore plugin) {
        this.plugin = plugin;
        this.base = new BaseScreen(plugin.menus());
    }

    public void open(Player p) {
        String title = plugin.messages().raw("menu.title", "Thiếu Niên Tây Du");
        MenuService.Menu menu = base.create(title, SIZE);

        // P46: Bố cục 14 mục CÂN ĐỐI ĐỐI XỨNG (2 hàng × 5 + 1 hàng × 4), bỏ mục thừa, chữ trắng sạch
        base.buttonNoDebounce(menu, SLOT_PROFILE, playerHead(p), p2 -> {
            p2.closeInventory();
            p2.performCommand("hoso");
        });

        // P48 (M2-12 / M6-12): 16 mục chính — Trợ Lý Máy Chủ + Thông Tin Máy Chủ vào hàng chính (hàng 3 và hàng 4)
        // Hàng 2 (ô 10, 12, 14, 16) — Nhân vật & Chiến đấu (4 ô)
        place(menu, 10, Material.PLAYER_HEAD, "menu.hero-name", "Tướng Tây Du",
                "menu.hero-lore", "Xem 30 tướng & chi tiết 4 chiêu (/hero)", "PhongRpg", "hero");
        place(menu, 12, Material.EMERALD, "menu.heroshop-name", "Cửa Hàng Tướng",
                "menu.heroshop-lore", "Mua đầu tướng bằng Linh Thạch (/heroshop)", "PhongRpg", "heroshop");
        place(menu, 14, Material.BLAZE_ROD, "menu.skills-name", "Kỹ Năng",
                "menu.skills-lore", "Chi tiết 4 chiêu phím 1-4 (/skills)", "PhongSkills", "skills");
        place(menu, 16, Material.DRAGON_BREATH, "Chọn Tộc Tây Du", "Tộc Tây Du",
                "Mua & kích hoạt 7 tộc Tây Du (/toc)", "Mua & kích hoạt 7 tộc Tây Du (/toc)", "PhongRpg", "toc");

        // Hàng 3 (ô 19, 21, 23, 25) — Thế giới & Hoạt động (4 ô)
        place(menu, 19, Material.COMPASS, "menu.islands-name", "Bản Đồ 5 Cõi",
                "menu.islands-lore", "5 thế giới Tây Du độc lập (/warps)", "PhongWorld", "warps");
        place(menu, 21, Material.WRITABLE_BOOK, "menu.quests-name", "Nhiệm Vụ",
                "menu.quests-lore", "15 chặng hành trình & ngày (/nhiemvu)", "PhongWorld", "nhiemvu");
        place(menu, 23, Material.NETHER_STAR, "menu.events-name", "Sự Kiện",
                "menu.events-lore", "Lịch sự kiện giờ VN (/events)", "PhongWorld", "events");
        place(menu, 25, Material.DRAGON_EGG, "menu.boss-name", "Boss Thế Giới",
                "menu.boss-lore", "Săn Boss 3D Ngũ Cõi (/boss)", "PhongBoss", "boss");

        // Hàng 4 (ô 28, 30, 32, 34) — Chế tạo, Kinh tế & Hỗ trợ (4 ô)
        place(menu, 28, Material.ANVIL, "menu.craft-name", "Xưởng Chế Tạo",
                "menu.craft-lore", "Rèn Vũ Khí & trang bị (/chetao)", "PhongCraft", "chetao");
        place(menu, 30, Material.ENCHANTING_TABLE, "menu.enhance-name", "Cường Hóa",
                "menu.enhance-lore", "Cường hóa vũ khí +0..+12 (/enhance)", "PhongCraft", "enhance");
        base.buttonNoDebounce(menu, 32, icon(Material.ENDER_PEARL, "§b▸ Trợ Lý Máy Chủ",
                List.of("§fHỏi đáp thông tin Tây Du (/ask)", "§e▸ Bấm để mở /ask")), p2 -> {
            p2.closeInventory();
            p2.performCommand("ask");
        });
        base.buttonNoDebounce(menu, 34, icon(Material.WRITTEN_BOOK, "§6▸ Thông Tin Máy Chủ",
                List.of("§fThiếu Niên Tây Du · Paper 1.21.11",
                        "§f30 tướng · 120 chiêu · 5 cõi độc lập",
                        "§fDiscord: §9discord.gg/thieunientaydu")), p2 -> {
            p2.closeInventory();
            p2.performCommand("mail");
        });

        // Hàng 5 (ô 37, 39, 41, 43) — Kinh tế, Phù chú & Phúc lợi (4 ô) -> tổng 16 mục chính
        base.buttonNoDebounce(menu, 37, icon(Material.GOLD_INGOT, "§6▸ Chợ Đấu Giá",
                List.of("§fMua bán vật phẩm giữa người chơi (/ah)", "§e▸ Bấm để mở /ah")), p2 -> {
            p2.closeInventory();
            p2.performCommand("ah");
        });
        base.buttonNoDebounce(menu, 39, icon(Material.NAME_TAG, "§6▸ Hạng & Tu Tiên",
                List.of("§fHuy hiệu pixel, kho /kho & quyền lợi (/rank)", "§e▸ Bấm để mở /rank")), p2 -> {
            p2.closeInventory();
            p2.performCommand("rank");
        });
        base.buttonNoDebounce(menu, 41, icon(Material.ENCHANTED_BOOK, "§6▸ Phù Chú",
                List.of("§fThư viện sách & bàn phù chú (/ce)", "§e▸ Bấm để mở /enchants")), p2 -> {
            p2.closeInventory();
            p2.performCommand("enchants");
        });
        base.buttonNoDebounce(menu, 43, icon(Material.CHEST, "§6▸ Thẻ Bài Ngày",
                List.of("§fRút thưởng miễn phí mỗi ngày (/thebai)", "§e▸ Bấm để mở /thebai")), p2 -> {
            p2.closeInventory();
            p2.performCommand("thebai");
        });

        // Thanh đáy (45, 46, 48, 53)
        base.buttonNoDebounce(menu, SLOT_SETTINGS, icon(Material.REDSTONE_TORCH, "§6Cài Đặt",
                List.of("§fTùy chỉnh phím chiêu, La Bàn, giáp", "§e▸ Bấm để mở /settings")), p2 -> {
            p2.closeInventory();
            p2.performCommand("settings");
        });
        base.buttonNoDebounce(menu, SLOT_GUIDE, icon(Material.BOOK, "§6Hướng Dẫn",
                List.of("§fHướng dẫn chi tiết 12 mục (/help)", "§e▸ Bấm để mở /help")), p2 -> {
            p2.closeInventory();
            p2.performCommand("help");
        });
        base.setCloseAt(menu, SLOT_CLOSE);
        plugin.menus().open(p, menu);
    }

    private void place(MenuService.Menu menu, int slot, Material mat, String nameKey, String nameFallback,
                       String loreKey, String loreFallback, String module, String cmd) {
        boolean available = hasModule(module);
        ItemStack iconItem = button(mat, nameKey, nameFallback, loreKey, loreFallback, available);
        base.buttonNoDebounce(menu, slot, iconItem, p -> playAndDispatch(p, module, cmd));
    }

    private void playAndDispatch(Player p, String module, String cmd) {
        plugin.adapter().playSound(p, "UI_BUTTON_CLICK", 1.0f, 1.0f);
        dispatch(p, module, cmd);
    }

    private static boolean hasModule(String pluginName) {
        return Bukkit.getPluginManager().getPlugin(pluginName) != null;
    }

    private ItemStack playerHead(Player p) {
        ItemStack it = new ItemStack(Material.PLAYER_HEAD);
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            if (meta instanceof SkullMeta skull) {
                try { skull.setOwningPlayer(p); } catch (Throwable t) { vn.aphongvn.phong.api.Diag.debug("CoreMenu.head", t); }
            }
            meta.displayName(TextStyle.plainStyle(TextStyle.legacy("§6✦ " + p.getName())));
            RankCatalog.RankDef rDef = RankCatalog.resolve(plugin.groupOf(p));
            int myRank = plugin.rankOf(p);
            List<String> lore = List.of(
                    vn.aphongvn.phong.api.LoreComposer.typeTag("HỒ SƠ CÁ NHÂN", rDef.hex),
                    vn.aphongvn.phong.api.LoreComposer.kv("Biệt danh", plugin.nicknameDisplay(p), "§7", "§f"),
                    vn.aphongvn.phong.api.LoreComposer.kv("Hạng", rDef.legacy + rDef.display, "§7", rDef.legacy),
                    vn.aphongvn.phong.api.LoreComposer.kv("Tướng", plugin.heroOf(p).isEmpty() ? "Chưa chọn" : plugin.heroOf(p), "§7", "§f"),
                    vn.aphongvn.phong.api.LoreComposer.kv("Tộc", plugin.raceOf(p), "§7", "§d"),
                    vn.aphongvn.phong.api.LoreComposer.kv("Cảnh giới", plugin.rankName(myRank) + " §8(§e" + plugin.rankOf(p) + "/15 · Tầng " + plugin.stageOf(p) + "/9§8)", "§7", TextStyle.hexTag(RankCatalog.realmHex(myRank))),
                    vn.aphongvn.phong.api.LoreComposer.divider("§8", 24),
                    vn.aphongvn.phong.api.LoreComposer.hint("Bấm để mở", "/profile")
            );
            vn.aphongvn.phong.api.LoreComposer.apply(meta, lore);
            it.setItemMeta(meta);
        }
        return it;
    }

    private static ItemStack icon(Material m, String name, List<String> lines) {
        ItemStack it = new ItemStack(m);
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            meta.displayName(TextStyle.plainStyle(TextStyle.legacy(name)));
            vn.aphongvn.phong.api.LoreComposer.apply(meta, lines);
            it.setItemMeta(meta);
        }
        return it;
    }

    private ItemStack button(Material mat, String nameKey, String nameFallback, String loreKey, String loreFallback, boolean available) {
        String name = plugin.messages().raw(nameKey, nameFallback);
        String desc = plugin.messages().raw(loreKey, loreFallback);
        String status = available ? plugin.messages().raw("menu.click", "§e▸ Bấm để mở")
                : "§c" + plugin.messages().raw("menu.coming-soon", "Sắp mở");
        return icon(mat, (available ? "§6▸ " : "§8▸ ") + name, List.of("§f" + desc, status));
    }

    private void dispatch(Player p, String module, String cmd) {
        if (!hasModule(module)) {
            plugin.adapter().playSound(p, "ENTITY_VILLAGER_NO", 1.0f, 1.0f);
            plugin.messages().send(p, "menu.coming-soon");
            return;
        }
        p.closeInventory();
        p.performCommand(cmd);
    }
}
