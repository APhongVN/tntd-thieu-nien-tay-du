package vn.tntd.economy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vn.aphongvn.phong.core.Database;

import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;

/** Chặng 7.2 — Market SQL: `market_listings` + `daily_eco_caps` (niêm yết, mua nguyên tử 1 người, hủy, hết hạn, hạn mức ngày). */
class MarketSqlTest {

    private static Database open(Path dir) throws Exception {
        Database db = new Database(dir.toFile(), Logger.getLogger("MarketSqlTest"));
        assertTrue(db.isConnectionOk());
        db.loadAsync(UUID.randomUUID(), "T").get(5, TimeUnit.SECONDS);
        return db;
    }

    private static EconomyStore.Listing listing(String id, UUID seller, int price, long createdAt) {
        EconomyStore.Listing l = new EconomyStore.Listing();
        l.id = id; l.seller = seller; l.itemBase64 = "v2:AAAA"; l.price = price; l.createdAt = createdAt; l.status = "ACTIVE";
        return l;
    }

    @Test
    void listingLifecycleAndAtomicBuy(@TempDir Path dir) throws Exception {
        Database db = open(dir);
        UUID seller = UUID.randomUUID();
        MarketSql.insertListing(db, listing("L1", seller, 1000, System.currentTimeMillis()), System.currentTimeMillis() + 86_400_000L, 10);
        MarketSql.insertListing(db, listing("L2", seller, 2000, System.currentTimeMillis()), System.currentTimeMillis() + 86_400_000L, 20);
        assertEquals(2, MarketSql.activeListings(db).size());
        assertEquals(2, MarketSql.countActiveBySeller(db, seller));

        // 16 luồng mua cùng L1 → chỉ 1 thắng
        int threads = 16;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch go = new CountDownLatch(1);
        AtomicInteger wins = new AtomicInteger();
        var futs = new java.util.ArrayList<java.util.concurrent.Future<?>>();
        for (int i = 0; i < threads; i++) {
            final UUID buyer = UUID.randomUUID();
            futs.add(pool.submit(() -> {
                try { go.await(); } catch (InterruptedException ignored) {}
                if (MarketSql.markSoldAtomic(db, "L1", buyer)) wins.incrementAndGet();
            }));
        }
        go.countDown();
        for (var f : futs) f.get(10, TimeUnit.SECONDS);
        pool.shutdown();
        assertEquals(1, wins.get(), "chỉ 1 người mua thắng L1");
        assertEquals("SOLD", MarketSql.getListing(db, "L1").status);
        assertEquals(1, MarketSql.activeListings(db).size());
        assertEquals(1, MarketSql.countActiveBySeller(db, seller));

        // Hủy L2
        assertTrue(MarketSql.cancelListing(db, "L2"));
        assertFalse(MarketSql.cancelListing(db, "L2"), "đã hủy không hủy lại được");
        assertEquals(0, MarketSql.activeListings(db).size());

        // Giải phóng trạng thái SOLD (khi trừ tiền thất bại) → về ACTIVE để mua lại
        MarketSql.insertListing(db, listing("L3", seller, 500, System.currentTimeMillis()), System.currentTimeMillis() + 86_400_000L, 5);
        UUID b = UUID.randomUUID();
        assertTrue(MarketSql.markSoldAtomic(db, "L3", b));
        assertTrue(MarketSql.revertSold(db, "L3", b));
        assertEquals("ACTIVE", MarketSql.getListing(db, "L3").status);
        assertFalse(MarketSql.revertSold(db, "L3", UUID.randomUUID()), "sai buyer không revert được");
        db.shutdown();
    }

    @Test
    void expiredListingsAreMarkedAndReturned(@TempDir Path dir) throws Exception {
        Database db = open(dir);
        UUID seller = UUID.randomUUID();
        long now = System.currentTimeMillis();
        MarketSql.insertListing(db, listing("OLD", seller, 100, now - 50 * 3600_000L), now - 1000L, 1);
        MarketSql.insertListing(db, listing("NEW", seller, 100, now), now + 86_400_000L, 1);
        List<EconomyStore.Listing> expired = MarketSql.expireOldListings(db, now);
        assertEquals(1, expired.size());
        assertEquals("OLD", expired.get(0).id);
        assertEquals("EXPIRED", MarketSql.getListing(db, "OLD").status);
        assertEquals("ACTIVE", MarketSql.getListing(db, "NEW").status);
        db.shutdown();
    }

    @Test
    void dailyEcoCapsAccumulateAtomicAndResetByDay(@TempDir Path dir) throws Exception {
        Database db = open(dir);
        UUID u = UUID.randomUUID();
        assertEquals(0L, MarketSql.getDailySold(db, u, "2026-12-25"));
        int threads = 8;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch go = new CountDownLatch(1);
        var futs = new java.util.ArrayList<java.util.concurrent.Future<?>>();
        for (int i = 0; i < threads; i++) {
            futs.add(pool.submit(() -> {
                try { go.await(); } catch (InterruptedException ignored) {}
                MarketSql.addDailySold(db, u, "2026-12-25", 100);
            }));
        }
        go.countDown();
        for (var f : futs) f.get(10, TimeUnit.SECONDS);
        pool.shutdown();
        assertEquals(800L, MarketSql.getDailySold(db, u, "2026-12-25"));
        assertEquals(0L, MarketSql.getDailySold(db, u, "2026-12-26"), "ngày mới hạn mức riêng");
        db.shutdown();
    }
}
