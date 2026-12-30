package vn.tntd.world;

/** Luật hitbox điểm nguyên liệu thuần — ISSUE-007 / IDEA-0322. */
public final class NodeHitboxLogic {

    private NodeHitboxLogic() {}

    public static float boxWidth() { return 1.2f; }
    public static float boxHeight() { return 1.6f; }
    public static boolean coversItem(float displayScale) { return boxWidth() >= displayScale && boxHeight() >= displayScale; }
    public static String hitKey(String nodeKey) { return nodeKey + ":hit"; }
    public static String baseKey(String key) {
        if (key == null) return "";
        return key.endsWith(":hit") ? key.substring(0, key.length() - 4) : key;
    }
}
