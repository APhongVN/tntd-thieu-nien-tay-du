p = r"STAGING\P23_3A_TESTCLIENT_20261224\p25_schem_bot.js"
t = open(p, encoding="utf-8").read()
t = t.replace("/schem save p25_${realm}", "//schem save p25_${realm}")
open(p, "w", encoding="utf-8").write(t)
print("fixed //schem save")
