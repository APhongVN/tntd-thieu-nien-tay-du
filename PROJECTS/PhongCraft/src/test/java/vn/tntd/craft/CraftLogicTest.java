package vn.tntd.craft;

import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.*;

/** Hồi quy ISSUE-017 / IDEA-0057: khóa cường hóa theo từng người chơi, nguyên liệu tiêu hao không gắn UUID. */
class CraftLogicTest {

    @Test
    void perPlayerEnhanceLockNotGlobal() {
        Set<UUID> active = ConcurrentHashMap.newKeySet();
        UUID a = UUID.randomUUID(), b = UUID.randomUUID();
        assertTrue(CraftLogic.canStartEnhance(active, a));
        assertFalse(CraftLogic.canStartEnhance(active, a), "cùng người chơi không vào lần 2");
        assertTrue(CraftLogic.canStartEnhance(active, b), "người khác không bị chặn bởi khóa của A (sửa enhancing toàn cục)");
        CraftLogic.finishEnhance(active, a);
        assertTrue(CraftLogic.canStartEnhance(active, a), "sau khi xong được làm lại");
    }

    @Test
    void failClosedWhenVaultMissingOrNotEnhanceable() {
        assertFalse(CraftLogic.canStartEnhanceAction(false, true, true), "Vault thiếu → chặn, 0 mất đồ/tiền");
        assertFalse(CraftLogic.canStartEnhanceAction(true, false, true));
        assertFalse(CraftLogic.canStartEnhanceAction(true, true, false));
        assertTrue(CraftLogic.canStartEnhanceAction(true, true, true));
    }

    @Test
    void allOrNothingCraftChecksWholeMaterialSet() {
        var have = java.util.Map.of("DaoTien", 3, "LinhTuyen", 1);
        var need = java.util.Map.of("DaoTien", 3, "LinhTuyen", 2);
        assertFalse(CraftLogic.canCraft(have, need), "thiếu 1 nguyên liệu → không được trừ dở dang");
        assertTrue(CraftLogic.canCraft(java.util.Map.of("DaoTien", 4, "LinhTuyen", 2), need));
        assertFalse(CraftLogic.canCraft(have, java.util.Map.of()));
    }

    @Test
    void consumableMaterialsDoNotNeedUniqueUuid() {
        assertFalse(CraftLogic.materialShouldHaveUniqueUuid(false), "nguyên liệu tiêu hao không gắn UUID → stack được");
        assertTrue(CraftLogic.materialShouldHaveUniqueUuid(true), "trang bị độc bản cần UUID để phân biệt");
    }
}
