package vn.tntd.rpg;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** ĐẠI TU 100 ĐIỂM §5.4: 4 kỹ năng cố định ô hotbar 1-4 (Skill 4 đúng ô 4), khóa bảo vệ, chống giả mạo. */
class HeroItemsLogicTest {

    @Test
    void skillSlotsAreFixed0to3AndWeaponSlot4() {
        assertArrayEquals(new int[]{0, 1, 2, 3}, HeroItemsLogic.fixedSkillSlots());
        assertEquals(0, HeroItemsLogic.skillSlot(1));
        assertEquals(1, HeroItemsLogic.skillSlot(2));
        assertEquals(2, HeroItemsLogic.skillSlot(3));
        assertEquals(3, HeroItemsLogic.skillSlot(4), "Skill 4 phải ở ô hotbar số 4 (index 3)");
        assertEquals(-1, HeroItemsLogic.skillSlot(0));
        assertEquals(-1, HeroItemsLogic.skillSlot(5));
        assertEquals(4, HeroItemsLogic.WEAPON_SLOT);
        assertTrue(HeroItemsLogic.isExpectedSlot(4, 3));
        assertFalse(HeroItemsLogic.isExpectedSlot(4, 4));
    }

    @Test
    void lockedSlotsAre0to4Only() {
        for (int s = 0; s <= 4; s++) assertTrue(HeroItemsLogic.isLockedHotbarSlot(s), "slot " + s);
        for (int s : new int[]{5, 6, 7, 8, 9, 35, 36, 44, 53, -1}) assertFalse(HeroItemsLogic.isLockedHotbarSlot(s), "slot " + s);
    }

    @Test
    void heroItemsCannotLeaveLockedSlotsOrMoveIntoContainers() {
        assertTrue(HeroItemsLogic.shouldBlockClick(true, false, true, 5, false, false, false, false, false, false));
        assertTrue(HeroItemsLogic.shouldBlockClick(false, true, true, 6, false, false, false, false, false, false));
        // Mọi thao tác đặc biệt đều bị chặn
        assertTrue(HeroItemsLogic.shouldBlockClick(false, true, true, 0, true, false, false, false, false, false));
        assertTrue(HeroItemsLogic.shouldBlockClick(false, true, true, 0, false, true, false, false, false, false));
        assertTrue(HeroItemsLogic.shouldBlockClick(false, true, true, 1, false, false, true, false, false, false));
        assertTrue(HeroItemsLogic.shouldBlockClick(false, true, true, 0, false, false, false, true, false, false));
        assertTrue(HeroItemsLogic.shouldBlockClick(false, true, true, 2, false, false, false, false, true, false));
        assertTrue(HeroItemsLogic.shouldBlockClick(false, true, true, 2, false, false, false, false, false, true));
        // Mở kho/rương ngoài túi người chơi → chặn tuyệt đối
        assertTrue(HeroItemsLogic.shouldBlockClick(true, false, false, 0, false, false, false, false, false, false));
        assertTrue(HeroItemsLogic.shouldBlockClick(false, true, false, 0, false, false, false, false, false, false));
    }

    @Test
    void spoofedOwnerOrWrongHeroIsRejected() {
        String me = "11111111-1111-1111-1111-111111111111";
        String other = "22222222-2222-2222-2222-222222222222";
        assertFalse(HeroItemsLogic.isSpoofedOwner(me, me));
        assertTrue(HeroItemsLogic.isSpoofedOwner(other, me), "vật phẩm của người khác là giả mạo");
        assertTrue(HeroItemsLogic.isSpoofedOwner("", me));
        assertTrue(HeroItemsLogic.isSpoofedOwner(null, me));
        assertTrue(HeroItemsLogic.matchesHero("Na Tra", "Na Tra", "TNTD_NaTra_CanKhonVong", "TNTD_NaTra_CanKhonVong"));
        assertFalse(HeroItemsLogic.matchesHero("Na Tra", "Ngưu Ma Vương", "TNTD_NaTra_CanKhonVong", "TNTD_NguuMa_VanThuTrieuTay"));
        assertFalse(HeroItemsLogic.matchesHero("Na Tra", "Na Tra", "TNTD_NaTra_CanKhonVong", "TNTD_NaTra_PhongHoaThuong"));
    }

    @Test
    void heroCatalogHas30HeroesAndNoneFree() {
        assertEquals(30, HeroCatalog.HEROES.size());
        assertEquals(120, HeroCatalog.HEROES.stream().mapToInt(h -> HeroCatalog.skillsOf(h).length).sum());
        for (String h : HeroCatalog.HEROES) {
            assertTrue(HeroCatalog.priceOf(h) > 0, "P45: không còn tướng miễn phí: " + h);
            assertFalse(HeroCatalog.isStarterHero(h));
        }
        assertTrue(HeroCatalog.priceOf("Đấu Chiến Thắng Phật") > HeroCatalog.priceOf("Na Tra"));
        assertTrue(HeroCatalog.priceOf("Na Tra") > HeroCatalog.priceOf("Đường Tam Tạng"));
        RpgProfile p = new RpgProfile();
        assertFalse(p.owns("Na Tra"));
        p.own("Na Tra");
        p.own("Na Tra");
        assertTrue(p.owns("Na Tra"));
        assertEquals(1, p.ownedHeroes.size(), "không nhân bản sở hữu");
        RpgProfile copy = RpgProfile.fromJson(p.toJson());
        assertTrue(copy.owns("Na Tra"));
    }
}
