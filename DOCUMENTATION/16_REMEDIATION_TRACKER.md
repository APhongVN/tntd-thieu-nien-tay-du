# 16. REMEDIATION TRACKER — TIẾN ĐỘ KHẮC PHỤC TNTD (A_PhongVN)

> [!CAUTION]
> **V2 RESET — 2026-12-26 00:36 UTC+7 (sau phiên chủ test trong game 22:36–22:57 ngày 2026-12-25):**
> - **ĐIỂM SẢN PHẨM THẬT HIỆN TẠI: `1 / 100` — REJECTED (KHÔNG ĐẠT)**, KHÔNG phải `72.0/100`.
> - Con số `72.0/100` ở §10 bên dưới (và mọi điểm tăng Chặng 1–7) **chỉ đo backend Java/unit test/smoke boot rỗng**, chưa từng test client 1.21.11 thật → **BỊ HỦY BỎ LÀM ĐIỂM SẢN PHẨM**.
> - Chủ dự án tự nhập game staging `127.0.0.1:25578` và chấm **`1/100`** trên 8 lỗi sống còn `T1–T8`: chữ Việt vỡ small-caps (`TextStyle.java:32`), mọi NPC bấm vào **CRASH `Index 5 out of bounds for length 5`** (`NpcGui.java:47`) + 13 con Alex slim không tên (`NpcService.java:138,154,424`), quá nhiều lệnh rối + `tellraw`, map cũ + datapack `mcs` vỡ, thiếu plugin chuẩn (`TAB.jar`, `EconomyShopGUI`, `Auction House`, `SuperEnchants`, `FancyNpcs`, `PacketEvents`), GUI 27 ô chật, Craft chưa tách 3 tầng / Drill-Down, 40 kỹ năng chỉ có 22 hạt `DUST` (`VfxService.java:143-160`), `server.properties` để trống `resource-pack=` nên **Resource Pack & model 3D hoàn toàn vắng mặt**.
> - Bộ hồ sơ đại tu V2 bắt buộc đọc: [`19_MASTER_OVERHAUL_SPEC_V2.md`](file:///C:/Users/ASUS/Desktop/TNTD_WORKSPACE/DOCUMENTATION/19_MASTER_OVERHAUL_SPEC_V2.md) · [`20_PLUGIN_GUI_MAP_VFX_REFERENCE_PACK.md`](file:///C:/Users/ASUS/Desktop/TNTD_WORKSPACE/DOCUMENTATION/20_PLUGIN_GUI_MAP_VFX_REFERENCE_PACK.md) · [`21_HERO_40_SKILLS_COMBO_AND_VFX_SPEC.md`](file:///C:/Users/ASUS/Desktop/TNTD_WORKSPACE/DOCUMENTATION/21_HERO_40_SKILLS_COMBO_AND_VFX_SPEC.md) · [`22_ISLANDS_CRAFTING_ECONOMY_CATALOG.md`](file:///C:/Users/ASUS/Desktop/TNTD_WORKSPACE/DOCUMENTATION/22_ISLANDS_CRAFTING_ECONOMY_CATALOG.md) · [`23_OVERHAUL_V2_EXECUTION_ROADMAP.md`](file:///C:/Users/ASUS/Desktop/TNTD_WORKSPACE/DOCUMENTATION/23_OVERHAUL_V2_EXECUTION_ROADMAP.md).
> - **Quy tắc chấm điểm mới:** Không cộng điểm vì biên dịch xanh hay `Done` trong log; bắt buộc ảnh/clip client MC 1.21.11 thật cho mọi hạng mục `T1–T8`.

> Baseline kiểm định bất biến (KHÔNG sửa): `DOCUMENTATION\15_COMPREHENSIVE_AUDIT_READONLY\` — **34.5/100** (NO-GO), tiềm năng **86.0/100**. *(Toàn bộ §1–§10 bên dưới giữ làm nhật ký lịch sử Chặng 1–7.)*
> Quy tắc: chỉ cập nhật DONE khi có bằng chứng test/log thật. Repo Git: `C:\Users\ASUS\Desktop\TNTD_WORKSPACE\PROJECTS\.git` (nhánh `main` + nhánh từng task `sprint-p0/S<n>-*`).
> Branch baseline: `b80636a baseline: pre-sprint-p0 (ISSUE-001..020 audit 34.5/100)`.
> Cập nhật: 2026-12-25 ~13:25 UTC+7 (thực hiện theo PROMPT 2 — chỉ task an toàn, cô lập, không deploy production, không đọc SECRETS).

## 1. Bảng 12 hạng mục & trạng thái (không tăng điểm nếu chưa xác minh runtime/staging thật)

| # | Hạng mục (trọng số) | Điểm audit gốc | Tiềm năng cũ | Trạng thái sau Sprint P0 | Bằng chứng chính |
|---:|---|---:|---:|---|---|
| 1 | Kiến trúc & thiết kế (10) | 4.5 | 8.5 | CẢI THIỆN MỘT PHẦN | Git repo `PROJECTS/.git` + nhánh từng task; chưa monorepo/ArchUnit |
| 2 | Chất lượng Java code (10) | 3.5 | 8.5 | CẢI THIỆN | Đã vá ISSUE-001..010 (trừ 009 staging), 015, 016, 017, 019, 020 logic; còn 011..014, 018 |
| 3 | Plugin & tích hợp (10) | 4.0 | 8.5 | MỘT PHẦN | `DOCUMENTATION\PLUGIN_LOCKFILE.csv` 32 JAR SHA-256; chưa thay plugin |
| 4 | Bảo mật (12) | 3.0 | 10.0 | MỘT PHẦN | Lockdown PreLogin + ConfirmGui permission + softdepend; chờ D1 (owner/2FA/rcon) |
| 5 | Hiệu năng & ổn định (10) | 3.5 | 8.5 | CẢI THIỆN | Database single-writer; PhongOps backup async; chưa benchmark spark; C: 18.02 GB |
| 6 | Gameplay / RPG (10) | 3.5 | 8.5 | CẢI THIỆN | XP carry, WeaponMode 9 slot, HeroItems slot 0..3, Quest claim lock (unit PASS) |
| 7 | World & map (10) | 2.0 | 8.5 | MỘT PHẦN | Node Interaction + Transformation; chờ D4 (schematic P25/Legacy) |
| 8 | UI/UX & thẩm mỹ (8) | 2.5 | 7.0 | CẢI THIỆN | ResourcePack format 75/tntd namespace; bỏ 60 `§l`/`&l`; stripAccents đ |
| 9 | Kinh tế & progression (5) | 1.5 | 4.5 | CẢI THIỆN | TradeEscrowLogic, rollback idempotent, MarketProtectLogic (unit PASS) |
| 10 | AI & tự động hóa (5) | 2.0 | 4.5 | CẢI THIỆN | AiSafetyLogic (schema/budget/child-safe/redact/diff), GeminiProvider askAsync |
| 11 | QA & kiểm thử (5) | 2.0 | 4.5 | CẢI THIỆN | +14 test class mới PASS; `EXPLOIT_CHECKLIST.md` 20 mục; chưa chạy staging/bot |
| 12 | Documentation & vận hành (5) | 2.5 | 4.5 | CẢI THIỆN | INDEX_CURRENT_TRUTH, 5 Runbooks, MODERATION, CRISIS_COMMS, REBUILD, UPGRADE, TEMPLATE, DECISIONS |
| **TỔNG** | | **34.5** | **86.0** | **CHƯA CHẤM LẠI** | Chỉ chấm lại khi chạy staging/bot/screenshot/benchmark thật — không chấm khống |

## 2. Nhật ký task đã hoàn tất (có test PASS thật)

| ID | Nhánh Git | Commit | ISSUE / IDEA | File sửa chính | Lệnh test đã chạy | Kết quả |
|---|---|---|---|---|---|---|
| S1 | `sprint-p0/S1-database-thread-safety` | `943ee3b` | ISSUE-010; IDEA-0281..0285, 0320 | `PhongCore/core/.../Database.java`, `build.gradle`, `DatabaseConcurrencyTest.java` | `gradle --offline :core:test --tests "*DatabaseConcurrencyTest*"` | PASS 5/5 |
| S2 | `sprint-p0/S2-trade-escrow` | `56c6099` | ISSUE-001; IDEA-0681, 0686, 0720 | `TradeEscrowLogic.java`, `TradeService.java`, `EconomyStore.java`, `TradeEscrowTest.java` | `gradle --offline test --tests "*TradeEscrowTest*"` | PASS 6/6 |
| S3 | `sprint-p0/S3-rollback-idempotent` | `3f7cb3c` | ISSUE-003; IDEA-0682 | `Database.java` (+ledgerReasonExistsSync), `PhongEconomyPlugin.java`, `RollbackIdempotentTest.java` | `:core:test --tests "*RollbackIdempotentTest*"` | PASS 2/2 |
| S4 | `sprint-p0/S4-rpg-xp-carry` | `8ffba42` | ISSUE-004; IDEA-0041, 0050 | `XpCarryLogic.java`, `RpgService.java`, `XpEventHook.java`, `XpCarryLogicTest.java` | `gradle --offline test --tests "*XpCarryLogicTest*"` | PASS 6/6 |
| S5 | `sprint-p0/S5-heroitems-rpggui` | `0835b08` | ISSUE-005, 020; IDEA-0043, 0044 | `HeroItemsLogic.java`, `HeroItems.java`, `RpgGui.java`, `HeroItemsLogicTest.java` | `gradle --offline test` (PhongRpg) | PASS 5/5 |
| S6 | `sprint-p0/S6-weaponmode-hotbar` | `e9398d2` | ISSUE-002; IDEA-0186 | `WeaponModeService.java`, `WeaponModeLogicTest.java` | `gradle --offline test` (PhongSkills) | PASS 6/6 |
| S7 | `sprint-p0/S7-quest-claim-lock` | `c35a065` | ISSUE-006; IDEA-0561 | `QuestClaimLogic.java`, `QuestService.java`, `QuestClaimLogicTest.java` | `gradle --offline test` (PhongWorld) | PASS 5/5 |
| S8 | `sprint-p0/S8-resource-node-interaction` | `e0625ce` | ISSUE-007; IDEA-0322, 0045 | `NodeHitboxLogic.java`, `RealmWorldService.java`, `NodeHitboxLogicTest.java` | `gradle --offline test` (PhongWorld) | PASS 2/2 |
| S9 | `sprint-p0/S9-phongops-backup` | `3cd0da4` | ISSUE-008; IDEA-0201, 0202, 0204 | `BackupLogic.java`, `PhongOpsPlugin.java`, `BackupLogicTest.java` | `gradle --offline test` (PhongOps) | PASS 4/4 |
| S10 | `sprint-p0/S10-phongbot-softdepend-confirmgui` | `8470fcb` | ISSUE-015; IDEA-0046, 0135, 0064 | `plugin.yml`, `PhongBotPlugin.java`, `ConfirmGui.java`, `build.gradle`, `BotSecurityLogicTest.java` | `gradle --offline test` (PhongBot) | PASS 4/4 + 5/5 cũ |
| S11 | `sprint-p0/S11-resourcepack-market-textstyle` | `511c445` | ISSUE-019; IDEA-0761..0763, 0783 | `ResourcePackLogic.java`, `ResourcePackService.java`, `ResourcePackLogicTest.java` | `gradle --offline test` (PhongOps) | PASS 4/4 |
| S12 | `sprint-p0/S12-textstyle-bold` | `89eb53c` | ISSUE-020, 016; IDEA-0721, 0683, 0684 | `TextStyle.java`, `TextStyleS12Test.java`, `MarketProtectLogic.java`, `MarketService.java`, `MarketProtectLogicTest.java` + gỡ `§l/&l` 27 file | `:core-api:test` + toàn bộ 8 module | PASS 2/2 + 3/3 + 8/8 module PASS |
| S13 | `sprint-p0/S13-phongbot-ai-safety` | `fd9f066` | ISSUE-015; IDEA-0064, 0841..0844 | `AiSafetyLogic.java`, `AiSafetyLogicTest.java`, `GeminiProvider.java` | `gradle --offline test` (PhongBot) | PASS 6/6 |
| S14 | `sprint-p0/S14-phongcraft-plugincraft` | `d19a9f2` | ISSUE-017; IDEA-0057 | `CraftLogic.java`, `CraftService.java`, `MaterialService.java`, `CraftLogicTest.java` | `gradle --offline test` (PhongCraft) | PASS 2/2 |
| S15 | `sprint-p0/S15-phongguard-lockdown-bom` | `c4b34cb` | ISSUE-009; IDEA-0161, 0162, 0047 | `SERVER_PAPER\src\main\java\vn\tntd\guard\{GuardLockdownLogic,GuardListener,PhongGuard}.java`, `SERVER_PAPER\build\guard_res\plugin.yml` (bỏ BOM, api 1.21), `SCRIPTS\RunGuardTests.java`, `PhongGuardTests/` | `javac jdk-25` exit 0; `java vn.tntd.guard.RunGuardTests` | PASS 2/2 (biên dịch PASS) |
| S16 | `sprint-p0/S16-reaudit-fixes` | `7299c1c` | ISSUE-017, ISSUE-001 (re-audit) | `PhongCraft/.../CraftItems.java` (bỏ KEY_UUID khỏi makeMaterial); `PhongEconomy/.../TradeService.java` (luôn debit cả 2 bên kể cả money=0); `TradeEscrowTest.java` (+1 test) | `gradle --offline test --rerun-tasks` PhongEconomy + PhongCraft | PASS 6/6 + 2/2 (tổng 123 test Gradle 0 FAIL) |

> **Re-audit 2026-12-25 ~13:35:** xem `DOCUMENTATION\17_REAUDIT_PROGRESS_REPORT.md` — điểm mới **47.5/100** (+13.0, vẫn NO-GO); tổng 26 suite / 123 test Gradle + 2 runner PASS, 0 FAIL; phát hiện & vá 2 lỗi trong lúc soi (F1, F2) và ghi trung thực 10 tồn đọng O1–O10 (ISSUE-005 stale meta, PhongBot async chưa nối, DiscordBridge, ISSUE-014/018, 9 GUI, NIL_UUID, api-version 1.16, catch ignored, S15 chạm source SERVER_PAPER).

**Tổng test tự động đã chạy PASS trong sprint này:** 5+6+2+6+5+6+5+2+4+4+5(PhongBot cũ)+4+2+3+6+2+2 = **69 test** mới/cũ PASS, 0 FAIL.

## 3. Công cụ & tài liệu đã tạo (ngoài repo PROJECTS)
- `SCRIPTS\p27_preflight.py` — kiểm tra process/port/ổ đĩa/phong.db (chỉ metadata). Lần chạy 12:25: C: 18.02 GB, E: 18.85 GB, port 25565/25577/8123 = False, `phong.db` 40 KB, BACKUPS 21 bản, Git True, Audit intact True.
- `SCRIPTS\p27_plugin_lockfile.py` → `DOCUMENTATION\PLUGIN_LOCKFILE.csv` (32 JAR SHA-256).
- `SCRIPTS\p27_strip_bold.py`, `SCRIPTS\RunGuardTests.java`, `SCRIPTS\p27_guard_build\`.
- `DOCUMENTATION\08_OPERATIONS\`: `INDEX_CURRENT_TRUTH.md`, `EMERGENCY_RUNBOOKS.md`, `MODERATION_GUIDE.md`, `CRISIS_COMMS.md`, `DISASTER_REBUILD_FROM_ZERO.md`, `MC_UPGRADE_PLAYBOOK.md`, `CLINE_TASK_TEMPLATE.md`.
- `DOCUMENTATION\10_QA_AND_TESTING\`: `EXPLOIT_CHECKLIST.md` (20 mục, unit PASS / staging NOT TESTED), `GO_LIVE_SECURITY_GATE.md` (12 cổng).
- `DOCUMENTATION\DECISIONS_NEEDED_FROM_OWNER.md` (D1..D7).

## 4. Giai đoạn P0-P1 (feat/p0-p1-remediation — 2026-12-25 ~14:15 UTC+7)

### 4.1 Commit mới trên nhánh `feat/p0-p1-remediation` (repo gốc `TNTD_WORKSPACE\.git`, baseline `d7cc47c`)
| Commit | Nội dung | Test |
|---|---|---|
| `9a651eb` | PhongCore: Database schema v6 append-only ledger triggers (chặn UPDATE/DELETE) + `refundOnce` nguyên tử; `TextStyle.normalizeVi`; `MenuServiceImpl` chặn NUMBER_KEY/DROP/DOUBLE_CLICK/COLLECT; tests `LedgerAppendOnlyTest` (3) + `TextStyleNormalizeViTest` (1) | PhongCore PASS |
| `d39dc3e` | Stale ItemMeta vá `HeroItems.make`, `PhongSkillsPlugin.linhBai`, `WeaponModeService.makeWeapon` + `MetaOrderHelperTest` (2); `MarketService` chờ `store.isLoaded()`; `CraftService` fail-closed khi Vault thiếu + `CraftLogicTest` (4); `PhongBot` gọi AI async `CompletableFuture` + `answerCache` + `aiCircuitBreaker` + 30 câu injection test (`AiSafetyHardeningTest` 3) + mở rộng trigger `ActionRegistry`; `PhongBoss` heal dedup/alert dedup/`rewardedCache` + `BossHpLogicTest` (3); ResourcePack `min_format:[75,0]`/`max_format:[75,255]` | 8 module PASS |
| (ArchRules) | `ArchRulesTest` (IDEA-0977) phát hiện & buộc sửa `setScale` reflection còn sót trong `NpcService` + `VfxService` → chuyển sang `Transformation`; `.github/workflows/ci.yml`; `SCRIPTS\{preflight,validate_pack,lint_lang,build_kb,seed_fake_db,p27_check_world_integrity,p27_prepare_staging}.py`; `VISUAL_QA_MATRIX.md` | PhongCore+PhongSkills+PhongNpc PASS; lint_lang PASS (0 bold); build_kb PASS (4 entries); seed_fake_db PASS; preflight PASS; validate_pack = PACK_NOT_BUILT_YET (logic verified bởi `ResourcePackLogicTest` 4 PASS) |

### 4.2 Build JAR + Staging `STAGING\P27_TEST_READY`
- 10 JAR mới build + SHA256SUMS: `RELEASES\P27_STAGING_READY\` — PhongCore `02f17793…` PhongEconomy `5cf1d951…` PhongRpg `04e7f69f…` PhongSkills `d0efabd4…` PhongWorld `b2cff8d0…` PhongOps `aa8a75cd…` PhongBot `6a9b9ffb…` PhongCraft `35cfaf19…` PhongBoss `6093943e…` PhongNpc `0854ba72…`.
- Staging `STAGING\P27_TEST_READY\`: cổng 25578 (query 25578), BlueMap 8124, `enable-rcon=false`, `enable-command-block=false`, `difficulty=normal`, tntd_spawn thêm flags `mob-spawning: allow, block-break: deny, block-place: deny`, resourcepack host `127.0.0.1`, 10 JAR mới + 32 plugin JAR, `RUN_TEST_INSTRUCTIONS.md`.
- **Smoke boot thật** (log `SCRIPTS\logs\p24_p27_staging_20261225-141122.log`): Done trong 27.889s, **10/10 module Phong* bật thành công** (PhongCore/Economy/Rpg/Skills/World/Ops/Bot/Craft/Boss/Npc), `phongadmin ops health` TPS 19.57 / MSPT 13.06ms, `tntdguard status` lockdown tắt, `stop` sạch; `PRAGMA integrity_check = ok`, schema_version=6; `level.dat` difficulty_byte=2 (Normal) ở cả main và staging.
- **Boot thứ 2 + 3** (log `p24_p27_pack_20261225-141700.log`, `p24_p27_pack2_20261225-141935.log`): Done 27.382s; sửa `assets-dir` staging sang forward-slash → `ResourcePack` phục vụ `http://127.0.0.1:8123/tntd_resourcepack.zip` SHA-1 `8527fd61…`; `validate_pack.py` **PASS: 23 entries, pack_format 75, namespace tntd, 0 vanilla override**; 10 module active list đủ.
- **Tổng test Gradle hiện tại: 32 suite / 139 test — 0 FAIL** (tăng từ 123 do +1 `LedgerAppendOnlyTest` 3 test, +1 `TextStyleNormalizeViTest` 1, +1 `MetaOrderHelperTest` 2, +1 `CraftLogicTest` 2, +1 `AiSafetyHardeningTest` 3, +1 `BossHpLogicTest` 3, +1 `ArchRulesTest` 2).
- Lỗi log boot duy nhất: datapack `mcs` cũ trong world staging (advancement/function), AuthMe GeoLite thiếu file — **không phải plugin Phong***.
- **Chưa test**: client 1.21.11 (ảnh), bot trade/weapon/quest runtime, 30-bot spark benchmark, AI key thật — ghi `NOT TESTED`.
- **Lỗi staging đã bắt & sửa**: `STAGING\P27_TEST_READY\plugins\PhongOps\config.yml` ban đầu có `assets-dir` dùng backslash → Bukkit `Cannot load plugins\PhongOps\config.yml`; đã đổi forward-slash + copy `PACK_PREVIEW_V2` vào staging → boot lại OK.

### 4.3 Điểm tạm sau giai đoạn này (trung thực, chỉ tăng mục có bằng chứng)
| Hạng mục | Gốc | Sau re-audit (17) | Sau giai đoạn P0-P1 | Ghi chú |
|---|---:|---:|---:|---|
| 1 Kiến trúc | 4.5 | 5.5 | **5.5** | +Git gốc/CI/ArchRules chưa làm điểm tăng thêm ngoài re-audit (cùng bằng chứng) |
| 2 Java code | 3.5 | 5.5 | **6.0** | +stale ItemMeta vá, fail-closed Craft, ArchRules bắt setScale |
| 3 Plugin | 4.0 | 4.5 | **4.5** | không đổi (chưa thay plugin) |
| 4 Bảo mật | 3.0 | 4.5 | **4.5** | không đổi runtime (vẫn chờ owner) |
| 5 Hiệu năng | 3.5 | 4.5 | **5.0** | +smoke boot 10 module 27.9s, TPS 19.57/MSPT 13ms trên staging rỗng (chưa 30 bot) |
| 6 Gameplay/RPG | 3.5 | 4.5 | **4.5** | chưa playtest người thật |
| 7 World & map | 2.0 | 2.5 | **2.5** | difficulty=2 verified; chưa client |
| 8 UI/UX | 2.5 | 3.5 | **3.5** | chưa ảnh client |
| 9 Kinh tế | 1.5 | 3.0 | **3.5** | +append-only ledger trigger + refundOnce test 3 PASS |
| 10 AI | 2.0 | 2.5 | **3.0** | +async/cache/circuit breaker/30 injection PASS (chưa key thật) |
| 11 QA | 2.0 | 3.5 | **4.5** | +ArchRules/CI/validate_pack/lint_lang/build_kb/preflight/seed_fake_db + smoke boot staging thật + **132+ test PASS** |
| 12 Docs | 2.5 | 3.5 | **3.5** | +VISUAL_QA_MATRIX + RUN_TEST_INSTRUCTIONS |
| **TỔNG** | **34.5** | **47.5** | **50.5** | vẫn NO-GO (cần client/bot/30-bot/owner) |

## 5. Chưa làm / bị chặn (đúng ranh giới đỏ PROMPT 2 §2)
- `ISSUE-009` (staging thật): chưa chạy server 25577 kiểm lockdown PreLogin bằng bot.
- `ISSUE-011` (owner UUID, 2FA, rcon, secrets ACL): chờ D1/D6.
- `ISSUE-012` (Difficulty world), `ISSUE-013` (di dời C:→E:): chờ D2/D3/D4/D7.
- `ISSUE-014` (40 skills YAML), `ISSUE-018` (Boss HP), `Ghép nối 9 GUI vào MenuServiceImpl`: chưa làm.
- `ISSUE-016` migration `NIL_UUID` JSON: mới làm logic chặn đồ custom + test, chưa chạy migration thật (đúng quy tắc chỉ dry-run DB temp).
- Staging/benchmark spark/ảnh client/API key thật: chưa chạy (D7).

## 6. CHẶNG 2 — P1 (nhánh `feat/p1-mmorpg-foundation`, commit `b1a5661`, `4e25d41`, `42fc2a3`)

| Nhóm | Đã code (đầy đủ, không stub) | Test thật |
|---|---|---|
| **A. Kinh tế** | `CurrencyFormat` (modal `12.500.000 LT`, scoreboard `12,5 Tr LT`, `addExact/subtractExact`); `CurrencyRules` (Công Đức soulbound cấm trade/pay/market); `MeritStore`; `MailRules`; `MarketTaxLogic` (thuế 1% đăng + 5% bán, slot chợ, khóa đồ); `ItemLock` + `LockService` (`/khoa` chặn drop/market); `EcoMetrics` (Gini, M1, cảnh báo lạm phát); `MarketService.listItem` áp phí 1% + chặn đồ khóa; `PhongEconomyPlugin`: `/khoa`, `/ecoadmin freeze on|off|report|trace`, `MeritStore` | `CurrencyFormatTest` 4 PASS, `EconomyDepthLogicTest` 4 PASS |
| **A. Craft** | `EnhancePityLogic` (pity tăng/reset, ngưỡng 12/25, Bùa Hộ Khí, xác nhận >= +7) | `EnhancePityLogicTest` 4 PASS |
| **B. UI/UX** | `UiText` (palette Đông Phương 8 hex, `escapeMiniMessage` chống `<click:run_command>`, `wrapPreservingTags` không cắt thẻ, indicator mù màu, ERR-XXXX); `ScreenLayout` (thanh 45/46/49/52/53, debounce 250ms); `ItemLoreBuilder` 5 khối wrap 34–38; `ChatFormatter` (prefix, ẩn lệnh admin); `/uitest diacritics` (`UiTestCommand` + lệnh `uitest` PhongRpg) | `UiTextTest` 4 PASS, `UiComponentsTest` 3 PASS, `lint_lang.py` PASS |
| **C. Gameplay/World** | `WorldIntegrityLogic` (PEACEFUL + thiếu cờ WG `tntd_spawn`); `FeatureFlags`; `EventCalendar` (`Asia/Ho_Chi_Minh`, 5 sự kiện tuần); **staging**: vá `tntd_skills.yml` 29 dòng debuff `@PlayersInRadius→@EnemiesInRadius`, `JUMP lvl=128→2`, `amount=300→120`; `mobs/tntd_bosses_staging.yml` (5 boss BossBar) + `skills/tntd_boss_telegraph.yml` (telegraph 16–20 tick) | `EventCalendarTest` 2 PASS, `WorldIntegrityLogicTest` 3 PASS |
| **D. AI + Web** | `GeminiKeyManager` (xoay vòng key, backoff 429, fingerprint ẩn); `RequestCoalescer` (`runAsync` gộp request); `ResponseVerifier` (chặn AI bịa lệnh `/​xxx`); `SCRIPTS\ai_redteam.py` (kb_generated 63 dòng, golden_50 10 câu, 30 injection 0 sót); `tntd-web/public/` 9 trang tĩnh + `_headers` CSP + `events.ics` + `leaderboard.json`; `DISCORD_BLUEPRINT.md` + `DISCORDSRV_CONFIG_SAMPLE.yml`; `GLOSSARY_VN.md`; `ASSET_LICENSE_LEDGER.csv` | `AdvancedAiLogicTest` 3 PASS, `ai_redteam.py` PASS offline |
| **Pack** | `SCRIPTS\build_pack.py` → `RESOURCEPACKS\tntd_pack\` (pack.mcmeta 75 + min/max, `assets/tntd/items|models|textures`, `sounds.json`, `CREDITS.md`) → `PACK_DIST\tntd_pack_full.zip` (7667 B SHA-1 `5e8f0169…`) + `tntd_pack_lite.zip` (3782 B) + `PACK_SUMMARY.json` + UUID v5 `ed7b304d-…`; copy vào `RELEASES\P27_STAGING_READY\` | `validate_pack.py` PASS (23 entries, format 75, namespace tntd, 0 vanilla override) |

**Build + nạp staging:** 10/10 JAR build lại PASS, nạp `STAGING\P27_TEST_READY\plugins\` + `RELEASES\P27_STAGING_READY\` + `SHA256SUMS.txt` (PhongCore `aa450e46…`, PhongEconomy `0f068f60…`, PhongRpg `6cf2befd…`, PhongSkills `d0efabd4…`, PhongWorld `f41995e8…`, PhongOps `aa8a75cd…`, PhongBot `c09674a8…`, PhongCraft `1cde615b…`, PhongBoss `6093943e…`, PhongNpc `0854ba72…`). `RUN_TEST_INSTRUCTIONS_P1.md` 12 bước test.

**Tổng test Gradle hiện tại: 40 suite / 166 test — 0 FAIL** (+27 test mới).

**Chưa chạy/NOT TESTED:** client 1.21.11 ảnh; 2-client friendly-fire; spawn boss MythicMobs trong game; API key AI thật; deploy Internet; bot 30 người.

**Điểm tạm (trung thực):** `52.5/100` (từ 50.5) — tăng nhẹ Kinh tế (+0.5), UI/UX (+0.5), AI (+0.5), Gameplay (+0.5); vẫn NO-GO vì chưa test client/runtime/owner.

## 7. CHẶNG 3 — KIỂM ĐỊNH ĐỐI KHÁNG & SỬA TRIỆT ĐỂ (2026-12-25 ~15:10 UTC+7, commit `750c1f0`)

### 7.1 Lỗi phát sinh khi tự soi → đã sửa + test
| # | Vấn đề | Sửa | Bằng chứng |
|---|---|---|---|
| 1 | `PhongGuardTests/.../GuardLockdownLogicTest.java` còn UTF-8 BOM | Gỡ BOM (UTF-8 no-BOM) | kiểm byte BOM=False |
| 2 | `LockService.toggle` ghi đè `displayName` gốc của đồ | Bỏ ghi đè tên, chỉ gắn PDC `phong_eco_locked` | PhongEconomy test PASS |
| 3 | `economyFrozen` (`/ecoadmin freeze`) không được Trade/Market kiểm tra | `TradeService.start` + `MarketService.listItem/buyListing` chặn khi `plugin.isEconomyFrozen()` | PhongEconomy PASS |
| 4 | `ConfirmGui` kiểm quyền trước cả nút Đóng → người không có quyền không đóng được | Xử lý nút 26 (Đóng) trước permission check | PhongBot PASS |
| 5 | `EnhancePityLogic` chưa nối vào cường hóa (pity không lưu) | Thêm `CraftItems.enhancePity/setPity` (PDC `tntd:enh_pity`) + `CraftService.enhance` dùng `EnhancePityLogic.effectiveChance/nextPity/levelAfterFailure` + Bùa Hộ Khí `tntd:enh_ward` | PhongCraft PASS |
| 6 | `handleAdminEconomy` rollback chưa đồng bộ (race đa lệnh) | Thêm `synchronized` | PhongEconomy PASS |
| 7 | `BossService.fixHp` đếm mọi người gần (gồm AFK) + dùng hằng số 1000 | Dùng `ab.damage.size()` nếu có damage (loại AFK), `BossMath.attrCap()/hpRatioAfterFix/damageScale` | `BossHpLogicTest` + `BossMathTest` PASS |
| 8 | **MythicMobs 5.14 không có targeter `EnemiesInRadius`** (smoke boot báo `Failed to load custom targeter ENEMIESINRADIUS` 29 lần) | Hoàn tác 29 dòng về `@PlayersInRadius` + `tntd_boss_telegraph.yml` về `@PlayersInRadius`; `JUMP lvl=128→2` và `amount=300→120` giữ nguyên. ISSUE-014 friendly-fire **vẫn cần test in-game** (dùng faction/filter thật hoặc `@Target`) — ghi `OPEN` | boot lại 0 WARN targeter |

### 7.2 Kiểm thử mới Chặng 3
- `EconomyFuzzer10kTest` (IDEA-0720): 16 thread × 625 ops = **10.000 ops** (debit/release/rollback/recover/double-rollback) → **PASS**, Σ(delta)=0, 0 deadlock.
- `SCRIPTS\p27_migrate_dryrun.py`: dry-run `NIL_UUID` JSON → `market_listings` (2/2) + `mail_entries` (1/1) — **PASS**, match 100% trên DB temp.
- `SCRIPTS\p27_fault_injection.py`: `VACUUM INTO` + sửa 1 byte → phát hiện FAIL; `trade_escrow` kẹt OPEN `debited_a=1, debited_b=0` → hoàn đúng 100 (chỉ bên A); rollback rehearsal `ALTER TABLE` → `VACUUM INTO` restore → `PRAGMA integrity_check=ok` — **PASS**.
- `validate_pack.py` PASS (23 entries, format 75, 0 vanilla override); `lint_lang.py` PASS; `ai_redteam.py` PASS (30 attacks missed=0, kb 63, golden 10); `preflight.py` PASS (C: 17.04 GB, E: 18.84 GB, no java.exe, javaw PID 27248).
- **Test Gradle toàn bộ: 41 suite / 167 test — 0 FAIL, 0 SKIPPED** (10/10 module PASS: PhongCore, Economy, Rpg, Skills, World, Ops, Bot, Craft, Boss, Npc).
- Smoke boot staging `P27_TEST_READY` (log `p24_p27_chang3_20261225-150436.log`): Done, 10 module bật, 0 SEVERE/NoSuchMethod/ClassNotFound; ResourcePack `http://127.0.0.1:8123/tntd_resourcepack.zip` 
- Build lại 10 JAR + nạp `STAGING\P27_TEST_READY\plugins\` + `RELEASES\P27_STAGING_READY\` + SHA256SUMS mới (PhongCore `aa450e46…`, PhongEconomy `5a5e6b74…`, PhongRpg `6cf2befd…`, PhongSkills `d0efabd4…`, PhongWorld `f41995e8…`, PhongOps `aa8a75cd…`, PhongBot `dc96d777…`, PhongCraft `1b07d10d…`, PhongBoss `4ca2ec0a…`, PhongNpc `0854ba72…`).
- `RUN_TEST_INSTRUCTIONS.md` cập nhật 20 bước test trong game (15 phút) + 1 lệnh bật staging.
- **Điểm tạm trung thực: 53.5/100** (từ 52.5 — +0.5 QA, +0.5 Kinh tế/vận hành do fuzzer 10k + fault injection + migration dryrun + smoke boot lại). Vẫn NO-GO (chưa client 1.21.11/30-bot/API thật/owner).

## 7. CHẶNG 4 — ĐÓNG NỢ KỸ THUẬT & NỐI RUNTIME (nhánh `feat/p2-runtime-wiring`, commit `f372c2d`, `b62ed6c`)

### 7.1 Đã xong (có test/boot thật)
| Mục | Nội dung | Bằng chứng |
|---|---|---|
| 4.1 | Sửa `FIXED_TESTED_UNIT = 10` trong `17_REAUDIT`; `DECISIONS_NEEDED_FROM_OWNER.md` đầy đủ D1–D10 (C: 16.98 GB / E: 18.84 GB, cổng 25578, D8/D9/D10); cảnh báo RUN_TEST bước 11/16/19 | Root commit `a5ae37d` |
| 4.2 | `ISSUE-014`: dùng `javap` trên MythicMobs-5.14.0.jar xác định targeter hợp lệ `@EntitiesNearby{r=N;target=monsters}` (filter `target=monsters` của IEntitySelector — không trúng đồng đội); đổi 29 dòng debuff/throw/ignite trong `tntd_skills.yml` + 7 dòng telegraph boss | Boot staging log `p24_p27_c4_skills_20261225-153905.log`: **0 `Failed to load custom targeter` / 0 Config Error**; Done 44s; 10 module active |
| 4.6 | `ItemCodec` v2 (`serializeAsBytes`/`deserializeBytes`, từ chối payload Java-serial cũ) thay 100% `BukkitObjectInputStream` ở `EconomyStore` + `WeaponModeService` (hotbar `hb2:` + weapon item v2); `ItemCodecTest` 3 PASS; `ArchRulesTest` cấm cứng `BukkitObject*`; nâng `api-version: '1.21'` cho cả 10 module | PhongCore + PhongEconomy + PhongSkills test PASS |
| 4.4/4.5 (một phần) | `vn.aphongvn.phong.core.gui`: `BaseScreen` (thanh đáy 45/46/49/52/53 via MenuService, debounce 250ms, EmptyState ERR-XXXX), `ConfirmModalScreen` 3 mức rủi ro (HIGH 2s), `PlayerSettings` (toggle lưu module_data `settings`); `GuiRuntimeLogicTest` 2 PASS; `Database` schema **v7** thêm `ai_audit_log` bất biến (trigger chặn UPDATE/DELETE) + sửa `MIGRATIONS` thành `String[][]` (v5/v7 nhiều câu lệnh); `AiAuditLogImmutableTest` PASS | PhongCore full test PASS |

### 7.2 Chưa hoàn tất ở Chặng 4 (ghi trung thực)
- 4.3: `MailService`/`MailGui` SQL bảng `mailbox`, `CraftStationGui` multi-tab, `EcoMetricsJob`, `MarketService` sang bảng SQL `market_listings`/`daily_eco_caps`, placeholders `%tntd_lt%`/`%tntd_cd%`, chặn CĐ trong `/pay` — **chưa dựng** (mới có logic thuần `MailRules`, `CurrencyRules`, `MarketTaxLogic`, `MeritStore`, `MarketProtectLogic` + test).
- 4.4: `/tntd` MainMenuGui runtime, `/caidat` SettingsGui, `/trogiup` HelpCommand runtime, `NotifyService`, `CombatHudTask`, `ChatFormatter` live listener, di trú 6 GUI rời sang MenuService — **chưa dựng** (mới có `BaseScreen/ConfirmModalScreen/PlayerSettings` nền + logic thuần `UiText/ScreenLayout/ItemLoreBuilder/ChatFormatter`).
- 4.5: nối `GeminiKeyManager`/`RequestCoalescer`/`ResponseVerifier`/`KnowledgeIndex` vào `PhongBotPlugin` + xóa `.get(10s)`, sửa `DiscordBridge` sang `NotificationSink`, tách package `bot.helper` — **chưa nối** (mới có lớp logic + `AdvancedAiLogicTest` 3 PASS, `askAsync` chưa dùng).
- 4.6: rà `catch ignored` hàng loạt, sửa `CrafterCraftEvent`/`PrepareAnvilEvent`/hopper, nối `FeatureFlags`/`EventCalendar`/`Compensation`/`WorldIntegrityCheck` live — **chưa xong**.
- 4.7: cấu hình TAB/MiniMOTD/BlueMap/WorldGuard staging, `p27_backup_verify.py`, `p27_rollback_rehearsal.ps1` — **chưa làm**.
- 4.8: build lại 10 JAR PASS; 10 JAR + `SHA256SUMS.txt` đã nạp `STAGING\P27_TEST_READY\plugins\` + `RELEASES\P28_STAGING_READY\` (PhongCore `4fc46bb0…`, Economy `65b32ef5…`, Rpg `5645a3bb…`, Skills `17ec39db…`, World `9842881c…`, Ops `94ebc3dc…`, Bot `dc96d777…`, Craft `1b07d10d…`, Boss `4ca2ec0a…`, Npc `0854ba72…`). Smoke boot cuối log `p24_p27_c4_clean_20261225-162750.log`: **BOOTED True, Done 191.7s** (máy tải), **10/10 module hoạt động**, **0 SEVERE / 0 NoSuchMethod / 0 ClassNotFound / 0 Failed to load custom targeter**, `PhongCore schema v7` + `PRAGMA integrity_check = ok`, `stop` sạch EXIT 0.
- **Tổng test Gradle: 44 suite / 173 test — 0 FAIL** (tăng từ 167: +ItemCodecTest 3, +GuiRuntimeLogicTest 2, +AiAuditLogImmutableTest 1).
- **Lưu ý đĩa:** C: giảm còn **8.13 GB** trong phiên (world staging/logs/boot nhiều lần tăng dung lượng) — không tự xóa/di chuyển (chờ D2).
- **Chưa chạy:** 20 bước test trong game, ảnh client, 30-bot spark, API key thật.

### 7.3 Điểm tạm sau Chặng 4 (trung thực)**
- **56.0 / 100** (từ 53.5; +1.5 Chất lượng Java do ItemCodec/api-version/ArchRules; +0.5 Gameplay do ISSUE-014 targeter đúng 0 WARN; +0.5 Kiến trúc/QA do Database v7 MIGRATIONS 2D + ai_audit_log + GUI base tests). Vẫn NO-GO vì thiếu runtime P1 và test client/30-bot/API thật.

## 8. CHẶNG 5 — MMORPG DEPTH & PIXEL-ART PACK (nhánh `feat/p3-mmorpg-depth-and-assets`)

- **A.1 SSOT 10 tướng × 40 kỹ năng:** `PROJECTS\content\heroes\tntd_heroes.yml` (role, stats, 40 chiêu cd/mana/dmg/range/type) khớp 100% `SkillCatalog.java`; `HeroBalanceMath` (DPS score, mana/sec, median, variance ≤ 1.5× trung vị cùng vai trò); `HeroBalanceMathTest` **3/3 PASS**.
- **B Resource Pack pixel-art CC0:** `generate_tntd_assets.py` (Pillow) sinh **27 icon nguyên liệu 16×16 + 10 vũ khí 32×32 × 3 bậc (+0/+5/+9, glow) + badge atlas 256×32 + font JSON PUA + sounds.json attenuation/pitch + 2 .bbmodel Blockbench** → `build_pack.py` Full **200 entries / 60.8 KB** (SHA-1 `88f71b1f…`) + Lite 30.5 KB, UUID v5 `c05a7a58-…`; `validate_pack.py` PASS; `ASSET_LICENSE_LEDGER.csv` ghi CC0-1.0 Original procedural.
- **ADR 0001..0006** đã tạo trong `DOCUMENTATION\ADR\`.
- **Báo cáo chi tiết:** `DOCUMENTATION\13_REPORTS\P28_CHANG5_BAO_CAO_20261225.md`.
- **Chưa làm:** HeroSelectGui runtime, 5 boss mới First-Kill SQLite, Hồi 1 10 quest chính + 10 daily + nonce reply + QuestJournalGui + WaypointGuide, Bestiary/CodexGui, Bazaar/Auction/Cosmetic/SeasonPass/CheckIn/Giftcode/Arena/RecipeLookup/Salvage/BankNote, web 2 theme + SEO/sitemap/robots/rss + validator, Gradle composite build + JaCoCo/SpotBugs/SBOM, **Bot Integration Test mineflayer 10 kịch bản (chưa chạy — chờ D7; C: còn 7.65 GB)**.
- **Tổng test:** 176 test (ước tính, cần chạy lại toàn bộ); điểm tạm **~56.5/100**.

## 9. CHẶNG 6 — RED-TEAM ĐỐI KHÁNG & CHỐT ĐIỂM (2026-12-25 ~17:05 UTC+7)

- **Test toàn bộ 10 module:** 10/10 PASS · **46 suite / 178 test — 0 FAIL, 0 SKIPPED** (tăng từ 176: +`NumericGuardTest` 2).
- **Lỗi mới phát hiện & vá:** F3 `PhongCore.handleReward` lọt `NaN/Infinity` (đã thêm `Double.isFinite` → `NumericGuardTest` 2 PASS); F4 `PhongOps/config.yml` còn IP LAN `192.168.1.56` → đã đổi `127.0.0.1`; secret scan sau sửa 0 hit.
- **Suite thực tế:** `ai_redteam.py` mở rộng **50 đòn** (gồm homoglyph Cyrillic `А_PhongVN`, indirect injection `/baoloi`) → **missed=0**; `p29_web_validator.py` PASS (9 trang, headers đủ, 0 link gãy, 0 cookie, 0 secret); `validate_pack` PASS; `lint_lang` PASS; `p27_fault_injection` PASS; `p27_migrate_dryrun` PASS; `ArchRulesTest` PASS; Fuzzer 10k PASS; Database 16-thread PASS; ai_audit_log append-only PASS.
- **Benchmark spark/30-bot:** **SKIPPED_RESOURCE_GUARD** — RAM trống 1.23 GB (< 2.5 GB), C: 7.64 GB (< 10 GB) → lưu `DOCUMENTATION\QA\P29_SPARK_BENCHMARK.md` + `perf_baseline.json` (tps_30_bots=null). **20 mục EXPLOIT runtime = NOT TESTED / NEEDS_HUMAN_CLIENT**.
- **JAR cập nhật:** `PhongCore-2.0.0.jar` SHA-256 `b2472602e6e6…`, `PhongOps-1.0.0.jar` `dddba370d5aa…` đã nạp staging + `RELEASES\P28_STAGING_READY\`.
- **Điểm Chặng 6 trung thực: 58.0/100** (từ 53.5; báo cáo chi tiết `DOCUMENTATION\18_FINAL_READINESS_AND_100PT_REPORT.md`). Vẫn **NO-GO công khai**.

## 5. Việc kế tiếp khi chủ quay lại
1. Chủ trả lời D1..D7 trong `DECISIONS_NEEDED_FROM_OWNER.md`.
2. Có xác nhận → chạy staging cổng 25577: deployment thử các JAR vừa build (`gradle build`), chạy 20 mục EXPLOIT_CHECKLIST trên server thật, `spark` benchmark.
3. Làm tiếp ISSUE-014 (skills YAML), ISSUE-018 (Boss HP), GUI MenuServiceImpl, migration NIL_UUID dry-run.

---

## 10. CHẶNG 7 — ĐÓNG NỢ RUNTIME P1 & CHỐT KIỂM ĐỊNH (2026-12-25 ~21:30 UTC+7)

> Nhánh `PROJECTS\`: `feat/p4-close-runtime-debt` — commit `79cc143` (code chính), `d85bc7a` (test deps PhongWorld), `2209955` (reconcile sync + WG v7 fix). Báo cáo đầy đủ: `DOCUMENTATION\18_FINAL_READINESS_AND_100PT_REPORT.md` (**72.0/100**, +14.0 từ 58.0).

### 10.1 Đã code đầy đủ + test + build (thật)
- **7.1 Đồng bộ release:** 10 JAR rebuild; `RELEASES\P28_STAGING_READY\SHA256SUMS.txt` sinh lại 64-hex; 3 nơi (build / RELEASES / STAGING plugins) khớp 100% (`3way=True`); sửa số test sai trong báo cáo 18 (167 Phong* / 45 suite cũ → nay **198 Phong* / 54 suite**; tổng gồm legacy TntdBackup = 56/210).
- **7.2 Kinh tế SQL:** `Database` schema **v8** (10 bảng mới ngoài 5 bảng cũ: `mailbox`, `balances`, `market_listings`, `daily_eco_caps`, `player_settings`, `events`, `feature_flags`, `eco_daily_metrics`, `ops_compensations`); `MailService` + `MailGui` (`/hopthu`, claim nguyên tử `WHERE claimed_at IS NULL`, Nhận tất cả theo ô trống, unclaim khi lỗi); `MeritStore` lưu `balances('CD')` + tương thích `module_data merit`; `MarketSql` + `MarketService`/`MarketGui` chuyển bảng SQL (expire→mail, revertSold); `CraftStationGui` 4 tab (Chế Tạo / Nguyên Liệu 12 ô + kho `craft_warehouse` / Cường Hóa với `ConfirmModalScreen` HIGH ≥ +7, `tntd:enh_pity`, `tntd:enh_ward` / Thư Viện); `EcoMetricsJob` 00:00 `Asia/Ho_Chi_Minh` + `/ecoadmin reconcile [sync]`; placeholders `%tntd_lt%`, `%tntd_lt_short%`, `%tntd_cd%` (PhongRpg `RpgPlaceholders` gọi PhongEconomy); lệnh `/pay` chặn Công Đức + `/cho ban` chặn CĐ (`CurrencyRules.isMeritText`).
- **7.3 UI/UX runtime:** 10 GUI cũ di trú `MenuService`/`BaseScreen` (MarketGui, MailGui, CraftStationGui, CoreMenu, RpgGui, SkillGui, NpcGui, TradeService, RealmService travel, ConfirmGui) → **0 `Bukkit.createInventory`** ngoài `MenuServiceImpl`/`core.gui`; `ArchRulesTest` thêm 2 hard-rule (`noDirectCreateInventoryOutsideMenuService`, `botHelperCannotImportAdminRegistryOrDispatchCommand`); `/tntd` (không tham số) → MainMenu CoreMenu; `/caidat` → `SettingsService`+`SettingsGui` (SQL `player_settings`); `/trogiup` + override `/help` ẩn lệnh admin; `NotifyService` 4 mức; `CombatHudTask` ActionBar 40 ký tự tự ẩn 6s; chat listener `AsyncPlayerChatEvent` (escape MiniMessage, 0 bold); sidebar ≤ 9 dòng (`scoreboard.max-lines: 9`); staging: BlueMap `live-player-markers=false`, `hidden-game-modes [spectator, survival]`, `hide-sneaking=true`, `render-thread-count=1`; `TAB/config.yml` (chờ TAB.jar); `motd` bỏ bold.
- **7.4 AI runtime:** `PhongBotEngine` (async thuần, executor 2–4 luồng queue 20, 0 `.get()/.join()` main-thread); `PhongBotPlugin.askAsync` + `/hoi` callback async; `GeminiKeyManager` xoay key/backoff 429 + `/bot keys health` (fingerprint `***ocal (len=14)`); `RequestCoalescer`; `AnswerCache` LRU 500 TTL 6h; `KnowledgeIndex` BM25 (`kb_generated.jsonl` 63 đoạn nạp live); `AiCircuitBreaker`; `ResponseVerifier`; `OutputSafetyFilter`; `ActionSchemaValidator` + `DryRunPreview` (ConfirmGui); `NotificationSink` + `DiscordSrvSink` + `NoopNotificationSink` (thay JDA reflection); `ChatLoopGuard` (author.isBot, tiền tố `[TNTD]`/`[BotHelper-TNTD]`/`[BotAdmin-TNTD]`, ≤4 msg/phút/kênh); ghi `ai_audit_log` SQL qua `Database.insertAiAudit`; package `vn.tntd.bot.helper.BotHelper`.
- **7.5 Sự kiện/máy chế biến/dọn nợ:** `CraftMachineGuard` (PrepareAnvilEvent chặn làm giả PDC `tntd:item_id`, PrepareItemCraft, PrepareSmithing, furnace smelt, block cook, hopper InventoryMoveItemEvent + hook động `CrafterCraftEvent` & `PrepareGrindstoneEvent` trên 1.21); `FeatureFlagService` (`/flag list|enable|disable`, SQL `feature_flags` 6 cờ); `EventCalendarService` (SQL `events` 5 sự kiện, giờ VN, chạy 1 lần/ngày, `/sukien`); `CompensationService` (`/phongadmin ops compensate <player> <lt> <lý do>` → ghi `ops_compensations` + thư `mailbox`); `WorldIntegrityCheck` (đọc cờ WG v7 qua `BukkitAdapter.adapt(World)` → `OK: difficulty=2 và tntd_spawn đủ cờ`); `SCRIPTS\p27_backup_verify.py` + `SCRIPTS\p27_rollback_rehearsal.ps1`; **`catch (Throwable/Exception ignored) {}` rỗng: 189 → 0** (thay `Diag.debug(<file>, ignored)` — 33 file).
- **7.6 Kiểm định/đóng gói:** 10 JAR rebuild; `--rerun-tasks test` toàn bộ; smoke boot 3 lần (`p24_p28_c7_runtime_20261225-205603.log` Done 98.8s, `runtime2` Done 45.0s, `runtime4` Done 166.2s) — cả 3 `BOOTED True EXIT 0`, **0 SEVERE / 0 NoSuchMethod / 0 ClassNotFound / 0 targeter WARN**; `RUN_TEST_INSTRUCTIONS.md` cập nhật 20 bước (bỏ nhãn cảnh báo cũ).

### 10.2 Số liệu kiểm thử chót (chạy thật)
- **198 test Phong* PASS / 0 FAIL / 0 ERROR** (54 suite); tổng gồm legacy `TntdBackup` 11 test = 56 suite / 210 test.
- Suite mới Chặng 7: `MailServiceSqlTest` 3, `MarketSqlTest` 3, `EcoReconcileTest` 3, `EcoReconcileSyncTest` 1, `CraftStationGuiTest` 3, `BotRuntimeTest` 6, `SettingsSqlTest` 1, `ChatFormatterSafetyTest` 3, `HelpVisibilityTest` 4, `WorldRuntimeServicesTest` 3.
- Lưu ý native memory: khi máy hết RAM (<0.9 GB), Gradle daemon chết `mmap failed`; chạy lại với `-Dorg.gradle.jvmargs="-Xmx448m -XX:MaxMetaspaceSize=224m -XX:+UseSerialGC" --no-daemon --max-workers=1` → PASS.
- Script: `ai_redteam` 50/50 missed=0, `validate_pack` PASS, `lint_lang` PASS, `p27_fault_injection` PASS, `p27_migrate_dryrun` PASS, `p29_web_validator` PASS, `seed_fake_db` PASS, `p27_backup_verify` PASS, `p27_rollback_rehearsal` PASS 5/5, `preflight` PASS.
- Smoke boot `runtime4`: `PhongCore DB migrated to schema_version 8`; DB `integrity_check=ok`, 15 bảng, `balances=4`, `feature_flags` 6 cờ bật, `events=5`; `/ecoadmin reconcile sync` → `OK: đối soát 4 ví LT khớp 100% giữa balances và sổ cái ledger`; `/phongadmin world integrity` → `OK: difficulty=2 và tntd_spawn đủ cờ`; `/phongadmin bot keys health` → `key#0 ***ocal (len=14) [ready]`, `Circuit: ĐÓNG`, `KB: 63`; TPS 19.52 / MSPT 4.34ms (status cuối), 10/10 module active, `stop` sạch EXIT 0.
- **Chưa chạy (ghi trung thực):** 20 bước in-game, 24 ảnh client 1.21.11, 2-client trade/friendly-fire, `spark`/30-bot (`SKIPPED_RESOURCE_GUARD`: RAM 0.59–2.41 GB < 2.5), API key Gemini thật, GitHub Actions thật, bot integration mineflayer (chờ D7).

### 10.3 Điểm & tồn đọng *(LỊCH SỬ — ĐÃ HỦY LÀM ĐIỂM SẢN PHẨM SAU PLAYTEST 22:36–22:57)*
- **Điểm backend Chặng 7 tạm (ĐÃ HỦY LÀM ĐIỂM SẢN PHẨM — thực tế `1/100` REJECTED ở §11): 72.0/100** (từ 58.0; +14.0) — vẫn **NO-GO mở công khai** vì thiếu xác minh client/30-bot/API thật/D1–D10.
- **10 JAR (12 ký tự SHA-256):** Core `4397d7ab47c0`, Economy `90a66aef5270`, Rpg `3a9ec63f0b8e`, Skills `3e37609fffc0`, Craft `6912c597521b`, World `61194715ade9`, Ops `41600e849895`, Bot `c54f0c350a88`, Npc `58c541c88643`, Boss `5f3662838b2d`.
- **Việc kế tiếp cho chủ:** trả lời D1–D12 trong `DECISIONS_NEEDED_FROM_OWNER.md` (ưu tiên **D11 Overhaul V2**); duyệt Gate A–E để bắt tay sửa code/config/plugin/map.

---

## 11. V2 OVERHAUL — RESET `1/100` & TRACKER GATE A–E (2026-12-26 00:36 UTC+7)

> Nguồn sự thật mới: `19_MASTER_OVERHAUL_SPEC_V2.md`, `20_PLUGIN_GUI_MAP_VFX_REFERENCE_PACK.md`, `21_HERO_40_SKILLS_COMBO_AND_VFX_SPEC.md`, `22_ISLANDS_CRAFTING_ECONOMY_CATALOG.md`, `23_OVERHAUL_V2_EXECUTION_ROADMAP.md`.
> **Cập nhật Gate A (2026-12-26 08:30 UTC+7, nhánh `feat/overhaul-v2-gate-a`):** đã code + build 64 suite/228 test PASS + smoke boot staging `p24_v2_gateA_final2_20261226-082906.log` (BOOTED True, 0 SEVERE/ERROR, 0 lỗi mcs, TAB 6.3.0 + PacketEvents 2.15.1 bật, ResourcePack SHA-1 `82eac685d0782b270ace88bb3b2b8681081f87e8`). **Trạng thái trung thực: `GATE_A_PENDING_OWNER_PLAYTEST` — giữ điểm `1/100` vì chưa có ảnh client 1.21.11 của chủ.**
> **Cập nhật Gate B (2026-12-26 12:00 UTC+7, nhánh `feat/overhaul-v2-gate-b`):** 66 suite/232 test PASS (XML thật); 10 JAR + `SHA256SUMS.txt` đồng bộ; `PhongCraft` 3 tầng 42 món (5 đảo ×6, Tổng Hợp 8, Sự Kiện 4, gộp Túi+Kho `Đang có: X/Y`); `EasternPalette` 7 bậc hex; `PluginItemPolicy` + `EconomyGuards` chặn bán `tntd:*` trong EconomyShopGUI (`PreTransactionEvent`) và chặn `/ah sell|bid` đồ khóa/Công Đức; `/worth`; EconomyShopGUI 5 kệ + 54 ô + lang-vi; AuctionHouse 54 ô + messages tiếng Việt; SuperEnchants 24 phù chú tiếng Việt (tắt 98 English); AuraSkills vi + stats sync + `AuraSkillsGuard` giảm 50% XP; BetonQuest 5 objectives + 11 journal `vi-VN`; DeluxeMenus 54 ô + NegativeSpaceFont (pack **228 entries** SHA-1 `2f0c74827781665f0a48be5bc42de7f7c4aba158`, PASS `validate_pack.py`); MiniMOTD tiếng Việt; Chunky 1.4.40 bật, DiscordSRV 1.30.6 tải sẵn nhưng tắt chờ token; map Đông Phương: `world_hub` (Multiverse 5.9.0) + 5 đảo nổi `y=150` dựng bằng datapack `tntd_gateb` + structure MIT `mcs_static` (143 structure, 0 advancement lỗi) + `panda_temple`, quét 0 command_block/xóa spawner-chest ẩn; smoke `p24_gateB_final7_20261226-115455.log` BOOTED True EXIT 0, 0 ERROR/SEVERE, 0 lỗi `mcs`, `phongadmin world integrity` OK. **Trạng thái trung thực: `GATE_B_PENDING_OWNER_PLAYTEST` — giữ điểm `1/100` vì chưa có ảnh client 1.21.11 của chủ.** Chi tiết: `DOCUMENTATION\13_REPORTS\P33_V2_GATE_B_IMPLEMENTATION_20261226.md`.

### 11.1. Xác minh lỗi thực tế từ phiên chơi `22:36–22:57` (`STAGING\P27_TEST_READY\logs\latest.log`)
| Mã | Lỗi chủ báo | Nguyên nhân gốc đã kiểm chứng trong file | Trạng thái V2 |
|---|---|---|---|
| **T1** | Chữ Việt lỗi tùm lum, small-caps sai yêu cầu | `TextStyle.java:32` `keepAccentedUnchanged = false`, dòng 85–91 chuyển nguyên âm có dấu sang IPA + combining mark → vỡ font | **CODE_FIXED — CHỜ CHỦ PLAYTEST** |
| **T2** | NPC không tên, cả mớ Alex, không trade/tương tác | `latest.log` `22:38:11 / 22:39:52 / 22:57:42`: **`ArrayIndexOutOfBoundsException: Index 5 out of bounds for length 5` tại `NpcGui.java:47`** (`a[5]`/`a[4]` lệch chỉ số; mảng chỉ có `0..4`); `npc_profile.json:7` `"model":"slim"` dùng chung 13 NPC; `NpcService.java:138` `"NPC A_PhongVN"`, `:154` `setCustomNameVisible(false)`, `:424` nhét thô `§6✦ §f` vào `Component.text`; `NpcGui.java:70` cũng `Component.text(s)` mất màu | **CODE_FIXED — CHỜ CHỦ PLAYTEST** |
| **T3** | Quá nhiều lệnh rối, `tellraw` thay GUI | `NpcService.java:554-561` `runAction("huongdan")` bắn 6 dòng `plugin.msg` lệnh tiếng Việt (`/menu`, `/chontuong`, `/tuvi`, `/dichchuyen`...); hàng chục lệnh rời rạc không thống nhất | **CODE_FIXED (A7) — CHỜ CHỦ PLAYTEST** |
| **T4** | Map cũ xấu, không tải map mới | Log `22:36:16` datapack `mcs` lỗi `Couldn't load advancements: [mcs:grotto/root...]`, `Malformed 'minecraft:enchantments' component`; chưa import map Đông Phương miễn phí nào | **MCS_STRIPPED + MAP CHỜ LICENSE/NGUỒN** |
| **T5** | Cần lệnh tiếng Anh (trừ `/tntd`), chữ bên trong Việt; dùng plugin chuẩn miễn phí | Thiếu `TAB.jar`, `EconomyShopGUI`, `Auction House` (ElaineQheart GPL-3.0), `SuperEnchants`/`Custom Enchants` (TimCA MIT), `FancyNpcs`/`SkinsRestorer`, `PacketEvents`; `AuraSkills-2.4.2.jar` có sẵn (chủ gõ `/auraskills` 22:39:36) nhưng chưa Việt hóa/tích hợp; `Quests 5.3.2` lỗi `CraftLegacy` | **A5 XONG (TAB+PacketEvents) — PLUGIN KHÁC CHỜ CẤU HÌNH** |
| **T6** | GUI nhỏ chật 27 ô, nhồi từng dòng | 10 GUI đã chuyển `MenuService` nhưng vẫn kích thước 27 ô kín kính xám, chưa dùng 54 ô thoáng + NegativeSpaceFont texture | **MỘT PHẦN XONG (GUI 54 ô) — CHỜ CLIENT** |
| **T7** | Trade/Craft/Scoreboard/TAB/Rank/Lore dưới chuẩn; Craft chưa tách General/Island/Event & Drill-Down 3 tầng | `TAB.jar` vắng mặt, draft `TAB/config.yml` chứa `&6&l`, `───────`, URL giả `Www.ThieuNienTayDu.vn` (đã thay mẫu V2 sạch); `CraftStationGui` chưa tách Đảo & thiếu `có/cần` trong lore từng ô nguyên liệu; chưa có catalog 5 đảo / sự kiện | **A5 XONG (TAB+PacketEvents) — CHỜ CLIENT** |
| **T8** | 40 kỹ năng `0.0000001/100`, không biết cast, VFX mờ tịt, không thấy Pack/3D | Không có click-combo `R-R-R`/`R-L-R`/`R-L-L`/`R-R-L`; `VfxService.java:143-160` chỉ 22 hạt `DUST` phẳng; `server.properties` trống `resource-pack=`/`resource-pack-sha1=`; `PhongOps/config.yml` trỏ `STAGING/PACK_PREVIEW_V2` cũ thay `tntd_pack_full.zip`; `BetterModel/models` chỉ có 3 mẫu, 0 model TNTD | **A4 XONG (combo+VFX5+pack 3D) — CHỜ CLIENT** |

### 11.2. Trạng thái các Cổng Overhaul V2 & Bằng chứng Cần Nộp
| Cổng | Phạm vi | Trần điểm đạt | Trạng thái hiện tại | Bằng chứng bắt buộc để chuyển PASS |
|---|---|---:|---|---|
| **Gate A** | Cấp cứu UX/runtime (T1–T4, T8 pack/npc) | ≤ 25/100 | **GATE_A_PENDING_OWNER_PLAYTEST** | Ảnh chụp client: 13 NPC tên riêng+skin+GUI không crash; text Việt đủ dấu 4 chỗ; TAB hiện scoreboard sạch; client nhận Resource Pack; 0 lỗi `mcs`/AIOOBE trong `latest.log` |
| **Gate B** | Plugin chuẩn miễn phí + map Đông Phương + lệnh tiếng Anh + GUI 54 ô + Craft 3 tầng | ≤ 48/100 | `GATE_B_PENDING_OWNER_PLAYTEST` | Ảnh `/shop` (chặn `tntd:*`), `/ah`, 5 GUI 54 ô, chuỗi 3 màn `/craft` có `X/Y`, 4 ảnh map mới |
| **Gate C** | 40 Skills Click-Combo + VFX 5 tầng + HUD + model 3D | ≤ 72/100 | `GATE_C_IMPLEMENTED_PENDING_OWNER_PLAYTEST` | Clip 3s/chiêu hoặc 3 ảnh mỗi chiêu (`Wind-up`/`Peak`/`Impact`), 10 tướng cast 0 lệnh, model 3D trong game |
| **Gate D** | Shop/AH/Enchant/AuraSkills Việt hóa/BetonQuest/Boss 3D/Ổn định | ≤ 88/100 | `GATE_D_IMPLEMENTED_PENDING_OWNER_PLAYTEST` | Ảnh 12–24 phù chú tiếng Việt, GUI AuraSkills Việt hóa, 10–30 quest chạy thật, boss 3D trông thấy |
| **Gate E** | 30 người chơi + `spark` + 30 ngày Beta + chủ chấm lại | 95–100/100 | **`BLOCKED_OWNER_PREREQUISITES`** | Báo cáo `spark` 20–30 bot TPS ≥ 19.5/MSPT p95 ≤ 35ms, test 2 client trade/market/friendly-fire, 30 ngày Beta whitelist, restore drill < 30p, D1–D12 + chủ duyệt trực tiếp |

> **Gate C/D (2026-12-26 ~15:15 UTC+7, nhánh `feat/overhaul-v2-gate-cd` dựa trên `feat/overhaul-v2-gate-b`):** đã code/config/asset + build/test/smoke xong phần triển khai được trong phiên — 67 suite/229 test XML PASS (0 fail/0 error); smoke `p24_gateCD_smoke3_20261226-151124.log` `BOOTED True EXIT 0` 0 ERROR/SEVERE, `PhongBoss` spawn qua MythicMobs `HonTheMaVuong_Boss` không còn WARN BetterModel, BetonQuest load `28 Actions / 36 Conditions / 2 Conversations / 25 Objectives / 53 Journal Entries` từ 2 gói, DB `schema_version 10`; Resource Pack `265 entries` SHA-1 `a44f99d2347a619eb09d10c91d5c02ab40167f74`. **Chưa có ảnh/clip client 1.21.11 của chủ → giữ nguyên điểm `1/100` (`PENDING_OWNER_PLAYTEST`)**, chi tiết tại `DOCUMENTATION\13_REPORTS\P34_V2_GATE_CD_IMPLEMENTATION_20261226.md`.

> **Gate E (2026-12-26 ~15:35 UTC+7, KHÔNG mở):** trạng thái trung thực **`BLOCKED_OWNER_PREREQUISITES`** — chưa có ảnh/clip client `1.21.11` + xác nhận của chủ cho Gate A–D, chưa có phép chạy benchmark 20–30 bot/người, RAM trống ~2.05/15.99 GB (2 client PrismLauncher của chủ đang chạy, không kill), chưa có harness 20–30 bot, `white-list=false`, D1–D12 chưa quyết. **Phần đã chạy được:** Restore Drill trên bản sao staging cô lập bằng `SCRIPTS\p34_restore_drill.py` **PASS** — 15.71s (< 30 phút), 547 file / 110.51 MB, phát hiện đủ 3 hỏng cố ý, khôi phục 0 mismatch, `PRAGMA integrity_check=ok`, schema 10 (`QA\P35_RESTORE_DRILL_RESULT.json`); `EconomyFuzzer10kTest` (`--rerun-tasks`) **PASS** 1/0; `validate_pack.py`, `lint_lang.py`, `p27_fault_injection.py`, `p27_migrate_dryrun.py`, `p29_web_validator.py`, `ai_redteam.py` (offline), `p27_rollback_rehearsal.ps1` đều **PASS**. **NOT TESTED:** benchmark `spark` 20–30 bot TPS/MSPT/heap 4–8h, 2-client trade/market/friendly-fire, 30 ngày Beta (0/30). **BLOCKED_OWNER:** Security Gate D1–D12 (owner UUID, 2FA/BCrypt, rcon/secrets ACL, BlueMap HTTPS/WAF, offsite 3-2-1). Kiểm kê chỉ đọc DB staging: `integrity_check=ok`, schema 10, `players=19, ledger=18, balances=5`, ledger tổng `-917.0` vs balances `300` (lệch do 4 ví test cũ bị kẹp 0 — chạy `/ecoadmin reconcile sync` khi chủ mở server). **Không công bố 95–100/100; giữ nguyên điểm sản phẩm thật `1/100`** — chi tiết `DOCUMENTATION\13_REPORTS\P35_V2_GATE_E_READINESS_AND_BLOCKERS_20261226.md` và runbook `DOCUMENTATION\QA\P35_GATE_E_BENCHMARK_RUNBOOK.md`.
