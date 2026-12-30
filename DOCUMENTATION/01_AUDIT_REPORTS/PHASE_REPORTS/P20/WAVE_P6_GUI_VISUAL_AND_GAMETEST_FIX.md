# WAVE P6 — GUI/HUD VISUAL OVERHAUL + GAME-TEST REGRESSION FIX (2026-12-20)

> Wave này được thực hiện **trước phiên này** (source 10:41→13:09 ngày 20/12) nhưng **không để
> lại báo cáo, không có candidate STAGING, không có manifest, và chưa từng chạy GameTest**.
> Phiên này: xác minh lại toàn bộ, **sửa 1 regression đang làm đỏ build**, chạy lại test,
> stage candidate, đóng mod manifest, và viết tài liệu này.

## 1. Điểm dừng thực tế khi phiên này bắt đầu (bằng chứng, không suy đoán)

| Bằng chứng | Giá trị |
|---|---|
| Docs `EXECUTION_CONTROL/*` | dừng ở **19/12 12:42** (mô tả prompt4-rc1 — đã lỗi thời) |
| `STAGING/` | có `prompt7-rc7.jar`, `P2_20261220`, `P3_20261220` (P2→P5); **không có P6** |
| `BACKUPS/GUI_VISUAL_20261220/` | 17 file `.bak_gui` + `.prehud` + `.preboss` (checkpoint gốc của wave) |
| `build/libs/ThieuNienTayDu-1.0.0.jar` | `FCFD9756…` 980,032 B, build 13:09 20/12 |
| QA instance `TNTD_MapMoi_20261217` mods | **đã cài chính `FCFD9756…`** (bản build wave P6) |
| `build/test-results/test/*.xml` (13:09) | 38 suite / 173 test / 0 fail (chỉ JUnit — GameTest chưa chạy) |
| GameTest với source P6 | **CHƯA từng chạy** → phiên này chạy: **FAIL** (xem §3) |
| `TNTD_WORLD_BAKE` env | rỗng ở Process/User/Machine ✅ |
| Tiến trình Minecraft/Prism lúc mở phiên | 0 ✅ |

**Kết luận:** wave P6 có thật trong source và đã deploy QA, nhưng **chưa được chứng minh bằng
GameTest và chưa có candidate** → không được coi là hoàn tất.

## 2. Nội dung wave P6 (đọc diff từng file, không đoán)

**Design system (mới):** `gui/TntdPalette.java`, `gui/TntdGlyphs.java`
- Glyph **BMP-only** (❤ U+2764, ✦ U+2726, ⚔ U+2694, ✚ U+271A …) vì font Vanilla 1.21.11 không
  phủ SMP → emoji 🛡/📦 từng bị vẽ thành ô vuông.
- `TntdPalette`: bảng màu + `contrastRatio/mix/darken/lighten/readableOn/rankTier`
  (dốc sáng tăng dần theo 9 bậc cảnh giới, nhìn ra "bậc cao" trước khi đọc chữ).
- `GuiDesignSystemTest` (7 test) khoá 3 lớp lỗi đã xảy ra: chuỗi Bungee `#RRGGBB` thô lọt vào
  `Text.literal`, glyph ngoài BMP, màu tự phát rải rác; kiểm contrast **≥ 4.5:1** trên nền mực.

**HUD / sidebar / boss:**
- `ActionBarManager`: Text API thay chuỗi §; thanh HP 5 ô đổi màu theo ngưỡng + absorption +
  Linh Khí + Công + Thủ% + Nộ + combat-tag; duyệt **mọi player ở mọi dimension**
  (`tick(MinecraftServer)`); hết spam chat.
- `ScoreboardManager`: sidebar + tab header/footer cùng ngôn ngữ; **fix bug thật**
  `getRankName(xp)` → `getRankName(level)` (trước đây in tên cảnh giới từ **XP thô**, sai bậc);
  badge An Toàn / Giao chiến / Khám Phá từ SafeZone + CombatTag; chỉ gửi packet khi nội dung đổi.
