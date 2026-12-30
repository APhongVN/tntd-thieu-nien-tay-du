package vn.aphongvn.phong.core.gui;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import vn.aphongvn.phong.api.EasternPalette;
import vn.aphongvn.phong.api.MenuService;
import vn.aphongvn.phong.api.ScreenLayout;
import vn.aphongvn.phong.api.TextStyle;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * BaseScreen — nền chung cho mọi GUI runtime (IDEA-0723, 0724, 0742, 0743).
 * Chỉ tạo inventory qua MenuService (không gọi Bukkit.createInventory trực tiếp ngoài gói core.gui).
 */
public final class BaseScreen {

    private static final Map<UUID, Long> lastClick = new ConcurrentHashMap<>();

    private final MenuService menus;

    public BaseScreen(MenuService menus) {
        this.menus = menus;
    }

    /** Tạo màn hình nền kèm thanh điều hướng đáy 45/46/48/49/50/53 (chỉ tự gắn khi size >= 54).
     * Nếu withBorder=true, đặt ô kính đen viền 4 cạnh + 2 icon trang trí đối xứng hàng 1 (ô 2, 6) cho GUI TNTD;
     * AH không dùng BaseScreen nên không bị ảnh hưởng, giữ 0 kính theo yêu cầu. */
    public MenuService.Menu create(String title, int size, boolean withBorder) {
        int safe = Math.max(9, Math.min(54, ((size + 8) / 9) * 9));
        MenuService.Menu m = menus.createMenu(TextStyle.text(title, EasternPalette.parseHex(EasternPalette.ACCENT_GOLD_HEX)), safe);
        if (withBorder && safe == 54) addBorder(m);
        if (safe >= 54) addBottomBar(m, null, null, null);
        return m;
    }

    public MenuService.Menu create(String title, int size) {
        return create(title, size, true);
    }

    private static final int[] BORDER_SLOTS = {
            0, 1, 2, 3, 4, 5, 6, 7, 8,
            9, 17, 18, 26, 27, 35, 36, 44,
            45, 46, 47, 48, 49, 50, 51, 52, 53
    };

    /** Đặt ô kính đen (BLACK_STAINED_GLASS_PANE) viền kín 4 cạnh quanh màn 54 ô; chỉ điền ô trống —
     * header slot 4 và thanh điều hướng đáy (45,46,48,49,50,53) được GUI ghi đè sau.
     * L1.1: thêm 2 icon trang trí đối xứng ô 2 và 6 (cùng tông tím tiên). */
    private static void addBorder(MenuService.Menu m) {
        ItemStack border = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        ItemMeta meta = border.getItemMeta();
        if (meta != null) {
            meta.displayName(TextStyle.plainStyle(Component.text(" ")));
            border.setItemMeta(meta);
        }
        for (int s : BORDER_SLOTS) {
            if (s < m.getInventory().getSize() && m.getInventory().getItem(s) == null) {
                m.getInventory().setItem(s, border);
            }
        }
        ItemStack deco = new ItemStack(Material.PURPLE_DYE);
        ItemMeta dmeta = deco.getItemMeta();
        if (dmeta != null) {
            dmeta.displayName(TextStyle.text("✦ Thiếu Niên Tây Du ✦", EasternPalette.parseHex(EasternPalette.ACCENT_PURPLE_HEX)));
            deco.setItemMeta(dmeta);
        }
        if (m.getInventory().getSize() > 6) {
            if (m.getInventory().getItem(2) == null) m.getInventory().setItem(2, deco);
            if (m.getInventory().getItem(6) == null) m.getInventory().setItem(6, deco);
        }
    }

    /** Gắn nút Đóng ở một slot bất kỳ (dùng cho màn hình 27 ô với slot 26). */
    public void setCloseAt(MenuService.Menu menu, int slot) {
        if (slot < 0 || slot >= menu.getInventory().getSize()) return;
        menus.onSlot(p -> { playUiSound(p, "UI_BUTTON_CLICK", 0.8f, 0.9f); p.closeInventory(); }, slot, menu);
        menu.getInventory().setItem(slot, icon(Material.BARRIER, "§cĐóng", "§7Bấm để đóng cửa sổ"));
    }

