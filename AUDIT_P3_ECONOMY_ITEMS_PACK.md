# AUDIT P3 — ECONOMY, ITEMS, CRAFT & RESOURCE PACK

**Audit time:** 2026-12-30 (UTC+7) · **Repository:** APhongVN/tntd-thieu-nien-tay-du  
**Branch / audit commit:** main / dac1318a06e73878c2ac39ba2fc681c487388ff0 · **GitHub access:** verified  
**P3 score:** **52/100** · **Confidence:** **HIGH**

## 1. Executive verdict

The economy/crafting implementation contains useful controls: auction listing transitions use conditional SQL updates; custom item identity is represented by PDC metadata; crafting preflights combined bag and warehouse requirements; enhancement has deterministic pity/ward logic and tests; and the resource pack has a substantial tracked inventory.

The blocking risk is trade escrow settlement. The durable escrow snapshot is written before wallet debits, while subsequent debit flags and state transitions are modified on the in-memory object. The inspected code does not persist each debit leg before continuing. Rollback marks an escrow REFUNDED before confirming refund deposits and ends with an expression that always returns true. Release performs two deposits without durable per-leg receipts, so a crash/failure between the legs can leave an ambiguous partial settlement. Existing FakeWallet tests always succeed on deposit and do not exercise these failures.

The asset pipeline has breadth but limited independent proof: 847 pack blobs are inventoried, not pixel-reviewed. The license ledger contains mixed CSV quoting/embedded commas; release JAR bytes were not downloaded and compared to tracked checksums.

## 2. Inventory and sampling limits

- Full Git tree: 2,977 entries / 2,670 blobs, not truncated.
- P3 owned-scope inventory: **1,000 blob files** in PhongEconomy, PhongCraft, resource pack, Releases, license ledger and economy/catalog docs.
- Resource pack: **867 tree entries**, of which **847 are file blobs**.
- Pack type manifest: 269 item-definition JSON, 269 model JSON, 273 texture files, 3 font assets, 6 sound assets and 22 data files; remaining files include metadata and supporting definitions.
- Releases subtree: 103 tree entries inventoried; release JAR bytes were not all downloaded/hashed.
- Deep review: **15 primary source/config/test/document artifacts**. Resource pack was inventoried by tree and sampled by file class; no claim is made that every PNG/OGG was visually or aurally inspected.
- CI for the audit SHA fails in PhongCore before the later module test loop; current CI therefore does not establish P3 module test success.

## 3. Economy source/use map

| Flow | Code evidence | Audit observation |
|---|---|---|
| Daily quest reward | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongEconomy/src/main/java/vn/tntd/economy/FaucetService.java#L117-L129 | Service method checks quest index and deposits; it does not itself claim-lock the UUID/index. Caller enforcement not found in code search, so abuse depends on the call path. |
| NPC sale | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongEconomy/src/main/java/vn/tntd/economy/FaucetService.java#L41-L113 | Per-player daily sold value is stored in an in-memory map; process restart resets it. |
| Boss pool / faucets | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongEconomy/src/main/java/vn/tntd/economy/FaucetService.java#L130-L155 | Faucet and sink statistics exist; they are not alone proof of exactly-once settlement. |
| Auction sale transition | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongEconomy/src/main/java/vn/tntd/economy/MarketSql.java#L113-L168 | Conditional update ACTIVE → SOLD prevents two buyers from both winning the same active listing at the DB transition. |
| Trade escrow | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongEconomy/src/main/java/vn/tntd/economy/TradeService.java#L325-L358 | Persisted state and wallet transitions can diverge under crash/failure. |
| Craft consumption | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongCraft/src/main/java/vn/tntd/craft/CraftService.java#L178-L222 | Preflight exists, but bag and warehouse mutations are not a demonstrated atomic transaction. |

## 4. Trade escrow state and crash analysis

Expected terminal outcomes are COMMITTED or REFUNDED; every wallet leg and item leg must settle exactly once.

**Observed sequence:**

