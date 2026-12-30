# BÁO CÁO NGHIÊN CỨU BẢN ĐỒ & QUY HOẠCH 5 WORLD RIÊNG BIỆT — TNTD

> Ngày lập: `2026-12-28` · Máy chủ thực tế: **Paper `1.21.11` (`paper-1.21.11-133.jar`)** + **`Multiverse-Core 5.9.0`** (đã cài sẵn, hỗ trợ tạo/nạp/dịch chuyển nhiều Minecraft World độc lập).

---

## 1. ĐÁNH GIÁ 5 ỨNG VIÊN BAN ĐẦU & NGUỒN MỞ RỘNG

| Ứng viên | Nguồn | Tác giả | Ghi chú giấy phép / sử dụng server | Phù hợp cõi nào | Trạng thái |
|---|---|---|---|---|---|
| **Survival Spawn Oriental** | https://www.planetminecraft.com/project/survival-spawn-oriental-themed/ | Cộng đồng PlanetMinecraft | Tải miễn phí; cần kiểm mô tả từng bản tải xem có cho phép dùng public server + ghi công tác giả hay không | Đại Sảnh / Hoa Quả Sơn | Đã nghiên cứu (chưa tải file zip qua trình duyệt vì PlanetMinecraft giới hạn/chống bot tự động) |
| **Aarun – Oriental Fantasy City (1000×1000)** | https://www.planetminecraft.com/project/aarun---oriental-fantasy-city-10001000/ | `NewHeaven` | **Cho phép dùng miễn phí trên server khi ghi công rõ tác giả** + link gốc (theo mô tả PlanetMinecraft) | **Thiên Đình** (`world_thien_dinh`) hoặc **Đại Sảnh** | Ứng viên tốt nhất về quy mô |
| **Fantasy Asian Build: Dragon Isles** | https://www.planetminecraft.com/project/fantasy-oriental-islands/ | Cộng đồng PlanetMinecraft | Miễn phí có ghi công | **Hoa Quả Sơn** (`world_hoa_qua_son`) hoặc đảo sự kiện | Ứng viên tốt |
| **Oriental Town Centre** | https://www.planetminecraft.com/project/oriental-town-centre/ | `MarioRashi1` | Miễn phí dùng cá nhân/server có ghi công theo quy chuẩn PlanetMinecraft | Khu chợ / Làng chặng ải | Ứng viên tốt |
| **Chinese Fantasy** | https://www.planetminecraft.com/project/chinese-fantasy/ | Cộng đồng PlanetMinecraft | Miễn phí có ghi công | **Tây Thiên** / **Thiên Đình** | Ứng viên tốt |
| **More Chinese Structures** *(bổ sung)* | https://modrinth.com/datapack/more-chinese-structures | `shaoxiongduan`, `Silicon23` | **MIT License** (datapack `1.21–1.21.1`, có làng cổ, tháp, **cung điện trên trời**, **tượng Phật lớn**) | **Thế giới Sinh tồn** / **Tây Thiên** | **Giấy phép MIT rõ ràng nhất** — cần thử nghiệm tương thích `1.21.11` trong staging |
| **Chinese Pagoda Temple / 1.21+** *(bổ sung)* | https://www.planetminecraft.com/project/chinese-temple-1-21/ | Cộng đồng PlanetMinecraft | Cần kiểm ghi công trên trang tải | **Tây Thiên** (`world_tay_thien`) | Đề xuất dự phòng |
| **Underwater City – Atlantica** *(bổ sung)* | https://www.planetminecraft.com/project/minecraft-underwater-city-atlantica/ | Cộng đồng PlanetMinecraft | Cần kiểm ghi công | **Long Cung** (`world_long_cung`) | Đề xuất dự phòng |
| **Heavenly Palace / Nether Asian Castle** *(bổ sung)* | https://www.planetminecraft.com/project/heavenly-palace/ | Cộng đồng PlanetMinecraft | Cần kiểm ghi công | **Thiên Đình** / **Địa Phủ** | Đề xuất dự phòng |

