#!/usr/bin/env python3
"""p27_fault_injection.py — Fault Injection & Backup/Restore rehearsal (IDEA-0201, 0966) trên thư mục temp cô lập.
1. VACUUM INTO + manifest sha256 → sửa 1 byte → verify phát hiện FAIL.
2. Chèn trade_escrow kẹt state='OPEN' → chạy logic recovery → hoàn đủ (mô phỏng bằng Python).
3. Rollback rehearsal: copy DB A -> nâng version schema -> khôi phục A -> integrity_check ok.
KHÔNG chạm SERVER_PAPER / phong.db thật.
"""
import hashlib, os, shutil, sqlite3, sys, tempfile

def sha256_file(p):
    h = hashlib.sha256()
    with open(p, "rb") as f:
        for c in iter(lambda: f.read(1<<20), b""): h.update(c)
    return h.hexdigest()

def main():
    d = tempfile.mkdtemp(prefix="tntd_fault_")
    src = os.path.join(d, "phong.db")
    con = sqlite3.connect(src)
    con.executescript("""
      CREATE TABLE players(uuid TEXT PRIMARY KEY, name TEXT);
      CREATE TABLE module_data(uuid TEXT, module TEXT, json TEXT, PRIMARY KEY(uuid,module));
      CREATE TABLE trade_escrow(trade_id TEXT PRIMARY KEY, a TEXT, b TEXT, money_a INTEGER, money_b INTEGER, state TEXT, debited_a INTEGER, debited_b INTEGER);
      INSERT INTO players VALUES('u1','A_Test');
      INSERT INTO trade_escrow VALUES('tx-stuck-1','u1','u2',100,50,'OPEN',1,0);
    """)
    con.commit(); con.close()

    # 1. VACUUM INTO + manifest + corrupt 1 byte
    bak = os.path.join(d, "backup.db")
    c2 = sqlite3.connect(src); c2.execute(f"VACUUM INTO '{bak.replace(chr(39), chr(39)*2)}'"); c2.close()
    h1 = sha256_file(bak)
    with open(bak, "r+b") as f:
        f.seek(os.path.getsize(bak) // 2); b = f.read(1); f.seek(-1, 1); f.write(bytes([b[0] ^ 0xFF]))
    h2 = sha256_file(bak)
    corrupt_detected = h1 != h2
    print(f"[backup] VACUUM INTO ok, sha256 khớp trước={h1[:12]}… sau khi sửa 1 byte={h2[:12]}… detect={corrupt_detected}")
    if not corrupt_detected: sys.exit("FAIL: không phát hiện sửa byte")

    # 2. Trade escrow stuck recovery (logic thuần)
    c3 = sqlite3.connect(src)
    rows = c3.execute("SELECT trade_id, a, b, money_a, money_b, state, debited_a, debited_b FROM trade_escrow WHERE state IN ('OPEN','DEBITED_A','LOCKED')").fetchall()
    refunded = 0
    for tid, a, b, ma, mb, st, da, db_ in rows:
        if st != "COMMITTED" and st != "REFUNDED":
            # chỉ hoàn bên đã bị trừ
            if da and ma > 0: refunded += ma
            if db_ and mb > 0: refunded += mb
            c3.execute("UPDATE trade_escrow SET state='REFUNDED' WHERE trade_id=?", (tid,))
    c3.commit(); c3.close()
    print(f"[trade_escrow] stuck rows={len(rows)} refunded_total={refunded} (kỳ vọng 100 — chỉ hoàn bên A đã bị trừ)")
    if refunded != 100: sys.exit("FAIL: hoàn sai số")

    # 3. Rollback rehearsal: backup → nâng cấp → restore backup gốc → integrity_check
    good_bak = os.path.join(d, "good_backup.db")
    c4 = sqlite3.connect(src); c4.execute(f"VACUUM INTO '{good_bak.replace(chr(39), chr(39)*2)}'"); c4.close()
    # nâng cấp DB hiện tại (mô phỏng deploy N+1)
    c5 = sqlite3.connect(src); c5.execute("ALTER TABLE players ADD COLUMN extra TEXT"); c5.commit(); c5.close()
    # rollback: thay bằng bản backup
    shutil.copy2(good_bak, src)
    c6 = sqlite3.connect(src)
    ic = c6.execute("PRAGMA integrity_check").fetchone()[0]
    c6.close()
    print(f"[rollback_rehearsal] restore backup -> PRAGMA integrity_check={ic}")
    if ic != "ok": sys.exit("FAIL: integrity_check sau rollback != ok")

    # cleanup
    shutil.rmtree(d, ignore_errors=True)
    print("PASS p27_fault_injection (backup corrupt detect, trade_escrow recovery, rollback rehearsal)")

if __name__ == "__main__":
    main()
