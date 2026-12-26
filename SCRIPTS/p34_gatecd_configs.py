#!/usr/bin/env python3
"""p34_gatecd_configs.py — Gate D: áp cấu hình staging cho:
- PhongWorld/config.yml (có thể thêm BQ package tntd_hoi1? không cần — PhongWorld tự đọc BQ qua reflection)
- PhongBoss/config.yml (arena y=152 trên 5 đảo, model-id BetterModel, mythic-id, telegraph)
- MythicMobs mobs (thêm Model Mechanic của BetterModel cho 5 boss)
- AuraSkills messages_vi.yml (sửa nốt vài chuỗi tiếng Anh)
- SuperEnchants/config.yml (prefix sạch, tắt update/Villager? giữ)
- BQ config (click event etc. giữ)
- PhongNpc/config.yml (giữ nguyên, chỉ sửa action 'sukien' không cần)
"""
import os, re

ROOT = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
S = os.path.join(ROOT, "STAGING", "P27_TEST_READY", "plugins")


def read(p):
    with open(p, encoding="utf-8") as f:
        return f.read()


def write(p, t):
    with open(p, "w", encoding="utf-8", newline="\n") as f:
        f.write(t)


def patch_boss_config():
    p = os.path.join(S, "PhongBoss", "config.yml")
    t = read(p)
    repl = {
        "HonTheMaVuong": ("world,-600,152,-600", "tntd_boss_honthe_mavuong"),
        "DaLong": ("world,600,152,-600", "tntd_boss_dalong"),
        "HacBachVoThuong": ("world,-600,152,600", "tntd_boss_hacbach_vothuong"),
        "CuLinhThan": ("world,600,152,600", "tntd_boss_culinhthan"),
        "DaiBangKimSiDieu": ("world,0,152,-1400", "tntd_boss_daibang_kimsidieu"),
    }
    lines = t.splitlines()
    out = []
    cur = None
    for ln in lines:
        m = re.match(r"^  ([A-Za-z]+):\s*$", ln)
        if m and m.group(1) in repl:
            cur = m.group(1)
        if cur and ln.strip().startswith("arena:"):
            ln = f'    arena: "{repl[cur][0]}"'
        out.append(ln)
        if cur and ln.strip().startswith("color:"):
            out.append(f'    mythic-id: "{cur}_Boss"')
            out.append(f'    model-id: "{repl[cur][1]}"')
            out.append('    telegraph-percent: 0.12')
            out.append('    telegraph-radius: 5.0')
            out.append('    telegraph-interval-sec: 12')
            cur = None
    write(p, "\n".join(out) + "\n")
    print("patch_boss_config OK")


def patch_mythic_bosses():
    p = os.path.join(S, "MythicMobs", "mobs", "tntd_bosses_staging.yml")
    t = read(p)
    pairs = {
        "HonTheMaVuong_Boss": "tntd_boss_honthe_mavuong",
        "DaLong_Boss": "tntd_boss_dalong",
        "HacBachVoThuong_Boss": "tntd_boss_hacbach_vothuong",
        "CuLinhThan_Boss": "tntd_boss_culinhthan",
        "DaiBangKimSiDieu_Boss": "tntd_boss_daibang_kimsidieu",
    }
    lines = t.splitlines()
    out = []
    cur = None
    for ln in lines:
        m = re.match(r"^([A-Za-z0-9_]+):\s*$", ln)
        if m and m.group(1) in pairs:
            cur = m.group(1)
        out.append(ln)
        if cur and ln.strip().startswith("Skills:"):
            out.append(f"    - model{{m={pairs[cur]}}} @self ~onSpawn")
            out.append(f"    - model{{m={pairs[cur]}}} @self ~onTimer:600")
            cur = None
    write(p, "\n".join(out) + "\n")
    print("patch_mythic_bosses OK")


