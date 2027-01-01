package vn.aphongvn.phong.core.gui;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import vn.aphongvn.phong.api.MenuService;
import vn.aphongvn.phong.api.TextStyle;
import vn.aphongvn.phong.core.PhongCore;

import java.util.ArrayList;
import java.util.List;

/**
 * AdminPanelGui (/tntd admin) — bảng điều khiển nhanh cho Admin/Op.
 * Nút: +1000 Tu Vi, +10.000 Linh Thạch, Spawn Boss đầu tiên, Bật/Tắt PvP an toàn,
 * Reload config, Xem trạng thái Bot, Mở thông báo, Đóng.
 */
public final class AdminPanelGui {

    private final PhongCore plugin;

    public AdminPanelGui(PhongCore plugin) {
        this.plugin = plugin;
    }

    public void open(Player p) {
        if (plugin.menus() == null) { plugin.msg(p, "§cMenuService chưa sẵn sàng."); return; }
        BaseScreen base = new BaseScreen(plugin.menus());
        MenuService.Menu m = base.create("Bảng Quản Trị [TNTD]", 54);
        List<String> info = List.of(
                "§fNgười chơi online: §a" + Bukkit.getOnlinePlayers().size(),
                "§fPvP an toàn toàn cầu: §e" + pvpSafe(),
                "§fDB: §a" + (plugin.database() != null && plugin.database().isConnectionOk() ? "OK" : "LỖI"),
                "§7Bấm các nút bên dưới để thao tác nhanh"
        );
        m.getInventory().setItem(4, item(Material.NETHER_STAR, "§6✦ Bảng Quản Trị [TNTD] ✦", info));

        base.button( m, 20, item(Material.EXPERIENCE_BOTTLE, "§a⊕ Cấp +1000 Tu Vi", List.of("§7Cộng ngay 1000 tu vi cho chính bạn (Rpg)")), pl -> {
            try {
                var rpg = Bukkit.getPluginManager().getPlugin("PhongRpg");
                if (rpg != null) {
                    Object svc = rpg.getClass().getMethod("rpg").invoke(rpg);
                    svc.getClass().getMethod("addXp", Player.class, int.class, String.class).invoke(svc, pl, 1000, "admin_panel");
                    plugin.msg(pl, "§aĐã cấp +1000 Tu Vi.");
                } else plugin.msg(pl, "§cPhongRpg chưa chạy.");
            } catch (Throwable t) { plugin.msg(pl, "§cLỗi cấp tu vi: " + t.getMessage()); }
            open(pl);
        });

        base.button(m, 22, item(Material.EMERALD, "§a⊕ Cấp +10.000 Linh Thạch", List.of("§7Cộng 10,000 Linh Thạch cho chính bạn")), pl -> {
            if (plugin.economy() != null) {
                plugin.economy().deposit(pl.getUniqueId(), 10000, "admin_panel");
                plugin.msg(pl, "§aĐã cấp +10.000 Linh Thạch.");
            } else plugin.msg(pl, "§cEconomyService chưa sẵn sàng.");
            open(pl);
        });

        base.button(m, 24, item(Material.DRAGON_EGG, "§c⊕ Spawn Boss đầu tiên", List.of("§7Gọi boss đang có cấu hình đầu tiên")), pl -> {
            pl.closeInventory();
            try {
                var boss = Bukkit.getPluginManager().getPlugin("PhongBoss");
                if (boss != null) {
                    Object svc = boss.getClass().getMethod("boss").invoke(boss);
                    @SuppressWarnings("unchecked")
                    var defs = (java.util.Map<String, ?>) svc.getClass().getMethod("defs").invoke(svc);
                    if (!defs.isEmpty()) {
                        String first = defs.keySet().iterator().next();
                        String res = String.valueOf(svc.getClass().getMethod("spawn", String.class, boolean.class).invoke(svc, first, false));
                        plugin.msg(pl, "§eSpawn boss §f" + first + "§e: " + res);
                    } else plugin.msg(pl, "§7Chưa có định nghĩa boss.");
                } else plugin.msg(pl, "§cPhongBoss chưa chạy.");
            } catch (Throwable t) { plugin.msg(pl, "§cLỗi spawn boss: " + t.getMessage()); }
        });

        base.button(m, 28, item(Material.SHIELD, "§e↻ Bật/Tắt PvP an toàn", List.of("§7Hiện tại: §e" + pvpSafe(), "§7Bấm để đảo trạng thái §8(pvp.safe-zone-blocks-pvp)")), pl -> {
            try {
                var rpg = Bukkit.getPluginManager().getPlugin("PhongRpg");
                if (rpg != null) {
                    boolean cur = rpg.getConfig().getBoolean("pvp.safe-zone-blocks-pvp", true);
                    rpg.getConfig().set("pvp.safe-zone-blocks-pvp", !cur);
                    rpg.saveConfig();
                    plugin.msg(pl, "§aĐã đổi PvP an toàn toàn cầu: §e" + (!cur));
                }
            } catch (Throwable t) { plugin.msg(pl, "§cLỗi đổi PvP: " + t.getMessage()); }
            open(pl);
        });

        base.button(m, 30, item(Material.COMPARATOR, "§b✦ Reload config", List.of("§7Nạp lại config PhongCore")), pl -> {
            plugin.reloadConfig();
            plugin.msg(pl, "§aĐã reload config PhongCore.");
            open(pl);
        });

        base.button(m, 32, item(Material.ENDER_PEARL, "§b✦ Xem trạng thái Bot & Keys", List.of("§7Hiển thị số key, provider, KB")), pl -> {
            pl.closeInventory();
            pl.performCommand("bot keys health");
        });

        base.button(m, 34, item(Material.BELL, "§6✦ Phát thông báo", List.of("§7Dùng lệnh /thongbao <nội dung>")), pl -> {
            pl.closeInventory();
            plugin.msg(pl, "§eDùng: /thongbao <nội dung>");
        });

        base.button(m, 36, item(Material.VILLAGER_SPAWN_EGG, "§b✦ Quản Lý NPC", List.of("§7Dịch chuyển / đổi tên / đổi skin NPC (/npc)")), pl -> {
            pl.closeInventory();
            pl.performCommand("npc");
        });

        base.button(m, 38, item(Material.BLAZE_POWDER, "§e✦ Bật/Tắt VFX Giảm Tải", List.of("§7Đặt toàn server chế độ VFX LOW/MEDIUM", "§7Hiện tại: §e" + vfxMode())), pl -> {
            try {
                String cur = vfxMode();
                String next = "HIGH".equals(cur) ? "MEDIUM" : ("MEDIUM".equals(cur) ? "LOW" : "HIGH");
                plugin.getConfig().set("effects.global-mode", next);
                plugin.saveConfig();
                plugin.msg(pl, "§aĐã đặt VFX toàn server: §e" + next);
            } catch (Throwable t) { plugin.msg(pl, "§cLỗi đổi VFX: " + t.getMessage()); }
            open(pl);
        });

        base.button(m, 40, item(Material.CHEST, "§e✦ Khoá/Mở Giao Dịch & Chợ", List.of("§7Bật/tắt đóng băng kinh tế (PhongEconomy)")), pl -> {
            try {
                var eco = Bukkit.getPluginManager().getPlugin("PhongEconomy");
                if (eco != null) {
                    boolean frozen = Boolean.TRUE.equals(eco.getClass().getMethod("isEconomyFrozen").invoke(eco));
                    eco.getClass().getMethod("setEconomyFrozen", boolean.class).invoke(eco, !frozen);
                    plugin.msg(pl, "§aĐóng băng kinh tế: §e" + (!frozen));
                } else plugin.msg(pl, "§cPhongEconomy chưa chạy.");
            } catch (Throwable t) { plugin.msg(pl, "§cLỗi đổi kinh tế: " + t.getMessage()); }
            open(pl);
        });

        base.button(m, 42, item(Material.ENDER_EYE, "§6✦ Trạng Thái Nhanh", List.of("§7Xem nhanh TPS, người chơi, module")), pl -> {
            pl.closeInventory();
            pl.performCommand("phongadmin status");
        });

        base.setCloseAt(m, 53);
        plugin.menus().open(p, m);
    }

    private String vfxMode() {
        try { return plugin.getConfig().getString("effects.global-mode", "HIGH").toUpperCase(java.util.Locale.ROOT); }
        catch (Throwable ignored) { return "HIGH"; }
    }

    private boolean pvpSafe() {
        try {
            var rpg = Bukkit.getPluginManager().getPlugin("PhongRpg");
            if (rpg != null) return rpg.getConfig().getBoolean("pvp.safe-zone-blocks-pvp", true);
        } catch (Throwable ignored) { }
        return true;
    }

    private static ItemStack item(Material mat, String name, List<String> lore) {
        ItemStack it = new ItemStack(mat);
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            meta.displayName(TextStyle.legacyAllowBold(name));
            List<Component> lines = new ArrayList<>();
            for (String l : lore) lines.add(TextStyle.legacy(l));
            TextStyle.setWrappedLore(meta, lines);
            it.setItemMeta(meta);
        }
        return it;
    }
}
