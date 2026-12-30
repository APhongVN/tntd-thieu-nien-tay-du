package vn.aphongvn.phong.core.gui;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import vn.aphongvn.phong.api.ChatFormatter;
import vn.aphongvn.phong.api.MenuService;
import vn.aphongvn.phong.api.ScreenLayout;
import vn.aphongvn.phong.api.TextStyle;

import java.util.ArrayList;
import java.util.List;

/**
 * HelpGui 54 ô (6×9) — Trung tâm hướng dẫn 12 mục (ĐẠI TU 100 ĐIỂM §10):
 *  1 Tân thủ · 2 Chọn & mua tướng · 3 Sử dụng 4 kỹ năng · 4 Nâng cấp/cường hóa · 5 Nhiệm vụ ·
 *  6 Kiếm tiền · 7 Sự kiện · 8 5 cõi & bản đồ · 9 Danh sách lệnh · 10 Chủng tộc/sức mạnh ·
 *  11 Hỗ trợ & liên hệ · 12 Câu hỏi thường gặp.
 * Mọi nút đều thật; nội dung dài tự động chia trang (6 dòng/trang), không dồn một item.
 * Không phủ kính kín khung; ẩn lệnh admin với người chơi.
 */
public final class HelpGui {

    public static final int SIZE = 54;
    public static final int HEADER_SLOT = 4;
    public static final int CLOSE_SLOT = 53;
    public static final int FIRST_SLOT = 9;
    public static final int MAX_ENTRIES = 36;
    public static final int BACK_TO_HELP_SLOT = ScreenLayout.SLOT_LOBBY;
    public static final int PREV_SLOT = ScreenLayout.SLOT_PREV;
    public static final int NEXT_SLOT = ScreenLayout.SLOT_NEXT;
    public static final int LINES_PER_PAGE = 6;

    /** 12 mục bắt buộc — id, tiêu đề, mô tả ngắn, lệnh gợi ý (có thể rỗng). */
    public static final String[][] SECTIONS = {
            {"newbie", "Tân thủ nhập môn", "Bắt đầu: nhận vũ khí cờ, mua đầu tướng, đi cõi đầu tiên", "tntd"},
            {"hero_buy", "Xem & mua tướng", "30 tướng, đầu tướng vĩnh viễn, giá tăng dần theo độ hiếm", "heroshop"},
            {"skills", "Sử dụng 4 kỹ năng", "Kỹ năng cố định theo phím tùy chỉnh, tự quay về ô vũ khí", "skills"},
            {"upgrade", "Nâng cấp & cường hóa", "Tu vi 15 bậc × 9 tầng, đột phá, cường hóa +0..+12", "stats"},
            {"quests", "Nhiệm vụ", "Chuỗi chính 5 cõi kể chuyện Tây Du + nhiệm vụ ngày", "nhiemvu"},
            {"money", "Kiếm Linh Thạch", "Nhiệm vụ, boss, bán đồ thường, chợ đấu giá", "ah"},
            {"events", "Sự kiện & Boss", "Lịch sự kiện giờ VN, BossBar đếm ngược, boss 20:00", "events"},
            {"regions", "5 cõi & bản đồ", "Trung Tâm, Hoa Quả Sơn, Long Cung, Địa Phủ, Thiên Đình, Tây Thiên", "warps"},
            {"commands", "Danh sách lệnh", "Toàn bộ lệnh cơ bản và lệnh quản trị theo quyền", "commands"},
            {"races", "Chủng tộc & sức mạnh", "Tiên/Phật/Yêu/Nhân/Thần/Long/Quỷ tộc và vai trò 4 nhóm", "toc"},
            {"support", "Hỗ trợ & liên hệ", "Báo lỗi, hỏi trợ lý, liên kết Discord, cài đặt cá nhân", "ask"},
            {"faq", "Câu hỏi thường gặp", "Giải đáp nhanh các câu hỏi hay gặp nhất", "ask"}
    };

