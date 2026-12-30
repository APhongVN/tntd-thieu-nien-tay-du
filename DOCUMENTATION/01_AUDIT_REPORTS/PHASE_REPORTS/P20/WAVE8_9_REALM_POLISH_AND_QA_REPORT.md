# WAVE 8 & 9 REPORT — 6-Realm Polish, Pack v2, HTTP Delivery Test & QA P0 Quarantine (`prompt7-rc7`)

- **Ngày thực hiện:** `2026-12-19`
- **Source tree:** `C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\PROJECTS\ThieuNienTayDu`
- **Backup pre-edit Wave 8:** `TNTD_WORKSPACE\BACKUPS\WAVE8_REALM_POLISH_20261219\` (5 file gốc + `MANIFEST_PRE_SHA256.txt`)
- **Quarantine backup Wave 9 (QA ONLY):** `TNTD_WORKSPACE\BACKUPS\QUARANTINED_MODS_20261219-185947\` (3 mod P0 từ QA profile + `MANIFEST_SHA256.txt`)

## 1. Artifact & Bảo toàn Baseline

| Hạng mục | Đường dẫn | Kích thước / Số lượng | Hash | Trạng thái |
|---|---|---:|---|---|
| **Candidate mới nhất (`prompt7-rc7`)** | `TNTD_WORKSPACE\STAGING\ThieuNienTayDu-1.0.0-prompt7-rc7.jar` | `882,085 B` | SHA-256 `A14BF1BC78CB5672A0621A312C83F126A8C44F31CDF7C2441B7D860BAFC2307F` | **STAGED & INSTALLED IN QA** |
| **Combined RPG Pack v2 (`pack_format: 75`)** | `TNTD_WORKSPACE\STAGING\TNTD_RPG_PACK_1.21.11_v2.zip` | `23,592 B` (~23 KB) | SHA-1 `90622ccbecc0773ff315cb2c6e6e4d9b7743bdf3` | **EXPORTED + QA `resourcepacks/`** |
| **QA Profile `mods/`** | `TNTD_MapMoi_20261217\minecraft\mods\` | **`77` file** *(đã cách ly 3 P0)* | `prompt7-rc7` | **CLEANED (QA ONLY)** |
| **Primary Baseline JAR (P13)** | `1.21.11(1)\minecraft\mods\ThieuNienTayDu-1.0.0.jar` | `797,597 B` / `80` mods | SHA-256 `38A6EAE4653030F82E4D3EB1B812A65CC1C16776EFAF739251DF60B06256A661` | **KHÔNG BỊ SỬA** |
| **World gốc (`TNTD_RADMIN_WORLD`)** | `1.21.11(1)\minecraft\saves\TNTD_RADMIN_WORLD` | `63` files | `level.dat`: `27D7D5FC...8959` | **KHÔNG BỊ SỬA** |

## 2. Lần 8 — Mở rộng thẩm mỹ & VFX phủ đủ 6 Realm

1. **4 `item_model` native MC 1.21.11 mới** trong `TntdAssetPack.java` & `TntdItems.java` (nâng tổng số lên **7 item**, đủ tab-complete trong `/tntdgive`):
   - `tntd:bodhi_bead` (**Bồ Đề Châu** — Linh Sơn)
   - `tntd:dragon_pearl` (**Định Hải Long Châu** — Long Cung)
   - `tntd:hell_decree` (**Diêm La Lệnh** — Địa Phủ)
   - `tntd:demon_seal` (**Yêu Hoàng Ấn** — Yêu Vực)
   - *(Đã mở kiểm tra trực quan cả 4 PNG `32×32` tại `STAGING\PACK_PREVIEW_V2\`: sắc nét, đúng bản sắc từng realm.)*
2. **Hiệu ứng cổng & ambient riêng từng realm** trong `RealmPortals.java` + nối từ `ModEvents.java` (mỗi `200` tick, cooldown cá nhân `25s`, 100% vanilla sound/particle):
   - Thiên Đình (`END_ROD` + `BLOCK_BELL_USE`)
   - Linh Sơn (`WAX_ON` + `BLOCK_AMETHYST_BLOCK_CHIME`)
   - Long Cung (`BUBBLE_POP` + `BLOCK_CONDUIT_ACTIVATE`)
   - Địa Phủ (`SOUL_FIRE_FLAME` + `BLOCK_RESPAWN_ANCHOR_SET_SPAWN`)
   - Yêu Vực (`FLAME` / `ASH` + `ENTITY_BLAZE_AMBIENT`)
   - Hub (`PORTAL` / `CHERRY_LEAVES` + `ENTITY_ENDERMAN_TELEPORT`)
3. **VFX đột phá cảnh giới** trong `SkillEngine.updateStats()`: theo dõi `LAST_RANK_LEVEL` — chỉ nổ vòng `END_ROD`, hạt `TOTEM_OF_UNDYING`, âm `UI_TOAST_CHALLENGE_COMPLETE` + thông báo chúc mừng khi bậc thực sự tăng (`isBreakthrough(prev, level)`), **không** spam lúc mới đăng nhập.
4. **`Wave8RealmPolishTest.java`:** kiểm chứng 7 `item_model` JSON/PNG/SHA-1 bất biến, `realmKeyForIndex()`, và guard `isBreakthrough()`.

## 3. Lần 9 — Kiểm chứng HTTP Pack & Cách ly P0 trên QA

1. **Test tải gói `TNTD_RPG_PACK_1.21.11_v2.zip` qua TCP HTTP thật (`com.sun.net.httpserver.HttpServer`):**
   - `HTTP 200 OK` | `Content-Type: application/zip` | `23,592 B` | **`sha1Match=true`** (`90622ccbecc0773ff315cb2c6e6e4d9b7743bdf3`).
2. **Cách ly 3 mod P0 trên QA Profile `TNTD_MapMoi_20261217\minecraft\mods` (`80 → 77` file):**
   - `loader-0.19.2 (1).jar` (`3,533 B`)
   - `Meteor-Client-Mod-Fabric-1.21.11.jar` (`4,794,545 B`)
   - `panda-anti-exploit-2.1.1_1.21.11.jar` (`306,136 B`)
   - *(Đều được **chuyển** sang `BACKUPS\QUARANTINED_MODS_20261219-185947\`, không xóa vĩnh viễn.)*

## 4. Kết quả kiểm thử

| Mức kiểm thử | Kết quả | Bằng chứng |
|---|---|---|
| **Gradle Build (`prompt7-rc7`)** | **PASS** (`36s`) | `BUILD SUCCESSFUL in 36s` (`task-778.log`) |
| **JUnit (`:test`)** | **PASS — 35 suites \| 158/158 tests \| 0 fail \| 0 error \| 0 skip** | `Wave8RealmPolishTest` PASS |
| **Fabric GameTests (`:runGameTest`)** | **PASS — 18/18 required tests** | `All 18 required tests passed :)` (`4.358 s`) |
| **TCP HTTP Pack Download** | **PASS** | `status=200 \| application/zip \| 23,592 B \| sha1Match=true` |
| **Visual PNG Preview (4 icon mới)** | **PASS** | Đã mở kiểm tra trực quan cả 4 ảnh |
| **Client Rendering / 2 máy Radmin VPN thật / Primary cleanup / Firewall ON** | **NOT TESTED / OWNER ACTION** | Cần bạn bật lại Windows Firewall, duyệt chạy quarantine cho Primary (nếu muốn) và test 2 máy Radmin thật |
