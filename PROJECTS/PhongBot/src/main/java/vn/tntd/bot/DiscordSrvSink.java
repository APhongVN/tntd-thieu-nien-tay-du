package vn.tntd.bot;

import org.bukkit.Bukkit;
import vn.aphongvn.phong.api.Diag;

/**
 * DiscordSrvSink — gửi thông báo qua DiscordSRV (nếu plugin có trên máy chủ) bằng API công khai
 * `DiscordSRV.getPlugin().getDestinationTextChannelForGameChannelName(name)` → `sendMessage(text)`.
 * Không dùng JDA reflection nội bộ; nếu DiscordSRV không có → isAvailable=false và caller dùng NoopNotificationSink.
 */
public final class DiscordSrvSink implements NotificationSink {

    private final Object discordSrv;
    private final boolean available;

    public DiscordSrvSink() {
        Object api = null;
        try {
            var plugin = Bukkit.getPluginManager().getPlugin("DiscordSRV");
            if (plugin != null) {
                api = plugin.getClass().getMethod("getPlugin").invoke(null);
            }
        } catch (Throwable t) {
            Diag.warn("DiscordSrvSink.init", t);
        }
        this.discordSrv = api;
        this.available = api != null;
    }

    @Override public String name() { return "discordsrv"; }

    @Override public boolean isAvailable() { return available; }

    @Override
    public boolean send(String channelKey, String message) {
        if (!available || message == null) return false;
        try {
            Object channel = discordSrv.getClass()
                    .getMethod("getDestinationTextChannelForGameChannelName", String.class)
                    .invoke(discordSrv, channelKey == null ? "global" : channelKey);
            if (channel == null) return false;
            channel.getClass().getMethod("sendMessage", String.class).invoke(channel, message.substring(0, Math.min(1900, message.length())));
            return true;
        } catch (Throwable t) {
            Diag.warn("DiscordSrvSink.send", t);
            return false;
        }
    }
}
