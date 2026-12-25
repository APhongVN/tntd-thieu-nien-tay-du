# probe_mod_command_overlap.ps1
# BLK-14: thay vì đoán/đợi click trong game, đọc THẲNG bytecode của mod để lấy danh sách
# lệnh mà mỗi mod đăng ký (Fabric: CommandRegistrationCallback + Commands.literal("...")).
# javap in mỗi chuỗi literal dưới dạng "// String <ten>", đủ chính xác để giao với lệnh TNTD.
param(
    [string]$ModsDir = 'C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\TNTD_MapMoi_20261217\minecraft\mods',
    [string]$Csv = 'C:\Users\ASUS\Desktop\TNTD_WORKSPACE\DOCUMENTATION\QA_MODMANIFEST_MAPMOI_20261220.csv',
    [string[]]$Targets = @('essential_commands','antilog','phongcheckprofiles','noobtrade','trade'),
    [string]$TntdJar = 'C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\TNTD_MapMoi_20261217\minecraft\mods\ThieuNienTayDu-1.0.0.jar'
)
$ErrorActionPreference = 'Continue'
$jdk  = 'C:\Program Files\Java\jdk-21.0.12\bin'
$work = Join-Path $env:TEMP ('p8_overlap_' + (Get-Random))
New-Item -ItemType Directory -Force -Path $work | Out-Null

function Get-CommandsFromJar([string]$jarPath, [string]$outDir) {
    if (-not (Test-Path $jarPath)) { return @() }
    if (Test-Path $outDir) { Remove-Item $outDir -Recurse -Force -ErrorAction SilentlyContinue }
    New-Item -ItemType Directory -Force -Path $outDir | Out-Null
    # jar xf giải nén vào cwd -> bắt buộc Push-Location TRƯỚC khi giải nén
    Push-Location $outDir
    try {
        & (Join-Path $jdk 'jar.exe') xf $jarPath 2>&1 | Out-Null
        $classes = Get-ChildItem -Recurse -Filter '*.class' -ErrorAction SilentlyContinue
        # Chỉ lớp nào tham gia CommandRegistrationCallback mới đăng ký lệnh máy chủ
        $cands = @()
        foreach ($c in $classes) {
            $bytes = [System.IO.File]::ReadAllBytes($c.FullName)
            $txt = [System.Text.Encoding]::ASCII.GetString($bytes)
            if ($txt -match 'CommandRegistrationCallback|ClientCommandRegistrationCallback') {
                $rel = $c.FullName.Substring($outDir.Length + 1)
                $cls = ($rel -replace '\.class$', '') -replace '\\', '.'
                $cands += $cls
            }
        }
        $found = New-Object System.Collections.Generic.HashSet[string]
        foreach ($cls in $cands) {
            $dis = & (Join-Path $jdk 'javap.exe') -c -p -cp $outDir $cls 2>&1
            foreach ($m in [regex]::Matches(($dis -join "`n"), '// String ([A-Za-z][A-Za-z0-9_\-]{1,15})\b')) {
                $s = $m.Groups[1].Value
                if ($s -cmatch '^[a-z][a-z0-9_\-]*$') { [void]$found.Add($s) }
            }
        }
        return @($found)
    } finally { Pop-Location }
}

function Get-ModMeta([string]$jarPath) {
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    try {
        $z = [System.IO.Compression.ZipFile]::OpenRead($jarPath)
        $e = $z.Entries | Where-Object { $_.FullName -eq 'fabric.mod.json' -or $_.FullName -eq 'quilt.mod.json' } | Select-Object -First 1
        if (-not $e) { $z.Dispose(); return $null }
        $sr = New-Object System.IO.StreamReader($e.Open())
        $raw = $sr.ReadToEnd(); $sr.Close(); $z.Dispose()
        return $raw
    } catch { return $null }
}

$rows = Import-Csv -Path $Csv
Write-Output '================ BLK-14: static command-overlap probe ================'
$perMod = @{}
foreach ($t in $Targets) {
    $m = $rows | Where-Object { $_.mod_id -eq $t } | Select-Object -First 1
    if (-not $m) { Write-Output ("--- " + $t + ": NOT in QA manifest (skipped)"); continue }
    $jar = Join-Path $ModsDir $m.filename
    $meta = Get-ModMeta $jar
    $env2 = 'unknown'
    if ($meta -match '"environment"\s*:\s*"([^"]+)"') { $env2 = $Matches[1] }
    $cmds = Get-CommandsFromJar $jar (Join-Path $work $t)
    $perMod[$t] = @($cmds)
    Write-Output ('--- ' + $t + ' | file=' + $m.filename + ' | enabled=' + $m.enabled + ' | env=' + $env2)
    Write-Output ('    classes-with-cmd-callback -> literals: ' + (@($cmds).Count))
    if (@($cmds).Count -gt 0) { Write-Output ('    ' + ((@($cmds) | Sort-Object) -join ' ')) }
}

$tntd = Get-CommandsFromJar $TntdJar (Join-Path $work 'tntd')
Write-Output ('--- TNTD (candidate P6B) literals: ' + (@($tntd).Count))
Write-Output ('    ' + ((@($tntd) | Sort-Object) -join ' '))

Write-Output '================ INTERSECTION ================'
$total = 0
foreach ($t in $perMod.Keys) {
    $ov = @($perMod[$t] | Where-Object { $tntd -contains $_ })
    if ($ov.Count -gt 0) {
        Write-Output ($t + '  CONFLICT: ' + (($ov | Sort-Object) -join ' '))
        $total += $ov.Count
    } else {
        Write-Output ($t + '  no shared command literal')
    }
}
Write-Output ('TOTAL shared literals = ' + $total)
Remove-Item $work -Recurse -Force -ErrorAction SilentlyContinue
Write-Output 'PROBE DONE'
