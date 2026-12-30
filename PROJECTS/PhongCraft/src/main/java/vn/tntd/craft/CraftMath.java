package vn.tntd.craft;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * CraftMath — luật thuần cho luồng chế tạo 3 tầng (Gate B).
 * Gộp số lượng Túi + Kho, tính trạng thái Đang có: X/Y (xanh/đỏ) để test không cần Bukkit.
 */
public final class CraftMath {

    private CraftMath() {}

    /** Kết quả tính 1 nguyên liệu cần. */
    public static final class MaterialStatus {
        public final String id;
        public final int bag;
        public final int warehouse;
        public final int have;
        public final int need;
        public final boolean enough;

        public MaterialStatus(String id, int bag, int warehouse, int need) {
            this.id = id;
            this.bag = Math.max(0, bag);
            this.warehouse = Math.max(0, warehouse);
            this.have = this.bag + this.warehouse;
            this.need = Math.max(1, need);
            this.enough = this.have >= this.need;
        }

        public int missing() { return Math.max(0, need - have); }
        /** Màu legacy xanh nếu đủ, đỏ nếu thiếu. */
        public String color() { return enough ? "§a" : "§c"; }
        /** Dòng chuẩn theo yêu cầu Gate B: "Đang có: X/Y (Túi + Kho)". */
        public String line() {
            return color() + "Đang có: " + have + "/" + need
                    + " §8(Túi: " + bag + " · Kho: " + warehouse + ")"
                    + (enough ? " §a✔" : " §c✖ thiếu " + missing());
        }
    }

    public static int total(int bag, int warehouse) {
        return Math.max(0, bag) + Math.max(0, warehouse);
    }

    public static int missing(int have, int need) {
        return Math.max(0, Math.max(1, need) - Math.max(0, have));
    }

    public static MaterialStatus status(String id, int bag, int warehouse, int need) {
        return new MaterialStatus(id, bag, warehouse, need);
    }

    /** Tính trạng thái cho toàn bộ công thức từ 2 bản đồ số lượng túi và kho. */
    public static List<MaterialStatus> statuses(Map<String, Integer> bag, Map<String, Integer> warehouse,
                                                Map<String, Integer> need) {
        List<MaterialStatus> list = new ArrayList<>();
        if (need == null) return list;
        for (Map.Entry<String, Integer> e : need.entrySet()) {
            int b = bag == null ? 0 : bag.getOrDefault(e.getKey(), 0);
            int w = warehouse == null ? 0 : warehouse.getOrDefault(e.getKey(), 0);
            list.add(new MaterialStatus(e.getKey(), b, w, e.getValue()));
        }
        return list;
    }

    /** Tổng số loại nguyên liệu còn thiếu. */
    public static int missingKinds(Map<String, Integer> bag, Map<String, Integer> warehouse, Map<String, Integer> need) {
        int n = 0;
        for (MaterialStatus s : statuses(bag, warehouse, need)) if (!s.enough) n++;
        return n;
    }

    public static boolean canCraft(Map<String, Integer> bag, Map<String, Integer> warehouse, Map<String, Integer> need) {
        if (need == null || need.isEmpty()) return false;
        for (MaterialStatus s : statuses(bag, warehouse, need)) if (!s.enough) return false;
        return true;
    }

    /** Trạng thái tổng hợp cho Tier 2: Đủ chế tạo ngay hay thiếu bao nhiêu loại. */
    public static String statusText(Map<String, Integer> bag, Map<String, Integer> warehouse, Map<String, Integer> need) {
        int miss = missingKinds(bag, warehouse, need);
        if (miss == 0) return "§a✔ Có thể chế tạo ngay";
        return "§c✖ Thiếu " + miss + " loại nguyên liệu";
    }

    /** Tính số lần chế tạo tối đa từ nguồn túi + kho. */
    public static int maxCrafts(Map<String, Integer> bag, Map<String, Integer> warehouse, Map<String, Integer> need) {
        if (need == null || need.isEmpty()) return 0;
        int max = Integer.MAX_VALUE;
        for (Map.Entry<String, Integer> e : need.entrySet()) {
            int have = total(bag == null ? 0 : bag.getOrDefault(e.getKey(), 0),
                    warehouse == null ? 0 : warehouse.getOrDefault(e.getKey(), 0));
            int n = e.getValue() <= 0 ? 0 : have / e.getValue();
            if (n < max) max = n;
        }
        return max == Integer.MAX_VALUE ? 0 : Math.max(0, max);
    }
}
