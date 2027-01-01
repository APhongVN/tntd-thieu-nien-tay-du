package vn.tntd.boss;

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
import java.util.Map;

/**
 * BossGui (/boss) — P45 làm lại toàn bộ giao diện & item lore sạch đẹp theo chuẩn smallcap + màu tương phản.
 */
public final class BossGui {

    public static final int SIZE = 54;
    public static final int HEADER_SLOT = 4;
    public static final int BACK_SLOT = ScreenLayout.SLOT_LOBBY;
    public static final int CLOSE_SLOT = ScreenLayout.SLOT_CLOSE;
    public static final int[] BOSS_SLOTS = {20, 22, 24, 28, 30};

    private final PhongBossPlugin plugin;
    private final BaseScreen base;

    public BossGui(PhongBossPlugin plugin) {
        this.plugin = plugin;
        this.base = new BaseScreen(plugin.core().menus());
    }

    /** P47: tên riêng chuẩn Việt cho từng boss (không viết tắt). */
    public static String bossDisplayName(String id, BossService.BossDef d) {
        String k = id == null ? "" : id.toLowerCase(Locale.ROOT);
        if (k.contains("honthe")) return "Hỗn Thế Ma Vương";
        if (k.contains("dalong")) return "Đà Long";
        if (k.contains("hacbach")) return "Hắc Bạch Vô Thường";
        if (k.contains("culinh")) return "Cự Linh Thần";
        if (k.contains("daibang")) return "Đại Bằng Kim Sí Điểu";
        return d == null || d.display == null ? id : d.display;
    }

    public static String bossHex(String id) {
        String k = id == null ? "" : id.toLowerCase(Locale.ROOT);
        if (k.contains("honthe")) return "#EF4444";
        if (k.contains("dalong")) return "#38BDF8";
        if (k.contains("hacbach")) return "#A855F7";
        if (k.contains("culinh")) return "#FACC15";
        if (k.contains("daibang")) return "#10B981";
        return "#F97316";
    }

    public static String bossEffectLine(String id) {
        String k = id == null ? "" : id.toLowerCase(Locale.ROOT);
        if (k.contains("honthe")) return "§cLửa ma hồn · sóng dung nham · tiếng gầm";
        if (k.contains("dalong")) return "§bThủy triều cuộn · bong bóng · sét biển";
        if (k.contains("hacbach")) return "§5Khói âm hồn · linh hồn lang thang";
        if (k.contains("culinh")) return "§6Đá vỡ đất · cột kim quang";
        if (k.contains("daibang")) return "§2Gió cuồng · lông vũ vàng · sét trời";
        return "§eHiệu ứng riêng theo boss";
    }

    private static String dayVn(String code) {
        if (code == null) return "?";
        switch (code.toUpperCase(Locale.ROOT)) {
            case "MON": return "Thứ 2";
            case "TUE": return "Thứ 3";
            case "WED": return "Thứ 4";
            case "THU": return "Thứ 5";
            case "FRI": return "Thứ 6";
            case "SAT": return "Thứ 7";
            default: return "Chủ Nhật";
        }
    }

    private static String formatCoordsVn(String raw) {
        if (raw == null || raw.isBlank()) return "ᴄʜᴜ̛ᴀ ʀᴏ̃";
        String[] parts = raw.split(",");
        if (parts.length < 4) return raw;
        String w = switch (parts[0].trim().toLowerCase(Locale.ROOT)) {
            case "world_tay_thien" -> "ᴛᴀ̂ʏ ᴛʜɪᴇ̂ɴ";
            case "world_hoa_qua_son" -> "ʜᴏᴀ ǫᴜᴀ̉ ꜱᴏ̛ɴ";
            case "world_long_cung" -> "ʟᴏɴɢ ᴄᴜɴɢ";
            case "world_dia_phu" -> "đɪ̣ᴀ ᴘʜᴜ̉";
            case "world_thien_dinh" -> "ᴛʜɪᴇ̂ɴ đɪ̀ɴʜ";
            default -> parts[0].trim();
        };
        return w + " (x: " + parts[1].trim() + " | ʏ: " + parts[2].trim() + " | ᴢ: " + parts[3].trim() + ")";
    }

