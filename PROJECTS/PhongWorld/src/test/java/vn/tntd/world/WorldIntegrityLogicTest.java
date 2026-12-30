package vn.tntd.world;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Hồi quy IDEA-0989: phát hiện Peaceful và thiếu cờ WorldGuard ở tntd_spawn. */
class WorldIntegrityLogicTest {

    @Test
    void peacefulReportedRed() {
        var lines = WorldIntegrityLogic.check(0, "pvp, mob-spawning, block-break, block-place, item-drop, invincible");
        assertTrue(lines.stream().anyMatch(l -> l.startsWith("ERR:") && l.contains("PEACEFUL")));
    }

    @Test
    void normalWithFullFlagsIsOk() {
        var lines = WorldIntegrityLogic.check(2, "pvp: deny, mob-spawning: allow, block-break: deny, block-place: deny, item-drop: deny, invincible: allow");
        assertEquals(1, lines.size());
        assertTrue(lines.get(0).startsWith("OK:"));
    }

    @Test
    void missingFlagsReported() {
        var missing = WorldIntegrityLogic.missingSpawnFlags("pvp: deny");
        assertTrue(missing.contains("mob-spawning"));
        assertTrue(missing.contains("invincible"));
        assertFalse(missing.contains("pvp"));
        assertEquals(6, WorldIntegrityLogic.missingSpawnFlags("").size());
    }
}
