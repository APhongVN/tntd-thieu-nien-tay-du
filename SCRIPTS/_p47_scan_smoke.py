# -*- coding: utf-8 -*-
"""Scan the latest p24 smoke log for critical issues after P47 fixes."""
import io, glob, os, re, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

logs = sorted(glob.glob(r'SCRIPTS\logs\p24_p47_smoke*.log'), key=os.path.getmtime)
if not logs:
    print('NO LOGS')
    sys.exit(1)
path = logs[-1]
print('LOG:', path)
txt = io.open(path, encoding='utf-8', errors='replace').read()

checks = {
    'SE trauthanh loaded': 'Loaded enchant: trauthanh' in txt,
    'SE tuyquyencuong loaded': 'Loaded enchant: tuyquyencuong' in txt,
    'SE hanhphuc loaded': 'Loaded enchant: hanhphuc' in txt,
    'SE chopnhoang loaded': 'Loaded enchant: chopnhoang' in txt,
    'SE tuyquyenthan loaded': 'Loaded enchant: tuyquyenthan' in txt,
    'SE failed parse (trauthanh/tuyquyencuong)': ('action \'tough\' failed to parse' in txt) or ('action \'drain\' failed to parse' in txt),
    'SE piercing warn (pre-existing)': 'Failed to save default enchant: piercing' in txt,
    'Shop 6 sections loaded': 'Đã hoàn tất tải cấu hình mục 6' in txt,
    'Shop loaded 6 shops': 'Đã hoàn tất tải 6 cấu hình cửa hàng' in txt,
    'Shop slot warnings': ('slot' in txt.lower() and 'Moved' in txt) or 'shifted' in txt.lower(),
    'All 10 Phong plugins': all(('Phong%s (1.0.0)' % m) in txt or ('Phong%s (2.0.0)' % m) in txt for m in ['Boss','Bot','Craft','Economy','Guard','Npc','Ops','Rpg','Skills','World']),
    'Done (boot ok)': re.search(r'Done \(.+\)! For help', txt) is not None,
    'TEXTDISPLAY probe ok': 'HAS_TEXTDISPLAY' in txt,
}
for k, v in checks.items():
    print(('PASS' if v else 'FAIL'), '-', k)

errs = [l for l in txt.splitlines() if ('ERROR' in l and 'Spawn data' not in l) and 'joml' not in l]
print('ERROR lines (excl known):', len(errs))
for e in errs[:12]:
    print('  ', e[:180])
