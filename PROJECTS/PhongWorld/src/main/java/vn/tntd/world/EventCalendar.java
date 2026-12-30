package vn.tntd.world;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

/**
 * EventCalendarService thuần — IDEA-0801, 0802 (múi giờ Asia/Ho_Chi_Minh, lịch sự kiện bền vững qua /stop).
 */
public final class EventCalendar {

    private EventCalendar() {}

    public static final ZoneId ZONE_VN = ZoneId.of("Asia/Ho_Chi_Minh");

    public static final class EventDef {
        public final String id;
        public final String label;
        public final DayOfWeek day;
        public final int hour;   // 0..23 giờ VN
        public final int minute;
        public final String reward;
        public EventDef(String id, String label, DayOfWeek day, int hour, int minute, String reward) {
            this.id = id; this.label = label; this.day = day; this.hour = hour; this.minute = minute; this.reward = reward;
        }
    }

    public static List<EventDef> defaultEvents() {
        List<EventDef> l = new ArrayList<>();
        l.add(new EventDef("boss_lichnha", "Boss Lịch Nhà", DayOfWeek.MONDAY, 20, 0, "Linh Thạch + Yêu Đan"));
        l.add(new EventDef("dau_truong", "Đấu Trường Bình Đẳng", DayOfWeek.WEDNESDAY, 20, 30, "Công Đức ×2"));
        l.add(new EventDef("boss_hoaquason", "Boss Hoa Quả Sơn", DayOfWeek.FRIDAY, 20, 0, "Linh Thạch + Chân Kinh"));
        l.add(new EventDef("cuoituan_x2", "Cuối Tuần ×2 XP", DayOfWeek.SATURDAY, 10, 0, "XP ×2 2 giờ"));
        l.add(new EventDef("boss_cuoi_tuan", "Đại Chiến Boss Chủ Nhật", DayOfWeek.SUNDAY, 20, 0, "Công Đức + Linh Thạch"));
        return l;
    }

    /** Sự kiện xảy ra hôm nay theo giờ VN. */
    public static List<EventDef> todayEvents(LocalDate dateVN) {
        List<EventDef> out = new ArrayList<>();
        for (EventDef e : defaultEvents()) if (e.day == dateVN.getDayOfWeek()) out.add(e);
        return out;
    }

    /** Đã tới giờ sự kiện chưa (so giờ:phút trong ngày). */
    public static boolean isDue(EventDef e, int hour, int minute) {
        return e.hour * 60 + e.minute <= hour * 60 + minute;
    }
}
