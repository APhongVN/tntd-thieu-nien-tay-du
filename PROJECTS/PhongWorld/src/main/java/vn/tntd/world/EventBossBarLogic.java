package vn.tntd.world;

import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * EventBossBarLogic — logic thuần cho BossBar sự kiện (ĐẠI TU 100 ĐIỂM §7):
 *  - Tên sự kiện + thời gian còn lại chính xác + thanh tiến độ (progress).
 *  - Nổi bật (vàng/đỏ) khi còn <= 10 phút; tự dọn khi kết thúc; không trùng lặp.
 *  - Hỗ trợ đếm ngược trước sự kiện (pre-event) nếu sắp diễn ra trong 30 phút.
 */
public final class EventBossBarLogic {

    private EventBossBarLogic() {}

    public static final ZoneId ZONE_VN = ZoneId.of("Asia/Ho_Chi_Minh");
    public static final int DEFAULT_DURATION_MIN = 45;
    public static final int HL_MINUTES = 10;
    public static final int PRE_MINUTES = 30;

    public static final class Snapshot {
        public final String eventId;      // rỗng nếu không có
        public final String label;
        public final String phase;        // ACTIVE | PRE | NONE
        public final long remainingSec;   // còn lại (giây)
        public final float progress;      // 0..1
        public final boolean highlight;   // còn <= 10 phút
        public final String color;        // GREEN / YELLOW / RED / BLUE
        public final String text;         // dòng hiển thị trên BossBar

        public Snapshot(String eventId, String label, String phase, long remainingSec, float progress,
                        boolean highlight, String color, String text) {
            this.eventId = eventId; this.label = label; this.phase = phase;
            this.remainingSec = remainingSec; this.progress = progress;
            this.highlight = highlight; this.color = color; this.text = text;
        }
    }

    private static final Snapshot NONE = new Snapshot("", "", "NONE", 0, 0f, false, "BLUE", "");

    /** Định dạng mm:ss hoặc hh:mm:ss. */
    public static String formatRemaining(long sec) {
        long s = Math.max(0, sec);
        long h = s / 3600, m = (s % 3600) / 60, r = s % 60;
        if (h > 0) return String.format("%d:%02d:%02d", h, m, r);
        return String.format("%02d:%02d", m, r);
    }

    /**
     * Tính trạng thái BossBar tại thời điểm `nowVN` cho danh sách sự kiện mặc định.
     * Sự kiện "đang diễn ra" kể từ giờ bắt đầu và kéo dài `durationMin` phút.
     */
    public static Snapshot compute(EventCalendar.EventDef today, LocalDateTime nowVN, int durationMin) {
        if (today == null || nowVN == null) return NONE;
        int dur = Math.max(5, Math.min(180, durationMin));
        LocalDateTime start = LocalDateTime.of(nowVN.getYear(), nowVN.getMonthValue(), nowVN.getDayOfMonth(),
                Math.max(0, Math.min(23, today.hour)), Math.max(0, Math.min(59, today.minute)));
        // nếu sự kiện đã kết thúc hôm nay → xét bản ngày mai sắp tới
        LocalDateTime end = start.plusMinutes(dur);
        if (nowVN.isBefore(start)) {
            long preSec = java.time.Duration.between(nowVN, start).getSeconds();
            if (preSec <= PRE_MINUTES * 60L) {
                String text = "✦ Sự kiện sắp tới: " + today.label + " · bắt đầu sau " + formatRemaining(preSec);
                return new Snapshot(today.id, today.label, "PRE", preSec, 1f, false, "BLUE", text);
            }
            return NONE;
        }
        if (!nowVN.isBefore(end)) return NONE;
        long totalSec = dur * 60L;
        long left = Math.max(0L, java.time.Duration.between(nowVN, end).getSeconds());
        float progress = Math.max(0f, Math.min(1f, (float) left / (float) totalSec));
        boolean hl = left <= HL_MINUTES * 60L;
        String color = hl ? "RED" : "YELLOW";
        String text = "✦ " + today.label + " · còn " + formatRemaining(left) + (hl ? " ⚠ sắp kết thúc" : "");
        return new Snapshot(today.id, today.label, "ACTIVE", left, progress, hl, color, text);
    }
}
