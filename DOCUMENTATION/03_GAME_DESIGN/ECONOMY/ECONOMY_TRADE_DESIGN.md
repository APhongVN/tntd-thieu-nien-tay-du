# ECONOMY_TRADE_DESIGN.md — Audit + Design (T-019)

> Ngày 17/12/2026. Audit source-level hệ economy TNTD hiện có + định hướng market/key-chest (Phase 5).
> Nguyên tắc §13: KHÔNG tạo economy thứ hai — dùng lại hệ hiện có làm trung tâm.

## 1. Hệ economy hiện có (ĐÃ VERIFY từ source)

| Component | File | Cơ chế bảo vệ (đã có) |
|---|---|---|
| MoneyLedger | MoneyLedger.java (9.3KB) | `synchronized(lock)`; **idempotent `depositOnce/withdrawOnce(transactionId,…)`** qua `once()` với key `type\nuuid\thex(amount)` → chống duplicate credit/debit; snapshot receipt+balance cùng lock |
| TransactionJournal | TransactionJournal.java (33.7KB) | Ghi journal mọi giao dịch; `Snapshot` record + retiredIds + idNamespace → audit + recovery |
| TransactionRecovery | TransactionRecovery.java (4KB) | Phục hồi sau crash từ journal |
| AuctionManager | AuctionManager.java (22KB) | `AUCTION_LOCK` synchronized; **EXPIRE_MS = 24h** tự hết hạn listing; buy revalidate UUID dưới lock (chống stale-GUI dup) |
| ShopManager | ShopManager.java (16.4KB) | NPC shop offers, stock, route qua ledger |
| ItemTransactionDelivery | ItemTransactionDelivery.java (11KB) | Giao item atomic kèm transaction |
| Balance | Balance.java (2.7KB) | Số dư player |

## 2. Đánh giá (chấm điểm theo rubric §10)

| Tiêu chí | Điểm | Bằng chứng |
|---|---|---|
| Functionality (20) | 17 | đủ deposit/withdraw/transfer/auction/shop; thiếu key-chest/crate |
| Logic/consistency (15) | 13 | idempotent once() nhất quán; journal đầy đủ |
| Reliability (15) | 13 | TransactionRecovery + snapshot; chưa test runtime crash |
| Security/anti-dup (15) | 13 | once() + lock + revalidate; chưa test exploit thực tế |
| Vanilla compat (15) | 12 | GUI dùng SGui (Class C — xem vanilla audit); ledger server-side OK |
| Visual/UX (10) | 6 | GUI đẹp nhưng phụ thuộc SGui client |
| Performance (5) | 4 | lock toàn cục acceptable cho quy mô nhỏ |
| Doc/test (5) | 3 | có 38-test suite (TransactionJournalIntegrityTest...) nhưng chưa runtime |
| **Tổng** | **81/100** | trên ngưỡng 90 còn thiếu: runtime exploit test + vanilla GUI redesign |

## 3. Gap & định hướng (KHÔNG tự implement — cần approval đụng source)

1. **Key-chest / reward crate (§13)**: CHƯA có. Đề dùng lại MoneyLedger + TransactionJournal để cấp thưởng atomic, loot table vanilla, pity system. Cần thiết kế + owner duyệt.
2. **Item rarity progression (Common→Divine)**: CHƯA có hệ rarity. Đề xuất dùng vanilla item components (1.21.11) + lore, không custom item bắt buộc client.
3. **Vanilla GUI trade**: NpcTradeGui/TradeEditorGui dùng SGui → vanilla player không thấy. Redesign sang vanilla container menu (BLK-04).
4. **Anti-trade exploit runtime test**: cần owner test thực tế (dup, rollback exploit) — chưa làm được không GUI.

## 4. Kết luận
- Nền tảng economy TNTD **chắc chắn và an toàn ở tầng server** (idempotent ledger + journal + recovery + auction lock/expiry). Đây là điểm mạnh, không cần xây lại.
- Không tạo economy thứ hai — mọi tính năng market/key-chest mới phải reuse MoneyLedger/TransactionJournal.
- Gap chính: key-chest/crate (chưa có), rarity system (chưa có), vanilla GUI (Class C).
- Trạng thái: AUDIT COMPLETE (source-level); runtime exploit test = OWNER/EXTERNAL.