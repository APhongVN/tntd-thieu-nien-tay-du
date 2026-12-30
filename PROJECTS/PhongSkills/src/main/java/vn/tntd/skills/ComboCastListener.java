package vn.tntd.skills;

import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import vn.aphongvn.phong.api.TextStyle;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ComboCastListener — Click-Combo Wynncraft (ĐẠI TU V2 21_ §1.1, Gate C):
 *   R-R-R (Chuột phải–phải–phải) = Chiêu 1
 *   R-L-R (Phải–trái–phải)       = Chiêu 2
 *   R-L-L (Phải–trái–trái)       = Chiêu 3
 *   R-R-L (Phải–phải–trái)       = Chiêu 4 (Tuyệt kỹ)
 * - R = PlayerInteractEvent RIGHT_CLICK_AIR (hoặc block không tương tác) khi tay chính cầm vũ khí tướng.
 * - L = EntityDamageByEntityEvent khi người chơi thật đánh thường trúng quái (KHÔNG kích hoạt đánh block/NPC/tương tác).
 * - Cửa sổ 1.5s (30 ticks), debounce 180ms mỗi phím, đổi vũ khí/tướng → xóa chuỗi.
 * - Hỗ trợ phụ: bật "Chiêu phím 1-4" trong /settings → đang ở chế độ chiến đấu (Shift+F), phím số 2–5 chọn
 *   ô Linh Bài tương ứng sẽ tung ngay chiêu đó (không cần chuột phải).
 * - Fallback: gõ /cast 1-4 hoặc chuột phải Linh Bài vẫn hoạt động.
 */
public final class ComboCastListener implements Listener {

    public static final long COMBO_WINDOW_MS = SkillSpecs.COMBO_WINDOW_MS;
    public static final long DEBOUNCE_MS = SkillSpecs.COMBO_DEBOUNCE_MS;

    private static final class State {
        final StringBuilder seq = new StringBuilder(3);
        long lastAt = 0L;
        long lastRightAt = 0L;
        long lastLeftAt = 0L;
        State() {}
    }

    private final PhongSkillsPlugin plugin;
    private final Map<UUID, State> states = new ConcurrentHashMap<>();

    public ComboCastListener(PhongSkillsPlugin plugin) {
        this.plugin = plugin;
    }

    /** Mã chiêu (1..4) tương ứng chuỗi 3 nhịp R/L; trả 0 nếu chưa đủ 3 nhịp. */
    public static int slotForCombo(String seq) {
        return SkillSpecs.slotForSeq(seq);
    }

    /** Chuỗi hiển thị ActionBar: giữ tương thích test đơn vị. */
    public static String comboBar(String seq) {
        String s = seq == null ? "" : seq;
        String a = s.length() > 0 ? (s.charAt(0) == 'R' ? "§a[Chuột Phải]" : "§e[Chuột Trái]") : "§8[...]";
        String b = s.length() > 1 ? (s.charAt(1) == 'R' ? "§a[Chuột Phải]" : "§e[Chuột Trái]") : "§8[...]";
        String c = s.length() > 2 ? (s.charAt(2) == 'R' ? "§a[Chuột Phải]" : "§e[Chuột Trái]") : "§8[?]";
        return "§6✦ " + a + " §8→ " + b + " §8→ " + c;
    }

    public static boolean withinWindow(long lastAt, long now) {
        return lastAt > 0L && (now - lastAt) <= COMBO_WINDOW_MS;
    }

    /** Debounce 180ms cho từng phím (R/L). */
    public static boolean isDebounced(long lastAt, long now) {
        return lastAt > 0L && (now - lastAt) < DEBOUNCE_MS;
    }

