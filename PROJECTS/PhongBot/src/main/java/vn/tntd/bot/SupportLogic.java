package vn.tntd.bot;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * SupportLogic — bộ luật thuần cho trợ lý theo dõi tiến trình người chơi (ĐẠI TU 100 ĐIỂM §11):
 *  - Chọn gợi ý phù hợp theo trạng thái: chưa chọn tướng, thiếu kỹ năng, đứng ở hub quá lâu,
 *    chưa làm nhiệm vụ, sự kiện đang diễn ra...
 *  - Giới hạn tần suất chống spam (1 gợi ý / chủ đề / cooldown, tổng số gợi ý / cửa sổ).
 *  - Phân tích hành vi bất thường (chat dồn dập, lặp cùng lệnh) thành cảnh báo mềm cho admin,
 *    KHÔNG tự động trừng phạt.
 */
public final class SupportLogic {

    private SupportLogic() {}

    public static final long TOPIC_COOLDOWN_MS = 5 * 60_000L;   // 5 phút / chủ đề
    public static final long WINDOW_MS = 10 * 60_000L;          // 10 phút
    public static final int MAX_HINTS_PER_WINDOW = 3;

    /** Bộ đếm theo người chơi (thuần, dễ test). */
    public static final class Tracker {
        final Map<String, Long> topicLast = new LinkedHashMap<>();
        long windowStart = 0L;
        int windowCount = 0;

        public boolean canSend(String topic, long now) {
            if (topic == null || topic.isEmpty()) return false;
            if (now - windowStart >= WINDOW_MS) { windowStart = now; windowCount = 0; }
            if (windowCount >= MAX_HINTS_PER_WINDOW) return false;
            Long last = topicLast.get(topic);
            return last == null || now - last >= TOPIC_COOLDOWN_MS;
        }

        public void markSent(String topic, long now) {
            if (topic == null) return;
            if (now - windowStart >= WINDOW_MS) { windowStart = now; windowCount = 0; }
            topicLast.put(topic, now);
            windowCount++;
        }
    }

    /** Chọn gợi ý chủ động tốt nhất theo thứ tự ưu tiên; trả rỗng nếu chưa cần gợi ý. */
    public static String pickHint(String hero, int rank, boolean hasAllFourSkills, boolean inHub,
                                  long onlineSeconds, boolean eventActive) {
        if (hero == null || hero.isEmpty()) {
            return onlineSeconds >= 20
                    ? "Bạn chưa chọn tướng — mở /hero (hoặc /heroshop để mua Đầu Tướng) để nhận 4 kỹ năng."
                    : "";
        }
        if (!hasAllFourSkills && onlineSeconds >= 15) {
            return "Bộ 4 kỹ năng của " + hero + " luôn ở ô hotbar 1-4 — nếu thiếu, hệ thống sẽ tự cấp lại (xem /skills).";
        }
        if (eventActive && onlineSeconds >= 5) {
            return "Sự kiện đang diễn ra! Xem /events và tham gia ngay để nhận thưởng.";
        }
        if (inHub && onlineSeconds >= 120) {
            return rank <= 1
                    ? "Bạn đang ở Trung Tâm — mở /warps sang Hoa Quả Sơn và /quests nhận nhiệm vụ để lên tu vi."
                    : "Bạn đang ở Trung Tâm — mở /warps đến cõi phù hợp bậc " + rank + " để farm và làm nhiệm vụ.";
        }
        if (rank <= 1 && onlineSeconds >= 180) {
            return "Chưa nhận XP? Hãy mở /quests, đánh quái ngoài vùng an toàn và dùng /stats xem tiến độ.";
        }
        return "";
    }

    /** Phát hiện chat dồn dập: ≥ 7 tin trong 10 giây. */
    public static boolean isChatSpam(int messagesInWindow, long windowMs) {
        return windowMs <= 10_000L && messagesInWindow >= 7;
    }

    /** Phát hiện lặp lệnh bất thường: cùng một lệnh lặp ≥ 15 lần trong 10 giây. */
    public static boolean isCommandLoop(int sameCommandCount, long windowMs) {
        return windowMs <= 10_000L && sameCommandCount >= 15;
    }

    /** Mô tả cảnh báo mềm (chỉ thông tin nghi ngờ, không kết luận gian lận, không PII). */
    public static String riskAlert(String playerName, String kind, int count, long windowMs) {
        long sec = Math.max(1, windowMs / 1000L);
        return "[Theo dõi] Nghi ngờ " + kind + " từ " + playerName + ": " + count
                + " lần/" + sec + "s (chưa đủ căn cứ xử lý — chỉ ghi log & báo admin kiểm tra).";
    }
}
