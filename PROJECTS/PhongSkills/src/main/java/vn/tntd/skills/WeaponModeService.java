package vn.tntd.skills;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import net.kyori.adventure.text.Component;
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
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import vn.aphongvn.phong.api.ItemModelUtil;
import vn.aphongvn.phong.api.PlatformAdapter;
import vn.aphongvn.phong.api.TextStyle;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Chế độ chiến đấu: bật/tắt bằng Shift+F (PlayerSwapHandItemsEvent).
 * - Lưu hotbar gốc vào DB (module_data "skills_hotbar") TRƯỚC khi thay bằng vũ khí + Linh Bài.
 * - Khôi phục khi tắt chế độ, thoát, chết, hoặc lần bật sau (restart).
 * - Vũ khí không thể ném, kéo, cất, đặt block; không mất/nhân đôi vật phẩm.
 */
public final class WeaponModeService implements Listener {

    private static final String MODULE = "skills_hotbar";
    private static final String MODULE_WEAPON = "skills_weapon";
    private static final String KEY_WEAPON = "phong_weapon";

    private final PhongSkillsPlugin plugin;
    private final PlatformAdapter adapter;
    private final NamespacedKey keyWeapon;
    private final Map<UUID, Boolean> active = new ConcurrentHashMap<>();
    /** Hotbar gốc đã lưu tạm trong phiên (đồng bộ với DB). */
    private final Map<UUID, ItemStack[]> savedHotbar = new ConcurrentHashMap<>();

    public WeaponModeService(PhongSkillsPlugin plugin, PlatformAdapter adapter) {
        this.plugin = plugin;
        this.adapter = adapter;
        this.keyWeapon = new NamespacedKey(plugin, KEY_WEAPON);
    }

    public boolean isActive(Player p) {
        return active.getOrDefault(p.getUniqueId(), false);
    }

    /** Chỉ được đặt vật phẩm Phong vào hotbar ô 0..4 (vũ khí + tối đa 4 Linh Bài) — ISSUE-002. */
    public static final int ALLOWED_SLOT_MAX = 4;

    public static boolean isAllowedSlot(int rawSlot) {
        return rawSlot >= 0 && rawSlot <= ALLOWED_SLOT_MAX;
    }

    /**
     * Quyết định chặn click (thuần logic để unit test — ISSUE-002).
     * - Không cho vật phẩm Phong ra ngoài hotbar 0..4 (trừ khi đang ghi đè lên slot hợp lệ).
     * - Chặn SHIFT_CLICK, NUMBER_KEY 1..9, SWAP_OFFHAND, SWAP_OFFHAND, COLLECT_TO_CURSOR, DOUBLE_CLICK, DROP.
     * - Chặn mọi thao tác trên kho đồ ngoài (container/chest).
     */
    public static boolean shouldBlockClick(boolean cursorPhong, boolean currentPhong, boolean topIsPlayerInv,
                                           int rawSlot, boolean isShift, boolean isNumberKey, boolean isSwapOffhand,
                                           boolean isDrop, boolean isCollect, boolean isDouble) {
        if (!cursorPhong && !currentPhong) return false;
        if (!topIsPlayerInv) return true;
        if (isNumberKey || isSwapOffhand || isDrop || isCollect || isDouble) return true;
        if (isShift) return true;
        if (cursorPhong && !isAllowedSlot(rawSlot)) return true;
        if (currentPhong && !isAllowedSlot(rawSlot) && !cursorPhong) return true;
        return false;
    }

    /** Trả về danh sách ô cần dọn (chứa vật phẩm Phong) trước khi khôi phục hotbar — ISSUE-002 (tránh dọn nhầm slot 5..8). */
    public static boolean[] slotsToClear(boolean[] isPhongSlot) {
        boolean[] out = new boolean[isPhongSlot == null ? 0 : isPhongSlot.length];
        if (isPhongSlot != null) System.arraycopy(isPhongSlot, 0, out, 0, isPhongSlot.length);
        return out;
    }

