package vn.tntd.economy;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import vn.aphongvn.phong.api.EconomyService;
import vn.aphongvn.phong.core.Database;
import vn.aphongvn.phong.core.PhongCore;

import java.util.List;
import java.util.UUID;

/**
 * MailService — logic hộp thư SQL (bảng `mailbox`) — Chặng 7.2 (IDEA-0687).
 * - Nhận từng thư hoặc "Nhận tất cả" (giới hạn số ô trống túi trừ ô nút Đóng — MailRules).
 * - Nguyên tử: UPDATE mailbox SET claimed_at=? WHERE id=? AND claimed_at IS NULL → chỉ 1 lần thành công.
 * - Có cả LT (qua Vault/EconomyService) và CĐ (soulbound, qua MeritStore) và vật phẩm.
 */
public final class MailService {

    /** Kết quả nhận 1 thư (dùng cho GUI + kiểm thử logic). */
    public enum ClaimResult { CLAIMED, ALREADY_CLAIMED, NOT_FOUND, FAILED_DEPOSIT }

    private final PhongEconomyPlugin plugin;
    private final PhongCore core;
    private final EconomyStore store;
    private final MeritStore merit;

    public MailService(PhongEconomyPlugin plugin, PhongCore core, EconomyStore store, MeritStore merit) {
        this.plugin = plugin;
        this.core = core;
        this.store = store;
        this.merit = merit;
    }

    public List<EconomyStore.MailEntry> pending(UUID owner) {
        return store.mailOf(owner);
    }

    public int pendingCount(UUID owner) {
        Database db = core.database();
        return db == null ? 0 : db.countPendingMail(owner);
    }

    /** Số ô trống túi người chơi (tối đa 36 ô chính). */
    public static int freeSlots(Player p) {
        if (p == null) return 0;
        int free = 0;
        for (ItemStack it : p.getInventory().getStorageContents()) {
            if (it == null || it.getType().isAir()) free++;
        }
        return free;
    }

    /** Nhận 1 thư theo id: claim nguyên tử trước, rồi trao LT/CĐ/item; nếu trừ LT lỗi thì hoàn claim. */
    public ClaimResult claimOne(Player p, String mailId) {
        if (p == null || mailId == null) return ClaimResult.NOT_FOUND;
        Database db = core.database();
        if (db == null) return ClaimResult.FAILED_DEPOSIT;
        String[] row = db.pendingMailById(p.getUniqueId(), mailId);
        if (row == null) return ClaimResult.ALREADY_CLAIMED;
        long lt = parseLong(row[3]);
        long cd = parseLong(row[4]);
        if (lt > 0) {
            if (core.economy() == null || !core.economy().isVaultAvailable()) return ClaimResult.FAILED_DEPOSIT;
            EconomyService.Result dep = core.economy().deposit(p.getUniqueId(), lt, "mail_" + mailId);
            if (!dep.isSuccess()) return ClaimResult.FAILED_DEPOSIT;
        }
        if (!db.claimMailAtomic(mailId)) {
            // Người khác vừa nhận trước (click đúp) → hoàn tiền đã cộng (nếu có) để không mất/không in tiền
            if (lt > 0 && core.economy() != null && core.economy().isVaultAvailable()) {
                core.economy().withdraw(p.getUniqueId(), lt, "mail_clawback_" + mailId);
            }
            return ClaimResult.ALREADY_CLAIMED;
        }
        if (cd > 0 && merit != null) merit.add(p.getUniqueId(), cd);
        String bytes = row[2];
        if (bytes != null && !bytes.isEmpty()) {
            ItemStack it = EconomyStore.decodeItem(bytes);
            if (it != null) {
                var left = p.getInventory().addItem(it);
                if (!left.isEmpty()) {
                    for (ItemStack rest : left.values()) {
                        store.addMailFull(p.getUniqueId(), rest, 0L, 0L, "Hộp thư đầy — hoàn lại");
                    }
                }
            }
        }
        return ClaimResult.CLAIMED;
    }

    /** Nhận tất cả trong giới hạn ô trống túi (MailRules.claimAllLimit). Trả số thư đã nhận. */
    public int claimAll(Player p) {
        if (p == null) return 0;
        List<EconomyStore.MailEntry> list = pending(p.getUniqueId());
        if (list.isEmpty()) return 0;
        int free = freeSlots(p);
        int limit = MailRules.claimAllLimit(list.size(), Math.max(0, free));
        int claimed = 0;
        for (EconomyStore.MailEntry m : list) {
            boolean needsSlot = MailRules.needsSlot(m.itemBase64);
            if (needsSlot && claimed >= limit) break;
            ClaimResult r = claimOne(p, m.id);
            if (r == ClaimResult.CLAIMED) claimed++;
            else if (r == ClaimResult.FAILED_DEPOSIT) break;
        }
        return claimed;
    }

    private static long parseLong(String s) {
        try { return Long.parseLong(s); } catch (Throwable t) { return 0L; }
    }
}
