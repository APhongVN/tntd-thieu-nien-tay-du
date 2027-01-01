package vn.tntd.craft;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Gate B — Craft 3 tầng: 5 Hải Đảo & Bí Cảnh (mỗi đảo 6 món), Tổng Hợp 8 món, Sự Kiện 4 món,
 * 5 tab tầng 1, tính "Đang có: X/Y (Túi + Kho)" xanh/đỏ, trạng thái chế tạo.
 */
class CraftStationGuiTest {

    @Test
    void fiveTabsAndFiveIslandsCatalog() {
        assertEquals(5, CraftStationGui.TAB_COUNT, "5 tab tầng 1: Tổng Hợp / 5 Đảo / Sự Kiện / Cường Hóa / Kho");
        assertEquals(12, CraftStationGui.MATERIAL_SLOT_COUNT);
        assertEquals(12, CraftStationGui.MATERIAL_SLOTS.length);
        Set<Integer> slots = new HashSet<>();
        for (int s : CraftStationGui.MATERIAL_SLOTS) {
            assertTrue(s >= 0 && s < 54, "slot trong khung 54: " + s);
            assertTrue(slots.add(s), "slot không trùng: " + s);
            assertFalse(s < 5, "không đè lên hàng tab: " + s);
            assertFalse(s >= 45, "không đè lên thanh đáy: " + s);
        }
        assertEquals("Tổng Hợp", CraftStationGui.tabName(CraftStationGui.TAB_GENERAL));
        assertEquals("5 Hải Đảo & Bí Cảnh", CraftStationGui.tabName(CraftStationGui.TAB_ISLANDS));
        assertEquals("Sự Kiện", CraftStationGui.tabName(CraftStationGui.TAB_EVENTS));
        assertEquals("Cường Hóa & Tái Chế", CraftStationGui.tabName(CraftStationGui.TAB_ENHANCE));
        assertEquals("Kho Nguyên Liệu", CraftStationGui.tabName(CraftStationGui.TAB_WAREHOUSE));

        assertEquals(5, CraftCatalog.ISLANDS.length);
        String[] expectedIslandIds = {"ngu_hanh_son", "dong_hai_long_cung", "hoa_diem_son", "han_bang_coc", "u_minh_dia_phu"};
        String[] expectedNames = {"Ngũ Hành Sơn", "Đông Hải Long Cung", "Hỏa Diệm Sơn", "Hàn Băng Cốc", "U Minh Địa Phủ"};
        for (int i = 0; i < 5; i++) {
            CraftCatalog.Island isl = CraftCatalog.ISLANDS[i];
            assertEquals(expectedIslandIds[i], isl.id);
            assertEquals(expectedNames[i], isl.name);
            List<CraftCatalog.ItemDef> list = CraftCatalog.inGroup(isl.id);
            assertTrue(list.size() >= 6 && list.size() <= 8, "Mỗi đảo 6–8 món: " + isl.name + " = " + list.size());
            for (CraftCatalog.ItemDef d : list) {
                assertFalse(d.stats.isEmpty(), "mỗi món có stats: " + d.id);
                boolean isFlagWeapon = d.type != null && d.type.toLowerCase(java.util.Locale.ROOT).contains("vũ khí");
                if (!isFlagWeapon) {
                    assertFalse(d.setBonus.isEmpty(), "mỗi món giáp/phụ kiện có set: " + d.id);
                }
                assertFalse(d.drops.isEmpty(), "mỗi món có nguồn rơi: " + d.id);
                assertFalse(d.materials.isEmpty(), "mỗi món có công thức: " + d.id);
            }
        }
        assertEquals(13, CraftCatalog.inGroup(CraftCatalog.GROUP_GENERAL).size(), "Tổng Hợp 13 món (8 gốc + 5 đan dược mới)");
        assertEquals(4, CraftCatalog.inGroup(CraftCatalog.GROUP_EVENT).size(), "Sự Kiện 4 món");
        assertEquals(47, CraftCatalog.all().size(), "Tổng 13 + 30 + 4 = 47 món");
        // ID mẫu yêu cầu bởi 22_
        assertNotNull(CraftCatalog.find("nhs_sword"));
        assertNotNull(CraftCatalog.find("lhc_trident"));
        assertNotNull(CraftCatalog.find("hds_blade"));
        assertNotNull(CraftCatalog.find("hbc_staff"));
        assertNotNull(CraftCatalog.find("ump_scythe"));
        assertNotNull(CraftCatalog.find("ev_tet_lantern"));
    }

