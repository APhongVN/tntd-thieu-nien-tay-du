# WAVE P8 — COMMAND COLLISION FIX (2026-12-20)

Đóng phần **tĩnh** của BLK-14: chứng minh lệnh TNTD bị trùng tên với mod khác / vanilla,
rồi sửa để TNTD không chiếm tên lệnh của ai.

## 1. Chứng minh (bytecode + thí nghiệm sống)

`com.mojang.brigadier.tree.CommandNode.addChild` (javap trên brigadier 1.3.10):

```
existing = children.get(child.getName());
if (existing != null) {
    if (child.getCommand() != null) existing.command = child.getCommand();   // ĐÈ
    for (child of child.getChildren()) existing.addChild(child);            // GỘP
} else { children.put(...); }                                               // MỚI
```

`requires()` **không** bị thay → bản đăng ký **trước** giữ predicate, bản đăng ký **sau**
lấy command. Thí nghiệm sống (`DupProbe3`/`DupProbe4`): đăng ký trùng **không ném lỗi**;
`/trade` chạy command của bản sau, `/trade <target>` vẫn thuộc nhánh của bản kia.

### Chủ sở hữu thật của các tên trùng (quét 65 JAR QA, `P11_TNTD_COLLISION_SCAN.txt`)

| Tên lệnh gốc | Mod / vanilla sở hữu | Bằng chứng |
|---|---|---|
| `trade` | `trade-1.4.2+1.21.11.jar` | `javap net.borisshoes.trade.Trade`: `literal("trade").then(argument("target"))` + `tradeaccept/deny/cancel/config` |
| `home`, `rtp`, `day`, `night`, `fly`, `reload`, `warp`, `tpa`… | `essential_commands-0.38.6-mc1.21.11.jar` | `EssentialCommandRegistry` literals + `EssentialCommands.properties` (`enable_home=true`, `enable_rtp=true`, `enable_day=true`…) |
| `lp` | `LuckPerms-Fabric-5.5.21.jar` | mod_id `luckperms`, enabled=YES |
| `reload` | **vanilla** `net.minecraft.server.command.ReloadCommand` | `javap`: `ldc "reload"` |

Hệ quả thực tế trước khi sửa: `/home`, `/rtp`, `/trade`, `/lp`, `/reload` của TNTD bị gộp
node với mod khác — **không có lỗi biên dịch nào**, người chơi chỉ thấy "lệnh chạy sai" hoặc
"không có quyền" tuỳ thứ tự nạp. Riêng `/rtp`: essential gắn `ECPerms.require(level 2)` nên
`requires()` được giữ của essential → `/rtp` thành **admin-only**, người chơi thường mất.

## 2. Sửa (chỉ trong TNTD; không tắt mod nào; không đụng dữ liệu)

| File | Thay đổi |
|---|---|
| `commands/ModCommands.java` | `/trade`→`/npctrade`; `/home /sethome /delhome /homes`→`/tntdhome /tntdsethome /tntddelhome /tntdhomes`; `/rtp`→`/tntdrtp`; `/reload`→`/tntdreload`; **bỏ** `/lp` (đã có `/kho` từ P7); **bỏ** đăng ký `/hero` trùng |
| `commands/HeroCommands.java` | một node `/hero` duy nhất: không tham số → GUI, `<hero>` greedy → đổi tướng (có phí), `reset` → admin-only |
| `aura/AuraCommands.java` | vòng alias `{"aura","stats","kynang","tuvi"}` → `{"aura","tuvi"}`: `stats`/`kynang` đã thuộc `ModCommands`/`RpgCommands` và **đang bị lớp Aura âm thầm đè** |
| `gui/RpgGuis.java` | help trỏ tên mới; **lệnh ma `/skillkit`** (không tồn tại) → hành động thật (chuột phải vũ khí tướng) |
| `config/TutorialManager.java` | tip `/sethome,/home` → tên mới; hint ma `/diemdanh` → `/dailyreward`; tip admin `/warp set` (chưa từng đăng ký) → `/tntdhomes` |
| `security/CombatTagService.java` | chặn thêm `tntdhome`, `tntdsethome`, `tntdrtp` khi combat |
| `gametest/CommandTreeGameTests.java` (MỚI) | dựng dispatcher thật qua đúng các `register()` mà `TayDuMod` gọi; assert không chiếm tên lạ + đủ lệnh đổi tên |
| `src/test/.../CommandCollisionContractTest.java` (MỚI, 9 test) | khoá ở mức source: không trùng tên nội bộ, không chiếm tên mod khác, alias Aura, help/hint |
| `verify/PermissionAuditTest.java` | cập nhật tên mới; **sửa đường dẫn tuyệt đối đã chết** (`C:/Users/ASUS/ThieuNienTayDu/...`) khiến test luôn in `SKIP: source not found` mà vẫn tính là đạt |
| `resources/fabric.mod.json` | đăng ký `CommandTreeGameTests` |

## 3. Kiểm chứng

| Kiểm tra | Kết quả | Bằng chứng |
|---|---|---|
| `gradlew build` (lần đầu) | GameTest **24/24**; JUnit **1 fail** — chính test của tôi tìm chuỗi `"stats"` trong **comment** | `P8_CMDCOLLISION_BUILD.log` |
| Sửa test (phân tích mảng alias thay vì chuỗi thô) | JUnit **183/183** | `P8_TEST_RERUN.log` |
| `PermissionAuditTest` (verify/) | ALL PASSED, **0 SKIP** (trước: SKIP toàn bộ) | chạy tay, xem §5 báo cáo tổng |
| `gradlew clean build` | **BUILD SUCCESSFUL in 40s** — JUnit **183/183** (39 suite), GameTest **24/24** | `P8_CLEAN_BUILD.log` |

## 4. Candidate

`STAGING/P8_20261220/ThieuNienTayDu-1.0.0-P8_20261220.jar`
SHA-256 `980A2E903CA34EEEC95A289E12EECC3D6B50B01CE750D1B1734875DBF4A6534E`, 987,814 B.

Đã cài QA `TNTD_MapMoi_20261217` (P6B `438C4F3E` giữ `.P6B_438C4F3E.bak`).
**Primary không đụng** (`38A6EAE4…A661`). Checkpoint trước sửa:
`BACKUPS/P8_COMMAND_COLLISION_20261220-2235/PRE` (181 file).

## 5. Còn mở

- **BLK-12 / BLK-14 (runtime)**: chưa có mắt người cho `/npctrade`, `/tntdhome`, `/hero` trong
  client; chưa xác nhận `/home` của essential vs `/tntdhome` ai thắng trên server thật (chỉ
  chứng minh tĩnh).
- `day/night/fly/noon/sun/rain` TNTD **vẫn** trùng essential_commands (cả hai đều gate level 2
  → không rò quyền, nhưng ai thắng vẫn tuỳ thứ tự). Chờ quyết định.
- `/warp` được `CombatTagService` nhắc nhưng TNTD **không đăng ký** (dead reference, harmless).
- `/skiptutorial`? không có — `TutorialManager` hint đã trỏ `/dailyreward`, nhưng web help có
  nhắc `/skip` (chưa kiểm chứng).
