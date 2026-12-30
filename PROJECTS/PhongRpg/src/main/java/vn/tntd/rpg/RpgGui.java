package vn.tntd.rpg;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import vn.aphongvn.phong.api.LoreComposer;
import vn.aphongvn.phong.api.MenuService;
import vn.aphongvn.phong.api.ScreenLayout;
import vn.aphongvn.phong.api.TextStyle;
import vn.aphongvn.phong.core.gui.BaseScreen;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * RpgGui (/hero, /heroshop, /tuvi, /dotpha) — P45:
 *  - Bỏ viền kính đen trong /hero và /heroshop.
 *  - Mỗi tướng hiển thị đầu người chơi (PLAYER_HEAD) có skin riêng từ hero_skins.json (fallback npc_skins.json).
 *  - Lore tướng bỏ phần chỉ số + bỏ 2 mô tả thừa, thay bằng mô tả chi tiết 4 kỹ năng.
 *  - /heroshop ngắn gọn, CHỈ mua (không bán), mua xong nhận Lệnh Bài Tướng trong túi đồ;
 *    chuột phải Lệnh Bài mở xác nhận kích hoạt (tướng mới thay thế tướng cũ).
 */
public final class RpgGui {

    public static final int SIZE = 54;
    public static final int[] HERO_SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34
    };
    public static final int HEADER_SLOT = 4;
    public static final int CONFIRM_SLOT = 29;
    public static final int CANCEL_SLOT = 33;
    public static final int PREV_SLOT = ScreenLayout.SLOT_PREV;
    public static final int NEXT_SLOT = ScreenLayout.SLOT_NEXT;
    public static final int FILTER_SLOT = 47;
    public static final int BACK_SLOT = ScreenLayout.SLOT_LOBBY;
    public static final int SHOP_SLOT = ScreenLayout.SLOT_CENTER;
    public static final int TIP_SLOT = ScreenLayout.SLOT_ACTION;
    public static final int CLOSE_SLOT = ScreenLayout.SLOT_CLOSE;

    private static final String[] ROLE_FILTERS = {"ALL", "DPS", "TANK", "SUPPORT", "MAGE"};
    private static final String[] ROLE_FILTER_LABELS = {"Tất cả", "Sát thương", "Đỡ đòn", "Hỗ trợ", "Pháp sư"};

    private static List<String> filteredHeroes(int roleIdx) {
        String code = ROLE_FILTERS[Math.max(0, Math.min(ROLE_FILTERS.length - 1, roleIdx))];
        List<String> out = new ArrayList<>();
        for (String h : HeroCatalog.HEROES) {
            if ("ALL".equals(code) || code.equalsIgnoreCase(HeroCatalog.roleCodeOf(h))) out.add(h);
        }
        // P47 (M3-01): luôn sắp xếp từ rẻ nhất đến đắt nhất (10 thường → 10 trung → 10 bá)
        out.sort((a, b) -> {
            int cmp = Integer.compare(HeroCatalog.priceOf(a), HeroCatalog.priceOf(b));
            return cmp != 0 ? cmp : a.compareToIgnoreCase(b);
        });
        return out;
    }

    private static int nextFilter(int roleIdx) {
        return (roleIdx + 1) % ROLE_FILTERS.length;
    }

    private static String roleLabel(int roleIdx) {
        return ROLE_FILTER_LABELS[Math.max(0, Math.min(ROLE_FILTER_LABELS.length - 1, roleIdx))];
    }

    private final PhongRpgPlugin plugin;
    private final BaseScreen base;

    public RpgGui(PhongRpgPlugin plugin) {
        this.plugin = plugin;
        this.base = new BaseScreen(plugin.menus());
    }

    // ===================== HERO SELECT GUI (/hero — CHỈ XEM CHI TIẾT, VIỀN KÍNH ĐEN) =====================

    public void openHeroSelect(Player p) {
        openHeroSelect(p, 0, 0);
    }

    public void openHeroSelect(Player p, int page, int roleIdx) {
        List<String> pool = filteredHeroes(roleIdx);
        int perPage = HERO_SLOTS.length;
        int pages = ScreenLayout.pageCount(pool.size(), perPage);
        int curPage = Math.max(0, Math.min(pages - 1, page));
        int[] bounds = ScreenLayout.pageBounds(curPage, perPage, pool.size());

        MenuService.Menu menu = base.create("Xem Tướng · " + roleLabel(roleIdx) + " (" + (curPage + 1) + "/" + pages + ")", SIZE, true);
        RpgProfile pr = plugin.rpg().get(p);
        String cur = pr.hero == null ? "" : pr.hero;

        List<String> hLore = List.of(
                LoreComposer.typeTag("Tướng Tây Du", "#FACC15"),
                "  §f" + TextStyle.smallCapsVi("Đang dùng") + ": §e" + (cur.isEmpty() ? "Chưa kích hoạt" : cur),
                "  §f" + TextStyle.smallCapsVi("Bộ lọc") + ": §b" + roleLabel(roleIdx) + " §8(§e" + pool.size() + "§8)",
                LoreComposer.divider("§8", 34),
                "  §fTrang này chỉ xem chi tiết kỹ năng từng tướng.",
                "  §fMua đầu tướng tại §e/heroshop§f."
        );
        menu.getInventory().setItem(HEADER_SLOT, icon(Material.NETHER_STAR, "§6✦ " + TextStyle.smallCapsVi("Từ Điển Tướng"), hLore));

        for (int i = bounds[0]; i < bounds[1]; i++) {
            String hero = pool.get(i);
            boolean selected = hero.equals(cur);
            boolean owned = pr.owns(hero);
            List<String> lore = buildHeroDetailLore(hero, owned, selected);
            String prefix = selected ? "§a✔ " : "";
            int slot = HERO_SLOTS[i - bounds[0]];
            base.buttonNoDebounce(menu, slot,
                    heroHead(hero, prefix + HeroCatalog.styledHeroName(hero), lore, HeroCatalog.isDetailedHero(hero)),
                    player -> plugin.adapter().playSound(player, "UI_BUTTON_CLICK", 0.7f, 1.1f));
        }

        if (curPage > 0) {
            base.buttonNoDebounce(menu, PREV_SLOT, icon(Material.ARROW, "§e◀ Trang trước",
                    List.of("§fXem trang §e" + curPage + "§f/§e" + pages)), player -> openHeroSelect(player, curPage - 1, roleIdx));
        }
        if (curPage + 1 < pages) {
            base.buttonNoDebounce(menu, NEXT_SLOT, icon(Material.ARROW, "§eTrang sau ▶",
                    List.of("§fXem trang §e" + (curPage + 2) + "§f/§e" + pages)), player -> openHeroSelect(player, curPage + 1, roleIdx));
        }
        base.buttonNoDebounce(menu, FILTER_SLOT, icon(Material.HOPPER, "§bLọc vai trò: §f" + roleLabel(roleIdx),
                List.of("§fĐang hiện: §e" + pool.size() + " §ftướng",
                        LoreComposer.hint("Bấm để đổi", roleLabel(nextFilter(roleIdx))))),
                player -> openHeroSelect(player, 0, nextFilter(roleIdx)));
        base.buttonNoDebounce(menu, BACK_SLOT, icon(Material.COMPASS, "§6Về Đại Sảnh",
                List.of("§fMở /tntd")), player -> {
            player.closeInventory();
            player.performCommand("tntd");
        });
        base.buttonNoDebounce(menu, SHOP_SLOT, icon(Material.EMERALD, "§6Cửa Hàng Tướng",
                List.of("§fMua đầu tướng tại /heroshop")), player -> {
            player.closeInventory();
            player.performCommand("heroshop");
        });
        base.buttonNoDebounce(menu, TIP_SLOT, icon(Material.BOOK, "§eHướng Dẫn Dùng Chiêu",
                List.of("  §fBấm phím §e1 · 2 · 3 · 4 §fđể tung chiêu",
                        "  §fTự quay về ô §e5 §f(vũ khí cờ) sau khi dùng",
                        "  §fĐổi phím chiêu tùy ý trong §e/settings")), player -> { });
        base.setCloseAt(menu, CLOSE_SLOT);
        plugin.menus().open(p, menu);
    }

    // ===================== HERO SHOP GUI (/heroshop — SẮP XẾP GIÁ TĂNG DẦN, VIỀN KÍNH ĐEN, NGẮN GỌN) =====================

    public void openHeroShop(Player p) {
        openHeroShop(p, 0, 0);
    }

    public void openHeroShop(Player p, int page, int roleIdx) {
        List<String> pool = new ArrayList<>(filteredHeroes(roleIdx));
        pool.sort((a, b) -> {
            int cmp = Integer.compare(HeroCatalog.priceOf(a), HeroCatalog.priceOf(b));
            return cmp != 0 ? cmp : a.compareToIgnoreCase(b);
        });
        int perPage = HERO_SLOTS.length;
        int pages = ScreenLayout.pageCount(pool.size(), perPage);
        int curPage = Math.max(0, Math.min(pages - 1, page));
        int[] bounds = ScreenLayout.pageBounds(curPage, perPage, pool.size());

        MenuService.Menu menu = base.create("Cửa Hàng Tướng · " + roleLabel(roleIdx) + " (" + (curPage + 1) + "/" + pages + ")", SIZE, true);
        double bal = 0;
        try {
            var eco = Bukkit.getServicesManager().load(vn.aphongvn.phong.api.EconomyService.class);
            if (eco != null) bal = eco.getBalance(p.getUniqueId());
        } catch (Throwable ignored) { }

        menu.getInventory().setItem(HEADER_SLOT, icon(Material.EMERALD, "§6✦ " + TextStyle.smallCapsVi("Cửa Hàng Tướng"),
                List.of(
                        "  §f" + TextStyle.smallCapsVi("Số dư") + ": §e" + String.format(Locale.ROOT, "%,d", (long) bal) + " Linh Thạch",
                        "  §fSắp xếp theo giá tăng dần · chỉ mua đầu tướng",
                        "  §fChi tiết từng chiêu xem tại §e/hero"
                )));

        for (int i = bounds[0]; i < bounds[1]; i++) {
            String hero = pool.get(i);
            int price = HeroCatalog.priceOf(hero);
            List<String> lore = buildHeroShopShortLore(hero);
            int slot = HERO_SLOTS[i - bounds[0]];
            base.buttonNoDebounce(menu, slot,
                    heroHead(hero, HeroCatalog.styledHeroName(hero), lore, HeroCatalog.isDetailedHero(hero)),
                    player -> {
                        plugin.adapter().playSound(player, "UI_BUTTON_CLICK", 1f, 1f);
                        openHeroPurchase(player, hero);
                    });
        }
        if (curPage > 0) {
            base.buttonNoDebounce(menu, PREV_SLOT, icon(Material.ARROW, "§e◀ Trang trước",
                    List.of("§fXem trang §e" + curPage + "§f/§e" + pages)), player -> openHeroShop(player, curPage - 1, roleIdx));
        }
        if (curPage + 1 < pages) {
            base.buttonNoDebounce(menu, NEXT_SLOT, icon(Material.ARROW, "§eTrang sau ▶",
                    List.of("§fXem trang §e" + (curPage + 2) + "§f/§e" + pages)), player -> openHeroShop(player, curPage + 1, roleIdx));
        }
        base.buttonNoDebounce(menu, FILTER_SLOT, icon(Material.HOPPER, "§bLọc vai trò: §f" + roleLabel(roleIdx),
                List.of("§fĐang hiện: §e" + pool.size() + " §ftướng",
                        LoreComposer.hint("Bấm để đổi", roleLabel(nextFilter(roleIdx))))),
                player -> openHeroShop(player, 0, nextFilter(roleIdx)));
        base.buttonNoDebounce(menu, BACK_SLOT, icon(Material.COMPASS, "§6Về Đại Sảnh",
                List.of("§fMở /tntd")), player -> { player.closeInventory(); player.performCommand("tntd"); });
        base.buttonNoDebounce(menu, SHOP_SLOT, icon(Material.PLAYER_HEAD, "§6Xem Tướng (/hero)",
                List.of("§fXem mô tả chi tiết 4 chiêu")), player -> openHeroSelect(player, 0, roleIdx));
        base.setCloseAt(menu, CLOSE_SLOT);
        plugin.menus().open(p, menu);
    }

    /** P46: Lore /heroshop ngắn gọn — CHỈ hiện tên 4 chiêu thức + giá Linh Thạch. */
    private List<String> buildHeroShopShortLore(String hero) {
        List<String> lore = new ArrayList<>();
        int price = HeroCatalog.priceOf(hero);
        String rar = HeroCatalog.rarityOf(hero);
        lore.add(LoreComposer.typeTag(HeroCatalog.roleOf(hero), HeroCatalog.rarityColor(rar))
                + " §8· " + HeroCatalog.rarityColor(rar) + HeroCatalog.rarityIcon(rar) + " " + HeroCatalog.rarityLabel(rar));
        lore.add(LoreComposer.section("Tên Chiêu Thức", "§8", "§6", 34));
        String[] skills = HeroCatalog.skillsOf(hero);
        if (skills != null) {
            for (int s = 0; s < skills.length; s++) {
                lore.add("  §e" + (s + 1) + ". §f" + skillLabel(skills[s]));
            }
        }
        lore.add(LoreComposer.divider("§8", 34));
        lore.add("  §f" + TextStyle.smallCapsVi("Giá mua") + ": §e" + String.format(Locale.ROOT, "%,d", price) + " Linh Thạch");
        lore.add("  §e▸ Chuột trái để mua đầu tướng");
        return lore;
    }

    /** P46: Lore /hero chi tiết — tên chiêu 1 dòng riêng, mô tả xuống dòng; tướng xịn mô tả đầy đặn hơn. */
    private List<String> buildHeroDetailLore(String hero, boolean owned, boolean selected) {
        List<String> lore = new ArrayList<>();
        String rar = HeroCatalog.rarityOf(hero);
        boolean detailed = HeroCatalog.isDetailedHero(hero);
        lore.add(LoreComposer.typeTag(HeroCatalog.roleOf(hero), HeroCatalog.rarityHexTag(rar))
                + " §8· " + HeroCatalog.rarityColor(rar) + HeroCatalog.rarityIcon(rar) + " " + HeroCatalog.rarityLabel(rar));
        lore.add("  §f" + TextStyle.smallCapsVi("Tộc gốc") + ": §d" + HeroCatalog.raceOf(hero));
        lore.add("  §f" + TextStyle.smallCapsVi("Giá tham khảo") + ": §e" + String.format(Locale.ROOT, "%,d", HeroCatalog.priceOf(hero)) + " Linh Thạch");
        lore.add(LoreComposer.section("Chi Tiết 4 Kỹ Năng", "§8", "§6", 34));
        String[] skills = HeroCatalog.skillsOf(hero);
        if (skills != null) {
            for (int s = 0; s < skills.length; s++) {
                String[] sp = lookupSkillDetail(skills[s]);
                lore.add("  §e" + (s + 1) + ". §f" + skillLabel(skills[s]));
                lore.add("    §b" + LoreComposer.highlightNumbers(sp[0], "§e"));
                if (!sp[1].isEmpty()) {
                    for (String w : LoreComposer.wrapWords("    §f" + sp[1], 15, 44)) lore.add(w);
                }
            }
        }
        lore.add(LoreComposer.divider("§8", 34));
        if (selected) {
            lore.add("  §a✔ Đang kích hoạt xuất chiến");
        } else if (owned) {
            lore.add("  §a✔ Đã sở hữu §8· §fMua đầu tại §e/heroshop");
        } else {
            lore.add("  §fGiá tham khảo tại §e/heroshop");
        }
        return lore;
    }

    private static String shortenDesc(String s, int maxWords) {
        String[] ws = s.trim().split("\\s+");
        if (ws.length <= maxWords) return s;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < maxWords; i++) {
            if (i > 0) sb.append(' ');
            sb.append(ws[i]);
        }
        return sb.toString() + "…";
    }

    public void openHeroPurchase(Player p, String hero) {
        MenuService.Menu menu = base.create("Mua Đầu Tướng · " + hero, SIZE, true);
        int price = HeroCatalog.priceOf(hero);
        menu.getInventory().setItem(22, heroHead(hero, HeroCatalog.styledHeroName(hero), buildHeroShopShortLore(hero), HeroCatalog.isDetailedHero(hero)));
        menu.getInventory().setItem(HEADER_SLOT, icon(Material.EMERALD,
                "§6Xác nhận mua Đầu Tướng", List.of(
                        "  §fTướng: §e" + hero,
                        "  §fGiá mua: §e" + String.format(Locale.ROOT, "%,d", price) + " Linh Thạch",
                        "  §fNhận vật phẩm Đầu Tướng vào túi đồ."
                )));
        base.buttonNoDebounce(menu, CONFIRM_SLOT, icon(Material.LIME_WOOL, "§aMua Đầu Tướng",
                List.of("  §fTrừ §e" + String.format(Locale.ROOT, "%,d", price) + " Linh Thạch",
                        "  §fChuột phải Đầu Tướng để kích hoạt")), player -> {
            player.closeInventory();
            RpgService.HeroPurchaseResult res = plugin.rpg().buyHero(player, hero);
            plugin.msg(player, (res.success ? "§a✔ " : "§c✖ ") + res.message);
            plugin.adapter().playSound(player, res.success ? "ENTITY_PLAYER_LEVELUP" : "ENTITY_VILLAGER_NO", 1f, 1f);
        });
        base.buttonNoDebounce(menu, CANCEL_SLOT, icon(Material.RED_WOOL, "§cHủy",
                List.of("§fQuay lại /heroshop")), player -> openHeroShop(player));
        base.setCloseAt(menu, CLOSE_SLOT);
        plugin.menus().open(p, menu);
    }

    /** P46: GUI xác nhận khi người chơi chuột phải Đầu Tướng vật lý trong túi đồ. */
    public void openTokenActivateConfirm(Player p, String hero) {
        MenuService.Menu menu = base.create("Kích Hoạt Tướng · " + hero, SIZE, true);
        RpgProfile pr = plugin.rpg().get(p);
        String oldHero = pr.hero == null || pr.hero.isEmpty() ? "Chưa có" : pr.hero;
        menu.getInventory().setItem(HEADER_SLOT, icon(Material.NETHER_STAR,
                "§6Kích Hoạt Đầu Tướng",
                List.of(
                        "  §fTướng mới: §a" + hero,
                        "  §fTướng hiện tại: §c" + oldHero,
                        "  §e⚠ Kích hoạt sẽ thay thế tướng cũ (giữ nguyên vũ khí cờ)!"
                )));
        menu.getInventory().setItem(22, heroHead(hero, HeroCatalog.styledHeroName(hero), buildHeroDetailLore(hero, false, false), HeroCatalog.isDetailedHero(hero)));
        base.buttonNoDebounce(menu, CONFIRM_SLOT, icon(Material.LIME_WOOL, "§aXác Nhận Kích Hoạt",
                List.of("  §fTiêu thụ 1 Đầu Tướng " + hero,
                        "  §fTướng cũ (" + oldHero + ") sẽ bị thay thế",
                        "  §fGán 4 kỹ năng vào phím tùy chỉnh")), player -> {
            player.closeInventory();
            RpgService.HeroChangeResult res = plugin.rpg().activateHeroFromToken(player, hero);
            plugin.msg(player, (res.success ? "§a✔ " : "§c✖ ") + res.message);
            plugin.adapter().playSound(player, res.success ? "ENTITY_PLAYER_LEVELUP" : "ENTITY_VILLAGER_NO", 1f, 1f);
        });
        base.buttonNoDebounce(menu, CANCEL_SLOT, icon(Material.RED_WOOL, "§cĐể Sau",
                List.of("§fGiữ lại Đầu Tướng (có thể bán tại /ah)")), Player::closeInventory);
        base.setCloseAt(menu, CLOSE_SLOT);
        plugin.menus().open(p, menu);
    }

    public void openConfirm(Player p, String hero) {
        openHeroPurchase(p, hero);
    }

    // ===================== CULTIVATION GUI (54 ô) =====================

    public void openCultivation(Player p) {
        MenuService.Menu menu = base.create("Tu Vi · Đột Phá", SIZE, true);
        RpgProfile pr = plugin.rpg().get(p);
        long req = pr.requiredXp();
        int percent = req <= 0 ? 100 : (int) Math.min(100, Math.round(pr.xp * 100.0 / req));
        int bars = (int) Math.round(percent / 10.0);

        menu.getInventory().setItem(HEADER_SLOT, icon(Material.EXPERIENCE_BOTTLE,
                "§6Cảnh giới: §f" + HeroCatalog.rankName(pr.rank) + " §8· §e" + pr.rank + "/15",
                List.of(LoreComposer.kv("Tướng", (pr.hero == null || pr.hero.isEmpty() ? "Chưa chọn" : pr.hero), "§f", "§e"),
                        LoreComposer.kv("Bước", pr.step() + "/135", "§f", "§b"),
                        LoreComposer.kv("Tu vi", pr.xp + " / " + req + " (" + percent + "%)", "§f", "§a"),
                        LoreComposer.progressBar(pr.step(), 135, 10, "§a", "§8"),
                        LoreComposer.kv("Thất bại", String.valueOf(pr.fails), "§f", "§c"))));

        int[] barSlots = {11, 12, 13, 14, 15, 20, 21, 22, 23, 24};
        for (int i = 0; i < barSlots.length; i++) {
            boolean on = i < bars;
            menu.getInventory().setItem(barSlots[i], icon(on ? Material.LIME_STAINED_GLASS_PANE : Material.GRAY_STAINED_GLASS_PANE,
                    "§fTiến độ §e" + (i + 1) * 10 + "%",
                    List.of(on ? "§aĐã đạt mốc này" : "§8Chưa tới mốc này")));
        }

        menu.getInventory().setItem(29, icon(Material.GOLD_INGOT, "§6Chi phí đột phá",
                List.of("§e" + ProgressionMath.breakthroughCost(pr.rank) + " Linh Thạch",
                        "§fÁp dụng khi đủ tầng §e9/9")));
        menu.getInventory().setItem(31, icon(Material.ENDER_EYE, "§6Tỉ lệ thành công",
                List.of("§a" + ProgressionMath.breakthroughChance(pr.rank, pr.fails) + "%",
                        "§fMỗi lần lỗi sẽ tăng tỉ lệ lần sau")));
        menu.getInventory().setItem(33, icon(Material.WRITABLE_BOOK, "§6Điều kiện (/dotpha)",
                List.of(pr.waitingBreakthrough() ? "§aĐã ở tầng 9/9" : "§fChưa tới tầng §e9/9",
                        pr.xp >= req ? "§aĐã đủ tu vi yêu cầu" : "§cCần thêm §e" + Math.max(0, req - pr.xp) + " §ctu vi",
                        "§fPhải đứng yên 3 giây khi đột phá",
                        "§fHao tổn 50% Máu & 50% Mana")));

        boolean can = pr.waitingBreakthrough() && pr.xp >= req;
        base.buttonNoDebounce(menu, 40, icon(can ? Material.NETHER_STAR : Material.BARRIER,
                "§6Đột Phá Cảnh Giới (/dotpha)",
                List.of(can ? "§a▸ Bấm để bắt đầu (đứng yên 3s)" : "§cChưa đủ điều kiện đột phá")), player -> {
            player.closeInventory();
            RpgService.BreakthroughResult res = plugin.rpg().breakthrough(player);
            plugin.msg(player, res.message);
        });

        base.buttonNoDebounce(menu, BACK_SLOT, icon(Material.COMPASS, "§6Về Đại Sảnh",
                List.of("§fMở /tntd")), player -> {
            player.closeInventory();
            player.performCommand("tntd");
        });
        base.setCloseAt(menu, CLOSE_SLOT);
        plugin.menus().open(p, menu);
    }

    // ===================== HELPERS =====================

    private static String[] lookupSkillDetail(String skillId) {
        String[] fb = {"--", ""};
        if (skillId == null || skillId.isBlank()) return fb;
        try {
            var ps = Bukkit.getPluginManager().getPlugin("PhongSkills");
            if (ps == null) return fb;
            Class<?> cls = ps.getClass().getClassLoader().loadClass("vn.tntd.skills.SkillSpecs");
            Object sp = cls.getMethod("byId", String.class).invoke(null, skillId);
            if (sp == null) return fb;
            Class<?> spCls = sp.getClass();
            int cd = spCls.getField("cooldownSec").getInt(sp);
            int mana = spCls.getField("mana").getInt(sp);
            double dmg = spCls.getField("dmgMult").getDouble(sp);
            String desc = (String) spCls.getField("description").get(sp);
            String dmgStr = dmg > 0 ? String.format(Locale.ROOT, "%.0f%% sát thương · ", dmg * 100.0) : "";
            return new String[]{dmgStr + cd + "s · " + mana + " Mana", desc == null ? "" : desc};
        } catch (Throwable ignored) {
            return fb;
        }
    }

    /** Gắn skin đầu riêng biệt cho từng tướng (đọc từ dataFolder/hero_skins.json). */
    public static ItemStack heroHead(String hero, String name, List<String> loreLines) {
        return heroHead(hero, name, loreLines, false);
    }

    public static ItemStack heroHead(String hero, String name, List<String> loreLines, boolean allowBold) {
        ItemStack it = new ItemStack(Material.PLAYER_HEAD);
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            meta.displayName(allowBold ? TextStyle.legacyAllowBold(name) : TextStyle.legacy(name));
            LoreComposer.apply(meta, loreLines, false);
            if (meta instanceof SkullMeta sm) {
                applyHeroSkullTexture(sm, hero);
            }
            it.setItemMeta(meta);
        }
        return it;
    }

    private static java.util.Map<String, String> cachedHeroTextures;

    public static void clearSkinCache() {
        cachedHeroTextures = null;
    }

    private static void applyHeroSkullTexture(SkullMeta sm, String hero) {
        try {
            if (cachedHeroTextures == null) {
                cachedHeroTextures = new java.util.HashMap<>();
                org.bukkit.plugin.Plugin pl = Bukkit.getPluginManager().getPlugin("PhongRpg");
                java.io.File f = pl != null
                        ? new java.io.File(pl.getDataFolder(), "hero_skins.json")
                        : new java.io.File("plugins/PhongRpg/hero_skins.json");
                if (f.isFile()) {
                    String json = java.nio.file.Files.readString(f.toPath(), java.nio.charset.StandardCharsets.UTF_8);
                    java.util.Map<String, String> parsed = new com.google.gson.Gson()
                            .fromJson(json, new com.google.gson.reflect.TypeToken<java.util.Map<String, String>>() {}.getType());
                    if (parsed != null) cachedHeroTextures.putAll(parsed);
                }
            }
            String tex = cachedHeroTextures.get(hero);
            if (tex == null || tex.isEmpty()) return;
            java.util.UUID id = java.util.UUID.nameUUIDFromBytes(("tntd_hero_" + hero).getBytes(java.nio.charset.StandardCharsets.UTF_8));
            Object profile;
            try {
                profile = Bukkit.class.getMethod("createProfile", java.util.UUID.class, String.class)
                        .invoke(null, id, "TNTDHero");
            } catch (Throwable t1) {
                profile = Bukkit.getServer().getClass().getMethod("createProfile", java.util.UUID.class, String.class)
                        .invoke(Bukkit.getServer(), id, "TNTDHero");
            }
            Class<?> ppCls = Class.forName("com.destroystokyo.paper.profile.ProfileProperty");
            Object prop = ppCls.getConstructor(String.class, String.class).newInstance("textures", tex);
            profile.getClass().getMethod("setProperty", ppCls).invoke(profile, prop);
            sm.getClass().getMethod("setPlayerProfile", Class.forName("com.destroystokyo.paper.profile.PlayerProfile"))
                    .invoke(sm, profile);
        } catch (Throwable t) {
            vn.aphongvn.phong.api.Diag.debug("RpgGui.applyHeroSkullTexture", t);
        }
    }

    static String skillLabel(String skillId) {
        return HeroCatalog.skillLabel(skillId);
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
