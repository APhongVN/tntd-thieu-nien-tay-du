# 19. BẢN ĐẠI PHẪU TOÀN DIỆN V2 — TỪ `1/100` (TRẢI NGHIỆM THẬT) LÊN CHUẨN `100/100`

> **Ngày lập:** `2026-12-25` (UTC+7) — **Sau phiên test trực tiếp trong game của Chủ dự án (`22:36–22:57`).**  
> **Trạng thái thật hiện tại:** **`1 / 100` — THẤT BẠI NẶNG Ở TRẢI NGHIỆM NGƯỜI CHƠI (`REJECTED / REBUILD UX & CONTENT`).**  
> **Tuyên bố kỷ luật mới (chấm dứt bệnh tự mãn):**
> 1. Điểm `72.0/100` trước đó **BỊ HỦY BỎ VỀ MẶT SẢN PHẨM** — con số đó chỉ phản ánh backend Java/SQLite unit test (`198` test logic), **hoàn toàn vô nghĩa** trước trải nghiệm thật trong Minecraft của người chơi!
> 2. Từ nay trở đi: **KHÔNG MỘT HẠNG MỤC NÀO** được cộng điểm chỉ vì "biên dịch xanh" hay "log console in `Done`" — bắt buộc phải có **bằng chứng trực quan trong game (ảnh/clip client MC `1.21.11`, test bấm thật bằng chuột, 2 người chơi thật)**.
> 3. **Nguyên tắc vàng mới:** *"Cái gì cộng đồng Minecraft đã làm miễn phí & xuất sắc gấp 100 lần thì **DÙNG NGAY** (không tự chế đồ xấu); chỉ tự viết phần lõi bản sắc riêng của Thiếu Niên Tây Du!"*

---

## 1. CHẨN ĐOÁN PHÁP Y 8 THẢM HỌA THỰC TẾ (từ `latest.log 22:36–22:57` & mã nguồn thật)

