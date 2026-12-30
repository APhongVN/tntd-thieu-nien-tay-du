package vn.tntd.economy;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import vn.aphongvn.phong.api.EconomyService;
import vn.aphongvn.phong.api.TextStyle;
import vn.aphongvn.phong.core.PhongCore;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Chợ người chơi /cho (GUI) + mua/bán/hủy + hạn mức NPC + /shop + /hopthu. */
public final class MarketService implements Listener {

    private final PhongEconomyPlugin plugin;
    private final PhongCore core;
    private final EconomyStore store;

    public MarketService(PhongEconomyPlugin plugin, PhongCore core, EconomyStore store) {
        this.plugin = plugin;
        this.core = core;
        this.store = store;
    }

    // ===================== /cho GUI (chuyển sang MenuService/BaseScreen — MarketGui) =====================

    public void openMarket(Player p, int page) {
        plugin.marketGui().openMarket(p, page);
    }

    private String nameOf(UUID id) {
        String n = Bukkit.getOfflinePlayer(id).getName();
        return n == null ? id.toString().substring(0, 8) : n;
    }

    // ===================== ĐĂNG BÁN / MUA / HỦY =====================

    public String listItem(Player p, int price) {
        if (plugin.isEconomyFrozen()) return "§cKinh tế đang ĐÓNG BĂNG — tạm khóa chợ.";
        if (!store.isLoaded()) return "§cChợ chưa sẵn sàng, thử lại sau giây lát.";
        int min = plugin.getConfig().getInt("market.min-price", 1);
        int max = plugin.getConfig().getInt("market.max-price", 1000000);
        if (price < min || price > max) return "§cGiá phải từ " + min + " đến " + max + ".";
        int maxList = plugin.getConfig().getInt("market.max-listings-per-player", 10);
        if (store.countActiveBySeller(p.getUniqueId()) >= maxList) return "§cBạn đã có tối đa " + maxList + " tin đang bán.";
        ItemStack hand = p.getInventory().getItemInMainHand();
        if (hand == null || hand.getType().isAir()) return "§cHãy cầm vật phẩm muốn bán trên tay.";
        if (ItemLock.isBlocked(hand)) return "§cVật phẩm đã khóa (/khoa) hoặc soulbound — không thể đăng chợ (IDEA-0718).";
        if (vn.aphongvn.phong.api.PluginItemPolicy.isBlockedFromAuction(hand)) {
            return "§cVật phẩm Công Đức hoặc linh bài chiến đấu không thể đăng chợ.";
        }
        EconomyStore.Listing l = new EconomyStore.Listing();
        l.id = UUID.randomUUID().toString().substring(0, 8);
        l.seller = p.getUniqueId();
        l.itemBase64 = EconomyStore.encodeItem(hand.clone());
        l.price = price;
        l.createdAt = System.currentTimeMillis();
        // Thuế đăng tin 1% (IDEA-0689)
        double listFeePct = plugin.getConfig().getDouble("market.list-fee-percent", 1.0);
        int listFee = MarketTaxLogic.listingFee(price, listFeePct);
        if (listFee > 0) {
            if (core.economy() == null || !core.economy().isVaultAvailable()) return "§cKinh tế (Vault) chưa sẵn sàng.";
            var feeRes = core.economy().withdraw(p.getUniqueId(), listFee, "market_list_fee_" + l.id);
            if (feeRes != null && !feeRes.isSuccess()) return "§cCần " + EcoUi.money(listFee) + " phí đăng tin (1%).";
            plugin.faucet().recordSink("market_fee", listFee);
        }
        ItemStack toSell = hand.clone();
        p.getInventory().setItemInMainHand(null);
        l.itemBase64 = EconomyStore.encodeItem(toSell);
        store.addListingWithFee(l, listFee);
        plugin.adapter().playSound(p, "UI_BUTTON_CLICK", 1f, 1f);
        return "§aĐã đăng bán " + toSell.getType().name() + " ×" + toSell.getAmount() + " giá " + EcoUi.money(price)
                + " (mã " + l.id + ", hết hạn sau " + plugin.getConfig().getInt("market.expire-hours", 48) + " giờ).";
    }

