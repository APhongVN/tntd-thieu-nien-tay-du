package vn.tntd.economy;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.inventory.ItemStack;
import vn.aphongvn.phong.api.EconomyService;
import vn.aphongvn.phong.api.ItemCodec;
import vn.aphongvn.phong.core.PhongCore;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Lưu trữ phụ trợ kinh tế qua ModuleDataService của PhongCore (không đọc file DB khác):
 * - escrow giao dịch (ghi TRƯỚC khi trao đồ).
 * - listing chợ.
 * - hộp thư (vật phẩm + tiền trả về).
 * - hạn mức bán NPC theo ngày.
 */
public final class EconomyStore {

    public static final class Listing {
        public String id;
        public UUID seller;
        public String itemBase64;
        public int price;
        public long createdAt;
        public String status = "ACTIVE"; // ACTIVE, SOLD, EXPIRED, CANCELLED
        public UUID buyer;
    }

    public static final class MailEntry {
        public String id;
        public UUID owner;
        public String itemBase64; // rỗng nếu chỉ có tiền
        public int money;
        public long cdDelta; // Công Đức (nếu có) — chỉ cộng vào ví soulbound
        public String note;
        public long time;
    }

    public static final class Escrow {
        public String tradeId;
        public UUID a;
        public UUID b;
        public List<String> itemsA = new ArrayList<>();
        public List<String> itemsB = new ArrayList<>();
        public int moneyA;
        public int moneyB;
        public long time;
        /** OPEN -> DEBITED_A -> LOCKED -> COMMITTED | REFUNDED (IDEA-0681). */
        public String state = "OPEN";
        /** Chỉ hoàn/giải ngân cho bên đã thực sự bị trừ tiền (chống in tiền ISSUE-001). */
        public boolean debitedA;
        public boolean debitedB;
        /** Đã chuyển đồ xong — không gửi mail trả đồ lần nữa nếu lỗi ở bước cộng tiền. */
        public boolean itemsMoved;
    }

    public static final class DailyCap {
        public String date = "";
        public int sold = 0;
    }

    private static final Gson GSON = new Gson();
    private static final Type LISTING_MAP = new TypeToken<Map<String, Listing>>() {}.getType();
    private static final Type MAIL_LIST = new TypeToken<List<MailEntry>>() {}.getType();
    private static final Type ESCROW_MAP = new TypeToken<Map<String, Escrow>>() {}.getType();

    private static final UUID NIL_UUID = new UUID(0L, 0L);
    private final PhongCore core;
    private final Map<String, Listing> listings = new LinkedHashMap<>();
    private final Map<UUID, List<MailEntry>> mail = new ConcurrentHashMap<>();
    private final Map<String, Escrow> escrows = new ConcurrentHashMap<>();
    private volatile boolean loaded = false;

    public EconomyStore(PhongCore core) {
        this.core = core;
    }

    public boolean isLoaded() { return loaded; }

