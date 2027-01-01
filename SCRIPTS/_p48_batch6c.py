# -*- coding: utf-8 -*-
"""P48 batch6c: talentSummary in PhongRpgPlugin + /donateshop GUI + plugin.yml."""
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

# 1. PhongRpgPlugin.talentSummary
p = 'PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/PhongRpgPlugin.java'
s = io.open(p, encoding='utf-8').read()
if 'public String talentSummary(' not in s:
    anchor = '    public PhongCore core() { return core; }'
    method = '''    /** P48: tóm tắt Thiên Phú theo Tộc hiện tại cho Sidebar. */
    public String talentSummary(Player p) {
        if (p == null || rpg == null) return "0 điểm";
        try {
            RaceCatalog.RaceType r = rpg.raceTypeOf(p.getUniqueId());
            if (r == null) return "0 điểm";
            return r.display + " · " + r.passiveName;
        } catch (Throwable ignored) { return "0 điểm"; }
    }

'''
    if anchor in s:
        s = s.replace(anchor, method + anchor, 1)
        io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
        print('talentSummary added')
    else:
        print('anchor missing')
else:
    print('talentSummary already')
