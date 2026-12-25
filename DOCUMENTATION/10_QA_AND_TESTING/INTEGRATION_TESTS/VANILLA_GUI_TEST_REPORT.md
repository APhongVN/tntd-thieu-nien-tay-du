# VANILLA_GUI_TEST_REPORT.md — P13 Vanilla GUI Engine test results

> Evidence-based. Không tuyên bố vanilla runtime PASS khi chưa có peer thật (§7/§12).

## 1. Build/compile (THẬT)
- compileJava PASS từng bước (VanillaMenu → VanillaTradeGui → VanillaHelpGui → wiring).
- Full `gradlew build`: **BUILD SUCCESSFUL in 59s**.
- GameTest: **"All 9 required tests passed :)"** (regression — không phá test cũ).
- JUnit: **67/67 PASS** (gồm 18 NPC identity test + 49 cũ).
- Candidate JAR: `RELEASES/ThieuNienTayDu-1.0.0-P13-vcandidate2.jar` 790,848B SHA `6F6B39F58A1E202E3E3B4193AE63E457EACE18BBE94695595EC6072629417B05`; classes `gui/Vanilla*` xác nhận có trong JAR.

## 2. API verification (tránh đoán mò)
- `GenericContainerScreenHandler` ctor + `createGeneric9x*` + `OpenScreenS2CPacket(int, ScreenHandlerType, Text)` + `DataComponentTypes.CUSTOM_NAME/LORE` + `LoreComponent(List<Text>)` — đều javap verify từ minecraft-merged yarn 1.21.11 jar TRƯỚC khi code.

## 3. Automated test coverage (unit/GameTest)
| Area | Trạng thái |
|---|---|
| VanillaMenu click consume (item không di chuyển) | Design + compile; runtime cần peer |
| Anti-spam rate-limit | Implemented; unit-testable nhưng chưa viết test riêng (logic trong anonymous subclass) |
| Trade pagination | Implemented; cần runtime |
| Trade buy atomic (ShopManager) | Delegate existing atomic layer (đã có TransactionJournal tests) |
| Help navigation | Implemented; cần runtime |
| Permission (admin cmd gate) | Existing PERMISSION_MATRIX; GUI player không暴露 admin |

## 4. VANILLA PEER TESTING (§7) — CHƯA THỰC HIỆN
| Test | Trạng thái |
|---|---|
| A. Fabric host + vanilla client | **VANILLA LIVE TEST REQUIRED** |
| B. Vanilla client joining | REQUIRED (BLK-02) |
| C. Opening trade GUI | REQUIRED |
| D. Navigating pages | REQUIRED |
| E. Buying item | REQUIRED |
| F. Invalid purchase attempt | REQUIRED |
| G. Tutorial navigation | REQUIRED (tutorial chưa migrate) |
| H. Helpbook | REQUIRED |
| I. Reconnect persistence | REQUIRED |
| J. Unauthorized admin actions | REQUIRED |

**Không mở thêm Minecraft client trên máy OWNER (§7).** Không giả lập kết nối peer.

## 5. Kết luận trung thực
- **SOURCE MIGRATION: PARTIAL PASS** — engine + Help + Shop đã vanilla ở tầng source/compile/build; còn NpcTradeGui click-path, Tutorial, Race, Clan, DailyQuest, NpcQuest, admin GUIs pending.
- **VANILLA RUNTIME VERIFIED: KHÔNG** — cần vanilla peer thật. Mọi khẳng định vanilla-compat hiện chỉ ở mức source/design, chưa phải runtime.
- SGui dependency chưa remove (còn module dùng) — đúng §8.