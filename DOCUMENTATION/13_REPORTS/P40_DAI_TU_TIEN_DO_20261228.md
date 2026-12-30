# P40–P41 — ĐẠI TU VISUAL & GAMEPLAY TIẾN ĐỘ (2026-12-28)

> Server kiểm chứng: `STAGING\P38_SMOKE_TEST` cổng `25579`, đồng bộ jar/config `P27_TEST_READY` & `RELEASES\P28_STAGING_READY`.
> Không tự nâng điểm: giữ **0/100** cho tới khi chủ dự án playtest trực tiếp.

## BẢNG TIẾN ĐỘ (CẬP NHẬT P42–P43)

| Lớp | Nội dung | Trạng thái | Bằng chứng |
|---|---|---|---|
| L0 | Ngôn ngữ thiết kế (palette tiên hiệp rực, 7 bậc hiếm hex, không bold/italic, `ColorSanitizer`, `lint_ui_text.py`) | ✅ Đã build & smoke | `lint_ui_text.py --strict` → `TOTAL_FINDINGS=0`; `p43_verify_out.txt` |
| L1 | Khung GUI chuẩn 6 hàng (viền kính đen gọn, AH/Shop 0 kính, điều hướng nhất quán) | ✅ Đã build & smoke | `p43_verify_out.txt` (`AH glass=0`, `SHOP glass=0`, `OVER_10_WORDS=0`) |
| L2 | **Sidebar, TAB & Chat**: Sidebar 7 dòng (`▸ NHÂN VẬT`, thanh `│`, bỏ STT/smallCaps); TAB pill badge `\uE105 [Phàm]`, header/footer mới; Chat toàn cục Adventure hover hồ sơ + click `/profile` (chặn double-chat `EssentialsXChat`); `MiniMOTD` + `server-icon.png` 64×64 | ✅ Đã build & smoke | `p43_verify_out.txt` (`CHAT_TEST count=1, hasHover=true, hasClick=true`); `p24_p43_verify2_20261228-202003.log` |
| L3 | **LoreComposer & 6 khuôn lore + Vũ khí/Kỹ năng/Item**: `wrapWords` ≤10 từ, `highlightSemantic`, `progressBar`, `ItemLoreBuilder` uỷ quyền `LoreComposer`; sửa lỗi reflection `HeroItems.lookupSkillSpec` (`HOTBAR[0..3]` hiện đủ `Dame:`/`Hồi Chiêu:`/`Mana`/`Mô Tả:` thực); sửa ngoặc kép `‹‹...››` | ✅ Đã build & smoke | `10/10` module Gradle `test` PASS; `p43_verify_out.txt` (`RAW_HEX_SEEN=0`, `SMALLCAPS_MIXED=0`, `BOLD_SEEN=0`, `BAD_COMBO_HITS=0`, `OWNER_LEAK_HITS=0`, `OVER_10_WORDS=0`) |
| L4.1–L4.3 | Shop, Hồ sơ (`/profile`), **Rank (`/rank`)**, **Chọn Tướng (`/hero`, `/heroshop`, `/stats` phân trang 21 ô + lọc vai trò + sửa đè ô `40`/`20`)**, **Tộc (`/race` 7 icon `race_*`)**, **Biệt danh (`/nickname` ô xem trước)**, **Đại Sảnh (`/tntd` 122 phù chú)** | ✅ Đã build & smoke | `p43_verify_out.txt` (20 GUI + trang 2 `/enchants` & `/hero` OK) |
| **L4.4** | **SuperEnchants 122/122 bộ** (đồng bộ 24 enchant Tây Du từ P27 → P38, đổi tên 4 enchant trùng); `EnchantLoreListener` thêm `InventoryOpenEvent` + `EntityPickupItemEvent` (6/6 sách test định dạng `──┤ Phù Chú ├──` ngay); `/enchants` 6 trang × 21 sách + lọc loại trang bị | ✅ Đã build & smoke | `p43_verify_out.txt` (`122 bộ`, `HOTBAR[5..7]`, `INV[9..11]` PASS) |
| **L4.5** | **AuctionHouse `messages.yml`**: chuyển 41 mục `lore:` dạng list YAML sang chuỗi `&n` chuẩn + đổi `&` → `§` (hết lỗi ngoặc `[...]` & rò mã `&`) | ✅ Đã smoke | `p43_verify_out.txt` (`AH[46]`, `AH[52]` sạch, `OVER_10_WORDS=0`) |
| **Pack** | `756/753 entries` (`full`/`lite`), thêm 7 icon `race_*`, 5 icon `realm_*`, `server-icon.png` 64×64; `integrity_check()` PASS (`0` lỗi JSON/PNG, `ledger_rows=177`) | ✅ Đã repack & validate | `sha1=4bdfd9f710c38ab4377636333058fcd258f2186c`, `pack_uuid=7c835739-0b6e-5e6d-bc0e-0435e1d6a914`, cổng `8126` |
| **L8** | Chống lag TPS (`RealmWorldService`, `RealmService`, `BossService`, `NpcService`), cứu rơi void `Y < 0` ở `world_hub`, tắt `AuthMe GeoLite2`, thêm `holograms: {}` cho `FancyHolograms` | ⚠️ Chờ soak 30–45p | `p24_p43_verify2_20261228-202003.log`: `spark tps` `*20.0, 15.15, 18.69, 19.72, 19.91` (CPU máy 98–99% khi boot, process chỉ 12–17%); `0` warning `GeoLite2`/`FancyHolograms` |

