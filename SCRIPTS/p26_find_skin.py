import urllib.request, json, zipfile, io, os
# 1. Find offline-mode skin sites via Modrinth? Skin texture for "A_PhongVN" unlikely on Modrinth. Try mc-heads / crafatar-style APIs.
urls = [
  "https://api.mineskin.org/v2/user/A_PhongVN",
  "https://api.minecraftservices.com/minecraft/profile/lookup/name/A_PhongVN",
  "https://api.crafatar.com/uuid/A_PhongVN/skin",
  "https://skins.minecraft.net/v1/Minecraft/Skin/A_PhongVN",
]
for u in urls:
    try:
        req = urllib.request.Request(u, headers={"User-Agent":"TNTD/1.0"})
        d = urllib.request.urlopen(req, timeout=12).read()
        print("OK", u, len(d), d[:120])
    except Exception as e:
        print("ERR", u, str(e)[:120])
# 2. Check BetterModel bbmodels sizes & textures referenced
for f in ["SERVER_PAPER\\plugins\\BetterModel\\models\\blue_wizard.bbmodel","SERVER_PAPER\\plugins\\BetterModel\\models\\demon_knight.bbmodel","SERVER_PAPER\\plugins\\BetterModel\\players\\steve.bbmodel"]:
    p = os.path.join(r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE", f)
    print("==", f, os.path.getsize(p))
    j = json.load(open(p, encoding="utf-8"))
    print("  name:", j.get("meta",{}).get("name"), "| model:", j.get("meta",{}).get("model"), "| textures:", [t.get("relpath") for t in j.get("textures",[])][:5])
