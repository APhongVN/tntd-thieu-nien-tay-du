package vn.tntd.economy;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Economy Invariant Fuzzer — IDEA-0720: 10.000 thao tác ngẫu nhiên song song trên escrow
 * (debit A/B, release, rollback, recover) phải giữ bất biến Σ(wallet + escrow) và không deadlock.
 */
class EconomyFuzzer10kTest {

    @Test
    void tenThousandConcurrentOpsPreserveTotalSupply() throws Exception {
        final int wallets = 8;
        final UUID[] ids = new UUID[wallets];
        final Map<UUID, Double> bal = new HashMap<>();
        for (int i = 0; i < wallets; i++) { ids[i] = UUID.randomUUID(); bal.put(ids[i], 1_000_000.0); }
        final double initialTotal = wallets * 1_000_000.0;

        TradeEscrowLogic.Wallet wallet = new TradeEscrowLogic.Wallet() {
            @Override public synchronized boolean withdraw(UUID uuid, double amount, String reason) {
                double cur = bal.getOrDefault(uuid, 0.0);
                if (amount > 0 && cur + 1e-9 < amount) return false;
                if (amount > 0) bal.put(uuid, cur - amount);
                return true;
            }
            @Override public synchronized boolean deposit(UUID uuid, double amount, String reason) {
                bal.put(uuid, bal.getOrDefault(uuid, 0.0) + amount);
                return true;
            }
            @Override public synchronized double balance(UUID uuid) { return bal.getOrDefault(uuid, 0.0); }
        };

        final int threads = 16;
        final int opsPerThread = 625; // 16 * 625 = 10.000
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch go = new CountDownLatch(1);
        List<Future<?>> futs = new ArrayList<>();
        for (int t = 0; t < threads; t++) {
            final int tid = t;
            futs.add(pool.submit(() -> {
                try { go.await(); } catch (InterruptedException ignored) {}
                java.util.Random rnd = new java.util.Random(1234L + tid);
                for (int i = 0; i < opsPerThread; i++) {
                    EconomyStore.Escrow e = new EconomyStore.Escrow();
                    e.tradeId = "fz-" + tid + "-" + i;
                    int a = rnd.nextInt(wallets);
                    int b = (a + 1 + rnd.nextInt(wallets - 1)) % wallets;
                    e.a = ids[a]; e.b = ids[b];
                    e.moneyA = rnd.nextInt(500); e.moneyB = rnd.nextInt(500);
                    int mode = rnd.nextInt(5);
                    switch (mode) {
                        case 0: { // debit A + B + release
                            if (TradeEscrowLogic.debit(e, true, wallet) && TradeEscrowLogic.debit(e, false, wallet)) {
                                TradeEscrowLogic.release(e, wallet);
                            }
                            break;
                        }
                        case 1: { // debit A only then rollback
                            TradeEscrowLogic.debit(e, true, wallet);
                            TradeEscrowLogic.rollback(e, wallet);
                            break;
                        }
                        case 2: { // debit A + B then rollback
                            TradeEscrowLogic.debit(e, true, wallet);
                            TradeEscrowLogic.debit(e, false, wallet);
                            TradeEscrowLogic.rollback(e, wallet);
                            break;
                        }
                        case 3: { // double rollback
                            TradeEscrowLogic.debit(e, true, wallet);
                            TradeEscrowLogic.rollback(e, wallet);
                            TradeEscrowLogic.rollback(e, wallet);
                            break;
                        }
                        default: { // debit + recover (simulate crash)
                            TradeEscrowLogic.debit(e, true, wallet);
                            TradeEscrowLogic.debit(e, false, wallet);
                            TradeEscrowLogic.recover(e, wallet);
                            break;
                        }
                    }
                }
            }));
        }
        go.countDown();
        for (Future<?> f : futs) f.get(30, TimeUnit.SECONDS);
        pool.shutdown();
        assertTrue(pool.awaitTermination(10, TimeUnit.SECONDS), "Không được deadlock");
        double total = 0;
        for (double v : bal.values()) total += v;
        assertEquals(initialTotal, total, 1e-6, "Σ(delta) tổng cung tiền phải = 0 sau 10.000 ops");
    }
}
