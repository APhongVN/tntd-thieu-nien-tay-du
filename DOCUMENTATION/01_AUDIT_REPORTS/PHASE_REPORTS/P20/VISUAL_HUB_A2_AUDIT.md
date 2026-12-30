# VISUAL_HUB_A2_AUDIT.md — Audit độc lập + hoàn thiện Cổng Tam Giới (Visual Hub A2)

> Ngày 17/12/2026. Audit độc lập implementation A1 (không tin tuyệt đối báo cáo A1), sửa trực tiếp lỗi tìm thấy, build candidate A2.
> Phạm vi giữ nguyên: chỉ `WorldBaker.buildHub` + test hình học hub. Không realm/GUI/economy/quest/NPC/VFX.

## 1. Đầu vào (đối chiếu hash thực tế)

| Đầu vào | Đường dẫn | SHA-256 | Trạng thái |
|---|---|---|---|
| Báo cáo A1 | DOCUMENTATION\VISUAL_HUB_A1_REPORT.md | (tồn tại) | VERIFIED |
| Checkpoint A1 | BACKUPS\TNTD_VISUAL_A1\CP_20261217-231327\ + MANIFEST_SHA256.txt | WorldBaker gốc `65F15D5A…29FFD5` | VERIFIED |
| Candidate A1 | STAGING\ThieuNienTayDu-1.0.0-visual-hub-a1-rc1.jar | `818463B079E73B0BA5B53F27B7A4A8E208D0ADDCDFBD2683BEAEDCC8FD1E0417` | VERIFIED (khớp báo cáo) |
| Source WorldBaker (sau A1) | PROJECTS\ThieuNienTayDu\...\WorldBaker.java | `53421E9B3865B6B2219F20AD67062AECE1DDE6C651F1136403E3C7DC988B4181` | VERIFIED (đã đổi vs gốc A1 = A1 edit) |
| Baseline P13 unified-rc1 | RELEASES\...unified-rc1.jar | `38A6EAE4…A661` | VERIFIED untouched |
| Baseline mods TNTD | minecraft\mods\ThieuNienTayDu-1.0.0.jar | `38A6EAE4…A661` | VERIFIED untouched |
| RealmPortals coords | RealmPortals.java:38-42 | thiendinh(0,-19) linhson(19,0) longcung(0,19) diaphu(-19,0) yeuvuc(19,19) | VERIFIED preserved |

Git: HEAD `3fcd00d`, branch `release/v1.0.0-stabilization`, 47 sửa / 5 xóa / 44 untracked — **KHÔNG đổi** so với trước Prompt A (không reset/clean/commit). Phân biệt: thay đổi trước Prompt A = 47/5/44 sẵn có; A1 = edit WorldBaker (65F15D5A→53421E9B) + test mới; A2 = edit WorldBaker (53421E9B→mới) + test mới.

## 2. Audit mỹ thuật độc lập (đối chiếu tọa độ thật)

| Tiêu chí | Đánh giá | Trạng thái |
|---|---|---|
| Thứ bậc thị giác (lối vào→cổng→plaza→cổng realm→quầy) | Cổng trời trung tâm (dy≤12, beacon) là focal; plaza trung tính; 5 lane dẫn về portal; quầy Nam có trật tự. Hierachy rõ. | VERIFIED (source) |
| Silhouette/chiều sâu cổng/tháp/mái | A1 thêm eave nhưng **LỖI floating** (xem §3). A2 sửa. Tháp quartz+calcite+eave cap có chiều sâu. | VERIFIED sau A2 fix |
| Tương phản vật liệu + tiết chế vàng | Vàng chỉ còn lintel + finial (bỏ cross grid). Quartz/calcite sáng thống nhất. | VERIFIED |
| 5 lối realm dấu hiệu riêng cùng ngôn ngữ | Lane andesite trung tính + miệng màu chữ ký realm (quartz/amethyst/prismarine/blackstone/nether). Cùng ngôn ngữ đá sáng. | VERIFIED |
| Độ rộng/thông thoáng/nhìn đường đi/tới NPC | Lane 3-wide; không chặn lane vs stand (quest/trade x=±6 z=10/11; lane trục x/z ±1) vs pad (x=±4,±12) vs stand — không overlap (verify tọa độ). | VERIFIED |
| Block placement hợp lệ/khối treo | **A1 có khối treo (eave stairs cz±2 không có gì dưới). A2 sửa bằng cornice liên tục.** | VERIFIED sau A2 fix |
| Ánh sáng/mật độ/dễ đọc từ lối vào | Sea lantern (pad/tháp) + lantern (trụ góc) tĩnh; không particle/entity. Đèn đủ đọc hướng. | VERIFIED (source); runtime NOT TESTED |

