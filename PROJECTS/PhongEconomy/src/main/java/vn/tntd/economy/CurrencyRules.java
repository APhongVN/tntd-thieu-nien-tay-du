package vn.tntd.economy;

/**
 * Luật Dual Currency thuần — IDEA-0688.
 * - Linh Thạch (LT): giao dịch được (trade/market/pay).
 * - Công Đức (CĐ): SOULBOUND — TUYỆT ĐỐI không thể chuyển, giao dịch, pay, hay đăng chợ.
 * Mọi hàm ở đây là nguồn sự thật duy nhất cho quy tắc này.
 */
public final class CurrencyRules {

    public enum Currency { LINH_THACH, CONG_DUC }

    private CurrencyRules() {}

    /** Công Đức không bao giờ được phép chuyển giữa người chơi (dù ở kênh nào). */
    public static boolean canTransfer(Currency c) {
        return c == Currency.LINH_THACH;
    }

    public static boolean canTrade(Currency c) { return c == Currency.LINH_THACH; }
    public static boolean canPay(Currency c) { return c == Currency.LINH_THACH; }
    public static boolean canListMarket(Currency c) { return c == Currency.LINH_THACH; }

    /** Cộng Công Đức: không vượt quá MAX_CD, không âm. */
    public static long addMerit(long current, long delta) {
        if (delta <= 0) return Math.max(0L, current);
        long next = CurrencyFormat.addExact(current, delta);
        return Math.min(MAX_MERIT, Math.max(0L, next));
    }

    public static final long MAX_MERIT = 9_999_999_999L;

    /** Trừ Công Đức: trả -1 nếu không đủ, ngược lại trả số dư mới. */
    public static long spendMerit(long current, long cost) {
        if (cost <= 0) return Math.max(0L, current);
        if (current < cost) return -1L;
        return current - cost;
    }

    /** Trừ Linh Thạch an toàn: trả -1 nếu không đủ. */
    public static long spendLt(long balance, long amount) {
        if (amount <= 0) return balance;
        if (balance < amount) return -1L;
        return CurrencyFormat.subtractExact(balance, amount);
    }

    /**
     * Nhận diện tham số người dùng cố truyền Công Đức vào kênh chỉ dành cho Linh Thạch
     * (/pay, /giaodich, /cho ban) → phải bị từ chối ngay (IDEA-0688).
     */
    public static boolean isMeritText(String arg) {
        if (arg == null) return false;
        String low = arg.trim().toLowerCase(java.util.Locale.ROOT);
        if (low.isEmpty()) return false;
        String compact = low.replace(" ", "").replace("_", "");
        return low.contains("công đức") || compact.contains("côngđức") || compact.contains("congduc")
                || low.equals("cđ") || low.equals("cd")
                || low.startsWith("cđ") || low.startsWith("cd:");
    }
}
