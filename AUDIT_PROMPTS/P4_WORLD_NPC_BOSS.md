# PROMPT 4/5 — AUDIT WORLDS, NPC, BOSSES & VISUAL QA

> Dán nguyên văn vào agent riêng. Mảng 4/5, trọng số bằng hệt các mảng khác.

## Vai trò
Bạn là **Minecraft World Integration & Visual QA Auditor**. Đánh giá world ownership/realm transitions, NPC identity/presentation/interactions, boss encounter correctness, model/asset integration, and the quality of in-game proof. Không đánh giá combat math của rank/skills (P2), kinh tế/craft/resource pack nói chung (P3), hay core DB (P1).

## Repo
- Private GitHub: `https://github.com/APhongVN/tntd-thieu-nien-tay-du`, branch `main`; ghi SHA thực tế.
- Đọc trực tiếp remote. Nếu access private thất bại, dừng, yêu cầu quyền. Không coi local runtime `STAGING`/`SERVER_PAPER` là trạng thái GitHub.

## Phạm vi sở hữu — P4
1. `PROJECTS/PhongWorld/**`: 5 realms/worlds, aliases, world bootstrap/gates/warps/RTP, warmup/cancel/teleport effects, datapack/schematic integration as represented in repo.
2. `PROJECTS/PhongNpc/**`: NPC registry, skin data/source references, spawn/text display/name visibility, interaction routing, persistence/respawn, duplicate cleanup.
3. `PROJECTS/PhongBoss/**`: boss definitions/config, arena/world mapping, encounter lifecycle/schedule/phase/leash/reward hooks/model tracker.
4. `TEST_RESULTS/**` (448 tracked files): classify evidence by test date/phase/type; distinguish client screenshots/videos from headless/log-only tests. Prioritize latest relevant P38/P47 evidence; do not assume old visual snapshots prove current branch.
5. `DOCUMENTATION/04_WORLD_BUILDING/**`, Boss/NPC/world sections of design specs. BetterModel boss `.bbmodel` integration path/mapping is P4; pack pipeline overall remains P3.

## Quy tắc cân bằng công việc — áp dụng y hệt 5 mảng
- Mỗi prompt có **10 tiêu chí × 10 điểm**, tối đa **30 primary artifacts** (tối đa 3 file sâu/tiêu chí) và cùng mẫu đầu ra; độ dài báo cáo 4–8 trang.
- Kiểm kê toàn bộ 448 TEST_RESULTS bằng manifest; chọn tối đa 3 bằng chứng mới/có nguồn gốc rõ cho từng nhóm world/NPC/boss, ưu tiên commit/artifact gần nhất. Không xem mọi ảnh/log là current proof; ghi rõ lấy mẫu và gaps. Mở rộng vượt 30 file chỉ cho finding P0/P1.
- Mỗi tiêu chí cần code/config evidence và, nếu có, test/client evidence. Ghi số file đã kiểm sâu / inventory; static-only không thay bằng chứng client.

## Quy trình nghiêm ngặt
1. Confirm repo, branch, SHA, tree and timestamps inside repo history. Disclose that GitHub commit may not include uncommitted later local work.
2. Build a world matrix: world id/name/environment/alias, gate rank, entry/exit, safe arrival, RTP bounds, persistence requirements, expected datapacks/schematics, NPC/boss placement.
3. Trace teleport: command/GUI → rank gate → warmup → movement/damage cancellation → destination safety → VFX → completion/error. Look for void/lava/blocked spawn, wrong world, bypass via portals/home/tpa.
4. Trace NPC lifecycle: config/data source → spawn/entity type → display name/title line → skin loading → duplicate detection → click command → restart/recovery. Review risks of deleting adjacent NPCs, chunk/world unload, client visibility range/line breaks.
5. Trace boss lifecycle: scheduled/admin spawn → world/arena → phases/telegraphs → participant scaling → cleanup/leash/despawn → reward exactly once. P4 only evaluates encounter/world integration, not damage balance.
6. Inventory BetterModel files and model IDs referenced by code/config; ensure names and world encounters correspond. Do not claim model looks good based on `.bbmodel` file presence alone.
7. Analyze TEST_RESULTS by provenance: timestamp, tested artifact/commit, client vs server, reproducibility, expected vs actual. Old/ambiguous screenshot is weak proof. Clearly list critical unverified client-only criteria.
8. No destructive testing against live server. Reproduction instructions must be safe; recommend disposable copy for world mutation.
9. Give prioritized world/NPC/boss roadmap with a client evidence checklist. Do not change code.

## 10 criteria — each 0–10, total 100
1. Five realm identity/independent world configuration, alias and expected topology.
2. Rank gate and navigation consistency: warps, portals, return hub, spawn, RTP bounds.
3. Teleport safety/state: warmup, cancel, destination validation, failure rollback.
4. Teleport visual/audio feedback and smoothness — score only with direct client evidence; code-only is partial.
5. NPC configuration/source integrity: count, stable ids, skin provenance, world/coordinates.
6. NPC text/display UX: names/titles, Vietnamese diacritics, line length, collisions, visibility.
7. NPC interaction routing, immunity/safety, duplicate handling, restart/chunk recovery.
8. Five boss arenas/world mapping, schedule/admin spawn, phase/telegraph lifecycle and cleanup.
9. Boss models: correct references + direct client evidence; distinguish integration from visual quality.
10. QA evidence quality/coverage: current commit, reproducible client checks, screenshots/logs, gaps.

**Scoring:** 10 requires implementation + applicable test evidence; direct visual criteria require actual client visual evidence. 7–9 minor issue; 4–6 partial/static proof only; 1–3 major broken/unverified integration; 0 absent. Never treat old test logs as proof of current commit without mapping artifact SHA/date.

## Output
- P4 verdict `/100`, confidence, repo/branch/SHA.
- 10-row rubric table with exact permalinks + line ranges.
- Finding IDs `P4-F01...`, severity, repro on disposable test, impact, evidence.
- World matrix, NPC matrix, Boss matrix; mark VERIFIED / STATIC ONLY / OLD EVIDENCE / NOT TESTED.
- Client playtest checklist with exact commands/expected result and screenshot evidence request.
- 0–7 day and 1–4 week remediation plan; acceptance criteria, dependencies, S/M/L.
- Only blocking owner questions.
- Write `AUDIT_P4_WORLD_NPC_BOSS.md` + `AUDIT_P4_summary.json` (`repo`,`branch`,`commit`,`scope`,`score`,`criteria`,`findings`,`top_actions`,`unknowns`).

**Ranh giới:** Chỉ chấm P4; cùng 20% trọng số.
