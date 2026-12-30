# SESSION_RECOVERY.md — Hướng dẫn khôi phục sau gián đoạn (§4)

## ⚠ BẰNG CHỨNG THỰC TẾ NGÀY 2026-12-20 (đọc trước khi tin các mục bên dưới)
Tài liệu này + STATE/LEDGER đã bị đóng băng 19/12 12:42 trong khi công việc vẫn tiếp diễn
(WAVE1→10 ngày 19/12, P2/P3/P3.1/P4/P5 + wave GUI P6 ngày 20/12). **Luôn verify filesystem
trước khi tin docs.** Bộ đếm thực tế hiện tại:

| Mục | Giá trị thực tế 20/12 |
|---|---|
| Candidate mới nhất | `STAGING/P10_20261222/ThieuNienTayDu-1.0.0-P10_20261222.jar` = `C66C69CB…AAC1BA` (1,054,937 B), **đã cài QA**; P9 `3F2A7A17` giữ trong STAGING/P9_20261221 |
| Tests | JUnit 203/203 (42 suite) + GameTest 33/33 (dispatcher thật, mixin applied) + PermissionAudit PASSED |
| Config QA đã đổi | `EssentialCommands.properties` enable_home=false enable_rtp=false (backup `.bak_p9_20261221-130859`); primary chưa |
| QA instance thật | `C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\TNTD_MapMoi_20261217` (77 file mod = 66 bật + 11 disable; world `TNTD_WORLD_V2_STAGING`) — KHÔNG phải `TNTD_P2_QA_20261219` (đã không còn) |
| Primary | `instances\1.21.11(1)` — TNTD jar **không đổi** `38A6EAE4…A661` |
| Báo cáo wave mới nhất | `DOCUMENTATION/WAVE_P8_COMMAND_COLLISION.md` (+ `WAVE_P6_GUI_VISUAL_AND_GAMETEST_FIX.md`) |
| Build | `:runGameTest` là **một phần của `gradlew build`** (không có task `runGameTestServer` — gọi sai sẽ BUILD FAILED). Build **tái lập bit**: JavaDoc không vào bytecode (sửa comment rồi build lại vẫn ra đúng hash cũ) |
| Log build | `TEST_RESULTS/P8_CLEAN_BUILD.log` (mới nhất), `P8_TEST_RERUN.log`, `P8_CMDCOLLISION_BUILD.log`; stack GameTest xem `build/run/gameTest/logs/debug.log` |
| ⚠ Giới hạn agent | Model phiên 20/12 **không đọc được ảnh** (`read_files` → `Current model does not support image input`). Ảnh 18–19/12 đã có mô tả trong báo cáo Prompt 2/A4, nhưng **không có ảnh nào cho candidate 20/12** (muộn nhất 19/12 07:00) |
| ⚠ Tool 30s | Mỗi lệnh shell bị giới hạn ~30s. `clean build` (~40–80s) phải chạy qua `Start-Process` + bat file rồi poll log, không chạy inline |

## Khi phiên mới bắt đầu (sau ECONNRESET / restart / context limit)


### Bước 1 — Đọc trạng thái (THỨ TỰ CỐ ĐỊNH)
1. `AUTONOMOUS_EXECUTION_STATE.md` — current phase/task/blocker.
2. `MASTER_TASK_LEDGER.csv` — task + status + evidence (nguồn sự thật về tiến độ).
3. `OPEN_BLOCKER_REGISTER.md` — cái gì chờ owner/external.
4. `NEXT_ACTION.md` — thao tác tiếp theo chính xác.
5. `../CHANGELOG.md` — lịch sử thay đổi gần nhất.

### Bước 2 — Verify filesystem (không giả định)
```
# instance + mods
ls "<instance>\minecraft\mods\*.jar"        # expect 70 jar + 10 disabled
ls "<instance>\minecraft\saves\TNTD_RADMIN_WORLD"   # expect tồn tại, 61+ files
# tntd-backup artifact
Get-FileHash "<instance>\minecraft\mods\TntdBackup-1.0.0.jar"  # expect 8E494DF3...FDCE39
# workspace
ls "<instance>\minecraft\TNTD_WORKSPACE\DOCUMENTATION\EXECUTION_CONTROL"  # expect 7+ files
# Minecraft process (luôn trước khi làm gì liên quan launch)
Get-Process | ? { $_.ProcessName -match 'minecraft|lwjgl' }   # expect 0
```

### Bước 3 — Xác định thao tác cuối thực sự thành công
- Đối chiếu ledger status với filesystem thực tế.
- Nếu ledger nói COMPLETED nhưng file không có → filesystem thắng, đánh dấu lại.
- Nếu ledger nói IN_PROGRESS → xem evidence, tiếp tục hoặc làm lại phần thiếu.

### Bước 4 — Tiếp tục từ NEXT_ACTION.md
- Không chạy lại phần đã VERIFIED/AUDITED.
- Không tạo duplicate project/tài liệu.
- Không retry ghi file khi chưa kiểm tra nội dung đã ghi.

