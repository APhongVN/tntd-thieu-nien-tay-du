# Báo cáo tổng hợp P25 — VFX/Item/NPC, công trình thế giới, Việt hóa toàn diện (25/12/2026)

Tác giả: A_PhongVN · Máy chủ: Thiếu Niên Tây Du (Paper 1.21.11, Java 25, offline-mode LAN, vanilla client).

## 1. Kết quả chính

- **Plugin mới**: `PhongNpc 1.0.0` — 13 NPC có hội thoại tiếng Việt (GUI 27 ô), TextDisplay + ItemDisplay trên đầu, bảo vệ NPC (bất tử, không bị đẩy/thiêu/mục tiêu, không rơi đồ), tự dọn phần sót và tự dựng lại theo chunk, lệnh `/npc list|talk <id>`, `/phongadmin npc list|respawn|reload`. Nguồn: `PROJECTS\PhongNpc\`; JAR `PhongNpc-1.0.0.jar`.
- **Công trình thế giới**: Tải thêm 2 datapack miễn phí từ Modrinth (Panda Temple — MIT, Dark_Phoenix_; Aio's Extra Structures — CC-BY-4.0), giữ More Chinese Structures (MIT). Lọc **chỉ structure template tĩnh** (bỏ worldgen/cobblemon để tránh lỗi đăng ký biome trên 1.21.11). Dựng nền tảng 5 cõi (81×81, y140–142) trên bản sao trước, lưu schematic WorldEdit từng cõi, rồi đặt **15 công trình** vào 5 cõi; sau đó đồng bộ world sang máy chính (đã có backup PRE + manifest SHA-256).
  - Hoa Quả Sơn: `mcs:temple/temple_hills`, `panda_temple:panda_temple/panda_temple`, miếu nhỏ `diamond_block`.
  - Long Cung: `mcs:temple/temple_desert/base`, `mcs:fleet/ship_1_bulk`, `mcs:fleet/ship_1_front`.
  - Địa Phủ: `mcs:tower/tower_1`, `aiostructures:grave_dungeon`, `aiostructures:graveyard`.
  - Thiên Đình: `mcs:sky_palace/sky_palace_1`, `mcs:sky_palace/sky_palace_4`, `mcs:temple/temple_sunflower`.
  - Tây Thiên: `mcs:buddha/desert/desert_buddha_1`, `mcs:buddha/jungle/jungle_buddha_1`, `mcs:temple/temple_snowyplains`.
  - Schematic đã lưu: `RELEASES\P25_ALL_20261225\schematics\p25_*.schem` (Hoa Quả Sơn 8.781B, Long Cung 12.593B, Địa Phủ 19.902B, Tây Thiên 17.094B; Thiên Đình: bot bị PhongGuard chặn join do throttle nên **NOT TESTED/chưa lưu**, có thể lưu lại bằng `//schem save`). Manifest: `STAGING\P25_WORLD_BUILD_MANIFEST.json`.
- **VFX / Item nâng cấp**:
  - PhongSkills: nhãn 40 chiêu đầy đủ tiếng Việt có dấu (Kim Cô Bổng, Cân Đẩu Vân, …); VFX cast hình cung phía trước, thêm vòng sóng xung kích, xoáy lửa (Thái Thượng), lưỡi gió (Phi Thiên), vuốt xương (Bạch Cốt); **Pháp Tướng bậc 7+ = 3 ItemDisplay** (vũ khí vàng quay quanh + vầng Nether Star + khí ấn Glowstone Dust) bay lượn theo người chơi, gỡ sạch khi quit/restart (kiểm chứng: `CO_PHAP_TUONG`, 3× `PHAPTUONG_ENTITY` = Item Display, gỡ khi quit).
  - PhongCraft: thêm 4 công thức mới (Tăng Tu Vi Đan, Tinh Thiết Tăng Tu Đan, Cửu Chuyển Hoàn Đan, Yêu Đan Tinh Luyện), icon GUI đúng vật phẩm; server FX khi chế tạo/cường hóa (CRIT/TOTEM/SMOKE/ENCHANT); nối hệ số Tăng Tu Vi Đan +20% vào PhongRpg.
  - PhongWorld: 25 điểm nguyên liệu vật lý (ItemDisplay/ArmorStand) quanh 5 cõi, cooldown DB; quái theo cõi (chỉ sinh khi có người trong cõi, tránh nền công trình và hub); âm thanh môi trường theo cõi; vùng WorldGuard 5 cõi tự tạo (flags greeting/farewell tiếng Việt).
  - PhongCore: `/tntd reward <player> <money> <xp> <reason>` (thưởng qua EconomyService + PhongRpg + ghi faucet), hỗ trợ `ledgerEntrySync` và `ledgerSince`.
  - PhongOps: resource pack LAN riêng (`http://192.168.1.56:8123/tntd_resourcepack.zip`), SHA-1 tự dựng, gửi cho người chơi vào server, không bắt buộc để chơi; cấu hình `bind-host: 0.0.0.0`.
  - PhongGuard: GrimAC `FlagEvent` listener, `/phongadmin guard`, chống AFK/farm chu kỳ click + vòng lặp di chuyển + góc nhìn cố định (chỉ khi có hoạt động), miễn trừ di chuyển kỹ năng (`exemptSkillMovement` gọi từ PhongSkills), cleanup khi quit.
  - PhongBot: `notifyOpsAlert`, cầu nối Discord JDA phản xạ tùy chọn (bật khi có `DISCORD_BOT_TOKEN` + JDA trên classpath; trạng thái hiện tại: tắt vì thiếu token — **NOT TESTED** kết nối Discord thật), model AI `gemini-2.5-flash`, mô tả hành động tiếng Việt.
  - PhongEconomy: rollback giao dịch thực qua ledger, thống kê faucet/sink chuẩn (nhiệm vụ/NPC/boss/đột phá/đổi tướng/chế tạo/phí chợ), đọc config đúng module.
  - PhongRpg: sửa `setTotalProgress` vượt bậc đúng (admin set 760000 → bậc 7 tầng 2), áp Thuốc XP + nội tại Đường Tam Tạng, ghi sink đột phá/đổi tướng.
