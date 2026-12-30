package vn.aphongvn.phong.core;

import vn.aphongvn.phong.api.EconomyService;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;

import java.lang.reflect.Method;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Bọc Vault/EssentialsX; mọi biến động kèm lý do + tx_id duy nhất, ghi sổ cái,
 * không bao giờ để số dư âm.
 */
public final class EconomyServiceImpl implements EconomyService {

    private final Database database;
    private final java.util.logging.Logger logger;
    private final AtomicLong counter = new AtomicLong(0);
    private Object economy;
    private Method mGetBalance;
    private Method mWithdraw;
    private Method mDeposit;
    private Method mHas;
    private Class<?> economyClass;

    public EconomyServiceImpl(Database database, java.util.logging.Logger logger) {
        this.database = database;
        this.logger = logger;
        hookVault();
    }

    public void hookVault() {
        try {
            if (Bukkit.getPluginManager().getPlugin("Vault") == null) return;
            economyClass = Class.forName("net.milkbowl.vault.economy.Economy");
            Object reg = Bukkit.getServicesManager().getRegistration(economyClass);
            if (reg == null) return;
            economy = reg.getClass().getMethod("getProvider").invoke(reg);
            mGetBalance = economyClass.getMethod("getBalance", OfflinePlayer.class);
            mWithdraw = economyClass.getMethod("withdrawPlayer", OfflinePlayer.class, double.class);
            mDeposit = economyClass.getMethod("depositPlayer", OfflinePlayer.class, double.class);
            mHas = economyClass.getMethod("has", OfflinePlayer.class, double.class);
            logger.info("EconomyService đã nối Vault/EssentialsX.");
        } catch (Throwable t) {
            logger.warning("Không nối được Vault: " + t);
        }
    }

    @Override public boolean isVaultAvailable() { return economy != null; }

    private OfflinePlayer offline(UUID uuid) {
        return Bukkit.getOfflinePlayer(uuid);
    }

    private String nextTxId() {
        return "tx-" + System.currentTimeMillis() + "-" + counter.incrementAndGet();
    }

    @Override
    public double getBalance(UUID uuid) {
        if (economy == null) return 0.0;
        try {
            Object v = mGetBalance.invoke(economy, offline(uuid));
            return v instanceof Number ? ((Number) v).doubleValue() : 0.0;
        } catch (Throwable t) {
            return 0.0;
        }
    }

    @Override
    public double getBalance(OfflinePlayer player) {
        if (player == null) return 0.0;
        return getBalance(player.getUniqueId());
    }

    @Override
    public boolean has(UUID uuid, double amount) {
        if (economy == null || amount < 0) return false;
        try {
            Object v = mHas.invoke(economy, offline(uuid), amount);
            return Boolean.TRUE.equals(v);
        } catch (Throwable t) {
            return false;
        }
    }

    @Override
    public synchronized Result withdraw(UUID uuid, double amount, String reason) {
        if (!(amount > 0) || Double.isNaN(amount) || Double.isInfinite(amount)) {
            return new Result(Status.INVALID_AMOUNT, null, amount, getBalance(uuid), "Số tiền không hợp lệ.");
        }
        if (economy == null) {
            return new Result(Status.VAULT_UNAVAILABLE, null, amount, 0.0, "Vault/EssentialsX chưa sẵn sàng.");
        }
        double bal = getBalance(uuid);
        if (bal < amount) {
            return new Result(Status.INSUFFICIENT_FUNDS, null, amount, bal, "Không đủ số dư.");
        }
        String txId = nextTxId();
        try {
            Object resp = mWithdraw.invoke(economy, offline(uuid), amount);
            boolean ok = false;
            if (resp != null) {
                Object t = resp.getClass().getMethod("transactionSuccess").invoke(resp);
                ok = Boolean.TRUE.equals(t);
            }
            if (!ok) {
                return new Result(Status.FAILED, txId, amount, getBalance(uuid), "Giao dịch thất bại.");
            }
            double after = getBalance(uuid);
            if (after < -1e-6) {
                // Không bao giờ cho phép âm: hoàn lại ngay
                mDeposit.invoke(economy, offline(uuid), amount);
                logger.severe("Phát hiện số dư âm sau withdraw cho " + uuid + " — đã hoàn tiền.");
                return new Result(Status.FAILED, txId, amount, getBalance(uuid), "Giao dịch không hợp lệ.");
            }
            database.insertLedger(txId, uuid, -amount, reason == null ? "unknown" : reason, System.currentTimeMillis());
            try { database.upsertBalance(uuid, "LT", Math.round(after), System.currentTimeMillis()); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongCore/core/src/main/java/vn/aphongvn/phong/core/EconomyServiceImpl.java", ignored); }
            return new Result(Status.SUCCESS, txId, amount, after, "Thành công");
        } catch (Throwable t) {
            logger.warning("withdraw lỗi: " + t);
            return new Result(Status.FAILED, txId, amount, getBalance(uuid), "Lỗi Vault.");
        }
    }

    @Override
    public synchronized Result deposit(UUID uuid, double amount, String reason) {
        if (!(amount > 0) || Double.isNaN(amount) || Double.isInfinite(amount)) {
            return new Result(Status.INVALID_AMOUNT, null, amount, getBalance(uuid), "Số tiền không hợp lệ.");
        }
        if (economy == null) {
            return new Result(Status.VAULT_UNAVAILABLE, null, amount, 0.0, "Vault/EssentialsX chưa sẵn sàng.");
        }
        String txId = nextTxId();
        try {
            Object resp = mDeposit.invoke(economy, offline(uuid), amount);
            boolean ok = false;
            if (resp != null) {
                Object t = resp.getClass().getMethod("transactionSuccess").invoke(resp);
                ok = Boolean.TRUE.equals(t);
            }
            if (!ok) {
                return new Result(Status.FAILED, txId, amount, getBalance(uuid), "Giao dịch thất bại.");
            }
            double after = getBalance(uuid);
            database.insertLedger(txId, uuid, amount, reason == null ? "unknown" : reason, System.currentTimeMillis());
            try { database.upsertBalance(uuid, "LT", Math.round(after), System.currentTimeMillis()); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongCore/core/src/main/java/vn/aphongvn/phong/core/EconomyServiceImpl.java", ignored); }
            return new Result(Status.SUCCESS, txId, amount, after, "Thành công");
        } catch (Throwable t) {
            logger.warning("deposit lỗi: " + t);
            return new Result(Status.FAILED, txId, amount, getBalance(uuid), "Lỗi Vault.");
        }
    }
}
