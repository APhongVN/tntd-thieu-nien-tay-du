# -*- coding: utf-8 -*-
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')
import re
s = io.open('STAGING/P38_SMOKE_TEST/plugins/PhongNpc/config.yml', encoding='utf-8').read()
ids = re.findall(r'- id: (\S+)', s)
names = re.findall(r'    name: "([^"]+)"', s)
acts = re.findall(r'    action: "([^"]+)"', s)
print(len(ids))
for t in zip(ids, names, acts):
    print(t)
print('--- lineages in PhongCore config')
c = io.open('PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/PhongCore.java', encoding='utf-8').read()
print('clan create calls:', len(re.findall(r'clans\.list', c)))
idx = c.find('handleTongMon')
print(c[idx:idx+1500])
