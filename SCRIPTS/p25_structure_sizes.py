import zipfile, struct, gzip, sys

def read_nbt(buf):
    o = 0
    def rd(fmt):
        nonlocal o
        n = struct.calcsize(fmt); v = struct.unpack_from(fmt, buf, o); o += n
        return v[0] if len(v) == 1 else v
    def rstr():
        nonlocal o
        n = rd('>H'); s = buf[o:o+n].decode('utf8', 'replace'); o += n; return s
    def payload(t):
        nonlocal o
        if t == 1: return rd('>b')
        if t == 2: return rd('>h')
        if t == 3: return rd('>i')
        if t == 4: return rd('>q')
        if t == 5: return rd('>f')
        if t == 6: return rd('>d')
        if t == 7: n = rd('>i'); v = buf[o:o+n]; o += n; return v
        if t == 8: return rstr()
        if t == 9:
            et = rd('>b'); n = rd('>i'); return [payload(et) for _ in range(n)]
        if t == 10:
            out = {}
            while True:
                tt = rd('>b')
                if tt == 0: return out
                name = rstr(); out[name] = payload(tt)
        if t == 11: n = rd('>i'); v = buf[o:o+4*n]; o += 4*n; return v
        if t == 12: n = rd('>i'); v = buf[o:o+8*n]; o += 8*n; return v
        if t == 15: return rd('>i')
        raise Exception('tag ' + str(t))
    t = rd('>b'); rstr(); return payload(t)

z = zipfile.ZipFile(sys.argv[1])
rows = []
for n in sorted(z.namelist()):
    if ('/structure/' in n or '/structures/' in n) and n.endswith('.nbt'):
        raw = z.read(n)
        if raw[:2] == b'\x1f\x8b': raw = gzip.decompress(raw)
        try:
            d = read_nbt(raw); sz = d.get('size', [0, 0, 0])
            name = n.split('/structure/')[-1].replace('.nbt', '') if '/structure/' in n else n
            rows.append((name, sz[0], sz[1], sz[2], len(d.get('blocks', []))))
        except Exception as e:
            rows.append((n, 'ERR', str(e), 0, 0))
for r in rows:
    print('%-42s %4s x %4s x %4s  blocks=%s' % r)
