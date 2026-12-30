<#
  tntd_watchdog.ps1 (P44)
  Tự động chạy Paper 1.21.11 + sao lưu 12h đêm + sao lưu khẩn cấp khi sập + tự restart an toàn.
#>
param(
  [string]$ServerDir = 'C:\Users\ASUS\Desktop\TNTD_WORKSPACE\STAGING\P38_SMOKE_TEST',
  [string]$BackupRoot = 'C:\Users\ASUS\Desktop\TNTD_WORKSPACE\BACKUPS\AUTO',
  [string]$JavaExe = 'C:\Program Files\Java\jdk-25.0.4\bin\java.exe',
  [switch]$DryRun
)
$ErrorActionPreference = 'Stop'
New-Item -ItemType Directory -Force -Path $BackupRoot | Out-Null

function Invoke-TntdBackup([string]$Tag) {
  $stamp = Get-Date -Format 'yyyyMMdd-HHmmss'
  $dst = Join-Path $BackupRoot "${Tag}_${stamp}"
  New-Item -ItemType Directory -Force -Path $dst | Out-Null
  $targets = @('plugins\PhongCore\phong.db', 'plugins\LuckPerms\luckperms-h2-v2.mv.db', 'world_hub', 'world', 'world_hoa_qua_son', 'world_long_cung', 'world_dia_phu', 'world_thien_dinh', 'world_tay_thien')
  foreach ($t in $targets) {
    $src = Join-Path $ServerDir $t
    if (Test-Path $src) {
      Copy-Item -Recurse -Force $src (Join-Path $dst (Split-Path $t -Leaf))
    }
  }
  Write-Host "[TNTD-Watchdog] Đã sao lưu -> $dst"
}

if ($DryRun) {
  Write-Host "[TNTD-Watchdog] DryRun OK: ServerDir=$ServerDir BackupRoot=$BackupRoot"
  exit 0
}

$lastNightBackup = ''
while ($true) {
  $nowDay = Get-Date -Format 'yyyy-MM-dd'
  $hour = (Get-Date).Hour
  if ($hour -eq 0 -and $lastNightBackup -ne $nowDay) {
    Invoke-TntdBackup 'midnight'
    $lastNightBackup = $nowDay
  }
  Write-Host "[TNTD-Watchdog] Khởi động Paper 1.21.11..."
  $proc = Start-Process -FilePath $JavaExe -ArgumentList '-Xms2G','-Xmx4G','-XX:+UseG1GC','-jar','paper-1.21.11-133.jar','nogui' -WorkingDirectory $ServerDir -Wait -PassThru -NoNewWindow
  if ($proc.ExitCode -ne 0) {
    Write-Host "[TNTD-Watchdog] PHÁT HIỆN SẬP (exit=$($proc.ExitCode)) — sao lưu khẩn cấp!"
    Invoke-TntdBackup 'crash'
  }
  Start-Sleep -Seconds 5
}
