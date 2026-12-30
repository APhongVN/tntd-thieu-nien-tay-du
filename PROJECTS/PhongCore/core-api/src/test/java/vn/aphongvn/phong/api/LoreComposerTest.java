package vn.aphongvn.phong.api;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LoreComposerTest {

    @Test
    void stripsAndMeasuresFourteenCharHexProperly() {
        String hex = TextStyle.hexTag("#E8C15A") + "Tôn Ngộ Không";
        assertEquals(14 + "Tôn Ngộ Không".length(), hex.length());
        assertEquals("Tôn Ngộ Không", LoreComposer.stripColors(hex));
        assertEquals("Tôn Ngộ Không".length(), LoreComposer.visibleLength(hex));
        assertEquals("Tôn Ngộ Không".length(), TextStyle.visibleLength(hex));
    }

    @Test
    void wrapsByWordsMaxFifteenWordsWithoutLeakingHex() {
        String line = "§x§e§8§c§1§5§aMột hai ba bốn năm sáu bảy tám chín mười mười một mười hai ba bốn năm sáu bảy";
        List<String> wrapped = LoreComposer.wrapWords(line);
        assertTrue(wrapped.size() >= 2, "Phải tách dòng khi vượt 15 từ/48 ký tự: " + wrapped);
        for (String w : wrapped) {
            String plain = LoreComposer.stripColors(w).trim();
            int words = plain.split("\\s+").length;
            assertTrue(words <= 15, "Không vượt 15 từ/dòng (" + words + "): " + plain);
            assertFalse(plain.contains("§"), "Không rò rỉ §: " + plain);
            assertFalse(plain.contains("&#"), "Không rò rỉ hex: " + plain);
            assertTrue(w.startsWith("§x§e§8§c§1§5§a"), "Giữ nguyên màu hex ở đầu dòng tiếp: " + w);
        }
    }

    @Test
    void wrapLinesPreservesSectionsAndDividers() {
        String sec = LoreComposer.section("Chỉ Số", "§8", "§6", 30);
        String div = LoreComposer.divider("§8", 24);
        List<String> out = LoreComposer.wrapLines(List.of(sec, "§7Sát thương: §c35", div));
        assertEquals(sec, out.get(0));
        assertEquals(div, out.get(2));
        for (String s : out) assertFalse(s.contains("§l"));
    }

    @Test
    void highlightsNumbersKeepingPrecedingColor() {
        String s = LoreComposer.highlightNumbers("§7Gây 120% sát thương trong 3.5 giây và +25 máu", "§e");
        assertTrue(s.contains("§e120%§7"), s);
        assertTrue(s.contains("§e3.5 giây§7"), s);
        assertTrue(s.contains("§e+25§7"), s);
        assertFalse(s.contains("§l"), s);
    }

    @Test
    void skillBlockContainsRequiredVietnameseLabels() {
        List<String> lines = LoreComposer.skillBlock(
                "Hỏa Nhãn Kim Tinh",
                "Chuột Phải → Chuột Trái",
                "140% sát thương + 30",
                "6.0 giây",
                "Quét tia lửa vàng thiêu đốt mọi yêu ma phía trước và phá tan ảo ảnh.",
                "§ePhím 1 §8» §fThi triển chiêu thức"
        );
        String joined = String.join("\n", lines);
        assertTrue(joined.contains(TextStyle.smallCapsVi("Sát Thương") + ":"), joined);
        assertTrue(joined.contains(TextStyle.smallCapsVi("Hồi Chiêu") + ":"), joined);
        assertTrue(joined.contains(TextStyle.smallCapsVi("Mô Tả") + ":"), joined);
        assertTrue(joined.contains("§c140%"), "Số dame phải khác màu: " + joined);
        assertTrue(joined.contains("§e6.0 giây"), "Số hồi chiêu phải khác màu: " + joined);
        assertFalse(joined.contains("§l"), "Không bold: " + joined);
        assertFalse(joined.contains("R-"), "Không còn ký hiệu R/L: " + joined);
        assertFalse(joined.contains("Chuột Phải"), "Không còn Chuột Phải trong skillBlock P46: " + joined);
    }

    @Test
    void centerUsesPixelWidthAndIndentKeepsText() {
        String c = LoreComposer.center("§6Chỉ Số", 160);
        assertTrue(c.startsWith(" "), "Phải căn giữa bằng khoảng trắng: [" + c + "]");
        assertTrue(LoreComposer.indent("§7Nội dung", 2).startsWith("  §7"));
    }
}
