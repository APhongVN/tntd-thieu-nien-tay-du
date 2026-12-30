# P23 — BÁO CÁO TỔNG HỢP ĐẦY ĐỦ (P23.3-A → P23.4-M)

**Dự án:** THIẾU NIÊN TÂY DU — || WindyzPhong ||
**Tác giả plugin:** A_PhongVN
**Ngày lập báo cáo:** 2026-12-24 21:01:52
**Phạm vi:** toàn bộ công việc đã thực hiện trong chuỗi phiên P23 (P23.3-A, P23.4-A → P23.4-M)
**Nguyên tắc:** chỉ ghi kết quả đã chạy thật; mục chưa chạy ghi NOT TESTED / BLOCKED kèm lý do.

---

## 1. TÓM TẮT ĐIỀU HÀNH

| Nhóm việc | Trạng thái | Ghi chú |
|---|---|---|
| Khảo sát dữ liệu người chơi (reset prep) | **DONE** | 23–27 hồ sơ, 812 tệp liệt kê, 208 tệp chứa UUID |
| Reset dữ liệu người chơi | **BLOCKED** | chưa có xác nhận phạm vi của chủ server → **không xoá gì** |
| Kiểm chứng nguồn XP (giết quái) | **TESTED — PASS** | bot giết husk → `✦ Tu vi: 14/100 · kill HUSK +3` |
| Kiểm chứng XP vận động | **TESTED — PASS** | +1 khi bot đi bộ |
| Vùng an toàn chặn XP | **FAIL → ĐÃ SỬA → PASS** | lỗi `isInSafeZone()`; sửa ở bridge 1.3.0 |
| Bản đồ quy mô lớn (P23.4-A) | **PARTIAL** | datapack MIT `mcs` 145 structure **đã cài vào bản chính**; warp: 0 |
| Thư viện ý tưởng gameplay (P23.4-C) | **DONE** | 1.000 ý tưởng · 300.000 câu hỏi · 100 kế hoạch · 100 phương pháp · 100 nhóm test |
| Hiện đại hoá plugin tự viết (P23.4-D→M) | **DONE** | 3 plugin: TntdRpgBridge, PhongCore, PhongGuard |
| Việt hoá thông điệp | **PARTIAL** | GriefPrevention 232/235, AuthMe (style PhongAuth), Quests/AuraSkills bật `vi` |
| Chống bot / anti-crash / anti-spam | **DONE (plugin tự viết)** | PhongGuard 1.1.0 + siết `paper-global.yml` |
| Sidebar / Tab / GUI | **DONE** | sidebar chia mục Player–Server, RGB 7 màu, small-caps toàn bộ; GUI chest 27 ô `/menu` |
| Skill click chuột phải | **DONE** | `SkillItems.java` — 4 "Linh Bài" ô 1–4, chuột phải để dùng chiêu |
| Thêm 30 plugin mới | **KHÔNG LÀM ĐƯỢC** | không có 30 plugin miễn phí + đúng giấy phép + 1.21.11 |
| GrimAC → Vulcan | **KHÔNG LÀM ĐƯỢC** | Vulcan là plugin **trả phí**, không có bản miễn phí |
| Đổi `AuthMe.jar` → `PhongAuth.jar` | **KHÔNG LÀM ĐƯỢC** | AuthMe **GPL-3.0**; chỉ đổi được lệnh/thông điệp (đã làm) |
| Resource pack | **CHƯA LÀM** | thư mục `RESOURCEPACKS\` rỗng |
| VFX skill dựng thử | **CHƯA LÀM** | mới có 40 hồ sơ thiết kế, chưa dựng bản thử |

**Trạng thái server cuối (đo 2026-12-24 20:57–21:00):**
`java=0` · port 25565 trống · port 25577 trống · `spigot.yml restart-on-crash: true` (còn)
Bridge store: **27 hồ sơ**, 9 hồ sơ XP>0, tổng 41 XP, SHA-256 `F71B382934D77656EC4C50314100EEC9BC670E69E8D25D6E131DC397B72DC574`
`world\datapacks`: **`bukkit`, `mcs`** (145 tệp) · Difficulty trong `level.dat` = **0 (PEACEFUL)** dù `server.properties difficulty=normal`

---

## 2. BASELINE MÔI TRƯỜNG (đã xác minh, không suy đoán)

| Hạng mục | Giá trị | Bằng chứng |
|---|---|---|
| Workspace | `C:\Users\ASUS\Desktop\TNTD_WORKSPACE` | P23.3b đã chuyển |
| Server | `...\TNTD_WORKSPACE\SERVER_PAPER` | `start.bat` có `cd /d "%~dp0"` |
| Paper | 1.21.11 build 133 | `paper-1.21.11-133.jar` 54.844.192 B |
| Java | 25.0.4 LTS | `C:\Program Files\Java\jdk-25.0.4` |
| Client người chơi | vanilla | theo yêu cầu chủ server |
| Bridge ban đầu | TntdRpgBridge **1.2.0** SHA `FD13EFD0…A45E` | `plugin.yml` trong JAR |
| Bridge hiện tại | **1.4.0** SHA `C4B39BFE1426B8BC6DF792A7F454CC2E09E56EEFDD34C1EA15D411933367A3FE` | `plugins\TntdRpgBridge-1.4.0.jar` |
| PhongCore hiện tại | **1.6.0** SHA `6B2310790A483D448A89F13E1DA5D4E860F35FF4E4E4EE31F03C75B774958B8F` | `plugins\PhongCore-1.6.0.jar` |
| PhongGuard hiện tại | **1.1.0** SHA `EEED8B7E2C22536AED56C5B2A2CB925C463952530039DF04DF2CE1F419335503` | `plugins\PhongGuard-1.1.0.jar` |
| Tổng plugin JAR | **24** JAR (21 bên thứ ba + 3 tự viết) | `plugins\*.jar` |
| Thư mục world | `world`, `world_nether`, `world_the_end` | `server.properties` |
| Region bảo vệ | WorldGuard `tntd_spawn` min(-40,60,-40) max(40,200,40) | `regions.yml` |

**Bảng hằng số XP trong `XpEngine.java` (đọc từ source, dòng 29–37):**

| Hằng số | Giá trị |
|---|---|
| `XP_MONSTER` | 3 |
| `XP_ANIMAL` | 1 |
| `XP_BOSS` | 100 |
| `XP_ACTIVITY` | 1 |
| `CAP_MONSTER_PER_MIN` | 40 XP/phút |
| `CAP_ANIMAL_PER_MIN` | 10 XP/phút |
| `CAP_BOSS_PER_MIN` | 300 XP/phút |
| `CAP_ACTIVITY_PER_HOUR` | 40 XP/giờ |

**Đính chính so với bàn giao trước:** `RANK_XP` và `RANK_NAMES` trong JAR **đều có 9 phần tử** (8 ngưỡng XP + 9 tên bậc). Bàn giao cũ ghi "8 ngưỡng" là không chính xác.



---

## 3. P23.3-A — KHẢO SÁT DỮ LIỆU NGƯỜI CHƠI, RESET & KIỂM CHỨNG XP

### 3.1 Bảng nguồn dữ liệu đã phân loại (Phase 1 — Discover)

| # | Đường dẫn | Plugin | Kiểu | Phạm vi | Hồ sơ | Phân loại |
|---|---|---|---|---|---|---|
| 1 | `plugins/TntdRpgBridge/tntd_bridge_players.json` | TntdRpgBridge | JSON tự viết | 1 file chung, key UUID | 22 | **TIẾN TRÌNH GAMEPLAY** |
| 2 | `world/playerdata/<uuid>.dat` | Vanilla | NBT | 1/UUID | 34 | TIẾN TRÌNH + VẬT PHẨM + VỊ TRÍ |
| 3 | `world/stats/<uuid>.json` | Vanilla | JSON | 1/UUID | 22 | TIẾN TRÌNH (bằng chứng) |
| 4 | `world/advancements/<uuid>.json` | Vanilla | JSON | 1/UUID | 22 | TIẾN TRÌNH |
| 5 | `plugins/Essentials/userdata/<uuid>.yml` | EssentialsX 2.22.1 | YAML | 1/UUID | 22 | **TIỀN + VỊ TRÍ** |
| 6 | `plugins/AuraSkills/userdata/<uuid>.yml` | AuraSkills 2.4.2 | YAML | 1/UUID | 21 | TIẾN TRÌNH |
| 7 | `plugins/Quests/data/<uuid>.yml` | Quests 5.3.2 | YAML | 1/UUID | 21 | TIẾN TRÌNH |
| 8 | `plugins/MythicMobs/data/players/<uuid>.json` | MythicMobs 5.14.0 | JSON | 1/UUID | 22 | TIẾN TRÌNH |
| 9 | `plugins/GriefPreventionData/PlayerData/<uuid>` | GriefPrevention 16.18.7 | binary | 1/UUID | 21 | TIẾN TRÌNH (đất) |
| 10 | `plugins/AuthMe/authme.db` | AuthMe 6.1.0-b2795 | SQLite | 1 bảng | 19 | **TÀI KHOẢN — NGOÀI PHẠM VI** |
| 11 | `plugins/LuckPerms/luckperms-h2-v2.mv.db` | LuckPerms 5.5.95 | H2 | dùng chung | – | **PHÂN QUYỀN — NGOÀI PHẠM VI** |
| 12 | `plugins/WorldGuard/worlds/*/regions.yml` | WorldGuard 7.0.17 | YAML | dùng chung | 1 | **VÙNG/CÔNG TRÌNH — NGOÀI PHẠM VI** |
| 13 | `plugins/CoreProtect/database.duckdb` | CoreProtect 25.0 | DuckDB 8,27 MB | dùng chung | – | BẰNG CHỨNG CÔNG TRÌNH |
| 14 | `plugins/GravesX/data/graves.data.mv.db` | GravesX | H2 | dùng chung | – | TIẾN TRÌNH (mộ) |
| 15 | `world/tntd_data/data_overworld.json` | mod Fabric legacy | JSON | chung, key UUID | 1 | **DI SẢN MOD-ERA — CHƯA RÕ** |
| 16 | `world/tntd_data/tntd_aura_stats.json` | mod Fabric legacy | JSON | chung | 1 | DI SẢN MOD-ERA |
| 17 | `world/modplayerdata/<uuid>.dat` | mod Fabric legacy | NBT | 1 | 1 | DI SẢN MOD-ERA |
| 18 | `world/ec_player_profiles/<uuid>.dat` | EssentialCommands legacy | binary | 1 | 1 | DI SẢN |
| 19 | `plugins/BetterModel/players` | BetterModel | binary | 1 | 1 | TRÌNH BÀY |
| 20 | `plugins/ItemEdit/database` | ItemEdit 4.0.2 | binary | – | 2 | CHƯA RÕ |

**Tổng số tệp có UUID liệt kê:** 812 tệp; **208 tệp chứa UUID** thực sự. Script `SCRIPTS\p23_3a_inventory.py` (14.018 B) sinh 4 CSV trong `TEST_RESULTS\P23_3A_20261224\`.

### 3.2 Ba phát hiện quan trọng

**(1) Difficulty world chính = PEACEFUL**
- `world\level.dat` đọc NBT: `Difficulty` byte = **0** (PEACEFUL); `server.properties` lại ghi `difficulty=normal`
- Hệ quả: **không có quái tự nhiên** → mọi người chơi `minecraft:killed` = 0 → nhánh giết quái **không thể xảy ra trên bản chính**
- Chưa sửa (cần chủ server duyệt)

**(2) LỖI CODE `isInSafeZone()`**
- Bridge 1.2.0 gọi `WorldGuardPlugin.getPlatform()` qua reflection — method **không tồn tại** ở WorldGuard 7.0.17 (đúng phải là `WorldGuard.getInstance().getPlatform()`)
- Hệ quả: hàm luôn `false` → **vùng an toàn không chặn XP**
- Bằng chứng: test T08 trên bản sao — bot **trong** vùng (39.5;142;0.5) giết husk **ngoài** vùng → vẫn **+3 XP** (2 lần: 21→24)
- **Đã sửa** ở bridge 1.3.0, test lại PASS

**(3) RANK_XP / RANK_NAMES — đính chính**
- Trong JAR: cả hai mảng **9 phần tử** (không phải 8 ngưỡng như bàn giao cũ)

### 3.3 Phép thử XP — kết quả thật

| ID | Điều kiện | Kỳ vọng | Thực tế | Trạng thái |
|---|---|---|---|---|
| T01 | Kiểm workspace/phiên bản/tiến trình | an toàn khảo sát | Paper 1.21.11-133, Java 25.0.4, server TẮT, `session.lock` mở được | **PASS** |
| T05 | Boot bản sao | boot + plugin load | `Done (35.955s)`, `Bật — 10 tướng, 9 bậc tu vi.` | **PASS** |
| T06 | `/tuvi top` bản sao | 5 người có XP | `#1 A_PhongVN — Phàm (9 XP)` … `#5 Hirokata_ — Phàm (1 XP)` | **PASS** |
| T07 | Bot **ngoài** vùng (100.5;144;100.5) giết husk | +3, nguồn `kill HUSK` | store 10→14; chat `✦ Tu vi: 14 / 100 · kill HUSK +3` | **PASS** |
| T08 (1.2.0) | Bot **trong** vùng giết husk ngoài vùng | không cộng XP | **vẫn +3** 2 lần | **FAIL** → sửa → PASS |
| T08 (1.3.0, trong vùng) | Bot trong vùng giết husk | không cộng | **không có dòng kill** | **PASS** |
| T08 (1.3.0, ngoài vùng) | Bot ngoài vùng giết husk | +3 | `✦ kill HUSK +3` | **PASS** |
| T09 | Bot đứng yên | chỉ +1 lúc join | 24→25 (1 lần), rồi giữ | **PASS** |
| T09b | Bot đi bộ liên tục 110s | +1 mỗi ~30s | 25→26 ở mốc 40s | **PASS (1 lần)** |
| T10 | Dừng sạch, đọc lại, khởi động lại | nhất quán | lưu đúng, đọc lại đúng | **PASS** |
| T11 | Rollback trên bản sao | hash khớp | khôi phục đúng file backup, hash khớp | **PASS** |
| Trần phút/giờ | cần ≥20–60 phút liên tục | – | chưa chạy | **NOT TESTED** |
| Boss / thú | cần boss MythicMobs | – | chưa chạy | **NOT TESTED** |
| Không có killer hợp lệ | – | – | chưa chạy | **NOT TESTED** |

**Bằng chứng:** `TEST_RESULTS\P23_3A_20261224\SCENARIO_T07_*.txt`, `SCENARIO_T08_*.txt`, `SCENARIO_T09_*.txt`, `SCENARIO_T09b_*.txt`

### 3.4 Scripts và artifact P23.3-A

| Tệp | Kích thước |
|---|---|
| `SCRIPTS\p23_3a_inventory.py` | 14.018 B |
| `SCRIPTS\p23_3a_console_send.ps1` | 3.935 B (bơm lệnh vào console hiển thị) |
| `SCRIPTS\p23_3a_xp_scenario.ps1` | 6.377 B |
| `SCRIPTS\p23_3a_t09_activity.ps1` | 3.189 B |
| `SCRIPTS\p23_3a_t09b_walk.ps1` | 3.244 B |
| `TEST_RESULTS\P23_3A_20261224\` | **53 tệp** (CSV inventory, log bot, `SCENARIO_*`, probe WorldGuard API, probe RANK) |
| `STAGING\P23_3A_TESTCOPY_20261224\SERVER_PAPER_TEST` | bản sao server (port **25577**) |
| `STAGING\P23_3A_TESTCLIENT_20261224` | client bot mineflayer 4.39.1 |

### 3.5 Báo cáo P23.3-A
`DOCUMENTATION\13_REPORTS\P23_3A_PLAYER_DATA_RESET_XP_VALIDATION_REPORT_20261224_072933.md` — 28.825 B — SHA-256 `0CE379C07994C661FA13A7FC950B01188563FD48F1BA4178DA160189BC885649`

---

## 4. P23.4-A — BẢN ĐỒ QUY MÔ LỚN TỪ NGUỒN TRỰC TUYẾN

### 4.1 Nguồn đã khảo sát

| Nguồn | Kết quả khảo sát |
|---|---|
| **Planet Minecraft** (`planetminecraft.com`) | Bị chặn (HTTP 403) khi truy cập bằng script → **không tải được** dự án Aarun và các dự án PMC |
| **Modrinth API** (`api.modrinth.com/v2`) | ✅ truy cập được — nguồn chính dùng để tìm |
| **Hangar API** | Hạn chế, trả dữ liệu rỗng cho truy vấn world |

### 4.2 Bản đồ đã tải và cài

| Hạng mục | Giá trị |
|---|---|
| Datapack | **MoreChineseStructures** (`mcs`) v1.1.1 |
| Giấy phép | **MIT** (lưu tại `STAGING\P23_4A_WORLD_SOURCES_20261224\LICENSE_MoreChineseStructures.txt` 1.066 B) |
| Nguồn | Modrinth |
| Kích thước zip | 1.888.239 B |
| SHA-256 zip | `C994A6B4…210B564` |
| Ngày tải | 2026-12-24 |
| Số structure | **145** tệp (theo nhóm: hui 42, buildings 21, decor 12, streets 13, temple 9, sky_palace 4, villa/fleet/desert/jungle…) |
| Cài vào bản chính | ✅ `SERVER_PAPER\world\datapacks\mcs` (chỉ chép `structure/`, **bỏ** advancement/function vì datapack làm cho 1.21.0 gây lỗi parse trên 1.21.11) |
| Trạng thái | `world\datapacks`: **`bukkit`, `mcs`** |

### 4.3 Bằng chứng test trên bản sao (trước khi cài bản chính)

```
[08:58:38] Generated structure "mcs:temple_cherry" at 310, 90, 310
[08:42]    There are 5 data pack(s) enabled: [...], [file/mcs (world)]
```
Bot quét hộp 300,60,300 → 370,130,370 tìm đúng **10 loại block** của công trình:
```
rock_terracotta 67 · deepslate_tile_slab 59 · stone_brick_slab 27 · oak_planks 21
oak_slab 16 · stripped_acacia_log 12 · spruce_stairs 10 · spruce_slab 4
spruce_log 2 · chest 2
```
→ Datapack MIT **chạy được trên Paper 1.21.11**.

### 4.4 Chưa làm (P23.4-A)

| Hạng mục | Trạng thái |
|---|---|
| Bố cục hub + 5 vùng (Hoa Quả Sơn, Thiên Đình, Địa Phủ, Long Cung, Tây Thiên) | **PLANNED** (đã có khung trong báo cáo P23.4-A) |
| Đặt structure vào bản chính | **CHƯA** — mới cài datapack, chưa `place` |
| **Warp** | **0 warp** (`plugins\Essentials\warps` rỗng) |
| Long Cung / Địa Phủ | **chưa có nguồn trực tuyến phù hợp** → cần dựng tay |

### 4.5 Báo cáo P23.4-A

- `P23_4A_WORLD_IMPORT_WARP_REPORT_20261224_073419.md` — 9.853 B — SHA `EADE0DC28F8AB1A51E55B7971AD20C012F676E64D7D2180CCE038BCAB800BCD5`
- `P23_4A_MAP_INSTALL_AND_100ROUND_VERIFY_20261224_090356.md` — 8.434 B — SHA `133DD80E16003E4CE724925EB8356D4D32A933503F519A611540781F0B0C4E2A`

**Backup zip gốc:** `STAGING\P23_4A_WORLD_SOURCES_20261224\mcs-v1.1.1.zip`

---

## 5. P23.4-B / P23.4-C — TÍCH HỢP GAMEPLAY, MA TRẬN PLUGIN & DESIGN LAB

### 5.1 Kết nối giữa các plugin (25 hook runtime, 0 lỗi hook)

Hook thật ghi trong log boot bản sao 07:23:
```
[LuckPerms] Registered Vault permission & chat hook.
[PlaceholderAPI] Successfully registered internal expansion: vaultunlocked [2.13.1]
[MythicMobs] Mythic PlaceholderAPI Support has been enabled!
[MythicMobs] Mythic Vault Support has been enabled!
[Essentials] Using Vault based permissions (LuckPerms)
[PhongCore] PhongCore enabled - tac gia A_PhongVN | Vault=true LuckPerms=true
[ItemEdit] Hooking into MythicMobs
[GriefPrevention] Successfully hooked into WorldGuard.
[GravesX] Integration: Hooked into Vault / MiniMessage / PAPI / LuckPerms / CoreProtect
[BetterModel] Plugin hooks MythicMobs
[AuthMe] Hooked into LuckPerms! / Hooked successfully into Essentials
[AuraSkills] Successfully registered hook WorldGuard / MythicMobs / Vault / PAPI / LuckPerms
[packetevents] Loaded packetevents v2.15.2 for GrimAC
```

**3 kết nối ngầm trong code tự viết (không khai trong plugin.yml):**

| Kết nối | Cách làm | Trạng thái |
|---|---|---|
| `TntdRpgBridge` → MythicMobs | `Class.forName("io.lumine.mythic.bukkit.MythicBukkit")` | ✅ — **40/40 ID skill khớp** (`HeroSkills.java` ↔ `tntd_skills.yml`) |
| `TntdRpgBridge` → WorldGuard | `WorldGuardPlugin.getPlatform()` (cũ) → `WorldGuard.getInstance().getPlatform()` | ✅ đã sửa ở 1.3.0 |
| `PhongCore` → LuckPerms + Vault | `LuckPermsProvider`, `net.milkbowl.vault.economy.Economy` | ✅ `Vault=true LuckPerms=true` |

**Khoảng trống kết nối đã xử lý sau đó:**
| # | Khoảng trống | Đã làm |
|---|---|---|
| 1 | `isInSafeZone()` sai reflection | ✅ sửa bridge 1.3.0 |
| 2 | PhongCore ↔ bridge không nối (scoreboard ghi cứng) | ✅ PhongCore 1.2.0+ đọc bridge qua reflection |
| 3 | 2 plugin tự viết `depend=[]` | ✅ thêm `softdepend` cho cả 2 |
| 4 | Không có PAPI expansion TNTD | ✅ PhongGuard 1.1.0 có `TntdPlaceholders` — `%tntd_bac%` `%tntd_bac_ten%` `%tntd_xp%` `%tntd_tuong%` `%tntd_rong%` |
| 5 | Quests/AuraSkills dùng tiếng Anh | ✅ bật `vi-VN` / `vi` (bản dịch có sẵn) |
| 6 | ItemEdit `en.yml` 1.438 dòng | ❌ chưa dịch |
| 7 | EssentialsX / MythicMobs tiếng Anh | ❌ chưa (message nằm trong JAR) |

**Báo cáo:** `P23_4B_GAMEPLAY_INTEGRATION_REPORT_20261224_073631.md` (13.752 B, SHA `F28F0C39…C6847B1`) · `P23_4B_PLUGIN_CONNECTION_AUDIT_20261224_083326.md` (11.553 B, SHA `826F5AD5…957FB5`)

### 5.2 Design Lab (P23.4-C) — số lượng thực tế

| Hạng mục | Thực tế | Mục tiêu | Đạt |
|---|---|---|---|
| Ý tưởng gameplay | **1.000** | 1.000 | ✅ |
| Câu hỏi Q (khảo sát) | **100.000** | 100.000 | ✅ |
| Câu hỏi D (định hướng) | **100.000** | 100.000 | ✅ |
| Câu hỏi E (đánh giá) | **100.000** | 100.000 | ✅ |
| Tổng câu hỏi | **300.000** | 300.000 | ✅ |
| Kế hoạch triển khai | **100** | 100 | ✅ |
| Phương pháp kỹ thuật (có chấm điểm) | **100** | 100 | ✅ |
| Nhóm kiểm tra (1.000 trường hợp) | **100** | 100 | ✅ |
| Hồ sơ VFX (từ 40 skill thật) | **40** | – | ✅ |
| Kiểm tra dữ liệu tự động | **31/31 PASS** | – | ✅ |

**Vị trí thư viện:** `STAGING\P23_4C_DESIGN_LAB_20261224_074914\`
- `INDEX_LIBRARY.md` · `lib\artifacts.json`
- `lib\ideas.jsonl` (361.985 B · 1.000 ý tưởng)
- `lib\questions_Q.jsonl` (26.879.637 B) · `questions_D.jsonl` (26.359.860 B) · `questions_E.jsonl` (26.672.847 B)
- `lib\plans.jsonl` (64.065 B) · `lib\methods.jsonl` (38.208 B) · `lib\methods_scored.jsonl` (66.929 B)
- `lib\tests.jsonl` (28.744 B) · `lib\vfx_catalog.jsonl` (45.668 B) · `lib\vfx_catalog.md` (34.165 B)
- `lib\evidence.json` · `lib\verify_loop.log` (2.912 B)

**Đặc điểm:** mọi câu hỏi có `answer = UNKNOWN` (không bịa câu trả lời); ý tưởng tham số hoá theo ID (ví dụ `"Hiệu ứng "Bong bóng thở" kéo dài bao lâu thì dễ chịu?"`); chấm điểm phương pháp có trọng số công bố: gameplay .30 · khớp mod .25 · công sức .15 · hiệu năng .15 · bảo trì .10 · hoàn tác .05.

**Ma trận 100 test:** PASS 48 / N/A 3 / **NOT TESTED 49**.

**Vòng kiểm tra:** 100 vòng chạy `verify_loop.py` → **100/100 PASS**, 0 vòng phải sửa (mỗi vòng kiểm hash 14 tệp ↔ `artifacts.json`, số bản ghi 9 tệp, `idea_id` duy nhất 1.000, store bản chính không đổi, `level.dat` bản chính không đổi).

**Báo cáo:** `P23_4C_GAMEPLAY_DESIGN_LAB_REPORT_20261224_082317.md` — 26.351 B — SHA `3AE8A6B30EB9E4B2ED73701E06F7CC9D003E10DFAD918D58239247F8B446FE6E`
**Backup:** `BACKUPS\P23_4C_DESIGN_LAB_20261224-082112\` (6 tệp)

---

## 6. P23.4-D → P23.4-M — CẢI TẠO PLUGIN TỰ VIẾT (3 plugin, 10 vòng)

### 6.1 Tổng hợp phiên bản

| Plugin | Trước P23.4 | Hiện tại | SHA-256 hiện tại |
|---|---|---|---|
| **TntdRpgBridge** | 1.2.0 | **1.4.0** (22.630 B) | `C4B39BFE1426B8BC6DF792A7F454CC2E09E56EEFDD34C1EA15D411933367A3FE` |
| **PhongCore** | 1.0.0 | **1.6.0** (26.564 B) | `6B2310790A483D448A89F13E1DA5D4E860F35FF4E4E4EE31F03C75B774958B8F` |
| **PhongGuard** | (chưa có) | **1.1.0** (9.461 B) | `EEED8B7E2C22536AED56C5B2A2CB925C463952530039DF04DF2CE1F419335503` |

### 6.2 P23.4-D — Hiện đại hoá (3 lỗi thật đã sửa)

**(1) `isInSafeZone()` luôn false** (bridge 1.2.0 → 1.3.0)
```java
// TRƯỚC (sai): WorldGuardPlugin.getPlatform()   ← method không tồn tại
// SAU (đúng):  WorldGuard.getInstance().getPlatform()
```
Đối chứng thật:

| | Trước (07:12, 1.2.0) | Sau (11:32, 1.3.0) | Ngoài vùng (11:35) |
|---|---|---|---|
| Bot trong vùng giết husk | `✦ kill HUSK +3` | **không có dòng kill** | `✦ kill HUSK +3` |
| Kết luận | FAIL | PASS | PASS |

**(2) Scoreboard chỉ hiện `line-8…line-1`** (PhongCore 1.0.0 → 1.2.0)
```java
// TRƯỚC: objective.getScore("line-"+n).setScore(n);      ← bỏ qua text
// SAU:   Score sc = objective.getScore("line-"+n);
//        sc.setScore(n);
//        sc.customName(text);
```
Bot đọc lại: `Canh gioi: Phàm (Bậc 1) 13 XP`.

**(3) PhongCore ↔ bridge không nối** → ghi cứng `"Canh gioi: chua mo"`.
Nay đọc thật qua reflection: `profile()`, `rankLevel()`, `rankName()`.

**Thêm:** `softdepend` cho cả 2 plugin · bật `vi-VN` cho Quests · bật `vi` cho AuraSkills.

**Build gặp 4 lỗi đã xử lý:** BOM javac · `\` trong argfile · `$ErrorActionPreference` · thiếu `import Score`.

**Báo cáo:** `P23_4D_PLUGIN_MODERNIZE_20261224_120710.md` (12.181 B, SHA `AB61F042…D494CF7`)
**Backup:** `BACKUPS\P23_4D_PLUGIN_MODERNIZE_20261224-112326\` (17 tệp)

### 6.3 P23.4-E — Thương hiệu "Phong" + PhongGuard (plugin mới)

**PhongGuard** (`vn.tntd.guard.PhongGuard`) — plugin tự viết mới, `build\guard_res\config.yml`:

| Nhóm | Thông số |
|---|---|
| chat | min-millis **800** · max-per-minute **20** · chặn trùng câu · chặn toàn in hoa |
| command | min-millis **500** · max-per-minute **30** |
| join | **5** lần/phút/IP (chống bot join hàng loạt) |
| move | **150** gói/giây/người chơi (chống flood) |
| lệnh | `/tntdguard [status|reload]` (permission `tntd.guard` · bypass `tntd.guard.bypass`) |

**Báo cáo:** `P23_4E_PHONG_REBRAND_ANTIBOT_20261224_125317.md` (9.811 B, SHA `AAC4E78D…ED80436`)
**Backup:** `BACKUPS\P23_4E_PHONG_REBRAND_20261224-123356\` (7 tệp)

### 6.4 P23.4-F — Siết chống bot ở cấp Paper + PAPI expansion

| Hạng mục | Trước | Sau |
|---|---|---|
| `config\paper-global.yml` `max-joins-per-tick` | 5 | **2** |
| `config\paper-global.yml` `max-packet-rate` | 500 | **400** |
| PlaceholderAPI expansion `tntd` (mới) | – | ✅ `registered internal expansion: tntd [1.0.0]` |
| Placeholder test thật (`papi parse XpBot01`, bản sao) | – | `1\|Phàm\|15\|Phàm (Bậc 1) · 15 XP` |
| PhongGuard | 1.0.0 | **1.1.0** (9.455 B) + `softdepend: [PlaceholderAPI, TntdRpgBridge]` |

Placeholder mới: `%tntd_bac%` · `%tntd_bac_ten%` · `%tntd_xp%` · `%tntd_tuong%` · `%tntd_rong%`

**Báo cáo:** `P23_4F_HARDEN_AND_PLACEHOLDER_20261224_132048.md` (6.309 B, SHA `F481CB82…D264BF1`)
**Backup:** `BACKUPS\P23_4F_HARDEN_20261224-130112\` (7 tệp)

### 6.5 P23.4-G — Việt hoá thông điệp

| Hạng mục | Kết quả |
|---|---|
| `plugins\GriefPreventionData\messages.yml` | **232/235** thông điệp → tiếng Việt có dấu (3 key kỹ thuật giữ nguyên: `HowToClaimRegex`, `TrappedChatKeyword`, `BookAuthor`) |
| AuthMe `config.yml` `perPlayerLocale` | `true` → **`false`** (đây là lý do bản `vn` trước đó không có tác dụng) |
| AuthMe messages | `[TNTD] Xin vui lòng đăng ký bằng lệnh …` / `… đăng nhập …` |
| Quests | `en-US` → **`vi-VN`** (log: `[Quests] Loaded language vi-VN`) |
| AuraSkills | `en` → **`vi`** (dùng `messages_vi.yml` có sẵn) |

**Thông điệp thật lấy từ chat bot (bản chính):**
```
CHAT < [TNTD] Xin vui lòng đăng ký bằng lệnh /phongdangky <mật khẩu> <nhập lại mật khẩu>.
CHAT < Người dùng này chưa được đăng ký!
CHAT < Đăng nhập thành công!
CHAT < Bạn được bảo vệ khỏi người chơi khác khi túi đồ còn trống.
CHAT < Bạn xây được ở đây. Tự thoát đi.
CHAT < Đã về chế độ tạo khu đất cơ bản.
CHAT < Hãy đứng trong khu đất muốn xoá, hoặc dùng /abandonallclaims.
```
→ 3 plugin cùng lúc ra tiếng Việt: AuthMe, GriefPrevention, TntdRpgBridge.

**Báo cáo:** `P23_4G_VIET_MSG_20261224_143152.md` (8.961 B, SHA `60275AC4…F3CA4434`)
**Backup:** `BACKUPS\P23_4G_VIET_MSG_20261224-135818\` (3 tệp)

### 6.6 P23.4-H — Style PhongAuth cho login/register

**Nguồn style thật (không đoán):** đọc `ARCHIVE_20261220\OLD_COPY_01_PROJECTS_ThieuNienTayDu\src\main\java\A_TNTD\rpg\auth\utils\MessageUtil.java` và `AuthCommands.java` (27.899 B).

**Nguyên văn chép ra:**
```java
"§7[§bPhong§eAuth§7] §fVui lòng gõ §e/login <mật khẩu> §fđể đăng nhập!"
"§7[§bPhong§eAuth§7] §fVui lòng gõ §c/register <mật khẩu> <nhập lại> §fđể đăng ký!"
"§a✔ Đăng nhập thành công!"      "§c✕ Sai mật khẩu xác thực!"
"§a✔ Đăng ký tài khoản thành công!"
"§c✕ Tài khoản này đã tồn tại, vui lòng dùng /login!"
"§8❖ Người tạo mod: A_PhongVN"
```
Áp vào AuthMe: **22 message + `welcome.txt`**, prefix `&7[&bPhong&eAuth&7]`, dấu `✔`/`✕`.

**Lỗi thật phát hiện + đã sửa:** `/phongdangky` bị AuthMe chặn trước khi đăng nhập →
`Bạn phải đăng nhập trước rồi mới có thể dùng lệnh này!`
Nguyên nhân: `settings.restrictions.allowCommands` chỉ có `/login`, `/register`… → **thiếu alias tên Phong**.
Đã thêm 5 alias → test lại PASS.

**Test thật trên bản chính:**
```
[PhongAuth] Vui lòng gõ /register <mật khẩu> <nhập lại> để đăng ký!
✔ Đăng ký tài khoản thành công!
✔ Đăng nhập thành công!
[PhongAuth] Chào XpBot06! Máy chủ Thiếu Niên Tây Du đang bảo vệ bạn.
❖ Người tạo mod: A_PhongVN
```

**Báo cáo:** `P23_4H_PHONGAUTH_STYLE_20261224_150000.md` (7.834 B, SHA `3F79C657…7ADABEBA`)
**Backup:** `BACKUPS\P23_4H_PHONGAUTH_STYLE_20261224-144323\` (2 tệp)

### 6.7 P23.4-I — Bỏ chữ "Phong" khỏi LỆNH, giữ trong MESSAGE

| Yêu cầu chủ server | Đã làm |
|---|---|
| Lệnh **không** có chữ Phong | Bỏ **18 alias** `/phong…` trong `commands.yml` → lệnh về tên gốc `/login`, `/register`, `/tuvi`, `/chontuong`, `/chieu`, `/hoso` |
| Message **có** thương hiệu Phong | Giữ `[PhongAuth]` + `❖ Người tạo mod: A_PhongVN` |
| Login/register copy y hệt mod | `/login`, `/register` đúng nguyên văn `MessageUtil.getAuthPrompt()` |
| `/phongguard` | đổi thành **`/tntdguard`** (build lại jar) |

**Kiểm tra cuối: 0 lệnh còn chữ "phong"** — `commands.yml` 0 · `messages_vn.yml` 0 · `AuthMe\config.yml allowCommands` 0 · 3 `plugin.yml` (`tntd`, `hoso`, `tntdguard`, `tuvi`, `chontuong`, `chieu`) 0.

| Lệnh | Kết quả |
|---|---|
| `/register` | ✅ `✔ Đăng ký tài khoản thành công!` |
| `/tntdguard status` | ✅ `[TNTD] PhongGuard — chống bot/spam/crash của [TNTD]` |
| `/phongguard status` | ✅ đã bỏ — `Unknown or incomplete command` |

**Báo cáo:** `P23_4I_REMOVE_PHONG_FROM_COMMANDS_20261224_155348.md` (5.892 B, SHA `49D263F3…D68C2BF9`)
**Backup:** `BACKUPS\P23_4I_REMOVE_PHONG_CMD_20261224-153257\` (7 tệp)

### 6.8 P23.4-J — Sidebar theo palette mod + Skill click chuột phải + Map

**Nguồn thiết kế thật trong mod:** `TntdPalette.java`, `TntdGlyphs.java`, `ScoreboardManager.java`.

**(a) PhongCore 1.3.0** — chép bảng màu RGB + glyph BMP:
- `TntdPalette`: 19 màu (`GOLD 0xFFD76A`, `JADE 0x2FBF9E`, `AZURE 0x4FB3E8`, `VERMILION 0xD9482F`, `IVORY 0xF2ECDD`, `SAND 0xD8B87A`…) + `RANK_TIER[9]`
- `TntdGlyphs`: `❤ ✦ ⚔ ✧ ✔ ❖ ◆` (toàn BMP → an toàn font vanilla)

**(b) TntdRpgBridge 1.4.0** — `SkillItems.java` (4.481 B):
Dùng `/chontuong` → nhận **4 "Linh Bài"** ở ô hotbar 1–4 → **bấm chuột phải** để dùng chiêu (bắt cả `RIGHT_CLICK_AIR` và `RIGHT_CLICK_BLOCK`), vẫn qua `SkillCast` nên giữ hồi chiêu + Linh Khí.

Test thật (bản sao):
```
✔ Đã chọn tướng: Tôn Ngộ Không
Đã nhận 4 Linh Bài ở ô 1-4 — Chuột phải để dùng chiêu.
RIGHT-CLICK slot 0 → ✦ Kim Co Bong (-15 Linh Khí)
RIGHT-CLICK slot 1 → ✦ Can Dau Van (-40 Linh Khí)
```

**(c) Map vào bản chính:** `world\datapacks`: `bukkit` → **`bukkit, mcs`** (145 tệp structure).

**Báo cáo:** `P23_4J_SIDEBAR_SKILLITEM_MAP_20261224_162405.md` (6.377 B, SHA `F60E0B3E…E412C5FC00`)

### 6.9 P23.4-K — Sidebar RGB 7 màu + GUI chest menu thật

**(a) Sidebar** — `TntdText.rainbow7()` = dải RGB 7 màu `0xFF4D4D → 0xFF8A3D → 0xFFD76A → 0x7ED957 → 0x4FB3E8 → 0x5B6CFF → 0x9B7BE8`; `TntdText.smallCaps()` = chữ Latin → small-caps.
Playtime từ `Statistic.PLAY_ONE_MINUTE / 20`; Time `HH:mm`.

**(b) GUI thật** — `PhongMenu.java` (5.665 B), `Bukkit.createInventory` + `InventoryHolder`, **không phải tellraw**:

| Ô | Nội dung |
|---|---|
| 0–8 | header `RED_STAINED_GLASS_PANE` |
| 9, 17 | viền xám |
| **10–15** | **6 nút**: `NETHER_STAR` Hồ sơ · `ENCHANTED_BOOK` Chọn tướng · `BLAZE_ROD` Bộ chiêu · `EXPERIENCE_BOTTLE` Tu vi · `GOLD_INGOT` Tài sản · `COMPASS` Khu vực |
| 18–26 | footer xanh + ô vàng giữa |

`InventoryClickEvent` **cancel** chống lấy item. Mở bằng **`/menu`**.

Test bot thật (bản sao):
```
WINDOW title=ᴛʜɪếᴜ ɴɪêɴ ᴛâʏ ᴅᴜ  ·  Menu slots=63
  SLOT 10: nether_star … SLOT 15: compass
CLICK slot 10
▸ HỒ SƠ — XpBot01
Nhóm: default / Tài sản: 100 / Tướng: Tôn Ngộ Không / Tu vi: 22 XP · Bậc 1/9
```

**Báo cáo:** `P23_4K_SIDEBAR_RGB_MENU_GUI_20261224_171631.md` (5.988 B, SHA `758F5BDF…E37907776`)

### 6.10 P23.4-L — small-caps TOÀN BỘ nhãn (PhongCore 1.5.1)

Chủ server: *"smallcap là small hết"* → bọc `TntdText.smallCaps()` cho **cả 9 nhãn** sidebar.

| Nhãn | Kết quả |
|---|---|
| Time | `ᴛɪᴍᴇ` |
| World | `ᴡᴏʀʟᴅ` |
| Playtime | `ᴘʟᴀʏᴛɪᴍᴇ` |
| Khu vực | `ᴋʜᴜ ᴠựᴄ` |
| Tiền | `ᴛɪềɴ` |
| Bậc | `ʙậᴄ` |
| Cảnh giới | `ᴄảɴʜ ɢɪớɪ` |
| Tướng | `ᴛướɴɢ` |
| Nhân vật | `ɴʜâɴ ᴠậᴛ` |
| Thiếu Niên Tây Du | `ᴛʜɪếᴜ ɴɪêɴ ᴛâʏ ᴅᴜ` |

**Ghi chú kỹ thuật:** Unicode **không có** glyph small-caps cho chữ có dấu tiếng Việt; ghép dấu tổ hợp (NFD) thì client vẽ ra số `770/769` (đã test). → ASCII → small-caps, chữ có dấu giữ dạng thường (cùng x-height).

**Báo cáo:** `P23_4L_SIDEBAR_SMALLCAPS_ALL_20261224_191751.md` (2.094 B, SHA `E887AC70…6E0E2493`)
**Backup:** `BACKUPS\P23_4L_SIDEBAR_ALLCAPS_20261224-182723\` (3 tệp)
**Probe:** `TEST_RESULTS\P23_4L_20261224\CapsProbe.java` + `caps_probe_out.txt`

### 6.11 P23.4-M — Sidebar CHIA MỤC Player / Server (PhongCore 1.6.0)

**Yêu cầu:** chia mục có tiêu đề + dòng con thụt vào.

**Thay đổi:**
- `TntdText.java` thêm 3 helper: `section(text)` (▸ BRASS + smallCaps GOLD **in đậm**), `child(glyph,label,value,color)` (thụt 2 cách + glyph + nhãn MIST), `blank()` + import `TextDecoration`
- `PhongCore.updateBoard()` viết lại thành 2 mục (13 dòng)
- Glyph của Time đổi `CARET(▸)` → `PENDING(◈)` để không trùng glyph tiêu đề mục

**Kết quả thật — bot đọc scoreboard từ BẢN CHÍNH:**
```
  ᴛʜɪếᴜ ɴɪêɴ ᴛâʏ ᴅᴜ          ← RGB 7 màu
  ───────────────
  ▸ ᴘʟᴀʏᴇʀ
    ❤ ɴʜâɴ ᴠậᴛ: XpBot01
    ⚔ ᴛướɴɢ: chưa chọn
    ✦ ᴄảɴʜ ɢɪớɪ: Phàm
    ✧ ʙậᴄ: 1/9
    ◆ ᴛɪềɴ: 100
  ▸ ꜱᴇʀᴠᴇʀ
    ✔ ᴋʜᴜ ᴠựᴄ: An Toàn
    ◐ ᴘʟᴀʏᴛɪᴍᴇ: 36s
    ◎ ᴡᴏʀʟᴅ: world
    ◈ ᴛɪᴍᴇ: 20:02
  ───────────────
```
(2 lần dump cách 8s: Playtime 36s → 44s → cập nhật động OK)

**Báo cáo:** `P23_4M_SIDEBAR_SECTIONS_20261224_201049.md` (3.815 B, SHA `AFC29C02…827CFFDF`)
**Backup:** `BACKUPS\P23_4M_SIDEBAR_SECTIONS_20261224-195145\` (4 tệp, gồm `PRE_BOT\`)
**Probe:** `TEST_RESULTS\P23_4M_20261224\SectionProbe.java` + `section_probe_out.txt`

---

## 7. DANH SÁCH TỆP ĐÃ THAY ĐỔI (toàn chuỗi P23)

### 7.1 Source plugin tự viết

| Đường dẫn | Kích thước | Ghi chú |
|---|---|---|
| `SERVER_PAPER\src\main\java\vn\tntd\bridge\TntdRpgBridgePlugin.java` | 21.531 B | sửa `isInSafeZone`, thêm SkillItems, `softdepend` |
| `...\bridge\XpEngine.java` | 4.540 B | (giữ nguyên logic) |
| `...\bridge\HeroSkills.java` | 2.717 B | 10 tướng × 4 chiêu |
| `...\bridge\SkillCast.java` | 3.707 B | thi triển chiêu |
| `...\bridge\SkillItems.java` | **4.481 B (MỚI)** | chuột phải dùng chiêu |
| `...\guard\PhongGuard.java` | **10.664 B (MỚI)** | chống bot/spam/crash |
| `...\guard\TntdPlaceholders.java` | **4.330 B (MỚI)** | PAPI expansion `tntd` |
| `...\PhongCore\...\PhongCore.java` | 17.428 B | sidebar/tab/menu |
| `...\PhongCore\...\PhongMenu.java` | **5.665 B (MỚI)** | GUI chest 27 ô |
| `...\PhongCore\...\TntdPalette.java` | **1.989 B (MỚI)** | 19 màu RGB |
| `...\PhongCore\...\TntdGlyphs.java` | **1.928 B (MỚI)** | glyph BMP |
| `...\PhongCore\...\TntdText.java` | 7.377 B | rainbow7 / smallCaps / section / child |
| `SERVER_PAPER\build\server_plugin.yml` | – | 1.4.0 + softdepend |
| `SERVER_PAPER\build\guard_res\plugin.yml` + `config.yml` | – | PhongGuard |
| `SERVER_PAPER\phong\plugin\PhongCore\src\main\resources\plugin.yml` | 814 B | 1.6.0 + `menu` command |

### 7.2 Cấu hình đã sửa

| Tệp | Sửa gì |
|---|---|
| `config\paper-global.yml` | `max-joins-per-tick` 5→2, `max-packet-rate` 500→400 |
| `commands.yml` | bỏ 18 alias `/phong…` |
| `plugins\AuthMe\config.yml` | `perPlayerLocale` true→false; `allowCommands` |
| `plugins\AuthMe\messages\messages_vn.yml` | 22 message style PhongAuth |
| `plugins\AuthMe\welcome.txt` | lời chào style PhongAuth |
| `plugins\GriefPreventionData\messages.yml` | 232/235 câu tiếng Việt |
| `plugins\Quests\config.yml` | `language: vi-VN` |
| `plugins\AuraSkills\config.yml` | `default_language: vi` |
| `world\datapacks\mcs\` | **cài mới** (145 structure, MIT) |

### 7.3 Scripts (dùng lại được)

| Script | Việc |
|---|---|
| `p23_3a_inventory.py` | khảo sát 812 tệp, phân loại nguồn dữ liệu |
| `p23_3a_console_send.ps1` | bơm lệnh vào console hiển thị (AttachConsole + WriteConsoleInputW) |
| `p23_3a_xp_scenario.ps1`, `t09_activity.ps1`, `t09b_walk.ps1` | kịch bản test XP |
| `p23_4d_build_bridge.ps1`, `p23_4d_build_phongcore.ps1`, `p23_4e_build_guard.ps1` | build bằng Java 25 |
| `p23_4g_apply_gp.py`, `p23_4h_phongauth_style.py`, `p23_4i_fix_cmd_names.py` | việt hoá / style / alias |

---

## 8. KIỂM THỬ — TỔNG HỢP KẾT QUẢ

| Nhóm | PASS | FAIL (đã sửa) | NOT TESTED | BLOCKED |
|---|---|---|---|---|
| XP engine (T01, T05–T11) | 10 | 1 (T08 → đã sửa → PASS) | 3 (trần phút/giờ, boss, thú) | – |
| Reset dữ liệu người chơi | – | – | – | **BLOCKED** (thiếu xác nhận phạm vi) |
| Bản đồ (W01/W02) | 2 | – | – | – |
| Warp (W03) | – | – | 0 warp | – |
| Plugin gameplay (G01) | 3 (`/tuvi`, `/chontuong`, `/chieu`) | – | – | – |
| Lệnh gameplay (G02) | `/register`, `/tntdguard`, `/menu`, `/tuvi top` | – | ItemEdit/EssentialsX | – |
| Terminal (V01) | ✅ cửa sổ cmd hiển thị, nhập lệnh được, dừng sạch | – | – | – |
| Design Lab (100 nhóm) | 48 | – | **49** | 3 N/A |

**Điều kiện test thật đã có:**
- Server bản sao: `STAGING\P23_3A_TESTCOPY_20261224\SERVER_PAPER_TEST` (port **25577**)
- Client bot: `STAGING\P23_3A_TESTCLIENT_20261224` (mineflayer 4.39.1, node `E:\node.exe`)
- Script test mới: `sb_sections.js`, `menu_test.js`, `menu_click.js`, `skill_item_test.js`, `scan_area.js`, `scoreboard_read.js`, `gp_msg_test.js`, `reg_test.js`

---

## 9. VẤN ĐỀ TỒN TẠI (ghi trung thực)

| # | Vấn đề | Trạng thái |
|---|---|---|
| 1 | **Server tự khởi động lại sau `stop`** — `spigot.yml restart-on-crash: true`, xảy ra 2 lần trong P23.4-M (19:52, 20:05). Cách xử lý đã dùng: gửi `stop` nhiều lần tới khi port 25565 = 0 | **CHƯA SỬA** (cần chủ server duyệt) |
| 2 | **Difficulty bản chính = PEACEFUL** (`level.dat` Difficulty=0) dù `server.properties difficulty=normal` → không có quái tự nhiên | **CHƯA SỬA** |
| 3 | `ItemEdit\languages\en.yml` (1.438 dòng) chưa dịch | **CHƯA** |
| 4 | EssentialsX / MythicMobs message nằm trong JAR (chỉ tiếng Anh) | **KHÔNG THỂ** sửa rời |
| 5 | **0 warp** (`plugins\Essentials\warps` rỗng) | **CHƯA** |
| 6 | 5 vùng Tây Du chưa đặt công trình (mới cài datapack) | **PLANNED** |
| 7 | Long Cung / Địa Phủ không có nguồn trực tuyến phù hợp | **BLOCKED** — cần dựng tay |
| 8 | Resource pack: `RESOURCEPACKS\` rỗng | **CHƯA** |
| 9 | 40 hồ sơ VFX mới ở mức thiết kế, chưa dựng bản thử | **NOT TESTED** |
| 10 | Reset dữ liệu người chơi chưa làm | **BLOCKED** |

### Những yêu cầu KHÔNG THỰC HIỆN ĐƯỢC (có bằng chứng)

| Yêu cầu | Lý do |
|---|---|
| Đổi `AuthMe-6.1.0.jar` → `PhongAuth.jar` | AuthMe là **GPL-3.0** (đã kiểm GitHub API). Sửa bytecode + plugin.yml của tác giả khác = vi phạm bản quyền. Đã làm cách đúng: đổi lệnh/thông điệp |
| "Copy plugin người khác làm bản quyền riêng" | Dịch ngược JAR = vi phạm bản quyền. Không làm |
| Cải tạo 21 plugin bên thứ ba | Chỉ có JAR biên dịch, không có source. Đã làm phần được phép: sửa **cấu hình + thông điệp** |
| GrimAC → Vulcan | `api.modrinth.com/v2/project/vulcan` **không tồn tại**; `vulcananticheat.com` DNS fail (000); spigotmc 403; Modrinth chỉ có add-on → bản gốc **trả phí** |
| Thêm 30 plugin | Khảo sát 12+ truy vấn Modrinth: không có 30 plugin miễn phí + đúng giấy phép + đúng 1.21.11. Có ~3–5 ứng viên: `AntiXrayOP` (MIT), `carrageis-antixray` (GPL-3.0); `Sonar`/`LimboAuth` chỉ cho proxy; `UltimateAntiBot` không có 1.21.11; Questborn & Orbit Quests bị loại vì All-Rights-Reserved |

---

## 10. BACKUP (đường dẫn tuyệt đối, không ghi đè bản cũ)

| Thư mục backup | Số tệp | Cho việc gì |
|---|---|---|
| `BACKUPS\P23_4C_DESIGN_LAB_20261224-082112\` | 6 | trước Design Lab |
| `BACKUPS\P23_4D_PLUGIN_MODERNIZE_20261224-112326\` | 17 | trước bridge 1.3.0 / PhongCore 1.2.0 |
| `BACKUPS\P23_4E_PHONG_REBRAND_20261224-123356\` | 7 | trước PhongGuard + alias |
| `BACKUPS\P23_4F_HARDEN_20261224-130112\` | 7 | trước siết paper-global + PAPI expansion |
| `BACKUPS\P23_4G_VIET_MSG_20261224-135818\` | 3 | trước việt hoá GriefPrevention/AuthMe |
| `BACKUPS\P23_4H_PHONGAUTH_STYLE_20261224-144323\` | 2 | trước style PhongAuth |
| `BACKUPS\P23_4I_REMOVE_PHONG_CMD_20261224-153257\` | 7 | trước bỏ 18 alias |
| `BACKUPS\P23_4L_SIDEBAR_ALLCAPS_20261224-182723\` | 3 | trước small-caps toàn bộ |
| `BACKUPS\P23_4M_SIDEBAR_SECTIONS_20261224-195145\` | 4 | trước sidebar chia mục (có `PRE_BOT\`) |

**Rollback đã thử:** T11 PASS — khôi phục file backup, hash khớp, dữ liệu đúng (trên bản sao).

---

## 11. DANH MỤC 17 BÁO CÁO P23 (đường dẫn + SHA-256)

Tất cả trong `C:\Users\ASUS\Desktop\TNTD_WORKSPACE\DOCUMENTATION\13_REPORTS\`

| Tệp | Byte | SHA-256 |
|---|---|---|
| `P23_3A_PLAYER_DATA_RESET_XP_VALIDATION_REPORT_20261224_072933.md` | 28.825 | `0CE379C07994C661FA13A7FC950B01188563FD48F1BA4178DA160189BC885649` |
| `P23_3B_WORKSPACE_MOVE_AND_CLEANUP_20261223.md` | 13.788 | `F318677C703CDBB6D7A856C206F1110177F1B9C41A4CE9CDBA56C250525EB8A0` |
| `P23_4A_WORLD_IMPORT_WARP_REPORT_20261224_073419.md` | 9.853 | `EADE0DC28F8AB1A51E55B7971AD20C012F676E64D7D2180CCE038BCAB800BCD5` |
| `P23_4A_MAP_INSTALL_AND_100ROUND_VERIFY_20261224_090356.md` | 8.434 | `133DD80E16003E4CE724925EB8356D4D32A933503F519A611540781F0B0C4E2A` |
| `P23_4B_GAMEPLAY_INTEGRATION_REPORT_20261224_073631.md` | 13.752 | `F28F0C3923EC56C210AF2096882602858AE15C9CB3F9ABD72BBF1A352C6847B1` |
| `P23_4B_PLUGIN_CONNECTION_AUDIT_20261224_083326.md` | 11.553 | `826F5AD5E092DA2E3CAAABB83F5F926A4F656D494B39043509A55218B5957FB5` |
| `P23_4C_GAMEPLAY_DESIGN_LAB_REPORT_20261224_082317.md` | 26.351 | `3AE8A6B30EB9E4B2ED73701E06F7CC9D003E10DFAD918D58239247F8B446FE6E` |
| `P23_4D_PLUGIN_MODERNIZE_20261224_120710.md` | 12.181 | `AB61F0429A8E42305A35C3A19B9FF50ED21446F4AD643A893D966BEE7D494CF7` |
| `P23_4E_PHONG_REBRAND_ANTIBOT_20261224_125317.md` | 9.811 | `AAC4E78D36517280B95EA5192792F8F218A610A3A0E316B3D43A9E222ED80436` |
| `P23_4F_HARDEN_AND_PLACEHOLDER_20261224_132048.md` | 6.309 | `F481CB8263F14A1BBF3F824BD967F3AEE7DA82906E98F07F00C42B4DAD264BF1` |
| `P23_4G_VIET_MSG_20261224_143152.md` | 8.961 | `60275AC4185F2593C1A9C503F6D1B97BDC84FCF92F582C4BED14F21CF3CA4434` |
| `P23_4H_PHONGAUTH_STYLE_20261224_150000.md` | 7.834 | `3F79C65780E3D1D1FFEBE2E5CDC98446CBAA8ED9E0BEBF29B95E7FB07ADABEBA` |
| `P23_4I_REMOVE_PHONG_FROM_COMMANDS_20261224_155348.md` | 5.892 | `49D263F389E506CFB89B72AF0FA5E1039DDE094B3AC70013F1F047D0D68C2BF9` |
| `P23_4J_SIDEBAR_SKILLITEM_MAP_20261224_162405.md` | 6.377 | `F60E0B3EC49795BC572C42FF07D32007A4B62D62EF2C1E61354142E412C5FC00` |
| `P23_4K_SIDEBAR_RGB_MENU_GUI_20261224_171631.md` | 5.988 | `758F5BDF4AB92990C4B825892F889C39E68F4C6A68B76BA41824B45E37907776` |
| `P23_4L_SIDEBAR_SMALLCAPS_ALL_20261224_191751.md` | 2.094 | `E887AC70C1474554160D502B5F3A037B7F4591ED1ECE893540A3A87F6E0E2493` |
| `P23_4M_SIDEBAR_SECTIONS_20261224_201049.md` | 3.815 | `AFC29C022606707E2279985B72E9BFD77AACE54F34D07B54A2D9E660827CFFDF` |

`DOCUMENTATION\FILE_CATALOG.csv`: **111 dòng** (header + P001…P110), đã thêm P100–P110 trong chuỗi P23.

---

## 12. LỊCH SỬ PHIÊN THEO GIỜ (2026-12-24)

| Giờ | Việc |
|---|---|
| 00:17–07:33 | P23.3-A: khảo sát dữ liệu, phép thử XP, phát hiện 3 lỗi |
| 07:34–07:38 | P23.4-A/B báo cáo đầu |
| 08:23–08:29 | P23.4-C Design Lab (1.000 ý tưởng, 300.000 câu hỏi) |
| 08:32–08:35 | Kiểm kê kết nối plugin (24 hook) |
| 09:03 | Cài map `mcs` vào bản chính + 100 vòng verify |
| 11:23–12:10 | P23.4-D: sửa 3 lỗi, build bridge 1.3.0 / PhongCore 1.2.0 |
| 12:33–12:55 | P23.4-E: PhongGuard 1.0.0, alias `/phong…` |
| 13:01–13:21 | P23.4-F: siết paper-global, PAPI expansion `tntd`, PhongGuard 1.1.0 |
| 13:58–14:33 | P23.4-G: việt hoá GP 232/235 + AuthMe `perPlayerLocale` |
| 14:43–15:19 | P23.4-H: style PhongAuth, sửa `allowCommands` |
| 15:32–15:55 | P23.4-I: bỏ 18 alias `/phong…`, đổi `/tntdguard` |
| 16:17–16:24 | P23.4-J: palette, glyph, SkillItems (chuột phải), map bản chính |
| 16:59–17:17 | P23.4-K: RGB 7 màu, `/menu` GUI 27 ô |
| 18:27–19:17 | P23.4-L: small-caps toàn bộ (PhongCore 1.5.1) |
| 19:51–20:10 | P23.4-M: sidebar chia mục Player/Server (PhongCore 1.6.0) |
| 20:57–21:01 | Lập báo cáo tổng hợp này |

---

## 13. VIỆC CẦN CHỦ SERVER QUYẾT ĐỊNH

| # | Việc | Đề xuất của tôi |
|---|---|---|
| 1 | **Tắt `restart-on-crash: true`** trong `spigot.yml` | Nên tắt — server tự bật lại sau `stop` gây khó kiểm soát |
| 2 | **Đặt `/difficulty normal`** cho bản chính (đang PEACEFUL) | Nên đặt — nếu muốn nhánh giết quái hoạt động |
| 3 | **Phạm vi reset** (nhóm A–H) | Cần chủ server chọn nhóm cụ thể; tôi chưa xoá gì |
| 4 | **Bố cục 5 vùng + toạ độ đặt công trình** | Đề xuất Hoa Quả Sơn ở `(-600, 120, -600)` |
| 5 | **Có tạo warp không** (hiện 0 warp) | Cần duyệt danh mục warp trước |
| 6 | **Dùng `AntiXrayOP` (MIT) + `carrageis-antixray` (GPL-3.0)**? | Nếu duyệt, cài bản sao trước |
| 7 | **Thay GrimAC bằng `lightning-grim-anticheat`** (GPL-3.0, miễn phí)? | Đề xuất thay vì Vulcan (trả phí) |
| 8 | **Dịch `ItemEdit/en.yml`** (1.438 dòng)? | Tôi làm được nếu anh muốn |
| 9 | **Resource pack**: có cần tạo không | `RESOURCEPACKS\` đang rỗng |
| 10 | **Dựng bản thử VFX** 1–2 chiêu + test client | Có 40 hồ sơ thiết kế sẵn |

---

## 14. BƯỚC TIẾP THEO (theo bằng chứng)

1. Tắt `restart-on-crash` → server không tự bật lại.
2. Đặt `/difficulty normal` + `save-all` → kiểm `level.dat` Difficulty=1.
3. Chốt phạm vi reset → Phase 3 backup manifest SHA-256 → Phase 4 apply → T03/T04.
4. Chốt toạ độ + duyệt → đặt 5 vùng bằng `place structure` trên bản sao trước.
5. Duyệt danh mục warp → `/setwarp` (hiện 0 warp).
6. Duyệt 2 plugin anti-xray → cài bản sao, test.
7. Duyệt ItemEdit dịch → 1.438 dòng.
8. Tạo resource pack gốc 1.21 (font + icon skill + GUI).

---

**Hết báo cáo tổng hợp P23.**
**Mọi số liệu đều có bằng chứng tệp/log/artifact trên ổ đĩa. Mục chưa chạy ghi NOT TESTED / BLOCKED, không suy diễn PASS.**
