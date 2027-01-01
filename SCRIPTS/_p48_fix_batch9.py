# -*- coding: utf-8 -*-
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

# Fix AdminPanelGui missing closing paren at line 112
p = 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/gui/AdminPanelGui.java'
s = io.open(p, encoding='utf-8').read()
s = s.replace('"§7Hiện tại: §e" + vfxMode()), pl -> {', '"§7Hiện tại: §e" + vfxMode())), pl -> {')
io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
print('AdminPanelGui paren fixed')

# Fix NpcService adminSetSkin to avoid gson JsonParser API differences (use string map)
p2 = 'PROJECTS/PhongNpc/src/main/java/vn/tntd/npc/NpcService.java'
s2 = io.open(p2, encoding='utf-8').read()
old = '''        try {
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
        }'''
new = '''        try {
            java.io.File f = new java.io.File(plugin.getDataFolder(), "npc_skins.json");
            Map<String, SkinProfile> map = new java.util.LinkedHashMap<>();
            if (f.isFile()) {
                String json = java.nio.file.Files.readString(f.toPath(), java.nio.charset.StandardCharsets.UTF_8);
                Map<String, SkinProfile> loaded = new Gson().fromJson(json, new TypeToken<Map<String, SkinProfile>>() {}.getType());
                if (loaded != null) map.putAll(loaded);
            }
            SkinProfile sp = map.getOrDefault(id, new SkinProfile());
            sp.name = playerName;
            map.put(id, sp);
            skinProfiles.put(id, sp);
            String out = new Gson().toJson(map);
            java.nio.file.Files.write(f.toPath(), out.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return true;
        } catch (Throwable t) {
            plugin.getLogger().warning("adminSetSkin lỗi: " + t.getMessage());
            return false;
        }'''
if old in s2:
    s2 = s2.replace(old, new, 1)
    io.open(p2, 'w', encoding='utf-8', newline='\n').write(s2)
    print('NpcService adminSetSkin fixed')
else:
    print('adminSetSkin anchor missing')