    /** Phát âm thanh click trung tâm (L0: âm thanh mọi lần click). */
    public static void playUiSound(Player p, String key, float volume, float pitch) {
        if (p == null) return;
        try {
            p.playSound(p.getLocation(), key, volume, pitch);
        } catch (Throwable ignored) {
            try { p.playSound(p.getLocation(), org.bukkit.Sound.UI_BUTTON_CLICK, volume, pitch); } catch (Throwable ignored2) { }
        }
    }

    public void addBottomBar(MenuService.Menu menu, Consumer<Player> prev, Consumer<Player> next, Consumer<Player> action) {
        int size = menu.getInventory().getSize();
        // Khung 27 ô (ConfirmModal, RpgGui, ...) không có hàng đáy 45..53: dùng ô cuối (size-1) làm nút Đóng.
        if (size < 54) {
            setCloseAt(menu, size - 1);
            return;
        }
        if (prev != null) {
            menus.onSlot(p -> { if (debounce(p)) { playUiSound(p, "UI_BUTTON_CLICK", 0.8f, 1.0f); prev.accept(p); } }, ScreenLayout.SLOT_PREV, menu);
        }
        if (next != null) {
            menus.onSlot(p -> { if (debounce(p)) { playUiSound(p, "UI_BUTTON_CLICK", 0.8f, 1.1f); next.accept(p); } }, ScreenLayout.SLOT_NEXT, menu);
        }
        if (action != null) {
            menus.onSlot(p -> { if (debounce(p)) { playUiSound(p, "UI_BUTTON_CLICK", 0.8f, 1.1f); action.accept(p); } }, ScreenLayout.SLOT_ACTION, menu);
        }
        menus.onSlot(p -> { playUiSound(p, "UI_BUTTON_CLICK", 0.8f, 0.9f); p.closeInventory(); }, ScreenLayout.SLOT_CLOSE, menu);
        menu.getInventory().setItem(ScreenLayout.SLOT_CLOSE, icon(Material.BARRIER, "§cĐóng", "§7Bấm để đóng cửa sổ"));
        // L1.2: ô 48 cố định = Về Đại Sảnh (/tntd), ô 49/50 để trống kính hoặc GUI tự đặt nút
        menus.onSlot(p -> { if (debounce(p)) { playUiSound(p, "UI_BUTTON_CLICK", 0.8f, 1.1f); p.closeInventory(); p.performCommand("tntd"); } }, ScreenLayout.SLOT_LOBBY, menu);
        menu.getInventory().setItem(ScreenLayout.SLOT_LOBBY, icon(Material.COMPASS, "§6Về Đại Sảnh", "§7Mở /tntd — Đại Sảnh Menu 54 ô"));
    }

    public void setCloseOnly(MenuService.Menu menu) {
        menus.onSlot(p -> { playUiSound(p, "UI_BUTTON_CLICK", 0.8f, 0.9f); p.closeInventory(); }, ScreenLayout.SLOT_CLOSE, menu);
        menu.getInventory().setItem(ScreenLayout.SLOT_CLOSE, icon(Material.BARRIER, "§cĐóng", "§7Bấm để đóng cửa sổ"));
        // L1.2: ô 48 cố định = Về Đại Sảnh (/tntd), ô 49/50 để trống kính hoặc GUI tự đặt nút
        menus.onSlot(p -> { if (debounce(p)) { playUiSound(p, "UI_BUTTON_CLICK", 0.8f, 1.1f); p.closeInventory(); p.performCommand("tntd"); } }, ScreenLayout.SLOT_LOBBY, menu);
        menu.getInventory().setItem(ScreenLayout.SLOT_LOBBY, icon(Material.COMPASS, "§6Về Đại Sảnh", "§7Mở /tntd — Đại Sảnh Menu 54 ô"));
    }

