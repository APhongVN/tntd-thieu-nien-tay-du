# P24 — Module 3: PhongSkills 1.0.0 — Báo cáo bàn giao

Ngày: 2026-12-25
Tác giả: A_PhongVN · Thiếu Niên Tây Du

## 1. Nguồn & sản phẩm
- Source: `PROJECTS\PhongSkills\` (Gradle, `--release 16`, biên dịch với Paper API 1.16.5 + `PhongCore-2.0.0.jar` + `PhongRpg-2.0.0.jar`).
- JAR: `PROJECTS\PhongSkills\build\libs\PhongSkills-1.0.0.jar` (52.364 B)
  - SHA-256: `4F0918FBB5D7DA6F9859DFAFF580E2BDB88AF2FAFA6C526E02635F0355FC9CA3`
- Cập nhật kèm: `PhongRpg-2.0.0.jar` (62.789 B, SHA-256 `9FC1FA4CFBFADF96A7AB9D5A4CA4CBE18B9854713BF9CF44D91462E5065B231F`) — sửa chuyển tiếp `/chieu` 1-based, thêm thông báo XP, cập nhật nội tại khi đổi tướng; cài cùng PhongSkills.
- `PhongCore-2.0.0.jar` (90.973 B, SHA-256 `C3052D1630B7A500209020C76037B66246FD53FBE8708A3B4D0AF1777B30472C`) — thêm `readAllAsync` để nạp trước hồ sơ cho `/tuvi top` và PAPI.

## 2. Nội dung đã hiện thực
- **40 ID chiêu MythicMobs giữ nguyên**, 10 tướng × 4 chiêu (`SkillCatalog`), lấy từ `tntd_skills.yml`.
- **Công thức sát thương**: `DAMAGE = max(floor, targetMaxHp * p) * (1 + bonus)`; slot 1–4 p = 4/6/8/15%, floor = 3/5/7/12; cooldown 5/10/18/60 s; mở khóa bậc 1/2/4/6 (tất cả đọc từ `config.yml`).
- **bonus** = rankBonus (2%/bậc trên 1) + weaponBonus (PhongCraft), kẹp trần 40%. Boss: một đòn tối đa 1.5% máu tối đa. PvP: ×0.4 và chặn khi chênh bậc > 2.
- **Một đường sát thương duy nhất**: PhongSkills tự áp damage; MythicMobs chỉ gọi `castSkill` cho hiệu ứng (không nhân đôi sát thương).
- **10 nội tại** theo config: Tôn Ngộ Không né 10%; Trư Bát Giới +4 HP (keyed modifier `hero_tru_hp`); Thái Thượng Lão Quân -10% hồi chiêu; Dương Ngọc Hoàn hồi 1 HP đồng minh gần/5 s; Phi Thiên miễn sát thương rơi; Hàng Ma +10% lên undead; Như Lai -10% sát thương nhận; Bạch Cốt Phu Nhân hút máu 5%; Lục Nhĩ Mĩ Hầu +15% tốc độ 3 s sau khi bị đánh; Đường Tam Tạng +10% XP đồng minh gần (không tự thưởng).
- **Vũ khí & chế độ chiến đấu**: 10 vũ khí đúng thứ tự tướng (Gậy Như Ý … Tích Trượng); bật/tắt Shift+F (`PlayerSwapHandItemsEvent`); lưu hotbar gốc vào `module_data["skills_hotbar"]` (Base64 Bukkit Serialization) TRƯỚC khi thay bằng vũ khí + 4 Linh Bài; khôi phục khi tắt, thoát, chết, disable, và lần vào sau (chống kill đột ngột). Vũ khí/Linh Bài chặn ném, cất, kéo, đặt block, đổi tay.
- **VFX/SFX**: wind-up vòng 0.3 s → cast dust màu tướng + 1 âm thanh → impact burst + âm thanh; gậy quét cung, đinh ba xé vệt móng, hoa sen mở lớp; ngân sách ≤150 hạt/tick/lần cast, ≤600/tick toàn server, chỉ người chơi ≤32 khối; không BlockDisplay, không lửa, không đổi block. **Pháp Tướng** bậc 7+ bằng ItemDisplay (reflection, dọn khi quit/disable/enable).
- **TARGET HP**: mục "Mục tiêu" trên sidebar hiển thị tên + HP mục tiêu vừa đánh trong 5 giây (không thanh nổi).
- **Lệnh**: `/chieu [1-4]`, `/kynang` (GUI 27 ô: 4 chiêu + nội tại, sát thương, hồi chiêu, bậc mở khóa); quyền `phong.skill.use` (true), `phong.skill.admin` (op).

## 3. Kết quả kiểm thử
| # | Hạng mục | Kết quả | Bằng chứng |
|---|---|---|---|
| 1 | Unit test `SkillMathTest` (công thức, trần 40%, cap boss 1.5%, PvP ×0.4 + chênh bậc, mở khóa/cooldown, 40 ID + 10 vũ khí) | **PASS** (7/7) | `gradle build` SUCCESSFUL |
| 2 | Cài bản sao cùng bộ PhongCore/PhongRpg/MythicMobs, boot sạch | **PASS** | `SCRIPTS\logs\p24_m3_full3_20261225-031546.log` — `PhongSkills 1.0.0 bật — 40 chiêu, 10 nội tại, ItemDisplay=true` |
| 3 | Thi triển đủ 4 chiêu của tướng qua `/chieu 1..4` (bản sao, tạm hạ cooldown/mở khóa trong config sao chép) | **PASS** | `STAGING\P23_3A_TESTCLIENT_20261224\p24_m3_cast2_out.txt`: Kim Co Bong, Can Dau Van, Hoa Nhan Kim Tinh, Dai Nao Thien Cung; `/kynang` click ô 10 cast lại Kim Co Bong |
| 4 | GUI `/kynang` 27 ô đúng bố cục (4 chiêu + nội tại + đóng), hiển thị khóa theo bậc ở config gốc (chiêu 2/3/4 "mở khóa ở bậc 2/4/6") | **PASS** | log `p24_m3_full_...` và `p24_m3_full2_...` |
| 5 | Chế độ chiến đấu Shift+F: lưu hotbar Linh Bài → gắn `Gậy Như Ý` + 4 Linh Bài (ô 0–4); ném vũ khí bị chặn (không mất); Shift+F lần 2 khôi phục đúng hotbar gốc | **PASS** | `p24_m3_mode_out.txt` (mode2): `0:golden_hoe,1:nether_star,2:blaze_powder,3:ender_eye,4:prismarine_shard` → sau tắt: `0:nether_star,1:blaze_powder,2:ender_eye,3:prismarine_shard` |
| 6 | Stress 30 lần `/chieu 1` liên tiếp (cooldown 0, giãn 700 ms): server ổn định, MSPT đo sau đợt 3.44 ms, không lỗi plugin; bot ghi nhận 27/30 phản hồi cast thành công (3 bị rơi do giãn cách bot lệnh) | **PASS (bản sao)** | `p24_m3_stress_out.txt`, log `p24_m3_full3_...` |
| 7 | 40 chiêu cast đủ trên 10 tướng (hiện kiểm 1 tướng 4 chiêu + kiến trúc 10×4 qua unit test) | **PARTIAL / NOT TESTED đủ 10 tướng** | cùng pipeline `SkillService.cast` cho cả 40 ID; chưa chạy từng tướng |
| 8 | Sống sót kill server cưỡng bức khi đang bật chế độ chiến đấu (PlayerJoinEvent khôi phục từ DB) | **NOT TESTED** (chưa dựng kịch bản kill -9 giữa phiên mode ON) | logic đã cài trong `WeaponModeService.onJoin` + lưu DB trước khi thay |
| 9 | Không còn entity Pháp Tướng sót | **NOT TESTED** (cần nhân vật bậc 7) | `removeApp/cleanupLeftovers` đã cài; chưa chạy với bậc 7 |
| 10 | Spark 30 bot (<1 ms/module) | **NOT TESTED** | chưa có phiên 30 bot |
| 11 | Đo VFX thực tế trên client đồ họa (màu dust, vòng nạp, Pháp Tướng) | **NOT TESTED** | chỉ kiểm qua bot mineflayer |

## 4. Quy trình rollback
1. Dừng server (`java=0`).
2. Xóa `SERVER_PAPER\plugins\PhongSkills-1.0.0.jar`.
3. Chép lại `PhongRpg-2.0.0.jar` bản trước (nếu cần — bản cũ nằm trong `RELEASES\P24_M1M2_20261225\`).
4. Khởi động lại server.

## 5. Ghi chú
- Trên bản sao đã tạm sửa `plugins\PhongSkills\config.yml` (cooldown 0 / unlock 1) để test 4 chiêu; đã khôi phục về giá trị đặc tả `[5, 10, 18, 60]` / `[1, 2, 4, 6]`.
- Đã gỡ cảnh báo trùng quyền `tntd.*` khỏi plugin.yml PhongSkills (quyền đó thuộc PhongRpg).
