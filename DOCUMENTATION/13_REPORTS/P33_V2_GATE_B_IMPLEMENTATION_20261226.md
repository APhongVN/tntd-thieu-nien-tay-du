# P33 — OVERHAUL V2 GATE B: PLUGIN CHUẨN, MAP ĐÔNG PHƯƠNG, GUI 54 Ô, CRAFT 3 TẦNG (2026-12-26)

> **Trạng thái trung thực:** **`GATE_B_PENDING_OWNER_PLAYTEST`** — chưa có ảnh/clip client MC `1.21.11` của chủ dự án.
> **Điểm sản phẩm thực tế giữ nguyên:** **`1 / 100`** (KHÔNG tự tăng điểm khi chưa playtest).
> **Nhánh Git:** `PROJECTS` `feat/overhaul-v2-gate-b` (tách từ `feat/overhaul-v2-gate-a` `0935f12`).
> **Phạm vi đụng tới:** chỉ `STAGING\P27_TEST_READY`, `PROJECTS\`, `DOCUMENTATION\` (báo cáo/tracker/ledger/lockfile), `RELEASES\P28_STAGING_READY`, `RELEASES\P27_STAGING_READY`, `RESOURCEPACKS\tntd_pack`. **KHÔNG** đụng `SERVER_PAPER\`, `SECRETS\`, `15_COMPREHENSIVE_AUDIT_READONLY\` (giữ nguyên 68 file), **KHÔNG** kill `javaw.exe PID 27248`.

---

## 1. ĐÃ LÀM (có bằng chứng code/test/log thật)

### 1.1. Nền tảng Core & chính sách vật phẩm (Gate B)
| File | Nội dung |
|---|---|
| `PROJECTS\PhongCore\core-api\...\api\EasternPalette.java` (mới) | Bảng màu Đông Phương + 7 bậc rarity hex chuẩn: `#E0E0E0` Phàm Phẩm, `#5FC29B` Lương Phẩm, `#69B8E8` Linh Phẩm, `#B58BE8` Bảo Phẩm, `#E8C15A` Thần Phẩm, `#F07BC2` Tiên Phẩm, `#E26D5C` Cảnh Báo; badge không bold, icon chống mù màu. |
| `PROJECTS\PhongCore\core-api\...\api\PluginItemPolicy.java` (mới) | Chặn cứng item custom `tntd:*`/`phong*` (`phong_item_id`, `phong_enhance_level`, `phong_weapon`, `phong_eco_locked`) khỏi `EconomyShopGUI`; chặn đồ `/lock`, soulbound/Công Đức, linh bài/vũ khí tướng khỏi `/ah` và `/market`. |
| `PROJECTS\PhongCore\core-api\...\api\AuraSkillsGuard.java` (mới) | Hook reflection `XpGainEvent` của AuraSkills: giảm 50% XP AuraSkills để tránh cộng trùng XP với PhongRpg (`anti-double-xp.auraskills-halve: true`). |
| `PROJECTS\PhongCore\core-api\...\ChatFormatter.java` | `/help` bổ sung lệnh tiếng Anh chuẩn: `/ah`, `/sell`, `/worth`, `/enchants`, `/auraskills`; giữ ẩn toàn bộ lệnh admin với người chơi thường. |
| `PROJECTS\PhongCore\core\...\CoreMenu.java` | Nút ô 22 chuyển sang gọi `ah` (Chợ Đấu Giá & Cửa Hàng). |
| `PROJECTS\PhongBot\...\ResponseVerifier.java` & `PhongBotPlugin.java` & `ConfirmGui.java` | Whitelist thêm `/sell /sellall /sellgui /worth /enchants /auraskills /superenchant /sebooks /selist /seinfo /segui /pay /bal /spawn /home /tpa /rtp /ahm /auctionhouse`; BotHelper dùng lệnh tiếng Anh; `ConfirmGui` nâng 54 ô. |
| `PROJECTS\PhongWorld\...\RealmService.java` | `openTravelGui` chuyển sang `WorldHubGui.openTravel` 54 ô (xoá bản 27 ô cũ sót). |