    /** Ô thẻ 12 mục trên menu chính — giãn cách rõ ràng, không phủ kính. */
    private static final int[] SECTION_SLOTS = {10, 12, 14, 16, 19, 21, 23, 25, 28, 30, 32, 34};
    private static final int[] LIST_SLOTS = {10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25, 28, 29, 30, 31, 32, 33, 34, 37, 38, 39, 40, 41, 42, 43};

    private final BaseScreen base;

    public HelpGui(MenuService menus) {
        this.base = new BaseScreen(menus);
    }

    /** Ô nội dung cho mục thứ i (0..35): dùng lưới bên trong viền kính đen, tránh ô viền. */
    public static int slotOf(int index) {
        if (index < 0 || index >= MAX_ENTRIES) return -1;
        int[] inner = {10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25, 28, 29, 30, 31, 32, 33, 34, 37, 38, 39, 40, 41, 42, 43, 10, 11, 12, 13, 14, 15, 16, 19};
        return inner[index];
    }

    /** Lệnh gốc thực thi được an toàn từ mục trợ giúp (bỏ phần tham số mẫu). */
    public static String commandToRun(String entryCommand) {
        if (entryCommand == null) return "";
        String c = entryCommand.trim();
        if (c.isEmpty() || c.contains("<") || c.contains("commands")) return "";
        return c;
    }

