package vn.tntd.craft;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import vn.aphongvn.phong.api.EasternPalette;
import vn.aphongvn.phong.api.MenuService;
import vn.aphongvn.phong.api.ScreenLayout;
import vn.aphongvn.phong.api.TextStyle;
import vn.aphongvn.phong.core.gui.BaseScreen;
import vn.aphongvn.phong.core.gui.ConfirmModalScreen;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * CraftStationGui — Xưởng Rèn & Luyện Đan 54 ô (6×9), luồng Drill-Down 3 tầng (Gate B).
 * Tầng 1: 5 tab đỉnh: Tổng Hợp | 5 Hải Đảo & Bí Cảnh | Sự Kiện | Cường Hóa & Tái Chế | Kho.
 * Tầng 2: danh sách 6–8 vật phẩm của Đảo/Nhóm (lore đầy đủ: độ hiếm, stats, set 2/4, nguồn rơi, trạng thái).
 * Tầng 3: công thức chi tiết từng nguyên liệu ghi "Đang có: X/Y (Túi + Kho)" xanh/đỏ, xem trước thành phẩm,
 *         nút Chế Tạo (LIME_CONCRETE) + Chế Tạo Tối Đa + lấy từ kho.
 * Quy tắc chữ: tiếng Việt có dấu chuẩn, 0 bold/italic; palette 7 bậc Đông Phương.
 */
public final class CraftStationGui {

    public static final int TAB_GENERAL = 0;
    public static final int TAB_ISLANDS = 1;
    public static final int TAB_EVENTS = 2;
    public static final int TAB_ENHANCE = 3;
    public static final int TAB_WAREHOUSE = 4;
    public static final int TAB_COUNT = 5;
    public static final int[] TAB_SLOTS = {1, 2, 3, 5, 6};

    public static final int MATERIAL_SLOT_COUNT = 12;
    public static final int[] MATERIAL_SLOTS = {19, 20, 21, 22, 23, 24, 28, 29, 30, 31, 32, 33};
    public static final int PREVIEW_SLOT = 13;
    public static final int CRAFT_SLOT = 38;
    public static final int MAX_CRAFT_SLOT = 39;
    public static final int PULL_ALL_SLOT = 40;
    public static final int BACK_TIER1_SLOT = ScreenLayout.SLOT_PREV;
    public static final int WAREHOUSE_INFO_SLOT = ScreenLayout.SLOT_CENTER;
    public static final int CLOSE_SLOT = ScreenLayout.SLOT_CLOSE;

    public static final int WAREHOUSE_PULL_SLOT = 43;
    public static final int ENHANCE_ACTION_SLOT = 13;
    public static final int WARD_TOGGLE_SLOT = 15;
    public static final int SALVAGE_SLOT = 31;
    public static final int[] ISLAND_CARD_SLOTS = {19, 21, 23, 29, 31};

    private final PhongCraftPlugin plugin;
    private final BaseScreen base;

    public CraftStationGui(PhongCraftPlugin plugin) {
        this.plugin = plugin;
        this.base = new BaseScreen(plugin.core().menus());
    }

    public void open(Player p) {
        openTab(p, TAB_ISLANDS);
    }

    public void openTab(Player p, int tab) {
        int t = Math.max(0, Math.min(TAB_COUNT - 1, tab));
        switch (t) {
            case TAB_ISLANDS -> openTier1(p);
            case TAB_GENERAL -> openItemList(p, CraftCatalog.GROUP_GENERAL, TAB_GENERAL, 0);
            case TAB_EVENTS -> openItemList(p, CraftCatalog.GROUP_EVENT, TAB_EVENTS, 0);
            case TAB_ENHANCE -> openEnhance(p);
            default -> openWarehouse(p);
        }
    }

    public static String tabName(int tab) {
        int t = Math.max(0, Math.min(TAB_COUNT - 1, tab));
        return switch (t) {
            case TAB_GENERAL -> "Tổng Hợp";
            case TAB_ISLANDS -> "5 Hải Đảo & Bí Cảnh";
            case TAB_EVENTS -> "Sự Kiện";
            case TAB_ENHANCE -> "Cường Hóa & Tái Chế";
            default -> "Kho Nguyên Liệu";
        };
    }

