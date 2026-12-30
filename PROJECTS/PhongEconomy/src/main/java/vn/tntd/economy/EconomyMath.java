package vn.tntd.economy;

import java.util.LinkedHashMap;
import java.util.Map;

/** Toàn bộ toán kinh tế thuần để unit test: shop (không lợi nhuận vòng lặp), phí chợ, giới hạn. */
public final class EconomyMath {

    private EconomyMath() {}

    public static final int DAILY_NPC_CAP = 2000;
    public static final int DAILY_QUEST_COUNT = 3;
    public static final int DAILY_QUEST_REWARD = 100;

    /** Giá mua phải lớn hơn giá bán để không thể mua rồi bán lại kiếm lời. */
    public static boolean isValidShopPrice(int buy, int sell) {
        return buy > sell && sell > 0 && buy > 0;
    }

    /** Số tiền người bán thực nhận sau phí chợ (5%). */
    public static int marketNetProceeds(int price, double feePercent) {
        if (price <= 0) return 0;
        double net = price * (1.0 - feePercent / 100.0);
        return (int) Math.floor(Math.max(0.0, net));
    }

    public static int marketFee(int price, double feePercent) {
        return Math.max(0, price - marketNetProceeds(price, feePercent));
    }

    /** Giới hạn bán cho NPC trong ngày. */
    public static int npcSellAllowed(int alreadySoldToday, int wantToSell, int cap) {
        int left = Math.max(0, cap - alreadySoldToday);
        return Math.max(0, Math.min(wantToSell, left));
    }

    /**
     * Kiểm tra toàn bộ thực đơn shop: không có vòng lặp lãi.
     * - Mỗi mục: buy > sell.
     * - 2 mục bất kỳ không thể mua rồi bán cho shop mục khác (shop chỉ mua đúng loại mục đó).
     */
    public static boolean noProfitableLoop(Map<String, int[]> shop) {
        if (shop == null) return true;
        for (Map.Entry<String, int[]> e : shop.entrySet()) {
            int[] bs = e.getValue();
            if (bs == null || bs.length < 2) return false;
            if (!isValidShopPrice(bs[0], bs[1])) return false;
        }
        return true;
    }

    public static double tradeVerticalSquash(double dy) {
        return Math.abs(dy);
    }

    public static boolean withinTradeRange(double distance) {
        return distance <= 10.0;
    }

    public static Map<String, int[]> copyShop(Map<String, int[]> src) {
        Map<String, int[]> out = new LinkedHashMap<>();
        for (Map.Entry<String, int[]> e : src.entrySet()) {
            out.put(e.getKey(), new int[]{e.getValue()[0], e.getValue()[1]});
        }
        return out;
    }
}
