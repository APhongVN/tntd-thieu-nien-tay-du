package vn.tntd.economy;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import vn.aphongvn.phong.api.MenuService;
import vn.aphongvn.phong.api.TextStyle;
import vn.aphongvn.phong.core.gui.BaseScreen;

import java.util.ArrayList;
import java.util.List;

/**
 * MarketGui — GUI chợ (/cho) & cửa hàng (/shop) dùng MenuService/BaseScreen (Chặng 7.2/7.3).
 * Các ô nội dung 0..44; thanh đáy chuẩn 45 Trang trước / 46 Trang sau / 49 Hộp thư / 53 Đóng.
 * Lưu ý: 49 = thông tin, 48 = hộp thư (giữ quy ước bản cũ).
 */
public final class MarketGui {

    private final PhongEconomyPlugin plugin;
    private final BaseScreen base;

    public MarketGui(PhongEconomyPlugin plugin) {
        this.plugin = plugin;
        this.base = new BaseScreen(plugin.core().menus());
    }

    public void openMarket(Player p, int page) {
        // P45: Hợp nhất /market sang /ah (Chợ Đấu Giá) để tránh trùng lặp khó hiểu
        if (p != null) {
            p.closeInventory();
            p.performCommand("ah");
            plugin.msg(p, "§eChợ người chơi đã hợp nhất vào §f/ah §e(Chợ Đấu Giá).");
        }
    }

    public void openShop(Player p) {
        MenuService.Menu menu = base.create("Cửa hàng §8· §6" + EcoUi.currencyName(), 54);
        menu.getInventory().setItem(4, EcoUi.icon(EcoUi.material("EMERALD"), "§6Cửa hàng Linh Thạch",
                List.of("§7Chuột trái: mua · Chuột phải: bán",
                        "§7Chỉ nhận đồ vanilla thường — không nhận đồ custom/khóa",
                        "§7Trần bán NPC mỗi ngày: §f" + EconomyMath.DAILY_NPC_CAP + " §7Linh Thạch")));
        int[] shopSlots = {10, 11, 12, 13, 14, 15, 16,
                19, 20, 21, 22, 23, 24, 25,
                28, 29, 30, 31, 32, 33, 34,
                37, 38, 39, 40, 41, 42, 43};
        int idx = 0;
        var sec = plugin.getConfig().getConfigurationSection("shop.items");
        if (sec != null) {
            for (String matName : sec.getKeys(false)) {
                if (idx >= shopSlots.length) break;
                int buy = plugin.getConfig().getInt("shop.items." + matName + ".buy", 0);
                int sell = plugin.getConfig().getInt("shop.items." + matName + ".sell", 0);
                Material m = EcoUi.material(matName);
                final int s = shopSlots[idx++];
                base.buttonRight(menu, s, EcoUi.icon(m, "§6" + m.name(), List.of(
                        "§7Mua: §e" + EcoUi.money(buy) + " §8(chuột trái)",
                        "§7Bán: §e" + EcoUi.money(sell) + " §8(chuột phải)",
                        "§8Không thể mua-bán vòng lặp kiếm lời")), player -> {
                    String res = plugin.marketService().buyFromShop(player, matName);
                    plugin.msg(player, res);
                    openShop(player);
                }, player -> {
                    String res = plugin.marketService().sellToShop(player, matName);
                    plugin.msg(player, res);
                    openShop(player);
                });
            }
        }
        base.buttonNoDebounce(menu, 45, EcoUi.icon(EcoUi.material("COMPASS"), "§6Về Đại Sảnh",
                List.of("§7Mở /tntd — Đại Sảnh Menu 54 ô")), player -> {
            player.closeInventory();
            player.performCommand("tntd");
        });
        base.setCloseAt(menu, 53);
        plugin.core().menus().open(p, menu);
    }

    private static ItemStack withLore(ItemStack baseItem, List<String> lore) {
        ItemStack copy = baseItem.clone();
        var meta = copy.getItemMeta();
        if (meta != null) {
            List<net.kyori.adventure.text.Component> l = new ArrayList<>();
            for (String s : lore) l.add(TextStyle.plainStyle(net.kyori.adventure.text.Component.text(s)));
            vn.aphongvn.phong.api.TextStyle.setWrappedLore(meta, l);
            copy.setItemMeta(meta);
        }
        return copy;
    }

    private static String nameOf(java.util.UUID id) {
        String n = org.bukkit.Bukkit.getOfflinePlayer(id).getName();
        return n == null ? id.toString().substring(0, 8) : n;
    }
}