    // ===================== TẦNG 1: NHÓM & 5 HẢI ĐẢO =====================

    public void openTier1(Player p) {
        MenuService.Menu menu = base.create("Xưởng Rèn · Tầng 1 Chọn Đảo & Nhóm", 54);
        fill(menu);
        renderTopTabs(menu, p, TAB_ISLANDS);
        menu.getInventory().setItem(4, icon(Material.CRAFTING_TABLE,
                EasternPalette.colored("Xưởng Rèn & Luyện Đan", EasternPalette.Rarity.LEGENDARY),
                List.of("§7Tầng 1: chọn nhóm hoặc bí cảnh (5 đảo)", "§7Tầng 2: danh mục vật phẩm đầy đủ chỉ số",
                        "§7Tầng 3: công thức kèm Đang có: X/Y (Túi + Kho)", "§8Tổng " + CraftCatalog.all().size() + " vật phẩm chế tạo")));

        int[] slots = ISLAND_CARD_SLOTS;
        for (int i = 0; i < CraftCatalog.ISLANDS.length && i < slots.length; i++) {
            CraftCatalog.Island isl = CraftCatalog.ISLANDS[i];
            List<CraftCatalog.ItemDef> items = CraftCatalog.inGroup(isl.id);
            List<String> lore = new ArrayList<>();
            lore.add("§7" + isl.desc);
            lore.add("§7Cấp: §f" + isl.level + " §8· §7Boss: §c" + isl.boss);
            lore.add("§7Danh mục: §f" + items.size() + " món trang bị & phụ kiện");
            lore.add("§8Nguyên liệu: " + isl.materials.length + " loại đặc thù");
            lore.add("§e▸ Bấm để mở Tầng 2 — danh sách vật phẩm");
            base.buttonNoDebounce(menu, slots[i],
                    icon(isl.icon, EasternPalette.hex("✦ " + isl.name, EasternPalette.LEGENDARY_HEX), lore),
                    player -> openItemList(player, isl.id, TAB_ISLANDS, 0));
        }
        menu.getInventory().setItem(45, icon(Material.BOOK,
                EasternPalette.colored("Tổng Hợp & Sự Kiện", EasternPalette.Rarity.RARE),
                List.of("§7Tab Tổng Hợp: 8 món nguyên liệu nền", "§7Tab Sự Kiện: 4 món giới hạn mùa",
                        "§e▸ Bấm tab phía trên để chuyển")));
        base.buttonNoDebounce(menu, 49, icon(Material.CHEST, EasternPalette.colored("Kho Nguyên Liệu", EasternPalette.Rarity.UNCOMMON),
                List.of("§7Đang lưu: §f" + plugin.craft().warehouse().total(p.getUniqueId()) + " nguyên liệu",
                        "§e▸ Bấm để mở Kho")), player -> openTab(player, TAB_WAREHOUSE));
        base.setCloseAt(menu, CLOSE_SLOT);
        plugin.core().menus().open(p, menu);
    }

    // ===================== TẦNG 2: DANH SÁCH VẬT PHẨM =====================

