package vn.tntd.ops;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Toán chính sách backup + health thuần để unit test. */
public final class OpsMath {

    private OpsMath() {}

    public static final class BackupEntry {
        public final String name;
        public final long createdAt;
        public final long sizeBytes;
        public BackupEntry(String name, long createdAt, long sizeBytes) {
            this.name = name; this.createdAt = createdAt; this.sizeBytes = sizeBytes;
        }
    }

    /** Có đủ chỗ trống để sao lưu không (ngưỡng 5 GB). */
    public static boolean hasEnoughDisk(long freeBytes, double minFreeGb) {
        double freeGb = freeBytes / (1024.0 * 1024.0 * 1024.0);
        return freeGb >= minFreeGb;
    }

    /**
     * Chọn các bản sao lưu cần xóa theo chính sách: giữ N gần nhất, 7 ngày (1/ngày), 4 tuần (1/tuần).
     * Trả về danh sách tên cần xóa.
     */
    public static List<String> selectDeletions(List<BackupEntry> all, int keepRecent, int keepDaily, int keepWeekly) {
        List<BackupEntry> sorted = new ArrayList<>(all);
        sorted.sort(Comparator.comparingLong((BackupEntry e) -> e.createdAt).reversed());
        java.util.Set<String> keep = new java.util.HashSet<>();
        // recent
        for (int i = 0; i < sorted.size() && i < keepRecent; i++) keep.add(sorted.get(i).name);
        // daily: 1 đầu tiên gặp mỗi ngày (đi từ mới nhất)
        java.util.Set<Long> days = new java.util.HashSet<>();
        for (BackupEntry e : sorted) {
            if (days.size() >= keepDaily) break;
            long day = e.createdAt / 86_400_000L;
            if (days.add(day)) keep.add(e.name);
        }
        // weekly: 1 đầu tiên mỗi tuần
        java.util.Set<Long> weeks = new java.util.HashSet<>();
        for (BackupEntry e : sorted) {
            if (weeks.size() >= keepWeekly) break;
            long week = e.createdAt / (7L * 86_400_000L);
            if (weeks.add(week)) keep.add(e.name);
        }
        List<String> del = new ArrayList<>();
        for (BackupEntry e : sorted) if (!keep.contains(e.name)) del.add(e.name);
        return del;
    }

    public static boolean tpsWarn(double tps, double warnBelow) { return tps < warnBelow; }
    public static boolean msptWarn(double mspt, double warnAbove) { return mspt > warnAbove; }
    public static boolean heapWarn(long used, long max, double warnRatio) {
        return max > 0 && (used / (double) max) >= warnRatio;
    }
}
