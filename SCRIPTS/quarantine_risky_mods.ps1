<#
.SYNOPSIS
    Safe quarantine script for verified risky/duplicate P0 mods (DRY-RUN by default).
.DESCRIPTION
    Moves (never deletes) the P0 risky JARs into a timestamped backup folder with SHA-256 manifest.
    Defaults to QA profile (TNTD_MapMoi_20261217) so Primary is NEVER touched unless explicitly passed.
.EXAMPLE
    .\quarantine_risky_mods.ps1
    .\quarantine_risky_mods.ps1 -Apply
    .\quarantine_risky_mods.ps1 -IncludeP1 -Apply
#>
param(
    [string]$TargetModsDir = "C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\TNTD_MapMoi_20261217\minecraft\mods",
    [switch]$IncludeP1,
    [switch]$Apply
)

$ErrorActionPreference = "Stop"

if (-not (Test-Path $TargetModsDir)) {
    throw "Target mods directory not found: $TargetModsDir"
}

$p0List = @(
    "loader-0.19.2 (1).jar",
    "Meteor-Client-Mod-Fabric-1.21.11.jar",
    "panda-anti-exploit-2.1.1_1.21.11.jar"
)
$p1List = @(
    "noobtrade-1.0.0.jar",
    "tt20-0.8.3+mc1.21.11-fabric.jar"
)

$candidates = if ($IncludeP1) { $p0List + $p1List } else { $p0List }
$found = @()
foreach ($name in $candidates) {
    $full = Join-Path $TargetModsDir $name
    if (Test-Path $full) {
        $found += Get-Item $full
    }
}

Write-Output "=== TNTD MOD QUARANTINE ==="
Write-Output "Mode   : $(if ($Apply) { 'APPLY (move to backup folder)' } else { 'DRY-RUN (no files changed)' })"
Write-Output "Target : $TargetModsDir"
Write-Output "Found  : $($found.Count) file(s)"
foreach ($f in $found) {
    $h = (Get-FileHash -Path $f.FullName -Algorithm SHA256).Hash
    Write-Output "  - $($f.Name) | $($f.Length) B | SHA256=$h"
}

if (-not $Apply) {
    Write-Output "Dry-run complete. No files moved."
    exit 0
}
if ($found.Count -eq 0) {
    Write-Output "Nothing to quarantine."
    exit 0
}

$stamp = Get-Date -Format "yyyyMMdd-HHmmss"
$quarantineDir = Join-Path $PSScriptRoot "..\BACKUPS\QUARANTINED_MODS_$stamp"
New-Item -ItemType Directory -Path $quarantineDir -Force | Out-Null

$manifest = @()
foreach ($f in $found) {
    $h = (Get-FileHash -Path $f.FullName -Algorithm SHA256).Hash
    Move-Item -Path $f.FullName -Destination (Join-Path $quarantineDir $f.Name) -Force
    $manifest += "$h  $($f.Name)  (moved from $TargetModsDir)"
}
$manifest | Set-Content -Path (Join-Path $quarantineDir "MANIFEST_SHA256.txt") -Encoding UTF8
Write-Output "Quarantine complete. Moved $($found.Count) file(s) to: $quarantineDir"
