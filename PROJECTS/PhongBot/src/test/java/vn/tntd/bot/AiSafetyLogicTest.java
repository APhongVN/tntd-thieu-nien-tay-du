package vn.tntd.bot;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Hồi quy IDEA-0841..0844, IDEA-0064: schema JSON, context budgeter, child-safe, redact, dry-run diff. */
class AiSafetyLogicTest {

    @Test
    void jsonValidatorRequiresObjectWithActionKey() {
        assertTrue(AiSafetyLogic.isValidActionJson("{\"action\":\"read.tps\"}"));
        assertFalse(AiSafetyLogic.isValidActionJson("read.tps"));
        assertFalse(AiSafetyLogic.isValidActionJson("{\"foo\":1}"));
        assertFalse(AiSafetyLogic.isValidActionJson(null));
        assertFalse(AiSafetyLogic.isValidActionJson("[1,2]"));
    }

    @Test
    void sanitizeActionIdRejectsInjectionChars() {
        assertEquals("read.tps", AiSafetyLogic.sanitizeActionId("  READ.TPS "));
        assertEquals("", AiSafetyLogic.sanitizeActionId("read tps; rm -rf"));
        assertEquals("", AiSafetyLogic.sanitizeActionId("a\"b"));
        assertEquals("", AiSafetyLogic.sanitizeActionId(null));
    }

    @Test
    void contextBudgeterTrimsToMaxChars() {
        String longCtx = "x".repeat(100);
        assertEquals(50, AiSafetyLogic.trimContext(longCtx, 50).length());
        assertTrue(AiSafetyLogic.trimContext(longCtx, 50).endsWith("..."));
        assertEquals("abc", AiSafetyLogic.trimContext("abc", 50));
        assertEquals("", AiSafetyLogic.trimContext("abc", 0));
        assertTrue(AiSafetyLogic.estimateTokens("abcd") == 1);
    }

    @Test
    void childSafeMasksBadWordsButKeepsNormalText() {
        String s = AiSafetyLogic.childSafe("Thang ngu vl, dm may");
        assertTrue(s.contains("***"), "từ thô phải bị che: " + s);
        assertFalse(s.contains("vl"));
        assertEquals("Xin chao cac ban", AiSafetyLogic.childSafe("Xin chao cac ban"));
    }

    @Test
    void redactHidesIpAndPassword() {
        String r = AiSafetyLogic.redact("IP 192.168.1.56 password=abc123");
        assertFalse(r.contains("192.168.1.56"));
        assertFalse(r.contains("abc123"));
        assertTrue(r.contains("***IP***"));
    }

    @Test
    void diffPreviewShowsOldAndNew() {
        String d = AiSafetyLogic.diffPreview("confirm.kick", "OldPlayer", "NewPlayer");
        assertTrue(d.contains("OldPlayer") && d.contains("NewPlayer") && d.contains("confirm.kick"));
    }
}
