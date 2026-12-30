package vn.tntd.economy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Gate B — /worth & chặn chỉ giá Công Đức / sanitize. */
class WorthAndGuardsTest {

    @Test
    void worthPriceSanitizerAndMeritReject() {
        assertEquals("1000", EconomyGuards.sanitizePrice("1a0b0c0"));
        assertEquals("", EconomyGuards.sanitizePrice(null));
        assertTrue(CurrencyRules.isMeritText("công đức"));
        assertTrue(CurrencyRules.isMeritText("CD"));
        assertTrue(CurrencyRules.isMeritText("côngđức"));
        assertFalse(CurrencyRules.isMeritText("1000"));
        assertEquals(0.0, new WorthService.Quote(true, 0, "blocked").price);
        assertTrue(new WorthService.Quote(true, 0, "blocked").blocked);
        assertFalse(new WorthService.Quote(false, 120, "ok").blocked);
    }
}
