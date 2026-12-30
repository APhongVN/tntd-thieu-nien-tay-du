# P23.3b — BÀN GIAO (DESKTOP MOVE + CLEANUP)

Ngày: 2026-12-23 · Báo cáo đầy đủ: `DOCUMENTATION\13_REPORTS\P23_3B_WORKSPACE_MOVE_AND_CLEANUP_20261223.md`

## Đường dẫn mới (QUAN TRỌNG — mọi tài liệu/script dùng đường dẫn này)

```
C:\Users\ASUS\Desktop\TNTD_WORKSPACE
```

Shortcut trên Desktop hiển thị thật: `C:\Users\ASUS\OneDrive\Máy tính\TNTD_WORKSPACE.lnk`

## IMPLEMENTED

| Việc | Bằng chứng |
|---|---|
| Move workspace → `C:\Users\ASUS\Desktop\TNTD_WORKSPACE` | 64.301 tệp / 5.529.269.346 byte khớp trước-sau |
| Sửa đường dẫn cũ trong 7 script đang sống + 2 script P23.3 | `SCRIPTS\p23_3b_fix_old_paths.py --apply` → 7/7 FIX |
| `paper_console.ps1` dùng Java 25 (sửa từ Java 21) | file đã sửa, boot OK |
| Sửa lỗi BOM làm hỏng lệnh console đầu tiên | `/tuvi top` chạy đúng sau khi sửa |
| Shortcut trên Desktop hiển thị thật | `TNTD_WORKSPACE.lnk` (953 B) |
| Dọn 9.122 tệp / 824,23 MB artifact tái tạo được | manifest SHA-256 (1.760.160 B) |
| Chuyển 220 log rời → `LOGS\legacy_mod_root_logs` | 220 tệp, root còn 0 log |
| Backup trước khi sửa script | `BACKUPS\P23_3B_WORKSPACE_MOVE_20261223\PRE\` (7 tệp) |

## VERIFIED (có log/bằng chứng)

- Boot sau move: `Done (25.376s)`, exit code 0 — `SCRIPTS\logs\paper_console_p23_3_bootverify3_20261223-234320.log`
- 23 plugin load (3 Paper + 20 Bukkit); **TntdRpgBridge 1.2.0** enabled
- `/tuvi top` in bảng xếp hạng thật (5 người có XP)
- GriefPrevention `LoginCooldownSeconds: 3` giữ nguyên
- World không mất: `world\region` 16 tệp / 66,0 MB; `playerdata` 34 tệp; BlueMap 1.417 tệp / 175,4 MB
- `.paper-remapped` tự sinh lại 19 tệp sau boot (đã xóa trước đó)
- LuckPerms: `A_PhongVN` = **default** (NOT owner) — kiểm trực tiếp qua `lp user A_PhongVN info`
- Ổ C: 30,15 GB → 30,94 GB (+0,79 GB)

## TESTED

- Boot server (4 lần) — PASS
- `/tuvi top` — PASS (in ra 5 người có XP)
- `plugins` — PASS (23 plugin)
- Move toàn vẹn — PASS (đối chiếu số tệp + số byte)

## NOT TESTED

- **XP runtime "giết quái → cộng XP"** — có XP>0 thật (A_PhongVN 9, hehehe 8, zuong13 3,
  Phonghehe1234 2, Hirokata_ 1) nhưng **không có bằng chứng nguồn**: `stats` của họ
  `minecraft:killed` = 0/rỗng; XpEngine không log nguồn. XP khớp nguồn "vận động +1/30s".
  → **PARTIAL, chưa PASS**.
- Login in-game thật sau khi move (chưa có client test sau 23:44)
- Grader/GUI/skill/boss/quest — vẫn NOT TESTED như P23.2

## BLOCKED (chờ chủ server)

1. **Quyền OWNER**: `A_PhongVN` đang ở nhóm `default`. Owner hiện là `truong12345`.
   Nếu cần: `lp user A_PhongVN parent add owner` (chạy trong console).
2. **AuthMe `A_PhongVN` bị "Wrong password!"** 4 lần lúc 21:13–21:35.
   Cần chủ server tự đăng nhập/khôi phục (không tự reset dữ liệu tài khoản).
3. **Ổ C giảm ~12 GB** trong lúc làm việc (30,94 → 18,66 GB lúc 23:55) — không do move/dọn.
   Cần kiểm tra tiến trình khác.
4. P23.3 chính (**reset dữ liệu người chơi**) **CHƯA THỰC HIỆN** — mới khảo sát:
   170 tệp chứa UUID người chơi, 22 hồ sơ (bridge json), 19 tài khoản AuthMe, 34 playerdata.
   Chờ chủ server quyết định sau khi xử lý xong mục 1–2.
