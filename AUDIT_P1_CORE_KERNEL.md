# AUDIT P1 — CORE KERNEL & PLATFORM

**Audit time:** 2026-12-30 (UTC+7)  
**Repository:** APhongVN/tntd-thieu-nien-tay-du  
**Branch / audit commit:** main / dac1318a06e73878c2ac39ba2fc681c487388ff0  
**GitHub access:** verified; repo visibility reported by GitHub is PUBLIC, not PRIVATE as stated in the brief.  
**P1 score:** **48/100** · **Confidence:** **HIGH**

## 1. Executive verdict

PhongCore has a recognizable platform foundation: service interfaces are registered through Bukkit ServicesManager; PlatformAdapter separates server-version behavior; SQLite uses WAL and a dedicated writer thread; schema migrations are versioned; shared menu and text/layout utilities exist. These are substantive implementations, not merely documentation claims.

The audit commit is nevertheless **not release-ready**. Two GitHub Actions runs attached to this exact SHA failed. The core compile step completed, but the core test task reports **42 tests completed and 12 failed**. Failures include write-contention/lost-update tests, dirty-flag ordering, writer shutdown-drain, ledger immutability/refund, rollback idempotency and settings SQL. The matching workflow evidence outweighs older green status statements.

The highest risk is persistence concurrency and shutdown. A specific interleaving can stop the writer before the shutdown drain task is queued, and submissions are not visibly fenced once shutdown begins. Reproducibility is also weak: the core module targets Paper API 1.16.5 / Java 16 while the modern adapter targets Paper 1.21.11 / Java 21; scripts depend on local Windows paths and libraries; no Gradle wrapper is tracked.

## 2. Scope and sampling record

- Full Git tree inventory at audit SHA: **2,977 tree entries**, **2,670 blobs**, GitHub reported the tree as not truncated.
- P1-prefix inventory: **100 blob files** across PhongCore, PhongGuardTests and the two owned documentation groups. Shared API call-sites and build scripts were sampled separately where needed.
- Deep review: **14 primary artifacts** (core lifecycle, database, menu and screen abstractions, API/build files, tests, CI and build/deploy scripts, architecture/status documentation).
- Binary assets, jars and old logs were not opened sequentially. The matching GitHub Actions job logs were examined separately.
- No local checkout, no runtime server access, no code edits and no destructive tests.

## 3. Module/API map and request path

**Enable path:** PhongCore loads the platform adapter, configures TextStyle, constructs Database, creates Message/Economy/Sidebar/Admin/Menu services, registers eight service interfaces, registers core listeners and starts the combat HUD task. The sequence is visible in https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/PhongCore.java#L92-L125.

**Persistence path:** module service calls reach Database; writes enter a BlockingQueue serviced by the PhongCore-DB-Writer thread; the connection is configured for WAL, synchronous=NORMAL, foreign keys and a 5-second busy timeout. SCHEMA_VERSION is 10. Migration definitions are applied in order and each version marker is inserted after its SQL statements. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/Database.java#L35-L90 and https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/Database.java#L136-L160.

**GUI path:** MenuService creates a holder-backed inventory; click handling cancels vanilla movement and dispatches only callbacks for the top inventory. Drag, inventory transfer and pickup are also blocked for menus owned by the service. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/MenuServiceImpl.java#L97-L145. BaseScreen provides common sizing/border/navigation and a UUID-based click debounce. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/gui/BaseScreen.java#L25-L75 and https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/gui/BaseScreen.java#L165-L181.

**Disable path:** PhongCore removes player sidebar state, calls Database.shutdown(), then unregisters services. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/PhongCore.java#L205-L220. This ordering should be coordinated with consumers stopping new requests before the writer is closed.

## 4. Ten-criterion scorecard

