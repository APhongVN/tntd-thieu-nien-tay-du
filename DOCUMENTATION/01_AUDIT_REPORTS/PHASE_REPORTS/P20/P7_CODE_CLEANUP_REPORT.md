# P7 CODE CLEANUP REPORT — Thiếu Niên Tây Du (`prompt7-rc1`)

- **Ngày thực hiện:** `2026-12-19`
- **Source tree (duy nhất được sửa):** `C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\PROJECTS\ThieuNienTayDu`
- **Git branch / HEAD:** `release/v1.0.0-stabilization` @ `3fcd00d` (`dirty_lines=109`, không commit/reset/push)
- **Backup pre-edit:** `C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\BACKUPS\PROMPT7_CLEANUP_20261219-171231\` (có `MANIFEST_PRE_SHA256.txt`)
  - *Ghi chú minh bạch:* 9 file gốc nằm trong thư mục backup (`BossManager.java`, `DisplayEngine.java`, `KiepNanEngine.java`, `ModCommands.java`, `ModEvents.java`, `NPCConfigManager.java`, `NpcManager.java`, `RealmInteriorBaker.java`, `SkillEngine.java`). `ModEvents.java` không cần sửa (đã xử lý `puzzle` trong `KiepNanEngine.tickZone()`). `BossHealth.java` sửa đúng 1 chữ ký tham số (`ZombieEntity` → `MobEntity`, tương thích ngược) nên không có bản sao riêng trong thư mục backup này.
- **Biến môi trường `TNTD_WORLD_BAKE`:** rỗng ở cả 3 scope (`Process=[] User=[] Machine=[]`) trước khi chạy `gradlew clean build`.

## 1. Artifact & Bảo toàn Baseline

| Hạng mục | Đường dẫn | Kích thước | SHA-256 | Trạng thái |
|---|---|---:|---|---|
| **Candidate P7 (`prompt7-rc1`)** | `TNTD_WORKSPACE\STAGING\ThieuNienTayDu-1.0.0-prompt7-rc1.jar` | `860,304 B` | `AC059E88D2B27C25FE5071C8A50C5974F18E767704D0B7AE618717849F10966D` | **STAGED (chưa chép vào Primary)** |
| **Primary Baseline (P13)** | `1.21.11(1)\minecraft\mods\ThieuNienTayDu-1.0.0.jar` | `797,597 B` | `38A6EAE4653030F82E4D3EB1B812A65CC1C16776EFAF739251DF60B06256A661` | **KHÔNG BỊ SỬA (VERIFIED)** |
| **Previous P6 (`prompt6-rc1`)** | `TNTD_WORKSPACE\STAGING\ThieuNienTayDu-1.0.0-prompt6-rc1.jar` | `855,013 B` | `6D27B427AB280A2106255656807050F37EE5B1B3D5C72FB2D8F40498F9D15D60` | **Giữ nguyên** |

## 2. Các thay đổi mã nguồn trong wave P7

| File | Thay đổi chính | Mục tiêu / Lỗi đã sửa |
|---|---|---|
| `src/main/java/A_TNTD/rpg/world/RealmInteriorBaker.java` | Nới cửa `room()` lên rộng 3 block; thêm 4 cột đỡ `MOSSY_STONE_BRICKS` dưới hiên Linh Sơn; thay 2 ô `LAVA` hở ở ngai Yêu Vực bằng `MAGMA_BLOCK` trên `NETHER_BRICKS`; hợp nhất cả 9 wing 81 Kiếp Nạn (`W09` ở `Y=24` kèm thang) theo `KiepNanEngine.chamberPos()`; bọc `Files.newBufferedReader(manifest)` trong `try-with-resources`. | Hết kẹt cửa/hiên bay/lava hở/lệch tọa độ W09 và rò file descriptor (đã thực hiện trước bước build). |
| `src/main/java/A_TNTD/rpg/world/KiepNanEngine.java` | Single-source `WING_DIRS`, `wingDir()`, `wingY()`, `chamberPos()` (9 wing × 9 phòng, `W09` tại `Y=24`); `locate()` quét đủ 9 wing; sửa lời gọi `onGoalTouched(player, BlockPos)` đúng kiểu cho `exploration`/`maze`/`parkour`; kiểm tra vật phẩm `puzzleGoalItem` trong `tickZone()` gọi `onCrafted(player, goal)`. | Đồng bộ tọa độ Baker ↔ Engine, nối lại `onCrafted` (trước đây 0 caller) mà không thêm tick hook thừa vào `ModEvents.java`. |
| `src/main/java/A_TNTD/rpg/systems/BossHealth.java` | Mở rộng `apply(ZombieEntity, ...)` thành `apply(MobEntity, ...)` (tương thích ngược). | Cho phép `BossManager` spawn đúng loại boss mob ngoài `ZombieEntity`. |
| `src/main/java/A_TNTD/rpg/systems/BossManager.java` | Map `config.bossType` sang 13 `EntityType` hostile vanilla an toàn; áp dụng `EntityAttributes.SCALE` (giới hạn `[0.5, 4.0]`); gắn command tag `"WorldBoss"` ở cả `spawnBoss()` lẫn `doRevive()`; giới hạn auto-spawn cách Hub ≥ 140 block; giới hạn BossBar trong bán kính 128 block (đồng bộ động trong `updateActiveBosses()` và `syncBossBarFor()`); thưởng `onBossDefeated()` chỉ cho người chơi trong bán kính 96 block. | Sửa lỗi boss luôn là Zombie, `scale` vô tác dụng, hỏng quest `kill_boss` (`ModEvents.java:992`), BossBar spam và phát thưởng cho newbie đứng ở Hub. |
| `src/main/java/A_TNTD/rpg/config/NPCConfigManager.java` | Lưu và khôi phục tùy chọn `homeX`, `homeY`, `homeZ` trong `tntd_npcconfig.json` (tương thích ngược JSON cũ). | `ensureAllSpawned()` giữ được vị trí NPC sau restart server. |
| `src/main/java/A_TNTD/rpg/systems/NpcManager.java` | Thêm `resolveProfession(type, configured)` để tôn trọng `cfg.profession`; thêm `defaultDialogForKey(stableKey)` với 2 dòng lore tiếng Việt cho đủ 10 NPC đang rỗng dialog (không ghi đè dialog tùy chỉnh); hợp nhất khóa `INTERIOR_NPC_SPECS` với `P13_TEMPLATES` (`tntd:v1:...`, vẫn check khóa ngắn cũ chống trùng); bổ sung backfill `stableKey` cho expansion NPC (như `Võ Sư Luyện Chiến`) khi khớp tên duy nhất và backfill dialog mặc định trong `reconcileP13()`. | Sửa lỗi ép nghề cứng, 10/14 NPC câm dialog, lệch key nội thất và nguy cơ trùng NPC khi `stableKey` trống. |
| `src/main/java/A_TNTD/rpg/skills/SkillEngine.java` | Sửa `RANK_NAMES` bỏ trùng `"Thổ"` (`idx 0: "§7Phàm"`, `idx 3: "§dĐịa"`); sửa `DMG_BONUS` tăng chặt `{0, 0.50, 1.00, 1.50, 2.00, 2.50, 3.00, 3.60, 4.20}`. | Hết trùng tên bậc và hết tụt sát thương ở bậc 5 (`idx 4`). |
| `src/main/java/A_TNTD/rpg/utils/DisplayEngine.java` | Hạ scale icon nổi `spawnTradeDisplay` từ `0.8` → `0.45` (cả khi spawn lẫn khi animate). | Icon trên đầu thương nhân cân đối hơn với Villager NPC. |
| `src/main/java/A_TNTD/rpg/commands/ModCommands.java` | Thêm alias `/kho` gọi `RpgGuis.openPersonalChest(p)` song song `/lp`. | Tránh đụng lệnh `/lp` của `LuckPerms-Fabric-5.5.21.jar` trong Primary. |
| `src/test/java/A_TNTD/rpg/systems/Prompt7CleanupContractTest.java` | Thêm 3 unit test hợp đồng: 81 tọa độ chamber không trùng (`W09` tại `Y=24`), `RANK_NAMES` duy nhất & `DMG_BONUS` tăng chặt, `resolveProfession` + dialog tiếng Việt cho đủ 10 NPC key. | Khóa chống regression cho wave P7. |

## 3. Kết quả kiểm thử (phân mức xác minh minh bạch)

| Mức kiểm thử | Kết quả | Bằng chứng |
|---|---|---|
| **Gradle Clean Build (`compileJava`, `jar`, `remapJar`, `build`)** | **PASS** (`34s`) | `BUILD SUCCESSFUL in 34s` (`task-422.log`); có 9 cảnh báo deprecation sẵn có (`createMockCreativeServerPlayerInWorld()` trong `src/main/java/A_TNTD/rpg/gametest/*.java`), không có lỗi compile. |
| **JUnit (`:test`)** | **PASS — 31 suites \| 152/152 tests \| 0 failures \| 0 errors \| 0 skipped** | XML trong `build\test-results\test\TEST-*.xml` (`Prompt7CleanupContractTest`: `3/3 PASS` trong `0.02s`). |
| **Fabric GameTests (`:runGameTest`)** | **PASS — 14/14 required tests** | `All 14 required tests passed :)` trong `3.869 s` (`[17:16:30]`). |
| **Client Runtime (UI/HUD/Boss/NPC trực tiếp)** | **NOT TESTED** | Chưa cài `prompt7-rc1.jar` vào QA profile / Primary và chưa mở game kiểm tra thủ công. |
| **Visual QA (ảnh chụp map / VFX thực tế)** | **NOT TESTED** | Chưa build map mới trên `TNTD_WORLD_V2_STAGING` và chưa chụp ảnh runtime `prompt7-rc1`. |
| **Multiplayer Vanilla 1.21.11 qua Radmin VPN (2 máy)** | **NOT TESTED** | Chưa chạy bài test host + guest Vanilla không mod. |

## 4. Các việc ngoài phạm vi code (Owner / Giai đoạn tiếp theo cần xử lý)

1. **Xây/nâng cấp Map (trên bản sao `TNTD_WORLD_V2_STAGING`, không đụng `TNTD_RADMIN_WORLD`):**
   - Lấp lỗ 3×2 quảng trường Hub, dọn nước tràn + kệ sách chắn `Tử Vi`, mở rộng hầm Arena, chỉnh cổng Linh Sơn khỏi vách đất thô, triển khai theo bộ hồ sơ V2 (`TNTD_MASTER_RESEARCH_AND_ROADMAP_2026_V2/`).
2. **Dọn dẹp modpack Primary (cần xác nhận Owner trước khi chạm):**
   - Kiểm tra/gỡ `Meteor-Client`, `loader-0.19.2 (1).jar` (3,533 B giả `fabricloader`), `panda-anti-exploit` (crash A4), `tt20`, `tl_skin_cape`, trùng lặp `trade` + `noobtrade` và `PhongAntiLog`.
3. **Bảo mật mạng:**
   - Cả 3 profile Windows Firewall đang **OFF** (không tự thay đổi; khuyến nghị Owner bật lại và chỉ mở rule LAN/Radmin cần thiết).
4. **Kiểm thử QA runtime tiếp theo:**
   - Chép `prompt7-rc1.jar` vào profile QA `TNTD_MapMoi_20261217` (sao lưu P4 cũ trước), chạy nghiệm thu client runtime, BossBar/WorldBoss quest, NPC dialog/home pos sau restart, `81 Kiếp Nạn` W09, và test 2 máy Vanilla 1.21.11 qua Radmin VPN (kèm `HeartHudPackService`).
5. **Tối ưu phụ chưa làm trong P7:**
   - `ChestEventManager` vẫn có thông báo drop chest toàn server (chưa lọc tân thủ ở Hub); `ModCommandsUtils.getRankName` / `ModCommands.getRankDamageBonus` nên kiểm tra đồng bộ khi chạy QA gameplay thật.
   - 9 cảnh báo deprecation `createMockCreativeServerPlayerInWorld()` trong bộ `gametest` (giữ nguyên để tránh sửa thừa ngoài phạm vi P7).
