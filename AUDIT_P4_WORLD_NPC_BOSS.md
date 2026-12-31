# AUDIT P4 — WORLDS, NPC, BOSSES & VISUAL QA

**Audit time:** 2026-12-30 (UTC+7) · **Repository:** APhongVN/tntd-thieu-nien-tay-du  
**Branch / audit commit:** main / dac1318a06e73878c2ac39ba2fc681c487388ff0 · **GitHub access:** verified  
**P4 score:** **34/100** · **Confidence:** **MEDIUM**

## 1. Executive verdict

The source includes a five-world bootstrap with distinct names and environments, rank-gated realm travel, NPC definitions mapped to the newly named world folders, boss schedules, boss arena configuration, model integration hooks and entity cleanup. However, the central runtime mapping is inconsistent: RealmWorldBootstrap creates five independent worlds, but PhongWorld config still sets the hub and every realm's world field to the legacy world name. RealmService reads that config value and teleports to it. PhongBoss arena entries also all point to the same legacy world. NPC config, in contrast, points to world_hub and the five new world names. This makes the five-world topology **not wired end-to-end**.

Visual QA is the other major gap. The tracked client screenshot sets are from 2026-12-18 and focus on the hub; the later 2026-12-24 files sampled are probe/log artifacts, not current client proof for each realm, NPC or boss model. No evidence tied to the audited SHA demonstrates five-world navigation, NPC appearance or all five boss models in-game. A source file containing a model ID is not proof that the model renders correctly.

## 2. Inventory and sample limits

- Full Git tree: 2,977 entries / 2,670 blobs, not truncated.
- P4 owned-scope inventory: **505 blob files** across PhongWorld, PhongNpc, PhongBoss, Test Results and world-building documentation.
- Test Results subtree: 486 tree entries, **448 tracked file blobs**. The entire tree was inventoried, not every image/log read.
- Deep review: **14 primary artifacts** across world bootstrap/config/travel, NPC source/config, boss source/config and selected QA evidence.
- Older hub screenshot evidence dated 2026-12-18 is classified as OLD EVIDENCE. 2026-12-24 probe logs are not a substitute for current client screenshots.
- No live-server mutation or destructive testing was performed.

## 3. World matrix

| Realm | Bootstrap world | Environment | Config world value | Gate rank | Status |
|---|---|---|---|---:|---|
| Hoa Quả Sơn | world_hoa_qua_son | NORMAL | world | 1 | STATIC ONLY / MISMAPPED |
| Long Cung | world_long_cung | NORMAL | world | 3 | STATIC ONLY / MISMAPPED |
| Địa Phủ | world_dia_phu | NETHER | world | 5 | STATIC ONLY / MISMAPPED |
| Thiên Đình | world_thien_dinh | THE_END | world | 7 | STATIC ONLY / MISMAPPED |
| Tây Thiên | world_tay_thien | NORMAL | world | 9 | STATIC ONLY / MISMAPPED |

Bootstrap definitions and create-world call: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongWorld/src/main/java/vn/tntd/world/RealmWorldBootstrap.java#L38-L80. The travel service reads the configured world field at load and uses it to resolve teleport destination: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongWorld/src/main/java/vn/tntd/world/RealmService.java#L71-L107 and https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongWorld/src/main/java/vn/tntd/world/RealmService.java#L218-L239. The five realm entries in config all retain world: world: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongWorld/src/main/resources/config.yml#L1-L53.

The effect is material: world bootstrap may create five independent folders, but the realm navigation service is still configured to target the legacy shared world. The map matrix is not complete until bootstrap names, realm world IDs, gates, spawn locations, NPCs, nodes and boss arenas agree.

## 4. NPC matrix

The NPC config contains hub NPC entries in world_hub and five realm emissaries mapped to the five newly named world IDs:
- hub_huongdan, hub_tudao, hub_thuongnhan, hub_renluyen, hub_sukien, hub_dichchuyen, hub_kynang, hub_cholink use world_hub.
- hoaquason_su → world_hoa_qua_son.
- longcung_su → world_long_cung.
- diaphu_su → world_dia_phu.
- thiendinh_su → world_thien_dinh.
- taythien_su → world_tay_thien.

Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongNpc/src/main/resources/config.yml#L20-L149.

