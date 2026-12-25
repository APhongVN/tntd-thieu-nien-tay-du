import subprocess, os
out = subprocess.run(["powershell","-NoProfile","-Command","Get-Process java,node -ErrorAction SilentlyContinue | Select-Object Id,ProcessName,StartTime | Format-Table -AutoSize"], capture_output=True, text=True)
print(out.stdout[-700:])
ports = subprocess.run(["powershell","-NoProfile","-Command","Get-NetTCPConnection -State Listen -ErrorAction SilentlyContinue | Where-Object { $_.LocalPort -in 25565,25575,25577,8100,8123 } | Select-Object LocalAddress,LocalPort,OwningProcess | Format-Table -AutoSize"], capture_output=True, text=True)
print(ports.stdout[-500:])
p = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE\SECRETS"
if os.path.isdir(p):
    for f in os.listdir(p):
        st = os.stat(os.path.join(p, f))
        print("SECRETS/", f, st.st_size, "bytes")
else:
    print("SECRETS dir not found")
c = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
for d in ["STAGING","ARCHIVE_20261220","BACKUPS","RELEASES","SERVER_PAPER","PROJECTS"]:
    pth = os.path.join(c, d)
    if os.path.isdir(pth):
        total = sum(os.path.getsize(os.path.join(b,f)) for b,_,fs in os.walk(pth) for f in fs)
        print(d + ": " + str(round(total/1024/1024/1024, 2)) + " GB")
