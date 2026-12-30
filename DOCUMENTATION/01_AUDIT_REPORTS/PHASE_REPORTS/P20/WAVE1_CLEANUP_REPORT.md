# WAVE 1 CLEANUP REPORT — Thiếu Niên Tây Du (`prompt7-rc2`)

- **Ngày thực hiện:** `2026-12-19`
- **Source tree:** `C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\PROJECTS\ThieuNienTayDu`
- **Backup pre-edit:** `C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\BACKUPS\WAVE1_CLEANUP_20261219\` (`ChestEventManager.java`, SHA-256 `70E597F4A9FB6F95BB00D7EF14B8783C7A2DF63A3DA0F21ABDF368AC736E9196`)
- **`TNTD_WORLD_BAKE`:** rỗng ở cả 3 scope (`Process=[] User=[] Machine=[]`)

## 1. Artifact & Bảo toàn Baseline

| Hạng mục | Đường dẫn | Kích thước | SHA-256 | Trạng thái |
|---|---|---:|---|---|
| **Candidate (`prompt7-rc2`)** | `TNTD_WORKSPACE\STAGING\ThieuNienTayDu-1.0.0-prompt7-rc2.jar` | `860,938 B` | `DEA266CD9BD7EF85C8C2E3B8929C5F6E48A369F3BD9F2FA7812A6E223A6C88F8` | **STAGED** |
| **Previous (`prompt7-rc1`)** | `TNTD_WORKSPACE\STAGING\ThieuNienTayDu-1.0.0-prompt7-rc1.jar` | `860,304 B` | `AC059E88D2B27C25FE5071C8A50C5974F18E767704D0B7AE618717849F10966D` | Giữ nguyên |
| **Primary Baseline (P13)** | `1.21.11(1)\minecraft\mods\ThieuNienTayDu-1.0.0.jar` | `797,597 B` | `38A6EAE4653030F82E4D3EB1B812A65CC1C16776EFAF739251DF60B06256A661` | **KHÔNG BỊ SỬA** |

## 2. Thay đổi đã hoàn thành trong Lần 1 (`TC-019`, `TC-039`, `TC-040`)

1. **`ChestEventManager.java` (`TC-039`):**
   - Thêm `HUB_QUIET_RADIUS_SQ = 96.0 * 96.0`, hàm thuần `shouldReceiveEventBroadcast(hasChosenRace, distSqFromHub)` và `broadcastToEligible(server, message)`.
   - Chuyển cả 4 điểm `server.getPlayerManager().broadcast(...)` (cảnh báo 30s cuối, banner 6 dòng bắt đầu sự kiện, thông báo nhặt rương, thông báo kết thúc) sang lọc người chơi: tân thủ đứng trong bán kính 96 block quanh Hub chưa chọn tộc (`RaceManager.of(p) == null`) sẽ **không** bị spam banner Drop Chest.
2. **Xác minh đồng bộ bảng bậc (`TC-040`):**
   - `ModCommandsUtils.getRankName(int level)` đã ủy quyền trực tiếp sang `SkillEngine.RANK_NAMES` (single source of truth).
   - Không còn tồn tại hàm `ModCommands.getRankDamageBonus` rời — `SkillEngine.DMG_BONUS` đã là nguồn duy nhất.
   - 9 cảnh báo deprecation `createMockCreativeServerPlayerInWorld()` trong `src/main/java/A_TNTD/rpg/gametest/*.java` giữ nguyên (không ảnh hưởng runtime).
3. **`TNTD_WORKSPACE\SCRIPTS\rollback_to_p13.ps1` (`TC-019`):**
   - Script rollback về baseline P13 an toàn (**mặc định DRY-RUN**, phải truyền `-Apply` mới ghi đè, tự verify SHA-256 baseline `38A6EAE4...A661` trước khi copy và tự backup JAR cũ).
   - Đã chạy kiểm chứng dry-run **PASS** với đường dẫn đúng `TNTD_MapMoi_20261217\minecraft\mods`.
4. **`Wave1CleanupContractTest.java`:**
   - Thêm 2 unit test hợp đồng kiểm tra bộ lọc `shouldReceiveEventBroadcast` và đồng bộ `ModCommandsUtils.getRankName` ↔ `SkillEngine.RANK_NAMES`.

## 3. Kết quả kiểm thử

| Mức kiểm thử | Kết quả | Bằng chứng |
|---|---|---|
| **Gradle Clean Build (`compileJava`, `jar`, `remapJar`, `build`)** | **PASS** (`36s`) | `BUILD SUCCESSFUL in 36s` (`task-473.log`) |
| **JUnit (`:test`)** | **PASS — 32 suites \| 154/154 tests \| 0 fail \| 0 error \| 0 skip** | `Wave1CleanupContractTest`: `2/2 PASS` (`0.003s`) |
| **Fabric GameTests (`:runGameTest`)** | **PASS — 14/14 required tests** | `All 14 required tests passed :)` (`3.468 s`) |
| **Rollback script dry-run** | **PASS** | Đúng `TNTD_MapMoi_20261217\minecraft\mods`, hash P13 khớp |
| **Runtime / Visual / Radmin 2 máy** | **NOT TESTED** | Chuyển sang Lần 2–4 & Lần 9 |