    /** Đặt icon + hành động có debounce 250ms cho một ô bất kỳ (dùng cho các màn hình module). */
    public void button(MenuService.Menu menu, int slot, ItemStack iconItem, Consumer<Player> action) {
        menu.getInventory().setItem(slot, withClickHint(iconItem));
        if (action != null) menus.onSlot(p -> { if (debounce(p)) { playUiSound(p, "UI_BUTTON_CLICK", 0.8f, 1.0f); action.accept(p); } }, slot, menu);
    }

    public void buttonNoDebounce(MenuService.Menu menu, int slot, ItemStack iconItem, Consumer<Player> action) {
        menu.getInventory().setItem(slot, withClickHint(iconItem));
        if (action != null) menus.onSlot(p -> { playUiSound(p, "UI_BUTTON_CLICK", 0.8f, 1.0f); action.accept(p); }, slot, menu);
    }

    /** Ô có cả hành động chuột trái và chuột phải (không debounce — dùng cho cửa hàng mua/bán). */
    public void buttonRight(MenuService.Menu menu, int slot, ItemStack iconItem,
                            Consumer<Player> leftAction, Consumer<Player> rightAction) {
        menu.getInventory().setItem(slot, withClickHint(iconItem));
        if (leftAction != null) menus.onSlot(p -> { playUiSound(p, "UI_BUTTON_CLICK", 0.8f, 1.0f); leftAction.accept(p); }, slot, menu);
        if (rightAction != null) menus.onSlotRight(p -> { playUiSound(p, "UI_BUTTON_CLICK", 0.8f, 0.9f); rightAction.accept(p); }, slot, menu);
    }

    /** L1.6: mọi nút có ít nhất 1 dòng gợi ý "▸ Bấm để chọn" màu lam nếu item chưa tự ghi "bấm". */
    public static ItemStack withClickHint(ItemStack it) {
        if (it == null || it.getType().isAir()) return it;
        try {
            ItemMeta meta = it.getItemMeta();
            if (meta == null) return it;
            List<Component> lore = meta.hasLore() && meta.lore() != null ? new ArrayList<>(meta.lore()) : new ArrayList<>();
            StringBuilder plain = new StringBuilder();
            for (Component c : lore) plain.append(TextStyle.rawLegacy(c));
            String low = plain.toString().toLowerCase(java.util.Locale.ROOT);
            if (low.contains("bấm") || low.contains("bam ") || low.contains("▸")) return it;
            ItemStack copy = it.clone();
            ItemMeta cm = copy.getItemMeta();
            if (cm != null) {
                List<Component> newLore = new ArrayList<>(lore);
                newLore.add(TextStyle.legacy("§b▸ Bấm để chọn"));
                cm.lore(newLore);
                copy.setItemMeta(cm);
            }
            return copy;
        } catch (Throwable ignored) { return it; }
    }

    /** Debounce 250ms chống double-click (ScreenLayout.allowClick). */
    public static boolean debounce(Player p) {
        long now = System.currentTimeMillis();
        Long last = lastClick.get(p.getUniqueId());
        if (last != null && !ScreenLayout.allowClick(last, now, ScreenLayout.DEBOUNCE_MS)) return false;
        lastClick.put(p.getUniqueId(), now);
        return true;
    }

    /** EmptyStateItem kèm mã lỗi ERR-XXXX (IDEA-0737). */
    public static ItemStack emptyState(String context, String hint) {
        return icon(Material.PAPER, "§7" + ScreenLayout.emptyStateLine(context, hint),
                "§8Không có dữ liệu");
    }

    public static ItemStack icon(Material mat, String name, String loreLine) {
        ItemStack it = new ItemStack(mat);
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            meta.displayName(TextStyle.plainStyle(Component.text(name)));
            if (loreLine != null && !loreLine.isEmpty()) {
                List<Component> lore = new ArrayList<>();
                lore.add(TextStyle.legacy(loreLine));
                TextStyle.setWrappedLore(meta, lore);
            }
            it.setItemMeta(meta);
        }
        return it;
    }
}
