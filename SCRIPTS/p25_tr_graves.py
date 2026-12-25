import io, os
p = r"SERVER_PAPER\plugins\GravesX\config\language\en-US.yml"
t = io.open(p, encoding="utf-8").read()
repl = {
 'title: "%owner_name%\'s Grave"': 'title: "Mộ của %owner_name%"',
 'looted: "You looted &c%owner_name%&r\'s grave at &c%x%&rx, &c%y%&ry, &c%z%&rz in &c%world_formatted%&r."': 'looted: "Bạn đã nhặt mộ của &c%owner_name%&r tại &c%x%&rx, &c%y%&ry, &c%z%&rz trong &c%world_formatted%&r."',
 'experience: "Looted &c%level% &rlevels from grave."': 'experience: "Nhận được &c%level% &rcấp độ từ mộ."',
 'empty: "You don\'t have any graves."': 'empty: "Bạn không có ngôi mộ nào."',
 'empty-other: "&c%owner_name%&r has no graves."': 'empty-other: "&c%owner_name%&r không có ngôi mộ nào."',
 'death: "You were killed in &c%world_formatted% &rby &c%killer_name%&r."': 'death: "Bạn đã bị hạ tại &c%world_formatted% &rbởi &c%killer_name%&r."',
 'block: "Grave created at &c%x%&rx, &c%y%&ry, &c%z%&rz in &c%world_formatted%&r."': 'block: "Đã tạo mộ tại &c%x%&rx, &c%y%&ry, &c%z%&rz trong &c%world_formatted%&r."',
 'ignore: "A grave was not created because you died in &c%name%&r."': 'ignore: "Không tạo mộ vì bạn chết trong &c%name%&r."',
 'max: "A grave was not created, you have reached the maximum."': 'max: "Không tạo mộ — bạn đã đạt giới hạn tối đa."',
 'failure-keep-inventory: "A grave was unable to find a suitable location, preserving inventory."': 'failure-keep-inventory: "Không tìm được vị trí đặt mộ, đã giữ nguyên túi đồ."',
 'failure: "A grave was unable to find a suitable location, item\'s dropped on ground."': 'failure: "Không tìm được vị trí đặt mộ — vật phẩm rơi xuống đất."',
 'no-token: "A grave was not created because you didn\'t have a grave token."': 'no-token: "Không tạo mộ vì bạn không có Phiếu Mộ."',
 'give-token: "You were given a Grave Token."': 'give-token: "Bạn đã nhận Phiếu Mộ."',
 'distance: "You are &c%distance% &rblocks away."': 'distance: "Bạn cách đó &c%distance% &rkhối."',
 'distance-world: "Can\'t measure distance, wrong world."': 'distance-world: "Không đo được khoảng cách — khác thế giới."',
 'teleport: "You teleported to your grave."': 'teleport: "Bạn đã dịch chuyển tới mộ."',
 'teleport-waiting: "Teleporting to grave..."': 'teleport-waiting: "Đang dịch chuyển tới mộ..."',
 'teleport-top: "Grave is in an unsafe location, you have been teleported nearby."': 'teleport-top: "Mộ ở vị trí không an toàn — dịch chuyển bạn tới gần đó."',
 'teleport-failure: "Teleport failed, teleport location is unsafe."': 'teleport-failure: "Dịch chuyển thất bại — vị trí không an toàn."',
 'teleport-disabled: "Grave teleportation is disabled."': 'teleport-disabled: "Dịch chuyển tới mộ đang tắt."',
 'teleport-cancelled: "Teleport cancelled due to movement."': 'teleport-cancelled: "Đã hủy dịch chuyển vì bạn đã di chuyển."',
 'build-denied: "A grave was not created because you don\'t have permission to build where you died."': 'build-denied: "Không tạo mộ vì bạn không có quyền xây tại nơi chết."',
 'permission-denied: "Permission denied."': 'permission-denied: "Bạn không có quyền."',
 'protection: "This grave is protected for %time_protection_remaining_formatted%."': 'protection: "Ngôi mộ này được bảo vệ trong %time_protection_remaining_formatted%."',
 'open-insufficient-balance: "You do not have a sufficient balance to open your grave."': 'open-insufficient-balance: "Bạn không đủ Linh Thạch để mở mộ."',
 'autoloot-insufficient-balance: "You do not have a sufficient balance to autoloot your grave."': 'autoloot-insufficient-balance: "Bạn không đủ Linh Thạch để tự động nhặt mộ."',
 'grave-in-use: "&cThis grave is currently in use."': 'grave-in-use: "&cNgôi mộ này đang được sử dụng."',
 '    - "world: Overworld"': '    - "world: Thế giới chính"',
 '    - "world_nether: Nether"': '    - "world_nether: Địa Ngục"',
 '    - "world_the_end: The End"': '    - "world_the_end: Mạt Thế"',
}
n = 0
for a, b in repl.items():
    if a in t:
        t = t.replace(a, b); n += 1
for a, b in [('ENTITY_ATTACK: Attacked','ENTITY_ATTACK: Bị tấn công'),('FALL: Fell','FALL: Té ngã'),('FIRE: Burned','FIRE: Bị thiêu'),('FIRE_TICK: Burned','FIRE_TICK: Bị thiêu'),('LAVA: Burned','LAVA: Bị dung nham thiêu'),('DROWNING: Drowned','DROWNING: Chết đuối'),('VOID: Voided','VOID: Rơi vào hư vô'),('STARVATION: Starved','STARVATION: Chết đói'),('POISON: Poisoned','POISON: Trúng độc'),('WITHER: Withered Away','WITHER: Bị héo mòn'),('EXPLOSION: Exploded','EXPLOSION: Nổ'),('BLOCK_EXPLOSION: Exploded','BLOCK_EXPLOSION: Nổ'),('ENTITY_EXPLOSION: Exploded','ENTITY_EXPLOSION: Nổ'),('PROJECTILE: Projectile Struck','PROJECTILE: Trúng đạn'),('SUFFOCATION: Suffocated','SUFFOCATION: Ngạt thở'),('GENERIC: Died','GENERIC: Qua đời'),('KILL: Killed','KILL: Bị hạ'),('CONTACT: Touched','CONTACT: Chạm phải'),('FREEZE: Froze','FREEZE: Đóng băng'),('MAGIC: Magic Missile','MAGIC: Phép thuật'),('CUSTOM: Dark Magic','CUSTOM: Tà thuật')]:
    if a in t:
        t = t.replace(a, b); n += 1
io.open(p, "w", encoding="utf-8").write(t)
print("graves translated", n)
# add vi-VN copy & set default
p2 = r"SERVER_PAPER\plugins\GravesX\config\language\vi-VN.yml"
io.open(p2, "w", encoding="utf-8").write(t)
print("wrote vi-VN")
# also copy
import shutil
shutil.copy2(p2, r"STAGING\P23_3A_TESTCOPY_20261224\SERVER_PAPER_TEST\plugins\GravesX\config\language\vi-VN.yml")
shutil.copy2(p, r"STAGING\P23_3A_TESTCOPY_20261224\SERVER_PAPER_TEST\plugins\GravesX\config\language\en-US.yml")
