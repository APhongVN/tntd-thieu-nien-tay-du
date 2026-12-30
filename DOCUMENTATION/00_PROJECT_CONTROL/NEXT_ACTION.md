# NEXT_ACTION.md — Thao tác cụ thể để phiên mới tiếp tục ngay

## >>> PHIÊN 2026-12-23 (P23.0: DOCUMENTATION GOVERNANCE — ĐÃ XONG) — ĐỌC TRƯỚC TIÊN <<<

> **Tài liệu đã được DỌN GỌN và CHUYỂN VỊ TRÍ.** Từ P23, đừng tìm file ở gốc `DOCUMENTATION\` nữa.
> Bảng tra cứu đầy đủ: `DOCUMENTATION\FILE_CATALOG.csv` · Bản đồ đọc: `DOCUMENTATION\README.md`

**Nguồn trạng thái DUY NHẤT:** `DOCUMENTATION\00_PROJECT_CONTROL\MASTER_PROJECT_STATUS.md`

**Vị trí các file quan trọng (sau khi dọn):**
| Cần gì | Đường dẫn |
|---|---|
| Trạng thái thật | `DOCUMENTATION\00_PROJECT_CONTROL\MASTER_PROJECT_STATUS.md` |
| Lộ trình | `DOCUMENTATION\00_PROJECT_CONTROL\MASTER_ROADMAP.md` |
| Ưu tiên hiện tại | `DOCUMENTATION\00_PROJECT_CONTROL\CURRENT_PRIORITIES.md` |
| Kiến trúc | `DOCUMENTATION\02_ARCHITECTURE\MASTER_ARCHITECTURE.md` |
| Hiến chương | `DOCUMENTATION\00_PROJECT_CONTROL\PROJECT_CHARTER.md` |
| Guide chủ server | `DOCUMENTATION\00_PROJECT_CONTROL\OWNER_GUIDE.md` |
| Audit baseline | `DOCUMENTATION\01_AUDIT_REPORTS\BASELINE\` (P21, P23) |
| Báo cáo P22 | `DOCUMENTATION\01_AUDIT_REPORTS\PHASE_REPORTS\P22\P22_PAPER_RPG_BAO_CAO.md` |
| Báo cáo P21 | `DOCUMENTATION\01_AUDIT_REPORTS\PHASE_REPORTS\P21\P21_PAPER_SERVER_BAO_CAO.md` |
| Báo cáo P20 cũ | `DOCUMENTATION\01_AUDIT_REPORTS\PHASE_REPORTS\P20\` (38 file) |
| Thiết kế gameplay | `DOCUMENTATION\03_GAME_DESIGN\` |
| Vận hành | `DOCUMENTATION\08_OPERATIONS\` |
| Tài liệu lịch sử | `DOCUMENTATION\90_ARCHIVE\` |

**Đã làm trong P23.0 (verify):**
- Dọn `DOCUMENTATION\` → cây 00–14 + `90_ARCHIVE` (60 thư mục), **76 file di chuyển, SHA-256 khớp 76/76, 0 missing, 0 đổi nội dung, root 0 file**.
- `FILE_CATALOG.csv` (90 dòng: file_id, path, category, phase, modified, sha256, status).
- Master docs mới: README, PROJECT_CHARTER, MASTER_PROJECT_STATUS, MASTER_ROADMAP, DECISION_REGISTER, CURRENT_PRIORITIES, OWNER_GUIDE, MASTER_ARCHITECTURE, CHANGELOG_MASTER, 3 template.
- Báo cáo mới: `P23_BASELINE_AUDIT.md` (P23.1), `P23_DOC_REORG_REPORT.md` (P23.0).
- Backup: `BACKUPS\P23_DOC_GOVERNANCE_20261223\PRE` (95 file + MANIFEST).
- Snapshot: `LOGS\DOC_REORG_BEFORE_20261223-185802.csv`, log move: `LOGS\DOC_REORG_MOVES.csv`.

**Trạng thái máy (P23.1 verify):** java PID 23036 đang chạy · port 25565 + 8100 · RCON TẮT ·
`online-mode=false` · 23 plugin · 43 skill · `run9.log` `Done (83.225s)` 0 ERROR ·
**có người chơi thật dùng `/tuvi`** (`run9.log`: vuthanhdo) + chat `[TNTD]` hoạt động.

**CẢNH BÁO P23.6:** GrimAC đang spam alert cho người chơi mới (`failed Timer/TickTimer/Simulation`) →
cần kiểm tra `GrimAC\config.yml` (mode/alert level) TRƯỚC khi bật PhongAntiCheat.

**BƯỚC TIẾP THEO (P23.2+):** `/phongadmin` GUI quản trị phân trang → lưu hồ sơ RPG chuẩn (DB+migration) →
hub/Lobby + NPC A_PhongVN (BetterModel) → 5 realm + WorldGuard regions → quest + boss → resource pack + client test.

**CHỜ CHỦ SERVER QUYẾT ĐỊNH:**
1. Xác nhận tài khoản owner (theo UUID) — hiện `truong12345` = owner.
2. Có mở Internet không? Nếu có: `online-mode=true` HOẶC offline+whitelist+`prevent-proxy-connections=true`.
3. Gemini API key (chưa có).

## >>> PHIÊN 2026-12-23 (P22: PAPER RPG FULL PASS — audit baseline + fix lỗi + 40 chiêu + PhongCore) <<<

**Báo cáo đầy đủ:** `DOCUMENTATION/P22_PAPER_RPG_BAO_CAO.md` · **Audit:** `DOCUMENTATION/P21_BASELINE_AUDIT.md`
**Server:** `TNTD_WORKSPACE\SERVER_PAPER` · chạy `start.bat` (ĐÃ ghim JDK-25: `C:\Program Files\Java\jdk-25.0.4\bin\java.exe` — **KHÔNG dùng Java 21**, BetterModel class v69 sẽ crash).

**Trạng thái verify (run8.log):** `Done (34.626s)` · **23 plugin enabled** (3 Paper + 20 Bukkit) · **0 ERROR** · MythicMobs **43 skill** (40 TNTD + 3 Example).

**Đã làm trong P22 (thật, có bằng chứng):**
1. **P0 audit** `P21_BASELINE_AUDIT.md`: giải mâu thuẫn cũ — **22 plugin** (không phải 20), BetterModel **đã cài+enable** (SHA `1DB5BA4E…`), server chạy **Java 25.0.4** (không phải 21). Backup pre-audit `BACKUPS\P22_PAPER_AUDIT_20261223\PRE` (343 file + MANIFEST).
2. **PhongCore 1.0.0** (tự viết, author `A_PhongVN`) — `SERVER_PAPER\phong\plugin\PhongCore\` → `plugins\PhongCore-1.0.0.jar`. Message `[TNTD]`, scoreboard, tab, chat, `/tntd status|actions|reload`, `/hoso`, ActionRegistry (server.status, world.list).
3. **TntdRpgBridge 1.1.0** — thêm `HeroSkills.java` + `SkillCast.java` + lệnh **`/chieu [1-4]`** (cooldown + Linh Khí + MythicMobs castSkill qua reflection).
4. **40 skill MythicMobs** (10 tướng × 4 chiêu) — nguồn `SERVER_PAPER\phong\content\skills_data_*.txt`, generator `phong\gen_skills.ps1` → `plugins\MythicMobs\skills\tntd_skills.yml`. Chỉ particle/sound/potion/ignite/heal/throw — **KHÔNG BlockDisplay**.
5. **LuckPerms 6 nhóm** (weight 0/10/20/30/40/50, inheritance, perms) — verify bằng export `p22_perms.json.json.gz`; users: truong12345=owner, Toji=admin, minhnhatdeptri=player.
6. **WorldGuard region `tntd_spawn`** (x±40, y60-200, z±40; pvp deny, mob-spawning deny, item-drop deny, invincible allow, greeting/farewell TNTD) + `setworldspawn 0 142 0`.
7. **BlueMap đã chạy** (accept-download=true → WebServer port 8100). **Chat/MOTD** đổi sang thương hiệu TNTD; `starting-balance: 100`.
8. **Scripts**: `SCRIPTS\rcon.ps1` (RCON client), `SCRIPTS\lp_dump.ps1`, `SCRIPTS\paper_console.ps1`.

**BẢO MẬT (đã xử lý cuối P22):** `enable-rcon=false` (đã tắt, verify port 25575 không còn nghe), `spawn-protection=16`. KHÔNG còn RCON mở.
`online-mode=false` + whitelist tắt → **chỉ LAN**; muốn mở Internet phải bật whitelist hoặc online-mode=true.
Trạng thái cuối verify bằng `run9.log`: `Done (83.225s)` · 0 ERROR · 43 skill · BlueMap port 8100 · chỉ port 25565+8100 mở.

**CHƯA làm (P23 — theo thứ tự):**
1. Tắt RCON, `spawn-protection=16`.
2. Build hub + NPC A_PhongVN (BetterModel model) + WorldGuard regions từng khu.
3. Nhập quest mod → Quests (mới mặc định).
4. PhongCraft (27+ nguyên liệu, chống dup) + PhongEnchant + PhongRTP (chunk-safe).
5. Resource pack (blockbench) + test client thật.
6. BotHelper/BotAdmin + Gemini provider (chưa có key).
7. `PLUGIN_CATALOG_100.md`, `AI_AUTOMATION_BACKLOG_100.md`, `IDEA_BANK_1000.md`.
8. Client test + load test 10-30 người.

**TRUNG THỰC:** chưa click-test in-game; `/chieu` chỉ test đường console (chặn player - đúng thiết kế); chưa build map; chưa NPC/boss/quest/craft/enchant/RTP/resource pack; Ideas/backlog chưa viết.

## >>> PHIÊN 2026-12-23 (P21b: PAPER SERVER + BetterModel (ItemDisplay) + MythicMobs skill) — trước P22 <<<

**Bổ sung P21b (verify lần chạy 5):** `Done (31.965s)` · **22 plugin enabled** · 0 ERROR
- **BetterModel 3.9.0-SNAPSHOT-564** (Hangar toxicity188) — engine model 3D **ItemDisplay,
  KHÔNG BlockDisplay**; tự sinh resource pack; 2 model mẫu (`blue_wizard`, `demon_knight`).
  SHA-256 `1db5ba4e…7c93`. Đã ENABLE.
- **MythicMobs skill VFX** `plugins/MythicMobs/skills/tntd_skills.yml` (TNTD_Cast / TNTD_Impact /
  TNTD_Fan — particle+sound, load sạch 0 warning).
- Còn lại: map 10 tướng × 4 chiêu vào MythicMobs; tạo .bbmodel cho tướng; ItemsAdder/Nexo;
  WorldGuard regions + NPC; Shop/Auction/Clan/Race/DailyReward; test client.

## >>> PHIÊN 2026-12-23 (P21: ĐỘT PHÁ — PAPER SERVER 1.21.11 + 20 PLUGIN + plugin tự viết) — trước P21b <<<

**Dự án mới:** `TNTD_WORKSPACE\SERVER_PAPER\` — Paper 1.21.11 build 133 + 20 plugin + 1 plugin tự viết
+ world dự án (68.9MB) + LAN broadcast. **CHẠY ĐƯỢC: `Done (79.302s)`, 0 ERROR.**
**Báo cáo đầy đủ + bảng tick plugin:** `DOCUMENTATION/P21_PAPER_SERVER_BAO_CAO.md`
**Chạy:** `SERVER_PAPER\start.bat`

**Đã cài (20 plugin, đều enable OK):** GrimAC (anti-cheat), LuckPerms, Vault, EssentialsX,
EssentialsXChat, WorldEdit, WorldGuard, CoreProtect, GriefPrevention, AuraSkills, MythicMobs,
Quests, PlaceholderAPI, Veinminer, TimberReplant, GravesX, BlueMap, AuthMe, ItemEdit,
LANBroadcaster (lanboardcast ✓).

**Plugin tự viết:** `TntdRpgBridge 1.0.0` (source: `SERVER_PAPER\src\main\java\vn\tntd\bridge\`)
— `/tuvi`, `/chontuong`, `/tuvi setxp <tên> <n>`, giữ 10 tướng + 9 bậc (Phàm→Tiên), lưu JSON
`plugins/TntdRpgBridge/tntd_bridge_players.json`, tab name theo bậc. Compile bằng javac + paper-api jar
trong `SERVER_PAPER\libraries\`, đóng jar ghi vào `SERVER_PAPER\plugins\`.

**CHƯA làm (ưu tiên P22):**
1. Cài ItemsAdder/Nexo + BetterModel (VFX **không BlockDisplay** → ItemDisplay + texture pack).
2. Map 10 tướng × 4 chiêu vào MythicMobs (YAML skill), map boss.
3. Tạo vùng WorldGuard (spawn/arena/realm), spawn NPC.
4. Chuyển Shop/Auction/Clan/Race/DailyReward sang plugin (đề xuất ShopGUI+/ChestShop).
5. Test vào game bằng client (chủ dự án mở LAN → Multiplayer thấy server ngay).

**TRUNG THỰC:** mới verify server boot sạch + 20 plugin enable; CHƯA test vào game bằng client;
CHƯA nhập chiêu/boss/quest; CHƯA cài ItemsAdder/Nexo; map dùng world dự án (chưa lấy map ngoài).
Không xoá gì của mod/Fabric (jar mod P20 vẫn còn nguyên).

## >>> PHIÊN 2026-12-23 (P20b: FIX CRASH — servercore x commandoptimiser) — trước P21 <<<

**CRASH NGAY BẬT GAME (11:19) — KHÔNG PHẢI LỖI TNTD:**
`@Redirect conflict` — `servercore` (priority 2000) và `commandoptimiser` (1000) cùng
`@Redirect` `BaseCommandBlock.performParsed` → commandoptimiser fail injection → crash bootstrap.
**NGUYÊN NHÂN:** `config/servercore/optimizations.yml` bị sửa 08:51 hôm nay bật
`optimize-command-blocks: true` (trước là false — log 22/12 chạy tốt không conflict).
**ĐÃ SỬA:** đặt lại `optimize-command-blocks: false` (backup `.bak_P20_20261223`).
Chi tiết: `DOCUMENTATION/CRASH_REPORT_20261223_SERVERCORE.md`.
**Cần chủ dự án:** mở lại instance `TNTD_MapMoi_20261217` để xác nhận vào được game.

**Mod TNTD trong QA KHÔNG đổi:** `FF4021BF…` (P20, 1,090,179 B).

## >>> PHIÊN 2026-12-23 (P20: sửa "VFX 0 điểm" — hiệu ứng trước mặt + mana mặc định) — trước P20b <<<

**Candidate:** `STAGING/P20_20261223/ThieuNienTayDu-1.0.0-P20_20261223.jar`
SHA-256 `FF4021BFB80530415B9F9B2D362F4C45B9B4D4869D4ED7E8B7D2E76597F36712` (1,090,179 B)
— đã cài QA `TNTD_MapMoi_20261217` (P19 `33ED9649` giữ `.P19_33ED9649.bak`). Primary KHÔNG đụng
(`38A6EAE4…A661`, 797,597 B — verify).
**Tests:** JUnit **275/275** (0 fail), GameTest **36/36** (thêm 3 runtime test P20FrontVfxGameTests),
`gradlew build` **10/10 PASS** (`TEST_RESULTS/P20_x10_1..10.log`).

**Nguyên nhân gốc "VFX 0 điểm" (chủ dự án chấm 0đ dù QA đã có P18/P19):**
MỌI hiệu ứng (vòng chân, castSignature helix, model voxel ult + chiêu thường, impact
NOVA/TAUNT/BUFF, preparation implode) đều sinh **TẠI THÂN người chơi** → ở góc nhìn
thứ nhất (first-person) camera nằm đúng trong đó → **không thấy gì**. Cộng thêm:
`DataManager.getMana` mặc định **0** < cost (min 10) → người chơi mới bị chặn cast
"Không đủ Linh Khí!" → không tung được chiêu nào.

**P20 đã sửa:**
1. `SkillVfx.frontAnchor(p, dist, up)` — điểm neo trước mặt theo `getRotationVector()`.
2. `SkillVfx.castFront(...)` — lớp hiệu ứng trước mặt mỗi lần cast (quạt 2 lớp + crossBurst +
   vệt lao từ mắt + flash), gọi trong `SkillVfx.cast()` sau `castSignature`.
3. `SkillVfx.impactFront(...)` — lớp va chạm trước mặt cho MỌI chiêu, gọi trong
   `SkillEngine.run()` cạnh `SkillVfx.impact`.
4. Model 3D chiêu thường neo `p + look*2.2`, cao `y+1.4`; model ult mọi tướng
   `HeroVfxModels.spawn` tại `frontAnchor(p, 2.6, 0)`.
5. `DataManager.getMana` mặc định **300** (MAX_MANA) thay vì 0.

**Checkpoint:** trước P20 = `BACKUPS/P19_VANILLA_PAGER_ADMIN_GUI_20261223/PRE`;
sau P20 = `BACKUPS/P20_FIRSTPERSON_VFX_20261223/POST` (218 file, MANIFEST_SHA256.csv).

**CẦN CHỦ DỰ ÁN CLICK-TEST (model không chạy client):** vào QA instance
(`TNTD_MapMoi_20261217`) → tung chiêu (cầm vũ khí tướng, chuột phải) → phải thấy quạt
năng lượng + vệt lao + flash TRƯỚC MẶT; ult (chuột phải đúp nhanh) → thấy model voxel
trước mặt. Nếu còn quá mờ → đổi `/hieuung cao` (chất lượng hạt Cao).

**VIỆC TIẾP THEO (P21):**
1. [CHỜ OWNER] Ảnh chụp VFX mới theo TEST_RESULTS/P12_SHOTLIST.md + nhận xét có thấy rõ không.
2. [CHỐT] Dọn 4 file còn import SGui (GuiFx, GuiStyle, RpgGuis legacy private, RaceGui legacy).
3. [CHỐT] Áp VanillaPager cho MarketGuis/NpcTradeGui/NpcTradeAdminGui (xoá code lặp).
4. [CHỐT] Benchmark TPS non-blocking trong GameTest.
5. [ĐỆM] Test hành vi cho logic thuần khác (như VanillaPagerTest).

**TRUNG THỰC:** tôi từng chẩn đoán sai "chủ dự án chơi primary jar cũ" — xin lỗi; chủ dự án
chơi QA instance như đã nói. Chưa click-test mắt thường được.

## >>> PHIÊN 2026-12-23 (P19: VanillaPager + 4 GUI admin hết SGui + xoá SHIFT) — trước P20 <<<

**Candidate:** `STAGING/P19_20261223/ThieuNienTayDu-1.0.0-P19_20261223.jar`
SHA-256 `33ED9649EAA9DC4F399BEE1E32DC7359CC3E278EB249CD3A50E8F51BFD64A144` (1,086,069 B)
— đã cài QA (P18b `64504612` giữ `.P18b_64504612.bak`). Primary `38A6EAE4…A661` KHÔNG đụng (verify).
**Tests:** `gradlew build` **10/10 PASS** (`TEST_RESULTS/P19_x10_1..10.log`) — JUnit **271/271**
(0 fail/err; +6 VanillaPagerTest, +4 P19AdminGuisVanillaTest), GameTest **33/33**.

**P19 đã làm:**
1. **`VanillaPager`** (MỚI, `A_TNTD/rpg/gui`): phân trang dùng chung — `pagesFor/pageOf/slice/navClick/`
   `prevSlot/infoSlot/nextSlot/drawNav` (thuần số học → test hành vi thật, `VanillaPagerTest` 6 test).
2. **`/quest` có phân trang**: hết cắt dữ liệu ở 21 ô; prev/next 45/53; chỉ báo trang ở ô 0; nhận/nhận
   thưởng giữ nguyên; sau khi cập nhật vẫn ở trang hiện tại.
3. **4 GUI admin hết SGui**: `openBossConfigGui` (12 nút, DetailedListener trái/phải/shift),
   `ItemEditGui` (VanillaMenu, switch slot), `TradeEditorGui` (openWithInventory + staticMask),
   `NpcTradeAdminGui` (P18b). → **GUI admin 0 SGui, GUI người chơi 0 SGui.**
4. **Quy ước xoá SHIFT** trong TradeEditor (xoá 1 trade + xoá trade NPC phải SHIFT).
5. **`VanillaMenu` mở rộng**: `openWithInventory(..., boolean[] staticMask, MenuListener|DetailedListener)`.

**Checkpoint:** `BACKUPS/P19_VANILLA_PAGER_ADMIN_GUI_20261223/PRE` (213 file + MANIFEST_SHA256.csv).

**VIỆC TIẾP THEO (P20) — theo P19_DANH_GIA_VA_Y_TUONG.md §5:**
1. [CHỐT P20 — ưu tiên 1] Test HÀNH VI cho logic thuần (như VanillaPagerTest): tách logic khỏi code chạm
   Minecraft, test thật (không phải contract văn bản).
2. [CHỐT P20] Áp VanillaPager cho MarketGuis/NpcTradeGui/NpcTradeAdminGui (xoá code prev/next/close lặp).
3. [ĐỆM P20] Dọn 4 file còn SGui (GuiFx, GuiStyle, RpgGuis legacy private, RaceGui legacy private).
4. [CHỐT P20] Benchmark TPS non-blocking trong GameTest (đề xuất từ P18b).
5. [CHỜ OWNER] click-test in-game: `/quest` phân trang, `/lp`, `/ec`, `/itemedit`, `/bossconfig`,
   `/npc edit` (SHIFT xoá), `/spawnnpcmannequin`; ảnh theo TEST_RESULTS/P12_SHOTLIST.md.
6. [MỞ] Có nên thêm SHIFT cho "Xoá tất cả boss" (bossconfig) không — chủ dự án quyết.

**TRUNG THỰC:** chưa click-test in-game; 4 file còn import SGui là helper/legacy KHÔNG được gọi.

## >>> PHIÊN 2026-12-23 (P18b: GUI vanilla đợt cuối + sửa 6 lỗi thật) — trước P19 <<<

**Candidate:** `STAGING/P18b_20261223/ThieuNienTayDu-1.0.0-P18b_20261223.jar`
SHA-256 `64504612388877673075AE98C33958BB086DECEC1775C1343B97E1A85C296128` (1,084,024 B)
— đã cài QA (P18 `07E12D0B` giữ `.P18_07E12D0B.bak`). Primary `38A6EAE4…A661` KHÔNG đụng (verify).
**Tests:** `gradlew build` **10/10 PASS** (`TEST_RESULTS/P18c_x10_1..10.log`, vòng lặp `P18c_x10.bat`) —
JUnit **261/261** (0 fail/err; +13 test mới P18bGuiVanillaContractTest, P18bImpactDirectionTest,
P18bMannequinNpcTest), GameTest **33/33**.

**P18b đã sửa (6 lỗi THẬT, đọc P18b_DANH_GIA_VA_Y_TUONG.md §2):**
1. `/quest` (openQuestBookGui) SGui → VanillaMenu (map slot→QuestDef trong closure).
2. `/lp` + `/ec` → engine mới `VanillaMenu.openWithInventory` (Inventory THẬT, kéo-thả như rương,
   client không cần mod) — thay `setSlotRedirect`.
3. `VanillaHeroGui`: đổi tướng giờ cần XÁC NHẬN 2 BƯỚC (trước: click = trừ $2500 ngay).
4. `openProfile`: ô "Chưa chọn nhân vật" bị ghi đè → chuyển slot 4 + click slot 4.
5. `MarketGuis`: banner applyDesign trùng ô listing slot 13 → chrome+corners, banner slot 4.
6. `NpcTradeAdminGui` → VanillaMenu dùng `DetailedListener` (trái/phải/SHIFT xoá giữ nguyên hành vi).

**Engine thêm (P19 dùng tiếp):** `VanillaMenu.DetailedListener` + `simple(MenuListener)` adapter,
`openWithInventory`, `isDroppable`, `droppableInventory`.

**Checkpoint:** `BACKUPS/P18b_GUI_VANILLA_20261223/PRE` (213 file + MANIFEST_SHA256.csv).

**VIỆC TIẾP THEO (P19) — theo vòng đời ý tưởng đã chốt trong P18b_DANH_GIA_VA_Y_TUONG.md §4:**
1. [CHỐT] `VanillaPager` dùng chung cho quest/market/trade + áp `/quest` (kèm VanillaPagerTest).
2. [CHỐT] ItemEditGui + bossconfig → VanillaMenu (dễ); TradeEditor → openWithInventory (khó).
3. [CHỐT] Quy ước "hành động phá huỷ = 2 bước hoặc shift" (TradeEditor nút X xoá ngay 1 click).
4. [CHỐT P20] Benchmark TPS non-blocking trong GameTest.
5. [ĐỆM] Race compare.
6. [CHỐT P19 — CHỜ OWNER] mannequin click-test trên QA + `/npc skin`, `/quest`, `/lp`, `/ec`,
   `/chontuong` (xác nhận 2 bước), nhà đấu giá, `/aura`, `/tradeadmin`. Chụp ảnh P12_SHOTLIST.

**TRUNG THỰC:** P18b KHÔNG click-test được (model không chạy client); mọi kiểm tra là build/test
+ contract văn bản. GUI admin còn 3 chỗ SGui (ghi rõ ở file đánh giá §5).

## >>> PHIÊN 2026-12-22 (P18: mannequin + Market/Rpg/Aura GUI vanilla + impact theo hướng) — trước P18b <<<

**Candidate:** `STAGING/P18_20261222/ThieuNienTayDu-1.0.0-P18_20261222.jar`
SHA-256 `07E12D0B26C4B03AFDD978FA7839CDB2F14C4E0A4630638D4D58933AF6066A65` (1,079,140 B)
— đã cài QA (P16 `B602029E` giữ `.P18_PREV_B602029E.bak`). Primary `38A6EAE4…A661` KHÔNG đụng.
**Tests:** `gradlew build` **10/10 PASS** (10 build liên tiếp, exit=0, gồm GameTest) — JUnit
**248/248** (0 fail), GameTest **33/33**. Log: TEST_RESULTS/P18_x10_01..10.log + P18_build1.log.

**P18 đã làm (3 mục KỸ từ danh sách việc P18):**
1. **Mannequin NPC skin người chơi** (`NpcManager.spawnMannequinNpc`): MannequinEntity vanilla
   (javap verify 1.21.11) + `DataComponentTypes.PROFILE` (ofStatic). Online → GameProfile thật;
   offline → static (client tự resolve). Tag `tntd_mannequin` + toàn bộ tag/config/home persist;
   respawn giữ đúng loài; quét NPC chuyển `taggedNpcs()` (theo TAG, gồm cả mannequin).
   Lệnh `/spawnnpcmannequin`, `/npc skin <uuid|tên>`. Config thêm `skinOwnerUuid`
   (save/load backward-compatible: file cũ không có field = villager thường).
2. **SGui → VanillaMenu đợt cuối:** MarketGuis.openAuction/openShop, RpgGuis.openSkills/
   openProfile/openRanks/openFx, AuraCommands.openGui. TutorialManager XOÁ legacy SGui.
   Giờ TẤT CẢ GUI người chơi đều chest thuần (client không cần mod), design system đồng bộ.
3. **Impact VFX theo hướng nhìn** (`SkillVfx.impact(..., lookX, lookZ)` + `normalizeLookDir`):
   SLAM quạt 45° + vệt xung kích, CONE quạt 75°, DASH line dọc hướng — tất cả theo
   `p.getRotationVector()` (trước đây cứng +X). SkillEngine.run truyền look thật.

**Checkpoint:** `BACKUPS/P18_VFX_MARKET_MANNEQUIN_20261222/PRE` (210 file + MANIFEST_SHA256).

**CẦN CHỦ DỰ ÁN (trung thực):**
- Vào QA world: `/spawnnpcmannequin` (mang skin chính mình) → chuột phải NPC → GUI nhiệm vụ
  vanilla mở; `/npc skin <uuid>` đổi skin; xem chiêu SLAM/CONE (quạt theo hướng nhìn).
- Chụp ảnh theo `TEST_RESULTS/P12_SHOTLIST.md` (model không đọc ảnh).
- Map đẹp: duyệt nguồn công trình hợp pháp + bake world QA.

**VIỆC TIẾP THEO (P19) — từ tài liệu 3000 mục (P17_500_MUC_TONG.md), làm KỸ 2-4 mục:**
1. Ảnh visual (owner chụp) — KHÔNG tự đánh giá visual.
2. Map đẹp (owner duyệt nguồn + bake QA).
3. Mannequin click-test trên server thật + sửa nếu skin không render (offline UUID resolve).
4. Các mục [L] theo yêu cầu chủ dự án (mỗi cái + test + kiểm 10 lần).
5. 4 mod overlap click-test + quyết promote (primary tắt enable_home/rtp khi promote).

**TRUNG THỰC:** mỗi phiên 2-4 mục KỸ; không đánh dấu PASS khi chưa có bằng chứng; không tự
chấm điểm visual.


## >>> PHIÊN 2026-12-22 (P17: tài liệu 3000 mục + kiểm lại tất cả) — ĐỌC TRƯỚC <<<

**Tài liệu:** `DOCUMENTATION/P17_500_MUC_TONG.md` (941KB) — 6 danh mục × 500 mục = 3000 mục:
vấn đề · ý tưởng · câu hỏi · kỹ thuật code · VFX · GUI. Mỗi mục sinh CÓ CẤU TRÚC từ trục code
thật (10 tướng × 11 kind × 11 theme × 5 realm × 9 bậc × 154 file × 182 lệnh), không bịa.
Nhãn: [S]=đã-sửa · [L]=làm-được-tự-chủ · [O]=cần-owner · [K]=cần-kiểm-thêm-test.

**KIỂM LẠI TẤT CẢ:** `gradlew clean build` SUCCESS — JUnit **248/248** (0 fail), GameTest
**33/33**. Log: TEST_RESULTS/P17_VERIFY_BUILD.log. QA=B602029E (P16), Primary=38A6EAE4 không đụng.
Checkpoint: `BACKUPS/P17_DOCS500_20261222/PRE` (210 file).

**TRUNG THỰC (quan trọng):** 3000 mục là DANH MỤC có cấu trúc, KHÔNG phải 3000 thứ đã làm xong.
Làm 3000 mục cùng lúc = "nông, bề nổi" — chủ dự án đã cảnh báo. Cách đúng (và đang làm): mỗi
mục [L] khi làm phải kèm test + kiểm 10 lần; mục [O] chờ owner; ưu tiên theo tác động người chơi.

**VIỆC TIẾP THEO (P18) — lấy từ tài liệu 3000 mục, làm KỸ từng mục:**
1. Ảnh visual (owner chụp theo TEST_RESULTS/P12_SHOTLIST.md) — model này không đọc ảnh.
2. Map đẹp (owner duyệt nguồn + bake world QA).
3. Mannequin NPC skin người chơi (MannequinEntity — API đã verify).
4. RpgGuis/MarketGuis SGui → VanillaMenu (shop/auction).
5. Impact theo hướng cho SLAM/CONE (hiện swordSlash hướng cứng +X).

## >>> PHIÊN 2026-12-22 (P16: impact-by-kind + race-level GUI + dash trail) — trước P17 <<<

**Candidate:** `STAGING/P16_20261222/ThieuNienTayDu-1.0.0-P16_20261222.jar`
SHA-256 `B602029E9AE9A4BA0A20782BFAA35330D75AFD6C0F860D99A50412AE8214B945` (1,077,412 B)
— đã cài QA (P15 `56A893D6` giữ `.P15_56A893D6.bak`). Primary `38A6EAE4…A661` KHÔNG đụng.
**Tests:** `gradlew clean build` SUCCESS — JUnit **248/248** (0 fail, +4 P16VfxAndRaceTest),
GameTest **33/33**.

**P16 đã làm (3 mục từ tài liệu 100, làm kỹ + test):**
1. **Impact VFX theo kind** (`SkillVfx.impact` overload): NOVA/BEAM/ZONE/PROJECTILE/SLAM/CONE/
   DASH/BUFF/HEAL/TAUNT/STORM mỗi loại một "dáng" riêng → phân biệt được loại chiêu.
2. **GUI tộc hiện cấp** (`RaceManager.raceXp/levelProgress` + RaceGui): tộc đang dùng hiện
   "Cấp tộc X/5 · XP" + thanh tiến độ █/░.
3. **Dash afterimage trail** (`SkillEngine.dash`): particle tàn ảnh khi lướt (bounded 6 vệt).

**Checkpoint:** `BACKUPS/P16_IMPACT_RACE_DASH_20261222/PRE` (209 file). Env rỗng.

**VIỆC TIẾP THEO (P17) — lấy tiếp từ tài liệu 100 mục:**
- Ảnh visual (owner chụp theo TEST_RESULTS/P12_SHOTLIST.md) — model này không đọc ảnh.
- Map đẹp (owner duyệt nguồn + bake world QA).
- Mannequin NPC skin người chơi (MannequinEntity).
- RpgGuis/MarketGuis SGui → VanillaMenu (shop/auction).
- Impact theo hướng cho SLAM/CONE (hiện swordSlash hướng cứng +X, chưa theo look).

**TRUNG THỰC:** vòng lặp tự chủ = mỗi phiên làm 2-4 mục KỸ (checkpoint → code → test → build →
docs), KHÔNG làm ẩu 100 mục cùng lúc. Chủ dự án cảnh báo "đừng thêm tính năng bề nổi".

## >>> PHIÊN 2026-12-22 (P15 VFX chữ ký + kiểm 10 lần + docs 100 mục) — trước P16 <<<

**Candidate:** `STAGING/P15_20261222/ThieuNienTayDu-1.0.0-P15_20261222.jar`
SHA-256 `56A893D6487FC0E8813EEFD979287C43367F8FB4604BC814A5DB21EB87AD1B38` (1,074,861 B)
— đã cài QA (P14 `B7AB83E0` giữ `.P14_B7AB83E0.bak`). Primary `38A6EAE4…A661` KHÔNG đụng.
**Tests:** `gradlew build` **10/10 PASS** (exit=0, build+gametest, không flaky) — JUnit
**244/244** (0 fail, +3 SkillVfxSignatureTest), GameTest **33/33**. Log: TEST_RESULTS/P15_X10.

**P15 đã làm:**
1. **VFX chữ ký theo tướng** (`SkillVfx.castSignature`): 10 tướng có "dáng" particle riêng khi
   tung chiêu (trước cùng một vòng tròn) — dùng Fx bounded, nối vào cast() thật.
2. **Vòng kiểm 10 lần**: 10 build liên tiếp đều PASS (quy trình "kiểm đi kiểm lại 10 lần").
3. **Tài liệu 100 mục**: `DOCUMENTATION/P15_100_VAN_DE_va_Y_TUONG.md` (100 vấn đề + 100 ý tưởng
   + 100 kỹ thuật code, trích từ code thật/API đã verify, có [Đã-sửa]/[P15]/[P16+]).

**Checkpoint:** `BACKUPS/P15_VFX_POLISH_20261222/PRE` (208 file). Env `TNTD_WORLD_BAKE` rỗng.

**VIỆC TIẾP THEO (P16) — lấy từ tài liệu 100 mục, làm KỸ từng cái + test + kiểm 10 lần:**
1. Ảnh visual (owner chụp theo TEST_RESULTS/P12_SHOTLIST.md) — model này không đọc ảnh.
2. Map đẹp (owner duyệt nguồn + bake world QA).
3. Mannequin NPC skin người chơi (MannequinEntity — API đã verify).
4. RpgGuis/MarketGuis SGui → VanillaMenu (shop/auction).
5. GUI tộc: hiện cấp tộc + tiến độ RaceProgression.
6. Impact VFX theo kind skill (NOVA/BEAM/ZONE khác nhau).

**TRUNG THỰC:** "100 mục" là danh mục có thật, KHÔNG phải 100 thứ đã làm xong. Làm 100 thứ cùng
lúc = "nông" (chủ dự án cảnh báo). Mỗi mục P16+ làm kỹ + test + kiểm 10 lần, không làm ẩu đủ số.

## >>> PHIÊN 2026-12-22 (P14 SGui→VanillaMenu: trade + quest) — trước P15 <<<

**Candidate:** `STAGING/P14_20261222/ThieuNienTayDu-1.0.0-P14_20261222.jar`
SHA-256 `B7AB83E04314B7E3F31BE2C8AF62985A04CDE7ACAF38285072D906D37274DD60` (1,073,351 B)
— đã cài QA (P13 `1965A877` giữ `.P13_1965A877.bak`). Primary `38A6EAE4…A661` KHÔNG đụng.
**Tests:** `gradlew clean build` SUCCESS — JUnit **241/241** (0 fail), GameTest **33/33**.

**P14 đã làm:** chuyển `NpcTradeGui.openTrade`/`openNpcShopGui` + `NpcQuestManager.openGui`
từ SGui sang VanillaMenu (chest thuần). Logic giao dịch/nhiệm vụ atomic giữ nguyên 100%,
áp design system (khung + góc amethyst + banner người chơi). Kết quả: MỌI GUI người chơi
dùng hằng ngày (help/hero/race/trade/quest/daily/clan/dailyreward) giờ đều vanilla chest —
khách Radmin LAN không cần mod vẫn thấy + bấm được.

**VIỆC TIẾP THEO (P15):**
1. **Ảnh visual** — chủ dự án chụp theo `TEST_RESULTS/P12_SHOTLIST.md` (mô hình tướng P13 +
   GUI design system + trade/quest vanilla). Model này không đọc được ảnh.
2. **Map đẹp** — owner duyệt nguồn công trình hợp pháp + bake world QA.
3. **Mannequin NPC** skin người chơi (`MannequinEntity`).
4. **RpgGuis/MarketGuis** còn SGui một phần (shop/auction legacy) → chuyển tiếp.
5. **Click-test 4 mod overlap** + quyết promote.

## >>> PHIÊN 2026-12-22 (P13 VISUAL: hero models + GUI design system) — trước P14 <<<

**Candidate:** `STAGING/P13_20261222/ThieuNienTayDu-1.0.0-P13_20261222.jar`
SHA-256 `1965A8774780779CD081C6C96353F966DC3D6B3279609B70D0D4231074C9F912` (1,073,481 B)
— đã cài QA (P12 `E43EEC4B` giữ `.P12_E43EEC4B.bak`). Primary `38A6EAE4…A661` KHÔNG đụng.
**Tests:** `gradlew clean build` SUCCESS — JUnit **241/241** (0 fail, +8), GameTest **33/33**.

**Phản hồi chủ dự án "vẫn 1đ":** P12 sửa lỗi ẨN (sidebar vô hình, dedup, flaky test) — đúng
nhưng cái chủ dự án NHÌN THẤY và chấm điểm thì vẫn cũ. P13 tập trung 2 thứ THỊ GIÁC:
1. **Mô hình voxel cho MỌI tướng khi ult** (`HeroVfxModels` — MỚI, 10 signature): trước chỉ
   2/10 tướng có mô hình, 8 tướng còn lại chỉ particle → "VFX 0/10, phải có mô hình". Nay
   10/10 tướng có hình riêng, spawn qua DisplayEngine (BlockDisplay, TTL+budget), nối vào
   `UltimateEngine.cast`. +`HeroVfxModelsTest` (5 test).
2. **GUI design system đồng bộ** (`VanillaGuiKit`: corners amethyst + playerBanner + applyDesign):
   áp cho Help/Hero/Race — hết "gui cùi, nền trống, sơ sài". +`GuiDesignSystemP13Test` (3 test).

**Checkpoint:** `BACKUPS/P13_VISUAL_20261222/PRE` (205 file). Env `TNTD_WORLD_BAKE` rỗng.

**VIỆC TIẾP THEO (P14) — cần chủ dự án:**
1. **Chụp ảnh** theo `TEST_RESULTS/P12_SHOTLIST.md` (mô hình tướng + GUI mới) — model này
   không đọc được ảnh, chủ dự án là người duy nhất xác nhận "đẹp chưa".
2. **Map đẹp** — cần owner duyệt nguồn công trình hợp pháp + bake world QA.
3. **Mannequin NPC** skin người chơi (`MannequinEntity` — API đã xác nhận có trong 1.21.11).
4. **SGui legacy `NpcTradeGui` → VanillaMenu** (vanilla-compat).
5. **Click-test 4 mod overlap** + quyết promote.

**CHƯA làm (trung thực):** ảnh visual, map, mannequin NPC, SGui→vanilla, promote.

## >>> PHIÊN 2026-12-22 (P12 VFX+GUI+NPC+TRADE+COOLDOWN) — trước P13 <<<

**Candidate:** `STAGING/P12_20261222/ThieuNienTayDu-1.0.0-P12_20261222.jar`
SHA-256 `E43EEC4B91CED3D21C5A5BCF6641519BD9E813494B996227FF3419CFFBE6C8A4` (1,065,164 B)
— **đã cài QA** `TNTD_MapMoi_20261217` (P11 `A8165888` giữ `.P11_A8165888.bak`). Primary
`38A6EAE4…A661` KHÔNG đụng (verify lại sau khi cài).
**Tests:** `gradlew clean build` SUCCESS — JUnit **233/233** (0 fail, +24 test mới),
GameTest **33/33** "All 33 required tests passed", headless `runServer` **Done 0.321s 0 ERROR**.
**Bàn giao đọc trước:** `DOCUMENTATION/HANDOVER_PROMPT_P12.md` + trả lời 100 câu
`DOCUMENTATION/P12_ANSWERS.md` + báo cáo `DOCUMENTATION/WAVE_P12_VFX_GUI_NPC_REPORT.md`.

**P12 đã làm (nguyên nhân gốc, có test khoá — KHÔNG phải tính năng bề nổi):**
1. **Sidebar score VÔ HÌNH** (nguyên nhân "chưa có score"): holder `#tntd_` bị vanilla ẩn
   (`ScoreboardEntry.hidden()` = `owner.startsWith("#")`, bytecode 1.21.11). Đổi `tntd_row_`.
