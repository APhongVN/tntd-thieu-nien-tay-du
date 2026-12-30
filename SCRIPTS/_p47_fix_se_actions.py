# -*- coding: utf-8 -*-
import os, io

roots = [
    r'STAGING\P38_SMOKE_TEST\plugins\SuperEnchants\enchants',
    r'STAGING\P27_TEST_READY\plugins\SuperEnchants\enchants',
]

trauthanh = u'''disabled: false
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
  tough_armor:
    type: attribute_modifier
    attribute: "ARMOR"
    amount:
      base: 1.0
      per_level: 0.5
    operation: "ADD_NUMBER"
    key: "trauthanh_armor"
  tough_toughness:
    type: attribute_modifier
    attribute: "ARMOR_TOUGHNESS"
    amount:
      base: 1.0
      per_level: 0.5
    operation: "ADD_NUMBER"
    key: "trauthanh_toughness"
  tough_knockback:
    type: attribute_modifier
    attribute: "KNOCKBACK_RESISTANCE"
    amount:
      base: 0.05
      per_level: 0.02
    operation: "ADD_NUMBER"
    key: "trauthanh_knockback"
'''

tuyquyencuong = u'''disabled: false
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
    amount:
      base: 0.5
      per_level: 0.5
  rage:
    type: bonus_damage
    amount:
      base: 2.0
      per_level: 1.0
'''

for r in roots:
    if not os.path.isdir(r):
        print('MISSING DIR', r)
        continue
    with io.open(os.path.join(r, 'trauthanh.yml'), 'w', encoding='utf-8', newline='\n') as f:
        f.write(trauthanh)
    with io.open(os.path.join(r, 'tuyquyencuong.yml'), 'w', encoding='utf-8', newline='\n') as f:
        f.write(tuyquyencuong)
    print('WROTE', r)
