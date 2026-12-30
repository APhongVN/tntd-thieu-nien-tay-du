# EXECUTION_TIMELINE.md — Dòng thời gian thực thi

## 2026-12-17 — Phiên autonomous (tiếp nối Phase 1)

### Khởi đầu phiên
- Resume: verify filesystem (70 jar, world tồn tại, tntd-backup cài, 0 MC process).
- Phát hiện EXECUTION_CONTROL chưa tồn tại → tạo + điền bộ nhớ tiến độ (7 file).

### Công việc hoàn thành (theo dependency graph)
1. **T-010 Permission matrix audit** — 78 command, 26 admin-gated, kiểm tra internal guard. → PERMISSION_MATRIX.md.
2. **T-012 lp command verify** — xác nhận `/lp` = personal Ender Chest (không phải LuckPerms, an toàn). 
3. **T-019 Economy audit** — MoneyLedger idempotent once(), AuctionManager lock+expiry, TransactionJournal. → ECONOMY_TRADE_DESIGN.md (81/100).
4. **T-014 Race audit** — 8 tộc RaceType, server-authoritative, vanilla-compatible, có weakness. → RACE_SYSTEM.md (84/100). Gap: day/night+moon modifiers.
5. **T-015 Cultivation rank audit** — 9 bậc Thổ→Tiên, XP curve diminishing, quest gate. → CULTIVATION_RANKS.md (82/100). Gap: trial breakthrough.
6. **T-016 Clan/Hành Đoàn audit** — synchronized CRUD + persistence. → TEAM_SYSTEM.md (70/100). Gap: role/transfer/leaderboard/chat.
7. **T-018 Sentinel design** — evidence-score + layered anti-bot/spam/cheat, tận dụng hệ có sẵn. → TNTD_SENTINEL_SECURITY.md (DESIGNED).
8. **T-020 Help Center audit+design** — phát hiện SGui phụ thuộc lan (NpcTradeGui/Tutorial/helpbook/RpgGuis). → HELP_CENTER_SPEC.md (68/100). → nâng BLK-04 thành blocker hệ thống.

### Phát hiện quan trọng trong phiên
- **SGui dependency lan rộng** (BLK-04 nâng cấp): nhiều GUI dùng `eu.pb4.sgui SimpleGui` → vanilla player không thấy. Chat-based vẫn OK. Đây là blocker vanilla-compat lớn nhất, cần owner duyệt redesign.
- Economy/Race/Rank nền tảng CHẮC (server-authoritative, có test) — không cần xây lại, chỉ enhancement.

### Trạng thái cuối phiên
- Tất cả audit độc lập (không cần GUI/owner) đã xong.
- Còn lại: external test (owner launch + vanilla peer) + enhancement cần duyệt source (SGui redesign, Clan depth, Sentinel implement, env modifiers).
- Ledger + scorecard + timeline + recovery + blocker đều cập nhật.
## 2026-12-19 — PROMPT 1 (audit + direct fixes, candidate staged)

- Snapshot verified: branch release/v1.0.0-stabilization @ 3fcd00d, dirty tree intact; 110 main / 21 test java; 0 MC process; primary TNTD 38A6EAE4, TntdBackup 8E494DF3, A4-rc1 442752A9 all unchanged; original world 63 files unchanged; QA profile mods unchanged.
- Defects found by source+bytecode verification: VanillaMenu handler never installed (P0), /lp RAM-only chest (P0), cooldown reset on disconnect (P1), no join heal + combat-logout (P1), /chonnghe dead command + tutorial step 0 skipped + dead tip commands (P1), /hero reset open (P1), /rtp setPosition desync (P1), SGui 1.6.0+1.21 on MC 1.21.11 (P2), NPC reconcile log flood every tick (P2).
- Fixed directly in source; +12 unit tests (new 5 classes); JUnit 135/135, GameTest 12/12, clean build OK; JAR 844,221 B; candidate STAGING/ThieuNienTayDu-1.0.0-prompt1-rc1.jar SHA D71EB277...284B.
- Requirement C (hide vanilla hearts for normal players, admin exempt) implemented as per-player resource pack from loopback host; remote peers need hosted URL (BLK-07).
- Blockers added: BLK-06 User env TNTD_WORLD_BAKE set; BLK-07 remote pack URL; BLK-08 client runtime verify. Not fixed: non-atomic FileWriter config saves, skill mana gap, join message pile-up.

