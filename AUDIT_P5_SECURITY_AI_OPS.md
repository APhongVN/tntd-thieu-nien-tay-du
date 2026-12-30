# AUDIT P5 — SECURITY, AI, OPS, DOCUMENTATION GOVERNANCE & RELEASE READINESS

**Audit time:** 2026-12-30 (UTC+7) · **Repository:** APhongVN/tntd-thieu-nien-tay-du  
**Branch / audit commit:** main / dac1318a06e73878c2ac39ba2fc681c487388ff0 · **GitHub access:** verified  
**GitHub visibility:** **PUBLIC** (the brief requested PRIVATE)  
**P5 score:** **43/100** · **Confidence:** **MEDIUM**

## 1. Executive verdict

The repo contains a bounded PhongBot action registry rather than an unrestricted console/shell agent; it uses named READ/NOTIFY/CONFIRM actions, permission checks and a confirmation GUI. It also has per-user rate limiting, a key manager, a scheduled backup implementation with save-off/flush/save-on structure, SHA-256 manifest generation and a tracked P35 restore drill that passed for a limited two-world scope.

The most important security defect is fail-open authentication integration: both the core AuthWelcomeService and PhongWorld RealmService return authenticated/allowed when AuthMe is absent or when the reflective AuthMe API check throws. For an internet-facing server this converts missing/broken auth into permission to proceed. Owner confirmation is based on the generic permission phong.bot.admin rather than a pinned owner UUID. The confirmation token map has no TTL or size limit in the sampled implementation.

Backup operations omit the five newly named realm worlds from include-worlds; the P35 restore evidence covers only world and world_hub. Backup validation checks only that a non-empty file and manifest exist; a test passes an arbitrary file containing data and a manifest containing abc. The pack validator is also non-hermetic: it searches a fixed Windows path and exits with code 0 when the zip is missing, while CI runs on ubuntu-latest.

A repository-governance mismatch must be addressed: GitHub reports the repository visibility as PUBLIC. This audit did not find matching results for several common token patterns through indexed code search, but that is not a complete secret scan; the Gitleaks workflow step did not execute because the earlier core test step failed.

## 2. Inventory and sampling record

- Full Git tree: 2,977 entries, 2,670 blobs, not truncated.
- P5 owned-scope inventory: **810 blob files** across PhongBot, PhongOps, PhongGuardTests, security/QA docs, scripts, logs and plugin lockfile.
- PhongGuard source: **not present** in the audited source tree. PhongGuardTests contains one test source file, GuardLockdownLogicTest.java, with two pure logic tests. No internal anti-cheat implementation claims can be made from that absence.
- Deep review: **17 primary artifacts** covering bot action/confirmation, auth boundary, backup implementation/config/validation/tests, CI workflow, gate documentation, restore evidence and selected scripts.
- Entire SCRIPTS/logs and LOGS trees were inventoried; only risk-relevant, selected artifacts were read in depth. This is not a claim that every historical log was inspected.
- Secret-pattern check used indexed GitHub code search for common patterns (AIza, ghp_, github_pat_, sk_live_, apiKey =, password =); zero search results were returned. This is not equivalent to a full repository secret scan. CI Gitleaks did not reach its step on the audit commit.
- No local environment, environment variables, live server, secrets folder or credential material was read.

## 3. Threat model

