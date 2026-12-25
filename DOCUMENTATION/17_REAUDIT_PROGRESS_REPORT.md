# 17. BÁO CÁO TÁI KIỂM ĐỊNH TIẾN ĐỘ (RE-AUDIT PROGRESS REPORT) — TNTD (A_PhongVN)

> Vai trò: QA Director & Independent Security Auditor.
> Thời điểm: 2026-12-25 (UTC+7). Đối chiếu baseline BẤT BIẾN: `DOCUMENTATION\15_COMPREHENSIVE_AUDIT_READONLY\` (34.5/100 — NO-GO, tiềm năng 86.0/100).
> Nguyên tắc: CHỈ tăng điểm khi có bằng chứng lệnh/test thật; mọi thứ chưa chạy staging/client/benchmark thật đều ghi `NOT TESTED` và bị trừ điểm.

---

## 1. BẰNG CHỨNG KỸ THUẬT ĐÃ CHẠY THẬT (2026-12-25 ~13:35 UTC+7)

| Hạng mục kiểm tra | Lệnh / Cách kiểm | Kết quả thật |
|---|---|---|
| Git status / nhánh / commit | `git status --short`, `git branch -a`, `git log --oneline main` | `main` sạch (0 file dirty); **17 commit** (1 baseline `b80636a` + 15 task S1–S15 + 1 re-audit fix `7299c1c`); **16 nhánh** `sprint-p0/S1..S16`; tổng **172 file** trong `main` |
| Secret / file rủi ro trong commit | `git ls-tree -r --name-only main` lọc SECRET/.env/.db/.hprof/key/token; `git grep` mẫu api_key/password/rcon/secret | **0 file rủi ro**; chỉ có 1 literal giả lập `password=abc123` trong `AiSafetyLogicTest` (vector test redact, không phải secret thật) |
| Audit baseline nguyên vẹn | `Get-ChildItem 15_COMPREHENSIVE_AUDIT_READONLY -Recurse` | **68 file**, `LastWriteTime` mới nhất **10:54:25 AM** (trước phiên làm việc — **không bị sửa**) |
| Chạy lại toàn bộ test Gradle | `gradle --offline test --rerun-tasks` cho PhongCore (4 subproject) + 8 module Phong* | **26 test suite / 123 test — 0 FAIL, 0 ERROR** (xem §1.1) |
| Test PhongGuard lockdown (nguồn ngoài Gradle) | `javac` jdk-25 exit 0; `java vn.tntd.guard.RunGuardTests` | **PASS 2/2** |
| SQLite contention / fuzzer | `DatabaseConcurrencyTest` (16 thread × 500 ops + 10 thread × 1000 put + shutdown drain + `PRAGMA integrity_check`); `TradeEscrowTest.concurrentRollbackReleaseRace` (200 vòng × 4 thread) | **PASS** (trong 123 test). Fuzzer 10.000 ops đầy đủ (IDEA-0720) **NOT DONE** — mới chạy 200 vòng đồng thời |
| `validate_pack.py`, `lint_lang.py`, `build_kb.py`, CI GitHub Actions, gitleaks | Kiểm tra tồn tại file | **TẤT CẢ: KHÔNG TỒN TẠI** (NOT IMPLEMENTED). `SCRIPTS\` chỉ có `p27_preflight.py`, `p27_plugin_lockfile.py`, `p27_verify_claims.py`, `p27_strip_bold.py`, `RunGuardTests.java` |
| Production `SERVER_PAPER` | Hash JAR, mtime DB, `Get-CimInstance Win32_Process`, `Get-NetTCPConnection`, `Win32_LogicalDisk` | `PhongGuard-2.0.0.jar` SHA-256 `9FB0005131…9881` **khớp `PLUGIN_LOCKFILE.csv`** (không rebuild/deploy); `phong.db` 40,960 B mtime 11:08:51 AM (không đổi); **javaw.exe PID 27248** vẫn tồn tại (không kill); **0 cổng LISTEN** 25565/25577/8123; **C: còn 18.03 GB** / 274.46 GB; **E: 18.85 GB** / 200.88 GB |
| Hash legacy bảo toàn | `Get-FileHash` `tntd_bridge_players.json` | `F71B382934D77656EC4C50314100EEC9BC670E69E8D25D6E131DC397B72DC574` — **khớp** |
| Lockfile plugin | `python SCRIPTS\p27_plugin_lockfile.py` | `DOCUMENTATION\PLUGIN_LOCKFILE.csv` — **32 JAR** SHA-256 |
| Preflight | `python SCRIPTS\p27_preflight.py` | DB ok, 21 thư mục backup, Git True, Audit intact True, disk WARN (<20 GB) |

### 1.1 Danh sách test suite (chạy lại thật, 0 fail)
| Module | Test class | Số test | Kết quả |
|---|---|---:|---|
| PhongCore | `DatabaseConcurrencyTest` | 5 | PASS |
| PhongCore | `RollbackIdempotentTest` | 2 | PASS |
| PhongCore | `TextStyleTest`, `TextStyleS12Test`, `VersionParseTest` | 6+2+1 | PASS |
| PhongEconomy | `TradeEscrowTest` (gồm regression 0-tiền từ S16) | 6 | PASS |
| PhongEconomy | `MarketProtectLogicTest`, `EconomyMathTest` | 3+5 | PASS |
| PhongRpg | `XpCarryLogicTest`, `HeroItemsLogicTest`, `ProgressionMathTest` | 6+5+9 | PASS |
| PhongSkills | `WeaponModeLogicTest`, `SkillMathTest` | 6+7 | PASS |
| PhongWorld | `QuestClaimLogicTest`, `NodeHitboxLogicTest`, `WorldMathTest` | 5+2+4 | PASS |
| PhongOps | `BackupLogicTest`, `ResourcePackLogicTest`, `OpsMathTest` | 4+4+3 | PASS |
| PhongBot | `BotSecurityLogicTest`, `AiSafetyLogicTest`, `PhongBotTest` | 4+6+5 | PASS |
| PhongCraft | `CraftLogicTest`, `EnhanceMathTest` | 2+5 | PASS |
| PhongBoss | `BossMathTest` | 5 | PASS |
| TntdBackup (legacy) | `BackupEngineTest` | 11 | PASS |
| Khác | `RunGuardTests` (runner thủ công PhongGuard) | 2 | PASS |
| **TỔNG** | | **123 (Gradle) + 2 (runner) = 125** | **0 FAIL** |

---

## 2. TỰ SOI CODE — PHÁT HIỆN & XỬ LÝ TRONG PHIÊN RE-AUDIT

### 2.1 Lỗi phát hiện & đã vá ngay (commit `7299c1c`, S16)
| # | Vị trí | Mô tả lỗi | Mức | Trạng thái |
|---|---|---|---|---|
| F1 | `PhongEconomy/TradeService.java` (commit S2) | Tôi gọi `if (moneyA > 0 && !debit(A))` — khi A góp 0 tiền thì `debitedA=false`, khiến `debit(B)` từ chối (`!debitedA`) → **regression giao dịch tiền 1 phía hỏng**. Đã bỏ điều kiện `moneyA > 0` để luôn gọi `debit` đánh dấu trạng thái; thêm test `zeroMoneySideStillAllowsOtherSideToDebitAndRelease` | Cao | **ĐÃ VÁ + TEST PASS** |
| F2 | `PhongCraft/CraftItems.makeMaterial` | Vẫn gắn `KEY_UUID` ngẫu nhiên cho từng stack nguyên liệu (ISSUE-017 chưa triệt để — S14 chỉ vá `XpPill`) → phá stack | Cao | **ĐÃ VÁ** (bỏ KEY_UUID khỏi makeMaterial; giữ cho vũ khí tagWeapon/setEnhance) |

### 2.2 Lỗi tồn đọng (CHƯA vá — ghi trung thực để chấm điểm)
| # | Vị trí | Mô tả | Mức | ISSUE |
|---|---|---|---|---|
| O1 | `PhongRpg/HeroItems.java` `make()`, `PhongSkillsPlugin.linhBai()`, `PhongSkills/WeaponModeService.makeWeapon()` | **Stale `ItemMeta`:** lấy `meta = it.getItemMeta()` → gọi `adapter.setItemDisplayName/Lore` (ghi meta tạm) → cuối cùng `it.setItemMeta(meta cũ)` ghi đè lại → **mất tên & lore** trên Linh Bài/vũ khí. S5 mới vá việc ghi đè ô 0..3, chưa vá thứ tự meta | Cao | ISSUE-005 (một phần) |
| O2 | `PhongBot/PhongBotPlugin.handleQuestion` | Đã thêm `GeminiProvider.askAsync` nhưng **chưa nối** vào `handleQuestion` → HTTP Gemini 12s vẫn gọi sync (`provider.ask`) trên luồng xử lý lệnh → block main thread | Cao | ISSUE-015 (một phần) |
| O3 | `PhongBot/DiscordBridge` | Reflection JDA hỏng chưa sửa | Trung bình | ISSUE-015 |
| O4 | `PhongSkills` 40 skill YAML / `MythicMobs` | Chưa sửa target đồng minh | Trung bình | ISSUE-014 |
| O5 | `PhongBoss/BossService` | Chưa sửa HP cap 5× / stop kill lịch tuần / alert spam | Trung bình | ISSUE-018 |
| O6 | 9 GUI (`RpgGui`, `MarketService`, `SkillGui`, `NpcGui`…) | Vẫn bỏ qua `MenuServiceImpl` (chỉ `RpgGui` sửa confirm=true; các GUI chưa gom) | Trung bình | ISSUE-020 |
| O7 | `PhongEconomy/EconomyStore` | Blob `NIL_UUID` JSON chưa tách bảng / chưa có migration dry-run | Trung bình | ISSUE-016 |
| O8 | Các `plugin.yml` trong `PROJECTS\Phong*` | Phần lớn vẫn `api-version: '1.16'` (chỉ `guard_res` lên 1.21) | Thấp | — |
| O9 | `PhongOps/PhongOpsPlugin` + nhiều module | Còn ~nhiều `catch (Throwable ignored)` cũ (Database 6, WeaponMode 7 — phần lớn cũ từ baseline) | Thấp | CQ audit |
| O10 | `SERVER_PAPER\src\main\java\vn\tntd\guard\*` | S15 sửa **file nguồn** và `SERVER_PAPER\build\guard_res\plugin.yml` (không sửa JAR/DB/world, JAR prod vẫn hash cũ, chưa rebuild/deploy). Cần lưu ý quy trình: đây là ngoài `PROJECTS\`, chưa có test staging; nếu chủ muốn hoàn tác dùng `BACKUPS\P24_M1M2_20261225-001756\PRE\src\main\java\vn\tntd\guard\PhongGuard.java` + bản `GuardListener.java` gốc | Quy trình | Ghi chú minh bạch |

---

## 3. BẢNG ĐIỂM 12 HẠNG MỤC (đối chiếu `26_SCORECARD.md`)

| # | Hạng mục | Trọng số | Điểm gốc (25/12) | Điểm mới (re-audit) | Chênh | Bằng chứng xác thực | Còn thiếu để lên 100% hạng mục |
|---:|---|---:|---:|---:|---:|---|---|
| 1 | Kiến trúc & thiết kế | 10 | 4.5 | **5.5** | +1.0 | `PROJECTS\.git` 17 commit/16 nhánh, 1 task=1 nhánh, `DOCUMENTATION\16_REMEDIATION_TRACKER.md`, `CLINE_TASK_TEMPLATE.md`; tách logic thuần khỏi Bukkit | Chưa monorepo Gradle gộp (`settings.gradle` chung), chưa ArchUnit/ForbiddenApis (IDEA-0977), chưa ADR đầy đủ, PhongGuard vẫn ngoài `PROJECTS\`, chưa gộp 9 GUI MenuService |
| 2 | Chất lượng Java code | 10 | 3.5 | **5.5** | +2.0 | Đã vá logic + unit test ISSUE-001,002,003,004,006,007,008,010,016,017,019 (một phần 005,020); 123 test PASS; S16 vá 2 lỗi re-audit | O1 stale ItemMeta (ISSUE-005), O2 PhongBot async chưa nối, O3 DiscordBridge, ISSUE-014/018; còn `catch ignored`; api-version 1.16; chưa SpotBugs/Checkstyle/coverage ≥85% |
| 3 | Plugin & tích hợp | 10 | 4.0 | **4.5** | +0.5 | `PLUGIN_LOCKFILE.csv` 32 JAR SHA-256; `PhongBot/plugin.yml` sửa `softdepend:`; `guard_res/plugin.yml` bỏ BOM | Chưa thay/loại snapshot-beta (MythicMobs/BetterModel/Quests); chưa cài PacketEvents standalone; chưa cài BetonQuest/DiscordSRV/FancyNpcs (chờ D5); chưa kiểm xung đột lệnh runtime |
| 4 | Bảo mật | 12 | 3.0 | **4.5** | +1.5 | `GuardLockdownLogic` + PreLogin + không ghi knownNames + 2 test PASS (`RunGuardTests`); ConfirmGui kiểm `canApproveConfirm` trước consume; `BotSecurityLogicTest` 4 PASS; `AiSafetyLogicTest` 6 PASS; `.gitignore` không chứa SECRETS; secret scan 0 | Owner UUID/Zero-OP/2FA/BCrypt (chờ D1); online-mode=false; rcon/management-secret/secrets ACL (D1/D6); jar PhongGuard chưa rebuild/deploy; BlueMap HTTPS/WAF; gitleaks CI; red-team AI thật |
| 5 | Hiệu năng & ổn định | 10 | 3.5 | **4.5** | +1.0 | `DatabaseConcurrencyTest` 5 PASS (16 thread, shutdown drain, integrity_check); backup async + VACUUM INTO (`BackupLogicTest` 4 PASS); ResourcePack RAM cache | Chưa `spark` benchmark 10/30 bot; chưa Aikar flags/Chunky pregen; C: chỉ 18.03 GB (<20); chưa Perf Diff Gate (IDEA-0964); PhongBot HTTP sync còn (O2) |
| 6 | Gameplay / RPG | 10 | 3.5 | **4.5** | +1.0 | `XpCarryLogicTest` 6, `HeroItemsLogicTest` 5, `WeaponModeLogicTest` 6, `QuestClaimLogicTest` 5 PASS | Chưa playtest người thật; chưa sửa ISSUE-014 (40 skill YAML) / ISSUE-018 (Boss); chưa Race/Talent/Set đồ/Bestiary; chưa xác minh world Difficulty 0 (level.dat) |
| 7 | World & map | 10 | 2.0 | **2.5** | +0.5 | `NodeHitboxLogicTest` 2 PASS + code `Interaction` hitbox + `setTransformation` trong `RealmWorldService.java` | Chưa kiểm client 1.21.11; chưa D4 (schematic P25 license); 10/11 khu vực chưa xây; WorldGuard flags chưa chạy lại; `NodeHitboxLogic` chỉ test luật thuần, chưa test spawn thật |
| 8 | UI/UX & thẩm mỹ | 8 | 2.5 | **3.5** | +1.0 | `ResourcePackLogicTest` 4 PASS (pack_format 75, min/max, namespace tntd, không đè vanilla); `TextStyleS12Test` 2 PASS (`stripAccents đ`, `stripBold`); gỡ 60 `§l/&l` 27 file | Chưa ảnh client 1.21.11; chưa 9 GUI MenuService; chưa font bitmap Việt (IDEA-0765)/fallback (0776); ResourcePack thật chưa build lại/deploy; chưa Visual QA 24/24 |
| 9 | Kinh tế & progression | 5 | 1.5 | **3.0** | +1.5 | `TradeEscrowTest` 6 PASS (gồm race 200 vòng Δ=0, 0-tiền S16); `RollbackIdempotentTest` 2 PASS; `MarketProtectLogicTest` 3 PASS | Chưa fuzzer 10.000 ops đầy đủ (IDEA-0720); chưa migration NIL_UUID (O7); chưa sổ cái append-only trigger; chưa Dual Currency/thuế Bazaar; chưa chạy staging; chưa deploy JAR |
| 10 | AI & tự động hóa | 5 | 2.0 | **2.5** | +0.5 | `AiSafetyLogicTest` 6 PASS (JSON schema, context budgeter, child-safe, redact, dry-run diff); `GeminiProvider.askAsync` thêm | Chưa nối async vào `handleQuestion` (O2); chưa test API key thật; chưa DiscordBridge (O3); chưa RAG `build_kb.py`; chưa circuit breaker/retry đầy đủ; chưa ai_audit_log DB |
| 11 | QA & kiểm thử | 5 | 2.0 | **3.5** | +1.5 | 123 test Gradle + 2 runner PASS (0 fail); `EXPLOIT_CHECKLIST.md` 20 mục (cột staging NOT TESTED); `p27_preflight.py`; `PLUGIN_LOCKFILE.csv`; `GO_LIVE_SECURITY_GATE.md` | Chưa GitHub Actions CI (IDEA-0961); chưa MockBukkit; chưa staging/bot/30 bot; chưa spark; chưa ảnh client; chưa Chaos tests; chưa Restore Drill thực nghiệm; thiếu `validate_pack.py`/`lint_lang.py` |
| 12 | Documentation & vận hành | 5 | 2.5 | **3.5** | +1.0 | `DOCUMENTATION\08_OPERATIONS\`: INDEX_CURRENT_TRUTH, EMERGENCY_RUNBOOKS (5), MODERATION_GUIDE, CRISIS_COMMS, DISASTER_REBUILD_FROM_ZERO, MC_UPGRADE_PLAYBOOK, CLINE_TASK_TEMPLATE; `DECISIONS_NEEDED_FROM_OWNER.md`; `16_REMEDIATION_TRACKER.md`; `17_REAUDIT_PROGRESS_REPORT.md` | Chưa backup offsite 3-2-1 thật; chưa README/P22 cập nhật; chưa website/Discord; chưa ASSET_LICENSE_LEDGER; chưa SBOM; chưa ảnh/link chéo từ README chính |
| **TỔNG** | | **100** | **34.5** | **47.5** | **+13.0** | **Vẫn KHÔNG ĐẠT (0–59) — chưa đủ điều kiện mở công khai** | Cần D1–D7 + staging/client/benchmark thật + deploy JAR |

> Ghi chú trung thực: 47.5/100 phản ánh tiến bộ **tầng mã nguồn + unit test + tài liệu**; chưa có bằng chứng runtime server/bot/người chơi thật nên không thể cho điểm cao hơn.

---

## 4. TIẾN ĐỘ `ISSUE-001..ISSUE-020`

| Issue | Tiêu đề ngắn | Trạng thái | Bằng chứng / Ghi chú |
|---|---|---|---|
| ISSUE-001 | Trade escrow in tiền | **PATCHED_NEEDS_STAGING** | `TradeEscrowLogic` + `TradeEscrowTest` 6 PASS (gồm S16); chưa deploy/chạy staging |
| ISSUE-002 | WeaponMode dupe hotbar | **PATCHED_NEEDS_STAGING** | `WeaponModeService` + `WeaponModeLogicTest` 6 PASS; chưa chạy bot |
| ISSUE-003 | Rollback kép | **PATCHED_NEEDS_STAGING** | `Database.ledgerReasonExistsSync` + `RollbackIdempotentTest` 2 PASS |
| ISSUE-004 | Cộng đôi XP carry | **PATCHED_NEEDS_STAGING** | `XpCarryLogic` + `XpCarryLogicTest` 6 PASS |
| ISSUE-005 | Stale ItemMeta / ghi đè 0..3 | **PARTIAL (OPEN O1)** | Đã vá ghi đè slot 0..3 (`HeroItemsLogicTest` 5 PASS); **chưa vá stale meta** ở `HeroItems.make`, `PhongSkillsPlugin.linhBai`, `WeaponModeService.makeWeapon` |
| ISSUE-006 | Quest 300 LT/ngày | **PATCHED_NEEDS_STAGING** | `QuestClaimLogic` + `QuestClaimLogicTest` 5 PASS |
| ISSUE-007 | Resource node không click | **PATCHED_NEEDS_STAGING** | `RealmWorldService` `Interaction` + `setTransformation`; `NodeHitboxLogicTest` 2 PASS; chưa client |
| ISSUE-008 | Backup ghi đè DB | **PATCHED_NEEDS_STAGING** | `PhongOpsPlugin` async + skip hot db + VACUUM INTO fallback; `BackupLogicTest` 4 PASS |
| ISSUE-009 | Lockdown bypass vòng 2 | **PATCHED_NEEDS_STAGING** | Source guard + PreLogin + BOM fix `guard_res\plugin.yml`; `RunGuardTests` 2 PASS; **JAR prod chưa rebuild** |
| ISSUE-010 | Database race | **PATCHED_NEEDS_STAGING** | `DatabaseConcurrencyTest` 5 PASS (16 thread, shutdown drain, integrity_check) |
| ISSUE-011 | Owner trùng lặp / SHA256 / TOTP | **BLOCKED_OWNER** | Chờ D1, D6 |
| ISSUE-012 | Difficulty 0 Peaceful / WG flags | **BLOCKED_OWNER** | Chờ D4, D7 (chưa đọc/ghi level.dat) |
| ISSUE-013 | Ổ C: đầy / CoreProtect | **BLOCKED_OWNER** | Chờ D2, D3; hiện C: 18.03 GB |
| ISSUE-014 | 40 skill YAML đánh đồng đội | **OPEN** | Chưa sửa |
| ISSUE-015 | PhongBot sync/typo/ConfirmGui/quota/Discord | **PARTIAL (OPEN O2,O3)** | Đã vá typo, ConfirmGui perm, quota UTC+7 (`BotSecurityLogicTest` 4 PASS), thêm `askAsync` + `AiSafetyLogicTest` 6 PASS; **chưa nối async vào handleQuestion**, chưa sửa DiscordBridge |
| ISSUE-016 | Market bán đồ custom 8 LT + NIL_UUID | **PARTIAL (OPEN O7)** | Đã vá `MarketService.sellToShop` + `MarketProtectLogicTest` 3 PASS; chưa migration NIL_UUID |
| ISSUE-017 | KEY_UUID phá stack / Crafter | **PARTIAL** | Đã bỏ KEY_UUID khỏi `makeMaterial`, `makeXpPill` (S16); `CraftLogicTest` 2 PASS; chưa bổ sung event Crafter |
| ISSUE-018 | Boss HP cap 5× / alert spam | **OPEN** | Chưa sửa |
| ISSUE-019 | ResourcePack đè vanilla / IP LAN | **PATCHED_NEEDS_STAGING** | `ResourcePackLogic` + `ResourcePackLogicTest` 4 PASS; `ResourcePackService` RAM cache + bỏ IP cứng; chưa build/deploy pack |
| ISSUE-020 | RpgGui confirm / smallCaps / 9 GUI | **PARTIAL (OPEN O6)** | Đã sửa `RpgGui` confirmed=true, `stripAccents đ`, `stripBold` + gỡ 60 bold; chưa gom 9 GUI vào `MenuServiceImpl`; smallCaps combining mặc định vẫn giữ |

**Thống kê ISSUE:** PATCHED_NEEDS_STAGING = 10 (001,002,003,004,006,007,008,009,010,019); PARTIAL = 5 (005,015,016,017,020); BLOCKED_OWNER = 3 (011,012,013); OPEN = 2 (014,018). Tổng 20/20.

---

## 5. THỐNG KÊ `IDEA-XXXX` ĐÃ TRIỂN KHAI (trên 1.000)

| Nhóm ưu tiên | Tổng audit | Đã chạm ít nhất một phần (có test/code/tài liệu) | Tỷ lệ |
|---|---:|---:|---:|
| P0 | 101 | **32** | 31.7% |
| P1 | 288 | **6** | 2.1% |
| P2 | 363 | **1** | 0.3% |
| P3 | 248 | **0** | 0% |
| **Tổng** | **1.000** | **39** | **3.9%** |

> Danh sách IDEA đã chạm (một phần hoặc hoàn tất): 0281–0285, 0320, 0681, 0686, 0720, 0682, 0041, 0050, 0043, 0044, 0186, 0561, 0322, 0045, 0201, 0202, 0204, 0046, 0135, 0064, 0761–0763, 0783, 0721, 0683, 0684, 0841–0844, 0057, 0161, 0162, 0047.
> **Chỉ ~14/39 đạt mức "hoàn tất ở tầng logic/thuần + test"**; phần còn lại mới một phần hoặc chưa deploy/staging. Không có mục nào được coi là hoàn tất production.

---

## 6. VIỆC CHỦ DỰ ÁN CẦN DUYỆT NGAY KHI QUAY LẠI (YES/NO hoặc chọn A/B, 5 phút)

| Mã | Câu hỏi quyết định | Lựa chọn nhanh | Khuyến nghị |
|---|---|---|---|
| **D1** | Owner chính thức là `A_PhongVN`? | YES = chốt `A_PhongVN` (Zero-OP + 2FA) / NO = giữ `truong12345` / khác: gộp 2 UUID | **YES (A_PhongVN)** |
| **D2** | Chuyển `BACKUPS` + `ARCHIVE_20261220` + `STAGING` (~5.86 GB) sang ổ E:? | YES (cả 3) / NO (chỉ 2) / giữ nguyên | **YES** |
| **D3** | Hosting đích: (A) Local LAN/Radmin, (B) Oracle Cloud Always Free SG, (C) VPS trả phí | A / B / C | tùy ngân sách — **B nếu muốn 24/7** |
| **D4** | Gỡ/ẩn 15 schematic P25 không rõ license & archive Fabric legacy 1.356 file khỏi prod? | YES (ẩn ngay, xây lại Đông Phương) / NO (giữ nội bộ test) | **YES** |
| **D5** | Thay Quests→BetonQuest + DiscordBridge→DiscordSRV, giữ PhongNpc mannequin `A_PhongVN`? | YES / NO (giữ hiện tại) | **YES** |
| **D6** | Cho phép tôi kiểm tra/đóng `javaw.exe` PID 27248 (treo từ 23/12, không rõ CommandLine)? | YES / NO (để nguyên) | **YES** |
| **D7** | Cho phép bật staging 25577 sau backup sạch để chạy 20 exploit checklist + bot? | YES / NO | **YES** |
| **D8** | Xác nhận S15 sửa file nguồn `SERVER_PAPER\src\main\java\vn\tntd\guard\*.java` + `build\guard_res\plugin.yml` (KHÔNG đụng JAR/DB/world): giữ thay đổi này? | YES (giữ, rebuild khi deploy) / NO (tôi hoàn tác) | **YES** |

---

## 7. KẾ HOẠCH SPRINT KẾ TIẾP (đường từ 47.5 → 90+ → 100)

### Sprint P0.5 — Vá dứt điểm tồn đọng + đóng gói (dự kiến 1–2 ngày)
1. **Vá O1 (ISSUE-005 stale ItemMeta):** sửa `HeroItems.make`, `PhongSkillsPlugin.linhBai`, `WeaponModeService.makeWeapon` theo thứ tự: set PDC → `it.setItemMeta(meta)` → mới gọi `adapter.setItemDisplayName/Lore` (hoặc gọi adapter trước rồi mới set PDC trên meta tươi). Thêm test.
2. **Vá O2/O3 (ISSUE-015):** nối `askAsync` vào `PhongBotPlugin.handleQuestion` (chờ future ngoài main thread, hoặc `thenAccept` gửi kết quả qua scheduler); sửa DiscordBridge reflection; thêm test timeout.
3. **Vá O6 (ISSUE-020):** gom 5 GUI còn lại (Market/Shop/Mail/Skill/Npc…) vào `MenuServiceImpl`; thêm `Style` cho `smallCaps` mặc định không ghép combining (hoặc cờ config).
4. **Vá ISSUE-014 & ISSUE-018:** rà 40 skill YAML tách target địch/đồng minh; BossService đồng bộ maxHP + dedup alert + tách `despawn`/`pause`.
5. **Tool còn thiếu:** `validate_pack.py` (IDEA-0783), `lint_lang.py` (IDEA-0997), `build_kb.py` (IDEA-0873), `p27_fuzz_economy.py` 10.000 ops Δ=0 (IDEA-0720), `SCRIPTS\p27_restore_drill.py`, `.github/workflows/ci.yml` (IDEA-0961).
6. **Deploy thử trên staging 25577** (khi D7 = YES): build JAR từ các nhánh đã merge (`gradle build`), copy sang staging, chạy 20 mục `EXPLOIT_CHECKLIST`, bot mineflayer kiểm trade/weapon/quest/node; `PRAGMA integrity_check`; ghi log + ảnh.

### Sprint P1 — Kiểm chứng thật & nâng điểm (dự kiến 1–2 tuần, theo lộ trình trong `28_FOUR_TO_FIVE_YEAR_ROADMAP.md`)
1. **Benchmark `spark`:** 10 → 20 → 30 bot (mineflayer), đo TPS/MSPT p95; đặt Perf Diff Gate (IDEA-0964); nếu thiếu → Aikar flags + Chunky pregen + viewer-cap VFX.
2. **Visual QA client 1.21.11:** chụp 24/24 Matrix (scale 2/3/4, 1366×768 & 1920×1080) sau khi ResourcePack mới (format 75, namespace tntd) + font tiếng Việt sắc nét (IDEA-0765/0776).
3. **AI thật (IDEA-0849):** test Gemini API key thật 50 câu golden eval ≥85% + 20 prompt-injection red-team 0 lọt; bật audit DB; RAG offline từ `build_kb.py`.
4. **World & nội dung (sau D4):** gỡ/ẩn schematic P25; xây Hub + Hoa Quả Sơn đồng nhất mỹ thuật Đông Phương; 5 boss 3D BetterModel; cốt truyện 81 kiếp nạn (BetonQuest nếu D5=YES); beta test người chơi thật ghi biên bản.
5. **Bảo mật & vận hành (sau D1/D2/D3/D6):** Owner UUID + Zero-OP + `/elevate` + TOTP/BCrypt; tắt RCON/command-block; secrets ACL; BlueMap HTTPS + WAF; backup offsite 3-2-1 + Restore Drill <30 phút; chạy Go-Live Security Gate 12/12.
6. **Re-audit độc lập lần cuối** (theo `29_QA_MASTER_PLAN.md`) trước khi công khai; chỉ chấm 90+/100 khi 100% mục có bằng chứng staging/screenshot/spark/golden eval.

---

## 8. KẾT LUẬN RE-AUDIT

- **Điểm hiện tại: 47.5 / 100** (từ 34.5 — tăng +13.0), **vẫn NO-GO** cho mở công khai.
- **Điểm mạnh mới:** 10 ISSUE P0 đã có bản vá logic + test; 123 test PASS; Git/commit sạch, không lộ secret; baseline audit nguyên vẹn; production không bị deploy sai; hash legacy giữ đúng.
- **Điểm yếu trung thực:** mọi bằng chứng mới ở tầng unit/offline; **chưa chạy staging, chưa chụp client, chưa benchmark 30 bot, chưa test AI thật, chưa deploy JAR**; còn 5 ISSUE ở mức PARTIAL, 2 OPEN, 3 BLOCKED_OWNER; nhiều tool/CI còn thiếu; S15 đã chạm file nguồn `SERVER_PAPER\src` (đã báo cáo ở O10 và D8).
- **Việc đầu tiên cần làm ngay khi chủ quay lại:** trả lời D1–D8 YES/NO theo §6 để mở khoá staged testing + deploy thật.