2. **VFX tướng 0/10**: `SkillVfx` (tier F→SSS) là CODE CHẾT (0 lời gọi). Nối vào cast thật.
3. **Cooldown item không hiện time**: set `ItemCooldownManager` khi cast → vanilla vẽ sweep.
4. **tellraw spam**: `TntdChat` dedup cùng nội dung 2.5s.
5. **Trade item thủ công**: nguyên liệu TỰ ĐẾM từ túi + 8 công thức theo realm.
6. **NPC vô hồn**: villager bị sét → PHÙ THỦY (witch), giữ tag+tên+config.
7. **GUI thiếu đầu người chơi**: `TntdHeads` (PROFILE component) trong help + hero GUI.
8. **Font xấu**: smallcaps font qua resource pack (PNG tự sinh, deterministic).
9. **Display leak**: TTL sweep (`DisplayEngine.setExpiry`/`sweepExpired` mỗi giây).
10. **Flaky test**: retry backoff trong `AtomicJsonFile` (root cause IOException Windows).

**Checkpoint trước sửa:** `BACKUPS/P12_VFX_GUI_NPC_20261222/PRE` (196 file + SHA manifest).
Env `TNTD_WORLD_BAKE` rỗng, không `world_bake_trigger.txt`.

**VIỆC TIẾP THEO (P13) — theo tác động người chơi:**
1. **Ảnh visual** — chủ dự án chụp theo `TEST_RESULTS/P12_SHOTLIST.md` (model này không đọc ảnh).
2. **Map đẹp** — cần owner duyệt nguồn công trình hợp pháp (Marketplace/CC0/CC-BY), bake world QA.
3. **VFX model cho MỌI tướng** (hiện mới tier hệ thống + Wukong pilot).
4. **NPC mannequin skin người chơi** (`MannequinEntity` — API đã xác nhận có trong 1.21.11).
5. **Thay SGui legacy `NpcTradeGui` bằng VanillaMenu** (vanilla-compat).
6. **Click-test 4 mod overlap** + quyết promote P12 → primary (kèm tắt enable_home/rtp).

