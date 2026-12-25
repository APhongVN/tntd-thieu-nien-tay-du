import shutil, os
root = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
copy = os.path.join(root, "STAGING", "P23_3A_TESTCOPY_20261224", "SERVER_PAPER_TEST")
main = os.path.join(root, "SERVER_PAPER")
for dstroot in [copy, main]:
    shutil.copy2(os.path.join(root, "PROJECTS", "PhongCore", "build", "libs", "PhongCore-2.0.0.jar"), os.path.join(dstroot, "plugins", "PhongCore-2.0.0.jar"))
    shutil.copy2(os.path.join(root, "PROJECTS", "PhongWorld", "build", "libs", "PhongWorld-1.0.0.jar"), os.path.join(dstroot, "plugins", "PhongWorld-1.0.0.jar"))
    shutil.copy2(os.path.join(root, "PROJECTS", "PhongOps", "build", "libs", "PhongOps-1.0.0.jar"), os.path.join(dstroot, "plugins", "PhongOps-1.0.0.jar"))
    print("deployed to", dstroot)
