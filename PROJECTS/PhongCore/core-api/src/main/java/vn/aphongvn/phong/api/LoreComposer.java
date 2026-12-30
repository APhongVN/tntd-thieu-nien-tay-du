package vn.aphongvn.phong.api;

import net.kyori.adventure.text.Component;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * LoreComposer — bộ dựng lore chuẩn Thiếu Niên Tây Du (P46).
 * Quy tắc:
 *  - Wrap theo TỪ: tối đa 15 từ/dòng và giới hạn độ rộng hiển thị an toàn (48 ký tự).
 *  - Hỗ trợ đúng mã hex legacy 14 ký tự (§x§r§r§g§g§b§b) — không cắt giữa mã gây rò rỉ hex.
 *  - Mọi chữ nội dung/nhãn chính dùng màu trắng (§f); xám (§8) chỉ dành cho đường kẻ/bullet phụ.
 *  - Căn đều độ dài dải ngăn cách & tiêu đề section bằng đúng dòng dài nhất của tooltip.
 */
public final class LoreComposer {

    public static final int DEFAULT_MAX_WORDS = 15;
    public static final int DEFAULT_MAX_CHARS = 48;
    public static final int DEFAULT_WIDTH = 34;
    public static final int DEFAULT_CENTER_PX = 168;

    public static final String RULE_GOLD = "§6";
    public static final String RULE_GRAY = "§8";
    public static final String RULE_CYAN = "§3";
    public static final String NUM_DEFAULT = "§e";
    public static final String NUM_DAMAGE = "§c";
    public static final String NUM_POSITIVE = "§a";
    public static final String NUM_TIME = "§b";
    public static final String LABEL_COLOR = "§f";
    public static final String BODY_COLOR = "§f";

    private static final Pattern NUMBER_PATTERN = Pattern.compile(
            "(?<![0-9A-Za-zÀ-ỹ§#])([+-]?\\d+(?:[.,]\\d+)?(?:\\s?(?:%|/s|s|giây|phút|ngày|giờ|LT|CĐ|HP|MP|Mana|ST|m|x|\\+))?)(?![0-9A-Za-zÀ-ỹ])",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );

    private LoreComposer() {}

    // ===================== COLOR & WIDTH HELPERS =====================

    /** Bỏ toàn bộ mã màu legacy (cả §x§r§r§g§g§b§b 14 ký tự và §code 2 ký tự) và &#RRGGBB / &code. */
    public static String stripColors(String s) {
        if (s == null || s.isEmpty()) return "";
        String norm = TextStyle.normalizeColors(s);
        StringBuilder sb = new StringBuilder(norm.length());
        for (int i = 0; i < norm.length(); ) {
            char c = norm.charAt(i);
            if (c == '\u00A7' && i + 1 < norm.length()) {
                if ((norm.charAt(i + 1) == 'x' || norm.charAt(i + 1) == 'X') && i + 13 < norm.length()) {
                    i += 14;
                    continue;
                }
                i += 2;
                continue;
            }
            sb.append(c);
            i++;
        }
        return sb.toString();
    }

    /** Độ dài hiển thị (số ký tự nhìn thấy sau khi bỏ mã màu §x 14 ký tự và §code 2 ký tự). */
    public static int visibleLength(String s) {
        if (s == null || s.isEmpty()) return 0;
        String norm = TextStyle.normalizeColors(s);
        int n = 0;
        for (int i = 0; i < norm.length(); ) {
            char c = norm.charAt(i);
            if (c == '\u00A7' && i + 1 < norm.length()) {
                if ((norm.charAt(i + 1) == 'x' || norm.charAt(i + 1) == 'X') && i + 13 < norm.length()) {
                    i += 14;
                    continue;
                }
                i += 2;
                continue;
            }
            n++;
            i++;
        }
        return n;
    }

    /** Ước lượng độ rộng theo pixel của font mặc định Minecraft để căn giữa tự nhiên. */
    public static int pixelWidth(String s) {
        String plain = stripColors(s);
        int px = 0;
        for (int i = 0; i < plain.length(); i++) {
            px += charPixelWidth(plain.charAt(i));
        }
        return px;
    }

