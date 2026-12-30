# PROMPT1_AUDIT_AND_FIX_REPORT.md — TNTD Prompt 1 (2026-12-19)

Scope: audit of `TNTD_WORKSPACE` + `PROJECTS/ThieuNienTayDu` (branch `release/v1.0.0-stabilization`,
HEAD `3fcd00d`, dirty working tree preserved) and a bounded set of direct fixes.
Nothing was installed into any real instance/allowed world/candidate. Every test ran on
scratch/build dirs only. Candidate staged separately (see §I).

## A. Snapshot verified at start (2026-12-19 00:05 +07:00)

| Item | Verified value |
|---|---|
| Processes | 1 java = Gradle 9.4.0 daemon (PID 25392), 0 Minecraft/Prism |
| git | `release/v1.0.0-stabilization` @ `3fcd00d`; 47 M / 5 D / 44 ?? (working work — not junk, preserved) |
| Java source | 110 main `.java`, 21 `src/test` `.java`, 101 files in `verify/` (counted, matches prompt) |
| Primary TNTD JAR | `mods/ThieuNienTayDu-1.0.0.jar` SHA `38A6EAE4…A661` (untouched) |
| TntdBackup | `mods/TntdBackup-1.0.0.jar` SHA `8E494DF3…DCE39` (untouched) |
| A4 candidate | `STAGING/…visual-quality-a4-rc1.jar` 816,033 B SHA `442752A9…1048D2` — hash matches its report |
| QA profile | `TNTD_VISUAL_A4_QA_20261218` mods = fabric-api + TNTD(a4-rc1), untouched |
| Original world | `saves/TNTD_RADMIN_WORLD` 63 files, untouched |
| User env var | `TNTD_WORLD_BAKE=tam_gioi_slice` IS set at User scope (owner action required; cleared only in child processes) |

Document trust order used: **source > runtime logs > A4 STATE_SAVED (2026-12-18 23:43) >
VISUAL_HUB_A4 handover > P13 final report > `AI_HANDOVER/00_MASTER_BRAIN.md` (2026-12-03, oldest;
assumed stale and NOT used as truth) > `NEXT_ACTION.md` (last touched 2026-12-17, stale on the A4 phase).**

## B. Read

- `DOCUMENTATION/EXECUTION_CONTROL/*` (8 files), `DOCUMENTATION/VISUAL_HUB_A4_PROMPT1_HANDOVER.md`,
  `TEST_RESULTS/VISUAL_QUALITY_A4/STATE_SAVED_20261218-2343.md`, `DOCUMENTATION/CHANGELOG.md`
- `AI_HANDOVER/00..18` (indexed; 00 dated 2026-12-03 — older than source, treated as stale)
- Source (full files unless noted): `TayDuMod`, `ModEvents`, `TntdNet`, `VanillaMenu`, `VanillaTradeGui`,
  `MarketGuis`, `RpgGuis(1–240, 860–1080)`, `SkillEngine(1–100, 140–300, 520–610, 1195–1260)`,
  `Skill`, `UltimateEngine`, `PassiveEngine(100–220)`, `WukongUltimateVfx`, `DataManager`, `ModData`,
  `TntdPaths`, `AtomicJsonFile`, `ItemStackJson`, `ModCommands(commands scan + rtp/give/hero/rtp)`,
  `HeroCommands`, `RaceCommands`, `PvpToggleCommand`, `MarketCommands`, `TutorialManager`,
  `QuestManager(60–260)`, `ActionBarManager`, `HealthBarUi/Manager`, `ScoreboardManager`, `PvPManager`,
  `NpcManager(reconcile/spawn)`, `KiepNanEngine(save/load/abandon)`, `HomeWarpManager`,
  `DailyRewardManager`, `CombatLogoutPolicy`/`SkillCooldownStore`/`HeartHudPack*`/`PersonalChestStore` (new),
  `WorldBaker/maybeBake`, `RealmInteriorBaker.readManifestAnchors`, `build.gradle`, `fabric.mod.json`,
  `gametest/*` (4 of 5 read), `src/test/**` (all 21), `verify/PermissionAuditTest`, `verify/QuestHookWiringTest`
