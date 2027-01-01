package vn.tntd.rpg;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import vn.aphongvn.phong.api.ItemModelUtil;
import vn.aphongvn.phong.api.LoreComposer;
import vn.aphongvn.phong.api.PlatformAdapter;
import vn.aphongvn.phong.api.TextStyle;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Lệnh Bài Tướng + 4 Lệnh Bài Kỹ Năng cố định (ĐẠI TU 100 ĐIỂM §5.4):
 *  - Sau khi mua & chọn tướng: 4 kỹ năng tự động gán cố định ô hotbar 1..4 (Skill 4 tại ô số 4),
 *    vũ khí tướng tại ô hotbar 5. Không cần tìm/mua/gán thủ công.
 *  - Định danh server-authoritative: PDC lưu chủ sở hữu (UUID), tướng, slot, skillId + khóa.
 *  - Khóa cứng: không ném/rơi/cất vào rương/di chuyển ô/chế tạo/rèn/chợ/trade, không mất khi chết/relog.
 *  - Chống giả mạo vật phẩm cùng tên; tự động khôi phục nếu thiếu do lỗi.
 */
public final class HeroItems implements Listener {

    /** P46: Vật phẩm kỹ năng dùng model riêng (skill_slot_1..4), không dùng công cụ mine. */
    private static final Material[] MAT = {
            Material.PAPER, Material.PAPER,
            Material.PAPER, Material.PAPER
    };
    private static final String[] ICON = {"✦", "✧", "❖", "★"};
    /** L3.6: 4 hệ màu kỹ năng theo hệ (slot 1 Hỏa đỏ, 2 Băng lam, 3 Lôi tím, 4 Thánh vàng). */
    private static final String[] SYSTEM_HEX = {"#F43F5E", "#38BDF8", "#A855F7", "#FACC15"};
    private static final String[] SYSTEM_NAME = {"Hỏa", "Băng", "Lôi", "Thánh"};
    private static final String[] SYSTEM_MODEL = {"skill_slot_1", "skill_slot_2", "skill_slot_3", "skill_slot_4"};

    private final PhongRpgPlugin plugin;
    private final Map<UUID, String> lastGiveSig = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastGiveAt = new ConcurrentHashMap<>();
    private final NamespacedKey keySlot;
    private final NamespacedKey keySkill;
    private final NamespacedKey keyHero;
    private final NamespacedKey keyOwner;
    private final NamespacedKey keyToken;
    private final NamespacedKey keyLocked;
    private final NamespacedKey keyCompass;
    private final NamespacedKey keyRaceToken;

    public HeroItems(PhongRpgPlugin plugin) {
        this.plugin = plugin;
        this.keySlot = new NamespacedKey(plugin, "linhbai_slot");
        this.keySkill = new NamespacedKey(plugin, "linhbai_skill");
        this.keyHero = new NamespacedKey(plugin, "linhbai_hero");
        this.keyOwner = new NamespacedKey(plugin, "linhbai_owner");
        this.keyToken = new NamespacedKey(plugin, "hero_token");
        this.keyLocked = new NamespacedKey(plugin, "hero_locked");
        this.keyCompass = new NamespacedKey(plugin, "la_ban");
        this.keyRaceToken = new NamespacedKey(plugin, "race_token");
    }

