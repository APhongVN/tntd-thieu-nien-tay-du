package vn.aphongvn.phong.api;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;

import java.util.Locale;
import java.util.Set;

/**
 * PluginItemPolicy — chính sách vật phẩm plugin cho Shop/Auction (Gate B).
 * - Chặn tuyệt đối mọi item custom PDC namespace tntd/phong* khỏi cửa hàng NPC (EconomyShopGUI).
 * - Chặn đồ khóa /lock (phong_eco_locked), soulbound/Công Đức (phong_eco_soulbound) khỏi chợ/AH.
 * Có hàm thuần nhận boolean/namespace để test không cần Bukkit runtime.
 */
public final class PluginItemPolicy {

    private PluginItemPolicy() {}

    /** Namespace PDC thuộc hệ thống Thiếu Niên Tây Du. */
    public static final Set<String> TNTD_NAMESPACES = Set.of(
            "tntd", "phongcraft", "phongskills", "phongeconomy", "phongcore", "phongrpg", "phongworld"
    );

    /** Khóa PDC đánh dấu đồ khóa / soulbound của PhongEconomy. */
    public static final Set<String> LOCK_KEYS = Set.of("phong_eco_locked", "phong_eco_soulbound");

    /** Chuỗi lore gợi ý tiền tệ soulbound Công Đức — không bao giờ được đăng chợ. */
    public static final String MERIT_LORE_MARK = "Công Đức";

    public static boolean isTntdNamespace(String ns) {
        return ns != null && TNTD_NAMESPACES.contains(ns.toLowerCase(Locale.ROOT));
    }

    public static boolean isTntdKey(String ns, String key) {
        if (key == null) return false;
        String k = key.toLowerCase(Locale.ROOT);
        if (isTntdNamespace(ns)) return true;
        return k.contains("phong_item") || k.contains("phong_enhance") || k.contains("enh_pity")
                || k.contains("enh_ward") || k.contains("phong_weapon") || k.contains("phong_eco_");
    }

    public static boolean isLockKey(String ns, String key) {
        if (key == null) return false;
        String k = key.toLowerCase(Locale.ROOT);
        if (LOCK_KEYS.contains(k)) return true;
        return k.contains("phong_eco_locked") || k.contains("phong_eco_soulbound");
    }

    /** Item có mang dấu hiệu custom của Thiếu Niên Tây Du không (PDC hoặc item_model tntd). */
    public static boolean isTntdCustom(ItemStack it) {
        if (it == null || it.getItemMeta() == null) return false;
        ItemMeta meta = it.getItemMeta();
        if (hasTntdPdc(meta)) return true;
        try {
            Object model = meta.getClass().getMethod("getItemModel").invoke(meta);
            if (model instanceof NamespacedKey k) {
                return "tntd".equalsIgnoreCase(k.getNamespace());
            }
        } catch (Throwable ignored) { /* phiên bản cũ không có item_model */ }
        return false;
    }

    /** Đồ đã khóa (/lock) hoặc soulbound/Công Đức. */
    public static boolean isEconomyBlocked(ItemStack it) {
        if (it == null || it.getItemMeta() == null) return false;
        return hasLockPdc(it.getItemMeta());
    }

    /** Chặn cứng khỏi cửa hàng NPC: mọi item custom tntd, có PDC bất kỳ, tên/lore/enchant/CMD riêng, khóa/soulbound. */
    public static boolean isBlockedFromShopSell(ItemStack it) {
        if (it == null || it.getType().isAir()) return false;
        ItemMeta meta = it.getItemMeta();
        if (meta == null) return false;
        if (isTntdCustom(it) || isEconomyBlocked(it)) return true;
        if (!meta.getPersistentDataContainer().isEmpty()) return true;
        if (meta.hasDisplayName() || meta.hasLore() || !meta.getEnchants().isEmpty()) return true;
        try {
            if (Boolean.TRUE.equals(meta.getClass().getMethod("hasCustomModelData").invoke(meta))) return true;
        } catch (Throwable ignored) { /* cũ không hỗ trợ */ }
        return false;
    }

    /** Được phép đăng chợ người chơi nếu không khóa/soulbound/Công Đức/linh bài chiến đấu. */
    public static boolean isBlockedFromAuction(ItemStack it) {
        if (it == null || it.getType().isAir()) return false;
        if (isEconomyBlocked(it)) return true;
        if (isLinhBaiOrHeroWeapon(it)) return true;
        ItemMeta meta = it.getItemMeta();
        if (meta != null && meta.hasLore()) {
            for (net.kyori.adventure.text.Component c : meta.lore()) {
                String plain = net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer
                        .legacySection().serialize(c);
                if (plain != null && plain.contains(MERIT_LORE_MARK)) return true;
            }
        }
        return false;
    }

    /** Linh Bài / vũ khí tướng đang dùng không được đăng chợ (22_ §3). */
    public static boolean isLinhBaiOrHeroWeapon(ItemStack it) {
        if (it == null || it.getItemMeta() == null) return false;
        PersistentDataContainer pdc = it.getItemMeta().getPersistentDataContainer();
        for (NamespacedKey k : pdc.getKeys()) {
            String ns = k.getNamespace().toLowerCase(Locale.ROOT);
            String key = k.getKey().toLowerCase(Locale.ROOT);
            boolean skillNs = "phongskills".equals(ns) || "phongrpg".equals(ns);
            if (skillNs && (key.contains("phong_weapon") || key.contains("skill") || key.contains("linh_bai")
                    || key.contains("linhbai") || key.contains("hero_token") || key.contains("hero_locked")
                    || key.contains("la_ban"))) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasTntdPdc(ItemMeta meta) {
        try {
            for (NamespacedKey k : meta.getPersistentDataContainer().getKeys()) {
                if (isTntdKey(k.getNamespace(), k.getKey())) return true;
            }
        } catch (Throwable ignored) { /* PDC lỗi → không coi custom */ }
        return false;
    }

    private static boolean hasLockPdc(ItemMeta meta) {
        try {
            for (NamespacedKey k : meta.getPersistentDataContainer().getKeys()) {
                if (isLockKey(k.getNamespace(), k.getKey())) return true;
            }
        } catch (Throwable ignored) { /* bỏ qua */ }
        return false;
    }
}
