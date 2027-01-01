# -*- coding: utf-8 -*-
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

# 1. KyNgoMaterial 1.16 compat
p = 'PROJECTS/PhongWorld/src/main/java/vn/tntd/world/KyNgoService.java'
s = io.open(p, encoding='utf-8').read()
s = s.replace('Material.AMETHYST_SHARD', 'Material.QUARTZ')
io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
print('kyngo quartz ok')

# 2. Remove literal bold codes in handleDonateShop
p2 = 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/PhongCore.java'
s2 = io.open(p2, encoding='utf-8').read()
repls = {
    '"§b§lTúi Linh Thạch Nhỏ"': 'TextStyle.bold("§bTúi Linh Thạch Nhỏ")',
    '"§e§lTúi Linh Thạch Lớn"': 'TextStyle.bold("§eTúi Linh Thạch Lớn")',
    '"§d§lRương Đan Dược Cao Cấp"': 'TextStyle.bold("§dRương Đan Dược Cao Cấp")',
    '"§6§lThẻ Tướng Hiếm"': 'TextStyle.bold("§6Thẻ Tướng Hiếm")',
    '"§c§lThú Cưỡi Hỏa Kỳ Lân"': 'TextStyle.bold("§cThú Cưỡi Hỏa Kỳ Lân")',
}
for a, b in repls.items():
    s2 = s2.replace(a, b)
io.open(p2, 'w', encoding='utf-8', newline='\n').write(s2)
print('bold literals replaced')
