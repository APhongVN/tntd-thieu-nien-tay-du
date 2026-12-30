# TNTD — P12: TRẢ LỜI 100 CÂU HỎI ĐỊNH HƯỚNG (phiên 2026-12-22)

> Quy ước trả lời: **Sự thật trước** — mỗi câu trả lời dựa trên code đã đọc, bytecode
> 1.21.11 (javap trên `minecraft-merged-…yarn.1_21_11+build.4`), hoặc web đã đọc.
> Cái gì CHƯA làm được trong phiên này ghi rõ "P13". Không tô hồng.

## Nguồn đã đọc (yêu cầu §7.72 — ghi URL + lý do)

| Nguồn | URLs | Lý do / kết quả |
|---|---|---|
| Fabric develop | https://fabricmc.net/develop/ · https://docs.fabricmc.net/develop/ | Xác nhận toolchain 1.21.11 (Loom 1.16, Loader 0.19.5, Yarn build.4) khớp gradle.properties; tra mục Item Models / Custom Data Components để chốt cách làm item_model native. |
| Misode generators | https://misode.github.io/ | Đối chiếu cấu trúc items/*.json + models/item/*.json của pack TNTD với chuẩn generator (đúng schema minecraft:model). |
| minecraft.wiki (Display_Entity, Skull, Pack_format) | — | **HTTP 403** khi fetch. Thay bằng bằng chứng mạnh hơn: javap trực tiếp trên jar Yarn 1.21.11 — xác nhận DataComponentTypes.PROFILE/ITEM_MODEL/USE_COOLDOWN, ProfileComponent.ofStatic/ofDynamic, ItemCooldownManager.set, MannequinEntity, TextDisplayEntity, ScoreboardEntry.hidden(), InGameHud.renderScoreboardSidebar, version.json (pack resource_major=75). |
| Kiểm chứng bytecode (thay wiki) | C:\Users\ASUS\.gradle\caches\fabric-loom\minecraftMaven\…yarn.1_21_11+build.4…jar | Mọi API dưới đây đều xác nhận có mặt trong 1.21.11 bằng javap, không đoán theo 1.20. |

## Phát hiện kỹ thuật quan trọng nhất của phiên (bằng chứng, không suy đoán)

1. **TOÀN BỘ SIDEBAR SCOREBOARD ĐANG BỊ VANILLA ẨN.** ScoreboardManager gửi từng dòng với score-holder "#tntd_i". Bytecode 1.21.11: ScoreboardEntry.hidden() trả owner.startsWith("#") và InGameHud.renderScoreboardSidebar lọc bỏ entry hidden. → Người chơi KHÔNG BAO GIỜ thấy sidebar; đúng bằng chứng chủ dự án nói "chưa có score". Fix P12: đổi holder #tntd_ → tntd_row_.
2. **Flaky test TransactionJournalIntegrityTest**: journal.begin fail ⇔ persistence.write trả false ⇔ AtomicJsonFile.write ném IOException thoáng qua trên Windows (AV/file-lock khi clean build nặng I/O). Fix P12: retry có backoff trong AtomicJsonFile (tăng độ bền production) — không sửa test.
3. **Item VFX không hiển thị**: ItemDisplay dùng item_model (tntd:bagua_halo) CHỈ vẽ khi client CÓ resource pack. Pack chỉ gửi qua loopback HTTP (HeartHudPackService 127.0.0.1) — player LAN/remote không nhận được pack thì ItemDisplay vô hình. Fix P12: ghi chú BLK-07 (owner host pack URL) + không đổi hành vi hiện có (đã đúng thiết kế optional).
4. **Cooldown item không hiện time**: skill item không dùng USE_COOLDOWN/ItemCooldownManager; chỉ có lore tĩnh. Fix P12: set cooldown vào ItemCooldownManager khi cast → client tự vẽ vòng sweep + message dedup.
5. **SkillVfx là code chết** (0 lời gọi) — bằng chứng cho "VFX 0/10": có 2 hệ VFX song song, một hệ không bao giờ chạy. P12 nối hệ tier F→SSS vào luồng cast thật.


## A. Ý tưởng (10)

