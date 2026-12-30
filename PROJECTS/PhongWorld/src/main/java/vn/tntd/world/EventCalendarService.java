package vn.tntd.world;

import vn.aphongvn.phong.core.Database;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * EventCalendarService — lịch sự kiện bền vững qua /stop (SQL `events`), múi giờ Asia/Ho_Chi_Minh
 * (Chặng 7.5 — IDEA-0801, 0802). Tự nạp bản mặc định nếu DB trống; theo dõi `last_run_day` để không lặp.
 */
public final class EventCalendarService {

    private final Database db;
    private final Map<String, EventCalendar.EventDef> defs = new LinkedHashMap<>();
    private final Map<String, String> lastRunDay = new LinkedHashMap<>();

    public EventCalendarService(Database db) {
        this.db = db;
        load();
    }

    public synchronized void load() {
        defs.clear();
        lastRunDay.clear();
        if (db != null) {
            try {
                for (String[] row : db.loadEvents()) {
                    try {
                        DayOfWeek day = DayOfWeek.valueOf(row[2]);
                        EventCalendar.EventDef def = new EventCalendar.EventDef(row[0], row[1], day,
                                Integer.parseInt(row[3]), Integer.parseInt(row[4]), row[5]);
                        defs.put(def.id, def);
                        if (row[7] != null) lastRunDay.put(def.id, row[7]);
                    } catch (Throwable ignored) { /* dòng hỏng bỏ qua */ }
                }
            } catch (Throwable t) {
                vn.aphongvn.phong.api.Diag.warn("EventCalendarService.load", t);
            }
        }
        if (defs.isEmpty()) {
            for (EventCalendar.EventDef d : EventCalendar.defaultEvents()) {
                defs.put(d.id, d);
                if (db != null) db.saveEvent(d.id, d.label, d.day.name(), d.hour, d.minute, d.reward, true, null);
            }
        }
    }

    public synchronized List<EventCalendar.EventDef> all() {
        return new ArrayList<>(defs.values());
    }

    public synchronized List<EventCalendar.EventDef> todayEvents() {
        return EventCalendar.todayEvents(LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh")));
    }

    /**
     * Các sự kiện hôm nay đã tới giờ và chưa chạy hôm nay — đánh dấu đã chạy và lưu `last_run_day` vào SQL.
     * Trả về danh sách để caller phát thông báo.
     */
    public synchronized List<EventCalendar.EventDef> dueEventsNow() {
        ZoneId zone = ZoneId.of("Asia/Ho_Chi_Minh");
        ZonedDateTime now = ZonedDateTime.now(zone);
        LocalDate today = now.toLocalDate();
        String dayKey = today.toString();
        List<EventCalendar.EventDef> due = new ArrayList<>();
        for (EventCalendar.EventDef d : defs.values()) {
            if (d.day != today.getDayOfWeek()) continue;
            if (!EventCalendar.isDue(d, now.getHour(), now.getMinute())) continue;
            String prev = lastRunDay.get(d.id);
            if (dayKey.equals(prev)) continue;
            lastRunDay.put(d.id, dayKey);
            if (db != null) db.saveEvent(d.id, d.label, d.day.name(), d.hour, d.minute, d.reward, true, dayKey);
            due.add(d);
        }
        return due;
    }

    /** Sự kiện trong ngày theo giờ VN (luôn có dữ liệu mặc định nếu DB trống). */
    public synchronized List<EventCalendar.EventDef> activeOrDefaultEvents(LocalDate dateVN) {
        if (dateVN == null) return new ArrayList<>();
        List<EventCalendar.EventDef> today = new ArrayList<>();
        for (EventCalendar.EventDef d : defs.values()) if (d.day == dateVN.getDayOfWeek()) today.add(d);
        if (today.isEmpty()) today = EventCalendar.todayEvents(dateVN);
        return today;
    }

    private final Map<String, String> lastWarn10Day = new LinkedHashMap<>();
    private final Map<String, String> lastWarn3Day = new LinkedHashMap<>();

    /** P45: Trả các sự kiện sắp diễn ra trong đúng 10 phút hoặc 3 phút tới (để phát tellraw). */
    public synchronized List<String[]> upcomingAlertsNow() {
        ZoneId zone = ZoneId.of("Asia/Ho_Chi_Minh");
        ZonedDateTime now = ZonedDateTime.now(zone);
        LocalDate today = now.toLocalDate();
        String dayKey = today.toString();
        int nowMin = now.getHour() * 60 + now.getMinute();
        List<String[]> out = new ArrayList<>();
        for (EventCalendar.EventDef d : defs.values()) {
            if (d.day != today.getDayOfWeek()) continue;
            int targetMin = d.hour * 60 + d.minute;
            int diff = targetMin - nowMin;
            if (diff == 10 && !dayKey.equals(lastWarn10Day.get(d.id))) {
                lastWarn10Day.put(d.id, dayKey);
                out.add(new String[]{d.label, "10", d.reward});
            } else if (diff == 3 && !dayKey.equals(lastWarn3Day.get(d.id))) {
                lastWarn3Day.put(d.id, dayKey);
                out.add(new String[]{d.label, "3", d.reward});
            }
        }
        return out;
    }

    /** Thời điểm chạy gần nhất của sự kiện (yyyy-MM-dd theo giờ VN) hoặc null. */
    public synchronized String lastRunOf(String id) {
        return lastRunDay.get(id);
    }
}
