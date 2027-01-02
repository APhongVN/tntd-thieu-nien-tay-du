
## Verdict

**P2: 42/100 — Confidence: medium-high (static source review).** Core catalogs are extensive and IDs mostly join cleanly, but activation can erase ownership, most advertised passives are absent, combat permissions/PvP-zone rules are inconsistent, and top-rank bonuses regress. The progression model technically reaches 15×9 but late XP multipliers create a severe formula-derived grind cliff. Existing test reports show green runs, but only pure logic is covered; no fresh build/test run, server playtest, or client-side visual evidence was available. This score applies only to P2; no aggregate project score is recalculated.

## Scope and method

In scope: `PROJECTS/PhongRpg/**`, `PROJECTS/PhongSkills/**`, 9 files under `DOCUMENTATION/03_GAME_DESIGN/**`, plus design claims in docs 20/21. Integration paths in PhongCore/PhongWorld and model IDs were sampled only for rank/hero/skill contract consistency; no P1/P3/P4 scoring. Inventory: PhongRpg 20 main + 6 test files; PhongSkills 16 main + 5 test files; 9 design files; 11 Java test classes (52 existing tests per local XML reports, timestamp 2026-12-30 08:24Z). Deep source review: about 20 primary artifacts, with full 30-hero/120-skill roster parsed and cross-checked. This is sampled, not exhaustive. Test reports were not freshly rerun. No client screenshot/clip; visual quality remains unverified.

## Progression reconstruction