    private static int charPixelWidth(char c) {
        return switch (c) {
            case 'i', '!', '.', ',', ':', ';', '|', '\'', '`', 'ì', 'í', 'ỉ', 'ĩ', 'ị', '│' -> 2;
            case 'l', 'I' -> 3;
            case ' ', 't', '[', ']', '(', ')', '{', '}', '‹', '›' -> 4;
            case 'f', 'k', '<', '>', '*', '"', 'r' -> 5;
            case 'm', 'w', 'M', 'W', '✦', '❖', '◆', '▸', '►', '»', '«', '→', '➔', '➥', '❤', '⚔', '⌛', '★', '♛', '●', '○', '█', '░', '▰', '▱' -> 7;
            case '─', '━', '═', '▬', '┤', '├', '╋', '╬' -> 6;
            default -> {
                if (c >= 'A' && c <= 'Z') yield 6;
                if (c == 'đ' || c == 'Đ') yield 6;
                yield 6;
            }
        };
    }

    private static int readColorCodeLen(String norm, int idx) {
        if (idx >= norm.length() || norm.charAt(idx) != '\u00A7' || idx + 1 >= norm.length()) return 0;
        char next = Character.toLowerCase(norm.charAt(idx + 1));
        if (next == 'x' && idx + 13 < norm.length()) return 14;
        return 2;
    }

    private static String updateActiveColor(String current, String code) {
        if (code.length() == 14) return code;
        if (code.length() == 2) {
            char k = Character.toLowerCase(code.charAt(1));
            if (k == 'r') return "";
            if ("0123456789abcdef".indexOf(k) >= 0) return code;
        }
        return current;
    }

    // ===================== WRAPPING (BY WORDS, MAX 10 WORDS) =====================

    public static List<String> wrapWords(String text) {
        return wrapWords(text, DEFAULT_MAX_WORDS, DEFAULT_MAX_CHARS);
    }

    /**
     * Ngắt chuỗi theo TỪ: tối đa {@code maxWords} từ/dòng và không vượt {@code maxChars} ký tự hiển thị.
     * Giữ nguyên mã màu đang hoạt động (kể cả hex 14 ký tự) khi sang dòng mới.
     */
    public static List<String> wrapWords(String text, int maxWords, int maxChars) {
        List<String> out = new ArrayList<>();
        if (text == null) return out;
        int wordLimit = Math.max(1, maxWords);
        int charLimit = Math.max(12, maxChars);

        for (String para : text.split("\n", -1)) {
            String norm = TextStyle.normalizeColors(para);
            if (visibleLength(norm) == 0) {
                out.add("");
                continue;
            }
            // Giữ khoảng trắng thụt lề đầu đoạn (nếu có)
            String leadingIndent = extractLeadingSpaces(norm);
            List<Token> tokens = tokenizeWords(norm);
            if (tokens.isEmpty()) {
                out.add("");
                continue;
            }

            StringBuilder cur = new StringBuilder();
            int curWords = 0;
            int curVis = 0;
            String activeColor = "";

            for (Token tok : tokens) {
                if (curWords == 0) {
                    if (!leadingIndent.isEmpty()) {
                        cur.append(leadingIndent);
                        curVis += leadingIndent.length();
                    }
                    // Nếu từ mang màu riêng đầu dòng thì giữ nguyên; nếu không thì kế thừa startColor của từ
                    if (!tok.startsWithColor && !tok.startColor.isEmpty()) cur.append(tok.startColor);
                    else if (!tok.startsWithColor && !activeColor.isEmpty()) cur.append(activeColor);
                    cur.append(tok.raw);
                    curWords = 1;
                    curVis += tok.visLen;
                    activeColor = tok.endColor;
                } else {
                    boolean wouldOverflowWords = curWords + 1 > wordLimit;
                    boolean wouldOverflowChars = curVis + 1 + tok.visLen > charLimit;
                    if (wouldOverflowWords || wouldOverflowChars) {
                        out.add(cur.toString());
                        cur = new StringBuilder();
                        if (!leadingIndent.isEmpty()) {
                            cur.append(leadingIndent);
                            curVis = leadingIndent.length();
                        } else {
                            curVis = 0;
                        }
                        if (!tok.startsWithColor && !tok.startColor.isEmpty()) cur.append(tok.startColor);
                        else if (!tok.startsWithColor && !activeColor.isEmpty()) cur.append(activeColor);
                        cur.append(tok.raw);
                        curWords = 1;
                        curVis += tok.visLen;
                        activeColor = tok.endColor;
                    } else {
                        cur.append(' ').append(tok.raw);
                        curWords++;
                        curVis += 1 + tok.visLen;
                        activeColor = tok.endColor;
                    }
                }
            }
            if (curWords > 0) out.add(cur.toString());
        }
        return out;
    }

