package vn.tntd.craft;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import vn.aphongvn.phong.api.EconomyService;
import vn.aphongvn.phong.api.TextStyle;
import vn.aphongvn.phong.core.PhongCore;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * CraftService — chế tạo 3 tầng (CraftCatalog) + công thức YAML legacy + cường hóa +0..+12.
 * Máy chủ kiểm lại toàn bộ nguyên liệu (gộp Túi + Kho) tại thời điểm click (không tin client);
 * tiêu hao Kho trước rồi tới Túi, all-or-nothing; chống spam click bằng khóa.
 */
public final class CraftService implements Listener {

    public static final class Recipe {
        public String id;
        public String result;
        public String resultName;
        public Map<String, Integer> materials = new LinkedHashMap<>();
    }

    private final PhongCraftPlugin plugin;
    private final PhongCore core;
    private final CraftWarehouse warehouse;
    private final Map<UUID, Long> clickGuard = new ConcurrentHashMap<>();
    private List<Recipe> recipes = new ArrayList<>();
    /** Khóa cường hóa theo từng người chơi (IDEA-0057) — không còn biến toàn cục enhancing. */
    private final java.util.Set<UUID> enhancingPlayers = ConcurrentHashMap.newKeySet();

    public CraftService(PhongCraftPlugin plugin, PhongCore core) {
        this.plugin = plugin;
        this.core = core;
        this.warehouse = new CraftWarehouse(core);
    }

    public CraftWarehouse warehouse() { return warehouse; }

    public void reloadRecipes() {
        List<Recipe> list = new ArrayList<>();
        List<Map<?, ?>> raw = plugin.getConfig().getMapList("recipes");
        for (Map<?, ?> m : raw) {
            Recipe r = new Recipe();
            r.id = String.valueOf(m.get("id"));
            r.result = String.valueOf(m.get("result"));
            Object rn = m.get("result-name");
            r.resultName = rn == null ? CraftItems.displayNameOf(r.result) : String.valueOf(rn);
            Object mats = m.get("materials");
            if (mats instanceof Map<?, ?> mm) {
                for (Map.Entry<?, ?> e : mm.entrySet()) {
                    r.materials.put(String.valueOf(e.getKey()), ((Number) e.getValue()).intValue());
                }
            }
            list.add(r);
        }
        // Nếu config trống, thêm công thức mặc định để GUI có nội dung
        if (list.isEmpty()) {
            Recipe r = new Recipe();
            r.id = "tinh_dan"; r.result = "YeuDan"; r.resultName = "Tinh Đan";
            r.materials.put("DaoTien", 3); r.materials.put("LinhTuyen", 2);
            list.add(r);
        }
        recipes = list;
    }

    public List<Recipe> recipes() { return recipes; }

    // ===================== GUI (CraftStationGui 3 tầng 54 ô) =====================

    public void openCraft(Player p) {
        plugin.stationGui().openTab(p, CraftStationGui.TAB_ISLANDS);
    }

    public void openEnhance(Player p) {
        plugin.stationGui().openTab(p, CraftStationGui.TAB_ENHANCE);
    }

    // ===================== ĐẾM / TRỪ NGUYÊN LIỆU =====================

    /** Đếm nguyên liệu trong túi (hỗ trợ cả mã custom PDC và VN:<MATERIAL>). */
    public int countBag(Player p, String matId) {
        if (p == null || matId == null) return 0;
        if (matId.startsWith("VN:")) {
            Material m = CraftItems.vanillaMaterial(matId.substring(3));
            int n = 0;
            for (ItemStack it : p.getInventory().getContents()) {
                if (it != null && it.getType() == m && (it.getItemMeta() == null || it.getItemMeta().getPersistentDataContainer().isEmpty())) {
                    n += it.getAmount();
                }
            }
            return n;
        }
        int n = 0;
        for (ItemStack it : p.getInventory().getContents()) {
            if (it == null) continue;
            String id = CraftItems.pdcId(plugin, it);
            if (matId.equals(id)) n += it.getAmount();
        }
        return n;
    }

    public int countWarehouse(UUID uuid, String matId) {
        return warehouse.count(uuid, matId);
    }

    public int countTotal(Player p, String matId) {
        return Counts.total(countBag(p, matId), countWarehouse(p.getUniqueId(), matId));
    }

    /** Bản đồ số lượng hiện có trong túi của toàn bộ nguyên liệu thuộc danh mục craft. */
    public Map<String, Integer> bagMap(Player p) {
        Map<String, Integer> out = new LinkedHashMap<>();
        if (p == null) return out;
        for (ItemStack it : p.getInventory().getContents()) {
            if (it == null || it.getType().isAir()) continue;
            String id = CraftItems.pdcId(plugin, it);
            if (id != null) {
                out.merge(id, it.getAmount(), Integer::sum);
            } else if (it.getItemMeta() == null || it.getItemMeta().getPersistentDataContainer().isEmpty()) {
                out.merge("VN:" + it.getType().name(), it.getAmount(), Integer::sum);
            }
        }
        return out;
    }

