# -*- coding: utf-8 -*-
import io, os, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')
needles = ['Nhị Lang Thần Dương Tiễn','Quan Thế Âm Bồ Tát','Địa Tạng Vương Bồ Tát','Thác Tháp Lý Thiên Vương','Bạch Long Mã Tiểu Bạch','Trấn Nguyên Tử Đại Tiên']
for root in ['PROJECTS', 'STAGING/P38_SMOKE_TEST/plugins/PhongRpg', 'RESOURCEPACKS', 'content']:
    if not os.path.isdir(root): continue
    for dp, dn, fn in os.walk(root):
        if any(x in dp for x in ['\\build\\', '/build/', '.gradle', 'ThieuNienTayDu', 'TntdBackup', 'ThieuNienTayDu']):
            continue
        for f in fn:
            if not f.endswith(('.java','.yml','.json','.txt')): continue
            p = os.path.join(dp, f)
            try:
                t = io.open(p, encoding='utf-8', errors='ignore').read()
            except Exception: continue
            for n in needles:
                if n in t:
                    print(os.path.relpath(p).replace('\\','/'), '::', n, 'x', t.count(n))
                    break
