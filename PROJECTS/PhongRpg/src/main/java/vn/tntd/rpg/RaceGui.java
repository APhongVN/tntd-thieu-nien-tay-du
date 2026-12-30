package vn.tntd.rpg;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import vn.aphongvn.phong.api.ItemModelUtil;
import vn.aphongvn.phong.api.LoreComposer;
import vn.aphongvn.phong.api.MenuService;
import vn.aphongvn.phong.api.ScreenLayout;
import vn.aphongvn.phong.api.TextStyle;
import vn.aphongvn.phong.core.gui.BaseScreen;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * RaceGui (/race) — P45: 7 tộc Tây Du thiết kế chuẩn theo mẫu mau lore toc.jpg.
 * Người chơi phải MUA để mở khóa từng tộc rồi mới được kích hoạt dùng cùng tướng.
 */
public final class RaceGui {

    public static final int SIZE = 54;
    public static final int HEADER_SLOT = 4;
    public static final int[] RACE_SLOTS = {19, 21, 23, 25, 29, 31, 33};
    public static final int BACK_SLOT = ScreenLayout.SLOT_LOBBY;
    public static final int CLOSE_SLOT = ScreenLayout.SLOT_CLOSE;

    private final PhongRpgPlugin plugin;
    private final BaseScreen base;

    public RaceGui(PhongRpgPlugin plugin) {
        this.plugin = plugin;
        this.base = new BaseScreen(plugin.menus());
    }

    public void open(Player p) {
        RpgProfile pr = plugin.rpg().get(p);
        RaceCatalog.RaceType cur = plugin.rpg().raceTypeOf(p.getUniqueId());
        MenuService.Menu menu = base.create("Chọn Tộc Tây Du", SIZE);

        menu.getInventory().setItem(HEADER_SLOT, icon(Material.DRAGON_BREATH,
                TextStyle.blinkGradient("✦ Tộc Tây Du ✦", "#FACC15", "#C084FC"),
                List.of(
                        "§fĐang kích hoạt: " + cur.legacy + TextStyle.bold(cur.display),
                        "§fHiệu ứng: §a" + cur.bonus,
                        LoreComposer.divider("§8", 28),
                        "§fMua §eTộc Lệnh§f tại đây rồi chuột phải trên tay để kích hoạt.",
                        "§fTộc Lệnh bán được tại §e/ah §fvà giao dịch được."
                )));

        RaceCatalog.RaceType[] races = RaceCatalog.RaceType.values();
        for (int i = 0; i < races.length && i < RACE_SLOTS.length; i++) {
            RaceCatalog.RaceType r = races[i];
            boolean owned = pr.ownsRace(r.key);
            boolean active = r == cur && owned;
            List<String> lore = new ArrayList<>();
            // Chuẩn mau lore toc.jpg: tên tộc đậm màu + mô tả trắng, ↑ xanh / ↓ đỏ, 3 nhóm Sức Mạnh / Khéo Léo / Trí Tuệ
            lore.add("§8[" + TextStyle.hexTag(r.hex) + TextStyle.bold(r.display) + "§8] §8· §7" + r.theme);
            lore.add(LoreComposer.divider("§8", 30));
            lore.addAll(LoreComposer.wrapWords("§f" + r.desc));
            lore.add("");
            for (String pro : r.pros) lore.add("§a↑ §f" + pro);
            for (String con : r.cons) lore.add("§c↓ §f" + con);
            lore.add("");
            lore.add(TextStyle.bold("§6" + TextStyle.smallCapsVi("Sức Mạnh")));
            lore.add("  §fSát Thương: §c" + r.smDmg);
            lore.add("  §fTốc Đánh: §e" + r.smAtkSpd);
            lore.add("  §fMáu Tối Đa: §a" + r.smHp);
            lore.add("");
            lore.add(TextStyle.bold("§b" + TextStyle.smallCapsVi("Khéo Léo")));
            lore.add("  §fKháng Bật Lùi: §a" + r.klKb);
            lore.add("  §fTốc Chạy: §b" + r.klSpd);
            lore.add("  §fGiảm Ma Sát: §d" + r.klFric);
            lore.add("");
            lore.add(TextStyle.bold("§d" + TextStyle.smallCapsVi("Trí Tuệ")));
            lore.add("  §fMana Tối Đa: §b" + r.ttMana);
            lore.add("  §fHồi Máu: §a" + r.ttHpRegen);
            lore.add("  §fHồi Mana: §9" + r.ttManaRegen);
            lore.add(LoreComposer.divider("§8", 30));
            if (active) {
                lore.add("§a✔ Đang kích hoạt tộc này");
            } else if (owned) {
                lore.add("§b✔ Đã sở hữu §8· §e▸ Chuột trái để kích hoạt ngay");
            } else {
                lore.add("§fGiá mua Tộc Lệnh: §e" + String.format(Locale.ROOT, "%,d", r.price) + " Linh Thạch");
                lore.add("§e▸ Chuột trái để mua Tộc Lệnh (dùng trên tay)");
            }
            Material mat = iconMaterial(r.icon, active);
            ItemStack rItem = icon(mat, (active ? "§a✔ " : "") + TextStyle.blinkGradient(r.display, r.hex, "#FFFFFF"), lore);
            ItemModelUtil.apply(rItem, "race_" + r.key.toLowerCase(Locale.ROOT));
            base.buttonNoDebounce(menu, RACE_SLOTS[i], rItem, player -> {
                RpgService.RaceChangeResult res;
                if (pr.ownsRace(r.key)) {
                    res = plugin.rpg().buyOrSelectRace(player, r.key);
                } else {
                    res = plugin.rpg().buyRaceToken(player, r.key);
                }
                plugin.msg(player, (res.success ? "§a✔ " : "§c✖ ") + res.message);
                plugin.adapter().playSound(player, res.success ? "ENTITY_PLAYER_LEVELUP" : "ENTITY_VILLAGER_NO", 1f, 1f);
                open(player);
            });
        }

        base.buttonNoDebounce(menu, BACK_SLOT, icon(Material.COMPASS, "§6Về Hồ Sơ",
                List.of("§fMở /hoso xem hồ sơ nhân vật")), player -> {
            player.closeInventory();
            player.performCommand("hoso");
        });
        base.setCloseAt(menu, CLOSE_SLOT);
        plugin.menus().open(p, menu);
    }

    private static Material iconMaterial(RaceCatalog.MaterialKind kind, boolean active) {
        Material b;
        switch (kind) {
            case BONE: b = Material.BONE; break;
            case FEATHER: b = Material.FEATHER; break;
            case LOTUS: b = Material.LILY_PAD; break;
            case DRAGON: b = Material.PRISMARINE_SHARD; break;
            case NETHER_STAR: b = Material.NETHER_STAR; break;
            case SKULL: b = Material.PLAYER_HEAD; break;
            default: b = Material.STICK; break;
        }
        return active ? Material.NETHER_STAR : b;
    }

    public static ItemStack icon(Material mat, String name, List<String> loreLines) {
        ItemStack it = new ItemStack(mat);
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            meta.displayName(TextStyle.legacyAllowBold(name));
            LoreComposer.apply(meta, loreLines, true);
            it.setItemMeta(meta);
        }
        return it;
    }
}