1. TradeService serializes the escrow and calls store.putEscrow() at line 327.
2. putEscrow() writes the escrow JSON via saveEscrows().
3. TradeService then debits player A and B; TradeEscrowLogic changes in-memory debit flags/state.
4. The sampled flow does not durably save each debit-state transition before the next wallet operation.
5. release() performs two deposits sequentially. No durable per-leg receipt was found in the inspected implementation.
6. rollback() sets state to REFUNDED before attempting wallet deposits, clears debit flags and returns a boolean expression that is always true.

Key evidence:
- Persist before debit: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongEconomy/src/main/java/vn/tntd/economy/TradeService.java#L325-L358
- Escrow load/recovery and JSON persistence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongEconomy/src/main/java/vn/tntd/economy/EconomyStore.java#L123-L145
- putEscrow/save and refund: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongEconomy/src/main/java/vn/tntd/economy/EconomyStore.java#L345-L367
- release/rollback implementation: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongEconomy/src/main/java/vn/tntd/economy/TradeEscrowLogic.java#L50-L93
- FakeWallet implementation and tests: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongEconomy/src/test/java/vn/tntd/economy/TradeEscrowTest.java#L20-L42 and https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongEconomy/src/test/java/vn/tntd/economy/TradeEscrowTest.java#L95-L145.

The existing FakeWallet.deposit() always returns true. Tests check conservation under successful deposit and concurrent release/rollback, but do not validate wallet deposit failure or process crash between durable state transitions. A test that never injects failed compensation cannot prove recovery correctness.

## 5. Crafting, item identity and enhancement

- CraftService.consumeAll() checks that the bag plus warehouse collectively contain all required materials before removal. It then removes warehouse quantity and bag quantity in sequence. If a later mutation fails, an all-or-nothing rollback is not demonstrated by this method. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongCraft/src/main/java/vn/tntd/craft/CraftService.java#L178-L203.
- Craft output uses giveOrMail() to reduce item loss when inventory is full. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongCraft/src/main/java/vn/tntd/craft/CraftService.java#L195-L222 and https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongCraft/src/main/java/vn/tntd/craft/CraftService.java#L264-L280.
- Enhancement pity thresholds are 12 consecutive failures below +7 and 25 at/above +7; ward protection and confirmation rules are represented by pure logic and tests. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongCraft/src/main/java/vn/tntd/craft/EnhancePityLogic.java#L13-L45 and https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongCraft/src/test/java/vn/tntd/craft/EnhancePityLogicTest.java#L1-L49.
- Custom identity is based on persistent metadata rather than display name alone in the sampled item paths. That does not prove every storage/trade/stacking edge is safe.

## 6. Resource pack and release matrix

| Asset class | Inventory count | Evidence type | Not established |
|---|---:|---|---|
| Item definitions | 269 JSON | Tree manifest | Every referenced ID has a valid client model |
| Item/block models | 269 JSON | Tree manifest | Every model renders as intended |
| Textures | 273 files | Tree manifest | Pixel-level quality/alpha/dimensions for all files |
| Fonts | 3 | Tree manifest | Glyph collision and fallback behavior |
| Sounds | 6 | Tree manifest | Volume balance, loop and client playback |
| Data/support files | 22 | Tree manifest | Every schema/reference is valid |
| Pack metadata | Present | Direct file read | Client acceptance on all supported versions |
| Release artifacts | 103 tree entries | Tree manifest | Every uploaded JAR SHA matches source/lockfile |

The pack metadata declares pack_format 75, min_format 75.0 and max_format 75.255: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/RESOURCEPACKS/tntd_pack/pack.mcmeta#L1-L15.

The tracked asset/license ledger has 189 physical lines and records project-generated CC0 claims alongside external plugin/datapack/source entries. Rows in the inspected area use inconsistent quote/comma conventions, so it should be normalized with a strict CSV parser before compliance automation. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/DOCUMENTATION/ASSET_LICENSE_LEDGER.csv#L1-L40. This audit does not independently verify all source licenses or authorship claims.

## 7. Ten-criterion scorecard

