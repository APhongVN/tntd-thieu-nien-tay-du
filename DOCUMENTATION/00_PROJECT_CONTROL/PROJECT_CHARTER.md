# PROJECT_CHARTER — THIẾU NIÊN TÂY DU
Phiên bản P23.0 · 2026-12-23 · Chủ server: A_PhongVN (thương hiệu) / || WindyzPhong ||

## 1. Sứ mệnh
Xây dựng server RPG/MMORPG Tây Du trên **Paper 1.21.11**, miễn phí 100%, chạy trên máy Windows của chủ server.
Không phải "cài nhiều plugin" — mà là **một hệ sinh thái thống nhất, đồng bộ, có chiều sâu 4–5 năm**.

## 2. Quyết định đã LOCKED
| Hạng mục | Giá trị |
|---|---|
| Nền tảng | Paper 1.21.11 build 133 |
| Runtime | **Java 25.0.4** (`C:\Program Files\Java\jdk-25.0.4\bin\java.exe`) |
| Ngôn ngữ plugin | Java |
| Ngân sách | 0 đồng (không plugin/model/map/API trả phí) |
| Client mod | **Không bắt buộc** |
| Resource pack | Bắt buộc, tự xây |
| Hiển thị 3D | ItemDisplay/TextDisplay + BetterModel; **KHÔNG BlockDisplay** |
| Thương hiệu | `THIẾU NIÊN TÂY DU — || WindyzPhong ||` + tác giả nội dung `A_PhongVN` |
| Prefix chat | `[TNTD]` · helper `[BotHelper-TNTD]` · admin `[BotAdmin-TNTD]` |
| Người chơi mục tiêu | 10–30 |
| Kết nối | LAN trước; Internet chỉ khi auth an toàn |

## 3. Không được làm
- Không xoá Fabric instance / mod cũ / jar P20 / world gốc / backup / source cũ.
- Không sửa JAR bên thứ ba rồi xoá tác giả.
- Không mở Internet khi `online-mode=false` + whitelist tắt + chưa chống proxy.
- Không để AI chạy shell tự do, không cấp OP cho AI.
- Không tự ý thay đổi UUID owner, không tự cấp quyền cao nhất.
- Không tuyên bố hoàn thành khi chưa test (NOT TESTED ≠ PASS).

## 4. Thành viên và vai trò
- **Chủ server**: quyết định, xác nhận tài khoản owner, trải nghiệm, nghiệm thu.
- **Đội kỹ thuật (Cline)**: audit, code, cấu hình, build, test, viết tài liệu, báo cáo.