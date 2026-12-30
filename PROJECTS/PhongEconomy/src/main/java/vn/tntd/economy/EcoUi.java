package vn.tntd.economy;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import vn.aphongvn.phong.api.TextStyle;

import java.util.ArrayList;
import java.util.List;

/** Tiện ích hiển thị tiền tệ "Linh Thạch" + icon GUI tương thích đa phiên bản. */
public final class EcoUi {
    private EcoUi() {}

    public static String currencyName() {
        return "Linh Thạch";
    }

    public static String money(int amount) {
        return CurrencyFormat.formatModal(amount);
    }

    public static Material material(String... names) {
        for (String n : names) {
            try { return Material.valueOf(n); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongEconomy/src/main/java/vn/tntd/economy/EcoUi.java", ignored); }
        }
        return Material.STONE;
    }

    public static ItemStack icon(Material mat, String name, List<String> loreLines) {
        ItemStack it = new ItemStack(mat);
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            meta.displayName(TextStyle.plainStyle(Component.text(name)));
            List<Component> lore = new ArrayList<>();
            if (loreLines != null) {
                for (String s : loreLines) lore.add(TextStyle.plainStyle(Component.text(s == null ? "" : s)));
            }
            vn.aphongvn.phong.api.TextStyle.setWrappedLore(meta, lore);
            it.setItemMeta(meta);
        }
        return it;
    }

    public static ItemStack pane(Material mat) {
        return icon(mat, " ", List.of());
    }

    public static ItemStack displayItem(ItemStack stack, int amount) {
        if (stack == null) return pane(Material.GRAY_STAINED_GLASS_PANE);
        ItemStack copy = stack.clone();
        copy.setAmount(Math.max(1, Math.min(64, amount)));
        return copy;
    }
}
