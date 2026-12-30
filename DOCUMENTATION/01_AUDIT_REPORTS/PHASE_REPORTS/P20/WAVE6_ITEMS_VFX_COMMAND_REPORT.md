# WAVE 6 REPORT — Custom `item_model` Gameplay Wiring, Bagua Halo VFX & `/tntdgive` (`prompt7-rc6`)

- **Ngày thực hiện:** `2026-12-19`
- **Source tree:** `C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\PROJECTS\ThieuNienTayDu`
- **Backup pre-edit:** `TNTD_WORKSPACE\BACKUPS\WAVE6_ITEM_WIRING_20261219\` (`WukongUltimateVfx.java`, `BossManager.java`, `ModCommands.java`, `Wave4VerificationGameTests.java`)
- **`TNTD_WORLD_BAKE`:** rỗng ở cả 3 scope.

## 1. Artifact & Bảo toàn Baseline

| Hạng mục | Đường dẫn | Kích thước | SHA-256 | Trạng thái |
|---|---|---:|---|---|
| **Candidate mới nhất (`prompt7-rc6`)** | `TNTD_WORKSPACE\STAGING\ThieuNienTayDu-1.0.0-prompt7-rc6.jar` | `877,398 B` | `74B65B72868B4BEEFF4EE5A86D8E504D1CD545388585FF87A3413235591F14EB` | **STAGED & INSTALLED IN QA** |
| **QA Profile JAR** | `TNTD_MapMoi_20261217\minecraft\mods\ThieuNienTayDu-1.0.0.jar` | `877,398 B` | `74B65B72868B4BEEFF4EE5A86D8E504D1CD545388585FF87A3413235591F14EB` | Đã nâng từ `rc5` → `rc6` |
| **Primary Baseline JAR (P13)** | `1.21.11(1)\minecraft\mods\ThieuNienTayDu-1.0.0.jar` | `797,597 B` | `38A6EAE4653030F82E4D3EB1B812A65CC1C16776EFAF739251DF60B06256A661` | **KHÔNG BỊ SỬA** |
| **World gốc (`TNTD_RADMIN_WORLD`)** | `1.21.11(1)\minecraft\saves\TNTD_RADMIN_WORLD` | `63` files | `level.dat`: `27D7D5FC...8959` | **KHÔNG BỊ SỬA** |

## 2. Thay đổi đã hoàn thành trong Lần 6

1. **`TntdItems.java` (mới):** factory single-source gắn native MC 1.21.11 `DataComponentTypes.ITEM_MODEL` cho 3 item:
   - `tntd:ruyi_jingu_bang` (**Như Ý Kim Cô Bổng** — nền `IRON_SWORD`, `UNBREAKABLE`, lore, `tntd_item` NBT)
   - `tntd:celestial_token` (**Lệnh Bài Thiên Đình** — nền `PAPER`, `UNBREAKABLE`, lore, `tntd_item` NBT)
   - `tntd:bagua_halo` (**Trận Pháp Bát Quái** — dùng cho `ItemDisplay` VFX)
2. **`BossManager.createBossRewardItem()`:** gắn `TntdItems.applyModel(stack, TntdItems.ID_CELESTIAL_TOKEN)` lên vật phẩm thưởng Boss thế giới.
3. **`WukongUltimateVfx.cast()`:** sinh thêm **1 `ItemDisplay` Trận Pháp Bát Quái** (`tntd:bagua_halo`) nằm ngang dưới chân (`pitch = 90°`, `BillboardMode.FIXED`), phóng to mượt `0.25 → 3.2 → 4.0` rồi thu nhỏ `0.1` và tự `discard()` đúng `DISPLAY_LIFETIME_TICKS = 24` tick.
4. **`ModCommands.java` — lệnh admin `/tntdgive <item>`:** khóa bằng `hasAdminPermission`, có tab-complete cho `ruyi_jingu_bang`, `celestial_token`, `bagua_halo`.
5. **`Wave4VerificationGameTests.java`:** bổ sung `tntdItemsApplyNativeItemModelComponents` + cập nhật giới hạn display Wukong `29 + 1 = 30` (vẫn `< 32` và `<= 512`).

## 3. Kết quả kiểm thử

| Mức kiểm thử | Kết quả | Bằng chứng |
|---|---|---|
| **Gradle Build (`prompt7-rc6`)** | **PASS** (`30s`) | `BUILD SUCCESSFUL in 30s` (`task-710.log`) |
| **JUnit (`:test`)** | **PASS — 34 suites \| 156/156 tests \| 0 fail \| 0 error \| 0 skip** | XML `build\test-results\test\TEST-*.xml` |
| **Fabric GameTests (`:runGameTest`)** | **PASS — 18/18 required tests** *(+1 test mới)* | `All 18 required tests passed :)` (`4.300 s`) |
| **Hiển thị thực tế trong Client Vanilla 1.21.11** | **NOT TESTED** | Cần mở game QA gõ `/tntdgive ruyi_jingu_bang` và cast chiêu cuối Ngộ Không |
