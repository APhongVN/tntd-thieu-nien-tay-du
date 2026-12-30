# FINAL_AUDIT.md — TNTD Visual Quality A3, Prompt 2 (independent audit)

Date: 2026-12-18 (Bangkok). Auditor role set: Independent Quality Auditor, Technical
Artist, Senior QA Engineer, Fabric Architect.
Scope: (1) Visual Hub A2/A3 geometry + runtime bake, (2) Wukong ultimate VFX.

## 0. Preflight — what the prompt assumed vs what exists

| Prompt 2 expected path | On disk? | Note |
|---|---|---|
| `$WORKSPACE\DOCUMENTATION\VISUAL_QUALITY_A3_HANDOVER.md` | **NO** | Prompt 1's actual handover artefacts are `DOCUMENTATION\VISUAL_HUB_A1_REPORT.md`, `VISUAL_HUB_A2_AUDIT.md` and `TEST_RESULTS\VISUAL_HUB_A3_QA_20261218\{VISUAL_HUB_A3_REPORT.md,A3_FINDINGS.md}` |
| `$WORKSPACE\TEST_RESULTS\VISUAL_QUALITY_A3\REPORT.md` | **NO** | same — directory did not exist before this audit |
| `$WORKSPACE\TEST_RESULTS\VISUAL_QUALITY_A3\EVIDENCE_MANIFEST.md` | **NO** | same |

Consequence: the audit continued from the artefacts that DO exist (Prompt 1's A3 hub report
+ checkpoint + source + tests + logs + 24 offline images) and re-verified them independently
instead of trusting their conclusions. No Prompt 2 file was overwritten — this directory is new.

### Baseline hashes (re-verified, before any write)

| Artefact | Size | SHA-256 | Expected | Verdict |
|---|---|---|---|---|
| `RELEASES\…P13-unified-rc1.jar` | 797,597 | `38A6EAE4653030F82E4D3EB1B812A65CC1C16776EFAF739251DF60B06256A661` | same | **MATCH** |
| `mods\ThieuNienTayDu-1.0.0.jar` (P13 in real instance) | 797,597 | `38A6EAE4…A661` | same | **MATCH** |
| `STAGING\…visual-hub-a1-rc1.jar` | 798,372 | `818463B079E73B0BA5B53F27B7A4A8E208D0ADDCDFBD2683BEAEDCC8FD1E0417` | same | **MATCH** |
| `STAGING\…visual-hub-a2-rc1.jar` | 798,394 | `3B6FDB95115B46C3DBB79E4DB55737D9ACCD85D98FDF84C8F4A00FE2CF17C006` | same | **MATCH** |
| QA profile `…\mods\ThieuNienTayDu-1.0.0.jar` | 798,394 | `3B6FDB95…7C006` | same | **MATCH** (still A2 — not replaced) |
| `STAGING\…visual-hub-a3-rc1.jar` (Prompt 1 output) | 800,492 | `FD50DEAEA9816A79C499293FB761044E74F95EB9EA0F6A8A1AE172A6473825B0` | — | present, untouched |
| `saves\TNTD_RADMIN_WORLD` | 63 files | manifest `908F3AF4…` | unchanged | **diff 0** before → after |
| Git | branch `release/v1.0.0-stabilization`, HEAD `3fcd00d` | — | — | 47 modified / 5 deleted / 44 untracked — **unchanged** |

`bake_manifest.json` in the QA clone is still `recipe: "realms"`, `hubAnchor 0,141,0` —
the world clone was never re-baked by this audit (read-only probes only).

## 1. Hub branch — independent audit of Prompt 1's A3 hub

### 1.1 Geometry re-verified against real block data (not against Prompt 1's prose)

I re-baked `tam_gioi_slice` on a fresh clone (`run\world_p2_verify`) with the *rebuilt*
source and diffed it block-for-block against Prompt 1's verified bake (`run\world_a3_verify`):

    compared 40500 cells in x,z=-22..22, y=139..158
    differences: 1
       (-1, 142, -11, 'minecraft:air', {}, 'minecraft:chest', {...})

The single difference is a randomly spawned drop-chest (ChestEventManager), not geometry.
**Conclusion: the hub geometry produced by the current source is byte-for-byte the geometry
Prompt 1 verified.** Confirmed independently by identical edit counts:

    [WorldBaker] Bake complete: [cong_tam_gioi:14195, road_hub_to_hoa_qua_son:2180,
      hoa_qua_son_camp:3945, spawn_relocation:1, region_portals:5481,
      hub_service_stands:20, hub_npcs:4]

