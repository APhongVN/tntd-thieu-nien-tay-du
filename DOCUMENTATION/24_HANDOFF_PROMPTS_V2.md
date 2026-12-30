# 24. BỘ PROMPT BÀN GIAO OVERHAUL V2 — DÁN CHO AGENT/CLINE THỰC THI GATE A → GATE E

> **Cách dùng:** Mỗi phiên (hoặc khi chủ vắng mặt) chỉ dán **đúng 1 PROMPT** tương ứng giai đoạn hiện tại. **Bắt buộc đọc các file `19_` → `23_` và `16_REMEDIATION_TRACKER.md` §11 trước khi làm bất cứ gì.**
> **Cập nhật:** `2026-12-26 06:47 UTC+7`. Workspace: `C:\Users\ASUS\Desktop\TNTD_WORKSPACE`.

---

# PROMPT 1 — THỰC THI NGAY GATE A (CẤP CỨU UX/RUNTIME, `1/100 → ≤ 25/100`)

```text
# BÀN GIAO THỰC THI OVERHAUL V2 — GATE A (CẤP CỨU TRẢI NGHIỆM NGƯỜI CHƠI)

Tôi đã test trực tiếp trong game staging 127.0.0.1:25578 (phiên 2026-12-25 22:36–22:57) và chấm thực tế chỉ 1/100 — REJECTED. Mọi mốc 72.0/100 trước đó chỉ là backend unit test, ĐÃ BỊ HỦY BỎ làm điểm sản phẩm.

## 1. Bắt buộc đọc trước (theo thứ tự)
Workspace: C:\Users\ASUS\Desktop\TNTD_WORKSPACE
1. DOCUMENTATION\15_COMPREHENSIVE_AUDIT_READONLY\README_AUDIT.md (baseline bất biến 34.5/100 — TUYỆT ĐỐI KHÔNG SỬA)
2. DOCUMENTATION\19_MASTER_OVERHAUL_SPEC_V2.md (chẩn đoán T1–T8, quy tắc cứng, 5 Cổng Sự Thật)
3. DOCUMENTATION\20_PLUGIN_GUI_MAP_VFX_REFERENCE_PACK.md (plugin miễn phí, GUI 54 ô, TAB, Lore, Map, VFX)
4. DOCUMENTATION\21_HERO_40_SKILLS_COMBO_AND_VFX_SPEC.md
5. DOCUMENTATION\22_ISLANDS_CRAFTING_ECONOMY_CATALOG.md
6. DOCUMENTATION\23_OVERHAUL_V2_EXECUTION_ROADMAP.md (§Gate A)
7. DOCUMENTATION\16_REMEDIATION_TRACKER.md (§11 V2 Reset, T1–T8, Gate A–E)
8. DOCUMENTATION\DECISIONS_NEEDED_FROM_OWNER.md (D4, D5, D11, D12)
9. STAGING\P27_TEST_READY\logs\latest.log (tìm các dòng 22:36–22:57)

## 2. Ranh giới tuyệt đối (không được vi phạm)
- KHÔNG sửa/ghi đè bất kỳ file nào trong DOCUMENTATION\15_COMPREHENSIVE_AUDIT_READONLY\ (68 file phải giữ nguyên).
- KHÔNG đọc, in, commit SECRETS\ hoặc bất kỳ file API key nào (kể cả file sk-90cb80...txt ngoài Desktop/OneDrive).
- KHÔNG đụng server production SERVER_PAPER\, KHÔNG đụng world/DB/SERVER_PAPER\plugins\PhongGuard-2.0.0.jar (giữ hash 9FB00051…9881).
- KHÔNG kill javaw.exe PID cũ hay tiến trình web node/cloudflared.
- KHÔNG tự bật console server nền/ẩn. Chỉ khi chủ yêu cầu rõ mới mở cửa sổ console trực tiếp.
- Chỉ tải plugin/map MIỄN PHÍ, giấy phép mở chính chủ (Modrinth / Hangar / GitHub / SpigotMC free; PlanetMinecraft). TUYỆT ĐỐI KHÔNG dùng bản crack/leak của các plugin trả phí: ExcellentEnchants, EcoEnchants, zAuctionHouse, AxAuctions, ItemsAdder, Nexo, ModelEngine. Ghi rõ tác giả + license vào DOCUMENTATION\ASSET_LICENSE_LEDGER.csv (hoặc CREDITS.md của pack).
- Sửa code trong nhánh Git mới riêng (ví dụ feat/overhaul-v2-gate-a) dưới PROJECTS\ (repo PROJECTS\.git). 1 commit gọn cho 1 cụm lỗi, ghi rõ T1–T8.

## 3. Nhiệm vụ bắt buộc hoàn thành trong phiên này (Gate A1 → A7)

### A1 — Vá lỗi crash NPC NpcGui.java:47 (T2 — ưu tiên số 1)
- File: PROJECTS\PhongNpc\src\main\java\vn\tntd\npc\NpcGui.java
- Lỗi đã xác minh từ log: ArrayIndexOutOfBoundsException: Index 5 out of bounds for length 5 tại dòng 47. Mảng actions[][] có 5 phần tử {slot, Material, name, List<String> lore, String action} — chỉ số 0..4.
- Sửa dòng 47: a[5] → a[4] (action); dòng 49: a[4] → a[3] (lore).
- Sửa luôn icon() dòng 68–70: đang dùng Component.text(name) và Component.text(s) nhét chuỗi § màu thô → đổi sang LegacyComponentSerializer.legacySection().deserialize(s) (hoặc MiniMessage/TextStyle) rồi bọc TextStyle.plainStyle để giữ màu và bỏ bold.
- Thêm unit test NpcGuiTest (hoặc test trong module PhongNpc) mở GUI cho 13 NPC trong STAGING\P27_TEST_READY\plugins\PhongNpc\config.yml không ném exception.

### A2 — Sửa NPC "cả mớ Alex", không tên, không màu (T2)
- File: PROJECTS\PhongNpc\src\main\java\vn\tntd\npc\NpcService.java
  - Dòng 138: bỏ hardcode setDescription("NPC A_PhongVN") → dùng tên định nghĩa d.name (hoặc bỏ hẳn description).
  - Dòng 154: setCustomNameVisible(false) → true (hoặc để TextDisplay tên rõ tiếng Việt).
  - Dòng 424–425: đang Component.text("§6✦ §f" + d.name + "\n" + d.title) mất màu → dùng LegacyComponentSerializer.legacySection().deserialize(...) + TextStyle.plainStyle, hiển thị tên tiếng Việt chuẩn (không small-caps IPA).
  - Dòng 554–561: runAction("huongdan") đang spam 6 dòng plugin.msg hướng dẫn lệnh rối → thay bằng mở GUI hướng dẫn 54 ô (hoặc giữ 1 dòng ngắn + nút mở GUI), không bắn tường chat.
- File PROJECTS\PhongNpc\src\main\resources\npc_profile.json:7 (và bản copy trong STAGING\P27_TEST_READY\plugins\PhongNpc\npc_profile.json): đổi "model": "slim" → "classic" (hết tay Alex thon).
- Nếu D11 được duyệt theo phương án thay thế hoàn toàn (khuyến nghị): TẢI plugin miễn phí FancyNpcs + SkinsRestorer + FancyHolograms (Modrinth/Hangar) vào STAGING\P27_TEST_READY\plugins\, cấu hình 13 NPC mỗi NPC 1 tên tiếng Việt + skin riêng + click mở GUI, rồi gỡ PhongNpc-1.0.0.jar khỏi staging. Nếu chưa thay plugin, tối thiểu phải vá xong các lỗi PhongNpc ở trên và test lại bằng console khi chủ cho phép.

### A3 — Sửa lỗi chữ tiếng Việt small-caps IPA (T1)
- File: PROJECTS\PhongCore\core-api\src\main\java\vn\aphongvn\phong\api\TextStyle.java
  - Dòng 32: đổi keepAccentedUnchanged = false → true (chữ Việt có dấu phải giữ nguyên hoàn toàn, KHÔNG biến thành IPA + combining mark).
  - Chỉ dùng smallCaps() cho thẻ ASCII ngắn (ᴏᴡɴᴇʀ, ᴀᴅᴍɪɴ, ᴍᴏᴅ, ʙᴜɪʟᴅᴇʀ, ᴠɪᴘ, ᴍᴇᴍʙᴇʀ) hoặc badge bitmap font trong Resource Pack; cấm gọi smallCaps() lên tiếng Việt có dấu.
  - Chạy lại unit test TextStyleS12Test / TextStyleNormalizeViTest (bổ sung test tiếng Việt có dấu: "Tôn Ngộ Không", "Thiếu Niên Tây Du", "Hỏa Nhãn Kim Tinh" — smallCaps giữ nguyên dấu).
  - Đảm bảo mọi chuỗi "§6..." trong NpcGui/NpcService/SkillGui được parse qua LegacyComponentSerializer/MiniMessage, không nhét vào Component.text().

### A4 — Sửa Resource Pack tàng hình & kiểm tra Model 3D (T8)
- File STAGING\P27_TEST_READY\plugins\PhongOps\config.yml: assets-dir hiện trỏ "C:/Users/ASUS/Desktop/TNTD_WORKSPACE/STAGING/PACK_PREVIEW_V2" (sai) → trỏ đúng "C:/Users/ASUS/Desktop/TNTD_WORKSPACE/STAGING/P27_TEST_READY/PACK_DIST/tntd_pack_full.zip" (hoặc đường dẫn tương đối hợp lệ mà ResourcePackService đọc được — kiểm tra lại resourcepack build/status nếu cần).
- STAGING\P27_TEST_READY\server.properties đang có 4 dòng trống:
  resource-pack=
  resource-pack-id=
  resource-pack-prompt=
  resource-pack-sha1=
  → Phải điền thật:
  resource-pack=http://127.0.0.1:8123/tntd_resourcepack.zip (hoặc tên zip server thực tế serve)
  resource-pack-sha1=<SHA-1 40 hex thực tế của zip>
  resource-pack-id=<UUID v5 thật của pack>
  resource-pack-prompt={"text":"Thiếu Niên Tây Du — Gói Tài Nguyên" hoặc dạng text server chấp nhận trên 1.21.11>
- Chạy SCRIPTS\validate_pack.py kiểm tra pack floor 75 (min_format [75,0]/max_format [75,255]), 200 entries, 0 vanilla override.
- Kiểm tra BetterModel: ghi nhận 3 mẫu (blue_wizard, demon_knight, steve) chưa gắn model TNTD; nếu có thể tạo/gắn ít nhất model vũ khí tướng & 1 boss từ .bbmodel có sẵn trong PACK bằng JSON item definition 1.21.4+; nếu chưa kịp thì ghi rõ TODO cho Gate C, không giả vờ đã có 3D.

### A5 — Dọn TAB & cài PacketEvents (T5)
- Kiểm tra STAGING\P27_TEST_READY\plugins\TAB\config.yml đã là mẫu sạch V2 (0 &l / §l, 0 URL giả Www.ThieuNienTayDu.vn, tiếng Việt có dấu chuẩn). Không hoàn tác về bản cũ.
- Tải bản miễn phí chính chủ:
  - TAB (NEZNAMY, Modrinth/Hangar/GitHub) bản hỗ trợ Paper 1.21.11 → đặt STAGING\P27_TEST_READY\plugins\TAB.jar
  - PacketEvents (retrooper, Modrinth/GitHub, GPL-3.0) → đặt a STAGING\P27_TEST_READY\plugins\
- Ghi version + nguồn + license vào PLUGIN_LOCKFILE.csv / ASSET_LICENSE_LEDGER.csv; nếu không tải được trong môi trường không mạng thì ghi rõ BLOCKED_NETWORK kèm lệnh tải cho chủ.

### A6 — Gỡ datapack mcs lỗi & chuẩn bị map Đông Phương (T4)
- Di chuyển (không xóa mất) datapack mcs khỏi STAGING\P27_TEST_READY\world\datapacks\ sang ARCHIVE (ví dụ STAGING\P27_TEST_READY\_disabled_datapacks\mcs_20261226\) để log hết lỗi Couldn't load advancements: [mcs:...] và Malformed 'minecraft:enchantments' component.
- Nếu tải được, tải map miễn phí có license rõ ràng và kiểm duyệt an toàn (Pohorek Fantasy Chinese Lobby / Modrinth Chinese Flying Island Tower / Blue Orchid / SasakaBone Chinese Pagoda 1.21+ / Asian Sanctum), ghi nguồn + tác giả vào DOCUMENTATION\ASSET_LICENSE_LEDGER.csv; nếu không có mạng, tạo sẵn checklist + lệnh tải cho chủ và KHÔNG đè world cũ (backup trước nếu thay).

### A7 — Bắt đầu chuẩn hóa lệnh tiếng Anh & bỏ tellraw hướng dẫn (T3)
- Giữ /tntd làm thương hiệu; alias tiếng Anh theo bảng ở 19_ §2.2 và 23_ Gate A7 (/help, /menu, /hero, /skills, /stats, /settings, /craft, /enhance, /shop, /market hoặc /ah, /trade, /mail, /lock, /quests, /warps, /events, /report, /ask).
- Với mỗi lệnh cũ đổi bảng: thêm tên tiếng Anh làm lệnh chính (hiện trong /help), có thể giữ alias tiếng Việt ẩn để không làm gãy script cũ. Bỏ mọi lời gọi tellraw hướng dẫn nhiều dòng trong NpcService.runAction("huongdan") — chuyển sang mở GUI.

## 4. Bắt buộc kiểm chứng cuối phiên (không được tự cho điểm nếu chưa đạt)
- Nếu máy chủ đã được phép mở console trực tiếp: boot staging 25578 với cửa sổ console HIỆN (không chạy ẩn), tắt sạch bằng stop.
- Báo cáo kết quả thật, phân tách rõ ĐÃ LÀM / CHƯA LÀM / BLOCKED, kèm:
  - Danh sách file đã sửa + diff tóm tắt.
  - Kết quả test Gradle các module bị tác động (lệnh thật + số test PASS/FAIL).
  - Trích log boot xác nhận: 0 ArrayIndexOutOfBoundsException, 0 lỗi mcs/advancement, ResourcePack serve OK, TAB bật, PacketEvents nạp.
  - Cập nhật DOCUMENTATION\16_REMEDIATION_TRACKER.md §11 (từng dòng T1–T8) và bảng Gate A.
- CẤM tự nhận >= 25/100 hay tuyên bố PASS thay chủ: Gate A chỉ PASS khi chủ tự vào game xem ảnh/clip thật và xác nhận. Ghi trạng thái trung thực: GATE_A_PENDING_OWNER_PLAYTEST.
```

