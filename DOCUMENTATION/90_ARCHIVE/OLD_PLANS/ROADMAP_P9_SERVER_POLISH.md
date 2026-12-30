# ROADMAP P9 — SERVER POLISH (jail/mute/LP GUI/trade 54ô/hero GUI/bảo vệ)

Ngày lập: 2026-12-21. Người lập: phiên P9 (theo yêu cầu chủ dự án).

## 0. Hiện trạng đã xác minh (không đoán)

| Hạng mục | Hiện trạng thật (bằng chứng) |
|---|---|
| **Jail** | **KHÔNG TỒN TẠI** — 0 kết quả grep `jail` trong toàn bộ source (trừ `GuiStyle.MUTED`) |
| **Mute** | **NỬA VỜI**: `DataManager.mutedPlayers` + `isMuted/setMuted` + persist JSON có sẵn, nhưng **KHÔNG có event nào kiểm tra** (`ALLOW_CHAT_MESSAGE` chỉ kiểm quarantine + anti-spam). Cũng không có lệnh mute. |
| **LP (LuckPerms)** | Có mod LuckPerms-Fabric 5.5.21 (API `net.luckperms.api.*` có trong JAR), nhưng TNTD **chưa có GUI/command nào** đọc/ghi nhóm-quyền. |
| **Vùng bảo vệ** | `SafeZoneManager` có sẵn (hub_safe r128, hub_arena r28) + `canBreak/canPlace/canPvp/canExplode/canPlayerBreak/canPlayerPlace`. **`canExplode` CHƯA CÓ HOOK** → nổ block trong hub chưa bị chặn. |
| **Anti-drop** | **KHÔNG TỒN TẠI** — chưa có chỗ nào chặn `dropItem` trong vùng an toàn |
| **Hero GUI** | `RpgGuis.openHeroSelect` dùng **SGui**, và **CHẶN ĐỔI** nếu đã chọn tướng ("Không thể đổi!") dù `/chontuong <tên>` cho đổi có phí. → vanilla client không thấy GUI. |
| **Trade GUI** | `NpcTradeGui` dùng **SGui**, 1 offer = 1 ô, không có bàn chế nhiều nguyên liệu |
| **GUI quản lý server** | Không có; chỉ `NpcTradeAdminGui` (admin trade) và `NpcTradeGui` (player trade) |
| **Mod bảo vệ QA** | `crashexploitfixer`, `packetward`, `panda-anti-spam`, `tickshield`, `ledger`; trùng chức năng: `antilog`, `phongcheckprofiles`, `noobtrade`, `trade`, `essential_commands` |
| **200 tiêu chí** | Doc `TNTD_200_CRITERIA_MASTER_AUDIT_...md` chốt 19/12 22:50 (85 DONE / 25 PARTIAL / 31 NOT TESTED / 51 NOT STARTED / 8 OWNER) — **chưa cập nhật** theo P6B/P8 |

## 1. Phạm vi P9 (đợt này — làm tuần tự, có test)

### A. Cấm/Quản lý người chơi: JAIL + MUTE (persist, có lệnh, có GUI)
- **A1** `PunishmentManager` (mới, `security/`): lưu JSON `tntd_punishments.json` (AtomicJsonFile), mỗi mục `{uuid,type,untilEpochMs,reason,by}`; type = `JAIL|MUTE`.
  - API pure-Java: `jail(...)`, `unjail(uuid)`, `isJailed(uuid, now)`, `mute(...)`, `isMuted(uuid, now)`, `expire(now)` → JUnit test được không cần Minecraft.
  - **Mute có thời hạn**; **Jail có thời hạn** (kéo về điểm jail mỗi tick nếu ra ngoài).
- **A2** Hook enforcement:
  - `TntdSecurityBridge`: `ALLOW_CHAT_MESSAGE` thêm `PunishmentManager.isMuted(uuid)` → false + thông báo; `ALLOW_COMMAND_MESSAGE` chặn lệnh nếu jailed.
  - Trong `ServerTickEvents` (ModEvents): nếu jailed → kéo về điểm jail; `PunishmentManager.expire(now)`.
- **A3** Lệnh: `/tntdjail <player> [phút] [lý do]`, `/tntdunjail <player>`, `/tntdmute <player> [phút] [lý do]`, `/tntdunmute <player>` (admin-only).
- **A4** Khu jail: toạ độ cố định `JAIL_POS` (ghi chú để bake sau).
- **A5** Mọi thao tác ghi security log + có trong GUI quản lý (mục C).

### B. Lệnh `lp` cho admin (chi tiết từng người) + nâng cấp quyền
- **B1** `/tntdperm` (GET) + GUI 54 ô "QUẢN LÝ QUYỀN" liệt kê player online + bật/tắt quyền admin cho từng người (lưu `DataManager`), **không đụng** LuckPerms data.
- **B2** Tích hợp LuckPerms **tuỳ chọn** (reflection-guarded): nếu `LuckPermsProvider` tồn tại → hiển thị group hiện tại (read-only) và fallback nếu không có.
- **B3** Lệnh `/tntdadmin <player> on|off` + `/tntdperm` mở GUI.

### C. GUI quản lý server (một chỗ, 54 ô, vanilla-compatible)
- **C1** `AdminPanelGui` (mới, `gui/`): mở bằng `/tntdpanel` (admin-only), dùng **VanillaMenu**.
- **C2** Tab: Players / Security / Zones / Economy / World / Punishment / System.
- **C3** Tất cả thao tác qua `VanillaMenu` → server-authoritative, rate limit, log.
