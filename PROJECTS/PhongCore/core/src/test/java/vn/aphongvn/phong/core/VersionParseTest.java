package vn.aphongvn.phong.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VersionParseTest {

    @Test
    void parsesPaperVersions() {
        assertTrue(PhongCore.isModernVersion("1.21.11-R0.1-SNAPSHOT"));
        assertTrue(PhongCore.isModernVersion("1.21.4-R0.1-SNAPSHOT"));
        assertFalse(PhongCore.isModernVersion("1.16.5-R0.1-SNAPSHOT"));
        assertFalse(PhongCore.isModernVersion("1.20.1-R0.1-SNAPSHOT"));
        assertFalse(PhongCore.isModernVersion("1.20.4-R0.1-SNAPSHOT"));
        assertEquals(21, PhongCore.parseVersion("1.21.11-R0.1-SNAPSHOT")[1]);
    }
}