Same numbers as Prompt 1's verified bake → the A3 fixes are really in the built JAR.

### 1.2 Cornice / stair tier / support / opening — checked in block data

`tools/a3_accept.py` on the fresh bake (`p2_bake_accept.txt`):

| Check | Measured result |
|---|---|
| Cornice `cy+11`, span `cz-2..cz+2` | calcite band present, full `dx -6..6` |
| Stair tier `cy+12` rests on cornice | quartz stairs, `z=-2` → `facing=south`, `z=+2` → `facing=north` |
| Gate opening `dy` range | 5 wide × 8 tall clear (dy 1..9), **no sill** |
| Spawn | `[0 142 4]`, yaw `-180` (looks at the gate), spawn cell = air |
| Race pads | mineral visible at `cy`, `cy+1 = air`, sea lantern on a ring corner |
| Tower cap | 4 distinct facings; inner roof `quartz_bricks`; 4 outer-face sea lanterns |
| Realm gateways | `cy+1..cy+5 = air`, `cy+6` = realm lintel; aprons give walkable floor |
| Block light | **0** walkable cells at light 0 (before A3: 10) |

### 1.3 RealmPortals contract

`RealmPortals.PORTALS` = `(0,-19) linhson(19,0) longcung(0,19) diaphu(-19,0) yeuvuc(19,19)`;
`buildRegionPortals` uses `HUB_RADIUS + 3 = 19`. Unchanged by this audit (asserted by
`portalRingOffsetMatchesRealmPortalsContract`).

### 1.4 DEFECT FOUND AND FIXED (hub): tests asserted constants the builder never read

Prompt 1 added shared constants "so the contract test asserts the values the builder really
uses". Measured occurrence counts in source — the gateway constants appeared **exactly once**
(their own declaration) and nowhere in the builder:

    GATEWAY_OPENING_HALF_WIDTH   src=1   (declaration only)
    GATEWAY_OPENING_BOTTOM       src=1
    GATEWAY_OPENING_TOP          src=1
    GATEWAY_PILLAR_HALF_WIDTH    src=1
    GATEWAY_LINTEL_Y             src=1

The builder still used inline literals (`|w|<=1`, `h<=4`, `h==5`, `|w|==2`), so the five
gateway contract assertions were **vacuous** — they could never fail on a geometry change.
A second, worse instance: `gateOpeningStaysClearForInteraction()` still asserted
`openBottom = 2`, i.e. the *pre-A3* geometry the A3 fix deliberately removed (A3 lowered the
opening to `dy=1` to kill the "must jump through the gate" defect). The test was therefore
**passing while asserting the bug**.

Fix (source):
- `WorldBaker` now defines `GATE_OPENING_HALF_WIDTH/BOTTOM/TOP`, `GATE_TOP`,
  `EAVE_CORNICE_Y`, `EAVE_STAIR_Y` and the builder **reads** them (gate body loop, cornice
  loop, stair loop) and reads the `GATEWAY_*` set in `buildRegionPortals`.
- `HubGeometryContractTest` rewritten to read those constants (no mirrored literals) and two
  behaviour-shaped tests added: `gatewayOpeningIsTallAndWideEnoughForAWalkingPlayer`
  (3-wide lane × head room) and the opening/walkability assertions in
  `gateOpeningStaysClearForInteraction`.
- Units bug I introduced and then fixed: first attempt treated the loop index as world-dy
  (`h >= GATEWAY_OPENING_BOTTOM`) which would have shrunk the opening to 4 tall. Re-verified
  by the 40,500-cell diff above (0 geometry differences) — the fix is behaviour-preserving.

Hub test count: 17 (`HubGeometryContractTest`), all passing.

### 1.5 Hub visual runtime — still NOT TESTED

No in-game screenshot exists. Prompt 1 produced 24 offline renders from block data
(`TEST_RESULTS\VISUAL_HUB_A3_QA_20261218\evidence_a2|evidence_a3`) — those are **not**
screenshots and cannot satisfy "visual runtime". The desktop foreground window was another
application during this audit and no candidate was launched, so:
**hub visual runtime = NOT TESTED; vanilla peer = NOT TESTED.**


## 2. VFX branch — independent audit of the Wukong ultimate pilot

