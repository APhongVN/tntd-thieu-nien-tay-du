# check old mod NPC visuals for skin usage
import re
p = r"PROJECTS\ThieuNienTayDu\AI_HANDOVER\07_NPC_AND_QUEST_SYSTEM.md"
t = open(p, encoding="utf-8", errors="replace").read()
for m in re.finditer(r"(?i)(skin|model|texture|disguise|armor.?stand|villager|player.?model).{0,160}", t):
    s = m.group(0).replace("\n"," ")
    print(s[:200])
