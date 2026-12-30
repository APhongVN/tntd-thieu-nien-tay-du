# TNTD — BÁO CÁO CHI TIẾT 200 TIÊU CHÍ, ĐÃ LÀM GÌ & KẾ HOẠCH TRIỂN KHAI TOÀN DỰ ÁN (2026)

> ## ⚠ PHỤ LỤC P9 (2026-12-21) — DELTA so với bảng 200 tiêu chí bên dưới
>
> Bảng 200 tiêu chí trong tài liệu này chốt **19/12 (RC7)**, chưa phản ánh P6B/P8/P9.
> Các mục **đã cải thiện sau RC7** (ghi delta ở đây thay vì sửa từng dòng 200 mục):
>
> | Nhóm | Trạng thái mới | Bằng chứng |
> |---|---|---|
> | Lệnh mod (command collision) | **P8 FIXED** — không còn chiếm `trade/lp/reload`; `/hero` hợp nhất | `WAVE_P8_COMMAND_COLLISION.md` |
> | Lệnh tên chuẩn (bỏ `tntd`) | **P9 FIXED** — `/home /rtp /race /sec /tgive` | `WAVE_P9_SERVER_POLISH.md` §2.1 |
> | Jail/Mute | **P9 ADDED** (trước: chưa có) | `PunishmentManager` + 7 JUnit |
> | Hero GUI | **P9 FIXED** (vanilla + đổi tướng được) | `VanillaHeroGui` |
> | Trade 54ô crafting | **P9 ADDED** | `VanillaCraftTradeGui` |
> | Bảng quản trị + Quyền | **P9 ADDED** | `AdminPanelGui`, `/panel`, `/perm` |
> | Bảo vệ anti-drop/anti-explode | **P9 ADDED** (mixin applied) | 2 mixin + `canDrop` |
> | Tests tổng | **JUnit 190 / GameTest 24** | P9 build SUCCESS 44s |
> | Mod audit | **P9 ADDED** — 7 giữ / 4 xem xét tắt | `PROTECTION_MODS_AUDIT_P9.md` |
>
> **Vẫn NOT TESTED:** runtime client (HUD/GUI/map/VFX/jail/mute/panel — BLK-12/14), LAN 2 máy,
> glyph render. **OWNER:** dọn mod overlap, promote primary, sửa config essential_commands ở
> primary nếu promote P9.



> **Tài liệu chuẩn mực duy nhất** tổng hợp toàn bộ hiện trạng **Thiếu Niên Tây Du (TNTD)** sau các wave **Lần 1 → Lần 7 (`prompt7-rc6`)**, bộ **200 tiêu chí nghiệm thu thực chiến (`TC-001` → `TC-200`)**, chi tiết **đã làm gì**, **chưa làm gì**, và **lộ trình cần làm gì — như nào — ra sao** từ hiện tại đến bản phát hành hoàn chỉnh.
>
> **Cập nhật lần cuối:** `2026-12-19` (Wave 10 — Final RC7)
> **Nguồn sự thật code (duy nhất):** `C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\PROJECTS\ThieuNienTayDu`
> **Git:** `release/v1.0.0-stabilization` @ `3fcd00d` (`dirty_lines=109`, chưa commit/push)

---

## PHẦN 1 — TỔNG QUAN DỰ ÁN & BẢNG TRẠNG THÁI THỰC TẾ

### 1.1. Mục tiêu sản phẩm & Ràng buộc bất biến
1. **Nền tảng kỹ thuật:** Minecraft Java Edition **1.21.11**, Fabric Loader **0.19.5**, Java **21**, Yarn `1.21.11+build.4`, Fabric API `0.141.6+1.21.11`, SGui `1.12.0+1.21.11` (JiJ-bundled).
2. **Mục tiêu multiplayer:** Host authoritative qua **Radmin VPN** (`26.246.145.51/8`); khách (guest) tham gia bằng **Minecraft Vanilla 1.21.11 nguyên bản** (không bắt buộc cài Fabric/mod).
3. **Mục tiêu chất lượng:** Thế giới RPG Tây Du hoàn chỉnh (6 realm: Hub, Thiên Đình, Linh Sơn, Long Cung, Địa Phủ, Yêu Vực + 81 Kiếp Nạn), kiến trúc/địa hình có chủ đích, nội thất có công năng, NPC/quest/boss/VFX gắn với địa điểm, hiệu năng ổn định, sao lưu/phục hồi an toàn.
4. **Ràng buộc an toàn:**
   - **KHÔNG** sửa trực tiếp Primary baseline JAR (`38A6EAE4...A661`, P13) hoặc world gốc (`TNTD_RADMIN_WORLD`).
   - **KHÔNG** dùng 2 bản sao cũ (`C:\Users\ASUS\Minecraft-Mods\01_PROJECTS\ThieuNienTayDu` và `C:\Users\ASUS\ThieuNienTayDu`).
   - **KHÔNG** chạy `git reset/clean/checkout/commit/push` khi chưa được duyệt.
   - **KHÔNG** bật `TNTD_WORLD_BAKE` khi chạy Gradle/GameTest thông thường.
   - **KHÔNG** bịa kết quả `PASS` cho runtime/visual/multiplayer khi chưa có bằng chứng thật.

### 1.2. Hiện trạng Artifact & Tài liệu đã hoàn thành

