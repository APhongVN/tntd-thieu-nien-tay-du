package vn.tntd.craft;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import vn.aphongvn.phong.api.EasternPalette;
import vn.aphongvn.phong.api.ItemModelUtil;
import vn.aphongvn.phong.api.LoreComposer;
import vn.aphongvn.phong.api.PluginItemPolicy;
import vn.aphongvn.phong.api.TextStyle;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Định danh vật phẩm bằng PDC id + item uuid (không bao giờ dựa trên tên hiển thị).
 * Hỗ trợ 27 nguyên liệu cũ + 33 nguyên liệu Bí Cảnh/Sự Kiện (Gate B, 22_ISLANDS_CRAFTING_ECONOMY_CATALOG).
 */
public final class CraftItems {

    private CraftItems() {}

    /** 27 nguyên liệu đúng tên (khóa PDC không dấu) — giữ nguyên mã cũ để tương thích world/nhiệm vụ. */
    public static final String[][] MATERIALS = {
            // Hoa Quả Sơn
            {"DaoTien", "Đào Tiên"}, {"LinhMoc", "Linh Mộc"}, {"HauMao", "Hầu Mao"},
            {"ThachNhu", "Thạch Nhũ"}, {"LinhTuyen", "Linh Tuyền"},
            // Long Cung
            {"LongLan", "Long Lân"}, {"TranChau", "Trân Châu"}, {"SanHoHuyet", "San Hô Huyết"},
            {"HaiTamThiet", "Hải Tâm Thiết"}, {"GiaoTieu", "Giao Tiêu"},
            // Địa Phủ
            {"MinhThiet", "Minh Thiết"}, {"HonHoa", "Hồn Hỏa"}, {"BiNganHoa", "Bỉ Ngạn Hoa"},
            {"UMinhThach", "U Minh Thạch"}, {"VongXuyenThuy", "Vong Xuyên Thủy"},
            // Thiên Đình
            {"TinhThanSa", "Tinh Thần Sa"}, {"VanCam", "Vân Cẩm"}, {"LoiTinh", "Lôi Tinh"},
            {"TienNgoc", "Tiên Ngọc"}, {"CuuThienThiet", "Cửu Thiên Thiết"},
            // Tây Thiên
            {"BoDeTu", "Bồ Đề Tử"}, {"KimLienTu", "Kim Liên Tử"}, {"XaLoi", "Xá Lợi"},
            {"PhanDiep", "Phạn Diệp"}, {"PhatQuangSa", "Phật Quang Sa"},
            // Boss
            {"YeuDan", "Yêu Đan"}, {"ChanKinhTanPhien", "Chân Kinh Tàn Phiến"}
    };

    /** Nguyên liệu đặc thù 5 Hải Đảo & Sự Kiện bổ sung Gate B (hiển thị trong Kho và công thức 22_ §2.3–2.8). */
    public static final String[][] ISLAND_MATERIALS = {
            // Ngũ Hành Sơn
            {"YeuDanDat", "Yêu Đan Đất"}, {"LongLuaHoaSon", "Lông Lửa Hoa Sơn"}, {"DaNguHanh", "Đá Ngũ Hành"},
            // Đông Hải Long Cung
            {"VayLongNgu", "Vảy Long Ngư"}, {"TranChauDen", "Trân Châu Đen"}, {"SanHoNgoc", "San Hô Ngọc"},
            {"LongCan", "Long Cân"},
            // Hỏa Diệm Sơn
            {"HoaHonThach", "Hỏa Hồn Thạch"}, {"SatNungDo", "Sắt Nung Đỏ"}, {"TroPhuongHoang", "Tro Phượng Hoàng"},
            {"MaHoaLoi", "Ma Hỏa Lõi"},
            // Hàn Băng Cốc
            {"HanBangTinhThe", "Hàn Băng Tinh Thể"}, {"LongTuyetLang", "Lông Tuyết Lang"},
            {"NguyetThach", "Nguyệt Thạch"}, {"BangTamHach", "Băng Tâm Hạch"},
            // U Minh Địa Phủ
            {"AmHonTinh", "Âm Hồn Tinh"}, {"XuongUMinh", "Xương U Minh"},
            {"HuyetNgocDiaPhu", "Huyết Ngọc Địa Phủ"}, {"DiemLaAn", "Diêm La Ấn"},
            // Sự kiện
            {"HoaMaiVang", "Hoa Mai Vàng"}, {"PhaoTet", "Pháo Tết"},
            {"BotNep", "Bột Nếp"}, {"HatSen", "Hạt Sen"}, {"LongDoTrung", "Lòng Đỏ Trứng"},
            {"NgocTraiNuoc", "Ngọc Trai Nước"}, {"DongCoManh", "Đồng Cổ Mảnh"},
            {"BiNgoRong", "Bí Ngô Rỗng"}, {"NenMa", "Nến Ma"}
    };

