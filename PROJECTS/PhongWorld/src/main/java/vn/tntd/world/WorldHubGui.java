package vn.tntd.world;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import vn.aphongvn.phong.api.ItemModelUtil;
import vn.aphongvn.phong.api.LoreComposer;
import vn.aphongvn.phong.api.MenuService;
import vn.aphongvn.phong.api.ScreenLayout;
import vn.aphongvn.phong.api.TextStyle;
import vn.aphongvn.phong.core.gui.BaseScreen;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * WorldHubGui — P45:
 *  - /events: lịch sự kiện tuần + thông báo tellraw trước 10p & 3p.
 *  - /quests: mở rộng 15 chặng hành trình Tây Du (Bạch Cốt Động, Hỏa Diệm Sơn, Bàn Tơ Động,
 *    Nữ Nhi Quốc, Lôi Âm Tự...) + 3 nhiệm vụ ngày, MỖI NHIỆM VỤ MỘT ICON KHÁC NHAU,
 *    lore chuẩn maulorequest.jpg (NHIỆM VỤ / PHẦN THƯỞNG / Chuột-trái để bắt đầu).
 *  - /warps: sửa trùng nút "Về Đại Sảnh", rút gọn lore chỉ còn Điểm đến + Cấp yêu cầu.
 */
public final class WorldHubGui {

    public static final int SIZE = 54;
    public static final int HEADER_SLOT = 4;
    public static final int BACK_SLOT = ScreenLayout.SLOT_LOBBY;
    public static final int CLOSE_SLOT = ScreenLayout.SLOT_CLOSE;

    /** 15 chặng cốt truyện Tây Du — {id, realmId, tên hiển thị, mục tiêu, thưởng điểm/LT/XP, icon} */
    private static final Object[][] STORY_QUESTS = {
            {1, "hoaquason", "Nhiệm vụ - 1 · Hoa Quả Sơn", "hạ 20 Yêu Hầu [Cấp 1] ở Hoa Quả Sơn.", "100 Linh Thạch · 150 XP · 1 Đào Tiên", Material.GOLDEN_APPLE},
            {2, "hoaquason", "Nhiệm vụ - 2 · Thủy Liêm Động", "thu thập 10 Linh Mộc ở Thủy Liêm Động.", "120 Linh Thạch · 180 XP · 1 Hầu Mao", Material.OAK_SAPLING},
            {3, "hoaquason", "Nhiệm vụ - 3 · Hỗn Thế Ma Vương", "khiêu chiến Boss Hỗn Thế Ma Vương.", "250 Linh Thạch · 300 XP · 1 Yêu Đan", Material.IRON_SWORD},
            {4, "longcung", "Nhiệm vụ - 4 · Bạch Cốt Động", "tiêu diệt 25 Bạch Cốt Tinh [Cấp 2].", "200 Linh Thạch · 250 XP · 2 Long Lân", Material.BONE},
            {5, "longcung", "Nhiệm vụ - 5 · Đông Hải Long Cung", "hạ 15 Thủy Tộc [Cấp 3] ở Long Cung.", "240 Linh Thạch · 320 XP · 2 Trân Châu", Material.TRIDENT},
            {6, "longcung", "Nhiệm vụ - 6 · Đà Long Đoạt Bảo", "đánh bại Boss Đà Long ở biển sâu.", "400 Linh Thạch · 500 XP · 1 Hải Tâm Thiết", Material.HEART_OF_THE_SEA},
            {7, "diaphu", "Nhiệm vụ - 7 · Bàn Tơ Động", "dọn sạch 30 Yêu Nhện [Cấp 4] Bàn Tơ.", "320 Linh Thạch · 400 XP · 2 Minh Thiết", Material.SPIDER_EYE},
            {8, "diaphu", "Nhiệm vụ - 8 · Nữ Nhi Quốc", "hộ vệ thương đoàn vượt ải Nữ Nhi Quốc.", "350 Linh Thạch · 420 XP · 2 Bỉ Ngạn Hoa", Material.POPPY},
            {9, "diaphu", "Nhiệm vụ - 9 · Hỏa Diệm Sơn", "đập tan 20 Hỏa Yêu [Cấp 5] Hỏa Diệm.", "380 Linh Thạch · 480 XP · 2 Hồn Hỏa", Material.BLAZE_POWDER},
            {10, "diaphu", "Nhiệm vụ - 10 · Vong Xuyên Cầu", "hạ Boss Hắc Bạch Vô Thường.", "550 Linh Thạch · 700 XP · 1 U Minh Thạch", Material.SOUL_LANTERN},
            {11, "thiendinh", "Nhiệm vụ - 11 · Nam Thiên Môn", "vượt ải 25 Thiên Binh [Cấp 7].", "500 Linh Thạch · 650 XP · 2 Tinh Thần Sa", Material.FEATHER},
            {12, "thiendinh", "Nhiệm vụ - 12 · Lò Bát Quái", "thu thập 10 Lôi Tinh tại Thiên Đình.", "600 Linh Thạch · 750 XP · 2 Tiên Ngọc", Material.FIRE_CHARGE},
            {13, "thiendinh", "Nhiệm vụ - 13 · Cự Linh Thần", "hạ gục Boss Cự Linh Thần.", "750 Linh Thạch · 900 XP · 1 Cửu Thiên Thiết", Material.GOLDEN_AXE},
            {14, "taythien", "Nhiệm vụ - 14 · Lôi Âm Tự", "thu thập 8 Xá Lợi dưới chân Linh Sơn.", "900 Linh Thạch · 1100 XP · 2 Bồ Đề Tử", Material.GLOWSTONE_DUST},
            {15, "taythien", "Nhiệm vụ - 15 · Đại Bằng Kim Sí", "chinh phục Boss cuối Tây Thiên.", "1500 Linh Thạch · 2000 XP · 1 Chân Kinh", Material.NETHER_STAR}
    };

