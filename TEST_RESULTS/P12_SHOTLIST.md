# TNTD P12 — DANH SÁCH ẢNH CẦN CHỦ DỰ ÁN CHỤP (F2)

Model phiên này KHÔNG đọc được ảnh (quy tắc HANDOVER §3.8 + §7.66). Mọi đánh giá visual
dưới đây cần chủ dự án tự xem. Chụp và lưu vào TEST_RESULTS/P12_QA_<date>/.

## Cách chụp
1. Launch QA instance "TNTD Map Moi" (Prism), world TNTD_WORLD_V2_STAGING (hoặc bản copy TNTD_TEST_PLAY_20261223).
2. Vào game, gõ lệnh cần test, nhấn F2, ảnh lưu vào minecraft/screenshots.
3. Đổi tên ảnh theo tiêu chí bên dưới.

## Ảnh cần chụp (thứ tự ưu tiên)

| # | Lệnh/hành động | Ảnh cần có | Tiêu chí ĐẠT |
|---|---|---|---|
| 1 | (vào game, đứng yên) | Sidebar phải màn hình | Sidebar HIỆN (trước đây vô hình do lỗi #) — thấy Tướng/Cảnh giới/Bậc/Máu/Linh Khí/Tiền |
| 2 | Tab (Esc hoặc mặc định) | Tab list | Header "✦ THIẾU NIÊN TÂY DU" + footer tu vi/bậc |
| 3 | /help | GUI trợ giúp | Có ĐẦU NGƯỜI CHƠI ở giữa (slot 49) + tên + cảnh giới; 14 chủ đề |
| 4 | /chontuong | GUI chọn tướng | Có ĐẦU NGƯỜI CHƠI ở giữa (slot 4) + 10 tướng + giá rõ |
| 5 | /npctrade | Bàn chế giao dịch | 8 công thức; nguyên liệu TỰ hiện "Trong túi: x/y" (không cần click nạp); nút CHẾ xanh/đỏ |
| 6 | Cầm item chiêu, bấm chuột phải, rồi bấm liên tục khi đang hồi | ActionBar + item | (a) vòng sweep trên item chiêu; (b) tellraw "hồi sau X" KHÔNG bị spam lặp; (c) TimeText tiếng Việt có dấu |
| 7 | Tung chiêu (slot 1-4) | VFX | Vòng thần chú theo tier + impact ring; có mô hình voxel (Wukong slot 4 rõ nhất) |
| 8 | Spawn NPC rồi dùng /spawnnpc hoặc để sét đánh gần NPC (admin: /summon lightning) | NPC | Villager NPC biến thành PHÙ THỦY (witch) khi bị sét; giữ tên + tag |
| 9 | (so sánh) GUI trước/sau P11 | Cặp ảnh | Chủ dự án tự chấm điểm lại GUI (trước 1/100) |

## Ghi chú
- Item VFX (bagua halo) CHỈ hiện khi client nhận resource pack. Nếu player LAN/remote không
  nhận pack (BLK-07), ItemDisplay vô hình — đây là giới hạn đã ghi, không phải lỗi mới.
- Font smallcaps chỉ hiện khi pack tới client; kiểm tra bằng cách nhìn chữ GUI có đều đẹp hơn không.

