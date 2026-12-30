# Visual Hub A2 — ghi nhận lần khởi chạy QA

Ngày: 2026-12-17 (giờ Bangkok)

## Phạm vi

- Dùng profile Prism clone: `TNTD_VISUAL_A2_QA_20261217`.
- JAR A2 trong profile clone: `ThieuNienTayDu-1.0.0.jar`, SHA-256 `3B6FDB95115B46C3DBB79E4DB55737D9ACCD85D98FDF84C8F4A00FE2CF17C006`.
- World QA: `TNTD_RADMIN_WORLD_A2_QA`, được sao chép từ world gốc.
- JAR P13 trong instance gốc vẫn có SHA-256 `38A6EAE4653030F82E4D3EB1B812A65CC1C16776EFAF739251DF60B06256A661`.

## Kết quả quan sát được

Minecraft 1.21.11 với Fabric Loader 0.19.5 bắt đầu nạp mod và log nhận diện `thieunientaydu 1.0.0`. Log dừng ở `Loading Generated Config Loaders...`; không có bằng chứng client đã tới màn hình chính. Không mở world và không chạy lệnh bake.

Các lỗi đọc refmap của PacketEvents (`packetevents-mc1140`, `packetevents-mc1914`, `packetevents-mc1202`) cũng xuất hiện trong `latest.log` của instance gốc trước lần chạy QA. Vì vậy đây là lỗi có sẵn trong bộ mod hiện tại; lần đối chiếu này không quy chúng cho A2.

## Bảo toàn dữ liệu

Sau lần khởi chạy, SHA-256 của `level.dat` và `tntd_data/bake_manifest.json` trong world QA trùng với world gốc. JAR gốc P13 không bị thay. Không còn tiến trình Minecraft hoặc Prism do lần chạy QA này khởi tạo.

## Trạng thái

- QA profile và world clone: **đã chuẩn bị**.
- Nạp mod A2: **đã bắt đầu**, nhưng khởi động client **chưa xác nhận hoàn tất**.
- Bake trên bản sao: **chưa chạy**.
- Kiểm tra hình ảnh hub trong game, vanilla peer và hiệu năng runtime: **chưa kiểm tra**.

Giao diện desktop đang có một ứng dụng toàn màn hình khác; không gửi phím hoặc chuột vào giao diện. Để hoàn tất, mở profile `TNTD_VISUAL_A2_QA_20261217`, chọn world `TNTD_RADMIN_WORLD_A2_QA`, bake trên bản sao rồi kiểm tra mái eave, lane, tháp, pad và ánh sáng.
