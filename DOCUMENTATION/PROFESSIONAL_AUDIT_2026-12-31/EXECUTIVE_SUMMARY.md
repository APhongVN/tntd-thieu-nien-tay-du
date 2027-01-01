# Full Project Takeover Audit — Executive Summary

**Timestamp:** 2026-12-31 (UTC+7) · **Repository:** `APhongVN/tntd-thieu-nien-tay-du` (public at last verification) · **Traceable GitHub `main`:** `5e9d2b64fc50cdcee4c09c6f69d43417a692d29e` · **Local starting commit:** `dac1318a06e73878c2ac39ba2fc681c487388ff0` · **Working branch:** `work/tntd-professional-remediation-20261231` (local only; no push, no merge to main).

## Verdict

**Baseline professional score: 27/100. Release gate: NO-GO.**

The workspace is a substantial, multi-module Minecraft Paper server project with 30 heroes, 120 registered skill specs, 15 ranks, several coherent plugin modules, a 1.21.11 pack format 75 resource pack, and 262 fresh local unit-test passes after limited fixes. Those strengths do not justify release. Critical data/economy, authentication, world topology, backup coverage, remote CI and player-visual evidence gaps remain. This is a fresh evaluation from local source/config, fresh local unit tests, historical screenshots and read-only filesystem/database/log inspection; previous scores were reviewed but not reused.

| Area | Weight | Score | Evidence class & limit |
|---|---:|---:|---|
| Architecture/code quality | 10 | 4 | Code review only; module/API targets diverge, DB lifecycle risk. |
| Data integrity/economy | 12 | 2 | Code and unit test review; escrow/rollback defects unresolved; no live fault injection. |
| RPG/gameplay/progression/combat | 12 | 4 | Code/config inventory; 30 heroes/120 specs present; gameplay fixes not applied. |
| World design/navigation | 12 | 2 | Config/disk/log inspection; five dedicated worlds absent on disk; no live current-client proof. |
| NPC/boss/animation/interaction | 8 | 3 | Config/code mapping only; current BetterModel/arena runtime not tested. |
| GUI/UX/tooltips/onboarding | 12 | 3 | Static review + historical Dec 18–19 screenshots (not current HEAD); no current client capture. |
| Resource pack/visual quality | 10 | 3 | ZIP/JSON/format validation passes; visual fidelity not judged from current client. |
| Performance/stability | 8 | 3 | No live load/TPS run; VFX budget and DB race risks observed in code. |
| Security/moderation | 8 | 2 | Static config/source; fail-open auth partially fixed on branch, remaining P0 gates open. |
| Backup/docs/release readiness | 8 | 2 | Safe timestamped backup made; manifest verified; restore drill NOT TESTED; remote docs pre-existing. |
| **Total** | **100** | **27** | **Open P0 blockers remain.** Confidence medium-high for source/static; low for live visual/performance. |

## Top risks and evidence status

1. **P0 data integrity / economy [OPEN]:** `TradeService` persists OPEN escrow before debits and lacks durable per-leg debit receipt; `TradeEscrowLogic.rollback` sets `REFUNDED` before refund success and returns tautological `... || true`. FakeWallet tests always succeed on deposit; no injected-failure or crash-recovery proof. See `FINDINGS.csv` `P3-RE01/02`.
2. **P0 world topology [OPEN on live disk; partial branch fix]:** Config originally targeted `world` for five realms and boss arenas; runtime `SERVER_PAPER` contains only `world`, `world_nether`, `world_the_end`; five dedicated realm folders and `world_hub` absent. Branch updates config maps and adds `RealmWorldConfigTest`; worlds still must be created/validated after owner-approved backup and staging test.
3. **P0 auth/AI [PARTIAL]:** Auth fail-open code existed in RealmService, AuthWelcomeService, PhongBot. Branch adds package-local fail-closed `AuthGateDecision`; fresh Core/Bot/World tests green. PhongBot owner approval still checks generic `phong.bot.admin` not pinned owner UUID; pending confirmation TTL/cap remains unfixed; no runtime AuthMe-disabled test.
4. **P0 backup/CI [PARTIAL]:** `PhongOps` include-worlds updated to include five realm IDs; `BackupLogic.isBackupValid` still shallow (nonempty ZIP/manifest only); no full restore drill. `SCRIPTS/validate_pack.py` made portable and fail-closed, tested valid/missing ZIP; `.github/workflows/ci.yml` still Ubuntu calls `gradle` without wrapper and remote run on main `52763136101` failed with 12/42 core tests while local fresh JDK21/JDK25 runs were 42/42 green — requires remote failure diagnosis, not dismissal.
5. **RPG P2 criticals [OPEN]:** `activateHeroFromToken` clears `ownedHeroes` before adding hero; 19/30 GUI-advertised passives lack production implementation; PvP tag writer missing/unused WorldGuard handle/safe-zone inconsistency; rank14+ hides modifiers; YAML/runtime price/rarity/material contradictions.
6. **Visual/live QA [BLOCKED]:** No running Java/Prism/Paper processes found, no port 25565 listener. Existing screenshots are historical Dec 18–19 2026, some from singleplayer/Fabric-era surfaces; no current Paper HEAD screenshots for hub/five realms/NPC/boss/GUIs/pack/tooltips. Contact sheets reviewed (visible old hub structures, HUD overlap/chat errors, lava/fire bursts, no current live proof). Do not treat historical images as current visual PASS.
7. **Runtime config [NO-GO]:** Read-only snapshot shows `online-mode=false`, `white-list=false`, `enable-rcon=false`, `resource-pack=` empty; server log shows Java 25 startup of prior run (46.5s) with legacy datapack parse errors. No network changes made. Public-internet launch blocked pending owner security gates.