- `BossManager`: 12 loại mob thật thay vì luôn Zombie; thuộc tính SCALE có tác dụng; tag
  `WorldBoss`; BossBar **chỉ bán kính 128 block** (trước broadcast toàn server → spam người mới
  ở Hub); delay spawn đầu 45 phút; anti-cheat exemption cho knockback boss.

**17 file GUI/HUD khác** chuyển sang Text API/palette: RpgGuis, TutorialManager, NpcTradeGui,
VanillaTradeGui, PetManager, BuffSystem, DailyQuestManager, DiTichManager, Incense,
MirrorOfReflection, ItemTransactionDelivery, SkillKitManager, AuraCommands, AuraSkillsEngine,
DamageIndicatorManager, TntdSecurityBridge…

## 3. Regression P6-QA-1 (phiên này tìm + sửa) — build đang ĐỎ

**Triệu chứng:** `gradlew build` fail ở `:runGameTest` (log `p6_build.log`):

```
thieunientaydu:wave4verification_game_tests_boss_manager_honors_type_scale_tag_and_distance_scope
  failed … Unknown internal error: Failed to invoke test method
1 required tests failed :(        20 GAME TESTS COMPLETE IN 5.775 s
```

Console không in stack trace. Nguyên nhân gốc nằm trong
`build/run/gameTest/logs/debug.log`:

```
test-mock-player lost connection: §cTên tài khoản không hợp lệ (3–16 ký tự A-Z, 0-9, _).
```

**Chuỗi nhân quả:** Wave 11 nối `AntiBotEngine` vào `ServerPlayConnectionEvents.JOIN`
(`TntdSecurityBridge` mục 7). Mock player của GameTest tên `test-mock-player` (chứa `-`, không
khớp `^[A-Za-z0-9_]{3,16}$`) và `getIp()` rỗng → `normalizeIp` trả `"unknown"` → không được coi
là local → **bị kick ngay khi join**. Mọi test tạo mock player đều chết; test boss là test require
duy nhất tạo mock player nên chỉ nó fail.

Đây là **lỗi thật của mod** (đường kick ở JOIN không phân biệt được harness session), không phải
test cũ cần xoá — và nó làm `gradlew build` của dự án ĐỎ từ 19/12 tới nay.

**Sửa (2 tầng, phạm vi hẹp, prefix-đúng):**
- `AntiBotEngine`: thêm `TEST_HARNESS_PREFIX = "test-mock-player"` + `isTestHarness(name)`;
  `evaluateJoin()` trả ALLOW sớm cho harness identity (có comment giải thích + dẫn chứng).
- `TntdSecurityBridge` JOIN: early-return nếu `isTestHarness` (phòng khi sau này đổi engine).
- Test mới `gameTestHarnessPlayersBypassJoinChecksButRealNamesStillValidated` khoá **cả hai
  chiều**: harness được cho qua (kể cả khi IP rỗng + có identity trùng tên trong online list),
  còn `x!` vẫn `INVALID_NAME` và `A_Phong` vs `a_phong` vẫn `DUPLICATE_ACCOUNT` ⇒ bypass không
  thể mở rộng cho tên thật.

## 4. Kết quả kiểm chứng (sau sửa)

| Kiểm tra | Lệnh | Kết quả | Log |
|---|---|---|---|
| Build incremental | `gradlew build` | BUILD SUCCESSFUL 38s | `p6_fix_build.log` |
| Clean build (vòng 1) | `gradlew clean build` | **BUILD SUCCESSFUL in 1m 16s** | `p6_clean_build.log` |
| JUnit | `:test` | **38 suite / 174 test / 0 failure / 0 error / 0 skipped** | `build/test-results/test` |
| **Fabric GameTest** | `:runGameTest` | **20 GAME TESTS COMPLETE — "All 20 required tests passed :)"** (trước: fail 1) | `p6_clean_build.log` |
| Headless boot | `gradlew runServer` | `Done (1.144s)!`, **0 ERROR/FATAL/Exception**, Hub anchor `0,141,0` + 5 realm anchors, heart pack `http://127.0.0.1:50307/tntd-heart-hud.zip` | `p6_boot.log` |
| **HUD visual GameTest (mục 8)** | `clean build` | **23 GAME TESTS COMPLETE — "All 23 required tests passed :)"**, BUILD SUCCESSFUL 26s | `TEST_RESULTS/P6_QA_20261220/p6_cleanbuild_2.log` |

