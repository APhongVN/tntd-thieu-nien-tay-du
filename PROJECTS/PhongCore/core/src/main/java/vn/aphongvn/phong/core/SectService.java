package vn.aphongvn.phong.core;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import net.kyori.adventure.text.Component;
import vn.aphongvn.phong.api.LoreComposer;
import vn.aphongvn.phong.api.MenuService;
import vn.aphongvn.phong.api.TextStyle;
import vn.aphongvn.phong.core.gui.BaseScreen;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * SectService (P48) — Hệ thống Tông Môn & Linh Mạch:
 *  - Điểm Linh Lực Tông Môn lưu trong PhongCore config "sects.<name>.lingli", mốc buff 5k/25k/100k.
 *  - Cống nạp vật phẩm hoạt động (Đan dược, Yêu Đan, Khoáng, Tín Vật Chiến Công) → điểm; giới hạn 2.000 điểm/người/ngày.
 *  - Hào mòn mỗi giờ: 5% tổng (+3% nếu >50.000) — chạy mỗi 3600s.
 *  - Chức vụ: Tông Chủ (người tạo) / Trưởng Lão / Đệ Tử Nội Môn / Ngoại Môn.
 *  - Buff mốc áp dụng trong vinh hoa: +10% EXP & hồi máu (5k), +15% sát thương boss & giảm 10% phí (25k), +20% rơi đồ hiếm & +10% PvP (100k).
 *  - Chốt Top Chủ Nhật 21:00 giờ Việt Nam; thông báo toàn server.
 */
public final class SectService {

    private static final ZoneId VN = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final long PATRONAGE_DAILY_CAP = 2000L;

    private final PhongCore plugin;

    public SectService(PhongCore plugin) {
        this.plugin = plugin;
    }

    public void start() {
        // Mỗi 3600 giây (1 giờ) chạy hao mòn; kiểm tra chốt Top Chủ Nhật 21:00
        Bukkit.getScheduler().runTaskTimer(plugin, this::hourlyTick, 600L, 20L * 3600L);
    }

    // ===================== DATA HELPERS (config: sects.<key>.xxx) =====================
    private String key(String name) {
        return name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
    }

    public long lingLi(String sectName) {
        if (sectName == null || sectName.isBlank()) return 0L;
        return plugin.getConfig().getLong("sects." + key(sectName) + ".lingli", 0L);
    }

    public void setLingLi(String sectName, long value) {
        if (sectName == null || sectName.isBlank()) return;
        plugin.getConfig().set("sects." + key(sectName) + ".lingli", Math.max(0L, value));
    }

    public String ownerOf(String sectName) {
        return plugin.getConfig().getString("sects." + key(sectName) + ".owner", "");
    }

    public String roleOf(String sectName, UUID member) {
        if (sectName == null || sectName.isBlank() || member == null) return "";
        return plugin.getConfig().getString("sects." + key(sectName) + ".roles." + member, "");
    }

    public void setRole(String sectName, UUID member, String role) {
        plugin.getConfig().set("sects." + key(sectName) + ".roles." + member, role);
    }

    public void setOwner(String sectName, UUID member) {
        plugin.getConfig().set("sects." + key(sectName) + ".owner", member == null ? "" : member.toString());
    }

    public String sectOf(Player p) {
        if (p == null) return "";
        return plugin.getConfig().getString("clans.members." + p.getUniqueId(), "");
    }

    public List<String> allSects() {
        List<String> out = new ArrayList<>();
        var sec = plugin.getConfig().getConfigurationSection("clans.list");
        if (sec != null) for (String k : sec.getKeys(false)) out.add(sec.getString(k, k));
        return out;
    }

    public List<String> membersOf(String sectName) {
        List<String> out = new ArrayList<>();
        var sec = plugin.getConfig().getConfigurationSection("clans.members");
        if (sec == null) return out;
        for (String uid : sec.getKeys(false)) {
            String s = sec.getString(uid, "");
            if (s != null && s.equalsIgnoreCase(sectName)) out.add(uid);
        }
        return out;
    }