    /** Nạp async từ DB lúc enable (không chặn main thread). */
    public void loadAsync() {
        core.database().readBlockingAsync(NIL_UUID, "economy_market").thenAccept(json -> {
            if (json != null && !json.isEmpty()) {
                try {
                    Map<String, Listing> m = GSON.fromJson(json, LISTING_MAP);
                    if (m != null) synchronized (listings) { listings.clear(); listings.putAll(m); }
                } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongEconomy/src/main/java/vn/tntd/economy/EconomyStore.java", ignored); }
            }
            loaded = true;
        });
        core.database().readBlockingAsync(NIL_UUID, "economy_mail").thenAccept(json -> {
            if (json != null && !json.isEmpty()) {
                try {
                    Map<String, List<MailEntry>> m = GSON.fromJson(json, new TypeToken<Map<String, List<MailEntry>>>() {}.getType());
                    if (m != null) {
                        for (Map.Entry<String, List<MailEntry>> e : m.entrySet()) {
                            try { mail.put(UUID.fromString(e.getKey()), e.getValue()); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongEconomy/src/main/java/vn/tntd/economy/EconomyStore.java", ignored); }
                        }
                    }
                } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongEconomy/src/main/java/vn/tntd/economy/EconomyStore.java", ignored); }
            }
        });
        core.database().readBlockingAsync(NIL_UUID, "economy_escrow").thenAccept(json -> {
            if (json != null && !json.isEmpty()) {
                try {
                    Map<String, Escrow> m = GSON.fromJson(json, ESCROW_MAP);
                    if (m != null) {
                        escrows.clear();
                        escrows.putAll(m);
                        // Phục hồi escrow còn treo từ lần chạy trước
                        for (Escrow esc : new ArrayList<>(escrows.values())) {
                            if ("OPEN".equals(esc.state)) refundEscrowSync(esc);
                        }
                    }
                } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongEconomy/src/main/java/vn/tntd/economy/EconomyStore.java", ignored); }
            }
        });
    }

    public void saveMarket() {
        String json;
        synchronized (listings) { json = GSON.toJson(listings); }
        core.database().put(NIL_UUID, "economy_market", json);
    }

    public void saveMail() {
        // Chặng 7: hộp thư đã chuyển sang bảng SQL `mailbox` — không còn ghi blob JSON.
    }

    public void saveEscrows() {
        core.database().put(NIL_UUID, "economy_escrow", GSON.toJson(escrows));
    }

    public void saveAllAndFlush() {
        synchronized (listings) {
            core.database().putAndFlush(NIL_UUID, "economy_market", GSON.toJson(listings));
        }
        core.database().putAndFlush(NIL_UUID, "economy_escrow", GSON.toJson(escrows));
    }

    // ===================== ITEM SERIALIZE (IDEA-0033: ItemCodec v2, không dùng BukkitObjectInputStream) =====================

    public static String encodeItem(ItemStack item) {
        if (item == null) return "";
        try {
            return vn.aphongvn.phong.api.ItemCodec.encode(item);
        } catch (Throwable t) {
            return "";
        }
    }

    public static ItemStack decodeItem(String base64) {
        if (base64 == null || base64.isEmpty()) return null;
        try {
            return vn.aphongvn.phong.api.ItemCodec.decode(base64);
        } catch (Throwable t) {
            return null;
        }
    }

    // ===================== MARKET (Chặng 7: SQL `market_listings`, fallback RAM khi không có DB) =====================

    private boolean sqlAvailable() {
        return core != null && core.database() != null && core.database().isConnectionOk();
    }

    public List<Listing> activeListings() {
        expireOldListings();
        if (sqlAvailable()) return MarketSql.activeListings(core.database());
        synchronized (listings) {
            List<Listing> out = new ArrayList<>();
            for (Listing l : listings.values()) if ("ACTIVE".equals(l.status)) out.add(l);
            return out;
        }
    }

    public int countActiveBySeller(UUID seller) {
        if (sqlAvailable()) return MarketSql.countActiveBySeller(core.database(), seller);
        synchronized (listings) {
            int n = 0;
            for (Listing l : listings.values()) {
                if ("ACTIVE".equals(l.status) && seller.equals(l.seller)) n++;
            }
            return n;
        }
    }

    public void addListing(Listing l) {
        if (l == null) return;
        if (sqlAvailable()) {
            long expireHours = expireHoursCfg();
            MarketSql.insertListing(core.database(), l, l.createdAt + expireHours * 3600_000L, 0L);
            return;
        }
        synchronized (listings) { listings.put(l.id, l); }
        saveMarket();
    }

    public void addListingWithFee(Listing l, long listingFee) {
        if (l == null) return;
        if (sqlAvailable()) {
            long expireHours = expireHoursCfg();
            MarketSql.insertListing(core.database(), l, l.createdAt + expireHours * 3600_000L, listingFee);
            return;
        }
        addListing(l);
    }

    private long expireHoursCfg() {
        long expireHours = 48L;
        try {
            if (core != null && core.database() != null) {
                String meta = core.database().get(NIL_UUID, "economy_meta");
                if (meta != null && meta.startsWith("expire=")) {
                    expireHours = Long.parseLong(meta.substring("expire=".length()).trim());
                }
            }
        } catch (Throwable ignored) { /* dùng mặc định 48h */ }
        return Math.max(1L, expireHours);
    }

    public Listing getListing(String id) {
        if (sqlAvailable()) return MarketSql.getListing(core.database(), id);
        synchronized (listings) { return listings.get(id); }
    }

    /** Mua listing theo cách nguyên tử: đổi trạng thái trước, chỉ 1 người mua thành công. */
    public boolean markSoldAtomic(String id, UUID buyer) {
        if (sqlAvailable()) return MarketSql.markSoldAtomic(core.database(), id, buyer);
        synchronized (listings) {
            Listing l = listings.get(id);
            if (l == null || !"ACTIVE".equals(l.status)) return false;
            l.status = "SOLD";
            l.buyer = buyer;
            return true;
        }
    }

    /** Hoàn trạng thái ACTIVE nếu bước trừ tiền thất bại. */
    public void revertSold(String id, UUID buyer) {
        if (sqlAvailable()) { MarketSql.revertSold(core.database(), id, buyer); return; }
        synchronized (listings) {
            Listing l = listings.get(id);
            if (l != null && "SOLD".equals(l.status) && buyer.equals(l.buyer)) { l.status = "ACTIVE"; l.buyer = null; }
        }
        saveMarket();
    }

    public void cancelListing(String id) {
        if (sqlAvailable()) { MarketSql.cancelListing(core.database(), id); return; }
        synchronized (listings) {
            Listing l = listings.get(id);
            if (l != null && "ACTIVE".equals(l.status)) l.status = "CANCELLED";
        }
        saveMarket();
    }

    public void expireOldListings() {
        long expireMs = expireHoursCfg() * 3600_000L;
        long now = System.currentTimeMillis();
        if (sqlAvailable()) {
            List<Listing> expired = MarketSql.expireOldListings(core.database(), now);
            for (Listing l : expired) {
                addMail(l.seller, EconomyStore.decodeItem(l.itemBase64), 0, "Hết hạn chợ - trả lại vật phẩm");
            }
            return;
        }
        List<Listing> expired = new ArrayList<>();
        synchronized (listings) {
            for (Listing l : listings.values()) {
                if ("ACTIVE".equals(l.status) && now - l.createdAt > expireMs) {
                    l.status = "EXPIRED";
                    expired.add(l);
                }
            }
        }
        if (!expired.isEmpty()) {
            for (Listing l : expired) {
                addMail(l.seller, EconomyStore.decodeItem(l.itemBase64), 0, "Hết hạn chợ - trả lại vật phẩm");
            }
            saveMarket();
        }
    }

    // ===================== MAIL (Chặng 7: SQL bảng `mailbox`, claimed_at nguyên tử) =====================

    public void addMail(UUID owner, ItemStack item, int money, String note) {
        addMailFull(owner, item, money, 0L, note);
    }

    /** Ghi thư vào SQL `mailbox` (LT + CD + item) — chống nhận trùng nhờ claimed_at IS NULL. */
    public void addMailFull(UUID owner, ItemStack item, long ltDelta, long cdDelta, String note) {
        if (owner == null) return;
        String id = UUID.randomUUID().toString();
        String bytes = encodeItem(item);
        long now = System.currentTimeMillis();
        core.database().insertMail(id, owner, note == null ? "" : note, bytes,
                Math.max(0L, ltDelta), Math.max(0L, cdDelta), note, now, now + 30L * 86_400_000L);
    }

    public void addMailMoney(UUID owner, long ltDelta, String note) {
        addMailFull(owner, null, ltDelta, 0L, note);
    }

    public List<MailEntry> mailOf(UUID owner) {
        List<MailEntry> out = new ArrayList<>();
        for (String[] row : core.database().pendingMail(owner)) {
            MailEntry m = new MailEntry();
            m.id = row[0];
            m.owner = owner;
            m.note = row[1] == null ? "" : row[1];
            m.itemBase64 = row[2] == null ? "" : row[2];
            try { m.money = (int) Math.min(Integer.MAX_VALUE, Long.parseLong(row[3])); } catch (Throwable ignored) { m.money = 0; }
            try { m.cdDelta = Long.parseLong(row[4]); } catch (Throwable ignored) { m.cdDelta = 0L; }
            try { m.time = Long.parseLong(row[6]); } catch (Throwable ignored) { m.time = 0L; }
            out.add(m);
        }
        return out;
    }

    /** Đánh dấu thư đã nhận nguyên tử (chỉ 1 lần thành công cho mỗi id). */
    public boolean claimMail(String mailId) {
        return core.database().claimMailAtomic(mailId);
    }

    public void removeMail(UUID owner, String mailId) {
        core.database().claimMailAtomic(mailId);
    }

    // ===================== ESCROW =====================

    public void putEscrow(Escrow e) {
        escrows.put(e.tradeId, e);
        saveEscrows();
    }

    public Escrow getEscrow(String id) { return escrows.get(id); }

    public void removeEscrow(String id) {
        escrows.remove(id);
        saveEscrows();
    }

    /** Hoàn trả mọi vật phẩm + tiền đã bị trừ của escrow (idempotent, chỉ hoàn bên đã bị trừ). */
    public void refundEscrowSync(Escrow esc) {
        if (esc == null) return;
        EconomyService econ = core.economy();
        TradeEscrowLogic.Wallet wallet = new TradeEscrowLogic.Wallet() {
            @Override public boolean withdraw(UUID uuid, double amount, String reason) {
                if (econ == null) return false;
                return econ.withdraw(uuid, amount, reason).isSuccess();
            }
            @Override public boolean deposit(UUID uuid, double amount, String reason) {
                if (econ == null) return false;
                return econ.deposit(uuid, amount, reason).isSuccess();
            }
            @Override public double balance(UUID uuid) { return econ == null ? 0.0 : econ.getBalance(uuid); }
        };
        boolean changed = TradeEscrowLogic.rollback(esc, wallet);
        if (!changed) return;
        if (!esc.itemsMoved) {
            for (String b64 : esc.itemsA) {
                ItemStack it = decodeItem(b64);
                if (it != null) addMail(esc.a, it, 0, "Hoàn trả giao dịch " + esc.tradeId);
            }
            for (String b64 : esc.itemsB) {
                ItemStack it = decodeItem(b64);
                if (it != null) addMail(esc.b, it, 0, "Hoàn trả giao dịch " + esc.tradeId);
            }
        }
        removeEscrow(esc.tradeId);
    }
}