NpcService loads local skin-profile data and a bundled profile, has mannequin and villager fallback logic, creates TextDisplay/ItemDisplay decorations, attempts same-ID deduplication and has an automatic respawn task. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongNpc/src/main/java/vn/tntd/npc/NpcService.java#L86-L156, https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongNpc/src/main/java/vn/tntd/npc/NpcService.java#L599-L701 and https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongNpc/src/main/java/vn/tntd/npc/NpcService.java#L1035-L1068.

| NPC group | Code/config status | Client proof |
|---|---|---|
| Hub NPCs | Configured at world_hub | OLD EVIDENCE / no audit-SHA proof |
| Five realm emissaries | Configured at five generated world names | STATIC ONLY |
| Skin profile | Bundled/local profile loading exists | STATIC ONLY; no skin render proof |
| TextDisplay + icon | Reflection-backed entity decoration code exists | STATIC ONLY; no line-wrap/collision proof |
| Duplicate/restart recovery | Same-ID cleanup + periodic ensure path exists | STATIC ONLY; no restart client test for this SHA |

The presence of skin data or TextDisplay code does not prove correct visible skin, Vietnamese text layout, line width or entity height in-game.

## 5. Boss matrix

The config declares five boss schedules and named realms, but arena strings all use legacy world:
- Hỗn Thế Ma Vương — Hoa Quả Sơn, Monday, arena world,-600,142,-600.
- Đà Long — Long Cung, Wednesday, arena world,600,142,-600.
- Hắc Bạch Vô Thường — Địa Phủ, Friday, arena world,-600,142,600.
- Cự Linh Thần — Thiên Đình, Saturday, arena world,600,142,600.
- Đại Bằng Kim Sí Điểu — Tây Thiên, Sunday, arena world,0,142,-1400.

Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongBoss/src/main/resources/config.yml#L1-L58.

BossService reads arena config, has cleanup/despawn, telegraph and a BetterModel reflection hook that calls modelOrNull. This proves an attempted integration path, not a successful client render. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongBoss/src/main/java/vn/tntd/boss/BossService.java#L116-L145, https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongBoss/src/main/java/vn/tntd/boss/BossService.java#L177-L220, https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongBoss/src/main/java/vn/tntd/boss/BossService.java#L370-L425 and https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongBoss/src/main/java/vn/tntd/boss/BossService.java#L594-L630.

| Boss | Config world | Arena | Integration evidence | Client model evidence |
|---|---|---|---|---|
| Hỗn Thế Ma Vương | world | -600,142,-600 | STATIC ONLY | NOT TESTED |
| Đà Long | world | 600,142,-600 | STATIC ONLY | NOT TESTED |
| Hắc Bạch Vô Thường | world | -600,142,600 | STATIC ONLY | NOT TESTED |
| Cự Linh Thần | world | 600,142,600 | STATIC ONLY | NOT TESTED |
| Đại Bằng Kim Sí Điểu | world | 0,142,-1400 | STATIC ONLY | NOT TESTED |

## 6. Ten-criterion scorecard

