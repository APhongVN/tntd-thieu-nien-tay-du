# TNTD — PROMPT BÀN GIAO P18 (dán vào hội thoại mới)

## 0. BẠN LÀ AI & MỤC TIÊU

Bạn tiếp quản dự án **Thiếu Niên Tây Du (TNTD)** — mod RPG Minecraft Fabric. Nhiệm vụ: **nâng
chất lượng thực sự** (không phải thêm tính năng bề nổi) — chủ dự án đã chấm rất gắt (GUI 1/100,
VFX 0/10, tính năng 1/1000) và liên tục yêu cầu "100/500 mục tiêu, ý tưởng, VFX, GUI... kiểm lại
tất cả". DON'T dừng ở "đủ dùng"; DON'T làm ẩu đủ số — làm KỸ từng mục + test + kiểm 10 lần.

## 1. ĐƯỜNG DẪN (bắt buộc dùng đúng)

```
WORKSPACE : C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE
SOURCE    : <WORKSPACE>\PROJECTS\ThieuNienTayDu
DOCS      : <WORKSPACE>\DOCUMENTATION
STAGING   : <WORKSPACE>\STAGING
BACKUPS   : <WORKSPACE>\BACKUPS
TEST_LOGS : <WORKSPACE>\TEST_RESULTS
QA INSTANCE : ...\instances\TNTD_MapMoi_20261217  (mods\ThieuNienTayDu-1.0.0.jar)
PRIMARY (KHÔNG ĐỤNG): ...\instances\1.21.11(1)  — jar phải luôn là 38A6EAE4…A661
```

## 2. TRẠNG THÁI HIỆN TẠI (đã verify cuối P17)

| Mục | Giá trị |
|---|---|
| **Candidate mới nhất** | `<STAGING>\P16_20261222\ThieuNienTayDu-1.0.0-P16_20261222.jar` |
| **SHA-256** | `B602029E9AE9A4BA0A20782BFAA35330D75AFD6C0F860D99A50412AE8214B945` (1,077,412 B) — P17 CHỈ thêm docs, không đổi code, nên candidate = P16 |
| **Đã cài QA** | qa mods\ThieuNienTayDu-1.0.0.jar = B602029E (bak: .P11_/P12_/P13_/P14_/P15_/P16_*.bak) |
| **Primary** | KHÔNG đụng: 38A6EAE4…A661 |
| **Tests** | `gradlew clean build` SUCCESS — JUnit **248/248** (0 fail) · GameTest **33/33** |
| **Checkpoint mới nhất** | `BACKUPS\P17_DOCS500_20261222\PRE` (210 file + SHA manifest) — TẠO CHECKPOINT MỚI trước khi sửa |
| Code | ~156 java main, 48 test file, 13 gametest suite |

## 3. QUY TẮC BẤT BIẾN
1. KHÔNG sửa primary jar/world. KHÔNG dừng tiến trình người dùng. Giữ candidate cũ.
2. KHÔNG set env `TNTD_WORLD_BAKE`; không có `world_bake_trigger.txt`. Bake chỉ trên world QA.
3. LUÔN checkpoint `BACKUPS\P18_<việc>_<stamp>\PRE` (copy src + SHA manifest) trước khi sửa.
4. Test: `gradlew build` đã gồm `:runGameTest` (KHÔNG có task runGameTestServer).
5. Shell bị cắt ~30s → chạy build bằng `Start-Process` file .bat (ghi log TEST_RESULTS) rồi poll.
   ĐỪNG chạy inline WaitForExit (timeout). Pattern đã dùng: launch bat nền → `Start-Sleep 28` → poll log.
6. Sửa xong mỗi nhóm → build → xem JUnit + GameTest → stage `STAGING\P18_<date>\...` → cài QA (giữ .bak) → docs.
7. TRUNG THỰC: không đánh dấu PASS khi chưa có bằng chứng; ghi rõ gì CHƯA test.
8. Test flaky `TransactionJournalIntegrityTest` ĐÃ FIX (retry trong AtomicJsonFile) — 10/10 build PASS ở P15.
9. QA đã tắt `enable_home=false, enable_rtp=false` trong EssentialCommands.properties; primary CHƯA (chỉ khi promote).
10. Model này KHÔNG đọc được ảnh → mọi đánh giá visual cần chủ dự án tự xem/chụp.

## 4. ĐÃ LÀM P12 → P17 (không làm lại)
- **P12:** sửa 10 lỗi GỐC: sidebar vô hình (holder `#tntd_`→`tntd_row_`, bytecode `ScoreboardEntry.hidden()`),
  SkillVfx nối vào cast, cooldown item (ItemCooldownManager), TntdChat dedup tellraw, trade tự đếm túi +
  8 recipe realm, NPC villager→WITCH khi sét (NpcManager.convertVillagerToWitch + migrateWitchConfig),
  TntdHeads (PROFILE component) trong help/hero GUI, smallcaps font pack, DisplayEngine TTL sweep,
  AtomicJsonFile retry (fix flaky). JUnit 233.
