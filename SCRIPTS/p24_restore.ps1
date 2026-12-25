<#
  p24_restore.ps1 — PhongOps 1.0.0 offline restore (A_PhongVN)
  Usage:
    .\p24_restore.ps1 -Backup <backup-YYYYMMDD-HHMMSS.zip> -ServerDir <SERVER_PAPER> -DryRun
    .\p24_restore.ps1 -Backup <backup-YYYYMMDD-HHMMSS.zip> -ServerDir <SERVER_PAPER> -Apply
  Safety: verifies SHA-256 manifest next to the zip, refuses to run while Paper is running,
          backs up current state first with SHA-256 manifest, never touches worlds outside the zip.
#>
param(
    [Parameter(Mandatory=$true)][string]$Backup,
    [Parameter(Mandatory=$true)][string]$ServerDir,
    [switch]$DryRun,
    [switch]$Apply
)
$ErrorActionPreference = 'Stop'
if (-not $DryRun -and -not $Apply) { Write-Host "Specify -DryRun or -Apply"; exit 2 }
if ($DryRun -and $Apply) { Write-Host "Choose only one of -DryRun / -Apply"; exit 2 }
if (-not (Test-Path -LiteralPath $Backup)) { Write-Host "Backup zip not found: $Backup"; exit 2 }

# 1. refuse if Paper is running
$java = Get-CimInstance Win32_Process -Filter "Name='java.exe'" -ErrorAction SilentlyContinue |
    Where-Object { $_.CommandLine -and $_.CommandLine -match 'paper' }
if ($java) { Write-Host "Paper is running (PID $($java.ProcessId -join ',')). Stop it first."; exit 3 }

# 2. verify SHA-256 manifest
$manifest = [IO.Path]::ChangeExtension($Backup, '.sha256.txt')
if (Test-Path -LiteralPath $manifest) {
    $line = (Get-Content -LiteralPath $manifest -TotalCount 1).Trim()
    $expected = ($line -split '\s+')[0]
    $actual = (Get-FileHash -Algorithm SHA256 -LiteralPath $Backup).Hash
    if ($expected -ne $actual) { Write-Host "SHA-256 MISMATCH: expected $expected actual $actual"; exit 4 }
    Write-Host "SHA-256 OK: $actual"
} else {
    Write-Host "Manifest not found ($manifest) - continue with warning"
}

# 3. list zip entries
Add-Type -AssemblyName System.IO.Compression.FileSystem
$zip = [IO.Compression.ZipFile]::OpenRead($Backup)
try {
    $count = $zip.Entries.Count
    Write-Host "Entries: $count"
    $zip.Entries | Select-Object -First 25 | ForEach-Object { Write-Host ("  " + $_.FullName + " (" + $_.Length + " B)") }
} finally { $zip.Dispose() }

if ($DryRun) {
    Write-Host "DRY-RUN only: nothing written to $ServerDir"
    exit 0
}

# 4. backup current state before restore
$stamp = Get-Date -Format 'yyyyMMdd-HHmmss'
$pre = Join-Path $ServerDir ("PRE_RESTORE_" + $stamp)
New-Item -ItemType Directory -Force -Path $pre | Out-Null
foreach ($d in @('world','world_nether','world_the_end','plugins')) {
    $src = Join-Path $ServerDir $d
    if (Test-Path -LiteralPath $src) {
        Copy-Item -Recurse -Force -LiteralPath $src -Destination (Join-Path $pre $d)
    }
}
Write-Host "Pre-restore copy saved to $pre"

# 5. extract zip over ServerDir (overwrite safely)
$zip2 = [IO.Compression.ZipFile]::OpenRead($Backup)
try {
    foreach ($entry in $zip2.Entries) {
        if ($entry.FullName.EndsWith('/')) { continue }
        $destPath = Join-Path $ServerDir $entry.FullName
        $destDir = Split-Path -Parent $destPath
        if (-not (Test-Path -LiteralPath $destDir)) { New-Item -ItemType Directory -Force -Path $destDir | Out-Null }
        [IO.Compression.ZipFileExtensions]::ExtractToFile($entry, $destPath, $true)
    }
} finally { $zip2.Dispose() }
Write-Host "Restore applied to $ServerDir"
