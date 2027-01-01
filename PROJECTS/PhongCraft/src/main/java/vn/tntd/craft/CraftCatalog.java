package vn.tntd.craft;

import org.bukkit.Material;
import vn.aphongvn.phong.api.EasternPalette;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * CraftCatalog — danh mục 5 Hải Đảo & Bí Cảnh + Tổng Hợp + Sự Kiện theo 22_ISLANDS_CRAFTING_ECONOMY_CATALOG.md.
 * Là nguồn sự thật duy nhất cho CraftStationGui 3 tầng và CraftService.craft().
 */
public final class CraftCatalog {

    private CraftCatalog() {}

    public static final class Island {
        public final String id;
        public final String name;
        public final String level;
        public final String desc;
        public final Material icon;
        public final String boss;
        public final String[] materials;

        public Island(String id, String name, String level, String desc, Material icon, String boss, String... materials) {
            this.id = id;
            this.name = name;
            this.level = level;
            this.desc = desc;
            this.icon = icon;
            this.boss = boss;
            this.materials = materials;
        }
    }

    public static final class ItemDef {
        public final String id;
        public final String name;
        public final EasternPalette.Rarity rarity;
        public final String type;
        public final String group;       // general | island id | event
        public final Material icon;
        public final List<String> stats = new ArrayList<>();
        public final List<String> setBonus = new ArrayList<>();
        public final List<String> drops = new ArrayList<>();
        public final Map<String, Integer> materials = new LinkedHashMap<>();
        public String extraLine = "";

        public ItemDef(String id, String name, EasternPalette.Rarity rarity, String type,
                       String group, Material icon) {
            this.id = id;
            this.name = name;
            this.rarity = rarity;
            this.type = type;
            this.group = group;
            this.icon = icon;
        }

        public ItemDef stat(String line) { if (line != null && !line.isBlank()) stats.add(line); return this; }
        public ItemDef set(String line) { if (line != null && !line.isBlank()) setBonus.add(line); return this; }
        public ItemDef drop(String line) { if (line != null && !line.isBlank()) drops.add(line); return this; }
        public ItemDef extra(String line) { this.extraLine = line == null ? "" : line; return this; }
        public ItemDef need(String mat, int amount) {
            if (mat != null && amount > 0) materials.merge(mat, amount, Integer::sum);
            return this;
        }
        public String hex() { return rarity.hex(); }
        public String rarityLabel() { return rarity.label(); }
    }

    public static final Island NGU_HANH_SON = new Island("ngu_hanh_son", "Ngũ Hành Sơn", "Cấp T1 → T2",
            "Bí Cảnh #1 — ải đầu tiên, quái tinh anh rơi Yêu Đan Đất.",
            Material.GOLD_BLOCK, "Kim Giáp Hổ Vương",
            "YeuDanDat", "LongLuaHoaSon", "DaNguHanh");
    public static final Island DONG_HAI_LONG_CUNG = new Island("dong_hai_long_cung", "Đông Hải Long Cung", "Cấp T2",
            "Bí Cảnh #2 — Thủy hệ / Mana, dưới đáy biển sâu.",
            Material.PRISMARINE, "Đông Hải Long Vương",
            "VayLongNgu", "TranChauDen", "SanHoNgoc", "LongCan");
    public static final Island HOA_DIEM_SON = new Island("hoa_diem_son", "Hỏa Diệm Sơn", "Cấp T2 → T3",
            "Bí Cảnh #3 — Hỏa hệ / DPS, núi lửa cháy rực.",
            Material.MAGMA_BLOCK, "Hỗn Thế Ma Vương",
            "HoaHonThach", "SatNungDo", "TroPhuongHoang", "MaHoaLoi");
    public static final Island HAN_BANG_COC = new Island("han_bang_coc", "Hàn Băng Cốc", "Cấp T3",
            "Bí Cảnh #4 — Băng hệ / Khống chế, thung lũng tuyết vĩnh cửu.",
            Material.ICE, "Huyền Minh Băng Hồ",
            "HanBangTinhThe", "LongTuyetLang", "NguyetThach", "BangTamHach");
    public static final Island U_MINH_DIA_PHU = new Island("u_minh_dia_phu", "U Minh Địa Phủ", "Cấp T3 → T4 Endgame",
            "Bí Cảnh #5 — Âm hệ / Đột phá, boss cuối Hồi 1.",
            Material.OBSIDIAN, "Diêm La Ma Tôn",
            "AmHonTinh", "XuongUMinh", "HuyetNgocDiaPhu", "DiemLaAn");

