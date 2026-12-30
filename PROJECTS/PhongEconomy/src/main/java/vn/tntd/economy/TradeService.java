package vn.tntd.economy;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import vn.aphongvn.phong.api.EconomyService;
import vn.aphongvn.phong.api.MenuService;
import vn.aphongvn.phong.api.TextStyle;
import vn.aphongvn.phong.core.PhongCore;
import vn.aphongvn.phong.core.gui.BaseScreen;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Giao dịch trực tiếp an toàn: 54 ô chia 2 bên (0-26 bên A, 27-53 bên B), hai bên cùng khóa và xác nhận,
 * trạng thái OPEN -> LOCKED -> CONFIRMED -> COMMIT, đổi bất kỳ thứ gì sẽ reset khóa cả hai bên,
 * chờ 3 giây trước xác nhận; commit là một giao dịch nguyên tử có bản ghi escrow ghi TRƯỚC;
 * khi thoát/chết/túi đầy/khởi động lại đều hoàn trả toàn bộ.
 * Chặng 7.3: chuyển sang MenuService (BaseScreen) — không tạo inventory trực tiếp.
 * Chỉ giao dịch Linh Thạch (LT); Công Đức là soulbound, không bao giờ vào giao dịch (IDEA-0688).
 */
public final class TradeService implements Listener {

    public static final class Session {
        public final String id = UUID.randomUUID().toString();
        public final Player a;
        public final Player b;
        public List<ItemStack> offerA = new ArrayList<>();
        public List<ItemStack> offerB = new ArrayList<>();
        public int moneyA;
        public int moneyB;
        public boolean lockA, lockB, confirmA, confirmB;
        public String state = "OPEN";
        public long confirmStartedAt;
        public Inventory inv;
        public MenuService.Menu menu;
        public boolean busy;

        Session(Player a, Player b) { this.a = a; this.b = b; }
    }

    private final PhongEconomyPlugin plugin;
    private final PhongCore core;
    private final EconomyStore store;
    private final BaseScreen base;
    private final Map<UUID, Session> byPlayer = new HashMap<>();
    private final Map<String, Session> sessions = new HashMap<>();

    public TradeService(PhongEconomyPlugin plugin, PhongCore core, EconomyStore store) {
        this.plugin = plugin;
        this.core = core;
        this.store = store;
        this.base = new BaseScreen(core.menus());
    }

    public Session sessionOf(Player p) {
        return byPlayer.get(p.getUniqueId());
    }

    public boolean start(Player a, Player b) {
        if (plugin.isEconomyFrozen()) { plugin.msg(a, "§cKinh tế đang ĐÓNG BĂNG — tạm khóa giao dịch."); return false; }
        if (a.equals(b)) { plugin.msg(a, "§cKhông thể giao dịch với chính mình."); return false; }
        if (sessionOf(a) != null || sessionOf(b) != null) {
            plugin.msg(a, "§cMột trong hai người đang có giao dịch khác.");
            return false;
        }
        double maxDist = plugin.getConfig().getDouble("trade.max-distance", 10.0);
        if (a.getWorld() != b.getWorld() || a.getLocation().distance(b.getLocation()) > maxDist) {
            plugin.msg(a, "§cHai người phải đứng trong " + (int) maxDist + " khối.");
            return false;
        }
        Session s = new Session(a, b);
        MenuService.Menu menu = core.menus().createMenu(TextStyle.plainStyle(Component.text(
                "Giao dịch §8" + a.getName() + " ↔ " + b.getName())), 54);
        s.menu = menu;
        s.inv = menu.getInventory();
        sessions.put(s.id, s);
        byPlayer.put(a.getUniqueId(), s);
        byPlayer.put(b.getUniqueId(), s);
        render(s);
        core.menus().open(a, menu);
        core.menus().open(b, menu);
        plugin.adapter().playSound(a, "UI_BUTTON_CLICK", 1f, 1f);
        plugin.adapter().playSound(b, "UI_BUTTON_CLICK", 1f, 1f);
        return true;
    }

    // ===================== RENDER =====================

    private static final int[] OFFER_A = {0, 1, 2, 3, 9, 10, 11, 12, 18, 19, 20, 21};
    private static final int[] OFFER_B = {27, 28, 29, 30, 36, 37, 38, 39, 45, 46, 47, 48};

