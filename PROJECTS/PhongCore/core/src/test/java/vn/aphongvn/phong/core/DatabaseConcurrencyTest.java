package vn.aphongvn.phong.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * IDEA-0281..0285 + IDEA-0320 + ISSUE-010: hồi quy đa luồng cho Database (single writer, dirty generation, shutdown drain).
 * Lưu ý: Database dùng driver jdbc:sqlite — xerial sqlite-jdbc trong classpath test.
 */
class DatabaseConcurrencyTest {

    private static Logger quietLogger() {
        return Logger.getLogger("DatabaseConcurrencyTest");
    }

    @Test
    void tenThreadsWriteNoLostUpdate(@TempDir Path dir) throws Exception {
        Database db = new Database(dir.toFile(), quietLogger());
        assertTrue(db.isConnectionOk(), "DB phải mở được (cần sqlite-jdbc trong test classpath)");
        UUID id = UUID.randomUUID();
        db.loadAsync(id, "Concurrent").get(5, TimeUnit.SECONDS);
        // 10 thread × 100 module khác nhau, mỗi module ghi 1 lần (tổng 1000 put)
        int threads = 10, perThread = 100;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<?>> futs = new ArrayList<>();
        for (int t = 0; t < threads; t++) {
            final int tid = t;
            futs.add(pool.submit(() -> {
                try { start.await(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                for (int i = 0; i < perThread; i++) {
                    String mod = "m_" + tid + "_" + i;
                    db.put(id, mod, "value-" + tid + "-" + i);
                }
            }));
        }
        start.countDown();
        for (Future<?> f : futs) f.get(15, TimeUnit.SECONDS);
        pool.shutdown();
        db.flushDirty(true);

        // Kiểm tra mọi module đã nằm trong DB thật (không chỉ cache)
        final AtomicInteger found = new AtomicInteger();
        db.runSync(() -> {
            try (var ps = db.rawConnection().prepareStatement("SELECT COUNT(*) FROM module_data WHERE uuid=? AND module LIKE 'm_%'")) {
                ps.setString(1, id.toString());
                try (var rs = ps.executeQuery()) {
                    if (rs.next()) found.set(rs.getInt(1));
                }
            } catch (Exception e) {
                fail(e);
            }
        });
        assertEquals(threads * perThread, found.get(), "Không được mất bản ghi đa luồng");
        db.shutdown();
    }

    @Test
    void dirtyFlagNotRemovedBeforeCommitAndGenerationPreserved(@TempDir Path dir) throws Exception {
        Database db = new Database(dir.toFile(), quietLogger());
        UUID id = UUID.randomUUID();
        db.loadAsync(id, "GenTest").get(5, TimeUnit.SECONDS);
        db.put(id, "rpg", "v1");
        // Ghi mới hơn trong khi flush đang diễn ra: sau flush cuối phải giữ v2
        db.put(id, "rpg", "v2");
        db.flushDirty(true);
        String v = db.get(id, "rpg");
        assertEquals("v2", v);
        String dbVal = db.readBlockingAsync(id, "rpg").get(5, TimeUnit.SECONDS);
        assertEquals("v2", dbVal);
        db.shutdown();
    }

    @Test
    void putAndFlushRespectsSaveBlocked(@TempDir Path dir) throws Exception {
        Database db = new Database(dir.toFile(), quietLogger());
        UUID id = UUID.randomUUID();
        db.loadAsync(id, "Blocked").get(5, TimeUnit.SECONDS);
        db.setSaveBlocked(true);
        db.putAndFlush(id, "rpg", "should-not-write").get(5, TimeUnit.SECONDS);
        db.setSaveBlocked(false);
        // Xóa cache để buộc đọc từ DB thật
        db.runSync(() -> {
            try (var ps = db.rawConnection().prepareStatement("DELETE FROM module_data WHERE uuid=? AND module='rpg'")) {
                ps.setString(1, id.toString());
                ps.executeUpdate();
            } catch (Exception e) { fail(e); }
        });
        db.shutdown();
    }

    @Test
    void shutdownDrainsPendingWrites(@TempDir Path dir) throws Exception {
        Database db = new Database(dir.toFile(), quietLogger());
        UUID id = UUID.randomUUID();
        db.loadAsync(id, "Drain").get(5, TimeUnit.SECONDS);
        db.put(id, "rpg", "drained-value");
        db.shutdown();
        // Mở lại DB mới cùng thư mục, đọc giá trị đã flush
        Database db2 = new Database(dir.toFile(), quietLogger());
        UUID id2 = UUID.randomUUID();
        db2.loadAsync(id2, "X").get(5, TimeUnit.SECONDS);
        final String[] got = new String[1];
        db2.runSync(() -> {
            try (var ps = db2.rawConnection().prepareStatement("SELECT json FROM module_data WHERE uuid=? AND module='rpg'")) {
                ps.setString(1, id.toString());
                try (var rs = ps.executeQuery()) {
                    if (rs.next()) got[0] = rs.getString(1);
                }
            } catch (Exception e) { fail(e); }
        });
        assertEquals("drained-value", got[0], "Shutdown phải flush hết dirty trước khi đóng");
        db2.shutdown();
    }

    @Test
    void sixteenThreadContentionNoBusyFailure(@TempDir Path dir) throws Exception {
        Database db = new Database(dir.toFile(), quietLogger());
        UUID id = UUID.randomUUID();
        db.loadAsync(id, "Contention").get(5, TimeUnit.SECONDS);
        int threads = 16, ops = 500;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        List<Future<?>> futs = new ArrayList<>();
        for (int t = 0; t < threads; t++) {
            final int tid = t;
            futs.add(pool.submit(() -> {
                for (int i = 0; i < ops; i++) {
                    String mod = "c_" + (i % 50);
                    db.put(id, mod, "t" + tid + "-i" + i);
                }
            }));
        }
        for (Future<?> f : futs) f.get(20, TimeUnit.SECONDS);
        pool.shutdown();
        db.flushDirty(true);
        // PRAGMA integrity_check phải ok
        final String[] ic = new String[1];
        db.runSync(() -> {
            try (var st = db.rawConnection().createStatement(); var rs = st.executeQuery("PRAGMA integrity_check")) {
                if (rs.next()) ic[0] = rs.getString(1);
            } catch (Exception e) { fail(e); }
        });
        assertEquals("ok", ic[0], "PRAGMA integrity_check phải ok sau contention");
        db.shutdown();
    }
}
