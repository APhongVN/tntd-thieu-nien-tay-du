# translate remaining maps in GrimAC messages completely? already 38
# Translate PhongCore/Rpg/etc ASCII comments quickly? optional. Check main configs deployment later.
# Prepare Vietnamese config for WG spawn greeting (regions.yml on main) carefully preserving YAML keys
import io, os, re
for b in [r"SERVER_PAPER\plugins\WorldGuard\worlds\world\regions.yml", r"STAGING\P23_3A_TESTCOPY_20261224\SERVER_PAPER_TEST\plugins\WorldGuard\worlds\world\regions.yml"]:
    if not os.path.exists(b): continue
    t = io.open(b, encoding="utf-8").read()
    # only patch tntd_spawn flags if present
    if "tntd_spawn" in t:
        t = t.replace("deny-message: §cKhu vuc an toan - khong the lam vay", "deny-message: §cKhu vực an toàn — không thể làm vậy")
        t = t.replace("greeting: '§b§l[TNTD] §7Chao mung den Thieu Nien Tay\n                Du - A_PhongVN!'", "greeting: '§6§l✦ THIẾU NIÊN TÂY DU §7— Chào mừng đến Trung Tâm! (A_PhongVN)'")
        t = t.replace("greeting: '§b§l[TNTD] §7Chao mung den Thieu Nien Tay Du - A_PhongVN!'", "greeting: '§6§l✦ THIẾU NIÊN TÂY DU §7— Chào mừng đến Trung Tâm! (A_PhongVN)'")
        t = t.replace("farewell: '§b§l[TNTD]\n                §7Hen gap lai!'", "farewell: '§6§l[TNTD] §7Hẹn gặp lại!'")
        t = t.replace("farewell: '§b§l[TNTD] §7Hen gap lai!'", "farewell: '§6§l[TNTD] §7Hẹn gặp lại!'")
        io.open(b, "w", encoding="utf-8").write(t)
        print("patched", b)
