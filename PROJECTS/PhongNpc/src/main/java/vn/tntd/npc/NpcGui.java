package vn.tntd.npc;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import vn.aphongvn.phong.api.MenuService;
import vn.aphongvn.phong.api.ScreenLayout;
import vn.aphongvn.phong.api.TextStyle;
import vn.aphongvn.phong.core.gui.BaseScreen;
import vn.aphongvn.phong.core.gui.PlayerHeadUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * GUI hội thoại NPC trên khung 54 ô (6×9) — ĐẠI TU V2 Gate B (nâng cấp từ 27 ô).
 * Hàng trên: đầu NPC + tên tiếng Việt có dấu, danh hiệu, mô tả ngắn, mã NPC.
 * Hàng giữa: 8 nút hội thoại (2 hàng × 4), mỗi nút mở GUI/lệnh tương ứng.
 * Hàng đáy: về Đại Sảnh (45) và Đóng (53) — dùng BaseScreen chuẩn, không bold/italic.
 */
public final class NpcGui {

    public static final int SIZE = 54;
    public static final int HEADER_SLOT = 4;
    public static final int CLOSE_SLOT = ScreenLayout.SLOT_CLOSE;
    public static final int HALL_SLOT = ScreenLayout.SLOT_PREV;

    private final PhongNpcPlugin plugin;
    private final NpcService npcs;
    private final BaseScreen base;

    public NpcGui(PhongNpcPlugin plugin, NpcService npcs) {
        this.plugin = plugin;
        this.npcs = npcs;
        this.base = new BaseScreen(plugin.core().menus());
    }

    /**
     * Bảng nút hội thoại: {slot, Material, tên, List<String> lore, actionId} — đúng 5 phần tử (index 0..4).
     * Lỗi cũ 22:38:11: đọc a[5]/a[4] → ArrayIndexOutOfBoundsException khi bấm bất kỳ NPC nào.
     * Đã chuyển sang tọa độ giữa khung 54 ô (hàng 2–3: 20..24 và 29..32).
     */
    static final Object[][] ACTIONS = {
            {20, Material.BOOK, "§eHướng dẫn", List.of("§7Mở Đại Sảnh Menu 54 ô", "§7và các lệnh chính"), "huongdan"},
            {21, Material.EXPERIENCE_BOTTLE, "§6Tu vi & Đột phá", List.of("§7Mở tu vi, chọn tướng,", "§7đột phá cảnh giới"), "tudao"},
            {22, Material.NETHER_STAR, "§fChiêu thức", List.of("§7Xem 4 chiêu của tướng", "§7và vũ khí chiến đấu"), "kynang"},
            {23, Material.COMPASS, "§dDịch chuyển 5 cõi", List.of("§7Hoa Quả Sơn, Long Cung,", "§7Địa Phủ, Thiên Đình, Tây Thiên"), "dichchuyen"},
            {24, Material.GOLD_INGOT, "§aCửa hàng", List.of("§7Mua bán Linh Thạch", "§7và chợ người chơi"), "thuongnhan"},
            {29, Material.ANVIL, "§bChế tạo & Cường hóa", List.of("§7Chế tạo đan dược, bùa", "§7và cường hóa vũ khí +12"), "renluyen"},
            {30, Material.DRAGON_EGG, "§cBoss & Nhiệm vụ", List.of("§7Xem lịch boss trong tuần", "§7và nhiệm vụ ngày"), "sukien"},
            {31, Material.ENDER_PEARL, "§9Liên kết Discord", List.of("§7Nhận mã liên kết", "§7và hỏi trợ lý AI"), "cholink"}
    };

    /** Tách dữ liệu 1 hàng ACTIONS an toàn (đúng 5 phần tử 0..4) — test và openGui dùng chung. */
    static Object[] resolveAction(Object[] a) {
        if (a == null || a.length < 5) {
            throw new IllegalArgumentException("Hàng ACTIONS phải có 5 phần tử (slot, material, name, lore, action)");
        }
        return new Object[] { a[0], a[1], a[2], a[3], a[4] };
    }

    static String buildTitle(NpcService.NpcDef d) {
        String name = d == null || d.name == null || d.name.isBlank() ? (d == null ? "NPC" : d.id) : d.name;
        String title = d == null ? "" : stripColor(d.title);
        return title == null || title.isBlank() ? name : name + " · " + title;
    }

    static List<String> headLore(NpcService.NpcDef d) {
        List<String> headLore = new ArrayList<>();
        headLore.add(d == null || d.title == null || d.title.isBlank() ? "§7NPC Thiếu Niên Tây Du" : d.title);
        headLore.add("§7Bấm các nút bên dưới để trò chuyện");
        headLore.add("§8Mã NPC: " + (d == null ? "?" : d.id));
        return headLore;
    }