    /** Ngắt danh sách dòng lore — giữ nguyên separator/tiêu đề căn giữa/biểu đồ/dòng trống. */
    public static List<String> wrapLines(List<String> lines) {
        return wrapLines(lines, DEFAULT_MAX_WORDS, DEFAULT_MAX_CHARS);
    }

    public static List<String> wrapLines(List<String> lines, int maxWords, int maxChars) {
        List<String> out = new ArrayList<>();
        if (lines == null) return out;
        for (String line : lines) {
            if (line == null) continue;
            String norm = TextStyle.normalizeColors(line);
            if (isPreserveLine(norm)) {
                out.add(norm);
            } else {
                out.addAll(wrapWords(norm, maxWords, maxChars));
            }
        }
        return out;
    }

    private static String extractLeadingSpaces(String norm) {
        StringBuilder spaces = new StringBuilder();
        for (int i = 0; i < norm.length(); ) {
            int codeLen = readColorCodeLen(norm, i);
            if (codeLen > 0) {
                i += codeLen;
                continue;
            }
            if (norm.charAt(i) == ' ') {
                spaces.append(' ');
                i++;
            } else {
                break;
            }
        }
        // Giới hạn thụt lề tự lặp khi sang dòng để tránh ăn hết chiều ngang
        return spaces.length() > 6 ? spaces.substring(0, 6) : spaces.toString();
    }

    private static final class Token {
        final String raw;
        final int visLen;
        final boolean startsWithColor;
        final String startColor;
        final String endColor;

        Token(String raw, int visLen, boolean startsWithColor, String startColor, String endColor) {
            this.raw = raw;
            this.visLen = visLen;
            this.startsWithColor = startsWithColor;
            this.startColor = startColor;
            this.endColor = endColor;
        }
    }

    private static List<Token> tokenizeWords(String norm) {
        List<Token> out = new ArrayList<>();
        String activeColor = "";
        int i = 0;
        int n = norm.length();
        while (i < n) {
            // Bỏ qua khoảng trắng nhưng vẫn ghi nhớ mã màu đứng trước khoảng trắng
            while (i < n) {
                int codeLen = readColorCodeLen(norm, i);
                if (codeLen > 0) {
                    activeColor = updateActiveColor(activeColor, norm.substring(i, i + codeLen));
                    i += codeLen;
                } else if (Character.isWhitespace(norm.charAt(i))) {
                    i++;
                } else {
                    break;
                }
            }
            if (i >= n) break;

            StringBuilder raw = new StringBuilder();
            String startColor = activeColor;
            int vis = 0;
            boolean explicitColorAtStart = false;
            boolean seenVis = false;
            while (i < n && !Character.isWhitespace(norm.charAt(i))) {
                int codeLen = readColorCodeLen(norm, i);
                if (codeLen > 0) {
                    String code = norm.substring(i, i + codeLen);
                    if (!seenVis) explicitColorAtStart = true;
                    activeColor = updateActiveColor(activeColor, code);
                    raw.append(code);
                    i += codeLen;
                } else {
                    raw.append(norm.charAt(i));
                    vis++;
                    seenVis = true;
                    i++;
                }
            }
            if (vis > 0) {
                out.add(new Token(raw.toString(), vis, explicitColorAtStart, startColor, activeColor));
            }
        }
        return out;
    }

    /** Dòng không được cắt: dòng trống, biểu đồ, separator, dòng căn giữa nhiều khoảng trắng, dòng bullet ngắn. */
    public static boolean isPreserveLine(String norm) {
        if (norm == null) return true;
        int vis = visibleLength(norm);
        if (vis == 0) return true;
        String plain = stripColors(norm);
        if (plain.startsWith("  ") && plain.trim().length() <= 32 && countLeadingSpaces(plain) >= 4) return true;
        if (plain.indexOf('█') >= 0 || plain.indexOf('░') >= 0 || plain.indexOf('▬') >= 0
                || plain.indexOf('─') >= 0 || plain.indexOf('━') >= 0 || plain.indexOf('═') >= 0
                || plain.indexOf('┤') >= 0 || plain.indexOf('├') >= 0
                || plain.contains("=|= ") || plain.contains("|=—") || plain.contains("—=|")) {
            return true;
        }
        return false;
    }