    public String cancelListing(Player p, String id) {
        EconomyStore.Listing l = store.getListing(id);
        if (l == null || !"ACTIVE".equals(l.status)) return "§cKhông tìm thấy tin đang bán mã " + id + ".";
        if (!l.seller.equals(p.getUniqueId()) && !p.hasPermission("phong.eco.admin")) return "§cĐây không phải tin của bạn.";
        store.cancelListing(id);
        store.addMail(l.seller, EconomyStore.decodeItem(l.itemBase64), 0, "Hủy tin chợ " + id);
        return "§aĐã hủy tin " + id + " — vật phẩm đã gửi vào /hopthu.";
    }

    /** Mua tin chợ: nguyên tử 1 người mua (markSoldAtomic), trừ tiền → hộp thư; lỗi thì hoàn. */
    public String buyListing(Player buyer, String id) {
        if (plugin.isEconomyFrozen()) return "§cKinh tế đang ĐÓNG BĂNG — tạm khóa chợ.";
        if (!store.isLoaded()) return "§cChợ chưa sẵn sàng, thử lại sau giây lát.";
        EconomyStore.Listing l = store.getListing(id);
        if (l == null || !"ACTIVE".equals(l.status)) {
            plugin.adapter().playSound(buyer, "ENTITY_VILLAGER_NO", 1f, 1f);
            return "§cTin này đã được bán hoặc không tồn tại.";
        }
        if (l.seller.equals(buyer.getUniqueId())) return "§cBạn không thể mua tin của chính mình.";
        // Bước 1: giữ chỗ nguyên tử (chỉ 1 lần thành công dù click đồng thời)
        if (!store.markSoldAtomic(id, buyer.getUniqueId())) {
            plugin.adapter().playSound(buyer, "ENTITY_VILLAGER_NO", 1f, 1f);
            return "§cTin này vừa được người khác mua.";
        }
        double feePct = plugin.getConfig().getDouble("market.fee-percent", 5.0);
        int net = EconomyMath.marketNetProceeds(l.price, feePct);
        EconomyService econ = core.economy();
        if (econ == null || !econ.isVaultAvailable()) {
            // Hoàn trạng thái
            store.revertSold(id, buyer.getUniqueId());
            return "§cKinh tế chưa sẵn sàng.";
        }
        EconomyService.Result pay = econ.withdraw(buyer.getUniqueId(), l.price, "market_buy_" + l.id);
        if (!pay.isSuccess()) {
            store.revertSold(id, buyer.getUniqueId());
            plugin.adapter().playSound(buyer, "ENTITY_VILLAGER_NO", 1f, 1f);
            return "§cKhông đủ " + EcoUi.money(l.price) + " để mua.";
        }
        ItemStack item = EconomyStore.decodeItem(l.itemBase64);
        if (item != null) store.addMail(buyer.getUniqueId(), item, 0, "Mua từ chợ (" + l.id + ")");
        if (net > 0) store.addMail(l.seller, null, net, "Tiền bán chợ (" + l.id + ", phí " + feePct + "%)");
        int fee = Math.max(0, l.price - net);
        if (fee > 0) plugin.faucet().recordSink("market_fee", fee);
        store.saveMarket();
        plugin.adapter().playSound(buyer, "BLOCK_NOTE_BLOCK_CHIME", 1f, 1.2f);
        return "§aMua thành công " + (item == null ? "vật phẩm" : item.getType().name()) + " — nhận trong /hopthu. "
                + "Người bán nhận " + EcoUi.money(net) + " (phí " + EcoUi.money(l.price - net) + ").";
    }

    // ===================== SHOP (chuyển sang MarketGui) =====================

    public void openShop(Player p) {
        plugin.marketGui().openShop(p);
    }

    /** Mua 1 vật phẩm từ shop (trừ tiền → trao đồ hoặc hộp thư). */
    public String buyFromShop(Player p, String matName) {
        int buy = plugin.getConfig().getInt("shop.items." + matName + ".buy", 0);
        int sell = plugin.getConfig().getInt("shop.items." + matName + ".sell", 0);
        if (buy <= 0 || !EconomyMath.isValidShopPrice(buy, sell)) return "§cMặt hàng không hợp lệ.";
        EconomyService.Result res = core.economy().withdraw(p.getUniqueId(), buy, "shop_buy_" + matName);
        if (!res.isSuccess()) {
            plugin.adapter().playSound(p, "ENTITY_VILLAGER_NO", 1f, 1f);
            return "§cKhông đủ " + EcoUi.money(buy) + ".";
        }
        Material m = EcoUi.material(matName);
        ItemStack it = new ItemStack(m, 1);
        var left = p.getInventory().addItem(it);
        for (ItemStack rest : left.values()) store.addMail(p.getUniqueId(), rest, 0, "Mua shop (túi đầy)");
        plugin.adapter().playSound(p, "BLOCK_NOTE_BLOCK_CHIME", 1f, 1.2f);
        return "§aĐã mua " + m.name() + " giá " + EcoUi.money(buy) + ".";
    }

