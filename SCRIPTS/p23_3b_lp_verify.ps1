<#
  p23_3b_lp_verify.ps1 - P23.3b (A_PhongVN)
  Boot server, kiem tra quyen LuckPerms cua owner + A_PhongVN, roi stop sach.
#>
$ErrorActionPreference = 'Stop'
$console = Join-Path $PSScriptRoot 'paper_console.ps1'
$cmds = @(
    'lp user A_PhongVN info',
    'lp user 8c43efd2-3a09-39bc-877e-2293485f9c3f info',
    'lp group owner info',
    'tuvi top'
)
& $console -Commands $cmds -Tag 'p23_3b_lpverify' -BootTimeoutSec 300 -DelayMs 1800
