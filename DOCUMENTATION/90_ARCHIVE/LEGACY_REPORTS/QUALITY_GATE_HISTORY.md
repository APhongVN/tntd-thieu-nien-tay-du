# QUALITY_GATE_HISTORY.md — Lịch sử quality gate (§11)

> Mỗi lần một Phase/task vượt gate, ghi lại bằng chứng. Không ghi gate PASS khi chưa có evidence.

## Gate definitions (§11 Phase Completion Gate)
- Implementation hoàn tất trong phạm vi.
- Build PASS.
- Test phù hợp PASS.
- Regression không lỗi mới.
- Documentation + inventory cập nhật.
- SHA-256 phù hợp (khi áp dụng).
- Backup/checkpoint phục hồi được.
- Vanilla-compat kiểm tra theo yêu cầu.
- Open blockers ghi rõ.

## Lịch sử

| Ngày | Task/Phase | Gate kết quả | Bằng chứng | Ghi chú |
|---|---|---|---|---|
| 2026-12-17 | T-001 Backup engine | UNIT_TESTED (chưa runtime) | 11/11 JUnit PASS, build_audit2.log XML tests=11 failures=0 | Runtime verify = BLK-01 |
| 2026-12-17 | T-002/003 Backup path+guard | COMPLETED | compile PASS, 2 test mới PASS | regression sạch |
| 2026-12-17 | T-005 Install tntd-backup | COMPLETED (install) | SHA 8E494DF3 match, 70 jar no dup | runtime load = BLK-01 |
| 2026-12-17 | T-006 World TNTD_RADMIN_WORLD | COMPLETED (prep) | 61 files 0 diff + backup | runtime map inspect = owner |
| 2026-12-17 | T-007 NPC dedup | COMPLETED (world data) | 29→14 NPC 0 dup + .bak_dedup | source defect = BLK-03 |
| 2026-12-17 | T-008/009 Vanilla+Radmin audit | COMPLETED (audit) | static scan + adapter Up/ping OK | runtime peer = BLK-02 |
| 2026-12-17 | T-010..020 audits/designs | AUDITED/DESIGNED | 8 tài liệu + ledger | enhancement = owner approve |

## Gate CHƯA đạt (cần owner/external)
- **RUNTIME_VERIFIED** cho backup, race, rank, permission, world map, NPC interaction: cần owner launch (§2 trạng thái 7).
- **Vanilla multiplayer thực tế**: cần vanilla peer thật (BLK-02).
- **Regression runtime**: cần chạy game thật sau khi implement enhancement.

## Nguyên tắc
- Không nhảy cóc trạng thái (PLANNED→...→ACCEPTED).
- Không dùng số file/dòng code làm bằng chứng.
- Mọi gate PASS phải trace được về evidence cụ thể (log/XML/SHA/file hash).