---

# PROMPT 2 — TIẾP NỐI: GATE B (PLUGIN CHUẨN MIỄN PHÍ, MAP ĐÔNG PHƯƠNG, GUI 54 Ô, 3-TẦNG CRAFT, LỆNH TIẾNG ANH)

```text
# BÀN GIAO THỰC THI OVERHAUL V2 — GATE B (PLUGIN CHUẨN, MAP THẬT, GUI 54 Ô, CRAFT 3 TẦNG)

Tiếp nối sau khi Gate A đã vá xong ít nhất các lỗi NpcGui crash, TextStyle tiếng Việt, ResourcePack, TAB/PacketEvents.

## 1. Bắt buộc đọc trước
- DOCUMENTATION\19_MASTER_OVERHAUL_SPEC_V2.md
- DOCUMENTATION\20_PLUGIN_GUI_MAP_VFX_REFERENCE_PACK.md
- DOCUMENTATION\22_ISLANDS_CRAFTING_ECONOMY_CATALOG.md
- DOCUMENTATION\23_OVERHAUL_V2_EXECUTION_ROADMAP.md (§Gate B)
- DOCUMENTATION\16_REMEDIATION_TRACKER.md §11 (xem Gate A đã làm tới đâu)

## 2. Nhiệm vụ Gate B (làm trên STAGING\P27_TEST_READY, KHÔNG đụng SERVER_PAPER\, KHÔNG sửa 15_COMPREHENSIVE_AUDIT_READONLY\, KHÔNG đọc SECRETS\, KHÔNG dùng plugin crack)
1. Cài bộ plugin MIỄN PHÍ chuẩn (Modrinth/Hangar/GitHub, ghi license):
   - EconomyShopGUI (Gypopo) — /shop, /sell, /worth → Vault; 5 kệ cơ bản; CHẶN tuyệt đối mọi item custom có PDC tntd:* khỏi shop server.
   - Auction House (ElaineQheart, GPL-3.0) hoặc nâng /market SQL lên GUI 54 ô nếu không tải được AH jar — đăng bán, hết hạn trả /mail, chặn đồ đã /lock và Công Đức.
   - SuperEnchants (Hangar, free) hoặc Custom Enchants (TimCA, MIT, Modrinth) — cấu hình ≥ 12–24 phù chú tiếng Việt theo 22_ §4.1, lore tiếng Việt không tên English thô.
   - AuraSkills 2.4.2 (đã có sẵn): Việt hóa messages/lang vi.yml, đồng bộ chỉ số & tránh cộng trùng XP với PhongRpg.
   - FancyHolograms, Multiverse-Core, DeluxeMenus + NegativeSpaceFont, BetonQuest (thay Quests 5.3.2 lỗi CraftLegacy), MiniMOTD, Chunky, DiscordSRV (nếu mạng cho phép).
2. Tải & nạp map Đông Phương miễn phí:
   - Main lobby (Pohorek Fantasy Chinese Lobby hoặc map free tương đương hợp lệ), ít nhất 1 đảo (Chinese Flying Island Tower / Chinese Pagoda 1.21+ / Blue Orchid).
   - Quy trình bắt buộc: ghi license + author vào ASSET_LICENSE_LEDGER.csv → backup world cũ → quét command block/OP spawner/loot ẩn → import vào STAGING với Multiverse-Core → cập nhật spawn + tntd_spawn + toạ độ 13 NPC + cổng dịch chuyển. 0 lỗi datapack/advancement.
3. Nâng toàn bộ GUI chính lên 54 ô (6×9) thoáng đẹp theo wireframe 20_ §3:
   - /tntd, /hero, /skills, /stats, /settings, /craft, /market (/ah), /mail, /trade, /warps, /events, /help.
   - Chuẩn chữ: tiếng Việt có dấu, 0 bold &l/§l, palette hex Đông Phương (7 bậc rarity #E0E0E0/#5FC29B/#69B8E8/#B58BE8/#E8C15A/#F07BC2/#E26D5C).
   - Loại bỏ hoàn toàn chữ 27 ô nhồi nhét.
4. Viết lại CraftStationGui /craft theo luồng 3 tầng:
   - Tầng 1: Tab Tổng Hợp | 5 Hải Đảo & Bí Cảnh (Ngũ Hành Sơn, Đông Hải Long Cung, Hỏa Diệm Sơn, Hàn Băng Cốc, U Minh Địa Phủ) | Sự Kiện | Cường Hóa & Tái Chế | Kho.
   - Tầng 2 (bấm Đảo): danh sách item (6–8 món) có lore đầy đủ stats, set 2/4, nguồn rơi quái/boss, trạng thái chế tạo.
   - Tầng 3 (bấm Item): công thức, mỗi ô nguyên liệu trong lore ghi rõ "Đang có: X/Y (Túi + Kho)" xanh/đỏ; nút Chế Tạo; xem trước thành phẩm; nút lấy từ kho.
   - Viết unit test cho logic 3 tầng & tính "có/cần" gộp túi+kho.
5. Đổi lệnh người chơi sang tiếng Anh theo bảng 19_ §2.2 (giữ /tntd), ẩn lệnh cũ khỏi /help, 0 tellraw hướng dẫn dài.

## 3. Bằng chứng & báo cáo cuối Gate B
- Ảnh/kiểm chứng cần chủ chụp trong client 1.21.11: /shop chặn tntd:*, /ah mở & đăng bán, 5 GUI 54 ô, 3 màn /craft (có X/Y xanh đỏ), 4 ảnh map Đông Phương mới, /auraskills tiếng Việt.
- Ghi kết quả thật vào DOCUMENTATION\16_REMEDIATION_TRACKER.md §11, không tự nhận > 48/100 khi chủ chưa xác nhận.
```

