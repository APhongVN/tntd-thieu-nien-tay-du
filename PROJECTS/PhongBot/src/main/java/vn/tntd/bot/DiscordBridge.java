package vn.tntd.bot;

/**
 * DiscordBridge — giữ tên lớp tương thích; Chặng 7.4 đã thay JDA reflection bằng NotificationSink
 * (DiscordSrvSink/NoopNotificationSink). Không còn nạp JDA, không ném stacktrace khi thiếu plugin.
 */
public final class DiscordBridge implements NotificationSink {

    private final NotificationSink delegate;

    public DiscordBridge(NotificationSink delegate) {
        this.delegate = delegate == null ? new NoopNotificationSink() : delegate;
    }

    @Override public String name() { return delegate.name(); }
    @Override public boolean isAvailable() { return delegate.isAvailable(); }
    @Override public boolean send(String channelKey, String message) { return delegate.send(channelKey, message); }
    @Override public void close() { delegate.close(); }
}