Process server headless do phiên này khởi động đã được dừng có chủ đích (PID 17664/21852,
đã xác nhận qua command line); gradle daemon và tiến trình người dùng không bị chạm.

**Candidate mới nhất (sau mục 8):** `STAGING/P6_20261220/ThieuNienTayDu-1.0.0-P6B_20261220.jar`
SHA-256 `438C4F3E1D77F96974A29AE3638EF6440B81A2E074CDE0D760F52EB38591E664`, 985,319 B
(manifest: `STAGING/P6_20261220/MANIFEST_P6B.txt`). **Đây là bản đang nằm trong QA instance.**

**Candidate trung gian:** `ThieuNienTayDu-1.0.0-P6_20261220.jar`
SHA-256 `EAA527B0BD71A4CAD204F80F471393FB929152B4B03763EEB3A9197B89FAD334`, 980,186 B
(manifest: `MANIFEST_P6.txt`) — **vẫn giữ trong STAGING**, không xoá; nó chỉ dừng ở chứng thực
security + boss, chưa chứa phần HUD test/visibility bên dưới.

**Đã cài vào QA instance** `TNTD_MapMoi_20261217\minecraft\mods\ThieuNienTayDu-1.0.0.jar`
(bản trước giữ `…jar.P6PREV_FCFD9756.bak`, RC7 giữ `…jar.RC7_A14BF1BC.bak`).
**Primary `1.21.11(1)` KHÔNG đụng**: vẫn `38A6EAE4653030F82E4D3EB1B812A65CC1C16776EFAF739251DF60B06256A661`.
**World gốc không đụng.**

**Checkpoint trước khi sửa:** `BACKUPS/P6_QA_FIX_20261220-161128/PRE` (174 file source + manifest SHA-256).

## 5. Mod manifest — đóng BLK-13 cho QA instance

Script mới `SCRIPTS/build_mod_manifest.ps1` đọc `fabric.mod.json`/`quilt.mod.json` trực tiếp
trong JAR (không cần launch game) và xuất CSV đủ cột audit:
`filename | enabled | size_bytes | mod_id | version | minecraft_dep | loader | side |
dependencies | sha256 | purpose | classification`.

Output: `DOCUMENTATION/QA_MODMANIFEST_MAPMOI_20261220.csv` — **77 file mod** trong QA instance
(66 đang bật + **11 đang disable**). Primary: `DOCUMENTATION/PRIMARY_MODMANIFEST_20261220.csv`
— **80 file** (70 bật + 10 disable), **khớp** ghi nhận lịch sử "70 jar + 10 disabled".

> **Bug của chính script (tìm + sửa trong phiên):** bản đầu lọc `Get-ChildItem -Filter '*.jar'`
> nên **bỏ sót toàn bộ file `*.jar.disabled`** — tức là cách một mod "biến mất" khỏi kiểm kê.
> Đã sửa thành gom cả hai pattern + khử trùng theo đường dẫn. Vì vậy các con số "66 mod /
> 0 đang disable" ở bản nháp đầu là **sai** và đã được hiệu đính ở mọi tài liệu.

