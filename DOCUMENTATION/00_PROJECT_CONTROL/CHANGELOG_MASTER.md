# CHANGELOG_MASTER — lịch sử thay đổi tổng hợp (nguồn: báo cáo phase + CHANGELOG cũ)

## P23.4-K — 2026-12-24 16:42–17:16 — Sidebar RGB 7 màu + small-caps + GUI thật (chest menu)

- **PhongCore 1.4.0** (26.171 B, SHA `9373FBF4…263E9B`):
  - `TntdText.rainbow7()` — tên "Thiếu Niên Tây Du" tô **7 màu RGB** theo từng ký tự
    (đỏ→cam→vàng→lục→lam→chàm→tím); `smallCaps()` — chữ Latin thành `ᴀ ʙ ᴄ` giữ dấu tiếng Việt.
  - Sidebar thêm **Playtime** (`Statistic.PLAY_ONE_MINUTE`), **World**, **Time** (HH:mm);
    thứ tự: Nhân vật → Tướng → Cảnh giới → Bậc → Tiền → Khu vực → Playtime → Time → World.
  - **GUI thật** `PhongMenu` — chest menu 27 ô (khung kính đỏ/xám/xanh/vàng như `GuiStyle` của mod,
    6 nút: Hồ sơ / Chọn tướng / Bộ chiêu / Tu vi / Tài sản / Khu vực), `InventoryClickEvent` cancel,
    bấm nút → hành động. Mở bằng `/menu` (permission `tntd.menu`). **Không dùng tellraw**.
- Test thật (bản sao): sidebar `ᴛʜɪếᴜ ɴɪêɴ ᴛâʏ ᴅᴜ` + `◐ ᴘʟᴀʏᴛɪᴍᴇ: 37p 35s` + `ᴡᴏʀʟᴅ: world`;
  `/menu` → WINDOW 63 slot, click ô 10 → `▸ HỒ SƠ — XpBot01`.
- Bản chính: `Done (61.162s)`, PhongCore 1.4.0 + TntdRpgBridge 1.4.0 boot OK.
- **Người chơi thật mới**: `LapisLazulii` (uuid `407908d0…`, xp=3) vào lúc 17:12 → giữ nguyên.
  Đã xoá record bot `XpBot01`; store 23 hồ sơ (22 gốc + LapisLazulii).
