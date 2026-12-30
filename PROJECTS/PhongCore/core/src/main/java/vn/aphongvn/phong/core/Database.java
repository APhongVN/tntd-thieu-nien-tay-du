package vn.aphongvn.phong.core;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import vn.aphongvn.phong.api.ModuleDataService;
import vn.aphongvn.phong.api.PlayerProfile;
import vn.aphongvn.phong.api.ProfileService;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

/**
 * SQLite (plugins/PhongCore/phong.db) chế độ WAL, một writer thread duy nhất.
 * Không thực hiện I/O DB trên main thread.
 */
public final class Database implements ProfileService, ModuleDataService {

    public static final int SCHEMA_VERSION = 10;

    private static final class Task {
        final String name;
        final Runnable r;
        final Runnable done;
        Task(String name, Runnable r, Runnable done) {
            this.name = name; this.r = r; this.done = done;
        }
    }

    private final File dbFile;
    private final java.util.logging.Logger logger;
    private final Gson gson = new Gson();
    private Connection writeConn;
    private final BlockingQueue<Task> queue = new LinkedBlockingQueue<>();
    private final Thread writer;
    private final AtomicBoolean running = new AtomicBoolean(true);
    private final AtomicBoolean openFailed = new AtomicBoolean(false);
    private final AtomicLong pending = new AtomicLong();

    private final Map<UUID, PlayerProfile> profiles = new ConcurrentHashMap<>();
    /** uuid -> (module -> generation). Generation tăng mỗi lần markDirty để tránh xóa nhầm cờ bẩn mới hơn. */
    private final Map<UUID, Map<String, Long>> dirtyModules = new ConcurrentHashMap<>();
    private final AtomicLong dirtyGeneration = new AtomicLong();
    private final Map<UUID, Map<String, String>> moduleCache = new ConcurrentHashMap<>();
    private final AtomicBoolean saveBlocked = new AtomicBoolean(false);
    private final Map<UUID, String> failedLoads = new ConcurrentHashMap<>();
    private final List<Consumer<String>> ledgerHooks = new ArrayList<>();

    public Database(File dataFolder, java.util.logging.Logger logger) {
        this.dbFile = new File(dataFolder, "phong.db");
        this.logger = logger;
        try { if (dataFolder.exists() || dataFolder.mkdirs()) { /* ok */ } } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongCore/core/src/main/java/vn/aphongvn/phong/core/Database.java", ignored); }
        try {
            open();
        } catch (Throwable t) {
            openFailed.set(true);
            logger.severe("Không mở được SQLite phong.db — mọi hồ sơ sẽ bị chặn lưu để tránh ghi đè dữ liệu tốt: " + t);
        }
        this.writer = new Thread(this::writerLoop, "PhongCore-DB-Writer");
        this.writer.setDaemon(true);
        this.writer.start();
    }

    private void open() throws SQLException {
        writeConn = DriverManager.getConnection("jdbc:sqlite:" + dbFile.getAbsolutePath());
        try (Statement st = writeConn.createStatement()) {
            st.execute("PRAGMA journal_mode=WAL");
            st.execute("PRAGMA synchronous=NORMAL");
            st.execute("PRAGMA foreign_keys=ON");
            st.execute("PRAGMA busy_timeout=5000");
        }
        migrate(writeConn);
    }

    private static final String[][] MIGRATIONS = {
            // v1: bảng phiên bản schema
            {"CREATE TABLE IF NOT EXISTS schema_version (version INTEGER NOT NULL, applied_at INTEGER NOT NULL)"},
            // v2: bảng người chơi (giữ cột name để có thể map lại UUID nếu sau này bật online-mode)
            {"CREATE TABLE IF NOT EXISTS players (" +
                    "uuid TEXT PRIMARY KEY, name TEXT, first_join INTEGER NOT NULL, last_seen INTEGER NOT NULL)"},
            // v3: dữ liệu JSON của từng module theo người chơi
            {"CREATE TABLE IF NOT EXISTS module_data (" +
                    "uuid TEXT NOT NULL, module TEXT NOT NULL, json TEXT NOT NULL, updated INTEGER NOT NULL, " +
                    "PRIMARY KEY(uuid, module))"},
            // v4: sổ cái giao dịch kinh tế (append-only)
            {"CREATE TABLE IF NOT EXISTS ledger (" +
                    "tx_id TEXT PRIMARY KEY, uuid TEXT NOT NULL, delta REAL NOT NULL, reason TEXT NOT NULL, time INTEGER NOT NULL)"},
            // v5: chặn UPDATE/DELETE sổ cái (bất biến — IDEA-0682)
            {"CREATE TRIGGER IF NOT EXISTS ledger_no_update BEFORE UPDATE ON ledger BEGIN SELECT RAISE(ABORT, 'ledger is append-only'); END",
                    "CREATE TRIGGER IF NOT EXISTS ledger_no_delete BEFORE DELETE ON ledger BEGIN SELECT RAISE(ABORT, 'ledger is append-only'); END"},
            // v6: marker
            {"CREATE TABLE IF NOT EXISTS schema_marker_v6 (id INTEGER PRIMARY KEY)"},
            // v7: ai_audit_log bất biến (IDEA-0860)
            {"CREATE TABLE IF NOT EXISTS ai_audit_log (id INTEGER PRIMARY KEY AUTOINCREMENT, actor TEXT NOT NULL, action TEXT NOT NULL, latency_ms INTEGER NOT NULL, model TEXT, tokens_in INTEGER, tokens_out INTEGER, redacted TEXT NOT NULL, created_at INTEGER NOT NULL)",
                    "CREATE TRIGGER IF NOT EXISTS ai_audit_no_update BEFORE UPDATE ON ai_audit_log BEGIN SELECT RAISE(ABORT, 'ai_audit_log is append-only'); END",
                    "CREATE TRIGGER IF NOT EXISTS ai_audit_no_delete BEFORE DELETE ON ai_audit_log BEGIN SELECT RAISE(ABORT, 'ai_audit_log is append-only'); END"},
            // v8 (Chặng 7): bảng SQL chuyên dụng cho kinh tế, hộp thư, cài đặt, sự kiện, cờ tính năng, chỉ số kinh tế (IDEA-0687..0696, 0732, 0801..0803)
            {"CREATE TABLE IF NOT EXISTS mailbox (id TEXT PRIMARY KEY, owner TEXT NOT NULL, title TEXT NOT NULL, item_bytes TEXT, lt_delta INTEGER NOT NULL DEFAULT 0, cd_delta INTEGER NOT NULL DEFAULT 0, note TEXT, created_at INTEGER NOT NULL, claimed_at INTEGER, expires_at INTEGER)",
                    "CREATE INDEX IF NOT EXISTS idx_mailbox_owner_pending ON mailbox(owner, claimed_at)",
                    "CREATE TABLE IF NOT EXISTS balances (uuid TEXT NOT NULL, currency_code TEXT NOT NULL, amount INTEGER NOT NULL DEFAULT 0, updated INTEGER NOT NULL, PRIMARY KEY(uuid, currency_code))",
                    "CREATE TABLE IF NOT EXISTS market_listings (id TEXT PRIMARY KEY, seller TEXT NOT NULL, item_bytes TEXT NOT NULL, price INTEGER NOT NULL, tax_rate REAL NOT NULL DEFAULT 5.0, listing_fee INTEGER NOT NULL DEFAULT 0, created_at INTEGER NOT NULL, expires_at INTEGER NOT NULL, status TEXT NOT NULL DEFAULT 'ACTIVE', buyer TEXT)",
                    "CREATE INDEX IF NOT EXISTS idx_market_status ON market_listings(status, created_at)",
                    "CREATE TABLE IF NOT EXISTS daily_eco_caps (uuid TEXT NOT NULL, day_key TEXT NOT NULL, sold_lt INTEGER NOT NULL DEFAULT 0, PRIMARY KEY(uuid, day_key))",
                    "CREATE TABLE IF NOT EXISTS player_settings (uuid TEXT PRIMARY KEY, json TEXT NOT NULL, updated INTEGER NOT NULL)",
                    "CREATE TABLE IF NOT EXISTS events (id TEXT PRIMARY KEY, label TEXT NOT NULL, day_of_week TEXT NOT NULL, hour INTEGER NOT NULL, minute INTEGER NOT NULL, reward TEXT, enabled INTEGER NOT NULL DEFAULT 1, last_run_day TEXT)",
                    "CREATE TABLE IF NOT EXISTS feature_flags (flag TEXT PRIMARY KEY, enabled INTEGER NOT NULL DEFAULT 1, updated INTEGER NOT NULL)",
                    "CREATE TABLE IF NOT EXISTS eco_daily_metrics (day_key TEXT PRIMARY KEY, m1 INTEGER NOT NULL, faucet INTEGER NOT NULL, sink INTEGER NOT NULL, gini REAL NOT NULL, top10_share REAL NOT NULL, created_at INTEGER NOT NULL)",
                    "CREATE TABLE IF NOT EXISTS ops_compensations (id INTEGER PRIMARY KEY AUTOINCREMENT, uuid TEXT NOT NULL, amount_lt INTEGER NOT NULL, reason TEXT NOT NULL, actor TEXT NOT NULL, created_at INTEGER NOT NULL, mail_id TEXT)"},
            // v9 (V2 Gate A7): báo cáo người chơi /report (chỉ lưu + gửi admin, không tự xử lý)
            {"CREATE TABLE IF NOT EXISTS reports (id INTEGER PRIMARY KEY AUTOINCREMENT, reporter TEXT NOT NULL, reason TEXT NOT NULL, world TEXT, x REAL NOT NULL, y REAL NOT NULL, z REAL NOT NULL, created_at INTEGER NOT NULL)",
                    "CREATE INDEX IF NOT EXISTS idx_reports_created ON reports(created_at)"},
            // v10 (V2 Gate D): First-Kill boss SQL + bảng top DPS gần nhất (chỉ đọc/ghi qua Database)
            {"CREATE TABLE IF NOT EXISTS boss_first_kill (boss_id TEXT PRIMARY KEY, player_uuid TEXT NOT NULL, player_name TEXT, killed_at INTEGER NOT NULL, spawn_id TEXT)",
                    "CREATE TABLE IF NOT EXISTS boss_top_dps (boss_id TEXT NOT NULL, spawn_id TEXT NOT NULL, player_uuid TEXT NOT NULL, player_name TEXT, damage REAL NOT NULL, recorded_at INTEGER NOT NULL, PRIMARY KEY(boss_id, spawn_id, player_uuid))"}
    };