- **Nhiệm vụ Quests 5.3.2**: 25 nhiệm vụ chuỗi chính (5 cõi × 5) + 3 nhiệm vụ ngày, tên/mô tả tiếng Việt có dấu, thưởng qua lệnh `tntd reward` (ví dụ hoàn thành `TNTD_HoaQuaSon_1` → `+100 Linh Thạch, +50 XP`). Ngôn ngữ `vi-VN`, tắt xác nhận lệnh.
- **Việt hóa**: EssentialsX `locale: vi`, tiền tệ `Linh Thạch`; AuthMe `messagesLanguage: vn`; AuraSkills `vi`; MythicMobs `vi-vn` + thông báo tiếng Việt; GravesX `vi-VN` (mặc định) toàn bộ mô tả; GrimAC messages dịch 38 chuỗi; GriefPrevention messages đã tiếng Việt sẵn (bổ sung cấu hình); CoreProtect language.yml dịch các khoá chính; ItemEdit en.yml dịch các thông báo chính; WorldGuard region greeting/farewell tiếng Việt; MOTD server `THIẾU NIÊN TÂY DU`; toàn bộ chú thích/config Phong* viết có dấu; ActionRegistry & messages PhongBot tiếng Việt.
- **Cấu hình máy chính**: `view-distance=7`, `simulation-distance=5`, `difficulty=normal`, `spigot.yml restart-on-crash=false`, `paper-world-defaults.yml anti-xray: enabled=true, engine-mode=2`; bản sao cũng đồng bộ.

## 2. Kiểm thử (có bằng chứng log)

| Hạng mục | Kết quả | Bằng chứng |
|---|---|---|
| Boot bản sao với 11 jar Phong mới + 2 datapack tĩnh | **PASS** | `SCRIPTS\logs\p24_p25_build_copy_20261225-094344.log`, `p24_p25_verify5_20261225-101537.log` — 13/13 NPC, 5 vùng WorldGuard, 25 điểm nguyên liệu, 28 quest, resource pack SHA-1 |
| NPC GUI & hội thoại | **PASS** | `p25_npcfull_out.txt` — GUI 27 ô tiếng Việt, click Hướng dẫn phát hướng dẫn; `phongadmin npc respawn` → 13/13 đang sống |
| Nhiệm vụ Quests hoàn thành + thưởng | **PASS** (qua `questadmin finish` vì bot đứng sẵn tại điểm đến) | `p25_questfin_out.txt`: `+100 Linh Thạch, +50 XP (nhiemvu_TNTD_HoaQuaSon_1)`, tx `tx-1798168610882-2`; list 28 quest tiếng Việt |
| Pháp Tướng bậc 7+ (3 ItemDisplay) & gỡ khi quit | **PASS** | `p24_p25_pt2_20261225-100953.log`: `Pháp Tướng xuất hiện cho M2Bot01 (bậc 7)`, 3× `Item Display PHAPTUONG_ENTITY`; sau quit `execute if entity` không còn (im lặng) |
| Đặt 15 công trình + nền 5 cõi trên bản sao | **PASS** | `p24_p25_build_copy_20261225-094344.log` — `Loaded template` đủ 15; schematic 4/5 cõi lưu thành công (`p25_*.schem`) |
| Boot máy chính sau triển khai (backup PRE đã tạo) | **PASS** | `SCRIPTS\logs\p24_p25_main_check_20261225-103028.log` — Done (61.584s), 10 module hoạt động, 13/13 NPC, 5 vùng WG, resource pack phục vụ, Quests 28 |
| Hoàn thành nhiệm vụ bằng đi bộ thực tế (không admin) | **NOT TESTED** — bot đi bộ 2s nhưng không kích hoạt reach; đã xác nhận logic `questadmin finish` + reward; cần kiểm tra trực tiếp trên client thật |
| Schematic Thiên Đình | **NOT TESTED** — bot bị PhongGuard chặn join do throttle 5/phút; lưu lại bằng lệnh op `//pos1/pos2/copy/schem save` |
| Kết nối Discord thật | **NOT TESTED** — thiếu `DISCORD_BOT_TOKEN` và JDA; game vẫn chạy FAQ fallback |
| API Gemini thật | **NOT TESTED** — thiếu `GEMINI_API_KEY`; FAQ fallback hoạt động |
| Load test 10/20/30 bot + spark | **NOT TESTED** (script `p25_load_bot.js` đã chuẩn bị; chưa chạy trong phiên này) |
| Nhìn small-caps & VFX/ItemDisplay trên client vanilla thật | **NOT TESTED** (cần chủ server mở client kiểm tra hình ảnh) |