    private boolean removeFromBag(Player p, String matId, int need) {
        if (need <= 0) return true;
        if (matId.startsWith("VN:")) {
            Material m = CraftItems.vanillaMaterial(matId.substring(3));
            int left = need;
            ItemStack[] contents = p.getInventory().getContents();
            for (int i = 0; i < contents.length && left > 0; i++) {
                ItemStack it = contents[i];
                if (it == null || it.getType() != m) continue;
                if (it.getItemMeta() != null && !it.getItemMeta().getPersistentDataContainer().isEmpty()) continue;
                int take = Math.min(left, it.getAmount());
                if (take >= it.getAmount()) p.getInventory().setItem(i, null);
                else { it.setAmount(it.getAmount() - take); p.getInventory().setItem(i, it); }
                left -= take;
            }
            return left == 0;
        }
        int left = need;
        ItemStack[] contents = p.getInventory().getContents();
        for (int i = 0; i < contents.length && left > 0; i++) {
            ItemStack it = contents[i];
            if (it == null) continue;
            if (!matId.equals(CraftItems.pdcId(plugin, it))) continue;
            int take = Math.min(left, it.getAmount());
            if (take >= it.getAmount()) p.getInventory().setItem(i, null);
            else { it.setAmount(it.getAmount() - take); p.getInventory().setItem(i, it); }
            left -= take;
        }
        return left == 0;
    }

    /**
     * Tiêu hao all-or-nothing: kiểm tổng Túi + Kho đủ toàn bộ trước;
     * sau đó lấy từ Kho trước rồi tới Túi (không bao giờ trừ dở dang khi thiếu 1 loại).
     */
    public boolean consumeAll(Player p, Map<String, Integer> need) {
        if (p == null || need == null || need.isEmpty()) return false;
        Map<String, Integer> bag = bagMap(p);
        Map<String, Integer> wh = warehouse.all(p.getUniqueId());
        if (!CraftMath.canCraft(bag, wh, need)) return false;
        for (Map.Entry<String, Integer> e : need.entrySet()) {
            String id = e.getKey();
            int amount = e.getValue();
            int fromWh = warehouse.remove(p.getUniqueId(), id, amount);
            int remain = amount - fromWh;
            if (remain > 0) removeFromBag(p, id, remain);
        }
        return true;
    }

    /** Chế tạo mục trong CraftCatalog (Gate B: 42 món 5 đảo / Tổng hợp / Sự kiện). */
    public String craftCatalogItem(Player p, String itemId) {
        if (!acquireGuard(p)) return "§cVui lòng chờ một chút.";
        CraftCatalog.ItemDef def = CraftCatalog.find(itemId);
        if (def == null) return "§cVật phẩm chế tạo không tồn tại.";
        if (!consumeAll(p, def.materials)) {
            plugin.adapter().playSound(p, "ENTITY_VILLAGER_NO", 1f, 1f);
            return "§cThiếu nguyên liệu để chế tạo " + def.name + ".";
        }
        giveOrMail(p, CraftItems.makeCrafted(plugin, def, 1));
        plugin.adapter().playSound(p, "BLOCK_ANVIL_USE", 1f, 1.2f);
        spawnCraftParticles(p);
        return "§aĐã chế tạo " + def.rarity.icon() + " " + def.name + ".";
    }

    /** Chế tạo theo mã công thức (nhận cả id Catalog lẫn id YAML legacy). Fail-closed với nguồn Túi + Kho. */
    public String craft(Player p, String recipeId) {
        if (CraftCatalog.find(recipeId) != null) return craftCatalogItem(p, recipeId);
        if (!acquireGuard(p)) return "§cVui lòng chờ một chút.";
        Recipe r = null;
        for (Recipe x : recipes) if (x.id.equals(recipeId)) { r = x; break; }
        if (r == null) return "§cCông thức không tồn tại.";
        if (!consumeAll(p, r.materials)) {
            plugin.adapter().playSound(p, "ENTITY_VILLAGER_NO", 1f, 1f);
            return "§cThiếu nguyên liệu để chế tạo " + r.resultName + ".";
        }
        if ("XpPill".equals(r.result)) {
            giveOrMail(p, plugin.materials().makeXpPill());
        } else {
            giveOrMail(p, CraftItems.makeMaterial(plugin, r.result, 1));
        }
        plugin.adapter().playSound(p, "BLOCK_ANVIL_USE", 1f, 1.2f);
        spawnCraftParticles(p);
        return "§aĐã chế tạo " + r.resultName + ".";
    }

