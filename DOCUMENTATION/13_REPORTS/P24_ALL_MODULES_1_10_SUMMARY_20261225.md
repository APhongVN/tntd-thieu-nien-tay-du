# P24 — TÓM TẮT TOÀN BỘ MODULE 1–10 (Phong Ecosystem)

Ngày: 2026-12-25 (đêm 24–25/12/2026)
Tác giả: A_PhongVN · Thiếu Niên Tây Du

## 0. Trạng thái chung
- Toàn bộ 10 module đã được xây/nâng cấp, biên dịch, test trên bản sao (port 25577), rồi cài lên bản chính `SERVER_PAPER\plugins\`.
- Bản chính boot sạch với 10 plugin Phong cùng lúc (Paper 1.21.11 build 133, Java 25.0.4).
- Server đang **tắt** (`java=0`) sau khi kiểm thử.
- Bản chính lưu dữ liệu RPG sống sót restart: `phong.db` schema_version 4, 27 hồ sơ RPG, 9 người có XP, tổng XP 41 (khớp `tntd_bridge_players.json`, file cũ không sửa).
- Backup trước mọi thay đổi: `BACKUPS\P24_M1M2_20261225-001756\` (1.281 tệp + `MANIFEST_PRE_SHA256.csv`).

## 1. Danh sách sản phẩm & SHA-256
| Module | Plugin | Phiên bản | Nguồn | JAR & SHA-256 |
|---|---|---|---|---|
| 1 | PhongCore | 2.0.0 | `PROJECTS\PhongCore` | `PhongCore-2.0.0.jar` (90.973 B) `C3052D1630B7A500209020C76037B66246FD53FBE8708A3B4D0AF1777B30472C` |
| 2 | PhongRpg | 2.0.0 | `PROJECTS\PhongRpg` | `PhongRpg-2.0.0.jar` (62.941 B) `4F73556743FBF0B8B8D3327F4B11EE4082E729339AE0D5E507278C9CD7C03276` |
| 3 | PhongSkills | 1.0.0 | `PROJECTS\PhongSkills` | `PhongSkills-1.0.0.jar` (52.945 B, bản vá 25/12) `0030D3F1D4773E175815AA51BCBAF82D761441245ED938DE13258DE8FD5240A6` |
| 4 | PhongEconomy | 1.0.0 | `PROJECTS\PhongEconomy` | `PhongEconomy-1.0.0.jar` (49.209 B) `CAF55D59788CF5F90BED677793D5C2181D85EB1C01B6C48A1942A4F80BDBF72C` |
| 5 | PhongCraft | 1.0.0 | `PROJECTS\PhongCraft` | `PhongCraft-1.0.0.jar` (27.803 B, bản vá 25/12) `BDB1CF1D5CD8197D07A50B887362E27BCFC63D84641D14B03B62E1386BAEEA8E` |
| 6 | PhongBoss | 1.0.0 | `PROJECTS\PhongBoss` | `PhongBoss-1.0.0.jar` (26.983 B) `F3348F92547A5B52C82047180742C073BB9FFDEE40BAD51FAF81240F3D47223A` |
| 7 | PhongWorld | 1.0.0 | `PROJECTS\PhongWorld` | `PhongWorld-1.0.0.jar` (26.476 B, bản vá 25/12) `660F0D4E4898F8ECCA7B33DA5040FBD85E7F141C51420F31EA5B4288642CB801` |
| 8 | PhongGuard | 2.0.0 | `SERVER_PAPER\src\main\java\vn\tntd\guard` | `PhongGuard-2.0.0.jar` (15.504 B, bản vá 25/12) `51E04A8721632FD6BB83B196ED6999FD8E34F8A44A650F4284F6D2B059B001A6` |
| 9 | PhongBot | 1.0.0 | `PROJECTS\PhongBot` | `PhongBot-1.0.0.jar` (29.914 B) `83042B0CF8BA705DA62CED459C2B48276F4E8DBFEBDD3ADCC841B583E26D8FEA` |
| 10 | PhongOps | 1.0.0 | `PROJECTS\PhongOps` | `PhongOps-1.0.0.jar` (17.596 B) `D253810B6406746570AD09F24367AF79DC46E1FFDB04E5AF92173B6906318118` |

Xem `RELEASES\P24_M{1..10}_*\SHA256SUMS.txt` và `RELEASES\P24_M1M2_20261225\SHA256SUMS.txt`.

## 2. Chi tiết từng module (báo cáo riêng)
1. `DOCUMENTATION\13_REPORTS\P24_M1_PHONGCORE_2_0_REPORT_20261225.md`
2. `DOCUMENTATION\13_REPORTS\P24_M2_PHONGRPG_2_0_REPORT_20261225.md`
3. `DOCUMENTATION\13_REPORTS\P24_M3_PHONGSKILLS_1_0_REPORT_20261225.md`
4. `DOCUMENTATION\13_REPORTS\P24_M4_PHONGECONOMY_1_0_REPORT_20261225.md`
5. `DOCUMENTATION\13_REPORTS\P24_M5_PHONGCRAFT_1_0_REPORT_20261225.md`
6. `DOCUMENTATION\13_REPORTS\P24_M6_PHONGBOSS_1_0_REPORT_20261225.md`
7. `DOCUMENTATION\13_REPORTS\P24_M7_PHONGWORLD_1_0_REPORT_20261225.md`
8. `DOCUMENTATION\13_REPORTS\P24_M8_PHONGGUARD_2_0_REPORT_20261225.md`
9. `DOCUMENTATION\13_REPORTS\P24_M9_PHONGBOT_1_0_REPORT_20261225.md`
10. `DOCUMENTATION\13_REPORTS\P24_M10_PHONGOPS_1_0_REPORT_20261225.md`

## 3. Tổng hợp kiểm thử (chỉ ghi việc đã chạy thật)
**PASS (đã chạy và có log):**
- Unit test Gradle: PhongCore/TextStyle 6 + VersionParse 1; PhongRpg 9; PhongSkills 7; PhongEconomy 5; PhongCraft 5; PhongBoss 5; PhongWorld 4; PhongBot 5; PhongOps 3 → tất cả BUILD SUCCESSFUL.
- Boot bản sao + bản chính với đủ 10 plugin Phong cùng 24–26 JAR, không lỗi plugin Phong (log `p24_main_m10_final_20261225-043757.log`).
- Migration thật trên bản chính: 27 hồ sơ / 9 có XP / 41 XP → imported 27 / totalXpAfter 41; file JSON cũ nguyên vẹn.
- `/menu` bot test: GUI 27 ô, không lấy/nhân đôi item, `/hoso` đúng.
- PhongRpg: GUI chọn tướng, đột phá thất bại (mất 216 XP, +khóa spam, chỉ trừ tiền 1 lần), đột phá thành công lên bậc 2, relog giữ bậc, modifier không cộng dồn, ledger ghi `-500`, `/tuvi top` và PAPI `%tntd_*%` đúng.
- PhongCore: backup VACUUM INTO, chặn lưu khi `phong.db` hỏng (file hỏng giữ nguyên 256 B), dữ liệu sống sót restart.
- PhongSkills: 4/4 chiêu cast, GUI `/kynang`, Shift+F bật/tắt chế độ chiến đấu (lưu/khôi phục hotbar), 30 lần cast liên tiếp, MSPT 3.44 ms sau stress.
- PhongEconomy: shop mua 20 / bán 8 (không lời), chợ đăng mua 100 phí 5 (người bán nhận 95), hộp thư, giao dịch 2 bot khóa/xác nhận/chốt sau 3 s, hủy khi thoát giữa giao dịch, báo cáo faucet/sink.
- PhongCraft: chế tạo Tinh Đan từ 3 Đào Tiên + 2 Linh Tuyền; click lần 2 báo thiếu (không trừ 2 lần); cường hóa từ chối item không PDC.
- PhongBoss: `/boss` lịch tuần, spawn/stop boss không lỗi (sau khi thêm lớp HP ảo ≤1024).
- PhongWorld: boot 6 cõi, `/nhiemvu`, `/nhiemvu claim`.
- PhongGuard: `/tntdguard status`, `lockdown on/off`.
- PhongBot: `/hoi` FAQ fallback, chặn prompt injection, `action read.online`, từ chối `confirm.kick` cho người thường, `/lienket`.
- PhongOps: backup thật bản sao + bản chính (274 MB zip + SHA-256 manifest), `ops list`, `ops health`, `p24_restore.ps1 -DryRun` kiểm SHA-256 OK.
- **Bổ sung sau rà soát (cùng đêm 24–25/12):**
  - **40/40 chiêu cast thành công trên cả 10 tướng** (`STAGING\P23_3A_TESTCLIENT_20261224\p24_m3_all40_out.txt`: 10 dòng `HERO=… cast_ok=4`, `ALL40_DONE`; log `p24_m3_all40_20261225-044820.log`).
  - **Cường hóa vũ khí PhongSkills (Shift+F → Gậy Như Ý) thành công lên +1** qua `/cuonghoa` (bản vá khóa PDC giữa PhongSkills/PhongCraft, lưu vũ khí kèm cấp cường hóa vào `skills_weapon`): `p24_m3_enhance_out.txt` — "Cường hóa thành công! Cấp mới: +1 (+2% sát thương)".
  - **Smoke test Paper 1.16.5 build 794 trên JDK 16.0.2 (Temurin)**: PASS cho 8/10 plugin Phong — `PhongCore` chọn `PlatformAdapter: legacy-1.16 | ItemDisplay=false`, DB migrate schema 1–4, `PhongRpg` bật + `migrate dry-run profiles=27, withXp=9, totalXp=41`, `PhongSkills ItemDisplay=false`, `PhongWorld`/`PhongGuard`/`PhongBot`/`PhongBoss`/`PhongOps` boot + lệnh chạy ổn (log `SCRIPTS\logs\p24_paper1165_smoke2_20261225-045345.log`, `Done (1.601s)`). PhongEconomy & PhongCraft **không nạp trên Java 16** vì `VaultUnlocked-2.21.1.jar` biên dịch Java 17 (class 61 > 60) — cần Vault bản Java 16 hoặc chạy Java 17+ cho 1.16.5 (không phải lỗi plugin Phong).
  - **PhongWorld cổng cõi + warm-up (bot thật, bản sao)**: click cõi khóa Long Cung → "Cõi Long Cung yêu cầu bậc 3" (đứng yên tại 0.7,142,0.3); click Hoa Quả Sơn → warm-up 3 s → dịch chuyển tới `-599.5,63,-599.5`; bắt đầu lại rồi di chuyển → "Đã hủy dịch chuyển vì bạn đã di chuyển" (không dịch chuyển). Bằng chứng `p24_m7_gate_out.txt`.
  - **PhongGuard lockdown (bot tên mới)**: `lockdown on` → bot `NewStranger99` bị kick với thông điệp "Máy chủ đang LOCKDOWN — chỉ tài khoản đã biết được vào." (`p24_m8_lockdown_out.txt`).
  - **PhongSkills sống sót kill cưỡng bức**: bật Shift+F (hotbar `0:bread` → `0:golden_hoe,1..4 Linh Bài`), `Stop-Process` java giữa phiên; khởi động lại, đăng nhập → hotbar khôi phục `0:nether_star,1:blaze_powder,2:ender_eye,3:prismarine_shard` (không mất đồ). Đã tăng độ bền: lưu hotbar/vũ khí bằng `putAndFlush` (ghi DB ngay) trước khi thay hotbar (`p24_m3_kill_check_out.txt`; bản PhongSkills vá mới SHA `0030D3F1…5240A6`).
  - **PhongOps restore `-Apply` diễn tập**: sửa lỗi `ExtractToDirectory` trùng file → giải nén từng entry ghi đè; chạy `-Apply` vào thư mục trống `STAGING\P24_RESTORE_DRILL\server`: sao lưu PRE_RESTORE trước, giải nén đủ world/plugins/config, `phong.db` khôi phục hợp lệ (schema 4, 5 players, 32 rpg rows, 15.643 XP, 10 ledger).
  - **PhongWorld chặn `/tp` vào cõi khóa (người chơi thường)**: `/tp M2Bot01 600 150 -600` → "Cõi Long Cung yêu cầu bậc 3 (bạn đang bậc 1)"; `/tp … -600 150 600` → "Cõi Địa Phủ yêu cầu bậc 5 (bạn đang bậc 1)"; admin (`phong.world.admin`) được miễn để test (`p24_m8_tp_out.txt`). Bản vá `PhongWorld-1.0.0.jar` 26.476 B SHA `660F0D4E…42CB801`.
  - **PhongGuard giảm XP theo cờ anti-autofarm + trạng thái chunk (bản vá)**: thêm `sweepChunks` thực sự cảnh báo 5 s rồi dọn; lệnh test `/tntdguard flag|testxp|chunkstatus`; kết quả: cờ 0 → `10→10`, cờ 1 → `10→7` (−25%), cờ 3 → `10→5` (×0.5); chunk `3 quái/80, 0 item/120` (log `p24_m8_flag3_20261225-053325.log`). Bản vá `PhongGuard-2.0.0.jar` 15.504 B SHA `51E04A87…9B001A6`.

**NOT TESTED / CHƯA LÀM (ghi rõ):**
- Small-caps tiếng Việt trên client đồ họa thật (chỉ kiểm qua bot).
- Smoke test Paper 1.16.5 trên Java 16: **PASS 8/10 plugin Phong** (xem mục 3); riêng PhongEconomy/PhongCraft bị chặn bởi VaultUnlocked 2.21.1 (Java 17). Cần bản Vault hỗ trợ Java 16 nếu muốn chạy cả 2 module này trên 1.16.5.
- Spark test 30 bot và MSPT <1 ms/module dưới tải.
- Thi triển đủ 40 chiêu trên cả 10 tướng: **PASS** (bổ sung).
- Kill server cưỡng bức khi bật chế độ chiến đấu: **PASS** (bổ sung, hotbar khôi phục đúng).
- Pháp Tướng bậc 7+ (cần nhân vật bậc 7).
- Trận boss đầy đủ 20 phút, chuyển pha, reward nhiều người, restart giữa trận (cần dựng arena).
- PhongWorld: `/tpa`/`/home`/portal (GUI khóa + warm-up + `/tp` đã PASS) & dựng template/schematic — **CHỜ CHỦ SERVER DUYỆT** (chưa đặt block nào lên world).
- Quests 5.3.2 (chưa viết quest file plugin Quests; PhongWorld có hệ nhiệm vụ nội bộ).
- PhongGuard: cảnh báo/dọn vượt chunk thực tế dưới tải >80 quái; GrimAC alert 1 tuần (cờ giảm XP + chunkstatus đã PASS).
- PhongBot: gọi Gemini thật (cần `GEMINI_API_KEY`), Discord JDA bot (cần `DISCORD_BOT_TOKEN` + JDA).
- PhongOps: load test 10/20/30 bot, resource pack gốc (restore `-Apply` đã PASS diễn tập; restore thật trên world chính chưa chạy).

## 4. Rollback chung
- Dừng server (`java=0`).
- Bộ JAR cũ (trước P24): `BACKUPS\P24_M1M2_20261225-001756\INSTALL_REMOVED\` gồm `PhongCore-1.6.0.jar`, `TntdRpgBridge-1.4.0.jar`, `PhongGuard-1.1.0.jar`; bản PRE đầy đủ trong `BACKUPS\P24_M1M2_20261225-001756\PRE\`.
- Xóa các JAR mới khỏi `SERVER_PAPER\plugins\`, chép lại JAR cũ, khởi động lại.
- Dữ liệu RPG cũ trong `plugins\TntdRpgBridge\tntd_bridge_players.json` chưa bị sửa (SHA-256 `F71B382934D77656EC4C50314100EEC9BC670E69E8D25D6E131DC397B72DC574`).
