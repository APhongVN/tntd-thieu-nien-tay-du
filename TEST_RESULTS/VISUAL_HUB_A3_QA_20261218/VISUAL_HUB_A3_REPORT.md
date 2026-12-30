# VISUAL_HUB_A3_REPORT — Cổng Tam Giới: runtime-verified hub candidate

> Ngày 18/12/2026 (giờ Bangkok). Chỉ làm việc trên bản sao QA. World gốc, JAR P13 baseline,
> instance thật, candidate A1/A2, checkpoint cũ: KHÔNG bị chạm (hash xác minh ở §9).

## 1. Kiểm tra đầu vào (hash thực tế, trước khi làm gì)

| Đầu vào | Đường dẫn | SHA-256 | Kết luận |
|---|---|---|---|
| Candidate A2 | `STAGING\ThieuNienTayDu-1.0.0-visual-hub-a2-rc1.jar` | `3B6FDB95…7C006` | MATCH (đúng dự kiến) |
| Baseline P13 | `mods\ThieuNienTayDu-1.0.0.jar` | `38A6EAE4…A661` | MATCH (đúng dự kiến) |
| Build A2 | `PROJECTS\…\build\libs\ThieuNienTayDu-1.0.0.jar` | `3B6FDB95…7C006` | == candidate A2 |
| Profile QA dùng JAR | `TNTD_VISUAL_A2_QA_20261217\…\mods\ThieuNienTayDu-1.0.0.jar` | `3B6FDB95…7C006` | == candidate A2 |
| World gốc | `saves\TNTD_RADMIN_WORLD` (63 file, 30,884,245 B) | manifest `original_world_hash_BEFORE.txt` = `908F3AF4…1F4A` | ghi nhận, kiểm lại ở §9 |
| Clone QA | `TNTD_RADMIN_WORLD_A2_QA` | 63/63 file trùng world gốc | chưa từng được bake |

`level.dat`: spawn `[0 129 0]`; `bake_manifest.json` = `recipe: "realms"` (15/12/2026),
`hubAnchor=0,141,0`.

## 2. Phát hiện quan trọng: A2 CHƯA TỪNG được bake ở đâu cả

Manifest trong clone vẫn là `realms`. Layer hub đã lưu là `buildHub` **cũ (trước A1)**:
mái tháp deepslate-tiles, lưới vàng hình chữ thập trên plaza, không có eave/cornice, pad
1 block. Cột `(5,5)` có `polished_andesite` ở y = 63, 76, 89, 102, 115, 128 → **6 lớp hub
cũ xếp chồng**, cách nhau 13 block, vì `ground()` lấy anchor từ đỉnh heightmap
(`anchor = topSolid + 1`, cổng cao 12 → mỗi lần bake cộng thêm 13 block).

Kết luận: câu "idempotent (setBlockState deterministic)" trong báo cáo A1/A2 không đúng
trong thực tế — bake lại một world đã bake sẽ **xếp một hub mới lên trên hub cũ**. Đây là
gốc của việc world clone có 6 bản hub.

## 3. Bằng chứng runtime A2 (bake thật, headless, trên bản sao)

Cơ chế bake lấy từ source (không đoán): `WorldBaker.maybeBake` đọc biến môi trường
`TNTD_WORLD_BAKE` **hoặc** file `world_bake_trigger.txt`; `runServer` của Gradle Loom là
cách chạy. Đã dùng:

    set TNTD_WORLD_BAKE=tam_gioi_slice && gradlew.bat --offline --console=plain runServer

- Log: `PROJECTS\…\a3_a2_verify_bake.log` (bake A2), `a3_verify_bake_A3*.log` (bake A3).
- A2: `cong_tam_gioi:14182`, `hubAnchor=0,141,0`, `spawnAnchor=0,141,0`.
- **Cảnh báo môi trường (mới):** `TNTD_WORLD_BAKE=tam_gioi_slice` đang được đặt ở mức
  **User** trên máy này. Hệ quả: mọi `runServer`/`runGameTest`/`build` đều âm thầm bake rồi
  tự dừng server — lần `build` đầu tiên đã "GameTest xong" chỉ vì trigger làm server stop.
  Đã chạy lại với `set TNTD_WORLD_BAKE=` cho riêng tiến trình con. **Owner cần gỡ biến này**
  (xem §11) trước khi launch/test trên instance thật.
