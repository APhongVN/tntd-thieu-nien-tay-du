# TNTD — PROMPT BÀN GIAO P12 (dán vào hội thoại mới)

## 0. BẠN LÀ AI & MỤC TIÊU

Bạn tiếp quản dự án **Thiếu Niên Tây Du (TNTD)** — mod RPG Minecraft Fabric. Nhiệm vụ: **nâng
chất lượng thực sự** (không phải thêm tính năng bề nổi) cho tới khi một người chơi thật vào
chơi thấy **đẹp, chi tiết, đáng chơi** — như một server VIP hàng đầu.

**Chủ dự án đã vào test thực tế và đánh giá rất gay gắt:**
- Tất cả GUI hiện tại: **1/100**.
- Tất cả tính năng: **1/1000**. Style: **1/1000**. Hệ thống: **1/1000**.
- "Có đầy đủ nhưng **chưa đi sâu**, mới chỉ bề nổi, mới chỉ vòng ngoài — còn **99 vòng** nữa."
- "Code rất nhiều nhưng **không tư duy ý tưởng sáng tạo**."

Hãy tự đặt mình vào các vai: **người mới · người chơi lâu năm · người khám phá · người chơi
vanilla · admin server · nhà thiết kế · builder · nhà phát minh · ông trùm sao chép** — rồi
tự hỏi: *"Có dám cho người chơi trải nghiệm cái này không?"*

## 1. ĐƯỜNG DẪN (bắt buộc dùng đúng)

```
WORKSPACE : C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE
SOURCE    : <WORKSPACE>\PROJECTS\ThieuNienTayDu
DOCS      : <WORKSPACE>\DOCUMENTATION
CONTROL   : <WORKSPACE>\DOCUMENTATION\EXECUTION_CONTROL
STAGING   : <WORKSPACE>\STAGING
BACKUPS   : <WORKSPACE>\BACKUPS
TEST_LOGS : <WORKSPACE>\TEST_RESULTS
QA INSTANCE (chơi test) : C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\TNTD_MapMoi_20261217
  (Prism name: "TNTD Map Moi"; saves: TNTD_WORLD_V2_STAGING, + bản copy TNTD_TEST_PLAY_20261223)
PRIMARY INSTANCE (KHÔNG ĐƯỢC ĐỤNG) : ...\instances\1.21.11(1)
  (mod TNTD jar của primary phải luôn là 38A6EAE4…A661; save TNTD_RADMIN_WORLD / "New World")
```

## 2. TRẠNG THÁI HIỆN TẠI (đã verify ở cuối phiên trước)

| Mục | Giá trị |
|---|---|
| **Candidate mới nhất** | `<STAGING>\P11_20261223\ThieuNienTayDu-1.0.0-P11_20261223.jar` |
| **SHA-256** | `A81658881A4F2304B09A9442B10DA61540EA8D2F9BDAC9DAC0B69D559241DF2A` (1,056,726 B) |
| **Đã cài QA** | qa mods\ThieuNienTayDu-1.0.0.jar = A8165888 (backups .P8_/P9_/P10_*.bak còn trong mods) |
| **Primary** | KHÔNG đụng: 38A6EAE4… |
| **Build** | `gradlew clean build` SUCCESS 43s |
| **Tests** | **JUnit 209/209** (43 suite) · **GameTest 33/33** · `PermissionAuditTest` ALL PASSED |
| **Checkpoint gần nhất** | BACKUPS\P9_CMD_DROP_TNTD_20261221\PRE (178 file) — hãy tạo checkpoint MỚI trước khi sửa |
| Code | 147 java main (~33k dòng), 41 test, 12 gametest, 157 lệnh gốc |

**Nền tảng:** MC **1.21.11** · Fabric Loom 1.16-SNAPSHOT · Fabric Loader **0.19.5** · Yarn
1.21.11+build.4 · fabric-api 0.141.6+1.21.11 · sgui 1.12.0+1.21.11 (include) · Java 21.

## 3. QUY TẮC BẤT BIẾN (đọc trước khi làm gì)

1. **KHÔNG** sửa primary jar/world. **KHÔNG** dừng tiến trình của người dùng. Giữ candidate cũ.
2. **KHÔNG** để env `TNTD_WORLD_BAKE` set; không có `world_bake_trigger.txt` (bake tự động sẽ ghi đè map). Mọi bake chỉ trên scratch world QA đã xác nhận.
3. **Luôn** tạo checkpoint `BACKUPS\P12_<việc>_<stamp>\PRE` (copy src + SHA manifest) trước khi sửa.
4. Testing: **`gradlew build` đã bao gồm `:runGameTest`** (không có task `runGameTestServer`).
5. **Giới hạn công cụ:** mỗi lệnh shell bị cắt ~30s → chạy `clean build`/`runServer` bằng
   `Start-Process` một file .bat (ghi log vào TEST_RESULTS) rồi poll log. Đừng chạy inline.
