# p27_rollback_rehearsal.ps1 — Diễn tập rollback an toàn trên thư mục tạm (Chặng 7.5)
# Mục tiêu: chứng minh quy trình khôi phục backup PhongOps (giải nén + xác minh SHA-256 + ghi đè có kiểm soát)
# hoạt động trên bản sao; KHÔNG BAO GIỜ chạm SERVER_PAPER thật.
# Cách dùng:
#   powershell -ExecutionPolicy Bypass -File SCRIPTS\p27_rollback_rehearsal.ps1 -BackupZip <path.zip> [-WorkDir <temp>]
# Trả exit 0 nếu PASS.
param(
    [string]$BackupZip = "",
    [string]$WorkDir = ""
)
$ErrorActionPreference = "Stop"
$pass = $true
function Log-Result($ok, $msg) {
    if ($ok) { Write-Output "PASS: $msg" } else { Write-Output "FAIL: $msg"; $script:pass = $false }
}

if ([string]::IsNullOrWhiteSpace($WorkDir)) {
    $WorkDir = Join-Path $env:TEMP ("tntd_rollback_rehearsal_" + (Get-Date -Format "yyyyMMdd-HHmmss"))
}
New-Item -ItemType Directory -Force -Path $WorkDir | Out-Null

# 1. Tìm backup: nếu không truyền, tự tạo 1 backup mẫu trong WorkDir (mô phỏng dữ liệu ổn định)
if ([string]::IsNullOrWhiteSpace($BackupZip)) {
    $srcDir = Join-Path $WorkDir "src"
    New-Item -ItemType Directory -Force -Path (Join-Path $srcDir "plugins/PhongCore") | Out-Null
    [System.IO.File]::WriteAllText((Join-Path $srcDir "plugins/PhongCore/phong.db"), "SQLITE-MOCK-V1")
    [System.IO.File]::WriteAllText((Join-Path $srcDir "server.properties"), "difficulty=normal`n")
    $BackupZip = Join-Path $WorkDir "backup-rehearsal.zip"
    if (Test-Path $BackupZip) { Remove-Item $BackupZip -Force }
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    [System.IO.Compression.ZipFile]::CreateFromDirectory($srcDir, $BackupZip)
    $sha = (Get-FileHash -Path $BackupZip -Algorithm SHA256).Hash.ToLower()
    $len = (Get-Item $BackupZip).Length
    [System.IO.File]::WriteAllText($BackupZip.Substring(0, $BackupZip.Length - 4) + ".sha256.txt", "$sha  $(Split-Path $BackupZip -Leaf)  $len`n")
    Log-Result $true "Đã tạo backup mẫu tạm: $BackupZip"
}

# 2. Xác minh manifest SHA-256 trước khi khôi phục
$manifest = $BackupZip.Substring(0, $BackupZip.Length - 4) + ".sha256.txt"
if (Test-Path $manifest) {
    $expect = ((Get-Content $manifest -TotalCount 1) -split '\s+')[0].ToLower()
    $actual = (Get-FileHash -Path $BackupZip -Algorithm SHA256).Hash.ToLower()
    Log-Result ($expect -eq $actual) "SHA-256 backup khớp manifest"
} else {
    Log-Result $false "Thiếu manifest: $manifest"
}

# 3. Giải nén vào thư mục staging tạm (mô phỏng khôi phục)
$restoreDir = Join-Path $WorkDir "restored"
if (Test-Path $restoreDir) { Remove-Item $restoreDir -Recurse -Force }
New-Item -ItemType Directory -Force -Path $restoreDir | Out-Null
Add-Type -AssemblyName System.IO.Compression.FileSystem
try {
    [System.IO.Compression.ZipFile]::ExtractToDirectory($BackupZip, $restoreDir)
    $count = (Get-ChildItem -Path $restoreDir -Recurse -File).Count
    Log-Result ($count -gt 0) "Giải nén thành công ($count file) vào $restoreDir"
} catch {
    Log-Result $false "Giải nén lỗi: $_"
}

# 4. Đối chiếu dữ liệu sau khôi phục: bản gốc vs bản restore phải giống 100% (hash từng file tương đối)
$srcDir = Join-Path $WorkDir "src"
if (Test-Path $srcDir) {
    $orig = Get-ChildItem -Path $srcDir -Recurse -File | ForEach-Object { "$($_.FullName.Substring($srcDir.Length))|$((Get-FileHash $_.FullName -Algorithm SHA256).Hash)" } | Sort-Object
    $rest = Get-ChildItem -Path $restoreDir -Recurse -File | ForEach-Object { "$($_.FullName.Substring($restoreDir.Length))|$((Get-FileHash $_.FullName -Algorithm SHA256).Hash)" } | Sort-Object
    $same = (($orig -join "`n") -eq ($rest -join "`n"))
    Log-Result $same "Bản restore khớp 100% với nguồn tạm (cùng đường dẫn tương đối + SHA-256)"
}

# 5. Mô phỏng bước "xác minh sau rollback" rồi dọn tạm
$verifyScript = Join-Path $PSScriptRoot "p27_backup_verify.py"
if (Test-Path $verifyScript) {
    $out = & python $verifyScript --zip $BackupZip 2>&1 | Out-String
    $verifyOk = ($LASTEXITCODE -eq 0)
    Log-Result $verifyOk "p27_backup_verify.py trên backup tạm PASS"
    Write-Output ("  " + ($out.Trim() -replace "`n", " | "))
}

Remove-Item $restoreDir -Recurse -Force -ErrorAction SilentlyContinue
if ($pass) { Write-Output "KẾT QUẢ ROLLBACK REHEARSAL: PASS"; exit 0 }
else { Write-Output "KẾT QUẢ ROLLBACK REHEARSAL: FAIL"; exit 1 }
