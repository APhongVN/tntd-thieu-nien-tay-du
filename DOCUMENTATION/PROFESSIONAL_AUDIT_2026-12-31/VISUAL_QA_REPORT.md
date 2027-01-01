# VISUAL QA REPORT — TNTD

**Date:** 2026-12-31 (UTC+7) · **Current build visual status:** BLOCKED / NOT PROVEN  
**Evidence boundary:** Static source/config + historical screenshots dated Dec 18–19 2026. No current Paper 1.21.11 live client screenshots/clips tied to HEAD `5e9d2b64fc50cdcee4c09c6f69d43417a692d29e` or working branch were captured.

## 1. Image inventory

Total image files discovered in workspace (PNG/JPG/JPEG/WEBP, excluding backups/archive/server/staging/pack world tiles): **79**. Groups:
- `TEST_RESULTS/VISUAL_QUALITY_A4/in_game/` — 20+ PNG (hub/spawn/pad/portal, main screenshots)
- `TEST_RESULTS/VISUAL_QUALITY_A4/client_qa/` — 5 old client frames
- `TEST_RESULTS/VISUAL_HUB_A3_QA_20261218/evidence_a2/` and `evidence_a3/` — hub views/sections (Dec 18)
- `TEST_RESULTS/P2_QA_20261219/` — join/vanilla pack prompt/pack warning/chat (Dec 19)
- `PROJECTS/ThieuNienTayDu/run/world_*/icon.png` — server icons (not player GUI)
- `PROJECTS/PhongNpc/src/main/resources/A_PhongVN_skin.png` — NPC skin

All original images untouched.

## 2. Contact sheets reviewed

Artifacts created under `DOCUMENTATION/PROFESSIONAL_AUDIT_2026-12-31/evidence/`:
- `evidence_a3_contact_sheet.jpg` (first 8 `evidence_a3` frames)
- `in_game_contact_sheet.jpg` (first 8 `VISUAL_QUALITY_A4/in_game` frames)
- `P2_QA_20261219_contact_sheet.jpg` (first 8 `P2_QA_20261219` frames)

Individual high-resolution inspection: `TEST_RESULTS/VISUAL_QUALITY_A4/in_game/005_hub_from_south_live.png`.

## 3. Historical visual observations (NOT current-build PASS)

1. **A3 hub frames (`evidence_a3`):** gray/white blocky gateway and towers, unobstructed sky, sparse floor details and bright color pads; aerial frame `a3_04_aerial_plaza.png` appears nearly all sky-blue (camera/FOV/position issue or missing ground) and `a3_05_east_lane_to_portal.png` nearly all beige (camera inside block/ceiling); `a3_02_gate_eave_closeup.png` shows overlapped/compressed sign/roof beams. Severity MEDIUM (historical visual evidence; needs current rebuild). Player impact: hub readability/navigation could fail if same result persists; not attributable to current branch.
2. **A4 in-game frames (`in_game`):** Minecraft 1.21.11 Singleplayer window title visible (not server); HUD overlays chat text/title/Zoom; red/purple title and multiple chat strings overlap 3D view; frame `005_hub_from_south_live.png` shows gray stone plaza, quartz-style arch, green/blue/red pads, simple NPC label «Thương Nhân Tam Giới» and villager model; no ornate theme detail or clean spacing between sign/NPC/cube item; `006_spawn_pad_to_celestial_gate.png` displays a fire/lava burst and a white «Unknown command»/chat error overlay; `007_hub_wide_south.png` appears dark dirt/grass wall obstructing view. Severity HIGH (historical); must verify current Paper/pack HUD/readability and 5 realms.
3. **P2 QA frames (`P2_QA_20261219`):** vanilla pack prompt on join ("This server recommends ..."), pack declined path with chat errors «Unknown or incomplete command, see below for error», resource pack download prompt/percentage display top-right; client frames show «Multiplayer (third-party server)» vs old singleplayer; no hero/skill/shop/tooltip GUI captures; no five-realm captures. Severity MEDIUM as historical UX evidence.
4. **Resource pack:** 847 source files, 269 item definition JSONs, 0 invalid JSON; `pack.mcmeta` format 75 (`min_format [75,0]`, `max_format [75,255]`); deployed ZIP 846 entries CRC valid (~0.9 MB). Static visual fidelity/icon alignment/tooltip contrast not claimed without fresh client inspection.

## 4. Live capture matrix (current build) — BLOCKED

| Area | Status | Reason / Needed action |
|---|---|---|
| Hub current Paper build | BLOCKED | No server/client processes running (process guard); schedule controlled staging single client capture |
| 5 dedicated realms (`world_hoa_qua_son`, `world_long_cung`, `world_dia_phu`, `world_thien_dinh`, `world_tay_thien`) | BLOCKED / FAIL disk | Folders absent; branch config maps them but Paper must generate/load after backup/owner approval |
| NPC groups / 5 bosses / BetterModel | BLOCKED | No current client/runtime model proof; BetterModel JAR major 69 Java25 dependency |
| Shop / Auction / Profile / Hero / Skill / Quest / Progression / Onboarding GUI | BLOCKED | No current screenshots; static GUI code review only |
| Tooltip + Vietnamese glyph + pack scenarios | BLOCKED | No current client; old `P2_QA_20261219` only shows vanilla pack prompt |
| Current build visual quality sign-off | BLOCKED | Must compare before/after with exact screenshot file paths tied to release SHA |

## 5. Fix guidance for visual issues (do not ship blind polish)

- Establish 1280x720/1920x1080 screenshots per menu with zero chat/HUD overlay where evaluating GUI, plus live overlay captures separately.
- Fix hub camera cross-section and light levels from `evidence_a3` teleports before judging structures; replace dense gray panes with intentional headers/accent/icons; validate Vietnamese font rendering in actual client.
- Verify NPC scale/hologram spacing/collision; current BetterModel model render and hitbox untested.
- Validate every GUI hyperlink/button feedback, tooltip width, and item icon representative via current client tests; do not infer from JSON only.
- Resource pack changes must keep `pack_format 75` and flat archive root; test SHA-1/URL distribution prompt from LAN without exposing server to Internet.

## 6. Conclusion

Visual QA for current build is **BLOCKED**, not PASS. Historical screenshots show concrete layout/overlay/pack-prompt issues predating this audit; new screenshots on the current Paper build are mandatory before release.
