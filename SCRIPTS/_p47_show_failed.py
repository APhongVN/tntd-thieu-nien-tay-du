# -*- coding: utf-8 -*-
import io, json, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')
p = r'SCRIPTS\_p47_failed_criteria.txt'
txt = io.open(p, encoding='utf-8').read()
print(len(txt))
print(txt[:6000])