    private static int countLeadingSpaces(String s) {
        int i = 0;
        while (i < s.length() && s.charAt(i) == ' ') i++;
        return i;
    }

    // ===================== STYLING & STRUCTURE HELPERS =====================

    /** Tô màu các con số (kèm %, giây, LT, +N, -N…) khác màu chữ thường mà không phá mã màu đã có. */
    public static String highlightNumbers(String input, String numberColor) {
        if (input == null || input.isEmpty()) return "";
        String norm = TextStyle.normalizeColors(input);
        String nCol = (numberColor == null || numberColor.isEmpty()) ? NUM_DEFAULT : TextStyle.normalizeColors(numberColor);

        StringBuilder out = new StringBuilder(norm.length() + 16);
        String activeColor = BODY_COLOR;
        int i = 0;
        while (i < norm.length()) {
            int codeLen = readColorCodeLen(norm, i);
            if (codeLen > 0) {
                String code = norm.substring(i, i + codeLen);
                activeColor = updateActiveColor(activeColor, code);
                out.append(code);
                i += codeLen;
                continue;
            }
            int nextCode = norm.indexOf('\u00A7', i);
            String segment = nextCode >= 0 ? norm.substring(i, nextCode) : norm.substring(i);
            Matcher m = NUMBER_PATTERN.matcher(segment);
            StringBuilder segBuf = new StringBuilder();
            while (m.find()) {
                String match = m.group(1);
                String rep = nCol + match + activeColor;
                m.appendReplacement(segBuf, Matcher.quoteReplacement(rep));
            }
            m.appendTail(segBuf);
            out.append(segBuf);
            i = nextCode >= 0 ? nextCode : norm.length();
        }
        return out.toString();
    }

    /** Tô màu số theo ngữ nghĩa tự động (M007): sát thương đỏ, hồi/tăng xanh ngọc, mana/hồi chiêu lam, tiền/% vàng, khống chế tím. */
    public static String highlightSemantic(String input) {
        if (input == null || input.isEmpty()) return "";
        String lower = input.toLowerCase(Locale.ROOT);
        String col = NUM_DEFAULT;
        if (lower.contains("sát thương") || lower.contains("dame") || lower.contains("công") || lower.contains("tụt") || lower.contains("mất")) {
            col = TextStyle.hexTag("#F43F5E");
        } else if (lower.contains("hồi máu") || lower.contains("máu") || lower.contains("tăng") || lower.contains("hấp thụ") || lower.contains("khiên") || lower.contains("hp")) {
            col = TextStyle.hexTag("#34D399");
        } else if (lower.contains("hồi chiêu") || lower.contains("mana") || lower.contains("giây") || lower.contains("phút") || lower.contains("tốc")) {
            col = TextStyle.hexTag("#38BDF8");
        } else if (lower.contains("choáng") || lower.contains("làm chậm") || lower.contains("đóng băng") || lower.contains("khống chế") || lower.contains("độc")) {
            col = TextStyle.hexTag("#C084FC");
        } else if (lower.contains("lt") || lower.contains("linh thạch") || lower.contains("giá") || lower.contains("tỉ lệ") || lower.contains("%")) {
            col = TextStyle.hexTag("#FACC15");
        }
        return highlightNumbers(input, col);
    }

    /** Thanh tiến độ dạng `█████░░░░░` (dùng trong /profile, /stats, /enhance, /quests). */
    public static String progressBar(double current, double max, int segments, String filledColor, String emptyColor) {
        int n = Math.max(4, Math.min(24, segments));
        double ratio = max <= 0 ? 0.0 : Math.max(0.0, Math.min(1.0, current / max));
        int filled = (int) Math.round(ratio * n);
        String fc = filledColor == null ? "§a" : TextStyle.normalizeColors(filledColor);
        String ec = emptyColor == null ? "§8" : TextStyle.normalizeColors(emptyColor);
        return fc + "█".repeat(filled) + ec + "░".repeat(n - filled);
    }

