import os, shutil
root = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
copy = os.path.join(root, "STAGING", "P23_3A_TESTCOPY_20261224", "SERVER_PAPER_TEST")
main = os.path.join(root, "SERVER_PAPER")
# ps1: copy quests storage and relevant plugin configs already deployed; copy resourcepack zip + language files from copy for consistency
for rel in [r"plugins\Quests\storage\quests.yml", r"plugins\GravesX\config\language\vi-VN.yml", r"plugins\GravesX\config\config.yml",
            r"plugins\Essentials\config.yml", r"plugins\Quests\config.yml", r"plugins\GrimAC\messages.yml", r"plugins\GravesX\config\language\en-US.yml",
            r"plugins\ItemEdit\languages\en.yml", r"plugins\CoreProtect\language.yml", r"plugins\WorldGuard\worlds\world\regions.yml",
            r"plugins\PhongOps\resourcepack\tntd_resourcepack.zip", r"plugins\PhongGuard\config.yml", r"plugins\PhongNpc\config.yml"]:
    s = os.path.join(copy, rel); d = os.path.join(main, rel)
    if os.path.exists(s) and os.path.isfile(s):
        os.makedirs(os.path.dirname(d), exist_ok=True)
        shutil.copy2(s, d); print("copied", rel)
    else:
        print("missing copy src", rel)
