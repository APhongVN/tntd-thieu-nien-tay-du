# P36 — ĐẠI TU GUI & HỆ THỐNG 54 Ô, HỒ SƠ / RANK / TỘC / BIỆT DANH / PHÙ CHÚ / LA BÀN / HUB V2

> **Trạng thái P36:** **`P36_STAGING_READY — CHỜ CHỦ DỰ ÁN RESTART SERVER ĐỂ NẠP JAR/CONFIG MỚI VÀ PLAYTEST CLIENT 1.21.11`**
> **Điểm sản phẩm trung thực:** **`2 / 100` (giữ nguyên điểm chủ dự án gần nhất; chưa có ảnh/clip client 1.21.11 và chưa được chủ playtest)**. Không tự tuyên bố 100/100.
> **Ngày thực hiện:** `2026-12-27` (UTC+7). Không dừng/kill tiến trình Paper của chủ; mọi smoke test chạy trên bản sao cô lập cổng `25579`, đã xóa sau kiểm thử.

---

## 1. BẢNG TIẾN ĐỘ THỰC TẾ (ĐỐI CHIẾU SOURCE + SMOKE)

| Hạng mục | Trạng thái | Bằng chứng thực tế |
|---|---|---|
| **GUI 54 ô (không viền kính kín)** | Đã hoàn thành phần lớn / chờ chủ playtest | `CoreMenu`, `ProfileGui`, `RankGui`, `RaceGui`, `NicknameGui`, `EnchantGuideGui`, `HelpGui` 12 mục, `RpgGui`, `SkillGui`, `BossGui`, `WorldHubGui`, `NpcGui`, `MarketGui`, `MailGui`, `CraftStationGui`, `AskGui`, `ConfirmGui` bỏ tô kín kính 54 ô; giữ khoảng trống; smoke bot mở đủ 8 cửa sổ (`p24_p36_gui_20261227-071101.log`) |
| **Shop** | Đạt một phần (kế thừa Gate B/C, chờ chủ kiểm tra giao dịch thực) | `EconomyShopGUI` 5 kệ 54 ô, `PluginItemPolicy` + `EconomyGuards` chặn bán đồ `tntd:*`; chưa có xác nhận giao dịch trực tiếp trên client |
| **Hồ sơ (/profile)** | Đã triển khai mới | `ProfileGui` 54 ô nạp dữ liệu thật online + offline từ `CultivationService`; smoke bot mở tiêu đề `Hồ sơ · P36VerifyBot` |
| **Rank (/rank)** | Đã triển khai mới | `RankCatalog` + `RankGui` 54 ô 6 bậc; lệnh `/rank`; sidebar và chat hiển thị `[TÂN THỦ]` |
| **Tộc (/race)** | Đã triển khai mới (độc lập) | `RaceCatalog` 7 chủng tộc khác biệt, lưu trường `race` trong `RpgProfile`, `RaceGui` 54 ô 7 slot `{19,21,23,25,29,31,33}`, placeholder `chung_toc`; smoke bot lưu DB `YEU`, sidebar `Chủng tộc: Yêu tộc` |
| **Biệt danh (/nickname)** | Đã triển khai mới | `NicknameRules` (chuẩn hóa, chặn mạo danh/Admin/màu trực tiếp) + `NicknameService` + `NicknameGui` 54 ô; alias `bietdanh` tránh trùng `/nick` EssentialsX; smoke bot đặt `Tiểu Bảo`, chặn `Admin`, DB lưu `TRANG` |
| **Tướng** | Đạt một phần (kế thừa Gate B–D) | 29 tướng, shop tướng `/heroshop`, hotbar khóa 4 kỹ năng + vũ khí + La Bàn ô 9; smoke chọn `Tôn Ngộ Không` gán đủ ô 36–40 và 44 |
| **Item skill & Model vũ khí** | Chưa đủ bằng chứng | Giữ engine 4 kỹ năng/tướng, nhưng chưa có kiểm chứng ảnh/clip model vũ khí, hiệu ứng chiêu trong client |
| **Model boss & hiệu ứng** | Chưa đủ bằng chứng | Kế thừa Gate C/D (MythicMobs, telegraph, VFX 5 tầng), chưa có ảnh/clip client |
| **Lore item & help** | Đã cập nhật / chờ chủ duyệt | `HelpGui` 12 mục phân trang có lệnh chạy được; lore item 29 tướng; `SuperEnchants` tiếng Việt 24 phù chú (`armor_pierce` đã viết lại mô tả 4%/cấp tối đa 16% cấp 4) |
| **Map mới (world_hub + Đại Sảnh Đông Phương + 5 hải đảo)** | **Đã khắc phục lỗi nghiêm trọng & đồng bộ vào staging** | Phát hiện `world_hub` trong `STAGING\P27_TEST_READY` trước đó trống hoàn toàn (0 khối tại y≥80) do `build_hub` chạy khi chunk chưa load; đã forceload 160 chunk, chạy lại `build_hub` + `build_hub_v2` trên bản sao cô lập, xác minh 160 chunk có khối (23 loại khối: nền đá trắng/ngọc, vàng, lối đỏ, đèn lồng, công trình `mcs`/`panda_temple`), sao lưu bản cũ vào `PRE\P36_PRE\world_hub_PRE` và đồng bộ 4 file region vào staging; bot đứng vững tại `(-6, 111, 0)` trong `world_hub`, không rơi |
| **Spawn join / Multiverse / Essentials / AuthMe** | Đã sửa & kiểm chứng smoke | `Multiverse-Core/config.yml`: đổi sang chuẩn Multiverse 5.9 `e:world_hub:-6,111,0:0:0` (hết cảnh báo `Invalid destination`, log sạch); `AuthMe/spawn.yml` đặt `world_hub/-6/111/0`; `AuthMe/config.yml`: `displayOtherAccounts: false`, `useWelcomeMessage: false`; `Essentials/config.yml`: `spawnpoint: none`, `spawn-join-listener-priority: lowest`, `respawn-listener-priority: lowest`. Smoke: bot login đứng `y=111`, sidebar `Khu vực: Trung Tâm`, chào mừng TNTD 1 lần, 0 lần lộ danh sách tài khoản, 0 `[PhongAuth]` trùng |
| **La Bàn Tây Du (ô 9)** | Đã triển khai mới | `HeroItems`/`HeroItemsLogic` bảo vệ ô hotbar 8 (ô 9 client), PDC `phongrpg:la_ban`, mở menu khi chuột phải; tài nguyên pack `tntd:la_ban_tay_du`; smoke bot xác nhận ô 44 (ô 9) là `compass` và bấm mở `Thiếu Niên Tây Du` |
| **Sidebar và thông báo** | Đã cập nhật / smoke đạt | Tối đa 14 dòng, tôn trọng bật/tắt scoreboard trong `/settings`, tiêu đề mục `▸ NHÂN VẬT` / `▸ HÀNH TRÌNH`, dữ liệu realtime (biệt danh, rank, tướng, chủng tộc, cảnh giới, tiền, khu vực, nhiệm vụ, sự kiện, giờ/uptime, TPS); smoke hiển thị đúng tiếng Việt, không bold mặc định |
| **BotAdmin / BotHelper** | Đạt một phần (cấu hình + smoke) | `PhongBotEngine` nhận endpoint AI từ config (giữ constructor 11 tham số), `/ask` gắn tiền tố `BotHelper`, `PhongOps` tránh nhân đôi cảnh báo; FAQ cập nhật lệnh mới. Chưa kiểm chứng gọi LLM thật (chờ token/key của chủ) |
| **Phòng vệ (AntiCheat / AntiBot / AntiCrash / AntiNoComCrash / AntiLog & AuthMe)** | Đạt một phần (smoke xác nhận) | `PhongGuard-2.0.0.jar` build lại (javac Java 25, classpath bổ sung GrimAC + `PhongCore` chứa `PhongXpGainEvent`), `RunGuardTests` PASS 2; smoke: `tntdguard status`, `phongadmin status`, `phongadmin world integrity` OK; `tntdguard lockdown on` chặn bot lạ `NewStranger99` với thông báo `[TNTD] Máy chủ đang LOCKDOWN — chỉ tài khoản đã biết được vào.`; `lockdown off` mở lại. GrimAC phát cảnh báo `FlagEvent` deprecated (không lỗi) |
| **ClearLag** | Chưa xác minh đầy đủ | Không thấy JAR ClearLag riêng trong staging; cơ chế giới hạn entity/item theo chunk nằm trong `PhongGuard` (smoke khởi động OK) |
| **ExcellentEnchants** | Không dùng — thay bằng SuperEnchants | Staging dùng `SuperEnchants 4.6.2` 24 phù chú tiếng Việt; smoke log `Loaded 24 custom enchant(s)`; còn cảnh báo `Failed to save default enchant: piercing` của jar SuperEnchants (không chặn hoạt động) |
| **Via** | Không hiện diện (chờ quyết định chủ) | Staging chạy Paper 1.21.11 chính; không thấy plugin ViaVersion/ViaBackwards trong `plugins`; chưa kết luận |
| **Discord** | Chưa hoạt động thực tế | Không có bot token (D9 chưa quyết); DiscordSRV tắt, `/link` chưa có đầu cuối |
| **Trade và Donate** | Đạt một phần (kế thừa) | Có `MarketGui`/`MailGui` 54 ô không viền kính và `CoreMenu` nút; chưa kiểm thử 2 client thật |

