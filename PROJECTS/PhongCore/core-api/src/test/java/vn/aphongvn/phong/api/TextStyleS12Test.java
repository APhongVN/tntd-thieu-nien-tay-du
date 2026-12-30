package vn.aphongvn.phong.api;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Hồi quy ISSUE-020 / IDEA-0721: stripAccents xử lý đ/Đ, stripBold gỡ §l/&l. */
class TextStyleS12Test {

    @Test
    void stripAccentsHandlesVietnameseD() {
        assertEquals("duong tang", TextStyle.stripAccents("Đường Tăng"));
        assertEquals("dao", TextStyle.stripAccents("đạo"));
        assertEquals("ton ngo khong", TextStyle.stripAccents("Tôn Ngộ Không"));
        assertEquals("", TextStyle.stripAccents(null));
    }

    @Test
    void stripBoldRemovesLegacyBoldCodes() {
        assertEquals("§6Tiêu đề", TextStyle.stripBold("§6§lTiêu đề"));
        assertEquals("Xin chào", TextStyle.stripBold("&lXin chào"));
        assertEquals("A", TextStyle.stripBold("§l§LA§L"));
    }
}