### 2.1 What the pilot is (verified in source)

`WukongUltimateVfx` — 29 BlockDisplay voxels (`DISPLAY_BUDGET=29`: two 12-segment rings +
5-segment staff), `DISPLAY_LIFETIME_TICKS=24`, gated by
`supports(skill) = skill == SkillBook.get("Tôn Ngộ Không", 4)`.
`SkillEngine.run()` calls `WukongUltimateVfx.cast(w, p)` for that skill and **skips** the
generic NOVA block-model cluster (`switch (s.kind)` … `spawnBlockModel(...)`) for it.

Confirmed properties:
- **Only** `Tôn Ngộ Không` slot 4 — the predicate compares against the canonical
  `SkillBook.get(...)` instance, so no other hero/slot can match.
- Displays are **presentation only**: `damageAround(...)`, `drain(...)`, knockback,
  status effects and the configured lightning all run in `nova()` regardless.
- Cleanup: `DisplayEngine.spawnModel` schedules a shrink at `lifeTicks-8` and a
  reference-based `discard` at `lifeTicks`; no `kill @e`.
- Budget: 29 ≤ `MAX_VOXELS_PER_MODEL = 96`; `MAX_ACTIVE_DISPLAYS = 512`.
- No custom client dependency, asset, packet, renderer or registry (JAR `assets/` = 0).

### 2.2 DEFECT FOUND AND FIXED (VFX): the signature pilot was drowned by the generic cascade

Measured from source constants at `Fx.quality = 2` (dens 1.0), ultimate radius
`Balance.ultRadius(12) = 36` (`ULT_RADIUS_MUL = 3.0`) — see `tools/vfx_budget.py`:

    nova() generic emits per cast: 2225 particle calls
      star3d  1305  (= 58.7% of the cascade)
      waves   288 + 198 + 127
      dome 60, helix 60, shoot 48, implode 45, residual 30, sphere 26, ...
    signature pilot emits per cast: 44 particle calls + 29 displays
    signature share of the particle budget: 1.94%

`Fx.star3D(r=21.6, layers=3)` alone is `3 × 5 × (steps+1)` with `steps = max(6, int(0.6·36·4))`
= 86 → 1,305 calls, i.e. one generic cue outweighed the entire signature by ~30×.
On top of that the generic ultimate branch fired `EXPLOSION_EMITTER`, `EXPLOSION` and a second
`Fx.helix` — all elements the pilot already provides (its own ring/helix particles + staff
model). Result: the pilot contributed ~2% of the visual energy while the generic blast — a
*shared* cue used by 3 other NOVA skills — dominated, so the ultimate read as generic.

Fix (source, presentation only):
- `WukongUltimateVfx.ownsUltimateStage(Skill)` (and a pure `(hero, slot)` overload) declares
  that the signature pilot owns the ultimate stage for this skill.
- `SkillEngine.nova()` now skips **only** the generic ultimate EXTRAS when owned:
  `Fx.star3D`, `EXPLOSION_EMITTER`, the second `Fx.helix`.
- Everything else is untouched: radial waves/dome/shatter/implode/residual, the explosion
  flash, the impact sound, **all 28 cosmetic lightning bolts**, and all gameplay
  (damage, drain, knockback, Slowness/Strength/Resistance effects).
- No new entity/particle/asset; no budget increase — the change *reduces* load:

    particle calls per cast BEFORE: 2269
    particle calls per cast AFTER :  903   (-60.2%)
    signature share               : 1.94% → 4.87%

Also fixed: `WukongUltimateVfx` now exposes `CANON_HERO`/`CANON_SLOT`/`isCanonicalSlot`
so the ownership rule has exactly one source (`ownershipRuleIsSingleSourced` test).

### 2.3 DEFECT FOUND AND FIXED (tests): GameTest display-leak test was racy and mislocated

The pre-existing `RaceOtherGameTests.displayBudgetCleansOwnedModelReferences` asserted an
exact *process-wide* counter equality (`activeDisplayCount() == before`) and spawned its model
at absolute `(0,0,0)` — far outside the game-test structure. Adding a second display test made
it fail deterministically:

    java.lang.AssertionError: Temp display reference leaked

i.e. the existing assertion was **order-dependent**: its baseline is mutated by any sibling
test that spawns displays in the same batch. Both tests were moved to position-scoped
assertions against the live world (tag `tntd_disp_`) and the original spawn point corrected to
the test structure.

