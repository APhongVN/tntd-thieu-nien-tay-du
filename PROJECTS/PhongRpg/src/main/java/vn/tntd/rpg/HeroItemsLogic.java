package vn.tntd.rpg;

/**
 * Logic thuần cho hệ thống Lệnh Bài Kỹ Năng cố định & khóa bảo vệ (ĐẠI TU 100 ĐIỂM §5.4):
 *  - Sau khi chọn tướng, 4 kỹ năng tự động nằm cố định tại ô hotbar 1..4 (index 0..3),
 *    Skill 4 tại đúng ô hotbar số 4 (index 3); vũ khí tại ô hotbar 5 (index 4).
 *  - Không bao giờ di chuyển ra khỏi ô khóa, không rơi/mất/nhân bản.
 *  - Không phụ thuộc Bukkit để unit test chạy thuần.
 */
public final class HeroItemsLogic {

    private HeroItemsLogic() {}

    /** Ô hotbar cố định của 4 kỹ năng: Skill 1 -> 0, Skill 2 -> 1, Skill 3 -> 2, Skill 4 -> 3 (ô hotbar số 4). */
    public static final int[] SKILL_SLOTS = {0, 1, 2, 3};
    /** Ô hotbar cố định của vũ khí tướng (ô hotbar số 5). */
    public static final int WEAPON_SLOT = 4;
    /** Ô hotbar cố định của La Bàn Tây Du (ô hotbar số 9, index 8). */
    public static final int COMPASS_SLOT = 8;

    /** Ô hotbar được phép chứa vật phẩm hệ tướng: 0..4 (4 kỹ năng + vũ khí). */
    public static boolean isLockedHotbarSlot(int rawSlot) {
        return rawSlot >= 0 && rawSlot <= 4;
    }

    /** Ô La Bàn Tây Du được khóa cố định ở ô hotbar số 9 (index 8). */
    public static boolean isCompassSlot(int rawSlot) {
        return rawSlot == COMPASS_SLOT;
    }

    /** Mọi ô được bảo vệ của hệ tướng/TNTD: kỹ năng 1..4, vũ khí 5, La Bàn Tây Du 9. */
    public static boolean isProtectedHotbarSlot(int rawSlot) {
        return isLockedHotbarSlot(rawSlot) || isCompassSlot(rawSlot);
    }

    /** Ô cố định của kỹ năng thứ slotOneBased (1..4); -1 nếu ngoài phạm vi. */
    public static int skillSlot(int slotOneBased) {
        if (slotOneBased < 1 || slotOneBased > 4) return -1;
        return SKILL_SLOTS[slotOneBased - 1];
    }

    /** Vị trí 4 ô cố định cho 4 kỹ năng (index 0..3). */
    public static int[] fixedSkillSlots() {
        return new int[]{0, 1, 2, 3};
    }

    /**
     * Quyết định chặn tương tác với vật phẩm hệ tướng (Lệnh Bài / vũ khí).
     * Khóa cứng: mọi thao tác rời ô 0..4, mở rương/kho đồ ngoài túi người chơi,
     * shift-click, phím số, đổi tay, ném, gom, double-click đều bị chặn.
     */
    public static boolean shouldBlockClick(boolean cursorHero, boolean currentHero, boolean topIsPlayerInv,
                                           int rawSlot, boolean isShift, boolean isNumberKey, boolean isSwapOffhand,
                                           boolean isDrop, boolean isCollect, boolean isDouble) {
        if (!cursorHero && !currentHero) return false;
        if (!topIsPlayerInv) return true;
        if (isNumberKey || isSwapOffhand || isDrop || isCollect || isDouble || isShift) return true;
        if (cursorHero && !isLockedHotbarSlot(rawSlot)) return true;
        if (currentHero && !isLockedHotbarSlot(rawSlot)) return true;
        // Mọi click vào vật phẩm đã khóa đều bị chặn (không cho kéo/thả/đổi chỗ)
        return true;
    }

    /** Có phải vật phẩm giả mạo (có PDC nhưng không đúng chủ sở hữu / tướng hiện tại)? */
    public static boolean isSpoofedOwner(String itemOwnerUuid, String playerUuid) {
        return itemOwnerUuid == null || itemOwnerUuid.isEmpty() || playerUuid == null
                || !itemOwnerUuid.equalsIgnoreCase(playerUuid);
    }

    /** Vật phẩm có thuộc bộ kỹ năng hiện hành của tướng không (chống gắn nhầm tướng cũ). */
    public static boolean matchesHero(String itemHero, String currentHero, String itemSkillId, String expectedSkillId) {
        if (itemHero == null || currentHero == null || !itemHero.equals(currentHero)) return false;
        return expectedSkillId == null || expectedSkillId.equals(itemSkillId);
    }

    /** Ô hotbar kỳ vọng chứa kỹ năng thứ slot (1..4) là ô index (slot-1). */
    public static boolean isExpectedSlot(int slotOneBased, int actualHotbarIndex) {
        return slotOneBased >= 1 && slotOneBased <= 4 && actualHotbarIndex == slotOneBased - 1;
    }
}
