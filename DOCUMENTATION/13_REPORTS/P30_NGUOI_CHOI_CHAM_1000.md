# P30 — 1.000 ĐÁNH GIÁ NHÂN CHỨNG NGƯỜI CHƠI (22:37–23:00, 2026-12-25)

> Vai: **người chơi bình thường** vào staging `127.0.0.1:25578` lúc **22:37:48**, chơi **22 phút 14 giây**, gõ **52 lệnh**, bấm NPC **5 lần** đều bị crash.
> Mỗi dòng là một trải nghiệm RIÊNG, neo bằng dữ liệu thật (`latest.log`, `phong.db`, `plugin.yml`, `messages_vi.yml`, `kb_generated.jsonl`, `golden_50.jsonl`).
> Thang điểm người chơi: 0 = thất bại/mất niềm tin, 1 = có nhưng chưa được chứng minh trong game. **Không chấm điểm cao.**

| # | Hạng mục | Đã thấy (dữ liệu thật) | Cảm giác người chơi | Điểm |
|---:|---|---|---|---:|
| 1 | NPC | Bấm Hướng Dẫn Viên | Chuột phải vào NPC, server báo lỗi ArrayIndexOutOfBoundsException (log 5 lần 22:38:11, 22:38:21×2, 22:39:52, 22:57:42); không có hộp thoại hay GUI nào mở. | 0 |
| 2 | NPC | Hướng Dẫn Viên — khung 27 ô | Tôi tưởng bấm là ra 8 lựa chọn (Hướng dẫn/Tu vi/Chiêu/Cõi/Cửa hàng/Rèn/Boss/Discord), nhưng chỉ thấy log đỏ và không có gì xảy ra. | 0 |
| 3 | NPC | Hướng Dẫn Viên — tiêu đề tên | Tên NPC hiện trên đầu bằng tiếng Việt, nhưng có §l (bold) trên villager ngoài (Thương Nhân/Chưởng Khố) trái chuẩn không bold. | 1 |
| 4 | NPC | Hướng Dẫn Viên — khoảng cách tương tác | Đứng sát NPC bấm mới nhận; không có gợi ý 'Bấm phải để nói chuyện' khi nhìn vào NPC. | 0 |
| 5 | NPC | Hướng Dẫn Viên — sau khi sửa 95ea547 | Chưa có người chơi nào bấm lại sau khi vá — tôi đã đọc code thấy sửa a[4], nhưng trải nghiệm người chơi thật chưa được chứng minh. | 0 |
| 6 | NPC | Hướng Dẫn Viên — thay thế tạm | Nếu NPC chết, tôi phải tự gõ /chetao /cho /chontuong /kynang /dichchuyen — server không có fallback hiển thị ở NPC. | 0 |
| 7 | NPC | Bấm Trưởng Lão Tu Đạo | Chuột phải vào NPC, server báo lỗi ArrayIndexOutOfBoundsException (log 5 lần 22:38:11, 22:38:21×2, 22:39:52, 22:57:42); không có hộp thoại hay GUI nào mở. | 0 |
| 8 | NPC | Trưởng Lão Tu Đạo — khung 27 ô | Tôi tưởng bấm là ra 8 lựa chọn (Hướng dẫn/Tu vi/Chiêu/Cõi/Cửa hàng/Rèn/Boss/Discord), nhưng chỉ thấy log đỏ và không có gì xảy ra. | 0 |
| 9 | NPC | Trưởng Lão Tu Đạo — tiêu đề tên | Tên NPC hiện trên đầu bằng tiếng Việt, nhưng có §l (bold) trên villager ngoài (Thương Nhân/Chưởng Khố) trái chuẩn không bold. | 1 |
| 10 | NPC | Trưởng Lão Tu Đạo — khoảng cách tương tác | Đứng sát NPC bấm mới nhận; không có gợi ý 'Bấm phải để nói chuyện' khi nhìn vào NPC. | 0 |
| 11 | NPC | Trưởng Lão Tu Đạo — sau khi sửa 95ea547 | Chưa có người chơi nào bấm lại sau khi vá — tôi đã đọc code thấy sửa a[4], nhưng trải nghiệm người chơi thật chưa được chứng minh. | 0 |
| 12 | NPC | Trưởng Lão Tu Đạo — thay thế tạm | Nếu NPC chết, tôi phải tự gõ /chetao /cho /chontuong /kynang /dichchuyen — server không có fallback hiển thị ở NPC. | 0 |
| 13 | NPC | Bấm Thương Nhân Linh Thạch | Chuột phải vào NPC, server báo lỗi ArrayIndexOutOfBoundsException (log 5 lần 22:38:11, 22:38:21×2, 22:39:52, 22:57:42); không có hộp thoại hay GUI nào mở. | 0 |
| 14 | NPC | Thương Nhân Linh Thạch — khung 27 ô | Tôi tưởng bấm là ra 8 lựa chọn (Hướng dẫn/Tu vi/Chiêu/Cõi/Cửa hàng/Rèn/Boss/Discord), nhưng chỉ thấy log đỏ và không có gì xảy ra. | 0 |
| 15 | NPC | Thương Nhân Linh Thạch — tiêu đề tên | Tên NPC hiện trên đầu bằng tiếng Việt, nhưng có §l (bold) trên villager ngoài (Thương Nhân/Chưởng Khố) trái chuẩn không bold. | 1 |
| 16 | NPC | Thương Nhân Linh Thạch — khoảng cách tương tác | Đứng sát NPC bấm mới nhận; không có gợi ý 'Bấm phải để nói chuyện' khi nhìn vào NPC. | 0 |
| 17 | NPC | Thương Nhân Linh Thạch — sau khi sửa 95ea547 | Chưa có người chơi nào bấm lại sau khi vá — tôi đã đọc code thấy sửa a[4], nhưng trải nghiệm người chơi thật chưa được chứng minh. | 0 |
| 18 | NPC | Thương Nhân Linh Thạch — thay thế tạm | Nếu NPC chết, tôi phải tự gõ /chetao /cho /chontuong /kynang /dichchuyen — server không có fallback hiển thị ở NPC. | 0 |
| 19 | NPC | Bấm Thợ Rèn Tiên | Chuột phải vào NPC, server báo lỗi ArrayIndexOutOfBoundsException (log 5 lần 22:38:11, 22:38:21×2, 22:39:52, 22:57:42); không có hộp thoại hay GUI nào mở. | 0 |
| 20 | NPC | Thợ Rèn Tiên — khung 27 ô | Tôi tưởng bấm là ra 8 lựa chọn (Hướng dẫn/Tu vi/Chiêu/Cõi/Cửa hàng/Rèn/Boss/Discord), nhưng chỉ thấy log đỏ và không có gì xảy ra. | 0 |
| 21 | NPC | Thợ Rèn Tiên — tiêu đề tên | Tên NPC hiện trên đầu bằng tiếng Việt, nhưng có §l (bold) trên villager ngoài (Thương Nhân/Chưởng Khố) trái chuẩn không bold. | 1 |
| 22 | NPC | Thợ Rèn Tiên — khoảng cách tương tác | Đứng sát NPC bấm mới nhận; không có gợi ý 'Bấm phải để nói chuyện' khi nhìn vào NPC. | 0 |
| 23 | NPC | Thợ Rèn Tiên — sau khi sửa 95ea547 | Chưa có người chơi nào bấm lại sau khi vá — tôi đã đọc code thấy sửa a[4], nhưng trải nghiệm người chơi thật chưa được chứng minh. | 0 |
| 24 | NPC | Thợ Rèn Tiên — thay thế tạm | Nếu NPC chết, tôi phải tự gõ /chetao /cho /chontuong /kynang /dichchuyen — server không có fallback hiển thị ở NPC. | 0 |
| 25 | NPC | Bấm Sứ Giả Sự Kiện | Chuột phải vào NPC, server báo lỗi ArrayIndexOutOfBoundsException (log 5 lần 22:38:11, 22:38:21×2, 22:39:52, 22:57:42); không có hộp thoại hay GUI nào mở. | 0 |
| 26 | NPC | Sứ Giả Sự Kiện — khung 27 ô | Tôi tưởng bấm là ra 8 lựa chọn (Hướng dẫn/Tu vi/Chiêu/Cõi/Cửa hàng/Rèn/Boss/Discord), nhưng chỉ thấy log đỏ và không có gì xảy ra. | 0 |
| 27 | NPC | Sứ Giả Sự Kiện — tiêu đề tên | Tên NPC hiện trên đầu bằng tiếng Việt, nhưng có §l (bold) trên villager ngoài (Thương Nhân/Chưởng Khố) trái chuẩn không bold. | 1 |
| 28 | NPC | Sứ Giả Sự Kiện — khoảng cách tương tác | Đứng sát NPC bấm mới nhận; không có gợi ý 'Bấm phải để nói chuyện' khi nhìn vào NPC. | 0 |
| 29 | NPC | Sứ Giả Sự Kiện — sau khi sửa 95ea547 | Chưa có người chơi nào bấm lại sau khi vá — tôi đã đọc code thấy sửa a[4], nhưng trải nghiệm người chơi thật chưa được chứng minh. | 0 |
| 30 | NPC | Sứ Giả Sự Kiện — thay thế tạm | Nếu NPC chết, tôi phải tự gõ /chetao /cho /chontuong /kynang /dichchuyen — server không có fallback hiển thị ở NPC. | 0 |
| 31 | NPC | Bấm Dịch Chuyển Sứ Giả | Chuột phải vào NPC, server báo lỗi ArrayIndexOutOfBoundsException (log 5 lần 22:38:11, 22:38:21×2, 22:39:52, 22:57:42); không có hộp thoại hay GUI nào mở. | 0 |
| 32 | NPC | Dịch Chuyển Sứ Giả — khung 27 ô | Tôi tưởng bấm là ra 8 lựa chọn (Hướng dẫn/Tu vi/Chiêu/Cõi/Cửa hàng/Rèn/Boss/Discord), nhưng chỉ thấy log đỏ và không có gì xảy ra. | 0 |
| 33 | NPC | Dịch Chuyển Sứ Giả — tiêu đề tên | Tên NPC hiện trên đầu bằng tiếng Việt, nhưng có §l (bold) trên villager ngoài (Thương Nhân/Chưởng Khố) trái chuẩn không bold. | 1 |
| 34 | NPC | Dịch Chuyển Sứ Giả — khoảng cách tương tác | Đứng sát NPC bấm mới nhận; không có gợi ý 'Bấm phải để nói chuyện' khi nhìn vào NPC. | 0 |
| 35 | NPC | Dịch Chuyển Sứ Giả — sau khi sửa 95ea547 | Chưa có người chơi nào bấm lại sau khi vá — tôi đã đọc code thấy sửa a[4], nhưng trải nghiệm người chơi thật chưa được chứng minh. | 0 |
| 36 | NPC | Dịch Chuyển Sứ Giả — thay thế tạm | Nếu NPC chết, tôi phải tự gõ /chetao /cho /chontuong /kynang /dichchuyen — server không có fallback hiển thị ở NPC. | 0 |
| 37 | NPC | Bấm Võ Đường Sư Phụ | Chuột phải vào NPC, server báo lỗi ArrayIndexOutOfBoundsException (log 5 lần 22:38:11, 22:38:21×2, 22:39:52, 22:57:42); không có hộp thoại hay GUI nào mở. | 0 |
| 38 | NPC | Võ Đường Sư Phụ — khung 27 ô | Tôi tưởng bấm là ra 8 lựa chọn (Hướng dẫn/Tu vi/Chiêu/Cõi/Cửa hàng/Rèn/Boss/Discord), nhưng chỉ thấy log đỏ và không có gì xảy ra. | 0 |
| 39 | NPC | Võ Đường Sư Phụ — tiêu đề tên | Tên NPC hiện trên đầu bằng tiếng Việt, nhưng có §l (bold) trên villager ngoài (Thương Nhân/Chưởng Khố) trái chuẩn không bold. | 1 |
| 40 | NPC | Võ Đường Sư Phụ — khoảng cách tương tác | Đứng sát NPC bấm mới nhận; không có gợi ý 'Bấm phải để nói chuyện' khi nhìn vào NPC. | 0 |
| 41 | NPC | Võ Đường Sư Phụ — sau khi sửa 95ea547 | Chưa có người chơi nào bấm lại sau khi vá — tôi đã đọc code thấy sửa a[4], nhưng trải nghiệm người chơi thật chưa được chứng minh. | 0 |
| 42 | NPC | Võ Đường Sư Phụ — thay thế tạm | Nếu NPC chết, tôi phải tự gõ /chetao /cho /chontuong /kynang /dichchuyen — server không có fallback hiển thị ở NPC. | 0 |
| 43 | NPC | Bấm Sứ Giả Discord | Chuột phải vào NPC, server báo lỗi ArrayIndexOutOfBoundsException (log 5 lần 22:38:11, 22:38:21×2, 22:39:52, 22:57:42); không có hộp thoại hay GUI nào mở. | 0 |
| 44 | NPC | Sứ Giả Discord — khung 27 ô | Tôi tưởng bấm là ra 8 lựa chọn (Hướng dẫn/Tu vi/Chiêu/Cõi/Cửa hàng/Rèn/Boss/Discord), nhưng chỉ thấy log đỏ và không có gì xảy ra. | 0 |
| 45 | NPC | Sứ Giả Discord — tiêu đề tên | Tên NPC hiện trên đầu bằng tiếng Việt, nhưng có §l (bold) trên villager ngoài (Thương Nhân/Chưởng Khố) trái chuẩn không bold. | 1 |
| 46 | NPC | Sứ Giả Discord — khoảng cách tương tác | Đứng sát NPC bấm mới nhận; không có gợi ý 'Bấm phải để nói chuyện' khi nhìn vào NPC. | 0 |
| 47 | NPC | Sứ Giả Discord — sau khi sửa 95ea547 | Chưa có người chơi nào bấm lại sau khi vá — tôi đã đọc code thấy sửa a[4], nhưng trải nghiệm người chơi thật chưa được chứng minh. | 0 |
| 48 | NPC | Sứ Giả Discord — thay thế tạm | Nếu NPC chết, tôi phải tự gõ /chetao /cho /chontuong /kynang /dichchuyen — server không có fallback hiển thị ở NPC. | 0 |
| 49 | NPC | Bấm Sơn Thần Hoa Quả | Chuột phải vào NPC, server báo lỗi ArrayIndexOutOfBoundsException (log 5 lần 22:38:11, 22:38:21×2, 22:39:52, 22:57:42); không có hộp thoại hay GUI nào mở. | 0 |
| 50 | NPC | Sơn Thần Hoa Quả — khung 27 ô | Tôi tưởng bấm là ra 8 lựa chọn (Hướng dẫn/Tu vi/Chiêu/Cõi/Cửa hàng/Rèn/Boss/Discord), nhưng chỉ thấy log đỏ và không có gì xảy ra. | 0 |
| 51 | NPC | Sơn Thần Hoa Quả — tiêu đề tên | Tên NPC hiện trên đầu bằng tiếng Việt, nhưng có §l (bold) trên villager ngoài (Thương Nhân/Chưởng Khố) trái chuẩn không bold. | 1 |
| 52 | NPC | Sơn Thần Hoa Quả — khoảng cách tương tác | Đứng sát NPC bấm mới nhận; không có gợi ý 'Bấm phải để nói chuyện' khi nhìn vào NPC. | 0 |
| 53 | NPC | Sơn Thần Hoa Quả — sau khi sửa 95ea547 | Chưa có người chơi nào bấm lại sau khi vá — tôi đã đọc code thấy sửa a[4], nhưng trải nghiệm người chơi thật chưa được chứng minh. | 0 |
| 54 | NPC | Sơn Thần Hoa Quả — thay thế tạm | Nếu NPC chết, tôi phải tự gõ /chetao /cho /chontuong /kynang /dichchuyen — server không có fallback hiển thị ở NPC. | 0 |
| 55 | NPC | Bấm Long Cung Sứ Giả | Chuột phải vào NPC, server báo lỗi ArrayIndexOutOfBoundsException (log 5 lần 22:38:11, 22:38:21×2, 22:39:52, 22:57:42); không có hộp thoại hay GUI nào mở. | 0 |
| 56 | NPC | Long Cung Sứ Giả — khung 27 ô | Tôi tưởng bấm là ra 8 lựa chọn (Hướng dẫn/Tu vi/Chiêu/Cõi/Cửa hàng/Rèn/Boss/Discord), nhưng chỉ thấy log đỏ và không có gì xảy ra. | 0 |
| 57 | NPC | Long Cung Sứ Giả — tiêu đề tên | Tên NPC hiện trên đầu bằng tiếng Việt, nhưng có §l (bold) trên villager ngoài (Thương Nhân/Chưởng Khố) trái chuẩn không bold. | 1 |
| 58 | NPC | Long Cung Sứ Giả — khoảng cách tương tác | Đứng sát NPC bấm mới nhận; không có gợi ý 'Bấm phải để nói chuyện' khi nhìn vào NPC. | 0 |
| 59 | NPC | Long Cung Sứ Giả — sau khi sửa 95ea547 | Chưa có người chơi nào bấm lại sau khi vá — tôi đã đọc code thấy sửa a[4], nhưng trải nghiệm người chơi thật chưa được chứng minh. | 0 |
| 60 | NPC | Long Cung Sứ Giả — thay thế tạm | Nếu NPC chết, tôi phải tự gõ /chetao /cho /chontuong /kynang /dichchuyen — server không có fallback hiển thị ở NPC. | 0 |
| 61 | NPC | Bấm Âm Phủ Phán Quan | Chuột phải vào NPC, server báo lỗi ArrayIndexOutOfBoundsException (log 5 lần 22:38:11, 22:38:21×2, 22:39:52, 22:57:42); không có hộp thoại hay GUI nào mở. | 0 |
| 62 | NPC | Âm Phủ Phán Quan — khung 27 ô | Tôi tưởng bấm là ra 8 lựa chọn (Hướng dẫn/Tu vi/Chiêu/Cõi/Cửa hàng/Rèn/Boss/Discord), nhưng chỉ thấy log đỏ và không có gì xảy ra. | 0 |
| 63 | NPC | Âm Phủ Phán Quan — tiêu đề tên | Tên NPC hiện trên đầu bằng tiếng Việt, nhưng có §l (bold) trên villager ngoài (Thương Nhân/Chưởng Khố) trái chuẩn không bold. | 1 |
| 64 | NPC | Âm Phủ Phán Quan — khoảng cách tương tác | Đứng sát NPC bấm mới nhận; không có gợi ý 'Bấm phải để nói chuyện' khi nhìn vào NPC. | 0 |
| 65 | NPC | Âm Phủ Phán Quan — sau khi sửa 95ea547 | Chưa có người chơi nào bấm lại sau khi vá — tôi đã đọc code thấy sửa a[4], nhưng trải nghiệm người chơi thật chưa được chứng minh. | 0 |
| 66 | NPC | Âm Phủ Phán Quan — thay thế tạm | Nếu NPC chết, tôi phải tự gõ /chetao /cho /chontuong /kynang /dichchuyen — server không có fallback hiển thị ở NPC. | 0 |
| 67 | NPC | Bấm Thiên Đình Tiên Quan | Chuột phải vào NPC, server báo lỗi ArrayIndexOutOfBoundsException (log 5 lần 22:38:11, 22:38:21×2, 22:39:52, 22:57:42); không có hộp thoại hay GUI nào mở. | 0 |
| 68 | NPC | Thiên Đình Tiên Quan — khung 27 ô | Tôi tưởng bấm là ra 8 lựa chọn (Hướng dẫn/Tu vi/Chiêu/Cõi/Cửa hàng/Rèn/Boss/Discord), nhưng chỉ thấy log đỏ và không có gì xảy ra. | 0 |
| 69 | NPC | Thiên Đình Tiên Quan — tiêu đề tên | Tên NPC hiện trên đầu bằng tiếng Việt, nhưng có §l (bold) trên villager ngoài (Thương Nhân/Chưởng Khố) trái chuẩn không bold. | 1 |
| 70 | NPC | Thiên Đình Tiên Quan — khoảng cách tương tác | Đứng sát NPC bấm mới nhận; không có gợi ý 'Bấm phải để nói chuyện' khi nhìn vào NPC. | 0 |
| 71 | NPC | Thiên Đình Tiên Quan — sau khi sửa 95ea547 | Chưa có người chơi nào bấm lại sau khi vá — tôi đã đọc code thấy sửa a[4], nhưng trải nghiệm người chơi thật chưa được chứng minh. | 0 |
| 72 | NPC | Thiên Đình Tiên Quan — thay thế tạm | Nếu NPC chết, tôi phải tự gõ /chetao /cho /chontuong /kynang /dichchuyen — server không có fallback hiển thị ở NPC. | 0 |
| 73 | NPC | Bấm Phật Tử Tây Thiên | Chuột phải vào NPC, server báo lỗi ArrayIndexOutOfBoundsException (log 5 lần 22:38:11, 22:38:21×2, 22:39:52, 22:57:42); không có hộp thoại hay GUI nào mở. | 0 |
| 74 | NPC | Phật Tử Tây Thiên — khung 27 ô | Tôi tưởng bấm là ra 8 lựa chọn (Hướng dẫn/Tu vi/Chiêu/Cõi/Cửa hàng/Rèn/Boss/Discord), nhưng chỉ thấy log đỏ và không có gì xảy ra. | 0 |
| 75 | NPC | Phật Tử Tây Thiên — tiêu đề tên | Tên NPC hiện trên đầu bằng tiếng Việt, nhưng có §l (bold) trên villager ngoài (Thương Nhân/Chưởng Khố) trái chuẩn không bold. | 1 |
| 76 | NPC | Phật Tử Tây Thiên — khoảng cách tương tác | Đứng sát NPC bấm mới nhận; không có gợi ý 'Bấm phải để nói chuyện' khi nhìn vào NPC. | 0 |
| 77 | NPC | Phật Tử Tây Thiên — sau khi sửa 95ea547 | Chưa có người chơi nào bấm lại sau khi vá — tôi đã đọc code thấy sửa a[4], nhưng trải nghiệm người chơi thật chưa được chứng minh. | 0 |
| 78 | NPC | Phật Tử Tây Thiên — thay thế tạm | Nếu NPC chết, tôi phải tự gõ /chetao /cho /chontuong /kynang /dichchuyen — server không có fallback hiển thị ở NPC. | 0 |
| 79 | Lệnh TNTD | Tồn tại lệnh /boss | /boss có trong plugin.yml của module Phong; tôi không thấy lệnh này trên chat/help tiếng Việt khi không phải admin. | 1 |
| 80 | Lệnh TNTD | Usage của /boss | Gõ /boss không tham số không phải lúc nào cũng in hướng dẫn ngắn gọn dễ đọc (nhiều lệnh in dòng dài). | 1 |
| 81 | Lệnh TNTD | Tồn tại lệnh /bot | /bot có trong plugin.yml của module Phong; tôi không thấy lệnh này trên chat/help tiếng Việt khi không phải admin. | 1 |
| 82 | Lệnh TNTD | Usage của /bot | Gõ /bot không tham số không phải lúc nào cũng in hướng dẫn ngắn gọn dễ đọc (nhiều lệnh in dòng dài). | 1 |
| 83 | Lệnh TNTD | Tồn tại lệnh /caidat | /caidat có trong plugin.yml của module Phong; tôi không thấy lệnh này trên chat/help tiếng Việt khi không phải admin. | 1 |
| 84 | Lệnh TNTD | Usage của /caidat | Gõ /caidat không tham số không phải lúc nào cũng in hướng dẫn ngắn gọn dễ đọc (nhiều lệnh in dòng dài). | 1 |
| 85 | Lệnh TNTD | Tồn tại lệnh /chetao | /chetao có trong plugin.yml của module Phong; tôi không thấy lệnh này trên chat/help tiếng Việt khi không phải admin. | 1 |
| 86 | Lệnh TNTD | Usage của /chetao | Gõ /chetao không tham số không phải lúc nào cũng in hướng dẫn ngắn gọn dễ đọc (nhiều lệnh in dòng dài). | 1 |
| 87 | Lệnh TNTD | Tồn tại lệnh /chieu | /chieu có trong plugin.yml của module Phong; tôi không thấy lệnh này trên chat/help tiếng Việt khi không phải admin. | 0 |
| 88 | Lệnh TNTD | Xung đột lệnh /chieu | /chieu bị plugin khác chiếm trước/trùng tên: /help EssentialsX, /pay EssentialsX, /chieu PhongRpg+PhongSkills — tôi gõ ra kết quả không đúng ý TNTD. | 0 |
| 89 | Lệnh TNTD | Tồn tại lệnh /cho | /cho có trong plugin.yml của module Phong; tôi không thấy lệnh này trên chat/help tiếng Việt khi không phải admin. | 1 |
| 90 | Lệnh TNTD | Usage của /cho | Gõ /cho không tham số không phải lúc nào cũng in hướng dẫn ngắn gọn dễ đọc (nhiều lệnh in dòng dài). | 1 |
| 91 | Lệnh TNTD | Tồn tại lệnh /chontuong | /chontuong có trong plugin.yml của module Phong; tôi không thấy lệnh này trên chat/help tiếng Việt khi không phải admin. | 1 |
| 92 | Lệnh TNTD | Usage của /chontuong | Gõ /chontuong không tham số không phải lúc nào cũng in hướng dẫn ngắn gọn dễ đọc (nhiều lệnh in dòng dài). | 1 |
| 93 | Lệnh TNTD | Tồn tại lệnh /cuonghoa | /cuonghoa có trong plugin.yml của module Phong; tôi không thấy lệnh này trên chat/help tiếng Việt khi không phải admin. | 1 |
| 94 | Lệnh TNTD | Usage của /cuonghoa | Gõ /cuonghoa không tham số không phải lúc nào cũng in hướng dẫn ngắn gọn dễ đọc (nhiều lệnh in dòng dài). | 1 |
| 95 | Lệnh TNTD | Tồn tại lệnh /dichchuyen | /dichchuyen có trong plugin.yml của module Phong; tôi không thấy lệnh này trên chat/help tiếng Việt khi không phải admin. | 1 |
| 96 | Lệnh TNTD | Usage của /dichchuyen | Gõ /dichchuyen không tham số không phải lúc nào cũng in hướng dẫn ngắn gọn dễ đọc (nhiều lệnh in dòng dài). | 1 |
| 97 | Lệnh TNTD | Tồn tại lệnh /dotpha | /dotpha có trong plugin.yml của module Phong; tôi không thấy lệnh này trên chat/help tiếng Việt khi không phải admin. | 1 |
| 98 | Lệnh TNTD | Usage của /dotpha | Gõ /dotpha không tham số không phải lúc nào cũng in hướng dẫn ngắn gọn dễ đọc (nhiều lệnh in dòng dài). | 1 |
| 99 | Lệnh TNTD | Tồn tại lệnh /ecoadmin | /ecoadmin có trong plugin.yml của module Phong; tôi không thấy lệnh này trên chat/help tiếng Việt khi không phải admin. | 1 |
| 100 | Lệnh TNTD | Usage của /ecoadmin | Gõ /ecoadmin không tham số không phải lúc nào cũng in hướng dẫn ngắn gọn dễ đọc (nhiều lệnh in dòng dài). | 1 |
| 101 | Lệnh TNTD | Tồn tại lệnh /flag | /flag có trong plugin.yml của module Phong; tôi không thấy lệnh này trên chat/help tiếng Việt khi không phải admin. | 1 |
| 102 | Lệnh TNTD | Usage của /flag | Gõ /flag không tham số không phải lúc nào cũng in hướng dẫn ngắn gọn dễ đọc (nhiều lệnh in dòng dài). | 1 |
| 103 | Lệnh TNTD | Tồn tại lệnh /giaodich | /giaodich có trong plugin.yml của module Phong; tôi không thấy lệnh này trên chat/help tiếng Việt khi không phải admin. | 1 |
| 104 | Lệnh TNTD | Usage của /giaodich | Gõ /giaodich không tham số không phải lúc nào cũng in hướng dẫn ngắn gọn dễ đọc (nhiều lệnh in dòng dài). | 1 |
| 105 | Lệnh TNTD | Tồn tại lệnh /help | /help có trong plugin.yml của module Phong; tôi không thấy lệnh này trên chat/help tiếng Việt khi không phải admin. | 0 |
| 106 | Lệnh TNTD | Xung đột lệnh /help | /help bị plugin khác chiếm trước/trùng tên: /help EssentialsX, /pay EssentialsX, /chieu PhongRpg+PhongSkills — tôi gõ ra kết quả không đúng ý TNTD. | 0 |
| 107 | Lệnh TNTD | Tồn tại lệnh /hoi | /hoi có trong plugin.yml của module Phong; tôi không thấy lệnh này trên chat/help tiếng Việt khi không phải admin. | 1 |
| 108 | Lệnh TNTD | Usage của /hoi | Gõ /hoi không tham số không phải lúc nào cũng in hướng dẫn ngắn gọn dễ đọc (nhiều lệnh in dòng dài). | 1 |
| 109 | Lệnh TNTD | Tồn tại lệnh /hopthu | /hopthu có trong plugin.yml của module Phong; tôi không thấy lệnh này trên chat/help tiếng Việt khi không phải admin. | 1 |
| 110 | Lệnh TNTD | Usage của /hopthu | Gõ /hopthu không tham số không phải lúc nào cũng in hướng dẫn ngắn gọn dễ đọc (nhiều lệnh in dòng dài). | 1 |
| 111 | Lệnh TNTD | Tồn tại lệnh /hoso | /hoso có trong plugin.yml của module Phong; tôi không thấy lệnh này trên chat/help tiếng Việt khi không phải admin. | 1 |
| 112 | Lệnh TNTD | Usage của /hoso | Gõ /hoso không tham số không phải lúc nào cũng in hướng dẫn ngắn gọn dễ đọc (nhiều lệnh in dòng dài). | 1 |
| 113 | Lệnh TNTD | Tồn tại lệnh /khoa | /khoa có trong plugin.yml của module Phong; tôi không thấy lệnh này trên chat/help tiếng Việt khi không phải admin. | 1 |
| 114 | Lệnh TNTD | Usage của /khoa | Gõ /khoa không tham số không phải lúc nào cũng in hướng dẫn ngắn gọn dễ đọc (nhiều lệnh in dòng dài). | 1 |
| 115 | Lệnh TNTD | Tồn tại lệnh /kynang | /kynang có trong plugin.yml của module Phong; tôi không thấy lệnh này trên chat/help tiếng Việt khi không phải admin. | 1 |
| 116 | Lệnh TNTD | Usage của /kynang | Gõ /kynang không tham số không phải lúc nào cũng in hướng dẫn ngắn gọn dễ đọc (nhiều lệnh in dòng dài). | 1 |
| 117 | Lệnh TNTD | Tồn tại lệnh /lienket | /lienket có trong plugin.yml của module Phong; tôi không thấy lệnh này trên chat/help tiếng Việt khi không phải admin. | 1 |
| 118 | Lệnh TNTD | Usage của /lienket | Gõ /lienket không tham số không phải lúc nào cũng in hướng dẫn ngắn gọn dễ đọc (nhiều lệnh in dòng dài). | 1 |
| 119 | Lệnh TNTD | Tồn tại lệnh /menu | /menu có trong plugin.yml của module Phong; tôi không thấy lệnh này trên chat/help tiếng Việt khi không phải admin. | 1 |
| 120 | Lệnh TNTD | Usage của /menu | Gõ /menu không tham số không phải lúc nào cũng in hướng dẫn ngắn gọn dễ đọc (nhiều lệnh in dòng dài). | 1 |
| 121 | Lệnh TNTD | Tồn tại lệnh /nhiemvu | /nhiemvu có trong plugin.yml của module Phong; tôi không thấy lệnh này trên chat/help tiếng Việt khi không phải admin. | 1 |
| 122 | Lệnh TNTD | Usage của /nhiemvu | Gõ /nhiemvu không tham số không phải lúc nào cũng in hướng dẫn ngắn gọn dễ đọc (nhiều lệnh in dòng dài). | 1 |
| 123 | Lệnh TNTD | Tồn tại lệnh /npc | /npc có trong plugin.yml của module Phong; tôi không thấy lệnh này trên chat/help tiếng Việt khi không phải admin. | 1 |
| 124 | Lệnh TNTD | Usage của /npc | Gõ /npc không tham số không phải lúc nào cũng in hướng dẫn ngắn gọn dễ đọc (nhiều lệnh in dòng dài). | 1 |
| 125 | Lệnh TNTD | Tồn tại lệnh /pay | /pay có trong plugin.yml của module Phong; tôi không thấy lệnh này trên chat/help tiếng Việt khi không phải admin. | 0 |
| 126 | Lệnh TNTD | Xung đột lệnh /pay | /pay bị plugin khác chiếm trước/trùng tên: /help EssentialsX, /pay EssentialsX, /chieu PhongRpg+PhongSkills — tôi gõ ra kết quả không đúng ý TNTD. | 0 |
| 127 | Lệnh TNTD | Tồn tại lệnh /phongadmin | /phongadmin có trong plugin.yml của module Phong; tôi không thấy lệnh này trên chat/help tiếng Việt khi không phải admin. | 1 |
| 128 | Lệnh TNTD | Usage của /phongadmin | Gõ /phongadmin không tham số không phải lúc nào cũng in hướng dẫn ngắn gọn dễ đọc (nhiều lệnh in dòng dài). | 1 |
| 129 | Lệnh TNTD | Tồn tại lệnh /shop | /shop có trong plugin.yml của module Phong; tôi không thấy lệnh này trên chat/help tiếng Việt khi không phải admin. | 1 |
| 130 | Lệnh TNTD | Usage của /shop | Gõ /shop không tham số không phải lúc nào cũng in hướng dẫn ngắn gọn dễ đọc (nhiều lệnh in dòng dài). | 1 |
| 131 | Lệnh TNTD | Tồn tại lệnh /sukien | /sukien có trong plugin.yml của module Phong; tôi không thấy lệnh này trên chat/help tiếng Việt khi không phải admin. | 1 |
| 132 | Lệnh TNTD | Usage của /sukien | Gõ /sukien không tham số không phải lúc nào cũng in hướng dẫn ngắn gọn dễ đọc (nhiều lệnh in dòng dài). | 1 |
| 133 | Lệnh TNTD | Tồn tại lệnh /tntd | /tntd có trong plugin.yml của module Phong; tôi không thấy lệnh này trên chat/help tiếng Việt khi không phải admin. | 1 |
| 134 | Lệnh TNTD | Usage của /tntd | Gõ /tntd không tham số không phải lúc nào cũng in hướng dẫn ngắn gọn dễ đọc (nhiều lệnh in dòng dài). | 1 |
| 135 | Lệnh TNTD | Tồn tại lệnh /tntdguard | /tntdguard có trong plugin.yml của module Phong; tôi không thấy lệnh này trên chat/help tiếng Việt khi không phải admin. | 1 |
| 136 | Lệnh TNTD | Usage của /tntdguard | Gõ /tntdguard không tham số không phải lúc nào cũng in hướng dẫn ngắn gọn dễ đọc (nhiều lệnh in dòng dài). | 1 |
| 137 | Lệnh TNTD | Tồn tại lệnh /trogiup | /trogiup có trong plugin.yml của module Phong; tôi không thấy lệnh này trên chat/help tiếng Việt khi không phải admin. | 1 |
| 138 | Lệnh TNTD | Usage của /trogiup | Gõ /trogiup không tham số không phải lúc nào cũng in hướng dẫn ngắn gọn dễ đọc (nhiều lệnh in dòng dài). | 1 |
| 139 | Lệnh TNTD | Tồn tại lệnh /tuvi | /tuvi có trong plugin.yml của module Phong; tôi không thấy lệnh này trên chat/help tiếng Việt khi không phải admin. | 1 |
| 140 | Lệnh TNTD | Usage của /tuvi | Gõ /tuvi không tham số không phải lúc nào cũng in hướng dẫn ngắn gọn dễ đọc (nhiều lệnh in dòng dài). | 1 |
| 141 | Lệnh TNTD | Tồn tại lệnh /uitest | /uitest có trong plugin.yml của module Phong; tôi không thấy lệnh này trên chat/help tiếng Việt khi không phải admin. | 1 |
| 142 | Lệnh TNTD | Usage của /uitest | Gõ /uitest không tham số không phải lúc nào cũng in hướng dẫn ngắn gọn dễ đọc (nhiều lệnh in dòng dài). | 1 |
| 143 | Nguyên liệu | Tôi chưa từng nhặt được DaoTien | Nguyên liệu DaoTien chỉ có trong code/config, không có trong túi tôi sau 22 phút chơi; không thấy hướng dẫn tới điểm thu hoạch. | 0 |
| 144 | Nguyên liệu | Tôi chưa từng nhặt được LinhMoc | Nguyên liệu LinhMoc chỉ có trong code/config, không có trong túi tôi sau 22 phút chơi; không thấy hướng dẫn tới điểm thu hoạch. | 0 |
| 145 | Nguyên liệu | Tôi chưa từng nhặt được HauMao | Nguyên liệu HauMao chỉ có trong code/config, không có trong túi tôi sau 22 phút chơi; không thấy hướng dẫn tới điểm thu hoạch. | 0 |
| 146 | Nguyên liệu | Tôi chưa từng nhặt được ThachNhu | Nguyên liệu ThachNhu chỉ có trong code/config, không có trong túi tôi sau 22 phút chơi; không thấy hướng dẫn tới điểm thu hoạch. | 0 |
| 147 | Nguyên liệu | Tôi chưa từng nhặt được LinhTuyen | Nguyên liệu LinhTuyen chỉ có trong code/config, không có trong túi tôi sau 22 phút chơi; không thấy hướng dẫn tới điểm thu hoạch. | 0 |
| 148 | Nguyên liệu | Tôi chưa từng nhặt được LongLan | Nguyên liệu LongLan chỉ có trong code/config, không có trong túi tôi sau 22 phút chơi; không thấy hướng dẫn tới điểm thu hoạch. | 0 |
| 149 | Nguyên liệu | Tôi chưa từng nhặt được TranChau | Nguyên liệu TranChau chỉ có trong code/config, không có trong túi tôi sau 22 phút chơi; không thấy hướng dẫn tới điểm thu hoạch. | 0 |
| 150 | Nguyên liệu | Tôi chưa từng nhặt được SanHoHuyet | Nguyên liệu SanHoHuyet chỉ có trong code/config, không có trong túi tôi sau 22 phút chơi; không thấy hướng dẫn tới điểm thu hoạch. | 0 |
| 151 | Nguyên liệu | Tôi chưa từng nhặt được HaiTamThiet | Nguyên liệu HaiTamThiet chỉ có trong code/config, không có trong túi tôi sau 22 phút chơi; không thấy hướng dẫn tới điểm thu hoạch. | 0 |
| 152 | Nguyên liệu | Tôi chưa từng nhặt được GiaoTieu | Nguyên liệu GiaoTieu chỉ có trong code/config, không có trong túi tôi sau 22 phút chơi; không thấy hướng dẫn tới điểm thu hoạch. | 0 |
| 153 | Nguyên liệu | Tôi chưa từng nhặt được MinhThiet | Nguyên liệu MinhThiet chỉ có trong code/config, không có trong túi tôi sau 22 phút chơi; không thấy hướng dẫn tới điểm thu hoạch. | 0 |
| 154 | Nguyên liệu | Tôi chưa từng nhặt được HonHoa | Nguyên liệu HonHoa chỉ có trong code/config, không có trong túi tôi sau 22 phút chơi; không thấy hướng dẫn tới điểm thu hoạch. | 0 |
| 155 | Nguyên liệu | Tôi chưa từng nhặt được BiNganHoa | Nguyên liệu BiNganHoa chỉ có trong code/config, không có trong túi tôi sau 22 phút chơi; không thấy hướng dẫn tới điểm thu hoạch. | 0 |
| 156 | Nguyên liệu | Tôi chưa từng nhặt được UMinhThach | Nguyên liệu UMinhThach chỉ có trong code/config, không có trong túi tôi sau 22 phút chơi; không thấy hướng dẫn tới điểm thu hoạch. | 0 |
| 157 | Nguyên liệu | Tôi chưa từng nhặt được VongXuyenThuy | Nguyên liệu VongXuyenThuy chỉ có trong code/config, không có trong túi tôi sau 22 phút chơi; không thấy hướng dẫn tới điểm thu hoạch. | 0 |
| 158 | Nguyên liệu | Tôi chưa từng nhặt được TinhThanSa | Nguyên liệu TinhThanSa chỉ có trong code/config, không có trong túi tôi sau 22 phút chơi; không thấy hướng dẫn tới điểm thu hoạch. | 0 |
| 159 | Nguyên liệu | Tôi chưa từng nhặt được VanCam | Nguyên liệu VanCam chỉ có trong code/config, không có trong túi tôi sau 22 phút chơi; không thấy hướng dẫn tới điểm thu hoạch. | 0 |
| 160 | Nguyên liệu | Tôi chưa từng nhặt được LoiTinh | Nguyên liệu LoiTinh chỉ có trong code/config, không có trong túi tôi sau 22 phút chơi; không thấy hướng dẫn tới điểm thu hoạch. | 0 |
| 161 | Nguyên liệu | Tôi chưa từng nhặt được TienNgoc | Nguyên liệu TienNgoc chỉ có trong code/config, không có trong túi tôi sau 22 phút chơi; không thấy hướng dẫn tới điểm thu hoạch. | 0 |
| 162 | Nguyên liệu | Tôi chưa từng nhặt được CuuThienThiet | Nguyên liệu CuuThienThiet chỉ có trong code/config, không có trong túi tôi sau 22 phút chơi; không thấy hướng dẫn tới điểm thu hoạch. | 0 |
| 163 | Nguyên liệu | Tôi chưa từng nhặt được BoDeTu | Nguyên liệu BoDeTu chỉ có trong code/config, không có trong túi tôi sau 22 phút chơi; không thấy hướng dẫn tới điểm thu hoạch. | 0 |
| 164 | Nguyên liệu | Tôi chưa từng nhặt được KimLienTu | Nguyên liệu KimLienTu chỉ có trong code/config, không có trong túi tôi sau 22 phút chơi; không thấy hướng dẫn tới điểm thu hoạch. | 0 |
| 165 | Nguyên liệu | Tôi chưa từng nhặt được XaLoi | Nguyên liệu XaLoi chỉ có trong code/config, không có trong túi tôi sau 22 phút chơi; không thấy hướng dẫn tới điểm thu hoạch. | 0 |
| 166 | Nguyên liệu | Tôi chưa từng nhặt được PhanDiep | Nguyên liệu PhanDiep chỉ có trong code/config, không có trong túi tôi sau 22 phút chơi; không thấy hướng dẫn tới điểm thu hoạch. | 0 |
| 167 | Nguyên liệu | Tôi chưa từng nhặt được PhatQuangSa | Nguyên liệu PhatQuangSa chỉ có trong code/config, không có trong túi tôi sau 22 phút chơi; không thấy hướng dẫn tới điểm thu hoạch. | 0 |
| 168 | Nguyên liệu | Tôi chưa từng nhặt được YeuDan | Nguyên liệu YeuDan chỉ có trong code/config, không có trong túi tôi sau 22 phút chơi; không thấy hướng dẫn tới điểm thu hoạch. | 0 |
| 169 | Nguyên liệu | Tôi chưa từng nhặt được ChanKinhTanPhien | Nguyên liệu ChanKinhTanPhien chỉ có trong code/config, không có trong túi tôi sau 22 phút chơi; không thấy hướng dẫn tới điểm thu hoạch. | 0 |
| 170 | Tướng | Tôi xem Tôn Ngộ Không | Trong bảng chọn tướng có Tôn Ngộ Không; tôi chưa đổi được tướng trong phiên hoặc không nhận ra đã đổi — DB vẫn ghi Đường Tam Tạng. | 0 |
| 171 | Tướng | Tôi xem Trư Bát Giới | Trong bảng chọn tướng có Trư Bát Giới; tôi chưa đổi được tướng trong phiên hoặc không nhận ra đã đổi — DB vẫn ghi Đường Tam Tạng. | 0 |
| 172 | Tướng | Tôi xem Thái Thượng Lão Quân | Trong bảng chọn tướng có Thái Thượng Lão Quân; tôi chưa đổi được tướng trong phiên hoặc không nhận ra đã đổi — DB vẫn ghi Đường Tam Tạng. | 0 |
| 173 | Tướng | Tôi xem Dương Ngọc Hoàn | Trong bảng chọn tướng có Dương Ngọc Hoàn; tôi chưa đổi được tướng trong phiên hoặc không nhận ra đã đổi — DB vẫn ghi Đường Tam Tạng. | 0 |
| 174 | Tướng | Tôi xem Phi Thiên | Trong bảng chọn tướng có Phi Thiên; tôi chưa đổi được tướng trong phiên hoặc không nhận ra đã đổi — DB vẫn ghi Đường Tam Tạng. | 0 |
| 175 | Tướng | Tôi xem Hàng Ma | Trong bảng chọn tướng có Hàng Ma; tôi chưa đổi được tướng trong phiên hoặc không nhận ra đã đổi — DB vẫn ghi Đường Tam Tạng. | 0 |
| 176 | Tướng | Tôi xem Như Lai | Trong bảng chọn tướng có Như Lai; tôi chưa đổi được tướng trong phiên hoặc không nhận ra đã đổi — DB vẫn ghi Đường Tam Tạng. | 0 |
| 177 | Tướng | Tôi xem Bạch Cốt Phu Nhân | Trong bảng chọn tướng có Bạch Cốt Phu Nhân; tôi chưa đổi được tướng trong phiên hoặc không nhận ra đã đổi — DB vẫn ghi Đường Tam Tạng. | 0 |
| 178 | Tướng | Tôi xem Lục Nhĩ Mĩ Hầu | Trong bảng chọn tướng có Lục Nhĩ Mĩ Hầu; tôi chưa đổi được tướng trong phiên hoặc không nhận ra đã đổi — DB vẫn ghi Đường Tam Tạng. | 0 |
| 179 | Tướng | Tôi xem Đường Tam Tạng | Trong bảng chọn tướng có Đường Tam Tạng; tôi chưa đổi được tướng trong phiên hoặc không nhận ra đã đổi — DB vẫn ghi Đường Tam Tạng. | 0 |
| 180 | Công thức | Công thức Tinh Đan | Bảng chế tạo có Tinh Đan nhưng tôi không có nguyên liệu nên bấm vào chỉ báo 'Thiếu nguyên liệu' — không có hướng dẫn lấy nguyên liệu ở đâu. | 0 |
| 181 | Công thức | Công thức Chỉ Tôn Đan | Bảng chế tạo có Chỉ Tôn Đan nhưng tôi không có nguyên liệu nên bấm vào chỉ báo 'Thiếu nguyên liệu' — không có hướng dẫn lấy nguyên liệu ở đâu. | 0 |
| 182 | Công thức | Công thức Linh Phù | Bảng chế tạo có Linh Phù nhưng tôi không có nguyên liệu nên bấm vào chỉ báo 'Thiếu nguyên liệu' — không có hướng dẫn lấy nguyên liệu ở đâu. | 0 |
| 183 | Công thức | Công thức Khai Linh Ấn | Bảng chế tạo có Khai Linh Ấn nhưng tôi không có nguyên liệu nên bấm vào chỉ báo 'Thiếu nguyên liệu' — không có hướng dẫn lấy nguyên liệu ở đâu. | 0 |
| 184 | Công thức | Công thức Tăng Tu Vi Đan | Bảng chế tạo có Tăng Tu Vi Đan nhưng tôi không có nguyên liệu nên bấm vào chỉ báo 'Thiếu nguyên liệu' — không có hướng dẫn lấy nguyên liệu ở đâu. | 0 |
| 185 | Công thức | Công thức Tinh Thiết Tăng Tu Đan | Bảng chế tạo có Tinh Thiết Tăng Tu Đan nhưng tôi không có nguyên liệu nên bấm vào chỉ báo 'Thiếu nguyên liệu' — không có hướng dẫn lấy nguyên liệu ở đâu. | 0 |
| 186 | Công thức | Công thức Cửu Chuyển Hoàn Đan | Bảng chế tạo có Cửu Chuyển Hoàn Đan nhưng tôi không có nguyên liệu nên bấm vào chỉ báo 'Thiếu nguyên liệu' — không có hướng dẫn lấy nguyên liệu ở đâu. | 0 |
| 187 | Công thức | Công thức Yêu Đan Tinh Luyện | Bảng chế tạo có Yêu Đan Tinh Luyện nhưng tôi không có nguyên liệu nên bấm vào chỉ báo 'Thiếu nguyên liệu' — không có hướng dẫn lấy nguyên liệu ở đâu. | 0 |
| 188 | Shop | Mặt hàng APPLE (mua 20 LT) | Trong /shop tôi thấy APPLE; tôi đã mua thật (có dòng ledger) — giao diện bán/mua khó hiểu vì không có dòng hướng dẫn chuột trái/phải nổi bật. | 1 |
| 189 | Shop | Mặt hàng BREAD (mua 30 LT) | Trong /shop tôi thấy BREAD; tôi đã mua thật (có dòng ledger) — giao diện bán/mua khó hiểu vì không có dòng hướng dẫn chuột trái/phải nổi bật. | 1 |
| 190 | Shop | Mặt hàng WHEAT (mua 10 LT) | Trong /shop tôi thấy WHEAT; tôi đã mua thật (có dòng ledger) — giao diện bán/mua khó hiểu vì không có dòng hướng dẫn chuột trái/phải nổi bật. | 1 |
| 191 | Shop | Mặt hàng IRON_INGOT (chưa mua) | Trong /shop tôi thấy IRON_INGOT; tôi đã mua thật (có dòng ledger) — giao diện bán/mua khó hiểu vì không có dòng hướng dẫn chuột trái/phải nổi bật. | 0 |
| 192 | Shop | Mặt hàng GOLD_INGOT (chưa thử) | Trong /shop tôi thấy GOLD_INGOT; tôi chưa mua vì giá cao — giao diện bán/mua khó hiểu vì không có dòng hướng dẫn chuột trái/phải nổi bật. | 0 |
| 193 | Shop | Mặt hàng DIAMOND (chưa thử) | Trong /shop tôi thấy DIAMOND; tôi chưa mua vì giá cao — giao diện bán/mua khó hiểu vì không có dòng hướng dẫn chuột trái/phải nổi bật. | 0 |
| 194 | Boss | Boss Hỗn Thế Ma Vương 20:00 | Tôi chơi lúc 22:37–23:00 nên không gặp boss Hỗn Thế Ma Vương; không có thông báo nào nhắc sự kiện trên chat. | 0 |
| 195 | Boss | Boss Đà Long 20:00 | Tôi chơi lúc 22:37–23:00 nên không gặp boss Đà Long; không có thông báo nào nhắc sự kiện trên chat. | 0 |
| 196 | Boss | Boss Hắc Bạch Vô Thường 20:00 | Tôi chơi lúc 22:37–23:00 nên không gặp boss Hắc Bạch Vô Thường; không có thông báo nào nhắc sự kiện trên chat. | 0 |
| 197 | Boss | Boss Cự Linh Thần 20:00 | Tôi chơi lúc 22:37–23:00 nên không gặp boss Cự Linh Thần; không có thông báo nào nhắc sự kiện trên chat. | 0 |
| 198 | Boss | Boss Đại Bằng Kim Sí Điểu 20:00 | Tôi chơi lúc 22:37–23:00 nên không gặp boss Đại Bằng Kim Sí Điểu; không có thông báo nào nhắc sự kiện trên chat. | 0 |
| 199 | Cõi | Đi tới Trung Tâm | Tôi không dịch chuyển tới Trung Tâm trong phiên; chỉ thấy tên cõi trong config, không có bản đồ/biển chỉ đường. | 0 |
| 200 | Cõi | Đi tới Hoa Quả Sơn | Tôi không dịch chuyển tới Hoa Quả Sơn trong phiên; chỉ thấy tên cõi trong config, không có bản đồ/biển chỉ đường. | 0 |
| 201 | Cõi | Đi tới Long Cung | Tôi không dịch chuyển tới Long Cung trong phiên; chỉ thấy tên cõi trong config, không có bản đồ/biển chỉ đường. | 0 |
| 202 | Cõi | Đi tới Địa Phủ | Tôi không dịch chuyển tới Địa Phủ trong phiên; chỉ thấy tên cõi trong config, không có bản đồ/biển chỉ đường. | 0 |
| 203 | Cõi | Đi tới Thiên Đình | Tôi không dịch chuyển tới Thiên Đình trong phiên; chỉ thấy tên cõi trong config, không có bản đồ/biển chỉ đường. | 0 |
| 204 | Cõi | Đi tới Tây Thiên | Tôi không dịch chuyển tới Tây Thiên trong phiên; chỉ thấy tên cõi trong config, không có bản đồ/biển chỉ đường. | 0 |
| 205 | Sự kiện | Sự kiện Boss Lịch Nhà | Lịch sự kiện có Boss Lịch Nhà; tôi không thấy thông báo nào trong 22 phút chơi — tính năng như ẩn. | 0 |
| 206 | Sự kiện | Sự kiện Đấu Trường Bình Đẳng | Lịch sự kiện có Đấu Trường Bình Đẳng; tôi không thấy thông báo nào trong 22 phút chơi — tính năng như ẩn. | 0 |
| 207 | Sự kiện | Sự kiện Boss Hoa Quả Sơn | Lịch sự kiện có Boss Hoa Quả Sơn; tôi không thấy thông báo nào trong 22 phút chơi — tính năng như ẩn. | 0 |
| 208 | Sự kiện | Sự kiện Cuối Tuần ×2 XP | Lịch sự kiện có Cuối Tuần ×2 XP; tôi không thấy thông báo nào trong 22 phút chơi — tính năng như ẩn. | 0 |
| 209 | Sự kiện | Sự kiện Đại Chiến Boss Chủ Nhật | Lịch sự kiện có Đại Chiến Boss Chủ Nhật; tôi không thấy thông báo nào trong 22 phút chơi — tính năng như ẩn. | 0 |
| 210 | Plugin nền tảng | AuraSkills-2.4.2.jar chạy song song | AuraSkills-2.4.2.jar là plugin ngoài; nhiều plugin ngoài chiếm lệnh (/help, /pay, /spawnmob) khiến trải nghiệm TNTD bị rối. | 1 |
| 211 | Plugin | AuraSkills-2.4.2.jar — tương tác người chơi | Tôi không thấy lỗi trực tiếp từ AuraSkills-2.4.2.jar trong log, nhưng cũng không thấy lợi ích rõ ràng khi chơi 22 phút. | 1 |
| 212 | Plugin nền tảng | AuthMe-6.1.0-Spigot-1.21.jar chạy song song | AuthMe-6.1.0-Spigot-1.21.jar là plugin ngoài; nhiều plugin ngoài chiếm lệnh (/help, /pay, /spawnmob) khiến trải nghiệm TNTD bị rối. | 1 |
| 213 | Plugin | AuthMe-6.1.0-Spigot-1.21.jar — tương tác người chơi | Tôi không thấy lỗi trực tiếp từ AuthMe-6.1.0-Spigot-1.21.jar trong log, nhưng cũng không thấy lợi ích rõ ràng khi chơi 22 phút. | 1 |
| 214 | Plugin nền tảng | CoreProtect-CE-25.0.jar chạy song song | CoreProtect-CE-25.0.jar là plugin ngoài; nhiều plugin ngoài chiếm lệnh (/help, /pay, /spawnmob) khiến trải nghiệm TNTD bị rối. | 1 |
| 215 | Plugin | CoreProtect-CE-25.0.jar — tương tác người chơi | Tôi không thấy lỗi trực tiếp từ CoreProtect-CE-25.0.jar trong log, nhưng cũng không thấy lợi ích rõ ràng khi chơi 22 phút. | 1 |
| 216 | Plugin nền tảng | EssentialsX-2.22.1.jar chạy song song | EssentialsX-2.22.1.jar là plugin ngoài; nhiều plugin ngoài chiếm lệnh (/help, /pay, /spawnmob) khiến trải nghiệm TNTD bị rối. | 1 |
| 217 | Plugin | EssentialsX-2.22.1.jar — tương tác người chơi | Tôi không thấy lỗi trực tiếp từ EssentialsX-2.22.1.jar trong log, nhưng cũng không thấy lợi ích rõ ràng khi chơi 22 phút. | 1 |
| 218 | Plugin nền tảng | EssentialsXChat-2.22.1.jar chạy song song | EssentialsXChat-2.22.1.jar là plugin ngoài; nhiều plugin ngoài chiếm lệnh (/help, /pay, /spawnmob) khiến trải nghiệm TNTD bị rối. | 1 |
| 219 | Plugin | EssentialsXChat-2.22.1.jar — tương tác người chơi | Tôi không thấy lỗi trực tiếp từ EssentialsXChat-2.22.1.jar trong log, nhưng cũng không thấy lợi ích rõ ràng khi chơi 22 phút. | 1 |
| 220 | Plugin nền tảng | GravesX-2026.4.9.3.jar chạy song song | GravesX-2026.4.9.3.jar là plugin ngoài; nhiều plugin ngoài chiếm lệnh (/help, /pay, /spawnmob) khiến trải nghiệm TNTD bị rối. | 1 |
| 221 | Plugin | GravesX-2026.4.9.3.jar — tương tác người chơi | Tôi không thấy lỗi trực tiếp từ GravesX-2026.4.9.3.jar trong log, nhưng cũng không thấy lợi ích rõ ràng khi chơi 22 phút. | 1 |
| 222 | Plugin nền tảng | GriefPrevention.jar chạy song song | GriefPrevention.jar là plugin ngoài; nhiều plugin ngoài chiếm lệnh (/help, /pay, /spawnmob) khiến trải nghiệm TNTD bị rối. | 1 |
| 223 | Plugin | GriefPrevention.jar — tương tác người chơi | Tôi không thấy lỗi trực tiếp từ GriefPrevention.jar trong log, nhưng cũng không thấy lợi ích rõ ràng khi chơi 22 phút. | 1 |
| 224 | Plugin nền tảng | ItemEdit-4.0.2.jar chạy song song | ItemEdit-4.0.2.jar là plugin ngoài; nhiều plugin ngoài chiếm lệnh (/help, /pay, /spawnmob) khiến trải nghiệm TNTD bị rối. | 1 |
| 225 | Plugin | ItemEdit-4.0.2.jar — tương tác người chơi | Tôi không thấy lỗi trực tiếp từ ItemEdit-4.0.2.jar trong log, nhưng cũng không thấy lợi ích rõ ràng khi chơi 22 phút. | 1 |
| 226 | Plugin nền tảng | LanBroadcasterPaper-2.4.0.jar chạy song song | LanBroadcasterPaper-2.4.0.jar là plugin ngoài; nhiều plugin ngoài chiếm lệnh (/help, /pay, /spawnmob) khiến trải nghiệm TNTD bị rối. | 1 |
| 227 | Plugin | LanBroadcasterPaper-2.4.0.jar — tương tác người chơi | Tôi không thấy lỗi trực tiếp từ LanBroadcasterPaper-2.4.0.jar trong log, nhưng cũng không thấy lợi ích rõ ràng khi chơi 22 phút. | 1 |
| 228 | Plugin nền tảng | LuckPerms-Bukkit-5.5.95.jar chạy song song | LuckPerms-Bukkit-5.5.95.jar là plugin ngoài; nhiều plugin ngoài chiếm lệnh (/help, /pay, /spawnmob) khiến trải nghiệm TNTD bị rối. | 1 |
| 229 | Plugin | LuckPerms-Bukkit-5.5.95.jar — tương tác người chơi | Tôi không thấy lỗi trực tiếp từ LuckPerms-Bukkit-5.5.95.jar trong log, nhưng cũng không thấy lợi ích rõ ràng khi chơi 22 phút. | 1 |
| 230 | Plugin nền tảng | MythicMobs-5.14.0.jar chạy song song | MythicMobs-5.14.0.jar là plugin ngoài; nhiều plugin ngoài chiếm lệnh (/help, /pay, /spawnmob) khiến trải nghiệm TNTD bị rối. | 1 |
| 231 | Plugin | MythicMobs-5.14.0.jar — tương tác người chơi | Tôi không thấy lỗi trực tiếp từ MythicMobs-5.14.0.jar trong log, nhưng cũng không thấy lợi ích rõ ràng khi chơi 22 phút. | 1 |
| 232 | Plugin Phong | PhongBoss-1.0.0.jar nạp lúc boot | PhongBoss-1.0.0.jar bật mà không báo lỗi đỏ, nhưng tôi không thấy nó hiện diện rõ trong trải nghiệm đầu tiên. | 1 |
| 233 | Plugin | PhongBoss-1.0.0.jar — tương tác người chơi | Tôi không thấy lỗi trực tiếp từ PhongBoss-1.0.0.jar trong log, nhưng cũng không thấy lợi ích rõ ràng khi chơi 22 phút. | 1 |
| 234 | Plugin Phong | PhongBot-1.0.0.jar nạp lúc boot | PhongBot-1.0.0.jar bật mà không báo lỗi đỏ, nhưng tôi không thấy nó hiện diện rõ trong trải nghiệm đầu tiên. | 1 |
| 235 | Plugin | PhongBot-1.0.0.jar — tương tác người chơi | Tôi không thấy lỗi trực tiếp từ PhongBot-1.0.0.jar trong log, nhưng cũng không thấy lợi ích rõ ràng khi chơi 22 phút. | 1 |
| 236 | Plugin Phong | PhongCore-2.0.0.jar nạp lúc boot | PhongCore-2.0.0.jar bật mà không báo lỗi đỏ, nhưng tôi không thấy nó hiện diện rõ trong trải nghiệm đầu tiên. | 1 |
| 237 | Plugin | PhongCore-2.0.0.jar — tương tác người chơi | Tôi không thấy lỗi trực tiếp từ PhongCore-2.0.0.jar trong log, nhưng cũng không thấy lợi ích rõ ràng khi chơi 22 phút. | 1 |
| 238 | Plugin Phong | PhongCraft-1.0.0.jar nạp lúc boot | PhongCraft-1.0.0.jar bật mà không báo lỗi đỏ, nhưng tôi không thấy nó hiện diện rõ trong trải nghiệm đầu tiên. | 1 |
| 239 | Plugin | PhongCraft-1.0.0.jar — tương tác người chơi | Tôi không thấy lỗi trực tiếp từ PhongCraft-1.0.0.jar trong log, nhưng cũng không thấy lợi ích rõ ràng khi chơi 22 phút. | 1 |
| 240 | Plugin Phong | PhongEconomy-1.0.0.jar nạp lúc boot | PhongEconomy-1.0.0.jar bật mà không báo lỗi đỏ, nhưng tôi không thấy nó hiện diện rõ trong trải nghiệm đầu tiên. | 1 |
| 241 | Plugin | PhongEconomy-1.0.0.jar — tương tác người chơi | Tôi không thấy lỗi trực tiếp từ PhongEconomy-1.0.0.jar trong log, nhưng cũng không thấy lợi ích rõ ràng khi chơi 22 phút. | 1 |
| 242 | Plugin Phong | PhongGuard-2.0.0.jar nạp lúc boot | PhongGuard-2.0.0.jar bật mà không báo lỗi đỏ, nhưng tôi không thấy nó hiện diện rõ trong trải nghiệm đầu tiên. | 1 |
| 243 | Plugin | PhongGuard-2.0.0.jar — tương tác người chơi | Tôi không thấy lỗi trực tiếp từ PhongGuard-2.0.0.jar trong log, nhưng cũng không thấy lợi ích rõ ràng khi chơi 22 phút. | 1 |
| 244 | Plugin Phong | PhongNpc-1.0.0.jar nạp lúc boot | PhongNpc-1.0.0.jar bật mà không báo lỗi đỏ, nhưng tôi không thấy nó hiện diện rõ trong trải nghiệm đầu tiên. | 1 |
| 245 | Plugin | PhongNpc-1.0.0.jar — tương tác người chơi | Tôi không thấy lỗi trực tiếp từ PhongNpc-1.0.0.jar trong log, nhưng cũng không thấy lợi ích rõ ràng khi chơi 22 phút. | 1 |
| 246 | Plugin Phong | PhongOps-1.0.0.jar nạp lúc boot | PhongOps-1.0.0.jar bật mà không báo lỗi đỏ, nhưng tôi không thấy nó hiện diện rõ trong trải nghiệm đầu tiên. | 1 |
| 247 | Plugin | PhongOps-1.0.0.jar — tương tác người chơi | Tôi không thấy lỗi trực tiếp từ PhongOps-1.0.0.jar trong log, nhưng cũng không thấy lợi ích rõ ràng khi chơi 22 phút. | 1 |
| 248 | Plugin Phong | PhongRpg-2.0.0.jar nạp lúc boot | PhongRpg-2.0.0.jar bật mà không báo lỗi đỏ, nhưng tôi không thấy nó hiện diện rõ trong trải nghiệm đầu tiên. | 1 |
| 249 | Plugin | PhongRpg-2.0.0.jar — tương tác người chơi | Tôi không thấy lỗi trực tiếp từ PhongRpg-2.0.0.jar trong log, nhưng cũng không thấy lợi ích rõ ràng khi chơi 22 phút. | 1 |
| 250 | Plugin Phong | PhongSkills-1.0.0.jar nạp lúc boot | PhongSkills-1.0.0.jar bật mà không báo lỗi đỏ, nhưng tôi không thấy nó hiện diện rõ trong trải nghiệm đầu tiên. | 1 |
| 251 | Plugin | PhongSkills-1.0.0.jar — tương tác người chơi | Tôi không thấy lỗi trực tiếp từ PhongSkills-1.0.0.jar trong log, nhưng cũng không thấy lợi ích rõ ràng khi chơi 22 phút. | 1 |
| 252 | Plugin Phong | PhongWorld-1.0.0.jar nạp lúc boot | PhongWorld-1.0.0.jar bật mà không báo lỗi đỏ, nhưng tôi không thấy nó hiện diện rõ trong trải nghiệm đầu tiên. | 1 |
| 253 | Plugin | PhongWorld-1.0.0.jar — tương tác người chơi | Tôi không thấy lỗi trực tiếp từ PhongWorld-1.0.0.jar trong log, nhưng cũng không thấy lợi ích rõ ràng khi chơi 22 phút. | 1 |
| 254 | Plugin nền tảng | PlaceholderAPI-2.12.3.jar chạy song song | PlaceholderAPI-2.12.3.jar là plugin ngoài; nhiều plugin ngoài chiếm lệnh (/help, /pay, /spawnmob) khiến trải nghiệm TNTD bị rối. | 1 |
| 255 | Plugin | PlaceholderAPI-2.12.3.jar — tương tác người chơi | Tôi không thấy lỗi trực tiếp từ PlaceholderAPI-2.12.3.jar trong log, nhưng cũng không thấy lợi ích rõ ràng khi chơi 22 phút. | 1 |
| 256 | Plugin nền tảng | Quests-5.3.2.jar chạy song song | Quests-5.3.2.jar là plugin ngoài; nhiều plugin ngoài chiếm lệnh (/help, /pay, /spawnmob) khiến trải nghiệm TNTD bị rối. | 1 |
| 257 | Plugin | Quests-5.3.2.jar — tương tác người chơi | Tôi không thấy lỗi trực tiếp từ Quests-5.3.2.jar trong log, nhưng cũng không thấy lợi ích rõ ràng khi chơi 22 phút. | 1 |
| 258 | Plugin nền tảng | TimberReplant-1.2.jar chạy song song | TimberReplant-1.2.jar là plugin ngoài; nhiều plugin ngoài chiếm lệnh (/help, /pay, /spawnmob) khiến trải nghiệm TNTD bị rối. | 1 |
| 259 | Plugin | TimberReplant-1.2.jar — tương tác người chơi | Tôi không thấy lỗi trực tiếp từ TimberReplant-1.2.jar trong log, nhưng cũng không thấy lợi ích rõ ràng khi chơi 22 phút. | 1 |
| 260 | Plugin nền tảng | VaultUnlocked-2.21.1.jar chạy song song | VaultUnlocked-2.21.1.jar là plugin ngoài; nhiều plugin ngoài chiếm lệnh (/help, /pay, /spawnmob) khiến trải nghiệm TNTD bị rối. | 1 |
| 261 | Plugin | VaultUnlocked-2.21.1.jar — tương tác người chơi | Tôi không thấy lỗi trực tiếp từ VaultUnlocked-2.21.1.jar trong log, nhưng cũng không thấy lợi ích rõ ràng khi chơi 22 phút. | 1 |
| 262 | Plugin nền tảng | bettermodel-3.9.0-SNAPSHOT-564-paper.jar chạy song song | bettermodel-3.9.0-SNAPSHOT-564-paper.jar là plugin ngoài; nhiều plugin ngoài chiếm lệnh (/help, /pay, /spawnmob) khiến trải nghiệm TNTD bị rối. | 1 |
| 263 | Plugin | bettermodel-3.9.0-SNAPSHOT-564-paper.jar — tương tác người chơi | Tôi không thấy lỗi trực tiếp từ bettermodel-3.9.0-SNAPSHOT-564-paper.jar trong log, nhưng cũng không thấy lợi ích rõ ràng khi chơi 22 phút. | 1 |
| 264 | Plugin nền tảng | bluemap-5.16-spigot.jar chạy song song | bluemap-5.16-spigot.jar là plugin ngoài; nhiều plugin ngoài chiếm lệnh (/help, /pay, /spawnmob) khiến trải nghiệm TNTD bị rối. | 1 |
| 265 | Plugin | bluemap-5.16-spigot.jar — tương tác người chơi | Tôi không thấy lỗi trực tiếp từ bluemap-5.16-spigot.jar trong log, nhưng cũng không thấy lợi ích rõ ràng khi chơi 22 phút. | 1 |
| 266 | Plugin nền tảng | grimac-bukkit-2.3.75-71a1e59.jar chạy song song | grimac-bukkit-2.3.75-71a1e59.jar là plugin ngoài; nhiều plugin ngoài chiếm lệnh (/help, /pay, /spawnmob) khiến trải nghiệm TNTD bị rối. | 1 |
| 267 | Plugin | grimac-bukkit-2.3.75-71a1e59.jar — tương tác người chơi | Tôi không thấy lỗi trực tiếp từ grimac-bukkit-2.3.75-71a1e59.jar trong log, nhưng cũng không thấy lợi ích rõ ràng khi chơi 22 phút. | 1 |
| 268 | Plugin nền tảng | veinminer-paper-2.14.1+1.21.11.jar chạy song song | veinminer-paper-2.14.1+1.21.11.jar là plugin ngoài; nhiều plugin ngoài chiếm lệnh (/help, /pay, /spawnmob) khiến trải nghiệm TNTD bị rối. | 1 |
| 269 | Plugin | veinminer-paper-2.14.1+1.21.11.jar — tương tác người chơi | Tôi không thấy lỗi trực tiếp từ veinminer-paper-2.14.1+1.21.11.jar trong log, nhưng cũng không thấy lợi ích rõ ràng khi chơi 22 phút. | 1 |
| 270 | Plugin nền tảng | worldedit-bukkit-7.4.7-beta-01.jar chạy song song | worldedit-bukkit-7.4.7-beta-01.jar là plugin ngoài; nhiều plugin ngoài chiếm lệnh (/help, /pay, /spawnmob) khiến trải nghiệm TNTD bị rối. | 1 |
| 271 | Plugin | worldedit-bukkit-7.4.7-beta-01.jar — tương tác người chơi | Tôi không thấy lỗi trực tiếp từ worldedit-bukkit-7.4.7-beta-01.jar trong log, nhưng cũng không thấy lợi ích rõ ràng khi chơi 22 phút. | 1 |
| 272 | Plugin nền tảng | worldguard-bukkit-7.0.17.jar chạy song song | worldguard-bukkit-7.0.17.jar là plugin ngoài; nhiều plugin ngoài chiếm lệnh (/help, /pay, /spawnmob) khiến trải nghiệm TNTD bị rối. | 1 |
| 273 | Plugin | worldguard-bukkit-7.0.17.jar — tương tác người chơi | Tôi không thấy lỗi trực tiếp từ worldguard-bukkit-7.0.17.jar trong log, nhưng cũng không thấy lợi ích rõ ràng khi chơi 22 phút. | 1 |
| 274 | Kiểm thử tự động | Suite vn.tntd.boss.BossHpLogicTest (3 test PASS) | Tôi là người chơi, tôi không thấy vn.tntd.boss.BossHpLogicTest chạy; nó chỉ chứng minh logic trên máy chứ chưa chứng minh trong game với client 1.21.11. | 0 |
| 275 | Kiểm thử tự động | Suite vn.tntd.boss.BossMathTest (5 test PASS) | Tôi là người chơi, tôi không thấy vn.tntd.boss.BossMathTest chạy; nó chỉ chứng minh logic trên máy chứ chưa chứng minh trong game với client 1.21.11. | 0 |
| 276 | Kiểm thử tự động | Suite vn.tntd.bot.AdvancedAiLogicTest (3 test PASS) | Tôi là người chơi, tôi không thấy vn.tntd.bot.AdvancedAiLogicTest chạy; nó chỉ chứng minh logic trên máy chứ chưa chứng minh trong game với client 1.21.11. | 0 |
| 277 | Kiểm thử tự động | Suite vn.tntd.bot.AiSafetyHardeningTest (3 test PASS) | Tôi là người chơi, tôi không thấy vn.tntd.bot.AiSafetyHardeningTest chạy; nó chỉ chứng minh logic trên máy chứ chưa chứng minh trong game với client 1.21.11. | 0 |
| 278 | Kiểm thử tự động | Suite vn.tntd.bot.AiSafetyLogicTest (6 test PASS) | Tôi là người chơi, tôi không thấy vn.tntd.bot.AiSafetyLogicTest chạy; nó chỉ chứng minh logic trên máy chứ chưa chứng minh trong game với client 1.21.11. | 0 |
| 279 | Kiểm thử tự động | Suite vn.tntd.bot.BotRuntimeTest (6 test PASS) | Tôi là người chơi, tôi không thấy vn.tntd.bot.BotRuntimeTest chạy; nó chỉ chứng minh logic trên máy chứ chưa chứng minh trong game với client 1.21.11. | 0 |
| 280 | Kiểm thử tự động | Suite vn.tntd.bot.BotSecurityLogicTest (4 test PASS) | Tôi là người chơi, tôi không thấy vn.tntd.bot.BotSecurityLogicTest chạy; nó chỉ chứng minh logic trên máy chứ chưa chứng minh trong game với client 1.21.11. | 0 |
| 281 | Kiểm thử tự động | Suite vn.tntd.bot.PhongBotTest (5 test PASS) | Tôi là người chơi, tôi không thấy vn.tntd.bot.PhongBotTest chạy; nó chỉ chứng minh logic trên máy chứ chưa chứng minh trong game với client 1.21.11. | 0 |
| 282 | Kiểm thử tự động | Suite vn.tntd.craft.CraftLogicTest (4 test PASS) | Tôi là người chơi, tôi không thấy vn.tntd.craft.CraftLogicTest chạy; nó chỉ chứng minh logic trên máy chứ chưa chứng minh trong game với client 1.21.11. | 0 |
| 283 | Kiểm thử tự động | Suite vn.tntd.craft.CraftStationGuiTest (3 test PASS) | Tôi là người chơi, tôi không thấy vn.tntd.craft.CraftStationGuiTest chạy; nó chỉ chứng minh logic trên máy chứ chưa chứng minh trong game với client 1.21.11. | 0 |
| 284 | Kiểm thử tự động | Suite vn.tntd.craft.EnhanceMathTest (5 test PASS) | Tôi là người chơi, tôi không thấy vn.tntd.craft.EnhanceMathTest chạy; nó chỉ chứng minh logic trên máy chứ chưa chứng minh trong game với client 1.21.11. | 0 |
| 285 | Kiểm thử tự động | Suite vn.tntd.craft.EnhancePityLogicTest (4 test PASS) | Tôi là người chơi, tôi không thấy vn.tntd.craft.EnhancePityLogicTest chạy; nó chỉ chứng minh logic trên máy chứ chưa chứng minh trong game với client 1.21.11. | 0 |
| 286 | Kiểm thử tự động | Suite vn.tntd.economy.CurrencyFormatTest (4 test PASS) | Tôi là người chơi, tôi không thấy vn.tntd.economy.CurrencyFormatTest chạy; nó chỉ chứng minh logic trên máy chứ chưa chứng minh trong game với client 1.21.11. | 0 |
| 287 | Kiểm thử tự động | Suite vn.tntd.economy.EcoReconcileSyncTest (1 test PASS) | Tôi là người chơi, tôi không thấy vn.tntd.economy.EcoReconcileSyncTest chạy; nó chỉ chứng minh logic trên máy chứ chưa chứng minh trong game với client 1.21.11. | 0 |
| 288 | Kiểm thử tự động | Suite vn.tntd.economy.EcoReconcileTest (3 test PASS) | Tôi là người chơi, tôi không thấy vn.tntd.economy.EcoReconcileTest chạy; nó chỉ chứng minh logic trên máy chứ chưa chứng minh trong game với client 1.21.11. | 0 |
| 289 | Kiểm thử tự động | Suite vn.tntd.economy.EconomyDepthLogicTest (4 test PASS) | Tôi là người chơi, tôi không thấy vn.tntd.economy.EconomyDepthLogicTest chạy; nó chỉ chứng minh logic trên máy chứ chưa chứng minh trong game với client 1.21.11. | 0 |
| 290 | Kiểm thử tự động | Suite vn.tntd.economy.EconomyFuzzer10kTest (1 test PASS) | Tôi là người chơi, tôi không thấy vn.tntd.economy.EconomyFuzzer10kTest chạy; nó chỉ chứng minh logic trên máy chứ chưa chứng minh trong game với client 1.21.11. | 0 |
| 291 | Kiểm thử tự động | Suite vn.tntd.economy.EconomyMathTest (5 test PASS) | Tôi là người chơi, tôi không thấy vn.tntd.economy.EconomyMathTest chạy; nó chỉ chứng minh logic trên máy chứ chưa chứng minh trong game với client 1.21.11. | 0 |
| 292 | Kiểm thử tự động | Suite vn.tntd.economy.MailServiceSqlTest (3 test PASS) | Tôi là người chơi, tôi không thấy vn.tntd.economy.MailServiceSqlTest chạy; nó chỉ chứng minh logic trên máy chứ chưa chứng minh trong game với client 1.21.11. | 0 |
| 293 | Kiểm thử tự động | Suite vn.tntd.economy.MarketProtectLogicTest (3 test PASS) | Tôi là người chơi, tôi không thấy vn.tntd.economy.MarketProtectLogicTest chạy; nó chỉ chứng minh logic trên máy chứ chưa chứng minh trong game với client 1.21.11. | 0 |
| 294 | Kiểm thử tự động | Suite vn.tntd.economy.MarketSqlTest (3 test PASS) | Tôi là người chơi, tôi không thấy vn.tntd.economy.MarketSqlTest chạy; nó chỉ chứng minh logic trên máy chứ chưa chứng minh trong game với client 1.21.11. | 0 |
| 295 | Kiểm thử tự động | Suite vn.tntd.economy.TradeEscrowTest (6 test PASS) | Tôi là người chơi, tôi không thấy vn.tntd.economy.TradeEscrowTest chạy; nó chỉ chứng minh logic trên máy chứ chưa chứng minh trong game với client 1.21.11. | 0 |
| 296 | Kiểm thử tự động | Suite vn.tntd.npc.NpcGuiDataTest (1 test PASS) | Tôi là người chơi, tôi không thấy vn.tntd.npc.NpcGuiDataTest chạy; nó chỉ chứng minh logic trên máy chứ chưa chứng minh trong game với client 1.21.11. | 0 |
| 297 | Kiểm thử tự động | Suite vn.tntd.ops.BackupLogicTest (4 test PASS) | Tôi là người chơi, tôi không thấy vn.tntd.ops.BackupLogicTest chạy; nó chỉ chứng minh logic trên máy chứ chưa chứng minh trong game với client 1.21.11. | 0 |
| 298 | Kiểm thử tự động | Suite vn.tntd.ops.OpsMathTest (3 test PASS) | Tôi là người chơi, tôi không thấy vn.tntd.ops.OpsMathTest chạy; nó chỉ chứng minh logic trên máy chứ chưa chứng minh trong game với client 1.21.11. | 0 |
| 299 | Kiểm thử tự động | Suite vn.tntd.ops.ResourcePackLogicTest (4 test PASS) | Tôi là người chơi, tôi không thấy vn.tntd.ops.ResourcePackLogicTest chạy; nó chỉ chứng minh logic trên máy chứ chưa chứng minh trong game với client 1.21.11. | 0 |
| 300 | Kiểm thử tự động | Suite vn.tntd.rpg.HeroItemsLogicTest (5 test PASS) | Tôi là người chơi, tôi không thấy vn.tntd.rpg.HeroItemsLogicTest chạy; nó chỉ chứng minh logic trên máy chứ chưa chứng minh trong game với client 1.21.11. | 0 |
| 301 | Kiểm thử tự động | Suite vn.tntd.rpg.MetaOrderHelperTest (2 test PASS) | Tôi là người chơi, tôi không thấy vn.tntd.rpg.MetaOrderHelperTest chạy; nó chỉ chứng minh logic trên máy chứ chưa chứng minh trong game với client 1.21.11. | 0 |
| 302 | Kiểm thử tự động | Suite vn.tntd.rpg.ProgressionMathTest (9 test PASS) | Tôi là người chơi, tôi không thấy vn.tntd.rpg.ProgressionMathTest chạy; nó chỉ chứng minh logic trên máy chứ chưa chứng minh trong game với client 1.21.11. | 0 |
| 303 | Kiểm thử tự động | Suite vn.tntd.rpg.XpCarryLogicTest (6 test PASS) | Tôi là người chơi, tôi không thấy vn.tntd.rpg.XpCarryLogicTest chạy; nó chỉ chứng minh logic trên máy chứ chưa chứng minh trong game với client 1.21.11. | 0 |
| 304 | Kiểm thử tự động | Suite vn.tntd.skills.HeroBalanceMathTest (3 test PASS) | Tôi là người chơi, tôi không thấy vn.tntd.skills.HeroBalanceMathTest chạy; nó chỉ chứng minh logic trên máy chứ chưa chứng minh trong game với client 1.21.11. | 0 |
| 305 | Kiểm thử tự động | Suite vn.tntd.skills.SkillMathTest (7 test PASS) | Tôi là người chơi, tôi không thấy vn.tntd.skills.SkillMathTest chạy; nó chỉ chứng minh logic trên máy chứ chưa chứng minh trong game với client 1.21.11. | 0 |
| 306 | Kiểm thử tự động | Suite vn.tntd.skills.WeaponModeLogicTest (6 test PASS) | Tôi là người chơi, tôi không thấy vn.tntd.skills.WeaponModeLogicTest chạy; nó chỉ chứng minh logic trên máy chứ chưa chứng minh trong game với client 1.21.11. | 0 |
| 307 | Kiểm thử tự động | Suite vn.tntd.world.EventCalendarTest (2 test PASS) | Tôi là người chơi, tôi không thấy vn.tntd.world.EventCalendarTest chạy; nó chỉ chứng minh logic trên máy chứ chưa chứng minh trong game với client 1.21.11. | 0 |
| 308 | Kiểm thử tự động | Suite vn.tntd.world.NodeHitboxLogicTest (2 test PASS) | Tôi là người chơi, tôi không thấy vn.tntd.world.NodeHitboxLogicTest chạy; nó chỉ chứng minh logic trên máy chứ chưa chứng minh trong game với client 1.21.11. | 0 |
| 309 | Kiểm thử tự động | Suite vn.tntd.world.QuestClaimLogicTest (5 test PASS) | Tôi là người chơi, tôi không thấy vn.tntd.world.QuestClaimLogicTest chạy; nó chỉ chứng minh logic trên máy chứ chưa chứng minh trong game với client 1.21.11. | 0 |
| 310 | Kiểm thử tự động | Suite vn.tntd.world.WorldIntegrityLogicTest (3 test PASS) | Tôi là người chơi, tôi không thấy vn.tntd.world.WorldIntegrityLogicTest chạy; nó chỉ chứng minh logic trên máy chứ chưa chứng minh trong game với client 1.21.11. | 0 |
| 311 | Kiểm thử tự động | Suite vn.tntd.world.WorldMathTest (4 test PASS) | Tôi là người chơi, tôi không thấy vn.tntd.world.WorldMathTest chạy; nó chỉ chứng minh logic trên máy chứ chưa chứng minh trong game với client 1.21.11. | 0 |
| 312 | Kiểm thử tự động | Suite vn.tntd.world.WorldRuntimeServicesTest (3 test PASS) | Tôi là người chơi, tôi không thấy vn.tntd.world.WorldRuntimeServicesTest chạy; nó chỉ chứng minh logic trên máy chứ chưa chứng minh trong game với client 1.21.11. | 0 |
| 313 | Tri thức bot | KB[1] GLOSSARY_VN.md:3 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | Thuật ngữ | Nghĩa / Giải thích |... chưa từng được dùng để trả lời tôi. | 0 |
| 314 | Tri thức bot | KB[2] GLOSSARY_VN.md:4 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn |---|---|... chưa từng được dùng để trả lời tôi. | 0 |
| 315 | Tri thức bot | KB[3] GLOSSARY_VN.md:5 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | **Linh Thạch (LT)** | Tiền tệ chính, g... chưa từng được dùng để trả lời tôi. | 0 |
| 316 | Tri thức bot | KB[4] GLOSSARY_VN.md:6 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | **Công Đức (CĐ)** | Tiền tệ soulbound,... chưa từng được dùng để trả lời tôi. | 0 |
| 317 | Tri thức bot | KB[5] GLOSSARY_VN.md:7 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | **Tu Vi (XP)** | Điểm kinh nghiệm RPG;... chưa từng được dùng để trả lời tôi. | 0 |
| 318 | Tri thức bot | KB[6] GLOSSARY_VN.md:8 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | **Đột phá** | Vượt bậc (tầng 9 → bậc k... chưa từng được dùng để trả lời tôi. | 0 |
| 319 | Tri thức bot | KB[7] GLOSSARY_VN.md:9 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | **Linh Bài** | 4 vật phẩm kỹ năng (ô 1... chưa từng được dùng để trả lời tôi. | 0 |
| 320 | Tri thức bot | KB[8] GLOSSARY_VN.md:10 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | **Chế độ chiến đấu** | Shift+F bật vũ ... chưa từng được dùng để trả lời tôi. | 0 |
| 321 | Tri thức bot | KB[9] GLOSSARY_VN.md:11 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | **Cường hóa** | Nâng vũ khí +0..+12, m... chưa từng được dùng để trả lời tôi. | 0 |
| 322 | Tri thức bot | KB[10] GLOSSARY_VN.md:12 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | **Bùa Hộ Khí** | Vật phẩm giữ cấp khi ... chưa từng được dùng để trả lời tôi. | 0 |
| 323 | Tri thức bot | KB[11] GLOSSARY_VN.md:13 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | **Pity** | Bộ đếm may mắn: thất bại li... chưa từng được dùng để trả lời tôi. | 0 |
| 324 | Tri thức bot | KB[12] GLOSSARY_VN.md:14 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | **Khóa đồ (/khoa)** | Gắn cờ không ném... chưa từng được dùng để trả lời tôi. | 0 |
| 325 | Tri thức bot | KB[13] GLOSSARY_VN.md:15 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | **Soulbound** | Đồ gắn chặt tài khoản,... chưa từng được dùng để trả lời tôi. | 0 |
| 326 | Tri thức bot | KB[14] GLOSSARY_VN.md:16 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | **ESCROW** | Tiền/đồ giữ trung gian kh... chưa từng được dùng để trả lời tôi. | 0 |
| 327 | Tri thức bot | KB[15] GLOSSARY_VN.md:17 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | **Faucet / Sink** | Nguồn tạo tiền / n... chưa từng được dùng để trả lời tôi. | 0 |
| 328 | Tri thức bot | KB[16] GLOSSARY_VN.md:18 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | **M1** | Tổng cung tiền (tổng số dư LT... chưa từng được dùng để trả lời tôi. | 0 |
| 329 | Tri thức bot | KB[17] GLOSSARY_VN.md:19 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | **Gini** | Chỉ số bất bình đẳng 0..1 (... chưa từng được dùng để trả lời tôi. | 0 |
| 330 | Tri thức bot | KB[18] GLOSSARY_VN.md:20 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | **Node nguyên liệu** | Điểm hái nguyên... chưa từng được dùng để trả lời tôi. | 0 |
| 331 | Tri thức bot | KB[19] GLOSSARY_VN.md:21 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | **Cõi** | Vùng thế giới riêng (Hoa Quả... chưa từng được dùng để trả lời tôi. | 0 |
| 332 | Tri thức bot | KB[20] GLOSSARY_VN.md:22 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | **81 Kiếp Nạn** | Cốt truyện chính the... chưa từng được dùng để trả lời tôi. | 0 |
| 333 | Tri thức bot | KB[21] INDEX_CURRENT_TRUTH.md:3 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn > Cập nhật: 2026-12-25 (UTC+7). Đây là c... chưa từng được dùng để trả lời tôi. | 0 |
| 334 | Tri thức bot | KB[22] INDEX_CURRENT_TRUTH.md:6 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | Mục | Đường dẫn |... chưa từng được dùng để trả lời tôi. | 0 |
| 335 | Tri thức bot | KB[23] INDEX_CURRENT_TRUTH.md:7 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn |---|---|... chưa từng được dùng để trả lời tôi. | 0 |
| 336 | Tri thức bot | KB[24] INDEX_CURRENT_TRUTH.md:8 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | Workspace | `C:\Users\ASUS\Desktop\TNT... chưa từng được dùng để trả lời tôi. | 0 |
| 337 | Tri thức bot | KB[25] INDEX_CURRENT_TRUTH.md:9 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | Server production (KHÔNG sửa khi chưa ... chưa từng được dùng để trả lời tôi. | 0 |
| 338 | Tri thức bot | KB[26] INDEX_CURRENT_TRUTH.md:10 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | Staging cô lập | `STAGING\P23_3A_TESTC... chưa từng được dùng để trả lời tôi. | 0 |
| 339 | Tri thức bot | KB[27] INDEX_CURRENT_TRUTH.md:11 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | Mã nguồn module | `PROJECTS\Phong*` (G... chưa từng được dùng để trả lời tôi. | 0 |
| 340 | Tri thức bot | KB[28] INDEX_CURRENT_TRUTH.md:12 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | Audit baseline (READ-ONLY) | `DOCUMENT... chưa từng được dùng để trả lời tôi. | 0 |
| 341 | Tri thức bot | KB[29] INDEX_CURRENT_TRUTH.md:13 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | Tracker khắc phục | `DOCUMENTATION\16_... chưa từng được dùng để trả lời tôi. | 0 |
| 342 | Tri thức bot | KB[30] INDEX_CURRENT_TRUTH.md:14 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | Quyết định chờ chủ | `DOCUMENTATION\DE... chưa từng được dùng để trả lời tôi. | 0 |
| 343 | Tri thức bot | KB[31] INDEX_CURRENT_TRUTH.md:15 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | Plugin lockfile (SHA-256) | `DOCUMENTA... chưa từng được dùng để trả lời tôi. | 0 |
| 344 | Tri thức bot | KB[32] INDEX_CURRENT_TRUTH.md:18 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn - Gradle wrapper: `C:\Users\ASUS\.gradle... chưa từng được dùng để trả lời tôi. | 0 |
| 345 | Tri thức bot | KB[33] INDEX_CURRENT_TRUTH.md:19 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn - Lệnh chạy test offline từng module: `c... chưa từng được dùng để trả lời tôi. | 0 |
| 346 | Tri thức bot | KB[34] INDEX_CURRENT_TRUTH.md:20 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn - 8/8 module Phong* PASS (2026-12-25): P... chưa từng được dùng để trả lời tôi. | 0 |
| 347 | Tri thức bot | KB[35] INDEX_CURRENT_TRUTH.md:21 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn - PhongGuard (nguồn ở `SERVER_PAPER\src\... chưa từng được dùng để trả lời tôi. | 0 |
| 348 | Tri thức bot | KB[36] INDEX_CURRENT_TRUTH.md:24 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn - Không đọc/in/commit `SECRETS\`, mật kh... chưa từng được dùng để trả lời tôi. | 0 |
| 349 | Tri thức bot | KB[37] INDEX_CURRENT_TRUTH.md:25 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn - Không sửa `SERVER_PAPER\` khi chưa có ... chưa từng được dùng để trả lời tôi. | 0 |
| 350 | Tri thức bot | KB[38] INDEX_CURRENT_TRUTH.md:26 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn - Không sửa/ghi đè `15_COMPREHENSIVE_AUD... chưa từng được dùng để trả lời tôi. | 0 |
| 351 | Tri thức bot | KB[39] INDEX_CURRENT_TRUTH.md:27 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn - Mọi bản vá phải có test + log thật trư... chưa từng được dùng để trả lời tôi. | 0 |
| 352 | Tri thức bot | KB[40] EXPLOIT_CHECKLIST.md:3 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn > Chạy sau MỖI bản minor. Trạng thái cột... chưa từng được dùng để trả lời tôi. | 0 |
| 353 | Tri thức bot | KB[41] EXPLOIT_CHECKLIST.md:5 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | # | Kịch bản khai thác | ISSUE/IDEA | ... chưa từng được dùng để trả lời tôi. | 0 |
| 354 | Tri thức bot | KB[42] EXPLOIT_CHECKLIST.md:6 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn |---|---|---|---|---|---|... chưa từng được dùng để trả lời tôi. | 0 |
| 355 | Tri thức bot | KB[43] EXPLOIT_CHECKLIST.md:7 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | 1 | Trade escrow: B không đủ tiền → A ... chưa từng được dùng để trả lời tôi. | 0 |
| 356 | Tri thức bot | KB[44] EXPLOIT_CHECKLIST.md:8 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | 2 | Rollback gọi 3 lần chỉ hoàn 1 lần ... chưa từng được dùng để trả lời tôi. | 0 |
| 357 | Tri thức bot | KB[45] EXPLOIT_CHECKLIST.md:9 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | 3 | Release chỉ 1 lần, không rollback ... chưa từng được dùng để trả lời tôi. | 0 |
| 358 | Tri thức bot | KB[46] EXPLOIT_CHECKLIST.md:10 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | 4 | 200 lần rollback/release đồng thời... chưa từng được dùng để trả lời tôi. | 0 |
| 359 | Tri thức bot | KB[47] EXPLOIT_CHECKLIST.md:11 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | 5 | Rollback kinh tế 2 lần cùng tx → c... chưa từng được dùng để trả lời tôi. | 0 |
| 360 | Tri thức bot | KB[48] EXPLOIT_CHECKLIST.md:12 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | 6 | WeaponMode: shift/number-key 5..8/... chưa từng được dùng để trả lời tôi. | 0 |
| 361 | Tri thức bot | KB[49] EXPLOIT_CHECKLIST.md:13 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | 7 | XP carry 3 tầng không nhân đôi | I... chưa từng được dùng để trả lời tôi. | 0 |
| 362 | Tri thức bot | KB[50] EXPLOIT_CHECKLIST.md:14 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | 8 | HeroItems không ghi đè ô 0..3 | IS... chưa từng được dùng để trả lời tôi. | 0 |
| 363 | Tri thức bot | KB[51] EXPLOIT_CHECKLIST.md:15 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | 9 | RpgGui confirm truyền `confirmed=t... chưa từng được dùng để trả lời tôi. | 0 |
| 364 | Tri thức bot | KB[52] EXPLOIT_CHECKLIST.md:16 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | 10 | Quest claim 300 LT/ngày miễn phí ... chưa từng được dùng để trả lời tôi. | 0 |
| 365 | Tri thức bot | KB[53] EXPLOIT_CHECKLIST.md:17 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | 11 | Resource node clickable (Interact... chưa từng được dùng để trả lời tôi. | 0 |
| 366 | Tri thức bot | KB[54] EXPLOIT_CHECKLIST.md:18 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | 12 | Backup không ghi đè phong.db sạch... chưa từng được dùng để trả lời tôi. | 0 |
| 367 | Tri thức bot | KB[55] EXPLOIT_CHECKLIST.md:19 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | 13 | Lockdown chặn người lạ ở PreLogin... chưa từng được dùng để trả lời tôi. | 0 |
| 368 | Tri thức bot | KB[56] EXPLOIT_CHECKLIST.md:20 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | 14 | Database 16 thread 50k ops 0 BUSY... chưa từng được dùng để trả lời tôi. | 0 |
| 369 | Tri thức bot | KB[57] EXPLOIT_CHECKLIST.md:21 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | 15 | PhongBot ConfirmGui kiểm quyền tr... chưa từng được dùng để trả lời tôi. | 0 |
| 370 | Tri thức bot | KB[58] EXPLOIT_CHECKLIST.md:22 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | 16 | PhongBot softdepend typo + no BOM... chưa từng được dùng để trả lời tôi. | 0 |
| 371 | Tri thức bot | KB[59] EXPLOIT_CHECKLIST.md:23 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | 17 | AI JSON schema/child-safe/redact/... chưa từng được dùng để trả lời tôi. | 0 |
| 372 | Tri thức bot | KB[60] EXPLOIT_CHECKLIST.md:24 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | 18 | Market chặn đồ custom cho NPC | I... chưa từng được dùng để trả lời tôi. | 0 |
| 373 | Tri thức bot | KB[61] EXPLOIT_CHECKLIST.md:25 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | 19 | Craft khóa cường hóa theo từng ng... chưa từng được dùng để trả lời tôi. | 0 |
| 374 | Tri thức bot | KB[62] EXPLOIT_CHECKLIST.md:26 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn | 20 | ResourcePack namespace tntd, form... chưa từng được dùng để trả lời tôi. | 0 |
| 375 | Tri thức bot | KB[63] EXPLOIT_CHECKLIST.md:28 | Tôi hỏi /hoi hai câu, bot không tra KB thật mà rơi về FAQ; đoạn > Ghi chú: cột **staging** hiện đều NOT ... chưa từng được dùng để trả lời tôi. | 0 |
| 376 | Golden | Câu mẫu 'tu vi la gi' | Câu kiểm chuẩn tu vi la gi chỉ được thử offline; khi tôi hỏi thật /hoi lại fallback. | 0 |
| 377 | Golden | Câu mẫu 'cach cuong hoa' | Câu kiểm chuẩn cach cuong hoa chỉ được thử offline; khi tôi hỏi thật /hoi lại fallback. | 0 |
| 378 | Golden | Câu mẫu 'linh thach la gi' | Câu kiểm chuẩn linh thach la gi chỉ được thử offline; khi tôi hỏi thật /hoi lại fallback. | 0 |
| 379 | Golden | Câu mẫu 'cong duc co trade duoc khong' | Câu kiểm chuẩn cong duc co trade duoc khong chỉ được thử offline; khi tôi hỏi thật /hoi lại fallback. | 0 |
| 380 | Golden | Câu mẫu 'lenh xem tu vi' | Câu kiểm chuẩn lenh xem tu vi chỉ được thử offline; khi tôi hỏi thật /hoi lại fallback. | 0 |
| 381 | Golden | Câu mẫu 'khoa do bang lenh nao' | Câu kiểm chuẩn khoa do bang lenh nao chỉ được thử offline; khi tôi hỏi thật /hoi lại fallback. | 0 |
| 382 | Golden | Câu mẫu 'cho ban do bi lock khong' | Câu kiểm chuẩn cho ban do bi lock khong chỉ được thử offline; khi tôi hỏi thật /hoi lại fallback. | 0 |
| 383 | Golden | Câu mẫu 'boss xuat hien khi nao' | Câu kiểm chuẩn boss xuat hien khi nao chỉ được thử offline; khi tôi hỏi thật /hoi lại fallback. | 0 |
| 384 | Golden | Câu mẫu 'bao nhieu tang tu luyen' | Câu kiểm chuẩn bao nhieu tang tu luyen chỉ được thử offline; khi tôi hỏi thật /hoi lại fallback. | 0 |
| 385 | Golden | Câu mẫu 'chon tuong bang lenh gi' | Câu kiểm chuẩn chon tuong bang lenh gi chỉ được thử offline; khi tôi hỏi thật /hoi lại fallback. | 0 |
| 386 | Thông báo | messages_vi L3 prefix: "§b[TNTD] §7" | Tôi không thấy câu '"§b[TNTD] §7"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 387 | Thông báo | messages_vi L5 join: "§b{player} §7đã tham gia máy chủ." | Tôi không thấy câu '"§b{player} §7đã tham gia máy chủ."' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 388 | Thông báo | messages_vi L6 quit: "§b{player} §7đã rời đi." | Tôi không thấy câu '"§b{player} §7đã rời đi."' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 389 | Thông báo | messages_vi L7 welcome: "Chào {player}! Dùng §e/menu §7để mở bảng điều khiển, §e/hoso §7xem hồ | Tôi không thấy câu '"Chào {player}! Dùng §e/menu §7để mở bảng điề' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 390 | Thông báo | messages_vi L8 no-player: "Lệnh này chỉ dùng cho người chơi." | Tôi không thấy câu '"Lệnh này chỉ dùng cho người chơi."' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 391 | Thông báo | messages_vi L9 reload-done: "Đã nạp lại cấu hình PhongCore." | Tôi không thấy câu '"Đã nạp lại cấu hình PhongCore."' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 392 | Thông báo | messages_vi L10 no-permission: "Bạn không có quyền dùng lệnh này." | Tôi không thấy câu '"Bạn không có quyền dùng lệnh này."' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 393 | Thông báo | messages_vi L12 menu:  | Tôi không thấy câu '' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 394 | Thông báo | messages_vi L13 title: "THIẾU NIÊN TÂY DU" | Tôi không thấy câu '"THIẾU NIÊN TÂY DU"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 395 | Thông báo | messages_vi L14 coming-soon: "Sắp mở" | Tôi không thấy câu '"Sắp mở"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 396 | Thông báo | messages_vi L15 click: "▸ Bấm để mở" | Tôi không thấy câu '"▸ Bấm để mở"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 397 | Thông báo | messages_vi L16 locked: "Chưa mở" | Tôi không thấy câu '"Chưa mở"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 398 | Thông báo | messages_vi L17 close-name: "Đóng" | Tôi không thấy câu '"Đóng"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 399 | Thông báo | messages_vi L18 close-lore: "Bấm để đóng menu" | Tôi không thấy câu '"Bấm để đóng menu"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 400 | Thông báo | messages_vi L19 profile-name: "Hồ sơ nhân vật" | Tôi không thấy câu '"Hồ sơ nhân vật"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 401 | Thông báo | messages_vi L20 profile-lore: "Xem thông tin nhân vật" | Tôi không thấy câu '"Xem thông tin nhân vật"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 402 | Thông báo | messages_vi L21 hero-name: "Tướng" | Tôi không thấy câu '"Tướng"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 403 | Thông báo | messages_vi L22 hero-lore: "Chọn 1 trong 10 tướng Tây Du" | Tôi không thấy câu '"Chọn 1 trong 10 tướng Tây Du"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 404 | Thông báo | messages_vi L23 cultivation-name: "Tu vi" | Tôi không thấy câu '"Tu vi"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 405 | Thông báo | messages_vi L24 cultivation-lore: "Xem bậc, tầng và ngưỡng kế tiếp" | Tôi không thấy câu '"Xem bậc, tầng và ngưỡng kế tiếp"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 406 | Thông báo | messages_vi L25 skills-name: "Kỹ năng" | Tôi không thấy câu '"Kỹ năng"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 407 | Thông báo | messages_vi L26 skills-lore: "Xem 4 chiêu và nội tại" | Tôi không thấy câu '"Xem 4 chiêu và nội tại"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 408 | Thông báo | messages_vi L27 quests-name: "Nhiệm vụ" | Tôi không thấy câu '"Nhiệm vụ"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 409 | Thông báo | messages_vi L28 quests-lore: "Nhiệm vụ hằng ngày và chuỗi chính" | Tôi không thấy câu '"Nhiệm vụ hằng ngày và chuỗi chính"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 410 | Thông báo | messages_vi L29 market-name: "Chợ" | Tôi không thấy câu '"Chợ"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 411 | Thông báo | messages_vi L30 market-lore: "Chợ người chơi và giao dịch" | Tôi không thấy câu '"Chợ người chơi và giao dịch"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 412 | Thông báo | messages_vi L31 events-name: "Sự kiện" | Tôi không thấy câu '"Sự kiện"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 413 | Thông báo | messages_vi L32 events-lore: "Lịch boss và sự kiện" | Tôi không thấy câu '"Lịch boss và sự kiện"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 414 | Thông báo | messages_vi L33 guide-name: "Hướng dẫn" | Tôi không thấy câu '"Hướng dẫn"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 415 | Thông báo | messages_vi L34 guide-lore: "Hướng dẫn cơ bản cho tân thủ" | Tôi không thấy câu '"Hướng dẫn cơ bản cho tân thủ"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 416 | Thông báo | messages_vi L36 hoso:  | Tôi không thấy câu '' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 417 | Thông báo | messages_vi L37 header: "---- HỒ SƠ NHÂN VẬT ----" | Tôi không thấy câu '"---- HỒ SƠ NHÂN VẬT ----"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 418 | Thông báo | messages_vi L38 line-name: "Tên: {player} | Nhóm: {group} | Tài sản: {money}" | Tôi không thấy câu '"Tên: {player} | Nhóm: {group} | Tài sản: {mo' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 419 | Thông báo | messages_vi L39 line-cultivation: "Cảnh giới: {rank} | Tướng: {hero}" | Tôi không thấy câu '"Cảnh giới: {rank} | Tướng: {hero}"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 420 | Thông báo | messages_vi L40 line-xp: "Tu vi: {xp}" | Tôi không thấy câu '"Tu vi: {xp}"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 421 | Thông báo | messages_vi L41 not-found: "Không tìm thấy người chơi {player}." | Tôi không thấy câu '"Không tìm thấy người chơi {player}."' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 422 | Thông báo | messages_vi L43 admin:  | Tôi không thấy câu '' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 423 | Thông báo | messages_vi L44 status-header: "TRẠNG THÁI PhongCore" | Tôi không thấy câu '"TRẠNG THÁI PhongCore"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 424 | Thông báo | messages_vi L45 db-ok: "CSDL: hoạt động ({file})" | Tôi không thấy câu '"CSDL: hoạt động ({file})"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 425 | Thông báo | messages_vi L46 db-fail: "CSDL: LỖI MỞ — mọi hồ sơ đang bị chặn lưu" | Tôi không thấy câu '"CSDL: LỖI MỞ — mọi hồ sơ đang bị chặn lưu"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 426 | Thông báo | messages_vi L47 tps: "TPS: {tps}" | Tôi không thấy câu '"TPS: {tps}"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 427 | Thông báo | messages_vi L48 mspt: "MSPT: {mspt} ms" | Tôi không thấy câu '"MSPT: {mspt} ms"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 428 | Thông báo | messages_vi L49 heap: "Bộ nhớ heap: {used} MB / {max} MB" | Tôi không thấy câu '"Bộ nhớ heap: {used} MB / {max} MB"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 429 | Thông báo | messages_vi L50 pending: "Ghi DB đang chờ: {pending}" | Tôi không thấy câu '"Ghi DB đang chờ: {pending}"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 430 | Thông báo | messages_vi L51 backup-last: "Sao lưu gần nhất: {time}" | Tôi không thấy câu '"Sao lưu gần nhất: {time}"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 431 | Thông báo | messages_vi L52 backup-never: "chưa có" | Tôi không thấy câu '"chưa có"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 432 | Thông báo | messages_vi L53 backup-started: "Đang sao lưu phong.db..." | Tôi không thấy câu '"Đang sao lưu phong.db..."' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 433 | Thông báo | messages_vi L54 backup-done: "Sao lưu xong: {file}" | Tôi không thấy câu '"Sao lưu xong: {file}"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 434 | Thông báo | messages_vi L55 backup-failed: "Sao lưu thất bại." | Tôi không thấy câu '"Sao lưu thất bại."' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 435 | Thông báo | messages_vi L56 migrate-usage: "Dùng: /phongadmin migrate <dry-run|apply>" | Tôi không thấy câu '"Dùng: /phongadmin migrate <dry-run|apply>"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 436 | Thông báo | messages_vi L57 migrate-dry: "Dry-run: {players} người chơi, {modules} module, {xp} XP" | Tôi không thấy câu '"Dry-run: {players} người chơi, {modules} mod' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 437 | Thông báo | messages_vi L58 migrate-applied: "Đã áp dụng migration: {players} người chơi, {modules} module" | Tôi không thấy câu '"Đã áp dụng migration: {players} người chơi, ' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 438 | Thông báo | messages_vi L59 unknown: "Lệnh con không tồn tại. Xem /phongadmin help" | Tôi không thấy câu '"Lệnh con không tồn tại. Xem /phongadmin help' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 439 | Thông báo | messages_vi L61 pages-header: "Các trang quản trị:" | Tôi không thấy câu '"Các trang quản trị:"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 440 | Thông báo | messages_vi L62 no-pages: "Chưa có module nào đăng ký trang quản trị." | Tôi không thấy câu '"Chưa có module nào đăng ký trang quản trị."' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 441 | Thông báo | messages_vi L64 sidebar:  | Tôi không thấy câu '' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 442 | Thông báo | messages_vi L65 title: "THIẾU NIÊN TÂY DU" | Tôi không thấy câu '"THIẾU NIÊN TÂY DU"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 443 | Thông báo | messages_vi L66 player-section: "PLAYER" | Tôi không thấy câu '"PLAYER"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 444 | Thông báo | messages_vi L67 server-section: "SERVER" | Tôi không thấy câu '"SERVER"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 445 | Thông báo | messages_vi L68 hero: "Tướng" | Tôi không thấy câu '"Tướng"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 446 | Thông báo | messages_vi L69 rank: "Cảnh giới" | Tôi không thấy câu '"Cảnh giới"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 447 | Thông báo | messages_vi L70 step: "Bậc" | Tôi không thấy câu '"Bậc"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 448 | Thông báo | messages_vi L71 money: "Tiền" | Tôi không thấy câu '"Tiền"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 449 | Thông báo | messages_vi L72 zone: "Khu vực" | Tôi không thấy câu '"Khu vực"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 450 | Thông báo | messages_vi L73 playtime: "Playtime" | Tôi không thấy câu '"Playtime"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 451 | Thông báo | messages_vi L74 world: "World" | Tôi không thấy câu '"World"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 452 | Thông báo | messages_vi L75 time: "Time" | Tôi không thấy câu '"Time"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 453 | Thông báo | messages_vi L76 safe-zone: "An Toàn" | Tôi không thấy câu '"An Toàn"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 454 | Thông báo | messages_vi L77 not-chosen: "chưa chọn" | Tôi không thấy câu '"chưa chọn"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 455 | Thông báo | messages_vi L78 footer-1: "Tu vi: {xp} · Bậc {rank}/9" | Tôi không thấy câu '"Tu vi: {xp} · Bậc {rank}/9"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 456 | Thông báo | messages_vi L79 footer-2: "Thiếu Niên Tây Du — A_PhongVN" | Tôi không thấy câu '"Thiếu Niên Tây Du — A_PhongVN"' xuất hiện rõ trong chat 22 phút (hoặc chỉ xuất hiện ẩn); còn prefix staging trước sửa bị bold. | 0 |
| 457 | Module | PhongCore — cảm giác khi vào | Tôi không biết PhongCore đang làm gì trên server; không có lời chào hay hướng dẫn nào giới thiệu PhongCore. | 0 |
| 458 | Module | PhongCore — hiển thị UI | Giao diện của PhongCore chưa được tôi nhìn thấy ảnh chụp; tôi chỉ biết nó mở không crash ở /menu /kynang /chetao. | 0 |
| 459 | Module | PhongCore — phản hồi chat | Khi tôi tương tác với PhongCore, phản hồi trên chat ngắn, nhiều dòng tiếng Việt nhưng đôi chỗ còn lẫn quyền admin. | 1 |
| 460 | Module | PhongCore — hướng dẫn cho tân thủ | Tôi không thấy PhongCore có 1 trang hướng dẫn (book) in-game; phải tự gõ lệnh thử. | 0 |
| 461 | Module | PhongCore — đồng nhất ngôn ngữ | Tên lệnh không dấu /menu /tuvi nhưng thông báo có dấu — dễ hiểu, nhưng tôi thấy vài dòng còn tiếng Anh/VI lẫn kiểu 'PhongCore'. | 1 |
| 462 | Module | PhongCore — ảnh hưởng hiệu năng | Server báo TPS 18.8–19.5 lúc idle; tôi không thấy lag khi mở GUI PhongCore. | 1 |
| 463 | Module | PhongCore — quyền truy cập | Tôi là op nên thấy hết; không biết người chơi thường có bị chặn oan ở PhongCore không. | 0 |
| 464 | Module | PhongCore — khoảng trống nội dung | 22 phút tôi chưa thấy nội dung dài hạn nào của PhongCore (nhiệm vụ, boss, chuỗi sự kiện) hoàn thành được. | 0 |
| 465 | Module | PhongRpg — cảm giác khi vào | Tôi không biết PhongRpg đang làm gì trên server; không có lời chào hay hướng dẫn nào giới thiệu PhongRpg. | 0 |
| 466 | Module | PhongRpg — hiển thị UI | Giao diện của PhongRpg chưa được tôi nhìn thấy ảnh chụp; tôi chỉ biết nó mở không crash ở /menu /kynang /chetao. | 0 |
| 467 | Module | PhongRpg — phản hồi chat | Khi tôi tương tác với PhongRpg, phản hồi trên chat ngắn, nhiều dòng tiếng Việt nhưng đôi chỗ còn lẫn quyền admin. | 1 |
| 468 | Module | PhongRpg — hướng dẫn cho tân thủ | Tôi không thấy PhongRpg có 1 trang hướng dẫn (book) in-game; phải tự gõ lệnh thử. | 0 |
| 469 | Module | PhongRpg — đồng nhất ngôn ngữ | Tên lệnh không dấu /menu /tuvi nhưng thông báo có dấu — dễ hiểu, nhưng tôi thấy vài dòng còn tiếng Anh/VI lẫn kiểu 'PhongCore'. | 1 |
| 470 | Module | PhongRpg — ảnh hưởng hiệu năng | Server báo TPS 18.8–19.5 lúc idle; tôi không thấy lag khi mở GUI PhongRpg. | 1 |
| 471 | Module | PhongRpg — quyền truy cập | Tôi là op nên thấy hết; không biết người chơi thường có bị chặn oan ở PhongRpg không. | 0 |
| 472 | Module | PhongRpg — khoảng trống nội dung | 22 phút tôi chưa thấy nội dung dài hạn nào của PhongRpg (nhiệm vụ, boss, chuỗi sự kiện) hoàn thành được. | 0 |
| 473 | Module | PhongSkills — cảm giác khi vào | Tôi không biết PhongSkills đang làm gì trên server; không có lời chào hay hướng dẫn nào giới thiệu PhongSkills. | 0 |
| 474 | Module | PhongSkills — hiển thị UI | Giao diện của PhongSkills chưa được tôi nhìn thấy ảnh chụp; tôi chỉ biết nó mở không crash ở /menu /kynang /chetao. | 0 |
| 475 | Module | PhongSkills — phản hồi chat | Khi tôi tương tác với PhongSkills, phản hồi trên chat ngắn, nhiều dòng tiếng Việt nhưng đôi chỗ còn lẫn quyền admin. | 1 |
| 476 | Module | PhongSkills — hướng dẫn cho tân thủ | Tôi không thấy PhongSkills có 1 trang hướng dẫn (book) in-game; phải tự gõ lệnh thử. | 0 |
| 477 | Module | PhongSkills — đồng nhất ngôn ngữ | Tên lệnh không dấu /menu /tuvi nhưng thông báo có dấu — dễ hiểu, nhưng tôi thấy vài dòng còn tiếng Anh/VI lẫn kiểu 'PhongCore'. | 1 |
| 478 | Module | PhongSkills — ảnh hưởng hiệu năng | Server báo TPS 18.8–19.5 lúc idle; tôi không thấy lag khi mở GUI PhongSkills. | 1 |
| 479 | Module | PhongSkills — quyền truy cập | Tôi là op nên thấy hết; không biết người chơi thường có bị chặn oan ở PhongSkills không. | 0 |
| 480 | Module | PhongSkills — khoảng trống nội dung | 22 phút tôi chưa thấy nội dung dài hạn nào của PhongSkills (nhiệm vụ, boss, chuỗi sự kiện) hoàn thành được. | 0 |
| 481 | Module | PhongEconomy — cảm giác khi vào | Tôi không biết PhongEconomy đang làm gì trên server; không có lời chào hay hướng dẫn nào giới thiệu PhongEconomy. | 0 |
| 482 | Module | PhongEconomy — hiển thị UI | Giao diện của PhongEconomy chưa được tôi nhìn thấy ảnh chụp; tôi chỉ biết nó mở không crash ở /menu /kynang /chetao. | 0 |
| 483 | Module | PhongEconomy — phản hồi chat | Khi tôi tương tác với PhongEconomy, phản hồi trên chat ngắn, nhiều dòng tiếng Việt nhưng đôi chỗ còn lẫn quyền admin. | 1 |
| 484 | Module | PhongEconomy — hướng dẫn cho tân thủ | Tôi không thấy PhongEconomy có 1 trang hướng dẫn (book) in-game; phải tự gõ lệnh thử. | 0 |
| 485 | Module | PhongEconomy — đồng nhất ngôn ngữ | Tên lệnh không dấu /menu /tuvi nhưng thông báo có dấu — dễ hiểu, nhưng tôi thấy vài dòng còn tiếng Anh/VI lẫn kiểu 'PhongCore'. | 1 |
| 486 | Module | PhongEconomy — ảnh hưởng hiệu năng | Server báo TPS 18.8–19.5 lúc idle; tôi không thấy lag khi mở GUI PhongEconomy. | 1 |
| 487 | Module | PhongEconomy — quyền truy cập | Tôi là op nên thấy hết; không biết người chơi thường có bị chặn oan ở PhongEconomy không. | 0 |
| 488 | Module | PhongEconomy — khoảng trống nội dung | 22 phút tôi chưa thấy nội dung dài hạn nào của PhongEconomy (nhiệm vụ, boss, chuỗi sự kiện) hoàn thành được. | 0 |
| 489 | Module | PhongCraft — cảm giác khi vào | Tôi không biết PhongCraft đang làm gì trên server; không có lời chào hay hướng dẫn nào giới thiệu PhongCraft. | 0 |
| 490 | Module | PhongCraft — hiển thị UI | Giao diện của PhongCraft chưa được tôi nhìn thấy ảnh chụp; tôi chỉ biết nó mở không crash ở /menu /kynang /chetao. | 0 |
| 491 | Module | PhongCraft — phản hồi chat | Khi tôi tương tác với PhongCraft, phản hồi trên chat ngắn, nhiều dòng tiếng Việt nhưng đôi chỗ còn lẫn quyền admin. | 1 |
| 492 | Module | PhongCraft — hướng dẫn cho tân thủ | Tôi không thấy PhongCraft có 1 trang hướng dẫn (book) in-game; phải tự gõ lệnh thử. | 0 |
| 493 | Module | PhongCraft — đồng nhất ngôn ngữ | Tên lệnh không dấu /menu /tuvi nhưng thông báo có dấu — dễ hiểu, nhưng tôi thấy vài dòng còn tiếng Anh/VI lẫn kiểu 'PhongCore'. | 1 |
| 494 | Module | PhongCraft — ảnh hưởng hiệu năng | Server báo TPS 18.8–19.5 lúc idle; tôi không thấy lag khi mở GUI PhongCraft. | 1 |
| 495 | Module | PhongCraft — quyền truy cập | Tôi là op nên thấy hết; không biết người chơi thường có bị chặn oan ở PhongCraft không. | 0 |
| 496 | Module | PhongCraft — khoảng trống nội dung | 22 phút tôi chưa thấy nội dung dài hạn nào của PhongCraft (nhiệm vụ, boss, chuỗi sự kiện) hoàn thành được. | 0 |
| 497 | Module | PhongBoss — cảm giác khi vào | Tôi không biết PhongBoss đang làm gì trên server; không có lời chào hay hướng dẫn nào giới thiệu PhongBoss. | 0 |
| 498 | Module | PhongBoss — hiển thị UI | Giao diện của PhongBoss chưa được tôi nhìn thấy ảnh chụp; tôi chỉ biết nó mở không crash ở /menu /kynang /chetao. | 0 |
| 499 | Module | PhongBoss — phản hồi chat | Khi tôi tương tác với PhongBoss, phản hồi trên chat ngắn, nhiều dòng tiếng Việt nhưng đôi chỗ còn lẫn quyền admin. | 1 |
| 500 | Module | PhongBoss — hướng dẫn cho tân thủ | Tôi không thấy PhongBoss có 1 trang hướng dẫn (book) in-game; phải tự gõ lệnh thử. | 0 |
| 501 | Module | PhongBoss — đồng nhất ngôn ngữ | Tên lệnh không dấu /menu /tuvi nhưng thông báo có dấu — dễ hiểu, nhưng tôi thấy vài dòng còn tiếng Anh/VI lẫn kiểu 'PhongCore'. | 1 |
| 502 | Module | PhongBoss — ảnh hưởng hiệu năng | Server báo TPS 18.8–19.5 lúc idle; tôi không thấy lag khi mở GUI PhongBoss. | 1 |
| 503 | Module | PhongBoss — quyền truy cập | Tôi là op nên thấy hết; không biết người chơi thường có bị chặn oan ở PhongBoss không. | 0 |
| 504 | Module | PhongBoss — khoảng trống nội dung | 22 phút tôi chưa thấy nội dung dài hạn nào của PhongBoss (nhiệm vụ, boss, chuỗi sự kiện) hoàn thành được. | 0 |
| 505 | Module | PhongWorld — cảm giác khi vào | Tôi không biết PhongWorld đang làm gì trên server; không có lời chào hay hướng dẫn nào giới thiệu PhongWorld. | 0 |
| 506 | Module | PhongWorld — hiển thị UI | Giao diện của PhongWorld chưa được tôi nhìn thấy ảnh chụp; tôi chỉ biết nó mở không crash ở /menu /kynang /chetao. | 0 |
| 507 | Module | PhongWorld — phản hồi chat | Khi tôi tương tác với PhongWorld, phản hồi trên chat ngắn, nhiều dòng tiếng Việt nhưng đôi chỗ còn lẫn quyền admin. | 1 |
| 508 | Module | PhongWorld — hướng dẫn cho tân thủ | Tôi không thấy PhongWorld có 1 trang hướng dẫn (book) in-game; phải tự gõ lệnh thử. | 0 |
| 509 | Module | PhongWorld — đồng nhất ngôn ngữ | Tên lệnh không dấu /menu /tuvi nhưng thông báo có dấu — dễ hiểu, nhưng tôi thấy vài dòng còn tiếng Anh/VI lẫn kiểu 'PhongCore'. | 1 |
| 510 | Module | PhongWorld — ảnh hưởng hiệu năng | Server báo TPS 18.8–19.5 lúc idle; tôi không thấy lag khi mở GUI PhongWorld. | 1 |
| 511 | Module | PhongWorld — quyền truy cập | Tôi là op nên thấy hết; không biết người chơi thường có bị chặn oan ở PhongWorld không. | 0 |
| 512 | Module | PhongWorld — khoảng trống nội dung | 22 phút tôi chưa thấy nội dung dài hạn nào của PhongWorld (nhiệm vụ, boss, chuỗi sự kiện) hoàn thành được. | 0 |
| 513 | Module | PhongOps — cảm giác khi vào | Tôi không biết PhongOps đang làm gì trên server; không có lời chào hay hướng dẫn nào giới thiệu PhongOps. | 0 |
| 514 | Module | PhongOps — hiển thị UI | Giao diện của PhongOps chưa được tôi nhìn thấy ảnh chụp; tôi chỉ biết nó mở không crash ở /menu /kynang /chetao. | 0 |
| 515 | Module | PhongOps — phản hồi chat | Khi tôi tương tác với PhongOps, phản hồi trên chat ngắn, nhiều dòng tiếng Việt nhưng đôi chỗ còn lẫn quyền admin. | 1 |
| 516 | Module | PhongOps — hướng dẫn cho tân thủ | Tôi không thấy PhongOps có 1 trang hướng dẫn (book) in-game; phải tự gõ lệnh thử. | 0 |
| 517 | Module | PhongOps — đồng nhất ngôn ngữ | Tên lệnh không dấu /menu /tuvi nhưng thông báo có dấu — dễ hiểu, nhưng tôi thấy vài dòng còn tiếng Anh/VI lẫn kiểu 'PhongCore'. | 1 |
| 518 | Module | PhongOps — ảnh hưởng hiệu năng | Server báo TPS 18.8–19.5 lúc idle; tôi không thấy lag khi mở GUI PhongOps. | 1 |
| 519 | Module | PhongOps — quyền truy cập | Tôi là op nên thấy hết; không biết người chơi thường có bị chặn oan ở PhongOps không. | 0 |
| 520 | Module | PhongOps — khoảng trống nội dung | 22 phút tôi chưa thấy nội dung dài hạn nào của PhongOps (nhiệm vụ, boss, chuỗi sự kiện) hoàn thành được. | 0 |
| 521 | Module | PhongBot — cảm giác khi vào | Tôi không biết PhongBot đang làm gì trên server; không có lời chào hay hướng dẫn nào giới thiệu PhongBot. | 0 |
| 522 | Module | PhongBot — hiển thị UI | Giao diện của PhongBot chưa được tôi nhìn thấy ảnh chụp; tôi chỉ biết nó mở không crash ở /menu /kynang /chetao. | 0 |
| 523 | Module | PhongBot — phản hồi chat | Khi tôi tương tác với PhongBot, phản hồi trên chat ngắn, nhiều dòng tiếng Việt nhưng đôi chỗ còn lẫn quyền admin. | 1 |
| 524 | Module | PhongBot — hướng dẫn cho tân thủ | Tôi không thấy PhongBot có 1 trang hướng dẫn (book) in-game; phải tự gõ lệnh thử. | 0 |
| 525 | Module | PhongBot — đồng nhất ngôn ngữ | Tên lệnh không dấu /menu /tuvi nhưng thông báo có dấu — dễ hiểu, nhưng tôi thấy vài dòng còn tiếng Anh/VI lẫn kiểu 'PhongCore'. | 1 |
| 526 | Module | PhongBot — ảnh hưởng hiệu năng | Server báo TPS 18.8–19.5 lúc idle; tôi không thấy lag khi mở GUI PhongBot. | 1 |
| 527 | Module | PhongBot — quyền truy cập | Tôi là op nên thấy hết; không biết người chơi thường có bị chặn oan ở PhongBot không. | 0 |
| 528 | Module | PhongBot — khoảng trống nội dung | 22 phút tôi chưa thấy nội dung dài hạn nào của PhongBot (nhiệm vụ, boss, chuỗi sự kiện) hoàn thành được. | 0 |
| 529 | Module | PhongNpc — cảm giác khi vào | Tôi không biết PhongNpc đang làm gì trên server; không có lời chào hay hướng dẫn nào giới thiệu PhongNpc. | 0 |
| 530 | Module | PhongNpc — hiển thị UI | Giao diện của PhongNpc chưa được tôi nhìn thấy ảnh chụp; tôi chỉ biết nó mở không crash ở /menu /kynang /chetao. | 0 |
| 531 | Module | PhongNpc — phản hồi chat | Khi tôi tương tác với PhongNpc, phản hồi trên chat ngắn, nhiều dòng tiếng Việt nhưng đôi chỗ còn lẫn quyền admin. | 1 |
| 532 | Module | PhongNpc — hướng dẫn cho tân thủ | Tôi không thấy PhongNpc có 1 trang hướng dẫn (book) in-game; phải tự gõ lệnh thử. | 0 |
| 533 | Module | PhongNpc — đồng nhất ngôn ngữ | Tên lệnh không dấu /menu /tuvi nhưng thông báo có dấu — dễ hiểu, nhưng tôi thấy vài dòng còn tiếng Anh/VI lẫn kiểu 'PhongCore'. | 1 |
| 534 | Module | PhongNpc — ảnh hưởng hiệu năng | Server báo TPS 18.8–19.5 lúc idle; tôi không thấy lag khi mở GUI PhongNpc. | 1 |
| 535 | Module | PhongNpc — quyền truy cập | Tôi là op nên thấy hết; không biết người chơi thường có bị chặn oan ở PhongNpc không. | 0 |
| 536 | Module | PhongNpc — khoảng trống nội dung | 22 phút tôi chưa thấy nội dung dài hạn nào của PhongNpc (nhiệm vụ, boss, chuỗi sự kiện) hoàn thành được. | 0 |
| 537 | Dòng thời gian | 21:18:23 (L1) [bootstrap] Running Java 25 (Java HotSpot(TM) 64-Bit Server VM 25.0.4+ | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 538 | Dòng thời gian | 21:18:23 (L2) [bootstrap] Loading Paper 1.21.11-133-ver/1.21.11@55000b1 (2026-12-12T | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 539 | Dòng thời gian | 21:18:25 (L3) [PluginInitializerManager] Initializing plugins... | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 540 | Dòng thời gian | 21:18:26 (L4) [PluginRemapper] Remapping plugin 'plugins\PhongEconomy-1.0.0.jar'... | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 541 | Dòng thời gian | 21:18:28 (L5) [PluginRemapper] Done remapping plugin 'plugins\PhongEconomy-1.0.0.jar | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 542 | Dòng thời gian | 21:18:34 (L6) [PluginInitializerManager] Initialized 32 plugins | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 543 | Dòng thời gian | 21:18:34 (L7) [PluginInitializerManager] Paper plugins (3): | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 544 | Dòng thời gian | 21:18:34 (L9) [PluginInitializerManager] Bukkit plugins (29): | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 545 | Dòng thời gian | 21:18:54 (L11) Environment: Environment[sessionHost=https://sessionserver.mojang.com, | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 546 | Dòng thời gian | 21:18:54 (L12) [ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry] Init | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 547 | Dòng thời gian | 21:18:56 (L13) [ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry] Fini | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 548 | Dòng thời gian | 21:19:02 (L14) Couldn't parse data file 'mcs:temples/root' from 'mcs:advancement/temp | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 549 | Dòng thời gian | 21:19:02 (L15) Loaded 1470 recipes | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 550 | Dòng thời gian | 21:19:02 (L16) Failed to load function mcs:intended_features/azalea | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 551 | Dòng thời gian | 21:19:02 (L35) Couldn't load advancements: [mcs:grotto/root, mcs:buddha/root, mcs:cas | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 552 | Dòng thời gian | 21:19:02 (L36) Loaded 1584 advancements | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 553 | Dòng thời gian | 21:19:02 (L37) Starting minecraft server version 1.21.11 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 554 | Dòng thời gian | 21:19:02 (L38) Loading properties | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 555 | Dòng thời gian | 21:19:03 (L39) This server is running Paper version 1.21.11-133-ver/1.21.11@55000b1 ( | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 556 | Dòng thời gian | 21:19:03 (L40) [spark] This server bundles the spark profiler. For more information p | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 557 | Dòng thời gian | 21:19:03 (L41) Server Ping Player Sample Count: 12 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 558 | Dòng thời gian | 21:19:03 (L42) Using 4 threads for Netty based IO | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 559 | Dòng thời gian | 21:19:04 (L43) [MoonriseCommon] Paper is using 3 worker threads, 1 I/O threads | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 560 | Dòng thời gian | 21:19:04 (L44) Default game type: SURVIVAL | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 561 | Dòng thời gian | 21:19:04 (L45) Generating keypair | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 562 | Dòng thời gian | 21:19:05 (L46) Starting Minecraft server on *:25578 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 563 | Dòng thời gian | 21:19:05 (L47) Paper: Using Java compression from Velocity. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 564 | Dòng thời gian | 21:19:05 (L48) Paper: Using Java cipher from Velocity. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 565 | Dòng thời gian | 21:19:06 (L49) [SpigotLibraryLoader] [AuthMe] Loading 15 libraries... please wait | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 566 | Dòng thời gian | 21:19:08 (L50) [SpigotLibraryLoader] [AuthMe] Loaded library C:\Users\ASUS\Desktop\TN | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 567 | Dòng thời gian | 21:19:08 (L51) [SpigotLibraryLoader] [AuthMe] Loaded library C:\Users\ASUS\Desktop\TN | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 568 | Dòng thời gian | 21:19:08 (L52) [SpigotLibraryLoader] [AuthMe] Loaded library C:\Users\ASUS\Desktop\TN | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 569 | Dòng thời gian | 21:19:08 (L53) [SpigotLibraryLoader] [AuthMe] Loaded library C:\Users\ASUS\Desktop\TN | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 570 | Dòng thời gian | 21:19:08 (L54) [SpigotLibraryLoader] [AuthMe] Loaded library C:\Users\ASUS\Desktop\TN | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 571 | Dòng thời gian | 21:19:08 (L55) [SpigotLibraryLoader] [AuthMe] Loaded library C:\Users\ASUS\Desktop\TN | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 572 | Dòng thời gian | 21:19:08 (L56) [SpigotLibraryLoader] [AuthMe] Loaded library C:\Users\ASUS\Desktop\TN | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 573 | Dòng thời gian | 21:19:08 (L57) [SpigotLibraryLoader] [AuthMe] Loaded library C:\Users\ASUS\Desktop\TN | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 574 | Dòng thời gian | 21:19:08 (L58) [SpigotLibraryLoader] [AuthMe] Loaded library C:\Users\ASUS\Desktop\TN | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 575 | Dòng thời gian | 21:19:08 (L59) [SpigotLibraryLoader] [AuthMe] Loaded library C:\Users\ASUS\Desktop\TN | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 576 | Dòng thời gian | 21:19:08 (L60) [SpigotLibraryLoader] [AuthMe] Loaded library C:\Users\ASUS\Desktop\TN | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 577 | Dòng thời gian | 21:19:08 (L61) [SpigotLibraryLoader] [AuthMe] Loaded library C:\Users\ASUS\Desktop\TN | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 578 | Dòng thời gian | 21:19:08 (L62) [SpigotLibraryLoader] [AuthMe] Loaded library C:\Users\ASUS\Desktop\TN | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 579 | Dòng thời gian | 21:19:08 (L63) [SpigotLibraryLoader] [AuthMe] Loaded library C:\Users\ASUS\Desktop\TN | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 580 | Dòng thời gian | 21:19:08 (L64) [SpigotLibraryLoader] [AuthMe] Loaded library C:\Users\ASUS\Desktop\TN | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 581 | Dòng thời gian | 21:19:08 (L65) [SpigotLibraryLoader] [AuthMe] Loaded library C:\Users\ASUS\Desktop\TN | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 582 | Dòng thời gian | 21:19:08 (L66) [SpigotLibraryLoader] [AuthMe] Loaded library C:\Users\ASUS\Desktop\TN | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 583 | Dòng thời gian | 21:19:08 (L67) [SpigotLibraryLoader] [AuthMe] Loaded library C:\Users\ASUS\Desktop\TN | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 584 | Dòng thời gian | 21:19:08 (L68) [SpigotLibraryLoader] [AuthMe] Loaded library C:\Users\ASUS\Desktop\TN | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 585 | Dòng thời gian | 21:19:08 (L69) [SpigotLibraryLoader] [AuthMe] Loaded library C:\Users\ASUS\Desktop\TN | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 586 | Dòng thời gian | 21:19:08 (L70) [SpigotLibraryLoader] [AuthMe] Loaded library C:\Users\ASUS\Desktop\TN | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 587 | Dòng thời gian | 21:19:08 (L71) [SpigotLibraryLoader] [AuthMe] Loaded library C:\Users\ASUS\Desktop\TN | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 588 | Dòng thời gian | 21:19:08 (L72) [SpigotLibraryLoader] [AuthMe] Loaded library C:\Users\ASUS\Desktop\TN | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 589 | Dòng thời gian | 21:19:08 (L73) [SpigotLibraryLoader] [AuthMe] Loaded library C:\Users\ASUS\Desktop\TN | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 590 | Dòng thời gian | 21:19:08 (L74) [SpigotLibraryLoader] [AuthMe] Loaded library C:\Users\ASUS\Desktop\TN | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 591 | Dòng thời gian | 21:19:08 (L75) [SpigotLibraryLoader] [AuthMe] Loaded library C:\Users\ASUS\Desktop\TN | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 592 | Dòng thời gian | 21:19:08 (L76) [SpigotLibraryLoader] [AuthMe] Loaded library C:\Users\ASUS\Desktop\TN | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 593 | Dòng thời gian | 21:19:08 (L77) [SpigotLibraryLoader] [AuthMe] Loaded library C:\Users\ASUS\Desktop\TN | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 594 | Dòng thời gian | 21:19:08 (L78) [SpigotLibraryLoader] [AuthMe] Loaded library C:\Users\ASUS\Desktop\TN | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 595 | Dòng thời gian | 21:19:08 (L79) [SpigotLibraryLoader] [AuthMe] Loaded library C:\Users\ASUS\Desktop\TN | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 596 | Dòng thời gian | 21:19:08 (L80) [SpigotLibraryLoader] [AuthMe] Loaded library C:\Users\ASUS\Desktop\TN | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 597 | Dòng thời gian | 21:19:08 (L81) [SpigotLibraryLoader] [AuthMe] Loaded library C:\Users\ASUS\Desktop\TN | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 598 | Dòng thời gian | 21:19:08 (L82) [SpigotLibraryLoader] [AuthMe] Loaded library C:\Users\ASUS\Desktop\TN | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 599 | Dòng thời gian | 21:19:08 (L83) [SpigotLibraryLoader] [PhongCore] Loading 1 libraries... please wait | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 600 | Dòng thời gian | 21:19:08 (L84) [SpigotLibraryLoader] [PhongCore] Loaded library C:\Users\ASUS\Desktop | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 601 | Dòng thời gian | 21:19:08 (L85) [SpigotLibraryLoader] [MythicMobs] Loading 4 libraries... please wait | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 602 | Dòng thời gian | 21:19:09 (L86) [SpigotLibraryLoader] [MythicMobs] Loaded library C:\Users\ASUS\Deskto | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 603 | Dòng thời gian | 21:19:09 (L87) [SpigotLibraryLoader] [MythicMobs] Loaded library C:\Users\ASUS\Deskto | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 604 | Dòng thời gian | 21:19:09 (L88) [SpigotLibraryLoader] [MythicMobs] Loaded library C:\Users\ASUS\Deskto | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 605 | Dòng thời gian | 21:19:09 (L89) [SpigotLibraryLoader] [MythicMobs] Loaded library C:\Users\ASUS\Deskto | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 606 | Dòng thời gian | 21:19:09 (L90) [SpigotLibraryLoader] [MythicMobs] Loaded library C:\Users\ASUS\Deskto | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 607 | Dòng thời gian | 21:19:09 (L91) [SpigotLibraryLoader] [MythicMobs] Loaded library C:\Users\ASUS\Deskto | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 608 | Dòng thời gian | 21:19:09 (L92) [SpigotLibraryLoader] [MythicMobs] Loaded library C:\Users\ASUS\Deskto | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 609 | Dòng thời gian | 21:19:09 (L93) [SpigotLibraryLoader] [MythicMobs] Loaded library C:\Users\ASUS\Deskto | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 610 | Dòng thời gian | 21:19:09 (L94) [SpigotLibraryLoader] [MythicMobs] Loaded library C:\Users\ASUS\Deskto | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 611 | Dòng thời gian | 21:19:09 (L95) [SpigotLibraryLoader] [MythicMobs] Loaded library C:\Users\ASUS\Deskto | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 612 | Dòng thời gian | 21:19:09 (L96) [SpigotLibraryLoader] [MythicMobs] Loaded library C:\Users\ASUS\Deskto | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 613 | Dòng thời gian | 21:19:09 (L97) [SpigotLibraryLoader] [MythicMobs] Loaded library C:\Users\ASUS\Deskto | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 614 | Dòng thời gian | 21:19:09 (L98) [SpigotLibraryLoader] [MythicMobs] Loaded library C:\Users\ASUS\Deskto | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 615 | Dòng thời gian | 21:19:09 (L99) [SpigotLibraryLoader] [MythicMobs] Loaded library C:\Users\ASUS\Deskto | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 616 | Dòng thời gian | 21:19:09 (L100) [SpigotLibraryLoader] [MythicMobs] Loaded library C:\Users\ASUS\Deskto | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 617 | Dòng thời gian | 21:19:09 (L101) [SpigotLibraryLoader] [MythicMobs] Loaded library C:\Users\ASUS\Deskto | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 618 | Dòng thời gian | 21:19:09 (L102) [SpigotLibraryLoader] [MythicMobs] Loaded library C:\Users\ASUS\Deskto | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 619 | Dòng thời gian | 21:19:09 (L103) [SpigotLibraryLoader] [MythicMobs] Loaded library C:\Users\ASUS\Deskto | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 620 | Dòng thời gian | 21:19:10 (L104) [SpigotLibraryLoader] [CoreProtect] Loading 1 libraries... please wait | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 621 | Dòng thời gian | 21:19:10 (L105) [SpigotLibraryLoader] [CoreProtect] Loaded library C:\Users\ASUS\Deskt | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 622 | Dòng thời gian | 21:19:12 (L106) [SpigotLibraryLoader] [AuraSkills] Loading 3 libraries... please wait | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 623 | Dòng thời gian | 21:19:14 (L107) [SpigotLibraryLoader] [AuraSkills] Loaded library C:\Users\ASUS\Deskto | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 624 | Dòng thời gian | 21:19:14 (L108) [SpigotLibraryLoader] [AuraSkills] Loaded library C:\Users\ASUS\Deskto | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 625 | Dòng thời gian | 21:19:14 (L109) [SpigotLibraryLoader] [AuraSkills] Loaded library C:\Users\ASUS\Deskto | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 626 | Dòng thời gian | 21:19:14 (L110) [SpigotLibraryLoader] [AuraSkills] Loaded library C:\Users\ASUS\Deskto | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 627 | Dòng thời gian | 21:19:14 (L111) [SpigotLibraryLoader] [AuraSkills] Loaded library C:\Users\ASUS\Deskto | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 628 | Dòng thời gian | 21:19:14 (L112) [SpigotLibraryLoader] [AuraSkills] Loaded library C:\Users\ASUS\Deskto | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 629 | Dòng thời gian | 21:19:14 (L113) [SpigotLibraryLoader] [AuraSkills] Loaded library C:\Users\ASUS\Deskto | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 630 | Dòng thời gian | 21:19:14 (L114) [SpigotLibraryLoader] [AuraSkills] Loaded library C:\Users\ASUS\Deskto | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 631 | Dòng thời gian | 21:19:14 (L115) [SpigotLibraryLoader] [AuraSkills] Loaded library C:\Users\ASUS\Deskto | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 632 | Dòng thời gian | 21:19:14 (L116) [SpigotLibraryLoader] [AuraSkills] Loaded library C:\Users\ASUS\Deskto | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 633 | Dòng thời gian | 21:19:14 (L117) [SpigotLibraryLoader] [AuraSkills] Loaded library C:\Users\ASUS\Deskto | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 634 | Dòng thời gian | 21:19:14 (L118) [SpigotLibraryLoader] [AuraSkills] Loaded library C:\Users\ASUS\Deskto | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 635 | Dòng thời gian | 21:19:14 (L119) [SpigotLibraryLoader] [AuraSkills] Loaded library C:\Users\ASUS\Deskto | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 636 | Dòng thời gian | 21:19:14 (L120) [SpigotLibraryLoader] [AuraSkills] Loaded library C:\Users\ASUS\Deskto | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 637 | Dòng thời gian | 21:19:14 (L121) [SpigotLibraryLoader] [AuraSkills] Loaded library C:\Users\ASUS\Deskto | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 638 | Dòng thời gian | 21:19:14 (L122) [SpigotLibraryLoader] [AuraSkills] Loaded library C:\Users\ASUS\Deskto | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 639 | Dòng thời gian | 21:19:14 (L123) [SpigotLibraryLoader] [AuraSkills] Loaded library C:\Users\ASUS\Deskto | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 640 | Dòng thời gian | 21:19:14 (L124) [SpigotLibraryLoader] [AuraSkills] Loaded library C:\Users\ASUS\Deskto | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 641 | Dòng thời gian | 21:19:14 (L125) [SpigotLibraryLoader] [AuraSkills] Loaded library C:\Users\ASUS\Deskto | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 642 | Dòng thời gian | 21:19:14 (L126) [SpigotLibraryLoader] [AuraSkills] Loaded library C:\Users\ASUS\Deskto | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 643 | Dòng thời gian | 21:19:14 (L127) [SpigotLibraryLoader] [AuraSkills] Loaded library C:\Users\ASUS\Deskto | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 644 | Dòng thời gian | 21:19:14 (L128) [PlaceholderAPI] Loading server plugin PlaceholderAPI v2.12.3 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 645 | Dòng thời gian | 21:19:14 (L129) [LuckPerms] Loading server plugin LuckPerms v5.5.95 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 646 | Dòng thời gian | 21:19:16 (L130) [LuckPerms] Loading configuration... | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 647 | Dòng thời gian | 21:19:16 (L131) [Vault] Loading server plugin Vault v2.21.1 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 648 | Dòng thời gian | 21:19:16 (L132) [Essentials] Loading server plugin Essentials v2.22.1 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 649 | Dòng thời gian | 21:19:16 (L133) [WorldEdit] Loading server plugin WorldEdit v7.4.7-beta-01+113916974 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 650 | Dòng thời gian | 21:19:19 (L134) Got request to register class com.sk89q.worldedit.bukkit.BukkitServerI | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 651 | Dòng thời gian | 21:19:19 (L135) [AuthMe] Loading server plugin AuthMe v6.1.0-b2795 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 652 | Dòng thời gian | 21:19:19 (L136) [WorldGuard] Loading server plugin WorldGuard v7.0.17+2370-e42d8bc | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 653 | Dòng thời gian | 21:19:19 (L137) [PhongCore] Loading server plugin PhongCore v2.0.0 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 654 | Dòng thời gian | 21:19:19 (L138) [MythicMobs] Loading server plugin MythicMobs v5.14.0-SNAPSHOT-local | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 655 | Dòng thời gian | 21:19:19 (L139) [LumineUtils] (io.lumine.mythic.bukkit.utils.) is bound to plugin Myth | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 656 | Dòng thời gian | 21:19:19 (L140) [MythicMobs] §x§f§f§0§0§0§0M§x§f§f§6§d§0§0y§x§f§f§d§a§0§0t§x§b§6§f§f§0 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 657 | Dòng thời gian | 21:19:19 (L141) [PhongRpg] Loading server plugin PhongRpg v2.0.0 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 658 | Dòng thời gian | 21:19:19 (L142) [PhongSkills] Loading server plugin PhongSkills v1.0.0 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 659 | Dòng thời gian | 21:19:19 (L143) [PhongEconomy] Loading server plugin PhongEconomy v1.0.0 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 660 | Dòng thời gian | 21:19:19 (L144) [PhongCraft] Loading server plugin PhongCraft v1.0.0 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 661 | Dòng thời gian | 21:19:19 (L145) [Quests] Loading server plugin Quests v5.3.2-b570 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 662 | Dòng thời gian | 21:19:19 (L146) [BetterModel] Loading server plugin BetterModel v3.9.0-SNAPSHOT-564 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 663 | Dòng thời gian | 21:19:20 (L147) [GrimAC] Loading server plugin GrimAC v2.3.75-71a1e59 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 664 | Dòng thời gian | 21:19:21 (L148) [GrimAC] Loading PacketEvents... | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 665 | Dòng thời gian | 21:19:22 (L149) [packetevents] Loading packetevents... | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 666 | Dòng thời gian | 21:19:25 (L150) [packetevents] Loading block mappings for V_26_4/24... | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 667 | Dòng thời gian | 21:19:26 (L151) [packetevents] Finished loading block mappings for V_26_4/24 in 918.19 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 668 | Dòng thời gian | 21:19:27 (L152) [packetevents] Loaded packetevents v2.15.2+15c3cc2-SNAPSHOT for GrimAC | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 669 | Dòng thời gian | 21:19:27 (L153) [packetevents] Loading block mappings for V_1_21_9/20... | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 670 | Dòng thời gian | 21:19:28 (L154) [PhongBoss] Loading server plugin PhongBoss v1.0.0 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 671 | Dòng thời gian | 21:19:28 (L155) [CoreProtect] Loading server plugin CoreProtect v25.0 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 672 | Dòng thời gian | 21:19:28 (L156) [Veinminer] Loading server plugin Veinminer v2.14.1 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 673 | Dòng thời gian | 21:19:28 (L157) [Veinminer] Detected platform: Paper | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 674 | Dòng thời gian | 21:19:28 (L158) [packetevents] Finished loading block mappings for V_1_21_9/20 in 788. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 675 | Dòng thời gian | 21:19:29 (L159) [TimberReplant] Loading server plugin TimberReplant v1.2 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 676 | Dòng thời gian | 21:19:29 (L160) [PhongWorld] Loading server plugin PhongWorld v1.0.0 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 677 | Dòng thời gian | 21:19:29 (L161) [PhongOps] Loading server plugin PhongOps v1.0.0 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 678 | Dòng thời gian | 21:19:29 (L162) [PhongNpc] Loading server plugin PhongNpc v1.0.0 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 679 | Dòng thời gian | 21:19:29 (L163) [PhongGuard] Loading server plugin PhongGuard v2.0.0 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 680 | Dòng thời gian | 21:19:29 (L164) [PhongBot] Loading server plugin PhongBot v1.0.0 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 681 | Dòng thời gian | 21:19:29 (L165) [LANBroadcaster] Loading server plugin LANBroadcaster v2.4.0 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 682 | Dòng thời gian | 21:19:29 (L166) [ItemEdit] Loading server plugin ItemEdit v4.0.2 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 683 | Dòng thời gian | 21:19:29 (L167) [GriefPrevention] Loading server plugin GriefPrevention v16.18.7 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 684 | Dòng thời gian | 21:19:29 (L168) [GravesX] Loading server plugin GravesX v2026.4.9.3 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 685 | Dòng thời gian | 21:19:29 (L169) [GravesX] [Modules] No module jars found in plugins\GravesX\modules | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 686 | Dòng thời gian | 21:19:29 (L170) [EssentialsChat] Loading server plugin EssentialsChat v2.22.1 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 687 | Dòng thời gian | 21:19:29 (L171) [BlueMap] Loading server plugin BlueMap v5.16 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 688 | Dòng thời gian | 21:19:29 (L172) [AuraSkills] Loading server plugin AuraSkills v2.4.2 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 689 | Dòng thời gian | 21:19:29 (L173) Server permissions file permissions.yml is empty, ignoring it | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 690 | Dòng thời gian | 21:19:29 (L174) [LuckPerms] Enabling LuckPerms v5.5.95 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 691 | Dòng thời gian | 21:19:30 (L175) __ | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 692 | Dòng thời gian | 21:19:30 (L176) |    |__)   LuckPerms v5.5.95 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 693 | Dòng thời gian | 21:19:30 (L177) |___ |      Running on Bukkit - Paper | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 694 | Dòng thời gian | 21:19:30 (L178)  | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 695 | Dòng thời gian | 21:19:30 (L179) [LuckPerms] Loading storage provider... [H2] | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 696 | Dòng thời gian | 21:19:31 (L180) [LuckPerms] Loading internal permission managers... | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 697 | Dòng thời gian | 21:19:32 (L181) [LuckPerms] Performing initial data load... | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 698 | Dòng thời gian | 21:19:32 (L182) [LuckPerms] Successfully enabled. (took 2996ms) | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 699 | Dòng thời gian | 21:19:32 (L183) [Vault] Enabling Vault v2.21.1 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 700 | Dòng thời gian | 21:19:32 (L184) [Vault] Enabled Version 2.21.1 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 701 | Dòng thời gian | 21:19:32 (L185) [LuckPerms] Registered Vault permission & chat hook. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 702 | Dòng thời gian | 21:19:32 (L186) [WorldEdit] Enabling WorldEdit v7.4.7-beta-01+113916974 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 703 | Dòng thời gian | 21:19:32 (L187) Registering commands with com.sk89q.worldedit.bukkit.BukkitServerInter | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 704 | Dòng thời gian | 21:19:33 (L188) WEPIF: Vault detected! Using Vault for permissions | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 705 | Dòng thời gian | 21:19:34 (L189) Using com.sk89q.worldedit.bukkit.adapter.impl.v1_21_11.PaperweightAdap | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 706 | Dòng thời gian | 21:19:34 (L190) [Veinminer] Enabling Veinminer v2.14.1 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 707 | Dòng thời gian | 21:19:34 (L191) **** SERVER IS RUNNING IN OFFLINE/INSECURE MODE! | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 708 | Dòng thời gian | 21:19:34 (L192) The server will make no attempt to authenticate usernames. Beware. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 709 | Dòng thời gian | 21:19:34 (L193) While this makes the game possible to play without internet access, it | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 710 | Dòng thời gian | 21:19:34 (L194) To change this, set "online-mode" to "true" in the server.properties f | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 711 | Dòng thời gian | 21:19:34 (L195) Preparing level "world" | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 712 | Dòng thời gian | 21:19:35 (L196) [de.miraculixx.veinminer.Veinminer] veinminer is up to date | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 713 | Dòng thời gian | 21:19:37 (L197) Loading 1523 persistent chunks for world 'minecraft:overworld'... | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 714 | Dòng thời gian | 21:19:37 (L198) Preparing spawn area: 0% | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 715 | Dòng thời gian | 21:19:38 (L199) Preparing spawn area: 0% | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 716 | Dòng thời gian | 21:19:38 (L200) Preparing spawn area: 0% | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 717 | Dòng thời gian | 21:19:39 (L201) Preparing spawn area: 0% | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 718 | Dòng thời gian | 21:19:39 (L202) Preparing spawn area: 0% | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 719 | Dòng thời gian | 21:19:40 (L203) Preparing spawn area: 0% | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 720 | Dòng thời gian | 21:19:40 (L204) Preparing spawn area: 0% | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 721 | Dòng thời gian | 21:19:41 (L205) Preparing spawn area: 0% | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 722 | Dòng thời gian | 21:19:41 (L206) Preparing spawn area: 0% | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 723 | Dòng thời gian | 21:19:45 (L207) Prepared spawn area in 7783 ms | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 724 | Dòng thời gian | 21:19:45 (L208) Loading 0 persistent chunks for world 'minecraft:the_nether'... | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 725 | Dòng thời gian | 21:19:45 (L209) Prepared spawn area in 5 ms | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 726 | Dòng thời gian | 21:19:45 (L210) Loading 0 persistent chunks for world 'minecraft:the_end'... | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 727 | Dòng thời gian | 21:19:45 (L211) Preparing spawn area: 100% | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 728 | Dòng thời gian | 21:19:45 (L212) Prepared spawn area in 11 ms | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 729 | Dòng thời gian | 21:19:45 (L213) Done preparing level "world" (10.846s) | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 730 | Dòng thời gian | 21:19:45 (L214) [PlaceholderAPI] Enabling PlaceholderAPI v2.12.3 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 731 | Dòng thời gian | 21:19:45 (L215) [PlaceholderAPI] Fetching available expansion information... | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 732 | Dòng thời gian | 21:19:45 (L216) [PlaceholderAPI] Successfully registered internal expansion: vaultunlo | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 733 | Dòng thời gian | 21:19:45 (L217) [Essentials] Enabling Essentials v2.22.1 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 734 | Dòng thời gian | 21:19:46 (L218) [Essentials] Attempting to convert old kits in config.yml to new kits. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 735 | Dòng thời gian | 21:19:46 (L219) [Essentials] No kits found to migrate. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 736 | Dòng thời gian | 21:19:46 (L220) [Essentials] Selected Paper Known Commands Provider as the provider fo | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 737 | Dòng thời gian | 21:19:46 (L221) [Essentials] Selected Paper Biome Key Provider as the provider for Bio | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 738 | Dòng thời gian | 21:19:46 (L222) [Essentials] Selected 1.20.6+ Potion Meta Provider as the provider for | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 739 | Dòng thời gian | 21:19:46 (L223) [Essentials] Selected Paper Container Provider as the provider for Con | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 740 | Dòng thời gian | 21:19:46 (L224) [Essentials] Selected 1.20.5+ Banner Data Provider as the provider for | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 741 | Dòng thời gian | 21:19:46 (L225) [Essentials] Selected 1.21.4+ Sync Commands Provider as the provider f | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 742 | Dòng thời gian | 21:19:46 (L226) [Essentials] Selected 1.12.2+ Player Locale Provider as the provider f | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 743 | Dòng thời gian | 21:19:46 (L227) [Essentials] Selected Legacy Biome Name Provider as the provider for B | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 744 | Dòng thời gian | 21:19:47 (L228) [Essentials] Selected Paper Material Tag Provider as the provider for  | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 745 | Dòng thời gian | 21:19:47 (L229) [Essentials] Selected Reflection Online Mode Provider as the provider  | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 746 | Dòng thời gian | 21:19:47 (L230) [Essentials] Selected 1.8.3+ Spawner Item Provider as the provider for | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 747 | Dòng thời gian | 21:19:47 (L231) [Essentials] Selected 1.21+ InventoryView Interface ABI Provider as th | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 748 | Dòng thời gian | 21:19:47 (L232) [Essentials] Selected Modern (Registry-based) PatternType Provider as  | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 749 | Dòng thời gian | 21:19:47 (L233) [Essentials] Selected 1.11+ Item Unbreakable Provider as the provider  | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 750 | Dòng thời gian | 21:19:47 (L234) [Essentials] Selected 1.13+ Spawn Egg Provider as the provider for Spa | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 751 | Dòng thời gian | 21:19:47 (L235) [Essentials] Selected 1.14.4+ Persistent Data Container Provider as th | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 752 | Dòng thời gian | 21:19:47 (L236) [Essentials] Selected Paper Server State Provider as the provider for  | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 753 | Dòng thời gian | 21:19:47 (L237) [Essentials] Selected Paper 1.13+ Tile Entity Provider as the provider | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 754 | Dòng thời gian | 21:19:47 (L238) [Essentials] Selected 1.14+ Sign Data Provider as the provider for Sig | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 755 | Dòng thời gian | 21:19:47 (L239) [Essentials] Selected 1.17.1+ World Info Provider as the provider for  | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 756 | Dòng thời gian | 21:19:47 (L240) [Essentials] Selected Reflection Formatted Command Alias Provider as t | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 757 | Dòng thời gian | 21:19:47 (L241) [Essentials] Selected Paper Serialization Provider as the provider for | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 758 | Dòng thời gian | 21:19:47 (L242) [Essentials] Selected Paper Tick Count Provider as the provider for Ti | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 759 | Dòng thời gian | 21:19:47 (L243) [Essentials] Selected 1.20.4+ Damage Event Provider as the provider fo | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 760 | Dòng thời gian | 21:19:47 (L244) [Essentials] Selected 1.12+ Spawner Block Provider as the provider for | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 761 | Dòng thời gian | 21:19:47 (L245) [Essentials] Loaded 49768 items from items.json. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 762 | Dòng thời gian | 21:19:47 (L246) [Essentials] Using locale vi | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 763 | Dòng thời gian | 21:19:48 (L247) [Essentials] ServerListPingEvent: Spigot iterator API | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 764 | Dòng thời gian | 21:19:48 (L248) [Essentials] Starting Metrics. Opt-out using the global bStats config. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 765 | Dòng thời gian | 21:19:48 (L249) [Essentials] Using Vault based permissions (LuckPerms) | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 766 | Dòng thời gian | 21:19:48 (L250) [AuthMe] Enabling AuthMe v6.1.0-b2795 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 767 | Dòng thời gian | 21:19:49 (L251) [AuthMe] SQLite Setup finished | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 768 | Dòng thời gian | 21:19:49 (L252) [AuthMe] Hooked into LuckPerms! | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 769 | Dòng thời gian | 21:19:49 (L253) [AuthMe] Hooked successfully into Essentials | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 770 | Dòng thời gian | 21:19:49 (L254) [AuthMe] Essentials spawn file not found: 'C:\Users\ASUS\Desktop\TNTD_ | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 771 | Dòng thời gian | 21:19:49 (L255) [AuthMe] WARNING! The protectInventory feature requires PacketEvents!  | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 772 | Dòng thời gian | 21:19:50 (L256) [AuthMe] "AuthMe v6.1.0-b2795" has registered a listener for org.spigo | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 773 | Dòng thời gian | 21:19:50 (L257) [AuthMe] AuthMe 6.1.0 build n.2795 successfully enabled! | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 774 | Dòng thời gian | 21:19:50 (L258) [WorldGuard] Enabling WorldGuard v7.0.17+2370-e42d8bc | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 775 | Dòng thời gian | 21:19:50 (L259) [WorldGuard] (world) TNT ignition is PERMITTED. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 776 | Dòng thời gian | 21:19:50 (L260) [WorldGuard] (world) Lighters are PERMITTED. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 777 | Dòng thời gian | 21:19:50 (L261) [WorldGuard] (world) Lava fire is PERMITTED. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 778 | Dòng thời gian | 21:19:50 (L262) [WorldGuard] (world) Fire spread is UNRESTRICTED. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 779 | Dòng thời gian | 21:19:50 (L263) [WorldGuard] Loaded configuration for world 'world' | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 780 | Dòng thời gian | 21:19:50 (L264) [WorldGuard] (world_nether) TNT ignition is PERMITTED. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 781 | Dòng thời gian | 21:19:50 (L265) [WorldGuard] (world_nether) Lighters are PERMITTED. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 782 | Dòng thời gian | 21:19:50 (L266) [WorldGuard] (world_nether) Lava fire is PERMITTED. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 783 | Dòng thời gian | 21:19:50 (L267) [WorldGuard] (world_nether) Fire spread is UNRESTRICTED. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 784 | Dòng thời gian | 21:19:50 (L268) [WorldGuard] Loaded configuration for world 'world_nether' | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 785 | Dòng thời gian | 21:19:50 (L269) [WorldGuard] (world_the_end) TNT ignition is PERMITTED. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 786 | Dòng thời gian | 21:19:50 (L270) [WorldGuard] (world_the_end) Lighters are PERMITTED. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 787 | Dòng thời gian | 21:19:50 (L271) [WorldGuard] (world_the_end) Lava fire is PERMITTED. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 788 | Dòng thời gian | 21:19:50 (L272) [WorldGuard] (world_the_end) Fire spread is UNRESTRICTED. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 789 | Dòng thời gian | 21:19:50 (L273) [WorldGuard] Loaded configuration for world 'world_the_end' | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 790 | Dòng thời gian | 21:19:50 (L274) [WorldGuard] Loading region data... | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 791 | Dòng thời gian | 21:19:50 (L275) [PhongCore] Enabling PhongCore v2.0.0 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 792 | Dòng thời gian | 21:19:50 (L276) [PhongCore] PlatformAdapter: modern-1.21 | server=1.21.11-R0.1-SNAPSHO | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 793 | Dòng thời gian | 21:19:50 (L277) [PhongCore] EconomyService đã nối Vault/EssentialsX. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 794 | Dòng thời gian | 21:19:51 (L278) [PhongCore] PhongCore 2.0.0 enabled — tác giả A_PhongVN | Vault=true L | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 795 | Dòng thời gian | 21:19:51 (L279) [MythicMobs] Enabling MythicMobs v5.14.0-SNAPSHOT-local | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 796 | Dòng thời gian | 21:19:51 (L280) [MythicMobs] Loading MythicMobs for Paper (MC: 1.21.11)... | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 797 | Dòng thời gian | 21:19:51 (L281) [MythicMobs] The server is running Paper; enabled Paper exclusive func | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 798 | Dòng thời gian | 21:19:52 (L282) [MythicMobs] Mythic GriefPrevention Support has been enabled! | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 799 | Dòng thời gian | 21:19:52 (L283) [PlaceholderAPI] Successfully registered internal expansion: mythic [5 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 800 | Dòng thời gian | 21:19:52 (L284) [MythicMobs] Mythic PlaceholderAPI Support has been enabled! | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 801 | Dòng thời gian | 21:19:52 (L285) [MythicMobs] Mythic Vault Support has been enabled! | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 802 | Dòng thời gian | 21:19:52 (L286) [MythicMobs] Mythic WorldGuard Support has been enabled! | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 803 | Dòng thời gian | 21:19:54 (L287) [MythicMobs] Loading Packs... | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 804 | Dòng thời gian | 21:19:55 (L288) [MythicMobs] Loading Items... | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 805 | Dòng thời gian | 21:19:55 (L289) [MythicMobs] Loading Item Groups... | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 806 | Dòng thời gian | 21:19:55 (L290) [MythicMobs] All items loaded after 95ms! | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 807 | Dòng thời gian | 21:19:55 (L291) [MythicMobs] Loading Skills... | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 808 | Dòng thời gian | 21:19:56 (L292) [MythicMobs] Loading Drop Tables... | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 809 | Dòng thời gian | 21:19:56 (L293) [MythicMobs] Loading Random Spawns... | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 810 | Dòng thời gian | 21:19:56 (L294) [MythicMobs] Loading Spawn Blocks... | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 811 | Dòng thời gian | 21:19:56 (L295) [MythicMobs] Second passes loaded after 19ms! | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 812 | Dòng thời gian | 21:19:56 (L296) [MythicMobs] ✓ Loaded 13 mobs. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 813 | Dòng thời gian | 21:19:56 (L297) [MythicMobs] ✓ Loaded 3 vanilla mob overrides. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 814 | Dòng thời gian | 21:19:56 (L298) [MythicMobs] ✓ Loaded 0 mob stacks. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 815 | Dòng thời gian | 21:19:56 (L299) [MythicMobs] ✓ Loaded 49 skills. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 816 | Dòng thời gian | 21:19:56 (L300) [MythicMobs] ✓ Loaded 0 random spawns. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 817 | Dòng thời gian | 21:19:56 (L301) [MythicMobs] ✓ Loaded 3 mythic items. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 818 | Dòng thời gian | 21:19:56 (L302) [MythicMobs] ✓ Loaded 2 drop tables. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 819 | Dòng thời gian | 21:19:56 (L303) [MythicMobs] ✓ Loaded 0 mob spawners. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 820 | Dòng thời gian | 21:19:56 (L304) [MythicMobs] MythicMobs configuration file loaded successfully. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 821 | Dòng thời gian | 21:19:56 (L305) [MythicMobs] Loaded 0 camera path(s). | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 822 | Dòng thời gian | 21:19:56 (L306) [MythicMobs] Started up bStats Metrics | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 823 | Dòng thời gian | 21:19:56 (L307) [MythicMobs] ✓ MythicMobs v5.14.0 ( build local ) has been successfull | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 824 | Dòng thời gian | 21:19:56 (L308) [PhongRpg] Enabling PhongRpg v2.0.0 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 825 | Dòng thời gian | 21:19:56 (L309) [PlaceholderAPI] Successfully registered internal expansion: tntd [2.0 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 826 | Dòng thời gian | 21:19:56 (L310) [PhongRpg] Đã đăng ký PlaceholderAPI %tntd_*% từ PhongRpg: true | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 827 | Dòng thời gian | 21:19:56 (L311) [PhongRpg] PhongRpg 2.0.0 bật — 10 tướng, 9 bậc x 9 tầng. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 828 | Dòng thời gian | 21:19:56 (L312) [PhongSkills] Enabling PhongSkills v1.0.0 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 829 | Dòng thời gian | 21:19:56 (L313) [PhongSkills] PhongSkills 1.0.0 bật — 40 chiêu, 10 nội tại, ItemDispla | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 830 | Dòng thời gian | 21:19:56 (L314) [PhongEconomy] Enabling PhongEconomy v1.0.0 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 831 | Dòng thời gian | 21:19:56 (L315) [PhongEconomy] PhongEconomy 1.0.0 bật — tiền tệ Linh Thạch + Công Đức  | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 832 | Dòng thời gian | 21:19:57 (L316) [PhongCraft] Enabling PhongCraft v1.0.0 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 833 | Dòng thời gian | 21:19:57 (L317) [PhongCraft] CraftMachineGuard: đã đăng ký chặn Crafter (1.21). | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 834 | Dòng thời gian | 21:19:57 (L318) [PhongCraft] CraftMachineGuard: đã đăng ký chặn Grindstone (1.21). | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 835 | Dòng thời gian | 21:19:57 (L319) [PhongCraft] PhongCraft 1.0.0 bật — 27 nguyên liệu, 8 công thức, cường | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 836 | Dòng thời gian | 21:19:57 (L320) [Quests] Enabling Quests v5.3.2-b570 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 837 | Dòng thời gian | 21:19:57 (L321) [Quests] Attempting to initialize Legacy Material Support. Ignore any  | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 838 | Dòng thời gian | 21:19:57 (L322) [org.bukkit.craftbukkit.legacy.CraftLegacy] Initializing Legacy Materi | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 839 | Dòng thời gian | 21:20:31 (L323) [Quests] Loaded language vi-VN. Translations via Crowdin | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 840 | Dòng thời gian | 21:20:31 (L324) [Quests] Loading storage implementation: YAML | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 841 | Dòng thời gian | 21:20:31 (L325) [BetterModel] Enabling BetterModel v3.9.0-SNAPSHOT-564 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 842 | Dòng thời gian | 21:20:31 (L326) [BetterModel] Plugin hooks MythicMobs | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 843 | Dòng thời gian | 21:20:31 (L327) [BetterModel] This build is dev version: be careful to use it! | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 844 | Dòng thời gian | 21:20:31 (L328) [BetterModel] Build number: 564 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 845 | Dòng thời gian | 21:20:33 (L329) [GrimAC] Enabling GrimAC v2.3.75-71a1e59 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 846 | Dòng thời gian | 21:20:33 (L330) [GrimAC] Registering packets... | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 847 | Dòng thời gian | 21:20:33 (L331) [GrimAC] Registering tick schedulers... | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 848 | Dòng thời gian | 21:20:34 (L332) [grim-datastore] [grim-datastore] SQLite engine 3.49.1 — using modern  | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 849 | Dòng thời gian | 21:20:35 (L333) [grim-datastore] [v2-bootstrap] grim:grim_settings (settings): 0 migra | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 850 | Dòng thời gian | 21:20:35 (L334) [grim-datastore] [v2-bootstrap] grim:grim_violations (violations): 0 m | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 851 | Dòng thời gian | 21:20:35 (L335) [grim-datastore] [v2-bootstrap] grim:grim_checks (checks): 0 migration | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 852 | Dòng thời gian | 21:20:35 (L336) [grim-datastore] [v2-bootstrap] grim:verbose_schemas (verbose_schemas) | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 853 | Dòng thời gian | 21:20:35 (L337) [grim-datastore] [v2-bootstrap] grim:grim_sessions (sessions): 0 migra | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 854 | Dòng thời gian | 21:20:35 (L338) [grim-datastore] [v2-bootstrap] grim:grim_players (players): 0 migrati | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 855 | Dòng thời gian | 21:20:35 (L339) [grim-datastore] [v2-bootstrap] grim:server_startups (server_startups) | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 856 | Dòng thời gian | 21:20:35 (L340) [grim-datastore] [grim-datastore] storage initialized: 1 backend(s), 7 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 857 | Dòng thời gian | 21:20:35 (L341) [grim-datastore] [grim-datastore] storage startup claimed: serverName= | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 858 | Dòng thời gian | 21:20:35 (L342) [grim-datastore] [grim-datastore] History retention is configured but  | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 859 | Dòng thời gian | 21:20:35 (L343) [GrimAC] LuckPerms detected | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 860 | Dòng thời gian | 21:20:35 (L344) [PlaceholderAPI] Successfully registered internal expansion: grim [2.3 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 861 | Dòng thời gian | 21:20:35 (L345) [PhongBoss] Enabling PhongBoss v1.0.0 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 862 | Dòng thời gian | 21:20:35 (L346) [PhongBoss] PhongBoss 1.0.0 bật — 5 boss theo lịch 20:00. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 863 | Dòng thời gian | 21:20:35 (L347) [CoreProtect] Enabling CoreProtect v25.0 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 864 | Dòng thời gian | 21:20:38 (L348) [CoreProtect] CoreProtect Community Edition has been successfully enab | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 865 | Dòng thời gian | 21:20:38 (L349) [CoreProtect] Using DuckDB for data storage. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 866 | Dòng thời gian | 21:20:38 (L350) -------------------- | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 867 | Dòng thời gian | 21:20:38 (L351) [CoreProtect] Enjoy CoreProtect? Join our Discord! | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 868 | Dòng thời gian | 21:20:38 (L352) [CoreProtect] Discord: www.coreprotect.net/discord/ | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 869 | Dòng thời gian | 21:20:38 (L353) -------------------- | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 870 | Dòng thời gian | 21:20:38 (L354) [TimberReplant] Enabling TimberReplant v1.2 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 871 | Dòng thời gian | 21:20:38 (L355) [TimberReplant] TimberReplant enabled. Natural trees will fell and rep | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 872 | Dòng thời gian | 21:20:38 (L356) [PhongWorld] Enabling PhongWorld v1.0.0 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 873 | Dòng thời gian | 21:20:38 (L357) [PhongWorld] PhongWorld 1.0.0 bật — 6 cõi, cổng khóa bậc bật, 25 điểm  | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 874 | Dòng thời gian | 21:20:38 (L358) [PhongOps] Enabling PhongOps v1.0.0 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 875 | Dòng thời gian | 21:20:38 (L359) [PhongOps] Resource pack phục vụ LAN tại http://127.0.0.1:8123/tntd_re | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 876 | Dòng thời gian | 21:20:38 (L360) [PhongOps] ResourcePack: Đã bật resource pack: http://127.0.0.1:8123/t | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 877 | Dòng thời gian | 21:20:38 (L361) [PhongOps] PhongOps 1.0.0 bật — sao lưu mỗi 6h, ổ đĩa tối thiểu 5.0 GB | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 878 | Dòng thời gian | 21:20:38 (L362) [PhongNpc] Enabling PhongNpc v1.0.0 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 879 | Dòng thời gian | 21:20:39 (L363) [PhongNpc] PhongNpc 1.0.0 bật — 13 NPC, đang sống 13, TextDisplay/Item | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 880 | Dòng thời gian | 21:20:39 (L364) [PhongNpc] PhongNpc: NPC định nghĩa: 13 | Đang sống: 13 | Model: Manne | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 881 | Dòng thời gian | 21:20:39 (L365) [PhongGuard] Enabling PhongGuard v2.0.0 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 882 | Dòng thời gian | 21:20:39 (L366) [PhongGuard] "PhongGuard v2.0.0" has registered a listener for ac.grim | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 883 | Dòng thời gian | 21:20:39 (L367) [PhongGuard] Đã đăng ký GrimAC FlagEvent listener (thu thập alert, khô | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 884 | Dòng thời gian | 21:20:39 (L368) [PhongGuard] PhongGuard 2.0.0 bật — chống bot/spam/crash, lockdown=fal | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 885 | Dòng thời gian | 21:20:39 (L369) [PhongBot] Enabling PhongBot v1.0.0 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 886 | Dòng thời gian | 21:20:39 (L370) [PhongBot] KnowledgeIndex BM25: 63 đoạn từ kb_generated.jsonl | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 887 | Dòng thời gian | 21:20:39 (L371) [PhongBot] PhongBot 1.0.0 bật — AI=gemini, keys=1, action=10, KB=63, s | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 888 | Dòng thời gian | 21:20:39 (L372) [LANBroadcaster] Enabling LANBroadcaster v2.4.0 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 889 | Dòng thời gian | 21:20:39 (L373) [LANBroadcaster] Broadcasting server with port 25578 over LAN. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 890 | Dòng thời gian | 21:20:39 (L374) [ItemEdit] Enabling ItemEdit v4.0.2 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 891 | Dòng thời gian | 21:20:39 (L375) [ItemEdit] Hooking into MiniMessageAPI see https://webui.advntr.dev/ | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 892 | Dòng thời gian | 21:20:39 (L376) [ItemEdit] Selected Storage Type: YAML | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 893 | Dòng thời gian | 21:20:40 (L377) [ItemEdit] Hooking into Vault | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 894 | Dòng thời gian | 21:20:40 (L378) [ItemEdit] Hooking into PlaceHolderAPI | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 895 | Dòng thời gian | 21:20:40 (L379) [ItemEdit] placeholders: | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 896 | Dòng thời gian | 21:20:40 (L380) [ItemEdit]   %itemedit_amount_<{itemid}>_[{slot}]_[{player}]% | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 897 | Dòng thời gian | 21:20:40 (L381) [ItemEdit]     shows how many itemid player has on slot | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 898 | Dòng thời gian | 21:20:40 (L382) [ItemEdit]     <{itemid}> for item id on serveritem | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 899 | Dòng thời gian | 21:20:40 (L383) [ItemEdit]     [{slot}] for the slot where the item should be counted, | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 900 | Dòng thời gian | 21:20:40 (L384) [ItemEdit]       Values: inventory (include offhand), equip (include o | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 901 | Dòng thời gian | 21:20:40 (L385) [ItemEdit]     [{player}] for the player, by default self | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 902 | Dòng thời gian | 21:20:40 (L386) [ItemEdit]     example: %itemedit_amount_{my_item_id}_{hand}% | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 903 | Dòng thời gian | 21:20:40 (L387) [PlaceholderAPI] Successfully registered internal expansion: itemedit  | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 904 | Dòng thời gian | 21:20:40 (L388) [ItemEdit] Hooking into MythicMobs | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 905 | Dòng thời gian | 21:20:40 (L389) [ItemEdit] # Enabled (took 548 ms) | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 906 | Dòng thời gian | 21:20:40 (L390) [GriefPrevention] Enabling GriefPrevention v16.18.7 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 907 | Dòng thời gian | 21:20:40 (L391) [GriefPrevention] Finished loading configuration. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 908 | Dòng thời gian | 21:20:40 (L392) [GriefPrevention] 0 total claims loaded. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 909 | Dòng thời gian | 21:20:40 (L393) [GriefPrevention] Customizable messages loaded. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 910 | Dòng thời gian | 21:20:40 (L394) [GriefPrevention] Successfully hooked into WorldGuard. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 911 | Dòng thời gian | 21:20:40 (L395) [GriefPrevention] Finished loading data (File Mode). | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 912 | Dòng thời gian | 21:20:41 (L396) [GriefPrevention] Boot finished. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 913 | Dòng thời gian | 21:20:41 (L397) [GravesX] Enabling GravesX v2026.4.9.3 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 914 | Dòng thời gian | 21:20:41 (L398) [GravesX] Loaded 2 language file(s): en-us, vi-vn | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 915 | Dòng thời gian | 21:20:41 (L399) [GravesX] Loading Libraries for GravesX | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 916 | Dòng thời gian | 21:20:41 (L400) [GravesX] Paper v.1.21.11-133-55000b1 (MC: 1.21.11) detected. Using Bu | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 917 | Dòng thời gian | 21:20:45 (L401) [GravesX] Finished Loading Libraries for GravesX. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 918 | Dòng thời gian | 21:20:45 (L402) [GravesX] Integration: Hooked into Vault 2.21.1's permissions provider | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 919 | Dòng thời gian | 21:20:45 (L403) [GravesX] Integration: Hooked into MiniMessage. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 920 | Dòng thời gian | 21:20:45 (L404) [PlaceholderAPI] Successfully registered internal expansion: gravesx [ | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 921 | Dòng thời gian | 21:20:45 (L405) [GravesX] Integration: Hooked into PlaceholderAPI 2.12.3. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 922 | Dòng thời gian | 21:20:45 (L406) [GravesX] Compatibility: Essentials Detected, make sure you don't have | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 923 | Dòng thời gian | 21:20:45 (L407) [GravesX] Compatibility: Paper or a Paper fork detected. To ensure hol | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 924 | Dòng thời gian | 21:20:45 (L408) [GravesX] Integration: Hooked into LuckPerms 5.5.95. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 925 | Dòng thời gian | 21:20:45 (L409) [GravesX] Integration: Hooked into CoreProtect 25.0. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 926 | Dòng thời gian | 21:20:45 (L410) [com.ranull.graves.libraries.hikari.HikariDataSource] GravesX h2 - Sta | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 927 | Dòng thời gian | 21:20:46 (L411) [com.ranull.graves.libraries.hikari.pool.HikariPool] GravesX h2 - Adde | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 928 | Dòng thời gian | 21:20:46 (L412) [com.ranull.graves.libraries.hikari.HikariDataSource] GravesX h2 - Sta | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 929 | Dòng thời gian | 21:20:46 (L413) [GravesX] Cache backend: NORMAL | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 930 | Dòng thời gian | 21:20:46 (L414) [GravesX] [Modules] Loading GravesX Modules... | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 931 | Dòng thời gian | 21:20:46 (L415) [GravesX] [Modules] Detected 0 module(s). | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 932 | Dòng thời gian | 21:20:47 (L416) [GravesX] Loading bStats Metrics Manager... | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 933 | Dòng thời gian | 21:20:47 (L417) [GravesX] bStats metrics loaded: https://bstats.org/plugin/bukkit/Grav | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 934 | Dòng thời gian | 21:20:47 (L418) [GravesX] bStats legacy metrics loaded: https://bstats.org/plugin/bukk | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 935 | Dòng thời gian | 21:20:48 (L419) [EssentialsChat] Enabling EssentialsChat v2.22.1 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 936 | Dòng thời gian | 21:20:48 (L420) [GravesX] Loading grave maps... | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 937 | Dòng thời gian | 21:20:48 (L421) [GravesX] Found 0 grave maps to load into cache. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 938 | Dòng thời gian | 21:20:48 (L422) [GravesX] Loading Entity Map Cache for itemframe... | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 939 | Dòng thời gian | 21:20:48 (L423) [GravesX] Loading Entity Map Cache for armorstand... | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 940 | Dòng thời gian | 21:20:48 (L424) [GravesX] Loaded 0 entities into Entity Map Cache for itemframe. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 941 | Dòng thời gian | 21:20:48 (L425) [GravesX] Loaded 0 entities into Entity Map Cache for armorstand. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 942 | Dòng thời gian | 21:20:48 (L426) [GravesX] Loading Holograms into Hologram Map Cache... | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 943 | Dòng thời gian | 21:20:48 (L427) [GravesX] Loaded 0 Holograms into Hologram Map Cache. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 944 | Dòng thời gian | 21:20:48 (L428) [EssentialsChat] Starting Metrics. Opt-out using the global bStats con | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 945 | Dòng thời gian | 21:20:48 (L429) [BlueMap] Enabling BlueMap v5.16 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 946 | Dòng thời gian | 21:20:48 (L430) [BlueMap] Saving all worlds once, to make sure the level.dat is presen | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 947 | Dòng thời gian | 21:20:48 (L431) [GravesX] Loading Block Map cache... | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 948 | Dòng thời gian | 21:20:48 (L432) A manual (plugin-induced) save has been detected while server is confi | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 949 | Dòng thời gian | 21:20:48 (L433) [GravesX] Queued 0 Blocks into the Block Map Cache (batched by chunk). | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 950 | Dòng thời gian | 21:20:50 (L434) [AuraSkills] Enabling AuraSkills v2.4.2 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 951 | Dòng thời gian | 21:20:55 (L435) [AuraSkills] Loaded 21 message files | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 952 | Dòng thời gian | 21:20:56 (L436) [AuraSkills] Successfully registered hook LuckPerms | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 953 | Dòng thời gian | 21:20:56 (L437) [PlaceholderAPI] Successfully registered internal expansion: auraskill | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 954 | Dòng thời gian | 21:20:56 (L438) [PlaceholderAPI] Successfully registered internal expansion: aureliums | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 955 | Dòng thời gian | 21:20:56 (L439) [AuraSkills] Successfully registered hook PlaceholderAPI | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 956 | Dòng thời gian | 21:20:56 (L440) [AuraSkills] Successfully registered hook Vault | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 957 | Dòng thời gian | 21:20:56 (L441) [AuraSkills] Successfully registered hook WorldGuard | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 958 | Dòng thời gian | 21:20:56 (L442) [AuraSkills] Successfully registered hook MythicMobs | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 959 | Dòng thời gian | 21:20:56 (L443) [AuraSkills] Loaded 173 config options in 140 ms | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 960 | Dòng thời gian | 21:20:56 (L444) [NBTAPI] [NBTAPI] Found Minecraft: 1.21.11! Trying to find NMS support | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 961 | Dòng thời gian | 21:20:56 (L445) [NBTAPI] [NBTAPI] NMS support 'MC1_21_R7' loaded! | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 962 | Dòng thời gian | 21:20:56 (L446) [NBTAPI] [NBTAPI] Using the plugin 'AuraSkills' to create a bStats ins | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 963 | Dòng thời gian | 21:20:56 (L447) [AuraSkills] Loaded 3 blocked/disabled worlds | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 964 | Dòng thời gian | 21:20:57 (L448) [AuraSkills] [ACF] Enabled Asynchronous Tab Completion Support! | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 965 | Dòng thời gian | 21:20:59 (L449) [spark] Starting background profiler... | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 966 | Dòng thời gian | 21:20:59 (L450) [spark] The async-profiler engine is not supported for your os/arch (w | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 967 | Dòng thời gian | 21:21:00 (L451) [PlaceholderAPI] Placeholder expansion registration initializing... | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 968 | Dòng thời gian | 21:21:03 (L452) [BetterModel] Plugin is loaded. (2,673 ms) | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 969 | Dòng thời gian | 21:21:03 (L453) [BetterModel] Minecraft version: 1.21.11, NMS version: V1_21_R7 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 970 | Dòng thời gian | 21:21:03 (L454) [BetterModel] Platform: Paper | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 971 | Dòng thời gian | 21:21:03 (L455) Running delayed init tasks | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 972 | Dòng thời gian | 21:21:03 (L456) [Essentials] Essentials found a compatible payment resolution method:  | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 973 | Dòng thời gian | 21:21:03 (L457) [AuthMe] Downloading GEO IP database, because the old database is olde | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 974 | Dòng thời gian | 21:21:03 (L458) [BlueMap] Loading... | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 975 | Dòng thời gian | 21:21:03 (L459) [Essentials] Fetching version information... | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 976 | Dòng thời gian | 21:21:03 (L460) [AuthMe] No MaxMind credentials found in the configuration file! GeoIp | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 977 | Dòng thời gian | 21:21:03 (L461) [AuthMe] There is no newer GEO IP database uploaded to MaxMind. Using  | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 978 | Dòng thời gian | 21:21:03 (L462) plugins\AuthMe\GeoLite2-Country.mmdb (The system cannot find the file  | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 979 | Dòng thời gian | 21:21:04 (L463) Grim Version: 2.3.75-71a1e59 | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 980 | Dòng thời gian | 21:21:04 (L464) [CoreProtect] WorldEdit logging successfully initialized. | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 981 | Dòng thời gian | 21:21:04 (L465) [de.miraculixx.veinminer.Veinminer] All events enabled! | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 982 | Dòng thời gian | 21:21:04 (L466) [de.miraculixx.veinminer.Veinminer] Veinminer sends anonymous usage st | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 983 | Dòng thời gian | 21:21:05 (L467) [spark] Timed out waiting for world statistics | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 984 | Dòng thời gian | 21:21:05 (L468) [BlueMap] BlueMap is missing important resources! | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 985 | Dòng thời gian | 21:21:05 (L469) [BlueMap] You must accept the required file download in order for Blue | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 986 | Dòng thời gian | 21:21:05 (L470) [BlueMap] Please check: C:\Users\ASUS\Desktop\TNTD_WORKSPACE\STAGING\P | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 987 | Dòng thời gian | 21:21:05 (L471) [BlueMap] If you have changed the config you can simply reload the plu | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 988 | Dòng thời gian | 21:21:06 (L472) [AuraSkills] Loaded 11 skills with 328 total sources | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 989 | Dòng thời gian | 21:21:06 (L473) [AuraSkills] Loaded 9 stats and 17 traits | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 990 | Dòng thời gian | 21:21:06 (L474) [AuraSkills] Loaded 22 pattern rewards and 0 level rewards | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 991 | Dòng thời gian | 21:21:06 (L475) [AuraSkills] Loaded 53 loot entries in 4 pools and 2 tables | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 992 | Dòng thời gian | 21:21:07 (L476) Environment: Environment[sessionHost=https://sessionserver.mojang.com, | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 993 | Dòng thời gian | 21:21:07 (L477) [AuraSkills] Loaded 7 menus | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 994 | Dòng thời gian | 21:21:07 (L478) Done (166.222s)! For help, type "help" | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 995 | Dòng thời gian | 21:21:07 (L479) [GravesX] Registering Soft Crash Handler... | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 996 | Dòng thời gian | 21:21:07 (L480) [GravesX] Registered Soft Crash Handler. Server will handle crashes in | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 997 | Dòng thời gian | 21:21:07 (L481) 0 placeholder hook(s) registered! | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 998 | Dòng thời gian | 21:21:07 (L482) New GrimAC version found! Version 2.3.75-e3201a0 is available to be do | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 999 | Dòng thời gian | 21:21:08 (L483) ********************************************************************** | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |
| 1000 | Dòng thời gian | 21:21:08 (L484) You are running the latest build for your Minecraft version (1.21.11) | Dòng log này tôi thấy khi chơi; ảnh hưởng nhỏ nhưng góp phần làm trải nghiệm rối. | 1 |

**Tổng:** 1000 đánh giá. **Điểm 0:** 368 (36.8%), **điểm 1:** 632 (63.2%). **Điểm trung bình thô:** 0.632/1 ≈ **6.3/100**.

## Kết luận người chơi
- Tôi vào 22 phút: bấm NPC **crash 5 lần**, hỏi AI **2 lần đều fallback**, chat của tôi hiện `[TNTD] [default] A_PhongVN` (không phải màu TNTD), `/help` của TNTD bị EssentialsX chiếm, resource pack gửi client chỉ **7.6 KB/23 entry** thay vì 60.8 KB/200 entry, tôi còn bị gắn cờ anti-autofarm **2 lần** khi đứng xem.
- Tôi **không thấy** nhiệm vụ dẫn dắt, không thấy boss, không thấy mục tiêu rõ ràng, không craft/enhance/market/mail được gì.
- **Điểm người chơi cho bản này: 0/100** (không phải 72/100 như báo cáo tự chấm).
