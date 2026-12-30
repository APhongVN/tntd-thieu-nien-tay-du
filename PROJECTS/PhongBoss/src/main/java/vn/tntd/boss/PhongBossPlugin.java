package vn.tntd.boss;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import vn.aphongvn.phong.api.AdminRegistry;
import vn.aphongvn.phong.api.PlatformAdapter;
import vn.aphongvn.phong.api.TextStyle;
import vn.aphongvn.phong.core.PhongCore;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * PhongBoss 1.0.0 — boss theo lịch tuần, chia pha, thưởng theo đóng góp (PhongCore, PhongRpg, tùy chọn MythicMobs/Economy/Craft).
 */
public final class PhongBossPlugin extends JavaPlugin {

    private static final String PREFIX = "§a[§bTNTD§a] §f";

    private PhongCore core;
    private PlatformAdapter adapter;
    private BossService boss;
    private BossGui gui;

    public PhongCore core() { return core; }
    public PlatformAdapter adapter() { return adapter; }
    public BossService boss() { return boss; }
    public BossGui gui() { return gui; }

    public void msg(CommandSender sender, String text) {
        if (sender == null) return;
        if (core != null && core.messages() != null) core.messages().sendRaw(sender, PREFIX + text);
        else if (sender instanceof Player p) adapter.sendMessage(p, net.kyori.adventure.text.Component.text(PREFIX + text));
    }

    @Override
    public void onEnable() {
        core = PhongCore.get();
        if (core == null) {
            getLogger().severe("Thiếu PhongCore — PhongBoss không thể khởi động!");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        saveDefaultConfig();
        adapter = core.adapter();
        boss = new BossService(this, core);
        boss.loadDefs();
        getServer().getPluginManager().registerEvents(boss, this);
        boss.start();
        gui = new BossGui(this);

        var b = getCommand("boss");
        if (b != null) b.setExecutor(this);
        var w = getCommand("warp");
        if (w != null) w.setExecutor(this);
        registerAdmin();
        getLogger().info("PhongBoss 1.0.0 bật — " + boss.defs().size() + " boss theo lịch 20:00.");
    }

    @Override
    public void onDisable() {
        if (boss != null) boss.stop();
        getLogger().info("PhongBoss 1.0.0 tắt.");
    }

    private void registerAdmin() {
        AdminRegistry admin = core.admin();
        if (admin == null) return;
        admin.registerPage(new AdminRegistry.AdminPage() {
            @Override public String id() { return "boss"; }
            @Override public int order() { return 30; }
            @Override public String title() { return "PhongBoss"; }
            @Override public List<String> lines() {
                List<String> out = new ArrayList<>();
                out.add("Boss định nghĩa: " + boss.defs().size() + " | Đang sống: " + boss.activeList().size());
                out.add("Lệnh: /phongadmin boss spawn <id> | stop");
                return out;
            }
        });
        admin.registerSubcommand("boss", args -> handleAdminBoss(args));
    }

    private String handleAdminBoss(String[] args) {
        if (args.length < 2) return "Dùng: /phongadmin boss spawn <id> | stop";
        String sub = args[1].toLowerCase();
        if (sub.equals("stop")) {
            for (BossService.ActiveBoss ab : boss.activeList()) boss.stop();
            return "Đã dừng toàn bộ boss.";
        }
        if (sub.equals("spawn")) {
            if (args.length < 3) {
                // Không có id: spawn tất cả boss của ngày hôm nay không? -> liệt kê id
                return "Dùng: /phongadmin boss spawn <id>. Các id: " + String.join(", ", boss.defs().keySet());
            }
            return boss.spawn(args[2], false);
        }
        return "Dùng: /phongadmin boss spawn <id> | stop";
    }

    /** Trao thưởng boss cho người chơi online (Yêu Đan + tùy chọn Chân Kinh Tàn Phiến). */
    public void giveBossLoot(Player p, int yeuDan, boolean chanKinh) {
        Plugin craft = Bukkit.getPluginManager().getPlugin("PhongCraft");
        if (craft != null) {
            try {
                craft.getClass().getMethod("mailTo", UUID.class, ItemStack.class, int.class, String.class);
            } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongBoss/src/main/java/vn/tntd/boss/PhongBossPlugin.java", ignored); }
        }
        // Yêu Đan: ưu tiên tạo item PDC PhongCraft nếu có, nếu không thì dùng item thường
        ItemStack yeu = makeLootItem(craft, "YeuDan", "§d✦ §fYêu Đan", Material.MAGMA_CREAM, yeuDan);
        var left = p.getInventory().addItem(yeu);
        if (!left.isEmpty()) for (ItemStack rest : left.values()) mailRaw(p.getUniqueId(), rest, "Yêu Đan tràn túi");
        if (chanKinh) {
            ItemStack ck = makeLootItem(craft, "ChanKinhTanPhien", "§5✦ §fChân Kinh Tàn Phiến", Material.PAPER, 1);
            var left2 = p.getInventory().addItem(ck);
            if (!left2.isEmpty()) for (ItemStack rest : left2.values()) mailRaw(p.getUniqueId(), rest, "Chân Kinh Tàn Phiến tràn túi");
        }
    }

    /** Người chơi offline nhận thưởng vật phẩm qua hộp thư PhongEconomy. */
    public void mailLoot(UUID owner, int yeuDan, boolean chanKinh, String note) {
        ItemStack yeu = makeLootItem(Bukkit.getPluginManager().getPlugin("PhongCraft"), "YeuDan",
                "§d✦ §fYêu Đan", Material.MAGMA_CREAM, yeuDan);
        mailRaw(owner, yeu, note);
        if (chanKinh) {
            ItemStack ck = makeLootItem(Bukkit.getPluginManager().getPlugin("PhongCraft"), "ChanKinhTanPhien",
                    "§5✦ §fChân Kinh Tàn Phiến", Material.PAPER, 1);
            mailRaw(owner, ck, note);
        }
    }

    private ItemStack makeLootItem(Plugin craft, String id, String name, Material fallback, int amount) {
        if (craft != null) {
            try {
                Object res = craft.getClass().getMethod("makeMaterialItem", String.class, int.class).invoke(craft, id, amount);
                if (res instanceof ItemStack it) return it;
            } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongBoss/src/main/java/vn/tntd/boss/PhongBossPlugin.java", ignored); }
        }
        ItemStack it = new ItemStack(fallback, Math.max(1, amount));
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            meta.displayName(TextStyle.plainStyle(net.kyori.adventure.text.Component.text(name)));
            meta.lore(List.of(TextStyle.plainStyle(vn.aphongvn.phong.api.TextStyle.legacy("§7Vật phẩm thưởng boss"))));
            it.setItemMeta(meta);
        }
        return it;
    }

