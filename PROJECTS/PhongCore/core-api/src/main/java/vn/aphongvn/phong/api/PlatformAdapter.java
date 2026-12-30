package vn.aphongvn.phong.api;

import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

/**
 * Lớp trừu tượng nền tảng: được nạp theo phiên bản server qua reflection.
 * Xử lý tên particle/âm thanh/attribute/ItemDisplay đổi giữa các phiên bản.
 */
public interface PlatformAdapter {

    /** Tên adapter ("modern-1.21" hoặc "legacy-1.16"). */
    String name();

    /** Có hỗ trợ ItemDisplay (1.19.4+) hay không. */
    boolean hasItemDisplay();

    /** Mã phiên bản Minecraft đã phát hiện, vd "1.21.11" hoặc "1.16.5". */
    String serverVersion();

    /** Gửi component tới người chơi. */
    void sendMessage(Player player, Component component);

    /** Phát âm thanh an toàn (tự ánh xạ tên cũ/mới). */
    void playSound(Player player, String soundKey, float volume, float pitch);

    /** Bắn hạt hiệu ứng an toàn (tự ánh xạ particle cũ/mới). */
    void spawnParticle(Player player, Location loc, String particleKey, int count, double ox, double oy, double oz, double speed);

    /** Hiển thị title. */
    void sendTitle(Player player, String title, String subtitle, int fadeIn, int stay, int fadeOut);

    /** Đặt tên hiển thị item an toàn với mọi phiên bản. */
    void setItemDisplayName(org.bukkit.inventory.ItemStack item, Component name);

    /** Đặt lore item an toàn, ép bold=false italic=false. */
    void setItemLore(org.bukkit.inventory.ItemStack item, java.util.List<Component> lore);

    /** Lấy tham chiếu Particle cho tên logic. */
    Particle resolveParticle(String key);

    /** Lấy tham chiếu Sound cho tên logic. */
    Sound resolveSound(String key);

    // ---------- Attribute (đổi tên giữa các phiên bản) ----------

    double getMaxHealthBase(LivingEntity entity);

    void setMaxHealthBase(LivingEntity entity, double value);

    /**
     * Gắn modifier có khóa (key) vào thuộc tính; tự gỡ modifier cùng key trước khi gắn
     * để không bao giờ cộng dồn khi relog.
     *
     * @param attribute logical: "max_health", "attack_damage", "movement_speed"
     * @param key       khóa ổn định của modifier (vd "rpg_rank_health")
     * @param amount    giá trị
     * @param operation 0=ADD_NUMBER, 1=ADD_SCALAR, 2=MULTIPLY_SCALAR_1
     */
    void setKeyedAttributeModifier(LivingEntity entity, String attribute, String key, double amount, int operation);

    void removeKeyedAttributeModifier(LivingEntity entity, String attribute, String key);

    /** Gỡ toàn bộ modifier có tiền tố khóa (dọn dẹp khi disable). */
    void clearKeyedAttributeModifiers(LivingEntity entity, String attribute, String prefix);

    // ---------- Sidebar (khác biệt API Score giữa 1.16.5 và 1.21.11) ----------

    /** Gán nội dung dòng score theo Component (Paper 1.21 dùng Score.customName). */
    void setScoreLine(org.bukkit.scoreboard.Objective objective, String entry, int score, Component component);
}