## 2026-12-19 — PROMPT 2 (independent audit + runtime QA)

- Re-verified Prompt 1 artifacts; found P0 regression (VanillaMenu rows=0), P1 ordering race (heart pack after JOIN), P1 fd leak + per-tick NPC scan (stalls), P1 join chat flood. All fixed; 135 JUnit, 14 GameTest.
- Client QA singleplayer copy: welcome-first, 0 stalls. Vanilla client (no TNTD) on dedicated server: pack prompt -> accept -> pack loaded -> hearts hidden.
- Candidate prompt2-rc1 staged; PRE/POST checkpoints; primary/world untouched.


- Candidate prompt2-rc1 staged; PRE/POST checkpoints; primary/world untouched.

## 2026-12-19 — PROMPT 3 (resume + certify interrupted wave; runtime QA chưa chạy)

- Phiên trước (nhãn PROMPT4, 06:52–07:12) bị ngắt giữa wave sửa source, không kịp ghi báo cáo.
  Prompt 3 verify bằng hash: 12 file DIFF + 1 test mới so với PRE PROMPT4_20261219-065239;
  candidate `3DDF6B27…` (build/libs 07:08) khớp source đã lưu.
- Certification: `clean build` chạy lại → SUCCESS; JUnit 139/139 (thêm ManaCostPolicyTest);
  GameTest 14/14; hash JAR tái lập y nguyên → wave được công nhận.
- Wave nội dung: skill mana thật (clamp 10–250, charge-on-accept, skillbook readout); ult bay
  gate theo tướng Phi Thiên (fix mọi-tướng-đều-bay); khử trùng audio ult; AtomicJsonFile cho
  5 config manager; starter quest chain story_arrive/race/travel; QuestManager.init clear trước load.
- artifacts: checkpoint `BACKUPS/PROMPT3_20261219-20261219-115941/PRE`; candidate
  `STAGING/ThieuNienTayDu-1.0.0-prompt3-rc1.jar` (3DDF6B27, 848,270 B); QA profile
  TNTD_P2_QA_20261219 nâng mods lên candidate (prompt2 giữ .bak_prompt2). Report:
  `DOCUMENTATION/PROMPT3_RESUME_VISUAL_QA.md`.
- Chưa xong (Prompt 4): runtime client QA GUI/map/VFX (T-064), BLK-07/09 remain owner.
- Chưa xong (Prompt 4): runtime client QA GUI/map/VFX (T-064), BLK-07/09 remain owner.

## 2026-12-19 — PROMPT 4 (gameplay polish + persistence parity + cumulative report)

- P4-A: RaceManager.cast nay apply effect trước rồi mới charge mana+cooldown (parity
  SkillEngine); race cooldown persist qua RaceStore (`cd`, file cũ tương thích) — hết cảnh
  restart cancel cooldown tộc. Test mới RaceCastCooldownTest; GameTest race đổi semantics.
- P4-B: NpcTradeGui.saveOffers + TradeEditorGui chuyển AtomicJsonFile (2 chỗ FileWriter cuối
  trong player-data path); dọn import thừa HomeWarpManager/PvPManager.
- Audit lệnh (p4_audit_cmds.ps1): 150+ lệnh registered, mọi tham chiếu lệnh trong text
  người chơi hợp lệ; NPC dialog WorldBaker chỉ trỏ /chonnghe (tồn tại).
- `gradlew clean build` SUCCESS: JUnit 141/141 (28 suite), GameTest 14/14.
- Candidate: STAGING/ThieuNienTayDu-1.0.0-prompt4-rc1.jar 683FFA22… (848,915 B). Checkpoint
  BACKUPS/PROMPT4_20261219-121817. QA profile TNTD_P2_QA_20261219 nâng lên candidate.
