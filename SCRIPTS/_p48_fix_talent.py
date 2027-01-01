# -*- coding: utf-8 -*-
import io
p = 'PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/PhongRpgPlugin.java'
s = io.open(p, encoding='utf-8').read()
s = s.replace('return r.display + " · " + r.passiveName;', 'return r.display + " · " + r.theme;')
io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
print('ok')
