# VISUAL_QUALITY_A3_FINAL_HANDOVER.md — TNTD visual slice, both prompts

Date: 2026-12-18 (Bangkok). Covers **Prompt 1** (Visual Hub A2→A3) and **Prompt 2**
(independent audit + VFX branch). Full detail: `TEST_RESULTS\VISUAL_QUALITY_A3\FINAL_AUDIT.md`
and `…\FINAL_EVIDENCE_MANIFEST.md`; Prompt 1 detail stays in
`TEST_RESULTS\VISUAL_HUB_A3_QA_20261218\VISUAL_HUB_A3_REPORT.md`.

## 1. What each prompt produced

| | Prompt 1 | Prompt 2 |
|---|---|---|
| Focus | hub only (bake + geometry + wayfinding) | independent re-audit of both branches + Wukong VFX |
| Source change | `WorldBaker`, `HubGeometryContractTest` | `WukongUltimateVfx`, `SkillEngine`, `WukongUltimateVfxTest`, `RaceOtherGameTests`, `WorldBaker` (constants wiring), `HubGeometryContractTest` |
| Candidate | `STAGING\…visual-hub-a3-rc1.jar` 800,492 B `FD50DEAE…3825B0` | `STAGING\…visual-quality-a3-rc2.jar` 802,852 B `C8B5CD25…182CEF` |
| Tests at end | 83 JUnit / 9 GameTest | **86 JUnit / 10 GameTest** |
| Runtime bake | `tam_gioi_slice` on clone, 14195 edits | re-bake identical (14195 edits, 1/40500 cell diff = a chest) |

Prompt 1's handover filenames (`DOCUMENTATION\VISUAL_QUALITY_A3_HANDOVER.md`,
`TEST_RESULTS\VISUAL_QUALITY_A3\REPORT.md`, `EVIDENCE_MANIFEST.md`) **never existed**; Prompt 1's
real artefacts are the A3 hub report, its findings file and the A3 checkpoint. This handover is
the first file at the path Prompt 2 asked for; the two Prompt 2 report names requested were
created as `FINAL_AUDIT.md` / `FINAL_EVIDENCE_MANIFEST.md` **inside** `TEST_RESULTS\VISUAL_QUALITY_A3`.

## 2. Defects found and fixed in Prompt 2 (each had evidence first)

1. **Hub contract tests were vacuous.** Five `GATEWAY_*` constants existed only as declarations;
   the builder used inline literals, so those assertions could never fail. Fixed: builder now
   reads the constants; tests read the constants; two behaviour-shaped tests added.
2. **A hub test asserted the bug it was meant to catch.** `gateOpeningStaysClearForInteraction`
   still asserted `openBottom = 2` while A3 had deliberately lowered the opening to `dy=1`
   (the "must jump through the gate" defect). Fixed: reads the real constants.
3. **Wukong ultimate signature was drowned.** Measured 2,225 generic particle calls per cast vs
   44 for the signature (1.94 %); `Fx.star3D` alone was 1,305 (58.7 %), and the generic
   `EXPLOSION_EMITTER` + second `helix` duplicated the pilot's own ring/helix/staff. Fixed with
   an ownership switch: `nova()` skips only those duplicated *ultimate extras* for this skill →
   **2,269 → 903 particle calls per cast (−60.2 %)**, signature share 1.94 % → 4.87 %.
   Gameplay untouched (damage, drain, knockback, status effects, 28 cosmetic bolts).
4. **GameTest display-leak test was order-dependent** (exact process-wide counter + spawn at
   absolute origin). It failed as soon as a second display test existed. Both tests now assert
   position-scoped entity removal; a new GameTest proves 2 **overlapping** casts clean up.

## 3. Scorecard (short form)

| Gate | Hub | VFX |
|---|---|---|
| Geometry / budget from source + block data | **PASS** | **PASS** (29 displays ≤ 96) |
| Behaviour test in a live world | **PASS** (block diff + GameTest suite) | **PASS** (new cleanup/budget GameTest) |
| Visual runtime (in-game screenshots) | **NOT TESTED** | **NOT TESTED** |
| Performance measurement | **NOT TESTED** | **NOT TESTED** (only source counts) |
| Vanilla peer | **NOT TESTED** | n/a (same client-side burden: none) |
| Regression | **PASS** (86 JUnit, 10 GameTest, clean build) | **PASS** |
| Preservation of P13 / world / old candidates | **PASS** | **PASS** |

No PASS above is inferred from prose: each line names the run that produced it
(`FINAL_AUDIT.md` §3/§4, `FINAL_EVIDENCE_MANIFEST.md` §5).

## 4. Blockers the owner must clear

1. **`TNTD_WORLD_BAKE=tam_gioi_slice` is set at User level** on this machine — every
   `runServer`/`runGameTest`/`build` silently bakes and stops the server. Clear it:
   `[Environment]::SetEnvironmentVariable('TNTD_WORLD_BAKE',$null,'User')`.
2. **Hub anchor drift** (Prompt 1, open): re-baking a baked world stacks a new hub 13 blocks
   higher; the clone already holds 6 layers. Needs a design decision (reuse manifest anchor, or
   bake only onto virgin worlds).
3. **`RealmInteriorBaker` hardcodes `y = 141`** → floating road strip on any other anchor.
4. **Visual runtime + vanilla peer gates**: launch a NEW QA profile with rc2 on a FRESH clone,
   capture screenshots (F2), then connect a real vanilla 1.21.11 client.
5. **VFX live check**: readability of overlapping casts, tick cost, and the 28 cosmetic
   lightning bolts per cast.

## 5. Rollback and preservation

Checkpoints: `BACKUPS\TNTD_VISUAL_QUALITY_A3\PRE_EDIT_CP_20261218-121818` (before edits) and
`…\POST_A3_CP_20261218-125753` (after, incl. rc2 JAR + `MANIFEST_SHA256.txt`); Prompt 1's
`BACKUPS\TNTD_VISUAL_A3\*` untouched. Original world byte-identical (`908F3AF4…`), P13 JAR
unchanged (`38A6EAE4…`), A1/A2/A3-rc1 candidates unchanged, QA profile still on A2, git
worktree 47/5/44 unchanged (no reset/clean/commit).

## 6. Candidate for owner approval

`…\TNTD_WORKSPACE\STAGING\ThieuNienTayDu-1.0.0-visual-quality-a3-rc2.jar`
802,852 B — SHA-256 `C8B5CD25BEF847401562F56902BEB831C221E283BE0AE460F931E670C9182CEF`
(236 entries, `assets/` = 0, vanilla blocks only, no client dependency).

Not installed into the real instance or the QA profile — owner decides.
