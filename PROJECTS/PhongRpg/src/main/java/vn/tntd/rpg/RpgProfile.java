package vn.tntd.rpg;

import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;

/** Dữ liệu hồ sơ PhongRpg của một người chơi (lưu JSON trong module_data["rpg"]). */
public final class RpgProfile {

    public String hero = "";
    public int rank = 1;
    public int stage = 1;
    /** XP tích luỹ trong tầng hiện tại. */
    public long xp = 0;
    /** Tổng XP đã kiếm (dùng cho bảng xếp hạng và migration). */
    public long totalXp = 0;
    public int fails = 0;
    /** Thời điểm đổi tướng gần nhất (ms) — giữ để tương thích dữ liệu cũ. */
    public long lastHeroChange = 0L;
    /** P48: mốc online lần cuối — dùng cho Bế Quan Tu Luyện offline. */
    public long lastOnlineMs = 0L;
    /** Số tầng đã đột phá thành công. */
    public int breakthroughs = 0;
    /** XP quái đã nhận hôm nay (để áp trần 8000/8000). */
    public long dailyMobXp = 0L;
    public String dailyDate = "";
    /** Danh sách tướng đã mua vĩnh viễn (server-side, không phụ thuộc vật phẩm trên người). */
    public List<String> ownedHeroes = new ArrayList<>();
    /** Vật phẩm đang chờ phát bù khi túi đầy (VD "HERO:Na Tra"). */
    public List<String> pendingHeroItems = new ArrayList<>();
    /** Đã nhận quà tân thủ miễn phí chưa. */
    public boolean starterGranted = false;
    /** Tộc đã chọn độc lập với tướng (NHAN/YEU/TIEN/PHAT/LONG/THAN/QUY); rỗng nếu chưa chọn. */
    public String race = "";
    /** Danh sách các tộc đã mua mở khóa (P45). */
    public List<String> ownedRaces = new ArrayList<>();

    public int step() {
        return ProgressionMath.stepOf(rank, stage);
    }

    public long requiredXp() {
        return ProgressionMath.xpRequiredForStep(step());
    }

    public boolean atMaxStep() {
        return step() >= ProgressionMath.MAX_STEP;
    }

    public boolean waitingBreakthrough() {
        return stage == ProgressionMath.STAGES_PER_RANK && !atMaxStep();
    }

    public boolean owns(String hero) {
        if (hero == null || hero.isEmpty()) return false;
        return ownedHeroes != null && ownedHeroes.contains(hero);
    }

    public void own(String hero) {
        if (hero == null || hero.isEmpty()) return;
        if (ownedHeroes == null) ownedHeroes = new ArrayList<>();
        if (!ownedHeroes.contains(hero)) ownedHeroes.add(hero);
    }

    public boolean ownsRace(String raceKey) {
        if (raceKey == null || raceKey.isBlank()) return false;
        return ownedRaces != null && ownedRaces.contains(raceKey.toUpperCase(java.util.Locale.ROOT));
    }

    public void ownRace(String raceKey) {
        if (raceKey == null || raceKey.isBlank()) return;
        if (ownedRaces == null) ownedRaces = new ArrayList<>();
        String k = raceKey.toUpperCase(java.util.Locale.ROOT);
        if (!ownedRaces.contains(k)) ownedRaces.add(k);
    }

    public RpgProfile copy() {
        RpgProfile p = new RpgProfile();
        p.hero = hero; p.rank = rank; p.stage = stage; p.xp = xp; p.totalXp = totalXp;
        p.fails = fails; p.lastHeroChange = lastHeroChange; p.lastOnlineMs = lastOnlineMs; p.breakthroughs = breakthroughs;
        p.dailyMobXp = dailyMobXp; p.dailyDate = dailyDate;
        p.ownedHeroes = ownedHeroes == null ? new ArrayList<>() : new ArrayList<>(ownedHeroes);
        p.pendingHeroItems = pendingHeroItems == null ? new ArrayList<>() : new ArrayList<>(pendingHeroItems);
        p.starterGranted = starterGranted;
        p.race = race;
        p.ownedRaces = ownedRaces == null ? new ArrayList<>() : new ArrayList<>(ownedRaces);
        return p;
    }

    private static final Gson GSON = new Gson();

    public String toJson() { return GSON.toJson(this); }

    public static RpgProfile fromJson(String json) {
        if (json == null || json.trim().isEmpty()) return new RpgProfile();
        try {
            RpgProfile p = GSON.fromJson(json, RpgProfile.class);
            if (p == null) return new RpgProfile();
            p.rank = Math.max(1, Math.min(15, p.rank));
            p.stage = Math.max(1, Math.min(ProgressionMath.STAGES_PER_RANK, p.stage));
            p.xp = Math.max(0L, p.xp);
            p.totalXp = Math.max(p.totalXp, 0L);
            p.fails = Math.max(0, p.fails);
            if (p.hero == null) p.hero = "";
            p.hero = HeroCatalog.normalizeHero(p.hero);
            if (p.dailyDate == null) p.dailyDate = "";
            if (p.ownedHeroes == null) p.ownedHeroes = new ArrayList<>();
            List<String> clean = new ArrayList<>();
            for (String h : p.ownedHeroes) {
                String n = HeroCatalog.normalizeHero(h);
                if (HeroCatalog.isHero(n) && !clean.contains(n)) clean.add(n);
            }
            // Hồ sơ cũ (trước đại tu) đã có tướng: tự ghi nhận sở hữu để không bị khóa mất tướng đang dùng.
            if (!p.hero.isEmpty() && HeroCatalog.isHero(p.hero) && !clean.contains(p.hero)) clean.add(p.hero);
            p.ownedHeroes = clean;
            if (p.pendingHeroItems == null) p.pendingHeroItems = new ArrayList<>();
            if (p.race == null) p.race = "";
            if (p.ownedRaces == null) p.ownedRaces = new ArrayList<>();
            return p;
        } catch (Throwable t) {
            return new RpgProfile();
        }
    }
}
