package vn.aphongvn.phong.core;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import vn.aphongvn.phong.api.LoreComposer;
import vn.aphongvn.phong.api.TextStyle;

import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * EnchantLoreListener — định dạng lại phần lore phù chú của SuperEnchants theo phong cách TNTD
 * (nhóm màu theo bậc + tiêu đề căn giữa + giữ nguyên 100% PDC superenchants:enchantments).
 * Cập nhật chính xác superenchants:lore_count để plugin gốc rebuildLore luôn thay trọn khối.
 */
public final class EnchantLoreListener implements Listener {

    public static final String SE_NS = "superenchants";
    public static final String KEY_ENCHANTMENTS = "enchantments";
    public static final String KEY_LORE_COUNT = "lore_count";
    public static final String HEADER_LINE = LoreComposer.section("Phù Chú", "§8", "§d", 28);
    public static final String FOOTER_LINE = LoreComposer.divider("§8", 26);

    private static final Pattern MINI_HEX = Pattern.compile("<#([0-9a-fA-F]{6})>");
    private static final Pattern MINI_TAG = Pattern.compile("</?([a-zA-Z0-9_:#-]+)>");

    private static final Map<String, String> MINI_COLORS = Map.ofEntries(
            Map.entry("black", "§0"),
            Map.entry("dark_blue", "§1"),
            Map.entry("dark_green", "§2"),
            Map.entry("dark_aqua", "§3"),
            Map.entry("dark_red", "§4"),
            Map.entry("dark_purple", "§5"),
            Map.entry("gold", "§6"),
            Map.entry("gray", "§7"),
            Map.entry("grey", "§7"),
            Map.entry("dark_gray", "§8"),
            Map.entry("dark_grey", "§8"),
            Map.entry("blue", "§9"),
            Map.entry("green", "§a"),
            Map.entry("aqua", "§b"),
            Map.entry("red", "§c"),
            Map.entry("light_purple", "§d"),
            Map.entry("yellow", "§e"),
            Map.entry("white", "§f"),
            Map.entry("reset", "§r")
    );

    public enum Tier {
        MYTHIC("Thần Phẩm", "§6", "❖", 4, "se_book_mythic"),
        EPIC("Bảo Phẩm", "§d", "★", 3, "se_book_epic"),
        RARE("Linh Phẩm", "§b", "▲", 2, "se_book_rare"),
        UNCOMMON("Lương Phẩm", "§a", "◆", 1, "se_book_uncommon");

        public final String label;
        public final String legacy;
        public final String icon;
        public final int rank;
        public final String bookModel;

        Tier(String label, String legacy, String icon, int rank, String bookModel) {
            this.label = label;
            this.legacy = legacy;
            this.icon = icon;
            this.rank = rank;
            this.bookModel = bookModel;
        }
    }

    public static final class MetaDef {
        public final String id;
        public final String displayLegacy;
        public final String plainName;
        public final int maxLevel;
        public final Tier tier;
        public final String bookModel;

        public MetaDef(String id, String displayLegacy, String plainName, int maxLevel, Tier tier, String bookModel) {
            this.id = id;
            this.displayLegacy = displayLegacy;
            this.plainName = plainName;
            this.maxLevel = maxLevel;
            this.tier = tier;
            this.bookModel = bookModel;
        }
    }

    private final PhongCore plugin;
    private final NamespacedKey keyEnchants = new NamespacedKey(SE_NS, KEY_ENCHANTMENTS);
    private final NamespacedKey keyLoreCount = new NamespacedKey(SE_NS, KEY_LORE_COUNT);
    private volatile Map<String, MetaDef> cache = new HashMap<>();

    public EnchantLoreListener(PhongCore plugin) {
        this.plugin = plugin;
        reloadCache();
    }

