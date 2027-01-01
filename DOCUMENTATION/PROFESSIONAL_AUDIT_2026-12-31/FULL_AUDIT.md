# FULL PROJECT TAKEOVER AUDIT — DETAILED REPORT

**Date:** 2026-12-31 (UTC+7)  
**Remote verified main SHA:** `5e9d2b64fc50cdcee4c09c6f69d43417a692d29e` (GitHub API `commits/main` / `git ls-remote`). Local starting SHA: `dac1318a06e73878c2ac39ba2fc681c487388ff0`. `git diff --name-status` confirmed remote main added 10 prior audit artifacts only; P2/P1/P3/P4/P5 source/config/tests were identical between these SHAs before this working branch. Working branch: `work/tntd-professional-remediation-20261228`? Actual working branch: `work/tntd-professional-remediation-20261231` (local only, no push).

## 1. Scope, inventory and evidence boundaries

Workspace: `C:\Users\ASUS\Desktop\TNTD_WORKSPACE`. Root contains `SERVER_PAPER` (Paper 1.21.11-133, 35 plugin JARs), `PROJECTS` (PhongCore, Economy, Rpg, Skills, World, Ops, Bot, Craft, Boss, Npc, PhongGuardTests, TntdBackup, legacy Fabric `ThieuNienTayDu`), `DOCUMENTATION`, `RESOURCEPACKS`, `STAGING`, `BACKUPS`, `TEST_RESULTS`, `RELEASES`, `WORLDS`, `DATAPACKS`.

Prior audits fetched at exact remote main (not local old copies): `AUDIT_P1_CORE_KERNEL.md` 48, `AUDIT_P2_PROGRESSION_COMBAT.md` 58, `AUDIT_P3_ECONOMY_ITEMS_PACK.md` 52, `AUDIT_P4_WORLD_NPC_BOSS.md` 34, `AUDIT_P5_SECURITY_AI_OPS.md` 43. New baseline assessment is 27/100 (own scale in Executive Summary); this is not a copy of any old score.

**Evidence classes used:**
- **Code/config:** direct local source/config inspection; remote tree diff established source equality at baseline.
- **Test:** fresh local JDK 21 and JDK 25 Gradle 9.4.1 offline module test runs. No fresh test report is implied for remote CI; GitHub Actions run `52763136101` on main failed 12/42 core tests.
- **Client visual:** historical screenshots Dec 18–19 2026 opened as contact sheets/individual evidence; not current build proof. Live capture is BLOCKED because no current server/client process is running and process guard forbids launching duplicate/unverified client.
- **Live operational:** no Paper server start, no load test, no live trade/restore/live client test; read-only SQLite snapshot, filesystem/log inventory only.

Inventory at baseline: world folders only `world` (554 files /105.3 MB), `world_nether` (19), `world_the_end` (19); no `world_hub`/five realm folders. Plugin jars 35; `bettermodel` class major 69 (Java 25) while Paper docs require Java 21 for 1.21.11; worldedit major 69; several 61/65/60/55/52 legacy plugins load under Java 25 server log. Fresh test totals after partial fixes: 262 tests, 0 failures/errors/skips across all core and plugin modules (see `TEST_REPORT.md`).

## 2. P1 — Core kernel, build, DB and CI

- **CI failure (BLOCKER):** Remote GitHub Actions on main `5e9d2b64...` run `52763136101` failed. Prior audit evidence shows `:core:test` 42 completed, 12 failed (AiAuditLogImmutableTest, DatabaseConcurrencyTest, LedgerAppendOnlyTest, ReportRulesTest, RollbackIdempotentTest, SettingsSqlTest). Local fresh JDK21/JDK25 runs show 42/42 passing, so root cause is environment/test nondeterminism or dependency/runner difference; not fixed on remote. `.github/workflows/ci.yml` runs Ubuntu with setup-java 21 and system `gradle test --no-daemon`; no wrapper tracked.
- **DB writer shutdown race (HIGH, static):** `Database.java:698-751`: `shutdown` flips `running=false` before submitting `shutdown_drain`; writer loop exits when `running=false && queue.empty`; submit has no admission fence. Local shutdown test is green now, but interleaving remains possible; add explicit ACCEPTING/DRAINING/CLOSED state and stress test.
- **Migration atomicity (MEDIUM):** `Database.java:136-153` executes DDL and inserts version marker without an explicit encompassing transaction.
- **Database backup verification (MEDIUM):** `Database.java:162-175` `backupTo` callback null/void-style result; VACUUM INTO only; no integrity/hash result or atomic publish. Live read-only `phong.db` snapshot integrity_check is `ok`, schema_version max 4 vs source `SCHEMA_VERSION=10`; may be legacy/inactive data, do not mutate live DB directly.
- **Toolchain divergence (HIGH):** `core/build.gradle` uses Paper 1.16.5 + Java release 16; `adapter-modern` uses paper-api 1.21.11 + Java 21; core test classpath references `../../../SERVER_PAPER/libraries/...` local jars; no wrapper. `SERVER_PAPER/start.bat` pins JDK 25 path because BetterModel class major 69; Paper 1.21.11 official recommendation is Java 21 (verified via docs.papermc.io search result). JDK 25 can run this project's tests and prior latest.log says Java 25 startup Done in 46.5s, but treating Java 25 as Paper default requirement is inaccurate; distinct requirement for BetterModel/WorldEdit Java 25 bytecode applies.
- **Module contracts:** service architecture exists (ServicesManager, adapters); no exhaustive load/unload test. Keep P1 score conservative.

