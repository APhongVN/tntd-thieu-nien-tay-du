# BACKUP / RESTORE REPORT — 2026-12-31

## Safe pre-remediation backup executed

- Location: `BACKUPS/PROFESSIONAL_PRE_REMEDIATION_20261231-001528/`
- Manifest: `BACKUPS/PROFESSIONAL_PRE_REMEDIATION_20261231-001528/MANIFEST.json`
- Source scope copied: `SERVER_PAPER/plugins/PhongCore` (DB snapshot + backups), Phong plugin config folders, AuthMe, WorldGuard, core server configs yml/properties/json (non-secret scope, no credential echo), `SERVER_PAPER/world`, `world_nether`, `world_the_end`, `RESOURCEPACKS/tntd_pack`, `STAGING/P27_TEST_READY/plugins/PhongOps` pack ZIP. Large/unrelated JARs and server staging world files skipped (listed in manifest `skipped`).
- Manifest records: **1,510 files**, total bytes recorded, SHA-256 per file, `snapshot_method: sqlite3 online backup API` for `SERVER_PAPER/plugins/PhongCore/phong.db`.
- Verification: rehashed backup files against manifest after DB snapshot hash metadata correction; copied snapshot SQLite `PRAGMA integrity_check` = `ok`, `schema_version` max=4 (live source snapshot schema mismatch source `SCHEMA_VERSION=10`; do not modify live DB; validate migration in staging copy).
- Resource pack ZIP copy: SHA-256 `7835b23bd66d0229de6e3cee218e9d13d809f57c522dabf29b6be803d05d2e73` (~0.9 MB), 846 entries CRC `testzip()` None.
- Live `SERVER_PAPER` world inventory at backup: only `world` (554 files), `world_nether` (19), `world_the_end` (19); no `world_hub`/5 dedicated realm directories existed to copy, manifest notes absence in scope. No real data deleted or overwritten.

## Restore drill

- **Own backup restore validation:** backup files are readable, hashes match manifest except intentional source-vs-SQLite-snapshot difference recorded separately; SQLite snapshot integrity ok. This is **backup verification**, not full restore.
- **Restore to isolated staging:** **NOT TESTED** during this pass. No server start/restore overwrite performed. Prior P35 restore drill evidence covered only `world_hub+world` and is not proof of all five realm worlds, current DB schema, plugins, and pack.
- Required drill after remediation: copy backup to temporary isolated root (not `SERVER_PAPER`), restore world dirs + `phong.db` + plugin configs + pack, start Paper with no network exposure (process guard and owner approval), run plugin health/smoke test, check schema migration and world list, then delete staging only after evidence log saved.

## Existing PhongOps backup path (source audit, baseline)

- `PROJECTS/PhongOps/src/main/resources/config.yml:14`: baseline include-worlds only `world`, `world_hub`, `world_nether`, `world_the_end`; working branch adds five dedicated realm IDs.
- `PhongOpsPlugin.java:215-259`: VACUUM INTO DB via PhongCore backupTo then copy worlds/plugins; `sqliteBackup` uses `latch.await(15, TimeUnit.SECONDS)` **without checking return value**; then validates via shallow `BackupLogic.isBackupValid`.
- `BackupLogic.java:25-28`: only ZIP exists + nonempty + manifest exists; no ZIP CRC/hash/manifest content check. `BackupLogicTest.java:31-40` proves arbitrary `"data"` bytes pass with dummy manifest.
- Required fix: make `isBackupValid` parse ZIP CRC, manifest format & SHA-256, verify required world/DB entries and non-zero file count; do not accept alternate empty/manifest-only archives; restore-drill in CI staging with failing/partial backup fixtures.