    public static String sectionBody(String id, boolean isAdmin) {
        switch (id == null ? "" : id) {
            case "newbie":
                return "§8▬▬▬ TÂN THỦ NHẬP MÔN ▬▬▬\n"
                        + "§fBước 1: Tân thủ nhận vũ khí §eThương Thiên Chiến Kỳ §fvà §eLa Bàn Tây Du §ftrong túi.\n"
                        + "§fBước 2: Làm nhiệm vụ §e/nhiemvu §fvà đánh quái để kiếm Linh Thạch mua đầu tướng tại §e/heroshop§f.\n"
                        + "§fBước 3: Chuột phải đầu tướng để xác nhận kích hoạt — §a4 kỹ năng §fgán vào phím chiêu.\n"
                        + "§fBước 4: Bấm phím §e1 · 2 · 3 · 4 §fđể tung chiêu, tự quay về ô §e5 §f(vũ khí cờ).\n"
                        + "§fBước 5: Dùng §e/warps §fđi 5 thế giới Tây Du hoặc §e/rtp §fsinh tồn.\n"
                        + "§fBước 6: Mở §e/tntd §fhoặc chuột phải La Bàn để truy cập nhanh mọi tính năng.";
            case "hero_buy":
                return "§8▬▬▬ XEM & MUA TƯỚNG ▬▬▬\n"
                        + "§fTổng cộng §e30 tướng §f× 4 kỹ năng = §e120 chiêu.\n"
                        + "§f• §e/heroshop §f— Cửa hàng đầu tướng sắp xếp giá tăng dần (bấm mua nhận vật phẩm đầu tướng).\n"
                        + "§f• Chuột phải đầu tướng để xác nhận kích hoạt; có thể bán lại trên chợ đấu giá §e/ah§f.\n"
                        + "§f• §e/hero §f— Chỉ xem chi tiết 30 tướng, kỹ năng và mô tả (không chọn tại đây).\n"
                        + "§f• Vũ khí cờ độc lập hoàn toàn với tướng và không mất khi đổi tướng.\n"
                        + "§f• Giá từ Thường §e1.500 Linh Thạch §ftới Huyền Thoại §e12.000 Linh Thạch§f.";
            case "skills":
                return "§8▬▬▬ SỬ DỤNG 4 KỸ NĂNG ▬▬▬\n"
                        + "§aPhím 1 · 2 · 3 · 4 (tùy chỉnh): §fBấm trực tiếp ô kỹ năng để tung chiêu ngay.\n"
                        + "§fTự động quay về ô §e5 §f(vũ khí cờ) ngay sau khi ra chiêu.\n"
                        + "§bVũ khí cờ: §fKhông bị khóa — tự do đổi, cất §e/kho §fhoặc bán tại §e/ah§f.\n"
                        + "§eTùy chỉnh phím: §fMở §e/settings §fđể gán từng ô phím bất kỳ cho 4 chiêu và bật/tắt La Bàn.\n"
                        + "§dHồi chiêu: §fHiện trên mô hình kỹ năng riêng và thanh ActionBar.\n"
                        + "§6Xem chi tiết: §fGõ §e/skills §fđể đọc sát thương, hồi chiêu, mana và mô tả.";
            case "upgrade":
                return "§8▬▬▬ NÂNG CẤP & CƯỜNG HÓA ▬▬▬\n"
                        + "§f• Tu vi §e15 bậc × 9 tầng = 135 bước§f: săn quái, làm nhiệm vụ, boss để nhận XP.\n"
                        + "§f• Cảnh giới: Phàm Nhân → Thần Du §f(mở §e/fly§f, 7 kho) → Nhập Thánh §f(mở §e/heal§f) → Thánh Vương §f(mở §e/feed§f) → Đế Tôn §f(mở §e/repair§f) → Khai Thiên §f(mở §e/buff§f) → Sáng Thế.\n"
                        + "§f• §e/stats §fmở bảng tu vi; đủ tầng 9 và đủ XP dùng §e/dotpha §fđể đột phá.\n"
                        + "§f• §e/enhance §fmở bàn cường hóa vũ khí cờ §e+0..+12§f.\n"
                        + "§f• §e/chetao §fxưởng chế tạo vũ khí cờ theo chuỗi từng ải và đan dược.\n"
                        + "§f• §e/enchants §fxem thư viện phù chú; §e/ce §fvà §e/tinker §fmở hệ phù chú.\n"
                        + "§f• §e/rank §fxem bảng cảnh giới; §e/toc §fmở khóa tộc; §e/nickname §fmua biệt hiệu.";
            case "quests":
                return "§8▬▬▬ NHIỆM VỤ ▬▬▬\n"
                        + "§f• §e/nhiemvu §fmở Sổ Nhiệm Vụ 54 ô: 15 nhiệm vụ cốt truyện 5 cõi + 3 nhiệm vụ ngày.\n"
                        + "§f• Mỗi cõi kể một chương truyện Tây Du: quét yêu, hộ kinh, hái linh dược, diệt thủ lĩnh.\n"
                        + "§f• Hoàn thành nhiệm vụ ngày nhận §e100 Linh Thạch§f; chuỗi chính nhận XP và vật phẩm.\n"
                        + "§f• Bấm icon nhiệm vụ trong GUI để xem tiến độ và nhận thưởng trực tiếp.";
            case "money":
                return "§8▬▬▬ KIẾM LINH THẠCH ▬▬▬\n"
                        + "§f• §e/nhiemvu §f— nhiệm vụ ngày §e100 Linh Thạch§f/ngày và chuỗi chính.\n"
                        + "§f• §e/boss §f— đánh Boss thế giới 20:00 nhận §e2.000–5.000 Linh Thạch§f + vật phẩm.\n"
                        + "§f• §e/shop §f— cửa hàng server; §e/sell §fbán nhanh đồ thường.\n"
                        + "§f• §e/ah §f— chợ đấu giá người chơi.\n"
                        + "§f• §e/worth §fxem giá vật phẩm; §e/trade <tên> §fgiao dịch trực tiếp.\n"
                        + "§f• §e/mail §f— hộp thư nhận đồ/Linh Thạch; §e/lock §fkhóa vật phẩm.";
            case "events":
                return "§8▬▬▬ SỰ KIỆN & BOSS ▬▬▬\n"
                        + "§f• Lịch sự kiện theo giờ Việt Nam (Asia/Ho_Chi_Minh):\n"
                        + "§f  Thứ 2 · 20:00 Boss Tuần · Thứ 3 · 20:30 Đấu Trường Bình Đẳng\n"
                        + "§f  Thứ 5 · 20:00 Boss Hoa Quả Sơn · Thứ 7 · 10:00 Cuối Tuần ×2 XP · CN · 20:00 Đại Chiến Boss.\n"
                        + "§f• Phát thông báo tellraw toàn máy chủ trước §e10 phút §fvà §e3 phút§f.\n"
                        + "§f• §e/events §fxem lịch sự kiện; §e/boss §fxem lịch boss và khu vực 5 cõi.";
            case "regions":
                return "§8▬▬▬ 5 CÕI & BẢN ĐỒ ▬▬▬\n"
                        + "§f• §eĐại Sảnh §f— vùng an toàn: mua tướng, chế tạo, nhận nhiệm vụ, gặp NPC.\n"
                        + "§f• §aHoa Quả Sơn §f— bậc 1, núi rừng thác nước, nguyên liệu Đào Tiên/Linh Mộc.\n"
                        + "§f• §bĐông Hải Long Cung §f— bậc 3, thủy cung san hô, Long Lân/Trân Châu.\n"
                        + "§f• §5U Minh Địa Phủ §f— bậc 5, âm phủ u minh, Minh Thiết/Hồn Hỏa.\n"
                        + "§f• §eThiên Đình §f— bậc 7, thiên cung trên mây, Tinh Thần Sa/Tiên Ngọc.\n"
                        + "§f• §dTây Thiên §f— bậc 9, chùa tháp Linh Sơn, Bồ Đề Tử/Xá Lợi.\n"
                        + "§f• §e/warps §fdịch chuyển có hiệu ứng thăng thiên & tia sét; §e/rtp §fvào sinh tồn.";
            case "races":
                return "§8▬▬▬ CHỦNG TỘC & SỨC MẠNH ▬▬▬\n"
                        + "§f• 7 tộc trong §e/toc§f: Nhân, Yêu, Tiên, Phật, Long, Thần, Quỷ — phải mua mở khóa mới kích hoạt.\n"
                        + "§f• Tộc độc lập với tướng và lưu vĩnh viễn khi đổi tướng.\n"
                        + "§f• Cảnh giới tu tiên xem tại §e/rank §f(15 bậc: Phàm Nhân → Sáng Thế).\n"
                        + "§f• Biệt hiệu mua tại §e/nickname §f(12 mẫu NAME_TAG; chỉ Admin đổi tên tự do).";
            case "commands": {
                StringBuilder sb = new StringBuilder("§8▬▬▬ DANH SÁCH LỆNH ▬▬▬\n");
                sb.append("§fCác lệnh đang mở cho bạn (bấm nút bên dưới để mở trang lệnh đầy đủ):\n");
                for (ChatFormatter.HelpEntry e : ChatFormatter.helpEntries(isAdmin)) {
                    if (e.adminOnly) continue;
                    sb.append("§e/").append(e.command).append(" §8— §f").append(e.description).append("\n");
                }
                return sb.toString();
            }
            case "support":
                return "§8▬▬▬ HỖ TRỢ & LIÊN HỆ ▬▬▬\n"
                        + "§f• §e/ask <câu hỏi> §f— trợ lý AI máy chủ TNTD (chỉ giải đáp chuyện liên quan game/server).\n"
                        + "§f• §e/report <lý do> §f— báo lỗi/nghi ngờ gian lận tới quản trị viên.\n"
                        + "§f• §e/settings §f— cài đặt bảng điểm, phím chiêu, La Bàn, ẩn hiện giáp.\n"
                        + "§f• §e/link §f— lấy mã liên kết Discord (6 số, hết hạn 10 phút).";
            case "faq":
                return "§8▬▬▬ CÂU HỎI THƯỜNG GẶP ▬▬▬\n"
                        + "§fHỏi: Không đủ 4 kỹ năng? → Chọn lại đầu tướng đã mua hoặc kiểm tra phím trong §e/settings§f.\n"
                        + "§fHỏi: Đổi tướng có mất vũ khí cờ không? → Không, vũ khí cờ độc lập hoàn toàn với tướng.\n"
                        + "§fHỏi: Chế tạo vũ khí cờ như thế nào? → Cây miễn phí không dùng để ghép; ải 1 dùng nguyên liệu, từ ải 2 dùng cây ải trước.\n"
                        + "§fHỏi: Khi nào được dùng /fly? → Từ cảnh giới §bThần Du §f(bậc 6/15) trở lên.\n"
                        + "§fHỏi: Boss xuất hiện khi nào? → 20:00 giờ VN theo lịch tuần (xem §e/boss §fhoặc §e/events§f).";
            default:
                return "§fMục này chưa có nội dung.";
        }
    }

