# -*- coding: utf-8 -*-
"""Đồng bộ cấu hình PhongCore, TAB, BlueMap, Multiverse cho P38_SMOKE_TEST và P27_TEST_READY."""
import os
import re

BASES = [
    r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE\STAGING\P38_SMOKE_TEST",
    r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE\STAGING\P27_TEST_READY",
]

TAB_HEADER_NEW = """header-footer:
  enabled: true
  designs:
    default:
      header:
        - ""
        - "&6✦ &aTHIẾU NIÊN TÂY DU &6✦"
        - "&7Người chơi: &a%online% &8| &7Ping: &b%ping%ms &8| &7TPS: &a%tps%"
        - ""
      footer:
        - ""
        - "&eChúc đạo hữu chơi game vui vẻ!"
        - ""
"""

GROUPS_YML = """owner:
  tabprefix: "<font:tntd:tntd_rank_badges>\uE100</font> <gray>[<yellow>%tntd_bac_ten%</yellow>] <white>"
  tagprefix: "<font:tntd:tntd_rank_badges>\uE100</font> <white>"
  customtabname: "%player%"
  tabsuffix: ""
  tagsuffix: ""
admin:
  tabprefix: "<font:tntd:tntd_rank_badges>\uE101</font> <gray>[<gold>%tntd_bac_ten%</gold>] <white>"
  tagprefix: "<font:tntd:tntd_rank_badges>\uE101</font> <white>"
  customtabname: "%player%"
  tabsuffix: ""
  tagsuffix: ""
moderator:
  tabprefix: "<font:tntd:tntd_rank_badges>\uE102</font> <gray>[<aqua>%tntd_bac_ten%</aqua>] <white>"
  tagprefix: "<font:tntd:tntd_rank_badges>\uE102</font> <white>"
  customtabname: "%player%"
  tabsuffix: ""
  tagsuffix: ""
helper:
  tabprefix: "<font:tntd:tntd_rank_badges>\uE103</font> <gray>[<green>%tntd_bac_ten%</green>] <white>"
  tagprefix: "<font:tntd:tntd_rank_badges>\uE103</font> <white>"
  customtabname: "%player%"
  tabsuffix: ""
  tagsuffix: ""
player:
  tabprefix: "<font:tntd:tntd_rank_badges>\uE104</font> <gray>[<aqua>%tntd_bac_ten%</aqua>] <white>"
  tagprefix: "<font:tntd:tntd_rank_badges>\uE104</font> <white>"
  customtabname: "%player%"
  tabsuffix: ""
  tagsuffix: ""
default:
  tabprefix: "<font:tntd:tntd_rank_badges>\uE105</font> <gray>[<white>%tntd_bac_ten%</white>] <white>"
  tagprefix: "<font:tntd:tntd_rank_badges>\uE105</font> <white>"
  customtabname: "%player%"
  tabsuffix: ""
  tagsuffix: ""
_DEFAULT_:
  tabprefix: "<font:tntd:tntd_rank_badges>\uE105</font> <gray>[<white>%tntd_bac_ten%</white>] <white>"
  tagprefix: "<font:tntd:tntd_rank_badges>\uE105</font> <white>"
  customtabname: "%player%"
  tabsuffix: ""
  tagsuffix: ""
"""

BM_NAMES = {
    "world_hub.conf": "Đại Sảnh Tây Du",
    "world.conf": "Ngũ Cõi Tây Du",
    "world_nether.conf": "U Minh Địa Phủ",
    "world_the_end.conf": "Hỗn Độn Thiên Vực",
}

MV_ALIASES = {
    "minecraft:world_hub": "Đại Sảnh Tây Du",
    "minecraft:overworld": "Ngũ Cõi Tây Du",
    "minecraft:the_nether": "U Minh Địa Phủ",
    "minecraft:the_end": "Hỗn Độn Thiên Vực",
}


def main():
    tab_re = re.compile(r"header-footer:.*?(?=\ntablist-name-formatting:)", re.S)
    for b in BASES:
        tag = os.path.basename(b)
        pc = os.path.join(b, "plugins", "PhongCore", "config.yml")
        if os.path.isfile(pc):
            t = open(pc, "r", encoding="utf-8").read()
            t = re.sub(r'  title: "Thiếu Niên Tây Du"', '  title: "✦ TÂY DU ✦"', t)
            t = re.sub(r'  max-lines: \d+', '  max-lines: 8', t)
            t = re.sub(r'  title: "✦ Thiếu Niên Tây Du ✦"', '  title: "Tây Du"', t)
            open(pc, "w", encoding="utf-8", newline="\n").write(t)
            print(tag, "PhongCore config OK")

        tc = os.path.join(b, "plugins", "TAB", "config.yml")
        if os.path.isfile(tc):
            t = open(tc, "r", encoding="utf-8").read()
            t = tab_re.sub(TAB_HEADER_NEW, t)
            t = t.replace("GROUPS:owner,admin,mod,helper,builder,vip,default", "GROUPS:owner,admin,moderator,helper,player,default")
            t = t.replace('fancy-value: "&7Ping &f%ping%ms"', 'fancy-value: "&7Ping: &a%ping%ms"')
            # Đổi scoreboard fallback cũ trong TAB nếu có
            open(tc, "w", encoding="utf-8", newline="\n").write(t)
            open(os.path.join(b, "plugins", "TAB", "groups.yml"), "w", encoding="utf-8", newline="\n").write(GROUPS_YML)
            print(tag, "TAB OK")

        for fn, name in BM_NAMES.items():
            mp = os.path.join(b, "plugins", "BlueMap", "maps", fn)
            if os.path.isfile(mp):
                t = open(mp, "r", encoding="utf-8").read()
                t = re.sub(r"^name: .*$", f'name: "{name}"', t, flags=re.M)
                open(mp, "w", encoding="utf-8", newline="\n").write(t)
                print(tag, "BlueMap", fn, "->", name)

        mv = os.path.join(b, "plugins", "Multiverse-Core", "worlds.yml")
        if os.path.isfile(mv):
            lines = open(mv, "r", encoding="utf-8").read().splitlines()
            cur = None
            out = []
            for ln in lines:
                if not ln.startswith(" ") and ln.endswith(":"):
                    cur = ln[:-1]
                if cur in MV_ALIASES and ln.startswith("  alias:"):
                    out.append(f'  alias: "{MV_ALIASES[cur]}"')
                else:
                    out.append(ln)
            open(mv, "w", encoding="utf-8", newline="\n").write("\n".join(out) + "\n")
            print(tag, "Multiverse aliases OK")


if __name__ == "__main__":
    main()
