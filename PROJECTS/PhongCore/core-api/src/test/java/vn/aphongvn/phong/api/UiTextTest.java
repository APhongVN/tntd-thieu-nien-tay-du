package vn.aphongvn.phong.api;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Hồi quy IDEA-0729, 0731, 0738, 0756, 0726: escape MiniMessage, wrap giữ thẻ, indicator mù màu, palette. */
class UiTextTest {

    @Test
    void escapeMiniMessageNeutralizesCommandInjection() {
        String hostile = "Xin chào <click:run_command:'/op hacker'><red>Bấm đây</red></click>";
        String escaped = UiText.escapeMiniMessage(hostile);
        assertTrue(escaped.contains("\\<click:"), "phải escape bằng backslash");
        assertFalse(escaped.replace("\\<", "<").contains("<click:") && !escaped.contains("\\<click:"));
        assertTrue(UiText.containsDangerousTag(hostile));
        assertFalse(UiText.containsDangerousTag(escaped), "đã escape thì không còn tag nguy hiểm");
    }

    @Test
    void wrapDoesNotCutInsideMiniMessageTag() {
        String text = "Xin chào <gradient:#2ECC9A:#E6C15A>Đường Tăng</gradient> đây là văn bản dài nhiều từ để kiểm tra xuống dòng";
        List<String> lines = UiText.wrapPreservingTags(text, 34);
        assertTrue(lines.size() > 1);
        List<String> longText = UiText.wrapPreservingTags("một hai ba bốn năm sáu bảy tám chín mười", 20);
        for (String ln : longText) assertTrue(UiText.visibleLen(ln) <= 20, "dòng vượt width: " + ln);
        // không cắt nửa thẻ
        for (String ln : lines) {
            int open = ln.length() - ln.replace("<", "").length();
            int close = ln.length() - ln.replace(">", "").length();
            assertEquals(open, close, "thẻ bị cắt giữa chừng: " + ln);
        }
    }

    @Test
    void paletteHasEightValidHexColors() {
        assertEquals(8, UiText.PALETTE.length);
        for (String c : UiText.PALETTE) assertTrue(c.matches("#[0-9A-Fa-f]{6}"), c);
    }

    @Test
    void colorBlindIndicatorsCarryTextNotOnlyColor() {
        assertTrue(UiText.colorBlindIndicator("ok").contains("OK"));
        assertTrue(UiText.colorBlindIndicator("warn").contains("WARN"));
        assertTrue(UiText.colorBlindIndicator("error").contains("ERR"));
        assertTrue(UiText.errorCode("empty-market").startsWith("ERR-"));
    }
}