    private static Material bossIcon(String id) {
        if (id == null) return Material.MAGMA_CREAM;
        String k = id.toLowerCase(Locale.ROOT);
        if (k.contains("hau") || k.contains("honthe")) return Material.GOLDEN_SWORD;
        if (k.contains("long")) return Material.HEART_OF_THE_SEA;
        if (k.contains("vothuong") || k.contains("diaphu")) return Material.SOUL_LANTERN;
        if (k.contains("culinh")) return Material.GOLDEN_AXE;
        if (k.contains("daibang")) return Material.DRAGON_HEAD;
        return Material.MAGMA_CREAM;
    }

    public void open(Player p) {
        MenuService.Menu menu = base.create("Boss Thế Giới · Tây Du", SIZE);
        String time = String.format("%02d:%02d", plugin.getConfig().getInt("schedule.hour", 20),
                plugin.getConfig().getInt("schedule.minute", 0));
        menu.getInventory().setItem(HEADER_SLOT, icon(Material.DRAGON_EGG,
                "§6✦ §f" + TextStyle.smallCapsVi("Boss Thế Giới Ngũ Cõi"),
                List.of("  §f" + TextStyle.smallCapsVi("Lịch tuần") + ": §e" + time + " §f(giờ VN)",
                        "  §f" + TextStyle.smallCapsVi("Đang sống") + ": §c" + plugin.boss().activeList().size()
                                + "§f/§e" + plugin.boss().defs().size(),
                        "  §fĐấu trường: §b/warp dungeon §7(tới boss đang sống gần nhất)",
                        LoreComposer.divider("§8", 34),
                        "  §fHạ Boss nhận §e2.000–5.000 Linh Thạch§f, XP & Yêu Đan.",
                        "  §7Mỗi phút có thông báo nhắc giờ xuất hiện của boss.")));

        // P47 (M7-11): xếp gọn 5 boss theo lưới 3+2, chừa hẳn 2 hàng dưới cho boss sự kiện tương lai
        int idx = 0;
        for (Map.Entry<String, BossService.BossDef> en : plugin.boss().defs().entrySet()) {
            if (idx >= BOSS_SLOTS.length) break;
            final String id = en.getKey();
            BossService.BossDef d = en.getValue();
            BossService.ActiveBoss ab = plugin.boss().activeOf(id);
            String[] fk = plugin.boss().firstKills().get(id);
            List<String[]> top = plugin.boss().topDpsHistory().get(id);

            String displayName = bossDisplayName(id, d);
            String bossHex = bossHex(id);
            List<String> lore = new ArrayList<>();
            lore.add(LoreComposer.typeTag("BOSS THẾ GIỚI", "#EF4444") + " §8· "
                    + (ab != null && !ab.dead ? "§a● Đang sống" : "§8○ Chờ xuất hiện"));
            lore.add(LoreComposer.section("Thông Tin", "§8", "§6", 28));
            lore.add("§8 · §f" + TextStyle.smallCapsVi("Khu vực") + ": §b" + d.realm);
            lore.add("§8 · §f" + TextStyle.smallCapsVi("Thời gian") + ": §e" + dayVn(d.day) + " " + time);
            lore.add(TextStyle.hexTag(TextStyle.P49_STAT) + "▸ " + TextStyle.smallCapsVi("Tọa Độ") + ": " + TextStyle.hexTag(TextStyle.P49_DESC) + formatCoordsVn(d.arena));
            lore.add("§8 · §f" + TextStyle.smallCapsVi("Sinh lực") + ": §c" + String.format(Locale.ROOT, "%,.0f HP", d.baseHp));
            lore.add("§8 · §f" + TextStyle.smallCapsVi("Giai đoạn") + ": §e70% §8· §c35% §f(cuồng nộ)");
            lore.add("§8 · §f" + TextStyle.smallCapsVi("Hiệu ứng") + ": " + bossEffectLine(id));
            if (fk != null && fk.length >= 3) {
                lore.add("§8 · §f" + TextStyle.smallCapsVi("Hạ đầu") + ": §6" + fk[2]);
            }
            if (top != null && !top.isEmpty()) {
                lore.add(LoreComposer.section("Top Sát Thương", "§8", "§e", 28));
                int n = 0;
                for (String[] r : top) {
                    if (n >= 3) break;
                    lore.add("§8  #" + (n + 1) + " §f" + r[1] + " §8· §c" + String.format(Locale.ROOT, "%.0f", parse(r[2])));
                    n++;
                }
            }
            lore.add(LoreComposer.divider("§8", 28));
            lore.add(ab != null && !ab.dead
                    ? TextStyle.hexTag(TextStyle.P49_SECTION) + "▸ " + TextStyle.smallCapsVi("Bấm để dịch chuyển ngay")
                    : TextStyle.hexTag(TextStyle.P49_TITLE) + "▸ " + TextStyle.smallCapsVi("Bấm để bật nhắc nhở"));
            lore.add(TextStyle.TNTD_FOOTER);

            ItemStack card = iconBold(bossIcon(id), TextStyle.blinkGradient(displayName, bossHex, "#FFFFFF"), lore);
            String shortName = d.modelId == null ? "" : d.modelId.replace("tntd_boss_", "");
            if (!shortName.isEmpty()) ItemModelUtil.apply(card, "boss_" + shortName);
            base.buttonNoDebounce(menu, BOSS_SLOTS[idx++], card, player -> {
                if (ab != null && !ab.dead && ab.spawnLoc != null && ab.spawnLoc.getWorld() != null) {
                    player.closeInventory();
                    try { player.teleport(ab.spawnLoc.clone().add(0, 0, 8)); } catch (Throwable ignored) { }
                    plugin.msg(player, "§aĐã dịch chuyển tới đấu trường §e" + displayName + "§a!");
                } else {
                    plugin.msg(player, "§e" + displayName + " §fchưa xuất hiện (lịch: " + dayVn(d.day) + " " + time + ").");
                }
            });
        }
        // Chỗ trống dưới cho boss sự kiện tương lai + nút /warp dungeon
        base.buttonNoDebounce(menu, 37, icon(Material.GOLDEN_SWORD, "§6Khu Sự Kiện Tương Lai",
                List.of("§7Khu vực dành sẵn cho §eBoss Sự Kiện §7sắp mở.",
                        "§7Hãy quay lại sau trong các bản cập nhật!")), pl -> { });
        base.buttonNoDebounce(menu, 38, icon(Material.NETHERITE_SWORD, "§4Boss Sự Kiện (Sắp Mở)",
                List.of("§7Ô giữ chỗ — update boss đặc biệt theo mùa.")), pl -> { });
        base.buttonNoDebounce(menu, 42, icon(Material.COMPASS, "§bGiờ Có Thể Tới /warp dungeon",
                List.of("§fDịch chuyển tới đấu trường boss đang sống gần nhất.")), pl -> {
            pl.closeInventory();
            pl.performCommand("warp dungeon");
        });
        base.buttonNoDebounce(menu, BACK_SLOT, icon(Material.COMPASS, "§6Về Đại Sảnh",
                List.of("§fMở /tntd")), player -> {
            player.closeInventory();
            player.performCommand("tntd");
        });
        base.setCloseAt(menu, CLOSE_SLOT);
        plugin.core().menus().open(p, menu);
    }

    private static double parse(String s) {
        try { return Double.parseDouble(s); } catch (Throwable t) { return 0; }
    }

    private static ItemStack iconBold(Material mat, String name, List<String> loreLines) {
        ItemStack it = new ItemStack(mat);
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            meta.displayName(TextStyle.legacyAllowBold(name));
            LoreComposer.apply(meta, loreLines, true);
            it.setItemMeta(meta);
        }
        return it;
    }

    private static ItemStack icon(Material mat, String name, List<String> loreLines) {
        ItemStack it = new ItemStack(mat);
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            meta.displayName(TextStyle.legacy(name));
            LoreComposer.apply(meta, loreLines);
            it.setItemMeta(meta);
        }
        return it;
    }
}
