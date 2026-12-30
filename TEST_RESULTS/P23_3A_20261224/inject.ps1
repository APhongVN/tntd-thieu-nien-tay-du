param([int]$TargetPid,[string]$Text)
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class CI {
  [DllImport("kernel32.dll", SetLastError=true)] public static extern bool FreeConsole();
  [DllImport("kernel32.dll", SetLastError=true)] public static extern bool AttachConsole(int pid);
  [StructLayout(LayoutKind.Explicit)] public struct KEY_EVENT_RECORD {
    [FieldOffset(0)] public int bKeyDown;
    [FieldOffset(4)] public ushort wRepeatCount;
    [FieldOffset(6)] public ushort wVirtualKeyCode;
    [FieldOffset(8)] public ushort wVirtualScanCode;
    [FieldOffset(10)] public char UnicodeChar;
    [FieldOffset(12)] public uint dwControlKeyState;
  }
  [StructLayout(LayoutKind.Explicit)] public struct INPUT_RECORD {
    [FieldOffset(0)] public ushort EventType;
    [FieldOffset(4)] public KEY_EVENT_RECORD KeyEvent;
  }
  [DllImport("kernel32.dll", SetLastError=true, CharSet=CharSet.Unicode)]
  public static extern bool WriteConsoleInputW(IntPtr h, INPUT_RECORD[] recs, int n, out int written);
  [DllImport("kernel32.dll", SetLastError=true)] public static extern IntPtr GetStdHandle(int n);
  public static string Send(int pid, string text) {
    FreeConsole();
    if (!AttachConsole(pid)) return "ATTACH_FAIL " + Marshal.GetLastWin32Error();
    IntPtr h = GetStdHandle(-10);
    if (h == IntPtr.Zero || h == new IntPtr(-1)) return "STDIN_FAIL";
    var list = new System.Collections.Generic.List<INPUT_RECORD>();
    foreach (char ch in text) {
      foreach (int down in new int[]{1,0}) {
        var r = new INPUT_RECORD(); r.EventType = 1;
        r.KeyEvent.bKeyDown = down; r.KeyEvent.wRepeatCount = 1;
        r.KeyEvent.UnicodeChar = ch; r.KeyEvent.wVirtualKeyCode = (ushort)(down==1? (ch==13?13:0) : 0);
        list.Add(r);
      }
    }
    int w;
    bool ok = WriteConsoleInputW(h, list.ToArray(), list.Count, out w);
    int err = Marshal.GetLastWin32Error();
    FreeConsole();
    return "OK=" + ok + " written=" + w + " err=" + err;
  }
}
"@
[CI]::Send($TargetPid, $Text)
