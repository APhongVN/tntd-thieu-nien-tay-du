# THIẾU NIÊN TÂY DU — || WindyzPhong ||

**Bản đồ tài liệu (Documentation Map)** · Cập nhật P23.0 (2026-12-23)

> Muốn tiếp tục dự án? Đọc đúng thứ tự này:
> 1. `00_PROJECT_CONTROL/MASTER_PROJECT_STATUS.md`  ← **trạng thái thật hiện tại**
> 2. `00_PROJECT_CONTROL/CURRENT_PRIORITIES.md`      ← đang làm gì
> 3. `00_PROJECT_CONTROL/MASTER_ROADMAP.md`          ← lộ trình
> 4. `02_ARCHITECTURE/SYSTEM_ARCHITECTURE.md`        ← kiến trúc
> 5. `01_AUDIT_REPORTS/BASELINE/P21_BASELINE_AUDIT.md` + `01_AUDIT_REPORTS/PHASE_REPORTS/P22/P22_PAPER_RPG_BAO_CAO.md`
> 6. `01_AUDIT_REPORTS/PHASE_REPORTS/P23/P23_DOC_REORG_REPORT.md` ← việc vừa làm

## Cây thư mục
| Thư mục | Nội dung |
|---|---|
| `00_PROJECT_CONTROL/` | Hiến chương, trạng thái master, roadmap, quyết định, ưu tiên, guide chủ server |
| `01_AUDIT_REPORTS/` | `BASELINE/` audit nền · `PHASE_REPORTS/Pxx/` báo cáo từng phase · `INCIDENTS/` sự cố |
| `02_ARCHITECTURE/` | Kiến trúc hệ thống, plugin, dữ liệu, mạng, AI, bảo mật |
| `03_GAME_DESIGN/` | Thiết kế gameplay: tu luyện, tướng, chiêu, boss, vật phẩm, kinh tế, rank |
| `04_WORLD_BUILDING/` | Thiết kế thế giới theo vùng (Lobby, Hoa Quả Sơn, Thiên Đình, ...) |
| `05_PLUGIN_SYSTEM/` | Inventory plugin, catalog, tương thích, quyền, lệnh, giấy phép |
| `06_AI_AND_AUTOMATION/` | BotHelper, BotAdmin, backlog automation, idea bank |
| `07_WEBSITE_AND_DISCORD/` | Website, dashboard, Discord, bot |
| `08_OPERATIONS/` | Vận hành: start/stop, Java, backup, RTP, mạng, resource pack |
| `09_SECURITY/` | Xác thực, owner identity, anti-cheat, anti-crash, chống exploit |
| `10_QA_AND_TESTING/` | Kế hoạch QA, test matrix, kết quả test |
| `11_RELEASES_AND_VERSIONS/` | Release notes, migration, rollback |
| `12_REFERENCE_LIBRARY/` | Tài liệu tham khảo, giấy phép tài nguyên |
| `13_REPORTS/` | Báo cáo ngày/tuần, sự cố, quyết định AI |
| `14_TEMPLATES/` | Mẫu báo cáo chuẩn |
| `90_ARCHIVE/` | Tài liệu lịch sử đã thay thế (không xoá) |
| `FILE_CATALOG.csv` | Danh mục toàn bộ file (đường dẫn, SHA-256, category, status) |

## Bảng trạng thái nhanh (P23.0, verify 2026-12-23)
| Hạng mục | Trạng thái |
|---|---|
| Paper 1.21.11 build 133 | CHẠY — java PID 23036, port 25565 |
| Java runtime | **Java 25.0.4** (ghim trong `start.bat`) |
| Plugin enabled | 23 (3 Paper + 20 Bukkit) |
| MythicMobs | 43 skill (40 TNTD + 3 mẫu) |
| BlueMap | CHẠY — port 8100 |
| RCON | **ĐÃ TẮT** (enable-rcon=false) |
| online-mode | false → **chỉ LAN** |
| World hub/realm | CHƯA XÂY |
| Client test | **NOT TESTED** |

## Quy ước tài liệu
- Không xoá tài liệu lịch sử — chuyển sang `90_ARCHIVE/`.
- Tên file: `Pxxx_YYYYMMDD_TOPIC.md` hoặc `TOPIC_NAME.md`.
- Mỗi tài liệu chỉ có 1 vị trí chính thức.
- Ghi rõ: `IMPLEMENTED` / `PARTIAL` / `PROPOSED` / `BLOCKED` / `NOT TESTED`.