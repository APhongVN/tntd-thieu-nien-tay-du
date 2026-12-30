package vn.tntd.bot;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import vn.aphongvn.phong.api.MenuService;
import vn.aphongvn.phong.api.TextStyle;
import vn.aphongvn.phong.core.PhongCore;
import vn.aphongvn.phong.core.gui.BaseScreen;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Giao diện duyệt hành động CONFIRM cho owner (nút bấm trong Minecraft) — dùng MenuService/BaseScreen (Chặng 7.3). */
public final class ConfirmGui {

    private final PhongBotPlugin plugin;
    private final PhongCore core;
    private final BaseScreen base;

    public ConfirmGui(PhongBotPlugin plugin, PhongCore core) {
        this.plugin = plugin;
        this.core = core;
        this.base = new BaseScreen(core.menus());
    }

    public void open(Player owner, ActionRegistry registry) {
        MenuService.Menu menu = base.create("Duyệt hành động Quản trị", 54);
        int slot = 0;
        List<Map.Entry<String, ActionRegistry.PendingConfirm>> entries = new ArrayList<>(registry.pendingConfirms().entrySet());
        for (Map.Entry<String, ActionRegistry.PendingConfirm> en : entries) {
            if (slot >= 36) break;
            ActionRegistry.PendingConfirm pc = en.getValue();
            final String token = en.getKey();
            final ActionRegistry.PendingConfirm target = pc;
            ItemStack icon = icon(Material.PAPER, "§6▸ " + pc.actionId,
                    List.of("§7Yêu cầu: §f" + pc.requesterId,
                            "§7Tham số: §f" + pc.args,
                            "§7Mã: §f" + token,
                            "§aBấm chuột trái để DUYỆT", "§cBấm chuột phải để TỪ CHỐI"));
            base.buttonRight(menu, slot++, icon, p -> {
                // IDEA-0135: kiểm tra quyền TRƯỚC khi consume token (không tiêu token khi không có quyền)
                if (!PhongBotPlugin.canApproveConfirm(p)) {
                    plugin.msg(p, "§cBạn không có quyền duyệt hành động này.");
                    return;
                }
                ActionRegistry.PendingConfirm pc2 = plugin.registry().consumeConfirm(token);
                if (pc2 == null) return;
                p.closeInventory();
                plugin.msg(p, plugin.executeConfirmed(p, pc2));
            }, p -> {
                if (!PhongBotPlugin.canApproveConfirm(p)) {
                    plugin.msg(p, "§cBạn không có quyền duyệt hành động này.");
                    return;
                }
                ActionRegistry.PendingConfirm pc2 = plugin.registry().consumeConfirm(token);
                if (pc2 == null) return;
                p.closeInventory();
                plugin.msg(p, "§cĐã từ chối " + pc2.actionId + " (mã " + token + ").");
            });
        }
        base.setCloseAt(menu, 53);
        core.menus().open(owner, menu);
    }

    private static ItemStack pane() { return icon(Material.GRAY_STAINED_GLASS_PANE, " ", List.of()); }

    private static ItemStack icon(Material m, String name, List<String> lines) {
        ItemStack it = new ItemStack(m);
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            meta.displayName(TextStyle.plainStyle(net.kyori.adventure.text.Component.text(name)));
            List<net.kyori.adventure.text.Component> lore = new ArrayList<>();
            for (String s : lines) lore.add(TextStyle.plainStyle(net.kyori.adventure.text.Component.text(s)));
            vn.aphongvn.phong.api.TextStyle.setWrappedLore(meta, lore);
            it.setItemMeta(meta);
        }
        return it;
    }
}
