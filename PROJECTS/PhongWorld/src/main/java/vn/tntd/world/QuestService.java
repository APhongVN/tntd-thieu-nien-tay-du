package vn.tntd.world;

import com.google.gson.Gson;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import vn.aphongvn.phong.core.PhongCore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

/** Nhiệm vụ: 5 chuỗi chính mỗi cõi + 3 nhiệm vụ ngày xoay vòng; phần thưởng qua PhongCore/Economy. */
public final class QuestService {

    private static final Gson GSON = new Gson();

    public static final class QuestState {
        public String dailyDate = "";
        public int dailyClaimedMask = 0; // bit 0..2
        public int dailyActionCount = 0; // số hành động (hái/chếm quái) trong ngày
        public int hoaquason_chain = 0;
        public int longcung_chain = 0;
        public int diaphu_chain = 0;
        public int thiendinh_chain = 0;
        public int taythien_chain = 0;
    }

    private final PhongWorldPlugin plugin;
    private final PhongCore core;
    private final java.util.Map<String, Integer> killProgress = new java.util.concurrent.ConcurrentHashMap<>();

    public QuestService(PhongWorldPlugin plugin, PhongCore core) {
        this.plugin = plugin;
        this.core = core;
    }

    private String realmDisplay(String realmId) {
        try {
            RealmService.Realm r = plugin.realms().realms().get(realmId);
            return r == null ? realmId : r.display;
        } catch (Throwable t) { return realmId; }
    }

    /** Gói BetonQuest Hồi 1 (Gate D) — gọi event hoi1_start / daily_reset khi có plugin. */
    public static final String BQ_PACKAGE = "tntd_hoi1";

    /** Chạy action BetonQuest theo tên (reflection, an toàn nếu BQ chưa cài). Trả true nếu thành công. */
    public static boolean runBqAction(Player p, String actionName) {
        if (p == null || actionName == null) return false;
        if (Bukkit.getPluginManager().getPlugin("BetonQuest") == null) return false;
        try {
            Class<?> bqCls = Class.forName("org.betonquest.betonquest.BetonQuest");
            Object bq = bqCls.getMethod("getInstance").invoke(null);
            if (bq == null) return false;
            Object api = bqCls.getMethod("getBetonQuestApi").invoke(bq);
            if (api == null) return false;
            Class<?> apiCls = Class.forName("org.betonquest.betonquest.api.BetonQuestApi");
            Object profiles = apiCls.getMethod("profiles").invoke(api);
            Class<?> profileProviderCls = Class.forName("org.betonquest.betonquest.api.profile.ProfileProvider");
            Object online = profileProviderCls.getMethod("getProfile", Player.class).invoke(profiles, p);
            if (online == null) return false;
            Object pkgs = apiCls.getMethod("packages").invoke(api);
            Class<?> pkgMgrCls = Class.forName("org.betonquest.betonquest.api.config.quest.QuestPackageManager");
            Object pkg = pkgMgrCls.getMethod("getPackage", String.class).invoke(pkgs, BQ_PACKAGE);
            if (pkg == null) return false;
            Object identifiers = apiCls.getMethod("identifiers").invoke(api);
            Class<?> idCls = Class.forName("org.betonquest.betonquest.api.identifier.ActionIdentifier");
            Class<?> idFactoryCls = Class.forName("org.betonquest.betonquest.api.identifier.IdentifierFactory");
            Object factory = identifiers.getClass().getMethod("getFactory", Class.class).invoke(identifiers, idCls);
            Class<?> qpCls = Class.forName("org.betonquest.betonquest.api.config.quest.QuestPackage");
            Object actionId = idFactoryCls.getMethod("parseIdentifier", qpCls, String.class)
                    .invoke(factory, pkg, BQ_PACKAGE + "." + actionName);
            Object actions = apiCls.getMethod("actions").invoke(api);
            Class<?> featureCls = Class.forName("org.betonquest.betonquest.api.service.ServiceFeature");
            Object manager = featureCls.getMethod("manager").invoke(actions);
            Class<?> actionMgrCls = Class.forName("org.betonquest.betonquest.api.service.action.ActionManager");
            Object result = actionMgrCls.getMethod("run",
                    Class.forName("org.betonquest.betonquest.api.profile.Profile"), idCls).invoke(manager, online, actionId);
            return Boolean.TRUE.equals(result);
        } catch (Throwable t) {
            return false;
        }
    }