    // ===================== BUFF TIER =====================
    /** Mốc buff theo điểm Linh Lực: 0 = chưa có, 1 = Ấm Áp (5k), 2 = Rực Cháy (25k), 3 = Thiên Hỏa (100k). */
    public static int tierOf(long lingli) {
        if (lingli >= 100_000L) return 3;
        if (lingli >= 25_000L) return 2;
        if (lingli >= 5_000L) return 1;
        return 0;
    }

    public static String tierName(int tier) {
        switch (tier) {
            case 3: return "Thiên Hỏa";
            case 2: return "Rực Cháy";
            case 1: return "Ấm Áp";
            default: return "Chưa Kích Hoạt";
        }
    }

    public int tierOf(Player p) {
        String s = sectOf(p);
        if (s.isBlank()) return 0;
        return tierOf(lingLi(s));
    }

    /** Hệ số EXP tu luyện từ buff tông môn (1.0 nếu không có). */
    public double xpMultiplier(Player p) {
        double base = tierOf(p) >= 1 ? 1.10 : 1.0;
        String sect = sectOf(p);
        if (!sect.isBlank() && hasIsland(sect)) {
            int lv = islandLevel(sect);
            base *= 1.0 + 0.02 * Math.max(0, lv - 1); // đảo cấp 2..5: +2%..+8% EXP
        }
        return base;
    }

    /** P48: điểm luyện đan của tông môn (cộng mỗi khi thành viên luyện đan thành công). */
    public long alchemyPoints(String sectName) {
        if (sectName == null || sectName.isBlank()) return 0L;
        return plugin.getConfig().getLong("sects." + key(sectName) + ".alchemy", 0L);
    }

    public void addAlchemyPoint(Player p, long amount) {
        String sect = sectOf(p);
        if (sect.isBlank() || amount <= 0) return;
        setLingLi(sect, lingLi(sect) + amount);
        plugin.getConfig().set("sects." + key(sect) + ".alchemy", alchemyPoints(sect) + amount);
    }

    /** P48: kiểm tra quyền xây dựng/trộm rương trên đảo theo chức vụ (Chủ/Trưởng Lão/Nội Môn được sửa, Ngoại Môn chỉ xem). */
    public boolean canBuildIsland(Player p) {
        String sect = sectOf(p);
        if (sect.isBlank() || !hasIsland(sect)) return true;
        if (isOwner(p, sect)) return true;
        String role = roleOf(sect, p.getUniqueId());
        if (role == null) role = "";
        return !role.equalsIgnoreCase("NGOAI_MON") && !role.equalsIgnoreCase("Ngoại Môn");
    }

    /** P48: thiết lập chức vụ thành viên (Tông Chủ dùng). */
    public boolean assignRole(Player actor, String targetName, String role) {
        String sect = sectOf(actor);
        if (sect.isBlank() || !isOwner(actor, sect)) return false;
        var off = Bukkit.getOfflinePlayer(targetName);
        if (off == null || off.getUniqueId() == null) return false;
        setRole(sect, off.getUniqueId(), role);
        plugin.saveConfig();
        return true;
    }

    /** Hệ số sát thương lên Boss/quái (mốc 2+). */
    public double bossDamageMultiplier(Player p) {
        return tierOf(p) >= 2 ? 1.15 : 1.0;
    }

    /** Giảm phí dịch chuyển/cường hóa (mốc 2+). */
    public double feeDiscount(Player p) {
        return tierOf(p) >= 2 ? 0.90 : 1.0;
    }

    /** Tăng tỉ lệ rơi đồ hiếm (mốc 3). */
    public double rareDropMultiplier(Player p) {
        return tierOf(p) >= 3 ? 1.20 : 1.0;
    }

    /** Tăng sát thương PvP (mốc 3). */
    public double pvpDamageMultiplier(Player p) {
        return tierOf(p) >= 3 ? 1.10 : 1.0;
    }

