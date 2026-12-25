# ADR-0005 — Dữ liệu web tĩnh phát qua snapshot JSON (không kết nối DB trực tiếp)

## Bối cảnh
Website tĩnh `tntd-web\` cần bảng xếp hạng, kinh tế, wiki, sự kiện nhưng không được lộ DB/secret hay đặt server phụ trực tuyến (chưa deploy Internet).

## Quyết định
- Website chỉ đọc JSON sinh sẵn bởi script (`build_kb.py`, `seed_fake_db.py`, `leaderboard.json`), không PII, không token.
- Không có cookie/tracker; CSP tĩnh trong `public/_headers` (mặc định `'self'`).
- BlueMap dùng lazy facade + HTTPS sau reverse proxy khi triển khai thật (chờ D3).
- Theme 2 chế độ `Huyền Thạch Tối` / `Giấy Cổ`, bảng màu Đông Phương 8 hex.

## Hệ quả
- Web kiểm được hoàn toàn offline; khi chủ chọn hosting (D3) sẽ thêm bước publish snapshot định kỳ.
- Dữ liệu `leaderboard.json` hiện là seed giả lập, ghi rõ trong file.
