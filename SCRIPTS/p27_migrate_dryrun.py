#!/usr/bin/env python3
"""p27_migrate_dryrun.py — dry-run tách blob JSON NIL_UUID market_listings/economy_mail sang bảng SQL (IDEA-0684, 0993)
Chỉ chạy trên DB SQLite tạm (seed_fake_db.py) — TUYỆT ĐỐI KHÔNG chạm phong.db production.
"""
import json, os, sqlite3, sys, tempfile, time, uuid

ROOT = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"

def make_seed(path):
    con = sqlite3.connect(path)
    con.executescript("""
    CREATE TABLE IF NOT EXISTS module_data(uuid TEXT, module TEXT, json TEXT, updated INTEGER, PRIMARY KEY(uuid,module));
    """)
    nil = "00000000-0000-0000-0000-000000000000"
    listings = {
        "abc12345": {"id":"abc12345","seller":"11111111-1111-1111-1111-111111111111","itemBase64":"aXRlbQ==","price":5000,"createdAt":1700000000000,"status":"ACTIVE","buyer":None},
        "def67890": {"id":"def67890","seller":"22222222-2222-2222-2222-222222222222","itemBase64":"aXRlbTI=","price":12000,"createdAt":1700000001000,"status":"SOLD","buyer":"33333333-3333-3333-3333-333333333333"}
    }
    con.execute("INSERT OR REPLACE INTO module_data VALUES(?,?,?,?)", (nil, "economy_market", json.dumps(listings), 1700000000000))
    mail = {"11111111-1111-1111-1111-111111111111":[{"id":"m1","owner":"11111111-1111-1111-1111-111111111111","itemBase64":"","money":9500,"note":"Tiền bán chợ","time":1700000002000}]}
    con.execute("INSERT OR REPLACE INTO module_data VALUES(?,?,?,?)", (nil, "economy_mail", json.dumps(mail), 1700000002000))
    con.commit(); con.close()

def migrate_dry(con):
    con.executescript("""
    CREATE TABLE IF NOT EXISTS market_listings(id TEXT PRIMARY KEY, seller TEXT NOT NULL, item_base64 TEXT NOT NULL,
      price INTEGER NOT NULL, created_at INTEGER NOT NULL, status TEXT NOT NULL, buyer TEXT);
    CREATE TABLE IF NOT EXISTS mail_entries(id TEXT PRIMARY KEY, owner TEXT NOT NULL, item_base64 TEXT NOT NULL,
      money INTEGER NOT NULL, note TEXT NOT NULL, time INTEGER NOT NULL, claimed_at INTEGER);
    """)
    nil = "00000000-0000-0000-0000-000000000000"
    r = con.execute("SELECT json FROM module_data WHERE uuid=? AND module='economy_market'", (nil,)).fetchone()
    n_list = 0
    if r and r[0]:
        for k, v in json.loads(r[0]).items():
            con.execute("INSERT OR REPLACE INTO market_listings VALUES(?,?,?,?,?,?,?)",
                        (v.get("id", k), v.get("seller"), v.get("itemBase64",""), int(v.get("price",0)),
                         int(v.get("createdAt",0)), v.get("status","ACTIVE"), v.get("buyer")))
            n_list += 1
    r2 = con.execute("SELECT json FROM module_data WHERE uuid=? AND module='economy_mail'", (nil,)).fetchone()
    n_mail = 0
    if r2 and r2[0]:
        for owner, entries in json.loads(r2[0]).items():
            for m in entries:
                con.execute("INSERT OR REPLACE INTO mail_entries VALUES(?,?,?,?,?,?,NULL)",
                            (m.get("id"), m.get("owner", owner), m.get("itemBase64",""), int(m.get("money",0)),
                             m.get("note",""), int(m.get("time",0))))
                n_mail += 1
    con.commit()
    return n_list, n_mail

def main():
    tmp = os.path.join(tempfile.gettempdir(), "tntd_migrate_dryrun.db")
    if os.path.exists(tmp): os.remove(tmp)
    make_seed(tmp)
    con = sqlite3.connect(tmp)
    n_list, n_mail = migrate_dry(con)
    # verify 100%
    src_m = json.loads(con.execute("SELECT json FROM module_data WHERE module='economy_market'").fetchone()[0])
    dst_m = {r[0]: r for r in con.execute("SELECT id, seller, price, status FROM market_listings").fetchall()}
    ok = len(dst_m) == len(src_m) and all(str(src_m[k]["price"]) == str(dst_m[k][2]) and src_m[k]["status"] == dst_m[k][3] for k in src_m)
    src_mail = sum(len(v) for v in json.loads(con.execute("SELECT json FROM module_data WHERE module='economy_mail'").fetchone()[0]).values())
    dst_mail = con.execute("SELECT COUNT(*) FROM mail_entries").fetchone()[0]
    con.close()
    print(f"DRY-RUN OK: market_listings={n_list} (src={len(src_m)}) mail_entries={n_mail} (src={src_mail}) match={ok and n_mail==src_mail}")
    if not (ok and n_mail == src_mail): sys.exit(1)

if __name__ == "__main__":
    main()
