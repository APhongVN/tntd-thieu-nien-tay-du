package vn.tntd.economy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Hồi quy IDEA-0688, IDEA-0709: định dạng tiền Việt, chống tràn, Công Đức không thể chuyển. */
class CurrencyFormatTest {

    @Test
    void modalFormatUsesDotGrouping() {
        assertEquals("12.500.000 Linh Thạch", CurrencyFormat.formatModal(12_500_000L));
        assertEquals("999 Linh Thạch", CurrencyFormat.formatModal(999L));
        assertEquals("1.000 Linh Thạch", CurrencyFormat.formatModal(1000L));
        assertEquals("-1.250 Linh Thạch", CurrencyFormat.formatModal(-1250L));
        assertEquals("0 Linh Thạch", CurrencyFormat.formatModal(0L));
    }

    @Test
    void scoreboardFormatFullUnitNoAbbreviate() {
        assertEquals("12.500.000 Linh Thạch", CurrencyFormat.formatScoreboard(12_500_000L));
        assertEquals("12.500 Linh Thạch", CurrencyFormat.formatScoreboard(12_500L));
        assertEquals("999 Linh Thạch", CurrencyFormat.formatScoreboard(999L));
        assertEquals("1.000.000.000 Linh Thạch", CurrencyFormat.formatScoreboard(1_000_000_000L));
    }

    @Test
    void overflowGuardReturnsSaturated() {
        assertEquals(Long.MAX_VALUE, CurrencyFormat.addExact(Long.MAX_VALUE, 5));
        assertEquals(Long.MIN_VALUE, CurrencyFormat.addExact(Long.MIN_VALUE, -5));
        assertEquals(Long.MIN_VALUE, CurrencyFormat.subtractExact(Long.MIN_VALUE, 5));
        assertEquals(7L, CurrencyFormat.addExact(3L, 4L));
    }

    @Test
    void meritFormatAndRules() {
        assertEquals("1.200 Công Đức", CurrencyFormat.formatMerit(1200L));
        assertFalse(CurrencyRules.canTransfer(CurrencyRules.Currency.CONG_DUC));
        assertFalse(CurrencyRules.canTrade(CurrencyRules.Currency.CONG_DUC));
        assertFalse(CurrencyRules.canPay(CurrencyRules.Currency.CONG_DUC));
        assertFalse(CurrencyRules.canListMarket(CurrencyRules.Currency.CONG_DUC));
        assertTrue(CurrencyRules.canTransfer(CurrencyRules.Currency.LINH_THACH));
        assertEquals(100L, CurrencyRules.addMerit(50, 50));
        assertEquals(CurrencyRules.MAX_MERIT, CurrencyRules.addMerit(CurrencyRules.MAX_MERIT - 1, 50));
        assertEquals(-1L, CurrencyRules.spendMerit(10, 20));
        assertEquals(5L, CurrencyRules.spendMerit(15, 10));
        assertEquals(-1L, CurrencyRules.spendLt(10, 20));
        assertEquals(5L, CurrencyRules.spendLt(15, 10));
    }
}
