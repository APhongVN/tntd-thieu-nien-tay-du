package vn.tntd.ops;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.jupiter.api.Assertions.*;

/** Hồi quy ISSUE-008 / IDEA-0201,0202,0204: DB nóng, backup integrity, realm coverage và disk gate. */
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
    void backupConfigIncludesAllFiveDedicatedRealmsAndKeepsExistingWorlds() throws Exception {
        InputStream input = getClass().getClassLoader().getResourceAsStream("config.yml");
        assertNotNull(input, "PhongOps config.yml must be present on the test classpath");
        try (InputStream in = input;
             InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            YamlConfiguration config = YamlConfiguration.loadConfiguration(reader);
            List<String> worlds = config.getStringList("backup.include-worlds");

            assertTrue(worlds.containsAll(List.of(
                    "world_hoa_qua_son",
                    "world_long_cung",
                    "world_dia_phu",
                    "world_thien_dinh",
                    "world_tay_thien"
            )), "backup must include every dedicated TNTD realm");
            assertTrue(worlds.containsAll(List.of(
                    "world", "world_hub", "world_nether", "world_the_end"
            )), "existing worlds must not be silently removed from backup coverage");
        }
    }

    @Test
    void validBackupRequiresMatchingShaFilenameSizeAndReadableZip(@TempDir Path dir) throws Exception {
        Path zip = dir.resolve("backup-1.zip");
        Path manifest = dir.resolve("backup-1.sha256.txt");
        writeValidZip(zip);
        Files.writeString(manifest, manifestFor(zip), StandardCharsets.UTF_8);

        assertTrue(BackupLogic.isBackupValid(zip.toFile(), manifest.toFile()));

        String[] fields = manifestFor(zip).trim().split("\\s+");
        Files.writeString(manifest, "0".repeat(64) + "  " + fields[1] + "  " + fields[2],
                StandardCharsets.UTF_8);
        assertFalse(BackupLogic.isBackupValid(zip.toFile(), manifest.toFile()), "mismatched SHA-256 must be rejected");

        Files.writeString(manifest, fields[0] + "  another.zip  " + fields[2], StandardCharsets.UTF_8);
        assertFalse(BackupLogic.isBackupValid(zip.toFile(), manifest.toFile()), "manifest filename must match the archive");

        Files.writeString(manifest, fields[0] + "  " + fields[1] + "  " + (Files.size(zip) + 1),
                StandardCharsets.UTF_8);
        assertFalse(BackupLogic.isBackupValid(zip.toFile(), manifest.toFile()), "manifest size must match the archive");
    }

    @Test
    void invalidBackupRejectsMissingManifestEmptyFileAndNonZip(@TempDir Path dir) throws Exception {
        Path zip = dir.resolve("backup-1.zip");
        Path manifest = dir.resolve("backup-1.sha256.txt");

        Files.write(zip, new byte[0]);
        assertFalse(BackupLogic.isBackupValid(zip.toFile(), manifest.toFile()), "empty archive and missing manifest are invalid");

        Files.writeString(zip, "not a zip archive", StandardCharsets.UTF_8);
        assertFalse(BackupLogic.isBackupValid(zip.toFile(), manifest.toFile()), "missing manifest is invalid");

        Files.writeString(manifest, manifestFor(zip), StandardCharsets.UTF_8);
        assertFalse(BackupLogic.isBackupValid(zip.toFile(), manifest.toFile()),
                "arbitrary bytes with a matching digest are not a valid ZIP archive");

        Files.writeString(manifest, "abc  backup-1.zip  " + Files.size(zip), StandardCharsets.UTF_8);
        assertFalse(BackupLogic.isBackupValid(zip.toFile(), manifest.toFile()), "malformed digest is invalid");
    }

    @Test
    void backupRejectsArchiveTamperingAfterManifestWasWritten(@TempDir Path dir) throws Exception {
        Path zip = dir.resolve("backup-1.zip");
        Path manifest = dir.resolve("backup-1.sha256.txt");
        writeValidZip(zip);
        Files.writeString(manifest, manifestFor(zip), StandardCharsets.UTF_8);
        assertTrue(BackupLogic.isBackupValid(zip.toFile(), manifest.toFile()));

        byte[] bytes = Files.readAllBytes(zip);
        bytes[bytes.length / 2] ^= 0x01;
        Files.write(zip, bytes);
        assertFalse(BackupLogic.isBackupValid(zip.toFile(), manifest.toFile()),
                "archive changes after manifest creation must be rejected");
    }

    @Test
    void diskGateMatchesOpsMathThreshold() {
        assertTrue(BackupLogic.hasEnoughDisk(10L * 1024 * 1024 * 1024, 5.0));
        assertFalse(BackupLogic.hasEnoughDisk(4L * 1024 * 1024 * 1024, 5.0));
    }

    private static void writeValidZip(Path zip) throws Exception {
        try (ZipOutputStream out = new ZipOutputStream(Files.newOutputStream(zip))) {
            out.putNextEntry(new ZipEntry("world/level.dat"));
            out.write("tntd-test-world-data".getBytes(StandardCharsets.UTF_8));
            out.closeEntry();
        }
    }

    private static String manifestFor(Path zip) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (InputStream in = Files.newInputStream(zip)) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) digest.update(buffer, 0, read);
        }
        StringBuilder hex = new StringBuilder();
        for (byte value : digest.digest()) hex.append(String.format("%02x", value & 0xff));
        return hex + "  " + zip.getFileName() + "  " + Files.size(zip) + "\n";
    }
}
