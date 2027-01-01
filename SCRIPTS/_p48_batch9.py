# -*- coding: utf-8 -*-
"""P48 batch9: AdminPanelGui add NPC + Bot keys + global VFX toggle; PhongNpc admin GUI (teleport/rename/skin/reload)."""
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

# ---- 1. AdminPanelGui: add buttons 36 NPC admin, 38 Boss stop, 40 VFX low, 42 Giao dịch toggle, 44 Trạng thái ----
gp = 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/gui/AdminPanelGui.java'
s = io.open(gp, encoding='utf-8').read()
if 'NpcAdminGui' not in s:
    anchor = '        base.setCloseAt(m, 53);'
    add = r'''        base.button(m, 36, item(Material.VILLAGER_SPAWN_EGG, "§b✦ Quản Lý NPC", List.of("§7Dịch chuyển / đổi tên / đổi skin NPC (/npc)")), pl -> {
            pl.closeInventory();
            pl.performCommand("npc");
        });

        base.button(m, 38, item(Material.BLAZE_POWDER, "§e✦ Bật/Tắt VFX Giảm Tải", List.of("§7Đặt toàn server chế độ VFX LOW/MEDIUM", "§7Hiện tại: §e" + vfxMode()), pl -> {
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

        base.button(m, 42, item(Material.EYE_OF_ENDER, "§6✦ Trạng Thái Nhanh", List.of("§7Xem nhanh TPS, người chơi, module")), pl -> {
            pl.closeInventory();
            pl.performCommand("phongadmin status");
        });

'''
    if anchor in s:
        s = s.replace(anchor, add + anchor, 1)
    if 'private String vfxMode()' not in s:
        s = s.replace('    private boolean pvpSafe() {', '''    private String vfxMode() {
        try { return plugin.getConfig().getString("effects.global-mode", "HIGH").toUpperCase(java.util.Locale.ROOT); }
        catch (Throwable ignored) { return "HIGH"; }
    }

    private boolean pvpSafe() {''', 1)
    io.open(gp, 'w', encoding='utf-8', newline='\n').write(s)
    print('AdminPanelGui extended')

# ---- 2. PhongNpc: NpcService admin edit methods + PhongNpcPlugin /npc admin subcommands ----
ns_p = 'PROJECTS/PhongNpc/src/main/java/vn/tntd/npc/NpcService.java'
ns = io.open(ns_p, encoding='utf-8').read()
if 'public void classicReloadAndRespawn' not in ns:
    anchor = '    public String statusLine() {'
    methods = r'''    /** P48: admin đổi tọa độ NPC về chỗ người chơi đang đứng (lưu vào config npcs.<id>). */
    public boolean adminTeleportToPlayer(String id, Player p) {
        NpcDef d = defs.get(id);
        if (d == null || p == null) return false;
        d.world = p.getWorld().getName();
        d.x = p.getLocation().getX();
        d.y = p.getLocation().getY();
        d.z = p.getLocation().getZ();
        saveDefsToConfig();
        return true;
    }

    /** P48: admin đổi tên NPC. */
    public boolean adminRename(String id, String newName) {
        NpcDef d = defs.get(id);
        if (d == null || newName == null || newName.isBlank()) return false;
        d.name = newName;
        saveDefsToConfig();
        return true;
    }

    /** P48: admin đổi skin NPC (lưu vào relic skins trong npc_skins.json). */
    public boolean adminSetSkin(String id, String playerName) {
        NpcDef d = defs.get(id);
        if (d == null || playerName == null || playerName.isBlank()) return false;
        try {
            java.io.File f = new java.io.File(plugin.getDataFolder(), "npc_skins.json");
            com.google.gson.Gson gson = new com.google.gson.GsonBuilder().setPrettyPrinting().create();
            com.google.gson.JsonObject root = f.isFile() ? com.google.gson.JsonParser.parseStringReader(new java.io.FileReader(f)).getAsJsonObject() : new com.google.gson.JsonObject();
            com.google.gson.JsonObject js = new com.google.gson.JsonObject();
            js.addProperty("id", id);
            js.addProperty("name", playerName);
            root.add(id, js);
            java.nio.file.Files.write(f.toPath(), gson.toJson(root).getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return true;
        } catch (Throwable t) {
            plugin.getLogger().warning("adminSetSkin lỗi: " + t.getMessage());
            return false;
        }
    }

    /** P48: admin lưu vị trí/tên NPC vào config làm mặc định. */
    public void saveDefsToConfig() {
        try {
            List<java.util.Map<String, Object>> out = new ArrayList<>();
            for (NpcDef d : defs.values()) {
                java.util.Map<String, Object> m = new java.util.LinkedHashMap<>();
                m.put("id", d.id);
                m.put("name", d.name);
                m.put("title", d.title);
                m.put("action", d.action);
                m.put("realm", d.realm);
                m.put("world", d.world);
                m.put("x", d.x);
                m.put("y", d.y);
                m.put("z", d.z);
                m.put("profession", d.profession);
                m.put("color", d.color);
                out.add(m);
            }
            plugin.getConfig().set("npcs", out);
            plugin.saveConfig();
        } catch (Throwable t) {
            plugin.getLogger().warning("saveDefsToConfig lỗi: " + t.getMessage());
        }
    }

    public void classicReloadAndRespawn() {
        cleanupOrphans();
        loadDefs();
        ensureAll();
    }

'''
    if anchor in ns:
        ns = ns.replace(anchor, methods + anchor, 1)
        io.open(ns_p, 'w', encoding='utf-8', newline='\n').write(ns)
        print('NpcService admin methods added')
    else:
        print('NpcService anchor missing')

