package vn.tntd.craft;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import vn.aphongvn.phong.api.ItemModelUtil;
import vn.aphongvn.phong.api.TextStyle;
import vn.aphongvn.phong.core.PhongCore;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Các vật phẩm PhongCraft (nguyên liệu, đan dược, bùa) + chặn vanilla chế tạo/anvil + buff XP. */
public final class MaterialService implements Listener {

    private final PhongCraftPlugin plugin;
    private final PhongCore core;
    private final ConcurrentHashMap<UUID, Long> xpBoostUntil = new ConcurrentHashMap<>();

    public MaterialService(PhongCraftPlugin plugin, PhongCore core) {
        this.plugin = plugin;
        this.core = core;
    }

    public ItemStack giveMaterial(Player p, String id, int amount) {
        ItemStack it = CraftItems.makeMaterial(plugin, id, amount);
        var left = p.getInventory().addItem(it);
        if (!left.isEmpty()) {
            for (ItemStack rest : left.values()) plugin.mailTo(p.getUniqueId(), rest, 0, "Nguyên liệu tràn túi");
        }
        return it;
    }

    /** Đan dược tăng XP: +20% tối đa 30 phút, không cộng dồn (dùng lại chỉ gia hạn/thay thế). */
    public ItemStack makeXpPill() {
        ItemStack it = new ItemStack(Material.POTION);
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            meta.getPersistentDataContainer().set(new NamespacedKey(plugin, "phong_item_id"), org.bukkit.persistence.PersistentDataType.STRING, "XpPill");
            // ISSUE-017: KHÔNG gắn phong_item_uuid ngẫu nhiên cho vật phẩm tiêu hao thường (tránh phá stack)
            meta.displayName(TextStyle.plainStyle(vn.aphongvn.phong.api.TextStyle.legacy("§d✦ §fTăng Tu Vi Đan")));
            List<net.kyori.adventure.text.Component> lore = new ArrayList<>();
            lore.add(TextStyle.plainStyle(vn.aphongvn.phong.api.TextStyle.legacy("§7+20% XP nhận được trong 30 phút")));
            lore.add(TextStyle.plainStyle(vn.aphongvn.phong.api.TextStyle.legacy("§8Không cộng dồn")));
            vn.aphongvn.phong.api.TextStyle.setWrappedLore(meta, lore);
            it.setItemMeta(meta);
            ItemModelUtil.apply(it, "mat_xppill");
        }
        return it;
    }

    public double xpBoostMultiplier(Player p) {
        Long until = xpBoostUntil.get(p.getUniqueId());
        if (until == null || until < System.currentTimeMillis()) return 1.0;
        return 1.0 + plugin.getConfig().getDouble("pills.xp-bonus-percent", 20.0) / 100.0;
    }

    public boolean hasXpBoost(Player p) {
        Long until = xpBoostUntil.get(p.getUniqueId());
        return until != null && until >= System.currentTimeMillis();
    }

    public long xpBoostRemainingSeconds(Player p) {
        Long until = xpBoostUntil.get(p.getUniqueId());
        return until == null ? 0L : Math.max(0L, (until - System.currentTimeMillis()) / 1000L);
    }

    @EventHandler
    public void onConsume(PlayerItemConsumeEvent e) {
        ItemStack it = e.getItem();
        if (it == null || it.getItemMeta() == null) return;
        String id = it.getItemMeta().getPersistentDataContainer()
                .get(new NamespacedKey(plugin, "phong_item_id"), org.bukkit.persistence.PersistentDataType.STRING);
        if (!"XpPill".equals(id)) return;
        int mins = plugin.getConfig().getInt("pills.duration-minutes", 30);
        // Không cộng dồn: đặt lại đúng mốc now + 30 phút
        xpBoostUntil.put(e.getPlayer().getUniqueId(), System.currentTimeMillis() + mins * 60_000L);
        plugin.msg(e.getPlayer(), "§dĐã dùng Tăng Tu Vi Đan: +20% XP trong " + mins + " phút.");
    }

    /** Vật phẩm PhongCraft không bao giờ được dùng để đặt block. */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent e) {
        if (CraftItems.pdcId(plugin, e.getItemInHand()) != null) {
            e.setCancelled(true);
        }
    }

    /** Vanilla crafting không được tiêu thụ hay tạo ra vật phẩm PhongCraft. */
    @EventHandler(priority = EventPriority.HIGH)
    public void onPrepareCraft(PrepareItemCraftEvent e) {
        boolean hasPhong = false;
        for (ItemStack it : e.getInventory().getMatrix()) {
            if (it != null && CraftItems.pdcId(plugin, it) != null) { hasPhong = true; break; }
        }
        if (hasPhong) e.getInventory().setResult(null);
    }

    /** Vanilla anvil không được dùng để đổi tên/ghép vật phẩm PhongCraft. */
    @EventHandler(priority = EventPriority.HIGH)
    public void onPrepareAnvil(PrepareAnvilEvent e) {
        ItemStack first = e.getInventory().getItem(0);
        ItemStack second = e.getInventory().getItem(1);
        boolean hasPhong = (first != null && CraftItems.pdcId(plugin, first) != null)
                || (second != null && CraftItems.pdcId(plugin, second) != null);
        if (hasPhong) e.setResult(null);
    }
}
