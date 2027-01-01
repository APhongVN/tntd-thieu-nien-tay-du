# -*- coding: utf-8 -*-
"""P48 batch8: WorldExtraService (giftcode /code, chronicles /lichsu, codex /dogiam, battlepass /bp,
bounty /bounty, fengshui /phongthuy, offline toggle /baoquan) in PhongWorld + plugin.yml."""
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

p = 'PROJECTS/PhongWorld/src/main/java/vn/tntd/world/WorldExtraService.java'
code = r'''package vn.tntd.world;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import vn.aphongvn.phong.api.MenuService;
import vn.aphongvn.phong.api.TextStyle;
import vn.aphongvn.phong.core.gui.BaseScreen;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * WorldExtraService (P48) — bộ tính năng mở rộng gói gọn trong PhongWorld:
 *  /code <mã>       : đổi giftcode (cấu hình giftcodes.<mã> = linh thạch, điểm bp, vật phẩm)
 *  /lichsu          : biên niên sử server (cột mốc lưu DB server_chronicles)
 *  /dogiam          : Thiên Địa Đồ Giám (quái đã hạ, đan đã dùng, thần binh đã chạm)
 *  /bp              : Battle Pass tuần (cấp độ + nhận thưởng)
 *  /bounty <ng> <ls>: Sổ Thù Hận (treo thưởng), nhận thưởng khi hạ kẻ bị truy nã
 *  /phongthuy       : Phong Thuỷ (+2% EXP vĩnh viễn sau khi cúng 1.000 Linh Thạch)
 *  /baoquan         : Bật/Tắt Bế Quan offline (nhận XP khi offline tối đa 8h)
 */
public final class WorldExtraService implements Listener, CommandExecutor, TabCompleter {

    private final PhongWorldPlugin plugin;
    public WorldExtraService(PhongWorldPlugin plugin) { this.plugin = plugin; }

    // ===================== /code =====================
    private boolean handleCode(Player p, String[] args) {
        if (args.length < 1) { plugin.msg(p, "§eDùng: /code <mã quà>"); return true; }
        String raw = args[0].trim().toUpperCase(Locale.ROOT);
        var sec = plugin.getConfig().getConfigurationSection("giftcodes." + raw);
        if (sec == null) { plugin.msg(p, "§cMã quà không tồn tại hoặc đã hết hạn."); return true; }
        String used = plugin.core().database().get(p.getUniqueId(), "gift_" + raw);
        if (used != null && !used.isBlank()) { plugin.msg(p, "§cBạn đã dùng mã này rồi."); return true; }
        long ls = sec.getLong("linh-thach", 0L);
        int bp = sec.getInt("bp-points", 0);
        if (ls > 0 && plugin.core().economy() != null) plugin.core().economy().deposit(p.getUniqueId(), ls, "giftcode_" + raw);
        if (bp > 0) addBp(p, bp);
        String item = sec.getString("item", "");
        if (!item.isBlank()) {
            try {
                var craft = Bukkit.getPluginManager().getPlugin("PhongCraft");
                if (craft != null) {
                    Object st = craft.getClass().getMethod("stationGui").invoke(craft);
                    Object out = craft.getClass().getMethod("makeMaterialItem", String.class, int.class).invoke(craft, item, 1);
                    if (out instanceof ItemStack is) p.getInventory().addItem(is);
                }
            } catch (Throwable ignored) { }
        }
        plugin.core().database().put(p.getUniqueId(), "gift_" + raw, String.valueOf(System.currentTimeMillis()));
        plugin.msg(p, "§a✔ Đã đổi mã §e" + raw + "§a: +§e" + ls + " Linh Thạch" + (bp > 0 ? " +" + bp + " điểm BP" : ""));
        chronicle("Giftcode " + raw + " được " + p.getName() + " đổi");
        return true;
    }

    // ===================== /lichsu =====================
    public void chronicle(String text) {
        try {
            var db = plugin.core().database();
            String raw = db.get(new java.util.UUID(0L, 0L), "server_chronicles");
            String stamp = java.time.LocalDateTime.now(java.time.ZoneId.of("Asia/Ho_Chi_Minh"))
                    .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM HH:mm"));
            String line = stamp + " | " + text;
            if (raw == null) raw = line;
            else {
                String[] parts = raw.split("\n");
                List<String> keep = new ArrayList<>();
                if (parts.length > 40) keep.addAll(Arrays.asList(parts).subList(parts.length - 39, parts.length));
                else keep.addAll(Arrays.asList(parts));
                keep.add(line);
                raw = String.join("\n", keep);
            }
            db.put(new java.util.UUID(0L, 0L), "server_chronicles", raw);
        } catch (Throwable ignored) { }
    }

    private boolean handleLichSu(Player p) {
        String raw = null;
        try { raw = plugin.core().database().get(new java.util.UUID(0L, 0L), "server_chronicles"); } catch (Throwable ignored) { }
        if (raw == null || raw.isBlank()) { plugin.msg(p, "§7Biên niên sử chưa có cột mốc nào."); return true; }
        plugin.msg(p, "§6✦ BIÊN NIÊN SỬ THIẾU NIÊN TÂY DU ✦");
        for (String l : raw.split("\n")) plugin.msg(p, "§8│ §f" + l);
        return true;
    }

    // ===================== /dogiam codex =====================
    private String codexKey(Player p) { return "codex_" + p.getUniqueId(); }
    public Set<String> codexOf(Player p) {
        Set<String> out = new HashSet<>();
        try {
            String raw = plugin.core().database().get(p.getUniqueId(), "codex");
            if (raw != null && !raw.isBlank()) out.addAll(Arrays.asList(raw.split(",")));
        } catch (Throwable ignored) { }
        return out;
    }
    private void unlockCodex(Player p, String id) {
        Set<String> s = codexOf(p);
        if (s.add(id)) {
            try { plugin.core().database().put(p.getUniqueId(), "codex", String.join(",", s)); } catch (Throwable ignored) { }
        }
    }

    private void handleDoGiam(Player p) {
        BaseScreen base = new BaseScreen(plugin.core().menus());
        MenuService.Menu m = base.create("Thiên Địa Đồ Giám", 54);
        Set<String> owned = codexOf(p);
        String[][] entries = {
                {"ZOMBIE", "§aXác Sống", "Đồ Giám Yêu Thú · +1 máu"},
                {"SKELETON", "§aBộ Xương", "Đồ Giám Yêu Thú · +1 công"},
                {"SPIDER", "§aNhện Độc", "Đồ Giám Yêu Thú · +1 tốc"},
                {"CREEPER", "§aCreepers", "Đồ Giám Yêu Thú · +1 máu"},
                {"ENDERMAN", "§aNgười Cuối", "Đồ Giám Yêu Thú · +2 máu"},
                {"BLAZE", "§cHỏa Tinh", "Đồ Giám Yêu Thú · +2 công"},
                {"WITHER", "§5Wither", "Đồ Giám Boss · +5 máu"},
                {"ENDER_DRAGON", "§5Rồng Đen", "Đồ Giám Boss · +5 công"},
                {"gen_truong_sinh_dan", "§aTrường Sinh Đan", "Đồ Giám Đan Dược"},
                {"gen_tu_linh_dan", "§aTụ Linh Đan", "Đồ Giám Đan Dược"},
                {"gen_dot_pha_dan", "§aĐan Đột Phá", "Đồ Giám Đan Dược"},
                {"gen_tay_tuy_dan", "§aĐan Tẩy Tủy", "Đồ Giám Đan Dược"},
                {"gen_hoi_phuc_tuc_thi", "§aĐan Hồi Phục", "Đồ Giám Đan Dược"},
                {"gen_khang_doc_dan", "§aĐan Kháng Độc", "Đồ Giám Đan Dược"},
                {"flag_weapon_default", "§bCờ Mặc Định", "Đồ Giám Thần Binh"},
                {"flag_weapon_hoaquason", "§bCờ Hoa Quả Sơn", "Đồ Giám Thần Binh"},
                {"flag_weapon_longcung", "§bCờ Long Cung", "Đồ Giám Thần Binh"},
                {"flag_weapon_diaphu", "§bCờ Địa Phủ", "Đồ Giám Thần Binh"},
                {"flag_weapon_thiendinh", "§bCờ Thiên Đình", "Đồ Giám Thần Binh"},
                {"flag_weapon_taythien", "§bCờ Tây Thiên", "Đồ Giám Thần Binh"}
        };
        int[] slots = {10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25, 28, 29, 30, 31, 32, 33};
        int unlocked = 0;
        for (int i = 0; i < entries.length && i < slots.length; i++) {
            boolean has = owned.contains(entries[i][0]);
            if (has) unlocked++;
            Material mat = has ? Material.matchMaterial(entries[i][0]) : null;
            if (mat == null || !mat.isItem()) mat = has ? Material.PAPER : Material.GRAY_DYE;
            ItemStack it = new ItemStack(mat);
            ItemMeta meta = it.getItemMeta();
            if (meta != null) {
                meta.displayName(TextStyle.legacyAllowBold((has ? entries[i][1] : "§8???") + " §7[" + (has ? "§aĐã mở" : "§cKhóa") + "§7]"));
                meta.setLore(Arrays.asList("§7" + entries[i][2], has ? "§a✔ Đã khám phá" : "§8Chưa khám phá — hạ quái / dùng đan / chạm thần binh"));
                it.setItemMeta(meta);
            }
            m.getInventory().setItem(slots[i], it);
        }
        ItemStack hd = new ItemStack(Material.PAPER);
        ItemMeta hm = hd.getItemMeta();
        if (hm != null) {
            hm.displayName(TextStyle.legacyAllowBold("§6✦ Thiên Địa Đồ Giám ✦"));
            hm.setLore(Arrays.asList("§fĐã khám phá: §e" + unlocked + "§8/§7" + entries.length, "§7Hạ quái sẽ mở khóa Đồ Giám Yêu Thú (+chỉ số vĩnh viễn)."));
            hd.setItemMeta(hm);
        }
        m.getInventory().setItem(4, hd);
        base.setCloseAt(m, 53);
        plugin.core().menus().open(p, m);
    }

    @EventHandler
    public void onDeathExtra(EntityDeathEvent e) {
        Player killer = e.getEntity().getKiller();
        if (killer != null && !(e.getEntity() instanceof Player)) {
            unlockCodex(killer, e.getEntityType().name());
        }
        // Bounty claim
        if (e.getEntity() instanceof Player victim && killer != null && !killer.equals(victim)) {
            claimBounty(killer, victim);
        }
    }

    // ===================== /bp Battle Pass =====================
    public int bpPoints(Player p) {
        try {
            String raw = plugin.core().database().get(p.getUniqueId(), "bp_points");
            return raw == null ? 0 : Integer.parseInt(raw.trim());
        } catch (Throwable ignored) { return 0; }
    }
    public void addBp(Player p, int amount) {
        if (p == null || amount == 0) return;
        try { plugin.core().database().put(p.getUniqueId(), "bp_points", String.valueOf(Math.max(0, bpPoints(p) + amount))); } catch (Throwable ignored) { }
    }
    private boolean handleBp(Player p) {
        int pts = bpPoints(p);
        int tier = pts / 100;
        BaseScreen base = new BaseScreen(plugin.core().menus());
        MenuService.Menu m = base.create("Battle Pass Tuần", 54);
        for (int i = 0; i < 10; i++) {
            int req = (i + 1) * 100;
            boolean reached = pts >= req;
            boolean claimed = isBpClaimed(p, i);
            Material mat = claimed ? Material.GRAY_STAINED_GLASS_PANE : (reached ? Material.GOLD_INGOT : Material.BARRIER);
            final int tierIdx = i;
            ItemStack it = new ItemStack(mat);
            ItemMeta meta = it.getItemMeta();
            if (meta != null) {
                meta.displayName(TextStyle.legacyAllowBold("§eCấp " + (i + 1) + (claimed ? " §8[Đã nhận]" : (reached ? " §a[Sẵn sàng]" : " §c[Chưa đạt]"))));
                meta.setLore(Arrays.asList("§7Yêu cầu: §f" + req + " điểm BP", "§7Thưởng: §e" + bpReward(i) + " Linh Thạch", reached && !claimed ? "§e▸ Bấm để nhận" : ""));
                it.setItemMeta(meta);
            }
            base.buttonNoDebounce(m, 10 + i, it, pl -> {
                if (isBpClaimed(pl, tierIdx)) return;
                if (bpPoints(pl) < (tierIdx + 1) * 100) { plugin.msg(pl, "§cChưa đạt cấp này."); return; }
                markBpClaimed(pl, tierIdx);
                if (plugin.core().economy() != null) plugin.core().economy().deposit(pl.getUniqueId(), bpReward(tierIdx), "battlepass_t" + (tierIdx + 1));
                plugin.msg(pl, "§a✔ Đã nhận thưởng Battle Pass cấp " + (tierIdx + 1));
                handleBp(pl);
            });
        }
        ItemStack hd = new ItemStack(Material.NETHER_STAR);
        ItemMeta hm = hd.getItemMeta();
        if (hm != null) { hm.displayName(TextStyle.legacyAllowBold("§6✦ Battle Pass Tuần ✦")); hm.setLore(Arrays.asList("§fĐiểm BP: §e" + pts, "§fCấp hiện tại: §e" + tier + "§8/§710", "§7Nhận điểm từ Giftcode, Nhiệm vụ, hạ Boss...")); hd.setItemMeta(hm); }
        m.getInventory().setItem(4, hd);
        base.setCloseAt(m, 53);
        plugin.core().menus().open(p, m);
        return true;
    }
    private int bpReward(int i) { return 2000 * (i + 1); }
    private boolean isBpClaimed(Player p, int i) {
        try {
            String raw = plugin.core().database().get(p.getUniqueId(), "bp_claimed");
            return raw != null && Arrays.asList(raw.split(",")).contains(String.valueOf(i));
        } catch (Throwable ignored) { return false; }
    }
    private void markBpClaimed(Player p, int i) {
        try {
            String raw = plugin.core().database().get(p.getUniqueId(), "bp_claimed");
            Set<String> s = new HashSet<>();
            if (raw != null && !raw.isBlank()) s.addAll(Arrays.asList(raw.split(",")));
            s.add(String.valueOf(i));
            plugin.core().database().put(p.getUniqueId(), "bp_claimed", String.join(",", s));
        } catch (Throwable ignored) { }
    }

    // ===================== /bounty =====================
    private boolean handleBounty(Player p, String[] args) {
        if (args.length == 0) {
            String raw = null;
            try { raw = plugin.core().database().get(new java.util.UUID(0L, 0L), "bounties"); } catch (Throwable ignored) { }
            plugin.msg(p, "§6✦ SỔ THÙ HẬN ✦");
            plugin.msg(p, "§e/bounty <người chơi> <số Linh Thạch> §7— treo thưởng truy nã");
            if (raw == null || raw.isBlank()) plugin.msg(p, "§7Hiện chưa có ai bị treo thưởng.");
            else for (String l : raw.split("\n")) plugin.msg(p, "§8│ §f" + l);
            return true;
        }
        if (args.length < 2) { plugin.msg(p, "§eDùng: /bounty <người chơi> <số Linh Thạch>"); return true; }
        Player target = Bukkit.getPlayerExact(args[0]);
        if (target == null) { plugin.msg(p, "§cNgười chơi không online."); return true; }
        if (target.equals(p)) { plugin.msg(p, "§cKhông thể tự treo thưởng chính mình."); return true; }
        long amount;
        try { amount = Long.parseLong(args[1]); } catch (Throwable t) { plugin.msg(p, "§cSố tiền không hợp lệ."); return true; }
        if (amount < 100) { plugin.msg(p, "§cTối thiểu 100 Linh Thạch."); return true; }
        if (plugin.core().economy() == null || !plugin.core().economy().withdraw(p.getUniqueId(), amount, "bounty_" + target.getName()).isSuccess()) {
            plugin.msg(p, "§cKhông đủ Linh Thạch."); return true;
        }
        addBounty(target.getName(), amount);
        plugin.core().broadcast("§e✦ " + p.getName() + " §ftreo thưởng §6" + amount + " Linh Thạch §fcho đầu §c" + target.getName() + "§f!");
        chronicle(p.getName() + " treo thưởng " + amount + " Linh Thạch cho " + target.getName());
        return true;
    }
    private void addBounty(String name, long amount) {
        try {
            var db = plugin.core().database();
            var key = new java.util.UUID(0L, 0L);
            String raw = db.get(key, "bounties");
            List<String> lines = new ArrayList<>();
            if (raw != null && !raw.isBlank()) lines.addAll(Arrays.asList(raw.split("\n")));
            long cur = 0;
            for (String l : lines) {
                if (l.startsWith(name + "=")) { try { cur = Long.parseLong(l.substring(name.length() + 1)); } catch (Throwable ignored) { } }
            }
            lines.removeIf(l -> l.startsWith(name + "="));
            lines.add(name + "=" + (cur + amount));
            db.put(key, "bounties", String.join("\n", lines));
        } catch (Throwable ignored) { }
    }
    private void claimBounty(Player killer, Player victim) {
        try {
            var db = plugin.core().database();
            var key = new java.util.UUID(0L, 0L);
            String raw = db.get(key, "bounties");
            if (raw == null || raw.isBlank()) return;
            List<String> lines = new ArrayList<>(Arrays.asList(raw.split("\n")));
            long reward = 0;
            List<String> keep = new ArrayList<>();
            for (String l : lines) {
                if (l.startsWith(victim.getName() + "=")) {
                    try { reward = Long.parseLong(l.substring(victim.getName().length() + 1)); } catch (Throwable ignored) { }
                } else keep.add(l);
            }
            if (reward <= 0) return;
            db.put(key, "bounties", String.join("\n", keep));
            if (plugin.core().economy() != null) plugin.core().economy().deposit(killer.getUniqueId(), reward, "bounty_claim_" + victim.getName());
            plugin.core().broadcast("§a✦ " + killer.getName() + " §fđã hạ §c" + victim.getName() + " §fvà nhận §6" + reward + " Linh Thạch §ftiền truy nã!");
        } catch (Throwable ignored) { }
    }

    // ===================== /phongthuy =====================
    private boolean handlePhongThuy(Player p) {
        var key = new java.util.UUID(0L, 0L);
        String path = "fengshui." + p.getUniqueId();
        boolean on = plugin.getConfig().getBoolean(path, false);
        if (on) { plugin.msg(p, "§aBạn đã có Phong Thuỷ (+2% EXP vĩnh viễn)."); return true; }
        if (plugin.core().economy() == null || !plugin.core().economy().withdraw(p.getUniqueId(), 1000, "phongthuy").isSuccess()) {
            plugin.msg(p, "§cCần §e1.000 Linh Thạch §cđể cúng Phong Thuỷ (+2% EXP vĩnh viễn)."); return true;
        }
        plugin.getConfig().set(path, true);
        plugin.saveConfig();
        plugin.msg(p, "§a✔ Phong Thuỷ kích hoạt! +2% EXP vĩnh viễn cho " + p.getName());
        return true;
    }

    // ===================== /baoquan =====================
    private boolean handleBaoQuan(Player p) {
        boolean cur = plugin.getConfig().getBoolean("offline-cultivation." + p.getUniqueId(), true);
        plugin.getConfig().set("offline-cultivation." + p.getUniqueId(), !cur);
        plugin.saveConfig();
        plugin.msg(p, "§eBế Quan offline: " + (!cur ? "§aBẬT" : "§cTẮT") + " §7(nhận XP tối đa 8h khi offline).");
        return true;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player p)) { plugin.msg(sender, "§cChỉ người chơi dùng được lệnh này."); return true; }
        switch (cmd.getName().toLowerCase(Locale.ROOT)) {
            case "code": return handleCode(p, args);
            case "lichsu": return handleLichSu(p);
            case "dogiam": handleDoGiam(p); return true;
            case "bp": return handleBp(p);
            case "bounty": return handleBounty(p, args);
            case "phongthuy": return handlePhongThuy(p);
            case "baoquan": return handleBaoQuan(p);
            default: return false;
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        List<String> out = new ArrayList<>();
        if (cmd.getName().equalsIgnoreCase("bounty") && args.length == 1) {
            for (Player pl : Bukkit.getOnlinePlayers()) if (pl.getName().toLowerCase().startsWith(args[0].toLowerCase())) out.add(pl.getName());
        }
        return out;
    }
}
'''
io.open(p, 'w', encoding='utf-8', newline='\n').write(code)
print('WorldExtraService written')

