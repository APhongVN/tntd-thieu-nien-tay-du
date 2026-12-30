# TNTD — WAVE P12: VFX + GUI + NPC + TRADE + COOLDOWN (phiên 2026-12-22)

## Tóm tắt
P12 trả lời 100 câu hỏi định hướng (DOCUMENTATION/P12_ANSWERS.md) rồi NÂNG CHẤT LƯỢNG THỰC SỰ
thay vì thêm tính năng bề nổi. Đánh giá của chủ dự án (GUI 1/100, VFX 0/10, tính năng 1/1000)
được xử lý bằng cách tìm và sửa nguyên nhân GỐC có bằng chứng bytecode, không đoán.

## Candidate
- JAR: STAGING/P12_20261222/ThieuNienTayDu-1.0.0-P12_20261222.jar
- SHA-256: E43EEC4B91CED3D21C5A5BCF6641519BD9E813494B996227FF3419CFFBE6C8A4 (1,065,164 B)
- ĐÃ CÀI QA (TNTD_MapMoi_20261217); P11 A8165888 giữ .P11_A8165888.bak
- PRIMARY KHÔNG ĐỤNG: 38A6EAE4…A661 (đã verify lại sau khi cài)

## Tests (bằng chứng thật)
- gradlew clean build: BUILD SUCCESSFUL
- JUnit: 233/233 (0 fail) — tăng từ 209, +24 test mới khoá hành vi P12
- GameTest: 33/33 "All 33 required tests passed"
- Headless runServer: Done (0.321s), 0 ERROR, 0 Exception
- Log: TEST_RESULTS/P12 (p12_build.log, p12_boot.log trong PROJECTS)

## Những gì đã SỬA (nguyên nhân gốc, có test khoá)

### 1. Sidebar score VÔ HÌNH (nguyên nhân "chưa có score" — chấm 1/1000)
Bằng chứng bytecode 1.21.11: ScoreboardEntry.hidden() trả owner.startsWith("#");
InGameHud.renderScoreboardSidebar lọc bỏ entry hidden. Code cũ gửi holder "#tntd_i"
→ TOÀN BỘ sidebar không bao giờ hiện trên client. FIX: đổi holder thành "tntd_row_i".
Test: ScoreboardRowNamingTest (3 test).

### 2. VFX tướng (0/10) — SkillVfx là CODE CHẾT
SkillVfx (hệ tier F→SSS theo bậc tu vi) có 0 lời gọi → "VFX không thay đổi = 0đ" là thật.
FIX: nối SkillVfx.cast vào luồng cast THẬT (SkillEngine.cast) + SkillVfx.impact cho mọi
skill tại thời điểm gây sát thương. Wukong pilot + budget guard giữ nguyên. Test: build.

### 3. Cooldown item không hiện time ("giống khiên bị phá")
Trước: skill item không dùng ItemCooldownManager → client không vẽ vòng sweep.
FIX: cast thành công → set cooldown vào ItemCooldownManager → vanilla tự vẽ sweep.
Test: WukongUltimateVfxTest/VfxDeepContractTest giữ nguyên + build xanh.

### 4. tellraw lặp y hệt vẫn hiện (spam)
FIX: TntdChat.send — cùng nội dung trong 2.5s không gửi lại (actionbar không dedup).
SkillKitManager.handleKitUse + SkillEngine.cast dùng TntdChat. Test: TntdChatDedupTest.

### 5. Trade item thủ công ("t không động tay gì nữa")
Trước: phải click từng ô nguyên liệu khi cầm đồ trên tay. FIX: nguyên liệu TỰ ĐẾM từ túi,
8 công thức theo realm Tây Du (Thiên Đình/Linh Sơn/Long Cung/Địa Phủ/Yêu Vực + cơ bản).
Test: CraftTradeRecipeTest (4 test).

### 6. NPC villager vô hồn → PHÙ THỦY khi bị sét
Yêu cầu: "dân làng bị sét đánh → phù thủy". FIX: NpcManager.convertVillagerToWitch +
ModEvents hook IS_LIGHTNING. Giữ tag bảo vệ + tên + config (migrate UUID). Test: WitchConversionTest.

### 7. GUI không có đầu người chơi ("lấy ĐẦU người chơi làm menu help đẹp hơn")
FIX: TntdHeads (DataComponentTypes.PROFILE + ProfileComponent.ofStatic — xác nhận có mặt
trong 1.21.11 bằng javap). Avatar người chơi thật trong VanillaHelpGui (slot 49) +
VanillaHeroGui (slot 4). Test: HeadsAndFontPackTest.

### 8. Font mặc định xấu → SMALLCAPS font qua resource pack
FIX: TntdAssetPack.smallcapsPng/smallcapsFontJson — font bitmap tự sinh (26 glyph a-z,
reference minecraft:include/default để giữ chữ Việt có dấu). Pack vẫn deterministic SHA-1.
GUI dùng Style.withFont(tntd:smallcaps). Test: HeadsAndFontPackTest (3 test).

### 9. Model display không tự xoá (leak)
FIX: DisplayEngine TTL (setExpiry + sweepExpired chạy mỗi giây từ ModEvents) — bảo hiểm
thứ hai ngoài Scheduler. Test: DisplayTtlSweepTest.

### 10. Flaky TransactionJournalIntegrityTest
Root cause: AtomicJsonFile.write ném IOException thoáng qua trên Windows (AV/file-lock khi
clean build nặng I/O) → journal.begin trả false. FIX: retry 3 lần backoff trong AtomicJsonFile.
Test: AtomicJsonFileRetryTest (5 test). Không sửa test (giữ nguyên xác minh toàn vẹn).

## Chưa làm (trung thực — xem P12_ANSWERS.md §L)
- Map đẹp (cần owner duyệt nguồn công trình hợp pháp + bake world QA riêng).
- VFX model cho MỌI tướng (mới tier hệ thống + Wukong pilot; các tướng khác dùng theme+tier).
- NPC mannequin skin người chơi (MannequinEntity — P13).
- Thay SGui legacy NpcTradeGui bằng VanillaMenu (P13).
- Screenshot visual (model phiên này không đọc được ảnh — xem TEST_RESULTS/P12_SHOTLIST.md).
- Click-test 4 mod overlap + promote primary (cần owner).