All ranks have 9 stages; `step=(rank−1)*9+stage`. XP ranges below show per-step cost at the first and ninth step of each rank. Stage total is the sum of nine per-step costs; cumulative is XP needed to enter that rank. Formula evidence: [ProgressionMath.java#L10-L56](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/ProgressionMath.java#L10-L56).

| Rank | Name | Steps | Mult. | XP/step min–max | XP total | XP to enter | Breakthrough cost | Chance base | Fail penalty at stage 9 |
|---:|---|---:|---:|---:|---:|---:|---:|---:|---:|
|1|Phàm Nhân|1–9|×1|80–2,160|8,881|0|500|90%|216|
|2|Luyện Khí|10–18|×1|2,529–6,109|38,194|8,881|2,000|87%|611|
|3|Khai Nguyên|19–27|×1|6,625–11,223|79,791|47,075|4,500|84%|1,122|
|4|Ly Hợp|28–36|×1|11,852–17,280|130,649|126,866|8,000|81%|1,728|
|5|Chân Nguyên|37–45|×1|18,004–24,149|189,297|257,515|12,500|78%|2,415|
|6|Thần Du|46–54|×1|24,958–31,745|254,810|446,812|18,000|75%|3,174|
|7|Siêu Phàm|55–63|×1|32,631–40,003|326,527|701,622|24,500|72%|4,000|
|8|Nhập Thánh|64–72|×1|40,960–48,875|403,948|1,028,149|32,000|69%|4,888|
|9|Thánh Vương|73–81|×1|49,896–58,320|486,685|1,432,097|40,500|66%|5,832|
|10|Hư Vương|82–90|×1|59,403–68,305|574,412|1,918,782|50,000|63%|6,830|
|11|Đạo Nguyên|91–99|×2|138,892–157,606|1,333,724|2,493,194|60,500|60%|15,761|
|12|Đế Tôn|100–108|×4|320,000–359,156|3,055,200|3,826,918|72,000|57%|35,916|
|13|Khai Thiên|109–117|×25|2,275,975–2,531,075|21,625,825|6,882,118|169,000|49%|253,108|
|14|Tạo Vật|118–126|×60|6,152,640–6,788,820|58,222,920|28,507,943|196,000|41%|678,882|
|15|Sáng Thế|127–135|×150|17,174,550–18,822,600|161,954,250|86,730,863|—|—|—|

15.9 requires 229,862,513 cumulative XP; fully paying through step 135 is 248,685,113. Breakthrough chance increases by 10 percentage points per prior failure, capped at 95%; failure removes 10% of current step XP. Cost is `500*b²`, doubled from rank 13. Rank 14→15 alone costs 196,000 while flat reward is 2,250 Linh Thạch plus levels/items. Net coin loss is present at every transition (e.g. rank 13→14: −166,900); whether this is intended sink is an owner decision. Breakthrough is delayed 3 seconds, then withdraws currency and mutates profile; failure after payment applies XP penalty. No integration test demonstrates atomicity across withdrawal/profile save/restart. See [RpgService.java#L370-L495](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/RpgService.java#L370-L495).

### Map/rank thresholds cross-check

World config thresholds: hub 1, Hoa Quả Sơn 1, Long Cung 3, Địa Phủ 5, Thiên Đình 7, Tây Thiên 9; all six entries name `world`. Separate bootstrap code provisions named realm worlds. Rank 11 reward text says Địa Phủ unlock at 11 while config says 5. Treat travel/world-name mismatch as an integration risk, not a map-quality score. Reward text anchor: [RpgService.java#L499-L518](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/RpgService.java#L499-L518).

## Hero and skill roster risk summary

Automated catalog cross-check found 30 unique heroes, 120 unique skill IDs (4 each), all mapped across HeroCatalog/SkillCatalog/SkillSpecs. Skill data ranges: mana 8–75, cooldown 4–48 sec, damage multiplier 0–2.6; these are catalog ranges, not proof of balance. Role counts and full per-hero stat vectors are present in source; this sample review does not assert relative balance without combat simulation.

| ID / exact identifier | Risk observed |
|---|---|
| Hero activation (all 30) | `RpgService.activateHeroFromToken` clears `ownedHeroes` before owning the activated hero. Activating a second token loses prior ownership. |
| `TNTD_TonNgoKhong_*` (4 skills) | YAML labels Tôn Ngộ Không `MIEN_PHI`, price 0; runtime HeroCatalog sets `HIEM`, 1500. Source of truth conflict. |
| `TNTD_NguuMa_BatDongMaThan` | `reflectPct=0.15` metadata has no production consumer; associated buff uses fixed resistance effect rather than declared percentage. |
| `TNTD_TruBatGioi_KhieuKhich`, `TNTD_NguuMa_MaNguuGam` | Taunt metadata is written but no consumer was found, so monster targeting effect is unproven. |
| 19 heroes lacking passive implementation | Dao Trì Kim Mẫu; Đấu Chiến Thắng Phật; Quan Thế Âm Bồ Tát; Na Tra; Ngưu Ma Vương; Cửu Thiên Thần Nữ; Sa Ngộ Tịnh; Vạn Thánh Long Vương; Vạn Thánh Công Chúa; Nhị Lang Thần Dương Tiễn; Bạch Long Mã Tiểu Bạch; Thiết Phiến Công Chúa; Hồng Hài Nhi; Trấn Nguyên Tử Đại Tiên; Thái Bạch Kim Tinh; Ngọc Hoàng Đại Đế; Thác Tháp Lý Thiên Vương; Diêm La Vương; Địa Tạng Vương Bồ Tát. GUI advertises descriptions for all 30; production passive code covers 11. |
| weapon item model contracts | 3 material mismatches: Ngưu Ma Vương (IRON_SPEAR vs STICK), Vạn Thánh Long Vương (PRISMARINE_SWORD vs PRISMARINE_SHARD), Ngọc Hoàng Đại Đế (GOLD_HOE vs GOLDEN_HOE). |

Examples of exact skill IDs include `TNTD_TonNgoKhong_KimCoBong`, `TNTD_NguuMa_BatDongMaThan`, `TNTD_TruBatGioi_KhieuKhich`, and `TNTD_HaoThien_HaoThienThienKhuyen`; complete catalog is verified by ID parsing but not reproduced as a 120-row appendix to keep this report within scope length.

## 10-criterion rubric

| # | Criterion | Score | Evidence (HEAD permalink) | Rationale |
|---:|---|---:|---|---|
|1|15-rank model/names/caps/UI/API|5/10|[ProgressionMath#L10-L56](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/ProgressionMath.java#L10-L56); [config.yml#L1-L8](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongRpg/src/main/resources/config.yml#L1-L8)|Runtime is 15×9, but config/Javadocs/plugin descriptions still claim 9 ranks. Rank 14/15 stats are hidden.|
|2|XP curve/pacing/overflow/anti-farm|5/10|[ProgressionMath#L34-L56](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/ProgressionMath.java#L34-L56); [XpEngine#L189-L207](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/XpEngine.java#L189-L207)|Monotonic math but extreme ×25/×60/×150 late curve; floor to zero erases small multiplied XP. No measured playtime.|
|3|Breakthrough prerequisites/cost/chance/fail/pity/reward|4/10|[RpgService#L370-L495](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/RpgService.java#L370-L495); [ProgressionMath#L65-L100](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/ProgressionMath.java#L65-L100)|Prerequisites and pity are coded, but no integration proof of transaction/profile atomicity; reward net coin loss escalates sharply.|
|4|World/map rank unlock integration|4/10|[World config#L1-L48](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongWorld/src/main/resources/config.yml#L1-L48); [RpgService#L499-L518](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/RpgService.java#L499-L518)|Reward says Địa Phủ at 11 vs configured threshold 5; config world names conflict with bootstrap. P2 integration only.|
|5|Hero validity, price/rarity, ownership/equip|3/10|[RpgService#L612-L638](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/RpgService.java#L612-L638); [HeroCatalog#L275-L300](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/HeroCatalog.java#L275-L300)|Catalog structurally complete but activation erases ownership; one YAML/code contradiction and three weapon material mismatches.|
|6|Skill quality, identity, mana/cooldown|5/10|[SkillSpecs#L1-L40](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/SkillSpecs.java#L1-L40); [SkillService#L130-L180](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/SkillService.java#L130-L180)|120 unique skill specs with roles/shapes; missing passives and unused metadata mean advertised identity does not reliably match runtime.|
|7|Damage/targeting/fairness/caps/safe zones|4/10|[SkillService#L415-L438](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/SkillService.java#L415-L438); [SkillService#L518-L522](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/SkillService.java#L518-L522)|PvP requires tags with no writer found; WorldGuard handle unused; skill safe zone differs from XP PvP protection; cast routes lack uniform permission gate.|
|8|Input/bind/combo/HUD/recovery|4/10|[ComboCastListener#L149-L199](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/ComboCastListener.java#L149-L199); [ComboHudTask#L78-L151](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/ComboHudTask.java#L78-L151)|Hotbar selection casts, custom keybind does not align with cooldown item index; HUD refresh overwrites transient feedback; exit cleanup gaps.|
|9|VFX safety/performance vs visual proof|4/10|[VfxService#L32-L55](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/VfxService.java#L32-L55); [VfxService#L300-L324](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/VfxService.java#L300-L324)|Ticker cleanup and distance filters are positive; configured budget accounting appears per emitter not actual viewers. No client visual proof.|
|10|Tests and docs/spec consistency|4/10|[HeroItemsLogicTest#L60-L76](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongRpg/src/test/java/vn/tntd/rpg/HeroItemsLogicTest.java#L60-L76); [spec 21#L1-L16](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/DOCUMENTATION/21_HERO_40_SKILLS_COMBO_AND_VFX_SPEC.md#L1-L16)|Existing logic tests green per reports but miss integration boundaries; docs call for 10 heroes/40 skills/click combo while current implementation is 30/120/hotbar.|


## Findings — evidence, impact, reproduction

### P2-F01 — CRITICAL: activating a token erases existing hero ownership
Evidence: [RpgService.java#L612-L638](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/RpgService.java#L612-L638), assigns a new empty list before `own(hero)`. Existing [HeroItemsLogicTest#L60-L76](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongRpg/src/test/java/vn/tntd/rpg/HeroItemsLogicTest.java#L60-L76) checks duplicate single-hero behavior, not multi-hero preservation. **Impact:** destructive loss of account progression. **Repro:** own A, activate B token, inspect profile; expected owned set is {A,B}.

### P2-F02 — HIGH: 19/30 GUI-advertised passives have no production handler
Evidence: [PassiveService.java#L51-L202](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/PassiveService.java#L51-L202) covers 11 heroes; [SkillGui.java#L179-L212](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/SkillGui.java#L179-L212) describes all 30. Missing: Dao Trì Kim Mẫu; Đấu Chiến Thắng Phật; Quan Thế Âm Bồ Tát; Na Tra; Ngưu Ma Vương; Cửu Thiên Thần Nữ; Sa Ngộ Tịnh; Vạn Thánh Long Vương; Vạn Thánh Công Chúa; Nhị Lang Thần Dương Tiễn; Bạch Long Mã Tiểu Bạch; Thiết Phiến Công Chúa; Hồng Hài Nhi; Trấn Nguyên Tử Đại Tiên; Thái Bạch Kim Tinh; Ngọc Hoàng Đại Đế; Thác Tháp Lý Thiên Vương; Diêm La Vương; Địa Tạng Vương Bồ Tát. **Impact:** paid/equipped hero promise differs from runtime. **Repro:** enumerate hero IDs and assert each visible passive maps to a registered handler and effect test.

### P2-F03 — HIGH: PvP, safe-zone and cast permission policies diverge
Evidence: [SkillService.java#L415-L438](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/SkillService.java#L415-L438) requires both `pvp_enabled` tags; repository search found no tag writer. WorldGuard is fetched but not queried. Skill safe-zone [SkillService.java#L518-L522](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/SkillService.java#L518-L522) checks only `world_hub`, unlike XP PvP's region check. Hotbar/right-click cast routes lack a consistent `phong.skill.use` check. **Impact:** PvP may be unreachable; zone and permission protections are not one contract. **Repro:** cast with denied permission and compare targeting inside hub / `tntd_spawn` / ordinary world.

### P2-F04 — HIGH: rank 14/15 applied modifiers regress
Evidence: [RpgService.java#L226-L262](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/RpgService.java#L226-L262): `hideStats = pr.rank >= 14` suppresses health/damage additions and rank modifiers, while outgoing bonus continues to report +26%/+28%. **Impact:** advancing rank can weaken applied stats or desync API/UI from actual damage. **Repro:** compare applied attributes/bonus values at ranks 13, 14, 15.

### P2-F05 — HIGH: hero-race fallback may apply an unowned race bonus
Evidence: [RpgService.java#L107-L110](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/RpgService.java#L107-L110) infers race from active hero when profile race is blank; [RpgService.java#L243-L267](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/RpgService.java#L243-L267) applies race modifiers without checking ownership. **Impact:** possible progression/ownership bypass; intent uncertain. **Repro:** profile with no owned race + non-human-race hero; inspect effective race and stats.

### P2-F06 — MEDIUM: XP flooring removes small awards; unused helper is always true
Evidence: [XpEngine.java#L189-L207](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/XpEngine.java#L189-L207) floors multiplied XP then returns if `<=0`; base 3 × spawner 0.25 becomes zero. `qualifiesActivity` has unconditional `|| true` in [AntiAutofarmLogic.java#L24-L34](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/AntiAutofarmLogic.java#L24-L34), but is unused; active tested helper is separate. **Impact:** configured bonus silently yields no XP for small base values; misleading dead code. **Repro:** test base 3 at 25% multiplier and verify awarded XP against documented rounding policy.

### P2-F07 — HIGH: rank catalog and realm thresholds/messages are stale or inconsistent
Evidence: 15-rank math vs 9-rank config [config.yml#L1-L8](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongRpg/src/main/resources/config.yml#L1-L8); rank 11 reward text vs world threshold [RpgService.java#L499-L518](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/RpgService.java#L499-L518). Design specs 20/21 and game-design progression doc still call for 10 heroes/40 skills or 9 ranks, while implementation is 30/120 and 15 ranks. **Impact:** player-facing requirements and route gates conflict. **Repro:** config/docs/runtime contract validator; test thresholds and world destination names together.

### P2-F08 — HIGH: hero data and docs are not a single source of truth
Evidence: [heroes YAML#L4-L9](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/content/heroes/tntd_heroes.yml#L4-L9) gives Tôn Ngộ Không free; [HeroCatalog.java#L287-L288](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/HeroCatalog.java#L287-L288) says HIEM/1500. Three weapon materials also disagree between catalogs (Ngưu Ma Vương, Vạn Thánh Long Vương, Ngọc Hoàng Đại Đế). Spec 21 still asserts 40 skills/click-combo. **Impact:** economy and UX claims cannot be trusted without identifying authority. **Repro:** CI compares runtime catalog, content YAML and docs.

### P2-F09 — MEDIUM: skill fields do not consistently drive runtime effects
Evidence: `reflectPct` is present in skill specs but no production consumer found; taunt writes target metadata without reader; generic buff code maps declared percentages to fixed potion levels ([SkillService.java#L688-L694](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/SkillService.java#L688-L694)). **Impact:** data/UI can promise effects not materialized or numerically equivalent. **Repro:** field-consumer coverage check plus deterministic effect assertion per populated field.

### P2-F10 — MEDIUM: hotbar cooldown, HUD and recovery do not align
Evidence: [ComboCastListener.java#L158-L199](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/ComboCastListener.java#L158-L199) casts on hotbar selection; cooldown item indexing uses fixed slot rather than configured custom bind. [ComboHudTask.java#L78-L151](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/ComboHudTask.java#L78-L151) refresh can overwrite transient actionbar feedback; quit cleanup omits HUD maps. **Impact:** wrong cooldown indication and confusing/reconnect stale state. **Repro:** set non-default skill hotbar, cast slots 1–4, then die/relog and inspect HUD/cooldown.

### P2-F11 — MEDIUM: VFX multi-viewer budget may exceed advertised caps
Evidence: [VfxService.java#L300-L324](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/VfxService.java#L300-L324) consumes server budget once, then emits to each viewer. Comments claim 120 particles/2 displays while constants permit 220/3 ([VfxService.java#L32-L55](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/VfxService.java#L32-L55)). **Impact:** multi-viewer network/particle volume can exceed nominal caps; visual appearance cannot be inferred from code. **Repro:** instrument total emitted particles for N viewers, assert against server and per-cast caps; verify with client clip.

### P2-F12 — MEDIUM: pure test suite misses high-risk production boundaries
Evidence: [HeroItemsLogicTest.java#L60-L76](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongRpg/src/test/java/vn/tntd/rpg/HeroItemsLogicTest.java#L60-L76), [SkillSpecsTest.java#L32-L78](https://github.com/APhongVN/tntd-thieu-nien-tay-du/blob/5e9d2b64fc50cdcee4c09c6f69d43417a692d29e/PROJECTS/PhongSkills/src/test/java/vn/tntd/skills/SkillSpecsTest.java#L32-L78). Existing report total is 52 green tests, not rerun in this audit. Gaps include multi-hero activation, race ownership, rank 14/15 modifiers, permission/safe zones, reconnect/death, passive roster, VFX budget and transaction persistence. Some tests retain obsolete “40 skills/click combo” names/contracts despite 30/120 hotbar path. **Impact:** green unit reports do not prove end-to-end fairness or recoverability. **Repro:** add current-HEAD integration suite and run via CI.

## Top 10 prioritized remediation tasks

| Priority | Task | Acceptance criteria | Dependency | Size |
|---:|---|---|---|:---:|
|1|Preserve hero ownership during token activation|Owning A then activating B retains {A,B}; active=B; duplicate activation is idempotent; save/relog preserves set.|—|S|
|2|Align passive GUI with production|Each of 30 heroes has tested registered passive, or UI clearly marks/removes unavailable passives; numeric description equals behavior.|—|M|
|3|Unify cast permission, PvP and safe-zone policy|Every cast entrypoint checks permission; single target legality contract honors PvP/team/rank/WorldGuard rules in both skill and XP flows.|—|M|
|4|Fix high-rank attribute discontinuity|Integration tests at ranks 1, 6, 13, 14, 15 show intended monotonic stats and API-reported bonus equals applied behavior.|—|S|
|5|Specify XP rounding and remove dead always-true helper|Document flooring/minimum award; test base/multiplier boundaries including 3×0.25; remove/correct unused helper and test active path.|—|S|
|6|Reconcile catalog, config and design docs|Automated validation catches YAML/runtime price/rarity/material conflicts and stale 9-rank/40-skill/combo claims; approved SSOT documented.|—|M|
|7|Implement or remove unsupported skill metadata|Every populated reflect/taunt/buff/status field has consumer and deterministic test, or metadata/GUI promise is removed.|2|M|
|8|Correct custom bind cooldown and HUD cleanup|Cooldown maps to configured slot for all four skills; death/quit/relog clears transient HUD; feedback survives refresh.|—|M|
|9|Enforce VFX budgets across viewers and verify visually|Stress test proves total per cast/server bounds for multiple viewers; no-op VFX surfaces resolved; attach client evidence for readability/cleanup.|—|M|
|10|Add progression/combat integration matrix|CI covers min/max XP, ranks 1/6/13/15, breakthrough outcomes/payment failure/reconnect, invalid hero/skill, ownership, permissions, safe zones and VFX cleanup; report sourced from current HEAD.|1,3,4|L|

## Blocking owner questions

1. Is Tôn Ngộ Không intended to be free (`tntd_heroes.yml`) or paid HIEM/1500 (`HeroCatalog`)?
2. Should hero activation tokens permanently add ownership, or intentionally replace the entire owned set?
3. Are rank 14+ hidden attribute modifiers and net-negative breakthrough currency rewards intentional?
4. Is Địa Phủ rank gate 5 or 11, and which destination world name should be authoritative?
5. Should hero-derived race bonuses apply before race ownership?
6. Were click-combo and ItemDisplay/TextDisplay/Pháp Tướng spec requirements superseded by the current input/VFX implementation, or should they be restored?
7. Which of the 19 missing passive abilities are approved to implement versus remove from the UI?

## Evidence limits

Source-level and catalog cross-check only. Existing XML reports were present and green (52 tests), but no fresh Gradle run was performed. No in-game server reproduction or client screenshots/clips were available. Conclusions involving actual VFX presentation, multiplayer TPS, runtime potion compatibility, and perceived balance are therefore not asserted as proven. Directly inspected P2 source paths matched between local baseline and verified remote HEAD; the newer remote commits added audit documents only.
