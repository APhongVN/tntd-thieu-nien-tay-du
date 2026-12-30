package vn.aphongvn.phong.api;

import org.bukkit.entity.Player;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/** Dịch vụ hồ sơ người chơi do PhongCore cung cấp qua ServicesManager. */
public interface ProfileService {
    /** Lấy hồ sơ đã cache (có thể chưa load xong). */
    PlayerProfile getCached(UUID uuid);

    /** Hồ sơ hiện tại, null nếu chưa cache. */
    PlayerProfile peek(UUID uuid);

    /** Tải bất đồng bộ (không chặn main thread). */
    CompletableFuture<PlayerProfile> loadAsync(UUID uuid, String name);

    /** Đánh dấu hồ sơ/module cần ghi xuống DB ở lần flush kế tiếp. */
    void markDirty(UUID uuid, String module);
}
