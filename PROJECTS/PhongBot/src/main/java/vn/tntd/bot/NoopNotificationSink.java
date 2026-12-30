package vn.tntd.bot;

/** NoopNotificationSink — thay thế an toàn khi không có DiscordSRV (0 stacktrace, 0 lỗi khởi động). */
public final class NoopNotificationSink implements NotificationSink {

    @Override public String name() { return "noop"; }

    @Override public boolean isAvailable() { return false; }

    @Override public boolean send(String channelKey, String message) { return false; }
}
