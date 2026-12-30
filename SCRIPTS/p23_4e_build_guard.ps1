<#
  p23_4e_build_guard.ps1 — P23.4-E: build PhongGuard 2.0.0 bang Java 25.
#>
param([string]$Version = '2.0.0')

$ErrorActionPreference = 'Stop'
$root = 'C:\Users\ASUS\Desktop\TNTD_WORKSPACE'
$srv  = Join-Path $root 'SERVER_PAPER'
$jd   = 'C:\Program Files\Java\jdk-25.0.4\bin'
$src  = Join-Path $srv 'src\main\java\vn\tntd\guard'
$res  = Join-Path $srv 'build\guard_res'
$out  = Join-Path $srv 'build\classes_guard'
$jarDir = Join-Path $srv 'build\jar_guard'
$jarOut = Join-Path $srv 'build\PhongGuard-2.0.0.jar'

$cp = @()
$cp += (Join-Path $srv 'phong\libs\paper-api.jar')
$cp += (Get-ChildItem -LiteralPath (Join-Path $srv 'libraries') -Recurse -Filter *.jar | ForEach-Object { $_.FullName })
$cp += (Get-ChildItem -LiteralPath (Join-Path $srv 'plugins') -Filter 'PlaceholderAPI-*.jar' | ForEach-Object { $_.FullName })
$stagingPlugins = Join-Path $root 'STAGING\P27_TEST_READY\plugins'
if (Test-Path -LiteralPath $stagingPlugins) {
    $cp += (Get-ChildItem -LiteralPath $stagingPlugins -Filter 'grimac-*.jar' | ForEach-Object { $_.FullName })
    $cp += (Get-ChildItem -LiteralPath $stagingPlugins -Filter 'PhongCore-*.jar' | ForEach-Object { $_.FullName })
}
$cp += (Get-ChildItem -LiteralPath (Join-Path $srv 'versions') -Recurse -Filter *.jar | ForEach-Object { $_.FullName })
$cpStr = ($cp -join ';')

if (Test-Path -LiteralPath $out) { Remove-Item -LiteralPath $out -Recurse -Force }
New-Item -ItemType Directory -Force -Path $out | Out-Null
if (Test-Path -LiteralPath $jarDir) { Remove-Item -LiteralPath $jarDir -Recurse -Force }
New-Item -ItemType Directory -Force -Path $jarDir | Out-Null

$files = Get-ChildItem -LiteralPath $src -Filter *.java | ForEach-Object { $_.FullName }
$argsFile = Join-Path $srv 'build\javac_guard.txt'
$lines = @('-encoding', 'UTF-8', '-cp', ('"' + ($cpStr -replace '\\','/') + '"'), '-d', ('"' + ($out -replace '\\','/') + '"'))
$lines += ($files | ForEach-Object { '"' + ($_ -replace '\\','/') + '"' })
$lines | Set-Content -LiteralPath $argsFile -Encoding ASCII
Write-Output ("args file: " + $argsFile + " (" + $files.Count + " java files)")

$ErrorActionPreference = 'Continue'
& (Join-Path $jd 'javac.exe') "@$argsFile" 2>&1 | Tee-Object -Variable out1 | Out-Null
$code = $LASTEXITCODE
$ErrorActionPreference = 'Stop'
if ($code -ne 0) {
    Write-Output ("JAVAC FAILED (exit " + $code + "):")
    $out1 | Select-Object -First 30 | ForEach-Object { Write-Output ("  " + $_) }
    exit 1
}
Write-Output 'javac OK'

Copy-Item -LiteralPath (Join-Path $out 'vn') -Destination $jarDir -Recurse -Force
Copy-Item -LiteralPath (Join-Path $res 'plugin.yml') -Destination (Join-Path $jarDir 'plugin.yml') -Force
Copy-Item -LiteralPath (Join-Path $res 'config.yml') -Destination (Join-Path $jarDir 'config.yml') -Force

& (Join-Path $jd 'jar.exe') cf $jarOut -C $jarDir . 2>&1 | Out-Null
if ($LASTEXITCODE -ne 0) { Write-Output 'JAR FAILED'; exit 1 }
Write-Output ("JAR: " + $jarOut)
Write-Output ("size=" + (Get-Item -LiteralPath $jarOut).Length)
Write-Output ("sha256=" + (Get-FileHash -Algorithm SHA256 -LiteralPath $jarOut).Hash)
