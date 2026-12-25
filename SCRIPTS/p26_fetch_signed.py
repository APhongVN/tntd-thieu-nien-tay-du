import urllib.request, json, base64, os
uuid = "8e1e5cb211584193858b7adfaf7a7837"
for u in [f"https://sessionserver.mojang.com/session/minecraft/profile/{uuid}?unsigned=false"]:
    req = urllib.request.Request(u, headers={"User-Agent":"TNTD/1.0"})
    d = json.loads(urllib.request.urlopen(req, timeout=15).read())
    for p in d.get("properties", []):
        print("prop", p.get("name"), "sig_len", len(p.get("signature") or ""), "val_len", len(p.get("value") or ""))
    out = os.path.join(r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE", "PROJECTS", "PhongNpc", "src", "main", "resources", "npc_profile.json")
    json.dump(d, open(out, "w", encoding="utf-8"), ensure_ascii=False, indent=1)
    print("saved signed profile", out)
