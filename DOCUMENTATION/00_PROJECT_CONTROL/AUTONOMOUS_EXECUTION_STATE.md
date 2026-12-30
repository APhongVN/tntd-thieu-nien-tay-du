# AUTONOMOUS_EXECUTION_STATE.md — TNTD Master Continuation

_Cập nhật liên tục sau mỗi đơn vị công việc. Đây là nguồn sự thật để resume sau gián đoạn._

## Snapshot hiện tại (2026-12-22 — P10 THIÊN MỆNH BÀI)
- **Current phase:** P10 — hệ thống sáng tạo MỚI: Thiên Mệnh Bài (Destiny Card) — mỗi ngày rút 3 lá, chọn 1, phúc lành trong ngày.
- **Candidate mới nhất:** `STAGING/P10_20261222/ThieuNienTayDu-1.0.0-P10_20261222.jar` = `C66C69CB…AAC1BA` (1,054,937 B), **đã cài QA**.
- **Tests:** JUnit **203/203** (42 suite, +5 `DestinyCardManagerTest`), GameTest **30/30**; `clean build` SUCCESS 25s.
- **Mới:** `systems/DestinyCardManager`, `gui/DestinyCardGui`, lệnh `/destiny`, init+tick applyBuff, help `/destiny`.
- **Primary:** `38A6EAE4…A661` không đụng. **BLK-12/14** (runtime client) vẫn mở.
## Snapshot trước (2026-12-21 — phiên P9 SERVER POLISH)
- **Current phase:** P9 — jail/mute, lệnh tên chuẩn (bỏ tiền tố tntd), hero GUI vanilla, trade
  54ô kiểu crafting, bảng quản trị (/panel), quyền (/perm), bảo vệ anti-drop/anti-explode.
- **Báo cáo:** `DOCUMENTATION/WAVE_P9_SERVER_POLISH.md` (+ `PROTECTION_MODS_AUDIT_P9.md`,
  `ROADMAP_P9_SERVER_POLISH.md`).
- **Candidate mới nhất:** `STAGING/P9_20261221/ThieuNienTayDu-1.0.0-P9_20261221.jar`
  SHA-256 `3F2A7A17C3632B78D627F971F694ADD69DE4D0DFA2F7513F1792520D5ED33CB9` (1,037,996 B).
  **INSTALLED QA** `TNTD_MapMoi_20261217` (P8 `980A2E90` giữ `.P8_*.bak`). Manifest: `MANIFEST_P9.txt`.
- **Tests:** `gradlew build` **BUILD SUCCESSFUL 25s** — JUnit **196/196** (41 suite, +7
  `PunishmentManagerTest`), GameTest **24/24** (dùng dispatcher thật, mixin applied),
  `PermissionAuditTest` ALL PASSED 0 SKIP.
- **Sửa/Thêm P9:** `security/PunishmentManager` (MỚI), `security/PermReflect` (MỚI),
  `gui/VanillaHeroGui` (MỚI), `gui/VanillaCraftTradeGui` (MỚI), `gui/AdminPanelGui` (MỚI),
  `mixin/ExplosionBehaviorMixin` (MỚI), `mixin/ServerPlayerEntityDropMixin` (MỚI),
  `resources/tntd.mixins.json` (MỚI); bỏ tiền tố tntd ở `ModCommands`/`RaceCommands`/
  `TntdSecurityCommands`; bỏ `/reload`; `SafeZoneManager.canDrop`; `ModEvents` init+tickEnforce;
  `TntdSecurityBridge` mute/jail hooks; `TutorialManager`/`RpgGuis`/`VanillaHelpGui` tên chuẩn;
  `fabric.mod.json` (mixins); tests cập nhật.
- **Config QA đã đổi:** `EssentialCommands.properties` enable_home=false, enable_rtp=false
  (backup `.bak_p9_20261221-130859`). Primary CHƯA đụng.
- **Checkpoint:** `BACKUPS/P9_CMD_DROP_TNTD_20261221/PRE` (178 file).
- **Bảo toàn:** primary `38A6EAE4…A661`; world gốc; không tắt mod nào.
- **Next:** runtime client (BLK-12/14); cập nhật 200 tiêu chí; click-test 4 mod overlap.

