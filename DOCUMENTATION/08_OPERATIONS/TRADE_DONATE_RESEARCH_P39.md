# Nghiên cứu Trade & Donate (P39)

## Hiện trạng
- `/trade` dùng `TradeService` + `TradeEscrowLogic` (máy trạng thái OPEN -> DEBITED_A -> LOCKED -> COMMITTED/REFUNDED, hoàn tiền idempotent, rollback khi thoát/chết/túi đầy/restart). Unit test: `TradeEscrowTest`, `EconomyFuzzer10kTest`, `EconomyDepthLogicTest`.
- `TradeService.render` hiện phủ kính nền toàn khung; có thể làm thoáng nếu cần.
- Chưa có cổng thanh toán/Donate thật; không tạo tài khoản/thanh toán thật.

## Donate sandbox đề xuất
- Chỉ thanh toán qua cổng có chữ ký webhook + xác nhận 2 lớp (order id, số tiền, UUID) và rollback hoàn tiền khi lỗi.
- Sandbox dùng đơn hàng giả lập, không lưu thông tin thanh toán thật; bắt buộc duyệt nội dung/giấy phép trước khi mở thật.
- Nguyên tắc: không trừ tiền trước khi cấp hàng; ghi sổ cái bất biến; giới hạn quyền admin nạp tiền; báo cáo đối soát.

## Kiểm thử đã chạy
- Unit tests PhongEconomy (Gradle test) + smoke multi-bot cũ từ P24 (trade/escrow không lỗi trong test); chưa thử cổng thanh toán thật vì không được phép.
