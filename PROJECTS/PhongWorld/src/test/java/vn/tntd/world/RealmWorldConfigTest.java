package vn.tntd.world;

import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class RealmWorldConfigTest {
    @Test
    void configuredRealmWorldsMatchFiveRealmBootstrap() throws Exception {
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("config.yml")) {
            assertNotNull(in, "PhongWorld config.yml must be on test classpath");
            Map<?, ?> root = new Yaml().load(in);
            Map<?, ?> realms = (Map<?, ?>) root.get("realms");
            Map<String, String> expected = Map.of(
                    "hoaquason", "world_hoa_qua_son",
                    "longcung", "world_long_cung",
                    "diaphu", "world_dia_phu",
                    "thiendinh", "world_thien_dinh",
                    "taythien", "world_tay_thien"
            );
            for (var entry : expected.entrySet()) {
                Map<?, ?> realm = (Map<?, ?>) realms.get(entry.getKey());
                assertEquals(entry.getValue(), realm.get("world"), entry.getKey());
            }
            assertEquals("world", ((Map<?, ?>) realms.get("hub")).get("world"));
        }
    }
}
