# THIẾU NIÊN TÂY DU — BÁO CÁO TỔNG HỢP TOÀN DỰ ÁN

**Tên dự án:** THIẾU NIÊN TÂY DU — || WindyzPhong ||
**Chủ server / tác giả nội dung:** A_PhongVN
**Ngày lập:** 2026-12-24 22:28:21
**Phạm vi:** TOÀN BỘ dự án (mod Fabric P0–P20 → chuyển sang Paper P21 → P22 → P23.3b → P23.4-M)
**Nguyên tắc ghi chép:** chỉ ghi việc đã chạy thật; phần chưa chạy ghi rõ NOT TESTED / BLOCKED / NOT STARTED kèm lý do.

---

## PHẦN 1 — DỰ ÁN LÀ GÌ

### 1.1 Sứ mệnh (`PROJECT_CHARTER.md`)
Xây dựng **server RPG/MMORPG Tây Du** trên **Paper 1.21.11**, miễn phí 100%, chạy trên máy Windows của chủ server.
Không phải "cài nhiều plugin" — mà là **một hệ sinh thái thống nhất, đồng bộ, có chiều sâu 4–5 năm**.

### 1.2 Quyết định đã LOCKED (`DECISION_REGISTER.md`)

| ID | Quyết định | Trạng thái |
|---|---|---|
| D01 | Chuyển hướng từ mod Fabric sang server **Paper 1.21.11** | LOCKED |
| D02 | Runtime cố định **Oracle JDK 25.0.4** (BetterModel cần class v69) | LOCKED — verified |
| D03 | **Không dùng BlockDisplay** cho model/VFX — dùng ItemDisplay/BetterModel | LOCKED |
| D04 | Nguồn tiền duy nhất: **EssentialsX qua Vault** | LOCKED |
| D05 | Region `tntd_spawn` + `setworldspawn 0 142 0` | IMPLEMENTED |
| D06 | RCON tắt sau khi tự động hoá xong | IMPLEMENTED |
| D07 | Tổ chức `DOCUMENTATION` theo cây 00–14 + 90_ARCHIVE | IMPLEMENTED |
| D08 | Mọi tài liệu cũ giữ nguyên nội dung, chỉ di chuyển; SHA-256 verify | IMPLEMENTED |
| D09 | `00_PROJECT_CONTROL/MASTER_PROJECT_STATUS.md` là nguồn trạng thái duy nhất | LOCKED |
| D10 | Thương hiệu: `THIẾU NIÊN TÂY DU — \|\| WindyzPhong \|\|`, tác giả nội dung `A_PhongVN` | LOCKED |
| D11 | **Chưa mở Internet** khi online-mode=false + whitelist off | LOCKED |
| D12 | Plugin bên thứ ba giữ tên kỹ thuật, thương hiệu hoá ở lớp GUI/alias | LOCKED |
| D13 | Không dùng ItemsAdder/Nexo (trả phí) | LOCKED |
| D14 | `/phongadmin` là cổng quản trị tổng của các module Phong | LOCKED |
| D15 | Không xoá tài liệu lịch sử — chuyển 90_ARCHIVE | LOCKED |

### 1.3 Ngân sách và ràng buộc
- **Ngân sách: 0 đồng** — không plugin/model/map/API trả phí.
- Client người chơi: **vanilla** · Resource pack: **tự xây** (hiện rỗng) · Người chơi mục tiêu: **10–30**.
- Kết nối: **LAN trước**; Internet chỉ khi auth an toàn.
- Không được: phá Fabric instance cũ, sửa JAR bên thứ ba rồi xoá tác giả, mở Internet khi chưa chống proxy, cho AI chạy shell quyền cao, tự cấp owner, tuyên bố PASS khi chưa test.

---

## PHẦN 2 — HẠ TẦNG HIỆN TẠI (đo thực tế 2026-12-24 22:24)

### 2.1 Môi trường

| Hạng mục | Giá trị đo được |
|---|---|
| Workspace | `C:\Users\ASUS\Desktop\TNTD_WORKSPACE` (đổi từ PrismLauncher ở P23.3b) |
| Tổng dung lượng | **22.857 tệp · 4,14 GB** |
| Server | `...\SERVER_PAPER` — 3.654 tệp / 863,3 MB |
| Paper | **1.21.11 build 133** (`paper-1.21.11-133.jar` 54.844.192 B) |
| Java | **25.0.4 LTS** — `C:\Program Files\Java\jdk-25.0.4` (ghim cứng trong `start.bat`) |
| Ổ đĩa C | trống **21,82 GB** / đã dùng 252,64 GB |
| RAM | tổng **15,61 GB** / trống 2,07 GB (lúc đo) |
| Tiến trình server | **TẮT** (`java=0`, port 25565/25577 trống) |
| Port khi chạy | 25565 (game), 8100 (BlueMap) |

### 2.2 `server.properties` (đo thực tế)

```
online-mode=false      ← chỉ LAN (D11)
white-list=false       enforce-whitelist=false
server-port=25565      max-players=50
view-distance=10       simulation-distance=8
spawn-protection=16    allow-flight=false
difficulty=normal      ← NHƯNG level.dat ghi 0 = PEACEFUL (!)
enable-rcon=false      rate-limit=0
level-name=world
motd=&6&lTHIEU NIEN TAY DU &8| &eA_PhongVN &7- Paper 1.21.11
```

### 2.3 Plugin đang cài — **24 JAR**

