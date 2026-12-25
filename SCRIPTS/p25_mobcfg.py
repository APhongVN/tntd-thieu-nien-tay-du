# translate remaining configs comments ASCII in PhongCore/Rpg etc? Already mostly accented. Fix PhongWorld mobs config max-per-player + hard-cap fields in source config and deployed configs.
import io, os
root = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
for p in [r"PROJECTS\PhongWorld\src\main\resources\config.yml", r"SERVER_PAPER\plugins\PhongWorld\config.yml", r"STAGING\P23_3A_TESTCOPY_20261224\SERVER_PAPER_TEST\plugins\PhongWorld\config.yml"]:
    fp = os.path.join(root, p)
    if not os.path.exists(fp): continue
    t = io.open(fp, encoding="utf-8").read()
    t = t.replace("  interval-seconds: 20\n", "  interval-seconds: 20\n  # Số quái tối đa mỗi người chơi trong cõi\n  max-per-player: 4\n")
    io.open(fp, "w", encoding="utf-8").write(t)
    print("world mob cfg", p)
# update world jar op? already built earlier without config change; rebuild not needed for config; deploy config from project to servers
