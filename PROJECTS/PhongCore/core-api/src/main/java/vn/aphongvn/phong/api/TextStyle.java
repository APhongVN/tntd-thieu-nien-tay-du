package vn.aphongvn.phong.api;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;

import java.text.Normalizer;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * TextStyle - chuẩn hoá chữ small-caps tiếng Việt và ép bold=false, italic=false.
 */
public final class TextStyle {

    private static final Map<Character, Character> SMALL_CAPS = new HashMap<>();

    static {
        String[] pairs = {
                "A", "\u1d00", "B", "\u0299", "C", "\u1d04", "D", "\u1d05", "E", "\u1d07",
                "F", "\ua730", "G", "\u0262", "H", "\u029c", "I", "\u026a", "J", "\u1d0a",
                "K", "\u1d0b", "L", "\u029f", "M", "\u1d0d", "N", "\u0274", "O", "\u1d0f",
                "P", "\u1d18", "Q", "\u01eb", "R", "\u0280", "S", "\ua731", "T", "\u1d1b",
                "U", "\u1d1c", "V", "\u1d20", "W", "\u1d21", "X", "x", "Y", "\u028f", "Z", "\u1d22"
        };
        for (int i = 0; i < pairs.length; i += 2) {
            SMALL_CAPS.put(pairs[i].charAt(0), pairs[i + 1].charAt(0));
        }
    }

    private static volatile boolean keepAccentedUnchanged = true;
    private static volatile boolean forcePlain = false;

    private TextStyle() {}

    public static void setKeepAccentedUnchanged(boolean keep) {
        keepAccentedUnchanged = keep;
    }

    public static boolean isKeepAccentedUnchanged() {
        return keepAccentedUnchanged;
    }

    public static void setForcePlain(boolean plain) {
        forcePlain = plain;
    }

