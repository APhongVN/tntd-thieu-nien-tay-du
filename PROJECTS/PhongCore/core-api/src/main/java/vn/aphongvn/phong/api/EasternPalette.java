package vn.aphongvn.phong.api;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;

/**
 * Bảng màu Đông Phương + 7 bậc độ hiếm chuẩn Overhaul V2 (Gate B).
 * Màu chính xác đặt trong enum Rarity để đồng bộ xuyên suốt GUI / Lore / Item.
 */
public final class EasternPalette {

    private EasternPalette() {}

    /** Bộ tiên hiệp rực rỡ (L0 chốt 28/12). */
    public static final String COMMON_HEX = "#94A3B8";
    public static final String UNCOMMON_HEX = "#34D399";
    public static final String RARE_HEX = "#38BDF8";
    public static final String EPIC_HEX = "#C084FC";
    public static final String LEGENDARY_HEX = "#FACC15";
    public static final String MYTHIC_HEX = "#F472B6";
    public static final String WARNING_HEX = "#F43F5E";

    /** Màu chủ đạo toàn cục (L0): tím tiên, vàng kim, lam thiên, hồng quang, đỏ son, ngọc bích, nền tối. */
    public static final String ACCENT_PURPLE_HEX = "#A855F7";
    public static final String ACCENT_GOLD_HEX = "#FACC15";
    public static final String ACCENT_BLUE_HEX = "#38BDF8";
    public static final String ACCENT_PINK_HEX = "#F472B6";
    public static final String ACCENT_RED_HEX = "#F43F5E";
    public static final String ACCENT_JADE_HEX = "#34D399";
    public static final String BG_DARK_HEX = "#0F0A1A";

    /** 7 bậc độ hiếm Tiên Hiệp Rực (L0): Phàm · Lương · Linh · Bảo · Thần · Tiên · Tối Thượng. */
    public enum Rarity {
        COMMON("Phàm Phẩm", COMMON_HEX, "•", "§7"),
        UNCOMMON("Lương Phẩm", UNCOMMON_HEX, "◆", "§a"),
        RARE("Linh Phẩm", RARE_HEX, "▲", "§b"),
        EPIC("Bảo Phẩm", EPIC_HEX, "★", "§d"),
        LEGENDARY("Thần Phẩm", LEGENDARY_HEX, "❖", "§6"),
        MYTHIC("Tiên Phẩm", MYTHIC_HEX, "✦", "§d"),
        WARNING("Tối Thượng", WARNING_HEX, "♛", "§c");

        private final String label;
        private final String hex;
        private final String icon;
        private final String legacy;

        Rarity(String label, String hex, String icon, String legacy) {
            this.label = label;
            this.hex = hex;
            this.icon = icon;
            this.legacy = legacy;
        }

        public String label() { return label; }
        public String hex() { return hex; }
        public String icon() { return icon; }
        /** Mã màu legacy tương ứng gần nhất cho danh sách String §. */
        public String legacy() { return legacy; }
        public int rgb() { return parseHex(hex); }
        public TextColor color() { return TextColor.fromHexString(hex); }
        /** Nhãn có icon không trùng mù màu, không bold. */
        public String badge() { return icon + " " + label; }
        /** Nhãn legacy an toàn (0 bold). */
        public String legacyLabel() { return legacy + icon + " " + label; }
    }

    public static int parseHex(String hex) {
        if (hex == null) return 0xE0E0E0;
        String h = hex.startsWith("#") ? hex.substring(1) : hex;
        if (h.length() != 6) return 0xE0E0E0;
        try {
            return Integer.parseInt(h, 16) & 0xFFFFFF;
        } catch (NumberFormatException e) {
            return 0xE0E0E0;
        }
    }

    /** Component màu hex chính xác, ép bold=false/italic=false. */
    public static Component colored(String text, Rarity rarity) {
        Rarity r = rarity == null ? Rarity.COMMON : rarity;
        return TextStyle.text(text == null ? "" : text, r.rgb());
    }

    /** Component hex tùy ý (ví dụ tiêu đề vàng đồng #E8C15A). */
    public static Component hex(String text, String hex) {
        return TextStyle.text(text == null ? "" : text, parseHex(hex));
    }
}
