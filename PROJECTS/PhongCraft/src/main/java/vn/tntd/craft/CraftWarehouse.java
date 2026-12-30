package vn.tntd.craft;

import com.google.gson.Gson;
import vn.aphongvn.phong.core.PhongCore;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * CraftWarehouse — kho nguyên liệu bền vững trong bảng module_data khóa `craft_warehouse`.
 * Dùng chung bởi CraftStationGui (tầng 3, tab Kho) và CraftService (chế tạo gộp túi + kho).
 */
public final class CraftWarehouse {

    public static final String MODULE = "craft_warehouse";
    private static final Gson GSON = new Gson();

    private final PhongCore core;

    public CraftWarehouse(PhongCore core) {
        this.core = core;
    }

    public Map<String, Integer> all(UUID uuid) {
        Map<String, Integer> out = new LinkedHashMap<>();
        if (uuid == null || core == null || core.database() == null) return out;
        try {
            String json = core.database().get(uuid, MODULE);
            if (json != null && !json.isEmpty()) {
                @SuppressWarnings("unchecked")
                Map<String, Double> m = GSON.fromJson(json, Map.class);
                if (m != null) {
                    for (var e : m.entrySet()) {
                        if (e.getKey() != null && e.getValue() != null) {
                            int v = (int) Math.round(e.getValue());
                            if (v > 0) out.put(e.getKey(), v);
                        }
                    }
                }
            }
        } catch (Throwable t) {
            vn.aphongvn.phong.api.Diag.warn("CraftWarehouse.all", t);
        }
        return out;
    }

    public int count(UUID uuid, String matId) {
        if (matId == null) return 0;
        return all(uuid).getOrDefault(matId, 0);
    }

    public int total(UUID uuid) {
        int t = 0;
        for (int v : all(uuid).values()) t += Math.max(0, v);
        return t;
    }

    public void add(UUID uuid, String matId, int amount) {
        if (uuid == null || matId == null || amount <= 0) return;
        Map<String, Integer> wh = all(uuid);
        wh.merge(matId, amount, Integer::sum);
        save(uuid, wh);
    }

    /** Trừ tối đa amount có trong kho; trả về số lượng đã trừ thực tế. */
    public int remove(UUID uuid, String matId, int amount) {
        if (uuid == null || matId == null || amount <= 0) return 0;
        Map<String, Integer> wh = all(uuid);
        int have = wh.getOrDefault(matId, 0);
        int take = Math.min(have, amount);
        if (take <= 0) return 0;
        if (have - take <= 0) wh.remove(matId);
        else wh.put(matId, have - take);
        save(uuid, wh);
        return take;
    }

    private void save(UUID uuid, Map<String, Integer> wh) {
        if (uuid == null || core == null || core.database() == null) return;
        try {
            core.database().put(uuid, MODULE, GSON.toJson(wh));
        } catch (Throwable t) {
            vn.aphongvn.phong.api.Diag.warn("CraftWarehouse.save", t);
        }
    }
}