    // ===================== CỐNG NẠP =====================
    private String today() {
        return LocalDate.now(VN).toString();
    }

    public long contributedToday(UUID uid) {
        String day = plugin.getConfig().getString("sect_patron." + uid + ".day", "");
        if (!today().equals(day)) return 0L;
        return plugin.getConfig().getLong("sect_patron." + uid + ".points", 0L);
    }

    /** Giá trị Linh Lực của item khi cống nạp (0 nếu không nhận). */
    public long valueOf(ItemStack it) {
        if (it == null || it.getType().isAir()) return 0L;
        // Vật phẩm custom PhongCraft: dựa vào id đan dược/phôi
        try {
            if (it.getItemMeta() != null) {
                var pdc = it.getItemMeta().getPersistentDataContainer();
                String id = pdc.get(new org.bukkit.NamespacedKey("phongcraft", "phong_item_id"), org.bukkit.persistence.PersistentDataType.STRING);
                String tntdId = pdc.get(new org.bukkit.NamespacedKey("tntd", "item_id"), org.bukkit.persistence.PersistentDataType.STRING);
                String cid = (id == null ? tntdId : id);
                if (cid == null) cid = pdc.get(new org.bukkit.NamespacedKey("phongcraft", "item_id"), org.bukkit.persistence.PersistentDataType.STRING);
                if (cid != null) {
                    String lower = cid.toLowerCase(Locale.ROOT);
                    if (lower.contains("truong_sinh") || lower.contains("dan")) return 120L;
                    if (lower.contains("yeu_dan") || lower.contains("long_lan")) return 200L;
                    if (lower.contains("tinh_the") || lower.contains("minh_thiet") || lower.contains("thiet")) return 90L;
                }
            }
        } catch (Throwable ignored) { }
        Material m = it.getType();
        switch (m.name()) {
            case "DIAMOND": return 80L;
            case "EMERALD": return 60L;
            case "AMETHYST_SHARD": return 50L;
            case "NETHERITE_INGOT": return 250L;
            case "GOLD_INGOT": return 40L;
            case "IRON_INGOT": return 25L;
            case "QUARTZ": return 18L;
            default: return 0L; // Đá cuội, lúa mì, xương zombie, thịt thối = 0 (chống máy farm)
        }
    }

    public boolean isActiveItem(ItemStack it) {
        return valueOf(it) > 0L;
    }

