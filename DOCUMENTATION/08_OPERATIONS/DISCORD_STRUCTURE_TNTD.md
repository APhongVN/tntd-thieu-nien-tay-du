# Cấu trúc Discord & Thông báo TNTD (P39)

Trạng thái thực tế: **CHƯA LIÊN KẾT** — `plugins/DiscordSRV-Build-1.30.6.jar.disabled_no_token`, `PhongBot/config.yml` `discord.enabled: false`, không có `DISCORD_BOT_TOKEN`. Không tạo server/kênh thật.

## Cấu trúc đề xuất (chờ chủ dự án duyệt & cấp token)
- `#thong-bao` — thông báo máy chủ, bảo trì, sự kiện
- `#canh-bao-admin` — BotAdmin alert (CRITICAL/WARN có timestamp + hướng xử lý)
- `#ho-tro` — hỏi đáp, BotHelper FAQ (ghi rõ FAQ tĩnh, không phải AI)
- `#boss-su-kien` — lịch boss 20:00, kết quả boss
- `#giao-dich-uy-tin` — log giao dịch/bồi thường (không lộ dữ liệu cá nhân)
- `#huong-dan` — lệnh (/tntd, /hero, /heroshop, /warps, /help) và liên kết tài khoản `/link`

## Việc còn chờ
1. Chủ dự án cấp Discord bot token qua biến môi trường `DISCORD_BOT_TOKEN` và guild ID.
2. Bật `discord.enabled: true` trong `plugins/PhongBot/config.yml`; đổi tên `DiscordSRV-Build-1.30.6.jar.disabled_no_token` thành `.jar` nếu dùng DiscordSRV.
3. Kiểm thử gửi cảnh báo thật trước khi tuyên bố kênh hoạt động.
