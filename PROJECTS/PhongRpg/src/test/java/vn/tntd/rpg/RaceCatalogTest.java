package vn.tntd.rpg;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class RaceCatalogTest {

    @Test
    void sevenDistinctRacesWithBonuses() {
        assertEquals(7, RaceCatalog.RaceType.values().length);
        Set<String> keys = new HashSet<>();
        Set<String> bonuses = new HashSet<>();
        for (RaceCatalog.RaceType r : RaceCatalog.all()) {
            assertTrue(keys.add(r.key), "key trùng: " + r.key);
            assertTrue(bonuses.add(r.bonus), "bonus trùng: " + r.bonus);
            assertFalse(r.display.isBlank());
            assertFalse(r.balance.isBlank());
            assertFalse(r.hex.isBlank());
        }
        assertEquals(RaceCatalog.RaceType.YEU, RaceCatalog.resolve("yêu tộc"));
        assertEquals(RaceCatalog.RaceType.YEU, RaceCatalog.resolve("Yeu"));
        assertEquals(RaceCatalog.RaceType.TIEN, RaceCatalog.resolve("Tiên"));
        assertEquals(RaceCatalog.RaceType.PHAT, RaceCatalog.resolve("Phật tộc"));
        assertEquals(RaceCatalog.RaceType.LONG, RaceCatalog.resolve("Long tộc"));
        assertEquals(RaceCatalog.RaceType.THAN, RaceCatalog.resolve("Thần tộc"));
        assertEquals(RaceCatalog.RaceType.QUY, RaceCatalog.resolve("Quỷ tộc"));
        assertEquals(RaceCatalog.RaceType.NHAN, RaceCatalog.resolve("không rõ"));
    }

    @Test
    void profilePersistsRaceIndependentlyFromHero() {
        RpgProfile p = new RpgProfile();
        p.hero = "Tôn Ngộ Không"; // Yêu tộc
        p.race = RaceCatalog.RaceType.TIEN.key;
        RpgProfile copy = RpgProfile.fromJson(p.toJson());
        assertEquals("TIEN", copy.race);
        assertEquals("Tôn Ngộ Không", copy.hero, "đổi tộc không làm đổi tướng");
        RpgProfile old = RpgProfile.fromJson("{\"hero\":\"Tôn Ngộ Không\"}");
        assertNotNull(old.race);
    }

    @Test
    void compassLockedSlotAndHeroLogicUnchanged() {
        assertEquals(8, HeroItemsLogic.COMPASS_SLOT, "La Bàn Tây Du ô hotbar số 9 (index 8)");
        assertTrue(HeroItemsLogic.isCompassSlot(8));
        assertFalse(HeroItemsLogic.isCompassSlot(4));
        assertTrue(HeroItemsLogic.isProtectedHotbarSlot(0));
        assertTrue(HeroItemsLogic.isProtectedHotbarSlot(4));
        assertTrue(HeroItemsLogic.isProtectedHotbarSlot(8));
        assertFalse(HeroItemsLogic.isProtectedHotbarSlot(5));
        for (int s = 0; s <= 4; s++) assertTrue(HeroItemsLogic.isLockedHotbarSlot(s));
        assertFalse(HeroItemsLogic.isLockedHotbarSlot(8), "ô 8 là La Bàn riêng, không phải ô kỹ năng/vũ khí");
    }

    @Test
    void raceGuiLayout54HasSevenSlots() {
        assertEquals(54, RaceGui.SIZE);
        assertEquals(7, RaceGui.RACE_SLOTS.length);
        Set<Integer> set = new HashSet<>();
        for (int s : RaceGui.RACE_SLOTS) {
            assertTrue(s >= 9 && s < 45);
            assertTrue(set.add(s));
        }
    }
}
