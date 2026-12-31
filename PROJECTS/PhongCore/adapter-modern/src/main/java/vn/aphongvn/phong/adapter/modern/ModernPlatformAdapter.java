package vn.aphongvn.phong.adapter.modern;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Score;
import vn.aphongvn.phong.api.PlatformAdapter;
import vn.aphongvn.phong.api.TextStyle;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Adapter cho Paper 1.21.11 (Java 21+).
 * Dùng tên particle/attribute mới và Score.customName cho sidebar.
 */
public final class ModernPlatformAdapter implements PlatformAdapter {

    private final String version;
    private final boolean itemDisplay;

    public ModernPlatformAdapter() {
        this.version = Bukkit.getBukkitVersion() == null ? "unknown" : Bukkit.getBukkitVersion();
        boolean has = false;
        try {
            Class.forName("org.bukkit.entity.ItemDisplay");
            has = true;
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongCore/adapter-modern/src/main/java/vn/aphongvn/phong/adapter/modern/ModernPlatformAdapter.java", ignored); }
        this.itemDisplay = has;
    }

    @Override public String name() { return "modern-1.21"; }

    @Override public boolean hasItemDisplay() { return itemDisplay; }

    @Override public String serverVersion() { return version; }

    @Override
    public void sendMessage(Player player, Component component) {
        player.sendMessage(TextStyle.plainStyle(component));
    }

    @Override
    public void playSound(Player player, String soundKey, float volume, float pitch) {
        try {
            Sound s = resolveSound(soundKey);
            if (s != null) {
                player.playSound(player.getLocation(), s, volume, pitch);
            } else {
                player.playSound(player.getLocation(), legacySoundName(soundKey), volume, pitch);
            }
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongCore/adapter-modern/src/main/java/vn/aphongvn/phong/adapter/modern/ModernPlatformAdapter.java", ignored); }
    }

    @Override
    public void spawnParticle(Player player, Location loc, String particleKey, int count,
                              double ox, double oy, double oz, double speed) {
        try {
            Particle p = resolveParticle(particleKey);
            if (p != null && loc.getWorld() != null) {
                player.spawnParticle(p, loc, Math.max(0, count), ox, oy, oz, speed);
            }
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongCore/adapter-modern/src/main/java/vn/aphongvn/phong/adapter/modern/ModernPlatformAdapter.java", ignored); }
    }

    @Override
    public void sendTitle(Player player, String title, String subtitle, int fadeIn, int stay, int fadeOut) {
        player.sendTitle(title == null ? "" : title, subtitle == null ? "" : subtitle, fadeIn, stay, fadeOut);
    }

    @Override
    public void setItemDisplayName(ItemStack item, Component name) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(TextStyle.plainStyle(name));
            item.setItemMeta(meta);
        }
    }

    @Override
    public void setItemLore(ItemStack item, List<Component> lore) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            List<Component> safe = new ArrayList<>();
            if (lore != null) {
                for (Component c : lore) safe.add(TextStyle.plainStyle(c));
            }
            vn.aphongvn.phong.api.TextStyle.setWrappedLore(meta, safe);
            item.setItemMeta(meta);
        }
    }

    @Override
    public Particle resolveParticle(String key) {
        String k = key == null ? "" : key.toUpperCase();
        String mapped;
        switch (k) {
            case "DUST": mapped = "DUST"; break;
            case "TOTEM": mapped = "TOTEM_OF_UNDYING"; break;
            case "SMOKE": mapped = "SMOKE"; break;
            case "CRIT": mapped = "CRIT"; break;
            case "FLAME": mapped = "FLAME"; break;
            case "HEART": mapped = "HEART"; break;
            case "END_ROD": mapped = "END_ROD"; break;
            case "SWEEP": mapped = "SWEEP_ATTACK"; break;
            case "NOTE": mapped = "NOTE"; break;
            case "ENCHANT": mapped = "ENCHANT"; break;
            case "SOUL": mapped = "SOUL"; break;
            case "FLASH": mapped = "FLASH"; break;
            case "EXPLOSION": mapped = "EXPLOSION"; break;
            case "HAPPY_VILLAGER": mapped = "HAPPY_VILLAGER"; break;
            default: mapped = k;
        }
        try {
            return Particle.valueOf(mapped);
        } catch (Throwable t) {
            try { return Particle.valueOf(k); } catch (Throwable ignored) { return null; }
        }
    }

    @Override
    public Sound resolveSound(String key) {
        String k = key == null ? "" : key.toUpperCase();
        try {
            return Sound.valueOf(k);
        } catch (Throwable t) {
            return null;
        }
    }

    private static String legacySoundName(String key) {
        switch (key == null ? "" : key.toUpperCase()) {
            case "UI_BUTTON_CLICK": return "ui.button.click";
            case "ENTITY_VILLAGER_NO": return "entity.villager.no";
            case "ENTITY_PLAYER_LEVELUP": return "entity.player.levelup";
            case "UI_TOAST_CHALLENGE_COMPLETE": return "ui.toast.challenge_complete";
            case "BLOCK_ANVIL_LAND": return "block.anvil.land";
            default: return key == null ? "" : key.toLowerCase().replace('_', '.');
        }
    }

    // ---------- Attributes ----------

    private static Attribute attribute(String logical) {
        String enumName;
        switch (logical) {
            case "max_health": enumName = "MAX_HEALTH"; break;
            case "attack_damage": enumName = "ATTACK_DAMAGE"; break;
            case "movement_speed": enumName = "MOVEMENT_SPEED"; break;
            default: enumName = logical.toUpperCase();
        }
        try {
            return Attribute.valueOf(enumName);
        } catch (Throwable t) {
            // 1.20.5 - 1.21.2 còn tên GENERIC_*
            try { return Attribute.valueOf("GENERIC_" + enumName); } catch (Throwable ignored) { return null; }
        }
    }

    @Override
    public double getMaxHealthBase(LivingEntity entity) {
        Attribute a = attribute("max_health");
        if (a == null) return 20.0;
        AttributeInstance inst = entity.getAttribute(a);
        return inst == null ? 20.0 : inst.getBaseValue();
    }

    @Override
    public void setMaxHealthBase(LivingEntity entity, double value) {
        Attribute a = attribute("max_health");
        if (a == null) return;
        AttributeInstance inst = entity.getAttribute(a);
        if (inst != null) inst.setBaseValue(value);
    }

    @Override
    public void setKeyedAttributeModifier(LivingEntity entity, String attributeName, String key,
                                          double amount, int operation) {
        Attribute a = attribute(attributeName);
        if (a == null) return;
        AttributeInstance inst = entity.getAttribute(a);
        if (inst == null) return;
        removeKeyedAttributeModifier(entity, attributeName, key);
        AttributeModifier.Operation op;
        switch (operation) {
            case 1: op = AttributeModifier.Operation.ADD_SCALAR; break;
            case 2: op = AttributeModifier.Operation.MULTIPLY_SCALAR_1; break;
            default: op = AttributeModifier.Operation.ADD_NUMBER; break;
        }
        try {
            org.bukkit.NamespacedKey nsKey = new org.bukkit.NamespacedKey("phong", sanitizeKey(key));
            inst.addModifier(new AttributeModifier(nsKey, amount, op));
        } catch (Throwable t) {
            // Fallback 1.20.5-1.21.2/UUID
            UUID uuid = UUID.nameUUIDFromBytes(("phong:" + attributeName + ":" + key).getBytes(StandardCharsets.UTF_8));
            inst.addModifier(new AttributeModifier(uuid, key, amount, op));
        }
    }

    @Override
    public void removeKeyedAttributeModifier(LivingEntity entity, String attributeName, String key) {
        Attribute a = attribute(attributeName);
        if (a == null) return;
        AttributeInstance inst = entity.getAttribute(a);
        if (inst == null) return;
        try {
            org.bukkit.NamespacedKey nsKey = new org.bukkit.NamespacedKey("phong", sanitizeKey(key));
            if (inst.getModifier(nsKey) != null) {
                inst.removeModifier(nsKey);
                return;
            }
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongCore/adapter-modern/src/main/java/vn/aphongvn/phong/adapter/modern/ModernPlatformAdapter.java", ignored); }
        UUID uuid = UUID.nameUUIDFromBytes(("phong:" + attributeName + ":" + key).getBytes(StandardCharsets.UTF_8));
        for (AttributeModifier m : new ArrayList<>(inst.getModifiers())) {
            if (m.getUniqueId().equals(uuid) || key.equals(m.getName())) {
                try { inst.removeModifier(m); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongCore/adapter-modern/src/main/java/vn/aphongvn/phong/adapter/modern/ModernPlatformAdapter.java", ignored); }
            }
        }
    }

    @Override
    public void clearKeyedAttributeModifiers(LivingEntity entity, String attributeName, String prefix) {
        Attribute a = attribute(attributeName);
        if (a == null) return;
        AttributeInstance inst = entity.getAttribute(a);
        if (inst == null) return;
        for (AttributeModifier m : new ArrayList<>(inst.getModifiers())) {
            String name = null;
            try {
                org.bukkit.NamespacedKey k = m.getKey();
                name = k == null ? null : k.getKey();
            } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongCore/adapter-modern/src/main/java/vn/aphongvn/phong/adapter/modern/ModernPlatformAdapter.java", ignored); }
            if (name == null) name = m.getName();
            if (name != null && name.startsWith(prefix)) {
                try { inst.removeModifier(m); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongCore/adapter-modern/src/main/java/vn/aphongvn/phong/adapter/modern/ModernPlatformAdapter.java", ignored); }
            }
        }
    }

    private static String sanitizeKey(String key) {
        String s = key.toLowerCase().replaceAll("[^a-z0-9_.-]", "_");
        return s.isEmpty() ? "mod" : s;
    }

    @Override
    public void setScoreLine(Objective objective, String entry, int score, Component component) {
        Score sc = objective.getScore(entry);
        sc.setScore(score);
        // Giữ nguyên bold cho tiêu đề mục sidebar (P48) — component đã được làm sạch italic ở call-site.
        sc.customName(component);
    }
}
