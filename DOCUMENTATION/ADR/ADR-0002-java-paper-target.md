# ADR-0002 — Java/Paper target: compile release 16, runtime server Paper 1.21.11 (Java 25)

## Bối cảnh
Các module `Phong*` hiện biên dịch với `options.release = 16` và `paper-api 1.16.5` để tương thích ngược; server thật chạy Paper `1.21.11` trên Java `25.0.4`. Một số plugin bị lỗi API khi nâng (setScale, CraftLegacy, setResourcePack).

## Quyết định
- Giữ `release = 16` cho build offline ổn định (tránh phụ thuộc API 1.21 mới ở mọi nơi), nhưng:
  - Gọi API mới (`ItemDisplay/Interaction/Transformation/setResourcePack/serializeAsBytes`) qua reflection có kiểm tra fallback an toàn.
  - Nâng `api-version: '1.21'` trong mọi `plugin.yml` của 10 module để Paper không chạy chế độ legacy compatibility.
- Không khẳng định hỗ trợ 1.16.5 nữa; mục tiêu duy nhất là Paper 1.21.11 + Java 25.

## Hệ quả
- Build/test chạy offline không cần tải lại dependency; runtime 1.21.11 boot sạch (10/10 module).
- Cần theo dõi các cảnh báo deprecation khi nâng lên paper-api 1.21 sau này (chưa làm do offline cache).
