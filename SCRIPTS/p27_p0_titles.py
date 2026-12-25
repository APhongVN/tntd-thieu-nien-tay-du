import re, os
root = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE\DOCUMENTATION\15_COMPREHENSIVE_AUDIT_READONLY\IDEAS"
for f in ["01_ARCHITECTURE_40.md","02_JAVA_QUALITY_40.md","03_PLUGIN_INTEGRATION_40.md","04_AUTH_PERMISSION_40.md","05_ANTICHEAT_ANTIBOT_40.md","06_ANTICRASH_RECOVERY_40.md","08_DATABASE_40.md","09_WORLD_CHUNK_40.md","15_QUEST_STORY_NPC_40.md","18_ECONOMY_TRADE_40.md","19_GUI_UX_40.md","25_QA_OPERATIONS_40.md"]:
    lines = open(os.path.join(root, f), encoding="utf-8").read().splitlines()
    pairs = re.findall(r"### (IDEA-\d{4}) — (.*)\n(?:.*\n)*?\s*-\s*\*\*Ưu tiên:\*\*\s*(P\d)", "\n".join(lines))
    p0 = [p for p in pairs if p[2] == "P0"]
    print(f"== {f}: P0={len(p0)}")
    for iid, title, _ in p0[:16]:
        print(f"   {iid} — {title[:125]}")
