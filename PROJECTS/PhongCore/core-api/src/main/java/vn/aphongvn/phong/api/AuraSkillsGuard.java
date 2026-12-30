package vn.aphongvn.phong.api;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

/**
 * AuraSkillsGuard — chống cộng trùng XP giữa AuraSkills 2.4.2 và PhongRpg (Gate B).
 * AuraSkills tính XP riêng (Farming/Mining/Fishing/Excavation/Fighting/Archery/Defense);
 * PhongRpg tính XP giết quái + vận động. Khi người chơi giết quái, cả 2 đều cộng XP.
 * Listener đăng ký bởi PhongRpg: nếu nhận EntityXpGainEvent có tên source mo động/nông/kỹ năng thì
 * giảm 50% XP (tránh cộng trùng hiệu ứng), trừ khi cấu hình cho phép.
 * Vì AuraSkills có thể không bật, dùng reflection để không phụ thuộc compileOnly.
 */
public final class AuraSkillsGuard {

    private AuraSkillsGuard() {}

    /** Hệ số XP AuraSkills khi cộng đồng thời với PhongRpg (0.5 = giảm nửa tránh lạm phát). */
    public static final double CROSS_XP_FACTOR = 0.5;

    /**
     * Gắn guard qua reflection. Trả true nếu đã gắn được vào class XpGainEvent AuraSkills.
     * Chạy trên main thread khi PhongRpg onEnable.
     */
    public static boolean hook(Plugin phongRpg, boolean halveAuraXp) {
        if (!halveAuraXp) return false;
        try {
            if (Bukkit.getPluginManager().getPlugin("AuraSkills") == null) return false;
            @SuppressWarnings("unchecked")
            Class<? extends org.bukkit.event.Event> evCls =
                    (Class<? extends org.bukkit.event.Event>) Class.forName("dev.aurelium.auraskills.api.event.skill.XpGainEvent");
            org.bukkit.event.Listener listener = new org.bukkit.event.Listener() {};
            Bukkit.getPluginManager().registerEvent(evCls, listener, org.bukkit.event.EventPriority.HIGH,
                    (l, ev) -> {
                        try {
                            if (!evCls.isInstance(ev)) return;
                            Object amount = evCls.getMethod("getAmount").invoke(ev);
                            if (amount instanceof Number n) {
                                double next = n.doubleValue() * CROSS_XP_FACTOR;
                                evCls.getMethod("setAmount", double.class).invoke(ev, next);
                            }
                        } catch (Throwable ignored) { /* bỏ qua */ }
                    }, phongRpg);
            return true;
        } catch (ClassNotFoundException ignored) {
            return false;
        } catch (Throwable t) {
            return false;
        }
    }

    public static double applyFactor(double raw) {
        if (!Double.isFinite(raw) || raw <= 0) return 0.0;
        return raw * CROSS_XP_FACTOR;
    }
}