- Backup: `BACKUPS\P23_4I_REMOVE_PHONG_CMD_20261224-153257\PRE\` (PhongCore 1.3.0 cũ).
- Báo cáo: `13_REPORTS\P23_4K_SIDEBAR_RGB_MENU_GUI_20261224_171631.md`.

## P23.4-J — 2026-12-24 16:00–16:24 — Sidebar/tab palette mod · Skill click chuột phải · Map vào bản chính

- **PhongCore 1.3.0** (18.964 B, SHA `0672551B…FBA09`): chép `TntdPalette` (19 màu RGB hex,
  `RANK_TIER[9]`) + `TntdGlyphs` (glyph BMP an toàn font vanilla) từ TNTD mod
  (`A_TNTD/rpg/gui/`, `systems/ScoreboardManager.java`); viết lại sidebar/tab theo bố cục mod.
  Kết quả: `✦ THIẾU NIÊN TÂY DU ✦` / `───────────────` / `❤ Nhân vật` `⚔ Tướng` `✦ Cảnh giới`
  `✧ Bậc` `✔ Khu vực` `❖ Quyền` `◆ Tiền` / `Người tạo: A_PhongVN`.
- **TntdRpgBridge 1.4.0** (22.630 B, SHA `C4B39BFE…67A3FE`): class mới `SkillItems.java` —
  4 "Linh Bài" item ở hotbar 1–4, bấm **CHUỘT PHẢI** (air/block) để dùng chiêu qua `SkillCast`.
  Test thật: `/chontuong 1` → nhận 4 item → `✦ Kim Co Bong (-15 Linh Khí)`.
- **Map vào bản chính**: chép `world\datapacks\mcs\` từ bản sao — **143 structure** (chỉ
  `structure/`, bỏ advancement/function vì lỗi parse trên 1.21.11).
- **CHƯA làm**: style chat kiểu "antilog acc"/"phong profile" (không có source trong máy),
  VFX skill (cần client thật), resource pack (`RESOURCEPACKS\` rỗng).
- Báo cáo: `13_REPORTS\P23_4J_SIDEBAR_SKILLITEM_MAP_20261224_162405.md`.
- Trạng thái: `java=0`, store 22 hồ sơ.

## P23.4-I — 2026-12-24 15:32–15:53 — BỎ chữ "Phong" khỏi TÊN LỆNH (chỉ giữ trong message)

- **Bỏ 18 alias `/phong…`** trong `commands.yml` → lệnh trở lại tên gốc
  (`/login`, `/register`, `/tuvi`, `/chontuong`, `/chieu`, `/hoso`, …).
- **Message AuthMe** dùng `/login`, `/register` đúng **nguyên văn PhongAuth mod**
  (`§7[§bPhong§eAuth§7] §fVui lòng gõ §e/login <mật khẩu> §fđể đăng nhập!`) —
  tiền tố `[PhongAuth]` và `❖ Người tạo mod: A_PhongVN` **vẫn giữ**.
- Bỏ 5 alias khỏi `allowCommands` của AuthMe (không còn cần).
- **Đổi lệnh `/phongguard` → `/tntdguard`** (plugin PhongGuard 1.1.0 build lại,
  9.461 B SHA `EEED8B7E…335503`).
- Kiểm chứng thật (bản sao + bản chính): `/register` → `✔ Đăng ký tài khoản thành công!`;
  `/tntdguard status` chạy; `/phongguard` không còn (Unknown command).
- **0 lệnh còn chứa "phong"** (commands.yml, allowCommands, plugin.yml 3 plugin tự viết).
- Đã dọn record bot `XpBot07` trong bridge store bản chính → 22 hồ sơ, **diff = 0**.
- Backup: `BACKUPS\P23_4I_REMOVE_PHONG_CMD_20261224-153257\PRE\`.
- Báo cáo: `13_REPORTS\P23_4I_REMOVE_PHONG_FROM_COMMANDS_20261224_155348.md`.
- Trạng thái: `java=0`, port 25565/25577 trống.

## P23.4-H — 2026-12-24 14:40–15:00 — Login/Register theo ĐÚNG style PhongAuth mod

- **Tìm được source PhongAuth thật** trong archive:
  `ARCHIVE_20261220\OLD_COPY_01_PROJECTS_ThieuNienTayDu\src\main\java\A_TNTD\rpg\auth\`
  (`MessageUtil.java`, `AuthCommands.java` 27.899 B) → chép nguyên văn câu chữ.
- Style PhongAuth: `§7[§bPhong§eAuth§7] §fVui lòng gõ §e/login <mật khẩu> §fđể đăng nhập!`
  · `§a✔ Đăng nhập thành công!` · `§c✕ Sai mật khẩu xác thực!`
  · `✦ HỆ THỐNG BẢO MẬT PHONGAUTH ✦` · `§8❖ Người tạo mod: A_PhongVN`.
- **Áp vào AuthMe**: 22 message trong `messages_vn.yml` + viết lại `welcome.txt`.
  Test thật (bot): `[PhongAuth] Vui lòng gõ /phongdangnhap <mật khẩu> để đăng nhập!`
  → `✔ Đăng nhập thành công!` → `❖ Người tạo mod: A_PhongVN`.
- **Lỗi phát hiện + sửa**: alias `/phongdangky` bị AuthMe chặn trước khi đăng nhập vì
  `allowCommands` không có alias tên Phong → đã thêm 5 alias vào `allowCommands`.
  (chưa test lại — chờ khởi động lại bản sao)
- Backup: `BACKUPS\P23_4H_PHONGAUTH_STYLE_20261224-144323\PRE\`.
- Báo cáo: `13_REPORTS\P23_4H_PHONGAUTH_STYLE_20261224_150000.md`.
- Chưa test trên bản chính sau khi đổi style (chưa mở lại).

## P23.4-G — 2026-12-24 13:47–14:31 — Việt hóa thông điệp GriefPrevention + AuthMe theo style TNTD

- **GriefPrevention `messages.yml`: 232/235 thông điệp → tiếng Việt có dấu** (3 key giữ
  nguyên vì kỹ thuật: `HowToClaimRegex`, `TrappedChatKeyword`, `BookAuthor`).
  Xác minh: log `[GriefPrevention] Customizable messages loaded.`
- Kiểm thử thật bằng bot: `/trapped` → `Bạn xây được ở đây. Tự thoát đi.`;
  `/basicclaims` → `Đã về chế độ tạo khu đất cơ bản.`;
  `/abandonclaim` → `Hãy đứng trong khu đất muốn xoá, hoặc dùng /abandonallclaims.`
- **AuthMe**: `perPlayerLocale: true → false` (trước đó config `vn` nhưng người chơi vẫn
  thấy tiếng Anh vì AuthMe ưu tiên ngôn ngữ client); message `login_request`/`register_request`
  → `[TNTD]` + `/phongdangnhap`, `/phongdangky`.
  Kiểm thử: `[TNTD] Xin vui lòng đăng ký bằng lệnh /phongdangky <mật khẩu> <nhập lại mật khẩu>.`
- Đọc style thật từ mod: `AuthBootstrap.java`, `AuthManager.java`, `HeroCommands.java`
  (`§6§l✦ TIÊU ĐỀ ✦`, `§e1. §f...`, `§a§l✔ ...`), `world\phongauth.json`.
- **Sự cố**: bot test đã ghi 1 record (xp=0) vào bridge store bản chính → **đã dọn**,
  store về **22 hồ sơ**, diff=0 so với trước khi test.
- Backup: `BACKUPS\P23_4G_VIET_MSG_20261224-135818\PRE\`.
- Báo cáo: `13_REPORTS\P23_4G_VIET_MSG_20261224_143152.md`
- Trạng thái: `java=0`, port 25565/25577 trống, store 22 hồ sơ.

## P23.4-F — 2026-12-24 12:59–13:21 — Placeholder `tntd` + siết chống bot + thông điệp AuthMe

- **PlaceholderAPI expansion `tntd`** (tự viết, `TntdPlaceholders.java`):
  `%tntd_bac%`, `%tntd_bac_ten%`, `%tntd_xp%`, `%tntd_tuong%`, `%tntd_rong%`.
  Test thật: `papi parse XpBot01 %tntd_bac%|%tntd_bac_ten%|%tntd_xp%|%tntd_rong%`
  → `1|Phàm|15|Phàm (Bậc 1) · 15 XP`. `papi list` có `tntd`.
- **PhongGuard 1.0.0 → 1.1.0** (9.455 B, SHA `BA0F9D7E…56F1C2F`),
  thêm `softdepend: [PlaceholderAPI, TntdRpgBridge]`.
- **Siết chống bot Paper** (`config\paper-global.yml`): `max-joins-per-tick` 5→**2**;
  `packet-limiter.max-packet-rate` 500→**400**.
- **Thông điệp AuthMe tiếng Việt** mang thương hiệu `[TNTD]` và tên lệnh Phong:
  `register_request` → `/phongdangky`, `login_request` → `/phongdangnhap`.
- Bản chính boot `Done (30.592s)`, 24 plugin, expansion `tntd [1.0.0]` đăng ký OK,
  store người chơi `0442A391…` không đổi, `world\region` 0 tệp sửa, `java=0`.
- Backup: `BACKUPS\P23_4F_HARDEN_20261224-130112\PRE\` (7 tệp).
- Báo cáo: `13_REPORTS\P23_4F_HARDEN_AND_PLACEHOLDER_20261224_132048.md`

## P23.4-E — 2026-12-24 12:33–12:53 — Thương hiệu "Phong", việt hóa, PhongGuard

- **18 alias lệnh `/phong…`** (Paper `commands.yml`, cách chính thức):
  `/phongauth`, `/phongdangnhap`, `/phongdangky`, `/phongdangxuat`, `/phongdoimatkhau`,
  `/phongtuvi`, `/phongtuong`, `/phongchieu`, `/phonghoso`, `/phongtntd`, `/phongbaove`,
  `/phongtien`, `/phongnap`, `/phongdichuyen`, `/phonghub`, `/phongnhiemvu`,
  `/phongbangxephang`, `/phongcay`. Đã test `/phongtuvi top` → PASS.
- **PhongGuard 1.0.0** (plugin TỰ VIẾT mới, Java 25, 261 dòng):
  chống bot join 5/phút/IP, chặn tên bot, chống spam chat (800ms/20 tin/phút + trùng câu +
  lặp ký tự + CAPS), chống spam lệnh (500ms/30/phút), chống flood di chuyển (150 gói/giây).
  JAR 6.985 B, SHA `3B6CD20F4ECC8A6B33EA49024954ACA24000CDD4F770DC39B0324E14C8B3420D`.
- **Việt hóa**: Quests `vi-VN`, AuraSkills `vi`, AuthMe `vn` (đều dùng bản dịch CÓ SẴN).
- **CHẶN (có bằng chứng)**: đổi tên AuthMe→PhongAuth (GPL-3.0); cải tạo 21 plugin bên thứ ba
  (chỉ có JAR); MythicMobs tiếng Việt (JAR chỉ có en-us); GrimAC→Vulcan (Vulcan trả phí);
  thêm 30 plugin (chỉ có ~3–5 miễn phí hợp pháp cho 1.21.11: AntiXrayOP MIT, carrageis-antixray GPL).
- Bản chính: **24 plugin**, boot `Done (27.011s)`, store `0442A391…` không đổi, region 0 sửa.
- **Sự cố lặp**: server tự khởi động lại sau `stop` (nghi `spigot.yml restart-on-crash: true`).
- Backup: `BACKUPS\P23_4E_PHONG_REBRAND_20261224-123356\PRE\` (7 tệp).
- Báo cáo: `13_REPORTS\P23_4E_PHONG_REBRAND_ANTIBOT_20261224_125317.md`

## P23.4-D — 2026-12-24 11:22–12:07 — Cải tạo plugin tự viết (fix + việt hóa + build + test)

- **TntdRpgBridge 1.2.0 → 1.3.0** (19.652 B, SHA `77EE9B7D…53BAE`)
- **PhongCore 1.0.0 → 1.2.0** (15.640 B, SHA `7A6E4F45…6EFE2`)
- Build bằng Java 25.0.4 (`SCRIPTS\p23_4d_build_bridge.ps1`, `p23_4d_build_phongcore.ps1`)
- **Sửa lỗi `isInSafeZone()`**: `WorldGuardPlugin.getPlatform()` không tồn tại → dùng
  `WorldGuard.getInstance().getPlatform()`. Kiểm chứng: T08 (trong vùng) **hết** cộng XP,
  T07 (ngoài vùng) vẫn `✦ Tu vi: 13 / 100 · kill HUSK +3`.
- **Sửa lỗi scoreboard PhongCore**: `setLine()` bỏ qua tham số text → chỉ hiện
  `line-8..line-1`; nay dùng `Score.customName(Component)` → hiện `Canh gioi: Phàm (Bậc 1) 13 XP`.
- **Nối PhongCore ↔ bridge** qua reflection (`profile()/rankLevel()/rankName()`),
  bỏ chuỗi ghi cứng "Canh gioi: chua mo".
- **Thêm `softdepend`** cho 2 plugin tự viết.
- **Bật tiếng Việt có sẵn**: Quests `en-US → vi-VN` (log `Loaded language vi-VN`),
  AuraSkills `en → vi`.
- **21 plugin bên thứ ba KHÔNG sửa** (không có source; D12).
- Boot bản chính: `Done (115.087s)` rồi `Done (92.341s)`, 23 plugin; `/tuvi top` còn nguyên.
- Store người chơi `0442A391…` **không đổi**; `world\region` 0 tệp sửa.
- Backup: `BACKUPS\P23_4D_PLUGIN_MODERNIZE_20261224-112326\` + `MANIFEST_PRE.csv`
  (sha `8196E899…960F7E`).
- **Sự cố chưa xác định**: server tự khởi động lại sau `stop` (nghi `spigot.yml`
  `restart-on-crash: true`) — đã dừng sạch, ghi NOT RESOLVED.
- Báo cáo: `13_REPORTS\P23_4D_PLUGIN_MODERNIZE_20261224_120710.md`

## P23.4-C — 2026-12-24 — Gameplay Design Lab (thư viện ý tưởng + VFX + chất lượng)

- **1.000 ý tưởng** (10 nhóm × 10 chủ đề × 10), ID `IDEA-0001..1000`, có tầng cha/con,
  nguồn ghi rõ "đề xuất mới", không trùng tên trong nhóm.
- **300.000 câu hỏi**: 3 bộ Q (khảo sát) / D (định hướng) / E (đánh giá) × 100.000 câu,
  10 góc nhìn × 10 câu mỗi ý tưởng, tham số hóa theo từng ý tưởng, `answer = UNKNOWN`.
- **100 kế hoạch** + **100 phương pháp triển khai** (chấm điểm 6 tiêu chí, trọng số công bố,
  ghi rõ là ước lượng).
- **Ma trận 100 nhóm kiểm tra / 1.000 trường hợp** (T001–T100): PASS 48, N/A 3, NOT TESTED 49.
- **40 hồ sơ VFX** sinh từ `SERVER_PAPER/plugins/MythicMobs/skills/tntd_skills.yml` thật
  (10 tướng × 4 chiêu), mỗi hồ sơ có lớp báo hiệu/chính/kết thúc/dư âm + ngân sách.
- **9 ứng viên plugin** khảo sát trên Hangar/Modrinth; 3 loại vì All-Rights-Reserved
  (Questborn, Orbit Quests, +1); Quests 5.3.2 (đang cài) giữ nguyên.
- **Kiểm tra dữ liệu: 31/31 PASS** (`validate_library.py`).
- **Chưa triển khai lô nào**, **không sửa server chính** (SHA store/level.dat không đổi).
- Backup trước khi sửa tài liệu: `BACKUPS\P23_4C_DESIGN_LAB_20261224-082112\PRE\` + manifest.
- Thư viện: `STAGING\P23_4C_DESIGN_LAB_20261224_074914\` (`INDEX_LIBRARY.md`).


## P23.3-A / P23.4-A / P23.4-B — 2026-12-24 — Khảo sát dữ liệu + kiểm chứng XP + nguồn bản đồ + ma trận plugin

- **Kiểm kê dữ liệu người chơi (READ-ONLY)**: `SCRIPTS\p23_3a_inventory.py` → 23 UUID (từ
  usercache + tên tệp + bridge + tntd_data + AuthMe), 812 tệp, 208 tệp chứa UUID.
  Bảng nguồn 20 dòng + danh sách "chưa rõ" (di sản mod-era `8e1e5cb2…` xp=112005646).
- **Reset dữ liệu người chơi: CHƯA THỰC HIỆN — BLOCKED** (không có xác nhận phạm vi).
  Đã lập phương án theo nhóm A–J và thiết kế backup/rollback.
- **XP runtime: TESTED trên bản sao port 25577** (mở bằng cửa sổ terminal hiển thị trực tiếp):
  - nhánh giết quái **PASS**: `✦ Tu vi: 14 / 100 · kill HUSK +3` (store 10→14)
  - nhánh vận động **PASS**: +1 khi bot di chuyển (25→26)
  - **giết trong vùng an toàn vẫn +3 → FAIL**, do `isInSafeZone()` gọi reflection
    `WorldGuardPlugin.getPlatform()` (không tồn tại ở WG 7.0.17) → luôn `false`.
- **Difficulty bản chính = PEACEFUL** (`world\level.dat` Difficulty=0) dù `server.properties`
  ghi `normal` → giải thích `minecraft:killed`=0 của mọi người chơi. KHÔNG tự sửa.
- **Đính chính**: `RANK_XP` và `RANK_NAMES` trong JAR đều **9 phần tử** (không phải 8 ngưỡng).
- **P23.4-A**: khảo sát nguồn bản đồ; PlanetMinecraft/CurseForge/MinecraftMaps **403**;
  Modrinth + GitHub truy cập được → tải **MoreChineseStructures** (MIT, silicon23, 1.888.239 B,
  SHA-256 `C994A6B4…`) vào `STAGING\P23_4A_WORLD_SOURCES_20261224`. Chưa nhập world chính, 0 warp.
- **P23.4-B**: ma trận plugin (từ plugin.yml trong JAR) + kiểm kê lệnh; kiểm thử `/tntd status`,
  `/tuvi top`; chưa sửa plugin nào.
- **KHÔNG thay đổi**: `world\region`, `level.dat`, bridge store, jar, cấu hình bản chính
  (đã đối chiếu SHA-256 trước/sau).
- Báo cáo: `13_REPORTS\P23_3A_PLAYER_DATA_RESET_XP_VALIDATION_REPORT_20261224_072933.md`,
  `13_REPORTS\P23_4A_WORLD_IMPORT_WARP_REPORT_20261224_073419.md`,
  `13_REPORTS\P23_4B_GAMEPLAY_INTEGRATION_REPORT_20261224_073631.md`.


## P23.3b — 2026-12-23 — Move workspace ra Desktop + dọn tệp thừa
- **Đường dẫn mới**: `C:\Users\ASUS\Desktop\TNTD_WORKSPACE` (Desktop LOCAL, không sync OneDrive;
  chủ server chọn vì Desktop mặc định đang redirect sang OneDrive 1,51 GB).
- Move 64.301 tệp / 5.529.269.346 B — đối chiếu khớp tuyệt đối trước/sau.
- Shortcut `C:\Users\ASUS\OneDrive\Máy tính\TNTD_WORKSPACE.lnk` để vẫn thấy trên màn hình chính.
- Dọn 9.122 tệp / 824,23 MB artifact tái tạo được (gradle build/cache/dists, `.paper-remapped`,
  `__pycache__`) — có MANIFEST SHA-256; `.paper-remapped` tự sinh lại 19 tệp sau boot.
- Chuyển 220 log rời của project mod → `LOGS\legacy_mod_root_logs` (không xóa).
- Sửa đường dẫn cũ hard-code trong 7 script đang sống + 2 script P23.3
  (13 tài liệu lịch sử + 78 log **không** sửa — giữ audit trail).
- `SCRIPTS\paper_console.ps1`: Java 21 → **Java 25**; xả BOM UTF-8 trước lệnh console đầu tiên
  (trước đó `tuvi top` thành `\uFEFFtuvi top` → "Unknown or incomplete command").
- Kiểm chứng: boot 4 lần `Done (25.376s)` exit 0; 23 plugin; TntdRpgBridge 1.2.0; `/tuvi top` PASS.
- **Phát hiện**: `A_PhongVN` primary group = `default` (KHÔNG phải owner; owner = `truong12345`);
  AuthMe chặn A_PhongVN "Wrong password!" 4 lần. Không tự sửa — chờ chủ server.
- **XP runtime**: XP>0 thật (A_PhongVN 9, hehehe 8, zuong13 3, Phonghehe1234 2, Hirokata_ 1)
  nhưng `stats.minecraft:killed`=0 → **PARTIAL**, chưa chứng minh nhánh giết quái.
- Báo cáo: `13_REPORTS\P23_3B_WORKSPACE_MOVE_AND_CLEANUP_20261223.md`;
  bàn giao: `00_PROJECT_CONTROL\P23_3B_HANDOVER_STATUS.md`.

## P23.2 — 2026-12-23 — XpEngine + bridge 1.2.0
- `XpEngine.java`: nguồn XP thật (quái +3, thú +1, boss +100, vận động +1/30s), trần theo phút/giờ,
  loại trừ WorldGuard `tntd_spawn`.
- TntdRpgBridge 1.2.0: `addXp()` là lối vào duy nhất, `/tuvi top`, `isInSafeZone()` (reflection).
- GriefPrevention `LoginCooldownSeconds: 60 → 3`.
- Dọn `TntdRpgBridge-1.0.0/1.1.0` ra `BACKUPS\RETIRED_PLUGINS`.
- Boot: `Done (84.393s)`, 0 ERROR (run12).

## P23.0 — 2026-12-23 — Documentation Governance
- Dọn `DOCUMENTATION\` thành cây 00–14 + 90_ARCHIVE (60 thư mục).
- Di chuyển 76 file, SHA-256 verify 76/76, 0 missing, 0 hash changed, root 0 file.
- Tạo `README.md`, `FILE_CATALOG.csv`, master docs (STATUS, ROADMAP, DECISION, PRIORITIES, CHARTER, ARCHITECTURE, OWNER_GUIDE), 3 template.
- Tạo P23_BASELINE_AUDIT + P23_DOC_REORG_REPORT.
- Không thay đổi server/plugin/world.

## P22 — 2026-12-23 — PAPER RPG FULL PASS
- Audit baseline (`P21_BASELINE_AUDIT.md`): 22 plugin (không phải 20), BetterModel đã enable, **Java 25.0.4**.
- PhongCore 1.0.0 (self, A_PhongVN) — message/scoreboard/tab/action registry.
- TntdRpgBridge 1.1.0 — thêm `HeroSkills`, `SkillCast`, `/chieu [1-4]`.
- 40 skill MythicMobs (10 tướng × 4), không BlockDisplay.
- LuckPerms 6 nhóm; WorldGuard `tntd_spawn`; BlueMap port 8100; chat/MOTD thương hiệu.
- Ghim JDK-25 trong `start.bat`; `enable-rcon=false`; `spawn-protection=16`.
- Verify: `run9.log` → `Done (83.225s)`, 0 ERROR, 43 skill.

## P21b — 2026-12-23 — BetterModel + MythicMobs VFX
- BetterModel 3.9.0-SNAPSHOT-564 (Hangar) — ItemDisplay, KHÔNG BlockDisplay.
- MythicMobs skill VFX cơ bản (TNTD_Cast/Impact/Fan).

## P21 — 2026-12-23 — Paper server 1.21.11 + 20 plugin + TntdRpgBridge 1.0.0
- Tạo `SERVER_PAPER\`, Paper 1.21.11 b133, 20 plugin, plugin tự viết đầu tiên.
- LAN broadcast (LANBroadcaster 2.4.0).

## P12–P20 — 2026-12-22/23 — Mod Fabric (giai đoạn trước)
- VFX, GUI Vanilla, NPC, mannequin, pager, đánh giá ý tưởng. Xem `01_AUDIT_REPORTS\PHASE_REPORTS\P20\`.