# P9 FULL AUDIT — KIỂM KÊ TOÀN BỘ & ĐÁNH GIÁ (2026-12-21)

## 1. Kiểm kê source (số thật, đo từ filesystem)

| Hạng mục | Số |
|---|---|
| Java main | **147 file / 33,094 dòng** |
| Java test (JUnit) | 41 file · **195 test** (41 suite, 0 fail) |
| GameTest (Fabric) | 12 file · **30 test** |
| Package lớn nhất | `systems` 40 · `gui` 18 · `skills` 14 · `gametest` 12 · `utils` 10 · `security` 10 |
| Lệnh gốc đăng ký | **157** (sau khi bỏ tiền tố `tntd`) |
| TODO/FIXME còn lại | **0 thật** (2 match là comment lịch sử + regex AntiBot) |
| `catch (Throwable ignored)` | 157 (chủ yếu ở ModEvents 47 — event handler, cố ý không để crash tick) |
| Mixin | 1 config + 2 mixin (ExplosionBehavior, ServerPlayerEntity.dropSelectedItem) |

## 2. Đánh giá từng hệ thống (bằng chứng + trạng thái)

| Hệ thống | Trạng thái | Bằng chứng | Ghi chú |
|---|---|---|---|
| Lệnh & quyền sở hữu tên | **TỐT** | 157 lệnh; JUnit `CommandCollisionContractTest` 10 test + GameTest `CommandTreeGameTests` dựng dispatcher thật | Không còn tiền tố tntd; không chiếm `trade/lp/reload` |
| Jail / Mute | **TỐT** | `PunishmentManager` + 8 JUnit + 3 GameTest (leash/expire/cell) | Ô giam dựng on-demand (JailCell) |
| Home / Warp | **TỐT (P9 sửa)** | `/home` trần + `/sethome` trần + `/delhome` trần mới + `resolveHomeName` + tab-suggest | Trước: `/home` trần = Unknown command |
| Help GUI | **TỐT (P9 sửa bug)** | 14/14 topic có nội dung (trước 6/14 + 4 topic hiện "đang hoàn thiện" do khoá switch sai); `HelpTopicCoverageTest` 3 JUnit | |
| Hero GUI | **TỐT (vanilla)** | `VanillaHeroGui` 54ô, đổi tướng có phí | Chưa xem bằng mắt |
| Trade 54ô | **TỐT** | `VanillaCraftTradeGui` (nhiều nguyên liệu) + `/npctrade offers` bản cũ | Chưa xem bằng mắt |
| Bảng quản trị | **TỐT** | `/panel` 5 tab + `/perm op|deop|info` + LuckPerms read-only | |
| Bảo vệ SafeZone | **TỐT** | break/place/pvp/explode/drop; 3 GameTest chứng minh hành vi (TNT không phá trong zone, phá ngoài zone) | Mixin không xung đột mod khác |
| Antibot/Anticheat/Combat | **TỐT** | 11 test Wave11 + hooks | |
| Kinh tế/Quest/NPC/Cultivation/Boss | **TỐT (từ trước)** | 195 JUnit + 30 GT | |
| Mod compatibility | **Đã kiểm kê** | 77 file QA (66 bật/11 tắt) + 80 file primary; 4 mod overlap chờ quyết định | |
| Runtime client (visual) | **CHƯA** | cần mắt người (BLK-12/14) | Model phiên này không đọc ảnh |

## 3. Lỗi tìm thấy trong đợt audit này (và đã sửa)

| # | Lỗi | Bằng chứng | Sửa |
|---|---|---|---|
| A1 | `/home` trần, `/sethome` trần, `/delhome` trần **không tồn tại** (chỉ có dạng `<tên>`) → người chơi gõ `/home` nhận "Unknown command" | `ModCommands` literal("home").then(argument) không có .executes() | thêm `.executes()` trần cho cả 3 + `resolveHomeName` (ưu tiên tên "home" → home đầu tiên) + tab-suggest tên home |
| A2 | `HomeWarpManager.setWarp/goWarp/deleteWarp/listWarps` = **dead code** (không lệnh nào gọi) trong khi help cũ quảng cáo `/warp set` | grep callers = 0 | **KHÔNG** thêm `/warp` vì `essential_commands` đang bật `enable_warp=true` (sẽ tạo xung đột mới như P8) → ghi nhận dead code, để essential lo warp |
| A3 | `/home <tên>` khi chưa đặt → im lặng (return false, không thông báo) | `goHome` return false không message | thêm thông báo hướng dẫn `/sethome <tên>` |
| A4 | Trùng tên còn lại: `day`, `night`, `fly` (TNTD ↔ essential_commands) | quét 157 lệnh × 65 literal essential | **Không sửa**: cả 2 phía đều gate permission level 2 + cùng chức năng → vô hại |


## 3b. LỖI CRITICAL phát hiện sau (đợt sâu hơn) — NGƯỜI MỚI KHÔNG CHỌN ĐƯỢC TƯỚNG

| # | Lỗi | Bằng chứng | Sửa |
|---|---|---|---|
| **C1** | **Người mới bị chặn hoàn toàn**: `STARTING_BALANCE = 1000` < `HERO_SWITCH_COST = 2500`, và `switchHeroPlayer` **trừ phí cả lần chọn đầu** (khi `playerHeroes` chưa có). Đường miễn phí cũ `confirmHero` (RpgGuis) bị bypass khi P9 route hero GUI sang `VanillaHeroGui` → **không thể chọn tướng → kẹt toàn bộ gameplay** (skill, boss, quest none). GUI lại hiển thị "MIỄN PHÍ (lần đầu)" — mâu thuẫn | `MoneyLedger.STARTING_BALANCE=1000`, `HeroCommands.HERO_SWITCH_COST=2500`, `switchHeroPlayer` không phân biệt lần đầu; grep `confirmHero` = chỉ còn trong nhánh legacy không gọi | `switchHeroPlayer`: `firstChoice = current==null||empty` → **không kiểm số dư, không trừ tiền**; chỉ lần ĐỔI sau mới thu $2500; thông báo "(miễn phí lần đầu)". Test `firstHeroChoiceIsFreeAndLaterSwitchesCost` khoá cả logic lẫn bất biến `STARTING_BALANCE < COST ⇒ phải free-first` |
## 4. Còn để mở (trung thực)

- **BLK-12/14**: runtime client visual — cần người xem (jail/mute/panel/perm/hero/trade/help/anti-drop).
- 4 mod overlap (antilog, phongcheckprofiles, noobtrade, panda-anti-spam): chưa click-test.
- Primary chưa tắt `enable_home/enable_rtp` (chỉ cần khi promote P9).
- 157 silent catches: đa số ở event handler là cố ý (không để crash tick); rà từng cái là việc lớn, chưa làm.