    public void openItemList(Player p, String groupId, int tab, int page) {
        boolean isIsland = CraftCatalog.island(groupId) != null && !CraftCatalog.GROUP_GENERAL.equals(groupId)
                && !CraftCatalog.GROUP_EVENT.equals(groupId);
        String title;
        if (CraftCatalog.island(groupId) != null) {
            title = "Xưởng Rèn · Tầng 2 · " + CraftCatalog.island(groupId).name;
        } else if (CraftCatalog.GROUP_GENERAL.equals(groupId)) {
            title = "Xưởng Rèn · Tầng 2 · Tổng Hợp";
        } else {
            title = "Xưởng Rèn · Tầng 2 · Sự Kiện";
        }
        MenuService.Menu menu = base.create(title, 54);
        fill(menu);
        for (int i = 0; i < TAB_COUNT; i++) {
            int tt = i;
            boolean active = i == tab;
            base.buttonNoDebounce(menu, TAB_SLOTS[i], icon(active ? Material.LIME_STAINED_GLASS_PANE : Material.BLACK_STAINED_GLASS_PANE,
                    (active ? "§a▸ " : "§8") + tabName(i), List.of(active ? "§7Đang mở" : "§7Bấm để chuyển tab")),
                    player -> openTab(player, tt));
        }
        List<CraftCatalog.ItemDef> list = CraftCatalog.inGroup(groupId);
        Map<String, Integer> bag = plugin.craft().bagMap(p);
        Map<String, Integer> wh = plugin.craft().warehouse().all(p.getUniqueId());
        menu.getInventory().setItem(4, icon(CraftCatalog.island(groupId) == null ? Material.CRAFTING_TABLE : CraftCatalog.island(groupId).icon,
                EasternPalette.colored(CraftCatalog.island(groupId) == null ? (CraftCatalog.GROUP_GENERAL.equals(groupId) ? "Tổng Hợp" : "Sự Kiện") : CraftCatalog.island(groupId).name, EasternPalette.Rarity.LEGENDARY),
                List.of("§7Tầng 2/3 — danh mục " + list.size() + " món",
                        "§7Bấm vào từng món để xem chỉ số, set 2/4 và công thức",
                        "§eThời gian chơi sẽ thấy ngay trang bị có thể chế tạo")));
        int[] slots = {19, 20, 21, 22, 23, 24, 25, 28, 29, 30, 31, 32, 33, 34, 37, 38, 39, 40};
        for (int i = 0; i < list.size() && i < slots.length; i++) {
            CraftCatalog.ItemDef def = list.get(i);
            List<String> lore = new ArrayList<>();
            lore.add("§8[" + TextStyle.hexTag(def.hex()) + TextStyle.smallCapsVi(def.rarityLabel()) + "§8] §8· §f" + def.type);
            lore.add(vn.aphongvn.phong.api.LoreComposer.divider("§8", 30));
            for (String st : def.stats) lore.add("§c⚔ §f" + vn.aphongvn.phong.api.LoreComposer.highlightNumbers(st, "§c"));
            if (!def.setBonus.isEmpty()) lore.add("§b✦ §f" + vn.aphongvn.phong.api.LoreComposer.highlightNumbers(def.setBonus.get(0), "§b"));
            if (def.drops.size() > 0) lore.add("§d• §7" + def.drops.get(0));
            lore.add("");
            lore.add(CraftMath.statusText(bag, wh, def.materials));
            lore.add("§e▸ Bấm để xem công thức 3 tầng và chế tạo");
            ItemStack ic = icon(def.icon == null ? Material.PAPER : def.icon,
                    EasternPalette.colored(def.rarity.icon() + " " + def.name, def.rarity), lore);
            base.buttonNoDebounce(menu, slots[i], ic, player -> openDetail(player, def.id, groupId, tab, 0));
        }
        if (list.isEmpty()) menu.getInventory().setItem(22, BaseScreen.emptyState("chetao", "Nhóm này chưa có công thức"));
        base.buttonNoDebounce(menu, 45, icon(Material.ARROW, "§eQuay lại Tầng 1",
                List.of("§7Quay về danh sách 5 Hải Đảo & Nhóm")), player -> openTier1(player));
        base.buttonNoDebounce(menu, 47, icon(Material.COMPASS, "§6Về Đại Sảnh",
                List.of("§7Mở /tntd")), player -> { player.closeInventory(); player.performCommand("tntd"); });
        base.setCloseAt(menu, CLOSE_SLOT);
        plugin.core().menus().open(p, menu);
    }

    // ===================== TẦNG 3: CÔNG THỨC & CHẾ TẠO =====================

