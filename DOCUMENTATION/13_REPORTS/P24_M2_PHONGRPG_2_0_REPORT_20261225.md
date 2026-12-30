# P24 — Module 2: PhongRpg 2.0.0 (thay TntdRpgBridge 1.4.0) — Báo cáo bàn giao

Ngày: 2026-12-25 (triển khai đêm 24–25/12/2026)
Tác giả: A_PhongVN · Thiếu Niên Tây Du

## 1. Nguồn & sản phẩm
- Source: `PROJECTS\PhongRpg\` (Gradle, `--release 16` biên dịch với Paper API 1.16.5, dùng `PhongCore-2.0.0.jar` API).
- JAR: `PROJECTS\PhongRpg\build\libs\PhongRpg-2.0.0.jar` (61.802 B)
  - SHA-256: `939BB5EC29934F05DBDF2A4D6D7FC4B92EBEDD1B55A042B7DC7FBD3469A3DE72`
- Đã cài bản chính: `SERVER_PAPER\plugins\PhongRpg-2.0.0.jar`; `TntdRpgBridge-1.4.0.jar` đã chuyển sang `BACKUPS\P24_M1M2_20261225-001756\INSTALL_REMOVED\` (không chạy song song).

## 2. Nội dung đã hiện thực
- **10 tướng, 9 bậc, 40 ID chiêu MythicMobs** giữ nguyên (tên chuẩn 2.0: `Hàng Ma`, `Lục Nhĩ Mĩ Hầu`; migration tự map `Hằng Ma→Hàng Ma`, `Lục Nhĩ→Lục Nhĩ Mĩ Hầu`).
- **Tiến trình**: 9 bậc × 9 tầng = 81 bước; XP bước i→i+1 = `floor(80 * i^1.5)` (tổng ~1,85–1,86 triệu XP, trong config `progression.xp-base/exponent`). Tầng 1–8 tự động lên; tầng 9 chờ `/dotpha` và XP kẹp trần.
- **Đột phá**: bậc b (1–8) chi phí `500*b^2` qua EconomyService; tỉ lệ `min(95, 90 - 5*(b-1) + 10*fails)`%; thất bại mất 10% XP yêu cầu tầng, không tụt bậc, `fails+1`; thành công `fails=0`.
- **Thuộc tính**: mỗi bậc trên 1 +2 máu tối đa (`phong:rpg_rank_health`, ADD_NUMBER) và +2% sát thương (`phong:rpg_rank_damage`, ADD_SCALAR) dùng khóa ổn định, gỡ trước khi gắn — relog không cộng dồn.
- **Nguồn XP**: quái thù địch 3, động vật 1, boss pool 100 (chia theo sát thương ≥5%), vận động 1/30 giây.
- **Chống tự động hoá**: vận động cần ≥8 khối ngang + đổi góc nhìn, loại khi ngồi phương tiện/lượt/bay/nước; quái bể triệu hồi 25%; >40 con/chunk/10 phút → 10%; cần ≥30% sát thương; trần ngày 8000 đầu 100%, 8000 tiếp 50%, sau đó 10% (boss miễn); không XP trong vùng an toàn (`isInSafeZone` sửa đúng chuỗi reflection WG 7) hoặc chưa đăng nhập AuthMe.
- **PvP**: chênh bậc ≤2; vùng an toàn luôn chặn.
- **Hiệu ứng**: lên tầng (xoắn ốc + `ENTITY_PLAYER_LEVELUP`); đột phá (vòng nạp 3 s → `TOTEM_OF_UNDYING` + `UI_TOAST_CHALLENGE_COMPLETE` + title; thất bại khói + `BLOCK_ANVIL_LAND` âm trầm); ≤150 hạt/tick/sự kiện, chỉ người chơi trong 32 khối, không lửa/không đặt block.
- **Lệnh**: `/tuvi`, `/tuvi top`, `/chontuong`, `/chieu`, `/dotpha` (`phong.rpg.use` true); `/phongadmin rpg give|set|resetfails <player> [n]`, `/phongadmin rpg migrate <dry-run|apply>` (`phong.rpg.admin` op) — mọi thay đổi ghi log `[Audit]`.
- **GUI 27 ô**: chọn tướng 10 đầu + màn xác nhận; màn tu luyện có thanh tiến độ, chi phí đột phá, tỉ lệ thành công, nút đột phá. Chữ tiếng Việt, `TextStyle.smallCaps`, không bold/italic.
- **Sự kiện**: `PhongXpGainEvent` (có thể hủy/giảm amount), `PhongRankUpEvent` (trong `core-api` của PhongCore).
- **PlaceholderAPI `%tntd_*%`**: `bac`, `bac_ten`, `xp`, `tuong`, `rong` (thêm `tang`, `buoc`) do PhongRpg đăng ký — PhongGuard đã bỏ đăng ký trùng.
- **Linh Bài**: 4 vật phẩm PDC ở ô 1–4, chuột phải chuyển tiếp sang PhongSkills (khi có).

## 3. Migration dữ liệu
- Nguồn: `SERVER_PAPER\plugins\TntdRpgBridge\tntd_bridge_players.json` (chỉ đọc; SHA-256 trước/sau giống nhau `F71B3829...DC574`).
- Kết quả trên bản chính (log `SCRIPTS\logs\p24_main_m1m2_final_20261225-024004.log`):
  - dry-run: `profiles=27, withXp=9, totalXp=41` (khớp 27 / 9 / 41)
  - apply: `imported=27 | totalXpAfter=41`
  - kiểm tra SQLite bản chính: `schema_version=4, rpg_rows=27, withXp=9, totalXp=41, withHero=3`
  - `/tuvi top`: hiển thị đủ 9 người có XP (ST_CHIKIEN 11, A_PhongVN 9, hehehe 8, ...).

## 4. Kết quả kiểm thử
| # | Hạng mục | Kết quả | Bằng chứng |
|---|---|---|---|
| 1 | Unit test: công thức tiến trình, tỉ lệ đột phá, chi phí/phạt, trần ngày, chống farm, pool boss, 10 tướng/40 chiêu | **PASS** (9/9 test) | `PROJECTS\PhongRpg\src\test\java\vn\tntd\rpg\ProgressionMathTest.java`; `gradle build` SUCCESSFUL |
| 2 | Migration khớp tổng (27 / 9 / 41, nhập 27, tổng sau 41) | **PASS** | log bản chính `p24_main_m1m2_final_...` + `p24_dbcheck.py` |
| 3 | Chọn tướng qua GUI đầu người chơi + xác nhận, miễn phí lần đầu | **PASS** (bản sao) | `p24_m2_flow_out.txt`: "Đã chọn tướng: Tôn Ngộ Không (miễn phí)" |
| 4 | `/dotpha` khi chưa đủ XP bị từ chối; spam 4 lần liên tiếp chỉ xử lý 1 lần, không trừ tiền (bộ đếm khóa + chặn đúp) | **PASS** (bản sao) | `p24_m2_bt3_out.txt`: thất bại mất 216 XP, còn 19,600 (chỉ trừ 500 1 lần), các lần bấm tiếp theo bị từ chối vì thiếu XP |
| 5 | Đột phá thành công lên bậc 2 (Thủy 1/9, bước 10/81), giữ XP; relog về đúng bậc 2 | **PASS** (bản sao) | `p24_m2_succ_out.txt` (S1→S2) |
| 6 | Modifier thuộc tính chống cộng dồn sau relog: chỉ 1 `phong:rpg_rank_health` (+2.0) và 1 `phong:rpg_rank_damage` (+2%) | **PASS** (bản sao) | log `p24_m2_attr_20261225-023056.log` (`data get entity M2Bot03 attributes`) |
| 7 | Ledger kinh tế ghi đúng giao dịch đột phá (`-500`, lý do `dotpha_rank_1`) | **PASS** (bản sao) | bảng `ledger` bản sao (`p24_dbcheck.py`) |
| 8 | PAPI `%tntd_*%` do PhongRpg đăng ký (duy nhất 1 expansion) | **PASS** (bản sao) | log `p24_final_verify_...`: `2\|Thủy\|8881\|chua chon\|Thủy (Bậc 2) · 8881 XP`; `registered internal expansion: tntd [2.0.0]` |
| 9 | Lệnh admin `give`/`set`/`resetfails` ghi log Audit | **PASS** (bản sao) | `[Audit] rpg set ...`, `[Audit] rpg resetfails ...` |
| 10 | Test runtime farm bể triệu hồi / chunk / AFK pool trên game (giảm XP 25%/10%/50%/10%) | **NOT TESTED** ở mức in-game | logic đã unit-test; chưa dựng bể triệu hồi + đủ 40 kill trong chunk trên server |
| 11 | 40 chiêu vẫn cast đủ (Module 3 PhongSkills) | **NOT TESTED** | PhongSkills chưa xây (Module 3); `/chieu` báo cần PhongSkills |
| 12 | PvP chênh bậc >2 bị chặn / trong vùng an toàn | **NOT TESTED** ở mức in-game | logic đã code, chưa chạy 2 bot đánh nhau |
| 13 | Spark 30 bot, MSPT <1 ms/module | **NOT TESTED** | chưa có phiên 30 bot |

## 5. Quy trình rollback
1. Dừng server (`java=0`).
2. Xóa/đổi tên `SERVER_PAPER\plugins\PhongRpg-2.0.0.jar`.
3. Chép lại `TntdRpgBridge-1.4.0.jar` từ `BACKUPS\P24_M1M2_20261225-001756\INSTALL_REMOVED\` vào `plugins\`.
4. File JSON cũ `plugins\TntdRpgBridge\tntd_bridge_players.json` vẫn nguyên vẹn (giữ nguyên SHA-256 `F71B3829...DC574`).
5. (Tùy chọn) xóa `plugins\PhongCore\phong.db` mới nếu muốn quay lại PhongCore 1.6.0.
6. Khởi động lại server.

## 6. Ghi chú
- Không chạy `TntdRpgBridge` và `PhongRpg` cùng lúc; PhongRpg log cảnh báo nếu phát hiện cả hai.
- Cấu hình: `plugins\PhongRpg\config.yml` (sinh mặc định từ `PROJECTS\PhongRpg\src\main\resources\config.yml`).
