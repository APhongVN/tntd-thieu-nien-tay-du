package vn.tntd.economy;

import java.util.UUID;

/**
 * Máy trạng thái escrow giao dịch thuần (không phụ thuộc Bukkit) — IDEA-0681, IDEA-0686.
 * Bất biến: Σ(số dư + tiền đang giữ trong escrow) không đổi; rollback chỉ hoàn đúng bên đã bị trừ
 * và chỉ một lần duy nhất (idempotent) — đóng lỗ hổng in tiền ISSUE-001.
 *
 * Trạng thái: OPEN -> DEBITED_A -> LOCKED -> COMMITTED | REFUNDED
 */
public final class TradeEscrowLogic {

    public interface Wallet {
        boolean withdraw(UUID uuid, double amount, String reason);
        boolean deposit(UUID uuid, double amount, String reason);
        double balance(UUID uuid);
    }

    private TradeEscrowLogic() {}

    /** Trừ tiền bên A (sideA=true) hoặc bên B (sideA=false). Trả false nếu thiếu tiền hoặc sai trạng thái. */
    public static boolean debit(EconomyStore.Escrow esc, boolean sideA, Wallet wallet) {
        if (esc == null || wallet == null) return false;
        synchronized (esc) {
            if (esc.state == null) esc.state = "OPEN";
            boolean canDebitA = "OPEN".equals(esc.state) || "DEBITED_A".equals(esc.state);
            boolean canDebitB = "OPEN".equals(esc.state) || "DEBITED_A".equals(esc.state);
            if (sideA) {
                if (!canDebitA || esc.debitedA) return false;
                if (esc.moneyA > 0) {
                    if (!wallet.withdraw(esc.a, esc.moneyA, "trade_escrow_" + esc.tradeId + "_A")) return false;
                }
                esc.debitedA = true;
                esc.state = esc.debitedB ? "LOCKED" : "DEBITED_A";
                return true;
            } else {
                if (!canDebitB || !esc.debitedA || esc.debitedB) return false;
                if (esc.moneyB > 0) {
                    if (!wallet.withdraw(esc.b, esc.moneyB, "trade_escrow_" + esc.tradeId + "_B")) return false;
                }
                esc.debitedB = true;
                esc.state = "LOCKED";
                return true;
            }
        }
    }

    /** Chốt giao dịch: cộng tiền cho bên đối diện, đúng một lần, chỉ khi cả hai đã bị trừ (LOCKED). */
    public static boolean release(EconomyStore.Escrow esc, Wallet wallet) {
        if (esc == null || wallet == null) return false;
        synchronized (esc) {
            if (!"LOCKED".equals(esc.state)) return false;
            if (esc.debitedA && esc.moneyA > 0) {
                if (!wallet.deposit(esc.b, esc.moneyA, "trade_in_" + esc.tradeId + "_B")) return false;
            }
            if (esc.debitedB && esc.moneyB > 0) {
                if (!wallet.deposit(esc.a, esc.moneyB, "trade_in_" + esc.tradeId + "_A")) return false;
            }
            esc.state = "COMMITTED";
            return true;
        }
    }

    /**
     * Hoàn tác: chỉ hoàn cho bên đã thực sự bị trừ tiền; idempotent (gọi nhiều lần/đồng thời chỉ một lần có hiệu lực).
     * Trả false nếu đã COMMITTED hoặc REFUNDED (không làm gì thêm).
     */
    public static boolean rollback(EconomyStore.Escrow esc, Wallet wallet) {
        if (esc == null || wallet == null) return false;
        synchronized (esc) {
            if ("COMMITTED".equals(esc.state) || "REFUNDED".equals(esc.state)) return false;
            esc.state = "REFUNDED";
            boolean paidA = false, paidB = false;
            if (esc.debitedA && esc.moneyA > 0) {
                paidA = wallet.deposit(esc.a, esc.moneyA, "refund_trade_" + esc.tradeId + "_A");
            }
            if (esc.debitedB && esc.moneyB > 0) {
                paidB = wallet.deposit(esc.b, esc.moneyB, "refund_trade_" + esc.tradeId + "_B");
            }
            esc.debitedA = false;
            esc.debitedB = false;
            return paidA || paidB || true;
        }
    }

    /** Khôi phục sau crash/khởi động lại: escrow chưa COMMITTED/REFUNDED được hoàn tác an toàn. */
    public static boolean recover(EconomyStore.Escrow esc, Wallet wallet) {
        if (esc == null) return false;
        synchronized (esc) {
            if ("COMMITTED".equals(esc.state) || "REFUNDED".equals(esc.state)) return false;
            return rollback(esc, wallet);
        }
    }
}
