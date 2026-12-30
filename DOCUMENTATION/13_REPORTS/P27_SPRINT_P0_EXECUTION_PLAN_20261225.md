# P27 — KẾ HOẠCH THỰC THI SPRINT P0 (Thiếu Niên Tây Du — A_PhongVN)

> Ngày lập: 2026-12-25 (UTC+7). Tài liệu này KHÔNG nằm trong `15_COMPREHENSIVE_AUDIT_READONLY` và không sửa bất kỳ tệp kiểm định nào.
> Nguồn căn cứ: `DOCUMENTATION\15_COMPREHENSIVE_AUDIT_READONLY\` (README_AUDIT.md, 00_EXECUTIVE_SUMMARY.md, 24_ROOT_CAUSE_REGISTER.md, 26_SCORECARD.md, 30_PRIORITY_RECOMMENDATIONS.md, IDEAS\IDEA_INDEX.md, IDEAS\IDEA_PROGRESS.md, 27..31) + đối chiếu trực tiếp mã nguồn hiện tại.

---

## 0. NGƯỠNG AN TOÀN (áp dụng cho MỌI bước)

| # | Quy tắc | Trạng thái tại thời điểm lập kế hoạch |
|---|---|---|
| G1 | KHÔNG đọc/in/ghi `SECRETS\`, mật khẩu, hash, API key, `rcon.password`, IP cá nhân | Đã tuân thủ; hồ sơ audit đã redact |
| G2 | KHÔNG sửa `SERVER_PAPER\` production; KHÔNG đụng process/port server | `SERVER_PAPER` hiện KHÔNG có process Java chạy (đã kiểm tra `Get-Process java` = rỗng) |
| G3 | KHÔNG xóa/ghi đè `15_COMPREHENSIVE_AUDIT_READONLY\` | Chỉ đọc |
| G4 | 1 task = 1 nhánh cô lập trong `PROJECTS\<module>`, nêu file sửa / file cấm / test / lệnh PASS-FAIL / rollback | Mẫu ở §4 |
| G5 | Trước mỗi lần bật server: backup sạch + `PRAGMA integrity_check` + `quick_check`; sao chép sang staging trước | `BACKUPS\` đã có 8 bản sao; staging `STAGING\P23_3A_TESTCOPY_20261224\SERVER_PAPER_TEST` (cổng 25577) |
| G6 | Giữ nguyên hash legacy `SERVER_PAPER\plugins\TntdRpgBridge\tntd_bridge_players.json` SHA-256 `F71B3829…DC574` | Chỉ đọc, không ghi |
| G7 | Không chạy `gradle` hệ thống (9.5.1 hỏng thiếu `kotlin-compiler-embeddable`); dùng wrapper `C:\Users\ASUS\.gradle\wrapper\dists\gradle-9.4.1-bin\…\gradle-9.4.1\bin\gradle.bat` | Đã xác nhận từ P25 |

---

## 1. QUYẾT ĐỊNH CHỦ DỰ ÁN CẦN CHỐT TRƯỚC (chặn theo thứ tự)

### Q1 — Danh tính owner chính thức (ISSUE-011; IDEA-0121, 0122, 0123, 0131, 0137, 0140)
Thực tế kiểm định: `SERVER_PAPER\ops.json` chứa `truong12345`; `AuthMe\players\` có 4 file, trong đó 1 file mang tên `A_PhongVN.json`; `A_PhongVN` KHÔNG có trong `LuckPerms\users\users.yml` hoặc `permissions.yml`; không có bản ghi UUID/owner trong `SERVER_PAPER\phong\module_data`.

**Cần anh chọn một:**
- (a) `A_PhongVN` là owner duy nhất → chuyển quyền owner sang UUID của `A_PhongVN`, xóa `truong12345` khỏi ops/LuckPerms sau khi xác minh, và đổi tên tài khoản AuthMe.
- (b) `truong12345` là owner duy nhất → giữ nguyên, `A_PhongVN` trở thành nhân vật NPC/nghi vụ, xóa tài khoản AuthMe `A_PhongVN.json` (KHÔNG tự xóa — cần sao lưu trước).
- (c) Hai UUID riêng biệt nhưng cùng người → gộp lại bằng cách đổi mật khẩu/2FA cho cả hai và đặt `A_PhongVN` làm owner, `truong12345` là backup.

**Hệ quả:** Q1 quyết định việc đổi `SECRETS` ACL, đổi `rcon.password`, xóa `management-server-secret` (IDEA-0131), và đặt 2FA/email cho owner (IDEA-0124, 0123).

### Q2 — Di dời dữ liệu nặng khỏi ổ C: (ISSUE-013; IDEA-0003, 0092, 0202, 0208, 0991)
Thực tế đo lại lúc lập kế hoạch (UTC+7): C: 15.22 GB trống; E: 18.85 GB trống. Dung lượng đã đo: `STAGING` 2.73 GB; `ARCHIVE_20261220` 1.97 GB; `BACKUPS` 1.16 GB; `SERVER_PAPER` 1.14 GB; `PROJECTS` 0.94 GB; `RELEASES` 0.01 GB. Không có process Java nào đang chạy (chỉ có 4 process node cũ của tool, không phải server Minecraft).

**Cần anh chọn:**
- (a) Chuyển `BACKUPS\` + `ARCHIVE_20261220\` + `STAGING\` (tổng ≈ 5.86 GB) sang `E:\TNTD_BACKUPS\` / `E:\TNTD_ARCHIVE\` / `E:\TNTD_STAGING\` và cập nhật `PhongOps` config + script.
- (b) Chỉ chuyển `BACKUPS\` (1.16 GB) + `ARCHIVE_20261220\` (1.97 GB) sang E:, giữ `STAGING\` trên C:.
- (c) Không di chuyển, chỉ nén và xóa bản cũ (mất an toàn).

**Khuyến nghị: (a)** — giải phóng ≈ 5.86 GB trên C: ngay lập tức; đồng thời cần làm offsite thật (hiện chưa có, xem 31_AUDIT_LIMITATIONS).

### Q3 — Phương án hosting mục tiêu (27_MASTER_TARGET_ARCHITECTURE; 28_FOUR_TO_FIVE_YEAR_ROADMAP)
**Cần anh chọn:**
- (a) Local LAN (hiện tại) — thêm Radmin VPN/WireGuard, không đổi hạ tầng.
- (b) Oracle Cloud Always Free (4 CPU/24 GB RAM, SG) — cần Java 25, Linux flags, offsite backup.
- (c) VPS trả phí (16–32 GB RAM) — cần hóa đơn, không tự quyết.

**Hệ quả:** Q3 ảnh hưởng tới phiên bản Java (21 vs 25), `management-server-secret` (IDEA-0131), firewall, và lịch offsite backup.

### Q4 — Thay thế plugin hệ sinh thái (IDEA-0096, 0103, 0105, 0684)
Audit đề xuất FancyNpcs/BetonQuest/DiscordSRV/EssentialsX; anh đã yêu cầu giữ NPC mannequin `A_PhongVN`.
**Cần anh chọn:**
- (a) Giữ toàn bộ plugin hiện tại (PhongNpc, Quests 5.3.2, DiscordBridge) → tiếp tục nâng cấp nội bộ.
- (b) Thay Quests → BetonQuest và DiscordBridge → DiscordSRV (giảm chi phí bảo trì), giữ PhongNpc mannequin.
- (c) Thay tất cả → FancyNpcs + BetonQuest + DiscordSRV + EssentialsX.

**Khuyến nghị: (b)** — BetonQuest hỗ trợ tiếng Việt tốt và có sẵn hệ thống quest/npc; DiscordSRV ổn định hơn reflection JDA; nhưng cần 1 tuần chuyển đổi dữ liệu quest 28 quest đã tạo ở P25.

---

## 2. TIẾN ĐỘ SPRINT P0 (thứ tự an toàn, không phụ thuộc lẫn nhau trong cùng wave)

### WAVE 0 — NỀN TẢNG KIỂM ĐỊNH & HỒI PHỤC (chặn mọi thứ khác)

| Task | Mô tả | Căn cứ | File được phép sửa | File cấm | Test PASS/FAIL | Rollback | Chủ dự án |
|---|---|---|---|---|---|---|---|
| T00 | Tạo nhánh `sprint-p0` trong `PROJECTS\` cho từng module; thêm script `SCRIPTS\p27_env.py` (đã có) để kiểm tra process/port/ổ đĩa trước mỗi bước | IDEA-0990 | `SCRIPTS\p27_*.py` (mới) | production | `Get-Process java` rỗng trước khi chạy | Không cần | Không cần |
| T01 | Backup sạch `SERVER_PAPER` → `BACKUPS\P27_PRE_SPRINT_P0_<timestamp>` + `PRAGMA integrity_check=ok` | G5 | `BACKUPS\` (thêm thư mục) | source | `sqlite3 phong.db "PRAGMA integrity_check; PRAGMA quick_check;"` = `ok` | Xóa thư mục backup | Không cần |
| T02 | Sao chép backup sang `STAGING\P27_TESTCOPY_<timestamp>` (cổng 25577), đổi `server.properties` `server-port=25577`, `query.port=25578`, `online-mode=false` CHỈ CHO STAGING | IDEA-0286, 0287 | `STAGING\` (thêm) | production | `Test-NetConnection 127.0.0.1 -Port 25577` = True | Xóa staging | Không cần |
| T03 | Bật MockBukkit + JUnit 5 trong `PROJECTS\PhongEconomy`, `PhongRpg`, `PhongGuard`, `PhongOps` | IDEA-0962, 0963, 0965 | `build.gradle`, `src/test/java/…` | production | `gradle test` = BUILD SUCCESSFUL | `git checkout` | Không cần |
| T04 | Thêm 5 test exploit hồi quy: Trade double-spend, XP carry, rollback kép, HeroItems ghi đè, Quest claim | IDEA-0962 | `src/test/java/…Test.java` | production | 5 test PASS | Xóa test | Không cần |
| T05 | Script `SCRIPTS\p27_verify_claims.py` (đã có) — chạy lại mỗi khi sửa để xác nhận ISSUE còn/ hết | IDEA-0993 | `SCRIPTS\` | production | In ra `CONFIRMED`/`NOT_CONFIRMED` cho từng ISSUE | Không cần | Không cần |

**Điểm dừng WAVE 0:** Anh xác nhận `integrity_check=ok`, staging chạy được, 5 test exploit PASS trước khi cho phép WAVE 1.

---

### WAVE 1 — SỬA LỖI TỒN ĐỘNG (P0 code, cô lập từng module)

#### T06 — Database.java thread-safety (ISSUE-010; IDEA-0281..0285, 0320)
- **File sửa:** `PROJECTS\PhongEconomy\src\main\java\vn\aphongvn\phongeconomy\Database.java`
- **File cấm:** `SERVER_PAPER\`, `STAGING\`, production DB
- **Thay đổi:**
  1. `playerValues/ledgerValues/moduleValues` → `ConcurrentHashMap` (dòng 29, 36, 412 `Set.of` → `Set.copyOf` với thread-safe collection).
  2. Tách `markDirty`/`markModuleDirty`/`markDirtyAsync`/`markPlayerDirty`/`markModuleAsync` ra khỏi luồng ghi; chỉ `flushLoop` được ghi SQLite.
  3. `writeConn` chỉ dùng trong `flushLoop` và `init()` (không từ listener).
  4. `dirtyModules.remove` CHỈ sau khi `conn.commit()` thành công (dòng 585-610).
  5. `putAndFlush` kiểm tra `saveBlocked` trước khi đánh dấu dirty.
  6. `readAllAsync` không ghi đè cache dirty; chỉ cập nhật nếu giá trị mới hơn.
  7. Đóng `flushLoop` an toàn: `shutdown()` đặt `saveBlocked=true`, chờ `flushLoop` kết thúc, rồi mới đóng connection.
- **Test:** `DatabaseConcurrencyTest` — 10 luồng ghi đồng thời 1000 lần, không mất dữ liệu, không `ConcurrentModificationException`.
- **Lệnh PASS:** `gradle test --tests "*DatabaseConcurrencyTest*"` = PASS; `sqlite3 staging_phong.db "PRAGMA integrity_check"` = ok.
- **Rollback:** `git checkout -- Database.java`; khôi phục DB từ `BACKUPS\P27_PRE_SPRINT_P0_*`.

#### T07 — TradeService escrow state machine (ISSUE-001; IDEA-0681, 0686, 0020, 0288, 0299, 0077)
- **File sửa:** `PROJECTS\PhongEconomy\src\main\java\vn\aphongvn\phongeconomy\TradeService.java`, `EconomyStore.java`
- **File cấm:** production
- **Thay đổi:**
  1. Thêm bảng `trades(id TEXT PK, state TEXT, buyer UUID, seller UUID, item_id TEXT, amount INT, fee LT, created INTEGER, released INTEGER)` — `state ∈ {HELD, RELEASED, ROLLED_BACK}`.
  2. `createTrade`: `BEGIN IMMEDIATE` → ghi trade `HELD` → trừ escrow người bán (một lần) → `COMMIT`. Nếu fail → rollback.
  3. `confirmTrade`: `BEGIN IMMEDIATE` → kiểm tra `state=HELD` → cộng người mua (một lần) → cộng người bán (một lần) → set `state=RELEASED` → ghi ledger `ref_type=trade_release` → `COMMIT`.
  4. `cancelTrade`: chỉ cho `state=HELD`; trả escrow người bán; set `state=ROLLED_BACK`; ghi ledger `ref_type=trade_rollback`.
  5. `releaseEscrow` chỉ cộng `fee` một lần (không `deposit ×2`).
  6. Thêm idempotency key `trade_id` vào ledger; UNIQUE constraint.
  7. Recovery khi restart: quét `state=HELD` quá 10 phút → tự `ROLLED_BACK` và trả escrow.
- **Test:** `TradeEscrowTest` — 3 kịch bản: (a) hoàn tác song song, (b) crash giữa chừng, (c) fee kép. Cả 3 phải cho số dư cuối cùng đúng.
- **Lệnh PASS:** `gradle test --tests "*TradeEscrowTest*"` = PASS.
- **Rollback:** `git checkout`; khôi phục DB.

#### T08 — Rollback idempotent (ISSUE-003; IDEA-0682)
- **File sửa:** `PROJECTS\PhongEconomy\src\main\java\vn\aphongvn\phongeconomy\PhongEconomyPlugin.java` (dòng 126-162)
- **Thay đổi:** `rollback_<tx>` ghi vào ledger với `ref_type=rollback`, `ref_tx_id=<tx>`; UNIQUE `(ref_type, ref_tx_id)`; nếu trùng → bỏ qua, log cảnh báo.
- **Test:** `RollbackIdempotentTest` — gọi rollback 2 lần cùng tx → chỉ 1 lần ghi.
- **Rollback:** `git checkout`.

#### T09 — RpgService XP carry + XpEventHook cancel (ISSUE-004; IDEA-0041, 0050)
- **File sửa:** `PROJECTS\PhongRpg\src\main\java\vn\aphongvn\phongrpg\RpgService.java` (dòng 183-204), `XpEventHook.java`
- **Thay đổi:**
  1. `canTake = waitingBreakthrough ? max(0, req − pr.xp) : req` (đã đúng một nửa; sửa另一半).
  2. `remaining += carry` → `remaining = carry` (không cộng dồn).
  3. `XpEventHook.fire` trả về `boolean`; nếu `isCancelled` thì không cộng XP.
- **Test:** `XpCarryTest` — 3 cấp liên tiếp, XP vượt nhiều cấp, carry chính xác.
- **Rollback:** `git checkout`.

#### T10 — HeroItems + stale ItemMeta (ISSUE-005; IDEA-0042, 0043)
- **File sửa:** `PROJECTS\PhongRpg\src\main\java\vn\aphongvn\phongrpg\HeroItems.java` (dòng 50-59), `PhongSkillsPlugin.java:205-214`, `WeaponModeService.java:67-73`
- **Thay đổi:**
  1. `HeroItems.give` kiểm tra slot 0-3: nếu đã có item người dùng → tìm slot trống; nếu hết slot → ném vào chân nhân vật + chat thông báo.
  2. `setHeroStats/setSkillDamage/setLinhBai` kiểm tra `item.getAmount()==1 && item.getType()==LORE_BOOK` trước khi ghi đè.
  3. `applyWeaponMode` kiểm tra `ItemMeta` hiện tại có `PhongItem` tag không; nếu không → khôi phục từ `PlayerProfile`.
- **Test:** `HeroItemsOverwriteTest` — đặt item thường vào slot 0-3, gọi `give` → item thường không mất.
- **Rollback:** `git checkout`.

#### T11 — QuestService claim lock + AuthMe gate (ISSUE-006; IDEA-0561, 0096)
- **File sửa:** `PROJECTS\PhongQuest\src\main\java\vn\aphongvn\phongquest\QuestService.java` (dòng 193-231), `QuestListener.java:24-25`
- **Thay đổi:**
  1. `claimedQuests` → `Set<UUID>` persistent (lưu vào DB).
  2. Kiểm tra `Player.isOnline() && AuthMe` đã xác thực trước khi cho claim.
  3. Mỗi quest chỉ claim 1 lần/ngày; reset lúc 00:00 server.
  4. Yêu cầu mục tiêu hoàn thành (`QuestProgressService` phải có tiến độ ≥ 100%).
- **Test:** `QuestClaimTest` — claim 2 lần cùng ngày → chỉ 1 lần thưởng.
- **Rollback:** `git checkout`.

#### T12 — WeaponModeService 9 slot + event coverage (ISSUE-002; IDEA-0186, 0066, 0993)
- **File sửa:** `PROJECTS\PhongCombat\src\main\java\vn\aphongvn\phongcombat\WeaponModeService.java` (dòng 140-156, 244-248, 270-299, 319-325)
- **Thay đổi:**
  1. Đăng ký `NUMBER_KEY` 1-9 (thêm 5-8).
  2. `InventoryCloseEvent` kiểm tra slot 5-8.
  3. `InventoryDragEvent` kiểm tra slot ngoài 0-4.
  4. `PlayerDeathEvent` khôi phục slot 5-8 TRƯỚC khi `getDrops()`.
  5. `BlockDamage/BlockBreak` kiểm tra slot ngoài 0-4.
- **Test:** `WeaponSlotTest` — thử drop/swap/craft/chết ở slot 5-8 → không mất đồ, không nhân bản.
- **Rollback:** `git checkout`.

#### T13 — Resource node Interaction (ISSUE-007; IDEA-0322, 0045, 0348)
- **File sửa:** `PROJECTS\PhongNpc\src\main\java\vn\aphongvn\phongnpc\…` (resource node spawner)
- **Thay đổi:**
  1. Thay `ItemDisplay` bằng `Interaction` entity (có hitbox, click được).
  2. `setScale` reflection → `setTransformation` (Paper 1.20.6+).
  3. Kiểm tra schematic P25 không có `Chest`/`Barrel`/`Shulker` trong vùng spawn (IDEA-0348).
- **Test:** Bot click vào node → sự kiện `Interaction` fires.
- **Rollback:** `git checkout`.

---

### WAVE 2 — BẢO MẬT & VẬN HÀNH (P0 config, cần Q1/Q2/Q3)

#### T14 — Owner identity + 2FA (ISSUE-011; IDEA-0121..0124, 0131, 0137, 0140) — **CHỜ Q1**
- **File sửa:** `SERVER_PAPER\ops.json`, `LuckPerms\users\users.yml`, `LuckPerms\permissions.yml`, `AuthMe\config.yml`, `SECRETS\` ACL
- **Thay đổi:**
  1. Chọn owner theo Q1; xóa/ghi đè `ops.json`.
  2. Bật 2FA (TOTP) cho owner trong AuthMe; yêu cầu email recovery.
  3. Xoá `management-server-secret` khỏi `config/paper-global.yml` (IDEA-0131).
  4. ACL `SECRETS\`: chỉ `Administrators` + `SYSTEM` (IDEA-0132).
  5. Đổi `rcon.password` (IDEA-0131) — anh tự làm, không gửi qua chat.
- **Test:** `Get-Content ops.json` chỉ chứa UUID owner đã chọn; `AuthMe` yêu cầu `/login <code>` với TOTP.
- **Rollback:** khôi phục từ `BACKUPS\P27_PRE_SPRINT_P0_*`.

#### T15 — Lockdown PreLogin + knownNames sau AuthMe (ISSUE-009; IDEA-0161, 0162, 0117)
- **File sửa:** `PROJECTS\PhongGuard\src\main\java\vn\aphongvn\phongguard\GuardListener.java`, `PhongGuard.java`
- **Thay đổi:**
  1. Lọc whitelist ở `AsyncPlayerPreLoginEvent` (không chỉ `PlayerJoinEvent`).
  2. `knownNames` chỉ cập nhật sau `PlayerRegisterPlayerEvent`/`PlayerLoginEvent` (AuthMe).
  3. Kiểm tra `isAuthenticated` trước khi cho vào server.
- **Test:** Bot chưa login thử join → bị chặn ở PreLogin.
- **Rollback:** `git checkout`.

#### T16 — Backup async + exclude DB + restore script (ISSUE-008; IDEA-0201, 0202, 0204, 0078, 0320) — **CHỜ Q2**
- **File sửa:** `PROJECTS\PhongOps\src\main\java\vn\aphongvn\phongops\PhongOpsPlugin.java` (dòng 149-242)
- **Thay đổi:**
  1. Tách backup sang scheduler async; không copy DB nóng.
  2. Chỉ copy DB sau `SAVE-OFF` hoặc sau khi `Database.shutdown()` drain.
  3. `manifest.json` + SHA-256 cho mỗi tệp; `verify_backup.py` đối chiếu.
  4. Latch 3 giây → thay bằng `AsyncPlayerChatEvent` chờ xác nhận.
- **Test:** `BackupIntegrityTest` — backup → restore → `integrity_check=ok`; dữ liệu khớp.
- **Rollback:** khôi phục từ backup cũ.

#### T17 — Di dời BACKUPS sang E: (ISSUE-013; IDEA-0003, 0208, 0991) — **CHỜ Q2**
- **Thay đổi:** Chuyển `BACKUPS\` → `E:\TNTD_BACKUPS\`; cập nhật `PhongOps` config; tạo symlink `C:\…\BACKUPS` → `E:\TNTD_BACKUPS` nếu cần.
- **Test:** `Get-PSDrive C` tự do tăng ≈ 4.83 GB; `PhongOps` backup vẫn chạy.
- **Rollback:** chuyển ngược lại.

#### T18 — CoreProtect giới hạn đĩa (ISSUE-013; IDEA-0092)
- **File sửa:** `SERVER_PAPER\plugins\CoreProtect\config.yml` (staging trước)
- **Thay đổi:** `database: sqlite` (thay DuckDB), `max-world-span: 10000`, `purge-days: 14`.
- **Test:** CoreProtect không tạo file tạm 10 GB.
- **Rollback:** khôi phục config cũ.

---

### WAVE 3 — CHẤT LƯỢNG & TRẢI NGHIỆM (P0/P1, sau khi WAVE 1+2 ổn)

#### T19 — ResourcePack vanilla-safe + URL động (ISSUE-019; IDEA-0640..0643)
- **File sửa:** `PROJECTS\PhongResourcePack\…`
- **Thay đổi:** Bỏ `item_model` ghi đè vanilla; URL từ `server.properties` `server-ip` hoặc config; fallback nếu pack lỗi.
- **Test:** Client 1.21.11 không bị mất texture; pack tải được từ LAN IP động.

#### T20 — GUI统一 MenuServiceImpl + bold/tofu (ISSUE-020; IDEA-0016, 0721..0723, 0044)
- **File sửa:** 9 GUI class (`RpgGui`, `TradeGui`, `QuestGui`, `HeroGui`, `SkillGui`, `MarketGui`, `CraftGui`, `BossGui`, `EventGui`)
- **Thay đổi:** Tất cả kế thừa `MenuServiceImpl`; bỏ `§l`/`§o`; thay `§k`/`§m` bằng text thường; `RpgGui:192` sửa `confirmed=false` logic.
- **Test:** Mở 9 GUI → không crash, không tofu, confirm hoạt động.

#### T21 — PhongBot async HTTP + softdepend typo (ISSUE-015; IDEA-0064, 0046, 0135, 0230)
- **File sửa:** `PROJECTS\PhongBot\…`, `plugin.yml:9`
- **Thay đổi:** `softdepends:` → `softdepend:`; HTTP Gemini sang `Bukkit.getScheduler().runTaskAsynchronously`; `ConfirmGui` kiểm tra quyền + TTL 30s; `dailyQuota` reset 00:00.
- **Test:** Bot không block main thread khi gọi Gemini; ConfirmGui từ chối người không có quyền.

#### T22 — MarketService custom item + NIL_UUID (ISSUE-016; IDEA-0683, 0684)
- **File sửa:** `PROJECTS\PhongEconomy\…MarketService.java`
- **Thay đổi:** Kiểm tra `ItemStack.hasItemFlag(HIDE_ATTRIBUTES)` / `PDC` trước khi mua; từ chối `NIL_UUID`.
- **Test:** Mua item custom → bị chặn; ledger không có `NIL_UUID`.

#### T23 — CraftService KEY_UUID + Crafter event (ISSUE-017; IDEA-0660..0663)
- **File sửa:** `PROJECTS\PhongCraft\…`
- **Thay đổi:** Bỏ `KEY_UUID` khỏi nguyên liệu xếp chồng; lắng nghe `CraftItemEvent`/`BlockCrafterCraftItemEvent`.
- **Test:** Nguyên liệu xếp chồng đúng; Crafter block hoạt động.

#### T24 — Difficulty + WG flags (ISSUE-012; IDEA-0321, 0097, 0194) — **CHỜ Q3**
- **File sửa:** `SERVER_PAPER\world\level.dat` (chỉ staging trước), `worldguard\regions\worlds\tntd_spawn\regions.yml`
- **Thay đổi:** `Difficulty: 2` (Normal) trong `level.dat`; thêm `pvp: allow, mob-spawning: allow, chicken: deny` cho `tntd_spawn`.
- **Test:** `/difficulty` = 2; bot thử giết gà trong spawn → bị chặn.

#### T25 — Boss HP sync + alert throttle (ISSUE-018; IDEA-0060..0063)
- **File sửa:** `PROJECTS\PhongBoss\…`
- **Thay đổi:** HP boss đồng bộ qua `BossBar` + `Attribute`; dừng kill không huỷ lịch tuần; alert giới hạn 1/phút.
- **Test:** Boss bar khớp HP; alert không spam.

---

## 3. THỨ TỰ TRIỂN KHAI & PHỤ THUỘC

```
WAVE 0 (T00-T05)  ──►  WAVE 1 (T06-T13)  ──►  WAVE 2 (T14-T18)  ──►  WAVE 3 (T19-T25)
   [không cần Q]       [không cần Q]          [cần Q1,Q2,Q3]         [cần Q1,Q2,Q3]
