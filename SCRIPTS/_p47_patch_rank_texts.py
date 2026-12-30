# -*- coding: utf-8 -*-
import re
from pathlib import Path
root = Path(r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE")

def sub(path, pairs):
    p = root / path
    t = p.read_text(encoding="utf-8")
    for a, b in pairs:
        if a not in t:
            print("MISS", path, a[:70])
        t = t.replace(a, b)
    p.write_text(t, encoding="utf-8")

# messages_vi.yml prefix in jar source (use single quotes or unicode-safe)
p = root / "PROJECTS/PhongCore/core/src/main/resources/messages_vi.yml"
lines = p.read_text(encoding="utf-8").splitlines()
for i, l in enumerate(lines):
    if l.startswith("prefix:"):
        lines[i] = 'prefix: "\\u00A7a[\\u00A7bTNTD\\u00A7a] \\u00A7f"'
p.write_text("\n".join(lines) + "\n", encoding="utf-8")
print("jar messages prefix updated")

# ---- external messages_vi.yml in P38 ----
p = root / "STAGING/P38_SMOKE_TEST/plugins/PhongCore/messages_vi.yml"
lines = p.read_text(encoding="utf-8").splitlines()
for i, l in enumerate(lines):
    if l.startswith("prefix:"):
        lines[i] = 'prefix: "\u00a7a[\u00a7bTNTD\u00a7a] \u00a7f"'
    if "Bậc {rank}/9" in l:
        lines[i] = l.replace("/9", "/15")
p.write_text("\n".join(lines) + "\n", encoding="utf-8")
print("external messages_vi.yml updated")

# ---- ProfileGui ----
sub("PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/gui/ProfileGui.java", [
    ('plugin.rankName(rank) + " " + stage + "/9"', 'plugin.rankName(rank) + " " + stage + "/9"'),
    ('" §8(§eBậc " + rank + "/9§8 · §eTầng " + stage + "/9§8)"', '" §8(§eBậc " + rank + "/15§8 · §eTầng " + stage + "/9§8)"'),
    ('" §8(Bậc §e" + rank + "/9§8 · Bước §e" + step + "/81§8)"', '" §8(Bậc §e" + rank + "/15§8 · Bước §e" + step + "/135§8)"'),
])
# ---- CoreMenu ----
sub("PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/CoreMenu.java", [
    ('"§8(§e" + plugin.stageOf(p) + "/9§8)"', '"§8(§e" + plugin.rankOf(p) + "/15 · Tầng " + plugin.stageOf(p) + "/9§8)"'),
])
# ---- HelpGui ----
sub("PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/gui/HelpGui.java", [
    ('"Tu vi 9 bậc × 9 tầng, đột phá, cường hóa +0..+12"', '"Tu vi 15 bậc × 9 tầng, đột phá, cường hóa +0..+12"'),
    ('"§f• Tu vi §e9 bậc × 9 tầng = 81 bước§f: săn quái, làm nhiệm vụ, boss để nhận XP.\\n"', '"§f• Tu vi §e15 bậc × 9 tầng = 135 bước§f: săn quái, làm nhiệm vụ, boss để nhận XP.\\n"'),
    ('"§f• Thứ tự cảnh giới cao: §dHóa Thần §f(mở §e/fly§f, 5 kho) → §cHuyết Cảnh §f(mở §e/heal, /feed§f, 10 kho) → §bTiên Cảnh §f→ §6Thần Cảnh§f.\\n"',
     '"§f• Cảnh giới: Phàm Nhân → Thần Du §f(mở §e/fly§f, 7 kho) → Nhập Thánh §f(mở §e/heal§f) → Thánh Vương §f(mở §e/feed§f) → Đế Tôn §f(mở §e/repair§f) → Khai Thiên §f(mở §e/buff§f) → Sáng Thế.\\n"'),
    ('"§f• Cảnh giới tu tiên xem tại §e/rank §f(Phàm Nhân → Thần Cảnh).\\n"', '"§f• Cảnh giới tu tiên xem tại §e/rank §f(15 bậc: Phàm Nhân → Sáng Thế).\\n"'),
    ('"§fHỏi: Khi nào được dùng /fly? → Từ cảnh giới §dHóa Thần §f(6/9) trở lên.\\n"', '"§fHỏi: Khi nào được dùng /fly? → Từ cảnh giới §bThần Du §f(bậc 6/15) trở lên.\\n"'),
])
print("core gui 15-rank text updated")

# ---- PhongRpgPlugin ----
sub("PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/PhongRpgPlugin.java", [
    ('+ " " + pr.stage + "/9 §8(" + pr.totalXp + " XP)"', '+ " " + pr.stage + "/9 §8(" + pr.totalXp + " XP)"'),
    ('+ "/9 · Tầng " + pr.stage + "/9 · Bước " + pr.step() + "/81)"', '+ "/15 · Tầng " + pr.stage + "/9 · Bước " + pr.step() + "/135)"'),
])
# ---- SkillGui ----
sub("PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/SkillGui.java", [
    ('"§fCảnh giới: §d" + HeroCatalog.rankName(rank) + " §8(bậc §e" + rank + "/9§8)"', '"§fCảnh giới: §d" + HeroCatalog.rankName(rank) + " §8(bậc §e" + rank + "/15§8)"'),
])
# ---- RpgGui ----
sub("PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/RpgGui.java", [
    ('"§6Cảnh giới: §f" + HeroCatalog.rankName(pr.rank) + " §8· §e" + pr.rank + "/9"', '"§6Cảnh giới: §f" + HeroCatalog.rankName(pr.rank) + " §8· §e" + pr.rank + "/15"'),
    ('LoreComposer.kv("Bước", pr.step() + "/81", "§f", "§b")', 'LoreComposer.kv("Bước", pr.step() + "/135", "§f", "§b")'),
    ('LoreComposer.progressBar(pr.step(), 81, 10, "§a", "§8")', 'LoreComposer.progressBar(pr.step(), 135, 10, "§a", "§8")'),
])
# ---- RealmService / WorldHubGui ----
sub("PROJECTS/PhongWorld/src/main/java/vn/tntd/world/WorldHubGui.java", [
    ('vn.tntd.rpg.HeroCatalog.rankName(rank) + " (" + rank + "/9)"', 'vn.tntd.rpg.HeroCatalog.rankName(rank) + " (" + rank + "/15)"'),
    ('case "hoaquason": return "Bậc 1 – 3";', 'case "hoaquason": return "Bậc 1+ (mở từ Phàm Nhân)";'),
    ('case "longcung": return "Bậc 3 – 5";', 'case "longcung": return "Bậc 6+ (Thần Du)";'),
    ('case "diaphu": return "Bậc 5 – 7";', 'case "diaphu": return "Bậc 11+ (Đạo Nguyên)";'),
    ('case "thiendinh": return "Bậc 7 – 9";', 'case "thiendinh": return "Bậc 13+ (Khai Thiên)";'),
    ('case "taythien": return "Bậc 9 (Thần Cảnh)";', 'case "taythien": return "Bậc 15 (Sáng Thế)";'),
])
print("rpg/world 15-rank text updated")