| Asset | Actor / entrypoint | Existing control | Residual risk |
|---|---|---|---|
| Player identity | Unauthenticated join / AuthMe plugin | AuthWelcomeService and RealmService query AuthMe | Fail-open when AuthMe missing or API reflection fails. |
| Owner/admin authority | Player with permissions; Bot ConfirmGui | phong.bot.admin permission and confirmation button | Generic permission is not owner identity; no pinned owner UUID proof in this flow. |
| AI command execution | Player prompt → PhongBot askAsync → ActionRegistry | Allowlisted action IDs; forbidden terms; permission checks | Keyword-based injection filter and confirmation-token lifecycle need stronger controls. |
| AI confirmation | Pending token → ConfirmGui | Single-use consumeConfirm; permission check before consume | Pending map has no TTL/cap; any holder of admin permission can approve. |
| API/provider credentials | Gemini key source/config | Key manager + masked diagnostics | Full secret redaction and external secret-store ACL not established. |
| World/plugin data | Scheduled backup | Save-off/flush/copy/SQLite API/manifest/save-on | Five realm worlds omitted; SQLite wait timeout ignored; validation does not verify checksum. |
| Resource pack release | CI validator | Pack metadata/content checks if zip found | Hard-coded Windows root + missing ZIP exits 0; Ubuntu CI can pass without validating a pack. |
| Anti-cheat / join abuse | Player packet/chat/login activity | One pure lockdown logic test; possible external plugin | PhongGuard source absent; no implementation review or current live false-positive evidence. |
| Repository contents | Public internet | .gitignore and token search | Repository is public despite requested private state; indexed search is not full secret scanning. |

## 4. PhongBot: permission and AI action governance

ActionRegistry defines explicit action IDs and categories, rejects a forbidden action vocabulary, checks that action IDs are registered and asks a permission predicate before authorization. Available action families in the sampled source are READ, NOTIFY and CONFIRM; no arbitrary shell or console command action is registered. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongBot/src/main/java/vn/tntd/bot/ActionRegistry.java#L20-L95.

askAsync() applies a prompt-injection keyword filter, applies a per-user rate limit, authorizes action IDs and otherwise routes to live data, helper/FAQ or provider-backed response. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongBot/src/main/java/vn/tntd/bot/PhongBotPlugin.java#L405-L455. Rate limiting defaults to five questions per minute per user and also calls a daily quota check: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongBot/src/main/java/vn/tntd/bot/PhongBotPlugin.java#L294-L311.

ConfirmGui checks permission before consuming the pending token, then executes or rejects the action. This is a useful single-use pattern. However:
- canApproveConfirm() tests phong.bot.admin permission, not a stored owner UUID/identity assertion. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongBot/src/main/java/vn/tntd/bot/PhongBotPlugin.java#L84-L94.
- pending confirmations are held in an unbounded HashMap; the inspected code does not attach expiration time or capacity policy. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongBot/src/main/java/vn/tntd/bot/ActionRegistry.java#L24-L42 and https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongBot/src/main/java/vn/tntd/bot/ActionRegistry.java#L75-L90.
- A text keyword filter is a useful rejection layer but does not prove semantic prompt-injection resistance against paraphrase, encoding or multi-turn manipulation.
- The permission helper treats identities beginning with console as privileged; integrations must ensure identity strings cannot be caller-controlled. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongBot/src/main/java/vn/tntd/bot/PhongBotPlugin.java#L294-L300.

## 5. Authentication and guard integration

AuthWelcomeService.isAuthMeAuthenticated() returns true when AuthMe is absent and also returns true if the reflective API check throws. RealmService.isAuthOk() uses the same fail-open policy when require-auth is enabled. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/AuthWelcomeService.java#L84-L96 and https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongWorld/src/main/java/vn/tntd/world/RealmService.java#L92-L103.

This audit does not assert the live server is currently in offline-mode; the repository does not provide sufficient current runtime proof for that decision. The documented GO-LIVE gate itself leaves online-mode/authentication, owner UUID, AuthMe hardening and related controls unresolved. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/DOCUMENTATION/10_QA_AND_TESTING/GO_LIVE_SECURITY_GATE.md#L1-L30.

PhongGuard source code is absent from the tree. The only reviewed PhongGuardTests source exercises lockdown allow/deny logic; it does not prove chat/command throttles, packet limits, false-positive handling or integration with GrimAC. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongGuardTests/src/vn/tntd/guard/GuardLockdownLogicTest.java#L1-L20.

## 6. Backup and restore readiness

