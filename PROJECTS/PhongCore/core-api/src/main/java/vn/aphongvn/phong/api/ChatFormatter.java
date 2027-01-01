package vn.aphongvn.phong.api;

/**
 * Chuẩn hoá chat an toàn + prefix — IDEA-0729, 0747.
 * Mọi tên người chơi/nội dung chat phải qua escapeMiniMessage trước khi chèn vào tin nhắn MiniMessage.
 */
public final class ChatFormatter {

    private ChatFormatter() {}

    public static final String PREFIX_TNTD = "§8[§bTNTD§8] §f";
    public static final String PREFIX_BOT_HELPER = "§8[§bBotHelper-TNTD§8] §f";
    public static final String PREFIX_BOT_ADMIN = "§8[§bBotHelper-TNTD§8] §f";
    public static final String PREFIX_STAFF = "§e[STAFF] §7";

    /** Tên hiển thị chat an toàn: escape + giới hạn 16 ký tự. */
    public static String safePlayerName(String name) {
        if (name == null) return "";
        String n = name.length() > 16 ? name.substring(0, 16) : name;
        return UiText.escapeMiniMessage(n);
    }

    /** Định dạng chat người chơi: "[Bậc] Tên: nội dung (đã escape, đã bỏ mã màu/bold)". */
    public static String playerChat(String rankLabel, String playerName, String message) {
        String clean = TextStyle.stripBold(message == null ? "" : message);
        clean = clean.replaceAll("§[0-9a-fk-orA-FK-OR]", "");
        String msg = UiText.escapeMiniMessage(clean);
        if (msg.length() > 256) msg = msg.substring(0, 256);
        return "§8[" + (rankLabel == null ? "?" : rankLabel) + "] §f" + safePlayerName(playerName) + "§7: §f" + msg;
    }

    /** Dòng trợ giúp — ẩn lệnh admin nếu isAdmin=false (IDEA-0758). */
    public static String helpLine(boolean isAdmin, String cmd, String desc, boolean adminOnly) {
        if (adminOnly && !isAdmin) return null;
        return "§e/" + cmd + " §7— " + desc;
    }

    /** Một mục trợ giúp (dùng cho cả chat /trogiup lẫn HelpGui 54 ô). */
    public static final class HelpEntry {
        public final String command;
        public final String description;
        public final boolean adminOnly;
        public HelpEntry(String command, String description, boolean adminOnly) {
            this.command = command; this.description = description; this.adminOnly = adminOnly;
        }
    }

