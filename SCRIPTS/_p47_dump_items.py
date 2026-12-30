# -*- coding: utf-8 -*-
"""Dump all checklist items: id + has_cmds + text, to craft full command map."""
import io, json, re, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

html = io.open('P47_CHECKLIST_PLAYTEST.html', encoding='utf-8').read()
i = html.index('const DATA = ')
e = html.index(';\n', i)
data = json.loads(html[i+12:e])

total = 0
no_cmd = 0
for s in data['sections']:
    print('=== SECTION %s: %s ===' % (s['num'], s['title']))
    for it in s['items']:
        total += 1
        cmds = it.get('cmds', [])
        if not cmds:
            no_cmd += 1
            print('  [%s] NO-CMD :: %s' % (it['id'], it['text'][:90]))
        else:
            print('  [%s] cmds=%d :: %s' % (it['id'], len(cmds), it['text'][:60]))
print('TOTAL=%d NO_CMD=%d' % (total, no_cmd))
