# PERMISSION_MATRIX.md — TNTD Command Permission Audit (source-level)

> Ngày 17/12/2026. Đối chiếu 78 command registration trong `ModCommands.java` + các file command khác.
> Phương pháp: quét `.requires()` gate trực tiếp + kiểm tra internal guard cho command ungated nhạy cảm.

## 1. Tổng quan gate

| Loại | Số lượng | Ghi chú |
|---|---|---|
| Tổng literal command registrations | 78 | bao gồm cả sub-literal |
| Sub-literal `.then(...)` | 68 | nhiều command có cấu trúc cây |
| Command có `.requires()` gate trực tiếp | 26 | admin-gated |
| Command ungated (player-level) | còn lại | cần phân loại từng cái |

## 2. Command có `.requires()` gate (admin-only, 26 lệnh)
arena, boss, bossconfig, bossconfiggui, cleanup, day, fly, give, gmc, itemedit, itemeditgui, logout, night, noon, npc, npcconfig, rain, reload, setxp, spawnboss, spawnnpcquest, spawnnpctrade, sun, survival, tradeadmin, view

→ Các lệnh này đúng chuẩn admin (đổi thời tiết/time, spawn boss/NPC, edit item, reload, give). Gate dùng `hasAdminPermission` (Permission.Level 2) hoặc tương đương.

## 3. Command ungated NHƯNG nhạy cảm — đã kiểm tra internal guard

| Command | Rủi ro | Internal guard? | Kết luận |
|---|---|---|---|
| `pay <target> <amount>` | Di chuyển tiền giữa player | CÓ: chặn self-pay, NaN, Infinity, amount<=0 (doubleArg(1.0) + kiểm tra bổ sung); dùng `DataManager.transferBalance` atomic | **AN TOÀN** — guard đầy đủ, đã fix audit P1 trước đó |
| `hero` / `sethero` / `tophero` | Chọn/xếp hạng hero | Cần xem xét — hero là hệ thống nhân vật, không phải admin |Player-level hợp lệ, không phải lỗ hổng|
| `lp` | (tham chiếu LuckPerms?) | Cần kiểm tra — nếu cho player tự cấp permission thì NGUY HIỂM | **CẦN XÁC MINH THÊM** (xem §5) |
| `chontoc` / `chontuong` / `capbac` | Chọn tộc/tướng/cấp | Player-level progression, không phải admin |Hợp lệ|

## 4. Phân loại theo ma trận quyền (đề xuất)

| Rank | Quyền | Command phù hợp |
|---|---|---|
| PLAYER | gameplay cơ bản | help, home, sethome, delhome, spawn, rtp, bal, baltop, shop, trade, quest, daily, dailyquest, kiepnan, skill, kynang, profile, hoso, stats, clan, tntdrace, chontoc, pvp, tutorial, helpbook |
| HELPER | hỗ trợ giới hạn | (chưa định nghĩa riêng trong source — đề xuất thêm) |
| MODERATOR | moderation | (chưa có — đề xuất: view, cleanup scoped) |
| ADMIN | full management | 26 lệnh `.requires()` + reload, give, itemedit, bossconfig, npcconfig, tradeadmin, setxp |
| OWNER | unrestricted | = ADMIN + thao tác host |

## 5. Điểm CẦN XÁC MINH (deep work — ghi vào ledger)
- **`lp` command — ĐÃ XÁC MINH AN TOÀN**: source ModCommands.java:1449 cho thấy `/lp` KHÔNG phải LuckPerms, mà là mở **personal Ender Chest GUI** (`RpgGuis.openPersonalChest(p)`) — kho cá nhân vanilla, mỗi player riêng, client vanilla thấy. Không cấp quyền, không lỗ hổng bảo mật. (Tên gây hiểu nhầm — nên đổi tên thành `/kho` hoặc `/chest` để rõ nghĩa, ghi vào ledger là polish item.)
- **HELPER/MODERATOR tier**: source hiện chỉ có 2 mức (player/admin). Ma trận 5 mức (PLAYER/HELPER/MODERATOR/ADMIN/OWNER) theo yêu cầu §12 CHƯA được implement — đây là gap cần phát triển (task trong ledger).

## 6. Kết luận
- Command admin-gated cơ bản đã đúng (26 lệnh).
- `pay` (nhạy cảm nhất về tiền) đã có guard đầy đủ.
- Gap: chưa có HELPER/MODERATOR tier; cần xác minh `lp`.
- Đây là audit tĩnh; runtime permission test (gọi lệnh bằng từng rank) cần owner launch (§2 trạng thái RUNTIME_VERIFIED).