# ADR-0004 — PhongEconomy + Vault/EssentialsX là nguồn sự thật tiền tệ duy nhất

## Bối cảnh
Có nhiều đường cộng/trừ tiền (Vault, EssentialsX, lệnh `/tntd reward`, trade escrow, rollback, quest, boss). Audit xác nhận 3 lỗ in tiền P0 (ISSUE-001, 003, 006) do thiếu bất biến.

## Quyết định
- Mọi biến động Linh Thạch đi qua `EconomyService` (bọc Vault/EssentialsX) và ghi vào `ledger` append-only với `tx_id` duy nhất.
- Escrow giao dịch là state machine thuần (`TradeEscrowLogic`): `OPEN → DEBITED_A → LOCKED → COMMITTED | REFUNDED`; chỉ hoàn bên đã bị trừ; release/rollback idempotent.
- Hoàn tiền kinh tế đi qua `Database.refundOnce(txId, uuid, delta, reason, time)` kiểm tồn tại reason `rollback_<tx>` trước khi ghi.
- Chợ: thuế 1% phí đăng + 5% thuế bán; đồ đã khóa (`/khoa`) hoặc soulbound bị chặn ở trade/chợ/drop; đồ custom bị chặn bán NPC.
- Công Đức (soulbound) nằm ở `MeritStore` riêng, `CurrencyRules` cấm transfer/pay/market.
- Sự kiện phá tiền (`/ecoadmin freeze on`) chặn trade + chợ ngay.

## Hệ quả
- Fuzzer 10.000 ops Σdelta=0 PASS; không có đường in tiền ngoài EconomyService.
- Cần test staging 2 bot để xác nhận end-to-end (chưa chạy).
