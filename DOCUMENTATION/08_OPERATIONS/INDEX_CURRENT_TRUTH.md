# INDEX_CURRENT_TRUTH.md — Nguồn sự thật duy nhất (TNTD — A_PhongVN)

> Cập nhật: 2026-12-25 (UTC+7). Đây là chỉ mục hiện hành; **baseline kiểm định bất biến** vẫn là `DOCUMENTATION\15_COMPREHENSIVE_AUDIT_READONLY\` (34.5/100).

## 1. Vị trí quan trọng
| Mục | Đường dẫn |
|---|---|
| Workspace | `C:\Users\ASUS\Desktop\TNTD_WORKSPACE` |
| Server production (KHÔNG sửa khi chưa duyệt) | `SERVER_PAPER\` |
| Staging cô lập | `STAGING\P23_3A_TESTCOPY_20261224\SERVER_PAPER_TEST` (cổng 25577) |
| Mã nguồn module | `PROJECTS\Phong*` (Gradle) — Git repo `PROJECTS\.git` |
| Audit baseline (READ-ONLY) | `DOCUMENTATION\15_COMPREHENSIVE_AUDIT_READONLY\` |
| Tracker khắc phục | `DOCUMENTATION\16_REMEDIATION_TRACKER.md` |
| Quyết định chờ chủ | `DOCUMENTATION\DECISIONS_NEEDED_FROM_OWNER.md` |
| Plugin lockfile (SHA-256) | `DOCUMENTATION\PLUGIN_LOCKFILE.csv` |

## 2. Trạng thái build/test hiện hành
- Gradle wrapper: `C:\Users\ASUS\.gradle\wrapper\dists\gradle-9.4.1-bin\arn2x92ynaizyzdaamcbpbhtj\gradle-9.4.1\bin\gradle.bat` (KHÔNG dùng `C:\Gradle` 9.5.1 lỗi).
- Lệnh chạy test offline từng module: `cd PROJECTS\<Module> && <gradle> --offline test`.
- 8/8 module Phong* PASS (2026-12-25): PhongCore, PhongEconomy, PhongRpg, PhongSkills, PhongWorld, PhongOps, PhongBot, PhongCraft, PhongBoss.
- PhongGuard (nguồn ở `SERVER_PAPER\src\main\java\vn\tntd\guard\`): biên dịch bằng `jdk-25.0.4` PASS; test runner `SCRIPTS\RunGuardTests.java` PASS.

## 3. Nguyên tắc
- Không đọc/in/commit `SECRETS\`, mật khẩu, API key, IP cá nhân.
- Không sửa `SERVER_PAPER\` khi chưa có backup + xác nhận chủ dự án.
- Không sửa/ghi đè `15_COMPREHENSIVE_AUDIT_READONLY\`.
- Mọi bản vá phải có test + log thật trước khi đánh dấu DONE.
