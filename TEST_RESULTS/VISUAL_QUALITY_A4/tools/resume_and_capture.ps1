param(
  [Parameter(Mandatory=$true)][string]$OutFile,
  [switch]$SendEsc,
  [int]$FocusTries = 25
)
Add-Type -AssemblyName System.Windows.Forms
Add-Type -AssemblyName System.Drawing
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class RC {
  [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr h);
  [DllImport("user32.dll")] public static extern bool BringWindowToTop(IntPtr h);
  [DllImport("user32.dll")] public static extern bool ShowWindow(IntPtr h, int n);
  [DllImport("user32.dll")] public static extern IntPtr GetForegroundWindow();
  [DllImport("user32.dll")] public static extern uint GetWindowThreadProcessId(IntPtr h, out uint pid);
  [DllImport("user32.dll")] public static extern bool AttachThreadInput(uint a, uint b, bool f);
  [DllImport("user32.dll")] public static extern bool SetWindowPos(IntPtr h, IntPtr after, int x, int y, int cx, int cy, uint flags);
  [DllImport("user32.dll")] public static extern void keybd_event(byte vk, byte scan, uint flags, UIntPtr extra);
  [DllImport("user32.dll")] public static extern bool GetWindowRect(IntPtr h, out R r);
  [DllImport("user32.dll")] public static extern bool SetCursorPos(int x, int y);
  [DllImport("user32.dll")] public static extern void mouse_event(uint f, uint dx, uint dy, uint d, UIntPtr e);
  [DllImport("kernel32.dll")] public static extern uint GetCurrentThreadId();
  [StructLayout(LayoutKind.Sequential)] public struct R { public int L, T, Rt, B; }
}
"@
$mc = Get-Process | Where-Object { $_.MainWindowTitle -like 'Minecraft*' } | Select-Object -First 1
if (-not $mc) { Write-Output 'NO_MINECRAFT_WINDOW'; exit 2 }
$h = $mc.MainWindowHandle
$pidTmp = 0
$targetTid = [RC]::GetWindowThreadProcessId($h, [ref]$pidTmp)
$curTid = [RC]::GetCurrentThreadId()
for ($i = 0; $i -lt $FocusTries -and [RC]::GetForegroundWindow() -ne $h; $i++) {
  [RC]::keybd_event(0x12, 0, 0, [UIntPtr]::Zero); [RC]::keybd_event(0x12, 0, 2, [UIntPtr]::Zero)
  [void][RC]::ShowWindow($h, 9)
  [void][RC]::AttachThreadInput($curTid, $targetTid, $true)
  [void][RC]::BringWindowToTop($h)
  [void][RC]::SetForegroundWindow($h)
  [void][RC]::AttachThreadInput($curTid, $targetTid, $false)
  [void][RC]::SetWindowPos($h, [IntPtr]::Zero, 0, 0, 0, 0, 0x0003)
  $r = New-Object RC+R
  if ([RC]::GetWindowRect($h, [ref]$r)) {
    [void][RC]::SetCursorPos([int](($r.L + $r.Rt) / 2), [int](($r.T + $r.B) / 2))
    [RC]::mouse_event(0x0002, 0, 0, 0, [UIntPtr]::Zero); [RC]::mouse_event(0x0004, 0, 0, 0, [UIntPtr]::Zero)
  }
  Start-Sleep -Milliseconds 200
}
if ([RC]::GetForegroundWindow() -ne $h) { Write-Output 'FOCUS_FAILED'; exit 3 }
if ($SendEsc) {
  # leave the pause menu (singleplayer pauses on lost focus) without leaving the world
  [RC]::keybd_event(0x1B, 0, 0, [UIntPtr]::Zero); Start-Sleep -Milliseconds 40
  [RC]::keybd_event(0x1B, 0, 2, [UIntPtr]::Zero)
  Start-Sleep -Milliseconds 900
  # click inside the window so the mouse is grabbed again
  $r0 = New-Object RC+R
  [void][RC]::GetWindowRect($h, [ref]$r0)
  [void][RC]::SetCursorPos([int](($r0.L + $r0.Rt) / 2), [int](($r0.T + $r0.B) / 2))
  [RC]::mouse_event(0x0002, 0, 0, 0, [UIntPtr]::Zero); [RC]::mouse_event(0x0004, 0, 0, 0, [UIntPtr]::Zero)
  Start-Sleep -Milliseconds 900
}
$r2 = New-Object RC+R
[void][RC]::GetWindowRect($h, [ref]$r2)
$w = $r2.Rt - $r2.L; $hh = $r2.B - $r2.T
$bmp = New-Object System.Drawing.Bitmap $w, $hh
$g = [System.Drawing.Graphics]::FromImage($bmp)
$g.CopyFromScreen($r2.L, $r2.T, 0, 0, (New-Object System.Drawing.Size $w, $hh))
$g.Dispose()
$bmp.Save($OutFile, [System.Drawing.Imaging.ImageFormat]::Png)
$bmp.Dispose()
Write-Output ("OK esc=$SendEsc rect=$($r2.L),$($r2.T) ${w}x${hh} saved=$OutFile")