    private void render(Session s) {
        for (int i = 0; i < 54; i++) s.inv.setItem(i, EcoUi.pane(
                (i % 9 == 4 || i % 9 == 5) ? EcoUi.material("GRAY_STAINED_GLASS_PANE") : EcoUi.material("BLACK_STAINED_GLASS_PANE")));
        for (int i = 0; i < OFFER_A.length && i < s.offerA.size(); i++) s.inv.setItem(OFFER_A[i], s.offerA.get(i));
        for (int i = 0; i < OFFER_B.length && i < s.offerB.size(); i++) s.inv.setItem(OFFER_B[i], s.offerB.get(i));
        s.inv.setItem(4, EcoUi.icon(EcoUi.material("GOLD_INGOT"),
                "§6Tiền bên A",
                List.of("§7" + s.a.getName() + ": §e" + EcoUi.money(s.moneyA),
                        "§7Trạng thái: §f" + stateVi(s.state))));
        s.inv.setItem(49, EcoUi.icon(EcoUi.material("GOLD_INGOT"),
                "§6Tiền bên B",
                List.of("§7" + s.b.getName() + ": §e" + EcoUi.money(s.moneyB),
                        "§7Trạng thái: §f" + stateVi(s.state))));
        s.inv.setItem(13, button(s.lockA && s.lockB ? "LOCKED" : "LOCK"));
        s.inv.setItem(40, button(s.lockA && s.lockB ? "LOCKED" : "LOCK"));
        s.inv.setItem(22, button("CONFIRM"));
        s.inv.setItem(31, button("CANCEL"));

        // Đăng ký lại toàn bộ action cho cả 54 ô (dùng holder session để tìm Session khi click)
        s.menu.getActions().clear();
        for (int slot = 0; slot < 54; slot++) {
            final int sl = slot;
            final Session sess = s;
            core.menus().onSlot(p -> handleClick(sess, p, sl, false), slot, s.menu);
            // Các ô không phải offer cũng phải bị chặn; MenuService đã tự chặn toàn bộ click rồi.
        }
        // Chuột phải ở ô tiền để bỏ hết
        core.menus().onSlotRight(p -> handleClick(s, p, s.a.equals(p) ? 4 : 49, true), 4, s.menu);
        core.menus().onSlotRight(p -> handleClick(s, p, s.a.equals(p) ? 4 : 49, true), 49, s.menu);
        core.menus().onSlotRight(Player::closeInventory, 53, s.menu);
        core.menus().onSlot(Player::closeInventory, 53, s.menu);
        // Slot 53 bị OFFER_B dùng; không đặt nút Đóng riêng để giữ 2 bên đối xứng.
    }

    private static String stateVi(String state) {
        switch (state) {
            case "LOCKED": return "Đã khóa";
            case "CONFIRMED": return "Chờ xác nhận";
            case "COMMIT": return "Hoàn tất";
            default: return "Đang mở";
        }
    }

    private ItemStack button(String type) {
        switch (type) {
            case "LOCK":
                return EcoUi.icon(EcoUi.material("YELLOW_STAINED_GLASS_PANE"), "§eKhóa",
                        List.of("§7Bấm để khóa phần của bạn", "§7Thay đổi đồ sẽ mở khóa cả hai"));
            case "LOCKED":
                return EcoUi.icon(EcoUi.material("LIME_STAINED_GLASS_PANE"), "§aĐã khóa",
                        List.of("§7Cả hai đã khóa", "§7Dùng nút Xác nhận ở giữa"));
            case "CONFIRM":
                return EcoUi.icon(EcoUi.material("EMERALD_BLOCK"), "§aXác nhận",
                        List.of("§7Cần cả hai khóa trước", "§7Chờ 3 giây trước khi chốt"));
            default:
                return EcoUi.icon(EcoUi.material("RED_STAINED_GLASS_PANE"), "§cHủy",
                        List.of("§7Hoàn trả toàn bộ đồ và tiền"));
        }
    }

    private void resetLocks(Session s) {
        s.lockA = false; s.lockB = false; s.confirmA = false; s.confirmB = false;
        s.state = "OPEN";
        s.confirmStartedAt = 0L;
    }

