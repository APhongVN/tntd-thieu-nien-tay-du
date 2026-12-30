package vn.tntd.economy;

/**
 * Định dạng tiền tệ chuẩn Việt + số học an toàn — IDEA-0709.
 * - Modal: "12.500.000 LT" (chấm ngăn nghìn).
 * - Scoreboard: "12,5 Tr LT" (dấu phẩy thập phân, rút gọn).
 * - addExact/subtractExact có chống tràn long.
 */
public final class CurrencyFormat {

    private CurrencyFormat() {}

    public static final String LT_UNIT = "Linh Thạch";
    public static final String CD_UNIT = "Công Đức";

    /** 12500000 -> "12.500.000 Linh Thạch". Số âm giữ dấu "-". */
    public static String formatModal(long amount) {
        boolean neg = amount < 0;
        // Tránh tràn với Long.MIN_VALUE
        String digits = neg ? Long.toString(amount).substring(1) : Long.toString(amount);
        StringBuilder sb = new StringBuilder(digits.length() + digits.length() / 3);
        int len = digits.length();
        for (int i = 0; i < len; i++) {
            sb.append(digits.charAt(i));
            int remaining = len - i - 1;
            if (remaining > 0 && remaining % 3 == 0) sb.append('.');
        }
        return (neg ? "-" : "") + sb + " " + LT_UNIT;
    }

    /** P46: KHÔNG viết tắt Linh Thạch (hiển thị đầy đủ số có dấu chấm ngăn nghìn). */
    public static String formatScoreboard(long amount) {
        return formatModal(amount);
    }

    private static String oneDecimal(double v) {
        long tenths = Math.round(v * 10.0);
        long whole = tenths / 10;
        long frac = Math.abs(tenths % 10);
        // ngăn nghìn cho phần nguyên
        String w = Long.toString(whole);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < w.length(); i++) {
            sb.append(w.charAt(i));
            int rem = w.length() - i - 1;
            if (rem > 0 && rem % 3 == 0) sb.append('.');
        }
        if (frac == 0) return sb.toString();
        return sb + "," + frac;
    }

    /** Cộng an toàn chống tràn long. */
    public static long addExact(long a, long b) {
        try {
            return Math.addExact(a, b);
        } catch (ArithmeticException e) {
            return b >= 0 ? Long.MAX_VALUE : Long.MIN_VALUE;
        }
    }

    /** Trừ an toàn chống tràn long. */
    public static long subtractExact(long a, long b) {
        try {
            return Math.subtractExact(a, b);
        } catch (ArithmeticException e) {
            return b >= 0 ? Long.MIN_VALUE : Long.MAX_VALUE;
        }
    }

    /** Số dư Công Đức hiển thị: "1.200 CĐ". */
    public static String formatMerit(long merit) {
        boolean neg = merit < 0;
        String digits = neg ? Long.toString(merit).substring(1) : Long.toString(merit);
        StringBuilder sb = new StringBuilder();
        int len = digits.length();
        for (int i = 0; i < len; i++) {
            sb.append(digits.charAt(i));
            int rem = len - i - 1;
            if (rem > 0 && rem % 3 == 0) sb.append('.');
        }
        return (neg ? "-" : "") + sb + " " + CD_UNIT;
    }
}
