package vn.tntd.skills;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Hồi quy IDEA-0441..0480 + ĐẠI TU 100 ĐIỂM: SSOT content/heroes YAML khớp 30 tướng × 4 chiêu + cân bằng DPS ≤ 1.5× trung vị. */
class HeroBalanceMathTest {

    private static String ssotYaml() throws Exception {
        Path base = Path.of("").toAbsolutePath();
        for (int i = 0; i < 6 && base != null; i++) {
            Path p = base.resolve("content/heroes/tntd_heroes.yml");
            if (Files.isRegularFile(p)) return Files.readString(p, StandardCharsets.UTF_8);
            base = base.getParent();
        }
        fail("không tìm thấy content/heroes/tntd_heroes.yml từ " + Path.of("").toAbsolutePath());
        return "";
    }

    @Test
    void ssotHasTenHeroesFortySkillsMatchingCatalog() throws Exception {
        List<HeroBalanceMath.HeroDef> heroes = HeroBalanceMath.parse(ssotYaml());
        assertEquals(30, heroes.size(), "30 tướng");
        int total = 0;
        for (HeroBalanceMath.HeroDef h : heroes) {
            assertEquals(4, h.skills.size(), "4 chiêu: " + h.name);
            assertFalse(h.role.isBlank(), "có role: " + h.name);
            for (SkillCatalog.Skill sc : SkillCatalog.skillsOf(h.name)) {
                assertTrue(h.skills.stream().anyMatch(sd -> sd.id.equals(sc.id)), "SSOT thiếu chiêu " + sc.id + " của " + h.name);
            }
            total += h.skills.size();
        }
        assertEquals(120, total);
    }

    @Test
    void dpsVarianceWithinOnePointFiveTimesRoleMedian() throws Exception {
        List<HeroBalanceMath.HeroDef> heroes = HeroBalanceMath.parse(ssotYaml());
        List<String> bad = HeroBalanceMath.varianceViolations(heroes);
        assertTrue(bad.isEmpty(), "Vi phạm cân bằng DPS: " + bad);
    }

    @Test
    void manaPerSecAndMedianWork() {
        double[] v = {1, 2, 3, 4};
        assertEquals(2.5, HeroBalanceMath.median(v), 1e-9);
        assertEquals(3.0, HeroBalanceMath.median(new double[]{5, 1, 3}), 1e-9);
        assertEquals(0.0, HeroBalanceMath.median(new double[]{}));
    }
}
