package vn.aphongvn.phong.api;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ColorSanitizerAndTemplatesTest {

    @Test
    void sanitizesMiniHexAndRemovesBoldAndItalic() {
        String s = ColorSanitizer.sanitizeLegacy("<bold><#FACC15>Vàng <italic><gray>mô tả</gray>");
        assertFalse(s.contains("<bold>"), s);
        assertFalse(s.contains("<italic>"), s);
        assertFalse(s.contains("§l"), s);
        assertFalse(s.contains("§o"), s);
        assertTrue(s.contains("§x§f§a§c§c§1§5Vàng"), s);
        assertTrue(s.contains("§7mô tả"), s);
        assertFalse(ColorSanitizer.hasRawColorLeak("Vàng mô tả"));
        assertTrue(ColorSanitizer.hasRawColorLeak("&#FACC15Vàng"));
        assertTrue(ColorSanitizer.hasRawColorLeak("<red>Lỗi"));
    }

    @Test
    void highlightsSemanticColorsAndProgressBar() {
        String dmg = LoreComposer.highlightSemantic("Gây 120% sát thương");
        String heal = LoreComposer.highlightSemantic("Hồi máu 25% HP");
        String cd = LoreComposer.highlightSemantic("Hồi chiêu 6.0 giây");
        assertTrue(dmg.contains(TextStyle.hexTag("#F43F5E") + "120%"), dmg);
        assertTrue(heal.contains(TextStyle.hexTag("#34D399") + "25%"), heal);
        assertTrue(cd.contains(TextStyle.hexTag("#38BDF8") + "6.0 giây"), cd);

        String bar = LoreComposer.progressBar(5, 10, 10, "§a", "§8");
        assertEquals("§a█████§8░░░░░", bar);
    }

    @Test
    void itemLoreBuilderDelegatesToTenWordComposer() {
        ItemLoreBuilder b = new ItemLoreBuilder("Vật phẩm thử")
                .stat("Sát thương +35")
                .description("Một hai ba bốn năm sáu bảy tám chín mười mười một mười hai");
        List<String> lines = b.buildLines();
        assertTrue(lines.stream().anyMatch(l -> l.contains("Chỉ Số")));
        assertTrue(b.descriptions().size() >= 2, "Phải tách dòng khi >10 từ: " + b.descriptions());
        for (String ln : lines) assertFalse(ln.contains("§l"), ln);
    }
}
