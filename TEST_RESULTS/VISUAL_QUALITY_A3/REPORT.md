# REPORT.md — TNTD Visual Quality Slice (Prompt 1B: hub runtime QA + Wukong VFX)

Date: 2026-12-18 (Bangkok). Scope: Visual Hub runtime QA on a QA clone + Wukong ultimate
VFX vertical slice. Nothing was installed into the real instance.

> **Preflight note (important):** the baseline table in this task describes the **pre-A3**
> state. Disk has since advanced: `WorldBaker.java` is 61,824 B (`50F2691F…`), not 46,949 B
> (`F77A8F34…`), and `build\libs` + the QA profile are no longer `3B6FDB95…`. The source on
> disk matches the `POST_A3_CP_20261218-125753` checkpoint **exactly** (no unexplained
> drift), so the audit continued from the newer verified state instead of rewriting it.
> P13, A1, A2, the original world and `level.dat` all still match the table (§6).

## 1. Preflight (all verified before any write)

| Check | Result |
|---|---|
| P13 release & `mods\ThieuNienTayDu-1.0.0.jar` | `38A6EAE4…A661`, 797,597 B — **MATCH** |
| A1 candidate | `818463B0…0417`, 798,372 B — **MATCH** |
| A2 candidate & QA profile JAR | `3B6FDB95…7C006`, 798,394 B — **MATCH** |
| A3 rc1 / quality rc2 candidates | `FD50DEAE…` / `C8B5CD25…` — present, untouched |
| original world `level.dat` / manifest | `27D7D5FC…` / `96D0E9CB…` — **MATCH** |
| QA clone manifest | `96D0E9CB…` (still `recipe: "realms"`) |
| git | `release/v1.0.0-stabilization` @ `3fcd00d`, 96 porcelain lines (47 M / 5 D / 44 ??) |
| Minecraft/Prism processes | none running; foreground window = Chrome (another app) |
| `TNTD_WORLD_BAKE` | `tam_gioi_slice` set at **User** level (cleared per child process, see §7) |

## 2. Branch 1 — Visual Hub runtime QA (real bake, real block data)

Client launch was **not** performed: no Minecraft/Prism process was running, but the desktop
was occupied by another application and this task forbids sending input to it. So the hub was
verified through a **headless server bake on a fresh clone** (`run\world_p1b_verify`, copied
from the QA clone after snapshotting it to
`BACKUPS\WORLDS\TNTD_RADMIN_WORLD_A2_QA_pre_p1b_20261218-175200`).

Bake evidence (`p1b_bake.log`):

    [WorldBaker] World spawn relocated to BlockPos{x=0, y=142, z=4}
    [WorldBaker] Bake complete: [cong_tam_gioi:14195, road_hub_to_hoa_qua_son:2180,
      hoa_qua_son_camp:3945, spawn_relocation:1, region_portals:5481,
      hub_service_stands:20, hub_npcs:4] — stopping server to save

Edit counts are **identical** to the previously verified bake, and a 40,500-cell block diff
(`tools\world_diff.py`, x,z −22..22, y 139..158) against that bake shows **1 difference** — a
randomly spawned chest at `(-1,142,-11)`, not hub geometry. So the hub is unchanged and correct.

Verified from real blocks (`p1b_bake_accept.txt`):

| Contract | Measured |
|---|---|
| spawn cell `(0, cy+1, 4)` | `minecraft:air` (was a solid quartz block in A2) |
| spawn pad `(0, cz+4)` | calcite ring + gold centre at floor level |
| 8 race pads | mineral visible at `cy`, `cy+1 = air`, sea lantern on the ring corner |
| eave cornice `cy+11`, span `cz-2..+2` | calcite, continuous (supports the stair tier) |
| eave stairs `cy+12` | facing south on `z=-2`, north on `z=+2` (descend outward) |
| realm gateways `(0,±19) (±19,0) (19,19)` | `cy+1..cy+5 = air`, `cy+6 =` realm lintel block |
| walkable plaza block light | **0 cells at light 0**; histogram min 1, max 14 |

**Hub visual runtime = NOT TESTED** (no in-game screenshot). The 24 images in
`TEST_RESULTS\VISUAL_HUB_A3_QA_20261218\evidence_a2|evidence_a3` are offline renders of block
data, not screenshots, and are not claimed as visual PASS.

## 3. Branch 2 — Wukong ultimate VFX (source + tests)

**Defects found and fixed (each with evidence):**

| # | Defect | Evidence | Fix |
|---|---|---|---|
| V1 | The ultimate fired the dragon growl **twice** on the same tick/position: `if (slot == 4)` and `if (ult)` are the same condition (`ult = slot == 4`) | `SkillEngine` lines 323–324 | one growl (`if (ult)`, 1.2f/0.9f) |
| V2 | NOVA never marked `VfxSequence.Phase.IMPACT` — `VfxSequence.impact()` is projectile-only (`SkillEngine:950`), so every radial ultimate had IMPACT as an audit gap and its hit moment was visually identical to its cast moment (same tick) | `VfxSequence.gaps()` + grep of `VfxSequence.impact` callers | new `WukongUltimateVfx.impact(world, player, damageRadius)` fired from `nova()` at the tick the damage is applied |

The impact cue is **presentation only**: particles only (no entity, so it cannot leak a
display or create a hitbox), it marks `Phase.IMPACT` for the 6-phase audit, and it reads as a
**wide ground ring + 4-arm cross burst** (radius capped at 8.0 vs the 36-block damage field)
so it is distinguishable in shape from the narrow 2.0 cast halo. No damage, knockback,
status effect, cooldown, range or target chosen was touched.

