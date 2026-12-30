# FINAL_EVIDENCE_MANIFEST.md — TNTD Visual Quality A3 (Prompt 2)

Generated 2026-12-18 (Bangkok). All hashes are SHA-256, computed from the files on disk at the
end of the audit. Paths are relative to
`C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE`
unless absolute.

## 1. Source changed by this audit (6 files)

| File | Size (B) | SHA-256 |
|---|---|---|
| `PROJECTS\ThieuNienTayDu\src\main\java\A_TNTD\rpg\world\WorldBaker.java` | 61,824 | `50F2691FBDFC0111D98BB6C1E9D1250D063B3B20C5756B9D29DFA3D24F183385` |
| `PROJECTS\ThieuNienTayDu\src\test\java\A_TNTD\rpg\world\HubGeometryContractTest.java` | 12,618 | `9225589B23D1CEEE9E2B5DD2E68CB3664002B9C1BA28163190C585479D0C75B6` |
| `PROJECTS\ThieuNienTayDu\src\main\java\A_TNTD\rpg\skills\WukongUltimateVfx.java` | 4,863 | `D4E39405CE54835A930DEA61C50E17357B40EA5B31C9DCF063B4C6084AF0824F` |
| `PROJECTS\ThieuNienTayDu\src\main\java\A_TNTD\rpg\skills\SkillEngine.java` | 78,104 | `86964BCC9EBB0D35C56165FA0D259A24D116E08450A934738C04D9A2483E5185` |
| `PROJECTS\ThieuNienTayDu\src\test\java\A_TNTD\rpg\skills\WukongUltimateVfxTest.java` | 4,039 | `AF6636C2DBD6D9871176156000BC0A339DE0513C8539DBCF5262473950E2B6AA` |
| `PROJECTS\ThieuNienTayDu\src\main\java\A_TNTD\rpg\gametest\RaceOtherGameTests.java` | 7,655 | `530E276E3D6635D5190B246BAF0B2E98159D1D16F03DF23507D67C600616230C` |

Pre-edit hashes (from `BACKUPS\TNTD_VISUAL_QUALITY_A3\PRE_EDIT_CP_20261218-121818\MANIFEST_SHA256.txt`):
WorldBaker `B4D1015B…`, HubGeometryContractTest `A83EA4D5…`, WukongUltimateVfx `9A4B6E94…`,
SkillEngine `CAC89533…`, WukongUltimateVfxTest `41EAB0DD…`, RaceOtherGameTests unchanged
(not in the pre-edit checkpoint because it was only touched after the audit found the racy
assertion — its pre-edit content is the A3 baseline already captured by Prompt 1's
`POST_A3_CP_20261218-113420` tree).

## 2. Candidate produced

| Item | Value |
|---|---|
| Path | `STAGING\ThieuNienTayDu-1.0.0-visual-quality-a3-rc2.jar` |
| Size | 802,852 B |
| SHA-256 | `C8B5CD25BEF847401562F56902BEB831C221E283BE0AE460F931E670C9182CEF` |
| Equals build output? | yes — `PROJECTS\…\build\libs\ThieuNienTayDu-1.0.0.jar` same size + hash |
| Entries / `assets/` | 236 / **0** |
| Only metadata file | `fabric.mod.json` |

## 3. Preserved artefacts (re-verified after all work)

| Artefact | Size (B) | SHA-256 | Status |
|---|---|---|---|
| `RELEASES\ThieuNienTayDu-1.0.0-P13-unified-rc1.jar` | 797,597 | `38A6EAE4653030F82E4D3EB1B812A65CC1C16776EFAF739251DF60B06256A661` | **unchanged** |
| `..\mods\ThieuNienTayDu-1.0.0.jar` (real instance, P13) | 797,597 | `38A6EAE4…A661` | **unchanged** |
| `STAGING\ThieuNienTayDu-1.0.0-visual-hub-a1-rc1.jar` | 798,372 | `818463B079E73B0BA5B53F27B7A4A8E208D0ADDCDFBD2683BEAEDCC8FD1E0417` | **unchanged** |
| `STAGING\ThieuNienTayDu-1.0.0-visual-hub-a2-rc1.jar` | 798,394 | `3B6FDB95115B46C3DBB79E4DB55737D9ACCD85D98FDF84C8F4A00FE2CF17C006` | **unchanged** |
| `STAGING\ThieuNienTayDu-1.0.0-visual-hub-a3-rc1.jar` | 800,492 | `FD50DEAEA9816A79C499293FB761044E74F95EB9EA0F6A8A1AE172A6473825B0` | **unchanged** |
| QA profile `…\mods\ThieuNienTayDu-1.0.0.jar` | 798,394 | `3B6FDB95…7C006` | **unchanged** (still A2) |
| `..\saves\TNTD_RADMIN_WORLD` (63 files) | — | manifest `908F3AF4B35816F5…` | **diff 0** before → after |
| QA clone `TNTD_RADMIN_WORLD_A2_QA` (63 files) | — | identical to pre-a3 backup | **not baked** by this audit |

