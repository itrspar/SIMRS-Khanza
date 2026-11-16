# Pengendali jendela Frista untuk kiosk. Berjalan terus (satu proses), membaca perintah dari stdin.
# Satu baris perintah: AKSI argumen1 argumen2 ... (setiap argumen berupa Base64 UTF-8, supaya spasi dan
# karakter khusus aman). Balasan: baris "kunci=nilai" lalu penanda ##SELESAI##.
# Kredensial hanya lewat stdin dan diketik lewat keyboard virtual; tidak pernah dicetak.
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
$ErrorActionPreference = 'Continue'

Add-Type -TypeDefinition @"
using System;
using System.Runtime.InteropServices;
public class Win {
  [StructLayout(LayoutKind.Sequential)] public struct RECT { public int Left, Top, Right, Bottom; }
  [StructLayout(LayoutKind.Sequential)] public struct KEYBDINPUT { public ushort wVk; public ushort wScan; public uint dwFlags; public uint time; public IntPtr dwExtraInfo; }
  [StructLayout(LayoutKind.Sequential)] public struct MOUSEINPUT { public int dx; public int dy; public uint mouseData; public uint dwFlags; public uint time; public IntPtr dwExtraInfo; }
  [StructLayout(LayoutKind.Explicit)] public struct InputUnion { [FieldOffset(0)] public MOUSEINPUT mi; [FieldOffset(0)] public KEYBDINPUT ki; }
  [StructLayout(LayoutKind.Sequential)] public struct INPUT { public uint type; public InputUnion u; }
  [DllImport("user32.dll")] public static extern bool SetProcessDPIAware();
  [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr h);
  [DllImport("user32.dll")] public static extern bool ShowWindow(IntPtr h, int c);
  [DllImport("user32.dll")] public static extern bool GetWindowRect(IntPtr h, out RECT r);
  [DllImport("user32.dll")] public static extern bool SetWindowPos(IntPtr h, IntPtr after, int x, int y, int cx, int cy, uint f);
  [DllImport("user32.dll")] public static extern bool SetCursorPos(int x, int y);
  [DllImport("user32.dll")] public static extern void mouse_event(uint f, uint dx, uint dy, uint d, UIntPtr e);
  [DllImport("user32.dll")] public static extern uint SendInput(uint n, INPUT[] i, int size);
  [DllImport("user32.dll")] public static extern int GetSystemMetrics(int n);
  [DllImport("user32.dll")] public static extern IntPtr GetForegroundWindow();
  [DllImport("user32.dll")] public static extern uint GetWindowThreadProcessId(IntPtr h, out uint pid);
  [DllImport("user32.dll")] public static extern bool IsIconic(IntPtr h);
  [DllImport("user32.dll")] public static extern bool IsWindowVisible(IntPtr h);
  [DllImport("user32.dll")] public static extern bool BringWindowToTop(IntPtr h);
  [DllImport("user32.dll")] public static extern bool AttachThreadInput(uint a, uint b, bool f);
  [DllImport("kernel32.dll")] public static extern uint GetCurrentThreadId();
  [StructLayout(LayoutKind.Sequential)] public struct POINT { public int X, Y; }
  [StructLayout(LayoutKind.Sequential)] public struct WINDOWPLACEMENT { public int length; public int flags; public int showCmd; public POINT ptMinPosition; public POINT ptMaxPosition; public RECT rcNormalPosition; }
  [DllImport("user32.dll")] public static extern bool GetWindowPlacement(IntPtr h, ref WINDOWPLACEMENT p);
  public static uint PidDepan() { uint pid; GetWindowThreadProcessId(GetForegroundWindow(), out pid); return pid; }

  // Ukuran/posisi jendela dalam keadaan normal, valid juga untuk jendela yang sedang diminimalkan
  // (GetWindowRect pada jendela minimal mengembalikan kotak kecil di luar layar).
  public static RECT Normal(IntPtr h) {
    WINDOWPLACEMENT w = new WINDOWPLACEMENT();
    w.length = Marshal.SizeOf(typeof(WINDOWPLACEMENT));
    GetWindowPlacement(h, ref w);
    return w.rcNormalPosition;
  }