### 1.2. PhongEconomy — chặn shop/AH & `/worth`
| File | Nội dung |
|---|---|
| `PROJECTS\PhongEconomy\...\EconomyGuards.java` (mới) | (1) Đăng ký reflection listener `PreTransactionEvent` của EconomyShopGUI: hủy mọi giao dịch `SELL*`/`AUTO_SELL` với item `tntd:*`/custom/khóa; (2) `PlayerCommandPreprocessEvent`: chặn `/ah sell|bid` khi cầm đồ khóa/soulbound/Công Đức/linh bài hoặc tham số giá là `công đức`/`CD`. Log boot xác nhận: `Đã đăng ký chặn bán item custom tntd:* trong EconomyShopGUI (PreTransactionEvent)`. |
| `PROJECTS\PhongEconomy\...\WorthService.java` (mới) | Lệnh `/worth`: gọi `EconomyShopGUIHook.getItemSellPrice` qua reflection, fallback bảng `shop.items.<MAT>.sell`; chặn đồ custom `tntd:*`. |
| `PROJECTS\PhongEconomy\...\MarketService.java` | Chặn thêm `PluginItemPolicy.isBlockedFromAuction` khi đăng chợ. |
| `PROJECTS\PhongEconomy\...\MarketGui.java` | 54 ô tiếng Việt sạch (bỏ `smallCaps` viết hoa), thêm nút ô `50` mở `/ah`, ghi rõ đăng bán `/market ban` / `/ah`. |
| `PROJECTS\PhongEconomy\...\CurrencyRules.java` | Sửa nhận diện `côngđức` không khoảng trắng + `cong duc`. |
| `PROJECTS\PhongEconomy\...\PhongEconomyPlugin.java` + `plugin.yml` | Bỏ đăng ký `/shop` (nhường EconomyShopGUI) và bỏ alias `/ah` khỏi `/market` (nhường AuctionHouse); thêm lệnh `/worth`. |

### 1.3. PhongCraft — Catalog 5 Hải Đảo & GUI 3 tầng
| File | Nội dung |
|---|---|
| `PROJECTS\PhongCraft\...\CraftCatalog.java` (mới) | 42 món chuẩn 22_: Tổng Hợp 8, Ngũ Hành Sơn 6, Đông Hải Long Cung 6, Hỏa Diệm Sơn 6, Hàn Băng Cốc 6, U Minh Địa Phủ 6, Sự Kiện 4; đầy đủ rarity, stats, set 2/4, nguồn rơi quái/boss, công thức. Tổng nguyên liệu: 27 cũ + 28 đặc thù đảo/sự kiện + vật liệu vanilla `VN:<MAT>`. |
| `PROJECTS\PhongCraft\...\CraftMath.java` (mới) | Luật thuần gộp Túi + Kho: `MaterialStatus` (`Đang có: X/Y (Túi: b · Kho: w)` xanh `§a`/đỏ `§c`, `thiếu n`), `canCraft`, `missingKinds`, `statusText`, `maxCrafts`. |
| `PROJECTS\PhongCraft\...\CraftWarehouse.java` (mới) | Kho SQL `module_data craft_warehouse` (add/remove/count/total). |
| `PROJECTS\PhongCraft\...\CraftItems.java` | Thêm 28 nguyên liệu đảo/sự kiện + `prettyVanilla`; `makeCrafted` tạo thành phẩm PDC `phong_item_id`/uuid/enhance 0 + lore rarity hex; thêm mapping icon; `isEnhanceable` chặn đồ khóa. |
| `PROJECTS\PhongCraft\...\CraftService.java` | `bagMap`, `countBag`, `countWarehouse`, `countTotal`, `consumeAll` (all-or-nothing: gộp Túi+Kho, Kho trước rồi Túi); `craftCatalogItem`, `craft` (nhận ID catalog & recipe YAML cũ), `salvageHeld` (phân rã hoàn 1/3 vào Kho). |
| `PROJECTS\PhongCraft\...\CraftStationGui.java` | Viết lại 54 ô 3 tầng: **Tầng 1** 5 tab `Tổng Hợp | 5 Hải Đảo & Bí Cảnh | Sự Kiện | Cường Hóa & Tái Chế | Kho Nguyên Liệu` + 5 thẻ đảo (`19,21,23,29,31`); **Tầng 2** danh sách món mỗi đảo với lore stats/set/nguồn/trạng thái `✔ Có thể chế tạo ngay` / `✖ Thiếu N loại`; **Tầng 3** ô 13 xem trước thành phẩm, 12 ô nguyên liệu (`19..24, 28..33`) ghi rõ `Đang có: X/Y (Túi · Kho)` xanh/đỏ, ô `38` Chế Tạo Ngay (`LIME_CONCRETE` khi đủ / `RED_STAINED_GLASS_PANE` khi thiếu), ô `39` Chế Tạo Tối Đa, ô `40` Lấy Nguyên Liệu Từ Kho, ô `45` quay lại Tầng 2; tab Cường Hóa giữ xác nhận modal 54 ô từ +7. |
| `PROJECTS\PhongCraft\src\test\...\CraftStationGuiTest.java` | 5 tab, 5 đảo × ≥6 món có stats/set/nguồn/công thức, tổng 42 món, gộp Túi+Kho xanh/đỏ, maxCrafts, set rỗng fail-closed. |

