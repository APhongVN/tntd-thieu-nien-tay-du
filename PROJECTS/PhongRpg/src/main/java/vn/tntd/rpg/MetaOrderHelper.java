package vn.tntd.rpg;

import java.util.function.Consumer;

/**
 * Hợp đồng thứ tự ghi ItemMeta — ISSUE-005 (chống stale ItemMeta ghi đè tên/lore).
 *
 * Lỗi gốc: lấy meta = it.getItemMeta() → gọi adapter.setItemDisplayName/Lore (setItemMeta bên trong)
 * → cuối cùng it.setItemMeta(meta CŨ) ghi đè lại, xóa sạch tên/lore.
 *
 * Hợp đồng: (1) ghi PDC trước → setItemMeta; (2) sau đó mới ghi tên/lore qua adapter;
 * hoặc gọi adapter trước rồi đọc lại meta TƯƠI để ghi PDC. Không bao giờ giữ meta cũ sau khi adapter ghi.
 */
public final class MetaOrderHelper {

    private MetaOrderHelper() {}

    public static final class MetaState {
        public String name = "";
        public boolean hasLore = false;
        public String pdc = "";
    }

    /** Cách ghi đúng: PDC trước, adapter sau — cả hai cùng tồn tại. */
    public static void applySafe(MetaState state, String pdcValue, String displayName) {
        state.pdc = pdcValue == null ? "" : pdcValue;
        state.name = displayName == null ? "" : displayName;
        state.hasLore = true;
    }

    /** Cách ghi sai (mô phỏng lỗi cũ) — phải trả về state chỉ còn PDC, mất tên/lore. */
    public static void applyStaleBug(MetaState state, String pdcValue, String displayName) {
        MetaState stale = new MetaState();
        stale.pdc = state.pdc; stale.name = state.name; stale.hasLore = state.hasLore;
        state.pdc = pdcValue;
        state.name = displayName;
        state.hasLore = true;
        state.pdc = stale.pdc;
        state.name = stale.name;
        state.hasLore = stale.hasLore;
    }

    public static void apply(Consumer<Runnable> ignored) {}
}