    // ===================== CLICK =====================

    private void handleClick(Session s, Player p, int slot, boolean rightClick) {
        if (s == null || s.busy || p == null) return;
        boolean isA = p.equals(s.a);
        boolean isB = p.equals(s.b);
        if (!isA && !isB) return;
        int[] mySlots = isA ? OFFER_A : OFFER_B;
        List<ItemStack> myOffer = isA ? s.offerA : s.offerB;

        int lockSlot = isA ? 13 : 40;
        if (slot == lockSlot) {
            if (s.lockA && s.lockB) {
                plugin.msg(p, "§eĐã khóa — bấm Xác nhận (ô giữa) khi sẵn sàng.");
                return;
            }
            if (isA) s.lockA = !s.lockA; else s.lockB = !s.lockB;
            if (s.lockA && s.lockB) {
                s.state = "LOCKED";
                plugin.msg(s.a, "§aCả hai đã khóa. Bấm Xác nhận trong 3 giây tới.");
                plugin.msg(s.b, "§aCả hai đã khóa. Bấm Xác nhận trong 3 giây tới.");
            }
            plugin.adapter().playSound(p, "UI_BUTTON_CLICK", 1f, 1f);
            render(s);
            return;
        }
        int moneySlot = isA ? 4 : 49;
        if (slot == moneySlot) {
            if (s.lockA && s.lockB) return;
            double bal = core.economy().getBalance(p.getUniqueId());
            int cur = isA ? s.moneyA : s.moneyB;
            if (rightClick) {
                cur = 0;
            } else {
                int step = Math.max(1, (int) (bal * 0.1));
                int next = cur + step;
                if (next > bal) next = (int) bal;
                cur = next;
            }
            if (isA) s.moneyA = cur; else s.moneyB = cur;
            resetLocks(s);
            render(s);
            plugin.adapter().playSound(p, "UI_BUTTON_CLICK", 1f, 1f);
            return;
        }
        if (slot == 22) {
            if (!(s.lockA && s.lockB)) {
                plugin.msg(p, "§cCả hai cần khóa trước khi xác nhận.");
                plugin.adapter().playSound(p, "ENTITY_VILLAGER_NO", 1f, 1f);
                return;
            }
            long delay = plugin.getConfig().getLong("trade.confirm-delay-seconds", 3L) * 1000L;
            if (isA) s.confirmA = true; else s.confirmB = true;
            plugin.adapter().playSound(p, "UI_BUTTON_CLICK", 1f, 1f);
            if (s.confirmA && s.confirmB) {
                if (s.confirmStartedAt == 0L) whereStartedCheck(s, delay);
            } else {
                plugin.msg(p, "§7Đã xác nhận — chờ đối phương...");
            }
            render(s);
            return;
        }
        if (slot == 31) {
            cancel(s, "Hủy giao dịch");
            return;
        }
        // Vùng offer của chính mình: MenuService chặn click thường → thêm/bớt bằng click trái (thêm đồ trên tay) / chuột phải (bỏ món cuối)
        int myIdx = -1;
        for (int i = 0; i < mySlots.length; i++) if (mySlots[i] == slot) myIdx = i;
        if (myIdx < 0) return;
        if (s.lockA && s.lockB) {
            plugin.msg(p, "§cĐã khóa — không thể thay đổi. Hủy hoặc mở khóa trước.");
            return;
        }
        if (rightClick && myIdx < myOffer.size()) {
            ItemStack back = myOffer.remove(myIdx);
            if (!giveOrMail(p, back)) return;
            resetLocks(s);
            render(s);
            return;
        }
        ItemStack hand = p.getInventory().getItemInMainHand();
        if (hand == null || hand.getType().isAir()) {
            if (myIdx < myOffer.size()) {
                ItemStack back = myOffer.remove(myIdx);
                if (!giveOrMail(p, back)) return;
                resetLocks(s);
                render(s);
            }
            return;
        }
        if (ItemLock.isBlocked(hand)) {
            plugin.msg(p, "§cVật phẩm đã khóa (/khoa) hoặc soulbound — không thể giao dịch.");
            return;
        }
        if (myIdx < myOffer.size() || myOffer.size() >= mySlots.length) {
            plugin.msg(p, "§cÔ này đã có đồ hoặc đủ 12 món — chuột phải để lấy lại.");
            return;
        }
        myOffer.add(hand.clone());
        p.getInventory().setItemInMainHand(null);
        resetLocks(s);
        render(s);
        plugin.adapter().playSound(p, "UI_BUTTON_CLICK", 1f, 1f);
    }