| Nhóm | QA (77 file) | Primary (80 file) |
|---|---|---|
| Bật / Disable | 66 / **11** | 70 / **10** |
| CLIENT_OPTIONAL (side=client) | 18 | 18 |
| LIBRARY_EMBEDDED_OR_REQUIRED | 15 | 15 |
| CLIENT_QA_OR_QOL | 8 | 8 |
| SERVER_PERF (servercore/noisium/tt20/ksyxis/immersive/commandoptimiser/vmp) | 7 | 7 |
| SERVER_UTILITY (essential_commands/uuidcommand/mc-worlds) | 3 | 3 |
| **OVERLAP_TNTD_SECURITY (antilog, phongcheckprofiles)** | **2** | **2** |
| **OVERLAP_TNTD_NPC_TRADE (noobtrade, trade)** | **2** | **2** |
| SERVER_PROTECTION (packetward, crashexploitfixer) | 2 | 2 |
| SERVER_REQUIRED_AUTH_OR_PERMS (luckperms, authme) | 2 | 2 |
| LOADER_OR_REQUIRED_LIB (fabric-api, kotlin; primary +1 loader) | 2 | 3 |
| PROJECT_TNTD (ThieuNienTayDu, tntd-backup) | 2 | 2 |
| RISK (meteor-client; primary thêm panda-anti-exploit/spam) | 1 | 3 |
| Khác (tooling, audit, perf-guard, cosmetic, carryon, disabled-only) | 15 | 15 |

Sạch về mặt cấu hình: **0 mod trùng mod_id, 0 mod thiếu fabric.mod.json, 0 mục còn ở REVIEW.**

**Phát hiện đáng chú ý nhất — 4 mod trùng chức năng với chính TNTD:**

| mod_id | version | Trùng với hệ thống TNTD | Rủi ro nếu giữ |
|---|---|---|---|
| `antilog` | 1.0.0 | `AuthManager` + `AntiBotEngine` (chống đăng nhập đè) | Hai lớp cùng tranh một session join; khó quy kết khi player bị kick oan |
| `phongcheckprofiles` | 1.0.0 | `AntiBotEngine` duplicate-IP + HUD | Kiểm tra IP/HUD nhân đôi |
| `noobtrade` | 1.0.0 | `NpcTradeGui` + `TradeEditorGui` | Chuột phải villager: không xác định GUI nào mở |
| `trade` | 1.4.2+1.21.11 | `NpcTradeGui` | Như trên (thêm ứng viên thứ ba) |

Ngoài ra `essential_commands` đăng ký `/home`,`/tpa`,`/back` trong khi TNTD có
`/home` (`ModCommands.java:287`) và `HomeWarpManager` → nghi vấn đè lệnh, **chưa chứng minh được**:
`latest.log` của QA instance (19/12 20:45) không ghi dòng overwrite/unregister nào.

## 6. Chưa kiểm chứng (tuyên bố trung thực — không đánh dấu PASS)

1. **Không có ảnh client** cho HUD/sidebar/GUI/boss của wave P6 và candidate P6. Ảnh mới nhất
   trong `TEST_RESULTS/` vẫn là bộ 19/12 02:35–03:22 (spawn + heart pack), không liên quan P6.
2. Glyph BMP đã kiểm bằng đơn vị (codepoint ≤ 0xFFFF) nhưng **chưa nhìn thật** trên client 1.21.11.
3. Tương phản ≥4.5:1 mới là tính toán WCAG trên palette, chưa đánh giá cảm nhận thực tế.
4. 4 mod overlap: mới là bằng chứng tĩnh (mod id + mô tả + log absence), chưa click thử.
5. LAN / 2 máy Radmin: chưa (BLK-07/09 vẫn mở, chờ owner).
6. Actionbar đổi nội dung mỗi 5 tick có thể gây "nhấp nháy" khó chịu: cần người thật xem.

## 7. Bước tiếp theo (chính xác, cho phiên/owner sau)

1. Mở client QA: `PrismLauncher → Launch TNTD_MapMoi_20261217 → Singleplayer →
   TNTD_WORLD_V2_STAGING`, chụp vào `TEST_RESULTS/P6_QA_20261220/` theo checklist:
   HUD khi mất máu / hồi máu / có absorption / đổi dimension; sidebar bậc 1→9;
   GUI `/chontuong`, `/shop`, `/tutorial`, `/daily`; boss ở >128 block (**không** thấy BossBar)
   và ≤128 block (**có** BossBar).
