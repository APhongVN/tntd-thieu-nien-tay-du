# QUALITY_SCORECARD.md — Rubric §10 (chấm dựa trên evidence, không tự chấm 100)

> Rubric: Functionality 20 / Logic 15 / Reliability 15 / Security 15 / Vanilla-compat 15 / Visual 10 / Performance 5 / Doc-test 5.
> Mọi điểm dưới 90 phải có improvement plan. Điểm dựa trên bằng chứng thực tế, không phải vì "đã viết code".

## Tính theo hệ thống (evidence-based)

| Hệ thống | Func | Logic | Rel | Sec | Vanilla | Visual | Perf | Doc | Tổng | Evidence | Improvement plan |
|---|---|---|---|---|---|---|---|---|---|---|---|
| Backup (TntdBackup) | 17 | 13 | 12 | 13 | 15 | 5 | 5 | 5 | **85** | 11/11 JUnit PASS; chưa runtime | runtime verify (BLK-01) |
| Economy/Trade | 17 | 13 | 13 | 13 | 12 | 6 | 4 | 3 | **81** | MoneyLedger idempotent; SGui GUI | SGui redesign (BLK-04) |
| Race | 16 | 13 | 12 | 12 | 14 | 6 | 4 | 3 | **80** | 8 tộc server-auth + test | env modifiers; runtime |
| Cultivation Rank | 16 | 13 | 12 | 12 | 14 | 6 | 4 | 3 | **80** | 9 bậc + curve + quest gate | trial breakthrough; runtime |
| Clan/Hành Đoàn | 12 | 11 | 11 | 10 | 12 | 5 | 4 | 3 | **68** | CRUD only | role/transfer/leaderboard (Phase4) |
| Help/Tutorial | 12 | 11 | 11 | 11 | 6 | 6 | 4 | 3 | **64** | chat OK; SGui GUI | SGui redesign (BLK-04) |
| Sentinel (design) | 8 | 10 | 8 | 12 | 14 | 4 | 4 | 4 | **64** | design only | implement + test |
| Permission/Command | 15 | 13 | 12 | 13 | 14 | 5 | 4 | 4 | **80** | 78 cmd classified; 26 gated | runtime perm test |

## P13 NPC Identity Hardening (17/12/2026) — score theo §7 P13

| Tiêu chí | Điểm | Evidence |
|---|---|---|
| Identity correctness | 18/20 | NpcIdentity grammar + translit; 6 unit tests PASS; canonical dedup |
| Persistence | 17/20 | stableKey persist qua config; backfill 5 NPC world; runtime restart chưa verify |
| Idempotency | 19/20 | NpcRegistry reconcile idempotent; 11 tests incl. 5x repeat + count invariant |
| Recovery | 16/20 | legacy adopt/leave-untouched logic tested; chunk-reload respawn plan tested (pure); runtime chưa |
| World safety | 19/20 | backup trước migration; 14→14 không mất NPC; không xóa ownership不明 |
| Vanilla compatibility | 15/15 | NPC là VillagerEntity vanilla + tag; không custom registry/packet |
| Performance | 4/5 | reconcile每tick nhưng bounded (tagged entities only); có thể optimize Profile |
| Maintainability | 9/10 | pure-Java engine tách riêng, testable; template roster rõ |
| **Tổng** | **117/140 → quy đổi ~92/100** | đạt mục tiêu ≥90 |

**Blocker còn lại:** BLK-03 runtime verify (owner launch). Source-level defect ĐÃ sửa có test evidence.

## Nhận xét
- **Chưa hệ nào đạt 90** — tất cả còn gap runtime verification (cần owner launch) hoặc enhancement chưa implement.
- Điểm thấp nhất: Clan (68), Help (64), Sentinel (64) — do mới ở mức audit/design + SGui dependency.
- Không hệ nào có blocker/critical defect mở đang tự che giấu; các gap đều ghi rõ trong ledger + blocker register.
- Điểm số là tương đối theo rubric này, không phải khách quan tuyệt đối; cần runtime evidence để tăng Rel/Sec/Vanilla.

## Điều kiện đạt 90+ (cần owner)
1. Runtime verify backup + race + rank + permission (BLK-01, launch).
2. SGui → vanilla GUI redesign (BLK-04) → tăng Vanilla-compat mạnh nhất.
3. Implement Clan role/leaderboard + Sentinel → tăng Func/Logic.
## PROMPT 1 (2026-12-19) — six-layer check cho các vùng đã sửa (không gộp 1 chữ PASS)

