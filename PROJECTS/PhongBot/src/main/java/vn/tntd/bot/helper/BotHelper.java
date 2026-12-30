package vn.tntd.bot.helper;

import vn.aphongvn.phong.api.ChatFormatter;
import vn.tntd.bot.FaqProvider;

import java.text.Normalizer;
import java.util.Locale;
import java.util.function.Function;

/**
 * BotHelper — phần trợ lý người chơi của PhongBot (Chặng 7.4), tách ranh giới quyền hạn khỏi BotAdmin.
 * CẤM import AdminRegistry/Bukkit.dispatchCommand/performCommand (ArchRulesTest cưỡng chế).
 * Trả lời FAQ/kiến thức công khai + dữ liệu thực server (nếu có provider) và luôn ghi rõ nguồn:
 *   - [Dữ liệu thực server] khi đọc trực tiếp từ plugin/API server
 *   - [FAQ tĩnh — không phải AI] khi trả từ FAQ nội bộ
 * Không bao giờ tuyên bố là AI khi chỉ dùng FAQ tĩnh.
 */
public final class BotHelper {

    public static final String PREFIX = "§a[§bBotHelper-TNTD§a] §f";
    public static final String LIVE_TAG = "§a[Dữ liệu thực server] ";
    public static final String FAQ_TAG = "§7[FAQ tĩnh — không phải AI] ";

    private final FaqProvider faq;
    private final java.util.List<String> allowedTopics;
    private final Function<String, String> liveData;

    public BotHelper(FaqProvider faq, java.util.List<String> allowedTopics) {
        this(faq, allowedTopics, null);
    }

    public BotHelper(FaqProvider faq, java.util.List<String> allowedTopics, Function<String, String> liveData) {
        this.faq = faq;
        this.allowedTopics = allowedTopics == null ? java.util.List.of() : allowedTopics;
        this.liveData = liveData;
    }

    private static String norm(String s) {
        if (s == null) return "";
        return Normalizer.normalize(s.toLowerCase(Locale.ROOT), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }

    /** Xác định chủ đề dữ liệu thực từ câu hỏi; null nếu không phải câu hỏi dữ liệu sống. */
    public static String liveTopicOf(String question) {
        String q = norm(question);
        if (q.isEmpty()) return null;
        if (q.contains("online") || q.contains("dang co bao nhieu") || q.contains("bao nhieu nguoi")
                || q.contains("tps") || q.contains("mspt") || q.contains("trang thai server")
                || q.contains("tinh trang server") || q.contains("he thong") || q.contains("server khoe")) return "status";
        if (q.contains("vi tri") || q.contains("toa do") || q.contains("khu vuc") || q.contains("dang o dau")
                || q.contains("the gioi nao") || q.contains("world")) return "position";
        if (q.contains("tu vi cua toi") || q.contains("cap do cua toi") || q.contains("hang cua toi")
                || q.contains("hero cua toi") || q.contains("tuong cua toi") || q.contains("ho so cua toi")
                || q.contains("toc cua toi") || q.contains("biet danh cua toi") || q.contains("so du")
                || q.contains("bao nhieu linh thach")) return "player";
        if (q.contains("lich boss") || q.contains("boss nao") || q.contains("boss hom nay")) return "boss";
        if (q.contains("ban do") || q.contains("5 coi") || q.contains("coi nao") || q.contains("dich chuyen di dau")) return "worlds";
        if (q.contains("clearlag") || q.contains("backup") || q.contains("bao cao he thong")) return "ops";
        return null;
    }

    /** Câu trả lời dữ liệu thực nếu xác định được chủ đề và provider trả kết quả; null để fallback FAQ. */
    public String answerLive(String question) {
        if (liveData == null) return null;
        String topic = liveTopicOf(question);
        if (topic == null) return null;
        String ans = null;
        try { ans = liveData.apply(topic); } catch (Throwable ignored) { return null; }
        if (ans == null || ans.isBlank()) return null;
        return LIVE_TAG + ans;
    }

    /** Câu trả lời công khai: ưu tiên dữ liệu thực, nếu không thì FAQ có ghi rõ nguồn. Không bao giờ thao tác quyền. */
    public String answerPublic(String question) {
        String q = question == null ? "" : question.trim();
        if (q.isEmpty()) return "Bạn muốn hỏi gì? Ví dụ: /ask trạng thái server, /ask hồ sơ của tôi, /ask boss, /ask craft.";
        String live = answerLive(q);
        if (live != null) return live;
        if (faq != null) {
            String a = faq.answer(q);
            if (a != null && !a.isBlank()) return FAQ_TAG + a;
        }
        return "§7Mình chưa có thông tin cho câu hỏi này. Hãy dùng /tntd hoặc /help.";
    }

    /** Tiền tố hiển thị chuẩn cho BotHelper. */
    public static String decorate(String text) {
        String s = text == null ? "" : text;
        return s.startsWith("§") ? s : (PREFIX + s);
    }

    public java.util.List<String> allowedTopics() { return allowedTopics; }
}
