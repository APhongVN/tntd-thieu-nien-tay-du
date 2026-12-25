# NPC_REGRESSION_TEST_REPORT.md — P13 NPC Identity Hardening

> Ngày 17/12/2026. Evidence-based, không tuyên bố runtime PASS khi chưa launch.

## 1. Root cause (tóm tắt — chi tiết NPC_STABLE_ID_AUDIT.md)
- Interior NPC (5 realm) spawn ở P10 TRƯỚC hệ stableKey → stableKey rỗng trong config.
- `hasNpcNamed` so sánh TÊN THÔ có §code → fail khi format khác → spawn trùng.
- `findByStableKey` mù với key rỗng → reconciliation không nhận diện NPC cũ.
- Identity gắn runtime UUID, không phân biệt template/instance, không scope dimension.

## 2. Files changed (chỉ trong workspace copy; source gốc KHÔNG sửa)
| File | Thay đổi |
|---|---|
| `npc/NpcIdentity.java` (MỚI) | Key grammar `tntd:v1:scope:role`, strip §/& codes, canonical name, Vietnamese translit (NFD) |
| `npc/NpcTemplate.java` (MỚI) | Template bất biến, validate key khi construct |
| `npc/NpcRegistry.java` (MỚI) | Reconcile engine pure-Java: toSpawn/toRespawn/toBackfill/leftUntouched; adopt legacy unambiguous; không xóa ownership不明 |
| `systems/NpcManager.java` | `hasNpcNamed` dùng canonicalName; thêm `reconcileP13()` + P13_TEMPLATES (5 interior NPC) |
| `events/ModEvents.java` | Wire `reconcileP13(server)` mỗi tick (idempotent, try/catch) |
| `test/.../NpcIdentityTest.java` (MỚI) | 6 tests |
| `test/.../NpcRegistryTest.java` (MỚI) | 11 tests |

## 3. Test results (THẬT)
- **JUnit: 67 tests, 0 failures** (49 cũ regression PASS + 18 test NPC mới). XML: `build/test-results/test/`.
- **GameTest: "All 9 required tests passed :)"** (p13_build2.log).
- **Full build: BUILD SUCCESSFUL in 1m 5s** (compile + test + remapJar + runGameTest).
- Coverage §4: 12/12 mục (identity creation/persistence/duplicate detection/reconciliation/restart/chunk reload/dimension isolation/legacy migration/missing metadata/partial failure/ownership/idempotent init) + NPC count invariant.

## 4. World migration results (TNTD_RADMIN_WORLD)
- Backup trước: `tntd_npcconfig.json.pre_p13_20261217-114057.bak`.
- **Backfill: 5 NPC** (Thiên Quan, Thiền Sư, Hải Vương, Quan Âm, Quân Sư Yêu Tộc → keys `tntd:v1:*`).
- **Left untouched: 5 NPC** (Hoa Quả Sơn Thủ Vệ, Võ Sư Luyện Chiến, Tử Vi Tiên Tử, Thương Nhân Tam Giới, Chưởng Sự Bang Hội) — không có template match, KHÔNG xóa (đúng quy tắc ownership).
- Total 14 → 14 (không mất NPC). 0 duplicate stableKeys. 5 key rỗng còn lại = NPC không thuộc template (giữ nguyên có chủ đích).
- Runtime reconcileP13 sẽ tiếp tục backfill/guard khi game chạy (idempotent).

## 5. P13 candidate artifact
- Path: `TNTD_WORKSPACE\RELEASES\ThieuNienTayDu-1.0.0-P13-npc-hardening.jar`
- Size: 776,494 B
- **SHA-256: `CF75489C51D2A96BC21CF45B42435A940C7612818A69CDD2A73C5BA57878D450`**
- Metadata: id=thieunientaydu, ver=1.0.0, mc=1.21.11; classes `A_TNTD/rpg/npc/*` có mặt trong JAR.
- **KHÔNG thay P12** (27D629E4… vẫn nguyên ở artifact store + TNTD_Validation instance).
- **KHÔNG cài vào instance** trước quality gate + owner test.

## 6. Remaining defects / chưa verified
- **Runtime verify CHƯA làm** (cần owner launch): reconcileP13 thực tế trong game, restart persistence, chunk reload behavior — trạng thái RUNTIME_VERIFIED.
- 5 NPC legacy không template (Tử Vi Tiên Tử, v.v.) vẫn stableKey rỗng — cần owner quyết định có template cho chúng không.
- Integration NpcRegistry vào spawnInteriorNpcs (thay	hasNpcNamed cũ bằng full reconcile khi spawn) — hiện reconcile chỉ backfill; spawn path vẫn dùng guard cũ (đã harden bằng canonicalName). Đủ an toàn nhưng có thể deep-hơn ở P14.
- GameTest riêng cho NPC reconciliation chưa viết (cần server runtime test context).