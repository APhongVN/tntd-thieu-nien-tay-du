# TNTD Vanilla Client Compatibility — Phase 1 Audit (source-level)

> Ngày: 17/12/2026. Phạm vi: audit STATIC source của TNTD P12 (đọc, không sửa) để phân loại
> module theo yêu cầu vanilla-client §0/§4. Đây là audit nguồn; CHƯA phải runtime validation
> với vanilla peer thật (xem §"Chưa kiểm chứng").

## Phương pháp
Quét toàn bộ `src/main/java/A_TNTD/rpg/**` cho các tín hiệu bắt buộc client mod:
custom packet (PayloadTypeRegistry/ServerPlayNetworking), registry sync, custom item/block/entity,
custom ScreenHandler/MenuType, client renderer, keybind, client event, forced resource pack.

## Phân loại module

| Module | Tín hiệu phát hiện | Phân loại | Bằng chứng |
|---|---|---|---|
| TntdNet (Hello/Cast/Cd/State/Progress) | CustomPayload + PayloadTypeRegistry + ServerPlayNetworking.send, **nhưng có guard `ServerPlayNetworking.canSend()`** trước mọi send | **A — Server-side compatible (graceful degrade)** | TntdNet.java safeSend(): `if (!ServerPlayNetworking.canSend(p, payload.getId())) return;` → vanilla client không nhận payload, server không crash, gameplay core vẫn chạy |
| NPC Trade GUI | `ScreenHandlerType.GENERIC_9X6` (vanilla container) + SGui SimpleGui/GuiElementBuilder; sgui **bundled** trong JAR (`META-INF/jars/sgui-1.6.0+1.21.jar`) | **C — Requires client mod (redesign needed)** | NpcTradeGui.openTrade() dùng SGui SimpleGui.open() — SGui là client-side lib; vanilla client KHÔNG render được GUI này. Cần redesign sang vanilla chest menu (ChestMenu/GenericContainer) hoặc ghi nhận là enhancement |
| Boss/Health visual | BossBar + Scoreboard (vanilla) | **A — Server-side compatible** | ModCommands.java:510-523, BossConfigManager.java:50-71 dùng BossBar/Scoreboard |
| World structure | WorldBaker dùng vanilla Blocks (QUARTZ_BRICKS, GOLD_BLOCK, DEEPSLATE_TILES, STONE_BRICKS...) | **A — Server-side compatible** | WorldBaker.java:182-728, toàn bộ vanilla blocks, không custom registry |
| Auth | AuthManager/AuthBootstrap = gameplay-session predicate; authentication thật thuộc PhongAuthMod (ngoài TNTD) | **A — Server-side (session)** | AuthManager.isAuthenticated() chỉ check networkHandler; không phụ thuộc client mod |
| Commands | ServerCommandSource + brigadier, permission qua Permission.Level(2) | **A — Server-side compatible** | ModCommands/AuthBootstrap.hasAdminPermission() |
| Rewards/Economy | ShopManager/AuctionManager + DataManager, route qua vanilla item ids | **A — Server-side compatible** | PHASE_11 report: "vanilla item ids only, NO second economy" |
| 81 Kiếp Nạn | KiepNanEngine — server-authoritative, mob tag-death, vanilla barrels | **A — Server-side compatible** | PHASE_11 report |

## Kết luận Phase 1
- **Đa số core gameplay = Class A (server-side, vanilla-compatible)**: world structure (vanilla blocks), boss/health (BossBar/Scoreboard), commands, economy (vanilla items), trials, auth-session.
- **Custom packets có graceful degrade**: TntdNet guard `canSend()` → vanilla client không crash, chỉ không nhận HUD sync (State/Progress). Đây là enhancement, không phải gameplay bắt buộc.
- **1 điểm cần redesign (Class C): NPC Trade GUI dùng SGui** — vanilla client không thấy GUI giao dịch. Cần chuyển sang vanilla container menu nếu muốn vanilla player mua bán qua NPC. Ghi nhận là công việc tương lai, KHÔNG tự sửa source trong Phase này (chỉ audit).

## Chưa kiểm chứng (trung thực — không tuyên bố PASS giả)
- CHƯA có vanilla peer thật kết nối để xác nhận gameplay thực tế.
- CHƯA chạy runtime để xem vanilla client join có lỗi handshake không.
- SGui GUI: cần test thực tế với vanilla client để chắc chắn nó fail-safe (không crash server) chứ không chỉ đọc nguồn.
- Các kết luận trên là SOURCE-LEVEL; runtime validation là gate còn lại.