def patch_aura_vi():
    p = os.path.join(S, "AuraSkills", "messages", "messages_vi.yml")
    t = read(p)
    reps = {
        'one_stat_entry: "  <white>{name} - {color}{stat} <white>Level <gold>{value}"':
            'one_stat_entry: "  <white>{name} - {color}{stat} <white>Cấp <gold>{value}"',
        'cooldown_reset: "<gray>Cooldown for <aqua>{ability} <gray>has been reset for player <gold>{player}"':
            'cooldown_reset: "<gray>Đã đặt lại hồi chiêu <aqua>{ability} <gray>cho <gold>{player}"',
        'unknown_mana_ability: "<yellow>Unknown mana ability!"':
            'unknown_mana_ability: "<yellow>Không tìm thấy kỹ năng nội lực này!"',
        'mana: Mana': 'mana: Nội lực',
        'xp: XP': 'xp: Tu vi',
    }
    n = 0
    for k, v in reps.items():
        if k in t:
            t = t.replace(k, v); n += 1
    # Thay các chuỗi "XP" đơn lẻ còn lại trong nhãn tiếng Việt (không đổi placeholder {xp} hay key)
    lines = []
    for ln in t.splitlines():
        if ln.lstrip().startswith("#") or ":" not in ln:
            lines.append(ln); continue
        key, _, val = ln.partition(":")
        if " XP" in val and not key.strip().startswith("xp"):
            val = val.replace(" XP", " Tu vi")
        elif "XP " in val and "Tu vi" not in val and "exp" not in key.lower() and "@" not in val[:4]:
            # chỉ các dòng mô tả hiển thị
            if any(w in val for w in ("Nhận thêm", "thưởng", "Cấp")):
                val = val.replace("XP ", "Tu vi ")
        lines.append(key + ":" + val)
    write(p, "\n".join(lines) + "\n")
    print("patch_aura_vi OK replacements", n)


def patch_superenchants_prefix():
    p = os.path.join(S, "SuperEnchants", "config.yml")
    t = read(p)
    old = 'prefix: "<#E8C15ASuperEnchants <dark_gray>»</dark_gray> "'
    new = 'prefix: "<#E8C15APhù Chú <dark_gray>»</dark_gray> "'
    if old in t:
        t = t.replace(old, new)
    write(p, t)
    print("patch_superenchants_prefix OK")


def patch_bq_vi_extra():
    p = os.path.join(S, "BetonQuest", "lang", "vi-VN.yml")
    t = read(p)
    t = t.replace("conversation_nothing_to_start: '@[legacy]&e====&b{npc}&b has nothing to say!&e===='",
                  "conversation_nothing_to_start: '@[legacy]&e====&b{npc}&b không có gì để nói!&e===='")
    t = t.replace("inventory_full_backpack: '@[legacy]&e*&bTúi đồ của bạn đã đầy! The item was moved\n  to your backpack.&e*'",
                  "inventory_full_backpack: '@[legacy]&e*&bTúi đồ đã đầy! Vật phẩm được chuyển vào ba lô.&e*'")
    t = t.replace("inventory_full_drop: '@[legacy]&e*&bTúi đồ của bạn đã đầy! The item was dropped on\n  the ground.&e*'",
                  "inventory_full_drop: '@[legacy]&e*&bTúi đồ đã đầy! Vật phẩm đã rơi dưới đất.&e*'")
    t = t.replace("point_set: '@[legacy]&2Your points {category} are set to {amount}'",
                  "point_set: '@[legacy]&2Điểm {category} của bạn được đặt thành {amount}'")
    write(p, t)
    print("patch_bq_vi_extra OK")


def patch_phongbot_faq():
    p = os.path.join(S, "PhongBot", "config.yml")
    if not os.path.exists(p):
        return
    t = read(p)
    t = t.replace('keys: ["chieu", "ky nang", "skill", "combo"]',
                  'keys: ["chieu", "ky nang", "skill", "combo", "vfx"]')
    t = t.replace('answer: "Dùng /skills xem 4 chiêu; bấm chuột theo combo P-P-P / P-T-P / P-T-T / P-P-T (1,5s) khi bật Shift+F, hoặc gõ /cast <1-4>."',
                  'answer: "Cầm vũ khí tướng và bấm combo R-R-R / R-L-R / R-L-L / R-R-L (Chuột phải/trái, cửa sổ 1.5s) để tung chiêu — không cần lệnh. Xem chi tiết tại /skills hoặc /hero; bật phím 1-4 trong /settings nếu muốn."')
    write(p, t)
    print("patch_phongbot_faq OK")


def patch_plugin_yml_softdepend():
    # PhongWorld softdepend thêm BetonQuest để gọi API khi có
    p = os.path.join(ROOT, "PROJECTS", "PhongWorld", "src", "main", "resources", "plugin.yml")
    t = read(p)
    if "BetonQuest" not in t:
        t = t.replace("softdepend: [WorldGuard, WorldEdit, Essentials, Quests, PhongEconomy, PhongCraft]",
                      "softdepend: [WorldGuard, WorldEdit, Essentials, BetonQuest, PhongEconomy, PhongCraft]")
        write(p, t)
    # PhongSkills softdepend thêm PlaceholderAPI (đã có) + MythicMobs (đã có)
    print("patch_plugin_yml OK")


if __name__ == "__main__":
    patch_boss_config()
    patch_mythic_bosses()
    patch_aura_vi()
    patch_superenchants_prefix()
    patch_bq_vi_extra()
    patch_phongbot_faq()
    patch_plugin_yml_softdepend()
