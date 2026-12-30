package vn.tntd.world;

/** Luật nhiệm vụ thuần (không phụ thuộc Bukkit) — ISSUE-006 / IDEA-0561. */
public final class QuestClaimLogic {

    private QuestClaimLogic() {}

    public static final int DAILY_QUEST_COUNT = 3;
    /** Mốc tiến độ chuỗi cõi cần đạt trước khi được claim thưởng ngày (hoàn thành ít nhất 1 chuỗi). */
    public static final int MIN_CHAIN_PROGRESS_FOR_DAILY = 1;
    /** Mốc giết/hái tối thiểu trong ngày để coi là đã làm nhiệm vụ ngày. */
    public static final int DAILY_ACTION_TARGET = 1;

    public static String today(java.time.LocalDate date) { return date.toString(); }

    public static boolean canClaimDaily(int index, boolean authOk, int chainProgress, boolean hasDailyAction, int claimedMask) {
        if (!authOk) return false;
        if (index < 0 || index >= DAILY_QUEST_COUNT) return false;
        if ((claimedMask & (1 << index)) != 0) return false;
        if (chainProgress < MIN_CHAIN_PROGRESS_FOR_DAILY) return false;
        if (!hasDailyAction) return false;
        return true;
    }

    public static int markClaimed(int claimedMask, int index) {
        return claimedMask | (1 << index);
    }
}