PhongOps configuration includes only world, world_hub, world_nether and world_the_end, not world_hoa_qua_son, world_long_cung, world_dia_phu, world_thien_dinh or world_tay_thien. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongOps/src/main/resources/config.yml#L1-L17. The backup code iterates only configured include-worlds, copies plugin/config data, creates a ZIP and SHA-256 manifest, then schedules autosave back on in finally. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongOps/src/main/java/vn/tntd/ops/PhongOpsPlugin.java#L202-L270.

The SQLite call waits up to 15 seconds but does not inspect the boolean result of CountDownLatch.await(); if the destination has not appeared, fallback backup begins. This is a concurrency/recovery point to test, not proof that every run fails. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongOps/src/main/java/vn/tntd/ops/PhongOpsPlugin.java#L275-L300.

BackupLogic.isBackupValid() only checks non-empty ZIP plus existence of a manifest; it does not read the manifest, recompute the ZIP SHA-256 or inspect archive integrity. The unit test writes the literal text data as the ZIP and the literal manifest abc backup-1.zip, then expects true. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongOps/src/main/java/vn/tntd/ops/BackupLogic.java#L20-L30 and https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongOps/src/test/java/vn/tntd/ops/BackupLogicTest.java#L25-L45.

**Positive restore evidence:** P35 restore drill is recorded PASS on 2026-12-26. It restored an isolated copy of phong.db, world_hub and world; SQLite integrity_check was ok, schema version 10, and hashes for DB/world_hub/world matched. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/DOCUMENTATION/QA/P35_RESTORE_DRILL_RESULT.json#L1-L47. This is valuable but does **not** prove restore of the five new realm worlds because they were outside the drill scope.

The GO-LIVE gate says restore drill is still pending. That statement is stale/inconsistent with the later P35 artifact for the limited two-world drill; the gate still has other unresolved conditions including online-mode, owner UUID and AuthMe. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/DOCUMENTATION/10_QA_AND_TESTING/GO_LIVE_SECURITY_GATE.md#L1-L30 and https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/DOCUMENTATION/QA/P35_RESTORE_DRILL_RESULT.json#L1-L20.

## 7. Secrets, privacy, logs and repository governance

GitHub reports repository visibility PUBLIC although the audit brief labels it PRIVATE. This is a governance finding, not evidence by itself that a secret was committed. Common token-pattern searches through the indexed GitHub code search returned no matches for the patterns sampled. The search was not exhaustive across all historical log content or all entropy-based secret formats. The CI Gitleaks step is after test and pack steps; because the matching run failed at core tests, there is no Gitleaks result for this SHA.

No secret value is reproduced in this report. No local environment variable or credential file was read. Before treating repository hygiene as clean, run a complete secret scanner against the full repository history and all tracked logs/artifacts, then rotate any credential that is confirmed exposed.

## 8. Runtime / CI / documentation findings

CI uses ubuntu-latest, Java 21 and invokes Gradle directly. It runs PhongCore tests before module tests, pack validation and secret scan. The exact commit audit run failed at core tests, so later validation stages were not executed. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/.github/workflows/ci.yml#L1-L30 and https://github.com/APhongVN/tntd-thieu-nien-tay-du/actions/runs/52735010113.

The pack validator searches only fixed Windows paths rooted at C:\Users\ASUS\Desktop\TNTD_WORKSPACE. If no pack ZIP exists, it prints PACK_NOT_BUILT_YET and exits with code 0. Since CI runs on Ubuntu, this can turn a missing/unbuilt pack into a green validation step. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/SCRIPTS/validate_pack.py#L1-L20.

## 9. Ten-criterion scorecard