- Runtime evidence (read only): `client_qa/client_latest.log`, `client_qa/crash_panda_antiexploit.txt`,
  `TEST_RESULTS/VISUAL_QUALITY_A4/*.txt`, primary `logs/latest.log` (2026-12-14), Gradle test XMLs
- Mods: enumerated primary `mods/` (80 files), QA profile `mods/` (2 files), `STAGING/`, `RELEASES/` with SHA-256
- API verification: `javap` against the real yarn 1.21.11 merged jar and `minecraft-1.21.11-client.jar`
  (sprite list, `openHandledScreen` bytecode, `onClickSlot` syncId check, `ResourcePackSendS2CPacket`
  ctor + `MAX_HASH_LENGTH=40`, `getParsedResourcePackUrl` http/https acceptance, `PackVersion.Format`
  fields `pack_format/min_format/max_format`, `SimpleInventory.addListener`, `ServerPlayerEntity.teleport`)

## C. Web research (used to constrain decisions)

| Topic | Source (date) | Finding | Decision |
|---|---|---|---|
| SGui versions | `https://maven.nucleoid.xyz/eu/pb4/sgui/maven-metadata.xml` (fetched 2026-12-19) | The bundled SGui was **1.6.0+1.21** (targets MC 1.21, not 1.21.11); the metadata lists **`1.12.0+1.21.11`** (newest 1.21.11 build) and latest `2.3.0+26.4` | Bumped include to `1.12.0+1.21.11` (exact MC match; POM fetched HTTP 200) |
| Loom `include` | `https://wiki.fabricmc.net/documentation:fabric_loom` (page updated 2026-05-16) | `include` = jar-in-jar (`META-INF/jars`) | Kept `include(...)`; verified entry `META-INF/jars/sgui-1.12.0+1.21.11.jar` in built JAR |
| Progressive disclosure | Nielsen, J. (2006-12-03) nngroup.com/articles/progressive-disclosure | Show only primary options first; defer advanced; one step at a time | Basis for restoring tutorial step-0 welcome instead of dumping all steps |
| NX reference | workspace grep for `\bNX\b` / `server NX` → 0 matches | **NOT DETERMINED** which "NX" server the owner means | Recorded as unresolved; did not pretend to have inspected it |

## D. Architecture + flows verified (source-true)

- Entry: `TayDuMod.onInitialize` → `AuthBootstrap`, `Scheduler`, commands (`ModCommands`, `RpgCommands`,
  `HeroCommands`, `PvpToggleCommand`, `RaceCommands`), `ModEvents.register`.
- `ModEvents.onServerStarting` registers server-context events (tick, join, disconnect, damage, death,
  respawn) and `TntdNet.registerServer`.
- First tick (`onServerTick` lazy init) inits managers with per-world paths (`TntdPaths.init` →
  `saveDir/tntd_data`), `ClanManager`, `TransactionJournal`, `DataManager.reloadPath`, plus now
  `SkillCooldownStore.init`, `CombatLogoutPolicy.init`, `HeartHudPackService.start`, `PersonalChestStore.init`.
- Join: `TntdNet` Hello/Cd → `ModEvents.JOIN` (story_arrive → skill-kit recovery → `onPlayerJoin` →
  DailyQuest join → TransactionRecovery). `onPlayerJoin`: rank prefix, `updateStats`, **now**
  `CombatLogoutPolicy.applyOnJoin`, `restoreCooldowns`, `HeartHudPackService.applyForJoin`, hero item, pet,
  `TutorialManager.resumeOnJoin`, quest push, bossbar sync.
- Disconnect: GUI close, `SkillEngine.onDisconnect` (now persists cooldown), `PassiveEngine`,
  `SkillKitManager`, `UltimateEngine.cleanupPlayer`, `CombatLogoutPolicy.onDisconnect`, cooldown flush,
  ephemeral cleanup, KiepNan abandon, rtp cooldown cleanup.
- Persistence: `tntd_data/data_<dimension>.json` (atomic), `tntd_tutorial.json`, `tntd_npcconfig.json`,
  `tntd_quests.json`, `tntd_daily.json`, `tntd_dailyquest.json`, `tntd_npcquest.json`, `tntd_shop.json`,
  `tntd_auction.json`, `tntd_clans.json`, `tntd_pvp.json`, `kiep_nan_progress.json`, `bake_manifest.json`