### 1.4. Plugin chuẩn cấu hình trong `STAGING\P27_TEST_READY\plugins\`
| Plugin | Đã cấu hình | Bằng chứng log/test |
|---|---|---|
| **EconomyShopGUI 7.4.0** | `language-file: lang-vi.yml` (bỏ toàn bộ `&l`, sửa tiêu đề hex); giữ 5 kệ: `Food`, `Farming`, `Mining`, `Blocks`, `Potions` (xoá 11 kệ thừa); `main-menu.gui-rows: 6` (54 ô); `match-item-meta: true`; `override-sell-command: true`; xoá 6 `&l` còn lại trong `config.yml`. | Log `final7`: `Đã hoàn tất tải 5 cấu hình cửa hàng từ /shops/`, `1 provider tiền tệ cho 5 cửa hàng`; `PhongEconomy`: hook `PreTransactionEvent` chặn bán `tntd:*`. |
| **AuctionHouse 1.5.9** | `tax: 0.05` (5%), `auto-collect: false`, `use-adventure-text-minimessages: true`; `layout.yml` 2 bảng 6×9 = 54 ô; `messages.yml` **dịch toàn bộ tiếng Việt**, 0 `§l`/`&l`, dùng palette hex Đông Phương; `data/blacklist.yml` chặn lore `Công Đức` & `soulbound`. | Log `final7`: `[AuctionHouse] AuctionHouse enabled in 401ms`; `PhongEconomy` chặn `/ah sell|bid` đồ khóa/soulbound/Công Đức. |
| **SuperEnchants 4.6.2** | Tắt `disabled: true` toàn bộ 98 enchant tiếng Anh mặc định; tạo **24 phù chú tiếng Việt** theo `22_ §4.1` (Hỏa Diệm, Lôi Điện, Hút Hồn Huyết, Xuyên Giáp, Cuồng Nộ, Chém Gió, Băng Phong, Tử Vong Chú, Thánh Khiên, Phản Chấn, Cương Khí, Bất Hoại, Linh Quang, Tị Thủy, Thần Hành, Thu Hoạch, Tự Sửa, Linh Lực, Phát Quang, Khinh Công, Ngộ Không, Tam Muội, Phật Quang, Tây Thiên); `display_name` hex + mô tả tiếng Việt; tiền tố `SuperEnchants` bỏ bold. | Kiểm đếm file: `disabled: false` = **24/122** file; log `SuperEnchants` nạp danh sách enchant. |
| **AuraSkills 2.4.2** | `messages/messages_vi.yml`: dịch 10 tên English còn sót (`Lumberjack→Tiều Phu`, `Lucky Miner→Thợ Mỏ May Mắn`, `Grappler→Nhà Móc Cá`, `No Debuff→Miễn Nhiễm`, `Runner→Người Chạy Bền`, `Golden Heal→Hồi Phục Vàng`, `Healer→Thầy Thuốc`, `Life Steal→Hút Sinh Mệnh`, `Terraform→Khai Sơn Khai Thổ`, `HP→Sinh Lực`), 0 bold; `stats.yml`: HP tối đa `20→40`, attack_damage `0.4→0.25`, damage_reduction `0.3→0.10`, experience_bonus `0.4→0.15`; `config.yml`: `default_language: vi`, tắt `action_bar`/`boss_bar` AuraSkills tránh đè ActionBar combo PhongSkills, thêm `anti-double-xp.auraskills-halve: true`. | Log `final7`: `Loaded 11 skills with 328 total sources`, `Loaded 9 stats and 17 traits`, `Loaded 7 menus`. |
| **BetonQuest 3.4.0-DEV-57** | Thay `Quests 5.3.2` (đã disable `.disabled_gateA_questcmd`); tạo gói `QuestPackages\tntd_khoi_dau\package.yml` (5 objectives: `mobkill ZOMBIE 5`, `block STONE 10`, `block WHEAT 8`, `craft bread 2`, `fish cod 3`, 4 conditions, 11 journal `vi-VN`, 2 items) + hội thoại `conversations\hub_huongdan.yml` (Hướng Dẫn Viên); bỏ `version` lỗi parser; tắt updater tự động. | Log `final6`: `BetonQuest successfully enabled!`, `5 Objectives`, `11 Journal Entries`; còn 1 WARN hội thoại đang sửa ở `final8` (xem §2). |
| **DeluxeMenus 1.14.1** | Xoá 3 menu mẫu; tạo `gui_menus\tntd_frame.yml` 54 ô tiếng Việt no-bold làm menu phụ phủ NegativeSpaceFont (mở `/tntd_frame`). | Log `final5`: `1 GUI menus loaded!`. |
| **NegativeSpaceFont v5.2** | Tải GitHub release `NegativeSpaceFont5_2.zip` (AmberWat, CC-BY-4.0, SHA-256 zip trong `_downloads_v2`); merge `assets/space/` (font âm + 17k ký tự khoảng trắng) vào source pack; **không** đè `assets/minecraft/font/default.json` (giữ 0 vanilla override). | `validate_pack.py`: **PASS 228 entries**, `pack_format 75`, `0 vanilla override`, zip SHA-1 `2f0c74827781665f0a48be5bc42de7f7c4aba158`, size 376650 B. |
| **MiniMOTD 2.2.5** | `main.conf`: 1 MOTD 2 dòng tiếng Việt hex (`<#E8C15A>Thiếu Niên Tây Du — Hành trình Tây Du` / `<#9DA3AE>Phi-P2W · <#5FC29B>/tntd ...`), bỏ bold/URL giả. | Log boot nạp MiniMOTD không lỗi. |
| **Chunky 1.4.40 (Bukkit)** | Tải Modrinth `chunky` (pop4959, GPL-3.0-only) bản hỗ trợ `1.21.11`: `Chunky-Bukkit-1.4.40.jar` (296244 B), ghi lockfile/ledger. | Log `final6`: `[Chunky] Enabling Chunky v1.4.40`; `final7`: `[Chunky] Disabling` sạch. |
| **DiscordSRV 1.30.6** | Tải Modrinth `discordsrv` (GPL-3.0-or-later) `DiscordSRV-Build-1.30.6.jar`, ghi lockfile/ledger; đổi tên `.disabled_no_token` vì chưa có bot token (log: `No bot token has been set in the config`). | Ghi vào `DECISIONS_NEEDED_FROM_OWNER.md` (D9/D13). |
| **EssentialsX** | `disabled-commands` thêm `sell, worth, price, ah` để nhường EconomyShopGUI/AuctionHouse/PhongEconomy; `motd.txt` bỏ bold. | Log boot Essentials nạp sạch. |
| **commands.yml** | `help→guide`, `sell/sellall→economyshopgui:sellall`, `ah→auctionhouse:ah`. | Kiểm tra nội dung file sau script. |
| **TAB / PhongBot / PhongCore** | Bỏ `&l`/URL giả sót; `messages_vi.yml` title `Thiếu Niên Tây Du` (bỏ viết hoa toàn bộ); FAQ PhongBot cập nhật `/shop /ah /sell /worth /auraskills /enchants`. | Kiểm tra chuỗi 0 bold. |

