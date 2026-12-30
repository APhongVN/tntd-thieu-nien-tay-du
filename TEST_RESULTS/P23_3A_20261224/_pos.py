import gzip, glob, struct, os

def read(path):
    with gzip.open(path, "rb") as fh:
        return fh.read()

def find_pos(data):
    key = b"\x09\x00\x03Pos"
    i = data.find(key)
    if i < 0:
        return None
    off = i + len(key)
    # TAG_List: type byte + count(int32), then doubles
    t = data[off]; off += 1
    n = struct.unpack(">i", data[off:off+4])[0]; off += 4
    vals = struct.unpack(">%dd" % n, data[off:off+8*n])
    return vals

for p in sorted(glob.glob(r"SERVER_PAPER\world\playerdata\*.dat"))[:10]:
    try:
        d = read(p)
        pos = find_pos(d)
        print(os.path.basename(p), pos)
    except Exception as e:
        print(os.path.basename(p), "ERR", e)
