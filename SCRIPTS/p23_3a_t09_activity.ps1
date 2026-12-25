<#
  p23_3a_t09_activity.ps1 — P23.3-A T09: nhanh "van dong" cua XpEngine.

  Bot vao server ban sao, dung yen trong vung an toan, KHONG giet gi.
  Ky vong: XP +1 moi ~30s (BukkitRunnable period 600 tick), tran 40/giờ.
  Chunk check: >= 35s (trong 600-tick task) co lastMoveStamp.
  Ghi: store truoc/sau + chat log.
#>
param(
    [int]$ConsolePid = 10016,
    [int]$BotPort = 25577,
    [int]$ObserveSeconds = 100
)

$ErrorActionPreference = 'Continue'
$root   = 'C:\Users\ASUS\Desktop\TNTD_WORKSPACE'
$srv    = Join-Path $root 'STAGING\P23_3A_TESTCOPY_20261224\SERVER_PAPER_TEST'
$client = Join-Path $root 'STAGING\P23_3A_TESTCLIENT_20261224'
$outDir = Join-Path $root 'TEST_RESULTS\P23_3A_20261224'
$stamp  = Get-Date -Format 'yyyyMMdd-HHmmss'
$resFile = Join-Path $outDir ("SCENARIO_T09_{0}.txt" -f $stamp)
$store  = Join-Path $srv 'plugins\TntdRpgBridge\tntd_bridge_players.json'
$botUuid = '8b1b7799-0237-3f19-b6b2-fa8dd036c9b9'
$cmdFile = Join-Path $client 'bot_commands_T09.txt'
$chatLog = Join-Path $client 'bot_chat_T09.log'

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

Log "=== SCENARIO T09 (activity branch) start ==="
Get-CimInstance Win32_Process -Filter "Name='node.exe'" |
    Where-Object { $_.CommandLine -and $_.CommandLine -match 'p23_3a_xpbot\.js' } |
    ForEach-Object { Stop-Process -Id $_.ProcessId -Force -ErrorAction SilentlyContinue }
Start-Sleep -Seconds 2
Remove-Item -LiteralPath $cmdFile, $chatLog -ErrorAction SilentlyContinue
Log "STORE xp BEFORE = $(StoreXp)"

[IO.File]::WriteAllLines($cmdFile, @(), (New-Object Text.UTF8Encoding($false)))
$p = Start-Process -FilePath 'node.exe' -ArgumentList @(
    (Join-Path $client 'p23_3a_xpbot.js'), '127.0.0.1', "$BotPort", 'XpBot01', 'TestPass123',
    $cmdFile, $chatLog) -WorkingDirectory $client -WindowStyle Hidden `
    -RedirectStandardOutput (Join-Path $client 'bot_stdout_T09.log') `
    -RedirectStandardError (Join-Path $client 'bot_stderr_T09.log') -PassThru
Log "bot started pid=$($p.Id) - observation ${ObserveSeconds}s, NO kills"

$samples = @()
for ($i = 0; $i -lt [math]::Ceiling($ObserveSeconds / 20); $i++) {
    Start-Sleep -Seconds 20
    $xp = StoreXp
    $samples += ("{0}s -> xp={1}" -f (($i + 1) * 20), $xp)
    Log ("sample {0}s: xp={1}" -f (($i + 1) * 20), $xp)
}
Log "STORE xp AFTER = $(StoreXp)"
Log "--- chat (non actionbar) ---"
Get-Content -LiteralPath $chatLog -ErrorAction SilentlyContinue |
    Where-Object { $_ -notmatch '20/20 M' } | ForEach-Object { Log "   $_" }

Get-CimInstance Win32_Process -Filter "Name='node.exe'" |
    Where-Object { $_.CommandLine -and $_.CommandLine -match 'p23_3a_xpbot\.js' } |
    ForEach-Object { Stop-Process -Id $_.ProcessId -Force -ErrorAction SilentlyContinue }
Log "=== SCENARIO T09 end ==="
