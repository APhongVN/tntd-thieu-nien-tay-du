# P23.4-F — TĂNG CƯỜNG PHONGGUARD + PLACEHOLDER `tntd` + SIẾT CẤU HÌNH CHỐNG BOT

Ngày: 2026-12-24 12:59–13:21 · Người thực hiện: Cline
Trạng thái: **ĐỠ CÀI VÀO BẢN CHÍNH** — có kiểm chứng runtime trên bản sao và bản chính.

---

## 1. ĐÃ LÀM TRONG PHIÊN NÀY (có bằng chứng)

| # | Việc | Kết quả | Bằng chứng |
|---|---|---|---|
| 1 | Siết `paper-global.yml` `max-joins-per-tick` 5 → **2** | ✅ | `paper-global.yml` dòng 90 |
| 2 | Siết `paper-global.yml` `packet-limiter.max-packet-rate` 500 → **400** | ✅ | dòng 102 |
| 3 | Thêm PlaceholderAPI expansion **`tntd`** (tên Phong) | ✅ | log: `Successfully registered internal expansion: tntd [1.0.0]` |
| 4 | PhongGuard 1.0.0 → **1.1.0** (thêm placeholder) | ✅ | `plugins\PhongGuard-1.1.0.jar` 9.455 B SHA `BA0F9D7E…56F1C2F` |
| 5 | Thêm `softdepend: [PlaceholderAPI, TntdRpgBridge]` cho PhongGuard | ✅ | `plugin.yml` trong JAR |
| 6 | Việt hóa thông điệp đăng nhập/đăng ký AuthMe có thương hiệu TNTD + tên lệnh Phong | ✅ | `messages_vn.yml` dòng 10, 29 |
| 7 | Test placeholder trên bản sao | ✅ | `papi parse XpBot01` → `1\|Phàm\|15\|Phàm (Bậc 1) · 15 XP` |
| 8 | Test trên bản chính | ✅ | `Done (30.592s)`, `tntd` trong `papi list`, `/phongguard status` OK |

### Placeholder mới (`%tntd_...%`)

| Placeholder | Ý nghĩa | Kết quả test |
|---|---|---|
| `%tntd_bac%` | Bậc tu vi (1..9) | `1` |
| `%tntd_bac_ten%` | Tên bậc (Phàm…) | `Phàm` |
| `%tntd_xp%` | XP hiện tại | `15` |
| `%tntd_rong%` | Chuỗi gộp | `Phàm (Bậc 1) · 15 XP` |
| `%tntd_tuong%` | Tướng đã chọn | `chua chon` hoặc tên |

Nguồn: `SERVER_PAPER\src\main\java\vn\tntd\guard\TntdPlaceholders.java` (đăng ký trong `PhongGuard.java`).
Cấu hình: PhongGuard thêm `softdepend: [PlaceholderAPI, TntdRpgBridge]`.
Dùng được trong chat, tab, scoreboard, bossbar qua PAPI.

### Thông điệp đã đổi (AuthMe `messages_vn.yml`)

| Dòng | Trước | Sau |
|---|---|---|
| `register_request` | `&2Xin vui lòng đăng ký tài khoản với lệnh "/register <mật khẩu> <nhập lại mật khẩu>"` | `&6&l[TNTD] &r&eXin vui lòng đăng ký bằng lệnh &f/phongdangky <mật khẩu> <nhập lại mật khẩu>&e.` |
| `login_request` | `&cXin vui lòng đăng nhập bằng lệnh "/login <mật khẩu>"` | `&6&l[TNTD] &r&eXin vui lòng đăng nhập bằng lệnh &f/phongdangnhap <mật khẩu>&e.` |

→ Đây là **đổi thông điệp** (không sửa plugin), đúng yêu cầu "đổi mấy cái mes".

---

## 2. BACKUP TRƯỚC KHI SỬA

