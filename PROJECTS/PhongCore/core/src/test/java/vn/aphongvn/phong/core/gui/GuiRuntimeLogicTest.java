package vn.aphongvn.phong.core.gui;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Hồi quy IDEA-0732/0743: ConfirmModal 3 mức rủi ro, PlayerSettings toggle không cần Bukkit. */
class GuiRuntimeLogicTest {

    @Test
    void confirmModalRiskLevelsAndSeparation() {
        assertEquals(250L, ConfirmModalScreen.debounceMs(ConfirmModalScreen.Risk.LOW));
        assertEquals(2000L, ConfirmModalScreen.debounceMs(ConfirmModalScreen.Risk.HIGH), "mức Nặng khóa 2s");
        assertTrue(ConfirmModalScreen.cancelSeparated(ConfirmModalScreen.Risk.HIGH), "Hủy cách Xác nhận >= 2 ô");
        assertTrue(ConfirmModalScreen.cancelSeparated(ConfirmModalScreen.Risk.LOW));
    }

    @Test
    void settingsTogglePersists() {
        java.util.Map<String, String> store = new java.util.HashMap<>();
        PlayerSettings ps = new PlayerSettings(
                (uuid, mod) -> store.get(uuid + ":" + mod),
                (uuid, d) -> store.put(uuid + ":" + mod(d), "{\"scoreboard\":" + d.scoreboard + "}"));
        java.util.UUID u = java.util.UUID.randomUUID();
        assertTrue(ps.get(u).scoreboard);
        assertTrue(ps.toggle(u, "scoreboard"));
        assertFalse(ps.get(u).scoreboard);
        assertTrue(ps.toggle(u, "vfx"));
        assertEquals("LOW", ps.get(u).vfx, "MEDIUM → LOW");
        assertTrue(ps.toggle(u, "vfx"));
        assertEquals("HIGH", ps.get(u).vfx);
        assertFalse(ps.toggle(u, "khong_ton_tai"));
    }

    private static String mod(PlayerSettings.Data d) { return "settings"; }
}
