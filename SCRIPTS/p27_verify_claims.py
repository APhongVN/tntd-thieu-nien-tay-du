import subprocess, os, re
root = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
# 1. Verify claimed code lines (read-only) for ISSUE-001..010
checks = [
 ("PhongEconomy TradeService escrow OPEN before debit", r"PROJECTS\PhongEconomy\src\main\java\vn\tntd\economy\TradeService.java", r"OPEN"),
 ("PhongEconomy double rollback", r"PROJECTS\PhongEconomy\src\main\java\vn\tntd\economy\PhongEconomyPlugin.java", r"rollback_"),
 ("PhongRpg carry XP canTake", r"PROJECTS\PhongRpg\src\main\java\vn\tntd\rpg\RpgService.java", r"canTake|waitingBreakthrough"),
 ("PhongRpg RpgGui confirmed", r"PROJECTS\PhongRpg\src\main\java\vn\tntd\rpg\RpgGui.java", r"confirmed"),
 ("PhongSkills WeaponMode isPhongItem", r"PROJECTS\PhongSkills\src\main\java\vn\tntd\skills\WeaponModeService.java", r"isPhongItem|NUMBER_KEY|Drag"),
 ("PhongWorld QuestService claim", r"PROJECTS\PhongWorld\src\main\java\vn\tntd\world\QuestService.java", r"dailyClaimedMask|claimDaily"),
 ("PhongWorld RealmWorldService Interaction", r"PROJECTS\PhongWorld\src\main\java\vn\tntd\world\RealmWorldService.java", r"Interaction|ItemDisplay"),
 ("PhongOps copyDir sync", r"PROJECTS\PhongOps\src\main\java\vn\tntd\ops\PhongOpsPlugin.java", r"copyDir|runBackup\(|save-off"),
 ("PhongGuard GuardListener onAuthenticatedOrJoin", r"SERVER_PAPER\src\main\java\vn\tntd\guard\GuardListener.java", r"onAuthenticatedOrJoin|onJoin"),
 ("PhongCore Database HashMap dirtyModules", r"PROJECTS\PhongCore\core\src\main\java\vn\aphongvn\phong\core\Database.java", r"dirtyModules|ConcurrentHashMap"),
 ("PhongBot softdepend typo", r"PROJECTS\PhongBot\src\main\resources\plugin.yml", r"softdepends"),
 ("PhongGuard BOM check", r"SERVER_PAPER\plugins\PhongGuard-2.0.0.jar", None),
]
for name, rel, pat in checks:
    p = os.path.join(root, rel)
    if pat is None:
        print(f"{name}: file exists={os.path.exists(p)}")
        continue
    exists = os.path.exists(p)
    hits = []
    if exists:
        txt = open(p, encoding="utf-8", errors="replace").read()
        hits = [i+1 for i,l in enumerate(txt.splitlines()) if re.search(pat, l)]
        print(f"{name}: exists=True lines={hits[:8]} (total {len(hits)})")
    else:
        print(f"{name}: exists=False")
# 2. BOM in PhongGuard jar plugin.yml
import zipfile
zp = zipfile.ZipFile(os.path.join(root, r"SERVER_PAPER\plugins\PhongGuard-2.0.0.jar"))
raw = zp.read("plugin.yml")
print("PhongGuard plugin.yml BOM:", raw[:3] == b"\xef\xbb\xbf")
