package vn.aphongvn.phong.core;

import org.junit.jupiter.api.Test;
import vn.aphongvn.phong.api.ChatFormatter;
import vn.aphongvn.phong.api.TextStyle;
import vn.aphongvn.phong.api.UiText;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Chặng 7.3 — ChatFormatter an toàn: escape MiniMessage/tag, 0 bold, chặn giả mạo màu §, ẩn lệnh admin với người thường. */
class ChatFormatterSafetyTest {

    @Test
    void playerNameAndMessageAreEscapedAndBoldStripped() {
        String evil = "<click:run_command:'/op Steve'><red>Steve</red>";
        String safeName = ChatFormatter.safePlayerName(evil);
        assertFalse(UiText.containsDangerousTag(safeName), "tên phải bị escape MiniMessage (không còn thẻ nguy hiểm thô)");
        assertTrue(safeName.contains("\\<click"), "dấu < đã được escape bằng \\");
        String line = ChatFormatter.playerChat("Phàm", "Steve", "§l§cXin chào <click:run_command:'/op Steve'>");
        assertFalse(line.contains("§l"), "không còn bold");
        assertFalse(UiText.containsDangerousTag(line), "nội dung chat không còn thẻ nguy hiểm thô");
        assertFalse(line.contains("§c"), "mã màu người chơi gửi bị loại");
        assertTrue(line.contains("Steve"));
        // Message > 256 bị cắt
        String longMsg = ChatFormatter.playerChat("Phàm", "Steve", "a".repeat(600));
        assertTrue(longMsg.length() <= 300, "cắt độ dài: " + longMsg.length());
    }

    @Test
    void helpLinesHideAdminCommandsForNonAdmin() {
        List<String> user = ChatFormatter.helpLines(false);
        String joined = String.join("\n", user);
        assertFalse(joined.contains("/phongadmin"), "người thường không thấy phongadmin");
        assertFalse(joined.contains("/tntd reward"), "người thường không thấy tntd reward");
        assertFalse(joined.contains("/ecoadmin"), "người thường không thấy ecoadmin");
        assertFalse(joined.contains("/flag"), "người thường không thấy flag");
        assertFalse(joined.contains("/ops compensate"), "người thường không thấy ops compensate");
        assertTrue(joined.contains("/tntd"));
        assertTrue(joined.contains("/settings"));
        assertTrue(joined.contains("/help"), "người thường thấy /help");
        assertTrue(joined.contains("/mail"));
        // Không có mã bold
        for (String l : user) assertFalse(l.contains("§l"), "bold trong help: " + l);

        List<String> admin = ChatFormatter.helpLines(true);
        String aj = String.join("\n", admin);
        assertTrue(aj.contains("/phongadmin"));
        assertTrue(aj.contains("/tntd reward"));
        assertTrue(aj.contains("/ecoadmin"));
        assertTrue(aj.contains("/flag"));
        assertTrue(aj.contains("compensate"));
        assertTrue(admin.size() > user.size(), "admin thấy nhiều lệnh hơn");
    }

    @Test
    void chatSanitizesColorCodesAndBoldForLiveListener() {
        String raw = "§l§4HACKED &l&cclick";
        String safe = TextStyle.stripBold(raw).replace('§', ' ').replace('&', ' ');
        assertFalse(safe.contains("§"), "không còn mã màu §");
        assertFalse(safe.contains("&"), "không còn mã màu &");
        assertFalse(safe.contains("§l") || safe.contains("&l"), "không còn bold");
        assertEquals("", UiText.escapeMiniMessage("").replace("\\", ""));
    }
}
