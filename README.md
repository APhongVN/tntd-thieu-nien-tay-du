# TNTD Paper Server Workspace

Source, resource pack, scripts, tests, and release artifacts for the Thiếu Niên Tây Du Minecraft Paper server.

> [!IMPORTANT]
> This public repository is not a ready-to-run server bundle. It does not contain live worlds, databases, AuthMe data, server secrets, private API tokens, or the ignored local staging directories.

## Repository layout

- `PROJECTS/Phong*` — modular Java plugins and APIs
- `RESOURCEPACKS/tntd_pack` — source resource pack
- `SCRIPTS/` — build, validation, and maintenance scripts
- `DOCUMENTATION/` — project design, operations, and test plans
- `TEST_RESULTS/` — selected QA artifacts
- `RELEASES/` — historical and current release binaries (when explicitly kept)
- `TNTD_APP/` — local Windows admin Hub source

## Build

Java plugin builds use Gradle 9.x; see each module's `build.gradle` and the deployment scripts under `SCRIPTS/`. The public CI currently runs plugin unit tests and resource-pack validation.

The Control Hub source is in `TNTD_APP/`; it must be configured with a separate local server workspace using `TNTD_WORKSPACE` and `TNTD_SERVER_DIR` environment variables. Do not publish or expose runtime server files.

## Public repository hygiene

- Keep local secrets in ignored `SECRETS/` or the Hub's encrypted Vault (AES-256-GCM; Windows DPAPI-protected key); never commit real credentials.
- Local worlds, staging server folders, plugin databases, build caches, and backup directories are excluded by `.gitignore`.
- The Control Hub requires `X-API-Key` / Bearer authentication (and optional TOTP 2FA) for non-loopback requests; see `TNTD_APP/README.md`.
- Mod/Fabric-era project remnants and old mod artifacts were removed from the current repository tree; the historical Git commits are retained, so they may remain visible in commit history.
- If a credential was ever committed, rotate/revoke it even when the current file has been sanitized. The legacy RCON password from earlier commits has been rotated in the active local server configs and removed from current scripts.
