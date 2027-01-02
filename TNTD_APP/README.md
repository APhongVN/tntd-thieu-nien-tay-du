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
- `TNTD_WORKSPACE` and `TNTD_SERVER_DIR` are runtime paths; server files, databases, worlds, backups, and credentials are not part of this app source.
- Live player snapshots are read from `plugins/PhongOps/live_players.json` when the PhongOps exporter is installed.
- File editing, server control, process management, and Radmin operations are intended for a trusted local admin only.

## Optional node agent

```powershell
python agent/node_agent.py --node-id local-win11 --interval 5
```

## Tests and validation

```powershell
python -m py_compile hub\*.py
```

The Java plugin modules live in the sibling `../TNTD_WORKSPACE/PROJECTS` repository and are built independently with Gradle.
