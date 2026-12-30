package vn.tntd.economy;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** Hồi quy ISSUE-016 / IDEA-0683, IDEA-0684: chặn bán đồ custom cho NPC, nhận diện NIL_UUID. */
class MarketProtectLogicTest {

    @Test
    void customItemsBlocked() {
        assertTrue(MarketProtectLogic.isCustomItem(true, false, false, false, false), "custom name");
        assertTrue(MarketProtectLogic.isCustomItem(false, true, false, false, false), "lore");
        assertTrue(MarketProtectLogic.isCustomItem(false, false, true, false, false), "PDC Linh Bài/weapon");
        assertTrue(MarketProtectLogic.isCustomItem(false, false, false, true, false), "enchant");
        assertTrue(MarketProtectLogic.isCustomItem(false, false, false, false, true), "custom model data");
        assertFalse(MarketProtectLogic.isCustomItem(false, false, false, false, false), "đồ vanilla thường");
    }

    @Test
    void sellToNpcRules() {
        assertFalse(MarketProtectLogic.canSellToNpc(true, true, 2000, 100), "đồ custom không bán được");
        assertFalse(MarketProtectLogic.canSellToNpc(false, false, 2000, 100), "giá không hợp lệ");
        assertFalse(MarketProtectLogic.canSellToNpc(false, true, 50, 100), "hạn mức ít hơn giá");
        assertFalse(MarketProtectLogic.canSellToNpc(false, true, 2000, 0), "giá 0");
        assertTrue(MarketProtectLogic.canSellToNpc(false, true, 2000, 100));
    }

    @Test
    void nilUuidKeyRecognized() {
        assertTrue(MarketProtectLogic.isNilKey(new UUID(0L, 0L)));
        assertFalse(MarketProtectLogic.isNilKey(UUID.randomUUID()));
        assertFalse(MarketProtectLogic.isNilKey(null));
    }
}
