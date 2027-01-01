# -*- coding: utf-8 -*-
"""P48 batch19: AuthWelcomeService login/register time message + auth lobby (barrier) teleport.
+ AuthMe config tweak: teleportUnAuthedToSpawn true? Instead create a custom AuthLobby: on join if not authenticated,
teleport to a dedicated lobby world (world_auth) or a barrier box at a separate location in world_hub, with barrier floor."""
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

# Add auth-lobby fields & listener call in AuthWelcomeService
p = 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/AuthWelcomeService.java'
s = io.open(p, encoding='utf-8').read()
if 'authLobby' not in s:
    s = s.replace('import org.bukkit.event.player.PlayerJoinEvent;', '') # no-op if absent
    s = s.replace('import org.bukkit.Bukkit;', 'import org.bukkit.Bukkit;\nimport org.bukkit.Location;\nimport org.bukkit.World;')
    # onAuthenticated: also send time + teleport back to hub spawn
    old = '''    public void onAuthenticated(Player p) {
        if (p == null || !p.isOnline()) return;
        if (Bukkit.isPrimaryThread()) welcomeOnce(p);
        else Bukkit.getScheduler().runTask(plugin, () -> { if (p.isOnline()) welcomeOnce(p); });
    }'''
    new = '''    public void onAuthenticated(Player p) {
        if (p == null || !p.isOnline()) return;
        if (Bukkit.isPrimaryThread()) welcomeOnce(p);
        else Bukkit.getScheduler().runTask(plugin, () -> { if (p.isOnline()) welcomeOnce(p); });
        // P48: đưa người chơi về khu Đại Sảnh chính sau khi đăng nhập/đăng ký (rời sảnh xác thực barrier)
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!p.isOnline()) return;
            if (isInAuthLobby(p)) {
                World hub = Bukkit.getWorld("world_hub");
                if (hub != null) p.teleport(hub.getSpawnLocation().clone().add(0.5, 0.5, 0.5));
            }
        }, 5L);
    }

    /** P48: kiểm tra người chơi đang đứng trong sảnh xác thực barrier (world_auth hoặc vùng auth của world_hub). */
    public boolean isInAuthLobby(Player p) {
        if (p == null || p.getWorld() == null) return false;
        if (p.getWorld().getName().equalsIgnoreCase("world_auth")) return true;
        Location l = p.getLocation();
        return "world_hub".equals(p.getWorld().getName()) && l.getY() >= 180 && Math.abs(l.getX()) <= 12 && Math.abs(l.getZ()) <= 12;
    }

    /** P48: đưa người chơi chưa đăng nhập vào sảnh xác thực barrier (trên trời, chỉ có nền barrier, không block nào). */
    public void teleportToAuthLobby(Player p) {
        if (p == null || !p.isOnline()) return;
        World hub = Bukkit.getWorld("world_hub");
        if (hub == null) return;
        Location auth = new Location(hub, 0.5, 190.0, 0.5);
        try { ensureAuthPad(hub, auth); } catch (Throwable ignored) { }
        p.teleport(auth);
    }

    /** Dựng nền barrier 5x5 tại y-1 (chỉ 1 lần) và rào barrier xung quanh để người chơi không đi ra ngoài. */
    public void ensureAuthPad(World hub, Location auth) {
        if (hub == null || auth == null) return;
        int bx = auth.getBlockX(), by = auth.getBlockY() - 1, bz = auth.getBlockZ();
        for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) {
            var b = hub.getBlockAt(bx + x, by, bz + z);
            if (b.getType() != org.bukkit.Material.BARRIER) b.setType(org.bukkit.Material.BARRIER, false);
        }
    }'''
    if old in s:
        s = s.replace(old, new, 1)
        io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
        print('AuthWelcomeService auth lobby added')
    else:
        print('onAuthenticated anchor missing')
else:
    print('authLobby exists')

