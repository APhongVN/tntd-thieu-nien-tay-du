# 5 EMERGENCY RUNBOOKS — TNTD (A_PhongVN)

> Theo IDEA-0967. Mỗi runbook ghi rõ: dấu hiệu, hành động ngay, KHÔNG làm gì, và bằng chứng cần lưu.

## RB-01 — Server không boot / crash loop
1. DỪNG: không xóa thư mục `world*` hay `plugins\PhongCore\phong.db`.
2. Xem log mới nhất: `SERVER_PAPER\logs\latest.log` (tìm dòng `SEVERE`/`Exception`).
3. Kiểm tra ổ đĩa trống + process java: chạy `python SCRIPTS\p27_preflight.py`.
4. Thử khởi động lại bằng `start.bat`; nếu lỗi lặp lại ≥ 2 lần: **KHÔNG** disable hàng loạt plugin — khôi phục bản backup gần nhất có `PRAGMA integrity_check = ok` theo RB-05.
5. Lưu log lỗi vào `DOCUMENTATION\13_REPORTS\incident_<timestamp>.md`.

## RB-02 — Nghi in tiền / dupe vật phẩm (kinh tế)
1. Tắt giao dịch: đặt `trade.enabled: false` (nếu có) hoặc dừng plugin PhongEconomy sau khi lưu ý người chơi.
2. Kiểm tra sổ cái: đọc `ledger` (bảng trong `plugins\PhongCore\phong.db`, chỉ SELECT — không UPDATE).
3. So sánh tổng `delta` theo `reason` bất thường (vd `trade_in_*`, `rollback_*`).
4. Không tự rollback trên production khi chưa có chủ dự án; ghi lại `tx_id` bằng chứng.
5. Tham chiếu: ISSUE-001, 003, 006, 016 — đã có bản vá trong sprint-p0 (chưa deploy).

## RB-03 — Nghi exploit inventory / hotbar dupe
1. Thông báo người chơi ngừng giao dịch/hotbar combat mode.
2. Kiểm tra log `[PhongRpg]`/`[PhongSkills]`; không xóa entity/inventory người chơi.
3. Tạm khóa chế độ chiến đấu nếu cần (`skills.weapon-mode.enabled: false`).
4. Ghi lại tên + thời điểm + item liên quan; tham chiếu ISSUE-002 / ISSUE-005.

## RB-04 — Lockdown / bot attack / spam
1. Bật lockdown: `/tntdguard lockdown on` (chỉ tài khoản đã biết được vào).
2. Kiểm tra `SECRETS\` ACL không bao giờ mở; không đăng IP người chơi lên kênh công khai.
3. Xem `PhongGuard` log `Lockdown chặn` + `Chặn bot join`.
4. Tắt lockdown khi ổn định: `/tntdguard lockdown off`.

## RB-05 — Khôi phục từ backup (Restore Drill)
1. Chọn backup: `BACKUPS\P27_PRE_SPRINT_P0_*` hoặc `PHONGOPS_BACKUPS\backup-*.zip` + file `.sha256.txt`.
2. Kiểm SHA-256 trước khi giải nén: `Get-FileHash -Algorithm SHA256 <zip>` so với manifest.
3. Giải nén ra thư mục staging tạm (KHÔNG ghi đè trực tiếp `SERVER_PAPER`).
4. Mở `phong.db` trong staging: chạy `PRAGMA integrity_check; PRAGMA quick_check;` phải = `ok`.
5. Chỉ sau khi xác nhận mới thay thế (khi server đã tắt hẳn) và lưu log vào `DOCUMENTATION\13_REPORTS\`.
