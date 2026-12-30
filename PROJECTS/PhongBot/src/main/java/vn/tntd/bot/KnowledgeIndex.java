package vn.tntd.bot;

import vn.aphongvn.phong.api.Diag;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * KnowledgeIndex — chỉ mục tri thức BM25 tối giản offline từ `kb_generated.jsonl` (IDEA-0873, 0851).
 * Không phụ thuộc thư viện ngoài. Mỗi dòng JSON có dạng {"source":..,"line":..,"text":..}.
 * Trả về các đoạn liên quan nhất để nhồi ngữ cảnh có giới hạn (ContextBudgeter).
 */
public final class KnowledgeIndex {

    public static final class Doc {
        public final String source;
        public final String text;
        public Doc(String source, String text) { this.source = source; this.text = text; }
    }

    private final List<Doc> docs = new ArrayList<>();
    private final List<List<String>> tokens = new ArrayList<>();
    private final Map<String, Integer> df = new LinkedHashMap<>();
    private int totalTokens = 0;

    public KnowledgeIndex() {}

    public int size() { return docs.size(); }

    /** Nạp từ file JSONL (an toàn: nếu thiếu file → chỉ mục rỗng, bot dùng FAQ). */
    public int loadFromJsonl(File file) {
        docs.clear(); tokens.clear(); df.clear(); totalTokens = 0;
        if (file == null || !file.isFile()) return 0;
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            AtomicInteger count = new AtomicInteger();
            while ((line = br.readLine()) != null) {
                if (line.isBlank() || count.getAndIncrement() > 5000) continue;
                String source = extractJson(line, "source");
                String text = extractJson(line, "text");
                if (text == null || text.isBlank()) continue;
                if (text.length() > 600) text = text.substring(0, 600);
                addDoc(new Doc(source == null ? "kb" : source, text));
            }
        } catch (Throwable t) {
            Diag.warn("KnowledgeIndex.loadFromJsonl", t);
        }
        return docs.size();
    }

    public void addDoc(Doc d) {
        docs.add(d);
        List<String> toks = tokenize(d.text);
        tokens.add(toks);
        totalTokens += toks.size();
        Collections.sort(toks);
        for (int i = 0; i < toks.size(); i++) {
            if (i > 0 && toks.get(i).equals(toks.get(i - 1))) continue;
            df.merge(toks.get(i), 1, Integer::sum);
        }
    }

    public static List<String> tokenize(String s) {
        List<String> out = new ArrayList<>();
        if (s == null) return out;
        String norm = java.text.Normalizer.normalize(s.toLowerCase(Locale.ROOT), java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        for (String w : norm.split("[^a-z0-9_]+")) {
            if (w.length() >= 2) out.add(w);
        }
        return out;
    }

    /** Điểm BM25 (k1=1.2, b=0.75) của 1 tài liệu với câu truy vấn. */
    public double bm25(String query, int docIndex) {
        if (docIndex < 0 || docIndex >= docs.size()) return 0.0;
        List<String> q = tokenize(query);
        if (q.isEmpty()) return 0.0;
        List<String> d = new ArrayList<>(tokens.get(docIndex));
        if (d.isEmpty()) return 0.0;
        int N = Math.max(1, docs.size());
        double avgdl = Math.max(1.0, totalTokens / (double) N);
        double k1 = 1.2, b = 0.75;
        double score = 0.0;
        for (String term : q) {
            int tf = 0;
            for (String t : d) if (t.equals(term)) tf++;
            if (tf == 0) continue;
            int dfi = df.getOrDefault(term, 0);
            double idf = Math.log(1.0 + (N - dfi + 0.5) / (dfi + 0.5));
            score += idf * (tf * (k1 + 1.0)) / (tf + k1 * (1.0 - b + b * d.size() / avgdl));
        }
        return score;
    }

    /** Trả về tối đa topK đoạn liên quan nhất (chỉ đoạn có điểm > 0), sắp giảm dần. */
    public List<Doc> search(String query, int topK) {
        if (docs.isEmpty() || query == null || query.isBlank() || topK <= 0) return List.of();
        List<int[]> idx = new ArrayList<>();
        for (int i = 0; i < docs.size(); i++) idx.add(new int[]{i});
        List<Map.Entry<Integer, Double>> scored = new ArrayList<>();
        for (int i = 0; i < docs.size(); i++) {
            double s = bm25(query, i);
            if (s > 0.0) scored.add(Map.entry(i, s));
        }
        scored.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
        List<Doc> out = new ArrayList<>();
        for (int i = 0; i < Math.min(topK, scored.size()); i++) out.add(docs.get(scored.get(i).getKey()));
        return out;
    }

    /** Ghép top-K tài liệu thành 1 khối ngữ cảnh ràng buộc bởi maxChars (ContextBudgeter). */
    public String contextFor(String query, int topK, int maxChars) {
        StringBuilder sb = new StringBuilder();
        for (Doc d : search(query, topK)) {
            String chunk = "- (" + d.source + ") " + d.text + "\n";
            if (sb.length() + chunk.length() > maxChars) {
                int room = Math.max(0, maxChars - sb.length());
                if (room > 17) sb.append(chunk, 0, room);
                break;
            }
            sb.append(chunk);
        }
        return sb.toString().trim();
    }

    /** Trích giá trị chuỗi từ dòng JSON đơn giản (không cần parser nặng). */
    static String extractJson(String line, String key) {
        String needle = "\"" + key + "\"";
        int k = line.indexOf(needle);
        if (k < 0) return null;
        int colon = line.indexOf(':', k + needle.length());
        if (colon < 0) return null;
        int q1 = line.indexOf('"', colon + 1);
        if (q1 < 0) return null;
        StringBuilder sb = new StringBuilder();
        for (int i = q1 + 1; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '\\' && i + 1 < line.length()) {
                char n = line.charAt(++i);
                switch (n) {
                    case 'n': sb.append('\n'); break;
                    case 't': sb.append('\t'); break;
                    case '"': sb.append('"'); break;
                    case '\\': sb.append('\\'); break;
                    default: sb.append(n);
                }
            } else if (c == '"') {
                break;
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