| # | Criterion | Score | Verdict | Evidence | Main risk |
|---|---|---:|---|---|---|
| 1 | Authentication/identity and offline-mode exposure | 3/10 | Unsafe fail-open | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/AuthWelcomeService.java#L84-L96; https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongWorld/src/main/java/vn/tntd/world/RealmService.java#L92-L103 | Missing/broken AuthMe is treated as authenticated. |
| 2 | Permission model/admin owner protection/least privilege | 5/10 | Partial | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongBot/src/main/java/vn/tntd/bot/ActionRegistry.java#L20-L95; https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongBot/src/main/java/vn/tntd/bot/PhongBotPlugin.java#L84-L94 | Action allowlist exists; confirm permission is not owner UUID. |
| 3 | Prompt-injection resistance/scope/safe output/FAQ | 6/10 | Partial | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongBot/src/main/java/vn/tntd/bot/PhongBotPlugin.java#L405-L455 | Keyword block is not robust semantic injection defense. |
| 4 | AI tool governance/confirmation/idempotency/audit | 6/10 | Partial | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongBot/src/main/java/vn/tntd/bot/ActionRegistry.java#L75-L95; https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongBot/src/main/java/vn/tntd/bot/ConfirmGui.java#L28-L66 | Confirm exists; pending token TTL/cap and owner binding absent. |
| 5 | Secrets/privacy/redaction/rate limits/abuse | 5/10 | Partial | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongBot/src/main/java/vn/tntd/bot/PhongBotPlugin.java#L294-L311; https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/SCRIPTS/validate_pack.py#L1-L20 | Rate limit exists; full secret scan/redaction and private visibility unresolved. |
| 6 | PhongGuard/GrimAC integration and escalation | 1/10 | Not proven | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongGuardTests/src/vn/tntd/guard/GuardLockdownLogicTest.java#L1-L20 | PhongGuard source is absent; one pure lockdown test is insufficient. |
| 7 | Backup consistency/retention/integrity/restore | 4/10 | Partial | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongOps/src/main/resources/config.yml#L1-L17; https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongOps/src/main/java/vn/tntd/ops/BackupLogic.java#L20-L30; https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/DOCUMENTATION/QA/P35_RESTORE_DRILL_RESULT.json#L1-L47 | Five realms omitted; validation does not hash-check; drill only two worlds. |
| 8 | Runtime start/stop/health/observability/incident handling | 5/10 | Partial | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongOps/src/main/java/vn/tntd/ops/PhongOpsPlugin.java#L202-L270 | Scheduled backup and health controls exist; full incident drill not proven. |
| 9 | Documentation accuracy/governance/traceability | 5/10 | Mixed/stale | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/DOCUMENTATION/10_QA_AND_TESTING/GO_LIVE_SECURITY_GATE.md#L1-L30; https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/DOCUMENTATION/QA/P35_RESTORE_DRILL_RESULT.json#L1-L20 | Gate text conflicts with later limited restore pass; repo visibility claim conflicts. |
| 10 | QA/release readiness/current commit evidence | 3/10 | Not release-ready | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/.github/workflows/ci.yml#L1-L30; https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/SCRIPTS/validate_pack.py#L1-L20 | CI fails before gitleaks/pack gates; validator can false-green. |

**P5 total: 43/100.**

## 10. Finding register

### P5-F01 — CRITICAL — Authentication integration fails open when AuthMe is absent or broken
**Confidence: HIGH.** AuthWelcomeService returns true if the AuthMe plugin is missing and also returns true on reflective API exceptions. RealmService does the same even when require-auth is enabled. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/AuthWelcomeService.java#L84-L96 and https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongWorld/src/main/java/vn/tntd/world/RealmService.java#L92-L103.  
**Threat scenario:** AuthMe is removed, disabled, mismatched or its API changes; the integration reports authenticated.  
**Impact:** unauthenticated players may pass code paths that depend on the AuthMe result.  
**Safe validation:** staging-only test with AuthMe absent and with a deliberately unavailable API; expected result must be deny/fail closed.

