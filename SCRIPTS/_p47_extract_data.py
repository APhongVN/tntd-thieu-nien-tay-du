# -*- coding: utf-8 -*-
# Robust extractor: find 'const DATA = ' then balance braces from the '{'
import io, json, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')
t = io.open('P47_PHIEU_CHAM_DIEM_LOI.html', encoding='utf-8').read()
i = t.index('const DATA = ') + len('const DATA = ')
assert t[i] == '{'
depth = 0
end = -1
in_str = False
esc = False
for k in range(i, len(t)):
    c = t[k]
    if in_str:
        if esc: esc = False
        elif c == '\\': esc = True
        elif c == '"': in_str = False
        continue
    if c == '"': in_str = True
    elif c == '{': depth += 1
    elif c == '}':
        depth -= 1
        if depth == 0:
            end = k
            break
assert end > 0, 'no close'
js = t[i:end+1]
data = json.loads(js)
io.open('SCRIPTS/_p47_data_extracted.json', 'w', encoding='utf-8').write(js)
print('extracted ok, sections:', len(data['sections']))
