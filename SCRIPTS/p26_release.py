import os, hashlib
rel = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE\RELEASES\P25_ALL_20261225"
sums=[]
for base, _, files in os.walk(rel):
    for f in sorted(files):
        if f == "SHA256SUMS.txt": continue
        p=os.path.join(base,f)
        sums.append(hashlib.sha256(open(p,"rb").read()).hexdigest().upper()+"  "+os.path.relpath(p,rel).replace(os.sep,"/"))
open(os.path.join(rel,"SHA256SUMS.txt"),"w",encoding="utf-8").write("\n".join(sums)+"\n")
print("release updated", len(sums))