    private static final int[] QUEST_SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28
    };

    private WorldHubGui() {}

    // ===================== EVENTS GUI =====================

    public static void openEvents(PhongWorldPlugin plugin, Player p) {
        BaseScreen base = new BaseScreen(plugin.core().menus());
        MenuService.Menu menu = base.create("Lịch Sự Kiện · Tây Du", SIZE);
        menu.getInventory().setItem(HEADER_SLOT, icon(Material.NETHER_STAR,
                "§6✦ " + TextStyle.smallCapsVi("Sự Kiện Theo Giờ VN"),
                List.of("§8 · §f" + TextStyle.smallCapsVi("Hôm nay") + ": §e" + plugin.calendar().todayEvents().size() + " sự kiện",
                        "§8 · §fTự động thông báo tellraw trước §c10p §fvà §c3p§f.")));
        int[] slots = {19, 20, 21, 22, 23, 24};
        int idx = 0;
        var today = plugin.calendar().todayEvents();
        for (EventCalendar.EventDef d : plugin.calendar().all()) {
            if (idx >= slots.length) break;
            boolean isToday = today.stream().anyMatch(t -> t.id.equals(d.id));
            String dayVi = dayVi(d.day);
            List<String> lore = List.of(
                    "§e" + TextStyle.smallCapsVi("Thời gian") + ": §f" + dayVi + " §e" + String.format("%02d:%02d", d.hour, d.minute),
                    "§a" + TextStyle.smallCapsVi("Phần thưởng") + ": §f" + d.reward,
                    isToday ? "§a● Diễn ra hôm nay — chuẩn bị trước §e3 phút§a!" : "§b○ Chưa tới ngày",
                    "§7Tự động thông báo tellraw trước 10 phút và 3 phút."
            );
            menu.getInventory().setItem(slots[idx++], icon(isToday ? Material.BEACON : Material.CLOCK,
                    (isToday ? "§a✦ " : "§6✦ ") + d.label, lore));
        }
        base.buttonNoDebounce(menu, BACK_SLOT, icon(Material.COMPASS, "§6Về Đại Sảnh",
                List.of("§fMở /tntd")), player -> {
            player.closeInventory();
            player.performCommand("tntd");
        });
        base.setCloseAt(menu, CLOSE_SLOT);
        plugin.core().menus().open(p, menu);
    }

    private static String dayVi(java.time.DayOfWeek d) {
        switch (d) {
            case MONDAY: return "Thứ Hai";
            case TUESDAY: return "Thứ Ba";
            case WEDNESDAY: return "Thứ Tư";
            case THURSDAY: return "Thứ Năm";
            case FRIDAY: return "Thứ Sáu";
            case SATURDAY: return "Thứ Bảy";
            default: return "Chủ Nhật";
        }
    }

    // ===================== JOURNAL / QUESTS GUI (chuẩn maulorequest.jpg) =====================

    public static void openJournal(PhongWorldPlugin plugin, Player p) {
        BaseScreen base = new BaseScreen(plugin.core().menus());
        MenuService.Menu menu = base.create("Sổ Nhiệm Vụ Tây Du", SIZE);
        QuestService.QuestState st = plugin.quests().stateOf(p.getUniqueId());
        int max = plugin.getConfig().getInt("quests.chain-per-realm", 5);
        menu.getInventory().setItem(HEADER_SLOT, icon(Material.WRITTEN_BOOK,
                "§6✦ " + TextStyle.smallCapsVi("Hành Trình Thỉnh Kinh"),
                List.of("§8 · §f" + TextStyle.smallCapsVi("15 chặng cốt truyện") + " §8· §e3 nhiệm vụ ngày",
                        "§8 · §fHành động hôm nay: §a" + st.dailyActionCount)));

        // 15 chặng nhiệm vụ cốt truyện — mỗi mục 1 icon riêng, lore chuẩn maulorequest.jpg
        for (int i = 0; i < STORY_QUESTS.length && i < QUEST_SLOTS.length; i++) {
            Object[] q = STORY_QUESTS[i];
            int qNum = (int) q[0];
            String realmId = (String) q[1];
            String title = (String) q[2];
            String goal = (String) q[3];
            String rewardStr = (String) q[4];
            Material mat = (Material) q[5];
            int cur = plugin.quests().chainOf(st, realmId);
            boolean done = cur >= max;
            String[] rewParts = rewardStr.split(" · ");
            List<String> lore = new ArrayList<>();
            lore.add("§7✦ " + TextStyle.smallCapsVi("NHIỆM VỤ") + "§7");
            lore.add("§8 • §7Để hoàn thành nhiệm vụ này, bạn phải");
            lore.add("§7   " + goal);
            lore.add("");
            lore.add("§f✦ " + TextStyle.smallCapsVi("PHẦN THƯỞNG") + "§f");
            for (String rp : rewParts) lore.add("§7 • §f" + LoreComposer.highlightNumbers(rp, "§a"));
            lore.add("");
            lore.add(done ? "§a✔ Đã hoàn thành chặng cõi này." : "§e▸ Chuột-trái §fđể bắt đầu nhiệm vụ này.");
            base.buttonNoDebounce(menu, QUEST_SLOTS[i], icon(mat, "§6✉ §8| §e" + title, lore), player -> {
                player.closeInventory();
                RealmService.Realm target = plugin.realms().realms().get(realmId);
                if (target != null) {
                    plugin.msg(player, "§aĐã nhận nhiệm vụ #" + qNum + " — đang dẫn tới " + target.display + "!");
                    plugin.realms().beginTravel(player, target);
                }
            });
        }

        // 3 Nhiệm vụ ngày ở hàng 5 (30, 31, 32)
        int daily = plugin.getConfig().getInt("quests.daily-rotating", 3);
        int reward = plugin.getConfig().getInt("quests.daily-reward", 100);
        int[] dailySlots = {30, 31, 32};
        Material[] dailyMats = {Material.SUNFLOWER, Material.EMERALD, Material.EXPERIENCE_BOTTLE};
        String[] dailyGoals = {
                "hạ gục quái hoặc hái nguyên liệu tại cõi bất kỳ.",
                "giao dịch hoặc chế tạo 1 vật phẩm tại /chetao.",
                "khám phá 1 trong 5 thế giới Tây Du."
        };
        for (int i = 0; i < daily && i < dailySlots.length; i++) {
            final int idx = i;
            boolean claimed = (st.dailyClaimedMask & (1 << i)) != 0;
            boolean canClaimNow = QuestClaimLogic.canClaimDaily(i, true,
                    st.hoaquason_chain + st.longcung_chain + st.diaphu_chain + st.thiendinh_chain + st.taythien_chain,
                    st.dailyActionCount >= QuestClaimLogic.DAILY_ACTION_TARGET, st.dailyClaimedMask);
            List<String> lore = List.of(
                    "§6" + TextStyle.smallCapsVi("NHIỆM VỤ"),
                    "§8 » §fĐể hoàn thành, bạn cần " + dailyGoals[i],
                    "",
                    "§6" + TextStyle.smallCapsVi("PHẦN THƯỞNG"),
                    "§8 » §fLinh Thạch: §e" + reward + " Linh Thạch",
                    "§8 » §fKinh Nghiệm: §a100 XP",
                    "",
                    claimed ? "§a✔ Đã nhận hôm nay." : (canClaimNow ? "§eChuột-trái §fđể nhận thưởng ngay." : "§fChưa đủ điều kiện hôm nay.")
            );
            base.buttonNoDebounce(menu, dailySlots[i], icon(claimed ? Material.LIME_DYE : dailyMats[i],
                    "§e✉ §8| §fNhiệm vụ ngày #" + (i + 1), lore), player -> {
                if (claimed) plugin.msg(player, "§eNhiệm vụ ngày #" + (idx + 1) + " đã nhận rồi.");
                else plugin.quests().claimDaily(player, idx);
                openJournal(plugin, player);
            });
        }

        // Hồi 1 BetonQuest
        boolean hoi1Started = QuestService.hasBqTag(p, "hoi1_started");
        base.buttonNoDebounce(menu, 39, icon(hoi1Started ? Material.BOOK : Material.WRITABLE_BOOK,
                hoi1Started ? "§6Sổ Tay Hồi 1" : "§eBắt Đầu Hồi 1",
                List.of("§f10 nhiệm vụ chính + 10 nhiệm vụ ngày (BetonQuest)",
                        hoi1Started ? "§aĐang diễn ra" : "§eChuột-trái §fđể nhận ngay")), player -> {
            if (!hoi1Started) {
                boolean ok = QuestService.runBqAction(player, "hoi1_start");
                plugin.msg(player, ok ? "§aĐã bắt đầu Hồi 1!" : "§cBetonQuest chưa sẵn sàng.");
            } else {
                plugin.msg(player, "§fDùng §e/journal §fđể xem sổ tay BetonQuest.");
            }
            openJournal(plugin, player);
        });
        base.buttonNoDebounce(menu, 41, icon(Material.CLOCK, "§dLàm Mới Nhiệm Vụ Ngày",
                List.of("§fĐặt lại bộ nhiệm vụ ngày khi sang ngày mới.")), player -> {
            plugin.quests().resetBqDaily(player);
            plugin.msg(player, "§aĐã làm mới nhiệm vụ ngày!");
            openJournal(plugin, player);
        });
        base.buttonNoDebounce(menu, BACK_SLOT, icon(Material.COMPASS, "§6Về Đại Sảnh",
                List.of("§fMở /tntd")), player -> {
            player.closeInventory();
            player.performCommand("tntd");
        });
        base.setCloseAt(menu, CLOSE_SLOT);
        plugin.core().menus().open(p, menu);
    }

    // ===================== TRAVEL / WARPS GUI (gọn, không trùng nút Đại Sảnh) =====================

    public static void openTravel(PhongWorldPlugin plugin, Player p) {
        BaseScreen base = new BaseScreen(plugin.core().menus());
        MenuService.Menu menu = base.create("Bản Đồ 5 Thế Giới", SIZE);
        int rank = plugin.rpg().get(p).rank;
        menu.getInventory().setItem(HEADER_SLOT, icon(Material.COMPASS,
                "§6✦ " + TextStyle.smallCapsVi("Dịch Chuyển 5 Cõi"),
                List.of("§8 · §f" + TextStyle.smallCapsVi("Cảnh giới hiện tại") + ": §e"
                        + vn.tntd.rpg.HeroCatalog.rankName(rank) + " (" + rank + "/15)",
                        "§8 · §fĐứng yên §e3 giây §fđể dịch chuyển.")));
        int[] slots = {11, 13, 15, 29, 31, 33};
        int idx = 0;
        for (RealmService.Realm r : plugin.realms().realms().values()) {
            // Fix P45: bỏ qua "hub" trùng với nút BACK_SLOT "Về Đại Sảnh"
            if ("hub".equalsIgnoreCase(r.id)) continue;
            if (idx >= slots.length) break;
            boolean open = WorldMath.canEnter(r.minRank, rank);
            Material mat = open ? Material.NETHER_STAR : Material.GRAY_DYE;
            final RealmService.Realm target = r;
            String lvRange = levelRangeOf(r.id, r.minRank);
            List<String> lore = List.of(
                    "§8 · §f" + TextStyle.smallCapsVi("Điểm đến") + ": §b" + r.display,
                    "§8 · §f" + TextStyle.smallCapsVi("Cảnh giới") + ": " + (open ? "§a" : "§c") + lvRange,
                    "§e▸ Chuột trái dịch chuyển"
            );
            ItemStack rItem = icon(mat, (open ? "§6" : "§8") + r.display, lore);
            ItemModelUtil.apply(rItem, "realm_" + r.id.toLowerCase(Locale.ROOT));
            base.buttonNoDebounce(menu, slots[idx++], rItem, player -> {
                player.closeInventory();
                plugin.realms().beginTravel(player, target);
            });
        }
        // Thêm nút Khu Sinh Tồn / RTP + Về Đại Sảnh (đã gộp thành 1 nút duy nhất ở BACK_SLOT)
        if (idx < slots.length) {
            base.buttonNoDebounce(menu, slots[idx], icon(Material.GRASS_BLOCK, "§aKhu Sinh Tồn (/rtp)",
                    List.of("§8 · §f" + TextStyle.smallCapsVi("Điểm đến") + ": §aThế giới sinh tồn",
                            "§8 · §f" + TextStyle.smallCapsVi("Cảnh giới") + ": §aBậc 1 – 15",
                            "§e▸ Chuột trái để bay lên và dịch chuyển ngẫu nhiên")), player -> {
                player.closeInventory();
                player.performCommand("rtp");
            });
        }
        // Nút thật sự đưa người chơi về Đại Sảnh (world_hub) — không chỉ mở menu /tntd
        base.buttonNoDebounce(menu, BACK_SLOT, icon(Material.COMPASS, "§6Về Đại Sảnh (Dịch Chuyển)",
                List.of("§fĐiểm đến: §bĐại Sảnh Tây Du §8(world_hub)",
                        "§e▸ Chuột trái để dịch chuyển về sảnh chính")), player -> {
            player.closeInventory();
            var hub = plugin.realms().realms().get("hub");
            if (hub != null) plugin.realms().beginTravel(player, hub);
            else {
                org.bukkit.World hw = org.bukkit.Bukkit.getWorld("world_hub");
                if (hw != null) player.teleport(hw.getSpawnLocation());
            }
        });
        base.setCloseAt(menu, CLOSE_SLOT);
        plugin.core().menus().open(p, menu);
    }

    private static String levelRangeOf(String id, int minRank) {
        switch (id == null ? "" : id) {
            case "hoaquason": return "Bậc 1+ (mở từ Phàm Nhân)";
            case "longcung": return "Bậc 6+ (Thần Du)";
            case "diaphu": return "Bậc 11+ (Đạo Nguyên)";
            case "thiendinh": return "Bậc 13+ (Khai Thiên)";
            case "taythien": return "Bậc 15 (Sáng Thế)";
            default: return "Bậc " + minRank + "+";
        }
    }

    public static void open(PhongWorldPlugin plugin, Player p, String screen) {
        if ("events".equals(screen)) openEvents(plugin, p);
        else if ("journal".equals(screen)) openJournal(plugin, p);
        else openTravel(plugin, p);
    }

    private static ItemStack icon(Material mat, String name, List<String> lines) {
        ItemStack it = new ItemStack(mat);
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            meta.displayName(TextStyle.legacy(name));
            LoreComposer.apply(meta, lines);
            it.setItemMeta(meta);
        }
        return it;
    }
}
