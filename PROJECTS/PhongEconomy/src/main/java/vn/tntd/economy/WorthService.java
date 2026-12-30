package vn.tntd.economy;

import org.bukkit.entity.Player;
import vn.aphongvn.phong.api.PluginItemPolicy;

import java.lang.reflect.Method;

/**
 * WorthService — lệnh /worth (Linh Thạch ước tính qua API EconomyShopGUI, fallback cấu hình PhongEconomy).
 * Tuyệt đối chặn item custom `tntd:*` / đồ khóa (không có giá bán cho NPC).
 */
public final class WorthService {

    private final PhongEconomyPlugin plugin;

    public WorthService(PhongEconomyPlugin plugin) {
        this.plugin = plugin;
    }

    public static final class Quote {
        public final boolean blocked;
        public final double price;
        public final String reason;

        public Quote(boolean blocked, double price, String reason) {
            this.blocked = blocked;
            this.price = price;
            this.reason = reason == null ? "" : reason;
        }
    }

    public Quote quote(Player p, org.bukkit.inventory.ItemStack it) {
        if (it == null || it.getType().isAir()) return new Quote(false, 0.0, "Không cầm vật phẩm nào");
        if (PluginItemPolicy.isBlockedFromShopSell(it)) {
            return new Quote(true, 0.0, "Đồ custom tntd:* / khóa không bán cho cửa hàng server");
        }
        double api = queryEconomyShopGui(p, it);
        if (api > 0) return new Quote(false, api, "Giá bán theo EconomyShopGUI");
        double fallback = fallbackConfigPrice(it.getType().name());
        return new Quote(false, fallback, fallback > 0 ? "Giá bán theo bảng PhongEconomy" : "Vật phẩm không có giá thu mua tại /shop");
    }

    private double queryEconomyShopGui(Player p, org.bukkit.inventory.ItemStack it) {
        try {
            Class<?> hook = Class.forName("me.gypopo.economyshopgui.api.EconomyShopGUIHook");
            try {
                Method m2 = hook.getMethod("getItemSellPrice", Player.class, org.bukkit.inventory.ItemStack.class);
                Object v2 = m2.invoke(null, p, it);
                if (v2 instanceof Number n && Double.isFinite(n.doubleValue()) && n.doubleValue() > 0) return n.doubleValue();
            } catch (NoSuchMethodException ignored) { /* dùng overload 1 tham số */ }
            Method m = hook.getMethod("getItemSellPrice", org.bukkit.inventory.ItemStack.class);
            Object v = m.invoke(null, it);
            if (v instanceof Number n && Double.isFinite(n.doubleValue()) && n.doubleValue() > 0) return n.doubleValue();
        } catch (Throwable ignored) { /* ESGUI chưa sẵn sàng */ }
        return 0.0;
    }

    public double fallbackConfigPrice(String materialName) {
        if (materialName == null) return 0.0;
        return plugin.getConfig().getDouble("shop.items." + materialName + ".sell", 0.0);
    }

    public String format(Quote q) {
        if (q == null) return "§cKhông có dữ liệu.";
        if (q.blocked) return "§c" + q.reason + " — không thể bán tại /shop.";
        if (q.price <= 0) return "§e" + q.reason + ".";
        return "§6✦ Ước tính bán tại /shop: §e" + EcoUi.money((int) Math.round(q.price)) + " §8(" + q.reason + ")";
    }
}