## E. Defect / security backlog (root cause → impact → status)

| ID | Sev | Defect | Root cause | Impact | Status |
|---|---|---|---|---|---|
| P0-1 | P0 | `VanillaMenu` never installed its handler; hand-made `OpenScreenS2CPacket` reused `playerScreenHandler.syncId` | vanilla `onClickSlot` compares click syncId to `currentScreenHandler.syncId` (bytecode-verified) → clicks hit the player inventory; listeners never fired | ALL migrated vanilla GUIs (hero select, /shop, tutorial, quests, daily) dead for clicks | **FIXED** — `openHandledScreen(SimpleNamedScreenHandlerFactory)` + click cancel + rate limit + onClosed. contract test. `CLIENT-RUNTIME: NOT-TESTED` |
| P0-2 | P0/P1 | `/lp` personal chest stored only in a static `HashMap` | no persistence | items vanish every restart | **FIXED** — `PersonalChestStore` (atomic JSON, full components). contract test. `CLIENT: NOT-TESTED` |
| P1-1 | P1 | Skill cooldowns deleted on disconnect (`CD.remove`), not persisted | relog cancels ults/heals | cooldown-bypass exploit | **FIXED** — `SkillCooldownStore` + restore on join + flush. 4 tests |
| P1-2 | P1 | No health-on-join (only `AFTER_RESPAWN`) | missing hook | requirement B unmet | **FIXED** — `CombatLogoutPolicy.applyOnJoin` after `updateStats` |
| P1-3 | P1 | Combat-logout = free heal once join-heal lands | naive heal | PvP/boss evade | **FIXED** — persisted damage tag (survives restart/crash), clamp + debuff, cleared on respawn, admin bypass by permission level 2 + audit log |
| P1-4 | P1 | Starter quest + hub sign say `/chonnghe`; only `/chontoc` existed | rename drift | newbie dead-end | **FIXED** — `/chonnghe` alias |
| P1-5 | P1 | Newbie never saw tutorial step 0 (welcome + clickable button) | join jumped to step 1 | first instruction lost | **FIXED** — `TutorialManager.resumeOnJoin` |
| P1-6 | P1 | Tutorial tips point at non-existent/admin-only commands | text drift | confusion | **FIXED** → `/quest`,`/dailyquest`,`/ah`,`/tythi` |
| P1-7 | P1 | `/hero reset` open to every player (wipes all XP, dodges $2,500 fee) | missing `.requires` | progression/economy exploit | **FIXED** — admin-only |
| P1-8 | P1 | `/rtp` used `setPosition` (client snaps back) + no cooldown | wrong API | broken feature/spam | **FIXED** — `teleport(...)` + 15s per-player cooldown |
| P1-9 | P0 data | several config saves use non-atomic `FileWriter` (Tutorial/Quest/NPCConfig/BossConfig/KiepNan/Treasure) | shared atomic writer not applied everywhere | crash mid-write can truncate | **NOT FIXED this pass** (documented) |
| P2-1 | P2 | P13 reconcile logged "legacy NPC left untouched" every tick | log in per-tick loop | log flood | **FIXED** — log once per state change |
| P2-2 | P2 | ActionBar only ticked overworld | `tick(server.getOverworld())` | no HP readout in realms (critical once hearts hidden) | **FIXED** — `tick(server)` + absorption |
| P2-4 | P2 | SGui bundled `1.6.0+1.21` on MC 1.21.11 | version mismatch | matches reported `NoSuchMethodError` | **FIXED** — `1.12.0+1.21.11`; **runtime NOT-TESTED** |
| OBS-1 | P2 | `TNTD_WORLD_BAKE=tam_gioi_slice` at User scope | leftover env | any owner launch bakes + stops server | **OWNER ACTION** — clear the User var |
| OBS-2 | ext | `panda-anti-exploit-2.1.1_1.21.11.jar` crashes client on block use (`UseBlock.java:26`) | mod bug (crash report verified) | crash | **NOT TNTD** — keep out of candidates |
| OBS-3 | UNK | reported `sgui NoSuchMethodError` not present in A4 client log | no repro in record | cannot attribute | **UNKNOWN** — re-check on client after version bump |

