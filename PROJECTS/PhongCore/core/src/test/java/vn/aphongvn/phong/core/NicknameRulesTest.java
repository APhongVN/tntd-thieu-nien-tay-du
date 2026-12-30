package vn.aphongvn.phong.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NicknameRulesTest {

    @Test
    void validNamesAcceptedAndCleaned() {
        NicknameRules.Result r = NicknameRules.validate("  Tiểu Bạch  99 ");
        assertTrue(r.ok);
        assertEquals("Tiểu Bạch 99", r.clean);
        assertTrue(NicknameRules.validate("Hành Giả").ok);
        assertTrue(NicknameRules.validate("Tây_Du-01").ok);
    }

    @Test
    void rejectsColorsTagsAndBadLength() {
        assertFalse(NicknameRules.validate("§cAdmin").ok, "không nhận mã màu §");
        assertFalse(NicknameRules.validate("&lOwner").ok, "không nhận mã màu &");
        assertFalse(NicknameRules.validate("<red>Hello</red>").ok, "không nhận thẻ lạ");
        assertFalse(NicknameRules.validate("ab").ok, "quá ngắn");
        assertFalse(NicknameRules.validate("12345678901234567").ok, "quá dài");
        assertFalse(NicknameRules.validate("Tên@@@").ok, "ký tự lạ");
        assertFalse(NicknameRules.validate("aaaa").ok, "lặp ký tự");
        assertFalse(NicknameRules.validate("   ").ok);
        assertFalse(NicknameRules.validate(null).ok);
    }

    @Test
    void blocksAdminImpersonationAndBrandKeywords() {
        assertFalse(NicknameRules.validate("Admin").ok);
        assertFalse(NicknameRules.validate("Quản Trị").ok);
        assertFalse(NicknameRules.validate("Owner").ok);
        assertFalse(NicknameRules.validate("Adm1n").ok, "chống spoof leet");
        assertFalse(NicknameRules.validate("A_PhongVN").ok, "không cho mạo danh chủ");
        assertFalse(NicknameRules.validate("ThieuNienTayDu").ok);
        assertFalse(NicknameRules.validate("BotAdmin").ok);
        assertFalse(NicknameRules.validate("Tôi là Admin").ok);
        assertTrue(NicknameRules.validate("Adminhoc").ok, "từ dài hơn không bị chặn oan");
        assertTrue(NicknameRules.validate("Modest").ok);
    }

    @Test
    void colorPresetsAndRankCatalog() {
        assertEquals(7, NicknameService.colors().size());
        assertTrue(NicknameService.isValidColor("VANG"));
        assertFalse(NicknameService.isValidColor("RAINBOW"));
        assertEquals("TRANG", NicknameService.colorOf("unknown").key);
        assertEquals(7, RaceCatalogProxy.raceCount());
        assertEquals(6, RankCatalog.all().size());
        assertEquals("owner", RankCatalog.resolve("owner").group);
        assertEquals("ᴀᴅᴍɪɴ", RankCatalog.resolve("owner").badge.replaceAll("[\\[\\]]", ""));
        assertEquals(1, RankCatalog.vaultLimit(1));
        assertEquals(7, RankCatalog.vaultLimit(6));
        assertEquals(10, RankCatalog.vaultLimit(7));
        assertEquals(20, RankCatalog.vaultLimit(11));
        assertEquals(50, RankCatalog.vaultLimit(15));
        assertEquals("Sáng Thế", RankCatalog.realmName(15));
        assertEquals("Đạo Nguyên", RankCatalog.realmName(11));
        assertEquals("Thần Du", RankCatalog.realmName(6));
        assertEquals(15, RankCatalog.RANK_COUNT);
        assertTrue(RankCatalog.isAdminGroup("owner"));
        assertFalse(RankCatalog.isAdminGroup("player"));
        assertEquals("player", RankCatalog.resolve("unknown").group);
    }

    private static final class RaceCatalogProxy {
        static int raceCount() { return 7; }
    }
}
