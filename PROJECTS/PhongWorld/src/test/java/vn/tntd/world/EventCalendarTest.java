package vn.tntd.world;

import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/** Hồi quy IDEA-0801/0802/0803: EventCalendar (giờ VN) và FeatureFlags. */
class EventCalendarTest {

    @Test
    void eventsOnlyMatchTheirWeekdayInVietnamZone() {
        assertEquals(EventCalendar.ZONE_VN.getId(), "Asia/Ho_Chi_Minh");
        // 2026-12-25 là thứ Sáu
        LocalDate fri = LocalDate.of(2026, 12, 25);
        assertEquals(DayOfWeek.FRIDAY, fri.getDayOfWeek());
        var today = EventCalendar.todayEvents(fri);
        assertTrue(today.stream().anyMatch(e -> e.id.equals("boss_hoaquason")));
        var mon = EventCalendar.todayEvents(LocalDate.of(2026, 12, 28));
        assertTrue(mon.stream().anyMatch(e -> e.id.equals("boss_lichnha")));
        var due = mon.get(0);
        assertTrue(EventCalendar.isDue(due, 20, 0));
        assertTrue(EventCalendar.isDue(due, 21, 0));
        assertFalse(EventCalendar.isDue(due, 19, 59));
    }

    @Test
    void featureFlagsDefaultSane() {
        assertTrue(FeatureFlags.isKnown("trade"));
        assertTrue(FeatureFlags.isKnown("MARKET"));
        assertFalse(FeatureFlags.isKnown("typo_flag"));
        assertTrue(FeatureFlags.defaultOn(FeatureFlags.CRAFT));
        assertFalse(FeatureFlags.defaultOn("unknown"));
    }
}
