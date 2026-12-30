package vn.aphongvn.phong.api;

import org.bukkit.OfflinePlayer;

import java.util.UUID;

/**
 * Dịch vụ kinh tế bọc Vault. Mọi thay đổi số dư đều kèm lý do và mã giao dịch duy nhất,
 * ghi vào sổ cái (ledger) và không bao giờ cho phép số dư âm.
 */
public interface EconomyService {

    enum Status { SUCCESS, INSUFFICIENT_FUNDS, VAULT_UNAVAILABLE, INVALID_AMOUNT, FAILED }

    final class Result {
        public final Status status;
        public final String txId;
        public final double amount;
        public final double balanceAfter;
        public final String message;

        public Result(Status status, String txId, double amount, double balanceAfter, String message) {
            this.status = status;
            this.txId = txId;
            this.amount = amount;
            this.balanceAfter = balanceAfter;
            this.message = message;
        }

        public boolean isSuccess() {
            return status == Status.SUCCESS;
        }
    }

    double getBalance(UUID uuid);

    double getBalance(OfflinePlayer player);

    boolean has(UUID uuid, double amount);

    /** Trừ tiền; ghi ledger với delta âm. Không cho số dư âm. */
    Result withdraw(UUID uuid, double amount, String reason);

    /** Cộng tiền; ghi ledger với delta dương. */
    Result deposit(UUID uuid, double amount, String reason);

    boolean isVaultAvailable();
}
