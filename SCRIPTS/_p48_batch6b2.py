# -*- coding: utf-8 -*-
"""P48 batch6b2: Sidebar them Thien Phu + Linh Thach Thuong Co + Quan ly DonateShop."""
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

# 1. PhongCore: helper lttcOf + donate shop command + sidebar lines
p = 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/PhongCore.java'
s = io.open(p, encoding='utf-8').read()
if 'lttcOf(' not in s:
    anchor = '    /** Tên tướng trên Sidebar:'
    helper = '''    /** P48: số dư Linh Thạch Thượng Cổ (PX Donate) — lưu config donate.balance.<uuid>. */
    public long lttcOf(Player p) {
        if (p == null) return 0L;
        return getConfig().getLong("donate.balance." + p.getUniqueId(), 0L);
    }

    public long addLttc(Player p, long amount) {
        if (p == null || amount == 0) return 0L;
        long next = Math.max(0L, lttcOf(p) + amount);
        getConfig().set("donate.balance." + p.getUniqueId(), next);
        saveConfig();
        return next;
    }

'''
    s = s.replace(anchor, helper + anchor, 1)
    # sidebar lines: insert after The bai line
    old_sb = '                out.add("§9│ §f" + TextStyle.smallCapsVi("Thẻ bài") + ": §e" + cardCountOf(p) + "§8/§e21");\n                out.add("§9│ §f" + TextStyle.smallCapsVi("Tông môn") + ": §b" + clanOf(p));'
    new_sb = '''                out.add("§9│ §f" + TextStyle.smallCapsVi("Thẻ bài") + ": §e" + cardCountOf(p) + "§8/§e21");
                out.add("§9│ §f" + TextStyle.smallCapsVi("Tông môn") + ": §b" + clanOf(p));
                out.add("§9│ §f" + TextStyle.smallCapsVi("Thiên phú") + ": §d" + talentOf(p));
                out.add("§9│ §f" + TextStyle.smallCapsVi("Linh Thạch Thượng Cổ") + ": §6" + lttcOf(p));'''
    if old_sb in s:
        s = s.replace(old_sb, new_sb, 1)
        print('sidebar lines added')
    else:
        print('sidebar anchor missing')
    io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
else:
    print('lttc already')