**3 plugin tự viết (có source, build bằng Java 25):**

| Plugin | Bản | Size | SHA-256 | Chức năng |
|---|---|---|---|---|
| **TntdRpgBridge** | **1.4.0** | 22.630 B | `C4B39BFE1426B8BC6DF792A7F454CC2E09E56EEFDD34C1EA15D411933367A3FE` | 10 tướng, tu vi 9 bậc, XpEngine, `/tuvi` `/chontuong` `/chieu`, 4 Linh Bài chuột phải |
| **PhongCore** | **1.6.0** | 26.564 B | `6B2310790A483D448A89F13E1DA5D4E860F35FF4E4E4EE31F03C75B774958B8F` | sidebar chia mục, tab, GUI `/menu` 27 ô, `/tntd`, `/hoso` |
| **PhongGuard** | **1.1.0** | 9.461 B | `EEED8B7E2C22536AED56C5B2A2CB925C463952530039DF04DF2CE1F419335503` | chống bot/spam/crash + PAPI expansion `tntd` |

**21 plugin bên thứ ba (chỉ JAR — không sửa theo D12):**

| Plugin | Bản | Vai trò |
|---|---|---|
| AuraSkills | 2.4.2 | kỹ năng phụ (bật `vi`) |
| AuthMe | 6.1.0-Spigot-1.21 | xác thực (24 tài khoản) |
| BetterModel | 3.9.0-SNAPSHOT-564 | model 3D (cần Java 25) |
| BlueMap | 5.16 | bản đồ web port 8100 |
| CoreProtect | CE 25.0 | log block (DuckDB 8,27 MB) |
| EssentialsX + Chat | 2.22.1 | kinh tế + chat + warp |
| GravesX | 2026.4.9.3 | mộ người chơi |
| GriefPrevention | 16.18.7 | khu đất (Việt hoá 232/235) |
| GrimAC | 2.3.75 | anti-cheat |
| ItemEdit | 4.0.2 | sửa item |
| LanBroadcasterPaper | 2.4.0 | quảng bá LAN |
| LuckPerms | 5.5.95 | phân quyền (6 nhóm) |
| MythicMobs | 5.14.0 | 40 skill (10 tướng × 4) |
| PlaceholderAPI | 2.12.3 | placeholder (có expansion `tntd`) |
| Quests | 5.3.2 | nhiệm vụ (bật `vi-VN`) |
| TimberReplant | 1.2 | trồng lại cây |
| VaultUnlocked | 2.21.1 | cầu kinh tế/quyền |
| veinminer | 2.14.1+1.21.11 | đào mạch quặng |
| WorldEdit | 7.4.7-beta-01 | dựng world |
| WorldGuard | 7.0.17 | vùng bảo vệ (`tntd_spawn`) |

### 2.4 Thế giới

| Hạng mục | Giá trị |
|---|---|
| `world` | **73,3 MB · 337 tệp** |
| `world_nether` / `world_the_end` | ~0 MB (19 tệp mỗi cái) |
| `world\region` | **16 tệp .mca** |
| `world\playerdata` | 45 tệp (.dat + _old) |
| `world\stats` / `advancements` | 29 tệp JSON mỗi loại |
| `world\datapacks` | **`bukkit`, `mcs`** (145 tệp structure — MIT) |
| WorldGuard region | 1: `tntd_spawn` min(-40,60,-40) max(40,200,40) |
| Spawn | `0 142 0` |
| **Difficulty thực tế** | **0 = PEACEFUL** (`level.dat`) ≠ `server.properties normal` |

### 2.5 Dữ liệu gameplay hiện có

| Store | Số hồ sơ |
|---|---|
| `plugins\TntdRpgBridge\tntd_bridge_players.json` | **27 hồ sơ** · 9 hồ sơ XP>0 · **tổng 41 XP** · 3 hồ sơ có tướng (`Lục Nhĩ`, `Tôn Ngộ Không`, `Đường Tam Tạng`) |
| `plugins\AuthMe\authme.db` | **24 tài khoản** |
| `plugins\Essentials\warps` | **0 warp** |
| `world\playerdata` | 45 tệp |

### 2.6 Mã nguồn mod cũ (nguồn thiết kế)
`PROJECTS\ThieuNienTayDu` — **216 tệp Java · 40.160 dòng** (mod Fabric trước P21; giữ làm nguồn tham chiếu tướng/tu luyện/kỹ năng/GUI/palette/glyph).
Khác: `PROJECTS\TntdBackup`, `ARCHIVE_20261220` (907,6 MB), `RELEASES` (10 JAR mod cũ P13).

### 2.7 Phân bố dung lượng workspace

| Thư mục | Tệp | Dung lượng |
|---|---|---|
| `STAGING` | 9.192 | 1.315,2 MB |
| `ARCHIVE_20261220` | 3.753 | 907,6 MB |
| `SERVER_PAPER` | 3.654 | 863,3 MB |
| `BACKUPS` | 3.714 | 499,9 MB |
| `PROJECTS` | 1.662 | 483,6 MB |
| `TEST_RESULTS` | 448 | 164,0 MB |
| `DOCUMENTATION` | 113 | 1,9 MB |
| `LOGS` | 244 | 1,7 MB |
| `SCRIPTS` | 32 | 1 MB |
| `RESOURCEPACKS` | **0** | 0 |
| `WORLDS` | 1 | 0 |

---

## PHẦN 3 — LỊCH SỬ PHÁT TRIỂN (quá trình từ đầu tới nay)

