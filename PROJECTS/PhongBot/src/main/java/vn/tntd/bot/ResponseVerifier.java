package vn.tntd.bot;

import java.util.ArrayList;
import java.util.List;

/**
 * ResponseVerifier — chặn AI bịa lệnh không tồn tại — IDEA-0868.
 * Mọi lệnh /xxx được trích từ câu trả lời AI phải nằm trong danh sách lệnh được phép công khai.
 */
public final class ResponseVerifier {

    public static final String[] ALLOWED_COMMANDS = {
            "tntd", "tuvi", "chontuong", "dotpha", "chieu", "dichchuyen", "nhiemvu",
            "giaodich", "cho", "shop", "hopthu", "khoa", "chetao", "cuonghoa",
            "phongadmin", "tntdguard", "hoi", "lienket", "caidat", "trogiup", "uitest", "boss", "menu", "ecoadmin", "flag",
            // Tên chính tiếng Anh + alias tiếng Anh (ĐẠI TU V2 Gate A7)
            "help", "profile", "settings", "guide", "hero", "cultivation", "breakthrough", "skills", "cast",
            "craft", "enhance", "market", "trade", "lock", "mailbox", "islands", "realms", "journal", "events", "ask", "link",
            "stats", "warps", "quests", "report", "mail", "ah", "baoloi",
            "sell", "sellall", "sellgui", "worth", "enchants", "auraskills", "superenchant", "sebooks", "selist",
            "seinfo", "segui", "pay", "bal", "balance", "spawn", "home", "tpa", "rtp", "ahm", "auctionhouse"
    };

    private ResponseVerifier() {}

    /** Trích các lệnh /xxx (chỉ ký tự a-z0-9_) trong văn bản. */
    public static List<String> extractCommands(String text) {
        List<String> out = new ArrayList<>();
        if (text == null) return out;
        int i = 0;
        while (i < text.length()) {
            if (text.charAt(i) == '/' && i + 1 < text.length() && Character.isLetter(text.charAt(i + 1))) {
                int j = i + 1;
                while (j < text.length() && (Character.isLetterOrDigit(text.charAt(j)) || text.charAt(j) == '_')) j++;
                out.add(text.substring(i + 1, j).toLowerCase());
                i = j;
            } else i++;
        }
        return out;
    }

    public static boolean isKnownCommand(String cmd) {
        if (cmd == null) return false;
        for (String c : ALLOWED_COMMANDS) if (c.equalsIgnoreCase(cmd)) return true;
        return false;
    }

    /** Trả về danh sách lệnh "bịa" (không có trong danh sách cho phép). */
    public static List<String> unknownCommands(String text) {
        List<String> bad = new ArrayList<>();
        for (String c : extractCommands(text)) if (!isKnownCommand(c)) bad.add(c);
        return bad;
    }

    /** Có nên chặn câu trả lời không (chứa lệnh bịa). */
    public static boolean shouldBlock(String text) {
        return !unknownCommands(text).isEmpty();
    }
}
