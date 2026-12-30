# TNTD — P20: SỬA NGUYÊN NHÂN GỐC "VFX 0 ĐIỂM" (GÓC NHÌN THỨ NHẤT)

Ngày 2026-12-23 · Candidate `STAGING/P20_20261223/…P20_20261223.jar`
SHA-256 `FF4021BFB80530415B9F9B2D362F4C45B9B4D4869D4ED7E8B7D2E76597F36712` (1,090,179 B) — đã cài QA

---

## 1. XIN LỖI TRƯỚC — TÔI ĐÃ CHẨN ĐOÁN SAI 1 LẦN

Tôi từng kết luận "chủ dự án chơi primary jar 17/12 nên không thấy VFX" — **SAI**.
Chủ dự án chơi **bản copy (QA instance)**. Xin lỗi. Sau khi kiểm lại dữ liệu QA thật
(`TNTD_MapMoi_20261217`, save `TNTD_TEST_PLAY_20261223`, hero "Thái Thượng Lão Quân",
mana 152, xp 999999) tôi tìm ra nguyên nhân THẬT.

## 2. NGUYÊN NHÂN GỐC THẬT (vì sao code đầy hạt mà mắt 0 thấy gì)

**Mọi hiệu ứng đều sinh TẠI THÂN người chơi** — ở góc nhìn thứ nhất (first-person) thì
camera nằm ĐÚNG trong đó nên **không thấy gì**:

| Lớp VFX (P12→P19) | Vị trí sinh | First-person thấy? |
|---|---|---|
| `SkillVfx.cast` vòng chân (ring) | `(p.x, p.y+0.1, p.z)` r=1.2 | ❌ dưới chân, ngoài khung hình |
| `castSignature` helix theo tướng | quanh `p` r=1.0..1.5 | ❌ bao quanh camera |
| `HeroVfxModels.spawn` (ult) | đúng `(p.x, p.y, p.z)` | ❌ voxel nằm trong người mình |
| `spawnBlockModel` (chiêu thường) | đúng `(x,y+1,z)` = thân | ❌ trong người mình |
| `SkillVfx.impact` (NOVA/TAUNT/BUFF) | tâm `(p.x,p.y,p.z)` | ❌ dưới/trong người mình |
| `VfxSequence.preparation` (implode) | quanh `p` | ❌ bao quanh camera |

Chỉ duy nhất PROJECTILE (bay theo hướng nhìn) và SLAM/CONE (vẽ ra trước) là nhìn thấy.
→ Trải nghiệm thực tế: bấm chiêu → **màn hình gần như không đổi gì** → chấm "VFX 0 điểm".
Đây là lỗi THIẾT KẾ THỊ GIÁC, không phải lỗi thiếu code.

## 3. ĐÃ SỬA (P20)

1. **`SkillVfx.frontAnchor(p, dist, up)`** — điểm neo TRƯỚC MẶT theo `getRotationVector()`
   (chuẩn hoá; nhìn thẳng đứng → fallback (0,1)). Trả `{x,y,z,dirX,dirZ}`.
2. **`SkillVfx.castFront(...)`** — lớp hiệu ứng trước mặt mỗi lần tung chiêu:
   quạt năng lượng 2 lớp (chính+accent) + crossBurst chớp mở chiêu + vệt lao từ MẮT ra trước
   + flash + âm thanh. Gọi ngay sau `castSignature` trong `cast()`.
3. **`SkillVfx.impactFront(...)`** — lớp va chạm trước mặt (arc đồng tâm theo tier + shoot + burst)
   → MỌI chiêu đều có phản hồi ngay trong tầm mắt, kể cả NOVA/TAUNT/BUFF (trước đây impact
   nằm dưới chân). Gọi trong `SkillEngine.run()` cạnh `SkillVfx.impact`.
4. **Model 3D chiêu thường** — neo `mx/mz = p + look*2.2`, cao `y+1.4` (trước đây `x,y+1,z`).
5. **Model ult mọi tướng** (`UltimateEngine.cast` → `HeroVfxModels.spawn`) — đặt
   `frontAnchor(p, 2.6, 0)` (trước đây tại `p.getX(), p.getY(), p.getZ()`).
6. **Mana mặc định 300** (`DataManager.getMana` mặc định `300` thay vì `0`) — trước đây người
   chơi MỚI có mana=0 < cost (min 10) → `SkillEngine.cast` CHẶN với "Không đủ Linh Khí!" →
   không tung được chiêu nào → thêm một lý do "không thấy VFX".

## 4. BẰNG CHỨNG

- **Vòng kiểm 10 lần: 10/10 BUILD SUCCESSFUL** (`TEST_RESULTS/P20_x10_1..10.log`,
  mỗi build ~52-66s, có 3 test GameTest runtime mới).
- **GameTest 36/36 PASS** — `P20FrontVfxGameTests` chạy trong world thật (đã verify FAIL
  lần đầu → sửa test thiếu `setXp` → PASS; chứng tỏ test thật sự chạy, không phải giả).

- **GameTest 36/36 PASS** (tăng từ 33 → **36**): 3 test runtime MỚI trong
  `P20FrontVfxGameTests` chạy trên world thật:
  - `frontAnchorIsInFrontOfPlayer` — điểm neo phải dịch ra trước mặt (không trùng toạ độ người chơi),
    Y = playerY + up, vec nhìn chuẩn hoá |v|=1;
  - `castingUltimateSpawnsDisplay` — gọi `SkillEngine.cast(p, 4)` thật (đã set hero+xp+mana)
    → `DisplayEngine.activeDisplayCount()` TĂNG (model voxel thật được spawn);
  - `everyHeroModelSpawnsVoxels` — 10/10 tướng spawn được voxel (không tướng nào trả 0).
- **JUnit 275/275** (0 fail) — thêm `P20FirstPersonVfxTest` (4 test contract: frontAnchor,
  castFront gọi trong cast, impactFront + model offset, ult front).
- Bài học trong lúc làm: GameTest đầu tiên FAIL vì test của tôi thiếu `setXp` → ult bị khoá bậc
  5 → cast trả về sớm. Đã sửa test (đúng hành vi game, không nới code).

## 5. TRUNG THỰC

- **Chưa click-test mắt thường** (model không chạy client) — cần chủ dự án vào QA bấm chiêu
  xem 3 lớp mới có thấy rõ không.
- Chỉnh sửa nhỏ còn lại: MỌI hiệu ứng vẫn THÊM lớp trước mặt chứ chưa bỏ hiệu ứng gốc tại chân
  (người chơi khác nhìn vẫn thấy) → nếu hơi rối mắt, có thể giảm `Fx.quality`.
- Checkpoint trước P20 = `BACKUPS/P19_VANILLA_PAGER_ADMIN_GUI_20261223/PRE`;
  checkpoint sau khi sửa P20 = `BACKUPS/P20_FIRSTPERSON_VFX_20261223/POST` (chụp sau, ghi rõ).
