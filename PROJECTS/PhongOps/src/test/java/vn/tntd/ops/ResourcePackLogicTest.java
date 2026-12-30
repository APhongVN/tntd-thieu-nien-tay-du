package vn.tntd.ops;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipFile;

import static org.junit.jupiter.api.Assertions.*;

/** Hồi quy ISSUE-019 / IDEA-0761..0763, 0783: pack 1.21.11 đúng format 75, namespace tntd không đè vanilla. */
class ResourcePackLogicTest {

    @Test
    void mcmetaHasFormat75AndMinMax(@TempDir Path dir) throws Exception {
        File zip = dir.resolve("pack.zip").toFile();
        ResourcePackLogic.buildZip(dir.toFile(), zip, ResourcePackLogic.mcmetaJson());
        try (ZipFile z = new ZipFile(zip)) {
            var e = z.getEntry("pack.mcmeta");
            assertNotNull(e, "phải có pack.mcmeta");
            String meta = new String(z.getInputStream(e).readAllBytes(), StandardCharsets.UTF_8);
            assertTrue(meta.contains("\"pack_format\": 75"), "pack_format 75");
            assertTrue(meta.contains("\"min_format\": [75, 0]"), "min_format [75,0]");
            assertTrue(meta.contains("\"max_format\": [75, 255]"), "max_format [75,255]");
            assertFalse(meta.contains("§l"), "không còn §l mặc định");
        }
    }

    @Test
    void namespaceTntdNeverOverridesVanilla(@TempDir Path dir) throws Exception {
        // tạo 2 asset giả
        Files.writeString(dir.resolve("bagua_halo.png"), "PNG-BAGUA");
        Files.writeString(dir.resolve("dragon_pearl.png"), "PNG-DRAGON");
        File zip = dir.resolve("pack.zip").toFile();
        assertTrue(ResourcePackLogic.buildZip(dir.toFile(), zip, ResourcePackLogic.mcmetaJson()));
        try (ZipFile z = new ZipFile(zip)) {
            assertNotNull(z.getEntry("assets/tntd/textures/item/bagua_halo.png"));
            assertNotNull(z.getEntry("assets/tntd/items/bagua_halo.json"));
            assertNotNull(z.getEntry("assets/tntd/models/item/bagua_halo.json"));
            assertNotNull(z.getEntry("assets/tntd/textures/item/dragon_pearl.png"));
            // Không được có bất kỳ entry nào dưới assets/minecraft/ (tránh đè vanilla)
            var en = z.entries();
            while (en.hasMoreElements()) {
                String name = en.nextElement().getName();
                assertFalse(name.startsWith("assets/minecraft/"), "Không được ghi đè vanilla: " + name);
            }
        }
    }

    @Test
    void itemDefAndModelJsonUseTntdNamespace() {
        String def = ResourcePackLogic.itemDefJson("bagua_halo");
        String model = ResourcePackLogic.modelJson("bagua_halo");
        assertTrue(def.contains("\"type\":\"minecraft:model\""));
        assertTrue(def.contains("\"model\":\"tntd:item/bagua_halo\""));
        assertTrue(model.contains("\"layer0\":\"tntd:item/bagua_halo\""));
        assertTrue(model.contains("\"parent\":\"minecraft:item/generated\""));
    }

    @Test
    void prebuiltFullZipPathIsUsedDirectly(@TempDir Path dir) throws Exception {
        // V2 T8: assets-dir trỏ thẳng tới tntd_pack_full.zip (>10KB) → buildZip copy nguyên gói
        File full = dir.resolve("tntd_pack_full.zip").toFile();
        byte[] payload = new byte[12_000];
        for (int i = 0; i < payload.length; i++) payload[i] = (byte) (i % 251);
        Files.write(full.toPath(), payload);
        File out = dir.resolve("out.zip").toFile();
        assertTrue(ResourcePackLogic.buildZip(full, out, ResourcePackLogic.mcmetaJson()));
        assertEquals(full.length(), out.length(), "copy nguyên gói Full có sẵn");
        assertSame(full, ResourcePackLogic.findPrebuiltFull(full), "nhận đúng file zip trực tiếp");
    }

    @Test
    void emptyAssetsStillProducesPackWithMeta(@TempDir Path dir) throws Exception {
        File zip = dir.resolve("empty.zip").toFile();
        assertFalse(ResourcePackLogic.buildZip(dir.toFile(), zip, ResourcePackLogic.mcmetaJson()), "không có asset → false");
        assertTrue(zip.length() > 0, "nhưng vẫn có zip với pack.mcmeta");
    }
}
