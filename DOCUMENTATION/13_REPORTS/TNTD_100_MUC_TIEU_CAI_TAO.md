# 100 MỤC TIÊU CẢI TẠO TOÀN DIỆN — THIẾU NIÊN TÂY DU (TNTD)

> Mục tiêu: "đập đi xây lại" có kỷ luật từng chi tiết nhỏ nhất trên toàn bộ dự án (`PROJECTS/`, `RESOURCEPACKS/tntd_pack`, `STAGING/P38_SMOKE_TEST`, `DATAPACKS/`, `tntd-web`, 47 plugin jar).
> Nguyên tắc: mỗi mục gắn đúng file/module thật, có tiêu chí nghiệm thu rõ ràng; **không tự nâng điểm 0/100** khi chủ dự án chưa playtest.

**Ký hiệu trạng thái:** `[x]` Đã xong & smoke ngắn · `[~]` Đã sửa một phần / cần tinh chỉnh hoặc soak lại · `[ ]` Chưa làm

---

## TẦNG 1 — HỆ NGÔN NGỮ, MÀU SẮC, CHỮ & LORE ENGINE (`M001`–`M010`)

- [x] **M001** — Dựng `LoreComposer` ([LoreComposer.java](file:///C:/Users/ASUS/Desktop/TNTD_WORKSPACE/PROJECTS/PhongCore/core-api/src/main/java/vn/aphongvn/phong/api/LoreComposer.java)): ngắt dòng tối đa **10 từ/dòng** (giới hạn ngang 42 ký tự), giữ nguyên mã hex 14 ký tự `§x...`.
- [x] **M002** — Gỡ bỏ hoàn toàn việc tự chèn `§6──────────────` rác ở đầu/cuối mọi item trong `TextStyle.setWrappedLore`.
- [x] **M003** — Bỏ ghép small-caps IPA với tiếng Việt có dấu trong `TextStyle.smallCaps` và toàn bộ caller (`PhongCore`, `MailGui`, `MarketGui`, `TradeService`, `RealmService`).
- [ ] **M004** — Audit & chuẩn hóa `messages.yml` của **mọi plugin ngoài** (`Essentials`, `AuctionHouse`, `EconomyShopGUI`, `AuthMe`, `GriefPrevention`, `GravesX`, `CoreProtect`, `GrimAC`, `BetonQuest`) về 1 bảng màu thống nhất, 0 mã `&l`, 0 tiếng Anh rò rỉ.
- [x] **M005** — Viết bộ `ColorSanitizer` chặn rò rỉ `&#RRGGBB` / `<minimessage>` / `&` thô trong mọi chat event, title, actionbar và hologram; test tự động trên toàn bộ config `STAGING/P38_SMOKE_TEST/plugins/**/*.yml`.
- [x] **M006** — Thiết kế **6 khuôn lore chuẩn hóa** trong `LoreComposer`: `weapon`, `armor`, `skill`, `enchantBook`, `material`, `guiButton` — mỗi khuôn cố định thứ tự khối (tag loại → độ hiếm → chỉ số → mô tả ≤10 từ/dòng → nguồn/giá → hướng dẫn bấm).
- [x] **M007** — Mở rộng `LoreComposer.highlightNumbers` tô màu phân biệt theo ngữ nghĩa: sát thương (`#F43F5E`), hồi máu/tăng (`#34D399`), mana/hồi chiêu (`#38BDF8`), tiền/tỉ lệ (`#FACC15`), khống chế (`#C084FC`).
- [x] **M008** — Chuẩn hóa `LoreComposer.center` theo **độ rộng pixel thực của glyph tiếng Việt có dấu** (đo `â/ă/ê/ô/ơ/ư/đ/m/w/i/l` thay vì giả định đồng width) để mọi tiêu đề `──┤ ... ├──` căn giữa chuẩn xác.
- [x] **M009** — Dọn toàn bộ `ItemLoreBuilder.java` & `UiText.java` cũ (tránh 2 hệ lore song song), gom 100% caller về `LoreComposer` (`UiComponentsTest` PASS).
- [x] **M010** — Thêm linter tự động `SCRIPTS/lint_ui_text.py` kiểm tra toàn repo & config live (`--strict` → `TOTAL_FINDINGS=0`).

---

## TẦNG 2 — TƯỚNG, VŨ KHÍ & 120 KỸ NĂNG (`M011`–`M020`)

- [x] **M011** — Viết lại lore `WeaponModeService.makeWeapon`, `PhongSkillsPlugin.linhBai`, `HeroItems` (`makeOwned`, `makeHeroToken`, `makePlainWeapon`, `makeCompass`): chuẩn `Chiêu: / Dame: / Hồi Chiêu: / Mô Tả:`, bỏ `Chủ: A_PhongVN` thừa (giữ PDC owner UUID), bỏ `R/L/P/T`.
- [x] **M012** — Sửa ngoặc kép `‹‹...››` ở thơ `HeroItems.java` và sửa lỗi reflection `lookupSkillSpec` (`sp.getClass().getField`) giúp `HOTBAR[0..3]` hiển thị `Dame:`/`Hồi Chiêu:`/`Mana`/`Mô Tả:` thực cho 120 chiêu (`p43_verify_out.txt`).
- [x] **M013** — Làm lại `HeroCatalog` hiển thị chỉ số thực tế trên lore vũ khí & Lệnh Bài (`Gậy Như Ý` verified ở `p43_verify_out.txt`).
- [~] **M014** — Rà soát & đổi thuật ngữ `debuff`/`DOT` trong `SkillSpecs.java` sang tiếng Việt (đã build/test/smoke `Tôn Ngộ Không`, còn cần kiểm nốt `tntd_heroes.yml` + 29 tướng khác).
- [ ] **M015** — Đồng bộ **100% câu mô tả fallback** trong `HeroItems.descriptionOf()` với `SkillSpecs` (tránh khi `PhongSkills` nạp trễ lại hiện mô tả chung chung).
- [ ] **M016** — Nâng cấp `WeaponModeService`: hiển thị **cấp cường hóa `+N`**, **dòng Phù Chú SuperEnchants**, **sát thương thực sau cộng tu vi/cường hóa**, và **Set Bonus** trực tiếp trên vũ khí mà không đụng mất PDC.
- [x] **M017** — Cải tạo `ComboHudTask` + `ComboCastListener` ActionBar (đã thêm thanh `▰▰▱` đếm ngược trong `SkillSpecs.hudIdleLine`, build/test PASS; chờ kiểm mắt thật trong game).
- [ ] **M018** — Xây hệ **phân loại visual & âm thanh riêng cho 4 hệ chiêu** (`Hỏa`, `Băng`, `Lôi`, `Thánh`) trong `VfxService`: giới hạn particle budget theo cấu hình `/settings` (`CAO/VỪA/THẤP`), telegraph Ult rõ vòng cảnh báo mặt đất `0.6–0.9s`.
- [ ] **M019** — Bổ sung **dummy luyện chiêu (Mộc Nhân)** ở khu Đại Sảnh để người chơi thử 120 chiêu, đo DPS/sát thương bạo kích/combo thực tế mà không gây lag hay rơi loot.
- [ ] **M020** — Kiểm chứng cân bằng toán học cả 30 tướng bằng script mô phỏng (`HeroBalanceMath` mở rộng): DPS/HP/hồi chiêu/mana không tướng nào vượt trội quá 20% so với cùng vai trò.

---

## TẦNG 3 — SUPERENCHANTS, CƯỜNG HÓA, TẨY LUYỆN & CHẾ TẠO (`M021`–`M030`)

- [x] **M021** — Việt hóa 98/98 YAML `SuperEnchants` (`display_name`, `description`) trên cả `P38_SMOKE_TEST` và `P27_TEST_READY`, giữ nguyên cơ chế/trigger/PDC.
- [x] **M022** — Thêm `EnchantLoreListener` tự format khối `──┤ Phù Chú ├──` phân bậc màu và giữ chuẩn `superenchants:lore_count`.
- [x] **M023** — Đồng bộ thêm **24 enchant tùy biến Tây Du** từ `P27_TEST_READY` → `P38_SMOKE_TEST` (122/122 cả hai bản, đổi tên 4 enchant trùng: `Bất Tử Ân`, `Tật Phong`, `Gai Phản Chấn`, `Đằng Vân Nhảy`; verified `/enchants` = 122 bộ / 6 trang).
- [~] **M024** — Nâng cấp `EnchantLoreListener`: đã thêm `InventoryOpenEvent` + `EntityPickupItemEvent`, xác nhận **6/6 sách** (`HOTBAR[5..7]`, `INV[9..11]`) ở `p43_verify_out.txt` định dạng `──┤ Phù Chú ├──` ngay; chưa kiểm thử trực tiếp gộp đe Anvil / `/superenchant`.
- [ ] **M025** — Viết bản vá hoặc bọc command `/segui` & `/sebooks` của SuperEnchants (hiện title & text trong GUI gốc plugin vẫn còn tiếng Anh!) để trải nghiệm ép sách 100% tiếng Việt, dùng lưới sách `se_book_*`.
- [~] **M026** — `EnhancePityLogic` + `/enhance`: đã thêm so sánh `Trước → Sau` + pity progress bar (build/test + smoke mở GUI OK; chưa kiểm thao tác đập cường hóa thực).
- [ ] **M027** — Bổ sung hệ **Tẩy Luyện (Reforge) + Ô Khảm Ngọc** thật sự cho trang bị `PhongCraft` (giới hạn 1–3 ô ngọc, random lại chỉ số phụ, so sánh `trước → sau` xanh/đỏ giống ảnh mẫu `ca50ce7a.jpg`).
- [ ] **M028** — Chuyển toàn bộ **42 món chế tạo** trong `CraftCatalog` sang khuôn lore chuẩn (`typeTag`, `──┤ Chỉ Số ├──`, `──┤ Bộ Trang Bị (x/4) ├──`, `──┤ Nguồn Rơi ├──`, công thức rõ số lượng có/thiếu).
- [ ] **M029** — Làm lại giao diện `CraftStationGui`: tách rõ 3 tầng (Chọn đảo/nhóm → Danh sách món → Bàn chế tạo + preview kết quả trực tiếp), thêm icon màu đỏ/xanh cho từng nguyên liệu đủ/thiếu, bỏ ô kính thừa.
- [ ] **M030** — Khử chồng lấn tính năng **SuperEnchants vs `Veinminer` vs `TimberReplant`**: tắt enchant trùng chức năng (`veinminer`/`timber`) hoặc tắt plugin lẻ để tránh nhân đôi drop/hỏng độ bền.

---

## TẦNG 4 — ĐẠI TU TOÀN BỘ GIAO DIỆN GUI (`M031`–`M040`)

- [~] **M031** — `RankGui` (`/rank`) 54 ô mới + dải 9 Cảnh Giới Tu Luyện phụ — cần chủ dự án kiểm mắt trong game kèm resource pack thật (check kích thước/căn pixel của icon `rank_*`).
- [x] **M032** — `EnchantGuideGui` (`/enchants`) 54 ô, **6 trang × 21 sách `se_book_*`** (122 bộ), lọc bậc + lọc loại trang bị (`slot 47`), đọc `chance.base`, dùng `LoreComposer.enchantBookBlock` (`p43_verify_out.txt` verified trang 1–2).
- [~] **M033** — `CoreMenu` (`/tntd`): sửa `"24 phù chú"` → `"122 phù chú"`, chuyển `playerHead()`/`icon()` sang `LoreComposer` (`p43_verify_out.txt` OK; chờ kiểm mắt thật).
- [~] **M034** — `ProfileGui` (`/profile`): thêm thanh tiến trình `progressBar(step, 81, 10)` và `LoreComposer` (`p43_verify_out.txt` OK; chờ kiểm mắt thật).
- [x] **M035** — `RpgGui` (`/hero`, `/heroshop`, `/stats`): sửa 2 lỗi đè ô thật (`SHOP_SLOT=40`/nút `50`, thanh tu vi ô `20`), phân trang **21 ô/trang (2 trang)**, bộ lọc vai trò (`Tất cả/Sát thương/Đỡ đòn/Hỗ trợ/Pháp sư`), thêm `progressBar` ở `/stats` (`HeroStatsTest` + `p43_verify_out.txt` verified trang 1–2).
- [x] **M036** — `RaceGui` (`/race`) & `NicknameGui` (`/nickname`): gắn 7 icon `race_*`, thêm ô xem trước chat/TAB ở `/nickname` (`p43_verify_out.txt` OK).
- [ ] **M037** — Đại tu `HelpGui` (`/help`) & `SettingsGui` (`/settings`): chuyển hướng dẫn dài sang từng thẻ chủ đề gọn ≤10 từ/dòng, thêm nút **mẫu preset đồ họa VFX** và **bật/tắt BossBar + âm thanh GUI** lưu DB.
- [ ] **M038** — Đại tu `WorldHubGui` (`/events`, `/journal`, `/warps`): chuyển toàn bộ 3 màn sang `LoreComposer`, thêm **thời gian đếm ngược sự kiện sắp mở**, **thanh tiến độ nhiệm vụ**, gợi ý độ khó/bậc khuyến nghị & drop chính của từng cõi.
- [ ] **M039** — Làm lại toàn bộ GUI của `PhongEconomy`, `PhongBoss`, `PhongNpc`, `PhongBot` (`MailGui`, `MarketGui`, `TradeService`, `BossGui`, `NpcGui`, `AskGui`, `ConfirmGui`): đồng bộ đáy `45 Quay lại · 48 Đại Sảnh · 49 Lọc/Info · 50 Hành động · 53 Đóng`, dùng `LoreComposer`, kiểm soát kính đen viền mỏng (riêng `/ah` và `/shop` tuyệt đối 0 kính).
- [x] **M040** — Sửa `plugins/AuctionHouse/messages.yml` (P38 & P27): chuyển **41 mục `lore:` dạng list YAML** sang chuỗi `&n` chuẩn AH 1.5.9, đổi `&` → `§`, dọn tiếng Anh/typo/dòng >10 từ (`p43_verify_out.txt`: `AH glass=0`, `OVER_10_WORDS=0`, 0 ngoặc `[...]`, 0 rò mã `&`).

---

## TẦNG 5 — RANK, TAB, SIDEBAR, CHAT, BOSSBAR & MOTD (`M041`–`M050`)

- [x] **M041** — Rút gọn Sidebar còn 7 dòng theo bố cục ảnh mẫu (`▸ NHÂN VẬT`, thanh dọc `│`, bỏ STT `1 2 3`, bỏ dòng tên server cuối, không smallCaps).
- [x] **M042** — Cập nhật `TAB/config.yml` & `TAB/groups.yml` gắn 6 pill badge pixel-art (`\uE100–\uE105`), header `Người chơi | Ping | TPS`, footer `Chúc đạo hữu chơi game vui vẻ!`.
- [ ] **M043** — Hoàn thiện **hiển thị kép Rank + Cảnh Giới trên TAB** giống ảnh Bến Phà: căn cột đều khoảng trắng bằng NegativeSpaceFont (nếu bật) hoặc chuẩn độ rộng gọn, thêm **ping bar màu động** (xanh <80ms, vàng <180ms, đỏ ≥180ms).
- [ ] **M044** — Bổ sung **hiển thị động `TPS` + `Online` + `Ping` không giật** trên BossBar hoặc **chỉ giữ BossBar cho sự kiện/Boss thật** (tránh trùng lặp với Sidebar & TAB, hoặc thêm tùy chọn ẩn trong `/settings`).
- [x] **M045** — Thiết kế lại **định dạng Chat toàn cục** (`PhongCore.broadcastRichChat` hủy `AsyncPlayerChatEvent` ở `HIGHEST` chống double-chat `EssentialsXChat`): badge pixel + `[Cảnh giới]` + nickname + hover thẻ hồ sơ + click `/profile <tên>` (`p43_verify_out.txt`: `count=1, hasHover=true, hasClick=true`).
- [ ] **M046** — Đồng bộ **tên màu/prefix trên đầu nhân vật (Nametag)** qua `TAB`: hiển thị pill badge nhỏ + tên màu theo hạng + thanh máu quái/boss sạch sẽ.
- [x] **M047** — Bỏ `A_PhongVN` thừa khỏi `server.properties` `motd`, cấu hình `MiniMOTD` 2 dòng gradient Đông Phương + `server-icon.png` 64×64 pixel-art (`tntd.png`).
- [ ] **M048** — Làm lại **Thông báo vào/ra/tử trận/đột phá/săn boss** (`AuthWelcomeService`, `Messages`): ngắn gọn 1 dòng sang trọng, âm thanh nhẹ nhàng khi đột phá hoặc có Boss xuất hiện.
- [ ] **M049** — Thiết kế **Bảng Top (Hologram/GUI `/top`)** cho 4 hạng: Cảnh Giới cao nhất, Linh Thạch, Công Đức, Săn Boss — hiển thị huy hiệu pixel + màu top 1/2/3 (`#FACC15`, `#CBD5E1`, `#D97706`).
- [ ] **M050** — Chuẩn hóa `Sidebar` động theo ngữ cảnh: ở Đại Sảnh hiện tóm tắt nhân vật; khi vào **5 Cõi/Đánh Boss** tự đổi dòng dưới cùng sang **Mục tiêu/HP Boss/Nhiệm vụ cõi hiện tại** (giữ ≤8 dòng).

---

## TẦNG 6 — RESOURCE PACK, TEXTURE, FONT, MODEL 3D & ÂM THANH (`M051`–`M060`)

- [x] **M051** — Sửa cổng `p34_repack_pack.py` `8123 → 8126`, sinh 15 pill badge (`tntd_rank_badges`), 6 icon `rank_*`, 10 sách `se_book_*`, `validate_pack.py` PASS `720 entries`, `pack_format 75`, 0 override vanilla.
- [ ] **M052** — **Rà soát chất lượng mắt thật** cho toàn bộ 227 texture trong `RESOURCEPACKS/tntd_pack/assets/tntd/textures/item`: nâng cấp các icon còn thô/mờ/thiếu outline, đảm bảo 100% cùng bảng màu và phong cách ánh sáng pixel-art Đông Phương.
- [ ] **M053** — Vẽ lại **15 pill badge `tntd_rank_badges.png` độ phân giải cao hơn (hoặc chỉnh ascent/height)** sau khi chụp screenshot thực trong Minecraft 1.21.11 để chữ `OWNER/ADMIN/MOD/HELPER/MEMBER/NEWBIE` sắc nét tuyệt đối, không bệt hay lệch dòng với `[Phàm]`.
- [x] **M054** — Đã tạo 7 icon `race_*`, 5 icon `realm_*` và tích hợp `ItemModelUtil` trong `RaceGui`/`WorldHubGui`; repack `756 entries`, `0` bad JSON/PNG (`ledger_rows=177`).
- [ ] **M055** — **Rà soát & thêm model vũ khí 3D (`BetterModel` / JSON item model)** cho ít nhất **10 tướng chủ lực** (Tôn Ngộ Không — Kim Cô Bổng, Trư Bát Giới — Đinh Ba, Na Tra — Phong Hỏa Thương, Nhị Lang Thần — Tam Tiêm Đao...) thay cho item phẳng vanilla.
- [ ] **M056** — Dựng **nền GUI custom texture (font glyph background)** cho các màn hình trọng điểm (`/tntd`, `/profile`, `/rank`, `/enchants`) phong cách viền gỗ/ngọc bích cổ phong, tự động hỗ trợ fallback đẹp cho client tắt pack.
- [ ] **M057** — Chuẩn hóa `assets/tntd/sounds.json` & mở rộng thư viện **âm thanh đặc trưng** (hiện mới có 6 file sound): click ngọc, mở GUI, chuyển trang, đột phá thành công/thất bại, tiếng chuông Boss, tiếng chiêu Hỏa/Băng/Lôi/Thánh.
- [x] **M058** — Tích hợp `integrity_check()` trong `p34_repack_pack.py` (kiểm JSON/mcmeta + header PNG + số dòng `ASSET_LICENSE_LEDGER.csv`, xuất full/lite `756/753 entries`, `sha1=4bdfd9f710c38ab4377636333058fcd258f2186c`).
- [ ] **M059** — Đồng bộ `PhongOps/ResourcePackService` phục vụ HTTP cổng `8126` ổn định (ETag/Cache-Control/giới hạn rate chống DDoS) và rà quyết định `require-resource-pack` + màn hướng dẫn fallback rõ cho người chưa tải pack.
- [x] **M060** — Dựng ảnh `server-icon.png` 64×64 pixel-art TNTD (P38, P27, `MiniMOTD/icons/tntd.png`).

---

## TẦNG 7 — THẾ GIỚI, ĐẠI SẢNH, NPC, BOSS & NHIỆM VỤ (`M061`–`M070`)

- [x] **M061** — Đồng bộ tên thân thiện 4 thế giới trong `BlueMap`, `Multiverse-Core/worlds.yml`, `PhongCore.friendlyWorldName` (`Đại Sảnh Tây Du`, `Ngũ Cõi Tây Du`, `U Minh Địa Phủ`, `Hỗn Độn Thiên Vực`).
- [ ] **M062** — Kiểm định & dọn sạch **21 NPC định nghĩa** (hiện log boot chỉ sống **16/21**!): tìm đúng 5 NPC chưa sống (do chunk chưa nạp hoặc sai tọa độ), kiểm tra **skin riêng từng NPC** (bỏ sạch trùng lặp), hitbox click ổn định, không chồng tên/decor.
- [ ] **M063** — Tinh chỉnh `NpcService.updateNpcFacing()` + `NpcFacingLogic`: đảm bảo 100% NPC quay mượt về người chơi trong 8 khối và **tự xoay về tâm spawn/quảng trường/điểm TP** khi không có ai.
- [ ] **M064** — Audit kiến trúc **Đại Sảnh (`world_hub`)**: ánh sáng ban đêm không góc tối, biển chỉ dẫn `TextDisplay` sạch không trùng entity, cổng dịch chuyển 5 cõi có hiệu ứng + bảng tên nổi rõ, không bẫy rơi void.
- [ ] **M065** — Hoàn thiện **5 Cõi Tây Du** (`Hoa Quả Sơn`, `Long Cung`, `Địa Phủ`, `Thiên Đình`, `Tây Thiên`): kiểm chứng spawn point an toàn (không chìm khối/lơ lửng), vùng `WorldGuard` bảo vệ rõ ranh giới PvP/build, điểm nguyên liệu 25/25 đặt đúng địa hình.
- [ ] **M066** — Thiết kế **hệ Boss (`PhongBoss` + `MythicMobs`)** bài bản: 5 Boss đại diện 5 cõi có **phase kỹ năng rõ rệt**, **vòng telegraph mặt đất**, **BossBar HP riêng**, thông báo toàn server trước 2 phút, rớt đồ đúng bảng loot & thưởng chia theo **đóng góp sát thương**.
- [ ] **M067** — Hợp nhất **Nhiệm Vụ (`PhongWorld/QuestService` + `BetonQuest`)**: viết liền mạch **Hồi 1 (10 nhiệm vụ chính + 10 nhiệm vụ ngày)** hoàn chỉnh tiếng Việt không lỗi tag, có **chỉ đường compass/tọa độ** tới NPC/cõi tiếp theo.
- [ ] **M068** — Chấp nhận cấu hình & hoàn thiện **BlueMap (`plugins/BlueMap/core.conf`)**: tải đủ resource web, ẩn nội bộ kỹ thuật, thêm **marker icon cho 5 Cõi, Boss Arena, Đại Sảnh, Khu Giao Dịch**, tắt render thừa ngoài biên để tiết kiệm ổ đĩa/CPU.
- [ ] **M069** — Viết tài liệu & script kiểm tra `DATAPACKS/tntd_world_functions`: rà từng function/advancement xem có chạy tick nặng hoặc trùng logic với `PhongWorld` không.
- [~] **M070** — Đã bổ sung cứu rơi void `Y < 0` ở `world_hub` trong `RealmService.onMove` (build/test PASS; chưa test nhảy void live).

---

## TẦNG 8 — KINH TẾ, CHỢ, GIAO DỊCH & CHỐNG GIAN LẬN (`M071`–`M080`)

- [ ] **M071** — Audit **cân bằng nguồn cung/tiêu (Faucet/Sink)** toàn bộ Linh Thạch (LT) và Công Đức (CĐ): nhiệm vụ, săn quái, boss, shop bán ra, cường hóa, tẩy luyện, chế tạo, phí chợ `/ah` — chạy mô phỏng 30 ngày không lạm phát.
- [ ] **M072** — Khử chồng lấn **3 hệ cửa hàng**: chốt vai trò duy nhất giữa `EconomyShopGUI` (`/shop` nguyên liệu cơ bản), `PhongEconomy/MarketGui` (`/market` tin bán cũ), và `AuctionHouse` (`/ah` đấu giá người chơi) — tránh trùng lệnh gây bối rối.
- [ ] **M073** — Kiểm định **chống nhân bản (anti-dupe)** toàn tuyến: `TradeService` (crash/disconnect/túi đầy), `MailGui` (double-click claim), `AuctionHouse` (cancel/expire), `HeroItems` (anvil/grindstone/crafting/drop/hopper/death/relog).
- [ ] **M074** — Rà **trần bán hàng NPC & chống arbitrage** mua-bán vòng lặp trong `EconomyShopGUI` (`buy` luôn ≥ `sell * 2.5`), giữ cooldown spam mua `5s` + log giao dịch bất thường.
- [ ] **M075** — Bổ sung **sổ cái kiểm toán tự động** (`/phongadmin economy reconcile`): đối soát tổng tiền phát ra, tổng phí thu vào, cảnh báo biến động >100.000 LT trong 5 phút.
- [ ] **M076** — Rà soát **chống gian lận `GrimAC` + `PhongGuard`**: nâng cấp `GrimFlagListener` bỏ event Deprecated (`FlagEvent`), **loại trừ false-positive** khi người chơi dùng kỹ năng bay/lướt (`Cân Đẩu Vân`, `Đằng Vân`, `Lướt Gió`, `Phong Hỏa Luân`).
- [ ] **M077** — Bảo đảm **owner-protection UUID `8c43efd2-3a09-39bc-877e-2293485f9c3f`** hoạt động đúng ở mọi module (anti-cheat, anti-bot, ban/kick filter) mà không rò rỉ tên/UUID lên UI vật phẩm.
- [ ] **M078** — Audit **quyền hạn LuckPerms H2 thật (6 nhóm)**: lập ma trận permission đầy đủ (`owner`, `admin`, `moderator`, `helper`, `player`, `default`), xác nhận `default`/`player` = **0** quyền admin/OP/SE giveaway/WE/WG/LP/Vault.
- [ ] **M079** — Tích hợp **bảo vệ vật phẩm khóa (`/lock`)** đồng bộ với `GravesX`, `GriefPrevention`, `ItemEdit`, `SuperEnchants` (cấm mất/rơi/làm hỏng đồ khóa hệ tướng).
- [~] **M080** — Đã tắt `AuthMe` `geoIpDatabase.enabled: false` (hết lỗi `GeoLite2 FileNotFoundException` trong P42/P43 log); còn cần audit giới hạn kết nối/IP đầy đủ.

---

## TẦNG 9 — HIỆU NĂNG, ỔN ĐỊNH, VỆ SINH PLUGIN & KIẾN TRÚC (`M081`–`M090`)

- [~] **M081** — Đã chặn sync `getHighestBlockYAt`/`loadChunk` trên chunk chưa nạp trong `RealmWorldService`, `RealmService`, `BossService`, `NpcService` — **bắt buộc chạy soak test 30–45 phút** để xác nhận TPS giữ `19.5–20.0`, không còn tụt `7–9` hay `spark Timed out`.
- [ ] **M082** — **Rà soát & tinh giản 47 plugin jar** trong `STAGING/P38_SMOKE_TEST/plugins`: kiểm tra các plugin có thể dư/trùng (`FancyNpcs` vs `PhongNpc`, `DeluxeMenus`, `LanBroadcasterPaper`, `ClearLAGGG`, `Veinminer`, `TimberReplant`), gỡ hoặc tắt cái không dùng để giảm RAM & boot time.
- [~] **M083** — Đã dọn cảnh báo `FancyHolograms No holograms section` (`holograms: {}`) & `AuthMe GeoLite2`; còn lại `Spawn data: Value must be positive: 0`, `DeluxeMenus NMS hook`, `MineSkinClient no API key`.
- [ ] **M084** — Tối ưu **JVM flags (Aikar/ZGC Java 25)**, `view-distance`, `simulation-distance`, `entity-activation-range`, `mob-spawn-range` trong `paper-world-defaults.yml`, `spigot.yml`, `bukkit.yml` — đo MSPT p95 trước và sau.
- [ ] **M085** — **Chạy `Chunky` pre-generate** bán kính hợp lý cho `world_hub` và vùng 5 cõi trong `world` để người chơi dịch chuyển/bay không bao giờ tạo lag sinh chunk mới.
- [ ] **M086** — Kiểm tra **rò rỉ bộ nhớ & task timer** trên tất cả module `Phong*`: đảm bảo mọi `ConcurrentHashMap` theo UUID đều dọn sạch ở `PlayerQuitEvent`, mọi `BukkitTask` hủy sạch ở `onDisable()`, không `getEntities()` quét toàn world mỗi giây (`RealmWorldService.countRealmMobs`!).
- [ ] **M087** — Chuyển **compile classpath `PhongCore`/module từ `paper-api:1.16.5` lên tối thiểu có bản test API hiện đại (hoặc lớp compat rõ ràng)** để giảm dần deprecation warnings (`Sound.valueOf`, `Attribute.valueOf`, `AttributeModifier` constructor).
- [ ] **M088** — Quyết định số phận **`PROJECTS/ThieuNienTayDu` (308 file)** & **`PROJECTS/TntdBackup` (4 file)**: đóng băng/lưu trữ rõ nhánh nào là legacy Fabric/cũ, nhánh nào là Paper 1.21.11 active để tránh sửa nhầm code chết.
- [x] **M089** — Thiết lập **script build/test/deploy 1 lệnh** (`SCRIPTS/build_and_deploy.ps1`) build & test 10 module `Phong*`, repack/validate pack, lint strict, backup và deploy sang `P38`, `P27`, `P28` + `SHA256SUMS.txt` (chạy PASS toàn bộ 10/10 module).
- [ ] **M090** — Chuẩn hóa **sao lưu tự động & kiểm thử khôi phục (DR drill)**: lịch backup `phong.db`, LuckPerms H2, `world_hub`, `world`, config định kỳ, thử khôi phục trên thư mục tạm xác nhận không hỏng SQLite/chunk.

---

## TẦNG 10 — WEB, AI BOT, QA ĐỐI KHÁNG & SẴN SÀNG PHÁT HÀNH (`M091`–`M100`)

- [ ] **M091** — Hoàn thiện **`tntd-web`**: đồng bộ giao diện màu tiên hiệp L0, nhúng liên kết **BlueMap (4 bản đồ tên đẹp)**, trang **Bảng 30 Tướng & 120 Chiêu**, **Thư viện 98 Phù Chú**, **Hướng dẫn tân thủ**, **Trạng thái server trực tiếp**.
- [~] **M092** — Đã đồng bộ `PhongBot/config.yml` (`R-R-R` → combo tiếng Việt, `24 phù chú` → `122 phù chú`) và `ChatFormatter.java`; còn cần đồng bộ `kb_generated.jsonl` nếu chạy lại RAG.
- [ ] **M093** — Tích hợp **`DiscordBridge` (`PhongOps`)**: cảnh báo tự động lên kênh riêng khi TPS < 15, lỗi nghiêm trọng, giao dịch bất thường hoặc người chơi gửi `/report`.
- [x] **M094** — Nâng cấp **bot kiểm thử toàn diện `p41_rebuild_verify_bot.js`** quét **20 GUI + trang 2 `/enchants` & `/hero` + chọn tướng `Tôn Ngộ Không` (kiểm vũ khí + 4 Linh Bài) + chat hover/click + sách phù chú** (`p43_verify_out.txt`: **6/6 chỉ số lỗi = `0`**).
- [ ] **M095** — Chạy **bài test đối kháng chống exploit**: spam click 250ms trên mọi GUI, drop/swap/shift-click đồ khóa, mua/bán âm/0/NaN/Infinity, nhập biệt danh SQLi/mã màu/mạo danh `Admin`/`A_PhongVN`, lệnh trái phép từ tài khoản `default`/`player`.
- [ ] **M096** — **Chụp ảnh màn hình client Minecraft 1.21.11 thật** (có nạp resource pack `tntd_pack` cổng 8126) cho toàn bộ 15 hạng mục chính (TAB, Sidebar, Vũ khí, 4 Linh Bài, Lệnh Bài, Sách Phù Chú, `/enchants`, `/rank`, `/profile`, `/tntd`, `/hero`, `/skills`, `/craft`, `/shop`, `/warps`) để đối chiếu trực tiếp với 16 ảnh mẫu trong `C:\Users\ASUS\Downloads\12`.
- [ ] **M097** — Tổ chức **stress test đa bot (10–20 bot đồng thời)** chạy quanh Đại Sảnh + 5 Cõi + mở GUI + đánh quái trong 15 phút: kiểm chứng TPS ≥ 18, MSPT p95 < 25ms, RAM ổn định không leak.
- [ ] **M098** — Hoàn tất **checklist tương thích phiên bản** (`ViaVersion` / `ViaBackwards`) cho client 1.21.x → 1.21.11: kiểm resource pack, font badge, `NumberFormat.blank()`, Mannequin NPC không crash client cũ.
- [ ] **M099** — Chuẩn bị **gói Release chính thức & Runbook vận hành** (`RELEASES/P28_STAGING_READY`): 100% jar + config + pack khớp `SHA256SUMS.txt`, hướng dẫn start/stop/update/rollback/xử lý sự cố, chính sách bảo mật & sao lưu.
- [ ] **M100** — **Phiên Playtest Nghiệm Thu cùng chủ dự án**: mở live `P38_SMOKE_TEST`, đi qua từng màn từ góc nhìn người chơi mới (tạo tài khoản → nhận tướng → dùng 4 chiêu → ép phù chú → cường hóa → săn boss → mua bán → xem TAB/Sidebar/Rank), chốt điểm thực tế từng lớp.

---

## THỨ TỰ THỰC THI KHUYẾN NGHỊ

1. **Đợt A — Chốt mắt thật trước (M012, M053, M062, M096):** vào game xem ảnh thật của bản mới build (badge pixel, Rank, Enchants, Lệnh Bài, 5 NPC thiếu) để chỉnh thẩm mỹ đúng 1 lần.
2. **Đợt B — Đồng bộ & Sâu về Gameplay (M023–M030, M013–M020):** 24 enchant còn lệch ở P27, bản Việt hóa `/segui` & `/sebooks`, Tẩy Luyện & Khảm Ngọc, Dummy luyện chiêu, `CraftStationGui` 3 tầng.
3. **Đợt C — Hoàn thiện toàn bộ GUI & Social (M033–M050, M054–M057):** `CoreMenu`, `ProfileGui`, `RpgGui`, `RaceGui`, `NicknameGui`, `Chat hover`, `MiniMOTD`, `server-icon.png`, `/top`, icon pixel 7 tộc/5 cõi/nút GUI.
4. **Đợt D — Thế giới, Kinh tế & Bảo mật (M063–M080):** 5 cõi, Boss phases, Hồi 1 BetonQuest, BlueMap, dọn chồng lấn Shop/AH/Market, anti-dupe, GrimAC, LuckPerms matrix.
5. **Đợt E — Hiệu năng, Dọn plugin, Web & Phát hành (M081–M100):** soak test TPS 30–45p, tinh giản 47 plugin, `build_and_deploy.ps1`, `tntd-web`, stress test 10–20 bot, Runbook & Playtest chốt điểm.