    /** Có phải block tương tác thật (rương, bàn chế tạo, cửa, nút...)? Khi đó ưu tiên tương tác block, không tính combo. */
    public static boolean isInteractableBlock(Material m) {
        if (m == null) return false;
        String n = m.name();
        return n.contains("CHEST") || n.contains("BARREL") || n.contains("SHULKER")
                || n.contains("FURNACE") || n.contains("SMOKER") || n.contains("CRAFTING")
                || n.contains("ANVIL") || n.contains("SMITHING") || n.contains("GRINDSTONE")
                || n.contains("ENCHANTING") || n.contains("BREWING") || n.contains("BEACON")
                || n.contains("HOPPER") || n.contains("DROPPER") || n.contains("DISPENSER")
                || n.contains("DOOR") || n.contains("TRAPDOOR") || n.contains("FENCE_GATE")
                || n.contains("BUTTON") || n.contains("LEVER") || n.contains("SIGN")
                || n.contains("BED") || n.contains("LECTERN") || n.contains("LOOM")
                || n.contains("CARTOGRAPHY") || n.contains("STONECUTTER") || n.contains("COMPOSTER")
                || n.contains("CAULDRON") || n.contains("JUKEBOX") || n.contains("COMMAND_BLOCK")
                || n.contains("NOTE_BLOCK") || n.contains("REPEATER") || n.contains("COMPARATOR")
                || n.contains("DAYLIGHT") || n.contains("FLOWER_POT") || n.contains("CAKE")
                || n.contains("CANDLE") || n.contains("BOOKSHELF") || n.contains("CAMPFIRE")
                || n.contains("BELL") || n.contains("RESPAWN_ANCHOR") || n.contains("PORTAL")
                || n.contains("CHISELED") || n.contains("DECORATED") || n.contains("ITEM_FRAME")
                || n.contains("ARMOR_STAND") || n.contains("PAINTING");
    }

    /** Có phải NPC (PhongNpc/FancyNpcs/Citizens) — không kích hoạt combo khi đánh NPC. */
    public boolean isNpcEntity(Entity e) {
        if (e == null) return false;
        try {
            if (e.hasMetadata("phong_npc") || e.hasMetadata("NPC") || e.hasMetadata("phong_boss")) return true;
            for (String tag : e.getScoreboardTags()) {
                if (tag.equals("PhongNpc") || tag.startsWith("NPC") || tag.contains("npc")) return true;
            }
            String tn = e.getType().name();
            if (tn.equals("PLAYER") || tn.equals("VILLAGER") || tn.equals("WANDERING_TRADER") || tn.equals("MANNEQUIN")) return true;
        } catch (Throwable ignored) { }
        return false;
    }

    private boolean isHoldingWeapon(Player p) {
        if (plugin.weaponMode() == null) return false;
        ItemStack hand = p.getInventory().getItemInMainHand();
        if (plugin.weaponMode().isWeapon(hand)) return true;
        // Đang bật chế độ chiến đấu: cho phép combo cả khi cầm vũ khí đã lưu qua ItemCodec
        return plugin.weaponMode().isActive(p) && !isLinhBai(hand);
    }

    private static boolean isLinhBai(ItemStack it) {
        if (it == null || it.getItemMeta() == null) return false;
        try {
            var pdc = it.getItemMeta().getPersistentDataContainer();
            return pdc.has(new org.bukkit.NamespacedKey("phongskills", "linhbai_slot"), PersistentDataType.INTEGER)
                    || pdc.has(new org.bukkit.NamespacedKey("phongrpg", "linhbai_slot"), PersistentDataType.INTEGER);
        } catch (Throwable t) { return false; }
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = false)
    public void onInteract(PlayerInteractEvent e) {
        // P44: ĐÃ BỎ cơ chế Click-Combo chuột phải/trái — dùng phím 1-4 để tung chiêu rồi tự quay về ô 5!
    }

    /** Đánh thường trúng quái vẫn hồi nhẹ Mana (KHÔNG kích hoạt combo chuột). */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMeleeHit(EntityDamageByEntityEvent e) {
        try {
            if (!(e.getDamager() instanceof Player p)) return;
            if (e.getDamage() <= 0.0) return;
            Entity victim = e.getEntity();
            if (!(victim instanceof LivingEntity)) return;
            if (isNpcEntity(victim)) return;
            if (!isHoldingWeapon(p)) return;
            if (!p.hasPermission("phong.skill.use")) return;
            if (plugin.mana() != null) plugin.mana().onMeleeHit(p);
        } catch (Throwable t) {
            vn.aphongvn.phong.api.Diag.warn("ComboCastListener.onMeleeHit", t);
        }
    }