| # | Criterion | Score | Verdict | Evidence | Main risk |
|---|---|---:|---|---|---|
| 1 | Currency invariants / single source of truth | 6/10 | Partial | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongEconomy/src/main/java/vn/tntd/economy/TradeEscrowLogic.java#L23-L67 | Wallet calls and durable escrow state are not one atomic transaction. |
| 2 | Faucets/sinks/daily caps/admin audit | 4/10 | Weak | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongEconomy/src/main/java/vn/tntd/economy/FaucetService.java#L97-L129 | NPC cap is RAM-only; quest service method lacks its own idempotency marker. |
| 3 | Trade escrow/recovery/idempotence | 2/10 | Critical defects | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongEconomy/src/main/java/vn/tntd/economy/TradeEscrowLogic.java#L50-L93 | Crash and failed refund paths risk currency loss/duplication. |
| 4 | Auction lifecycle/concurrency | 7/10 | Good static evidence | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongEconomy/src/main/java/vn/tntd/economy/MarketSql.java#L113-L168 | Atomic listing transition exists; full settlement path is not fully proven. |
| 5 | Shop guards/pricing/custom-item exclusions | 5/10 | Partial | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongEconomy/src/main/java/vn/tntd/economy/PhongEconomyPlugin.java#L1-L120 | Only a sample of shop paths was deeply reviewed. |
| 6 | Craft recipes/consumption/vanilla exploit | 5/10 | Partial | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongCraft/src/main/java/vn/tntd/craft/CraftService.java#L178-L222 | Cross-store consumption has no demonstrated transaction rollback. |
| 7 | Enhancement/pity/rollback/item identity | 7/10 | Good logic | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongCraft/src/main/java/vn/tntd/craft/EnhancePityLogic.java#L13-L45 | Pure logic tests do not cover every inventory persistence edge. |
| 8 | Custom item identity/lore/model/stacking | 7/10 | Good static evidence | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongCraft/src/main/java/vn/tntd/craft/CraftService.java#L145-L176 | Full stack/trade/storage matrix not tested. |
| 9 | Resource pack coverage/reference/readability | 5/10 | Inventory only | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/RESOURCEPACKS/tntd_pack/pack.mcmeta#L1-L15 | 847 blobs inventoried; full reference and visual review not done. |
| 10 | Asset licensing/provenance/release integrity | 4/10 | Partial | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/DOCUMENTATION/ASSET_LICENSE_LEDGER.csv#L1-L40 | CSV normalization and release byte/hash verification remain. |

**P3 total: 52/100.**

## 8. Finding register

### P3-F01 — BLOCKER — Durable escrow is saved before debit and not saved per debit leg
**Confidence: HIGH.** TradeService saves the OPEN escrow at line 327, then performs wallet debits. EconomyStore persists the JSON snapshot in putEscrow(), but the reviewed flow does not save updated debit flags immediately after each successful debit. Boot recovery can therefore see an older OPEN state without proof of which side was debited. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongEconomy/src/main/java/vn/tntd/economy/TradeService.java#L325-L345 and https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongEconomy/src/main/java/vn/tntd/economy/EconomyStore.java#L123-L145.  
**Impact:** a crash after charging a player can leave insufficient durable information to refund the debited side.  
**Safe reproduction:** in an isolated database, persist OPEN, debit only one wallet, terminate before any subsequent save, restart and assert exact balances and terminal escrow state.

### P3-F02 — CRITICAL — Rollback marks REFUNDED before refunds succeed and always returns true
**Confidence: HIGH.** rollback() sets REFUNDED before wallet.deposit() results are known, clears debit flags and returns paidA || paidB || true. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongEconomy/src/main/java/vn/tntd/economy/TradeEscrowLogic.java#L69-L85.  
**Impact:** failed compensation can be incorrectly treated as complete and will not be retried.  
**Safe reproduction:** fake wallet returns false for both deposits; assert rollback returns false and escrow remains recoverable until a durable compensation succeeds.

