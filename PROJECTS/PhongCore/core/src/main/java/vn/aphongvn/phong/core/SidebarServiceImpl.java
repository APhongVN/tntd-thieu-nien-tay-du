package vn.aphongvn.phong.core;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.ScoreboardManager;
import vn.aphongvn.phong.api.PlatformAdapter;
import vn.aphongvn.phong.api.SidebarService;
import vn.aphongvn.phong.api.TextStyle;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Sidebar có mục: các module đóng góp section; chỉ cập nhật dòng nào đổi, mỗi 20 ticks.
 * Không dùng vòng lặp mỗi tick trên mọi người chơi.
 */
public final class SidebarServiceImpl implements SidebarService {

    private static final int HARD_MAX_LINES = 13; // P44: 11 dòng theo mẫu PLAYER + SERVER

    private int maxLines() {
        int cfg = 12;
        try { cfg = plugin.getConfig().getInt("scoreboard.max-lines", HARD_MAX_LINES); } catch (Throwable ignored) { /* default 12 */ }
        return Math.max(4, Math.min(HARD_MAX_LINES, cfg));
    }

    private final PhongCore plugin;
    private final PlatformAdapter adapter;
    private final Map<String, Section> sections = new ConcurrentHashMap<>();
    // Cache dòng đã vẽ theo từng người chơi để chỉ cập nhật dòng thay đổi
    private final Map<UUID, Map<Integer, String>> lastLines = new ConcurrentHashMap<>();
    private final Map<UUID, Scoreboard> boards = new ConcurrentHashMap<>();
    private final Map<UUID, Boolean> pending = new ConcurrentHashMap<>();

    public SidebarServiceImpl(PhongCore plugin, PlatformAdapter adapter) {
        this.plugin = plugin;
        this.adapter = adapter;
    }

    @Override
    public void registerSection(Section section) {
        if (section != null && section.id() != null) sections.put(section.id(), section);
    }

    @Override
    public void unregisterSection(String id) {
        sections.remove(id);
    }

    @Override
    public void refresh(Player player) {
        if (player == null) return;
        pending.put(player.getUniqueId(), Boolean.TRUE);
    }

    @Override
    public void refreshAll() {
        for (Player p : Bukkit.getOnlinePlayers()) pending.put(p.getUniqueId(), Boolean.TRUE);
    }

    public void removePlayer(UUID uuid) {
        lastLines.remove(uuid);
        boards.remove(uuid);
        pending.remove(uuid);
    }

