# P23.4-A — KHẢO SÁT NGUỒN THẾ GIỚI TRỰC TUYẾN, KẾ HOẠCH NHẬP VÀ WARP

Ngày: 2026-12-24 · Người thực hiện: Cline
Workspace: `C:\Users\ASUS\Desktop\TNTD_WORKSPACE`
Trạng thái tổng: **PARTIAL** — đã khảo sát + tải 1 ứng viên có giấy phép MIT vào STAGING;
**chưa nhập vào world chính**, **chưa tạo warp**, chờ chủ server duyệt kế hoạch.

---

## 1. HIỆN TRẠNG THẾ GIỚI (điều tra trước khi nhập)

| Hạng mục | Giá trị | Bằng chứng |
|---|---|---|
| World chính | `SERVER_PAPER\world` — 167 tệp / 69,0 MB | `Get-ChildItem` |
| `world\region` | 16 tệp `.mca` / 66,0 MB (`r.-2.-2` … `r.1.1`) | danh sách tệp |
| `world_nether` / `world_the_end` | 19 tệp / ~0 MB mỗi cái | |
| Spawn | `setworldspawn 0 142 0` (P22, D05) | `MASTER_PROJECT_STATUS.md` §B |
| Vùng bảo vệ | WorldGuard `tntd_spawn` min(-40,60,-40) max(40,200,40) | `WorldGuard\worlds\world\regions.yml` |
| Warp hiện có | **0** — `plugins\Essentials\warps\` **rỗng**; không có `spawn.yml` | `Get-ChildItem` |
| Dấu vết "bake realm" | `world\tntd_data\bake_manifest.json` ghi hub `0,141,0`, thiên đình `0,63,-220`, linh sơn `220,63,0`, long cung `0,63,180`, địa phủ `-220,63,0`, yêu vực `-260,63,-260` | tệp (2026-12-20) |
| NPC/điểm dân cư | có `villager` + `mannequin` quanh spawn (đo bằng bot) | `bot_chat_T08.log` |
| BlueMap | 1.417 tệp / 175,4 MB, map: world, world_nether, world_the_end | `bluemap\web\settings.json` |

**Kết luận hiện trạng**: world hiện tại là **seed tự nhiên** + một số cấu trúc đã bake
(theo `bake_manifest.json`), **chưa có hub/5 realm như thiết kế**; `MASTER_PROJECT_STATUS`
§D vẫn ghi `World hub + 5 realm ... NOT STARTED`. Đề nghị chủ server xác nhận trạng thái này
trước khi quyết định nhập bản đồ.

### Danh sách bảo vệ trước khi nhập (không được ghi đè)

1. `SERVER_PAPER\world\region\*` (16 `.mca`), `world\level.dat`, `world\data\*`,
   `world\entities`, `world\poi`, `world\serverconfig`, `world\datapacks`.
2. `world\tntd_data\*` (bake manifest + legacy mod data).
3. `plugins\WorldGuard\worlds\*\regions.yml` (region `tntd_spawn`).
4. `plugins\Essentials\warps\` (khi tạo warp mới).
5. `plugins\TntdRpgBridge\tntd_bridge_players.json` + toàn bộ dữ liệu người chơi.
6. `server.properties`, `bukkit.yml`, `spigot.yml`, `paper-world*.yml`.

---

## 2. KHẢO SÁT NGUỒN TRỰC TUYẾN (P23.4-A bước 2–4)

### 2.1 Khả năng truy cập mạng từ máy này (đo bằng `curl.exe`, 2026-12-24)

| Domain | HTTP | Ghi chú |
|---|---|---|
| `example.com` | 200 | OK |
| `api.github.com`, `github.com`, `raw.githubusercontent.com` | 200 | OK |
| `modrinth.com` + `api.modrinth.com` + `cdn.modrinth.com` | 200 | **dùng được** |
| `registry.npmjs.org` | 200 | OK |
| `html.duckduckgo.com` | 200 lúc đầu, sau trả rỗng | **bị chặn/rate-limit** |
| `www.bing.com` | 200 nhưng nội dung không khớp truy vấn | không dùng được |
| **`www.planetminecraft.com`** | **403 Forbidden** | **KHÔNG truy cập được** |
| `www.curseforge.com` | **403** | KHÔNG |
| `www.minecraftmaps.com` | **403** | KHÔNG |
| `www.minecraft.net` | **000 (timeout)** | KHÔNG |
| `archive.org` | 200 | OK (chưa dùng) |
| `minecraft-schematics.com`, `mineways.com`, `9minecraft.net`, `minecraftbuildinginc.com` | 200 | schematic/không rõ giấy phép |

→ Nguồn **vừa truy cập được vừa có giấy phép rõ ràng** = **Modrinth** và **GitHub**.

### 2.2 Ứng viên đã khảo sát (có kiểm chứng)

| # | Tên | Tác giả | Chủ đề | Java/Bedrock | Kích thước | Phiên bản MC | Định dạng | Giấy phép | URL | HTTP | Kết luận |
|---|---|---|---|---|---|---|---|---|---|---|---|
| 1 | **More Chinese Structures** (`mcs`) | Silicon23 | tháp, thành, đền, làng, thuyền, núi kiểu Trung Hoa | **Java** | zip **1.888.239 B** / 553 entry | pack_format 48 → 1.21 / 1.21.1 | datapack (`.nbt`) | **MIT** | https://modrinth.com/datapack/more-chinese-structures · https://github.com/Silicon23/MoreChineseStructures | 200 (tải đủ byte) | **ĐÃ TẢI VÀO STAGING** — ưu tiên 1 |
| 2 | Japanese Temple - Structure | Modrinth | đền Nhật, tháp, torii | Java | `.jar` 3.042.405 B | 1.21 → 26.3 | datapack | **All-Rights-Reserved** | https://modrinth.com/datapack/japanese-temple | 200 | **LOẠI** |
| 3 | Chinese Village | Modrinth | làng Trung Hoa | Java | `.zip` 4.093.040 B | 1.20.1, 1.21.1 | datapack | **All-Rights-Reserved** | https://modrinth.com/datapack/chinese-village | 200 | **LOẠI** |
| 4 | Ancient Structures: Chinese [Datapack] | Modrinth | cấu trúc Trung Hoa | Java | `.zip` 199.587 B | **1.20.1** | datapack | **GPL-3.0-only** | https://modrinth.com/datapack/ancient-structures-chinese-dp | 200 | Khả thi nhưng **lệch phiên bản** |
| 5 | ZhengSZ's Wonderland | ZhengSZ | kiến trúc đạo giáo + hầm mộ | Java | `.zip` 701.721 B | **1.21** | datapack | **All-Rights-Reserved** | https://modrinth.com/datapack/zhengsz-wonderland | 200 | **LOẠI** |
| 6 | Aarun — Oriental Fantasy City 1000×1000 | PlanetMinecraft | thành phố phương Đông | Java world | ? | ? | ? | trang ghi yêu cầu ghi công (theo prompt) | https://www.planetminecraft.com/project/aarun---oriental-fantasy-city-10001000/ | **403** | **BLOCKED** — không kiểm chứng được |

### 2.3 Ứng viên KHÔNG dùng được / chưa xác minh

- **PlanetMinecraft** (gồm Aarun) — 403, không có gương thay thế tìm được.
- **CurseForge**, **MinecraftMaps** — 403.
- Các trang schematic — truy cập được nhưng **không có giấy phép rõ ràng** và chỉ là schematic rời.

### 2.4 Nguồn `MoreChineseStructures` đã tải (chi tiết)

```
STAGING\P23_4A_WORLD_SOURCES_20261224\mcs-v1.1.1.zip
  bytes  = 1.888.239
  sha256 = C994A6B4F1ECED7D0564165BE8840BC736B2D96CAC6387F8BAA7C636F210B564
  nguồn  = https://cdn.modrinth.com/data/ggOpkrVq/versions/AQb5QWz2/mcs-v1.1.1.zip
  repo   = https://github.com/Silicon23/MoreChineseStructures (MIT, commit cuối 2024-12-28)
