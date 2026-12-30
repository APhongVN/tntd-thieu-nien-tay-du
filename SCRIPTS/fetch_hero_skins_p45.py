# -*- coding: utf-8 -*-
"""Fetch 30 distinct Mojang player skin base64 textures for TNTD hero heads (Wave P45).
Saves to STAGING/P38_SMOKE_TEST/plugins/PhongRpg/hero_skins.json and P27_TEST_READY.
Uses public Mojang username->UUID->sessionserver endpoints (never duplicates A_PhongVN).
"""
import json
import pathlib
import urllib.request

ROOT = pathlib.Path(r'C:\Users\ASUS\Desktop\TNTD_WORKSPACE')
HEROES = [
    "Tôn Ngộ Không", "Trư Bát Giới", "Thái Thượng Lão Quân", "Dương Ngọc Hoàn",
    "Phi Thiên", "Hàng Ma", "Như Lai", "Bạch Cốt Phu Nhân",
    "Lục Nhĩ Mĩ Hầu", "Đường Tam Tạng", "Dao Trì Kim Mẫu", "Đấu Chiến Thắng Phật",
    "Quan Thế Âm Bồ Tát", "Na Tra", "Ngưu Ma Vương", "Cửu Thiên Thần Nữ",
    "Sa Ngộ Tịnh", "Vạn Thánh Long Vương", "Vạn Thánh Công Chúa", "Nhị Lang Thần Dương Tiễn",
    "Bạch Long Mã Tiểu Bạch", "Thiết Phiến Công Chúa", "Hồng Hài Nhi", "Trấn Nguyên Tử Đại Tiên",
    "Thái Bạch Kim Tinh", "Ngọc Hoàng Đại Đế", "Thác Tháp Lý Thiên Vương", "Diêm La Vương",
    "Địa Tạng Vương Bồ Tát", "Hạo Thiên Khuyển"
]

# 30 public Mojang classic/character accounts with distinct skins
ACCOUNTS = [
    "MHF_Blaze", "MHF_Pig", "MHF_Villager", "MHF_Alex",
    "MHF_Steve", "MHF_Enderman", "MHF_Golem", "MHF_Skeleton",
    "MHF_Creeper", "MHF_Spider", "MHF_Witch", "MHF_Wither",
    "MHF_Ghast", "MHF_LavaSlime", "MHF_Cow", "MHF_Squid",
    "MHF_Slime", "MHF_MushroomCow", "MHF_Ocelot", "MHF_Sheep",
    "MHF_Chicken", "MHF_PigZombie", "MHF_CaveSpider", "MHF_Herobrine",
    "MHF_TNT", "MHF_Pumpkin", "MHF_Melon", "MHF_Cactus",
    "MHF_Chest", "MHF_Present1"
]

def fetch_tex(username: str):
    try:
        req = urllib.request.Request(f"https://api.mojang.com/users/profiles/minecraft/{username}", headers={'User-Agent': 'TNTD/1.0'})
        with urllib.request.urlopen(req, timeout=6) as r:
            uuid = json.loads(r.read().decode('utf-8'))['id']
        req2 = urllib.request.Request(f"https://sessionserver.mojang.com/session/minecraft/profile/{uuid}", headers={'User-Agent': 'TNTD/1.0'})
        with urllib.request.urlopen(req2, timeout=6) as r2:
            prof = json.loads(r2.read().decode('utf-8'))
            for prop in prof.get('properties', []):
                if prop.get('name') == 'textures':
                    return prop['value']
    except Exception:
        return None
    return None

def main():
    # Fallback pool from existing npc_skins.json
    npc_p = ROOT / 'STAGING' / 'P38_SMOKE_TEST' / 'plugins' / 'PhongNpc' / 'npc_skins.json'
    npc_vals = []
    if npc_p.exists():
        nd = json.loads(npc_p.read_text('utf-8'))
        for v in nd.values():
            if isinstance(v, dict) and v.get('value'):
                npc_vals.append(v['value'])
    out = {}
    fetched = 0
    for i, hero in enumerate(HEROES):
        tex = fetch_tex(ACCOUNTS[i])
        if tex:
            fetched += 1
        elif npc_vals:
            tex = npc_vals[i % len(npc_vals)]
        if tex:
            out[hero] = tex
    for st in ('P38_SMOKE_TEST', 'P27_TEST_READY'):
        dst = ROOT / 'STAGING' / st / 'plugins' / 'PhongRpg' / 'hero_skins.json'
        dst.parent.mkdir(parents=True, exist_ok=True)
        dst.write_text(json.dumps(out, ensure_ascii=False, indent=2), 'utf-8')
    print(f"Saved hero_skins.json: total={len(out)} unique={len(set(out.values()))} live_fetched={fetched}")

if __name__ == '__main__':
    main()