    public static final String KEY_ID = "phong_item_id";
    public static final String KEY_UUID = "phong_item_uuid";
    public static final String KEY_ENHANCE = "phong_enhance_level";
    public static final String KEY_FAILS = "phong_enhance_fails";
    public static final String KEY_PITY = "tntd:enh_pity";

    public static String displayNameOf(String id) {
        if (id == null) return "";
        if (id.startsWith("VN:")) return prettyVanilla(id.substring(3));
        CraftCatalog.ItemDef cdef = CraftCatalog.find(id);
        if (cdef != null) return cdef.name;
        for (String[] m : MATERIALS) if (m[0].equals(id)) return m[1];
        for (String[] m : ISLAND_MATERIALS) if (m[0].equals(id)) return m[1];
        return id;
    }

    public static boolean isMaterialId(String id) {
        if (id == null) return false;
        if (id.startsWith("VN:")) {
            try { Material.valueOf(id.substring(3).toUpperCase(Locale.ROOT)); return true; }
            catch (Throwable ignored) { return false; }
        }
        for (String[] m : MATERIALS) if (m[0].equals(id)) return true;
        for (String[] m : ISLAND_MATERIALS) if (m[0].equals(id)) return true;
        return false;
    }

    /** Tên hiển thị đẹp cho vật liệu vanilla (VN:OAK_PLANKS → Gỗ Sồi). */
    public static String prettyVanilla(String matName) {
        if (matName == null || matName.isBlank()) return "";
        String n = matName.toUpperCase(Locale.ROOT);
        if (n.equals("OAK_PLANKS")) return "Gỗ Sồi";
        if (n.equals("WHITE_WOOL")) return "Vải Thô";
        if (n.equals("BRICK")) return "Quặng Đồng";
        if (n.equals("LEATHER")) return "Da Bò";
        if (n.equals("STRING")) return "Sợi Dây";
        if (n.equals("GLASS_BOTTLE")) return "Bình Thủy Tinh";
        if (n.equals("WHEAT")) return "Dược Thảo";
        if (n.equals("PAPER")) return "Giấy";
        if (n.equals("INK_SAC")) return "Mực";
        if (n.equals("QUARTZ")) return "Linh Thạch Nhỏ";
        if (n.equals("GLOWSTONE_DUST")) return "Bột Lân Tinh";
        if (n.equals("IRON_NUGGET")) return "Đinh Sắt";
        if (n.equals("RED_MUSHROOM")) return "Linh Chi";
        String low = n.toLowerCase(Locale.ROOT).replace('_', ' ');
        if (low.isEmpty()) return low;
        return Character.toUpperCase(low.charAt(0)) + low.substring(1);
    }

    public static Material vanillaMaterial(String matName) {
        try { return Material.valueOf(matName.toUpperCase(Locale.ROOT)); }
        catch (Throwable ignored) { return Material.PAPER; }
    }

