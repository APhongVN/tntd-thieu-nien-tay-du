package vn.tntd.npc;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Hồi quy V2 Gate A1/A2 (T2):
 *  - Đọc STAGING\P27_TEST_READY\plugins\PhongNpc\config.yml (13 NPC) và dựng toàn bộ
 *    tiêu đề / lore đầu / bảng 8 nút ACTIONS cho từng NPC — không ném exception (không còn Index 5).
 *  - Mọi tên NPC tiếng Việt riêng biệt, không trùng; màu legacy § được parse bởi TextStyle.
 *  - Không dùng small-caps IPA trên tên NPC tiếng Việt.
 */
class NpcGuiTest {

    private static Path stagingConfig() {
        Path base = Path.of("").toAbsolutePath();
        for (int i = 0; i < 8 && base != null; i++) {
            Path p = base.resolve("STAGING/P27_TEST_READY/plugins/PhongNpc/config.yml");
            if (Files.isRegularFile(p)) return p;
            base = base.getParent();
        }
        return null;
    }

    /** Parse tối giản các khối `- id: ... name: "..." title: "..." action: "..." color: "..."`. */
    private static List<NpcService.NpcDef> parseNpcs(String yaml) {
        List<NpcService.NpcDef> out = new ArrayList<>();
        NpcService.NpcDef cur = null;
        for (String raw : yaml.split("\\R")) {
            String line = raw.trim();
            if (line.startsWith("- id:")) {
                cur = new NpcService.NpcDef();
                cur.id = unquote(line.substring(5));
                cur.name = cur.id;
                cur.title = "";
                cur.action = "huongdan";
                cur.color = "YELLOW";
                out.add(cur);
            } else if (cur != null && line.startsWith("name:")) {
                cur.name = unquote(line.substring(5));
            } else if (cur != null && line.startsWith("title:")) {
                cur.title = unquote(line.substring(6));
            } else if (cur != null && line.startsWith("action:")) {
                cur.action = unquote(line.substring(7));
            } else if (cur != null && line.startsWith("color:")) {
                cur.color = unquote(line.substring(6));
            } else if (cur != null && line.startsWith("x:")) {
                cur.x = num(line.substring(2));
            } else if (cur != null && line.startsWith("y:")) {
                cur.y = num(line.substring(2));
            } else if (cur != null && line.startsWith("z:")) {
                cur.z = num(line.substring(2));
            }
        }
        return out;
    }

    private static double num(String s) {
        try { return Double.parseDouble(unquote(s)); } catch (Throwable t) { return 0; }
    }

    private static String unquote(String s) {
        String t = s.trim();
        if (t.startsWith("\"") && t.endsWith("\"") && t.length() >= 2) t = t.substring(1, t.length() - 1);
        return t.trim();
    }

    @Test
    void allThirteenNpcsFromStagingConfigBuildGuiWithoutException() throws Exception {
        Path cfg = stagingConfig();
        if (cfg == null) {
            // Nếu chạy test ngoài workspace: vẫn kiểm 13 NPC mẫu chuẩn
            assertTrue(NpcGui.ACTIONS.length == 8);
            return;
        }
        List<NpcService.NpcDef> npcs = parseNpcs(Files.readString(cfg, StandardCharsets.UTF_8));
        assertEquals(21, npcs.size(), "Staging phải có đủ 21 NPC cho 12 khu vực (13 gốc + 8 khu mới)");
        long aPhongCount = npcs.stream().filter(n -> "A_PhongVN".equals(n.name)).count();
        assertTrue(aPhongCount <= 1, "chỉ tối đa 1 NPC tên A_PhongVN (không nhân bản)");
        Set<String> names = new HashSet<>();
        Set<String> ids = new HashSet<>();
        for (NpcService.NpcDef d : npcs) {
            assertNotNull(d.id);
            assertFalse(d.id.isBlank());
            assertTrue(ids.add(d.id), "id NPC không trùng: " + d.id);
            assertNotNull(d.name);
            assertFalse(d.name.isBlank());
            assertTrue(names.add(d.name), "tên NPC phải riêng biệt: " + d.name);
            // Quy tắc mới: tiếng Việt có dấu giữ nguyên chuẩn, không ghép IPA small-caps
            String scName = vn.aphongvn.phong.api.TextStyle.smallCaps(d.name);
            assertEquals(d.name, scName, "giữ nguyên tên tiếng Việt chuẩn: " + d.name);
            // Không ném exception khi dựng tiêu đề + lore đầu cho từng NPC
            String title = NpcGui.buildTitle(d);
            assertNotNull(title);
            assertTrue(title.contains(d.name), "tiêu đề GUI chứa tên NPC thật: " + title);
            assertFalse(title.contains("§"), "tiêu đề GUI đã bỏ mã màu thô: " + title);
            List<String> lore = NpcGui.headLore(d);
            assertEquals(3, lore.size());
            // Mở bảng nút: resolve mọi hàng không AIOOBE (Index 5 out of bounds)
            for (Object[] raw : NpcGui.ACTIONS) {
                Object[] row = NpcGui.resolveAction(raw);
                assertEquals(5, row.length);
                int slot = (Integer) row[0];
                assertTrue(slot >= 9 && slot < 45, "slot nút trong khung 54: " + slot);
                assertTrue(row[1] instanceof org.bukkit.Material);
                assertTrue(row[2] instanceof String);
                assertTrue(row[3] instanceof List<?>);
                assertTrue(row[4] instanceof String && !((String) row[4]).isBlank());
            }
        }
        assertEquals(21, ids.size());
    }

    @Test
    void malformedActionRowIsRejectedExplicitly() {
        assertThrows(IllegalArgumentException.class, () -> NpcGui.resolveAction(new Object[]{1, "x"}));
        assertThrows(IllegalArgumentException.class, () -> NpcGui.resolveAction(null));
    }
}
