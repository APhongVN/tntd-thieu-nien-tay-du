# DISASTER_REBUILD_FROM_ZERO.md — Dựng lại từ số 0 (Bus-Factor-1)

## 1. Chuẩn bị trước khi có sự cố
- Backup 3-2-1: 3 bản copy, 2 loại media, 1 bản offsite (chưa có offsite thật — xem `DECISIONS_NEEDED_FROM_OWNER.md` D2/D3).
- `DOCUMENTATION\PLUGIN_LOCKFILE.csv` chứa SHA-256 32 JAR — dùng để kiểm tra lại sau khi cài.
- Mã nguồn đã có Git repo `PROJECTS\.git` (commit baseline `b80636a` + các nhánh `sprint-p0/*`).
- Danh sách file cấu hình cốt lõi: `server.properties`, `spigot.yml`, `bukkit.yml`, `config\paper-*.yml`, `plugins\*\config.yml` (KHÔNG sao chép `SECRETS\` lên máy khác không mã hóa).

## 2. Thứ tự dựng lại (ước tính < 60 phút)
1. Cài **Java 25 LTS** + **Paper 1.21.11-133** (`SERVER_PAPER\paper-1.21.11-133.jar`).
2. Chép lại cấu hình gốc (từ backup đã xác minh SHA-256).
3. Cài 32 plugin trong `PLUGIN_LOCKFILE.csv`, đối chiếu SHA-256 từng file — **không cài plugin lạ**.
4. Khôi phục `world`, `world_nether`, `world_the_end` + `plugins\*` từ backup (bản `phong.db` có `integrity_check=ok`).
5. Nhập lại secret từ trình quản lý mật khẩu (KHÔNG lưu plaintext trong repo).
6. Khởi động lần 1 với `online-mode=false` tạm thời nếu đã xác nhận, kiểm tra log không `SEVERE`.
7. Chạy smoke test: `python SCRIPTS\p27_preflight.py`, thử login, `/tuvi`, `/nhiemvu`, `/cho`, mở GUI.
8. Ghi thời điểm bắt đầu/kết thúc dựng lại + hai SHA-256 (trước/sau) để chứng minh RTO/RPO.

## 3. Kiểm tra sau dựng lại
- `PRAGMA integrity_check` = ok.
- Hash legacy `SERVER_PAPER\plugins\TntdRpgBridge\tntd_bridge_players.json` SHA-256 = `F71B382934D77656EC4C50314100EEC9BC670E69E8D25D6E131DC397B72DC574`.
- `ops.json` chỉ chứa UUID owner đã chốt (D1).
