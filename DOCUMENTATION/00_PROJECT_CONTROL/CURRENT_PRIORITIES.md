# CURRENT_PRIORITIES
Cập nhật: P23.3b + P23.3-A + P23.4-A + P23.4-B + P23.4-C + P23.4-D + P23.4-E + P23.4-F + P23.4-G + P23.4-H + P23.4-I (2026-12-24)

## MỚI NHẤT — P23.4-I: BỎ CHỮ "PHONG" KHỎI TÊN LỆNH (15:53)
- **Bỏ 18 alias `/phong…`** trong `commands.yml` → lệnh về tên gốc (`/login`, `/register`, `/tuvi`…).
- **Message AuthMe** copy y hệt PhongAuth mod với `/login`, `/register`;
  tiền tố `[PhongAuth]` + `❖ Người tạo mod: A_PhongVN` vẫn giữ (thương hiệu ở MESSAGE).
- **`/phongguard` → `/tntdguard`** (PhongGuard 1.1.0, SHA `EEED8B7E…335503`).
- **0 lệnh còn chứa "phong"** — đã kiểm cả `commands.yml`, `allowCommands`, `plugin.yml`.
- Test thật bản sao + bản chính: `/register` → `✔ Đăng ký tài khoản thành công!`;
  `/tntdguard status` chạy; `/phongguard` = Unknown command.
