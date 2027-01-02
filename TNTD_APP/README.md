# TNTD Control Hub

Local Windows control center for the TNTD Paper 1.21.11 server. The app includes a FastAPI backend, a browser-based admin UI, and an optional node-agent scaffold.

## Requirements

- Windows 10/11
- Python 3.11+
- Java 25 and a separately provisioned Paper 1.21.11 server (not included)

## Install & run (PowerShell)

```powershell
cd TNTD_APP
py -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install -r requirements.txt
$env:TNTD_WORKSPACE = 'C:\path\to\your\TNTD_WORKSPACE'
$env:TNTD_SERVER_DIR = 'C:\path\to\your\TNTD_WORKSPACE\STAGING\P38_SMOKE_TEST'
python -m uvicorn hub.app:app --host 127.0.0.1 --port 8180
```

Open http://127.0.0.1:8180. Keep the Hub bound to localhost unless you place it behind an authenticated, TLS-protected gateway. Do not expose the admin API directly to the public Internet.

## Data and security

- Runtime secrets belong in the local encrypted Vault under `.vault/`; never commit real API keys, RCON passwords, Discord tokens, or webhook URLs.
- **Inbound API authentication is enabled:** loopback (`127.0.0.1`) is trusted locally; any request from LAN/Radmin/reverse proxy must send `X-API-Key: <HUB_API_KEY>` (or `Authorization: Bearer <key>`). When a `TOTP_SECRET` is configured, remote requests also require `X-TOTP-Code: <6 digits>`. Set `TNTD_REQUIRE_TOTP=1` to enforce TOTP on loopback too.
- **Behind a same-host reverse proxy** (Nginx/Caddy/Cloudflare Tunnel), the proxy connects from `127.0.0.1`, so set `TNTD_REQUIRE_AUTH=1` to force `HUB_API_KEY` (and TOTP when configured) even for loopback requests. Disable query-string access logging in the proxy and/or rely on the one-time WebSocket ticket (`POST /api/auth/ws-ticket`) instead of putting keys in WS URLs.
- **Node agents:** `X-Node-Token` (`NODE_AGENT_TOKEN`) is accepted only on `POST /api/agent/telemetry`; it cannot read other nodes.
- **Vault key protection:** on Windows the Vault key is encrypted with Windows DPAPI (Current User) in `.vault/vault.key.dpapi`; legacy `.vault/vault.key` files are migrated automatically. If DPAPI decryption fails (different Windows user/profile), the Hub refuses to overwrite the key and raises an error instead of silently losing access to `secrets.gcm`. On Linux/macOS use `TNTD_VAULT_KEY` in production.
- `TNTD_WORKSPACE` and `TNTD_SERVER_DIR` are runtime paths; server files, databases, worlds, backups, and credentials are not part of this app source.
- Live player snapshots are read from `plugins/PhongOps/live_players.json` when the PhongOps exporter is installed.
- File editing, server control, process management, and Radmin operations are intended for a trusted local admin only. Do not expose port 8180 directly to the public Internet; put an authenticated TLS proxy in front if remote access is needed.

## Optional node agent

```powershell
python agent/node_agent.py --hub http://127.0.0.1:8180 --node-id local-win11 --interval 5
```

For a remote LAN/VPS agent set `NODE_AGENT_TOKEN` on both the Hub Vault and the agent; the agent authenticates with `X-Node-Token` and POSTs snapshots to `/api/agent/telemetry`.

## Tests and validation

```powershell
python -m py_compile hub\*.py
```

The Java plugin modules live in the sibling `../TNTD_WORKSPACE/PROJECTS` repository and are built independently with Gradle.
