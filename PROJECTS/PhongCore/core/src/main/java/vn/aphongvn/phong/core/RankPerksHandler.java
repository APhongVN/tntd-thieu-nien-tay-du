package vn.aphongvn.phong.core;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import vn.aphongvn.phong.api.ItemCodec;
import vn.aphongvn.phong.api.LoreComposer;
import vn.aphongvn.phong.api.TextStyle;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * RankPerksHandler (P47): quyền lợi theo 15 cảnh giới tu tiên:
 *  - /thongbao, /kho, /kit, /fly (từ Thần Du bậc 6), /heal (bậc 8), /feed (bậc 9),
 *    /repair (bậc 12), /buff (bậc 13), /thebai (20 thẻ bài phúc lợi), /giatoc.
 */
public final class RankPerksHandler implements Listener {

    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final long EXTRA_DRAW_COST = 250L;
    private static final java.security.SecureRandom RNG = new java.security.SecureRandom();

    /** 20 Thẻ Bài Phúc Lợi — không đánh số, mỗi thẻ một phẩm chất & hiệu ứng màu nhấp nháy riêng. */
    public static final class CardDef {
        public final String id;
        public final String name;
        public final String rarity;
        public final String hex1;
        public final String hex2;
        public final String model;
        public final String desc;
        public final int weight;
        CardDef(String id, String name, String rarity, String hex1, String hex2, String model, String desc, int weight) {
            this.id = id; this.name = name; this.rarity = rarity; this.hex1 = hex1; this.hex2 = hex2;
            this.model = model; this.desc = desc; this.weight = weight;
        }
        public String styleName() {
            return TextStyle.blinkGradient(name, hex1, hex2);
        }
    }

    public static final CardDef[] CARDS = {
            new CardDef("linh_thach", "Lộc Linh Thạch", "PHAM", "#FDE68A", "#F59E0B", "card_linh_thach", "Nhận 150 – 800 Linh Thạch ngẫu nhiên.", 18),
            new CardDef("truong_tho", "Quả Trường Thọ", "PHAM", "#86EFAC", "#22C55E", "card_truong_tho", "Nhận 2 – 5 Táo Vàng phục hồi sinh lực.", 16),
            new CardDef("phuc_lanh", "Phúc Lành", "PHAM", "#BBF7D0", "#10B981", "card_phuc_lanh", "Nhận 300 Linh Thạch và 16 Bánh Mì.", 16),
            new CardDef("bao_ngoc", "Bảo Ngọc", "HIEM", "#7DD3FC", "#0284C7", "card_bao_ngoc", "Nhận 1 – 3 Kim Cương và 2 Ngọc Lục Bảo.", 12),
            new CardDef("tu_vi", "Linh Khí Tu Vi", "HIEM", "#C4B5FD", "#7C3AED", "card_tu_vi", "Nhận 200 – 600 XP Tu Vi và 4 Lọ Kinh Nghiệm.", 12),
            new CardDef("hoa_qua", "Tiên Đào Hoa Quả", "HIEM", "#FB923C", "#EA580C", "card_hoa_qua", "Nhận 1 Đào Tiên và 50% XP tu vi tăng thêm.", 10),
            new CardDef("long_cung", "Trân Châu Long Cung", "HIEM", "#67E8F9", "#0891B2", "card_long_cung", "Nhận 2 Trân Châu và 200 Linh Thạch.", 9),
            new CardDef("dia_phu", "Hồn Hỏa Địa Phủ", "TUYET", "#A78BFA", "#6D28D9", "card_dia_phu", "Nhận 2 Hồn Hỏa và hiệu ứng Kháng Lửa 60 giây.", 7),
            new CardDef("thien_dinh", "Tiên Ngọc Thiên Đình", "TUYET", "#FDE047", "#EAB308", "card_thien_dinh", "Nhận 1 Tiên Ngọc và 350 Linh Thạch.", 7),
            new CardDef("tay_thien", "Xá Lợi Tây Thiên", "TUYET", "#FDE68A", "#F472B6", "card_tay_thien", "Nhận 2 Xá Lợi và 400 XP Tu Vi.", 6),
            new CardDef("ngu_hanh", "Ngũ Hành Chân Khí", "TUYET", "#FCA5A5", "#EF4444", "card_ngu_hanh", "Nhận 2 Yêu Đan Đất và 250 Linh Thạch.", 6),
            new CardDef("tu_dao", "Ngộ Đạo", "TUYET", "#93C5FD", "#2563EB", "card_tu_dao", "Nhận 500 XP Tu Vi và hồi đầy Mana.", 6),
            new CardDef("tuyet_anh", "Tuyết Ảnh Hàn Băng", "TUYET", "#BAE6FD", "#38BDF8", "card_tuyet_anh", "Nhận 2 Hàn Băng Tinh Thể và hiệu ứng Kháng Băng.", 5),
            new CardDef("hoa_diem", "Hỏa Diệm Chân Hỏa", "BAO", "#FB7185", "#BE123C", "card_hoa_diem", "Nhận 2 Hồn Hỏa và hiệu ứng Sức Mạnh II 60 giây.", 4),
            new CardDef("dai_thanh", "Ấn Đại Thánh", "BAO", "#FACC15", "#F97316", "card_dai_thanh", "Mở 1 rương phúc lợi: 800 Linh Thạch + 2 Táo Vàng.", 4),
            new CardDef("ngoc_de", "Ấn Ngọc Đế", "BAO", "#FDE047", "#FEF08A", "card_ngoc_de", "Nhận 1.000 Linh Thạch và 600 XP Tu Vi.", 4),
            new CardDef("phat_quang", "Ấn Phật Quang", "BAO", "#FEF3C7", "#F59E0B", "card_phat_quang", "Nhận 2 Xá Lợi và hiệu ứng Hồi Phục II 60 giây.", 3),
            new CardDef("hac_de", "Ấn Hắc Đế", "BAO", "#94A3B8", "#EF4444", "card_hac_de", "Nhận 1 U Minh Thạch và 250 Linh Thạch.", 3),
            new CardDef("thanh_the", "Thẻ Sáng Thế", "THAN", "#FFD700", "#FFFFFF", "card_sang_the", "Vận may tối thượng: 1.500 Linh Thạch + 1 Yêu Đan.", 2),
            new CardDef("sang_the", "Hỷ Vận Sáng Thế", "THAN", "#FFFFFF", "#FFD700", "card_hy_van", "Nhận 2.000 Linh Thạch + 1 Chân Kinh Tàn Phiến.", 1)
    };