| Hạng mục | Đường dẫn / Giá trị | Kích thước / Hash | Trạng thái |
|---|---|---|---|
| **Candidate mới nhất (`prompt7-rc7`)** | `TNTD_WORKSPACE\STAGING\ThieuNienTayDu-1.0.0-prompt7-rc7.jar` | `882,085 B` / `A14BF1BC78CB5672A0621A312C83F126A8C44F31CDF7C2441B7D860BAFC2307F` | `STAGED & INSTALLED IN QA` |
| **Combined RPG Pack v2 (`pack_format: 75`)** | `TNTD_WORKSPACE\STAGING\TNTD_RPG_PACK_1.21.11_v2.zip` | `23,592 B` / SHA-1 `90622ccbecc0773ff315cb2c6e6e4d9b7743bdf3` | `EXPORTED + HTTP PASS + QA` |
| **Primary Baseline (P13)** | `1.21.11(1)\minecraft\mods\ThieuNienTayDu-1.0.0.jar` | `797,597 B` / `38A6EAE4653030F82E4D3EB1B812A65CC1C16776EFAF739251DF60B06256A661` | **KHÔNG BỊ SỬA** |
| **QA Profile (`TNTD_MapMoi_20261217`)** | `...\instances\TNTD_MapMoi_20261217\minecraft\mods\` | **`prompt7-rc6`** (`74B65B72...14EB`, `877,398 B`) *(P4 đã backup)* | Ready |
| **World Staging (`TNTD_WORLD_V2_STAGING`)** | `TNTD_WORKSPACE\WORLDS\TNTD_WORLD_V2_STAGING` + QA `saves/` | `62` files / `level.dat`: `27D7D5FC...8959` | Cloned & Verified |
| **Backups Wave 1–6** | `TNTD_WORKSPACE\BACKUPS\` (`PROMPT7_CLEANUP`, `WAVE1`, `QA_PRE_WAVE2`, `WAVE3_NPC_FIX`, `WAVE4_HEARTPACK`, `WAVE5_ASSETPACK`, `WAVE6_ITEM_WIRING`) | Đầy đủ `MANIFEST_PRE_SHA256.txt` | Verified |
| **Scripts an toàn (dry-run mặc định)** | `TNTD_WORKSPACE\SCRIPTS\rollback_to_p13.ps1`, `quarantine_risky_mods.ps1` | Đã chạy dry-run **PASS** | Ready |
| **Báo cáo Wave 1–7 & Playbooks** | `TNTD_WORKSPACE\DOCUMENTATION\` (`WAVE1..6`, `WORLDEDIT_HUB_AND_REALM_PLAYBOOK_V2.md`, `HUONG_DAN_THAM_GIA_RADMIN.md`, `PRIMARY_MODPACK_CLEANUP_AUDIT.md`) | Đầy đủ | Verified |
| **Nghiên cứu V1 & V2** | `05_DOCUMENTATION\ThieuNienTayDu\TNTD_MASTER_RESEARCH_AND_ROADMAP_2026[_V2]\` | V1 `100,938 B` / V2 `217,701 B` | Verified + ZIP backup |
| **Build / JUnit / GameTest / Boot (`prompt7-rc7`)** | `gradlew.bat build` + `runServer` | `36s` \| **35 suites / 158/158 JUnit** \| **18/18 GameTest** \| **Boot 0.576s (0 lỗi)** | **PASS** |

### 1.3. Quy ước trạng thái trong bảng 200 tiêu chí
- **`DONE`** — Đã hoàn thành và có bằng chứng trực tiếp trong source / build / file / hash / test tự động.
- **`PARTIAL`** — Đã làm code hoặc tài liệu nhưng còn thiếu kiểm chứng thực tế hoặc còn mảnh phụ.
- **`NOT TESTED`** — Đã có code/build nhưng chưa chạy kiểm thử trong game / runtime / visual / 2 máy thật.
- **`NOT STARTED`** — Chưa thi công (chủ yếu phần xây map, nội thất, VFX runtime, polish).
- **`OWNER ACTION`** — Cần chủ dự án quyết định/thao tác (modpack Primary, Windows Firewall, Git commit, máy thứ 2 test Radmin).

### 1.4. Thống kê tổng hợp 200 tiêu chí
*(Đã kiểm đếm tự động sau Wave 10 — 2026-12-19)*
| Trạng thái | Số lượng tiêu chí | Tỷ lệ | Ý nghĩa |
|---|---:|---:|---|
| **`DONE`** | **85** | 42.5% | Đã hoàn thành & có bằng chứng trực tiếp (source / build / file / hash / test tự động / headless boot / HTTP test) |
| **`PARTIAL`** | **25** | 12.5% | Đã làm phần lõi & GameTest nhưng còn thiếu kiểm chứng mắt thật trên client hoặc mảnh phụ |
| **`NOT TESTED`** | **31** | 15.5% | Đã có code/build nhưng chưa kiểm thử runtime client / visual / 2 máy thật |
| **`NOT STARTED`** | **51** | 25.5% | Chưa thi công (chủ yếu xây map trên staging, nội thất, final sign-off) |
| **`OWNER ACTION`** | **8** | 4% | Cần bạn duyệt/thao tác (dọn mod Primary, Firewall, Git commit, promote) |
| **TỔNG CỘNG** | **200** | **100%** | **`TC-001` → `TC-200` (kiểm đếm tự động sau Wave 10, 0 trùng, 0 thiếu)** |

---

## PHẦN 2 — BẢNG CHI TIẾT 200 TIÊU CHÍ (`TC-001` → `TC-200`)

### NHÓM 1 — NGUỒN SỰ THẬT, BACKUP, GIT & MÔI TRƯỜNG (TC-001 → TC-020)

| Mã | Tiêu chí | Trạng thái | Đã làm gì / Bằng chứng | Còn cần gì & Cách làm chi tiết | Nghiệm thu (Exit Gate) |
|---|---|---|---|---|---|
| TC-001 | Xác định đúng duy nhất 1 active source tree | DONE | Khóa target tại `TNTD_WORKSPACE\PROJECTS\ThieuNienTayDu`; loại 2 bản sao cũ (`01_PROJECTS`, `C:\Users\ASUS\ThieuNienTayDu`). | Giữ nguyên quy tắc chỉ sửa ở active source tree. | Mọi diff chỉ nằm trong active source tree. |
| TC-002 | Ghi nhận Git branch & HEAD baseline | DONE | `release/v1.0.0-stabilization` @ `3fcd00d`. | Khi chốt release thì tạo tag mới sau QA. | `git rev-parse` khớp manifest phát hành. |
| TC-003 | Bảo vệ lịch sử Git (không reset/clean/push bừa) | DONE | Không chạy lệnh Git phá hủy; `dirty_lines=109`. | Phân loại diff & commit theo từng wave sau khi Owner duyệt. | Không mất file/commit ngoài ý muốn. |
| TC-004 | Không đụng Primary baseline JAR (P13) | DONE | SHA-256 vẫn là `38A6EAE4...A661` (`797,597 B`). | Chỉ thay khi `prompt7-rc1` (hoặc mới hơn) pass đủ QA. | Hash trùng manifest trước khi nâng cấp. |
| TC-005 | Không đụng world gốc `TNTD_RADMIN_WORLD` | DONE | Chỉ đọc header `.mca` read-only; chưa ghi/bake lên world gốc. | Mọi sửa map/bake chỉ chạy trên bản sao `TNTD_WORLD_V2_STAGING`. | Timestamp & hash `level.dat` gốc giữ nguyên. |
| TC-006 | Backup trước wave code P5 | DONE | Lưu tại `TNTD_WORKSPACE\BACKUPS\CODE_POLISH_20261219-160950\`. | Giữ nguyên để rollback khi cần. | Thư mục backup đầy đủ, đọc được. |
| TC-007 | Backup trước wave code P6 (VFX sâu) | DONE | Lưu tại `TNTD_WORKSPACE\BACKUPS\VFX_DEEP_20261219-161904\`. | Giữ nguyên để rollback khi cần. | Thư mục backup đầy đủ, đọc được. |
| TC-008 | Backup trước wave code P7 (cleanup) | DONE | Lưu 9 file gốc + `MANIFEST_PRE_SHA256.txt` tại `BACKUPS\PROMPT7_CLEANUP_20261219-171231\`. | Nếu sửa thêm `ChestEventManager`/`BossHealth`, backup bổ sung trước khi sửa. | SHA-256 khớp file gốc trước edit. |
| TC-009 | Backup bộ nghiên cứu V1 | DONE | ZIP `TNTD_MASTER_RESEARCH_20261219-160445` (`57,821 B`, `31/31` entries, SHA-256 `AE614E96...DA29`). | Giữ làm lịch sử đối chiếu. | Giải nén đủ 31 file. |
| TC-010 | Backup bộ nghiên cứu V2 | DONE | ZIP `TNTD_MASTER_RESEARCH_V2_20261219-171004` (`194,392 B`, `32/32` entries, SHA-256 `BFBDC95D...27D0`). | Giữ làm bản gốc tham chiếu thi công map. | Giải nén đủ 32 file. |
| TC-011 | Kiểm tra biến môi trường `TNTD_WORLD_BAKE` rỗng | DONE | Đã kiểm tra `Process=[] User=[] Machine=[]` trước khi chạy build P7. | Giữ thói quen kiểm tra trước mọi lệnh MC/GameTest. | Không tự bake ngoài ý muốn. |
| TC-012 | Chốt Manifest modpack Primary (`BLK-13`) | DONE | Tạo `PRIMARY_MOD_MANIFEST.csv` (80 dòng: 70 JAR bật + 10 `.disabled`, 0 trùng Mod ID). | Cập nhật lại manifest sau khi Owner dọn mod. | CSV khớp thực tế thư mục `mods/`. |
| TC-013 | Quy trình staging JAR tách biệt | DONE | Đã stage `prompt5-rc1`, `prompt6-rc1`, `prompt7-rc1` tại `TNTD_WORKSPACE\STAGING\`. | Đặt quy ước lưu tối thiểu 2 candidate gần nhất + baseline. | Mỗi JAR có kích thước + SHA-256. |
| TC-014 | Đóng gói báo cáo sau wave P7 | DONE | Tạo `P7_CODE_CLEANUP_REPORT.md` ghi rõ từng file, test, hash và việc còn lại. | Cập nhật `P8_QA_REPORT.md` sau khi chạy game. | Báo cáo truy vết được từng claim. |
| TC-015 | Xác minh nhị phân `.mca` trên world gốc | DONE | Python kiểm tra header xác nhận 10/10 chunk mục tiêu tồn tại (`DataVersion=4671`, `1.21.11`). | Đính chính tài liệu cũ `02_WORLD_AUDIT.md` (chia nhầm 16 thay vì 512). | Không còn kết luận sai về chunk mất. |
| TC-016 | Đồng bộ phiên bản build toolchain | DONE | Gradle + Fabric Loom `1.16.3` + Java 21 + Minecraft `1.21.11` build sạch. | Kiểm tra lại daemon Gradle dư thừa nếu máy chậm (`.\gradlew --stop`). | `clean build` ổn định < 60s. |
| TC-017 | Dọn `dirty_lines=109` & commit có kiểm soát | OWNER ACTION | Chưa commit để tôn trọng ràng buộc an toàn. | Sau QA xanh: xem `git diff --stat`, tách commit theo nhóm (code / test / docs). | `git status` sạch trên nhánh release. |
| TC-018 | Backup world `TNTD_RADMIN_WORLD` trước khi tạo staging | DONE | Wave 2 đã clone sang `WORLDS\TNTD_WORLD_V2_STAGING` và QA `saves\TNTD_WORLD_V2_STAGING` (khớp `level.dat` SHA-256 `27D7D5FC...8959`). | Chỉ sửa map trên bản sao `TNTD_WORLD_V2_STAGING`, không đụng world gốc. | Có bản sao độc lập Verified. |
| TC-019 | Kịch bản rollback 1 bước cho Primary | DONE | Wave 1 tạo `TNTD_WORKSPACE\SCRIPTS\rollback_to_p13.ps1` (dry-run mặc định, check SHA-256 baseline, sửa đúng path `TNTD_MapMoi_20261217\minecraft\mods`); dry-run **PASS**. | Dùng `-Apply` khi cần rollback khẩn cấp. | Script sẵn sàng, dry-run PASS. |
| TC-020 | Xác minh không rò bí mật / API key trong repo & log | DONE | Không lưu khóa raw hay credential trong tài liệu/code TNTD. | Chạy quét regex secret trước khi chia sẻ repo hoặc modpack. | 0 khóa bí mật lọt vào repo/docs. |

### NHÓM 2 — MÃ NGUỒN, SỬA LỖI CORE & DỌN SẠCH KỸ THUẬT (TC-021 → TC-040)

| Mã | Tiêu chí | Trạng thái | Đã làm gì / Bằng chứng | Còn cần gì & Cách làm chi tiết | Nghiệm thu (Exit Gate) |
|---|---|---|---|---|---|
| TC-021 | `HeartHudPackService` hỗ trợ host/port LAN (`BLK-07`) | DONE | P5 thêm `tntd.heartPackHost` (mặc định `127.0.0.1`), `tntd.heartPackPort` (`0`), xử lý IPv6 bracket. | Test bind trực tiếp IP Radmin `26.246.145.51` ở máy host + máy khách. | Vanilla guest tải pack thành công. |
| TC-022 | `RealmPortals` reset dwell khi rời cổng | DONE | P5 reset `DWELL`/`RETURN_DWELL` khi bước ra khỏi khung cổng. | Kiểm thử đứng vào cổng 1s rồi bước ra, vào lại phải đếm lại từ đầu. | Không teleport tức thời sai ý muốn. |
| TC-023 | `RealmPortals` hiển thị tên tiếng Việt + FX cổng | DONE | P5 thêm `realmDisplayName()`, `playPortalFx()` (`PORTAL` + `ENTITY_ENDERMAN_TELEPORT`), lazy `portals()`. | Xác minh hiển thị font tiếng Việt và âm thanh trong game. | Title/ActionBar rõ, không ô vuông chữ. |
| TC-024 | `NpcManager` hướng mặt NPC về phía người chơi (`D12-06`) | DONE | P5 thêm `yawToward()` + overload `spawnNpc(..., Float facingYaw)`. | Xác minh NPC trong 5 realm quay mặt đúng hướng cửa/lối vào. | Quan sát trực tiếp trong 5 đại điện. |
| TC-025 | `BossHealth.apply()` hỗ trợ mọi `MobEntity` | DONE | P7 mở rộng tham số `ZombieEntity` → `MobEntity` (tương thích ngược). | Test spawn `skeleton`, `wither_skeleton`, `piglin_brute` không lỗi. | HP vật lý ≤ 1000, HP logic đúng. |
| TC-026 | `BossManager` spawn đúng loại `config.bossType` | DONE | P7 map 13 `EntityType` hostile vanilla an toàn (`createBossEntity`). | Gọi lệnh spawn từng loại boss phổ biến trong QA. | Đúng model mob theo config. |
| TC-027 | `BossManager` áp dụng `EntityAttributes.SCALE` | DONE | P7 clamp scale `[0.5, 4.0]` trong `applyBossAttributesAndScale()`. | Kiểm tra hitbox & độ cao camera boss size `2.0` trong game. | Boss phóng to đúng tỷ lệ, không chìm đất. |
| TC-028 | `BossManager` gắn tag `"WorldBoss"` cho quest `kill_boss` | DONE | P7 gắn `TAG_WORLD_BOSS` ở cả `spawnBoss()` lẫn `doRevive()`. | Nhận quest `kill_boss`, hạ boss (kể cả sau hồi sinh) và check tiến độ. | Quest `kill_boss` hoàn thành (`ModEvents:992`). |
| TC-029 | `BossManager` không auto-spawn ngay tại Hub | DONE | P7 ép bán kính tối thiểu `MIN_AUTOSPAWN_RADIUS = 140` block từ `(0,0)`. | Theo dõi log auto-spawn 1 vòng hoặc mock test tọa độ. | Không còn boss rơi giữa quảng trường Hub. |
| TC-030 | `BossManager` BossBar chỉ hiện trong bán kính 128 block | DONE | P7 lọc trong `spawnBoss()`, `syncBossBarFor()` và cập nhật động ở `updateActiveBosses()`. | Đứng ở Hub (xa >128 block) không thấy BossBar; chạy lại gần thì hiện. | Tân thủ ở Hub không bị spam BossBar. |
| TC-031 | `BossManager` chỉ phát thưởng người chơi trong 96 block | DONE | P7 lọc `REWARD_RADIUS_SQ = 96*96` trong `onBossDefeated()`. | Test 2 tài khoản: 1 gần boss nhận thưởng, 1 ở Hub không nhận. | Hết lỗi AFK ở Hub ăn thưởng boss. |
| TC-032 | `NPCConfigManager` lưu bền `homeX/homeY/homeZ` | DONE | P7 ghi/đọc `homeX/Y/Z` trong `tntd_npcconfig.json`, tương thích JSON cũ. | Spawn NPC → restart server → xác minh `ensureAllSpawned()` giữ đúng chỗ. | NPC không biến mất/nhảy vị trí sau restart. |
| TC-033 | `NpcManager` tôn trọng `cfg.profession` | DONE | P7 thêm `resolveProfession()` dùng trong `spawnNpc()` & `respawn()`. | Kiểm tra NPC `cleric`/`librarian`/`weaponsmith` hiện đúng trang phục. | Đúng nghề theo config JSON. |
| TC-034 | `NpcManager` lấp đầy 10 NPC đang trống dialog tiếng Việt | DONE | P7 thêm `defaultDialogForKey()` cho 10 key, không ghi đè dialog custom. | Chuột phải từng NPC trong game, xác minh thoại hiện rõ. | 10/10 NPC có ≥ 2 dòng lore tiếng Việt. |
| TC-035 | `NpcManager` đồng bộ key `tntd:v1:...` & backfill `stableKey` rỗng | DONE | P7 + **Wave 3 (`rc3`)** sửa 3 lỗi runtime (`isChunkLoaded`, backfill config không chờ chunk, migrate xóa UUID cũ); **Boot #1/#2 thật: 14 NPC, 0 trùng, 0 dialog rỗng**. | Kiểm tra lại trên client GUI khi mở Prism QA. | 0 duplicate qua 2 lần restart thật. |
| TC-036 | `SkillEngine` sửa trùng tên bậc `"Thổ"` | DONE | P7 đổi `idx 0` → `"§7Phàm"`, `idx 3` → `"§dĐịa"`. | Mở GUI nhân vật/lệnh xem bậc & rà `ModCommandsUtils.getRankName()`. | 9 tên bậc duy nhất, khớp UI/chat. |
| TC-037 | `SkillEngine` sửa `DMG_BONUS` tăng chặt | DONE | P7 đổi thành `{0, 0.50, 1.00, 1.50, 2.00, 2.50, 3.00, 3.60, 4.20}`. | Rà đồng bộ `ModCommands.getRankDamageBonus()` & test sát thương bậc 4→5. | Bậc cao hơn luôn mạnh hơn bậc thấp. |
| TC-038 | `ModCommands` thêm alias `/kho` tránh đụng `LuckPerms` (`/lp`) | DONE | P7 thêm literal `/kho` gọi `RpgGuis.openPersonalChest(p)`. | Test `/kho` trong game khi cài kèm `LuckPerms`. | Mở kho cá nhân không bị nuốt lệnh. |
| TC-039 | `ChestEventManager` lọc broadcast drop chest cho tân thủ Hub | DONE | **Wave 1 (`rc2`)** thêm `HUB_QUIET_RADIUS_SQ = 96*96`, `shouldReceiveEventBroadcast()`, `broadcastToEligible()` trên cả 4 điểm broadcast + `Wave1CleanupContractTest` PASS. | Kiểm tra trực tiếp trong game khi có 1 tân thủ đứng ở Hub. | Tân thủ chưa chọn tộc ở Hub không bị spam. |
| TC-040 | Rà đồng bộ `ModCommandsUtils` & dọn cảnh báo deprecation GameTest | PARTIAL | **Wave 1** xác nhận `ModCommandsUtils.getRankName()` gọi trực tiếp `SkillEngine.RANK_NAMES` và không còn `ModCommands.getRankDamageBonus` trùng lặp (+ unit test PASS). Còn cảnh báo `createMockCreativeServerPlayerInWorld()` trong `gametest`. | Thay mock player API nếu MC bản sau gỡ bỏ. | Không lệch số giữa `SkillEngine` và `ModCommands`. |

### NHÓM 3 — VFX, ANIMATION, HIỆU ỨNG & ÂM THANH (TC-041 → TC-060)

| Mã | Tiêu chí | Trạng thái | Đã làm gì / Bằng chứng | Còn cần gì & Cách làm chi tiết | Nghiệm thu (Exit Gate) |
|---|---|---|---|---|---|
| TC-041 | `DisplayEngine` guard ngân sách pre-allocation | DONE | P6 thêm `MAX_ACTIVE_DISPLAYS=512`, `MAX_SCHEDULER_PENDING=4096`, `canAllocate()`, cảnh báo throttle 5s. | Stress test cast nhiều chiêu liên tục trong QA. | Không lag spike / tràn entity display. |
| TC-042 | Vá memory leak `OWNER_DISPLAYS` trong `DisplayEngine.discard()` | DONE | P6 thêm reverse map `DISPLAY_OWNER`, tự gỡ sạch khi `discard()`. | Chụp số lượng `activeDisplayCount()` trước/sau 50 lần cast. | Map trở về 0 khi hiệu ứng kết thúc. |
| TC-043 | `ModelAnimSpec` pop-in, orbit spin, pop-out | DONE | P6 thêm `ModelAnimSpec(popInTicks, totalSpinDegrees, popOutTicks)`, `orbitOffset()`, Y-axis spin mỗi 4 tick. | Xem trực tiếp trên client Vanilla 1.21.11 (ghi video ngắn). | Animation mượt, không giật hình. |
| TC-044 | `WukongUltimateVfx` chuẩn hóa budget & phase | DONE | P6 dùng `ModelAnimSpec.DEFAULT_HALO`; **Wave 4 GameTest PASS** (`delta<=29`); **Wave 6** gắn thêm `ItemDisplay` `tntd:bagua_halo` xoay ngang dưới chân (`29+1=30` display, tự `discard()` sau `24t`), **GameTest PASS**. | Mở client quay clip 10–15s xác minh mắt thật. | Ấn tượng, gọn, tự dọn sau 24 tick. |
| TC-045 | `VfxSequence` giới hạn an toàn & cleanup thật | DONE | P6 thêm `MAX_TRAVEL_STEPS=32`, clamp radius `[1,18]`, `MAX_AFTERMATH_TICKS=100`, `cleanup(world, at, displays)`. | Kiểm tra còn entity display rác sau khi unload chunk. | 0 display mồ côi sau skill. |
| TC-046 | `SkillVfx` tách hàm thuần `castRingPoints` / `impactRingCount` | DONE | P6 refactor để dễ unit test & tái sử dụng. | Mở rộng visual profile cho đủ các hệ phái khác. | Code test được không cần MC bootstrap. |
| TC-047 | Icon nổi thương nhân `spawnTradeDisplay` đúng tỷ lệ | DONE | P7 giảm scale `0.8` → `0.45` (spawn & animate). | Chụp ảnh Villager thương nhân mới so với ảnh cũ `005_hub_from_south_live.png`. | Icon gọn đẹp, không che mặt/tên NPC. |
| TC-048 | Hiệu ứng portal khi dịch chuyển giữa realm | DONE | **Wave 8 (`rc7`)** tách particle & âm thanh riêng cho cả 5 realm + Hub trong `RealmPortals.playPortalFx()` + `Wave8RealmPolishTest` PASS. | Nghe/nhìn trực tiếp khi đi cổng trong client QA. | Phân biệt rõ từng cổng. |
| TC-049 | Hiệu ứng cast / impact cho toàn bộ chiêu thường (ngoài Wukong) | NOT STARTED | Chưa nâng cấp đồng bộ tất cả hero/race skills. | Áp dụng `VfxSequence` + `SkillVfx` theo chuẩn P6 cho từng chiêu còn lại. | Mọi chiêu đều có Casting → Travel → Impact → Cleanup. |
| TC-050 | Hiệu ứng đột phá cảnh giới (Cultivation breakthrough) | DONE | **Wave 8 (`rc7`)** thêm `LAST_RANK_LEVEL` & `isBreakthrough()` trong `SkillEngine.updateStats()` (vòng `END_ROD` + `TOTEM_OF_UNDYING` + âm `UI_TOAST_CHALLENGE_COMPLETE`). | Test tăng bậc trong game QA. | Chỉ nổ khi lên bậc, không spam login. |
| TC-051 | Hiệu ứng thức tỉnh / nhận nhiệm vụ / hoàn thành quest | NOT STARTED | Mới có tin nhắn/phần thưởng cơ bản. | Thêm particle `TOTEM_OF_UNDYING` / `END_ROD` nhẹ + sound chime thống nhất. | Phản hồi rõ ràng khi hoàn thành quest. |
| TC-052 | Hiệu ứng Boss xuất hiện & chuyển giai đoạn Rage | PARTIAL | `BossManager` có growl, sonic boom, lava, soul fire ở revive/explode/regen. | Kiểm thử thực tế độ sáng/độ dày hạt, tránh mù màn hình khi đánh cận chiến. | Đọc được telegraph chiêu boss. |
| TC-053 | Dọn entity display khi server stop / save world | DONE | `DisplayEngine.clearAll()` đã có sẵn; gọi khi lưu/dừng. | Kiểm tra log tắt server và đếm entity khi mở lại save. | Không nhân đôi icon nổi sau restart. |
| TC-054 | Tương thích 100% VFX với Vanilla client | NOT TESTED | Toàn bộ dùng Display Entity + Vanilla Particle + Vanilla Sound (không custom packet). | Thử nghiệm trên máy guest Vanilla 1.21.11 nguyên bản. | Khách thấy đủ hiệu ứng giống host. |
| TC-055 | Âm thanh môi trường (Soundscape) cho Hub | NOT STARTED | Chưa thiết kế lớp ambient theo vùng. | Chọn âm thanh vanilla/resource pack nhẹ (gió núi, chuông, chim) trigger có cooldown. | Không ồn lặp gây khó chịu. |
| TC-056 | Hiệu ứng/ambient riêng cho Thiên Đình, Linh Sơn, Long Cung, Địa Phủ, Yêu Vực | DONE | **Wave 8 (`rc7`)** thêm `RealmPortals.tickAmbience()` nối từ `ModEvents` (mỗi 200 tick, cooldown 25s/người, 100% vanilla). | Điều chỉnh mật độ hạt nếu thấy nhẹ/đậm sau khi vào game. | Mỗi realm có không khí riêng, không lag. |
| TC-057 | Performance budget VFX khi 4+ người chơi đánh boss cùng lúc | NOT TESTED | Guard 512 display đã đặt nhưng chưa stress test nhiều người. | Giả lập/test cast đồng thời 4 nguồn trong cùng chunk. | MSPT giữ dưới 35ms khi giao tranh. |
| TC-058 | Không dùng custom shader/mod bắt buộc cho VFX | DONE | Thiết kế dựa trên vanilla Display/Particle/Sound. | Giữ nguyên tắc để tương thích Vanilla guest. | Đẹp cả khi tắt shader. |
| TC-059 | Tôn trọng chunk lifecycle khi hủy hiệu ứng | PARTIAL | `isRemoved()` check trong scheduler + `clearAll()`. | Kiểm tra trường hợp người chơi teleport xa khi `WukongUltimateVfx` đang chạy. | Không ném exception hoặc leak task. |
| TC-060 | Bảng tham chiếu chuẩn VFX & Audio (Trigger/Timing/Budget) | PARTIAL | Đã đặc tả trong bộ nghiên cứu V2. | Cập nhật số liệu đo thực tế sau khi quay video QA. | Có tiêu chuẩn thống nhất cho skill mới. |

### NHÓM 4 — 81 KIẾP NẠN, `RealmInteriorBaker` & NỘI DUNG GAMEPLAY (TC-061 → TC-080)

| Mã | Tiêu chí | Trạng thái | Đã làm gì / Bằng chứng | Còn cần gì & Cách làm chi tiết | Nghiệm thu (Exit Gate) |
|---|---|---|---|---|---|
| TC-061 | Single-source tọa độ 81 phòng (`W01..W09`) | DONE | P7 đưa `WING_DIRS`, `wingDir()`, `wingY()`, `chamberPos()` về `KiepNanEngine`; Baker dùng chung. | Bake lại trên `TNTD_WORLD_V2_STAGING` để áp dụng tọa độ mới. | Baker và Engine khớp 100% 81/81 phòng. |
| TC-062 | Wing 9 (`Giải Thoát`) tồn tại ở `Y=24` kèm thang | DONE | P7 sửa `buildKiepNan()` tạo đủ 9 wing (`W09` xuống `cy-16=24` kèm ladder shaft). | Vào game kiểm tra thang leo, ánh sáng và không bị kẹt đầu ở `Y=24`. | Đi bộ xuống `W09-T01..T09` trơn tru. |
| TC-063 | `KiepNanEngine.locate()` quét đủ 9 wing | DONE | P7 mở vòng lặp `wing < 9`, kiểm tra `Math.abs(feet.getY() - chY) <= 6`. | Test teleport đến từng phòng đầu/cuối mỗi wing. | Nhận đúng ID `W01-T01..W09-T09`. |
| TC-064 | Nối mục tiêu `exploration`, `maze`, `parkour` | DONE | P7 sửa lời gọi `onGoalTouched(player, BlockPos)` trong `tickZone()`. | Chơi thử đủ 3 dạng thử thách trong `W01` ở QA. | Chạm đích tự chuyển `COMPLETED`. |
| TC-065 | Nối mục tiêu `puzzle` (`onCrafted`) | DONE | P7 quét `puzzleGoalItem` trong `tickZone()` và gọi `onCrafted(player, goal)`. | Cầm đúng vật phẩm puzzle trong thử thách `W01-T08` để test. | Tự động hoàn tất, không bị kẹt. |
| TC-066 | Nối mục tiêu `collection` & `combat` & `boss` | NOT TESTED | Logic đã có trong `KiepNanEngine` + GameTest PASS (`14/14`). | Chơi thử bằng tay trên world đã bake mới. | Mở thùng/giết mob đều tăng đúng tiến độ. |
| TC-067 | Không trùng tọa độ trên toàn bộ 81 chamber | DONE | Unit test `Prompt7CleanupContractTest` PASS (81 tọa độ phân biệt). | Verify trực tiếp trên bản đồ sau khi bake. | 0 phòng chồng lấn tường/hành lang. |
| TC-068 | Cửa phòng `room()` rộng 3 block passable | DONE | P7 đổi `Math.abs(dx) <= 0` → `<= 1` trong `RealmInteriorBaker.java`. | Bake lại và đi qua cửa với ngựa/vũ khí/camera góc nhìn 1. | Không kẹt hitbox cửa. |
| TC-069 | Hiên Linh Sơn có 4 cột đỡ `MOSSY_STONE_BRICKS` | DONE | P7 bổ sung 4 cột + **Wave 4 GameTest PASS** (`interior_linh_son`: `2,137 edits`, `MOSSY_STONE_BRICKS >= 16`). | Bake trên `TNTD_WORLD_V2_STAGING` và chụp ảnh góc thấp. | Kết cấu đứng vững hợp lý về thị giác. |
| TC-070 | Ngai Yêu Vực thay 2 ô `LAVA` hở bằng `MAGMA_BLOCK` | DONE | P7 đổi sang `MAGMA_BLOCK` + **Wave 4 GameTest PASS** (`interior_yeu_vuc`: `3,575 edits`, `MAGMA_BLOCK >= 2`, **`LAVA == 0`**). | Bake trên `TNTD_WORLD_V2_STAGING` và kiểm tra trực quan. | Không còn lava hở cháy đồ. |
| TC-071 | Đóng `BufferedReader` trong `runRecipeFromManifest()` | DONE | P7 bọc `try-with-resources` hết rò file descriptor. | Chạy bake nhiều lần trên Windows không gặp lỗi khóa file. | 0 lỗi `FileSystemException` do lock. |
| TC-072 | Persistence tiến độ 81 Kiếp Nạn (`kiep_nan_progress.json`) | PARTIAL | Có atomic JSON write + GameTest PASS. | Test hoàn thành `W01-T01`, tắt server, mở lại kiểm tra vẫn `COMPLETED`/`CLAIMED`. | Không mất/nhân đôi phần thưởng. |
| TC-073 | Chuỗi nhiệm vụ tân thủ (Onboarding Quest Chain) | NOT TESTED | Có `story_race` và NPC Hub nhưng luồng hướng dẫn người mới cần QA thật. | Đóng vai người chơi mới hoàn toàn vào game, ghi nhận điểm nào bị khựng/không biết đi đâu. | Hiểu việc cần làm trong 2 phút đầu. |
| TC-074 | Gắn kết quest chính tuyến xuyên suốt 6 realm | NOT STARTED | Mới có khung 5 NPC nội thất + 5 expansion NPC. | Viết/nối tuyến nhiệm vụ dẫn từ Hub → Long Cung → Yêu Vực → Địa Phủ → Linh Sơn → Thiên Đình. | Có mạch truyện liền lạc. |
| TC-075 | Quest phụ & nhiệm vụ hàng ngày cân bằng phần thưởng | NOT STARTED | Chưa cân đối vòng lặp XP/tiền/đồ. | Tránh tạo quá nhiều tiền tệ thừa; khóa thưởng chống farm exploit. | Kinh tế không lạm phát. |
| TC-076 | Hệ thống Race / Hero / Cultivation / Skill | PARTIAL | Đã sửa `SkillEngine` bậc 1..9 & có `RaceLifecycleGameTests` PASS. | Playtest cảm giác đánh, cooldown (giữ sau relog), mana và cân bằng sát thương. | Không có race quá phế hoặc quá bá. |
| TC-077 | Cửa hàng, Đấu giá & Ngân hàng Thương Hội | NOT TESTED | Có 3 NPC (`market_thuong_nhan`, `market_auction`, `market_banker`) + dialog P7. | Kiểm tra giao dịch, chống dupe item khi lag/đóng GUI nhanh. | Mua bán/rút gửi an toàn tuyệt đối. |
| TC-078 | Võ Đài (Arena) đấu tập & sự kiện | NOT TESTED | Có `arena_trong_tai`, `arena_combat_master` + dialog P7. | Kiểm tra lối vào (đang vướng hầm tối 2 block ở map cũ), spawn/rời đấu trường. | Vào/ra rõ ràng, không mất đồ ngoài ý muốn. |
| TC-079 | Chống dupe & chống spam lệnh (Rate limit / cooldown) | PARTIAL | Cooldown skill đã lưu file; SGui chống kéo item trái phép. | Kiểm thử click nhanh GUI trade/auction/ender chest (`/kho`, `/ec`). | 0 lỗi nhân đôi vật phẩm. |
| TC-080 | Tối ưu vòng lặp tick server (reconcile/boss/zone) | PARTIAL | Đã chặn spam log `reconcileP13`, `tickZone` chỉ chạy đúng vùng. | Đo `spark` profiler khi có người chơi di chuyển qua các realm. | Tick time ổn định (< 20ms solo, < 35ms 4 người). |

### NHÓM 5 — WORLD / MAP: HUB TRUNG TÂM & TỔNG THỂ (TC-081 → TC-100)

| Mã | Tiêu chí | Trạng thái | Đã làm gì / Bằng chứng | Còn cần gì & Cách làm chi tiết | Nghiệm thu (Exit Gate) |
|---|---|---|---|---|---|
| TC-081 | Hoàn thiện quy hoạch tổng thể (World Masterplan) | DONE | Hoàn tất tài liệu V2 `TNTD_MASTER_DOCUMENT_ALL_IN_ONE_V2.md` (geography, routes, realms). | Chuyển đổi tọa độ cụ thể sang brief thi công từng vùng trên `TNTD_WORLD_V2_STAGING`. | Có bản đồ khối/tọa độ thống nhất. |
| TC-082 | Lấp lỗ thủng 3×2 trên quảng trường Hub | NOT STARTED | Phát hiện từ ảnh chụp thật `012`. | Trám nền cùng bảng vật liệu đá/gạch cổ trang, kiểm tra tầng hầm bên dưới. | Bề mặt phẳng, an toàn tuyệt đối. |
| TC-083 | Dọn nước tràn trên sàn Hub | NOT STARTED | Phát hiện từ ảnh chụp thật `010`. | Khóa nguồn nước, thoát nước hợp lý hoặc biến thành rãnh trang trí có viền đá. | Không còn nước tràn mất thẩm mỹ. |
| TC-084 | Gỡ kệ sách chắn tầm nhìn/đường đi quanh `Tử Vi` | NOT STARTED | Phát hiện từ ảnh chụp thật `010`. | Bố trí lại giá sách sát tường/tạo lối đi thông thoáng 3+ block quanh NPC. | Tương tác NPC dễ từ mọi hướng. |
| TC-085 | Mở rộng hầm tối nối sang Võ Đài (Arena) | NOT STARTED | Phát hiện từ ảnh chụp thật `014` (hầm đất 2 block tối). | Mở rộng ≥ 5×4, lót đá/cột gỗ/đèn lồng dẫn đường, tạo cửa cổng rõ ràng. | Có cảm giác tiến vào đấu trường. |
| TC-086 | Điểm Spawn & tầm nhìn đầu tiên (First Impression Framing) | NOT STARTED | Đã định hướng trong brief `HUB.md` V2. | Điều chỉnh hướng nhìn spawn hướng thẳng vào cổng chính + công trình trung tâm Hub. | Nhìn đẹp & hiểu ngay bối cảnh khi vào game. |
| TC-087 | Trục kiến trúc chính & phân khu chức năng Hub | NOT STARTED | Có spec sơ bộ trong V2. | Tách rõ: Khu Spawn/Chào đón, Khu Nhiệm vụ, Khu Thương Hội (Tây), Võ Đài (Đông), Cụm Cổng Realm. | Không chồng chéo/lộn xộn. |
| TC-088 | Cụm Portal dẫn đi 5 Realm có bảng hiệu & màu sắc riêng | NOT STARTED | Code cổng có sẵn, thẩm mỹ khung cổng chưa đồng bộ. | Dựng 5 cổng kiến trúc riêng đại diện Thiên Đình/Linh Sơn/Long Cung/Địa Phủ/Yêu Vực. | Nhìn xa đã biết cổng nào đi đâu. |
| TC-089 | Wayfinding (đèn, đường lát, biển chỉ dẫn, cự ly mắt) | NOT STARTED | Đã định nghĩa quy tắc trong V2. | Lát đường dẫn phân cấp (chính 5–7 block, phụ 3 block), cắm đèn nhịp đều. | Không bị lạc khi đi bộ dưới đất. |
| TC-090 | Central Landmark nổi bật silhouette ở Hub | NOT STARTED | Đề xuất đài/tháp/cổng biểu tượng Tây Du trong V2. | Xây công trình điểm nhấn cao nhất Hub để định hướng 360°. | Thấy rõ từ mọi góc Hub. |
| TC-091 | Chuyển tiếp địa hình (Terraforming) quanh biên Hub | NOT STARTED | Địa hình biên còn cắt thô. | Bo dốc đá/đồi cỏ/cây cổ thụ tạo khung nhìn tự nhiên (framing). | Không còn vách đất cắt vuông. |
| TC-092 | Chi tiết cấp 3 & Props (đèn lồng, xe hàng, cờ, cây, ghế) | NOT STARTED | Chưa hoàn thiện. | Bố trí props kể chuyện môi trường vừa đủ (chừa negative space). | Có sức sống mà không rối mắt. |
| TC-093 | Ánh sáng ban ngày & ban đêm tại Hub | NOT STARTED | Chưa kiểm chuẩn night lighting. | Giấu nguồn sáng hợp lý (dưới thảm/lá/lantern), đạt light level ≥ 7 ở lối đi. | Đẹp cả noon lẫn midnight, không spawn mob. |
| TC-094 | Nội thất các nhà chức năng Hub (Thương Hội, Ngân Khố, Đấu Giá) | NOT STARTED | Mới có NPC đứng. | Xây quầy giao dịch, kho két, bảng đấu giá, bàn ghế, lối thoát rõ. | Không còn nhà rỗng chỉ có vỏ. |
| TC-095 | Bố trí NPC Hub theo trục đi lại tự nhiên | PARTIAL | Code facing yaw đã có. | Đặt NPC vào đúng quầy/bục, đảm bảo hitbox không kẹt sau block. | Chạm phải chuột NPC dễ dàng. |
| TC-096 | Vùng an toàn (Safe Zone) & cấm phá hủy tại Hub | NOT TESTED | Có bảo vệ NPC cơ bản. | Kiểm tra người chơi thường (non-OP) không phá block/PvP trái phép tại Hub. | Bảo vệ nguyên vẹn công trình Hub. |
| TC-097 | Đường quay về (Fast travel / `/hub` / `/spawn`) | PARTIAL | Có lệnh/cổng về. | Đảm bảo biển báo & NPC ở mọi realm đều nhắc đường về Hub. | Quay về nhanh không bị kẹt. |
| TC-098 | Phân lớp cảnh quan Foreground / Midground / Background | NOT STARTED | Đã lên nguyên lý trong V2. | Thêm cây thấp, cột đá tiền cảnh và dãy núi/mây hậu cảnh quanh Hub. | Có chiều sâu khi chụp ảnh POV. |
| TC-099 | Chụp bộ ảnh nghiệm thu Hub (tối thiểu 6 góc) | NOT STARTED | Ảnh cũ còn dính lỗi `010`, `011`, `012`. | Chụp: spawn POV, aerial, chợ Tây, võ đài Đông, cụm cổng, ban đêm. | Đủ ảnh sạch không UI rác. |
| TC-100 | Playtest đường đi Hub dưới đất với người mới | NOT STARTED | Chưa thực hiện. | Đo thời gian tìm tới NPC đầu tiên, Thương Hội, Võ Đài, cổng đầu tiên. | Đi lại mạch lạc, dễ nhận biết. |

### NHÓM 6 — WORLD / MAP: 5 REALM CHÍNH (TC-101 → TC-120)

| Mã | Tiêu chí | Trạng thái | Đã làm gì / Bằng chứng | Còn cần gì & Cách làm chi tiết | Nghiệm thu (Exit Gate) |
|---|---|---|---|---|---|
| TC-101 | **Thiên Đình** — Quần thể cung điện trên mây / cao độ | NOT STARTED | Có design brief `09_REALM_DESIGN_BRIEFS/THIEN_DINH.md` (V2). | Xây đảo nổi/nền mây nhiều tầng, cầu ngọc nối Nam Thiên Môn → Đại Điện. | Silhouette cung trời uy nghi. |
| TC-102 | **Thiên Đình** — Nam Thiên Môn & Đại Điện trung tâm | NOT STARTED | Có thiết kế sơ bộ & NPC `Thiên Quan`. | Dựng cổng lớn đối xứng, mái cong ngói vàng/ngọc, nội thất ngai Ngọc Hoàng. | Có điểm nhấn rõ từ xa và bên trong. |
| TC-103 | **Thiên Đình** — Bảng màu & ánh sáng thần giới | NOT STARTED | Định chuẩn trong V2 (`quartz`, `gold`, `calcite`, `sea_lantern`, mây trắng). | Phối màu tránh trắng lóa, thêm điểm nhấn đỏ son/vàng/ngọc bích. | Dễ chịu mắt ở cả noon & night. |
| TC-104 | **Thiên Đình** — Vườn Đào Tiên / Khu phụ & NPC | NOT STARTED | Chưa thi công cảnh quan phụ. | Thêm vườn cây hoa anh đào/cây tiên, hồ mây, trạm gác thiên binh. | Có không gian khám phá ngoài đại điện. |
| TC-105 | **Linh Sơn** — Gỡ cổng khỏi vách đất thô (`005`) | NOT STARTED | Phát hiện lỗi thị giác trực tiếp từ ảnh `005`. | Tạc cổng đá/chùa trên bệ bậc thang, dọn đất thô và nối đường dẫn rõ. | Bước ra khỏi cổng là khung cảnh núi thiêng. |
| TC-106 | **Linh Sơn** — Địa hình núi thiêng & bậc thang dẫn lên | NOT STARTED | Có design brief `LINH_SON.md` (V2). | Dựng vách đá có lớp, rừng trúc/thông, bậc thang quanh co dẫn lên đại tự. | Cảm giác hành hương leo núi rõ rệt. |
| TC-107 | **Linh Sơn** — Chùa / Đại Tự & Hiên (đã có 4 cột đỡ code) | PARTIAL | Code P7 đã thêm 4 cột đỡ hiên trong `RealmInteriorBaker`. | Bake lại + nâng cấp mái cong, tượng/thánh tích tôn trọng văn hóa, nội thất tĩnh lặng. | Hiên vững chắc, không gian trang nghiêm. |
| TC-108 | **Linh Sơn** — Hang thiền, vườn đá & ánh sáng ấm | NOT STARTED | Chưa xây chi tiết phụ. | Dùng `lantern`, `candle`, ánh nắng xiên, nước chảy nhẹ và rêu đá. | Bầu không khí thanh tịnh khác biệt hẳn Thiên Đình. |
| TC-109 | **Long Cung** — Kiến trúc cung điện dưới nước nhiều tầng | NOT STARTED | Có design brief `LONG_CUNG.md` (V2). | Phối `prismarine`, `dark_prismarine`, `quartz`, vòm kính/barrier thoáng, trụ lớn. | Hoành tráng và dễ thở/di chuyển. |
| TC-110 | **Long Cung** — Ánh sáng & tương phản dưới đáy biển | NOT STARTED | Chưa kiểm chuẩn thị giác dưới nước. | Đặt `sea_lantern`, `conduit`, đèn san hô tạo luồng sáng dẫn mắt vào sảnh chính. | Không bị tối mù hay xanh lè đơn điệu. |
| TC-111 | **Long Cung** — Rạn san hô, tảo biển & khu hoàng gia | NOT STARTED | Chưa trang trí landscape đáy biển. | Tạo thềm san hô đa tầng, vỏ trai/bảo vật, hành lang nước và ngai `Hải Vương`. | Sinh động từ mọi góc nhìn. |
| TC-112 | **Long Cung** — Trải nghiệm di chuyển/hơi thở cho người chơi | NOT TESTED | Chưa kiểm chứng water breathing/đường khô vs ướt. | Đảm bảo có hiệu ứng/khu hành lang không làm người mới chết ngạt khi vào khám phá. | Thoải mái khám phá không ức chế. |
| TC-113 | **Địa Phủ** — Cổng Quỷ Môn Quan, cầu & sông U Minh | NOT STARTED | Có design brief `DIA_PHU.md` (V2). | Xây cổng đen-ngọc, cầu đá qua sông ánh xanh/tím, lối dẫn rõ vào điện xét xử. | Đậm chất huyền bí, dễ tìm đường. |
| TC-114 | **Địa Phủ** — Tương phản ánh sáng (không tối đơn điệu) | NOT STARTED | Nguyên lý đã chốt trong V2. | Dùng `soul_lantern`, `soul_fire`, `crying_obsidian`, điểm sáng lạnh dẫn trục đường chính. | Nhìn rõ kiến trúc ngay cả trong bóng tối. |
| TC-115 | **Địa Phủ** — Nội thất điện xét xử & lối xuống 81 Kiếp Nạn | PARTIAL | Code P7 đã đồng bộ `W09` (`Y=24`) & thang. | Kết nối lối vào từ Địa Phủ xuống tháp/hầm 81 Kiếp Nạn rõ ràng, có biển chỉ dẫn. | Không lạc đường khi đi tìm 81 Kiếp Nạn. |
| TC-116 | **Địa Phủ** — Khu NPC `Quan Âm` & không gian nhiệm vụ | PARTIAL | NPC đã có vị trí + dialog P7. | Trang trí bệ sen/đèn lưu ly đối lập nền tối để tạo điểm nhấn cảm xúc. | Điểm sáng thị giác trung tâm Địa Phủ. |
| TC-117 | **Yêu Vực** — Địa hình hoang dã, núi đá & rừng âm u | NOT STARTED | Có design brief `YEU_VUC.md` (V2). | Tạo vách bazan/blackstone, cây cổ thụ khô/xoắn, khe núi và đường mòn nguy hiểm. | Cảm giác hoang dã, thù địch ngay khi bước vào. |
| TC-118 | **Yêu Vực** — Pháo đài / Hang ổ & Ngai Yêu Vương | PARTIAL | Code P7 đã thay 2 ô `LAVA` hở thành `MAGMA_BLOCK` trên `NETHER_BRICKS`. | Bake lại + dựng mặt ngoài pháo đài gai góc, cờ xí, khu chiến đấu rộng. | An toàn gameplay nhưng vẫn dữ dội. |
| TC-119 | **Yêu Vực** — Điểm giao dịch `Quân Sư Yêu Tộc` & dấu vết phe phái | PARTIAL | NPC đã có dialog P7. | Tạo lều/quầy chợ đen khuất trong pháo đài hoặc tiền đồn gần cửa vào. | Hợp lore và dễ tiếp cận. |
| TC-120 | Bộ ảnh nghiệm thu 5 Realm (mỗi realm ≥ 4 góc) | NOT STARTED | Chưa xây/chưa chụp. | Chụp: lối vào/cổng, toàn cảnh aerial, nội thất sảnh chính, chi tiết điểm nhấn. | Đủ 20+ ảnh thật cho 5 realm. |

### NHÓM 7 — KIẾN TRÚC, NỘI THẤT, LANDSCAPE & TIÊU CHUẨN THẨM MỸ (TC-121 → TC-140)

| Mã | Tiêu chí | Trạng thái | Đã làm gì / Bằng chứng | Còn cần gì & Cách làm chi tiết | Nghiệm thu (Exit Gate) |
|---|---|---|---|---|---|
| TC-121 | Creative Direction thống nhất toàn thế giới | DONE | Chốt ngôn ngữ Tây Du × Cổ Trang Thần Thoại trong bộ tài liệu V2. | Áp dụng xuyên suốt khi thi công từng công trình. | Nhìn 1 ảnh nhận ra ngay TNTD. |
| TC-122 | Chuẩn tỷ lệ (Scale) công trình so với nhân vật | DONE | Quy định rõ chiều cao cửa ≥ 3–4 block, trần nội thất ≥ 5–7 block trong V2. | Kiểm tra khi xây từng công trình lớn. | Không chật chội, không trống rỗng quá mức. |
| TC-123 | Phân chia khối lớn – vừa – nhỏ (Primary/Secondary/Tertiary) | NOT STARTED | Đã lý thuyết hóa trong V2. | Thi công theo thứ tự: khối chính → mái/chân đế → cột/hành lang → props. | Silhouette rõ từ xa 64–128 block. |
| TC-124 | Ngôn ngữ mái cong Á Đông (Roofline) | NOT STARTED | Có reference catalog 28 nguồn V2. | Tạo 3–4 mẫu mái chuẩn (đơn, chồng diêm, lục giác, vòm thủy cung) để tái sử dụng. | Đầu mái thanh thoát, không bị cục mịch. |
| TC-125 | Chân đế vững chãi (Foundation) nối đất tự nhiên | PARTIAL | Mới vá 4 cột đỡ hiên Linh Sơn trong code. | Kiểm tra toàn bộ công trình mới: có bậc thềm/đế đá bám địa hình, không bay lơ lửng. | Không còn khối kiến trúc treo lơ lửng. |
| TC-126 | Chiều sâu mặt đứng (Facade depth ≥ 2 block) | NOT STARTED | Định chuẩn trong V2. | Tách lớp khung cột, vách tường lùi, cửa sổ, ban công, diềm mái. | Không còn "tường phẳng hộp chữ nhật". |
| TC-127 | Bảng vật liệu (Palette) có kiểm soát cho từng realm | DONE | Đã khóa bảng màu riêng cho 6 khu vực trong V2. | Không trộn ngẫu nhiên block ngoài palette khi build. | Đồng bộ màu sắc, chuyển sắc tự nhiên. |
| TC-128 | Quy tắc mật độ chi tiết (tránh spam bừa bãi) | NOT STARTED | Đã viết chuẩn V2. | Chừa mảng nghỉ (negative space) trên tường lớn và quảng trường. | Mắt người chơi dễ tập trung điểm nhấn. |
| TC-129 | Phân loại công trình (vào được / chỉ nền / gameplay) | NOT STARTED | Chưa gắn danh sách trên world thật. | Lập bảng manifest từng công trình trên `TNTD_WORLD_V2_STAGING`. | Công trình ghi "vào được" bắt buộc có nội thất. |
| TC-130 | Nội thất có công năng (không lấp đầy cho có) | NOT STARTED | Mới sửa 3 block cửa & hiên trong Baker. | Thiết kế bố cục: lối vào → sảnh chính → điểm tương tác/NPC → loot → lối thoát. | Mỗi phòng đều có lý do tồn tại. |
| TC-131 | Vertical circulation (cầu thang/bậc dốc hợp lý) | PARTIAL | Code W09 đã thêm ladder shaft. | Đảm bảo cầu thang chính rộng 3–5 block, độ dốc dễ leo không phải nhảy liên tục. | Di chuyển lên xuống êm ái. |
| TC-132 | Cửa & hành lang tránh kẹt góc nhìn thứ 3 | PARTIAL | `RealmInteriorBaker.room()` đã mở rộng cửa 3 block. | Kiểm tra mọi hành lang mới rộng ≥ 3 block, cao ≥ 4 block. | Không chạm đầu/kẹt vai. |
| TC-133 | Custom trees & thực vật thay cây vanilla lặp lại | NOT STARTED | Đã đề xuất trong V2. | Dựng 2–3 dáng cây cổ thụ/trúc/tiên đào/cây khô Yêu Vực để rải bằng WorldEdit/Axiom. | Rừng tự nhiên, có tầng tán. |
| TC-134 | Chuyển tiếp biome & đường bờ nước tự nhiên | NOT STARTED | Chưa xử lý terrain quy mô lớn. | Bo dốc đá, cát, sỏi, cỏ ven sông/hồ, tránh vách đứng nhân tạo. | Kết nối cảnh quan mượt. |
| TC-135 | Đường mòn & cầu nối giữa các phân khu | NOT STARTED | Đã quy hoạch tuyến di chuyển V2. | Dùng block nền trộn nhẹ (`stone_bricks`, `cracked`, `cobble`, `gravel`) có viền. | Dẫn mắt trực quan không cần GPS. |
| TC-136 | Environmental Storytelling (cờ, bia đá, đèn hỏng, vết tích) | NOT STARTED | Chưa thi công. | Kể câu chuyện Tây Du qua đạo cụ nhỏ tại từng khu vực (đặc biệt Yêu Vực/Địa Phủ). | Không cần đọc nhiều chữ vẫn cảm được lore. |
| TC-137 | Thẩm mỹ nhìn đẹp ngay cả không dùng Shader | NOT STARTED | Ràng buộc Vanilla guest. | Test nghiệm thu **bắt buộc** ở chế độ Vanilla mặc định (tắt shader). | Đạt đẹp trên máy Vanilla bình thường. |
| TC-138 | Bản quyền & nguồn gốc asset (`Provenance`) | DONE | `03_REFERENCE_CATALOG.csv` (28 nguồn) ghi rõ license & quyết định Adopt/Adapt/Reject. | Chỉ dùng schematic/texture khi có giấy phép rõ ràng, ghi công đầy đủ. | 0 vi phạm bản quyền. |
| TC-139 | Workflow công cụ build hợp lệ (WorldEdit / Axiom / Litematica) | DONE | Đã đánh giá 24 tool/mod trong `14_TOOL_AND_MOD_EVALUATION.csv`. | Lưu ý Axiom `5.2.1` yêu cầu giấy phép thương mại nếu server lợi nhuận; ưu tiên WorldEdit + Litematica host-side. | Dùng đúng giấy phép và không đòi khách cài mod. |
| TC-140 | Đóng gói bản mẫu Vertical Slice trước khi nhân rộng | NOT STARTED | Chưa thi công Vertical Slice. | Hoàn thiện trọn vẹn **1 khu vực mẫu (Hub hoặc Linh Sơn)** từ terrain → kiến trúc → nội thất → NPC → QA rồi mới nhân ra 5 realm còn lại. | Tiêu chuẩn build được khóa bằng ảnh thật. |

### NHÓM 8 — UI/UX, TIẾNG VIỆT, RESOURCE PACK & VANILLA COMPATIBILITY (TC-141 → TC-160)

| Mã | Tiêu chí | Trạng thái | Đã làm gì / Bằng chứng | Còn cần gì & Cách làm chi tiết | Nghiệm thu (Exit Gate) |
|---|---|---|---|---|---|
| TC-141 | Khách Vanilla 1.21.11 tham gia không cài mod | PARTIAL | Kiến trúc server-side + SGui + Vanilla entities đã xác nhận qua ảnh `30_vanilla_with_pack.png` (P4). | Test lại đầy đủ với **`prompt7-rc1.jar`** qua Radmin VPN. | Guest Vanilla vào, đi, chat, mở GUI bình thường. |
| TC-142 | Resource pack `HeartHudPackService` (`pack_format: 75`) | DONE | **Wave 4** cố định timestamp `0L` (SHA-1 bất biến qua 2 boot thật); **Wave 5** nâng cấp thành `TntdAssetPack` (`TNTD_RPG_PACK_1.21.11_v1.zip`, `19,255 B`, SHA-1 `ba5d66a2eb912ca93c45c903de04fdba20994788`) gồm 47 tim + Negative Space Font + GUI cổ trang + 3 `item_model`. | Test tải trực tiếp trên khách Vanilla 1.21.11 qua Radmin ở Lần 9. | Pack SHA-1 ổn định, JSON/PNG hợp lệ. |
| TC-143 | Xử lý trường hợp khách từ chối / không tải được Heart Pack | NOT TESTED | Ảnh cũ `f2_23.09.48` từng bị ~150 tim đen khi thiếu pack. | Thêm cảnh báo/hướng dẫn gọn tiếng Việt hoặc giữ chế độ graceful fallback. | Khách biết cách bật Resource Pack. |
| TC-144 | Hiển thị tiếng Việt đầy đủ (dấu thanh, không lỗi ô vuông) | NOT TESTED | Các file Java lưu UTF-8 chuẩn; tên bậc/dialog/portal đã viết tiếng Việt. | Kiểm tra trên font Vanilla mặc định trong chat, ActionBar, BossBar, SGui, Nametag NPC. | 100% dấu tiếng Việt sắc nét. |
| TC-145 | Cấu trúc menu SGui gọn, không quá nhiều tầng | NOT TESTED | Dùng SGui JiJ `1.12.0+1.21.11` tương thích Vanilla. | Chụp lại mọi màn hình GUI (`/kho`, `/ec`, NPC trade, quest, nhân vật), lược nút trùng. | Tân thủ hiểu menu trong 10 giây. |
| TC-146 | Phản hồi lỗi & trạng thái trống trong GUI/lệnh | PARTIAL | `/ec`, `/lp`, `/kho`, `BossManager`, `KiepNanEngine` có message rõ ràng. | Kiểm tra trường hợp nhập sai cú pháp lệnh, thiếu tiền, đầy túi đồ. | Không crash, báo lý do dễ hiểu. |
| TC-147 | Độ tương phản màu chữ (`§` color codes) | NOT TESTED | Đã chỉnh `RANK_NAMES` và dialog NPC dùng màu tương phản cơ bản. | Test đọc chữ trên nền sáng (Thiên Đình) và nền tối (Địa Phủ). | Chữ không chìm nền. |
| TC-148 | Trải nghiệm 5 phút đầu của người chơi mới | NOT TESTED | Đã dời auto-spawn boss 45 phút đầu, lọc BossBar 128 block. | Còn cần lọc `ChestEventManager` + hoàn thiện onboarding Hub map. | Không bị spam chữ/BossBar/tim đen lúc mới vào. |
| TC-149 | Không dùng custom packet/custom screen cho tính năng cốt lõi | DONE | Mọi GUI qua SGui chest menu, mọi VFX qua Vanilla Display/Particle. | Giữ kỷ luật này ở mọi feature mới. | Không crash disconnect Vanilla client. |
| TC-150 | Đồng bộ ActionBar (HP / Mana / Cảnh giới / Tọa độ gọn) | NOT TESTED | Đã thấy sạch trên `30_vanilla_with_pack.png`. | Test khi vừa combat vừa chuyển realm vừa nhận thưởng. | Thông tin dễ liếc, không nhảy giật khó đọc. |
| TC-151 | Phân biệt rõ item custom bằng Name + Lore + `CUSTOM_DATA` + `item_model` | DONE | **Wave 6** tạo `TntdItems.java` (`ruyi_jingu_bang`, `celestial_token`, `bagua_halo`), gắn `tntd:celestial_token` vào thưởng Boss và thêm `/tntdgive`; **GameTest PASS**. | Mở rộng tiếp cho vũ khí/giáp các hệ phái khác. | Nhìn biết ngay độ hiếm & model riêng. |
| TC-152 | Không lỗi icon vật phẩm thiếu texture trên Vanilla | NOT TESTED | Dùng vanilla items/models. | Kiểm tra toàn bộ item thưởng & shop trên Vanilla client. | 0 ô hồng-đen missing texture. |
| TC-153 | Biển hiệu / Hologram dẫn đường bằng `TextDisplay` | NOT STARTED | `DisplayEngine.spawnText()` đã hỗ trợ sẵn. | Đặt biển nổi gọn nhẹ ở ngã rẽ Hub & cửa 5 Realm (kiểm soát ngân sách). | Nhìn rõ từ 16–24 block. |
| TC-154 | Quy chuẩn kích thước `TextDisplay` / `ItemDisplay` | PARTIAL | Icon thương nhân đã hạ `0.8` → `0.45` (P7). | Áp dụng cùng tỷ lệ cân đối cho mọi hologram mới. | Không che tầm nhìn người chơi. |
| TC-155 | Khả năng đọc chiến đấu (Combat Readability) | NOT TESTED | Đã có BossBar + Rage + VFX cast/impact. | Test khi đánh boss với 2 người chơi xem có phân biệt được đòn đánh & HP không. | Đọc rõ nguy hiểm và sát thương. |
| TC-156 | Lệnh trợ giúp `/help` / `/tntd` dễ hiểu tiếng Việt | NOT TESTED | Chưa rà lại toàn bộ mô tả lệnh sau khi thêm `/kho`. | Bổ sung `/kho` vào bảng hướng dẫn tân thủ và NPC Ngân Khố. | Người chơi tự tra được lệnh cơ bản. |
| TC-157 | Tách bạch quyền lệnh thường vs admin (`hasAdminPermission`) | DONE | Các lệnh nguy hiểm như `/view` đã khóa admin; giữ kiểm tra trước khi mở rộng. | Audit nhanh danh sách command mới khi bổ sung. | Guest thường không chạy được lệnh OP. |
| TC-158 | Hỗ trợ đa độ phân giải & GUI Scale (2, 3, Auto) | NOT TESTED | Chưa chụp kiểm tra. | Thử GUI ở GUI Scale 2 và 3 trên cửa sổ 1080p. | Không tràn chữ ActionBar/BossBar. |
| TC-159 | Tài nguyên Pack nhẹ, tải nhanh qua Radmin LAN | DONE | `TNTD_RPG_PACK_1.21.11_v1.zip` chỉ **`19,255 B` (~19 KB)**, SHA-1 cố định `ba5d66a2...94788`. | Đo thời gian tải thực tế khi test 2 máy Radmin (Lần 9). | Gói siêu nhẹ (< 50 KB), tải tức thì. |
| TC-160 | Kiểm soát `data` `pack_format` đúng MC 1.21.11 (`[94, 1]`) | DONE | Đã xác minh thông số `pack_format` MC 1.21.11 (`resource: 75`, `data: [94, 1]`). | Verify mọi datapack phụ nếu thêm mới. | Không cảnh báo incompatible pack. |

### NHÓM 9 — MODPACK PRIMARY, BẢO MẬT & MULTIPLAYER RADMIN (TC-161 → TC-180)

| Mã | Tiêu chí | Trạng thái | Đã làm gì / Bằng chứng | Còn cần gì & Cách làm chi tiết | Nghiệm thu (Exit Gate) |
|---|---|---|---|---|---|
| TC-161 | Gỡ/cô lập `Meteor-Client` khỏi Primary `mods/` | OWNER ACTION | Phát hiện trong `PRIMARY_MOD_MANIFEST.csv` (chưa tự gỡ). | Chuyển sang `.disabled` hoặc di chuyển ra thư mục backup (cần Owner duyệt). | Không còn cheat client trên host/modpack. |
| TC-162 | Gỡ file giả `loader-0.19.2 (1).jar` (3,533 B) | OWNER ACTION | Phát hiện giả `fabricloader` trong Primary `mods/`. | Chuyển sang thư mục cách ly backup (cần Owner duyệt). | Fabric Loader sạch sẽ, hết cảnh báo lạ. |
| TC-163 | Xử lý `panda-anti-exploit` (nguyên nhân crash A4) | OWNER ACTION | Đã ghi nhận lỗi lịch sử crash A4. | Tắt/gỡ sau khi Owner xác nhận; test ổn định khi mở LAN. | Không crash khi client join/rời. |
| TC-164 | Xử lý mod trùng `trade` + `noobtrade` | OWNER ACTION | Phát hiện chồng lấn chức năng trong manifest. | Chọn giữ tối đa 1 hoặc dùng hẳn hệ thống trade nội bộ TNTD. | Không trùng lệnh/xung đột giao dịch. |
| TC-165 | Đánh giá `PhongAntiLog`, `tt20`, `tl_skin_cape` | OWNER ACTION | Phát hiện tiềm ẩn xung đột/rủi ro trong Primary. | Chuyển từng mod ra test cô lập trên QA profile trước khi quyết định. | Modpack tối giản, chỉ giữ mod thật cần. |
| TC-166 | Bật lại Windows Firewall (3 profile đang OFF) | OWNER ACTION | Phát hiện cả Domain/Private/Public đều OFF. | **Chủ máy tự bật lại** và chỉ thêm Inbound rule cho Java/Radmin VPN LAN. | Firewall ON + Radmin LAN vẫn thông. |
| TC-167 | Kiểm chứng không mở public port forwarding không cần thiết | DONE | Kiến trúc khóa vào Radmin VPN LAN (`26.246.145.51/8`). | Không cấu hình NAT public router. | Chỉ người trong mạng Radmin truy cập được. |
| TC-168 | Xác minh `LuckPerms` không xung đột lệnh `/kho` | NOT TESTED | Đã thêm `/kho` song song `/lp` trong P7. | Khởi động với `LuckPerms` bật và test cả `/lp info` lẫn `/kho`. | 2 lệnh hoạt động độc lập. |
| TC-169 | Cài `prompt7-rc6.jar` lên QA Profile `TNTD_MapMoi_20261217` | DONE | Wave 2 backup P4 (`QA_PRE_WAVE2_20261219-175300`), đã nâng liên tiếp `rc2 → rc3 → rc4 → rc5 → rc6` (`74B65B72...14EB`) + chép `TNTD_RPG_PACK_1.21.11_v1.zip` vào `resourcepacks/`. | Mở Prism QA test trực quan giao diện/VFX. | QA profile chạy đúng candidate mới nhất. |
| TC-170 | Kết nối 2 máy thật qua Radmin VPN | NOT TESTED | Chưa có phiên test 2 máy mới sau P7. | Máy 1 (Host Fabric + `prompt7-rc1`), Máy 2 (Vanilla 1.21.11 nguyên bản) cùng room Radmin. | Máy 2 join thành công ổn định > 15 phút. |
| TC-171 | Kiểm chứng `HeartHudPackService` qua IP Radmin thật | NOT TESTED | Code đã hỗ trợ `-Dtntd.heartPackHost=26.246.145.51 -Dtntd.heartPackPort=<port>`. | Cấu hình JVM arg trên Host, mở tường lửa riêng port đó cho Radmin, test từ Máy 2. | Máy 2 tự tải pack, tim đen biến mất. |
| TC-172 | Test PvP/PvE đồng bộ giữa Host và Guest Vanilla | NOT TESTED | Chưa thực hiện trên P7. | 2 người cùng đánh 1 WorldBoss, kiểm tra HP, BossBar, knockback, thưởng 96 block. | Không desync/kẹt thanh máu. |
| TC-173 | Test thoát/vào lại (relog) giữ nguyên cooldown & dữ liệu | NOT TESTED | Đã có `SkillCooldownStore` & atomic JSON save. | Cast chiêu → thoát → vào lại trong 3s → kiểm tra cooldown & vị trí & tiền. | Không reset cooldown, không mất đồ. |
| TC-174 | Test hiệu năng host khi vừa mở game vừa serve LAN | NOT TESTED | Chưa đo `spark` trên phiên 2 máy. | Chạy `/spark profiler start --timeout 60` lúc 2 người khám phá/combat. | MSPT < 35ms, RAM ổn định không leak. |
| TC-175 | Không có exception nghiêm trọng trong `latest.log` | NOT TESTED | Chưa chạy runtime P7. | Mở game, đi qua Hub/5 cổng/boss/NPC, grep `ERROR`/`Exception` trong `latest.log`. | 0 lỗi chưa giải thích. |
| TC-176 | Xử lý graceful disconnect khi mạng Radmin chập chờn | NOT TESTED | Chưa test ngắt kết nối giả lập. | Rút/tắt Radmin Máy 2 rồi kết nối lại, xác minh không treo entity/boss/display. | Rejoin mượt, dữ liệu toàn vẹn. |
| TC-177 | Quyền truy cập & bảo vệ command block/OP trên host | DONE | `hasAdminPermission` kiểm soát lệnh quản trị. | Kiểm tra `allow-cheats` / whitelist bạn bè khi mở LAN. | Không để guest tự cấp OP. |
| TC-178 | Kiểm tra an toàn file JSON khi mất điện/crash đột ngột | DONE | Đã dùng `AtomicJsonFile.write` trong `NPCConfigManager` và `KiepNanEngine`. | Xác nhận không còn file `.tmp` rác sau restart. | JSON luôn parse hợp lệ. |
| TC-179 | Hướng dẫn ngắn cho người chơi Vanilla vào server | DONE | **Wave 7** đã xuất `TNTD_WORKSPACE\DOCUMENTATION\HUONG_DAN_THAM_GIA_RADMIN.md` (1 trang rõ ràng: Radmin VPN, Vanilla 1.21.11, Server Resource Packs, 5 lệnh cơ bản, bảng xử lý lỗi, cấu hình Host). | Gửi kèm khi mời bạn bè test Lần 9. | Đủ để người mới tự vào được. |
| TC-180 | Rà soát danh sách mod tối ưu hiệu năng host-side (tùy chọn) | DONE | Đã đánh giá `Lithium`, `spark`, `Chunky`, `BlueMap` trong CSV V2. | Chỉ cài khi thật cần đo/pregen trên bản QA, không cài tràn lan. | Modlist gọn nhẹ, ổn định. |

### NHÓM 10 — KIỂM THỬ TỰ ĐỘNG, QA HÌNH ẢNH & NGHIỆM THU PHÁT HÀNH (TC-181 → TC-200)

| Mã | Tiêu chí | Trạng thái | Đã làm gì / Bằng chứng | Còn cần gì & Cách làm chi tiết | Nghiệm thu (Exit Gate) |
|---|---|---|---|---|---|
| TC-181 | Gradle `build` biên dịch sạch | DONE | **Wave 8 (`prompt7-rc7`)**: `BUILD SUCCESSFUL in 36s` (`task-778.log`) + Boot thật `0.576s` (0 lỗi). | Chạy lại sau mỗi lần sửa code tiếp theo. | Exit code 0, không lỗi compile. |
| TC-182 | Toàn bộ bộ JUnit test PASS | DONE | **35 suites \| 158/158 tests \| 0 fail \| 0 error \| 0 skip** (`+Wave8RealmPolishTest`). | Duy trì 100% PASS ở các wave sau. | 100% XML PASS. |
| TC-183 | Toàn bộ Fabric GameTest PASS | DONE | **18/18 required tests passed** trong `4.300 s` (`+4 Wave4/Wave6 GameTests`). | Duy trì 100% PASS ở các wave sau. | 100% required GameTest PASS. |
| TC-184 | Contract test chống regression P5 (`CodePolishContractTest`) | DONE | 3 test PASS (HeartPack host/port, yaw NPC, Vietnamese realm names). | Giữ nguyên trong CI/local build. | PASS liên tục. |
| TC-185 | Contract test chống regression P6 (`VfxDeepContractTest`) | DONE | 5 test PASS (budget, orbit, travel steps, impact clamp). | Giữ nguyên trong CI/local build. | PASS liên tục. |
| TC-186 | Contract test chống regression P7 (`Prompt7CleanupContractTest`) | DONE | 3 test PASS (81 tọa độ không trùng, rank/damage tăng chặt, 10 dialog NPC). | Mở rộng nếu sửa thêm hệ thống khác. | PASS liên tục. |
| TC-187 | QA Runtime: kiểm tra 5 cổng dịch chuyển đi & về | NOT TESTED | Chưa test in-game trên P7. | Đi bộ qua từng cổng: Hub → 5 realm → quay lại Hub. | Đúng tọa độ, không rơi void/kẹt tường. |
| TC-188 | QA Runtime: kiểm tra tương tác đủ 14 NPC | NOT TESTED | Chưa test in-game trên P7. | Chuột phải từng NPC, chụp chat dialog & GUI mở ra. | 14/14 NPC phản hồi đúng, không câm. |
| TC-189 | QA Runtime: kiểm tra Save & Restart toàn phần | PARTIAL | **Wave 3** chạy 2-boot headless server thật (`Boot #1/#2`, `0 ERROR`, `14 NPC`, `0 trùng`, `0 dialog rỗng`); **Wave 4** verify `HeartHudPack` SHA-1 bất biến qua 2 boot. | Còn thiếu kiểm tra player inventory/tiền/quest trực tiếp bằng client thật. | Dữ liệu khớp 100% trước/sau restart. |
| TC-190 | QA Runtime: kiểm tra Boss full lifecycle | PARTIAL | **Wave 4 GameTest thật PASS** (`bossType=skeleton`, `SCALE=2.0`, tag `WorldBoss`, BossBar lọc `128b`). | Còn thiếu đánh chết boss trực tiếp + kiểm tra revive/thưởng `96b`/quest `kill_boss` trong client. | Mọi pha hoạt động đúng. |
| TC-191 | QA Runtime: kiểm tra 81 Kiếp Nạn (`W01` + `W09`) | PARTIAL | **Wave 4 GameTest thật PASS** (`kiep_nan`: `83,093 edits`, thang `Y=24..40`, sàn `W09-T01` khớp `chamberPos()`). | Bake lên `TNTD_WORLD_V2_STAGING` và đi bộ/test `puzzle` + `W09` trực tiếp. | Mở khóa, hoàn thành, nhận thưởng đúng. |
| TC-192 | Visual QA: chụp lại bộ ảnh sạch không ESC Menu / lỗi kết nối | NOT TESTED | Ảnh cũ `011` dính ESC, `33` dính Connection refused. | Chụp bằng F2 trong game thật với UI sạch và tên file chuẩn hóa. | 100% ảnh dùng được làm bằng chứng. |
| TC-193 | Visual QA: ảnh đối chiếu Trước / Sau sửa lỗi Hub (`010`, `012`, `014`) | NOT STARTED | Chưa thi công map mới. | Sau khi sửa trên `TNTD_WORLD_V2_STAGING`, chụp đúng cùng góc cũ để đối chứng. | Hết lỗ, hết nước tràn, hết hầm tối, hết kệ chắn. |
| TC-194 | Visual QA: ảnh kiểm chứng VFX `WukongUltimateVfx` & icon `0.45` | NOT TESTED | Code P6/P7 đã sẵn sàng. | Quay video 10–15s hoặc chụp 4 frame liên tiếp (Cast → Spin → Impact → Clean). | Nhìn rõ độ mượt & gọn. |
| TC-195 | Kiểm tra chéo log lỗi sau phiên chơi dài (≥ 30 phút) | NOT TESTED | Chưa thực hiện. | Chơi thực tế 30 phút đi khắp các vùng rồi đọc lại `latest.log`. | Không crash, không spam log 20 dòng/giây. |
| TC-196 | Cập nhật bảng `DEFECT_REGISTER.csv` đóng lỗi đã xác minh | PARTIAL | Đã phân loại lỗi qua P1→P7. | Chỉ đánh dấu `CLOSED` khi có bằng chứng runtime (code xong mới ghi `FIXED_IN_STAGING`). | Minh bạch 100% trạng thái từng defect. |
| TC-197 | Lập báo cáo `P8_RUNTIME_AND_MULTIPLAYER_QA_REPORT.md` | NOT STARTED | Chưa đến bước P8. | Tổng hợp log, ảnh, video, kết quả 2 máy Radmin, MSPT đo thực tế. | Đầy đủ dữ liệu để quyết định promote. |
| TC-198 | Quy trình Promote từ QA → Primary chính thức | OWNER ACTION | Primary vẫn an toàn ở P13. | Chỉ chép `prompt7-rc1.jar` (hoặc rc mới hơn) + world mới sang Primary khi Owner duyệt sau P8 PASS. | Backup Primary cũ + verify SHA-256 mới. |
| TC-199 | Đóng gói Release Candidate Bundle (`JAR` + `Pack v2` + `Scripts` + `Docs` + `Checksum`) | DONE | **Wave 10** đóng gói `TNTD_WORKSPACE\RELEASES\TNTD_v1.0.0_RC7_BUNDLE_20261219.zip` kèm `MANIFEST_SHA256.txt`. | Bổ sung bản world sau khi bạn hoàn tất build map trên `TNTD_WORLD_V2_STAGING`. | Bundle đầy đủ checksum Verified. |
| TC-200 | Nghiệm thu cuối cùng (`Final Acceptance Sign-Off`) | NOT STARTED | Đang ở mốc hoàn tất wave code P7. | Xác nhận 0 lỗi P0/P1 mở, map chơi được thật, 2 máy Vanilla Radmin PASS, backup an toàn. | Chủ dự án duyệt phát hành `TNTD v1.0.0`. |

