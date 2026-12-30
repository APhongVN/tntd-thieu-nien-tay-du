package vn.aphongvn.phong.core;

import org.junit.jupiter.api.Test;
import vn.aphongvn.phong.api.LoreComposer;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class EnchantLoreFormatTest {

    @Test
    void miniMessageKeepsColorsWithoutLeakingTagsOrBold() {
        String out = EnchantLoreListener.miniToLegacy("<dark_red>Xuất Huyết <gray>cấp <#FACC15>III");
        assertTrue(out.contains("§4Xuất Huyết"), out);
        assertTrue(out.contains("§7cấp "), out);
        assertTrue(out.contains("§x§f§a§c§c§1§5III"), out);
        assertFalse(out.contains("<"), out);
        assertFalse(out.contains(">"), out);
        assertFalse(out.contains("§l"), out);
        assertEquals("Xuất Huyết cấp III", LoreComposer.stripColors(out));
    }

    @Test
    void buildsTierSortedBlockWithHeaderAndFooterWhenTailExists() {
        Map<String, EnchantLoreListener.MetaDef> defs = Map.of(
                "abiding", new EnchantLoreListener.MetaDef("abiding", "§6Bất Hoại", "Bất Hoại", 1, EnchantLoreListener.Tier.MYTHIC, "se_book_mythic"),
                "bleed", new EnchantLoreListener.MetaDef("bleed", "§4Xuất Huyết", "Xuất Huyết", 3, EnchantLoreListener.Tier.EPIC, "se_book_epic"),
                "xpboost", new EnchantLoreListener.MetaDef("xpboost", "§aTụ Linh", "Tụ Linh", 5, EnchantLoreListener.Tier.UNCOMMON, "se_book_uncommon")
        );
        List<String> block = EnchantLoreListener.buildEnchantBlock(
                Map.of("xpboost", 3, "bleed", 2, "abiding", 1), defs, true);
        assertEquals(5, block.size(), "header + 3 enchants + footer: " + block);
        assertTrue(block.get(0).contains("Phù Chú"));
        assertTrue(block.get(1).contains("Bất Hoại"), "Thần Phẩm phải đứng đầu: " + block);
        assertTrue(block.get(2).contains("Xuất Huyết") && block.get(2).contains("II"), block.toString());
        assertTrue(block.get(3).contains("Tụ Linh") && block.get(3).contains("III"), block.toString());
        assertTrue(block.get(4).contains("─"));
        for (String s : block) assertFalse(s.contains("§l"));
    }

    @Test
    void romanNumeralsAndBookModelsWork() {
        assertEquals("I", EnchantLoreListener.toRoman(1));
        assertEquals("IV", EnchantLoreListener.toRoman(4));
        assertEquals("V", EnchantLoreListener.toRoman(5));
        assertEquals("se_book_fire", EnchantLoreListener.resolveBookModel("samadhi_flame", EnchantLoreListener.Tier.EPIC, "ATTACK_ENTITY"));
        assertEquals("se_book_blood", EnchantLoreListener.resolveBookModel("bleed", EnchantLoreListener.Tier.RARE, "ATTACK_ENTITY"));
        assertEquals("se_book_ice", EnchantLoreListener.resolveBookModel("frostbite", EnchantLoreListener.Tier.RARE, "ATTACK_ENTITY"));
    }
}
