# WAVE 10 — FINAL RELEASE CANDIDATE REPORT (`prompt7-rc7` / `TNTD v1.0.0-RC7`)

- **Ngày chốt:** `2026-12-19`
- **Source tree (duy nhất được sửa):** `C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\PROJECTS\ThieuNienTayDu`
- **Git:** `release/v1.0.0-stabilization` @ `3fcd00d` (`dirty=111`, **chưa commit/push** — chờ Owner duyệt)
- **Trạng thái kiểm tra cuối:** **ALL AUTOMATED CHECKS GREEN — SẴN SÀNG CHO BẠN MỞ `TNTD Map Moi` KIỂM TRA TRỰC TIẾP**

---

## 1. Bảng toàn bộ bằng chứng kiểm chứng (`prompt7-rc7`)

| Hạng mục | Kết quả | Bằng chứng chính xác |
|---|---|---|
| **Gradle Build (`prompt7-rc7`)** | **PASS** | `BUILD SUCCESSFUL in 36s` (`task-778.log`) |
| **JUnit (`:test`)** | **PASS — 35 suites \| 158/158 tests \| 0 fail \| 0 error \| 0 skip** | XML `build\test-results\test\TEST-*.xml` |
| **Fabric GameTests (`:runGameTest`)** | **PASS — 18/18 required tests** | `All 18 required tests passed :)` (`4.358 s`) |
| **Headless Server Boot #100 (`runServer`)** | **PASS** | `Done (0.576s)!`, `0 ERROR/FATAL/Exception`, `All dimensions are saved`, `exitCode=0` |
| **NPC Reconciliation (`world_w3_qa`)** | **PASS** | `RC7_NPC_CHECK: count=14 \| emptyDialog=0`, 0 duplicate sau restart |
| **TCP HTTP Pack Download (`v2`)** | **PASS** | `HTTP 200`, `Content-Type: application/zip`, `23,592 B`, `sha1Match=true` (`90622ccbecc0773ff315cb2c6e6e4d9b7743bdf3`) |
| **QA P0 Mod Quarantine (`TNTD_MapMoi_20261217`)** | **PASS** | `80 → 77` mods (đã chuyển `loader-0.19.2 (1).jar`, `Meteor-Client`, `panda-anti-exploit` vào `BACKUPS\QUARANTINED_MODS_20261219-185947\`) |
| **`TNTD_WORLD_BAKE` env check** | **PASS** | Rỗng ở cả 3 scope (`Process=[] User=[] Machine=[]`) |
| **Tiến trình Java thừa (`runServer`)** | **PASS** | `LEFTOVER_TNTD_JAVA=0` |
| **Client Visual / UI / Font / 2 máy Radmin thật** | **NOT TESTED** | Chờ bạn mở trực tiếp `TNTD Map Moi` xem bằng mắt thật & test cùng bạn bè qua Radmin |

---

## 2. Bảo toàn Baseline tuyệt đối

| Baseline | Đường dẫn | Trạng thái / SHA-256 |
|---|---|---|
| **Primary JAR (P13)** | `1.21.11(1)\minecraft\mods\ThieuNienTayDu-1.0.0.jar` (`80` mods) | **KHÔNG BỊ SỬA** — `38A6EAE4653030F82E4D3EB1B812A65CC1C16776EFAF739251DF60B06256A661` |
| **World gốc (`TNTD_RADMIN_WORLD`)** | `1.21.11(1)\minecraft\saves\TNTD_RADMIN_WORLD` | **KHÔNG BỊ SỬA** — `level.dat`: `27D7D5FC88A32B4A95812BC858F7BAA84DC485D34B45523844E584B17C5F8959` |
| **QA JAR (`prompt7-rc7`)** | `TNTD_MapMoi_20261217\minecraft\mods\ThieuNienTayDu-1.0.0.jar` (`77` mods) | **INSTALLED** — `A14BF1BC78CB5672A0621A312C83F126A8C44F31CDF7C2441B7D860BAFC2307F` |
| **QA Pack v2** | `TNTD_MapMoi_20261217\minecraft\resourcepacks\TNTD_RPG_PACK_1.21.11_v2.zip` | **INSTALLED** — `23,592 B` / SHA-1 `90622ccbecc0773ff315cb2c6e6e4d9b7743bdf3` |
| **QA World Staging** | `TNTD_MapMoi_20261217\minecraft\saves\TNTD_WORLD_V2_STAGING` | Clone sạch sẵn sàng mở xem & sửa map |

---

## 3. Thống kê 200 tiêu chí (`TC-001` → `TC-200`) sau Lần 10

| Trạng thái | Số lượng | Tỷ lệ |
|---|---:|---:|
| **`DONE`** | **85** | 42.5% |
| **`PARTIAL`** | **25** | 12.5% |
| **`NOT TESTED`** | **31** | 15.5% |
| **`NOT STARTED`** | **51** | 25.5% |
| **`OWNER ACTION`** | **8** | 4.0% |
| **Tổng cộng** | **200** | **100%** |

---

## 4. Checklist 3 phút khi bạn vô game `TNTD Map Moi` xem trực tiếp

1. Mở Prism Launcher → **Launch `TNTD Map Moi`** *(không mở `1.21.11(1)`)* → vào Singleplayer → **`TNTD_WORLD_V2_STAGING`**.
2. Kiểm tra **Spawn Hub**: font tiếng Việt rõ, không bị spam BossBar hay banner Drop Chest.
3. Gõ **`/tntdgive `** rồi bấm `Tab` để thử đủ **7 item custom** (`ruyi_jingu_bang`, `celestial_token`, `bagua_halo`, `bodhi_bead`, `dragon_pearl`, `hell_decree`, `demon_seal`).
4. Gõ **`/kho`** và **`/ec`** xem kho cá nhân không đụng `LuckPerms` `/lp`.
5. Chuột phải NPC Hub/Võ Đài/Thương Hội kiểm tra dialog tiếng Việt & icon nổi tỷ lệ `0.45`.
6. Chọn tướng **Tôn Ngộ Không** cast chiêu cuối để xem **vòng Trận Pháp Bát Quái** bung ra dưới chân + 29 voxel vàng-đỏ.
7. Đi qua **5 cổng realm** (Thiên Đình, Linh Sơn, Long Cung, Địa Phủ, Yêu Vực) nghe/xem hiệu ứng cổng & ambient riêng.
8. Khi muốn sửa map đẹp: làm theo `docs\WORLDEDIT_HUB_AND_REALM_PLAYBOOK_V2.md` ngay trên `TNTD_WORLD_V2_STAGING`.

---

## 5. 4 việc còn chờ Owner quyết định / thao tác (mình không tự chạm)
1. **Bật lại Windows Firewall** (`Domain`, `Private`, `Public` đang `False/OFF`).
2. **Dọn mod Primary `1.21.11(1)`** (dùng `scripts\quarantine_risky_mods.ps1` sau khi bạn duyệt).
3. **Thi công nâng cấp Map** trên `TNTD_WORLD_V2_STAGING` theo `WORLDEDIT_HUB_AND_REALM_PLAYBOOK_V2.md` & 6 brief V2.
4. **Test 2 máy thật qua Radmin VPN + duyệt Promote sang Primary + Git commit/tag `v1.0.0`**.