- Report tổng hợp: DOCUMENTATION/TNTD_CUMULATIVE_PROMPT1_TO_4.md (A–E) +
  EXECUTION_CONTROL/PROMPT4_PROGRESS.md. Việc còn lại: BLK-12 runtime QA, mod manifest §6,
  nghiên cứu onboarding/level-design, BLK-07/09 owner.

## 2026-12-21 — PHIÊN P9 (server polish: jail/mute, lệnh chuẩn, hero GUI, trade 54ô, panel, bảo vệ)

### Yêu cầu chủ dự án
- Bỏ tiền tố `tntd`; `/lp` GUI + lệnh chỉnh từng người; jail/mute; bảo vệ spawn/trade (anti-drop,
  nổ block, phá/đặt); hero GUI + trade 54ô kiểu crafting; GUI quản lý server; rà mod bảo vệ;
  200 tiêu chí; lộ trình rõ ràng.

### Đã làm (bằng chứng)
- **Lệnh tên chuẩn:** `/home /sethome /delhome /homes /rtp /race /sec /tgive`; bỏ `/reload`.
  `essential_commands` QA tắt enable_home/enable_rtp (backup); primary CHƯA.
- **PunishmentManager** (MỚI): JAIL/MUTE thời hạn/vĩnh viễn, JSON, tickEnforce leash+expire;
  hook chat/command; `/jail /unjail /mute /unmute`; `PunishmentManagerTest` 7 JUnit.
- **VanillaHeroGui** (MỚI): 54ô, đổi tướng có phí (sửa lỗi chặn đổi).
- **VanillaCraftTradeGui** (MỚI): `/npctrade` bàn chế nhiều nguyên liệu, ô KẾT QUẢ rõ ràng.
- **AdminPanelGui** (MỚI) `/panel` 5 tab; **PermReflect** (MỚI) LuckPerms read-only;
  `/perm op|deop|info`.
- **Mixin** (MỚI lần đầu dự án): ExplosionBehaviorMixin + ServerPlayerEntityDropMixin +
  tntd.mixins.json + SafeZoneManager.canDrop; verify applied trong gameTest log.

### Kết quả
- `gradlew build` **SUCCESS 44s** — JUnit **196/196** (41 suite), GameTest **24/24**,
  PermissionAudit PASSED 0 SKIP. Candidate P9 (bản giữa các đợt: `84412CE8` → `12798761` → `287F4662` → **cuối `3F2A7A17…33CB9`**), cài QA,
  primary nguyên `38A6EAE4…`. Checkpoint `BACKUPS/P9_CMD_DROP_TNTD_20261221/PRE`.
- Còn mở: runtime client (BLK-12/14); cập nhật 200 tiêu chí; click-test 4 mod overlap;
  sửa enable_home/rtp ở primary nếu promote.

## 2026-12-20 — PHIÊN P8 (command collision proof + fix)

### Chứng minh
- `javap` brigadier 1.3.10 `CommandNode.addChild`: literal trùng tên → **gộp node**,
  `existing.command = new.command`, children gộp đệ quy, `requires()` **không** thay (bản đầu giữ).
- Thí nghiệm sống (`DupProbe3/4`): đăng ký trùng **không ném**; `/trade` theo bản đăng ký sau,
  `/trade <target>` vẫn của nhánh kia.
- Quét 65 JAR QA (`P11_TNTD_COLLISION_SCAN.txt`): `trade` (trade-1.4.2), `home/rtp` (essential,
  require level 2), `lp` (LuckPerms), `reload` (vanilla `ReloadCommand`), `/hero` trùng nội bộ,
  Aura alias đè `stats`/`kynang`.

### Sửa
- `ModCommands`: `/trade`→`/npctrade`; home→`/tntdhome /tntdsethome /tntddelhome /tntdhomes`;
  `/rtp`→`/tntdrtp`; `/reload`→`/tntdreload`; bỏ `/lp`; bỏ `/hero` trùng.