**CHƯA làm (trung thực):** map, VFX-mọi-tướng, mannequin NPC, SGui→vanilla, screenshot,
click-test overlap, promote. Chi tiết: `P12_ANSWERS.md` §L.

## >>> PHIÊN 2026-12-23 (P11 TIME-TEXT) — trước P12 <<<

**Candidate:** `STAGING/P11_20261223/ThieuNienTayDu-1.0.0-P11_20261223.jar`
SHA-256 `A81658881A4F2304B09A9442B10DA61540EA8D2F9BDAC9DAC0B69D559241DF2A` (1,056,726 B)
— đã cài QA `TNTD_MapMoi_20261217`. Primary nguyên `38A6EAE4…A661`.
**Tests:** `gradlew clean build` SUCCESS 43s — JUnit **209/209** (43 suite), GameTest **33/33**.
**P11:** TimeText — chuẩn hoá thời gian tiếng Việt có dấu (giây/phút/giờ/ngày/tháng),
thay toàn bộ `"Xs"`; sửa chuỗi thiếu dấu (DiTich, PvPArena).
**⚠ BÀN GIAO SANG PHIÊN P12:** `DOCUMENTATION/HANDOVER_PROMPT_P12.md` — ĐỌC TRƯỚC TIÊN. Gồm
đường dẫn, trạng thái, quy tắc bất biến, tóm tắt P1→P11, **đánh giá của chủ dự án sau khi vào
test** (GUI 1/100, tính năng 1/1000, VFX tướng 0/10, còn thiếu 99 điểm), thứ tự ưu tiên, và
**100 câu hỏi định hướng**. P12 phải nâng chất lượng thực sự thay vì thêm tính năng bề nổi.

