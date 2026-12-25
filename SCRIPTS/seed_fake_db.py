#!/usr/bin/env python3
"""seed_fake_db.py — tạo SQLite seed giả để test migration/dry-run (IDEA-0993). KHÔNG BAO GIỜ chạm phong.db thật."""
import os, sqlite3, sys, tempfile, time, uuid

def main():
    out = sys.argv[1] if len(sys.argv) > 1 else os.path.join(tempfile.gettempdir(), "tntd_fake_seed.db")
    if "SERVER_PAPER" in out:
        print("REFUSE: không được tạo DB trong SERVER_PAPER production"); sys.exit(2)
    con = sqlite3.connect(out)
    con.executescript("""
    CREATE TABLE IF NOT EXISTS players(uuid TEXT PRIMARY KEY, name TEXT, first_join INTEGER, last_seen INTEGER);
    CREATE TABLE IF NOT EXISTS module_data(uuid TEXT, module TEXT, json TEXT, updated INTEGER, PRIMARY KEY(uuid, module));
    CREATE TABLE IF NOT EXISTS ledger(tx_id TEXT PRIMARY KEY, uuid TEXT NOT NULL, delta REAL NOT NULL, reason TEXT NOT NULL, time INTEGER NOT NULL);
    """)
    u = str(uuid.uuid4()); now = int(time.time() * 1000)
    con.execute("INSERT OR REPLACE INTO players VALUES(?,?,?,?)", (u, "SeedPlayer", now, now))
    con.execute("INSERT OR REPLACE INTO module_data VALUES(?,?,?,?)", (u, "rpg", '{"rank":1,"stage":1,"xp":10}', now))
    con.execute("INSERT OR REPLACE INTO ledger VALUES(?,?,?,?,?)", ("seed-tx-1", u, -10.0, "seed", now))
    con.commit(); con.close()
    print("PASS seed_fake_db ->", out)

if __name__ == "__main__":
    main()
