package vn.tntd.npc;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Hồi quy lỗi crash 22:38:11 (log chủ chơi thật): NpcGui.openGui đọc a[5] trên dòng chỉ có 5 phần tử
 * → ArrayIndexOutOfBoundsException mỗi lần bấm NPC. Test khoá cấu trúc bảng ACTIONS.
 */
class NpcGuiDataTest {

    @Test
    void actionsTableRowsAreFiveElementsWithValidSlotsAndActions() {
        assertTrue(NpcGui.ACTIONS.length >= 8, "đủ 8 nút hội thoại");
        Set<Integer> slots = new HashSet<>();
        Set<String> actions = new HashSet<>();
        for (Object[] row : NpcGui.ACTIONS) {
            assertEquals(5, row.length, "mỗi dòng phải đúng 5 phần tử (slot, material, name, lore, action)");
            int slot = (Integer) row[0];
            assertTrue(slot >= 9 && slot < 45, "slot trong vùng nội dung 54 ô (9..44): " + slot);
            assertTrue(slots.add(slot), "slot không trùng: " + slot);
            assertNotEquals(4, slot, "không đè ô tiêu đề NPC (4)");
            assertNotEquals(53, slot, "không đè nút Đóng (53)");
            assertNotEquals(45, slot, "không đè nút về Đại Sảnh (45)");
            assertNotNull(row[1], "material không null");
            assertNotNull(row[2], "tên không null");
            assertTrue(row[3] instanceof java.util.List<?>, "lore phải là List");
            String act = (String) row[4];
            assertNotNull(act, "action không null");
            assertFalse(act.isBlank(), "action không rỗng");
            assertTrue(actions.add(act), "action không trùng: " + act);
        }
        for (String required : new String[]{"huongdan", "tudao", "kynang", "dichchuyen", "thuongnhan", "renluyen", "sukien", "cholink"}) {
            assertTrue(actions.contains(required), "phải có action " + required);
        }
    }
}