    /** Kiểm tra người chơi đã bắt đầu Hồi 1 trong BetonQuest chưa (tag hoi1_started). */
    public static boolean hasBqTag(Player p, String tag) {
        if (p == null || tag == null) return false;
        if (Bukkit.getPluginManager().getPlugin("BetonQuest") == null) return false;
        try {
            Class<?> bqCls = Class.forName("org.betonquest.betonquest.BetonQuest");
            Object bq = bqCls.getMethod("getInstance").invoke(null);
            Object storage = bqCls.getMethod("getPlayerDataStorage").invoke(bq);
            Object api = bqCls.getMethod("getBetonQuestApi").invoke(bq);
            Class<?> apiCls = Class.forName("org.betonquest.betonquest.api.BetonQuestApi");
            Object profiles = apiCls.getMethod("profiles").invoke(api);
            Class<?> profileProviderCls = Class.forName("org.betonquest.betonquest.api.profile.ProfileProvider");
            Object online = profileProviderCls.getMethod("getProfile", Player.class).invoke(profiles, p);
            Class<?> profileCls = Class.forName("org.betonquest.betonquest.api.profile.Profile");
            Object data = storage.getClass().getMethod("get", profileCls).invoke(storage, online);
            if (data == null) return false;
            Class<?> pdCls = Class.forName("org.betonquest.betonquest.database.PlayerData");
            Object tags = pdCls.getMethod("tags").invoke(data);
            Class<?> tagHolderCls = Class.forName("org.betonquest.betonquest.api.data.TagHolder");
            return Boolean.TRUE.equals(tagHolderCls.getMethod("has", String.class).invoke(tags, tag));
        } catch (Throwable t) {
            return false;
        }
    }

    /** Reset nhiệm vụ hằng ngày BetonQuest cho người chơi (gọi action daily_reset). */
    public void resetBqDaily(Player p) {
        runBqAction(p, "daily_reset");
    }

    /** Bắt đầu Hồi 1 BetonQuest cho người chơi (gọi action hoi1_start). */
    public boolean startBqHoi1(Player p) {
        return runBqAction(p, "hoi1_start");
    }

