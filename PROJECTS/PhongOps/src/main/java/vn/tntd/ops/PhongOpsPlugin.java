package vn.tntd.ops;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import vn.aphongvn.phong.api.AdminRegistry;
import vn.aphongvn.phong.api.PlatformAdapter;
import vn.aphongvn.phong.api.TextStyle;
import vn.aphongvn.phong.core.PhongCore;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * PhongOps 1.0.0 — vận hành (phụ thuộc PhongCore).
 * - Backup định kỳ 6h: save-off → save-all flush → copy world + plugin data + configs (SQLite backup API
 *   cho phong.db) → save-on (luôn luôn, kể cả lỗi) → zip async → SHA-256 manifest → giữ 4 recent / 7 daily / 4 weekly;
 *   bỏ qua và cảnh báo nếu ổ đĩa còn < 5 GB.
 * - Health: TPS, MSPT, heap, đĩa; cảnh báo trong game và qua PhongBot.
 * - Restore: script offline `SCRIPTS\p24_restore.ps1` có dry-run.
 * - Resource pack tùy chọn: build zip + SHA-1, phục vụ LAN; game vẫn chơi được nếu không dùng.
 */
public final class PhongOpsPlugin extends JavaPlugin {

    private static final String PREFIX = "§b[TNTD] §7";

    private PhongCore core;
    private PlatformAdapter adapter;
    private BukkitTask backupTask;
    private BukkitTask healthTask;
    private BukkitTask livePlayersTask;
    private ResourcePackService resourcePack;
    private CompensationService compensation;
    private volatile long lastAlertAt = 0L;
    private volatile String lastBackupName = "";
    private volatile long lastBackupTime = 0L;
    private volatile boolean backupRunning = false;
    private volatile boolean lastBackupFailed = false;
    private volatile String lastBackupError = "";
    private final Map<String, Long> lastNoticeAt = new ConcurrentHashMap<>();

    public PhongCore core() { return core; }
    public PlatformAdapter adapter() { return adapter; }

    public void msg(CommandSender sender, String text) {
        if (sender == null) return;
        if (core != null && core.messages() != null) core.messages().sendRaw(sender, PREFIX + text);
        else if (sender instanceof Player p) adapter.sendMessage(p, Component.text(PREFIX + text));
    }

