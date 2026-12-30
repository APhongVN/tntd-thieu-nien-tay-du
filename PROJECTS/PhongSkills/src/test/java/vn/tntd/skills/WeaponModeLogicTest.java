package vn.tntd.skills;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Hồi quy ISSUE-002 (IDEA-0186): chặn mọi thao tác đưa vật phẩm Phong khỏi hotbar 0..4, gồm số 5..8 và drag. */
class WeaponModeLogicTest {

    @Test
    void allowedSlotOnly0to4() {
        for (int s = 0; s <= 4; s++) assertTrue(WeaponModeService.isAllowedSlot(s), "slot " + s);
        for (int s : new int[]{5, 6, 7, 8, 9, 35, 36, 44, 53, -1}) assertFalse(WeaponModeService.isAllowedSlot(s), "slot " + s);
    }

    @Test
    void cursorWeaponBlockedOutsideHotbar() {
        // cursorPhong=true, currentPhong=false, topIsPlayerInv=true, slot 5..8 → chặn
        for (int s = 5; s <= 8; s++) {
            assertTrue(WeaponModeService.shouldBlockClick(true, false, true, s, false, false, false, false, false, false),
                    "cursor Phong vào slot " + s + " phải bị chặn");
        }
        // slot 0..4 cho phép (nếu không phải shift/number/drop...)
        assertFalse(WeaponModeService.shouldBlockClick(true, false, true, 2, false, false, false, false, false, false));
    }

    @Test
    void shiftNumberSwapDropCollectDoubleAlwaysBlocked() {
        // currentPhong=true ở 0..4, shift click → chặn
        assertTrue(WeaponModeService.shouldBlockClick(false, true, true, 0, true, false, false, false, false, false));
        // NUMBER_KEY (phím số 1..9) → chặn
        assertTrue(WeaponModeService.shouldBlockClick(false, true, true, 5, false, true, false, false, false, false));
        assertTrue(WeaponModeService.shouldBlockClick(true, false, true, 7, false, true, false, false, false, false));
        // SWAP_OFFHAND → chặn
        assertTrue(WeaponModeService.shouldBlockClick(false, true, true, 1, false, false, true, false, false, false));
        // DROP → chặn
        assertTrue(WeaponModeService.shouldBlockClick(false, true, true, 0, false, false, false, true, false, false));
        // COLLECT_TO_CURSOR / DOUBLE_CLICK → chặn
        assertTrue(WeaponModeService.shouldBlockClick(false, true, true, 3, false, false, false, false, true, false));
        assertTrue(WeaponModeService.shouldBlockClick(false, true, true, 3, false, false, false, false, false, true));
    }

    @Test
    void containerInventoryAlwaysBlocked() {
        assertTrue(WeaponModeService.shouldBlockClick(true, false, false, 0, false, false, false, false, false, false));
        assertTrue(WeaponModeService.shouldBlockClick(false, true, false, 0, false, false, false, false, false, false));
    }

    @Test
    void noPhongItemsNoBlock() {
        assertFalse(WeaponModeService.shouldBlockClick(false, false, true, 0, true, true, true, true, true, true));
    }

    @Test
    void slotsToClearPreservesAllNineSlotsIncluding5to8() {
        boolean[] in = {true, false, false, false, false, true, true, true, false};
        boolean[] out = WeaponModeService.slotsToClear(in);
        assertEquals(9, out.length);
        assertTrue(out[5] && out[6] && out[7], "slot 5..8 còn đóng dấu Phong phải được dọn");
        assertFalse(out[1]);
    }
}