### 3.1 Thời kỳ **mod Fabric** (trước P21 — 2026-12-17 → 12-20)

Đây là giai đoạn dự án làm **mod Fabric** cho Minecraft client. Nguồn còn giữ tại `PROJECTS\ThieuNienTayDu` (216 tệp Java, 40.160 dòng) và `ARCHIVE_20261220` (907,6 MB) + `RELEASES` (10 JAR).

| Mốc | Nội dung | Bằng chứng |
|---|---|---|
| P0–P4 | Nền mod: tướng, kỹ năng, tu luyện, GUI, HUD | `PROMPT1_AUDIT_AND_FIX_REPORT.md`, `PROMPT2_AUDIT_FIX_QA_REPORT.md`, `PROMPT3_RESUME_VISUAL_QA.md` |
| P6–P9 | GUI/visual + QA + sửa xung đột tên lệnh | `WAVE_P6_GUI_VISUAL_AND_GAMETEST_FIX.md` (18,9 KB), `WAVE_P8_COMMAND_COLLISION.md`, `WAVE_P9_SERVER_POLISH.md` |
| P12–P13 | VFX/GUI/NPC + hardening NPC | `WAVE_P12_VFX_GUI_NPC_REPORT.md`, `TNTD_P13_STAGE_1_2_FINAL_REPORT.md` |
| P15–P19 | VFX polish, first-person VFX, 500 mục ý tưởng | `P15_100_VAN_DE_va_Y_TUONG.md`, `P17_500_MUC_TONG.md` (**941 KB**), `P18_BAO_CAO.md`, `P19_DANH_GIA_VA_Y_TUONG.md` |
| P20 | VFX first-person | `P20_VFX_FIRSTPERSON_BAO_CAO.md` |
| Nghiệm thu | **200 tiêu chí** kiểm định | `TNTD_200_CRITERIA_MASTER_AUDIT_AND_EXECUTION_PLAN_2026.md` (**72 KB**) — 85 DONE / 25 PARTIAL / 31 NOT TESTED / 51 NOT STARTED / 8 OWNER |

### 3.2 **Bước ngoặt P21** (2026-12-23) — chuyển sang server Paper

Quyết định D01: **dừng làm mod Fabric, chuyển hướng sang server Paper 1.21.11** (không bắt buộc người chơi cài mod).

| Hạng mục | Ghi chú | Bằng chứng |
|---|---|---|
| Audit baseline Paper | 22 plugin, tìm lỗi | `P21_BASELINE_AUDIT.md` (8,5 KB), `P21_PAPER_SERVER_BAO_CAO.md` (11,6 KB) |
| **P22** Paper RPG full pass | 23 plugin enable, 40 skill, 6 nhóm LuckPerms, region spawn, BlueMap, chat/MOTD | `P22_PAPER_RPG_BAO_CAO.md` (13,8 KB) |
| 8 lỗi thật đã sửa P22 | `start.bat` gọi java theo PATH; BlueMap thiếu EULA; WorldGuard chưa chặn spawn; LuckPerms rỗng; `PARTICLERAIN` sai cú pháp; thiếu tiền ban đầu (`starting-balance: 100`); chat không prefix; thiếu `/chieu` | chi tiết §2 báo cáo P22 |
| **P23.0** Documentation Governance | 76 file, SHA-256 khớp 76/76; cây 00–14 + 90_ARCHIVE | `P23_DOC_REORG_REPORT.md`, `LOGS\DOC_REORG_MOVES.csv` |
| **P23.1** Baseline audit | `P23_BASELINE_AUDIT.md` | – |
| **P23.2** XpEngine | TntdRpgBridge **1.2.0** + `XpEngine.java`; GriefPrevention `LoginCooldownSeconds` 60→3; dọn plugin retired | `P23_2_XP_ENGINE_REPORT.md` (3 KB) |
| **P23.3b** Move workspace + cleanup | Chuyển workspace từ `PrismLauncher\instances\...` → Desktop local; 64.301 tệp/5,53 GB verify khớp; dọn 9.122 tệp/824 MB; sửa đường dẫn cũ trong 7 script; `paper_console.ps1` Java 25 + xả BOM | `P23_3B_WORKSPACE_MOVE_AND_CLEANUP_20261223.md` (13,8 KB) |
| **P23.3-A** Reset prep + XP test | Khảo sát 812 tệp; phép thử XP; phát hiện 3 lỗi/lệch | `P23_3A_..._20261224_072933.md` (28,8 KB) |
| **P23.4-A** Bản đồ | Tải datapack MIT `mcs` (145 structure); cài vào bản chính | `P23_4A_..._20261224_073419.md`, `P23_4A_MAP_INSTALL...` |
| **P23.4-B** Tích hợp gameplay | Ma trận 25 hook plugin; kiểm kê lệnh | `P23_4B_GAMEPLAY_INTEGRATION...`, `P23_4B_PLUGIN_CONNECTION_AUDIT...` |
| **P23.4-C** Design Lab | 1.000 ý tưởng · 300.000 câu hỏi · 100 kế hoạch · 100 phương pháp · 100 nhóm test · 40 VFX | `P23_4C_GAMEPLAY_DESIGN_LAB_REPORT...` (26,4 KB) |
| **P23.4-D → M** Cải tạo plugin (10 vòng) | 3 plugin tự viết: sửa lỗi, thêm tính năng, Việt hoá, sidebar, GUI, skill item | 10 báo cáo `P23_4D`…`P23_4M` |

