# -*- coding: utf-8 -*-
"""Wave P45 config polish + shop expansion + WorldEdit compass fix + MV world aliases
+ overlapping plugin cleanup + pixel-art flag weapons (6 textures/models) + MIT GUI Overhaul check.
"""
import csv
import pathlib
import re
import shutil
import zipfile
from PIL import Image, ImageDraw

ROOT = pathlib.Path(r'C:\Users\ASUS\Desktop\TNTD_WORKSPACE')
P38 = ROOT / 'STAGING' / 'P38_SMOKE_TEST'
P27 = ROOT / 'STAGING' / 'P27_TEST_READY'
PACK = ROOT / 'RESOURCEPACKS' / 'tntd_pack'
LEDGER = ROOT / 'DOCUMENTATION' / 'ASSET_LICENSE_LEDGER.csv'

def fix_worldedit_and_props(srv: pathlib.Path):
    we = srv / 'plugins' / 'WorldEdit' / 'config.yml'
    if we.exists():
        txt = we.read_text('utf-8')
        txt = re.sub(r'(?ms)(navigation-wand:\s*\n\s*item:\s*)[^\r\n]+', r'\1minecraft:air', txt)
        we.write_text(txt, 'utf-8')
        print(f'[{srv.name}] WorldEdit navigation-wand disabled (fixes La Bàn teleport!)')
    sp = srv / 'server.properties'
    if sp.exists():
        txt = sp.read_text('utf-8')
        txt = re.sub(r'(?m)^allow-flight=.*$', 'allow-flight=true', txt)
        sp.write_text(txt, 'utf-8')
        print(f'[{srv.name}] server.properties allow-flight=true')

def fix_economyshopgui(srv: pathlib.Path):
    esg = srv / 'plugins' / 'EconomyShopGUI'
    cfg = esg / 'config.yml'
    if cfg.exists():
        txt = cfg.read_text('utf-8')
        txt = re.sub(
            r'(?ms)(main-menu:.*?fill-item:\s*\n\s*material:\s*)[^\r\n]+(\s*\n\s*name:\s*[^\r\n]+\s*\n\s*enable:\s*)[^\r\n]+',
            r'\1BLACK_STAINED_GLASS_PANE\2true',
            txt,
            count=1
        )
        txt = txt.replace('material: STRUCTURE_VOID', 'material: BLACK_STAINED_GLASS_PANE')
        cfg.write_text(txt, 'utf-8')
        print(f'[{srv.name}] EconomyShopGUI BLACK_STAINED_GLASS_PANE border enabled')

    shops = esg / 'shops'
    catalog = {
        'Blocks.yml': [
            ('STONE', 4, 1), ('COBBLESTONE', 2, 1), ('OAK_LOG', 8, 2), ('SPRUCE_LOG', 8, 2),
            ('BIRCH_LOG', 8, 2), ('DARK_OAK_LOG', 10, 2), ('SAND', 4, 1), ('GRAVEL', 4, 1),
            ('GLASS', 12, 3), ('BRICKS', 16, 4), ('STONE_BRICKS', 8, 2), ('QUARTZ_BLOCK', 28, 7),
            ('OBSIDIAN', 45, 11), ('GLOWSTONE', 24, 6), ('SEA_LANTERN', 32, 8), ('WHITE_WOOL', 10, 2),
            ('TERRACOTTA', 12, 3), ('DEEPSLATE_BRICKS', 10, 2)
        ],
        'Farming.yml': [
            ('WHEAT_SEEDS', 4, 1), ('WHEAT', 8, 2), ('CARROT', 8, 2), ('POTATO', 8, 2),
            ('BEETROOT_SEEDS', 6, 1), ('SUGAR_CANE', 10, 2), ('CACTUS', 12, 3), ('BAMBOO', 6, 1),
            ('PUMPKIN', 14, 3), ('MELON_SLICE', 6, 1), ('COCOA_BEANS', 10, 2), ('NETHER_WART', 25, 6),
            ('BONE_MEAL', 8, 2), ('OAK_SAPLING', 10, 2), ('SWEET_BERRIES', 8, 2), ('KELP', 6, 1)
        ],
        'Food.yml': [
            ('BREAD', 10, 2), ('COOKED_BEEF', 18, 4), ('COOKED_PORKCHOP', 18, 4), ('COOKED_CHICKEN', 14, 3),
            ('COOKED_MUTTON', 16, 4), ('COOKED_COD', 12, 3), ('COOKED_SALMON', 16, 4), ('BAKED_POTATO', 10, 2),
            ('APPLE', 10, 2), ('GOLDEN_APPLE', 250, 60), ('GOLDEN_CARROT', 45, 11), ('PUMPKIN_PIE', 18, 4),
            ('COOKIE', 6, 1), ('HONEY_BOTTLE', 28, 7), ('CAKE', 60, 15)
        ],
        'Mining.yml': [
            ('COAL', 12, 3), ('RAW_IRON', 20, 5), ('IRON_INGOT', 28, 7), ('RAW_COPPER', 10, 2),
            ('COPPER_INGOT', 16, 4), ('RAW_GOLD', 38, 9), ('GOLD_INGOT', 50, 12), ('REDSTONE', 14, 3),
            ('LAPIS_LAZULI', 18, 4), ('QUARTZ', 20, 5), ('AMETHYST_SHARD', 30, 7), ('DIAMOND', 180, 45),
            ('EMERALD', 150, 38), ('NETHERITE_SCRAP', 600, 150), ('TORCH', 4, 1), ('IRON_PICKAXE', 90, 20)
        ],
        'Potions.yml': [
            ('GLASS_BOTTLE', 6, 1), ('BLAZE_POWDER', 45, 11), ('MAGMA_CREAM', 55, 13), ('GHAST_TEAR', 120, 30),
            ('FERMENTED_SPIDER_EYE', 35, 8), ('SPIDER_EYE', 16, 4), ('SLIME_BALL', 30, 7), ('GLOWSTONE_DUST', 18, 4),
            ('SUGAR', 8, 2), ('GUNPOWDER', 24, 6), ('PHANTOM_MEMBRANE', 95, 22), ('ENDER_PEARL', 60, 15),
            ('GOLDEN_CARROT', 45, 11), ('RABBIT_FOOT', 110, 25), ('BREWING_STAND', 140, 35)
        ]
    }
    if shops.exists():
        for fname, items in catalog.items():
            lines = ['pages:', '  page1:', '    items:']
            for idx, (mat, buy, sell) in enumerate(items, 1):
                lines += [
                    f"      '{idx}':",
                    f"        material: {mat}",
                    f"        buy: {buy}",
                    f"        sell: {sell}",
                    "        lore:",
                    "        - '&b[CỬA HÀNG] &fVật phẩm Tây Du'",
                    f"        - '&fGiá mua: &e{buy} LT'",
                    f"        - '&fGiá bán: &a{sell} LT'",
                ]
            (shops / fname).write_text('\n'.join(lines) + '\n', 'utf-8')
        print(f'[{srv.name}] Expanded 5 EconomyShopGUI shops (15-18 items each)')

