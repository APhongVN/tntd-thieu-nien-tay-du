<#
  build_and_deploy.ps1 (M089)
  1 lệnh build + test toàn bộ module Phong*, kiểm lint + repack pack,
  backup jar cũ, deploy sang P38_SMOKE_TEST, P27_TEST_READY, RELEASES\P28_STAGING_READY
  và cập nhật SHA256SUMS.txt.
#>
param(
  [switch]$SkipPack,
  [switch]$SkipTests
)
$ErrorActionPreference = 'Stop'
$root = 'C:\Users\ASUS\Desktop\TNTD_WORKSPACE'
$gradle = 'C:\Users\ASUS\.gradle\wrapper\dists\gradle-9.4.0-bin\lcvyxq3t37f6mx9miaydrrgs\gradle-9.4.0\bin\gradle.bat'
$bak = Join-Path $root ("BACKUPS\deploy_" + (Get-Date -Format 'yyyyMMdd-HHmmss'))
New-Item -ItemType Directory -Force -Path $bak | Out-Null

$modules = @(
  @{ dir = 'PhongCore'; jar = 'PhongCore-2.0.0.jar'; task = 'bundleJar' },
  @{ dir = 'PhongRpg'; jar = 'PhongRpg-2.0.0.jar'; task = 'jar' },
  @{ dir = 'PhongSkills'; jar = 'PhongSkills-1.0.0.jar'; task = 'jar' },
  @{ dir = 'PhongCraft'; jar = 'PhongCraft-1.0.0.jar'; task = 'jar' },
  @{ dir = 'PhongEconomy'; jar = 'PhongEconomy-1.0.0.jar'; task = 'jar' },
  @{ dir = 'PhongWorld'; jar = 'PhongWorld-1.0.0.jar'; task = 'jar' },
  @{ dir = 'PhongNpc'; jar = 'PhongNpc-1.0.0.jar'; task = 'jar' },
  @{ dir = 'PhongBoss'; jar = 'PhongBoss-1.0.0.jar'; task = 'jar' },
  @{ dir = 'PhongBot'; jar = 'PhongBot-1.0.0.jar'; task = 'jar' },
  @{ dir = 'PhongOps'; jar = 'PhongOps-1.0.0.jar'; task = 'jar' }
)

foreach ($m in $modules) {
  $pdir = Join-Path $root "PROJECTS\$($m.dir)"
  if (-not (Test-Path $pdir)) { Write-Host "SKIP missing $pdir"; continue }
  $tasks = if ($SkipTests) { ,@($m.task) } else { @('test', $m.task) }
  Write-Host "=== BUILD $($m.dir) ($($tasks -join ' ')) ==="
  if ($SkipTests) { & $gradle -p $pdir $m.task --no-daemon } else { & $gradle -p $pdir test $m.task --no-daemon }
  if ($LASTEXITCODE -ne 0) { throw "BUILD FAILED: $($m.dir)" }
}

if (-not $SkipPack) {
  Write-Host '=== REPACK & VALIDATE PACK ==='
  python (Join-Path $root 'SCRIPTS\p34_repack_pack.py')
  if ($LASTEXITCODE -ne 0) { throw 'REPACK FAILED' }
  python (Join-Path $root 'SCRIPTS\validate_pack.py')
  if ($LASTEXITCODE -ne 0) { throw 'VALIDATE_PACK FAILED' }
}

Write-Host '=== LINT UI TEXT ==='
python (Join-Path $root 'SCRIPTS\lint_ui_text.py') --strict
if ($LASTEXITCODE -ne 0) { throw 'LINT_UI_TEXT FAILED' }

$dests = @(
  (Join-Path $root 'STAGING\P38_SMOKE_TEST\plugins'),
  (Join-Path $root 'STAGING\P27_TEST_READY\plugins'),
  (Join-Path $root 'RELEASES\P28_STAGING_READY')
)
foreach ($m in $modules) {
  $src = Join-Path $root "PROJECTS\$($m.dir)\build\libs\$($m.jar)"
  if (-not (Test-Path $src)) { continue }
  $old = Join-Path $dests[0] $m.jar
  if (Test-Path $old) { Copy-Item -Force $old (Join-Path $bak $m.jar) }
  foreach ($d in $dests) {
    if (Test-Path $d) { Copy-Item -Force $src (Join-Path $d $m.jar) }
  }
}

$relDir = Join-Path $root 'RELEASES\P28_STAGING_READY'
$lines = Get-ChildItem -LiteralPath $relDir -File | Where-Object { $_.Name -ne 'SHA256SUMS.txt' } | Sort-Object Name | ForEach-Object {
  "$((Get-FileHash -Algorithm SHA256 -LiteralPath $_.FullName).Hash.ToLower())  $($_.Name)"
}
Set-Content -LiteralPath (Join-Path $relDir 'SHA256SUMS.txt') -Value $lines -Encoding UTF8
Write-Host "ALL_DONE backup=$bak"
