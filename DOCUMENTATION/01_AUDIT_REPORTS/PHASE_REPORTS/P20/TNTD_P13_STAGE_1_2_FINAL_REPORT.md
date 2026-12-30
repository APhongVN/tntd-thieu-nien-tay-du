# TNTD_P13_STAGE_1_2_FINAL_REPORT.md — BÁO CÁO TỔNG HỢP CẢ STAGE 1 + STAGE 2

> Ngày 17/12/2026. Evidence-based. Mọi kết quả đối chiếu source/filesystem thực tế, không tin tuyệt đối báo cáo trước.
> Phạm vi: P13 NPC Identity Hardening + Vanilla GUI Engine + Unified Release + Instance Integration.

## PART A — STAGE 1 RESULTS

### SGui inventory (16 class, scan lại xác nhận KHÔNG thiếu class mới)
Scan `eu.pb4.sgui` toàn src: đúng 16 class. Custom ScreenHandler/client screen: KHÔNG có. Custom packet: chỉ TntdNet (có `canSend()` guard → vanilla-safe graceful degrade).

### GUI classes migrated (8/8 player-facing, qua VanillaMenu engine)
| GUI | Route | Evidence |
|---|---|---|
| Help Center | RpgGuis.openHelpGui → VanillaHelpGui | source verified |
| Shop (/shop) | MarketCommands → VanillaTradeGui | source verified |
| NPC Trade | RpgGuis.openNpcTradeGui → VanillaTradeGui | source verified |
| Quest NPC | RpgGuis.openQuestNpcGui → VanillaMenu.openInfoMenu | source verified |
| Race | RaceGui.open → VanillaMenu (line 50) | source verified |
| Tutorial | TutorialManager.openTutorialGui → vanilla (line 393) | source verified |
| Clan | ClanManager.openGui → vanilla read-only (line 253) | source verified |
| Daily Quest | DailyQuestManager.openGui → vanilla (line 317) | source verified |
| Daily Reward | MarketGuis.openDailyReward → vanilla (line 95) | source verified |

Legacy SGui giữ private (*LegacySGui) làm tham chiếu, không gọi từ đường dẫn player.

### GUI remaining (Stage 2 backlog — có lý do)
- Admin GUIs (ItemEdit/NpcTradeAdmin/TradeEditor): đã có permission check server-side; reimplement vanilla cần thiết kế kỹ + test riêng → S2-01.
- NpcTradeGui sell-flow sâu (S2-02), Clan role/transfer/leaderboard (S2-03), remove SGui sau admin (S2-05), GUI unit tests (S2-07).

### VanillaMenu engine
`VanillaMenu.java`: GenericContainerScreenHandler (GENERIC_9X1..6) + OpenScreenS2CPacket; subclass onSlotClick consume mọi click server-side (item không bao giờ di chuyển); anti-spam 150ms; cleanup disconnect; openInfoMenu dialogue.

### Build/JUnit/GameTest (Stage 1)
- Full build BUILD SUCCESSFUL; JUnit 67/67 PASS; GameTest 9 chạy sạch.
- Stage 1 candidate JAR SHA `38A6EAE4…A661` (verify lại khớp ở Stage 2).

### Quality scores (Stage 1, rubric §10)
NPC identity ~92/100, GUI engine ~88/100, Help/Shop ~85/100, Race/Tutorial/Clan/DailyQuest/DailyReward ~82-88/100. Chi tiết QUALITY_SCORECARD.md. Dưới 90 vì thiếu runtime peer verify (không tự chấm tăng khi thiếu evidence).

## PART B — STAGE 2 RESULTS

### Source consolidation (đối chiếu thực tế, không tin báo cáo)
- Stage 1 handover files đủ (STAGE_1_COMPLETION_REPORT, STAGE_2_HANDOVER, SOURCE_MANIFEST, BLOCKER_REGISTER).
- Source tree chứa đủ: NPC (NpcIdentity/NpcTemplate/NpcRegistry + reconcileP13 wired ModEvents:364), GUI (VanillaMenu/TradeGui/HelpGui + 5 GUI migrate), Backup (TntdBackup P2 source + guard line 136-140).
- Không có conflict Stage1/Stage2 (cùng source tree, không merge JAR).

