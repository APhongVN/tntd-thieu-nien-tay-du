# -*- coding: utf-8 -*-
"""P48 batch6b: wire KyNgoService into PhongWorldPlugin + config keys."""
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

p = 'PROJECTS/PhongWorld/src/main/java/vn/tntd/world/PhongWorldPlugin.java'
s = io.open(p, encoding='utf-8').read()
if 'KyNgoService' not in s:
    s = s.replace('    private WorldIntegrityCheck integrity;',
                  '    private WorldIntegrityCheck integrity;\n    private KyNgoService kyNgo;', 1)
    s = s.replace('        integrity = new WorldIntegrityCheck(this);',
                  '        integrity = new WorldIntegrityCheck(this);\n        kyNgo = new KyNgoService(this);\n        getServer().getPluginManager().registerEvents(kyNgo, this);', 1)
    io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
    print('PhongWorldPlugin KyNgo wired')
else:
    print('PhongWorldPlugin already')

# config keys for PhongWorld source + staging
for cfg in ['PROJECTS/PhongWorld/src/main/resources/config.yml',
            'STAGING/P38_SMOKE_TEST/plugins/PhongWorld/config.yml',
            'STAGING/P27_TEST_READY/plugins/PhongWorld/config.yml']:
    try:
        t = io.open(cfg, encoding='utf-8').read()
    except FileNotFoundError:
        print('missing', cfg); continue
    if 'kyngo:' not in t:
        t = t.rstrip('\n') + '\nkyngo:\n  enabled: true\n  chance-mine: 0.008\n  chance-herb: 0.004\n  ttl-seconds: 600\n'
        io.open(cfg, 'w', encoding='utf-8', newline='\n').write(t)
        print('kyngo config added:', cfg)
    else:
        print('kyngo already:', cfg)
print('DONE')