## 3. P2 — Progression, heroes, skills and combat

Evidence baseline source findings remain open after code/config diff:

- **Hero activation data loss (CRITICAL, `RpgService.java:612-638`):** `activateHeroFromToken` replaces `pr.ownedHeroes` with new empty list then calls `own(hero)`. Existing test only covers one hero profile duplicate. Must preserve previous heroes; multi-hero persistence test absent.
- **30-hero/120-skill catalog valid structurally:** HeroCatalog/SkillCatalog/SkillSpecs join 30 unique heroes ×4 =120 unique IDs; parameters mana 8–75, cooldown 4–48s. Not a code-completeness proof.
- **19/30 passives absent (HIGH, `PassiveService.java:51-202`):** GUI advertises all 30 in `SkillGui.java:179-212`; runtime covers 11. Exact missing IDs recorded in `FINDINGS.csv` P2-RE02.
- **Skill metadata wiring (MEDIUM):** reflectPct data lacks production consumer; taunt writes metadata but no reader; generic buff maps spec percentage to fixed effects; status shape coverage partial.
- **Progression consistency (HIGH):** runtime 15 ranks ×9 =135 steps, but `PROJECTS/PhongRpg/src/main/resources/config.yml:1-8` still ranks 9/comments 1.86M; docs 20/21 and game-design progression doc still stale 10 heroes/40 skills/click combo/9 ranks. Rank14+ hides attribute modifiers while outgoing bonus API reports positive value (`RpgService.java:226-262`). Rank 11 reward text claims Địa Phủ unlock while world config min-rank 5. Tôn Ngộ Không YAML `MIEN_PHI` price 0 conflicts runtime `HIEM` 1500; 3 weapon material mismatches. XpEngine multiplier floor turns 3×0.25 to zero; AntiAutofarmLogic dead `|| true` helper remains.
- **Combat fairness (HIGH):** `SkillService.java:415-438` PvP check needs `pvp_enabled` scoreboard tag (no writer found); WorldGuard plugin handle unused; skill safe-zone checks only world_hub while XP PvP safe-zone checks region tntd_spawn; permission check missing on some cast routes. Damage/levels are code/formula only; no live combat balance test.
- **Input/HUD (MEDIUM):** hotbar selection casts; cooldown item index ignores custom hotbar map; HUD tick every 2 ticks overwrites floating actionbar feedback; quit cleanup omits HUD maps; old click-combo contracts in tests no longer production path.
- **VFX (MEDIUM):** `VfxService.java:32-55,300-324`: docs claim ≤120 particles/2 displays; constants allow 220/3; maxPerTickPerCast getter unused; server budget consumed per emitter across viewers, so multi-viewer could exceed budget; no current client visual proof.

Recommended P2 remediation order remains: hero ownership test/fix; passive truth matrix; unified combat target/permission/safe-zone policy; rank14/15 and XP rounding; catalog/doc reconciliation; metadata/effect wiring; HUD/cooldown; VFX actual viewer budget; integration matrix.

## 4. P3 — Economy, items and resource pack

All prior escrow defects are confirmed by source revalidation at target HEAD and remain unresolved:

1. **P3-RE01 (BLOCKER):** `TradeService.java:325-345` writes OPEN escrow first, then debits A/B; per-leg debited flags not durably persisted after each success; `EconomyStore.java:94-131` startup recovery rolls back only OPEN states, not partially debited edge states. Crash windows allow inconsistent funds/items. Need durable state machine/idempotency key/receipts/atomic updates/recovery and fault-injection tests with failing wallet (not FakeWallet that always succeeds).
2. **P3-RE02 (CRITICAL):** `TradeEscrowLogic.java:50-85` release deposits sequentially without durable per-leg receipts; rollback sets `REFUNDED` before attempting deposits, clears flags regardless, returns `paidA || paidB || true` always true; caller `EconomyStore.java:345-367` proceeds to mail/removes escrow based on true. Need persist refund intent/leg receipt, mark terminal only after both refunds succeed, propagate failure, remove tautology, crash-recovery tests for 14 scenarios.
3. **P3-RE03 (HIGH):** `FaucetService.java:32-43,85-113` NPC daily sold count is in-RAM, resets on restart despite DailyCap class; `awardDailyQuest` lacks durable idempotency in service, while QuestService marks day mask before payout (`QuestService.java:222-240`, `payReward:121-132`) creating crash-lost-reward risk; direct API double-pay exploitability unverified due no caller found.
4. **P3-RE04 (HIGH):** `BackupLogic.java:25-28` shallow check; existing `BackupLogicTest.java:31-40` explicitly proves arbitrary bytes ZIP + manifest passes. Newer `TntdBackup` engine verifies copied file hashes at creation but alternate plugin has hand-rolled manifest edge (checked==0 can report valid) and is not wired to PhongOps scheduled path.
5. **P3-RE05 (PARTIAL):** `SCRIPTS/validate_pack.py` baseline hardcoded Windows path and exit 0 for missing pack; branch now makes validator portable, fail-closed, CRC/duplicate/path/JSON/mcmeta/items checks. Verified on valid 846-entry ZIP and missing path (exit 1). CI still lacks pack build artifact generation before validator; full schema reference validation not added.
6. **Pack/license:** `RESOURCEPACKS/tntd_pack` has 847 files, 0 invalid JSON; `STAGING/P27_TEST_READY/.../tntd_resourcepack.zip` 846 entries CRC valid, `pack.mcmeta` `pack_format=75`, `min_format=[75,0]`, `max_format=[75,255]`; 269 item JSONs. Asset license inventory not re-verified exhaustively; no new external assets downloaded.

## 5. P4 — Worlds, NPC, Boss and visual QA

- **World topology (HIGH, partially fixed on branch):** `RealmWorldBootstrap.FIVE_REALMS` defines 5 dedicated world names (`world_hoa_qua_son`, `world_long_cung`, `world_dia_phu`, `world_thien_dinh`, `world_tay_thien`) with environments NORMAL/NORMAL/NETHER/THE_END/NORMAL. Baseline `PhongWorld/config.yml` and `PhongBoss/config.yml` routed all to `world`. Branch updates both to dedicated names; new `RealmWorldConfigTest` green. **Runtime disk baseline:** SERVER_PAPER and P27 staging contain no five realm folders (P27 only world_hub + legacy worlds); therefore runtime remains FAIL/BLOCKED until Paper loads creates/validates worlds.
- **NPC mapping:** PhongNpc config world strings match five dedicated IDs (lines 105–149); `NpcService.java:393-396` silently falls back to first loaded world if missing, which masks errors. Fix should fail explicit/log; not changed in this partial pass.
- **NPC/Boss BetterModel:** installed BetterModel 3.9.0-SNAPSHOT-564 compiled major 69; no current runtime/model render proof. Logs show prior startup with Java25/BlueMap maps only legacy world/nether/end. Historical screenshots (Dec 18–19) not current build proof.
- **Visual audit:** See `VISUAL_QA_REPORT.md`: historical contact sheets inspected; hub visible blocky grey structures/arches/portal, overlay HUD/menu chat errors/lava texture/particle artifacts in old client frames; not sufficient to judge current GUI/UX or five realm quality. BLOCKED current capture matrix: hub, each of 5 realm worlds, NPC groups, 5 bosses, shop/auction/profile/hero/skills/tooltip/quest/progression/onboarding/pack scenarios.

## 6. P5 — Security, moderation, backup, documentation