- Đã dọn record bot `XpBot07` trong store bản chính → 22 hồ sơ, diff=0.
- Backup: `BACKUPS\P23_4I_REMOVE_PHONG_CMD_20261224-153257\PRE\`; báo cáo
  `13_REPORTS\P23_4I_REMOVE_PHONG_FROM_COMMANDS_20261224_155348.md`.

## MỚI NHẤT — P23.4-H: STYLE PHONGAUTH CHO LOGIN/REGISTER (15:00)
- Tìm được **source PhongAuth thật** trong ARCHIVE (`MessageUtil.java`, `AuthCommands.java`)
  → chép **nguyên văn** câu chữ: `§7[§bPhong§eAuth§7] §fVui lòng gõ §e/login <mật khẩu> §fđể đăng nhập!`,
  `§a✔ Đăng nhập thành công!`, `§c✕ Sai mật khẩu xác thực!`, `§8❖ Người tạo mod: A_PhongVN`.
- **Đã áp 22 message** vào AuthMe `messages_vn.yml` + viết lại `welcome.txt`.
  Test thật: `[PhongAuth] Vui lòng gõ /phongdangnhap <mật khẩu> để đăng nhập!` →
  `✔ Đăng nhập thành công!` → `❖ Người tạo mod: A_PhongVN`.
- **Đã sửa lỗi**: AuthMe chặn alias `/phongdangky` trước khi đăng nhập (thiếu trong
  `allowCommands`) → đã thêm 5 alias `/phong…` vào config.
- **Chưa test lại** (chủ server đang chơi trên bản sao, không được dừng) — cần khởi động lại
  bản sao để xác nhận `allowCommands`, và mở bản chính để nạp message mới.
- Backup: `BACKUPS\P23_4H_PHONGAUTH_STYLE_20261224-144323\PRE\`; báo cáo
  `13_REPORTS\P23_4H_PHONGAUTH_STYLE_20261224_150000.md`.

## MỚI NHẤT — P23.4-G (14:31)
- **GriefPrevention**: **232/235** thông điệp đã dịch tiếng Việt có dấu (3 key kỹ thuật giữ nguyên);
  test thật `/trapped`, `/basicclaims`, `/abandonclaim` → hiển thị tiếng Việt.
- **AuthMe**: sửa `perPlayerLocale: true → false` (lý do trước đó config VN mà vẫn ra tiếng Anh);
  message có `[TNTD]` + `/phongdangky`, `/phongdangnhap`.
- Đọc style thật từ mod (`AuthBootstrap`, `AuthManager`, `HeroCommands`, `phongauth.json`).
- **Sự cố đã xử lý**: bot test ghi 1 record vào store bản chính → đã dọn, về **22 hồ sơ**, diff=0.
- Backup `BACKUPS\P23_4G_VIET_MSG_20261224-135818\PRE\`; báo cáo
  `13_REPORTS\P23_4G_VIET_MSG_20261224_143152.md`.
- Còn chưa dịch: ItemEdit `en.yml` (1.438 dòng), EssentialsX (mặc định JAR), MythicMobs (en-us).

## MỚI NHẤT — P23.4-F (13:21)
- **PlaceholderAPI expansion `tntd`** (MỚI, tự viết): `%tntd_bac%`, `%tntd_bac_ten%`,
  `%tntd_xp%`, `%tntd_tuong%`, `%tntd_rong%` — test thật:
  `papi parse XpBot01` → `1|Phàm|15|Phàm (Bậc 1) · 15 XP`.
- **PhongGuard 1.1.0** (9.455 B, SHA `BA0F9D7E…56F1C2F`), thêm `softdepend: [PlaceholderAPI, TntdRpgBridge]`.
- **Siết chống bot Paper**: `max-joins-per-tick` 5→2; `max-packet-rate` 500→400.
- **Thông điệp AuthMe tiếng Việt** đã mang thương hiệu `[TNTD]` + tên lệnh Phong
  (`/phongdangky`, `/phongdangnhap`).
- Bản chính boot `Done (30.592s)`, 24 plugin, store `0442A391…` không đổi, `java=0`.
- Backup: `BACKUPS\P23_4F_HARDEN_20261224-130112\PRE\`; báo cáo
  `13_REPORTS\P23_4F_HARDEN_AND_PLACEHOLDER_20261224_132048.md`.
- **Vẫn CHẶN**: đổi tên plugin AuthMe (GPL-3.0), cải tạo 21 plugin bên thứ ba (chỉ JAR),
  Vulcan (trả phí), 30 plugin (không đủ nguồn hợp pháp).
- **Chờ duyệt**: `lightning-grim` thay Vulcan? `AntiXrayOP` + `carrageis-antixray`?
  tắt `spigot.yml restart-on-crash`?

## MỚI NHẤT — P23.4-E: THƯƠNG HIỆU PHONG + VIỆT HÓA + PHONGGUARD (12:53)
- ✅ **18 alias lệnh `/phong…`** trong `commands.yml` (test `/phongtuvi top` PASS).
- ✅ **PhongGuard 1.0.0** — plugin TỰ VIẾT mới: chống bot join (5/phút/IP), chặn tên bot,
  chống spam chat (800ms/20 tin/phút, trùng câu, lặp ký tự, CAPS), chống spam lệnh
  (500ms/30/phút), chống flood di chuyển (150 gói/giây). `/phongguard status` chạy được.
  JAR: `plugins\PhongGuard-1.0.0.jar` 6.985 B SHA `3B6CD20F…3420D`.
- ✅ Việt hóa: Quests `vi-VN`, AuraSkills `vi`, AuthMe `vn` (dùng bản có sẵn trong JAR).
- ❌ **KHÔNG THỂ**: đổi tên plugin AuthMe → PhongAuth (GPL-3.0, phải sửa JAR người khác);
  cải tạo 21 plugin bên thứ ba (chỉ có JAR); MythicMobs tiếng Việt (chỉ có en-us).
- ❌ **KHÔNG THỂ**: GrimAC → Vulcan (Vulcan **trả phí**); thêm 30 plugin (chỉ có ~3–5
  miễn phí hợp pháp cho 1.21.11).
- Bản chính: **24 plugin**, boot `Done (27.011s)`, store `0442A391…` không đổi.
- Backup: `BACKUPS\P23_4E_PHONG_REBRAND_20261224-123356\PRE\`; báo cáo
  `13_REPORTS\P23_4E_PHONG_REBRAND_ANTIBOT_20261224_125317.md`.
- **Chờ chủ server quyết**: dùng `lightning-grim` thay Vulcan? chấp nhận plugin
  All-Rights-Reserved? tắt `spigot.yml restart-on-crash`? duyệt AntiXrayOP + carrageis-antixray?

## MỚI NHẤT — P23.4-D: CẢI TẠO PLUGIN TỰ VIẾT (2026-12-24 12:07)
- **TntdRpgBridge 1.2.0 → 1.3.0**, **PhongCore 1.0.0 → 1.2.0** — build Java 25, test bản sao PASS,
  cài bản chính, boot `Done` 23 plugin, `/tuvi top` còn nguyên.
- **Sửa 3 lỗi thật**:
  1. `isInSafeZone()` gọi `WorldGuardPlugin.getPlatform()` (không tồn tại) → luôn false.
     Nay dùng `WorldGuard.getInstance().getPlatform()`. **T08 trong vùng nay chặn đúng**,
     T07 ngoài vùng vẫn `kill HUSK +3`.
  2. `PhongCore.setLine()` bỏ qua tham số text → scoreboard chỉ hiện `line-8…line-1`.
     Nay `Score.customName(text)`.
  3. PhongCore không nối bridge → ghi cứng "Canh gioi: chua mo". Nay đọc thật
     `Canh gioi: Phàm (Bậc 1) 13 XP`.
- **Thêm `softdepend`** cho cả 2 plugin; **bật tiếng Việt** Quests (vi-VN) + AuraSkills (vi).
- **21 plugin bên thứ ba KHÔNG sửa** — không có source (quyết định D12).
- Backup: `BACKUPS\P23_4D_PLUGIN_MODERNIZE_20261224-112326\`; báo cáo
  `13_REPORTS\P23_4D_PLUGIN_MODERNIZE_20261224_120710.md`.
- **Sự cố chưa xác định**: server bản chính tự khởi động lại sau `stop` (nghi
  `spigot.yml` `restart-on-crash: true`) → cần chủ server xem lại cấu hình này.
- Trạng thái cuối: `java=0`, port 25565 trống, store `0442A391…` không đổi.

## MỚI NHẤT — P23.4-C DESIGN LAB (2026-12-24)
- **Thư viện 1.000 ý tưởng** (10 nhóm × 10 chủ đề × 10) + **300.000 câu hỏi** (Q/D/E mỗi bộ
  100.000, 10 góc nhìn × 10 câu/ý tưởng, answer = UNKNOWN) — PASS 31/31 kiểm tra.
- **100 kế hoạch + 100 phương pháp** (có chấm điểm trọng số công bố: gameplay .30, khớp mod .25,
  công sức .15, hiệu năng .15, bảo trì .10, hoàn tác .05).
- **Ma trận 100 nhóm kiểm tra / 1.000 trường hợp**: PASS 48, N/A 3, NOT TESTED 49.
- **40 hồ sơ VFX** sinh từ `tntd_skills.yml` THẬT (không phải mô tả chung).
- **9 ứng viên plugin** khảo sát (Hangar/Modrinth); 3 loại vì All-Rights-Reserved
  (Questborn, Orbit Quests); Quests (đang cài) giữ nguyên.
- **Chưa triển khai lô nào** — tất cả PROPOSED, chờ chủ server duyệt.
- Thư viện: `STAGING\P23_4C_DESIGN_LAB_20261224_074914\` (xem `INDEX_LIBRARY.md`).
- Backup: `BACKUPS\P23_4C_DESIGN_LAB_20261224-082112\PRE\` + `MANIFEST_PRE.csv`.
- Server chính: **không động đến** (SHA store/level.dat không đổi).

## Việc chủ server cần chốt (từ P23.3-A/B/C)
1. Phạm vi reset dữ liệu (nhóm A–J, P23.3-A §8.1).
2. Có đặt `/difficulty normal` cho bản chính (difficulty hiện = PEACEFUL trong level.dat).
3. Có duyệt sửa lỗi `isInSafeZone()` (reflection WorldGuard sai lớp).
4. Có duyệt dùng datapack MIT `MoreChineseStructures` + bố cục 5 vùng.
5. **Chọn 1 lô từ 100 kế hoạch** (gợi ý: PLAN-002 minh bạch trần XP, PLAN-008 hiển thị tu vi,
   PLAN-062 công thức dễ hiểu — chi phí thấp, rủi ro thấp).

## MỚI — P23.3-A / P23.4-A / P23.4-B (2026-12-24)
- **XP runtime: ĐÃ TESTED** trên bản sao (port 25577):
  - giết quái: `✦ Tu vi: 14 / 100 · kill HUSK +3` (store 10→14) — **PASS**
  - vận động: +1 khi di chuyển (`SCENARIO_T09b`) — **PASS**
  - giết TRONG vùng an toàn: **vẫn +3** → phát hiện **lỗi `isInSafeZone()`** (reflection
    `WorldGuardPlugin.getPlatform()` không tồn tại ở WG 7.0.17) — **FAIL**
- **Difficulty bản chính = PEACEFUL** (`world\level.dat`=0) dù `server.properties`=normal
  → nguyên nhân mọi người chơi có `minecraft:killed`=0. Cần chủ server quyết định.
- **Reset dữ liệu người chơi: BLOCKED** — đã lập bảng nguồn + phương án theo nhóm A–J,
  chưa xóa/sửa gì.
- **P23.4-A**: đã tải `MoreChineseStructures` (MIT) vào `STAGING\P23_4A_WORLD_SOURCES_20261224`;
  PlanetMinecraft/CurseForge/MinecraftMaps bị **403**. Chưa nhập world chính, 0 warp.
- **P23.4-B**: ma trận plugin + kiểm kê lệnh (từ plugin.yml trong JAR) — chưa sửa plugin.
- Báo cáo: `13_REPORTS\P23_3A_PLAYER_DATA_RESET_XP_VALIDATION_REPORT_20261224_072933.md`,
  `13_REPORTS\P23_4A_WORLD_IMPORT_WARP_REPORT_20261224_073419.md`,
  `13_REPORTS\P23_4B_GAMEPLAY_INTEGRATION_REPORT_20261224_073631.md`.

## ĐƯỜNG DẪN MỚI (P23.3b)
`C:\Users\ASUS\Desktop\TNTD_WORKSPACE` (Desktop LOCAL, không sync OneDrive).
Shortcut: `C:\Users\ASUS\OneDrive\Máy tính\TNTD_WORKSPACE.lnk`.

## ĐÃ XONG
- **P23.3b** (mới): move workspace ra Desktop local + dọn 9.122 tệp/824,23 MB artifact tái tạo được
  (manifest SHA-256) + sửa đường dẫn cũ trong 7 script + `paper_console.ps1` Java 25 + xả BOM.
  Chi tiết: `13_REPORTS\P23_3B_WORKSPACE_MOVE_AND_CLEANUP_20261223.md`.
- **P23.0** Documentation Governance (76 file, SHA-256 khớp 76/76).
- **P23.1** Baseline audit.
- **P23.2** XpEngine + bridge 1.2.0 + GriefPrevention LoginCooldown 60→3 + dọn plugin retired.

## ĐANG LÀM / ƯU TIÊN TIẾP (P23.3 — reset dữ liệu người chơi)
1. **Reset player data** — ĐÃ KHẢO SÁT, **CHƯA THỰC HIỆN**: 170 tệp chứa UUID người chơi
   (22 hồ sơ bridge JSON, 19 tài khoản AuthMe, 34 playerdata, 20 GriefPrevention PlayerData,
   20 Quests, 20 AuraSkills, 21 Essentials, 21 MythicMobs, 18 advancements/stats,...).
   Cần chủ server xác nhận trước khi xóa.
2. **Chốt quyền OWNER cho A_PhongVN** (hiện `default`) — và khôi phục mật khẩu AuthMe của A_PhongVN.
3. **Đóng dứt điểm XP runtime**: thêm log nguồn XP vào `XpEngine.addXp`, rồi cho 1 người
   giết 1 mob ngoài `tntd_spawn` → đối chiếu log (`stats.minecraft:killed` phải > 0).
4. `/phongadmin` — GUI quản trị phân trang + module manager.
5. Hub/Lobby + NPC `A_PhongVN` (BetterModel) + 5 realm + cổng.
6. Quest cơ bản + Boss đầu (MythicMobs).
7. Resource pack + client test.

## SAU ĐÓ
- P23.5 Items/Economy/Craft/Enchant/Trade/Nickname.
- P23.6 Security: GrimAC hardening, AntiBot, AntiLog, AntiCrash, ClearLag, RTP.
- P23.7 AI: Helper/Admin + Gemini.
- P23.8 Website + Discord + Skin.
- P23.9 QA + Release + bàn giao.

## BLOCKED — chờ chủ server
- `A_PhongVN` chưa có nhóm `owner` (cần `lp user A_PhongVN parent add owner`).
- `A_PhongVN` bị AuthMe "Wrong password!" — cần khôi phục.
- Có mở Internet không? → `online-mode=true` HOẶC offline+whitelist+`prevent-proxy-connections=true`.
- Ổ C giảm ~12 GB bất thường lúc 23:55 — cần xem tiến trình khác.

## Ghi chú vận hành
- Server đang **TẮT** (lúc 23:55). Boot bằng `SERVER_PAPER\start.bat`.
- Kiểm chứng headless: `SCRIPTS\paper_console.ps1` (đã sửa Java 25 + xả BOM).
- RCON TẮT. `online-mode=false` (chỉ LAN).
- Gemini keys: `C:\Users\ASUS\Desktop\TNTD_WORKSPACE\SECRETS\gemini_keys.env` (không in log).
- Backup mới: `BACKUPS\P23_3B_WORKSPACE_MOVE_20261223\PRE` + `...\CLEANUP`.