### 2.4 New VFX behaviour test (live world)

`RaceOtherGameTests.wukongUltimatePilotRespectsBudgetAndCleansUp` — the behaviour half that
JUnit cannot reach (plain JUnit cannot build a `Skill`: it throws
`IllegalStateException: Not bootstrapped` from the particle registry):
- asserts `displayLayout().size() == DISPLAY_BUDGET == 29 ≤ MAX_VOXELS_PER_MODEL`;
- spawns **two overlapping casts** (2 × 29 displays) and asserts both succeed;
- asserts every tagged BlockDisplay is gone 40 ticks later.

Result: `All 10 required tests passed :)` (was 9).

### 2.5 VFX runtime in a live client — NOT TESTED

No in-game observation. `verify\vfx\v12\implementation-report.md` itself lists the open items
(simultaneous casts, clutter, tick cost, post-session cleanup) — **still open**:
**VFX visual runtime = NOT TESTED; performance = NOT TESTED** (no TPS/FPS measurement exists).
Only source-level counts and the GameTest above are proven.


## 3. Build / test evidence (all actually executed this session)

Environment note: `TNTD_WORLD_BAKE=tam_gioi_slice` is set at **User** level on this machine.
Every Gradle test/server task inherits it, which makes `runServer`/`runGameTest` bake and stop
the server mid-test. All runs below cleared it per child process (`set TNTD_WORLD_BAKE=`).
This is a real hazard for the owner — see §6.

| Run | Command | Result |
|---|---|---|
| compile | `gradlew --offline compileJava compileTestJava` | **BUILD SUCCESSFUL** |
| JUnit | `gradlew --offline test` | **86 tests, 0 failures, 0 errors, 0 skipped** |
| — WukongUltimateVfxTest | | 5 tests (was 3) |
| — HubGeometryContractTest | | 17 tests (was 16) |
| GameTest | `gradlew --offline runGameTest` | **All 10 required tests passed :)** (was 9) |
| clean build | `gradlew --offline clean build` | **BUILD SUCCESSFUL** |
| runtime bake | `TNTD_WORLD_BAKE=tam_gioi_slice gradlew runServer` on `run\world_p2_verify` | `cong_tam_gioi:14195 … region_portals:5481` — identical to Prompt 1's verified bake |

Build JAR: `build\libs\ThieuNienTayDu-1.0.0.jar` — 802,852 B —
SHA-256 `C8B5CD25BEF847401562F56902BEB831C221E283BE0AE460F931E670C9182CEF`.
Candidate: `STAGING\ThieuNienTayDu-1.0.0-visual-quality-a3-rc2.jar` — same size and hash.
Manifest: 236 entries, `assets/` = **0**, only `fabric.mod.json` (vanilla block states only,
no client code, payload, screen or registry).

Two intermediate failures are on record (kept, not hidden):
`p2_gametest.log` → `AssertionError: Wukong pilot displays leaked after lifetime` and
`p2_gametest2.log` → `AssertionError: Temp display reference leaked` — both diagnostics drove
the test-isolation fix in §2.3; final runs are green.

## 4. Scorecard (each line carries its own evidence)

### 4.1 Visual Hub

| Axis | Verdict | Evidence |
|---|---|---|
| Hub geometry (support / clearance / coords / lane) | **PASS (source+block data)** | 40,500-cell block diff vs Prompt 1 bake: 1 diff (a chest); `p2_bake_accept.txt`; 17 hub contract tests |
| Hub visual (silhouette, destinations, light, sightlines) | **NOT TESTED** | no in-game screenshot exists; only offline renders (`evidence_a2|evidence_a3`) — not screenshots |
| Hub runtime bake | **PASS** | `p2_bake.log`: bake complete, identical edit counts, manifest written |
| Regression | **PASS** | 86 JUnit + 10 GameTest |
| Vanilla compatibility | **SOURCE-VERIFIED / peer NOT TESTED** | `assets/`=0, vanilla `Blocks.*` only; no vanilla client connected |
| Performance | **NOT TESTED** | no TPS/FPS measurement; only source counts |

### 4.2 Wukong ultimate VFX