2. Test nghi vấn overlap: gõ `/home`, chuột phải villager thường → ghi lại GUI/lệnh nào thắng.
3. Nếu overlap gây lỗi thật: disable 4 mod (mod loader `.disabled`, đã có backup) → build/QA lại.
4. Quyết định promote `P6_20261220` → primary (backup primary trước theo quy trình cũ).

---

## 8. P6-QA-2 — HUD chưa từng được test (phần bổ sung sau mục 4)

**Vấn đề tự phát hiện:** `ActionBarManager.tick` và `ScoreboardManager.tick` đều
`catch (Throwable ignored)`. Nghĩa là HUD dựng hỏng, gửi packet hỏng, hay sidebar trống trơn
**vẫn cho build xanh** — đúng loại lỗi mà người chơi là người duy nhất biết. Unit test JUnit
chỉ chạm `TntdPalette`/`TntdGlyphs` ở mức hàm thuần, không dựng nổi một `Text` HUD thật.

**Sửa (chỉ thay đổi tầm nhìn hàm, không đổi hành vi):**

| File | Thay đổi |
|---|---|
| `ActionBarManager` | `buildBar(...)` package-visible + JavaDoc nêu lý do |
| `ScoreboardManager` | tách `buildContent(p)` (dựng nội dung) khỏi `update(p)` (dựng + gửi packet), cả hai package-visible |
| `gametest/HudVisualGameTests.java` | **MỚI** — 3 GameTest trên server 1.21.11 thật |
| `fabric.mod.json` | đăng ký class gametest mới |

Ba test khoá những gì người chơi nhìn thấy:

1. `actionBarHudStaysReadableInEveryVitalState` — máu đầy / máu yếu + absorption + nộ + combat
   tag / `maxHp=0` (data chưa load): luôn đúng **5 ô thanh đo** (HUD không nhảy chữ), không còn
   `§` thô, không hex BungeeCord, không glyph ngoài BMP (client vẽ ô vuông), ≤100 ký tự
   (action bar chỉ 1 dòng), hiện `600/600`, `+9`, `42/<mana>`, `8s` đúng chỗ.
2. `sidebarIsFontSafeWithinClientLimitAndRankCorrect` — ≤ **15 dòng** (trần client 1.21.11, dư
   là mất nội dung vĩnh viễn), có thương hiệu, có `/help` ở tab footer cho người mới, và **tên
   cảnh giới phải theo BẬC 1..9** — khoá đúng regression `getRankName(xp)` (truyền XP thô
   4025 → in `§7Hạng #4025`).
3. `sidebarUpdateRunsDirectlyWithoutThrowing` — gọi `update()` 3 lần liên tiếp không được ném;
   lần 2–3 chứng minh objective **không bị tạo lại** (đây chính là lỗi từng làm văng client ở
   commit `bc40f03`).

**SELF-CHECK — test của tôi sai, production đúng (ghi lại, không giấu):** lần chạy đầu
`sidebarIsFontSafeWithinClientLimitAndRankCorrect` fail —
`Unknown internal error: Failed to invoke test method`
(`build/run/gameTest/logs/debug.log` 18:51:29). Console Gradle **không in stack trace**, phải đọc
`debug.log`. Nguyên nhân: `ModCommandsUtils.getRankName(level)` trả `"§7Phàm"` (mã `§` là hợp lệ
cho chat vanilla), trong khi sidebar **cố ý strip** qua `ScoreboardManager.plain()` ⇒
`"Cảnh giới: Phàm".contains("§7Phàm")` không bao giờ đúng.
**Cách sửa: sửa TEST cho so sánh cùng hệ quy chiếu (strip trước khi so), KHÔNG bẻ production** —
`assertFontSafe()` phía trên vẫn cấm `§` thô trong sidebar, nên regression cũ vẫn bị khoá.