---

## 2. CÁC THAY ĐỔI CHÍNH TRONG P36

### 2.1. PhongCore
- **Mới:** `RankCatalog`, `NicknameRules`, `NicknameService`, `AuthWelcomeService`, `gui/ProfileGui`, `gui/RankGui`, `gui/NicknameGui`, `gui/EnchantGuideGui`; viết lại `gui/HelpGui` (12 mục, phân trang, lệnh click chạy được).
- **Sửa:** `PhongCore.java` (lệnh `/profile`, `/rank`, `/nickname [set|color|clear|cancel]`, `/enchants`; hỗ trợ nhập biệt danh trong chat; đồng bộ `AuthWelcomeService` để chào mừng sau xác thực AuthMe 1 lần; sidebar lấy dữ liệu thực), `CoreMenu.java` (21 nút thật, không phủ kính), `SidebarServiceImpl.java` (14 dòng, tiêu đề mục tiếng Việt, tôn trọng cài đặt scoreboard), `SettingsGui.java` (bỏ phủ kính, icon trạng thái `LIME_DYE`), `ChatFormatter.java`, `PluginItemPolicy.java` (nhận diện `la_ban`), `messages_vi.yml`, `config.yml` (bảo vệ UUID chủ), `plugin.yml`.
- **Test:** `NicknameRulesTest` + mở rộng `CoreMenuLayoutTest`; tổng 61 test PASS.

