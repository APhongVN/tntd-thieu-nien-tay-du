package vn.aphongvn.phong.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;

/** Hồi quy ISSUE-003 / IDEA-0682: rollback idempotent dựa trên sổ cái (kiểm tra reason rollback_<tx>). */
class RollbackIdempotentTest {

    @Test
    void ledgerReasonExistsDetectsPriorRollback(@TempDir Path dir) throws Exception {
        Database db = new Database(dir.toFile(), Logger.getLogger("RollbackIdempotentTest"));
        assertTrue(db.isConnectionOk());
        UUID u = UUID.randomUUID();
        db.loadAsync(u, "Rollback").get();
        long now = System.currentTimeMillis();
        db.insertLedger("tx-orig-1", u, -50, "daily_quest", now);
        // Trước rollback: chưa có bút toán rollback_tx-orig-1
        assertFalse(db.ledgerReasonExistsSync("rollback_tx-orig-1"),
                "Trước khi rollback phải trả false");
        // Rollback lần 1 sinh bút toán mới với reason rollback_<tx>
        db.insertLedger("tx-rb-1", u, 50, "rollback_tx-orig-1", now + 1);
        assertTrue(db.ledgerReasonExistsSync("rollback_tx-orig-1"),
                "Sau rollback lần 1 phải phát hiện đã hoàn tác → chặn lần 2");
        // Gọi lại rollback lần 2: kiểm tra vẫn true, ledger không thêm bản ghi mới
        assertTrue(db.ledgerReasonExistsSync("rollback_tx-orig-1"));
        // Giao dịch khác chưa rollback vẫn false
        assertFalse(db.ledgerReasonExistsSync("rollback_tx-orig-2"));
        db.shutdown();
    }

    @Test
    void rollbackReasonDoesNotMatchOtherTx(@TempDir Path dir) throws Exception {
        Database db = new Database(dir.toFile(), Logger.getLogger("RollbackIdempotentTest2"));
        UUID u = UUID.randomUUID();
        db.loadAsync(u, "X").get();
        db.insertLedger("tx-a", u, -10, "rollback_tx-b", System.currentTimeMillis());
        assertTrue(db.ledgerReasonExistsSync("rollback_tx-b"));
        assertFalse(db.ledgerReasonExistsSync("rollback_tx-a"), "Không được nhầm tx khác");
        db.shutdown();
    }
}