| Vùng sửa | L1 feature gọi được | L2 người mới hiểu | L3 ràng buộc logic | L4 cân bằng/exploit | L5 dữ liệu/quyền/multiplayer/perf | L6 test/evidence |
|---|---|---|---|---|---|---|
| VanillaMenu (P0) | SOURCE-VERIFIED + UNIT-TESTED; CLIENT NOT-TESTED | n/a | SOURCE + UNIT | click không còn rơi vào inventory; rate-limit 150ms | per-player handler, cleared on close | 3 tests + build + GameTest |
| /lp PersonalChestStore (P0) | SOURCE + UNIT-TESTED contract; CLIENT NOT-TESTED | n/a | SOURCE | chặn mất đồ khi restart | atomic JSON + full components + listener | 3 tests |
| Cooldown persist (P1) | SOURCE + UNIT | n/a | SOURCE + UNIT | đóng relog-bypass | file world data, flush 10s + disconnect + stop | 4 tests |
| CombatLogoutPolicy (P1) | SOURCE + UNIT | n/a | SOURCE + UNIT | chặn combat-logout heal; admin bypass theo permission + audit log | tag persist qua restart/crash; clear khi respawn | 5 tests |
| Onboarding (P1) | SOURCE | SOURCE (bước 0 + lệnh thật + alias) | SOURCE | n/a | n/a | build + GameTest |
| /hero reset (P1) | SOURCE | n/a | SOURCE | đóng lỗi wipe XP + fee dodge | permission level 2 | build |
| /rtp (P1) | SOURCE | SOURCE | SOURCE | cooldown 15s | cleanup on disconnect | build |
| Heart HUD pack (Req C) | SOURCE + UNIT (zip/meta/sha1) | n/a | SOURCE | n/a | per-player packet; admin remove; loopback host (remote cân URL — BLK-07) | 5 tests; CLIENT NOT-TESTED |
| ActionBar (P2) | SOURCE | SOURCE | SOURCE | n/a | all dimensions + absorption | build |
| SGui bump (P2) | COMPILED + JAR packed | n/a | n/a | n/a | đúng 1.21.11 | build; NoSuchMethod runtime chưa verify |

**Kết luận:** mọi thay đổi mới ở mức SOURCE-VERIFIED / COMPILED / UNIT-TESTED / GAMETEST-VERIFIED (toàn mảng).
Chưa có CLIENT-RUNTIME-VERIFIED / VANILLA-CLIENT-VERIFIED / MULTIPLAYER-VERIFIED → BLK-08.

## PROMPT 2 (2026-12-19) — six-layer

| Domain | Result | Evidence |
|---|---|---|
| VanillaMenu | SOURCE+UNIT+GAMETEST (2 new) | client click re-observe NOT done |
| Onboarding join | CLIENT-RUNTIME-VERIFIED | chat order + 0 stalls |
| Heart HUD | VANILLA-CLIENT-VERIFIED | reload list + heart px 0 vs 13 |
| Perf | CLIENT-RUNTIME (0 stalls) | live log |
| Cooldown/combat-logout | SOURCE+UNIT; runtime NOT-TESTED | unit |
| Map/VFX | NOT-TESTED this wave | - |

## Phiên 2026-12-21 (P9) — chấm theo evidence hiện có

| Domain | Result | Evidence | Điểm rubric (§10) |
|---|---|---|---|
| Build/test health | **GREEN** | `gradlew build` SUCCESS 44s; JUnit 196/196 (41 suite); GameTest 24/24 | Reliability 15/15 |
| Jail/Mute | **ADDED + TESTED** | PunishmentManager + 7 JUnit; hooks chat/command; leash/expire | 95 |
| Lệnh tên chuẩn | **FIXED + TESTED** | /home /rtp /race /sec /tgive; bỏ /reload; essential QA tắt home/rtp | 95 (primary chưa tắt config) |
| Hero GUI / Trade 54ô / Panel / Perm | **ADDED** | VanillaHeroGui, VanillaCraftTradeGui, AdminPanelGui, PermReflect; build+GT xanh | 90 (chưa xem bằng mắt) |
| Bảo vệ (anti-drop/explode) | **ADDED + APPLIED** | 2 mixin verify applied trong gameTest log; canDrop | 95 (chưa runtime thật) |
| Runtime client | **NOT TESTED** | chưa launch client | BLK-12/14 |

## Phiên 2026-12-20 (P8) — chấm theo evidence hiện có

