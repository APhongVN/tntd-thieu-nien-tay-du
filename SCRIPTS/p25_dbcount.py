import sqlite3
con = sqlite3.connect(r"SERVER_PAPER\plugins\PhongCore\phong.db")
for t in ["players","module_data","ledger"]:
    try: print(t, con.execute(f"select count(*) from {t}").fetchone()[0])
    except Exception as e: print(t, e)