## Prior snapshot (2026-12-20 — phiên P8 COMMAND COLLISION FIX)
- **Current phase:** P8 — sửa xung đột tên lệnh TNTD ↔ mod khác/vanilla (BLK-14 phần tĩnh).
- **Báo cáo wave:** `DOCUMENTATION/WAVE_P8_COMMAND_COLLISION.md`.
- **Candidate mới nhất:** `STAGING/P8_20261220/ThieuNienTayDu-1.0.0-P8_20261220.jar`
  SHA-256 `980A2E903CA34EEEC95A289E12EECC3D6B50B01CE750D1B1734875DBF4A6534E` (987,814 B).
  **INSTALLED vào QA instance** `TNTD_MapMoi_20261217` (P6B `438C4F3E` giữ `.P6B_438C4F3E.bak`).
  Manifest: `STAGING/P8_20261220/MANIFEST_P8.txt`.
- **Tests:** `gradlew clean build` **BUILD SUCCESSFUL 40s** — JUnit **183/183** (39 suite,
  0 skip; +9 = `CommandCollisionContractTest`), **GameTest 33/33** (+1 = `CommandTreeGameTests`
  dựng dispatcher thật). `PermissionAuditTest` (verify/) chạy tay: **ALL PASSED, 0 SKIP**
  (trước đây luôn SKIP vì đường dẫn chết). Log: `TEST_RESULTS/P8_CLEAN_BUILD.log`.
- **Sửa source phiên này (P8):** `commands/ModCommands.java` (`/trade`→`/npctrade`;
  `/home /sethome /delhome /homes`→`/tntdhome /tntdsethome /tntddelhome /tntdhomes`;
  `/rtp`→`/tntdrtp`; `/reload`→`/tntdreload`; bỏ `/lp`; bỏ `/hero` trùng),
  `commands/HeroCommands.java` (một node `/hero` + nhánh `reset` admin-only),
  `aura/AuraCommands.java` (bỏ alias `stats`/`kynang` đang âm thầm đè `ModCommands`/`RpgCommands`),
  `gui/RpgGuis.java` + `config/TutorialManager.java` (help/tip tên mới; bỏ lệnh ma `/skillkit`,
  `/diemdanh`), `security/CombatTagService.java` (chặn thêm `tntdhome/tntdsethome/tntdrtp`),
  `gametest/CommandTreeGameTests.java` (MỚI), `test/.../CommandCollisionContractTest.java`
  (MỚI, 9 test), `verify/PermissionAuditTest.java` (tên mới + sửa đường dẫn chết),
  `fabric.mod.json` (đăng ký gametest mới).
- **Checkpoint trước sửa:** `BACKUPS/P8_COMMAND_COLLISION_20261220-2235/PRE` (181 file).
- **Bảo toàn:** primary `1.21.11(1)` vẫn `38A6EAE4…A661`; world gốc không đụng;
  `TNTD_WORLD_BAKE` rỗng cả 3 scope; không tắt mod nào.
- **Next exact action:** BLK-12/BLK-14 runtime — launch QA client kiểm `/npctrade`,
  `/tntdhome`, `/hero`, và xem `/home` của essential vs TNTD ai thắng trên server thật.

## Prior snapshot (2026-12-20 — phiên P6 QA FIX + HUD VISUAL TEST)
- **Current phase:** P6 GUI/HUD visual wave — certify + sửa regression + HUD GameTest đầu tiên
  trong dự án assert đúng thứ người chơi nhìn thấy.
- **Báo cáo wave:** `DOCUMENTATION/WAVE_P6_GUI_VISUAL_AND_GAMETEST_FIX.md` (mục 1–8).
- **Candidate mới nhất:** `STAGING/P6_20261220/ThieuNienTayDu-1.0.0-P6B_20261220.jar`
  SHA-256 `438C4F3E1D77F96974A29AE3638EF6440B81A2E074CDE0D760F52EB38591E664` (985,319 B).
  **INSTALLED vào QA instance** `TNTD_MapMoi_20261217` (bản P6 `EAA527B0` vẫn giữ trong STAGING,
  bản cũ `.P6PREV_FCFD9756.bak`). Manifest: `STAGING/P6_20261220/MANIFEST_P6B.txt`.
