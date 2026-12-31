package vn.tntd.rpg;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;

/**
 * PlaceholderAPI expansion %tntd_*% — giữ nguyên các khóa như bản cũ:
 * bac, bac_ten, xp, tuong, rong. Chỉ PhongRpg đăng ký (đã chuyển khỏi PhongGuard).
 */
public final class RpgPlaceholders extends PlaceholderExpansion {

    private final PhongRpgPlugin plugin;

    public RpgPlaceholders(PhongRpgPlugin plugin) {
        this.plugin = plugin;
    }

    @Override public String getIdentifier() { return "tntd"; }
    @Override public String getAuthor() { return "A_PhongVN"; }
    @Override public String getVersion() { return plugin.getDescription().getVersion(); }
    @Override public boolean persist() { return true; }
    @Override public String getRequiredPlugin() { return "PhongRpg"; }

    @Override
    public String onRequest(OfflinePlayer player, String params) {
        if (player == null) return null;
        RpgProfile pr = plugin.rpg().get(player.getUniqueId());
        String key = params == null ? "" : params.toLowerCase();
        switch (key) {
            case "bac": return String.valueOf(pr.rank);
            case "bac_ten": return HeroCatalog.rankName(pr.rank);
            case "bac_pixel": {
                int r = Math.max(1, Math.min(15, pr.rank));
                if (r >= 1 && r <= 9) return String.valueOf((char) (0xE110 + (r - 1)));
                String[] stars = {"\u2739", "\u2738", "\u2737", "\u2736", "\u2735", "\u273A"};
                return stars[Math.max(0, Math.min(5, r - 10))];
            }
            case "xp": return String.valueOf(pr.totalXp);
            case "tuong": return pr.hero == null || pr.hero.isEmpty() ? "chưa chọn" : pr.hero;
            case "rong": return HeroCatalog.rankName(pr.rank) + " (Bậc " + pr.rank + ") · " + pr.totalXp + " XP";
            case "tang": return String.valueOf(pr.stage);
            case "buoc": return String.valueOf(pr.step());
            // Kinh tế kép (Chặng 7.2 — IDEA-0688): %tntd_lt%, %tntd_lt_short%, %tntd_cd%
            case "lt": return economyValue("ltPlain", player);
            case "lt_short": return economyValue("ltShort", player);
            case "cd": return economyValue("meritPlain", player);
            // V2 Gate A5 (TAB scoreboard): vùng/cõi hiện tại (Trung Tâm / Hoa Quả Sơn / ...)
            case "zone_short": return zoneShort(player);
            case "chung_toc": return plugin.rpg().raceOf(player.getUniqueId());
            case "nhiem_vu": return plugin.rpg().questOf(player.getUniqueId());
            case "su_kien": return plugin.rpg().eventOf(player.getUniqueId());
            case "uptime": return coreValue("uptimeStr");
            case "tps": return coreValue("tpsColored");
            case "clock": return new java.text.SimpleDateFormat("HH:mm:ss").format(new java.util.Date());
            case "online_max": return org.bukkit.Bukkit.getOnlinePlayers().size() + "/" + coreValue("maxPlayers");
            case "trang_thai": return "§aHoạt động";
            default: return null;
        }
    }

    private String coreValue(String method) {
        try {
            var core = vn.aphongvn.phong.core.PhongCore.get();
            if (core == null) return method.equals("maxPlayers") ? "50" : "0";
            Object v = core.getClass().getMethod(method).invoke(core);
            return v == null ? "" : String.valueOf(v);
        } catch (Throwable t) { return method.equals("maxPlayers") ? "50" : "0"; }
    }

    /** Tên cõi ngắn cho scoreboard %tntd_zone_short% — gọi PhongWorld qua reflection, fallback "Trung Tâm". */
    private String zoneShort(OfflinePlayer player) {
        try {
            var world = org.bukkit.Bukkit.getPluginManager().getPlugin("PhongWorld");
            if (world == null) return "Trung Tâm";
            var p = org.bukkit.Bukkit.getPlayer(player.getUniqueId());
            if (p == null) return "Trung Tâm";
            Object realms = world.getClass().getMethod("realms").invoke(world);
            Object realm = realms.getClass().getMethod("realmAt", org.bukkit.Location.class).invoke(realms, p.getLocation());
            if (realm == null) return "Trung Tâm";
            Object display = realm.getClass().getField("display").get(realm);
            return display == null ? "Trung Tâm" : String.valueOf(display);
        } catch (Throwable t) {
            return "Trung Tâm";
        }
    }

    /** Gọi PhongEconomy qua reflection (không phụ thuộc cứng plugin) để lấy chuỗi tiền tệ đã định dạng. */
    private String economyValue(String method, OfflinePlayer player) {
        try {
            var eco = org.bukkit.Bukkit.getPluginManager().getPlugin("PhongEconomy");
            if (eco == null) return method.equals("meritPlain") ? "0 CĐ" : "0 LT";
            Object v = eco.getClass().getMethod(method, java.util.UUID.class).invoke(eco, player.getUniqueId());
            return v == null ? "0" : String.valueOf(v);
        } catch (Throwable t) {
            vn.aphongvn.phong.api.Diag.warn("RpgPlaceholders." + method, t);
            return method.equals("meritPlain") ? "0 CĐ" : "0 LT";
        }
    }
}
