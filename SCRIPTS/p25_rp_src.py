# Ensure PNG assets exist & build resource pack zip manually verify sha1
import os, zipfile, hashlib, io
root = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
src = os.path.join(root, "STAGING", "PACK_PREVIEW_V2")
out = os.path.join(root, "RELEASES", "P25_ALL_20261225", "tntd_resourcepack_src.zip")
os.makedirs(os.path.dirname(out), exist_ok=True)
mcmeta = '{"pack":{"pack_format":75,"description":"Thiếu Niên Tây Du — gói tài nguyên gốc (tùy chọn)"}}'
with zipfile.ZipFile(out, "w", zipfile.ZIP_DEFLATED) as z:
    z.writestr("pack.mcmeta", mcmeta)
    for fn in os.listdir(src):
        if fn.endswith(".png"):
            z.write(os.path.join(src, fn), f"assets/tntd/textures/item/{fn}")
print("built", out, os.path.getsize(out), hashlib.sha1(open(out,"rb").read()).hexdigest())