    /** Phân rã trang bị PhongCraft đang cầm → hoàn lại 1/3 nguyên liệu (tối thiểu 1 loại đầu) vào Kho. */
    public String salvageHeld(Player p) {
        if (!acquireGuard(p)) return "§cVui lòng chờ một chút.";
        ItemStack held = p.getInventory().getItemInMainHand();
        if (held == null || held.getType().isAir()) return "§cHãy cầm trang bị chế tạo muốn phân rã.";
        String id = CraftItems.pdcId(plugin, held);
        if (id == null || id.startsWith("weapon_")) return "§cChỉ phân rã được trang bị chế tạo từ Xưởng.";
        CraftCatalog.ItemDef def = CraftCatalog.find(id);
        if (def == null || def.materials.isEmpty()) return "§cVật phẩm này không thể phân rã.";
        int refunded = 0;
        for (Map.Entry<String, Integer> e : def.materials.entrySet()) {
            int back = Math.max(1, e.getValue() / 3);
            warehouse.add(p.getUniqueId(), e.getKey(), back);
            refunded += back;
        }
        p.getInventory().setItemInMainHand(null);
        plugin.adapter().playSound(p, "BLOCK_GRINDSTONE_USE", 1f, 1.1f);
        return "§aĐã phân rã " + def.name + " → hoàn " + refunded + " nguyên liệu vào Kho.";
    }

