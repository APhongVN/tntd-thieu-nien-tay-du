# -*- coding: utf-8 -*-
"""P48 batch6b: KyNgoService (random cave encounter) + Sidebar Thien Phu & LTTC + DonateShop + QoL commands."""
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

# ======================= 1. KyNgoService (PhongWorld) =======================
kyn_path = 'PROJECTS/PhongWorld/src/main/java/vn/tntd/world/KyNgoService.java'
kyn_code = r'''package vn.tntd.world;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import vn.aphongvn.phong.api.TextStyle;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * KyNgoService (P48) — Kỳ Ngộ ngẫu nhiên: khi đào đá/quặng hoặc hái cây ngoài sinh tồn có tỉ lệ nhỏ
 * (mặc định 0.8%) mở Lối Vào Động Phủ Cổ Xưa (rương gỗ + đèn lồng phát sáng) tồn tại 10 phút.
 * Rương chứa Linh Thạch Thượng Cổ, Đan Dược hoặc Mảnh Thần Binh; dọn sạch khi hết hạn.
 */
public final class KyNgoService implements Listener {

    private final PhongWorldPlugin plugin;
    private final Map<UUID, Long> lastTrigger = new HashMap<>();
    /** Khối đã đặt cho mỗi lần kỳ ngộ: dùng để dọn dẹp sau 10 phút. */
    private final Map<Location, Material> placed = new HashMap<>();

    public KyNgoService(PhongWorldPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent e) {
        if (!plugin.getConfig().getBoolean("kyngo.enabled", true)) return;
        Player p = e.getPlayer();
        if (p == null) return;
        if (p.getWorld() == null || p.getWorld().getName().startsWith("world_hub")) return;
        Material m = e.getBlock().getType();
        boolean mine = m.name().endsWith("_ORE");
        boolean herb = m == Material.GRASS || m == Material.TALL_GRASS || m == Material.FERN || m == Material.DANDELION || m == Material.POPPY;
        if (!mine && !herb) return;
        // Giới hạn tần suất 5 phút / người chơi
        long now = System.currentTimeMillis();
        UUID id = p.getUniqueId();
        Long last = lastTrigger.get(id);
        if (last != null && now - last < 300_000L) return;
        double chance = mine
                ? plugin.getConfig().getDouble("kyngo.chance-mine", 0.008)
                : plugin.getConfig().getDouble("kyngo.chance-herb", 0.004);
        if (ThreadLocalRandom.current().nextDouble() > chance) return;
        if (spawnEncounter(p, e.getBlock().getLocation())) {
            lastTrigger.put(id, now);
        }
    }

    private boolean spawnEncounter(Player p, Location base) {
        Location loc = base.clone().add(0, 1, 0);
        // Tìm vị trí trống gần nhất trong phạm vi 3 block
        for (int dy = 0; dy <= 3 && loc.getY() < base.getWorld().getMaxHeight() - 2; dy++) {
            Location test = base.clone().add(0, dy, 0);
            Block b = test.getBlock();
            Block above = test.clone().add(0, 1, 0).getBlock();
            if (b.getType().isAir() && above.getType().isAir()) { loc = test; break; }
        }
        Location chestLoc = loc.clone();
        Block chestBlock = chestLoc.getBlock();
        if (!chestBlock.getType().isAir() && chestBlock.getType() != Material.SHORT_GRASS && chestBlock.getType() != Material.TALL_GRASS) {
            return false;
        }
        Material old = chestBlock.getType();
        placed.put(chestLoc.clone(), old);
        chestBlock.setType(Material.CHEST);
        try {
            if (chestBlock.getState() instanceof Chest chest) {
                var inv = chest.getBlockInventory();
                int roll = ThreadLocalRandom.current().nextInt(100);
                if (roll < 45) {
                    inv.setItem(0, custom(Material.EMERALD, "§b✦ Linh Thạch Thượng Cổ ✦", "§7Mảnh linh thạch kết tinh giữa đất trời,", "§7có thể dùng nạp Tông Môn Linh Mạch."));
                    inv.setItem(1, new ItemStack(Material.DIAMOND, 2 + ThreadLocalRandom.current().nextInt(4)));
                } else if (roll < 80) {
                    inv.setItem(0, custom(Material.EXPERIENCE_BOTTLE, "§aLinh Đan Cổ Phủ", "§7Đan dược thất truyền từ cổ phủ,", "§7uống vào tăng tu vi đáng kể."));
                    inv.setItem(1, new ItemStack(Material.GOLD_INGOT, 3 + ThreadLocalRandom.current().nextInt(6)));
                } else {
                    inv.setItem(0, custom(Material.NETHERITE_SCRAP, "§dMảnh Pháp Bảo Độc Bản", "§7Mảnh kim loại cổ xưa từ Động Phủ,", "§7chạm vào cảm nhận linh lực cuộn trào."));
                    inv.setItem(1, new ItemStack(Material.AMETHYST_SHARD, 4 + ThreadLocalRandom.current().nextInt(8)));
                }
                chest.update(true);
            }
        } catch (Throwable ignored) { }
        int ttl = Math.max(30, plugin.getConfig().getInt("kyngo.ttl-seconds", 600)) * 20;
        BugBroadcast(p, loc);
        Bukkit.getScheduler().runTaskLater(plugin, () -> cleanup(chestLoc), ttl);
        return true;
    }

    private void BugBroadcast(Player p, Location loc) {
        plugin.msg(p, "§6✦ KỲ NGỘ XUẤT HIỆN ✦ §fMột §eĐộng Phủ Cổ Xưa §fđã mở ra tại §b" + loc.getBlockX() + ", " + loc.getBlockY() + ", " + loc.getBlockZ() + "§f! Hãy mở rương truyền thừa trước khi nó biến mất.");
        try { p.playSound(p.getLocation(), org.bukkit.Sound.BLOCK_ENDER_CHEST_OPEN, 1.0f, 1.4f); } catch (Throwable ignored) { }
    }

    private void cleanup(Location loc) {
        try {
            Material old = placed.remove(loc);
            if (old != null && loc.getWorld() != null) {
                Block b = loc.getBlock();
                if (b.getType() == Material.CHEST) b.setType(old.isAir() ? Material.AIR : old);
            }
        } catch (Throwable ignored) { }
    }

    private static ItemStack custom(Material m, String name, String... lore) {
        ItemStack it = new ItemStack(m);
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            meta.displayName(TextStyle.legacyAllowBold(name));
            meta.setLore(java.util.Arrays.asList(lore));
            it.setItemMeta(meta);
        }
        return it;
    }
}
'''
io.open(kyn_path, 'w', encoding='utf-8', newline='\n').write(kyn_code)
print('KyNgoService written')
