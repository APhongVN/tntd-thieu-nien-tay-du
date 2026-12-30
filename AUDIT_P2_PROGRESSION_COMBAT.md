# AUDIT P2 — RPG PROGRESSION, HEROES & COMBAT

**Audit time:** 2026-12-30 (UTC+7) · **Repository:** APhongVN/tntd-thieu-nien-tay-du  
**Branch / audit commit:** main / dac1318a06e73878c2ac39ba2fc681c487388ff0 · **GitHub access:** verified  
**P2 score:** **58/100** · **Confidence:** **MEDIUM-HIGH**

## 1. Executive verdict

The current code defines a 15-rank progression with nine stages per rank, 30 heroes and 120 skill identities. Pure tests cover step mapping, breakthrough math, portions of XP caps, hero/skill catalog counts, damage floors, boss hit caps and PvP multiplier rules. SkillService has a shared cast/damage path, hostile-target filtering, mana/cooldown checks and a shared VFX ticker with cleanup.

The largest gap is consistency between implementation and design material. The current code is 15/30/120, while older design documents still describe nine ranks and ten heroes/40 skills. The click-combo spec also no longer matches implementation: onInteract() is deliberately empty and the actual cast path responds to hotbar changes. Visual quality and readability cannot be scored as verified without client screenshots/videos tied to the audit commit. The commit-matched CI fails in PhongCore before P2 module tests are reached, so this audit does not claim PhongRpg/PhongSkills tests passed in CI on this SHA.

## 2. Inventory and sampling

- Full Git tree: 2,977 entries, 2,670 blobs, not truncated.
- P2 owned-scope inventory: **64 blob files** across PhongRpg, PhongSkills and the related design specifications.
- Deep review: **16 primary artifacts** including progression math, catalog, XP engine, RPG service, skill service/catalog, mana, combo listener, VFX, module tests/config and design specs.
- Catalogs were checked structurally, but not all 120 skill implementations or every visual asset were opened individually.
- No client-side visual review tied to this audit SHA was available.

## 3. Reconstructed progression table

Code formula: 135 steps = 15 ranks × 9 stages. XP per step is floor(floor(80 × i^1.5) × the rank multiplier for step i). The threshold column below is the cumulative XP to enter stage 1 of that rank, reconstructed from the code formula; it is not a measured live-playtime result.

| Rank | Name | Step range | Cumulative XP to enter | Multiplier |
|---:|---|---:|---:|---:|
| 1 | Phàm Nhân | 1–9 | 0 | ×1 |
| 2 | Luyện Khí | 10–18 | 8,881 | ×1 |
| 3 | Khai Nguyên | 19–27 | 47,075 | ×1 |
| 4 | Ly Hợp | 28–36 | 126,866 | ×1 |
| 5 | Chân Nguyên | 37–45 | 257,515 | ×1 |
| 6 | Thần Du | 46–54 | 446,812 | ×1 |
| 7 | Siêu Phàm | 55–63 | 701,622 | ×1 |
| 8 | Nhập Thánh | 64–72 | 1,028,149 | ×1 |
| 9 | Thánh Vương | 73–81 | 1,432,097 | ×1 |
| 10 | Hư Vương | 82–90 | 1,918,782 | ×1 |
| 11 | Đạo Nguyên | 91–99 | 2,493,194 | ×2 |
| 12 | Đế Tôn | 100–108 | 3,826,918 | ×4 |
| 13 | Khai Thiên | 109–117 | 6,882,118 | ×25 |
| 14 | Tạo Vật | 118–126 | 28,507,943 | ×60 |
| 15 | Sáng Thế | 127–135 | 86,730,863 | ×150 |

Source: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/ProgressionMath.java#L10-L59. The jump at ranks 13–15 is substantial and should be evaluated through playtime simulation, not inferred to be good or bad from the formula alone.

### Breakthrough base odds and cost

| From rank | Base chance at zero previous failures | Cost |
|---:|---:|---:|
| 1 | 90% | 500 |
| 2 | 87% | 2,000 |
| 3 | 84% | 4,500 |
| 4 | 81% | 8,000 |
| 5 | 78% | 12,500 |
| 6 | 75% | 18,000 |
| 7 | 72% | 24,500 |
| 8 | 69% | 32,000 |
| 9 | 66% | 40,500 |
| 10 | 63% | 50,000 |
| 11 | 60% | 60,500 |
| 12 | 57% | 72,000 |
| 13 | 49% | 169,000 |
| 14 | 41% | 196,000 |

Previous failures add 10 percentage points each, clamped to 5–95%. Cost is 500 × rank² and doubles from rank 13. Failure penalty is 10% of the XP required for the current step. Source: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/ProgressionMath.java#L61-L105. These are pure math contracts; atomic debit + rank/failure persistence needs integration proof.

## 4. Hero and skill catalog

The code catalog contains 30 heroes and four skill identities each (120 total); unit tests check catalog size and uniqueness of skill IDs. The roster is:

1. Tôn Ngộ Không
2. Trư Bát Giới
3. Thái Thượng Lão Quân
4. Dương Ngọc Hoàn
5. Phi Thiên
6. Hàng Ma
7. Như Lai
8. Bạch Cốt Phu Nhân
9. Lục Nhĩ Mĩ Hầu
10. Đường Tam Tạng
11. Dao Trì Kim Mẫu
12. Đấu Chiến Thắng Phật
13. Quan Thế Âm Bồ Tát
14. Na Tra
15. Ngưu Ma Vương
16. Cửu Thiên Thần Nữ
17. Sa Ngộ Tịnh
18. Vạn Thánh Long Vương
19. Vạn Thánh Công Chúa
20. Nhị Lang Thần Dương Tiễn
21. Bạch Long Mã Tiểu Bạch
22. Thiết Phiến Công Chúa
23. Hồng Hài Nhi
24. Trấn Nguyên Tử Đại Tiên
25. Thái Bạch Kim Tinh
26. Ngọc Hoàng Đại Đế
27. Thác Tháp Lý Thiên Vương
28. Diêm La Vương
29. Địa Tạng Vương Bồ Tát
30. Hạo Thiên Khuyển

Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/HeroCatalog.java#L9-L53 and https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongSkills/src/test/java/vn/tntd/skills/SkillMathTest.java#L63-L83. This verifies catalog cardinality and uniqueness, not balance, player acquisition or visual distinctness of every hero.

## 5. Combat, input and VFX

- SkillService checks cooldown and mana, spends mana, then records cooldown and dispatches the selected skill. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/SkillService.java#L133-L172.
- Target selection filters to hostile monsters; damage path includes boss and player branches, and the test suite checks boss cap and PvP/rank-gap behavior. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/SkillService.java#L221-L258 and https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/SkillService.java#L319-L397.
- ComboCastListener.onInteract() is intentionally empty. Comments state mouse click-combo was removed; the active event path is PlayerItemHeldEvent / hotbar selection. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/ComboCastListener.java#L26-L36 and https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/ComboCastListener.java#L133-L164.
- VfxService has a shared ticker and shutdown cleanup, with static per-cast caps of 220 particles and 3 displays. Older spec material still describes 120 particles and 2 displays. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/VfxService.java#L48-L52, https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/VfxService.java#L126-L145 and https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/DOCUMENTATION/21_HERO_40_SKILLS_COMBO_AND_VFX_SPEC.md#L45-L70.
- No client evidence tied to the audit SHA establishes skill readability, screen clutter, camera effects or VFX performance.

## 6. Ten-criterion scorecard

| # | Criterion | Score | Verdict | Evidence | Risk |
|---|---|---:|---|---|---|
| 1 | 15-rank model/order/caps/UI/API | 8/10 | Strong code | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/ProgressionMath.java#L10-L31 | Inline comment and older rank doc still say nine ranks. |
| 2 | XP curve/pacing/overflow/anti-farm | 6/10 | Partial | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/ProgressionMath.java#L34-L59; https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongRpg/src/test/java/vn/tntd/rpg/ProgressionMathTest.java#L12-L40 | Formula tests do not establish actual playtime. |
| 3 | Breakthrough prerequisites/cost/chance/pity/atomicity | 5/10 | Partial | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/ProgressionMath.java#L61-L105 | Pure math tests; currency/rank write atomicity is not proven here. |
| 4 | World/map unlock threshold integration | 5/10 | Static only | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongWorld/src/main/resources/config.yml#L15-L46 | Rank values exist, but world mapping is inconsistent (P4). |
| 5 | Hero catalog/acquisition/equip | 8/10 | Strong static | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/HeroCatalog.java#L16-L53; https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongSkills/src/test/java/vn/tntd/skills/SkillMathTest.java#L63-L83 | Catalog count is proven; all purchase/equip paths not deeply tested. |
| 6 | Skill distinctness/mana/cooldown | 7/10 | Good static | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/SkillService.java#L133-L172 | Not all 120 abilities reviewed individually. |
| 7 | Damage/targeting/fairness | 6/10 | Partial | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/SkillService.java#L319-L397; https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongSkills/src/test/java/vn/tntd/skills/SkillMathTest.java#L31-L62 | Protected-region/friendly-fire integration coverage is incomplete. |
| 8 | Input/bind/combo/HUD/recovery | 4/10 | Spec drift | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/ComboCastListener.java#L133-L164 | Mouse combo path is no-op; hotbar selection is implemented path. |
| 9 | VFX safety/performance/visual proof | 5/10 | Static only | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/VfxService.java#L48-L145 | Budget differs from old spec; no client benchmark. |
| 10 | Tests and design/spec consistency | 4/10 | Weak consistency | https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/DOCUMENTATION/03_GAME_DESIGN/PROGRESSION/CULTIVATION_RANKS.md#L1-L45; https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/DOCUMENTATION/21_HERO_40_SKILLS_COMBO_AND_VFX_SPEC.md#L1-L55 | Docs are stale; matching CI never reaches module tests. |

**P2 total: 58/100.**

## 7. Finding register

