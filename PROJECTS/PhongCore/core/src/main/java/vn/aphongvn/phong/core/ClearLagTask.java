package vn.aphongvn.phong.core;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import vn.aphongvn.phong.api.TextStyle;

/**
 * ClearLagTask (P48) — dọn vật phẩm rơi, mũi tên, orbs theo chu kỳ cấu hình (mặc định 600s).
 * Tự cảnh báo trước 10 giây; tôn trọng vật phẩm có PDC tntd:* (chừa đồ custom) nếu cấu hình.
 */
public final class ClearLagTask {

    private final PhongCore plugin;
    private long tickCtr = 0;
    private boolean warned = false;

    public ClearLagTask(PhongCore plugin) {
        this.plugin = plugin;
    }

    public void start() {
        // Tick mỗi 20 ticks (1 giây)
        Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 200L, 20L);
    }

    private void tick() {
        try {
            if (!plugin.getConfig().getBoolean("clearlag.enabled", true)) return;
            long intervalSec = Math.max(60L, plugin.getConfig().getLong("clearlag.interval-seconds", 600L));
            long warnSec = Math.max(3L, plugin.getConfig().getLong("clearlag.warn-seconds", 10L));
            tickCtr++;
            long remaining = intervalSec - (tickCtr % intervalSec);
            if (remaining == warnSec && !warned) {
                warned = true;
                Bukkit.broadcast(TextStyle.legacy("§8[§bTNTD§8] §e⚠ ClearLag: vật phẩm rơi sẽ được dọn trong §c" + warnSec + " giây§e!"));
            }
            if (tickCtr % intervalSec == 0L) {
                warned = false;
                int removed = 0;
                boolean keepTntd = plugin.getConfig().getBoolean("clearlag.keep-custom-items", true);
                for (World w : Bukkit.getWorlds()) {
                    for (Entity e : w.getEntities()) {
                        if (e instanceof Item it) {
                            if (keepTntd && isCustomItem(it.getItemStack())) continue;
                            it.remove();
                            removed++;
                        } else if (e.getType().name().equals("ARROW") || e.getType().name().equals("EXPERIENCE_ORB")) {
                            e.remove();
                            removed++;
                        }
                    }
                }
                Bukkit.broadcast(TextStyle.legacy("§8[§bTNTD§8] §a✔ ClearLag đã dọn §e" + removed + " §avật phẩm rơi."));
            }
            // Cảnh báo quá nhiều entity một khu vực
            if (tickCtr % 60 == 0L) {
                int maxEnt = plugin.getConfig().getInt("clearlag.max-entities-warn", 2000);
                for (World w : Bukkit.getWorlds()) {
                    int n = w.getEntities().size();
                    if (n > maxEnt) {
                        plugin.getLogger().warning("[ClearLag] Thế giới " + w.getName() + " có " + n + " entity (> " + maxEnt + ")");
                    }
                }
            }
        } catch (Throwable ignored) { }
    }

    private boolean isCustomItem(ItemStack it) {
        if (it == null || it.getItemMeta() == null) return false;
        try {
            var pdc = it.getItemMeta().getPersistentDataContainer();
            for (var k : pdc.getKeys()) if ("tntd".equals(k.getNamespace())) return true;
            for (var k : pdc.getKeys()) if ("phongcraft".equals(k.getNamespace()) || "phongskills".equals(k.getNamespace()) || "phongrpg".equals(k.getNamespace())) return true;
        } catch (Throwable ignored) { }
        return false;
    }
}
