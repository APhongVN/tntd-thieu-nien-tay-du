package vn.aphongvn.phong.api;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Tiện ích UI/UX thuần (không phụ thuộc Bukkit) — IDEA-0729, 0731, 0738, 0756, 0726.
 * - Escape đầu vào người chơi chống MiniMessage injection (<click:run_command>, <hover>...).
 * - Wrap lore 34–38 ký tự không cắt giữa thẻ MiniMessage.
 * - Bảng màu Đông Phương 8 hex & indicator màu cho người mù màu.
 */
public final class UiText {

    private UiText() {}

    /** Bảng màu Đông Phương 8 hex — IDEA-0726. */
    public static final String C_NGOC_BICH = "#2ECC9A";   // Ngọc Bích
    public static final String C_CHU_SA = "#D9482F";      // Chu Sa
    public static final String C_VANG_CO = "#E6C15A";     // Vàng Cổ
    public static final String C_HUYEN_THACH = "#3B3F52"; // Huyền Thạch
    public static final String C_NGOC_LAM = "#4FB3E8";    // Ngọc Lam
    public static final String C_TU_DANG = "#9B5DE5";     // Tử Đằng
    public static final String C_HONG_LIEN = "#FF7AA8";   // Hồng Liên
    public static final String C_TRANG_NGOC = "#F3F1E7";  // Trắng Ngọc

    public static final String[] PALETTE = {
            C_NGOC_BICH, C_CHU_SA, C_VANG_CO, C_HUYEN_THACH,
            C_NGOC_LAM, C_TU_DANG, C_HONG_LIEN, C_TRANG_NGOC
    };

    private static final Pattern TAG_OPEN = Pattern.compile("<[^>]*>");

    /** Escape toàn bộ thẻ MiniMessage trong văn bản người chơi gửi — chống <click:run_command> injection. */
    public static String escapeMiniMessage(String input) {
        if (input == null) return "";
        // Chỉ escape dấu < (và >) thành entity literal để MiniMessage coi là chữ thường.
        return input.replace("<", "\\<").replace(">", "\\>");
    }

    /** Kiểm tra có chứa thẻ nguy hiểm (click/hover/run_command/suggest_command). */
    public static boolean containsDangerousTag(String input) {
        if (input == null) return false;
        String low = input.toLowerCase();
        // bỏ qua thẻ đã được escape bằng dấu \ phía trước (\<click...\>)
        return low.matches(".*(?<!\\\\)<click.*") || low.matches(".*(?<!\\\\)<hover.*")
                || low.matches(".*(?<!\\\\)<run_command.*") || low.matches(".*(?<!\\\\)<suggest_command.*");
    }

    /** Kiểm tra thô (dùng cho escape): có chứa bất kỳ chuỗi run_command nào. */
    public static boolean containsCommandTag(String input) {
        if (input == null) return false;
        String low = input.toLowerCase();
        return low.contains("run_command") || low.contains("<click") || low.contains("<hover")
                || low.contains("<suggest_command");
    }

    /**
     * Wrap văn bản thành các dòng tối đa maxWidth ký tự, không cắt giữa thẻ MiniMessage <...>.
     */
    public static List<String> wrapPreservingTags(String text, int maxWidth) {
        if (text == null || text.isEmpty()) return new ArrayList<>();
        return LoreComposer.wrapWords(text, LoreComposer.DEFAULT_MAX_WORDS, Math.max(16, maxWidth));
    }

    /** Đếm ký tự hiển thị (bỏ thẻ <...>). */
    public static int visibleLen(String s) {
        if (s == null) return 0;
        return TAG_OPEN.matcher(s).replaceAll("").length();
    }

    /** Indicator mù màu: prefix [●]/[▲]/[■] kèm chữ — IDEA-0738, 0756. */
    public static String colorBlindIndicator(String severity) {
        if (severity == null) return "[•] ";
        switch (severity.toLowerCase()) {
            case "ok": case "good": case "success": return "[✓ OK] ";
            case "warn": case "warning": return "[▲ WARN] ";
            case "error": case "bad": case "fail": return "[✖ ERR] ";
            case "info": return "[■ INFO] ";
            default: return "[•] ";
        }
    }

    /** Sinh mã lỗi dạng ERR-XXXX từ hash nhỏ gọn cho EmptyStateItem. */
    public static String errorCode(String context) {
        int h = context == null ? 0 : context.hashCode();
        return String.format("ERR-%04X", Math.abs(h) % 0xFFFF);
    }
}
