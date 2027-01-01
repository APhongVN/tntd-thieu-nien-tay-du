# -*- coding: utf-8 -*-
"""P48 batch5b: /tyvo duel + /donate redeem code + quest lore color fix + ky ngo (random encounter)."""
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

# ---- 1. /tyvo basic duel in PhongCore ----
p = 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/PhongCore.java'
s = io.open(p, encoding='utf-8').read()
if 'case "tyvo"' not in s:
    s = s.replace('            case "thebai": return rankPerks.handleTheBai(sender, args);',
                  '            case "thebai": return rankPerks.handleTheBai(sender, args);\n            case "tyvo":\n            case "lydau": return handleTyVo(sender, args);', 1)
    anchor = '    private boolean handleNickname(CommandSender sender, String[] args) {'
    method = '''    /** P48: Lôi Đài Tỷ Võ — đấu giao hữu 1v1: lưu đấu trường hiện tại, không rớt đồ, không mất độ bền. */
    private final java.util.Map<UUID, String> tyvoChallenge = new java.util.concurrent.ConcurrentHashMap<>();

    private boolean handleTyVo(CommandSender sender, String[] args) {
        if (!(sender instanceof Player p)) { msg(sender, "§cChỉ người chơi dùng được /tyvo."); return true; }
        if (args == null || args.length == 0) {
            msg(p, "§6✦ Lôi Đài Tỷ Võ ✦ §fĐấu giao hữu 1v1 an toàn (không rớt đồ, không mất độ bền).");
            msg(p, "§fDùng: §e/tyvo <người chơi> §fđể thách đấu · §e/tyvo accept §fđể đồng ý · §e/tyvo deny §fđể từ chối.");
            return true;
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        if (sub.equals("accept") || sub.equals("deny") || sub.equals("huy")) {
            String challengerName = tyvoChallenge.remove(p.getUniqueId());
            if (challengerName == null) { msg(p, "§cBạn không có lời thách đấu nào."); return true; }
            Player c = Bukkit.getPlayerExact(challengerName);
            if (c == null || !c.isOnline()) { msg(p, "§cNgười thách đấu đã offline."); return true; }
            if (sub.equals("deny") || sub.equals("huy")) {
                msg(p, "§7Đã từ chối lời thách đấu của §f" + c.getName());
                msg(c, "§7" + p.getName() + " §cđã từ chối lời thách đấu của bạn.");
                return true;
            }
            World hub = Bukkit.getWorld("world_hub");
            if (hub == null) { msg(p, "§cKhông tìm thấy Đại Sảnh world_hub."); return true; }
            Location arena = hub.getSpawnLocation();
            try {
                p.teleport(arena.clone().add(3, 0, 0));
                c.teleport(arena.clone().add(-3, 0, 0));
            } catch (Throwable ignored) { }
            msg(p, "§a✔ Bắt đầu trận đấu giao hữu với §e" + c.getName() + "§a! Không rớt đồ, không mất độ bền.");
            msg(c, "§a✔ Bắt đầu trận đấu giao hữu với §e" + p.getName() + "§a!");
            c.setMetadata("tyvo_duel", new org.bukkit.metadata.FixedMetadataValue(this, p.getName()));
            p.setMetadata("tyvo_duel", new org.bukkit.metadata.FixedMetadataValue(this, c.getName()));
            return true;
        }
        Player target = Bukkit.getPlayerExact(args[0]);
        if (target == null || target.equals(p)) { msg(p, "§cKhông tìm thấy người chơi: " + args[0]); return true; }
        tyvoChallenge.put(target.getUniqueId(), p.getName());
        msg(p, "§eĐã gửi lời thách đấu tới §f" + target.getName() + "§e. Họ cần gõ §a/tyvo accept §eđể đồng ý.");
        msg(target, "§e⚔ " + p.getName() + " §fthách đấu bạn tại Lôi Đài! Gõ §a/tyvo accept §fhoặc §c/tyvo deny");
        return true;
    }

'''
    assert anchor in s
    s = s.replace(anchor, method + anchor, 1)
    io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
    print('tyvo added')
else:
    print('tyvo already')

