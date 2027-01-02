package vn.tntd.npc;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Giao diện Chest GUI riêng cho từng NPC (tiêu đề, kích thước 9..54 ô, khối viền,
 * đầu NPC, nút Về Đại Sảnh, nút Đóng và danh sách nút chức năng) đọc từ plugins/PhongNpc/gui.yml.
 * Hub GUI Studio ghi file này trực tiếp khi admin lưu giao diện NPC.
 */
public final class NpcGuiLayout {

    public static final class ButtonDef {
        public final int slot;
        public final Material material;
        public final String name;
        public final List<String> lore;
        public final String action;

        ButtonDef(int slot, Material material, String name, List<String> lore, String action) {
            this.slot = slot;
            this.material = material;
            this.name = name;
            this.lore = lore;
            this.action = action;
        }
    }

    public String title = "{name} · {title}";
    public int size = 54;
    public Material border = Material.BLACK_STAINED_GLASS_PANE;
    public String borderName = " ";
    public int headerSlot = 4;
    public Material headerMaterial = Material.PLAYER_HEAD;
    public String headerName = "§6✦ {name}";
    public List<String> headerLore = List.of("{title}", "§7Bấm các nút bên dưới để trò chuyện", "§8Mã NPC: {id}");
    public int hallSlot = 45;
    public Material hallMaterial = Material.COMPASS;
    public String hallName = "§6Về Đại Sảnh";
    public List<String> hallLore = List.of("§7Mở /tntd — Đại Sảnh Menu 54 ô");
    public int closeSlot = 53;
    public Material closeMaterial = Material.BARRIER;
    public String closeName = "§cĐóng";
    public List<String> closeLore = List.of("§7Bấm để đóng cửa sổ");
    public boolean openOnClick = true;
    public final List<ButtonDef> buttons = new ArrayList<>();

    /** Tạo layout mặc định (giữ đúng 8 nút cũ của NpcGui.ACTIONS). */
    public static NpcGuiLayout defaults() {
        NpcGuiLayout l = new NpcGuiLayout();
        for (Object[] raw : NpcGui.ACTIONS) {
            Object[] a = NpcGui.resolveAction(raw);
            l.buttons.add(new ButtonDef((Integer) a[0], (Material) a[1], (String) a[2], castLore(a[3]), (String) a[4]));
        }
        return l;
    }

    @SuppressWarnings("unchecked")
    private static List<String> castLore(Object o) {
        List<String> out = new ArrayList<>();
        if (o instanceof List<?> list) {
            for (Object x : list) if (x != null) out.add(String.valueOf(x));
        }
        return out;
    }

    public static File guiFile(PhongNpcPlugin plugin) {
        return new File(plugin.getDataFolder(), "gui.yml");
    }

    /** Đọc gui.yml; nếu chưa có thì thử resource trong jar rồi quay về mặc định. */
    public static NpcGuiLayout forNpc(PhongNpcPlugin plugin, NpcService.NpcDef d) {
        NpcGuiLayout def = defaults();
        if (plugin == null) return def;
        FileConfiguration cfg = loadConfig(plugin);
        if (cfg == null) return def;
        ConfigurationSection defSec = cfg.getConfigurationSection("default");
        if (defSec != null) applySection(def, defSec, true);
        String id = d == null ? "" : (d.id == null ? "" : d.id);
        ConfigurationSection npcSec = cfg.getConfigurationSection("npcs." + id);
        if (npcSec != null) {
            // Per-NPC override: fields present in npcs.<id> merge over default; buttons replace when present.
            applySection(def, npcSec, false);
        }
        ConfigurationSection settings = cfg.getConfigurationSection("settings");
        if (settings != null && settings.contains("open-gui-on-click")) {
            def.openOnClick = settings.getBoolean("open-gui-on-click", true);
        }
        normalize(def);
        return def;
    }

    public static FileConfiguration loadConfig(PhongNpcPlugin plugin) {
        try {
            File f = guiFile(plugin);
            if (f.isFile()) {
                YamlConfiguration y = new YamlConfiguration();
                y.load(f);
                return y;
            }
            InputStream in = plugin.getResource("gui.yml");
            if (in != null) {
                YamlConfiguration y = YamlConfiguration.loadConfiguration(new InputStreamReader(in, StandardCharsets.UTF_8));
                in.close();
                return y;
            }
        } catch (Throwable t) {
            plugin.getLogger().warning("Không đọc được gui.yml: " + t.getMessage());
        }
        return null;
    }