    /** Cống nạp toàn bộ item phù hợp trong tay (chỉ item held hoặc trong túi). */
    public long patronize(Player p, boolean allInventory) {
        String sect = sectOf(p);
        if (sect.isBlank()) {
            plugin.msg(p, "§cBạn chưa ở trong tông môn nào — dùng §e/tongmon create <tên> §choặc §e/tongmon join <tên>§c.");
            return -1L;
        }
        long already = contributedToday(p.getUniqueId());
        long remaining = PATRONAGE_DAILY_CAP - already;
        if (remaining <= 0L) {
            plugin.msg(p, "§cHôm nay bạn đã cống nạp đủ giới hạn §e" + PATRONAGE_DAILY_CAP + " §cLinh Lực. Quay lại ngày mai!");
            return 0L;
        }
        long gained = 0L;
        if (allInventory) {
            var inv = p.getInventory();
            for (int i = 0; i < inv.getSize(); i++) {
                ItemStack it = inv.getItem(i);
                long v = valueOf(it);
                if (v <= 0L) continue;
                if (it.getAmount() > 1 && v > remaining) {
                    // chỉ tiêu số lượng cần
                    long per = v / Math.max(1, it.getAmount());
                    int take = (int) Math.min(it.getAmount(), Math.max(1, remaining / Math.max(1, per)));
                    if (take <= 0) break;
                    it.setAmount(it.getAmount() - take);
                    inv.setItem(i, it.getAmount() <= 0 ? null : it);
                    gained += per * take;
                    remaining -= per * take;
                } else {
                    inv.setItem(i, null);
                    gained += v;
                    remaining -= v;
                }
                if (remaining <= 0L) break;
            }
        } else {
            ItemStack hand = p.getInventory().getItemInMainHand();
            long v = valueOf(hand);
            if (v > 0L) {
                long takeVal = Math.min(v, remaining);
                double ratio = (double) takeVal / (double) v;
                int take = Math.max(1, (int) Math.ceil(hand.getAmount() * ratio));
                take = Math.min(take, hand.getAmount());
                hand.setAmount(hand.getAmount() - take);
                if (hand.getAmount() <= 0) p.getInventory().setItemInMainHand(null);
                else p.getInventory().setItemInMainHand(hand);
                gained += takeVal;
            }
        }
        if (gained <= 0L) {
            plugin.msg(p, "§cVật phẩm này không có giá trị Linh Lực (hoặc đã hết giới hạn hôm nay).");
            return 0L;
        }
        setLingLi(sect, lingLi(sect) + gained);
        plugin.getConfig().set("sect_patron." + p.getUniqueId() + ".day", today());
        plugin.getConfig().set("sect_patron." + p.getUniqueId() + ".points", already + gained);
        plugin.saveConfig();
        plugin.msg(p, "§a✔ Đã cống nạp §e" + gained + " §aLinh Lực vào tông môn §b" + sect
                + " §a(Tổng: §e" + lingLi(sect) + "§a · hôm nay: §e" + (already + gained) + "§a/§e" + PATRONAGE_DAILY_CAP + "§a).");
        if (plugin.sidebar() != null) plugin.sidebar().refresh(p);
        return gained;
    }

    // ===================== HAO MÒN =====================
    private void hourlyTick() {
        long now = System.currentTimeMillis();
        for (String sect : allSects()) {
            long cur = lingLi(sect);
            if (cur <= 0) continue;
            double rate = 0.05; // 5%/giờ
            if (cur > 50_000L) rate += 0.03; // thuế quy mô lớn +3%/giờ
            long decay = Math.max(1L, Math.round(cur * rate));
            setLingLi(sect, Math.max(0L, cur - decay));
            plugin.getLogger().info("[Sect] Hao mòn " + sect + ": -" + decay + " Linh Lực (còn " + lingLi(sect) + ")");
        }
        // Chốt Top Chủ Nhật 21:00 giờ Việt Nam
        try {
            java.time.ZonedDateTime nowVn = java.time.ZonedDateTime.now(VN);
            if (nowVn.getDayOfWeek() == java.time.DayOfWeek.SUNDAY && nowVn.getHour() == 21) {
                String weekKey = nowVn.getYear() + "-W" + nowVn.get(java.time.temporal.WeekFields.ISO.weekOfWeekBasedYear());
                if (!weekKey.equals(plugin.getConfig().getString("sects_last_chot", ""))) {
                    plugin.getConfig().set("sects_last_chot", weekKey);
                    String top = topSect();
                    if (!top.isEmpty()) {
                        Bukkit.broadcast(TextStyle.legacy("§8[§bTNTD§8] §6✦ TÔNG MÔN ĐỆ NHẤT TUẦN NÀY: §b" + top
                                + " §f— §e" + lingLi(top) + " Linh Lực!"));
                        try {
                            var world = Bukkit.getPluginManager().getPlugin("PhongWorld");
                            if (world != null) {
                                Object ex = world.getClass().getMethod("extra").invoke(world);
                                if (ex != null) ex.getClass().getMethod("setUniqueTitle", String.class, String.class)
                                        .invoke(ex, "Thiên Hạ Đệ Nhất Tông", ownerName(top));
                            }
                        } catch (Throwable ignored) { }
                    }
                }
            }
        } catch (Throwable ignored) { }
        plugin.saveConfig();
    }

