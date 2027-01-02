package vn.tntd.npc;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import vn.aphongvn.phong.api.AdminRegistry;
import vn.aphongvn.phong.api.PlatformAdapter;
import vn.aphongvn.phong.core.PhongCore;

import java.util.ArrayList;
import java.util.List;

/**
 * PhongNpc 1.0.0 — NPC có hội thoại tiếng Việt, hoạt ảnh TextDisplay/ItemDisplay, bảo vệ NPC.
 * Phụ thuộc PhongCore; tùy chọn kết nối PhongRpg/PhongEconomy/PhongCraft/PhongSkills qua lệnh người chơi.
 */
public final class PhongNpcPlugin extends JavaPlugin {

    private static final String PREFIX = "§8[§bTNTD§8] §f";

    private PhongCore core;
    private PlatformAdapter adapter;
    private NpcService npcs;

    public PhongCore core() { return core; }
    public PlatformAdapter adapter() { return adapter; }
    public NpcService npcs() { return npcs; }

    public void msg(CommandSender sender, String text) {
        if (sender == null) return;
        if (core != null && core.messages() != null) core.messages().sendRaw(sender, PREFIX + text);
        else if (sender instanceof Player p) adapter.sendMessage(p, net.kyori.adventure.text.Component.text(PREFIX + text));
    }

    @Override
    public void onEnable() {
        core = PhongCore.get();
        if (core == null) {
            getLogger().severe("Thiếu PhongCore — PhongNpc không thể khởi động!");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        saveDefaultConfig();
        if (!new java.io.File(getDataFolder(), "gui.yml").isFile()) {
            try { saveResource("gui.yml", false); } catch (Throwable ignored) { }
        }
        adapter = core.adapter();
        npcs = new NpcService(this);
        getServer().getPluginManager().registerEvents(npcs, this);
        npcs.start();
        var cmd = getCommand("npc");
        if (cmd != null) cmd.setExecutor(this);
        registerAdmin();
        getLogger().info("PhongNpc 1.0.0 bật — " + npcs.defs().size() + " NPC, đang sống " + npcs.countAlive()
                + ", TextDisplay/ItemDisplay=" + adapter.hasItemDisplay());
        getLogger().info("PhongNpc: " + npcs.statusLine());
    }

    @Override
    public void onDisable() {
        if (npcs != null) npcs.stop();
        getLogger().info("PhongNpc 1.0.0 tắt.");
    }

    private void registerAdmin() {
        AdminRegistry admin = core.admin();
        if (admin == null) return;
        admin.registerPage(new AdminRegistry.AdminPage() {
            @Override public String id() { return "npc"; }
            @Override public int order() { return 18; }
            @Override public String title() { return "PhongNpc"; }
            @Override public List<String> lines() {
                List<String> out = new ArrayList<>();
                out.add(npcs.statusLine());
                out.add("Lệnh: /phongadmin npc list|respawn|reload, /npc list");
                return out;
            }
        });
        admin.registerSubcommand("npc", args -> handleAdminNpc(args));
    }

    private String handleAdminNpc(String[] args) {
        if (args.length < 2) return "Dùng: /phongadmin npc list|respawn|reload";
        switch (args[1].toLowerCase()) {
            case "list":
                return String.join(" | ", npcs.listLines());
            case "respawn":
                npcs.cleanupOrphans();
                npcs.ensureAll();
                return "Đã dựng lại NPC: " + npcs.countAlive() + "/" + npcs.defs().size() + " đang sống.";
            case "reload":
                reloadConfig();
                npcs.cleanupOrphans();
                npcs.loadDefs();
                npcs.ensureAll();
                return "Đã nạp lại cấu hình NPC: " + npcs.countAlive() + " NPC đang sống.";
            default:
                return "Dùng: /phongadmin npc list|respawn|reload";
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!cmd.getName().equalsIgnoreCase("npc")) return false;
        if (!sender.hasPermission("phong.npc.use")) {
            msg(sender, "§cBạn không có quyền dùng lệnh này.");
            return true;
        }
        if (args.length == 0 || args[0].equalsIgnoreCase("list")) {
            if (sender instanceof Player p) {
                new NpcGui(this, npcs).openList(p, 0);
                return true;
            }
            msg(sender, "§6✦ DANH SÁCH NPC THIẾU NIÊN TÂY DU ✦");
            for (String line : npcs.listLines()) msg(sender, line);
            msg(sender, "§7Dùng: §e/npc talk <id> §7để trò chuyện nhanh.");
            return true;
        }
        if (args[0].equalsIgnoreCase("tp") && args.length >= 2) {
            if (!sender.hasPermission("phong.npc.admin")) { msg(sender, "§cBạn không có quyền."); return true; }
            if (!(sender instanceof Player p)) { msg(sender, "§cChỉ người chơi."); return true; }
            if (!npcs.adminTeleportToPlayer(args[1], p)) { msg(sender, "§cKhông có NPC id " + args[1]); return true; }
            npcs.classicReloadAndRespawn();
            msg(sender, "§aĐã di chuyển NPC §e" + args[1] + " §ađến vị trí của bạn.");
            return true;
        }
        if (args[0].equalsIgnoreCase("rename") && args.length >= 3) {
            if (!sender.hasPermission("phong.npc.admin")) { msg(sender, "§cBạn không có quyền."); return true; }
            String nm = String.join(" ", java.util.Arrays.copyOfRange(args, 2, args.length));
            if (!npcs.adminRename(args[1], nm)) { msg(sender, "§cKhông có NPC id " + args[1]); return true; }
            npcs.classicReloadAndRespawn();
            msg(sender, "§aĐã đổi tên NPC §e" + args[1] + " §athành §f" + nm);
            return true;
        }
        if (args[0].equalsIgnoreCase("skin") && args.length >= 3) {
            if (!sender.hasPermission("phong.npc.admin")) { msg(sender, "§cBạn không có quyền."); return true; }
            if (!npcs.adminSetSkin(args[1], args[2])) { msg(sender, "§cKhông có NPC id " + args[1]); return true; }
            msg(sender, "§aĐã đặt skin §f" + args[2] + " §acho NPC §e" + args[1] + " §a(lưu npc_skins.json).");
            return true;
        }
        if (args[0].equalsIgnoreCase("talk") && args.length >= 2) {
            if (!(sender instanceof Player p)) {
                msg(sender, "§cChỉ người chơi dùng được /npc talk.");
                return true;
            }
            NpcService.NpcDef d = npcs.defs().get(args[1]);
            if (d == null) {
                msg(sender, "§cKhông có NPC id: " + args[1] + ". Dùng /npc list để xem.");
                return true;
            }
            npcs.openDialogue(p, d);
            return true;
        }
        msg(sender, "§7Dùng: §e/npc list §7| §e/npc talk <id>");
        return true;
    }
}
