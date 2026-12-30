# VISUAL_HUB_A4_PROMPT1_HANDOVER.md — TNTD Visual Hub A4, Prompt 1

Date: 2026-12-18 (Bangkok). Full detail and evidence: `TEST_RESULTS\VISUAL_HUB_A4\PROMPT1_REPORT.md`.

## 1. What Prompt 1 delivered

Two open world-bake defects from A3 are fixed in source, tested, verified on real saved block
data of scratch worlds, and staged as a separate candidate:

| # | Defect (A3, open) | Fix | Proof |
|---|---|---|---|
| E1 | Re-baking an already baked world re-derived the anchor from the heightmap → the hub was rebuilt **13 blocks higher** and stacked (five layers measured in the QA clone) | `BakeAnchorPolicy` + `WorldBaker`: manifest is read first; a stored `hubAnchor` is reused forever; a missing/corrupt/mismatching manifest on a world that already holds hub blocks **fails closed before a single block is written**; the manifest is merged (portal/realm/spawn/NPC fields kept) and written atomically only after success | bake ×2 after restart on 3 scratch worlds (anchors 105 / 67 / 63) — one hub layer each, 0 differences except stair `shape` + a random chest; s3/s4 (manifest deleted / truncated) → BLOCKED with **0 block diff**; s5 foreign fields kept |
| E2 | `RealmInteriorBaker.buildArenaAndMarket()` hardcoded `ay = 141` → roads and slabs floated on any world whose anchor ≠ 141 | elevation comes from the hub anchor (`arenaBaseY(hubAnchor)`, hub-relative by the P8 spec / `NpcManager.EXPANSION_NPC_SPECS`); the east/west roads now reach the structures (they stopped 2-6 blocks short); a downward-scan foundation supports every slab column, terrace, pavilion, vault, corner post and the entry carpet | `arena_market` baked at anchors 105 and 67: **0 floating cells** in all 7 regions, roads continuous x=10..92 / x=-112..-11, centre block at the anchor Y, **no block at y=141** |

## 2. Status per discipline (do not merge into one "PASS")

| Discipline | Status |
|---|---|
| IMPLEMENTED | E1 + E2 in source (`BakeAnchorPolicy` new, `WorldBaker`, `RealmInteriorBaker`, `fabric.mod.json`) |
| COMPILED | `gradlew --offline compileJava compileTestJava` BUILD SUCCESSFUL |
| TESTED | JUnit **110/110** (was 86; +22 A4 tests, `HubGeometryContractTest` 17/17), GameTest **12/12** (was 10; 2 new live-world A4 tests), `clean build` runs both and is green |
| WORLD-BLOCK-VERIFIED | anchor persistence across restart, no stacking, manifest merge, fail-closed on missing/corrupt manifest, arena/market at two anchors without floating, portals intact |
| IN-GAME-VISUAL-VERIFIED | **NOT TESTED** — no client was launched; nothing here claims a visual PASS |

## 3. Candidate for Prompt 2 audit

`STAGING\ThieuNienTayDu-1.0.0-visual-hub-a4-anchor-rc1.jar`
814,901 bytes — SHA-256 `5B1A8B811D354B51EC1804E521AD1276E278380C9168B9DE9B871DCE9004987B`
(240 entries, `assets/` = 0, vanilla block states only).
Not installed anywhere. P13 (`38A6EAE4…A661`), A1, A2, A3-rc1, A3-rc2, A3-rc3 untouched.

## 4. Evidence map

| Artefact | Path |
|---|---|
| Report | `TEST_RESULTS\VISUAL_HUB_A4\PROMPT1_REPORT.md` |
| Logs (25) | `TEST_RESULTS\VISUAL_HUB_A4\logs\` — compile ×6, test ×2, gametest ×4, clean build, bake s1/s2/s6 (pass1+pass2), arena ×3, s3/s4/s5 |
| Probe tools | `TEST_RESULTS\VISUAL_HUB_A4\tools\` (`a4_probe.py`, `a4_runs.py`, `a4_layers.py`, `a4_support.py`, `a4_arena_probe.py`, `a4_classify_diff.py`) |
| Manifests before/after | `s1|s2|s6_manifest_after_bake1/2.json`, `s5_manifest_after_merge.json` |
| Block diffs | `block_diff_s6_after_bake2_raw.txt` (pure re-bake: 8 cells), `block_diff_s1/s2_after_bake2.txt` (+ arena roads) |
| Layer histograms | `layers_s1.txt`, `layers_s2.txt`, `layers_s6.txt` (one layer each) |
| Support probes | `support_s1_105.txt`, `support_s2_67.txt` (0 floating) |
| Arena probes | `arena_probe_s1_105.txt`, `arena_probe_s2_67.txt` |
| Baseline preservation | `original_world_BEFORE/AFTER.txt` (0 diff, 63 files), `baseline_STAGING_BEFORE/AFTER.txt`, `server.properties.BEFORE_A4.txt` |
| PRE checkpoint | `BACKUPS\VISUAL_HUB_A4\PRE_PROMPT1_20261218-191736\` |
| POST checkpoint | `BACKUPS\VISUAL_HUB_A4\POST_PROMPT1_20261218-204820\` |
| Scratch worlds (kept) | `PROJECTS\ThieuNienTayDu\run\world_a4_s1|s2|s6|s3_nomanifest|s4_corrupt|s5_merge` |

## 5. What Prompt 2 should check first

1. Re-run `gradlew --offline clean build` with `TNTD_WORLD_BAKE` cleared **in the child
   process** and confirm JUnit 110 / GameTest 12 (the task set runs GameTest automatically).
2. Re-bake `tam_gioi_slice` twice on a FRESH scratch world (never the original world, never
   `world_p1b_verify`, never an already stacked clone) and confirm `source=manifest` on the
   second run + one `polished_andesite` layer.
3. Delete/corrupt the manifest of a baked scratch copy and confirm BLOCKED with a 0 block diff.
4. Bake `arena_market` on a world whose anchor ≠ 141 and confirm the slab sits at the anchor
   Y with no gap underneath.
5. Verify `RealmPortals` offsets are still `(0,±19) (±19,0) (19,19)` and the cores at cy+6.
6. Decide the two open items: the pre-existing road/lane-mouth overlap at x=±14/±16, and the
   User-scope `TNTD_WORLD_BAKE` variable the owner should clear.

## 6. Out of scope in this prompt (unchanged)

No VFX file, no `SkillEngine`/`WukongUltimateVfx`, no `ModEvents`, no `NpcManager`, no
`RealmPortals`, no `verify/` folder, no old checkpoint or candidate, no original world.
