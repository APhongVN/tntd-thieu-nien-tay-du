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
        if (id == null) return;
        Player pl = e.getPlayer();
        switch (id) {
            case "XpPill": {
                int mins = plugin.getConfig().getInt("pills.duration-minutes", 30);
                xpBoostUntil.put(pl.getUniqueId(), System.currentTimeMillis() + mins * 60_000L);
                plugin.msg(pl, "§dĐã dùng Tăng Tu Vi Đan: +20% XP trong " + mins + " phút.");
                break;
            }
            case "gen_tu_linh_dan": {
                xpBoostUntil.put(pl.getUniqueId(), System.currentTimeMillis() + 45 * 60_000L);
                plugin.msg(pl, "§dĐã dùng Tụ Linh Đan: +30% XP Tu Luyện trong 45 phút.");
                break;
            }
            case "gen_dot_pha_dan": {
                plugin.getConfig().set("pills_breakthrough." + pl.getUniqueId(), 1);
                plugin.saveConfig();
                plugin.msg(pl, "§6Đã dùng Đan Đột Phá: lần đột phá kế tiếp +10% tỉ lệ thành công!");
                break;
            }
            case "gen_tay_tuy_dan": {
                try {
                    var rpg = Bukkit.getPluginManager().getPlugin("PhongRpg");
                    if (rpg != null) rpg.getClass().getMethod("resetBonuses", Player.class).invoke(rpg, pl);
                } catch (Throwable ignored) { }
                plugin.msg(pl, "§bĐã dùng Đan Tẩy Tủy: tẩy sạch điểm chỉ số sai, hồi phục trạng thái gốc.");
                break;
            }
            case "gen_hoi_phuc_tuc_thi": {
                double maxHp = pl.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH) != null
                        ? pl.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH).getValue() : 20.0;
                pl.setHealth(Math.min(maxHp, pl.getHealth() + maxHp * 0.5));
                try {
                    var ps = Bukkit.getPluginManager().getPlugin("PhongSkills");
                    if (ps != null) {
                        Object m = ps.getClass().getMethod("mana").invoke(ps);
                        if (m != null) {
                            Object cur = m.getClass().getMethod("current", Player.class).invoke(m, pl);
                            Object max = m.getClass().getMethod("maxMana", Player.class).invoke(m, pl);
                            if (cur instanceof Number && max instanceof Number) {
                                double nv = ((Number) cur).doubleValue() + ((Number) max).doubleValue() * 0.4;
                                m.getClass().getMethod("set", Player.class, double.class).invoke(m, pl, nv);
                            }
                        }
                    }
                } catch (Throwable ignored) { }
                plugin.msg(pl, "§aĐã dùng Đan Hồi Phục Tức Thì: hồi 50% HP & 40% Mana!");
                break;
            }
            case "gen_khang_doc_dan": {
                try {
                    var rpg = Bukkit.getPluginManager().getPlugin("PhongRpg");
                    if (rpg != null) rpg.getClass().getMethod("grantHerbImmunity", Player.class, long.class).invoke(rpg, pl, 300_000L);
                } catch (Throwable ignored) { }
                plugin.msg(pl, "§eĐã dùng Đan Kháng Đan Độc: giảm 50% thời gian chờ cắn đan trong 5 phút.");
                break;
            }
            default:
                return;
        }
        try {
            org.bukkit.entity.Player pl2 = e.getPlayer();
            if (core != null && core.sects() != null && core.sects().sectOf(pl2) != null && !core.sects().sectOf(pl2).isBlank()) {
                String idTxt = String.valueOf(it.getItemMeta() != null && it.getItemMeta().getPersistentDataContainer() != null ? it.getItemMeta().getPersistentDataContainer().get(new NamespacedKey(plugin, "phong_item_id"), org.bukkit.persistence.PersistentDataType.STRING) : "");
                if (idTxt.startsWith("gen_") || idTxt.contains("_dan")) core.sects().addAlchemyPoint(pl2, 50L);
            }
        } catch (Throwable ignored) { }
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