## 3. Lỗi tìm thấy + sửa trực tiếp

**Lỗi A1 (CRITICAL cho visual): eave roof floating.**
- Root cause: A1 đặt `QUARTZ_STAIRS` tại `(cy+11, cz-2)` và `(cy+11, cz+2)`. Thân cổng chỉ span `cz-1..cz+1` (depth 3). Tại `cz±2`, block dưới (`cy+10, cz±2`) là AIR (lintel vàng chỉ ở cz±1) → cầu thang mái **treo lơ lửng**, không có chống đỡ → silhouette hỏng, lỗi thị giác khi nhìn nghiêng.
- **Fix A2:** thay bằng **cornice calcite liên tục tại `cy+11` span `cz-2..cz+2`** (nối overhang vào mép trên solid của cổng tại cz-1..cz+1 theo chiều ngang), rồi **stair tier `QUARTZ_STAIRS` tại `cy+12`** đặt trên cornice (có block dưới là cornice solid). Mọi block eave giờ đều có chống đỡ. Cornice `cy+11` > opening `dy 2..9` → không chặn lối.
- Verify: cornice overlap mép cổng (cz-1..cz+1) → kết nối liên tục, không treo; stair cy+12 trên cornice cy+11 → supported.

**Không tìm thấy lỗi khác trong phạm vi:** tọa độ lõi cổng/NPC/stand giữ nguyên; lane không chặn stand/pad; footprint trong HUB_RADIUS=16; không có block state/hướng stair sai (dùng default state); không thêm display entity/particle/tick work/packet/asset.

## 4. Kiểm tra kỹ thuật (kết quả từng mục)

1. **Tọa độ lõi 5 cổng / hub anchor / lối tương tác / quầy / vùng NPC giữ nguyên?** — VERIFIED. RealmPortals (0,±19)/(±19,0)/(19,19) không đổi; buildRegionPortals/buildServiceStands/seedHubNpcs positions không đổi (chỉ buildHub sửa).
2. **Builder giới hạn footprint + chạy lại ổn định + không ảnh hưởng terrain ngoài ý?** — VERIFIED. Mọi edit trong ±HUB_RADIUS (16) + gate cz±2; flatten chỉ trong radius; không ghi ngoài plaza. Idempotent (setBlockState deterministic).
3. **Test xác nhận cấu trúc sản xuất/lối đi/chiều cao trống/khoảng NPC/số cell edit?** — REPORTED (một phần). HubGeometryContractTest 9 test: footprint, 5 lane, lane 3-wide, gate opening thông, eave support (A2 mới), tháp/pad vị trí, buildHub signature, không public API mới. **Chưa** có test đếm chính xác số cell/edit hay khoảng đứng NPC trong test (cần ServerWorld thật → GameTest, không chạy). Ghi nhận gap.
4. **Lỗi hướng stair/slab/block state/light/tọa độ/trùng block/chặn lối?** — A1 có lỗi eave floating (đã sửa A2). Không tìm thấy lỗi hướng stair khác (default state hợp lệ). Light (lantern/sea lantern) đặt trên block solid. Không trùng block ngoài ý (lane vs stand/pad không overlap).
5. **Thêm display entity/particle/tick work/packet/asset load lớn?** — VERIFIED KHÔNG. Chỉ setBlockState khi bake (1 lần), không entity/particle/tick/packet/asset.
6. **Dependency client/custom registry/màn hình custom/texture/payload cần TNTD client?** — VERIFIED KHÔNG. JAR assets/=0; chỉ vanilla Blocks.*; không registry/payload/screen. Vanilla client không cần gì thêm.
7. **Test thực sự chạy trên phạm vi đã đổi?** — VERIFIED. HubGeometryContractTest (9 test) chạy trên contract hình học buildHub; JUnit toàn bộ 76/76. GameTest/runtime KHÔNG chạy (không mở Minecraft).