STAGING\P23_4A_WORLD_SOURCES_20261224\LICENSE_MoreChineseStructures.txt (1.066 B, MIT)
```
Bên trong: `pack.mcmeta` (`pack_format: 48`, "traditional structures into minecraft 1.21"),
553 entry: `tower/` (3), `castle/` (2), `fleet/` (7), `temple/` (nhiều biến thể biome),
`village/grotto`, `village/yurt`, `sky/`…

→ **Đây là datapack, không phải world save.** Cách dùng: đặt vào `world\datapacks\`
hoặc `/place structure mcs:...`. **Không thay region hiện tại** → an toàn cho world đang chơi.

**Nghĩa vụ giấy phép MIT**: được dùng/sửa/phân phối lại, **phải giữ bản `LICENSE` +
copyright** (Silicon23, 2024) trong credits/tài liệu server.


---

## 3. KẾ HOẠCH BỐ CỤC HUB + 5 VÙNG (bước 5) — **PLANNED, chưa thực thi**

| Vùng | Nguồn cấu trúc | Có sẵn trong world chính? | Vị trí đề xuất | Ghi chú |
|---|---|---|---|---|
| Hub | `tntd_spawn` hiện có (0,142,0) | có (vùng an toàn) | `world` 0/142/0 | giữ nguyên |
| Hoa Quả Sơn | `mcs:temple/*` + `mcs:sky/*` | không | ví dụ `(-600, 120, -600)` | cần kiểm địa hình |
| Thiên Đình | `mcs:sky/*` + `mcs:tower/*` | không | `(0, 120, -900)` | cần nền đứng an toàn |
| Địa Phủ | `mcs:village/grotto/*` | không | `(-600, 30, 600)` | dưới lòng đất |
| Long Cung | **chưa có nguồn** — cần dựng thêm | không | `(600, 40, 600)` | PLANNED |
| Tây Thiên | `mcs:temple/*` + tháp | không | `(900, 130, 0)` | |

**Chưa có nguồn trực tuyến đủ tin cậy cho Long Cung (dưới nước) và Địa Phủ** → ghi **PLANNED**,
không tạo warp trỏ vào chỗ trống.

### Danh mục warp dự kiến — **PLANNED (chưa tạo warp nào)**

Cơ chế đã xác minh: **EssentialsX `/setwarp` + `/warp`** (`plugins\Essentials\warps\` hiện **rỗng**
→ 0 warp tồn tại).

| Warp | World | Tọa độ | Hướng nhìn | Mục đích | Lối về |
|---|---|---|---|---|---|
| `hub` | world | 0,142,0 | 0/0 | trung tâm | — |
| `hoaquason` | world | TBD | TBD | vùng 1 | `/warp hub` |
| `thiendinh` | world | TBD | TBD | vùng 2 | `/warp hub` |
| `diaphu` | world | TBD | TBD | vùng 3 | `/warp hub` |
| `longcung` | world | TBD | TBD | vùng 4 | `/warp hub` |
| `taythien` | world | TBD | TBD | vùng 5 | `/warp hub` |

---

## 4. ĐIỀU KIỆN CẦN CHỦ SERVER QUYẾT ĐỊNH

1. Có đồng ý dùng **datapack MIT `MoreChineseStructures`** không (đặt `world\datapacks\`)?
2. Chấp nhận giữ `LICENSE` + credits (MIT yêu cầu)?
3. Đồng ý **bố cục 5 vùng** (§3) hay đổi tọa độ/tên?
4. Long Cung / Địa Phủ cần dựng tay — có làm không?
5. Có muốn tiếp tục tìm nguồn khác cho PlanetMinecraft (hiện 403)?

---

## 5. NOT TESTED / BLOCKED

- Nhập bản đồ vào **bản chính**: **BLOCKED** (chờ duyệt; chưa ghi gì vào world chính).
- Chạy thử datapack trên bản sao: **NOT TESTED**.
- Hình ảnh / đi lại trong client: **NOT TESTED** (không có client).
- Aarun: **BLOCKED** (403).

---

## 6. ĐỀ XUẤT TIẾP THEO

1. Sao lưu world + config (`manifest SHA-256`) → bật bản sao → đặt `mcs` vào `world\datapacks\`
   → `/place structure mcs:temple_cherry` thử 1 chỗ → chụp ảnh nếu có client.
2. Chủ server duyệt → nhập vào bản chính, giữ bản sao rollback.
3. Tạo warp `/setwarp` sau khi có điểm đến thật.

