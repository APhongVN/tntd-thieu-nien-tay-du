package vn.tntd.rpg;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Hồi quy ISSUE-004 / IDEA-0041: cộng XP qua nhiều tầng không nhân đôi carry, không vượt req. */
class XpCarryLogicTest {

    @Test
    void exactSingleStageFill() {
        RpgProfile pr = new RpgProfile();
        long req = pr.requiredXp();
        XpCarryLogic.Result r = XpCarryLogic.apply(pr, req);
        assertEquals((int) req, r.gained, "Nhận đúng req");
        assertEquals(2, pr.stage, "Lên tầng 2");
        assertEquals(0L, pr.xp, "XP còn lại = 0");
        assertEquals(req, pr.totalXp);
        assertEquals(1, r.rankUps.size());
    }

    @Test
    void carryFromExistingProgressDoesNotDoubleCount() {
        RpgProfile pr = new RpgProfile();
        long req = pr.requiredXp();
        pr.xp = req - 10; // còn 10 XP để lên tầng
        XpCarryLogic.Result r = XpCarryLogic.apply(pr, 20);
        assertEquals(20, r.gained, "Chỉ được nhận đúng 20 XP, không nhân đôi carry");
        assertEquals(20L, pr.totalXp, "totalXp tăng đúng 20");
        assertEquals(2, pr.stage);
        long req2 = pr.requiredXp();
        assertEquals(10L, pr.xp, "10 XP dư sang tầng 2");
        assertEquals(req2, req2); // sanity
    }

    @Test
    void crossThreeStagesNoDoubleCount() {
        RpgProfile pr = new RpgProfile();
        long r1 = pr.requiredXp();
        long r2 = ProgressionMath.xpRequiredForStep(2);
        long r3 = ProgressionMath.xpRequiredForStep(3);
        long amount = r1 + r2 + 5; // lên tới tầng 3, còn 5 XP
        XpCarryLogic.Result r = XpCarryLogic.apply(pr, amount);
        assertEquals((int) amount, r.gained, "Gained phải đúng bằng amount");
        assertEquals(amount, pr.totalXp, "totalXp phải bằng đúng amount");
        assertEquals(3, pr.stage, "Tới tầng 3");
        assertEquals(5L, pr.xp, "Còn 5 XP ở tầng 3");
        assertEquals(2, r.rankUps.size(), "2 lần lên tầng");
        assertEquals(5L, r3 > 5 ? pr.xp : -1L, "req3 phải lớn hơn 5");
    }

    @Test
    void waitingBreakthroughClampsXpAtReqAndDropsOverflow() {
        RpgProfile pr = new RpgProfile();
        // storm to step 9: stage 9 (waiting breakthrough, rank 1)
        long need = ProgressionMath.totalXpToStep(9);
        pr.totalXp = need;
        pr.xp = 0;
        pr.stage = 9;
        pr.rank = 1;
        long req = pr.requiredXp();
        XpCarryLogic.Result r = XpCarryLogic.apply(pr, req + 500);
        assertEquals((int) req, r.gained, "Kẹp ở req của tầng 9");
        assertEquals(req, pr.xp, "XP = req, chờ /dotpha");
        assertTrue(pr.waitingBreakthrough());
        assertEquals(0, r.rankUps.size(), "Không tự lên bậc");
    }

    @Test
    void maxStepGainsNothing() {
        RpgProfile pr = new RpgProfile();
        pr.rank = 15; pr.stage = 9; pr.xp = 0;
        assertTrue(pr.atMaxStep());
        XpCarryLogic.Result r = XpCarryLogic.apply(pr, 1000);
        assertEquals(0, r.gained);
        assertTrue(r.rankUps.isEmpty());
    }

    @Test
    void zeroOrNegativeAmountNoOp() {
        RpgProfile pr = new RpgProfile();
        assertEquals(0, XpCarryLogic.apply(pr, 0).gained);
        assertEquals(0, XpCarryLogic.apply(pr, -10).gained);
        assertEquals(0L, pr.totalXp);
    }
}
