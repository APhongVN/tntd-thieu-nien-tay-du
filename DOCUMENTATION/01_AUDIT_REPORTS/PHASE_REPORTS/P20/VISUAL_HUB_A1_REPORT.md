# VISUAL_HUB_A1_REPORT.md — Nâng cấp mỹ thuật Cổng Tam Giới (Visual Hub A1)

> Ngày 17/12/2026. Thay đổi source thực tế (không chỉ báo cáo). Evidence-based.
> Phạm vi: `WorldBaker.buildHub` + test hình học hub. Không mở rộng realm/GUI/economy/quest/NPC/VFX.

## 1. Mục tiêu
Nâng hình ảnh + khả năng định hướng Cổng Tam Giới bằng block vanilla: tiêu điểm rõ (cổng trời), đường đi dễ đọc (5 lối realm), khu dịch vụ có trật tự, ngôn ngữ tiên hiệp Tây Du tiết chế.

## 2. Nguyên tắc mỹ thuật áp dụng
- **Ngôn ngữ chính:** calcite/quartz/đá sáng cho cổng trời; vàng CHỈ còn là điểm nhấn (lintel cổng + finial tháp), bỏ lưới vàng crosses cũ lan tỏa cả plaza.
- **Nền trung tính:** plaza polished andesite giữ nguyên; 5 lối đi realm 3-wide polished andesite, CHỈ tô màu ở "miệng" lối (gần portal) bằng block chữ ký realm → phân biệt 5 vùng mà không biến plaza thành mảng màu ngang hàng.
- **Silhouette tiên hiệp:** mái eave bậc thang (quartz stairs + calcite ridge) trên cổng; tháp quartz-brick + calcite banding + eave cap (thay mái deepslate tối cũ); trụ quartz + capital calcite + lantern ở góc.
- **Lối đi rõ:** lane 3-wide (≥3 block yêu cầu), bắt đầu cách tâm 3 block để giữ khu tiêu điểm trung tâm thông thoáng.
- **Dịch vụ có trật tự:** 8 race pad thành bục quartz-brick 3x3 với khối khoáng sản ở giữa (giữ identity, hết competing màu); quầy dịch vụ + vị trí NPC KHÔNG đổi.
- **Ánh sáng tĩnh:** sea lantern / lantern giữ nguyên; không thêm particle/entity hàng loạt/custom model/texture/client renderer/resource pack.

## 3. File thay đổi + hash trước/sau
| File | SHA trước | SHA sau |
|---|---|---|
| WorldBaker.java | `65F15D5AD416CE2678291BD7CECDCC4C83689A4E7C4552BB50DD97F31529FFD5` | (thay đổi — checkpoint lưu bản gốc) |
| HubGeometryContractTest.java | (mới) | (tạo — 8 test PASS) |