## >>> PHIÊN 2026-12-21 (P9 SERVER POLISH) — trước <<<

**Candidate mới nhất:** `STAGING/P9_20261221/ThieuNienTayDu-1.0.0-P9_20261221.jar`
SHA-256 `3F2A7A17C3632B78D627F971F694ADD69DE4D0DFA2F7513F1792520D5ED33CB9` (1,037,996 B)
— **đã cài QA** `TNTD_MapMoi_20261217` (P8 `980A2E90` giữ `.P8_*.bak`).
Primary vẫn `38A6EAE4…A661`. Báo cáo: `DOCUMENTATION/WAVE_P9_SERVER_POLISH.md`.
Kế hoạch: `DOCUMENTATION/ROADMAP_P9_SERVER_POLISH.md`.
**Tests:** `gradlew build` SUCCESS 25s — JUnit 196/196, GameTest 30/30, PermissionAudit PASSED.

**Đã làm P9:**
1. **Bỏ tiền tố tntd** → lệnh chuẩn: `/home /sethome /delhome /homes /rtp /race /sec /tgive`;
   bỏ `/reload`. (Cần `essential_commands` tắt enable_home/enable_rtp — đã tắt ở QA, có backup;
   **primary chưa tắt**.)
2. **Jail + Mute** thật (PunishmentManager, persist JSON, enforce chat/command + leash).
   Lệnh `/jail /unjail /mute /unmute`. Test 7 JUnit.
