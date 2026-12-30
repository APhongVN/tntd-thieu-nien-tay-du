param(
  [Parameter(Mandatory=$true)][string]$Text,
  [int]$FocusTries = 25,
  [int]$AfterMs = 500
)
Add-Type -AssemblyName System.Windows.Forms
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class FF2 {
  [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr hWnd);
  [DllImport("user32.dll")] public static extern bool BringWindowToTop(IntPtr hWnd);
  [DllImport("user32.dll")] public static extern bool ShowWindow(IntPtr hWnd, int n);
  [DllImport("user32.dll")] public static extern IntPtr GetForegroundWindow();
  [DllImport("user32.dll")] public static extern uint GetWindowThreadProcessId(IntPtr hWnd, out uint pid);
  [DllImport("user32.dll")] public static extern bool AttachThreadInput(uint a, uint b, bool f);
  [DllImport("user32.dll")] public static extern bool SetWindowPos(IntPtr hWnd, IntPtr after, int x, int y, int cx, int cy, uint flags);
  [DllImport("user32.dll")] public static extern void keybd_event(byte vk, byte scan, uint flags, UIntPtr extra);
  [DllImport("user32.dll")] public static extern bool GetWindowRect(IntPtr hWnd, out R r);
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
$targetTid = [FF2]::GetWindowThreadProcessId($h, [ref]$pidTmp)
$curTid = [FF2]::GetCurrentThreadId()
for ($i = 0; $i -lt $FocusTries -and [FF2]::GetForegroundWindow() -ne $h; $i++) {
  [FF2]::keybd_event(0x12, 0, 0, [UIntPtr]::Zero)
  [FF2]::keybd_event(0x12, 0, 2, [UIntPtr]::Zero)
  [void][FF2]::ShowWindow($h, 9)
  [void][FF2]::AttachThreadInput($curTid, $targetTid, $true)
  [void][FF2]::BringWindowToTop($h)
  [void][FF2]::SetForegroundWindow($h)
  [void][FF2]::AttachThreadInput($curTid, $targetTid, $false)
  [void][FF2]::SetWindowPos($h, [IntPtr]::Zero, 0, 0, 0, 0, 0x0003)
  $r = New-Object FF2+R
  if ([FF2]::GetWindowRect($h, [ref]$r)) {
    $cx = [int](($r.L + $r.Rt) / 2); $cy = [int](($r.T + $r.B) / 2)
    [void][FF2]::SetCursorPos($cx, $cy)
    [FF2]::mouse_event(0x0002, 0, 0, 0, [UIntPtr]::Zero)
    [FF2]::mouse_event(0x0004, 0, 0, 0, [UIntPtr]::Zero)
  }
  Start-Sleep -Milliseconds 200
}
$fg = [FF2]::GetForegroundWindow()
Write-Output ("foreground ok=$($fg -eq $h)")
if ($fg -ne $h) { Write-Output 'FOCUS_FAILED'; exit 3 }

function Tap([byte]$vk) {
  [FF2]::keybd_event($vk, 0, 0, [UIntPtr]::Zero); Start-Sleep -Milliseconds 35
  [FF2]::keybd_event($vk, 0, 2, [UIntPtr]::Zero); Start-Sleep -Milliseconds 35
}

Set-Clipboard -Value $Text
Tap 0x54
Start-Sleep -Milliseconds 350
[FF2]::keybd_event(0x11, 0, 0, [UIntPtr]::Zero)
[FF2]::keybd_event(0x56, 0, 0, [UIntPtr]::Zero)
Start-Sleep -Milliseconds 60
[FF2]::keybd_event(0x56, 0, 2, [UIntPtr]::Zero)
[FF2]::keybd_event(0x11, 0, 2, [UIntPtr]::Zero)
Start-Sleep -Milliseconds 350
Tap 0x0D
Start-Sleep -Milliseconds $AfterMs
Write-Output "sent: $Text"