    private void whereStartedCheck(Session s, long delay) {
        s.confirmStartedAt = System.currentTimeMillis();
        s.state = "CONFIRMED";
        plugin.msg(s.a, "§eĐã xác nhận cả hai — chốt sau " + (delay / 1000) + " giây...");
        plugin.msg(s.b, "§eĐã xác nhận cả hai — chốt sau " + (delay / 1000) + " giây...");
        render(s);
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (sessionOf(s.a) != s || sessionOf(s.b) != s) return;
            if (!(s.confirmA && s.confirmB && s.lockA && s.lockB)) return;
            commit(s);
        }, delay / 50L);
    }

    // ===================== COMMIT / CANCEL =====================

    private boolean giveOrMail(Player p, ItemStack item) {
        if (item == null || item.getType().isAir()) return true;
        Map<Integer, ItemStack> left = p.getInventory().addItem(item.clone());
        if (left.isEmpty()) return true;
        for (ItemStack rest : left.values()) {
            store.addMail(p.getUniqueId(), rest, 0, "Túi đồ đầy - vật phẩm trả về");
        }
        plugin.msg(p, "§eTúi đồ đầy — vật phẩm thừa đã gửi vào /hopthu.");
        return true;
    }

    private void commit(Session s) {
        if (s.busy) return;
        s.busy = true;
        s.state = "COMMIT";
        if (!s.a.isOnline() || !s.b.isOnline()) {
            cancel(s, "Người chơi rời đi trước khi chốt");
            return;
        }
        EconomyService econ = core.economy();
        if (econ == null || !econ.isVaultAvailable()) {
            cancel(s, "Vault không khả dụng");
            return;
        }
        EconomyStore.Escrow esc = new EconomyStore.Escrow();
        esc.tradeId = s.id;
        esc.a = s.a.getUniqueId();
        esc.b = s.b.getUniqueId();
        esc.moneyA = s.moneyA;
        esc.moneyB = s.moneyB;
        esc.time = System.currentTimeMillis();
        for (ItemStack it : s.offerA) esc.itemsA.add(EconomyStore.encodeItem(it));
        for (ItemStack it : s.offerB) esc.itemsB.add(EconomyStore.encodeItem(it));
        EconomyStore.Escrow stored = esc;
        store.putEscrow(stored);

        TradeEscrowLogic.Wallet wallet = new TradeEscrowLogic.Wallet() {
            @Override public boolean withdraw(UUID uuid, double amount, String reason) { return econ.withdraw(uuid, amount, reason).isSuccess(); }
            @Override public boolean deposit(UUID uuid, double amount, String reason) { return econ.deposit(uuid, amount, reason).isSuccess(); }
            @Override public double balance(UUID uuid) { return econ.getBalance(uuid); }
        };
        EconomyStore.Escrow escRef = stored;
        if (!TradeEscrowLogic.debit(escRef, true, wallet)) {
            store.refundEscrowSync(escRef);
            cancel(s, "Bên A không đủ tiền");
            return;
        }
        if (!TradeEscrowLogic.debit(escRef, false, wallet)) {
            store.refundEscrowSync(escRef);
            cancel(s, "Bên B không đủ tiền");
            return;
        }
        try {
            List<ItemStack> toB = new ArrayList<>(s.offerA);
            List<ItemStack> toA = new ArrayList<>(s.offerB);
            s.offerA.clear();
            s.offerB.clear();
            s.moneyA = 0;
            s.moneyB = 0;
            for (ItemStack it : toB) giveOrMail(s.b, it);
            for (ItemStack it : toA) giveOrMail(s.a, it);
            escRef.itemsMoved = true;
            if (!TradeEscrowLogic.release(escRef, wallet)) {
                throw new IllegalStateException("release escrow thất bại");
            }
            store.removeEscrow(s.id);
            plugin.msg(s.a, "§aGiao dịch hoàn tất.");
            plugin.msg(s.b, "§aGiao dịch hoàn tất.");
            plugin.adapter().playSound(s.a, "BLOCK_NOTE_BLOCK_CHIME", 1f, 1.2f);
            plugin.adapter().playSound(s.b, "BLOCK_NOTE_BLOCK_CHIME", 1f, 1.2f);
        } catch (Throwable t) {
            plugin.getLogger().warning("Trade commit lỗi: " + t);
            store.refundEscrowSync(escRef);
            plugin.msg(s.a, "§cGiao dịch lỗi — đã hoàn trả qua hộp thư.");
            plugin.msg(s.b, "§cGiao dịch lỗi — đã hoàn trả qua hộp thư.");
        }
        endSession(s);
    }

    /** Hủy giao dịch: trả lại toàn bộ đồ (vào túi hoặc hộp thư) và tiền chưa trừ. */
    public void cancel(Session s, String reason) {
        if (s == null) return;
        synchronized (s) {
            EconomyStore.Escrow esc = store.getEscrow(s.id);
            if (esc != null && !"COMMITTED".equals(esc.state) && !"REFUNDED".equals(esc.state)) {
                store.refundEscrowSync(esc);
            } else {
                for (ItemStack it : s.offerA) if (s.a.isOnline()) giveOrMail(s.a, it); else store.addMail(s.a.getUniqueId(), it, 0, "Hủy giao dịch");
                for (ItemStack it : s.offerB) if (s.b.isOnline()) giveOrMail(s.b, it); else store.addMail(s.b.getUniqueId(), it, 0, "Hủy giao dịch");
            }
            s.offerA.clear();
            s.offerB.clear();
            s.moneyA = 0;
            s.moneyB = 0;
            s.state = "CANCELLED";
            if (s.a.isOnline()) plugin.msg(s.a, "§c" + reason + " — đã trả lại đồ/tiền.");
            if (s.b.isOnline()) plugin.msg(s.b, "§c" + reason + " — đã trả lại đồ/tiền.");
            plugin.adapter().playSound(s.a, "ENTITY_VILLAGER_NO", 1f, 1f);
            plugin.adapter().playSound(s.b, "ENTITY_VILLAGER_NO", 1f, 1f);
            endSession(s);
        }
    }

    private void endSession(Session s) {
        sessions.remove(s.id);
        byPlayer.remove(s.a.getUniqueId());
        byPlayer.remove(s.b.getUniqueId());
        s.busy = false;
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (s.a.isOnline() && core.menus().holderOf(s.a.getOpenInventory().getTopInventory().getHolder()) == s.menu)
                s.a.closeInventory();
            if (s.b.isOnline() && core.menus().holderOf(s.b.getOpenInventory().getTopInventory().getHolder()) == s.menu)
                s.b.closeInventory();
        });
    }

    // ===================== SỰ KIỆN BẢO VỆ =====================

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        Session s = sessionOf(e.getPlayer());
        if (s != null) cancel(s, e.getPlayer().getName() + " thoát");
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        Session s = sessionOf(e.getEntity());
        if (s != null) cancel(s, e.getEntity().getName() + " chết");
    }

    @EventHandler
    public void onClose(InventoryCloseEvent e) {
        if (!(e.getPlayer() instanceof Player p)) return;
        Session s = byPlayer.get(p.getUniqueId());
        if (s == null || s.menu == null) return;
        if (core.menus().holderOf(e.getInventory().getHolder()) != s.menu) return;
        if (s.busy || "COMMITTED".equals(s.state) || "CANCELLED".equals(s.state)) return;
        // Nếu một bên đóng GUI khi chưa chốt -> hủy và hoàn trả (trừ khi đang CONFIRMED chờ chốt)
        if ("CONFIRMED".equals(s.state) || "COMMIT".equals(s.state)) return;
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (sessionOf(s.a) == s || sessionOf(s.b) == s) cancel(s, "Đóng giao diện giao dịch");
        });
    }

    /** Dọn mọi giao dịch treo lúc tắt plugin (hoàn trả tất cả). */
    public void shutdown() {
        for (Session s : new ArrayList<>(sessions.values())) {
            cancel(s, "Máy chủ dừng");
        }
    }

    public void giveOrMailPublic(Player p, ItemStack item) {
        giveOrMail(p, item);
    }
}
