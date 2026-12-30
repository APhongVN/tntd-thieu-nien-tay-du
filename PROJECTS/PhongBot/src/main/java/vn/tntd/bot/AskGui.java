package vn.tntd.bot;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import vn.aphongvn.phong.api.MenuService;
import vn.aphongvn.phong.api.ScreenLayout;
import vn.aphongvn.phong.api.TextStyle;
import vn.aphongvn.phong.core.gui.BaseScreen;

import java.util.ArrayList;
import java.util.List;

/** AskGui — menu hỏi đáp 54 ô (chủ đề thường gặp + mở FAQ); mọi nút đều thực thi /ask thật. */
public final class AskGui {

    public static final int SIZE = 54;
    public static final int HEADER_SLOT = 4;
    public static final int BACK_SLOT = ScreenLayout.SLOT_PREV;
    public static final int CLOSE_SLOT = ScreenLayout.SLOT_CLOSE;

    private static final String[][] TOPICS = {
            {"tu vi", "Tu vi & cách lên bậc — hỏi /ask tu vi", "tntd_tuvi"},
            {"tuong", "Tướng & mua Lệnh Bài — /heroshop · /hero", "tntd_tuong"},
            {"chieu", "Kỹ năng cố định ô 1-4 & combo — /skills", "tntd_chieu"},
            {"nhiem vu", "Nhiệm vụ chính 5 cõi & nhiệm vụ ngày", "tntd_nhiemvu"},
            {"boss", "Lịch Boss 20:00 & địa điểm", "tntd_boss"},
            {"tien", "Linh Thạch: kiếm & tiêu — /shop /ah", "tntd_tien"},
            {"che tao", "Chế tạo 3 tầng & cường hóa +0..+12", "tntd_chetao"},
            {"di chuyen", "5 cõi & cổng khóa bậc — /warps", "tntd_dichuyen"},
            {"su kien", "Sự kiện theo giờ VN — /events", "tntd_sukien"},
            {"phu chu", "Phù chú & kỹ năng đời sống", "tntd_phuchu"},
            {"huyet mach", "Huyết mạch & chỉ số chiến đấu", "tntd_huyetmach"},
            {"loi the", "Lợi thế Bát Mạch & nâng cấp", "tntd_loithe"}
    };

    private final PhongCoreRef core;
    private final BaseScreen base;

    /** Wrapper tránh import vòng; lưu trực tiếp MenuService. */
    private static final class PhongCoreRef {
        final MenuService menus;
        PhongCoreRef(MenuService menus) { this.menus = menus; }
    }

    public AskGui(MenuService menus) {
        this.core = new PhongCoreRef(menus);
        this.base = new BaseScreen(menus);
    }

    public void open(Player p) {
        MenuService.Menu menu = base.create("Trợ lý hỗ trợ · Thiếu Niên Tây Du", SIZE);
        menu.getInventory().setItem(HEADER_SLOT, icon(Material.ENDER_PEARL, "§bTrợ lý hỗ trợ Thiếu Niên Tây Du",
                List.of("§7Bấm một chủ đề để hỏi /ask ngay",
                        "§7Hoặc gõ: §e/ask <câu hỏi>",
                        "§7Ví dụ: /ask tu vi, /ask hero, /ask boss, /ask craft",
                        "§8Trợ lý trả lời FAQ + KB nội bộ; không tiết lộ dữ liệu riêng tư.")));
        for (int i = 0; i < TOPICS.length; i++) {
            String q = TOPICS[i][0];
            String desc = TOPICS[i][1];
            String iconKey = TOPICS[i][2];
            // Đảm bảo câu hỏi hỏi đúng từ khóa người dùng thấy
            final String askQuery = q;
            int slot = 10 + i;
            if (slot >= 45) break;
            Material mat = iconMaterial(i);
            base.buttonNoDebounce(menu, slot, icon(mat, "§6" + desc, List.of("§7Câu hỏi: §f/ask " + askQuery,
                    "§e▸ Bấm để hỏi ngay")), player -> {
                player.closeInventory();
                player.performCommand("ask " + askQuery);
            });
        }
        base.buttonNoDebounce(menu, 38, icon(Material.BOOK, "§6Hướng dẫn đầy đủ 12 mục (/help)",
                List.of("§7Hướng dẫn tân thủ, tướng, kỹ năng, nhiệm vụ, tiền, sự kiện...",
                        "§e▸ Bấm để mở /help")), player -> {
            player.closeInventory();
            player.performCommand("help");
        });
        base.buttonNoDebounce(menu, BACK_SLOT, icon(Material.COMPASS, "§6Về Đại Sảnh",
                List.of("§7Mở /tntd")), player -> {
            player.closeInventory();
            player.performCommand("tntd");
        });
        base.setCloseAt(menu, CLOSE_SLOT);
        core.menus.open(p, menu);
    }

    private static Material iconMaterial(int i) {
        Material[] mats = {Material.EXPERIENCE_BOTTLE, Material.PLAYER_HEAD, Material.BLAZE_ROD, Material.WRITABLE_BOOK,
                Material.DRAGON_EGG, Material.GOLD_INGOT, Material.ANVIL, Material.COMPASS,
                Material.NETHER_STAR, Material.ENCHANTED_BOOK, Material.REDSTONE, Material.EMERALD};
        return mats[Math.max(0, Math.min(mats.length - 1, i))];
    }

    private static ItemStack icon(Material mat, String name, List<String> loreLines) {
        ItemStack it = new ItemStack(mat);
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            meta.displayName(TextStyle.legacy(name));
            List<Component> lore = new ArrayList<>();
            for (String s : loreLines) lore.add(TextStyle.legacy(s));
            vn.aphongvn.phong.api.TextStyle.setWrappedLore(meta, lore);
            it.setItemMeta(meta);
        }
        return it;
    }
}
