# PROMPT1_REPORT.md — TNTD Visual Hub A4, Prompt 1 (anchor-safe world bake)

Date: 2026-12-18 (Bangkok). Scope: fix the two open world-bake defects left by A3 and hand
over a separate candidate for Prompt 2. **No VFX or other subsystem was touched.**

Status vocabulary used below (never collapsed into one "PASS"):
**IMPLEMENTED** (source written) · **COMPILED** · **TESTED** (JUnit / GameTest) ·
**WORLD-BLOCK-VERIFIED** (real saved block data on a scratch world) ·
**IN-GAME-VISUAL-VERIFIED** (not claimed anywhere — no client was launched).

## 1. Baseline (verified before any write, re-verified at the end)

| Check | Value | Verdict |
|---|---|---|
| Branch / HEAD | `release/v1.0.0-stabilization` @ `3fcd00d` | MATCH |
| Git porcelain | 96 lines = 47 M / 5 D / 44 ?? | MATCH before **and** after |
| P13 in real instance `mods\ThieuNienTayDu-1.0.0.jar` | `38A6EAE4…A661`, 797,597 B | MATCH, untouched |
| A3 rc3 candidate | `D2BE527F…29EE`, 803,281 B | MATCH, untouched |
| A1 / A2 / A3-rc1 / A3-rc2 candidates | `818463B0…`, `3B6FDB95…`, `FD50DEAE…`, `C8B5CD25…` | MATCH, untouched |
| Original world `saves\TNTD_RADMIN_WORLD` | 63 files, `original_world_BEFORE/AFTER.txt` | **0 diff**, mtime unchanged (16/12 13:49:52) |
| Processes | one Gradle daemon (java pid 25392); no Minecraft/Prism | as expected |
| `TNTD_WORLD_BAKE` User scope | `tam_gioi_slice` | unchanged (cleared only per child process) |
| `run\server.properties` | `level-name=world_p1b_verify` | saved to `server.properties.BEFORE_A4.txt`, restored byte-identical |

## 2. Anchor design (E1)

New pure-Java decision class `A_TNTD.rpg.world.BakeAnchorPolicy` (no Minecraft types) plus
wiring in `WorldBaker.run()`:

1. **Manifest is read first**: `<world>\tntd_data\bake_manifest.json`.
2. `validateForBake(existing, unreadable, recipe, worldLooksBaked)` returns a reason →
   `WorldBaker` logs `BLOCKED — bake refused before any block write` and stops the server
   without writing a block. Blocked: unparseable manifest; manifest missing while the world
   already holds hub blocks; manifest without `recipe`; `recipe` mismatch; manifest without a
   usable `hubAnchor`.
3. **Virgin world**: the heightmap anchor is measured **once**, stored in the manifest and
   used for the whole bake.