3. **Hero GUI vanilla** (VanillaHeroGui) — sửa "không thể đổi tướng", đổi có phí $2500.
4. **Trade 54ô crafting** (VanillaCraftTradeGui) — `/npctrade`, nhiều nguyên liệu/ô rõ ràng.
5. **Bảng quản trị** `/panel` + **quyền** `/perm op|deop|info` + LuckPerms read-only.
6. **Bảo vệ**: mixin chặn nổ + chặn ném đồ trong SafeZone (verify applied).
7. **Mod audit** (7 giữ / 4 xem xét tắt, chưa tắt).

**Việc tiếp theo:** runtime client (BLK-12/14) kiểm jail/mute/panel/perm/hero/trade/anti-drop;
cập nhật 200 tiêu chí (H); click-test 4 mod overlap; nếu promote P9 → tắt enable_home/rtp ở primary.

## >>> PHIÊN 2026-12-20 (P8 COMMAND COLLISION FIX) — trước P9 <<<

**Candidate mới nhất:** `STAGING/P8_20261220/ThieuNienTayDu-1.0.0-P8_20261220.jar`
SHA-256 `980A2E903CA34EEEC95A289E12EECC3D6B50B01CE750D1B1734875DBF4A6534E` (987,814 B)
— **đã cài QA** `TNTD_MapMoi_20261217` (P6B `438C4F3E` giữ `.P6B_438C4F3E.bak`).
Primary `1.21.11(1)` vẫn `38A6EAE4…A661`. Manifest: `STAGING/P8_20261220/MANIFEST_P8.txt`.
Báo cáo: `DOCUMENTATION/WAVE_P8_COMMAND_COLLISION.md`.

**Tests:** `clean build` **BUILD SUCCESSFUL 40s** — JUnit **183/183** (39 suite, 0 skip),
**GameTest 30/30**, `PermissionAuditTest` (verify/) **ALL PASSED, 0 SKIP**.
Log: `TEST_RESULTS/P8_CLEAN_BUILD.log`.

