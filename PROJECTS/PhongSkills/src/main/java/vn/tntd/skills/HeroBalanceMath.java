package vn.tntd.skills;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * HeroBalanceMath — kiểm cân bằng DPS/Mana/CD giữa 4 vai trò (IDEA-0441..0480).
 * Số liệu nhập từ nguồn SSOT `content/heroes/tntd_heroes.yml` (10 tướng × 4 chiêu).
 * Bất biến: không tướng nào vượt quá 1.5× trung vị cùng vai trò (DPS score = tổng dmg / cd × 100).
 */
public final class HeroBalanceMath {

    public static final class SkillDef {
        public final String id; public final String label;
        public final int cd; public final int mana; public final double dmg;
        public SkillDef(String id, String label, int cd, int mana, double dmg) {
            this.id = id; this.label = label; this.cd = cd; this.mana = mana; this.dmg = dmg;
        }
    }

    public static final class HeroDef {
        public final String name; public final String role; public final List<SkillDef> skills = new ArrayList<>();
        public HeroDef(String name, String role) { this.name = name; this.role = role; }
    }

    private HeroBalanceMath() {}

    /** Điểm DPS thô của 1 tướng: Σ(dmg × 100 / cd) trên tất cả chiêu có dmg > 0. */
    public static double dpsScore(HeroDef h) {
        double s = 0;
        for (SkillDef sk : h.skills) {
            if (sk.dmg > 0 && sk.cd > 0) s += sk.dmg * 100.0 / sk.cd;
        }
        return s;
    }

    /** Điểm Mana áp lực: Σ(mana / cd) — càng cao càng tốn mana mỗi giây. */
    public static double manaPerSec(HeroDef h) {
        double s = 0;
        for (SkillDef sk : h.skills) {
            if (sk.cd > 0) s += (double) sk.mana / sk.cd;
        }
        return s;
    }

    public static double median(double[] values) {
        if (values == null || values.length == 0) return 0;
        double[] s = values.clone();
        java.util.Arrays.sort(s);
        int n = s.length;
        return (n % 2 == 1) ? s[n / 2] : (s[n / 2 - 1] + s[n / 2]) / 2.0;
    }

    /**
     * Kiểm tra mỗi tướng không vượt > 1.5× trung vị cùng vai trò và không thấp hơn trung vị/1.5.
     * @return danh sách vi phạm (rỗng = đạt)
     */
    public static List<String> varianceViolations(List<HeroDef> heroes) {
        List<String> out = new ArrayList<>();
        Map<String, List<HeroDef>> byRole = new LinkedHashMap<>();
        for (HeroDef h : heroes) byRole.computeIfAbsent(h.role, k -> new ArrayList<>()).add(h);
        for (Map.Entry<String, List<HeroDef>> en : byRole.entrySet()) {
            double[] scores = new double[en.getValue().size()];
            for (int i = 0; i < scores.length; i++) scores[i] = dpsScore(en.getValue().get(i));
            double med = median(scores);
            for (int i = 0; i < scores.length; i++) {
                double ratio = med <= 0 ? 1.0 : scores[i] / med;
                if (ratio > 1.5 || ratio < 1.0 / 1.5) {
                    out.add(en.getKey() + ":" + en.getValue().get(i).name + " score=" + scores[i] + " median=" + med + " ratio=" + ratio);
                }
            }
        }
        return out;
    }

    /** Parse tối giản YAML SSOT `content/heroes/tntd_heroes.yml` (10 tướng, 40 chiêu). */
    public static List<HeroDef> parse(String yaml) {
        List<HeroDef> list = new ArrayList<>();
        HeroDef cur = null;
        for (String raw : yaml.split("\n")) {
            String l = raw.trim();
            if (l.startsWith("- name:")) {
                cur = new HeroDef(unquote(l.substring(7)), "");
                list.add(cur);
            } else if (cur != null && l.startsWith("role:")) {
                cur = new HeroDef(cur.name, unquote(l.substring(5)).trim());
                list.set(list.size() - 1, cur);
            } else if (cur != null && l.startsWith("- {id:")) {
                String id = extract(l, "id");
                String label = extract(l, "label");
                int cd = Integer.parseInt(extract(l, "cd"));
                int mana = Integer.parseInt(extract(l, "mana"));
                double dmg = Double.parseDouble(extract(l, "dmg"));
                cur.skills.add(new SkillDef(id, label, cd, mana, dmg));
            }
        }
        return list;
    }

    private static String unquote(String s) { return s.replace("\"", "").trim(); }

    private static String extract(String line, String key) {
        int i = line.indexOf(key + ":");
        if (i < 0) return "";
        int start = i + key.length() + 1;
        while (start < line.length() && line.charAt(start) == ' ') start++;
        int end = start;
        if (end < line.length() && (line.charAt(end) == '"' || line.charAt(end) == '\'')) {
            char q = line.charAt(end++);
            while (end < line.length() && line.charAt(end) != q) end++;
        } else {
            while (end < line.length() && line.charAt(end) != ',' && line.charAt(end) != '}') end++;
        }
        return unquote(line.substring(start, end)).trim();
    }
}
