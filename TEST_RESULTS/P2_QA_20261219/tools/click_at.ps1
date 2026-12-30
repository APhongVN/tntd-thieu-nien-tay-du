param(
  [Parameter(Mandatory=$true)][double]$NX,
  [Parameter(Mandatory=$true)][double]$NY,
  [switch]$NoClick
)
# NX/NY are fractions (0..1) measured on the captured client image (capture_window.ps1 output).
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class MClick2 {
  [DllImport("user32.dll")] public static extern bool SetCursorPos(int x, int y);
  [DllImport("user32.dll")] public static extern void mouse_event(uint f, uint dx, uint dy, uint d, UIntPtr e);
  [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr h);
  [DllImport("user32.dll")] public static extern IntPtr GetForegroundWindow();
  [DllImport("user32.dll")] public static extern bool GetClientRect(IntPtr h, out R r);
  [DllImport("user32.dll")] public static extern bool GetWindowRect(IntPtr h, out R r);
  [DllImport("user32.dll")] public static extern bool ClientToScreen(IntPtr h, ref P p);
  [StructLayout(LayoutKind.Sequential)] public struct R { public int L, T, Rt, B; }
  [StructLayout(LayoutKind.Sequential)] public struct P { public int X, Y; }
}
"@
$mc = Get-Process | Where-Object { $_.MainWindowTitle -like 'Minecraft*' } | Select-Object -First 1
if (-not $mc) { Write-Output 'NO_MINECRAFT_WINDOW'; exit 2 }
$h = $mc.MainWindowHandle
if ([MClick2]::GetForegroundWindow() -ne $h) { [void][MClick2]::SetForegroundWindow($h); Start-Sleep -Milliseconds 500 }
$cr = New-Object MClick2+R
[void][MClick2]::GetWindowRect($h, [ref]$cr)
$origin = New-Object MClick2+P
$origin.X = $cr.L; $origin.Y = $cr.T
$cw = $cr.Rt - $cr.L
$ch = $cr.B - $cr.T
$cx = $origin.X + [int]($NX * $cw)
$cy = $origin.Y + [int]($NY * $ch)
Write-Output "window rect=($($origin.X),$($origin.Y)) size=${cw}x${ch} target=($cx,$cy)"
if (-not $NoClick) {
  [void][MClick2]::SetCursorPos($cx, $cy)
  Start-Sleep -Milliseconds 180
  [MClick2]::mouse_event(0x0002, 0, 0, 0, [UIntPtr]::Zero)
  Start-Sleep -Milliseconds 60
  [MClick2]::mouse_event(0x0004, 0, 0, 0, [UIntPtr]::Zero)
  Write-Output "clicked"
}

