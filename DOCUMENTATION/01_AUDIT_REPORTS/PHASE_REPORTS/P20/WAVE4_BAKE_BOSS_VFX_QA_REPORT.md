# WAVE 4 QA REPORT — Boss, VFX, Deterministic HeartPack & Baker Verification (`prompt7-rc4`)

- **Ngày thực hiện:** `2026-12-19`
- **Source tree:** `C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\PROJECTS\ThieuNienTayDu`
- **Backup pre-edit:** `TNTD_WORKSPACE\BACKUPS\WAVE4_HEARTPACK_20261219\` (`HeartHudPack.java`, `fabric.mod.json`, `MANIFEST_PRE_SHA256.txt`)
- **`TNTD_WORLD_BAKE`:** rỗng ở cả 3 scope (`Process=[] User=[] Machine=[]`)
- **`server.properties` dev runner:** Đã khôi phục nguyên trạng.

## 1. Artifact & Bảo toàn Baseline

| Hạng mục | Đường dẫn | Kích thước | SHA-256 | Trạng thái |
|---|---|---:|---|---|
| **Candidate mới nhất (`prompt7-rc4`)** | `TNTD_WORKSPACE\STAGING\ThieuNienTayDu-1.0.0-prompt7-rc4.jar` | `866,674 B` | `E3B4C1AE186F4F45AF9037F882286AA9FD0D3F15A8D7AF25D01B238BD2055D23` | **STAGED & INSTALLED IN QA** |
| **QA Profile JAR** | `TNTD_MapMoi_20261217\minecraft\mods\ThieuNienTayDu-1.0.0.jar` | `866,674 B` | `E3B4C1AE186F4F45AF9037F882286AA9FD0D3F15A8D7AF25D01B238BD2055D23` | Đã nâng từ `rc3` → `rc4` |
| **Primary Baseline JAR (P13)** | `1.21.11(1)\minecraft\mods\ThieuNienTayDu-1.0.0.jar` | `797,597 B` | `38A6EAE4653030F82E4D3EB1B812A65CC1C16776EFAF739251DF60B06256A661` | **KHÔNG BỊ SỬA** |
| **World gốc (`TNTD_RADMIN_WORLD`)** | `1.21.11(1)\minecraft\saves\TNTD_RADMIN_WORLD` | `63` files | `level.dat`: `27D7D5FC...8959` | **KHÔNG BỊ SỬA** |

## 2. Thay đổi trong Lần 4

1. **`HeartHudPack.java` — cố định timestamp ZIP (`entry.setTime(0L)`):**
   - Khắc phục lỗi `sha1` đổi mỗi lần restart server (phát hiện từ Lần 3), giúp khách Vanilla không phải tải lại Resource Pack thừa.
2. **`Wave4VerificationGameTests.java` (đăng ký trong `fabric.mod.json`) — 3 GameTest thật trên MC 1.21.11:**
   - `bossManagerHonorsTypeScaleTagAndDistanceScope`: kiểm chứng spawn `"skeleton"` tạo đúng `SkeletonEntity`, `EntityAttributes.SCALE = 2.0`, có tag `"WorldBoss"`, người chơi gần (`<128b`) nhận BossBar, người chơi xa (`>128b`) **không** nhận BossBar.
   - `wukongUltimateVfxCastAndImpactStayWithinBudget`: kích hoạt cả `cast()` + `impact()` trên `ServerWorld` thật, xác nhận display delta `<= 29` và tổng active `<= 512`.
   - `bakerProducesW09LadderLinhSonPillarsAndYeuVucMagma`: chạy bake thật trong `ServerWorld` kiểm chứng:
     - `kiep_nan` (`83,093 edits`): tồn tại trục thang `LADDER` nối `Y=24..40` và sàn `W09-T01` đúng tọa độ `KiepNanEngine.chamberPos()`.
     - `interior_linh_son` (`2,137 edits`): có cột đỡ `MOSSY_STONE_BRICKS >= 16` dưới hiên.
     - `interior_yeu_vuc` (`3,575 edits`): ngai dùng `MAGMA_BLOCK >= 2`, **`LAVA == 0`**.
3. **`Wave4HeartPackDeterministicTest.java`:**
   - Unit test thuần cách nhau `1.1s` xác nhận `HeartHudPack.buildZip()` trả cùng `sha1` 40 ký tự hex.

## 3. Kết quả kiểm thử

| Mức kiểm thử | Kết quả | Bằng chứng |
|---|---|---|
| **Gradle Build (`prompt7-rc4`)** | **PASS** (`50s`) | `BUILD SUCCESSFUL in 50s` (`task-635.log`) |
| **JUnit (`:test`)** | **PASS — 33 suites \| 155/155 tests \| 0 fail \| 0 error \| 0 skip** | `Wave4HeartPackDeterministicTest`: `1/1 PASS` (`1.116s`) |
| **Fabric GameTests (`:runGameTest`)** | **PASS — 17/17 required tests** *(+3 test mới)* | `All 17 required tests passed :)` (`10.89 s`) |
| **`HeartHudPackService` SHA-1 bất biến qua 2 lần boot** | **PASS** | `BOOT41` (`18:19:57`) & `BOOT42` (`18:21:53`) đều ra **`sha1=ec1e21d9f82266c8f8fe91747303d82405ef4c43`** |
| **Client Rendering / Visual / Radmin 2 máy** | **NOT TESTED** | Môi trường headless không render cửa sổ game |

*(Ghi chú: lần chạy kiểm chứng Boot #42 bị dừng chờ do timeout stdin sau khi đã ghi dòng `Heart pack server started` — đã hủy task và dọn tiến trình `java.exe` liên quan, khôi phục sạch `server.properties`.)*
