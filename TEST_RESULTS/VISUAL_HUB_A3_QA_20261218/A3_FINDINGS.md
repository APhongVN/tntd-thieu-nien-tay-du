# VISUAL_HUB_A3 — Findings log (evidence first, before any source edit)

Date: 2026-12-18 (Bangkok). Working copy only: QA profile `TNTD_VISUAL_A2_QA_20261217`
+ world clone `TNTD_RADMIN_WORLD_A2_QA` (+ an isolated headless `run/world_a3_qa` copy).
Original world, P13 baseline JAR and the real instance were never opened or modified.

## 0. Baseline hash verification (before any action)

| Item | SHA-256 | Verdict |
|---|---|---|
| `STAGING\ThieuNienTayDu-1.0.0-visual-hub-a2-rc1.jar` | `3B6FDB95…7C006` | MATCH expected |
| `mods\ThieuNienTayDu-1.0.0.jar` (P13 baseline) | `38A6EAE4…A661` | MATCH expected |
| `PROJECTS\…\build\libs\ThieuNienTayDu-1.0.0.jar` | `3B6FDB95…7C006` | == A2 candidate |
| QA profile `minecraft\mods\ThieuNienTayDu-1.0.0.jar` | `3B6FDB95…7C006` | == A2 candidate |
| `saves\TNTD_RADMIN_WORLD` (63 files, 30,884,245 B) | per-file manifest `original_world_hash_BEFORE.txt` | recorded, re-checked at the end |
| QA clone `TNTD_RADMIN_WORLD_A2_QA` | 63/63 files identical to original | clone not yet baked |

`level.dat` spawn = `[0 129 0]` in both original and clone; manifest recipe = `realms`
(15/12/2026), `hubAnchor=0,141,0`.

## 1. A2 had NEVER been baked anywhere (evidence)

`tntd_data\bake_manifest.json` in the clone says `recipe: "realms"`. The saved hub layers
are the OLD (pre-A1) `buildHub`: deepslate-tile tower roofs, gold cross inlay on the plaza,
no eave/cornice, single 1-block race pads. Column (5,5) shows `polished_andesite` floors at
y = 63, 76, 89, 102, 115, 128 — i.e. **five stacked copies of the old hub**, each re-bake
lifting the hub 13 blocks because `ground()` derives the anchor from the heightmap top
(`anchor = topSolid + 1`, gate is 12 tall → +13 per bake).

Conclusion: the A1/A2 claim "idempotent (setBlockState deterministic)" is false in practice —
re-baking an already-baked world stacks a new hub on top of the old one.

## 2. Real runtime bake of the A2 candidate (isolated headless server)

`TNTD_WORLD_BAKE=tam_gioi_slice` + `gradlew runServer` on `run/world_a3_qa`
(copy of the QA clone). Log: `a3_a2_verify_bake.log`.

- `[WorldBaker] Recipe 'tam_gioi_slice' starting` … `cong_tam_gioi:14182` … `Bake complete`.
- `hubAnchor = 0,141,0`, `spawnAnchor = 0,141,0`, `campAnchor = 0,117,-74`.
- `[RealmInteriorBaker] env recipe 'tam_gioi_slice' not applied — no retry` (expected: that
  recipe belongs to WorldBaker).
- A2 geometry is confirmed **present** in the real world: calcite cornice at cy+11 spanning
  `cz-2..cz+2`, quartz stairs tier at cy+12, tower eave cap at dy=13 — the A2 eave fix is
  real (not floating: every stair has calcite directly beneath).

## 3. Defects found in the A2 bake (real block data, not guesswork)

| # | Observation (measured) | Impact |
|---|---|---|
| D1 | Spawn point written at `(0, cy+1, 0)` = `quartz_block` — the gate's bottom row | New player spawns **inside a solid block**. |
| D2 | Every `quartz_stairs` at cy+12 has `facing=north`. Vanilla `facing` = direction of the tall half. | **North eave inverted** (valley instead of slope). |
| D3 | Tower cap dy=13 flat (all `facing=north`); the sea lantern at `(px, cy+11, cz)` is sealed inside the hollow 3×3 interior | Silhouette flat; tower emits **zero** light. |
| D4 | Pad light `sea_lantern` placed **on top of** the mineral identity block at cy+1 | Race identity invisible. |
| D5 | `buildRoad` starts at `z = hubZ-2` (inside the plaza): overwrote the north lane tint, the north rim and the north cairn `(0, cy+1..2, cz-15)` | North lane has no colour cue; decor in the walk line. |
| D6 | Diagonal (Yêu Vực) lane written for t=3..14 → collides with pad grid (t≥11) and SE corner pillar `(14,14)` | Lane tint eaten; corner floor became nether bricks. |
| D7 | Realm gateways are a **solid 5×6 panel**; no floor outside the plaza | North road ends in a wall at z=-19 → camp unreachable on foot. |
| D8 | South `(0,19)` and SE `(19,19)` portals float over water with a 3-block gap from the rim | Portal proximity trigger can never fire. |
| D9 | 10 walkable plaza cells at block light **0** (e.g. `(-3,-2)…(3,-2)`, `(0,-2..-4)`), 354 cells < 8 | Hostile spawn possible; lanes read dark. |
| D10 | Gate opening starts at `dy=2`: a 1-block **sill** spans the 5-wide opening | Player must **jump** to pass the hub gate. |

## 4. A3 result (verified on a real bake — see VISUAL_HUB_A3_REPORT.md)

- spawn `[0 142 4]`, yaw `-180.0`, spawn cell air, calcite pad + gold centre.
- race pads: mineral visible at cy, `cy+1 = air`, sea lantern on the ring corner.
- eave stairs: `z=-2 → facing=south` (9), `z=+2 → facing=north` (9).
- tower cap ring uses 4 facings; inner roof `quartz_bricks`; 4 sea lanterns on outer faces.
- north lane tint restored (`quartz_bricks` at `z=-12..-14`); diagonal tint stops at `t=10`.
- realm gateways: `cy+1..cy+5 = air`, `cy+6` = realm lintel; aprons give walkable floor.
- block light: **0** walkable cells at light 0 (was 10); 251 cells still < 8.
- JUnit 83/83, GameTest 9/9 (`All 9 required tests passed :)`).
- Candidate `STAGING\ThieuNienTayDu-1.0.0-visual-hub-a3-rc1.jar`
  SHA-256 `FD50DEAEA9816A79C499293FB761044E74F95EB9EA0F6A8A1AE172A6473825B0`.

