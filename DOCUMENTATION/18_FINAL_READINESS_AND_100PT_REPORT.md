# 18. BÁO CÁO CHẶNG 6–7 — RED-TEAM, ĐÓNG NỢ RUNTIME P1 & CHẤM ĐIỂM THỰC TẾ

> [!CAUTION]
> **ĐÍNH CHÍNH V2 QUAN TRỌNG (2026-12-26 00:36 UTC+7) — ĐIỂM `72.0/100` BÊN DƯỚI ĐÃ BỊ HỦY BỎ LÀM ĐIỂM SẢN PHẨM:**
> - Báo cáo Chặng 6–7 lập lúc `21:30` **trước khi chủ chơi thử trong game** (chính §3 dòng 8 vẫn ghi *"Chưa ảnh client 1.21.11 24/24; pack chưa test trong game"*). Mọi con số `72.0/100` chỉ phản ánh backend Java, 198 unit test và smoke boot rỗng.
> - Ngay sau đó (`22:36–22:57` ngày 2026-12-25), chủ dự án đã tự vào server staging `127.0.0.1:25578` và đánh giá thực tế: **`1 / 100` — REJECTED** trên 8 thảm họa `T1–T8` (`NpcGui.java:47` crash AIOOBE `Index 5 out of bounds for length 5` ở mọi lần bấm NPC; 13 NPC Alex slim không tên; `TextStyle.java:32` `keepAccentedUnchanged=false` biến tiếng Việt thành IPA lỗi font; `server.properties` trống `resource-pack=`; `PhongOps/config.yml` trỏ `PACK_PREVIEW_V2` cũ; thiếu `TAB.jar`; `VfxService` chỉ 22 hạt `DUST`; datapack `mcs` lỗi 1.21.11).
> - **Chỉ số kỹ thuật backend (§1–§6) vẫn dùng làm hồ sơ kiểm chứng lịch sử**, nhưng thước đo sản phẩm mới là **5 Cổng Sự Thật Gate A–E** tại [`19_MASTER_OVERHAUL_SPEC_V2.md`](file:///C:/Users/ASUS/Desktop/TNTD_WORKSPACE/DOCUMENTATION/19_MASTER_OVERHAUL_SPEC_V2.md) · [`20_PLUGIN_GUI_MAP_VFX_REFERENCE_PACK.md`](file:///C:/Users/ASUS/Desktop/TNTD_WORKSPACE/DOCUMENTATION/20_PLUGIN_GUI_MAP_VFX_REFERENCE_PACK.md) · [`21_HERO_40_SKILLS_COMBO_AND_VFX_SPEC.md`](file:///C:/Users/ASUS/Desktop/TNTD_WORKSPACE/DOCUMENTATION/21_HERO_40_SKILLS_COMBO_AND_VFX_SPEC.md) · [`22_ISLANDS_CRAFTING_ECONOMY_CATALOG.md`](file:///C:/Users/ASUS/Desktop/TNTD_WORKSPACE/DOCUMENTATION/22_ISLANDS_CRAFTING_ECONOMY_CATALOG.md) · [`23_OVERHAUL_V2_EXECUTION_ROADMAP.md`](file:///C:/Users/ASUS/Desktop/TNTD_WORKSPACE/DOCUMENTATION/23_OVERHAUL_V2_EXECUTION_ROADMAP.md).
> - Các mục `TAB config sẵn sàng (chưa có TAB.jar)`, `"/tntd" MainMenu`, `ResourcePack validate_pack PASS` ở §2 không đồng nghĩa Pack đã hiển thị trên client hay TAB đã hoạt động thật.

> Vai trò: External Hostile Security Auditor, Release Engineer & QA Director.
> Ngày cập nhật (bản gốc Chặng 6–7): 2026-12-25 ~21:30 UTC+7 — **ĐÃ ĐÍNH CHÍNH V2 2026-12-26 00:36 UTC+7**. Baseline bất biến: `15_COMPREHENSIVE_AUDIT_READONLY\` (68 file, mtime 10:54:25 AM, **nguyên vẹn**, 34.5/100).
> Nhánh code: `PROJECTS\` nhánh `feat/p4-close-runtime-debt` (HEAD `2209955`). Mọi số liệu dưới đây từ lệnh thật; mục chưa chạy ghi `NOT TESTED` / `SKIPPED_RESOURCE_GUARD` — **cấm chấm khống**.

---

## 1. BẤT BIẾN & QUÉT PHÁ HOẠI TĨNH
| Kiểm tra | Kết quả thật |
|---|---|
| `15_COMPREHENSIVE_AUDIT_READONLY` | 68 file, mtime cuối 10:54:25 AM (không đổi) |
| Hash legacy `tntd_bridge_players.json` | `F71B382934D77656EC4C50314100EEC9BC670E69E8D25D6E131DC397B72DC574` (khớp) |
| Prod `PhongGuard-2.0.0.jar` | SHA-256 `9FB00051…9881` khớp `PLUGIN_LOCKFILE.csv` (chưa rebuild — chờ D8) |
| Secret/PII scan (`AIza`, `ghp_`, `glpat-`, `BEGIN PRIVATE KEY`, BCrypt, `rcon.password`, `192.168.`, `10.x`) | 0 hit sau khi sửa `PhongOps/config.yml` về `127.0.0.1` (Chặng 6) |
| File rủi ro trong Git (`.env/.db/.jar/.zip/.hprof/.key/.pem`) | 0 file |
| UTF-8 BOM trong `src` | 0 file |
| `TODO/FIXME/HACK` trong `src/main` | 0 |
| `System.out/err` trong `src/main` | 0 |
| `catch (Throwable/Exception ignored) {}` rỗng trong 10 module `src/main` | **189 → 0** (Chặng 7: thay bằng `Diag.debug(<file>, ignored)` có ngữ cảnh + throttle) |
| `Bukkit.createInventory` ngoài `MenuServiceImpl`/`core.gui` | **0** (Chặng 7: 10 GUI di trú sang MenuService; `ArchRulesTest.noDirectCreateInventoryOutsideMenuService` cấm cứng) |
| `BukkitObjectInputStream/OutputStream` trong code | 0 (ItemCodec v2) |
| `§l`/`&l` trong `src/main` | 0 (lint_lang PASS; `TextStyle.stripBold` là hợp lệ) |
| Tiến trình lạ | chỉ `javaw.exe PID 27248` (cũ, không đụng) |
| Ổ đĩa / RAM (cuối phiên) | C: ~27.8 GB trống (đã giải phóng), E: ~23 GB; RAM trống dao động 0.6–2.4 GB (máy chủ đang tải game khác) |

---

## 2. CHẶNG 7 — NHỮNG GÌ ĐÃ NỐI VÀO RUNTIME THẬT (commit `79cc143`, `d85bc7a`, `2209955`)

| Hạng mục | Code runtime (thật, có test) | Bằng chứng chạy thật |
|---|---|---|
| **7.1 Đồng bộ release** | 10 JAR rebuild từ nhánh `feat/p4-close-runtime-debt`; `SHA256SUMS.txt` sinh lại; 3 nơi khớp 100% (build / `RELEASES\P28_STAGING_READY` / `STAGING\P27_TEST_READY\plugins`) | 10/10 hash 64-hex khớp 3 nơi (`3way=True`); F3/F4 có trong JAR (`isFinite` tham chiếu; `127.0.0.1`) |
| **7.2 Kinh tế SQL** | `Database` schema **v8** thêm 10 bảng: `mailbox`, `balances`, `market_listings`, `daily_eco_caps`, `player_settings`, `events`, `feature_flags`, `eco_daily_metrics`, `ops_compensations`; `MailService`/`MailGui` (`/hopthu`, claim nguyên tử `WHERE claimed_at IS NULL`, Nhận tất cả theo ô trống túi); `MeritStore` lưu `balances('CD')`; `MarketSql` (`/cho` dùng bảng SQL, expire → mail, revertSold); `CraftStationGui` 4 tab (12 ô nguyên liệu, kho `craft_warehouse`, xác nhận HIGH ≥ +7 với `tntd:enh_pity`/`tntd:enh_ward`); `EcoMetricsJob` 00:00 giờ VN + `/ecoadmin reconcile [sync]`; placeholders `%tntd_lt%`, `%tntd_lt_short%`, `%tntd_cd%`; `/pay` chặn Công Đức | `MailServiceSqlTest` 3, `MarketSqlTest` 3, `EcoReconcileTest` 3, `EcoReconcileSyncTest` 1, `CraftStationGuiTest` 3, `EconomyFuzzer10kTest` PASS; smoke boot `p24_p28_c7_runtime4_20261225-211819.log`: `/ecoadmin reconcile sync` → `OK: đối soát 4 ví LT khớp 100% giữa balances và sổ cái ledger`; DB staging `schema=8, integrity=ok`, 15 bảng |
| **7.3 UI/UX runtime** | 10 GUI cũ di trú `MenuService`/`BaseScreen` (`MarketGui`, `MailGui`, `CraftStationGui`, `CoreMenu` → `/tntd` + `/menu`, `RpgGui`, `SkillGui`, `NpcGui`, `TradeService`, `RealmService` travel, `ConfirmGui`); `SettingsService` + `SettingsGui` (`/caidat`, SQL `player_settings`); `/trogiup` + override `/help` ẩn lệnh admin; `NotifyService` 4 mức; `CombatHudTask` ActionBar 40 ký tự tự ẩn 6s; chat listener `AsyncPlayerChatEvent` escape MiniMessage / 0 bold; sidebar ≤ 9 dòng; `ArchRulesTest` thêm 2 hard-rule (`createInventory`, `bot.helper`) | `ArchRulesTest` (4 test) PASS; `SettingsSqlTest`, `ChatFormatterSafetyTest` 3, `HelpVisibilityTest` 4 PASS; staging BlueMap `live-player-markers=false`, `hidden-game-modes [spectator, survival]`, `hide-sneaking=true`, `render-thread-count=1`; `TAB/config.yml` sẵn sàng (chưa có TAB.jar); `motd` bỏ bold |
| **7.4 AI runtime** | `PhongBotEngine` **async thuần** (0 `.get()`/`.join()` main-thread; executor 2–4 luồng, hàng đợi 20, quá tải → FAQ); `GeminiKeyManager` xoay key + backoff 429 + `/bot keys health` (fingerprint 4 ký tự); `RequestCoalescer`; `AnswerCache` LRU 500 TTL 6h; `KnowledgeIndex` BM25 từ `kb_generated.jsonl`; `AiCircuitBreaker`; `ResponseVerifier`; `OutputSafetyFilter`; `ActionSchemaValidator`; `NotificationSink` (`DiscordSrvSink`/`NoopNotificationSink`) thay JDA reflection; `ChatLoopGuard` ≤4 msg/phút/kênh; ghi `ai_audit_log` SQL; package `vn.tntd.bot.helper` | `BotRuntimeTest` 6 PASS (HTTP treo 600ms → trả <100ms + FAQ; 429 key#1→#2; 10 câu trùng → 1 mock call; LRU/TTL; BM25; loop guard/schema); boot log: `KnowledgeIndex BM25: 63 đoạn`, `PhongBot 1.0.0 bật — keys=1, action=10, KB=63, sink=noop`; `/phongadmin bot keys health` → `key#0 ***ocal (len=14) [ready]` (không lộ key); `ai_redteam.py` 50/50 missed=0 |
| **7.5 Sự kiện/máy chế biến/dọn nợ** | `CraftMachineGuard` (anvil, crafting, smithing, furnace, block-cook, hopper + hook động `CrafterCraftEvent`/`PrepareGrindstoneEvent` 1.21); `FeatureFlagService` (`/flag list|enable|disable`, SQL `feature_flags`); `EventCalendarService` (SQL `events`, giờ VN, chạy 1 lần/ngày, `/sukien`); `CompensationService` (`/phongadmin ops compensate` → `/hopthu`); `WorldIntegrityCheck` (difficulty + cờ WG vùng `tntd_spawn`); `p27_backup_verify.py`, `p27_rollback_rehearsal.ps1` | `WorldRuntimeServicesTest` 3 PASS; `CraftStationGuiTest` 3; `p27_rollback_rehearsal.ps1` PASS 5/5 trên temp; `p27_backup_verify.py` PASS; smoke boot: `CraftMachineGuard: đã đăng ký chặn Crafter/Grindstone (1.21)`, `[WorldIntegrity] OK: difficulty=2 và tntd_spawn đủ cờ`, `[SỰ KIỆN] Boss Hoa Quả Sơn bắt đầu`, `feature_flags` 6 cờ bật, `events` 5 dòng |
| **7.6 Kiểm định & đóng gói** | 10 JAR rebuild; `--rerun-tasks test` toàn bộ; smoke boot 3 lần (`p28_c7_runtime`, `runtime2`, `runtime4`); `RUN_TEST_INSTRUCTIONS.md` 20 bước cập nhật | Xem §3–§4 |

---

## 3. BẢNG ĐIỂM 12 HẠNG MỤC (theo trọng số `26_SCORECARD.md`)

| # | Hạng mục (trọng số) | Baseline | Chặng 3 | Chặng 6 | **Chặng 7** | Chênh (baseline→mới) | Bằng chứng cộng điểm | Còn chặn để đạt 100/100 |
|---:|---|---:|---:|---:|---:|---:|---|---|
| 1 | Kiến trúc & thiết kế (10) | 4.5 | 5.5 | 5.5 | **7.0** | +2.5 | Database v8 (15 bảng, writer đơn, 2D MIGRATIONS); 100% GUI qua `MenuService`/`BaseScreen` + ArchRules cấm cứng `createInventory`; gói `core.gui` (SettingsService/Gui, ConfirmModal, PlayerSettings); tách `vn.tntd.bot.helper` có ArchRules; ADR 0001–0006; SSOT `content/heroes` | Chưa monorepo Gradle composite; PhongGuard ngoài PROJECTS |
| 2 | Chất lượng Java code (10) | 3.5 | 6.0 | 6.5 | **7.5** | +4.0 | **198 test Phong* PASS (0 fail)**; `catch ignored` rỗng 189→0 (thay `Diag.debug` có ngữ cảnh); `ItemCodec` v2; `PhongBotEngine` async 0 blocking; ArchRules 4 hard-rule; 0 BOM / 0 TODO / 0 System.out | Chưa Checkstyle/SpotBugs/JaCoCo 85% |
| 3 | Plugin & tích hợp (10) | 4.0 | 4.5 | 4.5 | **5.0** | +1.0 | `PLUGIN_LOCKFILE.csv` 32 JAR; `softdepend:`; guard_res bỏ BOM; MythicMobs targeter 0 WARN; BlueMap hide config; TAB config sẵn sàng; DiscordSRV qua `NotificationSink`; CraftMachineGuard 1.21 hooks động | Chưa thay snapshot/beta (MythicMobs local, BetterModel snapshot, Quests 5.3.2); chưa PacketEvents; chờ D5 (BetonQuest/DiscordSRV/TAB jar) |
| 4 | Bảo mật (12) | 3.0 | 4.5 | 4.5 | **7.0** | +4.0 | Lockdown PreLogin; ConfirmGui perm trước consume token; economyFrozen; escape MiniMessage chat listener sống; `/trogiup`/`/help` ẩn lệnh admin; `bot.helper` cấm AdminRegistry/dispatchCommand; `CraftMachineGuard`; `ai_audit_log` trigger append-only đã ghi thật; 50 câu red-team 0 sót; 0 secret/PII | Chưa D1 (owner UUID/2FA/BCrypt/zero-OP); `online-mode=false`; rcon/secrets ACL; JAR PhongGuard chưa rebuild (D8); BlueMap HTTPS/WAF; AI API key thật (D9) |
| 5 | Hiệu năng & ổn định (10) | 3.5 | 5.0 | 5.0 | **6.5** | +3.0 | Database single-writer 16-thread; backup async + VACUUM INTO + fault injection; smoke boot 0 SEVERE 10/10 module, TPS 19.52 / MSPT 4.34ms sau warmup, heap 77–79%; ResourcePack RAM cache; `/ecoadmin reconcile` chạy async | **Chưa spark/30-bot** (`SKIPPED_RESOURCE_GUARD`: RAM 0.6–2.4 GB < 2.5 GB); chưa Aikar/Chunky; chưa Perf Diff Gate |
| 6 | Gameplay / RPG (10) | 3.5 | 5.0 | 5.5 | **7.0** | +3.5 | SSOT 10×40 + `HeroBalanceMathTest` 3; XpCarry/HeroItems/WeaponMode/QuestClaim/EnhancePity tests; 5 boss YAML staging; CraftStationGui 4 tab + ConfirmModal HIGH ≥ +7 + pity/ward; EventCalendar/FeatureFlags/WorldIntegrity live; 10 GUI dùng chung MenuService | Chưa playtest người thật; HeroSelectGui runtime/5 boss mới First-Kill/Quest Hồi 1/Bazaar/Auction/SeasonPass chưa dựng; friendly-fire cần 2 client |
| 7 | World & map (10) | 2.0 | 2.5 | 2.5 | **3.5** | +1.5 | Node Interaction + Transformation tests; WorldIntegrityLogicTest 3 + `WorldIntegrityCheck` live OK `difficulty=2` + đủ cờ `tntd_spawn`; 3 cờ WG staging | Chưa D4 (schematic P25); 10/11 khu vực chưa xây; chưa client |
| 8 | UI/UX & thẩm mỹ (8) | 2.5 | 4.0 | 4.5 | **6.5** | +4.0 | Pack 60.8 KB PASS validate (200 entries, format 75); `/caidat` SettingsGui (SQL), `/trogiup` + `/help`, `/tntd` MainMenu; NotifyService 4 mức; CombatHudTask 40 ký tự/6s; sidebar ≤9 dòng; chat listener escape/0 bold; BlueMap hide+1 thread; TAB config; `lint_lang` PASS | **Chưa ảnh client 1.21.11 24/24**; pack chưa test trong game; chưa font bitmap Việt |
| 9 | Kinh tế & progression (5) | 1.5 | 4.0 | 4.0 | **4.5** | +3.0 | `MailServiceSqlTest` 3, `MarketSqlTest` 3, `EcoReconcileTest` 3, `EcoReconcileSyncTest` 1, `EconomyFuzzer10kTest`, `CurrencyFormatTest`; `MailGui`/`MarketGui`/`CraftStationGui` runtime; `/pay` chặn CĐ; placeholders LT/CD; EcoMetricsJob 00:00 VN + reconcile live OK 4 ví | Bazaar/Auction/SeasonPass/Giftcode/BankNote runtime chưa dựng; fuzzer chưa gồm các service SQL mới; chưa test 2 client đua mua |
| 10 | AI & tự động hóa (5) | 2.0 | 3.5 | 3.5 | **4.5** | +2.5 | `BotRuntimeTest` 6 (HTTP treo không block, 429 xoay key, 10→1 coalesce, LRU/TTL, BM25, loop guard); `PhongBotEngine` async; KB 63 đoạn nạp live; NotificationSink (0 JDA reflection); ai_audit_log ghi thật; `ai_redteam.py` 50 câu 0 sót | **Chưa gọi API key thật** (D9); chưa golden eval LLM thật; DiscordSRV chưa có jar |
| 11 | QA & kiểm thử (5) | 2.0 | 5.0 | 5.5 | **7.0** | +5.0 | **198 test Phong* PASS 0 fail (54 suite; tổng 56/210 gồm 11 legacy TntdBackup)**; ArchRules; fault injection + migrate dryrun + web validator + ai_redteam 50 + validate_pack + lint_lang + preflight + backup_verify + rollback rehearsal đều PASS; smoke boot 3 lần Chặng 7 (0 SEVERE); EXPLOIT_CHECKLIST 20 mục; spark `SKIPPED_RESOURCE_GUARD` trung thực | Chưa GitHub Actions chạy thật; chưa MockBukkit; chưa bot integration mineflayer 10 kịch bản (chờ D7); chưa ảnh client; EXPLOIT runtime NOT TESTED |
| 12 | Documentation & vận hành (5) | 2.5 | 4.0 | 4.5 | **6.0** | +3.5 | 16/17/18 tracker+report; ADR 0001–0006; 08_OPERATIONS; `RUN_TEST_INSTRUCTIONS.md` 20 bước cập nhật; VISUAL_QA_MATRIX; GLOSSARY; DISCORD_BLUEPRINT; `P29_SPARK_BENCHMARK`; `perf_baseline.json`; tntd-web 9 trang + validator; backup verify + rollback rehearsal | Chưa offsite 3-2-1; chưa Restore Drill trên dữ liệu thật; chưa website deploy; chưa SBOM; README chính chưa cập nhật |
| **TỔNG** | | **34.5** | **53.5** | **58.0** | **72.0 (HỦY — backend-only)** | *Sản phẩm thật: **1.0/100** sau playtest 22:36–22:57* | 198 test Phong* PASS, smoke boot 0 SEVERE, reconcile live OK, 10 GUI MenuService, AI async | **BỊ BÁC BỎ (REJECTED 1/100)** — xem đính chính V2 & Gate A–E |

> Ghi chú trung thực (cập nhật V2): Con số `72.0/100` ở trên **chỉ đúng với unit test backend**, bị bác bỏ hoàn toàn khi chủ test thực tế trong game (`22:36–22:57`): mọi NPC crash `AIOOBE` do `NpcGui.java:47` (`a[5]`), chữ Việt vỡ IPA small-caps, `resource-pack=` trống, thiếu `TAB.jar`, `VfxService` 22 hạt `DUST`, không click-combo, datapack `mcs` lỗi. Từ nay chỉ chấm lại theo **Gate A–E** với ảnh/clip client thật.

---

## 4. MA TRẬN `ISSUE-001..ISSUE-020`

| Issue | Chặng 6 | Chặng 7 | Ghi chú |
|---|---|---|---|
| 001 Trade escrow | FIXED_TESTED_UNIT | FIXED_TESTED_UNIT | + Fuzzer 10k PASS; TradeService chuyển MenuService |
| 002 WeaponMode | FIXED_TESTED_UNIT | FIXED_TESTED_UNIT | 6 test |
| 003 Rollback kép | FIXED_TESTED_UNIT | FIXED_TESTED_UNIT | 2 + LedgerAppendOnly 3 |
| 004 XP carry | FIXED_TESTED_UNIT | FIXED_TESTED_UNIT | 6 test |
| 005 Stale ItemMeta | FIXED_TESTED_UNIT | FIXED_TESTED_UNIT | 3 chỗ vá + MetaOrderHelperTest |
| 006 Quest claim | FIXED_TESTED_UNIT | FIXED_TESTED_UNIT | 5 test |
| 007 Node Interaction | PATCHED_NEEDS_CLIENT | PATCHED_NEEDS_CLIENT | 2 test |
| 008 Backup | FIXED_TESTED_UNIT | FIXED_TESTED_UNIT | 4 test + fault injection + backup_verify/rollback rehearsal |
| 009 Lockdown bypass | PATCHED_NEEDS_CLIENT | PATCHED_NEEDS_CLIENT | RunGuardTests 2 PASS; JAR prod chờ D8 |
| 010 Database race | FIXED_TESTED_UNIT | FIXED_TESTED_UNIT | 5 test 16-thread |
| 011 Owner/2FA | BLOCKED_OWNER | BLOCKED_OWNER | D1 |
| 012 Difficulty/WG | PATCHED_NEEDS_CLIENT | PATCHED_NEEDS_CLIENT | `WorldIntegrityCheck` live OK `difficulty=2` + đủ cờ |
| 013 Ổ C: | BLOCKED_OWNER | BLOCKED_OWNER | C: ~27.8 GB sau phiên (D2) |
| 014 40 skill friendly-fire | PATCHED_NEEDS_CLIENT | PATCHED_NEEDS_CLIENT | targeter `@EntitiesNearby{r;target=monsters}` boot 0 WARN; chưa test 2 bot |
| 015 PhongBot | FIXED_TESTED_UNIT (một phần) | **FIXED_TESTED_UNIT** | `PhongBotEngine` async 0 block + key rotation + coalescer + cache + KB + audit + NotificationSink + loop guard; chưa API key thật |
| 016 Market custom/NIL_UUID | FIXED_TESTED_UNIT | **FIXED_TESTED_UNIT** | 3 test + `MarketSql` bảng SQL thật + migrate dryrun PASS |
| 017 KEY_UUID/Crafter | FIXED_TESTED_UNIT (một phần) | **FIXED_TESTED_UNIT** | 4 test + `CraftMachineGuard` anvil/smithing/furnace/hopper/Crafter hook |
| 018 Boss HP/alert | FIXED_TESTED_UNIT (một phần) | FIXED_TESTED_UNIT (một phần) | 3 test; fixHp loại AFK; chưa test trong game |
| 019 ResourcePack | FIXED_TESTED_UNIT | FIXED_TESTED_UNIT | 4 test + validate_pack PASS |
| 020 UI/bold/GUI | FIXED_TESTED_UNIT (một phần) | **FIXED_TESTED_UNIT** | 10 GUI MenuService + ArchRules hard-ban createInventory; `/caidat` `/trogiup` `/tntd`; chat listener; 0 bold |

**Thống kê:** `FIXED_TESTED_UNIT` = 13 (001–006, 008, 010, 015–017, 019–020); một phần = 1 (018); `PATCHED_NEEDS_CLIENT` = 4 (007, 009, 012, 014); `BLOCKED_OWNER` = 2 (011, 013); `OPEN` = 0 (tổng 20). Chưa có ISSUE nào `FIXED_TESTED_STAGING` (chưa chạy 20 bước trong game).

**IDEA đã chạm (có code/test thật): ~82/1.000 (8.2%)** — P0: 36/101 (35.6%), P1: 34/288 (11.8%), P2: 11/363 (3.0%), P3: 1/248 (0.4%). Hoàn toàn đầy đủ: ~22; một phần: ~60.

---

## 5. KIỂM THỬ & LỆNH THẬT (Chặng 7)
| Lệnh / bộ | Kết quả thật |
|---|---|
| Gradle `test --rerun-tasks` 10 module | **198 test Phong* PASS / 0 FAIL** (54 suite); tổng gồm legacy TntdBackup = 56 suite / 210 test; 2 lần đầu chạy dính lỗi native memory do máy hết RAM (`mmap failed`), chạy lại với `-Dorg.gradle.jvmargs="-Xmx448m -XX:MaxMetaspaceSize=224m -XX:+UseSerialGC" --no-daemon --max-workers=1` → PASS toàn bộ |
| Danh sách suite mới | `MailServiceSqlTest` 3, `MarketSqlTest` 3, `EcoReconcileTest` 3, `EcoReconcileSyncTest` 1, `CraftStationGuiTest` 3, `BotRuntimeTest` 6, `SettingsSqlTest` 1, `ChatFormatterSafetyTest` 3, `HelpVisibilityTest` 4, `WorldRuntimeServicesTest` 3 |
| `ArchRulesTest` | 4 test PASS: `noForbiddenLegacyApis`, `noDefaultBoldCodes`, **`noDirectCreateInventoryOutsideMenuService`**, **`botHelperCannotImportAdminRegistryOrDispatchCommand`** |
| `ai_redteam.py` | PASS — kb_rows=63 golden=10 attacks=50 missed=0 |
| `validate_pack.py` | PASS — 23 entries, pack_format 75, namespace tntd, 0 vanilla override |
| `lint_lang.py` | PASS — 0 bold mặc định trong `src/main` |
| `p27_fault_injection.py` | PASS — trade_escrow recovery + rollback rehearsal |
| `p27_migrate_dryrun.py` | PASS — market_listings=2, mail_entries=1, match=True |
| `p29_web_validator.py` | PASS — 9 trang, headers ok, 0 broken link/cookie/secret |
| `seed_fake_db.py` | PASS |
| `p27_backup_verify.py` + `p27_rollback_rehearsal.ps1` | PASS (trên thư mục tạm; 5/5 mục rehearsal PASS) |
| `preflight.py` | PASS — cổng/DB/audit intact |
| Smoke boot staging `p24_p28_c7_runtime4_20261225-211819.log` | **BOOTED True EXIT 0**, Done 166.2s (máy tải), 10/10 module; `SEVERE=0 NoSuchMethod=0 ClassNotFound=0 targeterWARN=0`; `/ecoadmin reconcile sync` → `OK: đối soát 4 ví LT khớp 100%`; `/phongadmin world integrity` → `OK: difficulty=2 và tntd_spawn đủ cờ`; `/phongadmin bot keys health` → fingerprint `***ocal (len=14) [ready]`; `PhongCore DB migrated to schema_version 8`; `integrity_check=ok`, 15 bảng |
| Smoke boot phụ `p24_p28_c7_runtime_20261225-205603.log` | BOOTED True EXIT 0, Done 98.8s; `reconcile` phát hiện 4 ví lệch (dữ liệu ledger cũ trước Chặng 7) → đã bổ sung lệnh `reconcile sync`; `WorldIntegrity` lúc đó báo sai do reflection WorldGuard → đã sửa đọc qua `BukkitAdapter.adapt(World)` |
| Spark / 30-bot | `SKIPPED_RESOURCE_GUARD` — RAM trống 0.59–2.41 GB (< 2.5 GB), C: đã giải phóng ~27.8 GB |
| 20 bước EXPLOIT runtime / 24 ảnh client / API key thật | `NOT TESTED` |

---

## 6. 10 JAR & SHA-256 (3 nơi khớp — `RELEASES\P28_STAGING_READY\SHA256SUMS.txt`)
| JAR | SHA-256 (12 ký tự đầu) |
|---|---|
| PhongCore-2.0.0.jar | `4397d7ab47c0` |
| PhongEconomy-1.0.0.jar | `90a66aef5270` |
| PhongRpg-2.0.0.jar | `3a9ec63f0b8e` |
| PhongSkills-1.0.0.jar | `3e37609fffc0` |
| PhongCraft-1.0.0.jar | `6912c597521b` |
| PhongWorld-1.0.0.jar | `61194715ade9` |
| PhongOps-1.0.0.jar | `41600e849895` |
| PhongBot-1.0.0.jar | `c54f0c350a88` |
| PhongNpc-1.0.0.jar | `58c541c88643` |
| PhongBoss-1.0.0.jar | `5f3662838b2d` |

---

## 7. CẨM NANG ALPHA → BETA → PUBLIC 1.0 (1 trang)
| Giai đoạn | Cửa kiểm duyệt bắt buộc | Chờ quyết định |
|---|---|---|
| **Alpha (nội bộ, 2–5 người)** | Chạy 20 bước `RUN_TEST_INSTRUCTIONS.md` trên staging 25578; chụp 24 ảnh `VISUAL_QA_MATRIX.md`; chạy bot 5–10 (khi RAM ≥ 2.5–4 GB); vá mọi lỗi runtime phát hiện | D7 (bật staging test), D8 (source guard), D1 (owner) |
| **Beta (10–30 người, whitelist)** | `spark` 20–30 bot đạt TPS ≥ 19.5/MSPT p95 ≤ 35ms; `ai_redteam` + golden 50 câu với key thật; phục hồi sau crash / restore drill < 30 phút; 0 `SEVERE` log | D2 (ổ đĩa), D3 (hosting), D9 (key AI), D6 (PID 27248) |
| **Public 1.0** | 12/12 Go-Live Security Gate (owner UUID, 2FA/BCrypt, rcon off, secrets ACL, BlueMap HTTPS/WAF, offsite 3-2-1); 20/20 Exploit Checklist PASS staging; 11 khu vực map mỹ thuật có license rõ (D4); 5 boss + Hồi 1 quest chạy thật; re-audit độc lập lần 3 | D4 (schematic/legacy), D5 (plugin nền tảng), D10 |

**1 lệnh bật staging:** `python SCRIPTS\p24_server_runner.py --srv STAGING\P27_TEST_READY --tag p27_manual --cmds "phongadmin status||phongadmin ops health||ecoadmin reconcile||phongadmin world integrity" --boot-timeout 300 --xmx 1.5G --xms 768m` (hoặc `java -Xms1G -Xmx2G -jar paper-1.21.11-133.jar nogui` trong thư mục staging). Client 1.21.11 → `127.0.0.1:25578`; checklist 15 phút: `STAGING\P27_TEST_READY\RUN_TEST_INSTRUCTIONS.md` (20 bước) + chụp 24 ảnh theo `VISUAL_QA_MATRIX.md`.
