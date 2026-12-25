<#
  p23_3a_console_send.ps1 - P23.3-A
  Gui lenh vao cua so console HIEN THI TRUC TIEP cua mot tien trinh (vd: cmd.exe dang chay
  server ban sao). Dung WriteConsoleInputW sau khi AttachConsole -> lenh di vao stdin
  cua tien trinh foreground trong cua so do.

  Vi du:
    & .\p23_3a_console_send.ps1 -TargetPid 1234 -Commands @('tuvi top','stop')
#>
param(
    [Parameter(Mandatory=$true)][int]$TargetPid,
    [Parameter(Mandatory=$true)][string[]]$Commands,
    [int]$DelayMs = 1500
)

Add-Type @"
using System;
using System.Collections.Generic;
using System.Runtime.InteropServices;

public class TntdConsoleInject {
    [DllImport("kernel32.dll", SetLastError=true)] public static extern bool FreeConsole();
    [DllImport("kernel32.dll", SetLastError=true)] public static extern bool AttachConsole(int pid);
    [DllImport("kernel32.dll", SetLastError=true)] public static extern IntPtr GetStdHandle(int n);
    [DllImport("kernel32.dll", SetLastError=true, CharSet=CharSet.Unicode)]
    public static extern IntPtr CreateFileW(string name, uint access, uint share,
        IntPtr sec, uint disp, uint flags, IntPtr tmpl);
    [DllImport("kernel32.dll", SetLastError=true, CharSet=CharSet.Unicode)]
    public static extern bool WriteConsoleInputW(IntPtr h, INPUT_RECORD[] recs, int n, out int written);

    [StructLayout(LayoutKind.Explicit)] public struct KEY_EVENT_RECORD {
        [FieldOffset(0)]  public int bKeyDown;
        [FieldOffset(4)]  public ushort wRepeatCount;
        [FieldOffset(6)]  public ushort wVirtualKeyCode;
        [FieldOffset(8)]  public ushort wVirtualScanCode;
        [FieldOffset(10)] public char UnicodeChar;
        [FieldOffset(12)] public uint dwControlKeyState;
    }
    [StructLayout(LayoutKind.Explicit)] public struct INPUT_RECORD {
        [FieldOffset(0)] public ushort EventType;
        [FieldOffset(4)] public KEY_EVENT_RECORD KeyEvent;
    }

    public static string Send(int pid, string text) {
        // Phai tach khoi console rieng truoc khi AttachConsole, neu khong
        // AttachConsole tra ve ERROR_ACCESS_DENIED (err=5).
        FreeConsole();
        if (!AttachConsole(pid)) {
            int e = Marshal.GetLastWin32Error();
            return "ATTACH_FAIL err=" + e;
        }
        // StdHandle -10 co the la PIPE (khi chay tu mot process khac) -> phai mo CONIN$
        // truc tiep (GENERIC_READ|GENERIC_WRITE, OPEN_EXISTING, FILE_SHARE_READ|WRITE).
        IntPtr h = CreateFileW("CONIN$", 0xC0000000u, 3u, IntPtr.Zero, 3u, 0, IntPtr.Zero);
        if (h == IntPtr.Zero || h == new IntPtr(-1)) {
            h = GetStdHandle(-10);
        }
        if (h == IntPtr.Zero || h == new IntPtr(-1)) { FreeConsole(); return "STDIN_FAIL"; }
        var list = new List<INPUT_RECORD>();
        foreach (char ch in text) {
            for (int down = 1; down >= 0; down--) {
                var r = new INPUT_RECORD();
                r.EventType = 1;
                r.KeyEvent.bKeyDown = down;
                r.KeyEvent.wRepeatCount = 1;
                r.KeyEvent.UnicodeChar = ch;
                r.KeyEvent.wVirtualKeyCode = (down == 1 && ch == 13) ? (ushort)13 : (ushort)0;
                list.Add(r);
            }
        }
        int written;
        bool ok = WriteConsoleInputW(h, list.ToArray(), list.Count, out written);
        int err = Marshal.GetLastWin32Error();
        FreeConsole();
        return "ok=" + ok + " written=" + written + " err=" + err;
    }
}
"@

foreach ($c in $Commands) {
    # Xa bo dem ban phim cu (tranh ky tu bi lap: "ttp ..." / "tuvi" thanh "ttuvi")
    $flush = [TntdConsoleInject]::Send($TargetPid, "`r")
    Start-Sleep -Milliseconds 250
    $res = [TntdConsoleInject]::Send($TargetPid, $c + "`r")
    Write-Output ("[{0}] SEND '{1}' -> {2}" -f (Get-Date -Format 'HH:mm:ss'), $c, $res)
    Start-Sleep -Milliseconds $DelayMs
}
