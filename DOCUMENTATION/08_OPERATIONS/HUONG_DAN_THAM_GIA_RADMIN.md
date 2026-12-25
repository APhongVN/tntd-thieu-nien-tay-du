# HƯỚNG DẪN THAM GIA THIẾU NIÊN TÂY DU (TNTD) QUA RADMIN VPN

> **Dành cho người chơi khách (Guest):** **KHÔNG cần cài Fabric, KHÔNG cần cài mod!** Chỉ cần **Minecraft Java Edition 1.21.11 Vanilla nguyên bản** và **Radmin VPN**.

---

## Bước 1 — Cài & vào phòng Radmin VPN
1. Tải và cài **Radmin VPN** (miễn phí).
2. Chọn **Network → Join Network...**.
3. Nhập **Tên phòng (Network Name)** và **Mật khẩu (Password)** do chủ phòng (Host) gửi.
4. Chờ trạng thái **Connected** và thấy máy chủ phòng (Host) sáng đèn xanh lá trong danh sách.

---

## Bước 2 — Mở Minecraft Java Edition 1.21.11 Vanilla
1. Mở Launcher (Minecraft Launcher / Prism / bất kỳ launcher hỗ trợ 1.21.11).
2. Chọn đúng phiên bản **`1.21.11` (Vanilla)**.
3. **Bật tự động tải Resource Pack:**
   - Vào **Multiplayer → Add Server** (hoặc **Direct Connection**).
   - Ở mục **Server Resource Packs**, chọn **`Enabled`** (để tự nhận gói giao diện, ẩn tim đen và hiển thị **Gậy Như Ý / Lệnh Bài Thiên Đình / Trận Pháp Bát Quái**).

---

## Bước 3 — Kết nối vào thế giới TNTD
1. Nhập địa chỉ do chủ phòng cung cấp theo dạng:
   ```text
   <IP_RADMIN_CỦA_HOST>:<PORT_LAN>
   ```
   *(Ví dụ IP hiện tại của máy Host: `26.246.145.51:<PORT_LAN>` — hỏi lại chủ phòng số `<PORT_LAN>` mỗi khi mở lại LAN).*
2. Nhấn **Join Server**.
3. Chờ **1–3 giây** để tải gói tài nguyên **`TNTD_RPG_PACK_1.21.11_v1.zip`** (~`19 KB`, SHA-1 cố định `ba5d66a2eb912ca93c45c903de04fdba20994788`).

---

## Bước 4 — Bắt đầu chơi (5 lệnh cơ bản)
- **`/chonnghe`** (hoặc **`/chontoc`**): chọn chủng tộc để bắt đầu nhiệm vụ tân thủ **Thiên Mệnh**.
- **`/kho`**: mở **kho đồ cá nhân** (an toàn, không xung đột lệnh `/lp`).
- **`/ec`**: mở **Ender Chest** cá nhân.
- **Chuột phải NPC**: nói chuyện, nhận nhiệm vụ, mở quầy Thương Hội / Đấu Giá / Ngân Khố.
- **Đi qua 5 cổng tại Hub**: Thiên Đình · Linh Sơn · Long Cung · Địa Phủ · Yêu Vực.

---

## Lưu ý nhanh khi gặp lỗi
| Triệu chứng | Cách xử lý |
|---|---|
| **Hiện ~150 tim đen che màn hình** | Bạn chưa bật **Server Resource Packs** → thoát ra màn Multiplayer → **Edit Server → Server Resource Packs: Enabled** → vào lại. |
| **Connection refused / Timed out** | Kiểm tra Radmin VPN còn **Connected** chưa, hỏi lại chủ phòng số **`<PORT_LAN>`** mới nhất và kiểm tra Windows Firewall trên máy Host. |
| **Chữ bị lỗi ô vuông / thiếu dấu** | Dùng font mặc định của Minecraft 1.21.11 (tắt pack font ngoài không hỗ trợ tiếng Việt). |

---

## Ghi chú cấu hình dành cho Chủ phòng (Host)
1. **Bật lại Windows Firewall** và chỉ mở rule Inbound cho `javaw.exe` + cổng pack trên mạng **Radmin VPN**.
2. Thêm JVM arguments trên máy Host khi mở LAN để khách Vanilla tự tải Resource Pack qua IP Radmin:
   ```text
   -Dtntd.heartPackHost=26.246.145.51 -Dtntd.heartPackPort=25599
   ```
   *(Thay `26.246.145.51` nếu IP Radmin thay đổi; chỉ mở port `25599` cho dải mạng Radmin, không port-forward ra router public.)*
3. Có thể gửi trước file **`TNTD_RPG_PACK_1.21.11_v1.zip`** nếu bạn bè muốn gắn thủ công trong **Options → Resource Packs**.
