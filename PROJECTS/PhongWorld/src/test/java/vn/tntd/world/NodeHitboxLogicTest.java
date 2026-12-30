package vn.tntd.world;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Hồi quy ISSUE-007 / IDEA-0322: hitbox node phải tồn tại song song, không dùng setScale. */
class NodeHitboxLogicTest {

    @Test
    void interactionBoxHitsAtPlayerClickHeight() {
        // logic thuần: hộp hitbox 1.2 x 1.6 đủ che entity hiển thị 0.9 scale
        assertTrue(NodeHitboxLogic.boxWidth() >= 1.0f);
        assertTrue(NodeHitboxLogic.boxHeight() >= 1.5f);
        assertTrue(NodeHitboxLogic.coversItem(0.9f));
    }

    @Test
    void killsBothEntitiesByKey() {
        assertEquals("realm:1:hit", NodeHitboxLogic.hitKey("realm:1"));
        assertEquals("realm:1", NodeHitboxLogic.baseKey("realm:1:hit"));
    }
}
