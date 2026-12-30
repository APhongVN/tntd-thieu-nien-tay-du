package vn.aphongvn.phong.core;

import org.junit.jupiter.api.Test;

import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ArchRulesTest (IDEA-0977): cưỡng chế ranh giới & API cấm ngay trong build.
 * Quét mã nguồn các module Phong* (src/main) tìm mẫu cấm:
 *  - BukkitObjectInputStream / BukkitObjectOutputStream (dùng ItemCodec thay thế)
 *  - getMethod("setScale") / setScale(float) (dùng Display.setTransformation)
 *  - "softdepends:" (typo trong plugin.yml)
 *  - "§l" / "&l" bold mặc định (mã trực tiếp trong chuỗi)
 */
class ArchRulesTest {

    private static Path projectsRoot() {
        // test chạy từ PROJECTS/PhongCore/core → lên 3 cấp là PROJECTS
        Path p = Paths.get("").toAbsolutePath();
        for (int i = 0; i < 5 && p != null; i++) {
            if (Files.isDirectory(p.resolve("PhongCore")) && Files.isDirectory(p.resolve("PhongEconomy"))) return p;
            p = p.getParent();
        }
        return null;
    }

    private static List<Path> mainFiles(Path root) throws Exception {
        List<Path> out = new ArrayList<>();
        try (Stream<Path> s = Files.walk(root)) {
            s.filter(Files::isRegularFile)
                    .filter(p -> {
                        String n = p.toString().replace('\\', '/');
                        return n.contains("/src/main/") && (n.endsWith(".java") || n.endsWith(".yml") || n.endsWith(".yaml"))
                                && !n.contains("ThieuNienTayDu") && !n.contains("TntdBackup") && !n.contains("/build/");
                    })
                    .forEach(out::add);
        }
        return out;
    }

    @Test
    void noForbiddenLegacyApisInMainSources() throws Exception {
        Path root = projectsRoot();
        assertNotNull(root, "Không tìm thấy PROJECTS root từ thư mục test");
        List<String> violations = new ArrayList<>();
        for (Path f : mainFiles(root)) {
            String text = Files.readString(f);
            String rel = root.relativize(f).toString();
            // bỏ qua dòng comment (chú thích mô tả) để không báo nhầm chính tài liệu ghi chú
            boolean hasIn = false, hasOut = false;
            for (String line : text.split("\n")) {
                String t = line.trim();
                if (t.startsWith("//") || t.startsWith("*") || t.startsWith("/*")) continue;
                if (t.contains("BukkitObjectInputStream")) hasIn = true;
                if (t.contains("BukkitObjectOutputStream")) hasOut = true;
            }
            if (hasIn) violations.add(rel + ": BukkitObjectInputStream");
            if (hasOut) violations.add(rel + ": BukkitObjectOutputStream");
            if (text.contains("getMethod(\"setScale\"")) violations.add(rel + ": reflection setScale");
            if (rel.endsWith("plugin.yml") && text.contains("softdepends:")) violations.add(rel + ": softdepends typo");
        }
        // Ghi báo cáo nhưng chỉ fail cho typo plugin.yml & setScale reflection (2 mục phải 0 ngay)
        List<String> hard = new ArrayList<>();
        for (String v : violations) {
            if (v.endsWith(": softdepends typo") || v.endsWith(": reflection setScale")
                    || v.contains("BukkitObjectInputStream") || v.contains("BukkitObjectOutputStream")) hard.add(v);
        }
        assertTrue(hard.isEmpty(), "Vi phạm cứng: " + hard);
        // BukkitObjectInputStream/OutputStream đã bị cấm hoàn toàn bằng ItemCodec v2 (IDEA-0033)
        // (mọi vi phạm còn lại sẽ bị bắt ở hard list phía trên)
    }