- **Tests (phiên này):** `clean build` SUCCESS 26s; JUnit **174/174** (38 suite, 0 skip);
  **GameTest 23/23** ("All 23 required tests passed") — tăng từ 20 nhờ 3 HUD test mới;
  headless `runServer` `Done (1.125s)`, 0 ERROR/FATAL/Exception.
  Log: `TEST_RESULTS/P6_QA_20261220/p6_cleanbuild_2.log` (+ `p6_clean_build.log`, `p6_boot.log`).
- **Sửa source phiên này:** `security/AntiBotEngine.java` (+TEST_HARNESS_PREFIX/isTestHarness,
  bypass trong evaluateJoin), `security/TntdSecurityBridge.java` (JOIN early-return),
  `test/.../Wave11SecurityAndAuraTest.java` (test mới). Lý do: anti-bot Wave 11 kick mock
  player của GameTest ⇒ `:runGameTest` ĐỎ từ 19/12 (test boss fail INVALID_NAME).
- **Sửa HUD phiên này (P6-QA-2):** tách `ActionBarManager.buildBar` + `ScoreboardManager.buildContent`
  /`update` thành package-visible để test trực tiếp (tick() nuốt mọi Throwable ⇒ HUD hỏng vẫn
  "đạt build"); thêm `gametest/HudVisualGameTests.java` (3 GameTest) + đăng ký trong
  `fabric.mod.json`. **Tự phát hiện test của mình sai và sửa test, KHÔNG bẻ production**:
  `getRankName()` trả `"§7Phàm"` (mã § hợp lệ cho chat) trong khi sidebar cố ý strip qua
  `plain()` ⇒ so sánh phải cùng hệ quy chiếu.
- **KIỂM CHỨNG `§` BẰNG BYTECODE (đảo ngược kết luận cũ của chính phiên này):** lo ngại 760
  dòng `Text.literal("§…")`/51 file là bug hiển thị hàng loạt. `javap` trên JAR Minecraft
  1.21.11: `TextVisitFactory.visitFormatted` chứa `sipush 167` (U+00A7) + `Formatting.byCode`,
  và `TextHandler` (lớp split text→glyph của client) gọi nó **5 lần** ⇒ `§` **VẪN được parse
  khi render**, không phải "in ra thô". JavaDoc `plain()` đã viết lại đúng bản chất (cắt `§`
  để palette là nguồn màu duy nhất). Không cải tạo 760 dòng đó. Hex BungeeCord `&#RRGGBB`
  (thứ vanilla không parse) chỉ còn 2 tham chiếu, đều trong test/doc.
  Bằng chứng: `TEST_RESULTS/P7_SECTION_BYTESCODE_EVIDENCE.txt`.
  Bonus: build lại sau sửa JavaDoc cho JAR **y hệt bit** `438C4F3E…` ⇒ build tái lập được.
- **⚠ GIỚI HẠN CÔNG CỤ của agent:** model phiên này **không đọc được ảnh** (`read_files` trả
  `Current model does not support image input`). Ảnh 19/12 đã có trên đĩa cũng không tự xem
  được. → BLK-12 bắt buộc owner tự xem, hoặc phiên sau dùng model có vision.
- **BLK-13 ĐÓNG (cả QA + primary):** `SCRIPTS/build_mod_manifest.ps1` (đã sửa bug bỏ sót
  `*.jar.disabled`) → `QA_MODMANIFEST_MAPMOI_20261220.csv` (**77 file** = 66 bật + 11 disable)
  và `PRIMARY_MODMANIFEST_20261220.csv` (**80 file** = 70 bật + 10 disable, khớp ghi nhận lịch sử).
  12 cột audit; 0 trùng mod_id, 0 thiếu metadata, 0 REVIEW.
  Phát hiện: 4 mod trùng chức năng TNTD (`antilog`, `phongcheckprofiles`, `noobtrade`, `trade`),
  `essential_commands` nghi đè `/home` — **chưa chứng minh bằng runtime**.
- **Checkpoint:** `BACKUPS/P6_QA_FIX_20261220-161128/PRE` (174 file source + SHA-256 manifest).
- **Bảo toàn:** primary `1.21.11(1)` TNTD jar vẫn `38A6EAE4…A661`; world gốc không đụng;
  `TNTD_WORLD_BAKE` rỗng cả 3 scope; process server headless tự khởi đã dừng sạch
  (gradle daemon + tiến trình người dùng không chạm).