    public void openDetail(Player p, String itemId, String groupId, int tab, int page) {
        CraftCatalog.ItemDef def = CraftCatalog.find(itemId);
        if (def == null) {
            p.sendMessage(TextStyle.legacy("§cKhông tìm thấy vật phẩm chế tạo: " + itemId));
            openItemList(p, groupId == null ? CraftCatalog.GROUP_GENERAL : groupId, tab, page);
            return;
        }
        MenuService.Menu menu = base.create("Xưởng Rèn · Tầng 3 · " + def.name, 54);
        fill(menu);
        menu.getInventory().setItem(4, icon(Material.CRAFTING_TABLE,
                EasternPalette.colored("Công thức: " + def.name, def.rarity),
                List.of("§7Tầng 3/3 — kiểm tra nguyên liệu gộp Túi + Kho",
                        "§7Độ hiếm: " + def.rarityLabel() + " §8· §7Loại: " + def.type)));

        // Xem trước thành phẩm
        List<String> prevLore = new ArrayList<>();
        prevLore.add(def.rarityLabel() + " · " + def.type);
        prevLore.addAll(def.stats);
        prevLore.addAll(def.setBonus);
        prevLore.addAll(def.drops);
        prevLore.add("§e▸ Xem trước thành phẩm (chưa cộng cường hóa)");
        ItemStack preview = CraftItems.makeCrafted(plugin, def, 1);
        menu.getInventory().setItem(PREVIEW_SLOT, preview);

        Map<String, Integer> bag = plugin.craft().bagMap(p);
        Map<String, Integer> wh = plugin.craft().warehouse().all(p.getUniqueId());
        List<CraftMath.MaterialStatus> statuses = CraftMath.statuses(bag, wh, def.materials);
        boolean allEnough = !def.materials.isEmpty() && statuses.stream().allMatch(s -> s.enough);

        for (int i = 0; i < statuses.size() && i < MATERIAL_SLOTS.length; i++) {
            CraftMath.MaterialStatus st = statuses.get(i);
            ItemStack matIcon = CraftItems.makeMaterial(plugin, st.id, Math.max(1, Math.min(64, Math.max(st.have, 1))));
            ItemMeta meta = matIcon.getItemMeta();
            if (meta != null) {
                meta.displayName(TextStyle.legacy(st.color() + CraftItems.displayNameOf(st.id)));
                List<net.kyori.adventure.text.Component> lore = new ArrayList<>();
                lore.add(TextStyle.legacy("§7Cần: §f" + st.need));
                lore.add(TextStyle.legacy(st.line()));
                lore.add(TextStyle.legacy(st.have >= st.need ? "§8Đủ nguyên liệu" : "§eBấm để lấy từ Kho nếu còn"));
                vn.aphongvn.phong.api.TextStyle.setWrappedLore(meta, lore);
                matIcon.setItemMeta(meta);
            }
            final String mid = st.id;
            base.buttonNoDebounce(menu, MATERIAL_SLOTS[i], matIcon, player -> {
                int need = def.materials.getOrDefault(mid, 0);
                int haveNow = CraftMath.total(plugin.craft().countBag(player, mid), plugin.craft().countWarehouse(player.getUniqueId(), mid));
                if (haveNow < need) {
                    int pulled = pullSpecificFromWarehouse(player, mid, need - plugin.craft().countBag(player, mid));
                    plugin.msg(player, pulled > 0 ? "§aĐã lấy " + pulled + " " + CraftItems.displayNameOf(mid) + " từ Kho."
                            : "§eKho không đủ " + CraftItems.displayNameOf(mid) + " để lấy thêm.");
                } else {
                    plugin.msg(player, "§aĐã đủ " + CraftItems.displayNameOf(mid) + " trong túi.");
                }
                openDetail(player, itemId, groupId, tab, page);
            });
        }
        if (statuses.size() > MATERIAL_SLOTS.length) allEnough = false;

        final boolean canCraft = allEnough;
        base.button(menu, CRAFT_SLOT, icon(canCraft ? Material.LIME_CONCRETE : Material.RED_STAINED_GLASS_PANE,
                EasternPalette.colored(canCraft ? "Chế Tạo Ngay" : "Thiếu Nguyên Liệu", canCraft ? EasternPalette.Rarity.UNCOMMON : EasternPalette.Rarity.WARNING),
                List.of(canCraft ? "§a▸ Bấm để chế tạo " + def.name
                                : "§cHãy bổ sung đủ nguyên liệu màu đỏ (Túi + Kho)",
                        "§7Kết quả vào túi hoặc Hộp Thư nếu đầy")),
                player -> {
                    // Kéo tối thiểu phần còn thiếu từ Kho về túi nếu có (chỉ để tiện; CraftService tự gộp Túi + Kho)
                    String res = plugin.craft().craftCatalogItem(player, itemId);
                    plugin.msg(player, res);
                    openDetail(player, itemId, groupId, tab, page);
                });
        int maxCraft = CraftMath.maxCrafts(bag, wh, def.materials);
        base.button(menu, MAX_CRAFT_SLOT, icon(maxCraft > 0 ? Material.EMERALD_BLOCK : Material.GRAY_STAINED_GLASS_PANE,
                EasternPalette.colored("Chế Tạo Tối Đa (" + maxCraft + ")", maxCraft > 0 ? EasternPalette.Rarity.UNCOMMON : EasternPalette.Rarity.COMMON),
                List.of("§7Có thể chế tạo tối đa: §f" + maxCraft + " món", "§e▸ Bấm để chế tạo tối đa ngay")),
                player -> {
                    int done = 0;
                    for (int k = 0; k < Math.min(maxCraft, 16); k++) {
                        String res = plugin.craft().craftCatalogItem(player, itemId);
                        if (!res.startsWith("§a")) break;
                        done++;
                    }
                    plugin.msg(player, done > 0 ? "§aĐã chế tạo tối đa " + done + " " + def.name : "§cKhông đủ nguyên liệu để chế tạo.");
                    openDetail(player, itemId, groupId, tab, page);
                });
        base.buttonNoDebounce(menu, PULL_ALL_SLOT, icon(Material.HOPPER,
                EasternPalette.colored("Lấy Nguyên Liệu Từ Kho", EasternPalette.Rarity.RARE),
                List.of("§7Kéo các nguyên liệu còn thiếu từ Kho vào Túi", "§e▸ Bấm để lấy toàn bộ món còn thiếu")),
                player -> {
                    int pulledTotal = 0;
                    for (CraftMath.MaterialStatus s : statuses) {
                        if (s.warehouse > 0) {
                            pulledTotal += pullSpecificFromWarehouse(player, s.id, Math.min(s.warehouse, s.need));
                        }
                    }
                    plugin.msg(player, pulledTotal > 0 ? "§aĐã lấy " + pulledTotal + " nguyên liệu từ Kho vào Túi."
                            : "§eKho không có thêm nguyên liệu cần thiết.");
                    openDetail(player, itemId, groupId, tab, page);
                });

        base.buttonNoDebounce(menu, BACK_TIER1_SLOT, icon(Material.ARROW, "§eQuay lại Tầng 2",
                List.of("§7Quay về danh sách vật phẩm")), player -> {
            if (CraftCatalog.island(groupId) != null) openItemList(player, groupId, tab, page);
            else openTab(player, tab);
        });
        base.buttonNoDebounce(menu, 47, icon(Material.COMPASS, "§6Về Tầng 1",
                List.of("§7Mở danh sách 5 Hải Đảo & Nhóm")), player -> openTier1(player));
        base.setCloseAt(menu, CLOSE_SLOT);
        plugin.core().menus().open(p, menu);
    }

