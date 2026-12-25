# probe_tntd_name_collisions.ps1
# Quét MỌI mod đang bật trong QA instance: mod nào chứa cùng tên lệnh gốc với TNTD?
# Bước 1: quét bytes class (nhanh) tìm tên lệnh TNTD xuất hiện như chuỗi hằng.
# Bước 2: chỉ với JAR có ứng viên, javap các lớp đăng ký lệnh để xác nhận literal gốc.
$ErrorActionPreference = 'Continue'
$tntdRoots = @('ah','arena','bal','baltop','boss','bossconfig','bossconfiggui','capbac','castskill',
 'chontuong','claim','clan','cleanup','clearcd','daily','dailyquest','dailyquestgui','dailyreward',
 'day','delhome','dropchest','ec','fly','give','gmc','help','helpbook','hero','hieuung','home',
 'homes','hoso','itemedit','itemeditgui','kho','kiepnan','kynang','logout','lp','money','night',
 'noon','npc','npcconfig','npcquest','pay','pet','profile','pvp','quest','rain','reload','resetcd',
 'resetskill','rtp','score','sethero','sethome','setxp','shop','skill','spawnboss','spawnnpcquest',
 'spawnnpctrade','stats','sun','survival','tntdgive','tophero','trade','tradeadmin','tranphap',
 'treasure','tutorial','tythi','view','aura','tuvi','toc','chontoc','chonnghe','tntdrace','tntdsec')
$modsDir = 'C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\TNTD_MapMoi_20261217\minecraft\mods'
$jdk = 'C:\Program Files\Java\jdk-21.0.12\bin'
$work = Join-Path $env:TEMP ('p11_collide_' + (Get-Random))
New-Item -ItemType Directory -Force -Path $work | Out-Null
Add-Type -AssemblyName System.IO.Compression.FileSystem

$jars = Get-ChildItem $modsDir -Filter '*.jar' | Where-Object { $_.Name -notmatch 'ThieuNienTayDu' }
Write-Output ('scanning ' + $jars.Count + ' jars against ' + $tntdRoots.Count + ' TNTD command names')
$report = @()
foreach ($j in $jars) {
  try {
    $z = [System.IO.Compression.ZipFile]::OpenRead($j.FullName)
    $entries = $z.Entries | Where-Object { $_.FullName -like '*.class' -and $_.FullName -notlike '*META-INF/jars/*' }
    $hitClasses = New-Object System.Collections.Generic.List[string]
    $hitNames = New-Object System.Collections.Generic.HashSet[string]
    foreach ($e in $entries) {
      $s = $e.Open()
      $ms = New-Object System.IO.MemoryStream
      $s.CopyTo($ms); $s.Close()
      $txt = [System.Text.Encoding]::ASCII.GetString($ms.ToArray())
      if ($txt -notmatch 'CommandRegistrationCallback|ClientCommandRegistrationCallback') { continue }
      $ms.Dispose()
      foreach ($n in $tntdRoots) {
        # trong constant pool, chuỗi ngắn như "lp" xuất hiện riêng lẻ; đòi hỏi không dính ký tự chữ xung quanh
        if ($txt -match ('(?<![A-Za-z0-9_])' + [regex]::Escape($n) + '(?![A-Za-z0-9_])')) {
          [void]$hitNames.Add($n); $hitClasses.Add($e.FullName)
        }
      }
    }
    $z.Dispose()
    if ($hitNames.Count -gt 0) {
      $report += [pscustomobject]@{ Jar = $j.Name; Names = (@($hitNames) | Sort-Object) -join ' '; Classes = $hitClasses.Count }
    }
  } catch { $report += [pscustomobject]@{ Jar = $j.Name; Names = 'ERR ' + $_.Exception.Message; Classes = 0 } }
}
Write-Output '=== jars whose command-callback classes contain TNTD command names (byte scan, verify with javap) ==='
foreach ($r in $report) { Write-Output ($r.Jar + ' | ' + $r.Names) }
Remove-Item $work -Recurse -Force -ErrorAction SilentlyContinue
Write-Output 'SCAN DONE'
