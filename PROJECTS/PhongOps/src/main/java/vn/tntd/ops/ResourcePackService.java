package vn.tntd.ops;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Resource pack gốc tùy chọn của Thiếu Niên Tây Du:
 * - Tạo pack.zip (pack_format 75 cho 1.21.11) từ plugin config/asset (icon vũ khí, bảo vật, bảng GUI).
 * - Tính SHA-1, phục vụ HTTP trong LAN (chỉ bind cấu hình host/port), gửi cho người chơi khi vào.
 * - Không bắt buộc: tắt hoặc không tải được thì game vẫn chơi bình thường.
 */
public final class ResourcePackService implements Listener {

    private final PhongOpsPlugin plugin;
    private com.sun.net.httpserver.HttpServer http;
    private volatile String sha1Hex = "";
    private volatile byte[] sha1Bytes = new byte[0];
    private volatile String url = "";
    private volatile boolean serving = false;
    private volatile String status = "chưa dựng";
    /** Cache RAM của zip — không đọc lại file đĩa mỗi HTTP request (ISSUE-019). */
    private volatile byte[] zipCache = new byte[0];
    private final java.util.concurrent.atomic.AtomicInteger sentCount = new java.util.concurrent.atomic.AtomicInteger();

    public ResourcePackService(PhongOpsPlugin plugin) {
        this.plugin = plugin;
    }

    public String statusText() {
        return "Resource pack: " + (serving ? "đang phục vụ " + url : "tắt") + " | " + status
                + (sha1Hex.isEmpty() ? "" : " | SHA-1 " + sha1Hex) + " | đã gửi cho " + sentCount.get() + " người chơi";
    }

    public boolean isServing() { return serving; }
    public String sha1Hex() { return sha1Hex; }

    private File packDir() {
        File dir = new File(plugin.getDataFolder(), "resourcepack");
        if (!dir.exists()) dir.mkdirs();
        return dir;
    }

    private File assetDir() {
        String p = plugin.getConfig().getString("resourcepack.assets-dir", "STAGING/PACK_PREVIEW_V2");
        File direct = new File(p);
        if (direct.isAbsolute() && direct.exists()) return direct;
        File wc = Bukkit.getWorldContainer();
        File[] candidates = {
                new File(wc.getParentFile(), p),
                new File(wc, p),
                new File(wc.getParentFile() == null ? wc : wc.getParentFile().getParentFile(), p),
                new File(wc.getParentFile() == null ? wc : wc.getParentFile().getParentFile(), "PACK_PREVIEW_V2"),
                new File(wc.getParentFile() == null ? wc : wc.getParentFile().getParentFile().getParentFile(), p),
                new File(wc.getParentFile() == null ? wc : wc.getParentFile().getParentFile().getParentFile(), "STAGING/PACK_PREVIEW_V2")
        };
        for (File f : candidates) {
            if (f != null && (f.isDirectory() || f.isFile())) return f;
        }
        return direct;
    }

    /** Dựng zip resource pack từ assets + pack.mcmeta theo namespace riêng tntd — ISSUE-019; trả về file hoặc null. */
    public File build() {
        try {
            File out = new File(packDir(), plugin.getConfig().getString("resourcepack.zip-name", "tntd_resourcepack.zip"));
            if (out.exists()) out.delete();
            File assets = assetDir();
            boolean any = ResourcePackLogic.buildZip(assets, out, ResourcePackLogic.mcmetaJson());
            if (!any) {
                status = "không có asset nào trong " + assets.getAbsolutePath();
            }
            String desc = "Gói tài nguyên gốc Thiếu Niên Tây Du (namespace tntd — không ghi đè texture vanilla).\n" +
                    "SHA-1 sẽ hiển thị ở /phongadmin ops resourcepack\n";
            Files.write(packDir().toPath().resolve("README.txt"), desc.getBytes(StandardCharsets.UTF_8));
            sha1Bytes = sha1(out);
            StringBuilder sb = new StringBuilder();
            for (byte b : sha1Bytes) sb.append(String.format("%02x", b));
            sha1Hex = sb.toString();
            zipCache = Files.readAllBytes(out.toPath()); // nạp RAM một lần
            status = "đã dựng " + out.getName() + " (" + out.length() + " B)";
            return out;
        } catch (Throwable t) {
            status = "lỗi dựng: " + t.getMessage();
            plugin.getLogger().warning("Resource pack dựng lỗi: " + t);
            return null;
        }
    }

