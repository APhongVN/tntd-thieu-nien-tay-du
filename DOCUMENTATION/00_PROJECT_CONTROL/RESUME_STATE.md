# RESUME_STATE — điểm tiếp tục (cập nhật P23.4-I, 2026-12-24 15:53)

## P23.4-I — BỎ CHỮ "PHONG" KHỎI TÊN LỆNH (MỚI)
- `commands.yml`: **bỏ 18 alias `/phong…`** → lệnh về tên gốc (`/login`, `/register`, `/tuvi`…).
- Message AuthMe: `/login`, `/register` đúng nguyên văn PhongAuth mod; tiền tố `[PhongAuth]`.
- `/phongguard` → **`/tntdguard`** (PhongGuard 1.1.0, SHA `EEED8B7E…335503`).
- **0 lệnh còn chứa "phong"** (đã kiểm commands.yml + allowCommands + plugin.yml).
- Test thật (bản sao + bản chính): `/register` → `✔ Đăng ký tài khoản thành công!`;
  `/tntdguard status` OK; `/phongguard` = Unknown command.
- Đã dọn record bot XpBot07 → store **22 hồ sơ**, diff=0.
- Backup: `BACKUPS\P23_4I_REMOVE_PHONG_CMD_20261224-153257\PRE\`.
- Báo cáo: `13_REPORTS\P23_4I_REMOVE_PHONG_FROM_COMMANDS_20261224_155348.md`.
- Trạng thái: `java=0`, port 25565/25577 trống.



## P23.4-H — LOGIN/REGISTER STYLE PHONGAUTH (MỚI)
- Đã tìm source PhongAuth thật trong ARCHIVE: `MessageUtil.java` + `AuthCommands.java`
  → chép nguyên văn: `§7[§bPhong§eAuth§7] §fVui lòng gõ §e/login <mật khẩu> §fđể đăng nhập!`,
  `§a✔ Đăng nhập thành công!`, `§c✕ Sai mật khẩu xác thực!`, `§8❖ Người tạo mod: A_PhongVN`.
- **Đã áp 22 message** vào `AuthMe\messages\messages_vn.yml` + viết lại `welcome.txt`.
  Test thật (bản sao, bot): `[PhongAuth] Vui lòng gõ /phongdangnhap <mật khẩu> để đăng nhập!`
  → `✔ Đăng nhập thành công!` → `❖ Người tạo mod: A_PhongVN`.
- **Đã sửa lỗi**: AuthMe chặn alias `/phongdangky` trước khi đăng nhập → thêm 5 alias vào
  `settings.restrictions.allowCommands` (chưa test lại — chờ khởi động lại bản sao).
- Backup: `BACKUPS\P23_4H_PHONGAUTH_STYLE_20261224-144323\PRE\`.
- Báo cáo: `13_REPORTS\P23_4H_PHONGAUTH_STYLE_20261224_150000.md`.
- **Lưu ý**: chủ server đang chơi trên bản sao trong lúc làm → KHÔNG dừng server.
  Bản chính chưa mở lại sau khi đổi message.



## P23.4-G — VIỆT HÓA THÔNG ĐIỆP (MỚI)
- **GriefPrevention** `messages.yml`: 232/235 thông điệp tiếng Việt (3 key kỹ thuật giữ nguyên).
  Test thật: `/trapped` → `Bạn xây được ở đây. Tự thoát đi.`
- **AuthMe**: `perPlayerLocale: false` (lý do vẫn ra tiếng Anh trước đó) + message `[TNTD]`
  với `/phongdangky`, `/phongdangnhap`.
- **Đã dọn record bot** trong bridge store bản chính → về **22 hồ sơ**, diff=0.
- Backup: `BACKUPS\P23_4G_VIET_MSG_20261224-135818\PRE\`.
- Báo cáo: `13_REPORTS\P23_4G_VIET_MSG_20261224_143152.md`.
- Trạng thái: `java=0`, port 25565/25577 trống.



## P23.4-F — PLACEHOLDER `tntd` + SIẾT CHỐNG BOT (MỚI)
- **PlaceholderAPI expansion `tntd`** — `%tntd_bac%`, `%tntd_bac_ten%`, `%tntd_xp%`,
  `%tntd_tuong%`, `%tntd_rong%`. Test thật: `1|Phàm|15|Phàm (Bậc 1) · 15 XP`.
- **PhongGuard 1.1.0** (9.455 B, SHA `BA0F9D7E…56F1C2F`).
- **Siết chống bot**: `max-joins-per-tick` 5→2, `max-packet-rate` 500→400.
- **AuthMe thông điệp VN** đã mang `[TNTD]` + `/phongdangky`, `/phongdangnhap`.
- Bản chính boot `Done (30.592s)`, 24 plugin, `java=0`, store `0442A391…` không đổi.
- Backup: `BACKUPS\P23_4F_HARDEN_20261224-130112\PRE\` (7 tệp).
- Báo cáo: `13_REPORTS\P23_4F_HARDEN_AND_PLACEHOLDER_20261224_132048.md`.



## P23.4-E — THƯƠNG HIỆU PHONG + VIỆT HÓA + PHONGGUARD (MỚI)
- ✅ **18 alias `/phong…`** trong `commands.yml` (test `/phongtuvi top` PASS).
- ✅ **PhongGuard 1.0.0** — plugin tự viết mới (chống bot/spam/anti-crash);
  `plugins\PhongGuard-1.0.0.jar` 6.985 B SHA `3B6CD20F…3420D`; `/phongguard status` chạy được.
- ✅ Việt hóa: Quests `vi-VN`, AuraSkills `vi`, AuthMe `vn`.
- ❌ KHÔNG THỂ: AuthMe→PhongAuth (GPL-3.0), cải tạo 21 plugin bên thứ ba (chỉ JAR),
  MythicMobs tiếng Việt (chỉ en-us), GrimAC→Vulcan (trả phí), thêm 30 plugin (chỉ ~3–5 hợp pháp).
- Bản chính: **24 plugin**, boot `Done (27.011s)`, store `0442A391…` không đổi.
- Backup: `BACKUPS\P23_4E_PHONG_REBRAND_20261224-123356\PRE\` (7 tệp).
- Báo cáo: `13_REPORTS\P23_4E_PHONG_REBRAND_ANTIBOT_20261224_125317.md`.
- **Còn mở**: server tự khởi động lại sau `stop` (nghi `spigot.yml restart-on-crash: true`).



## P23.4-D — ĐÃ CẢI TẠO PLUGIN TỰ VIẾT

- Plugin bản chính: **`TntdRpgBridge-1.3.0.jar`** (19.652 B, sha `77EE9B7D…53BAE`)
  + **`PhongCore-1.2.0.jar`** (15.640 B, sha `7A6E4F45…6EFE2`).
- Đã sửa: `isInSafeZone()` (WorldGuard 7), `PhongCore.setLine()` (scoreboard),
  nối PhongCore↔bridge, thêm `softdepend`, bật tiếng Việt Quests + AuraSkills.
- Test bản sao PASS: T08 trong vùng **không** còn cộng XP; T07 ngoài vùng vẫn +3;
  scoreboard hiện `Canh gioi: Phàm (Bậc 1) 13 XP`.
- **21 plugin bên thứ ba KHÔNG sửa** (không có source).
- Backup: `BACKUPS\P23_4D_PLUGIN_MODERNIZE_20261224-112326\` (+ `MANIFEST_PRE.csv`).
- Báo cáo: `13_REPORTS\P23_4D_PLUGIN_MODERNIZE_20261224_120710.md`.
- Trạng thái: `java=0`, port 25565 trống, store `0442A391…` không đổi.
- **Còn mở**: server tự khởi động lại sau `stop` (nghi `spigot.yml restart-on-crash: true`).



## TRẠNG THÁI MỚI (2026-12-24)

- **Server chính: TẮT** (không java.exe; port 25565 trống). **Bản sao thử nghiệm cũng TẮT**
  (đã `stop` sạch 07:24:59, `All dimensions are saved`).
- **XP runtime đã TESTED** trên bản sao port 25577:
  - giết quái: `✦ Tu vi: 14 / 100 · kill HUSK +3` (store 10→14) — PASS
  - vận động: +1 khi di chuyển (25→26) — PASS
  - giết trong vùng an toàn: vẫn +3 — **FAIL do lỗi `isInSafeZone()`**
- **Difficulty world chính = PEACEFUL** (`world\level.dat` Difficulty=0) dù server.properties=normal.
- **Reset dữ liệu người chơi: CHƯA THỰC HIỆN** (BLOCKED, chờ chủ server xác nhận phạm vi).
- **P23.4-A**: đã tải 1 datapack MIT (`MoreChineseStructures`) vào STAGING; chưa nhập world.
- **P23.4-B**: ma trận plugin + lệnh đã lập; chưa sửa plugin.

Ba báo cáo mới:
- `13_REPORTS\P23_3A_PLAYER_DATA_RESET_XP_VALIDATION_REPORT_20261224_072933.md`
- `13_REPORTS\P23_4A_WORLD_IMPORT_WARP_REPORT_20261224_073419.md`
- `13_REPORTS\P23_4B_GAMEPLAY_INTEGRATION_REPORT_20261224_073631.md`

Bản sao dùng để test: `STAGING\P23_3A_TESTCOPY_20261224\SERVER_PAPER_TEST` (port 25577)
+ client thử `STAGING\P23_3A_TESTCLIENT_20261224` (mineflayer).

## P23.4-C DESIGN LAB — đã xong khối lượng nghiên cứu (2026-12-24)

- Thư viện: `STAGING\P23_4C_DESIGN_LAB_20261224_074914\`
  - `lib\ideas.jsonl` — **1.000** ý tưởng (10 nhóm × 10 chủ đề × 10)
  - `lib\questions_Q|D|E.jsonl` — **100.000 câu mỗi bộ** (300.000 tổng, answer=UNKNOWN)
  - `lib\plans.jsonl` — **100** kế hoạch; `lib\methods_scored.jsonl` — **100** phương pháp (có điểm)
  - `lib\tests.jsonl` — **100 nhóm / 1.000 trường hợp** (PASS 48 / N/A 3 / NOT TESTED 49)
  - `lib\vfx_catalog.md` — **40** hồ sơ VFX từ `tntd_skills.yml` thật
  - `INDEX_LIBRARY.md` — chỉ mục đọc nhanh; `lib\artifacts.json` — byte + SHA-256
- Kiểm tra: `python validate_library.py` → **31/31 PASS**
- **Chưa triển khai lô nào** (mọi thứ PROPOSED). **Không động server chính.**
- Backup: `BACKUPS\P23_4C_DESIGN_LAB_20261224-082112\PRE\` + `MANIFEST_PRE.csv`

### Việc tiếp theo (chờ chủ server)
1. Chọn 1 lô trong 100 kế hoạch để triển khai trên bản sao.
2. Duyệt/no duyệt 4 việc đang mở (reset, difficulty, isInSafeZone, datapack MIT).

## Việc chờ chủ server quyết định
1. Phạm vi reset (nhóm A–J trong báo cáo P23.3-A §8.1).
2. Có đặt `/difficulty normal` cho bản chính không.
3. Có duyệt sửa lỗi `isInSafeZone()` (build 1.2.1) không.
4. Có duyệt dùng datapack MIT `MoreChineseStructures` + bố cục 5 vùng không.


## ĐƯỜNG DẪN (đã đổi ở P23.3b)
```
TNTD_WORKSPACE = C:\Users\ASUS\Desktop\TNTD_WORKSPACE
SERVER_PAPER   = C:\Users\ASUS\Desktop\TNTD_WORKSPACE\SERVER_PAPER
```
Shortcut trên Desktop hiển thị: `C:\Users\ASUS\OneDrive\Máy tính\TNTD_WORKSPACE.lnk`.

## Trạng thái hiện tại
- Server Paper 1.21.11 b133 chạy Java 25.0.4. **Đang TẮT** lúc 23:55 (chủ server tự bật/tắt).
- Port 25565 (game), 8100 (BlueMap) khi chạy. RCON: TẮT (`enable-rcon=false`).
- `online-mode=false` → chỉ LAN. Whitelist off. spawn-protection=16.
- TntdRpgBridge **1.2.0** (có XpEngine). 23 plugin load.
- GriefPrevention `LoginCooldownSeconds: 3`.
- Workspace sau dọn: 55.236 tệp / 4.524,54 MB (đã xóa 824,23 MB artifact tái tạo được).

## Việc đang làm / dang dở
- **P23.3b** (xong): move ra Desktop + dọn + sửa đường dẫn + `paper_console.ps1` Java 25/xả BOM.
- **P23.3 chính (reset dữ liệu người chơi)**: đã khảo sát, **CHƯA xóa gì**. Chờ chủ server.
- **XP runtime**: XP>0 thật đã có (A_PhongVN 9 / hehehe 8 / zuong13 3 / Phonghehe1234 2 /
  Hirokata_ 1) nhưng `stats.minecraft:killed`=0 → **chưa chứng minh nhánh giết quái**.

## Blocker chờ owner
1. `A_PhongVN` primary group = `default` (**KHÔNG phải owner**). Owner = `truong12345`.
   Cần: `lp user A_PhongVN parent add owner` nếu chủ server muốn.
2. `A_PhongVN` bị AuthMe "Wrong password!" 4 lần lúc 21:13–21:35 → cần khôi phục mật khẩu.
3. Có mở Internet không? → `online-mode=true` HOẶC offline+whitelist+`prevent-proxy-connections=true`.
4. Ổ C giảm ~12 GB bất thường (30,94 → 18,66 GB) lúc 23:55 — không do move/dọn.

## Backup gần nhất
- `BACKUPS\P23_3B_WORKSPACE_MOVE_20261223\PRE` (7 script gốc trước khi sửa đường dẫn)
- `BACKUPS\P23_3B_WORKSPACE_MOVE_20261223\CLEANUP` (manifest SHA-256 9.122 tệp đã xóa + summary)
- `BACKUPS\P23_2_XP_ENGINE_20261223\PRE`, `BACKUPS\P23_DOC_GOVERNANCE_20261223\PRE` (cũ, còn nguyên)

## Cách tiếp tục
1. Đọc `00_PROJECT_CONTROL\MASTER_PROJECT_STATUS.md` + `CURRENT_PRIORITIES.md`
   + `P23_3B_HANDOVER_STATUS.md` + `13_REPORTS\P23_3B_WORKSPACE_MOVE_AND_CLEANUP_20261223.md`.
2. Chờ chủ server quyết định: reset dữ liệu người chơi (P23.3) / cấp owner / khôi phục AuthMe.
3. Boot kiểm chứng: `powershell -File C:\Users\ASUS\Desktop\TNTD_WORKSPACE\SCRIPTS\paper_console.ps1 -Commands @('tuvi top') -Tag check`

## Lệnh build bridge (nhắc lại)
```
javac @SERVER_PAPER\build\javac_v120.txt  (JDK 25, classpath từ libraries + javac_args)
jar cf TntdRpgBridge-1.2.0.jar -C build\jar_v120 .   (gồm plugin.yml)
```

