# 23. OVERHAUL V2 — LỘ TRÌNH THỰC THI GATE A → GATE E (CHECKLIST CODE/CONFIG/PLUGIN/MAP)

> **Mục tiêu:** Nâng từ **điểm thực tế trong game `1/100` (bị chủ bác bỏ `72.0/100` backend)** lên **≥ 90–100/100** bằng bằng chứng ảnh/video thực tế của chủ dự án.
> **Ràng buộc bất biến:**
> - KHÔNG đụng `DOCUMENTATION\15_COMPREHENSIVE_AUDIT_READONLY\` (68 file gốc, baseline 34.5/100).
> - KHÔNG đọc/đụng `SECRETS\`.
> - KHÔNG sửa production `SERVER_PAPER\` khi chưa có lệnh rõ ràng.
> - KHÔNG bật console server ẩn hay tự động bật khi chủ chưa bảo.
> - Chỉ dùng plugin/map miễn phí/giấy phép mở (ghi credit vào `ASSET_LICENSE_LEDGER.csv`), KHÔNG crack plugin trả phí.

---

## GATE A — CẤP CỨU TỨC THỜI (SỬA 8 LỖI CHẾT NGƯỜI THỰC TẾ `T1–T4`, `T8`)

### A1. Sửa lỗi crash NPC `ArrayIndexOutOfBoundsException: Index 5 out of bounds for length 5`
- **File:** `PROJECTS\PhongNpc\src\main\java\vn\tntd\npc\NpcGui.java`
- **Bằng chứng log (`22:38:11`, `22:39:52`, `22:57:42`):** `NpcGui.openGui(NpcGui.java:47)` đọc `(String) a[5]` trong khi mỗi hàng mảng `actions[][]` chỉ có **5 phần tử (chỉ số `0..4`)**: `{slot, Material, name, loreList, actionString}`.
- **Sửa tối thiểu (khi được duyệt code):**
  - Dòng 47: đọc hành động là `(String) a[4]` (không phải `a[5]`).
  - Dòng 49: đọc lore (nếu có) là `(List<String>) a[3]` (không phải `a[4]`), đồng thời deserialize màu legacy (`LegacyComponentSerializer.legacySection()`) thay vì `Component.text(raw)`.
  - Thêm try/catch có log `Diag.warn` và unit test `NpcGuiTest` kiểm tra mở 13 NPC không ném lỗi.
- **Kiểm chứng:** Bấm chuột phải cả 13 NPC → mở GUI thương nhân/gợi ý **không crash**, giao dịch được với NPC thương nhân.

### A2. Sửa lỗi NPC thành "cả mớ Alex" + không có tên + không giao tiếp
- **Bằng chứng:**
  - `STAGING\P27_TEST_READY\plugins\PhongNpc\npc_profile.json:7` giải mã base64 ra `"model": "slim"` (Alex tay mảnh) dùng chung cho cả 13 NPC.
  - `NpcService.java:138,154`: hardcode `setDescription("NPC A_PhongVN")` và `setCustomNameVisible(false)`.
  - `NpcService.java:424`: `"§6✦ §f" + d.name` nhét thẳng vào `Component.text(...)` làm hiện ký tự `§6✦ §f` thô hoặc bị mất màu.
- **Phương án chuẩn (chủ chọn ở D11):**
  - **Khuyến nghị:** Gỡ `PhongNpc` tự chế khỏi staging, cài **`FancyNpcs` + `SkinsRestorer`** (miễn phí, Modrinth/Hangar) + **`FancyHolograms`**:
    - Mỗi NPC có tên tiếng Việt có dấu rõ ràng (VD: `Thương Nhân Chu Minh`, `Sứ Giả Thiên Đình`, `Chưởng Môn Ngũ Hành Sơn`), skin nhân vật nhập vai đúng bối cảnh Tây Du (tải skin công khai hợp lệ hoặc lấy từ SkinRestorer/SkinSeed + ghi nguồn), tên luôn hiện (`custom_name_visible: true`) không bị `slim` mặc định.
    - Gắn hành động `click: run_command` qua `DeluxeMenus` 54 ô hoặc `FancyNpcs` `actions`.
    - `FancyHolograms` hiển thị bảng tên + mô tả ngắn phía trên đầu, không dùng tellraw spam.
  - **Phương án tạm nếu giữ `PhongNpc`:** Sửa `npc_profile.json` `slim → classic`; bỏ `setCustomNameVisible(false)` thành `true`; sửa `NpcService.java:424` dùng `LegacyComponentSerializer.legacyAmpersand()` cho màu; khôi phục action `a[4]`/`a[3]`.
- **Kiểm chứng:** Vào game thấy 13 NPC có tên tiếng Việt riêng biệt, skin khác nhau (0 Alex trùng lặp), bấm chuột phải mở GUI tương tác giao dịch/nhiệm vụ.

### A3. Sửa chữ tiếng Việt bị lỗi small-caps (T1)
- **File:** `PROJECTS\PhongCore\core-api\src\main\java\vn\aphongvn\phong\api\TextStyle.java`
- **Nguyên nhân:** Dòng `32` đặt `keepAccentedUnchanged = false`; hàm chuyển small-caps thay nguyên âm có dấu tiếng Việt bằng ký tự IPA/combining mark không tồn tại precomposed → lỗi font / dấu bay lơ lửng.
- **Sửa:**
  1. Đặt `keepAccentedUnchanged = true` — **tuyệt đối không biến đổi các ký tự tiếng Việt có dấu (`ă, â, đ, ê, ô, ơ, ư, à, á, ả, ã, ạ...`) sang small-caps**.
  2. Small-caps ASCII **CHỈ dùng cho thẻ/quân hàm ngắn tiếng Anh** (`[ᴏᴡɴᴇʀ]`, `[ᴀᴅᴍɪɴ]`, `[ᴍᴏᴅ]`, `[ʜᴇʟᴘᴇʀ]`, `[ʙᴜɪʟᴅᴇʀ]`, `[ᴠɪᴘ]`, `[ᴍᴇᴍʙᴇʀ]`) hoặc thay bằng **badge bitmap font trong Resource Pack** (`\uE010..\uE016`, thấy trong `badge atlas` đã sinh).
  3. Tiêu đề GUI/scoreboard/tablist: viết **chữ thường có dấu chuẩn** (VD: `Thiếu Niên Tây Du`, `Tôn Ngộ Không`, `Linh Thạch`), **KHÔNG viết HOA + KHÔNG in đậm (`&l`/`§l`)**.
  4. Mở rộng `/uitest diacritics` kiểm tra đủ bộ dấu tiếng Việt trên GUI 54 ô & chat.
- **Kiểm chứng:** Chụp ảnh 4 khung: chat, scoreboard, tablist, tooltip item — tiếng Việt đủ dấu sắc nét, 0 ký tự lỗi.

### A4. Sửa Resource Pack không được tải + 3D models không hiện (T8)
- **Bằng chứng:**
  - `STAGING\P27_TEST_READY\server.properties`: `resource-pack=`, `resource-pack-sha1=`, `resource-pack-id=` **đang để TRỐNG** → client không bao giờ tải pack → toàn bộ icon, font, badge, model 3D không hiện.
  - `STAGING\P27_TEST_READY\plugins\PhongOps\config.yml`: `assets-dir` trỏ vào `STAGING/PACK_PREVIEW_V2` cũ thay vì `PACK_DIST/tntd_pack_full.zip`.
  - `BetterModel/models/` chỉ có 3 mẫu (`blue_wizard`, `demon_knight`, `steve`), **0 model TNTD** được gắn cho NPC/vũ khí/boss.
- **Sửa:**
  1. Cập nhật `PhongOps/config.yml`: `assets-dir: STAGING/P27_TEST_READY/PACK_DIST/tntd_pack_full.zip` (hoặc đường dẫn tương đối `PACK_DIST/tntd_pack_full.zip` kiểm chứng lại qua log boot `ResourcePack`).
  2. Chạy `phongadmin ops resourcepack build` → ghi SHA-1 thật vào `server.properties`:
     - `resource-pack=http://127.0.0.1:8123/tntd_resourcepack.zip`
     - `resource-pack-sha1=<sha1 thật>`
     - `resource-pack-prompt={"text":"Gói tài nguyên Thiếu Niên Tây Du"}` (nếu định dạng 1.21.11 hỗ trợ JSON prompt).
  3. Kiểm tra `tntd_pack_full.zip` có đủ `pack.mcmeta` `pack_format: 75` (`min_format:[75,0]`, `max_format:[75,255]`), `assets/tntd/models/` + `textures/items/` + `items/` (định dạng item definition 1.21.4+) + font JSON PUA + `sounds.json`.
  4. Gắn model vũ khí 3D thật cho 10 vũ khí tướng (`.bbmodel` → JSON `ItemDisplay`/BetterModel) + 5 boss; đăng ký giấy phép vào `ASSET_LICENSE_LEDGER.csv`.