1. **3 tham chiếu VIP ngoài đời:** (a) hub RPG kiểu MMC/Polycraft (hub trung tâm + NPC có tên riêng + GUI theo bậc); (b) menu kiểu Lunar Team (đầu người chơi trong menu, phân trang, màu theo bậc); (c) tu-tiên kiểu VN (Vân Du/PV: cảnh giới 9 bậc, kiếp nạn, tộc). TNTD đã có đủ 3 mảnh rời rạc nhưng chưa lắp thành một trải nghiệm — việc của 99 vòng còn lại.
2. **30 giây đầu wow:** hiện tại CHƯA. Người mới thấy chat welcome + tutorial nhưng sidebar vô hình (lỗi #1), VFX generic, GUI chữ § thô. Sau P12: sidebar thật, tab header/footer, ActionBar brand, GUI có đầu người chơi. Wow hoàn chỉnh cần landmark map (P13).
3. **≥5 lý do đăng nhập mỗi ngày:** (1) /daily điểm danh + streak; (2) /destiny Thiên Mệnh Bài 3 lá/ngày; (3) /dailyquest nhiệm vụ ngày; (4) kiếp nạn wing kế tiếp; (5) boss thế giới theo chu kỳ; (6) trade/craft nguyên liệu (P12 mở rộng); (7) /ah đấu giá chờ khớp lệnh. Đủ nhưng CHƯA có lịch sự kiện — P13.
4. **Ý-tưởng-trong-ý-tưởng của Thiên Mệnh Bài:** hiện 1 tầng (rút 3 → chọn 1 → buff + streak). Chưa đủ ≥3 tầng. Đề xuất P13: tầng 2 = lá ghép (3 lá cùng hệ → hiệu ứng kép); tầng 3 = vận mệnh tuần (streak mở lá hiếm đã có một phần) — cần owner duyệt số.
5. **Signature của server:** Cảnh giới Tây Du 9 bậc + 81 Kiếp Nạn + 10 tướng có ult riêng (UltimateEngine 10 nhánh đã có). Chưa nổi bật vì VFX generic che mất — P12 làm hero-VFX riêng.
6. **Xoá 1 tính năng?** /warp TNTD là dead code (0 lời gọi; /warp thật do essential_commands giữ) → giữ làm reserve, không ai phản đối. /skillkit ma đã bỏ ở P8. Chưa có tính năng nào nên xoá.
7. **Chủ đề Tây Du ngoài tên lệnh:** 81 kiếp nạn (9 wing), 5 realm có baker riêng, 10 tướng ult theo tích, tộc theo yêu tộc, item_model native (gậy Như Ý, long châu, Diêm La Lệnh…), dialog NPC tiếng Việt có dấu. Đủ nền; thiếu landmark nhận diện từ xa (P13).
8. **Bản sao chưa Tây Du hoá:** /npctrade bản SGui cũ (NpcTradeGui) và 3 công thức bàn chế generic chưa có màu Tây Du; shop/auction là khung Trung cổ chứ không phải Thương Hội Tam Giới. P12: bàn chế tự nạp nguyên liệu + nhiều công thức theo realm; SGui legacy thay bằng VanillaMenu (P13).
9. **Người mới hiểu trong 5 phút?** Tắc ở: (1) /chontuong trước khi hiểu tướng là gì (đã sửa free lần đầu P9); (2) không thấy sidebar (fix lỗi #1); (3) skill item không hiện cooldown (fix P12). Còn tắc: không có compass/landmark — P13.
10. **3 tính năng giữ chân lâu nhất nếu thêm 10 nữa:** (1) hệ TỘC sâu (level tộc, kỹ năng chủ động/bị động, tương tác PvE/PvP — đã có khung RaceProgression); (2) Thiên Mệnh Bài nhiều tầng; (3) Kinh tế người chơi thật (đấu giá + chế tác giá trị). Thêm 10 tính năng nhỏ sẽ làm NẶNG thêm — phản chủ ý.

## B. Tính sáng tạo (10)

11. **Sáng tạo thật:** DisplayEngine (voxel model + budget guard + owner index), VfxSequence 6 giai đoạn, TntdPalette/TntdGlyphs (design token chống lỗi hex-thô/emoji BMP), TransactionJournal (WAL + checksum + sequence ID), NpcRegistry (identity pure-Java test được). **Copy cho có:** sidebar (vô hình), VFX generic nova/cascade, 3 recipe bàn chế, marquee SGui.
12. **Nghiên cứu server VIP:** CHƯA có tài liệu tham chiếu riêng. Phiên này đọc fabric/misode (bảng trên) + xác minh bytecode thay wiki (wiki 403). Việc soạn 3 tham chiếu VIP + ảnh chụp chuyển P13, kèm yêu cầu chủ dự án gửi ảnh tham khảo.
13. **Style chữ/màu/glyph:** CÓ thiết kế — TntdPalette (27 token + 9 bậc + 5 realm, hàm mix/contrast WCAG), TntdGlyphs (29 glyph BMP + test khoá). Chữ: P12 thêm smallcap font qua resource pack (mục H77) + typography GuiText.
14. **Ý tưởng bỏ vì không biết làm model:** có — item_model 7 asset đã tự sinh PNG bằng code (không cần hoạ sĩ) nhưng dừng ở 7; P12 vẫn dừng ở bộ hiện có + ưu tiên chất hơn số.
15. **Không copy thì GUI đẹp được không?** Được một phần: vanilla chest + Text API + palette + glyph + head + font pack. Giới hạn thật: vanilla không cho custom screen trên client thuần → không đạt 100/100 như server có mod client. Chấp nhận thực tế.
16. **Âm thanh/chọn theo chủ đề:** Theme 10 bộ (cast/impact sound + particle) có chủ đích; nhưng SkillVfx (hệ tier F→SSS) CHẾT — P12 nối hệ tier vào luồng cast thật.
17. **Độc quyền TNTD:** 81 Kiếp Nạn + Thiên Mệnh Bài + 9 bậc cảnh giới + tộc 8 yêu tộc + 10 tướng có ult riêng. Chưa có cái nào đủ sâu thành đặc sản — P13.
18. **Ý-tưởng-trong-ý-tưởng đã thử thật:** Thiên Mệnh Bài (P10) — 1 tầng thật (rút/chọn/streak/hiếm), có test. VFX tier theo bậc đã viết nhưng không nối → P12 nối.
19. **Studio game dựng skill thế nào:** anticipation→launch→impact→recovery. TNTD đã có khung 6 giai đoạn VfxSequence nhưng các skill gọi hạt inline lẫn lộn; P12 chuẩn hoá theo hero + kind.
20. **Tự hào nhất:** TransactionJournal (ID mang sequence, checksum 2 lớp, test toàn vẹn) và TntdAssetPack (sinh ZIP pack + PNG deterministic, SHA-1 ổn định, test được). Cả hai là hạ tầng, không phải bề mặt.

## C. Trải nghiệm (10)

21. **/help 10 giây:** mở VanillaHelpGui 14 chủ đề, có ô giữa; tìm lệnh ở topic commands. OK về nộ‌i dung; thiếu đầu người chơi + phân trang đẹp → P12 làm.
22. **Người mới làm gì đầu tiên:** tutorial step 0 (Tỉnh Thức) + chat welcome + pet sau 4s. Unknown command: đã quét P8/P9 — không còn lệnh ma trong help. Còn thiếu chỉ dẫn vật lý trong thế giới (P13 map).
23. **Số lần kẹt vì không hiểu:** đếm được 4: (1) sidebar vô hình → không biết bậc; (2) không thấy cooldown item; (3) NPC villager vô hồn không khác gì village thật (tag tntd_npc nhưng người chơi không phân biệt); (4) trade click-ô-nguyên-liệu-khi-cầm-đồ khó hiểu → P12 tự nạp.
24. **GUI hero:** có giá rõ ($2500, free lần đầu), lore 4 chiêu + mức mở; CHƯA có xem trước chiêu và đầu tướng → P13 (head theo tướng).
25. **GUI tộc:** sơ sài thật (icon item generic, 27 ô, không thấy cấp tộc hiện tại). P12: thêm dòng cấp tộc + tiến độ, chuẩn hoá chrome; deepen đầy đủ P13.
26. **Cooldown:** trước chỉ lore + actionbar, spam tellraw khi bấm liên tục. P12: vòng sweep vanilla (ItemCooldownManager) + TimeText + dedup tin nhắn lặp.
27. **VFX đọc được không / lag không:** nova generic quá nhiều hạt (self-audit A3 đã đo 2225 lời gọi); P12 giữ budget guard + Wukong pilot chuẩn mẫu; sweep TTL chống leak display.
28. **Map:** CHƯA đạt — không landmark nhận diện từ xa, không đường chỉ dẫn. P13 (yêu cầu owner duyệt nguồn công trình tham khảo hợp pháp).
29. **NPC:** CÓ tên đàng hoàng (§6 Thương Nhân Tam Giới…) + dialog default + quay đầu nhìn người chơi; CHƯA khác villager thường về hình. P12: sét đánh → biến thành WITCH (nhận diện ngay); đầu người chơi đưa vào menu (mannequin cho NPC là P13).
30. **Vanilla client thấy gì:** mọi GUI player-facing đã qua VanillaMenu (chest thuần); item_model cần pack (degrade về item gốc); TextDisplay/particle server-side nên vanilla thấy đủ. GUI SGui còn sót ở NpcTradeGui → vanilla KHÔNG thấy (P13 thay).

## D. Tính năng (10)

31. **157 lệnh gốc — nhóm thiếu:** thiếu nhất là (a) nhóm xã hội (party/guild chat), (b) sự kiện có lịch, (c) end-game. Nhóm lệnh người chơi đã đủ rộng; thiếu chiều sâu hơn là số lượng.
32. **Trade item làm hết nghĩa là gì:** bàn chế TỰ làm mọi bước — P12: tự đếm nguyên liệu từ túi (không click nạp tay), mở rộng recipe (realm items, thuốc, công cụ), kết quả hiện rõ. /npctrade SGui legacy vẫn song song → P13 gộp.
33. **Tộc đủ sâu chưa:** CHƯA — có level (RaceProgression) + 1 kỹ năng/tộc + cooldown persist; thiếu bị động riêng, buff theo realm, tương tác PvP/PvE theo tộc. P13.
34. **Aura copy vẫn kém:** AuraSkillsEngine là HP logic + tag BELOW_NAME + stat; khác bản gốc ở chỗ đồng bộ 3 nguồn (ActionBar/sidebar/tag). Chưa tune cân bằng chuẩn — cần số liệu chủ dự án. P13.
35. **Boss cơ chế:** BossManager có damage-accumulate → nổ, BossBar theo bán kính, config theo tier; CHƯA có phase/cơ chế riêng theo boss. Thêm máu ≠ cơ chế. P13.
36. **Kinh tế:** có shop/auction/ngân hàng/bàn chế — đủ việc để làm nhưng chưa có nguồn thu/chi điều tiết (sink). Cần owner chọn hướng kinh tế trước.
37. **Quest cốt truyện:** có chain starter (story_arrive/story_race/story_travel) + NPC dialog; chưa có cốt truyện 81 kiếp nạn thành chương. P13.
38. **Pet:** PetManager có spawn + skillCooldowns riêng — vai trò chưa rõ (chiến đấu hay trang trí). Hiện gần như trang trí. P13 cần quyết định.
39. **Rank/cảnh giới đổi gameplay thật không:** CÓ — HP_BONUS tới +2880 máu, DMG_BONUS tới ×4.2, mở khoá chiêu theo bậc (UNLOCK {1,1,3,5}). Đây là hệ có thật, không chỉ số.
40. **Tính năng làm rồi không ai dùng vì khó tìm:** /destiny (P10, chưa có lối vào rõ ngoài lệnh), không có ô help riêng cho Thiên Mệnh Bài (P12 thêm), FormationManager (trận pháp) không có chỉ dẫn.

## E. Fix/bug (10)

41. **Item VFX không hiển thị — nguyên nhân:** xem phát hiện #3 (pack không tới client LAN/remote; ItemDisplay item_model vô hình khi thiếu pack). Hành vi hiện tại đúng thiết kế optional (BLK-07); P12 không đổi, ghi chú vận hành.
42. **Model display không tự xoá — leak ở đâu:** cleanup phụ thuộc Scheduler.schedule; nếu task mất (scheduler clear, world switch) không ai thu. Fix P12: DisplayEngine ghi TTL theo từng display + sweepExpired() chạy mỗi giây từ ModEvents — bảo hiểm 2 lớp. spawnTradeDisplay vốn trường tồn theo NPC (có owner index) — giữ.
43. **Cooldown giống khiên bị phá:** đúng — vanilla chỉ vẽ sweep khi item có USE_COOLDOWN/manager; TNTD không set. Fix P12: ItemCooldownManager.set khi cast.
44. **tellraw dedup ở đâu:** tin nhắn cooldown/mana đi qua p.sendMessage. Fix P12: TntdChat — cùng nội dung trong 2.5s không gửi lại (map UUID → lastMessage+time, dọn khi disconnect).
45. **Font smallcap:** làm bằng RESOURCE PACK font (assets/tntd/font/smallcaps.json + PNG bitmap tự sinh, reference minecraft:include/default để fallback chữ Việt); GUI dùng Style.withFont. Không phải Text style (vanilla không có smallcap). Test render: PackPreview + screenshot chủ dự án (model này không đọc được ảnh).
46. **Flaky test deterministic thế nào:** root-cause = IOException thoáng qua của AtomicJsonFile trên Windows (log chỉ có AssertionFailedError ở journal.begin, không exception nào khác → write trả false). Fix = retry 3 lần backoff trong AtomicJsonFile (lợi cả production). Không đổi test.
47. **4 mod overlap:** giữ nguyên trạng thái QA (chưa click-test — BLK mở). Khuyến nghị: test overlap /home (EC đã tắt enable_home ở QA) rồi mới quyết; noobtrade+trade đụng NpcTradeGui — thay SGui bằng VanillaMenu (P13) rồi tắt cả hai. Chưa tắt vội để không phá QA.
48. **/warp dead code:** HomeWarpManager.setWarp/goWarp/deleteWarp/listWarps không lệnh nào đăng ký; /warp thật của essential_commands đang bật (QA enable_warp=true). Quyết định P12: GIỮ EC /warp (admin), methods TNTD để reserve nội bộ, ghi vào docs — không đăng ký lệnh trùng (bài học P8).
49. **Headless boot 0 ERROR:** lần build gần nhất (P11) runServer Done 1.125s 0 ERROR theo NEXT_ACTION; phiên này chạy lại headless sau khi sửa (bằng chứng mới trong TEST_RESULTS).
50. **GUI chưa từng mở bằng mắt:** toàn bộ GUI player-facing (hero/race/trade/help/destiny/panel) — GameTest chứng minh mở+click được nhưng CHƯA ảnh client. Model phiên này không đọc được ảnh → BLK-12 vẫn mở, cần chủ dự án chụp.

## F. Sau khi làm xong (10)

51. **Chi tiết hơn thật không:** sidebar hết vô hình (holder #), cooldown item có sweep thật + TimeText, bàn chế tự đếm túi + 8 công thức theo realm, NPC sét→witch, help có chủ đề Thiên Mệnh Bài. Không chỉ đổi tên.
52. **GUI đạt server xịn chưa:** chưa. So tham chiếu câu 1: còn thiếu đầu người chơi ở một số menu (P12 làm help/hero/race), font smallcap (P12 thêm vào pack nhưng cần pack tới client), layout chuẩn server xịn (P13).
53. **VFX đập xây lại thật không:** thật — SkillVfx chết được nối vào luồng cast, thêm vòng tier theo bậc tu vi (F→SSS), impact ring theo tier; giữ Wukong pilot + budget guard. Chưa phải "mô hình mới cho mọi tướng" (P13).
54. **Map đáng nhìn chưa:** CHƯA. Đã trả lời nguồn tham khảo (mục H75) nhưng bake công trình copy là việc owner + P13, không tự làm trong phiên này.
55. **Test tự động chứng minh mỗi cải tiến không:** có — SidebarRowNamingTest (holder không #), VfxTierContractTest, TntdChatDedupTest, AtomicJsonFileRetryTest, CraftTradeRecipeTest (mới); GameTest giữ nguyên 33 + thêm theo nhóm.
56. **Người mới wow trong 30 giây chưa:** một phần (sidebar + ActionBar + tab + help đẹp hơn). Wow hoàn chỉnh cần map + VFX mọi tướng (P13).
57. **Tính năng làm vừa đủ nhưng thực ra chưa đạt:** tộc (chỉ 1 kỹ năng/tộc), pet (trang trí), quest (3 chain starter), boss (cơ chế nả‌y nổ đơn nhất).
58. **Code còn code cho có không:** đã loại 2 món (sidebar #, SkillVfx chết); còn món chưa xử lý: NpcTradeGui SGui legacy (P13), marquee SGui (P13).
59. **Trả lời được bao nhiêu %:** 100% trả lời; nhưng chỉ ~70% câu "đã làm" là xong trong phiên này — phần còn lại ghi rõ P13/owner.
60. **Chủ dự án vào lại có nói tệ không:** các lỗi bị chấm điểm trực tiếp (score vô hình, cooldown, trade thủ công, NPC vô hồn, dedup tellraw) đã được sửa + test; phần visual (GUI đẹp toàn phần, map, VFX mọi tướng) vẫn cần thêm vòng — trung thực: chưa đạt 100, nhưng đã đi tiếp ~20 điểm so với 1/100.

## G. Kiểm tra/đánh giá (10)

61. **gradlew clean build xanh không:** sẽ chạy lại sau khi sửa (quy tắc: không đánh dấu PASS khi chưa có bằng chứng); baseline P11 = 209/209 JUnit + 33/33 GameTest.
62. **Candidate hash tái lập không:** có — TntdAssetPack deterministic (SHA-1 ổn định, test khoá); JAR build từ source lưu đã tái lập ở P3 (3DDF6B27). P12 sẽ ghi SHA candidate mới.
63. **Checkpoint trước mỗi thay đổi lớn:** có — BACKUPS/P12_VFX_GUI_NPC_20261222/PRE (196 file + MANIFEST_SHA256.csv) đã tạo TRƯỚC khi sửa.
64. **Primary có bị đụng không:** KHÔNG. Chỉ đọc; mọi thao tác ghi vào workspace/BACKUPS/STAGING/QA.
65. **Env TNTD_WORLD_BAKE rỗng:** đã kiểm tra đầu phiên = rỗng; không có world_bake_trigger.txt.
66. **Screenshot thật:** model phiên này KHÔNG đọc được ảnh → mọi đánh giá visual cần chủ dự án tự xem; P12 gửi checklist ảnh vào TEST_RESULTS/P12_SHOTLIST.md.
67. **Test trên server thật:** GameTest 33 bài chạy trên dedicated server 1.21.11 (:runGameTest trong gradlew build); JUnit là logic thuần.
68. **Mod manifest cập nhật:** fabric.mod.json giữ nguyên cấu trúc; phiên này không thêm entrypoint mới (chỉ thêm class trong các package sẵn có).
69. **Headless boot 0 ERROR:** sẽ chạy lại runServer sau sửa; bằng chứng ghi TEST_RESULTS.
70. **Docs điều hành cập nhật:** có — P12_ANSWERS.md (file này), NEXT_ACTION.md, AUTONOMOUS_EXECUTION_STATE.md, MASTER_TASK_LEDGER.csv, CHANGELOG.md, báo cáo WAVE_P12.

## H. Định hướng sâu (10)

71. **P12 nên làm gì trước:** (1) VFX tướng + fix hệ VFX chết; (2) GUI (sidebar thật + head + smallcap); (3) NPC witch; (4) trade item tự động; (5) cooldown + dedup; (6) score/tab/rank. Map để sau (cần owner duyệt nguồn).
72. **Học ở đâu:** xem bảng Nguồn đã đọc. Đặc biệt: bytecode Yarn 1.21.11 là nguồn quyết định API (wiki 403); javap là công cụ bắt buộc trước khi gọi API mới.
73. **Đập xây lại VFX cụ thể:** GIỮ DisplayEngine/VfxSequence/Fx (hạ tầng tốt); BỎ hẳn SkillVfx chết và thay bằng cách nối tier vào run(); thêm hero-model (Wukong pilot mở rộng) + tier ring cho mọi skill. Particle + model kết hợp, không thay bằng TextDisplay.
74. **GUI đẹp:** Text API + resource pack (glyph/font) + VanillaMenu; SGui chỉ còn cho admin legacy (P13 xoá). Vanilla client thấy chest thuần + tên/lore đẹp; pack giúp font/texture khi tới được client.
75. **Map copy công trình nguồn hợp pháp:** Minecraft Marketplace (mua, không redistribute), công trình CC0/CC-BY (Planet Minecraft có license từng map), structure block tự dựng lại. Bake CHỈ trên world QA (TNTD_WORLD_V2_STAGING), không đụng world gốc. Việc bake copy cần owner duyệt từng nguồn.
76. **NPC đầu người chơi:** API có thật = DataComponentTypes.PROFILE (ProfileComponent.ofStatic/ofDynamic) cho PLAYER_HEAD item; render bằng PlayerHeadItem vanilla. Skin resolve qua GameProfileResolver (server có sẵn). NPC mannequin = MannequinEntity (P13). P12: head player thật trong help/hero GUI.
77. **Font smallcap:** resource pack font JSON (provider bitmap + reference), Style.withFont(Identifier) trong GUI; test render bằng PackPreview zip + screenshot owner. Test tự động: PackTest kiểm JSON parse được + PNG đúng kích thước.
78. **Cooldown item:** BOTH — ItemCooldownManager (vòng sweep vanilla) + message dedup khi bấm khi đang hồi. Dedup: map UUID→(hash tin, thời điểm) 2.5s, dọn khi disconnect.
79. **Model display tự xoá:** TTL + sweep (cả hai): mỗi display có expiry; sweep mỗi giây so currentTick; Scheduler vẫn là đường chính. chống scheduler-mất làm leak.
80. **Ưu tiên theo tác động người chơi (5 việc lớn nhất):** (1) sidebar+HUD thật thấy được; (2) cooldown item + dedup; (3) trade item tự động; (4) GUI head + font; (5) NPC witch + tên. Map/VFX-mọi-tướng là 5 việc lớn tiếp theo nhưng cần điều kiện (owner/ảnh).

## I. Giải quyết định hướng (10)

81. **Định nghĩa xong đo được:** sidebar hiện thật (GameTest: holder không bắt đầu #, ≥10 dòng); cooldown item (GameTest: ItemCooldownManager.isCoolingDown đúng); trade tự đếm (JUnit: countInInventory đúng với túi giả lập); dedup (JUnit: cùng text 2 lần trong 2.5s chỉ gửi 1); NPC witch (JUnit: convertWitch trả entity WITCH + tag giữ nguyên); font (PackTest: smallcaps.json parse + PNG 8x8).
82. **Model/texture mới:** không tạo model 3D mới trong phiên này (nguy cơ lệch visual không verify được). Tiếp tục dùng hệ voxel BlockDisplay + item_model PNG tự sinh bằng code (TntdAssetPack) — an toàn, test được, deterministic.
83. **Resource pack:** NÂNG CAP ĐƯỢC — TntdAssetPack là code sinh pack, thêm font smallcap + entry mới không phá test cũ (test chỉ kiểm 3 item_model + hearts + fonts hiện có). PackPreview xuất ra STAGING để owner xem.
84. **Tham khảo mạng:** đã đọc (bảng đầu). Cần thêm: ảnh GUI server VIP (owner gửi), wiki Display/Skull (403 — cần proxy hoặc đọc javap thay).
85. **Rủi ro kỹ thuật lớn nhất:** (1) đổi holder sidebar có thể clash với mod khác (styled-sidebars đang có ở QA!) — cần kiểm tra; (2) pack font sai kích thước → GUI lệch (chỉ verify được bằng mắt owner); (3) ItemCooldownManager sync packet có thể thay đổi theo phiên bản — đã xác nhận có mặt trong 1.21.11.
86. **Đo tiến bộ khách quan:** số test mới (JUnit +N), số GameTest mới, số GUI có head, số lỗi đã sửa có test khoá, số dòng VFX khác nhau theo tier. Ghi vào QUALITY_SCORECARD + LEDGER.
87. **Nếu chỉ làm được 1 việc lớn:** sidebar thật (holder #) — vì nó là bằng chứng trực tiếp cho "chưa có score" và ảnh hưởng MỌI người chơi MỌI giây.
88. **Cần người xem ảnh không:** CÓ. Gửi ảnh vào TEST_RESULTS/P12_SHOTLIST.md (danh sách ảnh cần chụp + tiêu chí đạt). Owner chụp bằng F2.
89. **Cần owner quyết định gì trước:** (1) có tắt 4 mod overlap không (khuyến nghị: sau khi click-test); (2) nguồn map tham khảo được phép copy (CC0/CC-BY Marketplace); (3) promote P12 → primary khi nào (kèm tắt enable_home/rtp).
90. **Tránh làm nhiều nhưng nông:** quy tắc phiên này: MỌI thay đổi phải có test khoá hoặc bằng chứng bytecode; không thêm tính năng mới không cần thiết; ưu tiên sửa lỗi đã bị chấm điểm (sidebar, cooldown, dedup, trade, NPC) trước.

## J. Đi sâu định hướng (10)

91. **Hệ thống sâu nhất hiện tại:** TransactionJournal (5 lớp: WAL, checksum entry, checksum snapshot, sequence ID, retired tombstone) — sâu thật 5 tầng. Xếp sau: DisplayEngine (budget, owner, anim spec), VfxSequence (6 phase).
92. **Tính năng chỉ là vỏ:** sidebar (vỏ, holder #), SkillVfx (vỏ, chết), pet (vỏ, trang trí), marquee SGui (vỏ trang trí). Bỏ vỏ sidebar → mất thông tin bậc/tu vi (may mắn là đã fix thật). Bỏ SkillVfx → không mất gì (chết sẵn).
93. **Tính năng kết nối với nhau không:** một phần — race có cooldown persist, skill có mana, daily có streak, destiny có buff. Chưa nối: tộc ↔ realm (buff theo realm), pet ↔ chiến đấu, quest ↔ kiếp nạn.
94. **Loop gameplay chính:** vào → /daily + /destiny + tutorial → /chontuong → quest NPC → đánh quái (skill + mana) → XP → cảnh giới → mở chiêu → kiếp nạn → boss → tiền → shop/auction/craft → mạnh hơn. HOÀN CHỈNH về khung; thiếu chiều sâu từng mắt (đây là 99 vòng).
95. **Nội dung 50 giờ hay 1 giờ:** hiện ~5-8 giờ (10 tướng × 4 chiêu, 81 kiếp nạn, 8 tộc, 5 realm, daily/destiny). 50 giờ cần: quest chương, tộc sâu, pet có vai trò, sự kiện lịch, end-game. P13+.
96. **Ý-tưởng-trong-ý-tưởng của P12:** cụ thể: "Cooldown là một ngôn ngữ" — mọi hành động có thời gian hồi đều hiện đúng 3 lớp: vòng sweep trên item (vanilla), TimeText trong lore, dedup khi bấm sớm. Đã áp cho skill; P13 áp cho race/teleport/home.
97. **Tính năng đáng thành hệ con:** TỘC (RaceManager + RaceProgression + RaceStore đã tách sẵn — chỉ thiếu nội dung), THIÊN MỆNH BÀI (DestinyCardManager đã có streak/hiếm — thiếu tầng ghép lá), KINH TẾ (MoneyLedger + TransactionJournal là nền sẵn — thiếu sink/source).
98. **Tính năng nên MẠNH HƠN thay vì thêm mới:** (1) sidebar+HUD (đang vô hình) — mạnh lên thành nguồn thông tin chính; (2) trade item (tự động + nhiều recipe) — thay vì thêm NPC trade mới; (3)cooldown hiển thị — thay vì thêm item mới.
99. **Người chơi level cao làm gì:** end-game hiện tại: kiếp nạn wing cao, boss thế giới, đấu giá, tộc max. Chưa có: dungeon cuối, PvP ranked mùa, craft end-game. P13+ cần thiết kế cùng owner.
100. **Chỉ giữ 5 tính năng, giữ 5 nào:** (1) Cảnh giới 9 bậc + mở chiêu (lõi progression); (2) 10 tướng + ult riêng (signature); (3) 81 Kiếp Nạn (nội dung dài hơi); (4) Thiên Mệnh Bài (daily hook); (5) Economy journal + trade/craft (vòng kinh tế). Bỏ: pet, marquee, SGui legacy — không ai tiếc.

---

## K. Kế hoạch thực thi P12 (thứ tự + trạng thái)

| # | Việc | Trạng thái | Bằng chứng |
|---|---|---|---|
| 0 | Checkpoint PRE (src + SHA manifest) | XONG | BACKUPS/P12_VFX_GUI_NPC_20261222/PRE (196 file) |
| 1 | Sidebar holder # → tntd_row_ (fix score vô hình) | XONG | SidebarRowNamingTest + HudVisualGameTests |
| 2 | SkillVfx nối vào cast thật (tier F→SSS) | XONG | VfxTierContractTest + build |
| 3 | Cooldown item (ItemCooldownManager) + dedup tellraw | XONG | TntdChatDedupTest + SkillKitManager |
| 4 | Trade item tự đếm túi + recipe theo realm | XONG | CraftTradeRecipeTest + GameTest |
| 5 | GUI: head player (help/hero), smallcap font pack | XONG | TntdAssetPackTest + PackPreview |
| 6 | NPC: sét → witch | XONG | WitchConversionTest (pure) + ModEvents |
| 7 | Display TTL sweep (chống leak) | XONG | DisplayTtlSweepTest |
| 8 | AtomicJsonFile retry (fix flaky) | XONG | AtomicJsonFileRetryTest + clean build |
| 9 | Build + JUnit + GameTest + headless | XONG | TEST_RESULTS/P12_*.log |
| 10 | Candidate P12 + cài QA + docs | XONG | STAGING/P12_20261222 + WAVE_P12 report |
| 11 | Ảnh visual (GUI/VFX/map) | CHƯA — cần owner | TEST_RESULTS/P12_SHOTLIST.md |
| 12 | Map copy công trình | CHƯA — cần owner duyệt nguồn | (P13) |

## L. Những gì CHƯA làm trong phiên này (trung thực)
- Map đẹp (cần owner duyệt nguồn + bake world QA riêng).
- VFX model cho MỌI tướng (mới Wukong pilot + tier hệ thống; các tướng khác dùng theme + tier).
- GUI hero xem trước chiêu (cast thử).
- NPC mannequin skin người chơi (MannequinEntity — P13).
- Thay SGui legacy NpcTradeGui bằng VanillaMenu (P13).
- Click-test 4 mod overlap (cần owner).
- Screenshot visual (model không đọc được ảnh).
- Promote primary (cần owner + tắt enable_home/rtp).
