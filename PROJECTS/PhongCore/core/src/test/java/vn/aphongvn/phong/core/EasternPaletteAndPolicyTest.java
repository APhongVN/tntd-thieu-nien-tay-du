package vn.aphongvn.phong.core;

import org.junit.jupiter.api.Test;
import vn.aphongvn.phong.api.EasternPalette;
import vn.aphongvn.phong.api.PluginItemPolicy;

import static org.junit.jupiter.api.Assertions.*;

/** Gate B — palette 7 bậc hex Đông Phương & chặn item custom/locked khỏi shop, chợ. */
class EasternPaletteAndPolicyTest {

    @Test
    void easternPaletteSevenTiersExactHex() {
        assertEquals(7, EasternPalette.Rarity.values().length);
        assertEquals("#94A3B8", EasternPalette.Rarity.COMMON.hex());
        assertEquals("#34D399", EasternPalette.Rarity.UNCOMMON.hex());
        assertEquals("#38BDF8", EasternPalette.Rarity.RARE.hex());
        assertEquals("#C084FC", EasternPalette.Rarity.EPIC.hex());
        assertEquals("#FACC15", EasternPalette.Rarity.LEGENDARY.hex());
        assertEquals("#F472B6", EasternPalette.Rarity.MYTHIC.hex());
        assertEquals("#F43F5E", EasternPalette.Rarity.WARNING.hex());
        assertEquals(0x94A3B8, EasternPalette.parseHex("#94A3B8"));
        assertEquals(0xF43F5E, EasternPalette.parseHex("F43F5E"));
        assertEquals("Phàm Phẩm", EasternPalette.Rarity.COMMON.label());
        assertEquals("Tối Thượng", EasternPalette.Rarity.WARNING.label());
        assertEquals("#A855F7", EasternPalette.ACCENT_PURPLE_HEX);
        assertEquals("#FACC15", EasternPalette.ACCENT_GOLD_HEX);
        assertEquals("#38BDF8", EasternPalette.ACCENT_BLUE_HEX);
        assertEquals("#F472B6", EasternPalette.ACCENT_PINK_HEX);
        assertEquals("#F43F5E", EasternPalette.ACCENT_RED_HEX);
        assertEquals("#34D399", EasternPalette.ACCENT_JADE_HEX);
        assertEquals("#0F0A1A", EasternPalette.BG_DARK_HEX);
        for (EasternPalette.Rarity r : EasternPalette.Rarity.values()) {
            assertFalse(r.badge().contains("§l"));
            assertFalse(r.badge().contains("&l"));
            assertFalse(r.label().isBlank());
        }
    }

    @Test
    void tntdNamespacesAndLockKeysBlocked() {
        assertTrue(PluginItemPolicy.isTntdKey("tntd", "anything"));
        assertTrue(PluginItemPolicy.isTntdKey("phongcraft", "phong_item_id"));
        assertTrue(PluginItemPolicy.isTntdKey("phongskills", "phong_weapon"));
        assertTrue(PluginItemPolicy.isTntdKey("phongeconomy", "phong_eco_locked"));
        assertTrue(PluginItemPolicy.isLockKey("phongeconomy", "phong_eco_locked"));
        assertTrue(PluginItemPolicy.isLockKey("phongeconomy", "phong_eco_soulbound"));
        assertFalse(PluginItemPolicy.isLockKey("minecraft", "unbreakable"));
        assertFalse(PluginItemPolicy.isTntdKey("minecraft", "damage"));
    }
}
