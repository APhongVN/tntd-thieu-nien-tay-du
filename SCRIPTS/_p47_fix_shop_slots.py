# -*- coding: utf-8 -*-
import os, io, re

roots = [
    r'STAGING\P38_SMOKE_TEST\plugins\EconomyShopGUI\sections',
    r'STAGING\P27_TEST_READY\plugins\EconomyShopGUI\sections',
]

slots = {
    'Blocks.yml': 10,
    'Mining.yml': 11,
    'Farming.yml': 12,
    'Food.yml': 13,
    'Potions.yml': 14,
    'Decoration.yml': 15,
}

for r in roots:
    if not os.path.isdir(r):
        print('MISSING DIR', r)
        continue
    for name, slot in slots.items():
        p = os.path.join(r, name)
        if not os.path.isfile(p):
            print('MISSING', p)
            continue
        with io.open(p, 'r', encoding='utf-8') as f:
            txt = f.read()
        # unique slot per section
        txt2 = re.sub(r'(?m)^slot:\s*\d+\s*$', 'slot: %d' % slot, txt, count=1)
        # remove duplicated double color code "&7&7"
        txt2 = txt2.replace('&7&7', '&7')
        if txt2 != txt:
            with io.open(p, 'w', encoding='utf-8', newline='\n') as f:
                f.write(txt2)
            print('PATCHED', os.path.join(r, name), '-> slot', slot)
        else:
            print('NOCHANGE', os.path.join(r, name))