    private static byte[] sha1(File f) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        try (InputStream in = Files.newInputStream(f.toPath())) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) md.update(buf, 0, n);
        }
        return md.digest();
    }

    /** Bật phục vụ LAN + gửi pack cho người chơi hiện tại. */
    public String enable() {
        if (!plugin.getConfig().getBoolean("resourcepack.enabled", false)) {
            status = "tắt trong cấu hình (bật resourcepack.enabled: true để dùng)";
            return "Resource pack đang tắt trong cấu hình.";
        }
        File zip = build();
        if (zip == null || !zip.exists()) return "Không dựng được resource pack: " + status;
        String host = plugin.getConfig().getString("resourcepack.host", "");
        if (host == null || host.isBlank()) {
            // Không hardcode IP LAN cá nhân: lấy từ server-ip trong server.properties nếu có
            host = Bukkit.getServer().getIp();
            if (host == null || host.isBlank()) host = "127.0.0.1";
        }
        String bindHost = plugin.getConfig().getString("resourcepack.bind-host", "0.0.0.0");
        int port = plugin.getConfig().getInt("resourcepack.port", 8123);
        if (http != null) { try { http.stop(0); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongOps/src/main/java/vn/tntd/ops/ResourcePackService.java", ignored); } http = null; }
        try {
            http = com.sun.net.httpserver.HttpServer.create(new InetSocketAddress(bindHost, port), 0);
            final File zf = zip;
            http.createContext("/" + zf.getName(), ex -> {
                // Phục vụ từ RAM cache (ISSUE-019) — không đọc lại file đĩa mỗi request
                byte[] data = zipCache;
                if (data == null || data.length == 0) data = Files.readAllBytes(zf.toPath());
                ex.getResponseHeaders().set("Content-Type", "application/zip");
                ex.getResponseHeaders().set("Content-Length", String.valueOf(data.length));
                ex.sendResponseHeaders(200, data.length);
                try (OutputStream os = ex.getResponseBody()) { os.write(data); }
            });
            http.start();
            url = "http://" + host + ":" + port + "/" + zf.getName();
            serving = true;
            status = "đã bật (SHA-1 " + sha1Hex + ")";
            for (Player p : Bukkit.getOnlinePlayers()) sendTo(p);
            plugin.getLogger().info("Resource pack phục vụ LAN tại " + url + " SHA-1=" + sha1Hex);
            return "Đã bật resource pack: " + url + " (SHA-1 " + sha1Hex + ")";
        } catch (Throwable t) {
            serving = false;
            status = "lỗi HTTP: " + t.getMessage();
            return "Không mở được cổng resource pack: " + t.getMessage();
        }
    }

    public void disable() {
        if (http != null) { try { http.stop(0); } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongOps/src/main/java/vn/tntd/ops/ResourcePackService.java", ignored); } http = null; }
        serving = false;
        status = "đã tắt";
    }

    public void sendTo(Player p) {
        if (!serving || p == null) return;
        try {
            // Gọi qua reflection để tương thích cả Paper 1.16.5 (UUID) lẫn 1.21.x (String url)
            try {
                Class.forName("org.bukkit.entity.Player").getMethod("setResourcePack", java.util.UUID.class,
                        String.class, byte[].class, String.class, boolean.class)
                        .invoke(p, p.getUniqueId(), url, sha1Bytes, null, false);
            } catch (Throwable t1) {
                try {
                    Class.forName("org.bukkit.entity.Player").getMethod("setResourcePack", String.class, byte[].class, boolean.class)
                            .invoke(p, url, sha1Bytes, false);
                } catch (Throwable t2) {
                    try {
                        Class.forName("org.bukkit.entity.Player").getMethod("setResourcePack", String.class, byte[].class)
                                .invoke(p, url, sha1Bytes);
                    } catch (Throwable t3) {
                        StringBuilder sb = new StringBuilder();
                        for (byte b : sha1Bytes) sb.append(String.format("%02x", b));
                        Class.forName("org.bukkit.entity.Player").getMethod("setResourcePack", String.class, String.class)
                                .invoke(p, url, sb.toString());
                    }
                }
            }
            sentCount.incrementAndGet();
        } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongOps/src/main/java/vn/tntd/ops/ResourcePackService.java", ignored); }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        if (!serving) return;
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (e.getPlayer().isOnline()) sendTo(e.getPlayer());
        }, 20L);
    }
}
