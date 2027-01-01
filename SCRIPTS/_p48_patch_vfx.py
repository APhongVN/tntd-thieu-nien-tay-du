# -*- coding: utf-8 -*-
"""P48 M5-04/05: stronger VFX — distinct hero-group ultimates, wider radius, denser particles."""
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

p = 'PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/VfxService.java'
s = io.open(p, encoding='utf-8').read()

# 1. Budget: raise per-cast cap 220 -> 320 for richer effects (still bounded per tick server)
s = s.replace('private static final int MAX_PARTICLES_PER_CAST = 220;',
              'private static final int MAX_PARTICLES_PER_CAST = 320;')

# 2. Replace playImpactRing body with enhanced version + hero-specific ultimates
start = s.index('    private void playImpactRing(Player caster, SkillSpecs.Spec spec, Location target, int rgb, Budget b) {')
end = s.index('    private void playFloatingFeedback(', start)
new_ring = '''    private void playImpactRing(Player caster, SkillSpecs.Spec spec, Location target, int rgb, Budget b) {
        Location t = target.clone().add(0, 0.25, 0);
        boolean ult = spec.ult;
        // P48: bán kính rộng hơn + mật độ hạt dày hơn rõ rệt
        int outerPts = ult ? 48 : 32;
        double outerR = ult ? 6.0 : 3.6;
        int innerPts = ult ? 30 : 20;
        String elemExtra = accentParticleForHero(spec.hero);
        // 3 lớp sóng đồng tâm: đỏ son (rgb) + vàng nhạt (CRIT) + lớp ngoài END_ROD
        for (int i = 0; i < outerPts; i++) {
            double a = Math.PI * 2 * i / outerPts;
            Location pt = t.clone().add(Math.cos(a) * outerR, 0, Math.sin(a) * outerR);
            emitOne(pt, rgb, 0, b, elemExtra, 0.85);
        }
        for (int i = 0; i < innerPts; i++) {
            double a = -Math.PI * 2 * i / innerPts + 0.3;
            Location pt = t.clone().add(Math.cos(a) * outerR * 0.58, 0.3, Math.sin(a) * outerR * 0.58);
            emitOne(pt, rgb, 0, b, "CRIT", 0.7);
        }
        for (int i = 0; i < innerPts; i++) {
            double a = Math.PI * 2 * i / innerPts + 0.8;
            Location pt = t.clone().add(Math.cos(a) * outerR * 0.28, 0.55, Math.sin(a) * outerR * 0.28);
            emitOne(pt, 0xFFFFFF, 0, b, "END_ROD", 0.45);
        }
        // P48: Tuyệt kỹ theo từng nhóm tướng (không còn mọi tướng đều sét đánh)
        if (ult) {
            playHeroUltSignature(caster, spec, t, rgb, outerR, b);
        } else if (spec.slot == 3) {
            try { target.getWorld().strikeLightningEffect(t); } catch (Throwable ignored) { }
        }
        risingSpiralPillar(t, rgb, elemExtra, ult ? 3.2 : 2.0, ult ? 8.0 : 4.2, ult ? 3 : 2, b);
        emit(t.clone().add(0, 0.8, 0), "FLASH", ult ? 6 : 2, rgb, 0.0, 0.0, b);
        emit(t.clone().add(0, 0.5, 0), elemExtra, ult ? 26 : 12, rgb, 1.5, 0.09, b);
        scatter(t, ult ? 6.8 : 4.0, ult ? 32 : 16, "CRIT", rgb, b);
        // 3 đợt sóng mở rộng dần theo thời gian
        final Location waveLoc = t.clone();
        final int waveRgb = rgb;
        final boolean waveUlt = ult;
        final String waveExtra = elemExtra;
        Budget waveBudget = new Budget(Math.min(48, Math.max(16, b.particles)), 0, 0);
        defer(4, () -> {
            int n = waveUlt ? 32 : 20;
            double r = waveUlt ? 7.2 : 4.6;
            for (int i = 0; i < n; i++) {
                double a = Math.PI * 2 * i / n;
                Location pt = waveLoc.clone().add(Math.cos(a) * r, 0.15, Math.sin(a) * r);
                emit(pt, waveExtra, 1, waveRgb, 0.05, 0.02, waveBudget);
            }
        });
        Budget wave3 = new Budget(36, 0, 0);
        defer(9, () -> {
            int n = waveUlt ? 36 : 22;
            double r = waveUlt ? 8.6 : 5.4;
            for (int i = 0; i < n; i++) {
                double a = Math.PI * 2 * i / n + 0.4;
                Location pt = waveLoc.clone().add(Math.cos(a) * r, 0.4, Math.sin(a) * r);
                emit(pt, "DUST", 1, waveRgb, 0, 0, wave3);
            }
        });
        // Âm thanh va chạm + hitstop cho Ult
        try {
            adapter.playSound(caster, spec.impactSound, ult ? 1.0f : 0.85f, ult ? 1.35f : 1.15f + spec.slot * 0.05f);
            caster.playSound(caster.getLocation(), "tntd.skill.impact", ult ? 1.0f : 0.85f, 1.0f);
            if (ult) {
                adapter.playSound(caster, "BLOCK_ANVIL_LAND", 0.45f, 0.8f);
                adapter.playSound(caster, "ENTITY_ENDER_DRAGON_GROWL", 0.35f, 1.3f);
                caster.playSound(caster.getLocation(), "tntd.skill.ult", 1.0f, 1.0f);
                try { caster.setVelocity(caster.getVelocity().multiply(0.15)); } catch (Throwable ignored) { }
            } else if (spec.heal) {
                caster.playSound(caster.getLocation(), "tntd.skill.heal", 0.9f, 1.0f);
            } else if (spec.dash) {
                caster.playSound(caster.getLocation(), "tntd.skill.dash", 0.9f, 1.0f);
            }
        } catch (Throwable ignored) { }
    }

    /** P48: hiệu ứng Tuyệt Kỹ đặc trưng theo từng nhóm tướng — tránh mọi tướng đều gọi sét đánh. */
    private void playHeroUltSignature(Player caster, SkillSpecs.Spec spec, Location t, int rgb, double outerR, Budget b) {
        String hero = spec.hero == null ? "" : spec.hero;
        World w = t.getWorld();
        if (w == null) return;
        try {
            if (hero.contains("Tôn Ngộ Không") || hero.contains("Lục Nhĩ") || hero.contains("Hạo Thiên")) {
                // Côn Vàng đập đất: 3 tia sét + cột vàng + lắc màn hình
                for (int k = 0; k < 3; k++) {
                    Location lp = t.clone().add((k - 1) * 2.0, 0, (k % 2 == 0 ? 1.2 : -1.2));
                    w.strikeLightningEffect(lp);
                }
                for (int i = 0; i < 40; i++) {
                    double a = Math.PI * 2 * i / 40;
                    emitOne(t.clone().add(Math.cos(a) * outerR * 0.9, 1.2 + (i % 6) * 0.6, Math.sin(a) * outerR * 0.9), 0xFFD700, 0, b, "END_ROD", 0.5);
                }
            } else if (hero.contains("Na Tra") || hero.contains("Hồng Hài Nhi") || hero.contains("Phi Thiên") || hero.contains("Hàng Ma") || hero.contains("Thái Thượng")) {
                // Hỏa Long: vòng lửa + vòi rồng lửa cuộn lên trời
                for (int ring = 0; ring < 4; ring++) {
                    double r = outerR * (0.35 + ring * 0.22);
                    int n = 24;
                    for (int i = 0; i < n; i++) {
                        double a = Math.PI * 2 * i / n + ring * 0.5;
                        emit(t.clone().add(Math.cos(a) * r, 0.5 + ring * 0.8, Math.sin(a) * r), "FLAME", 1, 0xFF6A00, 0.05, 0.03, b);
                    }
                }
                emit(t.clone().add(0, 2.5, 0), "LAVA", 8, 0xFF4500, 0.4, 0.05, b);
            } else if (hero.contains("Phật") || hero.contains("Lai") || hero.contains("Quan Âm") || hero.contains("Đường Tam Tạng") || hero.contains("Địa Tạng") || hero.contains("Dao Trì") || hero.contains("Dương Ngọc Hoàn") || hero.contains("Cửu Thiên")) {
                // Kim Liên: cánh sen + ánh phật quang vòng tròn trên cao
                for (int petal = 0; petal < 8; petal++) {
                    double base = petal * Math.PI / 4;
                    for (int k = 1; k <= 6; k++) {
                        double r = outerR * 0.25 + k * outerR * 0.12;
                        double spread = (k / 6.0) * 0.35;
                        emit(t.clone().add(Math.cos(base) * r, 0.2 + k * 0.25, Math.sin(base) * r), "HEART", 1, 0xFFD700, 0.02, 0.01, b);
                        emit(t.clone().add(Math.cos(base + spread) * r, 0.4 + k * 0.2, Math.sin(base + spread) * r), "END_ROD", 1, 0xFEF3C7, 0.02, 0.01, b);
                    }
                }
                for (int i = 0; i < 36; i++) {
                    double a = Math.PI * 2 * i / 36;
                    emit(t.clone().add(Math.cos(a) * outerR * 0.6, 3.5, Math.sin(a) * outerR * 0.6), "END_ROD", 1, 0xFFD700, 0, 0, b);
                }
            } else if (hero.contains("Long") || hero.includes("Tiểu Bạch") || hero.contains("Bạch Long")) {
                // Thủy Long: xoáy nước + sét xanh
                for (int k = 0; k < 2; k++) w.strikeLightningEffect(t.clone().add((k == 0 ? 1.5 : -1.5), 0, 0));
                for (int i = 0; i < 48; i++) {
                    double a = i * 0.5;
                    double r = outerR * 0.2 + (i / 48.0) * outerR * 0.8;
                    emit(t.clone().add(Math.cos(a) * r, 0.3 + i * 0.09, Math.sin(a) * r), "WATER_SPLASH", 1, 0x38BDF8, 0.05, 0.03, b);
                    emit(t.clone().add(Math.cos(a + 2.1) * r, 0.5 + i * 0.07, Math.sin(a + 2.1) * r), "BUBBLE_POP", 1, 0x7DD3FC, 0.04, 0.02, b);
                }
            } else if (hero.contains("Bạch Cốt") || hero.contains("Diêm La") || hero.contains("Quỷ") || hero.contains("Hắc Bạch") || hero.contains("Thiết Phiến")) {
                // U Minh: linh hồn xoáy + vòng âm khí
                for (int i = 0; i < 40; i++) {
                    double a = i * 0.42;
                    double r = outerR * 0.15 + (i / 40.0) * outerR * 0.75;
                    emit(t.clone().add(Math.cos(a) * r, 0.2 + i * 0.08, Math.sin(a) * r), "SOUL", 1, 0x94A3B8, 0.06, 0.02, b);
                    if (i % 2 == 0) emit(t.clone().add(Math.cos(a + 1.5) * r, 0.4 + i * 0.06, Math.sin(a + 1.5) * r), "SCULK_SOUL", 1, 0x6D28D9, 0.05, 0.01, b);
                }
            } else if (hero.contains("Ưng") || hero.contains("Đại Bằng") || hero.contains("Thái Bạch")) {
                // Phi Ưng: lốc xoáy gió + lông vũ xoay
                for (int i = 0; i < 44; i++) {
                    double a = i * 0.4;
                    double r = outerR * 0.9 * (1 - (i / 60.0));
                    emit(t.clone().add(Math.cos(a) * r, 0.2 + i * 0.08, Math.sin(a) * r), "CLOUD", 1, 0xE0F2FE, 0.04, 0.02, b);
                    if (i % 3 == 0) emit(t.clone().add(Math.cos(a + 1.2) * r, 0.6 + i * 0.06, Math.sin(a + 1.2) * r), "SWEEP_ATTACK", 1, 0x38BDF8, 0, 0, b);
                }
            } else if (hero.contains("Dương Tiễn") || hero.contains("Dương Ngọc Hải") || hero.contains("Ngọc Hoàng") || hero.contains("Vạn Thánh") || hero.contains("Ngưu Ma") || hero.contains("Trư Bát Giới") || hero.contains("Sa Ngộ Tịnh") || hero.contains("Đấu Chiến") || hero.contains("Như Lai")) {
                // Thần Quang: vòng thần lực + 2 sét trời
                for (int k = 0; k < 2; k++) w.strikeLightningEffect(t.clone().add((k == 0 ? 2.0 : -2.0), 0, 1.0));
                for (int i = 0; i < 36; i++) {
                    double a = Math.PI * 2 * i / 36;
                    emitOne(t.clone().add(Math.cos(a) * outerR * 0.85, 1.6, Math.sin(a) * outerR * 0.85), 0xFDE68A, 0, b, "END_ROD", 0.5);
                }
            } else {
                // Mặc định: vòng cầu vồng + sao băng
                for (int i = 0; i < 32; i++) {
                    double a = Math.PI * 2 * i / 32;
                    emit(t.clone().add(Math.cos(a) * outerR, 0.6, Math.sin(a) * outerR), "CRIT", 2, rgb, 0.1, 0.05, b);
                }
            }
        } catch (Throwable ignored) { }
    }

'''
s = s[:start] + new_ring + s[end:]
io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
print('VFX impact ring rewritten')
