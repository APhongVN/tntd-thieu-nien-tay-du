package vn.aphongvn.phong.core.gui;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import vn.aphongvn.phong.api.EconomyService;
import vn.aphongvn.phong.api.LoreComposer;
import vn.aphongvn.phong.api.MenuService;
import vn.aphongvn.phong.api.ScreenLayout;
import vn.aphongvn.phong.api.TextStyle;
import vn.aphongvn.phong.core.NicknameService;
import vn.aphongvn.phong.core.PhongCore;
import vn.aphongvn.phong.core.RankCatalog;

import java.util.ArrayList;
import java.util.List;

/**
 * NicknameGui (/nickname) — P45:
 *  - Đổi tên tự do: chỉ Admin hoặc cảnh giới Thần Cảnh (9/9).
 *  - 12 Biệt Hiệu Tây Du (item NAME_TAG) hiển thị SAU tên người chơi, thiết kế chuẩn theo ảnh mẫu
 *    [BIỆT HIỆU] · <mẫu>, gồm "─── Thông tin ▼" và "─── Thao tác ▼".
 */
public final class NicknameGui {

    public static final int SIZE = 54;
    public static final int HEADER_SLOT = 4;
    public static final int[] TAG_SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25
    };
    public static final int[] COLOR_SLOTS = {28, 29, 30, 31, 32, 33, 34};
    public static final int INPUT_SLOT = 39;
    public static final int UNEQUIP_TAG_SLOT = 40;
    public static final int CLEAR_SLOT = 41;
    public static final int BACK_SLOT = ScreenLayout.SLOT_LOBBY;
    public static final int CLOSE_SLOT = ScreenLayout.SLOT_CLOSE;

    private final PhongCore plugin;
    private final BaseScreen base;

    public NicknameGui(PhongCore plugin) {
        this.plugin = plugin;
        this.base = new BaseScreen(plugin.menus());
    }

    private boolean isAdmin(Player p) {
        return p != null && (p.hasPermission("phong.admin") || p.isOp());
    }

    public void open(Player p) {
        MenuService.Menu menu = base.create("Biệt Danh & Biệt Hiệu", SIZE);
        NicknameService ns = plugin.nicknameService();
        String display = plugin.nicknameDisplay(p);
        String activeTagId = ns.activeTagId(p.getUniqueId());
        String tagSuffix = ns.activeTagSuffix(p.getUniqueId());
        boolean admin = isAdmin(p);

        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        ItemMeta hm = head.getItemMeta();
        if (hm != null) {
            if (hm instanceof SkullMeta skull) {
                try { skull.setOwningPlayer(p); } catch (Throwable ignored) { }
            }
            hm.displayName(TextStyle.legacy("§6✦ " + p.getName()));
            List<String> lore = List.of(
                    LoreComposer.indent("§fTên hiện tại: " + display + tagSuffix, 1),
                    LoreComposer.indent("§fĐổi tên tự do: " + (admin ? "§aQuản Trị Viên" : "§cChỉ Quản Trị Viên"), 1),
                    LoreComposer.divider("§8", 30),
                    LoreComposer.indent("§fMua 1 trong §e14 §fBiệt Hiệu bên dưới", 1),
                    LoreComposer.indent("§fMua 1 lần là §d§oVĨNH VIỄN§r§f — không mua lại", 1),
                    LoreComposer.indent("§fLệnh §e/nick <tên> §fchỉ dành cho Quản Trị Viên", 1)
            );
            LoreComposer.apply(hm, lore);
            head.setItemMeta(hm);
        }
        menu.getInventory().setItem(HEADER_SLOT, head);

        // P46: 12 Biệt Hiệu NAME_TAG — TẤT CẢ đều phải mua (kể cả Admin cũng mua bình thường hoặc dùng đồ đã sở hữu)
        List<NicknameService.TitleTag> tags = NicknameService.allTags();
        for (int i = 0; i < tags.size() && i < TAG_SLOTS.length; i++) {
            NicknameService.TitleTag t = tags.get(i);
            boolean owned = ns.ownsTag(p.getUniqueId(), t.id);
            boolean equipped = t.id.equalsIgnoreCase(activeTagId);
            String title = "§8[§e" + TextStyle.smallCapsVi("Biệt Hiệu") + "§8] §8· " + t.colored();
            String status = equipped ? "§aĐang trang bị" : (owned ? "§bĐã sở hữu" : "§cChưa sở hữu");
            String action = equipped ? "§fĐang hiển thị sau tên của bạn"
                    : (owned ? "§fNhấn §e[Chuột trái] §fđể trang bị" : "§fNhấn §e[Chuột trái] §fđể mua");
            List<String> lore = List.of(
                    "§8─── §fThông tin §a▼",
                    "§8 · §fGiá mua: §6" + t.price + " Linh Thạch",
                    "§8 · §fTrạng thái: " + status,
                    "§8 · §fXem trước: §f" + p.getName() + " " + t.colored(),
                    "",
                    "§8─── §fThao tác §a▼",
                    "§8 · " + action
            );
            ItemStack tagItem = icon(Material.NAME_TAG, title, lore);
            base.buttonNoDebounce(menu, TAG_SLOTS[i], tagItem, player -> {
                if (equipped) {
                    plugin.msg(player, "§fBiệt hiệu này đang được trang bị rồi.");
                    return;
                }
                if (ns.ownsTag(player.getUniqueId(), t.id)) {
                    ns.equipTag(player.getUniqueId(), t.id);
                    plugin.msg(player, "§a✔ Đã trang bị biệt hiệu: " + t.colored());
                    BaseScreen.playUiSound(player, "ENTITY_PLAYER_LEVELUP", 0.8f, 1.2f);
                    open(player);
                    return;
                }
                if (t.price <= 0) {
                    ns.grantTag(player.getUniqueId(), t.id);
                    plugin.msg(player, "§a✔ Đã mở khóa biệt hiệu: " + t.colored());
                    open(player);
                    return;
                }
                EconomyService eco = plugin.economy();
                if (eco == null || !eco.isVaultAvailable()) {
                    plugin.msg(player, "§cKinh tế chưa sẵn sàng.");
                    return;
                }
                // P47: chặn double-click/mua lại nếu vừa mua trong 1.5s
                if (!BaseScreen.debounce(player)) return;
                EconomyService.Result res = eco.withdraw(player.getUniqueId(), t.price, "mua_biet_hieu_" + t.id);
                if (!res.isSuccess()) {
                    plugin.msg(player, "§cKhông đủ Linh Thạch (cần §e" + t.price + " Linh Thạch§c).");
                    BaseScreen.playUiSound(player, "ENTITY_VILLAGER_NO", 0.8f, 1.0f);
                    return;
                }
                ns.grantTag(player.getUniqueId(), t.id);
                plugin.msg(player, "§a✔ Đã mua và trang bị biệt hiệu: " + t.colored());
                BaseScreen.playUiSound(player, "ENTITY_PLAYER_LEVELUP", 1.0f, 1.2f);
                open(player);
            });
        }

        // P46: Đã bỏ hẳn bảng chọn màu tên — mỗi biệt hiệu đã có màu sắc riêng!
        if (admin) {
            base.buttonNoDebounce(menu, INPUT_SLOT, icon(Material.WRITABLE_BOOK, "§6Đổi Biệt Danh Tự Do",
                    List.of("§8 · §fQuyền: §eChỉ Quản Trị Viên",
                            "§8 · §fLệnh nhanh: §e/nick <tên> §fhoặc §e/nickname set <tên>",
                            "§a▸ Bấm để nhập tên mới")), player -> {
                player.closeInventory();
                plugin.beginNicknameInput(player);
            });
            base.buttonNoDebounce(menu, CLEAR_SLOT, icon(Material.BARRIER, "§cXóa Biệt Danh Tự Do",
                    List.of("§8 · §fTrở về tên tài khoản gốc",
                            "§e▸ Bấm để xóa")), player -> {
                ns.clear(player.getUniqueId());
                plugin.msg(player, "§aĐã xóa biệt danh — dùng lại tên tài khoản.");
                open(player);
            });
        }

        String activeTag = ns.activeTagId(p.getUniqueId());
        boolean wearing = activeTag != null && !activeTag.isEmpty();
        base.buttonNoDebounce(menu, UNEQUIP_TAG_SLOT, icon(wearing ? Material.RED_DYE : Material.LIME_DYE,
                wearing ? "§eTắt Biệt Hiệu Đang Đeo" : "§aBật Lại Biệt Hiệu Đã Chọn",
                List.of("§8 · §fBật/tắt hậu tố sau tên (không mất sở hữu)",
                        "§8 · §fTrạng thái: " + (wearing ? "§aĐANG BẬT" : "§cĐANG TẮT"),
                        wearing ? "§e▸ Bấm để tắt" : "§e▸ Bấm để bật")), player -> {
            String cur = ns.activeTagId(player.getUniqueId());
            if (cur != null && !cur.isEmpty()) {
                ns.equipTag(player.getUniqueId(), "");
                plugin.msg(player, "§aĐã tắt biệt hiệu hiển thị sau tên.");
            } else {
                String last = ns.lastOwnedTag(player.getUniqueId());
                if (last == null || last.isEmpty()) {
                    plugin.msg(player, "§cBạn chưa sở hữu biệt hiệu nào — hãy mua trước.");
                } else {
                    ns.equipTag(player.getUniqueId(), last);
                    plugin.msg(player, "§aĐã bật lại biệt hiệu đang sở hữu.");
                }
            }
            open(player);
        });

        base.buttonNoDebounce(menu, BACK_SLOT, icon(Material.COMPASS, "§6Về Đại Sảnh",
                List.of("§fQuay lại /tntd")), player -> {
            player.closeInventory();
            player.performCommand("tntd");
        });
        base.setCloseAt(menu, CLOSE_SLOT);
        plugin.menus().open(p, menu);
    }

    private static ItemStack icon(Material mat, String name, List<String> loreLines) {
        ItemStack it = new ItemStack(mat);
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            meta.displayName(TextStyle.legacy(name));
            LoreComposer.apply(meta, loreLines);
            it.setItemMeta(meta);
        }
        return it;
    }
}
