<#
  build_mod_manifest.ps1 — TNTD mod inventory with full compatibility columns.

  Reads fabric.mod.json / quilt.mod.json straight out of every JAR in a Prism instance
  mods folder (no game launch) and emits a CSV with the audit columns:
    filename | enabled | size_bytes | mod_id | version | minecraft_dep | loader | side |
    dependencies | sha256 | purpose | classification
  classification is a heuristic (never silently trusted): unknown ids land in REVIEW.

  Usage:
    powershell -ExecutionPolicy Bypass -File build_mod_manifest.ps1 `
      -ModsDir "<instance>\minecraft\mods" -Out "<file>.csv" [-LoaderVersion 0.19.2]
#>
param(
    [Parameter(Mandatory = $true)][string] $ModsDir,
    [Parameter(Mandatory = $true)][string] $Out,
    [string] $DisabledSuffix = ".disabled",
    [string] $LoaderVersion = "0.19.2"
)

Add-Type -AssemblyName System.IO.Compression.FileSystem

function Get-Metadata([string] $zipPath) {
    $zip = $null
    try {
        $zip = [System.IO.Compression.ZipFile]::OpenRead($zipPath)
        foreach ($name in @('fabric.mod.json', 'quilt.mod.json')) {
            $entry = $zip.GetEntry($name)
            if ($null -eq $entry) { continue }
            $sr = New-Object System.IO.StreamReader($entry.Open())
            try { $raw = $sr.ReadToEnd() } finally { $sr.Dispose() }
            $obj = $raw | ConvertFrom-Json
            if ($name -eq 'quilt.mod.json' -and $obj.PSObject.Properties['quilt_loader']) {
                $q = $obj.quilt_loader
                $desc = ''
                if ($q.PSObject.Properties['metadata'] -and $q.metadata.PSObject.Properties['description']) {
                    $desc = [string]$q.metadata.description
                }
                return [pscustomobject]@{
                    id          = [string]$q.id
                    version     = [string]$q.version
                    environment = 'both'
                    description = $desc
                    depends     = (@($q.depends | ForEach-Object { [string]$_.id }) -join ';')
                    soft        = ''
                }
            }
            $soft = ''
            if ($obj.PSObject.Properties['softDepends'] -and $obj.softDepends) {
                $soft = (@($obj.softDepends.PSObject.Properties | ForEach-Object { 'soft:' + $_.Name }) -join ';')
            }
            return [pscustomobject]@{
                id          = [string]$obj.id
                version     = [string]$obj.version
                environment = $(if ($obj.environment) { [string]$obj.environment } else { '*' })
                description = $(if ($obj.description) { ([string]$obj.description) -replace '[\r\n]+', ' ' } else { '' })
                depends     = $(if ($obj.depends) { (@($obj.depends.PSObject.Properties | ForEach-Object { $_.Name }) -join ';') } else { '' })
                soft        = $soft
            }
        }
    } catch { return $null } finally { if ($zip) { $zip.Dispose() } }
    return $null
}


# Explicit, human-verified classifications for ids seen in TNTD instances.
# Anything not listed falls through to the generic heuristics below.
$KNOWN = @{
    # --- Feature overlap with TNTD's own systems (candidates to disable/replace) ---
    'antilog'              = 'OVERLAP_TNTD_SECURITY'      # TNTD AuthManager + AntiBotEngine do anti account-hijack
    'phongcheckprofiles'   = 'OVERLAP_TNTD_SECURITY'      # duplicate-IP/profile checks already in AntiBotEngine
    'noobtrade'            = 'OVERLAP_TNTD_NPC_TRADE'     # TNTD NpcTradeGui/TradeEditorGui owns villager trading
    'trade'                = 'OVERLAP_TNTD_NPC_TRADE'     # second server-side trade mod -> ambiguous click target
    # --- Server-side protection / audit ---
    'ledger'               = 'SERVER_AUDIT'
    'packetward'           = 'SERVER_PROTECTION'
    'crashexploitfixer'    = 'SERVER_PROTECTION'
    'tickshield'           = 'SERVER_PERF_GUARD'
    # --- Libraries (required by others; never delete blindly) ---
    'owo'                  = 'LIBRARY_EMBEDDED_OR_REQUIRED'
    'toadlib'              = 'LIBRARY_EMBEDDED_OR_REQUIRED'
    'puzzleslib'           = 'LIBRARY_EMBEDDED_OR_REQUIRED'
    'mineconf'             = 'LIBRARY_EMBEDDED_OR_REQUIRED'
    'configurable'         = 'LIBRARY_EMBEDDED_OR_REQUIRED'
    'collective'           = 'LIBRARY_EMBEDDED_OR_REQUIRED'
    'commonnetworking'     = 'LIBRARY_EMBEDDED_OR_REQUIRED'
    'forgeconfigapiport'   = 'LIBRARY_EMBEDDED_OR_REQUIRED'
    'packetevents'         = 'LIBRARY_EMBEDDED_OR_REQUIRED'
    'embellish-chat'       = 'LIBRARY_EMBEDDED_OR_REQUIRED'
    'placeholder-api'      = 'LIBRARY_EMBEDDED_OR_REQUIRED'
    'fabric-api'           = 'LOADER_OR_REQUIRED_LIB'
    'fabric-language-kotlin' = 'LOADER_OR_REQUIRED_LIB'
    # --- Server utilities ---
    'essential_commands'   = 'SERVER_UTILITY'
    'uuidcommand'          = 'SERVER_UTILITY'
    'mc-worlds'            = 'SERVER_UTILITY'
    'chunky'               = 'SERVER_TOOLING'
    'ksyxis'               = 'SERVER_PERF'
    'servercore'           = 'SERVER_PERF'
    'noisium'              = 'SERVER_PERF'
    'tt20'                 = 'SERVER_PERF'
    'immersive_optimization' = 'SERVER_PERF'
    'commandoptimiser'     = 'SERVER_PERF'
    # --- Client QoL that also loads on server (side '*' but client-facing) ---
    'carryon'              = 'MIXED_CARRY_BLOCKS'
    'clientsort'           = 'CLIENT_QA_OR_QOL'
    'fsit'                 = 'CLIENT_QA_OR_QOL'
    'idletweaks'           = 'CLIENT_QA_OR_QOL'
    'image2map'            = 'TOOLING_ADMIN'
    'skinshuffle'          = 'CLIENT_COSMETIC'
    'yet_another_config_lib_v3' = 'LIBRARY_EMBEDDED_OR_REQUIRED'
    # --- Currently DISABLED in TNTD instances (kept for rollback, not loaded) ---
    'modernnetworking'    = 'DISABLED_LIBRARY'
    'nbtcopy'             = 'DISABLED_ADMIN_QOL'
    'noob-guard'          = 'DISABLED_UNKNOWN'        # ships the ModMenu placeholder description — purpose unverified
    'notenoughcrashes'    = 'DISABLED_CRASH_HANDLER'
    'overworldpiglins'    = 'DISABLED_WORLD_BEHAVIOUR'
    'pickupnotifications' = 'CLIENT_QA_OR_QOL'
    'vmp'                 = 'SERVER_PERF'
    # --- Enabled but previously unclassified ---
    'nooblan'             = 'SERVER_LAN_MENU'         # customises Open-to-LAN MOTD (relevant to BLK-02)
}

function Get-Classification([string] $lid, [string] $side) {
    if ($KNOWN.ContainsKey($lid)) { return $KNOWN[$lid] }
    if ($lid -match 'fabric_api|^fabricloader|^fabric$') { return 'LOADER_OR_REQUIRED_LIB' }
    if ($lid -match 'sgui|architectury|^balm|cloth|yacl|playerax|placeholder_api|geckolib|libgui|libnine|joml|blue_endless|placeholderapi') { return 'LIBRARY_EMBEDDED_OR_REQUIRED' }
    if ($lid -match 'meteor|wurst|baritone|panda.?anti|impact|epicme') { return 'RISK_CHEAT_OR_RISKY_QA' }
    if ($lid -match 'thieunientaydu|tntd') { return 'PROJECT_TNTD' }
    if ($lid -match 'luckperms|authme|^lp$|^chat') { return 'SERVER_REQUIRED_AUTH_OR_PERMS' }
    if ($side -eq 'client') { return 'CLIENT_OPTIONAL' }
    if ($lid -match 'jei|emi|rei|minimap|xaurora|shulker|inventory|tooltip|hud|zoom|cape|shader|sodium|lithium|starlight|memory|ferrite|krypton|spark') { return 'CLIENT_QA_OR_QOL' }
    if ($lid -match 'worldedit|schematic|litematica|coreprotect|litelog') { return 'TOOLING_ADMIN' }
    if ($lid -match 'vault|economy|shop|chest|market|auction') { return 'SERVER_ECONOMY' }
    return 'REVIEW'
}

$rows = New-Object System.Collections.Generic.List[object]
# `-Filter '*.jar'` alone silently skips `*.jar.disabled`, which is exactly how a disabled mod
# hides from an audit. Collect both patterns and de-duplicate on full path.
$targets = @()
$targets += Get-ChildItem -LiteralPath $ModsDir -Filter '*.jar' -File
$targets += Get-ChildItem -LiteralPath $ModsDir -Filter ('*' + $DisabledSuffix) -File
$targets | Sort-Object FullName -Unique | Sort-Object Name | ForEach-Object {
    $jar = $_
    $enabled = 'YES'
    if ($jar.Name.EndsWith($DisabledSuffix, [StringComparison]::OrdinalIgnoreCase)) { $enabled = 'NO' }
    $meta = Get-Metadata $jar.FullName
    $id = ''; $ver = ''; $side = '*'; $deps = ''; $desc = ''
    if ($null -ne $meta) {
        $id = [string]$meta.id; $ver = [string]$meta.version; $side = [string]$meta.environment
        $desc = [string]$meta.description
        $parts = @($meta.depends, $meta.soft) | Where-Object { $_ -and ($_ -notmatch 'java') }
        $deps = ($parts -join ';')
    } else {
        $desc = 'NO fabric.mod.json / quilt.mod.json (plain library or foreign loader)'
    }
    $mcDep = if ($deps -match '(^|;)minecraft(;|$)') { 'declared' } else { '' }
    $cls = Get-Classification $id.ToLowerInvariant() $side
    if ($desc.Length -gt 120) { $desc = $desc.Substring(0, 120) }
    $rows.Add([pscustomobject]@{
        filename       = $jar.Name
        enabled        = $enabled
        size_bytes     = $jar.Length
        mod_id         = $id
        version        = $ver
        minecraft_dep  = $mcDep
        loader         = "fabric/$LoaderVersion"
        side           = $side
        dependencies   = $deps
        sha256         = (Get-FileHash -LiteralPath $jar.FullName -Algorithm SHA256).Hash
        purpose        = $desc
        classification = $cls
    })
}

$rows | Export-Csv -LiteralPath $Out -NoTypeInformation -Encoding UTF8
"ROWS=$($rows.Count) OUT=$Out"
$rows | Group-Object classification | Sort-Object Count -Descending | ForEach-Object { "{0,-32} {1}" -f $_.Name, $_.Count }
"--- DISABLED: $(($rows | Where-Object { $_.enabled -eq 'NO' } | Measure-Object).Count) ---"
$rows | Where-Object { $_.enabled -eq 'NO' } | ForEach-Object { $_.filename }
"--- NO fabric.mod.json ---"
$rows | Where-Object { -not $_.mod_id } | ForEach-Object { $_.filename }
"--- DUPLICATE mod_id ---"
$rows | Where-Object { $_.mod_id } | Group-Object mod_id | Where-Object Count -gt 1 | ForEach-Object { $_.Name + ' x' + $_.Count }