### 3.3 Dòng thời gian nén (2026-12-24 — ngày làm nhiều nhất)

| Giờ | Mốc |
|---|---|
| 00:17–07:33 | P23.3-A: khảo sát dữ liệu + phép thử XP + phát hiện 3 lỗi |
| 07:34–07:38 | Báo cáo P23.4-A/B đầu |
| 08:23–08:29 | P23.4-C Design Lab |
| 08:32–08:35 | Kiểm kê kết nối plugin |
| 09:03 | Cài map `mcs` bản chính + 100 vòng verify |
| 11:23–12:10 | P23.4-D: sửa 3 lỗi, bridge 1.3.0 / PhongCore 1.2.0 |
| 12:33–12:55 | P23.4-E: PhongGuard 1.0.0 + 18 alias |
| 13:01–13:21 | P23.4-F: siết `paper-global`, PAPI expansion, PhongGuard 1.1.0 |
| 13:58–14:33 | P23.4-G: Việt hoá GriefPrevention 232/235 |
| 14:43–15:19 | P23.4-H: style PhongAuth |
| 15:32–15:55 | P23.4-I: bỏ 18 alias `/phong…` |
| 16:17–16:24 | P23.4-J: palette, glyph, SkillItems chuột phải, map bản chính |
| 16:59–17:17 | P23.4-K: RGB 7 màu + GUI 27 ô |
| 18:27–19:17 | P23.4-L: small-caps toàn bộ (PhongCore 1.5.1) |
| 19:51–20:10 | P23.4-M: sidebar chia mục (PhongCore 1.6.0) |
| 20:57–21:01 | Báo cáo tổng P23 |
| 22:24–22:28 | Báo cáo tổng toàn dự án (tệp này) |

---

## PHẦN 4 — ĐÃ CÓ GÌ (trạng thái từng hệ thống)

### 4.1 IMPLEMENTED — chạy được, có bằng chứng

