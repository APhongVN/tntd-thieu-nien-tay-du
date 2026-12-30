package vn.aphongvn.phong.api;

import java.util.ArrayList;
import java.util.List;

/**
 * ItemLoreBuilder — lớp tương thích cũ, uỷ quyền toàn bộ format/wrap về {@link LoreComposer}
 * để dự án chỉ tồn tại duy nhất 1 chuẩn trình bày lore (≤10 từ/dòng, căn giữa tiêu đề, không separator rác).
 */
@Deprecated
public final class ItemLoreBuilder {

    private int wrapWidth = 38;
    private final String title;
    private final List<String> stats = new ArrayList<>();
    private final List<String> descriptions = new ArrayList<>();
    private final List<String> usages = new ArrayList<>();
    private String footer = "";

    public ItemLoreBuilder(String title) {
        this.title = title == null ? "" : title;
    }

    public ItemLoreBuilder wrapWidth(int w) {
        this.wrapWidth = Math.max(16, Math.min(38, w));
        return this;
    }

    public ItemLoreBuilder stat(String line) {
        if (line != null && !line.isBlank()) stats.add(line);
        return this;
    }

    public ItemLoreBuilder description(String text) {
        if (text != null && !text.isBlank()) {
            descriptions.addAll(LoreComposer.wrapWords(text, LoreComposer.DEFAULT_MAX_WORDS, wrapWidth));
        }
        return this;
    }

    public ItemLoreBuilder usage(String text) {
        if (text != null && !text.isBlank()) {
            usages.addAll(LoreComposer.wrapWords(text, LoreComposer.DEFAULT_MAX_WORDS, wrapWidth));
        }
        return this;
    }

    public ItemLoreBuilder footer(String text) {
        this.footer = text == null ? "" : text;
        return this;
    }

    public List<String> buildLines() {
        List<String> out = new ArrayList<>();
        if (!title.isBlank()) out.add(UiText.colorBlindIndicator("info") + title);
        if (!stats.isEmpty()) {
            out.add(LoreComposer.section("Chỉ Số", "§8", "§6", 28));
            for (String s : stats) {
                out.add(LoreComposer.indent("§7• " + LoreComposer.highlightSemantic(s), 1));
            }
        }
        if (!descriptions.isEmpty()) {
            out.add(LoreComposer.section("Mô Tả", "§8", "§a", 28));
            for (String d : descriptions) {
                out.add(LoreComposer.indent("§7" + LoreComposer.highlightSemantic(d), 1));
            }
        }
        if (!usages.isEmpty()) {
            out.add(LoreComposer.section("Cách Dùng", "§8", "§b", 28));
            for (String u : usages) out.add(LoreComposer.indent("§b" + u, 1));
        }
        if (!footer.isBlank()) {
            out.add(LoreComposer.divider("§8", 26));
            out.add("§8" + footer);
        }
        return out;
    }

    public List<String> descriptions() { return descriptions; }
}
