# -*- coding: utf-8 -*-
"""P48 batch21: WorldExtraService v2: /baisu, /daolu, /tieco (feast), /thienDao (Thien Dao Bang titles),
/daugia (Van Bao Lau simple auction), dynamic events via timer: Thu Trieu + Mua Sao Bang."""
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

p = 'PROJECTS/PhongWorld/src/main/java/vn/tntd/world/WorldExtraService.java'
s = io.open(p, encoding='utf-8').read()
if 'handleBaiSu' not in s:
    # insert new handlers before "public boolean onCommand"
    anchor = '    @Override\n    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {'
    methods = r'''    // ===================== /baisu (Bái Sư) =====================
    public String masterOf(Player p) {
        try { return plugin.core().database().get(p.getUniqueId(), "baisu_master"); } catch (Throwable ignored) { return null; }
    }
    public void setMaster(Player p, String name) {
        try { plugin.core().database().put(p.getUniqueId(), "baisu_master", name == null ? "" : name); } catch (Throwable ignored) { }
    }
    private boolean handleBaiSu(Player p, String[] args) {
        if (args.length >= 1 && (args[0].equalsIgnoreCase("huy") || args[0].equalsIgnoreCase("leave"))) {
            setMaster(p, "");
            plugin.msg(p, "§eĐã hủy quan hệ Bái Sư.");
            return true;
        }
        if (args.length >= 2 && args[0].equalsIgnoreCase("nhan")) {
            Player master = Bukkit.getPlayerExact(args[1]);
            if (master == null) { plugin.msg(p, "§cNgười đó không online."); return true; }
            if (master.equals(p)) { plugin.msg(p, "§cKhông thể tự nhận mình làm sư."); return true; }
            setMaster(p, master.getName());
            plugin.msg(p, "§a✔ Bạn đã nhận §e" + master.getName() + " §alàm Sư Phụ. Khi bạn luyện đan/đột phá, sư phụ nhận điểm danh vọng.");
            plugin.msg(master, "§a✦ " + p.getName() + " §fđã nhận bạn làm Sư Phụ! Đồ đệ luyện đan thành công bạn sẽ nhận thêm điểm.");
            p.getInventory().addItem(customItem(Material.PAPER, "§e✦ Lệnh Bài Bái Sư ✦", "§7Chứng nhận đồ đệ của §f" + master.getName()));
            return true;
        }
        String m = masterOf(p);
        plugin.msg(p, "§6✦ Bái Sư Thu Đồ ✦");
        plugin.msg(p, "§7Sư phụ hiện tại: §f" + (m == null || m.isBlank() ? "Chưa có" : m));
        plugin.msg(p, "§e/baisu nhan <tên sư phụ> §7— nhận sư phụ · §e/baisu huy §7— hủy");
        return true;
    }

    // ===================== /daolu (Đạo Lữ) =====================
    private boolean handleDaoLu(Player p, String[] args) {
        // lưu ở db module "daolu" dạng "tenA=tenB" global server row (uuid 0)
        var key = new java.util.UUID(0L, 0L);
        String raw;
        try { raw = plugin.core().database().get(key, "daolu"); } catch (Throwable ignored) { raw = null; }
        if (args.length >= 2 && args[0].equalsIgnoreCase("moi")) {
            Player target = Bukkit.getPlayerExact(args[1]);
            if (target == null) { plugin.msg(p, "§cNgười đó không online."); return true; }
            if (target.equals(p)) { plugin.msg(p, "§cKhông thể tự kết đạo lữ với mình."); return true; }
            // lưu lời mời ở db per-player
            try { plugin.core().database().put(target.getUniqueId(), "daolu_invite", p.getName()); } catch (Throwable ignored) { }
            plugin.msg(p, "§aĐã gửi lời mời Kết Đạo Lữ tới §e" + target.getName() + "§a. Họ dùng §e/daolu dongy§a.");
            plugin.msg(target, "§d✦ " + p.getName() + " §fmời bạn Kết Đạo Lữ! Dùng §e/daolu dongy §fđể đồng ý.");
            return true;
        }
        if (args.length >= 1 && (args[0].equalsIgnoreCase("dongy") || args[0].equalsIgnoreCase("accept"))) {
            String inv;
            try { inv = plugin.core().database().get(p.getUniqueId(), "daolu_invite"); } catch (Throwable ignored) { inv = null; }
            if (inv == null || inv.isBlank()) { plugin.msg(p, "§cBạn không có lời mời Đạo Lữ nào."); return true; }
            String pair = inv + "=" + p.getName();
            try { plugin.core().database().put(key, "daolu", pair); plugin.core().database().put(p.getUniqueId(), "daolu_invite", ""); } catch (Throwable ignored) { }
            plugin.core().broadcast("§d✦ " + inv + " §fvà §d" + p.getName() + " §fđã Kết Đạo Lữ (Song Tu)! Dùng §e/daolu tp §fđể tới nhau.");
            return true;
        }
        if (args.length >= 1 && args[0].equalsIgnoreCase("tp")) {
            if (raw == null || !raw.contains("=")) { plugin.msg(p, "§cBạn chưa có Đạo Lữ."); return true; }
            String[] ab = raw.split("=", 2);
            String partner = ab[0].equalsIgnoreCase(p.getName()) ? ab[1] : (ab[1].equalsIgnoreCase(p.getName()) ? ab[0] : null);
            if (partner == null) { plugin.msg(p, "§cBạn chưa có Đạo Lữ."); return true; }
            Player t = Bukkit.getPlayerExact(partner);
            if (t == null) { plugin.msg(p, "§cĐạo Lữ của bạn không online."); return true; }
            p.teleport(t.getLocation());
            plugin.msg(p, "§dĐã dịch chuyển tới Đạo Lữ §f" + t.getName());
            return true;
        }
        if (args.length >= 1 && (args[0].equalsIgnoreCase("huy") || args[0].equalsIgnoreCase("leave"))) {
            try { plugin.core().database().put(key, "daolu", ""); } catch (Throwable ignored) { }
            plugin.msg(p, "§eĐã hủy kết Đạo Lữ.");
            return true;
        }
        plugin.msg(p, "§d✦ Kết Nghĩa / Đạo Lữ ✦");
        plugin.msg(p, "§7Đạo Lữ hiện tại: §f" + (raw == null || raw.isBlank() || !raw.contains("=") ? "Chưa có" : raw.replace("=", " ❤ ")));
        plugin.msg(p, "§e/daolu moi <người chơi> §7| §e/daolu dongy §7| §e/daolu tp §7| §e/daolu huy");
        return true;
    }

    // ===================== /tieco (Tiệc Tông Môn) =====================
    private boolean handleTieCo(Player p) {
        String sect = plugin.core().sects() == null ? "" : plugin.core().sects().sectOf(p);
        if (sect == null || sect.isBlank()) { plugin.msg(p, "§cBạn chưa ở trong tông môn nào."); return true; }
        if (plugin.core().sects() != null && !plugin.core().sects().isOwner(p, sect)) { plugin.msg(p, "§cChỉ Tông Chủ mới mở Tiệc Linh Tửu."); return true; }
        if (plugin.core().economy() == null || !plugin.core().economy().withdraw(p.getUniqueId(), 5000, "tieco_" + sect).isSuccess()) {
            plugin.msg(p, "§cCần §e5.000 Linh Thạch §cđể mở Tiệc Linh Tửu Tông Môn."); return true;
        }
        long until = System.currentTimeMillis() + 30L * 60_000L;
        plugin.getConfig().set("feast." + sect.toLowerCase(java.util.Locale.ROOT) + ".until", until);
        plugin.saveConfig();
        for (Player pl : Bukkit.getOnlinePlayers()) {
            if (sect.equalsIgnoreCase(plugin.core().sects().sectOf(pl))) {
                plugin.msg(pl, "§6✦ TIỆC LINH TỬU TÔNG MÔN §f— nhận §a+30% EXP tu luyện §ftrong 30 phút!");
            }
        }
        plugin.core().broadcast("§6✦ Tông môn §e" + sect + " §fđang mở Tiệc Linh Tửu 30 phút (+30% EXP)!");
        chronicle("Tông môn " + sect + " mở Tiệc Linh Tửu");
        return true;
    }
    public double feastMultiplier(Player p) {
        try {
            String sect = plugin.core().sects() == null ? "" : plugin.core().sects().sectOf(p);
            if (sect == null || sect.isBlank()) return 1.0;
            long until = plugin.getConfig().getLong("feast." + sect.toLowerCase(java.util.Locale.ROOT) + ".until", 0L);
            return until > System.currentTimeMillis() ? 1.30 : 1.0;
        } catch (Throwable ignored) { return 1.0; }
    }

    // ===================== /thienDao (Thiên Đạo Bảng titles) =====================
    private boolean handleThienDao(Player p) {
        var db = plugin.core().database();
        var key = new java.util.UUID(0L, 0L);
        String titles;
        try { titles = db.get(key, "thien_dao_titles"); } catch (Throwable ignored) { titles = null; }
        plugin.msg(p, "§6✦ THIÊN ĐẠO BẢNG — Danh Hiệu Độc Nhất ✦");
        if (titles == null || titles.isBlank()) {
            plugin.msg(p, "§7Chưa có chủ nhân danh hiệu nào. Các danh hiệu: Đan Đế, Chiến Thần, Thiên Hạ Đệ Nhất Tông, Cự Phú Vạn Bảo.");
        } else {
            for (String l : titles.split("\n")) {
                if (l.isBlank()) continue;
                String[] kv = l.split("=", 2);
                plugin.msg(p, "§e" + kv[0] + "§8: §f" + (kv.length > 1 ? kv[1] : "—"));
            }
        }
        plugin.msg(p, "§7Top 1 tuần tự động nhận danh hiệu khi chốt Top Tông Môn (CN 21:00) hoặc khi lập kỷ lục.");
        return true;
    }
    public void setUniqueTitle(String title, String ownerName) {
        try {
            var db = plugin.core().database();
            var key = new java.util.UUID(0L, 0L);
            String raw = db.get(key, "thien_dao_titles");
            java.util.LinkedHashMap<String, String> map = new java.util.LinkedHashMap<>();
            if (raw != null && !raw.isBlank()) {
                for (String l : raw.split("\n")) {
                    int i = l.indexOf('=');
                    if (i > 0) map.put(l.substring(0, i), l.substring(i + 1));
                }
            }
            String old = map.put(title, ownerName == null ? "" : ownerName);
            StringBuilder sb = new StringBuilder();
            for (var e : map.entrySet()) sb.append(e.getKey()).append('=').append(e.getValue()).append('\n');
            db.put(key, "thien_dao_titles", sb.toString());
            if (ownerName != null && !ownerName.equals(old)) {
                plugin.core().broadcast("§6✦ Danh hiệu độc nhất §e" + title + " §fthuộc về §b" + ownerName + "§f!");
            }
        } catch (Throwable ignored) { }
    }

    // ===================== Dynamic world events =====================
    public void startDynamicScheduler() {
        // Mỗi 60 giây kiểm tra: có bật sự kiện động (Thú Triều, Mưa Sao Băng) không.
        Bukkit.getScheduler().runTaskTimer(plugin, this::dynamicTick, 200L, 1200L);
    }
    private void dynamicTick() {
        try {
            if (!plugin.getConfig().getBoolean("dynamic-events.enabled", true)) return;
            long now = System.currentTimeMillis();
            // Mưa Sao Băng: mỗi 30 phút bật Linh Khí Bộc Phát 5 phút quanh toạ độ ngẫu nhiên trong world_hub
            long lastMeteor = plugin.getConfig().getLong("dynamic-events.last-meteor", 0L);
            if (now - lastMeteor > 30L * 60_000L && Bukkit.getWorld("world_hub") != null) {
                plugin.getConfig().set("dynamic-events.last-meteor", now);
                plugin.getConfig().set("dynamic-events.meteor-until", now + 5L * 60_000L);
                plugin.getConfig().set("dynamic-events.meteor-x", 100);
                plugin.getConfig().set("dynamic-events.meteor-z", 100);
                plugin.saveConfig();
                plugin.core().broadcast("§b✦ MƯA SAO BĂNG: Linh Khí Bộc Phát tại Thế Giới Sinh Tồn (100, 100) trong 5 phút — +100% EXP tu luyện!");
                chronicle("Mưa Sao Băng tại (100, 100)");
            }
            // Thú Triều: mỗi 60 phút spawn 8 quái yêu thú quanh (0, 0) world_hub
            long lastRush = plugin.getConfig().getLong("dynamic-events.last-rush", 0L);
            if (now - lastRush > 60L * 60_000L && Bukkit.getWorld("world_hub") != null) {
                plugin.getConfig().set("dynamic-events.last-rush", now);
                plugin.saveConfig();
                org.bukkit.World hub = Bukkit.getWorld("world_hub");
                if (hub != null) {
                    for (int i = 0; i < 8; i++) {
                        double ang = Math.PI * 2 * i / 8.0;
                        org.bukkit.Location loc = hub.getSpawnLocation().clone().add(Math.cos(ang) * 25, 2, Math.sin(ang) * 25);
                        try { hub.spawnEntity(loc, org.bukkit.entity.EntityType.ZOMBIE); } catch (Throwable ignored) { }
                    }
                    plugin.core().broadcast("§c✦ THÚ TRIỀU CÔNG THÀNH: Yêu thú đang tấn công khu ngoại vi Đại Sảnh! Hợp sức bảo vệ!");
                    chronicle("Thú Triều tấn công Đại Sảnh");
                }
            }
        } catch (Throwable ignored) { }
    }
    public double meteorMultiplier(Player p) {
        try {
            long until = plugin.getConfig().getLong("dynamic-events.meteor-until", 0L);
            if (until > System.currentTimeMillis()) return 2.0;
        } catch (Throwable ignored) { }
        return 1.0;
    }

    // ===================== /daugia (Vạn Bảo Lâu) =====================
    private boolean handleDauGia(Player p, String[] args) {
        if (args.length >= 2 && args[0].equalsIgnoreCase("dat")) {
            long bid;
            try { bid = Long.parseLong(args[1]); } catch (Throwable t) { plugin.msg(p, "§cSố tiền không hợp lệ."); return true; }
            long cur = plugin.getConfig().getLong("daugia.current-bid", 0L);
            String top = plugin.getConfig().getString("daugia.top-bidder", "");
            if (bid <= cur) { plugin.msg(p, "§cGiá phải cao hơn giá hiện tại (§e" + cur + "§c)."); return true; }
            if (plugin.core().economy() == null || !plugin.core().economy().withdraw(p.getUniqueId(), bid, "daugia_bid").isSuccess()) {
                plugin.msg(p, "§cKhông đủ Linh Thạch."); return true;
            }
            // hoàn tiền người giữ giá cũ
            if (top != null && !top.isBlank()) {
                Player old = Bukkit.getPlayerExact(top);
                if (old != null && plugin.core().economy() != null) plugin.core().economy().deposit(old.getUniqueId(), cur, "daugia_refund");
            }
            plugin.getConfig().set("daugia.current-bid", bid);
            plugin.getConfig().set("daugia.top-bidder", p.getName());
            plugin.saveConfig();
            plugin.core().broadcast("§6✦ Vạn Bảo Lâu: §e" + p.getName() + " §fđã trả giá §6" + bid + " Linh Thạch§f!");
            return true;
        }
        long cur = plugin.getConfig().getLong("daugia.current-bid", 0L);
        String top = plugin.getConfig().getString("daugia.top-bidder", "chưa có");
        plugin.msg(p, "§6✦ VẠN BẢO LÂU — ĐẤU GIÁ TRỰC TIẾP ✦");
        plugin.msg(p, "§fMón: §bThần Binh Độc Bản · Giá hiện tại: §6" + cur + " Linh Thạch §7· Người giữ giá: §e" + top);
        plugin.msg(p, "§e/daugia dat <số tiền> §7— đặt giá cao hơn");
        return true;
    }

    // ===================== helper customItem =====================
    private static ItemStack customItem(Material m, String name, String... lore) {
        ItemStack it = new ItemStack(m);
        var meta = it.getItemMeta();
        if (meta != null) {
            meta.displayName(TextStyle.legacyAllowBold(name));
            meta.setLore(java.util.Arrays.asList(lore));
            it.setItemMeta(meta);
        }
        return it;
    }

'''
    if anchor in s:
        s = s.replace(anchor, methods + anchor, 1)
        io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
        print('WorldExtraService v2 methods added')
    else:
        print('anchor missing')
else:
    print('already')

# Add dispatch cases in onCommand switch
if 'case "baisu"' not in s:
    old_sw = '''            case "baoquan": return handleBaoQuan(p);
            default: return false;'''
    new_sw = '''            case "baoquan": return handleBaoQuan(p);
            case "baisu": return handleBaiSu(p, args);
            case "daolu": return handleDaoLu(p, args);
            case "tieco": return handleTieCo(p);
            case "thiendao": return handleThienDao(p);
            case "daugia": return handleDauGia(p, args);
            default: return false;'''
    if old_sw in s:
        s = s.replace(old_sw, new_sw, 1)
        io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
        print('dispatch added')
    else:
        print('dispatch anchor missing')
else:
    print('dispatch exists')