    // ===================== TAB KHO NGUYÊN LIỆU =====================

    public void openWarehouse(Player p) {
        MenuService.Menu menu = base.create("Xưởng Rèn · Kho Nguyên Liệu", 54);
        fill(menu);
        renderTopTabs(menu, p, TAB_WAREHOUSE);
        var wh = plugin.craft().warehouse().all(p.getUniqueId());
        menu.getInventory().setItem(4, icon(Material.ENDER_CHEST,
                EasternPalette.colored("Kho Nguyên Liệu (SQL)", EasternPalette.Rarity.RARE),
                List.of("§7Tổng đang lưu: §f" + plugin.craft().warehouse().total(p.getUniqueId()) + " nguyên liệu",
                        "§7Bấm vào ô nguyên liệu để lấy 1 stack về Túi",
                        "§8Đồng bộ với Tầng 3 — Đang có: X/Y (Túi + Kho)")));
        int slot = 9;
        for (Map.Entry<String, Integer> e : wh.entrySet()) {
            if (slot >= 45) break;
            final String matId = e.getKey();
            int cnt = e.getValue();
            ItemStack ic = CraftItems.makeMaterial(plugin, matId, Math.max(1, Math.min(64, cnt)));
            ItemMeta meta = ic.getItemMeta();
            if (meta != null) {
                meta.displayName(TextStyle.legacy("§b✦ " + CraftItems.displayNameOf(matId) + " §7×" + cnt));
                List<net.kyori.adventure.text.Component> lore = new ArrayList<>();
                lore.add(TextStyle.legacy("§7Trong kho: §f" + cnt));
                lore.add(TextStyle.legacy("§7Trong túi: §f" + plugin.craft().countBag(p, matId)));
                lore.add(TextStyle.legacy("§e▸ Bấm để lấy 1 stack về túi"));
                vn.aphongvn.phong.api.TextStyle.setWrappedLore(meta, lore);
                ic.setItemMeta(meta);
            }
            base.buttonNoDebounce(menu, slot++, ic, player -> {
                int pulled = pullSpecificFromWarehouse(player, matId, 64);
                plugin.msg(player, pulled > 0 ? "§aĐã lấy " + pulled + " " + CraftItems.displayNameOf(matId) + " từ Kho." : "§eKhông lấy được (túi đầy hoặc kho trống).");
                openWarehouse(player);
            });
        }
        if (wh.isEmpty()) menu.getInventory().setItem(22, BaseScreen.emptyState("kho", "Kho nguyên liệu đang trống"));
        base.buttonNoDebounce(menu, 45, icon(Material.CRAFTING_TABLE, "§6Tầng 1 — Hải Đảo",
                List.of("§7Quay về chọn nhóm & đảo")), player -> openTier1(player));
        base.buttonNoDebounce(menu, 49, icon(Material.ANVIL, "§6Cường Hóa & Tái Chế",
                List.of("§7Nâng cấp +0..+12 và phân rã trang bị")), player -> openEnhance(player));
        base.setCloseAt(menu, CLOSE_SLOT);
        plugin.core().menus().open(p, menu);
    }

