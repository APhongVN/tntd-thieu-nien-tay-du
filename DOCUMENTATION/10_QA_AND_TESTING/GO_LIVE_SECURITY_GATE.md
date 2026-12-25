# GO_LIVE_SECURITY_GATE.md — 12 Cổng an toàn trước khi mở công khai (IDEA-0992)

| # | Cổng kiểm tra | Bằng chứng yêu cầu | Trạng thái hiện tại |
|---|---|---|---|
| 1 | Owner UUID duy nhất + Zero-OP + `/elevate` | `ops.json` + LuckPerms export | CHƯA — chờ D1 |
| 2 | AuthMe BCrypt/Argon2 + TOTP + email + ProtectInventory | config AuthMe + test login | CHƯA |
| 3 | Lockdown chặn ở PreLogin + knownNames không ghi sai | test `RunGuardTests` (unit PASS) + staging | MỘT PHẦN (unit PASS, staging chưa) |
| 4 | `online-mode` / xác thực tài khoản đúng chính sách | `server.properties` + xác nhận chủ | CHƯA |
| 5 | RCON tắt / mật khẩu mạnh; `management-server-secret` xoá | config server (KHÔNG đọc mật khẩu) | CHƯA — chờ D1 |
| 6 | `SECRETS\` ACL chặt, không nằm trong Git | ACL thư mục + `.gitignore` | CHƯA — chờ D1 |
| 7 | Anti-xray bật đúng mode | `paper-world-defaults.yml` | CẦN XÁC MINH |
| 8 | WorldGuard đủ cờ `tntd_spawn` + 5 cõi | `regions.yml` | CHƯA — chờ D4 |
| 9 | Kinh tế: Trade escrow + rollback idempotent + Quest claim lock | 15 test PASS (xem EXPLOIT_CHECKLIST) | MỘT PHẦN (unit PASS, staging chưa) |
| 10 | PhongBot: ConfirmGui permission + async + injection filter | `BotSecurityLogicTest` + `AiSafetyLogicTest` PASS | MỘT PHẦN (unit PASS, API thật chưa) |
| 11 | `PLUGIN_LOCKFILE.csv` SHA-256 đầy đủ 32 JAR | `DOCUMENTATION\PLUGIN_LOCKFILE.csv` | CÓ (32 dòng) |
| 12 | Backup 3-2-1 + restore drill có `integrity_check = ok` | log drill + SHA-256 | CHƯA (chờ D2/D3/D7) |

**Kết luận:** chưa đủ điều kiện GO-LIVE công khai. Ít nhất cần D1, D2, D4, D7 + chạy staging thật.