    /** Bán 1 vật phẩm cho shop — chỉ đồ vanilla thường, chặn đồ custom (ISSUE-016 / IDEA-0683), trần NPC 2000/người/ngày. */
    public String sellToShop(Player p, String matName) {
        int sell = plugin.getConfig().getInt("shop.items." + matName + ".sell", 0);
        int buy = plugin.getConfig().getInt("shop.items." + matName + ".buy", 0);
        if (sell <= 0 || !EconomyMath.isValidShopPrice(buy, sell)) return "§cMặt hàng không hợp lệ.";
        Material m = EcoUi.material(matName);
        // Tìm 1 ô chứa đồ vanilla thường (không custom name/lore/PDC/enchant/CMD) — không bán nhầm bảo vật
        int plainSlot = -1;
        var inv = p.getInventory();
        for (int slot = 0; slot < inv.getSize(); slot++) {
            ItemStack it = inv.getItem(slot);
            if (it == null || it.getType() != m) continue;
            CoinItem plain = coinCheck(it);
            if (plain.slot >= 0) { plainSlot = slot; break; }
        }
        if (plainSlot < 0) {
            boolean hasAnything = p.getInventory().containsAtLeast(new ItemStack(m), 1);
            if (hasAnything) return "§cKhông thể bán vật phẩm tùy chỉnh/đặc biệt cho NPC (chỉ đồ vanilla thường).";
            return "§cBạn không có " + m.name() + ".";
        }
        int allowed = plugin.faucet().allowNpcSell(p.getUniqueId(), sell);
        if (!MarketProtectLogic.canSellToNpc(false, true, allowed, sell)) {
            plugin.adapter().playSound(p, "ENTITY_VILLAGER_NO", 1f, 1f);
            return allowed <= 0
                    ? "§cĐã đạt trần bán NPC " + EconomyMath.DAILY_NPC_CAP + " Linh Thạch hôm nay."
                    : "§cHạn mức còn lại hôm nay chỉ " + EcoUi.money(allowed) + " — không đủ bán vật phẩm này.";
        }
        inv.setItem(plainSlot, null);
        EconomyService.Result dep = core.economy().deposit(p.getUniqueId(), sell, "shop_sell_" + matName);
        if (!dep.isSuccess()) {
            inv.addItem(new ItemStack(m, 1));
            return "§cGiao dịch thất bại.";
        }
        plugin.faucet().recordNpcSell(p.getUniqueId(), sell);
        plugin.adapter().playSound(p, "BLOCK_NOTE_BLOCK_CHIME", 1f, 1.2f);
        return "§aĐã bán " + m.name() + " nhận " + EcoUi.money(sell) + ".";
    }

    private static final class CoinItem { final int slot; CoinItem(int slot) { this.slot = slot; } }

    /** Phân tích ItemStack: trả slot nếu là đồ vanilla thường, ngược lại -1. */
    private static CoinItem coinCheck(ItemStack it) {
        if (it == null || it.getType().isAir()) return new CoinItem(-1);
        var meta = it.getItemMeta();
        if (meta == null) return new CoinItem(-1);
        boolean custom = MarketProtectLogic.isCustomItem(
                meta.hasDisplayName(),
                meta.hasLore(),
                !meta.getPersistentDataContainer().isEmpty(),
                !meta.getEnchants().isEmpty(),
                meta.hasCustomModelData());
        return custom ? new CoinItem(-1) : new CoinItem(0);
    }

    // ===================== HỘP THƯ (chuyển sang MailGui, dữ liệu SQL mailbox) =====================

    public void openMail(Player p) {
        plugin.mailGui().open(p);
    }
}
