package vn.tntd.economy;

import com.google.gson.Gson;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import vn.aphongvn.phong.api.TextStyle;

import java.util.List;

/**
 * Khóa đồ (/khoa) — IDEA-0718.
 * Bật/tắt khóa cho vật phẩm đang cầm; chặn ném rơi khi đã khóa.
 */
public final class LockService implements Listener {

    private final PhongEconomyPlugin plugin;

    public LockService(PhongEconomyPlugin plugin) {
        this.plugin = plugin;
    }

    public String toggle(Player p) {
        ItemStack hand = p.getInventory().getItemInMainHand();
        if (hand == null || hand.getType().isAir()) return "§cHãy cầm vật phẩm muốn khóa/mở khóa.";
        boolean nowLocked = ItemLock.isLocked(hand);
        ItemLock.setLocked(hand, !nowLocked);
        // Không ghi đè displayName gốc của vật phẩm (giữ tên/lore hiện có)
        p.getInventory().setItemInMainHand(hand);
        plugin.adapter().playSound(p, "UI_BUTTON_CLICK", 0.8f, nowLocked ? 0.8f : 1.2f);
        return nowLocked ? "§eĐã MỞ khóa vật phẩm — có thể giao dịch/bán." : "§aĐã KHÓA vật phẩm — không thể ném/bán/trade.";
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDrop(PlayerDropItemEvent e) {
        if (ItemLock.isBlocked(e.getItemDrop().getItemStack())) {
            e.setCancelled(true);
            plugin.msg(e.getPlayer(), "§cVật phẩm đã khóa — không thể ném rơi.");
        }
    }
}
