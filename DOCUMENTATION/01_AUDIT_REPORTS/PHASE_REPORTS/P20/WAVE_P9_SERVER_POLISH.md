# WAVE P9 — SERVER POLISH (jail / mute / chuẩn lệnh / hero GUI / trade 54ô / bảo vệ)

Ngày: 2026-12-21. Nguồn sự thật: `PROJECTS/ThieuNienTayDu`.

## 1. Yêu cầu chủ dự án (P9)
- Bỏ tiền tố `tntd` cho lệnh → tên chuẩn.
- `/lp` có GUI bật/tắt dễ + lệnh chỉnh từng người.
- Jail, mute (chưa có).
- Bảo vệ spawn/khu trade: anti-drop, chặn nổ block, chặn phá/đặt.
- Hero GUI nâng cấp (sửa "không thể đổi tướng"); Trade GUI 54 ô kiểu crafting nhiều nguyên liệu.
- GUI quản lý server mạnh; rà 10 mod bảo vệ; cập nhật 200 tiêu chí.

## 2. Đã làm (bằng chứng)
### 2.1. Bỏ tiền tố `tntd` — LỆNH TÊN CHUẨN
- Đổi: `/tntdhome /tntdsethome /tntddelhome /tntdhomes` → **`/home /sethome /delhome /homes`**;
  `/tntdrtp` → **`/rtp`**; `/tntdrace` → **`/race`**; `/tntdsec` → **`/sec`**; `/tntdgive` → **`/tgive`**.
- **Bỏ `/reload`** (trùng vanilla `ReloadCommand`; thân cũ chỉ gọi `ModEvents.register()` idempotent).
- Điều kiện đi kèm (P8 chứng minh brigadier gộp node trùng tên): `essential_commands` phải
  KHÔNG đăng ký `/home` `/rtp`. Đã sửa config QA: `enable_home=false`, `enable_rtp=false`
  (backup `EssentialCommands.properties.bak_p9_20261221-130859`).
  **Primary chưa sửa** (2 flag đó còn true) — nếu promote P9 cần sửa tương tự.
- Test: `CommandTreeGameTests` (GameTest dựng dispatcher thật) + `CommandCollisionContractTest`
  (9 JUnit) — khẳng định tên chuẩn CÓ, tiền tố tntd KHÔNG còn, không chiếm `trade/lp/reload`.

### 2.2. JAIL + MUTE (mới, enforce thật, persist)
- `security/PunishmentManager.java` (MỚI): JAIL/MUTE có thời hạn (phút) hoặc vĩnh viễn;
  logic thời hạn là hàm thuần theo `nowMs`; JSON `tntd_punishments.json` qua AtomicJsonFile;
  `tickEnforce(server)`: dọn án hết hạn ~2s + kéo người bị giam về điểm jail (bán kính 6 ô).
- Hook: `TntdSecurityBridge` chặn chat nếu MUTE; chặn mọi lệnh nếu JAIL (trừ jail/unjail/sec/help).
- `ModEvents`: `PunishmentManager.init()` + `tickEnforce` mỗi tick.
- Lệnh (admin-only): `/jail <p> [phút] [lý do]`, `/unjail <p>`, `/mute <p> [phút] [lý do]`, `/unmute <p>`.
- Test: `PunishmentManagerTest` (7 JUnit) — biên hết hạn, vĩnh viễn, expire, clear, JSON round-trip.

### 2.3. HERO GUI vanilla + sửa lỗi "không thể đổi"
- `gui/VanillaHeroGui.java` (MỚI, 54 ô VanillaMenu): 10 tướng kèm vai trò/chỉ số/4 chiêu/giá;
  **cho đổi tướng** với phí $2500 nhất quán `/chontuong` (trước đây `openHeroSelect` CHẶN đổi
  còn `/chontuong` cho đổi — mâu thuẫn). `RpgGuis.openHeroSelect` route sang bản vanilla.

### 2.4. TRADE 54 ô kiểu crafting (nhiều nguyên liệu)
- `gui/VanillaCraftTradeGui.java` (MỚI): `/npctrade` mở bàn chế — lưới 3×3 nguyên liệu (mỗi ô
  ghi CẦN/ĐÃ NẠP + xanh-đỏ), ô KẾT QUẢ nói rõ nhận gì, nút CHẾ; kiểm túi THẬT trước khi trừ.
  `/npctrade offers` giữ danh sách offer cũ.

### 2.5. BẢNG QUẢN TRỊ + QUYỀN
- `gui/AdminPanelGui.java` (MỚI, 54 ô): tab Người chơi / Án phạt / Vùng bảo vệ / Quyền / Hệ thống.
- `security/PermReflect.java` (MỚI): đọc primary group LuckPerms qua reflection (read-only, không ghi).
- Lệnh: `/panel` (mở bảng), `/perm` (tab quyền), `/perm op|deop|info <player>`.

### 2.6. BẢO VỆ (mixin mới — verify applied)
- `resources/tntd.mixins.json` + `mixin/ExplosionBehaviorMixin` + `mixin/ServerPlayerEntityDropMixin`.
- `SafeZoneManager.canDrop(...)` (mới). `ExplosionBehaviorMixin` chặn nổ phá block khi
  `allowExplosion=false`; `ServerPlayerEntityDropMixin` chặn ném đồ (phím Q) khi `canDrop=false`.
- Log gameTest xác nhận: "Mixing ExplosionBehaviorMixin into ExplosionBehavior",
  "Mixing ServerPlayerEntityDropMixin into ServerPlayerEntity".

### 2.7. Mod bảo vệ
- `DOCUMENTATION/PROTECTION_MODS_AUDIT_P9.md`: 7 giữ / 4 xem xét tắt (không tắt trong phiên này).

