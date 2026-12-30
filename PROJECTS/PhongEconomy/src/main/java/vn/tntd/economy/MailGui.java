package vn.tntd.economy;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import vn.aphongvn.phong.api.MenuService;
import vn.aphongvn.phong.api.TextStyle;
import vn.aphongvn.phong.core.gui.BaseScreen;

import java.util.ArrayList;
import java.util.List;

/**
 * MailGui (/hopthu) — hộp thư nhận vật phẩm/tiền/Công Đức trả về — dùng MenuService/BaseScreen
 * (IDEA-0687, 0723). Nút "Nhận tất cả" ở slot 45, Đóng ở 53. Mỗi thư chỉ nhận đúng 1 lần.
 */
public final class MailGui {

    public static final int CLAIM_ALL_SLOT = MailRules.CLAIM_ALL_SLOT;
    public static final int CLOSE_SLOT = MailRules.CLOSE_SLOT;
    private static final int MAIL_SLOTS = MailRules.ITEM_SLOTS;

    private final PhongEconomyPlugin plugin;
    private final BaseScreen base;

    public MailGui(PhongEconomyPlugin plugin) {
        this.plugin = plugin;
        this.base = new BaseScreen(plugin.core().menus());
    }

    public void open(Player p) {
        MenuService.Menu menu = base.create("Hộp thư", 54);
        List<EconomyStore.MailEntry> list = plugin.mailService().pending(p.getUniqueId());
        menu.getInventory().setItem(4, EcoUi.icon(EcoUi.material("ENDER_CHEST"),
                "§6✦ " + TextStyle.smallCapsVi("Hộp Thư Cá Nhân"),
                List.of("§8 · §f" + TextStyle.smallCapsVi("Thư chờ nhận") + ": §e" + list.size(),
                        "§8 · §fNhận đồ hoàn trả, tiền bán & thưởng sự kiện.")));
        int[] slots = {10,11,12,13,14,15,16, 19,20,21,22,23,24,25, 28,29,30,31,32,33,34, 37,38,39,40,41,42,43};
        int slot = 0;
        for (EconomyStore.MailEntry m : list) {
            if (slot >= slots.length || slot >= MAIL_SLOTS) break;
            ItemStack icon;
            List<String> lore = new ArrayList<>();
            lore.add("§8 · §f" + (m.note == null ? "Thư hệ thống" : m.note));
            if (m.money > 0) lore.add("§8 · §f" + TextStyle.smallCapsVi("Linh Thạch") + ": §e" + EcoUi.money(m.money));
            if (m.cdDelta > 0) lore.add("§8 · §f" + TextStyle.smallCapsVi("Công Đức") + ": §b" + CurrencyFormat.formatMerit(m.cdDelta));
            lore.add("§e▸ Chuột trái để nhận thư");
            if (m.itemBase64 != null && !m.itemBase64.isEmpty()) {
                ItemStack it = EconomyStore.decodeItem(m.itemBase64);
                icon = it == null ? EcoUi.icon(EcoUi.material("BARRIER"), "§cVật phẩm lỗi", lore) : withLore(it, lore);
            } else {
                icon = EcoUi.icon(EcoUi.material("GOLD_INGOT"), "§6" + EcoUi.money(m.money), lore);
            }
            final String mailId = m.id;
            base.button(menu, slots[slot], icon, player -> {
                MailService.ClaimResult r = plugin.mailService().claimOne(player, mailId);
                if (r == MailService.ClaimResult.FAILED_DEPOSIT) plugin.msg(player, "§cKhông nhận được tiền lúc này — thư vẫn giữ nguyên.");
                else if (r == MailService.ClaimResult.ALREADY_CLAIMED) plugin.msg(player, "§eThư này đã được nhận trước đó.");
                else if (r == MailService.ClaimResult.CLAIMED) {
                    plugin.adapter().playSound(player, "BLOCK_NOTE_BLOCK_CHIME", 1f, 1.2f);
                    plugin.msg(player, "§aĐã nhận thư.");
                }
                open(player);
            });
            slot++;
        }
        if (list.isEmpty()) {
            menu.getInventory().setItem(22, BaseScreen.emptyState("hopthu", "Hộp thư trống"));
        }
        base.button(menu, CLAIM_ALL_SLOT, EcoUi.icon(EcoUi.material("CHEST"), "§6Nhận tất cả",
                List.of("§7Nhận tối đa theo số ô trống túi", "§7Thư chỉ có tiền không cần ô trống")), player -> {
            int n = plugin.mailService().claimAll(player);
            plugin.msg(player, n > 0 ? "§aĐã nhận " + n + " thư." : "§eKhông còn thư phù hợp hoặc túi đã đầy.");
            if (n > 0) plugin.adapter().playSound(player, "BLOCK_NOTE_BLOCK_CHIME", 1f, 1.2f);
            open(player);
        });
        base.setCloseAt(menu, CLOSE_SLOT);
        plugin.core().menus().open(p, menu);
    }

    private static ItemStack withLore(ItemStack baseItem, List<String> lore) {
        ItemStack copy = baseItem.clone();
        ItemMeta meta = copy.getItemMeta();
        if (meta != null) {
            List<Component> l = new ArrayList<>();
            for (String s : lore) l.add(TextStyle.plainStyle(Component.text(s)));
            vn.aphongvn.phong.api.TextStyle.setWrappedLore(meta, l);
            copy.setItemMeta(meta);
        }
        return copy;
    }
}
