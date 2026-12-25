<#
  p23_3_boot_verify.ps1 - P23.3 (A_PhongVN)
  Boot server headless, chay cac lenh console can kiem chung sau khi di chuyen workspace,
  roi stop sach se. Goi paper_console.ps1 voi mang -Commands dung chuan.
#>
$ErrorActionPreference = 'Stop'
$console = Join-Path $PSScriptRoot 'paper_console.ps1'
$cmds = @('tuvi top', 'plugins')
& $console -Commands $cmds -Tag 'p23_3_bootverify3' -BootTimeoutSec 300 -DelayMs 1500