    public static final Island[] ISLANDS = {
            NGU_HANH_SON, DONG_HAI_LONG_CUNG, HOA_DIEM_SON, HAN_BANG_COC, U_MINH_DIA_PHU
    };

    public static final String GROUP_GENERAL = "general";
    public static final String GROUP_EVENT = "event";

    private static final Map<String, ItemDef> BY_ID;
    private static final List<ItemDef> ALL;
    private static final Map<String, Island> ISLAND_BY_ID;

    static {
        Map<String, Island> im = new LinkedHashMap<>();
        for (Island i : ISLANDS) im.put(i.id, i);
        ISLAND_BY_ID = Collections.unmodifiableMap(im);

        Map<String, ItemDef> m = new LinkedHashMap<>();
        // ===== NHÁNH TỔNG HỢP: 8 món (22_ §2.2) =====
        reg(m, new ItemDef("gen_moc_kiem", "Trúc Mộc Tập Sự Kích", EasternPalette.Rarity.COMMON, "Vũ khí", GROUP_GENERAL, Material.GOLDEN_SWORD)
                .stat("Sát Thương: 14 dame").stat("Dọn Quái: +7 dame")
                .drop("Nguồn: /chetao (Tổng Hợp)")
                .need("VN:OAK_PLANKS", 8).need("VN:WHITE_WOOL", 2));
        reg(m, new ItemDef("gen_thanh_dong_dao", "Thanh Đồng Chiến Thương", EasternPalette.Rarity.UNCOMMON, "Vũ khí", GROUP_GENERAL, Material.GOLDEN_SWORD)
                .stat("Sát Thương: 18 dame").stat("Dọn Quái: +10 dame")
                .drop("Nguồn: /chetao (Tổng Hợp)")
                .need("VN:BRICK", 6).need("VN:LEATHER", 2));
        reg(m, new ItemDef("gen_giap_vai", "Giáp Vải Hành Tẩu", EasternPalette.Rarity.COMMON, "Giáp", GROUP_GENERAL, Material.LEATHER_CHESTPLATE)
                .stat("❤ HP: +15").stat("🛡 Giáp: +2")
                .drop("Nguồn: chế tạo tại Tổng Hợp")
                .need("VN:WHITE_WOOL", 12).need("VN:STRING", 4));
        reg(m, new ItemDef("gen_ho_lo", "Bát Đại Hồ Lô", EasternPalette.Rarity.UNCOMMON, "Đan dược", GROUP_GENERAL, Material.GLASS_BOTTLE)
                .stat("❤ Hồi 120 HP mỗi lần dùng")
                .drop("Nguồn: chế tạo tại Tổng Hợp")
                .need("VN:GLASS_BOTTLE", 2).need("VN:WHEAT", 6));
        reg(m, new ItemDef("gen_ngoc_gian", "Ngọc Giản Tập Sự", EasternPalette.Rarity.COMMON, "Pháp bảo", GROUP_GENERAL, Material.PAPER)
                .stat("✦ Mana: +12").stat("◆ Kháng ngắt: +2%")
                .drop("Nguồn: chế tạo tại Tổng Hợp")
                .need("VN:PAPER", 6).need("VN:INK_SAC", 2).need("VN:QUARTZ", 3));
        reg(m, new ItemDef("gen_phu_chay_nhanh", "Phù Chạy Nhanh", EasternPalette.Rarity.UNCOMMON, "Bùa", GROUP_GENERAL, Material.FEATHER)
                .stat("⚡ Tốc chạy: +15% trong 30 giây")
                .drop("Nguồn: chế tạo tại Tổng Hợp")
                .need("VN:PAPER", 2).need("VN:GLOWSTONE_DUST", 1));
        reg(m, new ItemDef("gen_khien_go", "Khiên Gỗ Kiên Cố", EasternPalette.Rarity.COMMON, "Khiên", GROUP_GENERAL, Material.SHIELD)
                .stat("🛡 Giáp: +4").stat("◆ Giảm sát thương nhận: 5%")
                .drop("Nguồn: chế tạo tại Tổng Hợp")
                .need("VN:OAK_PLANKS", 10).need("VN:IRON_NUGGET", 4));
        reg(m, new ItemDef("gen_truong_sinh_dan", "Trường Sinh Đan Bậc 1", EasternPalette.Rarity.RARE, "Đan dược", GROUP_GENERAL, Material.GOLDEN_APPLE)
                .stat("❤ +20 HP tối đa vĩnh viễn").stat("Tối đa 5 viên mỗi nhân vật")
                .drop("Nguồn: chế tạo tại Tổng Hợp")
                .need("VN:RED_MUSHROOM", 3).need("VN:GLASS_BOTTLE", 1));

        // ===== P48: 5 ĐAN DƯỢC NÂNG CAO (đa dạng hiệu ứng) =====
        reg(m, new ItemDef("gen_tu_linh_dan", "Tụ Linh Đan", EasternPalette.Rarity.UNCOMMON, "Đan dược", GROUP_GENERAL, Material.GLOWSTONE_DUST)
                .stat("✦ +30% XP Tu Luyện trong 45 phút")
                .drop("Nguồn: chế tạo tại Tổng Hợp")
                .need("VN:GLASS_BOTTLE", 2).need("VN:GLOWSTONE_DUST", 2).need("VN:RED_MUSHROOM", 3));
        reg(m, new ItemDef("gen_dot_pha_dan", "Đan Đột Phá", EasternPalette.Rarity.RARE, "Đan dược", GROUP_GENERAL, Material.MAGMA_CREAM)
                .stat("✦ +10% tỉ lệ đột phá cảnh giới (1 lần)")
                .drop("Nguồn: chế tạo tại Tổng Hợp")
                .need("VN:GLASS_BOTTLE", 2).need("VN:BLAZE_POWDER", 4).need("VN:QUARTZ", 6));
        reg(m, new ItemDef("gen_tay_tuy_dan", "Đan Tẩy Tủy", EasternPalette.Rarity.RARE, "Đan dược", GROUP_GENERAL, Material.PRISMARINE_CRYSTALS)
                .stat("✦ Tẩy điểm cộng sai (đặt lại chỉ số cảnh giới)")
                .drop("Nguồn: chế tạo tại Tổng Hợp")
                .need("VN:GLASS_BOTTLE", 2).need("VN:PRISMARINE_SHARD", 4).need("VN:EMERALD", 2));
        reg(m, new ItemDef("gen_hoi_phuc_tuc_thi", "Đan Hồi Phục Tức Thì", EasternPalette.Rarity.UNCOMMON, "Đan dược", GROUP_GENERAL, Material.SPLASH_POTION)
                .stat("❤ Hồi ngay 50% HP & 40% Mana")
                .drop("Nguồn: chế tạo tại Tổng Hợp")
                .need("VN:GLASS_BOTTLE", 2).need("VN:RED_MUSHROOM", 4).need("VN:SUGAR", 2));
        reg(m, new ItemDef("gen_khang_doc_dan", "Đan Kháng Đan Độc", EasternPalette.Rarity.UNCOMMON, "Đan dược", GROUP_GENERAL, Material.SPIDER_EYE)
                .stat("✦ Giảm 50% thời gian chờ giữa các lần cắn đan")
                .drop("Nguồn: chế tạo tại Tổng Hợp")
                .need("VN:GLASS_BOTTLE", 2).need("VN:SPIDER_EYE", 3).need("VN:ROTTEN_FLESH", 2));

        // ===== BÍ CẢNH #1: NGŨ HÀNH SƠN (6 món — vũ khí là CÂY CỜ ải 1, chỉ dùng nguyên liệu ải 1, KHÔNG dùng cờ tân thủ) =====
        reg(m, new ItemDef("nhs_sword", "Ngũ Hành Sơn Chiến Kỳ", EasternPalette.Rarity.RARE, "Vũ khí", NGU_HANH_SON.id, Material.GOLDEN_SWORD)
                .stat("Sát Thương: 24 dame").stat("Dọn Quái: +14 dame")
                .drop("Rèn tại /chetao · Nguyên liệu ải 1 (Ngũ Hành Sơn)")
                .need("YeuDanDat", 4).need("LongLuaHoaSon", 3).need("DaNguHanh", 6));
        reg(m, new ItemDef("nhs_helm", "Kim Giáp Mũ", EasternPalette.Rarity.UNCOMMON, "Mũ", NGU_HANH_SON.id, Material.GOLDEN_HELMET)
                .stat("❤ HP: +35").stat("🛡 Giáp: +5")
                .set("Bộ 4 món Kim Giáp Ngũ Hành: +10% HP tối đa")
                .drop("Quái tinh anh / Boss Kim Giáp Hổ Vương (18%)").drop("Bí Cảnh: Ngũ Hành Sơn")
                .need("YeuDanDat", 3).need("DaNguHanh", 5));
        reg(m, new ItemDef("nhs_chest", "Hộ Tâm Ngũ Hành", EasternPalette.Rarity.RARE, "Giáp", NGU_HANH_SON.id, Material.GOLDEN_CHESTPLATE)
                .stat("❤ HP: +60").stat("🛡 Giáp: +8").stat("◆ Kháng khống chế: +5%")
                .set("Bộ 4 món Kim Giáp Ngũ Hành: +10% HP tối đa")
                .drop("Boss Kim Giáp Hổ Vương (22%)").drop("Bí Cảnh: Ngũ Hành Sơn")
                .need("YeuDanDat", 5).need("DaNguHanh", 8).need("LongLuaHoaSon", 2));
        reg(m, new ItemDef("nhs_boots", "Vân Đạp Ngoa", EasternPalette.Rarity.UNCOMMON, "Giày", NGU_HANH_SON.id, Material.GOLDEN_BOOTS)
                .stat("❤ HP: +25").stat("🛡 Giáp: +4").stat("⚡ Tốc chạy ngoài chiến đấu: +8%")
                .set("Bộ 4 món Kim Giáp Ngũ Hành: +10% HP tối đa")
                .drop("Quái tinh anh / Boss Kim Giáp Hổ Vương (18%)").drop("Bí Cảnh: Ngũ Hành Sơn")
                .need("YeuDanDat", 2).need("DaNguHanh", 4).need("LongLuaHoaSon", 4));
        reg(m, new ItemDef("nhs_amulet", "Ngũ Hành Ngọc Bội", EasternPalette.Rarity.RARE, "Phụ kiện", NGU_HANH_SON.id, Material.QUARTZ)
                .stat("✦ Mana: +15").stat("⚡ Hồi chiêu nhanh: +6%")
                .set("Bộ 4 món Kim Giáp Ngũ Hành: +10% HP tối đa")
                .drop("Quái tinh anh Ngũ Hành Sơn · Kim Giáp Hổ Vương (16%)")
                .need("YeuDanDat", 3).need("LongLuaHoaSon", 4));
        reg(m, new ItemDef("nhs_seal", "Kim Giáp Ấn", EasternPalette.Rarity.EPIC, "Phụ kiện", NGU_HANH_SON.id, Material.NETHER_STAR)
                .stat("Kích hoạt Set 4 món Kim Giáp Ngũ Hành").stat("+10% HP tối đa · +8% sát thương quái khác hệ")
                .set("Bộ 4 món Kim Giáp Ngũ Hành (Ấn kích hoạt)")
                .drop("Boss Kim Giáp Hổ Vương — Tầng 2 Ngũ Hành Sơn")
                .need("YeuDanDat", 6).need("LongLuaHoaSon", 5).need("DaNguHanh", 10));

        // ===== BÍ CẢNH #2: ĐÔNG HẢI LONG CUNG (6 món — Cờ ải 2 cần Cờ ải 1 nhs_sword) =====
        reg(m, new ItemDef("lhc_trident", "Đông Hải Long Kỳ", EasternPalette.Rarity.EPIC, "Vũ khí", DONG_HAI_LONG_CUNG.id, Material.GOLDEN_SWORD)
                .stat("Sát Thương: 38 dame").stat("Dọn Quái: +22 dame")
                .drop("Rèn tại /chetao · Cần Cờ Ngũ Hành Sơn (ải 1)")
                .need("nhs_sword", 1).need("VayLongNgu", 6).need("TranChauDen", 4).need("LongCan", 1));
        reg(m, new ItemDef("lhc_ring", "Long Châu Giới", EasternPalette.Rarity.RARE, "Nhẫn", DONG_HAI_LONG_CUNG.id, Material.ENDER_PEARL)
                .stat("✦ Mana: +30").stat("⚡ Hồi Mana: +8%")
                .set("Bộ 4 món Long Cung Thủy Phù: +15% sát thương lên quái bị làm chậm/choáng")
                .drop("Quái tinh anh / Boss Đông Hải Long Vương (20%)")
                .need("TranChauDen", 4).need("SanHoNgoc", 3));
        reg(m, new ItemDef("lhc_robe", "Long Lân Bào", EasternPalette.Rarity.EPIC, "Giáp", DONG_HAI_LONG_CUNG.id, Material.DIAMOND_CHESTPLATE)
                .stat("❤ HP: +90").stat("🛡 Giáp: +10").stat("◆ Kháng sát thương phép: +12%")
                .set("Bộ 4 món Long Cung Thủy Phù: +15% sát thương lên quái bị làm chậm/choáng")
                .drop("Boss Đông Hải Long Vương (22%)")
                .need("VayLongNgu", 7).need("SanHoNgoc", 5).need("TranChauDen", 3));
        reg(m, new ItemDef("lhc_boots", "Tị Thủy Ngoa", EasternPalette.Rarity.RARE, "Giày", DONG_HAI_LONG_CUNG.id, Material.DIAMOND_BOOTS)
                .stat("❤ HP: +30").stat("◆ Kháng làm chậm: +25%")
                .set("Bộ 4 món Long Cung Thủy Phù: +15% sát thương lên quái bị làm chậm/choáng")
                .drop("Quái tinh anh Đông Hải Long Cung (18%)")
                .need("SanHoNgoc", 4).need("VayLongNgu", 3));
        reg(m, new ItemDef("lhc_pendant", "Hải Vương Lệnh", EasternPalette.Rarity.EPIC, "Phụ kiện", DONG_HAI_LONG_CUNG.id, Material.NAUTILUS_SHELL)
                .stat("⚡ Hồi chiêu nhanh: +6%").stat("✦ Bạo kích: +5%")
                .set("Bộ 4 món Long Cung Thủy Phù: +15% sát thương lên quái bị làm chậm/choáng")
                .drop("Boss Đông Hải Long Vương (18%)")
                .need("TranChauDen", 5).need("SanHoNgoc", 5).need("VayLongNgu", 4));
        reg(m, new ItemDef("lhc_seal", "Long Cung Thủy Phù", EasternPalette.Rarity.EPIC, "Phụ kiện bộ", DONG_HAI_LONG_CUNG.id, Material.PRISMARINE_CRYSTALS)
                .stat("Kích hoạt Set 4 món Long Cung Thủy Phù")
                .stat("+15% sát thương lên quái bị làm chậm/choáng · Giảm 15% đóng băng")
                .set("Bộ 4 món Long Cung Thủy Phù (Phù kích hoạt)")
                .drop("Đông Hải Long Vương — cung điện đáy biển")
                .need("VayLongNgu", 8).need("TranChauDen", 5).need("SanHoNgoc", 8));

        // ===== BÍ CẢNH #3: HỎA DIỆM SƠN (6 món — Cờ ải 3 cần Cờ ải 2 lhc_trident) =====
        reg(m, new ItemDef("hds_blade", "Hỏa Diệm Sơn Liệt Kỳ", EasternPalette.Rarity.EPIC, "Vũ khí", HOA_DIEM_SON.id, Material.GOLDEN_SWORD)
                .stat("Sát Thương: 56 dame").stat("Dọn Quái: +32 dame")
                .drop("Rèn tại /chetao · Cần Cờ Long Cung (ải 2)")
                .need("lhc_trident", 1).need("HoaHonThach", 6).need("SatNungDo", 6).need("MaHoaLoi", 1));
        reg(m, new ItemDef("hds_helm", "Hỏa Vân Khôi", EasternPalette.Rarity.RARE, "Mũ", HOA_DIEM_SON.id, Material.DIAMOND_HELMET)
                .stat("❤ HP: +50").stat("🛡 Giáp: +6").stat("✦ Hút máu: +3%")
                .set("Bộ 4 món Phượng Hoàng Liệt Hỏa: tăng 10% sát thương hệ Hỏa")
                .drop("Quái tinh anh Hỏa Diệm Sơn (18%)")
                .need("HoaHonThach", 4).need("SatNungDo", 4));
        reg(m, new ItemDef("hds_armor", "Xích Diệm Giáp", EasternPalette.Rarity.EPIC, "Giáp", HOA_DIEM_SON.id, Material.DIAMOND_CHESTPLATE)
                .stat("❤ HP: +110").stat("🛡 Giáp: +14").stat("Phản 5% sát thương cận chiến")
                .set("Bộ 4 món Phượng Hoàng Liệt Hỏa: HP < 30% hồi 10% HP (1 lần/60s)")
                .drop("Boss Hỗn Thế Ma Vương (22%)")
                .need("HoaHonThach", 8).need("SatNungDo", 10).need("TroPhuongHoang", 3));
        reg(m, new ItemDef("hds_gloves", "Liệt Hỏa Thủ", EasternPalette.Rarity.RARE, "Găng", HOA_DIEM_SON.id, Material.BLAZE_POWDER)
                .stat("⚔ Công: +15").stat("⚡ Tốc đánh: +5%")
                .set("Bộ 4 món Phượng Hoàng Liệt Hỏa: tăng 10% sát thương hệ Hỏa")
                .drop("Quái tinh anh Hỏa Diệm Sơn (18%)")
                .need("TroPhuongHoang", 4).need("SatNungDo", 3));
        reg(m, new ItemDef("hds_orb", "Ngưng Hỏa Châu", EasternPalette.Rarity.EPIC, "Phụ kiện", HOA_DIEM_SON.id, Material.MAGMA_CREAM)
                .stat("✦ Công phép: +20").stat("✦ Sát thương thiêu đốt: +10%")
                .set("Bộ 4 món Phượng Hoàng Liệt Hỏa: tăng 10% sát thương hệ Hỏa")
                .drop("Boss Hỗn Thế Ma Vương (18%)")
                .need("HoaHonThach", 5).need("TroPhuongHoang", 4).need("MaHoaLoi", 1));
        reg(m, new ItemDef("hds_seal", "Phượng Hoàng Ấn", EasternPalette.Rarity.LEGENDARY, "Phụ kiện bộ", HOA_DIEM_SON.id, Material.FIRE_CHARGE)
                .stat("Kích hoạt Set 4 món Phượng Hoàng Liệt Hỏa")
                .stat("HP < 30% hồi 10% HP 1 lần/60s · +10% sát thương hệ Hỏa")
                .set("Bộ 4 món Phượng Hoàng Liệt Hỏa (Ấn kích hoạt)")
                .drop("Hỗn Thế Ma Vương — Hỏa Diệm Sơn sâu")
                .need("HoaHonThach", 10).need("TroPhuongHoang", 8).need("MaHoaLoi", 1));

        // ===== BÍ CẢNH #4: HÀN BĂNG CỐC (6 món — Cờ ải 4 cần Cờ ải 3 hds_blade) =====
        reg(m, new ItemDef("hbc_staff", "Thiên Đình Hộ Pháp Kỳ", EasternPalette.Rarity.EPIC, "Vũ khí", HAN_BANG_COC.id, Material.GOLDEN_SWORD)
                .stat("Sát Thương: 78 dame").stat("Dọn Quái: +44 dame")
                .drop("Rèn tại /chetao · Cần Cờ Hỏa Diệm Sơn (ải 3)")
                .need("hds_blade", 1).need("HanBangTinhThe", 6).need("NguyetThach", 4).need("BangTamHach", 1));
        reg(m, new ItemDef("hbc_crown", "Tuyết Liên Vương Miện", EasternPalette.Rarity.EPIC, "Mũ", HAN_BANG_COC.id, Material.IRON_HELMET)
                .stat("❤ HP: +55").stat("✦ Mana: +20").stat("⚡ Hồi chiêu nhanh: +8%")
                .set("Bộ 4 món Hàn Cốc Băng Tâm: miễn nhiễm đóng băng bản thân")
                .drop("Quái tinh anh Hàn Băng Cốc (18%)")
                .need("HanBangTinhThe", 4).need("LongTuyetLang", 4));
        reg(m, new ItemDef("hbc_cloak", "Băng Tơ Bào", EasternPalette.Rarity.EPIC, "Giáp", HAN_BANG_COC.id, Material.IRON_CHESTPLATE)
                .stat("❤ HP: +100").stat("✦ Mana: +15").stat("◆ Kháng phép: +15%")
                .set("Bộ 4 món Hàn Cốc Băng Tâm: miễn nhiễm đóng băng bản thân")
                .drop("Boss Huyền Minh Băng Hồ (22%)")
                .need("LongTuyetLang", 6).need("NguyetThach", 5).need("HanBangTinhThe", 6));
        reg(m, new ItemDef("hbc_boots", "Lưu Tinh Ngoa", EasternPalette.Rarity.RARE, "Giày", HAN_BANG_COC.id, Material.IRON_BOOTS)
                .stat("❤ HP: +40").stat("⚡ Tốc chạy: +5%")
                .set("Bộ 4 món Hàn Cốc Băng Tâm: miễn nhiễm đóng băng bản thân")
                .drop("Quái tinh anh Hàn Băng Cốc (18%)")
                .need("LongTuyetLang", 4).need("NguyetThach", 3));
        reg(m, new ItemDef("hbc_ring", "Sương Nguyệt Giới", EasternPalette.Rarity.RARE, "Nhẫn", HAN_BANG_COC.id, Material.DIAMOND)
                .stat("✦ Mana: +25").stat("✦ Chí mạng: +6%")
                .set("Bộ 4 món Hàn Cốc Băng Tâm: đánh mục tiêu bị chậm +12% sát thương")
                .drop("Quái tinh anh / Boss Huyền Minh Băng Hồ (18%)")
                .need("NguyetThach", 5).need("HanBangTinhThe", 3));
        reg(m, new ItemDef("hbc_seal", "Hàn Cốc Băng Tâm", EasternPalette.Rarity.LEGENDARY, "Phụ kiện bộ", HAN_BANG_COC.id, Material.PACKED_ICE)
                .stat("Kích hoạt Set 4 món Hàn Cốc Băng Tâm")
                .stat("Miễn nhiễm đóng băng · +12% sát thương mục tiêu bị chậm")
                .set("Bộ 4 món Hàn Cốc Băng Tâm (Ấn kích hoạt)")
                .drop("Huyền Minh Băng Hồ — Băng Tâm Hạch (28%)")
                .need("HanBangTinhThe", 10).need("LongTuyetLang", 6).need("NguyetThach", 8).need("BangTamHach", 1));

        // ===== BÍ CẢNH #5: U MINH ĐỊA PHỦ (6 món — Cờ ải 5 cần Cờ ải 4 hbc_staff) =====
        reg(m, new ItemDef("ump_scythe", "Tây Thiên Phật Quang Kích", EasternPalette.Rarity.LEGENDARY, "Vũ khí", U_MINH_DIA_PHU.id, Material.GOLDEN_SWORD)
                .stat("Sát Thương: 110 dame").stat("Dọn Quái: +65 dame")
                .drop("Rèn tại /chetao · Cần Cờ Thiên Đình (ải 4)")
                .need("hbc_staff", 1).need("AmHonTinh", 6).need("XuongUMinh", 8).need("DiemLaAn", 1));
        reg(m, new ItemDef("ump_hood", "Phán Quan Phụ", EasternPalette.Rarity.EPIC, "Mũ", U_MINH_DIA_PHU.id, Material.SKELETON_SKULL)
                .stat("❤ HP: +70").stat("✦ Mana: +18").stat("+5% sát thương lên quái còn < 50% HP")
                .set("Bộ 4 món U Minh Chúa Tể: hạ gục hồi 8% HP & +15% sát thương 4s")
                .drop("Quái tinh anh U Minh Địa Phủ (18%)")
                .need("AmHonTinh", 5).need("HuyetNgocDiaPhu", 4));
        reg(m, new ItemDef("ump_plate", "Âm Giới Chiến Giáp", EasternPalette.Rarity.LEGENDARY, "Giáp", U_MINH_DIA_PHU.id, Material.DIAMOND_CHESTPLATE)
                .stat("❤ HP: +160").stat("🛡 Giáp: +20").stat("Giảm 10% sát thương nhận từ boss")
                .set("Bộ 4 món U Minh Chúa Tể: hạ gục hồi 8% HP & +15% sát thương 4s")
                .drop("Boss Diêm La Ma Tôn (22%)")
                .need("XuongUMinh", 10).need("HuyetNgocDiaPhu", 6).need("AmHonTinh", 8));
        reg(m, new ItemDef("ump_talisman", "Diêm La Phù Ấn", EasternPalette.Rarity.EPIC, "Phụ kiện", U_MINH_DIA_PHU.id, Material.OBSIDIAN)
                .stat("⚡ Hồi chiêu nhanh: +10%").stat("✦ Toàn bộ chỉ số: +5%")
                .set("Bộ 4 món U Minh Chúa Tể: hạ gục hồi 8% HP & +15% sát thương 4s")
                .drop("Boss Diêm La Ma Tôn (18%)")
                .need("HuyetNgocDiaPhu", 5).need("AmHonTinh", 4).need("DiemLaAn", 1));
        reg(m, new ItemDef("ump_ring", "Luân Hồi Nhẫn", EasternPalette.Rarity.LEGENDARY, "Nhẫn", U_MINH_DIA_PHU.id, Material.IRON_BLOCK)
                .stat("⚔ Công: +28").stat("✦ Mana: +35")
                .set("Bộ 4 món U Minh Chúa Tể: hạ gục hồi 8% HP & +15% sát thương 4s")
                .drop("Quái tinh anh / Boss Diêm La Ma Tôn (18%)")
                .need("XuongUMinh", 6).need("HuyetNgocDiaPhu", 5));
        reg(m, new ItemDef("ump_seal", "U Minh Chúa Tể", EasternPalette.Rarity.MYTHIC, "Phụ kiện bộ", U_MINH_DIA_PHU.id, Material.SKELETON_SKULL)
                .stat("Kích hoạt Set 4 món U Minh Chúa Tể")
                .stat("Hạ gục mục tiêu hồi 8% HP và +15% sát thương 4s (CD 10s)")
                .set("Bộ 4 món U Minh Chúa Tể (Ấn kích hoạt)")
                .drop("Diêm La Ma Tôn — Boss cuối Hồi 1 (Diêm La Ấn 15%)")
                .need("AmHonTinh", 10).need("XuongUMinh", 12).need("HuyetNgocDiaPhu", 8).need("DiemLaAn", 1));

        // ===== SỰ KIỆN: 4 món (22_ §2.8) =====
        reg(m, new ItemDef("ev_tet_lantern", "Đèn Lồng Cát Tường", EasternPalette.Rarity.EPIC, "Mũ", GROUP_EVENT, Material.LANTERN)
                .stat("❤ HP: +40").stat("Hiệu ứng pháo hoa mỗi khi lên cấp")
                .set("Sự kiện Tết Nguyên Đán — phiên bản giới hạn")
                .drop("Sự kiện Tết Nguyên Đán (Hoa Mai Vàng · Pháo Tết)")
                .need("HoaMaiVang", 12).need("PhaoTet", 3));
        reg(m, new ItemDef("ev_midautumn_cake", "Bánh Trung Thu Tiên", EasternPalette.Rarity.RARE, "Đan dược", GROUP_EVENT, Material.CAKE)
                .stat("Hồi 150 HP và +10% kháng ngắt trong 60s").stat("Tránh được 1 lần rơi vào rương nếu bị đánh bại")
                .set("Sự kiện Trung Thu — phiên bản giới hạn")
                .drop("Sự kiện Trung Thu (Bột Nếp · Hạt Sen · Lòng Đỏ Trứng)")
                .need("BotNep", 5).need("HatSen", 3).need("LongDoTrung", 1));
        reg(m, new ItemDef("ev_giotoc_excalibur", "An Dương Thần Kích", EasternPalette.Rarity.LEGENDARY, "Vũ khí", GROUP_EVENT, Material.GOLDEN_SWORD)
                .stat("Sát Thương: 88 dame").stat("Dọn Quái: +48 dame")
                .set("Sự kiện Vua Hùng / Giỗ Tổ — phiên bản giới hạn")
                .drop("Sự kiện Giỗ Tổ Vua Hùng (Ngọc Trai Nước · Đồng Cổ Mảnh)")
                .need("NgocTraiNuoc", 4).need("DongCoManh", 6));
        reg(m, new ItemDef("ev_halloween_mask", "Mặt Nạ Thần Bí", EasternPalette.Rarity.EPIC, "Mũ", GROUP_EVENT, Material.PUMPKIN)
                .stat("❤ HP: +30").stat("✦ Chí mạng: +8% khi trời tối")
                .set("Sự kiện Halloween / Trung Nguyên — phiên bản giới hạn")
                .drop("Sự kiện Trung Nguyên (Bí Ngô Rỗng · Nến Ma)")
                .need("BiNgoRong", 9).need("NenMa", 4));

        BY_ID = Collections.unmodifiableMap(m);
        ALL = Collections.unmodifiableList(new ArrayList<>(m.values()));
    }

    private static void reg(Map<String, ItemDef> m, ItemDef d) {
        if (m.containsKey(d.id)) throw new IllegalStateException("Trùng id craft: " + d.id);
        m.put(d.id, d);
    }

    public static ItemDef find(String id) {
        return id == null ? null : BY_ID.get(id.toLowerCase(Locale.ROOT));
    }

    public static List<ItemDef> all() { return ALL; }

    public static Island island(String id) {
        return id == null ? null : ISLAND_BY_ID.get(id);
    }

    public static List<ItemDef> inGroup(String groupId) {
        List<ItemDef> out = new ArrayList<>();
        if (groupId == null) return out;
        for (ItemDef d : ALL) if (groupId.equals(d.group)) out.add(d);
        return out;
    }

    /** 8 món Tổng Hợp + 6 món × 5 Đảo + 4 món Sự Kiện = 42 món. */
    public static Map<String, List<ItemDef>> byGroup() {
        Map<String, List<ItemDef>> m = new LinkedHashMap<>();
        m.put(GROUP_GENERAL, inGroup(GROUP_GENERAL));
        for (Island i : ISLANDS) m.put(i.id, inGroup(i.id));
        m.put(GROUP_EVENT, inGroup(GROUP_EVENT));
        return m;
    }
}