- `HeroCommands`: một node `/hero` (GUI + `<hero>` + `reset` admin-only).
- `AuraCommands`: alias `{"aura","tuvi"}`; `RpgGuis`/`TutorialManager`: help/tip tên mới,
  bỏ lệnh ma `/skillkit`, `/diemdanh`; `CombatTagService`: chặn thêm `tntdhome/tntdsethome/tntdrtp`.
- `CommandCollisionContractTest` (9 JUnit), `CommandTreeGameTests` (GameTest), sửa `PermissionAuditTest`.

### Kết quả
- `gradlew clean build` **SUCCESS 40s** — JUnit **183/183** (39 suite), GameTest **24/24**;
  `PermissionAuditTest` ALL PASSED 0 SKIP. Candidate **P8 `980A2E90…A6534E`** (987,814 B),
  cài QA (P6B `.P6B_438C4F3E.bak`), primary nguyên `38A6EAE4…`.
- Checkpoint `BACKUPS/P8_COMMAND_COLLISION_20261220-2235/PRE` (181 file).
- Còn mở: BLK-12/BLK-14 runtime; `day/night/fly/noon/sun/rain` vẫn trùng essential (gate level 2).

## 2026-12-20 — PHIÊN P6-QA (chứng thực wave GUI + sửa build đỏ + đóng mod manifest)

### Bối cảnh phát hiện khi resume
- Docs dừng 19/12 12:42; thực tế đã có WAVE1→10 (19/12) và P2/P3/P3.1/P4/P5 (20/12).
- Wave **P6 GUI/HUD visual** (source 20/12 10:41→13:09, 17 file + TntdPalette/TntdGlyphs +
  GuiDesignSystemTest) đã build `FCFD9756` và **đã cài vào QA instance**, nhưng **chưa từng chạy
  GameTest, không có candidate, không có báo cáo** → không thể coi là hoàn tất.

### Regression P6-QA-1 (CRITICAL, build ĐỎ từ 19/12)
- `gradlew build` fail `:runGameTest`: test boss `Failed to invoke test method`; console không
  in stack → đọc `build/run/gameTest/logs/debug.log` thấy `test-mock-player lost connection:
  Tên tài khoản không hợp lệ`.
- Chuỗi nhân quả: Wave 11 nối AntiBotEngine vào JOIN → mock player tên chứa `-` (không khớp
  `^[A-Za-z0-9_]{3,16}$`) + IP rỗng (`normalizeIp`="unknown", không phải local) → bị kick.
- Sửa: `AntiBotEngine.TEST_HARNESS_PREFIX` + `isTestHarness()`; ALLOW sớm trong `evaluateJoin`;
  early-return trong `TntdSecurityBridge` JOIN; test mới khoá cả hai chiều.
- Kết quả: **GameTest 19/20(fail 1) → 20/20 pass**; JUnit **174/174**; `clean build` SUCCESS 1m16s.

### Chứng thực & phát hành QA
- `gradlew clean build` BUILD SUCCESSFUL 1m16s; headless `runServer` `Done (1.144s)` 0 ERROR,
  anchors OK, heart-pack endpoint chạy; server headless tự khởi được dừng đúng PID.
- Candidate `STAGING/P6_20261220/ThieuNienTayDu-1.0.0-P6_20261220.jar`
  `EAA527B0BD71A4CAD204F80F471393FB929152B4B03763EEB3A9197B89FAD334` (980,186 B) + MANIFEST_P6.txt.
- Cài QA `TNTD_MapMoi_20261217` (trước: `.P6PREV_FCFD9756.bak`). **Primary vẫn `38A6EAE4…`**,
  world gốc nguyên. Checkpoint `BACKUPS/P6_QA_FIX_20261220-161128/PRE` (174 file).

### P6-QA-2 — HUD GameTest đầu tiên (19:06, nối tiếp trong cùng phiên)
- Tự phát hiện: `ActionBarManager.tick` + `ScoreboardManager.tick` `catch (Throwable ignored)`
  ⇒ HUD dựng hỏng vẫn build xanh. Không có bất kỳ test nào dựng một `Text` HUD thật.
