package vn.tntd.ops;

import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.Enumeration;
import java.util.Locale;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/** Luật sao lưu thuần (không phụ thuộc Bukkit) — ISSUE-008 / IDEA-0201, IDEA-0202, IDEA-0204. */
public final class BackupLogic {

    private BackupLogic() {}

    /** Các tệp DB nóng không được copy thô (đã có bản sạch từ VACUUM INTO). */
    public static boolean isHotDbFile(String fileName) {
        if (fileName == null) return false;
        String n = fileName.toLowerCase(Locale.ROOT).replace('\\', '/');
        if (!n.contains("phongcore/")) return false;
        return n.endsWith("phong.db") || n.endsWith("phong.db-wal") || n.endsWith("phong.db-shm");
    }

    /** Có nên bỏ qua tệp này khi copy thư mục plugins không. */
    public static boolean shouldSkipOnPluginCopy(String relativePath) {
        return isHotDbFile(relativePath);
    }

    /**
     * Chỉ chấp nhận backup khi manifest khớp chính xác với ZIP và toàn bộ entry đọc được.
     * Manifest format: "<sha256>  <filename>  <zip-size>".
     */
    public static boolean isBackupValid(File zip, File manifest) {
        if (zip == null || !zip.isFile() || zip.length() <= 0
                || manifest == null || !manifest.isFile() || manifest.length() <= 0) {
            return false;
        }

        try {
            String manifestText = Files.readString(manifest.toPath(), StandardCharsets.UTF_8).trim();
            String[] fields = manifestText.split("\\s+");
            if (fields.length != 3) return false;

            String expectedHash = fields[0].toLowerCase(Locale.ROOT);
            if (!expectedHash.matches("[0-9a-f]{64}")) return false;
            if (!zip.getName().equals(fields[1])) return false;

            long declaredSize;
            try {
                declaredSize = Long.parseLong(fields[2]);
            } catch (NumberFormatException invalidSize) {
                return false;
            }
            if (declaredSize != zip.length()) return false;

            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            try (InputStream in = Files.newInputStream(zip.toPath())) {
                byte[] buffer = new byte[65536];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    digest.update(buffer, 0, read);
                }
            }
            if (!expectedHash.equals(toHex(digest.digest()))) return false;

            return hasReadableZipEntries(zip);
        } catch (Exception invalidBackup) {
            return false;
        }
    }

    private static boolean hasReadableZipEntries(File zip) throws Exception {
        try (ZipFile archive = new ZipFile(zip)) {
            Enumeration<? extends ZipEntry> entries = archive.entries();
            boolean hasFile = false;
            byte[] buffer = new byte[65536];

            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                if (entry.isDirectory()) continue;
                hasFile = true;

                CRC32 crc = new CRC32();
                long bytesRead = 0;
                try (InputStream in = archive.getInputStream(entry)) {
                    int read;
                    while ((read = in.read(buffer)) != -1) {
                        crc.update(buffer, 0, read);
                        bytesRead += read;
                    }
                }

                if (entry.getSize() >= 0 && bytesRead != entry.getSize()) return false;
                if (entry.getCrc() >= 0 && crc.getValue() != entry.getCrc()) return false;
            }
            return hasFile;
        }
    }

    private static String toHex(byte[] bytes) {
        StringBuilder out = new StringBuilder(bytes.length * 2);
        for (byte value : bytes) out.append(String.format(Locale.ROOT, "%02x", value & 0xff));
        return out.toString();
    }

    /** Kiểm tra phần trăm dung lượng trống tối thiểu trước khi backup. */
    public static boolean hasEnoughDisk(long freeBytes, double minGb) {
        return freeBytes >= (long) (minGb * 1024L * 1024L * 1024L);
    }

    /** Đường dẫn tương đối của tệp trong thư mục gốc, chuẩn hóa dấu /. */
    public static String relPath(Path root, Path file) {
        return root.relativize(file).toString().replace('\\', '/');
    }
}
