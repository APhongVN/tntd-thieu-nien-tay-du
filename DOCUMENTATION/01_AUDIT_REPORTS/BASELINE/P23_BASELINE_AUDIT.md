# P023_20261223_BASELINE_AUDIT — P23.1 (verify máy đang chạy)
Ngày: 2026-12-23 · Phương pháp: đọc trực tiếp file/log/process, không tin báo cáo cũ.

## 1. Runtime & tiến trình
| Hạng mục | Giá trị | Bằng chứng |
|---|---|---|
| Java đang chạy | **25.0.4** | `run9.log` dòng `[bootstrap] Running Java 25`; `start.bat` ghim |
| java PID | **23036** | `Get-CimInstance Win32_Process -Filter "Name='java.exe'"` |
| Port game | 25565 | `Get-NetTCPConnection` |
| Port BlueMap | 8100 | `Get-NetTCPConnection` |
| Port RCON | **không mở** | port 25575 không có trong danh sách listen |

## 2. server.properties (đã verify)
| Khóa | Giá trị | Ghi chú |
|---|---|---|
| enable-rcon | false | ĐÃ TẮT |
| online-mode | **false** | LAN only |
| white-list | false | |
| spawn-protection | 16 | |
| max-players | 50 | |

## 3. Plugin
- 23 JAR trong `plugins\` (3 Paper + 20 Bukkit) — đã liệt kê từng tên.
- 2 plugin tự viết: `PhongCore-1.0.0.jar` (SHA `8728D2D3…`), `TntdRpgBridge-1.1.0.jar` (SHA `8D698C91…`).
- Boot cuối: `run9.log` → `Done (83.225s)`, **0 ERROR**.
- MythicMobs: `Loaded 43 skills` (40 TNTD + 3 Example).
- BlueMap: `Loaded!` + WebServer 8100.
- **Bằng chứng người chơi thật**: `run9.log` có `vuthanhdo issued server command: /tuvi`,
  `//wand`, và `[TNTD] vuthanhdo da roi di.` → PhongCore + TntdRpgBridge đang chạy thật, không chỉ boot.

## 4. Tài nguyên
| Hạng mục | Giá trị |
|---|---|
| RAM vật lý | 15,987 MB total / ~3,834 MB free tại thời điểm kiểm |
| Ổ C | 33.9 GB free |
| JVM | -Xms2G -Xmx4G -XX:+UseG1GC |

## 5. Cảnh báo phát hiện
1. **GrimAC đang spam alert** cho người chơi mới: `Grim » vuthanhdo failed Timer/TickTimer/Simulation`.
   → Cần kiểm tra cấu hình `GrimAC\config.yml` (mode, alert level) trước khi bật anti-cheat chính thức (P23.6).
2. **AuthMe GeoIP** không tải được `GeoLite2-Country.mmdb` (cần MaxMind key — không tự đăng ký).
3. `online-mode=false` + whitelist tắt → **không mở Internet**.
4. Server đang chạy nền từ PowerShell `Start-Process` — nên chuyển sang `start.bat` khi quản lý.
5. `RESOURCEPACKS\` rỗng, `WORLDS\` chỉ có manifest — chưa có world build.