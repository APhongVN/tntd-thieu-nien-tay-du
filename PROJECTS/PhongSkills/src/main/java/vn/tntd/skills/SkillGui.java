package vn.tntd.skills;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import vn.aphongvn.phong.api.MenuService;
import vn.aphongvn.phong.api.ScreenLayout;
import vn.aphongvn.phong.api.TextStyle;
import vn.aphongvn.phong.core.gui.BaseScreen;
import vn.tntd.rpg.HeroCatalog;

import java.util.ArrayList;
import java.util.List;

/**
 * /skills (/kynang) — GUI 54 ô (6×9) ĐẠI TU V2 Gate B/C:
 *  - 4 chiêu (ô 20/22/24/26) hiển thị đầy đủ 3 nhịp combo (P-T-P…), sát thương %, hồi chiêu,
 *    bậc mở khóa, trạng thái sẵn sàng; bấm để thi triển (fallback khi không dùng combo chuột).
 *  - Ô 11: tướng + nội tại; ô 13: Thanh combo 1,5 giây; ô 15: đòn đánh thường/Shift+F;
 *    ô 31: 4 chiêu của cả 10 tướng tham khảo; ô 49: về Đại Sảnh; ô 53: Đóng.
 * Chữ tiếng Việt có dấu chuẩn, không bold/italic.
 */
public final class SkillGui {

    public static final int SIZE = 54;
    public static final int HEADER_SLOT = 4;
    public static final int HERO_SLOT = 11;
    public static final int COMBO_SLOT = 13;
    public static final int WEAPON_SLOT = 15;
    public static final int[] SKILL_SLOTS = {20, 22, 24, 28};
    public static final int REF_SLOT = 31;
    public static final int BACK_SLOT = ScreenLayout.SLOT_PREV;
    public static final int CLOSE_SLOT = ScreenLayout.SLOT_CLOSE;

    private static final String[] COMBO_ICONS = {
            "Phím 1",
            "Phím 2",
            "Phím 3",
            "Phím 4"};

    private static final Material[] SKILL_ICON = {
            Material.IRON_SWORD, Material.BLAZE_POWDER, Material.NETHER_STAR, Material.DRAGON_BREATH
    };

    private final PhongSkillsPlugin plugin;
    private final BaseScreen base;

    public SkillGui(PhongSkillsPlugin plugin) {
        this.plugin = plugin;
        this.base = new BaseScreen(plugin.core().menus());
    }