- **Next exact action:** BLK-12 — launch QA client `TNTD_MapMoi_20261217` → world
  `TNTD_WORLD_V2_STAGING`, chụp `TEST_RESULTS/P6_QA_20261220/` theo checklist §7 trong báo cáo
  wave P6 (HUD máu/absorption/dimension, sidebar bậc, 4 GUI, BossBar 128-block).

## Prior phase snapshot (kept for history)
- **Prior phase:** PROMPT 4 (2026-12-19) — gameplay polish + persistence parity + tổng hợp P1–P4.
- **Current phase:** PROMPT 4 (2026-12-19) — gameplay polish + persistence parity + tổng hợp P1–P4.
- **Báo cáo tổng hợp:** `DOCUMENTATION/TNTD_CUMULATIVE_PROMPT1_TO_4.md` (A–E). Đọc kèm
  `EXECUTION_CONTROL/PROMPT4_PROGRESS.md` (diễn biến theo nhóm).
- **Staged candidate (NOT installed):** `STAGING/ThieuNienTayDu-1.0.0-prompt4-rc1.jar`
  SHA-256 `683FFA22499FBE167B5C4AB44DA31E78C16C85E63D8EF1497D7146C527E99905` (848,915 B).
- **Tests (Prompt 4):** `gradlew clean build` SUCCESS; JUnit 141/141 (28 suite, +RaceCastCooldownTest);
  GameTest 14/14 (RaceOtherGameTests đổi semantics: race cooldown PHẢI sống qua disconnect).
- **Thay đổi P4:** RaceManager cast charge-on-accept + cooldown persist (RaceStore `cd`);
  NpcTradeGui/TradeEditorGui → AtomicJsonFile; dọn import HomeWarp/PvP.
- **Checkpoint:** `BACKUPS/PROMPT4_20261219-121817/MANIFEST_SRC_SHA256.txt` (144 file).
- **QA profile:** TNTD_P2_QA_20261219 mods = 683FFA22 (prompt4-rc1).
- **Next exact action:** BLK-12 runtime QA client với prompt4-rc1 (launch
  `prismlauncher.exe --launch TNTD_P2_QA_20261219 --world TNTD_P2_QA_WORLD`), checklist trong
  TNTD_CUMULATIVE_PROMPT1_TO_4.md §E.1; sau đó mod manifest §6.

## Prior phase snapshot (kept for history)
- **Prior phase:** PROMPT 3 (2026-12-19) — resume + certify interrupted wave; runtime QA chưa chạy.
- **Report:** `DOCUMENTATION/PROMPT3_RESUME_VISUAL_QA.md` (A–J). Đọc trước: NEXT_ACTION.md mục PROMPT 3.
- **Staged candidate (NOT installed):** `STAGING/ThieuNienTayDu-1.0.0-prompt3-rc1.jar`
  SHA-256 `3DDF6B276C723ABC6CB09EBED1445EFB5B539C83CAC51E0E0E6906BD5AEC094E` (848,270 B).
  == build/libs == STAGING/…visual-quality-a4-rc2.jar (nhãn cũ, cùng hash).
- **Tests (Prompt 3):** `gradlew clean build` SUCCESS 2m22s; JUnit 139/139 (27 suite, +ManaCostPolicyTest);
  GameTest 14/14. Hash JAR tái lập từ source đã lưu → wave nguồn của phiên ngắt được công nhận.
- **Wave nội dung (từ phiên ngắt PROMPT4 06:52–07:12):** skill mana thật; ult bay gate Phi Thiên;
  khử trùng audio; AtomicJsonFile 5 manager; starter quest chain; Quest/Tutorial init clear.
- **Checkpoint Prompt 3:** `BACKUPS/PROMPT3_20261219-20261219-115941/PRE` (144-file manifest + jar).
- **QA profile:** `TNTD_P2_QA_20261219` mods đã nâng lên prompt3-rc1 (prompt2 = .bak_prompt2);
  world `TNTD_P2_QA_WORLD` còn nguyên state NewPlayerP2 (story_arrive done, mana 25/300).
- **Env an toàn:** TNTD_WORLD_BAKE không có ở Process/User/Machine; không có world_bake_trigger.txt
  trong QA profile. Primary/world gốc/JAR primary không đụng.