### P2-F01 — HIGH — Rank and hero design references are stale
**Confidence: HIGH.** Code defines 15 ranks and 30 heroes/120 skills, while older rank documentation describes nine ranks and the older hero/skill spec describes ten heroes/40 skills. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/ProgressionMath.java#L10-L15, https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/HeroCatalog.java#L9-L28, https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/DOCUMENTATION/03_GAME_DESIGN/PROGRESSION/CULTIVATION_RANKS.md#L1-L25 and https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/DOCUMENTATION/21_HERO_40_SKILLS_COMBO_AND_VFX_SPEC.md#L1-L14.  
**Impact:** UI, tutorials, NPC help, placeholders and balance planning can follow the wrong version.  
**Validation:** generate rank/hero/skill manifests from code and diff against docs, GUI references and pack IDs.

### P2-F02 — HIGH — Mouse-combo specification conflicts with the implemented input event
**Confidence: HIGH.** onInteract() is a no-op; hotbar selection is the active route. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/ComboCastListener.java#L26-L36 and https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/ComboCastListener.java#L133-L164.  
**Impact:** users can be taught a control scheme that the plugin does not process.  
**Validation:** client test hotbar slots 1–4, slot return behavior, interaction cancellation, death and reconnect; then update the authoritative spec.

### P2-F03 — MEDIUM — VFX cap differs from old spec and lacks current client performance proof
**Confidence: HIGH for static mismatch; LOW for visual impact.** Code allows 220 particles and 3 displays per cast; older spec says 120 and 2. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/VfxService.java#L48-L52 and https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/DOCUMENTATION/21_HERO_40_SKILLS_COMBO_AND_VFX_SPEC.md#L45-L70.  
**Impact:** potential concurrent-cast visual/TPS load; actual severity is not measurable from static code alone.  
**Validation:** staging with 10–15 clients and concurrent casts; measure TPS/MSPT and display count returning to baseline.

### P2-F04 — MEDIUM — Formula tests do not cover the complete cast lifecycle
**Confidence: HIGH.** Current tests focus on pure math and catalog checks; the inspected sample does not establish complete event-path coverage for cancelled casts, death/relog/reload, WorldGuard regions and cooldown/mana rollback. Evidence: https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongSkills/src/test/java/vn/tntd/skills/SkillMathTest.java#L11-L93 and https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/dac1318a06e73878c2ac39ba2fc681c487388ff0/PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/SkillService.java#L133-L172.  
**Impact:** correct formulas do not guarantee integrated gameplay correctness.  
**Validation:** Paper integration tests for no-target, interrupted cast, insufficient mana, reconnect and protected region.

## 8. Risk summary

- Progression is mathematically bounded to 135 steps. The late-rank multipliers jump to ×25, ×60 and ×150; this requires pacing simulation using actual faucets and session assumptions.
- Hero catalog cardinality and uniqueness are tested. Price, rarity, role distribution and live equip state across all 30 heroes were not deeply proven.
- Combat has central damage handling, hostile-target filtering and boss/PvP math. Integration behavior across regions and all entity types remains to test.
- VFX cleanup exists, but static code does not prove visual quality or acceptable load.
- XP daily cap logic was not flagged as a defect: the audited code applies a marginal tier calculation to accumulated base XP; the observed increment pattern alone is not evidence of an exploit.

## 9. Prioritized remediation

| Priority | Action | Owner role | Dependency | Acceptance test | Estimate |
|---|---|---|---|---|---|
| P0 | Choose a single input model: hotbar or mouse combo | RPG product owner | Owner decision | In-game help, HUD and actual client tests all show one input model | M |
| P1 | Generate rank/hero/skill single-source manifest | RPG maintainer | Code catalog | CI verifies 15 ranks, 30 heroes, 120 unique skill IDs across docs/UI/pack references | M |
| P1 | Make breakthrough settlement atomic | RPG + Core DB owners | Core transaction API | Failure injection cannot charge currency without rank/failure-state settlement | L |
| P1 | Add skill lifecycle integration tests | Combat engineer | Paper test harness | Mana, cooldown, target, cancel, death, reconnect and region scenarios pass | L |
| P1 | Benchmark VFX and tune budgets | VFX engineer | Client staging | 10–15-player test sustains target TPS and leaves no display leak | L |
| P2 | Validate all hero purchase/equip paths | RPG maintainer | P3 transaction contracts | Each hero has valid price, rarity, ownership, equip and 4 unique skill IDs | M |
| P2 | Simulate progression pacing | Game designer | Economy faucet assumptions | Report hours and attempt distribution per rank | M |
| P2 | Add API contract tests for Sidebar/TAB and commands | Platform/RPG maintainers | P1 service contracts | Outputs remain consistent across supported adapters | M |
| P2 | Add documentation drift checks | Build engineer | SSOT generator | CI fails when docs contain stale counts/names | M |
| P3 | Add privacy-safe combat telemetry | Operations engineer | Metrics schema | Aggregate cast failures, mana/cooldown and target-type metrics without player secrets | L |

## 10. Blocking owner decision

Choose one canonical skill input model: hotbar 1–4 (the current code path) or mouse R/L combo (older design). The two conflicting models cannot both be documented as current behavior.

## 11. Scope boundary

This is P2 only. No overall project score is calculated; no source files were changed.