    public String topSect() {
        String top = "";
        long best = -1;
        for (String s : allSects()) {
            long v = lingLi(s);
            if (v > best) { best = v; top = s; }
        }
        return top;
    }

    // ===================== CHỨC VỤ =====================
    public void setRoleFor(Player p, String sect, String role) {
        setRole(sect, p.getUniqueId(), role);
    }

    public String defaultRole(Player p, String sect, boolean isOwner) {
        if (isOwner) return "Chủ";
        String r = roleOf(sect, p.getUniqueId());
        return r == null || r.isBlank() ? "Ngoại Môn" : r;
    }

    // ===================== GUI / COMMAND HELP =====================
    public void openGui(Player p) {
        BaseScreen base = new BaseScreen(plugin.menus());
        String sect = sectOf(p);
        MenuService.Menu menu = base.create("Tông Môn · " + (sect.isBlank() ? "Chưa Gia Nhập" : sect), 54);
        long ll = sect.isBlank() ? 0L : lingLi(sect);
        int tier = tierOf(ll);
        List<String> info = List.of(
                "§8[" + TextStyle.hexTag("#FACC15") + "Linh Mạch" + "§8]",
                "§fTông môn: §b" + (sect.isBlank() ? "Chưa gia nhập" : sect),
                "§fLinh Lực: §e" + ll + " §8(" + TextStyle.hexTag("#FACC15") + tierName(tier) + "§8)",
                "§fChức vụ: §a" + (sect.isBlank() ? "-" : defaultRole(p, sect, p.getUniqueId().toString().equals(ownerOf(sect)))),
                "§8§m────────────────────────",
                "§fMốc 1 §8(5k): §a+10% EXP · hồi máu",
                "§fMốc 2 §8(25k): §b+15% ST boss · -10% phí",
                "§fMốc 3 §8(100k): §6+20% rơi hiếm · +10% PvP",
                "§7Hao mòn §c5%/giờ §7(+3% trên 50k), giới hạn §e2.000 §7/người/ngày",
                "§e▸ Bấm ô 2 để cống nạp (cầm item tay) · ô 4 cống nạp cả túi"
        );
        menu.getInventory().setItem(13, icon(Material.BEACON, "§6✦ Linh Mạch · " + (sect.isBlank() ? "Chưa Gia Nhập" : sect), info));
        menu.getInventory().setItem(20, icon(Material.EMERALD, "§a⊕ Cống Nạp Vật Phẩm Tay",
                List.of("§fCống nạp item đang cầm (§eĐan/Yêu Đan/Khoáng quý§f)", "§e▸ Bấm để cống nạp")));
        base.buttonNoDebounce(menu, 20, icon(Material.EMERALD, "§a⊕ Cống Nạp Vật Phẩm Tay",
                List.of("§fCống nạp item đang cầm (§eĐan/Yêu Đan/Khoáng quý§f)", "§e▸ Bấm để cống nạp")), pl -> {
            pl.closeInventory();
            patronize(pl, false);
        });
        base.buttonNoDebounce(menu, 22, icon(Material.CHEST, "§e⊕ Cống Nạp Cả Túi",
                List.of("§fQuét toàn bộ túi, cống nạp mọi item hợp lệ", "§e▸ Bấm để cống nạp")), pl -> {
            pl.closeInventory();
            patronize(pl, true);
        });
        base.buttonNoDebounce(menu, 24, icon(Material.PAPER, "§b✦ Bảng Xếp Hạng Tông Môn",
                List.of("§fXem TOP tông môn theo Linh Lực", "§e▸ Bấm để xem")), pl -> {
            pl.closeInventory();
            showTop(pl);
        });
        base.buttonNoDebounce(menu, 29, icon(Material.GOLD_INGOT, "§6✦ Tạo / Rời Tông Môn",
                List.of("§f/tongmon create <tên>", "§f/tongmon leave", "§e▸ Bấm để xem hướng dẫn")), pl -> {
            pl.closeInventory();
            plugin.msg(pl, "§eDùng: §f/tongmon create <tên> §8| §f/tongmon join <tên> §8| §f/tongmon leave §8| §f/tongmon list §8| §f/tongmon info");
        });
        base.setCloseAt(menu, 53);
        plugin.menus().open(p, menu);
    }

