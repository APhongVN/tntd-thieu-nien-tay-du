# TNTD — P18b: ĐÁNH GIÁ TOÀN BỘ + VÒNG ĐỜI Ý TƯỞNG

Ngày 2026-12-23 · Nối tiếp P18 · Candidate P18b `64504612388877673075AE98C33958BB086DECEC1775C1343B97E1A85C296128` (1,084,024 B)

---

## 1. KIỂM LẠI TẤT CẢ (bằng chứng, không cảm tính)

| Hạng mục | Trước P18b | Sau P18b | Bằng chứng |
|---|---|---|---|
| JUnit | 248/248 | **261/261** (0 fail, 0 err) | build/test-results/*.xml (57 file) |
| GameTest | 33/33 | **33/33** | log P18b_build5 |
| Vòng kiểm 10 lần | 10/10 (P18) | **10/10** (P18c_x10_1..10) | TEST_RESULTS/P18c_x10_*.log |
| GUI người chơi còn SGui | 5 chỗ | **0** | grep `eu.pb4.sgui` |
| GUI admin còn SGui | 4 | **3** (bossconfig/editor/itemedit) | tradeadmin đã vanilla P18b |

### 2. LỖI ĐÃ SỬA TRONG P18b (thật, có bằng chứng)

1. **`/quest` dùng SGui** → vanilla client không thấy. Sửa: `openQuestBookGui` → VanillaMenu,
   map slot→QuestDef trong closure.
2. **`/lp`, `/ec` dùng SGui `setSlotRedirect`** → không kéo-thả được. Sửa: thêm
   `VanillaMenu.openWithInventory` (Inventory THẬT + capacity + staticSlots); `/lp` 36 ô, `/ec` 27 ô.
3. **`VanillaHeroGui`: click tướng = TRỪ $2500 NGAY** (miss-click mất tiền). Sửa: xác nhận 2 bước
   cho lần ĐỔI (lần đầu miễn phí vẫn 1 click).
4. **`openProfile`: ô "Chưa chọn nhân vật" bị ghi đè** (slot 13 trùng "Chỉ số") → người chưa chọn
   tướng không mở được Đài Thiên Mệnh. Sửa: slot 4 + check click slot 4.
5. **`MarketGuis`: banner (applyDesign) trùng ô listing thứ 4** (slot 13). Sửa: chrome+corners,
   banner slot 4, thông tin trang slot 0.
6. **`NpcTradeAdminGui` còn SGui** với 3 kiểu click → thêm `VanillaMenu.DetailedListener` +
   `SlotActionType.QUICK_MOVE`; chuyển sang chest thuần.

### 3. ĐÁNH GIÁ THEO TÍNH NĂNG (thang 10 — "kiến so với vũ trụ", không tự khen)

| Tính năng | Điểm | Vì sao | Lỗ hổng |
|---|---|---|---|
| GUI người chơi | 7 | 100% VanillaMenu, design đồng bộ, click kinds | Chưa click-test thật; chưa có ảnh |
| GUI admin | 5 | tradeadmin vanilla | Còn bossconfig/itemedit/tradeeditor SGui |
| VFX chiêu | 6 | 10 chữ ký tướng, impact theo kind + hướng nhìn | Chưa đo FPS/TPS thật |
| NPC (mannequin/witch/villager) | 6 | Mannequin skin người chơi (javap-verified) | Chưa chạy thật → chưa biết offline resolve |
| Kinh tế (shop/auction) | 6 | VanillaMenu; atomics giữ nguyên | Chưa có log giá cho người chơi |
| Nhiệm vụ (quest/daily/clan) | 6 | VanillaMenu, map slot→def | Quest book chưa phân trang (21 ô) |
| Tộc/race | 6 | VanillaMenu + cấp tộc + tiến độ | Chưa có bảng so sánh tộc |
| Kỹ năng | 6 | Bảng chiêu bấm cast được | Chưa có demo video |
| Hướng dẫn | 6 | 14 chủ đề help | Help chưa phủ lệnh mới (spawnnpcmannequin, npc skin) |
| Boss | 4 | Có config | GUI còn SGui; chưa có test boss |
| Lưu trữ bền | 7 | AtomicJsonFile retry, PersonalChest persist | Chưa test crash-recovery cho skinOwnerUuid |
| Test | 7 | 261 JUnit + 33 GameTest, kiểm 10 lần | Toàn contract văn bản; thiếu hành vi run-time |

**Tổng ~5.5/10** — đủ chơi, chưa đủ "không chê".

---

## 4. Ý TƯỞNG: VÒNG ĐỜI 10 BƯỚC

> Quy trình: **tìm → ý tưởng cho ý tưởng → đánh giá → kiểm chứng → nhận xét → định hướng → chọn lọc → hoàn thiện → fix → chốt**

### Ý tưởng A — "Mọi GUI một chuẩn": component `VanillaPager` dùng chung
1. **Tìm**: Quest book 21 ô cố định; QuestManager có thể > 21 quest → cắt dữ liệu.
2. **Ý tưởng cho ý tưởng**: MarketGuis, NpcTradeGui, NpcTradeAdminGui đều tự viết lại prev/next/close
   → tạo MỘT `VanillaPager` (nút + page indicator + map slot→payload).
3. **Đánh giá**: giá trị cao (hết cắt dữ liệu, bớt ~90 dòng trùng), công sức vừa, rủi ro thấp.
4. **Kiểm chứng**: prev/next/close lặp ở 3 file (đã grep).
5. **Nhận xét**: refactor thật, không phải "thêm tính năng bề nổi".
6. **Định hướng**: P19 làm `VanillaPager` + áp cho `/quest` trước.
7. **Chọn lọc**: GIỮ (TOP 1 P19).
8. **Hoàn thiện**: cần `VanillaPagerTest` contract + áp 1 GUI để chứng minh.
9. **Fix**: chưa (P19).
10. **Chốt**: [CHỐT P19] — làm trước.

### Ý tưởng B — Quy ước "hành động phá huỷ = 2 bước hoặc shift"
1. **Tìm**: TradeEditorGui nút X xoá trade ngay 1 click.
2. **Ý tưởng cho ý tưởng**: QUY ƯỚC UX chung thay vì rải rác từng chỗ.
3. **Đánh giá**: rủi ro thấp, "không mất thứ không định mất".
4. **Kiểm chứng**: TradeEditorGui dòng 128-137 xoá ngay.
5. **Nhận xét**: áp cho editor/bossconfig, KHÔNG áp mua hàng thường.
6. **Định hướng**: P19 sau A. 7. **Chọn lọc**: GIỮ. 10. **Chốt**: [CHỐT P19].

### Ý tưởng C — Đo thật thay vì đoán: benchmark TPS trong GameTest
1. **Tìm**: VFX "bounded bằng mắt" (Fx.n), chưa đo.
2. **Ý tưởng cho ý tưởng**: GameTest timer → log thời gian tick khi spawn 10 mannequin + 20 cụm particle.
3. **Đánh giá**: giá trị cao, nhưng dễ flaky trên máy yếu.
4. **Kiểm chứng**: VanillaMenuGameTests đã chạy world thật.
5. **Nhận xét**: lần đầu NON-BLOCKING (log, không assert cứng). 6. **Định hướng**: P20.
10. **Chốt**: [CHỐT P20].

### Ý tưởng D — Hoàn thiện GUI admin còn SGui (bossconfig/itemedit/tradeeditor)
1. **Tìm**: 3 file còn `import eu.pb4.sgui`.
2. **Ý tưởng cho ý tưởng**: TradeEditor cần kéo-thả → ghép `openWithInventory` + `DetailedListener`.
3. **Đánh giá**: lợi ích trung bình (chỉ admin) nhưng **xoá được dependency SGui**.
4. **Kiểm chứng**: ItemEditGui chỉ nút bấm → chuyển dễ.
5. **Nhận xét**: ItemEditGui trước (dễ), TradeEditor sau (khó). 6. **Định hướng**: P19.
7. **Chọn lọc**: GIỮ (hạng 2). 10. **Chốt**: [CHỐT P19].

### Ý tưởng E — Race compare (so sánh 2 tộc)
1. **Tìm**: RaceGui 8 ô, không so được. 2. **Ý tưởng cho ý tưởng**: 1 ô mở bảng cạnh nhau.
3. **Đánh giá**: trung bình, công sức nhỏ. 4. **Kiểm chứng**: `RaceType.balance()` có chuỗi.
5. **Nhận xét**: OK, không cấp bách. 6. **Định hướng**: P19 nếu còn thời gian.
10. **Chốt**: [ĐỆM P19].

### Ý tưởng F — Mannequin: chạy thật + self-test log (blocker, cần owner)
1. **Tìm**: `spawnMannequinNpc` viết bằng javap, CHƯA chạy server thật.
2. **Ý tưởng cho ý tưởng**: lúc start, skinOwner không resolve được name → log WARN rõ.
3. **Đánh giá**: cần thiết, không tốn TPS. 4. **Kiểm chứng**: `resolveSkinProfile` có fallback static.
5. **Nhận xét**: làm ngay khi owner mở QA. 6. **Định hướng**: P19.
10. **Chốt**: [CHỐT P19 — chờ owner].

### Ý tưởng cho Ý tưởng (meta) — luật rút ra
- **M1**: mọi tính năng phải có con đường bằng chứng (test text hoặc GameTest).
- **M2**: cơ chế mới (`DetailedListener`, `openWithInventory`) phải dùng ≥ 2 chỗ → P19 dùng tiếp ở tradeeditor.
- **M3**: thứ gì chạm tiền/xoá phải 2 bước hoặc shift.
- **M4**: phân biệt **danh mục** vs **đã làm**.

---

## 5. TRUNG THỰC (chưa làm / cần chủ dự án)

- **Chưa click-test** GUI mới (quest/lp/ec/hero confirm/tradeadmin) + mannequin trên server thật.
- **Chưa có ảnh** (model không đọc ảnh) — owner chụp theo `TEST_RESULTS/P12_SHOTLIST.md`.
- **Còn SGui**: bossconfig (RpgGuis), ItemEditGui, TradeEditorGui (+ legacy methods).
- Test là **contract văn bản** (đúng ràng buộc repo) — không boot registry trong JUnit trần.
- Checkpoint P18b chụp SAU sửa (trạng thái P18 trước sửa: `BACKUPS/P18_VFX_MARKET_MANNEQUIN_20261222/PRE`).
- Map đẹp, BLK-07 peer LAN, 4 mod overlap, primary enable_home/rtp vẫn treo.