  // Windows menolak SetForegroundWindow dari proses yang tidak sedang aktif; menempelkan input thread ini ke thread
  // jendela yang sedang aktif membuat permintaan itu diterima.
  public static void Paksa(IntPtr h) {
    uint pid;
    uint tDepan = GetWindowThreadProcessId(GetForegroundWindow(), out pid);
    uint tIni = GetCurrentThreadId();
    bool tempel = tDepan != 0 && tDepan != tIni;
    if (tempel) AttachThreadInput(tIni, tDepan, true);
    BringWindowToTop(h);
    SetForegroundWindow(h);
    if (tempel) AttachThreadInput(tIni, tDepan, false);
  }

  static void Kirim(ushort vk, ushort scan, uint flags) {
    INPUT[] a = new INPUT[1];
    a[0].type = 1;
    a[0].u.ki.wVk = vk; a[0].u.ki.wScan = scan; a[0].u.ki.dwFlags = flags;
    SendInput(1, a, Marshal.SizeOf(typeof(INPUT)));
  }
  public static void Ketik(string teks) {
    foreach (char c in teks) {
      Kirim(0, (ushort)c, 4);       // KEYEVENTF_UNICODE
      Kirim(0, (ushort)c, 4 | 2);   // + KEYUP
      System.Threading.Thread.Sleep(15);
    }
  }
  public static void Tombol(ushort vk) { Kirim(vk, 0, 0); Kirim(vk, 0, 2); }
  public static void Ctrl(ushort vk) { Kirim(0x11, 0, 0); Kirim(vk, 0, 0); Kirim(vk, 0, 2); Kirim(0x11, 0, 2); }
  public static void Klik(int x, int y) {
    SetCursorPos(x, y);
    System.Threading.Thread.Sleep(80);
    mouse_event(2, 0, 0, 0, UIntPtr.Zero);
    mouse_event(4, 0, 0, 0, UIntPtr.Zero);
  }
}
"@
Add-Type -AssemblyName UIAutomationClient, UIAutomationTypes
[Win]::SetProcessDPIAware() | Out-Null

function B64([string]$s) { [System.Text.Encoding]::UTF8.GetString([Convert]::FromBase64String($s)) }
function Kel([string]$k, [string]$v) { Write-Output ("{0}={1}" -f $k, (($v -replace "[\r\n]+", " ").Trim())) }

function JendelaUtama([string]$nama) {
    Get-Process -Name $nama -ErrorAction SilentlyContinue |
        Where-Object { $_.MainWindowHandle -ne 0 } | Select-Object -First 1
}

function Depan($p, [bool]$tengah) {
    $h = $p.MainWindowHandle
    if ([Win]::IsIconic($h)) {
        [Win]::ShowWindow($h, 9) | Out-Null                               # SW_RESTORE (dari diminimalkan)
        Start-Sleep -Milliseconds 250                                     # beri waktu animasi pemulihan
    } else {
        [Win]::ShowWindow($h, 5) | Out-Null                               # SW_SHOW
    }
    # ukuran normal dibaca dari WINDOWPLACEMENT, bukan GetWindowRect: pada jendela yang baru dipulihkan GetWindowRect
    # bisa masih berupa kotak kecil milik keadaan minimal sehingga jendela ikut mengecil/tersembunyi
    $r = [Win]::Normal($h)
    $w = $r.Right - $r.Left; $t = $r.Bottom - $r.Top
    $bendera = 0x0040                                                     # SWP_SHOWWINDOW
    if ($w -lt 300 -or $t -lt 200) { $bendera = $bendera -bor 0x0001 }    # ukuran janggal: biarkan (SWP_NOSIZE)
    $x = $r.Left; $y = $r.Top
    if ($tengah -and $w -ge 300 -and $t -ge 200) {
        $x = [int](([Win]::GetSystemMetrics(0) - $w) / 2)
        $y = [int](([Win]::GetSystemMetrics(1) - $t) / 2)
    }
    [Win]::SetWindowPos($h, [IntPtr](-1), $x, $y, $w, $t, $bendera) | Out-Null  # HWND_TOPMOST
    [Win]::Paksa($h)
    try { (New-Object -ComObject WScript.Shell).AppActivate($p.Id) | Out-Null } catch {}
    [Win]::SetForegroundWindow($h) | Out-Null
    Start-Sleep -Milliseconds 400
    if ([Win]::IsIconic($h) -or [Win]::PidDepan() -ne [uint32]$p.Id) {    # satu kali ulang bila belum di depan
        [Win]::ShowWindow($h, 1) | Out-Null                               # SW_SHOWNORMAL
        [Win]::Paksa($h)
        Start-Sleep -Milliseconds 300
    }
}