## Đường dẫn quan trọng (absolute)
- Primary instance: `C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\`
- Workspace: `...\minecraft\TNTD_WORKSPACE\`
- EXECUTION_CONTROL: `...\TNTD_WORKSPACE\DOCUMENTATION\EXECUTION_CONTROL\`
- Source TNTD (đọc, không sửa): `C:\Users\ASUS\Minecraft-Mods\08_ARCHIVES_BACKUPS\OriginalBackups\ThieuNienTayDu_Migration_20261214\01_PROJECTS\ThieuNienTayDu\`
- TntdBackup project: `...\TNTD_WORKSPACE\PROJECTS\TntdBackup\`
- P12 artifact: `C:\Users\ASUS\Minecraft-Mods\04_WORLD_ASSETS\TNTD_WORLD_CONSTRUCTION_STAGING\P11_ARTIFACTS\ThieuNienTayDu-1.0.0-P12-acceptance.jar`

## Nguyên tắc an toàn khi resume
- READ-ONLY với source TNTD + world gốc + JAR artifact (chỉ đọc/verify).
- Không force-kill Minecraft đang ghi world.
- Không tự launch GUI (cần owner).
- Mỗi đơn vị công việc xong → ghi ledger + state + NEXT_ACTION TRƯỚC khi chuyển.
## Ghi chú Prompt 1 (2026-12-19)
- Env User `TNTD_WORLD_BAKE=tam_gioi_slice` đang set — phải clear trước khi launch (BLK-06).
- Candidate mới: `STAGING/ThieuNienTayDu-1.0.0-prompt1-rc1.jar` SHA D71EB277...284B (chưa cài).
- Env var mới của mod: JVM `-Dtntd.heartPackUrl=<url>` (tùy chọn, cho peer LAN/remote — BLK-07).

## Ghi chú Prompt 2 (2026-12-19)
- Candidate mới: STAGING/ThieuNienTayDu-1.0.0-prompt2-rc1.jar SHA 3D311C5C...FF214 (chưa cài).
- QA profiles: TNTD_P2_QA_20261219 (candidate), TNTD_P2_VANILLA_QA_20261219 (fabric-api only).
- QA worlds: instance saves/TNTD_P2_QA_WORLD; PROJECTS/.../run/world_p2_srv (dedicated copy).
- QA tools mới: TEST_RESULTS/P2_QA_20261219/tools/p2_see.py, click_at.ps1.
- Vanilla client proof: server/00000000/7a1e7d2c-... in reload list; HUD hearts 0 (control 13).
- Vanilla client proof: server/00000000/7a1e7d2c-... in reload list; HUD hearts 0 (control 13).

## Ghi chú Prompt 3 (2026-12-19)
- Phiên trước (nhãn PROMPT4 06:52–07:12) ngắt giữa wave source; Prompt 3 đã certify bằng
  clean build (JUnit 139/139, GameTest 14/14, hash tái lập 3DDF6B27…).
- Candidate chính thức: STAGING/ThieuNienTayDu-1.0.0-prompt3-rc1.jar (3DDF6B27…, 848,270 B).
  STAGING/…visual-quality-a4-rc2.jar cùng hash — nhãn cũ, đừng nhầm.
- Report chi tiết: DOCUMENTATION/PROMPT3_RESUME_VISUAL_QA.md. Việc kế tiếp: T-064 runtime QA.

## Ghi chú Prompt 4 (2026-12-19)
- Candidate mới: STAGING/ThieuNienTayDu-1.0.0-prompt4-rc1.jar SHA 683FFA22… (848,915 B).
  Test: JUnit 141/141, GameTest 14/14 (clean build). QA profile TNTD_P2_QA_20261219 đã chạy
  candidate này. Checkpoint: BACKUPS/PROMPT4_20261219-121817.
- Thay đổi: RaceManager cast charge-on-accept + race cooldown persist (RaceStore `cd`);
  NpcTradeGui/TradeEditorGui atomic; RaceCastCooldownTest mới; GameTest race semantics mới.
- Report tổng hợp P1–P4: DOCUMENTATION/TNTD_CUMULATIVE_PROMPT1_TO_4.md.
  Diễn biến nhóm: EXECUTION_CONTROL/PROMPT4_PROGRESS.md. Việc kế tiếp: BLK-12 runtime QA.
- PowerShell của tool KHÔNG nhận lệnh bắt đầu bằng `>$null`/`>$null=0` — đừng dùng.
- Checkpoint: BACKUPS/PROMPT3_20261219-20261219-115941/PRE (144-file manifest + jar).
- QA profile TNTD_P2_QA_20261219/mods đã nâng lên prompt3-rc1 (bản prompt2 = .bak_prompt2).
- Report chi tiết: DOCUMENTATION/PROMPT3_RESUME_VISUAL_QA.md. Việc kế tiếp: T-064 runtime QA.