4. **Re-bake after restart**: `resolveAnchor` prefers the stored `hubAnchor` and never reads
   the heightmap again (the previous hub's roof is 13+ blocks higher — the A3 defect).
   `campAnchor` (absent from pre-A4 manifests) is reused when stored, measured only while the
   camp does not exist yet, and fails closed when a camp is already built.
5. `worldLooksBaked` / `campLooksBaked` are **signature-block probes** (polished andesite,
   quartz variants, calcite, beacon, sea lantern; dark oak log, mud bricks, glowstone, hay,
   cobblestone wall), not "any non-air block" — on a virgin world the ground sits one block
   below the anchor, so a naive probe would always answer "baked".
6. **Manifest merge**: `BakeAnchorPolicy.startManifest(existing)` deep-copies the previous
   manifest, so portal / realm / spawn / NPC fields survive a re-bake; `bakeCount` increments.
7. **Write only after success**, once, atomically through the project's existing
   `AtomicJsonFile` (temp file + `force(true)` + `ATOMIC_MOVE`).
8. The `realms` recipe uses the same resolution for its five realm anchors and no longer
   re-measures them; `buildRealmReturnPortals` takes the resolved anchors instead of calling
   `ground()` again.

## 3. RealmInterior elevation (E2)

`buildArenaAndMarket` no longer contains `ay = 141`. It receives the hub anchor:
`RealmInteriorBaker.bake(world, recipe, hub, td, ls, lc, dp, yv)` → `arenaBaseY(hubAnchor)`
→ the hub floor Y from the manifest.

Why the hub anchor is the right source (verified in source, not assumed):
`NpcManager.EXPANSION_NPC_SPECS` places the arena NPCs at `hubAnchor + (80, 2, 20)` /
`(80, 2, 8)` and the market NPCs at `(-80, 2, 0)`, `(-108, 2, 0)`, `(-52, 2, 0)` — arena and
market are hub-relative by specification, and the east/west roads connect the **hub rim** to
them, so their surface must be the hub's own floor level.

Additional fixes found by measuring real block data:

- **Roads did not reach the structures**: east road stopped at x=65 while the arena slab
  starts at x=68 (probe: x=66..67 open terrain/water); west road stopped at x=-66 while the
  market slab starts at x=-60. Road ends are now derived from the slab edges
  (`ARENA_ROAD_END_DX = ARENA_CENTRE_DX - ARENA_HALF_SPAN`, `MARKET_ROAD_END_DX =
  MARKET_CENTRE_DX + MARKET_HALF_SPAN_X`); the 3-block gap between the auction pavilion and
  the market street (x=-103..-101) is closed with a connector at the same level.
- **Floating slabs**: the arena/market base is the hub floor, so on lower terrain the slab hung
  in open air (probe: water at y=60-62 under the arena on the A3 world; lava at y=63-64 on an
  A4 scratch world). A `supportColumn` / `arenaFoundation` pass lays a stone-brick support
  under the arena slab, its terraces, the market street, the auction pavilion, the bank vault,
  the corner posts and the entry carpet.
  The first implementation of the fill **used the heightmap** and was wrong: the heightmap
  counts scenery standing above the slab (tree logs/leaves), so the fill became a no-op and
  the re-measure still showed 37 market cells, 18 pavilion cells, 3 west-road cells and 1
  arena cell floating (gap 2-4). It now walks **down** from the slab to the first solid block.
  Re-measured: **0 floating cells** in every region on two anchors.
- All new constants are **read by the builder** (A3 audit lesson), asserted by
  `builderReadsEveryNewConstant`.

## 4. Files changed (SHA-256, size)

| File | Change | SHA-256 | Bytes |
|---|---|---|---|
| `src/main/java/A_TNTD/rpg/world/BakeAnchorPolicy.java` | **new** — manifest/anchor policy | `AC9A090E4093DFFE0BC43BAF4A2A753F6B25F28CB2736353DA9973F8C8FFA0E0` | 6,111 |
| `src/main/java/A_TNTD/rpg/world/WorldBaker.java` | anchor gate, merge, atomic write, probes | `1F6157AD2D63B7801340C167B14A87190ECAA31978F1225240ED5DA24605A1D1` | 70,287 |
| `src/main/java/A_TNTD/rpg/world/RealmInteriorBaker.java` | E2: hub-anchor elevation, roads, support | `DFEC2797E91D1DD49BBDF4654D30E292E384C498FA672D941CA1E3F03C35AEC0` | 60,945 |
| `src/main/resources/fabric.mod.json` | register the new GameTest | `65045358974F64167163079B33C716A7B9620D0CC321594B3C7E4331A57F88B8` | 751 |
| `src/test/java/A_TNTD/rpg/world/BakeAnchorPolicyTest.java` | **new** — 11 policy tests | `E80C0EF70ABE61D5C9A46D60ADE0E1C84E7AF228B6BC3B83C0808DDBABF816A9` | 6,150 |
| `src/test/java/A_TNTD/rpg/world/WorldBakeAnchorElevationContractTest.java` | **new** — 5 wiring tests | `79FBBC54A680267E57B3287FC6BFE24F0F5840C803DD7167005C215C33B9C2A9` | 4,853 |
| `src/test/java/A_TNTD/rpg/world/RealmInteriorElevationContractTest.java` | **new** — 6 elevation tests | `53F1186E5D43818F6D9630684D2D16B2B78A9B11E9A3A63D86D38A71EE4AB314` | 5,964 |
| `src/main/java/A_TNTD/rpg/gametest/ArenaMarketElevationGameTests.java` | **new** — 2 live-world GameTests | `3EB299C2D19D5B22C8CAE2765095D38C9C10FAC985E529FC35783BD64526976D` | 8,111 |

Not touched: `RealmPortals.java` (portal offsets unchanged: `(0,±19)`, `(±19,0)`, `(19,19)`),
`ModEvents.java`, `NpcManager.java`, any VFX file, any `verify/` folder.


## 5. Tests (real runs, logs in `logs\`, exit codes in parentheses)

| Run | Command (child process, `TNTD_WORLD_BAKE` cleared) | Result |
|---|---|---|
| compile | `gradlew --offline compileJava compileTestJava` | BUILD SUCCESSFUL (0) |
| JUnit | `gradlew --offline test` | **110 tests, 0 failures, 0 errors, 0 skipped** (0) — was 86 at A3 close |
| GameTest | `gradlew --offline runGameTest` | **All 12 required tests passed :)** (0) — was 10 |
| full build | `gradlew --offline clean build` | BUILD SUCCESSFUL (0) — this task set **also runs `runGameTest`** (`> Task :runGameTest`, `All 12 required tests passed :)`) and `test` |