    // ===================== TAB CƯỜNG HÓA & TÁI CHẾ =====================

    public void openEnhance(Player p) {
        MenuService.Menu menu = base.create("Xưởng Rèn · Cường Hóa & Tái Chế", 54);
        fill(menu);
        renderTopTabs(menu, p, TAB_ENHANCE);
        ItemStack held = p.getInventory().getItemInMainHand();
        boolean ok = CraftItems.isEnhanceable(plugin, held);
        int level = ok ? CraftItems.enhanceLevel(plugin, held) : 0;
        int fails = ok ? CraftItems.enhanceFails(plugin, held) : 0;
        int pity = ok ? CraftItems.enhancePity(plugin, held) : 0;
        int threshold = EnhancePityLogic.thresholdFor(level);
        boolean hasWard = ok && held.getItemMeta() != null && held.getItemMeta().getPersistentDataContainer()
                .has(new NamespacedKey("tntd", "enh_ward"), PersistentDataType.BYTE);

        menu.getInventory().setItem(4, icon(Material.ANVIL,
                EasternPalette.colored("Cường Hóa +0..+12 & Tái Chế", EasternPalette.Rarity.LEGENDARY),
                List.of("  §fThất bại từ §e+7 §ftụt 1 cấp (trừ khi có Bùa Hộ Khí)",
                        "  §fBấm ô Cường Hóa để nâng cấp vũ khí cờ cầm tay")));
        menu.getInventory().setItem(11, held == null || held.getType().isAir() ? pane(Material.GRAY_STAINED_GLASS_PANE) : held.clone());
        double chance = ok ? EnhancePityLogic.effectiveChance(level, fails, pity) : 0.0;
        base.buttonNoDebounce(menu, WARD_TOGGLE_SLOT, icon(hasWard ? Material.TOTEM_OF_UNDYING : Material.GRAY_DYE,
                (hasWard ? "§a" : "§8") + "Bùa Hộ Khí (tntd:enh_ward)",
                List.of(hasWard ? "§aĐANG BẬT: thất bại từ +7 không tụt cấp" : "§7Chưa gắn bùa — thất bại từ +7 tụt 1 cấp")), player -> {
            plugin.msg(player, hasWard ? "§aBùa Hộ Khí đang bật trên vũ khí này." : "§eHãy gắn Bùa Hộ Khí (PDC tntd:enh_ward) vào vũ khí để bảo vệ cấp.");
            openEnhance(player);
        });
        double curBonus = EnhanceMath.weaponBonusPercent(level);
        double nextBonus = EnhanceMath.weaponBonusPercent(Math.min(12, level + 1));
        String pityBar = vn.aphongvn.phong.api.LoreComposer.progressBar(pity, Math.max(1, threshold), 10, "§e", "§8");
        base.buttonNoDebounce(menu, 22, icon(Material.GOLD_INGOT, "§6✦ " + TextStyle.smallCapsVi("So Sánh Trước → Sau"),
                List.of(
                        vn.aphongvn.phong.api.LoreComposer.divider("§8", 34),
                        "  §f" + TextStyle.smallCapsVi("Cấp độ") + ": §e+" + level + " §f→ §a+" + Math.min(12, level + 1),
                        "  §f" + TextStyle.smallCapsVi("Sát thương") + ": §e+" + String.format(Locale.ROOT, "%.0f%%", curBonus)
                                + " §f→ §a+" + String.format(Locale.ROOT, "%.0f%%", nextBonus)
                                + (level < 12 ? " §a(+" + String.format(Locale.ROOT, "%.0f%%", nextBonus - curBonus) + ")" : ""),
                        "  §f" + TextStyle.smallCapsVi("Bảo hiểm") + ": " + pityBar + " §e" + pity + "§f/§e" + threshold,
                        vn.aphongvn.phong.api.LoreComposer.divider("§8", 34),
                        level >= 7 && !hasWard
                                ? "  §c⚠ Thất bại tụt về +" + (level - 1) + " (cần Bùa Hộ Khí)"
                                : "  §a✔ An toàn — không tụt cấp khi thất bại"
                )), player -> openEnhance(player));

        base.button(menu, ENHANCE_ACTION_SLOT, icon(Material.ANVIL, EasternPalette.colored("Cường Hóa Vũ Khí Cờ", EasternPalette.Rarity.LEGENDARY),
                List.of(
                        vn.aphongvn.phong.api.LoreComposer.typeTag("Cường Hóa", "#FACC15"),
                        vn.aphongvn.phong.api.LoreComposer.divider("§8", 34),
                        "  §f" + TextStyle.smallCapsVi("Cấp") + ": §e+" + level + " §f→ §a+" + Math.min(12, level + 1) + " §8(Tối đa +12)",
                        "  §f" + TextStyle.smallCapsVi("Chi phí") + ": §e" + EnhanceMath.cost(level) + " Linh Thạch",
                        "  §f" + TextStyle.smallCapsVi("Tỉ lệ") + ": §b" + String.format(Locale.ROOT, "%.0f%%", chance),
                        "  §f" + TextStyle.smallCapsVi("Bảo hiểm") + ": " + pityBar + " §e" + pity + "§f/§e" + threshold,
                        vn.aphongvn.phong.api.LoreComposer.divider("§8", 34),
                        ok ? (EnhancePityLogic.needsConfirm(level)
                                ? vn.aphongvn.phong.api.LoreComposer.hint("Bấm để cường hóa", "Cần xác nhận rủi ro")
                                : vn.aphongvn.phong.api.LoreComposer.hint("Bấm để cường hóa", "Tăng cấp ngay"))
                           : "  §cHãy cầm vũ khí cờ trên tay chính")), player -> {
            if (!CraftItems.isEnhanceable(plugin, player.getInventory().getItemInMainHand())) {
                plugin.msg(player, "§cHãy cầm vũ khí PhongCraft hợp lệ.");
                return;
            }
            int lv = CraftItems.enhanceLevel(plugin, player.getInventory().getItemInMainHand());
            if (EnhancePityLogic.needsConfirm(lv)) {
                player.closeInventory();
                MenuService.Menu modal = base.create("Xác nhận cường hóa", 54);
                ConfirmModalScreen.open(base, modal, player,
                        "Xác nhận cường hóa +" + lv,
                        "§cRủi ro cao: thất bại từ +7 tụt 1 cấp (trừ khi có Bùa Hộ Khí).",
                        ConfirmModalScreen.Risk.HIGH, () -> {
                            String res = plugin.craft().enhance(player);
                            plugin.msg(player, res);
                            openEnhance(player);
                        });
            } else {
                String res = plugin.craft().enhance(player);
                plugin.msg(player, res);
                openEnhance(player);
            }
        });

        base.button(menu, SALVAGE_SLOT, icon(Material.GRINDSTONE, EasternPalette.colored("Tái Chế Trang Bị", EasternPalette.Rarity.WARNING),
                List.of("§7Phân rã trang bị PhongCraft đang cầm", "§7Hoàn lại 1/3 nguyên liệu vào Kho", "§e▸ Bấm để tái chế")),
                player -> {
                    plugin.msg(player, plugin.craft().salvageHeld(player));
                    openEnhance(player);
                });
        base.buttonNoDebounce(menu, 45, icon(Material.CRAFTING_TABLE, "§6Quay lại Tầng 1",
                List.of("§7Chọn nhóm & 5 Hải Đảo")), player -> openTier1(player));
        base.setCloseAt(menu, CLOSE_SLOT);
        plugin.core().menus().open(p, menu);
    }

