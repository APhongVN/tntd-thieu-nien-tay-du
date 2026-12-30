# VANILLA_GUI_ARCHITECTURE.md — TNTD Vanilla GUI Engine (P13)

## Mục tiêu
Mọi GUI gameplay cốt lõi phải hoạt động với Minecraft Java vanilla 1.21.11 KHÔNG cài Fabric/TNTD client mod.

## Nguyên tắc kiến trúc (đã implement, verify compile)
1. **Không custom client packet** — dùng `OpenScreenS2CPacket` vanilla (client đã biết).
2. **Không custom Screen class/registration** — dùng `GenericContainerScreenHandler` + `ScreenHandlerType.GENERIC_9X{1..6}` (vanilla container có sẵn).
3. **Không client-side Fabric** — toàn bộ logic server-side.
4. **Không SGui** cho GUI đã migrate — dùng ItemStack + DataComponentTypes (CUSTOM_NAME, LORE) vanilla.
5. **Server-authoritative** — giá/item/quyền/sở hữu re-check tại thời điểm xác nhận; client không được tin.

## Thành phần (file mới)
| File | Vai trò |
|---|---|
| `gui/VanillaMenu.java` | Engine nền: mở vanilla chest menu, consume click server-side (subclass onSlotClick, không gọi super → item không bao giờ di chuyển), anti-spam 150ms, cleanup disconnect |
| `gui/VanillaTradeGui.java` | Shop/trade: offers + price/stock lore + pagination 45/trang + balance + buy qua ShopManager.buyItem (atomic TransactionJournal) |
| `gui/VanillaHelpGui.java` | Help Center: 14 chủ đề, navigation, chỉ hiện nội dung player |

## Luồng click (vanilla-safe)
1. Server mở menu: `new GenericContainerScreenHandler(type, syncId, playerInv, viewInv, 0)` + gửi `OpenScreenS2CPacket`.
2. Vanilla client render như normal chest — không cần mod.
3. Client click → packet C2S vanilla → server `onSlotClick` override → KHÔNG super (consume) → dispatch `MenuListener.onClick(slot)`.
4. Listener chạy business logic server-side (mua/điều hướng), re-validate, rồi `repaint`/re-render.
5. Item không bao giờ thực sự di chuyển vào menu (view là SimpleInventory riêng, click bị consume).

## Anti-abuse
- Rate-limit click 150ms/player (VanillaMenu.LAST_CLICK).
- Buy delegate ShopManager.buyItem: journal PREPARED→COMPLETED, chống double-spend, rollback/recovery.
- Permission: command admin vẫn gate riêng (PERMISSION_MATRIX); GUI player không暴露 admin command.

## Trạng thái migration (xem SGUI_DEPENDENCY_INVENTORY.csv)
- MIGRATED: Help (/helpbook), Shop (/shop).
- PENDING (cùng engine): NpcTradeGui click-path, Tutorial, Race, Clan, DailyQuest, NpcQuest, admin GUIs.
- SGui dependency CHƯA remove (còn module dùng) — đúng §8.

## Verify
- Compile PASS từng bước; full build SUCCESSFUL 59s; GameTest 9/9; JUnit 67/67.
- Candidate JAR: `RELEASES/ThieuNienTayDu-1.0.0-P13-vcandidate2.jar` SHA `6F6B39F5…417B05` (790,848B), classes Vanilla* có mặt.
- **VANILLA RUNTIME VERIFIED: CHƯA** — cần vanilla peer thật (BLK-02). Không tuyên bố PASS qua unit test.