package vn.tntd.economy;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.inventory.ItemStack;
import vn.aphongvn.phong.api.PluginItemPolicy;

import java.lang.reflect.Method;
import java.util.Locale;

/**
 * EconomyGuards — Gate B:
 * 1. Chặn tuyệt đối bán/auto-sell đồ custom `tntd:*` hoặc đồ khóa vào EconomyShopGUI
 *    (bắt PreTransactionEvent qua registerEvent reflection, cancel giao dịch SELL*).
 * 2. Chặn đăng bán đồ đã `/lock`, soulbound/Công Đức hoặc Linh Bài/vũ khí tướng lên AuctionHouse `/ah sell|bid`.
 * 3. Chặn dùng `COST`/Công Đức: mọi giao dịch chợ/AH chỉ định giá Linh Thạch.
 * 4. Gate D: thu phí đăng tin 1% khi đăng `/ah sell <giá>` (bổ sung cho thuế bán 5% của AuctionHouse).
 */
public final class EconomyGuards implements Listener {

    private final PhongEconomyPlugin plugin;

    public EconomyGuards(PhongEconomyPlugin plugin) {
        this.plugin = plugin;
    }

    /** Đăng ký listener động với PreTransactionEvent của EconomyShopGUI (không cần compileOnly). */
    public void registerShopGuard() {
        if (Bukkit.getPluginManager().getPlugin("EconomyShopGUI") == null) return;
        try {
            @SuppressWarnings("unchecked")
            Class<? extends Event> evCls =
                    (Class<? extends Event>) Class.forName("me.gypopo.economyshopgui.api.events.PreTransactionEvent");
            Listener dummy = new Listener() {};
            Bukkit.getPluginManager().registerEvent(evCls, dummy, EventPriority.HIGH,
                    (listener, event) -> {
                        try {
                            if (!evCls.isInstance(event)) return;
                            Object type = evCls.getMethod("getTransactionType").invoke(event);
                            String typeName = type == null ? "" : String.valueOf(type).toUpperCase(Locale.ROOT);
                            boolean isSell = typeName.contains("SELL") || typeName.contains("AUTO_SELL");
                            boolean isBuy = typeName.contains("BUY") && !isSell;
                            Object plObj = evCls.getMethod("getPlayer").invoke(event);
                            Player p = plObj instanceof Player pp ? pp : null;
                            if (isBuy && p != null && plugin.getConfig().getBoolean("shop-guard.buy-cooldown-enabled", true)) {
                                long cooldownMs = plugin.getConfig().getLong("shop-guard.buy-cooldown-ms", 5000L);
                                Object stackObj = evCls.getMethod("getItemStack").invoke(event);
                                String key = p.getUniqueId() + "|" + (stackObj instanceof ItemStack? ((ItemStack) stackObj).getType().name() : "?");
                                long now = System.currentTimeMillis();
                                Long last = buyCooldown.get(key);
                                if (last != null && now - last < cooldownMs) {
                                    evCls.getMethod("setCancelled", boolean.class).invoke(event, true);
                                    long left = (cooldownMs - (now - last) + 999L) / 1000L;
                                    plugin.msg(p, "§cChờ §e" + left + "s §ctrước khi mua lại món này (chống spam).");
                                    return;
                                }
                                buyCooldown.put(key, now);
                            }
                            if (!isSell) return;
                            Object stack = evCls.getMethod("getItemStack").invoke(event);
                            if (!(stack instanceof ItemStack it)) return;
                            if (PluginItemPolicy.isBlockedFromShopSell(it)) {
                                evCls.getMethod("setCancelled", boolean.class).invoke(event, true);
                                if (p != null) {
                                    plugin.msg(p, "§cKhông thể bán vật phẩm đặc biệt/custom (tntd:*) hoặc đồ khóa cho cửa hàng server.");
                                }
                            }
                        } catch (Throwable t) {
                            vn.aphongvn.phong.api.Diag.debug("PhongEconomy/EconomyGuards.shopEvent", t);
                        }
                    }, plugin);
            plugin.getLogger().info("Đã đăng ký chặn bán item custom tntd:* + cooldown mua 5s trong EconomyShopGUI (PreTransactionEvent).");
        } catch (ClassNotFoundException ignored) {
            plugin.getLogger().info("EconomyShopGUI chưa có PreTransactionEvent — bỏ qua hook động.");
        } catch (Throwable t) {
            plugin.getLogger().warning("Không gắn được ShopGuard: " + t.getMessage());
        }
    }

