package vn.aphongvn.phong.api;

import net.kyori.adventure.text.Component;

import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * ColorSanitizer — chuẩn hóa và chặn rò rỉ mã màu thô (&#RRGGBB, <minimessage>, &code, bold/italic mặc định)
 * ở mọi đường xuất văn bản (chat, title, actionbar, hologram, GUI).
 */
public final class ColorSanitizer {

    private static final Pattern MINI_HEX = Pattern.compile("<#([0-9a-fA-F]{6})>");
    private static final Pattern MINI_TAG = Pattern.compile("</?([a-zA-Z0-9_:#-]+)>");
    private static final Pattern RAW_AMP_HEX = Pattern.compile("&#([0-9a-fA-F]{6})");
    private static final Pattern RAW_SECTION_HEX = Pattern.compile("§x(?:§[0-9a-fA-F]){6}", Pattern.CASE_INSENSITIVE);

    private static final Map<String, String> MINI_COLORS = Map.ofEntries(
            Map.entry("black", "§0"),
            Map.entry("dark_blue", "§1"),
            Map.entry("dark_green", "§2"),
            Map.entry("dark_aqua", "§3"),
            Map.entry("dark_red", "§4"),
            Map.entry("dark_purple", "§5"),
            Map.entry("gold", "§6"),
            Map.entry("gray", "§7"),
            Map.entry("grey", "§7"),
            Map.entry("dark_gray", "§8"),
            Map.entry("dark_grey", "§8"),
            Map.entry("blue", "§9"),
            Map.entry("green", "§a"),
            Map.entry("aqua", "§b"),
            Map.entry("red", "§c"),
            Map.entry("light_purple", "§d"),
            Map.entry("yellow", "§e"),
            Map.entry("white", "§f"),
            Map.entry("reset", "§r")
    );

    private ColorSanitizer() {}

    /** Chuyển mọi thẻ MiniMessage màu sắc phổ biến sang § legacy, loại bỏ bold/italic. */
    public static String miniToLegacy(String raw) {
        if (raw == null || raw.isEmpty()) return "";
        Matcher hm = MINI_HEX.matcher(raw);
        StringBuffer hb = new StringBuffer();
        while (hm.find()) {
            hm.appendReplacement(hb, Matcher.quoteReplacement(TextStyle.hexTag(hm.group(1))));
        }
        hm.appendTail(hb);
        Matcher tm = MINI_TAG.matcher(hb.toString());
        StringBuffer tb = new StringBuffer();
        while (tm.find()) {
            String full = tm.group(0);
            String tag = tm.group(1).toLowerCase(Locale.ROOT);
            if (full.startsWith("</")) {
                tm.appendReplacement(tb, Matcher.quoteReplacement("§r"));
            } else {
                String col = MINI_COLORS.get(tag);
                // Không xóa tag lạ kiểu <tên người chơi> nếu có dấu cách, chỉ xóa tag màu/định dạng Known
                if (col != null) {
                    tm.appendReplacement(tb, Matcher.quoteReplacement(col));
                } else if (isKnownFormatTag(tag)) {
                    tm.appendReplacement(tb, "");
                } else {
                    tm.appendReplacement(tb, Matcher.quoteReplacement(full));
                }
            }
        }
        tm.appendTail(tb);
        return stripStyles(TextStyle.normalizeColors(tb.toString()));
    }

    private static boolean isKnownFormatTag(String tag) {
        return tag.equals("bold") || tag.equals("b")
                || tag.equals("italic") || tag.equals("i") || tag.equals("em")
                || tag.equals("underlined") || tag.equals("u")
                || tag.equals("strikethrough") || tag.equals("st")
                || tag.equals("obfuscated") || tag.equals("obf")
                || tag.startsWith("gradient") || tag.startsWith("color:") || tag.equals("rainbow");
    }

    /** Chặn rò rỉ &#RRGGBB / &code / <color> / bold / italic; giữ nguyên nội dung tiếng Việt có dấu. */
    public static String sanitizeLegacy(String raw) {
        if (raw == null || raw.isEmpty()) return "";
        return miniToLegacy(raw);
    }

    /** Xóa bold/italic legacy nhưng giữ màu. */
    public static String stripStyles(String s) {
        if (s == null || s.isEmpty()) return "";
        return TextStyle.stripBold(s)
                .replace("§o", "").replace("§O", "")
                .replace("&o", "").replace("&O", "");
    }

    /** Kiểm tra chuỗi hiển thị thuần có còn rò rỉ mã màu thô hay không (phục vụ test/linter). */
    public static boolean hasRawColorLeak(String plainRendered) {
        if (plainRendered == null || plainRendered.isEmpty()) return false;
        if (RAW_AMP_HEX.matcher(plainRendered).find()) return true;
        if (RAW_SECTION_HEX.matcher(plainRendered).find()) return true;
        if (plainRendered.contains("§")) return true;
        Matcher tm = MINI_TAG.matcher(plainRendered);
        while (tm.find()) {
            String t = tm.group(1).toLowerCase(Locale.ROOT);
            if (MINI_COLORS.containsKey(t) || isKnownFormatTag(t) || t.startsWith("#")) return true;
        }
        return false;
    }

    /** Tạo Component sạch tuyệt đối (parse màu + không bold + không italic). */
    public static Component safeComponent(String raw) {
        return TextStyle.legacy(sanitizeLegacy(raw));
    }
}
