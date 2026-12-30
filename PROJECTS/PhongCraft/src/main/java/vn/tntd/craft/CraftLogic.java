package vn.tntd.craft;

/** Luật chống trùng lặp cường hóa & stack nguyên liệu thuần — ISSUE-017 / IDEA-0057. */
public final class CraftLogic {

    private CraftLogic() {}

    /** Khóa cường hóa theo UUID người chơi: mỗi người 1 khóa độc lập. */
    public static boolean canStartEnhance(java.util.Set<java.util.UUID> active, java.util.UUID player) {
        if (active == null || player == null) return false;
        return active.add(player);
    }

    public static void finishEnhance(java.util.Set<java.util.UUID> active, java.util.UUID player) {
        if (active != null && player != null) active.remove(player);
    }

    /** Nguyên liệu tiêu hao thường KHÔNG được mang UUID ngẫu nhiên (để stack). */
    public static boolean materialShouldHaveUniqueUuid(boolean isEquipment) {
        return isEquipment;
    }

    /** Fail-closed: chỉ cường hóa khi Vault sẵn sàng, có thể cường hóa tiếp và đang cầm đồ hợp lệ. */
    public static boolean canStartEnhanceAction(boolean vaultAvailable, boolean enhanceable, boolean canFurther) {
        return vaultAvailable && enhanceable && canFurther;
    }

    /** All-or-nothing chế tạo: chỉ trừ nguyên liệu khi đủ TOÀN BỘ (không trừ dở dang). */
    public static boolean canCraft(java.util.Map<String, Integer> have, java.util.Map<String, Integer> need) {
        if (have == null || need == null || need.isEmpty()) return false;
        for (java.util.Map.Entry<String, Integer> e : need.entrySet()) {
            Integer h = have.get(e.getKey());
            if (h == null || h < e.getValue()) return false;
        }
        return true;
    }
}