    public void open(Player p, boolean isAdmin) {
        openMain(p, isAdmin);
    }

    public void openMain(Player p, boolean isAdmin) {
        MenuService.Menu menu = base.create("Hướng dẫn · Thiếu Niên Tây Du", SIZE);
        menu.getInventory().setItem(HEADER_SLOT, icon(Material.BOOK, "§6Hướng dẫn Thiếu Niên Tây Du",
                List.of("§fTrung tâm hướng dẫn 12 mục — bấm 1 mục để xem chi tiết từng trang",
                        "§fMọi nội dung tự chia trang thành nhiều thẻ màu rõ ràng",
                        "§eMở nhanh: §f/tntd · /help")));

        Material[] mats = {Material.OAK_SAPLING, Material.PLAYER_HEAD, Material.BLAZE_ROD, Material.EXPERIENCE_BOTTLE,
                Material.WRITABLE_BOOK, Material.GOLD_INGOT, Material.NETHER_STAR, Material.COMPASS,
                Material.COMMAND_BLOCK, Material.DRAGON_BREATH, Material.ENDER_PEARL, Material.KNOWLEDGE_BOOK};
        for (int i = 0; i < SECTIONS.length && i < SECTION_SLOTS.length; i++) {
            String id = SECTIONS[i][0];
            String title = SECTIONS[i][1];
            String desc = SECTIONS[i][2];
            int slot = SECTION_SLOTS[i];
            Material mat = i >= mats.length ? Material.PAPER : mats[i];
            base.buttonNoDebounce(menu, slot, icon(mat, "§6" + (i + 1) + ". " + title,
                    List.of("§f" + desc, "§e▸ Bấm để xem chi tiết")), player -> openSection(player, id, isAdmin));
        }

        base.buttonNoDebounce(menu, 40, icon(Material.PAPER, "§eDanh sách lệnh đầy đủ",
                List.of("§fHiển thị toàn bộ lệnh bạn được dùng" + (isAdmin ? " (kèm lệnh admin)" : ""),
                        "§e▸ Bấm để mở trang lệnh")), player -> openCommands(player, isAdmin));
        base.buttonNoDebounce(menu, 42, icon(Material.ENCHANTED_BOOK, "§6Thư viện phù chú Tây Du",
                List.of("§fXem thư viện phù chú tiếng Việt đang bật", "§e▸ Bấm để mở /enchants")), player -> {
            player.closeInventory();
            player.performCommand("enchants");
        });
        base.buttonNoDebounce(menu, BACK_TO_HELP_SLOT, icon(Material.ARROW, "§6Về Đại Sảnh",
                List.of("§fMở /tntd — Đại Sảnh Menu 54 ô")), player -> {
            player.closeInventory();
            player.performCommand("tntd");
        });
        base.buttonNoDebounce(menu, 50, icon(Material.ENDER_PEARL, "§bTrợ lý AI / FAQ",
                List.of("§fMở trợ lý máy chủ /ask")), player -> {
            player.closeInventory();
            player.performCommand("ask");
        });
        base.setCloseAt(menu, CLOSE_SLOT);
        vn.aphongvn.phong.core.PhongCore core = vn.aphongvn.phong.core.PhongCore.get();
        if (core != null) core.menus().open(p, menu);
    }

