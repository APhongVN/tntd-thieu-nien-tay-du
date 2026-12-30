package vn.tntd.economy;

/** Luật thuế chợ (1% phí đăng + 5% thuế bán), giới hạn slot chợ, khóa đồ & soulbound — IDEA-0689, 0705, 0718, 0699. */
public final class MarketTaxLogic {

    private MarketTaxLogic() {}

    public static final double DEFAULT_LIST_FEE_PERCENT = 1.0;
    public static final double DEFAULT_SALE_TAX_PERCENT = 5.0;

    /** Phí đăng tin (1% giá bán, tối thiểu 0, làm tròn xuống theo int). */
    public static int listingFee(int price, double feePercent) {
        if (price <= 0) return 0;
        double f = price * Math.max(0.0, feePercent) / 100.0;
        return (int) Math.floor(f);
    }

    /** Thuế bán hàng (5%) — số tiền người bán nhận sau thuế. */
    public static int saleTax(int price, double taxPercent) {
        return EconomyMath.marketFee(price, Math.max(0.0, Math.min(100.0, taxPercent)));
    }

    public static int netAfterTax(int price, double taxPercent) {
        return EconomyMath.marketNetProceeds(price, Math.max(0.0, Math.min(100.0, taxPercent)));
    }

    /** Số slot chợ theo bậc (mặc định 10, tối đa 30). */
    public static int maxListingSlots(int configured, int bonus) {
        int base = Math.max(1, Math.min(30, configured));
        return Math.max(1, Math.min(30, base + Math.max(0, bonus)));
    }

    public static boolean canList(int currentActive, int limit) {
        return currentActive < limit;
    }

    /** Chặn bán/đăng chợ/ phân giải/ drop nếu đồ đã khóa (/khoa) hoặc soulbound. */
    public static boolean isBlockedFromTrade(boolean locked, boolean soulbound) {
        return locked || soulbound;
    }

    /** Có được phép giao dịch món đồ này trong trade/craft/market/drop không. */
    public static boolean canTradeItem(boolean locked, boolean soulbound) {
        return !isBlockedFromTrade(locked, soulbound);
    }
}