`original_world_hash_BEFORE.txt` and `original_world_hash_AFTER.txt` both hash to
`908F3AF4B35816F5DF90F49B8C5F74AD3ED31B9B350711486113079E90BD1F4A` — identical content.

## 4. Git state (unchanged by this audit)

Branch `release/v1.0.0-stabilization`, HEAD `3fcd00d`,
`git status --porcelain` = 96 lines (47 modified / 5 deleted / 44 untracked) before and after.
No reset, no clean, no commit, no checkout. `git_status_after.txt` SHA-256
`312879E5DE46411186783185CDB0F6365F5ECFAB4CF278CF1E4CB240E20BDE77`.

## 5. Logs and probe outputs (this session)

| File | Size (B) | SHA-256 |
|---|---|---|
| `PROJECTS\…\p2_clean_build.log` | 17,271 | `73BB67384CC1084E1B89C13252EFA39620B5BEEE361E2D9A3E1E89013F749F26` |
| `PROJECTS\…\p2_gametest6.log` (final: `All 10 required tests passed :)`) | 18,083 | `D99F6C39E363F258F08FA64DF33BA98407E6BE3FA8FFF5C5A6BA4A8713B7BE62` |
| `PROJECTS\…\p2_bake.log` (final A3 bake, edit counts identical to Prompt 1) | 8,281 | `4FDDB100CF0DED7D9F2DD9CECF1F2B74A632E9589905E7017E62BE74BE2BE26A` |
| `PROJECTS\…\p2_test2.log` (final JUnit run) | 454 | `8649D9D2EB9DF49304CFD85BE12F1DFD1D2A029CD25020B92C37AA85F28200F9` |
| `TEST_RESULTS\VISUAL_QUALITY_A3\p2_bake_accept.txt` | 3,086 | `F1BBDA0D7F8FCC913F01AADFBA09D49EA4FFB7FD149B9F8266A239D900127A6E` |
| `TEST_RESULTS\VISUAL_QUALITY_A3\original_world_hash_AFTER.txt` | 6,091 | `908F3AF4B35816F5DF90F49B8C5F74AD3ED31B9B350711486113079E90BD1F4A` |
| `TEST_RESULTS\VISUAL_QUALITY_A3\git_status_after.txt` | 9,006 | `312879E5DE46411186783185CDB0F6365F5ECFAB4CF278CF1E4CB240E20BDE77` |

Intermediate failure logs kept on purpose (they are the evidence for §2.3 of the audit):
`PROJECTS\…\p2_gametest.log` (assertion: wukong pilot displays leaked),
`p2_gametest2.log` (assertion: temp display reference leaked),
`p2_gametest3..5.log` (my own compile errors while adding `BlockPos` qualification, UTF-8 BOM
from a PowerShell `Set-Content -Encoding UTF8`, and a `Vec3d` wrapping error — all fixed),
`p2_compile.log`, `p2_build.log`.

## 6. Probe / analysis scripts (this session)

| File | Purpose |
|---|---|
| `TEST_RESULTS\VISUAL_QUALITY_A3\tools\vfx_budget.py` | counts generic `nova()` vs pilot particle calls from source constants |
| `TEST_RESULTS\VISUAL_QUALITY_A3\tools\vfx_after.py` | before/after budget of the ownership fix (2269 → 903 calls, −60.2 %) |
| `TEST_RESULTS\VISUAL_QUALITY_A3\tools\world_diff.py` | 40,500-cell block diff of two baked worlds (1 diff = a chest) |

Re-used Prompt 1 probes (read-only, unchanged, in
`TEST_RESULTS\VISUAL_HUB_A3_QA_20261218\tools\`): `region_probe.py`, `a3_accept.py`,
`defect_probe.py`, `occupancy_probe.py`, `darkcells.py`, `hub_audit.py`, `level_probe.py`,
`voxel_grid.py`, `voxel_ray.py`, `render_views.py`.

## 7. World clones created for this audit (inside `PROJECTS\…\run\`, gitignored)

| Dir | Origin | Purpose |
|---|---|---|
| `run\world_a3_verify` | clone of QA clone (Prompt 1) | Prompt 1's verified A3 bake — reference for the diff |
| `run\world_p2_verify` | clone of QA clone | this audit's re-bake with rebuilt source |

Neither is a deliverable; both may be deleted by the owner. `run\server.properties` currently
points `level-name=world_p2_verify` — see blocker 1 in the audit before any further `runServer`.

