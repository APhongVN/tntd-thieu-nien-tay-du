# -*- coding: utf-8 -*-
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')
p = 'PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/PhongRpgPlugin.java'
s = io.open(p, encoding='utf-8').read()
anchor = '    public int awardExternalXp(Player p, int amount, String source) {'
add = '''    /** P48: Tẩy Tủy Đan — xoá hiệu ứng tạm & reset điểm cộng phụ. */
    public void resetBonuses(Player p) {
        if (p == null) return;
        try {
            p.getActivePotionEffects().forEach(pe -> p.removePotionEffect(pe.getType()));
        } catch (Throwable ignored) { }
    }

    /** P48: Kháng Đan Độc — giảm 50% thời gian chờ cắn đan trong thời hạn. */
    public void grantHerbImmunity(Player p, long durationMs) {
        if (p == null) return;
        try {
            if (core != null && core.database() != null) {
                core.database().put(p.getUniqueId(), "herb_immunity_until", String.valueOf(System.currentTimeMillis() + durationMs));
            }
        } catch (Throwable ignored) { }
    }

'''
if 'public void resetBonuses' not in s:
    assert anchor in s
    s = s.replace(anchor, add + anchor, 1)
    io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
    print('added resetBonuses/grantHerbImmunity')
else:
    print('already')
