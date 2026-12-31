package vn.aphongvn.phong.api;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Locale;

/**
 * Gắn custom item model (Paper 1.21.4+ DataComponent api: ItemMeta#setItemModel) vào vật phẩm
 * để Resource Pack namespace tntd hiển thị icon/vũ khí custom thay texture vanilla.
 * Dùng reflection để vẫn biên dịch trên paper-api 1.16.5 và chạy an toàn trên server cũ.
 */
public final class ItemModelUtil {

    private ItemModelUtil() {}

    /** Gắn item_model tntd:<modelId> nếu server hỗ trợ; trả true nếu gắn thành công. */
    public static boolean apply(ItemStack item, String modelId) {
        if (item == null || modelId == null || modelId.isBlank()) return false;
        try {
            ItemMeta meta = item.getItemMeta();
            if (meta == null) return false;
            // Dùng interface công khai lúc chạy (Paper 1.21.4+) thay vì lớp implementation
            // (CraftMetaItem không public → Method.invoke trên impl class thất bại trên Java 25).
            Class<?> runtimeMeta = Class.forName("org.bukkit.inventory.meta.ItemMeta");
            runtimeMeta.getMethod("setItemModel", NamespacedKey.class)
                    .invoke(meta, new NamespacedKey("tntd", modelId));
            item.setItemMeta(meta);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Tên item model nguyên liệu trong pack: mat_<id chữ thường>. */
    public static String materialModel(String materialId) {
        if (materialId == null || materialId.isBlank()) return "";
        return "mat_" + materialId.toLowerCase(Locale.ROOT);
    }

    /** Tên item model kỹ năng riêng (không dùng công cụ đào mỏ) — tránh liên lụy hồi chiêu mine. */
    public static String linhBaiModel(int zeroBasedIdx) {
        switch (Math.max(0, Math.min(3, zeroBasedIdx))) {
            case 0: return "skill_slot_1";
            case 1: return "skill_slot_2";
            case 2: return "skill_slot_3";
            default: return "skill_slot_4";
        }
    }

    /** Tên item model vũ khí cờ độc lập theo ải (0 = mặc định, 1..5 = 5 cõi). */
    public static String flagWeaponModel(String tierOrId) {
        if (tierOrId == null || tierOrId.isBlank()) return "flag_weapon_default";
        String k = tierOrId.toLowerCase(Locale.ROOT);
        if (k.contains("nhs") || k.contains("hoa_qua") || k.contains("hoaquason")) return "flag_weapon_hoaquason";
        if (k.contains("lhc") || k.contains("long_cung") || k.contains("longcung")) return "flag_weapon_longcung";
        if (k.contains("hds") || k.contains("dia_phu") || k.contains("diaphu")) return "flag_weapon_diaphu";
        if (k.contains("hbc") || k.contains("thien_dinh") || k.contains("thiendinh")) return "flag_weapon_thiendinh";
        if (k.contains("ump") || k.contains("tay_thien") || k.contains("taythien")) return "flag_weapon_taythien";
        return "flag_weapon_default";
    }

    /** Tên item model vũ khí gốc (chưa tính cường hóa) theo tên tướng; rỗng nếu không khớp. */
    public static String weaponBase(String hero) {
        if (hero == null) return "";
        switch (hero.trim()) {
            case "Tôn Ngộ Không": return "wpn_ruyi_jingu_bang";
            case "Trư Bát Giới": return "wpn_dinh_ba";
            case "Thái Thượng Lão Quân": return "wpn_bat_qua_lo";
            case "Dương Ngọc Hoàn": return "wpn_lua_nghe_thuong";
            case "Phi Thiên": return "wpn_ty_ba";
            case "Hàng Ma": return "wpn_hang_ma_truong";
            case "Như Lai": return "wpn_kim_lien";
            case "Bạch Cốt Phu Nhân": return "wpn_cot_trao";
            case "Lục Nhĩ Mĩ Hầu": return "wpn_thiet_bong";
            case "Đường Tam Tạng": return "wpn_tich_truong";
            case "Dao Trì Kim Mẫu": return "wpn_ngoc_nhu_y";
            case "Đấu Chiến Thắng Phật": return "wpn_buu_xu";
            case "Quan Thế Âm Bồ Tát": return "wpn_duong_chi";
            case "Na Tra": return "wpn_hoa_tiem_thuong";
            case "Ngưu Ma Vương": return "wpn_hon_nguyen_con";
            case "Cửu Thiên Thần Nữ": return "wpn_cuu_tieu_cam";
            case "Sa Ngộ Tịnh": return "wpn_hang_yeu_truong";
            case "Vạn Thánh Long Vương": return "wpn_long_nha";
            case "Vạn Thánh Công Chúa": return "wpn_thanh_quang";
            case "Nhị Lang Thần Dương Tiễn": return "wpn_tam_tiem_dao";
            case "Bạch Long Mã Tiểu Bạch": return "wpn_bach_long_ky";
            case "Thiết Phiến Công Chúa": return "wpn_ba_tieu_quat";
            case "Hồng Hài Nhi": return "wpn_hong_hai_thuong";
            case "Trấn Nguyên Tử Đại Tiên": return "wpn_phat_tran_dia_tien";
            case "Thái Bạch Kim Tinh": return "wpn_kim_bang";
            case "Ngọc Hoàng Đại Đế": return "wpn_ngoc_khue";
            case "Thác Tháp Lý Thiên Vương": return "wpn_kim_lung_thap";
            case "Diêm La Vương": return "wpn_phan_quan_but";
            case "Địa Tạng Vương Bồ Tát": return "wpn_minh_chau_truong";
            case "Hạo Thiên Khuyển": return "wpn_hao_thien_khuyen";
            default: return "";
        }
    }

    /** Tên model 3D boss BetterModel theo id boss (khớp plugins/BetterModel/models/tntd_boss_*.bbmodel). */
    public static String bossModel(String bossId) {
        if (bossId == null) return "";
        switch (bossId.trim()) {
            case "HonTheMaVuong": return "tntd_boss_honthe_mavuong";
            case "DaLong": return "tntd_boss_dalong";
            case "HacBachVoThuong": return "tntd_boss_hacbach_vothuong";
            case "CuLinhThan": return "tntd_boss_culinhthan";
            case "DaiBangKimSiDieu": return "tntd_boss_daibang_kimsidieu";
            default: return "tntd_boss_honthe_mavuong";
        }
    }

    /** Gắn cooldown_group riêng trên Paper 1.21.2+ để hồi chiêu không ảnh hưởng item cùng Material. */
    public static boolean applyCooldownGroup(ItemStack item, String groupKey) {
        if (item == null || groupKey == null || groupKey.isBlank()) return false;
        try {
            ItemMeta meta = item.getItemMeta();
            if (meta == null) return false;
            // Paper 1.21.11: ItemMeta#getUseCooldown() trả org.bukkit.inventory.meta.components.UseCooldownComponent
            Object comp;
            try {
                comp = org.bukkit.inventory.meta.ItemMeta.class.getMethod("getUseCooldown").invoke(meta);
            } catch (Throwable t) { return false; }
            if (comp == null) return false;
            NamespacedKey key = new NamespacedKey("tntd", groupKey);
            try {
                comp.getClass().getMethod("setCooldownGroup", NamespacedKey.class).invoke(comp, key);
                org.bukkit.inventory.meta.ItemMeta.class.getMethod("setUseCooldown",
                        Class.forName("org.bukkit.inventory.meta.components.UseCooldownComponent")).invoke(meta, comp);
                item.setItemMeta(meta);
                return true;
            } catch (Throwable t) {
                // fallback: builder API UseCooldown.useCooldown(float).cooldownGroup(Key)
                try {
                    Class<?> cls = Class.forName("io.papermc.paper.datacomponent.item.UseCooldown");
                    Object builder = cls.getMethod("useCooldown", float.class).invoke(null, 1.0f);
                    builder.getClass().getMethod("cooldownGroup", net.kyori.adventure.key.Key.class)
                            .invoke(builder, net.kyori.adventure.key.Key.key("tntd:" + groupKey));
                    Object cd = builder.getClass().getMethod("build").invoke(builder);
                    org.bukkit.inventory.meta.ItemMeta.class.getMethod("setUseCooldown", cls).invoke(meta, cd);
                    item.setItemMeta(meta);
                    return true;
                } catch (Throwable t2) { return false; }
            }
        } catch (Throwable ignored) { }
        return false;
    }

    /** Tên item model vũ khí theo tướng + cấp cường hóa (0, +5, +9 dùng biến thể glow). */
    public static String weaponModel(String hero, int enhanceLevel) {
        String base = weaponBase(hero);
        if (base.isEmpty()) return "";
        if (enhanceLevel >= 9) return base + "_t9";
        if (enhanceLevel >= 5) return base + "_t5";
        return base;
    }
}
