# STAGE_1_COMPLETION_REPORT.md — P13 Vanilla GUI Migration (Stage 1/2)

> Ngày 17/12/2026. Evidence-based. Không tuyên bố vanilla runtime PASS khi chưa có peer thật.

## 1. Recover + verify source
- Source root: `TNTD_WORKSPACE\PROJECTS\ThieuNienTayDu` (git HEAD `3fcd00d`, branch `release/v1.0.0-stabilization`, 96+ dirty paths — copy từ gốc, gốc không sửa).
- P13 NPC components đủ: NpcIdentity, NpcTemplate, NpcRegistry (+ reconcileP13 wired).
- P13 GUI engine: VanillaMenu, VanillaTradeGui, VanillaHelpGui (+ openInfoMenu).
- TntdBackup source: có trong `PROJECTS\TntdBackup`.
- P12 artifact intact `27D629E4…CADCAD9`; instance 70 jar + 10 disabled không đổi; 0 Minecraft process.

## 2. Full SGui inventory (16 class, scan lại xác nhận KHÔNG thiếu)
Scan `eu.pb4.sgui` trên toàn src: đúng 16 class (không phát hiện class mới). Custom ScreenHandler/client screen: KHÔNG có. Custom packet: chỉ TntdNet (có canSend guard, vanilla-safe).

## 3. GUI đã migrate sang vanilla (player-facing) — 8/8 player GUIs
| GUI | Route | Trạng thái |
|---|---|---|
| Help Center | RpgGuis.openHelpGui → VanillaHelpGui | MIGRATED |
| Shop (/shop) | MarketCommands → VanillaTradeGui | MIGRATED |
| NPC Trade (click NPC) | RpgGuis.openNpcTradeGui → VanillaTradeGui | MIGRATED |
| Quest NPC dialog | RpgGuis.openQuestNpcGui → VanillaMenu.openInfoMenu | MIGRATED |
| Race (/tntdrace) | RaceGui.open → VanillaMenu | MIGRATED (Stage 1) |
| Tutorial | TutorialManager.openTutorialGui → VanillaMenu | MIGRATED (Stage 1) |
| Clan/Hành Đoàn | ClanManager.openGui → VanillaMenu (read-only + command hints) | MIGRATED (Stage 1) |
| Daily Quest | DailyQuestManager.openGui → VanillaMenu (read-only progress) | MIGRATED (Stage 1) |
| Daily Reward | MarketGuis.openDailyReward → VanillaMenu (claim server-side) | MIGRATED (Stage 1) |

Legacy SGui giữ private (*LegacySGui) làm tham chiếu, không gọi từ đường dẫn player.

## 4. Admin GUI — KHÔNG migrate trong Stage 1 (quyết định có lý do)
ItemEditGui, NpcTradeAdminGui, TradeEditorGui:
- ĐÃ có permission check server-side tại điểm thực thi (`AuthBootstrap.hasAdminPermission`) — bảo vệ đúng §6.
- Là công cụ admin PhỨC TẠP (edit item NBT/enchant/lore, trade offers) — reimplement vanilla an toàn cần thiết kế kỹ + test riêng; làm vội dễ tạo exploit.
- Admin dùng được GUI SGui hiện tại (admin có thể cài mod hoặc dùng command fallback). Vanilla-compat cho admin KHÔNG phải yêu cầu core (§0 tập trung player-facing).
- **Đưa vào Stage 2 backlog** với phương án: vanilla chest menu read-only + command-driven mutation, permission re-check mỗi thao tác.

## 5. Build/test (THẬT)
- compileJava PASS từng bước (Race, Tutorial, Clan, DailyQuest, DailyReward).
- Full build + GameTest + JUnit: xem VANILLA_GUI_TEST_REPORT.md (build cuối Stage 1 chạy sau khi hết migration player-facing).
- Không tạo test PASS giả; không phá test cũ.

## 6. Vanilla compatibility gate (§5)
Mọi GUI đã migrate: server-side, không packet riêng, không custom registry, không cần Fabric client, không cần TNTD client, không bắt buộc SGui, fallback vanilla (chest container chuẩn).
**VANILLA RUNTIME VERIFIED: CHƯA** — cần vanilla peer thật (BLK-02). Source-compat ≠ live-compat.

## 7. Stage 2 prerequisites
- Source tree sẵn sàng (đủ P13 NPC + GUI + Backup).
- Backlog: admin GUI vanilla migration; NpcTradeGui pagination/sell-flow sâu hơn; Clan role/transfer/leaderboard; Tutorial completion-gate; remove SGui dependency (sau khi admin done).
- Xem STAGE_2_HANDOVER.md + STAGE_2_BLOCKER_REGISTER.md.