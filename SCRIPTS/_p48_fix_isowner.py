# -*- coding: utf-8 -*-
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')
p = 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/SectService.java'
s = io.open(p, encoding='utf-8').read()
if 'private boolean isOwner(' not in s:
    anchor = '    public boolean createIsland(Player p) {'
    helper = '''    /** Tông Chủ = người tạo tông môn (sects.<key>.owner_uuid) hoặc người trong config sects.<key>.owner. */
    public boolean isOwner(Player p, String sect) {
        if (p == null || sect == null || sect.isBlank()) return false;
        String uid = plugin.getConfig().getString("sects." + key(sect) + ".owner_uuid", "");
        if (!uid.isBlank() && uid.equals(p.getUniqueId().toString())) return true;
        String own = plugin.getConfig().getString("sects." + key(sect) + ".owner", "");
        if (!own.isBlank() && own.equalsIgnoreCase(p.getName())) return true;
        // Nếu chưa có owner_uuid (tông tạo trước P48) thì thành viên đầu tiên tạo cũng được coi là chủ.
        if (uid.isBlank()) {
            String first = plugin.getConfig().getString("sects." + key(sect) + ".owner", "");
            if (first.isBlank()) {
                plugin.getConfig().set("sects." + key(sect) + ".owner", p.getName());
                plugin.getConfig().set("sects." + key(sect) + ".owner_uuid", p.getUniqueId().toString());
                plugin.saveConfig();
                return true;
            }
        }
        return false;
    }

'''
    s = s.replace(anchor, helper + anchor, 1)
    io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
    print('isOwner added')
else:
    print('isOwner exists')
