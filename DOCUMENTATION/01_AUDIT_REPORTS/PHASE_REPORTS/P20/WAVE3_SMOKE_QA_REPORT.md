# WAVE 3 AUTOMATED RUNTIME QA REPORT — Thiếu Niên Tây Du (`prompt7-rc3`)

- **Ngày thực hiện:** `2026-12-19`
- **Phương pháp:** Chạy tự động **headless Minecraft 1.21.11 + Fabric 0.19.5** (`gradlew runServer`) **2 lần khởi động liên tiếp (Boot #1 → Save → Stop → Boot #2 → Save → Stop)** trên bản sao tạm `run\world_w3_qa` (`127.0.0.1:25618`, loopback-only).
- **Backup pre-fix:** `TNTD_WORKSPACE\BACKUPS\WAVE3_NPC_FIX_20261219\NpcManager.java` (SHA-256 `95364D4F1E9B9C814B51865A38212777308BE0C3C0505C6710AF3B1810024437`)
- **`server.properties` dev runner:** Đã khôi phục nguyên trạng từ `.w3bak` sau test.

## 1. Artifact & Bảo toàn Baseline

| Hạng mục | Đường dẫn | Kích thước | SHA-256 | Trạng thái |
|---|---|---:|---|---|
| **Candidate mới nhất (`prompt7-rc3`)** | `TNTD_WORKSPACE\STAGING\ThieuNienTayDu-1.0.0-prompt7-rc3.jar` | `861,299 B` | `E4C6D73959BE555FF869C7787BDE59FEA47BD593B72C339277A0E2D76BC73E84` | **STAGED & INSTALLED IN QA** |
| **QA Profile JAR** | `TNTD_MapMoi_20261217\minecraft\mods\ThieuNienTayDu-1.0.0.jar` | `861,299 B` | `E4C6D73959BE555FF869C7787BDE59FEA47BD593B72C339277A0E2D76BC73E84` | Đã nâng từ `rc2` → `rc3` |
| **Primary Baseline JAR (P13)** | `1.21.11(1)\minecraft\mods\ThieuNienTayDu-1.0.0.jar` | `797,597 B` | `38A6EAE4653030F82E4D3EB1B812A65CC1C16776EFAF739251DF60B06256A661` | **KHÔNG BỊ SỬA** |
| **World gốc (`TNTD_RADMIN_WORLD`)** | `1.21.11(1)\minecraft\saves\TNTD_RADMIN_WORLD` | `63` files | `level.dat`: `27D7D5FC...8959` | **KHÔNG BỊ SỬA** |

## 2. Lỗi thật phát hiện & ĐÃ SỬA ngay trong Lần 3 (`prompt7-rc2` → `prompt7-rc3`)

Chạy Boot #1 + Boot #2 trên `prompt7-rc2` đã bắt sống **3 lỗi NPC runtime thực tế** trong `NpcManager.java`:
1. **`spawnExpansionNpcs()` nhân đôi `Võ Sư Luyện Chiến` (`NPC_COUNT` nhảy 14 → 15):** vì `reconcileP13()` chỉ quét live entity trong chunk đã load; khi khởi động 0 người chơi, legacy NPC có `stableKey=""` chưa được backfill nên `spawnExpansionNpcs()` đẻ thêm bản sao.
   - **Đã sửa:** `reconcileP13()` backfill expansion `stableKey` trực tiếp từ `NPCConfigManager.npcConfigs` (không phụ thuộc chunk đã load) + `spawnExpansionNpcs()` thêm guard `hasConfigNamed(meta[1])`.
2. **`ensureAllSpawned()` respawn vào chunk chưa load:** có thể sinh thêm entity trùng nếu server khởi động khi chunk chứa NPC chưa tải lên RAM.
   - **Đã sửa:** kiểm tra `target.isChunkLoaded(chunkX, chunkZ)` trước khi gọi `respawn()`.
3. **`respawn()` không xóa UUID cũ & không gọi `save()`:** làm tích lũy UUID rác trong RAM.
   - **Đã sửa:** truyền `oldId`, migrate xóa `oldId` khỏi `npcConfigs`, `npcHomePositions`, `NPC_WORLD` và gọi `NPCConfigManager.save()`.

*(Ghi nhận thêm 1 bug nhỏ chưa sửa — lưu lại làm ở đợt polish: `HeartHudPackService` đổi `sha1` zip mỗi lần restart server do timestamp entry trong zip khác nhau → nên cố định timestamp để khách không tải lại pack thừa.)*

## 3. Bằng chứng xác minh Trước vs Sau (`run\world_w3_qa\tntd_data\tntd_npcconfig.json`)

| Chỉ số | Trước Lần 3 (baseline) | Chạy thử `rc2` | Sau fix `rc3` (Boot #1 + #2) |
|---|---:|---:|---:|
| **Tổng NPC (`NPC_COUNT`)** | `14` | `15` *(bị trùng 1!)* | **`14` (0 trùng!)** |
| **NPC rỗng dialog (`EMPTY_DIALOG`)** | `10` | `1` *(còn bản cũ)* | **`0` (14/14 đủ dialog tiếng Việt!)** |
| **NPC thiếu `stableKey` (`EMPTY_STABLEKEY`)** | `5` | `5` | **`4` (`Võ Sư Luyện Chiến` → `arena_combat_master`!)** |
| **Phantom respawn ở Boot #2** | — | `1` | **`0`** |
| **Boot #1 / Boot #2 time** | — | `0.573s` / `0.299s` | **`0.308s` / `0.325s`** |
| **`ERROR` / `FATAL` / `Exception`** | — | `0` | **`0`** |

## 4. Kết quả kiểm thử (phân mức minh bạch)

| Mức kiểm thử | Kết quả | Bằng chứng |
|---|---|---|
| **Gradle Clean Build (`prompt7-rc3`)** | **PASS** (`29s`) | `BUILD SUCCESSFUL in 29s` (`task-580.log`) |
| **JUnit (`:test`)** | **PASS — 32 suites \| 154/154 tests \| 0 fail \| 0 error \| 0 skip** | XML `build\test-results\test\TEST-*.xml` |
| **Fabric GameTests (`:runGameTest`)** | **PASS — 14/14 required tests** | `All 14 required tests passed :)` (`3.386 s`) |
| **Headless Server Runtime (Boot #1 + #2 trên `world_w3_qa`)** | **PASS** | `run\logs\latest.log`: 0 lỗi, `Saved the game`, `All dimensions are saved`, Hub/5 realm anchors loaded, `HeartHudPackService` started |
| **Client Visual Rendering / Font Tiếng Việt / Chuột phải NPC / `/kho` GUI** | **NOT TESTED** | Môi trường headless không render client GUI; cần mở client Prism QA khi nghiệm thu cuối |
| **Multiplayer 2 máy thật qua Radmin VPN** | **NOT TESTED** | Chuyển sang **Lần 9** |

*(Ghi chú kỹ thuật nhỏ: lệnh `list` gửi từ PowerShell stdin có ký tự UTF-8 BOM nên console báo `Unknown command: ﻿list` — lỗi của script test, không phải của mod.)*
