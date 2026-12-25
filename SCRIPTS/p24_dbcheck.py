import sqlite3, json, sys
path = sys.argv[1]
c = sqlite3.connect(path)
print("schema_version", c.execute("select max(version) from schema_version").fetchone()[0])
print("players", c.execute("select count(*) from players").fetchone()[0])
rows = c.execute("select uuid, json from module_data where module='rpg'").fetchall()
total = 0
withxp = 0
heroes = 0
for uuid, js in rows:
    d = json.loads(js)
    xp = int(d.get("totalXp", 0))
    total += xp
    if xp > 0:
        withxp += 1
    if d.get("hero"):
        heroes += 1
print("rpg_rows", len(rows), "withXp", withxp, "totalXp", total, "withHero", heroes)
print("ledger_rows", c.execute("select count(*) from ledger").fetchone()[0])
