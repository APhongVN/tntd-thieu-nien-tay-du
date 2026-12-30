package vn.tntd.bot;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** ĐẠI TU 100 ĐIỂM §11: SupportLogic — gợi ý chủ động, chống spam, cảnh báo mềm không tự trừng phạt. */
class SupportLogicTest {

    @Test
    void suggestsSelectHeroWhenMissing() {
        String hint = SupportLogic.pickHint("", 1, false, true, 30, false);
        assertTrue(hint.contains("/hero"));
        assertTrue(hint.contains("heroshop"));
        assertEquals("", SupportLogic.pickHint("", 1, false, true, 5, false), "chưa hiện quá sớm");
    }

    @Test
    void suggestsSkillsWhenMissingInHotbar() {
        String hint = SupportLogic.pickHint("Na Tra", 3, false, true, 20, false);
        assertTrue(hint.contains("ô hotbar 1-4"));
        assertTrue(hint.contains("Na Tra"));
    }

    @Test
    void suggestsEventFirstWhenActiveThenHubAndQuest() {
        assertTrue(SupportLogic.pickHint("Na Tra", 3, true, true, 10, true).contains("/events"));
        String hub = SupportLogic.pickHint("Na Tra", 3, true, true, 180, false);
        assertTrue(hub.contains("/warps"));
        String lowRank = SupportLogic.pickHint("Tôn Ngộ Không", 1, true, false, 200, false);
        assertTrue(lowRank.contains("/quests"));
        assertEquals("", SupportLogic.pickHint("Na Tra", 3, true, false, 200, false), "không làm phiền khi ổn định");
    }

    @Test
    void trackerCooldownAndWindowCap() {
        SupportLogic.Tracker t = new SupportLogic.Tracker();
        long now = 1_000_000L;
        assertTrue(t.canSend("hero", now));
        t.markSent("hero", now);
        assertFalse(t.canSend("hero", now + 1000L), "cooldown 5 phút cùng chủ đề");
        assertTrue(t.canSend("hub", now + 1000L));
        t.markSent("hub", now + 1000L);
        assertTrue(t.canSend("xp", now + 2000L));
        t.markSent("xp", now + 2000L);
        assertFalse(t.canSend("event", now + 3000L), "tối đa 3 gợi ý/10 phút");
        assertFalse(t.canSend("hero", now + 6 * 60_000L), "vẫn trong cửa sổ 10 phút và đã đủ 3 gợi ý");
        assertTrue(t.canSend("hero", now + 11 * 60_000L), "qua cửa sổ 10 phút + cooldown chủ đề");
    }

    @Test
    void spamAndLoopDetectionThresholdsAndSoftAlert() {
        assertFalse(SupportLogic.isChatSpam(6, 10_000L));
        assertTrue(SupportLogic.isChatSpam(7, 10_000L));
        assertFalse(SupportLogic.isCommandLoop(14, 10_000L));
        assertTrue(SupportLogic.isCommandLoop(15, 10_000L));
        String alert = SupportLogic.riskAlert("TestUser", "lặp lệnh /cast", 20, 10_000L);
        assertTrue(alert.contains("chưa đủ căn cứ xử lý"), "cảnh báo mềm, không tự kết luận gian lận");
        assertTrue(alert.contains("20 lần/10s"));
    }
}
