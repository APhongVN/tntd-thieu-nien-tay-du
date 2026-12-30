package vn.tntd.bot;

/**
 * NotificationSink — kênh thông báo ngoài game (DiscordSRV / console / no-op) — Chặng 7.4.
 * Thay thế DiscordBridge dùng JDA reflection: không bắt buộc JDA trên classpath, không ném stacktrace.
 */
public interface NotificationSink {

    /** Tên sink để hiển thị trạng thái ("discordsrv", "noop"). */
    String name();

    /** Gửi 1 tin nhắn tới kênh thông báo; trả true nếu gửi được. Không bao giờ ném ngoại lệ. */
    boolean send(String channelKey, String message);

    default boolean isAvailable() { return true; }

    default void close() {}
}