    private static final Map<String, CardDef> CARD_BY_ID = new LinkedHashMap<>();
    static { for (CardDef c : CARDS) CARD_BY_ID.put(c.id, c); }

    public static CardDef cardById(String id) {
        return id == null ? null : CARD_BY_ID.get(id.toLowerCase(Locale.ROOT));
    }

    private static final class VaultHolder implements InventoryHolder {
        final UUID owner;
        final int index;
        Inventory inv;
        VaultHolder(UUID owner, int index) { this.owner = owner; this.index = index; }
        @Override public Inventory getInventory() { return inv; }
    }

    private final PhongCore plugin;

    public RankPerksHandler(PhongCore plugin) {
        this.plugin = plugin;
    }

    public boolean handleThongBao(CommandSender sender, String[] args) {
        if (!sender.hasPermission("phong.admin") && !sender.isOp()
                && !(sender instanceof org.bukkit.command.ConsoleCommandSender)) {
            plugin.messages().send(sender, "no-permission");
            return true;
        }
        if (args == null || args.length == 0) {
            plugin.msg(sender, "§cDùng: /thongbao <nội dung thông báo>");
            return true;
        }
        String raw = String.join(" ", args);
        String clean = TextStyle.normalizeColorsKeepBold(raw);
        Bukkit.broadcast(TextStyle.legacyAllowBold("§a[§bTNTD§a] §e" + clean));
        plugin.getLogger().info("[TNTD] [THONGBAO] " + sender.getName() + ": " + clean);
        return true;
    }