- Trạng thái A2 trong hình ảnh: **candidate A2 thực sự có trong game** — `[RealmInteriorBaker]
  env recipe 'tam_gioi_slice' not applied — no retry` là bình thường (recipe đó thuộc
  WorldBaker), và WorldBaker vẫn chạy sau đó.
- Ghi chú: `runServer` ghi log `[WorldBaker] Recipe 'tam_gioi_slice' starting` rồi tới
  `Bake complete` — chứng cứ A2 được nạp và chạy đúng.

## 4. Khiếm khuyết tìm thấy trong bản bake A2 (đo trên block thật, không suy đoán)

| # | Quan sát | Ảnh hưởng |
|---|---|---|
| D1 | Spawn ghi tại `(0, cy+1, 0)` = `quartz_block` (hàng chân cổng) | Người chơi mới **spawn trong block đặc** — "điểm nhìn đầu tiên" hỏng |
| D2 | Mọi `quartz_stairs` ở cy+12 đều `facing=north` (blockstate vanilla: facing = hướng nửa cao) | Mái phía nam đúng, **mái phía bắc bị lộn ngược** (lòng chảo thay vì dốc) |
| D3 | Mũ tháp dy=13: 25 stair cùng `facing=north`; `sea_lantern` ở `(px, cy+11, cz)` bị **nhốt trong lòng tháp rỗng** | Silhouette phẳng, tháp **không phát sáng** ra plaza |
| D4 | Pad đặt `sea_lantern` **chồng lên** block khoáng vật ở cy+1 | Mất nhận diện 8 chủng tộc (pad chỉ còn màu trắng) |
| D5 | `buildRoad` bắt đầu ở `z = hubZ-2` (trong plaza): xoá màu lối bắc, xoá viền calcite, xoá cairn bắc `(0, cy+1..2, cz-15)`, và lamp post của nó nằm giữa lối đi | Lối Thiên Đình không có dấu màu; vật trang trí chắn lối |
| D6 | Lối chéo (Yêu Vực) ghi tới t=14: đè lên lưới pad từ t=11 và qua trụ góc SE `(14,14)` | Màu lối bị pad nuốt; nền góc SE thành nether brick |
| D7 | 5 khung cổng realm là **tấm đặc 5×6**; ngoài plaza không có nền: mặt bắc dựng trên đường tại cy+1..cy+6 | Đi theo đường bắc tới z=-19 là **đụng tường** → camp Hoa Quả Sơn không tới được bằng chân |
| D8 | Cổng nam `(0,19)` và SE `(19,19)` nổi trên nước với khoảng hở 3 block từ viền plaza | Không thể đứng cạnh core → trigger `RealmPortals` không thể chạy |
| D9 | Ánh sáng block (đọc trực tiếp nibble theo chunk): 10 ô đi được có light **0** (ví dụ `(-3,-2)…(3,-2)`, `(0,-4)`, `(0,-3)`, `(0,-2)`); 354 ô < 8 | Có thể spawn mob thù địch; lối đi tối |
| D10 | Mép cổng có bậc `dy=2` (sill 1 block) trên toàn bộ opening 5 wide | Phải **nhảy** mới qua cổng; lối bắc và đường bắc bị chặn bởi 1 bậc |

## 5. Nguồn đã tra và nguyên tắc rút ra (ảnh hưởng trực tiếp tới quyết định A3)