    public void openSection(Player p, String id, boolean isAdmin) {
        openSection(p, id, isAdmin, 0);
    }

    public void openSection(Player p, String id, boolean isAdmin, int page) {
        String body = sectionBody(id, isAdmin);
        List<String> all = new ArrayList<>();
        for (String raw : body.split("\n")) {
            String trimmed = raw.trim();
            if (trimmed.isEmpty() || trimmed.contains("▬▬▬")) continue;
            all.add(trimmed.startsWith("§") ? trimmed : "§f" + trimmed);
        }
        int perPage = 7;
        int pages = Math.max(1, (all.size() + perPage - 1) / perPage);
        int safePage = Math.max(0, Math.min(pages - 1, page));
        String title = "Hướng Dẫn · " + sectionTitle(id) + (pages > 1 ? " (" + (safePage + 1) + "/" + pages + ")" : "");
        MenuService.Menu menu = base.create(title, SIZE);
        menu.getInventory().setItem(HEADER_SLOT, icon(Material.KNOWLEDGE_BOOK,
                "§6✦ " + TextStyle.smallCapsVi(sectionTitle(id)),
                List.of("§8 · §fTrang §e" + (safePage + 1) + "§8/§f" + pages,
                        "§8 · §fMỗi ý tách thành 1 thẻ màu riêng dễ đọc.")));
        // P45: Tách từng dòng thành các thẻ item nhiều màu thay vì dồn hết vào 1 cuốn sách
        int[] cardSlots = {19, 20, 21, 22, 23, 24, 25};
        Material[] cardMats = {Material.PAPER, Material.BOOK, Material.GOLD_NUGGET, Material.EMERALD,
                Material.PRISMARINE_SHARD, Material.NETHER_STAR, Material.MAP};
        String[] cardCols = {"§e", "§b", "§a", "§d", "§6", "§f", "§3"};
        int from = safePage * perPage;
        for (int i = 0; i < perPage && from + i < all.size(); i++) {
            String line = all.get(from + i);
            Material cm = cardMats[i % cardMats.length];
            String col = cardCols[i % cardCols.length];
            List<String> lines = new ArrayList<>(vn.aphongvn.phong.api.LoreComposer.wrapWords(line));
            menu.getInventory().setItem(cardSlots[i], icon(cm, col + "✦ " + TextStyle.smallCapsVi("Mục " + (from + i + 1)), lines));
        }
        if (safePage > 0) {
            base.buttonNoDebounce(menu, PREV_SLOT, icon(Material.ARROW, "§eTrang trước",
                    List.of("§7Về trang " + safePage + "/" + pages)),
                    player -> openSection(player, id, isAdmin, safePage - 1));
        }
        if (safePage + 1 < pages) {
            base.buttonNoDebounce(menu, NEXT_SLOT, icon(Material.ARROW, "§eTrang sau",
                    List.of("§7Sang trang " + (safePage + 2) + "/" + pages)),
                    player -> openSection(player, id, isAdmin, safePage + 1));
        }
        if ("commands".equals(id)) {
            base.buttonNoDebounce(menu, 31, icon(Material.PAPER, "§aMở trang danh sách lệnh",
                    List.of("§7Bấm để mở danh sách lệnh có thể bấm chạy")), player -> openCommands(player, isAdmin));
        } else {
            String cmd = sectionCommand(id);
            if (!cmd.isEmpty()) {
                base.buttonNoDebounce(menu, 31, icon(Material.EMERALD, "§aMở tính năng liên quan: §f/" + cmd,
                        List.of("§7Bấm để chạy /" + cmd)), player -> {
                    player.closeInventory();
                    player.performCommand(cmd);
                });
            }
        }
        base.buttonNoDebounce(menu, BACK_TO_HELP_SLOT, icon(Material.ARROW, "§6Quay lại 12 mục",
                List.of("§7Về trang hướng dẫn chính")), player -> openMain(player, isAdmin));
        base.setCloseAt(menu, CLOSE_SLOT);
        vn.aphongvn.phong.core.PhongCore core = vn.aphongvn.phong.core.PhongCore.get();
        if (core != null) core.menus().open(p, menu);
    }

