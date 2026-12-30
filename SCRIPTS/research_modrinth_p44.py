# -*- coding: utf-8 -*-
"""research_modrinth_p44.py — lấy metadata chính thức qua Modrinth API cho 11 pack + datapack + CE."""
import json
import urllib.request

SLUGS = [
    "conquest_",
    "klautos-fantasia",
    "alacrity",
    "fantasy-texture-pack",
    "beaglie-ui-pack",
    "gui-overhaul",
    "guis-hud-and-ui-edition",
    "bhud",
    "fresh-animations",
    "omnis-enchantments",
    "komorebi-japanese-resourcepack",
    "crazyenchantments",
    "more-chinese-structures",
]

out = []
for s in SLUGS:
    rec = {"slug": s}
    try:
        req = urllib.request.Request(
            f"https://api.modrinth.com/v2/project/{s}",
            headers={"User-Agent": "TNTD-Research/1.0"},
        )
        with urllib.request.urlopen(req, timeout=12) as r:
            d = json.loads(r.read().decode("utf-8"))
        rec["title"] = d.get("title")
        rec["type"] = d.get("project_type")
        rec["license"] = d.get("license", {}).get("id")
        rec["license_name"] = d.get("license", {}).get("name")
        rec["license_url"] = d.get("license", {}).get("url")
        rec["versions_tail"] = d.get("game_versions", [])[-5:]
        rec["has_1_21_11"] = "1.21.11" in d.get("game_versions", [])
        rec["downloads"] = d.get("downloads")
        rec["categories"] = d.get("categories")
        rec["client_side"] = d.get("client_side")
        rec["server_side"] = d.get("server_side")
        rec["source_url"] = d.get("source_url")
        # Fetch team members for author names
        try:
            tr = urllib.request.Request(
                f"https://api.modrinth.com/v2/project/{s}/members",
                headers={"User-Agent": "TNTD-Research/1.0"},
            )
            with urllib.request.urlopen(tr, timeout=12) as mr:
                members = json.loads(mr.read().decode("utf-8"))
            rec["authors"] = [m.get("user", {}).get("username") for m in members if m.get("user")]
        except Exception:
            rec["authors"] = []
        # Check dependencies of latest version
        try:
            vr = urllib.request.Request(
                f"https://api.modrinth.com/v2/project/{s}/version",
                headers={"User-Agent": "TNTD-Research/1.0"},
            )
            with urllib.request.urlopen(vr, timeout=12) as vresp:
                vs = json.loads(vresp.read().decode("utf-8"))
            if vs:
                v0 = vs[0]
                rec["latest_ver"] = v0.get("version_number")
                rec["latest_file"] = v0["files"][0]["filename"] if v0.get("files") else ""
                rec["latest_sha1"] = v0["files"][0]["hashes"].get("sha1") if v0.get("files") else ""
                rec["latest_url"] = v0["files"][0]["url"] if v0.get("files") else ""
                rec["latest_game_versions"] = v0.get("game_versions", [])[-5:]
                rec["deps"] = v0.get("dependencies", [])
        except Exception:
            pass
    except Exception as e:
        rec["error"] = str(e)
    out.append(rec)

# Also search Modrinth for MIT/CC0/CC-BY 1.21.11 resource packs (Asian / Chinese / Fantasy / GUI)
mit_packs = []
try:
    q = urllib.parse.quote('asian OR chinese OR oriental OR pagoda OR fantasy') if False else "asian"
    url = 'https://api.modrinth.com/v2/search?query=asian&facets=[["project_type:resourcepack"],["versions:1.21.11"]]&limit=10'
    import urllib.parse
    for term in ["chinese", "oriental", "fantasy", "hud", "vietnamese"]:
        u = f"https://api.modrinth.com/v2/search?query={urllib.parse.quote(term)}&facets={urllib.parse.quote('[[\"project_type:resourcepack\"],[\"versions:1.21.11\"]]')}&limit=8"
        req = urllib.request.Request(u, headers={"User-Agent": "TNTD-Research/1.0"})
        with urllib.request.urlopen(req, timeout=12) as r:
            hits = json.loads(r.read().decode("utf-8")).get("hits", [])
        for h in hits:
            if h.get("license", "") in ("MIT", "CC0-1.0", "CC-BY-4.0", "CC-BY-SA-4.0", "Apache-2.0", "MPL-2.0", "GPL-3.0-only", "LGPL-3.0-only"):
                mit_packs.append({"term": term, "slug": h.get("slug"), "title": h.get("title"), "lic": h.get("license"), "author": h.get("author"), "dl": h.get("downloads")})
except Exception as e:
    mit_packs.append({"err": str(e)})

res = {"projects": out, "permissive_1_21_11": mit_packs}
open(r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE\SCRIPTS\logs\modrinth_research_p44.json", "w", encoding="utf-8").write(json.dumps(res, ensure_ascii=False, indent=2))
for p in out:
    print(f"{p['slug']:32s} | type={str(p.get('type')):12s} | lic={str(p.get('license')):12s} | 1.21.11={str(p.get('has_1_21_11')):5s} | ver={p.get('latest_ver')} | authors={p.get('authors')} | err={p.get('error','')}")
print("=== PERMISSIVE 1.21.11 PACKS ===")
for mp in mit_packs:
    print(mp)
