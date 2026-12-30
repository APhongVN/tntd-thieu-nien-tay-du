# TNTD — Antigravity Handover

Updated: 2026-12-30 (Asia/Ho_Chi_Minh)
Repository: https://github.com/APhongVN/tntd-thieu-nien-tay-du
Product: Thiếu Niên Tây Du
Owner identity target: `A_PhongVN`
Default branch: `main`
Current work branch: `work/p0-backup-realm-integrity-20261230`
Current work branch HEAD: `0e3b497d3ee1cc1863c84806b8147e3c5aa88ca6`
Open PR: https://github.com/APhongVN/tntd-thieu-nien-tay-du/pull/1 (DRAFT; do not merge yet)

## Important distinction: what was and was not inspected

- The user supplied a continuation brief. Its listed handover and professional-audit directory paths returned 404 on GitHub `main`.
- A root-level replacement audit set was found and read: `AUDIT_P1_CORE_KERNEL.md` through `AUDIT_P5_SECURITY_AI_OPS.md`, plus the corresponding `AUDIT_Pn_summary.json`.
- The audit set is anchored to source commit `dac1318a06e73878c2ac39ba2fc681c487388ff0`, audit time 2026-12-30 20:29 +07.
- The latest `main` HEAD at handover time is `5e9d2b64fc50cdcee4c09c6f69d43417a692d29e`; the 10 commits after the source audit commit add audit reports. No post-audit code-fix commit was observed on `main`.
- Local Windows workspace, local Git working tree, Java/Prism processes, Paper server, live worlds and production player data were NOT inspected by this session. Do not infer their current state from old documentation.
- No server/client was launched. No player/world data, production configuration, credentials, firewall, RCON or server process was touched.

## Product invariants

PaperMC 1.21.11 target; Windows local host; target scale 10–30 players; LAN and Internet; vanilla clients (no client mods required); required resource pack. The five realm world IDs specified by the owner are:

1. `world_hoa_qua_son`
2. `world_long_cung`
3. `world_dia_phu`
4. `world_thien_dinh`
5. `world_tay_thien`

Keep existing world/hub/nether/end backup entries unless a future owner-approved topology change explicitly removes them. Preserve owner/admin identity `A_PhongVN`, plugin prefix `[TNTD]`, AI prefix `[BotAdmin-TNTD]`.

## Latest audit baseline (historical, not a new score)

| Area | Score | Confidence |
|---|---:|---|
| P1 Core Kernel | 48/100 | HIGH |
| P2 Progression & Combat | 58/100 | MEDIUM-HIGH |
| P3 Economy & Items | 52/100 | HIGH |
| P4 World, NPC & Boss | 34/100 | MEDIUM |
| P5 Security & Operations | 43/100 | MEDIUM |

Do not present these as post-remediation scores.

## Work completed in this session

Working branch: `work/p0-backup-realm-integrity-20261230`.

- Updated `PROJECTS/PhongOps/src/main/resources/config.yml` to include all five dedicated realm IDs plus the four previously configured worlds.
- Updated `PROJECTS/PhongOps/src/main/java/vn/tntd/ops/BackupLogic.java` so backup validity checks the manifest format, 64-hex SHA-256, exact archive filename, declared byte length, recomputed archive digest, ZIP readability and every file entry's size/CRC.
- Updated `PROJECTS/PhongOps/src/test/java/vn/tntd/ops/BackupLogicTest.java` with coverage for world list preservation, valid archive, wrong digest/name/size, malformed manifest, non-ZIP payload and archive tampering.
- Added these handover files because the prior paths supplied by the user were not present at their specified paths on `main`.

## Verification state

- Config syntax and all nine configured world names: PASS (isolated YAML parse).
- Backup validator isolated Java 16 compile/harness: PASS for valid archive, SHA mismatch rejection, archive tampering rejection, non-ZIP rejection and hot DB exclusion.
- Full Gradle/JUnit for PhongOps: NOT VERIFIED.
- GitHub Actions PR run #13: FAILURE at `:core:test`; **42 tests completed, 12 failed**. `Test modules`, `Lint lang`, `Validate pack` and `Secret scan` were skipped. The base audit commit's matching workflow also failed at the same core stage with 42/12, so the module containing this patch has not yet been exercised by CI.
- Five-world backup/restore drill: NOT RUN.
- Runtime/client/visual QA: NOT RUN.

## Open P0 / release blockers

1. P1: reproduce and fix the 12 PhongCore failures; fix writer shutdown drain/admission race; transaction-wrap migration groups; pin supported Java/Paper/Gradle targets.
2. P3: replace escrow with durable per-leg state/receipts; correct rollback so it is not marked refunded before compensation succeeds; add crash/failure injection.
3. P4: unify world registry across bootstrap/travel/NPC/boss; remap all five boss arenas away from legacy `world`; prove travel and boss spawn on staging.
4. P5: make AuthMe integration fail closed; bind privileged AI confirmation to configured owner UUID; bound pending confirmation TTL/cap; finish five-world restore validation.
5. P5: make pack validation hermetic and fail closed on CI; complete full-history secret scan.
6. Governance: repository visibility currently reports PUBLIC; owner intent not established. Do not change visibility without owner authorization.
7. P2: select one authoritative skill input model (hotbar or mouse combo); establish client visual/performance evidence.

## Next actions

1. Resolve core CI failures before using CI as a release signal. Do not skip tests to make the workflow green.
2. Run PhongOps Gradle/JUnit in a clean checkout after core is green; inspect all test results.
3. Validate backup on disposable staging data: build archive with all five realm folders, recompute hashes, restore every realm and SQLite DB, compare contents/hashes and run SQLite integrity check.
4. Inspect current local Windows workspace and runtime state only after process/PID checks; do not launch, stop or kill any unidentified process.
5. Continue remediation on a working branch. Keep PR #1 draft until all required validations pass and canonical world IDs are confirmed.
