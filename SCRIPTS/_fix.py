import io
p = r"SCRIPTS\p23_3a_inventory.py"
lines = io.open(p, encoding="utf-8").read().split("\n")
assert lines[226].strip().startswith('("plugins/GriefPreventionData'), lines[226]
assert lines[308].strip().startswith('"nguoi choi", "claim blocks'), lines[308]
assert lines[229].strip() == 'def main():', lines[229]
final = []
final += lines[0:226]
final += [lines[226], lines[308]]
final += lines[309:332]
final += ['', '']
final += lines[229:307]
io.open(p, 'w', encoding='utf-8', newline='\n').write('\n'.join(final) + '\n')
print('REPAIRED lines=', len(final))
import ast
ast.parse(io.open(p, encoding='utf-8').read())
print('SYNTAX OK')
