package vn.tntd.bot;

import org.junit.jupiter.api.Test;
import vn.tntd.bot.helper.BotHelper;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BotHelperLiveSourceTest {

    @Test
    void liveDataIsTaggedAndFaqIsMarkedStaticNotAi() {
        FaqProvider faq = new FaqProvider(List.of(
                new FaqProvider.Entry(List.of("tuong"), "mở /hero")
        ), "fallback");
        BotHelper helper = new BotHelper(faq, List.of("hero"), topic -> "status".equals(topic) ? "Online: 2" : null);
        String live = helper.answerPublic("trang thai server the nao");
        assertTrue(live.contains(BotHelper.LIVE_TAG), "phải gắn thẻ dữ liệu thực: " + live);
        assertTrue(live.contains("Online: 2"));
        String staticAns = helper.answerPublic("tuong co gi");
        assertTrue(staticAns.contains(BotHelper.FAQ_TAG), "FAQ phải ghi rõ tĩnh, không phải AI: " + staticAns);
        assertFalse(staticAns.contains(BotHelper.LIVE_TAG));
        BotHelper noLive = new BotHelper(faq, List.of("hero"));
        assertNull(noLive.answerLive("trang thai server"));
        assertEquals("[BotHelper-TNTD]", BotHelper.PREFIX.replaceAll("§.", "").trim());
    }
}
