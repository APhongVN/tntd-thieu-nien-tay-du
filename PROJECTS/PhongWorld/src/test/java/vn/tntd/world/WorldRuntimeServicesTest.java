package vn.tntd.world;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Chặng 7.5 — runtime FeatureFlagService / EventCalendarService / WorldIntegrityCheck (phần thuần không cần DB). */
class WorldRuntimeServicesTest {

    @Test
    void featureFlagsDefaultOnAndSetWithNullDb() {
        FeatureFlagService svc = new FeatureFlagService(null);
        for (String f : new String[]{"trade", "market", "craft", "boss", "quest", "nodes"}) {
            assertTrue(svc.isOn(f), "mặc định bật: " + f);
        }
        assertFalse(svc.isOn("khong_ton_tai"), "cờ lạ → false (an toàn)");
        assertFalse(svc.set("khong_ton_tai", true), "không set được cờ lạ");
        assertTrue(svc.set("boss", false));
        assertFalse(svc.isOn("boss"));
        assertEquals(6, svc.snapshot().size());
        assertTrue(svc.set("boss", true));
        assertTrue(svc.isOn("boss"));
    }

    @Test
    void eventCalendarSchedulesOncePerDay() {
        EventCalendarService svc = new EventCalendarService(null);
        assertEquals(5, svc.all().size(), "5 sự kiện mặc định");
        List<EventCalendar.EventDef> due = svc.dueEventsNow();
        // Không phụ thuộc giờ chạy test: gọi lần 2 phải rỗng nếu lần 1 có, hoặc cả 2 rỗng
        List<EventCalendar.EventDef> again = svc.dueEventsNow();
        assertTrue(again.isEmpty(), "mỗi sự kiện chỉ chạy 1 lần/ngày");
        for (EventCalendar.EventDef d : due) {
            assertNotNull(svc.lastRunOf(d.id), "đã ghi mốc last_run_day: " + d.id);
        }
        assertEquals("Asia/Ho_Chi_Minh", EventCalendar.ZONE_VN.getId());
    }

    @Test
    void worldIntegrityLogicFlagsPeacefulAndMissingFlags() {
        assertTrue(WorldIntegrityLogic.isPeaceful(0));
        assertFalse(WorldIntegrityLogic.isPeaceful(2));
        List<String> bad = WorldIntegrityLogic.check(0, "pvp deny");
        assertTrue(bad.stream().anyMatch(s -> s.contains("PEACEFUL")));
        assertTrue(bad.stream().anyMatch(s -> s.contains("mob-spawning")));
        List<String> ok = WorldIntegrityLogic.check(2, "pvp mob-spawning block-break block-place item-drop invincible");
        assertTrue(ok.get(0).startsWith("OK"), ok.toString());
    }
}
