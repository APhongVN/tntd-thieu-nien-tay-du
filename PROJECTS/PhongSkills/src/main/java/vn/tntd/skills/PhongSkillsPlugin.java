package vn.tntd.skills;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import vn.aphongvn.phong.api.AdminRegistry;
import vn.aphongvn.phong.api.ItemModelUtil;
import vn.aphongvn.phong.api.PlatformAdapter;
import vn.aphongvn.phong.api.SidebarService;
import vn.aphongvn.phong.api.TextStyle;
import vn.aphongvn.phong.core.PhongCore;
import vn.tntd.rpg.HeroCatalog;
import vn.tntd.rpg.PhongRpgPlugin;
import vn.tntd.rpg.RpgProfile;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * PhongSkills 1.0.0 — kỹ năng chiến đấu (phụ thuộc PhongCore 2.0, PhongRpg 2.0, MythicMobs).
 */
public final class PhongSkillsPlugin extends JavaPlugin implements Listener, TabExecutor {

    private static final String PREFIX = "§8[§bTNTD§8] §f";

    private PhongCore core;
    private PlatformAdapter adapter;
    private PhongRpgPlugin rpgPlugin;

    private SkillService skills;
    private PassiveService passives;
    private VfxService vfx;
    private WeaponModeService weaponMode;
    private ComboCastListener comboCast;
    private ComboHudTask hud;
    private ManaService mana;
    private SkillGui gui;

    /** Mục tiêu vừa bị đánh (cho phần TARGET HP trên sidebar: 5 giây). */
    private final Map<UUID, TargetInfo> lastTarget = new ConcurrentHashMap<>();

    public static final class TargetInfo {
        public final String name;
        public final double hp;
        public final double maxHp;
        public final long time;
        public TargetInfo(String name, double hp, double maxHp, long time) {
            this.name = name; this.hp = hp; this.maxHp = maxHp; this.time = time;
        }
    }

    public PhongCore core() { return core; }
    public PlatformAdapter adapter() { return adapter; }
    public PhongRpgPlugin rpgPlugin() { return rpgPlugin; }
    public vn.tntd.rpg.RpgService rpg() { return rpgPlugin.rpg(); }
    public SkillService skills() { return skills; }
    public PassiveService passives() { return passives; }
    public VfxService vfx() { return vfx; }
    public WeaponModeService weaponMode() { return weaponMode; }
    public ComboCastListener comboCast() { return comboCast; }
    public ComboHudTask hud() { return hud; }
    public ManaService mana() { return mana; }

    /** Điểm vào cho PhongRpg (Linh Bài) chuyển tiếp thi triển chiêu. */
    public String castSkill(Player p, int slotOneBased) {
        if (p == null) return "";
        return skills.cast(p, slotOneBased);
    }

    /** Điểm vào cho PhongRpg khi đổi tướng: cập nhật thuộc tính nội tại. */
    public void applyHeroPassive(Player p, String hero) {
        if (p == null || passives == null) return;
        passives.applyHeroAttributes(p, hero == null ? "" : hero);
    }

    /** Nội tại Đường Tam Tạng: +10% XP cho đồng minh gần (gọi từ PhongRpg qua reflection). */
    public double allyXpBonusFor(Player receiver) {
        if (receiver == null || passives == null) return 0.0;
        try { return passives.allyXpBonusFor(receiver); } catch (Throwable t) { return 0.0; }
    }

    public void msg(CommandSender sender, String text) {
        if (sender == null) return;
        if (core != null && core.messages() != null) {
            core.messages().sendRaw(sender, PREFIX + text);
        } else if (sender instanceof Player p) {
            adapter.sendMessage(p, Component.text(PREFIX + text));
        }
    }

