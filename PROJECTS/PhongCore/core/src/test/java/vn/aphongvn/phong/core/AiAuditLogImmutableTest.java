package vn.aphongvn.phong.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;

/** Hồi quy IDEA-0860: bảng ai_audit_log bất biến (chặn UPDATE/DELETE) + schema v7. */
class AiAuditLogImmutableTest {

    @Test
    void aiAuditLogIsAppendOnly(@TempDir Path dir) throws Exception {
        Database db = new Database(dir.toFile(), Logger.getLogger("AiAuditLogTest"));
        assertTrue(db.isConnectionOk());
        db.loadAsync(UUID.randomUUID(), "T").get(5, TimeUnit.SECONDS);
        final boolean[] insertOk = new boolean[1], updateBlocked = new boolean[1], deleteBlocked = new boolean[1];
        db.runSync(() -> {
            try (var ps = db.rawConnection().prepareStatement(
                    "INSERT INTO ai_audit_log(actor,action,latency_ms,model,tokens_in,tokens_out,redacted,created_at) VALUES('A_PhongVN','hoi',120,'gemini',10,20,'redacted',1)")) {
                insertOk[0] = ps.executeUpdate() == 1;
            } catch (Exception e) { fail(e); }
            try (var ps = db.rawConnection().prepareStatement("UPDATE ai_audit_log SET action='x' WHERE id=1")) {
                ps.executeUpdate();
            } catch (Exception e) { updateBlocked[0] = true; }
            try (var ps = db.rawConnection().prepareStatement("DELETE FROM ai_audit_log WHERE id=1")) {
                ps.executeUpdate();
            } catch (Exception e) { deleteBlocked[0] = true; }
        });
        assertTrue(insertOk[0], "insert thành công");
        assertTrue(updateBlocked[0], "UPDATE ai_audit_log phải bị chặn");
        assertTrue(deleteBlocked[0], "DELETE ai_audit_log phải bị chặn");
        db.shutdown();
    }
}