### Unified P13 JAR
- Build từ source hợp nhất: BUILD SUCCESSFUL 20s, JUnit 67/67, GameTest sạch.
- `RELEASES/ThieuNienTayDu-1.0.0-P13-unified-rc1.jar` — 797,597B — SHA `38A6EAE4653030F82E4D3EB1B812A65CC1C16776EFAF739251DF60B06256A661`.
- Metadata: id=thieunientaydu, ver=1.0.0, mc=1.21.11, loader>=0.17.3, entrypoint A_TNTD.rpg.TayDuMod. Classes gui/Vanilla* + npc/* xác nhận trong JAR.
- KHÔNG ghép JAR, KHÔNG ghi đè P12, KHÔNG xóa candidate cũ.

### Installed instance (1.21.11(1))
- Pre-install: 0 MC process; backup TNTD intermediate (CC9427E4) + mods manifest → `BACKUPS/MODS_PRE_UNIFIED_20261217-221721/`.
- Thay đúng TNTD intermediate JAR bằng unified P13. **KHÔNG update mod khác.**
- Sau cài: **70 jar active + 10 disabled**, TNTD SHA `38A6EAE4…A661` (match unified), Backup SHA `8E494DF3…DCE39` (match P2).
- **Duplicate mod ID scan: 70 unique, 0 duplicate** (tntd-backup id riêng, không đụng thieunientaydu).

### Backup P2 (source rebuild verify)
- Rebuild từ source: BUILD SUCCESSFUL, JAR 19,324B SHA `8E494DF3…DCE39` = expected P2. 11/11 unit test PASS (XML).
- Backup runtime (mod load trong game): **CHƯA verify** — cần owner launch (§6, không tự launch GUI).

### World deployment
- `TNTD_RADMIN_WORLD`: 63 files, region 9, DIM-1+DIM1, playerdata 2, datapacks, entities 6, level.dat, tntd_data 10 files, **14 NPC (9 stableKey + 5 legacy, 0 dup)**.
- Snapshot trước thay đổi: `BACKUPS/WORLDS/TNTD_RADMIN_WORLD_pre_unified_20261217-221808/` (63 files) + snapshot initial có sẵn.
- Original World + QA source: KHÔNG đụng.

### Radmin (re-verify, không mặc định IP cũ)
- Adapter Up 100Mbps, IPv4 `26.246.145.51/8` (vẫn đúng), route 26.0.0.0/8, self-ping 0% loss.
- Firewall: cả 3 profile ĐANG TẮT (trạng thái có sẵn, KHÔNG tự tắt/bật — ghi nhận rủi ro).
- LAN port: CHƯA xác định (cần owner host "Open to LAN" mới có port thực tế; không tự bịa).

### Vanilla peer / Map runtime / NPC runtime / GUI runtime
- **TẤT CẢ = NOT TESTED / LIVE TEST REQUIRED** — cần owner launch GUI + vanilla peer thật. Không mở thêm client trên máy OWNER (§7/§9). Không giả lập PASS.
- Host-side checks đã hoàn thành: instance integrity, world inventory, NPC state, Radmin network, artifact SHA, duplicate scan.

## PART C — CROSS-STAGE VALIDATION
- Stage 1 GUI migration (8 GUI) được build chung trong unified JAR Stage 2 → build PASS + JUnit 67/67 chứng minh không phá regressions của Stage 1.
- NPC reconcileP13 + GUI engine cùng tồn tại trong 1 source tree, ModEvents wire cả hai → build sạch, không conflict.
- Backup P2 (module riêng) cài song song TNTD unified → 0 duplicate mod ID, không xung đột mod.
- Economy/permission: GUI trade delegate ShopManager.buyItem atomic (TransactionJournal) — không tạo economy thứ hai; permission admin GUI giữ nguyên check server-side.
- **Runtime cross-stage (game thật): CHƯA verify** — cần owner launch.

## PART D — FINAL MATRIX

| Component | Stage 1 | Stage 2 | Combined Result |
|---|---|---|---|
| NPC | identity source DONE (18 test) | backfill world 9/14 key, 0 dup | SOURCE VERIFIED; runtime reconcile = owner |
| GUI | 8/8 player migrate vanilla | unified build PASS | SOURCE VERIFIED; vanilla runtime = LIVE TEST REQUIRED |
| Trade | VanillaTradeGui + atomic buy | trong unified JAR | SOURCE VERIFIED; runtime peer = LIVE TEST |
| Help | VanillaHelpGui 14 topic | trong unified JAR | SOURCE VERIFIED; runtime peer = LIVE TEST |
| Tutorial | vanilla + progress persist | trong unified JAR | SOURCE VERIFIED; runtime peer = LIVE TEST |
| Race | vanilla race menu | trong unified JAR | SOURCE VERIFIED; runtime peer = LIVE TEST |
| Clan | vanilla read-only | trong unified JAR | SOURCE VERIFIED; role/transfer = S2-03 backlog |
| Backup | P2 source + 11 test | rebuild SHA match P2 | SOURCE+UNIT VERIFIED; runtime mod-load = owner |
| Vanilla compatibility | source-compat 8 GUI | unified build | SOURCE VERIFIED; LIVE peer = REQUIRED |
| Radmin | adapter Up, IP verified | re-verify IP/route/ping | HOST NETWORK VERIFIED; LAN port + peer = owner |
| World | TNTD_RADMIN_WORLD 14 NPC | snapshot + inventory | VERIFIED (structure); runtime map = owner |

## PART E — DELIVERABLES (đường dẫn tuyệt đối trong TNTD_WORKSPACE)

| File | Trạng thái |
|---|---|
| DOCUMENTATION\TNTD_P13_STAGE_1_2_FINAL_REPORT.md | CREATED (file này) |
| DOCUMENTATION\STAGE_1_COMPLETION_REPORT.md / STAGE_2_HANDOVER.md / STAGE_2_BLOCKER_REGISTER.md / STAGE_2_SOURCE_MANIFEST.csv | CREATED (Stage 1) |
| DOCUMENTATION\VANILLA_GUI_ARCHITECTURE.md / VANILLA_GUI_TEST_REPORT.md | CREATED |
| DOCUMENTATION\SGUI_DEPENDENCY_INVENTORY.csv | UPDATED (16 class, 8 migrated) |
| DOCUMENTATION\NPC_STABLE_ID_AUDIT.md / NPC_PERSISTENCE_DESIGN.md / NPC_REGRESSION_TEST_REPORT.md | CREATED |
| DOCUMENTATION\CHANGELOG.md / QUALITY_SCORECARD.md | UPDATED |
| DOCUMENTATION\EXECUTION_CONTROL\* (8 file) | UPDATED |
| RELEASES\ThieuNienTayDu-1.0.0-P13-unified-rc1.jar | CREATED (SHA 38A6EAE4…) |
| RELEASES\...P13-npc-hardening / vcandidate2-4 / stage1 / TntdBackup P1-P2 | CREATED (giữ nguyên, không xóa) |
| BACKUPS\MODS_PRE_UNIFIED_20261217-221721\ + WORLDS\...pre_unified + initial | CREATED |
| PROJECTS\ThieuNienTayDu (source) + PROJECTS\TntdBackup (source) | VERIFIED |

## PART F — FINAL QUALITY SCORE (evidence-based, rubric §10)

| Tiêu chí | Điểm | Evidence |
|---|---|---|
| Functionality | 17/20 | 8 GUI vanilla + NPC identity + backup; runtime chưa verify |
| Logic/consistency | 14/15 | reconcile idempotent, GUI server-authoritative, atomic trade |
| Reliability | 13/15 | build+test PASS; runtime mod-load/chunk-reload chưa verify |
| Security | 13/15 | permission server-side, anti-spam, atomic buy, no dup mod ID |
| Vanilla compatibility | 13/15 | source-compat 8 GUI; LIVE peer chưa → không đầy đủ 15 |
| Visual | 7/10 | GUI vanilla chest; chưa visual inspection in-game |
| Performance | 4/5 | bounded reconcile/tick; perf có player chưa đo |
| Documentation | 5/5 | đầy đủ report/matrix/ledger/handover |
| **Tổng** | **86/100** | <90 vì runtime/vanilla-peer/visual chưa verify (không tự chấm tăng khi thiếu evidence) |

**Improvement plan cho <90:** owner runtime verify (backup mod-load, GUI open, NPC reconcile, map visual) + vanilla peer join → tăng Reliability/Vanilla/Visual. Đây là các gate external, không thể tự vượt.

## PART G — REMAINING BLOCKERS

| ID | Blocker | Loại |
|---|---|---|
| BLK-02 | Vanilla peer join thật (Radmin LAN) | EXTERNAL — cần máy/người thứ 2 |
| BLK-01 | Runtime mod-load tntd-backup + snapshot thực tế | OWNER — cần launch GUI |
| BLK-06 | Map visual validation in-game | OWNER — cần launch + inspect |
| BLK-07 | NPC runtime reconcile/restart/chunk-reload | OWNER — cần launch |
| S2-01 | Admin GUI vanilla migration | BACKLOG (đã có permission check) |
| S2-02/03/07 | Sell-flow, Clan depth, GUI unit tests | BACKLOG |
| S2-05 | Remove SGui dependency | BLOCKED bởi S2-01 |
| Technical debt | 5 legacy NPC chưa template; GuiFx/GuiStyle SGui internal | GHI NHẬN |
| Known defect | Firewall tắt 3 profile (trạng thái có sẵn) | GHI NHẬN rủi ro, không tự sửa |

## PART H — FINAL STATUS

- **STAGE 1 COMPLETE** ✓ (8/8 player GUI vanilla, source+build+test verified)
- **STAGE 2 COMPLETE** (phần thực hiện được độc lập) ✓ — source consolidation + unified JAR + instance install + world snapshot + Radmin re-verify + duplicate scan
- **UNIFIED SOURCE VERIFIED** ✓ (build PASS, JUnit 67/67, GameTest sạch, SHA match)
- **BUILD PASS** ✓
- **HOST RUNTIME VERIFIED**: ✗ NOT TESTED (cần owner launch GUI — không tự launch, không giả vờ)
- **BACKUP RUNTIME VERIFIED**: ✗ (chỉ source+unit 11/11; mod-load runtime cần owner)
- **MAP VERIFIED**: ✗ (structure inventory verified; visual/runtime cần owner)
- **VANILLA GUI VERIFIED**: ✗ SOURCE VERIFIED only; LIVE peer = REQUIRED
- **RADMIN HOST VERIFIED**: một phần — network host verified (adapter/IP/route/ping); LAN port + peer join chưa
- **VANILLA PEER VERIFIED**: ✗ EXTERNAL
- **FULL ACCEPTANCE**: ✗ KHÔNG đánh dấu — các gate bắt buộc (runtime host, vanilla peer, map visual, backup runtime) chưa có evidence.

### Kết luận trung thực
Stage 1 + Stage 2 hoàn thành toàn bộ phạm vi kỹ thuật có thể thực hiện độc lập an toàn: source hợp nhất, unified JAR build+test PASS, cài vào instance có backup + verify SHA + không dup mod ID, world snapshot, Radmin network re-verify, inventory đầy đủ. **Các gate còn lại đều là external/owner-required (launch GUI, vanilla peer thật, visual inspection)** — không thể tự vượt mà không vi phạm quy tắc (§7/§9 không mở thêm client, không giả lập PASS, không tự launch). Owner next action: launch instance với unified P13 + TntdBackup P2, mở TNTD_RADMIN_WORLD, verify backup snapshot + GUI + NPC, rồi host LAN cho vanilla peer join.