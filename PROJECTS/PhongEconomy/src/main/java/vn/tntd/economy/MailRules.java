package vn.tntd.economy;

/**
 * Luật hộp thư đơn (idempotent) — IDEA-0687.
 * Mỗi MailEntry chỉ được nhận đúng 1 lần (WHERE claimed_at IS NULL tương đương).
 * Nút "Nhận tất cả" chỉ nhận tối đa số ô trống hiện có (trừ 1 ô dành nút Đóng).
 */
public final class MailRules {

    private MailRules() {}

    public static final int MAIL_GUI_SIZE = 54;
    /** Hàng cuối gồm nút Đóng + Nhận tất cả, bỏ trống khỏi vùng item. */
    public static final int CLOSE_SLOT = 53;
    public static final int CLAIM_ALL_SLOT = 45;
    public static final int ITEM_SLOTS = 45;

    /** Có thể nhận mail này không: chưa claimed, và nếu có item thì cần còn ô trống (hoặc mailbox sẽ giữ nếu túi đầy). */
    public static boolean canClaim(boolean alreadyClaimed) {
        return !alreadyClaimed;
    }

    /** Số mail tối đa được "Nhận tất cả" trong một lần với số ô trống còn lại của túi người chơi. */
    public static int claimAllLimit(int pendingMails, int freeInventorySlots) {
        if (pendingMails <= 0 || freeInventorySlots <= 0) return 0;
        return Math.min(pendingMails, freeInventorySlots);
    }

    /** Mail chỉ có tiền không cần ô trống túi. */
    public static boolean needsSlot(String itemBase64) {
        return itemBase64 != null && !itemBase64.isEmpty();
    }
}