| # | Criterion | Score | Verdict | Primary evidence | Main risk |
|---|---|---:|---|---|---|
| 1 | Module boundaries, dependency direction, API compatibility | 6/10 | Partial | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/PhongCore.java#L92-L125; https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongCore/core/build.gradle#L1-L19 | Service contracts exist, but target API/toolchains diverge. |
| 2 | Lifecycle, registration, reload/disable and containment | 5/10 | Needs work | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/PhongCore.java#L205-L220; https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/Database.java#L698-L751 | Shutdown and late submission race. |
| 3 | DB schema, migrations and atomicity | 4/10 | Partial | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/Database.java#L35-L90; https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/Database.java#L136-L180 | Migration groups lack an encompassing transaction. |
| 4 | Concurrency and thread correctness | 3/10 | Failing evidence | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/Database.java#L698-L790; https://github.com/APhongVN/tntd-thieu-nien-tay-du/actions/runs/52735010113 | Commit-matched contention and shutdown tests fail. |
| 5 | Persistence failures and backup integration | 4/10 | Partial | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/Database.java#L162-L180 | Backup callback is not itself proof of valid artifact. |
| 6 | Shared GUI/event/click safety | 8/10 | Strong static evidence | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/MenuServiceImpl.java#L97-L145 | No client interaction proof tied to this SHA. |
| 7 | Text/item/component abstraction | 7/10 | Good static evidence | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/gui/BaseScreen.java#L25-L75 | Not every module serializer deeply inspected. |
| 8 | Command/event/service contracts and validation | 6/10 | Partial | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/PhongCore.java#L118-L125 | Cross-module invalid lifecycle/permission contracts not fully tested. |
| 9 | Test quality and failure-path coverage | 2/10 | Failing | https://github.com/APhongVN/tntd-thieu-nien-tay-du/actions/runs/52735010113; https://github.com/APhongVN/tntd-thieu-nien-tay-du/actions/runs/52734881199 | 12 of 42 core tests fail on the audit commit. |
| 10 | Reproducible build/deploy/rollback/checksum | 3/10 | Weak | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/.github/workflows/ci.yml#L1-L30; https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/SCRIPTS/build_and_deploy.ps1#L12-L70 | No wrapper; hard-coded local paths and dependencies. |

**P1 total: 48/100.**

## 5. Finding register

### P1-F01 — BLOCKER — Core CI has 12 failing tests on the audit commit
**Confidence: HIGH.** The two workflow runs are attached to the audited SHA. The job output says 42 tests completed and 12 failed; the task fails at :core:test. The named failures include DatabaseConcurrencyTest cases for no-lost-update, dirty-flag ordering, contention and shutdown drain; LedgerAppendOnlyTest; RollbackIdempotentTest; ReportRulesTest; and SettingsSqlTest. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/actions/runs/52735010113 and https://github.com/APhongVN/tntd-thieu-nien-tay-du/actions/runs/52734881199.  
**Impact:** core persistence/ledger invariants cannot be treated as verified; subsequent module CI is not reached.  
**Validation:** rerun the exact SHA in a clean CI environment; do not skip or suppress tests; require all tests green and retain the job log.

### P1-F02 — HIGH — Writer shutdown has a drain race
**Confidence: HIGH.** Database.shutdown() changes the running flag before queueing its drain/close task, while writerLoop exits when running is false and the queue is empty. The writer can observe false+empty and exit before the drain task is submitted. There is also no visible admission fence that rejects writes after shutdown has started. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/Database.java#L698-L751. The matching shutdown-drain test also fails in CI.  
**Impact:** pending writes may remain unprocessed during disable/reload; late requests may be stranded.  
**Validation:** stress concurrent submit/shutdown, assert every accepted Future completes, pending writes reach zero, late submissions fail deterministically and the connection closes once. Use explicit ACCEPTING → DRAINING → CLOSED states.

### P1-F03 — HIGH — Build toolchain is machine-specific and version targets diverge
**Confidence: HIGH.** Core build declares Paper API 1.16.5 and Java release 16; adapter-modern declares Paper API 1.21.11 and Java release 21. Core tests reference sqlite-jdbc and slf4j from SERVER_PAPER local libraries. CI invokes gradle directly and no Gradle wrapper is tracked. Deployment scripts embed a Windows workspace and Gradle distribution path. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongCore/core/build.gradle#L1-L19, https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongCore/adapter-modern/build.gradle#L1-L16, https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/.github/workflows/ci.yml#L1-L30, https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/SCRIPTS/build_and_deploy.ps1#L12-L70.  
**Impact:** clean builds may differ by machine; API compatibility and supported runtime are ambiguous.  
**Validation:** use a committed wrapper and declared Maven dependencies; build clean checkouts on Windows/Linux and compare artifact hashes.

