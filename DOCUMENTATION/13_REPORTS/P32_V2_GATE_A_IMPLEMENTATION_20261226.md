# P32 — V2 GATE A: CODE FIX + BUILD + SMOKE BOOT STAGING

> Ngày: 2026-12-26 08:30 UTC+7 · Nhánh `feat/overhaul-v2-gate-a` (PROJECTS)
> **Trạng thái trung thực: `GATE_A_PENDING_OWNER_PLAYTEST` — điểm sản phẩm giữ `1/100` cho tới khi chủ vào game staging `127.0.0.1:25578` xem trực tiếp.**
> Bằng chứng backend: log `SCRIPTS\logs\p24_v2_gateA_final2_20261226-082906.log` (BOOTED True, EXIT 0, **0 SEVERE/ERROR**, 0 lỗi `mcs`, 0 `Unknown structure`).

## A1 — Crash NPC `NpcGui.java:47` (T2)
- `NpcGui.resolveAction(row)` kiểm đúng 5 phần tử 0..4; dùng `a[4]` action, `a[3]` lore; `icon()` parse `§` qua `TextStyle.legacy` (LegacyComponentSerializer + plainStyle). Nút chuyển sang khung 54 ô (20..31, đầu NPC 4, về Đại Sảnh 45, Đóng 53).
- Test mới `NpcGuiTest`: đọc `STAGING\P27_TEST_READY\plugins\PhongNpc\config.yml`, dựng tiêu đề/lore/bảng 8 nút cho đủ 13 NPC không ném exception; 13 tên khác nhau; không small-caps IPA.

## A2 — NPC Alex/slim, mất tên, mất màu (T2)
- `npc_profile.json`: bỏ metadata `"model":"slim"` → texture unsigned classic (base64 mới, signature rỗng), đã copy vào staging `plugins\PhongNpc\npc_profile.json`.
- `NpcService`: bỏ hardcode "NPC A_PhongVN" (`setDescription(d.name)`), bật `customNameVisible(true)`, TextDisplay tên tiếng Việt có dấu parse `§` chuẩn, glow theo `color` NPC; `huongdan` mở `HelpGui` 54 ô (không tellraw); `tudao` mở GUI tu vi; lệnh NPC chuyển sang tiếng Anh (`stats`, `craft`, `warps`, `quests`, `skills`, `link`, `ask`).
- Ghi chú D11: `FancyNpcs-2.13.0+392`, `FancyHolograms-2.13.0`, `SkinsRestorer-15.12.7` đã có trong staging plugins (lúc 07:34), nhưng chưa tạo `npcs.yml` 13 NPC FancyNpcs và chưa gỡ `PhongNpc-1.0.0.jar` (giữ bản vá PhongNpc hoạt động, chờ chủ chốt D11).

## A3 — Chữ Việt small-caps IPA (T1)
- `TextStyle.keepAccentedUnchanged=true` mặc định; `smallCaps()` giữ nguyên chuỗi có dấu tiếng Việt; `plainStyle()` parse mã `§` thành màu thật, `TextStyle.legacy()`; config staging `text.keep-accented-unchanged: true`.
- `TextStyleTest` bổ sung test "Thiếu Niên Tây Du", "Tôn Ngộ Không", "Hỏa Nhãn Kim Tinh" giữ nguyên dấu; mọi chuỗi UI GUI đã qua `TextStyle.legacy` (0 `§l`/`&l`).

## A4 — Resource Pack & Model 3D (T8)
- `STAGING\P27_TEST_READY\server.properties`:
  - `resource-pack=http://127.0.0.1:8123/tntd_resourcepack.zip`
  - `resource-pack-sha1=82eac685d0782b270ace88bb3b2b8681081f87e8`
  - `resource-pack-id=48b1636a-de68-59bf-8a4d-85495dfb1001`
  - `resource-pack-prompt={"text":"Thieu Nien Tay Du - Goi Tai Nguyen"}`
