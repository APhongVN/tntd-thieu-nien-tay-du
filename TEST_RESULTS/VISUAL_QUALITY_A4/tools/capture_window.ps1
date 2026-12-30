param(
  [string]$OutFile = "capture.png",
  [int]$FocusTries = 25,
  [switch]$RequireForeground
)
Add-Type -AssemblyName System.Windows.Forms
Add-Type -AssemblyName System.Drawing
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class CW {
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
$targetTid = [CW]::GetWindowThreadProcessId($h, [ref]$pidTmp)
$curTid = [CW]::GetCurrentThreadId()
for ($i = 0; $i -lt $FocusTries -and [CW]::GetForegroundWindow() -ne $h; $i++) {
  [CW]::keybd_event(0x12, 0, 0, [UIntPtr]::Zero)
  [CW]::keybd_event(0x12, 0, 2, [UIntPtr]::Zero)
  [void][CW]::ShowWindow($h, 9)
  [void][CW]::AttachThreadInput($curTid, $targetTid, $true)
  [void][CW]::BringWindowToTop($h)
  [void][CW]::SetForegroundWindow($h)
  [void][CW]::AttachThreadInput($curTid, $targetTid, $false)
  [void][CW]::SetWindowPos($h, [IntPtr]::Zero, 0, 0, 0, 0, 0x0003)
  $r = New-Object CW+R
  if ([CW]::GetWindowRect($h, [ref]$r)) {
    $cx = [int](($r.L + $r.Rt) / 2); $cy = [int](($r.T + $r.B) / 2)
    [void][CW]::SetCursorPos($cx, $cy)
    [CW]::mouse_event(0x0002, 0, 0, 0, [UIntPtr]::Zero)
    [CW]::mouse_event(0x0004, 0, 0, 0, [UIntPtr]::Zero)
  }
  Start-Sleep -Milliseconds 200
}
$fg = [CW]::GetForegroundWindow()
if ($fg -ne $h) {
  Write-Output ("FOCUS_FAILED mc=$h fg=$fg -> not capturing")
  exit 3
}
Start-Sleep -Milliseconds 500
$r2 = New-Object CW+R
[void][CW]::GetWindowRect($h, [ref]$r2)
$w = $r2.Rt - $r2.L; $hh = $r2.B - $r2.T
$bmp = New-Object System.Drawing.Bitmap $w, $hh
$g = [System.Drawing.Graphics]::FromImage($bmp)
$g.CopyFromScreen($r2.L, $r2.T, 0, 0, (New-Object System.Drawing.Size $w, $hh))
$g.Dispose()
$bmp.Save($OutFile, [System.Drawing.Imaging.ImageFormat]::Png)
$bmp.Dispose()
Write-Output ("OK foreground=minecraft rect=$($r2.L),$($r2.T) ${w}x${hh} saved=$OutFile size=$((Get-Item -LiteralPath $OutFile).Length)")