    public void openCommands(Player p, boolean isAdmin) {
        List<ChatFormatter.HelpEntry> entries = ChatFormatter.helpEntries(isAdmin);
        int perPage = LIST_SLOTS.length;
        int pages = Math.max(1, (entries.size() + perPage - 1) / perPage);
        renderCommandsPage(p, isAdmin, 0, pages, perPage);
    }

    private void renderCommandsPage(Player p, boolean isAdmin, int page, int pages, int perPage) {
        List<ChatFormatter.HelpEntry> entries = ChatFormatter.helpEntries(isAdmin);
        int safePage = Math.max(0, Math.min(pages - 1, page));
        MenuService.Menu menu = base.create("Danh sách lệnh · Trang " + (safePage + 1) + "/" + pages, SIZE);
        menu.getInventory().setItem(HEADER_SLOT, icon(Material.BOOK,
                "§6Danh sách lệnh (" + entries.size() + ")",
                List.of("§fTrang §e" + (safePage + 1) + "§f/§e" + pages + " §8· §f" + perPage + " lệnh/trang",
                        "§fBấm vào một mục để chạy lệnh hợp lệ",
                        "§eMở nhanh: §f/tntd · /help")));
        int start = safePage * perPage;
        for (int i = 0; i < perPage && start + i < entries.size(); i++) {
            ChatFormatter.HelpEntry e = entries.get(start + i);
            int slot = LIST_SLOTS[i];
            List<String> lore = new ArrayList<>();
            lore.add("§f" + e.description);
            String runnable = commandToRun(e.command);
            if (!runnable.isEmpty()) lore.add("§e▸ Bấm để chạy /" + runnable);
            else lore.add("§fGõ lệnh kèm tham số trong chat");
            if (e.adminOnly) lore.add("§cLệnh quản trị");
            String display = "§e/" + e.command;
            base.buttonNoDebounce(menu, slot, icon(Material.PAPER, display, lore), player -> {
                player.closeInventory();
                if (!runnable.isEmpty()) {
                    try { player.performCommand(runnable); }
                    catch (Throwable t) { vn.aphongvn.phong.api.Diag.debug("HelpGui.run", t); }
                } else {
                    player.sendMessage(TextStyle.legacy("§fDùng: §e/" + e.command));
                }
            });
        }
        if (safePage > 0) {
            base.buttonNoDebounce(menu, PREV_SLOT, icon(Material.ARROW, "§eTrang trước",
                    List.of("§fVề trang " + safePage + "/" + pages)),
                    player -> renderCommandsPage(player, isAdmin, safePage - 1, pages, perPage));
        }
        if (safePage + 1 < pages) {
            base.buttonNoDebounce(menu, NEXT_SLOT, icon(Material.ARROW, "§eTrang sau",
                    List.of("§fSang trang " + (safePage + 2) + "/" + pages)),
                    player -> renderCommandsPage(player, isAdmin, safePage + 1, pages, perPage));
        }
        base.buttonNoDebounce(menu, BACK_TO_HELP_SLOT, icon(Material.ARROW, "§6Quay lại 12 mục",
                List.of("§fVề trang hướng dẫn chính")), player -> openMain(player, isAdmin));
        base.setCloseAt(menu, CLOSE_SLOT);
        vn.aphongvn.phong.core.PhongCore core = vn.aphongvn.phong.core.PhongCore.get();
        if (core != null) core.menus().open(p, menu);
    }

    private static int indexOfSection(String id) {
        for (int i = 0; i < SECTIONS.length; i++) if (SECTIONS[i][0].equals(id)) return i;
        return 0;
    }

    private static String sectionTitle(String id) {
        for (String[] s : SECTIONS) if (s[0].equals(id)) return s[1];
        return "Hướng dẫn";
    }

    private static String sectionCommand(String id) {
        for (String[] s : SECTIONS) if (s[0].equals(id)) return s[3];
        return "";
    }

    private static ItemStack icon(Material mat, String name, List<String> lines) {
        ItemStack it = new ItemStack(mat);
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            meta.displayName(TextStyle.legacy(name));
            List<Component> lore = new ArrayList<>();
            for (String s : lines) lore.add(TextStyle.legacy(s));
            vn.aphongvn.phong.api.TextStyle.setWrappedLore(meta, lore);
            it.setItemMeta(meta);
        }
        return it;
    }
}
