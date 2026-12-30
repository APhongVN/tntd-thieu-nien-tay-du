package vn.aphongvn.phong.core;

/** Luật xử lý /report thuần — chống spam (tối đa 3 báo cáo/5 phút), làm sạch lý do. */
public final class ReportRules {

    public static final int MAX_REASON_LEN = 200;
    public static final int MAX_PER_WINDOW = 3;
    public static final long WINDOW_MS = 5 * 60_000L;

    private ReportRules() {}

    public static String sanitizeReason(String raw) {
        if (raw == null) return "";
        String s = raw.replaceAll("§[0-9a-fk-orA-FK-ORlL]", "")
                .replaceAll("&[0-9a-fk-orA-FK-ORlL]", "")
                .replace('<', ' ')
                .replace('>', ' ')
                .replaceAll("\\s+", " ")
                .trim();
        if (s.length() > MAX_REASON_LEN) s = s.substring(0, MAX_REASON_LEN).trim();
        return s;
    }

    /** Trong cửa sổ hiện tại còn được gửi không (hết cửa sổ thì reset tự động). */
    public static boolean allowSubmit(long windowStart, int countInWindow, long now) {
        if (now - windowStart > WINDOW_MS) return true;
        return countInWindow < MAX_PER_WINDOW;
    }

    /** Cho biết lần gửi ở thời điểm now có phải mở cửa sổ mới không. */
    public static boolean isNewWindow(long windowStart, long now) {
        return now - windowStart > WINDOW_MS;
    }
}
