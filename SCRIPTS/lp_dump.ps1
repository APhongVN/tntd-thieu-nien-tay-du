<#
  lp_dump.ps1 — P22 (A_PhongVN). Doc file export c?a LuckPerms (.json.gz) va in ra
  danh sach group + parent + permission de KIEM CHUNG (khong doan).
  Vi du: & .\lp_dump.ps1 -File 'p22_groups2.json.json.gz'
#>
param(
    [Parameter(Mandatory=$true)][string]$File,
    [string]$LpDir = 'C:\Users\ASUS\Desktop\TNTD_WORKSPACE\SERVER_PAPER\plugins\LuckPerms'
)
$path = if (Test-Path $File) { $File } else { Join-Path $LpDir $File }
if (-not (Test-Path $path)) { throw "Khong tim thay: $path" }

$ms = New-Object IO.MemoryStream(,[IO.File]::ReadAllBytes($path))
$gz = New-Object IO.Compression.GzipStream($ms,[IO.Compression.CompressionMode]::Decompress)
$sr = New-Object IO.StreamReader($gz)
$json = $sr.ReadToEnd(); $sr.Close()
$o = $json | ConvertFrom-Json

Write-Output "=== GROUPS ($(($o.groups.PSObject.Properties | Measure-Object).Count)) ==="
foreach ($g in $o.groups.PSObject.Properties) {
    $v = $g.Value
    $parents = if ($v.parents) { ($v.parents | ForEach-Object { $_.group }) -join ', ' } else { '(none)' }
    $perms = if ($v.permissions) { ($v.permissions | ForEach-Object { $_.name }) -join ', ' } else { '' }
    Write-Output ("{0,-12} weight={1,-5} parents=[{2}] perms=[{3}]" -f $g.Name, $v.weight, $parents, $perms)
}
Write-Output "=== TRACKS ==="
if ($o.tracks) { $o.tracks.PSObject.Properties | ForEach-Object { "{0}: {1}" -f $_.Name, (($_.Value.groups) -join ' -> ') } } else { '(none)' }
Write-Output "=== USERS ==="
if ($o.users -and $o.users.PSObject.Properties) { $o.users.PSObject.Properties | ForEach-Object { "{0}: primary={1} parents=[{2}]" -f $_.Name, $_.Value.primaryGroup, (($_.Value.parents | ForEach-Object { $_.group }) -join ',') } } else { '(none)' }