    /** Danh sách mục trợ giúp chuẩn theo quyền — ẩn toàn bộ lệnh admin nếu không phải admin. */
    public static java.util.List<HelpEntry> helpEntries(boolean isAdmin) {
        java.util.List<HelpEntry> out = new java.util.ArrayList<>();
        addEntry(out, isAdmin, "tntd", "Mở Đại Sảnh Menu 54 ô (lệnh thương hiệu)", false);
        addEntry(out, isAdmin, "help", "Mở hướng dẫn 54 ô", false);
        addEntry(out, isAdmin, "hoso", "Xem hồ sơ nhân vật 54 ô (rank, tộc, biệt hiệu, tướng, tu vi)", false);
        addEntry(out, isAdmin, "rank", "Bảng cảnh giới tu tiên & nhân sự TNTD", false);
        addEntry(out, isAdmin, "toc", "Mở khóa và kích hoạt 7 tộc Tây Du", false);
        addEntry(out, isAdmin, "nickname", "Mua và đeo 12 biệt hiệu NAME_TAG", false);
        addEntry(out, isAdmin, "thebai", "Rút thẻ bài ngẫu nhiên mỗi ngày (1 lượt miễn phí)", false);
        addEntry(out, isAdmin, "kho", "Mở kho chứa cá nhân (tăng theo cảnh giới)", false);
        addEntry(out, isAdmin, "tongmon <create|join|leave|info|list>", "Quản lý tông môn (alias: /giatoc)", false);
        addEntry(out, isAdmin, "enchants", "Thư viện phù chú tiếng Việt & mở bàn /ce", false);
        addEntry(out, isAdmin, "hero", "Xem chi tiết 30 tướng Tây Du và 4 kỹ năng", false);
        addEntry(out, isAdmin, "heroshop", "Cửa hàng đầu tướng 54 ô — sắp xếp theo giá tăng dần", false);
        addEntry(out, isAdmin, "stats", "Mở bảng tu vi, cảnh giới & tỉ lệ đột phá", false);
        addEntry(out, isAdmin, "dotpha", "Đột phá cảnh giới khi đủ tầng 9/9", false);
        addEntry(out, isAdmin, "skills", "Bảng 4 chiêu & nội tại (GUI 54 ô)", false);
        addEntry(out, isAdmin, "nhiemvu", "Nhiệm vụ chính 5 cõi & nhiệm vụ ngày", false);
        addEntry(out, isAdmin, "warps", "Bản đồ 5 cõi & dịch chuyển", false);
        addEntry(out, isAdmin, "rtp", "Dịch chuyển ngẫu nhiên vào thế giới sinh tồn", false);
        addEntry(out, isAdmin, "events", "Lịch sự kiện theo giờ Việt Nam", false);
        addEntry(out, isAdmin, "boss", "Lịch boss và thông tin boss", false);
        addEntry(out, isAdmin, "chetao", "Xưởng chế tạo vũ khí cờ & nguyên liệu", false);
        addEntry(out, isAdmin, "enhance", "Cường hóa vũ khí cờ +0..+12", false);
        addEntry(out, isAdmin, "ah", "Mở Chợ Đấu Giá 54 ô", false);
        addEntry(out, isAdmin, "shop", "Cửa hàng server (mua vật phẩm thường)", false);
        addEntry(out, isAdmin, "sell", "Bán nhanh đồ thường (chặn đồ custom)", false);
        addEntry(out, isAdmin, "worth", "Xem giá bán vật phẩm đang cầm", false);
        addEntry(out, isAdmin, "auraskills", "Kỹ năng đời sống & chỉ số AuraSkills", false);
        addEntry(out, isAdmin, "mail", "Hộp thư nhận đồ/Linh Thạch trả về", false);
        addEntry(out, isAdmin, "trade <tên>", "Giao dịch trực tiếp gần (escrow)", false);
        addEntry(out, isAdmin, "lock", "Khóa/mở khóa vật phẩm đang cầm", false);
        addEntry(out, isAdmin, "report <lý do>", "Báo lỗi hoặc nghi ngờ gian lận", false);
        addEntry(out, isAdmin, "ask <câu hỏi>", "Trợ lý AI máy chủ TNTD", false);
        addEntry(out, isAdmin, "link", "Mã liên kết Discord", false);
        addEntry(out, isAdmin, "settings", "Cài đặt cá nhân (phím chiêu, La Bàn, giáp...)", false);
        // Lệnh admin — chỉ hiện cho admin
        addEntry(out, isAdmin, "thongbao <nội dung>", "Gửi thông báo toàn máy chủ", true);
        addEntry(out, isAdmin, "tntd status", "Kiểm tra hệ thống", true);
        addEntry(out, isAdmin, "tntd reward <player> <money> <xp> <reason>", "Trao thưởng", true);
        addEntry(out, isAdmin, "phongadmin", "Cổng quản trị các module", true);
        addEntry(out, isAdmin, "ecoadmin", "Quản trị kinh tế (freeze/report/trace/reconcile)", true);
        addEntry(out, isAdmin, "flag", "Bật/tắt cờ tính năng (list/enable/disable)", true);
        addEntry(out, isAdmin, "phongadmin ops compensate <player> <linh_thach> <reason>", "Bồi thường người chơi qua hộp thư", true);
        return out;
    }

    private static void addEntry(java.util.List<HelpEntry> out, boolean isAdmin, String cmd, String desc, boolean adminOnly) {
        if (adminOnly && !isAdmin) return;
        out.add(new HelpEntry(cmd, desc, adminOnly));
    }

    /**
     * Danh sách lệnh trợ giúp chuẩn: ẩn toàn bộ lệnh admin nếu không phải admin.
     * Trả về các dòng đã định dạng (đã escape, không bold).
     */
    public static java.util.List<String> helpLines(boolean isAdmin) {
        java.util.List<String> out = new java.util.ArrayList<>();
        for (HelpEntry e : helpEntries(isAdmin)) {
            String line = helpLine(isAdmin, e.command, e.description, e.adminOnly);
            if (line != null) out.add(line);
        }
        return out;
    }
}