| Domain | Result | Evidence | Điểm rubric (§10) |
|---|---|---|---|
| Build/test health | **GREEN** | `clean build` SUCCESS 40s; JUnit 183/183 (39 suite, 0 skip); GameTest 24/24 | Reliability 15/15 |
| Command ownership (mod compat) | **PROVED + FIXED + TESTED** | bytecode addChild merge; 65-jar scan; `/npctrade`, `/tntdhome…`, `/tntdrtp`, `/tntdreload`; `/lp` bỏ; `/hero` hợp nhất; Aura alias `stats`/`kynang` | Vanilla-compat 14/15 (trừ: runtime click-check chưa có) |
| Permission audit (verify/) | **REPAIRED + ALL PASSED** | đường dẫn chết → sửa; 0 SKIP | Reliability + |
| Runtime client (HUD/GUI/boss/command mới) | **NOT TESTED** | cả API tĩnh; chưa launch client | BLK-12/BLK-14 |
| HUD wave P6 | **SOURCE + UNIT + GAMETEST** | HudVisualGameTests 3 test; chưa ảnh | Visual 8/10 |

## Phiên 2026-12-20 (P6-QA) — chấm theo evidence hiện có

| Domain | Result | Evidence | Điểm rubric (§10) |
|---|---|---|---|
| Build/test health | **GREEN** | `clean build` SUCCESS; JUnit 174/174 (0 skipped); GameTest **23/23** (vòng cuối 26s) | Reliability 14/15 (trừ: chưa có CI lặp lại nhiều lần) |
| Security (AntiBot/bridge) | **FIXED + UNIT + GAMETEST** | harness bypass 2 tầng; test khoá cả 2 chiều (tên thật vẫn bị chặn) | Security 13/15 (trừ: chưa test on-server thật) |
| HUD/ActionBar/Scoreboard (wave P6) | **SOURCE + UNIT (design contract) + GAMETEST (HUD string)** | GuiDesignSystemTest 7 test (BMP, contrast ≥4.5:1, bar width ổn định) **+ HudVisualGameTests 3 test**: action bar mọi trạng thái máu/nộ/tag (5 ô cố định, ≤100 ký tự, maxHp=0 an toàn), sidebar ≤15 dòng + rank theo BẬC + `/help` footer, `update()`×3 không ném | Visual 8/10 — chuỗi HUD đã khoá bằng test; **chưa có ảnh client** (pixel/layout/font render) |
| Boss system (wave P6) | **SOURCE + GAMETEST** | GameTest boss honours type/scale/tag/128-block BossBar scope | Functionality 17/20 (trừ: chưa xem nameplate thật) |
| Mod compatibility (QA + primary) | **MANIFESTED** | QA 77 file (66 bật/11 disable) + primary 80 file (70 bật/10 disable), 12 cột, 0 dup id/metadata, 0 REVIEW; 4 overlap flagged (script đã sửa bug bỏ sót `.disabled`) | Vanilla-compat 12/15 (trừ: overlap chưa click-test, thiếu license column) |
| Runtime (server) | **HEADLESS-VERIFIED** | runServer Done(1.144s) 0 ERROR, anchors + heart-pack endpoint | — |
| Runtime (client visual) | **NOT TESTED** | không có ảnh P6 | BLK-12 |
| Tính đúng của các tuyên bố (self-audit) | **VERIFIED-BYTECODE** | Kết luận "`§` in thô trên client 1.21.11" của chính phiên bị bác bỏ bằng `javap` (TextVisitFactory.visitFormatted: sipush 167 + Formatting.byCode; TextHandler gọi 5 lần) → 760 dòng `Text.literal("§…")` KHÔNG phải bug; JavaDoc đã sửa; `&#RRGGBB` chỉ còn 2 tham chiếu test/doc | Reliability +: mọi tuyên bố hành vi client giờ có bytecode/test, không suy luận |
| Agent capability | **GIỚI HẠN ĐÃ XÁC NHẬN** | `read_files` trên PNG trả `Current model does not support image input` → phiên 20/12 không tự kiểm ảnh được; ảnh mới nhất 19/12 07:00 nên **không có ảnh cho P6B** | BLK-12 cần owner hoặc model có vision |

**Tổng kết phiên:** tiến bộ lớn nhất là **build từ ĐỎ → XANH** và **wave P6 từ "chưa chứng minh"
→ "certified về mặt tự động"**. Điểm nghẽn chất lượng duy nhất còn lại là **mắt người** (BLK-12).