### 2.2. PhongRpg
- **Mới:** `RaceCatalog` (7 chủng tộc độc lập có chỉ số khác biệt), `RaceGui` (54 ô, 7 vị trí chọn tộc), `RaceCatalogTest`.
- **Sửa:** `RpgProfile` thêm trường `race` lưu JSON; `RpgService` có `raceTypeOf/raceOf/selectRace` + áp modifier theo tộc; `RpgPlaceholders` `chung_toc` đọc hệ tộc mới; `PhongRpgPlugin` đăng ký `/race` (alias `toc,chontoc,tribe`); `HeroItems`/`HeroItemsLogic` khóa ô hotbar 9 (index 8) cho La Bàn Tây Du, tự đẩy vật phẩm thường ra ô an toàn, PDC bảo vệ.
- **Test:** 29 test PASS.

### 2.3. Các module khác
- **PhongSkills / PhongBoss / PhongWorld / PhongNpc / PhongCraft / PhongEconomy / PhongBot / PhongOps:** bỏ phủ kính kín 54 ô ở các GUI chính (`SkillGui`, `BossGui`, `WorldHubGui`, `NpcGui`, `CraftStationGui`, `MarketGui`, `MailGui`, `AskGui`, `ConfirmGui`); `PhongOpsPlugin` chống trùng cảnh báo khi `PhongBot` gửi; `PhongBotEngine` hỗ trợ cấu hình `ai.endpoint`, `/ask` có tiền tố `BotHelper`; FAQ cập nhật lệnh mới.
- **PhongGuard:** build lại `2.0.0` bằng Java 25, sửa classpath build script `SCRIPTS\p23_4e_build_guard.ps1` (bổ sung `grimac`, `PhongCore`, đồng bộ tên jar `2.0.0`), `RunGuardTests` PASS 2; SHA-256 `49d42715452f1924db0500e89c6336704f83a7d248b6d666a4023ae8bde23baa`.

