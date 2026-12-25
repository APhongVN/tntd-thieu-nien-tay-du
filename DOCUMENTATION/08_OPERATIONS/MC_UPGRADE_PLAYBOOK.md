# MC_UPGRADE_PLAYBOOK.md — Nâng cấp phiên bản Minecraft/Paper

## 1. Trước khi nâng cấp
- Chụp SHA-256 `PLUGIN_LOCKFILE.csv` hiện tại; lưu bản sao `SERVER_PAPER` + `phong.db` vào `BACKUPS\`.
- Đọc changelog Paper + kiểm tra `api-version` trong `plugin.yml` của từng module (`1.16` vs `1.21`).
- Kiểm tra các API đã đổi (ví dụ: `Display.setScale` → `setTransformation`; `ResourcePack.setResourcePack` đổi chữ ký; `Interaction` entity mới).

## 2. Diễn tập trên staging (cổng 25577)
1. Trỏ staging sang bản Paper mới: `STAGING\P23_3A_TESTCOPY_20261224\SERVER_PAPER_TEST`.
2. Chạy boot, kiểm tra 0 `SEVERE`; xem `Test-NetConnection 127.0.0.1 -Port 25577`.
3. Chạy test bot: join → `/tuvi` → mở GUI → trade thử → logout.
4. Đối chiếu `phong.db` trước/sau bằng `PRAGMA integrity_check`.

## 3. Nâng cấp production (chỉ khi có xác nhận chủ dự án)
- Dừng server sạch (lệnh `stop` qua console, không kill).
- Backup sạch + kiểm `integrity_check` = ok.
- Thay JAR Paper, giữ nguyên plugin đến khi boot thành công.
- Cập nhật `PLUGIN_LOCKFILE.csv` sau khi xác minh.
- Ghi log vào `DOCUMENTATION\11_RELEASES_AND_VERSIONS\`.

## 4. Rollback
- Thay lại JAR Paper cũ, khôi phục thư mục plugin + `phong.db` từ backup đã xác minh.
