package vn.tntd.rpg;

import java.util.ArrayList;
import java.util.List;

/**
 * Logic cộng XP tu vi thuần (không phụ thuộc Bukkit) — tách khỏi RpgService để unit test (ISSUE-004, IDEA-0041).
 *
 * Sửa 2 lỗi gốc:
 *  1. canTake phải luôn là (req - xp) ở mọi tầng (trước đây tầng 1..8 dùng canTake = req → cộng vượt).
 *  2. Không cộng lại carry vào remaining sau khi lên tầng (trước đây `remaining += carry` gây nhân đôi carry XP).
 */
public final class XpCarryLogic {

    public static final class RankUp {
        public final int oldRank, newRank, oldStep, newStep;
        public RankUp(int oldRank, int newRank, int oldStep, int newStep) {
            this.oldRank = oldRank; this.newRank = newRank; this.oldStep = oldStep; this.newStep = newStep;
        }
    }

    public static final class Result {
        public final int gained;
        public final List<RankUp> rankUps;
        public Result(int gained, List<RankUp> rankUps) {
            this.gained = gained;
            this.rankUps = rankUps;
        }
    }

    private XpCarryLogic() {}

    public static Result apply(RpgProfile pr, long amount) {
        List<RankUp> ups = new ArrayList<>();
        if (pr == null || amount <= 0 || pr.atMaxStep()) return new Result(0, ups);
        long gained = 0;
        long remaining = amount;
        while (remaining > 0 && !pr.atMaxStep()) {
            long req = pr.requiredXp();
            long canTake = Math.max(0L, req - pr.xp);
            if (canTake <= 0) break;
            long take = Math.min(remaining, canTake);
            int oldRank = pr.rank;
            int oldStep = pr.step();
            pr.xp += take;
            pr.totalXp += take;
            remaining -= take;
            gained += take;
            if (!pr.waitingBreakthrough() && pr.xp >= req) {
                long carry = pr.xp - req;
                pr.xp = carry;
                if (pr.stage < ProgressionMath.STAGES_PER_RANK) pr.stage++;
                ups.add(new RankUp(oldRank, pr.rank, oldStep, pr.step()));
            } else {
                break;
            }
        }
        return new Result((int) Math.min(Integer.MAX_VALUE, gained), ups);
    }
}
