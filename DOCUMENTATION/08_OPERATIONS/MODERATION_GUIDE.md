# MODERATION_GUIDE.md — Hướng dẫn kiểm duyệt vàng (TNTD)

## 1. Nguyên tắc chung
- Luôn kiểm tra bằng chứng (log/screenshot/giờ) trước khi xử lý. Không xử lý dựa trên tin đồn.
- Ghi mọi biện pháp vào `DOCUMENTATION\13_REPORTS\moderation_log.md` (thời gian, người xử lý, đối tượng UUID/tên, lý do, thời hạn).
- Không bao giờ tiết lộ IP, mật khẩu, hay thông tin cá nhân người chơi trên kênh công khai.

## 2. Thang xử lý
| Mức | Tình huống | Biện pháp | Thời hạn |
|---|---|---|---|
| 1 | Ngôn từ thiếu văn hoá / spam chat | Nhắc nhở → mute (`/hoi action confirm.mute <player>` sau khi owner duyệt trong ConfirmGui) | 10-30 phút |
| 2 | Quảng cáo server khác / xúc phạm nặng | Mute 24h + cảnh cáo | 1 ngày |
| 3 | Lợi dụng lỗi (dupe, in tiền) | Thu hồi item/tiền (chỉ khi có bằng chứng), kick, ghi nhận | Tùy mức |
| 4 | Gian lận (cheat/exploit) | Ban tạm thời, lưu log | 7-30 ngày |
| 5 | Tấn công server / hack | Ban vĩnh viễn + báo chủ dự án | Vĩnh viễn |

## 3. Quy trình xử lý dupe/kinh tế
1. Dừng người chơi liên quan (kick an toàn).
2. Dùng `/phongadmin economy rollback <tx>` — **chỉ một lần** (đã idempotent từ sprint-p0).
3. Kiểm tra sổ cái trước/sau: `SELECT` trên bảng `ledger` (không UPDATE).
4. Ghi báo cáo sự cố vào `13_REPORTS\`.

## 4. Đối với hành động của PhongBot
- Hành động CONFIRM (`confirm.mute`, `confirm.kick`, `confirm.start_backup`, `confirm.spawn_boss`) **bắt buộc** owner có quyền `phong.bot.admin` duyệt trong ConfirmGui (đã vá từ sprint-p0).
- Nếu người duyệt không đủ quyền → hệ thống từ chối, token không bị tiêu.
