# CRISIS_COMMS.md — Quy trình phát ngôn khi sự cố

## 1. Mẫu thông báo sự cố trong game (ngắn)
```
[TNTD] <Sự cố> đang được xử lý. Không nhấn/đăng nhập lại thường xuyên.
Theo dõi thông báo tiếp theo. Cảm ơn các bạn đã kiên nhẫn.
```

## 2. Mẫu thông báo trên Discord (kênh #thong-bao)
```
📢 [SỰ CỐ] <Tên sự cố> — <giờ Việt Nam>
• Hiện trạng: <mô tả ngắn, KHÔNG chứa IP/mật khẩu/log nội bộ>
• Ảnh hưởng: <dịch vụ/số người>
• Hành động: <bảo trì/khôi phục>
• Dự kiến: <mốc thời gian>
• Cập nhật tiếp theo tại kênh này. KHÔNG lan truyền tin chưa xác thực.
```

## 3. Nguyên tắc
- Một người phát ngôn duy nhất (owner hoặc staff được ủy quyền).
- Không công bố: IP máy chủ/host, đường dẫn file, API key, mật khẩu, UUID người chơi bị ban trừ khi cần thiết.
- Không đổ lỗi cho cá nhân người chơi khi chưa có bằng chứng.
- Sau khi khắc phục: đăng bản tóm tắt gồm thời gian phát hiện → khắc phục → biện pháp phòng ngừa (không công bố chi tiết exploit đủ để tái diễn).