6. Sửa xong mỗi nhóm → chạy build → xem `JUnit + GameTest` → stage candidate mới tên riêng
   (`STAGING\P12_<date>\...`) → cài QA → cập nhật docs.
7. **Trung thực:** không đánh dấu PASS khi chưa có bằng chứng; ghi rõ gì CHƯA test.
8. **Có test flaky** `TransactionJournalIntegrityTest.migratesV10SchemaTwoActiveRecordsAndLegacyTombstones`
   (chạy riêng PASS, trong `clean build` thỉnh thoảng fail ở `journal.begin(daily(newId))` — nghi
   AtomicJsonFile/Windows hoặc state test; **cần điều tra và làm nó deterministic**).
9. QA đã tắt trong `config\EssentialCommands.properties`: `enable_home=false`, `enable_rtp=false`
   (để `/home` `/rtp` là của TNTD — brigadier gộp node trùng tên, đã chứng minh bằng bytecode).
   **Primary chưa tắt** (chỉ cần khi promote).

## 4. ĐÃ LÀM GÌ TỪ P1 → P11 (tóm tắt để không làm lại)

- P1–P4: audit, fix, mana thật cho skill, persistence atomic, race cooldown persist, cumulative report.
- P6: HUD visual overhaul (TntdPalette/TntdGlyphs), ActionBar/Scoreboard Text-API, BossBar 128 block, 3 HudVisualGameTests.
- P8: sửa **xung đột tên lệnh** (brigadier gộp node trùng tên — chứng minh bằng javap):
  `/trade`→`/npctrade`, `/lp` bỏ (LuckPerms), `/reload` bỏ (vanilla), `/hero` hợp nhất.
- P9: bỏ tiền tố `tntd` (`/home /rtp /race /sec /tgive`), **Jail/Mute thật** (PunishmentManager,
  JailCell), `VanillaHeroGui`, `VanillaCraftTradeGui` (bàn chế 54ô), `AdminPanelGui` `/panel`,
  `/perm`, mixin chặn nổ + chặn ném đồ trong SafeZone, fix CRITICAL "người mới không chọn được
  tướng" (STARTING_BALANCE 1000 < HERO_SWITCH_COST 2500 → lần đầu miễn phí), `/home` trần,
  Help 14/14 topic (sửa switch-key sai), headless boot OK.
- P10: **Thiên Mệnh Bài** (`/destiny` — mỗi ngày rút 3 lá, chọn 1, 8 loại, streak ≥3/≥7 ra lá
  hiếm), GuiOpenGameTests 3 (mở GUI + bấm thật).
- P11: **TimeText** — chuẩn hoá thời gian tiếng Việt có dấu (giây/phút/giờ/ngày/tháng), thay
  toàn bộ `"5s"`; sửa chuỗi thiếu dấu (DiTich, PvPArena).

**Tài liệu nên đọc:** `DOCUMENTATION\WAVE_P9_SERVER_POLISH.md`, `P9_FULL_AUDIT_INVENTORY.md`,
`WAVE_P8_COMMAND_COLLISION.md`, `ROADMAP_P9_SERVER_POLISH.md`, `PROTECTION_MODS_AUDIT_P9.md`,
`EXECUTION_CONTROL\NEXT_ACTION.md` + `AUTONOMOUS_EXECUTION_STATE.md` + `MASTER_TASK_LEDGER.csv`.

## 5. ĐÁNH GIÁ CỦA CHỦ DỰ ÁN SAU KHI VÀO TEST (chuẩn chất lượng cần đạt — đừng cãi)

> "Tất cả mọi thứ vẫn rất chi là kém, trau chuốt thêm từng tính năng từng phần đi rồi thêm mới ý
> tưởng, ý tưởng trong ý tưởng thế mới đi xa." · "+1 điểm so với trước đây, còn thiếu 99 điểm nữa."