    private void migrate(Connection conn) throws SQLException {
        int current = 0;
        try (Statement st = conn.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS schema_version (version INTEGER NOT NULL, applied_at INTEGER NOT NULL)");
            try (ResultSet rs = st.executeQuery("SELECT MAX(version) FROM schema_version")) {
                if (rs.next()) current = rs.getInt(1);
            }
            for (int v = current + 1; v <= SCHEMA_VERSION; v++) {
                for (String sql : MIGRATIONS[v - 1]) st.execute(sql);
                try (PreparedStatement ps = conn.prepareStatement("INSERT INTO schema_version(version, applied_at) VALUES(?, ?)")) {
                    ps.setInt(1, v);
                    ps.setLong(2, System.currentTimeMillis());
                    ps.executeUpdate();
                }
                logger.info("PhongCore DB migrated to schema_version " + v);
            }
        }
    }

    public boolean isOpenFailed() { return openFailed.get(); }
    public boolean isSaveBlocked() { return openFailed.get() || saveBlocked.get(); }
    public void setSaveBlocked(boolean blocked) { saveBlocked.set(blocked); }
    public boolean isConnectionOk() { return writeConn != null && !openFailed.get(); }
    public long pendingWrites() { return pending.get(); }
    public File file() { return dbFile; }

    public void backupTo(File target, Runnable onDone) {
        submit("backup", () -> {
            try {
                File parent = target.getParentFile();
                if (parent != null) parent.mkdirs();
                if (target.exists()) target.delete();
                try (Statement st = writeConn.createStatement()) {
                    st.execute("VACUUM INTO '" + target.getAbsolutePath().replace("'", "''") + "'");
                }
            } catch (Throwable t) {
                logger.warning("SQLite backup thất bại: " + t);
            }
        }, onDone);
    }

    // ===================== PROFILE SERVICE =====================

    @Override
    public PlayerProfile getCached(UUID uuid) {
        PlayerProfile p = profiles.get(uuid);
        return p == null ? new PlayerProfile(uuid) : p;
    }

    @Override
    public PlayerProfile peek(UUID uuid) { return profiles.get(uuid); }

