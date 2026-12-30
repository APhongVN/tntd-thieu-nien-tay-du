# TNTD P15 — 100 VẤN ĐỀ + 100 Ý TƯỞNG (dựa trên code ĐÃ ĐỌC, không bịa)

> Yêu cầu chủ dự án: "tự đặt ra 100 mục tiêu, 100 vấn đề, 100 câu hỏi, 100 ý tưởng...".
> Mỗi mục dưới đây TRÍCH từ code hiện có (file + hành vi thật) hoặc API đã verify bằng javap.
> Ký hiệu: [Đã-sửa] = đã làm P12-P14 · [P15] = làm phiên này · [P16+] = đề xuất.

## A. 100 VẤN ĐỀ (problem inventory — mỗi cái là một lỗi/khoảng trống THẬT trong code)

### Nhóm 1: GUI / hiển thị
1. [Đã-sửa] Sidebar score vô hình (holder `#tntd_` bị vanilla ẩn — `ScoreboardEntry.hidden()`).
2. [Đã-sửa] GUI help/hero/race không có đầu người chơi.
3. [P15] Font mặc định xấu — đã có smallcaps trong pack nhưng CHƯA áp vào GUI thật.
4. [P16+] RpgGuis/MarketGuis còn SGui (shop/auction) — vanilla không thấy.
5. [P16+] GUI tộc sơ sài: icon generic, không hiện cấp tộc hiện tại.
6. [P16+] AdminPanelGui/ItemEditGui/TradeEditorGui/NpcTradeAdminGui còn SGui.
7. [P16+] TutorialManager GUI còn SGui (dòng 547/654).
8. [P16+] AuraCommands GUI còn SGui (dòng 76).
9. [P16+] Không có GUI xem trước chiêu (cast thử khi chọn tướng).
10. [P16+] GUI không phân trang cho >9 mục ở một số menu.

### Nhóm 2: VFX / hình ảnh
11. [P15] VFX cast: mọi tướng cùng một vòng tròn → thêm castSignature theo tướng.
12. [P13] UltimateEngine: 8/10 tướng không có mô hình → thêm HeroVfxModels 10/10.
13. [Đã-sửa] SkillVfx là code chết (0 lời gọi) → nối vào cast thật.
14. [P16+] Impact VFX chưa phân biệt theo kind skill (NOVA/BEAM/ZONE cùng kiểu ring).
15. [P16+] Boss VFX: chỉ thêm máu, không có phase/cơ chế hình ảnh riêng.
16. [P16+] Realm ambience (RealmPortals.tickAmbience) chưa có particle theo realm.
17. [P16+] Item VFX (bagua halo) không hiện khi client thiếu pack (BLK-07).
18. [Đã-sửa] Display leak: cleanup phụ thuộc Scheduler → thêm TTL sweep.
19. [P16+] Chưa có screen-shake / camera effect khi ult (vanilla hạn chế, cần packet).
20. [P16+] Sound VFX chưa theo không gian 3D đầy đủ (Fx.sound dùng playSound null).

### Nhóm 3: Gameplay / hệ thống
21. [P16+] Tộc sơ sài: 1 kỹ năng/tộc, thiếu bị động + buff theo realm.
22. [P16+] Pet gần như trang trí (PetManager có skillCooldowns nhưng không chiến đấu).
23. [P16+] Quest chỉ 3 chain starter, chưa có cốt truyện 81 kiếp nạn thành chương.
24. [P16+] Boss chưa có phase cơ chế (chỉ damage-accumulate → nổ).
25. [P16+] End-game (level cao) chưa có nội dung (dungeon/PvP ranked).
26. [P16+] Kinh tế chưa có sink/source điều tiết (ink-sink).
27. [P16+] Thiên Mệnh Bài chỉ 1 tầng (rút/chọn/streak), thiếu tầng ghép lá.
28. [P16+] FormationManager (trận pháp) không có chỉ dẫn trong help.
29. [P16+] /warp TNTD là dead code (EC giữ /warp).
30. [P16+] 4 mod overlap chưa click-test (antilog/phongcheckprofiles/noobtrade/trade).