def fix_multiverse_aliases(srv: pathlib.Path):
    mv = srv / 'plugins' / 'Multiverse-Core' / 'worlds.yml'
    if not mv.exists():
        return
    txt = mv.read_text('utf-8')
    alias_map = {
        'world': 'Khu Sinh Tồn',
        'world_hub': 'Đại Sảnh Tây Du',
        'world_nether': 'U Minh Địa Phủ',
        'world_the_end': 'Hỗn Độn Thiên Vực',
        'world_hoa_qua_son': 'Hoa Quả Sơn',
        'world_long_cung': 'Đông Hải Long Cung',
        'world_dia_phu': 'Địa Phủ',
        'world_thien_dinh': 'Thiên Đình',
        'world_tay_thien': 'Tây Thiên',
    }
    # Replace alias line right after each top-level world block
    out_lines = []
    cur_world = None
    for line in txt.splitlines():
        m = re.match(r'^([a-zA-Z0-9_]+):\s*$', line)
        if m:
            cur_world = m.group(1)
        if cur_world in alias_map and line.startswith('  alias:'):
            out_lines.append(f"  alias: {alias_map[cur_world]}")
            cur_world = None
            continue
        out_lines.append(line)
    mv.write_text('\n'.join(out_lines) + '\n', 'utf-8')
    print(f'[{srv.name}] Multiverse world aliases updated')

def fix_grim_and_phongguard(srv: pathlib.Path):
    gp = srv / 'plugins' / 'PhongGuard' / 'config.yml'
    if gp.exists():
        txt = gp.read_text('utf-8')
        if 'moveMaxPerSec' in txt:
            txt = re.sub(r'(?m)^(\s*moveMaxPerSec:\s*)\d+', r'\g<1>220', txt)
        gp.write_text(txt, 'utf-8')
    # Disable duplicate noisy plugins by moving to BACKUPS/p44_disabled_plugins
    dis = ROOT / 'BACKUPS' / 'p44_disabled_plugins'
    dis.mkdir(parents=True, exist_ok=True)
    for jar_name in ('DeluxeMenus-1.14.1-Release.jar', 'clearlaggg-1.3.0-RELEASE.jar',
                     'LanBroadcasterPaper-2.4.0.jar', 'FancyNpcs-2.13.0+392.jar'):
        src = srv / 'plugins' / jar_name
        if src.exists():
            shutil.move(str(src), str(dis / f'{srv.name}_{jar_name}'))
            print(f'[{srv.name}] Disabled overlapping plugin: {jar_name}')

