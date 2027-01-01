# -*- coding: utf-8 -*-
"""P48 batch23: Wire sect alchemy points on consume pill in PhongRpg/PhongCraft? Hook in RpgService.addXp source "alchemy"
would be simpler: when MaterialService.onConsume handles a pill id (gen_tu_linh_dan etc.), call core.sects().addAlchemyPoint(p, 50).
Also Thien Dao Bang auto title: when sect top changes setUniqueTitle('Thiên Hạ Đệ Nhất Tông', ownerName) in SectService.hourlyTick."""
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

# 1. PhongCraft MaterialService.onConsume -> add alchemy point
p = 'PROJECTS/PhongCraft/src/main/java/vn/tntd/craft/MaterialService.java'
s = io.open(p, encoding='utf-8').read()
if 'addAlchemyPoint' not in s:
    # find onConsume body start
    i = s.find('public void onConsume(PlayerItemConsumeEvent e) {')
    if i >= 0:
        # insert at end of method: find next "\n    }" after i
        j = s.find('\n    }\n', i)
        if j > i:
            ins = '''
        try {
            if (core != null && core.sects() != null && core.sects().sectOf(p) != null && !core.sects().sectOf(p).isBlank()) {
                String idTxt = String.valueOf(e.getItem().getItemMeta() != null && e.getItem().getItemMeta().getPersistentDataContainer() != null ? e.getItem().getItemMeta().getPersistentDataContainer().get(new NamespacedKey(plugin, "phong_item_id"), PersistentDataType.STRING) : "");
                if (idTxt.startsWith("gen_") || idTxt.contains("_dan")) core.sects().addAlchemyPoint(p, 50L);
            }
        } catch (Throwable ignored) { }'''
            s = s[:j] + ins + s[j:]
            io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
            print('alchemy point hook added')
        else:
            print('onConsume closing not found')
    else:
        print('onConsume not found')
else:
    print('alchemy hook exists')

# 2. SectService.hourlyTick top broadcast -> set unique title
sp = 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/SectService.java'
ss = io.open(sp, encoding='utf-8').read()
if 'setUniqueTitle' not in ss:
    # find hourlyTick broadcast block
    i = ss.find('private void hourlyTick()')
    print(ss[i:i+1700] if i>=0 else 'no hourlyTick')