- **Auth fail-open (CRITICAL baseline, PARTIAL branch):** `RealmService.java:92-104`, `AuthWelcomeService.java:84-96`, `PhongBotPlugin.java:645-656` originally returned true when AuthMe missing or reflection throws. Branch introduces package-local `AuthGateDecision` helpers returning false when required/provider missing/apiResult null; applied and all module tests green. No runtime AuthMe-disabled test.
- **Owner auth (HIGH):** `PhongBotPlugin.canApproveConfirm` and `executeConfirmed` check generic `phong.bot.admin` permission, not pinned owner UUID (`PhongBotPlugin.java:87-90,552-554`); ConfirmGui uses this. Any admin with permission can approve sensitive mutations (mute/kick/backup/spawn boss). Needs configured stable owner identity check; no permission change made.
- **Pending confirm TTL/cap (MEDIUM):** `ActionRegistry.java:26-35,83-94` unbounded HashMap without timestamps; abuse/memory/stale token risk; not fixed yet.
- **Backup world coverage (HIGH, PARTIAL branch):** PhongOps config line 14 originally omitted five realm IDs. Branch adds them. Backup validation remains shallow, SQLite await ignored (15s latch await without checking outcome), restore drill prior P35 only `world_hub+world`; new realistic drill NOT TESTED during this pass (no server start).
- **Secret/public repo governance:** Repository public at last verified GitHub metadata per prior audit; user brief warns public; gitleaks exists in CI but no secret audit run here; no secrets echoed. New local untracked `SCRIPTS/scan_git_secrets.py` pre-existing external script not executed/modified. `.github/workflows/ci.yml` lint_lang step passes? local `lint_lang.py` returned exit 1 (10 bold warnings), needs baseline status; do not hide CI failure.
- **Runtime config (HIGH gates):** read-only `SERVER_PAPER/server.properties` has `online-mode=false`, `white-list=false`, `enforce-whitelist=false`, `enable-rcon=false`, `max-players=50`, `view-distance=7`, `simulation-distance=5`, `allow-flight=false`, `resource-pack=` empty, `require-resource-pack=false`. AuthMe `ForceSingleSession=true` present. These are NO-GO for public internet until owner policy/auth/whitelist/pack distribution reviewed. No network/RCON/firewall changes performed.
- **PhongGuard source absence:** anti-cheat behavior cannot be fully audited; only `PhongGuard-2.0.0.jar` and `PhongGuardTests` test source one file; prior finding remains. GrimAC 2.3.75 installed; no live anti-cheat test.

## 7. Remediation action plan (dependency-aware)

| Priority | Task | Acceptance criteria | Dependency | Size |
|---:|---|---|---|:---:|
|0|Diagnose/fix remote CI 12 failures|Clean GitHub Actions on main/pull_request runs 42/42 core plus all modules, 0 skipped hidden; wrapper/deps reproducible|Owner target decision on JDK/Paper; code fixes|L|
|1|Trade escrow state machine and rollback|14 fault scenarios (debit fail, crash between legs, refund fail, retry, concurrency, restart) with failing wallet; Δ supply=0 and recovery deterministic|P1 DB API/transaction availability|L|
|2|Auth fail-closed + owner pinned approval + pending TTL/cap|Runtime test for missing/broken AuthMe; non-owner admin cannot approve; map capped 64 TTL 5min; audit log|Local auth helper already partial; owner UUID config|M|
|3|World topology runtime validation|Create/validate all five dedicated worlds and hub after backup/staging; boss/NPC/travel config targets valid worlds; fail-log if missing; no silent fallback|Backup + owner-approved staging start|L|
|4|Backup validation and restore drill|`BackupLogic.isBackupValid` parses ZIP/CRC, manifest hash, required worlds/DB; restore drill restores hub+5 realms+DB+plugins into isolated staging and reports PASS|World topology, DB snapshot|L|
|5|Hero ownership/passives/rank14/skills catalog P2 fixes|Preserve ownedHeroes+test; 30/30 UI truth; unified target/permission/safe-zone; rank14+ consistent; YAML/docs SSOT|P2 code ownership|L|
|6|Gameplay/social/idempotency fixes|Durable NPC cap, atomic quest claim/payout, market/craft rollback fault tests|P3 DB transaction|L|
|7|VFX/HUD/input/performance evidence|Multi-viewer budget test, custom bind cooldown mapping, HUD cleanup, live MSPT/TPS 1–30 player staging|World runtime + client test|M|
|8|Client visual QA current HEAD|Capture hub+5 realms+NPC/boss+GUIs+pack at exact build SHA; verify tooltip/Vietnamese/readability/theme|World runtime+pack+Rcon? no, no RCON; controlled client|M|
|9|Security/deployment gate|Online-mode/whitelist/AuthMe/owner policy reviewed; pack URL/SHA on LAN; no open RCON; docs updated|Owner approval|M|

## 8. Blocking owner decisions

1. Canonical runtime: Java 21 or 25? Paper 1.21.11 officially says Java 21; installed BetterModel/WorldEdit class v69 require Java25. Keep start.bat pin if tested, but document deviation.
2. Confirm AuthMe/mandatory auth for LAN/Internet; choose online-mode/whitelist policy; do not infer owner UUID; owner must supply/pin stable owner identity.
3. Approve actual staging world-generation/restore operation before any production world or DB change; five realm folders are missing and DB schema version mismatch must be validated on copy.
4. Approve economy escrow semantics and whether full transactional redesign is in scope now; source fix remains open.
5. Approve five-world map content/target world names after backup; branch config change is not runtime migration.

## 9. Conclusion

This pass executed Phase 0–4 discovery, source-research, evidence-based re-audit, safe backup, fresh local tests, historical visual review, and limited low-risk branch fixes for auth fail-closed/config topology/pack validator. It did **not** achieve release readiness: multiple P0/P1 data/economy/security/world/visual blockers require follow-up implementation, runtime staging, restore drill and current-build client QA. **Release gate remains NO-GO.**
