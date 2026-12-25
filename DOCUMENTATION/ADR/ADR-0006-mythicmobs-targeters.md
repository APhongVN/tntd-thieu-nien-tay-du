# ADR-0006 — MythicMobs 5.14 targeter chuẩn: `@EntitiesNearby{r=N;target=monsters}`

## Bối cảnh
40 kỹ năng trong `tntd_skills.yml` dùng `@PlayersInRadius` cho debuff gây friendly-fire (ISSUE-014). Đã thử `@EnemiesInRadius` nhưng MythicMobs `5.14.0-SNAPSHOT-local` báo `Failed to load custom targeter ENEMIESINRADIUS` 29 lần.

## Quyết định
- Xác minh bằng `javap` trên `MythicMobs-5.14.0.jar`: targeter hợp lệ gồm `PlayersInRadius`, `MobsInRadius`, `EntitiesNearby` (có tham số `filter/target` với enum `TargetFilter`: `MONSTERS`, `PLAYERS`, `SAME_FACTION`, `SELF`...).
- Đổi 29 dòng debuff/throw/ignite sang `@EntitiesNearby{r=N;target=monsters}` (chỉ trúng quái/entity monsters, không trúng người chơi đồng đội).
- Skill buff/heal giữ `@Self` hoặc `@PlayersInRadius` có chủ đích (đồng minh).
- Không sửa YAML trên `SERVER_PAPER` production — chỉ staging `STAGING\P27_TEST_READY`.

## Hệ quả
- Boot staging 0 WARN/0 Config Error targeter; friendly-fire runtime cần kiểm 2 client (chưa làm trong phiên → PATCHED_NEEDS_CLIENT).