# ---- 3. PhongNpcPlugin /npc subcommands ----
if False:
    pass
pp = 'PROJECTS/PhongNpc/src/main/java/vn/tntd/npc/PhongNpcPlugin.java'
ps = io.open(pp, encoding='utf-8').read()
if 'args[0].equalsIgnoreCase("tp")' not in ps:
    old = '''        if (args[0].equalsIgnoreCase("talk") && args.length >= 2) {'''
    new = '''        if (args[0].equalsIgnoreCase("tp") && args.length >= 2) {
            if (!sender.hasPermission("phong.npc.admin")) { msg(sender, "§cBạn không có quyền."); return true; }
            if (!(sender instanceof Player p)) { msg(sender, "§cChỉ người chơi."); return true; }
            if (!npcs.adminTeleportToPlayer(args[1], p)) { msg(sender, "§cKhông có NPC id " + args[1]); return true; }
            npcs.classicReloadAndRespawn();
            msg(sender, "§aĐã di chuyển NPC §e" + args[1] + " §ađến vị trí của bạn.");
            return true;
        }
        if (args[0].equalsIgnoreCase("rename") && args.length >= 3) {
            if (!sender.hasPermission("phong.npc.admin")) { msg(sender, "§cBạn không có quyền."); return true; }
            String nm = String.join(" ", java.util.Arrays.copyOfRange(args, 2, args.length));
            if (!npcs.adminRename(args[1], nm)) { msg(sender, "§cKhông có NPC id " + args[1]); return true; }
            npcs.classicReloadAndRespawn();
            msg(sender, "§aĐã đổi tên NPC §e" + args[1] + " §athành §f" + nm);
            return true;
        }
        if (args[0].equalsIgnoreCase("skin") && args.length >= 3) {
            if (!sender.hasPermission("phong.npc.admin")) { msg(sender, "§cBạn không có quyền."); return true; }
            if (!npcs.adminSetSkin(args[1], args[2])) { msg(sender, "§cKhông có NPC id " + args[1]); return true; }
            msg(sender, "§aĐã đặt skin §f" + args[2] + " §acho NPC §e" + args[1] + " §a(lưu npc_skins.json).");
            return true;
        }
        if (args[0].equalsIgnoreCase("talk") && args.length >= 2) {'''
    if old in ps:
        ps = ps.replace(old, new, 1)
        io.open(pp, 'w', encoding='utf-8', newline='\n').write(ps)
        print('PhongNpcPlugin admin subcommands added')
    else:
        print('NpcPlugin anchor missing')
else:
    print('PhongNpc admin commands already')
print('DONE')