| # | Criterion | Score | Verdict | Evidence | Main risk |
|---|---|---:|---|---|---|
| 1 | Five realm identity/independent world config | 3/10 | Contradictory wiring | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongWorld/src/main/java/vn/tntd/world/RealmWorldBootstrap.java#L38-L80; https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongWorld/src/main/resources/config.yml#L15-L46 | Five worlds are created but realm service points at world. |
| 2 | Rank gate/navigation/warps/spawn/RTP | 3/10 | Partial and mismapped | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongWorld/src/main/resources/config.yml#L1-L53; https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongWorld/src/main/java/vn/tntd/world/RealmService.java#L71-L107 | Gate ranks exist, but target world wiring is inconsistent. |
| 3 | Teleport warmup/cancel/destination safety | 5/10 | Static only | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongWorld/src/main/java/vn/tntd/world/RealmService.java#L218-L290 | Warmup and effects exist; current end-to-end safe destination test absent. |
| 4 | Teleport visual/audio feedback | 2/10 | Not visually verified | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongWorld/src/main/java/vn/tntd/world/RealmService.java#L239-L290 | Static particle/lightning code is not direct client evidence. |
| 5 | NPC config/source/stable IDs/skins/locations | 5/10 | Partial | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongNpc/src/main/resources/config.yml#L20-L149; https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongNpc/src/main/java/vn/tntd/npc/NpcService.java#L86-L156 | Static mapping; skin source/render not verified live. |
| 6 | NPC display/name/title/Vietnamese readability | 3/10 | Static only | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongNpc/src/main/java/vn/tntd/npc/NpcService.java#L599-L667 | No current screenshot for line length/collision/visibility. |
| 7 | NPC interactions/protection/dedup/restart | 5/10 | Partial | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongNpc/src/main/java/vn/tntd/npc/NpcService.java#L368-L570; https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongNpc/src/main/java/vn/tntd/npc/NpcService.java#L689-L701 | Code exists; runtime restart/chunk behavior unproven. |
| 8 | Five boss arenas/schedule/phase/leash/cleanup | 4/10 | Mismapped | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongBoss/src/main/resources/config.yml#L1-L58; https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongBoss/src/main/java/vn/tntd/boss/BossService.java#L277-L425 | All five arenas point to same legacy world. |
| 9 | Boss model references and client proof | 2/10 | Static only | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongBoss/src/main/java/vn/tntd/boss/BossService.java#L399-L425 | BetterModel lookup attempt is not rendered proof. |
| 10 | QA evidence currentness/reproducibility | 2/10 | Old/insufficient | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/TEST_RESULTS/VISUAL_HUB_A3_QA_20261218/VISUAL_HUB_A3_REPORT.md#L1-L80 | Available client screenshots are old hub evidence, not current five-realm QA. |

**P4 total: 34/100.**

## 7. Findings

### P4-F01 — HIGH — World bootstrap and travel configuration do not agree
**Confidence: HIGH.** Bootstrap creates the five named world folders, but the PhongWorld config still points the five realm definitions to world. RealmService resolves its destinations from that config. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongWorld/src/main/java/vn/tntd/world/RealmWorldBootstrap.java#L38-L80, https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongWorld/src/main/resources/config.yml#L15-L46 and https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongWorld/src/main/java/vn/tntd/world/RealmService.java#L71-L107.  
**Impact:** the independent realm worlds are not the actual destinations selected by the travel service. Realm gates, node placement and boss/NPC topology can disagree.  
**Safe validation:** on a disposable server copy, print each loaded Realm.world and resolve Bukkit.getWorld for all five; teleport a test account and verify destination world name.

### P4-F02 — HIGH — Every configured boss arena remains in the legacy world
**Confidence: HIGH.** Boss config uses world for all five arena entries even though each boss labels a different realm. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongBoss/src/main/resources/config.yml#L18-L53.  
**Impact:** boss fights do not occur in the independent realm worlds as designed.  
**Safe validation:** parse every boss arena string, assert expected world ID from an authoritative realm mapping, then spawn only in disposable staging.

### P4-F03 — MEDIUM — NPC world mapping is more current than realm mapping but is not runtime-proven
**Confidence: MEDIUM.** NPC config uses world_hub plus five generated realm IDs; source has skin-profile, mannequin fallback, TextDisplay/ItemDisplay and dedup paths. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongNpc/src/main/resources/config.yml#L20-L149 and https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongNpc/src/main/java/vn/tntd/npc/NpcService.java#L599-L701.  
**Impact:** NPCs may be configured for worlds that are not correctly connected to navigation; visual skin/name correctness is unknown.  
**Safe validation:** on disposable copy, verify entity world/coordinates, stable ID count, client skin, text width and interaction after restart.

