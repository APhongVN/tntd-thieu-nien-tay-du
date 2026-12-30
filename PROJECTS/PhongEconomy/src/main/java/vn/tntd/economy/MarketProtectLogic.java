package vn.tntd.economy;

/** Luật bảo vệ chợ/NPC thuần — ISSUE-016; IDEA-0683, IDEA-0684. */
public final class MarketProtectLogic {

    private MarketProtectLogic() {}

    /** Vật phẩm bị coi là "custom/đặc biệt" nếu có bất kỳ dấu hiệu nào sau đây. */
    public static boolean isCustomItem(boolean hasDisplayName, boolean hasLore, boolean hasPdc,
                                       boolean hasEnchants, boolean hasCustomModelData) {
        return hasDisplayName || hasLore || hasPdc || hasEnchants || hasCustomModelData;
    }

    /** Có được phép bán cho NPC shop (chỉ đồ vanilla thường, giá hợp lệ, còn hạn mức). */
    public static boolean canSellToNpc(boolean isCustom, boolean validPrice, int allowedDaily, int price) {
        if (isCustom) return false;
        if (!validPrice) return false;
        if (allowedDaily < price || allowedDaily <= 0) return false;
        if (price <= 0) return false;
        return true;
    }

    /** Khóa lưu trữ toàn cục NIL_UUID (issue known: JSON blob dùng chung) — nhận diện để migration. */
    public static boolean isNilKey(java.util.UUID id) {
        return id != null && id.getMostSignificantBits() == 0L && id.getLeastSignificantBits() == 0L;
    }
}
