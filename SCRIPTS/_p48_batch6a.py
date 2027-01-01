# -*- coding: utf-8 -*-
"""P48 batch6a: wire SectService buffs into XP, damage, enhance cost."""
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

# 1. RpgService.applyXpMultipliers: sect xpMultiplier
p = 'PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/RpgService.java'
s = io.open(p, encoding='utf-8').read()
if 'sectXpMultiplier' not in s and 'sects().xpMultiplier' not in s:
    old = '''        try {
            var skills = Bukkit.getPluginManager().getPlugin("PhongSkills");
            if (skills != null) {
                Object v = skills.getClass().getMethod("allyXpBonusFor", Player.class).invoke(skills, p);
                if (v instanceof Number) mult *= (1.0 + ((Number) v).doubleValue());
            }
        } catch (Throwable ignored) { }
        return (int) Math.max(1L, Math.round(rawAmount * mult));'''
    new = '''        try {
            var skills = Bukkit.getPluginManager().getPlugin("PhongSkills");
            if (skills != null) {
                Object v = skills.getClass().getMethod("allyXpBonusFor", Player.class).invoke(skills, p);
                if (v instanceof Number) mult *= (1.0 + ((Number) v).doubleValue());
            }
        } catch (Throwable ignored) { }
        try {
            if (plugin != null && plugin.core() != null && plugin.core().sects() != null) {
                mult *= plugin.core().sects().xpMultiplier(p);
            }
        } catch (Throwable ignored) { }
        return (int) Math.max(1L, Math.round(rawAmount * mult));'''
    if old in s:
        s = s.replace(old, new, 1)
        io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
        print('RpgService sect xp wired')
    else:
        print('RpgService anchor missing')
else:
    print('RpgService already')

# 2. PassiveService.onAttack: sect bossDamageMultiplier (vs Monster) + pvpDamageMultiplier (vs Player)
p2 = 'PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/PassiveService.java'
s2 = io.open(p2, encoding='utf-8').read()
if 'sects()' not in s2:
    old2 = '''        if (hero.equals("Hạo Thiên Khuyển") && e.getEntity() instanceof org.bukkit.entity.Monster) {
            double bonus = plugin.getConfig().getDouble("passives.hao-thien-khuyen.monster-bonus", 0.08);
            e.setDamage(e.getDamage() * (1.0 + bonus));
        }
    }'''
    new2 = '''        if (hero.equals("Hạo Thiên Khuyển") && e.getEntity() instanceof org.bukkit.entity.Monster) {
            double bonus = plugin.getConfig().getDouble("passives.hao-thien-khuyen.monster-bonus", 0.08);
            e.setDamage(e.getDamage() * (1.0 + bonus));
        }
        try {
            if (plugin.core() != null && plugin.core().sects() != null) {
                if (e.getEntity() instanceof org.bukkit.entity.Player) {
                    e.setDamage(e.getDamage() * plugin.core().sects().pvpDamageMultiplier(attacker));
                } else if (e.getEntity() instanceof org.bukkit.entity.Monster || e.getEntity() instanceof org.bukkit.entity.Boss) {
                    e.setDamage(e.getDamage() * plugin.core().sects().bossDamageMultiplier(attacker));
                }
            }
        } catch (Throwable ignored) { }
    }'''
    if old2 in s2:
        s2 = s2.replace(old2, new2, 1)
        io.open(p2, 'w', encoding='utf-8', newline='\n').write(s2)
        print('PassiveService sect dmg wired')
    else:
        print('PassiveService anchor missing')
else:
    print('PassiveService already')

# 3. CraftService enhance cost: sect feeDiscount
p3 = 'PROJECTS/PhongCraft/src/main/java/vn/tntd/craft/CraftService.java'
s3 = io.open(p3, encoding='utf-8').read()
if 'sects()' not in s3:
    old3 = '''            int cost = EnhanceMath.cost(level);'''
    new3 = '''            int cost = EnhanceMath.cost(level);
            try {
                if (core != null && core.sects() != null) {
                    cost = (int) Math.max(1L, Math.round(cost * core.sects().feeDiscount(p)));
                }
            } catch (Throwable ignored) { }'''
    if old3 in s3:
        s3 = s3.replace(old3, new3, 1)
        io.open(p3, 'w', encoding='utf-8', newline='\n').write(s3)
        print('CraftService sect fee wired')
    else:
        print('CraftService anchor missing')
else:
    print('CraftService already')
print('DONE')