    /** P46: Bấm phím chiêu tùy chỉnh (đọc từ PlayerSettings.skillHotbar) tung chiêu rồi TỰ ĐỘNG QUAY VỀ Ô 5 (slot 4 — vũ khí cờ). */
    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onHotbarHeld(PlayerItemHeldEvent e) {
        try {
            Player p = e.getPlayer();
            int ns = e.getNewSlot();
            ItemStack it = p.getInventory().getItem(ns);
            if (it == null || it.getItemMeta() == null) return;
            var pdc = it.getItemMeta().getPersistentDataContainer();
            if (!pdc.has(new org.bukkit.NamespacedKey("phongrpg", "hero_locked"), PersistentDataType.BYTE)) return;
            Integer slot = pdc.get(new org.bukkit.NamespacedKey("phongrpg", "linhbai_slot"), PersistentDataType.INTEGER);
            if (slot == null) {
                slot = pdc.get(new org.bukkit.NamespacedKey("phongskills", "linhbai_slot"), PersistentDataType.INTEGER);
            }
            if (slot == null || slot < 1 || slot > 4) return;
            int configuredSlot = vn.tntd.rpg.HeroItems.resolveSkillHotbarSlot(p, slot - 1);
            if (ns != configuredSlot) return;
            castAndReport(p, slot);
            // Tự động nhảy về ô vũ khí cờ (mặc định ô 5 = index 4, nếu ô 4 đang bị gán skill thì chọn ô trống kế tiếp)
            int returnSlot = 4;
            int[] custom = null;
            try {
                if (plugin.core() != null && plugin.core().settingsService() != null) {
                    custom = plugin.core().settingsService().settings().get(p.getUniqueId()).skillHotbar;
                }
            } catch (Throwable ignored) { }
            if (custom != null) {
                for (int c : custom) {
                    if (c == returnSlot) { returnSlot = e.getPreviousSlot(); break; }
                }
            }
            final int targetReturn = Math.max(0, Math.min(8, returnSlot));
            org.bukkit.Bukkit.getScheduler().runTask(plugin, () -> {
                if (p.isOnline()) p.getInventory().setHeldItemSlot(targetReturn);
            });
        } catch (Throwable t) {
            vn.aphongvn.phong.api.Diag.warn("ComboCastListener.onHotbarHeld", t);
        }
    }

    /** Đã gộp xử lý phím 1-4 vào onHotbarHeld để không bắn trùng 2 lần. */
    public void onNumberKeyCast(org.bukkit.event.player.PlayerItemHeldEvent e) {
        // intentionally no-op (handled in onHotbarHeld)
    }

    /** Xử lý 1 nhịp phím R/L (public để test logic thuần). */
    public void handleKey(Player p, char key, long now) {
        State st = states.computeIfAbsent(p.getUniqueId(), k -> new State());
        synchronized (st) {
            long lastKeyAt = key == 'R' ? st.lastRightAt : st.lastLeftAt;
            if (isDebounced(lastKeyAt, now)) return;
            if (key == 'R') st.lastRightAt = now; else st.lastLeftAt = now;
            if (!withinWindow(st.lastAt, now)) st.seq.setLength(0);
            st.seq.append(key);
            st.lastAt = now;
            if (st.seq.length() > 3) st.seq.deleteCharAt(0);
            int slot = slotForCombo(st.seq.toString());
            if (plugin.hud() != null) plugin.hud().markActive(p);
            if (slot > 0) {
                st.seq.setLength(0);
                st.lastAt = 0L;
                castAndReport(p, slot);
            } else {
                try {
                    plugin.adapter().playSound(p, "UI_BUTTON_CLICK", 0.45f, 0.9f + 0.15f * st.seq.length());
                } catch (Throwable ignored) { }
            }
        }
    }

    private void castAndReport(Player p, int slot) {
        String res = plugin.skills().cast(p, slot);
        if (res != null && !res.isEmpty()) {
            if (plugin.hud() != null) plugin.hud().flashMessage(p, res, 1800L);
            else sendBar(p, res);
        }
    }

    public String sequenceOf(UUID id) {
        State st = states.get(id);
        if (st == null) return "";
        synchronized (st) {
            if (!withinWindow(st.lastAt, System.currentTimeMillis())) {
                st.seq.setLength(0);
                return "";
            }
            return st.seq.toString();
        }
    }

    public long lastBeatOf(UUID id) {
        State st = states.get(id);
        if (st == null) return 0L;
        synchronized (st) { return st.lastAt; }
    }

    private static void sendBar(Player p, String text) {
        try {
            Component c = TextStyle.plainStyle(Component.text(text == null ? "" : text));
            try { p.getClass().getMethod("sendActionBar", Component.class).invoke(p, c); }
            catch (Throwable t) {
                p.spigot().sendMessage(net.md_5.bungee.api.ChatMessageType.ACTION_BAR,
                        net.md_5.bungee.api.chat.TextComponent.fromLegacyText(TextStyle.stripBold(text)));
            }
        } catch (Throwable ignored) {}
    }

    public void clear(UUID uuid) { states.remove(uuid); }
    public void clearAll() { states.clear(); }
}
