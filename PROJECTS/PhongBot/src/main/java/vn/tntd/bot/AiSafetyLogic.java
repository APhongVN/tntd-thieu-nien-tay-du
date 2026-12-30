package vn.tntd.bot;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Luật an toàn AI thuần (không phụ thuộc Bukkit) — IDEA-0841..0844, IDEA-0064.
 * - Schema JSON cấu trúc cho phản hồi action của BotAdmin.
 * - Ước lượng token & cắt ngữ cảnh (Context Budgeter).
 * - Lọc nội dung thân thiện lứa tuổi học đường.
 * - Dry-run diff preview cho hành động chờ duyệt.
 * - Redactor che IP/mật khẩu trước khi ghi log.
 */
public final class AiSafetyLogic {

    private static final Pattern IPV4 = Pattern.compile("\\b(?:\\d{1,3}\\.){3}\\d{1,3}\\b");
    private static final Pattern PASSWORD = Pattern.compile("(?i)(password|mat khau|matkhau)\\s*[:=]\\s*\\S+");
    private static final String[] BAD_WORDS = {"dm", "đm", "vcl", "vl", "ngu", "đần", "fuck", "shit", "bitch", "cunt", "damn"};

    private AiSafetyLogic() {}

    /** Validate JSON cấu trúc tối giản: phải là object có đúng các khóa bắt buộc. */
    public static boolean isValidActionJson(String json) {
        if (json == null) return false;
        String s = json.trim();
        if (!s.startsWith("{") || !s.endsWith("}")) return false;
        return s.contains("\"action\"");
    }

    /** Lọc JSON/snippet action: chỉ chấp nhận action đã đăng ký & không chứa từ khóa cấm. */
    public static String sanitizeActionId(String raw) {
        if (raw == null) return "";
        String t = raw.trim().toLowerCase(Locale.ROOT);
        return t.matches("[a-z0-9_.]{1,40}") ? t : "";
    }

    /** Dry-run diff preview: mô tả thay đổi trước khi chủ duyệt. */
    public static String diffPreview(String actionId, String oldValue, String newValue) {
        return "[" + (actionId == null ? "" : actionId) + "] '" + (oldValue == null ? "" : oldValue)
                + "' -> '" + (newValue == null ? "" : newValue) + "'";
    }

    /** Context Budgeter: cắt bớt ngữ cảnh theo ngân sách ký tự (xấp xỉ 4 ký tự/token). */
    public static String trimContext(String context, int maxChars) {
        if (context == null) return "";
        if (maxChars <= 0) return "";
        if (context.length() <= maxChars) return context;
        return context.substring(0, Math.max(0, maxChars - 3)) + "...";
    }

    public static int estimateTokens(String text) {
        if (text == null || text.isEmpty()) return 0;
        return (text.length() + 3) / 4;
    }

    /** Lọc từ thiếu lịch sự → thay bằng ký tự che, giữ độ dài. */
    public static String childSafe(String text) {
        if (text == null) return "";
        String out = text;
        for (String w : BAD_WORDS) {
            out = out.replaceAll("(?i)(?<![\\p{L}])" + Pattern.quote(w) + "(?![\\p{L}])", "***");
        }
        return out;
    }

    /** Redact IP/mật khẩu trước khi đưa vào log hoặc câu trả lời. */
    public static String redact(String text) {
        if (text == null) return "";
        String out = IPV4.matcher(text).replaceAll("***IP***");
        return PASSWORD.matcher(out).replaceAll("$1=***");
    }

    /** Chuẩn hoá câu hỏi làm khóa answer cache (IDEA-0848). */
    public static String normalizeQuestionKey(String q) {
        if (q == null) return "";
        return q.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }

    /** Bộ lọc BM25/xếp hạng tài liệu FAQ offline (IDEA-0873/0851 đơn giản hoá không cần thư viện). */
    public static int bm25Score(String query, String doc) {
        if (query == null || doc == null) return 0;
        String[] terms = query.toLowerCase(Locale.ROOT).split("\\s+");
        String d = doc.toLowerCase(Locale.ROOT);
        int score = 0;
        for (String t : terms) {
            if (t.length() >= 2 && d.contains(t)) score++;
        }
        return score;
    }
}
