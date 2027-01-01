# -*- coding: utf-8 -*-
"""P48 batch25: Add /tongmon chucvu (assignRole) and /tongmon truluong (assignRole Ngoai Mon) commands + tab complete;
add PhongWorld extra() getter needed by RpgService/SectService reflection."""
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

# 1. PhongWorldPlugin extra() getter
wp = 'PROJECTS/PhongWorld/src/main/java/vn/tntd/world/PhongWorldPlugin.java'
ws = io.open(wp, encoding='utf-8').read()
if 'public WorldExtraService extra()' not in ws:
    ws = ws.replace('    public KyNgoService kyNgo() { return kyNgo; }' if 'public KyNgoService kyNgo()' in ws else '    public PhongCore core() { return core; }',
                    ('    public KyNgoService kyNgo() { return kyNgo; }\n    public WorldExtraService extra() { return extra; }' if 'public KyNgoService kyNgo()' in ws else '    public PhongCore core() { return core; }\n    public WorldExtraService extra() { return extra; }'), 1)
    io.open(wp, 'w', encoding='utf-8', newline='\n').write(ws)
    print('WorldPlugin extra() getter added')
else:
    print('extra() getter exists')

# 2. PhongCore handleTongMon chucvu/truluong
cp = 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/PhongCore.java'
cs = io.open(cp, encoding='utf-8').read()
if 'sub.equals("chucvu")' not in cs:
    old = '''        if (sub.equals("nangcapdao") || sub.equals("updao")) {
            if (sectService != null) sectService.upgradeIsland(p);
            return true;
        }'''
    new = old + '''
        if (sub.equals("chucvu") || sub.equals("role")) {
            if (args != null && args.length >= 3 && sectService != null) {
                String role = args[2].equalsIgnoreCase("truonglao") ? "TruongLao" : (args[2].equalsIgnoreCase("noimon") ? "NoiMon" : "NgoaiMon");
                if (sectService.assignRole(p, args[1], role)) msg(p, "§aĐã đặt chức vụ §e" + role + " §acho §f" + args[1]);
                else msg(p, "§cChỉ Tông Chủ mới đổi được chức vụ thành viên.");
            } else msg(p, "§eDùng: /tongmon chucvu <người chơi> <truonglao|noimon|ngoaimon>");
            return true;
        }'''
    if old in cs:
        cs = cs.replace(old, new, 1)
        cs = cs.replace('List.of("create", "join", "leave", "info", "list", "linhmach", "congnap", "top", "taodao", "daolanh", "nangcapdao")',
                        'List.of("create", "join", "leave", "info", "list", "linhmach", "congnap", "top", "taodao", "daolanh", "nangcapdao", "chucvu")')
        io.open(cp, 'w', encoding='utf-8', newline='\n').write(cs)
        print('chucvu command added')
    else:
        print('anchor missing')
else:
    print('chucvu exists')
