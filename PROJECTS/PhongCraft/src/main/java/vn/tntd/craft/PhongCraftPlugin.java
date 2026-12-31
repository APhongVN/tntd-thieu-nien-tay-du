package vn.tntd.craft;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import vn.aphongvn.phong.api.AdminRegistry;
import vn.aphongvn.phong.api.PlatformAdapter;
import vn.aphongvn.phong.core.PhongCore;

import java.util.ArrayList;
import java.util.List;

/**
 * PhongCraft 1.0.0 — chế tạo & cường hóa (phụ thuộc PhongCore, PhongEconomy; tùy chọn PhongSkills).
 */
public final class PhongCraftPlugin extends JavaPlugin implements org.bukkit.command.TabCompleter {

    private static final String PREFIX = "§8[§bTNTD§8] §f";

    private PhongCore core;
    private PlatformAdapter adapter;
    private MaterialService materials;
    private CraftService craft;
    private CraftStationGui stationGui;

    /** Truy cập tiện cho các lớp cùng package (PhongEconomy qua reflection). */
    static final class EcoProxy {
        final Plugin eco;
        final Object store;
        EcoProxy(Plugin eco) {
            this.eco = eco;
            Object st = null;
            try { st = eco.getClass().getMethod("store").invoke(eco); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongCraft/src/main/java/vn/tntd/craft/PhongCraftPlugin.java", ignored); }
            this.store = st;
        }
        void addMail(java.util.UUID owner, org.bukkit.inventory.ItemStack item, int money, String note) {
            if (store == null) return;
            try {
                store.getClass().getMethod("addMail", java.util.UUID.class, org.bukkit.inventory.ItemStack.class, int.class, String.class)
                        .invoke(store, owner, item, money, note);
            } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongCraft/src/main/java/vn/tntd/craft/PhongCraftPlugin.java", ignored); }
        }
    }

    private EcoProxy ecoProxy;
    EcoProxy eco() { return ecoProxy; }

    /** Gửi vật phẩm vào hộp thư của PhongEconomy (nếu có). */
    public void mailTo(java.util.UUID owner, org.bukkit.inventory.ItemStack item, int money, String note) {
        if (ecoProxy != null) ecoProxy.addMail(owner, item, money, note);
    }

    public PhongCore core() { return core; }
    public PlatformAdapter adapter() { return adapter; }
    public MaterialService materials() { return materials; }
    public CraftService craft() { return craft; }
    public CraftStationGui stationGui() { return stationGui; }

    public void msg(CommandSender sender, String text) {
        if (sender == null) return;
        if (core != null && core.messages() != null) core.messages().sendRaw(sender, PREFIX + text);
        else if (sender instanceof Player p) adapter.sendMessage(p, net.kyori.adventure.text.Component.text(PREFIX + text));
    }

    /** Tạo vật phẩm PDC cho module khác (PhongBoss thưởng Yêu Đan / Chân Kinh Tàn Phiến). */
    public org.bukkit.inventory.ItemStack makeMaterialItem(String id, int amount) {
        return CraftItems.makeMaterial(this, id, amount);
    }

    /** Hệ số XP từ Tăng Tu Vi Đan (+20% trong 30 phút), gọi từ PhongRpg qua reflection. */
    public double xpBoostMultiplier(Player p) {
        if (p == null || materials == null) return 1.0;
        try { return materials.xpBoostMultiplier(p); } catch (Throwable t) { return 1.0; }
    }

