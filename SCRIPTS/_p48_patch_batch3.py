# -*- coding: utf-8 -*-
"""P48 batch 3: rename giatoc -> tongmon (+alias giatoc), add /canhgioi alias to stats, add /tyvo basic duel arena command stub, update plugin.yml."""
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

def patch(path, old, new, label):
    s = io.open(path, encoding='utf-8').read()
    if old not in s:
        print('MISS', label, 'in', path)
        return False
    io.open(path, 'w', encoding='utf-8', newline='\n').write(s.replace(old, new, 1))
    print('PATCHED', label)
    return True

# 1. PhongCore plugin.yml: giatoc -> tongmon with alias giatoc
patch('PROJECTS/PhongCore/core/src/main/resources/plugin.yml',
'''  giatoc:
    description: Quản lý Gia Tộc (create, join, leave, info, list)
    usage: /giatoc <create|join|leave|info|list> [tên]
    permission: phong.info''',
'''  tongmon:
    description: Quản lý Tông Môn (create, join, leave, info, list)
    usage: /tongmon <create|join|leave|info|list> [tên]
    aliases: [giatoc, tongmen]
    permission: phong.info''',
'tongmon command')

# 2. PhongCore onCommand: handle tongmon & giatoc
patch('PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/PhongCore.java',
'            case "giatoc": return rankPerks.handleGiaToc(sender, args);',
'            case "tongmon":\n            case "giatoc": return rankPerks.handleGiaToc(sender, args);',
'tongmon dispatch')

# 3. Tab-complete tongmon
patch('PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/PhongCore.java',
'            case "giatoc" -> {\n                if (args.length == 1) {',
'            case "tongmon":\n            case "giatoc" -> {\n                if (args.length == 1) {',
'tongmon tab complete')

# 4. RankPerksHandler: wording Gia Tộc -> Tông Môn inside handleGiaToc and sidebar already Tong mon
p = 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/RankPerksHandler.java'
s = io.open(p, encoding='utf-8').read()
s = s.replace('Dùng: /giatoc <create|join|leave|info|list>', 'Dùng: /tongmon <create|join|leave|info|list>')
s = s.replace('Dùng: /giatoc', 'Dùng: /tongmon')
s = s.replace('Gia tộc', 'Tông môn').replace('gia tộc', 'tông môn')
io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
print('PATCHED tongmon wording')

# 5. PhongRpg plugin.yml: add canhgioi alias to stats
patch('PROJECTS/PhongRpg/src/main/resources/plugin.yml',
'    aliases: [tuvi, cultivation]',
'    aliases: [tuvi, cultivation, canhgioi, realm]',
'canhgioi alias')

# 6. PhongRpg rank descriptions for rank 13-15 already in RankGui; fine.

# 7. ThongBao color brackets [] grey (M6-10): message uses §8[§bTNTD§8]; body §e ok -> accepted.
