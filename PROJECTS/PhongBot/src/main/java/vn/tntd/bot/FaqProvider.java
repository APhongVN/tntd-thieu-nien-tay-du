package vn.tntd.bot;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

/** Fallback FAQ theo từ khóa (hoạt động khi không có AI hoặc AI lỗi). */
public final class FaqProvider {

    public static final class Entry {
        public final List<String> keys;
        public final String answer;
        public Entry(List<String> keys, String answer) { this.keys = keys; this.answer = answer; }
    }

    private final List<Entry> entries;
    private final String fallback;

    public FaqProvider(List<Entry> entries, String fallback) {
        this.entries = entries;
        this.fallback = fallback;
    }

    private static String norm(String s) {
        if (s == null) return "";
        return Normalizer.normalize(s.toLowerCase(Locale.ROOT), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }

    /** Có ít nhất 1 mục FAQ khớp câu hỏi hay không (tránh trả fallback "chưa hiểu" trùng lặp). */
    public boolean matches(String question) {
        String q = norm(question);
        if (q.isEmpty()) return false;
        for (Entry e : entries) {
            for (String k : e.keys) {
                if (!k.isEmpty() && q.contains(norm(k))) return true;
            }
        }
        return false;
    }

    public String answer(String question) {
        String q = norm(question);
        for (Entry e : entries) {
            for (String k : e.keys) {
                if (q.contains(norm(k))) return e.answer;
            }
        }
        return fallback;
    }
}
