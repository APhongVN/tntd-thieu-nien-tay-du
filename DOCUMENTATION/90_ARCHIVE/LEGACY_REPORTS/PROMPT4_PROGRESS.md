# PROMPT4_PROGRESS.md — điểm tiếp quản theo nhóm (Prompt 4)

## TRẠNG THÁI CUỐI PHIÊN (cập nhật 12:45) — các nhóm ĐÃ XONG
- Nhóm 1 verify filesystem ✓; Nhóm 2 kỹ năng/mana ✓ (audit + không cần sửa thêm, cast đúng);
  Nhóm 3a audit lệnh ✓ (mọi lệnh hợp lệ); Nhóm 3b P4-A/P4-B ✓; build cuối ✓
  (clean build SUCCESS, JUnit 141/141, GameTest 14/14, JAR 683FFA22 848,915 B);
  candidate prompt4-rc1 staged ✓; QA profile TNTD_P2_QA_20261219 = 683FFA22 ✓;
  báo cáo tổng hợp TNTD_CUMULATIVE_PROMPT1_TO_4.md ✓; STATE/LEDGER(T-065..069)/TIMELINE/
  CHANGELOG/BLOCKERS(BLK-12 updated, BLK-13 mới)/SESSION_RECOVERY/NEXT_ACTION ✓.
- Việc CÒN LẠI (Prompt 5): BLK-12 runtime QA client (profile sẵn sàng, launch lệnh ở
  NEXT_ACTION), BLK-13 mod manifest §6, nghiên cứu onboarding/level-design, owner BLK-07/09.
- Lưu ý git: RaceStore/RaceManager/RaceOtherGameTests/RaceCastCooldownTest nằm trong nhóm
  file untracked/dirty từ trước nên không hiện trong `git status` đã filter — vẫn đã sửa thật
  (xác nhận qua build + test + hash candidate).
# PROMPT4_PROGRESS.md — điểm tiếp quản theo nhóm (Prompt 4)

## NHÓM 2+3b — DONE (build 05:20 UTC, JUnit 141/141)
- P4-A RaceManager.cast: effect-apply trước, charge mana+cooldown sau; cooldown persist qua
  RaceStore (`cd` field, file cũ đọc = 0); thông báo thiếu mana dùng "Linh Khí" + hiện số có.
  Test mới RaceCastCooldownTest 2/2.
- P4-B NpcTradeGui.saveOffers + TradeEditorGui → AtomicJsonFile; dọn import FileWriter/Writer
  thừa ở HomeWarpManager/PvPManager (đã grep sạch).
- Checkpoint trước sửa: BACKUPS/PROMPT4_20261219-121817 (144 file manifest).
- Build: `gradlew compileJava compileTestJava test` SUCCESS 5s; JUnit 141/141 (28 suite), 0 fail.
  CHƯA chạy clean build + GameTest + stage candidate — làm sau khi xong nhóm lệnh.

## NHÓM 3a — Audit lệnh (p4_audit_cmds.ps1): KẾT QUẢ
- 150+ lệnh registered (danh sách trong output trên). Text tham chiếu §e/command trong
  TutorialManager/RpgGuis đều OK (/ah /chontoc /chontuong /chonnghe /daily /hero /hoso /pvp
  /shop /skill /tutorial /tythi /quest /dailyquest đều có).
- WorldBaker NPC dialog: chỉ ra /chonnghe (OK). Không tìm thấy sign click-event chạy lệnh
  trong WorldBaker/TntdHubPrototype/RealmInteriorBaker (grep 0 kết quả).
- STILL TODO nhóm 3: đối chiếu tutorial "Mở tại: Đài Thiên Mệnh" với vị trí hub thật;
  kiểm tra quest story_travel ("đường đá đến Hoa Quả Sơn") khớp đường bake thật.
# PROMPT4_PROGRESS.md — điểm tiếp quản theo nhóm (Prompt 4)