## 3. Build & test
| Mục | Kết quả |
|---|---|
| `gradlew build` | **BUILD SUCCESSFUL 44s** |
| JUnit | **190/190** (40 suite; +7 PunishmentManagerTest) |
| Fabric GameTest | **24/24** "All 24 required tests passed" |
| PermissionAuditTest | ALL PASSED, 0 SKIP |

## 4. Candidate
`STAGING/P9_20261221/ThieuNienTayDu-1.0.0-P9_20261221.jar`
SHA-256 `3F2A7A17C3632B78D627F971F694ADD69DE4D0DFA2F7513F1792520D5ED33CB9` (1,037,996 B) — [bản giữa các đợt: 84412CE8 → 12798761 → 287F4662 → cuối 3F2A7A17]
`gradlew clean build` SUCCESS 48s, JUnit **196/196** (41 suite), GameTest **30/30**.
Đã cài QA (P8 `980A2E90` giữ `.P8_*.bak`). Primary không đụng (`38A6EAE4…A661`).
Checkpoint trước sửa: `BACKUPS/P9_CMD_DROP_TNTD_20261221/PRE` (178 file).

## 4b. Bổ sung sau (đợt tiếp): ô giam (BLK-17) + GameTest enforce
- **JailCell** (`security/JailCell.java`, MỚI): phòng 5×5 có rào (sàn polished deepslate,
  tường IRON_BARS, trần deepslate bricks, 1 ô cửa sắt, đèn sea lantern), idempotent — dựng
  on-demand tại điểm jail (0,100,300 chưa có công trình trước đây). `JailCell.ensure` được
  gọi trong `tickEnforce` và `/jail` trước khi teleport (teleport vào cy+1 để không kẹt sàn).
- **PunishmentGameTests** (MỚI, 3 GameTest): jailed player bị **leash** về điểm jail khi
  rời xa (>6 ô); mute hết hạn qua `expire`; ô giam có sàn/IRON_BARS/không khí bên trong và
  `ensure` idempotent. → GameTest 24 → **27**.

## 4c. Bổ sung đợt 3: HELP nội dung + luật lệnh khi giam + headless boot
- **BUGFIX HELP (thật, người chơi thấy)**: `VanillaHelpGui.topicContent` dùng khoá switch SAI
  so với `TOPIC_TITLES` (`batdau` thay vì `guide`, `toc` thay vì `race`, `nhanvat` thay vì
  `character`, `thuonghoi` thay vì `market`, …) → **4 topic rơi vào "(nội dung đang hoàn thiện)"**
  dù đã viết nội dung, và 3 case chết (`canhgioi`, `kiepnan`, `luat`). Đã sửa khoá + viết
  nội dung cho cả 14 topic + bổ sung lệnh P9 (`/panel`, `/jail`, `/mute`, `/perm`, `/home`,
  `/rtp`, `/npctrade`, `/race`). **Test khoá:** `HelpTopicCoverageTest` (3 JUnit) — mọi khoá
  TOPIC_TITLES phải có case, không case chết, help nhắc lệnh P9, không còn tiền tố `tntd`.
- **Luật lệnh khi bị giam** tách ra hàm thuần `PunishmentManager.isCommandAllowedWhileJailed`
  (trước nằm trong lambda, không test được); bridge gọi hàm đó. **Test:** thêm 1 JUnit
  (`jailCommandRuleAllowsOnlyPunishmentAndHelpCommands`) → `PunishmentManagerTest` lên 8.
- **Headless server boot (verify P9 thật)**: `gradlew runServer` → `Done (0.510s)!`,
  **0 ERROR/FATAL**, heart pack `http://127.0.0.1:60529/...`, mixin nạp. Server tự khởi đã
  được dừng đúng PID 11060 (chỉ còn GradleDaemon).
- **Kết quả:** `gradlew clean build` SUCCESS 46s (hash tái lập), **JUnit 196/196** (41 suite),
  **GameTest 27/27**.

## 4d. Bổ sung đợt 4: chứng minh HÀNH VI bảo vệ (mixin) + không xung đột mixin
- **Trước**: chỉ có log "Mixing ... into ..." (đã nạp) — KHÔNG chứng minh luật có chặn.
- **`SafeZoneProtectionGameTests` (MỚI, 3 GameTest)**: `explosionDoesNotBreakBlocksInsideSafeZone`
  (TNT nổ trong zone `allowExplosion=false` → block **không** bị phá); đối chứng
  `explosionStillBreaksBlocksOutsideSafeZone` (ngoài zone vẫn phá được → mixin không chặn
  quá rộng); `canDropIsFalseWherePlacingIsForbidden`.
  → GameTest 27 → **30**.
- **Quét mixin xung đột** (65 jar QA): không mod nào khác mixin `ExplosionBehavior` hay
  `dropSelectedItem` → 2 mixin P9 không đụng ai.
- **Kết quả:** `gradlew clean build` SUCCESS 48s (hash tái lập), JUnit 196/196, GameTest 30/30.

## 5. Còn mở / chưa làm
- **Runtime client chưa kiểm**: `/jail /mute /panel /perm /npctrade /home /rtp`, hero GUI, trade
  bàn chế, anti-drop/explode — cần mắt người (BLK-12/BLK-14).
- 200 tiêu chí (H) đã thêm phụ lục P9 (delta), chưa sửa từng dòng 200 mục.
- Mod overlap (4 xem xét tắt) chưa click-test.
- Primary config essential_commands chưa tắt enable_home/rtp (chờ promote).
- JailCell dựng trong world runtime (không bake tĩnh) — nếu muốn cố định hoàn toàn cần bake.
