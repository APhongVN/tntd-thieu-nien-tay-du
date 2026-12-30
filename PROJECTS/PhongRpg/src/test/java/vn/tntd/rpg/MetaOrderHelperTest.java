package vn.tntd.rpg;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Hồi quy ISSUE-005: thứ tự ghi ItemMeta an toàn giữ cả PDC lẫn tên/lore. */
class MetaOrderHelperTest {

    @Test
    void safeOrderKeepsBothPdcAndDisplayName() {
        MetaOrderHelper.MetaState s = new MetaOrderHelper.MetaState();
        MetaOrderHelper.applySafe(s, "linhbai_slot=1", "★ Chiêu 1");
        assertEquals("linhbai_slot=1", s.pdc);
        assertEquals("★ Chiêu 1", s.name);
        assertTrue(s.hasLore);
    }

    @Test
    void staleBugLosesDisplayNameButFreshMetaKeepsIt() {
        // Mô tả lỗi: meta cũ ghi đè lại → mất tên/lore
        MetaOrderHelper.MetaState bug = new MetaOrderHelper.MetaState();
        MetaOrderHelper.applySafe(bug, "old", "Old");
        MetaOrderHelper.applyStaleBug(bug, "new", "New");
        assertNotEquals("New", bug.name, "mô phỏng lỗi cũ xóa tên mới");
        // Đúng: gọi safe sau khi đã có PDC cũ, giữ tên mới
        MetaOrderHelper.applySafe(bug, "new", "New");
        assertEquals("New", bug.name);
        assertEquals("new", bug.pdc);
    }
}
