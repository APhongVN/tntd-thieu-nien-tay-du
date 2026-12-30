# TNTD_CUMULATIVE_PROMPT1_TO_4.md — Báo cáo tổng hợp Prompt 1 → 4 (2026-12-19)

Nguồn sự thật kỹ thuật: `EXECUTION_CONTROL/` (STATE, LEDGER, TIMELINE, NEXT_ACTION, BLOCKERS),
`PROMPT1_AUDIT_AND_FIX_REPORT.md`, `PROMPT2_AUDIT_FIX_QA_REPORT.md`, `PROMPT3_RESUME_VISUAL_QA.md`,
`EXECUTION_CONTROL/PROMPT4_PROGRESS.md`. Tài liệu này TỔNG HỢP, không thay thế các báo cáo gốc.

## Phần A — Lịch sử

### Prompt 1 (2026-12-19 00:38–02:05) — Audit + fix trực tiếp
- Mục tiêu: audit source, sửa lỗi P0/P1, requirement C (ẩn tim vanilla cho player thường).
- Phát hiện: VanillaMenu handler không được cài (P0), /lp chest chỉ RAM (P0), cooldown reset
  khi disconnect (P1), không heal-on-join + combat-logout (P1), /chonnghe chết + tutorial bỏ
  bước 0 (P1), /hero reset mở (P1), /rtp desync (P1), log NPC flood mỗi tick (P2).
- Kết quả: JUnit 135/135, GameTest 12/12; candidate `prompt1-rc1` (D71EB277…, 844,221 B).
- Requirement C làm bằng server resource pack từ loopback host (peer LAN cần URL — BLK-07).
- Kết luận cũ bị sửa sau: một số claim "fixed" của P1 có regression (xem P2 D-01).

### Prompt 2 (2026-12-19 02:24–04:05) — Independent audit + runtime QA
- Tìm ra **P0 regression của Prompt 1**: `VanillaMenu rows=0` → mọi GUI vanilla mất slot
  (FIXED + 2 GameTest). Ordering race heart-pack sau JOIN (FIXED ensureServerInit), fd leak
  + NPC scan mỗi tick gây stall 20s (FIXED cadence 100 tick), join chat flood 20 dòng
  (FIXED welcome-first).
- Runtime QA thật: singleplayer copy (welcome-first, 0 stalls) + **vanilla client không TNTD**
  trên dedicated server (pack prompt → accept → reload list → hearts 0, control 13).
- JUnit 135/135, GameTest 14/14; candidate `prompt2-rc1` (3D311C5C…, 847,247 B).
- Chưa làm: map/VFX runtime (BLK-10), manual Yes-click (BLK-09).

### Prompt 3 (2026-12-19 ~11:59–12:12) — Resume + certify wave bị ngắt
- Phát hiện phiên ngắt (nhãn PROMPT4 06:52–07:12) đã sửa 12 file + 1 test mà không ghi báo cáo.
- Verify hash 143 file; chạy lại `clean build`: SUCCESS, **JUnit 139/139**, GameTest 14/14,
  hash JAR tái lập `3DDF6B27…` → wave mana/atomic-config/quest-chain được công nhận.
- Wave nội dung: skill mana thật (Balance.manaCost clamp [10,250], charge-on-accept),
  **ult bay gate chỉ "Phi Thiên"** (trước: mọi tướng đều bay), khử trùng audio ult,
  AtomicJsonFile cho Quest/Tutorial/Boss/NPC/Treasure, starter quest chain, Tutorial vanilla GUI.
- Candidate `prompt3-rc1` (3DDF6B27…, 848,270 B). Checkpoint PROMPT3_20261219-20261219-115941/PRE.
- Runtime QA client vẫn CHƯA chạy (BLK-12/T-064) — không tuyên bố hoàn tất.

### Prompt 4 (phiên này) — Gameplay polish + persistence parity + tổng hợp
- **P4-A RaceManager.cast**: trước đây charge mana + cooldown TRƯỚC khi apply effect và cooldown
  chỉ sống trong RAM. Nay: apply trước → charge sau (parity SkillEngine); cooldown persist qua
  RaceStore (`cd` field, file cũ tương thích); thông báo thiếu mana nhất quán "Linh Khí".
- **P4-B Persistence**: `NpcTradeGui.saveOffers` + `TradeEditorGui` còn dùng FileWriter →
  chuyển AtomicJsonFile. Dọn import thừa HomeWarpManager/PvPManager.
- **GameTest cập nhật**: `everyRaceAbilityConsumesManaAndDisconnectClearsCooldown` đổi semantics
  đúng design mới: cooldown race PHẢI sống qua disconnect (anti-abuse), test assert lại.
- Build: `gradlew clean build` SUCCESS; **JUnit 141/141** (28 suite), **GameTest 14/14**;
  candidate `prompt4-rc1` SHA `683FFA22499FBE167B5C4AB44DA31E78C16C85E63D8EF1497D7146C527E99905`
  (848,915 B). Checkpoint trước sửa: `BACKUPS/PROMPT4_20261219-121817`.