### 2.4. Cấu hình staging & bản đồ
- `Multiverse-Core/config.yml`: `first-spawn-override: true`, `first-spawn-location: e:world_hub:-6,111,0:0:0`, `enable-join-destination: true`, `join-destination: 'e:world_hub:-6,111,0:0:0'` (đúng cú pháp `ExactDestination` id `e` của Multiverse 5.9, hết lỗi `Invalid destination id: world_hub`).
- `AuthMe/config.yml`: `displayOtherAccounts: false`, `useWelcomeMessage: false`; `AuthMe/spawn.yml`: `world_hub`, `-6, 111, 0`, yaw/pitch 0.
- `Essentials/config.yml`: `spawnpoint: none`, `spawn-join-listener-priority: lowest`, `respawn-listener-priority: lowest`.
- `world_hub`: bản trước P36 trên staging bị trống hoàn toàn (chunk chưa load khi dựng `build_hub` cũ). Đã dựng lại đầy đủ `build_hub` + `build_hub_v2` trên bản sao cô lập (sau `forceload` 160 chunk), xác minh 160 chunk có khối (nền `smooth_quartz`/`polished_diorite`/`gold_block`, lối đỏ, đèn lồng, công trình `mcs`/`panda_temple`), sao lưu bản cũ `BACKUPS\HANDOVER_INTAKE_20261227\PRE\P36_PRE\world_hub_PRE`, sao chép 4 file region đã dựng sang `STAGING\P27_TEST_READY\world_hub\region`. Bot đứng vững tại `(-6, 111, 0)` trong `world_hub`.
- `WorldGuard`: giữ `tntd_spawn` safe (`pvp: deny`, `invincible: allow`), các đảo PvP đã mở (`pvp: allow`, bỏ `invincible: allow`/`item-drop: deny` từ trước P36).
- `DeluxeMenus/gui_menus/tntd_frame.yml` cập nhật "29 tướng"; `server.properties` sạch lỗi BOM cuối file, cập nhật SHA-1/resource-pack-id; `commands.yml` thêm alias `mail`, `worth`, `enchants`.
- `PhongBot/config.yml` cập nhật FAQ; `SuperEnchants/enchants/armor_pierce.yml` viết lại mô tả khớp cơ chế 4%/cấp tối đa 16% cấp 4.

### 2.5. Resource Pack
- Thêm asset La Bàn Tây Du: `assets/tntd/items/la_ban_tay_du.json`, `models/item/la_ban_tay_du.json`, texture 64×64 `textures/item/la_ban_tay_du.png`.
- Chạy `p34_repack_pack.py` + `validate_pack.py`: **PASS 433 entries**, `pack_format 75`, namespace `tntd`, 0 đè vanilla; kích thước `552353` bytes; SHA-256 `8a127da922aa023ba18a11de26f5128f619b44142b6b97ee62c965951c38e498`; SHA-1 `eca5d6e63c04858f365e977685ba4368f172d592`; `pack_uuid 60134fee-1394-5249-9ef8-f08fb54df685`. Đã đồng bộ `STAGING\P27_TEST_READY\plugins\PhongOps\resourcepack\tntd_resourcepack.zip`, `STAGING\P27_TEST_READY\PACK_DIST\tntd_pack_full.zip` (và lite), `RELEASES\P28_STAGING_READY\tntd_pack_full.zip` (và lite), `RELEASES\P27_STAGING_READY`.

---

## 3. XÂY DỰNG, KIỂM THỬ VÀ BẰNG CHỨNG

### 3.1. Unit tests (offline Gradle)
Tổng **70 file suite / 251 test** (theo XML mới nhất trong `PROJECTS\*\build\test-results\test`), **0 failure, 0 error**:
- PhongCore: 61 test (trong đó `ItemCodec`/API 20, Core 41 gồm `NicknameRulesTest` 4, `CoreMenuLayoutTest` 1).
- PhongRpg: 29 test (gồm `RaceCatalogTest` 4).
- PhongSkills: 23; PhongEconomy: 34; PhongCraft: 17; PhongWorld: 23; PhongBoss: 12; PhongNpc: 3; PhongOps: 12; PhongBot: 33.
- `lint_lang.py`: **PASS** — 0 bold mặc định `§l`/`&l` trong `src/main`.
- `validate_pack.py`: **PASS** — 433 entries, pack_format 75, 0 vanilla override.
- `PhongGuard`: `RunGuardTests` **PASS 2** (compile javac Java 25, cp có `PhongCore-2.0.0.jar`, GrimAC, paper-api, server libs, PlaceholderAPI).

