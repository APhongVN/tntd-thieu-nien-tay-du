# -*- coding: utf-8 -*-
# Extract embedded enchants/piercing.yml from SuperEnchants jar to see the default schema
import zipfile, io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')
jar = r'STAGING\P38_SMOKE_TEST\plugins\SuperEnchants-4.6.2-all.jar'
z = zipfile.ZipFile(jar)
names = [n for n in z.namelist() if 'piercing' in n.lower() or (n.startswith('enchants/') and n.endswith('.yml'))]
print('MATCHES:', names[:10])
for n in names:
    if n.lower().endswith('piercing.yml'):
        data = z.read(n).decode('utf-8', errors='replace')
        print('=====', n, '=====')
        print(data)
