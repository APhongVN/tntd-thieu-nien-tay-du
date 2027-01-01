# -*- coding: utf-8 -*-
"""P48 batch7c: /tongmon island commands + GUI buttons + AdminPanelGui + /tntd admin + whitelistip."""
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

# ---- 1. PhongCore handleTongMon island subcommands ----
p = 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/PhongCore.java'
s = io.open(p, encoding='utf-8').read()
if 'case "taodao"' not in s and '"taodao"' not in s:
    old = '''        if (sub.equals("top") || sub.equals("bxh")) {
            if (sectService != null) sectService.showTop(p);
            return true;
        }
        return rankPerks.handleGiaToc(sender, args);'''
    new = '''        if (sub.equals("top") || sub.equals("bxh")) {
            if (sectService != null) sectService.showTop(p);
            return true;
        }
        if (sub.equals("taodao") || sub.equals("createdao") || sub.equals("daotongmon")) {
            if (sectService != null) sectService.createIsland(p);
            return true;
        }
        if (sub.equals("daolanh") || sub.equals("daotm") || sub.equals("island")) {
            if (sectService != null) sectService.teleportIsland(p);
            return true;
        }
        if (sub.equals("nangcapdao") || sub.equals("updao")) {
            if (sectService != null) sectService.upgradeIsland(p);
            return true;
        }
        return rankPerks.handleGiaToc(sender, args);'''
    if old in s:
        s = s.replace(old, new, 1)
        print('tongmon island subcommands added')
    else:
        print('tongmon anchor missing')
    # tab complete additions
    s = s.replace('for (String s : List.of("create", "join", "leave", "info", "list", "linhmach", "congnap", "top"))',
                  'for (String s : List.of("create", "join", "leave", "info", "list", "linhmach", "congnap", "top", "taodao", "daolanh", "nangcapdao"))')
    # /tntd admin + whitelistip dispatch
    old_d = '''            case "reload":
                if (!sender.hasPermission("phong.admin")) {'''
    new_d = '''            case "admin":
                if (!(sender instanceof Player p)) { msg(sender, "§cChỉ người chơi mở được bảng Admin."); return true; }
                if (!p.hasPermission("phong.admin") && !p.isOp()) { messageService.send(sender, "no-permission"); return true; }
                new vn.aphongvn.phong.core.gui.AdminPanelGui(this).open(p);
                return true;
            case "whitelistip":
                if (!sender.hasPermission("phong.admin") && !sender.isOp()) { messageService.send(sender, "no-permission"); return true; }
                return handleWhitelistIp(sender, args);
            case "reload":
                if (!sender.hasPermission("phong.admin")) {'''
    if old_d in s and 'case "whitelistip":' not in s:
        s = s.replace(old_d, new_d, 1)
        print('tntd admin/whitelistip dispatch added')
    io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
else:
    print('island subcommands already')

# ---- 2. handleWhitelistIp method ----
s = io.open(p, encoding='utf-8').read()
if 'private boolean handleWhitelistIp(' not in s:
    anchor = '    private boolean handleAdmin(CommandSender sender, String[] args) {'
    method = '''    /** /tntd whitelistip <add|remove|list> [ip] — quản lý danh sách IP được miễn giới hạn IP. */
    private boolean handleWhitelistIp(CommandSender sender, String[] args) {
        var list = new ArrayList<>(getConfig().getStringList("guard.ip-limit.whitelist-ips"));
        String sub = args.length > 1 ? args[1].toLowerCase(Locale.ROOT) : "list";
        if (sub.equals("add") && args.length > 2) {
            String ip = args[2].trim();
            if (!list.contains(ip)) list.add(ip);
            getConfig().set("guard.ip-limit.whitelist-ips", list);
            saveConfig();
            msg(sender, "§aĐã thêm IP vào whitelist: §e" + ip);
        } else if (sub.equals("remove") || sub.equals("del")) {
            if (args.length > 2) {
                String ip = args[2].trim();
                list.remove(ip);
                getConfig().set("guard.ip-limit.whitelist-ips", list);
                saveConfig();
                msg(sender, "§eĐã xoá IP khỏi whitelist: §f" + ip);
            }
        } else {
            msg(sender, "§6Whitelist IP (" + list.size() + "): §f" + (list.isEmpty() ? "trống" : String.join(", ", list)));
            msg(sender, "§7Dùng: §e/tntd whitelistip add|remove <ip> §8| §e/tntd whitelistip list");
        }
        return true;
    }

'''
    if anchor in s:
        s = s.replace(anchor, method + anchor, 1)
        io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
        print('handleWhitelistIp added')
    else:
        print('handleAdmin anchor missing')

# ---- 3. AdminPanelGui.java ----
gp = 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/gui/AdminPanelGui.java'
code = r'''package vn.aphongvn.phong.core.gui;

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

        base.setCloseAt(m, 53);
        plugin.menus().open(p, m);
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
'''
io.open(gp, 'w', encoding='utf-8', newline='\n').write(code)
print('AdminPanelGui written')
print('DONE')