New unit suites: `BakeAnchorPolicyTest` 11, `WorldBakeAnchorElevationContractTest` 5,
`RealmInteriorElevationContractTest` 6 (22 new tests); `HubGeometryContractTest` still 17/17.
New GameTests: `arena_market_elevation_game_tests_arena_market_follows_hub_anchor_and_never_floats`
and `…_baked_world_probe_separates_virgin_column_from_hub_blocks`.

Intermediate failures kept on record (not hidden, all in `logs\`):

- `a4_test.log` (1 failure, `oldManifestWithoutCampAnchor…`): the first draft expected the
  heightmap campAnchor to be reused; the real requirement is that a missing camp anchor on a
  built camp must fail closed → `resolveOptionalAnchor` was added and the test rewritten.
- `a4_gametest2.log` (1 failure, `baked_world_probe…`: `Unknown internal error: Failed to
  invoke test method`, no `AssertionError` line in the log). The first version of that test
  took the heightmap top of column (200,200) as the probe anchor; the GameTest world is a
  persistent void world whose chunks are generated at the test structure position, so what
  the probe read there is not a stable "virgin" value. The test now uses a fixed empty band
  at y=300, asserts all-air → false, places a signature block → true, then restores AIR. It
  passes on repeated runs (`a4_gametest3.log`, `a4_gametest4.log`).

## 6. World-block verification (scratch worlds only)

Scratch worlds created for this task (all under `PROJECTS\ThieuNienTayDu\run\`; none is the
original world and none is `world_p1b_verify`; the absolute path was printed before every bake):

| World | Seed | Purpose | Anchor measured |
|---|---|---|---|
| `world_a4_s1` | 424242 | bake ×2 (restart between) + `arena_market` | `0,105,0` |
| `world_a4_s2` | 987654321 | bake ×2 + `arena_market` | `0,67,0` |
| `world_a4_s6` | 13572468 | bake ×2, **pure re-bake diff** | `0,63,0` |
| `world_a4_s3_nomanifest` | copy of s2 | manifest deleted on a baked world | — |
| `world_a4_s4_corrupt` | copy of s2 | manifest truncated on a baked world | — |
| `world_a4_s5_merge` | copy of s2 | manifest seeded with foreign fields | `0,67,0` |

### 6.1 Bake #1 stores the anchor (proof 1)
`world_a4_s1`: `Slice anchors resolved: hub=0,105,0 camp=0,95,-74 source=heightmap bakeCount=1`
→ manifest `bakeCount 1`, `hubAnchor 0,105,0` (`s1_manifest_after_bake1.json`).
`world_a4_s2`: `hub=0,67,0`; `world_a4_s6`: `hub=0,63,0` — three different world heights.

### 6.2 Restart + bake #2 keeps the anchor (proof 2)
Second run = a new `gradlew runServer` process after the first one exited:

| World | bake #2 log line | Anchor before → after |
|---|---|---|
| s1 | `source=manifest bakeCount=2` | `0,105,0` → `0,105,0` |
| s2 | `source=manifest bakeCount=2` | `0,67,0` → `0,67,0` |
| s6 | `source=manifest bakeCount=2` | `0,63,0` → `0,63,0` |

Edit counts drop on the second pass (s1: 7,664 → 2,977 hub edits) — the signature of
"rewrite the same blocks", not "build a second hub".


### 6.3 No second layer (proof 3)
`layers_s*.txt` — `polished_andesite` rows in the 33×33 plaza footprint histogram:
`world_a4_s1` **only y=105: 845**, `world_a4_s2` **only y=67: 845**, `world_a4_s6` **only
y=63: 833**. A stacked hub would show a second row 13+ blocks higher (the A3 QA clone had
five: 63/76/89/102/115/128).

Pure re-bake block diff (`world_a4_s6`, snapshot after bake #1 vs after bake #2, 56,180 cells
x,z=-26..26 y=61..80): **8 differences**, classified by `tools\a4_classify_diff.py`:
6 × `quartz_stairs` where only `shape` changed (`outer_left/outer_right → straight`, Minecraft
recomputing the stair corner once the neighbours exist) and 2 × `chest → air` (a random
drop-chest from `ChestEventManager`, not geometry). **No new hub block, no block changed type.**
On s1/s2 the raw diff (69 / 112 cells) additionally contains the arena/market roads/turnouts
built by the *later* `arena_market` recipe (measured separately, §6.6); the pure re-bake
subset is the same 6 stair-shape cells.

### 6.4 Old manifest is preserved (proof 4)
`world_a4_s5_merge` manifest seeded with `thienDinhAnchor`, `linhSonAnchor`,
`npcStableKeys`, `portalRegistry`; after re-bake (`s5_manifest_after_merge.json`):
`bakeCount 3`, `hubAnchor 0,67,0` unchanged, and **all four foreign fields still present**
with their original values. (Also covered by `mergeKeepsPortalRealmSpawnAndNpcFields`.)

### 6.5 Ambiguous/corrupt manifest writes nothing (proof 5)

| World | Log | Block diff before → after (56,180 cells) |
|---|---|---|
| s3 manifest deleted | `BLOCKED — bake refused before any block write: world already contains baked hub blocks but bake_manifest.json is missing` | **0 differences** |
| s4 manifest truncated | `Manifest exists but cannot be parsed` then `BLOCKED … bake_manifest.json exists but is unreadable/corrupt` | **0 differences**, corrupt file left untouched |
| recipe mismatch | `BLOCKED … recipe mismatch: manifest='tam_gioi_slice' requested='arena_market'` | `WorldBaker` wrote nothing; the `arena_market` recipe itself belongs to `RealmInteriorBaker`, which applied it first and stopped the server |

### 6.6 RealmInterior at two anchors, no floating, road connected (proof 6)

`arena_market` baked on `world_a4_s2` (anchor 67) and `world_a4_s1` (anchor 105).
`support_s*.txt` walks down from each slab cell to the first solid block:

| Region | s1 @105 | s2 @67 |
|---|---|---|
| arena slab 625 cells | maxGap 0, floating **0** | maxGap 0, floating **0** |
| market street 533 cells | 0 / **0** | 0 / **0** |
| east road 162 cells | 0 / **0** | 0 / **0** |
| west road 141 cells | 0 / **0** | 0 / **0** |
| auction pavilion 81 cells | 0 / **0** | 0 / **0** |
| bank vault 42 cells | 0 / **0** | 0 / **0** |
| corner posts 4 cells | 0 / **0** | 0 / **0** |

(For comparison: the FIRST, heightmap-based fill measured 37 market cells, 18 pavilion
cells, 3 west-road cells and 1 arena cell with a 2-4 block gap on this same world — that
measurement was printed by the pre-fix run and is quoted here from that run's console
output; the file `support_s2_67.txt` in this folder is the post-fix re-measurement = all 0.)
Continuity (`a4_runs.py`, anchor level): s1 @105 east `x=10..92`, west `x=-112..-11`;
s2 @67 east `x=10..92`, west `x=-112..-11`; no gap column. Arena centre is `gold_block` at
`(80,105,0)` / `(80,67,0)` with beacon at +1; market centre `granite` at `(-80,105,0)` /
`(-80,67,0)`; **`block at legacy y=141 in arena column: none`** in both
(`arena_probe_s*_105/67.txt`).

### 6.7 Portals and out-of-scope structures (proof 7)
`RealmPortals.PORTALS` offsets unchanged: `(0,-19), (19,0), (0,19), (-19,0), (19,19)`.
Measured on `world_a4_s1`: cy+1..cy+5 are AIR and the core block sits at cy+6 — Thiên Đình
`gold_block`, Linh Sơn `amethyst_block`, Long Cung `sea_lantern`, Địa Phủ `redstone_block`;
Yêu Vực column `(19,19)` has `magma_block` at cy+5 with bricks below. Hub geometry, service
stands, road-to-camp and spawn relocation edit counts are unchanged from A3
(`hub_service_stands:20`, `spawn_relocation:1`, `hub_npcs:4`).

Known pre-existing interaction (NOT introduced by A4; reported for Prompt 2): the
`arena_market` roads start at `x=±14` and overwrite the east/west realm gateway pillars at
`x=±14` and the calcite rim/lane mouths at `x=±16` on the hub level. It happens with A3 code
too (the old literal `y=141` did the same on a 141-height world). The actual gateway opening
at `x=±19` stays clear (`cy+1..cy+5` air, core at `cy+6`), so walkability and the portal
trigger are intact — the visual pillar at the lane mouth is what gets paved over.


## 7. Candidate

`STAGING\ThieuNienTayDu-1.0.0-visual-hub-a4-anchor-rc1.jar`
**814,901 bytes** — SHA-256 `5B1A8B811D354B51EC1804E521AD1276E278380C9168B9DE9B871DCE9004987B`
(240 entries, `assets/` = **0**; contains `BakeAnchorPolicy`, the updated `WorldBaker` /
`RealmInteriorBaker` and the new GameTest class).
Built by `gradlew --offline clean build` (which also ran `runGameTest` 12/12 and `test` 110/110).
**Not installed** anywhere: P13, A1, A2, A3-rc1, A3-rc2, A3-rc3 untouched.

## 8. Quality gates (per gate status)

| Gate | Status | Evidence |
|---|---|---|
| Anchor exists and survives restart | **PASS (world-block-verified)** | §6.1/§6.2, three worlds, 3 anchor heights |
| Re-bake does not stack a second hub | **PASS (world-block-verified)** | §6.3 layers histogram (1 row) + 8-cell diff on s6 |
| Old manifest preserved | **PASS (world-block-verified + TESTED)** | §6.4, `mergeKeepsPortalRealmSpawnAndNpcFields` |
| Ambiguous/corrupt manifest writes nothing | **PASS (world-block-verified)** | §6.5, 0 block differences on s3 and s4 |
| RealmInterior no longer depends on `y=141` | **PASS (world-block-verified + TESTED)** | §6.6, `arenaBaseY` unit test, `arenaMarketBodyHasNoHardcodedHeightLiteral` |
| Out-of-scope coordinates/structures unchanged | **PASS** | §6.7 portal offsets + measured cores; `RealmPortals.java` untouched |
| Tests/build have real logs and pass | **PASS (TESTED)** | §5: JUnit 110/110, GameTest 12/12, clean build; logs in `logs\` |
| P13 / original world / old candidates / git baseline intact | **PASS** | §1 + `baseline_STAGING_AFTER.txt`, `original_world_AFTER.txt` (0 diff) |
| In-game visual appearance of the new geometry | **NOT TESTED** | no client launched; nothing claimed as a visual PASS |

## 9. Open items for Prompt 2

1. **In-game visual verification** of hub, arena/market and roads is still
   **IN-GAME-VISUAL-VERIFIED = NOT TESTED** — needs a new QA profile with this candidate, a
   fresh clone, screenshots.
2. **`arena_market` roads overwrite hub lane-mouth decor at x=±14/±16** (pre-existing, §6.7).
   Decide whether the roads should start outside the portal ring (`x=±20`).
3. **`TNTD_WORLD_BAKE=tam_gioi_slice` is still set at User scope** — every `runServer` /
   `runGameTest` / `clean build` inherits it (each run here cleared it in the child process).
   Owner: `[Environment]::SetEnvironmentVariable('TNTD_WORLD_BAKE',$null,'User')`.
4. A world that already had a *stacked* hub (the A3 QA clone with 5-6 layers): the new code
   reuses the manifest anchor if one exists; if the manifest is missing it refuses to bake
   (fail closed). Recovering such a world needs a manual decision (no tool added for it).
5. `ModEvents` / `NpcManager` were not changed; `NpcManager` still reads `hubAnchor` from the
   manifest as before.

## 10. Rollback

| What | Where |
|---|---|
| PRE checkpoint (WorldBaker, RealmInteriorBaker, HubGeometryContractTest + A3 rc3 JAR) | `BACKUPS\VISUAL_HUB_A4\PRE_PROMPT1_20261218-191736\` (`MANIFEST_SHA256.txt` inside) |
| POST checkpoint (8 changed/added files + the rc1 candidate) | `BACKUPS\VISUAL_HUB_A4\POST_PROMPT1_20261218-204820\` |
| Restore | copy the files from PRE back over `PROJECTS\ThieuNienTayDu\src\…` (delete the 4 new files), then `gradlew --offline clean build` |
| Scratch worlds kept for reproduction | `PROJECTS\ThieuNienTayDu\run\world_a4_s1|s2|s6|s3_nomanifest|s4_corrupt|s5_merge` |
| Evidence | `TEST_RESULTS\VISUAL_HUB_A4\` (this file, `logs\`, `tools\`, snapshots, manifests) |
| Untouched | original world, P13, A1/A2/A3 candidates, `POST_A3_20261218-175725`, git worktree |

