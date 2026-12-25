<#
  paper_console.ps1 — P22 (A_PhongVN / Thieu Nien Tay Du)
  Chay Paper headless, doi "Done (", gui lenh vao console (stdin), roi "stop" sach se.
  Dung de ap cau hinh co KIEM CHUNG (log output duoc luu lai).

  Vi du:
    & .\paper_console.ps1 -Commands @('lp group list','rg list') -Tag 'lp_check'
  Ket qua: SCRIPTS\logs\paper_console_<Tag>_<timestamp>.log
#>
param(
    [string[]]$Commands = @(),
    [int]$BootTimeoutSec = 240,
    [int]$DelayMs = 700,
    [string]$Tag = 'run',
    [string]$SrvDir = 'C:\Users\ASUS\Desktop\TNTD_WORKSPACE\SERVER_PAPER',
    [string]$Java = 'C:\Program Files\Java\jdk-25.0.4\bin\java.exe',
    [string]$Xmx = '4G',
    [string]$Xms = '2G'
)

$ErrorActionPreference = 'Stop'
$logDir = Join-Path $PSScriptRoot 'logs'
New-Item -ItemType Directory -Force -Path $logDir | Out-Null
$stamp = Get-Date -Format 'yyyyMMdd-HHmmss'
$outFile = Join-Path $logDir ("paper_console_{0}_{1}.log" -f $Tag, $stamp)

if (-not (Test-Path $Java)) { throw "Khong tim thay Java: $Java" }
$jar = Get-ChildItem (Join-Path $SrvDir 'paper-*.jar') | Select-Object -First 1
if (-not $jar) { throw "Khong tim thay paper jar trong $SrvDir" }

# --- Con ly do khac dang chay Paper? (tranh 2 server dong thoi) ---
$busy = Get-CimInstance Win32_Process -Filter "Name='java.exe'" |
    Where-Object { $_.CommandLine -and $_.CommandLine -match 'paper' }
if ($busy) { throw "Da co Paper dang chay (PID $($busy.ProcessId -join ',')). Dung truoc." }

$psi = New-Object System.Diagnostics.ProcessStartInfo
$psi.FileName = $Java
$psi.Arguments = "-Xms$Xms -Xmx$Xmx -XX:+UseG1GC -jar `"$($jar.Name)`" nogui"
$psi.WorkingDirectory = $SrvDir
$psi.RedirectStandardInput = $true
$psi.RedirectStandardOutput = $true
$psi.RedirectStandardError = $true
$psi.UseShellExecute = $false
$psi.StandardOutputEncoding = [Text.Encoding]::UTF8
$psi.StandardErrorEncoding = [Text.Encoding]::UTF8

$p = New-Object System.Diagnostics.Process
$p.StartInfo = $psi
$sw = New-Object IO.StreamWriter($outFile, $false, [Text.Encoding]::UTF8)
$p.Start() | Out-Null

$sb = New-Object Text.StringBuilder
$errTask = $p.StandardError.ReadToEndAsync()
$deadline = (Get-Date).AddSeconds($BootTimeoutSec)
$booted = $false

while (-not $p.HasExited -and (Get-Date) -lt $deadline) {
    $line = $p.StandardOutput.ReadLine()
    if ($null -eq $line) { break }
    $sw.WriteLine($line)
    if ($line -match 'Done \(\d') { $booted = $true; break }
}

if ($booted) {
    Start-Sleep -Milliseconds $DelayMs
    # P23.3b: StandardInput cua .NET Framework ghi BOM UTF-8 vao lan ghi DAU TIEN
    # -> lenh console dau bi thanh "\uFEFFtuvi top" = "Unknown or incomplete command".
    # Xa BOM bang 1 dong trong truoc khi gui lenh that.
    $p.StandardInput.WriteLine('')
    $p.StandardInput.Flush()
    Start-Sleep -Milliseconds 300
    foreach ($c in $Commands) {
        $sw.WriteLine(">>> CONSOLE CMD: $c")
        $p.StandardInput.WriteLine($c)
        $p.StandardInput.Flush()
        $until = (Get-Date).AddMilliseconds($DelayMs)
        while ((Get-Date) -lt $until -and -not $p.HasExited) {
            if ($p.StandardOutput.Peek() -ge 0) {
                $l = $p.StandardOutput.ReadLine()
                if ($null -ne $l) { $sw.WriteLine($l) }
            } else { Start-Sleep -Milliseconds 100 }
        }
    }
    Start-Sleep -Milliseconds $DelayMs
    $sw.WriteLine('>>> CONSOLE CMD: stop')
    $p.StandardInput.WriteLine('stop')
    $p.StandardInput.Flush()
} else {
    $sw.WriteLine('!!! KHONG BOOT DUOC TRONG ' + $BootTimeoutSec + 's')
}

if (-not $p.HasExited) {
    while (-not $p.HasExited) {
        $l = $p.StandardOutput.ReadLine()
        if ($null -eq $l) { break }
        $sw.WriteLine($l)
    }
}
if (-not $p.WaitForExit(60000)) { $p.Kill() }
try { $sw.WriteLine($errTask.Result) } catch {}
$sw.WriteLine("=== EXIT CODE: $($p.ExitCode) ===")
$sw.Flush(); $sw.Close(); $p.Dispose()

Write-Output ("LOG: {0}" -f $outFile)
Write-Output ("BOOTED: {0} / EXIT: {1}" -f $booted, $p.ExitCode)
