package vn.tntd.guard;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class GuardLockdownLogicTest {
    @Test void lockdownBlocksUnknownButAllowsKnownOrPlayedBeforeOrBypass() {
        assertFalse(GuardLockdownLogic.canJoin(true, false, false, false), "người lạ không được vào khi lockdown");
        assertTrue(GuardLockdownLogic.canJoin(true, true, false, false), "tên đã biết được vào");
        assertTrue(GuardLockdownLogic.canJoin(true, false, true, false), "đã từng chơi được vào");
        assertTrue(GuardLockdownLogic.canJoin(true, false, false, true), "có quyền bypass được vào");
        assertTrue(GuardLockdownLogic.canJoin(false, false, false, false), "không lockdown thì ai cũng vào");
    }
    @Test void blockedJoinIsNeverRecordedAsKnown() {
        assertFalse(GuardLockdownLogic.shouldRecordKnown(true, false), "không ghi tên kẻ bị chặn vào knownNames");
        assertTrue(GuardLockdownLogic.shouldRecordKnown(true, true));
        assertTrue(GuardLockdownLogic.shouldRecordKnown(false, false), "không lockdown thì bình thường");
    }
}