    @Override
    public CompletableFuture<PlayerProfile> loadAsync(UUID uuid, String name) {
        // Đã cache → trả ngay
        PlayerProfile cached = profiles.get(uuid);
        if (cached != null && cached.isLoaded()) {
            return CompletableFuture.completedFuture(cached);
        }
        CompletableFuture<PlayerProfile> fut = new CompletableFuture<>();
        submit("load_profile", () -> {
            PlayerProfile pr = profiles.computeIfAbsent(uuid, PlayerProfile::new);
            if (pr.isLoaded()) return;
            try {
                if (writeConn == null || openFailed.get()) {
                    throw new SQLException("DB không khả dụng");
                }
                long now = System.currentTimeMillis();
                String existingName = null;
                try (PreparedStatement ps = writeConn.prepareStatement("SELECT name, first_join, last_seen FROM players WHERE uuid=?")) {
                    ps.setString(1, uuid.toString());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            existingName = rs.getString(1);
                            pr.setFirstJoin(rs.getLong(2));
                            pr.setLastSeen(rs.getLong(3));
                        }
                    }
                }
                if (existingName == null) {
                    pr.setFirstJoin(now);
                    pr.setLastSeen(now);
                    pr.setName(name);
                    try (PreparedStatement ps = writeConn.prepareStatement(
                            "INSERT INTO players(uuid, name, first_join, last_seen) VALUES(?,?,?,?)")) {
                        ps.setString(1, uuid.toString());
                        ps.setString(2, name);
                        ps.setLong(3, now);
                        ps.setLong(4, now);
                        ps.executeUpdate();
                    }
                } else {
                    pr.setName(existingName);
                    pr.setLastSeen(now);
                    if (name != null && !name.equals(existingName)) {
                        try (PreparedStatement ps = writeConn.prepareStatement("UPDATE players SET name=?, last_seen=? WHERE uuid=?")) {
                            ps.setString(1, name);
                            ps.setLong(2, now);
                            ps.setString(3, uuid.toString());
                            ps.executeUpdate();
                        }
                        pr.setName(name);
                    }
                }
                // Load module_data — giữ nguyên các module đang dirty (được put trước khi load xong)
                Map<String, String> mods = new HashMap<>();
                try (PreparedStatement ps = writeConn.prepareStatement("SELECT module, json FROM module_data WHERE uuid=?")) {
                    ps.setString(1, uuid.toString());
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            mods.put(rs.getString(1), rs.getString(2));
                        }
                    }
                }
                Map<String, String> merged = new ConcurrentHashMap<>(mods);
                Map<String, Long> dirtyNow = dirtyModules.get(uuid);
                Map<String, String> existing = moduleCache.get(uuid);
                if (dirtyNow != null && existing != null) {
                    for (String dm : dirtyNow.keySet()) {
                        String v = existing.get(dm);
                        if (v != null) merged.put(dm, v);
                    }
                }
                moduleCache.put(uuid, merged);
                pr.setLoaded(true);
                pr.setSaveBlocked(false);
                failedLoads.remove(uuid);
            } catch (Throwable t) {
                // Không xóa dữ liệu; chặn lưu cho người chơi này để tránh ghi đè dữ liệu tốt bằng hồ sơ trống
                pr.setSaveBlocked(true);
                failedLoads.put(uuid, String.valueOf(t.getMessage()));
                logger.severe("Nạp hồ sơ lỗi cho " + uuid + " (" + name + ") — chặn lưu để bảo vệ dữ liệu: " + t);
            }
        }, () -> fut.complete(getCached(uuid)));
        return fut;
    }

    @Override
    public void markDirty(UUID uuid, String module) {
        if (uuid == null) return;
        String mod = module == null ? "core" : module;
        dirtyModules.computeIfAbsent(uuid, k -> new ConcurrentHashMap<>())
                .put(mod, dirtyGeneration.incrementAndGet());
    }

    public boolean isBlocked(UUID uuid) {
        PlayerProfile pr = profiles.get(uuid);
        return pr != null ? pr.isSaveBlocked() : failedLoads.containsKey(uuid);
    }

    public String loadErrorOf(UUID uuid) {
        return failedLoads.get(uuid);
    }

    /** Flush toàn bộ hồ sơ bẩn. synchronous=true sẽ chạy trên writer thread và chờ xong (an toàn luồng). */
    public void flushDirty(boolean synchronous) {
        List<UUID> uuids = new ArrayList<>(dirtyModules.keySet());
        if (uuids.isEmpty()) return;
        Runnable work = () -> {
            for (UUID uuid : uuids) {
                flushPlayerOnWriter(uuid);
            }
        };
        if (synchronous) {
            runSync(work);
        } else {
            submit("flush_dirty", work, null);
        }
    }

    /** Flush 1 người chơi (chạy qua writer thread, chờ xong). */
    public void flushPlayerSync(UUID uuid) {
        if (uuid == null) return;
        runSync(() -> flushPlayerOnWriter(uuid));
    }

    /** Chỉ được gọi trên writer thread. Ghi module bẩn trong 1 transaction rồi mới xóa cờ theo đúng generation. */
    private void flushPlayerOnWriter(UUID uuid) {
        Map<String, Long> dirty = dirtyModules.get(uuid);
        if (dirty == null || dirty.isEmpty()) return;
        PlayerProfile pr = profiles.get(uuid);
        if (pr != null && pr.isSaveBlocked()) {
            logger.warning("Bỏ qua flush cho " + uuid + " vì hồ sơ bị chặn lưu.");
            return;
        }
        if (isSaveBlocked()) return;
        if (writeConn == null) return;
        Map<String, Long> snapshot = new HashMap<>(dirty);
        long now = System.currentTimeMillis();
        try {
            boolean autoCommit = writeConn.getAutoCommit();
            writeConn.setAutoCommit(false);
            List<String> flushed = new ArrayList<>();
            try {
                if (pr != null) {
                    try (PreparedStatement ps = writeConn.prepareStatement(
                            "UPDATE players SET name=?, last_seen=? WHERE uuid=?")) {
                        ps.setString(1, pr.getName());
                        ps.setLong(2, now);
                        ps.setString(3, uuid.toString());
                        ps.executeUpdate();
                    }
                }
                Map<String, String> cache = moduleCache.get(uuid);
                if (cache != null && !snapshot.isEmpty()) {
                    try (PreparedStatement ps = writeConn.prepareStatement(
                            "INSERT INTO module_data(uuid, module, json, updated) VALUES(?,?,?,?) " +
                                    "ON CONFLICT(uuid, module) DO UPDATE SET json=excluded.json, updated=excluded.updated")) {
                        boolean any = false;
                        for (String mod : snapshot.keySet()) {
                            String json = cache.get(mod);
                            if (json == null) {
                                flushed.add(mod);
                                continue;
                            }
                            ps.setString(1, uuid.toString());
                            ps.setString(2, mod);
                            ps.setString(3, json);
                            ps.setLong(4, now);
                            ps.addBatch();
                            flushed.add(mod);
                            any = true;
                        }
                        if (any) ps.executeBatch();
                    }
                }
                writeConn.commit();
                // Chỉ xóa cờ bẩn nếu generation chưa đổi (không xóa mất cập nhật mới hơn).
                for (String mod : flushed) {
                    Long gen = snapshot.get(mod);
                    if (gen != null) dirty.remove(mod, gen);
                }
                if (dirty.isEmpty()) dirtyModules.remove(uuid, dirty);
            } catch (Throwable t) {
                try { writeConn.rollback(); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongCore/core/src/main/java/vn/aphongvn/phong/core/Database.java", ignored); }
                throw t;
            } finally {
                try { writeConn.setAutoCommit(autoCommit); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongCore/core/src/main/java/vn/aphongvn/phong/core/Database.java", ignored); }
            }
        } catch (Throwable t) {
            logger.severe("Flush dữ liệu lỗi cho " + uuid + ": " + t);
        }
    }

    // ===================== MODULE DATA SERVICE =====================

    @Override
    public String get(UUID uuid, String module) {
        Map<String, String> m = moduleCache.get(uuid);
        return m == null ? null : m.get(module);
    }

    @Override
    public void put(UUID uuid, String module, String json) {
        moduleCache.computeIfAbsent(uuid, k -> new ConcurrentHashMap<>()).put(module, json);
        markDirty(uuid, module);
    }

    @Override
    public CompletableFuture<Void> putAndFlush(UUID uuid, String module, String json) {
        moduleCache.computeIfAbsent(uuid, k -> new ConcurrentHashMap<>()).put(module, json);
        markDirty(uuid, module);
        CompletableFuture<Void> fut = new CompletableFuture<>();
        submit("put_flush", () -> {
            if (isSaveBlocked() || isBlocked(uuid)) {
                logger.warning("putAndFlush bỏ qua vì hồ sơ bị chặn lưu (uuid=" + uuid + ", module=" + module + ")");
                return;
            }
            flushPlayerOnWriter(uuid);
        }, () -> fut.complete(null));
        return fut;
    }

    @Override
    public CompletableFuture<String> readAsync(UUID uuid, String module) {
        Map<String, String> cache = moduleCache.get(uuid);
        if (cache != null && cache.containsKey(module)) {
            return CompletableFuture.completedFuture(cache.get(module));
        }
        return readBlockingAsync(uuid, module);
    }

    @Override
    public CompletableFuture<String> readBlockingAsync(UUID uuid, String module) {
        CompletableFuture<String> fut = new CompletableFuture<>();
        submit("read_module", () -> {
            String result = null;
            try {
                if (writeConn != null && !openFailed.get()) {
                    try (PreparedStatement ps = writeConn.prepareStatement(
                            "SELECT json FROM module_data WHERE uuid=? AND module=?")) {
                        ps.setString(1, uuid.toString());
                        ps.setString(2, module);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next()) result = rs.getString(1);
                        }
                    }
                }
            } catch (Throwable t) {
                logger.warning("readBlockingAsync lỗi: " + t);
            }
            fut.complete(result);
        }, null);
        return fut;
    }

    @Override
    public CompletableFuture<Map<UUID, String>> readAllAsync(String module) {
        CompletableFuture<Map<UUID, String>> fut = new CompletableFuture<>();
        submit("read_all_module", () -> {
            Map<UUID, String> out = new HashMap<>();
            try {
                if (writeConn != null && !openFailed.get()) {
                    try (PreparedStatement ps = writeConn.prepareStatement(
                            "SELECT uuid, json FROM module_data WHERE module=?")) {
                        ps.setString(1, module);
                        try (ResultSet rs = ps.executeQuery()) {
                            while (rs.next()) {
                                try {
                                    UUID id = UUID.fromString(rs.getString(1));
                                    String json = rs.getString(2);
                                    out.put(id, json);
                                    Map<String, Long> dirtyNow = dirtyModules.get(id);
                                    if (dirtyNow == null || !dirtyNow.containsKey(module)) {
                                        moduleCache.computeIfAbsent(id, k -> new ConcurrentHashMap<>()).put(module, json);
                                    }
                                } catch (IllegalArgumentException ignored) {}
                            }
                        }
                    }
                }
            } catch (Throwable t) {
                logger.warning("readAllAsync lỗi: " + t);
            }
            fut.complete(out);
        }, null);
        return fut;
    }

    @Override
    public CompletableFuture<Void> remove(UUID uuid, String module) {
        Map<String, String> cache = moduleCache.get(uuid);
        if (cache != null) cache.remove(module);
        dirtyModules.computeIfPresent(uuid, (k, m) -> {
            m.remove(module);
            return m.isEmpty() ? null : m;
        });
        CompletableFuture<Void> fut = new CompletableFuture<>();
        submit("remove_module", () -> {
            try {
                if (writeConn != null && !openFailed.get()) {
                    try (PreparedStatement ps = writeConn.prepareStatement(
                            "DELETE FROM module_data WHERE uuid=? AND module=?")) {
                        ps.setString(1, uuid.toString());
                        ps.setString(2, module);
                        ps.executeUpdate();
                    }
                }
            } catch (Throwable t) {
                logger.warning("remove module lỗi: " + t);
            }
        }, () -> fut.complete(null));
        return fut;
    }

    // ===================== LEDGER =====================

    public void insertLedger(String txId, UUID uuid, double delta, String reason, long time) {
        submit("ledger", () -> {
            try {
                if (writeConn == null || openFailed.get()) return;
                try (PreparedStatement ps = writeConn.prepareStatement(
                        "INSERT OR IGNORE INTO ledger(tx_id, uuid, delta, reason, time) VALUES(?,?,?,?,?)")) {
                    ps.setString(1, txId);
                    ps.setString(2, uuid.toString());
                    ps.setDouble(3, delta);
                    ps.setString(4, reason);
                    ps.setLong(5, time);
                    ps.executeUpdate();
                }
            } catch (Throwable t) {
                logger.warning("insertLedger lỗi: " + t);
            }
        }, null);
    }

    public CompletableFuture<String[]> ledgerEntry(String txId) {
        CompletableFuture<String[]> fut = new CompletableFuture<>();
        submit("ledger_entry", () -> {
            String[] row = null;
            try {
                if (txId != null && writeConn != null && !openFailed.get()) {
                    try (PreparedStatement ps = writeConn.prepareStatement(
                            "SELECT tx_id, uuid, delta, reason, time FROM ledger WHERE tx_id=?")) {
                        ps.setString(1, txId);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next()) {
                                row = new String[]{rs.getString(1), rs.getString(2),
                                        String.valueOf(rs.getDouble(3)), rs.getString(4), String.valueOf(rs.getLong(5))};
                            }
                        }
                    }
                }
            } catch (Throwable t) {
                logger.warning("ledgerEntry lỗi: " + t);
            }
            fut.complete(row);
        }, null);
        return fut;
    }

    /** Đọc 1 dòng sổ cái đồng bộ qua writer thread (dùng cho lệnh quản trị rollback giao dịch). */
    public String[] ledgerEntrySync(String txId) {
        if (txId == null || txId.isEmpty()) return null;
        final String[][] holder = new String[1][];
        runSync(() -> {
            try {
                if (writeConn != null && !openFailed.get()) {
                    try (PreparedStatement ps = writeConn.prepareStatement(
                            "SELECT tx_id, uuid, delta, reason, time FROM ledger WHERE tx_id=?")) {
                        ps.setString(1, txId);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next()) {
                                holder[0] = new String[]{rs.getString(1), rs.getString(2),
                                        String.valueOf(rs.getDouble(3)), rs.getString(4), String.valueOf(rs.getLong(5))};
                            }
                        }
                    }
                }
            } catch (Throwable t) {
                logger.warning("ledgerEntrySync lỗi: " + t);
            }
        });
        return holder[0];
    }

    /**
     * Ghi bút toán hoàn tiền đúng một lần duy nhất (idempotent, atomically trên writer thread) — IDEA-0682.
     * @return true nếu đã ghi mới, false nếu đã tồn tại bút toán rollback cho cùng reason.
     */
    public boolean refundOnce(String txId, UUID uuid, double delta, String reason, long time) {
        if (txId == null || reason == null || uuid == null || delta == 0) return false;
        final boolean[] inserted = new boolean[1];
        runSync(() -> {
            try {
                if (writeConn == null || openFailed.get()) return;
                try (PreparedStatement chk = writeConn.prepareStatement(
                        "SELECT 1 FROM ledger WHERE reason=? LIMIT 1")) {
                    chk.setString(1, reason);
                    try (ResultSet rs = chk.executeQuery()) {
                        if (rs.next()) return;
                    }
                }
                try (PreparedStatement ps = writeConn.prepareStatement(
                        "INSERT OR IGNORE INTO ledger(tx_id, uuid, delta, reason, time) VALUES(?,?,?,?,?)")) {
                    ps.setString(1, txId);
                    ps.setString(2, uuid.toString());
                    ps.setDouble(3, delta);
                    ps.setString(4, reason);
                    ps.setLong(5, time);
                    inserted[0] = ps.executeUpdate() == 1;
                }
            } catch (Throwable t) {
                logger.warning("refundOnce lỗi: " + t);
            }
        });
        return inserted[0];
    }

    /** Kiểm tra đã tồn tại bút toán sổ cái với đúng lý do (đồng bộ writer thread) — dùng cho rollback idempotent (ISSUE-003). */
    public boolean ledgerReasonExistsSync(String reason) {
        if (reason == null || reason.isEmpty()) return false;
        final boolean[] found = new boolean[1];
        runSync(() -> {
            try {
                if (writeConn != null && !openFailed.get()) {
                    try (PreparedStatement ps = writeConn.prepareStatement(
                            "SELECT 1 FROM ledger WHERE reason=? LIMIT 1")) {
                        ps.setString(1, reason);
                        try (ResultSet rs = ps.executeQuery()) {
                            found[0] = rs.next();
                        }
                    }
                }
            } catch (Throwable t) {
                logger.warning("ledgerReasonExistsSync lỗi: " + t);
            }
        });
        return found[0];
    }

    /** Toàn bộ dòng sổ cái từ mốc thời gian (đồng bộ qua writer thread) — dùng cho báo cáo faucet/sink. */
    public List<String[]> ledgerSince(long since) {
        List<String[]> list = new ArrayList<>();
        runSync(() -> {
            try {
                if (writeConn != null && !openFailed.get()) {
                    try (PreparedStatement ps = writeConn.prepareStatement(
                            "SELECT tx_id, uuid, delta, reason, time FROM ledger WHERE time >= ? ORDER BY time DESC")) {
                        ps.setLong(1, since);
                        try (ResultSet rs = ps.executeQuery()) {
                            while (rs.next()) {
                                list.add(new String[]{rs.getString(1), rs.getString(2),
                                        String.valueOf(rs.getDouble(3)), rs.getString(4), String.valueOf(rs.getLong(5))});
                            }
                        }
                    }
                }
            } catch (Throwable t) {
                logger.warning("ledgerSince lỗi: " + t);
            }
        });
        return list;
    }

    public CompletableFuture<List<String[]>> recentLedger(int limit) {
        CompletableFuture<List<String[]>> fut = new CompletableFuture<>();
        submit("ledger_read", () -> {
            List<String[]> list = new ArrayList<>();
            try {
                if (writeConn != null && !openFailed.get()) {
                    try (PreparedStatement ps = writeConn.prepareStatement(
                            "SELECT tx_id, uuid, delta, reason, time FROM ledger ORDER BY time DESC LIMIT ?")) {
                        ps.setInt(1, Math.max(1, limit));
                        try (ResultSet rs = ps.executeQuery()) {
                            while (rs.next()) {
                                list.add(new String[]{rs.getString(1), rs.getString(2),
                                        String.valueOf(rs.getDouble(3)), rs.getString(4), String.valueOf(rs.getLong(5))});
                            }
                        }
                    }
                }
            } catch (Throwable t) {
                logger.warning("recentLedger lỗi: " + t);
            }
            fut.complete(list);
        }, null);
        return fut;
    }

    public List<String[]> allPlayersForMigration() {
        List<String[]> out = new ArrayList<>();
        runSync(() -> {
            try {
                if (writeConn != null) {
                    try (Statement st = writeConn.createStatement();
                         ResultSet rs = st.executeQuery("SELECT uuid, name, first_join, last_seen FROM players")) {
                        while (rs.next()) {
                            out.add(new String[]{rs.getString(1), rs.getString(2),
                                    String.valueOf(rs.getLong(3)), String.valueOf(rs.getLong(4))});
                        }
                    }
                }
            } catch (Throwable t) {
                logger.warning("allPlayersForMigration lỗi: " + t);
            }
        });
        return out;
    }

    // ===================== WRITER THREAD =====================

    private void submit(String name, Runnable r, Runnable done) {
        pending.incrementAndGet();
        queue.add(new Task(name, r, done));
    }

    private void writerLoop() {
        while (running.get() || !queue.isEmpty()) {
            try {
                Task t = queue.poll(250, TimeUnit.MILLISECONDS);
                if (t == null) continue;
                try {
                    t.r.run();
                } catch (Throwable ex) {
                    logger.severe("DB task " + t.name + " lỗi: " + ex);
                } finally {
                    if (t.done != null) {
                        try { t.done.run(); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongCore/core/src/main/java/vn/aphongvn/phong/core/Database.java", ignored); }
                    }
                    pending.decrementAndGet();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    /** Dọn sạch trên writer thread rồi đóng kết nối; chờ writer thoát (Zero-Data-Loss drain — IDEA-0320). */
    public void shutdown() {
        if (!running.compareAndSet(true, false)) return;
        final java.util.concurrent.CountDownLatch latch = new java.util.concurrent.CountDownLatch(1);
        submit("shutdown_drain", () -> {
            try {
                flushAllDirtyOnWriter();
            } finally {
                try { if (writeConn != null) writeConn.close(); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongCore/core/src/main/java/vn/aphongvn/phong/core/Database.java", ignored); }
                latch.countDown();
            }
        }, null);
        try { latch.await(8, TimeUnit.SECONDS); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        try { writer.join(3000L); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        if (writeConn != null) { try { writeConn.close(); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongCore/core/src/main/java/vn/aphongvn/phong/core/Database.java", ignored); } }
    }

    private void flushAllDirtyOnWriter() {
        for (UUID uuid : new ArrayList<>(dirtyModules.keySet())) {
            try {
                flushPlayerOnWriter(uuid);
            } catch (Throwable t) {
                logger.severe("Flush lúc shutdown lỗi cho " + uuid + ": " + t);
            }
        }
    }

    /** Chạy tác vụ trên writer thread và chờ (an toàn nếu gọi từ writer thread hoặc luồng khác). */
    public void runSync(Runnable r) {
        if (Thread.currentThread() == writer) {
            r.run();
            return;
        }
        CompletableFuture<Void> f = new CompletableFuture<>();
        submit("sync", r, () -> f.complete(null));
        try {
            f.get(15, TimeUnit.SECONDS);
        } catch (Throwable t) {
            logger.warning("runSync timeout/lỗi: " + t);
        }
    }

    /**
     * Chạy tác vụ trên writer thread, KHÔNG chờ từ luồng gọi — dùng cho lệnh main-thread/async.
     * Trả về CompletableFuture hoàn tất khi writer đã thực thi xong tác vụ (ghép DB bằng thenApply/compute).
     */
    public CompletableFuture<Void> runAsync(Runnable r) {
        CompletableFuture<Void> f = new CompletableFuture<>();
        submit("async", r, () -> f.complete(null));
        return f;
    }

    /** Giống runSync nhưng trả kết quả từ supplier chạy trên writer thread (dùng cho truy vấn đồng bộ ngắn). */
    public <T> T runSyncGet(java.util.function.Supplier<T> supplier) {
        final Object[] holder = new Object[1];
        runSync(() -> holder[0] = supplier.get());
        @SuppressWarnings("unchecked")
        T out = (T) holder[0];
        return out;
    }

    /** Ghi/ghi đè số dư trong bảng balances (IDEA-0688: LT = ví Vault, CD = Công Đức soulbound). */
    public void upsertBalance(UUID uuid, String currencyCode, long amount, long now) {
        if (uuid == null || currencyCode == null) return;
        submit("balance_upsert", () -> {
            try {
                if (writeConn == null || openFailed.get()) return;
                try (PreparedStatement ps = writeConn.prepareStatement(
                        "INSERT INTO balances(uuid, currency_code, amount, updated) VALUES(?,?,?,?) " +
                                "ON CONFLICT(uuid, currency_code) DO UPDATE SET amount=excluded.amount, updated=excluded.updated")) {
                    ps.setString(1, uuid.toString());
                    ps.setString(2, currencyCode);
                    ps.setLong(3, amount);
                    ps.setLong(4, now);
                    ps.executeUpdate();
                }
            } catch (Throwable t) {
                logger.warning("upsertBalance lỗi: " + t);
            }
        }, null);
    }

    /** Đọc số dư đồng bộ (writer thread, ngắn) — dùng cho placeholder/reconcile; trả 0 nếu chưa có. */
    public long getBalanceSql(UUID uuid, String currencyCode) {
        if (uuid == null || currencyCode == null) return 0L;
        final long[] out = new long[1];
        runSync(() -> {
            try {
                if (writeConn == null || openFailed.get()) return;
                try (PreparedStatement ps = writeConn.prepareStatement(
                        "SELECT amount FROM balances WHERE uuid=? AND currency_code=?")) {
                    ps.setString(1, uuid.toString());
                    ps.setString(2, currencyCode);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) out[0] = rs.getLong(1);
                    }
                }
            } catch (Throwable t) {
                logger.warning("getBalanceSql lỗi: " + t);
            }
        });
        return out[0];
    }

    /** Toàn bộ số dư của một loại tiền (uuid -> amount) — dùng cho metrics/reconcile. */
    public Map<UUID, Long> allBalances(String currencyCode) {
        Map<UUID, Long> out = new HashMap<>();
        if (currencyCode == null) return out;
        runSync(() -> {
            try {
                if (writeConn == null || openFailed.get()) return;
                try (PreparedStatement ps = writeConn.prepareStatement(
                        "SELECT uuid, amount FROM balances WHERE currency_code=?")) {
                    ps.setString(1, currencyCode);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            try {
                                UUID id = UUID.fromString(rs.getString(1));
                                out.put(id, rs.getLong(2));
                            } catch (IllegalArgumentException ignored) {}
                        }
                    }
                }
            } catch (Throwable t) {
                logger.warning("allBalances lỗi: " + t);
            }
        });
        return out;
    }

    /** Ghi 1 dòng audit AI bất biến (IDEA-0860) — chạy trên writer thread, không chặn nếu async. */
    public void insertAiAudit(String actor, String action, long latencyMs, String model,
                              int tokensIn, int tokensOut, String redacted, long createdAt) {
        submit("ai_audit", () -> {
            try {
                if (writeConn == null || openFailed.get()) return;
                try (PreparedStatement ps = writeConn.prepareStatement(
                        "INSERT INTO ai_audit_log(actor, action, latency_ms, model, tokens_in, tokens_out, redacted, created_at) VALUES(?,?,?,?,?,?,?,?)")) {
                    ps.setString(1, actor == null ? "?" : actor);
                    ps.setString(2, action == null ? "hoi" : action);
                    ps.setLong(3, latencyMs);
                    ps.setString(4, model);
                    ps.setInt(5, tokensIn);
                    ps.setInt(6, tokensOut);
                    ps.setString(7, redacted == null ? "" : redacted);
                    ps.setLong(8, createdAt);
                    ps.executeUpdate();
                }
            } catch (Throwable t) {
                logger.warning("insertAiAudit lỗi: " + t);
            }
        }, null);
    }

    /** Ghi First-Kill nếu bossId chưa từng bị hạ (INSERT OR IGNORE, bền SQL v10). Trả true nếu bản ghi này là first-kill. */
    public boolean recordFirstKill(String bossId, UUID playerUuid, String playerName, long killedAt, String spawnId) {
        if (bossId == null || playerUuid == null) return false;
        // Ghi trực tiếp trên writer thread qua runSync để trả về kết quả chắc chắn (không race với luồng khác).
        java.util.concurrent.atomic.AtomicBoolean inserted = new java.util.concurrent.atomic.AtomicBoolean(false);
        Runnable task = () -> {
            try {
                if (writeConn == null || openFailed.get()) return;
                try (PreparedStatement ps = writeConn.prepareStatement(
                        "INSERT OR IGNORE INTO boss_first_kill(boss_id, player_uuid, player_name, killed_at, spawn_id) VALUES(?,?,?,?,?)")) {
                    ps.setString(1, bossId);
                    ps.setString(2, playerUuid.toString());
                    ps.setString(3, playerName == null ? "?" : playerName);
                    ps.setLong(4, killedAt);
                    ps.setString(5, spawnId == null ? "" : spawnId);
                    inserted.set(ps.executeUpdate() > 0);
                }
            } catch (Throwable t) {
                logger.warning("recordFirstKill lỗi: " + t);
            }
        };
        if (Thread.currentThread() == writer) task.run();
        else {
            CompletableFuture<Void> f = new CompletableFuture<>();
            submit("boss_first_kill", task, () -> f.complete(null));
            try { f.get(10, TimeUnit.SECONDS); } catch (Throwable ignored) { }
        }
        return inserted.get();
    }

    /** Đọc toàn bộ First-Kill: boss_id, player_uuid, player_name, killed_at, spawn_id. */
    public Map<String, String[]> firstKills() {
        Map<String, String[]> out = new HashMap<>();
        runSync(() -> {
            try {
                if (writeConn == null || openFailed.get()) return;
                try (Statement st = writeConn.createStatement();
                     ResultSet rs = st.executeQuery("SELECT boss_id, player_uuid, player_name, killed_at, spawn_id FROM boss_first_kill")) {
                    while (rs.next()) {
                        out.put(rs.getString(1), new String[]{rs.getString(1), rs.getString(2), rs.getString(3),
                                String.valueOf(rs.getLong(4)), rs.getString(5)});
                    }
                }
            } catch (Throwable t) {
                logger.warning("firstKills lỗi: " + t);
            }
        });
        return out;
    }

    /** Lưu bảng top DPS của một lần spawn boss (thay thế bản ghi cũ cùng boss_id). */
    public void saveBossTopDps(String bossId, String spawnId, List<String[]> rows, long recordedAt) {
        if (bossId == null || spawnId == null) return;
        submit("boss_top_dps", () -> {
            try {
                if (writeConn == null || openFailed.get()) return;
                writeConn.setAutoCommit(false);
                try {
                    try (PreparedStatement del = writeConn.prepareStatement("DELETE FROM boss_top_dps WHERE boss_id=?")) {
                        del.setString(1, bossId);
                        del.executeUpdate();
                    }
                    try (PreparedStatement ps = writeConn.prepareStatement(
                            "INSERT OR REPLACE INTO boss_top_dps(boss_id, spawn_id, player_uuid, player_name, damage, recorded_at) VALUES(?,?,?,?,?,?)")) {
                        for (String[] r : rows) {
                            if (r == null || r.length < 3) continue;
                            ps.setString(1, bossId);
                            ps.setString(2, spawnId);
                            ps.setString(3, r[0]);
                            ps.setString(4, r[1]);
                            ps.setDouble(5, parseDoubleOrZero(r[2]));
                            ps.setLong(6, recordedAt);
                            ps.addBatch();
                        }
                        ps.executeBatch();
                    }
                    writeConn.commit();
                } catch (Throwable e) {
                    try { writeConn.rollback(); } catch (Throwable ignored) {}
                    throw e;
                } finally {
                    try { writeConn.setAutoCommit(true); } catch (Throwable ignored) {}
                }
            } catch (Throwable t) {
                logger.warning("saveBossTopDps lỗi: " + t);
            }
        }, null);
    }

    private static double parseDoubleOrZero(String s) {
        try { return Double.parseDouble(s); } catch (Throwable t) { return 0.0; }
    }

    /** Đọc top DPS đã lưu: boss_id -> danh sách [uuid, name, damage, recorded_at] giảm dần. */
    public Map<String, List<String[]>> bossTopDps() {
        Map<String, List<String[]>> out = new HashMap<>();
        runSync(() -> {
            try {
                if (writeConn == null || openFailed.get()) return;
                try (Statement st = writeConn.createStatement();
                     ResultSet rs = st.executeQuery("SELECT boss_id, player_uuid, player_name, damage, recorded_at FROM boss_top_dps ORDER BY boss_id, damage DESC")) {
                    while (rs.next()) {
                        out.computeIfAbsent(rs.getString(1), k -> new ArrayList<>())
                                .add(new String[]{rs.getString(2), rs.getString(3), String.valueOf(rs.getDouble(4)), String.valueOf(rs.getLong(5))});
                    }
                }
            } catch (Throwable t) {
                logger.warning("bossTopDps lỗi: " + t);
            }
        });
        return out;
    }

    /** Ghi 1 báo cáo /report (chỉ lưu DB; admin nhận thông báo chat/giao diện). */
    public void insertReport(String reporter, String reason, String world, double x, double y, double z, long createdAt) {
        submit("report", () -> {
            try {
                if (writeConn == null || openFailed.get()) return;
                try (PreparedStatement ps = writeConn.prepareStatement(
                        "INSERT INTO reports(reporter, reason, world, x, y, z, created_at) VALUES(?,?,?,?,?,?,?)")) {
                    ps.setString(1, reporter == null ? "?" : reporter);
                    ps.setString(2, reason == null ? "" : reason);
                    ps.setString(3, world == null ? "?" : world);
                    ps.setDouble(4, x);
                    ps.setDouble(5, y);
                    ps.setDouble(6, z);
                    ps.setLong(7, createdAt);
                    ps.executeUpdate();
                }
            } catch (Throwable t) {
                logger.warning("insertReport lỗi: " + t);
            }
        }, null);
    }

    /** Đọc các báo cáo gần nhất (mới nhất trước): reporter, reason, world, x, y, z, created_at. */
    public List<String[]> recentReports(int limit) {
        List<String[]> out = new ArrayList<>();
        runSync(() -> {
            try {
                if (writeConn == null || openFailed.get()) return;
                try (PreparedStatement ps = writeConn.prepareStatement(
                        "SELECT reporter, reason, world, x, y, z, created_at FROM reports ORDER BY created_at DESC LIMIT ?")) {
                    ps.setInt(1, Math.max(1, Math.min(100, limit)));
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            out.add(new String[]{rs.getString(1), rs.getString(2), rs.getString(3),
                                    String.valueOf(Math.round(rs.getDouble(4))),
                                    String.valueOf(Math.round(rs.getDouble(5))),
                                    String.valueOf(Math.round(rs.getDouble(6))),
                                    String.valueOf(rs.getLong(7))});
                        }
                    }
                }
            } catch (Throwable t) {
                logger.warning("recentReports lỗi: " + t);
            }
        });
        return out;
    }

    // ===================== SQL HELPERS (Chặng 7: mailbox / market / settings / events / flags / metrics) =====================

    /** Ghi 1 thư vào bảng mailbox (SQL, chống nhận trùng nhờ claimed_at IS NULL). */
    public void insertMail(String id, UUID owner, String title, String itemBytes, long ltDelta, long cdDelta,
                           String note, long createdAt, long expiresAt) {
        if (id == null || owner == null) return;
        submit("mail_insert", () -> {
            try {
                if (writeConn == null || openFailed.get()) return;
                try (PreparedStatement ps = writeConn.prepareStatement(
                        "INSERT OR IGNORE INTO mailbox(id, owner, title, item_bytes, lt_delta, cd_delta, note, created_at, claimed_at, expires_at) VALUES(?,?,?,?,?,?,?,?,NULL,?)")) {
                    ps.setString(1, id);
                    ps.setString(2, owner.toString());
                    ps.setString(3, title == null ? "" : title);
                    ps.setString(4, itemBytes == null ? "" : itemBytes);
                    ps.setLong(5, ltDelta);
                    ps.setLong(6, cdDelta);
                    ps.setString(7, note == null ? "" : note);
                    ps.setLong(8, createdAt);
                    ps.setLong(9, expiresAt);
                    ps.executeUpdate();
                }
            } catch (Throwable t) {
                logger.warning("insertMail lỗi: " + t);
            }
        }, null);
    }

    /** Nguyên tử đánh dấu thư đã nhận: chỉ trả true cho đúng 1 lần nhận (UPDATE ... WHERE claimed_at IS NULL). */
    public boolean claimMailAtomic(String id) {
        if (id == null) return false;
        return runSyncGet(() -> {
            try {
                if (writeConn == null || openFailed.get()) return false;
                try (PreparedStatement ps = writeConn.prepareStatement(
                        "UPDATE mailbox SET claimed_at=? WHERE id=? AND claimed_at IS NULL")) {
                    ps.setLong(1, System.currentTimeMillis());
                    ps.setString(2, id);
                    return ps.executeUpdate() == 1;
                }
            } catch (Throwable t) {
                logger.warning("claimMailAtomic lỗi: " + t);
                return false;
            }
        });
    }

    /** Danh sách thư chưa nhận của người chơi, mới nhất trước (mỗi phần tử: id, title, item_bytes, lt_delta, cd_delta, note, created_at). */
    public List<String[]> pendingMail(UUID owner) {
        List<String[]> out = new ArrayList<>();
        if (owner == null) return out;
        runSync(() -> {
            try {
                if (writeConn == null || openFailed.get()) return;
                try (PreparedStatement ps = writeConn.prepareStatement(
                        "SELECT id, title, item_bytes, lt_delta, cd_delta, note, created_at FROM mailbox WHERE owner=? AND claimed_at IS NULL ORDER BY created_at ASC")) {
                    ps.setString(1, owner.toString());
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            out.add(new String[]{rs.getString(1), rs.getString(2), rs.getString(3),
                                    String.valueOf(rs.getLong(4)), String.valueOf(rs.getLong(5)), rs.getString(6),
                                    String.valueOf(rs.getLong(7))});
                        }
                    }
                }
            } catch (Throwable t) {
                logger.warning("pendingMail lỗi: " + t);
            }
        });
        return out;
    }

    /** Hoàn tác đánh dấu đã nhận nếu bước trao quà thất bại (giữ thư lại hộp thư, không mất đồ/tiền). */
    public boolean unclaimMail(String id) {
        if (id == null) return false;
        return runSyncGet(() -> {
            try {
                if (writeConn == null || openFailed.get()) return false;
                try (PreparedStatement ps = writeConn.prepareStatement(
                        "UPDATE mailbox SET claimed_at=NULL WHERE id=? AND claimed_at IS NOT NULL")) {
                    ps.setString(1, id);
                    return ps.executeUpdate() == 1;
                }
            } catch (Throwable t) {
                logger.warning("unclaimMail lỗi: " + t);
                return false;
            }
        });
    }

    /** Đọc 1 thư đang chờ theo id (chỉ khi còn claimed_at IS NULL). */
    public String[] pendingMailById(UUID owner, String id) {
        if (owner == null || id == null) return null;
        return runSyncGet(() -> {
            try {
                if (writeConn == null || openFailed.get()) return null;
                try (PreparedStatement ps = writeConn.prepareStatement(
                        "SELECT id, title, item_bytes, lt_delta, cd_delta, note, created_at FROM mailbox WHERE id=? AND owner=? AND claimed_at IS NULL")) {
                    ps.setString(1, id);
                    ps.setString(2, owner.toString());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            return new String[]{rs.getString(1), rs.getString(2), rs.getString(3),
                                    String.valueOf(rs.getLong(4)), String.valueOf(rs.getLong(5)), rs.getString(6),
                                    String.valueOf(rs.getLong(7))};
                        }
                        return null;
                    }
                }
            } catch (Throwable t) {
                logger.warning("pendingMailById lỗi: " + t);
                return null;
            }
        });
    }

    /** Đếm thư chưa nhận. */
    public int countPendingMail(UUID owner) {
        if (owner == null) return 0;
        return runSyncGet(() -> {
            try {
                if (writeConn == null || openFailed.get()) return 0;
                try (PreparedStatement ps = writeConn.prepareStatement(
                        "SELECT COUNT(*) FROM mailbox WHERE owner=? AND claimed_at IS NULL")) {
                    ps.setString(1, owner.toString());
                    try (ResultSet rs = ps.executeQuery()) {
                        return rs.next() ? rs.getInt(1) : 0;
                    }
                }
            } catch (Throwable t) {
                logger.warning("countPendingMail lỗi: " + t);
                return 0;
            }
        });
    }

    /** Xoá mọi dữ liệu người chơi khỏi các bảng SQL mới (dùng cho kiểm thử cô lập). */
    public void execSqlNow(String sql, Object... args) {
        runSync(() -> {
            try {
                if (writeConn == null || openFailed.get()) return;
                try (PreparedStatement ps = writeConn.prepareStatement(sql)) {
                    for (int i = 0; i < args.length; i++) ps.setObject(i + 1, args[i]);
                    ps.executeUpdate();
                }
            } catch (Throwable t) {
                logger.warning("execSqlNow lỗi: " + t);
            }
        });
    }

    /** Lưu JSON cài đặt người chơi vào bảng `player_settings` (Chặng 7.3 — /caidat). */
    public void savePlayerSettings(UUID uuid, String json) {
        if (uuid == null || json == null) return;
        submit("settings_put", () -> {
            try {
                if (writeConn == null || openFailed.get()) return;
                try (PreparedStatement ps = writeConn.prepareStatement(
                        "INSERT INTO player_settings(uuid, json, updated) VALUES(?,?,?) " +
                                "ON CONFLICT(uuid) DO UPDATE SET json=excluded.json, updated=excluded.updated")) {
                    ps.setString(1, uuid.toString());
                    ps.setString(2, json);
                    ps.setLong(3, System.currentTimeMillis());
                    ps.executeUpdate();
                }
            } catch (Throwable t) {
                logger.warning("savePlayerSettings lỗi: " + t);
            }
        }, null);
    }

    /** Đọc JSON cài đặt người chơi từ bảng `player_settings` (đồng bộ ngắn qua writer thread). */
    public String loadPlayerSettings(UUID uuid) {
        if (uuid == null) return null;
        return runSyncGet(() -> {
            try {
                if (writeConn == null || openFailed.get()) return null;
                try (PreparedStatement ps = writeConn.prepareStatement(
                        "SELECT json FROM player_settings WHERE uuid=?")) {
                    ps.setString(1, uuid.toString());
                    try (ResultSet rs = ps.executeQuery()) {
                        return rs.next() ? rs.getString(1) : null;
                    }
                }
            } catch (Throwable t) {
                logger.warning("loadPlayerSettings lỗi: " + t);
                return null;
            }
        });
    }

    /** Lưu/ghi đè cờ tính năng bền vững (IDEA-0803). */
    public void saveFeatureFlag(String flag, boolean enabled) {
        if (flag == null) return;
        submit("flag_put", () -> {
            try {
                if (writeConn == null || openFailed.get()) return;
                try (PreparedStatement ps = writeConn.prepareStatement(
                        "INSERT INTO feature_flags(flag, enabled, updated) VALUES(?,?,?) " +
                                "ON CONFLICT(flag) DO UPDATE SET enabled=excluded.enabled, updated=excluded.updated")) {
                    ps.setString(1, flag);
                    ps.setInt(2, enabled ? 1 : 0);
                    ps.setLong(3, System.currentTimeMillis());
                    ps.executeUpdate();
                }
            } catch (Throwable t) {
                logger.warning("saveFeatureFlag lỗi: " + t);
            }
        }, null);
    }

    /** Đọc toàn bộ cờ tính năng đã lưu (flag -> enabled). */
    public Map<String, Boolean> loadFeatureFlags() {
        Map<String, Boolean> out = new HashMap<>();
        runSync(() -> {
            try {
                if (writeConn == null || openFailed.get()) return;
                try (Statement st = writeConn.createStatement();
                     ResultSet rs = st.executeQuery("SELECT flag, enabled FROM feature_flags")) {
                    while (rs.next()) out.put(rs.getString(1), rs.getInt(2) != 0);
                }
            } catch (Throwable t) {
                logger.warning("loadFeatureFlags lỗi: " + t);
            }
        });
        return out;
    }

    /** Ghi/ghi đè sự kiện lịch (IDEA-0801, 0802). */
    public void saveEvent(String id, String label, String dayOfWeek, int hour, int minute, String reward, boolean enabled, String lastRunDay) {
        if (id == null) return;
        submit("event_put", () -> {
            try {
                if (writeConn == null || openFailed.get()) return;
                try (PreparedStatement ps = writeConn.prepareStatement(
                        "INSERT INTO events(id, label, day_of_week, hour, minute, reward, enabled, last_run_day) VALUES(?,?,?,?,?,?,?,?) " +
                                "ON CONFLICT(id) DO UPDATE SET label=excluded.label, day_of_week=excluded.day_of_week, hour=excluded.hour, minute=excluded.minute, reward=excluded.reward, enabled=excluded.enabled, last_run_day=excluded.last_run_day")) {
                    ps.setString(1, id);
                    ps.setString(2, label);
                    ps.setString(3, dayOfWeek);
                    ps.setInt(4, hour);
                    ps.setInt(5, minute);
                    ps.setString(6, reward);
                    ps.setInt(7, enabled ? 1 : 0);
                    ps.setString(8, lastRunDay);
                    ps.executeUpdate();
                }
            } catch (Throwable t) {
                logger.warning("saveEvent lỗi: " + t);
            }
        }, null);
    }

    /** Đọc toàn bộ sự kiện đã lưu (id, label, day_of_week, hour, minute, reward, enabled, last_run_day). */
    public List<String[]> loadEvents() {
        List<String[]> out = new ArrayList<>();
        runSync(() -> {
            try {
                if (writeConn == null || openFailed.get()) return;
                try (Statement st = writeConn.createStatement();
                     ResultSet rs = st.executeQuery("SELECT id, label, day_of_week, hour, minute, reward, enabled, last_run_day FROM events")) {
                    while (rs.next()) {
                        out.add(new String[]{rs.getString(1), rs.getString(2), rs.getString(3),
                                String.valueOf(rs.getInt(4)), String.valueOf(rs.getInt(5)), rs.getString(6),
                                String.valueOf(rs.getInt(7)), rs.getString(8)});
                    }
                }
            } catch (Throwable t) {
                logger.warning("loadEvents lỗi: " + t);
            }
        });
        return out;
    }

    /** Đọc 1 dòng sổ cái theo tx (alias ngắn). */
    public Connection rawConnection() { return writeConn; }
}
