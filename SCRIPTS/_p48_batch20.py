# -*- coding: utf-8 -*-
"""P48 batch20: SectService advanced: island perms (roles), island buff by level, luyen-dan top; feast/baisu/daolu in WorldExtraService;
Thien Dao Bang unique titles; dynamic events (Thú Triều, Mưa Sao Băng); Van Bao Lau auction; world event scheduler."""
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

# ---- 1. SectService: islandLevel xp bonus, role perms, luyen-dan points ----
p = 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/SectService.java'
s = io.open(p, encoding='utf-8').read()
if 'islandXpBonus' not in s:
    s = s.replace('''    public double xpMultiplier(Player p) {
        return tierOf(p) >= 1 ? 1.10 : 1.0;
    }''', '''    public double xpMultiplier(Player p) {
        double base = tierOf(p) >= 1 ? 1.10 : 1.0;
        String sect = sectOf(p);
        if (!sect.isBlank() && hasIsland(sect)) {
            int lv = islandLevel(sect);
            base *= 1.0 + 0.02 * Math.max(0, lv - 1); // đảo cấp 2..5: +2%..+8% EXP
        }
        return base;
    }

    /** P48: điểm luyện đan của tông môn (cộng mỗi khi thành viên luyện đan thành công). */
    public long alchemyPoints(String sectName) {
        if (sectName == null || sectName.isBlank()) return 0L;
        return plugin.getConfig().getLong("sects." + key(sectName) + ".alchemy", 0L);
    }

    public void addAlchemyPoint(Player p, long amount) {
        String sect = sectOf(p);
        if (sect.isBlank() || amount <= 0) return;
        setLingLi(sect, lingLi(sect) + amount);
        plugin.getConfig().set("sects." + key(sect) + ".alchemy", alchemyPoints(sect) + amount);
    }

    /** P48: kiểm tra quyền xây dựng/trộm rương trên đảo theo chức vụ (Chủ/Trưởng Lão/Nội Môn được sửa, Ngoại Môn chỉ xem). */
    public boolean canBuildIsland(Player p) {
        String sect = sectOf(p);
        if (sect.isBlank() || !hasIsland(sect)) return true;
        if (isOwner(p, sect)) return true;
        String role = roleOf(sect, p.getUniqueId());
        if (role == null) role = "";
        return !role.equalsIgnoreCase("NGOAI_MON") && !role.equalsIgnoreCase("Ngoại Môn");
    }

    /** P48: thiết lập chức vụ thành viên (Tông Chủ dùng). */
    public boolean assignRole(Player actor, String targetName, String role) {
        String sect = sectOf(actor);
        if (sect.isBlank() || !isOwner(actor, sect)) return false;
        var off = Bukkit.getOfflinePlayer(targetName);
        if (off == null || off.getUniqueId() == null) return false;
        setRole(sect, off.getUniqueId(), role);
        plugin.saveConfig();
        return true;
    }''')
    io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
    print('SectService advanced added')
else:
    print('SectService advanced exists')
