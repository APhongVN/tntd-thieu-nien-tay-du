# OPEN_BLOCKER_REGISTER.md — Blocker có bằng chứng (không giả lập PASS)

## Phiên 2026-12-20 (P6-QA) — cập nhật


## Phiên 2026-12-21 (P9) — cập nhật

| ID | Blocker | Loại | Bằng chứng | Cần ai/gì | Ảnh hưởng |
|---|---|---|---|---|---|
| BLK-14 | (P9 tiếp) 4 mod overlap xem xét tắt (antilog, phongcheckprofiles, noobtrade, panda-anti-spam) | QA-METHOD | PROTECTION_MODS_AUDIT_P9.md | Click-test runtime | Chưa tắt |
| BLK-16 | (MỚI) Primary essential_commands còn enable_home/enable_rtp=true; nếu promote P9 phải tắt 2 flag (như QA) | OWNER/DECISION | WAVE_P9_SERVER_POLISH.md §2.1 | Sửa config khi promote | /home /rtp ở primary vẫn thuộc essential |
| BLK-17 | ~~Jail point chưa có công trình~~ → **ĐÓNG (P9)**: JailCell dựng ô giam on-demand (Test: ô có sàn/tường/không khí, idempotent); chưa bake tĩnh | RESOLVED | JailCell.java + PunishmentGameTests | none | Jail có phòng 5×5 có rào |
| BLK-12 | (giữ) runtime client P9 (jail/mute/panel/perm/hero/trade/anti-drop) | EXTERNAL | chưa launch client | Owner xem | BLK-12/14 |
| ID | Blocker | Loại | Bằng chứng | Cần ai/gì | Ảnh hưởng |
|---|---|---|---|---|---|
| BLK-12 | (VẪN MỞ, ưu tiên 1) Chưa có ảnh client cho HUD/sidebar/GUI/boss của wave P6 + candidate **P6B** | EXTERNAL (client time) | Ảnh mới nhất trong `TEST_RESULTS/` vẫn là bộ 19/12 02:35–03:22; checklist §7 + §8 báo cáo P6. **Giới hạn đã thu hẹp:** HudVisualGameTests 3 test giờ khoá chuỗi HUD (độ dài, glyph, màu, 5 ô thanh đo, ≤15 dòng, rank theo bậc) — phần CÒN LẠI chỉ là pixel: vị trí trên màn hình, font render `⌚ ✦ █ ░`, HUD có che hotbar không | Launch QA `TNTD_MapMoi_20261217` → world `TNTD_WORLD_V2_STAGING`, chụp `TEST_RESULTS/P6_QA_20261220/` | Visual overhaul lớn nhất từ trước tới nay **chưa từng được nhìn bằng mắt** |
| BLK-13 | ~~Mod manifest §6 chưa lập~~ → **ĐÓNG cho cả QA + primary** | RESOLVED | `SCRIPTS/build_mod_manifest.ps1` (sửa bug bỏ sót `*.jar.disabled`) + `QA_MODMANIFEST_MAPMOI_20261220.csv` (77 file: 66 bật/11 disable) + `PRIMARY_MODMANIFEST_20261220.csv` (80 file: 70 bật/10 disable) | License/nguồn tải chính thức từng mod chưa ghi | Phân loại tương thích đã đủ; thiếu cột license |
| BLK-14 | **P8 ĐÃ SỬA PHẦN TĨNH** — xung đột tên lệnh chứng minh bằng bytecode (brigadier `CommandNode.addChild` gộp node trùng tên): TNTD chiếm `trade` (mod trade-1.4.2), `home/rtp` (essential_commands), `lp` (LuckPerms), `reload` (vanilla), `hero` trùng nội bộ, alias Aura đè `stats`/`kynang` | PARTIAL → runtime | `WAVE_P8_COMMAND_COLLISION.md` §1–§4; `P11_TNTD_COLLISION_SCAN.txt`; sửa: `/npctrade`, `/tntdhome…`, `/tntdrtp`, `/tntdreload`, bỏ `/lp`; candidate P8 `980A2E90`; GameTest 24/24 (CommandTreeGameTests), JUnit 183/183 | Cần client: xác nhận `/npctrade`,`/tntdhome`,`/hero` chạy và `/home` essential vs TNTD ai thắng | Đã hết rủi ro ghi đè tên lệnh nào của mod khác ở mức tĩnh |
| BLK-15 | **MỚI** Master audit 200 tiêu chí chưa cập nhật theo candidate P6 | TODO | `TNTD_200_CRITERIA_MASTER_AUDIT_AND_EXECUTION_PLAN_2026.md` chốt 19/12 22:50: 85 DONE / 25 PARTIAL / 31 NOT TESTED / 51 NOT STARTED / 8 OWNER | Phiên sau chấm lại theo P6 | Số liệu chất lượng hiện tại chưa phản ánh wave GUI |