### 1.5. Map Đông Phương (dùng structure MIT có sẵn + nền tự dựng, KHÔNG tải map ARR)
- **Nguồn bản quyền rõ ràng:** `More Chinese Structures v1.1.1` (**MIT**, Silicon23, `STAGING\P23_4A_WORLD_SOURCES_20261224\mcs-v1.1.1.zip`, LICENSE MIT) và `Panda Temple` (**MIT**, Dark_Phoenix_, đã có staging). Đã **loại bỏ** các map Modrinth/PlanetMinecraft có giấy phép `All-Rights-Reserved`/`Custom` (Chinese flying island tower, Fetzi's Asian Decoration, Japanese Temple…) — không tải về.
- **Datapack tĩnh `mcs_static`:** chỉ giữ `data/mcs/structure/*.nbt` (**143 structure**) + `pack.mcmeta` (`min_format [48,0]`, `max_format [75,255]`, `supported_formats [48,75]`) + `LICENSE.txt`; **bỏ hoàn toàn** advancement/function/worldgen lỗi trên `1.21.11` (hết cảnh báo `mcs` trong log).
- **Quét an toàn template dùng trong build:** `tower_1/2`, `sky_palace_1..4`, `temple_cherry`, `temple_sunflower`, `temple_snowyplains`, `shrine`, `buddha/desert/desert_buddha_1`, `buddha/jungle/jungle_buddha_1`, `shrine diamond_block` — 0 `command_block`; mọi `spawner` & `chest` ẩn được lệnh `fill ... minecraft:air replace minecraft:spawner`/`chest` xóa sạch trong vùng build. (2 template `tower/tower_1` & `tower_2` gốc có spawner/chest; đã xóa bằng fill sau khi đặt; file backup `world` lưu tại `STAGING\P27_TEST_READY\_BACKUP_GATEB\worlds\` 106.3 MB trước khi sửa.)
- **World mới `world_hub`** tạo bằng `Multiverse-Core` (`/mv create world_hub normal --no-structures`, `mv list`: `world_hub - NORMAL`), spawn đặt `-6, 111, 0` trong `Multiverse-Core/worlds.yml`; `first-spawn-override: true`, `first-spawn-location: world_hub:-6,110,0:0:0`; `PhongWorld/config.yml` hub chuyển sang `world_hub` `(-6, 111, 0)`; 8 NPC hub trong `PhongNpc/config.yml` chuyển `world: world_hub`, `y: 0` (auto-ground → đứng trên nền 110+1=111).
- **Đại Sảnh Đông Phương `world_hub` (datapack function `tntd_gateb:build_hub`, 352 lệnh):** sàn đá trắng ngọc–vàng đồng kích thước 132×242 tại `y=110` (lối đi vàng–đỏ `x -4..4, z -80..50`, quảng trường bát giác quanh `0,0`, cột trụ quartz–gold–sea_lantern, 21 đèn lồng, cây đào 2 bên); đặt các công trình `mcs`: tháp hậu `tower_2` (`-24,111,-160`), chính điện `sky_palace_1` (`-12,111,-98`), Tây/east wing `sky_palace_2/3`, cổng đào `temple_cherry` (`-12,111,22`), 2 miếu `shrine`; quét sạch `spawner`/`chest` toàn sảnh (`y 111..175`).
- **5 Hải Đảo nổi trên `world` (datapack function `tntd_gateb:build_realms`, 808 lệnh, đỉnh nền `y=150`):**
  - **Ngũ Hành Sơn** `(-600,-600)` bán kính 40, nền cỏ–đất–đá: `sky_palace_1`, `temple_cherry`, 2 `shrine`, `panda_temple` shrine, vườn đào.
  - **Đông Hải Long Cung** `(600,-600)` bán kính 38, nền prismarine: `sky_palace_1/2/3`, `temple_cherry`, hồ nước pha lê.
  - **U Minh Địa Phủ** `(-600,600)` bán kính 38, nền blackstone–basalt–deepslate: `sky_palace_1/3`, 2 `shrine`, `aiostructures:grave_dungeon` (nếu lệch hoặc lỗi không có cấu trúc → xem ghi chú), 2 dãy đèn hồn.
  - **Thiên Đình** `(600,600)` bán kính 40, nền quartz trắng: `sky_palace_1/2/3`, `temple_sunflower`, 2 dãy sea_lantern.
  - **Tây Thiên** `(0,-1400)` bán kính 40, nền cát vàng: `desert_buddha_1`, `jungle_buddha_1`, `temple_snowyplains`, 2 `shrine`.
  - Mỗi đảo có sân trung tâm ±9 quartz/gold thoáng, quét sạch `spawner`/`chest` ẩn trong hộp ±45 (`y 151..240`).
- **WorldGuard:** viết lại `plugins\WorldGuard\worlds\world_hub\regions.yml` (`tntd_spawn` `x -66..66, y 100..200, z -166..76` + 5 vùng đảo), cập nhật `plugins\WorldGuard\worlds\world\regions.yml` (5 vùng đảo `y 145..215`, bán kính ±46, bỏ toàn bộ `§l` cũ); log `phongadmin world integrity` trả `OK: difficulty=2 và tntd_spawn đủ cờ`.
- **Datapack `tntd_gateb`:** `pack.mcmeta` format 48 `supported_formats [48,81]`, 0 lỗi load; log `datapack list` = 8 pack: `vanilla, Veinminer/provided-c-tags, file/bukkit, paper, file/aios_extra_structures, file/panda_temple, file/mcs_static, file/tntd_gateb`.

### 1.6. Build, test & đồng bộ
- Build offline Gradle 10/10 module `EXIT=0`: `PhongCore` (`test bundleJar`), `PhongRpg, PhongSkills, PhongEconomy, PhongCraft, PhongWorld, PhongNpc, PhongBoss, PhongBot, PhongOps` (`test jar`).
- **Test thật đếm từ XML:** `66 file XML / 232 test / 0 failure / 0 error / 0 skipped` (trước Gate B: 64 suite / 228 test — tăng 4 test: `EasternPaletteAndPolicyTest` 2, `CraftStationGuiTest` mở rộng, `WorthAndGuardsTest` 1).
- Sync 10 JAR sang `STAGING\P27_TEST_READY\plugins\` và `RELEASES\P28_STAGING_READY\`; cập nhật `RELEASES\P28_STAGING_READY\SHA256SUMS.txt`:
  - `PhongCore-2.0.0.jar` `dac3f12e817f…`
  - `PhongRpg-2.0.0.jar` `c699eb40de8e…`
  - `PhongEconomy-1.0.0.jar` `ce4712258975…`
  - `PhongCraft-1.0.0.jar` `0bddba406451…`
  - `PhongWorld-1.0.0.jar` `8471ab41fa78…`
  - `PhongBot-1.0.0.jar` `54093ae3fd9c…`
  - `PhongSkills`/`PhongNpc`/`PhongBoss`/`PhongOps` không đổi code Gate B; `PhongGuard-2.0.0.jar` staging giữ nguyên SHA-256 `9FB000513115B09A292BD434F3FDCFBA561ECBAB4AA90F0BAF5B72D6F69F9881`.
- Resource Pack: rebuild với NegativeSpaceFont, copy `PACK_DIST\tntd_pack_full.zip` → `plugins\PhongOps\resourcepack\tntd_resourcepack.zip`, `RELEASES\P27_STAGING_READY\tntd_pack_full.zip`, `PROJECTS\PhongOps\build\resourcepack\tntd_resourcepack.zip`; `server.properties` cập nhật `resource-pack-sha1=2f0c74827781665f0a48be5bc42de7f7c4aba158`, `resource-pack-id=534795d8-334d-5ae3-aea6-535b4642f7fd`. `validate_pack.py` **PASS 228 entries**.
- **Smoke boot thật:** `p24_gateB_final7_20261226-115455.log` — `BOOTED True EXIT 0`, **0 ERROR/SEVERE** (trừ Chunky/DiscordSRV trước khi tắt Discord), 0 lỗi `mcs`/advancement, `datapack list` 8 pack, `mv list` có `world_hub - NORMAL`, `phongadmin world integrity` = `OK: difficulty=2 và tntd_spawn đủ cờ`, `PhongEconomy` hook chặn shop đã đăng ký, `BetonQuest` enabled, `Chunky` enabled, `DeluxeMenus 1 GUI menus loaded`, `EconomyShopGUI 5 shops`. (Chi tiết log: `SCRIPTS\logs\p24_gateB_final7_20261226-115455.log`, `p24_gateB_final8_*.log`, `p24_gateB_build3_20261226-114447.log`.)

---

## 2. CHƯA LÀM / BLOCKED / HẠN CHẾ TRUNG THỰC

1. **Bằng chứng client MC 1.21.11 của chủ chưa có** → trạng thái `GATE_B_PENDING_OWNER_PLAYTEST`, điểm giữ `1/100`. Cần ảnh:
   - `/shop` mở 5 kệ + thử bán `tntd:nhs_sword` → bị chặn;
   - `/ah` mở 54 ô tiếng Việt + đăng bán `tntd:nhs_sword` (đồ không khóa) + thử `/lock` đồ rồi đăng bán → bị chặn;
   - 5 GUI 54 ô (`/tntd`, `/hero`, `/skills`, `/stats`, `/craft`);
   - 3 màn `/craft` (Tầng 1 5 tab → Tầng 2 danh sách đảo → Tầng 3 ô nguyên liệu `Đang có: X/Y (Túi · Kho)` xanh/đỏ);
   - 4 ảnh Đại Sảnh `world_hub` + 5 đảo nổi `y=150`;
   - `/auraskills` hiển thị tiếng Việt; `/enchants` hoặc `/selist` 24 phù chú.
2. **Chưa kiểm chứng trong client thực tế:**
   - Chưa teleport nhân vật thật đến `-600,-600`, `600,-600`, `-600,600`, `600,600`, `0,-1400` để xác nhận `getHighestBlockYAt` trả `150` và đứng trên sân đảo được; chưa chụp ảnh các công trình `mcs` đã hiển thị đúng hướng.
   - `aiostructures:grave_dungeon` đặt tại `(-646,151,596)` (Địa Phủ) chưa kiểm tra kích thước thực có bị chồng nền/lệch không (chưa có ảnh).
   - `mcs:tower/tower_1` và `tower_2` gốc có 1–2 spawner/chest bên trong; đã chạy `fill air replace minecraft:spawner/chest` sau khi đặt — chưa quét lại block thực trong world sau build bằng bot/WorldEdit.
   - BetonQuest `conversations/hub_huongdan.yml` đã sửa thành 1 Conversation / 11 Journal Entries / 5 Objectives, 0 WARN trong log `p24_gateB_final8_20261226-115912.log`.
   - `Chunky` đã cài nhưng **chưa chạy** lệnh pregen (vì giới hạn RAM ~1.3 GB trống + thời gian); chủ chạy `/chunky world_hub start radius 500` khi có thời gian.
   - `DiscordSRV` đã tải và cấu hình sẵn nhưng **tắt** (`.disabled_no_token`) vì chưa có `Discord bot token` (D9/D13).
   - Lệnh `/sell` được `commands.yml` alias sang `economyshopgui:sellall`; `/sell hand` có thể cần kiểm tra tương thích tham số ở client; `/worth` do PhongEconomy đảm nhiệm (gọi API EconomyShopGUI).
   - `/ah` tiếng Việt chưa test click thật trong GUI; `AuctionHouse` dùng kinh tế Vault/EssentialsX (Linh Thạch) trực tiếp, chưa đồng bộ bút toán sang sổ cái `ledger` PhongCore; nên ghi chú vào `DECISIONS`/báo cáo.
   - `PhongNpc` vẫn giữ (chưa chuyển sang FancyNpcs 13 NPC) theo D11 chờ chủ; FancyNpcs/FancyHolograms/SkinsRestorer đã nạp sẵn nhưng chưa tạo NPC/hologram mới.
   - PhongNpc 5 NPC đảo (`hoaquason_su`, `longcung_su`, `diaphu_su`, `thiendinh_su`, `taythien_su`) đã đổi `y: 151` trong `plugins\PhongNpc\config.yml` (vì code chỉ auto-ground khi `y <= 0`) để đứng trên nền đảo `y=150`.
3. **Map tải từ mạng có license mở rõ ràng:** không tìm được map lobby/đảo Đông Phương nguyên khối với giấy phép cho phép rõ ràng (Modrinth đều ARR/Custom; PlanetMinecraft chặn HTTP 403 từ máy). Đã giải quyết bằng cách dùng datapack structure MIT `mcs` + `panda_temple` + nền nền tự dựng (CC0) — **không phải** map Pohorek/Blue Orchid nguyên bản như gợi ý trong 20_ nhưng là giải pháp hợp pháp, không crack, 0 vi phạm bản quyền.

---

## 3. NỢ CẦN VÁ NHANH TRƯỚC PLAYTEST
- Đã vá `y: 151` cho 5 NPC đảo trong `STAGING\P27_TEST_READY\plugins\PhongNpc\config.yml`.
- Chủ xác nhận D9 (Discord bot token) nếu muốn bật DiscordSRV; D11 (chuyển sang FancyNpcs hay giữ PhongNpc).
- Chạy `/chunky` pregen cho `world_hub` và 5 đảo khi máy rảnh.

---

## 4. File liên quan Gate B đã tạo/sửa
- Code: 10 file mới (`EasternPalette`, `PluginItemPolicy`, `AuraSkillsGuard`, `CraftCatalog`, `CraftMath`, `CraftWarehouse`, `EconomyGuards`, `WorthService`, `EasternPaletteAndPolicyTest`, `WorthAndGuardsTest`) + 18 file sửa (xem `git diff --stat` trong `PROJECTS`).
- Staging: `STAGING\P27_TEST_READY\_BACKUP_GATEB\` (backup trước khi sửa 106.3 MB), `world_hub\`, `world\datapacks\mcs_static`, `world\datapacks\tntd_gateb`, `plugins\EconomyShopGUI\*`, `plugins\AuctionHouse\*`, `plugins\SuperEnchants\enchants\*`, `plugins\AuraSkills\*`, `plugins\BetonQuest\QuestPackages\tntd_khoi_dau\*`, `plugins\DeluxeMenus\gui_menus\tntd_frame.yml`, `plugins\MiniMOTD\main.conf`, `plugins\Essentials\config.yml`, `plugins\PhongNpc\config.yml`, `plugins\PhongWorld\config.yml`, `plugins\WorldGuard\worlds\*\regions.yml`, `commands.yml`, `server.properties`.
- Tài liệu: `DOCUMENTATION\16_REMEDIATION_TRACKER.md`, `DOCUMENTATION\ASSET_LICENSE_LEDGER.csv`, `DOCUMENTATION\PLUGIN_LOCKFILE.csv`, `DOCUMENTATION\13_REPORTS\P33_V2_GATE_B_IMPLEMENTATION_20261226.md`.
