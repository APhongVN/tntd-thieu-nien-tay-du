# -*- coding: utf-8 -*-
import io, sys, re
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

print('=== SectService methods list ===')
s = io.open('PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/SectService.java', encoding='utf-8').read()
print('\n'.join(l.strip() for l in s.splitlines() if re.match(r'\s*public ', l))[:2500])

print('=== PhongWorld plugin.yml commands ===')
print(io.open('PROJECTS/PhongWorld/src/main/resources/plugin.yml', encoding='utf-8').read()[500:2600])

print('=== PhongWorld EventCalendarService methods ===')
e = io.open('PROJECTS/PhongWorld/src/main/java/vn/tntd/world/EventCalendarService.java', encoding='utf-8', errors='replace').read()
print('\n'.join(l.strip() for l in e.splitlines() if re.match(r'\s*public ', l))[:2000])

print('=== PhongBoss spawn API ===')
b = io.open('PROJECTS/PhongBoss/src/main/java/vn/tntd/boss/BossService.java', encoding='utf-8', errors='replace').read()
print('\n'.join(l.strip() for l in b.splitlines() if re.match(r'\s*public ', l))[:1200])