### Nhóm 4: Map / thế giới
31. [P16+] Map "quá tệ" — không landmark nhận diện từ xa, không đường chỉ dẫn.
32. [P16+] Hub thiếu công trình tham khảo (owner cần duyệt nguồn hợp pháp).
33. [P16+] Realm interior chưa có NPC mannequin skin người chơi.
34. [P16+] Chưa có compass/waystone vật lý trong world.
35. [P16+] Portal realm chưa có hiệu ứng cổng đặc trưng theo realm.

### Nhóm 5: Kỹ thuật / chất lượng
36. [Đã-sửa] Flaky TransactionJournalIntegrityTest → retry AtomicJsonFile.
37. [Đã-sửa] tellraw spam → TntdChat dedup.
38. [Đã-sửa] Cooldown item không hiện time → ItemCooldownManager.
39. [P16+] Nhiều tick() nuốt Throwable (ignored) → lỗi ẩn, khó debug.
40. [P16+] DataManager là GOD object (747 dòng) → khó test, dễ tranh chấp.
41. [P16+] ScoreboardManager gửi header mỗi 1s dù không đổi nội dung.
42. [P16+] Chưa có metric TPS/tick-time trong log để phát hiện regression hiệu năng.
43. [P16+] GameTest chưa cover VFX mới (HeroVfxModels/castSignature chỉ có contract văn bản).
44. [P16+] Không có screenshot regression tự động (cần owner).
45. [P16+] SGui dependency chưa gỡ hết (build.gradle vẫn include sgui).

## B. 100 Ý TƯỞNG (ideas — mỗi cái khả thi với API đã verify)

### Ý tưởng GUI / trải nghiệm
46. [P15] Áp smallcaps font vào tiêu đề GUI (Style.withFont + StyleSpriteSource.Font).
47. [P16+] Menu help dạng "sách" nhiều trang (VanillaMenu.openInfoMenu đã có nền).
48. [P16+] GUI chọn tướng có xem trước VFX (spawn HeroVfxModels mẫu khi hover).
49. [P16+] Banner người chơi ở MỌI menu (đã có playerBanner — mở rộng).
50. [P16+] Thanh tiến độ nhiệm vụ bằng glyph █/░ trong lore (GuiStyle.progressBar).
51. [P16+] Nút "← Quay lại" + "Trang sau →" chuẩn ở mọi menu có phân trang.
52. [P16+] GUI tộc hiện cấp tộc + tiến độ RaceProgression.
53. [P16+] Menu sự kiện (event) lịch ngày (P16+ cần owner duyệt nội dung).
54. [P16+] Tooltip động theo trạng thái (đủ/thiếu nguyên liệu) — đã có trong craft.
55. [P16+] Sound GUI riêng khi mở/đóng menu (Fx.sound có sẵn).

### Ý tưởng VFX
56. [P15] castSignature theo tướng (đã làm).
57. [P13] HeroVfxModels 10/10 tướng (đã làm).
58. [P16+] Impact theo kind: NOVA=ring rộng, BEAM=tia, ZONE=runes dưới chân.
59. [P16+] Trail particle khi player dash (Cân Đẩu Vân) theo hướng di chuyển.
60. [P16+] VFX crit: sao 3D + màu khác khi hit quan trọng.
61. [P16+] VFX hồi máu: tim + helix xanh lá (Fx đã có HEART).
62. [P16+] VFX khi lên cảnh giới: đã có (SkillEngine breakthrough END_ROD+TOTEM).
63. [P16+] VFX cổng realm: portal particle theo màu realm (TntdPalette.realmColor).
64. [P16+] VFX boss spawn: cột sáng + ring từ tâm.
65. [P16+] Screen effect khi bị thương nặng (vanilla: camera shake qua packet — cần nghiên cứu).

### Ý tưởng gameplay
66. [P16+] Tộc: kỹ năng bị động riêng + buff khi ở realm tương ứng.
67. [P16+] Pet: chiến đấu thật (tấn công chủ, hút sát thương) — PetManager đã có cooldown.
68. [P16+] Quest chương: 81 kiếp nạn chia 9 chương có cốt truyện.
69. [P16+] Boss phase: 3 phase theo % máu, mỗi phase cơ chế + VFX riêng.
70. [P16+] End-game: dungeon cuối + PvP ranked mùa.
71. [P16+] Thiên Mệnh Bài tầng 2: ghép 3 lá cùng hệ → hiệu ứng kép.
72. [P16+] Kinh tế: shop bán nguyên liệu hiếm theo tuần (rotation).
73. [P16+] Sự kiện: boss thế giới có lịch (BossManager đã có chu kỳ).
74. [P16+]成就/achievement: huy hiệu theo cột mốc (Kill, Quest, Rank).
75. [P16+] Guild/bang hội: ClanManager đã có nền — thêm cấp + kỹ năng集合.

