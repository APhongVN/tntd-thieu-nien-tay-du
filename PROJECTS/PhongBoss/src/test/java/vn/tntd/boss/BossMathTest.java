package vn.tntd.boss;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BossMathTest {

    @Test
    void hpScalingPerPlayer() {
        assertEquals(4000.0, BossMath.scaledHp(4000, 1), 1e-9);
        assertEquals(6400.0, BossMath.scaledHp(4000, 2), 1e-9); // 4000 * 1.6
        assertEquals(4000.0 * (1 + 0.6 * 9), BossMath.scaledHp(4000, 10), 1e-9);
        // 0 hoặc âm coi như 1 người
        assertEquals(4000.0, BossMath.scaledHp(4000, 0), 1e-9);
    }

    @Test
    void phasesAt70And35() {
        assertEquals(1, BossMath.phaseOf(100.0));
        assertEquals(1, BossMath.phaseOf(70.5));
        assertEquals(2, BossMath.phaseOf(70.0));
        assertEquals(2, BossMath.phaseOf(35.1));
        assertEquals(3, BossMath.phaseOf(35.0));
        assertEquals(3, BossMath.phaseOf(1.0));
    }

    @Test
    void rewardSharesFilterMin5Percent() {
        List<UUID> ids = List.of(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());
        // 60%, 36%, 4% -> người 3 bị loại (<5%), hai người đầu được chuẩn hóa lại
        List<Double> c = List.of(60.0, 36.0, 4.0);
        List<double[]> shares = BossMath.shares(ids, c, 0.05);
        assertEquals(2, shares.size());
        double total = 0;
        for (double[] s : shares) total += s[1];
        assertEquals(1.0, total, 1e-9);
        assertTrue(BossMath.eligible(0.05, 0.05));
        assertFalse(BossMath.eligible(0.049, 0.05));
    }

    @Test
    void moneyAndXpShares() {
        assertEquals(3000, BossMath.moneyShare(5000, 0.60));
        assertEquals(0, BossMath.moneyShare(5000, 0.0));
        assertEquals(60, BossMath.xpShare(100, 0.60, 1));
        assertEquals(1, BossMath.xpShare(100, 0.001, 1)); // tối thiểu 1
    }

    @Test
    void chanKinhPityAt20() {
        // 5%: roll 0.01 trúng, 0.5 trượt
        assertTrue(BossMath.rollChanKinh(0.01, 0, 5, 20));
        assertFalse(BossMath.rollChanKinh(0.50, 5, 5, 20));
        // lần thứ 20 chắc chắn trúng dù roll xấu
        assertTrue(BossMath.rollChanKinh(0.99, 19, 5, 20));
        assertFalse(BossMath.rollChanKinh(0.99, 18, 5, 20));
    }
}
