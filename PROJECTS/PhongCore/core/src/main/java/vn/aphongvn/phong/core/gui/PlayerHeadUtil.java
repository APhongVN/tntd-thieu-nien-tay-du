package vn.aphongvn.phong.core.gui;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import vn.aphongvn.phong.api.TextStyle;

import java.util.ArrayList;
import java.util.List;

/** Helper tạo đầu người chơi (PLAYER_HEAD) có tên + lore tiếng Việt, không bold/italic. */
public final class PlayerHeadUtil {

    private PlayerHeadUtil() {}

    public static ItemStack head(Player owner, String name, List<String> loreLines) {
        if (owner != null) {
            try {
                var r = owner.getClass().getMethod("getPlayerProfile").invoke(owner);
                if (r != null) return headFromProfile(r, name, loreLines);
            } catch (Throwable ignored) { /* thử SkullMeta.setOwningPlayer */ }
        }
        ItemStack it = new ItemStack(Material.PLAYER_HEAD);
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            if (meta instanceof SkullMeta skull && owner != null) {
                try { skull.setOwningPlayer(owner); } catch (Throwable ignored) {}
            }
            meta.displayName(TextStyle.legacy(name));
            List<Component> lore = new ArrayList<>();
            if (loreLines != null) for (String s : loreLines) if (s != null) lore.add(TextStyle.legacy(s));
            vn.aphongvn.phong.api.TextStyle.setWrappedLore(meta, lore);
            it.setItemMeta(meta);
        }
        return it;
    }

    /**
     * Tạo đầu người chơi (PLAYER_HEAD) cố định từ chuỗi texture Base64 bằng Paper PlayerProfile API.
     * Tuyệt đối không dùng setOwner(name) để tránh lỗi mất skin thành Steve/Alex.
     */
    public static ItemStack headFromBase64(String base64, String name, List<String> loreLines) {
        ItemStack it = new ItemStack(Material.PLAYER_HEAD);
        ItemMeta meta = it.getItemMeta();
        if (meta == null) return it;
        if (base64 != null && !base64.isBlank()) {
            try {
                Class<?> bukkitCls = org.bukkit.Bukkit.class;
                Object profile = bukkitCls.getMethod("createProfile", java.util.UUID.class)
                        .invoke(null, java.util.UUID.randomUUID());
                Class<?> propCls = Class.forName("com.destroystokyo.paper.profile.ProfileProperty");
                Object prop = propCls.getConstructor(String.class, String.class)
                        .newInstance("textures", base64.trim());
                profile.getClass().getMethod("setProperty", propCls).invoke(profile, prop);
                Class<?> profCls = Class.forName("org.bukkit.profile.PlayerProfile");
                org.bukkit.inventory.meta.SkullMeta.class.getMethod("setPlayerProfile", profCls).invoke(meta, profile);
            } catch (Throwable ignored) { /* fallback nếu server không hỗ trợ Paper profile API */ }
        }
        meta.displayName(TextStyle.legacy(name));
        List<Component> lore = new ArrayList<>();
        if (loreLines != null) for (String s : loreLines) if (s != null) lore.add(TextStyle.legacy(s));
        vn.aphongvn.phong.api.TextStyle.setWrappedLore(meta, lore);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack headFromProfile(Object profile, String name, List<String> loreLines) {
        ItemStack it = new ItemStack(Material.PLAYER_HEAD);
        ItemMeta meta = it.getItemMeta();
        if (meta == null) return it;
        try {
            Class<?> profCls = Class.forName("org.bukkit.profile.PlayerProfile");
            org.bukkit.inventory.meta.SkullMeta.class.getMethod("setPlayerProfile", profCls).invoke(meta, profile);
        } catch (Throwable ignored) { /* giữ đầu mặc định */ }
        meta.displayName(TextStyle.legacy(name));
        List<Component> lore = new ArrayList<>();
        if (loreLines != null) for (String s : loreLines) if (s != null) lore.add(TextStyle.legacy(s));
        vn.aphongvn.phong.api.TextStyle.setWrappedLore(meta, lore);
        it.setItemMeta(meta);
        return it;
    }
}