**Đã làm phiên P8:**
1. **Chứng minh xung đột tên lệnh** (không đoán): javap brigadier `CommandNode.addChild` →
   đăng ký trùng literal thì **gộp node**, `existing.command = new.command`, `requires()` giữ
   của bản **trước**; thí nghiệm sống xác nhận không ném lỗi, ai thắng tuỳ thứ tự nạp.
2. Quét 65 JAR QA (`P11_TNTD_COLLISION_SCAN.txt`) → TNTD đụng: `trade` (mod trade-1.4.2),
   `home` + `rtp` (essential_commands, còn gắn require level 2 → `/rtp` thành admin-only!),
   `lp` (LuckPerms), `reload` (vanilla), `/hero` trùng 2 lần nội bộ, `AuraCommands` alias vòng
   lặp đè `stats` + `kynang`.
3. **Sửa:** `/trade`→`/npctrade`; home → `/tntdhome /tntdsethome /tntddelhome /tntdhomes`;
   `/rtp`→`/tntdrtp`; `/reload`→`/tntdreload`; bỏ `/lp` (giữ `/kho`); hợp nhất `/hero`
   (giữ `reset` admin-only); Aura chỉ còn alias `aura`,`tuvi`; help + hints trỏ tên mới và bỏ
   lệnh **ma** `/skillkit`, `/diemdanh`; CombatTag chặn thêm `tntdhome/tntdsethome/tntdrtp`.
4. **Test mới:** `CommandCollisionContractTest` (9 JUnit), `CommandTreeGameTests` (GameTest,
   dựng dispatcher thật). Sửa `PermissionAuditTest` (đường dẫn chết → luôn SKIP mà vẫn xanh).
5. Checkpoint trước sửa: `BACKUPS/P8_COMMAND_COLLISION_20261220-2235/PRE` (181 file).

**Việc tiếp theo:** BLK-12/BLK-14 runtime — launch QA client, gõ `/npctrade`, `/tntdhome`,
`/hero`, xem `/home` của essential vs TNTD ai thắng. `day/night/fly/noon/sun/rain` vẫn trùng
essential (cả hai gate level 2) — chờ quyết định.

## >>> PHIÊN 2026-12-20 (P6 QA FIX) — trước P8 <<<

**Trạng thái:** filesystem đã tiến nhiều wave sau các mục bên dưới (WAVE1→10 ngày 19/12,
rồi P2/P3/P3.1/P4/P5 ngày 20/12 trong `STAGING/P2_20261220` + `STAGING/P3_20261220`,
master audit 200 tiêu chí). Các mục PROMPT 1–4 bên dưới là **lịch sử**, không còn mô tả
trạng thái hiện tại.

**Candidate mới nhất:** `STAGING/P6_20261220/ThieuNienTayDu-1.0.0-P6B_20261220.jar`
SHA-256 `438C4F3E1D77F96974A29AE3638EF6440B81A2E074CDE0D760F52EB38591E664` (985,319 B)
— **đã cài vào QA instance `TNTD_MapMoi_20261217`** (bản P6 `EAA527B0` vẫn giữ trong STAGING).
Primary `1.21.11(1)` vẫn `38A6EAE4…A661`, world gốc không đụng.

**Tests:** `clean build` BUILD SUCCESSFUL 26s — JUnit **174/174** (38 suite, 0 skip),
**GameTest 23/23 "All 23 required tests passed"**, headless `runServer` `Done (1.125s)` 0 ERROR.
Log: `TEST_RESULTS/P6_QA_20261220/p6_cleanbuild_2.log`, `p6_clean_build.log`, `p6_boot.log`.

**Đã làm phiên này:**
1. Xác minh điểm dừng thật: wave GUI P6 (source 10:41→13:09 20/12) **đã tồn tại + đã cài QA
   nhưng chưa từng chạy GameTest, không có candidate, không có báo cáo**.
2. **Sửa regression P6-QA-1**: `AntiBotEngine` (Wave 11) kick mock player của GameTest
   (`test-mock-player` chứa `-` → INVALID_NAME, IP rỗng → "unknown") ⇒ `:runGameTest` ĐỎ từ
   19/12. Thêm `TEST_HARNESS_PREFIX`/`isTestHarness()` bypass ở `AntiBotEngine.evaluateJoin`
   + `TntdSecurityBridge` JOIN + test khoá cả hai chiều. → GameTest 19/20 → **20/20**.
3. **Đóng BLK-13 (QA + primary)**: script `SCRIPTS/build_mod_manifest.ps1` (đọc fabric.mod.json
   trong JAR; đã sửa bug bỏ sót `*.jar.disabled`) → `QA_MODMANIFEST_MAPMOI_20261220.csv`
   (**77 file** = 66 bật + 11 disable) và `PRIMARY_MODMANIFEST_20261220.csv`
   (**80 file** = 70 bật + 10 disable, khớp ghi nhận lịch sử "70 jar + 10 disabled"). Phát hiện
   **4 mod trùng chức năng TNTD**: `antilog`, `phongcheckprofiles` (trùng AntiBot/Auth),
   `noobtrade`, `trade` (trùng NpcTradeGui); `essential_commands` nghi đè `/home`.
   Cả hai instance: 0 trùng mod_id, 0 thiếu fabric.mod.json, 0 mục REVIEW.
4. Báo cáo wave: `DOCUMENTATION/WAVE_P6_GUI_VISUAL_AND_GAMETEST_FIX.md` (8 mục).
5. Checkpoint trước sửa: `BACKUPS/P6_QA_FIX_20261220-161128/PRE` (174 file + SHA manifest).
6. **P6-QA-2 — HUD chưa từng được test**: `ActionBarManager.tick`/`ScoreboardManager.tick`
   nuốt mọi `Throwable`, nên HUD hỏng vẫn build xanh. Tách `buildBar`/`buildContent`/`update`
   package-visible + thêm `gametest/HudVisualGameTests.java` (3 GameTest: ActionBar mọi trạng
   thái máu/nộ/tag, sidebar ≤15 dòng + font-safe + tên cảnh giới theo BẬC, `update()` gọi trực
   tiếp 3 lần không ném) → **GameTest 20 → 23/23**, candidate `P6B 438C4F3E`.
   SELF-CHECK: lần chạy đầu HUD test ĐỎ do **test sai** (so `"Cảnh giới: Phàm".contains("§7Phàm")`
   — sidebar cố ý strip `§` qua `plain()`); sửa TEST, không bẻ production.

**Kết luận quan trọng đã chốt bằng bytecode (báo cáo P6 §9):** `§` trong `Text.literal` **vẫn
được client 1.21.11 parse thành màu** (`TextVisitFactory.visitFormatted` chứa `sipush 167` +
`Formatting.byCode`; `TextHandler` gọi 5 lần). → 760 dòng `§` trong chat/GUI **không phải bug**,
đừng "sửa" hàng loạt. Hex `&#RRGGBB` mới là thứ vanilla không parse (chỉ còn 2 tham chiếu
trong test/doc). Bằng chứng: `TEST_RESULTS/P7_SECTION_BYTESCODE_EVIDENCE.txt`.

**Việc tiếp theo theo thứ tự:**
0. **Nếu phiên sau chạy model có vision**: ảnh mới nhất trong `TEST_RESULTS/` là **19/12 07:00**
   (70 PNG, 65 tên riêng) — tức **không có bất kỳ ảnh nào cho HUD/GUI wave P6 + candidate
   P6B (20/12)**, bất kể phiên nào có xem được ảnh hay không. Ảnh 18–19/12 thuộc các đợt QA
   trước (spawn/heart pack/hub) và đã được Prompt 2 mô tả trong báo cáo. Model phiên 20/12
   **không đọc được ảnh**, nên phiên sau có vision sẽ tiết kiệm được bước launch lại client
   nếu chỉ cần đối chiếu ảnh cũ.
1. **BLK-12 vẫn MỞ (quan trọng nhất)**: chưa có ảnh client cho HUD/GUI/boss của wave P6.
   Launch QA (`TNTD_MapMoi_20261217` → world `TNTD_WORLD_V2_STAGING`), chụp vào
   `TEST_RESULTS/P6_QA_20261220/`: HUD mất/hồi máu + absorption + đổi dimension; sidebar
   bậc 1→9; `/chontuong` `/shop` `/tutorial` `/daily`; BossBar chỉ hiện trong 128 block.
2. Kiểm overlap thật: gõ `/home`, chuột phải villager → ghi GUI/lệnh nào thắng; nếu lỗi thì
   disable 4 mod overlap (đã backup) rồi QA lại.
3. Owner: BLK-07 (LAN heart-pack URL), BLK-09 (manual Yes), duyệt promote P6 → primary.
4. 200-criteria master audit (`DOCUMENTATION/TNTD_200_CRITERIA_MASTER_AUDIT…md`, 85 DONE /
   25 PARTIAL / 31 NOT TESTED / 51 NOT STARTED / 8 OWNER tại thời điểm 19/12 22:50) cần cập
   nhật lại theo candidate P6 — chưa làm.

## >>> PROMPT 4 (2026-12-19) — LỊCH SỬ <<<

**Trạng thái:** gameplay polish + persistence parity + báo cáo tổng hợp. Candidate chính thức:
`STAGING/ThieuNienTayDu-1.0.0-prompt4-rc1.jar` SHA `683FFA22…9905` (848,915 B), NOT installed.
Tests: clean build SUCCESS, JUnit 141/141, GameTest 14/14. Report:
`DOCUMENTATION/TNTD_CUMULATIVE_PROMPT1_TO_4.md` + `EXECUTION_CONTROL/PROMPT4_PROGRESS.md`.

**Đã làm P4:** RaceManager cast charge-on-accept + race cooldown persist qua RaceStore (file cũ
tương thích); NpcTradeGui.saveOffers + TradeEditorGui → AtomicJsonFile; GameTest race đổi
semantics (cooldown sống qua disconnect); RaceCastCooldownTest mới; audit 150+ lệnh — mọi lệnh
tham chiếu trong text người chơi đều tồn tại; QA profile nâng lên prompt4-rc1.

