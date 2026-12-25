import os
root = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
main = os.path.join(root, "SERVER_PAPER", "plugins")
for name in ["PhongNpc", "PhongGuard", "PhongOps", "PhongWorld", "PhongEconomy", "PhongCraft"]:
    os.makedirs(os.path.join(main, name), exist_ok=True)
print("dirs ok")