| Hạng mục | Điểm | Vấn đề cụ thể (nguyên văn) |
|---|---|---|
| **GUI tất cả** | 1/100 | GUI hero/panel/trade/help/tộc vẫn "gui cùi"; menu help **không** giống server xịn; font mặc định xấu |
| **Tính năng** | 1/1000 | Có nhiều nhưng **chưa đa dạng, chưa đẹp, chưa chi tiết từng tính năng** |
| **Style** | 1/1000 | Chưa có bản sắc riêng |
| **Hệ thống** | 1/1000 | "Mới chỉ vòng ngoài, còn 99 vòng nữa" |
| **VFX tướng** | **0/10** | "VFX các tướng vẫn như cũ, không thay đổi = 0đ"; đổi mà không nâng cấp cũng 0đ → **phải đập xây lại toàn bộ**, hiệu ứng nhiều hơn, **phải có mô hình** |
| **Map** | quá tệ | "Quá tệ kém tới nổi không muốn nhìn; đã bảo lên mạng copy công trình không chịu nghe" |
| **Item VFX** | chưa hiện | Item VFX không hiển thị (cần fix); nhiều model display **không tự xoá khi hết time** (rò rỉ display entity) |
| **ActionBar** | ổn, chưa đẹp | "Thanh ActionBar ổn nhưng chưa đẹp" |
| **Cooldown item** | thiếu | "Item chưa hiện thời gian hồi chiêu; giống lúc khiên bị phá"; đang hồi mà ấn chuột phải → `tellraw`; `tellraw` lặp y hệt thì **KHÔNG hiện** (chống spam) |
| **Trade item** | chưa làm | "Làm luôn trade item làm hết, t không động tay gì nữa" → `/npctrade` hiện có **chưa phải** trade item chủ dự án muốn |
| **NPC / phù thủy** | cần model | "dân làng bị sét đánh → phù thủy; nên dùng **model các skin của người chơi khác** cho đẹp; lấy **ĐẦU người chơi** làm menu help đẹp hơn; đặt biệt danh cho NPC, có tên đàng hoàng" |
| **Tộc** | xấu, sơ sài | "phần tộc quá xấu; tộc còn sơ sài" |
| **Hero GUI** | kém | "gui hero cx kém" |
| **Aura skill** | copy vẫn kém | "Aura skill có copy nhưng vẫn kém" |
| **Display** | mù quáng | "đừng cố gắng mò mẫm cái block display kém hiện tại" — phải **học** TextDisplay/model chuẩn |
| **Thiếu** | — | **chưa có score, chưa có tab, chưa có rank** rõ ràng trong UI |

## 6. THỨ TỰ ƯU TIÊN ĐỀ XUẤT (tự quyết theo tác động người chơi)

1. **VFX tướng đập xây lại** (0đ → phải có: nhiều hiệu ứng hơn + **mô hình/model**), và **fix item VFX
   không hiển thị** + **display entity không tự xoá** (leak). Học TextDisplay/GeoSkin trước khi làm.
2. **GUI đẹp toàn bộ** (hero/tộc/panel/trade/help): font **smallcap + chữ thường có dấu**, bảng màu,
   glyph, layout chuẩn server xịn. Menu help dùng **ĐẦU người chơi** (player head/skin).
3. **NPC có tên đàng hoàng** (biệt danh Tây Du), villager→**phù thủy** khi sét đánh, dialog đẹp.
4. **Trade item làm hết** (bàn chế nguyên liệu → vật phẩm, người chơi không phải động tay gì thêm).
5. **Cooldown item**: hiện thời gian hồi; ấn khi đang hồi → `tellraw`; **dedup** tellraw lặp y hệt.
6. **Score / Tab / Rank** UI rõ ràng.
7. **Map**: lên mạng copy công trình tham khảo (hợp pháp), bake trên world QA.
8. **Tộc** sâu hơn + đẹp hơn; **Aura skill** tune thật chứ không copy.
9. Fix flaky test `TransactionJournalIntegrityTest`; `/warp` dead code; 4 mod overlap.

## 7. 100 CÂU HỎI ĐỊNH HƯỚNG (chủ dự án yêu cầu — phải trả lời được khi làm)

### A. Ý tưởng (10)
1. Server VIP nào ngoài đời TNTD học được? 3 tham chiếu cụ thể.
2. Người chơi có 30 giây đầu — điều gì khiến họ "wow"?
3. Mỗi ngày người chơi có bao nhiêu lý do đăng nhập? Liệt kê ≥5.
4. "Ý tưởng trong ý tưởng" của Thiên Mệnh Bài là gì? Nó có ≥3 tầng sâu không?
5. Tính năng nào là "điểm nhấn" (signature) khiến server khác?
6. Nếu xoá 1 tính năng người chơi có phản đối không? Nếu không → đáng tồn tại không?
7. Chủ đề Tây Du/Tu Tiên thể hiện ở đâu ngoài tên lệnh?
8. Tính năng nào là bản sao server khác mà chưa "Tây Du hoá"?
9. Người chơi mới hiểu hệ thống trong 5 phút không? Chỗ nào tắc?
10. Thêm 10 tính năng nữa thì 3 tính năng nào giữ người chơi lâu nhất?