> **Lưu ý trung thực về tải file PlanetMinecraft:** PlanetMinecraft thường đặt nút tải sau Cloudflare/anti-bot hoặc link MediaFire/Drive trung gian. Theo quy tắc an toàn, mình **không vượt anti-bot/CAPTCHA**; do đó giai đoạn đầu của **5 world độc lập** sẽ được **dựng & tách ngay thành 5 world Minecraft thật trong `Multiverse-Core 5.9.0`** với địa hình/môi trường/seed/spawn/công trình khởi đầu riêng biệt để **vận hành, dịch chuyển 2 chiều, test NPC/Boss/nhiệm vụ được ngay**. Sau khi bạn mở link tải file `.zip` đã chọn (ví dụ *Aarun* của `NewHeaven` hoặc *More Chinese Structures*), mình sẽ kiểm an toàn, tùy biến và ghép thẳng vào đúng từng thư mục world mà **không làm mất cấu hình**.

---

## 2. QUY HOẠCH 5 MINECRAFT WORLD ĐỘC LẬP

| # | Tên hiển thị tiếng Việt | Tên thư mục world | Environment | Seed / Địa hình & Công trình đặc trưng | NPC / Boss / Nhiệm vụ |
|---|---|---|---|---|---|
| 1 | **Hoa Quả Sơn** | `world_hoa_qua_son` | `NORMAL` | Đảo núi rừng, thác nước, hang Thủy Liêm Động, rừng đào | Hầu Vương Sư Phụ · Boss Hỗn Thế Ma Vương · Đào Tiên, Linh Mộc |
| 2 | **Long Cung** | `world_long_cung` | `NORMAL` | Đại dương sâu, thủy cung san hô, trụ long tộc, rương kho báu | Long Cung Sứ · Boss Vạn Thánh Long Vương / Đà Long · Long Lân, Trân Châu |
| 3 | **Địa Phủ** | `world_dia_phu` | `NETHER` | Âm giới tối, sông dung nham/cầu Nại Hà, điện Diêm Vương | Phán Quan Sư · Boss Hắc Bạch Vô Thường · Minh Thiết, Hồn Hỏa |
| 4 | **Thiên Đình** | `world_thien_dinh` | `THE_END` *(hoặc `NORMAL` trên mây)* | Cung điện tầng mây, quảng trường thần tiên, cột vàng Nam Thiên Môn | Thiên Binh Sứ · Boss Cự Linh Thần · Tinh Thần Sa, Lôi Tinh |
| 5 | **Tây Thiên** | `world_tay_thien` | `NORMAL` | Núi thiêng, chùa tháp hành hương, hồ sen vàng, đường lên Lôi Âm Tự | Cao Tăng Sư · Boss Đại Bằng Kim Sí Điểu · Bồ Đề Tử, Xá Lợi |

### Cơ chế kết nối & bảo vệ dữ liệu
- **Không gộp 5 cõi vào chung `world` bằng tọa độ.**
- Dùng `Multiverse-Core 5.9.0` (tương thích native Paper `1.21.11`, đã có trong `plugins/`) để quản lý 5 world riêng biệt (`world_hoa_qua_son`, `world_long_cung`, `world_dia_phu`, `world_thien_dinh`, `world_tay_thien`) + giữ `world_hub` làm Đại Sảnh an toàn + `world` làm thế giới sinh tồn/cốt truyện (chứa các ải yêu tinh + `/rtp`).
- Dịch chuyển qua `/warps`, NPC dẫn đường và cổng: kiểm điều kiện bậc tu vi, **đếm ngược 3 giây**, đưa tới spawn an toàn (`findSafeY` sau kiểm chunk loaded), không bao giờ mất tướng/item/tiền/rank/tộc/tiến trình (vì toàn bộ lưu SQLite `phong.db` + LuckPerms H2 theo UUID).
- Đồng bộ tên hiển thị ở `PhongCore.friendlyWorldName`, `PhongWorld/config.yml`, `Multiverse-Core/worlds.yml`, `PhongNpc/config.yml`, `BlueMap/maps/*.conf`, Sidebar & `/profile`.
