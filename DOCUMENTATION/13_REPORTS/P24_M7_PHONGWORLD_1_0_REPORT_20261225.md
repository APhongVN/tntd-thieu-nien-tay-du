# P24 — Module 7: PhongWorld 1.0.0 — Báo cáo bàn giao

Ngày: 2026-12-25
Tác giả: A_PhongVN · Thiếu Niên Tây Du

## 1. Nguồn & sản phẩm
- Source: `PROJECTS\PhongWorld\` (Gradle, `--release 16`, Paper API 1.16.5 + `PhongCore-2.0.0.jar` + `PhongRpg-2.0.0.jar`).
- JAR: `PROJECTS\PhongWorld\build\libs\PhongWorld-1.0.0.jar` (26.405 B) — SHA-256 `91459CCC4DFE57B2A9619A0E241F9DCE450E33F39007476BA34EFA6A799C5AE0`.
- Đã cài bản chính: `SERVER_PAPER\plugins\PhongWorld-1.0.0.jar`.

## 2. Nội dung đã hiện thực
- **6 cõi theo bố cục yêu cầu** (config): hub 0,0 (spawn 0 142 0 giữ nguyên); Hoa Quả Sơn -600,-600 (bậc 1); Long Cung 600,-600 (bậc 3); Địa Phủ -600,600 (bậc 5); Thiên Đình 600,600 (bậc 7); Tây Thiên 0,-1400 (bậc 9); y chọn theo địa hình (`getHighestBlockYAt + 1`).
- **Dịch chuyển `/dichchuyen`**: GUI 27 ô, cõi khóa hiện xám; **3 giây đứng yên** làm nóng, hủy nếu bị đánh hoặc di chuyển; yêu cầu AuthMe đăng nhập.
- **Khóa cổng**: chặn mọi đường vào cõi chưa đủ bậc — `PlayerTeleportEvent` (bao gồm `/tpa`, `/home`, portal, plugin khác) và `PlayerMoveEvent` (đi bộ qua biên, trả người chơi về vị trí cũ); miễn nhiễm bypass.
- **Tiêu đề + âm thanh** khi vào cõi; nhiệm vụ chuỗi cõi được đánh dấu.
- **Node nguyên liệu**: hồi sinh 5–15 phút (`clampRespawnSeconds`), lưu cooldown vào `module_data["world_nodes"]`, chống spam 500 ms; trao nguyên liệu qua PhongCraft PDC (hoặc giấy dự phòng), tràn túi gửi hộp thư.
- **Nhiệm vụ**: chuỗi chính 5 nhiệm vụ mỗi cõi + 3 nhiệm vụ ngày xoay vòng (`/nhiemvu`, `/nhiemvu claim <1-3>`), thưởng 100 qua `EconomyService` + lệnh PhongCore; lưu trạng thái theo người chơi `module_data["world_quests"]`.
- **Lệnh**: `/dichchuyen`, `/nhiemvu [claim <1-3>]` (`phong.world.travel` true); `/phongadmin world` (`phong.world.admin` op).
- **Không đụng địa hình**: theo luật phải thử `/place template` trên bản sao, ghi manifest, chụp ảnh cho chủ server duyệt trước khi đặt lên bản chính — hiện **chưa đặt block/schematic nào** (xem mục 4).

## 3. Kết quả kiểm thử
| # | Hạng mục | Kết quả | Bằng chứng |
|---|---|---|---|
| 1 | Unit test `WorldMathTest`: khóa bậc, tìm cõi gần nhất, dung sai đứng yên, hồi sinh node 5–15 phút | **PASS** (4/4) | `gradle build` SUCCESSFUL |
| 2 | Boot bản sao + bản chính: `PhongWorld 1.0.0 bật — 6 cõi, cổng khóa bậc bật` | **PASS** | log `p24_m7_world_20261225-041222.log`, `p24_main_m7_final_*` |
| 3 | `/nhiemvu` + `/nhiemvu claim 1` chạy không lỗi (giao diện lệnh đúng "Chuỗi chính … Hoa Quả Sơn 0/5 …") | **PASS** (log chạy, lệnh console) | log `p24_m7_world_...` |
| 4 | Chặn vượt cổng bằng `/tp`, `/tpa`, `/home`, portal, đi bộ (bot thử) | **NOT TESTED** in-game (logic đã cài + unit test `rankGateRules`) | — |
| 5 | Warm-up 3 giây, hủy khi di chuyển/bị đánh (bot thử) | **NOT TESTED** in-game | — |
| 6 | Đặt template/schematic (mcs datapack) lên bản sao, chụp ảnh cho chủ server duyệt, WorldGuard region/arena/warp | **NOT STARTED / CHỜ CHỦ SERVER DUYỆT** (không đặt block nào lên world) | `STAGING\P23_4A_WORLD_SOURCES_20261224\mcs-v1.1.1.zip` |
| 7 | Viết quest Quests 5.3.2 (5 chuỗi/cõi + 3 daily) | **NOT STARTED** (đã tự triển khai chuỗi nhiệm vụ nội bộ; tích hợp Quests sẽ làm sau khi có mẫu quest) | — |
| 8 | Spark 30 bot | **NOT TESTED** | — |

## 4. Quy trình dựng địa hình (chưa chạy — chờ duyệt)
1. Sao lưu world bản chính (đã có trong `BACKUPS`).
2. Trên bản sao (port 25577): `/place template mcs:...` cho từng cõi theo tọa độ; ghi manifest mọi vị trí đặt.
3. Lưu WorldEdit schematic từng khu vực trước khi đặt; chụp ảnh gửi chủ server xem.
4. Chỉ sau khi chủ server duyệt mới áp lên bản chính, tạo WorldGuard region + warp + arena cho từng cõi.

## 5. Quy trình rollback
1. Dừng server (`java=0`).
2. Xóa `SERVER_PAPER\plugins\PhongWorld-1.0.0.jar`.
3. Khởi động lại server.