## Nhóm 1 — Xác minh filesystem: DONE (2026-12-19 ~12:20)
- Branch `release/v1.0.0-stabilization` @ 3fcd00d, dirty 103 entries (bảo toàn).
- Candidate prompt3-rc1 = `3DDF6B27…` ✓; build/libs chưa có JAR (clean build của P3 đã bị xoá.libs? — không, build/libs chứa JAR lúc 12:0x; kiểm tra lại khi cần).
- Prompt 3 HOÀN TẤT phần certify; runtime QA client (T-064/BLK-12) vẫn CHƯA chạy — Prompt 4 ghi nhận là chưa làm, không lặp lại tuyên bố.
- AI_HANDOVER/00–18 tồn tại (đọc khi cần thiết kế).

## Nhóm 2 — Kỹ năng/mana: ĐANG LÀM
Đã đọc: SkillEngine.cast (charge-on-accept đúng 1 lần; reject trước = không mất gì),
Balance.manaCost, SkillBook (10 tướng × 4 chiêu, cdMul 0.65/1.0/1.15), Skill.effectiveCooldown,
UNLOCK={1,1,3,5}, MAX_MANA=300, regen 5 đứng/4 chạy mỗi 1s (ModEvents:512-533),
full mana on non-combat join (ModEvents:588). Các đường gọi cast: ModCommands /castskill,
RpgGuis, TntdNet (rate-limit LAST_CAST), SkillKitManager item, tất cả đi qua cast() 1 lần.

### Phát hiện P4-A (SẼ SỬA): RaceManager.cast không dùng Balance
- RaceManager.cast (dòng 71-104): charge mana + đặt cooldown TRƯỚC khi apply effect; không có
  try/catch quanh apply; COOLDOWNS chỉ RAM — mất khi restart (khác với SkillEngine đã persist
  từ P1). RaceType manaCost 25-45, cooldown 3-6s — cùng pool mana với skill.
- RaceStore có schemaVersion=1 + giữ record lạ → thêm field `cd` được (load cũ thiếu field = 0).

### Phát hiện P4-B (SẼ SỬA): FileWriter còn sót ở 2 GUI admin
- `gui/NpcTradeGui.saveOffers()` (dòng ~206) và `gui/TradeEditorGui` (~249): ghi `tntd_trade_offers.json`
  và NPC trade bằng `new FileWriter(f)` → truncate khi crash. Chuyển sang AtomicJsonFile.
- HomeWarpManager/PvPManager chỉ còn import thừa (không dùng) — dọn import.
- DailyQuestManager/NpcQuestManager đã atomic (tmp+ATOMIC_MOVE) — OK.
- KiepNanEngine/BossConfigManager/NPCConfigManager/QuestManager/TutorialManager/TreasureManager:
  đã chuyển atomic ở wave trước — verify qua grep OK.

### Việc tiếp theo ngay (phiên/khung ngữ cảnh sau đọc file này trước)
1. Sửa RaceManager.cast: charge sau khi effect apply thành công; persist cooldown qua RaceStore
   (thêm cột `cd` epoch-ms, đọc cũ = 0); test mới RaceCastCooldownTest (unit RaceStore round-trip
   + logic remaining).
2. Sửa NpcTradeGui.saveOffers + TradeEditorGui sang AtomicJsonFile; dọn import thừa HomeWarp/PvP.
3. Test mới cho mana/balance edge (mở rộng ManaCostPolicyTest nếu cần).
4. Chạy `gradlew clean build`, stage candidate prompt4-rc1, ghi báo cáo.
5. Nhóm còn lại: vòng chơi/lệnh nhất quán (chưa bắt đầu), mod manifest (chưa), báo cáo tổng hợp
   TNTD_CUMULATIVE_PROMPT1_TO_4.md (chưa), runtime QA (vẫn BLK-12).

## Lệnh build đã biết
- `cd PROJECTS\ThieuNienTayDu; .\gradlew.bat clean build --console=plain` (dùng Start-Process +
  RedirectStandardOutput vì tool timeout 30s; poll log p4_build.log).
- Đếm test: sửa số trong `p3_count_tests.ps1` hoặc đọc XML trực tiếp.
- PowerShell của tool KHÔNG nhận lệnh bắt đầu bằng `>$null` — đừng dùng.