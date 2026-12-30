package vn.tntd.bot;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Hồi quy phiên chơi 22:37 (/hoi alo → hoi_fallback): FAQ khớp "alo"/"giúp" thay vì trả fallback. */
class FaqMatchesTest {

    @Test
    void faqMatchesAndAnswersGreetingWithoutFallback() {
        FaqProvider faq = new FaqProvider(List.of(
                new FaqProvider.Entry(List.of("xin chao", "chao", "hello", "hi", "alo"), "Chào bạn! Gõ /tntd."),
                new FaqProvider.Entry(List.of("tu vi", "xp"), "FAQ-tuvi")
        ), "Mình chưa hiểu câu hỏi.");
        assertTrue(faq.matches("alo"), "alo khớp lời chào");
        assertFalse(faq.matches("giúp tôi"), "chưa có key giup trong bộ này");
        assertTrue(faq.matches("xem tu vi giup"), "tu vi khớp");
        assertFalse(faq.matches("xyzzy"), "câu lạ không khớp");
        assertEquals("Chào bạn! Gõ /tntd.", faq.answer("alo"));
        assertEquals("Mình chưa hiểu câu hỏi.", faq.answer("xyzzy"));
        assertFalse(faq.matches(""), "rỗng không khớp");
    }
}