| Hạng mục | Trạng thái | Bằng chứng |
|---|---|---|
| Paper 1.21.11 build 133 + Java 25.0.4 | ✅ | `paper-1.21.11-133.jar`, `start.bat` |
| 24 plugin load | ✅ | log boot `Done (…s)` |
| TntdRpgBridge 1.4.0 — 10 tướng × 4 chiêu | ✅ | `/chontuong`, `/chieu`, 40/40 skill ID khớp `tntd_skills.yml` |
| XpEngine — quái +3, thú +1, boss +100, vận động +1/30s | ✅ | test T07/T09b PASS (bản sao) |
| Vùng an toàn chặn XP (`isInSafeZone`) | ✅ (đã sửa P23.4-D) | T08 trong vùng: không cộng XP |
| 40 skill MythicMobs (`tntd_skills.yml`) | ✅ | `Loaded 43 skills` (40 TNTD + 3 Example) |
| Skill bằng chuột phải (4 Linh Bài) | ✅ | `SkillItems.java`; test bot PASS |
| Sidebar chia mục Player/Server, RGB 7 màu, small-caps | ✅ | ảnh chữ thật từ bot |
| GUI chest menu 27 ô `/menu` | ✅ | bot mở WINDOW 63 slot, click hoạt động |
| `/tuvi`, `/tuvi top`, `/chontuong`, `/chieu`, `/hoso`, `/menu`, `/tntdguard` | ✅ | test bản sao/bản chính |
| PlaceholderAPI expansion `tntd` | ✅ | `papi parse XpBot01` → `1\|Phàm\|15\|Phàm (Bậc 1) · 15 XP` |
| PhongGuard chống bot/spam/crash | ✅ | `/tntdguard status` |
| LuckPerms 6 nhóm + WorldGuard `tntd_spawn` | ✅ | `p22_perms.json.json.gz`, `regions.yml` |
| BlueMap port 8100 | ✅ | log boot |
| Chat/MOTD thương hiệu `[TNTD]` | ✅ | `Essentials\config.yml`, `motd.txt` |
| GriefPrevention Việt hoá 232/235 | ✅ | chat bot thật |
| AuthMe messages style PhongAuth | ✅ | `[PhongAuth] Vui lòng gõ /register …`, `✔ Đăng nhập thành công!` |
| Datapack MIT `mcs` 145 structure | ✅ cài bản chính | `world\datapacks\mcs` |
| Design Lab 1.000 ý tưởng / 300.000 câu hỏi / 100 kế hoạch / 100 phương pháp | ✅ | `STAGING\P23_4C_DESIGN_LAB_20261224_074914\` |
| 40 hồ sơ VFX (từ `tntd_skills.yml` thật) | ✅ (thiết kế) | `lib\vfx_catalog.md` 34 KB |
| Ma trận 25 hook plugin | ✅ | `P23_4B_PLUGIN_CONNECTION_AUDIT…` |

### 4.2 PARTIAL — có một phần

| Hạng mục | Thiếu gì |
|---|---|
| Economy | EssentialsX qua Vault (`starting-balance: 100`) — chưa có tiền tệ cao cấp, chưa bật economy-log |
| Quests | Plugin enable, bật `vi-VN` nhưng **chưa nhập quest thật** (97 file mặc định) |
| RPG lưu dữ liệu | Có tướng + 40 chiêu + 9 bậc nhưng **chưa lưu DB chuẩn** — chỉ JSON tạm |
| Anti-cheat | GrimAC raw — đang spam alert `failed TickTimer/Simulation`; chưa cấu hình lại |
| Việt hoá | Còn ItemEdit (1.438 dòng), EssentialsX (trong JAR), MythicMobs (chỉ en-us), GriefPrevention Notes (60 dòng admin) |
| Bản đồ | Đã cài datapack nhưng **chưa đặt công trình nào** vào world, chưa có warp |
| Sidebar/GUI client test | Test bằng bot (mineflayer), **chưa test bằng client vanilla thật** có ảnh chụp |
| Resource pack | Chưa có (thư mục rỗng) |
| Load test đa người | Chưa chạy |

### 4.3 NOT STARTED / NOT TESTED

| Hạng mục | Trạng thái |
|---|---|
| Hub + 5 vùng (Hoa Quả Sơn, Thiên Đình, Địa Phủ, Long Cung, Tây Thiên) | NOT STARTED |
| Arena, dungeon | NOT STARTED |
| NPC `A_PhongVN` + model BetterModel | NOT STARTED |
| Resource pack (bắt buộc theo charter) | NOT STARTED |
| PhongCraft (27+ nguyên liệu) · PhongEnchant · PhongRTP · Trade escrow · Nickname shop | NOT STARTED |
| BotHelper / BotAdmin AI / Gemini | NOT STARTED (có ActionRegistry nền) |
| Discord + website + dashboard | NOT STARTED |
| Event system, player progress AI | NOT STARTED |
| `/phongadmin` GUI quản trị | NOT STARTED |
| AntiLog / AntiCrash đầy đủ / ClearLag | NOT STARTED (PhongGuard mới cơ bản) |
| VFX thực thi (particle) cho 40 skill | NOT STARTED (mới thiết kế) |
| Load test 10–30 người | NOT STARTED |
| Client test in-game (login, GUI, boss, quest, craft, trade) | NOT TESTED |
| Reset dữ liệu người chơi | **BLOCKED** — chờ xác nhận phạm vi |
| Warp | **0 warp** |
| 5 vùng Tây Du trong world | **BLOCKED** — cần chốt toạ độ |

---

## PHẦN 5 — LỖI ĐANG TỒN TẠI (ghi trung thực)

| # | Vấn đề | Ảnh hưởng | Cách sửa (cần duyệt) |
|---|---|---|---|
| 1 | **`difficulty` world = PEACEFUL** (`level.dat` byte 0) dù `server.properties` = normal | Không có quái tự nhiên → nhánh giết quái không xảy ra được | `/difficulty normal` + `save-all` |
| 2 | **`restart-on-crash: true`** trong `spigot.yml` | Server tự bật lại sau `stop`, gây khó kiểm soát | Sửa thành `false` |
| 3 | **online-mode=false + whitelist=false + rate-limit=0** | Chỉ chơi LAN; mở Internet sẽ nguy hiểm (D11) | Bật `online-mode=true` HOẶC whitelist + `prevent-proxy-connections` |
| 4 | GrimAC spam alert cho người chơi thật | Log nhiều, có thể kick nhầm | Cấu hình lại GrimAC |
| 5 | Chưa có backup tự động định kỳ | Mất dữ liệu nếu sự cố | Task Scheduler sao chép world + plugins |
| 6 | **A_PhongVN chưa có nhóm `owner`** (primary = `default`; owner là `truong12345`) | Quyền quản trị hạn chế | Chủ server quyết: `lp user A_PhongVN parent add owner` |
| 7 | A_PhongVN bị AuthMe "Wrong password!" (4 lần 21:13–21:35) | Không đăng nhập được | Chủ server khôi phục mật khẩu |
| 8 | Ổ C trống ~21,8 GB; RAM trống 2,07 GB lúc đo | Xmx4G có thể căng khi đông | Theo dõi, load test sau |
| 9 | Workspace ở Desktop local (OneDrive hiển thị) | Có thể bị sync nếu bật lại OneDrive | Không bật sync Desktop |
| 10 | Datapack `mcs` sinh 8 dòng lỗi advancement/function khi boot | Không chặn, chỉ log | Đã chỉ chép `structure/` |

---

## PHẦN 6 — CẦN GÌ (danh sách quyết định)

### 6.1 Việc cần CHỦ SERVER quyết định ngay

| # | Việc | Đề xuất kỹ thuật |
|---|---|---|
| 1 | **Tắt `restart-on-crash`** trong `spigot.yml` | Đồng ý — sửa 1 dòng `true` → `false` |
| 2 | **Đặt `/difficulty normal`** cho bản chính | Đồng ý — `/difficulty normal` + `save-all` |
| 3 | **Phạm vi reset dữ liệu người chơi** (nhóm A–H) | Chủ server chọn nhóm cụ thể (P23.3-A §8.1); chưa xoá gì |
| 4 | **Toạ độ đặt 5 vùng + hub** | Đề xuất Hoa Quả Sơn `(-600, 120, -600)`; các vùng cách ≥ 500 block |
| 5 | **Duyệt danh mục warp** (hiện 0 warp) | `/setwarp` sau khi có công trình thật |
| 6 | **Cấp nhóm `owner`** cho A_PhongVN? + **khôi phục mật khẩu AuthMe** | Chủ server tự quyết |
| 7 | **Thay GrimAC bằng `lightning-grim-anticheat`** (GPL-3.0, miễn phí)? | Đề xuất xem xét thay vì Vulcan (trả phí) |
| 8 | **Cài thêm `AntiXrayOP` (MIT) + `carrageis-antixray` (GPL-3.0)**? | Nếu duyệt, cài bản sao trước |
| 9 | **Dịch ItemEdit `en.yml`** (1.438 dòng)? | Làm được nếu anh muốn |
| 10 | **Tạo resource pack** (bắt buộc theo charter)? | `RESOURCEPACKS\` đang rỗng — đề xuất pack gốc 1.21 (font + icon skill + GUI) |
| 11 | **Dựng bản thử VFX** 1–2 chiêu + test client thật? | Có 40 hồ sơ thiết kế sẵn |
| 12 | **Mở Internet**? | Theo D11: chưa mở; nếu mở phải bật online-mode hoặc whitelist + chống proxy |
| 13 | **Chọn 1 lô từ 100 kế hoạch Design Lab** | Gợi ý rủi ro thấp: `PLAN-002`, `PLAN-008`, `PLAN-062` |
| 14 | **Tạo backup tự động định kỳ**? | Đề xuất scheduled task |

### 6.2 Điều KHÔNG THỂ làm (bằng chứng đã kiểm)

| Yêu cầu | Lý do |
|---|---|
| Đổi `AuthMe-6.1.0.jar` → `PhongAuth.jar` | AuthMe là **GPL-3.0**; sửa bytecode + plugin.yml tác giả khác = vi phạm bản quyền. Đã làm cách đúng: đổi lệnh/thông điệp |
| "Copy plugin người khác làm bản quyền riêng" | Dịch ngược JAR = vi phạm bản quyền — không làm |
| Cải tạo 21 plugin bên thứ ba (code) | Chỉ có JAR biên dịch, không có source; đã làm phần được phép: sửa **cấu hình + thông điệp** |
| GrimAC → Vulcan | Vulcan **trả phí**: Modrinth không có, `vulcananticheat.com` DNS fail, spigotmc 403 |
| Thêm 30 plugin mới | Khảo sát 12+ truy vấn Modrinth: không có 30 plugin miễn phí + đúng giấy phép + 1.21.11 |
| MythicMobs / EssentialsX tiếng Việt | Message nằm trong JAR (chỉ en-us) |
| Tải map từ PlanetMinecraft/CurseForge | Bị chặn HTTP 403 khi truy cập bằng script |

### 6.3 Lộ trình (`MASTER_ROADMAP.md`)

| Giai đoạn | Nội dung | Trạng thái |
|---|---|---|
| 0 — Nền | Paper + 23 plugin + PhongCore + bridge + 40 chiêu + LuckPerms + WorldGuard + Docs | IMPLEMENTED phần lớn |
| 1 — Lõi RPG & thế giới nền | `/phongadmin`, lưu hồ sơ chuẩn, hub + 5 realm, quest + boss đầu, resource pack, client test | PROPOSED / BLOCKED |
| 2 — Hệ thống sâu | PhongCraft, PhongEnchant, Trade escrow, PhongRTP, nickname shop, item 3D | PROPOSED |
| 3 — Bảo mật & vận hành | PhongAntiCheat, AntiLog/AntiCrash/ClearLag/AntiBot, owner identity, backup định kỳ, auth Internet | PROPOSED / BLOCKED |
| 4 — AI & Cộng đồng | BotHelper, BotAdmin + Gemini, player progress AI, event system, Discord/website/dashboard | PROPOSED |
| 5 — QA & mở rộng 4–5 năm | Load test 10–30 người, 5 năm nội dung | NOT TESTED / PROPOSED |

### 6.4 Bước tiếp theo đề xuất (thứ tự ưu tiên)

1. Tắt `restart-on-crash` → server không tự bật lại sau `stop`.
2. `/difficulty normal` + `save-all` → kiểm `level.dat` Difficulty=1.
3. Chốt phạm vi reset → backup manifest SHA-256 → apply → test T03/T04.
4. Chốt toạ độ → đặt 5 vùng bằng `place structure` trên bản sao trước.
5. Duyệt danh mục warp → `/setwarp`.
6. Duyệt 2 plugin anti-xray → cài bản sao, test.
7. Tạo resource pack gốc 1.21.
8. Dịch ItemEdit 1.438 dòng.
9. Cấu hình lại GrimAC (bớt spam alert).
10. Tạo task backup định kỳ.

---

## PHẦN 7 — TÀI LIỆU & BÁO CÁO (đường dẫn tuyệt đối)

### 7.1 Tài liệu điều hành (`DOCUMENTATION\00_PROJECT_CONTROL\`)

| Tệp | Byte | Vai trò |
|---|---|---|
| `MASTER_PROJECT_STATUS.md` | 17.360 | **nguồn trạng thái duy nhất** (D09) |
| `CURRENT_PRIORITIES.md` | 12.975 | ưu tiên hiện tại |
| `RESUME_STATE.md` | 11.040 | điểm tiếp tục |
| `CHANGELOG_MASTER.md` | 19.733 | lịch sử thay đổi |
| `DECISION_REGISTER.md` | 1.566 | 15 quyết định LOCKED |
| `MASTER_ROADMAP.md` | 2.967 | lộ trình 4–5 năm |
| `PROJECT_CHARTER.md` | 1.924 | hiến chương dự án |
| `OPEN_BLOCKER_REGISTER.md` | 9.981 | blocker có bằng chứng |
| `QUALITY_SCORECARD.md` | 10.560 | điểm chất lượng |
| `NEXT_ACTION.md` | 60.613 | hành động kế tiếp |
| `P23_3B_HANDOVER_STATUS.md` | 3.499 | bàn giao P23.3b |

### 7.2 Cây tài liệu `DOCUMENTATION\` (113 tệp, 1,9 MB)

| Thư mục | Tệp | Nội dung chính |
|---|---|---|
| `00_PROJECT_CONTROL` | 16 | điều hành dự án |
| `01_AUDIT_REPORTS` | 46 | audit P6–P23 + 1 incident report |
| `02_ARCHITECTURE` | 1 | `MASTER_ARCHITECTURE.md` |
| `03_GAME_DESIGN` | 9 | TEAM_SYSTEM, ECONOMY_TRADE, CULTIVATION_RANKS, HELP_CENTER, RACE_SYSTEM, PERMISSION_MATRIX, DATAPACK_DESIGN, NPC_PERSISTENCE, VANILLA_GUI |
| `04_WORLD_BUILDING` | 1 | `WORLDEDIT_HUB_AND_REALM_PLAYBOOK_V2.md` |
| `05_PLUGIN_SYSTEM` | 6 | `COMMAND_REFERENCE.md` + 5 manifest CSV |
| `06_AI_AND_AUTOMATION` | 1 | `AI_PROVIDER_MATRIX.md` |
| `07_WEBSITE_AND_DISCORD` | 0 | *(trống)* |
| `08_OPERATIONS` | 2 | hướng dẫn Radmin, deployment |
| `09_SECURITY` | 1 | `TNTD_SENTINEL_SECURITY.md` |
| `10_QA_AND_TESTING` | 3 | VANILLA_GUI_TEST, NPC_REGRESSION, NPC_STABLE_ID |
| `11_RELEASES_AND_VERSIONS` | 0 | *(trống)* |
| `12_REFERENCE_LIBRARY` | 0 | *(trống)* |
| `13_REPORTS` | 19 | 18 báo cáo P23 + báo cáo này |
| `14_TEMPLATES` | 3 | template incident/phase/QA |
| `90_ARCHIVE` | 4 | EXECUTION_TIMELINE, PROMPT4_PROGRESS, QUALITY_GATE_HISTORY, ROADMAP_P9 |
| `FILE_CATALOG.csv` | – | **112 dòng** (header + P001…P111) |

### 7.3 Báo cáo P23 (`DOCUMENTATION\13_REPORTS\`)

| Tệp | Byte | SHA-256 (rút gọn) |
|---|---|---|
| `P23_3A_PLAYER_DATA_RESET_XP_VALIDATION_REPORT_20261224_072933.md` | 28.825 | `0CE379C0…885649` |
| `P23_3B_WORKSPACE_MOVE_AND_CLEANUP_20261223.md` | 13.788 | `F318677C…25EB8A0` |
| `P23_4A_WORLD_IMPORT_WARP_REPORT_20261224_073419.md` | 9.853 | `EADE0DC2…800BCD5` |
| `P23_4A_MAP_INSTALL_AND_100ROUND_VERIFY_20261224_090356.md` | 8.434 | `133DD80E…0C4E2A` |
| `P23_4B_GAMEPLAY_INTEGRATION_REPORT_20261224_073631.md` | 13.752 | `F28F0C39…C6847B1` |
| `P23_4B_PLUGIN_CONNECTION_AUDIT_20261224_083326.md` | 11.553 | `826F5AD5…957FB5` |
| `P23_4C_GAMEPLAY_DESIGN_LAB_REPORT_20261224_082317.md` | 26.351 | `3AE8A6B3…46FE6E` |
| `P23_4D_PLUGIN_MODERNIZE_20261224_120710.md` | 12.181 | `AB61F042…D494CF7` |
| `P23_4E_PHONG_REBRAND_ANTIBOT_20261224_125317.md` | 9.811 | `AAC4E78D…ED80436` |
| `P23_4F_HARDEN_AND_PLACEHOLDER_20261224_132048.md` | 6.309 | `F481CB82…D264BF1` |
| `P23_4G_VIET_MSG_20261224_143152.md` | 8.961 | `60275AC4…F3CA4434` |
| `P23_4H_PHONGAUTH_STYLE_20261224_150000.md` | 7.834 | `3F79C657…7ADABEBA` |
| `P23_4I_REMOVE_PHONG_FROM_COMMANDS_20261224_155348.md` | 5.892 | `49D263F3…D68C2BF9` |
| `P23_4J_SIDEBAR_SKILLITEM_MAP_20261224_162405.md` | 6.377 | `F60E0B3E…E412C5FC00` |
| `P23_4K_SIDEBAR_RGB_MENU_GUI_20261224_171631.md` | 5.988 | `758F5BDF…E37907776` |
| `P23_4L_SIDEBAR_SMALLCAPS_ALL_20261224_191751.md` | 2.094 | `E887AC70…6E0E2493` |
| `P23_4M_SIDEBAR_SECTIONS_20261224_201049.md` | 3.815 | `AFC29C02…827CFFDF` |
| `P23_MASTER_FULL_REPORT_20261224_210152.md` | 45.827 | `BD995FB5…E0B4AF441` |
| **`TNTD_MASTER_PROJECT_COMPLETE_20261224_222821.md`** | *(tệp này)* | – |

### 7.4 Backup chính (đường dẫn tuyệt đối)

| Thư mục | Tệp |
|---|---|
| `BACKUPS\P23_4C_DESIGN_LAB_20261224-082112\` | 6 |
| `BACKUPS\P23_4D_PLUGIN_MODERNIZE_20261224-112326\` | 17 |
| `BACKUPS\P23_4E_PHONG_REBRAND_20261224-123356\` | 7 |
| `BACKUPS\P23_4F_HARDEN_20261224-130112\` | 7 |
| `BACKUPS\P23_4G_VIET_MSG_20261224-135818\` | 3 |
| `BACKUPS\P23_4H_PHONGAUTH_STYLE_20261224-144323\` | 2 |
| `BACKUPS\P23_4I_REMOVE_PHONG_CMD_20261224-153257\` | 7 |
| `BACKUPS\P23_4L_SIDEBAR_ALLCAPS_20261224-182723\` | 3 |
| `BACKUPS\P23_4M_SIDEBAR_SECTIONS_20261224-195145\` | 4 |
| `BACKUPS\P23_3B_WORKSPACE_MOVE_20261223\` | PRE + CLEANUP |
| `BACKUPS\P22_PAPER_AUDIT_20261223\` | 343 + manifest |
| `BACKUPS\WORLDS\P22_PRE_BUILD_20261223\world` | 96 tệp / 68,9 MB |

### 7.5 Thư viện Design Lab

`STAGING\P23_4C_DESIGN_LAB_20261224_074914\`
- `INDEX_LIBRARY.md`, `lib\artifacts.json`, `lib\evidence.json`
- `lib\ideas.jsonl` (**1.000**), `lib\questions_Q.jsonl` / `_D` / `_E` (**100.000** mỗi bộ)
- `lib\plans.jsonl` (**100**), `lib\methods.jsonl` + `methods_scored.jsonl` (**100**)
- `lib\tests.jsonl` (**100 nhóm / 1.000 trường hợp**), `lib\vfx_catalog.md` + `.jsonl` (**40**)
- `lib\verify_loop.log` (100 vòng PASS)

### 7.6 Bộ công cụ dùng được (`SCRIPTS\`)

`p23_3a_inventory.py` · `p23_3a_console_send.ps1` · `p23_3a_xp_scenario.ps1` · `p23_3a_t09_activity.ps1` · `p23_3a_t09b_walk.ps1` · `p23_4d_build_bridge.ps1` · `p23_4d_build_phongcore.ps1` · `p23_4e_build_guard.ps1` · `p23_4g_apply_gp.py` · `p23_4h_phongauth_style.py` · `p23_4i_fix_cmd_names.py` · `paper_console.ps1` · `p23_3b_cleanup.py` · `p23_3b_fix_old_paths.py`

Bản sao test: `STAGING\P23_3A_TESTCOPY_20261224\SERVER_PAPER_TEST` (port **25577**)
Client bot: `STAGING\P23_3A_TESTCLIENT_20261224` (mineflayer 4.39.1, node `E:\node.exe`)

---

## PHẦN 8 — KẾT LUẬN

**Đã làm được trong toàn dự án (tính tới 2026-12-24 22:28):**
- Nền server Paper 1.21.11 + Java 25 chạy ổn định, 24 plugin, boot `Done`.
- 3 plugin tự viết (TntdRpgBridge 1.4.0, PhongCore 1.6.0, PhongGuard 1.1.0) — đã sửa 3 lỗi thật, thêm skill chuột phải, sidebar chia mục RGB 7 màu, GUI 27 ô, PAPI expansion.
- XpEngine đã kiểm chứng thật: giết quái +3, vận động +1, vùng an toàn chặn XP.
- Datapack MIT `mcs` 145 structure đã cài.
- Design Lab: 1.000 ý tưởng · 300.000 câu hỏi · 100 kế hoạch · 100 phương pháp · 100 nhóm test.
- Việt hoá: GriefPrevention 232/235, AuthMe style PhongAuth, Quests `vi-VN`, AuraSkills `vi`.
- Chống bot: PhongGuard + siết `paper-global.yml`.
- 19 báo cáo Markdown trên ổ đĩa, `FILE_CATALOG.csv` 112 dòng, backup đầy đủ SHA-256.

**Chưa có / còn thiếu:**
- World nội dung (hub + 5 vùng) — chỉ mới có datapack, **chưa đặt công trình nào**.
- Warp: **0**.
- Resource pack: **rỗng** (bắt buộc theo charter).
- Quest thật trong Quests: chưa nhập (97 file mặc định).
- VFX thực thi (mới 40 hồ sơ thiết kế).
- Client test thật (mới bot mineflayer).
- Reset dữ liệu người chơi: **BLOCKED** (chưa xoá gì).
- `/phongadmin`, PhongCraft, PhongEnchant, PhongRTP, Trade escrow, AI, Discord/website: NOT STARTED.
- `difficulty` = PEACEFUL; `restart-on-crash: true`; online-mode=false.

**Cần chủ server quyết:** 14 việc trong Phần 6.1, ưu tiên 4 việc đầu (tắt restart-on-crash, difficulty normal, phạm vi reset, toạ độ 5 vùng).

**Trạng thái server cuối:** TẮT (`java=0`, port 25565/25577 trống) · store 27 hồ sơ (`F71B3829…DC574`) · `world\datapacks`: `bukkit`, `mcs` · `world` 73,3 MB · Ổ C trống 21,82 GB.

---

**Hết báo cáo tổng hợp toàn dự án.**
**Mọi số liệu có bằng chứng tệp/log/artifact trên ổ đĩa. Không tuyên bố PASS cho phần chưa chạy.**