    /** P47 (M4-03): Tộc Lệnh vật phẩm — mua tại /toc, chuột phải dùng trên tay để kích hoạt, bán/trade được. */
    public ItemStack makeRaceToken(Player owner, RaceCatalog.RaceType race) {
        ItemStack it = new ItemStack(race.icon == RaceCatalog.MaterialKind.LOTUS ? Material.LILY_PAD
                : race.icon == RaceCatalog.MaterialKind.DRAGON ? Material.PRISMARINE_SHARD
                : race.icon == RaceCatalog.MaterialKind.BONE ? Material.BONE
                : race.icon == RaceCatalog.MaterialKind.FEATHER ? Material.FEATHER
                : race.icon == RaceCatalog.MaterialKind.NETHER_STAR ? Material.NETHER_STAR
                : race.icon == RaceCatalog.MaterialKind.SKULL ? Material.SKELETON_SKULL : Material.STICK);
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            String rHex = race.hex;
            meta.displayName(TextStyle.legacyAllowBold("§k|§r " + TextStyle.gradientHex("✦ Tộc Lệnh · " + race.display + " ✦", rHex, "#FFFFFF", true)));
            List<String> lore = new ArrayList<>();
            lore.add(LoreComposer.typeTag("TỘC LỆNH", rHex) + " §8· §fPhong Ấn Chủng Tộc");
            lore.add(LoreComposer.ornateSection(race.display, "§8", rHex, 32));
            for (String w : LoreComposer.wrapWords("§7" + race.desc, 15, 44)) lore.add(w);
            lore.add("");
            for (String pro : race.pros) lore.add("§a↑ §f" + pro);
            for (String con : race.cons) lore.add("§c↓ §f" + con);
            lore.add("");
            lore.add(LoreComposer.section("Chỉ Số Tộc", "§8", "§6", 32));
            lore.add("  §cSức Mạnh: §f" + race.smDmg + " · " + race.smAtkSpd + " · " + race.smHp);
            lore.add("  §aKhéo Léo: §f" + race.klKb + " · " + race.klSpd + " · " + race.klFric);
            lore.add("  §9Trí Tuệ: §f" + race.ttMana + " · " + race.ttHpRegen + " · " + race.ttManaRegen);
            lore.add("");
            lore.add("§fHiệu ứng: §a" + race.bonus);
            lore.add("§fGiá trị: §e" + String.format(java.util.Locale.ROOT, "%,d", race.price) + " Linh Thạch");
            lore.add(LoreComposer.divider("§8", 32));
            lore.add("§e▸ Chuột phải trên tay để kích hoạt tộc này");
            lore.add("§7Có thể bán tại §e/ah §7hoặc giao dịch với người chơi khác");
            LoreComposer.apply(meta, lore);
            meta.getPersistentDataContainer().set(keyRaceToken, PersistentDataType.STRING, race.key);
            meta.getPersistentDataContainer().set(keyOwner, PersistentDataType.STRING, owner == null ? "" : owner.getUniqueId().toString());
            it.setItemMeta(meta);
        }
        ItemModelUtil.apply(it, "race_" + race.key.toLowerCase(java.util.Locale.ROOT));
        return it;
    }

    public String raceKeyOfToken(ItemStack it) {
        try {
            if (it == null || it.getItemMeta() == null) return "";
            String k = it.getItemMeta().getPersistentDataContainer().get(keyRaceToken, PersistentDataType.STRING);
            return k == null ? "" : k;
        } catch (Throwable ignored) { return ""; }
    }

    public boolean isRaceToken(ItemStack it) { return !raceKeyOfToken(it).isEmpty(); }

    public ItemStack giveRaceToken(Player p, RaceCatalog.RaceType race) {
        if (p == null || race == null) return null;
        ItemStack token = makeRaceToken(p, race);
        var left = p.getInventory().addItem(token);
        if (!left.isEmpty()) return left.values().iterator().next();
        return null;
    }

    /** La Bàn Tây Du — vật phẩm khóa ô hotbar 9, chuột phải mở Đại Sảnh /tntd. */
    public ItemStack makeCompass(Player owner) {
        ItemStack it = new ItemStack(Material.COMPASS);
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            meta.displayName(TextStyle.legacy("§6✦ La Bàn Tây Du"));
            List<String> lore = new ArrayList<>();
            lore.add(vn.aphongvn.phong.api.LoreComposer.typeTag("ĐẠO CỤ", "#FACC15") + " §8· §fTrong túi đồ");
            lore.add("§fVật phẩm chỉ đường đưa bạn tới mọi tính năng Tây Du.");
            lore.add(vn.aphongvn.phong.api.LoreComposer.divider("§8", 28));
            lore.add(vn.aphongvn.phong.api.LoreComposer.hint("Chuột Phải", "Mở Đại Sảnh Menu (/tntd)"));
            lore.add("§a✔ Giữ cố định trong túi đồ · bật/tắt tại /settings");
            vn.aphongvn.phong.api.LoreComposer.apply(meta, lore);
            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            pdc.set(keyCompass, PersistentDataType.STRING, "1");
            pdc.set(keyOwner, PersistentDataType.STRING, owner == null ? "" : owner.getUniqueId().toString());
            pdc.set(keyLocked, PersistentDataType.BYTE, (byte) 1);
            it.setItemMeta(meta);
        }
        ItemModelUtil.apply(it, "la_ban_tay_du");
        return it;
    }

    /** P45: Kiểm tra người chơi có La Bàn ở bất kỳ ô nào trong túi (không khóa vào slot 9 nữa). */
    public boolean hasCompassAnywhere(Player p) {
        if (p == null) return false;
        var inv = p.getInventory();
        for (int s = 0; s < inv.getSize(); s++) {
            if (isCompass(inv.getItem(s))) return true;
        }
        return false;
    }

    public void syncCompassPreference(Player p, boolean showCompass) {
        if (p == null) return;
        var inv = p.getInventory();
        if (!showCompass) {
            for (int s = 0; s < inv.getSize(); s++) {
                if (isCompass(inv.getItem(s))) inv.setItem(s, null);
            }
            return;
        }
        ensureCompass(p);
    }

    /** P45: Bảo đảm người chơi có La Bàn Tây Du trong kho đồ (nếu bật trong /settings). */
    public void ensureCompass(Player p) {
        if (p == null || hasCompassAnywhere(p)) return;
        var inv = p.getInventory();
        int free = findFreeSlot(inv, HeroItemsLogic.COMPASS_SLOT, 36, -1);
        if (free < 0) free = findFreeSlot(inv, 5, 36, -1);
        if (free >= 0) inv.setItem(free, makeCompass(p));
    }

    /** P46: Vũ khí mặc định hình CÂY CỜ cho tân thủ — độc lập hoàn toàn với tướng, không khóa. */
    public ItemStack makeStarterFlagWeapon(Player owner) {
        // P48: vũ khí là BANNER (người chơi yêu cầu), tên là tên vũ khí (không gọi "Cờ"),
        // ẩn hiệu ứng banner khi cầm tay bằng HIDE_ADDITIONAL_TOOLTIP + unbreakable.
        Material bannerMat = Material.matchMaterial("BANNER");
        if (bannerMat == null) bannerMat = Material.matchMaterial("WHITE_BANNER");
        ItemStack it = new ItemStack(bannerMat == null ? Material.GOLDEN_SWORD : bannerMat);
        try {
            org.bukkit.block.banner.PatternType baseType;
            try { baseType = org.bukkit.block.banner.PatternType.valueOf("BASE"); }
            catch (Throwable t) { baseType = org.bukkit.block.banner.PatternType.STRIPE_BOTTOM; }
            org.bukkit.block.banner.Pattern p0 = new org.bukkit.block.banner.Pattern(
                    org.bukkit.DyeColor.RED, baseType);
            org.bukkit.block.banner.Pattern p1 = new org.bukkit.block.banner.Pattern(
                    org.bukkit.DyeColor.YELLOW, org.bukkit.block.banner.PatternType.STRIPE_MIDDLE);
            org.bukkit.block.banner.Pattern p2 = new org.bukkit.block.banner.Pattern(
                    org.bukkit.DyeColor.ORANGE, org.bukkit.block.banner.PatternType.CROSS);
            var bmeta = (org.bukkit.inventory.meta.BannerMeta) it.getItemMeta();
            if (bmeta != null) {
                bmeta.addPattern(p0); bmeta.addPattern(p1); bmeta.addPattern(p2);
                it.setItemMeta(bmeta);
            }
        } catch (Throwable ignored) { }
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            meta.displayName(TextStyle.legacy(TextStyle.gradientHex("✦ " + TextStyle.smallCapsVi("Thương Thiên Thần Đao") + " ✦", "#FDE68A", "#F97316", false)));
            List<String> lore = List.of(
                    LoreComposer.section(TextStyle.smallCapsVi("Mô Tả"), TextStyle.hexTag(TextStyle.P49_DIVIDER), TextStyle.hexTag(TextStyle.P49_SECTION), 30),
                    TextStyle.hexTag(TextStyle.P49_DESC) + "Đao rèn giữa mây trời vạn dặm,",
                    TextStyle.hexTag(TextStyle.P49_DESC) + "Soi bước hành giả nhập Tây Du.",
                    "",
                    LoreComposer.section(TextStyle.smallCapsVi("Chỉ Số"), TextStyle.hexTag(TextStyle.P49_DIVIDER), TextStyle.hexTag(TextStyle.P49_SECTION), 30),
                    TextStyle.hexTag(TextStyle.P49_STAT) + "▸ " + TextStyle.smallCapsVi("Sát Thương") + ": " + TextStyle.hexTag(TextStyle.P49_DESC) + "12",
                    TextStyle.hexTag(TextStyle.P49_STAT) + "▸ " + TextStyle.smallCapsVi("Dọn Quái") + ": " + TextStyle.hexTag(TextStyle.P49_DESC) + "+6",
                    TextStyle.hexTag(TextStyle.P49_STAT) + "▸ " + TextStyle.smallCapsVi("Công Kích PvE") + ": " + TextStyle.hexTag(TextStyle.P49_DESC) + "+12%",
                    TextStyle.hexTag(TextStyle.P49_STAT) + "▸ " + TextStyle.smallCapsVi("Máu Tối Đa") + ": " + TextStyle.hexTag(TextStyle.P49_DESC) + "+20",
                    "",
                    LoreComposer.section(TextStyle.smallCapsVi("Cấm Thuật"), TextStyle.hexTag(TextStyle.P49_DIVIDER), TextStyle.hexTag(TextStyle.P49_SECTION), 30),
                    TextStyle.hexTag(TextStyle.P49_TITLE) + "▸ " + TextStyle.smallCapsVi("Kích Hoạt") + ": " + TextStyle.hexTag(TextStyle.P49_DESC) + "+5% ST/đòn (5 lớp)",
                    TextStyle.hexTag(TextStyle.P49_TITLE) + "▸ " + TextStyle.smallCapsVi("Hộ Thể") + ": " + TextStyle.hexTag(TextStyle.P49_DESC) + "+2 giáp khi cầm tay",
                    "",
                    LoreComposer.section(TextStyle.smallCapsVi("Ô Ngọc"), TextStyle.hexTag(TextStyle.P49_DIVIDER), TextStyle.hexTag(TextStyle.P49_SECTION), 30),
                    TextStyle.hexTag(TextStyle.P49_DIVIDER) + "◈ " + TextStyle.hexTag(TextStyle.P49_DESC) + TextStyle.smallCapsVi("Ô Ngọc Trống"),
                    TextStyle.hexTag(TextStyle.P49_DIVIDER) + "◈ " + TextStyle.hexTag(TextStyle.P49_DESC) + TextStyle.smallCapsVi("Ô Ngọc Trống"),
                    TextStyle.hexTag(TextStyle.P49_DIVIDER) + "◈ " + TextStyle.hexTag(TextStyle.P49_DESC) + TextStyle.smallCapsVi("Ô Ngọc Trống"),
                    TextStyle.hexTag(TextStyle.P49_DIVIDER) + "◈ " + TextStyle.hexTag(TextStyle.P49_DESC) + TextStyle.smallCapsVi("Ô Ngọc Trống"),
                    "",
                    TextStyle.hexTag(TextStyle.P49_STAT) + "▸ " + TextStyle.smallCapsVi("Cường Hóa") + ": " + TextStyle.hexTag(TextStyle.P49_DESC) + "+0/12",
                    TextStyle.TNTD_FOOTER
            );
            LoreComposer.apply(meta, lore);
            meta.getPersistentDataContainer().set(new NamespacedKey(plugin, "flag_weapon"), PersistentDataType.STRING, "starter");
            meta.setUnbreakable(true);
            // Ẩn mọi dòng thuộc tính vanilla + hiệu ứng banner trên vũ khí khi cầm tay
            try {
                // P48: ẩn mọi dòng thuộc tính vanilla + hiệu ứng banner khi cầm tay (reflection an toàn 1.16-1.21)
                Class<?> flagCls = Class.forName("org.bukkit.inventory.ItemFlag");
                java.util.List<Object> flags = new java.util.ArrayList<>();
                for (String fn : new String[]{"HIDE_ATTRIBUTES", "HIDE_UNBREAKABLE", "HIDE_ENCHANTS", "HIDE_ADDITIONAL_TOOLTIP", "HIDE_POTION_EFFECTS"}) {
                    try { flags.add(flagCls.getField(fn).get(null)); } catch (Throwable ignored2) { }
                }
                if (!flags.isEmpty()) {
                    Object arr = java.lang.reflect.Array.newInstance(flagCls, flags.size());
                    for (int fi = 0; fi < flags.size(); fi++) java.lang.reflect.Array.set(arr, fi, flags.get(fi));
                    org.bukkit.inventory.meta.ItemMeta.class.getMethod("addItemFlags", arr.getClass()).invoke(meta, arr);
                }
            } catch (Throwable ignored) { }
            it.setItemMeta(meta);
        }
        ItemModelUtil.apply(it, "flag_weapon_default");
        return it;
    }

    public void giveStarterFlagIfMissing(Player p) {
        if (p == null) return;
        var inv = p.getInventory();
        ItemStack s4 = inv.getItem(HeroItemsLogic.WEAPON_SLOT);
        if (s4 == null || s4.getType().isAir()) {
            inv.setItem(HeroItemsLogic.WEAPON_SLOT, makeStarterFlagWeapon(p));
        }
    }

    public boolean isCompass(ItemStack it) {
        if (it == null || it.getItemMeta() == null) return false;
        try {
            return it.getItemMeta().getPersistentDataContainer().has(keyCompass, PersistentDataType.STRING);
        } catch (Throwable ignored) { return false; }
    }

    /** P46: Vật phẩm mua từ /heroshop là ĐẦU TƯỚNG (PLAYER_HEAD) mang skin của tướng — có thể bán lên /ah hoặc chuột phải kích hoạt. */
    public ItemStack makeHeroToken(Player owner, String hero, long price) {
        String rar = HeroCatalog.rarityOf(hero);
        String rarHex = switch (rar.toUpperCase(java.util.Locale.ROOT)) {
            case "HUYEN" -> "#FACC15"; case "TUYET" -> "#C084FC"; case "HIEM" -> "#38BDF8";
            case "MIEN_PHI" -> "#34D399"; default -> "#94A3B8";
        };
        List<String> lore = new ArrayList<>();
        lore.add(LoreComposer.typeTag("Đầu Tướng", rarHex)
                + " §8· " + HeroCatalog.rarityColor(rar) + HeroCatalog.rarityIcon(rar) + " " + HeroCatalog.rarityLabel(rar));
        lore.add(LoreComposer.ornateSection(hero, "§6", rarHex, 32));
        for (String w : LoreComposer.wrapWords("§7" + HeroCatalog.loreOf(hero), 15, 44)) lore.add(w);
        lore.add("");
        lore.add(LoreComposer.section("Thông Tin", "§8", "§6", 32));
        lore.add("  §fVai trò: §b" + HeroCatalog.roleOf(hero));
        lore.add("  §fTộc gốc: §d" + HeroCatalog.raceOf(hero));
        lore.add("  §fGiá mua: §e" + String.format(java.util.Locale.ROOT, "%,d", price) + " Linh Thạch");
        lore.add(LoreComposer.section("4 Kỹ Năng", "§8", "§6", 32));
        String[] skills = HeroCatalog.skillsOf(hero);
        if (skills != null) {
            for (int i = 0; i < skills.length; i++) {
                String lbl = HeroCatalog.skillLabel(skills[i]);
                String[] info = lookupSkillSpec(skills[i]);
                lore.add("  §e" + (i + 1) + ". §f" + lbl + " §8· §b" + info[1]);
                if (info[2] != null && !info[2].isBlank()) {
                    for (String w : LoreComposer.wrapWords("    §7" + info[2], 15, 42)) lore.add(w);
                }
            }
        }
        lore.add(LoreComposer.divider("§8", 32));
        lore.add("§fCó thể giao dịch hoặc bán tại §e/ah§f.");
        lore.add("§e▸ Chuột phải cầm trên tay để kích hoạt");
        ItemStack it = RpgGui.heroHead(hero, HeroCatalog.styledHeroName(hero), lore, HeroCatalog.isDetailedHero(hero));
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            PersistentDataContainer set = meta.getPersistentDataContainer();
            set.set(keyToken, PersistentDataType.STRING, hero);
            set.set(keyHero, PersistentDataType.STRING, hero);
            set.set(keyOwner, PersistentDataType.STRING, owner == null ? "" : owner.getUniqueId().toString());
            it.setItemMeta(meta);
        }
        return it;
    }

    private static String slugHero(String hero) {
        if (hero == null) return "unknown";
        String n = vn.aphongvn.phong.api.TextStyle.normalizeVi(hero);
        return n.replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", "");
    }

    /** Trao Lệnh Bài Tướng vào ô trống; trả về ItemStack nếu túi đầy (null nếu đã trao xong). */
    public ItemStack giveHeroToken(Player p, String hero, long price) {
        if (p == null || hero == null || hero.isEmpty()) return null;
        ItemStack token = makeHeroToken(p, hero, price);
        var inv = p.getInventory();
        // Tái sử dụng ô đang có Lệnh Bài cùng tướng
        for (int s = 0; s < inv.getSize(); s++) {
            ItemStack cur = inv.getItem(s);
            if (cur != null && hero.equals(tokenHero(cur))) return null;
        }
        for (int s = 5; s < 36; s++) {
            if (inv.getItem(s) == null) { inv.setItem(s, token); return null; }
        }
        for (int s = 0; s < 5; s++) {
            if (inv.getItem(s) == null) { inv.setItem(s, token); return null; }
        }
        var left = inv.addItem(token);
        if (!left.isEmpty()) return left.values().iterator().next();
        return null;
    }

    public ItemStack make(String hero, String skillId, int idx, PlatformAdapter adapter) {
        return makeOwned(null, hero, skillId, idx, adapter);
    }

    public ItemStack makeOwned(Player owner, String hero, String skillId, int slotOneBased, PlatformAdapter adapter) {
        int idx = Math.max(0, Math.min(3, slotOneBased - 1));
        int hotbarDisplay = resolveSkillHotbarSlot(owner, idx) + 1;
        ItemStack it = new ItemStack(MAT[idx]);
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            String label = skillLabel(skillId);
            int sys = Math.max(0, Math.min(3, idx));
            String sysTag = vn.aphongvn.phong.api.TextStyle.hexTag(SYSTEM_HEX[sys]);
            adapter.setItemDisplayName(it, TextStyle.legacyAllowBold(TextStyle.bold(sysTag + ICON[sys] + " " + label)));
            String[] specInfo = lookupSkillSpec(skillId);
            String dmgText = specInfo[0];
            String cdText = specInfo[1];
            String manaText = specInfo.length > 3 ? specInfo[3] : "--";
            String descText = specInfo[2] != null && !specInfo[2].isBlank() ? specInfo[2] : descriptionOf(skillId);
            String heroTitle = hero == null || hero.isEmpty() ? "Tướng Tây Du" : hero;
            List<String> lines = new ArrayList<>();
            lines.add(LoreComposer.ornateSection(label, "§8", sysTag, 32));
            lines.add("§8✦ §f" + heroTitle + " §8· §7Kỹ năng " + (idx + 1));
            for (String w : LoreComposer.wrapWords("§7" + descText, 15, 44)) lines.add(w);
            lines.add("");
            lines.add(LoreComposer.section("Chỉ Số", "§8", "§6", 32));
            lines.add("  §c⚔ Sát Thương: §f" + LoreComposer.highlightNumbers(dmgText, "§c"));
            lines.add("  §b✦ Mana: §f" + manaText);
            lines.add("  §e⌛ Hồi Chiêu: §f" + cdText);
            lines.add("");
            lines.add(LoreComposer.section("Thi Triển", "§8", "§a", 32));
            lines.add("  §ePhím: §f" + hotbarDisplay + " §8(đổi tại §e/settings§8)");
            lines.add("  §8✦ §7Tự động thi triển khi bấm phím chiêu");
            lines.add("");
            lines.add("§8✦ TNTD ✦");
            ItemMeta fresh = it.getItemMeta();
            if (fresh != null) {
                vn.aphongvn.phong.api.LoreComposer.apply(fresh, lines);
                PersistentDataContainer pdc = fresh.getPersistentDataContainer();
                pdc.set(keySlot, PersistentDataType.INTEGER, slotOneBased);
                pdc.set(keySkill, PersistentDataType.STRING, skillId == null ? "" : skillId);
                pdc.set(keyHero, PersistentDataType.STRING, hero == null ? "" : hero);
                pdc.set(keyOwner, PersistentDataType.STRING, owner == null ? "" : owner.getUniqueId().toString());
                pdc.set(keyLocked, PersistentDataType.BYTE, (byte) 1);
                it.setItemMeta(fresh);
            }
        }
        // P48: gắn model SAU khi đã setItemMeta để không bị ghi đè; icon 4 ô kỹ năng giờ có texture riêng
        ItemModelUtil.apply(it, SYSTEM_MODEL[Math.max(0, Math.min(3, idx))]);
        ItemModelUtil.applyCooldownGroup(it, "skill_cd_" + (idx + 1));
        try {
            ItemMeta dbg = it.getItemMeta();
            if (dbg != null) {
                Object model = dbg.getClass().getMethod("getItemModel").invoke(dbg);
                if (Boolean.FALSE.equals(dbg.getClass().getMethod("hasItemModel").invoke(dbg))) {
                    ItemModelUtil.apply(it, SYSTEM_MODEL[Math.max(0, Math.min(3, idx))]);
                }
            }
        } catch (Throwable ignored) { }
        return it;
    }

    public static String skillLabel(String skillId) {
        return HeroCatalog.skillLabel(skillId);
    }

    /** Đọc vị trí hotbar tùy chỉnh (0..8) cho kỹ năng idx (0..3) từ PhongCore PlayerSettings. */
    public static int resolveSkillHotbarSlot(Player p, int skillZeroIdx) {
        int fallback = Math.max(0, Math.min(3, skillZeroIdx));
        try {
            if (p != null && vn.aphongvn.phong.core.PhongCore.get() != null
                    && vn.aphongvn.phong.core.PhongCore.get().settingsService() != null) {
                int[] custom = vn.aphongvn.phong.core.PhongCore.get().settingsService()
                        .settings().get(p.getUniqueId()).skillHotbar;
                if (custom != null && custom.length == 4 && custom[fallback] >= 0 && custom[fallback] <= 8) {
                    return custom[fallback];
                }
            }
        } catch (Throwable ignored) { }
        return fallback;
    }

    /** Tra cứu {dameText, cdText, description, manaText} từ PhongSkills.SkillSpecs qua reflection. */
    private static String[] lookupSkillSpec(String skillId) {
        String[] fallback = {"Theo hệ số tướng", "Xem /skills", "", "--"};
        if (skillId == null || skillId.isBlank()) return fallback;
        try {
            var ps = Bukkit.getPluginManager().getPlugin("PhongSkills");
            if (ps == null) return fallback;
            Class<?> cls = ps.getClass().getClassLoader().loadClass("vn.tntd.skills.SkillSpecs");
            Object sp = cls.getMethod("byId", String.class).invoke(null, skillId);
            if (sp == null) return fallback;
            Class<?> spCls = sp.getClass();
            double dmg = spCls.getField("dmgMult").getDouble(sp);
            int cd = spCls.getField("cooldownSec").getInt(sp);
            int mana = spCls.getField("mana").getInt(sp);
            int dotSec = spCls.getField("dotSeconds").getInt(sp);
            double dotPct = spCls.getField("dotPercentPerSec").getDouble(sp);
            double healPct = spCls.getField("healPct").getDouble(sp);
            String desc = (String) spCls.getField("description").get(sp);
            String dmgText = dmg > 0
                    ? String.format(java.util.Locale.ROOT, "%.0f%% sát thương", dmg * 100.0)
                        + (dotSec > 0 ? String.format(java.util.Locale.ROOT, " + %.1f%%/s trong %ds", dotPct, dotSec) : "")
                    : (healPct > 0 ? String.format(java.util.Locale.ROOT, "Hồi %.0f%% máu tối đa", healPct * 100.0) : "Hỗ trợ / Buff");
            return new String[]{dmgText, cd + " giây", desc == null ? "" : desc, mana + " Mana"};
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static String descriptionOf(String skillId) {
        switch (skillId == null ? "" : skillId) {
            case "TNTD_TonNgoKhong_KimCoBong": return "Quét gậy vàng vòng cung 4m, đẩy lùi nhẹ mọi mục tiêu phía trước.";
            case "TNTD_TonNgoKhong_CanDauVan": return "Cưỡi mây lao nhanh 6m theo hướng nhìn, tăng tốc 3 giây.";
            case "TNTD_TonNgoKhong_HoaNhanKimTinh": return "Phóng tia mắt vàng xuyên 18m, phát nổ bán kính 3m và lộ diện địch.";
            case "TNTD_TonNgoKhong_DaiNaoThienCung": return "Triệu hồi 5 phân thân gậy vàng giáng xuống vòng 12m, gây choáng cuối.";
            default: return "Thi triển chiêu thức đặc trưng của tướng đang xuất chiến.";
        }
    }

    /** Cấp lại đầy đủ vũ khí + 4 kỹ năng cố định vào hotbar 1..5; dọn vật phẩm cũ/giả mạo an toàn. */
    public void give(Player p, String hero) {
        if (p == null || hero == null || hero.isEmpty()) return;
        String[] ids = HeroCatalog.skillsOf(hero);
        if (ids == null) return;
        // Chống gọi dồn dập khi vừa join (PhongRpg + PhongSkills + WeaponModeService cùng gọi give):
        // nếu hotbar đã đúng 4 kỹ năng + vũ khí + la bàn của tướng này thì bỏ qua, không spam chat.
        long now = System.currentTimeMillis();
        String sig = hero;
        String prevSig = lastGiveSig.get(p.getUniqueId());
        Long prevAt = lastGiveAt.get(p.getUniqueId());
        if (hero.equals(prevSig) && prevAt != null && now - prevAt < 5000L && hotbarMatches(p, hero, ids)) {
            return;
        }
        lastGiveSig.put(p.getUniqueId(), sig);
        lastGiveAt.put(p.getUniqueId(), now);
        var inv = p.getInventory();
        // 1) Dọn sạch mọi Lệnh Bài hệ tướng cũ/giả mạo trong túi (kể cả ngoài hotbar 0..4) — tránh trùng/nhân bản
        for (int s = 0; s < inv.getSize(); s++) {
            ItemStack cur = inv.getItem(s);
            if (isHeroItem(cur)) inv.setItem(s, null);
        }
        // 2) Di chuyển đồ thường đang chiếm các ô phím chiêu tùy chỉnh (không bao giờ xóa đồ người chơi)
        int[] targetSlots = new int[4];
        java.util.Set<Integer> reserved = new java.util.HashSet<>();
        for (int i = 0; i < 4; i++) {
            targetSlots[i] = resolveSkillHotbarSlot(p, i);
            reserved.add(targetSlots[i]);
        }
        for (int s : targetSlots) {
            ItemStack cur = inv.getItem(s);
            if (cur != null && !cur.getType().isAir()) {
                int free = findFreeSlotSkipping(inv, 5, 36, reserved);
                if (free < 0) free = findFreeSlotSkipping(inv, 0, 5, reserved);
                if (free >= 0) inv.setItem(free, cur);
                else {
                    if (!sendToMail(p, cur)) p.getWorld().dropItemNaturally(p.getLocation(), cur);
                }
                inv.setItem(s, null);
            }
        }
        // 3) Gán 4 kỹ năng vào đúng 4 ô hotbar tùy chỉnh (mặc định 0..3)
        for (int i = 0; i < 4 && i < ids.length; i++) {
            inv.setItem(targetSlots[i], makeOwned(p, hero, ids[i], i + 1, plugin.adapter()));
        }
        // 4) Vũ khí cờ ĐỘC LẬP với tướng — chỉ phát cờ tân thủ nếu ô 5 trống
        giveStarterFlagIfMissing(p);
        // 5) La Bàn Tây Du trong túi đồ (nếu người chơi bật)
        boolean showCompass = true;
        try {
            if (vn.aphongvn.phong.core.PhongCore.get() != null
                    && vn.aphongvn.phong.core.PhongCore.get().settingsService() != null) {
                showCompass = vn.aphongvn.phong.core.PhongCore.get().settingsService()
                        .settings().get(p.getUniqueId()).showCompass;
            }
        } catch (Throwable ignored) { }
        syncCompassPreference(p, showCompass);
        plugin.msg(p, "§aĐã gán 4 kỹ năng vào phím tùy chỉnh · vũ khí cờ ô 5 độc lập với tướng.");
    }

    private static int findFreeSlot(org.bukkit.inventory.PlayerInventory inv, int from, int to) {
        return findFreeSlot(inv, from, to, -1);
    }

    private static int findFreeSlotSkipping(org.bukkit.inventory.PlayerInventory inv, int from, int to, java.util.Set<Integer> skip) {
        for (int s = from; s < to && s < inv.getSize(); s++) {
            if (skip != null && skip.contains(s)) continue;
            ItemStack cur = inv.getItem(s);
            if (cur == null || cur.getType().isAir()) return s;
        }
        return -1;
    }

    private static int findFreeSlot(org.bukkit.inventory.PlayerInventory inv, int from, int to, int skip) {
        for (int s = from; s < to && s < inv.getSize(); s++) {
            if (s == skip) continue;
            ItemStack cur = inv.getItem(s);
            if (cur == null || cur.getType().isAir()) return s;
        }
        return -1;
    }

    private boolean sendToMail(Player p, ItemStack item) {
        try {
            var eco = Bukkit.getPluginManager().getPlugin("PhongEconomy");
            if (eco == null) return false;
            Object store = eco.getClass().getMethod("store").invoke(eco);
            if (store == null) return false;
            store.getClass().getMethod("addMail", UUID.class, ItemStack.class, int.class, String.class)
                    .invoke(store, p.getUniqueId(), item, 0, "Đồ hoàn trả khi gán Lệnh Bài Tướng");
            return true;
        } catch (Throwable t) { return false; }
    }

    private ItemStack makePlainWeapon(Player owner, String hero) {
        return makeStarterFlagWeapon(owner);
    }

    /** Trả về hero nếu là Lệnh Bài Tướng hợp lệ; rỗng nếu không phải. */
    public String tokenHero(ItemStack it) {
        try {
            if (it == null || it.getItemMeta() == null) return "";
            String h = it.getItemMeta().getPersistentDataContainer().get(keyToken, PersistentDataType.STRING);
            return h == null ? "" : h;
        } catch (Throwable t) { return ""; }
    }

    /** Trả về skillId nếu là Lệnh Bài kỹ năng; rỗng nếu không phải. */
    public String skillOfLinhBai(ItemStack it) {
        try {
            if (it == null || it.getItemMeta() == null) return "";
            String id = it.getItemMeta().getPersistentDataContainer().get(keySkill, PersistentDataType.STRING);
            return id == null ? "" : id;
        } catch (Throwable t) { return ""; }
    }

    public boolean isLinhBai(ItemStack it) {
        if (it == null || it.getItemMeta() == null) return false;
        return it.getItemMeta().getPersistentDataContainer().has(keySlot, PersistentDataType.INTEGER);
    }

    public boolean isHeroToken(ItemStack it) {
        return !tokenHero(it).isEmpty();
    }

    public boolean isHeroItem(ItemStack it) {
        if (it == null || it.getItemMeta() == null) return false;
        try {
            PersistentDataContainer pdc = it.getItemMeta().getPersistentDataContainer();
            // P45: Vũ khí KHÔNG khóa (tự do đổi/cất/trade); Lệnh Bài Tướng cũng được bán lên /ah!
            if (pdc.has(keySlot, PersistentDataType.INTEGER)) return true;
            if (pdc.has(keyCompass, PersistentDataType.STRING)) return true;
            if (pdc.has(new NamespacedKey("phongskills", "linhbai_slot"), PersistentDataType.INTEGER)) return true;
            if (pdc.has(new NamespacedKey("phongskills", "phong_rpg_linhbai"), PersistentDataType.STRING)) return true;
        } catch (Throwable ignored) { }
        return false;
    }

    /** Khóa cất/đổi ô/vứt: Tộc Lệnh KHÔNG bị khóa (bán được /ah và trade). */

    /** Vật phẩm có PDC tự nhận là hệ tướng (kể cả giả mạo) cần dọn khi thu hồi/cấp lại. */
    public boolean looksLikeHeroItem(ItemStack it) {
        return isHeroItem(it);
    }

    // ===================== SỰ KIỆN BẢO VỆ =====================

    @EventHandler(priority = EventPriority.LOWEST)
    public void onInteract(PlayerInteractEvent e) {
        if (e.getAction() != Action.RIGHT_CLICK_AIR && e.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        ItemStack it = e.getItem();
        if (isRaceToken(it)) {
            e.setCancelled(true);
            Player p = e.getPlayer();
            String raceKey = raceKeyOfToken(it);
            RaceCatalog.RaceType race = RaceCatalog.resolve(raceKey);
            RpgService.RaceChangeResult res = plugin.rpg().activateRaceFromToken(p, race.key, it);
            plugin.msg(p, (res.success ? "§a✔ " : "§c✖ ") + res.message);
            plugin.adapter().playSound(p, res.success ? "ENTITY_PLAYER_LEVELUP" : "ENTITY_VILLAGER_NO", 1f, 1f);
            return;
        }
        if (isHeroToken(it)) {
            e.setCancelled(true);
            String th = tokenHero(it);
            plugin.adapter().playSound(e.getPlayer(), "UI_BUTTON_CLICK", 1f, 1f);
            new RpgGui(plugin).openTokenActivateConfirm(e.getPlayer(), th);
            return;
        }
        if (!isHeroItem(it)) return;
        e.setCancelled(true);
        Player p = e.getPlayer();
        if (isCompass(it)) {
            plugin.adapter().playSound(p, "UI_BUTTON_CLICK", 1f, 1f);
            p.performCommand("tntd");
            return;
        }
        if (!isLinhBai(it)) {
            plugin.msg(p, "§7Vũ khí tướng được khóa bảo vệ — dùng phím 1-4 hoặc /skills để thi triển chiêu.");
            return;
        }
        int slot = it.getItemMeta().getPersistentDataContainer().getOrDefault(keySlot, PersistentDataType.INTEGER, -1);
        if (slot < 1 || slot > 4) return;
        RpgProfile pr = plugin.rpg().get(p);
        if (pr.hero == null || pr.hero.isEmpty()) {
            plugin.msg(p, "§cBạn chưa chọn tướng. Dùng /hero trước.");
            return;
        }
        // Chống giả mạo: sai chủ / sai tướng / sai chiêu → thu hồi và cấp lại chính chủ
        String owner = it.getItemMeta().getPersistentDataContainer().get(keyOwner, PersistentDataType.STRING);
        String itemHero = it.getItemMeta().getPersistentDataContainer().get(keyHero, PersistentDataType.STRING);
        String itemSkill = it.getItemMeta().getPersistentDataContainer().get(keySkill, PersistentDataType.STRING);
        String expected = HeroCatalog.skillsOf(pr.hero) == null ? null : HeroCatalog.skillsOf(pr.hero)[slot - 1];
        if (HeroItemsLogic.isSpoofedOwner(owner, p.getUniqueId().toString())
                || !HeroItemsLogic.matchesHero(itemHero, pr.hero, itemSkill, expected)) {
            plugin.msg(p, "§cPhát hiện Lệnh Bài không hợp lệ — hệ thống sẽ khôi phục bộ kỹ năng chính chủ.");
            give(p, pr.hero);
            return;
        }
        if (plugin.getServer().getPluginManager().getPlugin("PhongSkills") != null) {
            if (!plugin.tryForwardSkillCast(p, slot - 1)) {
                plugin.msg(p, "Chưa thi triển được chiêu.");
            }
            return;
        }
        plugin.msg(p, "Kỹ năng chiến đấu cần PhongSkills. Dùng /cast để xem.");
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDrop(PlayerDropItemEvent e) {
        if (isHeroItem(e.getItemDrop().getItemStack())) {
            e.setCancelled(true);
            plugin.msg(e.getPlayer(), "§cVật phẩm hệ tướng đã khóa — không thể ném bỏ.");
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent e) {
        if (isHeroItem(e.getItemInHand())) e.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onSwapHand(PlayerSwapHandItemsEvent e) {
        if (isHeroItem(e.getMainHandItem()) || isHeroItem(e.getOffHandItem())) {
            e.setCancelled(true);
            plugin.msg(e.getPlayer(), "§cKhông thể đổi tay vật phẩm hệ tướng đã khóa.");
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player p)) return;
        ItemStack cursor = e.getCursor();
        ItemStack current = e.getCurrentItem();
        boolean topIsPlayerInv = e.getView().getTopInventory() == p.getInventory()
                || e.getView().getTopInventory().getType() == org.bukkit.event.inventory.InventoryType.CRAFTING;
        org.bukkit.event.inventory.ClickType ct = e.getClick();
        if (isCompass(cursor) || isCompass(current)) {
            // P45: La Bàn được tự do đổi chỗ BÊN TRONG túi đồ người chơi, chỉ chặn kéo ra ngoài/container/rơi!
            boolean inCraftGrid = e.getView().getTopInventory().getType() == org.bukkit.event.inventory.InventoryType.CRAFTING
                    && e.getRawSlot() >= 0 && e.getRawSlot() < 5;
            if (!topIsPlayerInv || inCraftGrid || ct == org.bukkit.event.inventory.ClickType.DROP
                    || ct == org.bukkit.event.inventory.ClickType.CONTROL_DROP
                    || ct == org.bukkit.event.inventory.ClickType.SWAP_OFFHAND) {
                e.setCancelled(true);
                plugin.msg(p, "§cLa Bàn Tây Du được giữ cố định trong túi đồ (tắt tại /settings).");
            }
            return;
        }
        boolean cursorHero = isHeroItem(cursor);
        boolean currentHero = isHeroItem(current);
        if (!cursorHero && !currentHero) return;
        boolean block = HeroItemsLogic.shouldBlockClick(cursorHero, currentHero, topIsPlayerInv, e.getRawSlot(),
                ct.isShiftClick(), ct == org.bukkit.event.inventory.ClickType.NUMBER_KEY,
                ct == org.bukkit.event.inventory.ClickType.SWAP_OFFHAND,
                ct == org.bukkit.event.inventory.ClickType.DROP || ct == org.bukkit.event.inventory.ClickType.CONTROL_DROP,
                ct.name().equals("COLLECT_TO_CURSOR"), ct == org.bukkit.event.inventory.ClickType.DOUBLE_CLICK);
        if (block) {
            e.setCancelled(true);
            if (!topIsPlayerInv) plugin.msg(p, "§cKhông thể cất/di chuyển vật phẩm hệ tướng.");
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInventoryDrag(InventoryDragEvent e) {
        if (!(e.getWhoClicked() instanceof Player)) return;
        if (isHeroItem(e.getCursor()) || isHeroItem(e.getOldCursor())) e.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onCraft(PrepareItemCraftEvent e) {
        for (ItemStack it : e.getInventory().getMatrix()) {
            if (isHeroItem(it) || looksLikeHeroItem(it)) {
                e.getInventory().setResult(null);
                return;
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onAnvil(PrepareAnvilEvent e) {
        if (isHeroItem(e.getInventory().getItem(0)) || isHeroItem(e.getInventory().getItem(1))) {
            e.setResult(null);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInventoryClose(InventoryCloseEvent e) {
        if (!(e.getPlayer() instanceof Player p)) return;
        if (isHeroItem(e.getView().getCursor())) {
            try { p.getInventory().addItem(e.getView().getCursor().clone()); } catch (Throwable ignored) { }
            try { e.getView().setCursor(null); } catch (Throwable ignored) { }
            plugin.msg(p, "§7Đã trả lại vật phẩm hệ tướng vào túi.");
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onDeath(PlayerDeathEvent e) {
        Player p = e.getEntity();
        e.getDrops().removeIf(this::isHeroItem);
        RpgProfile pr = plugin.rpg().get(p);
        pr.hero = pr.hero == null ? "" : pr.hero;
    }

    @EventHandler
    public void onQuit(org.bukkit.event.player.PlayerQuitEvent e) {
        lastGiveSig.remove(e.getPlayer().getUniqueId());
        lastGiveAt.remove(e.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent e) {
        Player p = e.getPlayer();
        RpgProfile pr = plugin.rpg().get(p);
        if (pr.hero != null && !pr.hero.isEmpty()) {
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (p.isOnline()) give(p, pr.hero);
            }, 2L);
        } else {
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (p.isOnline()) ensureCompass(p);
            }, 2L);
        }
    }

    private boolean hotbarMatches(Player p, String hero, String[] ids) {
        try {
            var inv = p.getInventory();
            if (inv == null) return false;
            for (int i = 0; i < 4 && i < ids.length; i++) {
                ItemStack it = inv.getItem(resolveSkillHotbarSlot(p, i));
                if (it == null || it.getItemMeta() == null) return false;
                var pdc = it.getItemMeta().getPersistentDataContainer();
                String sk = pdc.get(keySkill, PersistentDataType.STRING);
                String h = pdc.get(keyHero, PersistentDataType.STRING);
                if (!ids[i].equals(sk) || !hero.equals(h)) return false;
            }
            return true;
        } catch (Throwable ignored) { return false; }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        lastGiveSig.remove(p.getUniqueId());
        lastGiveAt.remove(p.getUniqueId());
        RpgProfile pr = plugin.rpg().get(p);
        if (pr.hero != null && !pr.hero.isEmpty()) {
            give(p, pr.hero);
        } else {
            // Dọn Lệnh Bài hệ tướng mồ côi không có tướng đang chọn (tránh tích tụ/nhân bản)
            for (int s = 0; s < p.getInventory().getSize(); s++) {
                ItemStack cur = p.getInventory().getItem(s);
                if (isLinhBai(cur) || isHeroItem(cur) && !isHeroToken(cur)) p.getInventory().setItem(s, null);
            }
            ensureCompass(p);
        }
    }
}
