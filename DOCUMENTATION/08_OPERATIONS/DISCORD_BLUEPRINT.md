# DISCORD_BLUEPRINT.md — Cấu trúc Discord đề xuất (IDEA-0921..0938) — chưa deploy

> Nguyên tắc: không bao giờ dán token/secret vào đây; dùng biến môi trường `DISCORD_BOT_TOKEN` trên máy chủ. Tắt `allowed_mentions` cho `@everyone`/`@here`. Chỉ đồng bộ role 1 chiều (Minecraft → Discord), KHÔNG hai chiều. Tắt sync `/msg`, `/login`, `/register` để tránh lộ mật khẩu.

## Kênh & Role
| Kênh | Mục đích | Quyền ghi |
|---|---|---|
| `#thong-bao` | Cập nhật máy chủ, sự kiện | Staff+ |
| `#su-kien` | Lịch boss/đấu trường/cuối tuần | Bot |
| `#bang-xep-hang` | Top tu vi (SnapshotExporter) | Bot |
| `#ho-tro` | Câu hỏi người chơi (FAQ/AI) | Mọi người (cooldown) |
| `#bao-loi` | Báo lỗi có mẫu | Mọi người |
| `#noi-quy` | Nội quy + luật chơi | Chỉ đọc |
| `#nhat-ky-quan-tri` | Audit log (chỉ staff) | Bot/Staff |

| Role | Quyền | Nguồn |
|---|---|---|
| `@Thanh Viên` | Mặc định | Auto khi join |
| `@Tu Sĩ` / `@Tiên Nhân` ... | Theo bậc tu vi | Sync 1 chiều từ LuckPerms |
| `@Staff` | Mod | Thủ công bởi owner |
| `@Owner` | Quản trị | Thủ công (D1) |

## Mẫu DiscordSRV config an toàn (placeholder)
Xem `DOCUMENTATION/08_OPERATIONS/DISCORDSRV_CONFIG_SAMPLE.yml` — token để trống, tự điền bằng biến môi trường khi deploy.
