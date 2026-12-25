<#
  p23_3a_t09b_walk.ps1 — P23.3-A T09b: nhanh "van dong" KHI bot DI CHUYEN lien tuc.

  XpEngine.startActivityTask(): period 600 tick = 30s; chi cong khi
  (now - lastMoveStamp) <= 35_000ms. Bot dung yen -> chi duoc 1 lan luc vua join.
  Kich ban nay cho bot di chuyen de xac nhan dieu kien van dong.
#>
param(
    [int]$BotPort = 25577,
    [int]$ObserveSeconds = 110
)

$ErrorActionPreference = 'Continue'
$root   = 'C:\Users\ASUS\Desktop\TNTD_WORKSPACE'
$srv    = Join-Path $root 'STAGING\P23_3A_TESTCOPY_20261224\SERVER_PAPER_TEST'
$client = Join-Path $root 'STAGING\P23_3A_TESTCLIENT_20261224'
$outDir = Join-Path $root 'TEST_RESULTS\P23_3A_20261224'
$stamp  = Get-Date -Format 'yyyyMMdd-HHmmss'
$resFile = Join-Path $outDir ("SCENARIO_T09b_{0}.txt" -f $stamp)
$store  = Join-Path $srv 'plugins\TntdRpgBridge\tntd_bridge_players.json'
$botUuid = '8b1b7799-0237-3f19-b6b2-fa8dd036c9b9'
$cmdFile = Join-Path $client 'bot_commands_T09b.txt'
$chatLog = Join-Path $client 'bot_chat_T09b.log'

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

Log "=== SCENARIO T09b (activity while walking) start ==="
Get-CimInstance Win32_Process -Filter "Name='node.exe'" |
    Where-Object { $_.CommandLine -and $_.CommandLine -match 'p23_3a_xpbot\.js' } |
    ForEach-Object { Stop-Process -Id $_.ProcessId -Force -ErrorAction SilentlyContinue }
Start-Sleep -Seconds 2
Remove-Item -LiteralPath $cmdFile, $chatLog -ErrorAction SilentlyContinue
Log "STORE xp BEFORE = $(StoreXp)"

$t0 = [DateTimeOffset]::UtcNow.ToUnixTimeMilliseconds()
$lines = @(
    ('{"t":' + ($t0 + 15000) + ',"cmd":"__WALK__","ms":' + ($ObserveSeconds * 1000) + '}')
)
[IO.File]::WriteAllLines($cmdFile, $lines, (New-Object Text.UTF8Encoding($false)))

$p = Start-Process -FilePath 'node.exe' -ArgumentList @(
    (Join-Path $client 'p23_3a_xpbot.js'), '127.0.0.1', "$BotPort", 'XpBot01', 'TestPass123',
    $cmdFile, $chatLog) -WorkingDirectory $client -WindowStyle Hidden `
    -RedirectStandardOutput (Join-Path $client 'bot_stdout_T09b.log') `
    -RedirectStandardError (Join-Path $client 'bot_stderr_T09b.log') -PassThru
Log "bot started pid=$($p.Id); WALK bat dau sau 15s, keo dai ${ObserveSeconds}s"

for ($i = 0; $i -lt [math]::Ceiling($ObserveSeconds / 20); $i++) {
    Start-Sleep -Seconds 20
    Log ("sample {0}s: xp={1}" -f (($i + 1) * 20), (StoreXp))
}
Log "STORE xp AFTER = $(StoreXp)"
Log "--- chat (non actionbar) ---"
Get-Content -LiteralPath $chatLog -ErrorAction SilentlyContinue |
    Where-Object { $_ -notmatch '20/20 M' } | ForEach-Object { Log "   $_" }

Get-CimInstance Win32_Process -Filter "Name='node.exe'" |
    Where-Object { $_.CommandLine -and $_.CommandLine -match 'p23_3a_xpbot\.js' } |
    ForEach-Object { Stop-Process -Id $_.ProcessId -Force -ErrorAction SilentlyContinue }
Log "=== SCENARIO T09b end ==="
