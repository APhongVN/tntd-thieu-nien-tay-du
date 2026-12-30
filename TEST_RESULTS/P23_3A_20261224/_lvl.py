import gzip, struct, io, sys

def read_nbt(path):
    with gzip.open(path, "rb") as fh:
        data = fh.read()
    # crude scan for Difficulty tag (TAG_Byte 'Difficulty')
    key = b"\x01\x00\x0aDifficulty"
    i = data.find(key)
    if i < 0:
        return None
    return data[i + len(key)]

for p in [r"SERVER_PAPER\world\level.dat", r"STAGING\P23_3A_TESTCOPY_20261224\SERVER_PAPER_TEST\world\level.dat"]:
    d = read_nbt(p)
    names = {0: "Peaceful", 1: "Easy", 2: "Normal", 3: "Hard"}
    print(p, "Difficulty byte=", d, names.get(d))