### P1-F04 — MEDIUM — Migration groups are not transaction-wrapped
**Confidence: HIGH.** migrate() executes each migration statement and writes its schema marker, but there is no encompassing transaction around a multi-statement version group. Some statements use IF NOT EXISTS, which helps retry but is not equivalent to atomic migration. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/Database.java#L136-L160.  
**Impact:** a crash between DDL statements can leave partially applied version state.  
**Validation:** inject failure between statements, restart and verify either the previous complete schema or the next complete schema is reached idempotently.

### P1-F05 — MEDIUM — Database backup API does not return a verified artifact result
**Confidence: MEDIUM.** backupTo() deletes an existing target and runs VACUUM INTO; failures are logged, but the callback is not a success result and the method does not itself verify integrity/hash or atomically publish the completed file. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/Database.java#L162-L180.  
**Impact:** callers must not equate callback completion or file existence with a verified backup.  
**Validation:** inject disk-full and permission failures; expose explicit success/failure, verify PRAGMA integrity_check and hash before publishing.

## 6. Proven strengths

1. Eight platform service interfaces are explicitly registered through ServicesManager.
2. SQLite WAL, foreign key enforcement, busy timeout, schema versioning and a dedicated writer thread are implemented.
3. MenuService cancels ordinary clicks, drag, hopper transfer and pickup for its owned inventories.
4. BaseScreen centralizes layout conventions, navigation and click debounce.
5. Test classes exist for concurrency, ledger and rollback invariants; the current issue is that the audited commit does not pass them.

## 7. Claims contradicted or not proven

- MASTER_PROJECT_STATUS still claims PhongCore schema v4, while source at the audited SHA declares schema v10. The same status area refers to 10 heroes/40 skills while P2 code has moved to 30/120. Treat that status text as stale: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/DOCUMENTATION/00_PROJECT_CONTROL/MASTER_PROJECT_STATUS.md#L1-L24.
- No root README is present in the audited tree.
- CI does not prove all plugins build/test because the core task fails before the module loop.
- Release JAR bytes and running server deployment state were not checked in P1.
- Live reload behavior across all plugin consumers was not tested.

## 8. Remediation roadmap

| Horizon | Action / owner role | Dependency | Acceptance test | Estimate |
|---|---|---|---|---|
| 0–7 days | Fix the 12 failing core tests — Core maintainer | Reproduce on exact SHA | 42/42 baseline tests plus regression suite pass in clean CI | L |
| 0–7 days | Add writer admission/drain state machine — Core maintainer | P1-F02 | 10,000 concurrent enqueue/disable cycles, no stranded write | M |
| 0–7 days | Make migrations atomic and inject failures — DB owner | Schema v10 | Crash between statements leaves no partial migration | M |
| 1–4 weeks | Pin Java/Paper/Gradle; commit wrapper — Build engineer | Owner target decision | Windows/Linux clean build with matching JAR SHA | L |
| 1–4 weeks | Return verified backup outcome — DB/Ops owner | DB API | Integrity/hash verified before artifact is marked complete | M |
| Later | Contract tests for service consumers and disable order — Platform architect | API freeze | Randomized enable/disable order has no service/listener/task leaks | L |

## 9. Blocking owner decisions

1. Which production toolchain is canonical: Java 21 or Java 25? Build scripts and release targets need one answer.
2. Is Paper 1.16.5 an actual supported target, or is legacy support limited to the legacy adapter? Core and modern adapter currently advertise different targets.

## 10. Scope boundary

This score is P1 only. It does not score RPG balance, economy, world/NPC quality or security governance. No source was changed.