### B. Tính sáng tạo (10)
11. Code hiện tại phần nào "sáng tạo", phần nào "copy cho có"?
12. Đã chủ động **nghiên cứu server VIP** (GUI/VFX/model) chưa? (chưa = 0đ)
13. Style chữ/màu/glyph có được thiết kế (bảng màu/bảng glyph) hay lấy đại?
14. Có ý tưởng nào bỏ dở vì "không biết làm model" không?
15. Không được copy thì còn thiết kế được GUI đẹp không?
16. Âm thanh/nhạc/hiệu ứng chọn có chủ đích theo chủ đề tu tiên không?
17. Có tính năng "độc quyền" của TNTD mà server khác không có?
18. Đã thử "ý tưởng trong ý tưởng" thật chưa? Ví dụ cụ thể.
19. VFX tướng: đã tự hỏi "studio game sẽ dựng kỹ năng này thế nào?" chưa?
20. Điều gì khiến bạn tự hào nhất về code vừa viết? (không có → chỉ gõ chữ)

### C. Trải nghiệm (10)
21. Bấm `/help` — người chơi tìm được gì trong 10 giây?
22. Người mới làm gì đầu tiên? Chỉ dẫn ở đâu? Có "Unknown command" ở đâu không?
23. Đếm số lần người chơi bị "kẹt" vì không hiểu.
24. GUI hero: có đẹp, có xem trước chiêu, có giá rõ không?
25. GUI tộc: sơ sài không? Người chơi cảm nhận lợi thế mỗi tộc không?
26. Cooldown: người chơi biết còn bao lâu không? Có spam `tellraw` không?
27. VFX tướng đọc được không? Có quá nhiều particle gây lag không?
28. Map: người chơi nhận ra đường đi không? Có landmark nhận diện từ xa không?
29. NPC có tên đàng hoàng, dialog, đầu người chơi không? Hay villager vô hồn?
30. Người chơi vanilla (không mod) thấy được gì? GUI có dùng được không?

### D. Tính năng (10)
31. List lệnh người chơi + admin (157 lệnh gốc) — nhóm nào còn thiếu?
32. "Trade item làm hết" nghĩa là gì? `/npctrade` hiện có đủ không, còn thiếu gì?
33. Hệ thống tộc đủ sâu chưa? (level, kỹ năng tộc, tương tác, PvE/PvP)
34. Aura skill "copy nhưng vẫn kém" — khác gì bản gốc? Đã tune cân bằng chưa?
35. Boss có đa dạng cơ chế không, hay chỉ thêm máu?
36. Kinh tế: shop/đấu giá/npc có đủ việc để làm không?
37. Quest có cốt truyện không, hay chỉ "giết 5 quái"?
38. Pet có vai trò gì không, hay chỉ trang trí?
39. Rank/cảnh giới thay đổi gameplay thật không, hay chỉ số?
40. Tính năng nào đã làm nhưng **chưa từng có người chơi thực sự dùng** vì khó tìm?

### E. Fix/bug (10)
41. Item VFX không hiển thị — nguyên nhân? (display entity? packet? position?)
42. Model display không tự xoá khi hết time — leak ở đâu? Đã có cleanup chưa?
43. Cooldown item "giống lúc khiên bị phá" — lỗi render gì?
44. `tellraw` lặp y hệt vẫn hiện — cần dedup ở đâu?
45. Font mặc định → smallcap + chữ thường có dấu: resource pack hay Text API?
46. Test flaky `TransactionJournalIntegrityTest` — làm deterministic thế nào?
47. 4 mod overlap (antilog, phongcheckprofiles, noobtrade, trade, panda-anti-spam) — giữ hay bỏ?
48. `/warp` của TNTD là dead code (essential_commands giữ) — xử lý sao?
49. Headless server boot + mixin có thật sự sạch (0 ERROR)?
50. Client runtime: GUI nào chưa từng được mở bằng mắt?

### F. Sau khi làm xong (10)
51. Mỗi tính năng "chi tiết hơn" thật không, hay chỉ đổi tên?
52. GUI đạt "server xịn" chưa? So với tham chiếu câu 1.
53. VFX tướng "đập xây lại" thật không, hay chỉ đổi màu?
54. Map "đáng nhìn" chưa? Đã copy công trình tham khảo chưa?
55. Có test tự động chứng minh mỗi cải tiến không?
56. Người chơi mới "wow" trong 30 giây đầu chưa?
57. Tính năng nào bạn làm "vừa đủ" nhưng thực ra chưa đạt?
58. Code còn "code cho có" không, hay đã tư duy thật?
59. 100 câu hỏi này bạn trả lời được bao nhiêu %?
60. Nếu chủ dự án vào lại sau khi bạn làm, họ có nói "tệ" không?

