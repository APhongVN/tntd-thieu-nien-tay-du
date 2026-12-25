# QUYẾT ĐỊNH CẦN CHỦ DỰ ÁN PHÊ DUYỆT (DECISIONS_NEEDED_FROM_OWNER)

> Tạo 2026-12-25 (UTC+7) theo PROMPT 2 §3 — các mục này KHÔNG tự quyết khi chủ vắng mặt.

## D1. Chốt UUID Owner chính thức (`truong12345` vs `A_PhongVN`) — ISSUE-011
- Vấn đề: `ops.json` chứa `truong12345`; AuthMe có `A_PhongVN.json`; `A_PhongVN` không có trong LuckPerms; không rõ ai là owner thật.
- Phương án: (a) `A_PhongVN` duy nhất; (b) `truong12345` duy nhất; (c) gộp 2 UUID về `A_PhongVN` (giữ `truong12345` làm backup).
- Rủi ro: sai owner → mất quyền admin hoặc lộ quyền cho tài khoản cũ.
- Khuyến nghị: (a) và bật Zero-OP + `/elevate` + 2FA (IDEA-0121, 0122, 0137, 0972).

## D2. Giải phóng/migrate ổ C: — ISSUE-013
- Hiện tại: C: còn 15.1 GB / 274.46 GB; E: còn 18.85 GB / 200.88 GB.
- Phương án: (a) chuyển `BACKUPS` + `ARCHIVE_20261220` + `STAGING` (~5.86 GB) sang E:; (b) chỉ `BACKUPS` + `ARCHIVE`; (c) giữ nguyên, chỉ xóa bản cũ.
- Khuyến nghị: (a) (IDEA-0003, 0202, 0208, 0991).

## D3. Hosting đích — 27/28 roadmap
- Phương án: (a) Local LAN + Radmin/WireGuard; (b) Oracle Cloud Always Free (SG); (c) VPS trả phí.
- Khuyến nghị: chủ dự án chọn theo ngân sách/thời gian.

## D4. Gỡ/thay 15 schematic P25 & archive Fabric legacy 1.356 file — §3.5(d)
- Phương án: (a) gỡ toàn bộ schematic không rõ license, dựng lại Đông Phương; (b) giữ nội bộ test, ẩn khỏi prod; (c) giữ nguyên.
- Khuyến nghị: (a) theo yêu cầu bản quyền 100% (mục 7 scorecard + IDEA-0988).

## D5. Thay thế plugin nền tảng (Quests→BetonQuest, DiscordBridge→DiscordSRV, FancyNpcs)
- Phương án: (a) giữ hiện tại + PhongNpc mannequin `A_PhongVN`; (b) thay Quests+DiscordBridge; (c) thay tất cả.
- Khuyến nghị: (b) (IDEA-0096, 0081, 0974).

## D6. Tiến trình `javaw.exe` PID 27248 (khởi động 2026-12-23 21:35:10, không đọc được CommandLine)
- Vấn đề: tồn tại khi chủ vắng mặt; không có cổng LISTEN nào (25565..8123). Có thể là process treo của phiên cũ hoặc tool ngoài.
- Phương án: (a) cho phép kiểm tra/đóng nếu xác định là process cũ của TNTD; (b) chủ tự kiểm tra; (c) để nguyên.
- Khuyến nghị: (a) nhưng chỉ sau khi xác nhận đường dẫn executable/lệnh mở.

## D7. Xác nhận quyền chạy staging thật (server 25577) & client bot kiểm thử
- Hiện tại chỉ chạy unit test Gradle offline (PASS 8 test class). Chưa chạy server staging/ảnh client vì chủ vắng mặt.
- Cần chủ xác nhận cho phép khởi động `STAGING\...\SERVER_PAPER_TEST` (cổng 25577) sau khi backup sạch + `PRAGMA integrity_check`.
