package vn.tntd.world;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Hồi quy ISSUE-006 / IDEA-0561: chặn claim 300 LT/ngày miễn phí, yêu cầu AuthMe + tiến độ + 1 lần/ngày/ô. */
class QuestClaimLogicTest {

    @Test
    void noAuthCannotClaim() {
        assertFalse(QuestClaimLogic.canClaimDaily(0, false, 5, true, 0));
    }

    @Test
    void noProgressCannotClaim() {
        assertFalse(QuestClaimLogic.canClaimDaily(0, true, 0, false, 0),
                "Chưa làm gì trong ngày không được claim");
        assertFalse(QuestClaimLogic.canClaimDaily(0, true, 0, true, 0),
                "Chưa có chuỗi nào không được claim");
        assertFalse(QuestClaimLogic.canClaimDaily(0, true, 1, false, 0),
                "Chưa có hành động trong ngày không được claim");
    }

    @Test
    void validClaimOncePerIndexPerDay() {
        assertTrue(QuestClaimLogic.canClaimDaily(0, true, 1, true, 0));
        int mask = QuestClaimLogic.markClaimed(0, 0);
        assertFalse(QuestClaimLogic.canClaimDaily(0, true, 1, true, mask), "Không claim lại cùng ô");
        assertTrue(QuestClaimLogic.canClaimDaily(1, true, 1, true, mask), "Ô khác vẫn claim được");
    }

    @Test
    void indexOutOfRangeRejected() {
        assertFalse(QuestClaimLogic.canClaimDaily(-1, true, 1, true, 0));
        assertFalse(QuestClaimLogic.canClaimDaily(3, true, 1, true, 0));
        assertFalse(QuestClaimLogic.canClaimDaily(99, true, 1, true, 0));
    }

    @Test
    void allThreeClaimedMask7() {
        int m = 0;
        for (int i = 0; i < 3; i++) {
            assertTrue(QuestClaimLogic.canClaimDaily(i, true, 2, true, m));
            m = QuestClaimLogic.markClaimed(m, i);
        }
        assertEquals(7, m);
        for (int i = 0; i < 3; i++) assertFalse(QuestClaimLogic.canClaimDaily(i, true, 2, true, m));
    }
}
