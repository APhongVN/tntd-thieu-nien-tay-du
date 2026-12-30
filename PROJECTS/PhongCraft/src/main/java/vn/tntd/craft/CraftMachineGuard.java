package vn.tntd.craft;

import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockCookEvent;
import org.bukkit.event.inventory.FurnaceSmeltEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.inventory.PrepareSmithingEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import vn.aphongvn.phong.api.Diag;

/**
 * CraftMachineGuard — bảo vệ máy chế biến vanilla (Chặng 7.5, ISSUE-017, IDEA-0033/0034):
 *  - PrepareAnvilEvent: chặn đổi tên/ghép làm giả PDC `tntd:item_id` (hoặc PDC PhongCraft) — fail-closed.
 *  - PrepareItemCraftEvent: chặn công thức vanilla dùng vật phẩm PhongCraft trong ô chế tạo.
 *  - PrepareSmithingEvent / PrepareGrindstoneEvent: chặn dùng vật phẩm PhongCraft làm nguyên liệu.
 *  - FurnaceSmeltEvent / BlockCookEvent: chặn nung vật phẩm PhongCraft thành đồ vanilla.
 *  - InventoryMoveItemEvent (hopper): chặn đưa vật phẩm PhongCraft/có PDC vào phễu/container chế biến.
 *  - CrafterCraftEvent (1.21): đăng ký động qua reflection nếu class tồn tại trên server
 *    (compileOnly là paper-api 1.16.5 nên không tham chiếu trực tiếp); bản modern sẽ gọi cùng logic.
 */
public final class CraftMachineGuard implements Listener {

    private final PhongCraftPlugin plugin;

    public CraftMachineGuard(PhongCraftPlugin plugin) {
        this.plugin = plugin;
    }

    /** Có PDC `tntd:item_id` hoặc PDC PhongCraft (`phong_item_id`) không. */
    public boolean hasProtectedPdc(ItemStack it) {
        if (it == null || it.getItemMeta() == null) return false;
        try {
            var pdc = it.getItemMeta().getPersistentDataContainer();
            if (pdc.has(new org.bukkit.NamespacedKey("tntd", "item_id"), PersistentDataType.STRING)) return true;
            if (CraftItems.pdcId(plugin, it) != null) return true;
        } catch (Throwable t) {
            Diag.debug("CraftMachineGuard.hasProtectedPdc", t);
            return true; // fail-closed nếu không đọc được PDC
        }
        return false;
    }

    /** Có item nào trong mảng bị bảo vệ không. */
    public boolean anyProtected(ItemStack... items) {
        if (items == null) return false;
        for (ItemStack it : items) if (hasProtectedPdc(it)) return true;
        return false;
    }