---

# PROMPT 3 — TIẾP NỐI: GATE C–D (40 SKILLS CLICK-COMBO, VFX 5 LỚP, 3D BOSS, KINH TẾ & CỐT TRUYỆN)

```text
# BÀN GIAO THỰC THI OVERHAUL V2 — GATE C & D (40 KỸ NĂNG CLICK-COMBO, VFX 5 LỚP, MODEL 3D, BOSS & QUEST)

Điều kiện vào: Gate A và Gate B đã có xác nhận của chủ (hoặc ít nhất đã xong bản fix + plugin/map/GUI nền).

## 1. Bắt buộc đọc trước
- DOCUMENTATION\21_HERO_40_SKILLS_COMBO_AND_VFX_SPEC.md (chi tiết đủ 10 tướng × 40 chiêu, combo, VFX 5 tầng, Mana/CD/telegraph)
- PROJECTS\content\heroes\tntd_heroes.yml (SSOT 10 tướng)
- DOCUMENTATION\22_ISLANDS_CRAFTING_ECONOMY_CATALOG.md
- DOCUMENTATION\23_OVERHAUL_V2_EXECUTION_ROADMAP.md (§Gate C, D)

## 2. Nhiệm vụ Gate C — Đại tu PhongSkills (từ 0.0000001/100)
1. Viết ComboCastListener:
   - Cầm vũ khí tướng → R = Chuột phải, L = Chuột trái đánh thường (EntityDamageByEntityEvent).
   - 4 chuỗi: R-R-R (Chiêu 1), R-L-R (Chiêu 2), R-L-L (Chiêu 3), R-R-L (Tuyệt kỹ 4), cửa sổ 1.5s (30 ticks), debounce 180ms, không kích hoạt khi tương tác block/NPC thật.
   - Chế độ phụ Shift+F hotbar 1–4 (theo 19_ §4.1) tuỳ chọn trong /settings.
2. Tạo ComboHudTask (ActionBar): "❖ <Tướng> | Combo: R → R → ? (1.2s) | ❤ HP ✦ Mana" + thông báo thiếu Mana/đang hồi CD rõ ràng; ẩn sau 4s không dùng.
3. Viết lại VfxService thành engine 5 tầng (XÓA vòng lặp 22 hạt DUST cũ dòng 143–160):
   - Lớp 1 Wind-up sigil (ItemDisplay/BlockDisplay pháp trận xoay + hạt + âm mồi).
   - Lớp 2 Hình chiêu (slash arc 3D bằng ItemDisplay/hạt đa lớp cho cận chiến; tia xoắn kép/trụ sáng cho phép; vệt dash sau lưng cho lướt).
   - Lớp 3 Va chạm (vòng sóng mở rộng 2 lớp + hạt tia lửa + âm nổ/thiên lôi pitch riêng + hitstop nhẹ cho Ult).
   - Lớp 4 Phản hồi (số sát thương bay ItemDisplay/TextDisplay packet-only, màu: vàng cam thường / đỏ crit / xanh hồi máu / tím DOT + icon trạng thái).
   - Lớp 5 Hậu chiêu (tro/khói/vệt sáng/bùa ấn debuff 10–80 ticks).
   - Áp dụng đủ 40/40 chiêu theo bảng 21_ §2 (tên, số, màu, âm thanh, telegraph 0.6–0.9s cho Ult).
   - Tối ưu: 1 VfxTicker chung 2 tick, pool ItemDisplay, ≤120 hạt ≤2 display/chiêu, tôn trọng toggle VFX trong /settings.
4. Gắn model 3D & âm thanh:
   - Tạo/gắn model 3D 10 vũ khí tướng + 5 boss (BetterModel .bbmodel → JSON resource pack format 75; ghi license CC0/original vào ASSET_LICENSE_LEDGER.csv).
   - Âm thanh riêng hoặc vanilla pitch layer hợp lý; ghi nguồn.
5. Kiểm tra chống friendly-fire & balance: 2 client cast cạnh nhau, target monsters không trúng đồng đội; test DPS score với HeroBalanceMathTest.

## 3. Nhiệm vụ Gate D — Kinh tế, Boss, Quest, Vận hành
1. Hoàn thiện /shop (EconomyShopGUI, chặn tntd:*), /ah (đăng/mua/hết hạn trả mail/thuế 5%+1%/chặn /lock/CĐ), /trade escrow 2 người thật, /mail claim nguyên tử.
2. 5+ Boss MythicMobs có model 3D BetterModel thật, BossBar, telegraph, top DPS, First-Kill SQLite; hiển thị rõ trong /boss.
3. BetonQuest: Hồi 1 cốt truyện 10 quest chính + 10 daily + GUI sổ nhiệm vụ; nối vào /quests và NPC.
4. Việt hóa nốt AuraSkills và đồng bộ không cộng trùng XP với PhongRpg; kiểm tra Enchants 12–24 phù chú chạy thật tiếng Việt.
5. Cập nhật tài liệu vận hành, backup/rollback, web tntd-web (nếu cần), kiểm tra bảo mật D1/D8 khi có quyết định chủ.

## 4. Bằng chứng cuối phiên
- Quay clip/3 ảnh (Wind-up, Peak, Impact) cho từng chiêu hoặc tối thiểu đủ 40/40 chiêu pass checklist; ảnh boss 3D trong game; ảnh 3-tier craft + shop/ah + quest + phù chú; kết quả test Gradle và log boot 0 SEVERE.
- Cập nhật DOCUMENTATION\16_REMEDIATION_TRACKER.md §11; chỉ đề nghị chủ chấm điểm sau khi chủ xem trực tiếp, không tự chấm.
```

