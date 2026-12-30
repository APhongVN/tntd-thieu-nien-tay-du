package vn.aphongvn.phong.api;

import java.util.ArrayList;
import java.util.List;

/**
 * Bố cục màn hình chuẩn + debouncer chống double-click — IDEA-0723, 0724, 0742, 0743.
 * Hàng đáy cố định: 45 = trang trước, 46 = trang sau, 49 = trang giữa/info, 52 = Nhận tất cả/Lọc, 53 = Đóng.
 */
public final class ScreenLayout {

    private ScreenLayout() {}

    public static final int ROW_BOTTOM_START = 45;
    public static final int SLOT_PREV = 45;
    public static final int SLOT_NEXT = 46;
    public static final int SLOT_LOBBY = 48;
    public static final int SLOT_CENTER = 49;
    public static final int SLOT_ACTION = 50;
    public static final int SLOT_CLOSE = 53;
    public static final int CONTENT_ROWS_SLOTS = 45;
    public static final long DEBOUNCE_MS = 250L;

    /** Các slot nội dung cho trang hiện tại (0..44) trong tổng số item. */
    public static int[] pageBounds(int page, int perPage, int totalItems) {
        if (perPage <= 0 || totalItems <= 0 || page < 0) return new int[]{0, 0};
        int start = page * perPage;
        if (start >= totalItems) return new int[]{0, 0};
        int end = Math.min(totalItems, start + perPage);
        return new int[]{start, end};
    }

    public static int pageCount(int totalItems, int perPage) {
        if (totalItems <= 0 || perPage <= 0) return 1;
        return (totalItems + perPage - 1) / perPage;
    }

    /** Chống double-click: trả true nếu được phép xử lý (đã đủ 250ms kể từ lần trước). */
    public static boolean allowClick(long lastClickAtMs, long nowMs, long debounceMs) {
        return lastClickAtMs <= 0L || nowMs - lastClickAtMs >= Math.max(0L, debounceMs);
    }

    /** Kiểm tra slot có thuộc thanh điều hướng đáy không. */
    public static boolean isNavSlot(int slot) {
        return slot == SLOT_PREV || slot == SLOT_NEXT || slot == SLOT_LOBBY || slot == SLOT_CENTER
                || slot == SLOT_ACTION || slot == SLOT_CLOSE;
    }

    /** Dòng trạng thái trống kèm mã lỗi ERR-XXXX — IDEA-0737. */
    public static String emptyStateLine(String context, String hint) {
        return UiText.colorBlindIndicator("info") + hint + " (" + UiText.errorCode(context) + ")";
    }
}
