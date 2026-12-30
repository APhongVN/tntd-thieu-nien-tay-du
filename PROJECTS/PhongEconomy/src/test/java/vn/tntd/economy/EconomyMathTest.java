package vn.tntd.economy;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EconomyMathTest {

    @Test
    void shopHasNoProfitableLoop() {
        Map<String, int[]> shop = new LinkedHashMap<>();
        shop.put("APPLE", new int[]{20, 8});
        shop.put("BREAD", new int[]{30, 12});
        shop.put("DIAMOND", new int[]{1500, 600});
        assertTrue(EconomyMath.noProfitableLoop(shop));
        // mua rồi bán lại cùng mục luôn lỗ
        for (int[] bs : shop.values()) {
            assertTrue(bs[0] > bs[1], "buy must exceed sell");
        }
        // cấu hình lỗi (bán >= mua) phải bị bắt
        Map<String, int[]> bad = new LinkedHashMap<>();
        bad.put("X", new int[]{100, 120});
        assertFalse(EconomyMath.noProfitableLoop(bad));
        bad.put("X", new int[]{100, 100});
        assertFalse(EconomyMath.noProfitableLoop(bad));
    }

    @Test
    void marketFeeFivePercent() {
        assertEquals(950, EconomyMath.marketNetProceeds(1000, 5.0));
        assertEquals(50, EconomyMath.marketFee(1000, 5.0));
        assertEquals(95, EconomyMath.marketNetProceeds(100, 5.0));
        assertEquals(0, EconomyMath.marketNetProceeds(0, 5.0));
        // giá 1 -> làm tròn xuống 0
        assertEquals(0, EconomyMath.marketNetProceeds(1, 5.0));
    }

    @Test
    void dailyNpcSellCap() {
        assertEquals(2000, EconomyMath.npcSellAllowed(0, 2500, 2000));
        assertEquals(500, EconomyMath.npcSellAllowed(1500, 1000, 2000));
        assertEquals(0, EconomyMath.npcSellAllowed(2000, 100, 2000));
        assertEquals(0, EconomyMath.npcSellAllowed(2500, 100, 2000));
    }

    @Test
    void faucetQuestConstants() {
        assertEquals(3, EconomyMath.DAILY_QUEST_COUNT);
        assertEquals(100, EconomyMath.DAILY_QUEST_REWARD);
        assertEquals(2000, EconomyMath.DAILY_NPC_CAP);
    }

    @Test
    void tradeRangeTenBlocks() {
        assertTrue(EconomyMath.withinTradeRange(10.0));
        assertFalse(EconomyMath.withinTradeRange(10.01));
    }
}
