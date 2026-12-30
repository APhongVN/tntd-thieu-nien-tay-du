package vn.aphongvn.phong.core;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import vn.aphongvn.phong.api.EasternPalette;
import vn.aphongvn.phong.api.TextStyle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * RankCatalog — danh sách hạng thành viên TNTD đồng bộ với nhóm LuckPerms thật.
 * P47: 15 Cảnh Giới Tu Tiên: Phàm Nhân → Sáng Thế (Sáng Thế là đỉnh cao tối thượng).
 */
public final class RankCatalog {

    public static final Key BADGE_FONT = Key.key("tntd", "tntd_rank_badges");

    public static final class RankDef {
        public final String group;
        public final String display;
        public final String hex;
        public final String legacy;
        public final String badge;
        public final String glyph;
        public final String modelId;
        public final String description;
        public final String perkNote;
        public final int weight;

        RankDef(String group, String display, String hex, String legacy, String badge,
                String glyph, String modelId, String description, String perkNote, int weight) {
            this.group = group;
            this.display = display;
            this.hex = hex;
            this.legacy = legacy;
            this.badge = badge;
            this.glyph = glyph;
            this.modelId = modelId;
            this.description = description;
            this.perkNote = perkNote;
            this.weight = weight;
        }
    }

    private static final List<RankDef> RANKS = new ArrayList<>();

    static {
        // Chỉ hiển thị 2 hạng điều hành (ADMIN, HELPER) + thấp nhất là PHÀM NHÂN
        RANKS.add(new RankDef("owner", "Admin", EasternPalette.WARNING_HEX, "§c", "[ᴀᴅᴍɪɴ]",
                "\uE101", "rank_admin", "Điều hành và bảo vệ toàn máy chủ Tây Du", "Toàn quyền quản trị hệ thống", 50));
        RANKS.add(new RankDef("admin", "Admin", EasternPalette.WARNING_HEX, "§c", "[ᴀᴅᴍɪɴ]",
                "\uE101", "rank_admin", "Quản trị nội dung, cân bằng và kỹ thuật", "Toàn quyền điều hành và bảo trì", 40));
        RANKS.add(new RankDef("moderator", "Helper", EasternPalette.UNCOMMON_HEX, "§a", "[ʜᴇʟᴘᴇʀ]",
                "\uE103", "rank_helper", "Hỗ trợ người chơi và giữ trật tự cộng đồng", "Hỗ trợ tân thủ, báo cáo vi phạm", 30));
        RANKS.add(new RankDef("helper", "Helper", EasternPalette.UNCOMMON_HEX, "§a", "[ʜᴇʟᴘᴇʀ]",
                "\uE103", "rank_helper", "Hướng dẫn tân thủ và giải đáp thắc mắc", "Không có quyền quản trị", 20));
        RANKS.add(new RankDef("player", "Phàm Nhân", "#94A3B8", "§f", "[ᴘʜàᴍ ɴʜâɴ]",
                "\uE110", "rank_default", "Hành giả bước đầu trên con đường tu tiên Tây Du", "Mở khóa 1 kho chứa (/kho 1)", 10));
        RANKS.add(new RankDef("default", "Phàm Nhân", "#94A3B8", "§f", "[ᴘʜàᴍ ɴʜâɴ]",
                "\uE110", "rank_default", "Hành giả bước đầu trên con đường tu tiên Tây Du", "Mở khóa 1 kho chứa (/kho 1)", 0));
    }

    /** P47: 15 Cảnh Giới Tu Tiên (Phàm Nhân → Sáng Thế). */
    public static final String[] REALM_NAMES = {
            "Phàm Nhân", "Luyện Khí", "Khai Nguyên", "Ly Hợp", "Chân Nguyên",
            "Thần Du", "Siêu Phàm", "Nhập Thánh", "Thánh Vương", "Hư Vương",
            "Đạo Nguyên", "Đế Tôn", "Khai Thiên", "Tạo Vật", "Sáng Thế"
    };

    public static final int RANK_COUNT = 15;

    public static String realmName(int rank) {
        int i = Math.max(0, Math.min(REALM_NAMES.length - 1, rank - 1));
        return REALM_NAMES[i];
    }