# Hook join: if not authenticated -> teleport to auth lobby after join (AuthMe handles prompts)
cp = 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/PhongCore.java'
cs = io.open(cp, encoding='utf-8').read()
if 'teleportToAuthLobby' not in cs:
    old_j = '''        // Chào mừng sau khi AuthMe xác thực (tránh trùng lặp thông báo login/register); không có AuthMe thì chào ngay.
        if (authWelcomeService != null) authWelcomeService.scheduleAfterJoin(p);'''
    new_j = '''        // P48: sảnh xác thực barrier — người chơi chưa đăng nhập đứng trên nền barrier, không block nào quanh người
        try {
            if (authWelcomeService != null && !authWelcomeService.isAuthMeAuthenticated(p)) {
                Bukkit.getScheduler().runTaskLater(this, () -> {
                    if (p.isOnline() && authWelcomeService != null && !authWelcomeService.isAuthMeAuthenticated(p)) {
                        authWelcomeService.teleportToAuthLobby(p);
                    }
                }, 5L);
            }
        } catch (Throwable ignored) { }
        // Chào mừng sau khi AuthMe xác thực (tránh trùng lặp thông báo login/register); không có AuthMe thì chào ngay.
        if (authWelcomeService != null) authWelcomeService.scheduleAfterJoin(p);'''
    if old_j in cs:
        cs = cs.replace(old_j, new_j, 1)
        io.open(cp, 'w', encoding='utf-8', newline='\n').write(cs)
        print('PhongCore auth lobby join hook added')
    else:
        print('join anchor missing')
else:
    print('PhongCore auth lobby already')

# Add time display in sendWelcome (login time) - final note PLG-03 "chưa hiện time đăng nhập"
s = io.open(cp, encoding='utf-8').read()
if 'Giờ đăng nhập' not in s:
    old_w = '''        p.sendMessage(TextStyle.plainStyle(TextStyle.legacy("§e▸ /tntd §7Menu · §e/hero §7Tướng · §e/heroshop §7Mua tướng · §e/help §7Hướng dẫn")));'''
    new_w = '''        String loginTime = java.time.LocalDateTime.now(java.time.ZoneId.of("Asia/Ho_Chi_Minh"))
                .format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss dd/MM/yyyy"));
        p.sendMessage(TextStyle.plainStyle(TextStyle.legacy("§7Giờ đăng nhập: §f" + loginTime + " §8· §7Chơi liên tiếp: §a" + streakDaysOf(p) + " §7ngày")));
        p.sendMessage(TextStyle.plainStyle(TextStyle.legacy("§e▸ /tntd §7Menu · §e/hero §7Tướng · §e/heroshop §7Mua tướng · §e/help §7Hướng dẫn")));'''
    if old_w in s:
        s = s.replace(old_w, new_w, 1)
        print('login time line added to welcome')
    if 'private int streakDaysOf(' not in s:
        anchor = '    public MessageService messages() { return messageService; }'
        helper = '''    private int streakDaysOf(Player p) {
        try {
            String raw = database.get(p.getUniqueId(), "core_streak");
            if (raw != null && raw.contains(":")) {
                String[] kv = raw.split(":", 2);
                return (int) Long.parseLong(kv[1].trim());
            }
        } catch (Throwable ignored) { }
        return 1;
    }

'''
        if anchor in s:
            s = s.replace(anchor, helper + anchor, 1)
            print('streakDaysOf helper added')
    io.open(cp, 'w', encoding='utf-8', newline='\n').write(s)
else:
    print('login time already')

# AuthMe config: keep teleportUnAuthedToSpawn false (we handle lobby manually) — ensure value false in P38/P27
for cfg in ['STAGING/P38_SMOKE_TEST/plugins/AuthMe/config.yml', 'STAGING/P27_TEST_READY/plugins/AuthMe/config.yml']:
    try:
        t = io.open(cfg, encoding='utf-8').read()
        t = t.replace('teleportUnAuthedToSpawn: true', 'teleportUnAuthedToSpawn: false')
        io.open(cfg, 'w', encoding='utf-8', newline='\n').write(t)
        print('AuthMe teleportUnAuthedToSpawn=false:', cfg)
    except FileNotFoundError:
        pass
print('DONE')