    /** P47 (M2-01): gắn nút "◂ Quay lại /ce" tại hàng đáy các giao diện con của CrazyEnchantments. */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCeMenuOpen(InventoryOpenEvent e) {
        if (!(e.getPlayer() instanceof Player p)) return;
        try {
            String title = LoreComposer.stripColors(TextStyle.rawLegacy(e.getView().title()));
            String low = title.toLowerCase(Locale.ROOT);
            boolean isCeSub = low.equals("cẩm nang phù chú") || low.contains("bàn tái chế phù chú")
                    || low.contains("lò rèn phù chú") || low.contains("bộ quà phù chú")
                    || low.contains("đang xoay linh phù") || low.contains("bàn phù chú")
                    || low.contains("linh phù tẩy luyện") || low.contains("lò rèn")
                    || (low.contains("phù chú") && !low.equals("phù chú tây du"));
            if (!isCeSub) return;
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (!p.isOnline()) return;
                Inventory top = p.getOpenInventory().getTopInventory();
                int size = top.getSize();
                if (size < 27) return;
                ItemStack back = new ItemStack(org.bukkit.Material.ARROW);
                ItemMeta meta = back.getItemMeta();
                if (meta != null) {
                    meta.displayName(TextStyle.legacy("§6◂ Quay lại /ce"));
                    meta.lore(List.of(TextStyle.legacy("§7Mở lại bảng Phù Chú Tây Du"),
                            TextStyle.legacy("§e▸ Bấm để quay lại")));
                    meta.getPersistentDataContainer().set(new NamespacedKey(plugin, "ce_back_btn"), PersistentDataType.STRING, "1");
                    back.setItemMeta(meta);
                }
                top.setItem(size == 54 ? 48 : 18, back);
            }, 2L);
        } catch (Throwable ignored) { }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onCeBackClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player p)) return;
        ItemStack cur = e.getCurrentItem();
        if (cur == null || cur.getItemMeta() == null) return;
        try {
            if (!cur.getItemMeta().getPersistentDataContainer().has(new NamespacedKey(plugin, "ce_back_btn"), PersistentDataType.STRING)) return;
        } catch (Throwable ignored) { return; }
        e.setCancelled(true);
        p.closeInventory();
        Bukkit.getScheduler().runTask(plugin, () -> { if (p.isOnline()) p.performCommand("ce"); });
    }

    public void reloadCache() {
        File dir = new File(plugin.getDataFolder().getParentFile(), "SuperEnchants/enchants");
        this.cache = loadCacheFrom(dir);
    }

    public Map<String, MetaDef> cache() {
        return cache;
    }

    public static Map<String, MetaDef> loadCacheFrom(File dir) {
        Map<String, MetaDef> map = new HashMap<>();
        File[] files = dir == null ? null : dir.listFiles((d, n) -> n.endsWith(".yml"));
        if (files == null) return map;
        for (File f : files) {
            try {
                YamlConfiguration y = YamlConfiguration.loadConfiguration(f);
                String id = f.getName().substring(0, f.getName().length() - 4).toLowerCase(Locale.ROOT);
                String rawName = y.getString("display_name", id);
                String disp = miniToLegacy(rawName);
                String plain = LoreComposer.stripColors(disp).trim();
                int maxLevel = Math.max(1, y.getInt("max_level", 1));
                int weight = y.getInt("enchanting_table.weight", 5);
                int minCost = y.getInt("enchanting_table.min_cost", 10);
                Tier tier = resolveTier(weight, minCost);
                String trigger = y.getString("trigger", "");
                String bookModel = resolveBookModel(id, tier, trigger);
                // P47 (M2-02): 10 Thần Phẩm cao cấp mới — mỗi cuốn 1 thiết kế riêng, xếp hạng trên bảng phù chú
                String specialModel = specialBookModel(id);
                if (specialModel != null) {
                    tier = Tier.MYTHIC;
                    bookModel = specialModel;
                }
                map.put(id, new MetaDef(id, disp, plain, maxLevel, tier, bookModel));
            } catch (Throwable ignored) { }
        }
        return map;
    }

    /** P47: 10 cuốn phù chú thần phẩm cao cấp nhất — mỗi cuốn một kiểu riêng biệt. */
    public static String specialBookModel(String id) {
        if (id == null) return null;
        return switch (id.toLowerCase(Locale.ROOT)) {
            case "hanhphuc" -> "se_book_mythic";
            case "chopnhoang" -> "se_book_lightning";
            case "trauthanh" -> "se_book_blood";
            case "tuyquyencuong" -> "se_book_fire";
            case "tuyquyenthan" -> "se_book_mythic";
            case "buddha_aura" -> "se_book_nature";
            case "ascend" -> "se_book_wind";
            case "tempest" -> "se_book_lightning";
            case "vampire" -> "se_book_blood";
            case "explosive" -> "se_book_fire";
            default -> null;
        };
    }

    public static Tier resolveTier(int weight, int minCost) {
        if (weight <= 1 || minCost >= 25) return Tier.MYTHIC;
        if (weight <= 3) return Tier.EPIC;
        if (weight <= 5) return Tier.RARE;
        return Tier.UNCOMMON;
    }

    public static String resolveBookModel(String id, Tier tier, String trigger) {
        String k = (id == null ? "" : id.toLowerCase(Locale.ROOT));
        if (k.contains("fire") || k.contains("ignite") || k.contains("flame") || k.contains("lava")
                || k.contains("smelt") || k.contains("missile") || k.contains("samadhi") || k.contains("detonate")
                || k.contains("explosive") || k.contains("hell")) return "se_book_fire";
        if (k.contains("frost") || k.contains("freeze") || k.contains("aqua") || k.contains("flipper")
                || k.contains("ice")) return "se_book_ice";
        if (k.contains("bleed") || k.contains("blood") || k.contains("vampir") || k.contains("healthsteal")
                || k.contains("adrenaline") || k.contains("berserk") || k.contains("decapit") || k.contains("martyr")
                || k.contains("double") || k.contains("slaughter")) return "se_book_blood";
        if (k.contains("lightning") || k.contains("tempest") || k.contains("thunder") || k.contains("shock")
                || k.contains("magnet") || k.contains("enlight")) return "se_book_lightning";
        if (k.contains("dash") || k.contains("wind") || k.contains("leap") || k.contains("bound")
                || k.contains("speed") || k.contains("ascend") || k.contains("updraft") || k.contains("jetpack")) return "se_book_wind";
        if (k.contains("venom") || k.contains("wither") || k.contains("famine") || k.contains("entangle")
                || k.contains("farm") || k.contains("harvest") || k.contains("timber") || k.contains("tiller")
                || k.contains("nourish") || k.contains("feast")) return "se_book_nature";
        return tier.bookModel;
    }

    /** Chuyển thẻ MiniMessage (<gold>, <#RRGGBB>, <dark_red>...) sang chuỗi legacy § không bold. */
    public static String miniToLegacy(String raw) {
        if (raw == null || raw.isEmpty()) return "";
        String s = raw;
        Matcher hm = MINI_HEX.matcher(s);
        StringBuffer hb = new StringBuffer();
        while (hm.find()) {
            hm.appendReplacement(hb, Matcher.quoteReplacement(TextStyle.hexTag(hm.group(1))));
        }
        hm.appendTail(hb);
        s = hb.toString();
        Matcher tm = MINI_TAG.matcher(s);
        StringBuffer tb = new StringBuffer();
        while (tm.find()) {
            String full = tm.group(0);
            String tag = tm.group(1).toLowerCase(Locale.ROOT);
            if (full.startsWith("</")) {
                tm.appendReplacement(tb, Matcher.quoteReplacement("§r"));
            } else {
                String col = MINI_COLORS.get(tag);
                tm.appendReplacement(tb, Matcher.quoteReplacement(col != null ? col : ""));
            }
        }
        tm.appendTail(tb);
        return TextStyle.stripBold(TextStyle.normalizeColors(tb.toString())).replace("§o", "").replace("§O", "");
    }

    public static String toRoman(int level) {
        if (level <= 0) return "";
        int[] vals = {10, 9, 5, 4, 1};
        String[] syms = {"X", "IX", "V", "IV", "I"};
        StringBuilder sb = new StringBuilder();
        int n = Math.min(50, level);
        for (int i = 0; i < vals.length; i++) {
            while (n >= vals[i]) {
                sb.append(syms[i]);
                n -= vals[i];
            }
        }
        return sb.toString();
    }

    /** P46: Tên sách phù chú bậc cao (Thần Phẩm/Bảo Phẩm) in đậm + đa sắc + ký hiệu nhấp nháy (§k) theo yêu cầu. */
    public static String styleBookName(Tier tier, String nameLegacy) {
        String cleanName = (nameLegacy == null ? "" : nameLegacy.trim());
        String plain = LoreComposer.stripColors(cleanName).trim();
        return switch (tier) {
            case MYTHIC -> "§6§k|§r §6§l❖ " + TextStyle.gradientHex(plain, "#FF5E00", "#FFD700", true) + " §6§l✦ §6§k|";
            case EPIC -> "§d§k|§r §d§l★ " + TextStyle.gradientHex(plain, "#C084FC", "#F472B6", true) + " §d§l★ §d§k|";
            case RARE -> "§b▲ " + cleanName;
            case UNCOMMON -> "§a◆ " + cleanName;
        };
    }

    /** Xây danh sách dòng lore phù chú theo bậc (dùng chung cho unit test). */
    public static List<String> buildEnchantBlock(Map<String, Integer> enchants, Map<String, MetaDef> defs, boolean hasTail) {
        List<String> out = new ArrayList<>();
        if (enchants == null || enchants.isEmpty()) return out;
        List<Map.Entry<String, Integer>> sorted = new ArrayList<>(enchants.entrySet());
        sorted.sort((a, b) -> {
            MetaDef da = defs == null ? null : defs.get(a.getKey().toLowerCase(Locale.ROOT));
            MetaDef db = defs == null ? null : defs.get(b.getKey().toLowerCase(Locale.ROOT));
            int ra = da == null ? 0 : da.tier.rank;
            int rb = db == null ? 0 : db.tier.rank;
            if (rb != ra) return Integer.compare(rb, ra);
            return a.getKey().compareToIgnoreCase(b.getKey());
        });
        out.add(HEADER_LINE);
        for (Map.Entry<String, Integer> e : sorted) {
            String id = e.getKey().toLowerCase(Locale.ROOT);
            int lv = Math.max(1, e.getValue());
            MetaDef def = defs == null ? null : defs.get(id);
            Tier tier = def == null ? Tier.UNCOMMON : def.tier;
            String name = def == null ? id : def.plainName;
            int maxLv = def == null ? lv : def.maxLevel;
            String roman = (maxLv <= 1 && lv == 1) ? "" : " " + toRoman(lv);
            String suffix = roman.trim().isEmpty() ? "" : " §f" + roman.trim();
            out.add(LoreComposer.indent(tier.legacy + tier.icon + " " + name + suffix, 1));
        }
        if (hasTail) out.add(FOOTER_LINE);
        return out;
    }

    /** Định dạng lại lore SuperEnchants cho 1 vật phẩm; giữ nguyên PDC enchantments. Trả true nếu có thay đổi. */
    public boolean formatItem(ItemStack item) {
        if (item == null || item.getType().isAir()) return false;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return false;
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        if (!pdc.has(keyEnchants, PersistentDataType.TAG_CONTAINER)) return false;

        PersistentDataContainer box;
        try {
            box = pdc.get(keyEnchants, PersistentDataType.TAG_CONTAINER);
        } catch (Throwable t) {
            return false;
        }
        if (box == null) return false;
        Set<NamespacedKey> keys = box.getKeys();
        Map<String, Integer> enchants = new HashMap<>();
        for (NamespacedKey k : keys) {
            Integer lv = box.get(k, PersistentDataType.INTEGER);
            if (lv != null && lv > 0) enchants.put(k.getKey().toLowerCase(Locale.ROOT), lv);
        }

        List<Component> currentLore = meta.lore();
        List<Component> old = currentLore == null ? new ArrayList<>() : new ArrayList<>(currentLore);
        int loreCount = pdc.getOrDefault(keyLoreCount, PersistentDataType.INTEGER, 0);
        if (loreCount < 0 || loreCount > old.size()) loreCount = 0;

        List<Component> tail = new ArrayList<>();
        if (loreCount < old.size()) {
            tail.addAll(old.subList(loreCount, old.size()));
        }

        // Bỏ qua nhanh nếu đã định dạng đúng khối TNTD hiện hành
        if (!enchants.isEmpty() && !old.isEmpty()) {
            String firstPlain = LoreComposer.stripColors(TextStyle.rawLegacy(old.get(0))).trim();
            String headPlain = LoreComposer.stripColors(HEADER_LINE).trim();
            int expectedSize = enchants.size() + 1 + (tail.isEmpty() ? 0 : 1);
            if (firstPlain.equals(headPlain) && loreCount == expectedSize) {
                return false;
            }
        }

        if (enchants.isEmpty()) {
            if (loreCount > 0) {
                meta.lore(tail.isEmpty() ? null : tail);
                pdc.remove(keyLoreCount);
                item.setItemMeta(meta);
                return true;
            }
            return false;
        }

        List<String> blockLines = buildEnchantBlock(enchants, cache, !tail.isEmpty());
        List<Component> merged = new ArrayList<>(blockLines.size() + tail.size());
        for (String s : blockLines) merged.add(TextStyle.legacy(s));
        merged.addAll(tail);
        meta.lore(merged);
        pdc.set(keyLoreCount, PersistentDataType.INTEGER, blockLines.size());
        item.setItemMeta(meta);
        return true;
    }

    public void formatInventory(Inventory inv) {
        if (inv == null) return;
        for (int i = 0; i < inv.getSize(); i++) {
            ItemStack it = inv.getItem(i);
            if (it != null && !it.getType().isAir()) {
                formatItem(it);
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEnchant(EnchantItemEvent e) {
        Player p = e.getEnchanter();
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (p.isOnline()) formatInventory(p.getInventory());
        }, 2L);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player p)) return;
        InventoryType t = e.getInventory().getType();
        if (t == InventoryType.ANVIL || t == InventoryType.ENCHANTING || t == InventoryType.GRINDSTONE
                || t == InventoryType.SMITHING || isSuperEnchantMenu(e.getView().title())) {
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (p.isOnline()) {
                    formatInventory(p.getInventory());
                    if (e.getCurrentItem() != null) formatItem(e.getCurrentItem());
                }
            }, 2L);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onClose(InventoryCloseEvent e) {
        if (!(e.getPlayer() instanceof Player p)) return;
        InventoryType t = e.getInventory().getType();
        if (t == InventoryType.ANVIL || t == InventoryType.ENCHANTING || t == InventoryType.GRINDSTONE
                || isSuperEnchantMenu(e.getView().title())) {
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (p.isOnline()) formatInventory(p.getInventory());
            }, 1L);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onHeld(PlayerItemHeldEvent e) {
        ItemStack it = e.getPlayer().getInventory().getItem(e.getNewSlot());
        if (it != null) formatItem(it);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onOpen(InventoryOpenEvent e) {
        if (!(e.getPlayer() instanceof Player p)) return;
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (p.isOnline()) formatInventory(p.getInventory());
        }, 2L);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent e) {
        if (!(e.getEntity() instanceof Player p)) return;
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (p.isOnline()) formatInventory(p.getInventory());
        }, 2L);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (p.isOnline()) formatInventory(p.getInventory());
        }, 20L);
    }

    private static boolean isSuperEnchantMenu(Component title) {
        if (title == null) return false;
        String plain = LoreComposer.stripColors(TextStyle.rawLegacy(title)).toLowerCase(Locale.ROOT);
        return plain.contains("enchant") || plain.contains("phù chú") || plain.contains("phu chu");
    }
}