## Partial safe remediation applied on working branch

- Updated `SCRIPTS/validate_pack.py`: portable root/args/env, fail-closed on missing ZIP, ZIP CRC/duplicate/path checks, JSON validation, `pack.mcmeta` format 75 and tntd items check. Tested: valid pack PASS; missing pack exit 1.
- Updated `PhongWorld/src/main/resources/config.yml` five realms to dedicated worlds; added `RealmWorldConfigTest` (green).
- Updated `PhongBoss/src/main/resources/config.yml` five arenas to matching dedicated worlds.
- Updated `PhongOps/src/main/resources/config.yml` backup `include-worlds` to include the five dedicated realm worlds.
- Added package-local `AuthGateDecision` helpers and applied fail-closed AuthMe checks in `RealmService`, `AuthWelcomeService`, `PhongBotPlugin`; no Gradle cross-module artifact dependency required.
- All 9 modules fresh test matrix (JDK21) after fix: **262 tests, 0 fail, 0 error, 0 skipped** (Core core 42, core-api 35, Economy 34, Rpg 29, Skills 23, World 24, Ops 12, Bot 34, Craft 17, Boss 12). Remote CI still needs separate green run after commit/push (not pushed).
- No production world/DB data deleted or overwritten; no server started; no port/RCON/network changes; no remote push/merge.

## Backup and live-state evidence

- Safe pre-remediation copy: `BACKUPS/PROFESSIONAL_PRE_REMEDIATION_20261231-001528` (1,510 manifest records including pack ZIP copy; 1,509 checked earlier; DB copy made via SQLite online backup API; manifest hash records snapshot; live DB integrity `ok`, schema_version max 4 whereas source `SCHEMA_VERSION=10` — may be legacy/inactive DB, runtime migration not tested).
- Five dedicated realm world folders absent in `SERVER_PAPER`; no `world_hub`; staging P27 has only `world`, `world_hub`, nether/end, not five realms. No live server process is running; live tests are BLOCKED by process guard/no client environment.
- Pack: `STAGING/P27_TEST_READY/plugins/PhongOps/resourcepack/tntd_resourcepack.zip` 846 entries, CRC valid, `pack.mcmeta` format 75, source pack 847 files and 0 invalid JSON. Visual quality remains historical/static only.

## Companion reports (all in this folder unless noted)

- `FULL_AUDIT.md` — detailed P1–P5 review, baseline vs current findings.
- `FINDINGS.csv` / `FINDINGS.json` — 33 evidence-classified findings.
- `VISUAL_QA_REPORT.md` — image catalog, contact sheets, historical observations, live capture BLOCKED matrix.
- `TEST_REPORT.md` — real commands, JDK21/JDK25 matrix, remote CI vs local discrepancy, pack checks.
- `COMPATIBILITY_MATRIX.md` — Paper/Java/BetterModel/plugin/resource pack facts and matrix.
- `BACKUP_RESTORE_REPORT.md` — backup manifest, DB snapshot, restore drill NOT TESTED.
- `RELEASE_READINESS.md` — gate-by-gate NO-GO criteria.
- `audit_state.json` — machine-readable scores, evidence classes, blockers.
- `DOCUMENTATION/HANDOVER/ANTIGRAVITY_HANDOVER.md`, `handover_state.json`, `SESSION_LOG.md` — continuation handover and commands/decisions.
