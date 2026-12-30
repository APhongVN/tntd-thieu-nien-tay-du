package vn.tntd.rpg;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import vn.aphongvn.phong.api.event.PhongXpGainEvent;

/**
 * Bộ nghe XP của PhongGuard (Module 8) — placeholder: chưa giảm XP vì PhongGuard 2.0 chưa xây.
 * PhongRpg luôn bắn PhongXpGainEvent nên module 8 chỉ cần đăng ký listener để giảm amount.
 */
public final class XpEventHook {
    private XpEventHook() {}

    /** Bắn PhongXpGainEvent và trả về lượng XP còn hiệu lực (0 nếu bị listener hủy) — IDEA-0050. */
    public static int fire(Player p, int amount, String source) {
        PhongXpGainEvent ev = new PhongXpGainEvent(p, amount, source);
        Bukkit.getPluginManager().callEvent(ev);
        return ev.isCancelled() ? 0 : ev.getAmount();
    }
}