## 3. Backup & rollback

- Backup máy chính trước thay đổi: `BACKUPS\P25_PRE_MAIN_20261225-090752\` (899 file plugin/config + 337 file world + `MANIFEST_PRE_SHA256.csv`, `MANIFEST_PRE_WORLD_SHA256.csv`).
- Backup bản sao: `STAGING\P23_3A_TESTCOPY_20261224\BACKUP_P25_PRE_20261225-090802\`.
- Rollback: tắt server → chép đè `SERVER_PAPER\plugins`, `SERVER_PAPER\world`, `SERVER_PAPER\config`, `server.properties`, `spigot.yml` từ thư mục backup trên → khởi động lại.

## 4. Ghi chú kỹ thuật

- Lỗi cũ đã sửa: `RealmService.isNodeReady` NPE khi UUID null; `FaucetService` đọc nhầm config PhongCore; `setTotalProgress` không vượt bậc; `PhongBotPlugin` thiếu `notifyOpsAlert`; `PhongGuard` đăng ký `/phongadmin guard` sai tên lớp con; `NpcService` sinh NPC vào vùng cấm mob của WorldGuard (bỏ cờ `mob-spawning deny` ở hub và chặn quái tự nhiên trong R=40 bằng listener); bot bị throttle join 3/phút/người (PhongGuard) khi chạy nhiều bot liên tiếp — cần giãn cách hoặc dùng tên khác.
- Cảnh báo datapack `mcs` có sẵn từ trước: 1 advancement và 1 function lỗi format 1.21.11 (không ảnh hưởng template `place template`); có thể xoá thư mục `mcs\data\mcs\advancement` và `functions\intended_features` nếu muốn log sạch.
- Source thay đổi chính: `PROJECTS\PhongNpc\`, `PROJECTS\PhongCore\...`, `PROJECTS\PhongRpg\...`, `PROJECTS\PhongSkills\...`, `PROJECTS\PhongEconomy\...`, `PROJECTS\PhongCraft\...`, `PROJECTS\PhongBoss\...`, `PROJECTS\PhongWorld\...`, `PROJECTS\PhongBot\...`, `PROJECTS\PhongOps\...`, `SERVER_PAPER\src\main\java\vn\tntd\guard\...`.
- Bản phát hành: `RELEASES\P25_ALL_20261225\` (+ `SHA256SUMS.txt`, `schematics\`, `tntd_resourcepack_src.zip`).


## 5. Cập nhật P26 — NPC dùng model người chơi A_PhongVN (25/12/2026)

- **Không còn dùng dân làng**: toàn bộ 13 NPC sinh bằng `Mannequin` (Paper 1.21.9+, qua reflection nên vẫn tương thích 1.16–1.21.8) mang **skin chính chủ A_PhongVN** (UUID `8e1e5cb2-1158-4193-858b-7adfaf7a7837`, property textures + chữ ký Mojang lưu sẵn trong jar `npc_profile.json`, không cần mạng khi chạy). Dân làng chỉ còn là phương án dự phòng khi server < 1.21.9 hoặc tắt `settings.player-model`.
- NPC tại hub tự quay mặt về Quảng trường Trung Tâm; tên + danh hiệu `TextDisplay` nâng lên y=2.55, biểu tượng `ItemDisplay` y=2.05 (hiển thị trên đầu model người chơi cao 1.8).
- Chặn click đúp 250ms khi bấm cả `PlayerInteractEntityEvent` và `PlayerInteractAtEntityEvent` (Mannequin bắn cả 2 sự kiện).
- Cấu hình mới: `settings.player-model: true`; NPC 5 cõi đặt y=142 (trên nền công trình).
- Kiểm chứng: `SCRIPTS\logs\p24_p26_data5_20261225-110557.log` — 13/13 Mannequin, NBT `profile: {name: "A_PhongVN", id: [8e1e5cb2…], properties: [{name:"textures", value+signature}]}`; `SCRIPTS\logs\p24_p26_main_20261225-110746.log` — máy chính `Model: Mannequin A_PhongVN`, Done 46.5s, `/phongadmin npc` lệnh mới hoạt động; bot `/npc talk` mở GUI bình thường.
- Backup trước thay đổi: `BACKUPS\P26_NPC_MODEL_PRE_MAIN_20261225-104718` và `P26_NPC_MODEL_PRE_COPY_20261225-104718`.
