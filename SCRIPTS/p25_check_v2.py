# Test: check verify2 progress
import subprocess, os
f = subprocess.check_output(["powershell","-NoProfile","-Command","Get-ChildItem SCRIPTS\\logs -Filter 'p24_p25_verify2_*.log' | Sort-Object LastWriteTime -Descending | Select-Object -First 1 -ExpandProperty FullName"], text=True).strip()
print("log:", f)
out = subprocess.check_output(["powershell","-NoProfile","-Command", f"Select-String -Path '{f}' -Pattern 'CONSOLE CMD: (phongadmin|tp|execute|tntd)|phong_phaptuong|PHAP_TUONG|CON_PHAP|CO_PHAP|Faucet|Chuỗi|Đã nhận|Tu vi|TU VI|Bậc|NPC|Đang sống|Đã dựng|ERROR|Exception|Chặn bot' | Select-Object -Last 40 -ExpandProperty Line"], text=True)
print(out[-6000:])