    /**
     * Chuyển ASCII sang small-caps an toàn cho chữ tiếng Việt (ĐẠI TU V2 — FIX T1).
     * - Nếu chuỗi chứa bất kỳ ký tự tiếng Việt có dấu (đ/Đ hoặc dấu tổ hợp) → giữ nguyên 100%
     *   (Unicode không có small-caps tiếng Việt dựng sẵn; biến đổi IPA + combining marks gây tofu/vỡ dấu).
     * - Chỉ chuỗi ASCII thuần (tag/quân hàm OWNER/ADMIN/TNTD) được chuyển small-caps.
     */
    /**
     * Tránh ghép IPA small-caps với ký tự tiếng Việt có dấu (gây tofu/lẫn chữ).
     * Khi chuỗi có dấu tiếng Việt và {@code keepAccentedUnchanged=true} (mặc định), trả nguyên văn tiếng Việt chuẩn.
     */
    public static String smallCaps(String s) {
        if (s == null || s.isEmpty()) return "";
        if (forcePlain) return s;
        if (keepAccentedUnchanged && hasVietnameseDiacritics(s)) return s;
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < 128) {
                Character glyph = SMALL_CAPS.get(Character.toUpperCase(c));
                sb.append(glyph != null ? glyph : c);
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    /** Có chứa ký tự tiếng Việt có dấu (đ/Đ hoặc nguyên âm dấu) — dùng bảo vệ smallCaps. */
    public static boolean hasVietnameseDiacritics(String s) {
        if (s == null) return false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == 'đ' || c == 'Đ') return true;
            if (c > 127) {
                String nfd = Normalizer.normalize(String.valueOf(c), Normalizer.Form.NFD);
                if (nfd.length() > 1) return true;
                if ((c >= 0x0102 && c <= 0x01B0) || (c >= 0x1EA0 && c <= 0x1EF9)) return true;
            }
        }
        return false;
    }

    /**
     * Chuyển chữ cái ASCII sang small-caps VÀ giữ nguyên chữ thường tiếng Việt có dấu
     * (ví dụ: "Thiếu Niên Tây Du" -> "ᴛʜɪếᴜ ɴɪêɴ ᴛâʏ ᴅᴜ") theo chỉ đạo thiết kế P44.
     */
    public static String smallCapsVi(String s) {
        if (s == null || s.isEmpty()) return "";
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\u00A7' && i + 1 < s.length()) {
                if ((s.charAt(i + 1) == 'x' || s.charAt(i + 1) == 'X') && i + 13 < s.length()) {
                    sb.append(s, i, i + 14);
                    i += 13;
                } else {
                    sb.append(s, i, i + 2);
                    i++;
                }
                continue;
            }
            if (c < 128 && Character.isLetter(c)) {
                Character glyph = SMALL_CAPS.get(Character.toUpperCase(c));
                sb.append(glyph != null ? glyph : Character.toLowerCase(c));
            } else if (Character.isLetter(c)) {
                sb.append(Character.toLowerCase(c));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    /** Parse chuỗi legacy/hex GIỮ NGUYÊN mã in đậm (chỉ dùng cho tiêu đề server TAB & tên sách phù chú bậc cao). */
    public static Component legacyAllowBold(String s) {
        if (s == null || s.isEmpty()) return Component.empty();
        String norm = normalizeColorsKeepBold(s);
        try {
            Component parsed = net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer
                    .legacySection().deserialize(norm);
            return parsed.decoration(TextDecoration.ITALIC, TextDecoration.State.FALSE);
        } catch (Throwable ignored) {
            return Component.text(norm).decoration(TextDecoration.ITALIC, TextDecoration.State.FALSE);
        }
    }

    public static String normalizeColorsKeepBold(String s) {
        if (s == null || s.isEmpty()) return "";
        StringBuilder sb = new StringBuilder(s.length() + 16);
        int i = 0;
        while (i < s.length()) {
            char c = s.charAt(i);
            if (c == '&' && i + 8 <= s.length() && s.charAt(i + 1) == '#' && isHex6(s, i + 2)) {
                sb.append('\u00A7').append('x');
                for (int k = 0; k < 6; k++) sb.append('\u00A7').append(Character.toLowerCase(s.charAt(i + 2 + k)));
                i += 8;
                continue;
            }
            if (c == '&' && i + 1 < s.length()) {
                char n = Character.toLowerCase(s.charAt(i + 1));
                if ((n >= '0' && n <= '9') || (n >= 'a' && n <= 'f') || n == 'r' || n == 'k' || n == 'l' || n == 'o' || n == 'n' || n == 'm') {
                    sb.append('\u00A7').append(n);
                    i += 2;
                    continue;
                }
            }
            sb.append(c);
            i++;
        }
        return sb.toString();
    }

    /** Gradient hex inline cho từng ký tự hiển thị (không cắt dấu tiếng Việt rời rạc). */
    public static String gradientHex(String text, String startHex, String endHex, boolean bold) {
        if (text == null || text.isEmpty()) return "";
        int sRgb = Integer.parseInt(startHex.startsWith("#") ? startHex.substring(1) : startHex, 16);
        int eRgb = Integer.parseInt(endHex.startsWith("#") ? endHex.substring(1) : endHex, 16);
        int r1 = (sRgb >> 16) & 0xFF, g1 = (sRgb >> 8) & 0xFF, b1 = sRgb & 0xFF;
        int r2 = (eRgb >> 16) & 0xFF, g2 = (eRgb >> 8) & 0xFF, b2 = eRgb & 0xFF;
        int[] cps = text.codePoints().toArray();
        int len = Math.max(1, cps.length - 1);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cps.length; i++) {
            double t = cps.length <= 1 ? 0.0 : (double) i / len;
            int r = (int) Math.round(r1 + (r2 - r1) * t);
            int g = (int) Math.round(g1 + (g2 - g1) * t);
            int b = (int) Math.round(b1 + (b2 - b1) * t);
            String hex = String.format(Locale.ROOT, "#%02x%02x%02x", r, g, b);
            sb.append(hexTag(hex));
            if (bold) sb.append('\u00A7').append('l');
            sb.appendCodePoint(cps[i]);
        }
        return sb.toString();
    }

    /** Chuẩn hoá mã màu kiểu plugin (&amp; và &amp;#RRGGBB) sang legacy § để hiển thị đúng,
     * đồng thời gỡ mã in đậm legacy. Không phá các dấu &amp; thường không phải mã màu.
     */
    public static String normalizeColors(String s) {
        if (s == null || s.isEmpty()) return "";
        String in = stripBold(s);
        StringBuilder sb = new StringBuilder(in.length() + 16);
        int i = 0;
        while (i < in.length()) {
            char c = in.charAt(i);
            if (c == '&' && i + 8 <= in.length() && in.charAt(i + 1) == '#' && isHex6(in, i + 2)) {
                sb.append('\u00A7').append('x');
                for (int k = 0; k < 6; k++) {
                    sb.append('\u00A7').append(Character.toLowerCase(in.charAt(i + 2 + k)));
                }
                i += 8;
                continue;
            }
            if (c == '&' && i + 1 < in.length()) {
                char n = Character.toLowerCase(in.charAt(i + 1));
                if ((n >= '0' && n <= '9') || (n >= 'a' && n <= 'f') || n == 'r' || n == 'k' || n == 'o' || n == 'n' || n == 'm') {
                    sb.append('\u00A7').append(n);
                    i += 2;
                    continue;
                }
            }
            sb.append(c);
            i++;
        }
        return sb.toString();
    }

    private static boolean isHex6(String s, int start) {
        if (start + 6 > s.length()) return false;
        for (int k = 0; k < 6; k++) {
            char h = s.charAt(start + k);
            boolean ok = (h >= '0' && h <= '9') || (h >= 'a' && h <= 'f') || (h >= 'A' && h <= 'F');
            if (!ok) return false;
        }
        return true;
    }

    /** Ép bold=false, italic=false trên mọi Component (gồm tên vật phẩm và lore).
     *  V2 T1/V3: chuỗi có mã màu legacy §x, &amp; màu hoặc &amp;#RRGGBB được parse thành style thật
     *  để không hiện ký tự màu thô trên màn hình người chơi. */
    public static Component plainStyle(Component c) {
        if (c == null) return Component.empty();
        try {
            if (c instanceof net.kyori.adventure.text.TextComponent tc && tc.children().isEmpty()) {
                String raw = tc.content();
                if (raw != null && (raw.indexOf('\u00A7') >= 0 || raw.indexOf('&') >= 0 || raw.indexOf("&#") >= 0)) {
                    String norm = normalizeColors(raw);
                    if (!norm.equals(raw) || norm.indexOf('\u00A7') >= 0) {
                        Component parsed = net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer
                                .legacySection().deserialize(stripBold(norm));
                        return plainStyle(parsed);
                    }
                }
            }
        } catch (Throwable ignored) { /* serializer chưa có → giữ nguyên component */ }
        Component styled = c.decorations(Map.of(
                TextDecoration.BOLD, TextDecoration.State.FALSE,
                TextDecoration.ITALIC, TextDecoration.State.FALSE
        ));
        if (!styled.children().isEmpty()) {
            java.util.List<Component> kids = new java.util.ArrayList<>();
            for (Component child : styled.children()) {
                kids.add(plainStyle(child));
            }
            return styled.children(kids);
        }
        return styled;
    }

    /** Tạo chuỗi in đậm (dùng qua helper để không rải mã §l thô trong mã nguồn). */
    public static String bold(String s) {
        return "\u00A7l" + (s == null ? "" : s);
    }

    /** Gradient nhiều màu + in đậm + nhấp nháy nhẹ (dùng cho tên tướng/thẻ bài/rank cao). */
    public static String blinkGradient(String text, String startHex, String endHex) {
        String g = gradientHex(text == null ? "" : text, startHex, endHex, true);
        return "\u00A7k|§r " + g + " \u00A7k|§r";
    }

    /** Tạo thẻ màu hex legacy §x§r§r§g§g§b§b từ #RRGGBB (dùng cho tên item/tiêu đề đồng bộ L0). */
    public static String hexTag(String hex) {
        if (hex == null) return "";
        String h = hex.startsWith("#") ? hex.substring(1) : hex;
        if (h.length() != 6) return "";
        StringBuilder sb = new StringBuilder("§x");
        for (int i = 0; i < 6; i++) sb.append('§').append(Character.toLowerCase(h.charAt(i)));
        return sb.toString();
    }

    /** Tạo Component sạch từ chuỗi legacy (§mã màu) — thay cho Component.text("§..."). */
    public static Component legacy(String s) {
        return plainStyle(Component.text(s == null ? "" : s));
    }

    public static Component text(String s, int rgb) {
        return plainStyle(Component.text(s == null ? "" : s).color(TextColor.color(rgb)));
    }

    public static Component smallCapsComponent(String s, int rgb) {
        return text(smallCaps(s), rgb);
    }

    /** Chuẩn hoá tiếng Việt để so khớp: đ/Đ → d, bỏ mọi dấu tổ hợp, chữ thường. */
    public static String normalizeVi(String s) {
        if (s == null) return "";
        String pre = s.replace('Đ', 'D').replace('đ', 'd');
        String n = Normalizer.normalize(pre.toLowerCase(Locale.ROOT), Normalizer.Form.NFD);
        return n.replaceAll("\\p{M}", "").replaceAll("\\s+", " ").trim();
    }

    /** Chuẩn hoá để nhận dạng (bỏ dấu, kể cả đ/Đ → d) — tiện cho so khớp tên tướng. */
    public static String stripAccents(String s) {
        return normalizeVi(s);
    }

    /** Gỡ mã bold legacy (ký hiệu tiết mục + l) khỏi chuỗi (IDEA-0721 — không bold mặc định). */
    public static String stripBold(String s) {
        if (s == null) return "";
        final String sec = String.valueOf('\u00A7');
        return s.replace(sec + "l", "").replace(sec + "L", "")
                .replace("&l", "").replace("&L", "");
    }

    // ===================== WRAP LORE (UỶ QUYỀN SANG LoreComposer — ≤ 15 TỪ/DÒNG) =====================

    /** Số từ tối đa mỗi dòng lore (P46: nâng từ 10 lên 15 từ/dòng). */
    public static final int LORE_MAX_WORDS = LoreComposer.DEFAULT_MAX_WORDS;
    /** Độ rộng ký tự hiển thị an toàn tối đa mỗi dòng lore (P46: 48 ký tự). */
    public static final int LORE_WIDTH_WIDE = LoreComposer.DEFAULT_MAX_CHARS;
    /** @deprecated giữ tên để tương thích; dùng {@link LoreComposer#DEFAULT_MAX_WORDS}. */
    @Deprecated public static final int LORE_WIDTH_NARROW = LoreComposer.DEFAULT_MAX_WORDS;
    @Deprecated public static final int LORE_WIDE_THRESHOLD_LINES = 15;

    /** Đếm độ dài hiển thị (bỏ mã màu §x 14 ký tự và &#RRGGBB). */
    public static int visibleLength(String s) {
        return LoreComposer.visibleLength(s);
    }

    /** Ngắt một dòng dài thành các dòng ≤ maxChars, ưu tiên ngắt ở khoảng trắng, giữ nguyên màu (§x 14 ký tự). */
    public static List<String> wrapLegacy(String line, int maxChars) {
        List<String> out = new ArrayList<>();
        if (line == null) return out;
        int width = Math.max(4, maxChars);
        for (String para : line.split("\n", -1)) {
            String norm = normalizeColors(para);
            String activeColor = "";
            StringBuilder cur = new StringBuilder();
            int curVis = 0;
            int i = 0;
            while (i < norm.length()) {
                char c = norm.charAt(i);
                if (c == '\u00A7' && i + 1 < norm.length()) {
                    if (Character.toLowerCase(norm.charAt(i + 1)) == 'x' && i + 13 < norm.length()) {
                        String code = norm.substring(i, i + 14);
                        activeColor = code;
                        cur.append(code);
                        i += 14;
                    } else {
                        String code = norm.substring(i, i + 2);
                        char k = Character.toLowerCase(code.charAt(1));
                        if (k == 'r') activeColor = "";
                        else if ("0123456789abcdef".indexOf(k) >= 0) activeColor = code;
                        cur.append(code);
                        i += 2;
                    }
                    continue;
                }
                if (curVis >= width) {
                    int sp = cur.lastIndexOf(" ");
                    String head, tail;
                    if (sp > activeColor.length() + 1) {
                        head = cur.substring(0, sp).trim();
                        tail = cur.substring(sp + 1);
                    } else {
                        head = cur.toString();
                        tail = "";
                    }
                    out.add(head);
                    cur = new StringBuilder();
                    if (!activeColor.isEmpty()) cur.append(activeColor);
                    cur.append(tail);
                    curVis = visibleLength(tail);
                }
                cur.append(c);
                curVis++;
                i++;
            }
            String last = cur.toString().trim();
            if (!last.isEmpty()) out.add(last);
        }
        return out;
    }

    /**
     * Ngắt toàn bộ danh sách lore theo quy tắc mới:
     * tối đa 15 TỪ/dòng (giới hạn an toàn 48 ký tự hiển thị), giữ mã màu hex 14 ký tự.
     */
    public static List<String> wrapLore(List<String> lines) {
        return LoreComposer.wrapLines(lines);
    }

    /** Chuyển danh sách dòng lore thô thành List<Component> đã ngắt dòng theo từ + chuẩn hoá màu + ép không bold. */
    public static List<Component> legacyLore(List<String> lines) {
        List<Component> comps = new ArrayList<>();
        for (String s : wrapLore(lines)) comps.add(legacy(s));
        return comps;
    }

    /** Chân trang chuẩn P49 áp dụng thống nhất toàn server [TNTD]. */
    public static final String TNTD_FOOTER = "§8✦ §6[ᴛɴᴛᴅ] ᴛʜɪᴇ̂́ᴜ ɴɪᴇ̂ɴ ᴛᴀ̂ʏ ᴅᴜ §8✦";

    /** Bảng màu phân tầng P49 (không cầu vồng, không trùng màu). */
    public static final String P49_DIVIDER = "#4A5568";
    public static final String P49_SECTION = "#E9C46A";
    public static final String P49_TITLE   = "#8ECAE6";
    public static final String P49_STAT    = "#F4A261";
    public static final String P49_DESC    = "#E2E8F0";

    /** Đường phân cách vàng kim (chỉ dùng khi gọi tường minh, không tự chèn rác vào mọi item). */
    public static final String LORE_SEPARATOR = "§6────────────────────────";

    /**
     * Ngắt dòng tự động (word-wrap) ở độ rộng tối đa đúng 30 ký tự hiển thị mỗi dòng
     * (bỏ qua mã màu § để giữ đều chiều ngang trên cả PC và điện thoại).
     */
    public static List<String> wrap30(String text) {
        return wrapWidth(text, 30);
    }

    public static List<String> wrapWidth(String text, int maxVisible) {
        List<String> out = new ArrayList<>();
        if (text == null || text.isEmpty()) {
            out.add("");
            return out;
        }
        String lastColor = "";
        StringBuilder line = new StringBuilder();
        int visible = 0;
        for (String word : text.split(" ")) {
            String plain = word.replaceAll("§x(§[0-9a-fA-F]){6}|§[0-9a-fk-orA-FK-OR]", "");
            int wLen = plain.length();
            if (visible > 0 && visible + 1 + wLen > maxVisible) {
                out.add(line.toString());
                line.setLength(0);
                if (!lastColor.isEmpty()) line.append(lastColor);
                visible = 0;
            }
            if (visible > 0) {
                line.append(' ');
                visible++;
            }
            line.append(word);
            visible += wLen;
            // Ghi nhận mã màu cuối cùng để giữ màu cho dòng kế tiếp
            java.util.regex.Matcher m = java.util.regex.Pattern
                    .compile("§x(?:§[0-9a-fA-F]){6}|§[0-9a-fk-orA-FK-OR]").matcher(word);
            while (m.find()) {
                String code = m.group();
                lastColor = code.equalsIgnoreCase("§r") ? "" : code;
            }
        }
        if (line.length() > 0) out.add(line.toString());
        return out;
    }

    /**
     * Áp lore lên ItemMeta qua {@link LoreComposer}:
     * wrap theo TỪ (≤15 từ/dòng), không cắt mã hex 14 ký tự, căn đều 2 bên dải ngăn cách.
     */
    public static void setWrappedLore(org.bukkit.inventory.meta.ItemMeta meta, List<Component> raw) {
        LoreComposer.applyComponents(meta, raw);
    }

    /** Dòng biểu đồ chỉ số hoặc đường kẻ: chứa █/░/▬/─/━/═/┤/├. */
    public static boolean isChartLine(String s) {
        return LoreComposer.isPreserveLine(s);
    }

    /** Tuần tự hoá Component về chuỗi legacy § để đo/cắt màu. */
    public static String rawLegacy(Component c) {
        if (c == null) return "";
        try {
            return net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacySection().serialize(c);
        } catch (Throwable ignored) {
            if (c instanceof net.kyori.adventure.text.TextComponent tc) return tc.content();
            return "";
        }
    }
}
