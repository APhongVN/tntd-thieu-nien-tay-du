# PROMPT2_AUDIT_FIX_QA_REPORT.md — TNTD Prompt 2 (2026-12-19)

Independent audit of Prompt 1 + direct fixes + real client/vanilla-client QA.
Scope: workspace `TNTD_WORKSPACE`, source `PROJECTS/ThieuNienTayDu` (@`3fcd00d`, dirty tree preserved),
candidate `STAGING/ThieuNienTayDu-1.0.0-prompt2-rc1.jar` (NOT installed in primary).

## A. Prompt 1 verified independently

| Claim | Verified? | Evidence |
|---|---|---|
| Candidate prompt1-rc1 SHA `D71EB2…` 844,221 B | YES (hash re-computed) | file hash matches |
| Primary TNTD `38A6EAE4…`, TntdBackup `8E494DF3…` unchanged | YES | re-hashed before/after |
| JUnit 135 / GameTest 12 | YES (re-ran at start: 135/135, 12/12) | build logs |
| `VanillaMenu` rewritten to `openHandledScreen` | YES — **but it had a P0 regression** (D-01) | bytecode + live QA |
| Heart pack per-player send | PARTIAL — **ordering race**: pack server started AFTER the join | live log 02:35:06 join / 02:35:07 pack |
| Cooldown persistence / combat-logout / /lp store | YES (source + unit) | source + tests |

## B. Snapshot (2026-12-19 02:11 +07:00)

- Branch `release/v1.0.0-stabilization` @ `3fcd00d`; 101 dirty entries before this session (preserved).
- Processes: 1 Gradle daemon (25392), no MC client. `TNTD_WORLD_BAKE=tam_gioi_slice` still User-scope (owner).
- PRE checkpoint: `BACKUPS/PROMPT2_20261219-022402/PRE/MANIFEST_SRC_SHA256.txt` (142 files).
- QA profiles (copies; primary untouched): `TNTD_P2_QA_20261219` (candidate+fabric-api),
  `TNTD_P2_VANILLA_QA_20261219` (fabric-api only, **no TNTD**).
- QA worlds: `TNTD_P2_QA_WORLD` (copy), dedicated `run/world_p2_srv` (copy). Original world 63 files intact.

## C. Architecture delta discovered this session

- Manager init was lazy on FIRST TICK; JOIN can fire first (02:35:06 vs 02:35:07). Now `ensureServerInit`
  is called from tick AND JOIN.
- NPC maintenance ran EVERY TICK with an unclosed manifest reader + full-world Villager scan → ~20 s stalls
  (`Can't keep up! 4510ms / 90 ticks`). Now 100-tick cadence, reader closed.
- Boss/chest world-events fired on first tick → now first cycle starts at init.
- Join chat order: welcome panel first, then story quest (+4 s) and pet (+4.5 s).

## D. Defects (P0–P3)

| ID | Sev | Defect | Evidence | Status |
|---|---|---|---|---|
| D-01 | **P0** | Prompt 1 `VanillaMenu` passed `rows=0` to `GenericContainerScreenHandler` → `addInventorySlots` adds zero container slots; client shows GENERIC_9X{rows} but slots are the player inventory; icons never render; slot ids off by 9*rows | bytecode loop `i<rows`; affected ALL migrated vanilla GUIs | **FIXED** (`rows`); 2 new GameTests (`VanillaMenuGameTests`) |
| D-02 | P1 | Heart-pack server started on first tick AFTER the JOIN → pack never sent on first join | live log 02:35:06 / 02:35:07 | **FIXED** via `ensureServerInit` from JOIN; verified 02:57:29 pack started BEFORE join |
| D-03 | P1 | Manifest reader leaked an fd every tick | `Files.newBufferedReader` unclosed | **FIXED** try-with-resources |
| D-04 | P1 | NPC maintenance every tick (I/O + full-world scan) → stalls every ~20 s (6× in 2 min, up to 11.3 s) | live log | **FIXED** 100-tick cadence; re-run **0 stalls** |
| D-05 | P1 | Join chat flood: quest+pet+welcome+chest+boss in 1 s (20 lines) | live log 02:35:07–08 | **FIXED** (welcome first; grace periods); re-run 10 lines, welcome first |
| D-08 | P1 | Vanilla pack prompt: decline → hearts stay; acceptance is manual | screenshot + ConfirmScreen bytecode | documented; `required=false` intentional |
| D-09 | P2 | Heart pack only on `127.0.0.1` (loopback) | design | documented + `-Dtntd.heartPackUrl` (BLK-07) |
| D-10 | P2 | `panda-anti-exploit` crash — not re-tested (excluded from QA copy) | prior report | NOT TNTD |
| D-12 | P3 | `/time set noon` rejected in QA copy (cheats off) — QA method note | live log | noted |

