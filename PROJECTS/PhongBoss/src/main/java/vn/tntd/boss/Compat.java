package vn.tntd.boss;

import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.LivingEntity;

/** Tương thích tên Attribute 1.16.5 (GENERIC_MAX_HEALTH) và 1.21.11 (MAX_HEALTH). */
final class Compat {
    private Compat() {}

    static AttributeInstance healthAttribute(LivingEntity e) {
        try { return e.getAttribute(Attribute.valueOf("MAX_HEALTH")); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongBoss/src/main/java/vn/tntd/boss/Compat.java", ignored); }
        try { return e.getAttribute(Attribute.valueOf("GENERIC_MAX_HEALTH")); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongBoss/src/main/java/vn/tntd/boss/Compat.java", ignored); }
        return null;
    }

    static double maxHealth(LivingEntity e) {
        try {
            AttributeInstance inst = healthAttribute(e);
            if (inst != null) return inst.getValue();
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongBoss/src/main/java/vn/tntd/boss/Compat.java", ignored); }
        return 20.0;
    }
}
