$ErrorActionPreference = 'Stop'
$WS = 'C:\Users\ASUS\Desktop\TNTD_WORKSPACE'
$ARC = Join-Path $WS 'ARCHIVE_20261220'
New-Item -ItemType Directory -Path $ARC -Force | Out-Null
$manifest = @()

function Archive-Move([string]$src, [string]$destName) {
    if (-not (Test-Path -LiteralPath $src)) { Write-Host "SKIP (missing): $src"; return }
    $dest = Join-Path $ARC $destName
    if (Test-Path -LiteralPath $dest) { Write-Host "SKIP (dest exists): $dest"; return }
    Move-Item -LiteralPath $src -Destination $dest
    $script:manifest += "$destName | $(Split-Path $src -Parent)"
    Write-Host "ARCHIVED: $src -> $dest"
}

# 1. Two old duplicate source copies (431 MB each, byte-identical count 1835 files,
#    explicitly retired by TC-001 "only active source tree"). MOVED, never deleted.
Archive-Move 'C:\Users\ASUS\Minecraft-Mods\01_PROJECTS\ThieuNienTayDu' 'OLD_COPY_01_PROJECTS_ThieuNienTayDu'
Archive-Move 'C:\Users\ASUS\ThieuNienTayDu' 'OLD_COPY_USERPROFILE_ThieuNienTayDu'

# 2. Superseded staging JARs: keep ONLY prompt7-rc7 (the RC7 baseline referenced by
#    docs) + the P3.1 current. Everything older (prompt1..rc6, visual-hub/quality
#    era) moves to archive. These are byte-reproducible from git history anyway.
$staging = Join-Path $WS 'STAGING'
$jarDir = Join-Path $ARC 'STAGING_JARS_SUPERSEDED'
New-Item -ItemType Directory -Path $jarDir -Force | Out-Null
$keep = @('ThieuNienTayDu-1.0.0-prompt7-rc7.jar',
          'ThieuNienTayDu-1.0.0-P3.1_20261220.jar')
Get-ChildItem -LiteralPath $staging -Filter '*.jar' | ForEach-Object {
    if ($keep -notcontains $_.Name) {
        Move-Item -LiteralPath $_.FullName -Destination (Join-Path $jarDir $_.Name)
        Write-Host "ARCHIVED JAR: $($_.Name)"
    }
}

# 3. Stale workspace world copy (WORLDS\TNTD_WORLD_V2_STAGING, level.dat 16/12) —
#    superseded by the QA profile world (baked 20/12). The manifest txt stays.
Archive-Move (Join-Path $WS 'WORLDS\TNTD_WORLD_V2_STAGING') 'STALE_WORLD_WORLDS_TNTD_WORLD_V2_STAGING'

# 4. Manifest + finish
Set-Content -LiteralPath (Join-Path $ARC 'ARCHIVE_MANIFEST.txt') -Value @"
ARCHIVE created 20/12/2026 by cleanup_archive_20261220.ps1
Nothing deleted — every entry MOVED here, restorable to its source path.
Reasons:
- OLD_COPY_*: two byte-identical retired source copies (TC-001 rule: single active source tree).
- STAGING_JARS_SUPERSEDED: pre-RC7 + visual-era candidates; RC7 + P3.1 kept.
- STALE_WORLD_*: 16/12 world copy superseded by QA world baked 20/12 (bakeCount=2).
"@
Get-Content (Join-Path $ARC 'ARCHIVE_MANIFEST.txt')
Write-Host "ARCHIVE SIZE: $((Get-ChildItem $ARC -Recurse -File | Measure-Object Length -Sum).Sum / 1MB -as [int]) MB"
