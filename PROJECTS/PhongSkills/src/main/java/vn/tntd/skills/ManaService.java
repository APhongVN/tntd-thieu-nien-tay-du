package vn.tntd.skills;

import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ManaService — hồi Mana tức thời theo thời gian (không phụ thuộc scheduler), lưu trạng thái người chơi.
 * Mana KHÔNG lưu DB (reset về đầy khi vào game để tránh phức tạp schema); trần Mana tính theo bậc tu vi:
 *   max = 80 + 8 × (rank - 1)      (21_ §1.1 ví dụ 45/80)
 *   regen = 4.0 + 0.5 × (rank - 1) mỗi giây
 *   đánh thường trúng quái +4 Mana (debounce 500ms)
 */
public final class ManaService {

    public static final class State {
        double mana;
        long lastTickAt;
        long lastMeleeAt;
    }

    private final PhongSkillsPlugin plugin;
    private final Map<UUID, State> states = new ConcurrentHashMap<>();

    public ManaService(PhongSkillsPlugin plugin) {
        this.plugin = plugin;
    }

    private State state(Player p) {
        State s = states.get(p.getUniqueId());
        if (s == null) {
            s = new State();
            double max = maxMana(p);
            s.mana = max;
            s.lastTickAt = System.currentTimeMillis();
            states.put(p.getUniqueId(), s);
        }
        return s;
    }

    public double maxMana(Player p) {
        int rank = 1;
        try { rank = plugin.rpg().get(p).rank; } catch (Throwable ignored) { }
        return SkillSpecs.maxManaFor(rank);
    }

    /** Cập nhật hồi Mana theo thời gian thực đã trôi qua và kẹp trần (an toàn khi đổi bậc). */
    public double current(Player p) {
        State s = state(p);
        long now = System.currentTimeMillis();
        long elapsed = Math.max(0L, now - s.lastTickAt);
        if (elapsed > 0L) {
            double dt = Math.min(30.0, elapsed / 1000.0);
            int rank = 1;
            try { rank = plugin.rpg().get(p).rank; } catch (Throwable ignored) { }
            s.mana = SkillSpecs.regenMana(s.mana, maxMana(p), dt, SkillSpecs.manaRegenPerSec(rank));
            s.lastTickAt = now;
        }
        double max = maxMana(p);
        if (s.mana > max) s.mana = max;
        return s.mana;
    }

    public boolean has(Player p, int cost) {
        return current(p) + 1e-9 >= Math.max(0, cost);
    }

    /** Trừ Mana nếu đủ; trả true nếu đã tiêu thành công. */
    public boolean spend(Player p, int cost) {
        double cur = current(p);
        double max = maxMana(p);
        double[] res = SkillSpecs.spendMana(cur, max, Math.max(0, cost));
        if (res[0] < 0.5) return false;
        state(p).mana = res[1];
        return true;
    }

    /** Cộng Mana khi đánh thường trúng quái (debounce 500ms); trả true nếu được cộng. */
    public boolean onMeleeHit(Player p) {
        State s = state(p);
        long now = System.currentTimeMillis();
        if (now - s.lastMeleeAt < SkillSpecs.MELEE_MANA_COOLDOWN_MS) return false;
        current(p);
        s.lastMeleeAt = now;
        s.mana = SkillSpecs.manaOnMeleeHit(s.mana, maxMana(p));
        return true;
    }

    /** Cộng trực tiếp Mana (dùng cho hiệu ứng hồi Mana Kim Đan / phần thưởng), trả về sau khi cộng. */
    public double restore(Player p, double amount) {
        if (!Double.isFinite(amount) || amount <= 0) return current(p);
        State s = state(p);
        current(p);
        s.mana = Math.min(maxMana(p), s.mana + amount);
        return s.mana;
    }

    public void set(Player p, double value) {
        State s = state(p);
        s.lastTickAt = System.currentTimeMillis();
        double max = maxMana(p);
        s.mana = Double.isFinite(value) ? Math.max(0, Math.min(max, value)) : max;
    }

    public void reset(Player p) {
        State s = state(p);
        s.mana = maxMana(p);
        s.lastTickAt = System.currentTimeMillis();
    }

    public void clear(UUID uuid) {
        states.remove(uuid);
    }

    public void clearAll() {
        states.clear();
    }
}