## ĐIỂM CÒN LƯU Ý (TRUNG THỰC)

- Đã đạt **6/6 chỉ số lỗi = `0`** trên smoke test P43 (`RAW_HEX_SEEN=0`, `SMALLCAPS_MIXED=0`, `BOLD_SEEN=0`, `BAD_COMBO_HITS=0`, `OWNER_LEAK_HITS=0`, `OVER_10_WORDS=0`).
- Các hạng mục chưa hoàn tất / cần xác nhận chủ dự án:
  - **M096**: chụp ảnh thật trong client Minecraft 1.21.11 (có nạp pack cổng `8126`) để duyệt độ nét `tntd_rank_badges`, `/rank`, `/enchants`, `/hero`.
  - **M081 / M097**: soak test 30–45 phút & stress test 10–20 bot khi máy rảnh CPU (đo lúc boot P43 CPU hệ thống 98–99% nên 10s đầu tụt thoáng `15.15` rồi hồi `*20.0`).
  - **M068**: `BlueMap/core.conf` đang `accept-download: false` (chờ chủ dự án duyệt chấp nhận tải file Mojang).
  - **M030 / M082**: cần chốt có tắt plugin trùng chức năng (`Veinminer`, `TimberReplant`, `FancyNpcs`, `DeluxeMenus`, `clearlaggg`).
  - **M076**: `GrimFlagListener.java` (nằm ở `SERVER_PAPER/src/main/java/vn/tntd/guard/`) vẫn dùng `FlagEvent` deprecated.
  - **M083**: còn `Spawn data: Value must be positive: 0`, `DeluxeMenus NMS hook`, `MineSkinClient no API key`.
  ---

## CẬP NHẬT ĐỢT P44 (2026-12-28 TỐI — SAU PLAYTEST THỰC TẾ)

