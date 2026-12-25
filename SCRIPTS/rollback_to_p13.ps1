<#
.SYNOPSIS
    Safe rollback helper for TNTD target instance mods back to P13 baseline JAR.
.DESCRIPTION
    DRY-RUN by default. Pass -Apply to actually copy the verified P13 backup JAR
    into the target instance mods directory (backing up the current JAR first).
.EXAMPLE
    .\rollback_to_p13.ps1
    .\rollback_to_p13.ps1 -TargetModsDir "C:\...\TNTD_MapMoi_20261217\minecraft\mods" -Apply
#>
param(
    [string]$BaselineJar = "C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\mods\ThieuNienTayDu-1.0.0.jar",
    [string]$ExpectedSha256 = "38A6EAE4653030F82E4D3EB1B812A65CC1C16776EFAF739251DF60B06256A661",
    [string]$TargetModsDir = "C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\TNTD_MapMoi_20261217\minecraft\mods",
    [switch]$Apply
)

$ErrorActionPreference = "Stop"

if (-not (Test-Path $BaselineJar)) {
    throw "Baseline P13 JAR not found: $BaselineJar"
}
$actualHash = (Get-FileHash -Path $BaselineJar -Algorithm SHA256).Hash
if ($actualHash -ne $ExpectedSha256) {
    throw "Baseline SHA-256 mismatch! Expected=$ExpectedSha256 Actual=$actualHash"
}
if (-not (Test-Path $TargetModsDir)) {
    throw "Target mods directory not found: $TargetModsDir"
}

$targetJar = Join-Path $TargetModsDir "ThieuNienTayDu-1.0.0.jar"
$existingTntd = Get-ChildItem -Path $TargetModsDir -Filter "ThieuNienTayDu*.jar" -ErrorAction SilentlyContinue

Write-Output "=== TNTD ROLLBACK TO P13 ==="
Write-Output "Mode        : $(if ($Apply) { 'APPLY' } else { 'DRY-RUN (pass -Apply to execute)' })"
Write-Output "Baseline    : $BaselineJar ($actualHash)"
Write-Output "Target Mods : $TargetModsDir"
Write-Output "Existing    : $(($existingTntd | ForEach-Object { $_.Name }) -join ', ')"

if (-not $Apply) {
    Write-Output "Dry-run complete. No files changed."
    exit 0
}

$stamp = Get-Date -Format "yyyyMMdd-HHmmss"
$backupDir = Join-Path $PSScriptRoot "..\BACKUPS\ROLLBACK_PRE_$stamp"
New-Item -ItemType Directory -Path $backupDir -Force | Out-Null

foreach ($jar in $existingTntd) {
    Copy-Item -Path $jar.FullName -Destination (Join-Path $backupDir $jar.Name) -Force
    Remove-Item -Path $jar.FullName -Force
}

Copy-Item -Path $BaselineJar -Destination $targetJar -Force
$verifyHash = (Get-FileHash -Path $targetJar -Algorithm SHA256).Hash
if ($verifyHash -ne $ExpectedSha256) {
    throw "Post-copy verification failed! Actual=$verifyHash"
}

Write-Output "Rollback complete. Previous JAR(s) saved in: $backupDir"
Write-Output "Verified target: $targetJar ($verifyHash)"
