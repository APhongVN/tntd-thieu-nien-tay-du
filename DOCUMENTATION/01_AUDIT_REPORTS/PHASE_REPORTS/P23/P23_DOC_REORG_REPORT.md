# P023_20261223_DOC_REORG_REPORT — P23.0 Documentation Governance
Ngày: 2026-12-23 · Trạng thái: **DONE (verified)**

## 1. Trước khi dọn (baseline)
- `DOCUMENTATION\` có **76 file** ở thư mục gốc + 1 thư mục `EXECUTION_CONTROL\` (9 file bên trong).
- Snapshot SHA-256 trước khi di chuyển: `LOGS\DOC_REORG_BEFORE_20261223-185802.csv`.

## 2. Việc đã làm
1. Tạo cây thư mục chuẩn `00_PROJECT_CONTROL` … `14_TEMPLATES` + `90_ARCHIVE` (60 thư mục).
2. Di chuyển 76 file theo bảng `SCRIPTS\doc_map_p23.csv` (67 file) + `EXECUTION_CONTROL\*` (9 file).
3. Mỗi lần di chuyển: hash SHA-256 trước == sau (assert, dừng nếu lệch).
4. Log di chuyển: `LOGS\DOC_REORG_MOVES.csv` (From;To;Bytes;Sha16).
5. Tạo `DOCUMENTATION\FILE_CATALOG.csv` (file_id, original_path, current_path, filename,
   category, phase, modified_date, sha256, status, notes).
6. Tạo `DOCUMENTATION\README.md` (bản đồ tài liệu + thứ tự đọc).
7. Tạo master docs: MASTER_PROJECT_STATUS, MASTER_ROADMAP, DECISION_REGISTER,
   CURRENT_PRIORITIES, PROJECT_CHARTER, MASTER_ARCHITECTURE.
8. Xoá thư mục rỗng `EXECUTION_CONTROL\` (đã di chuyển hết).

## 3. Kiểm chứng
| Tiêu chí | Kết quả |
|---|---|
| File trước | 76 |
| File sau | 76 |
| Missing | **0** |
| Nội dung thay đổi (hash) | **0** |
| File còn ở root DOCUMENTATION | **0** |
| SHA-256 khớp snapshot | 76/76 |

Cách kiểm: so sánh theo **tên file + SHA-256** (không theo path, vì path đã đổi chỗ).

## 4. Lưu ý
- Không xoá bất kỳ báo cáo lịch sử nào.
- Link nội bộ trong báo cáo cũ có thể còn trỏ path cũ — chỉ là văn bản, không ảnh hưởng file.
- `CHANGELOG.md` (cũ) → `00_PROJECT_CONTROL\CHANGELOG.md`.