    @Override
    public void onEnable() {
        core = PhongCore.get();
        if (core == null) {
            getLogger().severe("Thiếu PhongCore — PhongOps không thể khởi động!");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        saveDefaultConfig();
        adapter = core.adapter();

        long hours = Math.max(1, getConfig().getLong("backup.interval-hours", 6));
        long ticks = hours * 3600L * 20L;
        backupTask = Bukkit.getScheduler().runTaskTimer(this, () -> runBackup("định kỳ"), ticks, ticks);
        healthTask = Bukkit.getScheduler().runTaskTimer(this, this::checkHealth, 600L, 1200L);
        livePlayersTask = Bukkit.getScheduler().runTaskTimer(this, this::exportLivePlayers, 20L, 100L);
        Bukkit.getScheduler().runTaskTimer(this, this::runAuditTick, 400L, 1200L);
        resourcePack = new ResourcePackService(this);
        compensation = new CompensationService(core.database());
        getServer().getPluginManager().registerEvents(resourcePack, this);
        if (getConfig().getBoolean("resourcepack.enabled", false)) {
            String rp = resourcePack.enable();
            getLogger().info("ResourcePack: " + rp);
        }

        registerAdmin();
        getLogger().info("PhongOps 1.0.0 bật — sao lưu mỗi " + hours + "h, ổ đĩa tối thiểu "
                + getConfig().getDouble("backup.min-free-gb", 5.0) + " GB.");
    }

    @Override
    public void onDisable() {
        if (backupTask != null) backupTask.cancel();
        if (healthTask != null) healthTask.cancel();
        if (livePlayersTask != null) livePlayersTask.cancel();
        if (resourcePack != null) resourcePack.disable();
        // Cho tiến trình sao lưu đang chạy xong tối đa 20 giây để không bị ngắt giữa chừng
        long deadline = System.currentTimeMillis() + 20_000L;
        while (backupRunning && System.currentTimeMillis() < deadline) {
            try { Thread.sleep(50L); } catch (InterruptedException e) { break; }
        }
        getLogger().info("PhongOps 1.0.0 tắt.");
    }

    private void registerAdmin() {
        AdminRegistry admin = core.admin();
        if (admin == null) return;
        admin.registerPage(new AdminRegistry.AdminPage() {
            @Override public String id() { return "ops"; }
            @Override public int order() { return 50; }
            @Override public String title() { return "PhongOps"; }
            @Override public List<String> lines() {
                List<String> out = new ArrayList<>();
                out.add(healthSummary());
                out.add("Audit: /phongadmin ops audit (BotAdmin thật)");
                out.add("Backup gần nhất: " + (lastBackupName.isEmpty() ? "chưa có" : lastBackupName));
                out.add(resourcePack == null ? "Resource pack: chưa khởi động" : resourcePack.statusText());
                out.add("Bồi thường đã ghi: " + (compensation == null ? 0 : compensation.countAll()));
                out.add("Lệnh: /phongadmin ops backup|list|health|resourcepack <build|on|off|status>|compensate <player> <lt> <lý do>");
                return out;
            }
        });
        admin.registerSubcommand("ops", args -> handleAdminOps(args));
    }

    private String handleAdminOps(String[] args) {
        if (args.length < 2) return "Dùng: /phongadmin ops backup|list|health|audit|resourcepack <build|on|off|status>";
        switch (args[1].toLowerCase()) {
            case "audit":
                return auditReport();
            case "backup":
                runBackup("admin");
                return "Đã bắt đầu sao lưu (xem log).";
            case "list":
                return listBackups();
            case "health":
                return healthSummary();
            case "resourcepack": {
                if (args.length < 3) return resourcePack == null ? "Chưa khởi động" : resourcePack.statusText();
                String act = args[2].toLowerCase();
                if (act.equals("build")) {
                    File f = resourcePack.build();
                    return f == null ? resourcePack.statusText() : "Đã dựng " + f.getName() + " (" + f.length() + " B), SHA-1 " + resourcePack.sha1Hex();
                }
                if (act.equals("on")) return resourcePack.enable();
                if (act.equals("off")) { resourcePack.disable(); return "Đã tắt resource pack."; }
                return resourcePack.statusText();
            }
            case "compensate":
            case "comp": {
                // /phongadmin ops compensate <player> <lt> <lý do...> → gửi thư bồi thường vào /hopthu
                if (args.length < 4) return "Dùng: /phongadmin ops compensate <player> <so_linh_thach> <ly_do>";
                org.bukkit.OfflinePlayer target = Bukkit.getOfflinePlayer(args[2]);
                if (target == null || target.getUniqueId() == null) return "Không tìm thấy người chơi: " + args[2];
                long lt;
                try { lt = Long.parseLong(args[3].replace(".", "")); }
                catch (NumberFormatException e) { return "Số Linh Thạch không hợp lệ: " + args[3]; }
                if (lt <= 0 || lt > 10_000_000L) return "Số Linh Thạch phải từ 1 đến 10.000.000.";
                StringBuilder reason = new StringBuilder();
                for (int i = 4; i < args.length; i++) { if (i > 4) reason.append(' '); reason.append(args[i]); }
                String mailId = compensation == null ? null : compensation.compensate(target.getUniqueId(), target, lt, reason.toString(), "console");
                if (mailId == null) return "Bồi thường thất bại (DB chưa sẵn sàng).";
                getLogger().info("[Audit] compensate " + target.getName() + " +" + lt + " LT mail=" + mailId + " lý do=" + reason);
                return "Đã gửi bồi thường " + lt + " Linh Thạch cho " + (target.getName() == null ? target.getUniqueId() : target.getName())
                        + " qua /hopthu (mail " + mailId + ", lý do: " + reason + ").";
            }
            default:
                return "Dùng: /phongadmin ops backup|list|health|resourcepack <build|on|off|status>|compensate <player> <lt> <lý do>";
        }
    }

    // ===================== BACKUP =====================

    /** Xuất ảnh chụp người chơi đang online (ping thật, HP, thế giới, tọa độ) cho Control Hub đọc. */
    private void exportLivePlayers() {
        try {
            List<Player> online = new ArrayList<>(Bukkit.getOnlinePlayers());
            StringBuilder sb = new StringBuilder(online.size() * 120 + 64);
            sb.append("{\"updated\":").append(System.currentTimeMillis()).append(",\"players\":[");
            boolean first = true;
            for (Player p : online) {
                if (p == null || !p.isOnline()) continue;
                if (!first) sb.append(',');
                first = false;
                sb.append('{');
                sb.append("\"name\":\"").append(escJson(p.getName())).append("\",");
                sb.append("\"uuid\":\"").append(escJson(p.getUniqueId().toString())).append("\",");
                sb.append("\"world\":\"").append(escJson(p.getWorld() == null ? "world" : p.getWorld().getName())).append("\",");
                sb.append("\"ping\":").append(Math.max(0, p.getPing())).append(',');
                sb.append("\"hp\":").append(Math.round(p.getHealth() * 10.0) / 10.0).append(',');
                sb.append("\"food\":").append(p.getFoodLevel()).append(',');
                sb.append("\"gamemode\":\"").append(escJson(p.getGameMode() == null ? "survival" : p.getGameMode().name().toLowerCase(Locale.ROOT))).append("\",");
                sb.append("\"pos\":[").append(Math.round(p.getLocation().getX() * 10.0) / 10.0).append(',')
                        .append(Math.round(p.getLocation().getY() * 10.0) / 10.0).append(',')
                        .append(Math.round(p.getLocation().getZ() * 10.0) / 10.0).append(']');
                sb.append('}');
            }
            sb.append("]}");
            File dir = getDataFolder();
            if (!dir.exists()) dir.mkdirs();
            File tmp = new File(dir, "live_players.json.tmp");
            File dst = new File(dir, "live_players.json");
            Files.write(tmp.toPath(), sb.toString().getBytes(StandardCharsets.UTF_8));
            try {
                Files.move(tmp.toPath(), dst.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException atomicFail) {
                Files.move(tmp.toPath(), dst.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (Throwable t) {
            getLogger().warning("exportLivePlayers lỗi: " + t.getMessage());
        }
    }

    private static String escJson(String s) {
        if (s == null) return "";
        StringBuilder b = new StringBuilder(s.length() + 8);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"': b.append("\\\""); break;
                case '\\': b.append("\\\\"); break;
                case '\n': b.append("\\n"); break;
                case '\r': b.append("\\r"); break;
                case '\t': b.append("\\t"); break;
                default:
                    if (c < 0x20) b.append(String.format("\\u%04x", (int) c));
                    else b.append(c);
            }
        }
        return b.toString();
    }

    public void runBackupNow() {
        runBackup("API");
    }

    /** Quy trình async (IDEA-0201): main thread tắt auto-save + flush → worker nền copy (loại DB nóng) → zip/SHA-256 → dọn bản cũ. */
    public void runBackup(String reason) {
        if (backupRunning) {
            getLogger().info("[PhongOps] Bỏ qua sao lưu (" + reason + "): đang có tiến trình khác.");
            return;
        }
        File serverDir = Bukkit.getWorldContainer();
        long free = serverDir.getUsableSpace();
        double minGb = getConfig().getDouble("backup.min-free-gb", 5.0);
        if (!BackupLogic.hasEnoughDisk(free, minGb)) {
            String alert = "Ổ đĩa còn " + String.format(Locale.ROOT, "%.2f", free / 1073741824.0)
                    + " GB (< " + minGb + " GB) — BỎ QUA SAO LƯU!";
            lastBackupFailed = true; lastBackupError = alert;
            alertOnce("backup-disk-" + (free / 1073741824L), alert, 3_600_000L);
            return;
        }
        backupRunning = true;
        String stamp = new SimpleDateFormat("yyyyMMdd-HHmmss").format(new Date());
        File root = new File(serverDir, getConfig().getString("backup.folder", "PHONGOPS_BACKUPS"));
        File stage = new File(root, "stage-" + stamp);
        try {
            for (World w : Bukkit.getWorlds()) {
                try { w.setAutoSave(false); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongOps/src/main/java/vn/tntd/ops/PhongOpsPlugin.java", ignored); }
            }
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "save-all flush");
        } catch (Throwable t) {
            getLogger().warning("save-all lỗi: " + t);
        }
        // Copy nặng + zip chạy hoàn toàn trên luồng nền (không chặn main thread — ISSUE-008)
        Bukkit.getScheduler().runTaskAsynchronously(this, () -> {
            try {
                if (!stage.mkdirs()) throw new IOException("Không tạo được thư mục tạm " + stage);
                // 1. SQLite backup API (VACUUM INTO) qua writer thread của PhongCore — bản sạch
                File phongDb = new File(serverDir, "plugins/PhongCore/phong.db");
                File stageDbDir = new File(stage, "plugins/PhongCore");
                stageDbDir.mkdirs();
                if (phongDb.exists()) {
                    sqliteBackup(phongDb, new File(stageDbDir, "phong.db"));
                }
                // 2. Copy worlds
                for (String wName : getConfig().getStringList("backup.include-worlds")) {
                    File wDir = new File(serverDir, wName);
                    if (wDir.exists() && wDir.isDirectory()) copyDir(wDir.toPath(), new File(stage, wName).toPath(), false, false);
                }
                // 3. Copy plugin data — BỎ QUA phong.db/phong.db-wal/shm để không đè bản VACUUM INTO sạch
                boolean skipJars = getConfig().getBoolean("backup.skip-plugin-jars", false);
                File pDir = new File(serverDir, "plugins");
                if (pDir.exists()) copyDir(pDir.toPath(), new File(stage, "plugins").toPath(), skipJars, true);
                for (String extra : getConfig().getStringList("backup.include-dirs")) {
                    File d = new File(serverDir, extra);
                    if (d.exists() && d.isDirectory()) copyDir(d.toPath(), new File(stage, extra).toPath(), false, false);
                }
                for (String f : new String[]{"server.properties", "spigot.yml", "bukkit.yml", "paper-global.yml", "paper-world-defaults.yml"}) {
                    File src = new File(serverDir, f);
                    if (!src.exists()) src = new File(serverDir, "config/" + f);
                    if (src.exists()) copyDir(src.toPath(), new File(stage, f).toPath(), false, false);
                }
                // 4. Zip + SHA-256 manifest
                File zip = new File(root, "backup-" + stamp + ".zip");
                zipDir(stage, zip);
                File manifest = new File(root, "backup-" + stamp + ".sha256.txt");
                writeSha256Manifest(zip, manifest);
                deleteRecursive(stage.toPath());
                if (BackupLogic.isBackupValid(zip, manifest)) {
                    lastBackupName = zip.getName();
                    lastBackupFailed = false; lastBackupError = "";
                    lastBackupTime = System.currentTimeMillis();
                    pruneOldBackups(root);
                    getLogger().info("[PhongOps] Sao lưu xong (" + reason + "): " + zip.getName()
                            + " (" + zip.length() + " B) + " + manifest.getName());
                } else {
                    lastBackupFailed = true; lastBackupError = "zip/manifest không hợp lệ";
                    getLogger().warning("[PhongOps] Backup không hợp lệ (zip/manifest thiếu) — giữ nguyên bản cũ.");
                }
            } catch (Throwable t) {
                lastBackupFailed = true; lastBackupError = String.valueOf(t.getMessage());
                getLogger().warning("[PhongOps] Backup lỗi: " + t);
            } finally {
                // LUÔN bật lại save-on trên main thread
                Bukkit.getScheduler().runTask(this, () -> {
                    for (World w : Bukkit.getWorlds()) {
                        try { w.setAutoSave(true); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongOps/src/main/java/vn/tntd/ops/PhongOpsPlugin.java", ignored); }
                    }
                });
                backupRunning = false;
            }
        });
    }

    /** Chạy VACUUM INTO qua sqlite-jdbc (không copy byte nóng) — ISSUE-008. */
    private void sqliteBackup(File srcDb, File dst) {
        try {
            Class<?> c = Class.forName("vn.aphongvn.phong.core.Database");
            Object db = PhongCore.get().database();
            File dstAbs = dst.getAbsoluteFile();
            java.util.concurrent.CountDownLatch latch = new java.util.concurrent.CountDownLatch(1);
            c.getMethod("backupTo", File.class, Runnable.class).invoke(db, dstAbs, (Runnable) latch::countDown);
            latch.await(15, java.util.concurrent.TimeUnit.SECONDS);
            if (dst.exists() && dst.length() > 0) return;
        } catch (Throwable t) {
            getLogger().warning("sqliteBackup qua API lỗi: " + t);
        }
        // Fallback: tự mở kết nối sqlite và VACUUM INTO (không copy thô file WAL đang nóng)
        try {
            Class<?> dm = Class.forName("java.sql.DriverManager");
            Object conn = dm.getMethod("getConnection", String.class).invoke(null, "jdbc:sqlite:" + srcDb.getAbsolutePath());
            try (java.sql.Statement st = ((java.sql.Connection) conn).createStatement()) {
                if (dst.exists()) dst.delete();
                st.execute("VACUUM INTO '" + dst.getAbsolutePath().replace("'", "''") + "'");
            } finally {
                try { ((java.sql.Connection) conn).close(); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongOps/src/main/java/vn/tntd/ops/PhongOpsPlugin.java", ignored); }
            }
        } catch (Throwable t) {
            getLogger().warning("sqliteBackup VACUUM INTO fallback lỗi: " + t);
        }
    }

    private void copyDir(Path src, Path dst, boolean skipJars) throws IOException {
        copyDir(src, dst, skipJars, false);
    }

    private void copyDir(Path src, Path dst, boolean skipJars, boolean skipHotDb) throws IOException {
        if (!Files.exists(src)) return;
        try (Stream<Path> walk = Files.walk(src)) {
            walk.forEach(p -> {
                try {
                    String rel = src.relativize(p).toString().replace('\\', '/');
                    if (skipHotDb && BackupLogic.shouldSkipOnPluginCopy(rel)) return;
                    Path target = dst.resolve(src.relativize(p).toString());
                    if (Files.isDirectory(p)) {
                        Files.createDirectories(target);
                    } else {
                        if (skipJars && p.toString().toLowerCase().endsWith(".jar")) return;
                        Files.createDirectories(target.getParent());
                        Files.copy(p, target, StandardCopyOption.REPLACE_EXISTING);
                    }
                } catch (IOException ignored) {}
            });
        }
    }

    private void zipDir(File stage, File zip) throws IOException {
        if (zip.exists()) zip.delete();
        try (ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(zip.toPath()));
             Stream<Path> walk = Files.walk(stage.toPath())) {
            walk.filter(Files::isRegularFile).forEach(p -> {
                try {
                    String rel = stage.toPath().relativize(p).toString().replace('\\', '/');
                    zos.putNextEntry(new ZipEntry(rel));
                    Files.copy(p, zos);
                    zos.closeEntry();
                } catch (IOException ignored) {}
            });
        }
    }

    private void writeSha256Manifest(File zip, File manifest) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] hash;
        try (java.io.InputStream in = Files.newInputStream(zip.toPath())) {
            byte[] buf = new byte[65536];
            int n;
            while ((n = in.read(buf)) > 0) md.update(buf, 0, n);
        }
        hash = md.digest();
        StringBuilder sb = new StringBuilder();
        for (byte b : hash) sb.append(String.format("%02x", b));
        String content = sb + "  " + zip.getName() + "  " + zip.length() + "\n";
        Files.write(manifest.toPath(), content.getBytes(StandardCharsets.UTF_8));
    }

    private void deleteRecursive(Path p) {
        try (Stream<Path> walk = Files.walk(p)) {
            walk.sorted(java.util.Comparator.reverseOrder()).forEach(x -> {
                try { Files.deleteIfExists(x); } catch (IOException ignored) {}
            });
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongOps/src/main/java/vn/tntd/ops/PhongOpsPlugin.java", ignored); }
    }

    private void pruneOldBackups(File root) {
        File[] files = root.listFiles((d, name) -> name.startsWith("backup-") && name.endsWith(".zip"));
        if (files == null) return;
        List<OpsMath.BackupEntry> list = new ArrayList<>();
        for (File f : files) {
            list.add(new OpsMath.BackupEntry(f.getName(), f.lastModified(), f.length()));
        }
        List<String> del = OpsMath.selectDeletions(list,
                getConfig().getInt("backup.keep-recent", 4),
                getConfig().getInt("backup.keep-daily", 7),
                getConfig().getInt("backup.keep-weekly", 4));
        for (String name : del) {
            File z = new File(root, name);
            if (z.exists() && z.delete()) {
                String base = name.substring(0, name.length() - 4);
                new File(root, base + ".sha256.txt").delete();
            }
        }
    }

    public String listBackups() {
        File root = new File(Bukkit.getWorldContainer(), getConfig().getString("backup.folder", "PHONGOPS_BACKUPS"));
        File[] files = root.listFiles((d, name) -> name.startsWith("backup-") && name.endsWith(".zip"));
        if (files == null || files.length == 0) return "Chưa có bản sao lưu nào.";
        List<File> list = new ArrayList<>(java.util.Arrays.asList(files));
        list.sort((a, b) -> Long.compare(b.lastModified(), a.lastModified()));
        StringBuilder sb = new StringBuilder("Bản sao lưu (" + list.size() + "): ");
        for (int i = 0; i < Math.min(10, list.size()); i++) {
            File f = list.get(i);
            sb.append("\n- ").append(f.getName()).append(" (").append(f.length() / 1048576).append(" MB)");
        }
        return sb.toString();
    }

    // ===================== HEALTH =====================

    public String healthSummary() {
        double[] tps = Bukkit.getTPS();
        double mspt = Bukkit.getAverageTickTime();
        Runtime rt = Runtime.getRuntime();
        long used = rt.totalMemory() - rt.freeMemory();
        long max = rt.maxMemory();
        long diskFree = Bukkit.getWorldContainer().getUsableSpace();
        return String.format(Locale.ROOT,
                "TPS %.2f | MSPT %.2f ms | Heap %d/%d MB (%.0f%%) | Đĩa trống %.1f GB | Backup gần nhất %s",
                tps[0], mspt, used / 1048576, max / 1048576, (used * 100.0 / Math.max(1, max)),
                diskFree / 1073741824.0, lastBackupName.isEmpty() ? "chưa có" : lastBackupName);
    }

    private void checkHealth() {
        long now = System.currentTimeMillis();
        long cooldown = getConfig().getLong("health.alert-cooldown-minutes", 15) * 60_000L;
        if (now - lastAlertAt < cooldown) return;
        StringBuilder warn = new StringBuilder();
        double[] tps = Bukkit.getTPS();
        double mspt = Bukkit.getAverageTickTime();
        Runtime rt = Runtime.getRuntime();
        long used = rt.totalMemory() - rt.freeMemory();
        long max = rt.maxMemory();
        long diskFree = Bukkit.getWorldContainer().getUsableSpace();
        if (OpsMath.tpsWarn(tps[0], getConfig().getDouble("health.tps-warn", 18.0))) warn.append("TPS thấp (").append(String.format(Locale.ROOT, "%.2f", tps[0])).append(") ");
        if (OpsMath.msptWarn(mspt, getConfig().getDouble("health.mspt-warn", 40.0))) warn.append("MSPT cao (").append(String.format(Locale.ROOT, "%.1f", mspt)).append("ms) ");
        if (OpsMath.heapWarn(used, max, getConfig().getDouble("health.heap-warn", 0.85))) warn.append("Heap >85% ");
        double diskGb = diskFree / 1073741824.0;
        if (diskGb < getConfig().getDouble("health.disk-warn-gb", 5.0)) warn.append("Đĩa trống thấp (").append(String.format(Locale.ROOT, "%.1f", diskGb)).append(" GB) ");
        if (warn.length() > 0) {
            lastAlertAt = now;
            alertAll("CẢNH BÁO SỨC KHOẺ: " + warn);
        }
    }

    private void alertAll(String text) {
        String msg = text == null ? "" : text.trim();
        if (msg.isEmpty()) return;
        boolean botHandled = false;
        try {
            var bot = Bukkit.getPluginManager().getPlugin("PhongBot");
            if (bot != null) {
                bot.getClass().getMethod("notifyOpsAlert", String.class).invoke(bot, msg);
                botHandled = true;
            }
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongOps/src/main/java/vn/tntd/ops/PhongOpsPlugin.java", ignored); }
        // Chỉ gửi 1 lần trong game cho người chơi (tránh trùng với PhongBot gửi staff/Discord) và 1 dòng log.
        String line = "§c" + msg;
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (!botHandled || (!p.hasPermission("phong.admin") && !p.hasPermission("phong.bot.admin") && !p.isOp())) {
                if (core != null && core.messages() != null) core.messages().sendRaw(p, core.messages().prefix() + line);
                else p.sendMessage(TextStyle.legacy(core == null ? msg : core.messages().prefix() + line));
            }
        }
        if (!botHandled) {
            getLogger().warning(msg);
            if (core != null && core.messages() != null) core.broadcast(line);
        }
    }

    // ===================== BOTADMIN — AUDIT THẬT =====================

    public List<OpsAuditLogic.Check> runAudit() {
        long now = System.currentTimeMillis();
        List<OpsAuditLogic.Check> out = new ArrayList<>();

        // 1) AntiCheat (GrimAC)
        org.bukkit.plugin.Plugin grim = Bukkit.getPluginManager().getPlugin("GrimAC");
        boolean grimPresent = grim != null;
        boolean grimEnabled = grim != null && grim.isEnabled();
        out.add(OpsAuditLogic.pluginCheck("AntiCheat (GrimAC)", grimPresent, grimEnabled,
                grimPresent ? grim.getDescription().getVersion() : "", now));

        // 2) AntiBot / AntiCrash / AntiNoComCrash / AntiLog (theo plugin thực tế: PhongGuard + AuthMe)
        org.bukkit.plugin.Plugin guard = Bukkit.getPluginManager().getPlugin("PhongGuard");
        boolean guardPresent = guard != null;
        boolean guardEnabled = guard != null && guard.isEnabled();
        if (!guardPresent) {
            out.add(new OpsAuditLogic.Check("AntiBot / AntiCrash (PhongGuard)", "CRITICAL", "chưa cài PhongGuard", "Cài PhongGuard để có chống bot/spam/flood/crash.", now));
        } else if (!guardEnabled) {
            out.add(new OpsAuditLogic.Check("AntiBot / AntiCrash (PhongGuard)", "CRITICAL", "PhongGuard đã cài nhưng đang TẮT", "Bật lại PhongGuard (kiểm tra /tntdguard status).", now));
        } else {
            boolean lockdown = false;
            long flags = 0;
            try {
                lockdown = Boolean.TRUE.equals(guard.getClass().getMethod("isLockdownEnabled").invoke(guard));
                Object all = guard.getClass().getMethod("allFlags").invoke(guard);
                if (all instanceof Map<?, ?> m) flags = m.size();
            } catch (Throwable ignored) { }
            String detail = "đang bật · lockdown=" + lockdown + " · người có cờ anti-autofarm=" + flags;
            String guidance = lockdown ? "Lockdown đang BẬT: người mới sẽ bị chặn — tắt nếu cần mở cửa." : "Lockdown đang tắt (bình thường khi mở cửa).";
            out.add(new OpsAuditLogic.Check("AntiBot / AntiCrash (PhongGuard)", "OK", detail, guidance, now));
        }
        // AntiNoComCrash: không có plugin tên riêng trên Paper; xác minh thành phần thực tế
        String srvName = (Bukkit.getServer().getName() + " " + Bukkit.getVersion()).toLowerCase(Locale.ROOT);
        boolean paperHas = srvName.contains("paper") || srvName.contains("folia") || srvName.contains("pufferfish");
        out.add(new OpsAuditLogic.Check("AntiNoComCrash", paperHas ? "OK" : "WARN",
                paperHas ? "Paper 1.21.11 tự chặn ping/status NBT crash (PacketLimiter) + PhongGuard giới hạn entity/chunk" : "Không phát hiện Paper",
                paperHas ? "" : "Dùng Paper/Folia hoặc plugin AntiCrash bổ sung.", now));
        // AntiLog: Paper dùng AuthMe ForceSingleSession (Fabric PhongAntiLog không chạy trên Paper)
        org.bukkit.plugin.Plugin auth = Bukkit.getPluginManager().getPlugin("AuthMe");
        boolean authPresent = auth != null && auth.isEnabled();
        boolean fss = true, otherAcc = false;
        // Xác minh trực tiếp từ file AuthMe/config.yml (không đoán)
        try {
            File ac = new File(Bukkit.getWorldContainer(), "plugins/AuthMe/config.yml");
            if (ac.isFile()) {
                for (String ln : Files.readAllLines(ac.toPath(), StandardCharsets.UTF_8)) {
                    String s = ln.trim();
                    if (s.startsWith("ForceSingleSession:")) fss = s.endsWith("true");
                    if (s.startsWith("displayOtherAccounts:")) otherAcc = s.endsWith("true");
                }
            }
        } catch (Throwable ignored) { }
        out.add(OpsAuditLogic.authMeCheck(authPresent, fss, otherAcc, 0, now));
        out.add(new OpsAuditLogic.Check("AntiLog (đăng nhập trùng)", authPresent && fss ? "OK" : "WARN",
                "Paper: AuthMe ForceSingleSession=" + fss + " (mod Fabric PhongAntiLog 1.0.0 chỉ dành cho client/singleplayer, không phải plugin Paper)",
                authPresent && fss ? "" : "Bật AuthMe ForceSingleSession=true hoặc dùng chặn session phía proxy.", now));

        // 3) ClearLag
        org.bukkit.plugin.Plugin cl = Bukkit.getPluginManager().getPlugin("ClearLAGGG");
        boolean clPresent = cl != null && cl.isEnabled();
        boolean clAuto = false; int clInterval = 0; boolean clWarn = false;
        if (clPresent) {
            try {
                File c = new File(cl.getDataFolder(), "config.yml");
                if (c.isFile()) {
                    boolean inEc = false;
                    for (String ln : Files.readAllLines(c.toPath(), StandardCharsets.UTF_8)) {
                        String s = ln.trim();
                        if (s.startsWith("entity-clear:")) { inEc = true; continue; }
                        if (inEc && s.startsWith("auto-clear-interval:")) {
                            clInterval = Integer.parseInt(s.substring(s.indexOf(':') + 1).trim());
                            clAuto = clInterval > 0;
                        }
                        if (inEc && s.startsWith("enabled:")) { inEc = s.endsWith("true"); }
                    }
                }
            } catch (Throwable ignored) { }
        }
        // P48: PhongCore built-in ClearLagTask thay thế plugin ngoài
        boolean builtinCl = false;
        org.bukkit.plugin.Plugin pcPlug = Bukkit.getPluginManager().getPlugin("PhongCore");
        if (pcPlug != null && pcPlug.getConfig().getBoolean("clearlag.enabled", false)) builtinCl = true;
out.add(OpsAuditLogic.clearanceCheck(clPresent || builtinCl, clAuto || builtinCl,
                builtinCl ? (int) Math.max(60L, pcPlug.getConfig().getLong("clearlag.interval-seconds", 600L)) : clInterval, clWarn || builtinCl, now));

        // 4) Backup — đọc thật từ thư mục PHONGOPS_BACKUPS
        File broot = new File(Bukkit.getWorldContainer(), getConfig().getString("backup.folder", "PHONGOPS_BACKUPS"));
        File[] zips = broot.listFiles((d, nm) -> nm.startsWith("backup-") && nm.endsWith(".zip"));
        File latest = null;
        if (zips != null) for (File z : zips) if (latest == null || z.lastModified() > latest.lastModified()) latest = z;
        long age = latest == null ? -1 : now - latest.lastModified();
        long maxAge = Math.max(1, getConfig().getLong("backup.interval-hours", 6)) * 2L * 3_600_000L;
        out.add(OpsAuditLogic.backupCheck(latest != null, Math.max(0, age), maxAge, lastBackupFailed, latest == null ? 0 : latest.length(), now));

        // 5) TPS/MSPT/Heap/disk
        double[] tps = Bukkit.getTPS();
        double mspt = Bukkit.getAverageTickTime();
        Runtime rt = Runtime.getRuntime();
        long used = rt.totalMemory() - rt.freeMemory(), max = rt.maxMemory();
        double diskGb = Bukkit.getWorldContainer().getUsableSpace() / 1073741824.0;
        boolean tpsBad = OpsMath.tpsWarn(tps[0], getConfig().getDouble("health.tps-warn", 18.0));
        boolean msptBad = OpsMath.msptWarn(mspt, getConfig().getDouble("health.mspt-warn", 40.0));
        out.add(new OpsAuditLogic.Check("TPS/MSPT", tpsBad || msptBad ? "WARN" : "OK",
                String.format(Locale.ROOT, "TPS %.2f · MSPT %.1f ms", tps[0], mspt),
                tpsBad || msptBad ? "Kiểm tra load chunk/entity, giảm view-distance hoặc bật ClearLag." : "", now));
        boolean heapBad = OpsMath.heapWarn(used, max, getConfig().getDouble("health.heap-warn", 0.85));
        out.add(new OpsAuditLogic.Check("Heap", heapBad ? "WARN" : "OK",
                String.format(Locale.ROOT, "%d/%d MB (%.0f%%)", used / 1048576, max / 1048576, used * 100.0 / Math.max(1, max)),
                heapBad ? "Tăng -Xmx hoặc rà soát memory leak/entity." : "", now));
        out.add(new OpsAuditLogic.Check("Ổ đĩa", diskGb < 5.0 ? "WARN" : "OK", String.format(Locale.ROOT, "%.1f GB trống", diskGb),
                diskGb < 5.0 ? "Dọn log/backup cũ; backup sẽ bị bỏ qua nếu < 5 GB." : "", now));

        // 6) Trạng thái plugin/mod quan trọng & tính năng chưa bật
        for (String pl : new String[]{"PhongCore","PhongRpg","PhongSkills","PhongGuard","PhongWorld","PhongNpc","PhongBoss","PhongEconomy","PhongCraft","PhongOps","PhongBot","WorldGuard","Multiverse-Core","Essentials","LuckPerms","Vault","GrimAC","AuthMe"}) {
            org.bukkit.plugin.Plugin p = Bukkit.getPluginManager().getPlugin(pl);
            if (p == null || !p.isEnabled()) {
                out.add(new OpsAuditLogic.Check("Plugin " + pl, "CRITICAL", p == null ? "chưa cài/không load" : "đang disable", "Kiểm tra plugins/" + pl + " và log khởi động.", now));
            }
        }
        // Lệnh phát hiện tính năng bị tắt qua /flag list hoặc config
        try {
            File pw = new File(Bukkit.getWorldContainer(), "plugins/PhongWorld/config.yml");
            if (pw.isFile()) {
                String txt = String.join("\n", Files.readAllLines(pw.toPath(), StandardCharsets.UTF_8));
                if (txt.contains("block-unauthorized-entry: true") && txt.contains("require-auth: true")) {
                    out.add(new OpsAuditLogic.Check("Cổng 5 cõi", "OK", "khóa cổng theo bậc + yêu cầu đăng nhập", "", now));
                } else {
                    out.add(new OpsAuditLogic.Check("Cổng 5 cõi", "WARN", "gate.block-unauthorized-entry hoặc travel.require-auth đang tắt", "Bật lại trong PhongWorld/config.yml.", now));
                }
            }
            File pb = new File(Bukkit.getWorldContainer(), "plugins/PhongBot/config.yml");
            if (pb.isFile()) {
                String txtT = String.join("\n", Files.readAllLines(pb.toPath(), StandardCharsets.UTF_8));
                boolean discordOn = txtT.contains("enabled: true") && txtT.contains("discord:");
                out.add(new OpsAuditLogic.Check("Discord bot", discordOn ? "OK" : "WARN",
                        discordOn ? "đã bật DiscordSRV/bridge" : "Chưa bật (discord.enabled: false; thiếu token/đang chờ chủ dự án cấp)",
                        discordOn ? "" : "Cấp DISCORD_BOT_TOKEN + bật discord.enabled: true sau khi chủ dự án duyệt.", now));
            }
        } catch (Throwable ignored) { }

        return out;
    }

    public String auditReport() {
        return OpsAuditLogic.render(runAudit());
    }

    /** Kiểm tra định kỳ và gửi cảnh báo MỘT LẦN cho mỗi vấn đề (có timestamp/mức độ/hướng xử lý). */
    private void runAuditTick() {
        long now = System.currentTimeMillis();
        long cooldown = getConfig().getLong("health.alert-cooldown-minutes", 15) * 60_000L;
        try {
            for (OpsAuditLogic.Check c : runAudit()) {
                if ("OK".equals(c.status)) continue;
                long keyNow = System.currentTimeMillis();
                long prev = lastNoticeAt.getOrDefault("audit:" + c.system, 0L);
                if (keyNow - prev < cooldown) continue;
                lastNoticeAt.put("audit:" + c.system, keyNow);
                alertOnce("audit:" + c.system, "[BotAdmin][" + c.status + "][" + c.at + "] " + c.system + ": " + c.detail
                        + (c.guidance.isEmpty() ? "" : " — Xử lý: " + c.guidance), cooldown);
            }
        } catch (Throwable t) {
            vn.aphongvn.phong.api.Diag.debug("PhongOps.auditTick", t);
        }
    }

    private void alertOnce(String key, String text, long cooldownMs) {
        long now = System.currentTimeMillis();
        long prev = lastNoticeAt.getOrDefault("sent:" + key, 0L);
        if (now - prev < cooldownMs) return;
        lastNoticeAt.put("sent:" + key, now);
        alertAll(text);
    }
}
