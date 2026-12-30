package vn.aphongvn.phong.api;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Hồi quy IDEA-0723/0724/0731/0737/0742/0743/0758: ScreenLayout, ItemLoreBuilder, ChatFormatter. */
class UiComponentsTest {

    @Test
    void screenLayoutDebounceAndPaging() {
        assertTrue(ScreenLayout.allowClick(0L, 1000L, ScreenLayout.DEBOUNCE_MS), "lần đầu luôn cho");
        assertFalse(ScreenLayout.allowClick(1000L, 1100L, ScreenLayout.DEBOUNCE_MS), "trong 250ms chặn");
        assertTrue(ScreenLayout.allowClick(1000L, 1250L, ScreenLayout.DEBOUNCE_MS));
        assertEquals(3, ScreenLayout.pageCount(100, 45));
        assertEquals(3, ScreenLayout.pageCount(91, 45));
        assertEquals(1, ScreenLayout.pageCount(0, 45));
        int[] b = ScreenLayout.pageBounds(1, 45, 100);
        assertEquals(45, b[0]);
        assertEquals(90, b[1]);
        assertTrue(ScreenLayout.isNavSlot(53));
        assertFalse(ScreenLayout.isNavSlot(10));
        assertTrue(ScreenLayout.emptyStateLine("empty-mail", "Hộp thư trống").contains("ERR-"));
    }

    @Test
    void loreBuilderFiveBlocksAndWrapClamped() {
        ItemLoreBuilder lb = new ItemLoreBuilder("Gậy Như Ý")
                .wrapWidth(99) // kẹp về 38
                .stat("Sát thương +10")
                .description("Một câu mô tả khá dài để phải xuống dòng đúng theo chiều rộng cho phép của khung lore")
                .usage("Chuột phải để thi triển")
                .footer("A_PhongVN");
        List<String> lines = lb.buildLines();
        assertTrue(lines.size() >= 6);
        assertTrue(lines.get(0).contains("Gậy Như Ý"));
        for (String d : lb.descriptions()) {
            assertTrue(UiText.visibleLen(d) <= 38, "wrap kẹp tối đa 38: " + d);
        }
        assertEquals("A_PhongVN", lines.get(lines.size() - 1).replace("§8", ""));
    }

    @Test
    void chatFormatterEscapesInjectionAndHidesAdminHelp() {
        String out = ChatFormatter.playerChat("K1", "Ngộ Không", "hi <click:run_command:'/op x'>");
        assertTrue(out.contains("\\<click:"), "phải escape thẻ lạ: " + out);
        assertTrue(UiText.containsCommandTag(out), "vẫn còn chuỗi run_command (đã escape)");
        assertFalse(UiText.containsDangerousTag(out), "sau escape không còn tag nguy hiểm");
        assertEquals(16, ChatFormatter.safePlayerName("TênRấtDàiHơnMườiSáuKýTự").length());
        assertNull(ChatFormatter.helpLine(false, "phongadmin", "Admin", true));
        assertNotNull(ChatFormatter.helpLine(false, "tuvi", "Tu vi", false));
        assertNotNull(ChatFormatter.helpLine(true, "phongadmin", "Admin", true));
    }
}
