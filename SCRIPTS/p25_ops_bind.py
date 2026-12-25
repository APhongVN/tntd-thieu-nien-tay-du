import os, re, io
root = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
# Fix PhongOps resourcepack host/port on main and copy: bind 0.0.0.0 so LAN clients can fetch; advertise host=192.168.1.56
for b in [os.path.join(root,"SERVER_PAPER"), os.path.join(root,"STAGING","P23_3A_TESTCOPY_20261224","SERVER_PAPER_TEST")]:
    p = os.path.join(b, "plugins", "PhongOps", "config.yml")
    t = io.open(p, encoding="utf-8").read()
    t = t.replace("  port: 8123", "  port: 8123\n  # Địa chỉ bind HTTP (0.0.0.0 để mọi máy LAN truy cập được)\n  bind-host: \"0.0.0.0\"")
    io.open(p, "w", encoding="utf-8").write(t)
    print("ops cfg bind-host", b)
