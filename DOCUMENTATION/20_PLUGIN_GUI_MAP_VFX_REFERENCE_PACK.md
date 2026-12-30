# 20. SỔ TAY THAM CHIẾU CHUẨN SERVER LỚN — PLUGIN, GUI 54 Ô, RANK, LORE, SCOREBOARD, MAP, VFX & YOUTUBE

> Đồng bộ với [`19_MASTER_OVERHAUL_SPEC_V2.md`](file:///C:/Users/ASUS/Desktop/TNTD_WORKSPACE/DOCUMENTATION/19_MASTER_OVERHAUL_SPEC_V2.md) (`2026-12-25`).  
> **Mục tiêu:** Cầm tài liệu này vào làm **được ngay từng chi tiết**, bám sát cách làm của các server top thế giới (*Hypixel Skyblock, Wynncraft, Origin Realms*) — **100% miễn phí & hợp pháp**, không tự chế đồ xấu!

---

## 1. DANH SÁCH PLUGIN CHUẨN CẦN TẢI (FREE / OSS — PAPER 1.21.11)

> **Cảnh báo bản quyền & chi phí:** Đã kiểm tra trực tiếp trên web ngày `2026-12-25`. Các plugin trả phí (`ExcellentEnchants`, `EcoEnchants`, `zAuctionHouse`, `AxAuctions`, `ItemsAdder`, `Nexo`, `ModelEngine`) được **ghi rõ `PAID` — tuyệt đối KHÔNG tải crack/leak**, dùng ngay bản miễn phí bên dưới!

| Nhóm | Plugin nên cài (MIỄN PHÍ) | Nguồn chính chủ | Thay thế cái gì | Vai trò cụ thể |
|---|---|---|---|---|
| **Shop** | **`EconomyShopGUI`** (Free, Gypopo) | Modrinth / Hangar | Shop NPC tự chế xấu | `/shop`, `/sell hand`, `/sell all`, `/worth`, quản trị ngay trong game, chặn item `tntd:*` |
| **Auction House** | **`Auction House Plugin`** (ElaineQheart, **GPL-3.0**) | Modrinth / Hangar (`1.21.11`!) | `MarketGui` tự chế | `/ah` mua/bán người chơi, async Paper, Vault tích hợp *(thay cho `zAuctionHouse`/`AxAuctions` trả phí)* |
| **Enchants** | **`SuperEnchants`** (Hangar, 85+ enchants YAML) hoặc **`Custom Enchants`** (TimCA, **MIT**, Modrinth) | Hangar / Modrinth | Chưa có enchant phong phú | `/enchants`, phù chú đa dạng cho vũ khí/giáp/công cụ *(thay cho `EcoEnchants`/`ExcellentEnchants` trả phí; hoặc `EnchantsSquared` free trên SpigotMC)* |
| **Skills đời sống** | **`AuraSkills 2.4.2`** *(ĐÃ CÀI SẴN trong `plugins/`!)* | Modrinth / Hangar | Tự viết skill khai khoáng thừa | `/skills` Việt hóa 100%, Stats (Sức mạnh, Sinh lực, Trí tuệ, Chí mạng), Farming/Mining/Fishing/Combat |
| **NPC** | **`FancyNpcs`** + **`SkinsRestorer`** | Modrinth / Hangar | **Gỡ `PhongNpc` lỗi `Index 5` & 13 con Alex!** | Mỗi NPC 1 skin Tây Du riêng, tên MiniMessage sạch, bấm chuột phải mở GUI/Shop/Quest mượt! |
| **Hologram** | **`FancyHolograms`** | Modrinth / Hangar | TextDisplay reflection dễ vỡ | Hologram TextDisplay packet siêu nhẹ trên đầu NPC, cổng đảo, BXH Hub |
| **Scoreboard & TAB** | **`TAB` by NEZNAMY** *(chưa cài!)* | Modrinth / Hangar / GitHub | Nháp `TAB/config.yml` mồ côi | Sidebar hiện đại ≤ 9 dòng, Tablist phân nhóm, Nametag màu sạch, bossbar, hỗ trợ PlaceholderAPI & gradient hex |
| **GUI cấu hình nhanh** | **`DeluxeMenus`** (Free) + **`AmberWat/NegativeSpaceFont`** | SpigotMC / GitHub | Các GUI tĩnh viết cứng Java | Tạo nhanh **Menu 54 ô** (`/tntd`, `/help`, `/guide`, `/islands`) phủ **texture GUI tùy chỉnh gốc**! |
| **Packet & Bảo vệ Auth** | **`PacketEvents`** (retrooper, **GPL-3.0**) | Modrinth / GitHub | Thiếu nên AuthMe tắt `ProtectInventory` | Sửa cảnh báo AuthMe, render **Slash Arc / Pháp trận / Floating Damage Text** 100% packet-only (0 lag server!) |
| **Quest & Cốt truyện** | **`BetonQuest`** (Free, GPL-3.0) | Modrinth / GitHub | `Quests 5.3.2` (`CraftLegacy`) | Hội thoại click chọn nhánh, cutscene, nhiệm vụ 81 Kiếp nạn thật! |
| **Đa thế giới** | **`Multiverse-Core`** (Free) | Modrinth / Hangar | Nhồi chung 1 map `world` vanilla | Tách riêng `world_hub`, `world_hoaquason`, `world_longcung`, `world_diaphu`, `world_thiendinh`, `world_taythien`, `world_survival`, `world_dungeon` |
| **MOTD / Discord / Pregen** | **`MiniMOTD`** (MIT) · **`DiscordSRV`** (GPL-3.0) · **`Chunky`** (GPL-3.0) | Modrinth / Hangar | MOTD thô & JDA reflection hỏng | MOTD 2 dòng cân đẹp, chat/role/ticket Discord an toàn, pregen chunk chống lag |
| **Đã có giữ lại** | `Paper 1.21.11`, `LuckPerms`, `VaultUnlocked`, `PlaceholderAPI`, `EssentialsX`, `WorldEdit`, `WorldGuard`, `GriefPrevention`, `GrimAC`, `AuthMe`, `CoreProtect`, `BetterModel`, `MythicMobs` *(thay bản local bằng bản chính chủ!)*, `BlueMap`, `spark`, `GravesX`, `Veinminer`, `TimberReplant` | Official | — | Phần lõi vững đã chọn đúng |

> **Cái gì NÊN giữ code Java riêng của TNTD?** Chỉ 4 thứ thật sự tạo bản sắc độc quyền:
> 1. **`PhongCore`** (TextStyle chuẩn, Database v8, AuthGate, Settings, NotifyService, `ItemCodec`, `MenuService` động cho Trade/Craft).
> 2. **`PhongSkills` + `PhongRpg`** (Hệ **10 tướng × 40 chiêu Click-Combo Wynncraft + VFX 5 lớp** + Cảnh giới tu vi).
> 3. **`PhongCraft`** (Hệ **Drill-Down 3 tầng Đảo → Item → Công thức có/cần** + Pity `+7→+12`!).
> 4. **`PhongEconomy` (chỉ Escrow `/trade`, `/mail`, Dual Currency `CĐ`, `/lock`)** + **`PhongBot`** (AI Helper/Admin async).

---

## 2. CHUẨN RANK, SCOREBOARD, TAB & ITEM LORE (SAO CHÉP ÁP DỤNG NGAY!)

### 2.1. Quy tắc Rank & Chữ (FIX T1 — hết tofu vĩnh viễn!)
- **TUYỆT ĐỐI KHÔNG** chạy `smallCaps()` lên tiếng Việt có dấu (`ă â đ ê ô ơ ư + thanh`).
- **Bộ 6 Rank `LuckPerms` chuẩn (khi chưa bật Resource Pack bitmap badge — sạch 100%, 0 bold, 0 tofu!):**

| Group | Priority | Prefix (ASCII small-caps gọn + màu dịu) | Nhãn đầy đủ tiếng Việt (hiện ở hover/TAB) |
|---|---:|---|---|
| `owner` | 100 | `&#E26D5C[ᴏᴡɴᴇʀ] &#F5ECE0` | Chủ Máy Chủ (`A_PhongVN`) |
| `admin` | 90 | `&#E89A5A[ᴀᴅᴍɪɴ] &#F5ECE0` | Quản Trị Viên |
| `mod` | 80 | `&#5FC29B[ᴍᴏᴅ] &#F5ECE0` | Điều Hành Viên |
| `builder` | 70 | `&#B58BE8[ʙᴜɪʟᴅᴇʀ] &#F5ECE0` | Kiến Trúc Sư |
| `vip` | 50 | `&#E8C15A[ᴠɪᴘ] &#F5ECE0` | Hộ Pháp *(thẩm mỹ phi-P2W!)* |
| `default` | 10 | `&#9DA3AE[ᴍᴇᴍʙᴇʀ] &#EAE4D6` | Tu Sĩ |

*(Khi ĐÃ tải Resource Pack: thay bằng **Bitmap Font Badge** `\uE010..\uE015` vẽ viền bo góc chữ tiếng Việt sắc nét `[CHỦ]`, `[QUẢN TRỊ]`, `[ĐIỀU HÀNH]`, `[KIẾN TẠO]`, `[HỘ PHÁP]`, `[TU SĨ]` — học trực tiếp từ **Origin Realms**!)*

### 2.2. Bảng màu **Eastern Fantasy + Rarity chuẩn Hypixel Skyblock** (độ tương phản WCAG cao trên nền chat tối!)
| Bậc độ hiếm | Hex | Nhãn (không bold mặc định, kèm icon mù màu!) |
|---|---|---|
| Phàm Phẩm (Common) | `#E0E0E0` | `• Phàm Phẩm` |
| Lương Phẩm (Uncommon) | `#5FC29B` | `◆ Lương Phẩm` |
| Linh Phẩm (Rare) | `#69B8E8` | `▲ Linh Phẩm` |
| Bảo Phẩm (Epic) | `#B58BE8` | `★ Bảo Phẩm` |
| Thần Phẩm (Legendary) | `#E8C15A` | `❖ Thần Phẩm` |
| Tiên Phẩm (Mythic) | `#F07BC2` | `✦ Tiên Phẩm` |
| Cảnh báo / Boss | `#E26D5C` | `⚠` |

### 2.3. Mẫu **`TAB/config.yml`** chuẩn hiện đại (tối giản, thoáng, **0 bold thừa, 0 `────`, 0 URL giả!**)
```yaml
header-footer:
  enabled: true
  header:
    - ""
    - "&#E8C15AThiếu Niên Tây Du  &#5B6270·  &#9DA3AE%tntd_zone_name%"
    - ""
  footer:
    - ""
    - "&#9DA3AETrực tuyến &#EAE4D6%online%  &#5B6270|  &#9DA3AEPing &#5FC29B%ping%ms  &#5B6270|  &#9DA3AEKênh chính &#E8C15A/tntd"
    - "&#6E7582Cộng đồng phi-P2W · Chúc bạn hành trình vui vẻ!"
    - ""

scoreboard:
  enabled: true
  hidden-by-default: false
  respect-other-plugins: true
  scoreboards:
    default:
      title: "&#E8C15ATNTĐ &#5B6270· &#EAE4D6Tây Du"
      lines:
        - "&#5B6270%server_time_dd/MM%  %tntd_zone_short%"
        - ""
        - "&#EAE4D6%player_name%"
        - "&#9DA3AECảnh giới  &#E8C15A%tntd_bac_ten%"
        - "&#9DA3AETướng      &#69B8E8%tntd_tuong%"
        - ""
        - "&#E8C15A◆ &#EAE4D6%tntd_lt_short% &#9DA3AELT"
        - "&#5FC29B☯ &#EAE4D6%tntd_cd% &#9DA3AECĐ"
        - ""
        - "&#9DA3AEMục tiêu   &#EAE4D6%tntd_quest_short%"
        - ""
        - "&#6E7582Mở menu: &#EAE4D6/tntd"
```
*(Ghi chú quan trọng: **không dùng IPA small-caps lên tiếng Việt có dấu** — dùng `Thiếu Niên Tây Du` tiếng Việt sạch; đã bỏ URL giả `Www.ThieuNienTayDu.vn` khỏi file staging `TAB/config.yml` tới khi có tên miền thật!)*

### 2.4. Mẫu **Lore Vật Phẩm Chuẩn** *(học trực tiếp từ Hypixel Skyblock + Wynncraft)*
```text
❖ Như Ý Kim Cô Bổng +7                 <-- Tên màu theo độ hiếm, <!italic>, không bold
Thần Phẩm · Vũ Khí · Hoa Quả Sơn       <-- Loại · Nguồn gốc (xám nhạt #9DA3AE)

⚔ Sát thương: +142 (+28)               <-- Khối chỉ số thẳng hàng, icon rõ
✦ Chí mạng: +18%
⚡ Tốc đánh: +12%
◆ Linh lực tối đa: +60

Kim Cô Loạn Vũ  [P-P-P]                <-- Chiêu thức + PHÍM BẤM ngay trong lore!
Quét vòng gậy rộng 4m, gây 180% công.
Hồi chiêu: 4s · Tiêu hao: 15 Linh lực

Cân Đẩu Vân  [P-T-P]
Lướt 9m về phía trước, né sát thương.
Hồi chiêu: 6s · Tiêu hao: 20 Linh lực

"Định hải thần châm trấn giữ Đông Hải." <-- Tối đa 1 dòng nghiêng xám (#7A818E)

Cường hóa: +7/12 · Pity: 15% [|||..]   <-- Metadata tiến độ gọn
Khóa khi trang bị · /lock để bảo vệ    <-- Trạng thái an toàn
```

---

## 3. WIREFRAME 54 Ô (`6×9`) — GIAO DIỆN HIỆN ĐẠI, THOÁNG, DRILL-DOWN 3 TẦNG

*(Ký hiệu: `.` = nền tối trống / khoảng thở không rác chữ; `[X]` = nút tương tác rõ ràng)*

### 3.1. `/tntd` — Đại Sảnh Menu (`54` ô, cách đều, đa nhiệm!)
```text
Hàng 0:  .   .   .   .  [HO_SO]  .   .   .   .      (4 = Avatar, Cảnh giới, LT, CĐ, XP)
Hàng 1:  .   .   .   .     .     .   .   .   .      (Hàng khoảng thở!)
Hàng 2:  . [TUONG]  .  [DAO_PB]  .  [REN]    .      (10=Tướng/Combo, 13=Đảo&PB, 16=Rèn 3 tầng)
Hàng 3:  . [NV]     .  [SHOP_AH] .  [KY_NANG].      (19=Nhiệm vụ, 22=Shop+AH+Trade, 25=AuraSkills)
Hàng 4:  . [DO_GIAM].  [PHU_CHU] .  [THU_SK] .      (28=Codex, 31=Enchants, 34=Hộp thư/Boss)
Hàng 5: [CD] .   .  [HUONG_DAN][DONG][AI] .  . [DC] (45=Settings, 48=Guide, 49=Đóng, 50=AI, 53=Discord)
```

### 3.2. `/craft` — **Tầng 1: Chọn Nhánh & Đảo/Dungeon (`54` ô)**
```text
Hàng 0:  .  [TAB: CHUNG]  .  [TAB: ĐẢO & DUNGEON]  .  [TAB: SỰ KIỆN]  .   .  [TÌM]
Hàng 1:  .   .   .   .   .   .   .   .   .          (khoảng thở!)
Hàng 2:  .  [HOA_QUA_SON] . [LONG_CUNG] . [DIA_PHU] .
Hàng 3:  .  [THIEN_DINH]  . [TAY_THIEN] . [PB_THAP] .
Hàng 4:  .   .   .   .   .   .   .   .   .          (khoảng thở!)
Hàng 5: [BACK]  .   .   .  [TRANG]  .   .   . [DONG]
```

### 3.3. `/craft` — **Tầng 2: Vật phẩm của Đảo `Hoa Quả Sơn` (`54` ô — bấm từ Tầng 1)**
```text
Hàng 0: [ĐẢO: HOA QUẢ SƠN]  [Tất cả] [Vũ khí] [Giáp] [Nguyên liệu] [Rơi từ Boss]  .  [TÌM]
Hàng 1:  .  [IT1] [IT2] [IT3] [IT4] [IT5] [IT6] [IT7]  .
Hàng 2:  .  [IT8] [IT9] [I10] [I11] [I12] [I13] [I14]  .
Hàng 3:  .  [I15] [I16] [I17] [I18] [I19] [I20] [I21]  .
Hàng 4:  .   .     .     .     .     .     .     .     .
Hàng 5: [← ĐẢO]  .   .   [TRANG TRƯỚC] [1/3] [TRANG SAU]   .  [DỊCH CHUYỂN TỚI ĐẢO] [DONG]
```
*(Di chuột lên từng `IT`: hiện **đầy đủ chỉ số + lore chuẩn mục 2.4** + dòng `► Bấm để xem công thức & nguyên liệu đang có`!)*

### 3.4. `/craft` — **Tầng 3: Xưởng Chế Tạo 1 Vật Phẩm (`54` ô — bấm từ Tầng 2)**
```text
Hàng 0:  .   .   .   .  [XEM TRƯỚC THÀNH PHẨM]  .   .   .   .
Hàng 1:  .  [NL1] [NL2] [NL3]   .   .  [CHI_PHI_LT_CD]  .   .
Hàng 2:  .  [NL4] [NL5] [NL6]  [→]     [YEU_CAU_CAP]    .   .
Hàng 3:  .  [NL7] [NL8] [NL9]   .   .  [CHE_TAO_NGAY]   .   .
Hàng 4:  .   .     .     .      .   .  [BUA_HO_KHI*]    .   .   (*nếu cường hóa ≥ +7)
Hàng 5: [← DANH MỤC ĐẢO]  .  [MUA NL THIẾU /ah]  .  [DONG]  .   .   .  [CÁCH KIẾM]
```
- **Mỗi ô `NL` (`1..9/12`) bắt buộc hiện trong lore:** `Đang có: ✔ 40/40` hoặc `✖ 18/40 (Thiếu 22)` — tính **gộp cả Túi Đồ + Kho Nguyên Liệu**! Bấm vào nguyên liệu thiếu → mở trang nguồn rơi/quái rơi ngay!

---

## 4. NGUỒN MAP MIỄN PHÍ ĐÃ TÌM KIẾM & QUY TRÌNH KIỂM DUYỆT AN TOÀN

| Khu vực TNTD | Ứng viên map/schematic MIỄN PHÍ (đã kiểm web `2026-12-25`) | Nguồn | Cần kiểm trước khi nạp |
|---|---|---|---|
| **Main Lobby (`world_hub`)** | *Fantasy Chinese Lobby* by **Pohorek** (đảo nổi, kiến trúc cổ Á Đông, cây đào, tượng hồ ly, portal + `.schem`!) | PlanetMinecraft | Xem license tác giả, ghi công `CREDITS.md`, quét command block! |
| **Hoa Quả Sơn (`world_hoaquason`)** | *Chinese Flying Island Tower* (đảo bay + tháp cổ + hang kho báu ngầm) / *Updated Chinese Pagoda 1.21+* by **SasakaBone** | Modrinth / PlanetMinecraft | Verify 1.21.11 block conversion, đặt spawn + `WorldGuard` |
| **Đền / Phó Bản (`world_dungeon`)** | *Asian Sanctum [Full Interior]* / *ZhengSZ's Wonderland – Blue Orchid* (Đạo giáo + lăng mộ dungeon ngầm!) | PlanetMinecraft / Modrinth | Quét spawner/loot OP/datapack lỗi trước khi dùng |
| **Long Cung (`world_longcung`)** | Tìm thêm từ khóa `"underwater temple palace" OR "atlantis chinese palace" 1.21 schematic free` | PlanetMinecraft / Modrinth | **PHẢI nằm dưới mực nước biển / mái vòm kính xanh**, bỏ đền sa mạc Y=65! |
| **Thiên Đình / Tây Thiên / Địa Phủ** | Tìm từng bộ có **cùng bảng màu gỗ đỏ–ngọc–vàng** (Thiên Đình: đảo mây trắng vàng; Địa Phủ: hang đá đen bazan + đèn lồng đỏ) | PlanetMinecraft / Modrinth | Kiểm tra 0 `mcs` datapack lỗi `1.21.11`! |

---

## 5. NGUỒN HỌC TẬP YOUTUBE & TÀI LIỆU CHÍNH THỨC ĐÃ KIỂM CHỨNG

| Chủ đề cần học theo | Kênh / Nguồn cụ thể | Từ khóa tìm nhanh trên YouTube / GitHub |
|---|---|---|
| **Custom GUI Texture + DeluxeMenus + Negative Space Font** | **CraftedCroix** (YouTube) + **`AmberWat/NegativeSpaceFont`** (GitHub) | `Minecraft Custom GUI DeluxeMenus ItemsAdder tutorial` · `github AmberWat NegativeSpaceFont` |
| **TAB Scoreboard, Gradient, Layout hiện đại** | **CraftedCroix** (YouTube) + **`NEZNAMY/TAB` GitHub Wiki** | `Design an Awesome SCOREBOARD for your Minecraft Server TAB plugin` |
| **MythicMobs Skill, Mechanics, Targeters, Conditions** | **`MythicCraft Wiki`** (`mythiccraft.io`) + cộng đồng Discord MythicCraft | `MythicMobs advanced skills tutorial` · `MythicMobs VFX ModelEngine guide` |
| **3D Boss Animation + Particle Keyframes** | **Blockbench** + **ArtsByKev** (YouTube) | `ArtsByKev How to add Particle Systems & Sound Effects with Keyframe Events Blockbench` |
| **Custom Particles Geometry (beam, ring, vortex)** | **Snowstorm** (`snowstormapp.com`, JannisX11) | `Minecraft bedrock particle tutorial Snowstorm` |
| **FancyNpcs + SkinsRestorer (skin, tên, click action)** | **`fancyinnovations.com`** docs | `FancyNpcs SkinsRestorer setup 1.21` |
| **Lore / Rarity / Collection / Drill-Down GUI** | **Hypixel Skyblock** (`/sb`, Bazaar, Crafting, Collections) & **Wynncraft** (Spell combos `R-R-R`, `R-L-R`, `R-L-L`, `R-R-L`) | Xem ảnh chụp thật `/sb` menu, Dungeon Item Lore, Bazaar, Wynncraft Spell Cast HUD |

---

## 6. SỬA NGAY 2 LỖI CỰC NHỎ NHƯNG LÀM MÙ CẢ GAME (KHI BẠN CHO PHÉP BẮT TAY LÀM)
1. **Gắn `resource-pack` vào `server.properties` + trỏ `PhongOps/config.yml` `assets-dir` đúng `tntd_pack_full.zip`** → Pack & icon lập tức xuất hiện khi vào game!
2. **Sửa dòng `NpcGui.java:47` (`a[5]` → `a[4]`)** chỉ để tạm hết crash trong lúc chuyển hẳn sang **`FancyNpcs` + `SkinsRestorer`**, đổi `npc_profile.json` khỏi Alex slim, và **tắt `keepAccentedUnchanged=false` trong `TextStyle.java`** (`setKeepAccentedUnchanged(true)` — hết ngay IPA tofu tiếng Việt)!
3. **Tải cài bộ plugin miễn phí chuẩn ở mục 1** (`TAB`, `EconomyShopGUI`, `Auction House ElaineQheart`, `SuperEnchants`/`Custom Enchants`, `FancyNpcs`, `SkinsRestorer`, `FancyHolograms`, `PacketEvents`, `BetonQuest`, `Multiverse-Core`, `DeluxeMenus`, `MiniMOTD`) → dẹp bỏ 70% giao diện xấu tự chế!
4. **Dừng mở console ngầm** — luôn tuân thủ yêu cầu: *khi nào bạn nhắn mở thì mới mở trực tiếp trước màn hình!*
