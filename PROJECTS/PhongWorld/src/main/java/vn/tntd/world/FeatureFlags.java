package vn.tntd.world;

/**
 * FeatureFlagService thuần — IDEA-0803.
 * Bật/tắt tính năng theo tên khóa (lưu config), kiểm tra mặc định an toàn.
 */
public final class FeatureFlags {

    private FeatureFlags() {}

    public static final String TRADE = "trade";
    public static final String MARKET = "market";
    public static final String CRAFT = "craft";
    public static final String BOSS = "boss";
    public static final String QUEST = "quest";
    public static final String RESOURCE_NODES = "nodes";

    /** Mặc định các tính năng cốt lõi bật. */
    public static boolean defaultOn(String flag) {
        if (flag == null) return false;
        switch (flag.toLowerCase()) {
            case TRADE: case MARKET: case CRAFT: case BOSS: case QUEST: case RESOURCE_NODES:
                return true;
            default: return false;
        }
    }

    /** Kiểm tra cờ hợp lệ để tránh gõ sai. */
    public static boolean isKnown(String flag) {
        if (flag == null) return false;
        String f = flag.toLowerCase();
        return f.equals(TRADE) || f.equals(MARKET) || f.equals(CRAFT) || f.equals(BOSS)
                || f.equals(QUEST) || f.equals(RESOURCE_NODES);
    }
}