### P5-F02 — HIGH — ConfirmGui authority is generic permission, not pinned owner identity
**Confidence: HIGH.** canApproveConfirm() checks phong.bot.admin; ConfirmGui accepts any player with that permission. The reviewed path does not compare a configured owner UUID. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongBot/src/main/java/vn/tntd/bot/PhongBotPlugin.java#L84-L94 and https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongBot/src/main/java/vn/tntd/bot/ConfirmGui.java#L28-L66.  
**Threat scenario:** a permission assignment error grants another admin the ability to approve privileged AI actions.  
**Impact:** owner-only approval is broader than the project claim.  
**Safe validation:** staging test with owner, ordinary admin and non-admin accounts; only configured owner identity should approve owner-sensitive actions.

### P5-F03 — HIGH — Scheduled backup omits the five new realm worlds
**Confidence: HIGH.** include-worlds contains only world, world_hub, world_nether and world_the_end. P35 restore drill covers world_hub and world, not the five new realm directories. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongOps/src/main/resources/config.yml#L1-L17 and https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/DOCUMENTATION/QA/P35_RESTORE_DRILL_RESULT.json#L1-L47.  
**Threat scenario:** restore after corruption or disk failure recovers DB/hub/legacy world but lacks one or more dedicated realm worlds.  
**Impact:** irreversible loss of realm terrain/builds relative to the last backup.  
**Safe validation:** staging backup/restore drill that includes each of the five world folders and compares per-world hashes.

### P5-F04 — HIGH — Backup validity check does not verify checksum or ZIP integrity
**Confidence: HIGH.** isBackupValid() only checks non-zero file and manifest existence. Its unit test accepts arbitrary data plus a manifest containing a dummy checksum string. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongOps/src/main/java/vn/tntd/ops/BackupLogic.java#L20-L30 and https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongOps/src/test/java/vn/tntd/ops/BackupLogicTest.java#L25-L45.  
**Threat scenario:** corrupted or truncated ZIP with an unrelated manifest is classified valid.  
**Impact:** a backup may be retained/reported success even though it cannot be restored.  
**Safe validation:** corrupt/truncate ZIP and modify manifest; validation must recompute SHA-256, parse ZIP central directory, test archive contents and verify SQLite integrity.

### P5-F05 — HIGH — CI pack validator can return success when no pack is available
**Confidence: HIGH.** validate_pack.py uses a machine-specific Windows root and exits 0 when no ZIP is found; CI runner is Ubuntu. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/SCRIPTS/validate_pack.py#L1-L20 and https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/.github/workflows/ci.yml#L7-L27.  
**Threat scenario:** pack build is absent on CI; validator emits PACK_NOT_BUILT_YET but reports success.  
**Impact:** release gate can pass without checking the resource pack.  
**Safe validation:** run CI on a clean Ubuntu runner with no ZIP; expected result must fail unless a separately named optional-pack policy explicitly allows skip.

### P5-F06 — MEDIUM — PhongGuard source is absent; anti-cheat capability cannot be assessed
**Confidence: HIGH.** PhongGuard source path is absent from audited tree; PhongGuardTests has one pure lockdown logic test.  
**Impact:** anti-cheat behavior, false-positive protections, GrimAC escalation and exemption safety are not proven by this repository sample.  
**Safe validation:** provide versioned source or an independently reviewable plugin integration contract plus staged false-positive tests. Do not infer internals from a binary name.

### P5-F07 — MEDIUM — Repository visibility and secret scan evidence do not satisfy private-repo assurance
**Confidence: HIGH for visibility; LOW for secret absence.** GitHub metadata reports PUBLIC although the brief labels repo PRIVATE. Common token-pattern indexed code searches returned zero results, but this was not a full-history secret scan. CI Gitleaks did not run because core tests failed earlier.  
**Impact:** repository contents are publicly readable; secret exposure is not ruled out.  
**Safe validation:** owner confirms intended visibility; run full-history secret scanning including logs and release artifacts, then rotate any confirmed exposed credential. This audit did not output or read secret values.