- **Báo cáo nghiên cứu pháp lý & tải thật:**
  - [RESOURCE_PACK_RESEARCH.md](file:///C:/Users/ASUS/Desktop/TNTD_WORKSPACE/DOCUMENTATION/REPORTS/RESOURCE_PACK_RESEARCH.md) — audit Modrinth API v2 & CurseForge cho cả 13 resource pack (12/13 ARR/Custom Terms cấm gộp; chỉ `GUI Overhaul v3.1` **MIT** được tải thử nghiệm về `BACKUPS/p44_downloads/`).
  - [REALM_MAPS_RESEARCH.md](file:///C:/Users/ASUS/Desktop/TNTD_WORKSPACE/DOCUMENTATION/REPORTS/REALM_MAPS_RESEARCH.md) — đánh giá 5 ứng viên PlanetMinecraft + bổ sung `More Chinese Structures` (**MIT**).
- **Đã triển khai, build 10/10 module, unit test PASS, deploy P38/P27/P28 & smoke test live** ([p44_verify_out2.txt](file:///C:/Users/ASUS/Desktop/TNTD_WORKSPACE/STAGING/P23_3A_TESTCLIENT_20261224/p44_verify_out2.txt), [p24_p44_verify2_20261228-235808.log](file:///C:/Users/ASUS/Desktop/TNTD_WORKSPACE/SCRIPTS/logs/p24_p44_verify2_20261228-235808.log)):
  - **5 Cõi = 5 Minecraft World độc lập**: `RealmWorldBootstrap.java` tạo/nạp đủ `world_hoa_qua_son` (`NORMAL`), `world_long_cung` (`NORMAL`), `world_dia_phu` (`NETHER`), `world_thien_dinh` (`THE_END`), `world_tay_thien` (`NORMAL`), tách riêng khỏi `world_hub` & `world` (sinh tồn + `/rtp`). Đã chuyển 5 NPC sư phụ về đúng 5 world tương ứng.
  - **CrazyEnchantments v2.7.2 (`/ce`)**: tải từ Modrinth CDN (MIT, SHA-256 `128c80c3...`), bật & hook `Vault`/`WorldEdit`, mở `/ce` thành công; tắt trùng lặp `Veinminer` & `TimberReplant` (cất vào `BACKUPS/p44_disabled_plugins/`).
  - **TAB & MOTD & Sidebar**: `TAB/animations.yml` bold + gradient xanh lá chạy; bỏ `NEWBIE`/`OWNER`/`MOD`/`MEMBER`, chỉ giữ `ADMIN`, `HELPER`, `PHAM` + 9 cảnh giới mới (`tntd_rank_badges.png` vẽ lại sắc nét); Sidebar chuẩn `ᴛʜɪếᴜ ɴɪêɴ ᴛâʏ ᴅᴜ` (gradient xanh→trắng, không sao), `▸ ᴘʟᴀʏᴇʀ` (7 dòng) & `▸ ꜱᴇʀᴠᴇʀ` (2 dòng), `blankScoreNumber` từng dòng; `MiniMOTD` bỏ `<gradient>` lỗi dấu tiếng Việt & dùng `icon=tntd`.
  - **Chat**: sửa lỗi `&l&cTest` sót chữ `c` → `TestP44`, vế trước `:` smallcap trắng, chống spam lặp `>3` lần (đã tắt `BanOffenders` cứng của `GriefPrevention`).
  - **NPC (`NpcService` + `npc_skins.json`)**: tắt `setGlowing(true)`, tắt `setCustomNameVisible(true)` trùng `TextDisplay`, tăng tầm quay mặt `8 → 15 block`, thay toàn bộ 21 bản sao `A_PhongVN` bằng **21 skin Mojang ký số riêng biệt** (`unique_textures=21`).
  - **Hệ Rank, Tu Tiên & Lệnh mới**: thang 9 bậc mới (`Phàm Nhân → Luyện Khí → Trúc Cơ → Kim Đan → Nguyên Anh → Huyết Cảnh → Hóa Thần → Tiên Cảnh → Thần Cảnh`); `RankGui` tách riêng `Hành Trình Tu Luyện`, cân bằng pixel `section`/`divider` (`30px`); thêm `/thongbao`, `/pv` (`1/5/10/20/30` túi lưu SQLite `ItemCodec` v2), `/kit` hằng ngày, `/fly` (Huyết+, cấm PvP trước Thần Cảnh), `/heal`, `/feed`, `/thebai`, `/giatoc` (đồng bộ Sidebar); khóa `/nickname` chỉ **Admin / Thần Cảnh**.
  - **Chiến đấu & `/tntd`**: `ComboCastListener` bỏ click combo `R/L`, phím `1–4` tung chiêu rồi tự về **ô 5**; `SkillService` thêm `p.setCooldown` kiểu khiên bị rìu phá + thông báo chiêu; `ComboHudTask` đổi sang `HP ❤ · CD 1-4 · Mana`; `CoreMenu` rút gọn `15 → 14` mục.
  - **Pack & Lint & Watchdog**: `756/753 entries`, `sha1=1d1fc91975bcabc3502b7920bea1e3cbabdbecaf`, `lint_ui_text.py --strict` = `TOTAL_FINDINGS=0`; đã viết `SCRIPTS/tntd_watchdog.ps1` (backup 12h đêm + backup crash + auto-restart).

### HẠNG MỤC CÒN LẠI (ĐỢT P45 — TRUNG THỰC CHƯA LÀM)
- Việt hóa `CrazyEnchantments` YAML + gỡ viền kính đen `/enchants` & nâng cấp tên/màu/bold sách bậc cao.
- `HeroCatalog`/`RpgGui`/`HeroItems`/`RaceGui`: bỏ tướng miễn phí, skull texture 30 tướng thật, Lệnh Bài mua xong kích hoạt (dùng tướng mới mất tướng cũ), vũ khí dạng **cây cờ** (texture mới), mở khóa Tộc bằng mua, `/shop` thêm viền kính đen & mở rộng hàng.
- Mẫu ảnh mới: `mau lore toc.jpg`, `maulorequest.jpg` (mở rộng nhiều nhiệm vụ, mỗi NV 1 item khác), `1798472103397_...jpg` (12 biệt hiệu Name Tag Tây Du).
- `HelpGui` tách thẻ con nhiều item, `/boss` làm lại lore, `/events` báo `tellraw` trước 10p/3p, `/dotpha` báo `tellraw` khi đủ tu vi, ẩn giáp packet trong `/settings`, chỉnh nút `1-4` & bật/tắt La Bàn.
- `GrimAC` → kiểu `Vulcan` (giảm độ nhạy + cảnh báo staff), `PhongAntiCrash`/`AntiBot`/`AntiProxy`, style kick giống `PhongAuth`/`PhongAntiLog`, `BotAdmin`/`BotHelper` AI 24/7 (cần `GEMINI_API_KEY`), pre-gen `Chunky` cho 7 world, URL resource pack public (`26.246.145.51:8126` + `require-resource-pack=true` sau khi mở cổng firewall/HTTP).
- Điểm dự án giữ nguyên **0/100** chờ chủ dự án playtest đợt P44.


---

## Đợt P45 — Hoàn Tất Triển Khai & Kiểm Thử Live (2026-12-29)

- **Điểm số hiện tại:** **0/100** (giữ nguyên cho đến khi chủ dự án playtest thực tế).
- **Trạng thái build/test:** **10/10 module Gradle BUILD SUCCESSFUL & PASS test** (`PhongCore`, `PhongRpg`, `PhongSkills`, `PhongCraft`, `PhongEconomy`, `PhongWorld`, `PhongNpc`, `PhongBoss`, `PhongBot`, `PhongOps`), kèm `PhongGuard-2.0.0.jar` (`sha256=00C06DCF53C5E6CE82477953E353CCDE331824A51193289D7A72F2EDFC6A6BE8`).
- **Lint UI text:** `lint_ui_text.py --strict` → `TOTAL_FINDINGS=0`.
- **Resource Pack P45 (`validate_pack.py` PASS):**
  - `tntd_resourcepack.zip` (full): `774 entries`, `908,409 bytes`, `pack_format 75`, `0 vanilla override`, `sha1=e823420e4ebd7a0eedba7b81c5c465c3a48ccafa`, `sha256=f7238b28b58a3600cf1ad0c5b33e35f17a029e6d0bd453558733111e9f7e6aa7`, `pack_uuid=2d1fffe6-51d9-5f86-847e-2463b38a3aa7`.
  - Đã thêm **6 model/texture vũ khí Cây Cờ** (`flag_weapon_default`, `hoaquason`, `longcung`, `diaphu`, `thiendinh`, `taythien`) và ghi `DOCUMENTATION/ASSET_LICENSE_LEDGER.csv` (`183` dòng).
- **Bằng chứng smoke test live lần 2:**
  - Log server: `SCRIPTS/logs/p24_p45_verify2_20261229-064720.log` (`BOOTED: True EXIT: 0`, 1m24s).
  - Kết quả bot Mineflayer: `STAGING/P23_3A_TESTCLIENT_20261224/p45_verify_out.txt`.
  - **Lỗi bắt được ở smoke #1 và đã sửa sạch trước smoke #2:**
    1. `CrazyEnchantments\Enchantments.yml` lỗi regex `DOTALL` làm mất dòng `Categories:` → đã khôi phục từ `examples\Enchantments.yml`, sửa `SCRIPTS/localize_crazyenchants_p45.py`, Việt hóa đủ **105 phù chú** (`Categories count=105`), nạp sạch 0 lỗi YAML.
    2. `/nickname` chặn người thường mở GUI xem 12 Biệt Hiệu → đã sửa `PhongCore.handleNickname` mở GUI cho mọi người chơi (giữ khóa đổi tên tự do/màu tên cho Admin hoặc Thần Cảnh 9/9). Smoke #2 xác nhận `GUI NICKNAME` `name_tag_count=12`, mẫu `"[BIỆT HIỆU] · ꧁༒Đạɪ Tʜáɴʜ༒꧂"`.
- **Hạng mục hoàn thành P45 (15/15 GUI PASS live):**
  - **Phù chú:** `CrazyEnchantments` (`/ce`) Việt hóa `config.yml`, `Messages.yml`, `Enchantment-Types.yml`, `Enchantments.yml` (105 mục), `Tinker.yml`, `GKitz.yml`, bỏ tường kính trắng. `EnchantGuideGui` (`/enchants`) bỏ viền kính đen, in đậm chọn lọc sách Thần Phẩm/Bảo Phẩm, thêm nút mở `/ce`.
  - **Tướng & Vũ khí Cờ:** bỏ tướng miễn phí (`HeroCatalog`: 30 tướng giá > 0), fetch **30 skin Mojang duy nhất** (`hero_skins.json`), `/hero` & `/heroshop` bỏ viền kính đen, lore hiện chi tiết 4 chiêu (bỏ stats & mô tả trùng), mua nhận Lệnh Bài vật lý (giao dịch/bán `/ah`), chuột phải mở xác nhận kích hoạt (thay thế tướng cũ), vũ khí dạng Cây Cờ không khóa ô 5, La Bàn di chuyển tự do trong túi (tắt WorldEdit `navigation-wand` sửa lỗi TP).
  - **Tộc & Biệt hiệu:** `RaceCatalog`/`RaceGui` bắt mua & kích hoạt từng tộc, lore chuẩn `mau lore toc.jpg` (`↑`/`↓` + Sức Mạnh / Khéo Léo / Trí Tuệ). 12 Biệt Hiệu `NAME_TAG` gắn sau tên trong chat/TAB.
  - **GUI & World:** `/shop` thêm viền kính đen + mở rộng 15–18 món/mục (5 mục); `/market` chuyển hướng sang `/ah`; `/quests` mở rộng 15 chặng cốt truyện + 3 nhiệm vụ ngày (18 icon riêng, chuẩn `maulorequest.jpg`); `/warps` bỏ trùng `Về Đại Sảnh`, gọn còn Điểm đến + Cảnh giới + `/rtp`; `/events` thêm cảnh báo `tellraw` trước 10p & 3p; `/dotpha` lệnh chính kèm `tellraw` khi đủ tu vi; `/boss` làm lại lore sạch; `/help` tách thành thẻ màu riêng; `/settings` thêm bật/tắt La Bàn, ẩn giáp, đổi bố cục phím 4 chiêu; cập nhật alias 9 world Multiverse.
  - **Bảo mật & plugin:** `PhongGuard-2.0.0.jar` nâng cấp `GrimFlagListener` cảnh báo kiểu Vulcan (VL ≥ 3, miễn trừ kỹ năng, giãn cách 2.5s); gỡ plugin trùng/nhiễu (`DeluxeMenus`, `clearlaggg`, `LanBroadcasterPaper`, `FancyNpcs`) sang `BACKUPS/p44_disabled_plugins/`. `server.properties` bật `allow-flight=true` + cập nhật SHA1/UUID pack mới. `tntd_watchdog.ps1 -DryRun` OK.
  - **Hiệu năng (smoke #1):** `spark tps` = `*20.0, *20.0, *20.0, *20.0, *20.0` (CPU tiến trình `2%/7%/7%`).
- **Tồn đọng cần chủ dự án tự thực hiện / cấp phép (không giả vờ đã xong):**
  1. `GEMINI_API_KEY` chưa đặt (hiện `PhongBot` chạy FAQ offline 24/7).
  2. `DISCORD_BOT_TOKEN` chưa cấp (`discord.enabled: false`).
  3. Tải map thủ công trên PlanetMinecraft nếu muốn thay địa hình tự dựng (bị Cloudflare chặn bot tự động).
  4. `require-resource-pack=true` chỉ nên bật sau khi xác nhận cổng HTTP `8126` mở trên địa chỉ Radmin `26.246.145.51`.
  5. Chụp ảnh client thật sau khi chủ dự án playtest để chấm điểm lại (hiện giữ **0/100**).

---

## Đợt P46 — Xử Lý Phản Hồi Playtest P45 (2026-12-29)

- **Điểm số hiện tại:** giữ nguyên **22/100** từ lần playtest P45 của chủ dự án (`A_PhongVN`) cho đến khi chủ dự án kiểm thử lại và chấm điểm mới.
- **Trạng thái build/test:** **10/10 module Gradle BUILD SUCCESSFUL & PASS test**, `PhongGuard-2.0.0.jar` build lại OK (`sha256=7BE13C55...`), `lint_ui_text.py --strict` → `TOTAL_FINDINGS=0`.
- **Resource Pack P46 (`validate_pack.py` PASS):**
  - `tntd_resourcepack.zip` (`full`): `786 entries`, `911,507 bytes`, `pack_format 75`, `0 vanilla override`, `sha1=325e9702c914b0adae98df0d760e2f2693b2b0ce`, `pack_uuid=7316dfc6-b15a-50d8-82c8-4b39417ff3e4`.
  - Đã thêm 4 model/texture kỹ năng mới `skill_slot_1..4` (không dùng công cụ đào mỏ) + cập nhật `ASSET_LICENSE_LEDGER.csv` (`187` dòng).
- **Bằng chứng kiểm thử live (`STAGING\\P38_SMOKE_TEST` cổng `25579`):**
  - Log & output bot: [p46_verify_out.txt](file:///C:/Users/ASUS/Desktop/TNTD_WORKSPACE/STAGING/P23_3A_TESTCLIENT_20261224/p46_verify_out.txt), [p46_verify2_out.txt](file:///C:/Users/ASUS/Desktop/TNTD_WORKSPACE/STAGING/P23_3A_TESTCLIENT_20261224/p46_verify2_out.txt), [p46_verify3_out.txt](file:///C:/Users/ASUS/Desktop/TNTD_WORKSPACE/STAGING/P23_3A_TESTCLIENT_20261224/p46_verify3_out.txt), [p24_p46_live_verify_20261229-111454.log](file:///C:/Users/ASUS/Desktop/TNTD_WORKSPACE/SCRIPTS/logs/p24_p46_live_verify_20261229-111454.log), [p24_p46_live_verify2_20261229-114232.log](file:///C:/Users/ASUS/Desktop/TNTD_WORKSPACE/SCRIPTS/logs/p24_p46_live_verify2_20261229-114232.log).
  - Xác nhận live: Sidebar 11 dòng (`ʟɪɴʜ ᴛʜạᴄʜ`, giờ có giây `11:15:43 29/12`), TAB header `&#RRGGBB&l` in đậm; 20/20 GUI mở đúng viền kính đen (`/tntd`, `/hoso`, `/hero`, `/heroshop`, `/toc`, `/rank`, `/nickname`, `/thebai`, `/kho`, `/nhiemvu`, `/skills`, `/chetao`, `/enhance`, `/boss`, `/events`, `/warps`, `/settings`, `/help`, `/gkitz`, `/ah`), `/market` báo Unknown; `/hero` có viền + chỉ xem, `/heroshop` sắp xếp giá tăng dần (`Trư Bát Giới` đầu tiên); `/boss` tên boss in đậm chữ thường; `/nickname` 12 `NAME_TAG`, `hasColor=false`; `/thebai` giao diện rút thẻ ngày; `/fly` chặn ở Phàm Nhân báo mở từ Hóa Thần; `/ask` lọc chủ đề ngoài lề và bọc dòng kẻ khoảng trắng; `/shop` đủ 6 danh mục (Thực Phẩm, Nông Sản, Khoáng Sản, Dược Phẩm, Khối Xây Dựng, Trang Trí & Nội Thất); 5 `tntd_boss_*.bbmodel` + 11 `wpn` đã đồng bộ P38; `/phongadmin boss spawn HonTheMaVuong` spawn thành công tại Hoa Quả Sơn.
- **Thay đổi kỹ thuật chính:**
  - **TAB & Chat & Sidebar:** `TAB/animations.yml` sửa `&l&#RRGGBB` → `&#RRGGBB&l` từng ký tự để in đậm thật; `TAB/groups.yml` bỏ trùng `[%tntd_bac_ten%]` với pixel badge `\uE110`; Sidebar in đậm tiêu đề, thêm giây ở giờ thực, đủ chữ `Linh Thạch`; chat tên thường không smallcap, bỏ trùng nhãn cảnh giới.
  - **NPC (`PhongNpc`):** sửa lỗi `TextDisplay.setText(Component)` → `text(Component)` trên Paper 1.21.11; sửa `purgeDuplicatesNear` không xóa `TextDisplay` của NPC khác đứng gần; nạp `npc_skins.json` ưu tiên từ `dataFolder`; thay toàn bộ 21 skin `MHF_*` bằng 21 skin Tây Du Ký signed thật; mỗi NPC bấm vào thực thi thẳng chức năng riêng.
  - **Tướng & Kỹ năng & Vũ khí Cờ:** `/hero` viền kính đen + chỉ xem, tên VIP bold+gradient+§k, mô tả phân tầng theo bậc hiếm; `/heroshop` viền kính đen + sắp xếp giá tăng dần + lore ngắn gọn chỉ tên 4 chiêu + giá Linh Thạch; mua nhận `PLAYER_HEAD` (30 skin signed mới, 0 `MHF_*`); 4 kỹ năng dùng model `skill_slot_1..4` + `use_cooldown` group riêng; bỏ hoàn toàn `Chuột Phải`/`R/L` và dòng `Chiêu:` ở lore & GUI; `/settings` gán phím tùy chỉnh từng kỹ năng 1..9; `CraftCatalog` chuyển toàn bộ vũ khí sang Cây Cờ `flag_weapon_*` chuỗi ải 1→5 (cờ tân thủ không dùng ghép); `VfxService` tăng cường cột xoắn ốc, sóng 3 lớp, tia lửa theo hệ, tia sét visual khi Ult/chiêu 3 (220 hạt/cast, 1200 hạt/tick server).
  - **Cảnh giới, Kho, Thẻ Bài, Tộc, Biệt Hiệu, Lệnh:** đổi thứ tự `Hóa Thần` (6) trước `Huyết Cảnh` (7) đồng bộ cả `RankCatalog` & `HeroCatalog`; `/fly` mở từ Hóa Thần, `/heal` & `/feed` từ Huyết Cảnh; `/pv` đổi thành `/kho`; `/thebai` thành giao diện rút thẻ ngẫu nhiên ngày (1 miễn phí/ngày, thêm 250 Linh Thạch); `/nickname` bỏ bảng màu, bắt mua đủ 12 biệt hiệu, khóa đổi tên chỉ Admin; gỡ lệnh trùng (`/market`, `/cho`, `/pv`, `/ranks`, `/nick`, `/caidat`, `/menu`…), bổ sung đầy đủ `TabCompleter` toàn module.
  - **Kinh tế, Thế giới, Boss, Phù chú, AI, AntiCheat:** `CurrencyFormat` đổi đơn vị đầy đủ `Linh Thạch` / `Công Đức`; `RealmService` thêm VFX bay lên + luồng sáng END_ROD + tia sét visual tại nơi đi & đến; `EconomyShopGUI` mở rộng 6 danh mục 140 món; `CrazyEnchantments` Việt hóa sạch `GKitz.yml` + thêm 5 phù chú bậc cao mới; `GeminiProvider` nâng `maxOutputTokens` 1024, thêm bộ lọc chủ đề máy chủ `isServerTopic`, gỡ markdown và bọc khoảng trắng/dòng kẻ; `PhongGuard`/`GrimFlagListener` miễn trừ Creative/Spectator/bay, cảnh báo chỉ gửi Admin/Op, bậc thang 5 cảnh báo → 3 lần nhắc → kick phong cách PhongAuth.
  - **5 Cõi & Datapack:** sao chép 4 `.schem` (`p25_*.schem`) về `P38\\plugins\\WorldEdit\\schematics` và chép datapack kiến trúc (`mcs_static` 143 `.nbt`, `aios_extra_structures`, `panda_temple`, `celestial_horizons`) vào cả 5 world cõi độc lập; cập nhật đấu trường 5 Boss trong `PhongBoss\\config.yml` sang đúng 5 world cõi.
- **Danh sách đánh giá lại P46 của chủ dự án:** [P46_DANH_SACH_DANH_GIA_PLAYTEST.md](file:///C:/Users/ASUS/.gemini/antigravity/brain/d71bd98d-f2cf-42e0-91f0-ebbad4affad5/P46_DANH_SACH_DANH_GIA_PLAYTEST.md) và bản tích chọn tương tác [P46_CHECKLIST_PLAYTEST.html](file:///C:/Users/ASUS/.gemini/antigravity/brain/d71bd98d-f2cf-42e0-91f0-ebbad4affad5/P46_CHECKLIST_PLAYTEST.html).


---

## ĐỢT P46 BẢN CHẤM ĐIỂM PLAYTEST (A_PhongVN — 2026-12-29)

- **Điểm chính thức sau playtest P46:** **18 / 100** (trước đó P45 là 22/100) — verdict: *Chưa đạt — cần sửa tiếp các mục ghi chú*.
- **Chi tiết điểm từng mục:** Mục 0=1, 1=1, 2=3, 3=1, 4=2, 5=1, 6=2, 7=1, 8=2, 9=4.
- **Thống kê tiêu chí (129 tiêu chí):** Đạt 82 · Lỗi 45 · Bỏ qua 1 · Chưa kiểm 0.
- **File trạng thái gốc:** [P46_PLAYTEST_STATE_A_PhongVN.json](file:///C:/Users/ASUS/Desktop/TNTD_WORKSPACE/P46_PLAYTEST_STATE_A_PhongVN.json); checklist HTML cập nhật v2: [P46_CHECKLIST_PLAYTEST.html](file:///C:/Users/ASUS/Desktop/TNTD_WORKSPACE/P46_CHECKLIST_PLAYTEST.html).
- **Trọng tâm lỗi chủ dự án yêu cầu sửa (đợt P47):**
  - Hiệu ứng kỹ năng/VFX còn kém (yêu cầu nâng cấp mạnh, bỏ item display + chữ nổi, dồn hạt, kéo dài +2s, một số tướng bay được; bỏ `/cast`; ActionBar đổi sang thanh máu/mana/tu vi hình chữ nhật).
  - Lore item & GUI còn xấu/khó đọc: phải làm lại theo ảnh mẫu thư mục `C:\Users\ASUS\Downloads\12` (`lore item.jpg`, `mẫu vũ khí có skill sự kiện.jpg`, `giu tntd.jpg`...); thêm 4 ô ngọc ép sẵn trên vũ khí; vũ khí cờ đổi tên/màu phù hợp; 30 tướng chia 10 thường/10 trung/10 mạnh.
  - Hệ cảnh giới mở rộng **15 bậc** (Phàm Nhân → Sáng Thế), mốc mở bản đồ (Thần Du/Đạo Nguyên), bay từ Thần Du, đột phá tốn Linh Thạch + 50% HP/Mana + đứng yên.
  - Phù chú: ~10 cuốn Thần Phẩm thiết kế riêng + phân cấp kỹ năng đặc biệt; bổ sung nút quay lại `/ce`, `/tinker`, mô tả `/segui`; hiển thị 5 phù chú mới.
  - NPC vẫn chưa hiện tên `TextDisplay`; `/npc list` cần mở GUI; thêm 2 biệt danh (tổng 14) mua vĩnh viễn, chặn `/nick` EssentialsX; tộc mua như Đầu Tướng bán được trên `/ah`.
  - Thẻ bài mở rộng ~20 thẻ có hiệu ứng theo phẩm chất; Sidebar/TAB/MOTD/AuthMe (3 lần sai kick, timeout 120s); bot AI gọn/định dạng đẹp, chỉ 1 bot chat.
  - Thế giới/Boss: kiểm tra 5 world độc lập + datapack, `/warps` về sảnh, teleport VFX mượt + RTP, `/boss` hiệu ứng riêng từng boss + đếm giờ spawn + `/warp dungeon`.
  - Bảo mật: chưa test chống crash/bot; ghi nhận ViaVersion/ViaBackwards có nạp trên P38 nhưng vắng ở `SERVER_PAPER` & `P28` — cần xác nhận phiên bản client bị lỗi kết nối.
