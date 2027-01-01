# -*- coding: utf-8 -*-
"""P48 batch6b2b: add talentOf helper in PhongCore."""
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')
p = 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/PhongCore.java'
s = io.open(p, encoding='utf-8').read()
if 'private String talentOf(' not in s:
    anchor = '    /** P48: số dư Linh Thạch Thượng Cổ (PX Donate) — lưu config donate.balance.<uuid>. */'
    helper = '''    /** P48: dòng Thiên Phú trên Sidebar (lấy theo Tộc hiện tại, mặc định 0 điểm). */
    private String talentOf(Player p) {
        if (p == null) return "0 điểm";
        try {
            var rpg = Bukkit.getPluginManager().getPlugin("PhongRpg");
            if (rpg != null) {
                Object v = rpg.getClass().getMethod("talentSummary", Player.class).invoke(rpg, p);
                if (v != null && !String.valueOf(v).isBlank()) return String.valueOf(v);
            }
        } catch (Throwable ignored) { }
        return "0 điểm";
    }

'''
    s = s.replace(anchor, helper + anchor, 1)
    io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
    print('talentOf added')
else:
    print('talentOf already')
