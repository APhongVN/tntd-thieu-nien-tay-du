param(
  [string]$OutFile = "C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\TEST_RESULTS\VISUAL_QUALITY_A4\in_game\000_desktop.png",
  [switch]$NoCapture
)
Add-Type -AssemblyName System.Windows.Forms
Add-Type -AssemblyName System.Drawing
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class Win32Fore {
  [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr hWnd);
  [DllImport("user32.dll")] public static extern bool ShowWindow(IntPtr hWnd, int nCmdShow);
  [DllImport("user32.dll")] public static extern IntPtr GetForegroundWindow();
  [DllImport("user32.dll")] public static extern bool GetWindowRect(IntPtr hWnd, out RECT lpRect);
  [DllImport("kernel32.dll")] public static extern uint GetCurrentThreadId();
  [DllImport("user32.dll")] public static extern uint GetWindowThreadProcessId(IntPtr hWnd, out uint pid);
  [DllImport("user32.dll")] public static extern bool AttachThreadInput(uint idAttach, uint idAttachTo, bool fAttach);
  [StructLayout(LayoutKind.Sequential)] public struct RECT { public int Left, Top, Right, Bottom; }
}
"@
$mc = Get-Process | Where-Object { $_.MainWindowTitle -like 'Minecraft*' } | Select-Object -First 1
if (-not $mc) { Write-Output 'NO_MINECRAFT_WINDOW'; exit 2 }
$h = $mc.MainWindowHandle
$cur = [Win32Fore]::GetForegroundWindow()
$curPid = 0
[void][Win32Fore]::GetWindowThreadProcessId($cur, [ref]$curPid)
$fore = (Get-Process -Id $curPid -ErrorAction SilentlyContinue).ProcessName
Write-Output ("minecraft pid=$($mc.Id) hwnd=$h title='$($mc.MainWindowTitle)' foregroundPid=$curPid foregroundProc=$fore")
if ($fore -ne 'javaw') {
  [void][Win32Fore]::ShowWindow($h, 9)
  [void][Win32Fore]::SetForegroundWindow($h)
  Start-Sleep -Milliseconds 800
}
if ($NoCapture) { exit 0 }
$screen = [System.Windows.Forms.Screen]::PrimaryScreen.Bounds
$bmp = New-Object System.Drawing.Bitmap $screen.Width, $screen.Height
$g = [System.Drawing.Graphics]::FromImage($bmp)
$g.CopyFromScreen($screen.Location, [System.Drawing.Point]::Empty, $screen.Size)
$g.Dispose()
$bmp.Save($OutFile, [System.Drawing.Imaging.ImageFormat]::Png)
$bmp.Dispose()
$fgNow = [Win32Fore]::GetForegroundWindow()
Write-Output ("captured -> $OutFile  size=$((Get-Item -LiteralPath $OutFile).Length)  fgAfter=$fgNow")
