package vn.tntd.economy;

import com.google.gson.Gson;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import vn.aphongvn.phong.core.PhongCore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Quản lý các nguồn tiền (faucets):
 * - 3 nhiệm vụ ngày × 100 Linh Thạch (PhongWorld gọi claimDailyQuest).
 * - Bán nguyên liệu cho NPC tối đa 2000/người/ngày.
 * - Boss pool (PhongBoss gọi awardBossPool).
 * Và báo cáo faucet/sink theo ngày (lưu trong module_data "economy_stats").
 */
public final class FaucetService {

    private static final String MODULE = "economy_stats";
    private static final Gson GSON = new Gson();

    public static final class DailyStats {
        public String date = "";
        public int questFaucet = 0;
        public int npcFaucet = 0;
        public int bossFaucet = 0;
        public int sinkBreakthrough = 0;
        public int sinkHeroChange = 0;
        public int sinkCraft = 0;
        public int sinkMarketFee = 0;
    }

    private final PhongEconomyPlugin plugin;
    private final PhongCore core;
    private DailyStats stats = new DailyStats();
    private final Map<UUID, Integer> npcSoldToday = new LinkedHashMap<>();
    private String npcDate = "";

    public FaucetService(PhongEconomyPlugin plugin, PhongCore core) {
        this.plugin = plugin;
        this.core = core;
        load();
    }

    /** Đọc cấu hình faucets từ config của PhongEconomy (không đọc nhầm config PhongCore). */
    private int cfgInt(String key, int def) {
        try {
            if (plugin != null && plugin.getConfig() != null) return plugin.getConfig().getInt(key, def);
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongEconomy/src/main/java/vn/tntd/economy/FaucetService.java", ignored); }
        return def;
    }

    /** Đọc cấu hình market từ config của PhongEconomy. */
    public double cfgDouble(String key, double def) {
        try {
            if (plugin != null && plugin.getConfig() != null) return plugin.getConfig().getDouble(key, def);
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongEconomy/src/main/java/vn/tntd/economy/FaucetService.java", ignored); }
        return def;
    }

    private void load() {
        String json = core.database().get(new UUID(0L, 0L), MODULE);
        if (json != null && !json.isEmpty()) {
            try {
                DailyStats s = GSON.fromJson(json, DailyStats.class);
                if (s != null) stats = s;
            } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongEconomy/src/main/java/vn/tntd/economy/FaucetService.java", ignored); }
        }
        rollover();
    }

    private void save() {
        core.database().put(new UUID(0L, 0L), MODULE, GSON.toJson(stats));
    }

    private String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(new Date());
    }

    private void rollover() {
        String t = today();
        if (!t.equals(stats.date)) {
            stats = new DailyStats();
            stats.date = t;
        }
        if (!t.equals(npcDate)) {
            npcDate = t;
            npcSoldToday.clear();
        }
    }

    public int allowNpcSell(UUID uuid, int price) {
        rollover();
        int cap = cfgInt("faucets.npc-sell-daily-cap", EconomyMath.DAILY_NPC_CAP);
        int sold = npcSoldToday.getOrDefault(uuid, 0);
        return Math.max(0, Math.min(price, cap - sold));
    }

    public void recordNpcSell(UUID uuid, int price) {
        rollover();
        npcSoldToday.merge(uuid, price, Integer::sum);
        stats.npcFaucet += price;
        save();
    }

    public int npcSoldToday(UUID uuid) {
        rollover();
        return npcSoldToday.getOrDefault(uuid, 0);
    }

    /** Nhiệm vụ ngày (PhongWorld gọi khi hoàn thành): tối đa 3 lần/ngày, 100 mỗi lần. */
    public boolean canClaimDailyQuest(Player p, int questIndex) {
        rollover();
        return questIndex >= 0 && questIndex < cfgInt("faucets.daily-quest-count", 3);
    }

    public boolean awardDailyQuest(Player p, int questIndex) {
        if (!canClaimDailyQuest(p, questIndex)) return false;
        int reward = cfgInt("faucets.daily-quest-reward", EconomyMath.DAILY_QUEST_REWARD);
        var res = core.economy().deposit(p.getUniqueId(), reward, "daily_quest_" + questIndex);
        if (res.isSuccess()) {
            stats.questFaucet += reward;
            save();
            return true;
        }
        return false;
    }

    /** Ghi nhận faucet nhiệm vụ (khi tiền đã được trao qua lệnh /tntd reward của PhongCore — không cộng tiền lần 2). */
    public void recordQuestFaucet(int amount) {
        rollover();
        if (amount > 0) {
            stats.questFaucet += amount;
            save();
        }
    }

    public void recordBossPool(int amount) {
        rollover();
        stats.bossFaucet += Math.max(0, amount);
        save();
    }

    public void recordSink(String type, int amount) {
        rollover();
        switch (type) {
            case "breakthrough": stats.sinkBreakthrough += amount; break;
            case "hero_change": stats.sinkHeroChange += amount; break;
            case "craft": stats.sinkCraft += amount; break;
            case "market_fee": stats.sinkMarketFee += amount; break;
            default: break;
        }
        save();
    }

    public DailyStats stats() { return stats; }

    /** Báo cáo faucet/sink cho /phongadmin economy report. */
    public String report() {
        rollover();
        int totalFaucet = stats.questFaucet + stats.npcFaucet + stats.bossFaucet;
        int totalSink = stats.sinkBreakthrough + stats.sinkHeroChange + stats.sinkCraft + stats.sinkMarketFee;
        return "Ngày " + stats.date + " — Faucet: +" + totalFaucet + " (nhiệm vụ " + stats.questFaucet
                + ", NPC " + stats.npcFaucet + ", boss " + stats.bossFaucet + ") | Sink: -" + totalSink
                + " (đột phá " + stats.sinkBreakthrough + ", đổi tướng " + stats.sinkHeroChange
                + ", chế tạo " + stats.sinkCraft + ", phí chợ " + stats.sinkMarketFee + ") | Ròng: "
                + (totalFaucet - totalSink);
    }
}