## E. Security / anti-cheat (this wave)

- Server-side verified: `VanillaMenu` consumes clicks (no item movement), 150 ms rate limit; admin = permission
  level 2 (never name/IP/UUID); `/hero reset` admin-only; `/lp` atomic; cooldowns persist; combat-logout clamp persisted.
- Not claimed: no absolute anti-cheat; movement/reach/autoclick/xray NOT covered by TNTD. No external anti-cheat added.
- False positives: none new; rate limits short and per-player.

## F. Mod manifest (QA profiles)

| Profile | Files | SHA-256 prefix | Role |
|---|---|---|---|
| primary | ThieuNienTayDu-1.0.0.jar | 38A6EAE4 | untouched (P13) |
| TNTD_P2_QA_20261219 | candidate + fabric-api | 3D311C5C / BDFF7FD7 | QA |
| TNTD_P2_VANILLA_QA_20261219 | fabric-api only | BDFF7FD7 | vanilla-client QA |

## G. Observed map/gameplay/VFX/onboarding

- Onboarding (fresh player `NewPlayerP2`, QA world copy): before 20 chat lines (quest complete, pet, welcome,
  drop-chest, boss) → after 10 lines, **welcome panel first** with `[ 🎮 MỞ ĐÀI THIÊN MỆNH ]`, quest at +4 s,
  pet at +4.5 s, no boss/chest banners. Tick stalls: 6 → **0**.
- Vanilla client (no TNTD) on dedicated server: prompt shown; with server policy accepted (`acceptTextures=1`)
  pack downloaded (14,252 B, sha1 `7fb05eef…`), reload list contains
  `server/00000000/7a1e7d2c-4f0b-4b6e-9a39-2f2a0c6b9d11`, **HUD heart pixels = 0** vs control singleplayer 13.
- VFX and map visuals: NOT re-observed this wave → NOT-TESTED.

## H. Changes

`gui/VanillaMenu.java` (rows fix); `gametest/VanillaMenuGameTests.java` (new, 2 tests);
`resources/fabric.mod.json` (register gametest); `events/ModEvents.java` (`ensureServerInit`, 100-tick NPC cadence,
join order, delayed story_arrive); `world/RealmInteriorBaker.java` (close reader);
`systems/BossManager.java` + `systems/ChestEventManager.java` (first cycle at init).
Rollback: `BACKUPS/PROMPT2_20261219-022402/PRE/MANIFEST_SRC_SHA256.txt`; nothing committed.

## I. Tests / evidence

- JUnit **135/135**; GameTest **14/14**; `clean build` SUCCESS; JAR 847,247 B `3D311C5C74EAFE3B1E239B27EDF0CDE5449034029A792CB4B34A0779FB8FF214`.
- Client QA screenshots/logs: `TEST_RESULTS/P2_QA_20261219/` (01–33, logs in instance `logs/`).
- Candidate staged: `STAGING/ThieuNienTayDu-1.0.0-prompt2-rc1.jar` (same hash).

## J. Six-layer scorecard

| Domain | L1 | L2 | L3 | L4 | L5 | L6 |
|---|---|---|---|---|---|---|
| VanillaMenu | SOURCE+UNIT+GAMETEST | UI text | SOURCE+GAMETEST | click-consume tested | per-player handler | 2 gametest; CLIENT click not re-observed |
| Onboarding join | **CLIENT-RUNTIME** | welcome first | SOURCE | — | 0 stalls | log+screenshots |
| Heart HUD | **VANILLA-CLIENT** | ActionBar readout | perm-level admin exemption | decline=no pack | loopback only | reload list + pixel count |
| Cooldown/combat-logout | SOURCE+UNIT | — | SOURCE+UNIT | relog bypass closed | persisted | unit; runtime NOT-TESTED |
| Perf | **CLIENT-RUNTIME** 0 stalls | — | — | — | 5 s cadence | live log |
| Map/VFX | NOT-TESTED | — | — | — | — | — |

## K. Owner next actions

1. Clear User env `TNTD_WORLD_BAKE` (BLK-06).
2. Manual vanilla-client session to accept the pack prompt by hand (another proof path).
3. LAN/remote peers: host zip + `-Dtntd.heartPackUrl=<url>` (BLK-07).
4. Review + install `STAGING/…prompt2-rc1.jar` (back up primary first).

