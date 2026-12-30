# PROMPT3_RESUME_VISUAL_QA.md — TNTD Prompt 3 (Qwen 4) — 2026-12-19

Tiếp quản từ filesystem sau phiên bị ngắt (nhãn "PROMPT4", 06:52–07:12). Báo cáo này là
nguồn sự thật cho Prompt 4 đọc tiếp.

## A. Điểm dừng và thay đổi đã tồn tại (đã verify, không giả định)

| Hạng mục | Bằng chứng | Kết luận |
|---|---|---|
| Không process MC/Java/Prism khi bắt đầu | `Get-Process` = 0 | an toàn để build |
| `TNTD_WORLD_BAKE` trong env phiên | không tồn tại (Process+User check) | OK; mọi QA process con không truyền biến này |
| 13 file source đổi so với PRE `BACKUPS/PROMPT4_20261219-065239/PRE` | hash đối chiếu 143/143 file manifest; 12 DIFF + 1 test mới (`ManaCostPolicyTest.java`, untracked) | wave "mana + atomic config + quest chain" đã có trong source, chưa có báo cáo |
| `build/libs/ThieuNienTayDu-1.0.0.jar` (07:08) | SHA `3DDF6B276C723ABC6CB09EBED1445EFB5B539C83CAC51E0E0E6906BD5AEC094E`, 848,270 B = `STAGING/…visual-quality-a4-rc2.jar` | candidate `visual-quality-a4-rc2` ≟ source hiện tại |
| Tests của build 07:08 | test-results chỉ còn dấu vết 1 suite (build bị ngắt) | KHÔNG tin được → chạy lại |
| `gradlew clean build` từ source hiện tại (Prompt 3) | `p3_build.log`: BUILD SUCCESSFUL 2m22s; JUnit **139/139** (27 suite, 0 fail/0 error), GameTest **14/14**; JAR ra lại **cùng hash** `3DDF6B27…` | build tái lập được; wave trước đủ điều kiện candidate |

Checkpoint Prompt 3 (trước khi sửa gì): `BACKUPS/PROMPT3_20261219-20261219-115941/PRE/`
(MANIFEST_SRC_SHA256.txt 144 file + bản sao JAR + CANDIDATES.txt).

## B. File sửa mới trong phiên này

- Không sửa source Java trong Prompt 3 (wave source của phiên trước đã giữ nguyên; chỉ verify + rebuild).
- Script phụ trợ: `PROJECTS/ThieuNienTayDu/p3_count_tests.ps1` (đếm test-results), log `p3_build.log`.

## C. Nội dung wave source trước đó (đã đọc diff, đánh giá)

1. **Skill mana thật** (`Balance.java`, `SkillEngine.java`, `SkillBook.java`): cost = 80% mana hồi
   trong cooldown, clamp [10,250]; charge chỉ khi cast được accept; skill book hiển thị Linh Khí.
   Test mới `ManaCostPolicyTest` (3 test) xác nhận biên/cap/tổng-4-chiếu > 300 mana.
2. **Ult bay chỉ cho "Phi Thiên"** — trước đây mọi tướng ult đều bật allowFlying + teleport +2 block
   mỗi tick (lỗi gameplay rõ nhất còn lại). Giờ gated đúng tên tướng.
3. **Khử trùng âm thanh ult**: dragon growl từng đánh 2 lần cùng vị trí (2 điều kiện trùng) → 1 lần.
4. **AtomicJsonFile** thay `FileWriter` cho QuestManager/TutorialManager/BossConfigManager/
   NPCConfigManager/TreasureManager — hết nguy cơ mất data khi crash giữa lúc ghi.
5. **QuestManager**: starter chain `story_arrive → story_race → story_travel`, `grantQuestXp`,
   `init()` clear maps trước `load()` (chống state dup khi re-init trong phiên).
6. Cooldown persistence/restore (PROMPT1) vẫn nguyên; ThreadLocal damage actor cho attribution.

## D. GUI và hành trình người mới

- CHƯA chạy runtime QA client trong phiên này (mục E). Trạng thái source: VanillaMenu rows-fix
  (P2 D-01) + onboarding welcome-first (P2 D-05) + starter quest chain mới — cần 1 session client
  để chụp bằng chứng như checklist Prompt 3 §5.

## E. HUD và resource pack

- `HeartHudPackService`: pack phục vụ từ `127.0.0.1:<random port>`; override bằng
  `-Dtntd.heartPackUrl=<url>` (BLK-07 mở — LAN/remote CHƯA kiểm chứng, không tự mở firewall).
- Bằng chứng P2 còn hiệu lực: pack prompt + accept path + reload-list + pixel-count
  (`TEST_RESULTS/P2_QA_20261219/10…33_*.png`). Manual click Yes (BLK-09) vẫn chờ owner.

## F. Map trước/sau

