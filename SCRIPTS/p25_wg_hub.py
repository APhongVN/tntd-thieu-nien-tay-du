import io, os, re
root = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
for b in [os.path.join(root,"SERVER_PAPER"), os.path.join(root,"STAGING","P23_3A_TESTCOPY_20261224","SERVER_PAPER_TEST")]:
    p = os.path.join(b, "plugins", "WorldGuard", "worlds", "world", "regions.yml")
    if not os.path.exists(p):
        print("no regions", p); continue
    t = io.open(p, encoding="utf-8").read()
    # remove mob-spawning deny flag from tntd_spawn region only
    t = t.replace("pvp: deny, mob-spawning: deny, farewell:", "pvp: deny, farewell:")
    t = t.replace("mob-spawning: deny, farewell", "farewell")
    io.open(p, "w", encoding="utf-8").write(t)
    print("wg hub mob-spawning flag removed", b)
