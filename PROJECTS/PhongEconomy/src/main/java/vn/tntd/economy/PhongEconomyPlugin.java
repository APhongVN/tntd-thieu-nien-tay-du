package vn.tntd.economy;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import vn.aphongvn.phong.api.AdminRegistry;
import vn.aphongvn.phong.api.PlatformAdapter;
import vn.aphongvn.phong.api.TextStyle;
import vn.aphongvn.phong.core.PhongCore;

import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * PhongEconomy 1.0.0 — kinh tế (phụ thuộc PhongCore, Vault/EssentialsX).
 * Đơn vị hiển thị: Linh Thạch (LT, giao dịch được) + Công Đức (CĐ, soulbound — không chuyển nhượng).
 */
public final class PhongEconomyPlugin extends JavaPlugin implements org.bukkit.command.TabCompleter {

    private static final String PREFIX = "§a[§bTNTD§a] §f";

    private PhongCore core;
    private PlatformAdapter adapter;
    private EconomyStore store;
    private TradeService trades;
    private MarketService market;
    private FaucetService faucet;
    private MeritStore merit;
    private LockService lockService;
    private MailService mailService;
    private MailGui mailGui;
    private MarketGui marketGui;
    private WorthService worthService;
    private volatile boolean economyFrozen = false;

    public MeritStore merit() { return merit; }
    public WorthService worth() { return worthService; }
    public boolean isEconomyFrozen() { return economyFrozen; }
    public void setEconomyFrozen(boolean frozen) { economyFrozen = frozen; }

    public PhongCore core() { return core; }
    public PlatformAdapter adapter() { return adapter; }
    public EconomyStore store() { return store; }
    public TradeService trades() { return trades; }
    public MarketService marketService() { return market; }
    public FaucetService faucet() { return faucet; }
    public MailService mailService() { return mailService; }
    public MailGui mailGui() { return mailGui; }
    public MarketGui marketGui() { return marketGui; }

    public void msg(CommandSender sender, String text) {
        if (sender == null) return;
        if (core != null && core.messages() != null) core.messages().sendRaw(sender, PREFIX + text);
        else if (sender instanceof Player p) adapter.sendMessage(p, net.kyori.adventure.text.Component.text(PREFIX + text));
    }