function KlikRelatif($p, [double]$fx, [double]$fy) {
    $r = New-Object Win+RECT
    [Win]::GetWindowRect($p.MainWindowHandle, [ref]$r) | Out-Null
    $x = [int]($r.Left + ($r.Right - $r.Left) * $fx)
    $y = [int]($r.Top + ($r.Bottom - $r.Top) * $fy)
    [Win]::Klik($x, $y)
    Start-Sleep -Milliseconds 200
}

function ElemenDialog([string]$nama) {
    # Kotak dialog bawaan Windows (kelas #32770, mis. MessageBox milik Tk) pada proses itu, atau $null.
    # Jendela utama (kelas TkTopLevel) tidak pernah dihitung sebagai dialog. Dialog modal tampil sebagai anak
    # jendela pemiliknya di UIA (bukan jendela tingkat atas), jadi dicari di kedua tempat.
    $pids = @(Get-Process -Name $nama -ErrorAction SilentlyContinue | ForEach-Object { $_.Id })
    if ($pids.Count -eq 0) { return $null }
    $kelasDialog = New-Object System.Windows.Automation.PropertyCondition([System.Windows.Automation.AutomationElement]::ClassNameProperty, '#32770')
    foreach ($id in $pids) {
        $cond = New-Object System.Windows.Automation.PropertyCondition([System.Windows.Automation.AutomationElement]::ProcessIdProperty, $id)
        $atas = [System.Windows.Automation.AutomationElement]::RootElement.FindAll([System.Windows.Automation.TreeScope]::Children, $cond)
        foreach ($w in $atas) {
            if ($w.Current.ClassName -eq '#32770') { return $w }
            $d = $w.FindFirst([System.Windows.Automation.TreeScope]::Children, $kelasDialog)
            if ($d) { return $d }
        }
    }
    return $null
}

function TeksDialog([string]$nama) {
    $e = ElemenDialog $nama
    if (-not $e) { return '' }
    $teks = @()
    $anak = $e.FindAll([System.Windows.Automation.TreeScope]::Descendants, [System.Windows.Automation.Condition]::TrueCondition)
    foreach ($a in $anak) {
        if ($a.Current.Name -and $a.Current.ControlType.ProgrammaticName -eq 'ControlType.Text') { $teks += $a.Current.Name }
    }
    return ((@($e.Current.Name) + $teks) -join ' | ')
}

