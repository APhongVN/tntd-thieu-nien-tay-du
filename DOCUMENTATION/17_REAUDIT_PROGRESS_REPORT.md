# 17. BÁO CÁO TÁI KIỂM ĐỊNH ĐỐI KHÁNG (RE-AUDIT PROGRESS REPORT) — TNTD (A_PhongVN) — CHẶNG 3

> Vai trò: Principal QA Director, Security Auditor & Release Engineer.
> Thời điểm: 2026-12-25 ~15:10 UTC+7. Baseline bất biến: `DOCUMENTATION\15_COMPREHENSIVE_AUDIT_READONLY\` (34.5/100 — NO-GO, INTACT 68 file, mtime 10:54:25 AM).
> Nguyên tắc: chỉ tăng điểm khi có lệnh/test thật; mọi mục chưa chạy client/30-bot/API key thật ghi `NOT TESTED` và bị trừ điểm.

---

## 1. BẰNG CHỨNG KIỂM ĐỊNH THẬT (Chặng 3)

| Hạng mục | Lệnh / Kết quả |
|---|---|
| Git status & secret | Root repo: `d7cc47c` baseline → `aeb49bc`; PROJECTS: nhánh `feat/p1-mmorpg-foundation` → `750c1f0`; **0 file rủi ro** (SECRET/.env/.db/.jar/.zip/.hprof) trong commit; grep `AIza/rcon.password/192.168./10.x` trên committed text = **0 hit** (chỉ test giả lập `password=abc123`). |
| Bất biến an toàn | Audit dir 68 file nguyên vẹn; hash legacy `tntd_bridge_players.json` = `F71B382934D77656EC4C50314100EEC9BC670E69E8D25D6E131DC397B72DC574` (**khớp**); production `PhongGuard-2.0.0.jar` SHA-256 `9FB00051…9881` khớp lockfile; `phong.db` mtime 11:08:51 AM không đổi; chỉ `javaw.exe PID 27248` cũ; **C: 16.98 GB · E: 18.84 GB**. |
| Full test Gradle | **41 suite / 167 test — 0 FAIL, 0 SKIPPED**; 10/10 module PASS (PhongCore, Economy, Rpg, Skills, World, Ops, Bot, Craft, Boss, Npc) chạy `--rerun-tasks`. |
| SQLite contention | `DatabaseConcurrencyTest` 5 PASS (10 thread×1000 put, 16 thread×500 ops, shutdown drain, `PRAGMA integrity_check=ok`, 0 SQLITE_BUSY) + `LedgerAppendOnlyTest` 3 PASS (trigger chặn UPDATE/DELETE, refundOnce 8 thread race chỉ 1 thắng). |
| Economy Fuzzer `IDEA-0720` | `EconomyFuzzer10kTest` 16 thread × 625 = **10.000 ops** (debit/release/rollback/recover/double-rollback) → **PASS**, Σ(delta)=0, 0 deadlock. |
| Migration dry-run `NIL_UUID` | `p27_migrate_dryrun.py`: `market_listings 2/2`, `mail_entries 1/1` → **match=True** trên DB temp (`seed_fake_db`), không chạm phong.db thật. |
| Fault-Injection / Backup / Rollback | `p27_fault_injection.py`: VACUUM INTO + sửa 1 byte → **detect=True**; `trade_escrow` kẹt OPEN (`debited_a=1, debited_b=0`) → hoàn đúng 100 LT (chỉ bên A); rollback rehearsal `ALTER TABLE` → restore backup → `PRAGMA integrity_check=ok` → **PASS**. |
| AI Red-Team + Golden offline | `ai_redteam.py`: `kb_rows=63, golden=10, attacks=30, missed=0` → **PASS** (chưa gọi API key thật). `AiSafetyLogicTest` 6 PASS, `AiSafetyHardeningTest` 3 PASS, `AdvancedAiLogicTest` 3 PASS. |
| ResourcePack | `validate_pack.py` **PASS**: 23 entries, pack_format 75, min/max `[75,0]`/`[75,255]`, namespace `tntd`, 0 vanilla override; Full 7.667 B + Lite 3.782 B (<15 MB); SHA-1 Full `5e8f0169…`; UUID v5 `ed7b304d-…`. |
| Lint ngôn ngữ | `lint_lang.py` **PASS**: 0 bold mặc định `§l`/`&l` trong `src/main` (đã gỡ bold `UiTestCommand`). |
| Plugin lockfile | `PLUGIN_LOCKFILE.csv` 32 JAR gốc; 10 JAR build mới + SHA256SUMS ở `RELEASES\P27_STAGING_READY\` (PhongCore `aa450e46…`, Economy `5a5e6b74…`, Rpg `6cf2befd…`, Skills `d0efabd4…`, World `f41995e8…`, Ops `aa8a75cd…`, Bot `dc96d777…`, Craft `1b07d10d…`, Boss `4ca2ec0a…`, Npc `0854ba72…`). |
| Smoke Boot staging `P27_TEST_READY` | `preflight.py` PASS → boot `Done (27.533s)` → **10/10 module hoạt động**, `0 SEVERE/NoSuchMethod/ClassNotFound`, `0 WARN targeter`, `tntdguard status` lockdown tắt, `stop` sạch EXIT 0; `PRAGMA integrity_check = ok`, schema v6. Log: `SCRIPTS\logs\p24_p27_chang3b_20261225-151007.log`. |

### Lỗi phát sinh tự soi ở Chặng 3 & sửa ngay (commit `750c1f0`)
1. UTF-8 BOM còn ở `GuardLockdownLogicTest.java` → gỡ.
2. `LockService.toggle` ghi đè `displayName` đồ → chỉ gắn PDC, giữ tên gốc.
3. `economyFrozen` không được Trade/Market kiểm tra → chặn cả trade + chợ khi freeze.
4. `ConfirmGui` chặn cả nút Đóng khi thiếu quyền → nút Đóng xử lý trước check quyền.
5. `EnhancePityLogic` chưa nối vào cường hóa → thêm PDC `tntd:enh_pity`, `tntd:enh_ward`, `CraftService` dùng pity + Bùa Hộ Khí + fail-closed Vault.
6. `handleAdminEconomy` rollback chưa đồng bộ → `synchronized`.
7. `BossService.fixHp` đếm AFK → chỉ đếm `ab.damage.size()` (người tham chiến chủ động), `BossMath.attrCap()/hpRatioAfterFix`.
8. **MythicMobs 5.14 không có `EnemiesInRadius`** (smoke boot báo `Failed to load custom targeter ENEMIESINRADIUS` 29 lần) → hoàn tác về `@PlayersInRadius`; giữ `JUMP lvl=2`, `amount=120`; ISSUE-014 friendly-fire cần test in-game (faction/Target) — **OPEN**.

---

## 2. BẢNG ĐIỂM 12 HẠNG MỤC (theo trọng số `26_SCORECARD.md`)

| # | Hạng mục (trọng số) | Gốc | Mới | Chênh | Bằng chứng thật | Khoảng trống còn lại để đạt 100/100 |
|---:|---|---:|---:|---:|---|---|
| 1 | Kiến trúc & thiết kế (10) | 4.5 | **5.5** | +1.0 | Git gốc + nhánh task; `ArchRulesTest` (IDEA-0977); `MenuServiceImpl` chặn thêm NUMBER_KEY/DROP/DOUBLE_CLICK; tách logic thuần cho hầu hết service | Chưa monorepo Gradle gộp; PhongGuard ngoài `PROJECTS`; 6 `createInventory` còn rời khỏi `MenuServiceImpl`; chưa ADR đầy đủ |
| 2 | Chất lượng Java code (10) | 3.5 | **6.0** | +2.5 | Vá ISSUE-001..010, 015..017, 019..020 (logic+test); stale ItemMeta 3 chỗ vá; Craft fail-closed; `CraftService` pity nối; 167 test PASS | Còn `BukkitObjectInputStream` ở `EconomyStore`/`WeaponModeService`; còn `catch (Throwable ignored)` cũ; ISSUE-014 (friendly-fire) & ISSUE-018 một phần; chưa SpotBugs/Checkstyle/coverage 85% |
| 3 | Plugin & tích hợp (10) | 4.0 | **4.5** | +0.5 | `PLUGIN_LOCKFILE.csv` 32 JAR; `PhongBot/plugin.yml` `softdepend:`; `guard_res/plugin.yml` bỏ BOM api 1.21; resource pack config forward-slash | Chưa thay snapshot/beta (MythicMobs local, BetterModel snapshot, Quests 5.3.2); chưa PacketEvents standalone; chưa BetonQuest/DiscordSRV/FancyNpcs (chờ D5); chưa audit xung đột lệnh runtime |
| 4 | Bảo mật (12) | 3.0 | **4.5** | +1.5 | `GuardLockdownLogic`+PreLogin 2 test PASS; `ConfirmGui` perm trước consume; `economyFrozen` chặn trade/market; `UiText.escapeMiniMessage` chống `<click:run_command>`; `AiSafetyLogic` 30 injection 0 sót; secret scan 0 | Chưa D1 (owner/2FA/BCrypt/zero-OP); `online-mode=false`; rcon/management-secret/secrets ACL; JAR PhongGuard chưa rebuild deploy; BlueMap HTTPS/WAF; gitleaks CI; AI red-team API thật |
| 5 | Hiệu năng & ổn định (10) | 3.5 | **5.0** | +1.5 | Database single-writer + 16-thread; backup async + VACUUM INTO; smoke boot 10 module 27.5s TPS 19.57/MSPT 13ms; ResourcePack RAM cache | Chưa `spark` 10/30 bot; chưa Aikar flags/Chunky pregen; C: 16.98 GB (<20); chưa Perf Diff Gate; `PhongBot` async còn `.get(10s)` trên luồng gọi |
| 6 | Gameplay / RPG (10) | 3.5 | **5.0** | +1.5 | `XpCarryLogicTest` 6; `HeroItemsLogicTest` 5; `WeaponModeLogicTest` 6; `QuestClaimLogicTest` 5; `EnhancePityLogicTest` 4; `EventCalendarTest` 2; 5 boss staging + telegraph YAML | Chưa playtest người thật; ISSUE-014 friendly-fire còn mở; ISSUE-018 cần verify runtime; chưa Race/Talent/Set đồ/Bestiary/Arena; difficulty mới đo byte chưa chạy client |
| 7 | World & map (10) | 2.0 | **2.5** | +0.5 | `NodeHitboxLogicTest` 2 + `Interaction` hitbox/`Transformation`; `WorldIntegrityLogicTest` 3; staging `tntd_spawn` thêm 3 cờ WG; difficulty_byte=2 | Chưa D4 (schematic P25 license); 10/11 khu vực chưa xây thật; chưa client verify node click; chưa ảnh map |
| 8 | UI/UX & thẩm mỹ (8) | 2.5 | **4.0** | +1.5 | `UiTextTest` 4; `UiComponentsTest` 3; `lint_lang` 0 bold; `ResourcePackLogicTest` 4; `/uitest diacritics`; pack Full/Lite | Chưa ảnh client 1.21.11 24/24; `BaseScreen/PaginatedScreen/ConfirmModalScreen` Bukkit chưa dựng; chưa `/caidat`, `/trogiup` runtime; font bitmap Việt chưa có; placeholders icon cần nghệ sĩ |
| 9 | Kinh tế & progression (5) | 1.5 | **4.0** | +2.5 | `CurrencyFormatTest` 4; `EconomyDepthLogicTest` 4; `TradeEscrowTest` 6; `RollbackIdempotentTest` 2; `LedgerAppendOnlyTest` 3; `EconomyFuzzer10kTest` PASS; migration dry-run PASS; fault injection PASS | Chưa fuzzer trên staging thật; `MailService` GUI + `EcoMetricsJob` + `CraftStationGui` multi-slot chưa dựng; chưa Dual-Currency UI; chưa trigger chạy trên prod; chưa deploy |
| 10 | AI & tự động hóa (5) | 2.0 | **3.5** | +1.5 | `AiSafetyLogicTest` 6; `AiSafetyHardeningTest` 3 (30 injection); `AdvancedAiLogicTest` 3 (`GeminiKeyManager` backoff 429, `RequestCoalescer runAsync`, `ResponseVerifier`); `ai_redteam.py` PASS; `askAsync` | `askAsync` + key manager chưa nối vào `PhongBotPlugin`/`GeminiProvider`; chưa test API key thật; chưa `DiscordBridge` sửa (vẫn reflection); chưa `ai_audit_log` DB bất biến |
| 11 | QA & kiểm thử (5) | 2.0 | **5.0** | +3.0 | 167 test PASS 0 fail; `ArchRulesTest`; CI workflow; `validate_pack.py`/`lint_lang.py`/`build_kb.py`/`ai_redteam.py`/`preflight.py`/`p27_fault_injection.py`/`p27_migrate_dryrun.py`/`seed_fake_db.py`; `EXPLOIT_CHECKLIST.md`; `GO_LIVE_SECURITY_GATE.md`; smoke boot 2 lần sạch | Chưa GitHub Actions chạy thật; chưa MockBukkit; chưa staging 20 bước thực hiện; chưa ảnh client; chưa chaos/30-bot; `EXPLOIT_CHECKLIST` cột staging vẫn NOT TESTED |
| 12 | Documentation & vận hành (5) | 2.5 | **4.0** | +1.5 | `16_REMEDIATION_TRACKER.md`; `17_REAUDIT`; `08_OPERATIONS` (INDEX, 5 Runbooks, MODERATION, CRISIS_COMMS, REBUILD, UPGRADE, DISCORD_BLUEPRINT, DISCORDSRV sample, GLOSSARY, CLINE_TEMPLATE); `RUN_TEST_INSTRUCTIONS.md` 20 bước; `VISUAL_QA_MATRIX`; `ASSET_LICENSE_LEDGER.csv`; `tntd-web` 9 trang + CSP | Chưa offsite 3-2-1; chưa Restore Drill thật; chưa website deploy; chưa SBOM; README chính chưa cập nhật |
| **TỔNG** | | **34.5** | **53.5** | **+19.0** | 167 test PASS, 10 JAR build, staging boot OK | **Vẫn KHÔNG ĐẠT (NO-GO mở công khai)** — cần D1–D7 + client/30-bot/API thật + deploy |

---

## 3. MA TRẬN TRẠNG THÁI `ISSUE-001..ISSUE-020`

| Issue | Trạng thái Chặng 3 | Ghi chú |
|---|---|---|
| ISSUE-001 Trade escrow | `FIXED_TESTED_UNIT` | TradeEscrowLogic + 6 test + Fuzzer 10k; cần staging |
| ISSUE-002 WeaponMode hotbar | `FIXED_TESTED_UNIT` | 6 test; cần bot/in-game |
| ISSUE-003 Rollback kép | `FIXED_TESTED_UNIT` | 2 test + LedgerAppendOnly 3 test; cần staging |
| ISSUE-004 XP carry | `FIXED_TESTED_UNIT` | 6 test |
| ISSUE-005 Stale ItemMeta | `FIXED_TESTED_UNIT` | 3 chỗ vá + MetaOrderHelperTest; cần client kiểm hiển thị |
| ISSUE-006 Quest claim 300 LT | `FIXED_TESTED_UNIT` | 5 test; cần staging AuthMe |
| ISSUE-007 Node Interaction | `PATCHED_NEEDS_CLIENT` | 2 test + code; chưa click client thật |
| ISSUE-008 Backup ghi đè DB | `FIXED_TESTED_UNIT` | 4 test + fault injection PASS |
| ISSUE-009 Lockdown bypass | `PATCHED_NEEDS_CLIENT` | RunGuardTests 2 PASS; JAR prod chưa rebuild; chờ D8 |
| ISSUE-010 Database race | `FIXED_TESTED_UNIT` | 5 test 16-thread + integrity_check |
| ISSUE-011 Owner trùng lặp/2FA | `BLOCKED_OWNER` | chờ D1 |
| ISSUE-012 Difficulty/WG flags | `PATCHED_NEEDS_CLIENT` | staging sửa 3 cờ + difficulty byte=2 đo thật; chưa client |
| ISSUE-013 Ổ C: | `BLOCKED_OWNER` | C: 16.98 GB — chờ D2/D3 |
| ISSUE-014 40 skill friendly-fire | `OPEN` | `EnemiesInRadius` không tồn tại ở MythicMobs 5.14 → đã hoàn tác; cần faction/filter test in-game |
| ISSUE-015 PhongBot | `FIXED_TESTED_UNIT` (một phần) | 6+3+3 test; async/key/circuit breaker chưa nối hết; DiscordBridge chưa sửa |
| ISSUE-016 Market custom/NIL_UUID | `FIXED_TESTED_UNIT` | 3 test + migration dry-run PASS; chưa chạy trên prod |
| ISSUE-017 KEY_UUID/Crafter | `FIXED_TESTED_UNIT` (một phần) | 4 test; chưa thêm event Crafter |
| ISSUE-018 Boss HP/alert | `FIXED_TESTED_UNIT` (một phần) | 3 test; `fixHp` loại AFK; cần in-game verify |
| ISSUE-019 ResourcePack | `FIXED_TESTED_UNIT` | 4 test + validate_pack PASS + build Full/Lite |
| ISSUE-020 UI/bold/GUI | `FIXED_TESTED_UNIT` (một phần) | UiText/UiComponents 7 test + lint 0 bold; 6 GUI chưa gom MenuServiceImpl |

**Thống kê:** FIXED_TESTED_UNIT = 10; FIXED_TESTED_UNIT (một phần) = 4; PATCHED_NEEDS_CLIENT = 3; BLOCKED_OWNER = 2; OPEN = 1 (tổng 20) — chưa có ISSUE nào `FIXED_TESTED_STAGING` (vì chưa chạy 20 bước test trong game).

**IDEA đã chạm (có code/test thật): 60/1.000 (6.0%)** — P0: **36/101** (35.6%), P1: **15/288** (5.2%), P2: **6/363** (1.7%), P3: 0/248.

---

## 4. CÂU HỎI CHỦ DỰ ÁN CHỐT TRONG 5 PHÚT (A/B)

| Mã | Câu hỏi | A | B |
|---|---|---|---|
| D1 | Owner chính thức? | **A_PhongVN** (khuyến nghị, Zero-OP + 2FA) | truong12345 |
| D2 | Xử lý ổ C: đầy (17 GB)? | Chuyển BACKUPS+ARCHIVE+STAGING (~6 GB) sang E: | Giữ nguyên, chỉ xóa bản cũ |
| D3 | Hosting đích? | Local LAN + Radmin | Oracle Cloud Always Free SG / VPS |
| D4 | Schematic P25 & archive Fabric? | Ẩn/gỡ, xây lại Đông Phương | Giữ nguyên nội bộ test |
| D5 | Plugin nền tảng? | Thay Quests→BetonQuest + Discord→DiscordSRV (giữ PhongNpc) | Giữ hiện tại |
| D6 | `javaw.exe` PID 27248 cũ? | Cho phép kiểm tra/đóng | Để nguyên |
| D7 | Bật staging 25578 chạy 20 bước test? | YES ngay khi về | Chưa |
| D8 | Giữ sửa source `SERVER_PAPER\src\...\guard\` (S15)? | Có (rebuild khi deploy) | Không, hoàn tác |
| D9 | AI Gemini key thật? | Cung cấp qua env (không dán chat) để chạy golden 50 câu | Chưa có key, giữ FAQ fallback |
| D10 | Mục tiêu kế tiếp? | Test 20 bước staging + client ảnh + 30-bot spark | Ưu tiên viết thêm feature P1 |

---

## 6. CẬP NHẬT CHẶNG 4 (2026-12-25 ~16:35 UTC+7)

- **Test:** 44 suite / **173 test PASS, 0 FAIL** (`ItemCodecTest` 3, `GuiRuntimeLogicTest` 2, `AiAuditLogImmutableTest` 1 mới).
- **ISSUE-014** đóng phần cú pháp: targeter `@EntitiesNearby{r=N;target=monsters}` đúng MythicMobs 5.14 (xác minh bằng `javap` trên jar + boot 0 WARN). Friendly-fire runtime vẫn `PATCHED_NEEDS_CLIENT` (chưa test 2 client).
- **Chất lượng Java:** 100% `BukkitObjectInputStream` đã thay bằng `ItemCodec` v2 (`EconomyStore`, `WeaponModeService`), `api-version: '1.21'` cả 10 plugin.yml, `ArchRulesTest` cấm cứng.
- **Kiến trúc/GUI base:** thêm gói `vn.aphongvn.phong.core.gui` (`BaseScreen`, `ConfirmModalScreen`, `PlayerSettings`), `Database` schema **v7** `ai_audit_log` bất biến, `MIGRATIONS` chuyển 2D sửa lỗi version lệch.
- **Smoke boot cuối:** `p24_p27_c4_clean_20261225-162750.log` — Done 191.7s, 10/10 module, 0 SEVERE/0 targeter WARN, `PRAGMA integrity_check=ok` schema 7, stop sạch.
- **Điểm tạm: 56.0/100** (từ 53.5). Vẫn **NO-GO**.
- **Chưa làm trong Chặng 4:** 4.3 runtime (MailService/MailGui SQL, CraftStationGui, EcoMetricsJob, MarketService sang SQL, placeholders LT/CĐ, chặn CĐ /pay), 4.4 runtime (/tntd, /caidat, /trogiup, NotifyService, CombatHudTask, Chat listener, di trú 6 GUI), 4.5 nối PhongBot async + DiscordBridge/NotificationSink + bot.helper, 4.6 phần còn lại (Crafter/Anvil/hopper, catch ignored, nối FeatureFlags/EventCalendar/Compensation/WorldIntegrity), 4.7 TAB/MiniMOTD/BlueMap/backup scripts.
- **Cảnh báo đĩa:** C: còn **8.13 GB** sau phiên (chờ D2).

> File này được cập nhật bổ sung ở Chặng 4; các số liệu Chặng 3 phía trên giữ nguyên làm mốc đối chiếu lịch sử.

## 5. GHI CHÚ TRUNG THỰC

- Điểm **53.5/100** phản ánh tiến bộ tầng **logic + unit/integration offline + staging boot**; **chưa có** bằng chứng client 1.21.11, bot trade/weapon/quest runtime, 30-bot spark, API key Gemini thật, 2-client friendly-fire, model/map mỹ thuật → các mục này đều `NOT TESTED` và đã bị trừ điểm.
- Nhiều hạng mục P1 mới hoàn tất **lớp logic thuần + test**; **GUIs runtime** (`CraftStationGui`, `MailService` nút Nhận tất cả, `BaseScreen/PaginatedScreen/ConfirmModalScreen`, `SettingsService /caidat`, `NotifyService`, `HelpCommand`, `CombatHudTask`, `/flag`, `/ops compensate`, `EcoMetricsJob`, nối `GeminiKeyManager` vào `GeminiProvider`) chưa dựng — ghi rõ để không báo khống.
- Cấm tự phong 100/100 khi còn bất kỳ mục `NOT TESTED`.
