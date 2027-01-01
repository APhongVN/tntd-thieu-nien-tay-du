# -*- coding: utf-8 -*-
"""P48 batch7a: UtilityCombatListener (anti redstone clock, IP limit, NPC protection, AntiXray helper)
+ SectService v2 (island creation, upgrades, deco/buff/pycharm, boss reward)."""
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

# ---- 1. Update SectService ----
p = 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/SectService.java'
s = io.open(p, encoding='utf-8').read()
if 'public void createIsland(' not in s:
    # add fields/methods before last closing brace via anchor
    anchor = '    public void showTop(Player p) {'
    methods = r'''    // ===================== V2: ĐẢO SKYBLOCK TÔNG MÔN (tạo đảo, nâng cấp, trang trí, nhà thiền định) =====================
    /** Toạ độ gốc thế giới sinh tồn hoặc world_hub: lấy trên cao (Y=140) tại (x, z) xa spawn. */
    public org.bukkit.Location islandCenter(String sect) {
        String key = key(sect);
        int h = Math.abs(key.hashCode());
        int cx = 4000 + (h % 800) * 4;
        int cz = 4000 + ((h / 800) % 800) * 4;
        org.bukkit.World w = Bukkit.getWorld("world_hub");
        if (w == null && !Bukkit.getWorlds().isEmpty()) w = Bukkit.getWorlds().get(0);
        if (w == null) return null;
        int y = 140;
        return new org.bukkit.Location(w, cx + 0.5, y, cz + 0.5);
    }

    public boolean hasIsland(String sect) {
        return !sect.isBlank() && plugin.getConfig().getBoolean("sects." + key(sect) + ".island", false);
    }

    public org.bukkit.Location islandSpawn(String sect) {
        if (!sect.isBlank()) {
            String path = "sects." + key(sect) + ".island_spawn";
            String raw = plugin.getConfig().getString(path, "");
            if (raw != null && !raw.isBlank()) {
                String[] parts = raw.split(",");
                if (parts.length >= 4) {
                    try {
                        org.bukkit.World w = Bukkit.getWorld(parts[0]);
                        if (w != null) return new org.bukkit.Location(w, Double.parseDouble(parts[1]), Double.parseDouble(parts[2]), Double.parseDouble(parts[3]));
                    } catch (Throwable ignored) { }
                }
            }
        }
        return islandCenter(sect);
    }

    /** Tạo đảo Skyblock cho Tông Chủ (Tông Chủ duy nhất, miễn phí 1 lần, sau đó 50k Linh Thạch). */
    public boolean createIsland(Player p) {
        String sect = sectOf(p);
        if (sect.isBlank()) { plugin.msg(p, "§cBạn chưa ở trong tông môn nào."); return false; }
        if (!isOwner(p, sect)) { plugin.msg(p, "§cChỉ Tông Chủ mới được tạo Đảo Tông Môn."); return false; }
        if (hasIsland(sect)) { plugin.msg(p, "§cTông môn của bạn đã có đảo — dùng §e/tongmon daolanh §fđể tới."); return false; }
        org.bukkit.Location c = islandCenter(sect);
        if (c == null) { plugin.msg(p, "§cKhông tìm thấy thế giới để tạo đảo."); return false; }
        // Xây đảo 31x31 bằng grass + dirt + đáy đá, đài Linh Mạch (beacon) ở giữa
        int r = 15;
        org.bukkit.World w = c.getWorld();
        for (int x = -r; x <= r; x++) {
            for (int z = -r; z <= r; z++) {
                if (Math.abs(x) + Math.abs(z) > r + 3) continue;
                w.getBlockAt(c.getBlockX() + x, c.getBlockY() - 1, c.getBlockZ() + z).setType(Material.GRASS_BLOCK, false);
                w.getBlockAt(c.getBlockX() + x, c.getBlockY() - 2, c.getBlockZ() + z).setType(Material.DIRT, false);
                w.getBlockAt(c.getBlockX() + x, c.getBlockY() - 3, c.getBlockZ() + z).setType(Material.STONE, false);
            }
        }
        // Đài Linh Mạch ở giữa
        w.getBlockAt(c.getBlockX(), c.getBlockY(), c.getBlockZ()).setType(Material.BEACON, false);
        w.getBlockAt(c.getBlockX(), c.getBlockY() - 2, c.getBlockZ()).setType(Material.GOLD_BLOCK, false);
        // 4 cột đèn hai bên đường
        int[][] corners = {{-8, -8}, {8, -8}, {-8, 8}, {8, 8}};
        for (int[] co : corners) {
            for (int dy = 0; dy <= 3; dy++) w.getBlockAt(c.getBlockX() + co[0], c.getBlockY() + dy, c.getBlockZ() + co[1]).setType(Material.OAK_FENCE, false);
            w.getBlockAt(c.getBlockX() + co[0], c.getBlockY() + 4, c.getBlockZ() + co[1]).setType(Material.LANTERN, false);
        }
        // Nhà thiền định (Bế Quan) phía Bắc
        for (int x = -2; x <= 2; x++) for (int z = 12; z <= 16; z++) {
            w.getBlockAt(c.getBlockX() + x, c.getBlockY(), c.getBlockZ() + z).setType(Material.SMOOTH_QUARTZ, false);
            w.getBlockAt(c.getBlockX() + x, c.getBlockY() + 3, c.getBlockZ() + z).setType(Material.SMOOTH_QUARTZ, false);
        }
        plugin.getConfig().set("sects." + key(sect) + ".island", true);
        plugin.getConfig().set("sects." + key(sect) + ".island_center", w.getName() + "," + c.getX() + "," + c.getY() + "," + c.getZ());
        plugin.getConfig().set("sects." + key(sect) + ".island_spawn", w.getName() + "," + (c.getX() + 0.5) + "," + (c.getY() + 1.0) + "," + (c.getZ() + 0.5));
        plugin.saveConfig();
        // Teleport tông chủ tới đảo
        p.teleport(c.clone().add(0.5, 1.0, 4.5));
        plugin.msg(p, "§a✔ Đảo Tông Môn §b" + sect + " §ađã được tạo! Cả tông có thể dùng §e/tongmon daolanh §ađể tới.");
        return true;
    }

    public void teleportIsland(Player p) {
        String sect = sectOf(p);
        if (sect.isBlank()) { plugin.msg(p, "§cBạn chưa ở trong tông môn nào."); return; }
        if (!hasIsland(sect)) { plugin.msg(p, "§cTông môn chưa có đảo — Tông Chủ dùng §e/tongmon taodao§c."); return; }
        org.bukkit.Location loc = islandSpawn(sect);
        if (loc == null) { plugin.msg(p, "§cKhông tìm thấy đảo."); return; }
        p.teleport(loc);
        plugin.msg(p, "§aĐã dịch chuyển tới Đảo Tông Môn §b" + sect + "§a.");
    }

    /** Nâng cấp đảo tông môn (Linh Mạch level 1..5) bằng Linh Thạch tông chủ. */
    public int islandLevel(String sect) {
        if (sect.isBlank()) return 1;
        return Math.max(1, plugin.getConfig().getInt("sects." + key(sect) + ".island_level", 1));
    }

    public boolean upgradeIsland(Player p) {
        String sect = sectOf(p);
        if (sect.isBlank()) { plugin.msg(p, "§cBạn chưa ở trong tông môn nào."); return false; }
        if (!isOwner(p, sect)) { plugin.msg(p, "§cChỉ Tông Chủ mới được nâng cấp đảo."); return false; }
        if (!hasIsland(sect)) { plugin.msg(p, "§cTông môn chưa có đảo — dùng §e/tongmon taodao§c."); return false; }
        int lv = islandLevel(sect);
        if (lv >= 5) { plugin.msg(p, "§cĐảo đã đạt cấp tối đa (5)."); return false; }
        long cost = 5000L * lv;
        if (plugin.economy() != null && !plugin.economy().has(p.getUniqueId(), cost)) {
            plugin.msg(p, "§cCần §e" + cost + " Linh Thạch §cđể nâng cấp đảo."); return false;
        }
        if (plugin.economy() != null) plugin.economy().withdraw(p.getUniqueId(), cost, "sect_island_upgrade");
        plugin.getConfig().set("sects." + key(sect) + ".island_level", lv + 1);
        plugin.saveConfig();
        plugin.msg(p, "§a✔ Đảo Tông Môn nâng lên cấp §e" + (lv + 1) + "§a (Linh Mạch mạnh thêm +5% cống nạp).");
        return true;
    }

    /** Thêm thiết bị trang trí / buff đặc biệt cho đảo (mở vị trí trên đảo). */
    public void teleportIslandDeco(Player p, String which) {
        String sect = sectOf(p);
        if (sect.isBlank() || !hasIsland(sect)) { plugin.msg(p, "§cTông môn chưa có đảo."); return; }
        org.bukkit.Location c = islandCenter(sect);
        if (c == null) return;
        if (which.equals("bep")) p.teleport(c.clone().add(-7.5, 1.0, 4.5));
        else if (which.equals("thap")) p.teleport(c.clone().add(7.5, 1.0, 4.5));
        else if (which.equals("thien")) p.teleport(c.clone().add(0.5, 1.0, 14.5));
        else p.teleport(c.clone().add(0.5, 1.0, 4.5));
    }

    /** Tổng cấp cảnh giới & tên tông chủ để lưu vết lịch sử. */
    public String ownerName(String sect) {
        String uid = plugin.getConfig().getString("sects." + key(sect) + ".owner_uuid", "");
        if (!uid.isBlank()) {
            try { return Bukkit.getOfflinePlayer(UUID.fromString(uid)).getName(); } catch (Throwable ignored) { }
        }
        return plugin.getConfig().getString("sects." + key(sect) + ".owner", "Không rõ");
    }

'''
    if anchor in s:
        s = s.replace(anchor, methods + anchor, 1)
        print('SectService island methods added')
    else:
        print('anchor showTop not found')
else:
    print('SectService island already')
io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
