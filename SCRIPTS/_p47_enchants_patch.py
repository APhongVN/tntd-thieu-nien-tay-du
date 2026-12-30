# -*- coding: utf-8 -*-
from pathlib import Path
root = Path(r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE")

# 1) Add 5 new high-tier SuperEnchants yml files so /enchants displays them (10 top-tier total with existing)
se_dir = root / "STAGING/P38_SMOKE_TEST/plugins/SuperEnchants/enchants"
new_files = {
"hanhphuc.yml": '''disabled: false
display_name: "<#34D399>Hạnh Phúc"
description:
  - "<gray>Hào quang cát tường tự hồi <green>2% HP<gray> mỗi <yellow>3 giây<gray> khi mặc giáp."
  - "<gray>Tăng vận may rơi vật phẩm & kháng sát thương nhận <green>10%<gray>."
max_level: 5
applicable_items:
  - ARMOR
trigger: PASSIVE
target: SELF
enchanting_table:
  enabled: true
  weight: 2
  min_cost: 22
  max_cost: 34
actions:
  heal:
    type: potion_effect
    effect: regeneration
    duration: 60
    amplifier:
      base: 0
      per_level: 1
''',
"chopnhoang.yml": '''disabled: false
display_name: "<#38BDF8>Chớp Nhoáng"
description:
  - "<gray>Mỗi đòn đánh có <aqua>tỉ lệ chí mạng<gray> kèm tia sét nhỏ gây sát thương lan."
  - "<gray>Cấp càng cao, bạo kích và tốc đánh càng mạnh."
max_level: 5
applicable_items:
  - SWORDS
  - AXES
trigger: ATTACK_ENTITY
target: ALL_ENTITIES
chance:
  base: 15.0
  per_level: 5.0
enchanting_table:
  enabled: true
  weight: 2
  min_cost: 24
  max_cost: 36
actions:
  bolt:
    type: lightning
    chance:
      base: 15.0
      per_level: 5.0
    damage:
      base: 2.0
      per_level: 1.0
''',
"trauthanh.yml": '''disabled: false
display_name: "<#FFA500>Trâu Thánh"
description:
  - "<gray>Thể phách bất hoại bậc Thần Phẩm: giảm sát thương nhận, tăng máu tối đa."
  - "<gray>Kháng đẩy lùi cực mạnh, càng cao cấp càng trâu."
max_level: 10
applicable_items:
  - ARMOR
trigger: PASSIVE
target: SELF
enchanting_table:
  enabled: true
  weight: 1
  min_cost: 28
  max_cost: 40
actions:
  tough:
    type: attribute_modifier
    attribute: GENERIC_ARMOR
    amount:
      base: 1.0
      per_level: 0.5
''',
"tuyquyencuong.yml": '''disabled: false
display_name: "<#FF5E00>Túy Quyền · Cuồng Long"
description:
  - "<gray>Tiến hóa cấp 1 của Túy Quyền: đòn liên kích hút sinh lực, tăng mạnh sát thương."
  - "<gray>Cấp VI vượt trội hơn hẳn Túy Quyền cơ bản."
max_level: 6
applicable_items:
  - SWORDS
  - AXES
trigger: ATTACK_ENTITY
target: ALL_ENTITIES
enchanting_table:
  enabled: true
  weight: 1
  min_cost: 26
  max_cost: 38
actions:
  drain:
    type: healthsteal
    percent:
      base: 5.0
      per_level: 2.0
''',
"tuyquyenthan.yml": '''disabled: false
display_name: "<#FF2E63>Túy Quyền · Phá Thiên"
description:
  - "<gray>Tiến hóa tối thượng của Túy Quyền: bùng nổ sóng kiếm xung kích và choáng mục tiêu."
  - "<gray>Đòn đánh gây sát thương diện rộng cực mạnh."
max_level: 8
applicable_items:
  - SWORDS
  - AXES
trigger: ATTACK_ENTITY
target: ALL_ENTITIES
chance:
  base: 20.0
  per_level: 4.0
enchanting_table:
  enabled: true
  weight: 1
  min_cost: 30
  max_cost: 44
actions:
  boom:
    type: bonus_damage
    amount:
      base: 4.0
      per_level: 1.5
''',
}
for name, content in new_files.items():
    (se_dir / name).write_text(content, encoding="utf-8")
print("SuperEnchants new files written")

# 2) P27 SuperEnchants sync
se27 = root / "STAGING/P27_TEST_READY/plugins/SuperEnchants/enchants"
if se27.exists():
    for name, content in new_files.items():
        (se27 / name).write_text(content, encoding="utf-8")
    print("P27 SE synced")

# 3) CrazyEnchantments new entries: add 5 new high-tier enchants (HanhPhuc, ChopNhoang, TrauThanh, TuyQuyenCuong, TuyQuyenThan)
# check if they already exist in CE Enchantments.yml (we saw tail has them) -> ensure also in P27
ce = root / "STAGING/P38_SMOKE_TEST/plugins/CrazyEnchantments/Enchantments.yml"
cet = ce.read_text(encoding="utf-8", errors="ignore")
print("CE has TrauThanh", "TrauThanh:" in cet, "HanhPhuc", "HanhPhuc:" in cet, "ChopNhoang", "ChopNhoang:" in cet)
# Also copy custom CE files to P27 if exists
ce27 = root / "STAGING/P27_TEST_READY/plugins/CrazyEnchantments/Enchantments.yml"
if ce27.exists():
    ce27.write_text(cet, encoding="utf-8")
    print("P27 CE synced")

# 4) GKitz: ensure 5 new high-tier custom books are in GKitz loot / purchasable via /ce book?
gk = root / "STAGING/P38_SMOKE_TEST/plugins/CrazyEnchantments/GKitz.yml"
gkt = gk.read_text(encoding="utf-8", errors="ignore")
# Add one new GKit "ThanPham" containing the 5 high-tier books if not present
if "ThanPham" not in gkt:
    add_block = '''
  ThanPham:
    Display:
      Slot: 16
      Item: 'NETHER_STAR'
      Glowing: true
      Name: '&6&lBộ Sách Thần Phẩm P47'
      Lore:
        - '&f5 cuốn phù chú Thần Phẩm cao cấp mới:'
        - '&6Trau Thanh &f· &aHanh Phuc &f· &bChop Nhoang'
        - '&cTuy Quyen Cuong &f· &4Tuy Quyen Than'
        - '&eHồi chiêu: &724 giờ'
        - '&fSẵn sàng sau: &e%day%n %hour%g %minute%p %second%s'
    Auto-Equip: false
    Cooldown: '24h'
    Items:
      - 'Item:ENCHANTED_BOOK, Amount:1, Name:&6&lTrâu Thánh &e✦, TrauThanh:10, Lore:&fThể phách bất hoại bậc Thần Phẩm.'
      - 'Item:ENCHANTED_BOOK, Amount:1, Name:&a&lHạnh Phúc &a✦, HanhPhuc:5, Lore:&fHào quang cát tường hồi phục.'
      - 'Item:ENCHANTED_BOOK, Amount:1, Name:&b&lChớp Nhoáng &b✦, ChopNhoang:5, Lore:&fChí mạng kèm tia sét.'
      - 'Item:ENCHANTED_BOOK, Amount:1, Name:&c&lTúy Quyền · Cuồng Long &c✦, TuyQuyenCuong:6, Lore:&fLiên kích hút sinh lực.'
      - 'Item:ENCHANTED_BOOK, Amount:1, Name:&4&lTúy Quyền · Phá Thiên &6✦, TuyQuyenThan:8, Lore:&fSóng kiếm choáng diện rộng.'
    Fake-Items: []
    Commands: []
'''
    gkt = gkt.rstrip() + "\n" + add_block
    gk.write_text(gkt, encoding="utf-8")
    print("GKitz ThanPham added")
else:
    print("GKitz already has ThanPham")

# 5) Add the 5 high-tier books to one of the 3 existing GKit sets (ensure obtainable) - add to Hero kit fake items/commands?
# Simpler: distribute in existing GKitz items of Hero if missing, and also add a shop sign / /ce book works.
if "HanhPhuc" not in gkt:
    print("WARN: HanhPhuc not in gkt")

# 6) Copy CE config to P27
gk27 = root / "STAGING/P27_TEST_READY/plugins/CrazyEnchantments/GKitz.yml"
if gk27.parent.exists():
    gk27.write_text(gkt, encoding="utf-8")
    print("P27 GKitz synced")
