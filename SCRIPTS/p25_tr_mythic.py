import os, re
root = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
# 1. MythicMobs language vi-vn: create config\lang\vi-vn\mythicmobs.json with vi strings, set config-general Language: vi-vn
for b in [root + r"\SERVER_PAPER", root + r"\STAGING\P23_3A_TESTCOPY_20261224\SERVER_PAPER_TEST"]:
    d = os.path.join(b, "plugins", "MythicMobs", "config", "lang", "vi-vn")
    os.makedirs(d, exist_ok=True)
    import io
    js = '{\n  "command.reload.completed": "Mythic đã hoàn tất nạp lại!",\n  "command.reload.started": "Đang nạp lại plugin..."\n}'
    io.open(os.path.join(d, "mythicmobs.json"), "w", encoding="utf-8").write(js)
    p = os.path.join(b, "plugins", "MythicMobs", "config", "config-general.yml")
    t = io.open(p, encoding="utf-8").read()
    t = t.replace("    Language: en-us", "    Language: vi-vn", 1)
    t = t.replace("'&7You receive <drop.amount> experience for slaying <dropper.name>'", "'&7Bạn nhận <drop.amount> kinh nghiệm khi hạ <dropper.name>'")
    t = t.replace("'&7You receive <drop.amount> currency for slaying <dropper.name>'", "'&7Bạn nhận <drop.amount> Linh Thạch khi hạ <dropper.name>'")
    io.open(p, "w", encoding="utf-8").write(t)
    print("mythicmobs vi-vn", b)
# 2. WorldGuard: add global messages section? WorldGuard config has no messages key by default; append minimal messages? WG uses flags only; skip.
# 3. EssentialsXChat config? earlier EssentialsXChat dir missing on copy (chat inside Essentials). check
p = root + r"\SERVER_PAPER\plugins\Essentials\config.yml"
print("essentials locale check:", "locale: vi" in io.open(p, encoding="utf-8").read())