    public boolean handlePv(CommandSender sender, String[] args) {
        if (!(sender instanceof Player p)) { plugin.messages().send(sender, "no-player"); return true; }
        int rank = Math.max(1, Math.min(RankCatalog.RANK_COUNT, plugin.rankOf(p)));
        int maxVault = RankCatalog.vaultLimit(rank);
        int idx = 1;
        if (args != null && args.length >= 1) {
            try { idx = Integer.parseInt(args[0]); }
            catch (NumberFormatException ex) {
                plugin.msg(p, "§cDùng: /kho <1-" + maxVault + "> §f(hiện mở §e" + maxVault + " §ftúi theo cảnh giới " + RankCatalog.realmName(rank) + ")");
                return true;
            }
        }
        if (idx < 1 || idx > maxVault) {
            plugin.msg(p, "§c✕ Cảnh giới " + RankCatalog.realmName(rank) + " chỉ mở tối đa §e" + maxVault + " §ctúi (/kho 1.." + maxVault + ").");
            plugin.msg(p, "§fMốc kho: Phàm Nhân §e1 §8· §fThần Du §e7 §8· §fNhập Thánh §e12 §8· §fĐạo Nguyên §e20 §8· §fSáng Thế §e50");
            return true;
        }
        VaultHolder vh = new VaultHolder(p.getUniqueId(), idx);
        Inventory inv = Bukkit.createInventory(vh, 54, TextStyle.legacy("§6Kho Cá Nhân #" + idx + " §8(§e/" + maxVault + "§8)"));
        vh.inv = inv;
        loadVault(p.getUniqueId(), idx, inv);
        p.openInventory(inv);
        return true;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onVaultClose(InventoryCloseEvent e) {
        if (e.getInventory().getHolder() instanceof VaultHolder vh) {
            saveVault(vh.owner, vh.index, e.getInventory());
        }
    }

    private void loadVault(UUID uid, int idx, Inventory inv) {
        try {
            String raw = plugin.database().get(uid, "pv_" + idx);
            if (raw == null || raw.isBlank()) return;
            String[] parts = raw.split("\\|", -1);
            for (int i = 0; i < Math.min(54, parts.length); i++) {
                if (parts[i].isEmpty()) continue;
                ItemStack it = ItemCodec.decode(parts[i]);
                if (it != null && !it.getType().isAir()) inv.setItem(i, it);
            }
        } catch (Throwable t) {
            plugin.getLogger().warning("Không tải được kho pv_" + idx + ": " + t.getMessage());
        }
    }

    private void saveVault(UUID uid, int idx, Inventory inv) {
        try {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 54; i++) {
                if (i > 0) sb.append('|');
                ItemStack it = inv.getItem(i);
                if (it != null && !it.getType().isAir()) {
                    String enc = ItemCodec.encode(it);
                    if (enc != null) sb.append(enc);
                }
            }
            plugin.database().put(uid, "pv_" + idx, sb.toString());
        } catch (Throwable t) {
            plugin.getLogger().warning("Không lưu được kho pv_" + idx + ": " + t.getMessage());
        }
    }

    public boolean handleKit(CommandSender sender) {
        if (!(sender instanceof Player p)) { plugin.messages().send(sender, "no-player"); return true; }
        int rank = Math.max(1, Math.min(RankCatalog.RANK_COUNT, plugin.rankOf(p)));
        String today = LocalDate.now(VN_ZONE).toString();
        String last = plugin.database().get(p.getUniqueId(), "kit_last_day");
        if (today.equals(last)) {
            plugin.msg(p, "§eHôm nay bạn đã nhận kit ngày rồi! Quay lại vào ngày mai nhé.");
            return true;
        }
        plugin.database().put(p.getUniqueId(), "kit_last_day", today);
        int lt = 150 + (rank - 1) * 100 + (rank >= 13 ? 500 : 0);
        int bread = 8 + Math.min(16, rank / 2);
        int gapple = Math.max(1, rank / 2);
        p.getInventory().addItem(new ItemStack(Material.BREAD, bread), new ItemStack(Material.GOLDEN_APPLE, gapple));
        if (plugin.economy() != null) plugin.economy().deposit(p.getUniqueId(), lt, "kit_rank_" + rank);
        plugin.msg(p, "§a✔ Đã nhận §eKit " + RankCatalog.realmName(rank) + "§a: +" + lt + " Linh Thạch · " + bread + " Bánh mì · " + gapple + " Táo vàng!");
        return true;
    }

    public boolean handleFly(CommandSender sender) {
        if (!(sender instanceof Player p)) { plugin.messages().send(sender, "no-player"); return true; }
        int rank = Math.max(1, Math.min(RankCatalog.RANK_COUNT, plugin.rankOf(p)));
        boolean isAdmin = p.hasPermission("phong.admin") || p.isOp();
        if (!isAdmin && rank < RankCatalog.FLY_UNLOCK_RANK) {
            plugin.msg(p, "§c✕ Lệnh /fly mở khóa từ cảnh giới §bThần Du §c(bậc " + RankCatalog.FLY_UNLOCK_RANK + "/" + RankCatalog.RANK_COUNT + "). Hiện tại: §e" + RankCatalog.realmName(rank));
            return true;
        }
        String wName = p.getWorld() == null ? "" : p.getWorld().getName().toLowerCase(Locale.ROOT);
        boolean isPvpArea = wName.contains("pvp") || wName.contains("arena") || wName.contains("bibao");
        if (!isAdmin && rank < RankCatalog.RANK_COUNT && isPvpArea) {
            plugin.msg(p, "§c✕ Chỉ cảnh giới §6Sáng Thế §c(bậc " + RankCatalog.RANK_COUNT + "/" + RankCatalog.RANK_COUNT + ") mới được bay trong khu PvP!");
            return true;
        }
        boolean next = !p.getAllowFlight();
        p.setAllowFlight(next);
        if (!next) p.setFlying(false);
        plugin.msg(p, next ? "§a✔ Đã BẬT chế độ bay." : "§e✔ Đã TẮT chế độ bay.");
        return true;
    }

