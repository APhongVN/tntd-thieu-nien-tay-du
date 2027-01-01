# -*- coding: utf-8 -*-
import json, io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')
p = r'C:\Users\ASUS\.gemini\antigravity\brain\5781e41d-3e6f-4a36-be65-fea5b207fce\.user_uploaded\media_1798739957874_e9e9df7d.json'
import glob, os
cands = glob.glob(r'C:\Users\ASUS\.gemini\antigravity\brain\5781e41d-3e6f-4a36-be65-fe4a5b207fce\.user_uploaded\media_1798739957874_e9e9df7d.json')
d = json.load(io.open(cands[0], encoding='utf-8'))
print('=== VERDICT ==='); print(d.get('verdict'))
print('=== SCORES ==='); print(json.dumps(d.get('scores'), ensure_ascii=False, indent=1))
print('=== SECTION NOTES ===')
for k,v in d.get('sectionNotes', {}).items():
    if v and v.strip() and v.strip() != '':
        print(k, '::', v[:2000])
print('=== STATUS SUMMARY ===')
from collections import Counter
print(Counter(d.get('status', {}).values()))
print('=== NON-PASS CRITERIA ===')
for k,v in d.get('status', {}).items():
    if v != 'pass':
        note = d.get('criterionNotes', {}).get(k, '')
        print(k, v, '::', note[:1000])
print('=== JOURNEY NOTES ==='); print(json.dumps(d.get('journeyNotes'), ensure_ascii=False)[:2000])
print('=== JOURNEY ==='); print(json.dumps(d.get('journey'), ensure_ascii=False)[:2000])
print('=== FINAL NOTES ==='); print(d.get('session', {}).get('finalNotes', '')[:2000])
