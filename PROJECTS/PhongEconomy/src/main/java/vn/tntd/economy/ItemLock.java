package vn.tntd.economy;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

/**
 * Khóa đồ (/khoa) + Soulbound — IDEA-0718, IDEA-0699.
 * Đồ đã khóa hoặc soulbound không thể bán chợ, trade, ném, phân giải hay chế tạo tiêu hao.
 */
public final class ItemLock {

    public static final String KEY_LOCKED = "phong_eco_locked";
    public static final String KEY_SOULBOUND = "phong_eco_soulbound";

    private ItemLock() {}

    public static boolean isLocked(ItemStack it) {
        try {
            if (it == null || it.getItemMeta() == null) return false;
            return it.getItemMeta().getPersistentDataContainer().has(
                    new NamespacedKey("phongeconomy", KEY_LOCKED), PersistentDataType.BYTE);
        } catch (Throwable ignored) { return false; }
    }

    public static boolean isSoulbound(ItemStack it) {
        try {
            if (it == null || it.getItemMeta() == null) return false;
            return it.getItemMeta().getPersistentDataContainer().has(
                    new NamespacedKey("phongeconomy", KEY_SOULBOUND), PersistentDataType.BYTE);
        } catch (Throwable ignored) { return false; }
    }

    public static boolean isBlocked(ItemStack it) {
        return isLocked(it) || isSoulbound(it);
    }

    public static void setLocked(ItemStack it, boolean locked) {
        try {
            if (it == null || it.getItemMeta() == null) return;
            ItemMeta meta = it.getItemMeta();
            NamespacedKey key = new NamespacedKey("phongeconomy", KEY_LOCKED);
            if (locked) meta.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
            else meta.getPersistentDataContainer().remove(key);
            it.setItemMeta(meta);
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongEconomy/src/main/java/vn/tntd/economy/ItemLock.java", ignored); }
    }

    public static void setSoulbound(ItemStack it, boolean soulbound) {
        try {
            if (it == null || it.getItemMeta() == null) return;
            ItemMeta meta = it.getItemMeta();
            NamespacedKey key = new NamespacedKey("phongeconomy", KEY_SOULBOUND);
            if (soulbound) meta.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
            else meta.getPersistentDataContainer().remove(key);
            it.setItemMeta(meta);
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongEconomy/src/main/java/vn/tntd/economy/ItemLock.java", ignored); }
    }
}
