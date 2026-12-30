package vn.tntd.ops;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Logic thuần dựng Resource Pack chuẩn Paper/Minecraft 1.21.11 — ISSUE-019; IDEA-0761..0763, 0783.
 * - pack.mcmeta: pack_format 75 + min_format/max_format (không đè vanilla).
 * - Namespace riêng `assets/tntd/...` (items/ + models/item/ + textures/item/), KHÔNG ghi đè texture vanilla.
 *
 * Chặng 7.1 (sửa lỗi thật 22:36:43 — server chỉ phục vụ 23 entry / 7606 B trong khi PACK_DIST đủ 200 entry / 60821 B):
 * buildZip ưu tiên đóng gói NGUYÊN gói đã dựng sẵn `PACK_DIST/tntd_pack_full.zip` (200 entry) nếu có;
 * nếu không có mới dựng tối thiểu từ thư mục assets (7 icon cũ).
 */
public final class ResourcePackLogic {

    public static final int PACK_FORMAT = 75; // MC 1.21.11
    public static final int MIN_FORMAT_MAJOR = 75;
    public static final int MAX_FORMAT_MAJOR = 75;
    public static final int MAX_FORMAT_MINOR = 255;

    /** Lưu tên file nguồn và tên item đích (namespace tntd). */
    public static final String[][] ICONS = {
            {"bagua_halo.png", "bagua_halo"},
            {"bodhi_bead.png", "bodhi_bead"},
            {"celestial_token.png", "celestial_token"},
            {"demon_seal.png", "demon_seal"},
            {"dragon_pearl.png", "dragon_pearl"},
            {"hell_decree.png", "hell_decree"},
            {"ruyi_jingu_bang.png", "ruyi_jingu_bang"}
    };

    private ResourcePackLogic() {}

    public static String mcmetaJson() {
        return "{\n" +
                "  \"pack\": {\n" +
                "    \"pack_format\": " + PACK_FORMAT + ",\n" +
                "    \"min_format\": [" + MIN_FORMAT_MAJOR + ", 0],\n" +
                "    \"max_format\": [" + MAX_FORMAT_MAJOR + ", " + MAX_FORMAT_MINOR + "],\n" +
                "    \"description\": \"§6Thiếu Niên Tây Du §7— gói tài nguyên gốc (tùy chọn)\"\n" +
                "  }\n" +
                "}\n";
    }

    public static String texturePath(String itemName) {
        return "assets/tntd/textures/item/" + itemName + ".png";
    }

    public static String itemDefPath(String itemName) {
        return "assets/tntd/items/" + itemName + ".json";
    }

    public static String modelPath(String itemName) {
        return "assets/tntd/models/item/" + itemName + ".json";
    }

    /** Định nghĩa item 1.21.4+ (assets/tntd/items/<name>.json). */
    public static String itemDefJson(String itemName) {
        return "{\"model\":{\"type\":\"minecraft:model\",\"model\":\"tntd:item/" + itemName + "\"}}\n";
    }

    /** Model item kế thừa generated texture riêng (assets/tntd/models/item/<name>.json). */
    public static String modelJson(String itemName) {
        return "{\"parent\":\"minecraft:item/generated\",\"textures\":{\"layer0\":\"tntd:item/" + itemName + "\"}}\n";
    }

    /**
     * Đóng gói NGUYÊN gói dựng sẵn (ưu tiên) hoặc dựng tối thiểu từ thư mục assets.
     * Trả về true nếu zip có ít nhất pack.mcmeta + 1 entry khác.
     */
    public static boolean buildZip(File assetsDir, File out, String mcmeta) throws IOException {
        // 1. Ưu tiên gói Full 200 entry đã dựng bởi SCRIPTS/build_pack.py (cùng thư mục cha hoặc PACK_DIST)
        File full = findPrebuiltFull(assetsDir);
        if (full != null && full.isFile() && full.length() > 10_000) {
            if (out.exists()) out.delete();
            Files.copy(full.toPath(), out.toPath());
            return true;
        }
        // 2. Fallback: dựng tối thiểu từ PACK_PREVIEW (7 icon + gui_panel)
        int textures = 0;
        try (ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(out.toPath()))) {
            zos.putNextEntry(new ZipEntry("pack.mcmeta"));
            zos.write(mcmeta.getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();
            for (String[] icon : ICONS) {
                File src = new File(assetsDir, icon[0]);
                if (!src.isFile()) continue;
                String name = icon[1];
                zos.putNextEntry(new ZipEntry(texturePath(name)));
                Files.copy(src.toPath(), zos);
                zos.closeEntry();
                zos.putNextEntry(new ZipEntry(itemDefPath(name)));
                zos.write(itemDefJson(name).getBytes(StandardCharsets.UTF_8));
                zos.closeEntry();
                zos.putNextEntry(new ZipEntry(modelPath(name)));
                zos.write(modelJson(name).getBytes(StandardCharsets.UTF_8));
                zos.closeEntry();
                textures++;
            }
            File gui = new File(assetsDir, "gui_panel.png");
            if (gui.isFile()) {
                zos.putNextEntry(new ZipEntry("assets/tntd/textures/gui/gui_panel.png"));
                Files.copy(gui.toPath(), zos);
                zos.closeEntry();
            }
        }
        return textures > 0;
    }

    /** Tìm gói Full 200 entry đã dựng (đường dẫn zip trực tiếp hoặc PACK_DIST/tntd_pack_full.zip). */
    public static File findPrebuiltFull(File assetsDir) {
        if (assetsDir == null) return null;
        try {
            // Cấu hình V2: assets-dir có thể trỏ THẲNG vào file zip gói Full
            if (assetsDir.isFile() && assetsDir.getName().toLowerCase().endsWith(".zip") && assetsDir.length() > 10_000) {
                return assetsDir;
            }
        } catch (Throwable ignored) { /* thử tiếp */ }
        File[] candidates = {
                new File(assetsDir.getParentFile(), "P27_TEST_READY/PACK_DIST/tntd_pack_full.zip"),
                new File(assetsDir.getParentFile(), "PACK_DIST/tntd_pack_full.zip"),
                new File(assetsDir, "../P27_TEST_READY/PACK_DIST/tntd_pack_full.zip"),
                new File(assetsDir, "../../P27_TEST_READY/PACK_DIST/tntd_pack_full.zip"),
                new File(assetsDir.getAbsoluteFile().getParentFile().getParentFile(), "PACK_DIST/tntd_pack_full.zip"),
                new File("PACK_DIST/tntd_pack_full.zip"),
                new File("../PACK_DIST/tntd_pack_full.zip")
        };
        for (File f : candidates) {
            try {
                if (f != null && f.isFile() && f.length() > 10_000) return f;
            } catch (Throwable ignored) { /* thử tiếp */ }
        }
        return null;
    }

    public static byte[] readAll(Path p) throws IOException {
        try (InputStream in = Files.newInputStream(p)) {
            return in.readAllBytes();
        }
    }
}
