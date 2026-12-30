package vn.tntd.npc;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Lớp 5 — NPC quay theo người chơi gần nhất trong bán kính 8 ô, không có người thì quay về tâm gốc. */
class NpcFacingLogicTest {

    @Test
    void yawTurnsNpcTowardTarget() {
        // NPC tại (0,0), người chơi tại +Z (0,5) → yaw 0°
        assertEquals(0f, NpcFacingLogic.yawToward(0, 0, 0, 5), 0.01f);
        // Người chơi ở -X (-5,0) → yaw +90°
        assertEquals(90f, NpcFacingLogic.yawToward(0, 0, -5, 0), 0.01f);
        // Người chơi ở -Z (0,-5) → yaw ±180°
        assertEquals(180f, Math.abs(NpcFacingLogic.yawToward(0, 0, 0, -5)), 0.01f);
        // Người chơi ở +X (5,0) → yaw -90°
        assertEquals(-90f, NpcFacingLogic.yawToward(0, 0, 5, 0), 0.01f);
    }

    @Test
    void pitchIsClampedToMax30() {
        float down = NpcFacingLogic.pitchToward(0, 100, 0, 0, 90, 1, 30);
        assertEquals(30f, down, 0.01f, "nhìn xuống quá xa bị giới hạn +30");
        float up = NpcFacingLogic.pitchToward(0, 100, 0, 0, 140, 1, 30);
        assertEquals(-30f, up, 0.01f, "nhìn lên quá xa bị giới hạn -30");
    }

    @Test
    void nearestWithinRadius8() {
        double[] px = {1, 10, 7.5};
        double[] pz = {0, 0, 0};
        assertEquals(0, NpcFacingLogic.nearestWithin(0, 0, px, pz, 8.0));
        assertEquals(-1, NpcFacingLogic.nearestWithin(0, 0, new double[]{9, 20}, new double[]{0, 0}, 8.0), "ngoài 8 ô không chọn");
        // biên đúng 8 ô vẫn tính
        assertEquals(0, NpcFacingLogic.nearestWithin(0, 0, new double[]{8.0}, new double[]{0}, 8.0));
        // chọn người gần nhất trong nhiều người
        assertEquals(1, NpcFacingLogic.nearestWithin(0, 0, new double[]{6, 2}, new double[]{0, 1}, 8.0));
    }

    @Test
    void anchorCenterHubAndIslands() {
        double[] hub = NpcFacingLogic.anchorCenter("world_hub", -28, -10);
        assertNotNull(hub);
        assertEquals(0.0, hub[0], 0.001);
        assertEquals(0.0, hub[1], 0.001, "NPC hub quay về Quảng trường Trung Tâm (0,0)");
        double[] hoa = NpcFacingLogic.anchorCenter("world", -594, -600);
        assertNotNull(hoa);
        assertEquals(-600.0, hoa[0], 0.001);
        assertEquals(-600.0, hoa[1], 0.001, "NPC Hoa Quả Sơn quay về tâm đảo (-600,-600)");
        double[] tay = NpcFacingLogic.anchorCenter("world", 6, -1400);
        assertNotNull(tay);
        assertEquals(0.0, tay[0], 0.001);
        assertEquals(-1400.0, tay[1], 0.001, "NPC Tây Thiên quay về tâm đảo (0,-1400)");
        assertNull(NpcFacingLogic.anchorCenter("world", 5000, 5000), "ngoài 5 đảo → không đổi");
    }

    @Test
    void baseYawHubPointsToCenter() {
        // NPC hub ở (4,0) quay về (0,0): dx = -4, dz = 0 → yaw +90°
        double[] c = NpcFacingLogic.anchorCenter("world_hub", 4, 0);
        float yaw = NpcFacingLogic.yawToward(4, 0, c[0], c[1]);
        assertEquals(90f, yaw, 0.01f);
    }
}