while (($baris = [Console]::In.ReadLine()) -ne $null) {
    $bagian = $baris.Trim().Split(' ')
    $aksi = $bagian[0]
    $arg = @()
    # setiap argumen diawali satu karakter penanda ("_") sebelum Base64 supaya argumen kosong tidak hilang
    for ($i = 1; $i -lt $bagian.Length; $i++) { if ($bagian[$i] -ne '') { $arg += (B64 $bagian[$i]).Substring(1) } }
    try {
        switch ($aksi) {
            'status' {
                $nama = $arg[0]
                $p = JendelaUtama $nama
                if ($p) {
                    Kel 'proses' 'ya'
                    Kel 'judul' $p.MainWindowTitle
                    $p.Refresh()
                    Kel 'responding' $(if ($p.Responding) { 'ya' } else { 'tidak' })
                    Kel 'terminimize' $(if ([Win]::IsIconic($p.MainWindowHandle)) { 'ya' } else { 'tidak' })
                    # pencarian dialog lebih lambat; hanya bila diminta (saat menunggu hasil verifikasi)
                    if ($arg.Count -gt 1 -and $arg[1] -eq 'dialog') { Kel 'dialog' (TeksDialog $nama) }
                } else {
                    $ada = @(Get-Process -Name $nama -ErrorAction SilentlyContinue).Count
                    Kel 'proses' $(if ($ada -gt 0) { 'tanpa-jendela' } else { 'tidak' })
                }
            }
            'depan' {
                $p = JendelaUtama $arg[0]
                if ($p) {
                    Depan $p ($arg[1] -eq 'tengah')
                    $rr = New-Object Win+RECT
                    [Win]::GetWindowRect($p.MainWindowHandle, [ref]$rr) | Out-Null
                    Kel 'hasil' 'ok'
                    Kel 'terminimize' $(if ([Win]::IsIconic($p.MainWindowHandle)) { 'ya' } else { 'tidak' })
                    Kel 'didepan' $(if ([Win]::PidDepan() -eq [uint32]$p.Id) { 'ya' } else { 'tidak' })
                    Kel 'ukuran' ("{0}x{1}" -f ($rr.Right - $rr.Left), ($rr.Bottom - $rr.Top))
                } else { Kel 'hasil' 'tidak-ada-jendela' }
            }
            'kecil' {
                $p = JendelaUtama $arg[0]
                if ($p) {
                    [Win]::SetWindowPos($p.MainWindowHandle, [IntPtr](-2), 0, 0, 0, 0, 0x0003) | Out-Null  # NOTOPMOST, tanpa geser/ukur
                    [Win]::ShowWindow($p.MainWindowHandle, 6) | Out-Null                                  # SW_MINIMIZE
                    Kel 'hasil' 'ok'
                } else { Kel 'hasil' 'tidak-ada-jendela' }
            }
            'ketik' {
                # arg: proses, teks, fx, fy  (klik kolom di posisi relatif jendela, pilih semua, ketik)
                $p = JendelaUtama $arg[0]
                if (-not $p) { Kel 'hasil' 'tidak-ada-jendela'; break }
                if ((TeksDialog $arg[0]) -ne '') { Kel 'hasil' 'ada-dialog'; break }     # jangan mengetik ke dialog
                Depan $p $true
                $ci = [Globalization.CultureInfo]::InvariantCulture
                KlikRelatif $p ([double]::Parse($arg[2], $ci)) ([double]::Parse($arg[3], $ci))
                # keamanan: ketikan hanya dikirim bila jendela milik proses itu yang aktif
                if ([Win]::PidDepan() -ne [uint32]$p.Id) { Kel 'hasil' 'gagal-fokus'; break }
                [Win]::Ctrl(0x41)            # Ctrl+A
                [Win]::Ketik($arg[1])
                Kel 'hasil' 'ok'
            }
            'login' {
                # arg: proses, username, password, fxu, fyu, fxp, fyp
                $p = JendelaUtama $arg[0]
                if (-not $p) { Kel 'hasil' 'tidak-ada-jendela'; break }
                if ((TeksDialog $arg[0]) -ne '') { Kel 'hasil' 'ada-dialog'; break }
                Depan $p $true
                $ci = [Globalization.CultureInfo]::InvariantCulture
                KlikRelatif $p ([double]::Parse($arg[3], $ci)) ([double]::Parse($arg[4], $ci))
                if ([Win]::PidDepan() -ne [uint32]$p.Id) { Kel 'hasil' 'gagal-fokus'; break }
                [Win]::Ctrl(0x41); [Win]::Ketik($arg[1])
                KlikRelatif $p ([double]::Parse($arg[5], $ci)) ([double]::Parse($arg[6], $ci))
                if ([Win]::PidDepan() -ne [uint32]$p.Id) { Kel 'hasil' 'gagal-fokus'; break }
                [Win]::Ctrl(0x41); [Win]::Ketik($arg[2])
                [Win]::Tombol(0x0D)          # Enter
                Kel 'hasil' 'ok'
            }
            'tutupdialog' {
                # Menutup dialog milik proses itu dengan menekan tombol pertamanya lewat UIA (bukan keyboard),
                # supaya tidak pernah menekan tombol di jendela lain.
                $d = ElemenDialog $arg[0]
                if (-not $d) { Kel 'hasil' 'tidak-ada-dialog'; break }
                $tombol = $d.FindFirst([System.Windows.Automation.TreeScope]::Descendants,
                    (New-Object System.Windows.Automation.PropertyCondition([System.Windows.Automation.AutomationElement]::ControlTypeProperty, [System.Windows.Automation.ControlType]::Button)))
                if (-not $tombol) { Kel 'hasil' 'tanpa-tombol'; break }
                $pola = $null
                if ($tombol.TryGetCurrentPattern([System.Windows.Automation.InvokePattern]::Pattern, [ref]$pola)) {
                    $pola.Invoke(); Kel 'hasil' 'ok'
                } else { Kel 'hasil' 'tanpa-pola' }
            }
            'tutup' {
                Get-Process -Name $arg[0] -ErrorAction SilentlyContinue | ForEach-Object { try { $_.Kill() } catch {} }
                Kel 'hasil' 'ok'
            }
            'ping' { Kel 'hasil' 'ok' }
            default { Kel 'galat' ("aksi tidak dikenal: " + $aksi) }
        }
    } catch {
        Kel 'galat' $_.Exception.Message
    }
    Write-Output '##SELESAI##'
}
