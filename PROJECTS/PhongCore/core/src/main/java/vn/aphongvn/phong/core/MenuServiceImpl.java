package vn.aphongvn.phong.core;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import vn.aphongvn.phong.api.MenuService;
import vn.aphongvn.phong.api.PlatformAdapter;
import vn.aphongvn.phong.api.TextStyle;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/** Khung GUI an toàn: holder riêng, chặn mọi thao tác lấy/đặt/dịch vật phẩm. */
public final class MenuServiceImpl implements MenuService, Listener {

    private static final class Holder implements InventoryHolder {
        private final MenuImpl menu;
        private Inventory inv;
        Holder(MenuImpl menu) { this.menu = menu; }
        @Override public Inventory getInventory() { return inv; }
    }

    private static final class MenuImpl implements Menu {
        private final Holder holder;
        private Inventory inventory;
        private final Map<Integer, Consumer<Player>> actions = new ConcurrentHashMap<>();
        private final Map<Integer, Consumer<Player>> rightActions = new ConcurrentHashMap<>();
        MenuImpl() { this.holder = new Holder(this); }
        @Override public Inventory getInventory() { return inventory; }
        @Override public Map<Integer, Consumer<Player>> getActions() { return actions; }
        @Override public Map<Integer, Consumer<Player>> getRightActions() { return rightActions; }
    }

    private final PhongCore plugin;
    private final PlatformAdapter adapter;

    public MenuServiceImpl(PhongCore plugin, PlatformAdapter adapter) {
        this.plugin = plugin;
        this.adapter = adapter;
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    @Override
    public Menu createMenu(Component title, int size) {
        MenuImpl m = new MenuImpl();
        int safeSize = Math.max(9, Math.min(54, ((size + 8) / 9) * 9));
        m.inventory = Bukkit.createInventory(m.holder, safeSize, TextStyle.plainStyle(title));
        m.holder.inv = m.inventory;
        return m;
    }

    @Override
    public void onSlot(Consumer<Player> action, int slot, Menu menu) {
        if (menu != null && action != null) {
            menu.getActions().put(slot, action);
        }
    }

    @Override
    public void onSlotRight(Consumer<Player> action, int slot, Menu menu) {
        if (menu != null && action != null) {
            menu.getRightActions().put(slot, action);
        }
    }

    @Override
    public void open(Player player, Menu menu) {
        if (player == null || menu == null) return;
        try { player.playSound(player.getLocation(), org.bukkit.Sound.UI_BUTTON_CLICK, 0.5f, 1.3f); } catch (Throwable ignored) { }
        try {
            player.getWorld().spawnParticle(org.bukkit.Particle.valueOf("END_ROD"),
                    player.getLocation().add(0, 1.2, 0), 8, 0.35, 0.35, 0.35, 0.02);
        } catch (Throwable ignored) { }
        player.openInventory(menu.getInventory());
    }

    @Override
    public Menu holderOf(InventoryHolder holder) {
        if (holder instanceof Holder h) return h.menu;
        return null;
    }

    private boolean isOurs(Inventory inv) {
        return inv != null && inv.getHolder() instanceof Holder;
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = false)
    public void onClick(InventoryClickEvent e) {
        if (!isOurs(e.getView().getTopInventory())) return;
        // Chặn toàn bộ: click thường, shift-click, phím số 1-9, đổi tay trái/phải (F), kéo thả...
        e.setCancelled(true);
        if (!(e.getWhoClicked() instanceof Player p)) return;
        if (e.getClickedInventory() == null) return;
        if (!e.getClickedInventory().equals(e.getView().getTopInventory())) return;
        if (e.getClick().isShiftClick() || e.getClick().isKeyboardClick()
                || e.getClick() == org.bukkit.event.inventory.ClickType.SWAP_OFFHAND) {
            return;
        }
        MenuImpl menu = (MenuImpl) holderOf(e.getView().getTopInventory().getHolder());
        if (menu == null) return;
        // Chặn thêm NUMBER_KEY (phím số 1-9), DROP, swap với hotbar
        org.bukkit.event.inventory.ClickType ct = e.getClick();
        if (ct == org.bukkit.event.inventory.ClickType.NUMBER_KEY
                || ct == org.bukkit.event.inventory.ClickType.DROP
                || ct == org.bukkit.event.inventory.ClickType.CONTROL_DROP
                || ct == org.bukkit.event.inventory.ClickType.DOUBLE_CLICK
                || ct.name().equals("COLLECT_TO_CURSOR")
                || ct == org.bukkit.event.inventory.ClickType.UNKNOWN) {
            return;
        }
        Consumer<Player> action = (e.isRightClick() && menu.rightActions.containsKey(e.getRawSlot()))
                ? menu.rightActions.get(e.getRawSlot()) : menu.actions.get(e.getRawSlot());
        if (action != null) {
            try {
                action.accept(p);
            } catch (Throwable t) {
                plugin.getLogger().warning("Menu action lỗi: " + t);
            }
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = false)
    public void onDrag(InventoryDragEvent e) {
        if (!isOurs(e.getView().getTopInventory())) return;
        e.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = false)
    public void onMove(org.bukkit.event.inventory.InventoryMoveItemEvent e) {
        if (isOurs(e.getSource()) || isOurs(e.getDestination())) e.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = false)
    public void onPickup(org.bukkit.event.inventory.InventoryPickupItemEvent e) {
        if (isOurs(e.getInventory())) e.setCancelled(true);
    }
}
