# -*- coding: utf-8 -*-
import json, io, sys, glob, os
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')
p = glob.glob(r'C:\Users\ASUS\.gemini\antigravity\brain\5781e41d-3e6f-4a36-be65-fe4a5b207fce\.user_uploaded\media_1798739957874_e9e9df7d.json')[0]
d = json.load(io.open(p, encoding='utf-8'))
out = r'SCRIPTS\_p48_scorecard_notes.txt'
lines = []
lines.append('VERDICT: %s' % d.get('verdict'))
lines.append('SCORES: %s' % json.dumps(d.get('scores'), ensure_ascii=False))
for k, v in d.get('sectionNotes', {}).items():
    if v:
        lines.append('SECTION %s: %s' % (k, v))
for k, v in d.get('criterionNotes', {}).items():
    if v and v.strip():
        lines.append('[%s] %s :: %s' % (d['status'].get(k, '?'), k, v))
# include failures without notes
no_note_fails = [k for k, v in d['status'].items() if v != 'pass' and not (d.get('criterionNotes', {}).get(k) or '').strip()]
lines.append('NO_NOTE_NONPASS: %s' % ', '.join(no_note_fails))
lines.append('SESSION FINAL NOTES:')
lines.append(d.get('session', {}).get('finalNotes', ''))
io.open(out, 'w', encoding='utf-8').write('\n'.join(lines))
print('WROTE', out, 'lines', len(lines))