    public ItemStack makeWeapon(String hero) {
        // P46: Mọi vũ khí đều là CÂY CỜ độc lập với tướng (không gắn kỹ năng/thủ/máu/độ khó).
        ItemStack it = new ItemStack(Material.GOLDEN_SWORD);
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            meta.getPersistentDataContainer().set(keyWeapon, PersistentDataType.STRING, hero == null ? "default" : hero);
            meta.setUnbreakable(true);
            it.setItemMeta(meta);
            adapter.setItemDisplayName(it, TextStyle.plainStyle(
                    vn.aphongvn.phong.api.TextStyle.legacy("§6⚑ §f" + vn.aphongvn.phong.api.TextStyle.smallCapsVi("Cờ Tân Hành"))));
            List<String> lore = List.of(
                    vn.aphongvn.phong.api.LoreComposer.typeTag("Vũ Khí Cờ", "#FACC15"),
                    vn.aphongvn.phong.api.LoreComposer.divider("§8", 34),
                    "  §f" + vn.aphongvn.phong.api.TextStyle.smallCapsVi("Sát Thương") + ": §c12 dame",
                    "  §f" + vn.aphongvn.phong.api.TextStyle.smallCapsVi("Dọn Quái") + ": §e+6 dame",
                    "  §f" + vn.aphongvn.phong.api.TextStyle.smallCapsVi("Phù Chú") + ": §dTrống §8(ép tại §e/ce§8)",
                    "  §f" + vn.aphongvn.phong.api.TextStyle.smallCapsVi("Nguồn") + ": §bKhởi đầu / /chetao",
                    vn.aphongvn.phong.api.LoreComposer.divider("§8", 34),
                    "  §fVũ khí độc lập với tướng · tự do giao dịch §e/ah§f."
            );
            List<Component> comps = new ArrayList<>();
            for (String line : lore) comps.add(TextStyle.legacy(line));
            adapter.setItemLore(it, comps);
        }
        ItemModelUtil.apply(it, "flag_weapon_default");
        return it;
    }

    public boolean isPhongItem(ItemStack it) {
        if (it == null || it.getItemMeta() == null) return false;
        var pdc = it.getItemMeta().getPersistentDataContainer();
        if (pdc.has(keyWeapon, PersistentDataType.STRING)
                || pdc.has(new NamespacedKey(plugin, "linhbai_slot"), PersistentDataType.INTEGER)
                || pdc.has(new NamespacedKey(plugin, "phong_rpg_linhbai"), PersistentDataType.STRING)) {
            return true;
        }
        // Linh Bài / Lệnh Bài / khóa hệ tướng phát bởi PhongRpg
        try {
            return pdc.has(new NamespacedKey("phongrpg", "linhbai_slot"), PersistentDataType.INTEGER)
                    || pdc.has(new NamespacedKey("phongrpg", "hero_locked"), PersistentDataType.BYTE)
                    || pdc.has(new NamespacedKey("phongrpg", "hero_token"), PersistentDataType.STRING);
        } catch (Throwable t) {
            return false;
        }
    }

    public boolean isWeapon(ItemStack it) {
        if (it == null || it.getItemMeta() == null) return false;
        return it.getItemMeta().getPersistentDataContainer().has(keyWeapon, PersistentDataType.STRING);
    }

    /** Mã hóa hotbar 9 ô bằng ItemCodec v2 (không dùng BukkitObjectInputStream — IDEA-0033). */
    private String encode(ItemStack[] items) {
        try {
            StringBuilder sb = new StringBuilder("hb2:");
            for (int i = 0; i < 9; i++) {
                String one = vn.aphongvn.phong.api.ItemCodec.encode(items[i]);
                String b64 = vn.aphongvn.phong.api.ItemCodec.isV2(one)
                        ? one.substring(vn.aphongvn.phong.api.ItemCodec.PREFIX.length()) : "";
                if (i > 0) sb.append(',');
                sb.append(Integer.toHexString(b64.length())).append(':').append(b64);
            }
            return sb.toString();
        } catch (Throwable t) {
            plugin.getLogger().warning("Không mã hóa được hotbar: " + t);
            return null;
        }
    }

    private ItemStack[] decode(String base64) {
        if (base64 == null || !base64.startsWith("hb2:")) return null;
        try {
            String rest = base64.substring(4);
            String[] parts = rest.split(",", -1);
            if (parts.length != 9) return null;
            ItemStack[] out = new ItemStack[9];
            for (int i = 0; i < 9; i++) {
                String p = parts[i];
                int colon = p.indexOf(':');
                if (colon < 0) return null;
                int len = Integer.parseInt(p.substring(0, colon), 16);
                String b64 = p.substring(colon + 1);
                if (b64.length() != len) return null;
                if (!b64.isEmpty()) out[i] = vn.aphongvn.phong.api.ItemCodec.decode(vn.aphongvn.phong.api.ItemCodec.PREFIX + b64);
            }
            return out;
        } catch (Throwable t) {
            plugin.getLogger().warning("Không giải mã được hotbar: " + t);
            return null;
        }
    }

    /** Bật chế độ chiến đấu: lưu hotbar gốc vào bộ nhớ + DB, rồi gắn vũ khí + 4 Linh Bài. */
    public boolean enable(Player p) {
        UUID id = p.getUniqueId();
        String hero = plugin.rpg().get(p).hero;
        if (hero == null || hero.isEmpty()) {
            plugin.msg(p, "§cBạn chưa chọn tướng. Dùng /hero trước.");
            return false;
        }
        if (isActive(p)) return true;
        // Lưu hotbar gốc trước khi thay
        ItemStack[] original = new ItemStack[9];
        for (int i = 0; i < 9; i++) original[i] = p.getInventory().getItem(i);
        savedHotbar.put(id, original);
        String encoded = encode(original);
        if (encoded != null) {
            // Ghi NGAY xuống DB (async writer thread) TRƯỚC khi thay hotbar — sống sót nếu server bị kill cưỡng bức
            plugin.core().database().putAndFlush(id, MODULE, encoded);
        }
        // Thay hotbar: ô 0 = vũ khí (tái sử dụng vũ khí đã lưu để giữ cường hóa PhongCraft), ô 1-4 = 4 Linh Bài
        p.getInventory().setItem(0, loadOrCreateWeapon(p, hero));
        String[] ids = vn.tntd.rpg.HeroCatalog.skillsOf(hero);
        int slot = 1;
        if (ids != null) {
            for (String sid : ids) {
                p.getInventory().setItem(slot++, plugin.linhBai(sid, slot - 1, hero));
            }
        }
        active.put(id, true);
        adapter.playSound(p, "ITEM_ARMOR_EQUIP_IRON", 1.0f, 1.0f);
        plugin.msg(p, "§aĐã bật chế độ chiến đấu — " + SkillCatalog.weaponOf(hero) + " + 4 Linh Bài (Shift+F để tắt).");
        return true;
    }

    /** Tái sử dụng vũ khí chiến đấu đã lưu (giữ cấp cường hóa PhongCraft); nếu chưa có hoặc đổi tướng thì tạo mới. */
    private ItemStack loadOrCreateWeapon(Player p, String hero) {
        try {
            String encoded = plugin.core().database().get(p.getUniqueId(), MODULE_WEAPON);
            if (encoded != null && !encoded.isEmpty()) {
                ItemStack saved = decodeSingle(encoded);
                if (saved != null && saved.getItemMeta() != null) {
                    String savedHero = saved.getItemMeta().getPersistentDataContainer()
                            .get(keyWeapon, PersistentDataType.STRING);
                    if (hero.equals(savedHero)) {
                        return saved;
                    }
                }
            }
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongSkills/src/main/java/vn/tntd/skills/WeaponModeService.java", ignored); }
        return makeWeapon(hero);
    }

    private void saveWeapon(Player p, ItemStack item) {
        if (item == null || item.getItemMeta() == null) return;
        if (!item.getItemMeta().getPersistentDataContainer().has(keyWeapon, PersistentDataType.STRING)) return;
        try {
            String enc = vn.aphongvn.phong.api.ItemCodec.encode(item);
            if (!enc.isEmpty()) plugin.core().database().putAndFlush(p.getUniqueId(), MODULE_WEAPON, enc);
        } catch (Throwable t) { plugin.getLogger().fine("saveWeapon lỗi: " + t); }
    }

    private ItemStack decodeSingle(String base64) {
        try {
            return vn.aphongvn.phong.api.ItemCodec.decode(base64);
        } catch (Throwable t) {
            return null;
        }
    }

    /** Tắt chế độ chiến đấu: dọn vật phẩm Phong khỏi hotbar rồi khôi phục hotbar gốc. */
    public void disable(Player p, boolean restore) {
        UUID id = p.getUniqueId();
        if (!isActive(p) && !savedHotbar.containsKey(id) && restore) {
            // Có thể còn dữ liệu lưu từ phiên trước
            String encoded = plugin.core().database().get(id, MODULE);
            if (encoded != null) {
                ItemStack[] restored = decode(encoded);
                if (restored != null) restoreInto(p, restored);
                plugin.core().database().remove(id, MODULE);
            }
            return;
        }
        active.remove(id);
        // Lưu lại vũ khí chiến đấu (kèm cấp cường hóa PhongCraft) trước khi xóa khỏi hotbar
        for (int i = 0; i < 9; i++) {
            ItemStack it = p.getInventory().getItem(i);
            if (isWeapon(it)) { saveWeapon(p, it); break; }
        }
        // Xóa mọi vật phẩm Phong đang ở hotbar (chỉ 0..8 — quét toàn bộ 9 ô, không bỏ sót 5..8)
        for (int i = 0; i < 9; i++) {
            ItemStack it = p.getInventory().getItem(i);
            if (isPhongItem(it)) p.getInventory().setItem(i, null);
        }
        ItemStack[] original = savedHotbar.remove(id);
        if (original == null) {
            String encoded = plugin.core().database().get(id, MODULE);
            if (encoded != null) original = decode(encoded);
        }
        if (restore && original != null) {
            restoreInto(p, original);
        }
        plugin.core().database().remove(id, MODULE);
        adapter.playSound(p, "UI_BUTTON_CLICK", 0.8f, 0.8f);
        plugin.msg(p, "§7Đã tắt chế độ chiến đấu — đã khôi phục hotbar gốc.");
    }

    private void restoreInto(Player p, ItemStack[] original) {
        for (int i = 0; i < 9; i++) {
            p.getInventory().setItem(i, original[i]);
        }
    }

    // ===================== SỰ KIỆN =====================

    @EventHandler
    public void onSwapHand(PlayerSwapHandItemsEvent e) {
        Player p = e.getPlayer();
        if (!p.isSneaking()) return;
        e.setCancelled(true);
        if (isActive(p)) disable(p, true);
        else enable(p);
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent e) {
        if (isPhongItem(e.getItemDrop().getItemStack())) {
            e.setCancelled(true);
        }
    }

    /** Không cho cất/kéo vật phẩm Phong ngoài 0..4, chặn shift/number-key/swap/drop/container — ISSUE-002. */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player p)) return;
        if (!isActive(p)) return;
        ItemStack cursor = e.getCursor();
        ItemStack current = e.getCurrentItem();
        boolean cursorPhong = isPhongItem(cursor);
        boolean currentPhong = isPhongItem(current);
        boolean topIsPlayerInv = e.getView().getTopInventory() == p.getInventory();
        org.bukkit.event.inventory.ClickType ct = e.getClick();
        boolean block = shouldBlockClick(cursorPhong, currentPhong, topIsPlayerInv, e.getRawSlot(),
                ct.isShiftClick(), ct == org.bukkit.event.inventory.ClickType.NUMBER_KEY,
                ct == org.bukkit.event.inventory.ClickType.SWAP_OFFHAND,
                ct == org.bukkit.event.inventory.ClickType.DROP || ct == org.bukkit.event.inventory.ClickType.CONTROL_DROP,
                ct.name().equals("COLLECT_TO_CURSOR"), ct == org.bukkit.event.inventory.ClickType.DOUBLE_CLICK);
        if (block) e.setCancelled(true);
    }

    /** Chặn kéo (drag) vật phẩm Phong qua nhiều ô — ISSUE-002. */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInventoryDrag(InventoryDragEvent e) {
        if (!(e.getWhoClicked() instanceof Player p)) return;
        if (!isActive(p)) return;
        ItemStack cursor = e.getCursor();
        ItemStack old = e.getOldCursor();
        if (!isPhongItem(cursor) && !isPhongItem(old)) return;
        boolean topIsPlayerInv = e.getView().getTopInventory() == p.getInventory();
        if (!topIsPlayerInv) { e.setCancelled(true); return; }
        for (int slot : e.getRawSlots()) {
            if (!isAllowedSlot(slot)) { e.setCancelled(true); return; }
        }
    }

    /** Chặn đóng inventory khi còn cầm vật phẩm Phong trên con trỏ hoặc đang đặt ngoài 0..4 — ISSUE-002. */
    @EventHandler(priority = EventPriority.HIGH)
    public void onInventoryClose(InventoryCloseEvent e) {
        if (!(e.getPlayer() instanceof Player p)) return;
        if (!isActive(p)) return;
        ItemStack cursor = e.getView().getCursor();
        if (isPhongItem(cursor)) {
            try { p.getInventory().addItem(cursor.clone()); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongSkills/src/main/java/vn/tntd/skills/WeaponModeService.java", ignored); }
            try { e.getView().setCursor(null); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongSkills/src/main/java/vn/tntd/skills/WeaponModeService.java", ignored); }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent e) {
        if (isPhongItem(e.getItemInHand())) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        if (isPhongItem(e.getItem()) && (e.getAction() == Action.RIGHT_CLICK_BLOCK || e.getAction() == Action.RIGHT_CLICK_AIR)) {
            // Chặn dùng vũ khí như vật phẩm thường (đặt block, mở cửa...) — riêng Linh Bài do HeroItems xử lý
            if (isWeapon(e.getItem())) {
                e.setCancelled(true);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onDeath(PlayerDeathEvent e) {
        Player p = e.getEntity();
        active.remove(p.getUniqueId());
        savedHotbar.remove(p.getUniqueId());
        plugin.core().database().remove(p.getUniqueId(), MODULE);
        // Không bao giờ để rơi vật phẩm hệ tướng; PhongRpg.HeroItems sẽ cấp lại sau khi hồi sinh.
        try { e.getDrops().removeIf(WeaponModeService::isPhongItemPublic); } catch (Throwable ignored) { }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        // ĐẠI TU 100 ĐIỂM §5.4: hệ tướng (4 kỹ năng cố định ô 1-4 + vũ khí ô 5) luôn hiện diện,
        // không cần bật Shift+F; dọn bản lưu hotbar cũ nếu còn để tránh khôi phục đè kỹ năng.
        String encoded = plugin.core().database().get(p.getUniqueId(), MODULE);
        if (encoded != null) {
            plugin.core().database().remove(p.getUniqueId(), MODULE);
        }
        try {
            if (plugin.rpgPlugin() != null && plugin.rpgPlugin().heroItems() != null) {
                String hero = plugin.rpg().get(p).hero;
                if (hero != null && !hero.isEmpty()) {
                    plugin.rpgPlugin().heroItems().give(p, hero);
                }
            }
        } catch (Throwable t) {
            vn.aphongvn.phong.api.Diag.debug("WeaponModeService.onJoin", t);
        }
        active.remove(p.getUniqueId());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        Player p = e.getPlayer();
        // Không xóa vật phẩm hệ tướng khỏi túi/không khôi phục hotbar đè khi thoát (giữ nguyên khóa cố định).
        active.remove(p.getUniqueId());
        plugin.vfx().removePhapTuong(p.getUniqueId());
    }

    /** Gọi lúc plugin disable: khôi phục hotbar cho mọi người đang bật để không mất đồ khi restart. */
    /** Helper tĩnh cho lọc drops (không cần instance). */
    public static boolean isPhongItemPublic(ItemStack it) {
        if (it == null || it.getItemMeta() == null) return false;
        try {
            var pdc = it.getItemMeta().getPersistentDataContainer();
            if (pdc.has(new NamespacedKey("phongskills", "phong_weapon"), PersistentDataType.STRING)) return true;
            if (pdc.has(new NamespacedKey("phongskills", "linhbai_slot"), PersistentDataType.INTEGER)) return true;
            if (pdc.has(new NamespacedKey("phongskills", "phong_rpg_linhbai"), PersistentDataType.STRING)) return true;
            if (pdc.has(new NamespacedKey("phongrpg", "linhbai_slot"), PersistentDataType.INTEGER)) return true;
            if (pdc.has(new NamespacedKey("phongrpg", "linhbai_skill"), PersistentDataType.STRING)) return true;
            if (pdc.has(new NamespacedKey("phongrpg", "hero_token"), PersistentDataType.STRING)) return true;
            if (pdc.has(new NamespacedKey("phongrpg", "hero_locked"), PersistentDataType.BYTE)) return true;
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongSkills/src/main/java/vn/tntd/skills/WeaponModeService.java", ignored); }
        return false;
    }

    public void restoreAllOnline() {
        // Không khôi phục hotbar đè khi tắt server: vật phẩm hệ tướng giữ nguyên trong túi người chơi (lưu khi stop).
        for (UUID id : new ArrayList<>(active.keySet())) active.remove(id);
        savedHotbar.clear();
        plugin.vfx().removeAllPhapTuong();
    }
}
