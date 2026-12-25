import urllib.request, json, base64, os
uuid = "8e1e5cb211584193858b7adfaf7a7837"
req = urllib.request.Request(f"https://sessionserver.mojang.com/session/minecraft/profile/{uuid}", headers={"User-Agent":"TNTD/1.0"})
d = json.loads(urllib.request.urlopen(req, timeout=15).read())
print("name:", d.get("name"), "id:", d.get("id"))
props = d.get("properties", [])
skin_url = None
for p in props:
    if p.get("name") == "textures":
        val = json.loads(base64.b64decode(p["value"]).decode("utf-8"))
        print("texture json:", json.dumps(val, ensure_ascii=False)[:500])
        skin_url = val.get("textures", {}).get("SKIN", {}).get("url")
        print("skin_url:", skin_url)
        # save full profile json for mannequin
out = os.path.join(r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE", "PROJECTS", "PhongNpc", "src", "main", "resources", "npc_profile.json")
os.makedirs(os.path.dirname(out), exist_ok=True)
json.dump(d, open(out, "w", encoding="utf-8"), ensure_ascii=False, indent=1)
print("saved profile", out)
if skin_url:
    png = urllib.request.urlopen(urllib.request.Request(skin_url, headers={"User-Agent":"TNTD/1.0"}), timeout=20).read()
    sp = os.path.join(r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE", "PROJECTS", "PhongNpc", "src", "main", "resources", "A_PhongVN_skin.png")
    open(sp, "wb").write(png)
    print("skin png", sp, len(png))