- Audit lệnh: 150+ lệnh registered; mọi lệnh §e/command trong text người chơi đều tồn tại
  (/ah /chontoc /chontuong /chonnghe /daily /dailyquest /quest /hero /hoso /pvp /shop /skill
  /tutorial /tythi /castskill…). WorldBaker NPC dialog chỉ trỏ /chonnghe (có thật).
- CHƯA làm trong phiên: runtime QA client (BLK-12), mod manifest đầy đủ (§6 prompt), nghiên
  cứu onboarding/level-design áp dụng vào map (cần runtime QA trước).

## Phần B — Candidate

| Candidate | SHA-256 (rút gọn) | Size | Test tại lúc build | Trạng thái |
|---|---|---|---|---|
| prompt1-rc1 | D71EB277…284B | 844,221 | 135 JUnit / 12 GT | STAGING, có P0 regression (P2 tìm ra) — KHÔNG dùng |
| prompt2-rc1 | 3D311C5C…FF214 | 847,247 | 135 JUnit / 14 GT | STAGING, đã QA runtime (P2) |
| visual-quality-a4-rc2 | 3DDF6B27…904E | 848,270 | (build bị ngắt, test không xác nhận) | nhãn cũ — cùng hash prompt3-rc1 |
| prompt3-rc1 | 3DDF6B27…904E | 848,270 | 139 JUnit / 14 GT (P3 build lại) | STAGING |
| **prompt4-rc1** | **683FFA22…9905** | **848,915** | **141 JUnit / 14 GT (clean build)** | **STAGING — MỚI NHẤT, chưa cài primary** |

Primary instance JAR (38A6EAE4…A661, P13) KHÔNG đổi trong suốt P1–P4. World gốc không đụng.

## Phần C — Chất lượng từng hệ thống

| Hệ thống | Source | Test | Client runtime | Giới hạn còn lại |
|---|---|---|---|---|
| Người mới/tutorial | TutorialManager resumeOnJoin, vanilla GUI, welcome-first | VanillaMenuGameTests 2 | P2 log welcome-first; ảnh onboarding prompt4 chưa có | BLK-12 |
| GUI/HUD | VanillaMenu rows-fix, ActionBar HP/MP/rage | VanillaMenuEngineContractTest 3 | click chưa re-observe trên client | BLK-12 |
| Health/mana | Balance.manaCost, regen 5/4 per s, full mana non-combat join | ManaCostPolicyTest 3 | cast thực tế chưa observe | BLK-12 |
| Tướng/kỹ năng | HeroTable 10, SkillBook 40 chiêu, UNLOCK {1,1,3,5}, charge-once, Phi Thiên gate | 141 JUnit | VFX cast chưa observe | xem C1 |
| Quest/NPC | starter chain 3 bước, NPC dialog chỉ /chonnghe (đúng lệnh) | KiepNan/NpcIdentity/NpcRegistry tests | quest flow chưa re-run | BLK-12 |
| Economy/item | atomic trade offers/editor (P4-B), TransactionJournal | Shop/Transaction tests | — | — |
| Cultivation/rank | RaceStore cooldown persist (P4-A), cap 5 | RaceCastCooldownTest 2 mới + 3 + 2 GT | — | — |
| Boss/kiếp nạn | KiepNanEngine atomic, Boss init-cycle | KiepNanGameTests (GT) | — | — |
| Map/đường | HubGeometry/ArenaRoadDecor contract, bake anchor stable | world contract tests | ảnh P2/A4 có; prompt4 chưa | BLK-12 |
| VFX/audio | VfxSequence 6 pha, Wukong budget, khử trùng growl, flight gate | WukongUltimateVfxTest | chưa observe | ngày/đêm, xa/gần |
| Persistence | 11+ store atomic; corrupt không ghi đè | store tests, PersistenceMetricsTest | crash-during-write chưa test chủ động | — |
| Mod/compat | QA profile tối giản (fabric-api + TNTD) | GT chạy Fabric 1.21.11 | P2 vanilla client OK | manifest §6 chưa lập |
| Hiệu năng | NPC cadence 100 tick, 0 stalls (P2), mana loop 1s | — | log sạch | MSPT dài hạn |

### C1 — Tướng/kỹ năng (tóm tắt; số chi tiết xem SkillBook/HeroTable)
- 10 tướng + hệ số damage: Ngộ Không 1.10, Bát Giới 0.95, Lão Quân 1.05, Ngọc Hoàn 0.90,
  Phi Thiên 1.00, Như Lai 0.95, Bạch Cốt 1.05, Hằng Ma 1.18 (cdMul 1.15), Lục Nhĩ 1.12
  (cdMul 0.65), Tam Tạng 0.85.