    public void open(Player p) {
        MenuService.Menu menu = base.create("Kỹ Năng Tướng", SIZE);

        var pr = plugin.rpg().get(p);
        String hero = pr.hero == null ? "" : pr.hero;
        int rank = pr.rank;
        SkillCatalog.Skill[] skills = SkillCatalog.skillsOf(hero);
        List<String> heroLore = new ArrayList<>();
        heroLore.add("§fTướng: §e" + (hero.isEmpty() ? "Chưa chọn — dùng /cuahangtuong" : hero));
        heroLore.add("§fVai trò: §b" + (hero.isEmpty() ? "?" : HeroCatalog.roleOf(hero)));
        heroLore.add("§fCảnh giới: §d" + HeroCatalog.rankName(rank) + " §8(bậc §e" + rank + "/15§8)");
        heroLore.add("§fNội tại: §a" + (hero.isEmpty() ? "—" : passiveDescription(hero)));
        menu.getInventory().setItem(HEADER_SLOT, icon(Material.BLAZE_ROD, "§6Bảng kỹ năng & nội tại", List.of(
                "§fXem tướng: §e/hero §8· §fXem tu vi: §e/stats",
                "§fDùng chiêu: bấm trực tiếp phím §e1 · 2 · 3 · 4")));
        menu.getInventory().setItem(HERO_SLOT, icon(Material.PLAYER_HEAD, "§6" + (hero.isEmpty() ? "Chưa chọn tướng" : hero), heroLore));

        double manaNow = plugin.mana() == null ? 0 : plugin.mana().current(p);
        double manaMax = plugin.mana() == null ? 0 : plugin.mana().maxMana(p);
        menu.getInventory().setItem(COMBO_SLOT, icon(Material.CLOCK, "§6Hệ Thống Phím Kỹ Năng",
                List.of(
                        vn.aphongvn.phong.api.LoreComposer.kv(TextStyle.smallCapsVi("Linh Lực"),
                                String.format(java.util.Locale.ROOT, "%.0f/%.0f", manaNow, manaMax), "§f", "§b"),
                        vn.aphongvn.phong.api.LoreComposer.section("Phím Hiện Tại", "§8", "§e", 34),
                        "  §ePhím " + (vn.tntd.rpg.HeroItems.resolveSkillHotbarSlot(p, 0) + 1) + ": §fChiêu 1",
                        "  §ePhím " + (vn.tntd.rpg.HeroItems.resolveSkillHotbarSlot(p, 1) + 1) + ": §fChiêu 2",
                        "  §ePhím " + (vn.tntd.rpg.HeroItems.resolveSkillHotbarSlot(p, 2) + 1) + ": §fChiêu 3",
                        "  §ePhím " + (vn.tntd.rpg.HeroItems.resolveSkillHotbarSlot(p, 3) + 1) + ": §fTuyệt Kỹ",
                        vn.aphongvn.phong.api.LoreComposer.divider("§8", 34),
                        "  §fĐổi vị trí từng ô phím trong §e/caidat§f.",
                        TextStyle.TNTD_FOOTER)));

        menu.getInventory().setItem(WEAPON_SLOT, icon(Material.GOLDEN_SWORD, "§6Vũ Khí Độc Lập",
                List.of("  §fSau khi bấm phím kỹ năng, tự động quay về ô vũ khí đang cầm trước đó",
                        "  §fVũ khí Thương Thiên Chiến Kỳ độc lập với tướng",
                        "  §fKỹ năng có biểu tượng riêng, không ảnh hưởng đào mỏ")));

        for (int i = 0; i < 4; i++) {
            final int slotOneBased = i + 1;
            boolean unlocked = !hero.isEmpty() && skills != null;
            int needRank = 1;
            String label = skills != null && i < skills.length ? skills[i].label : "Chiêu " + slotOneBased;
            SkillSpecs.Spec spec = SkillSpecs.byHeroSlot(hero, slotOneBased);
            double bonus = SkillMath.totalBonus(SkillMath.rankBonus(rank), plugin.craftBonus(p));
            double pct = (spec != null ? spec.dmgMult : 1.0) * 100.0;
            double dmgExample = spec != null
                    ? SkillMath.rawDamage(slotOneBased, 100.0, bonus) * Math.max(0.1, spec.dmgMult)
                    : SkillMath.rawDamage(slotOneBased, 100.0, bonus);
            long cdSec = spec != null ? spec.cooldownSec : SkillMath.cooldownSeconds(slotOneBased);
            int manaCost = spec != null ? spec.mana : 0;
            long leftMs = plugin.skills().cooldownRemainingMs(p, slotOneBased);
            String dmgLine = (spec != null && spec.dmgMult > 0)
                    ? String.format(java.util.Locale.ROOT, "%.0f%% sát thương", pct)
                        + String.format(java.util.Locale.ROOT, " (≈ %.1f lên mục tiêu 100 máu)", dmgExample)
                        + (spec.dotSeconds > 0
                            ? String.format(java.util.Locale.ROOT, " + %.1f%%/s trong %ds", spec.dotPercentPerSec, spec.dotSeconds) : "")
                    : (spec != null && spec.healPct > 0
                        ? String.format(java.util.Locale.ROOT, "Hồi %.0f%% máu tối đa", spec.healPct * 100)
                        : "Hỗ trợ / Buff");
            List<String> lore = new ArrayList<>();
            int customKey = vn.tntd.rpg.HeroItems.resolveSkillHotbarSlot(p, i) + 1;
            String[] sysHex = {"#F43F5E", "#38BDF8", "#A855F7", "#FACC15"};
            lore.add(vn.aphongvn.phong.api.LoreComposer.ornateSection(label, "§8", sysHex[i], 32));
            lore.add("§8✦ §fTướng §e" + (hero.isEmpty() ? "Chưa chọn" : hero) + " §8· §7Kỹ năng " + slotOneBased);
            if (spec != null && spec.description != null && !spec.description.isBlank()) {
                for (String w : vn.aphongvn.phong.api.LoreComposer.wrapWords("§7" + spec.description, 15, 44)) lore.add(w);
            }
            lore.add("");
            lore.add(vn.aphongvn.phong.api.LoreComposer.section("Chỉ Số", "§8", "§6", 32));
            lore.add("  §c⚔ Sát Thương: §f" + vn.aphongvn.phong.api.LoreComposer.highlightNumbers(dmgLine, "§c"));
            lore.add(TextStyle.hexTag(TextStyle.P49_STAT) + "▸ " + TextStyle.smallCapsVi("Tiêu Hao") + ": " + TextStyle.hexTag(TextStyle.P49_DESC) + manaCost + " ʟɪɴʜ ʟᴜ̛̣ᴄ");
            lore.add("  §e⌛ Hồi Chiêu: §f" + cdSec + " giây");
            String rangeStr = (spec == null || spec.range <= 0 ? "Tự thân" : String.format(java.util.Locale.ROOT, "%.0fm", spec.range))
                    + (spec != null && spec.radius > 0 ? " · nổ " + String.format(java.util.Locale.ROOT, "%.1fm", spec.radius) : "")
                    + (spec != null && spec.maxRadius > 0 ? " (tối đa " + String.format(java.util.Locale.ROOT, "%.0fm", spec.maxRadius) + ")" : "");
            lore.add("  §d✦ Tầm: §f" + rangeStr);
            if (spec != null && spec.hits > 1) lore.add("  §e• Liên kích: §f" + spec.hits + " nhịp × " + spec.maxTargets + " mục tiêu");
            if (spec != null && spec.ccSec > 0) lore.add("  §d• Khống chế: §f" + String.format(java.util.Locale.ROOT, "%.1f giây", spec.ccSec));
            if (spec != null && spec.shieldPct > 0) lore.add("  §b• Khiên: §f" + String.format(java.util.Locale.ROOT, "%.0f%% máu", spec.shieldPct * 100));
            if (spec != null && spec.telegraphTicks > 0) lore.add("  §c• Báo trước nổ: §e" + String.format(java.util.Locale.ROOT, "%.1f giây", spec.telegraphTicks / 20.0));
            if (spec != null && spec.statusText != null && !spec.statusText.isEmpty()) lore.add("  §d• Hiệu ứng: §f" + spec.statusText);
            lore.add("  §a• Thưởng tu vi: §f+" + String.format(java.util.Locale.ROOT, "%.0f%%", bonus * 100.0));
            lore.add("");
            lore.add(vn.aphongvn.phong.api.LoreComposer.section("Thi Triển", "§8", "§a", 32));
            lore.add(TextStyle.hexTag(TextStyle.P49_TITLE) + "▸ " + TextStyle.smallCapsVi("Phím") + ": " + TextStyle.hexTag(TextStyle.P49_DESC) + customKey + " §8(/ᴄᴀɪᴅᴀᴛ)");
            lore.add(TextStyle.TNTD_FOOTER);
            if (leftMs > 0) {
                lore.add("  §c⌛ Đang hồi " + String.format(java.util.Locale.ROOT, "%.1f giây", leftMs / 1000.0));
            } else {
                lore.add(unlocked ? "  §a✔ Sẵn sàng · bấm để thi triển" : "  §cCần kích hoạt Đầu Tướng trước");
            }
            String nameColor = unlocked ? "§6" : "§8";
            ItemStack skillIcon = icon(unlocked ? SKILL_ICON[i] : Material.BARRIER,
                    nameColor + "Phím " + customKey + " · " + label, lore);
            if (unlocked) vn.aphongvn.phong.api.ItemModelUtil.apply(skillIcon, vn.aphongvn.phong.api.ItemModelUtil.linhBaiModel(i));
            base.buttonNoDebounce(menu, SKILL_SLOTS[i], skillIcon, player -> {
                plugin.adapter().playSound(player, "UI_BUTTON_CLICK", 1f, 1f);
                player.closeInventory();
                String msg = plugin.skills().cast(player, slotOneBased);
                if (msg != null && !msg.isEmpty()) plugin.msg(player, msg);
            });
        }

        // P48 (M5-01): chỉ 1 nút "Về Đại Sảnh" duy nhất (BaseScreen SLOT_LOBBY 48); bỏ nút trùng ở ô 45
        base.setCloseAt(menu, CLOSE_SLOT);
        plugin.core().menus().open(p, menu);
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

    public static String passiveDescription(String hero) {
        if (hero == null) return "";
        switch (hero) {
            case "Tôn Ngộ Không": return "Né 10% đòn đánh";
            case "Trư Bát Giới": return "+4 máu tối đa";
            case "Thái Thượng Lão Quân": return "Giảm 10% hồi chiêu";
            case "Dương Ngọc Hoàn": return "Hồi 1 máu cho đồng minh gần mỗi 5 giây";
            case "Phi Thiên": return "Miễn sát thương rơi";
            case "Hàng Ma": return "+10% sát thương lên undead";
            case "Như Lai": return "Giảm 10% sát thương nhận";
            case "Bạch Cốt Phu Nhân": return "Hút máu 5% sát thương gây ra";
            case "Lục Nhĩ Mĩ Hầu": return "+15% tốc độ trong 3 giây sau khi bị đánh";
            case "Đường Tam Tạng": return "+10% XP cho đồng minh gần (không tự thưởng)";
            case "Dao Trì Kim Mẫu": return "Hồi phục sinh mệnh vượt trội, hồi linh lực nhẹ khi đứng yên";
            case "Đấu Chiến Thắng Phật": return "Tuyệt kỹ Vạn Quyền mở rộng tới 20m theo bậc";
            case "Quan Âm Bồ Tát": return "Khiên bảo hộ đồng đội, giảm sát thương nhận 8%";
            case "Na Tra": return "Lướt nhanh, tăng tốc sau mỗi lần thi triển kỹ năng";
            case "Ngưu Ma Vương": return "Thể chất Ma Thân: +6 máu tối đa, giảm 10% sát thương nhận";
            case "Cửu Thiên Thần Nữ": return "Tinh thông trận pháp: giảm 10% hồi chiêu";
            case "Sa Ngộ Tịnh": return "+5 máu tối đa, phòng thủ kiên cố";
            case "Vạn Thánh Long Vương": return "Uy lực thủy hệ: +8% sát thương kỹ năng diện rộng";
            case "Vạn Thánh Công Chúa": return "Điều phối chiến thuật: giảm 8% hồi chiêu cho đồng đội gần";
            case "Dương Tiễn": return "Thiên Nhãn nhìn thấu: +10% sát thương lên mục tiêu bị đánh dấu";
            case "Bạch Long": return "Thần tốc hộ tống: +10% tốc chạy";
            case "Thiết Phiến Công Chúa": return "Hỏa phong: +8% sát thương thiêu đốt";
            case "Hồng Hài Nhi": return "Tam Muội Chân Hỏa: giảm 10% hồi chiêu hỏa hệ";
            case "Trấn Nguyên Đại Tiên": return "Địa tiên trấn núi: +5 máu tối đa";
            case "Thái Bạch Kim Tinh": return "Tiên sứ: +5% tốc chạy";
            case "Ngọc Hoàng Đại Đế": return "Uy quyền Thiên Đình: giảm 10% sát thương nhận";
            case "Thác Tháp Thiên Vương": return "Kim Lung Tháp: +5 máu tối đa, miễn đẩy lùi";
            case "Diêm La Vương": return "U Minh: +10% sát thương mục tiêu dưới 30% HP";
            case "Địa Tạng Bồ Tát": return "Đại nguyện: hồi 1% HP cho đồng minh gần mỗi 5 giây";
            case "Hạo Thiên Khuyển": return "Nanh thần săn mồi: +8% sát thương lên quái yêu";
            default: return "Nội tại chiến đấu của tướng";
        }
    }
}
