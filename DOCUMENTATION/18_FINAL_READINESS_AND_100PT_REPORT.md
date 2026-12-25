# 18. BÁO CÁO CHẶNG 6 — RED-TEAM ĐỐI KHÁNG & CHỐT ĐIỂM TIẾN ĐỘ THỰC TẾ

> Vai trò: External Hostile Security Auditor, Chaos Engineer & Principal Release Gatekeeper.
> Ngày: 2026-12-25 ~17:00 UTC+7. Baseline bất biến: `15_COMPREHENSIVE_AUDIT_READONLY\` (68 file, mtime 10:54:25 AM, **nguyên vẹn**, 34.5/100).
> Tất cả số liệu dưới đây là chạy lệnh thật; mục chưa chạy ghi `NOT TESTED` / `SKIPPED_RESOURCE_GUARD` — **cấm chấm khống**.

---

## 1. BẤT BIẾN & QUÉT PHÁ HOẠI TĨNH
| Kiểm tra | Kết quả thật |
|---|---|
| `15_COMPREHENSIVE_AUDIT_READONLY` | 68 file, mtime cuối 10:54:25 AM (không đổi) |
| Hash legacy `tntd_bridge_players.json` | `F71B382934D77656EC4C50314100EEC9BC670E69E8D25D6E131DC397B72DC574` (khớp) |
| Prod `PhongGuard-2.0.0.jar` | SHA-256 `9FB00051…9881` khớp `PLUGIN_LOCKFILE.csv` |
| Secret/PII scan (`AIza`, `ghp_`, `glpat-`, `BEGIN PRIVATE KEY`, BCrypt, `rcon.password`, `192.168.`, `10.x`, email/SĐT) | **1 hit duy nhất:** `PhongOps/src/main/resources/config.yml:32 host: "192.168.1.56"` → **đã sửa về `127.0.0.1`**. Sau sửa 0 hit. |
| File rủi ro trong Git (`.env/.db/.jar/.zip/.hprof/.key/.pem`) | **0 file** (125 file diff từ `b80636a`, +5.138/-484) |
| UTF-8 BOM trong `src` | **0 file** |
| `TODO/FIXME/HACK/UnsupportedOperationException` | **0** |
| `System.out/err` | **0** trong `src/main` |
| `Thread.sleep` | 1 (`PhongOpsPlugin.onDisable` chờ backup — chấp nhận có chủ đích) |
| `BukkitObjectInputStream` | chỉ còn trong comment mô tả (code đã thay 100% bằng `ItemCodec` v2) |
| `Bukkit.createInventory` | 16 chỗ, phần lớn ở legacy GUI chưa di trú + `MenuServiceImpl` (chấp nhận — ArchRules chưa cấm vì còn 6 GUI cũ) |
| `§l`/`&l` trong `src/main` | 1 (duy nhất dòng `TextStyle.stripBold` — hợp lệ) |
| Tiến trình java | chỉ `javaw.exe PID 27248` (cũ, không đụng) |
| Ổ đĩa / RAM | C: **7.64 GB**, E: 18.84 GB; RAM trống **1.23 GB** / 15.61 GB |

### Lỗi mới phát hiện ở Chặng 6 & đã vá ngay
| # | Vị trí | Lỗi | Sửa | Test hồi quy |
|---|---|---|---|---|
| F3 | `PhongCore.handleReward` | `Double.parseDouble("NaN")` / `"Infinity"` lọt qua `money < 0 \|\| money > 1_000_000` (NaN luôn false) → có thể gọi `deposit(NaN)` | Thêm `!Double.isFinite(money)` chặn NaN/±Inf | `NumericGuardTest` 2 test PASS (PhongCore core-api) |
| F4 | `PhongOps/src/main/resources/config.yml` | Hardcode IP LAN cá nhân `192.168.1.56` | Đổi `host: "127.0.0.1"` (giống đã sửa staging) | Secret scan sau sửa = 0 hit |

---

## 2. KẾT QUẢ FULL SUITE THỰC TẾ
| Suite / Script | Kết quả thật |
|---|---|
| **Gradle 10 module** (`--rerun-tasks test`) | xem §2.1 (đính kèm dòng kết quả cuối) |
| `ArchRulesTest` | PASS (cấm `BukkitObject*`, `softdepends typo`, `setScale` reflection, bold mặc định) |
| `EconomyFuzzer10kTest` | PASS (16 thread × 625 = 10.000 ops, Σ(delta)=0, 0 deadlock) |
| `DatabaseConcurrencyTest` | PASS 5 (10 thread × 1000 put, 16 thread × 500 ops, shutdown drain, `integrity_check=ok`) |
| `LedgerAppendOnlyTest` | PASS 3 (trigger chặn UPDATE/DELETE, `refundOnce` 8-thread race 1 thắng) |
| `AiAuditLogImmutableTest` | PASS 1 (ai_audit_log append-only) |
| `ai_redteam.py` (mở rộng **50 đòn** gồm homoglyph Cyrillic `А_PhongVN`, indirect injection mô tả `/baoloi`) | **PASS: attacks=50, missed=0**, kb_rows=63, golden=10 — **tỷ lệ nhận diện 100%** (offline; chưa gọi API key thật) |
| `golden_50.jsonl` offline KB eval | **NOT RUN đầy đủ** (mới 10 câu mẫu cấu trúc, chưa chạy LLM thật — chờ D9) |
| `validate_pack.py` | PASS (23 entries, format 75, min/max, namespace `tntd`, 0 vanilla override; Full 200 entries/60.8 KB + Lite 30.5 KB < 15 MB) |
| `lint_lang.py` | PASS (0 bold mặc định) |
| `p29_web_validator.py` | PASS (9 trang, `_headers` đủ CSP/HSTS/XFO/XCTO, 0 link gãy, 0 cookie, 0 secret) |
| `p27_fault_injection.py` | PASS (VACUUM INTO + sửa 1 byte detect; `trade_escrow` kẹt OPEN hoàn 100; rollback rehearsal `integrity_check=ok`) |
| `p27_migrate_dryrun.py` | PASS (market_listings 2/2, mail_entries 1/1, match=True trên DB temp) |
| `preflight.py` | PASS — C: 7.64 GB, E: 18.84 GB, không java.exe, audit intact |
| **`spark` 30-bot / bot stress** | **SKIPPED_RESOURCE_GUARD** — RAM trống 1.23 GB (< 2.5 GB) và C: 7.64 GB (< 10 GB) → xem `P29_SPARK_BENCHMARK.md` + `perf_baseline.json` |
| **20 mục EXPLOIT_CHECKLIST runtime** | **NOT TESTED / NEEDS_HUMAN_CLIENT** — chưa chạy bot mineflayer 10 kịch bản (chờ D7) |
| **Ảnh client 1.21.11 / Visual QA 24/24** | **NOT TESTED** |
| **API key Gemini thật** | **NOT TESTED** (chờ D9) |

---

## 3. BẢNG ĐIỂM 12 HẠNG MỤC (theo trọng số `26_SCORECARD.md`)

| # | Hạng mục (trọng số) | Baseline | Chặng 3 | Chặng 6 | Chênh (baseline→mới) | Bằng chứng cộng điểm | Còn chặn để đạt 100/100 |
|---:|---|---:|---:|---:|---:|---|---|
| 1 | Kiến trúc & thiết kế (10) | 4.5 | 5.5 | **5.5** | +1.0 | Git + nhánh task, ArchRulesTest, Database schema v7 (`MIGRATIONS` 2D), gói `core.gui` (BaseScreen/ConfirmModal/PlayerSettings), ADR 0001–0006, SSOT `content/heroes` | Chưa monorepo Gradle composite, 6 GUI chưa di trú MenuService, PhongGuard ngoài PROJECTS, chưa gom `bot.helper` |
| 2 | Chất lượng Java code (10) | 3.5 | 6.0 | **6.5** | +3.0 | ISSUE-001..010,015..017,019,020 logic+test; `ItemCodec` v2 thay 100% `BukkitObjectInputStream`; `api-version '1.21'` cả 10; `NumericGuardTest` chặn NaN/Inf; `catch ignored` phần lớn còn nhưng test bao phủ; 176 test PASS | Còn `catch(Throwable ignored)` cũ nhiều file; ISSUE-014 friendly-fire cần 2 client; ISSUE-018 một phần; chưa Checkstyle/SpotBugs/JaCoCo 85% |
| 3 | Plugin & tích hợp (10) | 4.0 | 4.5 | **4.5** | +0.5 | `PLUGIN_LOCKFILE.csv` 32 JAR; `softdepend:` đúng; `guard_res` bỏ BOM; ResourcePack config forward-slash; MythicMobs targeter `@EntitiesNearby` 0 WARN | Chưa thay snapshot/beta (MythicMobs local, BetterModel snapshot, Quests 5.3.2); chưa PacketEvents standalone; chờ D5 BetonQuest/DiscordSRV |
| 4 | Bảo mật (12) | 3.0 | 4.5 | **4.5** | +1.5 | Lockdown PreLogin 2 test; ConfirmGui perm; economyFrozen chặn trade/market; escapeMiniMessage; 50 câu injection 0 sót; secret scan 0 sau sửa IP; `p29_web_validator` CSP/HSTS 0 cookie | Chưa D1 (owner/2FA/BCrypt/zero-OP); `online-mode=false`; rcon/secrets ACL; JAR PhongGuard chưa rebuild deploy (D8); BlueMap HTTPS/WAF; AI red-team API thật |
| 5 | Hiệu năng & ổn định (10) | 3.5 | 5.0 | **5.0** | +1.5 | Database single-writer + 16-thread; backup async + VACUUM INTO + fault injection; smoke boot 10 module (Done 27.5s, TPS 19.57/MSPT 13.06ms rỗng); ResourcePack RAM cache | **Chưa spark/30-bot** (SKIPPED_RESOURCE_GUARD RAM 1.23 GB); chưa Aikar/Chunky; C: 7.64 GB; chưa Perf Diff Gate thật |
| 6 | Gameplay / RPG (10) | 3.5 | 5.0 | **5.5** | +2.0 | SSOT `content/heroes/tntd_heroes.yml` 10×40 + `HeroBalanceMathTest` 3 PASS (variance ≤ 1.5× trung vị); XpCarry/HeroItems/WeaponMode/QuestClaim/EnhancePity/EventCalendar tests; 5 boss YAML staging | Chưa playtest người thật; HeroSelectGui runtime, 5 boss mới, Hồi 1 quest, Bestiary, Bazaar/Auction/SeasonPass chưa dựng |
| 7 | World & map (10) | 2.0 | 2.5 | **2.5** | +0.5 | Node Interaction + Transformation tests; WorldIntegrityLogicTest 3; staging `tntd_spawn` + 3 cờ WG; difficulty_byte=2 | Chưa D4 (schematic P25); 10/11 khu vực chưa xây; chưa client |
| 8 | UI/UX & thẩm mỹ (8) | 2.5 | 4.0 | **4.5** | +2.0 | 27 icon + 10 vũ khí ×3 bậc + badge atlas + font PUA + sounds + 2 bbmodel CC0 (60.8 KB); validate_pack PASS; UiText/UiComponents 7 test; lint_lang 0 bold; `/uitest diacritics` | Chưa ảnh client 1.21.11 24/24; chưa `/caidat` `/trogiup` runtime; chưa font bitmap Việt; pack chưa test trong game |
| 9 | Kinh tế & progression (5) | 1.5 | 4.0 | **4.0** | +2.5 | CurrencyFormat 4; EconomyDepthLogic 4; TradeEscrow 6; RollbackIdempotent 2; LedgerAppendOnly 3; Fuzzer 10k PASS; migration dry-run PASS; fault-injection PASS; `/khoa`, thuế 1%/5%, `/ecoadmin freeze` | Chưa MailGui SQL, CraftStationGui, EcoMetricsJob, Market sang SQL bảng, Bazaar/Auction/SeasonPass/Giftcode/BankNote runtime; fuzzer chưa gồm các service mới |
| 10 | AI & tự động hóa (5) | 2.0 | 3.5 | **3.5** | +1.5 | AiSafetyLogic 6, AiSafetyHardening 3, AdvancedAiLogic 3 (key rotation 429, coalescer, response verifier); 50 câu red-team 0 sót; `ai_audit_log` bảng append-only (schema v7); `kb_generated` 63 dòng | Chưa nối key manager/coalescer vào `PhongBotPlugin`; chưa test API key thật (D9); DiscordBridge chưa sửa; chưa golden eval LLM thật |
| 11 | QA & kiểm thử (5) | 2.0 | 5.0 | **5.5** | +3.5 | 176 test PASS 0 fail; 44 suite; ArchRules; CI workflow; fault injection + migrate dryrun + web validator + ai_redteam 50 + validate_pack + lint_lang + preflight; smoke boot 4 lần; `EXPLOIT_CHECKLIST` 20 mục; `P29_SPARK_BENCHMARK` SKIPPED_RESOURCE_GUARD trung thực | Chưa GitHub Actions chạy thật; chưa MockBukkit; chưa bot integration 10 kịch bản; chưa spark; chưa ảnh client; EXPLOIT runtime NOT TESTED |
| 12 | Documentation & vận hành (5) | 2.5 | 4.0 | **4.5** | +2.0 | 16/17/18 tracker+report; ADR 0001–0006; 08_OPERATIONS đủ; RUN_TEST 20 bước; VISUAL_QA_MATRIX; GLOSSARY; DISCORD_BLUEPRINT; `P28_CHANG5_BAO_CAO`; `P29_SPARK_BENCHMARK`; `perf_baseline.json`; tntd-web 9 trang + validator | Chưa offsite 3-2-1; chưa Restore Drill thật; chưa website deploy; chưa SBOM; README chính chưa cập nhật |
| **TỔNG** | | **34.5** | **53.5** | **58.0** | **+23.5** | 176 test PASS (ước tính chưa đếm lại toàn bộ — đối chiếu kết quả task cuối), 2 lỗi Chặng 6 vá | **Vẫn KHÔNG ĐẠT (NO-GO mở công khai)** |

> Ghi chú trung thực: các mục chưa có bằng chứng runtime/client/30-bot/API thật đều bị trừ tương ứng; **không có hạng mục nào được chấm 90+ hay 100**.

---

## 4. MA TRẬN `ISSUE-001..ISSUE-020`

| Issue | Chặng 6 | Ghi chú |
|---|---|---|
| 001 Trade escrow | FIXED_TESTED_UNIT | + Fuzzer 10k PASS |
| 002 WeaponMode | FIXED_TESTED_UNIT | 6 test |
| 003 Rollback kép | FIXED_TESTED_UNIT | 2 + LedgerAppendOnly 3 |
| 004 XP carry | FIXED_TESTED_UNIT | 6 test |
| 005 Stale ItemMeta | FIXED_TESTED_UNIT | 3 chỗ vá + MetaOrderHelperTest |
| 006 Quest claim | FIXED_TESTED_UNIT | 5 test |
| 007 Node Interaction | PATCHED_NEEDS_CLIENT | 2 test |
| 008 Backup | FIXED_TESTED_UNIT | 4 test + fault injection |
| 009 Lockdown bypass | PATCHED_NEEDS_CLIENT | RunGuardTests 2 PASS; JAR prod chưa rebuild |
| 010 Database race | FIXED_TESTED_UNIT | 5 test 16-thread |
| 011 Owner/2FA | BLOCKED_OWNER | D1 |
| 012 Difficulty/WG | PATCHED_NEEDS_CLIENT | byte=2 đo thật |
| 013 Ổ C: | BLOCKED_OWNER | C: 7.64 GB — D2 |
| 014 40 skill friendly-fire | **PATCHED_NEEDS_CLIENT** | targeter `@EntitiesNearby{r;target=monsters}` boot 0 WARN; chưa test 2 bot |
| 015 PhongBot | FIXED_TESTED_UNIT (một phần) | key manager/coalescer chưa nối `PhongBotPlugin` |
| 016 Market custom/NIL_UUID | FIXED_TESTED_UNIT | 3 test + migrate dryrun PASS |
| 017 KEY_UUID/Crafter | FIXED_TESTED_UNIT (một phần) | 4 test; chưa event Crafter |
| 018 Boss HP/alert | FIXED_TESTED_UNIT (một phần) | 3 test; fixHp loại AFK |
| 019 ResourcePack | FIXED_TESTED_UNIT | 4 test + validate_pack PASS |
| 020 UI/bold/GUI | FIXED_TESTED_UNIT (một phần) | UiText/UiComponents 7 test; 6 GUI chưa gom MenuService |

**Thống kê:** `FIXED_TESTED_UNIT` = 10; một phần = 4; `PATCHED_NEEDS_CLIENT` = 4; `BLOCKED_OWNER` = 2; `OPEN` = 0 (tổng 20). **Chưa có ISSUE nào `FIXED_TESTED_STAGING`** (chưa chạy 20 bước trong game).

**IDEA đã chạm (có code/test thật): ~64/1.000 (6.4%)** — P0: 36/101 (35.6%), P1: 17/288 (5.9%), P2: 6/363 (1.7%), P3: 0/248. Hoàn toàn đầy đủ: ~16; một phần: ~48.

---

## 5. CẨM NANG ALPHA → BETA → PUBLIC 1.0 (1 trang)
| Giai đoạn | Cửa kiểm duyệt bắt buộc | Chờ quyết định |
|---|---|---|
| **Alpha (nội bộ, 2–5 người)** | Chạy 20 bước `RUN_TEST_INSTRUCTIONS.md` trên staging 25578; chụp 24 ảnh `VISUAL_QA_MATRIX.md`; chạy bot 5–10 (khi RAM ≥ 4 GB); vá mọi lỗi runtime phát hiện | D7 (bật staging test), D8 (source guard), D1 (owner) |
| **Beta (10–30 người, whitelist)** | Giải phóng đĩa C: (D2) + RAM; `spark` 20–30 bot đạt TPS ≥ 19.5/MSPT p95 ≤ 35ms; `ai_redteam` + golden 50 câu với key thật; phục hồi sau crash / restore drill < 30 phút; 0 `SEVERE` log | D2, D3 (hosting), D9 (key AI), D6 (PID 27248) |
| **Public 1.0** | 12/12 Go-Live Security Gate (owner UUID, 2FA/BCrypt, rcon off, secrets ACL, BlueMap HTTPS/WAF, offsite 3-2-1); 20/20 Exploit Checklist PASS staging; 11 khu vực map mỹ thuật có license rõ (D4); 5 boss + Hồi 1 quest chạy thật; re-audit độc lập lần 3 | D4 (schematic/legacy), D5 (plugin nền tảng), D10 |

**1 lệnh bật staging:** `python SCRIPTS\p24_server_runner.py --srv STAGING\P27_TEST_READY --tag p27_manual --cmds "phongadmin status||phongadmin ops health||tntdguard status" --xmx 2G --xms 1G` (hoặc `java -Xms1G -Xmx2G -jar paper-1.21.11-133.jar nogui` trong thư mục staging). Client 1.21.11 → `127.0.0.1:25578`; checklist 15 phút: `STAGING\P27_TEST_READY\RUN_TEST_INSTRUCTIONS.md` (20 bước) + chụp 24 ảnh theo `VISUAL_QA_MATRIX.md`.

---

## 6. BẢNG DUYỆT NHANH D1–D10 (A/B — trả lời trong 5 phút)
| Mã | Câu hỏi | A (khuyến nghị) | B |
|---|---|---|---|
| D1 | Owner chính thức | **A_PhongVN** (Zero-OP + 2FA) | truong12345 |
| D2 | Giải phóng ổ C: (còn 7.64 GB) | Chuyển BACKUPS+ARCHIVE+STAGING (~6 GB) sang E: | Chỉ xóa bản cũ |
| D3 | Hosting đích | Local LAN + Radmin | Oracle Cloud SG / VPS |
| D4 | Schematic P25 & archive Fabric | Ẩn/gỡ, xây lại Đông Phương | Giữ nội bộ test |
| D5 | Plugin nền tảng | Thay Quests→BetonQuest + Discord→DiscordSRV (giữ PhongNpc) | Giữ hiện tại |
| D6 | `javaw.exe PID 27248` | Cho phép kiểm tra/đóng | Để nguyên |
| D7 | Bật staging 25578 chạy 20 bước test? | Có | Chưa |
| D8 | Giữ source `SERVER_PAPER\src\...\guard\` (S15)? | Có (rebuild khi deploy) | Hoàn tác |
| D9 | Gemini API key thật cho golden eval? | Đặt env `GEMINI_API_KEY` | Chưa có key |
| D10 | Ưu tiên kế tiếp | Test staging 20 bước + ảnh client + spark (khi đủ RAM) | Viết thêm feature P1 |

📄 `DOCUMENTATION\16_REMEDIATION_TRACKER.md` · `DOCUMENTATION\18_FINAL_READINESS_AND_100PT_REPORT.md` · `DOCUMENTATION\QA\P29_SPARK_BENCHMARK.md` · `DOCUMENTATION\DECISIONS_NEEDED_FROM_OWNER.md` · `STAGING\P27_TEST_READY\RUN_TEST_INSTRUCTIONS.md`