    /** Khuôn 1: Vũ khí chuẩn TNTD (M006). */
    public static List<String> weaponBlock(String rarityHex, String rarityBadge, String heroName,
                                           List<String> stats, List<String> skillSummaries,
                                           List<String> passives, List<String> hints) {
        List<String> out = new ArrayList<>();
        out.add(typeTag("VŨ KHÍ", rarityHex) + " §8· " + rarityBadge);
        if (heroName != null && !heroName.isBlank()) {
            out.add(kv("Tướng sử dụng", heroName, "§7", "§f"));
        }
        if (stats != null && !stats.isEmpty()) {
            out.add(ornateSection("Chỉ Số", "§6", "§b", 30));
            for (String s : stats) out.add(indent("§7" + highlightSemantic(s), 1));
        }
        if (passives != null && !passives.isEmpty()) {
            out.add(ornateSection("Nội Tại", "§6", "§d", 30));
            for (String p : passives) out.add(indent("§d✦ §7" + highlightSemantic(p), 1));
        }
        if (skillSummaries != null && !skillSummaries.isEmpty()) {
            out.add(ornateSection("Kỹ Năng", "§6", "§b", 30));
            for (String sk : skillSummaries) out.add(indent(sk, 1));
        }
        if (hints != null && !hints.isEmpty()) {
            out.add(divider(RULE_GRAY, 28));
            for (String h : hints) out.add(h);
        }
        return out;
    }

    /** Khuôn 2: Giáp/Trang bị chuẩn TNTD (M006). */
    public static List<String> armorBlock(String tagLabel, String rarityHex, String rarityBadge,
                                          List<String> stats, List<String> setBonus, List<String> drops, String footer) {
        List<String> out = new ArrayList<>();
        out.add(typeTag(tagLabel, rarityHex) + " §8· " + rarityBadge);
        if (stats != null && !stats.isEmpty()) {
            out.add(section("Chỉ Số", "§8", "§6", 28));
            for (String s : stats) out.add(indent("§6◆ §7" + highlightSemantic(s), 1));
        }
        if (setBonus != null && !setBonus.isEmpty()) {
            out.add(section("Bộ Trang Bị", "§8", "§b", 28));
            for (String b : setBonus) out.add(indent("§b✦ §7" + highlightSemantic(b), 1));
        }
        if (drops != null && !drops.isEmpty()) {
            out.add(section("Nguồn Rơi", "§8", "§7", 28));
            for (String d : drops) out.add(indent("§7• " + d, 1));
        }
        if (footer != null && !footer.isBlank()) {
            out.add(divider(RULE_GRAY, 26));
            out.add(footer);
        }
        return out;
    }

    /** Khuôn 4: Sách phù chú chuẩn TNTD (M006). */
    public static List<String> enchantBookBlock(String tierColor, String tierBadge, String maxLevelRoman, int maxLevel,
                                                String triggerVi, String itemsVi, List<String> descLines, String footerHint) {
        List<String> out = new ArrayList<>();
        out.add(typeTag("PHÙ CHÚ", "#C084FC") + " §8· " + tierColor + tierBadge);
        out.add(kv("Cấp tối đa", maxLevelRoman + " §8(§e" + maxLevel + "§8)", "§7", "§e"));
        out.add(kv("Kích hoạt", triggerVi, "§7", "§b"));
        if (itemsVi != null && !itemsVi.isBlank()) out.add(kv("Trang bị", itemsVi, "§7", "§f"));
        if (descLines != null && !descLines.isEmpty()) {
            out.add(section("Mô Tả", "§8", "§a", 28));
            for (String d : descLines) out.add(indent("§7" + highlightSemantic(d), 1));
        }
        if (footerHint != null && !footerHint.isBlank()) {
            out.add(divider(RULE_GRAY, 26));
            out.add(footerHint);
        }
        return out;
    }

    /** Khuôn 5: Nguyên liệu chuẩn TNTD (M006). */
    public static List<String> materialBlock(String sourceHint, String usageHint) {
        List<String> out = new ArrayList<>();
        out.add(typeTag("NGUYÊN LIỆU", "#38BDF8") + " §8· §7Phẩm vật Tây Du");
        if (usageHint != null && !usageHint.isBlank()) out.add("§7" + usageHint);
        if (sourceHint != null && !sourceHint.isBlank()) out.add(kv("Nguồn rơi", sourceHint, "§7", "§e"));
        return out;
    }

    /** Khuôn 6: Nút GUI chuẩn TNTD (M006). */
    public static List<String> guiButtonBlock(String tag, String hex, List<String> bodyLines, String actionLabel, String actionDesc) {
        List<String> out = new ArrayList<>();
        if (tag != null && !tag.isBlank()) out.add(typeTag(tag, hex));
        if (bodyLines != null) {
            for (String ln : bodyLines) out.add(ln);
        }
        if (actionLabel != null && !actionLabel.isBlank()) {
            out.add(divider(RULE_GRAY, 24));
            out.add(hint(actionLabel, actionDesc == null ? "" : actionDesc));
        }
        return out;
    }

