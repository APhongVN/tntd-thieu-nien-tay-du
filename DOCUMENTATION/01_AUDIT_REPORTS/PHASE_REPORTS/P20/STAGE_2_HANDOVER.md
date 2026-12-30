# STAGE_2_HANDOVER.md — Handover từ Stage 1 → Stage 2 (P13 Vanilla GUI)

> Stage 1 HOÀN THÀNH. Stage 2 tiếp tục trên CÙNG source tree này. Không làm lại phần đã VERIFIED.

## Source root
`C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\PROJECTS\ThieuNienTayDu\`

## Git
- Branch: `release/v1.0.0-stabilization`
- HEAD: `3fcd00d2bdca15b6be7c08a8659cd3df5d8f13dc`
- Dirty paths: 96+ (toàn bộ là work P13 chưa commit — đúng quy tắc không commit)
- Source GỐC (OutsideBackups): KHÔNG sửa, git gốc giữ nguyên.

## Source files changed (P13, trong workspace copy)
- MỚI: `npc/NpcIdentity.java`, `npc/NpcTemplate.java`, `npc/NpcRegistry.java` (+ 2 test file)
- MỚI: `gui/VanillaMenu.java`, `gui/VanillaTradeGui.java`, `gui/VanillaHelpGui.java`
- SỬA: `systems/NpcManager.java` (hasNpcNamed canonical + reconcileP13 + P13_TEMPLATES)
- SỬA: `events/ModEvents.java` (wire reconcileP13 + VanillaMenu cleanup on disconnect)
- SỬA: `gui/RpgGuis.java` (openHelpGui/openNpcTradeGui/openQuestNpcGui → vanilla; legacy SGui private)
- SỬA: `commands/MarketCommands.java` (/shop → VanillaTradeGui)
- SỬA: `races/RaceGui.java`, `config/TutorialManager.java`, `systems/ClanManager.java`, `systems/DailyQuestManager.java`, `gui/MarketGuis.java` (→ vanilla; legacy SGui private)

## P13 NPC components (VERIFIED, test 18 unit PASS)
NpcIdentity (key grammar tntd:v1:scope:role + translit VN), NpcTemplate, NpcRegistry (reconcile idempotent), reconcileP13 wired, world backfill 5/14 NPC.

## GUI components migrated (player-facing, 8/8)
Help, Shop, NPC Trade, Quest NPC, Race, Tutorial, Clan, Daily Quest, Daily Reward — tất cả qua VanillaMenu (chest container vanilla), legacy SGui giữ private.

## GUI components remaining (Stage 2 backlog)
- Admin GUIs: ItemEditGui, NpcTradeAdminGui, TradeEditorGui (đã có permission check server-side; cần vanilla reimplement an toàn — xem STAGE_2_BLOCKER_REGISTER).
- NpcTradeGui sell-flow + pagination sâu hơn (hiện buy-only qua ShopManager).
- Clan: role/leadership transfer/leaderboard/team chat (hiện read-only overview).
- Tutorial: completion-gate integration (hiện navigation + progress).
- Remove SGui dependency (chỉ khi admin GUIs xong — §8).

## SGui references remaining
16 class vẫn có import SGui (legacy private methods + admin GUIs chưa migrate). Dependency `eu.pb4:sgui` trong build.gradle CHƯA remove (còn module dùng — đúng §8).

## Backup source status
`PROJECTS\TntdBackup` có sẵn (TntdBackup-1.0.0-P2, SHA 8E494DF3…). Chưa migrate vào source TNTD (module riêng).

## Unit test results
JUnit **67/67 PASS, 0 failures** (build/test-results XML). Gồm 18 NPC identity + 49 regression.

## GameTest results
runGameTest chạy 9 test, server shut down sạch, BUILD SUCCESSFUL (không có test fail trong log).

## Build status
**BUILD SUCCESSFUL in 27s** (full: compile + test + remapJar + runGameTest).

## Artifact paths + SHA-256
- Stage 1 candidate: `RELEASES\ThieuNienTayDu-1.0.0-P13-stage1.jar` — 797,597B — SHA `38A6EAE4653030F82E4D3EB1B812A65CC1C16776EFAF739251DF60B06256A661`.
- P13 NPC candidate (trước GUI): `RELEASES\...P13-npc-hardening.jar` SHA `CF75489C…D450`.
- P12 (KHÔNG thay): `27D629E4C3B65BFACC4310FD5A8BE883AD065DE0B22DE3AB034C424E677CCAD9`.
- KHÔNG cài candidate nào vào instance (chờ owner runtime test).

## Current world path
`instances\1.21.11(1)\minecraft\saves\TNTD_RADMIN_WORLD` (14 NPC, 9 có stableKey, 0 dup). Original World KHÔNG đụng.

## Next exact action (Stage 2)
1. Đọc file này + NEXT_ACTION.md + STAGE_2_BLOCKER_REGISTER.md.
2. Migrate admin GUIs (ItemEdit/NpcTradeAdmin/TradeEditor) sang vanilla có permission re-check + audit.
3. Sâu hóa NpcTradeGui (sell-flow, pagination), Clan (role/transfer/leaderboard).
4. Sau khi hết SGui dùng: evaluate remove dependency (§8).
5. Build + test + copy JAR candidate mới.
6. Vanilla runtime verify vẫn cần peer thật (external — không tự làm).

## Safety constraints
- Không sửa source gốc / P12 / Original World / git gốc.
- Không cài artifact vào instance trước quality gate + owner test.
- Không tuyên bố vanilla runtime PASS khi chưa có peer thật.
- Không force-kill Minecraft; tối đa 1 client.