### P4-F04 — HIGH — Client QA is stale or not tied to the audit SHA
**Confidence: HIGH.** Inventory includes 2026-12-18 hub screenshot evidence and 2026-12-24 probe/test files, but no current client screenshots for all five realms, NPC skins and boss models tied to the audited commit.  
**Impact:** visual quality and playability of core realm/boss content are not demonstrated.  
**Safe validation:** execute the client checklist below against the exact release build, capture date/commit/build hash and expected-vs-actual.

### P4-F05 — MEDIUM — Five-world content/template completeness is not proven
**Confidence: MEDIUM.** Bootstrap creates worlds and a small safe spawn platform; project status documentation says world blocks/templates had not been placed at the P24 stage. Tree inventory does not prove a complete custom map.  
**Impact:** five independent worlds may be empty/generated placeholders rather than designed realms.  
**Safe validation:** inspect each world on client and attach overview screenshots plus build/template manifest. Do not mutate the canonical world during QA.

## 8. Client playtest checklist

Run only on a disposable staging copy, with world backups. Record commit SHA, server build and pack hash in every evidence filename.

| Test | Command / action | Expected result | Required evidence |
|---|---|---|---|
| World existence | Console: inspect loaded world list; compare with world_hoa_qua_son, world_long_cung, world_dia_phu, world_thien_dinh, world_tay_thien | Five distinct world IDs loaded; hub world separately identified | Console screenshot + world overview |
| Realm routing | Player: /warps then select each realm; repeat /dichchuyen if configured | Destination world ID matches selected realm; rank gate enforced | Before/after F3 and GUI screenshot |
| Warmup cancellation | Begin travel, move/damage during warmup | Pending travel cancels exactly once and player remains at safe location | Client clip + log |
| NPC appearance | Visit hub and each realm emissary | One intended NPC per stable ID; correct skin/name/title; no duplicated hologram | One close-up and one wide image per area |
| NPC recovery | Restart disposable server and revisit loaded chunks | NPC/decor rebuilt once, no adjacent NPC removed | Before/after entity count and screenshot |
| Boss arena | Use approved staging admin spawn or scheduled event | Each boss spawns in its configured realm, telegraph is visible and cleanup occurs | Full arena clip + boss model close-up |
| Model cleanup | Defeat/despawn boss and wait cleanup interval | No persistent model/display entities remain | Entity-count diff and log |
| Client compatibility | Join with required pack and capture pack acceptance | No pack download failure, missing texture or blank model | Client log + screenshots |

Do not use the canonical production world for mutation or restore testing.

## 9. Remediation roadmap

| Horizon | Action / owner role | Dependency | Acceptance test | Estimate |
|---|---|---|---|---|
| 0–7 days | Create one realm registry mapping used by bootstrap, PhongWorld, NPC and Boss — World platform owner | Owner confirms five world IDs | Automated assertion: all five realm configs resolve to same expected world ID | M |
| 0–7 days | Move boss arena coordinates into the matching realm world — Boss maintainer | P4-F01/F02 | Parse all boss definitions; world name matches RealmDef; staging spawn succeeds | M |
| 0–7 days | Verify world spawn and teleport safety per environment — World QA | Realm IDs fixed | No void/lava/blocked arrivals; movement/damage cancel tested | M |
| 1–4 weeks | Client QA for all realm NPCs and five bosses — Visual QA owner | Correct topology + client build | Dated screenshots/clips tied to SHA and pack hash | L |
| 1–4 weeks | Complete realm terrain/template audit — World builder | Owner-approved templates/assets | Each world has build manifest and client overview acceptance | L |
| Later | Add regression suite for world aliases, portal/home/tpa bypass and recovery | World test harness | All entry paths obey rank gates and safe locations | L |

## 10. Blocking owner decision

No owner decision blocks static diagnosis. Before final terrain work, confirm the approved world topology: hub plus five separate realm world IDs, and whether Địa Phủ/Thiên Đình should retain Nether/The End environments or use NORMAL terrain with custom generation.

## 11. Scope boundary

This is P4 only. Combat balance belongs to P2, pack pipeline quality to P3, and DB persistence to P1. No production server was changed.