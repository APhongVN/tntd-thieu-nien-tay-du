import urllib.request, json
for slug in ["aios-extra-structures", "panda-temple", "more-chinese-structures"]:
    req = urllib.request.Request(f"https://api.modrinth.com/v2/project/{slug}/version", headers={"User-Agent":"TNTD-local-check/1.0"})
    vers = json.loads(urllib.request.urlopen(req, timeout=15).read())
    print("==", slug)
    for v in vers[:8]:
        print(" ", v.get("id"), v.get("version_number"), v.get("game_versions"), v.get("loaders"))
        for f in v.get("files", []):
            print("    file:", f.get("filename"), f.get("size"), f.get("url"))