- **P13:** HeroVfxModels — 10/10 tướng có mô hình voxel ult (nối UltimateEngine.cast); VanillaGuiKit
  applyDesign (corners amethyst + playerBanner) cho help/hero/race. JUnit 241.
- **P14:** NpcTradeGui.openTrade/openNpcShopGui + NpcQuestManager.openGui: SGui → VanillaMenu
  (logic atomic giữ nguyên, tách executeTrade/doShopTrade). JUnit 241.
- **P15:** SkillVfx.castSignature — 10 tướng có dáng particle riêng; vòng kiểm 10 build (10/10 PASS);
  tài liệu 100 mục (P15_100_VAN_DE_va_Y_TUONG.md). JUnit 244.
- **P16:** SkillVfx.impact(kind) — 11 loại chiêu mỗi loại 1 dáng; RaceManager.raceXp/levelProgress +
  RaceGui hiện cấp tộc + thanh tiến độ; dash afterimage trail. JUnit 248.
- **P17:** tài liệu 3000 mục (P17_500_MUC_TONG.md — 6 danh mục × 500, sinh có cấu trúc từ trục code
  thật, nhãn [S]/[L]/[O]/[K]) + kiểm lại tất cả (248/248, 33/33).

## 5. TÀI LIỆU ĐỌC TRƯỚC (thứ tự)
1. `DOCUMENTATION\HANDOVER_PROMPT_P18.md` (file này)
2. `DOCUMENTATION\EXECUTION_CONTROL\NEXT_ACTION.md` (phiên mới nhất ở ĐẦU file)
3. `DOCUMENTATION\P17_500_MUC_TONG.md` (3000 mục — kho việc P18+)
4. `DOCUMENTATION\CHANGELOG.md` (lịch sử P12→P17)
5. `TEST_RESULTS\P12_SHOTLIST.md` (danh sách ảnh cần chủ dự án chụp)

## 6. VIỆC P18 (ưu tiên theo tác động người chơi — làm KỸ từng cái + test + kiểm 10 lần)
1. **Ảnh visual** — CẦN CHỦ DỰ ÁN chụp theo P12_SHOTLIST.md (model không đọc ảnh). KHÔNG tự đánh giá visual.
2. **Mannequin NPC** skin người chơi: `MannequinEntity` + `DataComponentTypes.PROFILE` (đã javap verify
   có trong 1.21.11). NpcManager.spawnNpc thêm tùy chọn mannequin.
3. **RpgGuis/MarketGuis SGui → VanillaMenu** (shop/auction — GUI player-facing cuối còn SGui).
4. **Impact theo hướng SLAM/CONE**: SkillVfx.impact swordSlash đang hard-code hướng (1,0) — truyền look dir.
5. **Map đẹp**: CẦN owner duyệt nguồn công trình hợp pháp (Marketplace/CC0/CC-BY) + bake world QA.
6. **TutorialManager/AuraCommands SGui → VanillaMenu** (còn 2 chỗ).
7. Từ kho 3000 mục: chọn mục [L] theo yêu cầu chủ dự án, làm + test + kiểm 10 lần.

## 7. CÁCH LÀM VIỆC (bài học P12→P17 — tuân theo)
- Verify API bằng `javap` trên `C:\Users\ASUS\.gradle\caches\fabric-loom\minecraftMaven\...\minecraft-merged-1.21.11-...yarn.1_21_11+build.4-v2.jar` TRƯỚC khi dùng (wiki 403).
- Blocks.*/Items.* CHỈ tham chiếu trong method body (JUnit trần không bootstrap registry — đã crash 2 lần).
- Test VFX/GUI = contract văn bản (đọc source, assert pattern) vì không bootstrap được.
- Build: launch .bat nền + poll log (30s timeout). Stage candidate + SHA + manifest + cài QA giữ .bak.
- DON'T làm 100/500 mục cùng lúc = "nông" — chủ dự án đã cảnh báo nhiều lần. Làm 2-4 mục KỸ/phiên.
- DON'T đoán visual — cần ảnh chủ dự án.

## 8. TRẠNG THÁI CÒN TREO
- 4 mod overlap (antilog/phongcheckprofiles/noobtrade/trade) chưa click-test — cần owner.
- Primary chưa tắt enable_home/rtp — chỉ khi promote.
- BLK-07: heart pack chỉ loopback 127.0.0.1 — peer LAN/remote cần owner host URL.
- Item VFX (item_model) chỉ hiện khi client có pack — design đúng, không phải bug.