**ĐÃ ĐÓNG trong phiên:** build `:runGameTest` ĐỎ từ 19/12 (AntiBotEngine kick mock player)
→ sửa `AntiBotEngine` + `TntdSecurityBridge`, clean build xanh. Sau đó HUD được đưa vào test
(`HudVisualGameTests` 3 GameTest) → **GameTest 20/20 → 23/23**, candidate cuối **P6B `438C4F3E`**.

## Prompt 4 (2026-12-19) — cập nhật

| ID | Blocker | Loại | Bằng chứng | Cần ai/gì | Ảnh hưởng |
|---|---|---|---|---|---|
| BLK-12 | (giữ nguyên, nâng cấp) Runtime QA client với **prompt4-rc1** (683FFA22) | EXTERNAL (client time) | QA profile đã chạy candidate; chưa launch | Prompt5: launch Prism `--launch TNTD_P2_QA_20261219 --world TNTD_P2_QA_WORLD`; checklist TNTD_CUMULATIVE_PROMPT1_TO_4.md §E.1 | GUI/mana/race-cast/map/VFX wave P3+P4 vẫn NOT-TESTED runtime |
| BLK-13 | Mod manifest đầy đủ theo cột §6 chưa lập | TODO (làm được, chưa làm) | T-069 NOT-STARTED; QA profiles đã inventoried | Prompt5: inventory primary 70-jar + hash + license | Không chặn gì; thiếu bằng chứng tương thích đầy đủ |

## Prompt 3 (2026-12-19) — cập nhật

| ID | Blocker | Loại | Bằng chứng | Cần ai/gì | Ảnh hưởng |
|---|---|---|---|---|---|
| BLK-06 | ~~User env TNTD_WORLD_BAKE~~ → **ĐÃ CLEAR** | RESOLVED | `[Environment]::GetEnvironmentVariable('TNTD_WORLD_BAKE','User'/'Machine'/'Process')` = null (12/19); QA profile không có world_bake_trigger.txt | none | launch QA an toàn, không tự bake |
| BLK-11 | `/time set` từ chối trong QA world (cheats off) — QA tool phải bật cheats hoặc dùng dedicated server | QA-METHOD | latest.log 02:59:40 `time set noon<--[HERE]` Unknown command; ghi chú D-12 Prompt 2 | Người chạy QA: tạo world với cheats, hoặc `/op` trên server LAN, hoặc capture lúc sáng tự nhiên | Ảnh chụp ban ngày cần cheat — không phải lỗi mod |
| BLK-12 | Runtime QA client với candidate prompt3-rc1 chưa chạy (T-064) | EXTERNAL (client time) | báo cáo này §J1 | Prompt 4: launch Prism `--launch TNTD_P2_QA_20261219 --world TNTD_P2_QA_WORLD` | GUI journey/map/VFX vẫn NOT-TESTED với wave mana/quest mới |

## Prompt 1 (2026-12-19) — blockers mới

| ID | Blocker | Loại | Bằng chứng | Cần ai/gì | Ảnh hưởng |
|---|---|---|---|---|---|
| BLK-06 | User env `TNTD_WORLD_BAKE=tam_gioi_slice` còn set | OWNER | `[Environment]::GetEnvironmentVariable('TNTD_WORLD_BAKE','User')` = `tam_gioi_slice` | Owner: `[Environment]::SetEnvironmentVariable('TNTD_WORLD_BAKE',$null,'User')` | Mọi launch từ shell owner sẽ chạy bake + `server.stop(false)` |
| BLK-07 | Heart pack host chỉ `127.0.0.1` | EXTERNAL/DESIGN | `HeartHudPackService` dùng loopback; 1.21.11 client chấp nhận http+https (bytecode verified) | Cho peer LAN/remote: host zip ở URL reachable + JVM `-Dtntd.heartPackUrl=<url>` | Peer cùng máy: tự động; peer remote: vẫn thấy tim vanilla (gameplay không ảnh hưởng) |
| BLK-08 | Client runtime verify các fix Prompt 1 | EXTERNAL (cần client) | Mới chỉ JUnit 135 + GameTest 12; chưa mở client | 1 session vanilla client: click menu (chọn tướng/shop/tutorial), tim ẩn, ActionBar HP/absorption, cooldown qua relog+restart, `/rtp` | Chưa `CLIENT-RUNTIME-VERIFIED` |