### 3.2. JAR và SHA-256 (đã triển khai staging + `RELEASES\P28_STAGING_READY`)
| JAR | SHA-256 |
|---|---|
| `PhongCore-2.0.0.jar` | `1924093b5f47ffffd8a75f85fc6f3f5213904e86caf93ccd25e366698de86af1` |
| `PhongRpg-2.0.0.jar` | `b803a7955fb5b3ae03915d22fa48c7618c3f25d564e7b2fc84ec0c5c9a454fca` |
| `PhongSkills-1.0.0.jar` | `b83629b590fbce7a06ca15375ce4562f6b4923ff3b4f2fe424c953dbb82aa3f1` |
| `PhongEconomy-1.0.0.jar` | `e364dddf85b737dafb1998826e051e642166c9942b943e4393a0c89983627bd3` |
| `PhongCraft-1.0.0.jar` | `d93d4059e572f9d18331e59f6e879311b079f393a75ab6df97eae290c27ee0b1` |
| `PhongWorld-1.0.0.jar` | `23631a1cbd27153c3b7a36185d0191d4ec73ad6e2e85f821eb6ca1ebe2c47ca8` |
| `PhongBoss-1.0.0.jar` | `49fc424822f26a6c3a980068a76927a8be8f72f33063a5157ce2befe6c09d03a` |
| `PhongNpc-1.0.0.jar` | `e945dc95b4236d434b80aacce559b98382a668571e0974ee5a38b7c6b26f8ea8` |
| `PhongOps-1.0.0.jar` | `5bb3243d58bd530cc6698f2adae95a46a604faf9e9b7cd9b65c039bf11612f22` |
| `PhongBot-1.0.0.jar` | `90201999d7e5a2a902e8abebd8f573e33ec40779bc2211c7307f509260c35efe` |
| `PhongGuard-2.0.0.jar` | `49d42715452f1924db0500e89c6336704f83a7d248b6d666a4023ae8bde23baa` |

> Lưu ý: `SHA256SUMS.txt` staging đã làm mới gồm đủ 11 JAR (có `PhongGuard-2.0.0.jar`), release P28 gồm 10 JAR core/rpg (PhongGuard build riêng tại `SERVER_PAPER\build\PhongGuard-2.0.0.jar`).

### 3.3. Smoke test cô lập (bản sao `STAGING\P36_SMOKE_TEST`, cổng 25579, đã xóa sau kiểm thử)
- `p24_p36_smoke_20261227-070059.log`: BOOTED True, EXIT 0, 37 plugin Bukkit + 7 Paper plugin nạp OK; `phongadmin status`, `tntd actions`, `tntdguard status/lockdown on/off`, `phongadmin world integrity` OK; `Loaded 24 custom enchant(s)`; `WorldIntegrity OK: difficulty=2 và tntd_spawn đủ cờ`.
- `p24_p36_bot_20261227-070638.log`: bot đăng ký/đăng nhập, mở `/tntd`, `/profile`, `/rank`, `/race`, `/race Yeu`, `/nickname set Tiểu Bảo`, chặn `Admin`, `/enchants`, `/stats`, `/settings`, `/help`, `/ask tu vi`, `/hero Tôn Ngộ Không`; DB lưu nickname `Tiểu Bảo`, `race YEU`, hero `Tôn Ngộ Không`, `player_settings` 1 dòng.
- `p24_p36_gui_20261227-071101.log`: click lần lượt các ô `/tntd` mở đúng Hồ sơ / Bảng Rank / Chọn Tộc / Biệt danh / Thư viện phù chú / Hướng dẫn / Trợ lý; `TNTD_WINDOW` 54 ô, `glass=0`, 21 nút.
- `p24_p36_compass_20261227-071711.log`: hotbar ô 1–4 là 4 kỹ năng `Tôn Ngộ Không`, ô 5 vũ khí, ô 9 `compass`; chuột phải La Bàn mở `Thiếu Niên Tây Du` PASS; sidebar đủ 14 dòng thực tế; `tntdguard lockdown on` chặn `NewStranger99` (`[TNTD] Máy chủ đang LOCKDOWN — chỉ tài khoản đã biết được vào.`), `off` mở lại.
- `p24_p36_hub_20261227-075023.log` / `p24_p36_hub2_20261227-075414.log`: sau khi sửa Multiverse `e:world_hub:-6,111,0:0:0` và AuthMe/Essentials, bot login spawn đúng `world_hub` `(-6, 111, 0)`, ổn định ≥3s, sidebar `Khu vực: Trung Tâm`, chào mừng banner 1 lần, 0 `[PhongAuth]` trùng, 0 danh sách tài khoản (`Bạn sở hữu...`), 0 cảnh báo `Invalid destination`.
- `p24_p36_hubdiag_20261227-081544.log` / `p24_p36_hubbuild_20261227-082201.log` / `p24_p36_hubcheck_20261227-082718.log`: phát hiện `world_hub` staging trống; forceload 160 chunk, chạy `build_hub` + `build_hub_v2`, xác minh khối nền đúng (`(-6,0)` y109–110 `polished_diorite`, y111 `stone_bricks`; `(-12,22)` `smooth_quartz`/`purpur_block`/`cherry_leaves`), đồng bộ 4 file region sang staging; bot đứng `y=111` không rơi.
- `p24_p36_final_20261227-083532.log`: sau đồng bộ hub + patch Essentials, boot sạch `Done (40.363s)`, 0 ERROR/SEVERE/Invalid destination (chỉ 1 WARN GeoLite AuthMe không bắt buộc), bot login `P36VerifyBot` `(-6.0, 111.0, 0.0)` ổn định 3 giây, sidebar `Khu vực: Trung Tâm`, `SB_HAS_HUB=true`, `WELCOME_BANNER_COUNT=1`, `AUTHME_WELCOME_COUNT=0`, `OTHER_ACCOUNTS_COUNT=0`, EXIT 0.