**Việc tiếp theo theo thứ tự:**
1. BLK-12/T-064 — runtime QA client: nâng không cần (profile đã 683FFA22), launch
   `C:\Users\ASUS\AppData\Local\Programs\PrismLauncher\prismlauncher.exe --launch TNTD_P2_QA_20261219 --world TNTD_P2_QA_WORLD`.
   Checklist: GUI journey (/chontuong click, /shop /tutorial /daily), cast技能 thực tế (mana trừ
   đúng 1 lần, báo thiếu mana không mất gì), race ability → restart server → cooldown còn,
   map hub + đường, VFX Ngộ Không ult + 1 chiêu khác, ảnh F2 → TEST_RESULTS/P4_QA_*.
   LƯU Ý: world cheats đang OFF → /time set từ chối (BLK-11); bật cheats khi tạo world hoặc
   capture lúc sáng.
2. Mod manifest theo cột prompt §6 (danh sách mod primary/QA/vanilla + SHA + license).
3. Nghiên cứu NNGroup onboarding + Unity level design → áp dụng cụ thể sau khi có ảnh runtime.
4. Owner: BLK-07 (LAN heart-pack URL), BLK-09 (manual Yes), review + cài prompt4-rc1.

## >>> PROMPT 3 (2026-12-19) — ĐỌC TRƯỚC <<<

**Điểm tiếp quản (phiên Prompt 3, Qwen 4):** phiên trước (nhãn "PROMPT4", ngắt do hết hạn mức
model 06:52–07:12 ngày 19/12) đã sửa source nhưng CHƯA ghi báo cáo. Promt 3 đã:

1. Verify: 13 file source đổi so với `BACKUPS/PROMPT4_20261219-065239/PRE` (06:56–07:12);
   `build/libs/ThieuNienTayDu-1.0.0.jar` = SHA `3DDF6B27…AEC094E` (848,270 B) =
   `STAGING/…visual-quality-a4-rc2.jar` → candidate tương ứng source, nhưng tests CHƯA được xác nhận
   (build bị ngắt trước khi ghi test-results đầy đủ).
2. Chạy lại `gradlew clean build` từ source hiện tại: **BUILD SUCCESSFUL 2m22s, JUnit 139/139
   (27 suite, 0 fail — gồm ManaCostPolicyTest mới), GameTest 14/14. JAR hash KHÔNG đổi
   (`3DDF6B27…`) → build tái lập được từ source đã lưu.** Log: `PROJECTS/ThieuNienTayDu/p3_build.log`.
3. Checkpoint trước khi sửa: `BACKUPS/PROMPT3_20261219-20261219-115941/PRE` (manifest 144 file + JAR).
4. Stage candidate chính thức: `STAGING/ThieuNienTayDu-1.0.0-prompt3-rc1.jar`
   SHA `3DDF6B27…` (chưa cài vào primary). Update mods của QA profile
   `TNTD_P2_QA_20261219` lên candidate này (bản prompt2 giữ `.bak_prompt2`).

**Nội dung wave trước (đã verify qua diff, coi như DONE về source):**
- Skill mana thật: `Balance.manaCost()` + charge-on-accept trong `SkillEngine.cast` + hiển thị Linh Khí
  trong skill book + `ManaCostPolicyTest` (3 test). Ult bay giờ chỉ dành tướng "Phi Thiên" (fix bug mọi
  tướng đều bay). Khử trùng tiếng dragon growl ult.
- AtomicJsonFile cho QuestManager/TutorialManager/BossConfigManager/NPCConfigManager/TreasureManager
  (thay FileWriter — chống truncate khi crash).
- QuestManager.init clear maps trước load (chống dup state qua re-init); starter chain
  story_arrive/story_race/story_travel + grantQuestXp.
- ModEvents: DataManager flush khi save, heart-pack stop khi world unload, v.v.

**Việc Prompt 3 còn lại (chưa xong — đọc `DOCUMENTATION/PROMPT3_RESUME_VISUAL_QA.md` để biết chi tiết):**
- Runtime QA client (GUI journey, HUD, map, VFX) trên QA profile với candidate prompt3-rc1 — CHƯA chạy.
- LAN peer heart pack: chưa kiểm chứng (BLK-07 mở).
- Report Prompt 3 + cập nhật ledger/timeline.

## >>> PROMPT 2 (2026-12-19) — ĐỌC TRƯỚC <<<

**Trạng thái:** independent audit Prompt 1 + fix regression P0 (`rows=0`) + onboarding/perf + real client + vanilla client QA.
Candidate: `STAGING/ThieuNienTayDu-1.0.0-prompt2-rc1.jar` SHA `3D311C5C...FF214` (847,247 B), NOT installed.
Report: `DOCUMENTATION/PROMPT2_AUDIT_FIX_QA_REPORT.md`. JUnit 135/135, GameTest 14/14, clean build OK.

**Đã verify runtime:**
- singleplayer copy: welcome-first chat order, 0 tick stalls
- **vanilla client (fabric-api only, no TNTD) on dedicated server**: pack prompt -> accept policy ->
  pack in reload list (`server/00000000/7a1e7d2c-…`) -> HUD hearts 0 (control 13)

**Owner next:**
1. Clear User env `TNTD_WORLD_BAKE` (BLK-06).
2. 1 vanilla session clicking "Yes" on the pack prompt by hand (BLK-09).
3. LAN/remote: host zip + `-Dtntd.heartPackUrl=<url>` (BLK-07).
4. Review + install prompt2-rc1 (backup primary first).
5. Next wave: VFX + map visual QA (BLK-10).

## >>> PROMPT 1 (2026-12-19) — ĐỌC TRƯỚC <<<

**Trạng thái:** audit + fix source xong; candidate staged, chưa cài. Report:
`DOCUMENTATION/PROMPT1_AUDIT_AND_FIX_REPORT.md`. Tests: JUnit 135/135, GameTest 12/12, clean build OK.
Candidate: `STAGING/ThieuNienTayDu-1.0.0-prompt1-rc1.jar` SHA `D71EB277EBC8B57C832DE03660D795C2F1923C83C62504FA6A051B7E9BCA284B`
(844,221 B). Chưa đụng primary instance / world gốc / QA profile / candidate cũ.

**Việc owner làm ngay (theo thứ tự):**
1. Xoá env User: `[Environment]::SetEnvironmentVariable('TNTD_WORLD_BAKE',$null,'User')` (BLK-06) —
   nếu không, mọi launch sẽ bake + `server.stop(false)`.
2. (Nếu test peer LAN/remote) host zip heart pack ở URL reachable và thêm JVM `-Dtntd.heartPackUrl=<url>` (BLK-07).
3. Chạy 1 session vanilla client với candidate (copy sang profile QA copy, KHÔNG đụng primary) kiểm:
   - click GUI chọn tướng / `/shop` / `/tutorial` / `/daily` hoạt động (P0 fix);
   - tim vanilla ẩn với player thường, admin (op level 2) vẫn thấy tim;
   - ActionBar hiển thị HP/max + absorption sau khi bị đánh/hồi/poison/respawn;
   - cast chiêu → thoát → vào lại (và restart server): cooldown còn nguyên;
   - đang bị đánh → thoát → vào ngay: máu KHÔNG hồi đầy + debuff ngắn;
   - `/rtp` dịch chuyển thật; `/chonnghe` mở bảng chọn tộc; tutorial hiện bước 0.
4. Nếu ổn: cài candidate vào primary (quy trình backup trước như các đợt trước).

**Chưa fix (biết rõ):** non-atomic `FileWriter` ở vài config manager (Tutorial/Quest/NPCConfig/BossConfig/
KiepNan/Treasure); skill không trừ mana; dồn tin nhắn lúc join; kiểm kê mod lạ ở primary.

## Đọc trước (thứ tự)
1. `AUTONOMOUS_EXECUTION_STATE.md` — trạng thái hiện tại.
2. `MASTER_TASK_LEDGER.csv` — task + trạng thái + evidence.
3. `OPEN_BLOCKER_REGISTER.md` — blocker external/cần duyệt.
4. `../CHANGELOG.md` — lịch sử thay đổi.