    /** P47 (M1-14): /npc list mở GUI 54 ô liệt kê toàn bộ NPC, bấm để trò chuyện trực tiếp. */
    public void openList(Player p, int page) {
        java.util.List<NpcService.NpcDef> all = new ArrayList<>(npcs.defs().values());
        int perPage = 28;
        int pages = Math.max(1, (all.size() + perPage - 1) / perPage);
        int cur = Math.max(0, Math.min(pages - 1, page));
        MenuService.Menu menu = base.create("Danh Sách NPC · Thiếu Niên Tây Du (" + (cur + 1) + "/" + pages + ")", SIZE);
        menu.getInventory().setItem(HEADER_SLOT, PlayerHeadUtil.head(p, "§6✦ Danh Sách NPC Tây Du",
                List.of("§fTổng số: §e" + all.size() + " NPC §8· §fĐang sống: §a" + npcs.countAlive(),
                        "§fBấm vào NPC để mở hội thoại/nhanh chức năng")));
        int[] slots = {10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25, 28, 29, 30, 31, 32, 33, 34, 37, 38, 39, 40, 41, 42, 43};
        int start = cur * perPage;
        for (int k = 0; k < perPage && start + k < all.size(); k++) {
            NpcService.NpcDef d = all.get(start + k);
            boolean alive = npcs.isDefAlive(d.id);
            String action = d.action == null ? "" : d.action;
            List<String> lore = new ArrayList<>();
            lore.add(d.title == null ? "§7NPC Thiếu Niên Tây Du" : d.title);
            lore.add("§8Mã NPC: §f" + d.id + " §8· §b" + (d.world == null ? "world" : d.world));
            lore.add(actionLine(action));
            lore.add(alive ? "§a● Đang đứng trong thế giới" : "§7○ Chưa spawn trong thế giới");
            lore.add("§e▸ Bấm để mở hội thoại / chức năng");
            ItemStack head = PlayerHeadUtil.head(p, "§6✦ " + (d.name == null ? d.id : d.name), lore);
            final NpcService.NpcDef def = d;
            base.buttonNoDebounce(menu, slots[k], head, player -> {
                player.closeInventory();
                npcs.openDialogue(player, def);
            });
        }
        // P48 (M1-15): Admin có thêm nút quản lý NPC (đổi tên / xóa / spawn lại toàn bộ)
        if (p.hasPermission("phong.admin") || p.isOp()) {
            base.buttonNoDebounce(menu, 49, icon(Material.ANVIL, "§c✦ Quản Lý NPC (Admin)",
                    List.of("§7Bấm để xem hướng dẫn sửa tên / skin / xóa", "§7Lệnh: /phongadmin npc reload|respawn")),
                    pl -> {
                        pl.closeInventory();
                        pl.performCommand("phongadmin npc reload");
                        pl.sendMessage(vn.aphongvn.phong.api.TextStyle.legacy("§eSửa tên NPC tại file plugins/PhongNpc/config.yml → mục npcs: → name"));
                        pl.sendMessage(vn.aphongvn.phong.api.TextStyle.legacy("§eĐổi skin tại plugins/PhongNpc/npc_skins.json rồi chạy /phongadmin npc reload"));
                    });
        }
        if (cur > 0) base.buttonNoDebounce(menu, 45, icon(Material.ARROW, "§e◀ Trang trước",
                List.of("§fQuay lại trang " + cur)), pl -> openList(pl, cur - 1));
        if (cur + 1 < pages) base.buttonNoDebounce(menu, 46, icon(Material.ARROW, "§eTrang sau ▶",
                List.of("§fSang trang " + (cur + 2) + "/" + pages)), pl -> openList(pl, cur + 1));
        base.buttonNoDebounce(menu, HALL_SLOT, icon(Material.COMPASS, "§6Về Đại Sảnh",
                List.of("§7Mở /tntd — Đại Sảnh Menu 54 ô")), pl -> {
            pl.closeInventory();
            pl.performCommand("tntd");
        });
        base.setCloseAt(menu, CLOSE_SLOT);
        plugin.core().menus().open(p, menu);
    }

    private static String actionLine(String action) {
        switch (action == null ? "" : action) {
            case "help": case "huongdan": return "§fChức năng: §aMở Hướng Dẫn (/help)";
            case "stats": case "tudao": return "§fChức năng: §aTu Vi & Đột Phá (/stats)";
            case "shop": return "§fChức năng: §aCửa Hàng (/shop)";
            case "chetao": return "§fChức năng: §aXưởng Chế Tạo (/chetao)";
            case "nhiemvu": return "§fChức năng: §aNhiệm Vụ (/nhiemvu)";
            case "warps": return "§fChức năng: §aBản Đồ 5 Cõi (/warps)";
            case "skills": case "kynang": return "§fChức năng: §aKỹ Năng Tướng (/skills)";
            case "ask": return "§fChức năng: §aTrợ Lý AI (/ask)";
            case "heroshop": return "§fChức năng: §aCửa Hàng Tướng (/heroshop)";
            case "rank": return "§fChức năng: §aXếp Hạng Cảnh Giới (/rank)";
            case "thebai": return "§fChức năng: §aRút Thẻ Bài Ngày (/thebai)";
            case "events": return "§fChức năng: §aLịch Sự Kiện (/events)";
            case "boss": return "§fChức năng: §aBoss Thế Giới (/boss)";
            case "enchants": return "§fChức năng: §aThư Viện Phù Chú (/enchants)";
            case "ah": return "§fChức năng: §aChợ Đấu Giá (/ah)";
            case "enhance": return "§fChức năng: §aCường Hóa Vũ Khí (/enhance)";
            case "coi": return "§fChức năng: §aChào mừng cõi giới";
            default: return "§fChức năng: §aTrò chuyện";
        }
    }

