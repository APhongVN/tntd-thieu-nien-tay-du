package vn.aphongvn.phong.core;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import vn.aphongvn.phong.api.MessageService;
import vn.aphongvn.phong.api.PlatformAdapter;
import vn.aphongvn.phong.api.TextStyle;
import org.bukkit.command.CommandSender;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Toàn bộ văn bản tiếng Việt đọc từ messages_vi.yml. */
public final class MessageServiceImpl implements MessageService {

    private final PhongCore plugin;
    private final PlatformAdapter adapter;
    private final File file;
    private final Map<String, String> messages = new HashMap<>();
    private final Map<String, List<String>> lists = new HashMap<>();
    private String prefix = "\u00A78[\u00A7bTNTD\u00A78] \u00A7f";

    public MessageServiceImpl(PhongCore plugin, PlatformAdapter adapter, File dataFolder) {
        this.plugin = plugin;
        this.adapter = adapter;
        this.file = new File(dataFolder, "messages_vi.yml");
        if (!file.exists()) {
            plugin.saveResource("messages_vi.yml", false);
        }
        load();
    }

    @Override
    public void reload() { load(); }

    @Override
    public void load() {
        messages.clear();
        lists.clear();
        YamlConfiguration cfg;
        try {
            // Ưu tiên bản ngoài để chủ server sửa được; nếu thiếu thì đọc từ jar.
            File f = file;
            if (!f.exists()) {
                InputStream in = plugin.getResource("messages_vi.yml");
                if (in != null) {
                    cfg = YamlConfiguration.loadConfiguration(new InputStreamReader(in, StandardCharsets.UTF_8));
                } else {
                    cfg = new YamlConfiguration();
                }
            } else {
                cfg = YamlConfiguration.loadConfiguration(f);
            }
        } catch (Throwable t) {
            cfg = new YamlConfiguration();
            plugin.getLogger().warning("Không đọc được messages_vi.yml: " + t);
        }
        this.prefix = cfg.getString("prefix", "\u00A78[\u00A7bTNTD\u00A78] \u00A7f");
        for (String key : cfg.getKeys(true)) {
            ConfigurationSection sec = cfg.getConfigurationSection(key);
            if (sec != null) continue;
            if (cfg.isList(key)) {
                lists.put(key, cfg.getStringList(key));
            } else {
                messages.put(key, cfg.getString(key));
            }
        }
    }

    @Override public String prefix() { return prefix; }

    @Override
    public String raw(String key) {
        String s = messages.get(key);
        return s == null ? "" : s;
    }

    @Override
    public String raw(String key, String fallback) {
        String s = messages.get(key);
        return s == null ? fallback : s;
    }

    @Override
    public String format(String key, Object... placeholders) {
        String s = raw(key, key);
        if (placeholders != null) {
            for (int i = 0; i + 1 < placeholders.length; i += 2) {
                s = s.replace("{" + placeholders[i] + "}", String.valueOf(placeholders[i + 1]));
            }
        }
        return s;
    }

    @Override
    public Component component(String key, Object... placeholders) {
        return TextStyle.plainStyle(Component.text(format(key, placeholders)));
    }

    @Override
    public void send(CommandSender sender, String key, Object... placeholders) {
        if (sender == null) return;
        sender.sendMessage(TextStyle.plainStyle(Component.text(prefix + format(key, placeholders))));
    }

    @Override
    public void sendRaw(CommandSender sender, String text) {
        if (sender == null) return;
        sender.sendMessage(TextStyle.plainStyle(Component.text(text == null ? "" : text)));
    }

    @Override
    public void broadcast(String key, Object... placeholders) {
        Bukkit.broadcast(TextStyle.plainStyle(Component.text(prefix + format(key, placeholders))));
    }

    @Override
    public List<String> list(String key) {
        return new ArrayList<>(lists.getOrDefault(key, new ArrayList<>()));
    }
}