    /** Căn giữa một dòng bằng dấu cách dựa trên ước lượng pixel font Minecraft. */
    public static String center(String text) {
        return center(text, DEFAULT_CENTER_PX);
    }

    public static String center(String text, int targetPx) {
        if (text == null || text.isEmpty()) return "";
        String norm = TextStyle.normalizeColors(text);
        int w = pixelWidth(norm);
        if (w >= targetPx) return norm;
        int spaces = Math.max(0, (targetPx - w) / 8);
        return " ".repeat(spaces) + norm;
    }

    /** Thụt lùi nội dung, giữ nguyên mã màu đứng đầu dòng. */
    public static String indent(String line, int spaces) {
        if (line == null) return "";
        String norm = TextStyle.normalizeColors(line);
        int pad = Math.max(0, spaces);
        return " ".repeat(pad) + norm;
    }

    /** Đường phân cách có chủ đích — mặc định cùng độ rộng DEFAULT_WIDTH với section() để cân đối tuyệt đối. */
    public static String divider(String ruleColor, int dashCount) {
        String col = (ruleColor == null || ruleColor.isEmpty()) ? RULE_GRAY : TextStyle.normalizeColors(ruleColor);
        int w = dashCount <= 0 ? DEFAULT_WIDTH : dashCount;
        return col + "─".repeat(Math.max(4, w));
    }

    /** Tiêu đề khối căn giữa kiểu `──┤ Tiêu đề ├──` (cân pixel thật với divider cùng widthPx). */
    public static String section(String title, String ruleColor, String titleColor, int widthChars) {
        String rCol = (ruleColor == null || ruleColor.isEmpty()) ? RULE_GRAY : TextStyle.normalizeColors(ruleColor);
        String tCol = (titleColor == null || titleColor.isEmpty()) ? "§6" : TextStyle.normalizeColors(titleColor);
        String cleanTitle = TextStyle.normalizeColors(title == null ? "" : title.trim());
        int targetPx = Math.max(4, widthChars) * 6; // 1 dấu ─ = 6px
        int middlePx = pixelWidth("┤ " + cleanTitle + " ├");
        int availPx = Math.max(12, targetPx - middlePx);
        int totalDashes = Math.max(2, Math.round(availPx / 6.0f));
        int left = totalDashes / 2;
        int right = totalDashes - left;
        return rCol + "─".repeat(left) + "┤ " + tCol + cleanTitle + " " + rCol + "├" + "─".repeat(right);
    }

    /** Tiêu đề khối kiểu Buster Sword: `─=| Tiêu đề |=─`. */
    public static String ornateSection(String title, String ruleColor, String titleColor, int widthChars) {
        String rCol = (ruleColor == null || ruleColor.isEmpty()) ? RULE_GOLD : TextStyle.normalizeColors(ruleColor);
        String tCol = (titleColor == null || titleColor.isEmpty()) ? "§b" : TextStyle.normalizeColors(titleColor);
        String cleanTitle = TextStyle.normalizeColors(title == null ? "" : title.trim());
        int titleLen = visibleLength(cleanTitle);
        int avail = Math.max(4, widthChars - titleLen - 6);
        int left = avail / 2;
        int right = avail - left;
        return rCol + "─".repeat(left) + "=| " + tCol + cleanTitle + " " + rCol + "|=" + "─".repeat(right);
    }

    /** Dòng cặp nhãn - giá trị: `  §7Sát Thương: §c35`. */
    public static String kv(String label, String value, String labelColor, String valueColor) {
        String lCol = labelColor == null ? LABEL_COLOR : TextStyle.normalizeColors(labelColor);
        String vCol = valueColor == null ? "§f" : TextStyle.normalizeColors(valueColor);
        return lCol + label + ": " + vCol + value;
    }

    /** Dòng chỉ số kiểu Cửu Tiêu Thần Kiếm: `§7Sát Thương §e→ §a[35]`. */
    public static String kvArrow(String label, String value, String labelColor, String valueColor) {
        String lCol = labelColor == null ? LABEL_COLOR : TextStyle.normalizeColors(labelColor);
        String vCol = valueColor == null ? NUM_POSITIVE : TextStyle.normalizeColors(valueColor);
        return lCol + label + " §e→ §8[" + vCol + value + "§8]";
    }

