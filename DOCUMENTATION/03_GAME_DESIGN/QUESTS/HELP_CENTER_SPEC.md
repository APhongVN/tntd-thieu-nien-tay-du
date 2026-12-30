# HELP_CENTER_SPEC.md — Audit + Design Help Center (T-020)

> Ngày 17/12/2026. Audit source: help (ModCommands.java:101), helpbook (MarketCommands.java:138), tutorial (ModCommands.java:94), TutorialManager.java (29.8KB).

## 1. Hệ help hiện có (ĐÃ IMPLEMENT)

| Command | File | Cơ chế | Vanilla-compat? |
|---|---|---|---|
| `/help` | ModCommands.java:101 | Chat message dạng banner GOLD + liệt kê lệnh | CÓ (chat thuần, vanilla thấy) |
| `/tutorial` (+ next/skip/finish/reset/tips) | ModCommands.java:94, TutorialManager | Hướng dẫn từng bước + tips định kỳ | Một phần (nội dung chat OK, nhưng GUI dùng SGui) |
| `/helpbook` | MarketCommands.java:138 | (cần verify — nhiều khả năng GUI sách/chợ) | Cần verify |

**TutorialManager (29.8KB):** dùng `SimpleGui(ScreenHandlerType.GENERIC_9X5)` → **SGui = Class C (client mod)** như NpcTradeGui. Vanilla player sẽ không thấy GUI tutorial, CHỈ thấy phần chat.

## 2. đối chiếu yêu cầu §14 (Help Center)

| Yêu cầu §14 | Hiện có? | Gap |
|---|---|---|
| Trang Bắt đầu | Có (tutorial bước đầu) | Chưa tách thành "Help Center" nhiều trang |
| Luật chơi | CHƯA rõ | Gap |
| Tộc / Cảnh giới / Kỹ năng | Có system nhưng help tách rời | Chưa liên kết help ↔ hệ thống |
| Kiếp nạn / Hành đoàn / Thương hội / Đấu giá | Có system | Chưa có trang help tương ứng |
| Vật phẩm / Boss / Portal | Có system | Chưa có trang help |
| Command list | Có (`/help` liệt kê) | Đã đủ khung |
| Moderation rules | CHƯA | Gap |
| Hierarchy rõ + navigation | CHƯA (chat tuyến tính) | Gap — cần menu phân trang |
| Clickable controls vanilla | CHƯA (SGui) | Gap — cần vanilla menu |
| Hover text | CHƯA | Gap |
| Player-specific context | Tutorial có bước; chưa cá nhân hóa sâu | Một phần |
| Không show admin cmd cho player | Cần verify `/help` có lọc theo quyền | Gap — `/help` hiện liệt kê chung |

## 3. Design đề xuất (Help Center TNTD)

**Kiến trúc vanilla-first (đáp ứng §0 + §14):**
1. **Help Center = vanilla chest menu nhiều trang** (`GenericContainer` / `ScreenHandlerType.GENERIC_9X*` thuần, KHÔNG SGui) → vanilla player mở được. Mỗi trang = một chủ đề, icon item vanilla đại diện, lore = mô tả ngắn.
2. **Navigation bằng vanilla item**: nút "trang trước/sau" = item vanilla (arrow/glass pane), click server-side đổi trang (NamedScreenHandlerFactory + click event, không custom client screen).
3. **Context-sensitive**: server biết rank/tộc/trạng thái quest player → chỉ hiện nội dung liên quan + ẩn lệnh admin với player thường.
4. **Pages**: Bắt đầu, Luật, Tộc, Cảnh giới, Kỹ năng, Kiếp nạn, Hành đoàn, Thương hội, Đấu giá, Vật phẩm, Boss, Portal, Command list (lọc theo quyền), Moderation.
5. **Fallback**: nếu player không mở được GUI (client rất cũ), `/help` chat vẫn là fallback thuần văn bản (đã có sẵn).

## 4. Gap cần implement (cần owner duyệt đụng source)
- TutorialManager + helpbook + NpcTradeGui đều dùng SGui → **vanilla player không thấy**. Đây là điểm cần redesign hàng loạt sang vanilla container menu (liên quan BLK-04).
- Help Center nhiều trang + navigation + context + lọc quyền: CHƯA có.
- Moderation rules page: CHƯA có.

## 5. Kết luận
- Nền tảng help/tutorial ĐÃ có nhưng **phụ thuộc SGui (client mod)** → vi phạm yêu cầu vanilla-core §0 cho phần GUI.
- Phần chat (`/help`, `/tutorial` text) thì vanilla-compat sẵn.
- **Đề xuất ưu tiên cao**: redesign GUI sang vanilla container menu (Help Center + Trade + Tutorial) — đây là điều kiện để vanilla player thực sự dùng được gameplay. Cần owner duyệt (đụng source nhiều file GUI).
- Trạng thái: AUDIT + DESIGN COMPLETE; implement = chờ owner.