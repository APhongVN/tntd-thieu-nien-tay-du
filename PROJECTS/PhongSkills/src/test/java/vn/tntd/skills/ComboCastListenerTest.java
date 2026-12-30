package vn.tntd.skills;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** ĐẠI TU V2 §4.1 (FIX T8) — Click-Combo Wynncraft R-R-R / R-L-R / R-L-L / R-R-L. */
class ComboCastListenerTest {

    @Test
    void comboSequencesMapToFourSkillSlots() {
        assertEquals(1, ComboCastListener.slotForCombo("RRR"));
        assertEquals(2, ComboCastListener.slotForCombo("RLR"));
        assertEquals(3, ComboCastListener.slotForCombo("RLL"));
        assertEquals(4, ComboCastListener.slotForCombo("RRL"));
        assertEquals(0, ComboCastListener.slotForCombo("RR"));
        assertEquals(0, ComboCastListener.slotForCombo(""));
        assertEquals(0, ComboCastListener.slotForCombo(null));
        // Dài hơn 3: lấy 3 nhịp cuối
        assertEquals(2, ComboCastListener.slotForCombo("LRRRLR"));
    }

    @Test
    void allExhaustiveThreeClickCombosAreCovered() {
        int mapped = 0;
        for (int mask = 0; mask < 8; mask++) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 3; i++) sb.append(((mask >> i) & 1) == 1 ? 'R' : 'L');
            int slot = ComboCastListener.slotForCombo(sb.toString());
            if (slot >= 1 && slot <= 4) mapped++;
        }
        assertEquals(4, mapped, "4 tổ hợp Wynncraft hợp lệ (RRR/RLR/RLL/RRL)");
    }

    @Test
    void actionBarShowsThreeSlotsAndComboWindowIs1500ms() {
        String bar0 = ComboCastListener.comboBar("");
        assertTrue(bar0.contains("[?]"));
        String bar2 = ComboCastListener.comboBar("RL");
        assertTrue(bar2.contains("[Chuột Phải]"), bar2);
        assertTrue(bar2.contains("[Chuột Trái]"), bar2);
        assertTrue(bar2.contains("[?]"), bar2);
        assertFalse(bar2.contains("[P]"), bar2);
        assertFalse(bar2.contains("[T]"), bar2);
        String bar3 = ComboCastListener.comboBar("RLL");
        assertFalse(bar3.contains("?"));
        assertTrue(ComboCastListener.withinWindow(1000L, 2500L));
        assertFalse(ComboCastListener.withinWindow(1000L, 2501L), "quá 1.5s reset combo");
        assertFalse(ComboCastListener.withinWindow(0L, 100L), "chưa bấm nhịp nào");
        assertEquals(1500L, ComboCastListener.COMBO_WINDOW_MS);
    }
}