- `PhongOps/config.yml` trỏ `PACK_DIST/tntd_pack_full.zip`; `ResourcePackLogic`/`ResourcePackService` nhận file zip trực tiếp & resolve đường dẫn tương đối.
- `SCRIPTS/validate_pack.py`: **PASS — 202 entries, pack_format 75, namespace tntd, 0 vanilla override**.
- Tạo 30 model 3D voxel (`wpn_*`, `wpn_*_t5`, `wpn_*_t9`) + `boss_honthe_mavuong` trong `RESOURCEPACKS\tntd_pack\assets\tntd\models\item\`; item definition format 1.21.4+ trỏ `tntd:item/<id>` (`ItemModelUtil.apply` đã gắn runtime cho 10 vũ khí, 27 nguyên liệu, Linh Bài, XpPill). Đây là model voxel 2 khối tự sinh (CC0), chưa phải model Blockbench nghệ thuật — ghi rõ ở Gate C.
- `BetterModel/models` vẫn chỉ có 2 mẫu mặc định (`blue_wizard`, `demon_knight`), chưa gắn model TNTD.

## A5 — TAB & PacketEvents (T5)
- `TAB.jar` 6.3.0 (NEZNAMY, GPL-3.0-only, GitHub release 6.3.0, universal có NMS `paper_1_21_11`, SHA-256 `cc3abae189503a34d4d70aa869a9d9e85f9b6328b55588d26c0fbb52bf2a2000`) + `packetevents-spigot-2.15.1.jar` (retrooper, GPL-3.0-only, Modrinth `HYKaKraK`, SHA-256 `7574f06ce5bbe2fc6c342c220465eeba4bae95b1aa9765d7ae2c636f370ddd53`) đã cài staging.
- `plugins\TAB\config.yml` viết lại cho TAB v6 (`config-version: 8`): 0 `&l`/`§l`, 0 URL giả, tiếng Việt có dấu chuẩn, scoreboard 9 dòng dùng `%tntd_zone_short%`, `%tntd_bac_ten%`, `%tntd_tuong%`, `%tntd_lt_short%`, `%tntd_cd%`; đã thêm placeholder `_zone_short` vào `RpgPlaceholders`.
- Smoke log: `[TAB] Enabling TAB v6.3.0`, `[packetevents] Enabling packetevents v2.15.1`; `/tab reload` OK. `PLUGIN_LOCKFILE.csv` + `ASSET_LICENSE_LEDGER.csv` đã cập nhật (gồm 10 plugin free staging mới đồng bộ từ 07:34: AuctionHouse 1.5.9, BetonQuest 3.4.0-DEV-57, DeluxeMenus 1.14.1, EconomyShopGUI 7.4.0, FancyHolograms 2.13.0, FancyNpcs 2.13.0+392, SkinsRestorer 15.12.7, SuperEnchants 4.6.2, MiniMOTD 2.2.5, Multiverse-Core 5.9.0).

## A6 — Datapack `mcs` & Map Đông Phương (T4)
- Đã chuyển `world\datapacks\mcs` (và bản `mcs_DISABLED_1211_incompatible_bak`) ra `STAGING\P27_TEST_READY\DISABLED_DATAPACKS_1211\mcs`.
- Đã backup 5 file region vào `STAGING\P27_TEST_READY\BACKUP_MCS_REGION_20261226\` trước khi gỡ các tham chiếu `mcs:` còn sót trong chunk NBT (structure starts, LootTable/block entity, structure References). Quét lại: **0 chunk còn `mcs:`**, `level.dat` không tham chiếu `mcs`.
- Smoke `p24_v2_gateA_final2`: **0 dòng `mcs` / `Unknown structure` / `Couldn't load advancements` / `Malformed enchantments`**.
- **Map Đông Phương miễn phí: BLOCKED.** Modrinth search 2026-12-26 cho các ứng viên (Chinese flying island tower, Fetzi's Asian Decoration, qrafty's Japanese Villages, ZhengSZ's Wonderland) đều `LicenseRef-All-Rights-Reserved` / `LicenseRef-Custom-License`; không tải để tránh vi phạm bản quyền. Chờ chủ chọn nguồn hợp lệ (D4/D11) hoặc cung cấp link tải có license.

## A7 — Lệnh tiếng Anh & bỏ tellraw hướng dẫn (T3)
- Tên chính tiếng Anh (giữ alias tiếng Việt ẩn): `/tntd`, `/menu`, `/help`, `/profile` (hoso), `/hero` (chontuong), `/stats` (tuvi), `/breakthrough` (dotpha), `/skills` (kynang), `/cast` (chieu), `/quests` (nhiemvu), `/warps` (dichchuyen), `/events` (sukien), `/craft` (chetao), `/enhance` (cuonghoa), `/market`/`/ah` (cho), `/mail` (hopthu), `/trade` (giaodich), `/lock` (khoa), `/report` (baoloi — mới, SQL `reports` schema v9), `/ask` (hoi), `/link` (lienket), `/settings` (caidat), `/guide` (trogiup).
- `commands.yml` staging map `/help` → `guide`; EssentialsX staging `disabled-commands` thêm `mail, help, craft, warp, workbench` để hết xung đột; tạm đổi `Quests-5.3.2.jar` → `.disabled_gateA_questcmd` để nhường lệnh `/quests` cho `PhongWorld` (có thể bật lại nếu chủ muốn dùng Quests plugin).
- `ChatFormatter.helpEntries/helpLines` + `HelpGui` 54 ô dùng danh sách lệnh tiếng Anh; `CoreMenu` 54 ô điều hướng bằng lệnh tiếng Anh; `/report <lý do>` lưu SQL `reports` (schema v9) + thông báo admin online, chống spam 3/5 phút (`ReportRules`), admin xem bằng `/phongadmin reports`.

## Kiểm chứng build/test
- Gradle offline (low-memory): 10 module đều `BUILD SUCCESSFUL`; tổng từ `TEST-*.xml`: **64 suite / 228 test / 0 failure / 0 error**.
- JAR 10 module đồng bộ 3 chiều `RELEASES\P28_STAGING_READY\` = `STAGING\P27_TEST_READY\plugins\` = `PROJECTS\*\build\libs\`; `SHA256SUMS.txt` cập nhật (PhongCore `27e541dfc235`, PhongCraft `19c309d4199d`, PhongNpc `5f36a658c825`, PhongRpg `563feb0af830`, PhongSkills `aa2a03f60fc1`, PhongEconomy `20a8aaf25fe2`, PhongWorld `1c945b2575a9`, PhongBot `f39e48ec8f40`, PhongOps `c7d5fb7a832a`, PhongBoss `9756bda2179f`).
- Smoke boot cuối `p24_v2_gateA_final2_20261226-082906.log`: BOOTED True EXIT 0, **0 SEVERE/ERROR**, 0 lỗi mcs, 43 plugin (42+PhongCraft), TAB 6.3.0 + PacketEvents 2.15.1 bật, 13 NPC sống (Mannequin), ResourcePack phục vụ SHA-1 `82eac685d0782b270ace88bb3b2b8681081f87e8`, TPS 19.95, MSPT 4.15 ms.

## Còn chờ / chưa làm (trung thực)
- **Client 1.21.11 chưa test bằng mắt** (Gate E = 0): ảnh 13 NPC tên + skin classic + bấm NPC không crash; 4 ảnh chữ Việt đủ dấu; ảnh TAB scoreboard; ảnh client nhận pack + 3D model; ảnh GUI 54 ô.
- Chưa tạo cấu hình 13 NPC cho `FancyNpcs`/`FancyHolograms`, chưa gỡ `PhongNpc` (D11); chưa cấu hình `EconomyShopGUI`/`AuctionHouse`/`SuperEnchants`/`BetonQuest`/`DeluxeMenus`/`Multiverse-Core`/`MiniMOTD`/`Chunky`/`DiscordSRV` cho dữ liệu TNTD; chưa Việt hóa `AuraSkills`.
- Map Đông Phương: BLOCKED license (xem A6).
- `javaw.exe PID 27248` giữ nguyên; `DOCUMENTATION\15_COMPREHENSIVE_AUDIT_READONLY\` vẫn 68 file nguyên vẹn; không đụng `SERVER_PAPER\`.