    public static ItemStack makeMaterial(Plugin plugin, String id, int amount) {
        if (id != null && id.startsWith("VN:")) {
            Material vm = vanillaMaterial(id.substring(3));
            return new ItemStack(vm, Math.max(1, Math.min(64, amount)));
        }
        Material mat = pickMaterial(id);
        ItemStack it = new ItemStack(mat, Math.max(1, Math.min(64, amount)));
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            meta.getPersistentDataContainer().set(new NamespacedKey(plugin, KEY_ID), PersistentDataType.STRING, id);
            // ISSUE-017: không gắn phong_item_uuid ngẫu nhiên cho nguyên liệu tiêu hao thường (để stack được)
            meta.displayName(TextStyle.plainStyle(TextStyle.legacy("§6✦ §f" + displayNameOf(id))));
            List<String> lore = new ArrayList<>();
            lore.add(vn.aphongvn.phong.api.LoreComposer.typeTag("Nguyên Liệu", "#38BDF8") + " §8· §fPhẩm vật Tây Du");
            lore.add("  §fDùng để chế tạo và cường hóa trang bị tại §e/chetao§f.");
            vn.aphongvn.phong.api.LoreComposer.apply(meta, lore);
            it.setItemMeta(meta);
        }
        ItemModelUtil.apply(it, ItemModelUtil.materialModel(id));
        return it;
    }

    /** Tạo thành phẩm trang bị/đan dược từ CraftCatalog — lore chuẩn mẫu thư mục 12 (4 ô ngọc mặc định). */
    public static ItemStack makeCrafted(Plugin plugin, CraftCatalog.ItemDef def, int amount) {
        boolean isWeapon = def.type != null && def.type.toLowerCase(Locale.ROOT).contains("vũ khí");
        Material mat = isWeapon ? Material.GOLDEN_SWORD : (def.icon == null ? pickMaterial(def.id) : def.icon);
        ItemStack it = new ItemStack(mat, Math.max(1, Math.min(64, amount)));
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            meta.getPersistentDataContainer().set(new NamespacedKey(plugin, KEY_ID), PersistentDataType.STRING, def.id);
            meta.getPersistentDataContainer().set(new NamespacedKey(plugin, KEY_UUID), PersistentDataType.STRING,
                    UUID.randomUUID().toString());
            meta.getPersistentDataContainer().set(new NamespacedKey(plugin, KEY_ENHANCE), PersistentDataType.INTEGER, 0);
            meta.getPersistentDataContainer().set(new NamespacedKey(plugin, KEY_FAILS), PersistentDataType.INTEGER, 0);
            boolean highTier = def.rarity == EasternPalette.Rarity.LEGENDARY || def.rarity == EasternPalette.Rarity.MYTHIC;
            String rarHex = def.hex();
            if (isWeapon) {
                String grad = TextStyle.gradientHex("✦ " + def.name + " ✦", rarHex, "#FDE68A", true);
                meta.displayName(highTier ? TextStyle.legacyAllowBold("§k|§r " + grad + " §k|§r") : TextStyle.legacyAllowBold(grad));
            } else if (highTier) {
                meta.displayName(TextStyle.legacyAllowBold("§6§k|§r " + TextStyle.hexTag(rarHex) + "§l" + def.rarity.icon() + " " + def.name + " §6§k|"));
            } else {
                meta.displayName(TextStyle.text(def.rarity.icon() + " " + def.name, def.rarity.rgb()));
            }
            List<String> lore = new ArrayList<>();
            lore.add(LoreComposer.ornateSection(isWeapon ? def.name : typeTag(def.type), "§6", TextStyle.hexTag(rarHex), 32));
            lore.add("§7" + (def.extraLine.isBlank() ? "Bảo vật rèn tại Xưởng Tây Du mang linh khí ngũ cõi." : def.extraLine));
            lore.add("");
            lore.add(LoreComposer.section(TextStyle.smallCapsVi("Chỉ Số"), TextStyle.hexTag(TextStyle.P49_DIVIDER), TextStyle.hexTag(TextStyle.P49_SECTION), 30));
            if (!def.stats.isEmpty()) {
                for (String s : def.stats) lore.add(TextStyle.hexTag(TextStyle.P49_STAT) + "▸ " + LoreComposer.highlightNumbers(s, TextStyle.hexTag(TextStyle.P49_TITLE)));
            }
            lore.add(TextStyle.hexTag(TextStyle.P49_STAT) + "▸ " + TextStyle.smallCapsVi("Công Kích PvE") + ": " + TextStyle.hexTag(TextStyle.P49_DESC) + "+" + (isWeapon ? "25%" : "0%"));
            lore.add(TextStyle.hexTag(TextStyle.P49_STAT) + "▸ " + TextStyle.smallCapsVi("Máu Tối Đa") + ": " + TextStyle.hexTag(TextStyle.P49_DESC) + "+" + (isWeapon ? "40" : "60"));
            if (isWeapon) {
                lore.add("");
                lore.add(LoreComposer.section(TextStyle.smallCapsVi("Cấm Thuật"), TextStyle.hexTag(TextStyle.P49_DIVIDER), TextStyle.hexTag(TextStyle.P49_SECTION), 30));
                String act = def.id.contains("hds") ? "Thiêu đốt 3% HP mỗi giây"
                        : def.id.contains("lhc") ? "Hồi 2% linh lực, tăng 5% sát thương"
                        : def.id.contains("hbc") ? "Choáng nhẹ mục tiêu 0.4 giây"
                        : def.id.contains("ump") ? "Bắn tia sáng xuyên thấu 4m"
                        : "Tăng 4% sát thương mỗi đòn đánh";
                for (String line : TextStyle.wrap30(TextStyle.hexTag(TextStyle.P49_DESC) + act)) lore.add(line);
                lore.add(TextStyle.hexTag(TextStyle.P49_TITLE) + "▸ " + TextStyle.smallCapsVi("Chiến Kỳ Hộ Thể") + ": " + TextStyle.hexTag(TextStyle.P49_DESC) + "+2 giáp, +8% kháng đẩy lùi");
                lore.add("");
                lore.add(LoreComposer.section(TextStyle.smallCapsVi("Ô Ngọc"), TextStyle.hexTag(TextStyle.P49_DIVIDER), TextStyle.hexTag(TextStyle.P49_SECTION), 30));
                for (int i = 0; i < 4; i++) {
                    lore.add(TextStyle.hexTag(TextStyle.P49_DIVIDER) + "◈ " + TextStyle.hexTag(TextStyle.P49_DESC) + TextStyle.smallCapsVi("Ô Ngọc Trống"));
                }
            }
            if (!def.setBonus.isEmpty() && !isWeapon) {
                lore.add("");
                lore.add(LoreComposer.section(TextStyle.smallCapsVi("Bộ Trang Bị"), TextStyle.hexTag(TextStyle.P49_DIVIDER), TextStyle.hexTag(TextStyle.P49_SECTION), 30));
                for (String s : def.setBonus) lore.add(TextStyle.hexTag(TextStyle.P49_TITLE) + "▸ " + LoreComposer.highlightNumbers(s, TextStyle.hexTag(TextStyle.P49_STAT)));
            }
            if (!def.drops.isEmpty()) {
                lore.add("");
                lore.add(LoreComposer.section(TextStyle.smallCapsVi("Nguồn Gốc"), TextStyle.hexTag(TextStyle.P49_DIVIDER), TextStyle.hexTag(TextStyle.P49_SECTION), 30));
                for (String s : def.drops) lore.add(TextStyle.hexTag(TextStyle.P49_DESC) + "▸ " + s);
            }
            lore.add("");
            lore.add(TextStyle.hexTag(TextStyle.P49_SECTION) + "▸ " + TextStyle.smallCapsVi("Phẩm Chất") + ": " + TextStyle.hexTag(rarHex) + def.rarityLabel());
            lore.add(TextStyle.hexTag(TextStyle.P49_STAT) + "▸ " + TextStyle.smallCapsVi("Cường Hóa") + ": " + TextStyle.hexTag(TextStyle.P49_DESC) + "+0/12");
            if (isWeapon) lore.add(TextStyle.hexTag(TextStyle.P49_DESC) + "▸ " + TextStyle.smallCapsVi("Dùng /enhance hoặc /ce"));
            lore.add(TextStyle.TNTD_FOOTER);
            LoreComposer.apply(meta, lore);
            try {
                Class<?> flagCls = Class.forName("org.bukkit.inventory.ItemFlag");
                java.util.List<Object> flags = new java.util.ArrayList<>();
                for (String fn : new String[]{"HIDE_ATTRIBUTES", "HIDE_UNBREAKABLE", "HIDE_ENCHANTS", "HIDE_ADDITIONAL_TOOLTIP", "HIDE_POTION_EFFECTS"}) {
                    try { flags.add(flagCls.getField(fn).get(null)); } catch (Throwable ignored2) { }
                }
                if (!flags.isEmpty()) {
                    Object arr = java.lang.reflect.Array.newInstance(flagCls, flags.size());
                    for (int fi = 0; fi < flags.size(); fi++) java.lang.reflect.Array.set(arr, fi, flags.get(fi));
                    org.bukkit.inventory.meta.ItemMeta.class.getMethod("addItemFlags", arr.getClass()).invoke(meta, arr);
                }
            } catch (Throwable ignored) { }
            it.setItemMeta(meta);
        }
        if (isWeapon) {
            ItemModelUtil.apply(it, ItemModelUtil.flagWeaponModel(def.id));
        } else if (def.id != null) {
            ItemModelUtil.apply(it, "craft_" + def.id);
        }
        return it;
    }

    /** Tag loại vật phẩm màu lam theo L3.8. */
    private static String typeTag(String type) {
        if (type == null) return "Trang bị";
        String t = type.toLowerCase(java.util.Locale.ROOT);
        if (t.contains("vũ khí") || t.contains("vu khi")) return "Vũ khí";
        if (t.contains("đan") || t.contains("dan")) return "Đan dược";
        if (t.contains("bùa") || t.contains("bu") || t.contains("phù")) return "Bùa";
        if (t.contains("nguyên liệu")) return "Nguyên liệu";
        return "Trang bị";
    }

    public static org.bukkit.Material iconMaterial(String id) {
        CraftCatalog.ItemDef def = CraftCatalog.find(id);
        if (def != null && def.icon != null) return def.icon;
        if (id != null && id.startsWith("VN:")) return vanillaMaterial(id.substring(3));
        return pickMaterial(id);
    }

    private static org.bukkit.Material pickMaterial(String id) {
        if (id == null) return Material.PAPER;
        if (id.equals("XpPill")) return Material.POTION;
        if (id.startsWith("weapon_")) return Material.DIAMOND_SWORD;
        try {
            if (id.equals("YeuDan")) return Material.MAGMA_CREAM;
            if (id.equals("ChanKinhTanPhien")) return Material.PAPER;
            if (id.equals("DaoTien")) return Material.PRISMARINE_SHARD;
            if (id.equals("LinhMoc")) return Material.OAK_LOG;
            if (id.equals("HauMao")) return Material.STRING;
            if (id.equals("ThachNhu")) return Material.PRISMARINE_CRYSTALS;
            if (id.equals("LinhTuyen")) return Material.POTION;
            if (id.equals("LongLan")) return Material.PHANTOM_MEMBRANE;
            if (id.equals("TranChau")) return Material.ENDER_PEARL;
            if (id.equals("SanHoHuyet")) return Material.FIRE_CORAL;
            if (id.equals("HaiTamThiet")) return Material.IRON_NUGGET;
            if (id.equals("GiaoTieu")) return Material.NAUTILUS_SHELL;
            if (id.equals("MinhThiet")) return Material.NETHERITE_SCRAP;
            if (id.equals("HonHoa")) return Material.BLAZE_POWDER;
            if (id.equals("BiNganHoa")) return Material.RED_DYE;
            if (id.equals("UMinhThach")) return Material.QUARTZ;
            if (id.equals("VongXuyenThuy")) return Material.GHAST_TEAR;
            if (id.equals("TinhThanSa")) return Material.SUGAR;
            if (id.equals("VanCam")) return Material.WHITE_WOOL;
            if (id.equals("LoiTinh")) return Material.IRON_INGOT;
            if (id.equals("TienNgoc")) return Material.DIAMOND;
            if (id.equals("CuuThienThiet")) return Material.NETHERITE_INGOT;
            if (id.equals("BoDeTu")) return Material.WHEAT_SEEDS;
            if (id.equals("KimLienTu")) return Material.LILY_PAD;
            if (id.equals("XaLoi")) return Material.GOLD_NUGGET;
            if (id.equals("PhanDiep")) return Material.FEATHER;
            if (id.equals("PhatQuangSa")) return Material.GLOWSTONE_DUST;
            // Nguyên liệu Bí Cảnh/Sự kiện (Gate B)
            if (id.equals("YeuDanDat")) return Material.MAGMA_CREAM;
            if (id.equals("LongLuaHoaSon")) return Material.BLAZE_ROD;
            if (id.equals("DaNguHanh")) return Material.STONE;
            if (id.equals("VayLongNgu")) return Material.PHANTOM_MEMBRANE;
            if (id.equals("TranChauDen")) return Material.ENDER_PEARL;
            if (id.equals("SanHoNgoc")) return Material.FIRE_CORAL_FAN;
            if (id.equals("LongCan")) return Material.BONE;
            if (id.equals("HoaHonThach")) return Material.FIRE_CHARGE;
            if (id.equals("SatNungDo")) return Material.IRON_INGOT;
            if (id.equals("TroPhuongHoang")) return Material.GRAY_DYE;
            if (id.equals("MaHoaLoi")) return Material.NETHER_STAR;
            if (id.equals("HanBangTinhThe")) return Material.PRISMARINE_CRYSTALS;
            if (id.equals("LongTuyetLang")) return Material.STRING;
            if (id.equals("NguyetThach")) return Material.QUARTZ;
            if (id.equals("BangTamHach")) return Material.PRISMARINE_SHARD;
            if (id.equals("AmHonTinh")) return Material.SOUL_LANTERN;
            if (id.equals("XuongUMinh")) return Material.BONE;
            if (id.equals("HuyetNgocDiaPhu")) return Material.REDSTONE;
            if (id.equals("DiemLaAn")) return Material.DIAMOND;
            if (id.equals("HoaMaiVang")) return Material.GOLD_NUGGET;
            if (id.equals("PhaoTet")) return Material.FIREWORK_ROCKET;
            if (id.equals("BotNep")) return Material.SUGAR;
            if (id.equals("HatSen")) return Material.LILY_PAD;
            if (id.equals("LongDoTrung")) return Material.EGG;
            if (id.equals("NgocTraiNuoc")) return Material.NAUTILUS_SHELL;
            if (id.equals("DongCoManh")) return Material.GOLD_INGOT;
            if (id.equals("BiNgoRong")) return Material.PUMPKIN;
            if (id.equals("NenMa")) return Material.TORCH;
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongCraft/src/main/java/vn/tntd/craft/CraftItems.java", ignored); }
        return Material.PAPER;
    }

    /** Đọc PDC id (không dùng tên). */
    public static String pdcId(Plugin plugin, ItemStack it) {
        if (it == null || it.getItemMeta() == null) return null;
        return it.getItemMeta().getPersistentDataContainer()
                .get(new NamespacedKey(plugin, KEY_ID), PersistentDataType.STRING);
    }

    public static int enhanceLevel(Plugin plugin, ItemStack it) {
        if (it == null || it.getItemMeta() == null) return 0;
        Integer lv = it.getItemMeta().getPersistentDataContainer()
                .get(new NamespacedKey(plugin, KEY_ENHANCE), PersistentDataType.INTEGER);
        return lv == null ? 0 : lv;
    }

    public static int enhanceFails(Plugin plugin, ItemStack it) {
        if (it == null || it.getItemMeta() == null) return 0;
        Integer f = it.getItemMeta().getPersistentDataContainer()
                .get(new NamespacedKey(plugin, KEY_FAILS), PersistentDataType.INTEGER);
        return f == null ? 0 : f;
    }

    public static int enhancePity(Plugin plugin, ItemStack it) {
        if (it == null || it.getItemMeta() == null) return 0;
        try {
            Integer p = it.getItemMeta().getPersistentDataContainer()
                    .get(new NamespacedKey("tntd", "enh_pity"), PersistentDataType.INTEGER);
            return p == null ? 0 : p;
        } catch (Throwable ignored) { return 0; }
    }

    public static void setPity(Plugin plugin, ItemStack it, int pity) {
        ItemMeta meta = it.getItemMeta();
        if (meta == null) return;
        meta.getPersistentDataContainer().set(new NamespacedKey("tntd", "enh_pity"), PersistentDataType.INTEGER, Math.max(0, pity));
        it.setItemMeta(meta);
    }

    public static void setEnhance(Plugin plugin, ItemStack it, int level, int fails) {
        ItemMeta meta = it.getItemMeta();
        if (meta == null) return;
        meta.getPersistentDataContainer().set(new NamespacedKey(plugin, KEY_ENHANCE), PersistentDataType.INTEGER, level);
        meta.getPersistentDataContainer().set(new NamespacedKey(plugin, KEY_FAILS), PersistentDataType.INTEGER, fails);
        // Bảo đảm có phong_item_id + uuid để định danh ổn định (vũ khí PhongSkills chưa có)
        if (!meta.getPersistentDataContainer().has(new NamespacedKey(plugin, KEY_ID), PersistentDataType.STRING)) {
            String hero = "weapon";
            try {
                hero = meta.getPersistentDataContainer().get(
                        new NamespacedKey("phongskills", "phong_weapon"), PersistentDataType.STRING);
                if (hero == null) hero = "weapon";
            } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongCraft/src/main/java/vn/tntd/craft/CraftItems.java", ignored); }
            meta.getPersistentDataContainer().set(new NamespacedKey(plugin, KEY_ID), PersistentDataType.STRING, "weapon_" + hero);
        }
        if (!meta.getPersistentDataContainer().has(new NamespacedKey(plugin, KEY_UUID), PersistentDataType.STRING)) {
            meta.getPersistentDataContainer().set(new NamespacedKey(plugin, KEY_UUID), PersistentDataType.STRING, UUID.randomUUID().toString());
        }
        it.setItemMeta(meta);
        String hero = null;
        try {
            hero = it.getItemMeta().getPersistentDataContainer().get(
                    new NamespacedKey("phongskills", "phong_weapon"), PersistentDataType.STRING);
        } catch (Throwable ignored) {}
        if (hero != null && !hero.isEmpty()) {
            ItemModelUtil.apply(it, ItemModelUtil.weaponModel(hero, level));
        }
    }

    /** Gắn id PDC cho vũ khí (weapon) và trả về bản sao có item uuid. */
    public static ItemStack tagWeapon(Plugin plugin, ItemStack weapon, String weaponId) {
        ItemStack it = weapon.clone();
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            meta.getPersistentDataContainer().set(new NamespacedKey(plugin, KEY_ID), PersistentDataType.STRING, weaponId);
            meta.getPersistentDataContainer().set(new NamespacedKey(plugin, KEY_UUID), PersistentDataType.STRING,
                    UUID.randomUUID().toString());
            meta.getPersistentDataContainer().set(new NamespacedKey(plugin, KEY_ENHANCE), PersistentDataType.INTEGER, 0);
            meta.getPersistentDataContainer().set(new NamespacedKey(plugin, KEY_FAILS), PersistentDataType.INTEGER, 0);
            it.setItemMeta(meta);
        }
        return it;
    }

    public static boolean isEnhanceable(Plugin plugin, ItemStack it) {
        if (it == null || it.getItemMeta() == null) return false;
        if (PluginItemPolicy.isEconomyBlocked(it)) return false;
        // Vũ khí PhongCraft (có PDC phong_enhance_level) hoặc vũ khí PhongSkills (Shift+F, PDC phongskills:phong_weapon)
        try {
            if (it.getItemMeta().getPersistentDataContainer().has(new NamespacedKey(plugin, KEY_ENHANCE), PersistentDataType.INTEGER)) {
                return true;
            }
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongCraft/src/main/java/vn/tntd/craft/CraftItems.java", ignored); }
        try {
            return it.getItemMeta().getPersistentDataContainer().has(
                    new NamespacedKey("phongskills", "phong_weapon"), PersistentDataType.STRING);
        } catch (Throwable t) {
            return false;
        }
    }
}
