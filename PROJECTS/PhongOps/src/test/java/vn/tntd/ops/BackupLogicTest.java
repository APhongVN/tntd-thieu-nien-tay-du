package vn.tntd.ops;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/** Hồi quy ISSUE-008 / IDEA-0201,0202,0204: bỏ qua DB nóng khi copy plugins, kiểm backup hợp lệ, disk gate. */
class BackupLogicTest {

    @Test
    void hotDbAndWalShmSkippedOnPluginCopy() {
        assertTrue(BackupLogic.shouldSkipOnPluginCopy("PhongCore/phong.db"));
        assertTrue(BackupLogic.shouldSkipOnPluginCopy("PhongCore/phong.db-wal"));
        assertTrue(BackupLogic.shouldSkipOnPluginCopy("PhongCore/phong.db-shm"));
        assertTrue(BackupLogic.shouldSkipOnPluginCopy("phongcore/PHONG.DB"));
        // Không bỏ qua file khác / plugin khác
        assertFalse(BackupLogic.shouldSkipOnPluginCopy("PhongCore/config.yml"));
        assertFalse(BackupLogic.shouldSkipOnPluginCopy("AuthMe/authme.db"));
        assertFalse(BackupLogic.shouldSkipOnPluginCopy("PhongCore/other.db"));
    }

    @Test
    void hotDbMatchingWindowsSeparators() {
        assertTrue(BackupLogic.shouldSkipOnPluginCopy("PhongCore\\phong.db"));
        assertTrue(BackupLogic.shouldSkipOnPluginCopy("PhongCore\\phong.db-wal"));
    }

    @Test
    void invalidBackupMissingManifestOrEmptyZip(@TempDir Path dir) throws Exception {
        Path zip = dir.resolve("backup-1.zip");
        Path man = dir.resolve("backup-1.sha256.txt");
        java.nio.file.Files.writeString(zip, "");
        assertFalse(BackupLogic.isBackupValid(zip.toFile(), man.toFile()), "manifest thiếu → không hợp lệ");
        java.nio.file.Files.writeString(zip, "data");
        assertFalse(BackupLogic.isBackupValid(zip.toFile(), man.toFile()));
        java.nio.file.Files.writeString(man, "abc  backup-1.zip");
        assertTrue(BackupLogic.isBackupValid(zip.toFile(), man.toFile()));
    }

    @Test
    void diskGateMatchesOpsMathThreshold() {
        assertTrue(BackupLogic.hasEnoughDisk(10L * 1024 * 1024 * 1024, 5.0));
        assertFalse(BackupLogic.hasEnoughDisk(4L * 1024 * 1024 * 1024, 5.0));
    }
}
