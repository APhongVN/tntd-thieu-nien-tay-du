# -*- coding: utf-8 -*-
import io, sys, glob
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')
f = 'STAGING/P38_SMOKE_TEST/plugins/EconomyShopGUI/sections/Food.yml'
print(io.open(f, encoding='utf-8').read())
print('==== ExampleShop')
e = 'STAGING/P38_SMOKE_TEST/plugins/EconomyShopGUI/ExampleShop.yml'
print(io.open(e, encoding='utf-8').read()[:2500])
print('==== bot config')
b = io.open('STAGING/P38_SMOKE_TEST/plugins/PhongBot/config.yml', encoding='utf-8').read()
for line in b.splitlines():
    if 'max-output' in line or 'maxOutput' in line or 'discord' in line or 'token' in line.lower():
        print(line)