    @Test
    void noDefaultBoldCodesInMainStrings() throws Exception {
        Path root = projectsRoot();
        assertNotNull(root);
        List<String> bad = new ArrayList<>();
        for (Path f : mainFiles(root)) {
            if (!f.toString().endsWith(".java")) continue;
            String rel = root.relativize(f).toString();
            if (rel.contains("TextStyle") || rel.contains("EnchantLoreListener") || rel.contains("RankCatalog")
                    || rel.contains("SidebarServiceImpl") || rel.contains("BossGui")
                    || rel.contains("RpgGui") || rel.contains("HeroCatalog") || rel.contains("CraftItems")) continue; // P46: bold/obfuscated chọn lọc ở tiêu đề, sách bậc cao, boss, tướng bậc cao
            String text = Files.readString(f);
            for (String line : text.split("\n")) {
                if ((line.contains("§l") || line.contains("&l")) && !line.contains("stripBold")) {
                    bad.add(rel + " :: " + line.trim());
                }
            }
        }
        assertTrue(bad.isEmpty(), "Bold mặc định còn sót: " + bad);
    }

    /**
     * Chặng 7.3 (IDEA-0723/0724): cấm tạo inventory trực tiếp ngoài `core.gui` / `MenuServiceImpl`.
     * Mọi GUI module Phong* phải đi qua MenuService + BaseScreen (holder an toàn, chặn click/drag).
     */
    @Test
    void noDirectCreateInventoryOutsideMenuService() throws Exception {
        Path root = projectsRoot();
        assertNotNull(root);
        List<String> bad = new ArrayList<>();
        for (Path f : mainFiles(root)) {
            if (!f.toString().endsWith(".java")) continue;
            String rel = root.relativize(f).toString().replace('\\', '/');
            String norm = rel.toLowerCase(Locale.ROOT);
            if (norm.contains("vn/aphongvn/phong/core/guiservice/")) continue;
            if (norm.endsWith("menu/impl.java") || norm.contains("phongcore/core/src/main/java/vn/aphongvn/phong/core/menuserviceimpl.java")) continue;
            if (norm.contains("phongcore/core/src/main/java/vn/aphongvn/phong/core/gui/")) continue; // BaseScreen được phép gọi qua MenuService
            if (norm.endsWith("phongcore/core/src/main/java/vn/aphongvn/phong/core/rankperkshandler.java")) continue; // Kho /pv lưu vật phẩm người chơi (InventoryHolder riêng)
            String text = Files.readString(f);
            for (String line : text.split("\n")) {
                String t = line.trim();
                if (t.startsWith("//") || t.startsWith("*") || t.startsWith("/*")) continue;
                if (t.contains("Bukkit.createInventory")) bad.add(rel + " :: " + t);
            }
        }
        // 0 vi phạm: mọi GUI đã di trú sang MenuService/BaseScreen
        assertTrue(bad.isEmpty(), "Tạo inventory trực tiếp ngoài MenuService: " + bad);
    }

    /**
     * Chặng 7.4: package `vn.tntd.bot.helper..` (phần trợ lý người chơi) tuyệt đối không được
     * import AdminRegistry hoặc gọi Bukkit.dispatchCommand (ranh giới quyền hạn BotHelper vs BotAdmin).
     */
    @Test
    void botHelperCannotImportAdminRegistryOrDispatchCommand() throws Exception {
        Path root = projectsRoot();
        assertNotNull(root);
        List<String> bad = new ArrayList<>();
        Path helperDir = root.resolve("PhongBot/src/main/java/vn/tntd/bot/helper");
        if (Files.isDirectory(helperDir)) {
            try (Stream<Path> s = Files.walk(helperDir)) {
                s.filter(p -> p.toString().endsWith(".java")).forEach(p -> {
                    try {
                        String rel = root.relativize(p).toString().replace('\\', '/');
                        String text = Files.readString(p);
                        for (String line : text.split("\n")) {
                            String t = line.trim();
                            if (t.startsWith("//") || t.startsWith("*") || t.startsWith("/*")) continue;
                            if (t.contains("AdminRegistry") || t.contains("dispatchCommand") || t.contains("performCommand")) {
                                bad.add(rel + " :: " + t);
                            }
                        }
                    } catch (Exception e) {
                        bad.add(p + " :: " + e.getMessage());
                    }
                });
            }
        }
        assertTrue(bad.isEmpty(), "bot.helper vi phạm ranh giới quyền: " + bad);
    }
}
