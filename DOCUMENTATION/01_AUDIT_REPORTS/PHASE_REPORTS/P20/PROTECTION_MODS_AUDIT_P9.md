# PROTECTION MODS AUDIT — P9 (2026-12-21)

Đánh giá 10 mod bảo vệ/giám sát đang bật trong QA (`TNTD_MapMoi_20261217`) — mod nào
GIỮ (bảo vệ thật), mod nào TRÙNG chức năng TNTD, mod nào RỦI RO. **Không tắt mod nào
trong phiên này** (chưa xác minh runtime); mỗi mục ghi rõ hành động đề xuất + cách khôi phục.

| mod_id | file | Loại | Đánh giá | Đề xuất |
|---|---|---|---|---|
| `packetward` | PacketWard | SERVER_PROTECTION | Chặn kết nối địch trước khi vào protocol — lớp bảo vệ tầng mạng, TNTD **không** có | **GIỮ** |
| `crashexploitfixer` | CrashExploitFixer | SERVER_PROTECTION | Vá lỗi crash packet/tag parsing (port Paper) — không trùng TNTD | **GIỮ** |
| `tickshield` | TickShield | SERVER_PERF_GUARD | Chặn server quá tải tick — bổ trợ `TntdPerfGuard` của TNTD | **GIỮ** |
| `ledger` | Ledger | SERVER_AUDIT | Ghi log thế giới + rollback — TNTD chỉ có `SecurityAuditLog` (bảo mật, không rollback block) | **GIỮ** |
| `authme` | AuthMe | SERVER_REQUIRED_AUTH | Xác thực đăng nhập (login/register) — độc lập TNTD | **GIỮ** |
| `luckperms` | LuckPerms-Fabric | SERVER_REQUIRED_PERMS | Hệ thống quyền chuẩn — nay P9 **đọc** group (read-only) trong `/panel` | **GIỮ** |
| `antilog` | PhongAntiLog | OVERLAP_TNTD_SECURITY | Chống đăng nhập đè — trùng `AuthManager/AntiBotEngine` của TNTD | **XEM XÉT TẮT** (cần click-test) — backup rồi thử; nếu TNTD chặn đủ thì tắt `antilog` |
| `phongcheckprofiles` | PhongCheckProfiles | OVERLAP_TNTD_SECURITY | HUD profile + check trùng IP — trùng `AntiBotEngine` dupe-IP + sidebar TNTD | **XEM XÉT TẮT** |
| `noobtrade` | NoobTrade 1.0.0 | OVERLAP_TNTD_NPC_TRADE | Chỉnh trade villager — P9 đã có bàn chế `/npctrade` giao dịch NPC | **XEM XÉT TẮT** |
| `trade` | Trade 1.4.2 | OVERLAP_TNTD_NPC_TRADE | Trade người–người (`/trade <target>`) — KHÁC mục đích bàn chế TNTD | **GIỮ** (đã nhường `/trade` cho nó từ P8) |
| `panda-anti-spam` | PandaAntiSpam | RISK_CHEAT_OR_RISKY | Chặn spam chat — mô tả thô, bị xếp RISK | **XEM XÉT TẮT** nếu TNTD đã có AntiCheatEngine chặn spam |

## Tóm tắt
- **GIỮ (6)**: packetward, crashexploitfixer, tickshield, ledger, authme, luckperms, trade → thực ra **7**.
- **XEM XÉT TẮT (4)**: antilog, phongcheckprofiles, noobtrade, panda-anti-spam.
- **Không tắt trong phiên này** — cần chủ dự án quyết + kiểm chứng runtime (BLK-14).
- Cách khôi phục nếu lỡ tắt: đổi tên `*.jar.disabled` → `*.jar` (đã có backup ở
  `BACKUPS/P6_QA_FIX_20261220-161128/PRE` và `QA_MODMANIFEST_MAPMOI_20261220.csv` ghi file gốc).

## TNTD đã tự bù những gì (P9)
- Anti-drop + anti-explode trong SafeZone (mixin) — trước đây thiếu.
- Jail/mute thật (PunishmentManager) — trước đây thiếu.
- SafeZone break/place/pvp/explode — đã có từ Wave11; nay hooks đầy đủ (explode + drop mới).
- Giám sát: `SecurityAuditLog` (bảo mật) + `ledger` (rollback) bổ trợ nhau, không trùng.