- Mở khóa: chiêu 1-2 bậc 1, chiêu 3 bậc 3, ult bậc 5. Mana cost = 80% mana hồi trong cooldown,
  clamp [10,250]; max 300; hồi 5/s đứng yên, 4/s di chuyển.
- Khả năng dùng: early (cd 5–8 → 20–32 mana) cast được ngay; mid (15–22 → 60–88) cần regen;
  end (ult 36–50 → 144–200) không spam được 4 chiêu liên tiếp (tổng > 300) — đúng chủ đích.
- Phản hồi đúng: thiếu mana/locked/on-cd/dash-bị-chặn → báo rõ, KHÔNG trừ gì; cast thành công
  → trừ mana + đặt cooldown đúng một lần (cast() là điểm duy nhất; 5 đường gọi đều đi qua nó;
  TntdNet có rate-limit riêng chống spam packet).
- Race ability dùng cùng pool mana (25–45, cd 3–6s), cooldown đã persist (P4-A).

## Phần D — Bằng chứng trực quan

Ảnh đã xem/đối chiếu (đường dẫn tương đối TNTD_WORKSPACE):
- `TEST_RESULTS/P2_QA_20261219/01_first_join.png … 33_day_pack.png` — onboarding P2 (welcome
  panel, pack prompt, vanilla vs control hearts 0/13). Đã phân tích bằng `tools/p2_see.py`.
- `TEST_RESULTS/VISUAL_QUALITY_A4/in_game/001_spawn.png … 013_hub_aerial.png` — hub/spawn
  trước wave P3; `011_spawn_pad_noon_clean.png` đọc lại trong P3 (bố cục hub/pad/portal rõ,
  mean luma 62, không có vùng trắng/lỗi render).
- `TEST_RESULTS/VISUAL_QUALITY_A4/client_qa/` — 5 ảnh F2 in-game + crash report panda-anti-exploit
  (không phải TNTD; đã tách khỏi QA profile).
- Prompt 4: KHÔNG chụp mới (client chưa chạy — BLK-12). Ảnh "trước" cho wave sau chính là
  bộ 011/013 trên; so sánh "sau" cần session QA với prompt4-rc1.

## Phần E — Bàn giao

### File thay đổi trong Prompt 4 (source)
- `src/main/java/A_TNTD/rpg/races/RaceStore.java` — cooldown persist (`cd`), getter/setter,
  Record.cooldownEnd, load tương thích file cũ.
- `src/main/java/A_TNTD/rpg/races/RaceManager.java` — cast(): apply effect trước, charge sau;
  cooldown đọc từ store; tách `applyRaceEffect()`; thông báo Linh Khí.
- `src/main/java/A_TNTD/rpg/gui/NpcTradeGui.java`, `gui/TradeEditorGui.java` — AtomicJsonFile.
- `src/main/java/A_TNTD/rpg/systems/HomeWarpManager.java`, `systems/PvPManager.java` — bỏ import thừa.
- `src/main/java/A_TNTD/rpg/gametest/RaceOtherGameTests.java` — semantics cooldown qua disconnect.
- `src/test/java/A_TNTD/rpg/races/RaceCastCooldownTest.java` — MỚI, 2 test.
- Tool phụ: `p4_audit_cmds.ps1`, `p3_count_tests.ps1`, log `p4_build.log`, `p4_clean*.log`.

### Checkpoint / phục hồi
- Trước khi sửa P4: `BACKUPS/PROMPT4_20261219-121817/MANIFEST_SRC_SHA256.txt` (144 file).
- Rollback: khôi phục 6 file từ manifest trên (git HEAD 3fcd00d không đủ — tree dirty từ trước).
- Candidate cuối: `STAGING/ThieuNienTayDu-1.0.0-prompt4-rc1.jar` (683FFA22…, 848,915 B).
  KHÔNG cài vào primary; primary vẫn 38A6EAE4… (P13).

### Việc chưa hoàn thành (không đánh dấu xong)
1. **BLK-12/T-064 — runtime QA client với prompt4-rc1**: launch
   `prismlauncher.exe --launch TNTD_P2_QA_20261219 --world TNTD_P2_QA_WORLD` (mods profile cần
   nâng lên 683FFA22 trước khi chạy — hiện đang là 3DDF6B27 của P3). Checklist: GUI journey,
   HUD/mana cast thực tế, race ability qua restart, map, VFX Ngộ Không + 1 chiêu khác.
2. Mod manifest đầy đủ theo cột prompt §6 (filename|id|version|…|license|load result).
3. Nghiên cứu NNGroup onboarding + Unity level design áp dụng cụ thể vào map/tutorial
   (chờ có ảnh runtime để so trước/sau).
4. BLK-07 (LAN heart-pack URL), BLK-09 (manual Yes) — owner.
5. QA profile sạch mới (§6) — profile TNTD_P2_VANILLA_QA_20261219 đã đạt mục đích vanilla;
   manifest + launch-matrix còn thiếu.