- **Next exact action (T-064):** chạy runtime QA client trên profile TNTD_P2_QA_20261219 + world
  TNTD_P2_QA_WORLD theo checklist §5/§7/§8 trong PROMPT3_RESUME_VISUAL_QA.md; nếu GUI lỗi thì sửa
  source, rebuild, stage rc2.

## Prior phase snapshot (kept for history)
- **Prior phase:** PROMPT 2 (2026-12-19) — independent audit + fixes + real client + vanilla-client QA; candidate staged, NOT installed.
- **Report:** `DOCUMENTATION/PROMPT2_AUDIT_FIX_QA_REPORT.md` (A–K).
- **Staged candidate (NOT installed):** `STAGING/ThieuNienTayDu-1.0.0-prompt2-rc1.jar`
  SHA-256 `3D311C5C74EAFE3B1E239B27EDF0CDE5449034029A792CB4B34A0779FB8FF214` (847,247 B).
- **Tests (this session):** JUnit 135/135, GameTest 14/14, clean build OK.
- **Runtime QA:** singleplayer copy (onboarding chat order, 0 stalls) + **vanilla client (no TNTD jar)** on dedicated
  server (pack prompt -> accept -> reload list -> hearts 0). Screenshots `TEST_RESULTS/P2_QA_20261219/`.
- **QA profiles (copies):** `TNTD_P2_QA_20261219`, `TNTD_P2_VANILLA_QA_20261219`; worlds `TNTD_P2_QA_WORLD`, `run/world_p2_srv`.
- **Primary untouched:** TNTD `38A6EAE4…`, TntdBackup `8E494DF3…`; original world 63 files; prior STAGING jars intact.
- **Checkpoints:** PRE `BACKUPS/PROMPT2_20261219-022402/PRE`, POST `BACKUPS/PROMPT2_20261219-040241/POST`.
- **Next exact action:** owner clears User env `TNTD_WORLD_BAKE`; review/install prompt2-rc1; manual pack accept.

## Prior phase snapshot (kept for history)
- **Prior phase:** PROMPT 1 (2026-12-19) — audit + direct source fixes; candidate staged, NOT installed.
- **Report:** `DOCUMENTATION/PROMPT1_AUDIT_AND_FIX_REPORT.md` (A–K).
- **Source workspace:** `PROJECTS/ThieuNienTayDu` (branch `release/v1.0.0-stabilization` @ `3fcd00d`, dirty tree
  intact; 115 main `.java`, 26 test `.java`).
- **Latest test (this session):** JUnit 135/135, GameTest 12/12, `clean build` SUCCESSFUL; JAR 844,221 B.
- **Staged candidate (NOT installed):** `STAGING/ThieuNienTayDu-1.0.0-prompt1-rc1.jar`
  SHA-256 `D71EB277EBC8B57C832DE03660D795C2F1923C83C62504FA6A051B7E9BCA284B` (== `build/libs`).
- **PRE checkpoint:** `BACKUPS/PROMPT1_20261219-003849/PRE/` (manifests; nothing overwritten).
- **Primary instance:** unchanged — TNTD `38A6EAE4…A661`, TntdBackup `8E494DF3…DCE39`, original world 63 files,
  QA profile mods unchanged.
- **Current blockers:** see OPEN_BLOCKER_REGISTER.md (BLK-01/02 external; new BLK-06 env var, BLK-07 remote pack URL,
  BLK-08 client runtime verify of Prompt-1 fixes).
- **Next exact action:** owner clears User env `TNTD_WORLD_BAKE`; then one vanilla-client session to verify
  menu clicks + hidden hearts + ActionBar + relog cooldown (see NEXT_ACTION.md top section).