| Mã | Đánh giá của Chủ | Nguyên nhân gốc chính xác đã xác minh trong code / log | Trạng thái |
|---|---|---|---|
| **T1** | **Chữ lỗi tùm lum**, sai yêu cầu small-caps + chữ thường có dấu (`< 10/100`) | [`TextStyle.java:32,85-91`](file:///C:/Users/ASUS/Desktop/TNTD_WORKSPACE/PROJECTS/PhongCore/core-api/src/main/java/vn/aphongvn/phong/api/TextStyle.java#L32-L91): `keepAccentedUnchanged = false` **ép biến nguyên âm tiếng Việt có dấu thành IPA small-caps + combining mark** (`ᴀ́`, `ᴇ̣̂`...) → vỡ dấu/tofu trên Minecraft! *(Unicode KHÔNG tồn tại small-caps dựng sẵn cho tiếng Việt có dấu!)* Đồng thời `NpcService.java:424` nhét chuỗi `"§6✦ §f" + d.name` thẳng vào `Component.text(...)` thay vì parse màu! | **CRITICAL** |
| **T2** | **NPC lỗi nặng**: không tên, cả mớ Alex, không trade/tương tác được (`0/100`) | (1) **CRASH 100% KHI BẤM MỌI NPC**: `latest.log` lúc `22:38:11`, `22:39:52`, `22:57:42` ghi **`ArrayIndexOutOfBoundsException: Index 5 out of bounds for length 5`** tại [`NpcGui.java:47`](file:///C:/Users/ASUS/Desktop/TNTD_WORKSPACE/PROJECTS/PhongNpc/src/main/java/vn/tntd/npc/NpcGui.java#L47) (mảng chỉ có index `0..4`, code đọc `a[5]`!).<br>(2) [`npc_profile.json:7`](file:///C:/Users/ASUS/Desktop/TNTD_WORKSPACE/PROJECTS/PhongNpc/src/main/resources/npc_profile.json#L7) ghi cứng **`"model": "slim"` (thân Alex!)** và **dùng chung 1 skin** cho cả `13` NPC!<br>(3) [`NpcService.java:138,154`](file:///C:/Users/ASUS/Desktop/TNTD_WORKSPACE/PROJECTS/PhongNpc/src/main/java/vn/tntd/npc/NpcService.java#L138-L154) ẩn tên (`setCustomNameVisible(false)`) và đặt mô tả cứng `"NPC A_PhongVN"`! | **CRITICAL** |
| **T3** | **Quá nhiều lệnh rối**, toàn `tellraw` / chat spam, **không có hướng dẫn tử tế** (`0/100`) | Hàng loạt lệnh tiếng Việt không chuẩn (`/tuvi`, `/chontuong`, `/dichchuyen`, `/nhiemvu`, `/cho`, `/hopthu`, `/chetao`, `/cuonghoa`, `/khoa`, `/caidat`, `/trogiup`, `/kynang`), phần lớn chỉ trả dòng chữ chat khô khan thay vì **GUI trực quan 54 ô**, người chơi không biết bấm đâu để bắt đầu! | **CRITICAL** |
| **T4** | **Map = `0/100`** — cứ đè lên map cũ xấu thay vì tải map đẹp trên mạng | Server chạy map vanilla cũ + datapack `mcs` **vỡ hàng loạt trên 1.21.11** (`latest.log 22:36:16`: `Couldn't load advancements: [mcs:grotto/root, mcs:sky_palace/root, ...]`, `Malformed 'minecraft:enchantments' component`). Chưa tải bất kỳ map lobby/đảo/chùa Á Đông chất lượng cao nào! | **CRITICAL** |
| **T5** | **Lệnh nên là tiếng Anh (trừ `/tntd`), chữ bên trong là tiếng Việt**; sao không dùng plugin chuẩn (`EconomyShopGUI`, `AuraSkills`, `Enchants`, `AH`)? (`0/100`) | Tự chế shop/chợ/NPC/enchant xấu thay vì dùng plugin chuẩn cộng đồng: **`TAB.jar` chưa cài**, **`EconomyShopGUI` chưa cài**, **`Auction House` chưa cài**, **`SuperEnchants`/`Custom Enchants` chưa cài**, **`FancyNpcs`+`SkinsRestorer` chưa cài**, **`PacketEvents` chưa cài** (nên `AuthMe` báo tắt `ProtectInventory`!). **`AuraSkills-2.4.2.jar` đã cài sẵn** (log `22:39:36` chính chủ gõ `/auraskills`!) nhưng chưa được tích hợp Việt hóa & nối vào gameplay! | **CRITICAL** |
| **T6** | **GUI quá bé, nhồi từng dòng**, xấu, thiếu khoảng trống hiện đại (`0/100`) | Các GUI đang dùng 27 ô chật chội, phủ kính xám dày đặc, không bố cục khoảng thở (negative space), không đa nhiệm, không dùng texture nền GUI tùy chỉnh qua **AmberWat NegativeSpaceFont**! | **CRITICAL** |
| **T7** | **Trade item, Crafting đảo/dungeon, Scoreboard, TAB, Rank, Item lore = `0/10`** | (1) **`TAB.jar` KHÔNG HỀ CÓ trong `plugins/`** — file `TAB/config.yml` chỉ là nháp chứa `&6&l` bold, **URL giả `&aWww.ThieuNienTayDu.vn`** và kẻ ngang `───────`!<br>(2) Crafting chưa tách **Chung vs Đảo/Dungeon vs Sự Kiện** và chưa có **luồng Drill-Down 3 tầng** (Bấm Đảo → xem danh mục item + chỉ số + lore đẹp → Bấm Item → xem công thức + **số lượng `có/cần` trực tiếp trong lore**!).<br>(3) Rank & Lore chưa theo chuẩn Hypixel Skyblock / Wynncraft (Header → Stats có icon → Active Ability + phím bấm → Metadata → Rarity footer). | **CRITICAL** |
| **T8** | **Hero Skills = `0.0000001/100`**, VFX mờ nhạt, không biết cách tung chiêu, **không thấy Resource Pack & Model 3D!** | (1) **Không biết mở/dùng chiêu bằng gì** (người chơi tưởng phải gõ lệnh/mở GUI `/kynang` mới cast được — không có **Wynncraft Click-Combo `R-R-R`, `R-L-R`, `R-L-L`, `R-R-L` trên vũ khí** hay thanh hotbar trực quan có hướng dẫn ActionBar!).<br>(2) [`VfxService.java:143-160`](file:///C:/Users/ASUS/Desktop/TNTD_WORKSPACE/PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/VfxService.java#L143-L160) chỉ rải **`22` hạt `DUST` phẳng lì** (`size 1.2f`) — 0 slash arc 3D, 0 vòng sóng chấn động, 0 trụ sáng/xoắn ốc, 0 tia beam, 0 pháp trận `ItemDisplay`, 0 âm thanh đa tầng, 0 mô tả chiêu rõ ràng!<br>(3) **`server.properties` để trống `resource-pack=` và `resource-pack-sha1=`**; [`PhongOps/config.yml`](file:///C:/Users/ASUS/Desktop/TNTD_WORKSPACE/STAGING/P27_TEST_READY/plugins/PhongOps/config.yml) lại trỏ `assets-dir` vào thư mục cũ **`PACK_PREVIEW_V2`** (không phải `tntd_pack_full.zip`)!<br>(4) `BetterModel` chỉ có 3 model mẫu (`blue_wizard`, `demon_knight`, `steve`) — **0 model TNTD gắn lên boss/NPC!** | **CRITICAL** |

---

## 2. QUY TẮC THIẾT KẾ CỨNG — ÁP DỤNG XUYÊN SUỐT (KHÔNG BAO GIỜ PHÁ VỠ)

### 2.1. Quy tắc chữ tiếng Việt & Small Caps (FIX T1)
- **KHÔNG BAO GIỜ** chạy hàm chuyển IPA small-caps lên chữ tiếng Việt có dấu (`ă, â, đ, ê, ô, ơ, ư, á, à, ả, ã, ạ...`)!
- **Hai chế độ CHUẨN DUY NHẤT (như server lớn quốc tế & Việt Nam):**
  1. **Khi KHÔNG có Resource Pack bitmap font:**
     - **Thẻ Rank/Tag ASCII ngắn** dùng Unicode small-caps sạch 100%: `[ᴏᴡɴᴇʀ]`, `[ᴀᴅᴍɪɴ]`, `[ᴍᴏᴅ]`, `[ʜᴇʟᴘᴇʀ]`, `[ʙᴜɪʟᴅᴇʀ]`, `[ᴠɪᴘ]`, `[ᴍᴇᴍʙᴇʀ]`, `[ᴛɴᴛᴅ]`.
     - **Tên tiếng Việt, mô tả, lore, nút GUI, hướng dẫn** dùng **chữ thường/chữ đầu hoa bình thường có dấu chuẩn UTF-8** (ví dụ: `Linh Thạch`, `Hoa Quả Sơn`, `Thiết Bổng Phá Thiên`), **0 bold (`&l`/`§l`)**, **0 italic (`<!italic>`)** mặc định (chỉ *nghiêng xám* cho 1–2 dòng trích dẫn cốt truyện).
  2. **Khi ĐÃ tải Resource Pack (`hasPackLoaded == true`):**
     - Dùng **Custom Bitmap Font Badge** (`\uE000..\uE020` vẽ pixel nền màu bo tròn chữ sắc nét 100% giống Origin Realms / Wynncraft!) cho **Rank** & icon tiền tệ (`[TNTD]`, `[CHỦ]`, `[QUẢN TRỊ]`, `[THÀNH VIÊN]`, `[LT]`, `[CĐ]`, `[MANA]`, `[HP]`) — hoàn toàn hết tofu, nét căng ở mọi độ phân giải!
     - Nếu cần chữ small-caps tiếng Việt trong tiêu đề GUI, dùng **font TTF `Be Vietnam Pro` (SIL OFL)** trong `assets/tntd/font/` hoặc giữ chữ tiếng Việt sạch không bóp IPA!
- **Phải dùng Kyori `MiniMessage` / `LegacyComponentSerializer.legacySection()`** — **CẤM** nhét `"§6..."` vào `Component.text(...)`!

### 2.2. Quy tắc Lệnh Tiếng Anh — Giao Diện Tiếng Việt (FIX T3 & T5)
Chỉ giữ **`/tntd`** làm lệnh thương hiệu chính; **toàn bộ lệnh người chơi dùng chuẩn tiếng Anh quốc tế**, tab-complete rõ ràng, **100% văn bản trả về là GUI tiếng Việt** (không bắn tường chữ `tellraw`!):

| Lệnh chuẩn tiếng Anh (Alias) | Mở GUI / Chức năng (100% tiếng Việt bên trong) | Plugin xử lý |
|---|---|---|
| `/tntd` (và `/menu`) | **Đại Sảnh Menu 54 ô** — cửa duy nhất vào toàn server *(kèm vật phẩm *La Bàn Tây Du* khóa ô 9 hotbar!)* | `PhongCore` (`Menu`) / `DeluxeMenus` |
| `/shop` | **Cửa hàng server** (mua/bán vật phẩm thường, nông sản, block, nguyên liệu cơ bản) | **`EconomyShopGUI`** (miễn phí!) |
| `/sell` / `/sellall` / `/worth` | Bán nhanh đồ thường *(chặn cứng mọi item PDC `tntd:*`!)* | **`EconomyShopGUI`** |
| `/ah` | **Chợ Đấu Giá người chơi** (niêm yết, mua ngay, đấu giá, tìm kiếm, hạn mức slot) | **`Auction House` (ElaineQheart GPL-3.0)** |
| `/trade <player>` | **Giao dịch tay 2 bước Escrow** (có xác nhận 3s, chống scam đổi giá) | `PhongEconomy` (đã vá `ISSUE-001`) |
| `/mail` | **Hộp thư** (nhận tiền bán chợ, quà sự kiện, đồ đầy túi, bồi thường) | `PhongEconomy` (`MailGui`) |
| `/craft` | **Xưởng Rèn & Luyện Đan — Drill-Down 3 tầng** (Đảo/Dungeon → Item → Công thức `có/cần`) | `PhongCraft` (viết lại UX!) |
| `/islands` (hoặc `/realms`, `/warp`) | **Bản đồ Thế Giới / Đảo / Phó Bản** (xem cấp gợi ý, boss, danh sách đồ rơi!) | `PhongWorld` + `Multiverse-Core` |
| `/dungeons` | **Sảnh Phó Bản** (chọn tầng, tìm tổ đội, xem phần thưởng theo tầng) | `PhongWorld` / `PhongBoss` |
| `/skills` | **Cây Kỹ Năng Đời Sống** (Khai khoáng, Nông nghiệp, Câu cá, Chiến đấu, Chỉ số) | **`AuraSkills 2.4.2`** *(Việt hóa toàn bộ!)* |
| `/hero` (hoặc `/class`) | **Chọn Tướng Tây Du & Xem 4 Chiêu + Thử Chiêu** *(KHÔNG dùng lệnh để tung chiêu!)* | `PhongSkills` (đại tu click-combo!) |
| `/enchants` | **Thư Viện & Bàn Phù Chú** (60–85+ enchant miễn phí, phân theo Vũ khí/Giáp/Công cụ!) | **`SuperEnchants` / `Custom Enchants` (TimCA)** |
| `/quests` | **Sổ Tay Nhiệm Vụ & Cốt Truyện 81 Kiếp Nạn** (chính/phụ/ngày/sự kiện) | **`BetonQuest`** (thay `Quests 5.3.2`!) |
| `/boss` | **Lịch & Thông Tin Boss Thế Giới** (đếm ngược, vị trí, đồ rơi, top DPS) | `PhongBoss` |
| `/codex` (hoặc `/collection`) | **Đồ Giám Tây Du & Bestiary** (tiến độ sưu tầm theo từng đảo!) | `PhongRpg` |
| `/lock` | Khóa/mở khóa vật phẩm đang cầm tránh bán/rèn/vứt nhầm | `PhongEconomy` |
| `/settings` | Bảng cài đặt cá nhân (Scoreboard, VFX, Âm thanh, Trade, AI Offline) | `PhongCore` |
| `/help` / `/guide` | **GUI Hướng Dẫn Bằng Hình (0 spam chat!)** — bấm từng mục xem cách cast combo, cách rèn, cách vào đảo! | `PhongCore` / `DeluxeMenus` |
| `/spawn` / `/home` / `/tpa` / `/rtp` / `/pay` / `/bal` | Tiện ích sinh tồn tiêu chuẩn quốc tế | `EssentialsX` (+ Vault SSOT) |

> **Cấm tuyệt đối** trả về 15 dòng chat/tellraw khi người chơi bấm vào hướng dẫn hay NPC — **mọi hướng dẫn phải mở bằng GUI thẻ trực quan có icon, 2–3 dòng mô tả súc tích mỗi thẻ, kèm nút bấm thực hiện luôn!**

---

## 3. KIẾN TRÚC PLUGIN MỚI: DÙNG ĐỒ XỊN MIỄN PHÍ — XÓA BỎ CODE TỰ CHẾ XẤU (FIX T2, T5, T7)

> Xem kiểm chứng tương thích Paper `1.21.11` & giấy phép chi tiết trong [`20_PLUGIN_GUI_MAP_VFX_REFERENCE_PACK.md`](file:///C:/Users/ASUS/Desktop/TNTD_WORKSPACE/DOCUMENTATION/20_PLUGIN_GUI_MAP_VFX_REFERENCE_PACK.md).

| Chức năng | Hiện trạng tệ | Giải pháp MỚI (100% MIỄN PHÍ / HỢP PHÁP) | Hành động với code cũ |
|---|---|---|---|
| **NPC có tên + skin riêng + bấm mở GUI/Shop** | `PhongNpc` lỗi `Index 5`, 13 con Alex giống nhau không tên! | **`FancyNpcs`** (Modrinth/Hangar, MIT/OSS) + **`SkinsRestorer`** (Modrinth, GPL-3.0): mỗi NPC 1 skin Tây Du riêng, tên MiniMessage 2 dòng + **`FancyHolograms`** | **GỠ `PhongNpc-1.0.0.jar`!** |
| **Shop server (`/shop`, `/sell`, `/worth`)** | Tự viết shop xấu, từng bị lỗi bán đồ custom 8 LT | **`EconomyShopGUI`** (free, Modrinth/Hangar, Gypopo) — nối `Vault` + `EssentialsX` + chặn item `tntd:*` | **GỠ logic shop NPC tự chế** |
| **Auction House (`/ah`)** | `MarketGui` tự chế sơ sài chật hẹp | **`Auction House Plugin` by ElaineQheart** (free **GPL-3.0**, Modrinth/Hangar, hỗ trợ `1.21.11`!) *(LƯU Ý: `zAuctionHouse` & `AxAuctions` là trả phí — không dùng bản lậu!)* | **GỠ `MarketGui` tự chế**, giữ `TradeService` escrow + `MailService` |
| **Kỹ năng đời sống & Chỉ số** | `AuraSkills 2.4.2` cài rồi nhưng bỏ không | **Khai thác tối đa `AuraSkills 2.4.2`!** Việt hóa menu + gắn Stat vào Tu Vi | Chỉ giữ `PhongRpg` cho Cảnh giới + Tướng + Cốt truyện |
| **Phù chú / Enchant đa dạng** | Chưa có hoặc rất nghèo nàn | **`SuperEnchants`** (free Hangar, 85+ enchant YAML cho Paper 1.21+) hoặc **`Custom Enchants` by TimCA** (free MIT Modrinth) *(LƯU Ý: `EcoEnchants` & `ExcellentEnchants` là trả phí!)* | Bổ sung bộ enchant Tây Du bằng YAML config! |
| **Scoreboard + TAB + Nametag + Rank** | `TAB.jar` chưa cài! Draft có `&l` + URL giả! | **`TAB` by NEZNAMY** (free Modrinth/GitHub) + **`LuckPerms`** (đã có) + **`PlaceholderAPI`** (đã có) | Xóa nháp cũ, áp config chuẩn mục 2.2 ở file `20_` |
| **Holograms 3D sắc nét** | TextDisplay reflection dễ vỡ | **`FancyHolograms`** (free Modrinth/Hangar, TextDisplay packet nhẹ!) | Không tự spawn TextDisplay nữa |
| **Quests / Cốt truyện phân nhánh** | `Quests 5.3.2` kéo `CraftLegacy` + 3 quest rỗng | **`BetonQuest`** (free, hỗ trợ hội thoại click, cắt cảnh, điều kiện, sự kiện) | Chuyển dần khỏi `Quests 5.3.2` |
| **Đa thế giới / Đảo / Dungeon** | Nhồi chung 1 map `world` vanilla xấu | **`Multiverse-Core`** (free, tách `world_hub`, `world_hoaquason`, `world_longcung`, `world_diaphu`, `world_thiendinh`, `world_taythien`, `world_survival`, `world_dungeon`) | **Gỡ bỏ hoàn toàn datapack `mcs` lỗi!** |
| **GUI tùy chỉnh đẹp (nếu cần menu config nhanh)** | Toàn 27 ô cứng trong Java | **`DeluxeMenus`** (free) kết hợp **`AmberWat/NegativeSpaceFont`** (free GitHub) + texture GUI `256×256` gốc! | Giữ Java chỉ cho **Trade Escrow** & **Craft Drill-Down 3 tầng** động! |
| **PacketEvents standalone** | Bị thiếu nên `AuthMe` tắt `ProtectInventory` | **`PacketEvents` by retrooper** (free GPL-3.0, Modrinth) | Mở khóa VFX packet-only, floating damage text & bảo vệ AuthMe! |
| **MOTD / Discord / Pregen** | MOTD xấu, Discord reflection hỏng | **`MiniMOTD`** (MIT) + **`DiscordSRV`** (GPL-3.0) + **`Chunky`** (GPL-3.0) | Xóa sạch JDA reflection trong `PhongBot`! |
| **Vũ khí/Boss 3D & VFX** | `BetterModel` 0 model TNTD, `VfxService` 22 chấm | **`BetterModel`** (đã có, MIT) + **`MythicMobs 5.14`** (đã có) + **Blockbench** + **Snowstorm** (free!) | **Đại tu toàn bộ `PhongSkills` thành Click-Combo + Multi-Layer VFX!** |

---

## 4. HỆ THỐNG TƯỚNG & KỸ NĂNG MỚI — `0.0000001/100 → 100/100` (FIX T8)

### 4.1. Cách tung chiêu (KHÔNG BAO GIỜ bắt người chơi gõ lệnh hay mở GUI!)
Học trực tiếp từ **Wynncraft** (click-combo đã kiểm chứng qua hàng triệu giờ chơi!):
1. **Ngay khi vào game lần đầu:** người chơi mở `/hero` chọn tướng → nhận ngay **1 Vũ Khí Thần Binh Tướng** (cầm tay thật, có **model 3D / texture riêng + lore chuẩn**) đặt gọn vào ô Hotbar người chơi chọn (không đè đồ!).
2. **Hai cách tung chiêu SONG SONG** (người chơi tự chọn kiểu quen trong `/settings`!):
   - **Kiểu A — Click-Combo chuẩn Wynncraft *(mặc định, cực đã tay!)*:**
     - `Chuột Phải – Phải – Phải` (`R-R-R`): **Chiêu 1** *(Sát thương chính / Đánh thường cường hóa)*
     - `Chuột Phải – Trái – Phải` (`R-L-R`): **Chiêu 2** *(Cơ động / Lướt / Tốc biến)*
     - `Chuột Phải – Trái – Trái` (`R-L-L`): **Chiêu 3** *(Khống chế / Giáp / Hỗ trợ)*
     - `Chuột Phải – Phải – Trái` (`R-R-L`): **Chiêu 4 — Tuyệt Kỹ** *(Ultimate bùng nổ!)*
     - Khi đang bấm, **ActionBar hiện trực quan ngay giữa màn hình**: `[P] – [T] – [ ? ]` kèm tiếng *click/tink* tăng dần pitch theo từng nhịp! Đủ 3 nhịp → nổ chiêu tức thì + reset bộ đếm sau `1.5s` nếu bấm dở!
   - **Kiểu B — Hotbar/Offhand tức thì *(dễ cho tân thủ!)*:**
     - Bấm **`Shift + F`** để bật chế độ chiến đấu → 4 phím **`1 / 2 / 3 / 4`** trên vũ khí tung thẳng 4 chiêu (hoặc chuột phải trên **4 Linh Bài** sáng rõ!) — **có cả biểu tượng cooldown số trực tiếp trên `ItemStack amount` (`3s` → stack 3 cái) và thanh ActionBar!**
3. **Hướng dẫn trực quan trên MỌI vũ khí (3 dòng đầu tiên của lore, KHÔNG cần đi đọc chat!):**
   - `P-P-P  Kim Cô Loạn Vũ  (15 Linh Lực · 4s)`
   - `P-T-P  Cân Đẩu Vân     (20 Linh Lực · 6s)`
   - `P-T-T  Định Thân Thuật (30 Linh Lực · 10s)`
   - `P-P-T  Đại Náo Thiên Cung (50 Linh Lực · 20s)`

### 4.2. Kiến trúc VFX 5 lớp (KHÔNG còn 22 hạt `DUST` phẳng lì!)
Mỗi kỹ năng của 10 tướng (`40` chiêu) **bắt buộc** đạt đủ **5 lớp cảm giác chiến đấu**:
1. **Lớp 1 — Khởi chiêu (`Wind-up`, `0.2–0.5s`):** Vòng pháp trận phẳng dưới chân (**`ItemDisplay` packet-only** xoay mượt bằng `Transformation` + `interpolation_duration`, texture `64×64` emissive!) + âm tụ lực tăng pitch (`BLOCK_BEACON_AMBIENT` / custom `.ogg`).
2. **Lớp 2 — Quỹ đạo (`Projectile / Slash Arc / Geometry`):**
   - Cận chiến: **Mặt phẳng vệt chém 3D (`Slash Arc ItemDisplay`)** quét theo pitch/yaw người chơi + dải hạt `SWEEP_ATTACK` / `CRIT` / `DUST_COLOR_TRANSITION` (màu tướng → trắng sáng!).
   - Tầm xa: Đường xoắn ốc kép (`double helix` toán học `cos/sin` quay theo vector hướng!) hoặc cột trụ sét/lửa cao 8–12 block.
   - Lao lướt: Để lại 3 ảnh bóng mờ (`dash afterimage` particle trail) + vệt gió `CLOUD` + đổi nhẹ FOV/tốc độ.
3. **Lớp 3 — Va chạm (`Impact`, `0.1–0.3s`):** Vòng sóng chấn động mở rộng (`expanding ring` 2 tầng `r=0.5 → 4.5m` trong 6 ticks) + `FLASH` ngắn + **hitstop / âm trầm (`ENTITY_GENERIC_EXPLODE` pitch `1.4` + `BLOCK_ANVIL_LAND` volume nhỏ)** + **hạt máu/tia lửa bật ra đúng hướng đánh!**
4. **Lớp 4 — Phản hồi mục tiêu (`Feedback`):** **Số sát thương bay `TextDisplay` packet-only** (trắng thường, vàng chí mạng, xanh lá hồi máu — qua `PacketEvents`, tắt được ở `/settings`!), nháy đỏ mob, boss bar nhấp nhẹ khi trúng phá giáp.
5. **Lớp 5 — Hậu chiêu (`Aftermath`, `1–3s`):** Khói/tro/cánh hoa đào bay tản ra quanh điểm nổ + bùa ấn debuff xoay quanh đầu quái bị trúng độc/bỏng/choáng!

> **Bắt buộc nghiệm thu:** Từng chiêu trong `40` chiêu phải có **1 đoạn clip/GIF ngắn 3 giây hoặc 3 ảnh (`Wind-up`, `Peak`, `Impact`)** — chiêu nào nhìn mờ nhạt là **`FAIL`, không được tính điểm!**

---

## 5. THIẾT KẾ GUI HIỆN ĐẠI ĐA NHIỆM & DRILL-DOWN 3 TẦNG (FIX T6 & T7)

### 5.1. Chuẩn bố cục **54 ô (`6×9`) thoáng, rộng, hiện đại** — CẤM nhét kín 27 ô!
- Dùng **Negative Space Font** (dựa trên `AmberWat/NegativeSpaceFont`) + texture nền tối **`#14161B` (Huyền Thạch Đen Mịn)** viền mảnh vàng đồng **`#C9A44C`**, **xóa sạch kính xám xấu xí** khi có pack (fallback sang `BLACK_STAINED_GLASS_PANE` mảnh không tên khi không pack!).
- **Khoảng thở bắt buộc:** chừa ít nhất **1 cột/hàng đệm** giữa tiêu đề, nội dung chính và thanh điều hướng đáy!
- **Bố cục chuẩn 6×9 (`MainMenu /tntd`):**
  - Hàng 1 (`0..8`): Header trống/tinh giản + **Ô `4` = Thẻ Hồ Sơ Nhân Vật** *(Avatar, Tên, Rank badge, Cảnh giới, Linh Thạch, Công Đức, Tiến độ Tu Vi!)*.
  - Hàng 2–4 (`9..35`): **6 Khu vực lớn cách nhau bằng khoảng trống rõ ràng** (ô `10–12`, `14–16`, `28–30`, `32–34` — **chỉ đặt ~8–10 nút cốt lõi có khoảng cách đẹp, không nhồi 25 nút!**):
    - `11` **Tướng & Chiêu Thức** (`/hero` — kèm hướng dẫn combo `P-P-P`!)
    - `13` **Bản Đồ Đảo & Phó Bản** (`/islands` → dẫn vào Drill-Down 3 tầng!)
    - `15` **Xưởng Rèn & Luyện Đan** (`/craft`)
    - `20` **Nhiệm Vụ & Cốt Truyện** (`/quests`)
    - `22` **Cửa Hàng & Đấu Giá** (mở chọn `EconomyShopGUI` `/shop` | `Auction House` `/ah` | `/trade`)
    - `24` **Kỹ Năng Đời Sống** (`/skills` — nối `AuraSkills`!)
    - `29` **Đồ Giám Tây Du** (`/codex`)
    - `31` **Phù Chú & Cường Hóa** (`/enchants`)
    - `33` **Hộp Thư & Sự Kiện** (`/mail`, `/boss`)
  - Hàng 6 (`45..53`): `45` Cài đặt (`/settings`) | `48` Hướng dẫn bằng hình (`/help`) | `49` Đóng (`✕`) | `50` Trợ lý AI (`[BotHelper-TNTD]`) | `53` Thông tin Pack/Discord.

### 5.2. Luồng **Drill-Down 3 Tầng** Đúng Ý Chủ Dự Án (`/craft` & `/islands` & Trade Items)
- **Tách rạch ròi 3 tab ở đầu trang:**
  - Tab **Chung (`General`)**: trang bị/nguyên liệu phổ thông, đan dược hồi máu, bùa tiện ích, đồ sinh tồn.
  - Tab **Đảo & Phó Bản (`Islands & Dungeons`)**: gắn trực tiếp với từng Đảo/Cõi/Dungeon!
  - Tab **Sự Kiện (`Events`)**: vật phẩm giới hạn theo mùa (Tết, Trung Thu, Vu Lan — không lẫn vào đồ thường!).
- **Tầng 1 — Chọn Đảo / Phó Bản (`54 ô`, thoáng, 1 thẻ/đảo):**
  - *Hoa Quả Sơn* (`Cấp 1–15`), *Long Cung* (`Cấp 15–30`), *Địa Phủ* (`Cấp 30–50`), *Thiên Đình* (`Cấp 50–70`), *Linh Sơn – Tây Thiên* (`Cấp 70+`).
  - Mỗi thẻ **CHỈ** hiện: Tên đảo, Cấp khuyến nghị, Số item/boss, Trạng thái mở khóa — **CẤM nhồi 20 dòng lore!**
- **Tầng 2 — Danh Mục Vật Phẩm Của Đảo *(bấm vào đảo ở Tầng 1!)*:**
  - Trên cùng có bộ lọc: `Tất cả | Vũ khí | Giáp | Pháp bảo | Nguyên liệu rơi | Đổi từ Quái/Boss`.
  - Lưới giữa thoáng `4×7` (`28` ô rộng) hiển thị **đầy đủ hình ảnh, chỉ số chính, nội tại, nguồn quái/boss rơi, độ hiếm chuẩn màu** — di chuột đọc **Lore đầy đủ 5 khối** (chuẩn Hypixel Skyblock — chi tiết ở file `20_`!).
  - Phía dưới: `45` ← Quay lại Đảo | `49` Trang `1/3` | `53` Dịch chuyển tới Đảo *(nếu đủ cấp)*.
- **Tầng 3 — Xưởng Chế Tạo / Đổi Vật Phẩm *(bấm vào 1 item bất kỳ ở Tầng 2!)*:**
  - **Ô `13`:** Thành phẩm xem trước (full lore + chỉ số `+0` vs `+12` nếu giữ Shift!).
  - **Lưới trái (`19,20,21,28,29,30,37,38,39` + mở rộng tới `12` ô):** Từng nguyên liệu cần thiết — **MỖI NGUYÊN LIỆU TỰ ĐỘNG HIỆN TRONG LORE:**
    - `Đang có: 18 / 40` (**xanh ngọc `✔ 40/40`** nếu đủ, **chu sa `✖ 18/40 (Thiếu 22)`** nếu thiếu!)
    - `Nguồn rơi: Khỉ Đá Tinh Anh · Hoa Quả Sơn`
    - *(Bấm thẳng vào nguyên liệu thiếu → nhảy ngược tới trang nguồn rơi / mở tìm trên `/ah`!)*
  - **Cột phải (`24, 33`):** Phí `Linh Thạch` + `Công Đức` (nếu có), Yêu cầu cấp đảo/cảnh giới, Tỷ lệ thành công & thanh Pity (nếu cường hóa), và nút lớn **`CHẾ TẠO / ĐỔI NGAY`** (màu xanh khi đủ `100%`, màu xám ghi rõ lý do khi thiếu!).
  - **Phía dưới (`45`):** ← Quay lại danh sách Đảo.

---

## 6. KẾ HOẠCH TẢI MAP ĐẸP & SỬA RESOURCE PACK TÀNG HÌNH (FIX T4 & T8)

### 6.1. Dẹp bỏ map cũ lỗi — Quy trình tải map thật chất lượng cao
1. **Dừng hẳn việc vá trên `world` vanilla + gỡ bỏ datapack `mcs` lỗi!**
2. **Tạo các world riêng qua `Multiverse-Core`:**
   - `world_hub` — **Main Lobby** tải map Đảo Nổi Á Đông chất lượng cao từ PlanetMinecraft/Modrinth (kiểm tra license free-to-use, ghi tác giả vào `CREDITS.md`!).
   - `world_hoaquason` — Núi rừng, thác nước, Thủy Liêm Động, làng cổ (map đảo núi Á Đông thật!).
   - `world_longcung` — Cung điện **dưới đáy biển** (tuyệt đối không dùng đền sa mạc Y=65!).
   - `world_diaphu`, `world_thiendinh`, `world_taythien`, `world_survival`, `world_dungeon`, `world_arena`.
3. **Danh sách nguồn map miễn phí đã tìm thấy ở bước nghiên cứu (chi tiết + từ khóa + quy trình quét an toàn trong file `20_`):**
   - *Fantasy Chinese Lobby* by **Pohorek** (PlanetMinecraft — có world + `.schem` đảo nổi, cây hoa đào, tượng hồ ly, chỗ đặt portal!).
   - *Asian Sanctum* (PlanetMinecraft — có nội thất đầy đủ!).
   - *Updated Chinese Pagoda 1.21+* by **SasakaBone** (PlanetMinecraft).
   - *Chinese Flying Island Tower* (Modrinth — tháp cổ đảo bay + hang kho báu ngầm!).
   - *ZhengSZ's Wonderland – Blue Orchid* (Modrinth — quần thể Đạo giáo + lăng mộ dungeon ngầm!).
4. **Quy trình an toàn trước khi nạp bất kỳ map/schematic nào:** kiểm tra quyền sử dụng → quét command block/entity/container OP/spawner ẩn → test load ở staging riêng → chỉnh `spawn` + `WorldGuard` + đặt NPC **`FancyNpcs`** đúng chỗ!

### 6.2. Vì sao Resource Pack & Model 3D biến mất + cách sửa dứt điểm
1. **Lỗi đã xác minh:** `server.properties` để trống **`resource-pack=`** và **`resource-pack-sha1=`**, đồng thời `PhongOps/config.yml` trỏ sai về **`STAGING/PACK_PREVIEW_V2`** thay vì `tntd_pack_full.zip`!
2. **Sửa dứt điểm:**
   - Trỏ `PhongOps` (hoặc CDN **GitHub Releases / Cloudflare Pages** khi mở online!) thẳng tới **`tntd_pack_full.zip`**.
   - **Tự động điền đủ 4 dòng trong `server.properties`:** `resource-pack=<URL>`, `resource-pack-sha1=<SHA1 40 hex>`, `resource-pack-id=<UUIDv5>`, `resource-pack-prompt=<Thông điệp tiếng Việt ngắn gọn>` (khi test local: `http://127.0.0.1:8123/tntd_pack_full.zip`).
   - Kiểm chứng trên client `1.21.11` thật: **mở túi đồ chụp 1 ảnh thấy rõ 27 icon + vũ khí 3D + font badge + khung GUI mới!**
   - Với `BetterModel`: tải/dựng `.bbmodel` thật chuẩn Tây Du (thay 3 mẫu mặc định `blue_wizard`/`demon_knight`/`steve`) và gắn thẳng vào mob `MythicMobs` — **chụp ảnh đứng cạnh boss mới tính điểm!**

---

## 7. THANG CHẤM ĐIỂM LẠI — TỪ `1/100` ĐI ĐÚNG TỪNG BẬC THỰC CHẤT

Không bao giờ tự chấm `72/100` nữa! Áp dụng **5 Cổng Sự Thật (`Truth Gates`)** — thiếu ảnh/clip client thật thì **điểm tối đa bị khóa cứng!**

| Giai đoạn | Điều kiện BẮT BUỘC (thiếu 1 mục = KHÔNG qua cổng!) | Trần điểm tối đa |
|---|---|---:|
| **Hiện tại (`2026-12-25`)** | Backend Java có test nhưng UX/NPC/Pack/Map/Skills/TAB sụp đổ thực tế | **`1 / 100`** *(điểm thật của Chủ)* |
| **Gate A — Hết lỗi đập vào mắt** | Gỡ `PhongNpc`→`FancyNpcs`+`SkinsRestorer` (13 NPC skin riêng + tên sạch + bấm mở GUI 0 lỗi!), sửa `TextStyle` hết IPA tofu, cài `TAB.jar` + LuckPerms rank sạch, `server.properties` nạp `resource-pack` hiện thật trong game! | `<= 25 / 100` |
| **Gate B — Dùng đúng hệ plugin chuẩn + Map tải thật** | Cài `EconomyShopGUI`, `Auction House (GPL-3.0)`, `SuperEnchants`, `FancyHolograms`, `PacketEvents`, `BetonQuest`, `Multiverse-Core`, `MiniMOTD`, `Chunky`, `DiscordSRV`; tải & nạp map Lobby + Hoa Quả Sơn thật (0 lỗi `mcs` datapack!); đổi toàn bộ lệnh sang tiếng Anh (giữ `/tntd`), 0 `tellraw` spam! | `<= 48 / 100` |
| **Gate C — Skills Click-Combo + VFX 5 lớp + Drill-Down GUI 54 ô** | 10 tướng chơi bằng `R-R-R`/`R-L-R`/`R-L-L`/`R-R-L` + hotbar `1-4`, **40/40 chiêu** có clip 5 lớp VFX/SFX rõ đẹp; `/craft` & `/islands` đúng Drill-Down 3 tầng có **`có/cần`**; GUI 54 ô có texture NegativeSpaceFont + 24/24 ảnh client Scale 2/3/4 PASS! | `<= 72 / 100` |
| **Gate D — Boss 3D + Nội dung + Cộng đồng** | 5+ Boss `BetterModel` 3D thật (không phải `demon_knight` mẫu!), Hồi 1 cốt truyện `BetonQuest`, tích hợp `AuraSkills` Việt hóa, Economy cân bằng + chống dupe 2 người chơi thật, Web/Discord live, Owner `D1`/2FA/HTTPS/Backup 3-2-1! | `<= 88 / 100` |
| **Gate E — 30 người chơi + `spark` + Vận hành ổn định 30 ngày** | Benchmark `spark` 30 người `TPS >= 19.5 / MSPT p95 <= 35ms`, Restore Drill thật `< 30p`, 0 lỗi nghiêm trọng trong 30 ngày Beta thật + re-audit độc lập của Chủ đạt `>= 95/100`! | **`95–100 / 100`** |

> **Tài liệu kèm theo bắt buộc đọc ngay:** [`20_PLUGIN_GUI_MAP_VFX_REFERENCE_PACK.md`](file:///C:/Users/ASUS/Desktop/TNTD_WORKSPACE/DOCUMENTATION/20_PLUGIN_GUI_MAP_VFX_REFERENCE_PACK.md) (chứa toàn bộ wireframe 54 ô, YAML `TAB`/`LuckPerms`/Rank, mẫu Lore Hypixel/Wynncraft, danh sách plugin + map + video YouTube học tập, bảng lệnh tiếng Anh→Việt, và cấu hình fix Resource Pack!).