---

# PROMPT 4 — CHỐT KIỂM ĐỊNH GATE E (30 NGƯỜI CHƠI, SPARK, BETA 30 NGÀY, BÀN GIAO 95–100/100)

```text
# BÀN GIAO CHẶNG CUỐI — GATE E (KIỂM ĐỊNH THỰC CHIẾN & ĐIỂM 95–100/100)

Chỉ chạy sau khi Gate A–D đã có ảnh/video + xác nhận của chủ dự án.

## 1. Bắt buộc đọc trước
- DOCUMENTATION\19_MASTER_OVERHAUL_SPEC_V2.md (§7 Thang chấm điểm Gate E)
- DOCUMENTATION\23_OVERHAUL_V2_EXECUTION_ROADMAP.md (§Gate E)
- DOCUMENTATION\18_FINAL_READINESS_AND_100PT_REPORT.md (§7 Cẩm nang Alpha → Beta → Public 1.0)
- DOCUMENTATION\DECISIONS_NEEDED_FROM_OWNER.md (D1–D12)

## 2. Nhiệm vụ
1. Benchmark thật 20–30 bot/người (chỉ chạy khi chủ cho phép, cửa sổ console trực tiếp không ẩn):
   - spark TPS >= 19.5, MSPT p95 <= 35ms, RAM heap ổn định 4–8h.
   - Test 2 client trade/market/friendly-fire, 0 dupe tiền/vật phẩm (chạy lại fuzzer 10k + kiểm kê balances/ledger).
2. Restore Drill thật: backup phong.db + world → giả lập lỗi → khôi phục dưới 30 phút → chứng minh integrity_check=ok + dữ liệu khớp.
3. 30 ngày Beta whitelist: thu log lỗi, ticket, chỉ số cân bằng kinh tế (lạm phát/Gini), tỷ lệ hoàn thành đảo, sửa lỗi phát sinh.
4. Mở khóa Security Gate khi chủ quyết D1–D12: owner UUID, 2FA/BCrypt, rcon off, secrets ACL, BlueMap HTTPS/WAF, offsite 3-2-1. KHÔNG tự đổi khi chưa có xác nhận.
5. Tổng hợp bằng chứng cuối cùng và mời chủ kiểm định trực tiếp (hoặc re-audit độc lập) để chốt điểm thật — chỉ công bố 95–100/100 khi đủ mọi bằng chứng.

## 3. Ràng buộc
- Không đọc/in SECRETS\. Không sửa 15_COMPREHENSIVE_AUDIT_READONLY\. Không đụng SERVER_PAPER\ trừ khi có kế hoạch deploy + backup được chủ duyệt.
- Không tự chấm khống; mọi mục thiếu bằng chứng ghi NOT TESTED và trừ điểm tương ứng.
```