    @Override
    public void onEnable() {
        core = PhongCore.get();
        if (core == null) {
            getLogger().severe("Thiếu PhongCore — PhongEconomy không thể khởi động!");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        if (Bukkit.getPluginManager().getPlugin("Vault") == null) {
            getLogger().warning("Vault chưa có — các chức năng tiền sẽ báo lỗi an toàn.");
        }
        saveDefaultConfig();
        adapter = core.adapter();
        store = new EconomyStore(core);
        store.loadAsync();
        merit = new MeritStore(core.database());
        faucet = new FaucetService(this, core);
        try {
            core.database().put(new UUID(0L, 0L), "economy_meta",
                    "expire=" + getConfig().getLong("market.expire-hours", 48L));
        } catch (Throwable t) {
            vn.aphongvn.phong.api.Diag.warn("PhongEconomy.meta", t);
        }
        trades = new TradeService(this, core, store);
        market = new MarketService(this, core, store);
        lockService = new LockService(this);
        mailService = new MailService(this, core, store, merit);
        mailGui = new MailGui(this);
        marketGui = new MarketGui(this);
        worthService = new WorthService(this);

        EconomyGuards guards = new EconomyGuards(this);
        getServer().getPluginManager().registerEvents(trades, this);
        getServer().getPluginManager().registerEvents(market, this);
        getServer().getPluginManager().registerEvents(lockService, this);
        getServer().getPluginManager().registerEvents(guards, this);
        guards.registerShopGuard();

        // P46: Đã bỏ /market và /cho — chỉ giữ Chợ Đấu Giá /ah
        for (String c : new String[]{"trade", "mail", "lock", "ecoadmin", "pay", "worth"}) {
            var cmd = getCommand(c);
            if (cmd != null) { cmd.setExecutor(this); cmd.setTabCompleter(this); }
        }
        registerAdmin();
        scheduleEcoMetrics();
        exposeServices();

        getLogger().info("PhongEconomy 1.0.0 bật — tiền tệ " + EcoUi.currencyName()
                + " + Công Đức (soulbound) | Vault=" + core.economy().isVaultAvailable()
                + " | Mail SQL + Market SQL + EcoMetricsJob 00:00 VN.");
    }

    @Override
    public void onDisable() {
        if (trades != null) trades.shutdown();
        if (store != null) store.saveAllAndFlush();
        getLogger().info("PhongEconomy 1.0.0 tắt.");
    }

    /** Lên lịch EcoMetricsJob lúc 00:00 giờ Việt Nam mỗi ngày (IDEA-0695). */
    private void scheduleEcoMetrics() {
        try {
            ZoneId zone = ZoneId.of(EcoMetricsJob.ZONE);
            ZonedDateTime now = ZonedDateTime.now(zone);
            ZonedDateTime nextMidnight = now.toLocalDate().plusDays(1).atStartOfDay(zone);
            long delaySec = Math.max(1L, Duration.between(now, nextMidnight).getSeconds());
            long delayTicks = delaySec * 20L;
            Bukkit.getScheduler().runTaskLater(this, this::runEcoMetricsAndReschedule, delayTicks);
        } catch (Throwable t) {
            vn.aphongvn.phong.api.Diag.warn("PhongEconomy.scheduleEcoMetrics", t);
        }
    }

    private void runEcoMetricsAndReschedule() {
        try {
            ZoneId zone = ZoneId.of(EcoMetricsJob.ZONE);
            LocalDate today = LocalDate.now(zone);
            long dayStart = today.atStartOfDay(zone).toInstant().toEpochMilli();
            long dayEnd = today.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli();
            EcoMetricsJob.DayMetrics m = EcoMetricsJob.runDaily(core.database(), today.toString(), dayStart, dayEnd);
            getLogger().info(String.format(java.util.Locale.ROOT,
                    "[EcoMetrics] %s M1=%d faucet=%d sink=%d gini=%.3f top10=%.1f%%",
                    today, m.m1, m.faucet, m.sink, m.gini, m.top10Share * 100.0));
        } catch (Throwable t) {
            getLogger().warning("EcoMetricsJob lỗi: " + t);
        }
        scheduleEcoMetrics();
    }

    /** Đăng ký các hàm công khai vào AdminRegistry để module khác gọi qua reflection. */
    private void exposeServices() {
        // Module khác lấy qua Bukkit.getPluginManager().getPlugin("PhongEconomy") + reflection
        // hoặc gọi các placeholder: ltPlain(uuid), ltShort(uuid), meritPlain(uuid).
    }

    // ===================== PLACEHOLDER HELPERS (%tntd_lt%, %tntd_lt_short%, %tntd_cd%) =====================

    public String ltPlain(UUID uuid) {
        long v = core == null || core.economy() == null || uuid == null ? 0L : Math.round(core.economy().getBalance(uuid));
        return CurrencyFormat.formatModal(v);
    }

    public String ltShort(UUID uuid) {
        long v = core == null || core.economy() == null || uuid == null ? 0L : Math.round(core.economy().getBalance(uuid));
        return CurrencyFormat.formatScoreboard(v);
    }

    public String meritPlain(UUID uuid) {
        return merit == null || uuid == null ? "0 CĐ" : CurrencyFormat.formatMerit(merit.get(uuid));
    }

    private void registerAdmin() {
        AdminRegistry admin = core.admin();
        if (admin == null) return;
        admin.registerPage(new AdminRegistry.AdminPage() {
            @Override public String id() { return "economy"; }
            @Override public int order() { return 20; }
            @Override public String title() { return "PhongEconomy"; }
            @Override public List<String> lines() {
                List<String> out = new ArrayList<>();
                out.add("Tiền tệ: " + EcoUi.currencyName() + " + Công Đức (soulbound) | Vault=" + core.economy().isVaultAvailable());
                out.add(faucet.report());
                out.add("Tin chợ đang bán (SQL market_listings): " + store.activeListings().size());
                out.add("Lệnh: /phongadmin economy report|rollback <tx>");
                return out;
            }
        });
        admin.registerSubcommand("economy", args -> handleAdminEconomy(args));
    }

    private synchronized String handleAdminEconomy(String[] args) {
        if (args.length < 2) return "Dùng: /phongadmin economy report|rollback <tx>";
        String sub = args[1].toLowerCase();
        if (sub.equals("report")) {
            return faucet.report();
        }
        if (sub.equals("rollback")) {
            if (args.length < 3) return "Dùng: /phongadmin economy rollback <tx>";
            String tx = args[2];
            if (core.database() == null) return "Cơ sở dữ liệu chưa sẵn sàng.";
            String[] row = core.database().ledgerEntrySync(tx);
            if (row == null) return "Không tìm thấy giao dịch trong sổ cái: " + tx;
            if (row[3] != null && row[3].startsWith("rollback_")) {
                return "Giao dịch " + tx + " là bút toán hoàn tác — không thể rollback tiếp.";
            }
            // ISSUE-003 / IDEA-0682: mỗi giao dịch chỉ được rollback đúng 1 lần (idempotent qua sổ cái)
            String rollbackReason = "rollback_" + tx;
            if (core.database().ledgerReasonExistsSync(rollbackReason)) {
                return "Giao dịch " + tx + " đã được rollback trước đó — bỏ qua (idempotent).";
            }
            UUID uuid;
            double delta;
            try {
                uuid = UUID.fromString(row[1]);
                delta = Double.parseDouble(row[2]);
            } catch (Throwable t) {
                return "Bản ghi sổ cái lỗi định dạng cho tx=" + tx;
            }
            if (!core.economy().isVaultAvailable()) return "Vault/EssentialsX chưa sẵn sàng.";
            String reason = rollbackReason;
            if (delta < 0) {
                var res = core.economy().deposit(uuid, Math.abs(delta), reason);
                if (!res.isSuccess()) return "Rollback thất bại: " + res.message;
                core.broadcast("§e[TNTD] Đã hoàn tác giao dịch §f" + tx + "§e: hoàn §f" + Math.abs(delta)
                        + " Linh Thạch§e cho §f" + uuid.toString().substring(0, 8) + "§e.");
                getLogger().info("[Audit] economy rollback tx=" + tx + " delta=" + delta + " reversed=+" + Math.abs(delta)
                        + " reason=" + row[3] + " newTx=" + res.txId);
                return "Đã rollback " + tx + ": hoàn +" + Math.abs(delta) + " Linh Thạch (tx mới " + res.txId + ").";
            } else if (delta > 0) {
                double bal = core.economy().getBalance(uuid);
                if (bal < delta) {
                    return "Không đủ số dư để hoàn tác giao dịch cộng tiền (số dư " + bal + " < " + delta + ").";
                }
                var res = core.economy().withdraw(uuid, delta, reason);
                if (!res.isSuccess()) return "Rollback thất bại: " + res.message;
                core.broadcast("§e[TNTD] Đã hoàn tác giao dịch §f" + tx + "§e: thu hồi §f" + delta
                        + " Linh Thạch§e từ §f" + uuid.toString().substring(0, 8) + "§e.");
                getLogger().info("[Audit] economy rollback tx=" + tx + " delta=" + delta + " reversed=-" + delta
                        + " reason=" + row[3] + " newTx=" + res.txId);
                return "Đã rollback " + tx + ": thu hồi -" + delta + " Linh Thạch (tx mới " + res.txId + ").";
            }
            return "Giao dịch " + tx + " có delta 0 — không cần rollback.";
        }
        if (sub.equals("reconcile")) {
            return String.join("\n", EcoMetricsJob.reconcile(core.database()));
        }
        return "Dùng: /phongadmin economy report|rollback <tx>|reconcile";
    }

    // ===================== LỆNH =====================

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        String name = cmd.getName().toLowerCase();
        if (name.equals("ecoadmin") && !(sender instanceof Player)) {
            // Console allowed for reconcile/report
            String sub = args.length > 0 ? args[0].toLowerCase() : "";
            if (sub.equals("reconcile")) {
                if (args.length > 1 && args[1].equalsIgnoreCase("sync")) {
                    int n = EcoMetricsJob.syncBalancesFromLedger(core.database());
                    sender.sendMessage("[Audit] reconcile sync: " + n + " ví");
                }
                for (String line : EcoMetricsJob.reconcile(core.database())) sender.sendMessage(line);
                return true;
            }
            if (sub.equals("report")) { sender.sendMessage(faucet.report()); return true; }
            sender.sendMessage("Dùng (console): /ecoadmin reconcile | report");
            return true;
        }
        if (!(sender instanceof Player p)) {
            msg(sender, "§cLệnh này chỉ dùng cho người chơi.");
            return true;
        }
        switch (name) {
            case "trade":
            case "giaodich": {
                if (!p.hasPermission("phong.eco.trade")) { msg(p, "§cBạn không có quyền dùng lệnh này."); return true; }
                if (args.length == 0) {
                    msg(p, "§7Dùng: §e/giaodich <người chơi> §7(đứng trong 10 khối). §8Chỉ giao dịch Linh Thạch — Công Đức là soulbound.");
                    return true;
                }
                Player target = Bukkit.getPlayerExact(args[0]);
                if (target == null) { msg(p, "§cKhông thấy người chơi online: " + args[0]); return true; }
                String res = trades.start(p, target) ? "§aĐã mở giao dịch với " + target.getName() + "." : "§cKhông thể mở giao dịch.";
                msg(p, res);
                return true;
            }
            case "pay": {
                // Chuyển Linh Thạch trực tiếp — Công Đức (CĐ) KHÔNG BAO GIỜ chuyển được (IDEA-0688)
                if (!p.hasPermission("phong.eco.trade")) { msg(p, "§cBạn không có quyền dùng lệnh này."); return true; }
                if (economyFrozen) { msg(p, "§cKinh tế đang ĐÓNG BĂNG — tạm khóa chuyển tiền."); return true; }
                if (args.length < 2) { msg(p, "§7Dùng: §e/pay <người chơi> <số Linh Thạch>"); return true; }
                if (CurrencyRules.isMeritText(args[1])) {
                    msg(p, "§cCông Đức là tiền tệ soulbound — không thể chuyển nhượng hay /pay (IDEA-0688).");
                    return true;
                }
                Player target = Bukkit.getPlayerExact(args[0]);
                if (target == null) { msg(p, "§cKhông thấy người chơi online: " + args[0]); return true; }
                if (target.equals(p)) { msg(p, "§cKhông thể tự chuyển cho chính mình."); return true; }
                long amount;
                try { amount = Long.parseLong(args[1].replace(".", "").replace(",", "")); }
                catch (NumberFormatException e) { msg(p, "§cSố tiền không hợp lệ."); return true; }
                if (amount <= 0 || amount > 100_000_000L) { msg(p, "§cSố tiền phải từ 1 đến 100.000.000 Linh Thạch."); return true; }
                if (core.economy() == null || !core.economy().isVaultAvailable()) { msg(p, "§cKinh tế (Vault) chưa sẵn sàng."); return true; }
                var w = core.economy().withdraw(p.getUniqueId(), amount, "pay_out_" + target.getName());
                if (!w.isSuccess()) { msg(p, "§cKhông đủ Linh Thạch (số dư hiện tại " + ltPlain(p.getUniqueId()) + ")."); return true; }
                var d = core.economy().deposit(target.getUniqueId(), amount, "pay_in_" + p.getName());
                if (!d.isSuccess()) {
                    core.economy().deposit(p.getUniqueId(), amount, "pay_refund_" + p.getName());
                    msg(p, "§cChuyển tiền thất bại — đã hoàn lại.");
                    return true;
                }
                msg(p, "§aĐã chuyển " + CurrencyFormat.formatModal(amount) + " cho " + target.getName() + ".");
                msg(target, "§aNhận " + CurrencyFormat.formatModal(amount) + " từ " + p.getName() + ".");
                return true;
            }
            case "market":
            case "cho": {
                msg(p, "§eLệnh /market và /cho đã gộp vào Chợ Đấu Giá §f/ah§e!");
                return true;
            }
            case "worth": {
                worthService = worthService == null ? new WorthService(this) : worthService;
                msg(p, worthService.format(worthService.quote(p, p.getInventory().getItemInMainHand())));
                return true;
            }
            case "shop": {
                if (!p.hasPermission("phong.eco.market")) { msg(p, "§cBạn không có quyền dùng lệnh này."); return true; }
                market.openShop(p);
                return true;
            }
            case "mail":
            case "hopthu": {
                if (!p.hasPermission("phong.eco.market")) { msg(p, "§cBạn không có quyền dùng lệnh này."); return true; }
                mailGui.open(p);
                return true;
            }
            case "lock":
            case "khoa": {
                msg(p, lockService.toggle(p));
                return true;
            }
            case "ecoadmin": {
                if (!p.hasPermission("phong.eco.admin")) { msg(p, "§cBạn không có quyền."); return true; }
                if (args.length == 0) { msg(p, "§7Dùng: §e/ecoadmin freeze <on|off> | report | trace <tx> | reconcile"); return true; }
                String sub = args[0].toLowerCase();
                if (sub.equals("freeze")) {
                    boolean on = args.length > 1 && args[1].equalsIgnoreCase("on");
                    economyFrozen = on;
                    core.broadcast("§e[TNTD] Kinh tế đã " + (on ? "§cĐÓNG BĂNG" : "§aMỞ KHÓA") + "§e (trade/market).");
                    return true;
                }
                if (sub.equals("report")) {
                    msg(p, "§6" + faucet.report());
                    return true;
                }
                if (sub.equals("trace") && args.length > 1) {
                    String[] row = core.database().ledgerEntrySync(args[1]);
                    msg(p, row == null ? "§cKhông thấy tx: " + args[1] : "§7tx=" + row[0] + " uuid=" + row[1] + " delta=" + row[2] + " reason=" + row[3]);
                    return true;
                }
                if (sub.equals("reconcile")) {
                    boolean sync = args.length > 1 && args[1].equalsIgnoreCase("sync");
                    // Chạy nền để không chặn main thread; kết quả gửi lại khi xong
                    Bukkit.getScheduler().runTaskAsynchronously(this, () -> {
                        if (sync) {
                            int n = EcoMetricsJob.syncBalancesFromLedger(core.database());
                            getLogger().info("[Audit] ecoadmin reconcile sync: đồng bộ " + n + " ví từ ledger vào balances (không chạm Vault).");
                        }
                        List<String> lines = EcoMetricsJob.reconcile(core.database());
                        Bukkit.getScheduler().runTask(this, () -> {
                            for (String line : lines) msg(p, (line.startsWith("OK") ? "§a" : "§c") + line);
                        });
                    });
                    msg(p, sync ? "§7Đang đồng bộ balances từ ledger và đối soát..." : "§7Đang đối soát balances ↔ ledger...");
                    return true;
                }
                msg(p, "§7Dùng: §e/ecoadmin freeze <on|off> | report | trace <tx> | reconcile [sync]");
                return true;
            }
            default:
                return false;
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        String n = cmd.getName().toLowerCase();
        if ((n.equals("trade") || n.equals("giaodich") || n.equals("pay")) && args.length == 1) {
            List<String> out = new ArrayList<>();
            for (Player pl : Bukkit.getOnlinePlayers()) {
                if (!pl.getName().equals(sender.getName()) && pl.getName().toLowerCase().startsWith(args[0].toLowerCase())) {
                    out.add(pl.getName());
                }
            }
            return out;
        }
        if (n.equals("pay") && args.length == 2) return List.of("100", "500", "1000");
        if (n.equals("ecoadmin") && sender.hasPermission("phong.eco.admin")) {
            if (args.length == 1) {
                List<String> out = new ArrayList<>();
                for (String s : new String[]{"freeze", "report", "trace", "reconcile"}) if (s.startsWith(args[0].toLowerCase())) out.add(s);
                return out;
            }
            if (args.length == 2 && args[0].equalsIgnoreCase("freeze")) return List.of("on", "off");
            if (args.length == 2 && args[0].equalsIgnoreCase("reconcile")) return List.of("sync");
        }
        return List.of();
    }
}
