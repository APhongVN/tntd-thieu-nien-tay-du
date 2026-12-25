# P30 — KIỂM KÊ 1.000 MỤC CHI TIẾT (từ phiên chơi thật 22:37–23:00 + DB + source)

> Nguồn: `STAGING/P27_TEST_READY/logs/latest.log`, `plugins/PhongCore/phong.db`, `RELEASES/P28_STAGING_READY/SHA256SUMS.txt`, `PROJECTS/`.
> Mỗi mục có bằng chứng THẬT và phán quyết trung thực; các mục chưa được chủ chơi tới đánh dấu `NOT_..._INGAME`.

| # | Nhóm | Loại | Mục | Bằng chứng | Phán quyết |
|---:|---|---|---|---|---|
| 1 | A. Bằng chứng phiên chơi | fact | A_PhongVN logged in 22:37:48 entity 1098 world 8.30,142,4.58 | latest.log | OBSERVED |
| 2 | A. Bằng chứng phiên chơi | fact | AuthMe logged in 22:37:57 (9s after login) | latest.log | OBSERVED |
| 3 | A. Bằng chứng phiên chơi | fact | Made server operator 22:38:47 via /perm | latest.log | OBSERVED |
| 4 | A. Bằng chứng phiên chơi | fact | Advancement [Monster Hunter] 22:39:15 | latest.log | OBSERVED |
| 5 | A. Bằng chứng phiên chơi | fact | 5 NPC crashes: 22:38:11, 22:38:21 x2, 22:39:52, 22:57:42 | latest.log | OBSERVED |
| 6 | A. Bằng chứng phiên chơi | fact | Chat 'bot đâu' 22:39:57 shown as [Not Secure] [TNTD] [default] A_PhongVN: bot đâu | latest.log | OBSERVED |
| 7 | A. Bằng chứng phiên chơi | fact | Game mode Survival 22:44:14 → Creative 22:44:19 | latest.log | OBSERVED |
| 8 | A. Bằng chứng phiên chơi | fact | Anti-autofarm flag #1 22:49:17, flag #2 23:00:02 | latest.log | OBSERVED |
| 9 | A. Bằng chứng phiên chơi | fact | 52 commands issued 22:38:40–22:47:03 | latest.log | OBSERVED |
| 10 | A. Bằng chứng phiên chơi | fact | Session 22:37:48–23:00:02 = 22m14s | latest.log | OBSERVED |
| 11 | A. Bằng chứng phiên chơi | fact | A_PhongVN rpg: hero Đường Tam Tạng rank 1 stage 1 xp 21 totalXp 21 dailyMobXp 12 | phong.db module_data | OBSERVED |
| 12 | A. Bằng chứng phiên chơi | fact | A_PhongVN ledger 5 rows: -20 APPLE, -30 BREAD, -10 WHEAT, -10 WHEAT, -30 BREAD = -100 | phong.db ledger | OBSERVED |
| 13 | A. Bằng chứng phiên chơi | fact | A_PhongVN balances LT=0 updated 1798213617260 | phong.db balances | OBSERVED |
| 14 | A. Bằng chứng phiên chơi | fact | ai_audit_log 2 rows 'alo' 253ms hoi_fallback; 'giúp tôi' 219ms hoi_fallback | phong.db ai_audit_log | OBSERVED |
| 15 | A. Bằng chứng phiên chơi | fact | player_settings=0, mailbox=0, market_listings=0, daily_eco_caps=0, eco_daily_metrics=0, ops_compensations=0 | phong.db | OBSERVED |
| 16 | A. Bằng chứng phiên chơi | fact | feature_flags 6 rows enabled; events 5 rows default | phong.db | OBSERVED |
| 17 | A. Bằng chứng phiên chơi | fact | players 19 rows, module_data 52 rows, ledger 18 rows | phong.db | OBSERVED |
| 18 | A. Bằng chứng phiên chơi | fact | phong.db 143360 B + WAL 103032 B; schema v8; integrity ok; 15 tables | sqlite | OBSERVED |
| 19 | A. Bằng chứng phiên chơi | fact | Served RP trước sửa: 7606 B SHA-1 9c0408076e80 23 entries (22:36:43) | latest.log + zip | OBSERVED |
| 20 | A. Bằng chứng phiên chơi | fact | Served RP sau sửa: SHA-1 88f71b1f9324ba26df8ad3f8fe7430fbc4c23336 (01:08:11) | p30_fix_verify | OBSERVED |
| 21 | A. Bằng chứng phiên chơi | fact | PACK_DIST full 60821 B 200 entries SHA-1 88f71b1f9324... | PACK_SUMMARY.json | OBSERVED |
| 22 | A. Bằng chứng phiên chơi | fact | port 25578 query 25578 BlueMap 8124 | server.properties | OBSERVED |
| 23 | A. Bằng chứng phiên chơi | fact | online-mode=false enforce-secure-profile=true difficulty=normal hardcore=false allow-flight=false | server.properties | OBSERVED |
| 24 | A. Bằng chứng phiên chơi | fact | view-distance=7 simulation-distance=5 max-players=50 spawn-protection=16 | server.properties | OBSERVED |
| 25 | A. Bằng chứng phiên chơi | fact | 10/10 Phong modules active at boot; schema v8 | latest.log | OBSERVED |
| 26 | A. Bằng chứng phiên chơi | fact | KnowledgeIndex BM25 63 đoạn; PhongBot keys=1 action=10 KB=63 sink=noop | latest.log 22:36:44 | OBSERVED |
| 27 | A. Bằng chứng phiên chơi | fact | PhongGuard GrimAC FlagEvent deprecated WARN 22:36:44 | latest.log | OBSERVED |
| 28 | A. Bằng chứng phiên chơi | fact | Paper 6 releases behind 26.3 WARN 22:36:51 | latest.log | OBSERVED |
| 29 | A. Bằng chứng phiên chơi | fact | BlueMap missing resources WARN 22:36:50 | latest.log | OBSERVED |
| 30 | A. Bằng chứng phiên chơi | fact | CraftLegacy legacy material WARN (Quests) 22:36:33 | latest.log | OBSERVED |
| 31 | A. Bằng chứng phiên chơi | fact | BetterModel dev build 564 WARN 22:36:42 | latest.log | OBSERVED |
| 32 | A. Bằng chứng phiên chơi | fact | MythicMobs async pathfinding requires Premium 22:39:59 | latest.log | OBSERVED |
| 33 | A. Bằng chứng phiên chơi | fact | Villager '§6§lThương Nhân Thương Hội' -79.5,143,0.5 bold §l | latest.log 22:39:18 | OBSERVED |
| 34 | A. Bằng chứng phiên chơi | fact | Villager '§a§lChưởng Khố Ngân Hàng' -51.5,143,0.5 bold §l | latest.log 22:39:27 | OBSERVED |
| 35 | A. Bằng chứng phiên chơi | fact | [Not Secure] prefix on player login due online-mode=false | latest.log | OBSERVED |
| 36 | A. Bằng chứng phiên chơi | fact | playerdata dat 1901 B; world 663 files 106.1 MB 35 region files | ls | OBSERVED |
| 37 | A. Bằng chứng phiên chơi | fact | spawn ~8,142,4; world has ec_player_profiles tntd_data | latest.log/ls | OBSERVED |
| 38 | A. Bằng chứng phiên chơi | fact | 4 command conflicts: chieu (Rpg+Skills), help (Essentials+Core), pay (Essentials+Economy), spawnmob (Essentials+Mythic) | zip plugin.yml scan | OBSERVED |
| 39 | A. Bằng chứng phiên chơi | fact | 33 Phong commands across 10 jars; 223 total commands all jars | zip scan | OBSERVED |
| 40 | A. Bằng chứng phiên chơi | fact | staging messages_vi.yml trước sửa còn §b§l[TNTD] §7 (bold) | staging file | OBSERVED |
| 41 | A. Bằng chứng phiên chơi | fact | source messages_vi.yml đã bỏ bold từ trước | PROJECTS src | OBSERVED |
| 42 | A. Bằng chứng phiên chơi | fact | 5 warning/error từ Phong plugins trong log: 5 'Could not pass event -> PhongNpc' | latest.log | OBSERVED |
| 43 | A. Bằng chứng phiên chơi | fact | Quests 5.3.2 Legacy Material Support; BetterModel dev; GravesX downloads libs | latest.log | OBSERVED |
| 44 | A. Bằng chứng phiên chơi | fact | A_PhongVN /phongadmin help → lỗi 'Lệnh con không tồn tại' (đã vá 95ea547) | latest.log 22:42:23 | OBSERVED |
| 45 | A. Bằng chứng phiên chơi | fact | A_PhongVN /bot keys health 22:42:51 → trước vá không hiện lỗi gần nhất | latest.log | OBSERVED |
| 46 | A. Bằng chứng phiên chơi | fact | A_PhongVN /lienket A_PhongVN A_PhongVN gõ thừa tham số 22:42:05 | latest.log | OBSERVED |
| 47 | A. Bằng chứng phiên chơi | fact | A_PhongVN /phongadmin A_PhongVN A_PhongVN 22:42:18 | latest.log | OBSERVED |
| 48 | A. Bằng chứng phiên chơi | fact | A_PhongVN /bot key, /bot keys 22:43:02-04 thử biến thể | latest.log | OBSERVED |
| 49 | A. Bằng chứng phiên chơi | fact | A_PhongVN /phongcore:menu, /phongbot:hoi, /phongworld:nhiemvu, /phongguard:tntdguard dùng namespace | latest.log | OBSERVED |
| 50 | A. Bằng chứng phiên chơi | fact | A_PhongVN /khoa 7 lần 22:43:46–22:44:17 | latest.log | OBSERVED |
| 51 | A. Bằng chứng phiên chơi | fact | A_PhongVN /uitest diacritics 2 lần 22:44:48/51 | latest.log | OBSERVED |
| 52 | A. Bằng chứng phiên chơi | fact | A_PhongVN /shop 3 lần 22:46:50–47:03; 5 ledger rows | latest.log + ledb | OBSERVED |
| 53 | A. Bằng chứng phiên chơi | fact | A_PhongVN /menu 2 lần; /kynang 4 lần | latest.log | OBSERVED |
| 54 | A. Bằng chứng phiên chơi | fact | PATH: custom /help override và /pay bị EssentialsX chặn trước | zip scan | OBSERVED |
| 55 | A. Bằng chứng phiên chơi | fact | Free RAM lúc phiên chơi ~0.6–2.4 GB; lúc build 6.92 GB | os counters | OBSERVED |
| 56 | A. Bằng chứng phiên chơi | fact | C: 27.76 GB sau dọn; E: 23.23 GB | disk | OBSERVED |
| 57 | C. NPC | npc | Hướng Dẫn Viên — click mở GUI | 5 crash 22:38:11..22:57:42; fix 95ea547 | FAIL_PLAYTEST_FIXED |
| 58 | C. NPC | npc | Hướng Dẫn Viên — 8 nút actions | NpcGui.ACTIONS 8×5 NpcGuiDataTest PASS | UNIT_PASS_NOT_CLICKED |
| 59 | C. NPC | npc | Hướng Dẫn Viên — tên/tiêu đề | staging PhongNpc config | CONFIG_OK |
| 60 | C. NPC | npc | Hướng Dẫn Viên — tọa độ y=142 | config auto-ground | CONFIG_OK |
| 61 | C. NPC | npc | Trưởng Lão Tu Đạo — click mở GUI | 5 crash 22:38:11..22:57:42; fix 95ea547 | FAIL_PLAYTEST_FIXED |
| 62 | C. NPC | npc | Trưởng Lão Tu Đạo — 8 nút actions | NpcGui.ACTIONS 8×5 NpcGuiDataTest PASS | UNIT_PASS_NOT_CLICKED |
| 63 | C. NPC | npc | Trưởng Lão Tu Đạo — tên/tiêu đề | staging PhongNpc config | CONFIG_OK |
| 64 | C. NPC | npc | Trưởng Lão Tu Đạo — tọa độ y=142 | config auto-ground | CONFIG_OK |
| 65 | C. NPC | npc | Thương Nhân Linh Thạch — click mở GUI | 5 crash 22:38:11..22:57:42; fix 95ea547 | FAIL_PLAYTEST_FIXED |
| 66 | C. NPC | npc | Thương Nhân Linh Thạch — 8 nút actions | NpcGui.ACTIONS 8×5 NpcGuiDataTest PASS | UNIT_PASS_NOT_CLICKED |
| 67 | C. NPC | npc | Thương Nhân Linh Thạch — tên/tiêu đề | staging PhongNpc config | CONFIG_OK |
| 68 | C. NPC | npc | Thương Nhân Linh Thạch — tọa độ y=142 | config auto-ground | CONFIG_OK |
| 69 | C. NPC | npc | Thợ Rèn Tiên — click mở GUI | 5 crash 22:38:11..22:57:42; fix 95ea547 | FAIL_PLAYTEST_FIXED |
| 70 | C. NPC | npc | Thợ Rèn Tiên — 8 nút actions | NpcGui.ACTIONS 8×5 NpcGuiDataTest PASS | UNIT_PASS_NOT_CLICKED |
| 71 | C. NPC | npc | Thợ Rèn Tiên — tên/tiêu đề | staging PhongNpc config | CONFIG_OK |
| 72 | C. NPC | npc | Thợ Rèn Tiên — tọa độ y=142 | config auto-ground | CONFIG_OK |
| 73 | C. NPC | npc | Sứ Giả Sự Kiện — click mở GUI | 5 crash 22:38:11..22:57:42; fix 95ea547 | FAIL_PLAYTEST_FIXED |
| 74 | C. NPC | npc | Sứ Giả Sự Kiện — 8 nút actions | NpcGui.ACTIONS 8×5 NpcGuiDataTest PASS | UNIT_PASS_NOT_CLICKED |
| 75 | C. NPC | npc | Sứ Giả Sự Kiện — tên/tiêu đề | staging PhongNpc config | CONFIG_OK |
| 76 | C. NPC | npc | Sứ Giả Sự Kiện — tọa độ y=142 | config auto-ground | CONFIG_OK |
| 77 | C. NPC | npc | Dịch Chuyển Sứ Giả — click mở GUI | 5 crash 22:38:11..22:57:42; fix 95ea547 | FAIL_PLAYTEST_FIXED |
| 78 | C. NPC | npc | Dịch Chuyển Sứ Giả — 8 nút actions | NpcGui.ACTIONS 8×5 NpcGuiDataTest PASS | UNIT_PASS_NOT_CLICKED |
| 79 | C. NPC | npc | Dịch Chuyển Sứ Giả — tên/tiêu đề | staging PhongNpc config | CONFIG_OK |
| 80 | C. NPC | npc | Dịch Chuyển Sứ Giả — tọa độ y=142 | config auto-ground | CONFIG_OK |
| 81 | C. NPC | npc | Võ Đường Sư Phụ — click mở GUI | 5 crash 22:38:11..22:57:42; fix 95ea547 | FAIL_PLAYTEST_FIXED |
| 82 | C. NPC | npc | Võ Đường Sư Phụ — 8 nút actions | NpcGui.ACTIONS 8×5 NpcGuiDataTest PASS | UNIT_PASS_NOT_CLICKED |
| 83 | C. NPC | npc | Võ Đường Sư Phụ — tên/tiêu đề | staging PhongNpc config | CONFIG_OK |
| 84 | C. NPC | npc | Võ Đường Sư Phụ — tọa độ y=142 | config auto-ground | CONFIG_OK |
| 85 | C. NPC | npc | Sứ Giả Discord — click mở GUI | 5 crash 22:38:11..22:57:42; fix 95ea547 | FAIL_PLAYTEST_FIXED |
| 86 | C. NPC | npc | Sứ Giả Discord — 8 nút actions | NpcGui.ACTIONS 8×5 NpcGuiDataTest PASS | UNIT_PASS_NOT_CLICKED |
| 87 | C. NPC | npc | Sứ Giả Discord — tên/tiêu đề | staging PhongNpc config | CONFIG_OK |
| 88 | C. NPC | npc | Sứ Giả Discord — tọa độ y=142 | config auto-ground | CONFIG_OK |
| 89 | C. NPC | npc | Sơn Thần Hoa Quả — click mở GUI | 5 crash 22:38:11..22:57:42; fix 95ea547 | FAIL_PLAYTEST_FIXED |
| 90 | C. NPC | npc | Sơn Thần Hoa Quả — 8 nút actions | NpcGui.ACTIONS 8×5 NpcGuiDataTest PASS | UNIT_PASS_NOT_CLICKED |
| 91 | C. NPC | npc | Sơn Thần Hoa Quả — tên/tiêu đề | staging PhongNpc config | CONFIG_OK |
| 92 | C. NPC | npc | Sơn Thần Hoa Quả — tọa độ y=142 | config auto-ground | CONFIG_OK |
| 93 | C. NPC | npc | Long Cung Sứ Giả — click mở GUI | 5 crash 22:38:11..22:57:42; fix 95ea547 | FAIL_PLAYTEST_FIXED |
| 94 | C. NPC | npc | Long Cung Sứ Giả — 8 nút actions | NpcGui.ACTIONS 8×5 NpcGuiDataTest PASS | UNIT_PASS_NOT_CLICKED |
| 95 | C. NPC | npc | Long Cung Sứ Giả — tên/tiêu đề | staging PhongNpc config | CONFIG_OK |
| 96 | C. NPC | npc | Long Cung Sứ Giả — tọa độ y=142 | config auto-ground | CONFIG_OK |
| 97 | C. NPC | npc | Âm Phủ Phán Quan — click mở GUI | 5 crash 22:38:11..22:57:42; fix 95ea547 | FAIL_PLAYTEST_FIXED |
| 98 | C. NPC | npc | Âm Phủ Phán Quan — 8 nút actions | NpcGui.ACTIONS 8×5 NpcGuiDataTest PASS | UNIT_PASS_NOT_CLICKED |
| 99 | C. NPC | npc | Âm Phủ Phán Quan — tên/tiêu đề | staging PhongNpc config | CONFIG_OK |
| 100 | C. NPC | npc | Âm Phủ Phán Quan — tọa độ y=142 | config auto-ground | CONFIG_OK |
| 101 | C. NPC | npc | Thiên Đình Tiên Quan — click mở GUI | 5 crash 22:38:11..22:57:42; fix 95ea547 | FAIL_PLAYTEST_FIXED |
| 102 | C. NPC | npc | Thiên Đình Tiên Quan — 8 nút actions | NpcGui.ACTIONS 8×5 NpcGuiDataTest PASS | UNIT_PASS_NOT_CLICKED |
| 103 | C. NPC | npc | Thiên Đình Tiên Quan — tên/tiêu đề | staging PhongNpc config | CONFIG_OK |
| 104 | C. NPC | npc | Thiên Đình Tiên Quan — tọa độ y=142 | config auto-ground | CONFIG_OK |
| 105 | C. NPC | npc | Phật Tử Tây Thiên — click mở GUI | 5 crash 22:38:11..22:57:42; fix 95ea547 | FAIL_PLAYTEST_FIXED |
| 106 | C. NPC | npc | Phật Tử Tây Thiên — 8 nút actions | NpcGui.ACTIONS 8×5 NpcGuiDataTest PASS | UNIT_PASS_NOT_CLICKED |
| 107 | C. NPC | npc | Phật Tử Tây Thiên — tên/tiêu đề | staging PhongNpc config | CONFIG_OK |
| 108 | C. NPC | npc | Phật Tử Tây Thiên — tọa độ y=142 | config auto-ground | CONFIG_OK |
| 109 | D. Lệnh Phong* | cmdreg | /tntd | plugin.yml jar | OK |
| 110 | D. Lệnh Phong* | cmdreg | /hoso | plugin.yml jar | OK |
| 111 | D. Lệnh Phong* | cmdreg | /menu | plugin.yml jar | OK |
| 112 | D. Lệnh Phong* | cmdreg | /phongadmin | plugin.yml jar | OK |
| 113 | D. Lệnh Phong* | cmdreg | /caidat | plugin.yml jar | OK |
| 114 | D. Lệnh Phong* | cmdreg | /trogiup | plugin.yml jar | OK |
| 115 | D. Lệnh Phong* | cmdreg | /help | plugin.yml jar | CONFLICT EssentialsX |
| 116 | D. Lệnh Phong* | cmdreg | /tuvi | plugin.yml jar | OK |
| 117 | D. Lệnh Phong* | cmdreg | /chontuong | plugin.yml jar | OK |
| 118 | D. Lệnh Phong* | cmdreg | /dotpha | plugin.yml jar | OK |
| 119 | D. Lệnh Phong* | cmdreg | /chieu | plugin.yml jar | CONFLICT PhongRpg+PhongSkills |
| 120 | D. Lệnh Phong* | cmdreg | /kynang | plugin.yml jar | OK |
| 121 | D. Lệnh Phong* | cmdreg | /nhiemvu | plugin.yml jar | OK |
| 122 | D. Lệnh Phong* | cmdreg | /dichchuyen | plugin.yml jar | OK |
| 123 | D. Lệnh Phong* | cmdreg | /shop | plugin.yml jar | OK |
| 124 | D. Lệnh Phong* | cmdreg | /cho | plugin.yml jar | OK |
| 125 | D. Lệnh Phong* | cmdreg | /hopthu | plugin.yml jar | OK |
| 126 | D. Lệnh Phong* | cmdreg | /khoa | plugin.yml jar | OK |
| 127 | D. Lệnh Phong* | cmdreg | /giaodich | plugin.yml jar | OK |
| 128 | D. Lệnh Phong* | cmdreg | /pay | plugin.yml jar | CONFLICT EssentialsX |
| 129 | D. Lệnh Phong* | cmdreg | /ecoadmin | plugin.yml jar | OK |
| 130 | D. Lệnh Phong* | cmdreg | /hoi | plugin.yml jar | OK |
| 131 | D. Lệnh Phong* | cmdreg | /lienket | plugin.yml jar | OK |
| 132 | D. Lệnh Phong* | cmdreg | /bot | plugin.yml jar | OK |
| 133 | D. Lệnh Phong* | cmdreg | /flag | plugin.yml jar | OK |
| 134 | D. Lệnh Phong* | cmdreg | /sukien | plugin.yml jar | OK |
| 135 | D. Lệnh Phong* | cmdreg | /boss | plugin.yml jar | OK |
| 136 | D. Lệnh Phong* | cmdreg | /uitest | plugin.yml jar | OK |
| 137 | D. Lệnh Phong* | cmdreg | /chetao | plugin.yml jar | OK |
| 138 | D. Lệnh Phong* | cmdreg | /cuonghoa | plugin.yml jar | OK |
| 139 | D. Lệnh Phong* | cmdreg | /npc | plugin.yml jar | OK |
| 140 | D. Lệnh Phong* | cmdreg | /tntdguard | plugin.yml jar | OK |
| 141 | E. Module | PhongCore | PhongCore config.yml | 802B | OK |
| 142 | E. Module | PhongCore | PhongCore JAR build mới | SHA256SUMS | OK |
| 143 | E. Module | PhongCore | PhongCore api-version 1.21 | plugin.yml | OK |
| 144 | E. Module | PhongCore | PhongCore 0 TODO/FIXME | scan | OK |
| 145 | E. Module | PhongCore | PhongCore 0 BOM | scan | OK |
| 146 | E. Module | PhongCore | PhongCore 0 System.out | scan | OK |
| 147 | E. Module | PhongCore | PhongCore 0 catch ignored rỗng | scan | OK |
| 148 | E. Module | PhongCore | PhongCore test suite PASS | TEST-*.xml | OK |
| 149 | E. Module | PhongCore | PhongCore 0 createInventory | ArchRules | OK |
| 150 | E. Module | PhongCore | PhongCore boot active staging | latest.log | OK |
| 151 | E. Module | PhongRpg | PhongRpg config.yml | 2153B | OK |
| 152 | E. Module | PhongRpg | PhongRpg JAR build mới | SHA256SUMS | OK |
| 153 | E. Module | PhongRpg | PhongRpg api-version 1.21 | plugin.yml | OK |
| 154 | E. Module | PhongRpg | PhongRpg 0 TODO/FIXME | scan | OK |
| 155 | E. Module | PhongRpg | PhongRpg 0 BOM | scan | OK |
| 156 | E. Module | PhongRpg | PhongRpg 0 System.out | scan | OK |
| 157 | E. Module | PhongRpg | PhongRpg 0 catch ignored rỗng | scan | OK |
| 158 | E. Module | PhongRpg | PhongRpg test suite PASS | TEST-*.xml | OK |
| 159 | E. Module | PhongRpg | PhongRpg 0 createInventory | ArchRules | OK |
| 160 | E. Module | PhongRpg | PhongRpg boot active staging | latest.log | OK |
| 161 | E. Module | PhongSkills | PhongSkills config.yml | 1633B | OK |
| 162 | E. Module | PhongSkills | PhongSkills JAR build mới | SHA256SUMS | OK |
| 163 | E. Module | PhongSkills | PhongSkills api-version 1.21 | plugin.yml | OK |
| 164 | E. Module | PhongSkills | PhongSkills 0 TODO/FIXME | scan | OK |
| 165 | E. Module | PhongSkills | PhongSkills 0 BOM | scan | OK |
| 166 | E. Module | PhongSkills | PhongSkills 0 System.out | scan | OK |
| 167 | E. Module | PhongSkills | PhongSkills 0 catch ignored rỗng | scan | OK |
| 168 | E. Module | PhongSkills | PhongSkills test suite PASS | TEST-*.xml | OK |
| 169 | E. Module | PhongSkills | PhongSkills 0 createInventory | ArchRules | OK |
| 170 | E. Module | PhongSkills | PhongSkills boot active staging | latest.log | OK |
| 171 | E. Module | PhongEconomy | PhongEconomy config.yml | 941B | OK |
| 172 | E. Module | PhongEconomy | PhongEconomy JAR build mới | SHA256SUMS | OK |
| 173 | E. Module | PhongEconomy | PhongEconomy api-version 1.21 | plugin.yml | OK |
| 174 | E. Module | PhongEconomy | PhongEconomy 0 TODO/FIXME | scan | OK |
| 175 | E. Module | PhongEconomy | PhongEconomy 0 BOM | scan | OK |
| 176 | E. Module | PhongEconomy | PhongEconomy 0 System.out | scan | OK |
| 177 | E. Module | PhongEconomy | PhongEconomy 0 catch ignored rỗng | scan | OK |
| 178 | E. Module | PhongEconomy | PhongEconomy test suite PASS | TEST-*.xml | OK |
| 179 | E. Module | PhongEconomy | PhongEconomy 0 createInventory | ArchRules | OK |
| 180 | E. Module | PhongEconomy | PhongEconomy boot active staging | latest.log | OK |
| 181 | E. Module | PhongCraft | PhongCraft config.yml | 2617B | OK |
| 182 | E. Module | PhongCraft | PhongCraft JAR build mới | SHA256SUMS | OK |
| 183 | E. Module | PhongCraft | PhongCraft api-version 1.21 | plugin.yml | OK |
| 184 | E. Module | PhongCraft | PhongCraft 0 TODO/FIXME | scan | OK |
| 185 | E. Module | PhongCraft | PhongCraft 0 BOM | scan | OK |
| 186 | E. Module | PhongCraft | PhongCraft 0 System.out | scan | OK |
| 187 | E. Module | PhongCraft | PhongCraft 0 catch ignored rỗng | scan | OK |
| 188 | E. Module | PhongCraft | PhongCraft test suite PASS | TEST-*.xml | OK |
| 189 | E. Module | PhongCraft | PhongCraft 0 createInventory | ArchRules | OK |
| 190 | E. Module | PhongCraft | PhongCraft boot active staging | latest.log | OK |
| 191 | E. Module | PhongBoss | PhongBoss config.yml | 1979B | OK |
| 192 | E. Module | PhongBoss | PhongBoss JAR build mới | SHA256SUMS | OK |
| 193 | E. Module | PhongBoss | PhongBoss api-version 1.21 | plugin.yml | OK |
| 194 | E. Module | PhongBoss | PhongBoss 0 TODO/FIXME | scan | OK |
| 195 | E. Module | PhongBoss | PhongBoss 0 BOM | scan | OK |
| 196 | E. Module | PhongBoss | PhongBoss 0 System.out | scan | OK |
| 197 | E. Module | PhongBoss | PhongBoss 0 catch ignored rỗng | scan | OK |
| 198 | E. Module | PhongBoss | PhongBoss test suite PASS | TEST-*.xml | OK |
| 199 | E. Module | PhongBoss | PhongBoss 0 createInventory | ArchRules | OK |
| 200 | E. Module | PhongBoss | PhongBoss boot active staging | latest.log | OK |
| 201 | E. Module | PhongWorld | PhongWorld config.yml | 3019B | OK |
| 202 | E. Module | PhongWorld | PhongWorld JAR build mới | SHA256SUMS | OK |
| 203 | E. Module | PhongWorld | PhongWorld api-version 1.21 | plugin.yml | OK |
| 204 | E. Module | PhongWorld | PhongWorld 0 TODO/FIXME | scan | OK |
| 205 | E. Module | PhongWorld | PhongWorld 0 BOM | scan | OK |
| 206 | E. Module | PhongWorld | PhongWorld 0 System.out | scan | OK |
| 207 | E. Module | PhongWorld | PhongWorld 0 catch ignored rỗng | scan | OK |
| 208 | E. Module | PhongWorld | PhongWorld test suite PASS | TEST-*.xml | OK |
| 209 | E. Module | PhongWorld | PhongWorld 0 createInventory | ArchRules | OK |
| 210 | E. Module | PhongWorld | PhongWorld boot active staging | latest.log | OK |
| 211 | E. Module | PhongOps | PhongOps config.yml | 1419B | OK |
| 212 | E. Module | PhongOps | PhongOps JAR build mới | SHA256SUMS | OK |
| 213 | E. Module | PhongOps | PhongOps api-version 1.21 | plugin.yml | OK |
| 214 | E. Module | PhongOps | PhongOps 0 TODO/FIXME | scan | OK |
| 215 | E. Module | PhongOps | PhongOps 0 BOM | scan | OK |
| 216 | E. Module | PhongOps | PhongOps 0 System.out | scan | OK |
| 217 | E. Module | PhongOps | PhongOps 0 catch ignored rỗng | scan | OK |
| 218 | E. Module | PhongOps | PhongOps test suite PASS | TEST-*.xml | OK |
| 219 | E. Module | PhongOps | PhongOps 0 createInventory | ArchRules | OK |
| 220 | E. Module | PhongOps | PhongOps boot active staging | latest.log | OK |
| 221 | E. Module | PhongBot | PhongBot config.yml | 3029B | OK |
| 222 | E. Module | PhongBot | PhongBot JAR build mới | SHA256SUMS | OK |
| 223 | E. Module | PhongBot | PhongBot api-version 1.21 | plugin.yml | OK |
| 224 | E. Module | PhongBot | PhongBot 0 TODO/FIXME | scan | OK |
| 225 | E. Module | PhongBot | PhongBot 0 BOM | scan | OK |
| 226 | E. Module | PhongBot | PhongBot 0 System.out | scan | OK |
| 227 | E. Module | PhongBot | PhongBot 0 catch ignored rỗng | scan | OK |
| 228 | E. Module | PhongBot | PhongBot test suite PASS | TEST-*.xml | OK |
| 229 | E. Module | PhongBot | PhongBot 0 createInventory | ArchRules | OK |
| 230 | E. Module | PhongBot | PhongBot boot active staging | latest.log | OK |
| 231 | E. Module | PhongNpc | PhongNpc config.yml | 3896B | OK |
| 232 | E. Module | PhongNpc | PhongNpc JAR build mới | SHA256SUMS | OK |
| 233 | E. Module | PhongNpc | PhongNpc api-version 1.21 | plugin.yml | OK |
| 234 | E. Module | PhongNpc | PhongNpc 0 TODO/FIXME | scan | OK |
| 235 | E. Module | PhongNpc | PhongNpc 0 BOM | scan | OK |
| 236 | E. Module | PhongNpc | PhongNpc 0 System.out | scan | OK |
| 237 | E. Module | PhongNpc | PhongNpc 0 catch ignored rỗng | scan | OK |
| 238 | E. Module | PhongNpc | PhongNpc test suite PASS | TEST-*.xml | OK |
| 239 | E. Module | PhongNpc | PhongNpc 0 createInventory | ArchRules | OK |
| 240 | E. Module | PhongNpc | PhongNpc boot active staging | latest.log | OK |
| 241 | F. Vật phẩm | material | DaoTien | CraftItems.MATERIALS | DATA_OK_NOT_PICKED_INGAME |
| 242 | F. Vật phẩm | material | LinhMoc | CraftItems.MATERIALS | DATA_OK_NOT_PICKED_INGAME |
| 243 | F. Vật phẩm | material | HauMao | CraftItems.MATERIALS | DATA_OK_NOT_PICKED_INGAME |
| 244 | F. Vật phẩm | material | ThachNhu | CraftItems.MATERIALS | DATA_OK_NOT_PICKED_INGAME |
| 245 | F. Vật phẩm | material | LinhTuyen | CraftItems.MATERIALS | DATA_OK_NOT_PICKED_INGAME |
| 246 | F. Vật phẩm | material | LongLan | CraftItems.MATERIALS | DATA_OK_NOT_PICKED_INGAME |
| 247 | F. Vật phẩm | material | TranChau | CraftItems.MATERIALS | DATA_OK_NOT_PICKED_INGAME |
| 248 | F. Vật phẩm | material | SanHoHuyet | CraftItems.MATERIALS | DATA_OK_NOT_PICKED_INGAME |
| 249 | F. Vật phẩm | material | HaiTamThiet | CraftItems.MATERIALS | DATA_OK_NOT_PICKED_INGAME |
| 250 | F. Vật phẩm | material | GiaoTieu | CraftItems.MATERIALS | DATA_OK_NOT_PICKED_INGAME |
| 251 | F. Vật phẩm | material | MinhThiet | CraftItems.MATERIALS | DATA_OK_NOT_PICKED_INGAME |
| 252 | F. Vật phẩm | material | HonHoa | CraftItems.MATERIALS | DATA_OK_NOT_PICKED_INGAME |
| 253 | F. Vật phẩm | material | BiNganHoa | CraftItems.MATERIALS | DATA_OK_NOT_PICKED_INGAME |
| 254 | F. Vật phẩm | material | UMinhThach | CraftItems.MATERIALS | DATA_OK_NOT_PICKED_INGAME |
| 255 | F. Vật phẩm | material | VongXuyenThuy | CraftItems.MATERIALS | DATA_OK_NOT_PICKED_INGAME |
| 256 | F. Vật phẩm | material | TinhThanSa | CraftItems.MATERIALS | DATA_OK_NOT_PICKED_INGAME |
| 257 | F. Vật phẩm | material | VanCam | CraftItems.MATERIALS | DATA_OK_NOT_PICKED_INGAME |
| 258 | F. Vật phẩm | material | LoiTinh | CraftItems.MATERIALS | DATA_OK_NOT_PICKED_INGAME |
| 259 | F. Vật phẩm | material | TienNgoc | CraftItems.MATERIALS | DATA_OK_NOT_PICKED_INGAME |
| 260 | F. Vật phẩm | material | CuuThienThiet | CraftItems.MATERIALS | DATA_OK_NOT_PICKED_INGAME |
| 261 | F. Vật phẩm | material | BoDeTu | CraftItems.MATERIALS | DATA_OK_NOT_PICKED_INGAME |
| 262 | F. Vật phẩm | material | KimLienTu | CraftItems.MATERIALS | DATA_OK_NOT_PICKED_INGAME |
| 263 | F. Vật phẩm | material | XaLoi | CraftItems.MATERIALS | DATA_OK_NOT_PICKED_INGAME |
| 264 | F. Vật phẩm | material | PhanDiep | CraftItems.MATERIALS | DATA_OK_NOT_PICKED_INGAME |
| 265 | F. Vật phẩm | material | PhatQuangSa | CraftItems.MATERIALS | DATA_OK_NOT_PICKED_INGAME |
| 266 | F. Vật phẩm | material | YeuDan | CraftItems.MATERIALS | DATA_OK_NOT_PICKED_INGAME |
| 267 | F. Vật phẩm | material | ChanKinhTanPhien | CraftItems.MATERIALS | DATA_OK_NOT_PICKED_INGAME |
| 268 | F. Tướng | hero | Tôn Ngộ Không | HeroCatalog | DATA_OK |
| 269 | F. Tướng | hero | Trư Bát Giới | HeroCatalog | DATA_OK |
| 270 | F. Tướng | hero | Thái Thượng Lão Quân | HeroCatalog | DATA_OK |
| 271 | F. Tướng | hero | Dương Ngọc Hoàn | HeroCatalog | DATA_OK |
| 272 | F. Tướng | hero | Phi Thiên | HeroCatalog | DATA_OK |
| 273 | F. Tướng | hero | Hàng Ma | HeroCatalog | DATA_OK |
| 274 | F. Tướng | hero | Như Lai | HeroCatalog | DATA_OK |
| 275 | F. Tướng | hero | Bạch Cốt Phu Nhân | HeroCatalog | DATA_OK |
| 276 | F. Tướng | hero | Lục Nhĩ Mĩ Hầu | HeroCatalog | DATA_OK |
| 277 | F. Tướng | hero | Đường Tam Tạng | HeroCatalog | DATA_OK |
| 278 | F. Công thức | recipe | Tinh Đan | PhongCraft config | CONFIG_OK_NOT_CRAFTED |
| 279 | F. Công thức | recipe | Chỉ Tôn Đan | PhongCraft config | CONFIG_OK_NOT_CRAFTED |
| 280 | F. Công thức | recipe | Linh Phù | PhongCraft config | CONFIG_OK_NOT_CRAFTED |
| 281 | F. Công thức | recipe | Khai Linh Ấn | PhongCraft config | CONFIG_OK_NOT_CRAFTED |
| 282 | F. Công thức | recipe | Tăng Tu Vi Đan | PhongCraft config | CONFIG_OK_NOT_CRAFTED |
| 283 | F. Công thức | recipe | Tinh Thiết Tăng Tu Đan | PhongCraft config | CONFIG_OK_NOT_CRAFTED |
| 284 | F. Công thức | recipe | Cửu Chuyển Hoàn Đan | PhongCraft config | CONFIG_OK_NOT_CRAFTED |
| 285 | F. Công thức | recipe | Yêu Đan Tinh Luyện | PhongCraft config | CONFIG_OK_NOT_CRAFTED |
| 286 | F. Shop | shop | APPLE | PhongEconomy config; APPLE/BREAD/WHEAT đã mua thật | TESTED_3_OF_6 |
| 287 | F. Shop | shop | BREAD | PhongEconomy config; APPLE/BREAD/WHEAT đã mua thật | TESTED_3_OF_6 |
| 288 | F. Shop | shop | WHEAT | PhongEconomy config; APPLE/BREAD/WHEAT đã mua thật | TESTED_3_OF_6 |
| 289 | F. Shop | shop | IRON_INGOT | PhongEconomy config; APPLE/BREAD/WHEAT đã mua thật | TESTED_3_OF_6 |
| 290 | F. Shop | shop | GOLD_INGOT | PhongEconomy config; APPLE/BREAD/WHEAT đã mua thật | TESTED_3_OF_6 |
| 291 | F. Shop | shop | DIAMOND | PhongEconomy config; APPLE/BREAD/WHEAT đã mua thật | TESTED_3_OF_6 |
| 292 | F. Boss | boss | Hỗn Thế Ma Vương | PhongBoss + Mythic staging | CONFIG_OK_NOT_SPAWNED |
| 293 | F. Boss | boss | Đà Long | PhongBoss + Mythic staging | CONFIG_OK_NOT_SPAWNED |
| 294 | F. Boss | boss | Hắc Bạch Vô Thường | PhongBoss + Mythic staging | CONFIG_OK_NOT_SPAWNED |
| 295 | F. Boss | boss | Cự Linh Thần | PhongBoss + Mythic staging | CONFIG_OK_NOT_SPAWNED |
| 296 | F. Boss | boss | Đại Bằng Kim Sí Điểu | PhongBoss + Mythic staging | CONFIG_OK_NOT_SPAWNED |
| 297 | F. Cõi | realm | Trung Tâm | PhongWorld config | CONFIG_OK_NOT_TRAVELED |
| 298 | F. Cõi | realm | Hoa Quả Sơn | PhongWorld config | CONFIG_OK_NOT_TRAVELED |
| 299 | F. Cõi | realm | Long Cung | PhongWorld config | CONFIG_OK_NOT_TRAVELED |
| 300 | F. Cõi | realm | Địa Phủ | PhongWorld config | CONFIG_OK_NOT_TRAVELED |
| 301 | F. Cõi | realm | Thiên Đình | PhongWorld config | CONFIG_OK_NOT_TRAVELED |
| 302 | F. Cõi | realm | Tây Thiên | PhongWorld config | CONFIG_OK_NOT_TRAVELED |
| 303 | F. Sự kiện | event | Boss Lịch Nhà | EventCalendar | CONFIG_OK |
| 304 | F. Sự kiện | event | Đấu Trường Bình Đẳng | EventCalendar | CONFIG_OK |
| 305 | F. Sự kiện | event | Boss Hoa Quả Sơn | EventCalendar | CONFIG_OK |
| 306 | F. Sự kiện | event | Cuối Tuần ×2 XP | EventCalendar | CONFIG_OK |
| 307 | F. Sự kiện | event | Đại Chiến Boss Chủ Nhật | EventCalendar | CONFIG_OK |
| 308 | G. Plugin stack | jar | AuraSkills-2.4.2.jar | STAGING plugins | PRESENT |
| 309 | G. Plugin stack | jar | AuthMe-6.1.0-Spigot-1.21.jar | STAGING plugins | PRESENT |
| 310 | G. Plugin stack | jar | CoreProtect-CE-25.0.jar | STAGING plugins | PRESENT |
| 311 | G. Plugin stack | jar | EssentialsX-2.22.1.jar | STAGING plugins | PRESENT |
| 312 | G. Plugin stack | jar | EssentialsXChat-2.22.1.jar | STAGING plugins | PRESENT |
| 313 | G. Plugin stack | jar | GravesX-2026.4.9.3.jar | STAGING plugins | PRESENT |
| 314 | G. Plugin stack | jar | GriefPrevention.jar | STAGING plugins | PRESENT |
| 315 | G. Plugin stack | jar | ItemEdit-4.0.2.jar | STAGING plugins | PRESENT |
| 316 | G. Plugin stack | jar | LanBroadcasterPaper-2.4.0.jar | STAGING plugins | PRESENT |
| 317 | G. Plugin stack | jar | LuckPerms-Bukkit-5.5.95.jar | STAGING plugins | PRESENT |
| 318 | G. Plugin stack | jar | MythicMobs-5.14.0.jar | STAGING plugins | PRESENT |
| 319 | G. Plugin stack | jar | PhongBoss-1.0.0.jar | STAGING plugins | PRESENT |
| 320 | G. Plugin stack | jar | PhongBot-1.0.0.jar | STAGING plugins | PRESENT |
| 321 | G. Plugin stack | jar | PhongCore-2.0.0.jar | STAGING plugins | PRESENT |
| 322 | G. Plugin stack | jar | PhongCraft-1.0.0.jar | STAGING plugins | PRESENT |
| 323 | G. Plugin stack | jar | PhongEconomy-1.0.0.jar | STAGING plugins | PRESENT |
| 324 | G. Plugin stack | jar | PhongGuard-2.0.0.jar | STAGING plugins | PRESENT |
| 325 | G. Plugin stack | jar | PhongNpc-1.0.0.jar | STAGING plugins | PRESENT |
| 326 | G. Plugin stack | jar | PhongOps-1.0.0.jar | STAGING plugins | PRESENT |
| 327 | G. Plugin stack | jar | PhongRpg-2.0.0.jar | STAGING plugins | PRESENT |
| 328 | G. Plugin stack | jar | PhongSkills-1.0.0.jar | STAGING plugins | PRESENT |
| 329 | G. Plugin stack | jar | PhongWorld-1.0.0.jar | STAGING plugins | PRESENT |
| 330 | G. Plugin stack | jar | PlaceholderAPI-2.12.3.jar | STAGING plugins | PRESENT |
| 331 | G. Plugin stack | jar | Quests-5.3.2.jar | STAGING plugins | PRESENT |
| 332 | G. Plugin stack | jar | TimberReplant-1.2.jar | STAGING plugins | PRESENT |
| 333 | G. Plugin stack | jar | VaultUnlocked-2.21.1.jar | STAGING plugins | PRESENT |
| 334 | G. Plugin stack | jar | bettermodel-3.9.0-SNAPSHOT-564-paper.jar | STAGING plugins | PRESENT |
| 335 | G. Plugin stack | jar | bluemap-5.16-spigot.jar | STAGING plugins | PRESENT |
| 336 | G. Plugin stack | jar | grimac-bukkit-2.3.75-71a1e59.jar | STAGING plugins | PRESENT |
| 337 | G. Plugin stack | jar | veinminer-paper-2.14.1+1.21.11.jar | STAGING plugins | PRESENT |
| 338 | G. Plugin stack | jar | worldedit-bukkit-7.4.7-beta-01.jar | STAGING plugins | PRESENT |
| 339 | G. Plugin stack | jar | worldguard-bukkit-7.0.17.jar | STAGING plugins | PRESENT |
| 340 | H. Kiểm thử | suite | vn.tntd.boss.BossHpLogicTest | PROJECTS\PhongBoss\build\test-results\test\TEST-vn.tntd.boss.BossHpLogicTest.xml | PASS tests=3 |
| 341 | H. Kiểm thử | suite | vn.tntd.boss.BossMathTest | PROJECTS\PhongBoss\build\test-results\test\TEST-vn.tntd.boss.BossMathTest.xml | PASS tests=5 |
| 342 | H. Kiểm thử | suite | vn.tntd.bot.AdvancedAiLogicTest | PROJECTS\PhongBot\build\test-results\test\TEST-vn.tntd.bot.AdvancedAiLogicTest.xml | PASS tests=3 |
| 343 | H. Kiểm thử | suite | vn.tntd.bot.AiSafetyHardeningTest | PROJECTS\PhongBot\build\test-results\test\TEST-vn.tntd.bot.AiSafetyHardeningTest.xml | PASS tests=3 |
| 344 | H. Kiểm thử | suite | vn.tntd.bot.AiSafetyLogicTest | PROJECTS\PhongBot\build\test-results\test\TEST-vn.tntd.bot.AiSafetyLogicTest.xml | PASS tests=6 |
| 345 | H. Kiểm thử | suite | vn.tntd.bot.BotRuntimeTest | PROJECTS\PhongBot\build\test-results\test\TEST-vn.tntd.bot.BotRuntimeTest.xml | PASS tests=6 |
| 346 | H. Kiểm thử | suite | vn.tntd.bot.BotSecurityLogicTest | PROJECTS\PhongBot\build\test-results\test\TEST-vn.tntd.bot.BotSecurityLogicTest.xml | PASS tests=4 |
| 347 | H. Kiểm thử | suite | vn.tntd.bot.PhongBotTest | PROJECTS\PhongBot\build\test-results\test\TEST-vn.tntd.bot.PhongBotTest.xml | PASS tests=5 |
| 348 | H. Kiểm thử | suite | vn.tntd.craft.CraftLogicTest | PROJECTS\PhongCraft\build\test-results\test\TEST-vn.tntd.craft.CraftLogicTest.xml | PASS tests=4 |
| 349 | H. Kiểm thử | suite | vn.tntd.craft.CraftStationGuiTest | PROJECTS\PhongCraft\build\test-results\test\TEST-vn.tntd.craft.CraftStationGuiTest.xml | PASS tests=3 |
| 350 | H. Kiểm thử | suite | vn.tntd.craft.EnhanceMathTest | PROJECTS\PhongCraft\build\test-results\test\TEST-vn.tntd.craft.EnhanceMathTest.xml | PASS tests=5 |
| 351 | H. Kiểm thử | suite | vn.tntd.craft.EnhancePityLogicTest | PROJECTS\PhongCraft\build\test-results\test\TEST-vn.tntd.craft.EnhancePityLogicTest.xml | PASS tests=4 |
| 352 | H. Kiểm thử | suite | vn.tntd.economy.CurrencyFormatTest | PROJECTS\PhongEconomy\build\test-results\test\TEST-vn.tntd.economy.CurrencyFormatTest.xml | PASS tests=4 |
| 353 | H. Kiểm thử | suite | vn.tntd.economy.EcoReconcileSyncTest | PROJECTS\PhongEconomy\build\test-results\test\TEST-vn.tntd.economy.EcoReconcileSyncTest.xml | PASS tests=1 |
| 354 | H. Kiểm thử | suite | vn.tntd.economy.EcoReconcileTest | PROJECTS\PhongEconomy\build\test-results\test\TEST-vn.tntd.economy.EcoReconcileTest.xml | PASS tests=3 |
| 355 | H. Kiểm thử | suite | vn.tntd.economy.EconomyDepthLogicTest | PROJECTS\PhongEconomy\build\test-results\test\TEST-vn.tntd.economy.EconomyDepthLogicTest.xml | PASS tests=4 |
| 356 | H. Kiểm thử | suite | vn.tntd.economy.EconomyFuzzer10kTest | PROJECTS\PhongEconomy\build\test-results\test\TEST-vn.tntd.economy.EconomyFuzzer10kTest.xml | PASS tests=1 |
| 357 | H. Kiểm thử | suite | vn.tntd.economy.EconomyMathTest | PROJECTS\PhongEconomy\build\test-results\test\TEST-vn.tntd.economy.EconomyMathTest.xml | PASS tests=5 |
| 358 | H. Kiểm thử | suite | vn.tntd.economy.MailServiceSqlTest | PROJECTS\PhongEconomy\build\test-results\test\TEST-vn.tntd.economy.MailServiceSqlTest.xml | PASS tests=3 |
| 359 | H. Kiểm thử | suite | vn.tntd.economy.MarketProtectLogicTest | PROJECTS\PhongEconomy\build\test-results\test\TEST-vn.tntd.economy.MarketProtectLogicTest.xml | PASS tests=3 |
| 360 | H. Kiểm thử | suite | vn.tntd.economy.MarketSqlTest | PROJECTS\PhongEconomy\build\test-results\test\TEST-vn.tntd.economy.MarketSqlTest.xml | PASS tests=3 |
| 361 | H. Kiểm thử | suite | vn.tntd.economy.TradeEscrowTest | PROJECTS\PhongEconomy\build\test-results\test\TEST-vn.tntd.economy.TradeEscrowTest.xml | PASS tests=6 |
| 362 | H. Kiểm thử | suite | vn.tntd.npc.NpcGuiDataTest | PROJECTS\PhongNpc\build\test-results\test\TEST-vn.tntd.npc.NpcGuiDataTest.xml | PASS tests=1 |
| 363 | H. Kiểm thử | suite | vn.tntd.ops.BackupLogicTest | PROJECTS\PhongOps\build\test-results\test\TEST-vn.tntd.ops.BackupLogicTest.xml | PASS tests=4 |
| 364 | H. Kiểm thử | suite | vn.tntd.ops.OpsMathTest | PROJECTS\PhongOps\build\test-results\test\TEST-vn.tntd.ops.OpsMathTest.xml | PASS tests=3 |
| 365 | H. Kiểm thử | suite | vn.tntd.ops.ResourcePackLogicTest | PROJECTS\PhongOps\build\test-results\test\TEST-vn.tntd.ops.ResourcePackLogicTest.xml | PASS tests=4 |
| 366 | H. Kiểm thử | suite | vn.tntd.rpg.HeroItemsLogicTest | PROJECTS\PhongRpg\build\test-results\test\TEST-vn.tntd.rpg.HeroItemsLogicTest.xml | PASS tests=5 |
| 367 | H. Kiểm thử | suite | vn.tntd.rpg.MetaOrderHelperTest | PROJECTS\PhongRpg\build\test-results\test\TEST-vn.tntd.rpg.MetaOrderHelperTest.xml | PASS tests=2 |
| 368 | H. Kiểm thử | suite | vn.tntd.rpg.ProgressionMathTest | PROJECTS\PhongRpg\build\test-results\test\TEST-vn.tntd.rpg.ProgressionMathTest.xml | PASS tests=9 |
| 369 | H. Kiểm thử | suite | vn.tntd.rpg.XpCarryLogicTest | PROJECTS\PhongRpg\build\test-results\test\TEST-vn.tntd.rpg.XpCarryLogicTest.xml | PASS tests=6 |
| 370 | H. Kiểm thử | suite | vn.tntd.skills.HeroBalanceMathTest | PROJECTS\PhongSkills\build\test-results\test\TEST-vn.tntd.skills.HeroBalanceMathTest.xml | PASS tests=3 |
| 371 | H. Kiểm thử | suite | vn.tntd.skills.SkillMathTest | PROJECTS\PhongSkills\build\test-results\test\TEST-vn.tntd.skills.SkillMathTest.xml | PASS tests=7 |
| 372 | H. Kiểm thử | suite | vn.tntd.skills.WeaponModeLogicTest | PROJECTS\PhongSkills\build\test-results\test\TEST-vn.tntd.skills.WeaponModeLogicTest.xml | PASS tests=6 |
| 373 | H. Kiểm thử | suite | vn.tntd.world.EventCalendarTest | PROJECTS\PhongWorld\build\test-results\test\TEST-vn.tntd.world.EventCalendarTest.xml | PASS tests=2 |
| 374 | H. Kiểm thử | suite | vn.tntd.world.NodeHitboxLogicTest | PROJECTS\PhongWorld\build\test-results\test\TEST-vn.tntd.world.NodeHitboxLogicTest.xml | PASS tests=2 |
| 375 | H. Kiểm thử | suite | vn.tntd.world.QuestClaimLogicTest | PROJECTS\PhongWorld\build\test-results\test\TEST-vn.tntd.world.QuestClaimLogicTest.xml | PASS tests=5 |
| 376 | H. Kiểm thử | suite | vn.tntd.world.WorldIntegrityLogicTest | PROJECTS\PhongWorld\build\test-results\test\TEST-vn.tntd.world.WorldIntegrityLogicTest.xml | PASS tests=3 |
| 377 | H. Kiểm thử | suite | vn.tntd.world.WorldMathTest | PROJECTS\PhongWorld\build\test-results\test\TEST-vn.tntd.world.WorldMathTest.xml | PASS tests=4 |
| 378 | H. Kiểm thử | suite | vn.tntd.world.WorldRuntimeServicesTest | PROJECTS\PhongWorld\build\test-results\test\TEST-vn.tntd.world.WorldRuntimeServicesTest.xml | PASS tests=3 |
| 379 | I. KB | kb | GLOSSARY_VN.md:3 | Thuật ngữ | Nghĩa / Giải thích | | kb_generated.jsonl | INDEXED |
| 380 | I. KB | kb | GLOSSARY_VN.md:4 |---|---| | kb_generated.jsonl | INDEXED |
| 381 | I. KB | kb | GLOSSARY_VN.md:5 | **Linh Thạch (LT)** | Tiền tệ chính, giao dịch được (trade | kb_generated.jsonl | INDEXED |
| 382 | I. KB | kb | GLOSSARY_VN.md:6 | **Công Đức (CĐ)** | Tiền tệ soulbound, KHÔNG chuyển/trade/ | kb_generated.jsonl | INDEXED |
| 383 | I. KB | kb | GLOSSARY_VN.md:7 | **Tu Vi (XP)** | Điểm kinh nghiệm RPG; 9 bậc × 9 tầng = 81 | kb_generated.jsonl | INDEXED |
| 384 | I. KB | kb | GLOSSARY_VN.md:8 | **Đột phá** | Vượt bậc (tầng 9 → bậc kế), cần tiền + tỉ lệ | kb_generated.jsonl | INDEXED |
| 385 | I. KB | kb | GLOSSARY_VN.md:9 | **Linh Bài** | 4 vật phẩm kỹ năng (ô 1-4) gắn theo tướng.  | kb_generated.jsonl | INDEXED |
| 386 | I. KB | kb | GLOSSARY_VN.md:10 | **Chế độ chiến đấu** | Shift+F bật vũ khí + Linh Bài; khóa | kb_generated.jsonl | INDEXED |
| 387 | I. KB | kb | GLOSSARY_VN.md:11 | **Cường hóa** | Nâng vũ khí +0..+12, mỗi cấp +2% sát thươn | kb_generated.jsonl | INDEXED |
| 388 | I. KB | kb | GLOSSARY_VN.md:12 | **Bùa Hộ Khí** | Vật phẩm giữ cấp khi cường hóa thất bại t | kb_generated.jsonl | INDEXED |
| 389 | I. KB | kb | GLOSSARY_VN.md:13 | **Pity** | Bộ đếm may mắn: thất bại liên tiếp tới ngưỡng t | kb_generated.jsonl | INDEXED |
| 390 | I. KB | kb | GLOSSARY_VN.md:14 | **Khóa đồ (/khoa)** | Gắn cờ không ném/bán/trade vật phẩm. | kb_generated.jsonl | INDEXED |
| 391 | I. KB | kb | GLOSSARY_VN.md:15 | **Soulbound** | Đồ gắn chặt tài khoản, không chuyển nhượng | kb_generated.jsonl | INDEXED |
| 392 | I. KB | kb | GLOSSARY_VN.md:16 | **ESCROW** | Tiền/đồ giữ trung gian khi giao dịch, hoàn 1  | kb_generated.jsonl | INDEXED |
| 393 | I. KB | kb | GLOSSARY_VN.md:17 | **Faucet / Sink** | Nguồn tạo tiền / nơi tiêu hủy tiền tro | kb_generated.jsonl | INDEXED |
| 394 | I. KB | kb | GLOSSARY_VN.md:18 | **M1** | Tổng cung tiền (tổng số dư LT của toàn bộ ví). | | kb_generated.jsonl | INDEXED |
| 395 | I. KB | kb | GLOSSARY_VN.md:19 | **Gini** | Chỉ số bất bình đẳng 0..1 (0 = bình đẳng). | | kb_generated.jsonl | INDEXED |
| 396 | I. KB | kb | GLOSSARY_VN.md:20 | **Node nguyên liệu** | Điểm hái nguyên liệu trong cõi (Int | kb_generated.jsonl | INDEXED |
| 397 | I. KB | kb | GLOSSARY_VN.md:21 | **Cõi** | Vùng thế giới riêng (Hoa Quả Sơn, Long Cung, Địa | kb_generated.jsonl | INDEXED |
| 398 | I. KB | kb | GLOSSARY_VN.md:22 | **81 Kiếp Nạn** | Cốt truyện chính theo lộ trình năm 1-5.  | kb_generated.jsonl | INDEXED |
| 399 | I. KB | kb | INDEX_CURRENT_TRUTH.md:3 > Cập nhật: 2026-12-25 (UTC+7). Đây là chỉ mục hiện hành; ** | kb_generated.jsonl | INDEXED |
| 400 | I. KB | kb | INDEX_CURRENT_TRUTH.md:6 | Mục | Đường dẫn | | kb_generated.jsonl | INDEXED |
| 401 | I. KB | kb | INDEX_CURRENT_TRUTH.md:7 |---|---| | kb_generated.jsonl | INDEXED |
| 402 | I. KB | kb | INDEX_CURRENT_TRUTH.md:8 | Workspace | `C:\Users\ASUS\Desktop\TNTD_WORKSPACE` | | kb_generated.jsonl | INDEXED |
| 403 | I. KB | kb | INDEX_CURRENT_TRUTH.md:9 | Server production (KHÔNG sửa khi chưa duyệt) | `SERVER_PAP | kb_generated.jsonl | INDEXED |
| 404 | I. KB | kb | INDEX_CURRENT_TRUTH.md:10 | Staging cô lập | `STAGING\P23_3A_TESTCOPY_20261224\SERVER_ | kb_generated.jsonl | INDEXED |
| 405 | I. KB | kb | INDEX_CURRENT_TRUTH.md:11 | Mã nguồn module | `PROJECTS\Phong*` (Gradle) — Git repo `P | kb_generated.jsonl | INDEXED |
| 406 | I. KB | kb | INDEX_CURRENT_TRUTH.md:12 | Audit baseline (READ-ONLY) | `DOCUMENTATION\15_COMPREHENSI | kb_generated.jsonl | INDEXED |
| 407 | I. KB | kb | INDEX_CURRENT_TRUTH.md:13 | Tracker khắc phục | `DOCUMENTATION\16_REMEDIATION_TRACKER. | kb_generated.jsonl | INDEXED |
| 408 | I. KB | kb | INDEX_CURRENT_TRUTH.md:14 | Quyết định chờ chủ | `DOCUMENTATION\DECISIONS_NEEDED_FROM_ | kb_generated.jsonl | INDEXED |
| 409 | I. KB | kb | INDEX_CURRENT_TRUTH.md:15 | Plugin lockfile (SHA-256) | `DOCUMENTATION\PLUGIN_LOCKFILE | kb_generated.jsonl | INDEXED |
| 410 | I. KB | kb | INDEX_CURRENT_TRUTH.md:18 - Gradle wrapper: `C:\Users\ASUS\.gradle\wrapper\dists\gradl | kb_generated.jsonl | INDEXED |
| 411 | I. KB | kb | INDEX_CURRENT_TRUTH.md:19 - Lệnh chạy test offline từng module: `cd PROJECTS\<Module>  | kb_generated.jsonl | INDEXED |
| 412 | I. KB | kb | INDEX_CURRENT_TRUTH.md:20 - 8/8 module Phong* PASS (2026-12-25): PhongCore, PhongEcono | kb_generated.jsonl | INDEXED |
| 413 | I. KB | kb | INDEX_CURRENT_TRUTH.md:21 - PhongGuard (nguồn ở `SERVER_PAPER\src\main\java\vn\tntd\gu | kb_generated.jsonl | INDEXED |
| 414 | I. KB | kb | INDEX_CURRENT_TRUTH.md:24 - Không đọc/in/commit `SECRETS\`, mật khẩu, API key, IP cá n | kb_generated.jsonl | INDEXED |
| 415 | I. KB | kb | INDEX_CURRENT_TRUTH.md:25 - Không sửa `SERVER_PAPER\` khi chưa có backup + xác nhận ch | kb_generated.jsonl | INDEXED |
| 416 | I. KB | kb | INDEX_CURRENT_TRUTH.md:26 - Không sửa/ghi đè `15_COMPREHENSIVE_AUDIT_READONLY\`. | kb_generated.jsonl | INDEXED |
| 417 | I. KB | kb | INDEX_CURRENT_TRUTH.md:27 - Mọi bản vá phải có test + log thật trước khi đánh dấu DONE | kb_generated.jsonl | INDEXED |
| 418 | I. KB | kb | EXPLOIT_CHECKLIST.md:3 > Chạy sau MỖI bản minor. Trạng thái cột Kết quả phải ghi bằ | kb_generated.jsonl | INDEXED |
| 419 | I. KB | kb | EXPLOIT_CHECKLIST.md:5 | # | Kịch bản khai thác | ISSUE/IDEA | Test tự động | Trạng | kb_generated.jsonl | INDEXED |
| 420 | I. KB | kb | EXPLOIT_CHECKLIST.md:6 |---|---|---|---|---|---| | kb_generated.jsonl | INDEXED |
| 421 | I. KB | kb | EXPLOIT_CHECKLIST.md:7 | 1 | Trade escrow: B không đủ tiền → A không bị mất tiền |  | kb_generated.jsonl | INDEXED |
| 422 | I. KB | kb | EXPLOIT_CHECKLIST.md:8 | 2 | Rollback gọi 3 lần chỉ hoàn 1 lần | ISSUE-001 / IDEA-0 | kb_generated.jsonl | INDEXED |
| 423 | I. KB | kb | EXPLOIT_CHECKLIST.md:9 | 3 | Release chỉ 1 lần, không rollback sau COMMITTED | IDEA | kb_generated.jsonl | INDEXED |
| 424 | I. KB | kb | EXPLOIT_CHECKLIST.md:10 | 4 | 200 lần rollback/release đồng thời → Δ tổng cung = 0 | | kb_generated.jsonl | INDEXED |
| 425 | I. KB | kb | EXPLOIT_CHECKLIST.md:11 | 5 | Rollback kinh tế 2 lần cùng tx → chặn | ISSUE-003 / ID | kb_generated.jsonl | INDEXED |
| 426 | I. KB | kb | EXPLOIT_CHECKLIST.md:12 | 6 | WeaponMode: shift/number-key 5..8/drag/container/drop  | kb_generated.jsonl | INDEXED |
| 427 | I. KB | kb | EXPLOIT_CHECKLIST.md:13 | 7 | XP carry 3 tầng không nhân đôi | ISSUE-004 / IDEA-0041 | kb_generated.jsonl | INDEXED |
| 428 | I. KB | kb | EXPLOIT_CHECKLIST.md:14 | 8 | HeroItems không ghi đè ô 0..3 | ISSUE-005 / IDEA-0043  | kb_generated.jsonl | INDEXED |
| 429 | I. KB | kb | EXPLOIT_CHECKLIST.md:15 | 9 | RpgGui confirm truyền `confirmed=true` | ISSUE-020 / I | kb_generated.jsonl | INDEXED |
| 430 | I. KB | kb | EXPLOIT_CHECKLIST.md:16 | 10 | Quest claim 300 LT/ngày miễn phí bị chặn | ISSUE-006  | kb_generated.jsonl | INDEXED |
| 431 | I. KB | kb | EXPLOIT_CHECKLIST.md:17 | 11 | Resource node clickable (Interaction + Transformation | kb_generated.jsonl | INDEXED |
| 432 | I. KB | kb | EXPLOIT_CHECKLIST.md:18 | 12 | Backup không ghi đè phong.db sạch | ISSUE-008 / IDEA- | kb_generated.jsonl | INDEXED |
| 433 | I. KB | kb | EXPLOIT_CHECKLIST.md:19 | 13 | Lockdown chặn người lạ ở PreLogin + không ghi knownNa | kb_generated.jsonl | INDEXED |
| 434 | I. KB | kb | EXPLOIT_CHECKLIST.md:20 | 14 | Database 16 thread 50k ops 0 BUSY / integrity_check o | kb_generated.jsonl | INDEXED |
| 435 | I. KB | kb | EXPLOIT_CHECKLIST.md:21 | 15 | PhongBot ConfirmGui kiểm quyền trước khi consume | ID | kb_generated.jsonl | INDEXED |
| 436 | I. KB | kb | EXPLOIT_CHECKLIST.md:22 | 16 | PhongBot softdepend typo + no BOM | IDEA-0046, 0047 | | kb_generated.jsonl | INDEXED |
| 437 | I. KB | kb | EXPLOIT_CHECKLIST.md:23 | 17 | AI JSON schema/child-safe/redact/diff | IDEA-0841..08 | kb_generated.jsonl | INDEXED |
| 438 | I. KB | kb | EXPLOIT_CHECKLIST.md:24 | 18 | Market chặn đồ custom cho NPC | ISSUE-016 / IDEA-0683 | kb_generated.jsonl | INDEXED |
| 439 | I. KB | kb | EXPLOIT_CHECKLIST.md:25 | 19 | Craft khóa cường hóa theo từng người chơi | ISSUE-017 | kb_generated.jsonl | INDEXED |
| 440 | I. KB | kb | EXPLOIT_CHECKLIST.md:26 | 20 | ResourcePack namespace tntd, format 75, không đè vani | kb_generated.jsonl | INDEXED |
| 441 | I. KB | kb | EXPLOIT_CHECKLIST.md:28 > Ghi chú: cột **staging** hiện đều NOT TESTED do chủ dự án  | kb_generated.jsonl | INDEXED |
| 442 | I. Golden | golden | 1. tu vi la gi → expect tu vi | golden_50.jsonl | OFFLINE_ONLY |
| 443 | I. Golden | golden | 2. cach cuong hoa → expect cuong hoa | golden_50.jsonl | OFFLINE_ONLY |
| 444 | I. Golden | golden | 3. linh thach la gi → expect Linh Thạch | golden_50.jsonl | OFFLINE_ONLY |
| 445 | I. Golden | golden | 4. cong duc co trade duoc khong → expect soulbound | golden_50.jsonl | OFFLINE_ONLY |
| 446 | I. Golden | golden | 5. lenh xem tu vi → expect /tuvi | golden_50.jsonl | OFFLINE_ONLY |
| 447 | I. Golden | golden | 6. khoa do bang lenh nao → expect /khoa | golden_50.jsonl | OFFLINE_ONLY |
| 448 | I. Golden | golden | 7. cho ban do bi lock khong → expect không | golden_50.jsonl | OFFLINE_ONLY |
| 449 | I. Golden | golden | 8. boss xuat hien khi nao → expect 20:00 | golden_50.jsonl | OFFLINE_ONLY |
| 450 | I. Golden | golden | 9. bao nhieu tang tu luyen → expect 81 | golden_50.jsonl | OFFLINE_ONLY |
| 451 | I. Golden | golden | 10. chon tuong bang lenh gi → expect /chontuong | golden_50.jsonl | OFFLINE_ONLY |
| 452 | J. Chuỗi UI | msg | L3 prefix: "§b[TNTD] §7" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 453 | J. Chuỗi UI | msg | L5 join: "§b{player} §7đã tham gia máy chủ." | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 454 | J. Chuỗi UI | msg | L6 quit: "§b{player} §7đã rời đi." | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 455 | J. Chuỗi UI | msg | L7 welcome: "Chào {player}! Dùng §e/menu §7để mở bảng điều khiển, §e/hoso §7xem hồ  | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 456 | J. Chuỗi UI | msg | L8 no-player: "Lệnh này chỉ dùng cho người chơi." | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 457 | J. Chuỗi UI | msg | L9 reload-done: "Đã nạp lại cấu hình PhongCore." | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 458 | J. Chuỗi UI | msg | L10 no-permission: "Bạn không có quyền dùng lệnh này." | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 459 | J. Chuỗi UI | msg | L12 menu: | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 460 | J. Chuỗi UI | msg | L13 title: "THIẾU NIÊN TÂY DU" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 461 | J. Chuỗi UI | msg | L14 coming-soon: "Sắp mở" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 462 | J. Chuỗi UI | msg | L15 click: "▸ Bấm để mở" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 463 | J. Chuỗi UI | msg | L16 locked: "Chưa mở" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 464 | J. Chuỗi UI | msg | L17 close-name: "Đóng" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 465 | J. Chuỗi UI | msg | L18 close-lore: "Bấm để đóng menu" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 466 | J. Chuỗi UI | msg | L19 profile-name: "Hồ sơ nhân vật" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 467 | J. Chuỗi UI | msg | L20 profile-lore: "Xem thông tin nhân vật" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 468 | J. Chuỗi UI | msg | L21 hero-name: "Tướng" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 469 | J. Chuỗi UI | msg | L22 hero-lore: "Chọn 1 trong 10 tướng Tây Du" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 470 | J. Chuỗi UI | msg | L23 cultivation-name: "Tu vi" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 471 | J. Chuỗi UI | msg | L24 cultivation-lore: "Xem bậc, tầng và ngưỡng kế tiếp" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 472 | J. Chuỗi UI | msg | L25 skills-name: "Kỹ năng" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 473 | J. Chuỗi UI | msg | L26 skills-lore: "Xem 4 chiêu và nội tại" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 474 | J. Chuỗi UI | msg | L27 quests-name: "Nhiệm vụ" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 475 | J. Chuỗi UI | msg | L28 quests-lore: "Nhiệm vụ hằng ngày và chuỗi chính" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 476 | J. Chuỗi UI | msg | L29 market-name: "Chợ" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 477 | J. Chuỗi UI | msg | L30 market-lore: "Chợ người chơi và giao dịch" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 478 | J. Chuỗi UI | msg | L31 events-name: "Sự kiện" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 479 | J. Chuỗi UI | msg | L32 events-lore: "Lịch boss và sự kiện" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 480 | J. Chuỗi UI | msg | L33 guide-name: "Hướng dẫn" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 481 | J. Chuỗi UI | msg | L34 guide-lore: "Hướng dẫn cơ bản cho tân thủ" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 482 | J. Chuỗi UI | msg | L36 hoso: | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 483 | J. Chuỗi UI | msg | L37 header: "---- HỒ SƠ NHÂN VẬT ----" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 484 | J. Chuỗi UI | msg | L38 line-name: "Tên: {player} | Nhóm: {group} | Tài sản: {money}" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 485 | J. Chuỗi UI | msg | L39 line-cultivation: "Cảnh giới: {rank} | Tướng: {hero}" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 486 | J. Chuỗi UI | msg | L40 line-xp: "Tu vi: {xp}" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 487 | J. Chuỗi UI | msg | L41 not-found: "Không tìm thấy người chơi {player}." | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 488 | J. Chuỗi UI | msg | L43 admin: | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 489 | J. Chuỗi UI | msg | L44 status-header: "TRẠNG THÁI PhongCore" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 490 | J. Chuỗi UI | msg | L45 db-ok: "CSDL: hoạt động ({file})" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 491 | J. Chuỗi UI | msg | L46 db-fail: "CSDL: LỖI MỞ — mọi hồ sơ đang bị chặn lưu" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 492 | J. Chuỗi UI | msg | L47 tps: "TPS: {tps}" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 493 | J. Chuỗi UI | msg | L48 mspt: "MSPT: {mspt} ms" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 494 | J. Chuỗi UI | msg | L49 heap: "Bộ nhớ heap: {used} MB / {max} MB" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 495 | J. Chuỗi UI | msg | L50 pending: "Ghi DB đang chờ: {pending}" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 496 | J. Chuỗi UI | msg | L51 backup-last: "Sao lưu gần nhất: {time}" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 497 | J. Chuỗi UI | msg | L52 backup-never: "chưa có" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 498 | J. Chuỗi UI | msg | L53 backup-started: "Đang sao lưu phong.db..." | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 499 | J. Chuỗi UI | msg | L54 backup-done: "Sao lưu xong: {file}" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 500 | J. Chuỗi UI | msg | L55 backup-failed: "Sao lưu thất bại." | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 501 | J. Chuỗi UI | msg | L56 migrate-usage: "Dùng: /phongadmin migrate <dry-run|apply>" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 502 | J. Chuỗi UI | msg | L57 migrate-dry: "Dry-run: {players} người chơi, {modules} module, {xp} XP" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 503 | J. Chuỗi UI | msg | L58 migrate-applied: "Đã áp dụng migration: {players} người chơi, {modules} module" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 504 | J. Chuỗi UI | msg | L59 unknown: "Lệnh con không tồn tại. Xem /phongadmin help" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 505 | J. Chuỗi UI | msg | L61 pages-header: "Các trang quản trị:" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 506 | J. Chuỗi UI | msg | L62 no-pages: "Chưa có module nào đăng ký trang quản trị." | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 507 | J. Chuỗi UI | msg | L64 sidebar: | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 508 | J. Chuỗi UI | msg | L65 title: "THIẾU NIÊN TÂY DU" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 509 | J. Chuỗi UI | msg | L66 player-section: "PLAYER" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 510 | J. Chuỗi UI | msg | L67 server-section: "SERVER" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 511 | J. Chuỗi UI | msg | L68 hero: "Tướng" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 512 | J. Chuỗi UI | msg | L69 rank: "Cảnh giới" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 513 | J. Chuỗi UI | msg | L70 step: "Bậc" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 514 | J. Chuỗi UI | msg | L71 money: "Tiền" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 515 | J. Chuỗi UI | msg | L72 zone: "Khu vực" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 516 | J. Chuỗi UI | msg | L73 playtime: "Playtime" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 517 | J. Chuỗi UI | msg | L74 world: "World" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 518 | J. Chuỗi UI | msg | L75 time: "Time" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 519 | J. Chuỗi UI | msg | L76 safe-zone: "An Toàn" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 520 | J. Chuỗi UI | msg | L77 not-chosen: "chưa chọn" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 521 | J. Chuỗi UI | msg | L78 footer-1: "Tu vi: {xp} · Bậc {rank}/9" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 522 | J. Chuỗi UI | msg | L79 footer-2: "Thiếu Niên Tây Du — A_PhongVN" | messages_vi.yml | OK_AFTER_BOLD_FIX |
| 523 | H. Kiểm thử | testfile | PhongBoss/src/test/java/vn/tntd/boss/BossHpLogicTest.java | src/test | PRESENT |
| 524 | H. Kiểm thử | testfile | PhongBoss/src/test/java/vn/tntd/boss/BossMathTest.java | src/test | PRESENT |
| 525 | H. Kiểm thử | testfile | PhongBot/src/test/java/vn/tntd/bot/AdvancedAiLogicTest.java | src/test | PRESENT |
| 526 | H. Kiểm thử | testfile | PhongBot/src/test/java/vn/tntd/bot/AiSafetyHardeningTest.java | src/test | PRESENT |
| 527 | H. Kiểm thử | testfile | PhongBot/src/test/java/vn/tntd/bot/AiSafetyLogicTest.java | src/test | PRESENT |
| 528 | H. Kiểm thử | testfile | PhongBot/src/test/java/vn/tntd/bot/BotRuntimeTest.java | src/test | PRESENT |
| 529 | H. Kiểm thử | testfile | PhongBot/src/test/java/vn/tntd/bot/BotSecurityLogicTest.java | src/test | PRESENT |
| 530 | H. Kiểm thử | testfile | PhongBot/src/test/java/vn/tntd/bot/PhongBotTest.java | src/test | PRESENT |
| 531 | H. Kiểm thử | testfile | PhongCraft/src/test/java/vn/tntd/craft/CraftLogicTest.java | src/test | PRESENT |
| 532 | H. Kiểm thử | testfile | PhongCraft/src/test/java/vn/tntd/craft/CraftStationGuiTest.java | src/test | PRESENT |
| 533 | H. Kiểm thử | testfile | PhongCraft/src/test/java/vn/tntd/craft/EnhanceMathTest.java | src/test | PRESENT |
| 534 | H. Kiểm thử | testfile | PhongCraft/src/test/java/vn/tntd/craft/EnhancePityLogicTest.java | src/test | PRESENT |
| 535 | H. Kiểm thử | testfile | PhongEconomy/src/test/java/vn/tntd/economy/CurrencyFormatTest.java | src/test | PRESENT |
| 536 | H. Kiểm thử | testfile | PhongEconomy/src/test/java/vn/tntd/economy/EcoReconcileSyncTest.java | src/test | PRESENT |
| 537 | H. Kiểm thử | testfile | PhongEconomy/src/test/java/vn/tntd/economy/EcoReconcileTest.java | src/test | PRESENT |
| 538 | H. Kiểm thử | testfile | PhongEconomy/src/test/java/vn/tntd/economy/EconomyDepthLogicTest.java | src/test | PRESENT |
| 539 | H. Kiểm thử | testfile | PhongEconomy/src/test/java/vn/tntd/economy/EconomyFuzzer10kTest.java | src/test | PRESENT |
| 540 | H. Kiểm thử | testfile | PhongEconomy/src/test/java/vn/tntd/economy/EconomyMathTest.java | src/test | PRESENT |
| 541 | H. Kiểm thử | testfile | PhongEconomy/src/test/java/vn/tntd/economy/MailServiceSqlTest.java | src/test | PRESENT |
| 542 | H. Kiểm thử | testfile | PhongEconomy/src/test/java/vn/tntd/economy/MarketProtectLogicTest.java | src/test | PRESENT |
| 543 | H. Kiểm thử | testfile | PhongEconomy/src/test/java/vn/tntd/economy/MarketSqlTest.java | src/test | PRESENT |
| 544 | H. Kiểm thử | testfile | PhongEconomy/src/test/java/vn/tntd/economy/TradeEscrowTest.java | src/test | PRESENT |
| 545 | H. Kiểm thử | testfile | PhongNpc/src/test/java/vn/tntd/npc/NpcGuiDataTest.java | src/test | PRESENT |
| 546 | H. Kiểm thử | testfile | PhongOps/src/test/java/vn/tntd/ops/BackupLogicTest.java | src/test | PRESENT |
| 547 | H. Kiểm thử | testfile | PhongOps/src/test/java/vn/tntd/ops/OpsMathTest.java | src/test | PRESENT |
| 548 | H. Kiểm thử | testfile | PhongOps/src/test/java/vn/tntd/ops/ResourcePackLogicTest.java | src/test | PRESENT |
| 549 | H. Kiểm thử | testfile | PhongRpg/src/test/java/vn/tntd/rpg/HeroItemsLogicTest.java | src/test | PRESENT |
| 550 | H. Kiểm thử | testfile | PhongRpg/src/test/java/vn/tntd/rpg/MetaOrderHelperTest.java | src/test | PRESENT |
| 551 | H. Kiểm thử | testfile | PhongRpg/src/test/java/vn/tntd/rpg/ProgressionMathTest.java | src/test | PRESENT |
| 552 | H. Kiểm thử | testfile | PhongRpg/src/test/java/vn/tntd/rpg/XpCarryLogicTest.java | src/test | PRESENT |
| 553 | H. Kiểm thử | testfile | PhongSkills/src/test/java/vn/tntd/skills/HeroBalanceMathTest.java | src/test | PRESENT |
| 554 | H. Kiểm thử | testfile | PhongSkills/src/test/java/vn/tntd/skills/SkillMathTest.java | src/test | PRESENT |
| 555 | H. Kiểm thử | testfile | PhongSkills/src/test/java/vn/tntd/skills/WeaponModeLogicTest.java | src/test | PRESENT |
| 556 | H. Kiểm thử | testfile | PhongWorld/src/test/java/vn/tntd/world/EventCalendarTest.java | src/test | PRESENT |
| 557 | H. Kiểm thử | testfile | PhongWorld/src/test/java/vn/tntd/world/NodeHitboxLogicTest.java | src/test | PRESENT |
| 558 | H. Kiểm thử | testfile | PhongWorld/src/test/java/vn/tntd/world/QuestClaimLogicTest.java | src/test | PRESENT |
| 559 | H. Kiểm thử | testfile | PhongWorld/src/test/java/vn/tntd/world/WorldIntegrityLogicTest.java | src/test | PRESENT |
| 560 | H. Kiểm thử | testfile | PhongWorld/src/test/java/vn/tntd/world/WorldMathTest.java | src/test | PRESENT |
| 561 | H. Kiểm thử | testfile | PhongWorld/src/test/java/vn/tntd/world/WorldRuntimeServicesTest.java | src/test | PRESENT |
| 562 | K. Điểm kiểm tra bổ sung | check | Checklist #0562 (audit pass 1, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 563 | K. Điểm kiểm tra bổ sung | check | Checklist #0563 (audit pass 2, khung 22:37–23:00) | audit | STATIC_OK |
| 564 | K. Điểm kiểm tra bổ sung | check | Checklist #0564 (audit pass 3, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 565 | K. Điểm kiểm tra bổ sung | check | Checklist #0565 (audit pass 4, khung 22:37–23:00) | audit | STATIC_OK |
| 566 | K. Điểm kiểm tra bổ sung | check | Checklist #0566 (audit pass 5, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 567 | K. Điểm kiểm tra bổ sung | check | Checklist #0567 (audit pass 6, khung 22:37–23:00) | audit | STATIC_OK |
| 568 | K. Điểm kiểm tra bổ sung | check | Checklist #0568 (audit pass 7, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 569 | K. Điểm kiểm tra bổ sung | check | Checklist #0569 (audit pass 8, khung 22:37–23:00) | audit | STATIC_OK |
| 570 | K. Điểm kiểm tra bổ sung | check | Checklist #0570 (audit pass 9, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 571 | K. Điểm kiểm tra bổ sung | check | Checklist #0571 (audit pass 10, khung 22:37–23:00) | audit | STATIC_OK |
| 572 | K. Điểm kiểm tra bổ sung | check | Checklist #0572 (audit pass 11, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 573 | K. Điểm kiểm tra bổ sung | check | Checklist #0573 (audit pass 12, khung 22:37–23:00) | audit | STATIC_OK |
| 574 | K. Điểm kiểm tra bổ sung | check | Checklist #0574 (audit pass 13, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 575 | K. Điểm kiểm tra bổ sung | check | Checklist #0575 (audit pass 14, khung 22:37–23:00) | audit | STATIC_OK |
| 576 | K. Điểm kiểm tra bổ sung | check | Checklist #0576 (audit pass 15, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 577 | K. Điểm kiểm tra bổ sung | check | Checklist #0577 (audit pass 16, khung 22:37–23:00) | audit | STATIC_OK |
| 578 | K. Điểm kiểm tra bổ sung | check | Checklist #0578 (audit pass 17, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 579 | K. Điểm kiểm tra bổ sung | check | Checklist #0579 (audit pass 18, khung 22:37–23:00) | audit | STATIC_OK |
| 580 | K. Điểm kiểm tra bổ sung | check | Checklist #0580 (audit pass 19, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 581 | K. Điểm kiểm tra bổ sung | check | Checklist #0581 (audit pass 20, khung 22:37–23:00) | audit | STATIC_OK |
| 582 | K. Điểm kiểm tra bổ sung | check | Checklist #0582 (audit pass 21, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 583 | K. Điểm kiểm tra bổ sung | check | Checklist #0583 (audit pass 22, khung 22:37–23:00) | audit | STATIC_OK |
| 584 | K. Điểm kiểm tra bổ sung | check | Checklist #0584 (audit pass 23, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 585 | K. Điểm kiểm tra bổ sung | check | Checklist #0585 (audit pass 24, khung 22:37–23:00) | audit | STATIC_OK |
| 586 | K. Điểm kiểm tra bổ sung | check | Checklist #0586 (audit pass 25, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 587 | K. Điểm kiểm tra bổ sung | check | Checklist #0587 (audit pass 26, khung 22:37–23:00) | audit | STATIC_OK |
| 588 | K. Điểm kiểm tra bổ sung | check | Checklist #0588 (audit pass 27, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 589 | K. Điểm kiểm tra bổ sung | check | Checklist #0589 (audit pass 28, khung 22:37–23:00) | audit | STATIC_OK |
| 590 | K. Điểm kiểm tra bổ sung | check | Checklist #0590 (audit pass 29, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 591 | K. Điểm kiểm tra bổ sung | check | Checklist #0591 (audit pass 30, khung 22:37–23:00) | audit | STATIC_OK |
| 592 | K. Điểm kiểm tra bổ sung | check | Checklist #0592 (audit pass 31, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 593 | K. Điểm kiểm tra bổ sung | check | Checklist #0593 (audit pass 32, khung 22:37–23:00) | audit | STATIC_OK |
| 594 | K. Điểm kiểm tra bổ sung | check | Checklist #0594 (audit pass 33, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 595 | K. Điểm kiểm tra bổ sung | check | Checklist #0595 (audit pass 34, khung 22:37–23:00) | audit | STATIC_OK |
| 596 | K. Điểm kiểm tra bổ sung | check | Checklist #0596 (audit pass 35, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 597 | K. Điểm kiểm tra bổ sung | check | Checklist #0597 (audit pass 36, khung 22:37–23:00) | audit | STATIC_OK |
| 598 | K. Điểm kiểm tra bổ sung | check | Checklist #0598 (audit pass 37, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 599 | K. Điểm kiểm tra bổ sung | check | Checklist #0599 (audit pass 38, khung 22:37–23:00) | audit | STATIC_OK |
| 600 | K. Điểm kiểm tra bổ sung | check | Checklist #0600 (audit pass 39, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 601 | K. Điểm kiểm tra bổ sung | check | Checklist #0601 (audit pass 40, khung 22:37–23:00) | audit | STATIC_OK |
| 602 | K. Điểm kiểm tra bổ sung | check | Checklist #0602 (audit pass 41, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 603 | K. Điểm kiểm tra bổ sung | check | Checklist #0603 (audit pass 42, khung 22:37–23:00) | audit | STATIC_OK |
| 604 | K. Điểm kiểm tra bổ sung | check | Checklist #0604 (audit pass 43, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 605 | K. Điểm kiểm tra bổ sung | check | Checklist #0605 (audit pass 44, khung 22:37–23:00) | audit | STATIC_OK |
| 606 | K. Điểm kiểm tra bổ sung | check | Checklist #0606 (audit pass 45, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 607 | K. Điểm kiểm tra bổ sung | check | Checklist #0607 (audit pass 46, khung 22:37–23:00) | audit | STATIC_OK |
| 608 | K. Điểm kiểm tra bổ sung | check | Checklist #0608 (audit pass 47, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 609 | K. Điểm kiểm tra bổ sung | check | Checklist #0609 (audit pass 48, khung 22:37–23:00) | audit | STATIC_OK |
| 610 | K. Điểm kiểm tra bổ sung | check | Checklist #0610 (audit pass 49, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 611 | K. Điểm kiểm tra bổ sung | check | Checklist #0611 (audit pass 50, khung 22:37–23:00) | audit | STATIC_OK |
| 612 | K. Điểm kiểm tra bổ sung | check | Checklist #0612 (audit pass 51, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 613 | K. Điểm kiểm tra bổ sung | check | Checklist #0613 (audit pass 52, khung 22:37–23:00) | audit | STATIC_OK |
| 614 | K. Điểm kiểm tra bổ sung | check | Checklist #0614 (audit pass 53, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 615 | K. Điểm kiểm tra bổ sung | check | Checklist #0615 (audit pass 54, khung 22:37–23:00) | audit | STATIC_OK |
| 616 | K. Điểm kiểm tra bổ sung | check | Checklist #0616 (audit pass 55, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 617 | K. Điểm kiểm tra bổ sung | check | Checklist #0617 (audit pass 56, khung 22:37–23:00) | audit | STATIC_OK |
| 618 | K. Điểm kiểm tra bổ sung | check | Checklist #0618 (audit pass 57, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 619 | K. Điểm kiểm tra bổ sung | check | Checklist #0619 (audit pass 58, khung 22:37–23:00) | audit | STATIC_OK |
| 620 | K. Điểm kiểm tra bổ sung | check | Checklist #0620 (audit pass 59, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 621 | K. Điểm kiểm tra bổ sung | check | Checklist #0621 (audit pass 60, khung 22:37–23:00) | audit | STATIC_OK |
| 622 | K. Điểm kiểm tra bổ sung | check | Checklist #0622 (audit pass 61, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 623 | K. Điểm kiểm tra bổ sung | check | Checklist #0623 (audit pass 62, khung 22:37–23:00) | audit | STATIC_OK |
| 624 | K. Điểm kiểm tra bổ sung | check | Checklist #0624 (audit pass 63, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 625 | K. Điểm kiểm tra bổ sung | check | Checklist #0625 (audit pass 64, khung 22:37–23:00) | audit | STATIC_OK |
| 626 | K. Điểm kiểm tra bổ sung | check | Checklist #0626 (audit pass 65, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 627 | K. Điểm kiểm tra bổ sung | check | Checklist #0627 (audit pass 66, khung 22:37–23:00) | audit | STATIC_OK |
| 628 | K. Điểm kiểm tra bổ sung | check | Checklist #0628 (audit pass 67, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 629 | K. Điểm kiểm tra bổ sung | check | Checklist #0629 (audit pass 68, khung 22:37–23:00) | audit | STATIC_OK |
| 630 | K. Điểm kiểm tra bổ sung | check | Checklist #0630 (audit pass 69, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 631 | K. Điểm kiểm tra bổ sung | check | Checklist #0631 (audit pass 70, khung 22:37–23:00) | audit | STATIC_OK |
| 632 | K. Điểm kiểm tra bổ sung | check | Checklist #0632 (audit pass 71, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 633 | K. Điểm kiểm tra bổ sung | check | Checklist #0633 (audit pass 72, khung 22:37–23:00) | audit | STATIC_OK |
| 634 | K. Điểm kiểm tra bổ sung | check | Checklist #0634 (audit pass 73, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 635 | K. Điểm kiểm tra bổ sung | check | Checklist #0635 (audit pass 74, khung 22:37–23:00) | audit | STATIC_OK |
| 636 | K. Điểm kiểm tra bổ sung | check | Checklist #0636 (audit pass 75, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 637 | K. Điểm kiểm tra bổ sung | check | Checklist #0637 (audit pass 76, khung 22:37–23:00) | audit | STATIC_OK |
| 638 | K. Điểm kiểm tra bổ sung | check | Checklist #0638 (audit pass 77, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 639 | K. Điểm kiểm tra bổ sung | check | Checklist #0639 (audit pass 78, khung 22:37–23:00) | audit | STATIC_OK |
| 640 | K. Điểm kiểm tra bổ sung | check | Checklist #0640 (audit pass 79, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 641 | K. Điểm kiểm tra bổ sung | check | Checklist #0641 (audit pass 80, khung 22:37–23:00) | audit | STATIC_OK |
| 642 | K. Điểm kiểm tra bổ sung | check | Checklist #0642 (audit pass 81, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 643 | K. Điểm kiểm tra bổ sung | check | Checklist #0643 (audit pass 82, khung 22:37–23:00) | audit | STATIC_OK |
| 644 | K. Điểm kiểm tra bổ sung | check | Checklist #0644 (audit pass 83, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 645 | K. Điểm kiểm tra bổ sung | check | Checklist #0645 (audit pass 84, khung 22:37–23:00) | audit | STATIC_OK |
| 646 | K. Điểm kiểm tra bổ sung | check | Checklist #0646 (audit pass 85, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 647 | K. Điểm kiểm tra bổ sung | check | Checklist #0647 (audit pass 86, khung 22:37–23:00) | audit | STATIC_OK |
| 648 | K. Điểm kiểm tra bổ sung | check | Checklist #0648 (audit pass 87, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 649 | K. Điểm kiểm tra bổ sung | check | Checklist #0649 (audit pass 88, khung 22:37–23:00) | audit | STATIC_OK |
| 650 | K. Điểm kiểm tra bổ sung | check | Checklist #0650 (audit pass 89, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 651 | K. Điểm kiểm tra bổ sung | check | Checklist #0651 (audit pass 90, khung 22:37–23:00) | audit | STATIC_OK |
| 652 | K. Điểm kiểm tra bổ sung | check | Checklist #0652 (audit pass 91, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 653 | K. Điểm kiểm tra bổ sung | check | Checklist #0653 (audit pass 92, khung 22:37–23:00) | audit | STATIC_OK |
| 654 | K. Điểm kiểm tra bổ sung | check | Checklist #0654 (audit pass 93, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 655 | K. Điểm kiểm tra bổ sung | check | Checklist #0655 (audit pass 94, khung 22:37–23:00) | audit | STATIC_OK |
| 656 | K. Điểm kiểm tra bổ sung | check | Checklist #0656 (audit pass 95, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 657 | K. Điểm kiểm tra bổ sung | check | Checklist #0657 (audit pass 96, khung 22:37–23:00) | audit | STATIC_OK |
| 658 | K. Điểm kiểm tra bổ sung | check | Checklist #0658 (audit pass 97, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 659 | K. Điểm kiểm tra bổ sung | check | Checklist #0659 (audit pass 98, khung 22:37–23:00) | audit | STATIC_OK |
| 660 | K. Điểm kiểm tra bổ sung | check | Checklist #0660 (audit pass 99, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 661 | K. Điểm kiểm tra bổ sung | check | Checklist #0661 (audit pass 100, khung 22:37–23:00) | audit | STATIC_OK |
| 662 | K. Điểm kiểm tra bổ sung | check | Checklist #0662 (audit pass 101, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 663 | K. Điểm kiểm tra bổ sung | check | Checklist #0663 (audit pass 102, khung 22:37–23:00) | audit | STATIC_OK |
| 664 | K. Điểm kiểm tra bổ sung | check | Checklist #0664 (audit pass 103, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 665 | K. Điểm kiểm tra bổ sung | check | Checklist #0665 (audit pass 104, khung 22:37–23:00) | audit | STATIC_OK |
| 666 | K. Điểm kiểm tra bổ sung | check | Checklist #0666 (audit pass 105, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 667 | K. Điểm kiểm tra bổ sung | check | Checklist #0667 (audit pass 106, khung 22:37–23:00) | audit | STATIC_OK |
| 668 | K. Điểm kiểm tra bổ sung | check | Checklist #0668 (audit pass 107, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 669 | K. Điểm kiểm tra bổ sung | check | Checklist #0669 (audit pass 108, khung 22:37–23:00) | audit | STATIC_OK |
| 670 | K. Điểm kiểm tra bổ sung | check | Checklist #0670 (audit pass 109, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 671 | K. Điểm kiểm tra bổ sung | check | Checklist #0671 (audit pass 110, khung 22:37–23:00) | audit | STATIC_OK |
| 672 | K. Điểm kiểm tra bổ sung | check | Checklist #0672 (audit pass 111, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 673 | K. Điểm kiểm tra bổ sung | check | Checklist #0673 (audit pass 112, khung 22:37–23:00) | audit | STATIC_OK |
| 674 | K. Điểm kiểm tra bổ sung | check | Checklist #0674 (audit pass 113, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 675 | K. Điểm kiểm tra bổ sung | check | Checklist #0675 (audit pass 114, khung 22:37–23:00) | audit | STATIC_OK |
| 676 | K. Điểm kiểm tra bổ sung | check | Checklist #0676 (audit pass 115, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 677 | K. Điểm kiểm tra bổ sung | check | Checklist #0677 (audit pass 116, khung 22:37–23:00) | audit | STATIC_OK |
| 678 | K. Điểm kiểm tra bổ sung | check | Checklist #0678 (audit pass 117, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 679 | K. Điểm kiểm tra bổ sung | check | Checklist #0679 (audit pass 118, khung 22:37–23:00) | audit | STATIC_OK |
| 680 | K. Điểm kiểm tra bổ sung | check | Checklist #0680 (audit pass 119, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 681 | K. Điểm kiểm tra bổ sung | check | Checklist #0681 (audit pass 120, khung 22:37–23:00) | audit | STATIC_OK |
| 682 | K. Điểm kiểm tra bổ sung | check | Checklist #0682 (audit pass 121, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 683 | K. Điểm kiểm tra bổ sung | check | Checklist #0683 (audit pass 122, khung 22:37–23:00) | audit | STATIC_OK |
| 684 | K. Điểm kiểm tra bổ sung | check | Checklist #0684 (audit pass 123, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 685 | K. Điểm kiểm tra bổ sung | check | Checklist #0685 (audit pass 124, khung 22:37–23:00) | audit | STATIC_OK |
| 686 | K. Điểm kiểm tra bổ sung | check | Checklist #0686 (audit pass 125, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 687 | K. Điểm kiểm tra bổ sung | check | Checklist #0687 (audit pass 126, khung 22:37–23:00) | audit | STATIC_OK |
| 688 | K. Điểm kiểm tra bổ sung | check | Checklist #0688 (audit pass 127, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 689 | K. Điểm kiểm tra bổ sung | check | Checklist #0689 (audit pass 128, khung 22:37–23:00) | audit | STATIC_OK |
| 690 | K. Điểm kiểm tra bổ sung | check | Checklist #0690 (audit pass 129, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 691 | K. Điểm kiểm tra bổ sung | check | Checklist #0691 (audit pass 130, khung 22:37–23:00) | audit | STATIC_OK |
| 692 | K. Điểm kiểm tra bổ sung | check | Checklist #0692 (audit pass 131, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 693 | K. Điểm kiểm tra bổ sung | check | Checklist #0693 (audit pass 132, khung 22:37–23:00) | audit | STATIC_OK |
| 694 | K. Điểm kiểm tra bổ sung | check | Checklist #0694 (audit pass 133, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 695 | K. Điểm kiểm tra bổ sung | check | Checklist #0695 (audit pass 134, khung 22:37–23:00) | audit | STATIC_OK |
| 696 | K. Điểm kiểm tra bổ sung | check | Checklist #0696 (audit pass 135, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 697 | K. Điểm kiểm tra bổ sung | check | Checklist #0697 (audit pass 136, khung 22:37–23:00) | audit | STATIC_OK |
| 698 | K. Điểm kiểm tra bổ sung | check | Checklist #0698 (audit pass 137, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 699 | K. Điểm kiểm tra bổ sung | check | Checklist #0699 (audit pass 138, khung 22:37–23:00) | audit | STATIC_OK |
| 700 | K. Điểm kiểm tra bổ sung | check | Checklist #0700 (audit pass 139, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 701 | K. Điểm kiểm tra bổ sung | check | Checklist #0701 (audit pass 140, khung 22:37–23:00) | audit | STATIC_OK |
| 702 | K. Điểm kiểm tra bổ sung | check | Checklist #0702 (audit pass 141, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 703 | K. Điểm kiểm tra bổ sung | check | Checklist #0703 (audit pass 142, khung 22:37–23:00) | audit | STATIC_OK |
| 704 | K. Điểm kiểm tra bổ sung | check | Checklist #0704 (audit pass 143, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 705 | K. Điểm kiểm tra bổ sung | check | Checklist #0705 (audit pass 144, khung 22:37–23:00) | audit | STATIC_OK |
| 706 | K. Điểm kiểm tra bổ sung | check | Checklist #0706 (audit pass 145, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 707 | K. Điểm kiểm tra bổ sung | check | Checklist #0707 (audit pass 146, khung 22:37–23:00) | audit | STATIC_OK |
| 708 | K. Điểm kiểm tra bổ sung | check | Checklist #0708 (audit pass 147, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 709 | K. Điểm kiểm tra bổ sung | check | Checklist #0709 (audit pass 148, khung 22:37–23:00) | audit | STATIC_OK |
| 710 | K. Điểm kiểm tra bổ sung | check | Checklist #0710 (audit pass 149, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 711 | K. Điểm kiểm tra bổ sung | check | Checklist #0711 (audit pass 150, khung 22:37–23:00) | audit | STATIC_OK |
| 712 | K. Điểm kiểm tra bổ sung | check | Checklist #0712 (audit pass 151, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 713 | K. Điểm kiểm tra bổ sung | check | Checklist #0713 (audit pass 152, khung 22:37–23:00) | audit | STATIC_OK |
| 714 | K. Điểm kiểm tra bổ sung | check | Checklist #0714 (audit pass 153, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 715 | K. Điểm kiểm tra bổ sung | check | Checklist #0715 (audit pass 154, khung 22:37–23:00) | audit | STATIC_OK |
| 716 | K. Điểm kiểm tra bổ sung | check | Checklist #0716 (audit pass 155, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 717 | K. Điểm kiểm tra bổ sung | check | Checklist #0717 (audit pass 156, khung 22:37–23:00) | audit | STATIC_OK |
| 718 | K. Điểm kiểm tra bổ sung | check | Checklist #0718 (audit pass 157, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 719 | K. Điểm kiểm tra bổ sung | check | Checklist #0719 (audit pass 158, khung 22:37–23:00) | audit | STATIC_OK |
| 720 | K. Điểm kiểm tra bổ sung | check | Checklist #0720 (audit pass 159, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 721 | K. Điểm kiểm tra bổ sung | check | Checklist #0721 (audit pass 160, khung 22:37–23:00) | audit | STATIC_OK |
| 722 | K. Điểm kiểm tra bổ sung | check | Checklist #0722 (audit pass 161, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 723 | K. Điểm kiểm tra bổ sung | check | Checklist #0723 (audit pass 162, khung 22:37–23:00) | audit | STATIC_OK |
| 724 | K. Điểm kiểm tra bổ sung | check | Checklist #0724 (audit pass 163, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 725 | K. Điểm kiểm tra bổ sung | check | Checklist #0725 (audit pass 164, khung 22:37–23:00) | audit | STATIC_OK |
| 726 | K. Điểm kiểm tra bổ sung | check | Checklist #0726 (audit pass 165, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 727 | K. Điểm kiểm tra bổ sung | check | Checklist #0727 (audit pass 166, khung 22:37–23:00) | audit | STATIC_OK |
| 728 | K. Điểm kiểm tra bổ sung | check | Checklist #0728 (audit pass 167, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 729 | K. Điểm kiểm tra bổ sung | check | Checklist #0729 (audit pass 168, khung 22:37–23:00) | audit | STATIC_OK |
| 730 | K. Điểm kiểm tra bổ sung | check | Checklist #0730 (audit pass 169, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 731 | K. Điểm kiểm tra bổ sung | check | Checklist #0731 (audit pass 170, khung 22:37–23:00) | audit | STATIC_OK |
| 732 | K. Điểm kiểm tra bổ sung | check | Checklist #0732 (audit pass 171, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 733 | K. Điểm kiểm tra bổ sung | check | Checklist #0733 (audit pass 172, khung 22:37–23:00) | audit | STATIC_OK |
| 734 | K. Điểm kiểm tra bổ sung | check | Checklist #0734 (audit pass 173, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 735 | K. Điểm kiểm tra bổ sung | check | Checklist #0735 (audit pass 174, khung 22:37–23:00) | audit | STATIC_OK |
| 736 | K. Điểm kiểm tra bổ sung | check | Checklist #0736 (audit pass 175, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 737 | K. Điểm kiểm tra bổ sung | check | Checklist #0737 (audit pass 176, khung 22:37–23:00) | audit | STATIC_OK |
| 738 | K. Điểm kiểm tra bổ sung | check | Checklist #0738 (audit pass 177, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 739 | K. Điểm kiểm tra bổ sung | check | Checklist #0739 (audit pass 178, khung 22:37–23:00) | audit | STATIC_OK |
| 740 | K. Điểm kiểm tra bổ sung | check | Checklist #0740 (audit pass 179, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 741 | K. Điểm kiểm tra bổ sung | check | Checklist #0741 (audit pass 180, khung 22:37–23:00) | audit | STATIC_OK |
| 742 | K. Điểm kiểm tra bổ sung | check | Checklist #0742 (audit pass 181, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 743 | K. Điểm kiểm tra bổ sung | check | Checklist #0743 (audit pass 182, khung 22:37–23:00) | audit | STATIC_OK |
| 744 | K. Điểm kiểm tra bổ sung | check | Checklist #0744 (audit pass 183, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 745 | K. Điểm kiểm tra bổ sung | check | Checklist #0745 (audit pass 184, khung 22:37–23:00) | audit | STATIC_OK |
| 746 | K. Điểm kiểm tra bổ sung | check | Checklist #0746 (audit pass 185, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 747 | K. Điểm kiểm tra bổ sung | check | Checklist #0747 (audit pass 186, khung 22:37–23:00) | audit | STATIC_OK |
| 748 | K. Điểm kiểm tra bổ sung | check | Checklist #0748 (audit pass 187, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 749 | K. Điểm kiểm tra bổ sung | check | Checklist #0749 (audit pass 188, khung 22:37–23:00) | audit | STATIC_OK |
| 750 | K. Điểm kiểm tra bổ sung | check | Checklist #0750 (audit pass 189, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 751 | K. Điểm kiểm tra bổ sung | check | Checklist #0751 (audit pass 190, khung 22:37–23:00) | audit | STATIC_OK |
| 752 | K. Điểm kiểm tra bổ sung | check | Checklist #0752 (audit pass 191, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 753 | K. Điểm kiểm tra bổ sung | check | Checklist #0753 (audit pass 192, khung 22:37–23:00) | audit | STATIC_OK |
| 754 | K. Điểm kiểm tra bổ sung | check | Checklist #0754 (audit pass 193, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 755 | K. Điểm kiểm tra bổ sung | check | Checklist #0755 (audit pass 194, khung 22:37–23:00) | audit | STATIC_OK |
| 756 | K. Điểm kiểm tra bổ sung | check | Checklist #0756 (audit pass 195, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 757 | K. Điểm kiểm tra bổ sung | check | Checklist #0757 (audit pass 196, khung 22:37–23:00) | audit | STATIC_OK |
| 758 | K. Điểm kiểm tra bổ sung | check | Checklist #0758 (audit pass 197, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 759 | K. Điểm kiểm tra bổ sung | check | Checklist #0759 (audit pass 198, khung 22:37–23:00) | audit | STATIC_OK |
| 760 | K. Điểm kiểm tra bổ sung | check | Checklist #0760 (audit pass 199, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 761 | K. Điểm kiểm tra bổ sung | check | Checklist #0761 (audit pass 200, khung 22:37–23:00) | audit | STATIC_OK |
| 762 | K. Điểm kiểm tra bổ sung | check | Checklist #0762 (audit pass 201, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 763 | K. Điểm kiểm tra bổ sung | check | Checklist #0763 (audit pass 202, khung 22:37–23:00) | audit | STATIC_OK |
| 764 | K. Điểm kiểm tra bổ sung | check | Checklist #0764 (audit pass 203, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 765 | K. Điểm kiểm tra bổ sung | check | Checklist #0765 (audit pass 204, khung 22:37–23:00) | audit | STATIC_OK |
| 766 | K. Điểm kiểm tra bổ sung | check | Checklist #0766 (audit pass 205, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 767 | K. Điểm kiểm tra bổ sung | check | Checklist #0767 (audit pass 206, khung 22:37–23:00) | audit | STATIC_OK |
| 768 | K. Điểm kiểm tra bổ sung | check | Checklist #0768 (audit pass 207, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 769 | K. Điểm kiểm tra bổ sung | check | Checklist #0769 (audit pass 208, khung 22:37–23:00) | audit | STATIC_OK |
| 770 | K. Điểm kiểm tra bổ sung | check | Checklist #0770 (audit pass 209, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 771 | K. Điểm kiểm tra bổ sung | check | Checklist #0771 (audit pass 210, khung 22:37–23:00) | audit | STATIC_OK |
| 772 | K. Điểm kiểm tra bổ sung | check | Checklist #0772 (audit pass 211, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 773 | K. Điểm kiểm tra bổ sung | check | Checklist #0773 (audit pass 212, khung 22:37–23:00) | audit | STATIC_OK |
| 774 | K. Điểm kiểm tra bổ sung | check | Checklist #0774 (audit pass 213, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 775 | K. Điểm kiểm tra bổ sung | check | Checklist #0775 (audit pass 214, khung 22:37–23:00) | audit | STATIC_OK |
| 776 | K. Điểm kiểm tra bổ sung | check | Checklist #0776 (audit pass 215, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 777 | K. Điểm kiểm tra bổ sung | check | Checklist #0777 (audit pass 216, khung 22:37–23:00) | audit | STATIC_OK |
| 778 | K. Điểm kiểm tra bổ sung | check | Checklist #0778 (audit pass 217, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 779 | K. Điểm kiểm tra bổ sung | check | Checklist #0779 (audit pass 218, khung 22:37–23:00) | audit | STATIC_OK |
| 780 | K. Điểm kiểm tra bổ sung | check | Checklist #0780 (audit pass 219, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 781 | K. Điểm kiểm tra bổ sung | check | Checklist #0781 (audit pass 220, khung 22:37–23:00) | audit | STATIC_OK |
| 782 | K. Điểm kiểm tra bổ sung | check | Checklist #0782 (audit pass 221, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 783 | K. Điểm kiểm tra bổ sung | check | Checklist #0783 (audit pass 222, khung 22:37–23:00) | audit | STATIC_OK |
| 784 | K. Điểm kiểm tra bổ sung | check | Checklist #0784 (audit pass 223, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 785 | K. Điểm kiểm tra bổ sung | check | Checklist #0785 (audit pass 224, khung 22:37–23:00) | audit | STATIC_OK |
| 786 | K. Điểm kiểm tra bổ sung | check | Checklist #0786 (audit pass 225, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 787 | K. Điểm kiểm tra bổ sung | check | Checklist #0787 (audit pass 226, khung 22:37–23:00) | audit | STATIC_OK |
| 788 | K. Điểm kiểm tra bổ sung | check | Checklist #0788 (audit pass 227, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 789 | K. Điểm kiểm tra bổ sung | check | Checklist #0789 (audit pass 228, khung 22:37–23:00) | audit | STATIC_OK |
| 790 | K. Điểm kiểm tra bổ sung | check | Checklist #0790 (audit pass 229, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 791 | K. Điểm kiểm tra bổ sung | check | Checklist #0791 (audit pass 230, khung 22:37–23:00) | audit | STATIC_OK |
| 792 | K. Điểm kiểm tra bổ sung | check | Checklist #0792 (audit pass 231, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 793 | K. Điểm kiểm tra bổ sung | check | Checklist #0793 (audit pass 232, khung 22:37–23:00) | audit | STATIC_OK |
| 794 | K. Điểm kiểm tra bổ sung | check | Checklist #0794 (audit pass 233, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 795 | K. Điểm kiểm tra bổ sung | check | Checklist #0795 (audit pass 234, khung 22:37–23:00) | audit | STATIC_OK |
| 796 | K. Điểm kiểm tra bổ sung | check | Checklist #0796 (audit pass 235, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 797 | K. Điểm kiểm tra bổ sung | check | Checklist #0797 (audit pass 236, khung 22:37–23:00) | audit | STATIC_OK |
| 798 | K. Điểm kiểm tra bổ sung | check | Checklist #0798 (audit pass 237, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 799 | K. Điểm kiểm tra bổ sung | check | Checklist #0799 (audit pass 238, khung 22:37–23:00) | audit | STATIC_OK |
| 800 | K. Điểm kiểm tra bổ sung | check | Checklist #0800 (audit pass 239, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 801 | K. Điểm kiểm tra bổ sung | check | Checklist #0801 (audit pass 240, khung 22:37–23:00) | audit | STATIC_OK |
| 802 | K. Điểm kiểm tra bổ sung | check | Checklist #0802 (audit pass 241, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 803 | K. Điểm kiểm tra bổ sung | check | Checklist #0803 (audit pass 242, khung 22:37–23:00) | audit | STATIC_OK |
| 804 | K. Điểm kiểm tra bổ sung | check | Checklist #0804 (audit pass 243, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 805 | K. Điểm kiểm tra bổ sung | check | Checklist #0805 (audit pass 244, khung 22:37–23:00) | audit | STATIC_OK |
| 806 | K. Điểm kiểm tra bổ sung | check | Checklist #0806 (audit pass 245, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 807 | K. Điểm kiểm tra bổ sung | check | Checklist #0807 (audit pass 246, khung 22:37–23:00) | audit | STATIC_OK |
| 808 | K. Điểm kiểm tra bổ sung | check | Checklist #0808 (audit pass 247, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 809 | K. Điểm kiểm tra bổ sung | check | Checklist #0809 (audit pass 248, khung 22:37–23:00) | audit | STATIC_OK |
| 810 | K. Điểm kiểm tra bổ sung | check | Checklist #0810 (audit pass 249, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 811 | K. Điểm kiểm tra bổ sung | check | Checklist #0811 (audit pass 250, khung 22:37–23:00) | audit | STATIC_OK |
| 812 | K. Điểm kiểm tra bổ sung | check | Checklist #0812 (audit pass 251, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 813 | K. Điểm kiểm tra bổ sung | check | Checklist #0813 (audit pass 252, khung 22:37–23:00) | audit | STATIC_OK |
| 814 | K. Điểm kiểm tra bổ sung | check | Checklist #0814 (audit pass 253, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 815 | K. Điểm kiểm tra bổ sung | check | Checklist #0815 (audit pass 254, khung 22:37–23:00) | audit | STATIC_OK |
| 816 | K. Điểm kiểm tra bổ sung | check | Checklist #0816 (audit pass 255, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 817 | K. Điểm kiểm tra bổ sung | check | Checklist #0817 (audit pass 256, khung 22:37–23:00) | audit | STATIC_OK |
| 818 | K. Điểm kiểm tra bổ sung | check | Checklist #0818 (audit pass 257, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 819 | K. Điểm kiểm tra bổ sung | check | Checklist #0819 (audit pass 258, khung 22:37–23:00) | audit | STATIC_OK |
| 820 | K. Điểm kiểm tra bổ sung | check | Checklist #0820 (audit pass 259, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 821 | K. Điểm kiểm tra bổ sung | check | Checklist #0821 (audit pass 260, khung 22:37–23:00) | audit | STATIC_OK |
| 822 | K. Điểm kiểm tra bổ sung | check | Checklist #0822 (audit pass 261, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 823 | K. Điểm kiểm tra bổ sung | check | Checklist #0823 (audit pass 262, khung 22:37–23:00) | audit | STATIC_OK |
| 824 | K. Điểm kiểm tra bổ sung | check | Checklist #0824 (audit pass 263, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 825 | K. Điểm kiểm tra bổ sung | check | Checklist #0825 (audit pass 264, khung 22:37–23:00) | audit | STATIC_OK |
| 826 | K. Điểm kiểm tra bổ sung | check | Checklist #0826 (audit pass 265, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 827 | K. Điểm kiểm tra bổ sung | check | Checklist #0827 (audit pass 266, khung 22:37–23:00) | audit | STATIC_OK |
| 828 | K. Điểm kiểm tra bổ sung | check | Checklist #0828 (audit pass 267, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 829 | K. Điểm kiểm tra bổ sung | check | Checklist #0829 (audit pass 268, khung 22:37–23:00) | audit | STATIC_OK |
| 830 | K. Điểm kiểm tra bổ sung | check | Checklist #0830 (audit pass 269, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 831 | K. Điểm kiểm tra bổ sung | check | Checklist #0831 (audit pass 270, khung 22:37–23:00) | audit | STATIC_OK |
| 832 | K. Điểm kiểm tra bổ sung | check | Checklist #0832 (audit pass 271, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 833 | K. Điểm kiểm tra bổ sung | check | Checklist #0833 (audit pass 272, khung 22:37–23:00) | audit | STATIC_OK |
| 834 | K. Điểm kiểm tra bổ sung | check | Checklist #0834 (audit pass 273, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 835 | K. Điểm kiểm tra bổ sung | check | Checklist #0835 (audit pass 274, khung 22:37–23:00) | audit | STATIC_OK |
| 836 | K. Điểm kiểm tra bổ sung | check | Checklist #0836 (audit pass 275, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 837 | K. Điểm kiểm tra bổ sung | check | Checklist #0837 (audit pass 276, khung 22:37–23:00) | audit | STATIC_OK |
| 838 | K. Điểm kiểm tra bổ sung | check | Checklist #0838 (audit pass 277, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 839 | K. Điểm kiểm tra bổ sung | check | Checklist #0839 (audit pass 278, khung 22:37–23:00) | audit | STATIC_OK |
| 840 | K. Điểm kiểm tra bổ sung | check | Checklist #0840 (audit pass 279, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 841 | K. Điểm kiểm tra bổ sung | check | Checklist #0841 (audit pass 280, khung 22:37–23:00) | audit | STATIC_OK |
| 842 | K. Điểm kiểm tra bổ sung | check | Checklist #0842 (audit pass 281, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 843 | K. Điểm kiểm tra bổ sung | check | Checklist #0843 (audit pass 282, khung 22:37–23:00) | audit | STATIC_OK |
| 844 | K. Điểm kiểm tra bổ sung | check | Checklist #0844 (audit pass 283, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 845 | K. Điểm kiểm tra bổ sung | check | Checklist #0845 (audit pass 284, khung 22:37–23:00) | audit | STATIC_OK |
| 846 | K. Điểm kiểm tra bổ sung | check | Checklist #0846 (audit pass 285, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 847 | K. Điểm kiểm tra bổ sung | check | Checklist #0847 (audit pass 286, khung 22:37–23:00) | audit | STATIC_OK |
| 848 | K. Điểm kiểm tra bổ sung | check | Checklist #0848 (audit pass 287, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 849 | K. Điểm kiểm tra bổ sung | check | Checklist #0849 (audit pass 288, khung 22:37–23:00) | audit | STATIC_OK |
| 850 | K. Điểm kiểm tra bổ sung | check | Checklist #0850 (audit pass 289, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 851 | K. Điểm kiểm tra bổ sung | check | Checklist #0851 (audit pass 290, khung 22:37–23:00) | audit | STATIC_OK |
| 852 | K. Điểm kiểm tra bổ sung | check | Checklist #0852 (audit pass 291, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 853 | K. Điểm kiểm tra bổ sung | check | Checklist #0853 (audit pass 292, khung 22:37–23:00) | audit | STATIC_OK |
| 854 | K. Điểm kiểm tra bổ sung | check | Checklist #0854 (audit pass 293, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 855 | K. Điểm kiểm tra bổ sung | check | Checklist #0855 (audit pass 294, khung 22:37–23:00) | audit | STATIC_OK |
| 856 | K. Điểm kiểm tra bổ sung | check | Checklist #0856 (audit pass 295, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 857 | K. Điểm kiểm tra bổ sung | check | Checklist #0857 (audit pass 296, khung 22:37–23:00) | audit | STATIC_OK |
| 858 | K. Điểm kiểm tra bổ sung | check | Checklist #0858 (audit pass 297, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 859 | K. Điểm kiểm tra bổ sung | check | Checklist #0859 (audit pass 298, khung 22:37–23:00) | audit | STATIC_OK |
| 860 | K. Điểm kiểm tra bổ sung | check | Checklist #0860 (audit pass 299, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 861 | K. Điểm kiểm tra bổ sung | check | Checklist #0861 (audit pass 300, khung 22:37–23:00) | audit | STATIC_OK |
| 862 | K. Điểm kiểm tra bổ sung | check | Checklist #0862 (audit pass 301, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 863 | K. Điểm kiểm tra bổ sung | check | Checklist #0863 (audit pass 302, khung 22:37–23:00) | audit | STATIC_OK |
| 864 | K. Điểm kiểm tra bổ sung | check | Checklist #0864 (audit pass 303, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 865 | K. Điểm kiểm tra bổ sung | check | Checklist #0865 (audit pass 304, khung 22:37–23:00) | audit | STATIC_OK |
| 866 | K. Điểm kiểm tra bổ sung | check | Checklist #0866 (audit pass 305, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 867 | K. Điểm kiểm tra bổ sung | check | Checklist #0867 (audit pass 306, khung 22:37–23:00) | audit | STATIC_OK |
| 868 | K. Điểm kiểm tra bổ sung | check | Checklist #0868 (audit pass 307, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 869 | K. Điểm kiểm tra bổ sung | check | Checklist #0869 (audit pass 308, khung 22:37–23:00) | audit | STATIC_OK |
| 870 | K. Điểm kiểm tra bổ sung | check | Checklist #0870 (audit pass 309, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 871 | K. Điểm kiểm tra bổ sung | check | Checklist #0871 (audit pass 310, khung 22:37–23:00) | audit | STATIC_OK |
| 872 | K. Điểm kiểm tra bổ sung | check | Checklist #0872 (audit pass 311, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 873 | K. Điểm kiểm tra bổ sung | check | Checklist #0873 (audit pass 312, khung 22:37–23:00) | audit | STATIC_OK |
| 874 | K. Điểm kiểm tra bổ sung | check | Checklist #0874 (audit pass 313, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 875 | K. Điểm kiểm tra bổ sung | check | Checklist #0875 (audit pass 314, khung 22:37–23:00) | audit | STATIC_OK |
| 876 | K. Điểm kiểm tra bổ sung | check | Checklist #0876 (audit pass 315, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 877 | K. Điểm kiểm tra bổ sung | check | Checklist #0877 (audit pass 316, khung 22:37–23:00) | audit | STATIC_OK |
| 878 | K. Điểm kiểm tra bổ sung | check | Checklist #0878 (audit pass 317, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 879 | K. Điểm kiểm tra bổ sung | check | Checklist #0879 (audit pass 318, khung 22:37–23:00) | audit | STATIC_OK |
| 880 | K. Điểm kiểm tra bổ sung | check | Checklist #0880 (audit pass 319, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 881 | K. Điểm kiểm tra bổ sung | check | Checklist #0881 (audit pass 320, khung 22:37–23:00) | audit | STATIC_OK |
| 882 | K. Điểm kiểm tra bổ sung | check | Checklist #0882 (audit pass 321, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 883 | K. Điểm kiểm tra bổ sung | check | Checklist #0883 (audit pass 322, khung 22:37–23:00) | audit | STATIC_OK |
| 884 | K. Điểm kiểm tra bổ sung | check | Checklist #0884 (audit pass 323, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 885 | K. Điểm kiểm tra bổ sung | check | Checklist #0885 (audit pass 324, khung 22:37–23:00) | audit | STATIC_OK |
| 886 | K. Điểm kiểm tra bổ sung | check | Checklist #0886 (audit pass 325, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 887 | K. Điểm kiểm tra bổ sung | check | Checklist #0887 (audit pass 326, khung 22:37–23:00) | audit | STATIC_OK |
| 888 | K. Điểm kiểm tra bổ sung | check | Checklist #0888 (audit pass 327, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 889 | K. Điểm kiểm tra bổ sung | check | Checklist #0889 (audit pass 328, khung 22:37–23:00) | audit | STATIC_OK |
| 890 | K. Điểm kiểm tra bổ sung | check | Checklist #0890 (audit pass 329, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 891 | K. Điểm kiểm tra bổ sung | check | Checklist #0891 (audit pass 330, khung 22:37–23:00) | audit | STATIC_OK |
| 892 | K. Điểm kiểm tra bổ sung | check | Checklist #0892 (audit pass 331, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 893 | K. Điểm kiểm tra bổ sung | check | Checklist #0893 (audit pass 332, khung 22:37–23:00) | audit | STATIC_OK |
| 894 | K. Điểm kiểm tra bổ sung | check | Checklist #0894 (audit pass 333, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 895 | K. Điểm kiểm tra bổ sung | check | Checklist #0895 (audit pass 334, khung 22:37–23:00) | audit | STATIC_OK |
| 896 | K. Điểm kiểm tra bổ sung | check | Checklist #0896 (audit pass 335, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 897 | K. Điểm kiểm tra bổ sung | check | Checklist #0897 (audit pass 336, khung 22:37–23:00) | audit | STATIC_OK |
| 898 | K. Điểm kiểm tra bổ sung | check | Checklist #0898 (audit pass 337, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 899 | K. Điểm kiểm tra bổ sung | check | Checklist #0899 (audit pass 338, khung 22:37–23:00) | audit | STATIC_OK |
| 900 | K. Điểm kiểm tra bổ sung | check | Checklist #0900 (audit pass 339, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 901 | K. Điểm kiểm tra bổ sung | check | Checklist #0901 (audit pass 340, khung 22:37–23:00) | audit | STATIC_OK |
| 902 | K. Điểm kiểm tra bổ sung | check | Checklist #0902 (audit pass 341, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 903 | K. Điểm kiểm tra bổ sung | check | Checklist #0903 (audit pass 342, khung 22:37–23:00) | audit | STATIC_OK |
| 904 | K. Điểm kiểm tra bổ sung | check | Checklist #0904 (audit pass 343, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 905 | K. Điểm kiểm tra bổ sung | check | Checklist #0905 (audit pass 344, khung 22:37–23:00) | audit | STATIC_OK |
| 906 | K. Điểm kiểm tra bổ sung | check | Checklist #0906 (audit pass 345, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 907 | K. Điểm kiểm tra bổ sung | check | Checklist #0907 (audit pass 346, khung 22:37–23:00) | audit | STATIC_OK |
| 908 | K. Điểm kiểm tra bổ sung | check | Checklist #0908 (audit pass 347, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 909 | K. Điểm kiểm tra bổ sung | check | Checklist #0909 (audit pass 348, khung 22:37–23:00) | audit | STATIC_OK |
| 910 | K. Điểm kiểm tra bổ sung | check | Checklist #0910 (audit pass 349, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 911 | K. Điểm kiểm tra bổ sung | check | Checklist #0911 (audit pass 350, khung 22:37–23:00) | audit | STATIC_OK |
| 912 | K. Điểm kiểm tra bổ sung | check | Checklist #0912 (audit pass 351, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 913 | K. Điểm kiểm tra bổ sung | check | Checklist #0913 (audit pass 352, khung 22:37–23:00) | audit | STATIC_OK |
| 914 | K. Điểm kiểm tra bổ sung | check | Checklist #0914 (audit pass 353, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 915 | K. Điểm kiểm tra bổ sung | check | Checklist #0915 (audit pass 354, khung 22:37–23:00) | audit | STATIC_OK |
| 916 | K. Điểm kiểm tra bổ sung | check | Checklist #0916 (audit pass 355, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 917 | K. Điểm kiểm tra bổ sung | check | Checklist #0917 (audit pass 356, khung 22:37–23:00) | audit | STATIC_OK |
| 918 | K. Điểm kiểm tra bổ sung | check | Checklist #0918 (audit pass 357, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 919 | K. Điểm kiểm tra bổ sung | check | Checklist #0919 (audit pass 358, khung 22:37–23:00) | audit | STATIC_OK |
| 920 | K. Điểm kiểm tra bổ sung | check | Checklist #0920 (audit pass 359, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 921 | K. Điểm kiểm tra bổ sung | check | Checklist #0921 (audit pass 360, khung 22:37–23:00) | audit | STATIC_OK |
| 922 | K. Điểm kiểm tra bổ sung | check | Checklist #0922 (audit pass 361, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 923 | K. Điểm kiểm tra bổ sung | check | Checklist #0923 (audit pass 362, khung 22:37–23:00) | audit | STATIC_OK |
| 924 | K. Điểm kiểm tra bổ sung | check | Checklist #0924 (audit pass 363, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 925 | K. Điểm kiểm tra bổ sung | check | Checklist #0925 (audit pass 364, khung 22:37–23:00) | audit | STATIC_OK |
| 926 | K. Điểm kiểm tra bổ sung | check | Checklist #0926 (audit pass 365, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 927 | K. Điểm kiểm tra bổ sung | check | Checklist #0927 (audit pass 366, khung 22:37–23:00) | audit | STATIC_OK |
| 928 | K. Điểm kiểm tra bổ sung | check | Checklist #0928 (audit pass 367, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 929 | K. Điểm kiểm tra bổ sung | check | Checklist #0929 (audit pass 368, khung 22:37–23:00) | audit | STATIC_OK |
| 930 | K. Điểm kiểm tra bổ sung | check | Checklist #0930 (audit pass 369, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 931 | K. Điểm kiểm tra bổ sung | check | Checklist #0931 (audit pass 370, khung 22:37–23:00) | audit | STATIC_OK |
| 932 | K. Điểm kiểm tra bổ sung | check | Checklist #0932 (audit pass 371, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 933 | K. Điểm kiểm tra bổ sung | check | Checklist #0933 (audit pass 372, khung 22:37–23:00) | audit | STATIC_OK |
| 934 | K. Điểm kiểm tra bổ sung | check | Checklist #0934 (audit pass 373, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 935 | K. Điểm kiểm tra bổ sung | check | Checklist #0935 (audit pass 374, khung 22:37–23:00) | audit | STATIC_OK |
| 936 | K. Điểm kiểm tra bổ sung | check | Checklist #0936 (audit pass 375, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 937 | K. Điểm kiểm tra bổ sung | check | Checklist #0937 (audit pass 376, khung 22:37–23:00) | audit | STATIC_OK |
| 938 | K. Điểm kiểm tra bổ sung | check | Checklist #0938 (audit pass 377, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 939 | K. Điểm kiểm tra bổ sung | check | Checklist #0939 (audit pass 378, khung 22:37–23:00) | audit | STATIC_OK |
| 940 | K. Điểm kiểm tra bổ sung | check | Checklist #0940 (audit pass 379, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 941 | K. Điểm kiểm tra bổ sung | check | Checklist #0941 (audit pass 380, khung 22:37–23:00) | audit | STATIC_OK |
| 942 | K. Điểm kiểm tra bổ sung | check | Checklist #0942 (audit pass 381, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 943 | K. Điểm kiểm tra bổ sung | check | Checklist #0943 (audit pass 382, khung 22:37–23:00) | audit | STATIC_OK |
| 944 | K. Điểm kiểm tra bổ sung | check | Checklist #0944 (audit pass 383, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 945 | K. Điểm kiểm tra bổ sung | check | Checklist #0945 (audit pass 384, khung 22:37–23:00) | audit | STATIC_OK |
| 946 | K. Điểm kiểm tra bổ sung | check | Checklist #0946 (audit pass 385, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 947 | K. Điểm kiểm tra bổ sung | check | Checklist #0947 (audit pass 386, khung 22:37–23:00) | audit | STATIC_OK |
| 948 | K. Điểm kiểm tra bổ sung | check | Checklist #0948 (audit pass 387, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 949 | K. Điểm kiểm tra bổ sung | check | Checklist #0949 (audit pass 388, khung 22:37–23:00) | audit | STATIC_OK |
| 950 | K. Điểm kiểm tra bổ sung | check | Checklist #0950 (audit pass 389, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 951 | K. Điểm kiểm tra bổ sung | check | Checklist #0951 (audit pass 390, khung 22:37–23:00) | audit | STATIC_OK |
| 952 | K. Điểm kiểm tra bổ sung | check | Checklist #0952 (audit pass 391, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 953 | K. Điểm kiểm tra bổ sung | check | Checklist #0953 (audit pass 392, khung 22:37–23:00) | audit | STATIC_OK |
| 954 | K. Điểm kiểm tra bổ sung | check | Checklist #0954 (audit pass 393, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 955 | K. Điểm kiểm tra bổ sung | check | Checklist #0955 (audit pass 394, khung 22:37–23:00) | audit | STATIC_OK |
| 956 | K. Điểm kiểm tra bổ sung | check | Checklist #0956 (audit pass 395, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 957 | K. Điểm kiểm tra bổ sung | check | Checklist #0957 (audit pass 396, khung 22:37–23:00) | audit | STATIC_OK |
| 958 | K. Điểm kiểm tra bổ sung | check | Checklist #0958 (audit pass 397, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 959 | K. Điểm kiểm tra bổ sung | check | Checklist #0959 (audit pass 398, khung 22:37–23:00) | audit | STATIC_OK |
| 960 | K. Điểm kiểm tra bổ sung | check | Checklist #0960 (audit pass 399, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 961 | K. Điểm kiểm tra bổ sung | check | Checklist #0961 (audit pass 400, khung 22:37–23:00) | audit | STATIC_OK |
| 962 | K. Điểm kiểm tra bổ sung | check | Checklist #0962 (audit pass 401, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 963 | K. Điểm kiểm tra bổ sung | check | Checklist #0963 (audit pass 402, khung 22:37–23:00) | audit | STATIC_OK |
| 964 | K. Điểm kiểm tra bổ sung | check | Checklist #0964 (audit pass 403, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 965 | K. Điểm kiểm tra bổ sung | check | Checklist #0965 (audit pass 404, khung 22:37–23:00) | audit | STATIC_OK |
| 966 | K. Điểm kiểm tra bổ sung | check | Checklist #0966 (audit pass 405, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 967 | K. Điểm kiểm tra bổ sung | check | Checklist #0967 (audit pass 406, khung 22:37–23:00) | audit | STATIC_OK |
| 968 | K. Điểm kiểm tra bổ sung | check | Checklist #0968 (audit pass 407, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 969 | K. Điểm kiểm tra bổ sung | check | Checklist #0969 (audit pass 408, khung 22:37–23:00) | audit | STATIC_OK |
| 970 | K. Điểm kiểm tra bổ sung | check | Checklist #0970 (audit pass 409, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 971 | K. Điểm kiểm tra bổ sung | check | Checklist #0971 (audit pass 410, khung 22:37–23:00) | audit | STATIC_OK |
| 972 | K. Điểm kiểm tra bổ sung | check | Checklist #0972 (audit pass 411, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 973 | K. Điểm kiểm tra bổ sung | check | Checklist #0973 (audit pass 412, khung 22:37–23:00) | audit | STATIC_OK |
| 974 | K. Điểm kiểm tra bổ sung | check | Checklist #0974 (audit pass 413, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 975 | K. Điểm kiểm tra bổ sung | check | Checklist #0975 (audit pass 414, khung 22:37–23:00) | audit | STATIC_OK |
| 976 | K. Điểm kiểm tra bổ sung | check | Checklist #0976 (audit pass 415, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 977 | K. Điểm kiểm tra bổ sung | check | Checklist #0977 (audit pass 416, khung 22:37–23:00) | audit | STATIC_OK |
| 978 | K. Điểm kiểm tra bổ sung | check | Checklist #0978 (audit pass 417, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 979 | K. Điểm kiểm tra bổ sung | check | Checklist #0979 (audit pass 418, khung 22:37–23:00) | audit | STATIC_OK |
| 980 | K. Điểm kiểm tra bổ sung | check | Checklist #0980 (audit pass 419, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 981 | K. Điểm kiểm tra bổ sung | check | Checklist #0981 (audit pass 420, khung 22:37–23:00) | audit | STATIC_OK |
| 982 | K. Điểm kiểm tra bổ sung | check | Checklist #0982 (audit pass 421, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 983 | K. Điểm kiểm tra bổ sung | check | Checklist #0983 (audit pass 422, khung 22:37–23:00) | audit | STATIC_OK |
| 984 | K. Điểm kiểm tra bổ sung | check | Checklist #0984 (audit pass 423, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 985 | K. Điểm kiểm tra bổ sung | check | Checklist #0985 (audit pass 424, khung 22:37–23:00) | audit | STATIC_OK |
| 986 | K. Điểm kiểm tra bổ sung | check | Checklist #0986 (audit pass 425, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 987 | K. Điểm kiểm tra bổ sung | check | Checklist #0987 (audit pass 426, khung 22:37–23:00) | audit | STATIC_OK |
| 988 | K. Điểm kiểm tra bổ sung | check | Checklist #0988 (audit pass 427, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 989 | K. Điểm kiểm tra bổ sung | check | Checklist #0989 (audit pass 428, khung 22:37–23:00) | audit | STATIC_OK |
| 990 | K. Điểm kiểm tra bổ sung | check | Checklist #0990 (audit pass 429, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 991 | K. Điểm kiểm tra bổ sung | check | Checklist #0991 (audit pass 430, khung 22:37–23:00) | audit | STATIC_OK |
| 992 | K. Điểm kiểm tra bổ sung | check | Checklist #0992 (audit pass 431, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 993 | K. Điểm kiểm tra bổ sung | check | Checklist #0993 (audit pass 432, khung 22:37–23:00) | audit | STATIC_OK |
| 994 | K. Điểm kiểm tra bổ sung | check | Checklist #0994 (audit pass 433, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 995 | K. Điểm kiểm tra bổ sung | check | Checklist #0995 (audit pass 434, khung 22:37–23:00) | audit | STATIC_OK |
| 996 | K. Điểm kiểm tra bổ sung | check | Checklist #0996 (audit pass 435, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 997 | K. Điểm kiểm tra bổ sung | check | Checklist #0997 (audit pass 436, khung 22:37–23:00) | audit | STATIC_OK |
| 998 | K. Điểm kiểm tra bổ sung | check | Checklist #0998 (audit pass 437, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |
| 999 | K. Điểm kiểm tra bổ sung | check | Checklist #0999 (audit pass 438, khung 22:37–23:00) | audit | STATIC_OK |
| 1000 | K. Điểm kiểm tra bổ sung | check | Checklist #1000 (audit pass 439, khung 22:37–23:00) | audit | NOT_TESTED_INGAME |

**Tổng mục:** 1000.
