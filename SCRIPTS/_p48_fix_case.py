import io
p = 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/PhongCore.java'
s = io.open(p, encoding='utf-8').read()
old = '            case "tongmon":\n            case "giatoc" -> {\n                if (args.length == 1) {'
new = '            case "tongmon", "giatoc" -> {\n                if (args.length == 1) {'
assert old in s
io.open(p, 'w', encoding='utf-8', newline='\n').write(s.replace(old, new, 1))
print('fixed case')
