# -*- coding: utf-8 -*-
import io, sys, os, re
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

print('=== data folder ===')
for root, dirs, files in os.walk('.'):
    if any(x in root for x in ['\\.git', '\\BACKUPS', '\\build', '\\node_modules', '\\libraries', '\\cache']):
        dirs[:] = []
        continue
    for f in files:
        low = f.lower()
        if ('kyngo' in low or 'island' in low or 'bounty' in low or 'bount' in low or 'lichsu' in low or 'codex' in low or 'dogiam' in low or 'giftcode' in low):
            print(os.path.join(root, f))

print('=== SettingsGui rest ===')
s = io.open('PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/gui/SettingsGui.java', encoding='utf-8', errors='replace').read()
print(s[3500:])