- Checkpoint backup: `BACKUPS\TNTD_VISUAL_A1\CP_20261217-231327\` (WorldBaker + TntdHubPrototype + HubPrototypeGameTests + build/libs JAR + MANIFEST_SHA256.txt).
- Git: branch `release/v1.0.0-stabilization`, HEAD `3fcd00d`, trạng thái 47 sửa / 5 xóa / 44 untracked (KHÔNG reset/clean/checkout/commit).
- Baseline JAR xác minh: RELEASES unified-rc1 + mods TNTD đều `38A6EAE4…A661` (KHÔNG đụng).

## 4. Thay đổi thực tế (chỉ trong buildHub)
1. **Plaza:** bỏ lưới GOLD_BLOCK crosses cũ (mỗi i%4==0); giữ nền polished andesite + viền calcite.
2. **5 lối đi realm mới:** lane 3-wide polished andesite hướng N/E/S/W/SE, miệng lối tô block chữ ký realm (quartz/amethyst/prismarine/blackstone/nether bricks) — geometry mirror RealmPortals.
3. **Cổng trời:** giữ opening 5x8 + depth 3; thêm mái eave bậc thang (quartz stairs dy11 + calcite ridge dy12), pillar base quartz; gold lintel giữ làm accent duy nhất.
4. **Tháp đôi:** restyle quartz-brick shaft + calcite banding (dy7-8) + quartz-stair eave cap (dy13); giữ gold finial + sea lantern; vị trí x=±9 KHÔNG đổi.
5. **8 race pad:** bục quartz-brick 3x3 + khoáng sản giữa; vị trí KHÔNG đổi.
6. **Trụ góc + marker bắc:** quartz pillar + calcite capital + lantern (cao hơn); cairn quartz+prismarine chỉ hướng bắc.
- **KHÔNG đổi:** anchor hub, tọa độ lõi cổng/realm, vị trí tương tác/quầy/NPC, logic teleport/permission/mạng, seedHubNpcs/buildServiceStands/buildRegionPortals/flatten (verify còn nguyên).

## 5. Build / Test (THẬT)
- compileJava PASS.
- **JUnit 75/75 PASS** (67 cũ regression + 8 HubGeometryContractTest mới), 0 failures.
- HubGeometryContractTest 8/8: footprint 33x33, 5 lane hướng portal, lane 3-wide + cách tâm ≥3, gate opening 5x8 thông thoáng + roof không che, vị trí tháp/pad không đổi, buildHub private static int, không thêm public API.
- GameTest: **KHÔNG chạy** (chỉ chạy `build -x test -x runGameTest` + `jar`) — tuân thủ "không chạy runGameTest/runClient/runServer".
- Clean build JAR: `ThieuNienTayDu-1.0.0.jar` 798,372B SHA `818463B079E73B0BA5B53F27B7A4A8E208D0ADDCDFBD2683BEAEDCC8FD1E0417`.
- Candidate (không ghi đè file sẵn có): `STAGING\ThieuNienTayDu-1.0.0-visual-hub-a1-rc1.jar` SHA `818463B0…E0417` (match). build/libs JAR cũ đã backup trong checkpoint trước build.

## 6. Kiểm tra vanilla compatibility (source-level)
- Mọi block dùng là vanilla `Blocks.*` (QUARTZ_BLOCK/BRICKS/PILLAR/STAIRS, CALCITE, POLISHED_ANDESITE, SEA_LANTERN, LANTERN, PRISMARINE_BRICKS, NETHER_BRICKS, BLACKSTONE, AMETHYST_BLOCK, mineral blocks).
- JAR KHÔNG có `assets/` (xác minh) → không custom model/texture.
- Không thêm registry/payload/ScreenHandler/client code/dependency phía người chơi.
- Metadata JAR: id=thieunientaydu, mc=1.21.11, loader>=0.17.3 — không đổi.
- **Vanilla client 1.21.11 không cần Fabric/TNTD/resource pack** để thấy hub (chỉ block vanilla + server-side bake).

## 7. Giới hạn hiệu năng
- buildHub thêm ~vài trăm edit (lane + eave + bục + trụ) — chỉ chạy 1 lần khi bake `tam_gioi_slice`, không phải tick-loop. Không thêm entity/particle/cluster. Chi phí bake tăng không đáng kể.
- Ánh sáng tĩnh (lantern/sea lantern) — không light tick động.

## 8. Rủi ro
- Hub A1 thay đổi hình học plaza/cổng/tháp/pad → world ĐÃ bake cũ sẽ KHÁC khi bake lại. **Không bake lại world hiện có** trong pass này (theo yêu cầu). Owner phải bake trên bản sao để xem.
- Lane diagonal (YeuVuc) dùng 2 trục gần miệng — hình học hơi khác 4 lane trục chính; cần visual confirm trong game.
- Chưa có runtime/visual verification (mục 9).

## 9. Phần cần OWNER kiểm tra trong game (NOT TESTED ở đây)
- **Hub visual runtime: NOT TESTED** — cần owner bake `tam_gioi_slice` trên BẢN SAO world an toàn rồi mở client xem: tiêu điểm cổng, 5 lối đi dễ đọc, tháp/pad/trụ, ánh sáng, không lệch trục/xuyên nền.
- **Vanilla peer: NOT TESTED** — vẫn cần peer thật (BLK-02).
- Hướng dẫn owner xem hub an toàn:
  1. Copy world `TNTD_RADMIN_WORLD` (hoặc QA) ra bản sao riêng.
  2. Trên bản sao: đặt trigger bake `tam_gioi_slice` theo cơ chế WorldBaker hiện có (KHÔNG touch world gốc/Original).
  3. Launch client (instance 1.21.11) với JAR candidate visual-hub-a1-rc1 → vào world bản sao → inspect hub.
  4. KHÔNG thay JAR instance thật cho đến khi owner chấp nhận hub A1.

## 10. Trạng thái
- **SOURCE CHANGE: PASS** (buildHub restyle, vanilla-only, test 8/8 + regression 67/67).
- **BUILD PASS** (clean JAR 798,372B, SHA 818463B0…).
- **CANDIDATE STAGED** (không ghi đè artifact cũ).
- **HUB VISUAL RUNTIME: NOT TESTED** (chờ owner bake bản sao + inspect).
- **VANILLA PEER: NOT TESTED** (external).
- Không tuyên bố FULL PASS khi chưa có visual/peer evidence thật.