### G. Kiểm tra/đánh giá (10)
61. `gradlew clean build` xanh không? JUnit/GameTest bao nhiêu?
62. Candidate hash có tái lập không?
63. Mỗi thay đổi lớn có checkpoint trước không?
64. Primary có bị đụng không?
65. Env `TNTD_WORLD_BAKE` rỗng không trước khi build/test?
66. Có screenshot thật cho mỗi thay đổi visual không? (model này KHÔNG đọc được ảnh → cần người xem)
67. Test có chạy trên server thật (GameTest) hay chỉ logic thuần?
68. Mod manifest có cập nhật không?
69. Headless boot có 0 ERROR không?
70. Docs điều hành (STATE/LEDGER/TIMELINE/NEXT_ACTION) có cập nhật không?

### H. Định hướng sâu (10)
71. P12 nên làm gì trước: VFX tướng, GUI đẹp, map, hay trade item?
72. Học ở đâu? (Fabric docs, TextDisplay API, model/geo, server VIP) — ghi URL + lý do.
73. "Đập xây lại VFX" cụ thể: giữ/bỏ code cũ? TextDisplay hay particle hay model?
74. GUI đẹp: Text API + resource pack (glyph/font) hay vẫn SGui? Vanilla client thấy gì?
75. Map "copy công trình": nguồn nào hợp pháp? Bake trên QA world, không đụng world gốc.
76. NPC "đầu người chơi": lấy skin từ đâu (API Mojang? mod?) và render thế nào?
77. "Font smallcap + chữ thường có dấu": resource pack font hay Text style? Test render thế nào?
78. Cooldown item: TextDisplay hay action bar hay both? Dedup tellraw bằng cách nào?
79. Model display tự xoá: cleanup theo tick, theo sự kiện, hay theo TTL?
80. Ưu tiên theo tác động người chơi: xếp hạng 5 việc lớn nhất.

### I. Giải quyết định hướng (10)
81. Với mỗi việc ở câu 80, mô tả "định nghĩa xong" đo được bằng test/ảnh.
82. Việc nào cần model/texture mới? Tạo ở đâu, lưu ở đâu?
83. Việc nào cần resource pack? Nâng cấp `STAGING\TNTD_RPG_PACK_*` được không?
84. Cần tham khảo mạng ở đâu (Fabric API docs, Skull API, TextDisplay, server VIP)?
85. Rủi ro kỹ thuật lớn nhất của P12 là gì?
86. Cách đo "đã tiến bộ" khách quan (số test, số GUI dùng vanilla, số VFX khác nhau)?
87. Nếu chỉ làm được 1 việc lớn trong phiên này, làm việc nào?
88. Cần người xem ảnh không? Nếu có, gửi ảnh vào đâu cho chủ dự án xem?
89. Cần owner quyết định gì trước khi bắt đầu?
90. Cách tránh "làm nhiều nhưng nông"?

### J. Đi sâu định hướng (10)
91. Hệ thống nào sâu nhất hiện tại? Sâu thật bao nhiêu tầng?
92. Tính năng nào chỉ là "vỏ"? Bỏ vỏ thì còn gì?
93. Tính năng nào kết nối với tính năng khác không, hay rời rạc?
94. Loop gameplay chính (vào → làm gì → nhận gì → mạnh hơn → làm gì tiếp) hoàn chỉnh chưa?
95. Có nội dung cho 50 giờ chơi không, hay chỉ 1 giờ?
96. "Ý tưởng trong ý tưởng" của P12 là gì? (cụ thể, không chung chung)
97. Tính năng nào đáng phát triển thành "hệ con" riêng (VD: tộc, Thiên Mệnh Bài)?
98. Tính năng nào nên MẠNH HƠN nữa thay vì thêm mới?
99. Người chơi level cao làm gì? Có nội dung end-game không?
100. Nếu chỉ được giữ 5 tính năng, giữ 5 nào? Vì sao?

## 8. YÊU CẦU CUỐI
- Trả lời **100 câu hỏi** này thành tài liệu `DOCUMENTATION\P12_ANSWERS.md` trước khi code.
- Mỗi nhóm việc: checkpoint → code → test → build → ảnh (nếu có thể) → docs.
- **Đọc web** (Fabric docs, TextDisplay/Skull API, server VIP) — ghi URL đã đọc + lý do.
- Đừng dừng ở "đủ dùng": chủ dự án nói còn **99 vòng** nữa.