    public static String bullet(String icon, String iconColor, String text) {
        String iCol = iconColor == null ? "§6" : TextStyle.normalizeColors(iconColor);
        return iCol + icon + " " + TextStyle.normalizeColors(text == null ? "" : text);
    }

    /** Căn đều toàn bộ đường kẻ/section theo độ rộng pixel của dòng dài nhất trong lore (tránh tràn hoặc hụt hai bên). */
    public static List<String> alignEqualWidth(List<String> lines) {
        if (lines == null || lines.isEmpty()) return new ArrayList<>();
        int maxPx = 156;
        for (String line : lines) {
            if (line == null) continue;
            String plain = stripColors(line).trim();
            if (plain.isEmpty()) continue;
            if (isPureDivider(plain) || isSectionHeader(plain)) continue;
            int w = pixelWidth(line);
            if (w > maxPx) maxPx = w;
        }
        // Làm tròn lên bội số của 6px (1 dấu ─ = 6px) để mọi dải ngăn cách thẳng hàng tuyệt đối
        int dashTarget = Math.max(26, Math.min(54, (int) Math.ceil(maxPx / 6.0)));
        List<String> out = new ArrayList<>(lines.size());
        for (String line : lines) {
            if (line == null) continue;
            String plain = stripColors(line).trim();
            if (isPureDivider(plain)) {
                String col = leadingColorPrefix(line, RULE_GRAY);
                out.add(col + "─".repeat(dashTarget));
            } else if (isSectionHeader(plain)) {
                out.add(resizeSectionLine(line, dashTarget));
            } else {
                out.add(line);
            }
        }
        return out;
    }

    private static boolean isPureDivider(String plain) {
        if (plain.length() < 6) return false;
        for (int i = 0; i < plain.length(); i++) {
            char c = plain.charAt(i);
            if (c != '─' && c != '━' && c != '═' && c != '▬' && c != ' ') return false;
        }
        return true;
    }

    private static boolean isSectionHeader(String plain) {
        return (plain.contains("┤ ") && plain.contains(" ├")) || (plain.contains("=| ") && plain.contains(" |="));
    }

    private static String leadingColorPrefix(String s, String fallback) {
        String norm = TextStyle.normalizeColors(s);
        int len = readColorCodeLen(norm, 0);
        return len > 0 ? norm.substring(0, len) : fallback;
    }

    private static String resizeSectionLine(String line, int targetDashes) {
        int leftIdx = line.indexOf("┤ ");
        int rightIdx = line.indexOf(" ├");
        if (leftIdx >= 0 && rightIdx > leftIdx) {
            String rCol = leadingColorPrefix(line, RULE_GRAY);
            String mid = line.substring(leftIdx, rightIdx + 2);
            int targetPx = targetDashes * 6;
            int midPx = pixelWidth(mid);
            int avail = Math.max(12, targetPx - midPx);
            int total = Math.max(2, Math.round(avail / 6.0f));
            int l = total / 2;
            int r = total - l;
            return rCol + "─".repeat(l) + mid + rCol + "─".repeat(r);
        }
        int oLeft = line.indexOf("=| ");
        int oRight = line.indexOf(" |=");
        if (oLeft >= 0 && oRight > oLeft) {
            String rCol = leadingColorPrefix(line, RULE_GOLD);
            String mid = line.substring(oLeft, oRight + 3);
            int targetPx = targetDashes * 6;
            int midPx = pixelWidth(mid);
            int avail = Math.max(12, targetPx - midPx);
            int total = Math.max(2, Math.round(avail / 6.0f));
            int l = total / 2;
            int r = total - l;
            return rCol + "─".repeat(l) + mid + rCol + "─".repeat(r);
        }
        return line;
    }

    public static String hint(String action, String desc) {
        return "§b" + action + " §8» §f" + desc;
    }

    public static String typeTag(String tag, String hexOrLegacy) {
        String col = hexOrLegacy != null && hexOrLegacy.startsWith("#") ? TextStyle.hexTag(hexOrLegacy) : TextStyle.normalizeColors(hexOrLegacy);
        if (col.isEmpty()) col = "§f";
        return "§8[" + col + TextStyle.smallCapsVi(tag == null ? "" : tag) + "§8]";
    }