    // ===================== TIỆN ÍCH KHO =====================

    public int pullSpecificFromWarehouse(Player p, String matId, int amount) {
        if (matId == null || amount <= 0) return 0;
        Map<String, Integer> wh = plugin.craft().warehouse().all(p.getUniqueId());
        int have = wh.getOrDefault(matId, 0);
        if (have <= 0) return 0;
        int give = Math.min(Math.min(64, amount), have);
        ItemStack stack = CraftItems.makeMaterial(plugin, matId, give);
        var left = p.getInventory().addItem(stack);
        int leftover = 0;
        for (ItemStack rest : left.values()) leftover += rest.getAmount();
        int actually = give - leftover;
        if (actually > 0) {
            plugin.craft().warehouse().remove(p.getUniqueId(), matId, actually);
        }
        return actually;
    }

    private void renderTopTabs(MenuService.Menu menu, Player p, int activeTab) {
        for (int i = 0; i < TAB_COUNT; i++) {
            final int tt = i;
            boolean active = i == activeTab;
            base.buttonNoDebounce(menu, TAB_SLOTS[i],
                    icon(active ? Material.LIME_STAINED_GLASS_PANE : Material.BLACK_STAINED_GLASS_PANE,
                            (active ? "§a▸ " : "§8") + tabName(i),
                            List.of(active ? "§7Đang mở" : "§7Bấm để chuyển tab")),
                    player -> openTab(player, tt));
        }
    }

    private void fill(MenuService.Menu menu) {
        // Giữ khoảng trống — không phủ kính kín khung.
    }

    private static ItemStack pane(Material m) {
        return icon(m, " ", List.of());
    }

    private static ItemStack icon(Material m, String name, List<String> loreLines) {
        ItemStack it = new ItemStack(m);
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            meta.displayName(TextStyle.legacy(name));
            List<net.kyori.adventure.text.Component> lore = new ArrayList<>();
            for (String s : loreLines) lore.add(TextStyle.legacy(s));
            vn.aphongvn.phong.api.TextStyle.setWrappedLore(meta, lore);
            it.setItemMeta(meta);
        }
        return it;
    }

    private static ItemStack icon(Material m, net.kyori.adventure.text.Component name, List<String> loreLines) {
        ItemStack it = new ItemStack(m);
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            meta.displayName(TextStyle.plainStyle(name));
            List<net.kyori.adventure.text.Component> lore = new ArrayList<>();
            for (String s : loreLines) lore.add(TextStyle.legacy(s));
            vn.aphongvn.phong.api.TextStyle.setWrappedLore(meta, lore);
            it.setItemMeta(meta);
        }
        return it;
    }
}
