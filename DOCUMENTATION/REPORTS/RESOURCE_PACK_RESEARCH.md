# BÁO CÁO NGHIÊN CỨU & TUYỂN CHỌN RESOURCE PACK — THIẾU NIÊN TÂY DU (TNTD)

> Ngày kiểm định: `2026-12-28` · Nguồn dữ liệu: **Modrinth API v2 chính thức** ([modrinth_research_p44.json](file:///C:/Users/ASUS/Desktop/TNTD_WORKSPACE/SCRIPTS/logs/modrinth_research_p44.json)) và trang **CurseForge** chính thức.
> Nguyên tắc pháp lý: **Tuyệt đối không trích xuất, gộp hoặc phân phối lại tài nguyên ARR (All Rights Reserved) hay có điều khoản hạn chế khi chưa có phép bằng văn bản.** Ưu tiên resource pack Java Edition thuần (chạy trên client Minecraft 1.21.11 thông thường, không bắt buộc OptiFine/EMF/ETF).

---

## 1. BẢNG SO SÁNH 13 TÀI NGUYÊN ĐƯỢC CHỈ ĐỊNH NGHIÊN CỨU

| # | Tên tài nguyên | URL đầy đủ | Tác giả | Loại | Giấy phép | Phiên bản mới nhất / 1.21.11 | Phụ thuộc / Client mod | Quyết định tích hợp |
|---|---|---|---|---|---|---|---|---|
| 1 | **Conquest_** | https://modrinth.com/resourcepack/conquest_ | Conquest team (hidden members) | Resource Pack | **ARR** (`LicenseRef-All-Rights-Reserved`) | `1.21.11` (`1.21.11`) | Vanilla được (đẹp nhất khi có OptiFine/Continuity CTM) | **KHÔNG gộp** (ARR — cấm trích xuất/phân phối lại trong server pack) |
| 2 | **Klautos Fantasia** | https://modrinth.com/resourcepack/klautos-fantasia | `Klautos` | Resource Pack | **ARR** (`LicenseRef-All-Rights-Reserved`) | `19.1` (`1.21.11`) | Vanilla | **KHÔNG gộp** (ARR) |
| 3 | **Alacrity** | https://modrinth.com/resourcepack/alacrity | `Satellence` | Resource Pack | **ARR** (`LicenseRef-All-Rights-Reserved`) | `39` (`1.21.11`) | Vanilla | **KHÔNG gộp** (ARR) |
| 4 | **Excalibur** | https://www.curseforge.com/minecraft/texture-packs/excalibur | `Maffhew` | Resource Pack | **ARR** (CurseForge ID `326818`) | `1.21.x` | Vanilla | **KHÔNG gộp** (ARR) |
| 5 | **Fantasy Texture Pack** | https://modrinth.com/resourcepack/fantasy-texture-pack | `BrandonItaly` (Lasting Legacy) | Resource Pack | **ARR** (`LicenseRef-All-Rights-Reserved`) | `1.0.14` (`1.21.11`) | Vanilla | **KHÔNG gộp** (ARR — port từ Legacy Console Edition) |
| 6 | **Beaglie's UI Pack** | https://modrinth.com/resourcepack/beaglie-ui-pack | `Beaglie` + cộng tác viên | Resource Pack | **ARR** (`LicenseRef-All-Rights-Reserved`) | `1.4` (`1.21.11`) | Vanilla | **KHÔNG gộp** (ARR) |
| 7 | **GUI Overhaul** | https://modrinth.com/project/gui-overhaul | `itsquasi` | Resource Pack | **MIT** | `3.1` (`1.21.11`) | **Vanilla thuần (0 mod client)** | **ĐƯỢC CHỌN TẢI THỬ NGHIỆM** (giấy phép MIT cho phép chỉnh sửa & phân phối lại khi giữ ghi công) |
| 8 | **Gui's HUD & UI Edition** | https://modrinth.com/resourcepack/guis-hud-and-ui-edition | `GuiiVicent` | Resource Pack | **ARR** (`LicenseRef-All-Rights-Reserved`) | `0.4.5` (`1.21.11`) | Vanilla | **KHÔNG gộp** (ARR) |
| 9 | **Better HUD (`bhud`)** | https://modrinth.com/resourcepack/bhud | `Astyll` | Resource Pack | **ARR** (`LicenseRef-All-Rights-Reserved`) | `BHUD-v1.0` (`1.21.11`) | Vanilla | **KHÔNG gộp** (ARR) |
| 10 | **Fresh Animations** | https://modrinth.com/resourcepack/fresh-animations | `FreshLX` | Resource Pack | **Custom Terms** (`See Terms of Use`) | `1.11.3` (`1.21.11`) | **Bắt buộc EMF + ETF (hoặc OptiFine)** — không chạy trên client vanilla thuần | **KHÔNG gộp** (giới hạn điều khoản + yêu cầu mod client) |
| 11 | **Omnis' Enchantments** | https://modrinth.com/resourcepack/omnis-enchantments | `omnis` | Resource Pack | **ARR** (`LicenseRef-All-Rights-Reserved`) | `1.2.0` (`1.21.11`) | Shader/Vanilla | **KHÔNG gộp** (ARR) |
| 12 | **Komorebi Japanese Resource Pack** | https://modrinth.com/mod/komorebi-japanese-resourcepack | `otyagames09` | Resource Pack *(đường dẫn `/mod/` nhưng API trả `project_type=resourcepack`)* | **ARR** (`LicenseRef-All-Rights-Reserved`) | `7` (`1.21.11`) | Vanilla | **KHÔNG gộp** (ARR) |
| 13 | **Wolfhound Asian** | https://www.curseforge.com/minecraft/texture-packs/wolfhound-asian | `fainting_goat_` (Thistle) | Resource Pack | **ARR** (cho phép remix cá nhân có ghi công, hạn chế tái phân phối độc lập) | `1.21.x` | Vanilla | **KHÔNG gộp** trực tiếp vào server pack tự động (cần xin phép tác giả bằng văn bản nếu phân phối server pack) |

### Phát hiện bổ sung giấy phép mở (Modrinth `1.21.11`)
- **`Transparent Inventorys (GUI & HUD)`** (`xSpinHDx`, **CC-BY-SA-4.0**, 159.812 lượt tải): tùy chọn tham khảo thêm nếu muốn nền GUI trong suốt.
- **`Vietnamese dialects — Phương ngữ tiếng Việt`** (`ThienFakeVN`, **GPL-3.0-only**): chỉ liên quan chuỗi dịch địa phương, không cần gộp để giữ bản quyền pack TNTD sạch.

---

## 2. ĐỊNH HƯỚNG XÂY DỰNG `tntd_pack` RIÊNG (0 VI PHẠM BẢN QUYỀN)

Do **12/13** tài nguyên đề cử mang giấy phép **ARR / điều khoản riêng**, chiến lược chuẩn cho **Thiếu Niên Tây Du** là:
1. **Giữ lõi tự vẽ độc quyền `RESOURCEPACKS/tntd_pack`** (namespace `tntd`, `pack_format 75`, `0` ghi đè `assets/minecraft` ngoài các texture UI đã xin phép/MIT):
   - Bộ huy hiệu pixel `tntd_rank_badges` (cập nhật bỏ `OWNER/MOD/MEMBER/NEWBIE`, chỉ giữ `ADMIN`, `HELPER`, `PHÀM NHÂN` + 9 cảnh giới mới!).
   - Bộ icon `rank_*`, `se_book_*`, `race_*`, `realm_*`, `server-icon.png` 64×64.
   - Bổ sung mới (P44): **texture vũ khí dạng `cây cờ`** (các mẫu họa tiết khác nhau cho chế tạo/ải/sự kiện) và **sách phù chú đa model** cho bậc thường/hiếm/thần thoại.
2. **Tích hợp chọn lọc từ nguồn MIT (`GUI Overhaul` v3.1 — `itsquasi`)**:
   - Đã tải từ Modrinth CDN chính thức vào `BACKUPS/p44_downloads/` để kiểm cấu trúc file, thử nghiệm xung đột và chỉ lấy phần UI tương thích Vanilla `1.21.11` (kèm tệp `LICENSE` MIT + ghi công vào `ASSET_LICENSE_LEDGER.csv`).
   - Lưu ý: nếu muốn font tiếng Việt, thanh máu ẩn/ActionBar, và bossbar riêng → làm trực tiếp trong namespace `tntd` (không dùng shader ARR hay mod EMF/ETF).
3. **Bản sắc 5 Cõi trong pack (`tntd`)**:
   - `Hoa Quả Sơn`: sắc xanh ngọc bích / vàng đào / gỗ ấm.
   - `Long Cung`: sắc lam đại dương / san hô / trân châu.
   - `Địa Phủ`: sắc tím u minh / tro xám / đỏ quỷ hỏa.
   - `Thiên Đình`: sắc vàng kim / trắng mây / đỏ chu sa.
   - `Tây Thiên`: sắc vàng sen / cam Phật quang / gỗ đàn hương.

---

## 3. TRẠNG THÁI HIỆN TẠI & BẢN PHÁT HÀNH (`ARTIFACT`)

- **Bản pack đang hoạt động trước đợt sửa P44:**
  - Đường dẫn: `STAGING/P38_SMOKE_TEST/plugins/PhongOps/packs/tntd_resourcepack.zip` (và bản sao ở `P27_TEST_READY`, `RELEASES/P28_STAGING_READY`)
  - Số mục: `756` (`full`) / `753` (`lite`) · `pack_format: 75` · `0` lỗi JSON/PNG
  - **SHA-1:** `4bdfd9f710c38ab4377636333058fcd258f2186c`
  - **SHA-256:** `b0811b5a98c7f54c3435b935bb789e9198440b44e0b66cedaa486cf330cdafaa`
- **Đã tích hợp:** icon la bàn, `tntd_rank_badges`, `rank_*`, `se_book_*`, `race_*`, `realm_*`, `server-icon.png`.
- **Chưa tích hợp (đang triển khai P44+):** `GUI Overhaul` (MIT), texture **cây cờ vũ khí**, huy hiệu pixel 9 cảnh giới mới (`Phàm Nhân` → `Thần Cảnh`), **model Boss 3D**, texture môi trường khối riêng cho 5 cõi, ảnh chụp trước/sau từ client không cài mod.


## Cập nhật P45 (2026-12-29)
- **Bản phát hành mới:** `tntd_resourcepack.zip` (`full`) — `774` entries, `908,409` bytes, `pack_format 75`, `0` vanilla override.
- **SHA-1:** `e823420e4ebd7a0eedba7b81c5c465c3a48ccafa`
- **SHA-256:** `f7238b28b58a3600cf1ad0c5b33e35f17a029e6d0bd453558733111e9f7e6aa7`
- **Pack UUID:** `2d1fffe6-51d9-5f86-847e-2463b38a3aa7`
- **Bổ sung tích hợp:** 6 texture/model vũ khí Cây Cờ (`flag_weapon_default`, `hoaquason`, `longcung`, `diaphu`, `thiendinh`, `taythien`); tổng sổ cái `ASSET_LICENSE_LEDGER.csv` = `183` dòng.
- **Lưu ý `GUI Overhaul 3.1.zip` (MIT):** vẫn để ở `BACKUPS\p44_downloads\` vì gói gốc ghi đè trực tiếp `assets/minecraft/textures/gui/` và `validate_pack.py` cấm override `assets/minecraft/`.
