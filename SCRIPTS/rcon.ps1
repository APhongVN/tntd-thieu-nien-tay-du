<#
  rcon.ps1 — P22 (A_PhongVN / Thieu Nien Tay Du)
  RCON client toi gian (Source RCON protocol) de gui lenh vao Paper server.
  Dung localhost, KHONG dung cho Internet.

  Vi du:
    & .\rcon.ps1 -Commands @('lp group list','say hello')
#>
param(
    [string[]]$Commands = @(),
    [string]$Host_ = '127.0.0.1',
    [int]$Port = 25575,
    [string]$Password = 'tntd_p22_local',
    [int]$TimeoutMs = 8000,
    [int]$CommandIntervalMs = 1200
)

function Send-Packet {
    param($Stream, [int]$Id, [int]$Type, [string]$Body)
    $bodyBytes = [Text.Encoding]::UTF8.GetBytes($Body)
    $len = 4 + 4 + $bodyBytes.Length + 2
    $ms = New-Object IO.MemoryStream
    $bw = New-Object IO.BinaryWriter($ms)
    $bw.Write([int]$len)
    $bw.Write([int]$Id)
    $bw.Write([int]$Type)
    $bw.Write($bodyBytes)
    $bw.Write([byte]0); $bw.Write([byte]0)
    $bw.Flush()
    $bytes = $ms.ToArray()
    $Stream.Write($bytes, 0, $bytes.Length)
    $Stream.Flush()
}

function Read-Packet {
    param($Stream)
    $hdr = New-Object byte[] 4
    $read = 0
    while ($read -lt 4) {
        $n = $Stream.Read($hdr, $read, 4 - $read)
        if ($n -le 0) { throw 'ket noi dong' }
        $read += $n
    }
    $len = [BitConverter]::ToInt32($hdr, 0)
    if ($len -lt 10 -or $len -gt 4096*64) { throw "do dai goi la: $len" }
    $buf = New-Object byte[] $len
    $read = 0
    while ($read -lt $len) {
        $n = $Stream.Read($buf, $read, $len - $read)
        if ($n -le 0) { throw 'ket noi dong giua goi' }
        $read += $n
    }
    $id = [BitConverter]::ToInt32($buf, 0)
    $type = [BitConverter]::ToInt32($buf, 4)
    $bodyLen = $len - 10
    $body = if ($bodyLen -gt 0) { [Text.Encoding]::UTF8.GetString($buf, 8, $bodyLen) } else { '' }
    return [pscustomobject]@{ Id = $id; Type = $type; Body = $body }
}

$client = New-Object Net.Sockets.TcpClient
$client.ReceiveTimeout = $TimeoutMs
$client.SendTimeout = $TimeoutMs
$client.Connect($Host_, $Port)
$stream = $client.GetStream()

Send-Packet -Stream $stream -Id 1 -Type 3 -Body $Password
$auth = Read-Packet -Stream $stream
if ($auth.Id -eq -1) { $client.Close(); throw 'RCON: sai mat khau' }
Write-Output '[RCON] auth OK'

function Read-Response {
    param($Stream, [int]$WaitMs)
    # Minecraft RCON: phan hoi la goi type=0 (co the bi cat thanh nhieu goi).
    # -> doc goi dau tien (cho toi da $WaitMs), roi doc tiep cac manh trong 300ms.
    $sb = New-Object Text.StringBuilder
    $deadline = (Get-Date).AddMilliseconds($WaitMs)
    $got = $false
    while ($true) {
        $remain = [int]($deadline - (Get-Date)).TotalMilliseconds
        if ($remain -le 0) { break }
        $Stream.ReadTimeout = [Math]::Max(1, $(if ($got) { [Math]::Min(300, $remain) } else { $remain }))
        try { $r = Read-Packet -Stream $Stream } catch { break }
        $got = $true
        if ($r.Body) { [void]$sb.Append($r.Body) }
        if ($got -and $remain -gt 400) {
            # da co phan hoi -> thu doc them manh con lai
            $deadline2 = (Get-Date).AddMilliseconds(350)
            while ((Get-Date) -lt $deadline2) {
                $Stream.ReadTimeout = 200
                try { $r2 = Read-Packet -Stream $Stream } catch { break }
                if ($r2.Body) { [void]$sb.Append($r2.Body) }
            }
            break
        }
    }
    return $sb.ToString().TrimEnd()
}

foreach ($c in $Commands) {
    Send-Packet -Stream $stream -Id 2 -Type 2 -Body $c
    $body = Read-Response -Stream $stream -WaitMs $TimeoutMs
    Write-Output ("[RCON] > {0}`n{1}" -f $c, $body)
    Start-Sleep -Milliseconds $CommandIntervalMs
}

$client.Close()

