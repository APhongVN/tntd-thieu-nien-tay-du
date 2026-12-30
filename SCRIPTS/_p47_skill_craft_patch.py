# -*- coding: utf-8 -*-
from pathlib import Path
root = Path(r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE")

def patch_file(rel, pairs):
    p = root / rel
    t = p.read_text(encoding="utf-8")
    for a, b in pairs:
        if a not in t:
            print("MISS", rel, a[:60].replace("\n", "\\n"))
        t = t.replace(a, b)
    p.write_text(t, encoding="utf-8")

# 1) SkillGui lore block
p = root / "PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/SkillGui.java"
lines = p.read_text(encoding="utf-8").splitlines()
# locate lines 113..147 (1-based) -> indices 112..147
start = next(i for i, l in enumerate(lines) if "List<String> lore = new ArrayList<>();" in l and "customKey" in lines[i+1])
end = next(i for i in range(start, len(lines)) if 'nameColor + "Chiêu "' in lines[i])
new_block = '''            List<String> lore = new ArrayList<>();
            int customKey = vn.tntd.rpg.HeroItems.resolveSkillHotbarSlot(p, i) + 1;
            String[] sysHex = {"#F43F5E", "#38BDF8", "#A855F7", "#FACC15"};
            lore.add(vn.aphongvn.phong.api.LoreComposer.ornateSection(label, "§8", sysHex[i], 32));
            lore.add("§8✦ §fTướng §e" + (hero.isEmpty() ? "Chưa chọn" : hero) + " §8· §7Kỹ năng " + slotOneBased);
            if (spec != null && spec.description != null && !spec.description.isBlank()) {
                for (String w : vn.aphongvn.phong.api.LoreComposer.wrapWords("§7" + spec.description, 15, 44)) lore.add(w);
            }
            lore.add("");
            lore.add(vn.aphongvn.phong.api.LoreComposer.section("Chỉ Số", "§8", "§6", 32));
            lore.add("  §c⚔ Sát Thương: §f" + vn.aphongvn.phong.api.LoreComposer.highlightNumbers(dmgLine, "§c"));
            lore.add("  §b✦ Mana: §f" + manaCost + " Mana");
            lore.add("  §e⌛ Hồi Chiêu: §f" + cdSec + " giây");
            String rangeStr = (spec == null || spec.range <= 0 ? "Tự thân" : String.format(java.util.Locale.ROOT, "%.0fm", spec.range))
                    + (spec != null && spec.radius > 0 ? " · nổ " + String.format(java.util.Locale.ROOT, "%.1fm", spec.radius) : "")
                    + (spec != null && spec.maxRadius > 0 ? " (tối đa " + String.format(java.util.Locale.ROOT, "%.0fm", spec.maxRadius) + ")" : "");
            lore.add("  §d✦ Tầm: §f" + rangeStr);
            if (spec != null && spec.hits > 1) lore.add("  §e• Liên kích: §f" + spec.hits + " nhịp × " + spec.maxTargets + " mục tiêu");
            if (spec != null && spec.ccSec > 0) lore.add("  §d• Khống chế: §f" + String.format(java.util.Locale.ROOT, "%.1f giây", spec.ccSec));
            if (spec != null && spec.shieldPct > 0) lore.add("  §b• Khiên: §f" + String.format(java.util.Locale.ROOT, "%.0f%% máu", spec.shieldPct * 100));
            if (spec != null && spec.telegraphTicks > 0) lore.add("  §c• Báo trước nổ: §e" + String.format(java.util.Locale.ROOT, "%.1f giây", spec.telegraphTicks / 20.0));
            if (spec != null && spec.statusText != null && !spec.statusText.isEmpty()) lore.add("  §d• Hiệu ứng: §f" + spec.statusText);
            lore.add("  §a• Thưởng tu vi: §f+" + String.format(java.util.Locale.ROOT, "%.0f%%", bonus * 100.0));
            lore.add("");
            lore.add(vn.aphongvn.phong.api.LoreComposer.section("Thi Triển", "§8", "§a", 32));
            lore.add("  §ePhím: §f" + customKey + " §8(đổi tại §e/settings§8)");
            if (leftMs > 0) {
                lore.add("  §c⌛ Đang hồi " + String.format(java.util.Locale.ROOT, "%.1f giây", leftMs / 1000.0));
            } else {
                lore.add(unlocked ? "  §a✔ Sẵn sàng · bấm để thi triển" : "  §cCần kích hoạt Đầu Tướng trước");
            }
'''.splitlines()
lines = lines[:start] + new_block + lines[end:]
p.write_text("\n".join(lines) + "\n", encoding="utf-8")
print("SkillGui lore block rewritten")

# 2) CraftItems import
cf = root / "PROJECTS/PhongCraft/src/main/java/vn/tntd/craft/CraftItems.java"
ct = cf.read_text(encoding="utf-8")
if "import vn.aphongvn.phong.api.LoreComposer;" not in ct:
    ct = ct.replace("import vn.aphongvn.phong.api.ItemModelUtil;", "import vn.aphongvn.phong.api.ItemModelUtil;\nimport vn.aphongvn.phong.api.LoreComposer;")
    cf.write_text(ct, encoding="utf-8")
    print("CraftItems import added")

# 3) CraftStationGui preview: use actual crafted item if possible, else improved icon lore
cg = root / "PROJECTS/PhongCraft/src/main/java/vn/tntd/craft/CraftStationGui.java"
cgt = cg.read_text(encoding="utf-8")
old_preview = '''        menu.getInventory().setItem(PREVIEW_SLOT, icon(def.icon == null ? Material.PAPER : def.icon,
                EasternPalette.colored(def.rarity.icon() + " " + def.name, def.rarity), prevLore));'''
new_preview = '''        ItemStack preview = CraftItems.makeCrafted(plugin, def, 1);
        menu.getInventory().setItem(PREVIEW_SLOT, preview);'''
if old_preview in cgt:
    cgt = cgt.replace(old_preview, new_preview)
    cg.write_text(cgt, encoding="utf-8")
    print("CraftStationGui preview replaced")
else:
    print("CraftStationGui preview MISS")

# 4) CraftStationGui openItemList lore: improve listing lore
cgt = cg.read_text(encoding="utf-8")
old_list = '''            lore.add(def.rarityLabel() + " · " + def.type);
            lore.addAll(def.stats);
            if (!def.setBonus.isEmpty()) lore.add("§b✦ " + def.setBonus.get(0));
            if (def.drops.size() > 0) lore.add("§8" + def.drops.get(0));
            lore.add(CraftMath.statusText(bag, wh, def.materials));
            lore.add("§e▸ Bấm để xem công thức 3 tầng và chế tạo");'''
new_list = '''            lore.add("§8[" + TextStyle.hexTag(def.hex()) + TextStyle.smallCapsVi(def.rarityLabel()) + "§8] §8· §f" + def.type);
            lore.add(vn.aphongvn.phong.api.LoreComposer.divider("§8", 30));
            for (String st : def.stats) lore.add("§c⚔ §f" + vn.aphongvn.phong.api.LoreComposer.highlightNumbers(st, "§c"));
            if (!def.setBonus.isEmpty()) lore.add("§b✦ §f" + vn.aphongvn.phong.api.LoreComposer.highlightNumbers(def.setBonus.get(0), "§b"));
            if (def.drops.size() > 0) lore.add("§d• §7" + def.drops.get(0));
            lore.add("");
            lore.add(CraftMath.statusText(bag, wh, def.materials));
            lore.add("§e▸ Bấm để xem công thức 3 tầng và chế tạo");'''
if old_list in cgt:
    cgt = cgt.replace(old_list, new_list)
    cg.write_text(cgt, encoding="utf-8")
    print("CraftStationGui list lore replaced")
else:
    print("CraftStationGui list lore MISS")