```

- **WAVE 0 + WAVE 1:** Có thể làm ngay hôm nay, không cần quyết định chủ dự án (trừ T01 backup — anh chỉ cần xác nhận "được phép backup").
- **WAVE 2:** Chặn bởi Q1 (owner), Q2 (ổ đĩa), Q3 (hosting).
- **WAVE 3:** Chặn bởi WAVE 1+2 ổn định; T24 cần Q3.

**Thời gian ước tính:** WAVE 0 = 1 ngày; WAVE 1 = 3-5 ngày; WAVE 2 = 2-3 ngày (sau khi có Q); WAVE 3 = 5-7 ngày. Tổng ≈ 2 tuần làm việc liên tục.

---

## 4. MẪU TASK CÁCH LY (IDEA-0990)

```markdown
# TASK T<nn> — <tên>
## Nhánh: sprint-p0/T<nn>-<module>
## Module: <PhongEconomy|PhongRpg|…>
## File được phép sửa:
- src/main/java/…/X.java
- src/test/java/…/XTest.java
## File cấm chạm:
- SERVER_PAPER/**
- STAGING/**
- DOCUMENTATION/15_COMPREHENSIVE_AUDIT_READONLY/**
- SECRETS/**
## Thay đổi:
1. …
## Test bắt buộc:
- [ ] Unit test XTest PASS
- [ ] Integration test trên staging PASS
- [ ] `PRAGMA integrity_check` = ok
## Lệnh kiểm chứng:
- `gradle test --tests "*XTest*"`
- `python SCRIPTS\p27_verify_claims.py` → ISSUE-XXX = NOT_CONFIRMED
## Rollback:
- `git checkout -- <file>`
- Khôi phục DB từ `BACKUPS\P27_PRE_SPRINT_P0_*`
## Chủ dự án xác nhận: [ ] Có [ ] Không (không cần nếu chỉ sửa code + test)
```

---

## 5. CẢNH BÁO TỪ HỒ SƠ KIỂM ĐỊNH (31_AUDIT_LIMITATIONS)

| # | Giới hạn | Ảnh hưởng tới Sprint |
|---|---|---|
| L1 | Chưa benchmark 10-30 người bằng spark | Chưa biết TPS thật; cần sau WAVE 1 |
| L2 | Chưa chụp ảnh client 1.21.11 | GUI/VFX/resource pack chưa kiểm chứng trực quan |
| L3 | Chưa test runtime AI với API key thật | PhongBot Gemini chưa chạy thực |
| L4 | Chưa đọc SECRETS (đúng) | Không thể xác minh mật khẩu/API key |
| L5 | 381/479 file legacy NOT_READ | Code cũ có thể chứa lỗi chưa biết |
| L6 | Chưa có offsite backup | Rủi ro mất dữ liệu nếu ổ C hỏng |
| L7 | Supply chain plugin chưa audit SHA-256 | Plugin bên ngoài có thể bị sửa |

---

## 6. BẢNG ĐIỂM KỲ VỌNG SAU SPRINT (dựa trên 26_SCORECARD)

| Nhóm | Hiện tại | Sau WAVE 0+1 | Sau WAVE 2 | Sau WAVE 3 | Mục tiêu |
|---|---|---|---|---|---|
| A. Nền tảng & bảo trì | 56.7 | 70 | 75 | 80 | ≥ 80 |
| B. Tính năng cốt lõi | 26.4 | 45 | 55 | 65 | ≥ 65 |
| C. Nội dung thế giới | 44.0 | 55 | 65 | 75 | ≥ 75 |
| D. NPC/văn hóa/vận hành | 24.7 | 40 | 55 | 70 | ≥ 70 |
| E. AI/mạng xã hội | 10.0 | 20 | 35 | 50 | ≥ 50 |
| F. Quản trị/Kiểm soát | 56.7 | 70 | 80 | 85 | ≥ 85 |
| **Tổng** | **34.5** | **48.5** | **59.5** | **70.0** | **≥ 80** |

> Ghi chú: Điểm số chỉ tăng khi có bằng chứng kiểm định (test PASS, screenshot, benchmark). Không tự đặt điểm.

---

## 7. TÓM TẮT CẦN CHỦ DỰ ÁN QUYẾT ĐỊNH NGAY

1. **Q1** — Owner: `A_PhongVN` hay `truong12345`? (a/b/c ở §1)
2. **Q2** — Di dời `BACKUPS\` sang E:? (a/b/c ở §1)
3. **Q3** — Hosting: LAN / Oracle / VPS? (a/b/c ở §1)
4. **Q4** — Plugin: giữ / thay BetonQuest+DiscordSRV / thay tất cả? (a/b/c ở §1)
5. **Xác nhận WAVE 0:** Được phép backup + tạo staging + thêm test? (Không cần Q để làm WAVE 0+1)

**Khuyến nghị:** Trả lời Q1-Q4 bằng (a/b/c), và nói "Bắt đầu WAVE 0" để tôi tiến hành T00-T05 ngay.