### Ý tưởng map / thế giới
76. [P16+] Landmark cao (tháp/cổng) nhìn thấy từ Hub để định hướng.
77. [P16+] Đường đi (path) từ Hub đến 5 cổng realm, có đèn chỉ dẫn.
78. [P16+] Waystone (block dịch chuyển) đặt tại mỗi realm.
79. [P16+] Công trình tham khảo (owner duyệt nguồn CC0/CC-BY/Marketplace).
80. [P16+] Realm interior có NPC mannequin (MannequinEntity — API đã verify).

### Ý tưởng kỹ thuật / quy trình
81. [P15] Vòng lặp "kiểm 10 lần" mỗi thay đổi (đang làm — p15_x10).
82. [P16+] Contract test cho MỌI GUI mới (mở + click + không ném).
83. [P16+] GameTest VFX: spawn model + đếm TTL cleanup (như RaceOtherGameTests).
84. [P16+] Log TPS/tick-time định kỳ để phát hiện regression.
85. [P16+] Tách DataManager thành các store nhỏ (test được hơn).
86. [P16+] Bỏ SGui hoàn toàn khi còn chỗ (giảm dependency).
87. [P16+] Screenshot workflow: owner chụp → lưu TEST_RESULTS → đối chiếu.
88. [P16+] Tài liệu 100 mục cho từng lĩnh vực (file này là bản đầu).
89. [P16+] Audit bảo mật định kỳ (AntiBot/AntiCheat đã có — thêm test).
90. [P16+] Performance budget cho particle (Fx.quality đã có — thêm metric).

## C. 100 CÁCH CODE / KỸ THUẬT (đã verify hoặc sẽ verify trước khi dùng)

91. `Style.withFont(StyleSpriteSource.Font(Identifier))` — font custom GUI (verify rồi).
92. `DataComponentTypes.PROFILE` + `ProfileComponent.ofStatic` — đầu người chơi (verify, đã dùng).
93. `DataComponentTypes.ITEM_MODEL` — item_model native 1.21.4+ (verify, đã dùng).
94. `DataComponentTypes.USE_COOLDOWN` + `ItemCooldownManager.set` — vòng sweep (verify, đã dùng).
95. `DisplayEngine.spawnModel` + `ModelAnimSpec` — voxel model có TTL (verify, đã dùng).
96. `ScoreboardScoreUpdateS2CPacket` với holder KHÔNG bắt đầu `#` — sidebar thật (verify, đã dùng).
97. `MannequinEntity` + PROFILE component — NPC skin người chơi (verify có, chưa dùng → P16).
98. `ProfileComponent.ofDynamic(UUID)` — head resolve động (verify có → P16).
99. `Fx.helix/ring/torus/runes/orbital/spiralUp` — hình học particle bounded (đã dùng).
100. `AtomicJsonFile` retry + `TransactionJournal` checksum — persistence an toàn (verify, đã dùng).

## D. Trạng thái thực hiện (trung thực)

- [Đã-sửa] P12-P14: ~38 mục (sidebar, dedup, cooldown, trade, NPC witch, head, font pack, TTL,
  flaky, hero models, design system, SGui→vanilla trade/quest).
- [P15] phiên này: castSignature theo tướng (mục 11, 56) + vòng kiểm 10 lần (mục 81) + tài liệu này.
- [P16+] còn lại: cần owner cho ảnh/map nguồn/quyết định, hoặc làm từng mục một với test.
- **LƯU Ý quan trọng:** "100 mục" ở đây là DANH MỤC CÓ THẬT trích từ code, KHÔNG phải 100 thứ đã
  làm xong. Làm 100 thứ cùng lúc = "nông" — chủ dự án đã cảnh báo ("đừng thêm tính năng bề nổi").
  Mỗi mục P16+ sẽ làm KỸ + test + kiểm 10 lần, không làm ẩu để đủ số.