# Wire into PhongWorldPlugin
wp = 'PROJECTS/PhongWorld/src/main/java/vn/tntd/world/PhongWorldPlugin.java'
ws = io.open(wp, encoding='utf-8').read()
if 'WorldExtraService' not in ws:
    ws = ws.replace('    private KyNgoService kyNgo;', '    private KyNgoService kyNgo;\n    private WorldExtraService extra;', 1)
    ws = ws.replace('        kyNgo = new KyNgoService(this);\n        getServer().getPluginManager().registerEvents(kyNgo, this);',
                    '        kyNgo = new KyNgoService(this);\n        getServer().getPluginManager().registerEvents(kyNgo, this);\n        extra = new WorldExtraService(this);\n        getServer().getPluginManager().registerEvents(extra, this);', 1)
    ws = ws.replace('for (String c : new String[]{"warps", "quests", "flag", "events", "rtp"}) {',
                    'for (String c : new String[]{"warps", "quests", "flag", "events", "rtp", "code", "lichsu", "dogiam", "bp", "bounty", "phongthuy", "baoquan"}) {', 1)
    io.open(wp, 'w', encoding='utf-8', newline='\n').write(ws)
    print('WorldExtraService wired')
else:
    print('WorldExtraService already wired')

# plugin.yml commands
py = 'PROJECTS/PhongWorld/src/main/resources/plugin.yml'
sy = io.open(py, encoding='utf-8').read()
if '  code:' not in sy:
    block = '''  code:
    description: Doi ma qua giftcode
    usage: /code <ma>
    permission: phong.world.travel
  lichsu:
    description: Xem bien nien su server
    usage: /lichsu
    permission: phong.world.travel
  dogiam:
    description: Thien Dia Do Giam
    usage: /dogiam
    permission: phong.world.travel
  bp:
    description: Battle Pass tuan
    usage: /bp
    permission: phong.world.travel
  bounty:
    description: So Thu Han treo thuong
    usage: /bounty <nguoi choi> <linh thach>
    permission: phong.world.travel
  phongthuy:
    description: Cung Phong Thuy +2% EXP vinh vien
    usage: /phongthuy
    permission: phong.world.travel
  baoquan:
    description: Bat/tat Be Quan offline
    usage: /baoquan
    permission: phong.world.travel
'''
    # insert before "permissions:"
    if 'permissions:' in sy:
        sy = sy.replace('permissions:', block + '\npermissions:', 1)
    else:
        sy = sy.rstrip('\n') + '\n' + block
    io.open(py, 'w', encoding='utf-8', newline='\n').write(sy)
    print('plugin.yml world commands added')
else:
    print('plugin.yml already has')
print('DONE')