## 5. Build / Test (THẬT)
- compileJava PASS.
- **JUnit 76/76 PASS** (75 trước + 1 test eave support mới `eaveRoofIsSupportedNotFloating`), 0 failures. HubGeometryContractTest 9/9.
- GameTest: **KHÔNG chạy** (`build -x test -x runGameTest`) — tuân thủ không khởi động Minecraft.
- Build JAR: `ThieuNienTayDu-1.0.0.jar` 798,394B SHA `3B6FDB95115B46C3DBB79E4DB55737D9ACCD85D98FDF84C8F4A00FE2CF17C006`.
- Candidate A2 (không ghi đè A1): `STAGING\ThieuNienTayDu-1.0.0-visual-hub-a2-rc1.jar` SHA `3B6FDB95…7C006` (match). A1 candidate còn nguyên.
- Metadata JAR: id=thieunientaydu, mc=1.21.11; assets/=0.

## 6. Vanilla source compatibility
- Mọi block vanilla `Blocks.*`. JAR không assets/. Không registry/payload/client code/dependency người chơi. Vanilla client 1.21.11 thấy hub không cần Fabric/TNTD/resource pack. **SOURCE-COMPAT VERIFIED; LIVE VERIFIED = NOT TESTED.**

## 7. Checkpoint A2 + manifest
- `BACKUPS\TNTD_VISUAL_A1\POST_A2\CP_20261217-232709\` (WorldBaker + HubGeometryContractTest + build/libs JAR A1 + MANIFEST_SHA256.txt). Checkpoint A1 giữ nguyên, không xóa.

## 8. So sánh file trước/sau + file ngoài phạm vi hub
- Trước A2: WorldBaker `53421E9B…`, test `B34A7DF7…`, JAR `818463B0…`.
- Sau A2: WorldBaker (đổi — eave fix), test (đổi — +1 test), JAR `3B6FDB95…`.
- **File ngoài phạm vi hub: KHÔNG có.** Chỉ WorldBaker.buildHub + HubGeometryContractTest thay đổi. Không file nào khác bị chạm (verify git status giữ 47/5/44 như trước Prompt A).

## 9. Giới hạn runtime + thao tác owner
- **Hub visual runtime: NOT TESTED** — cần owner bake `tam_gioi_slice` trên BẢN SAO world + mở client inspect (eave support, lane, tháp, pad, ánh sáng, không lệch/tr xuyên nền).
- **Vanilla peer: NOT TESTED** (external BLK-02).
- **Hiệu năng runtime: NOT TESTED** (chưa đo trong game).
- Owner steps: (1) copy world ra bản sao; (2) bake `tam_gioi_slice` trên bản sao; (3) launch instance với candidate A2 `visual-hub-a2-rc1`; (4) inspect hub; (5) KHÔNG thay JAR instance thật / KHÔNG cài candidate đến khi owner chấp nhận.

## 10. Trạng thái cuối
- **A2 SOURCE FIX: VERIFIED** (eave floating sửa, cornice support).
- **BUILD PASS** (76/76 JUnit, clean JAR 798,394B SHA 3B6FDB95…).
- **CANDIDATE A2 STAGED** (A1 giữ nguyên, không ghi đè).
- **BASELINE P13 + A1 candidate: UNTOUCHED.**
- **HUB VISUAL RUNTIME / VANILLA PEER / RUNTIME PERF: NOT TESTED** (chờ owner).
- Không tuyên bố in-game visual / runtime / vanilla peer PASS khi chưa có bằng chứng thật.