- CHƯA chụp trong phiên này. World QA có sẵn: profile `TNTD_P2_QA_20261219` saves
  `TNTD_P2_QA_WORLD`, `TNTD_A4_QA_WORLD`, `TNTD_RADMIN_WORLD_A2_QA`. Ảnh cũ tham khảo:
  `TEST_RESULTS/P2_QA_20261219/`, `TEST_RESULTS/VISUAL_HUB_A4/`, `TEST_RESULTS/VISUAL_QUALITY_A4/`.

## G. VFX trước/sau

- CHƯA runtime QA trong phiên này. Source đã có fix ult-audio + Phi Thiên flight gating;
  `WukongUltimateVfxTest` (unit) pass trong 139/139.

## H. Build / test / runtime

| Lệnh | Exit | Kết quả |
|---|---|---|
| `gradlew.bat clean build --console=plain` (Prompt 3, từ source hiện tại) | 0 | BUILD SUCCESSFUL 2m22s; JUnit 139/139; GameTest 14/14 |
| Hash JAR sau build | — | `3DDF6B276C723ABC6CB09EBED1445EFB5B539C83CAC51E0E0E6906BD5AEC094E` (848,270 B) — giống build bị ngắt 07:08 |

## I. Candidate / hash / checkpoint

- **Candidate mới: `STAGING/ThieuNienTayDu-1.0.0-prompt3-rc1.jar`** SHA `3DDF6B27…AEC094E`
  (bản copy của build verified; KHÔNG cài vào primary).
- `STAGING/…visual-quality-a4-rc2.jar` giữ nguyên (cùng hash, nhãn cũ gây nhầm — Prompt 4 nên coi
  prompt3-rc1 là candidate chính thức).
- Checkpoint: `BACKUPS/PROMPT3_20261219-20261219-115941/PRE/`.
- QA profile `TNTD_P2_QA_20261219/mods/ThieuNienTayDu-1.0.0.jar` đã nâng lên candidate này
  (bản prompt2 `3D311C5C…` lưu thành `…jar.bak_prompt2`, không phải mod load được).

## J. Chưa kiểm chứng / bước kế tiếp cho Prompt 4

### J0. Những gì đã kiểm chứng thêm trong Prompt 3 (không cần lặp lại)
- **Env bake an toàn ở CẢ 3 scope**: `TNTD_WORLD_BAKE` không tồn tại ở Process/User/Machine
  (owner đã clear theo BLK-06); `world_bake_trigger.txt` KHÔNG có trong QA profile → launch QA
  không thể tự bake/stop server. `WorldBaker`/`RealmInteriorBaker` đọc env + trigger file (đã đọc source).
- **Wave source được đọc kỹ qua diff** (không chỉ tin nhãn): SkillEngine (mana + cooldown store +
  ThreadLocal actor + Phi Thiên gate), Balance.manaCost, QuestManager (starter chain + atomic),
  TutorialManager (resumeOnJoin, vanilla tutorial GUI, sửa lệnh tham chiếu sai /xổ số→/quest,
  /bossconfig→/tythi), ModEvents (init trước JOIN, flush khi save).
- **World QA `TNTD_P2_QA_WORLD` còn state người mới**: NewPlayerP2 (c8b454f6…) có
  `story_arrive: done`, mana 25/300, XP 100, balance 1100 → phù hợp kiểm tiếp quest `story_race`.
- **Ảnh tham chiếu hub còn đọc được** (011_spawn_pad_noon_clean.png: bố cục hub/pad/portal rõ,
  không trống trắng) — dùng làm baseline "trước" cho so sánh sau.
- **Cách launch QA đã biết** (từ PrismLauncher-0.log wave A4):
  `prismlauncher.exe --launch <INSTANCE_ID> --world <WORLD_NAME>`.
  Instance QA: `TNTD_P2_QA_20261219`, world: `TNTD_P2_QA_WORLD`.

### J1. Việc chưa làm

1. **Runtime client QA** (BLK-10): launch `TNTD_P2_QA_20261219` (đã có candidate prompt3-rc1),
   world `TNTD_P2_QA_WORLD`, làm checklist §5 (GUI journey) + §7 (map) + §8 (VFX) của Prompt 3.
   Công cụ sẵn: `TEST_RESULTS/P2_QA_20261219/tools/{p2_see.py,click_at.ps1}`,
   `TEST_RESULTS/VISUAL_QUALITY_A4/tools/{capture_window.ps1,send_chat.ps1,...}`.
  Launch QA bằng PrismLauncher: `C:\Users\ASUS\AppData\Local\Programs\PrismLauncher\PrismLauncher.exe`
   (không launch instance primary).
2. Manual pack-prompt Yes (BLK-09) + LAN peer (BLK-07) — vẫn cần owner/người.
3. Nếu GUI lỗi: sửa source, chạy lại `gradlew clean build`, stage candidate mới (rc2), ghi lại báo cáo này.
4. Không xóa `STAGING/*`, không đụng world gốc `TNTD_RADMIN_WORLD`, không commit git (tree dirty 102
   entries được bảo toàn theo quy tắc các phiên trước).