### P5-F08 — MEDIUM — Pending confirmation tokens have no TTL or capacity limit
**Confidence: HIGH.** pending is an unbounded HashMap and PendingConfirm has no creation/expiry field in the reviewed definition; consumeConfirm is single-use but does not impose expiry. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongBot/src/main/java/vn/tntd/bot/ActionRegistry.java#L24-L42 and https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongBot/src/main/java/vn/tntd/bot/ActionRegistry.java#L75-L90.  
**Impact:** stale admin requests can remain visible indefinitely and repeated requests can grow memory usage.  
**Safe validation:** generate expired and high-volume pending requests in staging; expired tokens must not execute and map size must be bounded.

## 11. Backup and release gate status

| Gate | Status | Evidence |
|---|---|---|
| Full backup covers five dedicated realms | FAIL / NOT CONFIGURED | include-worlds excludes all five new names |
| SQLite backup API used | IMPLEMENTED STATIC | PhongOps calls PhongCore backup API |
| Archive SHA generated | IMPLEMENTED STATIC | SHA-256 manifest write path exists |
| SHA recomputed and ZIP validated before marked valid | FAIL | BackupLogic only checks file + manifest existence |
| Restore drill | PARTIAL PASS | P35 pass for DB + world_hub + world only |
| Restore five realms | NOT TESTED | no evidence in P35 scope |
| CI secret scan for audit SHA | NOT RUN | core test task failed before Gitleaks step |
| CI pack validator | FALSE-GREEN RISK | absent pack exits 0 on Linux runner |

## 12. Prioritized roadmap

| Priority | Action / owner role | Dependency | Measurable acceptance criterion | Estimate |
|---|---|---|---|---|
| P0 | Change AuthMe integration to fail closed — Auth/platform owner | Owner policy for AuthMe required/optional | Missing plugin/API exception blocks protected travel/auth state; integration tests pass | M |
| P0 | Bind confirm approval to configured owner UUID — Security owner | Confirm owner UUID source | Only one configured owner identity can approve owner-sensitive actions | M |
| P0 | Add five realm worlds to backup include list — Ops owner | Canonical world registry | Backup manifest contains all five world folders; restore hashes match | M |
| P0 | Verify backup ZIP/hash/SQLite integrity — Ops owner | P5-F04 | Corrupt ZIP or mismatched manifest is rejected; restored DB integrity_check=ok | M |
| P1 | Make pack validation hermetic and fail closed — Build engineer | Pack build artifact path | Ubuntu CI fails if required ZIP missing and validates exact artifact if present | M |
| P1 | Bound confirmation requests with TTL, owner binding and audit records — Bot maintainer | Owner identity contract | Expired/replayed token rejected; pending count bounded; every action audited | M |
| P1 | Provide source/contract for PhongGuard integration — Security maintainer | Source access or vendor contract | Join/chat/command/packet test matrix including false-positive appeal | L |
| P1 | Complete full-history secret scan — Repository owner | Confirm visibility policy | Gitleaks or equivalent scan covers history/logs/releases; findings remediated and secrets rotated | M |
| P2 | Reconcile GO-LIVE gate with P35 restore evidence — Documentation owner | New full realm restore drill | One SSOT gate reflects exactly which scope has passed and which remains open | S |
| P2 | Run incident/restore drill for 10–30 player scale — Ops owner | Staging capacity | RPO/RTO, rollback and monitoring thresholds recorded | L |

## 13. Blocking owner decisions

1. Is this repository intended to be private? GitHub currently reports public visibility. No visibility setting was changed by this audit.
2. Which exact UUID is the sole owner allowed to approve AI admin actions?
3. Is AuthMe mandatory for every protected operation? If optional, what alternate authenticated identity provider is authoritative?

## 14. Scope boundary

This is P5 only. The audit did not inspect or expose local secrets, execute commands on a live server, run exploits, reset player data, change repository visibility or modify source code.