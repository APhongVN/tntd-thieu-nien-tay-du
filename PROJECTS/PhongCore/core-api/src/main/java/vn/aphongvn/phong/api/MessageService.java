package vn.aphongvn.phong.api;

import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

/** Toàn bộ văn bản gửi cho người chơi đọc từ messages_vi.yml (tiếng Việt có dấu). */
public interface MessageService {

    String prefix();

    String raw(String key);

    String raw(String key, String fallback);

    String format(String key, Object... placeholders);

    Component component(String key, Object... placeholders);

    void send(CommandSender sender, String key, Object... placeholders);

    void sendRaw(CommandSender sender, String text);

    void broadcast(String key, Object... placeholders);

    List<String> list(String key);

    void reload();

    /** Nạp lại toàn bộ chuỗi từ file. */
    void load();
}