## Trạng thái filesystem (verify nhanh)
- Primary instance: `C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\`
- 70 JAR (69 gốc + tntd-backup P2), 10 disabled.
- `saves/TNTD_RADMIN_WORLD` tồn tại (61+1 files, NPC đã dedup 14).
- `mods/TntdBackup-1.0.0.jar` SHA `8E494DF3…FDCE39`.
- 0 Minecraft process (luôn kiểm tra trước khi làm gì liên quan launch).

## Task tiếp theo theo dependency (tự làm được, không cần owner)
**ĐÃ HOÀN THÀNH (phiên này):** T-010 (permission matrix), T-012 (lp verify), T-014/015/016 (Race/Rank/Team audit), T-019 (Economy audit). Tất cả = AUDITED, có tài liệu + ledger.

**ĐÃ HOÀN THÀNH (phiên autonomous này):** T-010, T-012, T-014, T-015, T-016, T-018, T-019, T-020, T-021 (datapack DPD-1 built). Bộ EXECUTION_CONTROL đủ 7 file (STATE, LEDGER, TIMELINE, NEXT_ACTION, BLOCKER, GATE_HISTORY, SCORECARD, RECOVERY).

## VISUAL HUB A2 AUDIT (17/12/2026) — EAVE FIX, candidate A2 STAGED
- Audit độc lập A1 tìm thấy 1 lỗi CRITICAL visual: **eave roof floating** (quartz stairs tại cy+11 cz±2 không có chống đỡ — thân cổng chỉ cz-1..cz+1).
- **Fix trực tiếp A2:** cornice calcite liên tục cy+11 span cz-2..cz+2 (nối overhang vào mép cổng) + stair tier cy+12 trên cornice → mọi eave block có chống đỡ. Thêm test `eaveRoofIsSupportedNotFloating`.
- JUnit 76/76 (HubGeometryContractTest 9/9). Clean JAR 798,394B SHA `3B6FDB95…7C006`.
- Candidate A2: `STAGING\ThieuNienTayDu-1.0.0-visual-hub-a2-rc1.jar`. A1 candidate + checkpoint A1 + baseline P13 + mods JAR: KHÔNG đụng.
- Report: `DOCUMENTATION\VISUAL_HUB_A2_AUDIT.md` (10 mục, VERIFIED/REPORTED/NOT TESTED đầy đủ). Checkpoint A2: `BACKUPS\TNTD_VISUAL_A1\POST_A2\CP_20261217-232709\`.
- **Owner next:** bake `tam_gioi_slice` trên BẢN SAO world + launch với candidate A2 + inspect hub. Hub visual runtime / vanilla peer / runtime perf = NOT TESTED. KHÔNG cài candidate vào instance.

## VISUAL HUB A1 (17/12/2026) — SOURCE PASS,_candidate STAGED
- buildHub restyle (vanilla-only): bỏ gold cross grid, 5 lối đi realm 3-wide, cổng eave stairs, tháp quartz+calcite, race pad podium, trụ quartz. Chỉ sửa WorldBaker.buildHub + test mới.
- JUnit 75/75 (67 regression + 8 HubGeometryContractTest). Clean JAR 798,372B SHA `818463B0…E0417`.
- Candidate: `STAGING\ThieuNienTayDu-1.0.0-visual-hub-a1-rc1.jar`. Baseline JAR (unified-rc1 + mods) KHÔNG đụng (38A6EAE4…). World không bake, không trigger.
- Report: `DOCUMENTATION\VISUAL_HUB_A1_REPORT.md`.
- **Owner next:** bake `tam_gioi_slice` trên BẢN SAO world + inspect hub visual; CHƯA thay JAR instance thật đến khi chấp nhận. Hub visual runtime + vanilla peer = NOT TESTED.

## STAGE 1 + STAGE 2 COMPLETE (17/12/2026) — FINAL REPORT ĐÃ TẠO
- Unified P13 JAR (SHA 38A6EAE4…A661) ĐÃ CÀI vào primary instance + TntdBackup P2 (8E494DF3…DCE39). 70 jar + 10 disabled, 0 dup mod ID.
- World TNTD_RADMIN_WORLD snapshot trước thay đổi. Radmin re-verify (IP 26.246.145.51 vẫn đúng, ping OK).
- **FINAL REPORT gộp cả 2 stage:** `DOCUMENTATION/TNTD_P13_STAGE_1_2_FINAL_REPORT.md` (PART A-H). Quality 86/100.
- **Việc còn lại = OWNER/EXTERNAL (không tự làm được):**
  1. Launch instance (unified P13 + backup P2) → verify mod load + backup snapshot đầu tiên.
  2. Mở TNTD_RADMIN_WORLD → visual map + NPC + GUI runtime.
  3. Esc → Open to LAN → ghi port → cho vanilla peer join `26.246.145.51:<port>`.
  4. Backlog dev (nếu tiếp tục): S2-01 admin GUI vanilla, S2-02 sell-flow, S2-03 Clan depth, S2-07 GUI tests, S2-05 remove SGui.
- **KHÔNG đánh dấu FULL ACCEPTANCE** cho đến khi các gate runtime/vanilla-peer có evidence thật.

## STAGE 1 COMPLETE (17/12/2026) — READY FOR STAGE 2
- Stage 1 xong: 8/8 player-facing GUI migrated vanilla (Help, Shop, NPC Trade, Quest NPC, Race, Tutorial, Clan, Daily Quest, Daily Reward). Admin GUIs = Stage 2 backlog (S2-01).
- Build SUCCESSFUL 27s; JUnit 67/67; GameTest 9 chạy sạch.
- Stage 1 candidate JAR: `RELEASES\ThieuNienTayDu-1.0.0-P13-stage1.jar` SHA `38A6EAE4…A661`.
- **ĐỌC TRƯỚC KHI LÀM STAGE 2:** `STAGE_2_HANDOVER.md`, `STAGE_2_BLOCKER_REGISTER.md`, `STAGE_2_SOURCE_MANIFEST.csv`, `STAGE_1_COMPLETION_REPORT.md`.
- Stage 2 next: S2-01 admin GUI vanilla (permission re-check + audit) → S2-02 NpcTradeGui sell-flow → S2-03 Clan depth → S2-05 remove SGui (sau S2-01) → S2-07 GUI unit tests.
- Vanilla runtime verify (S2-06) = EXTERNAL, cần peer thật.

## P13 GUI STATUS trước đó (17/12/2026): Vanilla GUI Engine — 4/8 player GUIs MIGRATED
- DONE (vanilla, build+test PASS): VanillaMenu engine (+openInfoMenu), VanillaTradeGui, VanillaHelpGui. Routed: /shop, /helpbook, openNpcTradeGui (click NPC), openQuestNpcGui (quest dialog). Legacy SGui giữ private.
- Candidate JAR: `RELEASES/ThieuNienTayDu-1.0.0-P13-vcandidate4.jar` SHA `9A88744E…F64E5CA` (792,358B).
- NEXT (cùng engine VanillaMenu, làm tiếp từng cái):
  1. TutorialManager → vanilla (tiến độ lưu, không lặp).
  2. RaceGui (/tntdrace) → vanilla chest.
  3. ClanManager GUI → vanilla chest.
  4. DailyQuestManager GUI → vanilla chest.
  5. Admin GUIs (ItemEditGui, NpcTradeAdminGui, TradeEditorGui) → vanilla chest (permission server-side).
  6. MarketGuis.openDailyReward → vanilla.
- Sau khi migration player-facing xong: đánh giá remove SGui dependency (chỉ khi không còn module dùng — §8).
- VANILLA LIVE TEST REQUIRED: cần vanilla peer thật (BLK-02). Không tuyên bố PASS qua unit test.
- Build/test mỗi lần: `gradlew build` (expect GameTest 9/9 + JUnit 67/67) → copy JAR vào RELEASES với SHA.

## P13 STATUS trước đó (17/12/2026): NPC Identity Hardening — source COMPLETE
- Source workspace: `PROJECTS/ThieuNienTayDu` (git copy, gốc không sửa).
- 3 class mới (NpcIdentity/NpcTemplate/NpcRegistry) + reconcileP13 wired vào ModEvents.
- JUnit 67/67 PASS, GameTest 9/9 PASS, build SUCCESSFUL.
- World TNTD_RADMIN_WORLD: backfill 5/14 NPC keys, 0 dup, không mất NPC.
- Candidate: `RELEASES/ThieuNienTayDu-1.0.0-P13-npc-hardening.jar` SHA `CF75489C…D450`.
- **CHƯA cài vào instance** (đúng §6: chờ quality gate + owner test).

## Việc tiếp theo khi owner quay lại
1. **Runtime verify P13**: owner copy P13 jar vào instance (thay TNTD intermediate hiện tại — có backup ở BACKUPS/MODS_*), launch, kiểm tra log `[TNTD][P13]`, `/npc` count, restart 2 lần không dup.
2. BLK-04: SGui → vanilla GUI redesign (vanilla-compat lớn nhất).
3. BLK-02: Radmin LAN + vanilla peer.
4. Quyết định template cho 5 legacy NPC (Tử Vi Tiên Tử, Thương Nhân Tam Giới, Chưởng Sự Bang Hội, Hoa Quả Sơn Thủ Vệ, Võ Sư Luyện Chiến).

## TÌNH TRẠNG TRƯỚC P13: mọi công việc ĐỘC LẬP đã exhausted.
Còn lại đều là:
- **EXTERNAL (cần owner launch/vanilla peer):** BLK-01 (runtime backup), BLK-02 (Radmin LAN + vanilla join), runtime validate datapack + map + NPC + race + rank + permission.
- **CẦN OWNER DUYỆT (đụng source TNTD):** BLK-03 (NPC stableKey fix), BLK-04 (SGui→vanilla GUI redesign — ưu tiên cao nhất cho vanilla-compat), BLK-05 (nâng P12), T-013 (HELPER/MODERATOR tier), T-022 (rename /lp), Clan depth, Sentinel implement, Race env modifiers, Rank trial breakthrough.

## Nếu phiên mới tiếp tục (chỉ khi có quyền mới)
1. Đọc SESSION_RECOVERY.md → verify filesystem.
2. Nếu owner đã approve BLK-04 (SGui redesign): ưu tiên implement vanilla container menu cho NpcTradeGui/Tutorial/RpgGuis (giá trị vanilla-compat lớn nhất).
3. Nếu owner approve BLK-03: fix NpcManager stableKey cho NPC nội thất + regression test.
4. Nếu có vanilla peer thật: chạy checklist RADMIN_DEPLOYMENT.md §4 + xác nhận gameplay core.
5. Build thêm datapack DPD-2 (Trial loot/advancement) nếu muốn mở rộng content.

## KHÔNG tự làm tiếp (tránh vi phạm quy tắc)
- Không tự launch GUI Minecraft (cần owner, §6/§8).
- Không tự sửa source TNTD để "làm đẹp báo cáo" khi chưa được duyệt (BLK-03/04/05).
- Không giả lập vanilla peer PASS (BLK-02).
- Không tạo datapack/feature rỗng chỉ để tăng số lượng (§5).

## Task CHỜ OWNER (không tự làm — external/approval)
- BLK-01: launch + runtime backup verify.
- BLK-02: Radmin LAN + vanilla peer join.
- BLK-03: source fix NPC stableKey.
- BLK-04: SGui → vanilla menu redesign.
- BLK-05: nâng cấp primary lên P12?
- T-013: HELPER/MODERATOR tier (cần duyệt đụng source).
- T-022: rename /lp (cosmetic, cần duyệt).

## Quy tắc resume (§4)
- Không chạy lại phần đã VERIFIED (T-001..T-012 đã xong có evidence).
- Không tạo duplicate project/tài liệu.
- Mỗi đơn vị công việc xong → cập nhật ledger + STATE + NEXT_ACTION trước khi chuyển task.
- Kiểm tra filesystem trước khi giả định bất cứ gì còn đó.