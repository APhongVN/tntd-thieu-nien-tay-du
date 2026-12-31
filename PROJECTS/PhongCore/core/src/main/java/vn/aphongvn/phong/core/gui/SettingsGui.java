package vn.aphongvn.phong.core.gui;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import vn.aphongvn.phong.api.MenuService;
import vn.aphongvn.phong.api.ScreenLayout;
import vn.aphongvn.phong.api.TextStyle;

import java.util.ArrayList;
import java.util.List;

/**
 * SettingsGui (/settings, alias /caidat) — GUI 54 ô (6×9) ĐẠI TU V2 Gate B:
 * 7 nút bật/tắt: scoreboard, damageCard, vfx (HIGH/MEDIUM/LOW), music, aiOffline, allowTrade, publicProfile.
 * Hàng trên: 7 nút ở ô 10..16; hàng giữa: giải thích trạng thái; đáy: về Đại Sảnh / Đóng.
 */
public final class SettingsGui {

    public static final int SIZE = 54;
    public static final int HEADER_SLOT = 4;
    public static final int BACK_SLOT = ScreenLayout.SLOT_PREV;
    public static final int CLOSE_SLOT = ScreenLayout.SLOT_CLOSE;
    private static final String[] KEYS = {
            "scoreboard", "damageCard", "vfx", "music", "aiOffline",
            "allowTrade", "publicProfile", "showCompass", "hideArmor",
            "reminder",
            "skillSlot1", "skillSlot2", "skillSlot3", "skillSlot4"
    };
    private static final String[] LABELS = {
            "Bảng điểm (sidebar)", "Thẻ sát thương", "Hiệu ứng VFX", "Nhạc nền", "AI offline",
            "Cho phép giao dịch", "Hồ sơ công khai", "La Bàn Tây Du (trong kho)", "Ẩn hiển thị giáp",
            "Lời nhắc BotHelper (10 phút)",
            "Phím Chiêu 1", "Phím Chiêu 2", "Phím Chiêu 3", "Phím Chiêu 4"
    };
    private static final int[] SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            21, 23, 24,
            29, 30, 32, 33
    };
    private static final Material[] ICONS = {
            Material.PAPER, Material.IRON_SWORD, Material.BLAZE_POWDER, Material.NOTE_BLOCK, Material.COMPARATOR,
            Material.EMERALD, Material.PLAYER_HEAD, Material.COMPASS, Material.IRON_CHESTPLATE,
            Material.BOOK,
            Material.NETHER_STAR, Material.BLAZE_POWDER, Material.ENDER_EYE, Material.PRISMARINE_SHARD
    };

    private final BaseScreen base;
    private final MenuService menus;
    private final PlayerSettings settings;

    public SettingsGui(MenuService menus, PlayerSettings settings) {
        this.menus = menus;
        this.base = new BaseScreen(menus);
        this.settings = settings;
    }

    public void open(Player p) {
        MenuService.Menu menu = base.create("Cài Đặt", SIZE);
        PlayerSettings.Data d = settings.get(p.getUniqueId());
        menu.getInventory().setItem(HEADER_SLOT, icon(Material.COMPARATOR, "§6Cài đặt cá nhân",
                List.of("§7Bấm từng ô để bật/tắt — tự lưu vào hồ sơ",
                        "§7Áp dụng ngay trong phiên chơi")));
        for (int i = 0; i < KEYS.length; i++) {
            final String key = KEYS[i];
            boolean on = valueOf(d, key);
            String valueText = key.equals("vfx") ? d.vfx
                    : key.startsWith("skillSlot") ? "Ô phím " + (skillSlotOf(d, key) + 1)
                    : (on ? "§aBẬT" : "§cTẮT");
            List<String> lore = List.of(
                    "§8 · §f" + vn.aphongvn.phong.api.TextStyle.smallCapsVi("Trạng thái") + ": §e" + valueText,
                    key.startsWith("skillSlot")
                            ? "§8 · §fBấm vào rồi §egõ số ô cần gán (1–9)§f trong khung chat"
                            : "§8 · §fBấm để chuyển đổi ngay",
                    key.startsWith("skillSlot") ? "§e▸ Chuột trái để nhập phím từ chat" : "§e▸ Chuột trái để đổi"
            );
            ItemStack icon = icon(on && !key.startsWith("skillSlot") ? Material.LIME_DYE : ICONS[i],
                    "§6" + vn.aphongvn.phong.api.TextStyle.smallCapsVi(LABELS[i]),
                    lore);
            base.buttonNoDebounce(menu, SLOTS[i], icon, player -> {
                if (key.startsWith("skillSlot")) {
                    player.closeInventory();
                    vn.aphongvn.phong.core.PhongCore.get().beginSkillInput(player, settings.get(player.getUniqueId()).skillHotbar);
                    return;
                }
                settings.toggle(player.getUniqueId(), key);
                if (key.equals("scoreboard")) applyScoreboardVisibility(player);
                if (key.equals("showCompass") || key.startsWith("skillSlot")) {
                    try {
                        var rpg = Bukkit.getPluginManager().getPlugin("PhongRpg");
                        if (rpg != null) {
                            Object hi = rpg.getClass().getMethod("heroItems").invoke(rpg);
                            if (hi != null) {
                                hi.getClass().getMethod("syncCompassPreference", Player.class, boolean.class)
                                        .invoke(hi, player, settings.get(player.getUniqueId()).showCompass);
                            }
                            if (key.startsWith("skillSlot")) {
                                Object svc = rpg.getClass().getMethod("rpg").invoke(rpg);
                                Object pr = svc.getClass().getMethod("get", Player.class).invoke(svc, player);
                                String hero = String.valueOf(pr.getClass().getField("hero").get(pr));
                                if (hero != null && !hero.isEmpty() && hi != null) {
                                    hi.getClass().getMethod("give", Player.class, String.class).invoke(hi, player, hero);
                                }
                            }
                        }
                    } catch (Throwable ignored) { }
                }
                if (key.equals("hideArmor")) {
                    player.sendMessage(TextStyle.legacy("§8[§bTNTD§8] §fĐã chuyển ẩn hiển thị giáp: "
                            + (settings.get(player.getUniqueId()).hideArmor ? "§aBẬT" : "§cTẮT")));
                }
                open(player);
            });
        }
        base.buttonNoDebounce(menu, BACK_SLOT, icon(Material.COMPASS, "§6Về Đại Sảnh",
                List.of("§7Mở /tntd — Đại Sảnh Menu 54 ô")), player -> {
            player.closeInventory();
            player.performCommand("tntd");
        });
        base.setCloseAt(menu, CLOSE_SLOT);
        menus.open(p, menu);
    }

    /** Áp dụng ngay lên sidebar: tắt → gỡ bảng của người chơi (rỗng); bật → refresh lại. */
    public void applyScoreboardVisibility(Player p) {
        try {
            boolean on = settings.get(p.getUniqueId()).scoreboard;
            if (!on) {
                p.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
            } else {
                var core = vn.aphongvn.phong.core.PhongCore.get();
                if (core != null && core.sidebar() != null) core.sidebar().refresh(p);
            }
        } catch (Throwable t) {
            vn.aphongvn.phong.api.Diag.debug("SettingsGui.scoreboard", t);
        }
    }

    private static boolean valueOf(PlayerSettings.Data d, String key) {
        switch (key) {
            case "scoreboard": return d.scoreboard;
            case "damageCard": return d.damageCard;
            case "vfx": return !"LOW".equals(d.vfx);
            case "music": return d.music;
            case "aiOffline": return d.aiOffline;
            case "allowTrade": return d.allowTrade;
            case "publicProfile": return d.publicProfile;
            case "comboHotbar": return d.comboHotbar;
            case "reminder": return d.reminder;
            case "showCompass": return d.showCompass;
            case "hideArmor": return d.hideArmor;
            case "skillSlot1": case "skillSlot2": case "skillSlot3": case "skillSlot4": return true;
            default: return false;
        }
    }

    private static int skillSlotOf(PlayerSettings.Data d, String key) {
        int idx = 0;
        if (key.endsWith("2")) idx = 1;
        else if (key.endsWith("3")) idx = 2;
        else if (key.endsWith("4")) idx = 3;
        if (d.skillHotbar == null || d.skillHotbar.length != 4) return idx;
        return Math.max(0, Math.min(8, d.skillHotbar[idx]));
    }

    private static ItemStack icon(Material mat, String name, List<String> loreLines) {
        ItemStack it = new ItemStack(mat);
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            meta.displayName(TextStyle.legacy(name));
            List<Component> lore = new ArrayList<>();
            for (String s : loreLines) lore.add(TextStyle.legacy(s));
            vn.aphongvn.phong.api.TextStyle.setWrappedLore(meta, lore);
            it.setItemMeta(meta);
        }
        return it;
    }
}
