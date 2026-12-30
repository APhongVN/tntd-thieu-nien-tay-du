package vn.tntd.bot;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ChatLoopGuard — chống bot tự trả lời chính mình / vòng lặp chat (Chặng 7.4).
 * - Bỏ qua tin nhắn có author là bot (author.isBot) hoặc do chính bot gửi.
 * - Bỏ qua tin nhắn bắt đầu bằng tiền tố bot ([TNTD], [BotHelper-TNTD], [BotAdmin-TNTD]).
 * - Giới hạn tối đa 4 tin nhắn / phút / kênh (theo kênh).
 */
public final class ChatLoopGuard {

    public static final int MAX_PER_MINUTE_PER_CHANNEL = 4;
    private static final String[] BOT_PREFIXES = {"[TNTD]", "[BotHelper-TNTD]", "[BotAdmin-TNTD]", "[BOT]"};

    private final ConcurrentHashMap<String, long[]> windows = new ConcurrentHashMap<>();
    private final AtomicInteger droppedBot = new AtomicInteger();
    private final AtomicInteger droppedRate = new AtomicInteger();

    /** Có nên bỏ qua tin nhắn này không (author là bot hoặc nội dung do bot gửi). */
    public boolean shouldIgnoreMessage(boolean authorIsBot, String content) {
        if (authorIsBot) { droppedBot.incrementAndGet(); return true; }
        if (content == null) return true;
        String t = content.trim();
        for (String p : BOT_PREFIXES) {
            if (t.startsWith(p) || t.startsWith("§") && t.contains(p)) { droppedBot.incrementAndGet(); return true; }
        }
        return false;
    }

    /** Kiểm tra + tăng hạn mức trả lời của kênh (4 tin/phút). Trả false nếu vượt. */
    public boolean allowSend(String channelKey, long nowMs) {
        String key = channelKey == null ? "global" : channelKey;
        long[] w = windows.computeIfAbsent(key, k -> new long[]{nowMs, 0});
        synchronized (w) {
            if (nowMs - w[0] > 60_000L) { w[0] = nowMs; w[1] = 0; }
            if (w[1] >= MAX_PER_MINUTE_PER_CHANNEL) { droppedRate.incrementAndGet(); return false; }
            w[1]++;
            return true;
        }
    }

    public int droppedBotCount() { return droppedBot.get(); }
    public int droppedRateCount() { return droppedRate.get(); }

    /** Lọc tiền tố § khỏi nội dung trước khi gửi Discord để không bị hiểu nhầm là tag. */
    public static String plainForDiscord(String text) {
        if (text == null) return "";
        return text.replaceAll("§[0-9a-fk-orA-FK-OR]", "");
    }
}