    /** Trao thưởng qua lệnh PhongCore `/tntd reward` (nguồn tiền duy nhất qua EconomyService); fallback nếu lệnh lỗi. */
    private boolean payReward(Player p, int money, int xp, String reason) {
        boolean ok = false;
        try {
            ok = Bukkit.dispatchCommand(Bukkit.getConsoleSender(),
                    "tntd reward " + p.getName() + " " + money + " " + xp + " " + reason);
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongWorld/src/main/java/vn/tntd/world/QuestService.java", ignored); }
        if (!ok && core.economy() != null && money > 0) {
            ok = core.economy().deposit(p.getUniqueId(), money, reason).isSuccess();
        }
        return ok;
    }

    QuestState stateOf(UUID uuid) {
        String json = core.database().get(uuid, "world_quests");
        QuestState st = json == null ? new QuestState() : GSON.fromJson(json, QuestState.class);
        if (st == null) st = new QuestState();
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(new Date());
        if (!today.equals(st.dailyDate)) {
            st.dailyDate = today;
            st.dailyClaimedMask = 0;
            st.dailyActionCount = 0;
        }
        return st;
    }

    private void save(UUID uuid, QuestState st) {
        core.database().put(uuid, "world_quests", GSON.toJson(st));
    }

    int chainOf(QuestState st, String realm) {
        switch (realm) {
            case "hoaquason": return st.hoaquason_chain;
            case "longcung": return st.longcung_chain;
            case "diaphu": return st.diaphu_chain;
            case "thiendinh": return st.thiendinh_chain;
            case "taythien": return st.taythien_chain;
            default: return 0;
        }
    }

    public void onRealmEnter(Player p, String realm) {
        plugin.msg(p, "§7Nhiệm vụ chính của cõi §f" + realmDisplay(realm)
                + "§7: hạ quái hoặc hái điểm nguyên liệu để hoàn thành chuỗi, xem §e/nhiemvu§7, hoặc mở §e/quests§7 xem thêm.");
    }

    /** Hái điểm nguyên liệu trong cõi → tiến chuỗi nhiệm vụ chính của cõi đó. */
    public void onHarvest(Player p, String realm, String materialId) {
        if (p == null || realm == null) return;
        QuestState st = stateOf(p.getUniqueId());
        st.dailyActionCount++;
        save(p.getUniqueId(), st);
        advanceChain(p, realm);
    }

    /** Hạ quái trong cõi → cứ 3 con tiến 1 bước chuỗi nhiệm vụ chính. */
    public void onMobKill(Player p, String realm, String mobType) {
        if (p == null || realm == null) return;
        String key = p.getUniqueId() + ":" + realm;
        int n = killProgress.merge(key, 1, Integer::sum);
        QuestState st = stateOf(p.getUniqueId());
        st.dailyActionCount++;
        save(p.getUniqueId(), st);
        if (n >= 3) {
            killProgress.put(key, 0);
            advanceChain(p, realm);
        }
    }

    public void clearPlayer(UUID uuid) {
        killProgress.keySet().removeIf(k -> k.startsWith(uuid.toString() + ":"));
    }

    /** Chuỗi chính 5 nhiệm vụ mỗi cõi: mỗi nhiệm vụ hoàn tất khi thám hiểm/hạ quái/hái nguyên liệu trong cõi. */
    public boolean advanceChain(Player p, String realm) {
        QuestState st = stateOf(p.getUniqueId());
        int cur = chainOf(st, realm);
        int max = plugin.getConfig().getInt("quests.chain-per-realm", 5);
        if (cur >= max) return false;
        int next = cur + 1;
        switch (realm) {
            case "hoaquason": st.hoaquason_chain = next; break;
            case "longcung": st.longcung_chain = next; break;
            case "diaphu": st.diaphu_chain = next; break;
            case "thiendinh": st.thiendinh_chain = next; break;
            case "taythien": st.taythien_chain = next; break;
            default: return false;
        }
        save(p.getUniqueId(), st);
        int reward = plugin.getConfig().getInt("quests.daily-reward", 100);
        payReward(p, reward, 0, "quest_chain_" + realm + "_" + next);
        plugin.msg(p, "§aHoàn thành nhiệm vụ chính " + next + "/" + max + " của cõi §f" + realmDisplay(realm)
                + "§a — nhận " + reward + " Linh Thạch.");
        return true;
    }

    public int dailyClaimedMask(Player p) {
        return stateOf(p.getUniqueId()).dailyClaimedMask;
    }

    /** Nhận nhiệm vụ ngày (1..3): cần AuthMe, phải có tiến độ làm nhiệm vụ trong ngày, mỗi ngày 1 lần/ô — ISSUE-006. */
    public boolean claimDaily(Player p, int index) {
        if (index < 0 || index >= plugin.getConfig().getInt("quests.daily-rotating", 3)) return false;
        if (!plugin.realms().isAuthOk(p)) {
            plugin.msg(p, "§cBạn cần đăng nhập trước khi nhận thưởng nhiệm vụ.");
            return false;
        }
        QuestState st = stateOf(p.getUniqueId());
        int chainTotal = st.hoaquason_chain + st.longcung_chain + st.diaphu_chain + st.thiendinh_chain + st.taythien_chain;
        boolean hasAction = st.dailyActionCount >= QuestClaimLogic.DAILY_ACTION_TARGET;
        if (!QuestClaimLogic.canClaimDaily(index, true, chainTotal, hasAction, st.dailyClaimedMask)) {
            plugin.msg(p, "§cBạn chưa hoàn thành mục tiêu nhiệm vụ ngày này (cần ít nhất 1 chuỗi hoặc 1 hành động trong ngày).");
            return false;
        }
        st.dailyClaimedMask = QuestClaimLogic.markClaimed(st.dailyClaimedMask, index);
        save(p.getUniqueId(), st);
        int reward = plugin.getConfig().getInt("quests.daily-reward", 100);
        payReward(p, reward, 0, "daily_quest_" + (index + 1));
        plugin.msg(p, "§aĐã hoàn thành nhiệm vụ ngày #" + (index + 1) + " — nhận " + reward + " Linh Thạch.");
        return true;
    }

    /** Tiến độ ngắn gọn cho scoreboard: cõi đang tiến + nhiệm vụ ngày. */
    public String shortProgress(Player p) {
        if (p == null) return "Chưa nhận";
        QuestState st = stateOf(p.getUniqueId());
        int max = plugin.getConfig().getInt("quests.chain-per-realm", 5);
        int daily = plugin.getConfig().getInt("quests.daily-rotating", 3);
        int doneDaily = 0;
        for (int i = 0; i < daily; i++) if ((st.dailyClaimedMask & (1 << i)) != 0) doneDaily++;
        String realm = "Chưa nhận";
        try {
            RealmService.Realm r = plugin.realms().realmAt(p.getLocation());
            if (r != null) {
                int val = 0;
                switch (r.id) {
                    case "hoaquason": val = st.hoaquason_chain; break;
                    case "longcung": val = st.longcung_chain; break;
                    case "diaphu": val = st.diaphu_chain; break;
                    case "thiendinh": val = st.thiendinh_chain; break;
                    case "taythien": val = st.taythien_chain; break;
                    default: val = -1; break;
                }
                if (val >= 0) realm = r.display + " " + val + "/" + max;
                else realm = "Trung Tâm";
            }
        } catch (Throwable ignored) { }
        return realm + " §8| §7Ngày " + doneDaily + "/" + daily;
    }

    /** Gợi ý nhiệm vụ tiếp theo theo cõi hiện tại. */
    public String nextHint(Player p) {
        if (p == null) return "Mở /quests nhận nhiệm vụ.";
        return shortProgress(p) + " — mở /quests";
    }

    public String describe(Player p) {
        QuestState st = stateOf(p.getUniqueId());
        int max = plugin.getConfig().getInt("quests.chain-per-realm", 5);
        int daily = plugin.getConfig().getInt("quests.daily-rotating", 3);
        StringBuilder sb = new StringBuilder();
        sb.append("§6✦ NHIỆM VỤ ✦\n");
        sb.append("§7Chuỗi chính: Hoa Quả Sơn ").append(st.hoaquason_chain).append("/").append(max)
                .append(" §8| §7Long Cung ").append(st.longcung_chain).append("/").append(max)
                .append(" §8| §7Địa Phủ ").append(st.diaphu_chain).append("/").append(max).append("\n");
        sb.append("§7Thiên Đình ").append(st.thiendinh_chain).append("/").append(max)
                .append(" §8| §7Tây Thiên ").append(st.taythien_chain).append("/").append(max).append("\n");
        sb.append("§7Nhiệm vụ ngày (").append(daily).append(" ô): ");
        for (int i = 0; i < daily; i++) {
            boolean done = (st.dailyClaimedMask & (1 << i)) != 0;
            sb.append(done ? "§a✔" : "§c○").append(" #").append(i + 1).append(" ");
        }
        sb.append("\n§7Nhận thưởng ngày: §e/nhiemvu claim <1-3>");
        return sb.toString();
    }
}
