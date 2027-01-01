# -*- coding: utf-8 -*-
"""P48 batch16: Create separate AuthMe lobby world setup (world_auth with barrier floor only) via script + config
+ TPA plugin? skip. Also docs: update command reference with new commands (DOC-03), README quick list."""
import io, sys, os
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

print('=== Commands.yml overrides ===')
for p in ['STAGING/P38_SMOKE_TEST/commands.yml', 'STAGING/P27_TEST_READY/commands.yml']:
    if os.path.exists(p):
        t = io.open(p, encoding='utf-8', errors='replace').read()
        print(p, len(t)); print(t[:1500])

print('=== DOCUMENTATION command reference ===')
for root, dirs, files in os.walk('DOCUMENTATION'):
    for f in files:
        if 'COMMAND' in f.upper() or 'LENH' in f.upper():
            print(os.path.join(root, f))
print('=== plugin list total ===')
pl = io.open('STAGING/P38_SMOKE_TEST/plugins/PhongCore/config.yml', encoding='utf-8', errors='replace').read()
print('done')
