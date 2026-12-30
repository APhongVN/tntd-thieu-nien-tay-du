package vn.aphongvn.phong.core.gui;

import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import vn.aphongvn.phong.api.ItemModelUtil;
import vn.aphongvn.phong.api.LoreComposer;
import vn.aphongvn.phong.api.MenuService;
import vn.aphongvn.phong.api.ScreenLayout;
import vn.aphongvn.phong.api.TextStyle;
import vn.aphongvn.phong.core.EnchantLoreListener;
import vn.aphongvn.phong.core.PhongCore;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * EnchantGuideGui (/enchants) — Thư viện sách phù chú Tây Du 54 ô (21 sách/trang).
 * Đọc trực tiếp YAML SuperEnchants, giữ nguyên màu MiniMessage + hex, phân bậc theo rarity,
 * icon sách nhiều màu qua resource pack (se_book_*), có bộ lọc bậc và mở bàn phù chú (/segui).
 */
public final class EnchantGuideGui {

    public static final int SIZE = 54;
    public static final int HEADER_SLOT = 4;
    public static final int[] ITEM_SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34
    };
    public static final int PER_PAGE = ITEM_SLOTS.length;
    public static final int BACK_SLOT = ScreenLayout.SLOT_LOBBY;
    public static final int FILTER_SLOT = ScreenLayout.SLOT_CENTER;
    public static final int EQUIP_FILTER_SLOT = 47;
    public static final int PREV_SLOT = ScreenLayout.SLOT_PREV;
    public static final int NEXT_SLOT = ScreenLayout.SLOT_NEXT;
    public static final int OPEN_SEGUI_SLOT = ScreenLayout.SLOT_ACTION;
    public static final int OPEN_CE_SLOT = 51;
    public static final int CLOSE_SLOT = ScreenLayout.SLOT_CLOSE;

    private final PhongCore plugin;
    private final BaseScreen base;

    public EnchantGuideGui(PhongCore plugin) {
        this.plugin = plugin;
        this.base = new BaseScreen(plugin.menus());
    }

    public static final class EnchantInfo {
        public final String id;
        public final String nameLegacy;
        public final String namePlain;
        public final List<String> description;
        public final int maxLevel;
        public final List<String> items;
        public final String trigger;
        public final double chancePct;
        public final EnchantLoreListener.Tier tier;
        public final String bookModel;

        EnchantInfo(String id, String nameLegacy, String namePlain, List<String> description,
                    int maxLevel, List<String> items, String trigger, double chancePct,
                    EnchantLoreListener.Tier tier, String bookModel) {
            this.id = id;
            this.nameLegacy = nameLegacy;
            this.namePlain = namePlain;
            this.description = description;
            this.maxLevel = maxLevel;
            this.items = items;
            this.trigger = trigger;
            this.chancePct = chancePct;
            this.tier = tier;
            this.bookModel = bookModel;
        }
    }

    public static List<EnchantInfo> loadEnabled(File enchantsDir) {
        List<EnchantInfo> out = new ArrayList<>();
        File[] files = enchantsDir == null ? null : enchantsDir.listFiles((d, n) -> n.endsWith(".yml"));
        if (files == null) return out;
        Arrays.sort(files, Comparator.comparing(File::getName));
        for (File f : files) {
            try {
                YamlConfiguration y = YamlConfiguration.loadConfiguration(f);
                if (y.getBoolean("disabled", false)) continue;
                String id = f.getName().substring(0, f.getName().length() - 4);
                String nameLegacy = EnchantLoreListener.miniToLegacy(y.getString("display_name", id));
                String namePlain = LoreComposer.stripColors(nameLegacy).trim();
                List<String> desc = new ArrayList<>();
                for (String line : y.getStringList("description")) {
                    String parsed = EnchantLoreListener.miniToLegacy(line).trim();
                    if (!parsed.isEmpty()) desc.add(parsed);
                }
                int maxLevel = Math.max(1, y.getInt("max_level", 1));
                List<String> items = new ArrayList<>(y.getStringList("applicable_items"));
                String trigger = y.getString("trigger", "PASSIVE");
                double chanceBase = y.getDouble("chance.base", -1.0);
                double chancePct = chanceBase >= 0.0 ? (chanceBase <= 1.0 ? chanceBase * 100.0 : chanceBase) : -1.0;
                int weight = y.getInt("enchanting_table.weight", 5);
                int minCost = y.getInt("enchanting_table.min_cost", 10);
                EnchantLoreListener.Tier tier = EnchantLoreListener.resolveTier(weight, minCost);
                String bookModel = EnchantLoreListener.resolveBookModel(id, tier, trigger);
                out.add(new EnchantInfo(id, nameLegacy, namePlain, desc, maxLevel, items, trigger, chancePct, tier, bookModel));
            } catch (Throwable ignored) { }
        }
        out.sort((a, b) -> {
            int cmp = Integer.compare(b.tier.rank, a.tier.rank);
            if (cmp != 0) return cmp;
            return a.namePlain.compareToIgnoreCase(b.namePlain);
        });
        return out;
    }

    /** Chuyển thẻ MiniMessage sang mã màu legacy sạch (không làm mất màu như bản cũ). */
    public static String clean(String s) {
        return EnchantLoreListener.miniToLegacy(s).trim();
    }

    public static String translateTrigger(String trigger) {
        if (trigger == null) return "Bị động";
        return switch (trigger.toUpperCase(Locale.ROOT)) {
            case "ATTACK_ENTITY" -> "Khi Tấn Công";
            case "TAKE_DAMAGE" -> "Khi Bị Đánh";
            case "KILL_ENTITY" -> "Khi Hạ Gục";
            case "RIGHT_CLICK" -> "Chuột Phải";
            case "BLOCK_BREAK" -> "Khi Đào Khối";
            case "PROJECTILE_HIT" -> "Tên Trúng Đích";
            case "BOW_SHOOT" -> "Khi Bắn Cung";
            case "FISHING", "FISH_BITE" -> "Khi Câu Cá";
            case "SHIELD_BLOCK" -> "Khi Đỡ Khiên";
            case "SNEAK", "SNEAK_HOLD" -> "Khi Ngồi Lén";
            case "SPRINT" -> "Khi Chạy Nhanh";
            case "CONSUME" -> "Khi Ăn Uống";
            case "DEATH" -> "Khi Tử Trận";
            default -> "Bị Động";
        };
    }

    public static String translateItemGroup(String group) {
        if (group == null) return "";
        return switch (group.toUpperCase(Locale.ROOT)) {
            case "SWORDS" -> "Kiếm";
            case "AXES" -> "Rìu";
            case "PICKAXES" -> "Cuốc";
            case "SHOVELS" -> "Xẻng";
            case "HOES" -> "Cuốc đất";
            case "BOWS" -> "Cung";
            case "CROSSBOWS" -> "Nỏ";
            case "TRIDENT" -> "Đinh ba";
            case "MACE" -> "Chùy";
            case "SHIELD" -> "Khiên";
            case "ARMOR" -> "Giáp";
            case "HELMETS" -> "Mũ";
            case "CHESTPLATES" -> "Áo giáp";
            case "LEGGINGS" -> "Quần giáp";
            case "BOOTS" -> "Ủng";
            case "TOOLS" -> "Công cụ";
            case "FISHING_RODS" -> "Cần câu";
            case "ELYTRA" -> "Cánh";
            default -> group;
        };
    }

    public enum EquipFilter {
        ALL("Tất cả"), WEAPON("Vũ khí"), BOW("Cung/Đinh ba"), ARMOR("Giáp/Khiên"), TOOL("Công cụ");
        public final String label;
        EquipFilter(String label) { this.label = label; }
        public boolean matches(List<String> items) {
            if (this == ALL) return true;
            if (items == null || items.isEmpty()) return false;
            for (String g : items) {
                String u = g.toUpperCase(Locale.ROOT);
                switch (this) {
                    case WEAPON -> { if (u.contains("SWORD") || u.contains("AXE") || u.contains("MACE")) return true; }
                    case BOW -> { if (u.contains("BOW") || u.contains("TRIDENT") || u.contains("CROSSBOW")) return true; }
                    case ARMOR -> { if (u.contains("ARMOR") || u.contains("HELMET") || u.contains("CHEST") || u.contains("LEG") || u.contains("BOOT") || u.contains("SHIELD") || u.contains("ELYTRA")) return true; }
                    case TOOL -> { if (u.contains("TOOL") || u.contains("PICKAXE") || u.contains("SHOVEL") || u.contains("HOE") || u.contains("FISHING")) return true; }
                    default -> { return true; }
                }
            }
            return false;
        }
        public EquipFilter next() {
            EquipFilter[] vals = values();
            return vals[(ordinal() + 1) % vals.length];
        }
    }

    public void open(Player p) {
        open(p, 0, null, EquipFilter.ALL);
    }

    public void open(Player p, int page) {
        open(p, page, null, EquipFilter.ALL);
    }

    public void open(Player p, int page, EnchantLoreListener.Tier filter) {
        open(p, page, filter, EquipFilter.ALL);
    }

    public void open(Player p, int page, EnchantLoreListener.Tier filter, EquipFilter equipFilter) {
        EquipFilter ef = equipFilter == null ? EquipFilter.ALL : equipFilter;
        File dir = new File(plugin.getDataFolder().getParentFile(), "SuperEnchants/enchants");
        List<EnchantInfo> allEnabled = loadEnabled(dir);
        List<EnchantInfo> filtered = new ArrayList<>();
        int cMythic = 0, cEpic = 0, cRare = 0, cUnc = 0;
        for (EnchantInfo e : allEnabled) {
            switch (e.tier) {
                case MYTHIC -> cMythic++;
                case EPIC -> cEpic++;
                case RARE -> cRare++;
                case UNCOMMON -> cUnc++;
            }
            if ((filter == null || e.tier == filter) && ef.matches(e.items)) filtered.add(e);
        }

        int pages = Math.max(1, (filtered.size() + PER_PAGE - 1) / PER_PAGE);
        int safePage = Math.max(0, Math.min(pages - 1, page));
        String titleSuffix = (filter == null ? "Tất cả" : filter.label) + (ef == EquipFilter.ALL ? "" : " · " + ef.label);
        MenuService.Menu menu = base.create("Phù Chú · " + titleSuffix + " (" + (safePage + 1) + "/" + pages + ")", SIZE, true);

        List<String> headerLore = List.of(
                LoreComposer.typeTag("THƯ VIỆN PHÙ CHÚ", "#C084FC") + " §8· §e" + allEnabled.size() + " §7bộ đang mở",
                LoreComposer.section("Phân Bậc", "§8", "§6", 28),
                LoreComposer.indent("§6❖ Thần Phẩm: §f" + cMythic + "   §d★ Bảo Phẩm: §f" + cEpic, 1),
                LoreComposer.indent("§b▲ Linh Phẩm: §f" + cRare + "   §a◆ Lương Phẩm: §f" + cUnc, 1),
                LoreComposer.divider("§8", 26),
                LoreComposer.hint("Bấm Sách", "Mở Bàn Phù Chú (/segui)"),
                LoreComposer.hint("Nút Lọc", "Đổi bậc hiển thị")
        );
        ItemStack header = iconBold(Material.ENCHANTED_BOOK, "§6✦ Thư Viện Phù Chú Tây Du ✦", headerLore, true);
        ItemModelUtil.apply(header, "se_book_mythic");
        menu.getInventory().setItem(HEADER_SLOT, header);

        int start = safePage * PER_PAGE;
        for (int i = 0; i < PER_PAGE && start + i < filtered.size(); i++) {
            EnchantInfo e = filtered.get(start + i);
            List<String> viItems = new ArrayList<>();
            for (String it : e.items) viItems.add(translateItemGroup(it));
            String trigLabel = translateTrigger(e.trigger) + (e.chancePct >= 0.0
                    ? String.format(Locale.ROOT, " §8(§e%.0f%%§8)", e.chancePct) : "");
            List<String> lore = LoreComposer.enchantBookBlock(
                    e.tier.legacy,
                    e.tier.icon + " " + e.tier.label,
                    EnchantLoreListener.toRoman(e.maxLevel),
                    e.maxLevel,
                    trigLabel,
                    String.join(", ", viItems),
                    e.description,
                    LoreComposer.hint("Bấm để mở", "Bàn Phù Chú (/segui)")
            );

            String bookTitle = EnchantLoreListener.styleBookName(e.tier, e.nameLegacy);
            boolean vipBold = e.tier == EnchantLoreListener.Tier.MYTHIC || e.tier == EnchantLoreListener.Tier.EPIC;
            ItemStack book = iconBold(Material.ENCHANTED_BOOK, bookTitle, lore, vipBold);
            ItemModelUtil.apply(book, e.bookModel);
            final EnchantInfo chosen = e;
            base.buttonNoDebounce(menu, ITEM_SLOTS[i], book, player -> {
                plugin.msg(player, chosen.tier.legacy + chosen.tier.icon + " " + chosen.nameLegacy
                        + " §8(Cấp " + chosen.maxLevel + " · " + translateTrigger(chosen.trigger) + ") §7— "
                        + (chosen.description.isEmpty() ? "Phù chú Tây Du" : chosen.description.get(0)));
                player.closeInventory();
                player.performCommand("segui");
            });
        }
        if (filtered.isEmpty()) {
            menu.getInventory().setItem(22, BaseScreen.emptyState("phuchu", "Không có phù chú nào thuộc bậc này"));
        }

        // Bộ lọc bậc xoay vòng ở ô 49 + lọc loại trang bị ở ô 47
        EnchantLoreListener.Tier nextFilter = nextFilter(filter);
        String filterLabel = filter == null ? "§fTất Cả" : filter.legacy + filter.icon + " " + filter.label;
        String nextLabel = nextFilter == null ? "Tất Cả" : nextFilter.label;
        base.buttonNoDebounce(menu, FILTER_SLOT, icon(Material.HOPPER, "§6Lọc Bậc: " + filterLabel,
                List.of("§7Đang xem: §e" + filtered.size() + " §7phù chú",
                        LoreComposer.hint("Bấm để chuyển", nextLabel))),
                player -> open(player, 0, nextFilter, ef));

        EquipFilter nextEq = ef.next();
        base.buttonNoDebounce(menu, EQUIP_FILTER_SLOT, icon(Material.ANVIL, "§bLoại Đồ: §f" + ef.label,
                List.of("§7Lọc phù chú theo nhóm trang bị",
                        LoreComposer.hint("Bấm để chuyển", nextEq.label))),
                player -> open(player, 0, filter, nextEq));

        if (safePage > 0) {
            base.buttonNoDebounce(menu, PREV_SLOT, icon(Material.ARROW, "§e◂ Trang trước",
                    List.of("§7Về trang §e" + safePage + "§7/§e" + pages)), player -> open(player, safePage - 1, filter, ef));
        }
        if (safePage + 1 < pages) {
            base.buttonNoDebounce(menu, NEXT_SLOT, icon(Material.ARROW, "§eTrang sau ▸",
                    List.of("§7Sang trang §e" + (safePage + 2) + "§7/§e" + pages)), player -> open(player, safePage + 1, filter, ef));
        }
        base.buttonNoDebounce(menu, OPEN_SEGUI_SLOT, icon(Material.ENCHANTING_TABLE, "§aMở Bàn Phù Chú",
                List.of("§fÉp sách phù chú vào trang bị đang cầm",
                        LoreComposer.hint("Bấm để mở", "/segui"))), player -> {
            player.closeInventory();
            player.performCommand("segui");
        });
        base.buttonNoDebounce(menu, OPEN_CE_SLOT, iconBold(Material.NETHER_STAR, "§d❖ Bàn Phù Chú /ce ❖",
                List.of("§fMở CrazyEnchanter (105 phù chú + VeinMiner)",
                        "§fGộp sách tại Lò Rèn hoặc Tái Chế",
                        LoreComposer.hint("Bấm để mở", "/ce")), true), player -> {
            player.closeInventory();
            player.performCommand("ce");
        });
        base.buttonNoDebounce(menu, BACK_SLOT, icon(Material.COMPASS, "§6Về Đại Sảnh",
                List.of("§7Quay lại menu chính /tntd")), player -> {
            player.closeInventory();
            player.performCommand("tntd");
        });
        base.setCloseAt(menu, CLOSE_SLOT);
        plugin.menus().open(p, menu);
    }

    private static EnchantLoreListener.Tier nextFilter(EnchantLoreListener.Tier cur) {
        if (cur == null) return EnchantLoreListener.Tier.MYTHIC;
        return switch (cur) {
            case MYTHIC -> EnchantLoreListener.Tier.EPIC;
            case EPIC -> EnchantLoreListener.Tier.RARE;
            case RARE -> EnchantLoreListener.Tier.UNCOMMON;
            case UNCOMMON -> null;
        };
    }

    private static ItemStack icon(Material mat, String name, List<String> loreLines) {
        return iconBold(mat, name, loreLines, false);
    }

    private static ItemStack iconBold(Material mat, String name, List<String> loreLines, boolean allowBold) {
        ItemStack it = new ItemStack(mat);
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            meta.displayName(allowBold ? TextStyle.legacyAllowBold(name) : TextStyle.legacy(name));
            LoreComposer.apply(meta, loreLines);
            it.setItemMeta(meta);
        }
        return it;
    }
}