## Prompt 2 (2026-12-19) — blockers / owner actions

| ID | Blocker | Loại | Bằng chứng | Cần ai/gì | Ảnh hưởng |
|---|---|---|---|---|---|
| BLK-09 | Manual accept of vanilla pack prompt not hand-clicked in QA (only via `acceptTextures=1`) | EXTERNAL (human) | pack loaded with policy ENABLED; manual click path not exercised | Owner: 1 vanilla session, click Yes on the TNTD pack prompt | Backup proof of accept path |
| BLK-10 | VFX (Wukong ult) + map visual QA not re-run in Prompt 2 | EXTERNAL (client time) | no new VFX/map screenshots | Owner/next wave: run cast + map captures | VFX/map remain NOT-TESTED this wave |

## Prior (P13) blockers — giữ nguyên

| ID | Blocker | Loại | Bằng chứng | Cần ai/gì | Ảnh hưởng |
|---|---|---|---|---|---|
| BLK-01 | Runtime mod-load tntd-backup + snapshot thực tế | EXTERNAL (cần GUI launch) | Mod cài SHA match, 11/11 unit test PASS, nhưng chưa launch client | Owner launch instance + world, đọc log `[TNTD-Backup] server init`, chờ snapshot 60s | Chưa RUNTIME_VERIFIED backup |
| BLK-02 | Vanilla peer join thật (Radmin LAN) | EXTERNAL (cần máy/người thứ 2) | Radmin adapter Up, IP 26.246.145.51, self-ping OK; không thể chạy 2 client trên 1 máy (§6) | Owner host LAN + 1 vanilla peer kết nối `26.246.145.51:<port>` | Chưa xác nhận vanilla multiplayer thực tế |
| BLK-03 | ~~Source fix NPC stableKey~~ → **ĐÃ FIX SOURCE (P13)**, chỉ còn runtime verify | PARTIAL → runtime | P13: NpcIdentity/NpcTemplate/NpcRegistry + reconcileP13 wired; JUnit 67/67 + GameTest 9/9; world backfill 5 NPC; candidate JAR SHA CF75489C | Owner launch instance với P13 jar → verify reconcile idempotent + restart persistence | Runtime verify còn thiếu; 5 legacy no-template NPC cần owner quyết template |
| BLK-04 | SGui phụ thuộc lan rộng → vanilla player không thấy GUI | **PARTIAL FIX (P13)** | VanillaMenu engine + VanillaTradeGui + VanillaHelpGui built; /shop + /helpbook routed to vanilla; build PASS + GameTest 9/9 + JUnit 67/67. SGUI_DEPENDENCY_INVENTORY.csv đầy đủ 16 class | Còn Pending: NpcTradeGui click-path, Tutorial, Race, Clan, DailyQuest, NpcQuest, admin GUIs (cùng engine, làm tiếp). SGui dependency chưa remove (còn module dùng — đúng §8) | Player-facing chính đã vanilla; runtime vanilla peer verify = EXTERNAL (BLK-02) |
| BLK-05 | P12 JAR chưa cài vào primary instance | DECISION (owner) | Primary có TNTD intermediate CC9427E4; P12 27D629E4 ở instance khác | Owner quyết có nâng cấp primary lên P12 không | Primary chạy bản intermediate, không phải P12 |

## Ghi chú
- BLK-01/02 là external-dependency thật (cần người/máy GUI), không thể tự xử lý — đã hoàn thành mọi phần độc lập liên quan.
- BLK-03/04/05 là quyết định đụng source/instance cần owner duyệt (quy tắc bảo toàn + không tự đổi version game).
- Không có blocker nào che giấu tính năng NOT TESTED — các mục RUNTIME chờ được đánh dấu rõ.
