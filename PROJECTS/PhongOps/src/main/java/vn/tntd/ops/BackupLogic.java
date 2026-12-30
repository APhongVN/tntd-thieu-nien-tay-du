package vn.tntd.ops;

import java.io.File;
import java.nio.file.Path;
import java.util.Locale;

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

    /** Lập luận kiểm tra backup đã đủ an toàn chưa (có zip + manifest + kích thước > 0). */
    public static boolean isBackupValid(File zip, File manifest) {
        return zip != null && zip.isFile() && zip.length() > 0 && manifest != null && manifest.isFile();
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
