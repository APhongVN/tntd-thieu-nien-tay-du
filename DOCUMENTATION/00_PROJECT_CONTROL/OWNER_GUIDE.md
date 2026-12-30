# OWNER_GUIDE — hướng dẫn chủ server (A_PhongVN / || WindyzPhong ||)

## 1. Chạy server
```
Chuột phải/double-click:  SERVER_PAPER\start.bat
```
`start.bat` đã ghim Java 25. **Không đổi sang Java 21** (BetterModel sẽ crash).

## 2. Vào server (LAN)
1. Bật `start.bat`, chờ `Done (...)!`.
2. Mở Minecraft **1.21.11** → Multiplayer → server LAN tự hiện (LANBroadcaster) hoặc thêm `localhost`.
3. Lần đầu: `/register <pass> <pass>` → `/login <pass>` (AuthMe).

## 3. Lệnh người chơi
| Lệnh | Tác dụng |
|---|---|
| `/tntd status` | Xem Vault/LuckPerms/người online |
| `/tntd actions` | Xem action AI đã đăng ký |
| `/hoso` | Hồ sơ nhân vật |
| `/tuvi` | Bảng 9 bậc tu vi + tiến độ |
| `/chontuong [1-10]` | Chọn tướng |
| `/chieu` | Xem 4 chiêu + Linh Khí hiện tại |
| `/chieu 1..4` | Thi triển chiêu |

## 4. Quyền đang cấu hình (LuckPerms)
| Nhóm | Người |
|---|---|
| owner | `truong12345` |
| admin | `Toji` |
| player | `minhnhatdeptri` + mặc định |
| helper / moderator | (chưa gán ai) |

**Cần bạn xác nhận**: tài khoản nào chính thức là owner (theo UUID, không theo tên).
Hiện owner được gán là `truong12345` (từ dữ liệu P22) — nếu sai, cần nói rõ để sửa.

## 5. Bản đồ
- `http://localhost:8100` — BlueMap (web). Vào game gõ `/bluemap` để xem link.
- Chưa có hub/realm build — map hiện là seed tự nhiên.

## 6. Bảo mật
- RCON **đang tắt** (`enable-rcon=false`).
- `online-mode=false` → **chỉ LAN**. Muốn mở Internet phải chọn:
  - (A) `online-mode=true` — cần tài khoản Minecraft Microsoft chính chủ; hoặc
  - (B) giữ offline-mode + bật `white-list=true` + `prevent-proxy-connections=true`.

## 7. Tài liệu cần đọc
1. `00_PROJECT_CONTROL/MASTER_PROJECT_STATUS.md` — trạng thái thật
2. `00_PROJECT_CONTROL/MASTER_ROADMAP.md` — lộ trình
3. `00_PROJECT_CONTROL/CURRENT_PRIORITIES.md` — việc kế tiếp
4. `README.md` — bản đồ toàn bộ tài liệu