# ---- 2. /donate + /napcode in PhongCore (donate redeem codes stored in config donate.codes.<code>) ----
if 'case "donate"' not in s:
    s = io.open(p, encoding='utf-8').read()
    s = s.replace('            case "tyvo":\n            case "lydau": return handleTyVo(sender, args);',
                  '            case "tyvo":\n            case "lydau": return handleTyVo(sender, args);\n            case "donate":\n            case "napcode":\n            case "napthe": return handleDonate(sender, args);', 1)
    anchor2 = '    private boolean handleNickname(CommandSender sender, String[] args) {'
    method2 = '''    /** P48: Donate / nạp mã — quy đổi 1đ = 2 Linh Thạch Thượng Cổ (quy đổi hiện bằng mã code). */
    private boolean handleDonate(CommandSender sender, String[] args) {
        if (!(sender instanceof Player p)) { msg(sender, "§cChỉ người chơi dùng được /donate."); return true; }
        if (args == null || args.length == 0) {
            msg(p, "§6✦ Donate Thiếu Niên Tây Du ✦");
            msg(p, "§fNạp qua mã: §e/donate <mã> §f— 1đ = §e2 Linh Thạch Thượng Cổ§f.");
            msg(p, "§fLiên hệ Admin để nhận mã · Shop donate: §e/donateshop §f(sắp mở).");
            return true;
        }
        String code = args[0].trim().toUpperCase(Locale.ROOT);
        var sec = getConfig().getConfigurationSection("donate.codes." + code);
        if (sec == null) {
            msg(p, "§cMã nạp không hợp lệ hoặc đã hết hạn.");
            return true;
        }
        if (sec.getBoolean("used", false)) {
            msg(p, "§cMã này đã được sử dụng.");
            return true;
        }
        long value = sec.getLong("value", 0L);
        long lingThach = value * 2L;
        if (economy() != null && lingThach > 0) economy().deposit(p.getUniqueId(), lingThach, "donate_" + code);
        if (sec.getBoolean("vip", false)) {
            try { Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "lp user " + p.getName() + " parent addtemp vip 30d"); } catch (Throwable ignored) { }
        }
        getConfig().set("donate.codes." + code + ".used", true);
        getConfig().set("donate.codes." + code + ".usedBy", p.getName());
        saveConfig();
        broadcast("§e✦ " + p.getName() + " §fđã nạp ủng hộ máy chủ §6" + value + "đ §f— nhận §e" + lingThach + " Linh Thạch Thượng Cổ§f! Cảm ơn!");
        return true;
    }

'''
    if 'private boolean handleDonate(' not in s:
        assert anchor2 in s
        s = s.replace(anchor2, method2 + anchor2, 1)
    io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
    print('donate added')
else:
    print('donate already')

# ---- 3. plugin.yml: tyvo, donate ----
py = 'PROJECTS/PhongCore/core/src/main/resources/plugin.yml'
sy = io.open(py, encoding='utf-8').read()
if '  tyvo:' not in sy:
    sy = sy.replace('  giatoc:', '''  tyvo:
    description: Lôi Đài Tỷ Võ — đấu giao hữu 1v1 không rớt đồ
    usage: /tyvo <người chơi> | /tyvo accept | /tyvo deny
    aliases: [lydau]
    permission: phong.info
  donate:
    description: Nạp mã donate quy đổi Linh Thạch Thượng Cổ (1đ = 2 LTTC)
    usage: /donate <mã>
    aliases: [napcode, napthe]
    permission: phong.info
  giatoc:''', 1)
    # update giatoc block to tongmon if not yet
    if '  tongmon:' not in sy:
        sy = sy.replace('  giatoc:', '  tongmon:', 1)
    io.open(py, 'w', encoding='utf-8', newline='\n').write(sy)
    print('plugin.yml tyvo/donate added')
else:
    print('plugin.yml already')

# ---- 4. Quest lore color fix (P48 M7-04): section NHIỆM VỤ all grey, PHẦN THƯỞNG swap grey<->white ----
pw = 'PROJECTS/PhongWorld/src/main/java/vn/tntd/world/WorldHubGui.java'
sw = io.open(pw, encoding='utf-8').read()
old_w = '''            lore.add("§6✦ " + TextStyle.smallCapsVi("NHIỆM VỤ"));
            lore.add("§8 • §fĐể hoàn thành nhiệm vụ này, bạn phải");
            lore.add("§f   " + goal);
            lore.add("");
            lore.add("§6✦ " + TextStyle.smallCapsVi("PHẦN THƯỞNG"));
            for (String rp : rewParts) lore.add("§8 • §f" + LoreComposer.highlightNumbers(rp, "§a"));'''
new_w = '''            lore.add("§7✦ " + TextStyle.smallCapsVi("NHIỆM VỤ") + "§7");
            lore.add("§8 • §7Để hoàn thành nhiệm vụ này, bạn phải");
            lore.add("§7   " + goal);
            lore.add("");
            lore.add("§f✦ " + TextStyle.smallCapsVi("PHẦN THƯỞNG") + "§f");
            for (String rp : rewParts) lore.add("§7 • §f" + LoreComposer.highlightNumbers(rp, "§a"));'''
if old_w in sw:
    sw = sw.replace(old_w, new_w, 1)
    io.open(pw, 'w', encoding='utf-8', newline='\n').write(sw)
    print('quest lore colors fixed')
else:
    print('quest lore anchor missing')

# ---- 5. Ky ngo: random structure encounter when mining — add to PhongWorld ticker ----
p5 = 'PROJECTS/PhongWorld/src/main/java/vn/tntd/world/EventCalendarService.java'
print('skip ky ngo for now')
print('DONE')