---

## 4. LƯU Ý VẬN HÀNH & ĐIỀU KIỆN CHƯA ĐẠT

1. **Server live chưa được restart:** tiến trình live trong `STAGING\P27_TEST_READY` (cổng 25578) đã dừng lúc `07:26:54` (không do phiên này kill); hiện không có tiến trình java nào chạy. Chủ dự án cần khởi động lại server staging để nạp JAR/config/world_hub mới.
2. **Chưa có ảnh/clip client 1.21.11:** đánh giá vẫn giữ mức thực tế **2/100**, không tuyên bố 100/100; cần chủ chạy `RUN_TEST_INSTRUCTIONS.md` trong instance Prism `1.21.11(1)` và gửi ảnh/clip.
3. **Còn các hạn chế / cảnh báo không chặn boot:**
   - `AuthMe` tải GeoLite2 lỗi mạng nội bộ (`GeoLite2-Country.mmdb` thiếu) — không ảnh hưởng login/register.
   - `SuperEnchants` in `Failed to save default enchant: piercing` khi khởi động — không ảnh hưởng 24 phù chú tùy chỉnh.
   - `DeluxeMenus` cảnh báo thiếu NMS hook cho `nbt_int/nbt_string` — chỉ áp dụng cho các item option nâng cao chưa dùng trong menu chính.
   - `GrimAC` cảnh báo listener `FlagEvent` deprecated trong `PhongGuard` — vẫn chạy, chỉ ảnh hưởng hiệu năng nhẹ nếu nhiều cờ.
   - `BlueMap` thiếu tài nguyên render (chưa bật accept-download) — bản đồ web 3D chưa sinh tile thật.
4. **Chưa triển khai/kiểm chứng đầy đủ:** ClearLag riêng, ViaVersion, DiscordSRV thật (thiếu token), playtest 20–30 bot, kiểm thử 2 client trade/market/friendly-fire, 30 ngày Beta whitelist. Không đánh dấu đạt cho các mục này.

---

## 5. FILE SAO LƯU & THAY ĐỔI CẦN BIẾT
- Sao lưu trước P36: `BACKUPS\HANDOVER_INTAKE_20261227\PRE\P36_PRE` (gồm `config/paper-global.yml`, `server.properties`, `commands.yml`, các `plugins/*/config.yml`, `AuthMe/spawn.yml`, `Essentials/config.yml`, `Multiverse-Core/config.yml`, `WorldGuard/worlds/**/regions.yml`, `SuperEnchants/enchants/armor_pierce.yml`, và `world_hub_PRE/`), cùng `SOURCE_PRE_P36.zip` (209 file source).
- Source thay đổi trong `PROJECTS` (chưa commit git): 32 file sửa + 12 file mới cho PhongCore/PhongRpg/...; `SCRIPTS\p23_4e_build_guard.ps1` đã sửa param và tên jar `2.0.0`.
- Tài liệu này: `DOCUMENTATION\13_REPORTS\P36_DAI_TU_GUI_HUB_V2_20261227.md`.