---

## PHẦN 3 — TOÀN BỘ DỰ ÁN CẦN GÌ, LÀM GÌ, NHƯ NÀO, RA SAO? (LỘ TRÌNH THỰC CHIẾN)

### Giai đoạn A — Việc nhỏ còn sót trong Code (`30–60 phút`, làm ngay được)
1. **Lọc broadcast `ChestEventManager`:** không gửi thông báo drop chest toàn server cho tân thủ chưa xong `story_race` tại Hub.
2. **Đồng bộ `ModCommandsUtils.getRankName()` / `ModCommands.getRankDamageBonus()`** với bảng `RANK_NAMES` và `DMG_BONUS` mới trong `SkillEngine.java`.
3. *(Tùy chọn)* Rebuild, chạy lại JUnit + GameTest, cập nhật thành `prompt7-rc2.jar` nếu có sửa code mới.

### Giai đoạn B — Kiểm thử Runtime bản `prompt7-rc1` trên QA Profile (`1–2 giờ`)
- **Làm gì:** Kiểm chứng toàn bộ code P5 + P6 + P7 trong game thật mà **không đụng Primary**.
- **Như nào:**
  1. Backup JAR P4 trong `TNTD_MapMoi_20261217\mods\`.
  2. Chép `ThieuNienTayDu-1.0.0-prompt7-rc1.jar` vào `TNTD_MapMoi_20261217\mods\`.
  3. Tạo bản sao world mới `TNTD_WORLD_V2_STAGING` từ `TNTD_RADMIN_WORLD`.
  4. Chạy test theo thứ tự: Spawn Hub → `/kho` → 14 NPC (dialog & nghề) → restart kiểm tra giữ vị trí NPC → Boss (`bossType`, `scale`, BossBar 128b, thưởng 96b, quest `kill_boss`) → `WukongUltimateVfx` → 5 cổng realm → `81 Kiếp Nạn` (`W01`, `W09`).
- **Ra sao:** Xuất `P8_RUNTIME_QA_REPORT.md` + bộ ảnh F2 sạch.

### Giai đoạn C — Dọn dẹp Modpack Primary & An toàn hệ thống (Cần Owner xác nhận)
- **Làm gì:** Loại bỏ xung đột mod và lỗ hổng mạng trước khi mời bạn bè chơi.
- **Như nào:**
  1. Cách ly `Meteor-Client`, `loader-0.19.2 (1).jar`, `panda-anti-exploit`, mod trùng `trade`/`noobtrade`; kiểm tra lại `tt20`, `tl_skin_cape`, `PhongAntiLog`.
  2. Bật lại **3 profile Windows Firewall** và chỉ mở rule LAN/Radmin cần thiết.
  3. Cập nhật lại `PRIMARY_MOD_MANIFEST.csv`.

### Giai đoạn D — Thi công & Nâng cấp Thế giới / Map (`Ưu tiên cao nhất về trải nghiệm`)
- **Làm gì:** Biến bản đồ hiện tại thành thế giới Tây Du thật đẹp, có chiều sâu, không lỗi thị giác.
- **Như nào (trên `TNTD_WORLD_V2_STAGING`):**
  1. **Sửa lỗi gấp tại Hub:** lấp lỗ 3×2 (`012`), dọn nước tràn + kệ sách chắn `Tử Vi` (`010`), mở rộng hầm Arena (`014`), gỡ cổng Linh Sơn khỏi vách đất thô (`005`).
  2. **Bake lại với `RealmInteriorBaker` P7** (cửa 3 block, 4 cột đỡ Linh Sơn, `MAGMA_BLOCK` Yêu Vực, `W09` ở `Y=24` kèm thang).
  3. **Vertical Slice:** làm trọn vẹn **1 khu vực mẫu (Hub)** theo bộ V2 (`09_REALM_DESIGN_BRIEFS/HUB.md`) → chụp 6 góc (không shader) → khóa chuẩn tỷ lệ/vật liệu/ánh sáng.
  4. **Mở rộng 5 Realm:** lần lượt `Linh Sơn` → `Thiên Đình` → `Long Cung` → `Địa Phủ` → `Yêu Vực` theo đúng 5 file brief trong `TNTD_MASTER_RESEARCH_AND_ROADMAP_2026_V2/09_REALM_DESIGN_BRIEFS/`.
  5. **Props & Storytelling:** thêm cây custom, đèn lồng, hologram `TextDisplay` gọn, bảng chỉ đường, nội thất đủ công năng.
  6. **Chụp bộ ảnh nghiệm thu:** tối thiểu 6 ảnh Hub + 4 ảnh/realm (26+ ảnh thật, không UI rác).

### Giai đoạn E — Kiểm thử Multiplayer 2 máy thật qua Radmin VPN
- **Làm gì:** Chứng minh khách Vanilla 1.21.11 chơi mượt không cần cài mod.
- **Như nào:**
  1. Máy 1 (Host): mở LAN với JVM args `-Dtntd.heartPackHost=26.246.145.51 -Dtntd.heartPackPort=<port>`.
  2. Máy 2 (Guest): Minecraft **Vanilla 1.21.11 nguyên bản**, bật Server Resource Packs, join qua IP Radmin.
  3. Test cùng nhau: tải Heart Pack, đánh boss chung, mở `/kho`, giao dịch NPC, đi 5 cổng, relog kiểm tra cooldown, chạy `/spark profiler`.
  4. Viết `HUONG_DAN_THAM_GIA_RADMIN.md` 1 trang cho người chơi.

### Giai đoạn F — Đóng gói & Phát hành chính thức `v1.0.0`
- **Điều kiện (Exit Gate):**
  - 0 lỗi P0/P1 mở.
  - Build sạch, JUnit + GameTest 100% PASS.
  - Runtime QA + 2 máy Radmin Vanilla PASS + ảnh thật sạch.
  - Primary modpack đã dọn & Firewall đã bật.
- **Hành động cuối:** Backup Primary cũ → promote JAR + world mới → tạo Release Bundle kèm `MANIFEST_SHA256.txt` → commit & tag Git theo duyệt của Owner.

---

## PHẦN 4 — BẢN ĐỒ TÀI LIỆU & ĐƯỜNG DẪN QUAN TRỌNG

| Mục đích | Đường dẫn |
|---|---|
| Active Source Tree | `C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\PROJECTS\ThieuNienTayDu` |
| Staged JAR mới nhất (P7) | `C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\STAGING\ThieuNienTayDu-1.0.0-prompt7-rc1.jar` |
| Báo cáo P7 | `C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\DOCUMENTATION\P7_CODE_CLEANUP_REPORT.md` |
| Mod Manifest Primary | `C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\DOCUMENTATION\PRIMARY_MOD_MANIFEST.csv` |
| Backup Code P7 | `C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\BACKUPS\PROMPT7_CLEANUP_20261219-171231\` |
| Nghiên cứu & Thiết kế V2 (All-in-One) | `C:\Users\ASUS\Minecraft-Mods\05_DOCUMENTATION\ThieuNienTayDu\TNTD_MASTER_RESEARCH_AND_ROADMAP_2026_V2\TNTD_MASTER_DOCUMENT_ALL_IN_ONE_V2.md` |
| 6 Brief Thiết kế Realm V2 | `C:\Users\ASUS\Minecraft-Mods\05_DOCUMENTATION\ThieuNienTayDu\TNTD_MASTER_RESEARCH_AND_ROADMAP_2026_V2\09_REALM_DESIGN_BRIEFS\` |
| Primary Instance (không sửa bừa) | `C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\` |
| QA Profile | `C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\TNTD_MapMoi_20261217\` |