    /** Số lượng kho chứa cá nhân (/kho) mở khóa tăng dần theo 15 bậc tu tiên. */
    public static int vaultLimit(int rank) {
        if (rank >= 15) return 50;
        if (rank >= 14) return 40;
        if (rank >= 13) return 30;
        if (rank >= 12) return 24;
        if (rank >= 11) return 20;
        if (rank >= 10) return 16;
        if (rank >= 9) return 14;
        if (rank >= 8) return 12;
        if (rank >= 7) return 10;
        if (rank >= 6) return 7;
        if (rank >= 5) return 5;
        if (rank >= 4) return 4;
        if (rank >= 3) return 3;
        if (rank >= 2) return 2;
        return 1;
    }

    /** Bậc mở khóa lệnh /fly (Thần Du bậc 6). */
    public static final int FLY_UNLOCK_RANK = 6;
    /** Bậc mở khóa /heal (Nhập Thánh bậc 8). */
    public static final int HEAL_UNLOCK_RANK = 8;
    /** Bậc mở khóa /feed (Thánh Vương bậc 9). */
    public static final int FEED_UNLOCK_RANK = 9;
    /** Bậc mở khóa /repair (Đế Tôn bậc 12). */
    public static final int REPAIR_UNLOCK_RANK = 12;
    /** Bậc mở khóa /buff và bay trong PvP (Khai Thiên bậc 13). */
    public static final int BUFF_UNLOCK_RANK = 13;

    private static final String[] REALM_GLYPHS = {
            "\uE110", "\uE111", "\uE112", "\uE113", "\uE114", "\uE115", "\uE116", "\uE117", "\uE118",
            "✹", "✸", "✷", "✶", "✵", "✺"
    };

    private static final String[] REALM_HEX = {
            "#94A3B8", "#38BDF8", "#22D3EE", "#34D399", "#A3E635",
            "#60A5FA", "#C084FC", "#E879F9", "#FB923C", "#F87171",
            "#2DD4BF", "#FACC15", "#FDE047", "#FDE68A", "#FFD700"
    };

    private RankCatalog() {}

    public static List<RankDef> all() {
        return Collections.unmodifiableList(RANKS);
    }

    public static RankDef resolve(String group) {
        String g = group == null ? "" : group.trim().toLowerCase(Locale.ROOT);
        for (RankDef d : RANKS) if (d.group.equals(g)) return d;
        if (g.equals("helper") || g.equals("support")) return RANKS.get(3);
        if (g.equals("mod") || g.equals("staff")) return RANKS.get(2);
        if (g.equals("vip") || g.equals("member")) return RANKS.get(4);
        return RANKS.get(4);
    }

    public static String badgeOf(String group) {
        return resolve(group).badge;
    }

    public static String glyphOf(String group) {
        return resolve(group).glyph;
    }

    public static String modelOf(String group) {
        return resolve(group).modelId;
    }

    public static Component badgeGlyphComponent(String group) {
        RankDef d = resolve(group);
        return TextStyle.plainStyle(Component.text(d.glyph).style(net.kyori.adventure.text.format.Style.style().font(BADGE_FONT).build()));
    }

    public static String realmGlyph(int rank) {
        int i = Math.max(0, Math.min(REALM_GLYPHS.length - 1, rank - 1));
        return REALM_GLYPHS[i];
    }

    public static String realmHex(int rank) {
        int i = Math.max(0, Math.min(REALM_HEX.length - 1, rank - 1));
        return REALM_HEX[i];
    }

    /** Huy hiệu cảnh giới đầy đủ tiếng Việt có dấu: [Phàm Nhân] ... [Sáng Thế]. */
    public static String realmBadgeLegacy(int rank) {
        return "§8[" + TextStyle.hexTag(realmHex(rank)) + realmName(rank) + "§8]";
    }

    public static Component realmGlyphComponent(int rank) {
        return TextStyle.plainStyle(TextStyle.legacy(realmBadgeLegacy(rank)));
    }

    public static boolean isAdminGroup(String group) {
        String g = group == null ? "" : group.trim().toLowerCase(Locale.ROOT);
        return g.equals("owner") || g.equals("admin") || g.equals("moderator");
    }
}