## F. Newbie / combat / economy conflicts (design)

- First 60 s now: welcome panel (step 0) with clickable `[MỞ ĐÀI THIÊN MỆNH]` → `/chontuong` → pick →
  auto step 2 (`/skill`) → step 3 economy (`/quest`,`/dailyquest`,`/shop`,`/ah`,`/daily`) → step 4 PvP
  (`/pvp`,`/tythi`). Still noisy: join also pushes quest meta, scoreboard, actionbar (4-tick), tips (3-min) —
  P2 message pile-up remains.
- Economy: `/hero` re-roll costs $2,500; `/hero reset` admin-only now. MoneyLedger/Auction/Shop remain
  server-authoritative (idempotent receipts).
- Combat: skills do NOT deduct mana (only Race abilities do) — registered as P2 design gap (mana bar exists).
- Heart HUD: after req C, vanilla hearts hidden for normal players; ActionBar is the sole HP indicator and now
  shows HP/max, bar, absorption, MP, rage, in every dimension.

## G. Map / VFX / mod cleanliness

- Map: A4 block-level evidence re-read (one hub layer, arena/market elevation, no floating); not re-baked.
  No client run this pass → **IN-GAME-VISUAL: NOT-TESTED** for new changes.
- VFX: Wukong pilot source unchanged; **CLIENT: NOT-TESTED**.
- Mods: primary `mods/` 80 files, QA profile 2 files — unchanged. `STAGING/` gained one candidate (§I).
  Primary has odd/unknown entries (`loader-0.19.2 (1).jar`, `pingview`, `txfastload`, `tickshield`,
  `PhongAntiLog`, `PhongCheckProfiles`, `authme-fabric`, `panda-*`, `noob-guard…disabled`) — untouched,
  flagged for an owner mod-clean audit (out of scope for this source change).

## H. Changes made (files + rollback)

| File | Change |
|---|---|
| `gui/VanillaMenu.java` | **P0-1** `open()` on `openHandledScreen(SimpleNamedScreenHandlerFactory)`; `onSlotClick` consume+rate-limit; `onClosed` cleanup |
| `systems/PersonalChestStore.java` (new) | **P0-2** atomic JSON persistence for `/lp` 36 slots |
| `gui/RpgGuis.java` | `/lp` uses `PersonalChestStore` + listener; removed RAM-only map |
| `skills/SkillCooldownStore.java` (new) | **P1-1** persistent cooldowns |
| `skills/SkillEngine.java` | cooldown persist/mirror/restore; `ConcurrentHashMap` |
| `systems/CombatLogoutPolicy.java` (new) | **P1-2/P1-3** join heal + anti-combat-logout clamp/debuff + admin bypass + persisted tags |
| `systems/HeartHudPack.java` (new) | **Req C** pack zip (47 sprites + 1.21.11 `pack.mcmeta`) + SHA-1 |
| `systems/HeartHudPackService.java` (new) | **Req C** loopback host + per-player send/remove (admin exempt) |
| `systems/ActionBarManager.java` | all-dimension tick + absorption |
| `events/ModEvents.java` | wired init/join/disconnect/respawn/stop + flush + tutorial resume + join heal + cooldown restore + heart pack + rtp cleanup |
| `config/TutorialManager.java` | `resumeOnJoin`; fixed dead command names |
| `races/RaceCommands.java` | `/chonnghe` alias |
| `commands/ModCommands.java` | `/hero reset` admin-only; `/rtp` teleport+cooldown; `RTP_LAST`+`clearRtpCooldown` |
| `systems/NpcManager.java` | once-per-state "untouched" log |
| `build.gradle` | SGui `1.6.0+1.21` → `1.12.0+1.21.11` |
| `src/test/.../{VanillaMenuEngineContract,PersonalChestStoreContract,CombatLogoutPolicy,SkillCooldownStore,HeartHudPack}Test.java` | +12 tests |