    private void spawnCraftParticles(Player p) {
        try {
            Location c = p.getLocation().add(0, 1.1, 0);
            for (int i = 0; i < 16; i++) {
                double a = Math.PI * 2 * i / 16;
                Location pt = c.clone().add(Math.cos(a) * 0.7, 0, Math.sin(a) * 0.7);
                for (Player v : c.getWorld().getPlayers()) {
                    if (v.getLocation().distanceSquared(c) <= 32 * 32) {
                        plugin.adapter().spawnParticle(v, pt, "ENCHANT", 1, 0, 0, 0, 0);
                    }
                }
            }
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongCraft/src/main/java/vn/tntd/craft/CraftService.java", ignored); }
    }

    private void giveOrMail(Player p, ItemStack item) {
        var left = p.getInventory().addItem(item);
        if (!left.isEmpty()) {
            for (ItemStack rest : left.values()) plugin.mailTo(p.getUniqueId(), rest, 0, "Chế tạo tràn túi");
        }
    }

    private boolean acquireGuard(Player p) {
        long now = System.currentTimeMillis();
        Long last = clickGuard.get(p.getUniqueId());
        if (last != null && now - last < 400L) return false;
        clickGuard.put(p.getUniqueId(), now);
        return true;
    }

    /** Cường hóa tại thời điểm click: kiểm lại vũ khí đang cầm, trừ tiền qua EconomyService, không phá hủy. */
    public String enhance(Player p) {
        UUID puid = p.getUniqueId();
        if (!enhancingPlayers.add(puid)) return "§cĐang xử lý.";
        if (!acquireGuard(p)) { enhancingPlayers.remove(puid); return "§cVui lòng chờ một chút."; }
        try {
            ItemStack held = p.getInventory().getItemInMainHand();
            if (!CraftItems.isEnhanceable(plugin, held)) {
                plugin.adapter().playSound(p, "ENTITY_VILLAGER_NO", 1f, 1f);
                return "§cHãy cầm vũ khí PhongCraft (có PDC) để cường hóa.";
            }
            int level = CraftItems.enhanceLevel(plugin, held);
            int fails = CraftItems.enhanceFails(plugin, held);
            int pity = CraftItems.enhancePity(plugin, held);
            if (!EnhanceMath.canEnhanceFurther(level)) return "§cĐã đạt cấp tối đa +12.";
            int cost = EnhanceMath.cost(level);
            try {
                if (core != null && core.sects() != null) {
                    cost = (int) Math.max(1L, Math.round(cost * core.sects().feeDiscount(p)));
                }
            } catch (Throwable ignored) { }
            // Fail-closed: chỉ cho phép khi Vault sẵn sàng (0 mất đồ/tiền)
            if (!CraftLogic.canStartEnhanceAction(core.economy() != null && core.economy().isVaultAvailable(), true, true)) {
                return "§cKinh tế (Vault) chưa sẵn sàng — chưa trừ bất kỳ nguyên liệu hay tiền nào.";
            }
            var pay = core.economy().withdraw(p.getUniqueId(), cost, "cuonghoa_lv" + level);
            if (!pay.isSuccess()) {
                plugin.adapter().playSound(p, "ENTITY_VILLAGER_NO", 1f, 1f);
                return "§cKhông đủ " + cost + " Linh Thạch để cường hóa.";
            }
            boolean hasWard = held.getItemMeta() != null && held.getItemMeta().getPersistentDataContainer()
                    .has(new NamespacedKey("tntd", "enh_ward"), PersistentDataType.BYTE);
            // Pity + Bùa Hộ Khí (IDEA-0643): tỉ lệ thực tế có tính pity; thất bại tăng pity; thành công reset
            double chance = EnhancePityLogic.effectiveChance(level, fails, pity);
            notifyEconomySink("craft", cost);
            try {
                Location c = p.getLocation().add(0, 1.0, 0);
                for (Player v : c.getWorld().getPlayers()) {
                    if (v.getLocation().distanceSquared(c) <= 32 * 32) {
                        plugin.adapter().spawnParticle(v, c, "CRIT", 14, 0.6, 0.7, 0.6, 0.1);
                    }
                }
            } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongCraft/src/main/java/vn/tntd/craft/CraftService.java", ignored); }
            if (Math.random() * 100.0 < chance) {
                int next = Math.min(12, level + 1);
                CraftItems.setEnhance(plugin, held, next, 0);
                CraftItems.setPity(plugin, held, EnhancePityLogic.nextPity(pity, true));
                p.getInventory().setItemInMainHand(held);
                plugin.adapter().playSound(p, "BLOCK_ANVIL_USE", 1f, 1.3f);
                try {
                    Location c = p.getLocation().add(0, 1.1, 0);
                    for (Player v : c.getWorld().getPlayers()) {
                        if (v.getLocation().distanceSquared(c) <= 32 * 32) {
                            plugin.adapter().spawnParticle(v, c, "TOTEM", 24, 0.5, 0.8, 0.5, 0.2);
                            plugin.adapter().spawnParticle(v, c, "ENCHANT", 16, 0.8, 0.8, 0.8, 0.05);
                        }
                    }
                } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongCraft/src/main/java/vn/tntd/craft/CraftService.java", ignored); }
                if (next >= 10) {
                    Bukkit.broadcast(TextStyle.plainStyle(TextStyle.legacy("§6[TNTD] ✦ " + p.getName() + " vừa cường hóa thành công +" + next + "!")));
                }
                return "§aCường hóa thành công! Cấp mới: +" + next + " (+" + (next * 2) + "% sát thương).";
            } else {
                int next = EnhancePityLogic.levelAfterFailure(level, hasWard);
                CraftItems.setEnhance(plugin, held, next, fails + 1);
                CraftItems.setPity(plugin, held, EnhancePityLogic.nextPity(pity, false));
                p.getInventory().setItemInMainHand(held);
                plugin.adapter().playSound(p, "BLOCK_ANVIL_LAND", 1f, 0.6f);
                try {
                    Location c = p.getLocation().add(0, 1.0, 0);
                    for (Player v : c.getWorld().getPlayers()) {
                        if (v.getLocation().distanceSquared(c) <= 32 * 32) {
                            plugin.adapter().spawnParticle(v, c, "SMOKE", 18, 0.5, 0.6, 0.5, 0.02);
                        }
                    }
                } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongCraft/src/main/java/vn/tntd/craft/CraftService.java", ignored); }
                return "§cCường hóa thất bại! Cấp: +" + next + " (tỉ lệ lần sau "
                        + String.format(Locale.ROOT, "%.0f", EnhancePityLogic.effectiveChance(next, fails + 1, EnhancePityLogic.nextPity(pity, false))) + "%).";
            }
        } finally {
            enhancingPlayers.remove(puid);
        }
    }

    /** Báo cáo sink tiền về PhongEconomy (nếu có) để thống kê faucet/sink. */
    private void notifyEconomySink(String type, int amount) {
        if (amount <= 0) return;
        try {
            var ecoPlugin = Bukkit.getPluginManager().getPlugin("PhongEconomy");
            if (ecoPlugin == null) return;
            Object f = ecoPlugin.getClass().getMethod("faucet").invoke(ecoPlugin);
            f.getClass().getMethod("recordSink", String.class, int.class).invoke(f, type, amount);
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongCraft/src/main/java/vn/tntd/craft/CraftService.java", ignored); }
    }

    /** Weapon bonus hiện tại của người chơi (dùng cho PhongSkills): % sát thương của vũ khí đang cầm. */
    public double weaponBonusOf(Player p) {
        ItemStack held = p.getInventory().getItemInMainHand();
        if (!CraftItems.isEnhanceable(plugin, held)) return 0.0;
        return EnhanceMath.weaponBonusFraction(CraftItems.enhanceLevel(plugin, held));
    }

    /** Helper gộp túi + kho dùng trong GUI (thuần, test được). */
    static final class Counts {
        private Counts() {}
        static int total(int bag, int warehouse) {
            return Math.max(0, bag) + Math.max(0, warehouse);
        }
    }
}
