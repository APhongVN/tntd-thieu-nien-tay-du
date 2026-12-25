<#
  p23_4d_build_phongcore.ps1 — P23.4-D: build PhongCore 1.1.0 bang Java 25.
#>
param([string]$Version = '1.1.0')

$ErrorActionPreference = 'Stop'
$root = 'C:\Users\ASUS\Desktop\TNTD_WORKSPACE'
$srv  = Join-Path $root 'SERVER_PAPER'
$jd   = 'C:\Program Files\Java\jdk-25.0.4\bin'
$pc   = Join-Path $srv 'phong\plugin\PhongCore'
$src  = Join-Path $pc 'src\main\java'
$build = Join-Path $pc 'build'
$out  = Join-Path $build 'classes_v110'
$jarDir = Join-Path $build 'jar_v110'
$jarOut = Join-Path $build ("PhongCore-$Version.jar")

$cp = @()
$cp += (Join-Path $srv 'phong\libs\paper-api.jar')
$cp += (Get-ChildItem -LiteralPath (Join-Path $srv 'libraries') -Recurse -Filter *.jar | ForEach-Object { $_.FullName })
$cp += (Get-ChildItem -LiteralPath (Join-Path $srv 'versions') -Recurse -Filter *.jar | ForEach-Object { $_.FullName })
$cpStr = ($cp -join ';')

if (Test-Path -LiteralPath $out) { Remove-Item -LiteralPath $out -Recurse -Force }
New-Item -ItemType Directory -Force -Path $out | Out-Null
if (Test-Path -LiteralPath $jarDir) { Remove-Item -LiteralPath $jarDir -Recurse -Force }
New-Item -ItemType Directory -Force -Path $jarDir | Out-Null

$files = Get-ChildItem -LiteralPath $src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
$argsFile = Join-Path $build 'javac_v110.txt'
$cpFwd  = $cpStr -replace '\\', '/'
$outFwd = $out   -replace '\\', '/'
$lines = @('-encoding', 'UTF-8', '-cp', ('"' + $cpFwd + '"'), '-d', ('"' + $outFwd + '"'))
$lines += ($files | ForEach-Object { '"' + ($_ -replace '\\', '/') + '"' })
Set-Content -LiteralPath $argsFile -Value $lines -Encoding UTF8
$raw = [IO.File]::ReadAllBytes($argsFile)
if ($raw.Length -ge 3 -and $raw[0] -eq 0xEF -and $raw[1] -eq 0xBB -and $raw[2] -eq 0xBF) {
    [IO.File]::WriteAllBytes($argsFile, $raw[3..($raw.Length - 1)])
    Write-Output 'BOM removed'
}
Write-Output "args file: $argsFile ($($files.Count) java files)"

$ErrorActionPreference = 'Continue'
& (Join-Path $jd 'javac.exe') "@$argsFile" 2>&1 | Tee-Object -Variable javacOut | Out-Null
$javacExit = $LASTEXITCODE
$ErrorActionPreference = 'Stop'
if ($javacExit -ne 0) {
    Write-Output "JAVAC FAILED (exit $javacExit):"
    $javacOut | Select-Object -First 40 | ForEach-Object { Write-Output "  $_" }
    exit 1
}
Write-Output 'javac OK'

Copy-Item -LiteralPath (Join-Path $out 'vn') -Destination $jarDir -Recurse -Force
Copy-Item -LiteralPath (Join-Path $pc 'src\main\resources\plugin.yml') -Destination (Join-Path $jarDir 'plugin.yml') -Force
Copy-Item -LiteralPath (Join-Path $pc 'src\main\resources\config.yml') -Destination (Join-Path $jarDir 'config.yml') -Force
& (Join-Path $jd 'jar.exe') cf $jarOut -C $jarDir . 2>&1 | Out-Null
if ($LASTEXITCODE -ne 0) { Write-Output 'JAR FAILED'; exit 1 }
Write-Output ("JAR: " + $jarOut)
Write-Output ("size=" + (Get-Item -LiteralPath $jarOut).Length)
Write-Output ("sha256=" + (Get-FileHash -Algorithm SHA256 -LiteralPath $jarOut).Hash)