    // ===================== V2: ĐẢO SKYBLOCK TÔNG MÔN (tạo đảo, nâng cấp, trang trí, nhà thiền định) =====================
    /** Toạ độ gốc thế giới sinh tồn hoặc world_hub: lấy trên cao (Y=140) tại (x, z) xa spawn. */
    public org.bukkit.Location islandCenter(String sect) {
        String key = key(sect);
        int h = Math.abs(key.hashCode());
        int cx = 4000 + (h % 800) * 4;
        int cz = 4000 + ((h / 800) % 800) * 4;
        org.bukkit.World w = Bukkit.getWorld("world_hub");
        if (w == null && !Bukkit.getWorlds().isEmpty()) w = Bukkit.getWorlds().get(0);
        if (w == null) return null;
        int y = 140;
        return new org.bukkit.Location(w, cx + 0.5, y, cz + 0.5);
    }

    public boolean hasIsland(String sect) {
        return !sect.isBlank() && plugin.getConfig().getBoolean("sects." + key(sect) + ".island", false);
    }

    public org.bukkit.Location islandSpawn(String sect) {
        if (!sect.isBlank()) {
            String path = "sects." + key(sect) + ".island_spawn";
            String raw = plugin.getConfig().getString(path, "");
            if (raw != null && !raw.isBlank()) {
                String[] parts = raw.split(",");
                if (parts.length >= 4) {
                    try {
                        org.bukkit.World w = Bukkit.getWorld(parts[0]);
                        if (w != null) return new org.bukkit.Location(w, Double.parseDouble(parts[1]), Double.parseDouble(parts[2]), Double.parseDouble(parts[3]));
                    } catch (Throwable ignored) { }
                }
            }
        }
        return islandCenter(sect);
    }

    /** Tạo đảo Skyblock cho Tông Chủ (Tông Chủ duy nhất, miễn phí 1 lần, sau đó 50k Linh Thạch). */
    /** Tông Chủ = người tạo tông môn (sects.<key>.owner_uuid) hoặc người trong config sects.<key>.owner. */
    public boolean isOwner(Player p, String sect) {
        if (p == null || sect == null || sect.isBlank()) return false;
        String uid = plugin.getConfig().getString("sects." + key(sect) + ".owner_uuid", "");
        if (!uid.isBlank() && uid.equals(p.getUniqueId().toString())) return true;
        String own = plugin.getConfig().getString("sects." + key(sect) + ".owner", "");
        if (!own.isBlank() && own.equalsIgnoreCase(p.getName())) return true;
        // Nếu chưa có owner_uuid (tông tạo trước P48) thì thành viên đầu tiên tạo cũng được coi là chủ.
        if (uid.isBlank()) {
            String first = plugin.getConfig().getString("sects." + key(sect) + ".owner", "");
            if (first.isBlank()) {
                plugin.getConfig().set("sects." + key(sect) + ".owner", p.getName());
                plugin.getConfig().set("sects." + key(sect) + ".owner_uuid", p.getUniqueId().toString());
                plugin.saveConfig();
                return true;
            }
        }
        return false;
    }

