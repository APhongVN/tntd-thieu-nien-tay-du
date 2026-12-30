package vn.tntd.rpg;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Đọc file JSON cũ của TntdRpgBridge (chỉ đọc, không sửa) để báo cáo dry-run và nhập dữ liệu.
 */
public final class BridgeMigration {

    public static final class Entry {
        public final UUID id;
        public final String hero;
        public final long xp;
        Entry(UUID id, String hero, long xp) {
            this.id = id; this.hero = hero; this.xp = xp;
        }
    }

    public static final class Report {
        public int profileCount;
        public int withXp;
        public long totalXp;
        public final List<Entry> entries = new ArrayList<>();
        public final List<String> errors = new ArrayList<>();

        public String summary() {
            return "profiles=" + profileCount + ", withXp=" + withXp + ", totalXp=" + totalXp;
        }
    }

    private static final Pattern OBJ = Pattern.compile("\\{[^{}]*\\}");
    private static final Pattern ID = Pattern.compile("\"id\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern HERO = Pattern.compile("\"hero\"\\s*:\\s*\"([^\"]*)\"");
    private static final Pattern XP = Pattern.compile("\"xp\"\\s*:\\s*(-?\\d+)");
    private static final Pattern ENTRY = Pattern.compile("\\{\"id\"\\s*:.*?\\}");

    public static Report read(File jsonFile) {
        Report r = new Report();
        if (jsonFile == null || !jsonFile.exists()) {
            r.errors.add("Không tìm thấy file: " + jsonFile);
            return r;
        }
        try {
            String text = new String(Files.readAllBytes(jsonFile.toPath()), StandardCharsets.UTF_8);
            // Bỏ BOM nếu có
            if (!text.isEmpty() && text.charAt(0) == '\uFEFF') text = text.substring(1);
            Matcher om = ENTRY.matcher(text);
            while (om.find()) {
                String obj = om.group();
                Matcher im = ID.matcher(obj);
                if (!im.find()) continue;
                UUID id;
                try { id = UUID.fromString(im.group(1)); }
                catch (IllegalArgumentException ex) { r.errors.add("UUID lỗi: " + im.group(1)); continue; }
                String hero = "";
                Matcher hm = HERO.matcher(obj);
                if (hm.find()) hero = HeroCatalog.normalizeHero(hm.group(1));
                long xp = 0;
                Matcher xm = XP.matcher(obj);
                if (xm.find()) {
                    try { xp = Math.max(0L, Long.parseLong(xm.group(1))); }
                    catch (NumberFormatException ignored) {}
                }
                r.entries.add(new Entry(id, hero, xp));
                r.profileCount++;
                if (xp > 0) r.withXp++;
                r.totalXp += xp;
            }
        } catch (Throwable t) {
            r.errors.add("Lỗi đọc JSON: " + t.getMessage());
        }
        return r;
    }

    /** Kiểm tra tổng đối chiếu; trả về map UUID -> (hero, xp). */
    public static Map<UUID, Entry> byId(Report r) {
        Map<UUID, Entry> map = new LinkedHashMap<>();
        for (Entry e : r.entries) map.put(e.id, e);
        return map;
    }
}