Rollback: all normal workspace edits (nothing committed; dirty tree pre-existed). Restore from PRE checkpoint
`BACKUPS\PROMPT1_20261219-003849\PRE\` (MANIFEST_SRC_SHA256 + MANIFEST_BUILD_SHA256).

## I. Tests actually run (child process had TNTD_WORLD_BAKE cleared)

| Step | Command | Result |
|---|---|---|
| compile | `gradlew.bat -p <proj> compileJava --offline` | EXIT 0 (`p1_compile3.log`) |
| compile w/ new SGui | `gradlew.bat compileJava` (online, cached) | EXIT 0 (`p1_compile_sgui.log`) |
| unit | `gradlew.bat test --offline` | EXIT 0 — **132 tests, 0 fail** |
| unit final | `gradlew.bat test --offline` (+PersonalChest contract) | EXIT 0 — **135 tests, 0 fail** |
| clean build | `set TNTD_WORLD_BAKE= && gradlew.bat clean build --offline` | EXIT 0 — JUnit 135, **GameTest "All 12 required tests passed"** (`p1_build2.log`) |
| JAR | `build/libs/ThieuNienTayDu-1.0.0.jar` | 844,221 B, 246 entries, `META-INF/jars/sgui-1.12.0+1.21.11.jar` |

Candidate (staged, NOT installed):
`STAGING/ThieuNienTayDu-1.0.0-prompt1-rc1.jar` — **844,221 B, SHA-256 `D71EB277EBC8B57C832DE03660D795C2F1923C83C62504FA6A051B7E9BCA284B`**
(equals `build/libs` JAR).

Re-hashed untouched after work: primary TNTD `38A6EAE4…A661`, TntdBackup `8E494DF3…DCE39`, all prior STAGING
candidates (a1/a2/a3-rc1/a3-rc2/a3-rc3/a4-anchor-rc1/a4-rc1), original world 63 files, QA profile mods.

## J. Blockers + next

- **OWNER ACTION**: clear User env var `TNTD_WORLD_BAKE` (forces bake + `server.stop(false)` on any launch).
- **REMOTE heart pack**: mod hosts on `127.0.0.1` only. For LAN/remote vanilla peers, host the pack zip at a
  reachable URL and set JVM `-Dtntd.heartPackUrl=<url>`. Same-machine vanilla clients get it automatically.
- **Client runtime verification** still required: vanilla-menu clicks (hero select/shop/tutorial/daily), hearts
  hidden on vanilla client, ActionBar HP/absorption after damage/heal/poison/respawn, cooldown across relog+restart,
  combat-logout clamp, `/rtp` landing — all `CLIENT-RUNTIME: NOT-TESTED`.
- **SGui NoSuchMethodError**: not reproduced in record; bumped to exact 1.21.11 — verify on client.
- **Admin heart exemption**: permission level 2 (not name/IP); applies on next join.
- **Not addressed**: non-atomic `FileWriter` saves (P1-9), skill mana-cost gap, join message pile-up, primary
  mod-clean audit.

## K. Six-layer score (strict, evidence-bound)

| Layer | Status for fixed areas | Evidence |
|---|---|---|
| 1 Feature called/works | source-verified, unit-tested, GameTest green; **runtime NOT-TESTED** | compile + 135 tests + 12 GameTest |
| 2 Player understands | tutorial step-0 restored, dead commands fixed, `/chonnghe` alias — source-verified; client unobserved | source |
| 3 Logic/constraints | cooldown persistence, combat-logout clamp, admin-only reset, GUI click-consume — source+unit | tests |
| 4 Balance/exploitable | closed `/hero reset`, relog cooldown cancel, combat-logout heal, `/lp` data loss — server-side; no multi-client test | source+tests |
| 5 Data/perm/multiplayer/perf | atomic writers for new stores, permission-level checks, per-player packets, 10s bounded flush, log-flood fix — **multiplayer NOT-TESTED** | source |
| 6 Tests+evidence | 135 JUnit + 12 GameTest with logs; JAR/candidate hashed; PRE manifest; **no client/vanilla-peer evidence** | logs, hashes |

No whole-system pass is claimed. The single most valuable remaining proof is one vanilla-client session
(menu click + hidden hearts + actionbar + relog cooldown).




