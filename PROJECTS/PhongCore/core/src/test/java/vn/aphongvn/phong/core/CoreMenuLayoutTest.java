package vn.aphongvn.phong.core;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** ĐẠI TU V2 Gate A7/B — CoreMenu 54 ô: các nút chính không trùng nhau, trong khung 54. */
class CoreMenuLayoutTest {

    @Test
    void coreMenuLayoutIs54WithUniqueSlots() {
        assertEquals(54, CoreMenu.SIZE);
        int[] all = {
                CoreMenu.SLOT_PROFILE, CoreMenu.SLOT_HERO, CoreMenu.SLOT_HEROSHOP, CoreMenu.SLOT_ISLANDS, CoreMenu.SLOT_CRAFT,
                CoreMenu.SLOT_QUESTS, CoreMenu.SLOT_MARKET, CoreMenu.SLOT_SKILLS, CoreMenu.SLOT_EVENTS,
                CoreMenu.SLOT_ENHANCE, CoreMenu.SLOT_MAIL, CoreMenu.SLOT_BOSS, CoreMenu.SLOT_RANK,
                CoreMenu.SLOT_RACE, CoreMenu.SLOT_NICK, CoreMenu.SLOT_ENCHANTS, CoreMenu.SLOT_SETTINGS,
                CoreMenu.SLOT_GUIDE, CoreMenu.SLOT_CLOSE, CoreMenu.SLOT_ASK, CoreMenu.SLOT_INFO
        };
        Set<Integer> seen = new HashSet<>();
        for (int s : all) {
            assertTrue(s >= 0 && s < CoreMenu.SIZE, "slot trong 54: " + s);
            assertTrue(seen.add(s), "slot không trùng: " + s);
        }
        assertEquals(21, seen.size());
        assertEquals(53, CoreMenu.SLOT_CLOSE);
        assertEquals(49, CoreMenu.SLOT_INFO);
    }
}
