<#
  p23_4d_build_bridge.ps1 — P23.4-D: build TntdRpgBridge 1.3.0 b?ng Java 25.
  Tao file args javac moi (duong dan workspace hien tai), javac, dong goi jar.
#>
param([string]$Version = '1.3.0')

$ErrorActionPreference = 'Stop'
$root = 'C:\Users\ASUS\Desktop\TNTD_WORKSPACE'
$srv  = Join-Path $root 'SERVER_PAPER'
$jd   = 'C:\Program Files\Java\jdk-25.0.4\bin'
$build = Join-Path $srv 'build'
$src  = Join-Path $srv 'src\main\java\vn\tntd\bridge'
$out  = Join-Path $build "classes_v130"
$jarDir = Join-Path $build 'jar_v130'
$jarOut = Join-Path $build ("TntdRpgBridge-$Version.jar")

# classpath: paper-api + libraries + plugins (cho worldguard/worldedit/mythicmobs)
$cp = @()
$cp += (Join-Path $srv 'phong\libs\paper-api.jar')
$cp += (Get-ChildItem -LiteralPath (Join-Path $srv 'libraries') -Recurse -Filter *.jar | ForEach-Object { $_.FullName })
$cp += (Get-ChildItem -LiteralPath (Join-Path $srv 'plugins') -Filter *.jar | ForEach-Object { $_.FullName })
$cp += (Get-ChildItem -LiteralPath (Join-Path $srv 'versions') -Recurse -Filter *.jar | ForEach-Object { $_.FullName })
$cpStr = ($cp -join ';')

if (Test-Path -LiteralPath $out) { Remove-Item -LiteralPath $out -Recurse -Force }
New-Item -ItemType Directory -Force -Path $out | Out-Null
if (Test-Path -LiteralPath $jarDir) { Remove-Item -LiteralPath $jarDir -Recurse -Force }
New-Item -ItemType Directory -Force -Path $jarDir | Out-Null

$files = Get-ChildItem -LiteralPath $src -Filter *.java | ForEach-Object { $_.FullName }

$argsFile = Join-Path $build 'javac_v130.txt'
# javac an dau \ trong argfile -> phai doi sang forward slash
$cpFwd  = $cpStr   -replace '\\', '/'
$outFwd = $out     -replace '\\', '/'
$lines = @('-encoding', 'UTF-8', '-cp', ('"' + $cpFwd + '"'), '-d', ('"' + $outFwd + '"'))
$lines += ($files | ForEach-Object { '"' + ($_ -replace '\\', '/') + '"' })
Set-Content -LiteralPath $argsFile -Value $lines -Encoding UTF8
# Bo BOM: PowerShell 5.1 Set-Content -Encoding UTF8 luon ghi BOM -> javac bao "invalid flag"
$raw = [IO.File]::ReadAllBytes($argsFile)
if ($raw.Length -ge 3 -and $raw[0] -eq 0xEF -and $raw[1] -eq 0xBB -and $raw[2] -eq 0xBF) {
    [IO.File]::WriteAllBytes($argsFile, $raw[3..($raw.Length - 1)])
    Write-Output 'BOM removed from args file'
}
Write-Output "args file: $argsFile ($($files.Count) java files)"

$ErrorActionPreference = 'Continue'
& (Join-Path $jd 'javac.exe') "@$argsFile" 2>&1 | Tee-Object -Variable javacOut | Out-Null
$javacExit = $LASTEXITCODE
$ErrorActionPreference = 'Stop'
if ($javacExit -ne 0) {
    Write-Output "JAVAC FAILED (exit $javacExit):"
    $javacOut | Select-Object -First 30 | ForEach-Object { Write-Output "  $_" }
    exit 1
}
Write-Output "javac OK"
if ($javacOut) { $javacOut | Select-Object -First 5 | ForEach-Object { Write-Output ("  note: " + $_) } }

# copy classes + plugin.yml -> jar_v130
Copy-Item -LiteralPath (Join-Path $out 'vn') -Destination $jarDir -Recurse -Force
Copy-Item -LiteralPath (Join-Path $build 'server_plugin.yml') -Destination (Join-Path $jarDir 'plugin.yml') -Force

& (Join-Path $jd 'jar.exe') cf $jarOut -C $jarDir . 2>&1 | Out-Null
if ($LASTEXITCODE -ne 0) { Write-Output 'JAR FAILED'; exit 1 }
Write-Output ("JAR: " + $jarOut)
Write-Output ("size=" + (Get-Item -LiteralPath $jarOut).Length)
Write-Output ("sha256=" + (Get-FileHash -Algorithm SHA256 -LiteralPath $jarOut).Hash)
