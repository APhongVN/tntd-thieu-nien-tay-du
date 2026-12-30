# WAVE 5 REPORT — Combined RPG Resource Pack (`pack_format: 75`) & WorldEdit Playbook V2 (`prompt7-rc5`)

- **Ngày thực hiện:** `2026-12-19`
- **Source tree:** `C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\PROJECTS\ThieuNienTayDu`
- **Backup pre-edit:** `TNTD_WORKSPACE\BACKUPS\WAVE5_ASSETPACK_20261219\HeartHudPackService.java`
- **`TNTD_WORLD_BAKE`:** rỗng ở cả 3 scope (`Process=[] User=[] Machine=[]`)

## 1. Artifact & Bảo toàn Baseline

| Hạng mục | Đường dẫn | Kích thước | SHA-256 / SHA-1 | Trạng thái |
|---|---|---:|---|---|
| **Candidate mới nhất (`prompt7-rc5`)** | `TNTD_WORKSPACE\STAGING\ThieuNienTayDu-1.0.0-prompt7-rc5.jar` | `873,019 B` | SHA-256 `76EC19AFD495812F85896F4469F9559D29032456F418F682ECB4B5A253908884` | **STAGED & INSTALLED IN QA** |
| **Standalone RPG Pack (`pack_format: 75`)** | `TNTD_WORKSPACE\STAGING\TNTD_RPG_PACK_1.21.11_v1.zip` | **`19,255 B` (~19 KB)** | SHA-1 **`ba5d66a2eb912ca93c45c903de04fdba20994788`** | **EXPORTED + COPIED TO QA `resourcepacks/`** |
| **QA Profile JAR** | `TNTD_MapMoi_20261217\minecraft\mods\ThieuNienTayDu-1.0.0.jar` | `873,019 B` | SHA-256 `76EC19AFD495812F85896F4469F9559D29032456F418F682ECB4B5A253908884` | Đã nâng từ `rc4` → `rc5` |
| **Primary Baseline JAR (P13)** | `1.21.11(1)\minecraft\mods\ThieuNienTayDu-1.0.0.jar` | `797,597 B` | SHA-256 `38A6EAE4653030F82E4D3EB1B812A65CC1C16776EFAF739251DF60B06256A661` | **KHÔNG BỊ SỬA** |
| **World gốc (`TNTD_RADMIN_WORLD`)** | `1.21.11(1)\minecraft\saves\TNTD_RADMIN_WORLD` | `63` files | `level.dat`: `27D7D5FC...8959` | **KHÔNG BỊ SỬA** |

## 2. Thành phần mới trong Lần 5

1. **`TntdAssetPack.java` (100% pure Java, tự vẽ PNG không phụ thuộc AWT/file ngoài):**
   - Gộp đầy đủ `47` sprite tim trong suốt của `HeartHudPack` (`pack_format: 75`).
   - **Negative Space Font** (`assets/tntd/font/space.json`, `\uE100–\uE10F` từ `-128` đến `+128` px) để căn chỉnh HUD/GUI chính xác từng pixel.
   - **Khung GUI Cổ Trang** (`assets/tntd/font/gui.json`, `\uE001` → `gui_panel.png` `176×166`: viền vàng cổ điển, thanh tiêu đề đỏ son, nền ngọc đen).
   - **3 Native 1.21.11 `item_model` assets** (`assets/tntd/items/<id>.json` + `models/item/<id>.json` + PNG `32×32`):
     - `tntd:ruyi_jingu_bang` (**Gậy Như Ý**)
     - `tntd:celestial_token` (**Lệnh Bài Thiên Đình**)
     - `tntd:bagua_halo` (**Trận Pháp Bát Quái** — dùng cho `ItemDisplay` VFX)
   - Mọi entry ZIP cố định timestamp `0L` → SHA-1 khớp byte-for-byte giữa file `.zip` xuất rời và HTTP server tích hợp trong `HeartHudPackService` (`ba5d66a2eb912ca93c45c903de04fdba20994788`).
   - Ảnh preview lưu tại: `TNTD_WORKSPACE\STAGING\PACK_PREVIEW\` (`ruyi_jingu_bang.png`, `celestial_token.png`, `bagua_halo.png`, `gui_panel.png` — đã mở kiểm tra trực quan từng ảnh).
2. **`HeartHudPackService.java`:** chuyển sang phục vụ `TntdAssetPack.buildCombinedZip()` tại cùng endpoint `/tntd-heart-hud.zip`.
3. **`TntdAssetPackTest.java`:** xác minh đầy đủ 47 sprite tim, JSON hợp lệ cho 2 font + 3 item definition + 3 item model, header PNG đúng kích thước/RGBA, và SHA-1 bất biến.
4. **`WORLDEDIT_HUB_AND_REALM_PLAYBOOK_V2.md`:** bộ lệnh `worldedit-mod-7.4.2.jar` dán chạy ngay cho 4 lỗi Hub/Linh Sơn (`012`, `010`, `014`, `005`), bảng palette 6 khu vực, đảo mây/ao sen/brush địa hình, cách dùng `image2map` và checklist ảnh chụp.

## 3. Kết quả kiểm thử

| Mức kiểm thử | Kết quả | Bằng chứng |
|---|---|---|
| **Gradle Build (`prompt7-rc5`)** | **PASS** (`33s`, 0 cảnh báo compile) | `BUILD SUCCESSFUL in 33s` (`task-674.log`) |
| **JUnit (`:test`)** | **PASS — 34 suites \| 156/156 tests \| 0 fail \| 0 error \| 0 skip** | `TntdAssetPackTest` PASS |
| **Fabric GameTests (`:runGameTest`)** | **PASS — 17/17 required tests** | `All 17 required tests passed :)` (`5.185 s`) |
| **Kiểm tra trực quan 4 PNG preview** | **PASS** | 4/4 ảnh rõ nét, đúng palette vàng–đỏ son–ngọc bích |
| **Hiển thị pack trong Client Vanilla 1.21.11 / SGui thực tế** | **NOT TESTED** | Chưa mở client render trực tiếp trong game |