    /**
     * Dựng khối mô tả kỹ năng chuẩn TNTD P46 (KHÔNG còn dòng Chiêu: thừa, KHÔNG còn R/L/Chuột Phải):
     *  - Sát Thương: (con số màu đỏ nổi bật)
     *  - Mana: (con số màu xanh lam)
     *  - Hồi Chiêu: (thời gian màu vàng)
     *  - Mô Tả: (trắng, chi tiết, ≤15 từ/dòng, thụt lề, số đổi màu)
     *  - Ngăn cách + Phím bấm
     */
    public static List<String> skillBlock(String skillName, String triggerVi, String damageText,
                                          String cooldownText, String description, String footerHint) {
        List<String> lines = new ArrayList<>();
        String name = skillName == null ? "Kỹ năng" : skillName;
        lines.add(divider(RULE_GRAY, DEFAULT_WIDTH));
        if (damageText != null && !damageText.isBlank()) {
            lines.add(indent("§f" + TextStyle.smallCapsVi("Sát Thương") + ": §f" + highlightNumbers(damageText, NUM_DAMAGE), 1));
        }
        if (cooldownText != null && !cooldownText.isBlank()) {
            String[] parts = cooldownText.split("·");
            if (parts.length >= 2) {
                lines.add(indent("§f" + TextStyle.smallCapsVi("Hồi Chiêu") + ": §e" + stripColors(parts[0]).trim(), 1));
                lines.add(indent("§f" + TextStyle.smallCapsVi("Mana") + ": §b" + stripColors(parts[1]).trim(), 1));
            } else {
                lines.add(indent("§f" + TextStyle.smallCapsVi("Hồi Chiêu") + ": §f" + highlightNumbers(cooldownText, NUM_DEFAULT), 1));
            }
        }
        if (description != null && !description.isBlank()) {
            lines.add(indent("§f" + TextStyle.smallCapsVi("Mô Tả") + ":", 1));
            for (String w : wrapWords(highlightNumbers(description, NUM_DEFAULT), DEFAULT_MAX_WORDS, DEFAULT_MAX_CHARS - 2)) {
                lines.add(indent("§f" + w, 2));
            }
        }
        if (footerHint != null && !footerHint.isBlank()) {
            lines.add(divider(RULE_GRAY, DEFAULT_WIDTH));
            lines.add(indent(footerHint, 1));
        }
        return lines;
    }

    // ===================== APPLY TO ITEMMETA =====================

    /** Áp danh sách dòng String lore lên ItemMeta (wrap ≤15 từ, căn đều dải ngăn cách, giữ màu, 0 bold). */
    public static void apply(ItemMeta meta, List<String> rawLines) {
        apply(meta, rawLines, false);
    }

    /** Áp lore có tùy chọn giữ mã in đậm chọn lọc (dùng cho thẻ tướng VIP / sách phù chú bậc cao / boss). */
    public static void apply(ItemMeta meta, List<String> rawLines, boolean allowBold) {
        if (meta == null) return;
        List<Component> out = new ArrayList<>();
        if (rawLines != null && !rawLines.isEmpty()) {
            List<String> wrapped = wrapLines(rawLines);
            List<String> aligned = alignEqualWidth(wrapped);
            for (String line : aligned) {
                out.add(allowBold ? TextStyle.legacyAllowBold(line) : TextStyle.legacy(line));
            }
        }
        meta.lore(out);
    }

    /** Áp danh sách Component lore lên ItemMeta (dùng cho TextStyle.setWrappedLore). */
    public static void applyComponents(ItemMeta meta, List<Component> raw) {
        if (meta == null) return;
        List<String> flat = new ArrayList<>();
        if (raw != null && !raw.isEmpty()) {
            for (Component c : raw) {
                if (c == null) {
                    flat.add("");
                    continue;
                }
                String s = TextStyle.rawLegacy(c);
                String norm = TextStyle.normalizeColors(s);
                if (isPreserveLine(norm)) {
                    flat.add(norm);
                } else {
                    flat.addAll(wrapWords(norm, DEFAULT_MAX_WORDS, DEFAULT_MAX_CHARS));
                }
            }
        }
        List<Component> out = new ArrayList<>(flat.size());
        for (String line : alignEqualWidth(flat)) {
            out.add(TextStyle.legacy(line));
        }
        meta.lore(out);
    }
}
