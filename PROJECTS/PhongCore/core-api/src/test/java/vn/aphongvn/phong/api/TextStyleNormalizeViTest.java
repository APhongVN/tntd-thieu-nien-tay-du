package vn.aphongvn.phong.api;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Hồi quy normalizeVi (ISSUE-020): đ/Đ → d, bỏ dấu, lowercase. */
class TextStyleNormalizeViTest {

    @Test
    void normalizeViHandlesDAndCase() {
        assertEquals("duong tang", TextStyle.normalizeVi("  Đường   Tăng "));
        assertEquals("dao", TextStyle.normalizeVi("đạo"));
        assertEquals("ton ngo khong", TextStyle.normalizeVi("Tôn Ngộ Không"));
        assertEquals("", TextStyle.normalizeVi(null));
    }
}