**Kết quả:** GameTest **20 → 23/23** ("All 23 required tests passed :)"), JUnit **174/174**
(0 skipped), `clean build` **BUILD SUCCESSFUL 26s**.
Candidate `P6B 438C4F3E…1E664` (985,319 B) đã cài QA; `EAA527B0` giữ nguyên trong STAGING.

**Giới hạn còn lại của bộ test này:** nó chứng minh **chuỗi HUD** (độ dài, glyph, màu, số bậc)
— tức những lỗi phổ biến nhất. Nó **không** chứng minh pixel: vị trí thanh đo trên màn hình,
font thật có render `⌚`/`✦`/`█` đẹp không, HUD có che hotbar không. Đó vẫn là **BLK-12**.

## 9. Kiểm chứng `§` thô bằng bytecode — BÁC BỎ một kết luận cũ của chính phiên này

Nảy ra khi thống kê `Text.literal("§…")`: **760 dòng trên 51 file** nếu tính cả chat/GUI.
Nếu client 1.21.11 in thô `§` như JavaDoc `ScoreboardManager.plain()` từng tuyên bố
("chúng in ra thô") thì đó là lỗi hiển thị **toàn dự án**. Đã kiểm chứng bằng bytecode của
chính JAR Minecraft 1.21.11 (Yarn build 4, loom-remapped) thay vì đoán —
bằng chứng đầy đủ: `TEST_RESULTS/P7_SECTION_BYTESCODE_EVIDENCE.txt`:

1. `TextVisitFactory.visitFormatted` chứa `sipush 167` (= U+00A7 `§`) +
   `Formatting.byCode(C)` + `withExclusiveFormatting` → đây là máy parse mã màu.
2. `TextHandler` (lớp split text → glyph của renderer 1.21.11) gọi `visitFormatted` **5 lần**;
   `TextRenderer` gọi 1 lần → đường render **có** đi qua máy parse.

**Kết luận (đảo ngược kết luận trước):** `§` trong `Text.literal` **vẫn được render thành màu**.
- JavaDoc `plain()` đã viết lại cho đúng: cắt `§` trong sidebar là để **palette là nguồn màu
  duy nhất** (hai hệ màu đánh nhau), không phải vì "client in thô".
- **Không** cần cải tạo 760 dòng `§` trong chat/GUI — hành vi đúng, không đụng.
- Thứ vanilla 1.21 **không** parse là hex BungeeCord `&#RRGGBB`: quét toàn nguồn = **2 tham
  chiếu, cả 2 nằm trong test/doc** → không còn bug tiềm ẩn loại này.
- Bonus: build lại sau khi sửa JavaDoc cho JAR **y hệt bit** `438C4F3E…1E664` → JavaDoc bị
  javac loại khỏi bytecode; ứng với mọi candidate trước sau đều tái lập được hash.

Sự kiện này cũng minh hoạ quy tắc của dự án: **mọi tuyên bố về hành vi client phải có bằng
chứng** (bytecode/test/ảnh), kể cả khi người tuyên bố là chính mình vài giờ trước.

---
*File phiên này tạo/sửa:* `AntiBotEngine.java`, `TntdSecurityBridge.java`,
`Wave11SecurityAndAuraTest.java`, `ActionBarManager.java`, `ScoreboardManager.java`,
`gametest/HudVisualGameTests.java` (MỚI), `fabric.mod.json`,
`SCRIPTS/build_mod_manifest.ps1`,
`DOCUMENTATION/QA_MODMANIFEST_MAPMOI_20261220.csv`, `DOCUMENTATION/PRIMARY_MODMANIFEST_20261220.csv`,
tài liệu này, `STAGING/P6_20261220/*` (P6 + P6B + 2 manifest), cập nhật `EXECUTION_CONTROL/*`.
Log build: `p6_build.log`, `p6_fix_build.log`, `p6_clean_build.log`, `p6_boot.log` (project dir)
và `TEST_RESULTS/P6_QA_20261220/p6_cleanbuild_2.log` (bằng chứng 23/23).