| Axis | Verdict | Evidence |
|---|---|---|
| Sequence clarity / ownership (signature not drowned) | **PASS (source)** | `ownsUltimateStage`; `nova()` skips star3D/EXPLOSION_EMITTER/2nd helix only for this skill; 60.2% fewer particle calls (`vfx_after.py`) |
| Timing vs gameplay | **REPORTED only** | pilot reuses the existing cast/impact path; the added skip removes duplicate cues, no timing test exists |
| Cleanup / entity cap / simultaneous casts | **PASS (GameTest)** | `wukongUltimatePilotRespectsBudgetAndCleansUp`: 2 overlapping casts, 0 displays alive 40 ticks later |
| Budget (pilot vs 29/24 ticks, MAX_VOXELS=96) | **PASS (source+test)** | 29 ≤ 96; no budget increase (change is a reduction) |
| Particle packet volume | **REPORTED** | `spawnParticles` is the single wrapper (`Fx.p`), 2225 → 859 generic calls/cast; per-recipient packet count not measured |
| VFX visual runtime in client | **NOT TESTED** | nothing observed in game |
| Performance | **NOT TESTED** | no measurement |

### 4.3 Cross-cutting

| Axis | Verdict | Evidence |
|---|---|---|
| Preservation (P13 / world / old candidates) | **PASS** | hashes in §0 re-checked after all work; world manifest diff 0; A1/A2/A3-rc1 intact; QA profile still A2 |
| Regression | **PASS** | clean build + 86 JUnit + 10 GameTest |
| Rollback path | **READY** | checkpoint `BACKUPS\TNTD_VISUAL_QUALITY_A3\PRE_EDIT_CP_20261218-121818` (5 files + A3 JAR, `MANIFEST_SHA256.txt`) |


## 5. Sources consulted (URL, date, version, limit, decision)

Accessed 2026-12-18.

