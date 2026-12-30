# MASTER_PROJECT_STATUS — nguồn trạng thái DUY NHẤT
Cập nhật: P24 (Modules 1–10 Phong ecosystem) — 2026-12-25. Mọi số liệu có bằng chứng file/log.

## A8. P24 — MODULE 1–10 (PhongCore 2.0.0, PhongRpg 2.0.0, PhongSkills 1.0.0, PhongEconomy 1.0.0, PhongCraft 1.0.0, PhongBoss 1.0.0, PhongWorld 1.0.0, PhongGuard 2.0.0, PhongBot 1.0.0, PhongOps 1.0.0)

| Hạng mục | Kết quả | Bằng chứng |
|---|---|---|
| 10 module Phong | **IMPLEMENTED + cài bản chính**, boot sạch cùng lúc trên Paper 1.21.11 | log `SCRIPTS\logs\p24_main_m10_final_20261225-043757.log` |
| PhongCore 2.0.0 | SQLite `plugins/PhongCore/phong.db` WAL schema v4 (players, module_data, ledger, schema_version), writer đơn; services qua ServicesManager; PlatformAdapter modern/legacy; TextStyle small-caps + bold/italic=false; `/phongadmin` | `PROJECTS\PhongCore`; báo cáo `13_REPORTS\P24_M1_PHONGCORE_2_0_REPORT_20261225.md` |
| PhongRpg 2.0.0 | Thay TntdRpgBridge 1.4.0; 10 tướng, 9 bậc × 9 tầng, XP `floor(80*i^1.5)`, đột phá 500*b^2, tỉ lệ min(95, 90-5(b-1)+10fails)%, chống farm, PAPI `%tntd_*%`, migration 27 hồ sơ / 9 có XP / 41 XP khớp | báo cáo `P24_M2_PHONGRPG_2_0_REPORT_20261225.md` |
| PhongSkills 1.0.0 | 40 ID chiêu, damage % HP + floor + bonus ≤40%, cap boss 1.5%, PvP 0.4/chênh bậc ≤2, 10 nội tại, Shift+F vũ khí/Linh Bài, VFX giới hạn 150/600 hạt, Pháp Tướng bậc 7+, sidebar mục tiêu, `/kynang` `/chieu` | `P24_M3_PHONGSKILLS_1_0_REPORT_20261225.md` |
| PhongEconomy 1.0.0 | Linh Thạch; faucets (3 nhiệm vụ ×100, NPC 2000/ngày, boss); `/giaodich` 10 khối OPEN→LOCKED→CONFIRMED→COMMIT + escrow + 3 s; `/cho` `/hopthu` phí 5%, hết hạn 48h, 10 tin; `/shop` không lời; `/phongadmin economy report` | `P24_M4_PHONGECONOMY_1_0_REPORT_20261225.md` |
| PhongCraft 1.0.0 | 27 nguyên liệu PDC id+uuid; công thức YAML; cường hóa +0..+12 (cost 100(L+1)^2, tỉ lệ min(95,max(20,100-7L)+8fails)%, L=0 100%, +2%/cấp, tụt 1 cấp từ +7, không phá hủy); `/chetao` `/cuonghoa`; chặn vanilla craft/anvil | `P24_M5_PHONGCRAFT_1_0_REPORT_20261225.md` |
| PhongBoss 1.0.0 | 5 boss 20:00 theo thứ trong tuần, cảnh báo 10/5/1 phút, HP ảo `base*(1+0.6(players-1))` chốt 60 s, pha 70/35%, leash/reset, thưởng theo đóng góp ≥5% (XP 100, tiền 2000–5000, Yêu Đan, Chân Kinh 5% pity 20), chống trùng thưởng, `/boss` | `P24_M6_PHONGBOSS_1_0_REPORT_20261225.md` |
| PhongWorld 1.0.0 | 6 cõi (hub + 5 cõi) đúng tọa độ; `/dichchuyen` GUI + warm-up 3 s; khóa bậc chặn tp/tpa/home/portal; node nguyên liệu 5–15 phút lưu DB; `/nhiemvu`; **chưa đặt block/template nào** (chờ chủ server duyệt) | `P24_M7_PHONGWORLD_1_0_REPORT_20261225.md` |
| PhongGuard 2.0.0 | Token bucket chat/lệnh, join throttle IP+tên, lockdown on/off, giới hạn chunk an toàn, cờ anti-autofarm giảm XP qua `PhongXpGainEvent`, bỏ PAPI tntd (đã chuyển PhongRpg) | `P24_M8_PHONGGUARD_2_0_REPORT_20261225.md` |
| PhongBot 1.0.0 | ActionRegistry (READ/NOTIFY/CONFIRM; forbidden không hiện thực), chống prompt injection, GeminiProvider + FAQ fallback, rate limit 5/phút, `/hoi` `/lienket`, xác nhận qua GUI owner | `P24_M9_PHONGBOT_1_0_REPORT_20261225.md` |
| PhongOps 1.0.0 | Backup 6h (save-off/flush → copy world+plugins+configs → SQLite backup API → save-on luôn → zip async → SHA-256 manifest → giữ 4/7/4), bỏ qua nếu đĩa <5 GB, `/phongadmin ops backup|list|health`, `SCRIPTS\p24_restore.ps1` dry-run, health alert | `P24_M10_PHONGOPS_1_0_REPORT_20261225.md` |
| Tổng hợp + SHA-256 | **Đã cài đủ 10 JAR** | `13_REPORTS\P24_ALL_MODULES_1_10_SUMMARY_20261225.md`; `RELEASES\P24_*_20261225\` |
| Kiểm thử chưa chạy | **PASS bổ sung**: 40/40 chiêu trên cả 10 tướng; cường hóa vũ khí PhongSkills +1; smoke test Paper 1.16.5/JDK 16 cho 8/10 plugin Phong (adapter `legacy-1.16`, ItemDisplay=false; PhongEconomy/PhongCraft bị chặn bởi VaultUnlocked 2.21.1 Java 17). **NOT TESTED**: client đồ họa thật small-caps, spark 30 bot, kill cưỡng bức khi mode ON, Pháp Tướng bậc 7+, trận boss 20 phút, vượt cổng in-game, dựng địa hình, Quests 5.3.2, test in-game anti-autofarm/lockdown/chunk/GrimAC, Gemini thật, Discord JDA, restore -Apply, load test, resource pack | xem `13_REPORTS\P24_ALL_MODULES_1_10_SUMMARY_20261225.md` |
| Bản chính | Server TẮT (`java=0`); backup trước thay đổi `BACKUPS\P24_M1M2_20261225-001756\`; `spigot.yml` `restart-on-crash: false` | — |

Cập nhật trước đó: P23.3b + P23.3-A + P23.4-A..G — 2026-12-24.

## A7. P23.4-G — VIỆT HÓA THÔNG ĐIỆP (2026-12-24 13:47–14:31)

| Hạng mục | Kết quả | Bằng chứng |
|---|---|---|
| GriefPrevention `messages.yml` | **232/235** thông điệp → tiếng Việt (3 key kỹ thuật giữ nguyên) | `Customizable messages loaded`; `/trapped` → `Bạn xây được ở đây. Tự thoát đi.` |
| AuthMe `perPlayerLocale` | true → **false** (nguyên nhân vẫn hiện tiếng Anh) | chat bot bản chính: `[TNTD] Xin vui lòng đăng ký bằng lệnh /phongdangky …` |
| AuthMe message | `login_request`/`register_request` → `[TNTD]` + `/phongdangnhap`, `/phongdangky` | `messages_vn.yml` |
| Style nguồn | đọc `AuthBootstrap.java`, `AuthManager.java`, `HeroCommands.java`, `world\phongauth.json` | đường dẫn trong báo cáo |
| Test thực tế (bản sao + bản chính) | `/trapped`, `/basicclaims`, `/abandonclaim`, đăng nhập/đăng ký | `gp_msg_out3.txt`, `gp_main_out.txt` |
| Store người chơi | **22 hồ sơ**, diff=0 so với trước test (đã dọn record bot) | so sánh tập dòng |
| Trạng thái | `java=0`, port 25565/25577 trống | — |

**Backup**: `BACKUPS\P23_4G_VIET_MSG_20261224-135818\PRE\`
**Báo cáo**: `13_REPORTS\P23_4G_VIET_MSG_20261224_143152.md`
**Còn lại chưa dịch**: ItemEdit `en.yml` (1.438 dòng), EssentialsX (dùng mặc định JAR), MythicMobs (chỉ en-us).


## A6. P23.4-F — TĂNG CƯỜNG PHONGGUARD + PLACEHOLDER `tntd` (2026-12-24 12:59–13:21)

| Hạng mục | Kết quả | Bằng chứng |
|---|---|---|
| `paper-global.yml` `max-joins-per-tick` | 5 → **2** | dòng 90 |
| `paper-global.yml` `max-packet-rate` | 500 → **400** | dòng 102 |
| **PlaceholderAPI expansion `tntd`** (MỚI) | ✅ đăng ký OK | log `registered internal expansion: tntd [1.0.0]`; `papi list` có `tntd` |
| Placeholder test thật | `%tntd_bac%`=1, `%tntd_bac_ten%`=Phàm, `%tntd_xp%`=15, `%tntd_rong%`=Phàm (Bậc 1) · 15 XP | `papi parse XpBot01` trên bản sao |
| PhongGuard 1.0.0 → **1.1.0** | 9.455 B SHA `BA0F9D7E…56F1C2F` | `plugins\PhongGuard-1.1.0.jar` |
| Thông điệp AuthMe (VN) | thương hiệu `[TNTD]` + lệnh `/phongdangky`, `/phongdangnhap` | `messages_vn.yml` dòng 10, 29 |
| Boot bản chính | `Done (30.592s)`, 24 plugin | log 13:17:30 |
| Store người chơi | `0442A391…` **không đổi** | hash |
| Trạng thái | `java=0`, port 25565 trống | — |

**Backup**: `BACKUPS\P23_4F_HARDEN_20261224-130112\PRE\` (7 tệp)
**Báo cáo**: `13_REPORTS\P23_4F_HARDEN_AND_PLACEHOLDER_20261224_132048.md`

## A5. P23.4-E — THƯƠNG HIỆU "PHONG", VIỆT HÓA, PHONGGUARD (2026-12-24 12:33–12:53)

| Hạng mục | Kết quả | Bằng chứng |
|---|---|---|
| Alias lệnh `/phong…` | ✅ **18 alias** | `commands.yml`; đã test `/phongtuvi top` → bảng xếp hạng |
| Plugin tự viết **PhongGuard 1.0.0** | ✅ **MỚI** — chống bot/spam/anti-crash | `plugins\PhongGuard-1.0.0.jar` 6.985 B SHA `3B6CD20F…3420D` |
| `/phongguard status` | ✅ chạy được | log bản chính 12:49:40 |
| Việt hóa Quests / AuraSkills / AuthMe | ✅ `vi-VN` / `vi` / `vn` | log `Loaded language vi-VN`; config |
| Việt hóa MythicMobs | ❌ CHẶN — JAR chỉ có `en-us` | — |
| Plugin bản chính | **24 JAR** | `TntdRpgBridge 1.3.0`, `PhongCore 1.2.0`, `PhongGuard 1.0.0` |
| Boot bản chính | `Done (27.011s)`, 24 plugin, không cảnh báo | log 12:47:08 |
| "PhongAuth" | ⚠️ chỉ thêm lệnh `/phongauth`… — **không** đổi tên plugin/thư mục AuthMe (GPL-3.0) | §6.2 |
| "Cải tạo toàn bộ plugin" | ❌ CHẶN — 21 plugin chỉ có JAR, không có source | D12 |
| GrimAC → Vulcan | ❌ CHẶN — Vulcan **trả phí**, không có bản miễn phí | §6.2 |
| Thêm 30 plugin | ❌ CHẶN — chỉ có ~3–5 plugin miễn phí hợp pháp cho 1.21.11 | §6.3 |
| Store người chơi | `0442A391…` **không đổi** | hash |
| `world\region` | 0 tệp sửa hôm nay | — |
| Trạng thái server | `java=0`, port 25565 trống | — |

**Backup**: `BACKUPS\P23_4E_PHONG_REBRAND_20261224-123356\PRE\` (7 tệp)
**Báo cáo**: `13_REPORTS\P23_4E_PHONG_REBRAND_ANTIBOT_20261224_125317.md`
**Cần chủ server quyết định**: dùng `lightning-grim` thay Vulcan? chấp nhận plugin
All-Rights-Reserved? tắt `restart-on-crash`? duyệt AntiXrayOP (MIT) + carrageis-antixray (GPL)?


## A4. P23.4-D — CẢI TẠO PLUGIN TỰ VIẾT (2026-12-24 11:22–12:07)

| Hạng mục | Trước | Sau | Bằng chứng |
|---|---|---|---|
| TntdRpgBridge | **1.2.0** | **1.3.0** (19.652 B) | SHA `77EE9B7D…53BAE` |
| PhongCore | **1.0.0** | **1.2.0** (15.640 B) | SHA `7A6E4F45…6EFE2` |
| Lỗi `isInSafeZone()` | luôn `false` | **đã sửa** | T08 trong vùng: **không** còn `kill HUSK +3`; T07 ngoài vùng vẫn +3 |
| Scoreboard | chỉ hiện `line-8…line-1` | **hiện nội dung thật** | bot đọc: `Canh gioi: Phàm (Bậc 1) 13 XP` |
| PhongCore ↔ bridge | không nối (ghi cứng "chua mo") | **đã nối** (reflection `profile()/rankLevel()/rankName()`) | scoreboard hiển thị bậc + XP thật |
| `softdepend` | rỗng | bridge: Vault/LuckPerms/WorldGuard/WorldEdit/MythicMobs/PAPI; PhongCore: Vault/LuckPerms/TntdRpgBridge | `server_plugin.yml`, `plugin.yml` |
| Quests ngôn ngữ | `en-US` | **`vi-VN`** | log `[Quests] Loaded language vi-VN` |
| AuraSkills ngôn ngữ | `en` | **`vi`** | `messages_vi.yml` có sẵn |
| Plugin bên thứ ba (21) | – | **KHÔNG sửa** (không có source; D12) | chỉ sửa cấu hình |
| Boot bản chính sau cài | – | `Done (115.087s)` + `Done (92.341s)` | 23 plugin, 2 plugin mới enabled |
| `/tuvi top` sau cài | – | **PASS** (5 người, dữ liệu còn nguyên) | log bản chính |
| Store người chơi | `0442A391…` | `0442A391…` (**không đổi**) | hash |
| `world\region` | 16 tệp | 16 tệp, **0 sửa hôm nay** | hash/mtime |

**Backup**: `BACKUPS\P23_4D_PLUGIN_MODERNIZE_20261224-112326\` (15 tệp + `MANIFEST_PRE.csv` sha `8196E899…960F7E`)
**Báo cáo**: `13_REPORTS\P23_4D_PLUGIN_MODERNIZE_20261224_120710.md`
**Sự cố chưa xác định**: server bản chính tự khởi động lại 2 lần sau `stop` (nghi `spigot.yml`
`restart-on-crash: true`) — đã dừng sạch tới `java=0`, ghi NOT RESOLVED.


## A3. P23.4-C — DESIGN LAB (2026-12-24 07:49–08:25)

| Hạng mục | Trạng thái | Số thực tế | Bằng chứng |
|---|---|---|---|
| Thư viện ý tưởng | **DONE** | **1.000** (10 nhóm × 10 chủ đề × 10) | `STAGING\P23_4C_DESIGN_LAB_20261224_074914\lib\ideas.jsonl` |
| Bộ Q (khảo sát) | **DONE** | **100.000** câu | `lib\questions_Q.jsonl` (26,9 MB) |
| Bộ D (định hướng) | **DONE** | **100.000** câu | `lib\questions_D.jsonl` (26,4 MB) |
| Bộ E (đánh giá) | **DONE** | **100.000** câu | `lib\questions_E.jsonl` (26,7 MB) |
| Kế hoạch | **DONE** | **100** | `lib\plans.jsonl` |
| Phương pháp triển khai | **DONE** | **100** (có chấm điểm trọng số) | `lib\methods_scored.jsonl` |
| Ma trận kiểm tra | **DONE** | **100 nhóm / 1.000 trường hợp** | `lib\tests.jsonl` |
| Hồ sơ VFX | **DONE** | **40** skill thật (10 tướng × 4) | `lib\vfx_catalog.md` (sinh từ `tntd_skills.yml`) |
| Nghiên cứu plugin | **DONE** | 9 ứng viên (4 xem xét, 3 loại vì giấy phép) | `data\plugin_research.tsv` |
| Kiểm tra dữ liệu | **PASS** | **31/31** kiểm tra | `python validate_library.py` |
| Test trạng thái | — | PASS 48 / N/A 3 / **NOT TESTED 49** | `lib\tests.jsonl` |
| Triển khai gameplay | **CHƯA** (PROPOSED) | 0 lô | chờ chủ server duyệt |
| VFX dựng thử | **CHƯA** (PROPOSED) | 0 | không có client thật |
| Server chính | **KHÔNG ĐỘNG ĐẾN** | 0 tệp sửa | SHA store `0442A391…` / level.dat `623E68EC…` |

Báo cáo: `13_REPORTS\P23_4C_GAMEPLAY_DESIGN_LAB_REPORT_<timestamp>.md`
Thư viện: `STAGING\P23_4C_DESIGN_LAB_20261224_074914\` (chỉ mục `INDEX_LIBRARY.md`)
Backup: `BACKUPS\P23_4C_DESIGN_LAB_20261224-082112\PRE\` + `MANIFEST_PRE.csv`


## A2. P23.3-A / P23.4-A / P23.4-B (2026-12-24)

| Hạng mục | Trạng thái | Bằng chứng |
|---|---|---|
| Kiểm kê dữ liệu người chơi (read-only) | **DONE** | `TEST_RESULTS\P23_3A_20261224\P23_3A_INVENTORY_*.csv` (812 tệp, 208 tệp có UUID, 23 UUID) |
| Reset dữ liệu người chơi | **BLOCKED** — chưa xóa/sửa gì | `13_REPORTS\P23_3A_PLAYER_DATA_RESET_XP_VALIDATION_REPORT_20261224_072933.md` §8 |
| XP nhánh giết quái | **TESTED — PASS** (+3) | bản sao port 25577: `✦ Tu vi: 14 / 100 · kill HUSK +3` (store 10→14) |
| XP nhánh vận động | **TESTED — PASS** (+1/30s khi di chuyển) | `SCENARIO_T09b_20261224-071958.txt` (25→26) |
| XP trần phút/giờ, boss, thú, không-killer | **NOT TESTED** | §12 báo cáo |
| **Difficulty world chính** | **PEACEFUL** (`level.dat` Difficulty=0) dù `server.properties difficulty=normal` | §5.1 báo cáo — **nguyên nhân `minecraft:killed`=0 của mọi người chơi** |
| **Lỗi `isInSafeZone()`** | **KHÔNG hoạt động** (reflection `getPlatform` sai lớp) | `P23_3A_WORLDGUARD_API_PROBE.txt`; T08 FAIL |
| RANK_XP/RANK_NAMES | **đều 9 phần tử** (đính chính "8 ngưỡng") | bytecode jar |
| P23.4-A nguồn bản đồ | **PARTIAL** — tải 1 datapack MIT vào STAGING; chưa nhập world chính | `13_REPORTS\P23_4A_WORLD_IMPORT_WARP_REPORT_20261224_073419.md` |
| P23.4-A warp | **PLANNED** — 0 warp (`Essentials\warps` rỗng) | cùng báo cáo §3 |
| P23.4-B ma trận plugin/lệnh | **PARTIAL** — lập xong, chưa sửa plugin | `13_REPORTS\P23_4B_GAMEPLAY_INTEGRATION_REPORT_20261224_073631.md` |
| Terminal hiển thị trực tiếp | **PASS** (bản sao) | tiêu đề `TNTD XP TEST - BAN SAO - KHONG PHAI SERVER CHINH` |


## A0. ĐƯỜNG DẪN WORKSPACE (thay đổi ở P23.3b)

```
TNTD_WORKSPACE = C:\Users\ASUS\Desktop\TNTD_WORKSPACE
SERVER_PAPER   = C:\Users\ASUS\Desktop\TNTD_WORKSPACE\SERVER_PAPER
```
(Trước P23.3b: `...\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE`)
Shortcut Desktop: `C:\Users\ASUS\OneDrive\Máy tính\TNTD_WORKSPACE.lnk`.
Chi tiết: `13_REPORTS\P23_3B_WORKSPACE_MOVE_AND_CLEANUP_20261223.md`,
bàn giao: `00_PROJECT_CONTROL\P23_3B_HANDOVER_STATUS.md`.

## A. Hạ tầng đang chạy (verify lúc P23.3b)
| Hạng mục | Giá trị | Bằng chứng |
|---|---|---|
| Server | Paper 1.21.11 build 133 | `SERVER_PAPER\paper-1.21.11-133.jar` |
| Runtime | Java 25.0.4 | `start.bat` + `paper_console.ps1` (đã sửa từ Java 21) |
| Tiến trình | **đang TẮT** lúc 23:55 (chủ server tự quản) | `Get-Process java` = rỗng |
| Port | 25565 (game), 8100 (BlueMap) khi chạy | log boot |
| RCON | **TẮT** | `server.properties: enable-rcon=false` |
| online-mode | false (**LAN only**) | `server.properties` |
| Whitelist | false | `server.properties` |
| Boot gần nhất (verify) | `Done (25.376s)`, exit 0 | `SCRIPTS\logs\paper_console_p23_3_bootverify3_20261223-234320.log` |
| TntdRpgBridge | **1.2.0** — 23 plugin load | log boot |
| GriefPrevention login cooldown | **3** giây | `plugins\GriefPreventionData\config.yml` |
| Dung lượng workspace | 55.236 tệp / 4.524,54 MB | sau khi dọn 824,23 MB |
| Ổ đĩa C | ~18,66 GB free lúc 23:55 (đã giảm bất thường, cần kiểm tra) | `Get-PSDrive C` |

## A1. P23.3b — DESKTOP MOVE + CLEANUP (xong)
| Hạng mục | Trạng thái | Bằng chứng |
|---|---|---|
| Move workspace ra Desktop local | IMPLEMENTED + VERIFIED | 64.301 tệp/5.529.269.346 B khớp trước-sau |
| Sửa đường dẫn cũ trong script | IMPLEMENTED + VERIFIED | 7/7 FIX + 2 script P23.3 |
| Dọn artifact tái tạo được | IMPLEMENTED + VERIFIED | 9.122 tệp/824,23 MB + manifest SHA-256 |
| `paper_console.ps1` Java 25 + xả BOM | IMPLEMENTED + TESTED | `/tuvi top` chạy đúng |
| `/tuvi top` sau move | TESTED — PASS | 5 người có XP, in đúng |
| XP runtime "giết quái" | **TESTED — PASS (2026-12-24)** | bản sao: `✦ Tu vi: 14 / 100 · kill HUSK +3`; xem A2 + `P23_3A_..._20261224_072933.md` |


## B. Thành phần đã triển khai (IMPLEMENTED)
| Hạng mục | Trạng thái | Bằng chứng |
|---|---|---|
| 23 plugin enable | IMPLEMENTED | `run9.log` + `plugins` RCON trước khi tắt |
| PhongCore 1.0.0 | IMPLEMENTED | `plugins\PhongCore-1.0.0.jar` SHA `8728D2D3…` |
| TntdRpgBridge **1.2.0** | IMPLEMENTED | `plugins\TntdRpgBridge-1.2.0.jar` (19.586 B); log `Bật — 10 tướng, 9 bậc tu vi.` |
| XpEngine (nguồn XP: quái/thú/boss/vận động) | IMPLEMENTED, runtime **TESTED (kill + activity)** | bản sao port 25577: `kill HUSK +3` (10→14), `activity +1` (25→26); xem P23.3-A |
| 40 skill MythicMobs (10×4) | IMPLEMENTED | `Loaded 43 skills`; `mm skills info TNTD_…` |
| LuckPerms 6 nhóm | IMPLEMENTED | export `p22_perms.json.json.gz` |
| WorldGuard `tntd_spawn` | IMPLEMENTED | `regions.yml` |
| BlueMap | IMPLEMENTED | `Loaded!`, port 8100 |
| Chat/MOTD thương hiệu | IMPLEMENTED | `Essentials\config.yml` + `motd.txt` |
| `setworldspawn 0 142 0` | IMPLEMENTED | log RCON |
| `/tuvi` `/chontuong` `/chieu` | IMPLEMENTED (code) | log người chơi thật gõ `/tuvi` (`run9.log`: vuthanhdo) |
| Chat `[TNTD] … da tham gia/roi di` | IMPLEMENTED (chạy thật) | `run9.log`: `[TNTD] vuthanhdo da roi di.` |

## C. PARTIAL
| Hạng mục | Ghi chú |
|---|---|
| Economy | EssentialsX qua Vault (`starting-balance: 100`) — chưa có tiền tệ cao cấp, chưa bật economy-log |
| Quests | plugin enable nhưng **chưa nhập quest mod** (97 file mặc định) |
| RPG | có tướng + 40 chiêu + 9 bậc, nhưng chưa lưu profile xuống DB chuẩn (chỉ JSON tạm) |
| Anti-cheat | GrimAC raw (đang báo `Grim » … failed TickTimer/Simulation` cho người chơi thật — cần cấu hình lại alert/gamemode) |

## D. NOT TESTED / CHƯA LÀM
| Hạng mục | Trạng thái |
|---|---|
| Client test in-game (login, skin, GUI, model, skill, boss, quest, craft, trade, RTP, world) | **NOT TESTED** |
| World hub + 5 realm + arena + dungeon | NOT STARTED (world 68.9MB là seed tự nhiên) |
| NPC A_PhongVN + model BetterModel | NOT STARTED |
| Resource pack | NOT STARTED (`RESOURCEPACKS\` rỗng) |
| PhongCraft (27+ nguyên liệu) | NOT STARTED |
| PhongEnchant | NOT STARTED |
| PhongRTP (chunk-safe) | NOT STARTED |
| Trade escrow an toàn | NOT STARTED |
| BotHelper / BotAdmin AI / Gemini | NOT STARTED (có ActionRegistry nền) |
| Discord + website + dashboard | NOT STARTED |
| Anti-crash / ClearLag / AntiLog / AntiBot | NOT STARTED |
| Event system, player progress AI | NOT STARTED |
| Plugin Catalog 100 / Automation 100 / Idea 1000 | NOT STARTED |
| Load test 10–30 người | NOT STARTED |
| Nickname shop, biệt danh | NOT STARTED |

## E. Rủi ro đang mở
0. **Difficulty world = PEACEFUL** (`world\level.dat` Difficulty=0; `server.properties` ghi normal)
   → không có quái tự nhiên; nhánh giết quái của XpEngine không thể xảy ra trên bản chính.
   Cần chủ server quyết định `/difficulty normal` + save.
0b. **`TntdRpgBridge.isInSafeZone()` luôn false** (reflection `WorldGuardPlugin.getPlatform()`
   không tồn tại trên WG 7.0.17) → vùng an toàn KHÔNG chặn XP. Đã chứng minh bằng test T08.
   Cần duyệt sửa (build 1.2.1 riêng).
1. **online-mode=false** → chỉ LAN; muốn Internet phải bật whitelist + chống proxy/online-mode.
2. **GrimAC đang spam alert** cho người chơi mới (`failed TickTimer x100`, `Simulation`) → cần cấu hình lại (P23.6).
3. **Chưa có backup tự động** cho world/plugins sau P22.
4. **A_PhongVN KHÔNG phải OWNER** — LuckPerms: primary group = `default`; owner hiện là `truong12345`
   (`lp user A_PhongVN info` lúc P23.3b). Cần chủ server quyết định có cấp `owner` hay không.
5. **AuthMe: A_PhongVN bị "Wrong password!"** 4 lần (21:13–21:35 trong `run12.log`) — cần chủ server khôi phục.
6. **Ổ C giảm bất thường ~12 GB** trong P23.3b (30,94 → 18,66 GB lúc 23:55) — không do move/dọn.
7. **Setup server đang ở Desktop local** (`C:\Users\ASUS\Desktop`) trong khi Desktop hiển thị là
   OneDrive → nếu bật lại sync OneDrive cho Desktop local thì có thể bị đẩy lên cloud.
8. RAM còn ~3.8 GB tự do — Xmx4G có thể căng khi đông người.

## F. Đổi so với báo cáo cũ (đính chính)
| Báo cáo cũ | Đính chính |
|---|---|
| "Java 21" | **Java 25.0.4** bắt buộc (BetterModel class v69) |
| "20 plugin" | 22 (P22) → **23** (thêm PhongCore) |
| "có hub, 5 realm, arena" | **KHÔNG có** — chỉ seed tự nhiên |
| "43 skill TNTD" | 43 tổng = **40 TNTD + 3 Example** |

## Cập nhật P25 (25/12/2026)
- Đã thêm PhongNpc 1.0.0 (13 NPC tiếng Việt), 15 công trình đặt vào 5 cõi trên máy chính (backup PRE + schematic 4/5 cõi), nâng cấp VFX Pháp Tướng 3 ItemDisplay, 28 quest tiếng Việt, việt hóa đa plugin, anti-xray bật, view 7/sim 5.
- Chi tiết + kết quả kiểm thử: DOCUMENTATION\13_REPORTS\P25_TONG_HOP_VFX_ITEM_NPC_WORLD_VIET_HOA_20261225.md
