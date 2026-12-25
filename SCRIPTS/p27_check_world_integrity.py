#!/usr/bin/env python3
"""p27_check_world_integrity.py — WorldIntegrityCheck (IDEA-0989): đọc level.dat (gzip NBT) kiểm Difficulty/DifficultyLock, chỉ ĐỌC."""
import gzip, os, struct, sys

ROOT = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"

def find_tag(data: bytes, name: bytes):
    idx = data.find(name)
    if idx < 0: return None
    # after name: tag type byte (for Difficulty byte, 0x01) then value
    return idx

def read_difficulty(path):
    try:
        with gzip.open(path, "rb") as f:
            data = f.read()
        for tag, val in ((b"Difficulty", None),):
            i = data.find(b"\x01\x00\x0a" + tag)  # TAG_Byte + len 10 + "Difficulty" (heuristic)
        # quét đơn giản: tìm "Difficulty" rồi byte kế tiếp sau độ dài tên
        i = data.find(b"Difficulty")
        if i < 0: return None
        # cấu trúc: [type=1][len=10][Difficulty][value]
        start = i + len(b"Difficulty")
        if start < len(data):
            return data[start]
        return None
    except Exception as e:
        return "ERR:" + str(e)

def main():
    targets = {
        "main": os.path.join(ROOT, "SERVER_PAPER", "world", "level.dat"),
        "staging": os.path.join(ROOT, "STAGING", "P27_TEST_READY", "world", "level.dat"),
    }
    for name, p in targets.items():
        if os.path.isfile(p):
            print(f"{name}: level.dat exists difficulty_byte={read_difficulty(p)} (0=Peaceful,1=Easy,2=Normal,3=Hard)")
        else:
            print(f"{name}: NOT FOUND {p}")
    sp = os.path.join(ROOT, "SERVER_PAPER", "server.properties")
    if os.path.isfile(sp):
        for ln in open(sp, encoding="utf-8", errors="replace"):
            if ln.startswith("difficulty="):
                print("main server.properties:", ln.strip())

if __name__ == "__main__":
    main()