    public boolean handleHeal(CommandSender sender) {
        if (!(sender instanceof Player p)) { plugin.messages().send(sender, "no-player"); return true; }
        int rank = Math.max(1, Math.min(RankCatalog.RANK_COUNT, plugin.rankOf(p)));
        if (!p.hasPermission("phong.admin") && !p.isOp() && rank < RankCatalog.HEAL_UNLOCK_RANK) {
            plugin.msg(p, "§c✕ Lệnh /heal mở khóa từ cảnh giới §eNhập Thánh §c(bậc " + RankCatalog.HEAL_UNLOCK_RANK + "/" + RankCatalog.RANK_COUNT + ").");
            return true;
        }
        double max = p.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH) != null
                ? p.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH).getValue() : 20.0;
        p.setHealth(Math.max(1.0, max));
        plugin.msg(p, "§a✔ Đã hồi đầy máu!");
        return true;
    }

    public boolean handleFeed(CommandSender sender) {
        if (!(sender instanceof Player p)) { plugin.messages().send(sender, "no-player"); return true; }
        int rank = Math.max(1, Math.min(RankCatalog.RANK_COUNT, plugin.rankOf(p)));
        if (!p.hasPermission("phong.admin") && !p.isOp() && rank < RankCatalog.FEED_UNLOCK_RANK) {
            plugin.msg(p, "§c✕ Lệnh /feed mở khóa từ cảnh giới §6Thánh Vương §c(bậc " + RankCatalog.FEED_UNLOCK_RANK + "/" + RankCatalog.RANK_COUNT + ").");
            return true;
        }
        p.setFoodLevel(20);
        p.setSaturation(20f);
        plugin.msg(p, "§a✔ Đã hồi đầy độ no!");
        return true;
    }

    /** P47: /repair — mở khóa từ Đế Tôn (bậc 12), sửa độ bền vật phẩm đang cầm. */
    public boolean handleRepair(CommandSender sender) {
        if (!(sender instanceof Player p)) { plugin.messages().send(sender, "no-player"); return true; }
        int rank = Math.max(1, Math.min(RankCatalog.RANK_COUNT, plugin.rankOf(p)));
        if (!p.hasPermission("phong.admin") && !p.isOp() && rank < RankCatalog.REPAIR_UNLOCK_RANK) {
            plugin.msg(p, "§c✕ Lệnh /repair mở khóa từ cảnh giới §eĐế Tôn §c(bậc " + RankCatalog.REPAIR_UNLOCK_RANK + "/" + RankCatalog.RANK_COUNT + ").");
            return true;
        }
        ItemStack hand = p.getInventory().getItemInMainHand();
        if (hand == null || hand.getType().isAir() || hand.getItemMeta() == null) {
            plugin.msg(p, "§cHãy cầm vật phẩm cần sửa trên tay.");
            return true;
        }
        var meta = hand.getItemMeta();
        if (meta != null) {
            try {
                if (meta instanceof org.bukkit.inventory.meta.Damageable dmg) dmg.setDamage(0);
            } catch (Throwable ignored) { }
            hand.setItemMeta(meta);
        }
        plugin.msg(p, "§a✔ Đã sửa chữa độ bền vật phẩm đang cầm.");
        return true;
    }

    /** P47: /buff — mở khóa từ Khai Thiên (bậc 13), ban phúc lực chiến đấu ngắn. */
    public boolean handleBuff(CommandSender sender) {
        if (!(sender instanceof Player p)) { plugin.messages().send(sender, "no-player"); return true; }
        int rank = Math.max(1, Math.min(RankCatalog.RANK_COUNT, plugin.rankOf(p)));
        if (!p.hasPermission("phong.admin") && !p.isOp() && rank < RankCatalog.BUFF_UNLOCK_RANK) {
            plugin.msg(p, "§c✕ Lệnh /buff mở khóa từ cảnh giới §6Khai Thiên §c(bậc " + RankCatalog.BUFF_UNLOCK_RANK + "/" + RankCatalog.RANK_COUNT + ").");
            return true;
        }
        p.addPotionEffect(new PotionEffect(PotionEffectType.getByName("INCREASE_DAMAGE") != null
                ? PotionEffectType.getByName("INCREASE_DAMAGE") : PotionEffectType.SPEED, 20 * 60, 0));
        p.addPotionEffect(new PotionEffect(PotionEffectType.getByName("DAMAGE_RESISTANCE") != null
                ? PotionEffectType.getByName("DAMAGE_RESISTANCE") : PotionEffectType.SPEED, 20 * 60, 0));
        plugin.msg(p, "§a✔ Đã ban phúc Sức Mạnh I & Kháng Lực I trong 60 giây.");
        return true;
    }

    public boolean handleTheBai(CommandSender sender, String[] args) {
        if (!(sender instanceof Player p)) { plugin.messages().send(sender, "no-player"); return true; }
        String today = LocalDate.now(VN_ZONE).toString();
        String lastFree = plugin.database().get(p.getUniqueId(), "thebai_free_day");
        boolean freeAvailable = !today.equals(lastFree);
        int totalDrawn = 0;
        try {
            String rawC = plugin.database().get(p.getUniqueId(), "thebai_count");
            if (rawC != null && !rawC.isBlank()) totalDrawn = Integer.parseInt(rawC.trim());
        } catch (Throwable ignored) { }

        if (args != null && args.length >= 1 && ("draw".equalsIgnoreCase(args[0]) || "free".equalsIgnoreCase(args[0]))) {
            performCardDraw(p, freeAvailable, today, totalDrawn);
            return true;
        }
        openTheBaiGui(p, freeAvailable, today, totalDrawn, 0);
        return true;
    }

    public static List<String> collectedCards(PhongCore plugin, UUID id) {
        if (plugin == null || plugin.database() == null || id == null) return new ArrayList<>();
        String raw = plugin.database().get(id, "thebai_cards");
        if (raw == null || raw.isBlank()) return new ArrayList<>();
        return new ArrayList<>(Arrays.asList(raw.split(",")));
    }

    private void recordCard(UUID id, String cardId) {
        List<String> cur = collectedCards(plugin, id);
        if (!cur.contains(cardId)) {
            cur.add(cardId);
            plugin.database().put(id, "thebai_cards", String.join(",", cur));
        }
    }

    private void openTheBaiGui(Player p, boolean freeAvailable, String today, int totalDrawn, int page) {
        vn.aphongvn.phong.core.gui.BaseScreen base = new vn.aphongvn.phong.core.gui.BaseScreen(plugin.menus());
        List<String> owned = collectedCards(plugin, p.getUniqueId());
        int pages = 2;
        int curPage = Math.max(0, Math.min(pages - 1, page));
        vn.aphongvn.phong.api.MenuService.Menu menu = base.create("Thẻ Bài Phúc Lợi (" + (curPage + 1) + "/2) · " + owned.size() + "/20", 54);
        List<String> info = List.of(
                vn.aphongvn.phong.api.LoreComposer.typeTag("phúc lợi", "#FACC15"),
                vn.aphongvn.phong.api.LoreComposer.divider("§8", 30),
                "§fLượt miễn phí hôm nay: " + (freeAvailable ? "§aCòn 1 lượt (reset 00:00)" : "§cĐã dùng hôm nay"),
                "§fLượt rút thêm: §e" + EXTRA_DRAW_COST + " Linh Thạch §f/ lượt",
                "§fBộ sưu tập: §b" + owned.size() + "§f/§e20 §fthẻ",
                "§fTổng thẻ đã rút: §e" + totalDrawn + " thẻ",
                vn.aphongvn.phong.api.LoreComposer.divider("§8", 30),
                "§fMỗi thẻ phẩm chất cao đều có hiệu ứng nhấp nháy riêng!"
        );
        menu.getInventory().setItem(4, makeGuiIcon(Material.NETHER_STAR, "§6✦ " + TextStyle.smallCapsVi("Bộ Sưu Tập Thẻ Bài"), info));

        // 10 thẻ mỗi trang, điền vào 2 hàng 10..16, 19..25 (7+7 tương ứng) — dùng lưới 5x2 = 10 ô
        int[] slots = {10, 11, 12, 13, 14, 19, 20, 21, 22, 23};
        int start = curPage * 10;
        for (int k = 0; k < 10 && start + k < CARDS.length; k++) {
            CardDef c = CARDS[start + k];
            boolean has = owned.contains(c.id);
            List<String> lore = new ArrayList<>();
            lore.add("§8[" + TextStyle.hexTag(c.hex1) + TextStyle.smallCapsVi(c.rarity) + "§8]");
            lore.add(vn.aphongvn.phong.api.LoreComposer.divider("§8", 26));
            lore.add("§f" + c.desc);
            lore.add("§fTỉ lệ: §e" + c.weight + "%");
            lore.add(has ? "§a✔ Đã thu thập" : "§7○ Chưa thu thập — rút tại /thebai");
            ItemStack it = makeGuiIcon(Material.PAPER, c.styleName(), lore);
            vn.aphongvn.phong.api.ItemModelUtil.apply(it, c.model);
            menu.getInventory().setItem(slots[k], it);
        }
        base.buttonNoDebounce(menu, 45, makeGuiIcon(Material.ARROW, "§e◀ Trang trước", List.of("§fThẻ 1 – 10")), player -> openTheBaiGui(player, freeAvailable, today, totalDrawn, 0));
        base.buttonNoDebounce(menu, 46, makeGuiIcon(Material.ARROW, "§eTrang sau ▶", List.of("§fThẻ 11 – 20")), player -> openTheBaiGui(player, freeAvailable, today, totalDrawn, 1));

        ItemStack freeBtn = makeGuiIcon(freeAvailable ? Material.LIME_CONCRETE : Material.GRAY_DYE,
                freeAvailable ? "§a✦ Rút Miễn Phí (1/1)" : "§cĐã Dùng Lượt Miễn Phí",
                List.of(freeAvailable ? "§fBấm để rút 1 thẻ ngẫu nhiên miễn phí!" : "§fQuay lại sau §e00:00 §fđêm (giờ Việt Nam)."));
        base.buttonNoDebounce(menu, 39, freeBtn, player -> {
            player.closeInventory();
            performCardDraw(player, freeAvailable, today, totalDrawn);
        });

        ItemStack paidBtn = makeGuiIcon(Material.GOLD_BLOCK, "§e✦ Rút Thêm (" + EXTRA_DRAW_COST + " Linh Thạch)",
                List.of("§fTrả §e" + EXTRA_DRAW_COST + " Linh Thạch §fđể rút ngay 1 thẻ mới.",
                        "§fKhông giới hạn số lượt rút mỗi ngày!"));
        base.buttonNoDebounce(menu, 41, paidBtn, player -> {
            player.closeInventory();
            performCardDraw(player, false, today, totalDrawn);
        });

        base.setCloseAt(menu, 53);
        plugin.menus().open(p, menu);
    }

    private CardDef rollCard() {
        int total = 0;
        for (CardDef c : CARDS) total += c.weight;
        int r = RNG.nextInt(Math.max(1, total));
        int acc = 0;
        for (CardDef c : CARDS) {
            acc += c.weight;
            if (r < acc) return c;
        }
        return CARDS[0];
    }

    private void performCardDraw(Player p, boolean useFree, String today, int totalDrawn) {
        if (useFree) {
            plugin.database().put(p.getUniqueId(), "thebai_free_day", today);
        } else {
            if (plugin.economy() == null || !plugin.economy().isVaultAvailable()) {
                plugin.msg(p, "§cKinh tế chưa sẵn sàng.");
                return;
            }
            var pay = plugin.economy().withdraw(p.getUniqueId(), EXTRA_DRAW_COST, "thebai_draw");
            if (!pay.isSuccess()) {
                plugin.msg(p, "§cKhông đủ §e" + EXTRA_DRAW_COST + " Linh Thạch §cđể rút thẻ bài!");
                return;
            }
        }
        int nextCount = totalDrawn + 1;
        plugin.database().put(p.getUniqueId(), "thebai_count", String.valueOf(nextCount));
        CardDef c = rollCard();
        recordCard(p.getUniqueId(), c.id);
        String rewardMsg;
        int extraXp = 0;
        switch (c.id) {
            case "linh_thach": {
                int lt = 150 + RNG.nextInt(651);
                if (plugin.economy() != null) plugin.economy().deposit(p.getUniqueId(), lt, "thebai_reward");
                rewardMsg = "§a+" + lt + " Linh Thạch";
                break;
            }
            case "truong_tho": {
                int ga = 2 + RNG.nextInt(4);
                p.getInventory().addItem(new ItemStack(Material.GOLDEN_APPLE, ga));
                rewardMsg = "§e" + ga + " Táo Vàng";
                break;
            }
            case "phuc_lanh": {
                if (plugin.economy() != null) plugin.economy().deposit(p.getUniqueId(), 300, "thebai_reward");
                p.getInventory().addItem(new ItemStack(Material.BREAD, 16));
                rewardMsg = "§a+300 Linh Thạch & 16 Bánh Mì";
                break;
            }
            case "bao_ngoc": {
                int dia = 1 + RNG.nextInt(3);
                p.getInventory().addItem(new ItemStack(Material.DIAMOND, dia), new ItemStack(Material.EMERALD, 2));
                rewardMsg = "§b" + dia + " Kim Cương & 2 Ngọc Lục Bảo";
                break;
            }
            case "tu_vi": {
                extraXp = 200 + RNG.nextInt(401);
                p.getInventory().addItem(new ItemStack(Material.EXPERIENCE_BOTTLE, 4));
                rewardMsg = "§d+" + extraXp + " XP Tu Vi & 4 Lọ Kinh Nghiệm";
                break;
            }
            case "hoa_qua": {
                p.getInventory().addItem(new ItemStack(Material.GOLDEN_APPLE, 2));
                extraXp = 150;
                if (plugin.economy() != null) plugin.economy().deposit(p.getUniqueId(), 120, "thebai_reward");
                rewardMsg = "§62 Táo Vàng & +150 XP";
                break;
            }
            case "long_cung": {
                if (plugin.economy() != null) plugin.economy().deposit(p.getUniqueId(), 200, "thebai_reward");
                p.getInventory().addItem(new ItemStack(Material.PRISMARINE_SHARD, 2));
                rewardMsg = "§b2 Trân Châu (PRISMARINE) & +200 Linh Thạch";
                break;
            }
            case "dia_phu": {
                p.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 20 * 60, 0));
                if (plugin.economy() != null) plugin.economy().deposit(p.getUniqueId(), 200, "thebai_reward");
                rewardMsg = "§5Kháng Lửa 60s & +200 Linh Thạch";
                break;
            }
            case "thien_dinh": {
                if (plugin.economy() != null) plugin.economy().deposit(p.getUniqueId(), 350, "thebai_reward");
                p.getInventory().addItem(new ItemStack(Material.GOLD_INGOT, 2));
                rewardMsg = "§6+350 Linh Thạch & 2 Thỏi Vàng";
                break;
            }
            case "tay_thien": {
                extraXp = 400;
                p.getInventory().addItem(new ItemStack(Material.GLOWSTONE_DUST, 2));
                rewardMsg = "§e+400 XP & 2 Bột Ánh Sáng";
                break;
            }
            case "ngu_hanh": {
                if (plugin.economy() != null) plugin.economy().deposit(p.getUniqueId(), 250, "thebai_reward");
                p.getInventory().addItem(new ItemStack(Material.PRISMARINE_CRYSTALS, 2));
                rewardMsg = "§d2 Mảnh Thạch Anh & +250 Linh Thạch";
                break;
            }
            case "tu_dao": {
                extraXp = 500;
                try {
                    var ps = Bukkit.getPluginManager().getPlugin("PhongSkills");
                    if (ps != null) {
                        Object m = ps.getClass().getMethod("mana").invoke(ps);
                        if (m != null) m.getClass().getMethod("reset", Player.class).invoke(m, p);
                    }
                } catch (Throwable ignored) { }
                rewardMsg = "§b+500 XP & hồi đầy Mana";
                break;
            }
            case "tuyet_anh": {
                p.addPotionEffect(new PotionEffect(PotionEffectType.getByName("DAMAGE_RESISTANCE") != null
                        ? PotionEffectType.getByName("DAMAGE_RESISTANCE") : PotionEffectType.SPEED, 20 * 45, 0));
                if (plugin.economy() != null) plugin.economy().deposit(p.getUniqueId(), 200, "thebai_reward");
                rewardMsg = "§bKháng Lực I 45s & +200 Linh Thạch";
                break;
            }
            case "hoa_diem": {
                p.addPotionEffect(new PotionEffect(PotionEffectType.getByName("INCREASE_DAMAGE") != null
                        ? PotionEffectType.getByName("INCREASE_DAMAGE") : PotionEffectType.SPEED, 20 * 60, 1));
                if (plugin.economy() != null) plugin.economy().deposit(p.getUniqueId(), 300, "thebai_reward");
                rewardMsg = "§cSức Mạnh II 60s & +300 Linh Thạch";
                break;
            }
            case "dai_thanh": {
                if (plugin.economy() != null) plugin.economy().deposit(p.getUniqueId(), 800, "thebai_reward");
                p.getInventory().addItem(new ItemStack(Material.GOLDEN_APPLE, 2));
                rewardMsg = "§6+800 Linh Thạch & 2 Táo Vàng";
                break;
            }
            case "ngoc_de": {
                if (plugin.economy() != null) plugin.economy().deposit(p.getUniqueId(), 1000, "thebai_reward");
                extraXp = 600;
                rewardMsg = "§e+1.000 Linh Thạch & +600 XP";
                break;
            }
            case "phat_quang": {
                p.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 20 * 60, 1));
                p.getInventory().addItem(new ItemStack(Material.GOLD_INGOT, 2));
                rewardMsg = "§6Hồi Phục II 60s & 2 Thỏi Vàng";
                break;
            }
            case "hac_de": {
                if (plugin.economy() != null) plugin.economy().deposit(p.getUniqueId(), 250, "thebai_reward");
                p.getInventory().addItem(new ItemStack(Material.OBSIDIAN, 4));
                rewardMsg = "§8+250 Linh Thạch & 4 Hắc Diện Thạch";
                break;
            }
            case "thanh_the": {
                if (plugin.economy() != null) plugin.economy().deposit(p.getUniqueId(), 1500, "thebai_reward");
                p.getInventory().addItem(new ItemStack(Material.MAGMA_CREAM, 1));
                rewardMsg = "§6+1.500 Linh Thạch & 1 Yêu Đan";
                break;
            }
            case "sang_the": {
                if (plugin.economy() != null) plugin.economy().deposit(p.getUniqueId(), 2000, "thebai_reward");
                p.getInventory().addItem(new ItemStack(Material.PAPER, 1));
                extraXp = 1000;
                rewardMsg = "§e+2.000 Linh Thạch, +1.000 XP & 1 Chân Kinh";
                break;
            }
            default: {
                if (plugin.economy() != null) plugin.economy().deposit(p.getUniqueId(), 250, "thebai_reward");
                rewardMsg = "§a+250 Linh Thạch";
            }
        }
        if (extraXp > 0) {
            try {
                var rpg = Bukkit.getPluginManager().getPlugin("PhongRpg");
                if (rpg != null) rpg.getClass().getMethod("awardExternalXp", Player.class, int.class, String.class)
                        .invoke(rpg, p, extraXp, "thebai_card");
            } catch (Throwable ignored) { }
        }
        plugin.adapter().playSound(p, "ENTITY_PLAYER_LEVELUP", 1.0f, 1.3f);
        plugin.msg(p, (useFree ? "§a(Miễn phí) " : "§e(Trả phí) ") + "§fThẻ " + c.styleName() + "§f: " + rewardMsg);
        if (plugin.sidebar() != null) plugin.sidebar().refresh(p);
    }

    private static ItemStack makeGuiIcon(Material mat, String name, List<String> loreLines) {
        ItemStack it = new ItemStack(mat);
        var meta = it.getItemMeta();
        if (meta != null) {
            meta.displayName(TextStyle.legacyAllowBold(name));
            LoreComposer.apply(meta, loreLines, true);
            it.setItemMeta(meta);
        }
        return it;
    }

    public boolean handleGiaToc(CommandSender sender, String[] args) {
        if (!(sender instanceof Player p)) { plugin.messages().send(sender, "no-player"); return true; }
        String uid = p.getUniqueId().toString();
        String cur = plugin.getConfig().getString("clans.members." + uid, "");
        if (args == null || args.length == 0 || "info".equalsIgnoreCase(args[0])) {
            plugin.msg(p, "§fGia tộc hiện tại: " + (cur.isBlank() ? "§fChưa gia nhập" : "§b" + cur));
            plugin.msg(p, "§fDùng: §e/giatoc create <tên> §8| §e/giatoc join <tên> §8| §e/giatoc leave §8| §e/giatoc list");
            return true;
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        if ("list".equals(sub)) {
            var sec = plugin.getConfig().getConfigurationSection("clans.list");
            if (sec == null || sec.getKeys(false).isEmpty()) {
                plugin.msg(p, "§fChưa có gia tộc nào được lập. Dùng §e/giatoc create <tên>");
                return true;
            }
            List<String> names = new ArrayList<>();
            for (String k : sec.getKeys(false)) names.add(sec.getString(k, k));
            plugin.msg(p, "§fDanh sách gia tộc (" + names.size() + "): §b" + String.join("§8, §b", names));
            return true;
        }
        if ("leave".equals(sub)) {
            plugin.getConfig().set("clans.members." + uid, null);
            plugin.saveConfig();
            if (plugin.sidebar() != null) plugin.sidebar().refresh(p);
            plugin.msg(p, "§eĐã rời gia tộc.");
            return true;
        }
        if ("create".equals(sub) || "join".equals(sub)) {
            if (args.length < 2) { plugin.msg(p, "§cDùng: /giatoc " + sub + " <tên 2-12 ký tự>"); return true; }
            String name = args[1].replaceAll("[^\\p{L}\\p{N}_-]", "");
            if (name.length() < 2 || name.length() > 12) {
                plugin.msg(p, "§cTên gia tộc phải từ 2 đến 12 ký tự (chữ/số).");
                return true;
            }
            if ("create".equals(sub)) {
                plugin.getConfig().set("clans.list." + name.toLowerCase(Locale.ROOT), name);
            } else {
                String exists = plugin.getConfig().getString("clans.list." + name.toLowerCase(Locale.ROOT), "");
                if (exists.isEmpty()) {
                    plugin.msg(p, "§cKhông tìm thấy gia tộc: " + name + " §f(dùng /giatoc create " + name + ").");
                    return true;
                }
                name = exists;
            }
            plugin.getConfig().set("clans.members." + uid, name);
            plugin.saveConfig();
            if (plugin.sidebar() != null) plugin.sidebar().refresh(p);
            plugin.msg(p, "§a✔ Gia tộc hiện tại của bạn: §b" + name + " §f(đã đồng bộ lên Sidebar!).");
            return true;
        }
        plugin.msg(p, "§fDùng: §e/giatoc create <tên> §8| §e/giatoc join <tên> §8| §e/giatoc leave §8| §e/giatoc list §8| §e/giatoc info");
        return true;
    }
}
