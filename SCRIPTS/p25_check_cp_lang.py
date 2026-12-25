import urllib.request
for u in ["https://raw.githubusercontent.com/PlayPro/CoreProtect/master/src/main/resources/languages/vi.yml", "https://coreprotect.net/languages/vi.yml", "https://api.github.com/repos/PlayPro/CoreProtect/contents/src/main/resources/languages"]:
    try:
        req = urllib.request.Request(u, headers={"User-Agent":"TNTD/1.0"})
        d = urllib.request.urlopen(req, timeout=10).read()
        print("OK", u, len(d), d[:120])
    except Exception as e:
        print("ERR", u, e)
