package vn.tntd.world;

/**
 * WorldIntegrityCheck (IDEA-0989) — kiểm định bất thường thế giới:
 * - difficulty phải khác Peaceful (lỗi ISSUE-012: difficulty_byte 0)
 * - tntd_spawn phải có đủ cờ WorldGuard (pvp, mob-spawning, block-break, block-place...).
 */
public final class WorldIntegrityLogic {

    private WorldIntegrityLogic() {}

    public static final int DIFFICULTY_PEACEFUL = 0;
    public static final int DIFFICULTY_NORMAL = 2;

    public static boolean isPeaceful(int difficultyByte) {
        return difficultyByte == DIFFICULTY_PEACEFUL;
    }

    /** Kiểm tra mảng cờ bắt buộc có mặt trong chuỗi flags. */
    public static java.util.List<String> missingSpawnFlags(String flagsText) {
        java.util.List<String> missing = new java.util.ArrayList<>();
        if (flagsText == null) flagsText = "";
        String low = flagsText.toLowerCase();
        for (String f : new String[]{"pvp", "mob-spawning", "block-break", "block-place", "item-drop", "invincible"}) {
            if (!low.contains(f)) missing.add(f);
        }
        return missing;
    }

    /** Tập hợp báo cáo dạng dòng người đọc. */
    public static java.util.List<String> check(int difficultyByte, String spawnFlagsText) {
        java.util.List<String> out = new java.util.ArrayList<>();
        if (isPeaceful(difficultyByte)) out.add("ERR: world difficulty = PEACEFUL (0) — cần chuyển NORMAL (2)");
        for (String f : missingSpawnFlags(spawnFlagsText)) out.add("WARN: tntd_spawn thiếu cờ WorldGuard: " + f);
        if (out.isEmpty()) out.add("OK: difficulty=" + difficultyByte + " và tntd_spawn đủ cờ");
        return out;
    }
}
