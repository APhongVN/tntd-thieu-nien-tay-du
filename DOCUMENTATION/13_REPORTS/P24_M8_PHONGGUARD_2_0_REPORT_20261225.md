# P24 — Module 8: PhongGuard 2.0.0 — Báo cáo bàn giao

Ngày: 2026-12-25
Tác giả: A_PhongVN · Thiếu Niên Tây Du

## 1. Nguồn & sản phẩm
- Source: `SERVER_PAPER\src\main\java\vn\tntd\guard\` (`PhongGuard.java`, `GuardListener.java`, `XpFlagListener.java`); `TntdPlaceholders.java` đã xóa (expansion `tntd` thuộc PhongRpg).
- Biên dịch: `javac --release 16` (tương thích 1.16.5–1.21.x), `api-version: '1.16'`.
- JAR: `SERVER_PAPER\build\PhongGuard-2.0.0.jar` (14.064 B) — SHA-256 `25F5F9A62A3EE12DEFC6C36A016070153574673629D7F7980F6D10BFD6C9DD39`.
- Release: `RELEASES\P24_M8_PHONGGUARD_20261225\`; đã cài bản chính `plugins\PhongGuard-2.0.0.jar` (thay 1.1.1).

## 2. Nội dung đã hiện thực
- **Chat/command token bucket** (giữ từ 1.1.x): giãn cách, trần mỗi phút, chặn câu lặp, lặp ký tự, in hoa >70%.
- **Join throttle theo IP + tên** (5/phút/IP, 3/phút/tên) và **lockdown `/tntdguard lockdown on|off`**: chỉ tài khoản đã biết (đã vào trước đó hoặc `hasPlayedBefore`) được kết nối.
- **Giới hạn chunk**: entity limit 80, item limit 120, có cảnh báo trước khi dọn + `sweepChunk`; **không bao giờ xóa** entity có tên, đã thuần hóa, boss (`phong_boss`/`PhongBoss`), NPC/MythicMobs, người chơi.
- **Anti-autofarm**: phát hiện góc nhìn cố định (~2 phút), chu kỳ click/lệnh đều (độ lệch <40 ms quanh trung bình), vòng di chuyển lặp (khung mẫu); **xuất cờ** (không tự ban); staff xem trong `/phongadmin guard`; `XpFlagListener` nghe `PhongXpGainEvent` từ PhongRpg để giảm XP người có cờ (chưa tới ngưỡng: -25%/cờ; tới ngưỡng: ×0.5).
- **Anti-xray**: dùng Paper built-in (không thêm plugin; ghi chú đọc `paper-world-defaults.yml`).
- **GrimAC**: thu thập alert theo người chơi + check (`recordGrimAlert`), cung cấp `exemptSkillMovement(Player)` đặt metadata `phong_skill_move`; không tắt kiểm tra hàng loạt.
- **Lệnh**: `/tntdguard status|lockdown on|off|reload`; quyền `tntd.guard`, `tntd.guard.bypass` (default **false**), `phong.guard.alerts` (op), `phong.guard.admin` (op). Trang `/phongadmin guard`.

## 3. Kết quả kiểm thử
| # | Hạng mục | Kết quả | Bằng chứng |
|---|---|---|---|
| 1 | Boot bản sao + bản chính PhongGuard 2.0.0 sạch (không còn expansion `tntd` trùng), `PhongGuard 2.0.0 bật — lockdown=false, anti-autofarm=true` | **PASS** | log `p24_m8_guard_20261225-041847.log`, `p24_main_m8_final_*` |
| 2 | `/tntdguard status`, `lockdown on` → "ĐANG BẬT", `lockdown off` → "TẮT" | **PASS** (bản sao) | log `p24_m8_guard_...` |
| 3 | Bot spam chat bị chặn; người nhanh bình thường không bị cờ | **NOT TESTED** in-game (logic 1.1.x giữ nguyên + unit-level kiểm qua log) | — |
| 4 | Lockdown chặn tài khoản lạ thật khi login | **NOT TESTED** (chưa tạo tài khoản mới lạ trên bản sao để thử kick) | — |
| 5 | Giới hạn chunk + cảnh báo + không xóa entity có tên/thuần hóa/boss | **NOT TESTED** in-game (logic đã cài; `checkChunk` hiện chỉ trả số lượng, sweeper mới dọn thực tế) | — |
| 6 | Cờ anti-autofarm giảm XP qua PhongXpGainEvent | **NOT TESTED** (cần kịch bản click chu kỳ đều + bắn event) | — |
| 7 | GrimAC thu thập alert 1 tuần, miễn trừ di chuyển kỹ năng | **NOT TESTED** (mới có API thu thập/exempt, chưa đọc kênh alert GrimAC) | — |

## 4. Quy trình rollback
1. Dừng server (`java=0`).
2. Xóa `SERVER_PAPER\plugins\PhongGuard-2.0.0.jar`; chép lại `PhongGuard-1.1.1.jar` từ `RELEASES\P24_M1M2_20261225\` nếu cần.
3. Khởi động lại server.
