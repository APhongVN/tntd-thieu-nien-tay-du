package vn.tntd.economy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Hồi quy IDEA-0689, 0705, 0718, 0699, 0687, 0695: thuế 1%/5%, slot chợ, khóa đồ, mail rule, Gini. */
class EconomyDepthLogicTest {

    @Test
    void listingFeeOnePercentAndSaleTaxFivePercent() {
        assertEquals(100, MarketTaxLogic.listingFee(10_000, 1.0));
        assertEquals(0, MarketTaxLogic.listingFee(50, 1.0), "50*1% = 0.5 → floor 0");
        assertEquals(500, MarketTaxLogic.saleTax(10_000, 5.0));
        assertEquals(9_500, MarketTaxLogic.netAfterTax(10_000, 5.0));
        assertEquals(95, MarketTaxLogic.netAfterTax(100, 5.0));
    }

    @Test
    void listingSlotLimitsAndBlockedItems() {
        assertEquals(10, MarketTaxLogic.maxListingSlots(10, 0));
        assertEquals(30, MarketTaxLogic.maxListingSlots(10, 50), "kẹp 30");
        assertTrue(MarketTaxLogic.canList(9, 10));
        assertFalse(MarketTaxLogic.canList(10, 10));
        assertTrue(MarketTaxLogic.isBlockedFromTrade(true, false));
        assertTrue(MarketTaxLogic.isBlockedFromTrade(false, true));
        assertFalse(MarketTaxLogic.isBlockedFromTrade(false, false));
        assertFalse(MarketTaxLogic.canTradeItem(true, false));
        assertFalse(MarketTaxLogic.canTradeItem(false, true));
        assertTrue(MarketTaxLogic.canTradeItem(false, false));
    }

    @Test
    void mailClaimIdempotentAndClaimAllRespectsSlots() {
        assertFalse(MailRules.canClaim(true), "đã claimed không nhận lại");
        assertTrue(MailRules.canClaim(false));
        assertEquals(3, MailRules.claimAllLimit(5, 3));
        assertEquals(5, MailRules.claimAllLimit(5, 10));
        assertEquals(0, MailRules.claimAllLimit(5, 0));
        assertEquals(0, MailRules.claimAllLimit(0, 5));
        assertTrue(MailRules.needsSlot("abc"));
        assertFalse(MailRules.needsSlot(""));
    }

    @Test
    void giniAndSupplyMetrics() {
        assertEquals(0.0, EcoMetrics.gini(new long[]{100, 100, 100}), 1e-9, "bình đẳng hoàn toàn");
        assertEquals(0.0, EcoMetrics.gini(new long[]{}), 1e-9);
        double g = EcoMetrics.gini(new long[]{0, 0, 0, 1000});
        assertTrue(g > 0.7 && g <= 1.0, "tập trung cao: " + g);
        assertEquals(1000L, EcoMetrics.totalSupply(new long[]{100, 200, 700}));
        assertEquals(50L, EcoMetrics.netFlow(200, 150));
        assertTrue(EcoMetrics.inflationWarning(0.7, 5.0));
        assertTrue(EcoMetrics.inflationWarning(0.4, 25.0));
        assertFalse(EcoMetrics.inflationWarning(0.4, 5.0));
    }
}
