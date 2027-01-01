import io
p = 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/gui/NicknameGui.java'
s = io.open(p, encoding='utf-8').read()
s = s.replace('String activeTag = ns.activeTagId(player.getUniqueId());', 'String activeTag = ns.activeTagId(p.getUniqueId());')
io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
print('fixed p')
