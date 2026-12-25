<#
  p23_3a_xp_scenario.ps1 — P23.3-A, chay tren BAN SAO (STAGING), KHONG tren ban chinh.

  Kich ban kiem thu nguon XP cua XpEngine:
    T08 : giet zombie TRONG vung an toan tntd_spawn  -> ky vong KHONG cong XP
    T07 : giet zombie NGOAI vung an toan              -> ky vong +3 XP (kill ZOMBIE)

  Ghi bang chung:
    - bot_chat.log (moi dong chat server gui cho bot, gom ca "✦ Tu vi: N (kill ZOMBIE +3)")
    - store bridge truoc/sau (tntd_bridge_players.json cua ban sao)
    - log console ban sao (logs/latest.log)
    - file ket qua TEST_RESULTS\P23_3A_20261224\SCENARIO_<name>_<stamp>.txt
#>
param(
    [Parameter(Mandatory=$true)][ValidateSet('T07','T08')][string]$Scenario,
    [int]$ConsolePid = 10016,
    [int]$BotPort = 25577,
    [string]$BotPos = '',
    [string]$SummonPos = '',
    [string]$MobName = '',
    [string]$MobType = 'husk'
)

$ErrorActionPreference = 'Continue'
$root   = 'C:\Users\ASUS\Desktop\TNTD_WORKSPACE'
$srv    = Join-Path $root 'STAGING\P23_3A_TESTCOPY_20261224\SERVER_PAPER_TEST'
$client = Join-Path $root 'STAGING\P23_3A_TESTCLIENT_20261224'
$outDir = Join-Path $root 'TEST_RESULTS\P23_3A_20261224'
$stamp  = Get-Date -Format 'yyyyMMdd-HHmmss'
$resFile = Join-Path $outDir ("SCENARIO_{0}_{1}.txt" -f $Scenario, $stamp)
$store  = Join-Path $srv 'plugins\TntdRpgBridge\tntd_bridge_players.json'
$botUuid = '8b1b7799-0237-3f19-b6b2-fa8dd036c9b9'
$cmdFile = Join-Path $client "bot_commands_$Scenario.txt"
$chatLog = Join-Path $client "bot_chat_$Scenario.log"

