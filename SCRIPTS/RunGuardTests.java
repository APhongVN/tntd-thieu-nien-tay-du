package vn.tntd.guard;

/** Hồi quy ISSUE-009 / IDEA-0161, 0162 — runner thủ công không cần JUnit Console. */
public final class RunGuardTests {
    public static void main(String[] args) {
        check("lockdownBlocksUnknownButAllowsKnownOrPlayedBeforeOrBypass", () -> {
            assertFalse(GuardLockdownLogic.canJoin(true, false, false, false), "người lạ không được vào khi lockdown");
            assertTrue(GuardLockdownLogic.canJoin(true, true, false, false), "tên đã biết được vào");
            assertTrue(GuardLockdownLogic.canJoin(true, false, true, false), "đã từng chơi được vào");
            assertTrue(GuardLockdownLogic.canJoin(true, false, false, true), "có quyền bypass được vào");
            assertTrue(GuardLockdownLogic.canJoin(false, false, false, false), "không lockdown thì ai cũng vào");
        });
        check("blockedJoinIsNeverRecordedAsKnown", () -> {
            assertFalse(GuardLockdownLogic.shouldRecordKnown(true, false), "không ghi tên kẻ bị chặn vào knownNames");
            assertTrue(GuardLockdownLogic.shouldRecordKnown(true, true), "allowed join được ghi known");
            assertTrue(GuardLockdownLogic.shouldRecordKnown(false, false), "không lockdown thì bình thường");
        });
        System.out.println("ALL PASS: 2");
    }

    private interface Body { void run() throws Exception; }
    private static void check(String name, Body b) {
        try { b.run(); System.out.println("PASS " + name); }
        catch (Throwable t) { System.out.println("FAIL " + name + ": " + t.getMessage()); System.exit(1); }
    }
    private static void assertTrue(boolean c, String m) { if (!c) throw new AssertionError(m); }
    private static void assertFalse(boolean c, String m) { if (c) throw new AssertionError(m); }
}