| Nguồn | Nguyên tắc dùng được | Áp vào A3 |
|---|---|---|
| [Chunkwright — Server spawn ideas](https://chunkwright.com/guides/minecraft-server-spawn-ideas) | Spawn pad phải **quay mặt về thứ quan trọng nhất**; portal/warp phải **thấy được từ pad** không cần quay đầu; biển/NPC/board đặt **bên cạnh** lối đi, không chắn lối; **chiếu sáng mọi block đi được**; tránh cầu thang phải nhảy; portal nên trong 40–50 block | D1 (spawn + pad), D10 (bỏ sill phải nhảy), D9 (đèn gate tower + bollard), D5 (cairn không nằm giữa lối), D7/D8 (đường tới portal) |
| [Minecraft Education Design Guide](https://education.minecraft.net/content/dam/education-edition/software-downloads/Minecraft_Education_Edition_Design_Guide_June_2021.pdf) p13–14 (tải PDF, trích bằng `tools/pdf_extract.py`) | **Landmarks** giúp nhớ/định hướng, tốt nhất khi **feature riêng biệt**; **Waypoints** dẫn dắt từng bước bằng landmark khái niệm + breadcrumb/pathing; "cao độ và vật liệu" là cách người chơi nhận ra chỗ đi được; DO: chỉ dẫn rõ tới đích | D2/D3 (mái + tháp có hướng dốc đúng, 4 mặt), D5 (đèn ngoài tháp), D9 (bollard theo chiều cao), màu lối + bollard hai bên |
| [Minecraft Education — Inclusive & Accessible Spaces](https://education.minecraft.net/lessonsupportfiles/7050088274475383-Building%20Inclusive%20and%20Accessible%20Minecraft%20Spaces.pdf) p4–7 | "High contrast, **không chỉ dựa vào màu** — dùng texture/hình/pattern"; "dùng màu tương phản và **biển dẫn rõ** để hỗ trợ điều hướng"; NPC/sign kể chuyện | Lối được nhận diện bằng **màu + bollard đèn (hình+cao độ)**, không chỉ màu |
| [Minecraft Atlas Guidelines](https://atlas.minecraft.net/guidelines) (trích) | "Hãy để công trình truyền tải ý tưởng, hơn là biển/ sách"; "chiếu sáng nơi người chơi đi để mob không spawn" | Không thêm sign rỗng; kiểm và sửa đèn theo dữ liệu block-light |
| [Prism Launcher CLI](https://prismlauncher.org/wiki/getting-started/command-line-interface/) | Cờ `-l/--launch <instance ID>`, `-a/--profile`, `-s/--server`; instance ID = tên thư mục | Dùng để xác minh cách mở đúng profile QA (không mở instance thật) |
| [Planet Minecraft — Elemental Planar Server Hub](https://www.planetminecraft.com/project/elemental-planar-server-hub-free-download/) / [The Lonely Hub](https://www.planetminecraft.com/project/spawn-hub-schematic-world-download/) | Bị **HTTP 403** khi truy cập — **không dùng, không trích dẫn nội dung**, không tải asset | Ghi nhận không truy cập được; không suy đoán nội dung |

Không tải/copy schematic, texture hay build có bản quyền. PDF chỉ dùng để đọc nguyên tắc.


## 6. Cải tiến A3 đã làm (mỗi mục ↔ một khiếm khuyết có bằng chứng)

Tất cả nằm trong `PROJECTS\ThieuNienTayDu\src\main\java\A_TNTD\rpg\world\WorldBaker.java`
(chỉ `buildHub`, `buildRegionPortals`, `buildRoad`, `setWorldSpawn` + helper mới) và test
`src\test\java\A_TNTD\rpg\world\HubGeometryContractTest.java`. **Không** đổi tọa độ
RealmPortals `(0,±19)`, `(±19,0)`, `(19,19)`; không đổi `seedHubNpcs`,
`buildServiceStands`, `flatten`, `buildStarterCamp`; không thêm entity/particle/tick/packet.

| # | Thay đổi | Lý do (bằng chứng) | Vị trí |
|---|---|---|---|
| A1 | Spawn đặt tại `anchor + (0, +1, +4)` (pad 3×3 calcite + tâm vàng), yaw 180 (nhìn về cổng) | D1 — spawn A2 nằm trong block đặc | `setWorldSpawn` + spawn pad trong `buildHub` |
| A2 | Eave stair xoay đúng: `dz<0 → facing=SOUTH`, `dz>0 → facing=NORTH` (`eaveStairFacing`) | D2 — A2 mọi stair `facing=north`, âm bắc lộn ngược | eave tier trong `buildHub` |
| A3 | Mũ tháp: vành stair 4 hướng quay vào tâm (`towerCapFacing`), lòng trong phẳng `quartz_bricks`; `sea_lantern` ra **4 mặt ngoài** dy=11 | D3 — mũ phẳng + đèn bị nhốt trong tháp | twin towers trong `buildHub` |
| A4 | Pad chủng tộc: `sea_lantern` xuống **góc vành podium** `(px+1, cy+1, pz+1)`; khoáng vật tâm cy lộ ra | D4 — đèn che mất khoáng vật | race pads trong `buildHub` |
| A5 | `buildRoad` bắt đầu ở `hubZ - (HUB_RADIUS + 1)` thay vì `hubZ - 2` | D5 — đường xoá lối bắc/viền/cairn | `buildRoad` |
| A6 | Lối chéo dừng ở `DIAGONAL_LANE_END = 10`; thêm cặp bollard tại `(16,14)` và `(14,16)` | D6 — lối chéo đè lưới pad + trụ góc SE | lanes + bollards trong `buildHub` |
| A7 | 4 bollard `quartz_pillar + lantern` hai bên mỗi lối trục (bắc cao 3, còn lại 2), thay cairn cũ nằm giữa lối | D5/D9 + waypoint | lane mouths trong `buildHub` |
| A8 | Cổng realm thành **opening thật 3×5** (không khí), lintel màu realm, apron nền 5 wide từ viền plaza ra quá cổng; apron ĐN từ `(16,16)` tới `(19,19)+2` | D7, D8 — 5 cổng không tới được / tấm đặc | `buildRegionPortals` + `apron()` |
| A9 | Opening cổng trung tâm bắt đầu từ `dy=1` (bỏ sill 1 block) | D10 — phải nhảy mới qua cổng | gate body trong `buildHub` |
| A10 | Thêm 4 lantern trên 2 mặt cổng tại `(±3, cy+2, dz±1)` | D9 — 10 ô light 0 ngay sau cổng | gate face trong `buildHub` |
| A11 | Hằng số hình học dùng chung (`GATE_HALF_WIDTH`, `SPAWN_PAD_OFFSET`, `LANE_START`, `LANE_MOUTH_LEN`, `DIAGONAL_LANE_END`, `ROAD_START_INSET`, …) để test khẳng định **đúng giá trị builder dùng** | tránh kiểu test "mirror số" như A1/A2 | đầu `WorldBaker` |
| A12 | 7 test contract mới khoá bất biến A3 | test là bằng chứng | `HubGeometryContractTest` (16 test) |

Phát hiện kèm theo (**chưa sửa**, ngoài phạm vi buildHub):
`RealmInteriorBaker.buildArenaAndMarket` hardcode `y = 141` cho đường đông/tây, nên world
có anchor khác 141 sẽ sinh một dải `polished_andesite`/`deepslate_tiles` lơ lửng ở y=141
(đã thấy 212 block ở y=141 trong world clone). Đây là lỗi anchor-drift — xem §11.

## 7. Kiểm chứng runtime A3 (bake thật trên bản sao mới, đọc lại block)

Bake: `TNTD_WORLD_BAKE=tam_gioi_slice` + `runServer` trên `run\world_a3_verify`
(copy mới từ clone QA). Log: `a3_verify_bake_A3_final.log`.

    [WorldBaker] World spawn relocated to BlockPos{x=0, y=142, z=4}
    [WorldBaker] Bake complete: [cong_tam_gioi:14195, road_hub_to_hoa_qua_son:2180,
      hoa_qua_son_camp:3945, spawn_relocation:1, region_portals:5481,
      hub_service_stands:20, hub_npcs:4]

Đọc lại bằng `tools/a3_accept.py` (kết quả đầy đủ ở `a3_accept_verify.txt`):

| Kiểm | Kết quả đo được |
|---|---|
| Spawn | `level.dat` → `pos [0 142 4]`, yaw `-180.0`; ô spawn `(0,cy+1,4)=air`; pad `calcite` + tâm `gold_block` |
| Pad chủng tộc | cy = `iron/gold/redstone/lapis/quartz/amethyst/emerald/diamond`; `cy+1 = air` (lộ ra); góc `sea_lantern` |
| Eave | `z=-2 → facing=south` (9 stair), `z=+2 → facing=north` (9 stair) |
| Mũ tháp | Vành stair 4 hướng `E/S/W/N`; lòng trong `quartz_bricks` |
| Đèn tháp | 4 `sea_lantern` mỗi tháp tại `(px±2, cy+11, cz)` và `(px, cy+11, cz±2)` |
| Lối bắc | Tint `quartz_bricks` còn nguyên `z = -12..-14` (trước A2 bị đường xoá sạch) |
| Lối chéo | Màu lối (nether_bricks) chỉ còn ở `t=8..10`; `t=11` = nền plaza, `t=12..13` = vành podium pad (không còn bị lối ghi đè), `t=14` = trụ góc + đèn |
| Cổng realm | 4 cổng trục: `cy+1..cy+5 = air`, `cy+6 = lintel màu realm`; Yêu Vực: cột dựng trên apron nether-brick |
| Tới được | Đường đông `x=17..20`, nam `z=17..20`, chéo `t=16..21` đều có nền đi được (A2 không có) |
| Ánh sáng | 0 ô light 0 (A2: 10 ô); histogram dịch lên thang cao (`11` = nhiều nhất, 159 ô) |

## 8. Build / test (THẬT) + hash candidate

- `gradlew --offline --console=plain clean build` (có `TNTD_WORLD_BAKE` gỡ trong tiến trình con)
  → **BUILD SUCCESSFUL**.
- **JUnit: 83/83 PASS** (0 fail, 0 error, 0 skip) — gồm 76 test cũ + 7 test A3 mới;
  `HubGeometryContractTest` = 16/16.
- **GameTest: 9/9 PASS** — log `All 9 required tests passed :)` (`a3_gametest.log`).
  Lưu ý: test chạy **sau khi** gỡ biến `TNTD_WORLD_BAKE`; lần chạy trước bị trigger làm
  server dừng sớm nên không tính.
- JAR: `build\libs\ThieuNienTayDu-1.0.0.jar` 800,492 B
  SHA-256 `FD50DEAEA9816A79C499293FB761044E74F95EB9EA0F6A8A1AE172A6473825B0`.
- Candidate mới (không ghi đè A1/A2):
  `STAGING\ThieuNienTayDu-1.0.0-visual-hub-a3-rc1.jar`, SHA-256 **trùng** `FD50DEAE…25B0`.
- JAR: 236 entry, `assets/` = **0**; chỉ `fabric.mod.json`; không registry/payload/screen mới.
- Git: HEAD `3fcd00d`, `status --porcelain` 96 dòng sau thay đổi (trước: 96) — không reset,
  không clean, không commit.

## 9. Bảo toàn dữ liệu (xác nhận lại sau khi xong)

| Đối tượng | Trước | Sau | Kết luận |
|---|---|---|---|
| World gốc `saves\TNTD_RADMIN_WORLD` | manifest `908F3AF4…` | `908F3AF4…`, diff 0 dòng | **KHÔNG đổi** |
| Baseline P13 `mods\ThieuNienTayDu-1.0.0.jar` | `38A6EAE4…A661` | `38A6EAE4…A661` | **KHÔNG đổi** |
| Candidate A1 | `818463B0…E0417` | `818463B0…E0417` | **KHÔNG đổi** |
| Candidate A2 | `3B6FDB95…7C006` | `3B6FDB95…7C006` | **KHÔNG đổi** |
| Profile QA JAR | `3B6FDB95…7C006` | `3B6FDB95…7C006` | không cài A3 vào QA/instance thật |
| Clone QA `TNTD_RADMIN_WORLD_A2_QA` | — | trùng backup `…pre_a3_bake_20261218-020244` (63/63) | **KHÔNG bị bake** (chỉ đọc) |
| Backup mới | — | `BACKUPS\WORLDS\TNTD_RADMIN_WORLD_A2_QA_pre_a3_bake_20261218-020244` | tạo trước khi bake |
| Checkpoint A3 | — | `BACKUPS\TNTD_VISUAL_A3\POST_A3_CP_20261218-113420` (+`MANIFEST_SHA256.txt`) | mới, không ghi đè A1/A2 |
| Checkpoint pre-edit | — | `BACKUPS\TNTD_VISUAL_A3\PRE_EDIT_CP_20261218-031528` | bản A2 trước khi sửa |


## 10. Trạng thái từng hạng mục (tách riêng, không gộp)

| Hạng mục | Trạng thái | Bằng chứng |
|---|---|---|
| **Runtime (bake A2 + A3 trên bản sao)** | **PASS** | `a3_a2_verify_bake.log`, `a3_verify_bake_A3_final.log`, manifest đọc lại được, 0 exception |
| **Geometry contract (JUnit)** | **PASS** | 83/83, `HubGeometryContractTest` 16/16 |
| **GameTest (Fabric)** | **PASS** | `All 9 required tests passed :)` |
| **Visual trong game (client thật, ảnh chụp)** | **NOT TESTED** | Desktop đang có app khác chiếm quyền điều khiển; **không** gửi phím/chuột, **không** mở client. Chỉ có ảnh render offline từ block data (`evidence_a2/`, `evidence_a3/`, 9 góc + 3 mặt cắt) — đó **không** phải ảnh chụp trong game |
| **Vanilla peer** | **NOT TESTED** | Chưa có client vanilla 1.21.11 thật join; BLK-02 vẫn mở |
| **Hiệu năng runtime** | **NOT TESTED** | Chưa đo TPS/FPS; chỉ ghi nhận chi phí bake: A2 `cong_tam_gioi:14182` → A3 `14195` edit (+0,09%), `region_portals` 126 → 5481 edit (apron nền, chạy 1 lần lúc bake, không có tick work/entity/particle) |

## 11. Lỗi còn lại + việc owner cần làm

**Còn lại (chưa sửa, có bằng chứng):**
1. **Anchor drift / xếp chồng khi bake lại** — `ground()` lấy anchor từ heightmap top nên
   mỗi lần bake lại thêm 13 block: world clone hiện có 6 lớp hub (y=76/89/102/115/128 + lớp 63)
   và 7 lớp camp. `buildHub`/`buildRoad`/`buildStarterCamp` không xoá phần cũ.
   → Cần quyết định thiết kế (dùng lại `hubAnchor` trong manifest cũ, hay chỉ bake trên world
   chưa bake). **Không tự sửa trong A3** vì đổi anchor sẽ phá RealmPortals/manifest hiện có.
2. `RealmInteriorBaker.buildArenaAndMarket` hardcode `y = 141` → sinh dải đá lơ lửng ở y=141
   trên world có anchor khác (đo được 212 block).
3. 251 ô đi được vẫn < light 8 (thấp nhất 1, tại `(±8,-9)` dưới chân tháp) dù đã hết ô
   light 0. Không còn đủ tối để mob spawn, nhưng nếu owner muốn sáng đều thì cần thêm đèn
   ở chân tháp (vị trí hiện tại là cột tháp, không đục được).
4. `TNTD_WORLD_BAKE=tam_gioi_slice` đang set ở **User environment** trên máy → mọi
   `runServer`/`runGameTest` sẽ tự bake rồi stop server. **Owner cần gỡ**:
   `[Environment]::SetEnvironmentVariable('TNTD_WORLD_BAKE',$null,'User')`.
5. Ảnh trong game chưa có: cần owner tự xem bằng client (xem bước dưới).
6. `PROJECTS\…\run\` (do Loom `runServer` sinh) nay chứa `world_a3_qa\` và `world_a3_verify\`
   (copy từ clone QA) + `eula.txt`/`server.properties` tôi tạo cho QA; `run/` nằm trong
   `.gitignore`. **Lưu ý:** nếu để `world_bake_trigger.txt` hoặc biến môi trường, lần
   `runServer` sau sẽ bake vào `level-name` đang trỏ tới — hiện trỏ `world_a3_verify`.
   Khuyến nghị owner đổi lại `level-name` hoặc xoá 2 world QA tạm khi không cần.


**Bước owner cần làm để đóng gate visual/vanilla peer:**
1. Gỡ biến `TNTD_WORLD_BAKE` (mục 4) rồi kiểm `Get-ChildItem Env:TNTD_WORLD_BAKE` rỗng.
2. Muốn xem A3: tạo world clone MỚI từ world gốc (đừng dùng clone đã có 6 lớp hub), sau đó
   `set TNTD_WORLD_BAKE=tam_gioi_slice` → `gradlew runServer` (hoặc copy candidate A3 vào
   một Prism profile QA mới), rồi gỡ biến.
3. Mở profile QA bằng Prism CLI: `prismlauncher.exe -l TNTD_VISUAL_A3_QA_<timestamp> -a <profile>`
   (không dùng `-l "1.21.11(1)"` cho instance thật).
4. Kiểm: spawn pad nhìn về cổng, mái eave 2 phía dốc ra ngoài, mũ tháp 4 hướng, 8 pad lộ
   khoáng vật, 4 lối có bollard đèn, 5 cổng đi xuyên được, nền apron tới từng cổng.
5. Chụp ảnh trong game (F2) và ghi vào thư mục kết quả này; sau đó mới tuyên bố visual PASS.
6. Vanilla peer: dựng client vanilla 1.21.11 thật, join LAN, xác nhận hub hiển thị đúng
   (JAR không có `assets/`, chỉ vanilla `Blocks.*`).

## 12. Danh sách file đã tạo/sửa trong pass này

Sửa source (2 file):
- `PROJECTS\ThieuNienTayDu\src\main\java\A_TNTD\rpg\world\WorldBaker.java`
  (`B4D1015BAAD2D5F2D254F8869B10B2444089967522522564A241D6FF61D08CE4`, 60,264 B)
- `PROJECTS\ThieuNienTayDu\src\test\java\A_TNTD\rpg\world\HubGeometryContractTest.java`
  (`A83EA4D573FAFEF0940BD47805A55F3DD1CE2B949402B0180F7322A363B9A012`, 10,777 B)

Artifact mới:
- `STAGING\ThieuNienTayDu-1.0.0-visual-hub-a3-rc1.jar`
  `FD50DEAEA9816A79C499293FB761044E74F95EB9EA0F6A8A1AE172A6473825B0`
- `BACKUPS\TNTD_VISUAL_A3\PRE_EDIT_CP_20261218-031528\` (bản A2 trước khi sửa)
- `BACKUPS\TNTD_VISUAL_A3\POST_A3_CP_20261218-113420\` + `MANIFEST_SHA256.txt`
- `BACKUPS\WORLDS\TNTD_RADMIN_WORLD_A2_QA_pre_a3_bake_20261218-020244\` (backup clone trước bake)

Kết quả QA (thư mục này):
`VISUAL_HUB_A3_REPORT.md`, `A3_FINDINGS.md`, `a3_accept_verify.txt`,
`a3_defect_verify.txt`, `a3_occupancy_verify.txt`, `a3_darkcells_verify.txt`,
`original_world_hash_BEFORE.txt` / `_AFTER.txt`, `git_status_after.txt`,
`evidence_a2\*.png` (12 ảnh render offline từ block data của bản bake A2),
`evidence_a3\*.png` (12 ảnh render offline của bản bake A3), `tools\*.py` (probe + render).

Log build/bake (trong `PROJECTS\ThieuNienTayDu`):
`a3_compile.log`, `a3_test.log`, `a3_build.log`, `a3_build2.log`, `a3_clean_build.log`,
`a3_gametest.log`, `a3_a2_verify_bake.log`, `a3_verify_bake_A3.log`,
`a3_verify_bake_A3_final.log`.

