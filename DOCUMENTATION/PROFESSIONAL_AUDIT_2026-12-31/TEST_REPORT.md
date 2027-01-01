# TEST REPORT — 2026-12-31

## Environment

- Windows PowerShell; workspace `C:\Users\ASUS\Desktop\TNTD_WORKSPACE`.
- Installed JDKs: `C:\Program Files\Java\jdk-21.0.11`, `jdk-21.0.12`, `jdk-25.0.4`.
- Gradle `C:\Gradle\gradle-9.5.1` is incomplete for launch (`kotlin-compiler-embeddable` missing JAR in distribution); cached Gradle `9.4.1` at `C:\Users\ASUS\.gradle\wrapper\dists\gradle-9.4.1-bin\...\bin\gradle.bat` ran successfully offline.
- No Gradle wrapper in most plugin roots; no `gradle` on PATH. This caused baseline attempt failure and confirms P1-F03 reproducibility finding.
- No live Paper server start performed; no Java/Prism/Minecraft process or port 25565 listener active during test; process guard respected.

## Remote CI evidence (NOT local rerun)

- GitHub Actions `TNTD CI` run `52763136101` on main SHA `5e9d2b64fc50cdcee4c09c6f69d43417a692d29e` (created 2026-12-30T13:47:56Z) conclusion **failure**. Earlier matching audit run `52735010113` failure. Report evidence: `:core:test` 42 completed, 12 failed; subsequent module loop not reached. Exact failure reason must be diagnosed from remote job logs; local passes do not erase remote failure.
- `.github/workflows/ci.yml` uses `ubuntu-latest`, Temurin Java 21, `gradle test --no-daemon` per module, `python3 SCRIPTS/lint_lang.py`, `python3 SCRIPTS/validate_pack.py`, gitleaks. Local baseline `lint_lang.py` exit 1 due 10 bold warnings.

## Baseline local tests (BEFORE partial fixes)

Commands: `gradle.bat test --no-daemon --offline --console=plain` in each module with `JAVA_HOME=C:\Program Files\Java\jdk-21.0.11` (also all modules with JDK 25). Result logs in brain scratch `gradle_core_baseline.log`, `jdk25_matrix.log`.

| Module | Tests | Fail | Error | Skip | JDK21 | JDK25 |
|---|---:|---:|---:|---:|---|---|
| PhongCore/core | 42 | 0 | 0 | 0 | PASS | PASS |
| PhongCore/core-api | 35 | 0 | 0 | 0 | PASS | PASS |
| PhongEconomy | 34 | 0 | 0 | 0 | PASS | PASS |
| PhongRpg | 29 | 0 | 0 | 0 | PASS | PASS |
| PhongSkills | 23 | 0 | 0 | 0 | PASS | PASS |
| PhongWorld | 23 | 0 | 0 | 0 | PASS | PASS |
| PhongOps | 12 | 0 | 0 | 0 | PASS | PASS |
| PhongBot | 34 | 0 | 0 | 0 | PASS | PASS |
| PhongCraft | 17 | 0 | 0 | 0 | PASS | PASS |
| PhongBoss | 12 | 0 | 0 | 0 | PASS | PASS |
| **Total** | **261** | **0** | **0** | **0** | **PASS** | **PASS** |

Baseline had no `RealmWorldConfigTest`; total 261. Note remote CI reports 12 core failures where local is 42/42: flagged as unresolved nondeterminism/environment discrepancy.

## Post-partial-fix local tests (JDK 21, Gradle 9.4.1 offline)

Applied low-risk changes (see Executive Summary): pack validator; world/boss/ops config topology; fail-closed auth helpers. Rerun all modules after fixing helper package linkage (first attempt World/Bot compile failed because new core-api helper not in stale `PhongCore/build/libs/PhongCore-2.0.0.jar`; replaced with package-local helper classes and verified green).

| Module | Tests | Fail | Error | Skip | Result |
|---|---:|---:|---:|---:|---|
| PhongCore/core | 42 | 0 | 0 | 0 | PASS |
| PhongCore/core-api | 35 | 0 | 0 | 0 | PASS |
| PhongEconomy | 34 | 0 | 0 | 0 | PASS |
| PhongRpg | 29 | 0 | 0 | 0 | PASS |
| PhongSkills | 23 | 0 | 0 | 0 | PASS |
| PhongWorld | **24** | 0 | 0 | 0 | PASS (new `RealmWorldConfigTest`) |
| PhongOps | 12 | 0 | 0 | 0 | PASS |
| PhongBot | 34 | 0 | 0 | 0 | PASS |
| PhongCraft | 17 | 0 | 0 | 0 | PASS |
| PhongBoss | 12 | 0 | 0 | 0 | PASS |
| **Total** | **262** | **0** | **0** | **0** | **PASS** |

Test caveats: unit tests are largely pure logic/static checks; green suite does not prove escrow crash safety, auth-disabled runtime, world creation, live Paper loading, GUI behavior, BetterModel visuals, or multi-player TPS. `PhongCore` fresh JDK25 baseline was also 42/42; post-fix tests only rerun on JDK21.

## Pack validation commands and results

1. Original script at baseline (`validate_pack.py` hardcoded Windows root):
   - Succeeded when P27 ZIP exists (846 entries), exit 0.
   - Source bug: returns exit 0 with `PACK_NOT_BUILT_YET` when ZIP absent; would fail on Linux CI root mismatch.
2. Updated script on working branch (`python SCRIPTS/validate_pack.py`):
   - Valid P27/P27 fallback: `PASS validate_pack: 846 entries, pack_format 75, namespace tntd, 0 vanilla override`, exit 0.
   - Missing path: `FAIL validate_pack: ['missing pack zip: Z:\\does-not-exist.zip']`, exit 1.
   - Performs ZIP CRC `testzip`, duplicate entry, path traversal, JSON decode, pack.mcmeta format/min/max, namespace tntd, item definition checks.
3. Source JSON audit: 847 files, 269 item JSONs, 0 invalid JSON.
4. No new asset licenses/assets downloaded; existing 35 plugin JARs hashes/versions recorded in compatibility matrix.

## JUnit/regression quality gaps

Existing tests miss: multi-hero activation, 19 passive implementations, rank14/15 modifier integration, cross-plugin safe-zone/permission, world creation at runtime, backup hash/ZIP failure with failing wallet, auth dependency absent runtime, owner UUID authorization, pending confirm TTL/cap, multi-viewer VFX budget, GUI tooltip current client. These are in `FINDINGS.csv` and remediation plan.