    public void openGui(Player p, NpcService.NpcDef d) {
        NpcGuiLayout layout = NpcGuiLayout.forNpc(plugin, d);
        int size = layout != null ? layout.size : SIZE;
        String title = layout != null ? NpcGuiLayout.titleFor(d, layout) : buildTitle(d);
        if (title == null || title.isBlank()) title = buildTitle(d);
        MenuService.Menu menu = base.create(title, size);

        if (layout != null && layout.headerSlot >= 0 && layout.headerSlot < size && layout.headerMaterial != Material.PLAYER_HEAD) {
            List<String> hl = new ArrayList<>();
            for (String s : layout.headerLore) hl.add(NpcGuiLayout.placeholders(s, d));
            menu.getInventory().setItem(layout.headerSlot, icon(layout.headerMaterial, NpcGuiLayout.placeholders(layout.headerName, d), hl));
        } else {
            int hSlot = layout != null ? layout.headerSlot : HEADER_SLOT;
            String hName = layout != null ? NpcGuiLayout.placeholders(layout.headerName, d) : ("§6✦ " + (d == null ? "NPC" : d.name));
            List<String> hLore = new ArrayList<>();
            if (layout != null) {
                for (String s : layout.headerLore) hLore.add(NpcGuiLayout.placeholders(s, d));
            } else {
                hLore.addAll(headLore(d));
            }
            ItemStack head = PlayerHeadUtil.head(p, hName, hLore);
            if (hSlot >= 0 && hSlot < size) menu.getInventory().setItem(hSlot, head);
        }

        boolean hasButtons = layout != null && !layout.buttons.isEmpty();
        if (hasButtons) {
            for (NpcGuiLayout.ButtonDef b : layout.buttons) {
                if (b.slot < 0 || b.slot >= size) continue;
                List<String> bl = new ArrayList<>();
                for (String s : b.lore) bl.add(NpcGuiLayout.placeholders(s, d));
                String bName = NpcGuiLayout.placeholders(b.name, d);
                final String act = b.action;
                base.buttonNoDebounce(menu, b.slot, icon(b.material, bName, bl), player -> {
                    player.closeInventory();
                    npcs.runAction(player, act);
                });
            }
        } else {
            for (Object[] raw : ACTIONS) {
                Object[] a = resolveAction(raw);
                int slot = (Integer) a[0];
                if (slot >= size) continue;
                String act = (String) a[4];
                @SuppressWarnings("unchecked")
                List<String> lore = (List<String>) a[3];
                base.buttonNoDebounce(menu, slot, icon((Material) a[1], (String) a[2], lore), player -> {
                    player.closeInventory();
                    npcs.runAction(player, act);
                });
            }
        }
        if (layout != null) {
            int hSlot = layout.hallSlot;
            if (hSlot >= 0 && hSlot < size && hSlot != layout.closeSlot) {
                List<String> hl = new ArrayList<>();
                for (String s : layout.hallLore) hl.add(NpcGuiLayout.placeholders(s, d));
                base.buttonNoDebounce(menu, hSlot, icon(layout.hallMaterial, layout.hallName, hl), player -> {
                    player.closeInventory();
                    player.performCommand("tntd");
                });
            }
            int cSlot = layout.closeSlot;
            if (cSlot >= 0 && cSlot < size) {
                List<String> cl = new ArrayList<>();
                for (String s : layout.closeLore) cl.add(NpcGuiLayout.placeholders(s, d));
                base.buttonNoDebounce(menu, cSlot, icon(layout.closeMaterial, layout.closeName, cl), player -> {
                    player.closeInventory();
                });
            }
        } else {
            if (HALL_SLOT < size) {
                base.buttonNoDebounce(menu, HALL_SLOT, icon(Material.COMPASS, "§6Về Đại Sảnh",
                        List.of("§7Mở /tntd — Đại Sảnh Menu 54 ô")), player -> {
                    player.closeInventory();
                    player.performCommand("tntd");
                });
            }
            if (CLOSE_SLOT < size) base.setCloseAt(menu, CLOSE_SLOT);
        }
        plugin.core().menus().open(p, menu);
    }

    private static String stripColor(String s) {
        if (s == null) return "";
        return s.replaceAll("§[0-9a-fk-orA-FK-OR]", "");
    }

    private static ItemStack icon(Material m, String name, List<String> lines) {
        ItemStack it = new ItemStack(m);
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            meta.displayName(TextStyle.legacy(name));
            List<net.kyori.adventure.text.Component> lore = new ArrayList<>();
            for (String s : lines) if (s != null && !s.isEmpty()) lore.add(TextStyle.legacy(s));
            vn.aphongvn.phong.api.TextStyle.setWrappedLore(meta, lore);
            it.setItemMeta(meta);
        }
        return it;
    }
}