### P3-F03 — HIGH — Release has partial-deposit ambiguity
**Confidence: HIGH.** release() performs two separate wallet deposits without storing a durable receipt after each leg. If one succeeds and the next fails, retry/recovery has no durable evidence of which credit occurred. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongEconomy/src/main/java/vn/tntd/economy/TradeEscrowLogic.java#L50-L67.  
**Impact:** replay can duplicate a completed credit or leave an asymmetric settlement.  
**Safe reproduction:** fake wallet succeeds on the first release deposit and fails on the second; retry/recover and assert a single valid terminal result.

### P3-F04 — HIGH — NPC daily cap is process-local; quest award has no in-service idempotency
**Confidence: HIGH for the sale cap; MEDIUM for the quest call path.** npcSoldToday is an in-memory map and is cleared on rollover; awardDailyQuest validates the index and deposits reward without a durable claim key in that method. Repository code search did not identify a direct caller, so external exploitability depends on the caller path. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongEconomy/src/main/java/vn/tntd/economy/FaucetService.java#L41-L113 and https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongEconomy/src/main/java/vn/tntd/economy/FaucetService.java#L117-L129.  
**Impact:** restart can reset the NPC sale limit; repeated calls can pay duplicate quest rewards unless callers supply an independent durable lock.  
**Safe reproduction:** instantiate/restart service against same DB and test same UUID cap; concurrently call an isolated daily quest award with same player/index.

### P3-F05 — MEDIUM — Asset/license/release assurance is mostly manifest-level
**Confidence: HIGH.** Pack blobs are inventoried but not fully opened or compared to every code reference; the license ledger is not normalized; release JAR bytes were not independently downloaded and hashed. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/DOCUMENTATION/ASSET_LICENSE_LEDGER.csv#L1-L40 and https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/RESOURCEPACKS/tntd_pack/pack.mcmeta#L1-L15.  
**Impact:** missing model mappings, CSV parser errors or release drift may go undetected.  
**Safe reproduction:** strict CSV parse, source-to-pack model-ID coverage generation and downloaded release checksum verification.

## 9. Proven strengths

1. Auction listing settlement begins with a conditional ACTIVE → SOLD SQL update.
2. Crafting preflights aggregate bag + warehouse requirements before mutation.
3. Item identity uses persistent identifiers rather than display-name-only checks.
4. Enhancement pity/ward logic has deterministic tests.
5. Resource pack has broad tracked coverage and explicit version metadata.

## 10. Prioritized remediation

| Priority | Action / owner role | Dependency | Acceptance test | Estimate |
|---|---|---|---|---|
| P0 | Replace escrow with durable state machine and per-leg receipts — Economy maintainer | Core ledger transaction contract | Crash injection at every transition gives exactly one terminal settlement and preserves total currency | L |
| P0 | Correct rollback state/return semantics — Economy maintainer | P3-F02 | Failed refund stays recoverable; retry compensates exactly once | M |
| P0 | Persist every debit/credit leg or use one atomic DB-ledger transaction — Economy + Core DB | P3-F01/F03 | Restart at each crash point yields COMMITTED or REFUNDED without balance mismatch | L |
| P1 | Persist NPC sale cap and quest claim IDs — Economy + World | DB migration | Restart and duplicate requests do not issue extra rewards | M |
| P1 | Make crafting consumption transactional across bag/warehouse — Craft maintainer | Warehouse API | Failure injection leaves both stores unchanged or fully settled | L |
| P2 | Normalize license CSV and verify artifact provenance — Asset steward | Asset inventory | Every external asset has source/license/attribution; malformed rows rejected | M |
| P2 | Generate model-ID reference coverage — Pack engineer | Code parser | All code-referenced IDs resolve to item definition/model/texture | M |
| P2 | Verify downloaded release JAR checksums — Release engineer | Artifact access | Every release byte hash matches tracked manifest | M |
| P3 | Client visual/audio spot-check — QA | Client staging | Representative item/model/font/sound classes have screenshots and playback results | L |

## 11. Owner decision

Before escrow redesign, choose the policy for partial settlement: retry the exact incomplete leg, compensate/refund, or put the transfer into a manual reconciliation queue. The chosen path must remain idempotent and durable.

## 12. Scope boundary

This is P3 only. No overall project score is assigned; no code was changed.