package vn.tntd.world;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WorldMathTest {

    @Test
    void rankGateRules() {
        assertTrue(WorldMath.canEnter(1, 1));
        assertTrue(WorldMath.canEnter(3, 3));
        assertFalse(WorldMath.canEnter(3, 2));
        assertTrue(WorldMath.canEnter(9, 9));
        assertFalse(WorldMath.canEnter(9, 8));
    }

    @Test
    void nearestRealmMatching() {
        double[] xs = {0, -600, 600};
        double[] zs = {0, -600, -600};
        assertEquals(1, WorldMath.nearestRealmIndex(-601, -598, xs, zs, 40));
        assertEquals(2, WorldMath.nearestRealmIndex(600, -600, xs, zs, 40));
        assertEquals(-1, WorldMath.nearestRealmIndex(200, 200, xs, zs, 40));
    }

    @Test
    void stillWarmupTolerance() {
        assertTrue(WorldMath.isStill(0.1, 0.0, 0.2, 0.3));
        assertFalse(WorldMath.isStill(1.0, 0.0, 0.0, 0.3));
    }

    @Test
    void nodeRespawnInRange5To15Minutes() {
        for (long r = 0; r < 50; r++) {
            int sec = WorldMath.clampRespawnSeconds(300, 900, r * 7919L);
            assertTrue(sec >= 300 && sec <= 900, "sec=" + sec);
        }
        assertEquals(300, WorldMath.clampRespawnSeconds(300, 900, 0));
        assertEquals(900, WorldMath.clampRespawnSeconds(300, 900, 600));
    }
}
