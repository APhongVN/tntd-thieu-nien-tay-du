package vn.aphongvn.phong.api;

import java.util.UUID;

/**
 * Dịch vụ lưu dữ liệu module (bảng module_data) qua PhongCore.
 * Module không đọc/ghi trực tiếp file DB của nhau.
 */
public interface ModuleDataService {
    /** Lấy JSON đã cache cho người chơi đã nạp hồ sơ (null nếu chưa có). */
    String get(UUID uuid, String module);

    /** Lưu JSON vào cache và đánh dấu dirty để flush theo chu kỳ/quit/disable. */
    void put(UUID uuid, String module, String json);

    /** Ghi thẳng xuống DB (dùng cho offline/migration) — không chạy trên main thread. */
    java.util.concurrent.CompletableFuture<Void> putAndFlush(UUID uuid, String module, String json);

    /** Đọc từ DB bất đồng bộ (ưu tiên cache nếu có). */
    java.util.concurrent.CompletableFuture<String> readAsync(UUID uuid, String module);

    /** Đọc từ DB đồng bộ trên writer thread — chỉ gọi trong tác vụ async. */
    java.util.concurrent.CompletableFuture<String> readBlockingAsync(UUID uuid, String module);

    /** Xóa dữ liệu module của người chơi (admin). */
    java.util.concurrent.CompletableFuture<Void> remove(UUID uuid, String module);

    /** Đọc toàn bộ dữ liệu của một module (dùng nạp trước cho bảng xếp hạng / placeholder offline). */
    java.util.concurrent.CompletableFuture<java.util.Map<UUID, String>> readAllAsync(String module);
}