    /** Chặn anvil làm giả PDC `tntd:item_id`: nếu đầu vào hoặc kết quả chứa PDC bảo vệ → xóa kết quả. */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPrepareAnvil(PrepareAnvilEvent e) {
        try {
            ItemStack first = e.getInventory().getItem(0);
            ItemStack second = e.getInventory().getItem(1);
            ItemStack result = e.getResult();
            if (hasProtectedPdc(first) || hasProtectedPdc(second) || hasProtectedPdc(result)) {
                e.setResult(null);
            }
        } catch (Throwable t) {
            Diag.warn("CraftMachineGuard.onPrepareAnvil", t);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPrepareCraft(PrepareItemCraftEvent e) {
        try {
            for (ItemStack it : e.getInventory().getMatrix()) {
                if (hasProtectedPdc(it)) {
                    e.getInventory().setResult(null);
                    return;
                }
            }
            if (hasProtectedPdc(e.getInventory().getResult())) e.getInventory().setResult(null);
        } catch (Throwable t) {
            Diag.warn("CraftMachineGuard.onPrepareCraft", t);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPrepareSmithing(PrepareSmithingEvent e) {
        try {
            ItemStack[] contents = e.getInventory().getContents();
            if (anyProtected(contents) || hasProtectedPdc(e.getResult())) {
                e.setResult(null);
            }
        } catch (Throwable t) {
            Diag.warn("CraftMachineGuard.onPrepareSmithing", t);
        }
    }

    /** Grindstone (1.16.5 chưa có PrepareGrindstoneEvent): chặn qua mở khoá/gộp ở trên server 1.21 bằng hook động. */
    @SuppressWarnings("unchecked")
    public static void registerGrindstoneHook(PhongCraftPlugin plugin, CraftMachineGuard guard) {
        try {
            Class<? extends Event> evtCls = (Class<? extends Event>) Class.forName("org.bukkit.event.inventory.PrepareGrindstoneEvent");
            Listener noopListener = new Listener() {};
            Bukkit.getPluginManager().registerEvent(evtCls, noopListener, EventPriority.HIGHEST, (l, ev) -> {
                try {
                    Object res = ev.getClass().getMethod("getResult").invoke(ev);
                    if (res instanceof ItemStack r && guard.hasProtectedPdc(r)) {
                        ev.getClass().getMethod("setResult", ItemStack.class).invoke(ev, (Object) null);
                    }
                } catch (Throwable t) {
                    Diag.debug("CraftMachineGuard.grindstoneExec", t);
                }
            }, plugin, true);
            plugin.getLogger().info("CraftMachineGuard: đã đăng ký chặn Grindstone (1.21).");
        } catch (ClassNotFoundException notPresent) {
            plugin.getLogger().info("CraftMachineGuard: server không có PrepareGrindstoneEvent (1.16.5) — bỏ qua hook grindstone.");
        } catch (Throwable t) {
            Diag.warn("CraftMachineGuard.registerGrindstoneHook", t);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onFurnaceSmelt(FurnaceSmeltEvent e) {
        try {
            if (hasProtectedPdc(e.getSource()) || hasProtectedPdc(e.getResult())) e.setCancelled(true);
        } catch (Throwable t) {
            Diag.warn("CraftMachineGuard.onFurnaceSmelt", t);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onBlockCook(BlockCookEvent e) {
        try {
            if (hasProtectedPdc(e.getSource()) || hasProtectedPdc(e.getResult())) e.setCancelled(true);
        } catch (Throwable t) {
            Diag.warn("CraftMachineGuard.onBlockCook", t);
        }
    }

    /** Hopper: không cho vật phẩm PhongCraft/có PDC chảy qua phễu/container tự động. */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInventoryMove(InventoryMoveItemEvent e) {
        try {
            if (hasProtectedPdc(e.getItem())) {
                e.setCancelled(true);
                String src = e.getSource() == null ? "?" : e.getSource().getType().name();
                String dst = e.getDestination() == null ? "?" : e.getDestination().getType().name();
                Diag.debug("CraftMachineGuard.hopper", new IllegalStateException("chặn " + src + " → " + dst));
            }
        } catch (Throwable t) {
            Diag.warn("CraftMachineGuard.onInventoryMove", t);
        }
    }

    /**
     * Đăng ký listener CrafterCraftEvent (Paper 1.21) bằng reflection động nếu class có trên server.
     * Nếu không có class (1.16.5) → bỏ qua an toàn, không lỗi khởi động.
     */
    @SuppressWarnings("unchecked")
    public static void registerCrafterHook(PhongCraftPlugin plugin, CraftMachineGuard guard) {
        try {
            Class<? extends Event> evtCls = (Class<? extends Event>) Class.forName("org.bukkit.event.block.CrafterCraftEvent");
            Listener noopListener = new Listener() {};
            Bukkit.getPluginManager().registerEvent(evtCls, noopListener, EventPriority.HIGHEST, (l, ev) -> {
                try {
                    Object inv = ev.getClass().getMethod("getInventory").invoke(ev);
                    boolean block = false;
                    if (inv != null) {
                        Object contents = inv.getClass().getMethod("getContents").invoke(inv);
                        if (contents instanceof ItemStack[] arr && guard.anyProtected(arr)) block = true;
                    }
                    Object res = ev.getClass().getMethod("getResult").invoke(ev);
                    if (res instanceof ItemStack r && guard.hasProtectedPdc(r)) block = true;
                    if (block) ev.getClass().getMethod("setCancelled", boolean.class).invoke(ev, true);
                } catch (Throwable t) {
                    Diag.debug("CraftMachineGuard.crafterExec", t);
                }
            }, plugin, true);
            plugin.getLogger().info("CraftMachineGuard: đã đăng ký chặn Crafter (1.21).");
        } catch (ClassNotFoundException notPresent) {
            plugin.getLogger().info("CraftMachineGuard: server không có CrafterCraftEvent (1.16.5) — chặn anvil/furnace/hopper/smithing.");
        } catch (Throwable t) {
            Diag.warn("CraftMachineGuard.registerCrafterHook", t);
        }
    }
}
