# VISUAL_QA_MATRIX.md — Ma trận kiểm chứng giao diện (TNTD — A_PhongVN)

> Trạng thái: **NOT TESTED** (chưa có client 1.21.11 chụp ảnh; chờ D7 + server staging 25578).
> Mỗi ô cần ảnh chụp + tên file lưu tại `DOCUMENTATION\10_QA_AND_TESTING\visual\<tên>.png`.

| # | Màn hình / Thành phần | Scale 2 | Scale 3 | Scale 4 | 1366×768 | 1920×1080 | Trạng thái |
|---|---|---|---|---|---|---|---|
| 1 | `/tuvi` (Cultivation GUI) | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ | NOT TESTED |
| 2 | `/chontuong` (Hero select) | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ | NOT TESTED |
| 3 | Confirm đổi tướng (14) | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ | NOT TESTED |
| 4 | `/cho` (Market) | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ | NOT TESTED |
| 5 | `/shop` | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ | NOT TESTED |
| 6 | `/hopthu` (Mailbox) | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ | NOT TESTED |
| 7 | `/giaodich` (Trade 54 ô) | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ | NOT TESTED |
| 8 | `/chetao` (Craft) | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ | NOT TESTED |
| 9 | `/cuonghoa` (Enhance) | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ | NOT TESTED |
| 10 | `/nhiemvu` (Quest text) | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ | NOT TESTED |
| 11 | `/dichchuyen` (Realm travel) | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ | NOT TESTED |
| 12 | NPC GUI `/npc` | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ | NOT TESTED |
| 13 | `/phongadmin` (Admin GUI) | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ | NOT TESTED |
| 14 | Resource Pack texture item (tntd namespace) | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ | NOT TESTED |
| 15 | Boss bar + phase 2/3 warning | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ | NOT TESTED |
| 16 | Node tài nguyên (Interaction hitbox) | ⬜ | ⬜ | ⬜ | ⬜ | ⬜ | NOT TESTED |

## Quy trình chụp
1. Bật staging `STAGING\P27_TEST_READY` cổng 25578; vào bằng client 1.21.11 (offline-mode theo server.properties staging).
2. Chụp lần lượt từng màn hình ở 3 scale GUI (2/3/4) và 2 độ phân giải.
3. Lưu vào `DOCUMENTATION\10_QA_AND_TESTING\visual\`, cập nhật cột trạng thái thành PASS kèm tên file.