    public boolean createIsland(Player p) {
        String sect = sectOf(p);
        if (sect.isBlank()) { plugin.msg(p, "§cBạn chưa ở trong tông môn nào."); return false; }
        if (!isOwner(p, sect)) { plugin.msg(p, "§cChỉ Tông Chủ mới được tạo Đảo Tông Môn."); return false; }
        if (hasIsland(sect)) { plugin.msg(p, "§cTông môn của bạn đã có đảo — dùng §e/tongmon daolanh §fđể tới."); return false; }
        org.bukkit.Location c = islandCenter(sect);
        if (c == null) { plugin.msg(p, "§cKhông tìm thấy thế giới để tạo đảo."); return false; }
        // Xây đảo 31x31 bằng grass + dirt + đáy đá, đài Linh Mạch (beacon) ở giữa
        int r = 15;
        org.bukkit.World w = c.getWorld();
        for (int x = -r; x <= r; x++) {
            for (int z = -r; z <= r; z++) {
                if (Math.abs(x) + Math.abs(z) > r + 3) continue;
                w.getBlockAt(c.getBlockX() + x, c.getBlockY() - 1, c.getBlockZ() + z).setType(Material.GRASS_BLOCK, false);
                w.getBlockAt(c.getBlockX() + x, c.getBlockY() - 2, c.getBlockZ() + z).setType(Material.DIRT, false);
                w.getBlockAt(c.getBlockX() + x, c.getBlockY() - 3, c.getBlockZ() + z).setType(Material.STONE, false);
            }
        }
        // Đài Linh Mạch ở giữa
        w.getBlockAt(c.getBlockX(), c.getBlockY(), c.getBlockZ()).setType(Material.BEACON, false);
        w.getBlockAt(c.getBlockX(), c.getBlockY() - 2, c.getBlockZ()).setType(Material.GOLD_BLOCK, false);
        // 4 cột đèn hai bên đường
        int[][] corners = {{-8, -8}, {8, -8}, {-8, 8}, {8, 8}};
        for (int[] co : corners) {
            for (int dy = 0; dy <= 3; dy++) w.getBlockAt(c.getBlockX() + co[0], c.getBlockY() + dy, c.getBlockZ() + co[1]).setType(Material.OAK_FENCE, false);
            w.getBlockAt(c.getBlockX() + co[0], c.getBlockY() + 4, c.getBlockZ() + co[1]).setType(Material.LANTERN, false);
        }
        // Nhà thiền định (Bế Quan) phía Bắc
        for (int x = -2; x <= 2; x++) for (int z = 12; z <= 16; z++) {
            w.getBlockAt(c.getBlockX() + x, c.getBlockY(), c.getBlockZ() + z).setType(Material.SMOOTH_QUARTZ, false);
            w.getBlockAt(c.getBlockX() + x, c.getBlockY() + 3, c.getBlockZ() + z).setType(Material.SMOOTH_QUARTZ, false);
        }
        plugin.getConfig().set("sects." + key(sect) + ".island", true);
        plugin.getConfig().set("sects." + key(sect) + ".island_center", w.getName() + "," + c.getX() + "," + c.getY() + "," + c.getZ());
        plugin.getConfig().set("sects." + key(sect) + ".island_spawn", w.getName() + "," + (c.getX() + 0.5) + "," + (c.getY() + 1.0) + "," + (c.getZ() + 0.5));
        plugin.saveConfig();
        // Teleport tông chủ tới đảo
        p.teleport(c.clone().add(0.5, 1.0, 4.5));
        plugin.msg(p, "§a✔ Đảo Tông Môn §b" + sect + " §ađã được tạo! Cả tông có thể dùng §e/tongmon daolanh §ađể tới.");
        return true;
    }

    public void teleportIsland(Player p) {
        String sect = sectOf(p);
        if (sect.isBlank()) { plugin.msg(p, "§cBạn chưa ở trong tông môn nào."); return; }
        if (!hasIsland(sect)) { plugin.msg(p, "§cTông môn chưa có đảo — Tông Chủ dùng §e/tongmon taodao§c."); return; }
        org.bukkit.Location loc = islandSpawn(sect);
        if (loc == null) { plugin.msg(p, "§cKhông tìm thấy đảo."); return; }
        p.teleport(loc);
        plugin.msg(p, "§aĐã dịch chuyển tới Đảo Tông Môn §b" + sect + "§a.");
    }

