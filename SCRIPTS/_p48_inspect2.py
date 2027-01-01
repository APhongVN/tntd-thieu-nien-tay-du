# -*- coding: utf-8 -*-
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')
s = io.open('STAGING/P38_SMOKE_TEST/plugins/PhongNpc/config.yml', encoding='utf-8').read()
for key in ['world_hoa_qua_son', 'world_long_cung', 'world_dia_phu', 'world_thien_dinh', 'world_tay_thien']:
    print(key, key in s)
print('--- nhanh trong PhongCore')
c = io.open('PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/PhongCore.java', encoding='utf-8').read()
i = c.find('private boolean handleTongMon')
print(c[i:i+1700])
print('--- home world names')
w = io.open('PROJECTS/PhongWorld/src/main/java/vn/tntd/world/RealmWorldBootstrap.java', encoding='utf-8').read()
print(w[:2500])