    /** Gọi bởi tác vụ mỗi 20 ticks: chỉ vẽ người chơi đánh dấu refresh (hoặc chưa có board). */
    public void tick() {
        if (!plugin.getConfig().getBoolean("scoreboard.enabled", true)) return;
        for (Player p : Bukkit.getOnlinePlayers()) {
            UUID id = p.getUniqueId();
            boolean enabled = true;
            try { if (plugin.settingsService() != null) enabled = plugin.settingsService().isEnabled(id, "scoreboard"); } catch (Throwable ignored) { }
            if (!enabled) {
                Scoreboard b = boards.remove(id);
                lastLines.remove(id);
                pending.remove(id);
                if (b != null && Bukkit.getScoreboardManager() != null) {
                    try { p.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard()); } catch (Throwable ignored) { }
                }
                continue;
            }
            if (!pending.containsKey(id) && boards.containsKey(id)) continue;
            pending.remove(id);
            try {
                render(p);
            } catch (Throwable t) {
                plugin.getLogger().fine("Lỗi vẽ sidebar: " + t);
            }
        }
    }

    private void render(Player p) {
        UUID id = p.getUniqueId();
        ScoreboardManager sm = Bukkit.getScoreboardManager();
        if (sm == null) return;
        Scoreboard board = boards.get(id);
        if (board == null || p.getScoreboard() != board) {
            board = sm.getNewScoreboard();
            boards.put(id, board);
            lastLines.remove(id);
            p.setScoreboard(board);
        }
        Objective obj = board.getObjective("tntd");
        String titleStr = TextStyle.gradientHex(TextStyle.smallCapsVi("Thiếu Niên Tây Du"), "#38BDF8", "#FFFFFF", true);
        if (obj == null) {
            obj = board.registerNewObjective("tntd", "dummy", TextStyle.legacyAllowBold(titleStr));
            obj.setDisplaySlot(DisplaySlot.SIDEBAR);
        } else {
            try { obj.displayName(TextStyle.legacyAllowBold(titleStr)); } catch (Throwable ignored) { }
        }
        blankNumbers(obj);

        List<String> content = buildLines(p);
        // Đưa toàn bộ dòng thành entry ổn định line-N theo score giảm dần.
        int ml = maxLines(); int total = Math.min(ml, content.size());
        Map<Integer, String> prev = lastLines.computeIfAbsent(id, k -> new HashMap<>());
        for (int i = 0; i < total; i++) {
            int score = total - i;
            String text = content.get(i);
            if (text.equals(prev.get(score))) continue;
            prev.put(score, text);
            adapter.setScoreLine(obj, "line-" + score, score, TextStyle.legacyAllowBold(text));
            try { blankScoreNumber(obj, "line-" + score); } catch (Throwable ignored) { }
        }
        // Xóa dòng thừa nếu rút ngắn
        for (Integer oldScore : new ArrayList<>(prev.keySet())) {
            if (oldScore > total) {
                prev.remove(oldScore);
                board.resetScores("line-" + oldScore);
            }
        }
    }

    private List<String> buildLines(Player p) {
        List<String> out = new ArrayList<>();
        List<Section> ordered = new ArrayList<>(sections.values());
        ordered.sort(Comparator.comparingInt(Section::order));
        boolean showTitles = false;
        try { showTitles = plugin.getConfig().getBoolean("scoreboard.show-section-titles", false); } catch (Throwable ignored) { }
        for (Section s : ordered) {
            if (showTitles) {
                String titleKey = "player".equals(s.id()) ? "sidebar.player-section"
                        : ("world".equals(s.id()) ? "sidebar.server-section" : "");
                String title = null;
                if (!titleKey.isEmpty() && plugin.messages() != null) {
                    String raw = plugin.messages().raw(titleKey);
                    if (raw != null && !raw.isBlank()) title = raw;
                }
                if (title == null) title = s.title();
                if (out.size() < maxLines()) out.add("§6▸ " + title);
            }
            List<String> lines = s.lines(p);
            if (lines != null) {
                for (String l : lines) {
                    if (out.size() >= maxLines()) break;
                    if (l == null || l.isBlank()) continue;
                    out.add(l);
                }
            }
            if (out.size() >= maxLines()) break;
        }
        return out;
    }

    /** Ẩn cột số thứ tự (1,2,3...) bên phải sidebar trên Paper 1.20.5+ bằng NumberFormat.blank() cả trên Objective lẫn từng Score. */
    private static void blankNumbers(Objective obj) {
        if (obj == null) return;
        try {
            Class<?> nfCls = Class.forName("io.papermc.paper.scoreboard.numbers.NumberFormat");
            Object blank = nfCls.getMethod("blank").invoke(null);
            obj.getClass().getMethod("numberFormat", nfCls).invoke(obj, blank);
        } catch (Throwable ignored) { /* API cũ không hỗ trợ */ }
    }

    private static void blankScoreNumber(Objective obj, String entry) {
        if (obj == null || entry == null) return;
        try {
            Class<?> nfCls = Class.forName("io.papermc.paper.scoreboard.numbers.NumberFormat");
            Object blank = nfCls.getMethod("blank").invoke(null);
            Object sc = obj.getScore(entry);
            sc.getClass().getMethod("numberFormat", nfCls).invoke(sc, blank);
        } catch (Throwable ignored) { }
    }
}
