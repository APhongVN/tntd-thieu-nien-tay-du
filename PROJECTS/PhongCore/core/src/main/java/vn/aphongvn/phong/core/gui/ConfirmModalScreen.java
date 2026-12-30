package vn.aphongvn.phong.core.gui;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import vn.aphongvn.phong.api.MenuService;

/**
 * ConfirmModalScreen — màn xác nhận 3 mức rủi ro (IDEA-0743).
 * Mức Nặng (HIGH): debounce 2s và nút Hủy cách nút Xác nhận >= 2 ô.
 */
public final class ConfirmModalScreen {

    public enum Risk { LOW, MEDIUM, HIGH }

    private ConfirmModalScreen() {}

    public static final int CONFIRM_SLOT = 11;
    public static final int CANCEL_SLOT = 15;

    public static long debounceMs(Risk risk) {
        return risk == Risk.HIGH ? 2000L : 250L;
    }

    public static boolean cancelSeparated(Risk risk) {
        // HIGH: cách >= 2 ô (15 - 11 = 4 >= 2)
        return Math.abs(CANCEL_SLOT - CONFIRM_SLOT) >= 2;
    }

    public static void open(BaseScreen base, MenuService.Menu menu, Player p, String title, String desc,
                            Risk risk, Runnable onConfirm) {
        int size = menu.getInventory().getSize();
        int confirmSlot = size >= 27 ? CONFIRM_SLOT : Math.max(0, size - 1);
        int cancelSlot = size >= 27 ? CANCEL_SLOT : Math.max(0, size - 2);
        menu.getInventory().setItem(confirmSlot, BaseScreen.icon(Material.LIME_CONCRETE, "§aXác nhận", desc));
        menu.getInventory().setItem(cancelSlot, BaseScreen.icon(Material.RED_CONCRETE, "§cHủy", "§7Không làm gì"));
        if (size >= 54) base.addBottomBar(menu, null, null, null);
        else base.setCloseAt(menu, size - 1);
        menu.getActions().put(confirmSlot, player -> {
            if (risk == Risk.HIGH && !BaseScreen.debounce(player)) return;
            player.closeInventory();
            onConfirm.run();
        });
        menu.getActions().put(cancelSlot, Player::closeInventory);
        p.openInventory(menu.getInventory());
    }
}