| Source | What it gave | Limit / caveat | Applied as |
|---|---|---|---|
| [RealTimeVFX — Step by Step VFX Breakdown: Pulse Cannon](https://realtimevfx.com/t/step-by-step-vfx-breakdown-pulse-cannon-effect/3161) | Layer budget thinking: one effect is authored as distinct layers (buildup → burst → beams), each with a role; "buildup" reads as anticipation; stacking many bursts dilutes the core | Engine-specific (Fork/Unity); no Minecraft API; no duration numbers | The pilot already has the ring+helix+staff layering; what it lacked was **ownership** — a shared generic blast masked its layers. Decision: drop the duplicated generic ultimate cues so the authored layers read |
| [GDC Vault — VFX as a game design language (GDC 2022 slides)](https://media.gdcvault.com/GDC%2B2022/Speaker%2BSlides/VFXasagamedesignlanguage_Nguyen_An-Tim.pdf) | (design-language framing: VFX communicates gameplay state) | **HTTP 403 — NOT retrieved** | **Not cited**; recorded as inaccessible. No principle claimed from it |
| [Minecraft Education Design Guide (June 2021)](https://education.minecraft.net/content/dam/education-edition/software-downloads/Minecraft_Education_Edition_Design_Guide_June_2021.pdf) | Landmarks work when uniquely featured; height/material is the visual shortcut for "walkable vs destination"; DO give clear guidance to goals | pp. 13-14 only; no numbers | Confirms A3 hub choices (lane tint + bollards + tower silhouettes) — re-read, not re-applied |
| [Minecraft Education — Inclusive & Accessible Spaces](https://education.minecraft.net/lessonsupportfiles/7050088274475383-Building%20Inclusive%20and%20Accessible%20Minecraft%20Spaces.pdf) | "High contrast and avoid relying solely on colour"; contrast + clear signage for navigation | 10-page guide | Confirms the colour **+ shape** (bollard) wayfinding pairing |
| [Chunkwright — Server spawn ideas](https://chunkwright.com/guides/minecraft-server-spawn-ideas) | Spawn pad faces the landmark; portals in view from the pad; NPC/board beside the path; light every walkable block; avoid stairs that need a jump | commercial site, promotional | Confirms the A3 spawn pad / sill-removal rationale |
| [Fabric 1.21.11 docs](https://docs.fabricmc.net/1.21.11/develop/) | correct per-version doc set for the toolchain in use | index page only | Confirmed 1.21.11 is the right doc set for this project |
| [Yarn 1.21.11+build.4 `ServerWorld`](https://maven.fabricmc.net/docs/yarn-1.21.11%2Bbuild.4/net/minecraft/server/world/ServerWorld.html) | `spawnParticles`, `spawnEntity`, `getEntitiesByClass` are `ServerWorld` methods used by `Fx`/the probes | Javadoc does not document particle packet fan-out | Confirmed `Fx.p` → `ServerWorld.spawnParticles` is the single particle entry (grep: 3 call sites, 1 wrapper) |
| [Prism Launcher CLI](https://prismlauncher.org/wiki/getting-started/command-line-interface/) | `-l/--launch <instance id>`, `-a/--profile`, `-s/--server` | — | Confirms the QA launch syntax left for the owner (not executed: no client launched) |
| [Planet Minecraft — Elemental Planar Hub](https://www.planetminecraft.com/project/elemental-planar-server-hub-free-download/), [The Lonely Hub](https://www.planetminecraft.com/project/spawn-hub-schematic-world-download/) | — | **HTTP 403 — not retrieved** | Not cited; recorded as inaccessible |

No schematic, texture, model or build was downloaded or copied.


## 6. Remaining blockers + what the owner must do

1. **`TNTD_WORLD_BAKE=tam_gioi_slice` set at User level** (this machine). It silently bakes
   and stops the server for *any* `runServer`/`runGameTest`/`build`, which corrupts test runs.
   Owner: `[Environment]::SetEnvironmentVariable('TNTD_WORLD_BAKE',$null,'User')`, then reopen
   the shell. (Not changed here — machine/user env is out of scope.)
2. **Hub anchor drift** (from Prompt 1, still open): `ground()` takes the anchor from the
   heightmap top, so re-baking an already-baked world stacks a new hub 13 blocks higher; the QA
   clone already holds 6 stacked hub layers. A3 did not touch this (it would break the
   RealmPortals/manifest contract). Owner decision needed: reuse `hubAnchor` from the manifest,
   or bake only onto never-baked worlds.
3. **`RealmInteriorBaker.buildArenaAndMarket` hardcodes `y = 141`** → floating road strip at
   y=141 on any world whose anchor ≠ 141 (212 blocks measured in the clone).
4. **Hub visual runtime + vanilla peer still NOT TESTED.** Owner must launch a **new** QA
   profile with rc2 on a **fresh** clone, capture in-game screenshots, then connect a real
   vanilla 1.21.11 client for the peer gate.
5. **VFX runtime still NOT TESTED** in a client: simultaneous-cast readability, tick cost,
   clutter, and the 28 cosmetic lightning bolts per cast deserve a live look.
6. **`SkillVfx.java` is dead code** (no callers) — pre-existing, out of scope.
7. **251 walkable plaza cells remain below block-light 8** (lowest 1, at `(±8,-9)` under the
   towers) after A3 removed all light-0 cells. Cosmetic; needs a decision about adding lights
   at the tower feet (the tower columns cannot be lit from inside).

## 7. Rollback path

| What | Where |
|---|---|
| Pre-edit checkpoint (WorldBaker, HubGeometryContractTest, WukongUltimateVfx, SkillEngine, WukongUltimateVfxTest + A3 JAR + `MANIFEST_SHA256.txt`) | `BACKUPS\TNTD_VISUAL_QUALITY_A3\PRE_EDIT_CP_20261218-121818` |
| Post-edit checkpoint (same set + `RaceOtherGameTests.java` + rc2 build JAR) | `BACKUPS\TNTD_VISUAL_QUALITY_A3\POST_A3_CP_20261218-125753` |
| Prompt 1 checkpoints (unchanged) | `BACKUPS\TNTD_VISUAL_A3\PRE_EDIT_CP_20261218-031528`, `…\POST_A3_CP_20261218-113420` |
| Restore = copy the 6 source files from PRE_EDIT_CP back over `PROJECTS\ThieuNienTayDu\src\…`, then `gradlew --offline clean build` | — |
| QA clone before any bake | `BACKUPS\WORLDS\TNTD_RADMIN_WORLD_A2_QA_pre_a3_bake_20261218-020244` |

## 8. Candidate for owner review

`C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\STAGING\ThieuNienTayDu-1.0.0-visual-quality-a3-rc2.jar`
802,852 B — SHA-256 `C8B5CD25BEF847401562F56902BEB831C221E283BE0AE460F931E670C9182CEF`

Not installed anywhere: the real instance still has P13 (`38A6EAE4…`), the QA profile still has
A2 (`3B6FDB95…`), the original world is byte-identical (`908F3AF4…`), and Prompt 1's
`visual-hub-a3-rc1.jar` (`FD50DEAE…`) is untouched.