    private void mailRaw(UUID owner, ItemStack item, String note) {
        Plugin eco = Bukkit.getPluginManager().getPlugin("PhongEconomy");
        if (eco == null) return;
        try {
            Object store = eco.getClass().getMethod("store").invoke(eco);
            if (store != null) {
                store.getClass().getMethod("addMail", UUID.class, ItemStack.class, int.class, String.class)
                        .invoke(store, owner, item, 0, note);
            }
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongBoss/src/main/java/vn/tntd/boss/PhongBossPlugin.java", ignored); }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (cmd.getName().equalsIgnoreCase("warp")) {
            if (!(sender instanceof Player p)) { msg(sender, "§cChỉ người chơi dùng được /warp."); return true; }
            if (args.length >= 1 && args[0].equalsIgnoreCase("dungeon")) {
                BossService.ActiveBoss target = null;
                for (BossService.ActiveBoss ab : boss.activeList()) {
                    if (ab != null && !ab.dead && ab.spawnLoc != null) { target = ab; break; }
                }
                if (target == null) {
                    msg(p, "§eHiện chưa có boss nào đang sống. Dùng §f/boss §exem lịch xuất hiện (20:00 hằng tuần).");
                    return true;
                }
                try {
                    p.teleport(target.spawnLoc.clone().add(0, 0, 8));
                    BossService.BossDef d = boss.defs().get(target.defId);
                    msg(p, "§aĐã dịch chuyển tới đấu trường §e" + BossGui.bossDisplayName(target.defId, d) + "§a!");
                } catch (Throwable ignored) { msg(p, "§cKhông thể dịch chuyển tới đấu trường."); }
                return true;
            }
            msg(sender, "§fDùng: §e/warp dungeon §7— dịch chuyển tới đấu trường boss đang sống.");
            return true;
        }
        if (!cmd.getName().equalsIgnoreCase("boss")) return false;
        if (!sender.hasPermission("phong.boss.join")) {
            msg(sender, "§cBạn không có quyền dùng lệnh này.");
            return true;
        }
        if (sender instanceof Player p) {
            gui.open(p);
            return true;
        }
        msg(sender, "§6✦ LỊCH BOSS TRONG TUẦN ✦");
        for (String line : boss.scheduleLines()) msg(sender, line);
        if (!boss.activeList().isEmpty()) {
            msg(sender, "§cĐang có " + boss.activeList().size() + " boss sống!");
        }
        return true;
    }
}
