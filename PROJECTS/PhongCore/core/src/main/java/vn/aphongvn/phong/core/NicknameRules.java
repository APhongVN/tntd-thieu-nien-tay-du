package vn.aphongvn.phong.core;

import java.text.Normalizer;
import java.util.Locale;

/**
 * NicknameRules — kiểm tra biệt danh thuần (không phụ thuộc Bukkit) để test độc lập.
 * Mục tiêu: chặn giả mạo admin, mã màu/JSON/MiniMessage, ký tự điều khiển, tên rỗng/khoảng trắng.
 */
public final class NicknameRules {

    public static final int MIN_LENGTH = 3;
    public static final int MAX_LENGTH = 16;

    public static final class Result {
        public final boolean ok;
        public final String clean;
        public final String message;
        public Result(boolean ok, String clean, String message) {
            this.ok = ok; this.clean = clean; this.message = message;
        }
    }

    private static final String[] RESERVED_WORDS = {
            "admin", "owner", "mod", "moderator", "helper", "staff", "qtv", "quantri",
            "system", "server", "maychu", "congdong", "official", "chinhthuc"
    };
    private static final String[] RESERVED_PHRASES = {
            "phongvn", "aphongvn", "tntd", "thieunientaydu", "botadmin", "bothelper", "phongadmin", "phongguard"
    };

    private NicknameRules() {}

    public static Result validate(String raw) {
        if (raw == null) return new Result(false, "", "Biệt danh không được để trống.");
        if (raw.indexOf('\u00A7') >= 0 || raw.indexOf('&') >= 0 || raw.indexOf('<') >= 0 || raw.indexOf('>') >= 0
                || raw.matches("(?s).*\\p{Cntrl}.*")) {
            return new Result(false, "", "Biệt danh không được chứa mã màu, thẻ lạ hoặc ký tự điều khiển.");
        }
        String s = raw.trim().replaceAll("\\s+", " ");
        if (s.isEmpty()) return new Result(false, "", "Biệt danh không hợp lệ.");
        if (s.length() < MIN_LENGTH || s.length() > MAX_LENGTH) {
            return new Result(false, "", "Biệt danh phải từ " + MIN_LENGTH + " đến " + MAX_LENGTH + " ký tự.");
        }
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            boolean allowed = Character.isLetterOrDigit(c) || c == ' ' || c == '_' || c == '-';
            if (!allowed) return new Result(false, "", "Biệt danh chỉ gồm chữ cái có dấu/không dấu, số, khoảng trắng, _ hoặc -.");
        }
        char prev = 0;
        int run = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = Character.toLowerCase(s.charAt(i));
            if (c == prev) {
                run++;
                if (run > 2) return new Result(false, "", "Biệt danh không được lặp ký tự quá nhiều.");
            } else {
                prev = c;
                run = 0;
            }
        }
        String normalized = normalize(s);
        for (String phrase : RESERVED_PHRASES) {
            if (normalized.contains(phrase)) {
                return new Result(false, "", "Biệt danh chứa từ khóa hệ thống/thương hiệu không được phép.");
            }
        }
        for (String word : RESERVED_WORDS) {
            if (containsWord(normalized, word)) {
                return new Result(false, "", "Biệt danh này gợi mạo danh quản trị viên/hệ thống.");
            }
        }
        return new Result(true, s, "Hợp lệ");
    }

    /** Chuẩn hóa: bỏ dấu tiếng Việt, chữ thường, chỉ giữ chữ+số để chống mạo danh kiểu Admin / Adm1n. */
    public static String normalize(String raw) {
        if (raw == null) return "";
        String pre = raw.replace('Đ', 'D').replace('đ', 'd');
        String nfd = Normalizer.normalize(pre, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < nfd.length(); i++) {
            char c = nfd.charAt(i);
            if (Character.isLetterOrDigit(c)) {
                char folded = switch (Character.toLowerCase(c)) {
                    case '0' -> 'o';
                    case '1' -> 'i';
                    case '3' -> 'e';
                    case '4' -> 'a';
                    case '5' -> 's';
                    case '7' -> 't';
                    case '8' -> 'b';
                    default -> Character.toLowerCase(c);
                };
                sb.append(folded);
            }
        }
        return sb.toString();
    }

    private static boolean containsWord(String normalized, String word) {
        int from = 0;
        while (true) {
            int idx = normalized.indexOf(word, from);
            if (idx < 0) return false;
            // Tránh chặn oan từ dài hơn: chấp nhận nếu đứng riêng hoặc là phần đầu/cuối rõ ràng
            boolean leftOk = idx == 0 || !Character.isLetter(normalized.charAt(idx - 1));
            int end = idx + word.length();
            boolean rightOk = end >= normalized.length() || !Character.isLetter(normalized.charAt(end));
            if (leftOk && rightOk) return true;
            if (word.length() >= 5 && idx > 0 && idx + word.length() == normalized.length()) return true;
            from = idx + 1;
        }
    }
}