    private static void applySection(NpcGuiLayout l, ConfigurationSection s, boolean replaceButtons) {
        if (s.contains("title")) l.title = s.getString("title", l.title);
        if (s.contains("size")) l.size = s.getInt("size", l.size);
        if (s.contains("border")) {
            l.border = mat(s.getString("border", l.border.name()), l.border);
            l.borderName = s.getString("border-name", " ");
        }
        if (s.contains("header") || s.contains("header-slot")) {
            l.headerSlot = s.getInt("header.slot", s.getInt("header-slot", l.headerSlot));
            l.headerMaterial = mat(s.getString("header.material", l.headerMaterial.name()), l.headerMaterial);
            l.headerName = s.getString("header.name", l.headerName);
            List<String> hl = s.getStringList("header.lore");
            if (!hl.isEmpty() || s.contains("header.lore")) l.headerLore = new ArrayList<>(hl);
        }
        if (s.contains("hall") || s.contains("hall-slot")) {
            l.hallSlot = s.getInt("hall.slot", s.getInt("hall-slot", l.hallSlot));
            l.hallMaterial = mat(s.getString("hall.material", l.hallMaterial.name()), l.hallMaterial);
            l.hallName = s.getString("hall.name", l.hallName);
            List<String> hl = s.getStringList("hall.lore");
            if (!hl.isEmpty() || s.contains("hall.lore")) l.hallLore = new ArrayList<>(hl);
        }
        if (s.contains("close") || s.contains("close-slot")) {
            l.closeSlot = s.getInt("close.slot", s.getInt("close-slot", l.closeSlot));
            l.closeMaterial = mat(s.getString("close.material", l.closeMaterial.name()), l.closeMaterial);
            l.closeName = s.getString("close.name", l.closeName);
            List<String> hl = s.getStringList("close.lore");
            if (!hl.isEmpty() || s.contains("close.lore")) l.closeLore = new ArrayList<>(hl);
        }
        if (s.contains("open-gui-on-click")) l.openOnClick = s.getBoolean("open-gui-on-click", l.openOnClick);
        if (s.contains("buttons") && s.isList("buttons")) {
            l.buttons.clear();
            parseButtons(l, s);
        }
    }

    private static void parseButtons(NpcGuiLayout l, ConfigurationSection s) {
        List<Map<?, ?>> list = s.getMapList("buttons");
        for (Map<?, ?> m : list) {
            if (m == null) continue;
            int slot = asInt(m.get("slot"), -1);
            if (slot < 0) continue;
            String action = str(m.get("action"), "huongdan");
            if (action.isBlank()) action = "huongdan";
            Material mat = mat(str(m.get("material"), "STONE"), Material.STONE);
            String name = str(m.get("name"), "§eNút");
            List<String> lore = new ArrayList<>();
            Object rawLore = m.get("lore");
            if (rawLore instanceof List<?> ll) {
                for (Object x : ll) if (x != null) lore.add(String.valueOf(x));
            } else if (rawLore != null) {
                lore.add(String.valueOf(rawLore));
            }
            boolean replaced = false;
            for (int i = 0; i < l.buttons.size(); i++) {
                if (l.buttons.get(i).slot == slot) {
                    l.buttons.set(i, new ButtonDef(slot, mat, name, lore, action));
                    replaced = true;
                    break;
                }
            }
            if (!replaced) l.buttons.add(new ButtonDef(slot, mat, name, lore, action));
        }
    }

    private static void normalize(NpcGuiLayout l) {
        l.size = Math.max(9, Math.min(54, ((l.size + 8) / 9) * 9));
        l.headerSlot = clampSlot(l.headerSlot, l.size, 4);
        l.hallSlot = clampSlot(l.hallSlot, l.size, l.size - 9);
        l.closeSlot = clampSlot(l.closeSlot, l.size, l.size - 1);
        // Deduplicate button slots and never allow buttons to overwrite header/hall/close slots.
        Set<Integer> used = new LinkedHashSet<>();
        used.add(l.headerSlot);
        used.add(l.hallSlot);
        used.add(l.closeSlot);
        List<ButtonDef> clean = new ArrayList<>();
        for (ButtonDef b : l.buttons) {
            if (b == null || b.slot < 0 || b.slot >= l.size) continue;
            if (!used.add(b.slot)) continue;
            clean.add(b);
        }
        l.buttons.clear();
        l.buttons.addAll(clean);
    }

    private static int clampSlot(int v, int size, int def) {
        if (v < 0 || v >= size) return Math.max(0, Math.min(size - 1, def));
        return v;
    }

    public static String placeholders(String text, NpcService.NpcDef d) {
        if (text == null) return "";
        String out = text;
        out = out.replace("{name}", d == null || d.name == null ? "NPC" : d.name);
        out = out.replace("{title}", d == null || d.title == null ? "" : d.title);
        out = out.replace("{id}", d == null || d.id == null ? "" : d.id);
        out = out.replace("{world}", d == null || d.world == null ? "world" : d.world);
        out = out.replace("{profession}", d == null || d.profession == null ? "" : d.profession);
        out = out.replace("{realm}", d == null || d.realm == null ? "" : d.realm);
        return out;
    }

    public static String titleFor(NpcService.NpcDef d, NpcGuiLayout l) {
        String raw = placeholders(l == null ? "{name} · {title}" : l.title, d);
        return raw.replaceAll("§[0-9a-fk-orA-FK-OR]", "").trim();
    }

    private static Material mat(String raw, Material fallback) {
        String key = raw == null ? "" : raw.trim().toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9_]", "_");
        if (!key.isEmpty()) {
            try {
                Material m = Material.matchMaterial(key);
                if (m != null && !m.isAir()) return m;
            } catch (Throwable ignored) {
            }
        }
        return fallback;
    }

    private static String str(Object o, String def) {
        return o == null ? def : String.valueOf(o);
    }

    private static int asInt(Object o, int def) {
        if (o instanceof Number n) return n.intValue();
        try {
            return Integer.parseInt(String.valueOf(o).trim());
        } catch (Throwable t) {
            return def;
        }
    }
}
