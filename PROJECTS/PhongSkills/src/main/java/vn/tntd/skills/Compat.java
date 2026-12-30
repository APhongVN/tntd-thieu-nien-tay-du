package vn.tntd.skills;

import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.LivingEntity;

/** Tương thích tên Attribute giữa 1.16.5 (GENERIC_*) và 1.21.11 (MAX_HEALTH...). */
final class Compat {
    private Compat() {}

    static double maxHealth(LivingEntity e) {
        try {
            AttributeInstance inst = attribute(e, "MAX_HEALTH", "GENERIC_MAX_HEALTH");
            if (inst != null) return inst.getValue();
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongSkills/src/main/java/vn/tntd/skills/Compat.java", ignored); }
        return 20.0;
    }

    private static AttributeInstance attribute(LivingEntity e, String modernName, String legacyName) {
        try {
            Attribute a = Attribute.valueOf(modernName);
            return e.getAttribute(a);
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongSkills/src/main/java/vn/tntd/skills/Compat.java", ignored); }
        try {
            Attribute a = Attribute.valueOf(legacyName);
            return e.getAttribute(a);
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongSkills/src/main/java/vn/tntd/skills/Compat.java", ignored); }
        return null;
    }
}
