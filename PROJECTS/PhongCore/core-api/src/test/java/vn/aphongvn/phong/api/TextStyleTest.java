package vn.aphongvn.phong.api;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** ĐẠI TU V2 — FIX T1: không bao giờ biến tiếng Việt có dấu thành IPA small-caps gây tofu/vỡ dấu. */
class TextStyleTest {

    private static String flatten(net.kyori.adventure.text.Component c) {
        StringBuilder sb = new StringBuilder();
        if (c instanceof net.kyori.adventure.text.TextComponent tc) sb.append(tc.content());
        for (net.kyori.adventure.text.Component ch : c.children()) sb.append(flatten(ch));
        return sb.toString();
    }

    @Test
    void asciiSmallCapsOnlyForPureAsciiTags() {
        assertEquals("\u1d0f\u1d21\u0274\u1d07\u0280", TextStyle.smallCaps("OWNER"));
        assertFalse(TextStyle.smallCaps("ADMIN").contains("A"));
    }

    @Test
    void vietnameseWithDiacriticsStaysPlainWithoutIpaMixing() {
        // Không ghép IPA small-caps với tiếng Việt có dấu (tránh tofu/lẫn chữ).
        String[] words = {"Thiếu Niên Tây Du", "Cảnh giới", "Bậc", "Đường", "Linh Thạch", "Hoa Quả Sơn", "Công Đức", "Tôn Ngộ Không"};
        for (String w : words) {
            String out = TextStyle.smallCaps(w);
            assertEquals(w, out, "Tiếng Việt có dấu phải giữ nguyên chuẩn: " + out);
        }
    }

    @Test
    void containsDiacriticsDetector() {
        assertTrue(TextStyle.hasVietnameseDiacritics("Thiếu"));
        assertTrue(TextStyle.hasVietnameseDiacritics("Đường"));
        assertTrue(TextStyle.hasVietnameseDiacritics("Bậc"));
        assertFalse(TextStyle.hasVietnameseDiacritics("OWNER"));
        assertFalse(TextStyle.hasVietnameseDiacritics("ADMIN"));
        assertFalse(TextStyle.hasVietnameseDiacritics("TNTD"));
    }

    @Test
    void configSwitchKeepAccentedDefaultTrue() {
        assertTrue(TextStyle.isKeepAccentedUnchanged(), "mặc định mới: giữ nguyên tiếng Việt có dấu");
        TextStyle.setKeepAccentedUnchanged(true);
        assertTrue(TextStyle.smallCaps("Bậc").contains("ậ"), "chữ thường có dấu giữ nguyên");
    }

    @Test
    void normalizeColorsConvertsHexAndAmpersand() {
        assertEquals("§x§e§8§c§1§5§a✦ §x§9§d§a§3§a§eChào", TextStyle.normalizeColors("&#E8C15A✦ &#9DA3AEChào"));
        assertEquals("§aXanh §eVàng", TextStyle.normalizeColors("&aXanh &eVàng"));
        assertEquals("A & B", TextStyle.normalizeColors("A & B"), "dấu & thường không bị phá");
    }

    @Test
    void plainStyleParsesHexAndAmpersandColors() {
        var c = TextStyle.plainStyle(net.kyori.adventure.text.Component.text("&#E8C15A✦ Thiếu Niên"));
        String plain = flatten(c);
        assertFalse(plain.contains("&#"), "không hiện mã hex thô: " + plain);
        assertTrue(plain.contains("✦ Thiếu Niên"), "nội dung giữ nguyên: " + plain);
        var c2 = TextStyle.plainStyle(net.kyori.adventure.text.Component.text("&6Vàng &7Xám"));
        assertFalse(flatten(c2).contains("&"), "không hiện & màu thô: " + flatten(c2));
    }

    @Test
    void plainStyleForcesNoBoldNoItalic() {
        var c = TextStyle.plainStyle(net.kyori.adventure.text.Component.text("Test")
                .decorate(net.kyori.adventure.text.format.TextDecoration.BOLD)
                .decorate(net.kyori.adventure.text.format.TextDecoration.ITALIC));
        assertEquals(net.kyori.adventure.text.format.TextDecoration.State.FALSE,
                c.decoration(net.kyori.adventure.text.format.TextDecoration.BOLD));
        assertEquals(net.kyori.adventure.text.format.TextDecoration.State.FALSE,
                c.decoration(net.kyori.adventure.text.format.TextDecoration.ITALIC));
    }

    @Test
    void legacyColorInComponentTextIsParsedAndNeverShownRaw() {
        var c = TextStyle.plainStyle(net.kyori.adventure.text.Component.text("§6✦ §fTôn Ngộ Không"));
        String plain = flatten(c);
        assertFalse(plain.contains("§6"), "không hiện ký tự § thô: " + plain);
        assertFalse(plain.contains("§"), "không còn bất kỳ mã § nào: " + plain);
        assertEquals("✦ Tôn Ngộ Không", plain.trim(), "nội dung tiếng Việt giữ nguyên: " + plain);
        String ser = net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacySection().serialize(c);
        assertTrue(ser.startsWith("§6"), "màu vàng §6 đã được parse thành style thật: " + ser);
        assertFalse(ser.contains("§l"), "không bold: " + ser);
        var bold = TextStyle.plainStyle(net.kyori.adventure.text.Component.text("§l§cCảnh báo"));
        assertFalse(net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacySection().serialize(bold).contains("§l"));
    }

    @Test
    void wrapLoreUsesFifteenWordsPerLineAndKeepsHex() {
        assertEquals(15, TextStyle.LORE_MAX_WORDS);
        assertEquals(48, TextStyle.LORE_WIDTH_WIDE);
        var lines = TextStyle.wrapLore(java.util.List.of(
                "§fMột hai ba bốn năm sáu bảy tám chín mười mười một mười hai ba bốn năm sáu bảy tám"));
        assertTrue(lines.size() >= 2, "dòng > 15 từ/48 ký tự phải ngắt theo từ: " + lines);
        for (String l : lines) {
            String plain = LoreComposer.stripColors(l).trim();
            assertTrue(plain.split("\\s+").length <= 15, "mỗi dòng ≤ 15 từ: " + plain);
        }
        String hexLine = TextStyle.hexTag("#38BDF8") + "Linh thạch sinh ra từ trời đất phương Đông rất lâu rồi không bao giờ tàn";
        var hexWrapped = TextStyle.wrapLore(java.util.List.of(hexLine));
        assertTrue(hexWrapped.size() >= 2, "hex line phải wrap đẹp: " + hexWrapped);
        for (String l : hexWrapped) {
            assertTrue(l.startsWith(TextStyle.hexTag("#38BDF8")), "giữ nguyên mã hex 14 ký tự: " + l);
            assertFalse(LoreComposer.stripColors(l).contains("§"), "không rò rỉ hex: " + l);
        }
    }

    @Test
    void wrapLegacyKeepsColorAtLineStart() {
        var lines = TextStyle.wrapLegacy("§6Linh thach sinh", 10);
        assertTrue(lines.size() >= 2, "ngắt dòng: " + lines);
        for (String l : lines) assertTrue(l.startsWith("§6"), "dòng tiếp theo giữ màu §6: " + l);
    }

    @Test
    void stripAccentsWorks() {
        assertEquals("ton ngo khong", TextStyle.stripAccents("Tôn Ngộ Không"));
    }
}