function Log($msg) {
    $line = "[{0}] {1}" -f (Get-Date -Format 'HH:mm:ss'), $msg
    Write-Output $line
    Add-Content -LiteralPath $resFile -Value $line -Encoding UTF8
}
function StoreXp() {
    $m = Select-String -LiteralPath $store -Pattern $botUuid -ErrorAction SilentlyContinue
    if (-not $m) { return 'NOT_FOUND' }
    if ($m.Line -match '"xp":(-?\d+)') { return $Matches[1] }
    return 'PARSE_FAIL'
}
function SendConsole([string]$cmd) {
    & powershell -NoProfile -File (Join-Path $root 'SCRIPTS\p23_3a_console_send.ps1') `
        -TargetPid $ConsolePid -Commands $cmd -DelayMs 1200 | Out-File -Append -LiteralPath $resFile -Encoding UTF8
}

if (-not (Test-Path -LiteralPath $outDir)) { New-Item -ItemType Directory -Force -Path $outDir | Out-Null }

# Chi cho 1 kich ban chay mot luc (tranh kich ban truoc tu dong kill bot cua kich ban sau)
$mutex = New-Object System.Threading.Mutex($false, 'Global\TNTD_P23_3A_XP_SCENARIO')
if (-not $mutex.WaitOne(0)) { Write-Output 'ANOTHER SCENARIO IS RUNNING - abort'; exit 1 }
# Cho phep truyen toa do dang "x,y,z" (khong the truyen chuoi co dau cach qua -File)
$BotPos = $BotPos.Replace(',', ' ')
$SummonPos = $SummonPos.Replace(',', ' ')
Log "=== SCENARIO $Scenario start (server copy PID console=$ConsolePid) ==="

# 0. don sach tien trinh bot cu (CHI node dang chay p23_3a_xpbot.js) + file tam
Get-CimInstance Win32_Process -Filter "Name='node.exe'" |
    Where-Object { $_.CommandLine -and $_.CommandLine -match 'p23_3a_xpbot\.js' } |
    ForEach-Object { Stop-Process -Id $_.ProcessId -Force -ErrorAction SilentlyContinue }
Start-Sleep -Seconds 2
Remove-Item -LiteralPath $cmdFile, $chatLog -ErrorAction SilentlyContinue

$xBefore = StoreXp
Log "STORE xp BEFORE = $xBefore"

# 1. lenh cho bot (dat truoc khi bot khoi dong; bot bo qua muc co t > now)
$t0 = [DateTimeOffset]::UtcNow.ToUnixTimeMilliseconds()
$lines = @()
$lines += ('{"t":' + ($t0 + 16000) + ',"cmd":"__STATUS__"}')
$lines += ('{"t":' + ($t0 + 42000) + ',"cmd":"__LIST__"}')
$lines += ('{"t":' + ($t0 + 44000) + ',"cmd":"__ATTACK__","type":"' + $MobType + '","ms":40000}')
$lines += ('{"t":' + ($t0 + 86000) + ',"cmd":"__STATUS__"}')
[IO.File]::WriteAllLines($cmdFile, $lines, (New-Object Text.UTF8Encoding($false)))

# 2. khoi dong bot
$p = Start-Process -FilePath 'node.exe' -ArgumentList @(
    (Join-Path $client 'p23_3a_xpbot.js'), '127.0.0.1', "$BotPort", 'XpBot01', 'TestPass123',
    $cmdFile, $chatLog) -WorkingDirectory $client -WindowStyle Hidden `
    -RedirectStandardOutput (Join-Path $client "bot_stdout_$Scenario.log") `
    -RedirectStandardError (Join-Path $client "bot_stderr_$Scenario.log") -PassThru
Log "bot started pid=$($p.Id)"

# 3. cho bot vao + dang nhap
Start-Sleep -Seconds 14
Log "bot chat (last 3 non-actionbar):"
(Get-Content -LiteralPath $chatLog -ErrorAction SilentlyContinue |
    Where-Object { $_ -notmatch '20/20 M' } | Select-Object -Last 3) |
    ForEach-Object { Log "   $_" }

# 4. dua bot ve vi tri kich ban (T07: ngoai vung, T08: trong vung)
if ($BotPos) {
    $ok = $false
    for ($try = 1; $try -le 3 -and -not $ok; $try++) {
        Log "tp bot -> $BotPos (lan $try, ngoai tntd_spawn)"
        SendConsole "tp XpBot01 $BotPos"
        Start-Sleep -Seconds 3
        $hit = Select-String -LiteralPath (Join-Path $srv 'logs\latest.log') `
            -Pattern 'Teleported XpBot01|issued server command: /tp XpBot01' `
            -ErrorAction SilentlyContinue | Select-Object -Last 1
        if ($hit) { $ok = $true; Log "tp OK (log): $($hit.Line)" }
        else { Log "tp chua xac nhan trong log - thu lai" }
    }
    if (-not $ok) { Log "CANH BAO: tp that bai 3 lan" }
    Start-Sleep -Seconds 2
}

# 5. summon mob
Log "summon $MobType tai $SummonPos ten $MobName"
SendConsole "summon $MobType $SummonPos {NoAI:1b,PersistenceRequired:1b,Silent:1b,CustomName:\`"$MobName\`"}"

# 6. cho bot danh (ATTACK bat dau o t0+44s, cua so 40s)
Start-Sleep -Seconds 95

# 7. thu ket qua
$xAfter = StoreXp
Log "STORE xp AFTER = $xAfter"
Log "--- chat evidence (loc bo action bar) ---"
Get-Content -LiteralPath $chatLog -ErrorAction SilentlyContinue |
    Where-Object { $_ -notmatch '20/20 M' } |
    ForEach-Object { Log "   $_" }
Log "--- latest.log (XP / summon / TP lines) ---"
Select-String -LiteralPath (Join-Path $srv 'logs\latest.log') `
    -Pattern 'Summoned|Tu vi:|kill |activity|Tu vi|XpBot01' -ErrorAction SilentlyContinue |
    Select-Object -Last 25 | ForEach-Object { Log ("   " + $_.Line) }

Get-CimInstance Win32_Process -Filter "Name='node.exe'" |
    Where-Object { $_.CommandLine -and $_.CommandLine -match 'p23_3a_xpbot\.js' } |
    ForEach-Object { Stop-Process -Id $_.ProcessId -Force -ErrorAction SilentlyContinue }
Log "=== SCENARIO $Scenario end ==="