- **Kiểm chứng:** Client 1.21.11 vào server nhận gói tài nguyên, thấy icon riêng, font/badge đẹp, cầm vũ khí có model 3D/hiệu ứng.

### A5. Sửa TAB (chưa có JAR) & dọn `&l`/URL giả
- **Bằng chứng:** `STAGING\P27_TEST_READY\plugins\` không có `TAB.jar`; file nháp `TAB/config.yml` lại chứa `&6&l`, `───────`, và URL giả `&aWww.ThieuNienTayDu.vn`.
- **Sửa:**
  1. Tải **`TAB` (NEZNAMY)** bản miễn phí chính thức từ Modrinth / Hangar / GitHub NEZNAMY/TAB (v5+ cho Paper 1.21.11), nạp vào staging.
  2. Dùng mẫu `TAB/config.yml` sạch V2 (đã cập nhật trong thư mục staging) — 0 bold `&l`, không URL giả, nhóm rank rõ ràng, scoreboard ≤ 9 dòng đọc được ngay.
  3. Tải thêm **`PacketEvents`** (retrooper, GPL-3.0, Modrinth) để hết cảnh báo của AuthMe (`protectInventory feature requires PacketEvents!`) và hỗ trợ FancyNpcs/display packet.

### A6. Thay Map cũ xấu bằng Map Đông Phương miễn phí + gỡ datapack `mcs` lỗi
- **Bằng chứng:** Log `22:36–22:57` đầy lỗi `Couldn't load advancements: [mcs:grotto/root, mcs:sky_palace/root...]`, `Malformed 'minecraft:enchantments' component` — datapack `mcs` (bản cũ) không tương thích 1.21.11 và map cũ không đạt thẩm mỹ.
- **Việc cần làm (Gate A):**
  1. **Gỡ datapack `mcs`** khỏi `STAGING\P27_TEST_READY\world\datapacks\` (backup sang `ARCHIVE` trước khi xóa khỏi thư mục chạy).
  2. **Tải ít nhất 1 map sảnh + 1–2 map đảo/tông miếu miễn phí có giấy phép rõ ràng** (đã nghiên cứu ở `20_PLUGIN_GUI_MAP_VFX_REFERENCE_PACK.md`):
     - *Fantasy Chinese Lobby* — **Pohorek** (PlanetMinecraft, có cả bản world + `.schem`).
     - *Chinese Flying Island Tower* — **Modrinth** (1.21+, đảo bay + hang loot).
     - *ZhengSZ's Wonderland – Blue Orchid* — **Modrinth** (quần thể Đạo giáo + mộ địa cung).
     - *Updated Chinese Pagoda 1.21+* — **SasakaBone** (PlanetMinecraft).
     - *Asian Sanctum [Full Interior]* — PlanetMinecraft.
  3. Import vào world staging mới `world_v2` (KHÔNG ghi đè world cũ ngay — giữ backup), đặt spawn trong sảnh Tây Du, đặt lại vùng `tntd_spawn` WorldGuard, đặt lại tọa độ 13 NPC, cổng dịch chuyển đảo, bảng thông tin.
  4. Ghi rõ tác giả + link + license từng map vào `DOCUMENTATION\ASSET_LICENSE_LEDGER.csv`.
- **Kiểm chứng:** Ảnh 4 góc nhìn sảnh chính: cảnh Đông Phương đẹp, 0 lỗi advancement/datapack trong log, NPC đứng đúng chỗ, không còn cảm giác map cỏ phẳng cũ.

### A7. Dọn lệnh rối & chuyển toàn bộ Command sang tiếng Anh + GUI 54 ô (T3, T5, T6)
- **Nguyên tắc:** Lệnh **tiếng Anh chuẩn server quốc tế**, giữ `/tntd` làm thương hiệu; **toàn bộ chữ hiển thị trong GUI/chat tiếng Việt có dấu** (không lỗi small-caps, không bold `§l`).
- **Bảng đổi tên lệnh chính (giữ alias tiếng Việt 1 thời gian chuyển tiếp nếu muốn, nhưng ẩn khỏi `/help`):**

| Lệnh chuẩn (English) | Chức năng | Thay cho lệnh cũ (ẩn gọn) | GUI 54 ô |
|---|---|---|---|
| `/tntd` | Menu chính trung tâm (thương hiệu) | `/tntd`, `/menu` | **54 ô** CoreMenu |
| `/help` | Hướng dẫn 54 ô + trợ giúp ngắn | `/trogiup`, `/huongdan` | **54 ô** HelpGui |
| `/menu` | Mở nhanh thực đơn 54 ô | `/menu` | **54 ô** |
| `/hero` | Chọn / xem 10 tướng & combo | `/chontuong`, `/tuong` | **54 ô** HeroSelectGui |
| `/skills` | Xem 40 kỹ năng + combo `R-L-R` | `/ky nang`, `/chieu` (chỉ tra cứu) | **54 ô** SkillGui |
| `/stats` | Bảng chỉ số nhân vật | `/tuvi`, `/chiso` | **54 ô** StatsGui |
| `/settings` | Cài đặt (VFX, chat, âm thanh, bảng điểm) | `/caidat` | **54 ô** SettingsGui |
| `/craft` | Chế tạo 3 tầng (Nhóm → Đảo → Công thức) | `/chetao` | **54 ô** CraftStationGui |
| `/enhance` | Cường hóa an toàn + tỉ lệ pity | `/cuonghoa` | **54 ô** EnhanceGui |
| `/shop` | Cửa hàng NPC (`EconomyShopGUI`) | `/shop` | `EconomyShopGUI` / `DeluxeMenus` 54 ô |
| `/market` (hoặc `/ah`) | Chợ người chơi 54 ô (`Auction House` / SQL) | `/cho` | **54 ô** MarketGui / AH |
| `/trade <player>` | Giao dịch trực tiếp 15s escrow | `/giaodich` | **54 ô** TradeGui |
| `/mail` | Hộp thư hệ thống | `/hopthu` | **54 ô** MailGui |
| `/lock` | Khóa / mở khóa vật phẩm | `/khoa` | Chat ngắn gọn + ảnh icon |
| `/quests` | Nhiệm vụ (`BetonQuest`) | `/nhiemvu` | GUI nhiệm vụ / journal |
| `/warps` | Dịch chuyển đảo/bí cảnh | `/dichchuyen` | **54 ô** WarpGui |
| `/events` | Lịch sự kiện VN | `/sukien` | **54 ô** EventGui |
| `/report <lý do>` | Báo lỗi/gian lận | `/baoloi` | Confirm modal |
| `/ask <câu hỏi>` | Hỏi trợ lý AI | `/hoi` | Chat/ActionBar |
| `/phongadmin`, `/ecoadmin` | Lệnh quản trị (ẩn khỏi `/help` người chơi) | Giữ nguyên | Ẩn với người chơi |

- **Bắt buộc:** Tuyệt đối **không** dùng `tellraw` dài ngoằng làm hướng dẫn chính khi mở menu — mọi menu mở **GUI 54 ô hiện đại**, chữ ngắn gọn có nhãn màu, chia ô rõ ràng.

---

## GATE B — ĐẠI TU GUI 54 Ô & CHẾ TẠO 3 TẦNG

1. Chuẩn hóa `BaseScreen` thành **54 ô** (6 hàng × 9 cột) cho toàn bộ GUI chính (`/tntd`, `/hero`, `/skills`, `/stats`, `/settings`, `/craft`, `/market`, `/mail`, `/trade`, `/warps`, `/events`, `/help`).
2. Dựng `CraftStationGui` mới theo đúng 3 tầng trong `22_ISLANDS_CRAFTING_ECONOMY_CATALOG.md`:
   - Tầng 1: 3 nhóm tách bạch `Tổng Hợp` / `5 Đảo & Bí Cảnh` / `Sự Kiện` + Cường hóa + Kho.
   - Tầng 2: Danh sách item theo đảo, lore đầy đủ stats, set bonus, nguồn rơi, trạng thái nguyên liệu.
   - Tầng 3: Công thức chi tiết, **mỗi ô nguyên liệu ghi rõ `Đang có: X/Y` (xanh/đỏ)**, nút `Chế Tạo`, `Cụ thể hóa lấy từ kho`.
3. Xóa bỏ mọi thông báo hướng dẫn dạng `tellraw` nhiều dòng gửi tràn màn hình; thay bằng nút `[Mở Menu]` clickable hoặc mở GUI trực tiếp.
4. Kiểm tra 100% chữ trong GUI: chữ thường có dấu tiếng Việt, bảng màu hex 7 độ hiếm trong `20_PLUGIN_GUI_MAP_VFX_REFERENCE_PACK.md`, 0 `&l`/`§l`.

---

## GATE C — ĐẠI TU 40 KỸ NĂNG, CLICK COMBO & 5-LAYER VFX

1. Viết `ComboCastListener` (`R-R-R`, `R-L-R`, `R-L-L`, `R-R-L`) — **loại bỏ hoàn toàn yêu cầu gõ lệnh để dùng chiêu**.
2. Viết lại `VfxService` thành engine 5 tầng (pháp trận, hình chiêu, nổ + âm thanh, số sát thương bay, vệt dư chấn), thay 22 hạt `DUST` phẳng hiện tại — áp dụng đủ 40/40 chiêu theo `21_HERO_40_SKILLS_COMBO_AND_VFX_SPEC.md`.
3. Thêm `ComboHudTask` hiển thị combo & mana/cooldown rõ ràng trên ActionBar.
4. Tạo/gắn 10 model vũ khí 3D + 5 model boss (`.bbmodel` → Resource Pack format 75 + BetterModel), âm thanh CC0/procedural ghi rõ license.
5. Kiểm tra 2 client: cast chiêu không trúng đồng đội; boss telegraph rõ trước đòn nặng.

---

## GATE D — SHOP, AUCTION HOUSE, ENCHANT, AURA, QUEST & ỔN ĐỊNH

1. **`EconomyShopGUI`**: cài bản miễn phí từ Modrinth/Hangar, tạo 5 kệ shop cơ bản, cấu hình tiền tệ `phong.lt`, test chặn bán đồ custom `tntd:*`.
2. **`Auction House` (ElaineQheart GPL-3.0)** hoặc nâng `/market` SQL 54 ô: test đăng bán, mua, hết hạn trả thư, thuế, chặn đồ khóa.
3. **`SuperEnchants`** (Hangar) hoặc **`Custom Enchants`** (TimCA MIT, Modrinth): cấu hình ≥ 12–24 phù chú tiếng Việt trong `22_...md`, test lore hiển thị đẹp.
4. **`AuraSkills`**: tạo bản dịch tiếng Việt `vi.yml`, đồng bộ chỉ số và tắt cộng trùng XP với `PhongRpg`.
5. **`BetonQuest`** (Modrinth, miễn phí): thay `Quests 5.3.2` lỗi, viết 5–10 quest đầu tiên theo hướng dẫn GUI.
6. **Ổn định:** cài `Multiverse-Core`, `DeluxeMenus`, `MiniMOTD`, `Chunky` (pre-generate vùng spawn để giảm lag), `DiscordSRV` nếu cần.

---

## GATE E — NGHIỆM THU BẰNG BẰNG CHỨNG CLIENT THẬT (CẤM CHẤM KHỐNG)

| Hạng mục kiểm nghiệm | Bằng chứng bắt buộc | Điểm mặc định nếu chưa có |
|---|---|---|
| T1 Chữ & Small-caps | 4 ảnh chat/tab/tooltip/GUI tiếng Việt đủ dấu | `0` |
| T2 NPC | Ảnh 13 NPC tên riêng + skin + mở GUI tương tác 1 ảnh | `0` |
| T3 Lệnh & Menu | Ảnh `/help` + `/tntd` 54 ô, 0 tellraw hướng dẫn dài | `0` |
| T4 Map | 4 ảnh sảnh Đông Phương mới + log 0 lỗi `mcs`/advancement | `0` |
| T5 Lệnh tiếng Anh + Plugin chuẩn | Ảnh bảng lệnh + `/shop` + `/ah` + `/skills` + `/auraskills` | `0` |
| T6 GUI 54 ô | Ảnh ít nhất 5 GUI 54 ô (rộng, thoáng, hiện đại) | `0` |
| T7 Craft 3 tầng & Trade | Ảnh chuỗi 3 màn `/craft` + lore `Có: X/Y` + trade 2 client | `0` |
| T8 40 Skills + VFX + Pack | Ảnh/video 10 tướng niệm `R-R-R`/`R-L-R`/`R-L-L`/`R-R-L` + model 3D | `0` |

> **Chỉ nhập điểm tổng khi chủ dự án tự xác nhận ≥ 90/100 sau khi xem trực tiếp trong game.** Cho tới khi Gate A hoàn tất và có ảnh chụp thật, trạng thái dự án ghi trung thực là **`1/100 — OVERHAUL V2 IN PROGRESS`**.