    @Override
    public void onEnable() {
        core = PhongCore.get();
        if (core == null) {
            getLogger().severe("Thiếu PhongCore — PhongCraft không thể khởi động!");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        saveDefaultConfig();
        adapter = core.adapter();
        Plugin eco = Bukkit.getPluginManager().getPlugin("PhongEconomy");
        if (eco == null) {
            getLogger().warning("Thiếu PhongEconomy — PhongCraft sẽ báo lỗi an toàn khi dùng.");
        }
        ecoProxy = new EcoProxy(eco == null ? null : eco);
        materials = new MaterialService(this, core);
        craft = new CraftService(this, core);
        craft.reloadRecipes();
        stationGui = new CraftStationGui(this);
        CraftMachineGuard machineGuard = new CraftMachineGuard(this);
        getServer().getPluginManager().registerEvents(machineGuard, this);
        CraftMachineGuard.registerCrafterHook(this, machineGuard);
        CraftMachineGuard.registerGrindstoneHook(this, machineGuard);
        getServer().getPluginManager().registerEvents(materials, this);
        getServer().getPluginManager().registerEvents(craft, this);

        for (String c : new String[]{"craft", "enhance"}) {
            var cmd = getCommand(c);
            if (cmd != null) { cmd.setExecutor(this); cmd.setTabCompleter(this); }
        }
        registerAdmin();
        getLogger().info("PhongCraft 1.0.0 bật — " + CraftItems.MATERIALS.length + " nguyên liệu, "
                + craft.recipes().size() + " công thức, cường hóa +0..+12.");
    }

    @Override
    public void onDisable() {
        getLogger().info("PhongCraft 1.0.0 tắt.");
    }

    private void registerAdmin() {
        AdminRegistry admin = core.admin();
        if (admin == null) return;
        admin.registerPage(new AdminRegistry.AdminPage() {
            @Override public String id() { return "craft"; }
            @Override public int order() { return 25; }
            @Override public String title() { return "PhongCraft"; }
            @Override public List<String> lines() {
                List<String> out = new ArrayList<>();
                out.add("Nguyên liệu: " + CraftItems.MATERIALS.length + " | Công thức: " + craft.recipes().size());
                out.add("Cường hóa: +0..+12 (mỗi cấp +2% vũ khí, thất bại từ +7 tụt 1 cấp)");
                return out;
            }
        });
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        String name = cmd.getName().toLowerCase();
        if ((name.equals("craft") || name.equals("chetao")) && args.length >= 4 && args[0].equalsIgnoreCase("give")) {
            if (!sender.hasPermission("phong.craft.admin")) {
                msg(sender, "§cBạn không có quyền dùng lệnh này.");
                return true;
            }
            Player target = Bukkit.getPlayerExact(args[1]);
            if (target == null) { msg(sender, "§cKhông thấy người chơi online: " + args[1]); return true; }
            try {
                int n = Integer.parseInt(args[3]);
                materials.giveMaterial(target, args[2], n);
                msg(sender, "§aĐã trao " + n + " " + args[2] + " cho " + target.getName());
            } catch (Throwable t) {
                msg(sender, "§cSai cú pháp: /craft give <player> <id> <n>");
            }
            return true;
        }
        if (!sender.hasPermission("phong.craft.use")) {
            msg(sender, "§cBạn không có quyền dùng lệnh này.");
            return true;
        }
        if (!(sender instanceof Player p)) {
            msg(sender, "§cLệnh này chỉ dùng cho người chơi.");
            return true;
        }
        if (name.equals("craft") || name.equals("chetao")) {
            if (args.length >= 3 && args[0].equalsIgnoreCase("give") && p.hasPermission("phong.craft.admin")) {
                try { materials.giveMaterial(p, args[1], Integer.parseInt(args[2])); msg(p, "§aĐã nhận " + args[2] + " " + args[1]); }
                catch (Throwable t) { msg(p, "§cSai cú pháp: /craft give <id> <n>"); }
                return true;
            }
            craft.openCraft(p);
            return true;
        }
        if (name.equals("enhance") || name.equals("cuonghoa")) {
            craft.openEnhance(p);
            return true;
        }
        return false;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        String n = cmd.getName().toLowerCase();
        if (n.equals("craft") || n.equals("chetao")) {
            if (args.length == 1 && sender.hasPermission("phong.craft.admin")) {
                return "give".startsWith(args[0].toLowerCase()) ? List.of("give") : List.of();
            }
            if (args.length == 2 && "give".equalsIgnoreCase(args[0]) && sender.hasPermission("phong.craft.admin")) {
                List<String> out = new ArrayList<>();
                for (Player pl : Bukkit.getOnlinePlayers()) {
                    if (pl.getName().toLowerCase().startsWith(args[1].toLowerCase())) out.add(pl.getName());
                }
                return out;
            }
            if (args.length == 3 && "give".equalsIgnoreCase(args[0]) && sender.hasPermission("phong.craft.admin")) {
                List<String> out = new ArrayList<>();
                String t = args[2].toLowerCase();
                for (String[] m : CraftItems.MATERIALS) if (m[0].toLowerCase().startsWith(t)) out.add(m[0]);
                for (String[] m : CraftItems.ISLAND_MATERIALS) if (m[0].toLowerCase().startsWith(t)) out.add(m[0]);
                for (CraftCatalog.ItemDef d : CraftCatalog.all()) if (d.id.toLowerCase().startsWith(t)) out.add(d.id);
                return out;
            }
        }
        return List.of();
    }
}