## Prior phase snapshot (kept for history)
- **Prior phase:** P13 STAGE 1 + STAGE 2 COMPLETE (phần độc lập). Unified P13 JAR đã cài vào primary instance.
- **Unified JAR installed:** `mods/ThieuNienTayDu-1.0.0.jar` SHA `38A6EAE4…A661` (unified-rc1) + `mods/TntdBackup-1.0.0.jar` SHA `8E494DF3…DCE39` (P2). 70 jar + 10 disabled, 0 dup mod ID.
- **Final report:** DOCUMENTATION/TNTD_P13_STAGE_1_2_FINAL_REPORT.md (PART A-H). Quality 86/100 (<90 vì runtime/vanilla-peer/visual chưa verify).
- **Remaining gates (external/owner):** host runtime (launch GUI), backup runtime mod-load, map visual, NPC runtime, vanilla peer join, Radmin LAN port.
- **Stage 1 candidate:** `RELEASES/ThieuNienTayDu-1.0.0-P13-stage1.jar` SHA `38A6EAE4653030F82E4D3EB1B812A65CC1C16776EFAF739251DF60B06256A661` (797,597B). JUnit 67/67, GameTest 9 sạch, build SUCCESSFUL 27s.
- **Stage 2 handover:** STAGE_2_HANDOVER.md + STAGE_2_BLOCKER_REGISTER.md + STAGE_2_SOURCE_MANIFEST.csv.
- **Previous (P13 NPC):** candidate CF75489C…D450; world TNTD_RADMIN_WORLD 14 NPC (9 stableKey, 0 dup).
- **P13 artifact:** `RELEASES/ThieuNienTayDu-1.0.0-P13-npc-hardening.jar` SHA `CF75489C51D2A96BC21CF45B42435A940C7612818A69CDD2A73C5BA57878D450` (776,494B). JUnit 67/67, GameTest 9/9.
- **World TNTD_RADMIN_WORLD:** 14 NPC, 9 có stableKey (4 expansion + 5 backfilled P13), 5 legacy no-template giữ nguyên, 0 dup.
- **Source workspace:** `PROJECTS/ThieuNienTayDu` (git HEAD 3fcd00d, copy từ gốc; gốc không sửa).
- **Previous phase:** Phase 1 COMPLETE + audits COMPLETE.
- **Current task:** Chờ owner — runtime verify P13 + BLK-04 (SGui) + BLK-02 (vanilla peer).
- **Completed phases:** Phase 1 (backup/workspace/instance/world/vanilla/radmin/NPC-dedup); Phase 3-6 audits (permission, economy, race, rank, clan, sentinel design, help design, datapack DPD-1 built).
- **Active task:** (không còn task độc lập — xem NEXT_ACTION.md)
- **Latest successful test:** TntdBackup 11/11 JUnit PASS (build_audit2.log, XML tests=11 failures=0).
- **Latest failed test:** (prefix) compileTestJava lỗi kiểu — đã fix, sau đó PASS.
- **Current Minecraft instance:** `1.21.11(1)` (primary host).
- **Minecraft process state:** 0 MC process (an toàn để làm việc).
- **World currently active:** TNTD_RADMIN_WORLD (tồn tại, 61+1 files, đã dedup NPC, chưa mở runtime).
- **Latest backup:** BACKUPS/MODS_20261217-013249 (mods+TNTD jar); BACKUPS/WORLDS/TNTD_RADMIN_WORLD_initial_* (world).
- **Git state:** n/a cho workspace này (source TNTD ở repo riêng, HEAD 3fcd00d, không commit).
- **Current blockers:** (xem OPEN_BLOCKER_REGISTER.md)
- **Next exact action:** (xem NEXT_ACTION.md)

## Installed artifacts (verify được)
- tntd-backup P2: `mods/TntdBackup-1.0.0.jar` SHA `8E494DF3A0EB52A6804786540FE171580B4A28612ECE1939410E68B553FDCE39` (19,324B).
- TNTD intermediate: `mods/ThieuNienTayDu-1.0.0.jar` SHA `CC9427E4…488E1` (681,939B) — KHÔNG phải P12.
- P12 artifact (chưa cài vào instance này): `27D629E4…CADCAD9` (767,408B) ở TNTD_Validation + P11_ARTIFACTS.
- Workspace: `TNTD_WORKSPACE/` 13 thư mục + EXECUTION_CONTROL.

## Trạng thái task (tóm tắt — chi tiết ở MASTER_TASK_LEDGER.csv)
- Phase 1 tasks: COMPLETE (backup code+test, workspace migrate, instance install, world prep, vanilla audit, radmin audit, NPC dedup).
- Phase 2 (world build/toolkit): PLANNED — world có sẵn structure từ bake, cần command toolkit + runtime verify.
- Phase 3 (vanilla/Radmin/permission/auth): audit xong source-level; runtime cần owner.
- Phase 4-6 (race/rank/team/prison/anticheat/trade/help): PLANNED — cần source TNTD, chưa bắt đầu code.