    @Test
    void materialStatusCombinesBagAndWarehouseGreenRed() {
        CraftMath.MaterialStatus enough = CraftMath.status("YeuDanDat", 2, 2, 4);
        assertTrue(enough.enough);
        assertEquals(4, enough.have);
        assertEquals("§a", enough.color(), "đủ → xanh");
        assertTrue(enough.line().contains("Đang có: 4/4"));
        assertTrue(enough.line().contains("Túi: 2 · Kho: 2"));
        assertTrue(enough.line().contains("§a✔"));

        CraftMath.MaterialStatus short1 = CraftMath.status("YeuDanDat", 1, 1, 5);
        assertFalse(short1.enough);
        assertEquals(2, short1.have);
        assertEquals(3, short1.missing());
        assertEquals("§c", short1.color(), "thiếu → đỏ");
        assertTrue(short1.line().contains("Đang có: 2/5"));
        assertTrue(short1.line().contains("§c✖ thiếu 3"));

        Map<String, Integer> bag = Map.of("YeuDanDat", 2, "LongLuaHoaSon", 1);
        Map<String, Integer> wh = Map.of("YeuDanDat", 2, "LongLuaHoaSon", 2);
        Map<String, Integer> need = Map.of("YeuDanDat", 4, "LongLuaHoaSon", 3);
        assertTrue(CraftMath.canCraft(bag, wh, need), "gộp Túi + Kho đủ thì chế tạo được");
        assertEquals(0, CraftMath.missingKinds(bag, wh, need));
        assertEquals("§a✔ Có thể chế tạo ngay", CraftMath.statusText(bag, wh, need));

        Map<String, Integer> bagShort = Map.of("YeuDanDat", 1, "LongLuaHoaSon", 1);
        assertFalse(CraftMath.canCraft(bagShort, wh, need), "thiếu 1 loại không được chế tạo");
        assertEquals(1, CraftMath.missingKinds(bagShort, wh, need));
        assertEquals("§c✖ Thiếu 1 loại nguyên liệu", CraftMath.statusText(bagShort, wh, need));
        assertEquals(0, CraftMath.maxCrafts(bagShort, wh, need), "thiếu 1 nguyên liệu thì không chế tạo được lần nào");
        assertFalse(CraftMath.canCraft(bag, wh, Map.of()), "công thức rỗng fail-closed");
    }

    @Test
    void enhanceAtOrAboveSevenRequiresHighRiskConfirm() {
        assertFalse(EnhancePityLogic.needsConfirm(6));
        assertTrue(EnhancePityLogic.needsConfirm(7));
        assertTrue(EnhancePityLogic.needsConfirm(12));
        assertEquals(EnhancePityLogic.PITY_THRESHOLD_HIGH, EnhancePityLogic.thresholdFor(7));
        assertEquals(EnhancePityLogic.PITY_THRESHOLD_LOW, EnhancePityLogic.thresholdFor(6));
        assertEquals(100.0, EnhancePityLogic.effectiveChance(7, 0, 25));
        assertTrue(EnhancePityLogic.effectiveChance(7, 0, 24) < 100.0);
        assertEquals(7, EnhancePityLogic.levelAfterFailure(7, true));
        assertEquals(6, EnhancePityLogic.levelAfterFailure(7, false));
        assertEquals(3, EnhancePityLogic.levelAfterFailure(3, false));
    }

    @Test
    void craftIsAllOrNothingFailClosed() {
        Map<String, Integer> have = Map.of("DaoTien", 2, "LinhTuyen", 5);
        Map<String, Integer> need = Map.of("DaoTien", 3, "LinhTuyen", 2);
        assertFalse(CraftLogic.canCraft(have, need), "thiếu 1 nguyên liệu không được trừ dở dang");
        assertTrue(CraftLogic.canCraft(Map.of("DaoTien", 3, "LinhTuyen", 2), need));
        assertFalse(CraftLogic.canCraft(have, Map.of()), "công thức rỗng fail-closed");
        assertFalse(CraftLogic.canStartEnhanceAction(false, true, true), "Vault chưa sẵn sàng → không trừ gì");
        assertTrue(CraftLogic.canStartEnhanceAction(true, true, true));
        assertFalse(CraftLogic.canStartEnhanceAction(true, true, false), "đã +12 không cường hóa tiếp");
    }
}
