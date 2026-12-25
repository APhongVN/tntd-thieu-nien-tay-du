# QUYẾT ĐỊNH CẦN CHỦ DỰ ÁN PHÊ DUYỆT (DECISIONS_NEEDED_FROM_OWNER) — D1..D10

> Cập nhật 2026-12-25 15:35 UTC+7. Dung lượng thật: **C: 16.98 GB trống** / 274.46 GB; **E: 18.84 GB trống** / 200.88 GB.
> Staging cô lập: `STAGING\P27_TEST_READY\` — cổng **25578** (query 25578), BlueMap **8124**, rcon off, command-block off, difficulty normal.

## D1 — Chốt UUID Owner chính thức (`truong12345` vs `A_PhongVN`) — ISSUE-011 [A/B]
- (A) **A_PhongVN** duy nhất (khuyến nghị: Zero-OP + `/elevate` + 2FA).
- (B) `truong12345` duy nhất; hoặc (C) gộp 2 UUID về `A_PhongVN` (giữ `truong12345` làm backup).
- Rủi ro: sai owner → mất quyền admin hoặc lộ quyền cho tài khoản cũ. (IDEA-0121, 0122, 0137, 0972)

## D2 — Giải phóng/migrate ổ C: (16.98 GB trống) — ISSUE-013 [A/B]
- (A) Chuyển `BACKUPS` + `ARCHIVE_20261220` + `STAGING` (~6 GB) sang E: (khuyến nghị) — hoặc chuyển tối thiểu `BACKUPS`+`ARCHIVE`.
- (B) Giữ nguyên, chỉ xóa bản cũ. (IDEA-0003, 0202, 0208, 0991)

## D3 — Hosting đích [A/B/C]
- (A) Local LAN + Radmin/WireGuard; (B) Oracle Cloud Always Free (SG); (C) VPS trả phí.

## D4 — Gỡ/ẩn 15 schematic P25 không rõ license & archive Fabric legacy 1.356 file [A/B]
- (A) Ẩn/gỡ khỏi prod, xây lại Đông Phương tự sáng tác (khuyến nghị, bản quyền 100%).
- (B) Giữ nội bộ test. (IDEA-0988, 0096)

## D5 — Thay thế plugin nền tảng [A/B]
- (A) Thay Quests→BetonQuest, DiscordBridge→DiscordSRV, giữ PhongNpc mannequin `A_PhongVN` (khuyến nghị).
- (B) Giữ hiện tại (Quests 5.3.2 + DiscordBridge). (IDEA-0096, 0081, 0974)

## D6 — Xử lý tiến trình `javaw.exe` PID 27248 (treo từ 23/12, CommandLine trống, không LISTEN port) [A/B]
- (A) Cho phép kiểm tra/đóng nếu xác định là tiến trình cũ của TNTD; (B) Để nguyên. **Chưa đụng tới.**

## D7 — Cho phép bật staging 25578 chạy 20 bước test trong game [A/B]
- (A) YES ngay khi chủ về (theo `STAGING\P27_TEST_READY\RUN_TEST_INSTRUCTIONS.md`); (B) Chưa bật.

## D8 — Xác nhận sửa file nguồn `SERVER_PAPER\src\main\java\vn\tntd\guard\*.java` + `SERVER_PAPER\build\guard_res\plugin.yml` (S15: lockdown PreLogin, bỏ BOM, api 1.21) [A/B]
- (A) Giữ thay đổi (rebuild JAR PhongGuard khi deploy); (B) Hoàn tác từ `BACKUPS\P24_M1M2_20261225-001756\PRE\src\main\java\vn\tntd\guard\`.
- Ghi chú: chưa đụng JAR production (`PhongGuard-2.0.0.jar` SHA-256 `9FB00051…9881` khớp `PLUGIN_LOCKFILE.csv`), chưa đụng DB/world.

## D9 — Cung cấp API key Gemini thật để chạy golden 50 câu + red-team online [A/B]
- (A) Đặt biến môi trường `GEMINI_API_KEY` trên máy (KHÔNG dán trong chat) rồi báo đã xong; (B) Chưa có key — giữ FAQ fallback + offline `ai_redteam.py`.

## D10 — Thứ tự ưu tiên kế tiếp sau Chặng 4 [A/B]
- (A) Test 20 bước staging + ảnh client 1.21.11 + benchmark 30 bot `spark` (khuyến nghị — đây là điều kiện mở khóa điểm).
- (B) Tiếp tục viết thêm tính năng P1 (CraftStationGui runtime, SettingsService, AI runtime…).

## Các mục đã ghi nhận nhưng không cần chủ quyết (đã xử lý)
- Lỗi `EnemiesInRadius` MythicMobs 5.14 → đã hoàn tác về `@PlayersInRadius`; ISSUE-014 friendly-fire đang phân tích targeter thật ở Chặng 4.
- Sửa `FIXED_TESTED_UNIT = 10` trong `17_REAUDIT_PROGRESS_REPORT.md`.