    private final java.util.Map<String, Long> buyCooldown = new java.util.concurrent.ConcurrentHashMap<>();

    /** Chặn /ah sell, /ah bid, /ahm sell... nếu đang cầm đồ khóa, Công Đức/soulbound hoặc Linh Bài. */
    @org.bukkit.event.EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onPlayerCommand(PlayerCommandPreprocessEvent e) {
        String raw = e.getMessage();
        if (raw == null) return;
        String trimmed = raw.trim();
        if (!trimmed.startsWith("/")) return;
        String[] parts = trimmed.substring(1).split("\\s+");
        if (parts.length < 2) return;
        String cmd = parts[0].toLowerCase(Locale.ROOT);
        boolean isAh = cmd.equals("ah") || cmd.equals("ahm") || cmd.equals("auctionhouse");
        if (!isAh) return;
        String sub = parts[1].toLowerCase(Locale.ROOT);
        boolean isSellOrBid = sub.equals("sell") || sub.equals("bid");
        if (!isSellOrBid) return;
        Player p = e.getPlayer();
        ItemStack hand = p.getInventory().getItemInMainHand();
        if (hand == null || hand.getType().isAir()) return;
        if (PluginItemPolicy.isEconomyBlocked(hand)) {
            e.setCancelled(true);
            plugin.msg(p, "§cVật phẩm đã khóa (/lock) hoặc soulbound/Công Đức — không thể đăng bán trên /ah.");
            return;
        }
        if (PluginItemPolicy.isBlockedFromAuction(hand)) {
            e.setCancelled(true);
            plugin.msg(p, "§cVật phẩm Công Đức/linh bài chiến đấu không thể đăng bán trên /ah.");
            return;
        }
        // Chặn chỉnh hệ số tiền tệ Công Đức nhập vào lệnh
        for (int i = 2; i < parts.length; i++) {
            if (CurrencyRules.isMeritText(parts[i])) {
                e.setCancelled(true);
                plugin.msg(p, "§cChợ /ah chỉ định giá bằng Linh Thạch — Công Đức là soulbound.");
                return;
            }
        }
        // Gate D: thu phí đăng tin 1% cho AuctionHouse (plugin ngoài chỉ có thuế bán 5%) — trừ ví Vault trước khi đăng.
        if (sub.equals("sell") && plugin.core() != null && plugin.core().economy() != null
                && plugin.core().economy().isVaultAvailable()) {
            String priceArg = sanitizePrice(parts.length > 2 ? parts[2] : "");
            if (!priceArg.isEmpty()) {
                long price;
                try { price = Long.parseLong(priceArg); } catch (NumberFormatException nf) { return; }
                if (price <= 0 || price > 1_000_000_000L) return;
                int fee = MarketTaxLogic.listingFee((int) Math.min(Integer.MAX_VALUE, price),
                        plugin.getConfig().getDouble("market.list-fee-percent", 1.0));
                if (fee > 0) {
                    if (plugin.isEconomyFrozen()) {
                        e.setCancelled(true);
                        plugin.msg(p, "§cKinh tế đang ĐÓNG BĂNG — tạm khóa đăng bán /ah.");
                        return;
                    }
                    var res = plugin.core().economy().withdraw(p.getUniqueId(), fee, "auction_list_fee");
                    if (res == null || !res.isSuccess()) {
                        e.setCancelled(true);
                        plugin.msg(p, "§cCần " + EcoUi.money(fee) + " phí đăng tin (1%) để đăng /ah.");
                        return;
                    }
                    try { plugin.faucet().recordSink("market_fee", fee); } catch (Throwable ignored) { }
                }
            }
        }
    }

    static String sanitizePrice(String arg) {
        return arg == null ? "" : arg.replaceAll("[^0-9.,]", "");
    }

    private static Method unused() { return null; }
}