def generate_flag_weapons():
    tex_dir = PACK / 'assets' / 'tntd' / 'textures' / 'item'
    mdl_dir = PACK / 'assets' / 'tntd' / 'models' / 'item'
    itm_dir = PACK / 'assets' / 'tntd' / 'items'
    for d in (tex_dir, mdl_dir, itm_dir):
        d.mkdir(parents=True, exist_ok=True)

    # 6 distinct banner/flag weapons (cây cờ) for starter + 5 realms
    variants = [
        ('flag_weapon_default', (234, 179, 8), (185, 28, 28), (254, 240, 138)),      # Cờ Tân Hành vàng/đỏ
        ('flag_weapon_hoaquason', (34, 197, 94), (250, 204, 21), (220, 252, 231)),  # Cờ Hoa Quả Sơn
        ('flag_weapon_longcung', (14, 165, 233), (3, 105, 161), (186, 230, 253)),   # Cờ Long Cung
        ('flag_weapon_diaphu', (139, 92, 246), (59, 7, 100), (233, 213, 255)),      # Cờ Địa Phủ
        ('flag_weapon_thiendinh', (250, 204, 21), (249, 115, 22), (254, 249, 195)), # Cờ Thiên Đình
        ('flag_weapon_taythien', (244, 114, 182), (250, 204, 21), (252, 231, 243)), # Cờ Tây Thiên
    ]
    for name, c1, c2, c_hi in variants:
        img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
        dr = ImageDraw.Draw(img)
        # Flag pole (wooden/gold staff)
        for y in range(1, 15):
            dr.point((4, y), fill=(120, 72, 30, 255))
            dr.point((5, y), fill=(168, 112, 48, 255))
        # Finial spearhead at top
        dr.point((4, 0), fill=c_hi + (255,))
        dr.point((5, 0), fill=(255, 255, 255, 255))
        # Flowing flag cloth (waving triangle/pennant with emblem stripe)
        for x in range(6, 15):
            top = 1 + (x > 10)
            bot = 8 - max(0, (x - 9) // 2)
            for y in range(top, bot + 1):
                if y == top or y == bot:
                    col = c2
                elif (x + y) % 4 == 0:
                    col = c_hi
                else:
                    col = c1
                dr.point((x, y), fill=col + (255,))
        # Dark outline
        out_img = img.copy()
        for y in range(16):
            for x in range(16):
                if img.getpixel((x, y))[3] == 0:
                    for dx, dy in ((1,0),(-1,0),(0,1),(0,-1)):
                        nx, ny = x + dx, y + dy
                        if 0 <= nx < 16 and 0 <= ny < 16 and img.getpixel((nx, ny))[3] > 0:
                            out_img.putpixel((x, y), (20, 14, 18, 220))
                            break
        out_img.save(tex_dir / f'{name}.png')
        (mdl_dir / f'{name}.json').write_text(
            f'{{"parent":"minecraft:item/handheld","textures":{{"layer0":"tntd:item/{name}"}}}}\n', 'utf-8')
        (itm_dir / f'{name}.json').write_text(
            f'{{"model":{{"type":"minecraft:model","model":"tntd:item/{name}"}}}}\n', 'utf-8')
    print(f'Generated {len(variants)} pixel-art flag weapon models in tntd_pack')

    # Append to ASSET_LICENSE_LEDGER.csv if not present
    if LEDGER.exists():
        cur = LEDGER.read_text('utf-8')
        with LEDGER.open('a', encoding='utf-8', newline='') as f:
            w = csv.writer(f)
            for name, *_ in variants:
                if name not in cur:
                    w.writerow([f'assets/tntd/textures/item/{name}.png', 'TNTD P45 generated pixel-art', 'CC0/Internal', 'Owned by A_PhongVN'])

def main():
    for srv in (P38, P27):
        if srv.exists():
            fix_worldedit_and_props(srv)
            fix_economyshopgui(srv)
            fix_multiverse_aliases(srv)
            fix_grim_and_phongguard(srv)
    generate_flag_weapons()
    print('DONE apply_p45_configs_and_pack.py')

if __name__ == '__main__':
    main()