- Sửa: `buildBar` / `buildContent` / `update` package-visible (không đổi hành vi) +
  **`gametest/HudVisualGameTests.java` (MỚI, 3 test)** + đăng ký `fabric.mod.json`.
- SELF-CHECK: `sidebarIsFontSafe…` fail lần đầu (`Unknown internal error: Failed to invoke test
  method`, console không in stack → phải đọc `build/run/gameTest/logs/debug.log`). Nguyên nhân
  là **test**: so `"Cảnh giới: Phàm"` với `"§7Phàm"` trong khi sidebar cố ý strip `§` qua
  `plain()`. Sửa test, giữ production.
- Kết quả: **GameTest 23/23** "All 23 required tests passed"; JUnit **174/174** 0 skipped;
  `clean build` **SUCCESS 26s**. Candidate **P6B `438C4F3E…1E664` (985,319 B)** đã cài QA,
  `EAA527B0` vẫn giữ trong STAGING. Log `TEST_RESULTS/P6_QA_20261220/p6_cleanbuild_2.log`.
- Giới hạn: test chứng minh **chuỗi HUD**, không chứng minh **pixel** → BLK-12 vẫn mở.

### Mod manifest (BLK-13 đóng cho QA)
- `SCRIPTS/build_mod_manifest.ps1` đọc fabric/quilt.mod.json trong JAR → CSV 12 cột cho cả hai
  instance: QA **77 file** (66 bật + 11 disable), primary **80 file** (70 bật + 10 disable).
  (Bản nháp đầu lọc `*.jar` nên bỏ sót file `.disabled` — đã sửa script và hiệu đính số liệu.)
- QA instance: 0 trùng mod_id, 0 thiếu metadata. **4 mod trùng chức năng TNTD**:
  `antilog`, `phongcheckprofiles` (vs AntiBot/Auth), `noobtrade`, `trade` (vs NpcTradeGui);
  `essential_commands` nghi đè `/home` — chưa có bằng chứng runtime.

### Kiểm chứng `§` bằng bytecode — đảo ngược kết luận cũ (21:26)
- JavaDoc `ScoreboardManager.plain()` từng tuyên bố client 1.21.11 "in thô" `§`. Nếu đúng thì
  760 dòng `Text.literal("§…")`/51 file là bug hiển thị toàn dự án.
- `javap` trên JAR Minecraft 1.21.11 (Yarn build 4): `TextVisitFactory.visitFormatted` chứa
  `sipush 167` (U+00A7) + `Formatting.byCode` + `withExclusiveFormatting`; `TextHandler` gọi
  `visitFormatted` **5 lần**, `TextRenderer` 1 lần ⇒ **`§` vẫn parse khi render**.
- Hệ quả: KHÔNG cải tạo 760 dòng đó; JavaDoc viết lại đúng lý do cắt `§` trong sidebar
  (palette là nguồn màu duy nhất). Hex `&#RRGGBB` (vanilla không parse) chỉ còn 2 tham chiếu
  trong test/doc. Bằng chứng: `TEST_RESULTS/P7_SECTION_BYTESCODE_EVIDENCE.txt`.
- Build lại sạch: SUCCESS 37s, JUnit 174/174, GameTest 23/23, JAR **y hệt bit** `438C4F3E…`
  ⇒ JavaDoc không vào bytecode, candidate tái lập hash.
- ⚠ **Giới hạn tool của phiên:** `read_files` trên ảnh trả lỗi
  `Current model does not support image input` ⇒ agent không tự xem được ảnh nào (70 file PNG,
  65 tên riêng, mới nhất 19/12 07:00 đã nằm sẵn). BLK-12 phải do owner xem, hoặc phiên sau
  chạy model có vision.

### Chưa kiểm chứng
- Không có ảnh client cho HUD/sidebar/GUI/boss wave P6 (BLK-12 vẫn mở).
- Contrast/glyph mới kiểm bằng codepoint+WCAG, chưa nhìn thật; 4 mod overlap chưa click thử.
