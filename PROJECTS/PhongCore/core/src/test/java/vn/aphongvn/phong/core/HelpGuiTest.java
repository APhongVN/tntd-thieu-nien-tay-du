package vn.aphongvn.phong.core;

import org.junit.jupiter.api.Test;
import vn.aphongvn.phong.api.ChatFormatter;
import vn.aphongvn.phong.core.gui.HelpGui;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** ĐẠI TU V2 Gate A7/B — HelpGui 54 ô, ẩn lệnh admin với người chơi, không bold. */
class HelpGuiTest {

    @Test
    void helpEntriesHideAdminForPlayersAndExposeForAdmins() {
        List<ChatFormatter.HelpEntry> player = ChatFormatter.helpEntries(false);
        List<ChatFormatter.HelpEntry> admin = ChatFormatter.helpEntries(true);
        assertTrue(player.stream().noneMatch(e -> e.adminOnly), "người chơi không thấy mục admin");
        assertTrue(admin.stream().filter(e -> e.adminOnly).count() >= 5, "admin thấy đủ mục quản trị");
        assertTrue(admin.size() > player.size(), "admin thấy nhiều hơn");
        assertTrue(player.stream().anyMatch(e -> e.command.equals("hero")));
        assertTrue(player.stream().anyMatch(e -> e.command.equals("skills")));
        assertTrue(player.stream().anyMatch(e -> e.command.equals("help")));
        assertTrue(player.stream().anyMatch(e -> e.command.equals("tntd")));
        assertTrue(player.stream().anyMatch(e -> e.command.equals("mail")));
        assertTrue(player.stream().anyMatch(e -> e.command.equals("nhiemvu")));
        assertTrue(player.stream().anyMatch(e -> e.command.equals("warps")));
        assertTrue(player.stream().anyMatch(e -> e.command.startsWith("report")));
        String joined = String.join("\n", ChatFormatter.helpLines(false));
        assertFalse(joined.contains("/phongadmin"), "người chơi không thấy phongadmin");
        assertFalse(joined.contains("compensate"), "người chơi không thấy compensate");
        for (String l : ChatFormatter.helpLines(true)) assertFalse(l.contains("§l"), "không bold: " + l);
    }

    @Test
    void helpGuiSlotsAndCommandSanitizer() {
        assertEquals(54, HelpGui.SIZE);
        assertEquals(53, HelpGui.CLOSE_SLOT);
        assertEquals(36, HelpGui.MAX_ENTRIES);
        assertEquals(10, HelpGui.slotOf(0));
        assertEquals(19, HelpGui.slotOf(35));
        assertEquals(-1, HelpGui.slotOf(36), "ngoài vùng 36 mục trả -1");
        assertEquals("hero", HelpGui.commandToRun("hero"));
        assertEquals("", HelpGui.commandToRun("tntd reward <player> <money> <xp> <reason>"), "mục có tham số mẫu không tự chạy");
        assertEquals("", HelpGui.commandToRun(""));
        assertEquals("", HelpGui.commandToRun(null));
    }

    @Test
    void helpGuiHasAllTwelveRequiredSectionsWithContent() {
        assertEquals(12, HelpGui.SECTIONS.length, "đủ 12 mục hướng dẫn tối thiểu");
        java.util.Set<String> ids = new java.util.HashSet<>();
        for (String[] sec : HelpGui.SECTIONS) {
            assertTrue(ids.add(sec[0]), "id mục trùng: " + sec[0]);
            String body = HelpGui.sectionBody(sec[0], false);
            assertNotNull(body);
            assertTrue(body.length() > 80, "mục " + sec[0] + " phải có nội dung hướng dẫn thật");
            // Không lộ lệnh admin trong nội dung người chơi
            assertFalse(body.contains("phongadmin"), "người chơi không thấy phongadmin: " + sec[0]);
            assertFalse(body.contains("compensate"), "người chơi không thấy compensate: " + sec[0]);
            assertFalse(body.contains("§l"), "không bold: " + sec[0]);
        }
        // Kiểm tra nội dung trọng tâm
        assertTrue(HelpGui.sectionBody("hero_buy", false).contains("30 tướng"));
        assertTrue(HelpGui.sectionBody("hero_buy", false).contains("/heroshop"));
        assertTrue(HelpGui.sectionBody("skills", false).contains("Phím"));
        assertTrue(HelpGui.sectionBody("newbie", false).contains("Thương Thiên"));
        assertTrue(ChatFormatter.helpEntries(false).stream().anyMatch(e -> e.command.equals("heroshop")));
    }
}
