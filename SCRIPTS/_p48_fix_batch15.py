# -*- coding: utf-8 -*-
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

# 1. Remove unused Enemy import from MobHealthTagTask
p = 'PROJECTS/PhongWorld/src/main/java/vn/tntd/world/MobHealthTagTask.java'
s = io.open(p, encoding='utf-8').read()
s = s.replace('import org.bukkit.entity.Enemy;\n', '')
io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
print('MobHealthTagTask import fixed')

# 2. Update BotHelperLiveSourceTest expectation to new unified prefix
t = 'PROJECTS/PhongBot/src/test/java/vn/tntd/bot/BotHelperLiveSourceTest.java'
ts = io.open(t, encoding='utf-8').read()
ts = ts.replace('assertEquals("[BotHelper-TNTD]", BotHelper.PREFIX.replaceAll("§.", "").trim());',
                'assertEquals("[TNTD]", BotHelper.PREFIX.replaceAll("§.", "").trim());')
io.open(t, 'w', encoding='utf-8', newline='\n').write(ts)
print('BotHelperLiveSourceTest updated')
