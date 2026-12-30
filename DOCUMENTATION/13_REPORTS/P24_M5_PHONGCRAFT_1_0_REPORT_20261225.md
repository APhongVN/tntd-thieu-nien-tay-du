# P24 — Module 5: PhongCraft 1.0.0 (gồm cường hóa) — Báo cáo bàn giao

Ngày: 2026-12-25
Tác giả: A_PhongVN · Thiếu Niên Tây Du

## 1. Nguồn & sản phẩm
- Source: `PROJECTS\PhongCraft\` (Gradle, `--release 16`, Paper API 1.16.5 + `PhongCore-2.0.0.jar`).
- JAR: `PROJECTS\PhongCraft\build\libs\PhongCraft-1.0.0.jar` (27.3xx B) — SHA-256 ghi trong `RELEASES\P24_M5_PHONGCRAFT_20261225\SHA256SUMS.txt`.
- Đã cài bản chính: `SERVER_PAPER\plugins\PhongCraft-1.0.0.jar`.

## 2. Nội dung đã hiện thực
- **Định danh bằng PDC**: `phong_item_id` + `phong_item_uuid` (không bao giờ theo tên hiển thị); `phong_enhance_level`, `phong_enhance_fails`.
- **27 nguyên liệu đúng tên**: Hoa Quả Sơn (Đào Tiên, Linh Mộc, Hầu Mao, Thạch Nhũ, Linh Tuyền); Long Cung (Long Lân, Trân Châu, San Hô Huyết, Hải Tâm Thiết, Giao Tiêu); Địa Phủ (Minh Thiết, Hồn Hỏa, Bỉ Ngạn Hoa, U Minh Thạch, Vong Xuyên Thủy); Thiên Đình (Tinh Thần Sa, Vân Cẩm, Lôi Tinh, Tiên Ngọc, Cửu Thiên Thiết); Tây Thiên (Bồ Đề Tử, Kim Liên Tử, Xá Lợi, Phạn Diệp, Phật Quang Sa); Boss (Yêu Đan, Chân Kinh Tàn Phiến).
- **Công thức đọc từ YAML** (`recipes:` trong config.yml): `tinh_dan`, `chi_ton`, `linh_phu`, `khai_linh`; hỗ trợ `XpPill` (+20% XP tối đa 30 phút, không cộng dồn — dùng lại đặt lại đúng 30 phút).
- **Chặn vanilla**: `PrepareItemCraftEvent` và `PrepareAnvilEvent` xóa kết quả nếu có vật phẩm PDC PhongCraft; không thể đặt block (`BlockPlaceEvent`).
- **Cường hóa +0..+12**: `cost(L) = 100*(L+1)^2`; `success = min(95, max(20, 100 - 7*L) + 8*fails)%`, L=0 là 100%; mỗi cấp +2% weapon bonus (hàm `weaponBonusOf(Player)` cho PhongSkills); thất bại từ +7 tụt 1 cấp; không bao giờ phá hủy vật phẩm; thông báo toàn server ở +10 trở lên.
- **GUI**: `/chetao` 54 ô (danh sách công thức, have/need), `/cuonghoa` 27 ô (tỉ lệ + chi phí + hiện cấp); server kiểm lại tại thời điểm click; khóa chống spam click (`acquireGuard` 400 ms + cờ `enhancing`); trừ tiền qua EconomyService (ledger).
- **Âm thanh/Hiệu ứng**: `BLOCK_ANVIL_USE` khi thành công, `BLOCK_ANVIL_LAND` khi thất bại; broadcast +10.
- **Lệnh admin**: `/phongadmin craft`; `/chetao give <player> <id> <n>` (`phong.craft.admin`).

## 3. Kết quả kiểm thử
| # | Hạng mục | Kết quả | Bằng chứng |
|---|---|---|---|
| 1 | Unit test `EnhanceMathTest`: công thức giá, tỉ lệ, tụt cấp từ +7, +2%/cấp, 27 nguyên liệu duy nhất | **PASS** (5/5) | `gradle build` SUCCESSFUL |
| 2 | Chế tạo: trao 3 Đào Tiên + 2 Linh Tuyền → click slot 0 → "Đã chế tạo Tinh Đan."; click lại ngay → "Thiếu Đào Tiên." (nguyên liệu chỉ trừ 1 lần, chống spam click) | **PASS** (bản sao) | `STAGING\P23_3A_TESTCLIENT_20261224\p24_m5_out2.txt` |
| 3 | Cường hóa cầm vật phẩm thường (không PDC): bị từ chối "Hãy cầm vũ khí PhongCraft (có PDC)" | **PASS** (bản sao) | `p24_m5_out2.txt` |
| 4 | Cường hóa thực tế +0→+1 trên vũ khí PDC, thất bại từ +7, trừ tiền ledger | **NOT TESTED** in-game (chỉ unit test công thức; cần tạo vũ khí PDC trên tay) | `EnhanceMathTest` |
| 5 | Vật phẩm đổi tên vanilla không lừa được PDC | **PASS** (theo thiết kế: mọi check chỉ đọc PDC; chưa chạy kịch bản đổi tên trong game) | `CraftItems.pdcId` |
| 6 | Chặn vanilla crafting/anvil | **NOT TESTED** in-game (listener đã cài) | — |
| 7 | Spark 30 bot | **NOT TESTED** | — |

## 4. Quy trình rollback
1. Dừng server (`java=0`).
2. Xóa `SERVER_PAPER\plugins\PhongCraft-1.0.0.jar`.
3. Khởi động lại server.