    @Override
    public void onEnable() {
        core = PhongCore.get();
        rpgPlugin = (PhongRpgPlugin) Bukkit.getPluginManager().getPlugin("PhongRpg");
        if (core == null || rpgPlugin == null) {
            getLogger().severe("Thiếu PhongCore hoặc PhongRpg — PhongSkills không thể khởi động!");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        saveDefaultConfig();
        adapter = core.adapter();

        vfx = new VfxService(this, adapter);
        vfx.cleanupLeftovers();
        vfx.start();
        passives = new PassiveService(this, adapter);
        mana = new ManaService(this);
        skills = new SkillService(this, adapter);
        weaponMode = new WeaponModeService(this, adapter);
        hud = new ComboHudTask(this);
        hud.start();
        gui = new SkillGui(this);

        getServer().getPluginManager().registerEvents(this, this);
        getServer().getPluginManager().registerEvents(passives, this);
        getServer().getPluginManager().registerEvents(weaponMode, this);
        comboCast = new ComboCastListener(this);
        getServer().getPluginManager().registerEvents(comboCast, this);
        // SkillGui dùng MenuService (BaseScreen) — không cần registerEvents riêng

        passives.start();

        var skillsCmd = getCommand("skills");
        if (skillsCmd != null) { skillsCmd.setExecutor(this); skillsCmd.setTabCompleter(this); }
        var castCmd = getCommand("cast");
        if (castCmd != null) { castCmd.setExecutor(this); castCmd.setTabCompleter(this); }

        registerSidebarSection();
        registerAdmin();

        getLogger().info("PhongSkills 1.0.0 bật — " + SkillCatalog.totalSkills() + " chiêu (" + SkillCatalog.HERO_ORDER.length + " tướng), ItemDisplay="
                + adapter.hasItemDisplay());
    }

    @Override
    public void onDisable() {
        if (weaponMode != null) weaponMode.restoreAllOnline();
        if (hud != null) hud.stop();
        if (vfx != null) vfx.shutdown();
        if (comboCast != null) comboCast.clearAll();
        if (passives != null) passives.stop();
        if (mana != null) mana.clearAll();
        lastTarget.clear();
        getLogger().info("PhongSkills 1.0.0 tắt.");
    }

    private void registerSidebarSection() {
        SidebarService sidebar = core.sidebar();
        if (sidebar == null) return;
        sidebar.registerSection(new SidebarService.Section() {
            @Override public String id() { return "skills"; }
            @Override public int order() { return 30; }
            @Override public String title() { return "Mục tiêu"; }
            @Override public List<String> lines(Player p) {
                TargetInfo ti = lastTarget.get(p.getUniqueId());
                if (ti == null) return Collections.emptyList();
                if (System.currentTimeMillis() - ti.time > 5000L) {
                    lastTarget.remove(p.getUniqueId());
                    return Collections.emptyList();
                }
                List<String> out = new ArrayList<>();
                out.add("§9│ §7Mục tiêu: §f" + ti.name + " §c" + String.format(java.util.Locale.ROOT, "%.0f", ti.hp)
                        + "§7/§f" + String.format(java.util.Locale.ROOT, "%.0f", ti.maxHp));
                return out;
            }
        });
    }

    private void registerAdmin() {
        AdminRegistry admin = core.admin();
        if (admin == null) return;
        admin.registerPage(new AdminRegistry.AdminPage() {
            @Override public String id() { return "skills"; }
            @Override public int order() { return 15; }
            @Override public String title() { return "PhongSkills"; }
            @Override public List<String> lines() {
                List<String> out = new ArrayList<>();
                out.add("Tổng chiêu: " + SkillCatalog.totalSkills() + " (" + SkillCatalog.HERO_ORDER.length + " tướng × 4)");
                out.add("MythicMobs: " + (Bukkit.getPluginManager().getPlugin("MythicMobs") != null ? "đã nạp" : "chưa có"));
                out.add("Pháp Tướng ItemDisplay: " + (adapter.hasItemDisplay() ? "hỗ trợ" : "không hỗ trợ"));
                return out;
            }
        });
    }

    // ===================== TÍCH HỢP =====================

    /** Linh Bài kỹ năng (model riêng không dùng công cụ mine, không R/L/Chuột Phải). */
    public ItemStack linhBai(String skillId, int slotOneBased, String hero) {
        ItemStack it = new ItemStack(Material.PAPER);
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            meta.getPersistentDataContainer().set(new org.bukkit.NamespacedKey(this, "linhbai_slot"),
                    PersistentDataType.INTEGER, slotOneBased);
            meta.getPersistentDataContainer().set(new org.bukkit.NamespacedKey(this, "phong_rpg_linhbai"),
                    PersistentDataType.STRING, skillId == null ? "" : skillId);
            it.setItemMeta(meta);
            String[] icons = {"✦", "✧", "❖", "★"};
            String[] sysHex = {"#F43F5E", "#38BDF8", "#A855F7", "#FACC15"};
            String[] sysNames = {"Hỏa", "Băng", "Lôi", "Thánh"};
            int sysIdx = Math.max(0, Math.min(3, slotOneBased - 1));
            String sysTag = vn.aphongvn.phong.api.TextStyle.hexTag(sysHex[sysIdx]);
            String label = SkillCatalog.labelOf(skillId);
            adapter.setItemDisplayName(it, TextStyle.plainStyle(
                    vn.aphongvn.phong.api.TextStyle.legacy(sysTag + icons[sysIdx] + " §f" + label)));
            SkillSpecs.Spec sp = SkillSpecs.byId(skillId);
            List<String> lines = new ArrayList<>();
            lines.add(vn.aphongvn.phong.api.LoreComposer.typeTag("Kỹ Năng", sysHex[sysIdx])
                    + " §8· §fHệ " + sysTag + sysNames[sysIdx]);
            lines.add("  §f" + TextStyle.smallCapsVi("Tướng") + ": §e" + (hero == null ? "—" : hero));
            String dmgText = sp == null ? "Theo hệ số tướng"
                    : sp.dmgMult > 0
                        ? String.format(java.util.Locale.ROOT, "%.0f%% sát thương", sp.dmgMult * 100.0)
                            + (sp.dotSeconds > 0 ? String.format(java.util.Locale.ROOT, " + %.1f%%/s trong %ds", sp.dotPercentPerSec, sp.dotSeconds) : "")
                        : (sp.healPct > 0 ? String.format(java.util.Locale.ROOT, "Hồi %.0f%% máu tối đa", sp.healPct * 100.0) : "Hỗ trợ / Buff");
            String cdText = sp == null ? "—" : sp.cooldownSec + " giây";
            String manaText = sp == null ? "—" : sp.mana + " Mana";
            String desc = sp == null ? "Thi triển kỹ năng của tướng." : sp.description;
            lines.add(vn.aphongvn.phong.api.LoreComposer.divider("§8", 34));
            lines.add("  §f" + TextStyle.smallCapsVi("Sát Thương") + ": §c" + vn.aphongvn.phong.api.LoreComposer.highlightNumbers(dmgText, "§c"));
            lines.add("  §f" + TextStyle.smallCapsVi("Mana") + ": §b" + manaText);
            lines.add("  §f" + TextStyle.smallCapsVi("Hồi Chiêu") + ": §e" + cdText);
            lines.add("  §f" + TextStyle.smallCapsVi("Mô Tả") + ":");
            for (String w : vn.aphongvn.phong.api.LoreComposer.wrapWords("    §f" + desc)) lines.add(w);
            lines.add(vn.aphongvn.phong.api.LoreComposer.divider("§8", 34));
            lines.add("  §f" + TextStyle.smallCapsVi("Phím") + ": §e" + slotOneBased + " §8(đổi tại §e/settings§8)");
            ItemMeta fresh = it.getItemMeta();
            if (fresh != null) {
                vn.aphongvn.phong.api.LoreComposer.apply(fresh, lines);
                it.setItemMeta(fresh);
            }
            ItemModelUtil.apply(it, ItemModelUtil.linhBaiModel(slotOneBased - 1));
            ItemModelUtil.applyCooldownGroup(it, "skill_cd_" + slotOneBased);
        }
        return it;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onLinhBaiInteract(PlayerInteractEvent e) {
        if (e.getAction() != Action.RIGHT_CLICK_AIR && e.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        ItemStack it = e.getItem();
        if (it == null || it.getItemMeta() == null) return;
        Integer slot = it.getItemMeta().getPersistentDataContainer()
                .get(new org.bukkit.NamespacedKey(this, "linhbai_slot"), PersistentDataType.INTEGER);
        if (slot == null) return;
        e.setCancelled(true);
        Player p = e.getPlayer();
        String result = skills.cast(p, slot);
        if (result != null && !result.isEmpty()) msg(p, result);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        RpgProfile pr = rpgPlugin.rpg().get(p);
        if (pr.hero != null && !pr.hero.isEmpty()) {
            passives.applyHeroAttributes(p, pr.hero);
            // Không gọi give() trực tiếp ở đây: HeroItems.onJoin (PhongRpg) đã cấp đủ hotbar 1-5 + 9,
            // gọi thêm ở đây gây cấp/lệnh lặp mỗi lần vào server.
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        UUID id = e.getPlayer().getUniqueId();
        skills.clearPlayer(id);
        lastTarget.remove(id);
        passives.clearHeroAttributes(e.getPlayer());
        vfx.removePhapTuong(id);
        if (comboCast != null) comboCast.clear(id);
        if (mana != null) mana.clear(id);
    }

    public void recordTarget(Player attacker, LivingEntity target) {
        lastTarget.put(attacker.getUniqueId(), new TargetInfo(
                target.getName() == null ? target.getType().name() : target.getName(),
                target.getHealth(), maxHealth(target), System.currentTimeMillis()));
    }

    public double maxHealth(LivingEntity e) {
        return Compat.maxHealth(e);
    }

    public double craftBonus(Player p) {
        try {
            var craft = Bukkit.getPluginManager().getPlugin("PhongCraft");
            if (craft == null) return 0.0;
            Object v = craft.getClass().getMethod("weaponBonusOf", Player.class).invoke(craft, p);
            return v instanceof Number ? ((Number) v).doubleValue() : 0.0;
        } catch (Throwable t) {
            return 0.0;
        }
    }

    public boolean isBoss(LivingEntity e) {
        try {
            if (e.hasMetadata("phong_boss")) return true;
            return e.getScoreboardTags().contains("PhongBoss");
        } catch (Throwable t) {
            return false;
        }
    }

    /** Gọi MythicMobs castSkill (chỉ hiệu ứng) qua reflection. */
    public void tryMythicCast(Player p, String skillId) {
        try {
            Class<?> mb = Class.forName("io.lumine.mythic.bukkit.MythicBukkit");
            Object inst = mb.getMethod("inst").invoke(null);
            Object helper = mb.getMethod("getAPIHelper").invoke(inst);
            helper.getClass().getMethod("castSkill", org.bukkit.entity.Entity.class, String.class)
                    .invoke(helper, p, skillId);
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongSkills/src/main/java/vn/tntd/skills/PhongSkillsPlugin.java", ignored); }
    }

    // ===================== LỆNH =====================

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("phong.skill.use")) {
            msg(sender, "§cBạn không có quyền dùng lệnh này.");
            return true;
        }
        if (!(sender instanceof Player p)) {
            msg(sender, "§cLệnh này chỉ dùng cho người chơi.");
            return true;
        }
        String name = cmd.getName().toLowerCase();
        if (name.equals("skills") || name.equals("kynang")) {
            gui.open(p);
            return true;
        }
        // P47 (M5-03): đã bỏ hoàn toàn /cast & /chieu — chỉ thi triển bằng phím chiêu hoặc bấm trong /skills
        msg(sender, "§cLệnh §f/" + name + " §cđã được gỡ bỏ. Dùng phím chiêu §e"
                + (vn.tntd.rpg.HeroItems.resolveSkillHotbarSlot(p, 0) + 1) + " · "
                + (vn.tntd.rpg.HeroItems.resolveSkillHotbarSlot(p, 1) + 1) + " · "
                + (vn.tntd.rpg.HeroItems.resolveSkillHotbarSlot(p, 2) + 1) + " · "
                + (vn.tntd.rpg.HeroItems.resolveSkillHotbarSlot(p, 3) + 1)
                + " §chiặc mở §e/skills§c.");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        return Collections.emptyList();
    }
}