    /** Nâng cấp đảo tông môn (Linh Mạch level 1..5) bằng Linh Thạch tông chủ. */
    public int islandLevel(String sect) {
        if (sect.isBlank()) return 1;
        return Math.max(1, plugin.getConfig().getInt("sects." + key(sect) + ".island_level", 1));
    }

    public boolean upgradeIsland(Player p) {
        String sect = sectOf(p);
        if (sect.isBlank()) { plugin.msg(p, "§cBạn chưa ở trong tông môn nào."); return false; }
        if (!isOwner(p, sect)) { plugin.msg(p, "§cChỉ Tông Chủ mới được nâng cấp đảo."); return false; }
        if (!hasIsland(sect)) { plugin.msg(p, "§cTông môn chưa có đảo — dùng §e/tongmon taodao§c."); return false; }
        int lv = islandLevel(sect);
        if (lv >= 5) { plugin.msg(p, "§cĐảo đã đạt cấp tối đa (5)."); return false; }
        long cost = 5000L * lv;
        if (plugin.economy() != null && !plugin.economy().has(p.getUniqueId(), cost)) {
            plugin.msg(p, "§cCần §e" + cost + " Linh Thạch §cđể nâng cấp đảo."); return false;
        }
        if (plugin.economy() != null) plugin.economy().withdraw(p.getUniqueId(), cost, "sect_island_upgrade");
        plugin.getConfig().set("sects." + key(sect) + ".island_level", lv + 1);
        plugin.saveConfig();
        plugin.msg(p, "§a✔ Đảo Tông Môn nâng lên cấp §e" + (lv + 1) + "§a (Linh Mạch mạnh thêm +5% cống nạp).");
        return true;
    }

    /** Thêm thiết bị trang trí / buff đặc biệt cho đảo (mở vị trí trên đảo). */
    public void teleportIslandDeco(Player p, String which) {
        String sect = sectOf(p);
        if (sect.isBlank() || !hasIsland(sect)) { plugin.msg(p, "§cTông môn chưa có đảo."); return; }
        org.bukkit.Location c = islandCenter(sect);
        if (c == null) return;
        if (which.equals("bep")) p.teleport(c.clone().add(-7.5, 1.0, 4.5));
        else if (which.equals("thap")) p.teleport(c.clone().add(7.5, 1.0, 4.5));
        else if (which.equals("thien")) p.teleport(c.clone().add(0.5, 1.0, 14.5));
        else p.teleport(c.clone().add(0.5, 1.0, 4.5));
    }

    /** Tổng cấp cảnh giới & tên tông chủ để lưu vết lịch sử. */
    public String ownerName(String sect) {
        String uid = plugin.getConfig().getString("sects." + key(sect) + ".owner_uuid", "");
        if (!uid.isBlank()) {
            try { return Bukkit.getOfflinePlayer(UUID.fromString(uid)).getName(); } catch (Throwable ignored) { }
        }
        return plugin.getConfig().getString("sects." + key(sect) + ".owner", "Không rõ");
    }

    public void showTop(Player p) {
        List<String> sects = allSects();
        sects.sort((a, b) -> Long.compare(lingLi(b), lingLi(a)));
        if (sects.isEmpty()) { plugin.msg(p, "§7Chưa có tông môn nào."); return; }
        plugin.msg(p, "§6✦ BẢNG XẾP HẠNG TÔNG MÔN (Linh Lực) ✦");
        int i = 1;
        for (String s : sects) {
            if (i > 10) break;
            long v = lingLi(s);
            plugin.msg(p, "§e#" + i + " §b" + s + " §8— §e" + v + " §7Linh Lực §8(" + tierName(tierOf(v)) + ")");
            i++;
        }
    }

    private static ItemStack icon(Material mat, String name, List<String> lore) {
        ItemStack it = new ItemStack(mat);
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            meta.displayName(TextStyle.legacyAllowBold(name));
            LoreComposer.apply(meta, lore, true);
            it.setItemMeta(meta);
        }
        return it;
    }
}
