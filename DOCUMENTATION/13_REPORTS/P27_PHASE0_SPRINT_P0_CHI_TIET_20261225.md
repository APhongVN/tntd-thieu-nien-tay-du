# P27 — PHASE 0 + SPRINT P0 ĐẦU TIÊN (Kế hoạch chi tiết — dựa trên số liệu đo thực tế 2026-12-25 12:05 UTC+7)

> Địa chỉ hồ sơ kiểm định READ-ONLY: `C:\Users\ASUS\Desktop\TNTD_WORKSPACE\DOCUMENTATION\15_COMPREHENSIVE_AUDIT_READONLY\` (KHÔNG sửa).
> Tracker tiến độ riêng (theo yêu cầu §3.6): `C:\Users\ASUS\Desktop\TNTD_WORKSPACE\DOCUMENTATION\16_REMEDIATION_TRACKER.md`.

## A. HIỆN TRẠNG ĐO TRỰC TIẾP (2026-12-25 ~12:05 UTC+7)

| Hạng mục | Kết quả | Ghi chú |
|---|---|---|
| Tiến trình Java | **Có `javaw.exe` PID 27248** (khởi động 2026-12-23 21:35:10) — KHÔNG có CommandLine đọc được (có thể là Java process treo/lạ hoặc server cũ). **Có `java.exe` nào không: KHÔNG.** | Audit ghi PID 15824 (10:54); hiện tại PID khác → **phải kiểm tra trước khi làm bất cứ gì**. Không kill, không can thiệp nếu chưa rõ. |
| Cổng LISTEN (`25565, 25575, 25577, 8123, 8100`) | **Không có** | Server chính & staging KHÔNG chạy → có thể backup/staging an toàn (nhưng vẫn phải kiểm tra PID 27248). |
| Ổ đĩa | **C: còn 15.1 GB / 274.46 GB**; E: còn 18.85 GB / 200.88 GB | Cải thiện so với 8.39 GB của audit, nhưng vẫn **< 20 GB ngưỡng an toàn**; cần giải phóng. |
| Git | `git version 2.56.0.windows.2` có sẵn. `.git` tại gốc workspace: **KHÔNG**. Chỉ `PROJECTS\ThieuNienTayDu` có `.git`; 10 module Phong* không có repo riêng. | → IDEA-0001 (monorepo Git) chưa triển khai. |
| `DOCUMENTATION\16_REMEDIATION_TRACKER.md` | Chưa tồn tại | Sẽ tạo ở Phase 0 (chỉ tạo mới, không sửa audit). |
| Cấu trúc code | 11 module + `ThieuNienTayDu` (Fabric legacy 1.356 file) + `TntdBackup` (306 file); mỗi module Phong* là Gradle project riêng, không có `settings.gradle` gộp chung. | Chưa phải monorepo đúng nghĩa (IDEA-0001). |

## B. QUYẾT ĐỊNH CHỦ DỰ ÁN CẦN CHỐT (Phase 0 — chặn Phase 1/2)

| Mã | Nội dung | Lựa chọn | Ẩn ý / IDEA |
|---|---|---|---|
| **D1** | Chốt UUID owner chính thức giữa `truong12345` và `A_PhongVN` | (a) `A_PhongVN` duy nhất; (b) `truong12345` duy nhất; (c) hai UUID cùng người, gộp về `A_PhongVN` | ISSUE-011; IDEA-0121, 0137, 0140, 0972 (Zero-OP + `/elevate`) |
| **D2** | Giải phóng/migrate ổ C: | (a) chuyển `BACKUPS` + `ARCHIVE_20261220` + `STAGING` (~5.86 GB) sang E:; (b) chỉ `BACKUPS` + `ARCHIVE` (~3.13 GB); (c) không đổi, chỉ xóa bản cũ | ISSUE-013; IDEA-0003, 0092, 0202, 0208, 0991 |
| **D3** | Hosting đích | (a) Local nâng cấp (Radmin/WireGuard); (b) Oracle Cloud Always Free (4 OCPU/24 GB, Singapore); (c) VPS trả phí | ISSUE-013; IDEA-0202, 0991, 0154, 0882 |
| **D4** | **Quan trọng mới (bắt buộc xác nhận)** — Gỡ/thay schematic P25 & archive legacy | (a) Gỡ toàn bộ 15 schematic P25 không rõ license, xây lại Đông Phương tự sáng tác/vẽ bằng và hủy archive Fabric legacy 1.356 file; (b) giữ tạm cho nội bộ test, chỉ ẩn khỏi prod, xây nội dung mới song song; (c) giữ nguyên. | §3.5(d); mục 7 "gỡ bỏ toàn bộ schematic không rõ license (P25)"; IDEA-0988 (dọn 368 file Fabric `NOT_READ` + 5 Bridge cũ), IDEA-0096 (CraftLegacy → BetonQuest) |
| **D5** | Thay thế plugin nền tảng (liên quan D4) | (a) Giữ PhongNpc mannequin `A_PhongVN` + Quests 5.3.2 + DiscordBridge; (b) Thay Quests → BetonQuest, DiscordBridge → DiscordSRV, giữ PhongNpc; (c) Thay tất cả kể cả FancyNpcs | IDEA-0096, 0081, 0974; §3.5(d) |
| **D6** | Xử lý `javaw.exe` PID 27248 | (a) Tôi được phép kiểm tra/đóng nếu xác định là process treo của phiên cũ; (b) anh tự kiểm tra; (c) để nguyên | Quy tắc §3.2: không kill process ngoài kiểm soát. |

## C. PHASE 0 — CÁC TASK CÓ THỂ LÀM NGAY (không cần D1..D6, trừ D6)

| ID | Việc | Bằng chứng | IDEA/ISSUE | Trạng thái |
|---|---|---|---|---|
| P0-01 | Tạo `DOCUMENTATION\16_REMEDIATION_TRACKER.md` ghi baseline 34.5/100 và bảng 12 hạng mục + cột bằng chứng | File mới, 0 sửa audit dir | §3.6 | Chờ duyệt |
| P0-02 | Khởi tạo **git** trong `PROJECTS\` (hoặc workspace-level `.git` với `.gitignore` loại `SECRETS/`, `SERVER_PAPER/`, `BACKUPS/`, `STAGING/`, `ARCHIVE_*/`, `*.jar`, `*.db`) + commit baseline | `git log -1` + `git status` sạch | IDEA-0001 | Chờ duyệt (có thể không cần D) |
| P0-03 | **Backup sạch 3-2-1**: dừng an toàn (nếu cần) → copy `SERVER_PAPER` + `phong.db` sang `BACKUPS\P27_PRE_SPRINT_P0_<ts>` + `PRAGMA integrity_check` + SHA-256 manifest | Log `PRAGMA integrity_check = ok`, `manifest.sha256` | IDEA-0201, 0204, 0966; §3.2 | Chờ duyệt |
| P0-04 | Dựng staging cổng 25577 từ backup (đổi port/query/online-mode=false CHỈ staging) | `Test-NetConnection 127.0.0.1 -Port 25577` = True, bot join được | IDEA-0286/0287 | Chờ duyệt |
| P0-05 | Thêm preflight script `SCRIPTS\p27_preflight.py` (kiểm tra process java, port, disk free, RAM, Java version, `.git`, secrets ACL metadata) — chỉ metadata, không đọc secrets | Output PASS/FAIL từng hạng | IDEA-0991 | Làm ngay được |
| P0-06 | `PLUGIN_LOCKFILE.csv`: hash SHA-256 toàn bộ 31 JAR trong `SERVER_PAPER\plugins\` và `STAGING\...\plugins\` (tin cậy) | CSV 31 dòng + verify script | IDEA-0974; mục 3 | Làm ngay được (không sửa prod) |
| P0-07 | Dọn 4 process `node` cũ? **KHÔNG** — đó là node của công cụ; không chạm. | — | — | Bỏ qua |
| P0-08 | CI cục bộ `SCRIPTS\p27_ci.ps1`: chạy `gradle test` cho 10 module + `gitleaks` nếu có | Log PASS/FAIL | IDEA-0961 | Chờ duyệt (cần P0-02) |
| P0-09 | Quét UTF-8 BOM toàn `PROJECTS\` + `SERVER_PAPER\plugins\` JAR (chỉ đọc, báo cáo) | List BOM file | IDEA-0047 | Làm ngay được |
| P0-10 | Inventory test hiện có + coverage hiện tại (`gradle test` từng module, báo cáo pass/fail) | Log | IDEA-0962 | Làm ngay được |

## D. SPRINT P0 ĐẦU TIÊN — 6 TASK ƯU TIÊN CAO NHẤT (mỗi task 1 nhánh nhỏ, 1–3 IDEA, test pass mới merge)

> Thứ tự theo rủi ro kinh tế/dữ liệu + an toàn code. Mỗi task có: file sửa — file cấm — test — lệnh verify — rollback — IDEA/ISSUE.

### S1 — `PhongEconomy/Database.java` thread-safety (ISSUE-010; IDEA-0281, 0282, 0283, 0284, 0285, 0320)
- Sửa `moduleCache/playerCache`: `HashMap` → `ConcurrentHashMap`; `Set.of` → `ConcurrentHashMap.newKeySet()`.
- Chỉ luồng `flushLoop` được dùng `writeConn`; mọi `markDirty` chỉ set cờ + notify.
- `dirtyModules.remove` sau `commit()` thành công.
- `putAndFlush` tôn trọng `saveBlocked`; `readAllAsync` không ghi đè dirty mới hơn.
- `shutdown()`: set `saveBlocked=true` → join flushLoop → đóng conn (Zero-Data-Loss drain).
- **Test:** `DatabaseConcurrencyTest` — 10 thread × 1000 ghi, 0 mất, 0 exception, 16-thread contention 50k ops 0 BUSY (mục 11).
- **Verify:** `gradle test --tests "*DatabaseConcurrencyTest*"` + `PRAGMA integrity_check` = ok.
- **Rollback:** `git checkout -- Database.java` + restore DB backup.

### S2 — TradeService escrow state machine (ISSUE-001; IDEA-0681, 0686, 0720, 0020, 0288, 0299)
- Schema `trade_escrow(trade_id, side, amount, state)` + `ledger` idempotency.
- State `OPEN → LOCKED → COMMITTING → COMMITTED | ABORTED`, `UPDATE ... WHERE state='LOCKED'` + kiểm `affectedRows == 1`.
- `releaseEscrow` chỉ cộng phí 1 lần (bỏ `deposit ×2`).
- Recovery quét `LOCKED` quá 10 phút lúc boot (`Escrow Crash Recovery`).
- **Test:** `TradeEscrowTest` + `EconomyInvariantFuzzer` 10.000 ops → `Δ tổng cung = 0`; 200 lần hủy/disconnect đồng thời → delta 0, 0 dupe.
- **Verify:** unit + staging bot 2 người; rollback: feature-flag tắt `/giaodich` + `git checkout`.

### S3 — Rollback idempotent (ISSUE-003; IDEA-0682, 0020)
- `UNIQUE(tx_uid, entry_type)` ledger; `refundOnce(txUid)` gọi 5 lần → chỉ cộng 1 lần.
- Sửa `PhongEconomyPlugin.java:126,138` (cờ in-memory → ghi DB nguyên tử).
- **Test:** `RollbackIdempotentTest` (gọi 5 lần).

### S4 — RpgService XP carry + XpEventHook cancel (ISSUE-004; IDEA-0041, 0050, 0074)
- `canTake = waitingBreakthrough ? max(0, req − pr.xp) : req`; `remaining = carry` (bỏ `+= carry`).
- `XpEventHook.fire` trả boolean, tôn trọng cancel; `PhongRpgPlugin` ghi actor UUID thật (không `"console"`).
- **Test:** `XpCarryTest` 3 cấp liên tiếp, XP vượt nhiều cấp.

### S5 — HeroItems + stale ItemMeta + RpgGui confirm (ISSUE-005, ISSUE-020; IDEA-0042, 0043, 0044)
- `HeroItems.give` không ghi đè slot 0–3 có đồ người dùng → tìm slot trống / drop + thông báo.
- `setHeroStats/setSkillDamage/setLinhBai` kiểm `ItemMeta` hiện tại & PDC trước khi ghi đè.
- Sửa `RpgGui.java:192` `confirmed=false` → `true` khi bấm xác nhận.
- **Test:** `HeroItemsOverwriteTest`, `RpgGuiConfirmTest`.

### S6 — WeaponModeService 9 slot + events (ISSUE-002; IDEA-0186, 0993)
- Đăng ký `NUMBER_KEY` 1–9 (thêm 5–8), `InventoryDragEvent`, `InventoryCloseEvent`, `BlockBreak/BlockDamage`.
- `PlayerDeathEvent` khôi phục slot 5–8 TRƯỚC `e.getDrops()`.
- Chặn quick-click packet desync trên 9 GUI (IDEA-0186).
- **Test:** `WeaponSlotTest` (drop/swap/chết slot 5–8, 0 dupe) + bot staging.

### S7 (gộp nhanh) — Quest claim lock (ISSUE-006; IDEA-0561) & Resource node Interaction (ISSUE-007; IDEA-0322, 0045)
- `QuestService`: `claimedQuests` persistent + AuthMe gate + mục tiêu 100% + reset 00:00.
- Resource node: `Interaction` entity + `setTransformation` thay `setScale` reflection.
- **Test:** `QuestClaimTest`; bot click node.

### Sau 6–7 task trên, tiếp tục theo thứ tự:
| S8 | PhongOps backup async + exclude DB + manifest SHA-256 | ISSUE-008; IDEA-0201, 0202, 0204, 0078, 0966 |
| S9 | PhongGuard lockdown PreLogin + BOM removal + plugin.yml typo PhongBot | ISSUE-009, 015; IDEA-0161, 0162, 0046, 0047 |
| S10 | World Difficulty + WG flags | ISSUE-012; IDEA-0321, 0097, 0989 |
| S11 | Owner/Zero-OP/`/elevate` + 2FA + rcon + secrets ACL | ISSUE-011; IDEA-0121, 0122, 0131, 0132, 0137, 0972 (**chờ D1**) |
| S12 | Di dời C: → E: + CoreProtect disk | ISSUE-013; IDEA-0003, 0092, 0202, 0208, 0991 (**chờ D2/D3**) |

## E. QUY TRÌNH DUYỆT TỪNG TASK (bắt buộc)
1. Tôi mở nhánh `sprint-p0/S<nn>` từ baseline commit → viết code + test → `gradle test` xanh.
2. Chạy staging (25577) → lint/lines/PRAGMA → ghi log + SHA-256.
3. Gửi anh duyệt “Go/No-Go” từng task. **Chỉ sau khi anh duyệt mới merge / deploy.**
4. Cập nhật `DOCUMENTATION\16_REMEDIATION_TRACKER.md` kèm bằng chứng; **không cộng điểm nếu thiếu log/screenshot/benchmark.**

## F. CÂU HỎI ANH CẦN TRẢ LỜI NGAY
1. **D1..D6** ở §B (chọn a/b/c; D6 cho phép hay không).
2. Có đồng ý bắt tay ngay **Phase 0: P0-01, P0-03, P0-04, P0-05, P0-06, P0-09, P0-10** (không cần chờ D1..D5) không?
3. Có đồng ý tôi triển khai **S1 (Database thread-safety)** + **S3 (Rollback idempotent)** + **S4 (XP carry)** trước, vì 3 task này nhỏ, ít rủi ro, có test rõ ràng (theo đúng IDEA-0041/0682/0281)?