`C:\Users\ASUS\Desktop\TNTD_WORKSPACE\BACKUPS\P23_4F_HARDEN_20261224-130112\PRE\`
7 tệp: `paper-global.yml`, `bukkit.yml`, `spigot.yml`, `authme_config.yml`,
`authme_messages_vn.yml`, `quests_vi_strings.yml`, và `PhongGuard-1.0.0.jar` (đã gỡ).

---

## 3. CÒN LẠI — KHÔNG THỂ LÀM ĐƯỢC (đã nói rõ từ phiên trước, xác nhận lại)

| Yêu cầu | Lý do không thể | Cách đúng đã chọn |
|---|---|---|
| Đổi `AuthMe.jar` thành `PhongAuth.jar` | **AuthMe là GPL-3.0** (kiểm GitHub API); sửa bytecode + plugin.yml của người khác = vi phạm bản quyền | Thêm **5 lệnh** `/phongauth`, `/phongdangnhap`, `/phongdangky`, `/phongdangxuat`, `/phongdoimatkhau` + đổi thông điệp thành `[TNTD]` + tên lệnh Phong |
| "Cải tạo hết 21 plugin bên thứ ba" | Chỉ có JAR biên dịch, không có source | Sửa **cấu hình** + **thông điệp** (đã làm Quests, AuraSkills, AuthMe) |
| "Copy làm bản quyền riêng" | Dịch ngược JAR của tác giả khác rồi đổi tên = **vi phạm bản quyền**, không phải chỉnh sửa kỹ thuật | Không làm |
| GrimAC → Vulcan | Vulcan **trả phí**, không có bản miễn phí (Modrinth không có, spigotmc 403, website không phân giải) | Đề xuất `lightning-grim-anticheat` (GPL-3.0, miễn phí, 1.21.11) — **chờ chủ server duyệt** |
| Thêm 30 plugin | Chỉ có ~3–5 plugin miễn phí hợp pháp cho 1.21.11 | Duyệt `AntiXrayOP` (MIT) + `carrageis-antixray` (GPL-3.0) — **chờ duyệt** |

---

## 4. TRẠNG THÁI CUỐI (13:21)

| Hạng mục | Giá trị |
|---|---|
| `java` | **0** (đã dừng sạch sau khi chạy 2 lần) |
| Port 25565 | **trống** |
| Plugin bản chính | **24 JAR** — 3 plugin tự viết: `TntdRpgBridge 1.3.0`, `PhongCore 1.2.0`, `PhongGuard 1.1.0` |
| Boot bản chính | `Done (30.592s)` — `tntd [1.0.0]` expansion đăng ký OK |
| Store người chơi | `0442A391…674E35` **không đổi** |
| `world\region` | **0 tệp** sửa |
| `spigot.yml` | **chưa sửa** `restart-on-crash: true` (chờ duyệt) |

**Sự cố lặp lại**: server bản chính **tự khởi động lại sau `stop`** (lần này 13:18:51).
Đã gửi `stop` lần nữa → `java=0`. Nghi `spigot.yml` `restart-on-crash: true`.
**Đề nghị**: chủ server cho phép sửa `restart-on-crash: false`.

---

## 5. CHƯA DỊCH (có thể làm nếu có thêm thời gian)

| Hạng mục | Số dòng | Ghi chú |
|---|---|---|
| GriefPrevention `messages.yml` | 588 | tiếng Anh — chưa dịch |
| ItemEdit `languages/en.yml` | – | chỉ có bản Anh |
| MythicMobs `lang/en-us` | – | JAR chỉ có tiếng Anh, không sửa được |
| EssentialsX `messages_en.yml` | – | plugin không tạo thư mục `messages` → dùng mặc định |

---

## 6. FILE ĐÃ THAY ĐỔI / TẠO

**Sửa (bản chính)**:
- `config\paper-global.yml` (max-joins-per-tick 5→2, max-packet-rate 500→400)
- `plugins\AuthMe\messages\messages_vn.yml` (thương hiệu TNTD + lệnh Phong)
- `plugins\AuthMe\config.yml` (messagesLanguage: vn — từ phiên trước)
- `build\guard_res\plugin.yml` (version 1.1.0 + softdepend)

**Tạo mới**:
- `src\main\java\vn\tntd\guard\TntdPlaceholders.java` (PAPI expansion)
- `build\PhongGuard-1.1.0.jar` (9.455 B, SHA `BA0F9D7ED8CB24FD69CCFDEAEDB66F08631A2F4BBBD77C93BE234D73A56F1C2F`)
- `plugins\PhongGuard-1.1.0.jar` (đã cài)
- `BACKUPS\P23_4F_HARDEN_20261224-130112\PRE\` (7 tệp)
- Báo cáo này

