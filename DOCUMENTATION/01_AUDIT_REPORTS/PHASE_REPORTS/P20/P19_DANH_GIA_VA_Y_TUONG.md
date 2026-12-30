# TNTD — P19: HOÀN THIỆN GUI ADMIN + VANILLA PAGER + ĐÁNH GIÁ TẤT CẢ

Ngày 2026-12-23 · Nối tiếp P18b · Candidate P19 `33ED9649EAA9DC4F399BEE1E32DC7359CC3E278EB249CD3A50E8F51BFD64A144` (1,086,069 B)

---

## 1. KIỂM LẠI TẤT CẢ + ĐÁNH GIÁ (bằng chứng)

| Hạng mục | P18b | P19 | Bằng chứng |
|---|---|---|---|
| JUnit | 261/261 | **271/271** (0 fail, 0 err) | build/test-results/*.xml (59 file) |
| GameTest | 33/33 | **33/33** | log P19_x10_10 |
| Vòng kiểm 10 lần | 10/10 | **10/10** | TEST_RESULTS/P19_x10_1..10.log |
| File còn import SGui | 7 | **4** (GuiFx, GuiStyle, RpgGuis legacy, RaceGui legacy) | grep `eu.pb4.sgui` |
| GUI người chơi còn SGui | 0 | **0** | — |
| GUI admin còn SGui | 4 | **0** (bossconfig, tradeadmin, tradeeditor, itemedit đều vanilla) | verify test P19AdminGuisVanillaTest |
| Phân trang | 0 (quest cắt ở 21) | **VanillaPager** dùng chung, `/quest` phân trang | VanillaPagerTest |

### 2. LỖI/THIẾU SÓT ĐÃ SỬA TRONG P19

1. **`/quest` cắt dữ liệu ở 21 ô cố định** (QuestManager có thể > 21 quest → mất ngầm).
   Sửa: `VanillaPager` (slice/pageOf/pagesFor/navClick) + `/quest` có phân trang 45/53 + chỉ báo trang 0.
2. **ItemEditGui còn SGUI** (admin) → VanillaMenu. Toàn bộ nút giữ nguyên (count ±, xoá lore, unbreakable,
   áp dụng, reset, các lệnh `/itemedit`).
3. **Boss config GUI còn SGUI** (admin) → VanillaMenu + `DetailedListener` — giữ nguyên click trái/phải/shift
   cho 12 nút (tên, loại, kích thước, tốc độ, sức, máu, thời gian, màu bossbar, kiểu bossbar, spawn, xoá, lưu).
4. **TradeEditorGui còn SGUI + setSlotRedirect** (admin) → `VanillaMenu.openWithInventory` + `staticMask`
   (ô ∞/XP/X nằm trong 36 ô kéo-thả), giữ nguyên layout mỗi hàng 9 ô.
5. **Quy ước "hành động phá huỷ = 2 bước hoặc shift"**: TradeEditor nút X xoá trade NGAY 1 click
   → nay phải SHIFT; "XOÁ TRADE NPC" cũng phải SHIFT.
6. **`VanillaMenu.openWithInventory` mở rộng**: `boolean[] staticMask` + overload `DetailedListener`.

### 3. ĐÁNH GIÁ LẠI THEO TÍNH NĂNG (thang 10, không tự khen)

| Tính năng | P18b | P19 | Ghi chú |
|---|---|---|---|
| GUI người chơi | 7 | 8 | 100% vanilla; /quest có phân trang; còn chờ click-test thật |
| GUI admin | 5 | 8 | 4/4 GUI admin đã vanilla |
| Kiến trúc GUI | 6 | 7 | VanillaPager + DetailedListener + openWithInventory(mask) |
| VFX chiêu | 6 | 6 | chưa đo TPS/FPS |
| NPC/mannequin | 6 | 6 | chưa chạy thật |
| Test | 7 | 8 | 271 JUnit (có test hành vi VanillaPagerTest 6 test) + 33 GameTest |
| **Tổng** | **~5.5** | **~6.3** | đủ chơi, chưa "không chê" |

### 4. Trung thực (chưa làm / cần owner)

- Chưa click-test in-game (model không chạy client) — cần owner thử `/quest` (phân trang),
  `/lp`, `/ec`, `/itemedit`, `/bossconfig`, `/npc edit` (shift xoá), `/spawnnpcmannequin`.
- 4 file còn import SGui nhưng chỉ là helper/legacy private KHÔNG được gọi (GuiFx/GuiStyle dùng bởi code legacy
  RpgGuis/RaceGui; có thể xoá dọn sau khi xác nhận không còn ai gọi).
- Ảnh visual, map đẹp, BLK-07, 4 mod overlap, primary enable_home/rtp — vẫn treo như cũ.

---

## 5. Ý TƯỞNG P19 — VÒNG ĐỜI 10 BƯỚC (đã hoàn thiện + chốt)

> Thứ tự bắt buộc: **tìm → ý tưởng cho ý tưởng → đánh giá → kiểm chứng → nhận xét → định hướng → chọn lọc → hoàn thiện → fix → chốt**

### Ý tưởng P19-A — `VanillaPager` (phân trang dùng chung)  ✅ ĐÃ LÀM
1. **Tìm**: `/quest` cắt ở 21 ô; prev/next/close lặp ở MarketGuis/NpcTradeGui/NpcTradeAdminGui.
2. **Ý tưởng cho ý tưởng**: gom thành component thuần số học (slice/pageOf/pagesFor/navClick) để
   test được thật trong JUnit — không chỉ contract văn bản.
3. **Đánh giá**: giá trị cao, rủi ro thấp (không chạm state/world).
4. **Kiểm chứng**: `VanillaPagerTest` 6 test hành vi — pagesFor(0)=1, clamp trang vượt, slice không mất item,
   navClick tôn trọng biên. PASS.
5. **Nhận xét**: đây là loại test HÀNH VI đầu tiên cho hệ GUI — đáng nhân rộng.
6. **Định hướng**: áp tiếp cho MarketGuis/NpcTradeGui/NpcTradeAdminGui (P20) để xoá code lặp.
7. **Chọn lọc**: GIỮ.
8. **Hoàn thiện**: `/quest` đã dùng VanillaPager (45/53 + chỉ báo trang); `openQuestBookGui(player)` wrapper.
9. **Fix**: sửa test P18b cũ (tìm chữ ký 1 tham số) → tìm chữ ký 2 tham số; sửa khai báo `page/pages` trùng.
10. **Chốt**: [CHỐT — đã xong, verify 10/10 build].

### Ý tưởng P19-B — GUI admin phủ 0 SGui  ✅ ĐÃ LÀM
1. **Tìm**: bossconfig, tradeadmin, tradeeditor, itemedit còn SGui.
2. **Ý tưởng cho ý tưởng**: dùng lại `DetailedListener` (P18b) + `openWithInventory` + `staticMask` mới
   → không cần cơ chế mới nào khác.
3. **Đánh giá**: lợi ích vừa (chỉ admin) nhưng bỏ được 4 chỗ phụ thuộc SGui.
4. **Kiểm chứng**: `P19AdminGuisVanillaTest` (4 test) khẳng định không còn `eu.pb4.sgui` ở 3 file + mask + shift.
5. **Nhận xét**: TradeEditor là ca khó nhất (trộn ô kéo-thả và nút trong cùng 36 ô) → cần `staticMask`.
6. **Định hướng**: nếu sau này thêm GUI admin mới → dùng lại engine, không viết lại.
7. **Chọn lọc**: GIỮ.
8. **Hoàn thiện**: ItemEditGui (switch slot), bossconfig (DetailedListener), TradeEditor (mask + shift xoá).
9. **Fix**: lỗi biên dịch lambda 4 tham số (thiếu overload DetailedListener của openWithInventory) → thêm overload;
   BOM `\ufeff` do `Set-Content` → strip 3 byte đầu; test contract false-positive do comment chứa từ khoá.
10. **Chốt**: [CHỐT — 4/4 GUI admin vanilla].

### Ý tưởng P19-C — Quy ước "hành động phá huỷ = shift hoặc 2 bước"  ✅ ĐÃ LÀM (1 phần)
1. **Tìm**: TradeEditor nút X xoá trade ngay 1 click; "xoá trade NPC" cũng 1 click.
2. **Ý tưởng cho ý tưởng**: chuẩn hoá về SHIFT (thay vì 2 bước riêng cho từng chỗ) vì SGui cũ đã dùng
   `act.shift` → `SlotActionType.QUICK_MOVE` ánh xạ đúng 1-1.
3. **Đánh giá**: rủi ro thấp; chống mất dữ liệu.
4. **Kiểm chứng**: test P19 assert chuỗi "Giữ SHIFT + click để xoá…".
5. **Nhận xét**: áp dụng cảnh báo bằng chat thay vì im lặng (người dùng biết vì sao không xoá).
6. **Định hướng**: P20 xem xét các nút phá huỷ khác (bossconfig "Xoá tất cả boss" hiện chưa cần shift —
   đánh giá lại: nên thêm? Ghi nhận là ý tưởng mở).
7. **Chọn lọc**: GIỮ (đã làm cho TradeEditor).
8. **Hoàn thiện**: 2 chỗ xoá trong TradeEditor đều cần shift.
9. **Fix**: —
10. **Chốt**: [CHỐT cho TradeEditor]; [MỞ cho các nút khác — P20 đánh giá].

### Ý tưởng P19-D — Xoá 4 file SGui helper còn lại  ⏸ CHƯA (đề xuất P20)
1. **Tìm**: GuiFx, GuiStyle, RpgGuis (legacy private), RaceGui (legacy private) còn import SGui.
2. **Ý tưởng cho ý tưởng**: xoá hẳn các hàm `*LegacySGui` + GuiFx.marquee/GuiStyle SGui-helper
   → giảm phụ thuộc SGui ra khỏi jar.
3. **Đánh giá**: giảm code chết ~600-800 dòng; nhưng phải kiểm 10 lần để chắc không còn ai gọi.
4. **Kiểm chứng**: grep cho thấy các hàm đó là `private` và không có lời gọi (chỉ có `@SuppressWarnings("unused")`).
5. **Nhận xét**: làm được, nhưng đây là dọn dẹp — không cấp bách bằng việc chức năng.
6. **Định hướng**: P20 (sau khi owner thử các GUI mới).
7. **Chọn lọc**: GIỮ (thấp).
8. **Hoàn thiện**: chưa.
9. **Fix**: chưa.
10. **Chốt**: [ĐỆM P20].

### Ý tưởng P19-E — Test HÀNH VI cho GUI (như VanillaPagerTest)  💡 ĐỀ XUẤT
1. **Tìm**: phần lớn test hiện là contract văn bản (đọc source). P19 có 6 test hành vi thật.
2. **Ý tưởng cho ý tưởng**: tách logic thuần (như VanillaPager) ra khỏi code chạm Minecraft → test được thật.
   Ví dụ: `ShopPricing`, `QuestRewardMath`, `RaceBalance` (nếu còn tính trong code GUI).
3. **Đánh giá**: chất lượng test tăng thật; công sức vừa (refactor nhỏ).
4. **Kiểm chứng**: đã có 1 tiền lệ thành công (VanillaPagerTest).
5. **Nhận xét**: đây là cách duy nhất để "kiểm 10 lần" có ý nghĩa hơn.
6. **Định hướng**: P20-21 làm dần cho các mảng còn lại.
7. **Chọn lọc**: GIỮ (ưu tiên cao).
8. **Hoàn thiện**: chưa.
9. **Fix**: chưa.
10. **Chốt**: [CHỐT P20 — ưu tiên 1].

### Ý tưởng cho Ý tưởng (meta) — luật rút ra P19
- **M5**: thêm 1 hàm overload cho `DetailedListener` khi cần phân biệt shift → tránh phải viết lambda mới
  ở mỗi GUI.
- **M6**: test contract dễ false-positive khi comment chứa chính từ khoá bị assert → đừng viết comment
  có chữ cần assert (hoặc assert theo dòng code).
- **M7**: PowerShell `Set-Content -Encoding UTF8` thêm BOM → dùng `[IO.File]::WriteAllText` với
  `UTF8Encoding($false)`.
- **M8**: cắt bớt dòng dài bằng splice theo dòng (an toàn hơn editor limit 6000 ký tự).

