package vn.aphongvn.phong.core;

import vn.aphongvn.phong.api.AdminRegistry;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Supplier;

/** Cổng đăng ký trang quản trị /phongadmin. */
public final class AdminRegistryImpl implements AdminRegistry {

    private final Map<String, AdminPage> pages = new ConcurrentHashMap<>();
    private final Map<String, Function<String[], String>> subcommands = new ConcurrentHashMap<>();

    @Override
    public void registerPage(AdminPage page) {
        if (page != null && page.id() != null) pages.put(page.id(), page);
    }

    @Override
    public void unregisterPage(String id) {
        pages.remove(id);
    }

    @Override
    public List<AdminPage> pages() {
        List<AdminPage> list = new ArrayList<>(pages.values());
        list.sort(Comparator.comparingInt(AdminPage::order));
        return list;
    }

    @Override
    public void registerSubcommand(String name, Supplier<String> handler) {
        if (name != null && handler != null) {
            subcommands.put(name.toLowerCase(), args -> handler.get());
        }
    }

    @Override
    public void registerSubcommand(String name, Function<String[], String> handler) {
        if (name != null && handler != null) {
            subcommands.put(name.toLowerCase(), handler);
        }
    }

    public Function<String[], String> subcommand(String name) {
        return subcommands.get(name == null ? "" : name.toLowerCase());
    }

    public List<String> subcommandNames() {
        return new ArrayList<>(subcommands.keySet());
    }
}
