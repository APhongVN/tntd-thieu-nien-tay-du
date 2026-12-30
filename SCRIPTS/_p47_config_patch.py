# -*- coding: utf-8 -*-
from pathlib import Path
root = Path(r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE")

# ---------------- EssentialsX: disable /nick, /nickname so only PhongCore admin /nick works ----------------
ess = root / "STAGING/P38_SMOKE_TEST/plugins/Essentials/config.yml"
t = ess.read_text(encoding="utf-8", errors="ignore")
if "disabled-commands:" in t:
    lines = t.splitlines()
    out = []
    i = 0
    while i < len(lines):
        l = lines[i]
        out.append(l)
        if l.strip().startswith("disabled-commands:"):
            # skip existing list items under disabled-commands until next top-level key or comment of same level
            j = i + 1
            items = []
            while j < len(lines):
                s = lines[j]
                if s.startswith("  - ") or s.startswith("- "):
                    items.append(s); j += 1
                elif s.strip().startswith("#"):
                    out.append(s); j += 1
                else:
                    break
            for need in ("nick", "nickname", "enick", "enickname"):
                entry = f"  - {need}"
                if not any(x.strip() == f"- {need}" for x in items):
                    out.append(entry)
            out.extend(items)
            i = j
            continue
        i += 1
    ess.write_text("\n".join(out) + "\n", encoding="utf-8")
    print("essentials disabled-commands updated")

# copy Essentials disabled commands to P27
p27 = root / "STAGING/P27_TEST_READY/plugins/Essentials/config.yml"
if p27.exists() and ess.exists():
    p27.write_text(ess.read_text(encoding="utf-8"), encoding="utf-8")
    print("P27 essentials synced")

# ---------------- MiniMOTD config (P38 + P27) ----------------
motd = root / "STAGING/P38_SMOKE_TEST/plugins/MiniMOTD/main.conf"
mtxt = r'''# MiniMOTD Main Configuration (P47)
motds=[
    {
        line1="<color:#FACC15>✦</color> <b><color:#FDE68A>ᴛʜɪếᴜ ɴɪêɴ ᴛâʏ ᴅᴜ</color></b> <color:#FACC15>✦</color> <dark_gray>[<white>1.8.x - 1.21.11</white>]</dark_gray> <dark_gray>-</dark_gray> <color:#34D399><online_players></color><gray>/</gray><color:#34D399><max_players></color>"
        line2="<color:#4ADE80>ʀᴘɢ</color> <dark_gray>•</dark_gray> <color:#38BDF8><b>ꜱᴜʀᴠɪᴠᴀʟ</b></color> <dark_gray>•</dark_gray> <color:#C084FC>ᴅᴇxᴘʟᴏʀᴇ</color> <dark_gray>┃</dark_gray> <white>ᴀᴅᴍɪɴ:</white> <color:#FACC15>ᴀ_ᴘʜᴏɴɢᴠɴ</color>"
        icon=tntd
    },
    {
        line1="<color:#FACC15>✦</color> <b><color:#FDE68A>ᴛʜɪếᴜ ɴɪêɴ ᴛâʏ ᴅᴜ</color></b> <color:#FACC15>✦</color> <dark_gray>[<white>1.8.x - 1.21.11</white>]</dark_gray> <dark_gray>-</dark_gray> <color:#34D399><online_players></color><gray>/</gray><color:#34D399><max_players></color>"
        line2="<color:#4ADE80>ʀᴘɢ</color> <dark_gray>•</dark_gray> <color:#38BDF8><b>ꜱᴜʀᴠɪᴠᴀʟ</b></color> <dark_gray>•</dark_gray> <color:#C084FC>ᴅᴇxᴘʟᴏʀᴇ</color> <dark_gray>┃</dark_gray> <white>ᴀᴅᴍɪɴ:</white> <color:#FACC15>ᴀ_ᴘʜᴏɴɢᴠɴ</color>"
        icon=tntd
    }
]
motd-enabled=true
icon-enabled=true
player-count-settings {
    max-players-enabled=true
    max-players=69
    disable-player-list-hover=false
    hide-player-count=false
    fake-players {
        fake-players-enabled=false
        fake-players="25%"
    }
    just-x-more-settings {
        just-x-more-enabled=false
        x-value=3
    }
    allow-exceeding-maximum=false
    servers=[]
}
'''
motd.write_text(mtxt, encoding="utf-8")
p27motd = root / "STAGING/P27_TEST_READY/plugins/MiniMOTD/main.conf"
if p27motd.parent.exists():
    p27motd.write_text(mtxt, encoding="utf-8")
print("MOTD updated")

# ---------------- TAB groups: full Vietnamese realm badge + no duplicate + only ADMIN/HELPER special icons ----------------
tab = root / "STAGING/P38_SMOKE_TEST/plugins/TAB/groups.yml"
groups = '''owner:
  tabprefix: "<font:tntd:tntd_rank_badges>\\uE101</font> <white>"
  tagprefix: "<font:tntd:tntd_rank_badges>\\uE101</font> <white>"
  customtabname: "%player%"
  tabsuffix: ""
  tagsuffix: ""
admin:
  tabprefix: "<font:tntd:tntd_rank_badges>\\uE101</font> <white>"
  tagprefix: "<font:tntd:tntd_rank_badges>\\uE101</font> <white>"
  customtabname: "%player%"
  tabsuffix: ""
  tagsuffix: ""
moderator:
  tabprefix: "<font:tntd:tntd_rank_badges>\\uE103</font> <white>"
  tagprefix: "<font:tntd:tntd_rank_badges>\\uE103</font> <white>"
  customtabname: "%player%"
  tabsuffix: ""
  tagsuffix: ""
helper:
  tabprefix: "<font:tntd:tntd_rank_badges>\\uE103</font> <white>"
  tagprefix: "<font:tntd:tntd_rank_badges>\\uE103</font> <white>"
  customtabname: "%player%"
  tabsuffix: ""
  tagsuffix: ""
player:
  tabprefix: "%tntd_bac_ten% <white>"
  tagprefix: "%tntd_bac_ten% <white>"
  customtabname: "%player%"
  tabsuffix: ""
  tagsuffix: ""
default:
  tabprefix: "%tntd_bac_ten% <white>"
  tagprefix: "%tntd_bac_ten% <white>"
  customtabname: "%player%"
  tabsuffix: ""
  tagsuffix: ""
_DEFAULT_:
  tabprefix: "%tntd_bac_ten% <white>"
  tagprefix: "%tntd_bac_ten% <white>"
  customtabname: "%player%"
  tabsuffix: ""
  tagsuffix: ""
'''
# Use explicit unicode escape in YAML via double quotes is tricky; write plain backslash-u inside double quotes is valid? TAB parses YAML then replacement; safer literal glyph chars
icon_admin = "\uE101"
icon_helper = "\uE103"
groups = groups.replace("\\uE101", icon_admin).replace("\\uE103", icon_helper)
tab.write_text(groups, encoding="utf-8")
p27tab = root / "STAGING/P27_TEST_READY/plugins/TAB/groups.yml"
if p27tab.parent.exists():
    p27tab.write_text(groups, encoding="utf-8")
print("TAB groups updated")

# ---------------- PhongWorld config: new rank gates (1, 6, 11, 13, 15) ----------------
wcfg = root / "STAGING/P38_SMOKE_TEST/plugins/PhongWorld/config.yml"
wt = wcfg.read_text(encoding="utf-8", errors="ignore")
wt = wt.replace("longcung:\n    display: \"Long Cung\"\n    x: 0\n    z: 0\n    min-rank: 3", "longcung:\n    display: \"Long Cung\"\n    x: 0\n    z: 0\n    min-rank: 6")
wt = wt.replace("diaphu:\n    display: \"Địa Phủ\"\n    x: 0\n    z: 0\n    min-rank: 5", "diaphu:\n    display: \"Địa Phủ\"\n    x: 0\n    z: 0\n    min-rank: 11")
wt = wt.replace("thiendinh:\n    display: \"Thiên Đình\"\n    x: 0\n    z: 0\n    min-rank: 7", "thiendinh:\n    display: \"Thiên Đình\"\n    x: 0\n    z: 0\n    min-rank: 13")
wt = wt.replace("taythien:\n    display: \"Tây Thiên\"\n    x: 0\n    z: 0\n    min-rank: 9", "taythien:\n    display: \"Tây Thiên\"\n    x: 0\n    z: 0\n    min-rank: 15")
wcfg.write_text(wt, encoding="utf-8")
print("PhongWorld config rank gates updated")

# ---------------- ViaVersion/ViaBackwards copy to SERVER_PAPER + RELEASES ----------------
import shutil
for fn in ["ViaVersion-5.13.3-SNAPSHOT.jar", "ViaBackwards-5.13.3-SNAPSHOT.jar"]:
    src = root / "STAGING/P38_SMOKE_TEST/plugins" / fn
    if src.exists():
        for dst in [root / "SERVER_PAPER/plugins" / fn, root / "RELEASES/P28_STAGING_READY" / fn]:
            dst.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy2(src, dst)
        print("copied", fn)
