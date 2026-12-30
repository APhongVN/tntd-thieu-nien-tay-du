package vn.tntd.world;

import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/** ĐẠI TU 100 ĐIỂM §7: EventBossBarLogic — tên sự kiện, đếm ngược, tiến độ, nổi bật ≤10 phút, dọn khi kết thúc, pre-event. */
class EventBossBarLogicTest {

    private static final EventCalendar.EventDef EV =
            new EventCalendar.EventDef("boss_test", "Boss Hoa Quả Sơn", DayOfWeek.FRIDAY, 20, 0, "Linh Thạch + Chân Kinh");

    @Test
    void activeEventShowsRemainingAndProgress() {
        EventBossBarLogic.Snapshot s = EventBossBarLogic.compute(EV, LocalDateTime.of(2026, 12, 25, 20, 15), 45);
        assertEquals("ACTIVE", s.phase);
        assertEquals("boss_test", s.eventId);
        assertEquals(30 * 60L, s.remainingSec);
        assertEquals(2f / 3f, s.progress, 0.01);
        assertFalse(s.highlight);
        assertEquals("YELLOW", s.color);
        assertTrue(s.text.contains("Boss Hoa Quả Sơn"));
        assertTrue(s.text.contains("30:00"));
    }

    @Test
    void lastTenMinutesHighlightRed() {
        EventBossBarLogic.Snapshot s = EventBossBarLogic.compute(EV, LocalDateTime.of(2026, 12, 25, 20, 38), 45);
        assertEquals("ACTIVE", s.phase);
        assertTrue(s.highlight, "còn <=10 phút phải nổi bật");
        assertEquals("RED", s.color);
        assertTrue(s.text.contains("sắp kết thúc"));
        assertEquals(7 * 60L, s.remainingSec);
    }

    @Test
    void endedEventIsCleanedUpAndPreEventCountsDown() {
        assertNullPhase(EventBossBarLogic.compute(EV, LocalDateTime.of(2026, 12, 25, 20, 46), 45));
        EventBossBarLogic.Snapshot pre = EventBossBarLogic.compute(EV, LocalDateTime.of(2026, 12, 25, 19, 45), 45);
        assertEquals("PRE", pre.phase);
        assertEquals(15 * 60L, pre.remainingSec);
        assertEquals("BLUE", pre.color);
        assertTrue(pre.text.contains("bắt đầu sau"));
        // Quá xa >30 phút thì không hiện bar
        assertNullPhase(EventBossBarLogic.compute(EV, LocalDateTime.of(2026, 12, 25, 18, 0), 45));
    }

    private static void assertNullPhase(EventBossBarLogic.Snapshot s) {
        assertEquals("NONE", s.phase);
        assertTrue(s.text.isEmpty());
    }

    @Test
    void formatRemainingFormatsMinutesAndHours() {
        assertEquals("00:00", EventBossBarLogic.formatRemaining(0));
        assertEquals("12:30", EventBossBarLogic.formatRemaining(750));
        assertEquals("1:00:00", EventBossBarLogic.formatRemaining(3600));
    }
}
