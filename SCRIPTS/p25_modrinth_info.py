import urllib.request, json, urllib.parse
slugs = ["more-chinese-structures", "sengokujidai", "aios-extra-structures", "panda-temple", "chinese-village", "japanese-temple", "japanese-castle"]
for s in slugs:
    try:
        req = urllib.request.Request(f"https://api.modrinth.com/v2/project/{s}", headers={"User-Agent":"TNTD-local-check/1.0"})
        d = json.loads(urllib.request.urlopen(req, timeout=10).read())
        print("==", s, "|", d.get("title"), "| license:", d.get("license",{}).get("id"), "| downloads:", d.get("downloads"), "| versions:", d.get("versions",[])[-3:])
    except Exception as e:
        print("!!", s, e)
