package vn.tntd.bot;

import vn.aphongvn.phong.api.TextStyle;

/** OutputSafetyFilter — bộ lọc an toàn đầu ra AI (Chặng 7.4): tách rõ khỏi AiSafetyLogic nội bộ engine. */
public final class OutputSafetyFilter {

    private OutputSafetyFilter() {}

    public static String sanitize(String text) {
        if (text == null) return "";
        String out = AiSafetyLogic.childSafe(text);
        out = out.replaceAll("(?i)\\b(?:\\d{1,3}\\.){3}\\d{1,3}\\b", "***IP***");
        out = out.replaceAll("(?i)(password|mat khau|matkhau)\\s*[:=]\\s*\\S+", "$1=***");
        return out;
    }

    /** Tiền tố chuẩn của Bot AI trong khung chat Minecraft [TNTD]. */
    public static final String BOT_PREFIX = "✦ [ᴛɴᴛᴅ] ᴛɪᴇ̂ɴ ǫᴜᴀɴ ▸ ";

    /** Chặn mã bold/italic, thẻ MiniMessage thô VÀ toàn bộ ký tự Markdown AI (**, *, _, ~, #, `). */
    public static String stripDangerousFormatting(String text) {
        if (text == null) return "";
        String out = TextStyle.stripBold(text);
        String amp = "&";
        out = out.replace(amp + "l", "").replace(amp + "L", "")
                 .replace(amp + "o", "").replace(amp + "O", "");
        out = out.replaceAll("<[^>]+>", "");
        out = out.replace("**", "")
                 .replace("*", "")
                 .replace("_", "")
                 .replace("~", "")
                 .replace("#", "")
                 .replace("`", "");
        return out.replaceAll("[ \t]{2,}", " ").trim();
    }
}
