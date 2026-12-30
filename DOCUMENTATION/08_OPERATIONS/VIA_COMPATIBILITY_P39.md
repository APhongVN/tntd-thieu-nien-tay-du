# Bảng tương thích ViaVersion/ViaBackwards (P39)

- Đã cài vào P27 staging: `ViaVersion-5.13.3-SNAPSHOT.jar`, `ViaBackwards-5.13.3-SNAPSHOT.jar`.
- Log boot thật (`p24_p38_smoke3_20261227-192812.log`): ViaVersion nạp thành công, phát hiện server 1.21.11 (774); ViaBackwards nạp thành công. Cảnh báo GrimAC có nhắc ViaBackwards trên 1.21.2+.
- **Đã kiểm thử thật**: client mineflayer 1.21.11 (protocol 774) kết nối, đăng nhập, vị trí ổn định ở `world_hub -6,111,0`, GUI mở bình thường.
- **Chưa kiểm thử thật**: client phiên bản cũ hơn 1.21.11 (chưa có client/bot cũ kết nối thực tế trong phiên này). Không quảng cáo "hỗ trợ mọi phiên bản".
- Kết luận: 1.21.11 = đã test; các phiên bản khác = plugin hỗ trợ theo thiết kế nhưng chưa xác minh trong game, cần test với client thật trước khi công bố.
